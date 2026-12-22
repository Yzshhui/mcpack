package com.mcpack.dungeonmanager.dimension;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.mcpack.dungeonmanager.DungeonManager;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;

/**
 * 每局副本的实测记录（用户 2026-12-16 定，见 knowledge/numeric-design.md）：当平衡依据的原料，
 * 一局一行 append 到存档目录下的 {@code dungeonmanager/raid-log.jsonl}。
 *
 * <p>记什么：这一局在哪个副本（spec id / 难度 / 限时）、进了谁、每个人的携带入场与离开时背包
 * （物品 id → 件数，价值在离线用 prices.json 折）、开了多少个战利品容器、按生物 id 的击杀计数、
 * 提交扣掉的物品、每条撤离条件的最终进度、结果（extracted / timeout / died / downed_lost / left / abandoned）。
 * 不记价格、不依赖经济 mod——价格表会改，记录只留事实。</p>
 *
 * <p>状态只在内存里；一局所有人都有结果时写一行，维度被拆或关服时把剩下的收尾再写。</p>
 */
public final class RaidStats {

    private static final Gson GSON = new GsonBuilder().disableHtmlEscaping().create();

    /** 维度 → 这一局的记录。 */
    private static final Map<ResourceKey<Level>, Run> RUNS = new ConcurrentHashMap<>();

    private RaidStats() {
    }

    private static final class PlayerRun {
        final UUID uuid;
        final String name;
        final Map<String, Integer> inItems;
        Map<String, Integer> outItems = Map.of();
        String outcome;
        String cause;
        long endedMs;

        PlayerRun(UUID uuid, String name, Map<String, Integer> inItems) {
            this.uuid = uuid;
            this.name = name;
            this.inItems = inItems;
        }
    }

    private static final class Run {
        final MinecraftServer server;
        final ResourceKey<Level> key;
        final String specId;
        final int difficulty;
        final String dimensionKind;
        final int durationTicks;
        final List<RaidRequirement> requirements;
        final long enteredMs;
        final Map<UUID, PlayerRun> players = new ConcurrentHashMap<>();
        /** 提交扣掉的物品：物品 id → 件数。 */
        final Map<String, Integer> submitted = new ConcurrentHashMap<>();
        /** 撤离条件最终进度：{@code KIND target} → 到过的最好值。 */
        final Map<String, Integer> reqHave = new ConcurrentHashMap<>();
        volatile int boxesOpened;

        Run(MinecraftServer server, ResourceKey<Level> key, RaidSpec spec) {
            this.server = server;
            this.key = key;
            this.specId = spec != null ? spec.id() : "unknown";
            this.difficulty = spec != null ? spec.difficulty() : 0;
            this.dimensionKind = spec != null ? spec.kind().name() : "OVERWORLD";
            this.durationTicks = spec != null ? spec.durationTicks() : RaidClock.DURATION_TICKS;
            this.requirements = spec != null ? List.copyOf(spec.requirements()) : List.of();
            this.enteredMs = System.currentTimeMillis();
        }
    }

    /** 玩家真正进本（RaidPreparation.enter）时调：开一局记录 + 入场背包快照。 */
    public static void onEnter(ServerPlayer player, ResourceKey<Level> key, RaidSpec spec) {
        MinecraftServer server = player.server;
        if (server == null) {
            return;
        }
        RaidSpec s = spec != null ? spec : RaidObjectives.specOf(key);
        Run run = RUNS.computeIfAbsent(key, k -> new Run(server, k, s));
        run.players.putIfAbsent(player.getUUID(),
                new PlayerRun(player.getUUID(), player.getName().getString(), snapshot(player)));
        DungeonManager.LOGGER.info("[dungeonmanager] raid stats began for {} ({}) players={}",
                key.location(), run.specId, run.players.size());
    }

    /** 开了个带战利品表的容器（MixinRandomizableContainer 调）：只数副本维度里的。 */
    public static void onBoxOpened(Level level) {
        if (level == null) {
            return;
        }
        Run run = RUNS.get(level.dimension());
        if (run != null) {
            run.boxesOpened++;
        }
    }

