package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;

/**
 * D-254：泰拉瑞亚维度的汇流群系注入。
 *
 * <p>汇流平时靠 {@code ConfluenceBiomeInjector.install(server)} 给注册表里的 LEVEL_STEM（overworld / nether）
 * 挂 {@code RegionBiomeHandler}：它的 {@code MultiNoiseBiomeSourceMixin}（priority 1100，对所有
 * {@code MultiNoiseBiomeSource} 生效）在 {@code getNoiseBiome} 里先问 handler，命中了就换成本池的群系
 * （腐化 / 猩红 / 发光蘑菇），{@code BiomeSourceMixin} 再把进池群系并进 {@code possibleBiomes}。
 * 我们这条长线维度是运行时建的，不在 LEVEL_STEM 里，所以 install 的循环扫不到它；
 * 而 {@code install} 本身被 {@code MixinConfluenceBiomeInjector} 整条拦着（settle：主世界不许被注入）。</p>
 *
 * <p>所以这里自己补一遍它循环里对单条 stem 做的事，全部走反射（编译期不依赖汇流 jar，没装就跳过）：</p>
 * <ol>
 *   <li>{@code BiomeRegionType.OVERWORLD} 的 regions（腐蚀 / 猩红 / 发光蘑菇）→
 *       {@code BiomeRegionTable.build(type, seed, biomeRegistry, regions, remap)}；</li>
 *   <li>{@code remap} 照它自己的秘密种子逻辑走（{@code confluence$getBiomePair()} 给的 from→to，
 *       一个世界只留一种邪恶群系），拿不到就 identity；</li>
 *   <li>{@code new RegionBiomeHandler(table, null)}（它的 OverworldPostProcessor 是私有类，跳过：那只管
 *       「邪恶群系别贴主世界出生点」和秘密种子，泰拉维度不需要）；</li>
 *   <li>{@code IInjectBiomeSource.confluence$setHandler(handler)} 挂到这条维度的 BiomeSource 实例上
 *       （我们的 BiomeSource 是 {@code MultiNoiseBiomeSource}，运行时已被汇流的 mixin 实现该接口）；</li>
 *   <li>表面规则：{@code generator.confluence$setSurfaceRulesTransform(rules ->
 *       SurfaceRuleRegistry.compose(categoryOf(dimType), rules))}（原版 {@code NoiseBasedChunkGenerator}
 *       运行时也已被汇流 mixin 实现 {@code IInjectChunkGenerator}）。不给这个，腐化群系长出来的还是
 *       普通草/石，不是黑檀石那一套。</li>
 * </ol>
 */
public final class TerrariaBiomes {

    private static final String PKG = "org.confluence.mod.common.worldgen.biome.injector.";
    private static final String INJECTOR = PKG + "ConfluenceBiomeInjector";
    private static final String REGION_TYPE = PKG + "BiomeRegionType";
    private static final String REGION_TABLE = PKG + "BiomeRegionTable";
    private static final String REGION_HANDLER = PKG + "RegionBiomeHandler";
    private static final String HANDLER_IFACE = PKG + "BiomeSourceHandler";
    private static final String SURFACE_REGISTRY = PKG + "SurfaceRuleRegistry";
    private static final String INJECT_BIOME_SOURCE = "org.confluence.mod.mixed.IInjectBiomeSource";

    private TerrariaBiomes() {
    }

