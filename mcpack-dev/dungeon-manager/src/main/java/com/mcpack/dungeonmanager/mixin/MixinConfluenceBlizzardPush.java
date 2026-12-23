package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.dimension.TerrariaMixinContext;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * D-252：放行 blizzardPushesEntities 在泰拉瑞亚维度里的读取点。{@code BlizzardGameEvent.windPushEnabled()}
 * 经 GameEventSystem.tick 在 levelTick$Post 调用链里被调，维度上下文由 {@link MixinConfluenceDimContext} 维护。
 */
@Mixin(targets = "org.confluence.mod.common.gameevent.BlizzardGameEvent")
public abstract class MixinConfluenceBlizzardPush {
    @Redirect(method = "windPushEnabled()Z",
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;get()Ljava/lang/Object;", ordinal = 0),
            remap = false)
    private static Object dungeonmanager$blizzardPush(ModConfigSpec.BooleanValue receiver) {
        return TerrariaMixinContext.isTerrariaNow() ? Boolean.TRUE : receiver.get();
    }
}
