package com.mcpack.dungeonmanager.dimension;

import com.google.gson.JsonObject;
import com.mcpack.dungeonmanager.DungeonManager;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;
import java.util.Optional;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.chunk.ChunkGenerator;

/**
 * 霓虹界副本的 CityWorld 赛博城市地形背景。
 *
 * <p>不编译期依赖 CityWorld 的类：直接把 {@code cityworld_cyberpunk} 世界预设里主世界 generator 的
 * JSON 形状（{@code type: cityworld:city} / {@code made_with: 75} / {@code style: modern} /
 * {@code biome_source: cityworld:climate}）交给 {@link ChunkGenerator#CODEC} 在运行时解析。</p>
 *
 * <p>用的是我们自己数据包里的 world_settings 副本（{@code dungeonmanager:cyber_raid} /
 * {@code dungeonmanager:cyber_raid_lively}），不是 {@code cityworld_cyberpunk:cyberpunk} 原件——副本里：</p>
 * <ul>
 *   <li>{@code structures.wildernessOnly=false}：CityWorld 的 modern 风格默认把所有结构集当「只长在野地」，
 *       会在城市区块里把结构 start 剪掉（{@code createStructures} 里的 wildernessOnlyStructures 过滤）。
 *       我们自己的结构要留在城里，所以这份副本显式关掉该过滤（placesAll 缺省 = wide = true，不影响其它集，
 *       我们自己的结构白名单仍由 {@link RaidCuration}/Mixin 裁剪）。</li>
 *   <li>quiet 版把 {@code spawns} 全清 0（CityWorld 自己的居民/坏蛋/动物生成不走原版 disable_mob_generation），
 *       并关掉地下水道战利品箱 / 水道刷怪笼（{@code treasures}）。</li>
 * </ul>
 *
 * <p>任何一步失败（CityWorld 没装、world_settings 没加载、codec 解析报错）都返回 null，调用方回退现行生成器。</p>
 */
public final class RaidCityBackground {

    /** CityWorld 的 world_settings datapack 注册表键（cityworld:world_settings）。 */
    private static final ResourceKey<Registry<Object>> WORLD_SETTINGS =
            ResourceKey.createRegistryKey(ResourceLocation.parse("cityworld:world_settings"));

    private static final String QUIET_SETTINGS = "cyber_raid";
    private static final String LIVELY_SETTINGS = "cyber_raid_lively";
    private static final String GENERATOR_TYPE = "cityworld:city";

    private RaidCityBackground() {
    }

    /**
     * 造一个 CityWorld 城市生成器（biome_source = cityworld:climate，settings = 我们的世界参数副本）。
     *
     * @param noVanillaMobs true = 用 spawns 全 0 的 quiet 参数副本，false = 用只关 wildernessOnly 过滤的活版副本
     * @return 生成器；CityWorld 不可用或解析失败返回 null（调用方回退现行生成器）
     */
    public static ChunkGenerator create(RegistryAccess registries, boolean noVanillaMobs) {
        try {
            String settingsPath = noVanillaMobs ? QUIET_SETTINGS : LIVELY_SETTINGS;
            ResourceLocation settingsId = ResourceLocation.fromNamespaceAndPath("dungeonmanager", settingsPath);
            ResourceKey<Object> settingsKey = ResourceKey.create(WORLD_SETTINGS, settingsId);

            // 先确认 cityworld:world_settings 注册表在、我们那份参数也在；不在就别解析生成器（省得打一堆错）
            Registry<Object> settingsRegistry = registries.registry(WORLD_SETTINGS).orElse(null);
            if (settingsRegistry == null || !settingsRegistry.containsKey(settingsKey)) {
                DungeonManager.LOGGER.warn(
                        "[dungeonmanager] city background unavailable: cityworld:world_settings / {} not loaded "
                                + "(CityWorld mod missing or datapack resource missing), falling back",
                        settingsId);
                return null;
            }

            // 与 cityworld_cyberpunk 的 world_preset/cyberpunk.json 里 minecraft:overworld 的 generator 同形
            JsonObject json = new JsonObject();
            json.addProperty("type", GENERATOR_TYPE);
            json.addProperty("made_with", 75);
            json.addProperty("settings", settingsId.toString());
            json.addProperty("style", "modern");
            JsonObject biomeSource = new JsonObject();
            biomeSource.addProperty("type", "cityworld:climate");
            json.add("biome_source", biomeSource);

            DataResult<ChunkGenerator> result = ChunkGenerator.CODEC.parse(
                    RegistryOps.create(JsonOps.INSTANCE, registries), json);
            Optional<ChunkGenerator> parsed = result.resultOrPartial(
                    error -> DungeonManager.LOGGER.warn("[dungeonmanager] city background generator codec error: {}",
                            error));
            if (parsed.isEmpty()) {
                DungeonManager.LOGGER.warn("[dungeonmanager] city background generator parse returned nothing, "
                        + "falling back");
                return null;
            }
            ChunkGenerator generator = parsed.get();
            String className = generator.getClass().getName();
            if (!className.endsWith(".CityWorldChunkGenerator")) {
                DungeonManager.LOGGER.warn("[dungeonmanager] city background parsed to unexpected generator {} "
                        + "(expected CityWorldChunkGenerator), falling back", className);
                return null;
            }
            DungeonManager.LOGGER.info("[dungeonmanager] city background ready: {} (settings {}, biome source {}, "
                    + "biomes {})", className, settingsId, generator.getBiomeSource().getClass().getSimpleName(),
                    generator.getBiomeSource().possibleBiomes().size());
            return generator;
        } catch (Throwable t) {
            // 任何解析 / 类缺失 / 注册表问题都走这里：回退现行生成器，不让它把副本开不出来
            DungeonManager.LOGGER.warn("[dungeonmanager] city background setup failed, falling back to the "
                    + "current generator", t);
            return null;
        }
    }
}
