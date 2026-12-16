package com.mcpack.dungeonmanager.dimension;

import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.LevelStem;

/**
 * 由 mixin 注入到 {@link net.minecraft.server.MinecraftServer} 的运行时维度接口。
 */
public interface IRaidServerAccessor {

    ServerLevel dungeonmanager$createRuntimeDimension(ResourceKey<Level> key, LevelStem stem, long seed);

    void dungeonmanager$removeRuntimeDimension(ResourceKey<Level> key);
}
