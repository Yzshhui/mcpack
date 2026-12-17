package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.net.RaidGravePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 墓碑方向指引（D-120，取代 D-073 的 3D 箭头贴片）：手持引魂灯且同维度有人等救时，
 * 从玩家身前每隔几个 tick 飘出一颗金色星屑，沿直线朝墓碑方向飞去——一串光点指路。
 *
 * <p>纯客户端粒子（{@code level.addParticle}），不建渲染层、不每帧算、不发包、不碰服务端；
 * 每 4 tick 一颗（5 颗/秒），END_ROD 寿命约 3 秒 → 同时最多 ~20 颗在飞，关掉墓碑同步后自然停。
 * 初速按距离缩放（END_ROD 每 tick ×0.91 减速，总行程 ≈ 11 倍初速），星屑大致停在墓碑附近而不是穿过去。</p>
 */
@EventBusSubscriber(modid = DungeonManager.MODID,
        bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class RaidGraveGuide {

    /** 每隔几个客户端 tick 放一颗星屑。 */
    private static final int EMIT_EVERY_TICKS = 4;
    /** 初速上限 / 下限（格/tick）。 */
    private static final double MAX_SPEED = 0.70D;
    private static final double MIN_SPEED = 0.06D;
    /** END_ROD 摩擦 0.91 → 总行程约 11 倍初速；用 10.5 留点余量。 */
    private static final double REACH_DISTANCE = 10.5D;
    /** 离墓碑多近就不放了（已经在墓碑边上）。 */
    private static final double NEAR_DIST = 2.0D;

    private static int counter;

    private RaidGraveGuide() {
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.isPaused()) {
            counter = 0;
            return;
        }
        RaidGravePayload grave = ClientRaidGrave.current();
        if (grave == null) {
            counter = 0;
            return;
        }
        if (++counter % EMIT_EVERY_TICKS != 0) {
            return;
        }
        Vec3 eye = minecraft.player.getEyePosition();
        Vec3 look = minecraft.player.getViewVector(1.0F);
        // 从身前偏下一点出来（灯在手里的位置）
        Vec3 anchor = eye.add(look.scale(0.8D)).add(0.0D, -0.2D, 0.0D);
        Vec3 target = new Vec3(grave.x() + 0.5D, grave.y() + 1.0D, grave.z() + 0.5D);
        Vec3 to = target.subtract(anchor);
        double dist = to.length();
        if (dist < NEAR_DIST) {
            return;
        }
        double speed = Math.max(MIN_SPEED, Math.min(MAX_SPEED, dist / REACH_DISTANCE));
        double ux = to.x / dist;
        double uy = to.y / dist;
        double uz = to.z / dist;
        RandomSource rand = minecraft.level.random;
        double jx = (rand.nextDouble() - 0.5D) * 0.10D;
        double jy = (rand.nextDouble() - 0.5D) * 0.10D;
        double jz = (rand.nextDouble() - 0.5D) * 0.10D;
        minecraft.level.addParticle(ParticleTypes.END_ROD,
                anchor.x + jx, anchor.y + jy, anchor.z + jz,
                ux * speed, uy * speed, uz * speed);
    }
}
