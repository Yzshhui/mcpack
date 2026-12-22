package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import com.google.gson.JsonElement;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.neoforge.common.loot.IGlobalLootModifier;
import net.neoforged.neoforge.common.loot.LootModifierManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 数据包重载后，把被隔离命名空间（汇流来世）的全局战利品修饰符从注册表里剔掉（D-230）。
 *
 * <p>汇流 44 条 {@code neoforge:add_table} 的条件全是 {@code neoforge:loot_table_id}，指向原版表：
 * 13 个原版实体、9 个原版方块（树叶/草/蕨）、22 个原版结构箱子（{@code simple_dungeon} /
 * {@code trial_chambers/*} / {@code buried_treasure} 等）。WDA / CTOV / MVS 那些副本结构自带的就是
 * 这些原版表，所以不剔就会往每个副本箱子里塞泰拉瑞亚物品 —— D-226 拦的是实体和地物，管不到这一层。</p>
 *
 * <p>NeoForge 21.1 只有 {@code neoforge:add_table} 一种修饰符类型，没有 no-op 类型，所以没法用数据包
 * 单条关掉；字段是 ImmutableMap，只能整体换成一个新 map。</p>
 */
@Mixin(LootModifierManager.class)
public abstract class MixinLootModifierManager {

    @Shadow
    @Final
    @Mutable
    private Map<ResourceLocation, IGlobalLootModifier> registeredLootModifiers;

    @Inject(
            method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("RETURN"),
            remap = false)
    private void dungeonmanager$dropIsolatedLootModifiers(Map<ResourceLocation, JsonElement> data,
            ResourceManager resourceManager, ProfilerFiller profiler, CallbackInfo ci) {
        if (registeredLootModifiers == null || registeredLootModifiers.isEmpty()) {
            return;
        }
        Map<ResourceLocation, IGlobalLootModifier> kept = new HashMap<>(registeredLootModifiers.size());
        int dropped = 0;
        for (Map.Entry<ResourceLocation, IGlobalLootModifier> e : registeredLootModifiers.entrySet()) {
            if (RaidContentGuard.blocksLootModifier(e.getKey())) {
                dropped++;
            } else {
                kept.put(e.getKey(), e.getValue());
            }
        }
        if (dropped > 0) {
            registeredLootModifiers = kept;
            com.mcpack.dungeonmanager.DungeonManager.LOGGER.info(
                    "[dungeonmanager] dropped {} isolated global loot modifiers ({} kept)",
                    dropped, kept.size());
        }
    }
}
