package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * 霓虹界副本「入口 / 医生周围不长树」（2026-12-22 用户：「赛博 1 的地图，空地出现了很多树木遮挡了入口和医生」）。
 *
 * <p>树是从哪来的：副本地形用 CityWorld 赛博城市生成器（{@code CityWorldChunkGenerator}），
 * 我们自己的参数副本里 {@code world.wildDecoration = "VANILLA"}——CityWorld 在「自然地块」
 * （{@code LotStyle.NATURE}、非城区核心）上直接调原版
 * {@code ChunkGenerator.applyBiomeDecoration}，生物群系源是原版 {@code multi_noise}（{@code minecraft:normal}），
 * 于是空地按原版森林/平原群系长满橡木、白桦这类树。入口竖井（结构外接盒中心）和义体医生
 * （{@link RaidCyberDecor#spawnRipperDoctor} 在结构起点周围 10 格内落地）都在这些空地里，就被树糊住了。</p>
 *
 * <p>为什么不改数据就修：</p>
 * <ul>
 *   <li>生物群系源是原版群系，{@code neoforge:remove_features} 只能按群系（不是按维度）删地物——
 *       删了主世界 / 其它副本的树一起没了，不能这么干。</li>
 *   <li>{@code wildDecoration} 只有 {@code BOTH}/{@code CITYWORLD}/{@code VANILLA} 三个值，改成
 *       {@code CITYWORLD} 是整张地图的野地都不长原版东西（用户明确要求「不要把树全删光」），改动过大。</li>
 *   <li>CityWorld 的 jar 不许改。</li>
 * </ul>
 *
 * <p>所以走「生成后按范围清」：只清入口（结构外接盒中心）和撤离舱底（{@code placement.podX/podZ}，
 * 义体医生现在站舱外那块地面）周围 {@link #ENTRANCE_RADIUS} 格圆柱内的<b>原木 / 树叶</b>方块
 * （{@code #minecraft:logs} / {@code #minecraft:leaves}），别的方块（草、花、灌木、路面、建筑）一律不动；
 * 结构外接盒内部的方块不动（不伤建筑本体和室内装饰）。清理过的区块在准备期钉住强制加载
 * （和 {@link RaidEntranceAid} / {@link RaidCyberDecor} 同一套原因：准备期没人、区块一卸载重生成会把改动盖回去），
 * 进本时 {@link #release} 放开，并在这一刻复查一遍清过的圆（日志里能看到 remaining = 0）。</p>
 *
 * <p>必须在 {@link RaidEntranceAid#apply} 之后、{@link RaidCyberDecor#apply} 之前调用：
 * 先把树清掉，义体医生找落点时 {@link Heightmap} 才不会被树冠顶到天上，也能挑到一块真·空地。</p>
 */
public final class RaidOvergrowth {

    /** 入口 / 医生周围清树的半径（格）。医生站在舱外 ±6 格内，14 把井口和舱边都盖住。 */
    private static final int ENTRANCE_RADIUS = 14;

    /** 清树扫描的地表下探深度（格）：城市地表高低差十几格（入口在坡上、舱边在坡下），留 24 格余量。 */
    private static final int SCAN_BELOW_SURFACE = 24;

    /** 清树扫描的地表上探高度（格）：大树连树冠也在 30 格内，36 够。 */
    private static final int SCAN_ABOVE_SURFACE = 36;

    /** 只清这两类方块：原木 / 树叶。 */
    private static final Predicate<BlockState> TREE =
            state -> state.is(BlockTags.LOGS) || state.is(BlockTags.LEAVES);

    /** 清理改动过的区块（准备期钉住，进本时放开）。 */
    private static final Map<ResourceKey<Level>, List<Long>> FORCED = new ConcurrentHashMap<>();

    /** 这一局清过的圆心（进本后自检用：再扫一遍确认树真没了）。 */
    private static final Map<ResourceKey<Level>, List<int[]>> CENTERS = new ConcurrentHashMap<>();

    /** 这一局的结构外接盒（自检时把盒内的木头分开数：那是建筑/室内装饰，不是挡路的树）。 */
    private static final Map<ResourceKey<Level>, BoundingBox> LAST_BOX = new ConcurrentHashMap<>();

    private RaidOvergrowth() {
    }

    /**
     * 准备期 {@code build} 阶段调用（舱体 / 入口都做好之后）。
     * 只对「霓虹界 + CityWorld 城市背景」的副本生效，其余副本直接跳过。
     */
    public static void apply(ServerLevel level, RaidPlacement.Result placement,
            ResourceKey<Structure> target, RaidSpec spec) {
        if (level == null || placement == null || !placement.found() || placement.box() == null) {
            return;
        }
        if (!RaidCyberDecor.isCyberRaid(spec, target)) {
            return;
        }
        if (spec == null || !spec.cityBackground()) {
            // 没有 CityWorld 背景（回退成噪声/超平坦）就不会有那层原版野地地物，不动
            return;
        }
        String id = target == null ? "?" : target.location().toString();
        BoundingBox box = placement.box();
        int shaftX = (box.minX() + box.maxX()) >> 1;
        int shaftZ = (box.minZ() + box.maxZ()) >> 1;

        long t0 = System.nanoTime();
        Stats stats = new Stats();
        List<int[]> centers = new ArrayList<>();
        centers.add(new int[] {shaftX, shaftZ});
        clear(level, shaftX, shaftZ, box, stats);
        // 义体医生现在站在撤离舱外那块地面（RaidCyberDecor.findSpotNearPod，偏移 ±6 格），舱边单独清一圈
        centers.add(new int[] {placement.podX(), placement.podZ()});
        clear(level, placement.podX(), placement.podZ(), box, stats);
        CENTERS.put(level.dimension(), centers);
        LAST_BOX.put(level.dimension(), box);
        int logs = stats.logs;
        int leaves = stats.leaves;
        DungeonManager.LOGGER.info("[dungeonmanager] overgrowth: cleared {} tree block(s) (logs {}, leaves {}) "
                        + "within r={} of entrance {} and pod ({}, {}) in {} ({} chunk(s) pinned) in {} ms",
                logs + leaves, logs, leaves, ENTRANCE_RADIUS,
                new BlockPos(shaftX, level.getHeight(Heightmap.Types.WORLD_SURFACE, shaftX, shaftZ), shaftZ).toShortString(),
                placement.podX(), placement.podZ(), id, stats.chunks,
                (System.nanoTime() - t0) / 1_000_000L);
    }

    /** 一次圆的统计。 */
    private static final class Stats {
        int logs;
        int leaves;
        int chunks;
    }

    /** 清掉以 (centerX, centerZ) 为圆心、{@link #ENTRANCE_RADIUS} 格内的原木 / 树叶。 */
    private static void clear(ServerLevel level, int centerX, int centerZ, BoundingBox box, Stats stats) {
        int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, centerX, centerZ);
        int yLo = Math.max(level.getMinBuildHeight(), surfaceY - SCAN_BELOW_SURFACE);
        int yHi = Math.min(level.getMaxBuildHeight() - 1, surfaceY + SCAN_ABOVE_SURFACE);
        int r2 = ENTRANCE_RADIUS * ENTRANCE_RADIUS;

        int cx0 = (centerX - ENTRANCE_RADIUS) >> 4;
        int cx1 = (centerX + ENTRANCE_RADIUS) >> 4;
        int cz0 = (centerZ - ENTRANCE_RADIUS) >> 4;
        int cz1 = (centerZ + ENTRANCE_RADIUS) >> 4;
        for (int cx = cx0; cx <= cx1; cx++) {
            for (int cz = cz0; cz <= cz1; cz++) {
                LevelChunk chunk = level.getChunk(cx, cz);
                boolean touched = false;
                LevelChunkSection[] sections = chunk.getSections();
                for (int si = 0; si < sections.length; si++) {
                    LevelChunkSection section = sections[si];
                    if (section == null || section.hasOnlyAir()) {
                        continue;
                    }
                    int baseY = chunk.getSectionYFromSectionIndex(si) << 4;
                    if (baseY + 15 < yLo || baseY > yHi) {
                        continue;
                    }
                    if (!section.getStates().maybeHas(TREE)) {
                        continue;
                    }
                    for (int ly = 0; ly < 16; ly++) {
                        int y = baseY + ly;
                        if (y < yLo || y > yHi) {
                            continue;
                        }
                        for (int lx = 0; lx < 16; lx++) {
                            int x = (cx << 4) + lx;
                            int dx = x - centerX;
                            for (int lz = 0; lz < 16; lz++) {
                                int z = (cz << 4) + lz;
                                int dz = z - centerZ;
                                if (dx * dx + dz * dz > r2) {
                                    continue;
                                }
                                BlockState state = section.getBlockState(lx, ly, lz);
                                if (!TREE.test(state)) {
                                    continue;
                                }
                                BlockPos pos = new BlockPos(x, y, z);
                                if (box.isInside(pos)) {
                                    // 结构外接盒内部的木头（建筑构件）不动
                                    continue;
                                }
                                if (level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL)) {
                                    if (state.is(BlockTags.LOGS)) {
                                        stats.logs++;
                                    } else {
                                        stats.leaves++;
                                    }
                                    touched = true;
                                }
                            }
                        }
                    }
                }
                if (touched) {
                    stats.chunks++;
                    forceChunk(level, cx, cz);
                }
            }
        }
    }

    /** 数一下圆内还剩多少原木 / 树叶（进本后的自检，不改任何方块）。返回 {logs, leaves, 盒内木头}。 */
    private static int[] countTrees(ServerLevel level, int centerX, int centerZ, BoundingBox box,
            StringBuilder samples) {
        int surfaceY = level.getHeight(Heightmap.Types.WORLD_SURFACE, centerX, centerZ);
        int yLo = Math.max(level.getMinBuildHeight(), surfaceY - SCAN_BELOW_SURFACE);
        int yHi = Math.min(level.getMaxBuildHeight() - 1, surfaceY + SCAN_ABOVE_SURFACE);
        int r2 = ENTRANCE_RADIUS * ENTRANCE_RADIUS;
        int logs = 0;
        int leaves = 0;
        int inBox = 0;
        for (int cx = (centerX - ENTRANCE_RADIUS) >> 4; cx <= (centerX + ENTRANCE_RADIUS) >> 4; cx++) {
            for (int cz = (centerZ - ENTRANCE_RADIUS) >> 4; cz <= (centerZ + ENTRANCE_RADIUS) >> 4; cz++) {
                LevelChunk chunk = level.getChunk(cx, cz);
                LevelChunkSection[] sections = chunk.getSections();
                for (int si = 0; si < sections.length; si++) {
                    LevelChunkSection section = sections[si];
                    if (section == null || section.hasOnlyAir()) {
                        continue;
                    }
                    int baseY = chunk.getSectionYFromSectionIndex(si) << 4;
                    if (baseY + 15 < yLo || baseY > yHi || !section.getStates().maybeHas(TREE)) {
                        continue;
                    }
                    for (int ly = 0; ly < 16; ly++) {
                        int y = baseY + ly;
                        if (y < yLo || y > yHi) {
                            continue;
                        }
                        for (int lx = 0; lx < 16; lx++) {
                            int x = (cx << 4) + lx;
                            int dx = x - centerX;
                            for (int lz = 0; lz < 16; lz++) {
                                int z = (cz << 4) + lz;
                                int dz = z - centerZ;
                                if (dx * dx + dz * dz > r2) {
                                    continue;
                                }
                                BlockState state = section.getBlockState(lx, ly, lz);
                                if (!TREE.test(state)) {
                                    continue;
                                }
                                if (box != null && box.isInside(new BlockPos(x, y, z))) {
                                    inBox++;
                                } else if (state.is(BlockTags.LOGS)) {
                                    logs++;
                                    if (samples.length() < 200) {
                                        samples.append(' ').append(x).append(',').append(y).append(',').append(z);
                                    }
                                } else if (state.is(BlockTags.LEAVES)) {
                                    leaves++;
                                    if (samples.length() < 200) {
                                        samples.append(' ').append(x).append(',').append(y).append(',').append(z);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        return new int[] {logs, leaves, inBox};
    }

    /** 进本传送后调用（和 {@link RaidEntranceAid#release} / {@link RaidCyberDecor#release} 同一时机）。 */
    public static void release(ServerLevel level) {
        if (level == null) {
            return;
        }
        // 自检：进本这一刻把清过的圆再扫一遍，确认圆内真的没有树了（日志给实测用）
        BoundingBox box = LAST_BOX.get(level.dimension());
        List<int[]> centers = CENTERS.remove(level.dimension());
        LAST_BOX.remove(level.dimension());
        if (centers != null) {
            for (int[] c : centers) {
                StringBuilder samples = new StringBuilder();
                int[] remain = countTrees(level, c[0], c[1], box, samples);
                if (remain[0] + remain[1] == 0) {
                    DungeonManager.LOGGER.info("[dungeonmanager] overgrowth self-check: 0 tree block left within r={} "
                            + "of ({}, {}) in {} ({} wood block(s) inside the structure bbox left untouched)",
                            ENTRANCE_RADIUS, c[0], c[1], level.dimension().location(), remain[2]);
                } else {
                    DungeonManager.LOGGER.warn("[dungeonmanager] overgrowth self-check: {} tree block(s) still "
                                    + "within r={} of ({}, {}) in {} (logs {}, leaves {}; {} inside bbox) at {}",
                            remain[0] + remain[1], ENTRANCE_RADIUS, c[0], c[1],
                            level.dimension().location(), remain[0], remain[1], remain[2], samples);
                }
            }
        }
        List<Long> list = FORCED.remove(level.dimension());
        if (list == null || list.isEmpty()) {
            return;
        }
        for (long key : list) {
            level.setChunkForced((int) (key >> 32), (int) key, false);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] overgrowth: released {} pinned chunk(s) in {}",
                list.size(), level.dimension().location());
    }

    /** 维度被拆时清记录（区块随维度一起没了）。 */
    public static void forget(ResourceKey<Level> key) {
        FORCED.remove(key);
        CENTERS.remove(key);
        LAST_BOX.remove(key);
    }

    public static void reset() {
        FORCED.clear();
        CENTERS.clear();
        LAST_BOX.clear();
    }

    private static void forceChunk(ServerLevel level, int cx, int cz) {
        List<Long> list = FORCED.computeIfAbsent(level.dimension(), k -> new ArrayList<>());
        long key = ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
        if (!list.contains(key)) {
            list.add(key);
            level.setChunkForced(cx, cz, true);
        }
    }
}
