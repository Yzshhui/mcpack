package com.mcpack.dungeonmanager.dimension;

import java.util.List;
import net.minecraft.util.RandomSource;

/**
 * 副本入口左栏的 WDA 选项（D-045）：按人工难度 1 / 2 / 3 / 4 分档，取代按体量分的小 / 中 / 大。
 *
 * <p>成员不手写：直接取 {@link RaidSpec#POOL} 里 difficulty 等于本档、命名空间是
 * {@code dungeons_arise} 的条目，池子里调了难度这里跟着变。开一局时在本档成员里随机抽一个，
 * 参数（限时 / 撤离条件）跟抽中的那个结构走，白名单只放这一个（D-003）。</p>
 */
public enum RaidTier {

    DIFFICULTY_1(1),
    DIFFICULTY_2(2),
    DIFFICULTY_3(3),
    DIFFICULTY_4(4),
    DIFFICULTY_5(5);

    private final int difficulty;

    RaidTier(int difficulty) {
        this.difficulty = difficulty;
    }

    public int difficulty() {
        return this.difficulty;
    }

    /** lang key：{@code gui.dungeonmanager.dungeon.difficulty_<n>}。 */
    public String translationKey() {
        return "gui.dungeonmanager.dungeon.difficulty_" + this.difficulty;
    }

    /**
     * 这一档里的副本（WDA 与下界要塞 / 堡垒遗迹都按池子里的 difficulty 入档，顺序 = POOL 顺序）。
     * 带 RAID_ENDED 条件的袭击副本（village_plains）走终端单独列表，不进难度档随机池。
     */
    public List<RaidSpec> members() {
        return RaidSpec.POOL.stream()
                .filter(spec -> !spec.hidden())
                .filter(spec -> spec.difficulty() == this.difficulty)
                .filter(spec -> RaidSeries.of(spec) == RaidSeries.WDA)
                .filter(spec -> spec.requirements().stream()
                        .noneMatch(r -> r.kind() == RaidRequirement.Kind.RAID_ENDED))
                .toList();
    }

    /**
     * 池子里现在有成员的档位（顺序 = 枚举顺序）。空档不列进终端左栏
     * ——池子是数据包（D-066），难度改完某个档可能一个副本都不剩（如难度 1 只剩 campsite 时把它升到 2）。
     */
    public static List<RaidTier> active() {
        return java.util.Arrays.stream(values())
                .filter(tier -> !tier.members().isEmpty())
                .toList();
    }

    /** 在这一档里随机抽一个副本，这一局的参数就是抽中副本自己的；空档返回 null。 */
    public RaidSpec pick(RandomSource random) {
        List<RaidSpec> members = members();
        return members.isEmpty() ? null : members.get(random.nextInt(members.size()));
    }

    /** 按钮 id → 档位；越界回绕。 */
    public static RaidTier byIndex(int index) {
        RaidTier[] all = values();
        return all[Math.floorMod(index, all.length)];
    }
}
