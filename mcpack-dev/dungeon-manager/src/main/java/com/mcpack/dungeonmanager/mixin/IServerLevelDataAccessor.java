package com.mcpack.dungeonmanager.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.storage.ServerLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 拿 {@link ServerLevel} 的私有 {@code serverLevelData} 字段，
 * 用于给运行时维度构造 {@code DerivedLevelData}。
 */
@Mixin(ServerLevel.class)
public interface IServerLevelDataAccessor {

    @Accessor("serverLevelData")
    ServerLevelData dungeonmanager$getServerLevelData();
}
