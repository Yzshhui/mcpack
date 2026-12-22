package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 撤离条件的运行时状态（D-036）。D-058（2026-12-15，双人同局）改成**全队一份**的口径：
 *
 * <ul>
 *   <li>击杀：按<b>维度</b>记，进同一局的队友共用一份计数。单人局等价于原来的按人记。</li>
 *   <li>提交 / 携带：这一维度里所有玩家背包<b>合计</b>。</li>
 *   <li>提交扣物品：从全队背包里凑（自己的先扣，不够再扣队友的）。</li>
 *   <li>通行费只交一次：{@link #markCleared} 标过之后，同维度后面起读条的人直接放行。</li>
 * </ul>
 *
 * <p>状态按维度存，维度被拆（{@link #forget}）/ 服务器停就清。不落盘。</p>
 */
public final class RaidObjectives {

    /** 维度 → 这一局的参数。撤离时靠它找到要检查哪些条件。 */
    private static final Map<ResourceKey<Level>, RaidSpec> SPEC_BY_DIM = new ConcurrentHashMap<>();

    /** 维度 → 这一局的击杀计数（全队共享）。 */
    private static final Map<ResourceKey<Level>, Map<String, Integer>> KILLS_BY_DIM = new ConcurrentHashMap<>();

    /**
     * 维度 → 已经搭过话的 NPC 实体 id（{@link RaidRequirement.Kind#TALK}）。
     * 对话窗弹出就算，按维度记（全队一份），不落盘。
     */
    private static final Map<ResourceKey<Level>, java.util.Set<String>> TALKED_BY_DIM = new ConcurrentHashMap<>();

    /** 维度 → 是否已经有人满足条件撤走过（通行费交过了）。 */
    private static final Map<ResourceKey<Level>, Boolean> CLEARED = new ConcurrentHashMap<>();

    /**
     * 维度 → 已经满足过的条件（D-107）。条件是全局（全队一份）的：某条一旦达到数量就被记进来，
     * 之后进度固定按「满足」算，不再随背包/计数变化回落（提交扣掉物品、把东西丢出来都不会让它变回未完成）。
     */
    private static final Map<ResourceKey<Level>, java.util.Set<String>> COMPLETED_BY_DIM = new ConcurrentHashMap<>();

    private static String reqKey(RaidRequirement req) {
        return req.kind() + "|" + req.fullTarget() + "|" + req.count();
    }

    private RaidObjectives() {
    }

    /** 玩家真正进本时调（{@code RaidPreparation.enter}）：绑参数。击杀计数按维度，不用清人的。 */
    public static void bind(ServerPlayer player, ResourceKey<Level> dimension, RaidSpec spec) {
        if (spec != null) {
            SPEC_BY_DIM.put(dimension, spec);
            // 实测用：把这一局绑定的撤离条件原样打进日志（含 TALK / CARRY 的条目与数量）
            StringBuilder line = new StringBuilder();
            for (RaidRequirement req : spec.requirements()) {
                if (line.length() > 0) {
                    line.append(" · ");
                }
                line.append(req.describe());
            }
            DungeonManager.LOGGER.info("[dungeonmanager] objectives bound for {} ({}): {}",
                    dimension.location(), spec.id(), line);
        }
        KILLS_BY_DIM.computeIfAbsent(dimension, k -> new ConcurrentHashMap<>());
    }

    /** 这一局的条件；没绑过（旧维度 / 三档入口）返回 null = 不检查。 */
    public static RaidSpec specOf(ResourceKey<Level> dimension) {
        return SPEC_BY_DIM.get(dimension);
    }

    /** 这一局是不是已经有人满足条件撤走过（通行费交过了）。 */
    public static boolean isCleared(ResourceKey<Level> dimension) {
        return Boolean.TRUE.equals(CLEARED.get(dimension));
    }

    public static void markCleared(ResourceKey<Level> dimension) {
        CLEARED.put(dimension, Boolean.TRUE);
    }

    /** 击杀事件里调：只算「在副本维度里、由玩家造成的」击杀；按维度记，队友共用。 */
    public static void onKill(ServerPlayer killer, EntityType<?> victim) {
        ResourceKey<Level> key = killer.level().dimension();
        if (!RaidDimensions.isRaidDimension(key)) {
            return;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(victim);
        if (id == null) {
            return;
        }
        KILLS_BY_DIM.computeIfAbsent(key, k -> new ConcurrentHashMap<>())
                .merge(id.toString(), 1, Integer::sum);
    }

    /** 对话事件里调（ServerEvents 的义体医生交互）：记下这一维度里跟哪种 NPC 搭过话。 */
    public static void onTalk(ServerPlayer player, EntityType<?> npc) {
        if (player == null || npc == null) {
            return;
        }
        ResourceKey<Level> key = player.level().dimension();
        if (!RaidDimensions.isRaidDimension(key)) {
            return;
        }
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(npc);
        if (id == null) {
            return;
        }
        TALKED_BY_DIM.computeIfAbsent(key, k -> ConcurrentHashMap.newKeySet()).add(id.toString());
        DungeonManager.LOGGER.info("[dungeonmanager] objective TALK {} satisfied in {}",
                id, key.location());
    }

    /** 这个维度这一局的击杀计数快照（生物 id → 只数），给 RaidStats / 调试用。 */
    public static Map<String, Integer> killsOf(ResourceKey<Level> key) {
        Map<String, Integer> kills = KILLS_BY_DIM.get(key);
        return kills == null ? Map.of() : Map.copyOf(kills);
    }

    /** 同一个副本维度里的所有玩家（全队）；不在副本维度里只有自己。 */
    private static List<ServerPlayer> team(ServerPlayer player) {
        if (player.level() instanceof ServerLevel level
                && RaidDimensions.isRaidDimension(level.dimension())) {
            return List.copyOf(level.players());
        }
        return List.of(player);
    }

    /** 某条条件现在的进度（击杀数 / 全队背包合计件数）；已经满足过的条件直接按满额返回（D-107 冻结）。 */
    public static int progress(ServerPlayer player, RaidRequirement req) {
        ResourceKey<Level> key = player.level().dimension();
        String rk = reqKey(req);
        java.util.Set<String> done = COMPLETED_BY_DIM.get(key);
        if (done != null && done.contains(rk)) {
            return req.count();
        }
        int have = rawProgress(player, req);
        if (have >= req.count()) {
            COMPLETED_BY_DIM.computeIfAbsent(key, k -> ConcurrentHashMap.newKeySet()).add(rk);
            return req.count();
        }
        return have;
    }

    /** 这条条件这一局是否已经满足过（全局、冻结）。 */
    public static boolean isCompleted(ResourceKey<Level> key, RaidRequirement req) {
        java.util.Set<String> done = COMPLETED_BY_DIM.get(key);
        return done != null && done.contains(reqKey(req));
    }

    private static int rawProgress(ServerPlayer player, RaidRequirement req) {
        if (req.kind() == RaidRequirement.Kind.RAID_ENDED) {
            return RaidAssault.isEnded(player.level().dimension()) ? 1 : 0;
        }
        if (req.kind() == RaidRequirement.Kind.KILL) {
            Map<String, Integer> kills = KILLS_BY_DIM.get(player.level().dimension());
            return kills == null ? 0 : kills.getOrDefault(req.fullTarget(), 0);
        }
        if (req.kind() == RaidRequirement.Kind.TALK) {
            java.util.Set<String> talked = TALKED_BY_DIM.get(player.level().dimension());
            return talked != null && talked.contains(req.fullTarget()) ? req.count() : 0;
        }
        // D-163：target 可以是物品 tag（#minecraft:fishes）——匹配这一类里的任意物品
        if (!req.isTag()) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(req.fullTarget()));
            if (item == null) {
                return 0;
            }
        }
        int n = 0;
        for (ServerPlayer p : team(player)) {
            n += countItem(p, req);
        }
        return n;
    }

    /** 还没满足的条件（Component，名字走客户端翻译）。全满足返回空表。 */
    public static List<Component> missing(ServerPlayer player, RaidSpec spec) {
        List<Component> out = new ArrayList<>();
        if (spec == null) {
            return out;
        }
        for (RaidRequirement req : spec.requirements()) {
            int have = progress(player, req);
            if (have < req.count()) {
                out.add(req.describeComponent(have));
            }
        }
        return out;
    }

    /** 一行的进度摘要，actionbar 用：「掠夺者 3/10 · 火药 8/25」。 */
    public static Component progressLine(ServerPlayer player, RaidSpec spec) {
        if (spec == null || spec.requirements().isEmpty()) {
            return Component.empty();
        }
        Component line = Component.empty();
        boolean first = true;
        for (RaidRequirement req : spec.requirements()) {
            int have = progress(player, req);
            if (!first) {
                line = line.copy().append(Component.literal(" · "));
            }
            first = false;
            Component part = req.shortComponent(have);
            if (have >= req.count()) {
                part = part.copy().withStyle(net.minecraft.ChatFormatting.GREEN);
            } else {
                part = part.copy().withStyle(net.minecraft.ChatFormatting.GRAY);
            }
            line = line.copy().append(part);
        }
        return line;
    }

    /**
     * 扣掉「提交」类的物品。只在校验通过之后调。
     * 全队口径（D-058）：从自己背包先扣，不够再扣同维度队友的背包。
     *
     * @return 实际扣掉的件数（日志用）+ 每项一行「火药×25」（提示用）
     */
    public static Consumed consume(ServerPlayer player, RaidSpec spec) {
        if (spec == null) {
            return new Consumed(0, List.of());
        }
        List<ServerPlayer> pool = new ArrayList<>();
        pool.add(player);
        for (ServerPlayer p : team(player)) {
            if (p != player) {
                pool.add(p);
            }
        }
        int total = 0;
        List<Component> lines = new ArrayList<>();
        for (RaidRequirement req : spec.requirements()) {
            if (req.kind() != RaidRequirement.Kind.SUBMIT) {
                continue;
            }
            int left = req.count();
            for (ServerPlayer p : pool) {
                if (left <= 0) {
                    break;
                }
                var inv = p.getInventory();
                for (int i = 0; i < inv.getContainerSize() && left > 0; i++) {
                    ItemStack stack = inv.getItem(i);
                    if (!req.matches(stack)) {
                        continue;
                    }
                    int take = Math.min(left, stack.getCount());
                    stack.shrink(take);
                    left -= take;
                    total += take;
                }
            }
            int taken = req.count() - left;
            if (taken > 0) {
                lines.add(Component.empty().append(req.targetName())
                        .append(Component.literal("×" + taken)));
                RaidStats.addSubmitted(player, req.fullTarget(), taken);
            }
        }
        if (total > 0) {
            for (ServerPlayer p : pool) {
                if (!p.isSpectator()) {
                    p.containerMenu.broadcastChanges();
                }
            }
        }
        return new Consumed(total, lines);
    }

    /** 「提交」类实际扣掉的东西。 */
    public record Consumed(int total, List<Component> lines) {
    }

    private static int countItem(ServerPlayer player, RaidRequirement req) {
        int n = 0;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (req.matches(stack)) {
                n += stack.getCount();
            }
        }
        return n;
    }

    public static void forget(ResourceKey<Level> dimension) {
        SPEC_BY_DIM.remove(dimension);
        KILLS_BY_DIM.remove(dimension);
        TALKED_BY_DIM.remove(dimension);
        CLEARED.remove(dimension);
        COMPLETED_BY_DIM.remove(dimension);
    }

    public static void reset() {
        SPEC_BY_DIM.clear();
        KILLS_BY_DIM.clear();
        TALKED_BY_DIM.clear();
        CLEARED.clear();
        COMPLETED_BY_DIM.clear();
        DungeonManager.LOGGER.info("[dungeonmanager] raid objectives reset");
    }
}
