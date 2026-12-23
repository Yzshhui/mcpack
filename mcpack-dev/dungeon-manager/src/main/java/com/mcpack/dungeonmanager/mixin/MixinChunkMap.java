package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidDimensions;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 拦掉副本维度的 chunk 写盘。
 *
 * 只拦 ServerLevel.save() 不够：玩家走动时 chunk 从内存卸载会走
 * ChunkMap.save(ChunkAccess) 直接写 region，绕过 level.save。
 */
@Mixin(ChunkMap.class)
public abstract class MixinChunkMap {

    @Shadow
    @Final
    ServerLevel level;

    @Unique
    private static boolean dungeonmanager$loggedBlock = false;

    @Inject(method = "save", at = @At("HEAD"), cancellable = true)
    private void dungeonmanager$blockChunkSave(ChunkAccess chunk, CallbackInfoReturnable<Boolean> cir) {
        if (RaidDimensions.isRaidDimension(this.level.dimension())
                && !RaidDimensions.keepsDisk(this.level.dimension())) {
            if (!dungeonmanager$loggedBlock) {
                dungeonmanager$loggedBlock = true;
                DungeonManager.LOGGER.info("[dungeonmanager] chunk save interception active for {}", this.level.dimension().location());
            }
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "saveAllChunks", at = @At("HEAD"), cancellable = true)
    private void dungeonmanager$blockChunkSaveAll(boolean flush, CallbackInfo ci) {
        if (RaidDimensions.isRaidDimension(this.level.dimension())
                && !RaidDimensions.keepsDisk(this.level.dimension())) {
            ci.cancel();
        }
    }
}
