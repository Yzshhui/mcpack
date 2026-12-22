package com.mcpack.dungeonmanager.isolation;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidDimensions;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 副本内容隔离（2026-12-21，D-226）。
 *
 * <p>汇流来世（{@code confluence}）的 23 个 {@code neoforge:add_spawns} 和 24 个 {@code add_features}、
 * 3 个 {@code add_carvers} 是挂在**原版群系 tag**（{@code #c:is_overworld} / {@code #c:is_forest} /
 * {@code #c:is_desert} …）上的，而副本维度用的就是原版群系 → 它的怪、矿、植物、洞穴会直接漏进副本。
 * 它的群系注入（{@code ConfluenceBiomeInjector}）是按 {@code BiomeSource} 实例挂 handler 的、
 * 只服务注册表里的 LEVEL_STEM（overworld / nether / end），副本维度本来就是原版群系、不受它影响；
 * 它的结构走结构集白名单（{@link com.mcpack.dungeonmanager.dimension.RaidCuration}）进不来。
 * 所以这里只补三块：生物、地物、洞穴雕刻。</p>
 *
 * <p>判定一律「命名空间 + 当前维度是不是副本维度」：</p>
 * <ul>
 *   <li>生物：{@code FinalizeSpawnEvent} / {@code EntityJoinLevelEvent} 里拦（ServerEvents 调）；</li>
 *   <li>地物：{@link #blockFeature}（{@code PlacedFeature#placeWithBiomeCheck} 的 mixin 调）；</li>
 *   <li>洞穴：{@link #enterCarving} / {@link #blockCarver}（{@code NoiseBasedChunkGenerator#applyCarvers}
 *       与 {@code ConfiguredWorldCarver#carve} 的 mixin 调）——雕刻线程里拿不到维度，用 ThreadLocal 传。</li>
 * </ul>
 *
 * <p>缓存按注册表对象身份（{@link WeakHashMap}）存「这个对象是不是被隔离的命名空间」，稳态下每次判定
 * 只做一次 map 命中。</p>
 */
public final class RaidContentGuard {

    /** 副本维度里一律不许出现的命名空间。 */
    private static final Set<String> BLOCKED_NAMESPACES = Set.of("confluence");

    private static final Map<PlacedFeature, Boolean> FEATURE_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<ConfiguredWorldCarver<?>, Boolean> CARVER_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());
    /** 当前线程正在雕哪一维（维度 + 注册表访问），{@code applyCarvers} 进/出时写读。 */
    private record CarvingScope(ResourceKey<Level> dimension, RegistryAccess registries) {
    }

    private static final ThreadLocal<CarvingScope> CARVING = new ThreadLocal<>();
    private static final AtomicInteger FEATURE_HITS = new AtomicInteger();
    private static final AtomicInteger CARVER_HITS = new AtomicInteger();
    private static final Set<String> LOGGED = ConcurrentHashMap.newKeySet();

    private RaidContentGuard() {
    }

    public static boolean blocksNamespace(String namespace) {
        return namespace != null && BLOCKED_NAMESPACES.contains(namespace);
    }

    /** 这个实体类型在这个维度里是不是要被拦下来（生物自然刷 / 结构刷 / 指令刷都走这里判）。 */
    public static boolean blocksEntity(ResourceLocation entityId, ResourceKey<Level> dimension) {
        return entityId != null && dimension != null
                && RaidDimensions.isRaidDimension(dimension)
                && blocksNamespace(entityId.getNamespace());
    }

    /** 地物：副本维度里跳过被隔离命名空间的 PlacedFeature。返回 true = 已拦下。 */
    public static boolean blockFeature(WorldGenLevel level, PlacedFeature feature) {
        ResourceKey<Level> dimension = dimensionOf(level);
        if (dimension == null || !RaidDimensions.isRaidDimension(dimension) || feature == null) {
            return false;
        }
        Boolean blocked = FEATURE_CACHE.get(feature);
        if (blocked == null) {
            blocked = isBlocked(level.registryAccess().registryOrThrow(Registries.PLACED_FEATURE), feature);
            FEATURE_CACHE.put(feature, blocked);
        }
        if (blocked) {
            FEATURE_HITS.incrementAndGet();
            logOnce(dimension, "feature");
        }
        return blocked;
    }

    /** 进入 {@code applyCarvers} 时记下当前维度与注册表（雕刻线程里拿不到 level）。 */
    public static void enterCarving(ServerLevel level) {
        CARVING.set(level == null ? null : new CarvingScope(level.dimension(), level.registryAccess()));
    }

    public static void exitCarving() {
        CARVING.remove();
    }

    /** 洞穴：副本维度里跳过被隔离命名空间的 ConfiguredWorldCarver。返回 true = 已拦下。 */
    public static boolean blockCarver(ConfiguredWorldCarver<?> carver) {
        CarvingScope scope = CARVING.get();
        if (scope == null || !RaidDimensions.isRaidDimension(scope.dimension()) || carver == null) {
            return false;
        }
        Boolean blocked = CARVER_CACHE.get(carver);
        if (blocked == null) {
            blocked = isBlocked(scope.registries().registryOrThrow(Registries.CONFIGURED_CARVER), carver);
            CARVER_CACHE.put(carver, blocked);
        }
        if (blocked) {
            CARVER_HITS.incrementAndGet();
            logOnce(scope.dimension(), "carver");
        }
        return blocked;
    }

    public static int featureHits() {
        return FEATURE_HITS.get();
    }

    public static int carverHits() {
        return CARVER_HITS.get();
    }

    private static <T> boolean isBlocked(Registry<T> registry, T value) {
        ResourceLocation id = registry.getKey(value);
        return id != null && blocksNamespace(id.getNamespace());
    }

    private static ResourceKey<Level> dimensionOf(WorldGenLevel level) {
        Level plain = level.getLevel();
        return plain == null ? null : plain.dimension();
    }

    private static void logOnce(ResourceKey<Level> dimension, String kind) {
        if (LOGGED.add(dimension.location() + "|" + kind)) {
            DungeonManager.LOGGER.info("[dungeonmanager] isolated {} content blocked in raid {} ({})",
                    kind, dimension.location(), BLOCKED_NAMESPACES);
        }
    }
}
