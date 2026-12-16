package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.net.RaidGravePayload;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * 墓碑方向箭头（D-072）：手持复活图腾时，在视野前方 2.6 格处浮着一个 3D 箭头，
 * 指向队友墓碑的方向（按相机平面投影算角度，随视角转）。
 *
 * <p>不是 HUD：画在世界坐标里、跟着相机走，所以看起来是悬在前面的一个立体箭头，
 * 而不是贴在屏幕上的一层 2D 图标。</p>
 */
@EventBusSubscriber(modid = DungeonManager.MODID,
        bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class RaidGraveArrowRenderer {

    /** 箭头离相机多远（格）。 */
    private static final double DISTANCE = 2.6D;

    /** 箭头颜色（金色）。 */
    private static final float RED = 1.00F;
    private static final float GREEN = 0.80F;
    private static final float BLUE = 0.25F;
    private static final float ALPHA = 0.85F;

    private RaidGraveArrowRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        RaidGravePayload grave = ClientRaidGrave.current();
        if (grave == null) {
            return;
        }

        Camera camera = event.getCamera();
        Vec3 camPos = camera.getPosition();
        Vec3 target = new Vec3(grave.x() + 0.5D, grave.y() + 1.0D, grave.z() + 0.5D);
        Vec3 toTarget = target.subtract(camPos);
        double length = toTarget.length();
        if (length < 1.0E-3D) {
            return;
        }
        Vec3 dir = toTarget.scale(1.0D / length);

        Vec3 forward = new Vec3(camera.getLookVector());
        Vec3 up = new Vec3(camera.getUpVector());
        Vec3 right = new Vec3(camera.getLeftVector()).scale(-1.0D);

        // 把 3D 方向投到相机的视平面上，得到「在屏幕上往哪指」的二维方向
        double dx = dir.dot(right);
        double dy = dir.dot(up);
        double plane = Math.sqrt(dx * dx + dy * dy);
        if (plane < 0.05D) {
            // 目标几乎在正前 / 正后方：正前就朝上指，正后就朝下指（靠后退也能看出来）
            dx = 0.0D;
            dy = dir.dot(forward) >= 0.0D ? 1.0D : -1.0D;
            plane = 1.0D;
        }
        Vec3 axis = right.scale(dx / plane).add(up.scale(dy / plane));   // 箭头的指向
        Vec3 perp = right.scale(-dy / plane).add(up.scale(dx / plane));  // 垂直于指向

        Vec3 anchor = camPos.add(forward.scale(DISTANCE));

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-camPos.x, -camPos.y, -camPos.z);
        Matrix4f matrix = pose.last().pose();

        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(RenderType.debugQuads());
        // 箭身（正反各画一遍，debugQuads 开背面剔除的话也看得见）
        quad(consumer, matrix, anchor, axis, perp, -0.42, -0.055, 0.04, -0.055, 0.04, 0.055, -0.42, 0.055);
        quad(consumer, matrix, anchor, axis, perp, -0.42, 0.055, 0.04, 0.055, 0.04, -0.055, -0.42, -0.055);
        // 箭头（第四点与第三点重合 = 退化三角形）
        quad(consumer, matrix, anchor, axis, perp, 0.04, -0.17, 0.04, 0.17, 0.30, 0.0, 0.30, 0.0);
        quad(consumer, matrix, anchor, axis, perp, 0.30, 0.0, 0.30, 0.0, 0.04, 0.17, 0.04, -0.17);
        buffers.endBatch(RenderType.debugQuads());

        pose.popPose();
    }

    /** 在 anchor 所在的视平面上画一个四边形：点用 (沿 axis, 沿 perp) 的局部坐标给。 */
    private static void quad(VertexConsumer consumer, Matrix4f matrix, Vec3 anchor, Vec3 axis, Vec3 perp,
            double u1, double v1, double u2, double v2, double u3, double v3, double u4, double v4) {
        point(consumer, matrix, anchor, axis, perp, u1, v1);
        point(consumer, matrix, anchor, axis, perp, u2, v2);
        point(consumer, matrix, anchor, axis, perp, u3, v3);
        point(consumer, matrix, anchor, axis, perp, u4, v4);
    }

    private static void point(VertexConsumer consumer, Matrix4f matrix, Vec3 anchor, Vec3 axis, Vec3 perp,
            double u, double v) {
        Vec3 p = anchor.add(axis.scale(u)).add(perp.scale(v));
        consumer.addVertex(matrix, (float) p.x, (float) p.y, (float) p.z).setColor(RED, GREEN, BLUE, ALPHA);
    }
}
