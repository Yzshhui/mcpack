package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.ArrayList;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;

/**
 * 阵亡观战 + 同伴救助（D-058，用户 2026-12-15 定）。
 *
 * <p>副本维度里死亡（到点处死除外、且维度里还有能救人的队友）→ 取消这次死亡、转 spectator
 * 留在副本里等队友：原版 spectator 的快捷栏菜单能直接跳到队友视角。队友走到阵亡点
 * {@value #REVIVE_RANGE} 格内潜行右键读条 {@value #REVIVE_TICKS} tick（3 秒）把人救起来。</p>
 *
 * <p>没救回来（维度里再没有活着的队友 / 到点 / 维度被拆）→ {@link #fail} 走真死：
 * 切回生存、用「迷失」伤害源处死，正常掉落、正常死亡屏（D-023 零容错，没被救就是全损）。</p>
 *
 * <p>状态只在内存里，不落盘。单人局死掉不拦（没有队友能救，直接走原版死亡）。</p>
 */
public final class RaidDown {

    /** 救助读条时长：3 秒。 */
    public static final int REVIVE_TICKS = 60;
    /** 救助距离：离阵亡点 4 格内。 */
    public static final double REVIVE_RANGE = 4.0D;
    /** 救起后血量：3 颗心。 */
    private static final float REVIVED_HEALTH = 6.0F;

    private static final class Downed {
        final ResourceKey<Level> key;
        final Vec3 pos;
        final GameType prevMode;
        /** 是否已经在 tick 里切成观战了（死亡事件里不直接切，避开伤害结算的调用栈）。 */
        boolean spectating;

        Downed(ResourceKey<Level> key, Vec3 pos, GameType prevMode) {
            this.key = key;
            this.pos = pos;
            this.prevMode = prevMode;
        }
    }

    private static final class Channel {
        final UUID target;
        final ServerBossEvent bar;
        int remaining = REVIVE_TICKS;
        int shownSeconds = -1;

        Channel(UUID target, ServerBossEvent bar) {
            this.target = target;
            this.bar = bar;
        }
    }

    /** 阵亡者 → 状态。 */
    private static final Map<UUID, Downed> DOWNED = new ConcurrentHashMap<>();
    /** 施救者 → 读条。 */
    private static final Map<UUID, Channel> CHANNELS = new ConcurrentHashMap<>();

    private RaidDown() {
    }

    public static boolean isDowned(ServerPlayer player) {
        return DOWNED.containsKey(player.getUUID());
    }

