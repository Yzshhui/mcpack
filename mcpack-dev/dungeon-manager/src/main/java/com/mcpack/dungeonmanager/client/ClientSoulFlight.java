package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.net.RaidSoulFlightPayload;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 引魂灯之星飞向墓碑（D-089）：纯客户端状态。
 * 收到 {@link RaidSoulFlightPayload} 后记一发飞行，渲染在 {@link SoulFlightRenderer}；
 * 飞行时间到了由这里清掉并在墓碑上炸一下粒子。
 */
@EventBusSubscriber(modid = DungeonManager.MODID,
        bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ClientSoulFlight {

    /** 飞行进度多久算到了（毫秒）。 */
    public static final class Flight {
        final Vec3 start;
        final Vec3 target;
        final long startMs;
        final long durMs;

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
            return;
        }
        if (FLIGHTS.isEmpty()) {
            return;
        }
        long now = System.currentTimeMillis();
        for (Flight f : List.copyOf(FLIGHTS)) {
            if (now - f.startMs >= f.durMs) {
                FLIGHTS.remove(f);
                burst(minecraft, f.target);
            }
        }
    }

    /** 星落到墓碑上：一圈末地烛光点 + 一下闪光。 */
    private static void burst(Minecraft minecraft, Vec3 p) {
        if (minecraft.level == null) {
            return;
        }
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 6.0D;
            double dx = Math.cos(angle) * 0.35D;
            double dz = Math.sin(angle) * 0.35D;
            minecraft.level.addParticle(ParticleTypes.END_ROD,
                    p.x + dx, p.y + 0.08D * (i % 3), p.z + dz, dx * 0.12D, 0.08D, dz * 0.12D);
        }
        minecraft.level.addParticle(ParticleTypes.FLASH, p.x, p.y, p.z, 0.0D, 0.0D, 0.0D);
    }

    public static void reset() {
        FLIGHTS.clear();
    }
}
