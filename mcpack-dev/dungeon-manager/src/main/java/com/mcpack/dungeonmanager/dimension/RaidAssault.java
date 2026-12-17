package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.level.Level;

/**
 * 村庄袭击副本（D-109 / D-127）：走原版 Raid（灾厄村民打村庄，boss 栏「袭击」、波次、结束判定原版自带）。
 *
 * <p>流程（2026-12-17 改造）：进本时只记下袭击落点 + 开打时间（= 进场 tick + 10 分钟），先在撤离舱
 * 放一个骑士 NPC 交代一句（{@link RaidKnight}）→ 到点后给首个活人挂不祥之兆（1 级）并调
 * {@code level.getRaids().createOrExtendRaid(player, center)} → 之后原版每 tick 推波次，
 * 这里每秒看一眼 {@code raid.isOver() || raid.isStopped()}，结束就把该维度记成「袭击结束」→ 撤离条件放行。</p>
 *
 * <p>「进去就已完成」的 bug（2026-12-17 用户报）：原版 Raid 第一次刷波次在中心外 32/64 格找可刷点
 * （周围 10 格区块得已加载且 entity-ticking），找不到就当场 {@code stop()}——玩家站在撤离舱里
 * （离村中心约 96 格）时最容易撞上，下一秒原来的代码就把「已停止」当成「袭击结束」写进撤离条件。
 * 现在区分「没起来」和「打完了」：一波都没刷出来就停了 / 从 raidMap 消失 → 当失败，5 秒后重试，
 * 不置 ENDED；只有刷出过波次（{@code isStarted()} 或 {@code groupsSpawned > 0}）之后结束才算「袭击结束」。</p>
 *
 * <p>用户口径（2026-12-17）：不判玩家赢没赢，袭击结束就算；这个副本也可以限时（走 RaidClock 正常逻辑）。</p>
 */
public final class RaidAssault {

    /** 进本到袭击开打的等待：10 分钟（用户 2026-12-17 定）。 */
    public static final int ASSAULT_DELAY_TICKS = 10 * 60 * 20;
    /** 袭击没起来（原版立刻收场）后多久重试一次。 */
    public static final int RETRY_TICKS = 5 * 20;

    /** 维度 → 这一局原版 Raid 的 id（Raid.getId()）。 */
    private static final Map<ResourceKey<Level>, Integer> RAID_IDS = new ConcurrentHashMap<>();
    /** 维度 → 袭击落地中心（RaidPreparation 按结构中心 arm 进来；不给就用玩家位置）。 */
    private static final Map<ResourceKey<Level>, BlockPos> CENTER = new ConcurrentHashMap<>();
    /** 维度 → 袭击应该开打的服务端 tick（进本时 = now + {@link #ASSAULT_DELAY_TICKS}）。 */
    private static final Map<ResourceKey<Level>, Integer> ASSAULT_AT = new ConcurrentHashMap<>();
    /** 维度 → 下一次允许重试的 tick。 */
    private static final Map<ResourceKey<Level>, Integer> RETRY_AT = new ConcurrentHashMap<>();
    /** 已经开始过（避免每 tick 重试触发）。 */
    private static final Set<ResourceKey<Level>> STARTED = ConcurrentHashMap.newKeySet();
    /** 已经刷出过至少一波（区分「袭击没起来」和「袭击打完了」）。 */
    private static final Set<ResourceKey<Level>> WAVES = ConcurrentHashMap.newKeySet();
    /** 袭击已经结束的维度（撤离条件读这个）。 */
    private static final Set<ResourceKey<Level>> ENDED = ConcurrentHashMap.newKeySet();

    private RaidAssault() {
    }

    /** 每秒体检里调（now = 服务端 tick）：没到点就等，到点触发，开始了就看结束没。 */
    public static void tick(ServerLevel level, int now) {
        ResourceKey<Level> key = level.dimension();
        RaidSpec spec = RaidObjectives.specOf(key);
        if (spec == null || !hasAssault(spec)) {
            return;
        }
        if (ENDED.contains(key)) {
            return;
        }
        Integer assaultAt = ASSAULT_AT.get(key);
        if (assaultAt == null) {
            // 还没进本（准备期）或不是这局开出来的：不开袭击
            return;
        }
        if (!STARTED.contains(key)) {
            if (now < assaultAt) {
                return;
            }
            if (now < RETRY_AT.getOrDefault(key, 0)) {
                return;
            }
            ServerPlayer trigger = null;
            for (ServerPlayer p : level.players()) {
                if (p.isAlive() && !p.isSpectator() && !p.isDeadOrDying()) {
                    trigger = p;
                    break;
                }
            }
            if (trigger == null) {
                return;
            }
            start(level, trigger, now);
            return;
        }
        Integer id = RAID_IDS.get(key);
        if (id == null) {
            return;
        }
        Raid raid = level.getRaids().get(id);
        if (raid == null) {
            if (WAVES.contains(key)) {
                end(level, key, id, 0, "raid removed from level");
            } else {
                retry(key, now, "raid removed before the first wave");
            }
            return;
        }
        if (raid.isStarted() || raid.getGroupsSpawned() > 0) {
            WAVES.add(key);
        }
        if (raid.isOver() || raid.isStopped()) {
            if (!WAVES.contains(key)) {
                // 一波都没刷出来就停了：原版找不到可刷点（玩家还在撤离舱 / 离村太远），不算打完，重试
                retry(key, now, "stopped before the first wave");
            } else {
                end(level, key, id, raid.getTotalRaidersAlive(),
                        "isOver=" + raid.isOver() + ", isStopped=" + raid.isStopped());
            }
        }
    }

