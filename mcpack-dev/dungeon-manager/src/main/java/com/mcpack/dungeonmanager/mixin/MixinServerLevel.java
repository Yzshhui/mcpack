package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.List;
import java.util.concurrent.Executor;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.util.ProgressListener;
import net.minecraft.world.RandomSequences;
import net.minecraft.world.level.CustomSpawner;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;
import net.minecraft.world.level.storage.ServerLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 标记运行时副本维度，并拦掉它的写盘（D-016：不落盘）。
 */
@Mixin(ServerLevel.class)
public abstract class MixinServerLevel {

    @Unique
    private boolean dungeonmanager$isRaid;

    /** D-243：泰拉瑞亚长线副本正常落盘（只有它写盘，其它副本维度照旧不落盘）。 */
    @Unique
    private boolean dungeonmanager$keepDisk;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void dungeonmanager$markRaid(MinecraftServer server, Executor executor, LevelStorageAccess storage,
                                         ServerLevelData levelData, ResourceKey<Level> dimension, LevelStem stem,
                                         ChunkProgressListener listener, boolean isDebug, long seed,
                                         List<CustomSpawner> spawners, boolean tickTime,
                                         RandomSequences randomSequences, CallbackInfo ci) {
        this.dungeonmanager$isRaid = com.mcpack.dungeonmanager.dimension.RaidDimensions.isRaidDimension(dimension);
        this.dungeonmanager$keepDisk = com.mcpack.dungeonmanager.dimension.RaidDimensions.keepsDisk(dimension);
        if (this.dungeonmanager$isRaid) {
            DungeonManager.LOGGER.info("[dungeonmanager] runtime raid level created: {} (seed {})", dimension.location(), seed);
        }
    }

    @Inject(method = "save", at = @At("HEAD"), cancellable = true)
    private void dungeonmanager$blockSave(ProgressListener listener, boolean flush, boolean skip,
                                          CallbackInfo ci) {
        if (this.dungeonmanager$isRaid && !this.dungeonmanager$keepDisk) {
            ci.cancel();
        }
    }
}
