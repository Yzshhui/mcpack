package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * D-258：汇流的流星雨天空动画（{@code MeteorShowerSprite.renderMeteorShower}）只在泰拉瑞亚维度里画。
 *
 * <p>2026-12-24 试玩反馈：「基地夜晚空岛天空出现汇流的流星动画」——它内部那道维度判断认的是
 * {@code OverworldUtils.dimension()}（= 主世界），而基地空岛就在主世界，所以照常画。
 * 这里在入口按「当前客户端维度是不是泰拉瑞亚维度」再闸一层：基地/别的副本一律不画。</p>
 *
 * <p>{@code targets} 字符串 + {@code remap = false}，编译期不依赖汇流 jar；卸汇流时记得删本条。</p>
 */
@Mixin(targets = "org.confluence.mod.client.gameevent.MeteorShowerSprite", remap = false)
public abstract class MixinConfluenceSkyGate {

    @Inject(method = "renderMeteorShower(Lnet/minecraft/client/player/LocalPlayer;"
            + "Lnet/neoforged/neoforge/client/event/RenderLevelStageEvent;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void dungeonmanager$hideMeteorShowerOutsideTerraria(LocalPlayer player,
            RenderLevelStageEvent event, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && !RaidContentGuard.isTerrariaDimension(minecraft.level.dimension())) {
            ci.cancel();
        }
    }
}
