package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.raid.Raid;
import net.minecraft.world.level.Level;

/**
 * 村庄袭击副本（D-109）：走原版 Raid（灾厄村民打村庄，boss 栏「袭击」、波次、结束判定原版自带）。
 *
 * <p>流程：整点体检发现副本维度有「袭击结束」条件（{@code RaidRequirement.Kind.RAID_ENDED}）且还没开始，
 * 就给首个玩家临时挂不祥之兆（1 级）并调 {@code level.getRaids().createOrExtendRaid(player, pos)}
 * ——这是原版玩家带不祥之兆进村时走的那条路（{@code Raids.createOrExtendRaid} 自己找 64 格内的
 * 村庄 POI 当中心，读 omen 等级）。之后原版每 tick 推波次，这里每秒看一眼
 * {@code raid.isOver() || raid.isStopped()}，结束就把该维度记成「袭击结束」→ 撤离条件放行。</p>
 *
 * <p>用户口径（2026-12-17）：不判玩家赢没赢，袭击结束就算；这个副本也可以限时（走 RaidClock 正常逻辑）。</p>
 */
public final class RaidAssault {

    /** 维度 → 这一局原版 Raid 的 id（Raid.getId()）。 */
    private static final Map<ResourceKey<Level>, Integer> RAID_IDS = new ConcurrentHashMap<>();
    /** 维度 → 袭击落地中心（RaidPreparation 按结构中心 arm 进来；不给就用玩家位置）。 */
    private static final Map<ResourceKey<Level>, net.minecraft.core.BlockPos> CENTER = new ConcurrentHashMap<>();
    /** 已经开始过（避免每秒重试触发）。 */
    private static final Set<ResourceKey<Level>> STARTED = ConcurrentHashMap.newKeySet();
    /** 袭击已经结束的维度（撤离条件读这个）。 */
    private static final Set<ResourceKey<Level>> ENDED = ConcurrentHashMap.newKeySet();

    private RaidAssault() {
    }

    /** 每秒体检里调：没开始就触发，开始了就看结束没。 */
    public static void tick(ServerLevel level) {
        ResourceKey<Level> key = level.dimension();
        RaidSpec spec = RaidObjectives.specOf(key);
        if (spec == null || !hasAssault(spec)) {
            return;
        }
        if (ENDED.contains(key)) {
            return;
        }
        if (!STARTED.contains(key)) {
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
            start(level, trigger);
            return;
        }
        Integer id = RAID_IDS.get(key);
        if (id == null) {
            return;
        }
        Raid raid = level.getRaids().get(id);
        if (raid == null || raid.isOver() || raid.isStopped()) {
            ENDED.add(key);
            int raiders = raid == null ? 0 : raid.getTotalRaidersAlive();
            DungeonManager.LOGGER.info("[dungeonmanager] assault in {} ended (raid id {}{})",
                    key.location(), id, raiders == 0 ? ", raiders alive 0" : ", raiders alive " + raiders);
        }
    }

    private static void start(ServerLevel level, ServerPlayer player) {
        ResourceKey<Level> key = level.dimension();
        STARTED.add(key);
        try {
            player.addEffect(new MobEffectInstance(MobEffects.RAID_OMEN, 20, 0, false, false, false));
            // 合作修复：原版 createOrExtendRaid 直接把传入 BlockPos 当袭击中心；传玩家位置（撤离舱常离村中心
            // 八九十格、旁边没床没工位）会让 Raid 找不到可刷点 → 立刻 isOver。改成传结构中心（arm 进来的）。
            net.minecraft.core.BlockPos center = CENTER.getOrDefault(key, player.blockPosition());
            Raid raid = level.getRaids().createOrExtendRaid(player, center);
            if (raid != null) {
                RAID_IDS.put(key, raid.getId());
                DungeonManager.LOGGER.info("[dungeonmanager] assault started in {} at {} (raid id {})",
                        key.location(), raid.getCenter(), raid.getId());
            } else {
                STARTED.remove(key);
                DungeonManager.LOGGER.warn("[dungeonmanager] failed to start assault in {} (createOrExtendRaid null)",
                        key.location());
            }
        } catch (Exception e) {
            STARTED.remove(key);
            DungeonManager.LOGGER.error("[dungeonmanager] failed to start assault in {}", key.location(), e);
        } finally {
            player.removeEffect(MobEffects.RAID_OMEN);
        }
    }

    public static boolean hasAssault(RaidSpec spec) {
        for (RaidRequirement req : spec.requirements()) {
            if (req.kind() == RaidRequirement.Kind.RAID_ENDED) {
                return true;
            }
        }
        return false;
    }

    /** RaidPreparation 摆完结构后调：告诉这一局袭击落点用结构中心。 */
    public static void arm(ResourceKey<Level> key, net.minecraft.core.BlockPos center) {
        CENTER.put(key, center.immutable());
    }

    public static boolean isEnded(ResourceKey<Level> key) {
        return ENDED.contains(key);
    }

    public static void forget(ResourceKey<Level> key) {
        STARTED.remove(key);
        RAID_IDS.remove(key);
        ENDED.remove(key);
        CENTER.remove(key);
    }

    public static void reset() {
        STARTED.clear();
        RAID_IDS.clear();
        ENDED.clear();
        CENTER.clear();
    }
}