    /** 撤离条件「提交」扣掉的物品（RaidObjectives.consume 调）。 */
    public static void addSubmitted(ServerPlayer player, String itemId, int count) {
        if (player == null || count <= 0) {
            return;
        }
        Run run = RUNS.get(player.level().dimension());
        if (run != null) {
            run.submitted.merge(itemId, count, Integer::sum);
        }
    }

    /**
     * 某个玩家这一局结束了。outcome：
     * {@code extracted} / {@code timeout} / {@code died} / {@code downed_lost} / {@code left}。
     * 同一个人只认第一次（到点处死还会再走一遍 LivingDeathEvent，不能覆盖成 died）。
     */
    public static void onEnd(ServerPlayer player, ResourceKey<Level> key, String outcome, String cause) {
        Run run = RUNS.get(key);
        if (run == null) {
            return;
        }
        PlayerRun pr = run.players.get(player.getUUID());
        if (pr == null || pr.outcome != null) {
            return;
        }
        pr.outcome = outcome;
        pr.cause = cause;
        pr.outItems = snapshot(player);
        pr.endedMs = System.currentTimeMillis();
        recordProgress(run, pr, key);
        DungeonManager.LOGGER.info("[dungeonmanager] raid stats: {} ended run {} with {} ({}s)",
                pr.name, run.specId, outcome, (pr.endedMs - run.enteredMs) / 1000L);
        maybeFinish(run);
    }

    /** 维度被拆（/dungeon leave、上限淘汰、清扫）：还在里面没结果的记 left 然后落盘。 */
    public static void onDimensionRemoved(ResourceKey<Level> key) {
        Run run = RUNS.get(key);
        if (run == null) {
            return;
        }
        for (PlayerRun pr : run.players.values()) {
            if (pr.outcome != null) {
                continue;
            }
            pr.outcome = "left";
            pr.cause = "dimension removed";
            ServerPlayer p = run.server.getPlayerList().getPlayer(pr.uuid);
            if (p != null) {
                pr.outItems = snapshot(p);
                recordProgress(run, pr, key);
            }
            pr.endedMs = System.currentTimeMillis();
        }
        write(run);
        RUNS.remove(key, run);
    }

    /** 关服收尾：在线但还没收尾的局按 abandoned 写掉。 */
    public static void flushAll(String outcome) {
        for (Run run : List.copyOf(RUNS.values())) {
            for (PlayerRun pr : run.players.values()) {
                if (pr.outcome == null) {
                    pr.outcome = outcome;
                    pr.cause = "server stopping";
                    pr.endedMs = System.currentTimeMillis();
                }
            }
            write(run);
        }
        RUNS.clear();
    }

    public static void reset() {
        RUNS.clear();
    }

    /** 这一局的状态摘要（日志用）。 */
    public static String describe(ResourceKey<Level> key) {
        Run run = RUNS.get(key);
        if (run == null) {
            return "no run";
        }
        return run.specId + " players=" + run.players.size() + " boxes=" + run.boxesOpened;
    }

    // ---- 内部 ----

    private static void recordProgress(Run run, PlayerRun pr, ResourceKey<Level> key) {
        if (run.requirements.isEmpty()) {
            return;
        }
        Map<String, Integer> kills = RaidObjectives.killsOf(key);
        for (RaidRequirement req : run.requirements) {
            int have;
            if (req.kind() == RaidRequirement.Kind.KILL) {
                have = kills.getOrDefault(req.fullTarget(), 0);
            } else if (req.kind() == RaidRequirement.Kind.TALK) {
                // 对话类没有背包物品可数，按这一局记没记成「搭过话」算
                have = RaidObjectives.isCompleted(key, req) ? req.count() : 0;
            } else if (req.isTag()) {
                // D-163：tag 条件（#minecraft:fishes）按 outItems 里属于这个 tag 的物品件数合计
                int n = 0;
                for (Map.Entry<String, Integer> e : pr.outItems.entrySet()) {
                    if (req.matchesItemId(e.getKey())) {
                        n += e.getValue();
                    }
                }
                have = n;
                if (req.kind() == RaidRequirement.Kind.SUBMIT) {
                    have += run.submitted.getOrDefault(req.fullTarget(), 0);
                }
            } else {
                have = pr.outItems.getOrDefault(req.fullTarget(), 0);
                if (req.kind() == RaidRequirement.Kind.SUBMIT) {
                    have += run.submitted.getOrDefault(req.fullTarget(), 0);
                }
            }
            run.reqHave.merge(reqKey(req), have, Math::max);
        }
    }

