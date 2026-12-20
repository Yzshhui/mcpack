package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * 副本入口辅助（2026-12-20）：进本前给埋在地下的结构修一条「从地表能看见、能走进去」的入口，
 * 并把刷在河里导致入口被水灌满的结构排干、密封成干通道。
 *
 * <p>准备期顺序：{@code locate → placeAt → RaidPod.build → RaidEntranceAid.apply → enter}。
 * 结构区块在 {@code placeAt} 的 {@code boundingBox} 里已经 getChunk 生成过，这里只需强制加载
 * 入口附近少量区块（bbox 中心 ±10 格 + 从舱体到井口的直线），不做全量扫描。</p>
 *
 * <p>只对主世界类（{@code kind=OVERWORLD}）且不是超平坦生成器的副本生效；下界（有顶棚）、
 * 末地、超平坦直接跳过并打日志，不动它们已有的通道。</p>
 *
 * <p>算法要点：</p>
 * <ul>
 *   <li><b>判定</b>：结构 bbox 顶部 {@code maxY < surfaceY - 1} 且井位竖直柱从地表到结构顶
 *       没有一条直通空气柱 → 认为「埋在地下 / 入口被实心方块封住」，需要打竖井。</li>
 *   <li><b>井位</b>：取结构 bbox 中心 x/z（和撤离舱同一条 z 轴：舱体就在 bbox.maxX()+8 的
 *       中线上，井口、舱门、水面平台在一条线上）。</li>
 *   <li><b>竖井</b>：1×1 竖井到底，梯子（朝向南北，贴北侧石壁）+ 每 5 格在侧壁嵌一盏海晶灯；
 *       井口地表做 3×3 磨制石头沿 + 4 格高海晶灯/荧石标记柱。</li>
 *   <li><b>入口</b>：在 bbox 顶部往下最多 16 格、中心 6 格半径内找第一个「脚/头两格空气、
 *       脚下有实心地板」的已有空腔作为入口；找不到就把竖井停在 bbox.maxY()+1。再从竖井底
 *       横向挖 1 宽 2 高短通道接进去（只挖这一个口，不继续往下穿房间）。</li>
 *   <li><b>排干</b>：只扫描井位附近（半径 2 竖井柱 + 半径 6 结构顶/上方）。有水就：
 *       竖井 3×3 外壳用石头/海晶灯封成不透水筒；水面以上 1 格做 5×5 干平台（四角海晶灯 +
 *       4 格高标记柱）；从舱体左侧到平台铺 3 宽石桥（每 8 格嵌海晶灯）；入口空腔 3×3 抽水
 *       并把周围水方块换成石头防回流。纯水/湿植物才替换，结构原有固体方块不动，舱体 AABB
 *       内一律跳过。</li>
 * </ul>
 */
public final class RaidEntranceAid {

    /** 结构顶比地表低超过这个格数就算「埋在地下」（日志/判定提示用）。 */
    private static final int MIN_BURIED_DEPTH = 4;

    /** 找入口空腔的水平搜索半径（格），围绕 bbox 中心。 */
    private static final int CAVITY_SEARCH_RADIUS = 6;

    /** 从结构顶往下最多找多少格入口空腔（不往更深的房间钻）。 */
    private static final int MAX_ENTRY_DEPTH = 16;

    /** 竖井柱水体扫描半径（格）。 */
    private static final int SHAFT_SCAN_RADIUS = 2;

    /** 结构顶部/上方水体扫描半径（格）。 */
    private static final int WATER_SCAN_RADIUS = 6;

    /** 竖井内部 1×1，外壳密封环半径 1（3×3 去掉中心）。 */
    private static final int SHAFT_RING = 1;

    /** 水面干平台半径 2（5×5）。 */
    private static final int PLATFORM_RADIUS = 2;

    /** 竖井每多少格侧壁嵌一盏灯。 */
    private static final int LIGHT_INTERVAL = 5;

    /** 井口标记柱高度（格，3–5）。 */
    private static final int MARKER_HEIGHT = 4;

    /** 水面栈桥半宽 1（3 格宽）。 */
    private static final int WALKWAY_HALF_WIDTH = 1;

