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
        return loc.getNamespace().equals(DungeonManager.MODID) && loc.getPath().startsWith(PREFIX);
    }

    public static ResourceKey<Level> nextKey() {
        return ResourceKey.create(Registries.DIMENSION,
                ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, PREFIX + NEXT_ID.getAndIncrement()));
    }

    /** 记录一个新建的副本维度；返回需要先删掉的最旧 key（没超上限返回 null）。 */
    public static synchronized ResourceKey<Level> track(ResourceKey<Level> key) {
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