    private static String reqKey(RaidRequirement req) {
        return req.kind().name() + " " + req.fullTarget();
    }

    private static void maybeFinish(Run run) {
        if (run.players.isEmpty()) {
            return;
        }
        for (PlayerRun pr : run.players.values()) {
            if (pr.outcome == null) {
                return;
            }
        }
        write(run);
        RUNS.remove(run.key, run);
    }

    private static void write(Run run) {
        JsonObject o = new JsonObject();
        o.addProperty("raid", run.key.location().toString());
        o.addProperty("spec", run.specId);
        o.addProperty("difficulty", run.difficulty);
        o.addProperty("dimension", run.dimensionKind);
        o.addProperty("time_limit_seconds", run.durationTicks <= 0 ? -1 : run.durationTicks / 20);
        o.addProperty("entered_ms", run.enteredMs);
        o.addProperty("entered", DateTimeFormatter.ISO_OFFSET_DATE_TIME.format(
                Instant.ofEpochMilli(run.enteredMs).atZone(ZoneId.systemDefault())));
        o.addProperty("cleared", RaidObjectives.isCleared(run.key));
        o.addProperty("boxes_opened", run.boxesOpened);
        o.add("kills", toJsonObject(RaidObjectives.killsOf(run.key)));
        o.add("submitted", toJsonObject(run.submitted));

        JsonArray reqs = new JsonArray();
        for (RaidRequirement req : run.requirements) {
            JsonObject r = new JsonObject();
            r.addProperty("kind", req.kind().name());
            r.addProperty("target", req.fullTarget());
            r.addProperty("need", req.count());
            r.addProperty("have", run.reqHave.getOrDefault(reqKey(req), 0));
            reqs.add(r);
        }
        o.add("requirements", reqs);

        JsonArray players = new JsonArray();
        for (PlayerRun pr : run.players.values()) {
            JsonObject p = new JsonObject();
            p.addProperty("uuid", pr.uuid.toString());
            p.addProperty("name", pr.name);
            p.addProperty("outcome", pr.outcome);
            if (pr.cause != null) {
                p.addProperty("cause", pr.cause);
            }
            p.addProperty("seconds", pr.endedMs > 0 ? Math.max(0L, (pr.endedMs - run.enteredMs) / 1000L) : -1);
            p.add("in_items", toJsonObject(pr.inItems));
            p.add("out_items", toJsonObject(pr.outItems));
            players.add(p);
        }
        o.add("players", players);

        Path file = run.server.getWorldPath(LevelResource.ROOT)
                .resolve(DungeonManager.MODID).resolve("raid-log.jsonl");
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, GSON.toJson(o) + "\n", StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND, StandardOpenOption.WRITE);
            DungeonManager.LOGGER.info("[dungeonmanager] raid stats appended to {} ({}, boxes={})",
                    file, run.specId, run.boxesOpened);
        } catch (IOException e) {
            DungeonManager.LOGGER.warn("[dungeonmanager] failed to append raid stats to {}", file, e);
        }
    }

    private static JsonObject toJsonObject(Map<String, Integer> map) {
        JsonObject o = new JsonObject();
        for (Map.Entry<String, Integer> e : new TreeMap<>(map).entrySet()) {
            o.addProperty(e.getKey(), e.getValue());
        }
        return o;
    }

    /** 玩家整个背包（含盔甲 / 副手）的物品 id → 件数。 */
    private static Map<String, Integer> snapshot(ServerPlayer player) {
        Map<String, Integer> counts = new TreeMap<>();
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
            if (id == null) {
                continue;
            }
            counts.merge(id.toString(), stack.getCount(), Integer::sum);
        }
        return counts;
    }
}
