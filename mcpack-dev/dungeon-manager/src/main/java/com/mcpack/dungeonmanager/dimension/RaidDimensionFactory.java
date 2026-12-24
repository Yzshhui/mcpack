package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.biome.MultiNoiseBiomeSource;
import net.minecraft.world.level.biome.MultiNoiseBiomeSourceParameterList;
import net.minecraft.world.level.biome.TheEndBiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.NoiseGeneratorSettings;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;

/**
 * 造一个一次性副本维度：主世界同款地形生成器 + 新种子。
 *
 * 地形用 overworld 的 multi-noise 预设（灾变的被诅咒金字塔只在沙漠群系生成，
 * 维度里必须能出沙漠）；种子走 {@link RaidSeedManager} + MixinRandomState。
 */
public final class RaidDimensionFactory {

    /**
     * 天境界的结构集间距（ChunkPos）：spacing 20 / separation 6（≈ 320 格一格、相邻至少 224 格）。
     * 天境原始的 spacing 6（青铜，≈96 格）在 512 直径的一局里会刷出好几座、spacing 36 又太大；
     * 20 保证一局只撞见一座，同时 locate 仍能立刻找到（见 {@link RaidCuration#setSpacing}）。
     */
    public static final int AETHER_SPACING = 20;
    public static final int AETHER_SEPARATION = 6;

    private RaidDimensionFactory() {
    }

