package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 撤离舱（D-027）：副本维度里的出生点 + 撤离点。
 *
 * 不走 worldgen——维度建好后直接程序化搭一个方舱，摆到指定的 (x, z) 地表上，
 * 保证 100% 存在、坐标确定、出生点就在里面。位置由 {@link RaidPlacement} 按目标结构算出来
 * （D-032：舱体和出生点贴着结构摆，不再是维度原点）。
 *
 * 不可破坏：舱体范围记成 AABB，{@code BlockEvent.BreakEvent} 命中就取消。
 */
public final class RaidPod {

    private static final int RADIUS = 3;
    private static final int WALL_TOP = 4;
    private static final int ROOF = 5;
    private static final int FOUNDATION = 3;

    /** 舱体的垂直基准（地板那一层）、中心柱坐标与保护范围。 */
    private record Pod(int centerX, int centerZ, int baseY, AABB box) {
    }

    private static final Map<ResourceKey<Level>, Pod> PODS = new ConcurrentHashMap<>();

    private RaidPod() {
    }

    /** 在维度原点搭仓（找不到结构时的回退）。 */
    public static Vec3 build(ServerLevel level) {
        return build(level, 0, 0);
    }

    /**
     * 在 (centerX, centerZ) 这根柱子的地表上搭撤离舱，返回玩家出生点。
     * {@code preferredBaseY >= 0} 时直接用它当地板高度（浮空岛维度摆位算好的），不再查高度图。
     */
    public static Vec3 build(ServerLevel level, int centerX, int centerZ) {
        return build(level, centerX, centerZ, -1);
    }

    public static Vec3 build(ServerLevel level, int centerX, int centerZ, int preferredBaseY) {
        long tChunk = System.nanoTime();
        // 必须先强制生成这根柱子所在的区块：刚建好的维度里 heightmap 还是空的，
        // getHeight 会返回最小建造高度（实测踩过：舱体整个埋到 y=-53 地下）
        level.getChunk(centerX >> 4, centerZ >> 4);
        long chunkMs = (System.nanoTime() - tChunk) / 1_000_000L;
        int base = preferredBaseY >= 0 ? preferredBaseY : findBaseY(level, centerX, centerZ);

        BlockState hull = DungeonManager.POD_HULL.get().defaultBlockState();
        BlockState window = DungeonManager.POD_GLASS.get().defaultBlockState();
        long tBlocks = System.nanoTime();

        // 地基 / 地板 / 裙边 / 内部清空 / 顶盖
        for (int x = -RADIUS - 1; x <= RADIUS + 1; x++) {
            for (int z = -RADIUS - 1; z <= RADIUS + 1; z++) {
                boolean skirt = Math.abs(x) > RADIUS || Math.abs(z) > RADIUS;
                if (skirt) {
                    // 外扩一圈的裙摆，给方盒子一点厚度
                    set(level, centerX + x, base - 1, centerZ + z, hull);
                    continue;
                }
                for (int y = base - FOUNDATION; y < base - 1; y++) {
                    set(level, centerX + x, y, centerZ + z, Blocks.STONE.defaultBlockState());
                }
                set(level, centerX + x, base - 1, centerZ + z, Blocks.SMOOTH_STONE.defaultBlockState());
                set(level, centerX + x, base, centerZ + z, floorBlock(x, z));
                for (int y = base + 1; y <= base + WALL_TOP; y++) {
                    set(level, centerX + x, y, centerZ + z, Blocks.AIR.defaultBlockState());
                }
                set(level, centerX + x, base + ROOF, centerZ + z, roofBlock(x, z, hull));
            }
        }

        // 四壁：底圈/顶圈/四角是外壳，中间两圈开深色观察窗；正面中间留门洞
        for (int y = base + 1; y <= base + WALL_TOP; y++) {
            boolean topRing = y == base + WALL_TOP;
            for (int x = -RADIUS; x <= RADIUS; x++) {
                for (int z = -RADIUS; z <= RADIUS; z++) {
                    boolean edge = Math.abs(x) == RADIUS || Math.abs(z) == RADIUS;
                    if (!edge) {
                        continue;
                    }
                    boolean corner = Math.abs(x) == RADIUS && Math.abs(z) == RADIUS;
                    boolean doorway = z == RADIUS && Math.abs(x) <= 1 && y <= base + 2;
                    BlockState state = doorway
                            ? Blocks.AIR.defaultBlockState()
                            : (corner || topRing || y == base + 1) ? hull : window;
                    set(level, centerX + x, y, centerZ + z, state);
                }
            }
        }

        // 天线：顶部中央两根末地烛，远处一眼能看到
        set(level, centerX, base + ROOF + 1, centerZ, Blocks.END_ROD.defaultBlockState());
        set(level, centerX, base + ROOF + 2, centerZ, Blocks.END_ROD.defaultBlockState());

        // 中央控制台（交互方块）
        set(level, centerX, base + 1, centerZ, DungeonManager.RAID_PORTAL.get().defaultBlockState());

        if (level.dimensionType().hasCeiling()) {
            clearNetherDoorway(level, centerX, centerZ, base);
        }

        AABB box = new AABB(centerX - RADIUS - 1, base - FOUNDATION, centerZ - RADIUS - 1,
                centerX + RADIUS + 2, base + ROOF + 3, centerZ + RADIUS + 2);
        PODS.put(level.dimension(), new Pod(centerX, centerZ, base, box));

        Vec3 spawn = new Vec3(centerX + 0.5D, base + 1, centerZ + 1.5D);
        DungeonManager.LOGGER.info(
                "[dungeonmanager] extraction pod built in {} at ({}, {}, {}) (spawn {}, chunk {} ms, blocks {} ms)",
                level.dimension().location(), centerX, base, centerZ, spawn,
                chunkMs, (System.nanoTime() - tBlocks) / 1_000_000L);
        return spawn;
    }

