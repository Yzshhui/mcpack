package com.mcpack.dungeonmanager.dimension;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;

/**
 * 每局副本自带的结构白名单（ThreadLocal，只在建维度那一小段时间有效）。
 *
 * {@code ChunkGeneratorStructureState.createForNormal} 会读一次结构集列表并快照进该 level，
 * 所以在这里下的手只影响这一个副本维度，主世界的结构集不变。
 */
public final class RaidCuration {

    private static final ThreadLocal<Set<ResourceKey<Structure>>> PENDING = new ThreadLocal<>();

    /**
     * 结构集间距覆盖（ChunkPos 单位）：{@code [spacing, separation]}，null = 不动原 placement。
     *
     * <p>天境界（aether：青铜地牢 spacing 6 / 白银+黄金 36）的原始间距是按「一整个世界都是天境」调的，
     * 在 512 直径的一次性副本里 spacing 6 会一局刷出好几座青铜地牢、spacing 36 又可能 locate 不到。
     * 副本维度建维度那一小段时间给它一个我们自己的间距，placement 只在这个 level 的
     * {@code ChunkGeneratorStructureState} 里生效（跟白名单一样是快照）。</p>
     */
    private static final ThreadLocal<int[]> SPACING = new ThreadLocal<>();

    /** 覆盖间距时用的固定 salt（不同盐会让同一个种子长出不同布局；固定值方便复现）。 */
    private static final int SPACING_SALT = 0x51A7;

    private RaidCuration() {
    }

    public static void setSpacing(int spacing, int separation) {
        SPACING.set(new int[] {spacing, separation});
    }

    public static void clearSpacing() {
        SPACING.remove();
    }

    public static int[] spacing() {
        return SPACING.get();
    }

    public static void setPending(Collection<ResourceKey<Structure>> keys) {
        PENDING.set(keys == null ? null : new HashSet<>(keys));
    }

    public static void clearPending() {
        PENDING.remove();
    }

    /** 当前线程是否带着白名单；null = 不裁剪（保持原版行为）。 */
    public static Set<ResourceKey<Structure>> pending() {
        return PENDING.get();
    }

    /**
     * 某个命名空间下注册的所有结构（默认白名单用：副本维度只长 WDA 的结构，
     * 以后再加什么结构 mod，只要不在白名单里就进不来）。
     */
    public static Set<ResourceKey<Structure>> allFromNamespace(
            net.minecraft.core.Registry<Structure> structures, String namespace) {
        Set<ResourceKey<Structure>> keys = new HashSet<>();
        structures.holders()
                .filter(h -> h.key().location().getNamespace().equals(namespace))
                .forEach(h -> keys.add(h.key()));
        return keys;
    }

    /**
     * 只留下含白名单结构的结构集，并把每个集里的其它结构条目剪掉（placement 原样保留）。
     * 结果是「这个副本只会生成白名单里的结构」。
     */
    public static List<Holder<StructureSet>> apply(List<Holder<StructureSet>> in, Set<ResourceKey<Structure>> allow) {
        List<Holder<StructureSet>> out = new ArrayList<>();
        int[] spacing = SPACING.get();
        for (Holder<StructureSet> holder : in) {
            StructureSet set = holder.value();
            List<StructureSet.StructureSelectionEntry> kept = new ArrayList<>();
            for (StructureSet.StructureSelectionEntry entry : set.structures()) {
                boolean ok = entry.structure().unwrapKey().map(allow::contains).orElse(false);
                if (ok) {
                    kept.add(entry);
                }
            }
            if (kept.isEmpty()) {
                continue;
            }
            StructurePlacement placement = set.placement();
            if (spacing != null && placement instanceof RandomSpreadStructurePlacement rsp
                    && (rsp.spacing() != spacing[0] || rsp.separation() != spacing[1])) {
                placement = new RandomSpreadStructurePlacement(spacing[0], spacing[1], rsp.spreadType(),
                        SPACING_SALT);
            }
            if (kept.size() == set.structures().size() && placement == set.placement()) {
                out.add(holder);
            } else {
                out.add(Holder.direct(new StructureSet(kept, placement)));
            }
        }
        return out;
    }
}
