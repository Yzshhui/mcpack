package com.mcpack.dungeonmanager.isolation;

import com.mcpack.dungeonmanager.DungeonManager;
import java.lang.reflect.Method;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;

/**
 * D-231：汇流的物品词条（Terraria 式前缀）不许挂在我们的物品上。
 *
 * <p>它的词条系统是全局的 —— {@code core/component/DataComponentsMixin} 往 DataComponents 塞组件、
 * {@code world/item/ItemStackMixin} 与 {@code world/loot/LootTableMixin} 在生成战利品时打前缀，
 * 所以我们自己的物品开副本箱子也会带词条。它自己留了 {@code PrefixPoolEvent} 钩子（带
 * {@code getStack()} 与可取可改的 {@code getPrefixes()}），把非它命名空间的候选池清空即可。</p>
 *
 * <p>用反射注册，避免编译期依赖它的 jar：没装汇流时这里直接跳过，不会崩。</p>
 */
public final class ForeignPrefixGuard {

    private ForeignPrefixGuard() {
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void register() {
        final Class<?> eventClass;
        final Method getStack;
        final Method getPrefixes;
        try {
            eventClass = Class.forName("org.confluence.mod.api.event.item.PrefixPoolEvent");
            getStack = eventClass.getMethod("getStack");
            getPrefixes = eventClass.getMethod("getPrefixes");
        } catch (ClassNotFoundException e) {
            DungeonManager.LOGGER.info("[dungeonmanager] 汇流不在场，词条池闸门跳过");
            return;
        } catch (ReflectiveOperationException e) {
            DungeonManager.LOGGER.warn("[dungeonmanager] 词条池闸门注册失败（找不到方法）：{}", e.toString());
            return;
        }
        Consumer handler = event -> {
            try {
                ItemStack stack = (ItemStack) getStack.invoke(event);
                if (stack == null || stack.isEmpty()) {
                    return;
                }
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
                if (id != null && RaidContentGuard.blocksNamespace(id.getNamespace())) {
                    return; // 它自己的物品照旧，我们只拦别家的
                }
                Object raw = getPrefixes.invoke(event);
                if (raw instanceof List<?> pool && !pool.isEmpty()) {
                    pool.clear();
                }
            } catch (Throwable t) {
                DungeonManager.LOGGER.warn("[dungeonmanager] 词条池闸门出错：{}", t.toString());
            }
        };
        NeoForge.EVENT_BUS.addListener((Class) eventClass, (Consumer) handler);
        DungeonManager.LOGGER.info("[dungeonmanager] 词条池闸门已挂上（{}）", eventClass.getName());
    }
}
