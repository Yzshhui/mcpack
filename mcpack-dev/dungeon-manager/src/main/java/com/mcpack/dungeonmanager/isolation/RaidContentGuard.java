package com.mcpack.dungeonmanager.isolation;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidDimensions;
import com.mcpack.dungeonmanager.dimension.RaidObjectives;
import com.mcpack.dungeonmanager.dimension.RaidSpec;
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

    /**
     * 被隔离的命名空间：这些命名空间的**世界层注入**（生物生成、地物、洞穴雕刻、成就、全局战利品修饰符）
     * 只许出现在泰拉瑞亚维度里，别家维度一律不生效。
     *
     * <p>**物品不受这条限制**：它的物品/饰品/装备可以带出副本，在哪儿用都正常生效（用户口径：
     * 道具物品自带效果跟物品走，只有「世界规则」才按维度闸）。</p>
     */
    private static final Set<String> BLOCKED_NAMESPACES = Set.of("confluence", "terra_curio");

    /**
     * 「泰拉瑞亚维度」白名单（D-230）。现在还没有这样的维度，所以集合为空 —— 意味着被隔离命名空间的
     * 战利品修饰符与成就哪儿都不生效。等泰拉瑞亚副本维度建出来，把它的 {@code ResourceLocation} 加进来即可。
     */
    private static final Set<ResourceLocation> TERRARIA_DIMENSIONS = Set.of(
            ResourceLocation.fromNamespaceAndPath("dungeonmanager", "terraria"));

    /**
     * 调试用钩子：{@code -Ddungeonmanager.terrariaDimension=minecraft:overworld} 把某一维当成泰拉瑞亚维度，
     * 用来验证闸门的「放行」那一半（正式玩法里泰拉瑞亚维度靠 {@link #TERRARIA_DIMENSIONS} 或结构命名空间认，
     * 不设这个系统属性就等于没有影响）。
     */
    private static final String DEBUG_TERRARIA_DIMENSION =
            System.getProperty("dungeonmanager.terrariaDimension", "").trim();

    /**
     * 全局战利品修饰符（{@code global_loot_modifiers.json} 里那条）要不要剔掉。
     *
     * <p>它在数据包加载时决定、拿不到维度的上下文，所以只能整条按命名空间剔；
     * 汇流 44 条 {@code neoforge:add_table} 挂的全是原版表（原版怪 / 原版方块 / 原版结构箱子），
     * 不剔就等于往每个副本箱子里塞它的东西。</p>
     */
    public static boolean blocksLootModifier(ResourceLocation id) {
        // 数据包加载期没有维度上下文，只能按命名空间整条剔（见类注释）。等以后需要在泰拉瑞亚维度恢复，
        // 得改成在战利品结算时按 LootContext 的维度判，那是另一个挂点。
        return id != null && blocksNamespace(id.getNamespace());
    }

    /** 成就要不要在这一维里禁止授予（D-230/D-231）。 */
    public static boolean blocksAdvancement(ResourceLocation id, ResourceKey<Level> dimension) {
        return id != null && blocksNamespace(id.getNamespace()) && !isTerrariaDimension(dimension);
    }

    private static final Map<PlacedFeature, Boolean> FEATURE_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<ConfiguredWorldCarver<?>, Boolean> CARVER_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());
    /** D-247：泰拉瑞亚维度里「别家 mod 地物 / 洞穴」判定用的缓存（与外面的方向相反）。 */
    private static final Map<PlacedFeature, Boolean> TERRARIA_FEATURE_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());
    private static final Map<ConfiguredWorldCarver<?>, Boolean> TERRARIA_CARVER_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * D-247：泰拉瑞亚维度里只许原版、confluence 和我们自己的命名空间；别家 mod 的地物、洞穴、实体一律不进
     * （用户：泰拉瑞亚维度禁用其他 mod 的结构生成和地形方块之类的侵入）。
     */
    private static final Set<String> TERRARIA_ALLOWED_NAMESPACES = Set.of("minecraft", "confluence", "dungeonmanager");

    private static boolean isForeignInTerraria(ResourceLocation id) {
        return id != null && !TERRARIA_ALLOWED_NAMESPACES.contains(id.getNamespace());
    }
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

    /**
     * 是不是「泰拉瑞亚维度」——被隔离内容的唯一合法去处（D-231：除非在这一维，否则不许出场）。
     *
     * <p>两种认法：① 显式白名单 {@link #TERRARIA_DIMENSIONS}；② 这个副本维度的结构属于被隔离命名空间
     * （泰拉瑞亚章节的 spec 用 {@code confluence:} 的结构，等于「这一维就是泰拉瑞亚」）。
     * 现在两条都不成立，所以这些内容哪儿都不出场。</p>
     */
    public static boolean isTerrariaDimension(ResourceKey<Level> dimension) {
        if (dimension == null) {
            return false;
        }
        if (!DEBUG_TERRARIA_DIMENSION.isEmpty()
                && DEBUG_TERRARIA_DIMENSION.equals(dimension.location().toString())) {
            return true;
        }
        if (TERRARIA_DIMENSIONS.contains(dimension.location())) {
            return true;
        }
        if (!RaidDimensions.isRaidDimension(dimension)) {
            return false;
        }
        RaidSpec spec = RaidObjectives.specOf(dimension);
        return spec != null && spec.structure() != null && spec.structure().location() != null
                && blocksNamespace(spec.structure().location().getNamespace());
    }

    /** 群系注入要不要拦（D-235：整条不装，避免主世界被注入 10 个汇流群系；D-250 清单：运行时维度拿不到它的 handler，暂不放行）。 */
    public static boolean blocksBiomeInjection() {
        return true;
    }

    /**
     * D-249：汇流的困难模式世界转换（{@code ModUtils.prepareHardmode()} → {@code HardmodeConvertor}）改的是主世界
     * 出生点附近方块（约 90 秒），长线副本里不该打到主世界 → 一律不跑。
     *
     * <p>D-255 改口径：泰拉瑞亚长线维度存在时放行 —— 转换的维度被
     * {@code MixinConfluenceOverworldLevel} 换到泰拉瑞亚那一维、圆心被 {@code MixinConfluenceHardmodeOrigin}
     * 换成这一局的落点；没有泰拉瑞亚维度（或它还活着但没有落点）照旧拦掉。</p>
     */
    public static boolean blocksHardmodeConversion() {
        return com.mcpack.dungeonmanager.dimension.TerrariaLevels.active(
                net.neoforged.neoforge.server.ServerLifecycleHooks.getCurrentServer()) == null;
    }

    /** 这个实体类型在这个维度里是不是要被拦下来（D-231 白名单式；D-247 泰拉瑞亚维度里只放原版+confluence）。 */
    public static boolean blocksEntity(ResourceLocation entityId, ResourceKey<Level> dimension) {
        if (entityId == null) {
            return false;
        }
        if (isTerrariaDimension(dimension)) {
            return isForeignInTerraria(entityId);
        }
        return blocksNamespace(entityId.getNamespace());
    }

    /** 地物：外部维度拦被隔离命名空间、泰拉瑞亚维度拦别家 mod 命名空间。返回 true = 已拦下。 */
    public static boolean blockFeature(WorldGenLevel level, PlacedFeature feature) {
        ResourceKey<Level> dimension = dimensionOf(level);
        if (dimension == null || feature == null) {
            return false;
        }
        boolean terraria = isTerrariaDimension(dimension);
        Map<PlacedFeature, Boolean> cache = terraria ? TERRARIA_FEATURE_CACHE : FEATURE_CACHE;
        Boolean blocked = cache.get(feature);
        if (blocked == null) {
            ResourceLocation id = level.registryAccess().registryOrThrow(Registries.PLACED_FEATURE).getKey(feature);
            blocked = id != null && (terraria ? isForeignInTerraria(id) : blocksNamespace(id.getNamespace()));
            cache.put(feature, blocked);
        }
        if (blocked) {
            FEATURE_HITS.incrementAndGet();
            logOnce(dimension, terraria ? "foreign-feature" : "feature");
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

    /** 洞穴：外部维度拦被隔离命名空间、泰拉瑞亚维度拦别家 mod 命名空间。返回 true = 已拦下。 */
    public static boolean blockCarver(ConfiguredWorldCarver<?> carver) {
        CarvingScope scope = CARVING.get();
        if (scope == null || carver == null) {
            return false;
        }
        boolean terraria = isTerrariaDimension(scope.dimension());
        Map<ConfiguredWorldCarver<?>, Boolean> cache = terraria ? TERRARIA_CARVER_CACHE : CARVER_CACHE;
        Boolean blocked = cache.get(carver);
        if (blocked == null) {
            ResourceLocation id = scope.registries().registryOrThrow(Registries.CONFIGURED_CARVER).getKey(carver);
            blocked = id != null && (terraria ? isForeignInTerraria(id) : blocksNamespace(id.getNamespace()));
            cache.put(carver, blocked);
        }
        if (blocked) {
            CARVER_HITS.incrementAndGet();
            logOnce(scope.dimension(), terraria ? "foreign-carver" : "carver");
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
            DungeonManager.LOGGER.info("[dungeonmanager] isolated {} content blocked outside Terraria dimension {} ({})",
                    kind, dimension.location(), BLOCKED_NAMESPACES);
        }
    }
}
