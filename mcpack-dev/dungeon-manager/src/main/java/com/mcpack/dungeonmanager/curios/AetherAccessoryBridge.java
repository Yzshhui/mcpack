package com.mcpack.dungeonmanager.curios;

import com.mcpack.dungeonmanager.DungeonManager;
import io.wispforest.accessories.api.AccessoriesCapability;
import io.wispforest.accessories.api.AccessoriesContainer;
import io.wispforest.accessories.impl.ExpandedSimpleContainer;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.inventory.IDynamicStackHandler;

/**
 * 天境饰品 → Curios 的效果桥（D-259，续 D-258）。
 *
 * <p>D-258 把天境的 6 个饰品槽并进了 Curios（{@code aether_gloves / aether_ring / aether_pendant /
 * aether_cape / aether_shield / aether_misc}），但天境的能力（{@code EquipmentUtil} →
 * {@code AccessoriesCapability.get(entity).getFirstEquipped(...)}、{@code EntityHooks} 的披风/手套渲染、
 * {@code AbilityHooks$AccessoryHooks} 的耐久消耗…）读的全是 <b>Accessories API</b> 的槽，不读 Curios。
 * 所以这里做一个「镜像」：Curios 槽里那件是真的（玩家摘戴、掉落的都是它），每 10 tick 在
 * Accessories 自己的对应槽里放一份带 {@code dungeonmanager_aether_mirror} 标记的副本，
 * 天境所有能力 / 渲染就都看到它、照常生效；Curios 里摘掉，镜像就删掉；两边耐久取最大值互相抄。
 *
 * <p>防复制：镜像只在本 mod 的同步过程中生成和删除，玩家界面里看不到 Accessories 菜单
 * （D-258 已把 aether 的两个按钮关掉）；玩家死亡时{@link #onDeath} 先把所有镜像清掉，
 * 只让真正的 Curios 物品按 Curios 规则掉落。中途与 mod 失配（例如卸了天境 / Accessories）
 * 用 try/catch 兜住只记一次 warn，不影响游戏。</p>
 *
 * <p>已知小缺口：Accessories 那边把镜像耐久扣爆时会直接清空 Accessories 槽，
 * 下一次同步会把 Curios 里那件（仍带最后同步到的耐久）重新镜像一遍 —— 也就是最后 1 点耐久会「续」一下。
 * 不影响功能与复制平衡。</p>
 */
