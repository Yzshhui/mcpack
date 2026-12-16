package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.saveddata.SavedData;

/**
 * 保险匣（D-096）：把<b>一组</b>物品提前送出副本。
 *
 * <p>用法：副本维度里，一只手拿保险匣、另一只手拿要送出的那组，右键 → 那组物品立刻从背包移走，
 * 记到主世界的寄存账（{@link Stash}，SavedData 落盘，崩了 / 关游戏也在）；扣掉一个匣子（创造模式不扣）。
 * 玩家回到主世界（正常撤离、阵亡重生、被送出 / 挪出维度都算）后，下一次每秒体检把东西放回背包
 * （背包满就掉在脚边）。放进寄存账之后这一局后面死了 / 到点 / 维度被拆都不影响它。</p>
 *
 * <p>只收一组，且<b>背包与装着东西的容器不收</b>：潜影盒（{@code canFitInsideContainerItems} 为 false）、
 * 带 {@code container} / {@code bundle_contents} 的、物品 id / 类名看着像背包的、数据组件里有
 * {@code backpack / contents / inventory / item_handler} 字样的，一律拒绝（{@link #isInsurable}）——
 * 以后装背包 mod 时靠这几条挡，真装上之后要实测确认。</p>
 *
 * <p>寄存的东西不算进撤离条件（提交 / 携带只认背包里的），也不进撤离时的背包快照。</p>
 */
public final class RaidInsurance {

    /** 主世界存档里的寄存账文件名（SavedData）。 */
    private static final String DATA_NAME = "dungeonmanager_insured";

    private RaidInsurance() {
    }

