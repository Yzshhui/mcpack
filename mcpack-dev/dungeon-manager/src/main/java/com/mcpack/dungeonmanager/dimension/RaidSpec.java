package com.mcpack.dungeonmanager.dimension;

import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * 单副本参数表（D-036：副本要逐个精调，不再是「三档随机挑一个」）。
 *
 * <p>一个 {@code RaidSpec} = 这一局要打的**那一个**结构 + 这一局自己的限时和边界余量。
 * 参数全部可以先给默认值，再逐副本调；调完的值写进 {@link #POOL}。</p>
 *
 * <p>现在只放了三个能立刻生效的参数（限时 / 边界余量 / 结构），撤离条件那套（提交 / 携带 /
 * 击杀，见 knowledge/raid-pool-tuning.md）等参数定完再往这里加字段。</p>
 */
public record RaidSpec(
        /** 结构 id，形如 {@code undead_pirate_ship}（不带命名空间）。 */
        String id,
        ResourceKey<Structure> structure,
        /** 限时，tick。30 分钟 = 36000。 */
        int durationTicks,
        /** 边界 = 结构外接盒最大边 + 这个值（每侧各一半）。 */
        int borderMargin,
        /** 人工难度分，1–10（2026-12-14 用户定刻度）；0 = 还没评。 */
        int difficulty,
        /** 进副本时设定的世界时间（tick，0–23999）；负数 = 不锁时间。黄昏 13000。 */
        int entryTime,
        /** 时间自然涨到这个点就往回拉（tick）；负数 = 不锁。午夜 18000。 */
        int holdTime,
        /** 撤离条件（D-036）。空表 = 不检查，活着上船就走。 */
        List<RaidRequirement> requirements,
        /** 维度地形族（D-045）：灾变有下界/末地群系要求的建筑，要换对应维度类型才生成得出来。 */
        DimensionKind kind,
        /** 进本时在撤离舱周围补刷的敌对铁傀儡数量（D-087；0 = 不刷）。 */
        int extraGolems,
        /** 副本维度里的铁傀儡是否默认敌对玩家（D-128：只有修道院 / 旅商营地两个副本开）。 */
        boolean hostileGolems,
        /** 终端右侧详情页里的副本故事（D-096）；空串 = 不显示。 */
        String story,
        /** 这一局要不要给怪穿 Epic Knights 的中世纪装备（D-108 白名单开关）。 */
        boolean epicGear,
        /**
         * 这一局属于哪个「界」的能力 id（{@code worldRule}，对应 {@code world_rule_keys.json} 的 key）；
         * 空串 = 不属于任何界。能力核心槽空着时按它兜底解锁（D-135）。
         */
        String worldRule,
        /**
         * 不在终端左栏出现（D-161）：给「临时接入、还没做完」的副本用，只能 /dungeon test 进。
         * 池子里留着条目，参数（地形族 / 限时）照常生效。
         */
        boolean hidden,
        /**
         * 副本维度里关掉所有自动生成的生物（生物群系刷怪 + 刷怪笼，任何命名空间，含其它 mod 与 CityWorld
         * 自己的生成），只保留结构 NBT 里的怪和 RaidSupplement 补刷的怪（以及刷怪蛋 / 命令 / 桶等手动生成）。
         * 霓虹界这类自研副本靠结构 NBT / 补刷出怪，不想看见野外 / 地铁 / 黑暗处乱刷的生物；
         * WDA 那种靠自然刷怪填房间的副本必须留 false。
         */
        boolean noVanillaMobs,
        /**
         * 副本维度要不要用 CityWorld 赛博城市生成器当背景地形（霓虹界副本，D-旧版之后新加）。
         * 打开时优先用 CityWorld 的 cityworld:city 生成器（楼群/街道/霓虹），我们的结构仍走原版
         * structure set + 白名单；CityWorld 不在 / 解析失败 / 资源缺失 → 日志 warn 并回退现行生成器。
         * 数据包 pool.json 的 {@code cityBackground} 字段可显式开关；缺省按 id 前缀 {@code cyber_} 判定。
         */
        boolean cityBackground,
        /**
         * 结构里空刷怪笼（{@code SpawnData} 没有实体的那种）要填的怪 id（D-222）；空串 = 不填。
         * MVS 那类结构把笼子位置摆好了却没填怪，进本时按副本主题补上，位置仍是作者设计的。
         */
        String spawnerMob,
        /**
         * 这一局希望有多少个刷怪笼在工作（D-222）。空笼够就随机挑这么多个填，不够就在结构内部补放补齐；
         * 0 = 一个都不填（结构作者自己填好的笼保持原样）。
         * 补放的格子只选「脚下实心 + 上方两格空气 + 不在撤离舱保护区」，优先看不到天空的室内。
         */
        int spawnerCount,
        /**
         * 无结构副本（D-241 天境采集）：不 locate 结构、不生成结构、在原点附近找岛面摆舱。
         * 撤离舱控制台失效（右键无反应），撤离方式是**跳下空岛**——落到维度底部以下即算撤离成功回基地。
         */
        boolean wild) {

    /** 副本维度用哪套维度类型 + 噪声设置 + 生物群系源。 */
    public enum DimensionKind {
        /** 主世界：overworld 维度类型 + multi-noise overworld 预设。 */
        OVERWORLD,
        /** 下界：the_nether + multi-noise nether 预设。 */
        NETHER,
        /** 末地：the_end + TheEndBiomeSource。 */
        END,
        /** 超平坦：基岩+土+草、plains 群系、无草花无湖（D-109 村庄袭击副本用，视野开阔不掉坑）。 */
        FLAT,
        /**
         * 天境（The Aether）：直接拿 {@code aether:the_aether} 的 LevelStem 当生成器 + 维度类型
         * （浮空岛地形 + 20 个天境群系）。天境没装 / 取不到 stem → 回退主世界噪声（见 RaidAetherBackground）。
         */
        AETHER,
        /**
         * 泰拉瑞亚长线副本（D-242 / D-243）：汇流来世的整套世界当一张图，维度走固定 key
         * {@code dungeonmanager:terraria}、正常落盘；撤离不删、下一个进接着玩，死在维度里才销毁重置。
         * 地形走主世界噪声生成器 + 汇流的结构（结构白名单 = confluence 命名空间）。
         */
        CONFLUENCE
    }

    public static final int DEFAULT_DURATION_TICKS = 30 * 60 * 20;
    /** 不限时（D-051）：durationTicks <= 0 都算，到点不再处死，靠撤离条件放行。 */
    public static final int NO_TIME_LIMIT = -1;
    public static final int DEFAULT_BORDER_MARGIN = 40;
    /** 不设边界（D-237）：borderMargin < 0 的副本不记 RaidBoundary —— 没有出界扣血、没有淡墙。 */
    public static final int NO_BORDER = -1;
    /** 不锁世界时间（照常走日夜循环）。 */
    public static final int NO_LOCK_TIME = -1;
    /** 黄昏入夜（tick）：12000 日落开始、13000 天黑能刷怪、14000 最暗。 */
    public static final int TIME_DUSK = 13000;
    /** 午夜（tick）：18000。 */
    public static final int TIME_MIDNIGHT = 18000;

    public static final String NAMESPACE = "dungeons_arise";

    /**
     * 调试通道指向的副本（D-036）。终端 UI 上单独一行，点了直接进这一个，
     * 不随机、不走三档——逐个调副本的时候不用改代码、也不用每次敲命令。
     * 用 {@code /dungeon target <结构>} 改。
     */
    private static volatile String DEBUG_TARGET = "cursed_pyramid";

    public static String debugTarget() {
        return DEBUG_TARGET;
    }

    public static void setDebugTarget(String id) {
        DEBUG_TARGET = id;
    }

    /** 没有撤离条件、不评难度、不锁时间的副本用这个（主世界地形）。 */
    public RaidSpec(String id, ResourceKey<Structure> structure, int durationTicks, int borderMargin) {
        this(id, structure, durationTicks, borderMargin, 0, NO_LOCK_TIME, NO_LOCK_TIME, List.of(),
                DimensionKind.OVERWORLD, 0, false, "", false, "", false, false, false, "", 0, false);
    }

    /** 同上，但指定维度地形族（灾变的下界/末地副本用）。 */
    public RaidSpec(String id, ResourceKey<Structure> structure, int durationTicks, int borderMargin,
                    DimensionKind kind) {
        this(id, structure, durationTicks, borderMargin, 0, NO_LOCK_TIME, NO_LOCK_TIME, List.of(), kind, 0, false,
                "", false, "", false, false, false, "", 0, false);
    }

    /** 有撤离条件但还没评难度、不锁时间。 */
    public RaidSpec(String id, ResourceKey<Structure> structure, int durationTicks, int borderMargin,
                    List<RaidRequirement> requirements) {
        this(id, structure, durationTicks, borderMargin, 0, NO_LOCK_TIME, NO_LOCK_TIME, requirements,
                DimensionKind.OVERWORLD, 0, false, "", false, "", false, false, false, "", 0, false);
    }

    /** 老参数表（不写地形族 = 主世界）——D-045 之前池子里的副本全是主世界。 */
    public RaidSpec(String id, ResourceKey<Structure> structure, int durationTicks, int borderMargin,
                    int difficulty, int entryTime, int holdTime, List<RaidRequirement> requirements) {
        this(id, structure, durationTicks, borderMargin, difficulty, entryTime, holdTime, requirements,
                DimensionKind.OVERWORLD, 0, false, "", false, "", false, false, false, "", 0, false);
    }

    /**
     * 池子：每个副本一条，数值全部住数据包（{@code data/dungeonmanager/raid/pool.json}）。
     * 出厂时为空，由 {@code RaidPoolLoader} 在启动 / {@code /reload} 时从 JSON 读进来填。
     * 加副本 / 调参：改那个 JSON，不用改这里。
     */
    public static volatile List<RaidSpec> POOL = List.of();

    /**
     * 由 {@code com.mcpack.dungeonmanager.raid.RaidPoolLoader} 在启动 / {@code /reload} 时替换。
     * 数值全部住数据包（{@code data/dungeonmanager/raid/pool.json}），改值不用重编 jar。
     */
    public static void setPool(List<RaidSpec> next) {
        POOL = next == null ? List.of() : List.copyOf(next);
    }

    private static RaidSpec spec(String id, int durationTicks, int borderMargin) {
        return new RaidSpec(id, key(id), durationTicks, borderMargin, List.of());
    }

    public static ResourceKey<Structure> key(String id) {
        String full = id.contains(":") ? id : NAMESPACE + ":" + id;
        return ResourceKey.create(Registries.STRUCTURE, ResourceLocation.parse(full));
    }

    /** 按结构 id 找池子里的参数；池子里没有就用默认值临时造一个（调试用）。 */
    public static RaidSpec byId(String id) {
        for (RaidSpec s : POOL) {
            if (s.id.equals(id)) {
                return s;
            }
        }
        return new RaidSpec(id, key(id), DEFAULT_DURATION_TICKS, DEFAULT_BORDER_MARGIN);
    }

    /** WDA（dungeons_arise 命名空间）副本：终端左栏按难度分档随机用（D-045），顺序 = POOL 里的顺序。 */
    public static List<RaidSpec> wdaPool() {
        return POOL.stream()
                .filter(s -> !s.hidden())
                .filter(s -> s.structure().location().getNamespace().equals(NAMESPACE))
                .toList();
    }

    /** 袭击副本（D-109）：带 RAID_ENDED 撤离条件的条目（现在就村袭击一本），终端左栏逐个并列。 */
    public static List<RaidSpec> assaultPool() {
        return POOL.stream()
                .filter(s -> !s.hidden())
                .filter(s -> s.requirements().stream()
                        .anyMatch(r -> r.kind() == RaidRequirement.Kind.RAID_ENDED))
                .toList();
    }

    /** 终端左栏逐个并列的副本（不进难度档的：difficulty <= 0，即灾变那些），顺序 = POOL 里的顺序。 */
    public static List<RaidSpec> individualPool() {
        return POOL.stream()
                .filter(s -> !s.hidden())
                .filter(s -> s.difficulty() <= 0)
                .toList();
    }

    /** 终端 / 提示里显示的中文译名 key：{@code gui.dungeonmanager.raid.<id>}。 */
    public String nameKey() {
        return "gui.dungeonmanager.raid." + id;
    }

    /** 界面显示名：走语言文件的译名（查不到 key 就回退到 id 美化）。 */
    public Component nameComponent() {
        return Component.translatableWithFallback(nameKey(), displayName());
    }

    /** 终端里显示的名字：结构 id 美化（日志 / 回退用）。 */
    public String displayName() {
        StringBuilder sb = new StringBuilder();
        for (String part : id.split("_")) {
            if (part.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(' ');
            }
            sb.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return sb.toString();
    }

    /** 限时文本，形如「30:00」；不限时返回「不限时」。 */
    public String durationText() {
        if (!hasTimeLimit()) {
            return "不限时";
        }
        int seconds = this.durationTicks / 20;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    /** 这一局有没有时间限制（D-051：durationTicks <= 0 = 不限时）。 */
    public boolean hasTimeLimit() {
        return this.durationTicks > 0;
    }

    public RaidSpec withDuration(int ticks) {
        return new RaidSpec(id, structure, ticks, borderMargin, difficulty, entryTime, holdTime, requirements, kind,
                extraGolems, hostileGolems, story, epicGear, worldRule, hidden, noVanillaMobs, cityBackground,
                spawnerMob, spawnerCount, wild);
    }

    public RaidSpec withBorderMargin(int margin) {
        return new RaidSpec(id, structure, durationTicks, margin, difficulty, entryTime, holdTime, requirements, kind,
                extraGolems, hostileGolems, story, epicGear, worldRule, hidden, noVanillaMobs, cityBackground,
                spawnerMob, spawnerCount, wild);
    }

    public RaidSpec withRequirements(List<RaidRequirement> reqs) {
        return new RaidSpec(id, structure, durationTicks, borderMargin, difficulty, entryTime, holdTime,
                List.copyOf(reqs), kind, extraGolems, hostileGolems, story, epicGear, worldRule, hidden, noVanillaMobs, cityBackground,
                spawnerMob, spawnerCount, wild);
    }

    /** 要不要管这一局的时间。 */
    public boolean locksTime() {
        return entryTime >= 0 && holdTime >= 0;
    }
}
