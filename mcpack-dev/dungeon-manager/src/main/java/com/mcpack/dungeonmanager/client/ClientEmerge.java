package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.net.RaidEmergePayload;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 粒子汇成人形（D-123）：引魂灯之星落到墓碑后，服务端先发 {@link RaidEmergePayload}
 * （被救的人这一秒里还是观战 = 没实体、不掉血、不拉仇恨），客户端按一张人形骨架采样表
 * 从脚到头把 32 颗光点逐个放到骨架位置（外加几颗绕圈飘进来的小火花），最后一闪；
 * 服务端倒计时 20 tick 汇完才把人切成生存、放到这个点上。
 *
 * <p>纯客户端粒子（{@code level.addParticle}），只在 {@link ClientTickEvent.Post} 里按时间表放，
 * 不建渲染层、不每帧算、不发包；一次复活合计约 55 颗（32 骨架 + 起手绕圈几颗 + 汇完一圈 + 闪光）。
 * 骨架点相对脚底（x 右、y 上、z 前），按从下往上排。</p>
 */
@EventBusSubscriber(modid = DungeonManager.MODID,
        bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ClientEmerge {

    /** 人形骨架采样点：腿 8 → 胯 2 → 躯干 4 → 肩 4 → 手臂 8 → 头 6 = 32 点（每点一颗粒子）。 */
    private static final double[][] POINTS = {
            // 左腿 / 右腿
            {-0.14D, 0.62D, 0.0D}, {-0.15D, 0.42D, 0.0D}, {-0.16D, 0.22D, 0.0D}, {-0.16D, 0.06D, 0.0D},
            {0.14D, 0.62D, 0.0D}, {0.15D, 0.42D, 0.0D}, {0.16D, 0.22D, 0.0D}, {0.16D, 0.06D, 0.0D},
            // 胯
            {-0.12D, 0.80D, 0.0D}, {0.12D, 0.80D, 0.0D},
            // 躯干（腰 → 胸 → 颈）
            {0.0D, 0.95D, 0.0D}, {0.0D, 1.12D, 0.0D}, {0.0D, 1.30D, 0.0D}, {0.0D, 1.45D, 0.0D},
            // 肩
            {-0.26D, 1.42D, 0.0D}, {-0.12D, 1.46D, 0.0D}, {0.12D, 1.46D, 0.0D}, {0.26D, 1.42D, 0.0D},
            // 左臂 / 右臂
            {-0.33D, 1.30D, 0.0D}, {-0.38D, 1.12D, 0.0D}, {-0.42D, 0.94D, 0.0D}, {-0.44D, 0.78D, 0.0D},
            {0.33D, 1.30D, 0.0D}, {0.38D, 1.12D, 0.0D}, {0.42D, 0.94D, 0.0D}, {0.44D, 0.78D, 0.0D},
            // 头（半径 0.14 的圈）
            {0.14D, 1.68D, 0.0D}, {0.07D, 1.80D, 0.0D}, {-0.07D, 1.80D, 0.0D},
            {-0.14D, 1.68D, 0.0D}, {-0.07D, 1.56D, 0.0D}, {0.07D, 1.56D, 0.0D},
    };

    private static final class Emerge {
        final Vec3 feet;
        final long startMs;
        final long durMs;
        int emitted;
        int swirls;
        long lastSwirlMs;

        Emerge(Vec3 feet, long startMs, long durMs) {
            this.feet = feet;
            this.startMs = startMs;
            this.durMs = durMs;
        }

        /** 第 i 个骨架点在这一刻放出来（从脚到头，最晚 0.65 倍时长）。 */
        long spawnAt(int i) {
            int n = POINTS.length;
            return startMs + (long) (durMs * (0.05D + 0.60D * i / (double) (n - 1)));
        }
    }

    private static final List<Emerge> EMERGES = new CopyOnWriteArrayList<>();

    private ClientEmerge() {
    }

    public static void accept(RaidEmergePayload p) {
        EMERGES.add(new Emerge(new Vec3(p.x(), p.y(), p.z()),
                System.currentTimeMillis(), Math.max(1, p.ticks()) * 50L));
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            EMERGES.clear();
            return;
        }
        if (EMERGES.isEmpty()) {
            return;
        }
        if (minecraft.isPaused()) {
            return;
        }
        long now = System.currentTimeMillis();
        RandomSource rand = minecraft.level.random;
        for (Emerge em : List.copyOf(EMERGES)) {
            if (now - em.startMs >= em.durMs) {
                EMERGES.remove(em);
                complete(minecraft, em.feet, rand);
                continue;
            }
            // 每 3 tick 一颗小火花从人形四周往中心飘（汇的动感；最多 7 颗）
            if (em.swirls < 7 && now - em.lastSwirlMs >= 150L) {
                em.lastSwirlMs = now;
                em.swirls++;
                swirl(minecraft, em.feet, rand);
            }
            while (em.emitted < POINTS.length && now >= em.spawnAt(em.emitted)) {
                double[] pt = POINTS[em.emitted++];
                minecraft.level.addParticle(ParticleTypes.END_ROD,
                        em.feet.x + pt[0], em.feet.y + pt[1], em.feet.z + pt[2],
                        0.0D, 0.0D, 0.0D);
            }
        }
    }

    /** 从人形中心四周 0.6–0.95 格处朝中心飘的一颗小火花。 */
    private static void swirl(Minecraft minecraft, Vec3 feet, RandomSource rand) {
        Vec3 center = feet.add(0.0D, 0.95D, 0.0D);
        double angle = rand.nextDouble() * Math.PI * 2.1D;
        double yOff = (rand.nextDouble() - 0.5D) * 0.9D;
        double r = 0.6D + rand.nextDouble() * 0.35D;
        double ox = Math.cos(angle) * r;
        double oz = Math.sin(angle) * r;
        double sx = center.x + ox;
        double sy = center.y + yOff;
        double sz = center.z + oz;
        // 指向中心，初速 × 0.091 的行程 → 大约 1 秒飘进人形里（END_ROD 摩擦 0.91，总行程 ≈ 11 倍初速）
        double dx = center.x - sx;
        double dy = center.y - sy;
        double dz = center.z - sz;
        minecraft.level.addParticle(ParticleTypes.ELECTRIC_SPARK, sx, sy, sz,
                dx * 0.0909D, dy * 0.0909D, dz * 0.0909D);
    }

    /** 汇完（人被放下来）那一刻：胸口一闪 + 脚边一圈光点 + 几颗火苗往上飘。 */
    private static void complete(Minecraft minecraft, Vec3 feet, RandomSource rand) {
        if (minecraft.level == null) {
            return;
        }
        minecraft.level.addParticle(ParticleTypes.FLASH,
                feet.x, feet.y + 1.0D, feet.z, 0.0D, 0.0D, 0.0D);
        for (int i = 0; i < 10; i++) {
            double angle = i * Math.PI / 5.0D;
            double dx = Math.cos(angle) * 0.42D;
            double dz = Math.sin(angle) * 0.42D;
            minecraft.level.addParticle(ParticleTypes.END_ROD,
                    feet.x + dx, feet.y + 0.06D * (i % 2), feet.z + dz, dx * 0.10D, 0.05D, dz * 0.10D);
        }
        for (int i = 0; i < 5; i++) {
            minecraft.level.addParticle(ParticleTypes.ELECTRIC_SPARK,
                    feet.x + (rand.nextDouble() - 0.5D) * 0.3D,
                    feet.y + 0.3D + rand.nextDouble() * 0.9D,
                    feet.z + (rand.nextDouble() - 0.5D) * 0.3D,
                    0.0D, 0.05D, 0.0D);
        }
    }
}