    /** 下界舱底优先高度带：地狱中部（避开底层岩浆海和顶棚/倒挂地形）。 */
    private static final int NETHER_POD_MID_LOW = 48;
    private static final int NETHER_POD_MID_HIGH = 80;
    /** 下界中部找不到 7 格净空时，以这个高度为中心上下扩着找；再找不到就落在这里当浮空平台。 */
    private static final int NETHER_POD_FALLBACK_Y = 64;
    private static final int NETHER_POD_SEARCH_MIN = 40;
    private static final int NETHER_POD_SEARCH_MAX = 108;

    /** 从 y+1 到 y+ROOF+2 这一柱是不是净空（放得下舱体 + 天线，不会被岩浆/实心方块埋住）。 */
    private static boolean hasPodClearing(ServerLevel level, int x, int y, int z) {
        for (int dy = 1; dy <= ROOF + 2; dy++) {
            BlockState state = level.getBlockState(new BlockPos(x, y + dy, z));
            if (state.blocksMotion() || !state.getFluidState().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /**
     * 舱底高度（地板那一层）。
     * 主世界/末地照旧用高度图；下界有顶棚（基岩 + 倒挂的下界岩能垂到 y≈100），以前从 122 往下找
     * 「第一块有碰撞的实心方块」，常常第一块就是顶棚/倒挂地形 → 舱体嵌在基岩/岩石里门都出不去（D-142 用户报）。
     * 改成：舱体本来就是程序化搭的浮空方舱，不非得踩地面 —— 先在地狱中部 [48, 80] 从高往低找一柱 7 格净空，
     * 中部没空位就以 64 为中心上下扩着找最近净空（[40, 108]）；实在没有就放 64。
     */
    private static int findBaseY(ServerLevel level, int x, int z) {
        if (!level.dimensionType().hasCeiling()) {
            int h = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
            // 2026-12-20：原来 + FOUNDATION + 8（-53）在 FLAT 副本（地表 -60）里把舱抬高 7 格浮空，
            // 从舱里看地面/建筑像埋在地里（cyber_hideout 实测）。抬到「地基不穿基岩」就够了。
            return Math.max(h, level.getMinBuildHeight() + FOUNDATION);
        }
        int top = Math.min(NETHER_POD_MID_HIGH, level.getMaxBuildHeight() - ROOF - 8);
        for (int y = top; y >= NETHER_POD_MID_LOW; y--) {
            if (hasPodClearing(level, x, y, z)) {
                return y;
            }
        }
        int fallback = Math.min(NETHER_POD_FALLBACK_Y, level.getMaxBuildHeight() - ROOF - 8);
        for (int d = 1; d <= 40; d++) {
            int up = fallback + d;
            if (up <= NETHER_POD_SEARCH_MAX && up <= level.getMaxBuildHeight() - ROOF - 8
                    && hasPodClearing(level, x, up, z)) {
                return up;
            }
            int down = fallback - d;
            if (down >= NETHER_POD_SEARCH_MIN && hasPodClearing(level, x, down, z)) {
                return down;
            }
        }
        return fallback;
    }

    /** 下界浮空舱：门外再清两格 + 补一小段石地板，防止舱旁正好是岩壁/倒挂地形把门堵死（D-142）。 */
    private static void clearNetherDoorway(ServerLevel level, int centerX, int centerZ, int base) {
        for (int dz = RADIUS + 1; dz <= RADIUS + 2; dz++) {
            for (int x = -1; x <= 1; x++) {
                set(level, centerX + x, base, centerZ + dz, Blocks.SMOOTH_STONE.defaultBlockState());
                for (int y = base + 1; y <= base + 2; y++) {
                    set(level, centerX + x, y, centerZ + dz, Blocks.AIR.defaultBlockState());
                }
            }
        }
    }

    /** 地板：中央磁石、四角嵌灯，其余磨制石头。 */
    private static BlockState floorBlock(int x, int z) {
        if (x == 0 && z == 0) {
            return Blocks.LODESTONE.defaultBlockState();
        }
        if (Math.abs(x) == 2 && Math.abs(z) == 2) {
            return Blocks.SEA_LANTERN.defaultBlockState();
        }
        return Blocks.SMOOTH_STONE.defaultBlockState();
    }

    /** 顶盖：中央铜网透光，四角嵌灯，其余外壳。 */
    private static BlockState roofBlock(int x, int z, BlockState hull) {
        if (Math.abs(x) <= 1 && Math.abs(z) <= 1) {
            return Blocks.WAXED_COPPER_GRATE.defaultBlockState();
        }
        if (Math.abs(x) == 2 && Math.abs(z) == 2) {
            return Blocks.SEA_LANTERN.defaultBlockState();
        }
        return hull;
    }

    private static void set(ServerLevel level, int x, int y, int z, BlockState state) {
        // 只用 UPDATE_CLIENTS（2）：不让每个方块都触发邻居更新/形状更新，
        // 那是 setBlockAndUpdate 在新区块里 600 个方块要花十几秒的主因
        level.setBlock(new BlockPos(x, y, z), state, Block.UPDATE_CLIENTS);
    }

    /** 玩家还在舱体范围内吗（撤离读条用来判断要不要中断）。 */
    public static boolean contains(ResourceKey<Level> key, Vec3 pos) {
        Pod pod = PODS.get(key);
        return pod != null && pod.box().contains(pos);
    }

    /** 是不是舱体本身的方块——玩家自己放的东西不算，照样能拆。 */
    public static boolean isPodMaterial(BlockState state) {
        return state.is(DungeonManager.POD_HULL.get())
                || state.is(DungeonManager.POD_GLASS.get())
                || state.is(Blocks.SEA_LANTERN)
                || state.is(Blocks.END_ROD)
                || state.is(Blocks.WAXED_COPPER_GRATE)
                || state.is(Blocks.LODESTONE)
                || state.is(Blocks.SMOOTH_STONE)
                || state.is(DungeonManager.RAID_PORTAL.get());
    }

    /** 这个方块在撤离舱的保护范围内吗（装饰件的破坏拦截用）。 */
    public static boolean isProtected(ResourceKey<Level> key, BlockPos pos) {
        Pod pod = PODS.get(key);
        return pod != null && pod.box().contains(Vec3.atCenterOf(pos));
    }

    /** 舱体中心（世界边界收缩、光柱之类以后往这里挂）。 */
    public static Vec3 center(ResourceKey<Level> key) {
        Pod pod = PODS.get(key);
        if (pod == null) {
            return new Vec3(0.5D, 100.0D, 0.5D);
        }
        return new Vec3(pod.centerX() + 0.5D, pod.baseY() + 1, pod.centerZ() + 0.5D);
    }

    public static void forget(ResourceKey<Level> key) {
        PODS.remove(key);
    }

    public static void reset() {
        PODS.clear();
    }
}