    /** 栈桥每隔多少格嵌一盏灯。 */
    private static final int WALKWAY_LIGHT_INTERVAL = 8;

    /** 入口辅助强制加载的区块（准备期必须钉住，否则区块卸载后地形会重生成把改动盖回去）。 */
    private static final Map<ResourceKey<Level>, List<Long>> FORCED = new ConcurrentHashMap<>();

    private RaidEntranceAid() {
    }

    /** 一次扫描/施工的计数：drained = 水换成空气/梯子/地板；sealed = 水换成石头/灯（封堵）。 */
    private static final class Stats {
        int waterSeen;
        int waterTopY = Integer.MIN_VALUE;
        int drained;
        int sealed;

        void see(int y) {
            waterSeen++;
            if (y > waterTopY) {
                waterTopY = y;
            }
        }
    }

    /**
     * 在撤离舱搭好后调用：给 {placement} 指向的结构修入口/排水。
     * {spec} 可为 null（此时按主世界处理）；{target} 只用来打日志。
     */
    public static void apply(ServerLevel level, RaidPlacement.Result placement,
            ResourceKey<Structure> target, RaidSpec spec) {
        String id = target == null ? "?" : target.location().toString();
        if (placement == null || !placement.found() || placement.box() == null) {
            DungeonManager.LOGGER.info("[dungeonmanager] entrance aid: skipped {} (no structure bbox)", id);
            return;
        }
        RaidSpec.DimensionKind kind = spec != null ? spec.kind() : RaidSpec.DimensionKind.OVERWORLD;
        // 开了 CityWorld 城市背景的副本实际是类主世界地表 + 楼群（即使 kind 写的是 flat 回退档），照样要修入口
        boolean cityBackground = spec != null && spec.cityBackground();
        if (kind != RaidSpec.DimensionKind.OVERWORLD && !cityBackground) {
            // 下界/末地/超平坦：地形和结构本身有各自的通路，别把已有通道炸烂
            DungeonManager.LOGGER.info("[dungeonmanager] entrance aid: skipped {} (kind {})", id, kind);
            return;
        }
        if (level.dimensionType().hasCeiling()) {
            DungeonManager.LOGGER.info("[dungeonmanager] entrance aid: skipped {} (ceiling dimension)", id);
            return;
        }
        if (level.getChunkSource().getGenerator() instanceof FlatLevelSource) {
            // cyber_hideout 这类 kind 写成 overworld 但实际跑在超平坦里：地表敞开，跳过
            DungeonManager.LOGGER.info("[dungeonmanager] entrance aid: skipped {} (flat generator)", id);
            return;
        }
        if (level.dimension().location().getPath().startsWith("the_end")) {
            DungeonManager.LOGGER.info("[dungeonmanager] entrance aid: skipped {} (end dimension)", id);
            return;
        }

        BoundingBox box = placement.box();
        int sx = (box.minX() + box.maxX()) >> 1;
        int sz = (box.minZ() + box.maxZ()) >> 1;
        ensureChunks(level,
                sx - CAVITY_SEARCH_RADIUS - 2, sx + CAVITY_SEARCH_RADIUS + 2,
                sz - CAVITY_SEARCH_RADIUS - 2, sz + CAVITY_SEARCH_RADIUS + 2);

        int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, sx, sz);
        boolean covered = box.maxY() < surfaceY - 1;
        boolean buried = box.maxY() < surfaceY - MIN_BURIED_DEPTH;
        boolean clearColumn = hasClearColumn(level, sx, sz, box.maxY() + 1, surfaceY - 1);
        if (!covered || clearColumn) {
            DungeonManager.LOGGER.info(
                    "[dungeonmanager] entrance aid: skipped {} (top {} vs surface {}, buried={}, openColumn={})",
                    id, box.maxY(), surfaceY, buried, clearColumn);
            return;
        }

