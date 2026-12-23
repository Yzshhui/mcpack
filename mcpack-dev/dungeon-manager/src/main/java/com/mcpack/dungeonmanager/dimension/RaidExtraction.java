package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.Level;

/**
 * 撤离读条（D-028）。
 *
 * 规则：10 秒、**不打断**（移动、受伤都不取消，只有死或离开维度才断）、
 * 有进度条（原版 boss 栏，不用写客户端）、**多人各自算各自的**。
 * 到点时正在读条的人继续读，读完照常撤离成功——所以「到点」只杀没在读条的人
 * （见 {@link RaidTimeoutHandler}）。
 */
public final class RaidExtraction {

    /** 读条时长：10 秒。 */
    public static final int DURATION_TICKS = 200;

    private static final Map<UUID, Extraction> ACTIVE = new ConcurrentHashMap<>();

    private static final class Extraction {
        private final ResourceKey<Level> key;
        private final ServerBossEvent bar;
        private int remaining = DURATION_TICKS;
        /** 已经显示在 boss 栏上的秒数，只在变化时重设名字（每 tick set 会刷包）。 */
        private int shownSeconds = DURATION_TICKS / 20;

        Extraction(ResourceKey<Level> key, ServerBossEvent bar) {
            this.key = key;
            this.bar = bar;
        }
    }

    private RaidExtraction() {
    }

    /** 开始读条；已经在读或不在副本维度里返回 false。 */
    public static boolean start(ServerPlayer player) {
        if (ACTIVE.containsKey(player.getUUID())) {
            return false;
        }
        ResourceKey<Level> key = player.level().dimension();
        if (!RaidDimensions.isRaidDimension(key)) {
            return false;
        }
        if (RaidDown.isDowned(player)) {
            return false;
        }
        // D-036：撤离条件。不满足就拦住，把还差什么念出来
        // D-058：全队口径——条件按全队一份算；已经有人满足条件撤走过（通行费交过了）就直接放行
        RaidSpec spec = RaidObjectives.specOf(key);
        if (spec != null && spec.wild()) {
            // D-241 无结构副本：撤离舱失效，只能跳下空岛回基地
            return false;
        }
        if (spec != null && spec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
            // D-243：泰拉瑞亚长线副本要在这个维度里累计待满三天才允许撤离
            TerrariaRun.Data run = TerrariaRun.of(player.server);
            if (!run.canExtract()) {
                player.displayClientMessage(Component.translatable(
                        "gui.dungeonmanager.terraria_not_ready", run.daysRemaining()), false);
                DungeonManager.LOGGER.info("[dungeonmanager] {} terraria extraction blocked, days left {}",
                        player.getName().getString(), run.daysRemaining());
                return false;
            }
        }
        if (spec != null && !spec.requirements().isEmpty() && !RaidObjectives.isCleared(key)) {
            List<Component> missing = RaidObjectives.missing(player, spec);
            if (!missing.isEmpty()) {
                player.displayClientMessage(Component.translatable(
                        "gui.dungeonmanager.requirements_missing", join(missing)), false);
                DungeonManager.LOGGER.info("[dungeonmanager] {} extraction blocked, missing {}",
                        player.getName().getString(), missing.stream().map(Component::getString).toList());
                return false;
            }
            // 校验通过：「提交」类当场扣掉，「携带」类只验不扣
            RaidObjectives.Consumed consumed = RaidObjectives.consume(player, spec);
            RaidObjectives.markCleared(key);
            player.displayClientMessage(Component.translatable(
                    "gui.dungeonmanager.requirements_met", join(consumed.lines())), true);
            DungeonManager.LOGGER.info("[dungeonmanager] {} met extraction requirements (consumed {} items)",
                    player.getName().getString(), consumed.total());
        }
        ServerBossEvent bar = new ServerBossEvent(
                Component.translatable("gui.dungeonmanager.extracting", DURATION_TICKS / 20),
                BossEvent.BossBarColor.WHITE,
                BossEvent.BossBarOverlay.PROGRESS);
        bar.setProgress(0.0F);
        bar.addPlayer(player);
        ACTIVE.put(player.getUUID(), new Extraction(key, bar));
        DungeonManager.LOGGER.info("[dungeonmanager] {} started extraction from {}",
                player.getName().getString(), key.location());
        return true;
    }

    public static boolean isExtracting(ServerPlayer player) {
        return ACTIVE.containsKey(player.getUUID());
    }

