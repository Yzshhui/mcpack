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

/**
 * 每局副本自带的结构白名单（ThreadLocal，只在建维度那一小段时间有效）。
 *
 * {@code ChunkGeneratorStructureState.createForNormal} 会读一次结构集列表并快照进该 level，
 * 所以在这里下的手只影响这一个副本维度，主世界的结构集不变。
 */
public final class RaidCuration {

    private static final ThreadLocal<Set<ResourceKey<Structure>>> PENDING = new ThreadLocal<>();

    private RaidCuration() {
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
            if (kept.size() == set.structures().size()) {
                out.add(holder);
            } else {
                out.add(Holder.direct(new StructureSet(kept, set.placement())));
            }
        }
        return out;
    }
}