        BlockPos cavity = findEntryCavity(level, box, sx, sz);
        int bottomY = cavity != null ? cavity.getY() : box.maxY() + 1;
        bottomY = Math.min(bottomY, surfaceY - 1);
        bottomY = Math.max(bottomY, level.getMinBuildHeight() + 1);
        if (surfaceY <= level.getMinBuildHeight() || surfaceY >= level.getMaxBuildHeight()) {
            DungeonManager.LOGGER.info("[dungeonmanager] entrance aid: skipped {} (surfaceY {} out of build range)",
                    id, surfaceY);
            return;
        }

        // ---- 水体扫描：竖井柱附近（半径 2）+ 结构顶 1 层及上方（半径 6） ----
        Stats stats = new Stats();
        int scanLow = Math.max(level.getMinBuildHeight(), Math.min(bottomY - 2, box.maxY() - 1));
        int scanHigh = Math.min(level.getMaxBuildHeight() - 1, surfaceY + 2);
        scanWater(level, sx, sz, scanLow, scanHigh, SHAFT_SCAN_RADIUS, stats);
        int topLow = Math.max(level.getMinBuildHeight(), box.maxY() - 1);
        int topHigh = Math.min(level.getMaxBuildHeight() - 1, Math.min(surfaceY + 2, box.maxY() + 6));
        scanWater(level, sx, sz, topLow, topHigh, WATER_SCAN_RADIUS, stats);
        boolean waterPresent = stats.waterSeen > 0;

        // ---- 1. 竖井：1×1 梯子 + 密封环 + 每 5 格侧壁灯 ----
        BlockState ladder = Blocks.LADDER.defaultBlockState().setValue(LadderBlock.FACING, Direction.SOUTH);
        BlockState stone = Blocks.STONE.defaultBlockState();
        int lights = 0;
        for (int y = bottomY; y <= surfaceY - 1; y++) {
            BlockPos center = new BlockPos(sx, y, sz);
            if (!RaidPod.isProtected(level.dimension(), center)) {
                if (isWater(level.getBlockState(center))) {
                    stats.drained++;
                }
                set(level, sx, y, sz, ladder);
            }
            boolean lightRow = (y - bottomY) % LIGHT_INTERVAL == 1;
            int lightSide = ((y - bottomY) / LIGHT_INTERVAL) % 2 == 0 ? 1 : -1;
            for (int dx = -SHAFT_RING; dx <= SHAFT_RING; dx++) {
                for (int dz = -SHAFT_RING; dz <= SHAFT_RING; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    int px = sx + dx;
                    int pz = sz + dz;
                    BlockPos rp = new BlockPos(px, y, pz);
                    if (RaidPod.isProtected(level.dimension(), rp)) {
                        continue;
                    }
                    BlockState rs = level.getBlockState(rp);
                    boolean inside = px >= box.minX() && px <= box.maxX()
                            && pz >= box.minZ() && pz <= box.maxZ()
                            && y >= box.minY() && y <= box.maxY();
                    boolean light = lightRow && dz == 0 && dx == lightSide;
                    if (inside) {
                        // 结构内部：只把水封成石头，结构原有方块一律不动
                        if (isWater(rs)) {
                            set(level, px, y, pz, stone);
                            stats.sealed++;
                        }
                    } else if (light) {
                        if (!rs.is(Blocks.SEA_LANTERN)) {
                            if (isWater(rs)) {
                                stats.drained++;
                            } else {
                                stats.sealed++;
                            }
                            set(level, px, y, pz, Blocks.SEA_LANTERN.defaultBlockState());
                            lights++;
                        }
                    } else if (!isWatertight(rs)) {
                        if (isWater(rs)) {
                            stats.sealed++;
                        }
                        set(level, px, y, pz, stone);
                    }
                }
            }
        }
        // 井底地板：空/水就补一块磨制石头（有结构地板就不动）
        BlockPos floorPos = new BlockPos(sx, bottomY - 1, sz);
        BlockState floorState = level.getBlockState(floorPos);
        if (!floorState.blocksMotion() || !floorState.getFluidState().isEmpty()) {
            set(level, sx, bottomY - 1, sz, Blocks.SMOOTH_STONE.defaultBlockState());
        }

        // ---- 2. 横向短通道接入口空腔（只挖 1 宽 2 高，不往更深处穿） ----
        int corridorCells = 0;
        if (cavity != null && (cavity.getX() != sx || cavity.getZ() != sz)) {
            corridorCells = carveCorridor(level, sx, sz, cavity, stats);
        }

