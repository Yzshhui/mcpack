package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.List;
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
 * 引魂灯之星飞行（D-089；D-120 加拖尾淡影）：右键后一颗暖金色的星从救援者手里沿弧线飞到墓碑
 * （2 秒）。画在世界坐标里（面向相机的菱形，外圈金、内圈白），后面拖两层更小更淡的影子当尾迹。
 */
@EventBusSubscriber(modid = DungeonManager.MODID,
        bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class SoulFlightRenderer {

    private SoulFlightRenderer() {
    }

    @SubscribeEvent
    public static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return;
        }
        List<ClientSoulFlight.Flight> flights = ClientSoulFlight.active();
        if (flights.isEmpty()) {
            return;
        }
        Camera camera = event.getCamera();
        Vec3 camPos = camera.getPosition();
        Vec3 right = new Vec3(camera.getLeftVector()).scale(-1.0D);
        Vec3 up = new Vec3(camera.getUpVector());
        long now = System.currentTimeMillis();

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-camPos.x, -camPos.y, -camPos.z);
        Matrix4f matrix = pose.last().pose();
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(RenderType.debugQuads());

        for (ClientSoulFlight.Flight f : flights) {
            float t = f.progress(now);
            float pulse = 0.70F + 0.55F * (float) Math.sin(Math.PI * t);
            // 尾迹：两个更早时刻的淡影（越小越淡），让星拖出一条光尾
            trailGhost(consumer, matrix, f.pos(Math.max(0.0F, t - 0.030F)), right, up, 0.24F * pulse);
            trailGhost(consumer, matrix, f.pos(Math.max(0.0F, t - 0.060F)), right, up, 0.16F * pulse);
            Vec3 pos = f.pos(t);
            // 外圈金
            diamond(consumer, matrix, pos, right, up, 0.34F * pulse, 1.00F, 0.82F, 0.36F, 0.92F);
            // 内圈白
            diamond(consumer, matrix, pos, right, up, 0.15F * pulse, 1.00F, 0.98F, 0.86F, 0.95F);
        }
        buffers.endBatch(RenderType.debugQuads());
        pose.popPose();
    }

    /** 尾迹淡影：只画金的一层，透明度低。 */
    private static void trailGhost(VertexConsumer consumer, Matrix4f matrix, Vec3 pos, Vec3 right, Vec3 up,
            float s) {
        diamond(consumer, matrix, pos, right, up, s, 1.00F, 0.78F, 0.32F, 0.28F);
    }

    /** 面向相机的菱形（正反各画一遍）。 */
    private static void diamond(VertexConsumer consumer, Matrix4f matrix, Vec3 center, Vec3 right, Vec3 up,
            float s, float r, float g, float b, float a) {
        Vec3 top = center.add(up.scale(s));
        Vec3 bottom = center.add(up.scale(-s));
        Vec3 east = center.add(right.scale(s));
        Vec3 west = center.add(right.scale(-s));
        point(consumer, matrix, top, r, g, b, a);
        point(consumer, matrix, east, r, g, b, a);
        point(consumer, matrix, bottom, r, g, b, a);
        point(consumer, matrix, west, r, g, b, a);
        point(consumer, matrix, top, r, g, b, a);
        point(consumer, matrix, west, r, g, b, a);
        point(consumer, matrix, bottom, r, g, b, a);
        point(consumer, matrix, east, r, g, b, a);
    }

    private static void point(VertexConsumer consumer, Matrix4f matrix, Vec3 p, float r, float g, float b, float a) {
        consumer.addVertex(matrix, (float) p.x, (float) p.y, (float) p.z).setColor(r, g, b, a);
    }
}