    /**
     * 用保险匣送出一组物品（{@link com.mcpack.dungeonmanager.item.InsuranceCaseItem#use} 调）。
     *
     * @param hand 拿着保险匣的那只手（目标 = 另一只手里的整组）
     * @return true = 成功送出（匣子已扣）
     */
    public static boolean insure(ServerPlayer player, InteractionHand hand, ItemStack caseStack) {
        if (!RaidDimensions.isRaidDimension(player.level().dimension())) {
            player.displayClientMessage(Component.translatable("gui.dungeonmanager.insurance_only_raid"), true);
            return false;
        }
        InteractionHand other = hand == InteractionHand.MAIN_HAND
                ? InteractionHand.OFF_HAND
                : InteractionHand.MAIN_HAND;
        ItemStack target = player.getItemInHand(other);
        if (target.isEmpty()) {
            player.displayClientMessage(
                    Component.translatable("gui.dungeonmanager.insurance_other_hand_empty"), true);
            return false;
        }
        if (!isInsurable(target)) {
            player.displayClientMessage(
                    Component.translatable("gui.dungeonmanager.insurance_rejected"), true);
            return false;
        }
        Stash stash = Stash.get(player.server);
        if (stash == null) {
            return false;
        }
        ItemStack sending = target.copy();
        int count = sending.getCount();
        player.setItemInHand(other, ItemStack.EMPTY);
        stash.add(player.getUUID(), sending);
        if (!player.getAbilities().instabuild) {
            caseStack.shrink(1);
        }
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.insurance_sent",
                sending.getHoverName(), count), true);
        DungeonManager.LOGGER.info("[dungeonmanager] {} sent out {} x{} via insurance case in {} (cases left {})",
                player.getName().getString(), BuiltInRegistries.ITEM.getKey(sending.getItem()), count,
                player.level().dimension().location(), caseStack.getCount());
        return true;
    }

    /**
     * 这件东西能不能用保险匣送出：只收一组，容器 / 背包类不收（防整个背包连内容物一起寄出去）。
     */
    public static boolean isInsurable(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        Item item = stack.getItem();
        // 潜影盒这类本身就不能放进容器的东西
        if (!item.canFitInsideContainerItems()) {
            return false;
        }
        // 装着东西的容器（潜影盒 / 收纳袋）
        if (stack.has(DataComponents.CONTAINER) || stack.has(DataComponents.BUNDLE_CONTENTS)) {
            return false;
        }
        // 以后加背包 mod：物品 id / 类名里带 backpack 字样的整件都不收
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        if (looksLikeBackpack(id.getPath()) || looksLikeBackpack(item.getClass().getSimpleName())) {
            return false;
        }
        // 兜底：物品上挂着带 contents / inventory / backpack / item_handler 字样的数据组件 = 里面有东西
        for (DataComponentType<?> type : stack.getComponents().keySet()) {
            ResourceLocation cid = BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type);
            if (cid == null) {
                continue;
            }
            String path = cid.getPath();
            if (path.contains("backpack") || path.contains("contents") || path.contains("inventory")
                    || path.contains("item_handler")) {
                return false;
            }
        }
        return true;
    }

    private static boolean looksLikeBackpack(String name) {
        String lower = name.toLowerCase(Locale.ROOT);
        return lower.contains("backpack") || lower.contains("rucksack") || lower.contains("satchel")
                || lower.contains("_bag");
    }

    /** 每秒体检（RaidTimeoutHandler）调：已经回到主世界（不在副本维度）的玩家，把寄存的东西还给他。 */
    public static void deliverAll(MinecraftServer server) {
        Stash stash = peek(server);
        if (stash == null || stash.isEmpty()) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (RaidDimensions.isRaidDimension(player.level().dimension())) {
                continue;
            }
            if (!player.isAlive() || player.isDeadOrDying()) {
                continue;
            }
            List<ItemStack> stacks = stash.take(player.getUUID());
            for (ItemStack stack : stacks) {
                deliver(player, stack);
            }
        }
    }

    private static void deliver(ServerPlayer player, ItemStack stack) {
        int count = stack.getCount();
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        ItemStack rest = stack.copy();
        player.getInventory().add(rest);
        if (!rest.isEmpty()) {
            player.drop(rest, false);
        }
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.insurance_delivered",
                stack.getHoverName(), count), false);
        DungeonManager.LOGGER.info("[dungeonmanager] delivered insured {} x{} to {}",
                id, count, player.getName().getString());
    }

    private static SavedData.Factory<Stash> factory() {
        return new SavedData.Factory<>(Stash::new, Stash::load);
    }

    private static Stash getOrCreate(MinecraftServer server) {
        if (server == null) {
            return null;
        }
        ServerLevel overworld = server.overworld();
        if (overworld == null) {
            return null;
        }
        return overworld.getDataStorage().computeIfAbsent(factory(), DATA_NAME);
    }

    /** 只查不改：没建过账本返回 null，不为了每次体检凭空建文件。 */
    private static Stash peek(MinecraftServer server) {
        if (server == null) {
            return null;
        }
        ServerLevel overworld = server.overworld();
        if (overworld == null) {
            return null;
        }
        return overworld.getDataStorage().get(factory(), DATA_NAME);
    }

    /**
     * 主世界存档里的寄存账：玩家 UUID → 还没送到手的物品列表（NBT 落盘，重启 / 崩了都还在）。
     */
    public static final class Stash extends SavedData {

        private final Map<UUID, List<ItemStack>> pending = new LinkedHashMap<>();

        private Stash() {
        }

        public static Stash get(MinecraftServer server) {
            return getOrCreate(server);
        }

        public boolean isEmpty() {
            return pending.isEmpty();
        }

        public void add(UUID owner, ItemStack stack) {
            pending.computeIfAbsent(owner, k -> new ArrayList<>()).add(stack.copy());
            setDirty();
        }

        public List<ItemStack> take(UUID owner) {
            List<ItemStack> out = pending.remove(owner);
            if (out == null) {
                return List.of();
            }
            setDirty();
            return out;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            for (Map.Entry<UUID, List<ItemStack>> entry : pending.entrySet()) {
                ListTag list = new ListTag();
                for (ItemStack stack : entry.getValue()) {
                    if (!stack.isEmpty()) {
                        list.add(stack.save(registries));
                    }
                }
                tag.put(entry.getKey().toString(), list);
            }
            return tag;
        }

        private static Stash load(CompoundTag tag, HolderLookup.Provider registries) {
            Stash stash = new Stash();
            for (String key : tag.getAllKeys()) {
                UUID owner;
                try {
                    owner = UUID.fromString(key);
                } catch (IllegalArgumentException e) {
                    continue;
                }
                ListTag list = tag.getList(key, Tag.TAG_COMPOUND);
                List<ItemStack> stacks = new ArrayList<>();
                for (int i = 0; i < list.size(); i++) {
                    ItemStack stack = ItemStack.parseOptional(registries, list.getCompound(i));
                    if (!stack.isEmpty()) {
                        stacks.add(stack);
                    }
                }
                if (!stacks.isEmpty()) {
                    stash.pending.put(owner, stacks);
                }
            }
            return stash;
        }
    }
}
