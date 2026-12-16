package com.mcpack.dungeonmanager.dimension;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * 副本维度的种子表 + 「当前正在构造哪个维度」的线程上下文。
 *
 * 1.19 起数据包层面不能给单个维度指定种子，所有维度共用世界种子；
 * 想每次进副本都是新地形，只能在 {@code RandomState.create} 里按当前维度换种子
 * （照 Brecher's 的 MixinRandomState 做法）。
 */
public final class RaidSeedManager {

    private static final Map<ResourceKey<Level>, Long> SEEDS = new ConcurrentHashMap<>();
    private static final ThreadLocal<ResourceKey<Level>> CURRENT = new ThreadLocal<>();

    private RaidSeedManager() {
    }

    public static void registerSeed(ResourceKey<Level> dimension, long seed) {
        SEEDS.put(dimension, seed);
    }

    public static Long getSeed(ResourceKey<Level> dimension) {
        return SEEDS.get(dimension);
    }

    public static void forget(ResourceKey<Level> dimension) {
        SEEDS.remove(dimension);
    }

    public static void setCurrent(ResourceKey<Level> dimension) {
        CURRENT.set(dimension);
    }

    public static ResourceKey<Level> getCurrent() {
        return CURRENT.get();
    }

    public static void clearCurrent() {
        CURRENT.remove();
    }
}