    /** 每 tick 推进所有读条。 */
    public static void tick(MinecraftServer server) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        for (Map.Entry<UUID, Extraction> entry : List.copyOf(ACTIVE.entrySet())) {
            Extraction ex = entry.getValue();
            ServerPlayer player = server.getPlayerList().getPlayer(entry.getKey());
            if (player == null) {
                // 掉线：进度作废
                ex.bar.removeAllPlayers();
                ACTIVE.remove(entry.getKey());
                continue;
            }
            if (player.isDeadOrDying() || RaidDown.isDowned(player)
                    || !player.level().dimension().equals(ex.key)) {
                cancel(player, "left or died");
                continue;
            }
            // 读条期间必须待在撤离舱里（用户 2026-12-14 定：出仓即中断）
            if (!RaidPod.contains(ex.key, player.position())) {
                cancel(player, "left the pod");
                continue;
            }
            ex.remaining--;
            float done = (float) (DURATION_TICKS - ex.remaining) / DURATION_TICKS;
            ex.bar.setProgress(Math.min(1.0F, done));
            // 秒数上取整：还剩 1 tick 也显示「1 秒」，别显示 0
            int seconds = Math.max(1, (ex.remaining + 19) / 20);
            if (seconds != ex.shownSeconds) {
                ex.shownSeconds = seconds;
                ex.bar.setName(Component.translatable("gui.dungeonmanager.extracting", seconds));
            }
            if (ex.remaining <= 0) {
                finish(server, player, ex);
            }
        }
    }

    private static void finish(MinecraftServer server, ServerPlayer player, Extraction ex) {
        ex.bar.removeAllPlayers();
        ACTIVE.remove(player.getUUID());
        complete(server, player, ex.key, false);
    }

    /**
     * D-241：无结构副本（天境采集）的撤离——玩家落到维度底部以下就算走人。
     * 和舱内读条撤离走同一条结算（{@link #complete}），不走撤离条件、不读条。
     */
    public static void completeOnFall(ServerPlayer player) {
        ResourceKey<Level> key = player.level().dimension();
        if (!RaidDimensions.isRaidDimension(key)) {
            return;
        }
        RaidSpec spec = RaidObjectives.specOf(key);
        if (spec == null || !spec.wild()) {
            return;
        }
        Extraction ex = ACTIVE.remove(player.getUUID());
        if (ex != null) {
            ex.bar.removeAllPlayers();
        }
        complete(player.server, player, key, true);
        DungeonManager.LOGGER.info("[dungeonmanager] {} fell out of {} and got extracted",
                player.getName().getString(), key.location());
    }

    /**
     * 撤离成功：快照 + 结算 + 送回主世界 + 清客户端边界墙。
     *
     * @param fromSky D-241：跳岛撤离（wild）——送回主世界**出生点正上方最高处**（同 aether 自己的
     *                entityFell 落点），玩家自己想办法活着落回基地（水桶 / 缓降 / 滑翔），不给任何保护；
     *                false = 舱内撤离，照旧落在出生点地面。
     */
    private static void complete(MinecraftServer server, ServerPlayer player, ResourceKey<Level> key,
            boolean fromSky) {
        // 实测记录：成功撤离 = extracted（在传送回主世界前快照背包）
        // D-242 / D-245：泰拉瑞亚长线副本撤离先收手续费（带出−带入 ×10%，无价物品按数量 10% 上取整）
        RaidSpec feeSpec = RaidObjectives.specOf(key);
        if (feeSpec != null && feeSpec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
            TerrariaFee.settleExtraction(player);
        }
        RaidStats.onEnd(player, key, "extracted", null);
        notifyShopUnlock(player, key);
        ServerLevel overworld = server.overworld();
        if (overworld != null) {
            var spawn = overworld.getSharedSpawnPos();
            double x = spawn.getX() + 0.5D;
            double z = spawn.getZ() + 0.5D;
            double y = fromSky ? overworld.getMaxBuildHeight() - 2.0D : spawn.getY();
            player.teleportTo(overworld, x, y, z, 0.0F, 0.0F);
        }
        if (fromSky) {
            DungeonManager.LOGGER.info("[dungeonmanager] {} dropped above the overworld spawn at ({}, {}, {})",
                    player.getName().getString(), player.getX(), player.getY(), player.getZ());
        }
        // D-105：离开副本后清掉客户端那层边界墙，否则回基地还可能看着它在
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                com.mcpack.dungeonmanager.net.RaidWallPayload.clear());
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.extracted"), true);
        DungeonManager.LOGGER.info("[dungeonmanager] {} extracted from {}",
                player.getName().getString(), key.location());
    }

    /**
     * D-107：成功撤离一次 → 通知经济 mod 记这个难度的撤离次数（用来解锁商店货品）。
     * 反射调用（经济 mod 不在就当没有），不拉高两个 mod 之间的编译依赖。
     */
    private static void notifyShopUnlock(ServerPlayer player, ResourceKey<Level> key) {
        RaidSpec spec = RaidObjectives.specOf(key);
        if (spec == null) {
            return;
        }
        int difficulty = spec.difficulty();
        if (difficulty < 1 || difficulty > 4) {
            return;
        }
        try {
            Class<?> unlocks = Class.forName("com.mcpack.economy.ShopUnlocks");
            unlocks.getMethod("onRaidExtracted", ServerPlayer.class, int.class)
                    .invoke(null, player, difficulty);
        } catch (ClassNotFoundException ignored) {
            // 没装经济 mod
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] failed to notify economy shop unlock", t);
        }
    }

    /** 把多条条件拼成一行（Component 拼接，名字保留翻译）。 */
    private static Component join(List<Component> parts) {
        Component out = Component.empty();
        for (int i = 0; i < parts.size(); i++) {
            if (i > 0) {
                out = out.copy().append(Component.literal("、"));
            }
            out = out.copy().append(parts.get(i));
        }
        return out;
    }

    /** 死掉 / 离开维度时断掉读条。 */
    public static void cancel(ServerPlayer player, String reason) {
        Extraction ex = ACTIVE.remove(player.getUUID());
        if (ex == null) {
            return;
        }
        ex.bar.removeAllPlayers();
        DungeonManager.LOGGER.info("[dungeonmanager] {} extraction cancelled ({})",
                player.getName().getString(), reason);
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.extract_cancelled"), true);
    }

    public static void reset() {
        for (Extraction ex : ACTIVE.values()) {
            ex.bar.removeAllPlayers();
        }
        ACTIVE.clear();
    }
}
