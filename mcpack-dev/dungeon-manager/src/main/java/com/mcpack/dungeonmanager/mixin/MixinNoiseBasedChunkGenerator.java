package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.BiomeManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.RandomState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 雕刻阶段没有 level 参数（WorldGenRegion 有，但 ConfiguredWorldCarver#carve 只有 CarvingContext），
 * 所以在会话边界把当前维度放进 ThreadLocal，给 {@link MixinConfiguredWorldCarver} 用。
 */
@Mixin(NoiseBasedChunkGenerator.class)
public abstract class MixinNoiseBasedChunkGenerator {

    @Inject(method = "applyCarvers", at = @At("HEAD"))
    private void dungeonmanager$enterCarving(WorldGenRegion level, long seed, RandomState randomState,
            BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunk,
            GenerationStep.Carving step, CallbackInfo ci) {
        RaidContentGuard.enterCarving(level == null ? null : level.getLevel());
    }

    @Inject(method = "applyCarvers", at = @At("RETURN"))
    private void dungeonmanager$exitCarving(WorldGenRegion level, long seed, RandomState randomState,
            BiomeManager biomeManager, StructureManager structureManager, ChunkAccess chunk,
            GenerationStep.Carving step, CallbackInfo ci) {
        RaidContentGuard.exitCarving();
    }
}