    /**
     * 副本内玩家死亡的拦截（ServerEvents.onPlayerDeath 调）。
     *
     * @return true = 已取消这次死亡、记成阵亡（下一 tick 切观战）
     */
    public static boolean onDeath(ServerPlayer player, DamageSource source, LivingDeathEvent event) {
        if (DOWNED.containsKey(player.getUUID())) {
            return false;
        }
        if (!(player.level() instanceof ServerLevel level)
                || !RaidDimensions.isRaidDimension(level.dimension())) {
            return false;
        }
        // 到点处死是真死（D-022）：不给救
        if (RaidTimeoutHandler.isTimeoutSource(source)) {
            return false;
        }
        // 没有人能救（单人局 / 队友也没了）→ 不拦，走原版死亡
        if (!hasRescuer(level, player.getUUID())) {
            return false;
        }
        event.setCanceled(true);
        // 取消死亡后血量还是 0，会被 isDeadOrDying 当成已经死了，先回满
        player.setHealth(player.getMaxHealth());
        GameType prev = player.gameMode.getGameModeForPlayer();
        Downed d = new Downed(level.dimension(), player.position(),
                prev == GameType.SPECTATOR ? GameType.SURVIVAL : prev);
        DOWNED.put(player.getUUID(), d);
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.downed_self"), false);
        for (ServerPlayer p : level.players()) {
            if (p == player) {
                continue;
            }
            p.displayClientMessage(Component.translatable("gui.dungeonmanager.downed_teammate",
                    player.getDisplayName(), player.getBlockX(), player.getBlockY(), player.getBlockZ()), false);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] {} downed in {} at {} (source {}), spectating for rescue",
                player.getName().getString(), level.dimension().location(), player.blockPosition(),
                source.getMsgId());
        return true;
    }

    /** 这个维度里还有没有活着的、不在观战的玩家。 */
    private static boolean hasRescuer(ServerLevel level, UUID except) {
        for (ServerPlayer p : level.players()) {
            if (p.getUUID().equals(except)) {
                continue;
            }
            if (DOWNED.containsKey(p.getUUID())) {
                continue;
            }
            if (p.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
                continue;
            }
            return true;
        }
        return false;
    }

    /**
     * 潜行右键尝试救 4 格内的阵亡队友（ServerEvents 的 RightClickBlock / RightClickItem 调）。
     *
     * @return true = 起了读条（或已经在读），调用方取消这次右键
     */
    public static boolean tryStartRescue(ServerPlayer rescuer) {
        if (DOWNED.isEmpty()) {
            return false;
        }
        if (!RaidDimensions.isRaidDimension(rescuer.level().dimension())) {
            return false;
        }
        if (DOWNED.containsKey(rescuer.getUUID())) {
            return false;
        }
        if (CHANNELS.containsKey(rescuer.getUUID())) {
            return true;
        }
        UUID found = null;
        for (Map.Entry<UUID, Downed> e : DOWNED.entrySet()) {
            Downed d = e.getValue();
            if (!d.key.equals(rescuer.level().dimension())) {
                continue;
            }
            if (rescuer.position().distanceToSqr(d.pos) <= REVIVE_RANGE * REVIVE_RANGE) {
                found = e.getKey();
                break;
            }
        }
        if (found == null) {
            return false;
        }
        ServerBossEvent bar = new ServerBossEvent(
                Component.translatable("gui.dungeonmanager.reviving", REVIVE_TICKS / 20),
                BossEvent.BossBarColor.GREEN,
                BossEvent.BossBarOverlay.PROGRESS);
        bar.setProgress(0.0F);
        bar.addPlayer(rescuer);
        CHANNELS.put(rescuer.getUUID(), new Channel(found, bar));
        ServerPlayer target = rescuer.server != null
                ? rescuer.server.getPlayerList().getPlayer(found)
                : null;
        if (target != null) {
            target.displayClientMessage(Component.translatable("gui.dungeonmanager.revive_started",
                    rescuer.getDisplayName()), false);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] {} started reviving {}", rescuer.getName().getString(),
                found);
        return true;
    }

    /** 每 tick 推进（RaidTimeoutHandler.onServerTick 调）。 */
    public static void tick(MinecraftServer server) {
        if (DOWNED.isEmpty() && CHANNELS.isEmpty()) {
            RaidPair.tick(server);
            return;
        }
        // 1) 阵亡者：补切观战 + 失救判定
        for (Map.Entry<UUID, Downed> e : Map.copyOf(DOWNED).entrySet()) {
            ServerPlayer player = server.getPlayerList().getPlayer(e.getKey());
            if (player == null) {
                // 掉线：记录留着，回来还是观战；这里跳过
                continue;
            }
            Downed d = e.getValue();
            if (!d.spectating) {
                player.setGameMode(GameType.SPECTATOR);
                d.spectating = true;
            }
            ServerLevel level = server.getLevel(d.key);
            if (level == null || !hasRescuer(level, e.getKey())) {
                fail(server, player, "no rescuer");
            }
        }
        // 2) 救助读条
        for (Map.Entry<UUID, Channel> e : Map.copyOf(CHANNELS).entrySet()) {
            UUID rescuerId = e.getKey();
            Channel ch = e.getValue();
            ServerPlayer rescuer = server.getPlayerList().getPlayer(rescuerId);
            if (rescuer == null) {
                cancelChannel(rescuerId, null, "offline");
                continue;
            }
            Downed d = DOWNED.get(ch.target);
            if (d == null) {
                cancelChannel(rescuerId, rescuer, "target gone");
                continue;
            }
            if (rescuer.gameMode.getGameModeForPlayer() == GameType.SPECTATOR
                    || DOWNED.containsKey(rescuerId) || rescuer.isDeadOrDying()
                    || !rescuer.level().dimension().equals(d.key)
                    || rescuer.position().distanceToSqr(d.pos)
                            > (REVIVE_RANGE + 1.0D) * (REVIVE_RANGE + 1.0D)) {
                cancelChannel(rescuerId, rescuer, "out of range or died");
                continue;
            }
            ch.remaining--;
            int seconds = Math.max(1, (ch.remaining + 19) / 20);
            if (seconds != ch.shownSeconds) {
                ch.shownSeconds = seconds;
                ch.bar.setProgress(Math.min(1.0F, (float) (REVIVE_TICKS - ch.remaining) / REVIVE_TICKS));
                ch.bar.setName(Component.translatable("gui.dungeonmanager.reviving", seconds));
            }
            if (ch.remaining <= 0) {
                CHANNELS.remove(rescuerId, ch);
                ch.bar.removeAllPlayers();
                ServerPlayer target = server.getPlayerList().getPlayer(ch.target);
                if (target != null) {
                    revive(rescuer, target);
                }
            }
        }
        RaidPair.tick(server);
    }

    private static void cancelChannel(UUID rescuerId, ServerPlayer rescuer, String reason) {
        Channel ch = CHANNELS.remove(rescuerId);
        if (ch == null) {
            return;
        }
        ch.bar.removeAllPlayers();
        if (rescuer != null) {
            rescuer.displayClientMessage(Component.translatable("gui.dungeonmanager.revive_cancelled"), true);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] revive cancelled ({}), rescuer {}", reason, rescuerId);
    }

    /** 读条读完：把人拉起来。 */
    private static void revive(ServerPlayer rescuer, ServerPlayer target) {
        Downed d = DOWNED.remove(target.getUUID());
        if (d == null) {
            return;
        }
        GameType back = d.prevMode == null || d.prevMode == GameType.SPECTATOR ? GameType.SURVIVAL : d.prevMode;
        target.setGameMode(back);
        if (target.level() instanceof ServerLevel level) {
            target.teleportTo(level, d.pos.x, d.pos.y, d.pos.z, target.getYRot(), target.getXRot());
        }
        target.clearFire();
        target.setHealth(Math.min(REVIVED_HEALTH, target.getMaxHealth()));
        target.displayClientMessage(Component.translatable("gui.dungeonmanager.revived_self",
                rescuer.getDisplayName()), false);
        rescuer.displayClientMessage(Component.translatable("gui.dungeonmanager.revived_teammate",
                target.getDisplayName()), false);
        DungeonManager.LOGGER.info("[dungeonmanager] {} revived {} at {}", rescuer.getName().getString(),
                target.getName().getString(), target.blockPosition());
    }

    /**
     * 失救：切回生存、用「迷失」伤害源处死（正常掉落、正常死亡屏，D-023 全损）。
     */
    public static void fail(MinecraftServer server, ServerPlayer player, String reason) {
        Downed d = DOWNED.remove(player.getUUID());
        if (d == null) {
            return;
        }
        // 针对这个人的读条全部掐掉
        for (Map.Entry<UUID, Channel> e : Map.copyOf(CHANNELS).entrySet()) {
            if (e.getValue().target.equals(player.getUUID())) {
                cancelChannel(e.getKey(), server.getPlayerList().getPlayer(e.getKey()), reason);
            }
        }
        // 实测记录：失救（到点算 timeout，其他算 downed_lost）
        RaidStats.onEnd(player, d.key, "timeout".equals(reason) ? "timeout" : "downed_lost", reason);
        GameType back = d.prevMode == null || d.prevMode == GameType.SPECTATOR ? GameType.SURVIVAL : d.prevMode;
        player.setGameMode(back);
        player.setHealth(player.getMaxHealth());
        ServerLevel level = server.getLevel(d.key);
        if (level != null) {
            player.teleportTo(level, d.pos.x, d.pos.y, d.pos.z, player.getYRot(), player.getXRot());
            player.hurt(RaidTimeoutHandler.timeoutSource(level), Float.MAX_VALUE);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] {} lost while downed ({})", player.getName().getString(),
                reason);
    }

    /**
     * 维度被拆（上限淘汰 / 退出 / /dungeon leave）：把里面的阵亡者恢复成正常模式放出来，
     * 等 removeRuntimeDimension 把他们送回主世界。
     */
    public static void forget(MinecraftServer server, ResourceKey<Level> key) {
        List<UUID> ids = new ArrayList<>();
        for (Map.Entry<UUID, Downed> e : DOWNED.entrySet()) {
            if (e.getValue().key.equals(key)) {
                ids.add(e.getKey());
            }
        }
        for (UUID id : ids) {
            Downed d = DOWNED.remove(id);
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p != null && d != null) {
                GameType back = d.prevMode == null || d.prevMode == GameType.SPECTATOR
                        ? GameType.SURVIVAL
                        : d.prevMode;
                p.setGameMode(back);
                p.setHealth(p.getMaxHealth());
            }
        }
        for (Map.Entry<UUID, Channel> e : Map.copyOf(CHANNELS).entrySet()) {
            Downed d = DOWNED.get(e.getValue().target);
            if (d == null) {
                cancelChannel(e.getKey(), server.getPlayerList().getPlayer(e.getKey()), "dimension removed");
            }
        }
    }

    public static void reset() {
        for (Channel ch : CHANNELS.values()) {
            ch.bar.removeAllPlayers();
        }
        CHANNELS.clear();
        DOWNED.clear();
    }
}