@EventBusSubscriber(modid = DungeonManager.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class AetherAccessoryBridge {

    /** 并进 Curios 的 6 个天境槽（与 data/dungeonmanager/curios/entities/slots.json 对应）。 */
    private static final String[] SLOTS = {
            "aether_gloves", "aether_ring", "aether_pendant", "aether_cape", "aether_shield", "aether_misc"};

    /** 镜像物品在 CUSTOM_DATA 里的标记。 */
    private static final String MIRROR_TAG = "dungeonmanager_aether_mirror";

    /** 每多少 tick 对一次账。 */
    private static final int SYNC_PERIOD = 10;

    private static boolean errorLogged;
    private static int tickCounter;

    private AetherAccessoryBridge() {
    }

    private record MirrorRef(AccessoriesContainer container, int index, ItemStack stack) {
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (++tickCounter % SYNC_PERIOD != 0) {
            return;
        }
        try {
            sync(player);
        } catch (Throwable t) {
            logOnce("sync", t);
        }
    }

    /** 玩家死的时候先把镜像全清掉，避免 Accessories 那边也跟着掉一份（复制）。 */
    @SubscribeEvent
    public static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        try {
            for (MirrorRef mirror : collectMirrors(player)) {
                removeMirror(mirror);
            }
        } catch (Throwable t) {
            logOnce("death", t);
        }
    }

    private static void sync(ServerPlayer player) {
        ICuriosItemHandler handler = CuriosApi.getCuriosInventory(player).orElse(null);
        if (handler == null) {
            return;
        }
        AccessoriesCapability cap = AccessoriesCapability.getOptionally(player).orElse(null);
        if (cap == null) {
            return;
        }

        // 1. 玩家 Curios 槽里现在戴着的天境饰品
        List<ItemStack> wanted = new ArrayList<>();
        for (String slot : SLOTS) {
            ICurioStacksHandler stacksHandler = handler.getStacksHandler(slot).orElse(null);
            if (stacksHandler == null) {
                continue;
            }
            IDynamicStackHandler stacks = stacksHandler.getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack stack = stacks.getStackInSlot(i);
                if (!stack.isEmpty()) {
                    wanted.add(stack);
                }
            }
        }

        // 2. Accessories 那边的镜像
        List<MirrorRef> mirrors = collectMirrors(player);

        // 3. 配对：同种物品的 Curios 栈 ↔ 镜像，耐久取大的互相抄
        boolean[] matched = new boolean[wanted.size()];
        List<MirrorRef> toRemove = new ArrayList<>();
        for (MirrorRef mirror : mirrors) {
            int index = -1;
            for (int i = 0; i < wanted.size(); i++) {
                if (!matched[i] && ItemStack.isSameItem(mirror.stack(), wanted.get(i))) {
                    index = i;
                    break;
                }
            }
            if (index < 0) {
                toRemove.add(mirror);
                continue;
            }
            matched[index] = true;
            ItemStack curio = wanted.get(index);
            if (curio.isDamageableItem() && mirror.stack().isDamageableItem()) {
                int damage = Math.max(curio.getDamageValue(), mirror.stack().getDamageValue());
                if (curio.getDamageValue() != damage) {
                    curio.setDamageValue(damage);
                }
                if (mirror.stack().getDamageValue() != damage) {
                    mirror.stack().setDamageValue(damage);
                }
            }
        }
        for (MirrorRef mirror : toRemove) {
            removeMirror(mirror);
        }

        // 4. Curios 里新戴上的：装一份镜像进 Accessories
        for (int i = 0; i < wanted.size(); i++) {
            if (matched[i]) {
                continue;
            }
            equipMirror(cap, wanted.get(i));
        }
    }

    private static List<MirrorRef> collectMirrors(ServerPlayer player) {
        List<MirrorRef> mirrors = new ArrayList<>();
        AccessoriesCapability cap = AccessoriesCapability.getOptionally(player).orElse(null);
        if (cap == null) {
            return mirrors;
        }
        for (AccessoriesContainer container : cap.getContainers().values()) {
            ExpandedSimpleContainer accessories = container.getAccessories();
            if (accessories == null) {
                continue;
            }
            for (int i = 0; i < accessories.getContainerSize(); i++) {
                ItemStack stack = accessories.getItem(i);
                if (isMirror(stack)) {
                    mirrors.add(new MirrorRef(container, i, stack));
                }
            }
        }
        return mirrors;
    }

    private static void equipMirror(AccessoriesCapability cap, ItemStack curio) {
        ItemStack copy = curio.copyWithCount(1);
        CustomData.update(DataComponents.CUSTOM_DATA, copy, tag -> tag.putBoolean(MIRROR_TAG, true));
        // 返回 null = 这个物品此刻没有可戴的 Accessories 槽（比如槽被占满）；不报错，下一次同步再试
        cap.attemptToEquipAccessory(copy, false);
    }

    private static void removeMirror(MirrorRef mirror) {
        mirror.container().getAccessories().setItem(mirror.index(), ItemStack.EMPTY);
        mirror.container().markChanged();
    }

    private static boolean isMirror(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data != null && data.copyTag().getBoolean(MIRROR_TAG);
    }

    private static void logOnce(String phase, Throwable t) {
        if (errorLogged) {
            return;
        }
        errorLogged = true;
        DungeonManager.LOGGER.warn("[dungeonmanager] aether accessory bridge ({} phase) failed: {}: {}",
                phase, t.getClass().getName(), t.getMessage());
    }
}
