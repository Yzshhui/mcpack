package com.mcpack.dungeonmanager.mixin;

import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * 1.19 起所有维度共用 worldData 里的世界种子，ServerLevel 构造参数里的 seed 不参与 worldgen。
 * 想给副本维度换种子只能在 RandomState.create 里把 seed 换掉。
 *
 * 注意：RandomState 的 mixin 比 mod 类加载更早，注入方法体里**不能直接引用 mod 的类**
 * （会 ClassNotFoundException → Attach error）。所以状态全放在本 mixin 自己的 @Unique 字段里，
 * 外部通过反射 {@code dungeonmanager$setPendingSeed} 设置（见 RaidSeedInjector）。
 */
@Mixin(RandomState.class)
public class MixinRandomState {

    @Unique
    private static final ThreadLocal<Long> dungeonmanager$pendingSeed = new ThreadLocal<>();

    @Unique
    private static void dungeonmanager$setPendingSeed(long seed) {
        dungeonmanager$pendingSeed.set(seed);
    }

    @Unique
    private static void dungeonmanager$clearPendingSeed() {
        dungeonmanager$pendingSeed.remove();
    }

    @ModifyVariable(method = "create(Lnet/minecraft/world/level/levelgen/NoiseGeneratorSettings;Lnet/minecraft/core/HolderGetter;J)Lnet/minecraft/world/level/levelgen/RandomState;",
            at = @At("HEAD"), argsOnly = true, index = 2)
    private static long dungeonmanager$seedForRaid(long seed) {
        Long pending = dungeonmanager$pendingSeed.get();
        return pending != null ? pending : seed;
    }

    @ModifyVariable(method = "create(Lnet/minecraft/core/HolderGetter$Provider;Lnet/minecraft/resources/ResourceKey;J)Lnet/minecraft/world/level/levelgen/RandomState;",
            at = @At("HEAD"), argsOnly = true, index = 2)
    private static long dungeonmanager$seedForRaidProvider(long seed) {
        Long pending = dungeonmanager$pendingSeed.get();
        return pending != null ? pending : seed;
    }
}
