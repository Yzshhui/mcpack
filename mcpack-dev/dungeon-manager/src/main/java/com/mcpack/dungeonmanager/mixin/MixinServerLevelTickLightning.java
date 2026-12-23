package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import com.mcpack.dungeonmanager.dimension.TerrariaMixinContext;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * D-252：为 {@link MixinConfluenceLightning} 的 {@code modifyFrequency} 预设维度上下文。
 *
 * <p>{@code ServerLevelMixin.modifyFrequency(int)} 无 ServerLevel 入参（{@code @ModifyArg} 注入到
 * {@code tickChunk}），无法自取维度。在 {@code tickChunk} HEAD 按 {@code this.dimension()} 设上下文、
 * RETURN 清，保证 {@code @ModifyArg}（先于方法体执行）和 {@code @WrapOperation}（方法体内执行）
 * 都看得到泰拉瑞亚维度标记。</p>
 *
 * <p>只设/清 {@link TerrariaMixinContext}，不 cancel、不改返回值——tickChunk 照常跑。</p>
 */
@Mixin(ServerLevel.class)
public abstract class MixinServerLevelTickLightning {

    @Inject(method = "tickChunk", at = @At("HEAD"))
    private void dungeonmanager$enterTickChunk(CallbackInfo ci) {
        ServerLevel self = (ServerLevel) (Object) this;
        TerrariaMixinContext.setTerraria(RaidContentGuard.isTerrariaDimension(self.dimension()));
    }

    @Inject(method = "tickChunk", at = @At("RETURN"))
    private void dungeonmanager$exitTickChunk(CallbackInfo ci) {
        TerrariaMixinContext.clear();
    }
}
