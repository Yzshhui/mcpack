package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;

/**
 * 天境界（The Aether）副本的地形 / 维度类型来源。
 *
 * <p>天境的维度不是自定义生成器：{@code data/aether/dimension/the_aether.json} 就是一份普通的
 * {@code minecraft:noise} + {@code multi_noise}（内联 4 个天境群系）+ 自己的噪声设置
 * {@code aether:skylands}。它会被数据包加载进 {@code LEVEL_STEM} 注册表，所以我们直接把这个
 * {@link LevelStem} 取出来当副本维度的 stem —— 生成器、群系源、维度类型（{@code aether:the_aether}，
 * 客户端天空效果也是天境自己的）全都是原汁原味的，不用自己拼 noise router，也不编译期依赖天境类。</p>
 *
 * <p>天境没装 / LEVEL_STEM 里没有这条 → 返回 null，调用方回退现行生成器（主世界噪声）。</p>
 */
public final class RaidAetherBackground {

    private static final ResourceKey<LevelStem> AETHER_STEM = ResourceKey.create(Registries.LEVEL_STEM,
            ResourceLocation.fromNamespaceAndPath("aether", "the_aether"));

    /** 取出来的 stem：维度类型 + 生成器（副本维度只换 key，其它照用）。 */
    public record Stem(Holder<DimensionType> type, ChunkGenerator generator) {
    }

    private RaidAetherBackground() {
    }

    public static Stem create(RegistryAccess registries) {
        try {
            Registry<LevelStem> stems = registries.registry(Registries.LEVEL_STEM).orElse(null);
            if (stems == null) {
                DungeonManager.LOGGER.warn("[dungeonmanager] aether background unavailable: LEVEL_STEM registry "
                        + "missing, falling back");
                return null;
            }
            LevelStem stem = stems.get(AETHER_STEM);
            if (stem == null) {
                DungeonManager.LOGGER.warn("[dungeonmanager] aether background unavailable: {} not in LEVEL_STEM "
                        + "(The Aether mod missing?), falling back", AETHER_STEM.location());
                return null;
            }
            if (stem.generator() == null || stem.type() == null) {
                DungeonManager.LOGGER.warn("[dungeonmanager] aether stem {} has no generator/type, falling back",
                        AETHER_STEM.location());
                return null;
            }
            DungeonManager.LOGGER.info("[dungeonmanager] aether background ready: generator {}, biome source {}, "
                            + "biomes {}", stem.generator().getClass().getName(),
                    stem.generator().getBiomeSource().getClass().getSimpleName(),
                    stem.generator().getBiomeSource().possibleBiomes().size());
            return new Stem(stem.type(), stem.generator());
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] aether background setup failed, falling back to the "
                    + "current generator", t);
            return null;
        }
    }
}
