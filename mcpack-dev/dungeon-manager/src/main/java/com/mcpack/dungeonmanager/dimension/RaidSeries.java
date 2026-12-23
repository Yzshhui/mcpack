package com.mcpack.dungeonmanager.dimension;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;

/**
 * 副本终端最左栏的「系列」分类（按 {@link RaidSpec} 数据推导，不写死条目名单）。
 *
 * <ul>
 *   <li>{@code worldRule = "cataclysm"} → 灾变；</li>
 *   <li>结构命名空间 {@code createcybernetics} 或 id 以 {@code cyber_} 开头 → 霓虹界；</li>
 *   <li>其余 → WDA。</li>
 * </ul>
 *
 * <p>中间列表的每个条目是 {@link Option}：WDA 系列的难度 1 档保留「按档随机」，
 * 其余副本（含难度 2–5 的 WDA 副本与袭击副本）逐个单列，直接进那一个。隐藏条目照旧不列。</p>
 *
 * <p>按钮 id 编码：选条目的按钮 id = {@code BUTTON_SELECT_BASE + 全局序号}，全局序号按
 * 枚举顺序把各系列的 {@link #options()} 首尾相接数出来（空系列占 0 项）。客户端和服务端
 * 用同一份 {@link RaidSpec#POOL} 算，天然一致；服务端不需要存系列状态。</p>
 */
public enum RaidSeries {

    WDA("gui.dungeonmanager.series.wda"),
    MVS("gui.dungeonmanager.series.mvs"),
    CATACLYSM("gui.dungeonmanager.series.cataclysm"),
    CYBER("gui.dungeonmanager.series.cyber"),
    AETHER("gui.dungeonmanager.series.aether"),
    TERRARIA("gui.dungeonmanager.series.terraria");

    private final String translationKey;

    RaidSeries(String translationKey) {
        this.translationKey = translationKey;
    }

    public String translationKey() {
        return this.translationKey;
    }

    public Component nameComponent() {
        return Component.translatable(this.translationKey);
    }

    /** 这个副本属于哪个系列（数据推导，不看 id 白名单）。 */
    public static RaidSeries of(RaidSpec spec) {
        if ("cataclysm".equals(spec.worldRule())) {
            return CATACLYSM;
        }
        ResourceLocation loc = spec.structure().location();
        if ("mvs".equals(loc.getNamespace())) {
            return MVS;
        }
        if ("aether".equals(loc.getNamespace())) {
            return AETHER;
        }
        // D-242：泰拉瑞亚长线副本（结构在 confluence 命名空间）
        if ("confluence".equals(loc.getNamespace()) || spec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
            return TERRARIA;
        }
        if ("createcybernetics".equals(loc.getNamespace()) || spec.id().startsWith("cyber_")) {
            return CYBER;
        }
        return WDA;
    }

    /** 中间列表的一项：难度档（随机）或具体副本（直接进）。 */
    public record Option(RaidTier tier, RaidSpec spec) {

        public boolean isTier() {
            return this.tier != null;
        }

        public Component nameComponent() {
            return this.tier != null
                    ? Component.translatable(this.tier.translationKey())
                    : this.spec.nameComponent();
        }

        /** 解析成这一局真正要打的副本；随机档空档返回 null。 */
        public RaidSpec resolve(RandomSource random) {
            return this.tier != null ? this.tier.pick(random) : this.spec;
        }
    }

    private static boolean hasAssault(RaidSpec spec) {
        return spec.requirements().stream()
                .anyMatch(r -> r.kind() == RaidRequirement.Kind.RAID_ENDED);
    }

    /**
     * 这个系列中间列表的条目（顺序 = 难度档在前？WDA 仅难度 1 档在前，其余按 POOL 顺序）。
     * hidden 不列；WDA 难度 1 的非袭击副本并进难度 1 档随机池，不单列。
     */
    public List<Option> options() {
        List<Option> out = new ArrayList<>();
        if (this == WDA && !RaidTier.DIFFICULTY_1.members().isEmpty()) {
            out.add(new Option(RaidTier.DIFFICULTY_1, null));
        }
        for (RaidSpec spec : RaidSpec.POOL) {
            if (spec.hidden() || of(spec) != this) {
                continue;
            }
            if (this == WDA && spec.difficulty() == 1 && !hasAssault(spec)) {
                // 难度 1 档随机池的成员，不单独成行
                continue;
            }
            out.add(new Option(null, spec));
        }
        return out;
    }

    /** 池子里现在有成员的系列（枚举顺序）。 */
    public static List<RaidSeries> active() {
        List<RaidSeries> out = new ArrayList<>();
        for (RaidSeries series : values()) {
            if (!series.options().isEmpty()) {
                out.add(series);
            }
        }
        return out;
    }

    /** 全部系列的条目总数（＝服务端选中序号的上界）。 */
    public static int totalOptions() {
        int total = 0;
        for (RaidSeries series : values()) {
            total += series.options().size();
        }
        return total;
    }

    /** （系列, 系列内序号）→ 全局序号；系列枚举不存在返回 -1。 */
    public static int globalIndex(RaidSeries series, int optionIndex) {
        int base = 0;
        for (RaidSeries s : values()) {
            if (s == series) {
                return base + optionIndex;
            }
            base += s.options().size();
        }
        return -1;
    }

    public record Resolved(RaidSeries series, int optionIndex, Option option) {
    }

    /** 全局序号 → （系列, 系列内序号, 条目）；越界返回 null。 */
    public static Resolved resolve(int globalIndex) {
        if (globalIndex < 0) {
            return null;
        }
        int idx = globalIndex;
        for (RaidSeries series : values()) {
            List<Option> opts = series.options();
            if (idx < opts.size()) {
                return new Resolved(series, idx, opts.get(idx));
            }
            idx -= opts.size();
        }
        return null;
    }
}
