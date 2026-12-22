package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * 霓虹界副本结构后处理装饰替换（2026-12-20 用户定：「书柜换成更赛博朋克外观、箱子也要、结构里放酿造台不对」）。
 *
 * <p>只对霓虹界副本生效（{@code spec.id()} 以 {@code cyber_} 开头，或结构命名空间是
 * {@code createcybernetics}，或结构是 {@code dungeonmanager:cyber_hideout}）；WDA / 灾变 / 主世界不动。</p>
 *
 * <ul>
 *   <li>{@code minecraft:bookshelf} → {@code dungeonmanager:metal_bookshelf}（现代金属书架，整方块；
 *       掉落走方块自己的 loot table：无精准采集掉 3 本书，精准采集掉方块本身）。</li>
 *   <li>{@code minecraft:chest} / {@code minecraft:trapped_chest} → {@code dungeonmanager:cyber_crate}
 *       （{@link com.mcpack.dungeonmanager.block.CyberCrateBlock}，静态模型用 cityworld 的板条箱堆）。
 *       替换前把旧箱子方块实体的 NBT（LootTable / LootTableSeed / Items / CustomName 等）存下来，
 *       换完写进新方块实体，战利品照旧。</li>
 *   <li>{@code minecraft:brewing_stand} → {@code createcybernetics:machine_casing}（最安全：单 variant、
 *       cube_all、无属性、无方块实体）。</li>
 * </ul>
 *
 * <p>扫描范围限定在 {@code placement.box()} 里，逐区块读 {@link LevelChunk#getBlockState}（不反复走
 * Level 的区块表）；被改动的区块会强制加载到进本那一刻（和撤离舱 / 入口辅助同一套原因：准备期没人、
 * 区块一卸载重生成会把改动盖回去），进本时 {@link #release} 放开。</p>
 */
public final class RaidCyberDecor {

    private static final String CITYWORLD = "cityworld_cyberpunk";
    private static final String CYBERNETICS = "createcybernetics";
    private static final ResourceLocation MACHINE_CASING_ID =
            ResourceLocation.fromNamespaceAndPath(CYBERNETICS, "machine_casing");
    /** CityWorld 赛博朋克扩展自带的两种容器（世界生成时带 LootTable：chests/dumpster、chests/garbage_can）。 */
    private static final ResourceLocation CITY_DUMPSTER_ID =
            ResourceLocation.fromNamespaceAndPath(CITYWORLD, "dumpster");
    private static final ResourceLocation CITY_GARBAGE_ID =
            ResourceLocation.fromNamespaceAndPath(CITYWORLD, "garbage_can");
    private static final ResourceKey<Structure> CYBER_HIDEOUT =
            ResourceKey.create(net.minecraft.core.registries.Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, "cyber_hideout"));
    private static final ResourceKey<Structure> CYBER_DATA_CENTER =
            ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, "cyber_data_center"));

    /** 第三章城市搜刮：以撤离舱为圆心扫描的半径（格）。 */
    private static final int CITY_SCAN_RADIUS = 96;
    /** 扫描范围离副本边界至少留这么多格（出界会扣血）。 */
    private static final int CITY_BORDER_MARGIN = 8;

    /** 装饰改动过的区块（准备期钉住，进本时放开），和 RaidEntranceAid 的 FORCED 同构。 */
    private static final Map<ResourceKey<Level>, List<Long>> FORCED = new ConcurrentHashMap<>();

    private RaidCyberDecor() {
    }

    /** 这一局是不是霓虹界副本（决定要不要做装饰替换）。 */
    public static boolean isCyberRaid(RaidSpec spec, ResourceKey<Structure> target) {
        if (spec != null && spec.id() != null && spec.id().startsWith("cyber_")) {
            return true;
        }
        if (target == null) {
            return false;
        }
        ResourceLocation loc = target.location();
        return CYBERNETICS.equals(loc.getNamespace()) || CYBER_HIDEOUT.equals(target);
    }

    /**
     * 在 {@code RaidEntranceAid.apply(...)} 之后调用（准备期 {@code build} 阶段）。
     * 只改结构外接盒里这三类方块；撤离舱保护范围内的跳过。
     */
    public static void apply(ServerLevel level, RaidPlacement.Result placement,
            ResourceKey<Structure> target, RaidSpec spec) {
        String id = target == null ? "?" : target.location().toString();
        if (!isCyberRaid(spec, target)) {
            return;
        }
        if (placement == null || !placement.found() || placement.box() == null) {
            DungeonManager.LOGGER.info("[dungeonmanager] cyber decor: skipped {} (no structure bbox)", id);
            return;
        }
        Block rackBlock = DungeonManager.METAL_BOOKSHELF.get();
        Block casingBlock = builtinBlock(MACHINE_CASING_ID);
        Block crateBlock = DungeonManager.CYBER_CRATE.get();
        if (casingBlock == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] cyber decor: {} missing, brewing stand left as-is",
                    MACHINE_CASING_ID);
        }

        BoundingBox box = placement.box();
        int yMin = Math.max(level.getMinBuildHeight(), box.minY());
        int yMax = Math.min(level.getMaxBuildHeight() - 1, box.maxY());
        int shelves = 0;
        int chests = 0;
        int trapped = 0;
        int brewing = 0;
        int surgeryChambers = 0;
        BlockPos firstChamberTop = null;
        Block chamberTopBlock = builtinBlock(ResourceLocation.fromNamespaceAndPath(CYBERNETICS, "surgery_chamber_top"));
        int shelfSkipped = 0;
        int chestFailed = 0;
        long t0 = System.nanoTime();

        for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) {
            for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) {
                // 结构分块生成：还没生成的区块在这里按种子补出来，否则扫不到它的 piece 方块
                LevelChunk chunk = level.getChunk(cx, cz);
                int x0 = Math.max(box.minX(), cx << 4);
                int x1 = Math.min(box.maxX(), (cx << 4) + 15);
                int z0 = Math.max(box.minZ(), cz << 4);
                int z1 = Math.min(box.maxZ(), (cz << 4) + 15);
                boolean touched = false;
                for (int x = x0; x <= x1; x++) {
                    for (int z = z0; z <= z1; z++) {
                        for (int y = yMin; y <= yMax; y++) {
                            BlockPos pos = new BlockPos(x, y, z);
                            BlockState state = chunk.getBlockState(pos);
                            if (state.isAir()) {
                                continue;
                            }
                            boolean isShelf = state.is(Blocks.BOOKSHELF);
                            boolean isChest = state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST)
                                    || state.is(Blocks.BARREL);
                            boolean isBrewing = state.is(Blocks.BREWING_STAND);
                            if (chamberTopBlock != null && state.is(chamberTopBlock)) {
                                surgeryChambers++;
                                if (firstChamberTop == null) {
                                    firstChamberTop = pos.immutable();
                                }
                            }
                            if (!isShelf && !isChest && !isBrewing) {
                                continue;
                            }
                            if (RaidPod.isProtected(level.dimension(), pos)) {
                                continue;
                            }
                            if (isShelf) {
                                if (rackBlock == null) {
                                    shelfSkipped++;
                                } else if (replaceBookshelf(level, pos, state, rackBlock)) {
                                    shelves++;
                                    touched = true;
                                }
                            } else if (isChest) {
                                boolean wasTrapped = state.is(Blocks.TRAPPED_CHEST);
                                if (replaceContainer(level, pos, state, crateBlock, null)) {
                                    chests++;
                                    if (wasTrapped) {
                                        trapped++;
                                    }
                                    touched = true;
                                } else {
                                    chestFailed++;
                                }
                            } else if (casingBlock != null
                                    && level.setBlock(pos, casingBlock.defaultBlockState(), Block.UPDATE_CLIENTS)) {
                                brewing++;
                                touched = true;
                            }
                        }
                    }
                }
                if (touched) {
                    forceChunk(level, cx, cz);
                }
            }
        }

        DungeonManager.LOGGER.info(
                "[dungeonmanager] cyber decor: replaced bookshelf {} -> metal_bookshelf, chest {}, brewing {} "
                        + "(dimension {}) bbox {} in {} ms",
                shelves, chests, brewing, level.dimension().location(), box,
                (System.nanoTime() - t0) / 1_000_000L);
        if (surgeryChambers > 0) {
            DungeonManager.LOGGER.info("[dungeonmanager] cyber decor: lab surgery room present ({} chamber top)", surgeryChambers);
        }
        if ("createcybernetics:lab".equals(id)) {
            spawnRipperDoctor(level, placement);
        }
        // 第二章藏身处：工作间里刷剧情引导 NPC「潜客」（自装手术位和网潜入门箱都在 NBT 里）
        if (CYBER_HIDEOUT.equals(target) || (spec != null && "cyber_hideout".equals(spec.id()))) {
            HideoutNetrunner.spawn(level, box);
        }
        if (trapped > 0) {
            DungeonManager.LOGGER.info("[dungeonmanager] cyber decor: of {} chest(s), {} were trapped chest(s)",
                    chests, trapped);
        }
        if (shelfSkipped > 0 || chestFailed > 0) {
            DungeonManager.LOGGER.warn("[dungeonmanager] cyber decor: skipped bookshelf {} (block missing), "
                    + "chest replace failed {}", shelfSkipped, chestFailed);
        }
    }

    /** 这一局是不是第三章数据中心（城市搜刮 + 通缉追捕）。 */
    public static boolean isCityRaid(RaidSpec spec, ResourceKey<Structure> target) {
        if (spec != null && "cyber_data_center".equals(spec.id())) {
            return true;
        }
        return CYBER_DATA_CENTER.equals(target);
    }

    /**
     * 第三章城市搜刮装饰（2026-12-21）：把撤离舱周边城市区域里 CityWorld 自带的容器
     * （{@code cityworld_cyberpunk:dumpster} / {@code garbage_can}，世界生成时自带 LootTable）和
     * 原版箱子 / 陷阱箱 / 木桶换成我们的加密储物柜（{@link DungeonManager#CYBER_CRATE}），
     * 书架统一换成 {@code dungeonmanager:metal_bookshelf}。
     *
     * <p>只替换<b>真正带 LootTable 的容器</b>：没有 LootTable 的装饰木桶 / 空箱保持原方块不动
     * （否则会变成满城空箱还触发通缉）。带 LootTable 的容器保留 LootTableSeed / Items，
     * 战利品表做赛博化重映射：{@code cityworld_cyberpunk:chests/dumpster} → {@code dungeonmanager:chests/city_dumpster}、
     * {@code chests/garbage_can} → {@code city_garbage_can}、{@code chests/shop_*} → 对应的
     * {@code city_shop_*}；原版 {@code minecraft:chests/*} 保留原表。不改容器里原来装的东西，也不新摆容器。</p>
     *
     * <p>在 {@link #apply}（结构 bbox 内的替换）之后调用，所以结构里的箱子已经换过了，这里只会扫到城市里的。
     * 扫描范围以撤离舱（玩家落点）为圆心、{@link #CITY_SCAN_RADIUS} 格为半径，并收在副本边界以内；
     * 逐区块按 section 的 palette 先筛（{@code maybeHas}），只对有目标的 section 逐格看。
     * 改动过的区块钉住强制加载到进本（{@link #release} 放开），其余区块不钉。</p>
     */
    public static void applyCity(ServerLevel level, RaidPlacement.Result placement,
            ResourceKey<Structure> target, RaidSpec spec) {
        if (!isCityRaid(spec, target)) {
            return;
        }
        String id = target == null ? "?" : target.location().toString();
        if (placement == null || !placement.found() || placement.box() == null) {
            DungeonManager.LOGGER.info("[dungeonmanager] city decor: skipped {} (no structure bbox)", id);
            return;
        }
        Block rackBlock = DungeonManager.METAL_BOOKSHELF.get();
        Block crateBlock = DungeonManager.CYBER_CRATE.get();
        Block dumpsterBlock = builtinBlock(CITY_DUMPSTER_ID);
        Block garbageBlock = builtinBlock(CITY_GARBAGE_ID);
        if (dumpsterBlock == null && garbageBlock == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] city decor: city containers ({}, {}) missing",
                    CITY_DUMPSTER_ID, CITY_GARBAGE_ID);
        }
        Predicate<BlockState> wanted = state -> state.is(Blocks.BOOKSHELF) || state.is(Blocks.CHEST)
                || state.is(Blocks.TRAPPED_CHEST) || state.is(Blocks.BARREL)
                || (dumpsterBlock != null && state.is(dumpsterBlock))
                || (garbageBlock != null && state.is(garbageBlock));

        int centerX = placement.podX();
        int centerZ = placement.podZ();
        int radius = CITY_SCAN_RADIUS;
        RaidBoundary.Rect rect = RaidBoundary.get(level.dimension());
        if (rect != null) {
            int off = (int) Math.ceil(Math.max(Math.abs(centerX - rect.centerX()), Math.abs(centerZ - rect.centerZ())));
            radius = Math.min(radius, rect.halfSize() - CITY_BORDER_MARGIN - off);
        }
        if (radius < 16) {
            radius = 16;
        }
        long tAll = System.nanoTime();
        long tChunks = 0L;
        long tScan = 0L;
        int chunks = 0;
        int shelves = 0;
        int chests = 0;
        int barrels = 0;
        int dumpsters = 0;
        int garbage = 0;
        int skippedEmpty = 0;
        int failed = 0;
        Map<String, Integer> tableCounts = new TreeMap<>();
        int yMin = level.getMinBuildHeight();
        int yMax = level.getMaxBuildHeight() - 1;
        int cx0 = (centerX - radius) >> 4;
        int cx1 = (centerX + radius) >> 4;
        int cz0 = (centerZ - radius) >> 4;
        int cz1 = (centerZ + radius) >> 4;
        for (int cx = cx0; cx <= cx1; cx++) {
            for (int cz = cz0; cz <= cz1; cz++) {
                long tc = System.nanoTime();
                LevelChunk chunk = level.getChunk(cx, cz);
                tChunks += System.nanoTime() - tc;
                chunks++;
                boolean touched = false;
                long ts = System.nanoTime();
                LevelChunkSection[] sections = chunk.getSections();
                for (int si = 0; si < sections.length; si++) {
                    LevelChunkSection section = sections[si];
                    if (section == null || section.hasOnlyAir() || !section.getStates().maybeHas(wanted)) {
                        continue;
                    }
                    int baseY = chunk.getSectionYFromSectionIndex(si) << 4;
                    for (int ly = 0; ly < 16; ly++) {
                        int y = baseY + ly;
                        if (y < yMin || y > yMax) {
                            continue;
                        }
                        for (int lx = 0; lx < 16; lx++) {
                            for (int lz = 0; lz < 16; lz++) {
                                BlockState state = section.getBlockState(lx, ly, lz);
                                if (!wanted.test(state)) {
                                    continue;
                                }
                                BlockPos pos = new BlockPos((cx << 4) + lx, y, (cz << 4) + lz);
                                if (RaidPod.isProtected(level.dimension(), pos)) {
                                    continue;
                                }
                                if (state.is(Blocks.BOOKSHELF)) {
                                    if (replaceBookshelf(level, pos, state, rackBlock)) {
                                        shelves++;
                                        touched = true;
                                    }
                                    continue;
                                }
                                // 只换真正带 LootTable 的容器；装饰木桶 / 空箱保持原方块不动
                                BlockEntity oldBe = level.getBlockEntity(pos);
                                if (!(oldBe instanceof RandomizableContainerBlockEntity rc)
                                        || rc.getLootTable() == null) {
                                    skippedEmpty++;
                                    continue;
                                }
                                ResourceLocation origTable = rc.getLootTable().location();
                                ResourceLocation mapped = remapCityLoot(origTable);
                                tableCounts.merge(origTable + " -> " + mapped, 1, Integer::sum);
                                boolean wasChest = state.is(Blocks.CHEST) || state.is(Blocks.TRAPPED_CHEST);
                                boolean wasBarrel = state.is(Blocks.BARREL);
                                boolean wasDumpster = dumpsterBlock != null && state.is(dumpsterBlock);
                                boolean wasGarbage = garbageBlock != null && state.is(garbageBlock);
                                if (!replaceContainer(level, pos, state, crateBlock, mapped)) {
                                    failed++;
                                    continue;
                                }
                                touched = true;
                                if (wasDumpster) {
                                    dumpsters++;
                                } else if (wasGarbage) {
                                    garbage++;
                                } else if (wasChest) {
                                    chests++;
                                } else if (wasBarrel) {
                                    barrels++;
                                }
                            }
                        }
                    }
                }
                tScan += System.nanoTime() - ts;
                if (touched) {
                    forceChunk(level, cx, cz);
                }
            }
        }
        DungeonManager.LOGGER.info("[dungeonmanager] city decor: scanned {} chunk(s) r={} around pod ({}, {}) in {} ms "
                        + "(chunk load {} ms, scan {} ms), replaced bookshelf {} -> metal_bookshelf, "
                        + "replaced container {} (dumpster {}, garbage_can {}, chest {}, barrel {}), "
                        + "skippedEmpty {}, failed {}; loot tables {}",
                chunks, radius, centerX, centerZ, (System.nanoTime() - tAll) / 1_000_000L,
                tChunks / 1_000_000L, tScan / 1_000_000L,
                shelves, dumpsters + garbage + chests + barrels,
                dumpsters, garbage, chests, barrels, skippedEmpty, failed, tableCounts);
        // 剧情化引导 NPC「线人」：撤离舱旁的地面
        CityInformant.spawn(level, placement);
    }

    /** 撤离舱周围找引导 NPC 落点的偏移（舱体半径 3、门朝南 z+3，避开门口和舱体本身）。 */
    private static final int[][] POD_OFFSETS = {
            {4, 4}, {4, -4}, {-4, 4}, {-4, -4}, {6, 0}, {-6, 0},
            {6, -3}, {-6, -3}, {0, -6}, {6, 3}, {-6, 3}, {5, 6}, {-5, 6}
    };

    /**
     * 驻场义体医生（mod 原生 Ripper）：不进手术房、也不站结构起点，先站到撤离舱外的地面
     * （玩家落地第一眼就能碰上，第一章入本任务就是「和他说话」），舱边没位置才退回结构起点周围。
     */
    private static void spawnRipperDoctor(ServerLevel level, RaidPlacement.Result placement) {
        var ripperId = ResourceLocation.fromNamespaceAndPath(CYBERNETICS, "ripper");
        var type = BuiltInRegistries.ENTITY_TYPE.get(ripperId);
        if (type == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] ripper entity type missing, skipped");
            return;
        }
        BlockPos origin = placement == null ? null : placement.structurePos();
        if (origin == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] lab ripper doctor: no structure origin, skipped");
            return;
        }
        // 2026-12-22：第一章入本任务就是「先找义体医生说话」。玩家落地在撤离舱里，
        // 向导先站到舱外那块地面（和第二章潜客 / 第三章线人同一套落点），找不到再退回结构起点。
        BlockPos spot = placement == null ? null : findSpotNearPod(level, placement.podX(), placement.podZ());
        if (spot != null) {
            DungeonManager.LOGGER.info("[dungeonmanager] lab ripper doctor: picked surface spot {} next to pod ({}, {})",
                    spot.toShortString(), placement.podX(), placement.podZ());
        } else {
            // 先把起点附近区块生成出来，heightmap 才准
            for (int cx = (origin.getX() - 12) >> 4; cx <= (origin.getX() + 12) >> 4; cx++) {
                for (int cz = (origin.getZ() - 12) >> 4; cz <= (origin.getZ() + 12) >> 4; cz++) {
                    level.getChunk(cx, cz);
                }
            }
            for (int r = 2; r <= 10 && spot == null; r++) {
                for (int dx = -r; dx <= r && spot == null; dx++) {
                    for (int dz = -r; dz <= r && spot == null; dz++) {
                        if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                            continue;
                        }
                        int x = origin.getX() + dx;
                        int z = origin.getZ() + dz;
                        int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
                        BlockPos feet = new BlockPos(x, y, z);
                        if (standableSurface(level, feet)) {
                            spot = feet;
                        }
                    }
                }
            }
        }
        if (spot == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] lab ripper doctor: no surface spot near entrance {}",
                    origin.toShortString());
            return;
        }
        int cx = spot.getX() >> 4;
        int cz = spot.getZ() >> 4;
        level.getChunk(cx, cz);
        forceChunk(level, cx, cz);
        var entity = type.create(level);
        if (entity == null) {
            return;
        }
        entity.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, 180.0F, 0.0F);
        entity.setCustomName(net.minecraft.network.chat.Component.literal("义体医生"));
        entity.setCustomNameVisible(true);
        if (entity instanceof net.minecraft.world.entity.Mob mob) {
            mob.setPersistenceRequired();
            // 2026-12-22：站桩向导——不巡逻、不追人、对话期间也不会自己走开
            mob.setNoAi(true);
        }
        // 向导不是来打架的：别被副本里的实验品顺手打掉（打掉了这条任务就完不成）
        entity.setInvulnerable(true);
        if (level.addFreshEntity(entity)) {
            DungeonManager.LOGGER.info("[dungeonmanager] lab ripper doctor placed at {} (surface entrance near {}, noAi=true)",
                    spot.toShortString(), origin.toShortString());
        } else {
            DungeonManager.LOGGER.warn("[dungeonmanager] lab ripper doctor: addFreshEntity failed at {}",
                    spot.toShortString());
        }
    }

    /**
     * 撤离舱周围找一块露天能站人的地面（和第二章潜客 / 第三章线人用的同一套落点偏移）：
     * 脚/头两格空气、脚下实心、不泡水、不在舱体保护范围里。找不到返回 null。
     */
    private static BlockPos findSpotNearPod(ServerLevel level, int podX, int podZ) {
        for (int[] off : POD_OFFSETS) {
            int x = podX + off[0];
            int z = podZ + off[1];
            level.getChunk(x >> 4, z >> 4);
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
            BlockPos feet = new BlockPos(x, y, z);
            if (feet.getY() <= level.getMinBuildHeight() + 1) {
                continue;
            }
            if (standableSurface(level, feet) && !RaidPod.isProtected(level.dimension(), feet)) {
                return feet;
            }
        }
        return null;
    }

    /** 地表能站人的格子：脚/头两格空气、脚下实心、不泡水。 */
    private static boolean standableSurface(ServerLevel level, BlockPos feet) {
        BlockState f = level.getBlockState(feet);
        BlockState up = level.getBlockState(feet.above());
        BlockState below = level.getBlockState(feet.below());
        return f.isAir() && up.isAir() && below.blocksMotion()
                && f.getFluidState().isEmpty() && below.getFluidState().isEmpty();
    }

    /** 释放准备期钉住的区块（进本传送后调用，和撤离舱 / 入口辅助同一时机）。 */

    public static void release(ServerLevel level) {
        if (level == null) {
            return;
        }
        List<Long> list = FORCED.remove(level.dimension());
        if (list == null || list.isEmpty()) {
            return;
        }
        for (long key : list) {
            level.setChunkForced(unpackX(key), unpackZ(key), false);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] cyber decor: released {} forced chunk(s) in {}",
                list.size(), level.dimension().location());
    }

    /** 维度被拆时清记录（区块随维度一起没了）。 */
    public static void forget(ResourceKey<Level> key) {
        FORCED.remove(key);
    }

    public static void reset() {
        FORCED.clear();
        HideoutNetrunner.reset();
        CityInformant.reset();
    }

    // ---- 替换实现 ----

    /**
     * 城市容器战利品表重映射（2026-12-21）：CityWorld 自带的 dumpster / garbage_can / shop_* 是原版垃圾，
     * 换成我们的赛博调性战利品表；CityWorld 本体给城市建筑容器挂的 {@code cityworld:chests/*}（桶/箱子）
     * 也按类别换成食物/医疗/废料表，避免开出原版杂物和金币；原版 {@code minecraft:chests/*} 保持不动。
     */
    private static ResourceLocation remapCityLoot(ResourceLocation table) {
        String ns = table.getNamespace();
        String path = table.getPath();
        if (CITYWORLD.equals(ns)) {
            if ("chests/dumpster".equals(path)) {
                return id("chests/city_dumpster");
            }
            if ("chests/garbage_can".equals(path)) {
                return id("chests/city_garbage_can");
            }
            if ("chests/shop_cyberdecks".equals(path)) {
                return id("chests/city_shop_cyberdecks");
            }
            if ("chests/shop_noodle_bar".equals(path)) {
                return id("chests/city_shop_noodle");
            }
            if ("chests/shop_street_doc".equals(path)) {
                return id("chests/city_shop_doc");
            }
            if (path.startsWith("chests/shop_")) {
                return id("chests/city_shop_cyberdecks");
            }
            return table;
        }
        if ("cityworld".equals(ns) && path.startsWith("chests/")) {
            String p = path.toLowerCase(java.util.Locale.ROOT);
            if (p.contains("food") || p.contains("bakery") || p.contains("cafe") || p.contains("grocer")
                    || p.contains("butcher") || p.contains("fishmonger") || p.contains("greengrocer")) {
                return id("chests/city_shop_noodle");
            }
            if (p.contains("pharmacy") || p.contains("hospital") || p.contains("apothecary")
                    || p.contains("medical")) {
                return id("chests/city_shop_doc");
            }
            if (p.contains("shop")) {
                return id("chests/city_shop_cyberdecks");
            }
            return id("chests/city_garbage_can");
        }
        return table;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, path);
    }

    /** 书架 → 金属书架（保留原水平朝向；金属书架没有 facing 属性时直接用默认状态）。 */
    private static boolean replaceBookshelf(ServerLevel level, BlockPos pos, BlockState old, Block rackBlock) {
        BlockState rack = rackBlock.defaultBlockState();
        Property<?> facingProp = rackBlock.getStateDefinition().getProperty("facing");
        if (facingProp instanceof DirectionProperty dirs) {
            Direction facing = Direction.Plane.HORIZONTAL.getRandomDirection(level.random);
            if (old.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                Direction oldFacing = old.getValue(BlockStateProperties.HORIZONTAL_FACING);
                if (dirs.getPossibleValues().contains(oldFacing)) {
                    facing = oldFacing;
                }
            }
            if (!dirs.getPossibleValues().contains(facing)) {
                facing = Direction.NORTH;
            }
            rack = rack.setValue(dirs, facing);
        }
        return level.setBlock(pos, rack, Block.UPDATE_CLIENTS);
    }

    /**
     * 容器（箱子 / 陷阱箱 / 木桶 / CityWorld 的 dumpster、garbage_can）→ cyber_crate，并把旧方块实体的 NBT
     * （LootTable、LootTableSeed、Items、CustomName…）搬到新方块实体上，战利品不丢、也不先撒一地。
     * 传入的 {@code mappedLoot} 非空时覆盖 NBT 里的 LootTable（CityWorld 垃圾表重映射）。
     *
     * <p>关键顺序：先读 NBT → {@code level.removeBlockEntity(pos)} 摘掉旧实体（原版
     * {@code ChestBlock.onRemove → Containers.dropContentsOnDestroy} 会在方块变化时把容器内容撒出来，
     * 不摘就双份）→ setBlock → 拿新方块实体把 NBT 写回去。</p>
     *
     * <p>CityWorld 的 dumpster / garbage_can 是它自己的方块（{@code BinBlockEntity extends
     * RandomizableContainerBlockEntity}），方块状态带 facing、没有箱子那套 type；这里按 facing 对齐朝向，
     * NBT 里的 LootTable / LootTableSeed / Items 键名和原版容器一致，直接写进 {@code CyberCrateBlockEntity}。</p>
     */
    private static boolean replaceContainer(ServerLevel level, BlockPos pos, BlockState old, Block crateBlock,
            ResourceLocation mappedLoot) {
        BlockEntity oldBe = level.getBlockEntity(pos);
        CompoundTag saved = oldBe == null ? null : oldBe.saveWithFullMetadata(level.registryAccess());
        if (saved == null) {
            return false;
        }
        if (mappedLoot != null) {
            saved.putString("LootTable", mappedLoot.toString());
        }
        level.removeBlockEntity(pos);

        Direction facing = old.hasProperty(ChestBlock.FACING) ? old.getValue(ChestBlock.FACING) : Direction.NORTH;
        BlockState next = crateBlock.defaultBlockState().setValue(ChestBlock.FACING, facing);
        if (!level.setBlock(pos, next, Block.UPDATE_CLIENTS)) {
            // 理论上不会失败；失败就把旧 NBT 写回原方块实体已经来不及，打日志留痕
            DungeonManager.LOGGER.warn("[dungeonmanager] cyber decor: setBlock failed at {} ({})",
                    pos.toShortString(), old);
            return false;
        }
        BlockEntity newBe = level.getBlockEntity(pos);
        if (newBe == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] cyber decor: new crate at {} has no block entity, "
                    + "loot lost", pos.toShortString());
            return true;
        }
        // 旧 id 是 minecraft:chest / trapped_chest / cityworld 方块，别留进新实体
        saved.remove("id");
        newBe.loadWithComponents(saved, level.registryAccess());
        newBe.setChanged();
        level.sendBlockUpdated(pos, old, next, Block.UPDATE_CLIENTS);
        return true;
    }

    // ---- 工具 ----

    private static Block builtinBlock(ResourceLocation id) {
        return BuiltInRegistries.BLOCK.getOptional(id).orElse(null);
    }

    private static void forceChunk(ServerLevel level, int cx, int cz) {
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