        // ---- 3. 井口地表：干地做 3×3 井沿 + 标记柱；有水做 5×5 平台 + 栈桥 + 标记柱 ----
        if (!waterPresent) {
            for (int dx = -1; dx <= 1; dx++) {
                for (int dz = -1; dz <= 1; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    set(level, sx + dx, surfaceY - 1, sz + dz, Blocks.SMOOTH_STONE.defaultBlockState());
                }
            }
            clearWater(level, sx, surfaceY, sz, stats);
            clearWater(level, sx, surfaceY + 1, sz, stats);
            placeMarker(level, sx + 1, sz + 1, surfaceY);
        } else {
            int platY = surfaceY;
            for (int dx = -PLATFORM_RADIUS; dx <= PLATFORM_RADIUS; dx++) {
                for (int dz = -PLATFORM_RADIUS; dz <= PLATFORM_RADIUS; dz++) {
                    if (dx == 0 && dz == 0) {
                        continue;
                    }
                    int px = sx + dx;
                    int pz = sz + dz;
                    BlockPos fp = new BlockPos(px, platY - 1, pz);
                    if (!RaidPod.isProtected(level.dimension(), fp)) {
                        boolean corner = Math.abs(dx) == PLATFORM_RADIUS && Math.abs(dz) == PLATFORM_RADIUS;
                        BlockState want = corner ? Blocks.SEA_LANTERN.defaultBlockState()
                                : Blocks.SMOOTH_STONE.defaultBlockState();
                        BlockState cur = level.getBlockState(fp);
                        if (!cur.is(want.getBlock())) {
                            if (isWater(cur)) {
                                stats.drained++;
                            }
                            set(level, px, platY - 1, pz, want);
                        }
                    }
                    clearWater(level, px, platY, pz, stats);
                    clearWater(level, px, platY + 1, pz, stats);
                }
            }
            clearWater(level, sx, platY, sz, stats);
            clearWater(level, sx, platY + 1, sz, stats);
            placeMarker(level, sx + PLATFORM_RADIUS, sz + PLATFORM_RADIUS, platY);
            // 入口空腔：3×3 抽水 + 1 格壳层把水换成石头，避免周围水回流
            if (cavity != null) {
                for (int dx = -1; dx <= 1; dx++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        for (int dy = 0; dy <= 1; dy++) {
                            BlockPos p = new BlockPos(cavity.getX() + dx, cavity.getY() + dy, cavity.getZ() + dz);
                            BlockState st = level.getBlockState(p);
                            if (isWater(st) && !RaidPod.isProtected(level.dimension(), p)) {
                                set(level, p.getX(), p.getY(), p.getZ(), Blocks.AIR.defaultBlockState());
                                stats.drained++;
                            }
                        }
                    }
                }
                for (int dx = -2; dx <= 2; dx++) {
                    for (int dz = -2; dz <= 2; dz++) {
                        for (int dy = -1; dy <= 2; dy++) {
                            if (Math.abs(dx) <= 1 && Math.abs(dz) <= 1 && dy >= 0 && dy <= 1) {
                                continue;
                            }
                            BlockPos p = new BlockPos(cavity.getX() + dx, cavity.getY() + dy, cavity.getZ() + dz);
                            BlockState st = level.getBlockState(p);
                            if (isWater(st) && !RaidPod.isProtected(level.dimension(), p)) {
                                set(level, p.getX(), p.getY(), p.getZ(), stone);
                                stats.sealed++;
                            }
                        }
                    }
                }
            }
            int walkway = buildWalkway(level, placement, sx, sz, platY, stats);
            DungeonManager.LOGGER.info(
                    "[dungeonmanager] entrance drain: {} bbox {} waterSeen={} waterTopY={} drained={} sealed={} "
                            + "platformY={} platform=({}, {}) walkway={} blocks corridor={}",
                    id, box, stats.waterSeen, stats.waterTopY, stats.drained, stats.sealed,
                    platY, sx, sz, walkway, corridorCells);
        }

        DungeonManager.LOGGER.info(
                "[dungeonmanager] entrance aid: {} buried={} bboxTop={} surfaceY={} shaft=({}, {}) y=[{}, {}] "
                        + "ladder=yes lights={} marker=({}, {}, {}x{}) cavity={} corridorCells={} water={} "
                        + "drained={} sealed={}",
                id, buried, box.maxY(), surfaceY, sx, sz, bottomY, surfaceY - 1, lights,
                waterPresent ? sx + PLATFORM_RADIUS : sx + 1,
                waterPresent ? surfaceY : surfaceY,
                waterPresent ? sz + PLATFORM_RADIUS : sz + 1,
                MARKER_HEIGHT, cavity == null ? "none" : cavity.toShortString(),
                corridorCells, waterPresent, stats.drained, stats.sealed);
    }

    /** 释放准备期强制加载的区块（传送后调用，和舱体区块同一时机放开）。 */
    public static void release(ServerLevel level) {
        if (level == null) {
            return;
        }
        List<Long> list = FORCED.remove(level.dimension());
        if (list == null) {
            return;
        }
        for (long key : list) {
            level.setChunkForced(unpackX(key), unpackZ(key), false);
        }
    }

    /** 维度被拆时清掉记录（区块随维度一起没了，不用再 setChunkForced）。 */
    public static void forget(ResourceKey<Level> key) {
        FORCED.remove(key);
    }

    public static void reset() {
        FORCED.clear();
    }

    // ---- 入场入口判定 ----

    /** 从 yMin 到 yMax 这一柱是不是全空气/无流体（已经是天然通路）。 */
    private static boolean hasClearColumn(ServerLevel level, int x, int z, int yMin, int yMax) {
        if (yMin > yMax) {
            return true;
        }
        for (int y = yMin; y <= yMax; y++) {
            if (y < level.getMinBuildHeight() || y >= level.getMaxBuildHeight()) {
                continue;
            }
            BlockState s = level.getBlockState(new BlockPos(x, y, z));
            if (s.blocksMotion() || !s.getFluidState().isEmpty()) {
                return false;
            }
        }
        return true;
    }

    /** 在 bbox 顶部往下最多 MAX_ENTRY_DEPTH 格、中心 CAVITY_SEARCH_RADIUS 内找已有空腔（脚/头空气 + 实心地板）。 */
    private static BlockPos findEntryCavity(ServerLevel level, BoundingBox box, int sx, int sz) {
        int yTop = Math.min(box.maxY(), level.getMaxBuildHeight() - 2);
        int yBottom = Math.max(Math.max(box.minY(), yTop - MAX_ENTRY_DEPTH), level.getMinBuildHeight() + 1);
        // 2026-12-20：先看中心竖井柱本身（自制的藏身处/数据中心在 bbox 正中留了 1×1 通到底的井），
        // 有就直达底部地板，避免被半径 6 内某个机柜/箱顶的空腔截胡。
        for (int y = yTop; y >= yBottom; y--) {
            BlockPos center = new BlockPos(sx, y, sz);
            if (RaidPod.isProtected(level.dimension(), center)) {
                continue;
            }
            BlockState feet = level.getBlockState(center);
            BlockState head = level.getBlockState(center.above());
            BlockState floor = level.getBlockState(center.below());
            if (feet.isAir() && head.isAir() && floor.blocksMotion() && floor.getFluidState().isEmpty()) {
                return center;
            }
        }
        for (int y = yTop; y >= yBottom; y--) {
            for (int r = 0; r <= CAVITY_SEARCH_RADIUS; r++) {
                for (int dx = -r; dx <= r; dx++) {
                    for (int dz = -r; dz <= r; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                            continue;
                        }
                        int x = sx + dx;
                        int z = sz + dz;
                        if (x < box.minX() || x > box.maxX() || z < box.minZ() || z > box.maxZ()) {
                            continue;
                        }
                        BlockPos pos = new BlockPos(x, y, z);
                        if (RaidPod.isProtected(level.dimension(), pos)) {
                            continue;
                        }
                        BlockState feet = level.getBlockState(pos);
                        BlockState head = level.getBlockState(pos.above());
                        BlockState floor = level.getBlockState(pos.below());
                        if (feet.isAir() && head.isAir()
                                && floor.blocksMotion() && floor.getFluidState().isEmpty()) {
                            return pos;
                        }
                    }
                }
            }
        }
        return null;
    }

    /** 从竖井底横向挖 1 宽 2 高的短通道到入口空腔（先沿 x 再沿 z），顺手把通道壳层的水封成石头。 */
    private static int carveCorridor(ServerLevel level, int sx, int sz, BlockPos cavity, Stats stats) {
        int y = cavity.getY();
        int x = sx;
        int z = sz;
        int carved = 0;
        BlockState air = Blocks.AIR.defaultBlockState();
        BlockState stone = Blocks.STONE.defaultBlockState();
        while (x != cavity.getX() || z != cavity.getZ()) {
            if (x != cavity.getX()) {
                x += Integer.signum(cavity.getX() - x);
            } else {
                z += Integer.signum(cavity.getZ() - z);
            }
            carved++;
            for (int dy = 0; dy <= 1; dy++) {
                BlockPos p = new BlockPos(x, y + dy, z);
                if (RaidPod.isProtected(level.dimension(), p)) {
                    continue;
                }
                BlockState old = level.getBlockState(p);
                if (isWater(old)) {
                    stats.drained++;
                }
                if (!old.isAir()) {
                    set(level, x, y + dy, z, air);
                }
                // 通道四周 + 顶：碰到水就换成石头，防止水灌进来
                sealIfWater(level, new BlockPos(x + 1, y + dy, z), stone, stats);
                sealIfWater(level, new BlockPos(x - 1, y + dy, z), stone, stats);
                sealIfWater(level, new BlockPos(x, y + dy, z + 1), stone, stats);
                sealIfWater(level, new BlockPos(x, y + dy, z - 1), stone, stats);
                if (dy == 1) {
                    sealIfWater(level, new BlockPos(x, y + 2, z), stone, stats);
                }
            }
            BlockPos below = new BlockPos(x, y - 1, z);
            BlockState bs = level.getBlockState(below);
            if (!bs.blocksMotion() || !bs.getFluidState().isEmpty()) {
                set(level, x, y - 1, z, Blocks.SMOOTH_STONE.defaultBlockState());
            }
        }
        return carved;
    }

    private static void sealIfWater(ServerLevel level, BlockPos p, BlockState stone, Stats stats) {
        if (RaidPod.isProtected(level.dimension(), p)) {
            return;
        }
        if (isWater(level.getBlockState(p))) {
            set(level, p.getX(), p.getY(), p.getZ(), stone);
            stats.sealed++;
        }
    }

    // ---- 水面平台/栈桥 ----

    /** 从水面平台右缘到撤离舱左侧铺一条 3 宽的干石桥（只替换水/空气，遇到陆地保留原地形）。 */
    private static int buildWalkway(ServerLevel level, RaidPlacement.Result placement,
            int sx, int sz, int platY, Stats stats) {
        int podEdgeX = placement.podX() - 5; // 舱体保护盒最小 x = podX - 4，停在它左边一格
        int startX = sx + PLATFORM_RADIUS;
        if (podEdgeX <= startX + 1) {
            return 0;
        }
        for (int cx = startX >> 4; cx <= podEdgeX >> 4; cx++) {
            forceChunk(level, cx, sz >> 4);
        }
        BlockState stone = Blocks.SMOOTH_STONE.defaultBlockState();
        BlockState air = Blocks.AIR.defaultBlockState();
        int built = 0;
        for (int x = startX; x <= podEdgeX; x++) {
            for (int dz = -WALKWAY_HALF_WIDTH; dz <= WALKWAY_HALF_WIDTH; dz++) {
                int z = sz + dz;
                BlockPos fp = new BlockPos(x, platY - 1, z);
                if (RaidPod.isProtected(level.dimension(), fp)) {
                    continue;
                }
                boolean light = dz == 0 && ((x - startX) % WALKWAY_LIGHT_INTERVAL == 0);
                BlockState floor = level.getBlockState(fp);
                if (!isWatertight(floor)) {
                    if (isWater(floor)) {
                        stats.drained++;
                    }
                    set(level, x, platY - 1, z,
                            light ? Blocks.SEA_LANTERN.defaultBlockState() : stone);
                }
                for (int dy = 0; dy <= 1; dy++) {
                    BlockPos ap = new BlockPos(x, platY + dy, z);
                    if (RaidPod.isProtected(level.dimension(), ap)) {
                        continue;
                    }
                    if (isWater(level.getBlockState(ap))) {
                        set(level, x, platY + dy, z, air);
                        stats.drained++;
                    }
                }
            }
            built++;
        }
        return built;
    }

    /** 标记柱：3–5 格高的发光柱，海晶灯/荧石交替，立在地表/平台角落。 */
    private static void placeMarker(ServerLevel level, int x, int z, int baseY) {
        BlockState glow = Blocks.GLOWSTONE.defaultBlockState();
        BlockState lantern = Blocks.SEA_LANTERN.defaultBlockState();
        for (int i = 0; i < MARKER_HEIGHT; i++) {
            int y = baseY + i;
            if (y >= level.getMaxBuildHeight()) {
                break;
            }
            BlockPos p = new BlockPos(x, y, z);
            if (RaidPod.isProtected(level.dimension(), p)) {
                continue;
            }
            set(level, x, y, z, i % 2 == 0 ? glow : lantern);
        }
    }

    // ---- 方块工具 ----

    private static void clearWater(ServerLevel level, int x, int y, int z, Stats stats) {
        BlockPos p = new BlockPos(x, y, z);
        if (RaidPod.isProtected(level.dimension(), p)) {
            return;
        }
        if (isWater(level.getBlockState(p))) {
            set(level, x, y, z, Blocks.AIR.defaultBlockState());
            stats.drained++;
        }
    }

    /** 纯水/流水/可被替换的带水流体（海草等）；不碰含水固体方块。 */
    private static boolean isWater(BlockState state) {
        if (state.getFluidState().isEmpty()) {
            return false;
        }
        return state.is(Blocks.WATER) || state.canBeReplaced();
    }

    /** 能不能挡水：有碰撞、自己不含流体、不可被替换。 */
    private static boolean isWatertight(BlockState state) {
        return state.blocksMotion() && state.getFluidState().isEmpty() && !state.canBeReplaced();
    }

    private static boolean set(ServerLevel level, int x, int y, int z, BlockState state) {
        BlockPos pos = new BlockPos(x, y, z);
        if (RaidPod.isProtected(level.dimension(), pos)) {
            return false;
        }
        level.setBlock(pos, state, Block.UPDATE_CLIENTS);
        return true;
    }

    private static void scanWater(ServerLevel level, int sx, int sz, int yMin, int yMax, int radius, Stats stats) {
        for (int y = yMin; y <= yMax; y++) {
            for (int dx = -radius; dx <= radius; dx++) {
                for (int dz = -radius; dz <= radius; dz++) {
                    if (isWater(level.getBlockState(new BlockPos(sx + dx, y, sz + dz)))) {
                        stats.see(y);
                    }
                }
            }
        }
    }

    // ---- 区块强制加载 ----

    private static void ensureChunks(ServerLevel level, int minX, int maxX, int minZ, int maxZ) {
        for (int cx = minX >> 4; cx <= maxX >> 4; cx++) {
            for (int cz = minZ >> 4; cz <= maxZ >> 4; cz++) {
                forceChunk(level, cx, cz);
            }
        }
    }

    private static void forceChunk(ServerLevel level, int cx, int cz) {
        level.getChunk(cx, cz);
        List<Long> list = FORCED.computeIfAbsent(level.dimension(), k -> new ArrayList<>());
        long key = packChunk(cx, cz);
        if (!list.contains(key)) {
            list.add(key);
            level.setChunkForced(cx, cz, true);
        }
    }

    private static long packChunk(int cx, int cz) {
        return ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
    }

    private static int unpackX(long key) {
        return (int) (key >> 32);
    }

    private static int unpackZ(long key) {
        return (int) key;
    }
}
