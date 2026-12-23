package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mojang.datafixers.util.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * 副本摆位（D-032）：把这一局的目标结构 locate 出来，舱体和出生点贴到它旁边，世界边界套在它身上。
 *
 * 为什么必须这么做：白名单只决定「这个结构能不能长」，不决定「长在多近」。水上结构要
 * {@code #minecraft:is_ocean}，原点附近是陆地时最近命中实测被推到 1122 格外（见 facts），
 * 30 分钟的钟撑不住走过去。
 *
 * 代价：locate + 生成结构区块 + 生成舱体区块都在进副本那一下同步跑，耗时按秒算（日志里有 ms）。
 */
public final class RaidPlacement {

    /** 找不到结构时用的边界直径（格）。之前实测过边界是按维度独立的，改它不影响主世界。 */
    public static final int FALLBACK_BORDER_SIZE = 512;

    /**
     * 边界 = 结构外接盒最大边 + 这么多格（每侧各一半）。
     * 舱体中心坐在 {@code bbox.maxX() + 8}、半宽 4，所以每侧至少要给 12 格才不会把舱切出去；
     * 24 是「贴住结构、留一点转身空间」的值，再小舱体就贴墙了。
     */
    private static final int BORDER_MARGIN = 40;

    /** 边界下限，防止小结构被压成一个圈。 */
    private static final int MIN_BORDER_SIZE = 80;

    /** locate 的搜索半径（区块）。原版 findNearestMapStructure 的半径单位就是 chunk。 */
    private static final int SEARCH_RADIUS_CHUNKS = 32;

    /** 舱体离结构外接盒的边缘留多少格。 */
    private static final int POD_GAP = 8;

    /**
     * 摆位结果：舱体柱坐标 + 区域中心（= 结构外接盒中心，不是 locate 返回的起点）+ 区域直径 + 结构坐标。
     *
     * 区域中心必须用外接盒中心：`findNearestMapStructure` 返回的是结构**起点**那个 chunk 的坐标，
     * jigsaw 结构可能整片往外接盒一侧铺开（实测踩过：起点被当中心 → 舱体落在区域外 →
     * 玩家一进副本就被边界扣血扣死）。
     */
    public record Result(int podX, int podZ, int areaX, int areaZ, BlockPos structurePos,
            int borderSize, boolean found, BoundingBox box, int podY) {
        /** 带 podY 的构造：旧调用方不用改，podY = -1 表示按高度图自动找舱底。 */
        public Result(int podX, int podZ, int areaX, int areaZ, BlockPos structurePos,
                int borderSize, boolean found, BoundingBox box) {
            this(podX, podZ, areaX, areaZ, structurePos, borderSize, found, box, -1);
        }
    }

    private RaidPlacement() {
    }

    /**
     * 找目标结构、定舱体位置、设边界。找不到结构时退回原点（舱体照建，日志会警告）。
     */
    public static Result place(ServerLevel raid, ResourceKey<Structure> target) {
        return placeAt(raid, target, locateOnce(raid, target, SEARCH_RADIUS_CHUNKS));
    }

    /**
     * 结构坐标已知时的摆位（{@code structurePos == null} = 没找到，退回原点）。
     * 准备期（D-035）分片 locate 完成后走这一条。
     */
    public static Result placeAt(ServerLevel raid, ResourceKey<Structure> target, BlockPos structurePos) {
        return placeAt(raid, target, structurePos, BORDER_MARGIN);
    }

    /**
     * 结构坐标已知时的摆位（{@code structurePos == null} = 没找到，退回原点）。
     * 准备期（D-035）分片 locate 完成后走这一条。{@code borderMargin} 由这一局的
     * {@link RaidSpec#borderMargin()} 给（D-036：边界余量是每副本可调参数）。
     */
    public static Result placeAt(ServerLevel raid, ResourceKey<Structure> target, BlockPos structurePos,
            int borderMargin) {
        return placeAt(raid, target, structurePos, borderMargin, false);
    }

    /**
     * 浮空岛维度（天境界）的摆位：{@code floating == true} 时舱体先找结构外侧有没有真正的岛面，
     * 没有（那一列下面是虚空）就退到结构中心柱的地表（岛顶），再没有就把舱底抬到结构顶部上方。
     * 普通维度不受影响（高度图照旧）。
     */
    public static Result placeAt(ServerLevel raid, ResourceKey<Structure> target, BlockPos structurePos,
            int borderMargin, boolean floating) {
        if (structurePos == null) {
            DungeonManager.LOGGER.warn(
                    "[dungeonmanager] structure {} not found within {} chunks of origin, pod falls back to (0,0)",
                    target.location(), SEARCH_RADIUS_CHUNKS);
            if (borderMargin < 0) {
                RaidBoundary.forget(raid.dimension());
                return new Result(0, 0, 0, 0, BlockPos.ZERO, 0, false, null);
            }
            RaidBoundary.set(raid.dimension(), 0, 0, FALLBACK_BORDER_SIZE);
            return new Result(0, 0, 0, 0, BlockPos.ZERO, FALLBACK_BORDER_SIZE, false, null);
        }

        BoundingBox box = boundingBox(raid, structurePos, target);
        int podX;
        int podZ;
        int areaX;
        int areaZ;
        int podY = -1;
        if (box == null) {
            // 结构区块里没有 valid start（地形门槛没过），退一个固定偏移，别把舱埋进结构里
            DungeonManager.LOGGER.warn("[dungeonmanager] no valid structure start at {}, pod offset by {} blocks",
                    structurePos.toShortString(), 32);
            podX = structurePos.getX() + 32;
            podZ = structurePos.getZ();
            areaX = structurePos.getX();
            areaZ = structurePos.getZ();
        } else {
            podX = box.maxX() + POD_GAP;
            podZ = (box.minZ() + box.maxZ()) / 2;
            areaX = (box.minX() + box.maxX()) / 2;
            areaZ = (box.minZ() + box.maxZ()) / 2;
            if (floating) {
                int[] col = floatingPodColumn(raid, box, podX, podZ, areaX, areaZ);
                podX = col[0];
                podZ = col[1];
                podY = col[2];
            }
        }

        // D-237：borderMargin < 0 = 这一局不设边界（第三章城市场景，2026-12-22 用户定「不设边界」）。
        // 不记 RaidBoundary → 没有出界扣血、没有淡墙，城市跑多远都行。
        if (borderMargin < 0) {
            RaidBoundary.forget(raid.dimension());
            DungeonManager.LOGGER.info(
                    "[dungeonmanager] placement for {}: borderless, pod column ({}, {}) in structure bbox {}",
                    target.location(), podX, podZ,
                    box == null ? "none" : (box.getXSpan() + "x" + box.getYSpan() + "x" + box.getZSpan()));
            return new Result(podX, podZ, areaX, areaZ, structurePos, 0, true, box, podY);
        }

        // 边界按结构大小自适应：最大的 WDA 结构也就 228 宽，512 那种一圈空地看着像没边界
        int span = box == null ? 0 : Math.max(box.getXSpan(), box.getZSpan());
        int size = Math.max(MIN_BORDER_SIZE, span + borderMargin);
        // 兜底：舱体必须在区域内。不够就往外扩——宁可区域大一圈，也不能让人一进门就被扣血
        int needed = 2 * (Math.max(Math.abs(podX - areaX), Math.abs(podZ - areaZ)) + POD_GAP);
        if (needed > size) {
            DungeonManager.LOGGER.warn("[dungeonmanager] area grown {} -> {} to keep pod inside", size, needed);
            size = needed;
        }
        // D-033：不再动原版 WorldBorder（会挡人、画条纹墙），只记一个逻辑方框
        RaidBoundary.set(raid.dimension(), areaX, areaZ, size);

        DungeonManager.LOGGER.info(
                "[dungeonmanager] placement for {}: structure {} bbox {}, pod column ({}, {}), "
                        + "area center ({}, {}) size {}",
                target.location(), structurePos.toShortString(),
                box == null ? "none" : (box.getXSpan() + "x" + box.getYSpan() + "x" + box.getZSpan()),
                podX, podZ, areaX, areaZ, size);
        return new Result(podX, podZ, areaX, areaZ, structurePos, size, true, box, podY);
    }

    /** 无结构副本（天境采集）的圈：直径 1024 格（用户 2026-12-23「圈大一点」）。 */
    public static final int WILD_BORDER_SIZE = 1024;

    /**
     * 无结构副本（D-241 天境采集）的摆位：不 locate、不认结构，直接在原点附近螺旋找一列有岛面的柱子摆舱，
     * 边界用固定的 {@code borderSize}（不按结构外接盒算）。
     *
     * <p>{@code box = null}（后续所有「按结构外接盒」的装饰/入口/补刷都会自动跳过）。</p>
     */
    public static Result placeWild(ServerLevel raid, int borderSize) {
        int[] offsets = {0, 0, 16, 0, -16, 0, 0, 16, 0, -16, 24, 24, -24, 24, 24, -24, -24, -24,
                40, 0, -40, 0, 0, 40, 0, -40, 56, 56, -56, 56, 56, -56, -56, -56,
                80, 0, -80, 0, 0, 80, 0, -80, 112, 0, -112, 0, 0, 112, 0, -112};
        int podX = -1;
        int podZ = -1;
        int surface = -1;
        for (int i = 0; i < offsets.length; i += 2) {
            int x = offsets[i];
            int z = offsets[i + 1];
            int h = surfaceHeight(raid, x, z);
            if (h >= 16) {
                podX = x;
                podZ = z;
                surface = h;
                break;
            }
        }
        int podY = -1;
        if (podX < 0) {
            podX = 0;
            podZ = 0;
            podY = 96;
            DungeonManager.LOGGER.warn("[dungeonmanager] wild placement: no island surface within 112 blocks of origin, "
                    + "pod floats at y=96");
        } else {
            DungeonManager.LOGGER.info("[dungeonmanager] wild placement: pod island column {} {} surface y={}",
                    podX, podZ, surface);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] wild placement: border {} (no structure, origin-centred)",
                borderSize);
        RaidBoundary.set(raid.dimension(), 0, 0, borderSize);
        return new Result(podX, podZ, 0, 0, BlockPos.ZERO, borderSize, true, null, podY);
    }

    /** 舱体占 9×9：半径 3 + 外扩一圈裙边。 */
    public static final int POD_SITE_HALF = 4;

    /**
     * 泰拉瑞亚长线维度（D-242 / D-258）的首次落点：不 locate、不认结构，从原点往外螺旋找一块**平地**摆舱。
     *
     * <p>用户口径「进入副本出生点需要检测个平原放置」：先只认平原类群系，找不到再放宽成任意平地；
     * 判据见 {@link #flatPodSite}（9×9 高差 ≤1、脚下实心不是水/树叶/原木、上方 5 格够舱体高度）。
     * 512 格内找不到才退回 {@link #placeWild}（日志会 warn）。</p>
     */
    public static Result placeTerraria(ServerLevel raid, int borderSize) {
        int tried = 0;
        int[] hit = null;
        for (int pass = 0; pass < 2 && hit == null; pass++) {
            for (int r = 0; r <= 512 && hit == null; r += 16) {
                int n = r == 0 ? 1 : 12;
                for (int i = 0; i < n && hit == null; i++) {
                    double ang = (Math.PI * 2.0 * i) / n;
                    int x = (int) Math.round(Math.cos(ang) * r);
                    int z = (int) Math.round(Math.sin(ang) * r);
                    tried++;
                    int h = flatPodSite(raid, x, z, pass == 0);
                    if (h >= 0) {
                        hit = new int[] {x, z, h};
                    }
                }
            }
        }
        if (hit == null) {
            DungeonManager.LOGGER.warn(
                    "[dungeonmanager] terraria placement: no flat 9x9 site within 512 blocks ({} tried), "
                            + "falling back to wild placement", tried);
            return placeWild(raid, borderSize);
        }
        DungeonManager.LOGGER.info(
                "[dungeonmanager] terraria placement: flat pod site ({}, {}) surface y={} ({} sites tried)",
                hit[0], hit[1], hit[2], tried);
        RaidBoundary.forget(raid.dimension());
        return new Result(hit[0], hit[1], 0, 0, BlockPos.ZERO, borderSize, true, null, -1);
    }

    /**
     * 9×9 能不能摆舱：中心与四周高差 ≤1、落脚是实心地面（不是水 / 树叶 / 原木）、上方 5 格是空的。
     *
     * @param plainOnly true = 还要这片群系是平原类（plains / meadow / prairie）
     * @return 地表高度（舱基面）；不行返回 -1
     */
    private static int flatPodSite(ServerLevel raid, int x, int z, boolean plainOnly) {
        if (plainOnly) {
            Holder<net.minecraft.world.level.biome.Biome> biome =
                    raid.getBiome(new BlockPos(x, 96, z));
            ResourceLocation id = raid.registryAccess()
                    .registryOrThrow(net.minecraft.core.registries.Registries.BIOME)
                    .getKey(biome.value());
            String path = id == null ? "" : id.getPath();
            if (!(path.contains("plains") || path.contains("meadow") || path.contains("prairie"))) {
                return -1;
            }
        }
        raid.getChunk(x >> 4, z >> 4);
        int h = raid.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (h < 16 || h > raid.getMaxBuildHeight() - 12) {
            return -1;
        }
        for (int dx = -POD_SITE_HALF; dx <= POD_SITE_HALF; dx++) {
            for (int dz = -POD_SITE_HALF; dz <= POD_SITE_HALF; dz++) {
                int cx = x + dx;
                int cz = z + dz;
                int hh = raid.getHeight(
                        net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz);
                if (Math.abs(hh - h) > 1) {
                    return -1;
                }
                BlockPos below = new BlockPos(cx, hh - 1, cz);
                BlockState state = raid.getBlockState(below);
                if (!state.isSolidRender(raid, below) || !state.getFluidState().isEmpty()) {
                    return -1;
                }
                if (state.is(BlockTags.LEAVES) || state.is(BlockTags.LOGS)) {
                    return -1;
                }
                for (int dy = 0; dy <= 4; dy++) {
                    BlockState above = raid.getBlockState(new BlockPos(cx, hh + dy, cz));
                    if (!above.isAir() && !above.canBeReplaced()) {
                        return -1;
                    }
                }
            }
        }
        return h;
    }

    /**
     * 浮空岛（天境界）的舱体柱：先试结构外侧那列（同原逻辑），下面是虚空就退到结构中心柱，
     * 还是没有就认栽 —— 把舱底抬到结构顶部上方 2 格，至少不是掉在 y=0 的虚空里。
     *
     * @return {@code {x, z, baseY}}，baseY = -1 表示「交回高度图自己找」
     */
    private static int[] floatingPodColumn(ServerLevel raid, BoundingBox box, int preferX, int preferZ,
            int centerX, int centerZ) {
        int h = surfaceHeight(raid, preferX, preferZ);
        if (h >= 16) {
            DungeonManager.LOGGER.info("[dungeonmanager] floating pod column {} {} on island surface y={}",
                    preferX, preferZ, h);
            return new int[] {preferX, preferZ, -1};
        }
        h = surfaceHeight(raid, centerX, centerZ);
        if (h >= 16) {
            DungeonManager.LOGGER.info("[dungeonmanager] floating pod column {} {} over structure center, "
                    + "island surface y={}", centerX, centerZ, h);
            return new int[] {centerX, centerZ, -1};
        }
        int fallback = box.maxY() + 2;
        DungeonManager.LOGGER.warn("[dungeonmanager] floating pod column {} {} has no island surface, "
                + "pod floats at y={} above structure top", preferX, preferZ, fallback);
        return new int[] {preferX, preferZ, fallback};
    }

    private static int surfaceHeight(ServerLevel raid, int x, int z) {
        raid.getChunk(x >> 4, z >> 4);
        return raid.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.WORLD_SURFACE, x, z);
    }

    /** 单次 locate，半径由调用方给（准备期分片用，D-035）；没找到返回 null。 */
    public static BlockPos locateOnce(ServerLevel raid, ResourceKey<Structure> target, int radiusChunks) {
        Holder<Structure> holder = raid.registryAccess()
                .registryOrThrow(Registries.STRUCTURE)
                .getHolder(target)
                .orElse(null);
        if (holder == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] structure {} missing from registry", target.location());
            return null;
        }
        long t0 = System.nanoTime();
        Pair<BlockPos, Holder<Structure>> hit = raid.getChunkSource().getGenerator().findNearestMapStructure(
                raid, HolderSet.direct(holder), BlockPos.ZERO, radiusChunks, false);
        long ms = (System.nanoTime() - t0) / 1_000_000L;
        if (hit == null || hit.getFirst() == null) {
            DungeonManager.LOGGER.info("[dungeonmanager] locate {} -> not found ({} ms)",
                    target.location(), ms);
            return null;
        }
        DungeonManager.LOGGER.info("[dungeonmanager] locate {} -> {} ({} blocks away, {} ms)",
                target.location(), hit.getFirst().toShortString(),
                (int) Math.sqrt(hit.getFirst().distSqr(BlockPos.ZERO)), ms);
        return hit.getFirst();
    }

    /** 结构外接盒；结构区块还没长出 valid start 时返回 null。 */
    private static BoundingBox boundingBox(ServerLevel raid, BlockPos structurePos, ResourceKey<Structure> target) {
        long t0 = System.nanoTime();
        LevelChunk chunk = raid.getChunk(structurePos.getX() >> 4, structurePos.getZ() >> 4);
        long ms = (System.nanoTime() - t0) / 1_000_000L;
        Structure structure = raid.registryAccess().registryOrThrow(Registries.STRUCTURE).get(target);
        if (structure == null) {
            return null;
        }
        StructureStart start = chunk.getAllStarts().get(structure);
        if (start == null || !start.isValid()) {
            DungeonManager.LOGGER.info("[dungeonmanager] structure chunk {} generated in {} ms without a valid start",
                    structurePos.toShortString(), ms);
            return null;
        }
        DungeonManager.LOGGER.info("[dungeonmanager] structure chunk {} generated in {} ms ({} pieces)",
                structurePos.toShortString(), ms, start.getPieces().size());
        return start.getBoundingBox();
    }
}
