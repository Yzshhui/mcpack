package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * D-258：汇流的伤害飘字（{@code InfoData} → {@code InfoRenderDispatcher} → {@code NumberInfo}）
 * 只在泰拉瑞亚维度里画。
 *
 * <p>2026-12-24 试玩反馈：「wda 副本中生物被击杀和被击中出现汇流的跳数字」。
 * 渲染入口 {@code render(Level, Camera, PoseStack, MultiBufferSource, float)} 自带 {@code Level}，
 * 在 HEAD 处按维度取消，一处收掉数字 + 文本两类飘字。</p>
 *
 * <p>目标类来自汇流 jar（{@code targets} 字符串 + {@code remap = false}），编译期不依赖它。
 * 卸掉汇流时要把本条从 {@code dungeonmanager.mixins.json} 的 {@code client} 列表里删掉。</p>
 */
@Mixin(targets = "org.confluence.mod.client.info.InfoRenderDispatcher", remap = false)
public abstract class MixinConfluenceInfoGate {

    @Inject(method = "render(Lnet/minecraft/world/level/Level;Lnet/minecraft/client/Camera;"
            + "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;F)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void dungeonmanager$hideOutsideTerraria(Level level, Camera camera, PoseStack poseStack,
            MultiBufferSource bufferSource, float partialTick, CallbackInfo ci) {
        if (level != null && !RaidContentGuard.isTerrariaDimension(level.dimension())) {
            ci.cancel();
        }
    }
}