    /**
     * 给一条泰拉瑞亚维度的生成器挂上汇流群系注入。失败只打 warn，不影响维度创建。
     *
     * @param server    服务器
     * @param generator 这条维度的生成器（原版 NoiseBasedChunkGenerator）
     * @param dimType   这条维度的维度类型（overworld）
     * @param seed      这条维度的种子（群系区域分配用）
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void install(MinecraftServer server, ChunkGenerator generator, Holder<DimensionType> dimType,
            long seed) {
        try {
            Class<?> regionTypeCls = Class.forName(REGION_TYPE);
            Object overworldType = Enum.valueOf((Class<? extends Enum>) regionTypeCls, "OVERWORLD");
            Class<?> injectorCls = Class.forName(INJECTOR);
            List<?> regions = (List<?>) injectorCls.getMethod("regionsOf", regionTypeCls).invoke(null, overworldType);

            BiomeSource source = generator.getBiomeSource();
            UnaryOperator<Object> remap = evilBiomeRemap(source);
            Registry<Biome> biomeRegistry = server.registryAccess().registryOrThrow(Registries.BIOME);
            Class<?> tableCls = Class.forName(REGION_TABLE);
            Object table = tableCls.getMethod("build", regionTypeCls, long.class, Registry.class, List.class,
                    UnaryOperator.class).invoke(null, overworldType, seed, biomeRegistry, regions, remap);

            Class<?> handlerIface = Class.forName(HANDLER_IFACE);
            Class<?> handlerCls = Class.forName(REGION_HANDLER);
            Class<?> postCls = Class.forName(REGION_HANDLER + "$PostProcessor");
            Constructor<?> ctor = handlerCls.getConstructor(tableCls, postCls);
            Object handler = ctor.newInstance(table, null);

            Method setHandler = source.getClass().getMethod("confluence$setHandler", handlerIface);
            setHandler.invoke(source, handler);
            int extras = ((List<?>) handlerIface.getMethod("extraBiomes").invoke(handler)).size();
            DungeonManager.LOGGER.info("[dungeonmanager] terraria biome injection installed: {} regions, {} confluence biomes, "
                    + "possibleBiomes now {}", regions.size(), extras, safeBiomeCount(source));

            installSurfaceRules(generator, dimType);
        } catch (ClassNotFoundException e) {
            // 没装汇流（或它改了类名）→ 不注入，泰拉维度只有原版群系，照旧能玩
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] terraria biome injection failed", t);
        }
    }

    /** 照汇流自己的秘密种子口径：一个世界只留一种邪恶群系（腐化 or 猩红）；拿不到就 identity。 */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static UnaryOperator<Object> evilBiomeRemap(BiomeSource source) {
        try {
            Class<?> iface = Class.forName(INJECT_BIOME_SOURCE);
            Object pair = iface.getMethod("confluence$getBiomePair").invoke(source);
            if (pair == null) {
                return UnaryOperator.identity();
            }
            Object from = pair.getClass().getMethod("getFirst").invoke(pair);
            Object to = pair.getClass().getMethod("getSecond").invoke(pair);
            if (from == null || to == null) {
                return UnaryOperator.identity();
            }
            // 这里给的是 ResourceKey<Biome>（BiomeRegionTable.build 的 remap 签名），
            // 而 confluence$getBiomePair() 给的是 Holder<Biome> → 两头都先抽出 ResourceKey
            Object fromKey = ((Holder<?>) from).unwrapKey().orElse(null);
            Object toKey = ((Holder<?>) to).unwrapKey().orElse(null);
            if (fromKey == null || toKey == null) {
                return UnaryOperator.identity();
            }
            return key -> fromKey.equals(key) ? toKey : key;
        } catch (Throwable t) {
            return UnaryOperator.identity();
        }
    }

    private static void installSurfaceRules(ChunkGenerator generator, Holder<DimensionType> dimType) throws Exception {
        Class<?> surfaceCls = Class.forName(SURFACE_REGISTRY);
        Object category = surfaceCls.getMethod("categoryOf", Holder.class).invoke(null, dimType);
        if (category == null) {
            return;
        }
        Method compose = surfaceCls.getMethod("compose",
                Class.forName(SURFACE_REGISTRY + "$Category"),
                Class.forName("net.minecraft.world.level.levelgen.SurfaceRules$RuleSource"));
        InvocationHandler h = (proxy, method, args) -> {
            if (args != null && args.length == 1) {
                return compose.invoke(null, category, args[0]);
            }
            return null;
        };
        UnaryOperator<Object> op = (UnaryOperator<Object>) Proxy.newProxyInstance(
                TerrariaBiomes.class.getClassLoader(), new Class<?>[] {UnaryOperator.class}, h);
        generator.getClass().getMethod("confluence$setSurfaceRulesTransform", UnaryOperator.class)
                .invoke(generator, op);
        DungeonManager.LOGGER.info("[dungeonmanager] terraria surface rules transform attached ({})", category);
    }

    private static int safeBiomeCount(BiomeSource source) {
        try {
            return source.possibleBiomes().size();
        } catch (Throwable t) {
            return -1;
        }
    }
}