    private static void start(ServerLevel level, ServerPlayer player, int now) {
        ResourceKey<Level> key = level.dimension();
        STARTED.add(key);
        WAVES.remove(key);
        try {
            player.addEffect(new MobEffectInstance(MobEffects.RAID_OMEN, 20, 0, false, false, false));
            // 原版 createOrExtendRaid 直接把传入 BlockPos 当袭击中心；传玩家位置（撤离舱离村中心八九十格、
            // 旁边没床没工位）会让 Raid 找不到可刷点 → 立刻 isOver。改成传结构中心（arm 进来的）。
            BlockPos center = CENTER.getOrDefault(key, player.blockPosition());
            Raid raid = level.getRaids().createOrExtendRaid(player, center);
            if (raid != null) {
                RAID_IDS.put(key, raid.getId());
                DungeonManager.LOGGER.info("[dungeonmanager] assault started in {} at {} (raid id {})",
                        key.location(), raid.getCenter(), raid.getId());
            } else {
                retry(key, now, "createOrExtendRaid returned null");
            }
        } catch (Exception e) {
            DungeonManager.LOGGER.error("[dungeonmanager] failed to start assault in {}", key.location(), e);
            retry(key, now, "exception");
        } finally {
            player.removeEffect(MobEffects.RAID_OMEN);
        }
    }

    /** 袭击没起来（找不到刷怪点 / 原版立刻收场）：清掉这次尝试，过 5 秒再试，不置「结束」。 */
    private static void retry(ResourceKey<Level> key, int now, String why) {
        STARTED.remove(key);
        RAID_IDS.remove(key);
        WAVES.remove(key);
        RETRY_AT.put(key, now + RETRY_TICKS);
        DungeonManager.LOGGER.warn("[dungeonmanager] assault in {} did not start ({}), retrying in {}s",
                key.location(), why, RETRY_TICKS / 20);
    }

    private static void end(ServerLevel level, ResourceKey<Level> key, int id, int raiders, String why) {
        ENDED.add(key);
        DungeonManager.LOGGER.info("[dungeonmanager] assault in {} ended (raid id {}, raiders alive {}, {})",
                key.location(), id, raiders, why);
        // 袭击结束 → 骑士再出场一次：交手完褒奖（1 颗钻石占位）、说情况不乐观、然后消失（D-128）
        RaidKnight.onAssaultEnded(level);
    }

    public static boolean hasAssault(RaidSpec spec) {
        for (RaidRequirement req : spec.requirements()) {
            if (req.kind() == RaidRequirement.Kind.RAID_ENDED) {
                return true;
            }
        }
        return false;
    }

    /** RaidPreparation 摆完结构、玩家进本后调：告诉这一局袭击落点 + 什么时候开打。 */
    public static void arm(ResourceKey<Level> key, BlockPos center, int now) {
        CENTER.put(key, center.immutable());
        ASSAULT_AT.put(key, now + assaultDelayTicks());
    }

    /** 开打延迟：默认 {@link #ASSAULT_DELAY_TICKS}（10 分钟）；调试可用 -Ddungeonmanager.assaultDelayTicks=N 缩。 */
    private static int assaultDelayTicks() {
        return Integer.getInteger("dungeonmanager.assaultDelayTicks", ASSAULT_DELAY_TICKS);
    }

    public static boolean isEnded(ResourceKey<Level> key) {
        return ENDED.contains(key);
    }

    /** 这一局袭击是不是已经开打了（开打失败的重试间隙里为 false）。 */
    public static boolean hasStarted(ResourceKey<Level> key) {
        return STARTED.contains(key);
    }

    /** 离袭击开打还剩几秒（已开始 / 已结束 / 没排期返回 0）。 */
    public static int secondsUntil(ResourceKey<Level> key, int now) {
        if (ENDED.contains(key) || STARTED.contains(key)) {
            return 0;
        }
        Integer at = ASSAULT_AT.get(key);
        if (at == null) {
            return 0;
        }
        int ticks = at - now;
        return ticks <= 0 ? 0 : (ticks + 19) / 20;
    }

    public static void forget(ResourceKey<Level> key) {
        STARTED.remove(key);
        RAID_IDS.remove(key);
        WAVES.remove(key);
        ENDED.remove(key);
        CENTER.remove(key);
        ASSAULT_AT.remove(key);
        RETRY_AT.remove(key);
    }

    public static void reset() {
        STARTED.clear();
        RAID_IDS.clear();
        WAVES.clear();
        ENDED.clear();
        CENTER.clear();
        ASSAULT_AT.clear();
        RETRY_AT.clear();
    }
}
