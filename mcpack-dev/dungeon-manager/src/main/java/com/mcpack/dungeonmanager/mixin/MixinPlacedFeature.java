package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 副本维度里不放被隔离命名空间（汇流来世）的地物。
 *
 * <p>1.21.1 的区块装饰是 {@code ChunkGenerator#applyBiomeDecoration} 对每个 PlacedFeature 调
 * {@code placeWithBiomeCheck}，这里在 HEAD 拦；{@code level} 是生成用的 WorldGenRegion，能拿到维度。</p>
 */
@Mixin(PlacedFeature.class)
public abstract class MixinPlacedFeature {

    @Inject(method = "placeWithBiomeCheck", at = @At("HEAD"), cancellable = true)
    private void dungeonmanager$blockForeignFeature(WorldGenLevel level, ChunkGenerator generator,
            RandomSource random, BlockPos origin, CallbackInfoReturnable<Boolean> cir) {
        if (RaidContentGuard.blockFeature(level, (PlacedFeature) (Object) this)) {
            cir.setReturnValue(false);
        }
    }
}
