package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

/**
 * 副本维度命名与数量管理（D-016：上限 5，超了删最旧）。
 */
public final class RaidDimensions {

    public static final String PREFIX = "raid_";
    /** D-242：泰拉瑞亚长线副本的固定维度目录名（跨重启不变，正常落盘）。 */
    public static final String TERRARIA_PATH = "terraria";
    /** D-016：同时最多保留的副本维度数。 */
    public static final int MAX_DIMENSIONS = 5;

    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private static final Deque<ResourceKey<Level>> ACTIVE = new ArrayDeque<>();

    private RaidDimensions() {
    }

    public static boolean isRaidDimension(ResourceKey<?> key) {
        if (key == null) {
            return false;
        }
        ResourceLocation loc = key.location();
        return loc.getNamespace().equals(DungeonManager.MODID)
                && (loc.getPath().startsWith(PREFIX) || loc.getPath().equals(TERRARIA_PATH));
    }

    /** 泰拉瑞亚长线副本的固定维度 key（D-242 / D-243）。 */
    public static ResourceKey<Level> terrariaKey() {
        return ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, TERRARIA_PATH));
    }

    public static boolean isTerrariaKey(ResourceKey<?> key) {
        return key != null && key.location().getNamespace().equals(DungeonManager.MODID)
                && key.location().getPath().equals(TERRARIA_PATH);
    }

    /** 这一副本维度要不要写盘（D-243：只有泰拉瑞亚长线副本写盘，其它照旧不落盘）。 */
    public static boolean keepsDisk(ResourceKey<Level> key) {
        return isTerrariaKey(key);
    }

    public static ResourceKey<Level> nextKey() {
        return ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, PREFIX + NEXT_ID.getAndIncrement()));
    }

    /** 记录一个新建的副本维度；返回需要先删掉的最旧 key（没超上限返回 null）。 */
    /** 记账时不把泰拉瑞亚长线维度算进「上限 5 删最旧」（D-243：它不随别的局淘汰）。 */
    public static synchronized ResourceKey<Level> track(ResourceKey<Level> key) {
        if (isTerrariaKey(key)) {
            return null;
        }
        ACTIVE.addLast(key);
        if (ACTIVE.size() > MAX_DIMENSIONS) {
            return ACTIVE.pollFirst();
        }
        return null;
    }

    public static synchronized void untrack(ResourceKey<Level> key) {
        ACTIVE.remove(key);
    }

    public static synchronized int activeCount() {
        return ACTIVE.size();
    }

    /** 启动时清空记录（维度本身不跨存档存在）。 */
    public static synchronized void reset() {
        ACTIVE.clear();
    }
}
