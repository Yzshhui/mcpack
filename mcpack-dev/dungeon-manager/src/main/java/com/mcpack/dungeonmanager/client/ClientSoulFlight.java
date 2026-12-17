package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.net.RaidSoulFlightPayload;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 引魂灯之星飞向墓碑（D-089；D-120 放慢 + 加粒子）：纯客户端状态。
 * 收到 {@link RaidSoulFlightPayload} 后记一发飞行，渲染在 {@link SoulFlightRenderer}；
 * 途中每 2 个客户端 tick 放一颗尾星，到点清掉并在墓碑上炸一圈粒子（20 tick/秒 → 2 秒飞行共约 20 颗尾星）。
 */
@EventBusSubscriber(modid = DungeonManager.MODID,
        bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ClientSoulFlight {

    /** 飞行途中撒尾星的间隔（客户端 tick）。 */
    private static final int TRAIL_EVERY_TICKS = 2;

    /** 飞行进度多久算到了（毫秒）。 */
    public static final class Flight {
        final Vec3 start;
        final Vec3 target;
        final long startMs;
        final long durMs;
        /** 起手的粒子放没放过（D-120）。 */
        boolean puffed;

        Flight(Vec3 start, Vec3 target, long startMs, long durMs) {
            this.start = start;
            this.target = target;
            this.startMs = startMs;
            this.durMs = durMs;
        }

        float progress(long nowMs) {
            return Math.max(0.0F, Math.min(1.0F, (float) (nowMs - startMs) / (float) durMs));
        }

        /** 沿弧线插值：中间略微往上抬。 */
        Vec3 pos(float t) {
            double lift = Math.sin(Math.PI * t) * 1.1D;
            return start.lerp(target, t).add(0.0D, lift, 0.0D);
        }
    }

    private static final List<Flight> FLIGHTS = new CopyOnWriteArrayList<>();
    private static int tickCounter;

    private ClientSoulFlight() {
    }

    public static void accept(RaidSoulFlightPayload p) {
        BlockPos grave = BlockPos.of(p.gravePos());
        long now = System.currentTimeMillis();
        long dur = Math.max(1, p.ticks()) * 50L;
        FLIGHTS.add(new Flight(
                new Vec3(p.sx(), p.sy(), p.sz()),
                new Vec3(grave.getX() + 0.5D, grave.getY() + 1.15D, grave.getZ() + 0.5D),
                now, dur));
    }

    /** 渲染读这个列表；为空就不用画。 */
    public static List<Flight> active() {
        return FLIGHTS;
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            FLIGHTS.clear();
            tickCounter = 0;
            return;
        }
        if (FLIGHTS.isEmpty()) {
            tickCounter = 0;
            return;
        }
        tickCounter++;
        boolean paused = minecraft.isPaused();
        boolean trailNow = !paused && tickCounter % TRAIL_EVERY_TICKS == 0;
        long now = System.currentTimeMillis();
        for (Flight f : List.copyOf(FLIGHTS)) {
            if (now - f.startMs >= f.durMs) {
                FLIGHTS.remove(f);
                burst(minecraft, f.target);
                continue;
            }
            if (paused) {
                continue;
            }
            if (!f.puffed) {
                f.puffed = true;
                puff(minecraft, f.start);
            } else if (trailNow) {
                trail(minecraft, f.pos(f.progress(now)));
            }
        }
    }

    /** 起手：星离开手里的那点碎光。 */
    private static void puff(Minecraft minecraft, Vec3 p) {
        if (minecraft.level == null) {
            return;
        }
        RandomSource rand = minecraft.level.random;
        for (int i = 0; i < 5; i++) {
            double angle = i * (Math.PI * 2.0D / 5.0D);
            double dx = Math.cos(angle) * 0.08D;
            double dz = Math.sin(angle) * 0.08D;
            minecraft.level.addParticle(ParticleTypes.END_ROD,
                    p.x + dx, p.y + 0.04D * (i % 2), p.z + dz, dx * 4.0D, 0.02D, dz * 4.0D);
        }
        minecraft.level.addParticle(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 0.0D, 0.02D, 0.0D);
        if (rand.nextInt(2) == 0) {
            minecraft.level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                    p.x + (rand.nextDouble() - 0.5D) * 0.12D, p.y, p.z + (rand.nextDouble() - 0.5D) * 0.12D,
                    0.0D, 0.03D, 0.0D);
        }
    }

    /** 飞行尾星：每颗带一点随机横漂，像是星拖出来的光尘。 */
    private static void trail(Minecraft minecraft, Vec3 p) {
        if (minecraft.level == null) {
            return;
        }
        RandomSource rand = minecraft.level.random;
        double jx = (rand.nextDouble() - 0.5D) * 0.14D;
        double jy = (rand.nextDouble() - 0.5D) * 0.14D;
        double jz = (rand.nextDouble() - 0.5D) * 0.14D;
        minecraft.level.addParticle(ParticleTypes.END_ROD,
                p.x + jx, p.y + jy, p.z + jz,
                jx * 0.4D, 0.01D + rand.nextDouble() * 0.02D, jz * 0.4D);
        if (rand.nextInt(3) == 0) {
            minecraft.level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                    p.x - jx * 0.5D, p.y - jy * 0.5D, p.z - jz * 0.5D, 0.0D, 0.015D, 0.0D);
        }
    }

    /** 星落到墓碑上：内外两圈末地烛光点 + 几颗电火花 + 一下闪光。 */
    private static void burst(Minecraft minecraft, Vec3 p) {
        if (minecraft.level == null) {
            return;
        }
        RandomSource rand = minecraft.level.random;
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 6.0D;
            double dx = Math.cos(angle) * 0.35D;
            double dz = Math.sin(angle) * 0.35D;
            minecraft.level.addParticle(ParticleTypes.END_ROD,
                    p.x + dx, p.y + 0.08D * (i % 3), p.z + dz, dx * 0.12D, 0.08D, dz * 0.12D);
        }
        for (int i = 0; i < 8; i++) {
            double angle = (i + 0.5D) * Math.PI / 4.0D;
            double dx = Math.cos(angle) * 0.55D;
            double dz = Math.sin(angle) * 0.55D;
            minecraft.level.addParticle(ParticleTypes.END_ROD,
                    p.x + dx, p.y + 0.15D, p.z + dz, dx * 0.06D, 0.05D, dz * 0.06D);
        }
        for (int i = 0; i < 6; i++) {
            minecraft.level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                    p.x + (rand.nextDouble() - 0.5D) * 0.4D,
                    p.y + rand.nextDouble() * 0.5D,
                    p.z + (rand.nextDouble() - 0.5D) * 0.4D,
                    0.0D, 0.04D, 0.0D);
        }
        minecraft.level.addParticle(ParticleTypes.FLASH, p.x, p.y, p.z, 0.0D, 0.0D, 0.0D);
    }

    public static void reset() {
        FLIGHTS.clear();
        tickCounter = 0;
    }
}
