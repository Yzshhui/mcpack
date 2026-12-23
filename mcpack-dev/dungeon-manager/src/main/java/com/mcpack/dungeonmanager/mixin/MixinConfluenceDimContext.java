package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import com.mcpack.dungeonmanager.dimension.TerrariaMixinContext;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** D-252：{@code TickEvents.levelTick$Post} 全程挂「当前是不是泰拉瑞亚维度」上下文（存 {@link TerrariaMixinContext}）。 */
@Mixin(targets = "org.confluence.mod.common.event.game.TickEvents")
public abstract class MixinConfluenceDimContext {

    @Inject(remap = false, method = "levelTick$Post(Lnet/neoforged/neoforge/event/tick/LevelTickEvent$Post;)V", at = @At("HEAD"))
    private static void dungeonmanager$enter(LevelTickEvent.Post e, CallbackInfo ci) {
        TerrariaMixinContext.setTerraria(RaidContentGuard.isTerrariaDimension(e.getLevel().dimension()));
    }

    @Inject(remap = false, method = "levelTick$Post(Lnet/neoforged/neoforge/event/tick/LevelTickEvent$Post;)V", at = @At("RETURN"))
    private static void dungeonmanager$exit(LevelTickEvent.Post e, CallbackInfo ci) {
        TerrariaMixinContext.clear();
    }
}
