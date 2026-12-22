package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.CarvingMask;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.levelgen.Aquifer;
import net.minecraft.world.level.levelgen.carver.CarvingContext;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 副本维度里不跑被隔离命名空间（汇流来世）的洞穴雕刻。
 * 维度由 {@link MixinNoiseBasedChunkGenerator} 在进 applyCarvers 时塞进 ThreadLocal。
 */
@Mixin(ConfiguredWorldCarver.class)
public abstract class MixinConfiguredWorldCarver {

    @Inject(method = "carve", at = @At("HEAD"), cancellable = true)
    private void dungeonmanager$blockForeignCarver(CarvingContext context, ChunkAccess chunk,
            Function<BlockPos, Holder<Biome>> biomeGetter, RandomSource random, Aquifer aquifer,
            net.minecraft.world.level.ChunkPos chunkPos, CarvingMask mask,
            CallbackInfoReturnable<Boolean> cir) {
        if (RaidContentGuard.blockCarver((ConfiguredWorldCarver<?>) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
