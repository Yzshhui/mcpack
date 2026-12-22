package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.net.RaidWallPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

/**
 * 副本边界的那层墙（D-033）：只在玩家离边界 {@link #VISIBLE_RANGE} 格内才画，
 * 越近越不透明，远了完全不画——这样平时看不见，也不会满屏晃眼。
 *
 * 数据由 {@link RaidWallPayload} 从服务端下发（原版边界只管渲染、管不了「只在近处可见」，
 * 而且它会挡人、贴图还会动）。
 */
@EventBusSubscriber(modid = com.mcpack.dungeonmanager.DungeonManager.MODID,
        bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class RaidWallRenderer {

    /** 超过这个距离完全不画（格）。 */
    private static final double VISIBLE_RANGE = 24.0D;

    /** 贴到脸上时的最大不透明度。 */
    private static final float MAX_ALPHA = 0.30F;

    /** 边界颜色（淡青）。 */
    private static final float RED = 0.35F;
    private static final float GREEN = 0.80F;
    private static final float BLUE = 0.95F;

    private RaidWallRenderer() {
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
        RaidWallPayload rect = ClientRaidWall.current();
        if (rect == null || rect.halfSize() <= 0) {
            // halfSize <= 0 = 这一局不设边界（D-237，第三章城市），不画墙
            return;
        }

        double camX = event.getCamera().getPosition().x;
        double camY = event.getCamera().getPosition().y;
        double camZ = event.getCamera().getPosition().z;
        double distance = rect.halfSize()
                - Math.max(Math.abs(camX - rect.centerX()), Math.abs(camZ - rect.centerZ()));
        double gap = Math.abs(distance);
        if (gap > VISIBLE_RANGE) {
            return;
        }
        float alpha = (float) (MAX_ALPHA * (1.0D - gap / VISIBLE_RANGE));
        if (alpha <= 0.02F) {
            return;
        }

        float minX = rect.centerX() - rect.halfSize();
        float maxX = rect.centerX() + rect.halfSize();
        float minZ = rect.centerZ() - rect.halfSize();
        float maxZ = rect.centerZ() + rect.halfSize();
        float y0 = minecraft.level.getMinBuildHeight();
        float y1 = minecraft.level.getMaxBuildHeight();

        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(-camX, -camY, -camZ);
        Matrix4f matrix = pose.last().pose();

        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        VertexConsumer consumer = buffers.getBuffer(RenderType.debugQuads());
        // 四面墙，各两个三角（debugQuads 是 QUADS 模式，四个点一个面）
        wall(consumer, matrix, minX, y0, minZ, minX, y1, maxZ, alpha);   // 西 (平面 x = minX)
        wall(consumer, matrix, maxX, y0, maxZ, maxX, y1, minZ, alpha);   // 东 (平面 x = maxX)
        wall(consumer, matrix, minX, y0, minZ, maxX, y1, minZ, alpha);   // 北 (平面 z = minZ)
        wall(consumer, matrix, maxX, y0, maxZ, minX, y1, maxZ, alpha);   // 南 (平面 z = maxZ)
        buffers.endBatch(RenderType.debugQuads());

        pose.popPose();
    }

    /**
     * 画一片竖墙：从 (ax, y0) 到 (bx, y1) 的直线沿垂直方向拉满。
     * 两个点来自边界的同一条边，高度方向从 y0 到 y1。
     */
    private static void wall(VertexConsumer consumer, Matrix4f matrix,
            float ax, float ay, float az, float bx, float by, float bz, float alpha) {
        consumer.addVertex(matrix, ax, ay, az).setColor(RED, GREEN, BLUE, alpha);
        consumer.addVertex(matrix, bx, ay, bz).setColor(RED, GREEN, BLUE, alpha);
        consumer.addVertex(matrix, bx, by, bz).setColor(RED, GREEN, BLUE, alpha);
        consumer.addVertex(matrix, ax, by, az).setColor(RED, GREEN, BLUE, alpha);
    }
}
