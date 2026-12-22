package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidCuration;
import java.lang.reflect.Constructor;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 让「每个副本自带一套结构池」成立。
 *
 * 原版 {@code createForNormal} 会把 STRUCTURE_SET 注册表里所有结构集快照进这个 level 的
 * {@code ChunkGeneratorStructureState}；我们在这里先按注册表快照，再交给 {@link RaidCuration}
 * 剪成白名单版本，最后用私有构造器造一个新的 state。
 *
 * 私有构造器只能反射调（我们编译时面对的是原版 jar，看不到 private 成员）。
 */
@Mixin(ChunkGeneratorStructureState.class)
public abstract class MixinChunkGeneratorStructureState {

    private static Constructor<ChunkGeneratorStructureState> dungeonmanager$ctor;

    @Inject(method = "createForNormal", at = @At("HEAD"), cancellable = true)
    private static void dungeonmanager$curateStructureSets(RandomState randomState, long seed, BiomeSource biomeSource,
            HolderLookup<StructureSet> lookup, CallbackInfoReturnable<ChunkGeneratorStructureState> cir) {
        Set<ResourceKey<Structure>> allow = RaidCuration.pending();
        Set<Holder<Biome>> possibleBiomes = biomeSource.possibleBiomes();
        List<Holder<StructureSet>> snapshot = lookup.listElements()
                .filter(h -> hasBiomes(h.value(), possibleBiomes))
                .map(h -> (Holder<StructureSet>) h)
                .toList();
        List<Holder<StructureSet>> curated;
        if (allow == null) {
            // D-236：非泰拉瑞亚维度（主世界 / 下界 / 其它 mod 维度）里不许挂被隔离命名空间的结构集。
            // 之前只有副本维度走白名单（D-030），常驻维度没人挡 —— 探针实测主世界挂着 26 个汇流结构集。
            curated = snapshot.stream()
                    .filter(h -> !allStructuresBlocked(h.value()))
                    .toList();
            if (curated.size() == snapshot.size()) {
                return; // 没有要剔的，交回原版
            }
        } else {
            curated = RaidCuration.apply(snapshot, allow);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] curated structure sets for raid: keep {} of {} sets (allow {})",
                curated.size(), snapshot.size(), allow == null ? "isolation" : allow.size());
        try {
            if (dungeonmanager$ctor == null) {
                Constructor<ChunkGeneratorStructureState> c = ChunkGeneratorStructureState.class.getDeclaredConstructor(
                        RandomState.class, BiomeSource.class, long.class, long.class, List.class);
                c.setAccessible(true);
                dungeonmanager$ctor = c;
            }
            cir.setReturnValue(dungeonmanager$ctor.newInstance(randomState, biomeSource, seed, seed, curated));
        } catch (ReflectiveOperationException e) {
            DungeonManager.LOGGER.error("[dungeonmanager] failed to build curated structure state, falling back", e);
        }
    }

    /**
     * 这个结构集里的结构是否**全部**属于被隔离命名空间 —— 是就整集剔掉（只剔整集，混合的不动，避免误伤别家）。
     */
    private static boolean allStructuresBlocked(StructureSet set) {
        if (set.structures().isEmpty()) {
            return false;
        }
        for (StructureSet.StructureSelectionEntry entry : set.structures()) {
            net.minecraft.resources.ResourceLocation id = entry.structure().unwrapKey()
                    .map(k -> k.location()).orElse(null);
            if (id == null || !com.mcpack.dungeonmanager.isolation.RaidContentGuard.blocksNamespace(id.getNamespace())) {
                return false;
            }
        }
        return true;
    }

    /** 复刻原版 private static hasBiomesForStructureSet（编译期看不到它，只能自己写一遍）。 */
    private static boolean hasBiomes(StructureSet set, Set<Holder<Biome>> possibleBiomes) {
        return set.structures().stream()
                .flatMap(entry -> entry.structure().value().biomes().stream())
                .anyMatch(possibleBiomes::contains);
    }
}