    /** 建维度并登记到 {@link RaidDimensions}，返回新维度；失败返回 null。 */
    public static ServerLevel create(MinecraftServer server, long seed) {
        // 默认只长 dungeons_arise 的结构：原版（矿井/试炼密室…）和以后任何 mod 的结构集都被剪掉
        java.util.Set<ResourceKey<Structure>> wda = RaidCuration.allFromNamespace(
                server.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.STRUCTURE),
                "dungeons_arise");
        return create(server, seed, wda, RaidSpec.DimensionKind.OVERWORLD);
    }

    /**
     * 带结构白名单的版本：这一局只会生成 curation 里的结构（null / 空 = 原版行为）。
     * 白名单靠 {@link RaidCuration} 的 ThreadLocal 传进 {@code ChunkGeneratorStructureState} 的构造。
     */
    public static ServerLevel create(MinecraftServer server, long seed,
            java.util.Collection<ResourceKey<Structure>> curation) {
        return create(server, seed, curation, RaidSpec.DimensionKind.OVERWORLD);
    }

    /**
     * 带结构白名单 + 维度地形族的版本（D-045）：灾变的下界/末地建筑要对应
     * the_nether / the_end 的维度类型 + 噪声设置 + 生物群系源才长得出。
     */
    public static ServerLevel create(MinecraftServer server, long seed,
            java.util.Collection<ResourceKey<Structure>> curation, RaidSpec.DimensionKind kind) {
        return create(server, seed, curation, kind, false);
    }

    /**
     * 同上 + 要不要关掉原版自然刷怪（{@code noVanillaMobs}，霓虹界副本用）。
     * 关法：噪声维度换一份 {@code disable_mob_generation=true} 的 NoiseGeneratorSettings；
     * 超平坦维度换 the_void 群系（plains 会刷僵尸/史莱姆）。结构 NBT 里的实体、刷怪笼、我们的补刷都不受影响。
     */
    public static ServerLevel create(MinecraftServer server, long seed,
            java.util.Collection<ResourceKey<Structure>> curation, RaidSpec.DimensionKind kind,
            boolean noVanillaMobs) {
        return create(server, seed, curation, kind, noVanillaMobs, false);
    }

    /**
     * 同上 + 要不要用 CityWorld 赛博城市生成器当背景地形（{@code cityBackground}，霓虹界副本）。
     * 背景生成器优先：CityWorld 不在 / 参数没加载 / codec 解析失败 → 打 warn 回退到 {@code kind} 对应的现行生成器。
     * 维度类型仍是 overworld；结构白名单照旧走 {@link RaidCuration}（CityWorld.createState 也会走
     * {@code ChunkGeneratorStructureState.createForNormal}，被 MixinChunkGeneratorStructureState 拦下裁剪）。
     */
    public static ServerLevel create(MinecraftServer server, long seed,
            java.util.Collection<ResourceKey<Structure>> curation, RaidSpec.DimensionKind kind,
            boolean noVanillaMobs, boolean cityBackground) {
        boolean aether = kind == RaidSpec.DimensionKind.AETHER;
        if (curation == null || curation.isEmpty()) {
            if (aether) {
                RaidCuration.setSpacing(AETHER_SPACING, AETHER_SEPARATION);
            }
            try {
                return createInternal(server, seed, kind, noVanillaMobs, cityBackground);
            } finally {
                if (aether) {
                    RaidCuration.clearSpacing();
                }
            }
        }
        RaidCuration.setPending(curation);
        if (aether) {
            RaidCuration.setSpacing(AETHER_SPACING, AETHER_SEPARATION);
        }
        try {
            return createInternal(server, seed, kind, noVanillaMobs, cityBackground);
        } finally {
            RaidCuration.clearPending();
            if (aether) {
                RaidCuration.clearSpacing();
            }
        }
    }

    private static ServerLevel createInternal(MinecraftServer server, long seed, RaidSpec.DimensionKind kind) {
        return createInternal(server, seed, kind, false, false);
    }

    private static ServerLevel createInternal(MinecraftServer server, long seed, RaidSpec.DimensionKind kind,
            boolean noVanillaMobs, boolean cityBackground) {
        // 进入前顺手清扫：没有玩家的副本维度直接拆（含用 tp/命令离开、退存档留下的）
        cleanupEmptyRaids(server);
        ServerLevel overworld = server.overworld();
        if (overworld == null) {
            DungeonManager.LOGGER.error("[dungeonmanager] overworld missing, cannot create raid dimension");
            return null;
        }

        ResourceKey<Level> key;
        long useSeed = seed;
        if (kind == RaidSpec.DimensionKind.CONFLUENCE) {
            // D-242 / D-243：泰拉瑞亚长线副本走固定 key；还活着就直接复用（重进），否则按存档里的种子重建（跨重启）
            key = RaidDimensions.terrariaKey();
            ServerLevel alive = server.getLevel(key);
            if (alive != null) {
                DungeonManager.LOGGER.info("[dungeonmanager] terraria dimension {} alive, reusing it", key.location());
                return alive;
            }
            TerrariaRun.Data run = TerrariaRun.of(server);
            if (run.isActive()) {
                useSeed = run.seed();
                DungeonManager.LOGGER.info("[dungeonmanager] terraria dimension {} reloaded from disk (seed {})",
                        key.location(), useSeed);
            } else {
                // D-261：上一局死在维度里时目录可能没删干净（Windows 上 DH 的 sqlite / 区块文件还占着）——
                // 同 key 的目录还在的话新维度会把旧 region 读回来（「世界没重置」），开新局前再清一次
                boolean wiped = wipeTerrariaFolder(server, 3, 250L);
                if (!wiped) {
                    DungeonManager.LOGGER.error("[dungeonmanager] old terraria world data still on disk before "
                            + "starting a new run: {}", terrariaFolder(server));
                }
                run.start(useSeed);
                // D-248：新开一局 = 汇流进度也从头（boss 表 + 阶段清回 BEFORE_SKELETRON）
                TerrariaProgress.resetConfluenceProgress();
                DungeonManager.LOGGER.info("[dungeonmanager] terraria dimension {} started (seed {}, old world wiped {})",
                        key.location(), useSeed, wiped);
            }
        } else {
            do {
                key = RaidDimensions.nextKey();
            } while (server.getLevel(key) != null);
        }
        RegistryAccess.Frozen registries = server.registryAccess();
        Registry<DimensionType> dimTypes = registries.registryOrThrow(Registries.DIMENSION_TYPE);
        Registry<NoiseGeneratorSettings> noiseSettings = registries.registryOrThrow(Registries.NOISE_SETTINGS);
        Registry<MultiNoiseBiomeSourceParameterList> presets =
                registries.registryOrThrow(Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST);

        Holder<DimensionType> dimType = null;
        ChunkGenerator generator = null;
        // 霓虹界副本：优先 CityWorld 赛博城市背景（维度类型仍 overworld）。失败 / 未装 / 参数缺失 → generator 仍是 null，
        // 落到下面的 switch 走现行生成器（cyber_hideout 的 kind=flat 就回退超平坦，cyber_lab 的 kind=overworld 就回退主世界噪声）。
        if (cityBackground) {
            ChunkGenerator city = RaidCityBackground.create(registries, noVanillaMobs);
            if (city != null) {
                dimType = dimTypes.getHolderOrThrow(ResourceKey.create(
                        Registries.DIMENSION_TYPE, ResourceLocation.withDefaultNamespace("overworld")));
                generator = city;
                DungeonManager.LOGGER.info("[dungeonmanager] raid dimension {} uses CityWorld cyberpunk city background "
                        + "(settings {}, noVanillaMobs {})", key.location(),
                        "dungeonmanager:" + (noVanillaMobs ? "cyber_raid" : "cyber_raid_lively"), noVanillaMobs);
            } else {
                DungeonManager.LOGGER.warn("[dungeonmanager] city background requested for {} but unavailable, "
                        + "falling back to {} generator", key.location(), kind);
            }
        }
        if (generator == null && kind == RaidSpec.DimensionKind.AETHER) {
            RaidAetherBackground.Stem aether = RaidAetherBackground.create(registries);
            if (aether != null) {
                dimType = aether.type();
                generator = aether.generator();
                DungeonManager.LOGGER.info("[dungeonmanager] raid dimension {} uses The Aether generator + "
                        + "dimension type (floating islands, {} biomes)", key.location(),
                        generator.getBiomeSource().possibleBiomes().size());
            } else {
                DungeonManager.LOGGER.warn("[dungeonmanager] aether kind requested for {} but unavailable, "
                        + "falling back to overworld generator", key.location());
            }
        }
        if (generator == null) {
            switch (kind == null ? RaidSpec.DimensionKind.OVERWORLD : kind) {
                case NETHER -> {
                    dimType = dimTypes.getHolderOrThrow(ResourceKey.create(
                            Registries.DIMENSION_TYPE, ResourceLocation.withDefaultNamespace("the_nether")));
                    ResourceKey<MultiNoiseBiomeSourceParameterList> netherPreset = ResourceKey.create(
                            Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST,
                            ResourceLocation.withDefaultNamespace("nether"));
                    generator = new NoiseBasedChunkGenerator(
                            MultiNoiseBiomeSource.createFromPreset(presets.getHolderOrThrow(netherPreset)),
                            quiet(noiseSettings.getHolderOrThrow(NoiseGeneratorSettings.NETHER), noVanillaMobs));
                }
                case END -> {
                    dimType = dimTypes.getHolderOrThrow(ResourceKey.create(
                            Registries.DIMENSION_TYPE, ResourceLocation.withDefaultNamespace("the_end")));
                    generator = new NoiseBasedChunkGenerator(
                            TheEndBiomeSource.create(registries.registryOrThrow(Registries.BIOME).asLookup()),
                            quiet(noiseSettings.getHolderOrThrow(NoiseGeneratorSettings.END), noVanillaMobs));
                }
                case FLAT -> {
                    // D-109：超平坦村庄袭击副本。基岩+土+草、plains 群系、无草花无湖；结构只放白名单里那几个
                    // （FlatLevelSource.createState 读 structureOverrides——不走 createForNormal 的 mixin，
                    // 所以这里自己按 RaidCuration.pending() 剪一份只有目标结构的 StructureSet 塞进去）。
                    dimType = dimTypes.getHolderOrThrow(ResourceKey.create(
                            Registries.DIMENSION_TYPE, ResourceLocation.withDefaultNamespace("overworld")));
                    java.util.Set<ResourceKey<Structure>> allow = RaidCuration.pending();
                    List<Holder<StructureSet>> sets = new ArrayList<>();
                    if (allow != null && !allow.isEmpty()) {
                        for (Holder<StructureSet> h : registries.registryOrThrow(Registries.STRUCTURE_SET).holders().toList()) {
                            StructureSet set = h.value();
                            List<StructureSet.StructureSelectionEntry> kept = new ArrayList<>();
                            for (StructureSet.StructureSelectionEntry entry : set.structures()) {
                                if (entry.structure().unwrapKey().map(allow::contains).orElse(false)) {
                                    kept.add(entry);
                                }
                            }
                            if (!kept.isEmpty()) {
                                sets.add(Holder.direct(new StructureSet(kept, set.placement())));
                            }
                        }
                    }
                    DungeonManager.LOGGER.info("[dungeonmanager] flat raid curation: {} structure set(s) kept", sets.size());
                    FlatLevelGeneratorSettings fsettings = new FlatLevelGeneratorSettings(
                            Optional.of(HolderSet.direct(sets)),
                            registries.registryOrThrow(Registries.BIOME).getHolderOrThrow(
                                    noVanillaMobs ? Biomes.THE_VOID : Biomes.PLAINS),
                            List.of());
                    fsettings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.BEDROCK));
                    fsettings.getLayersInfo().add(new FlatLayerInfo(2, Blocks.DIRT));
                    fsettings.getLayersInfo().add(new FlatLayerInfo(1, Blocks.GRASS_BLOCK));
                    fsettings.updateLayers();
                    generator = new FlatLevelSource(fsettings);
                }
                default -> {
                    dimType = dimTypes.getHolderOrThrow(ResourceKey.create(
                            Registries.DIMENSION_TYPE, ResourceLocation.withDefaultNamespace("overworld")));
                    ResourceKey<MultiNoiseBiomeSourceParameterList> overworldPreset = ResourceKey.create(
                            Registries.MULTI_NOISE_BIOME_SOURCE_PARAMETER_LIST,
                            ResourceLocation.parse("minecraft:overworld"));
                    generator = new NoiseBasedChunkGenerator(
                            MultiNoiseBiomeSource.createFromPreset(presets.getHolderOrThrow(overworldPreset)),
                            quiet(noiseSettings.getHolderOrThrow(NoiseGeneratorSettings.OVERWORLD), noVanillaMobs));
                }
            }
        }
        if (dimType == null || generator == null) {
            DungeonManager.LOGGER.error("[dungeonmanager] no generator/dimension type selected for raid {}, aborting",
                    key.location());
            return null;
        }
        // D-254：泰拉瑞亚维度挂汇流群系注入（腐化 / 猩红 / 发光蘑菇 + 表面规则），主世界照旧不注入
        if (kind == RaidSpec.DimensionKind.CONFLUENCE) {
            TerrariaBiomes.install(server, generator, dimType, useSeed);
        }
        LevelStem stem = new LevelStem(dimType, generator);

        RaidSeedManager.registerSeed(key, useSeed);
        RaidSeedManager.setCurrent(key);
        RaidSeedInjector.setPendingSeed(useSeed);
        ServerLevel raid;
        long t0 = System.nanoTime();
        try {
            raid = ((IRaidServerAccessor) server).dungeonmanager$createRuntimeDimension(key, stem, useSeed);
        } finally {
            RaidSeedInjector.clearPendingSeed();
            RaidSeedManager.clearCurrent();
        }

        if (raid == null) {
            RaidSeedManager.forget(key);
            DungeonManager.LOGGER.error("[dungeonmanager] failed to create raid dimension {}", key.location());
            return null;
        }

        DungeonManager.LOGGER.info("[dungeonmanager] created raid dimension {} (seed {}) in {} ms", key.location(), useSeed,
                (System.nanoTime() - t0) / 1_000_000L);
        if (kind == RaidSpec.DimensionKind.CONFLUENCE) {
            // D-254 / D-255 自检：群系注入挂上没有、汇流的「主世界」是否已指向这一维
            DungeonManager.LOGGER.info("[dungeonmanager] terraria biomes check: {}; confluence world level -> {}",
                    TerrariaLevels.biomeSummary(raid), TerrariaLevels.confluenceWorldLevel(server));
        }
        // D-035：钟不再从建维度起跑——准备期维度里还没人，烧的是玩家的时间。
        // 改由 RaidPreparation.enter 在真正传送那一刻调 RaidClock.begin。
        return raid;
    }

    /**
     * {@code noVanillaMobs} 用：拿一份 disable_mob_generation=true 的 NoiseGeneratorSettings 副本。
     * 只影响生物群系的自然刷怪；结构 NBT 里的实体、刷怪笼、命令/代码刷的怪都不受影响。
     */
    private static Holder<NoiseGeneratorSettings> quiet(Holder<NoiseGeneratorSettings> base, boolean noVanillaMobs) {
        if (!noVanillaMobs) {
            return base;
        }
        NoiseGeneratorSettings v = base.value();
        if (v.disableMobGeneration()) {
            return base;
        }
        return Holder.direct(new NoiseGeneratorSettings(
                v.noiseSettings(), v.defaultBlock(), v.defaultFluid(), v.noiseRouter(), v.surfaceRule(),
                v.spawnTarget(), v.seaLevel(), true, v.aquifersEnabled(), v.oreVeinsEnabled(),
                v.useLegacyRandomSource()));
    }

    /** 删维度（先把玩家送回主世界再拆）。 */
    public static void remove(MinecraftServer server, ResourceKey<Level> key) {
        boolean terrariaKey = RaidDimensions.isTerrariaKey(key);
        // 实测记录：拆之前把还没收尾的这一局落盘（/dungeon leave、上限淘汰、清扫）
        RaidStats.onDimensionRemoved(key);
        if (terrariaKey) {
            // D-261：泰拉维度被拆 = 这一局作废。状态先清干净 —— 后面哪一步出了岔子，
            // 下一局也不能沿用旧种子 / 旧进度
            TerrariaRun.of(server).reset();
            TerrariaProgress.resetConfluenceProgress();
        }
        // D-058：这个维度里阵亡观战中的人先恢复成正常模式，等 removeRuntimeDimension 送回主世界
        RaidDown.forget(server, key);
        // D-160：军械商这局的库存、村庄中心强制加载的区块（趁维度还在先放开）
        RaidMerchant.forget(server, key);
        // D-162：还留在这个维度里的绑定铁傀儡送回主人身边（不送就随维度一起没了）
        com.mcpack.dungeonmanager.guardian.GuardianProtocol.evacuate(server, key);
        // 入口辅助强制的区块趁维度还在先放开
        RaidEntranceAid.release(server.getLevel(key));
        ((IRaidServerAccessor) server).dungeonmanager$removeRuntimeDimension(key);
        RaidSeedManager.forget(key);
        RaidDimensions.untrack(key);
        RaidClock.forget(key);
        RaidPod.forget(key);
        RaidEntranceAid.forget(key);
        RaidCyberDecor.forget(key);
        RaidOvergrowth.forget(key);
        RaidSpawnerFill.forget(key);
        HideoutNetrunner.forget(key);
        CityInformant.forget(key);
        CityHeat.forget(key);
        RaidBoundary.forget(key);
        RaidObjectives.forget(key);
        RaidAssault.forget(key);
        com.mcpack.dungeonmanager.ServerEvents.forgetSpawnGuard(key);
        // D-243：泰拉瑞亚维度被拆（死在维度里）→ 删它的存档目录 = 进度重置
        if (terrariaKey) {
            boolean wiped = wipeTerrariaFolder(server, 3, 250L);
            java.nio.file.Path dir = terrariaFolder(server);
            boolean folderLeft = java.nio.file.Files.exists(dir);
            if (folderLeft) {
                // 目录没删干净（D-261 实测：DH 的 DistantHorizons.sqlite* 在 Windows 上关维度后还占着句柄）
                // → 后台每秒再试；世界数据已经没了的话不影响重置，剩下的只是 LOD 缓存
                terrariaDeletePending = true;
                terrariaDeleteRetriesLeft = 60;
                if (!wiped) {
                    DungeonManager.LOGGER.warn("[dungeonmanager] terraria world data still on disk after wipe ({}) - "
                            + "will keep retrying, and the next run wipes it again before creating the dimension", dir);
                }
            }
            DungeonManager.LOGGER.info("[dungeonmanager] terraria dimension destroyed and progress reset "
                    + "(world data wiped {}, folder left {})", wiped, folderLeft);
        }
    }

    /** D-261：泰拉目录没删干净时，后台每秒再试（最多 60 次，只清残留的 DH 缓存文件，不刷日志）。 */
    private static volatile boolean terrariaDeletePending;
    private static volatile int terrariaDeleteRetriesLeft;

    public static void tickTerrariaDelete(MinecraftServer server, int now) {
        if (!terrariaDeletePending) {
            return;
        }
        // 新的一局已经建起来了（同 key 的目录要留着），放弃这次清理
        if (server.getLevel(RaidDimensions.terrariaKey()) != null) {
            terrariaDeletePending = false;
            terrariaDeleteRetriesLeft = 0;
            return;
        }
        java.nio.file.Path dir = terrariaFolder(server);
        wipeTerrariaOnce(dir);
        if (!java.nio.file.Files.exists(dir)) {
            terrariaDeletePending = false;
            terrariaDeleteRetriesLeft = 0;
            DungeonManager.LOGGER.info("[dungeonmanager] terraria folder fully deleted on retry");
            return;
        }
        if (--terrariaDeleteRetriesLeft <= 0) {
            terrariaDeletePending = false;
            DungeonManager.LOGGER.info("[dungeonmanager] residual terraria folder left to the next world load: {}", dir);
        }
    }

    /** 泰拉瑞亚维度的存档目录（dimensions/dungeonmanager/terraria）。 */
    private static java.nio.file.Path terrariaFolder(MinecraftServer server) {
        return server.getWorldPath(net.minecraft.world.level.storage.LevelResource.ROOT)
                .resolve("dimensions").resolve(DungeonManager.MODID).resolve(RaidDimensions.TERRARIA_PATH);
    }

    /**
     * 清泰拉瑞亚维度的存档目录（D-243 / D-261）。
     *
     * <p>Windows 上 Distant Horizons 的 LOD 库（{@code data/DistantHorizons.sqlite*}）在维度关掉后句柄还开着，
     * 删不动 —— 但它只是 LOD 缓存，不是世界数据：{@code region / entities / poi / data} 清掉就够重置了。
     * 所以「世界数据没了」就算成功，残留的 DH 文件丢给 {@link #tickTerrariaDelete} 慢慢清。</p>
     *
     * @return 世界数据是否已经清掉（目录没了，或只剩 DH 的 LOD 库）
     */
    private static boolean wipeTerrariaFolder(MinecraftServer server, int attempts, long sleepMs) {
        java.nio.file.Path dir = terrariaFolder(server);
        int tries = Math.max(1, attempts);
        for (int attempt = 1; attempt <= tries; attempt++) {
            wipeTerrariaOnce(dir);
            if (!java.nio.file.Files.exists(dir) || !hasTerrariaWorldData(dir)) {
                return true;
            }
            if (attempt < tries && sleepMs > 0L) {
                try {
                    Thread.sleep(sleepMs);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        }
        return !java.nio.file.Files.exists(dir) || !hasTerrariaWorldData(dir);
    }

    /** 删一遍：逐个删，被占着的跳过（不中断后面的文件）。 */
    private static void wipeTerrariaOnce(java.nio.file.Path dir) {
        if (!java.nio.file.Files.exists(dir)) {
            return;
        }
        try (java.util.stream.Stream<java.nio.file.Path> walk = java.nio.file.Files.walk(dir)) {
            for (java.nio.file.Path p : walk.sorted(java.util.Comparator.reverseOrder()).toList()) {
                try {
                    java.nio.file.Files.deleteIfExists(p);
                } catch (java.io.IOException locked) {
                    // 被别的进程占着（DH 的 sqlite），留给重试
                }
            }
        } catch (java.io.IOException e) {
            DungeonManager.LOGGER.warn("[dungeonmanager] failed to walk terraria folder {}", dir, e);
        }
    }

    /** 目录里还有没有世界数据：region / entities / poi 里还有文件，或 data 下除 DH 缓存外的文件。 */
    private static boolean hasTerrariaWorldData(java.nio.file.Path dir) {
        for (String sub : new String[] {"region", "entities", "poi"}) {
            java.nio.file.Path d = dir.resolve(sub);
            if (!java.nio.file.Files.isDirectory(d)) {
                continue;
            }
            try (java.util.stream.Stream<java.nio.file.Path> s = java.nio.file.Files.list(d)) {
                if (s.findAny().isPresent()) {
                    return true;
                }
            } catch (java.io.IOException ignored) {
                return true;
            }
        }
        java.nio.file.Path data = dir.resolve("data");
        if (java.nio.file.Files.isDirectory(data)) {
            try (java.util.stream.Stream<java.nio.file.Path> s = java.nio.file.Files.list(data)) {
                if (s.anyMatch(p -> !p.getFileName().toString().startsWith("DistantHorizons.sqlite"))) {
                    return true;
                }
            } catch (java.io.IOException ignored) {
                return true;
            }
        }
        return false;
    }

    /** 清扫所有没玩家的副本维度，返回清掉的个数。 */
    public static int cleanupEmptyRaids(MinecraftServer server) {
        java.util.List<ServerLevel> empty = new java.util.ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            // 正在准备期里的维度也算「有人要用」，别被当空维度扫掉（D-035）
            // D-243：泰拉瑞亚长线维度不扫（撤离后空着也要留着，下次进接着玩）
            if (RaidDimensions.isRaidDimension(level.dimension())
                    && !RaidDimensions.isTerrariaKey(level.dimension())
                    && level.players().isEmpty()
                    && !RaidPreparation.isPending(level.dimension())) {
                empty.add(level);
            }
        }
        for (ServerLevel level : empty) {
            remove(server, level.dimension());
            DungeonManager.LOGGER.info("[dungeonmanager] cleaned empty raid dimension {}",
                    level.dimension().location());
        }
        return empty.size();
    }
}
