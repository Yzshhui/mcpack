package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.net.RaidEmergePayload;
import com.mcpack.dungeonmanager.net.RaidGravePayload;
import com.mcpack.dungeonmanager.net.RaidSoulFlightPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 阵亡观战 + 同伴救助（D-058 定机制；D-073 改墓碑 + 救助道具；D-089 道具换成引魂灯）。
 *
 * <p>副本维度里死亡（到点处死除外、且维度里还有能救人的队友）→ 取消这次死亡、转 spectator
 * 留在副本里等队友，并在阵亡点立一块墓碑（{@code dungeonmanager:grave}）。</p>
 *
 * <p>救助两条路（都对着墓碑，2026-12-17 用户口径）：</p>
 * <ul>
 *   <li>不用道具：在墓碑 {@value #REVIVE_RANGE} 格内<b>持续右键墓碑</b>，读满 {@value #REVIVE_TICKS} tick（5 秒）
 *       救起、回 {@value #REVIVED_HEALTH} 点血（3 心）；停下右键超过 {@value #REVIVE_IDLE_TICKS} tick 就中断重来；</li>
 *   <li>手持引魂灯：墓碑 {@value #TOKEN_RANGE} 格内右键一下 → 灯里的星飞向墓碑（客户端视觉），
 *       {@value #SOUL_FLIGHT_TICKS} tick 后落地，再吃 {@value #EMERGE_TICKS} tick 的「粒子汇成人形」（D-123：
 *       这 1 秒里人还是观战、没实体不被怪盯），汇完才满血救起；耐久 1，用后星消失、灯作废；范围内没有墓碑时右键什么都不发生
 *       （{@link #reviveWithSoulLantern}）。</li>
 * </ul>
 *
 * <p>手持引魂灯的人每 10 tick 收到一次墓碑的坐标（{@link RaidGravePayload}），
 * 客户端从身前飘出金色星屑指向墓碑（D-120，粒子指引），并把灯里的星点亮（ItemColor 按这个状态染色）。</p>
 *
 * <p>没救回来（维度里再没有活着的队友 / 到点 / 维度被拆）→ {@link #fail} 走真死：
 * 切回生存、用「迷失」伤害源处死，正常掉落、正常死亡屏（D-023 零容错，没被救就是全损）。</p>
 *
 * <p>状态只在内存里，不落盘。单人局死掉不拦（没有队友能救，直接走原版死亡）。</p>
 */
public final class RaidDown {

    /** 不用道具的读条时长：5 秒（持续右键墓碑，读满就救起）。 */
    public static final int REVIVE_TICKS = 100;
    /** 不用道具的距离：墓碑 2 格内（右键盘它）。 */
    public static final double REVIVE_RANGE = 2.0D;
    /** 道具救的距离：墓碑 10 格内右键一下。 */
    public static final double TOKEN_RANGE = 10.0D;
    /** 不用道具的右键间隔上限：超过这么久没再点到墓碑（tick）就中断读条、进度归零。 */
    public static final int REVIVE_IDLE_TICKS = 12;
    /** 读条救起后血量：3 颗心（道具救是回满，不走这个数）。 */
    private static final float REVIVED_HEALTH = 6.0F;
    /** 墓碑坐标多久同步一次给手持引魂灯的人（tick）。 */
    private static final int GRAVE_SYNC_INTERVAL = 10;
    /** 引魂灯的星飞到墓碑要多久（tick，40 = 2 秒；飞到才进入汇人形阶段。D-120 从 12 放慢）。 */
    private static final int SOUL_FLIGHT_TICKS = 40;
    /** 星落地后粒子汇成人形要多久（tick，20 = 1 秒，D-123）：这秒里目标还是观战（没实体、不掉血、不被怪盯），汇完才救起。 */
    private static final int EMERGE_TICKS = 20;

    private static final class Downed {
        final ResourceKey<Level> key;
        final Vec3 pos;
        final BlockPos grave;
        final GameType prevMode;
        /** 是否已经在 tick 里切成观战了（死亡事件里不直接切，避开伤害结算的调用栈）。 */
        boolean spectating;

        Downed(ResourceKey<Level> key, Vec3 pos, BlockPos grave, GameType prevMode) {
            this.key = key;
            this.pos = pos;
            this.grave = grave;
            this.prevMode = prevMode;
        }
    }

    private static final class Channel {
        final UUID rescuer;
        final ServerBossEvent bar;
        int remaining = REVIVE_TICKS;
        int shownSeconds = -1;
        /** 最近一次右键墓碑的 tick（超过 REVIVE_IDLE_TICKS 没再点就中断）。 */
        int lastClickTick;

        Channel(UUID rescuer, ServerBossEvent bar) {
            this.rescuer = rescuer;
            this.bar = bar;
        }
    }

    /** 阵亡者 → 状态。 */
    private static final Map<UUID, Downed> DOWNED = new ConcurrentHashMap<>();
    /** 阵亡者 → 站桩读条（按被救的人记，一个人站着读就行）。 */
    private static final Map<UUID, Channel> CHANNELS = new ConcurrentHashMap<>();

    /** 引魂灯的星在飞（D-089）：按被救的人记，飞到才救起。 */
    private static final class PendingFlight {
        final UUID targetId;
        final ResourceKey<Level> key;
        final UUID rescuerId;
        final float health;
        int ticksLeft;

        PendingFlight(UUID targetId, ResourceKey<Level> key, UUID rescuerId, float health, int ticksLeft) {
            this.targetId = targetId;
            this.key = key;
            this.rescuerId = rescuerId;
            this.health = health;
            this.ticksLeft = ticksLeft;
        }
    }

    /** 阵亡者 → 在飞的星。 */
    private static final Map<UUID, PendingFlight> FLIGHTS = new ConcurrentHashMap<>();

    /** 星落地后粒子在落点汇成人形（D-123）：这秒里目标还是观战，汇完才 {@link #revive}。 */
    private static final class PendingEmerge {
        final UUID targetId;
        final ResourceKey<Level> key;
        final UUID rescuerId;
        final float health;
        int ticksLeft;

        PendingEmerge(UUID targetId, ResourceKey<Level> key, UUID rescuerId, float health, int ticksLeft) {
            this.targetId = targetId;
            this.key = key;
            this.rescuerId = rescuerId;
            this.health = health;
            this.ticksLeft = ticksLeft;
        }
    }

    /** 阵亡者 → 正在汇人形（观战还没变成生存）。 */
    private static final Map<UUID, PendingEmerge> EMERGES = new ConcurrentHashMap<>();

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
        BlockPos grave = placeGrave(level, player.blockPosition());
        Downed d = new Downed(level.dimension(), player.position(), grave,
                prev == GameType.SPECTATOR ? GameType.SURVIVAL : prev);
        DOWNED.put(player.getUUID(), d);
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.downed_self"), false);
        for (ServerPlayer p : level.players()) {
            if (p == player) {
                continue;
            }
            p.displayClientMessage(Component.translatable("gui.dungeonmanager.downed_teammate",
                    player.getDisplayName()), false);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] {} downed in {} at {}, grave at {} (source {}), spectating for rescue",
                player.getName().getString(), level.dimension().location(), player.blockPosition(), grave,
                source.getMsgId());
        return true;
    }

    /** 在阵亡点立墓碑（D-072）：原地是空气就放原地，被占了就往上挪（最多 4 格），再不成就硬放。 */
    private static BlockPos placeGrave(ServerLevel level, BlockPos origin) {
        BlockPos spot = origin;
        if (!level.getBlockState(spot).isAir()) {
            spot = null;
            for (int dy = 1; dy <= 4 && spot == null; dy++) {
                BlockPos p = origin.above(dy);
                if (level.getBlockState(p).isAir()) {
                    spot = p;
                }
            }
            if (spot == null) {
                spot = origin;
            }
        }
        level.setBlockAndUpdate(spot, DungeonManager.GRAVE.get().defaultBlockState());
        return spot;
    }

    /** 收掉墓碑（救起 / 失救 / 维度被拆时）。已经是别的方块就不动它。 */
    private static void removeGrave(ServerLevel level, BlockPos pos) {
        if (level == null || pos == null) {
            return;
        }
        if (level.getBlockState(pos).is(DungeonManager.GRAVE.get())) {
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
        }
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
            // D-261：还在死亡屏上的人（血 0、等重生）救不了人 —— 以前把他算成「有人能救」，
            // 结果先死的那个人一直卡在观战，直到对方重生离开维度才失救（泰拉维度那时早被拆了）
            if (!p.isAlive() || p.isDeadOrDying()) {
                continue;
            }
            return true;
        }
        return false;
    }

    /**
     * 把某个维度里还在等救的人全部判失救（D-261）：维度要被拆掉之前调用。
     * 泰拉长线维度里有人真死 = 这一局作废，先死的那个也别想带着背包被「forget」送回主世界。
     */
    public static void failDimension(MinecraftServer server, ResourceKey<Level> key, String reason) {
        for (Map.Entry<UUID, Downed> e : Map.copyOf(DOWNED).entrySet()) {
            if (!e.getValue().key.equals(key)) {
                continue;
            }
            ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
            if (p != null) {
                fail(server, p, reason);
            } else {
                DOWNED.remove(e.getKey());
                cancelChannel(e.getKey(), server, reason);
            }
        }
    }

    /**
     * 手持引魂灯在墓碑 10 格内右键（ServerEvents 的右键钩子调，D-089）：
     * 星从手里飞向墓碑（客户端视觉），{@value #SOUL_FLIGHT_TICKS} tick 后落地才满血救起最近的一个；
     * 耐久 1 打空（灯留下但星没了、作废，D-091）；10 格内没有墓碑就返回 false（右键无反应）。
     */
    public static boolean reviveWithSoulLantern(ServerPlayer rescuer, ItemStack stack) {
        // 耐久已打空（星没了）的灯是作废道具，不能再点（D-091）
        if (stack.getDamageValue() >= stack.getMaxDamage()) {
            return false;
        }
        if (DOWNED.isEmpty() || DOWNED.containsKey(rescuer.getUUID())) {
            return false;
        }
        if (!RaidDimensions.isRaidDimension(rescuer.level().dimension())) {
            return false;
        }
        UUID found = null;
        BlockPos gravePos = null;
        double best = TOKEN_RANGE * TOKEN_RANGE;
        for (Map.Entry<UUID, Downed> e : DOWNED.entrySet()) {
            Downed d = e.getValue();
            if (!d.key.equals(rescuer.level().dimension())) {
                continue;
            }
            double dist = rescuer.position().distanceToSqr(Vec3.atCenterOf(d.grave));
            if (dist <= best) {
                best = dist;
                found = e.getKey();
                gravePos = d.grave;
            }
        }
        if (found == null) {
            return false;
        }
        ServerPlayer target = rescuer.server != null
                ? rescuer.server.getPlayerList().getPlayer(found)
                : null;
        if (target == null) {
            return false;
        }
        // 正有人在给这个人站桩读条的话，先掐掉
        cancelChannel(found, rescuer.server, "lantern revive");
        // 星从手里飞向墓碑：起见场的人都能看到这一发（客户端画飞行 + 落地粒子）
        Vec3 start = rescuer.getEyePosition()
                .add(rescuer.getLookAngle().scale(0.45D))
                .add(0.0D, -0.25D, 0.0D);
        if (rescuer.level() instanceof ServerLevel level) {
            RaidSoulFlightPayload packet = new RaidSoulFlightPayload(
                    start.x, start.y, start.z, gravePos.asLong(), SOUL_FLIGHT_TICKS);
            for (ServerPlayer p : level.players()) {
                PacketDistributor.sendToPlayer(p, packet);
            }
        }
        FLIGHTS.put(found, new PendingFlight(found, rescuer.level().dimension(), rescuer.getUUID(),
                target.getMaxHealth(), SOUL_FLIGHT_TICKS));
        if (!rescuer.getAbilities().instabuild) {
            // 耐久 1：星飞走后打空耐久 → 星消失（模型切 spent）、灯留在背包里作废（D-091）
            stack.setDamageValue(stack.getMaxDamage());
        }
        DungeonManager.LOGGER.info("[dungeonmanager] {} sent the soul lantern star toward grave {} for {}",
                rescuer.getName().getString(), gravePos, target.getName().getString());
        return true;
    }

    /**
     * 不用道具的救助：右键墓碑（ServerEvents 的右键钩子调，D-073）——要在 {@value #REVIVE_RANGE} 格内，
     * 并且一直点着墓碑（读条 {@value #REVIVE_TICKS} tick = 5 秒，停下超过 {@value #REVIVE_IDLE_TICKS} tick 就断了重来）。
     *
     * @return true = 点到了墓碑（调用方取消这次右键）；距离不够 / 墓碑没人等救返回 false
     */
    public static boolean onGraveClicked(ServerPlayer rescuer, BlockPos gravePos) {
        if (DOWNED.isEmpty() || DOWNED.containsKey(rescuer.getUUID())) {
            return false;
        }
        if (!RaidDimensions.isRaidDimension(rescuer.level().dimension())) {
            return false;
        }
        UUID found = findDownedAt(rescuer.level().dimension(), gravePos);
        if (found == null) {
            return false;
        }
        Downed d = DOWNED.get(found);
        if (d == null || rescuer.position().distanceToSqr(Vec3.atCenterOf(d.grave))
                > REVIVE_RANGE * REVIVE_RANGE) {
            return false;
        }
        Channel ch = CHANNELS.get(found);
        if (ch != null && !ch.rescuer.equals(rescuer.getUUID())) {
            cancelChannel(found, rescuer.server, "rescuer changed");
            ch = null;
        }
        if (ch == null) {
            ch = startChannel(rescuer, found);
        }
        ch.lastClickTick = rescuer.server != null ? rescuer.server.getTickCount() : 0;
        return true;
    }

    /** 找墓碑位置对应的阵亡者。 */
    private static UUID findDownedAt(ResourceKey<Level> key, BlockPos gravePos) {
        for (Map.Entry<UUID, Downed> e : DOWNED.entrySet()) {
            Downed d = e.getValue();
            if (d.key.equals(key) && d.grave.equals(gravePos)) {
                return e.getKey();
            }
        }
        return null;
    }

    private static Channel startChannel(ServerPlayer rescuer, UUID targetId) {
        ServerBossEvent bar = new ServerBossEvent(
                Component.translatable("gui.dungeonmanager.reviving", REVIVE_TICKS / 20),
                BossEvent.BossBarColor.GREEN,
                BossEvent.BossBarOverlay.PROGRESS);
        bar.setProgress(0.0F);
        bar.addPlayer(rescuer);
        Channel ch = new Channel(rescuer.getUUID(), bar);
        CHANNELS.put(targetId, ch);
        ServerPlayer target = rescuer.server != null
                ? rescuer.server.getPlayerList().getPlayer(targetId)
                : null;
        if (target != null) {
            target.displayClientMessage(Component.translatable("gui.dungeonmanager.revive_started",
                    rescuer.getDisplayName()), false);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] {} started reviving {}", rescuer.getName().getString(),
                targetId);
        return ch;
    }

    /** 每 tick 推进（RaidTimeoutHandler.onServerTick 调）。 */
    public static void tick(MinecraftServer server) {
        if (DOWNED.isEmpty() && CHANNELS.isEmpty() && FLIGHTS.isEmpty() && EMERGES.isEmpty()) {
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
        // 2) 救助读条：不用道具的「持续右键墓碑」（右键钩子建读条，这里推进，停了就掐）
        for (Map.Entry<UUID, Channel> e : Map.copyOf(CHANNELS).entrySet()) {
            UUID targetId = e.getKey();
            Channel ch = e.getValue();
            Downed d = DOWNED.get(targetId);
            if (d == null) {
                cancelChannel(targetId, server, "target gone");
                continue;
            }
            ServerPlayer rescuer = server.getPlayerList().getPlayer(ch.rescuer);
            ServerPlayer down = server.getPlayerList().getPlayer(targetId);
            if (rescuer == null || down == null) {
                cancelChannel(targetId, server, "offline");
                continue;
            }
            boolean valid = !DOWNED.containsKey(ch.rescuer) && !rescuer.isDeadOrDying()
                    && rescuer.gameMode.getGameModeForPlayer() != GameType.SPECTATOR
                    && rescuer.level().dimension().equals(d.key)
                    && rescuer.position().distanceToSqr(Vec3.atCenterOf(d.grave))
                            <= REVIVE_RANGE * REVIVE_RANGE
                    && server.getTickCount() - ch.lastClickTick <= REVIVE_IDLE_TICKS;
            if (!valid) {
                cancelChannel(targetId, server, "stopped clicking or out of range");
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
                CHANNELS.remove(targetId, ch);
                ch.bar.removeAllPlayers();
                revive(rescuer, down, REVIVED_HEALTH);
            }
        }
        // 2b) 引魂灯之星飞行（D-089）：飞到墓碑不直接救起——先进汇人形阶段（D-123，见 2c）
        for (Map.Entry<UUID, PendingFlight> e : Map.copyOf(FLIGHTS).entrySet()) {
            PendingFlight f = e.getValue();
            if (--f.ticksLeft > 0) {
                continue;
            }
            FLIGHTS.remove(e.getKey(), f);
            Downed d = DOWNED.get(f.targetId);
            ServerPlayer target = server.getPlayerList().getPlayer(f.targetId);
            if (d == null || target == null || !d.key.equals(f.key)) {
                continue;
            }
            // 这一秒里目标仍是观战 = 没有实体、不掉血、不被怪当目标；先在格子落点发粒子汇人形
            ServerLevel raidLevel = server.getLevel(f.key);
            if (raidLevel != null) {
                RaidEmergePayload packet = new RaidEmergePayload(d.pos.x, d.pos.y, d.pos.z, EMERGE_TICKS);
                for (ServerPlayer p : raidLevel.players()) {
                    PacketDistributor.sendToPlayer(p, packet);
                }
            }
            EMERGES.put(f.targetId, new PendingEmerge(f.targetId, f.key, f.rescuerId, f.health, EMERGE_TICKS));
        }
        // 2c) 粒子汇成人形（D-123）：倒计时到 0 才真正救起（切成生存 = 有实体、能被打了）
        for (Map.Entry<UUID, PendingEmerge> e : Map.copyOf(EMERGES).entrySet()) {
            PendingEmerge em = e.getValue();
            if (--em.ticksLeft > 0) {
                continue;
            }
            EMERGES.remove(e.getKey(), em);
            Downed d = DOWNED.get(em.targetId);
            ServerPlayer target = server.getPlayerList().getPlayer(em.targetId);
            if (d == null || target == null || !d.key.equals(em.key)) {
                continue;
            }
            ServerPlayer rescuer = server.getPlayerList().getPlayer(em.rescuerId);
            revive(rescuer, target, em.health);
        }
        // 3) 墓碑坐标同步给手持引魂灯的人（客户端粒子指引 + 星亮起）
        if (server.getTickCount() % GRAVE_SYNC_INTERVAL == 0) {
            broadcastGraves(server);
        }
        RaidPair.tick(server);
    }

    /** 给每个在副本里拿着引魂灯的活人发一次墓碑位置：同维度有人在等救 → 坐标（星亮起），没有 → 清掉。 */
    private static void broadcastGraves(MinecraftServer server) {
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            boolean holding = p.getMainHandItem().is(DungeonManager.SOUL_LANTERN.get())
                    || p.getOffhandItem().is(DungeonManager.SOUL_LANTERN.get());
            if (!holding || DOWNED.containsKey(p.getUUID())) {
                continue;
            }
            if (!RaidDimensions.isRaidDimension(p.level().dimension())) {
                continue;
            }
            BlockPos grave = null;
            for (Map.Entry<UUID, Downed> e : DOWNED.entrySet()) {
                Downed d = e.getValue();
                if (d.key.equals(p.level().dimension())) {
                    grave = d.grave;
                    break;
                }
            }
            if (grave == null) {
                PacketDistributor.sendToPlayer(p, RaidGravePayload.clear());
            } else {
                PacketDistributor.sendToPlayer(p,
                        new RaidGravePayload(true, grave.getX(), grave.getY(), grave.getZ()));
            }
        }
    }

    private static void cancelChannel(UUID targetId, MinecraftServer server, String reason) {
        Channel ch = CHANNELS.remove(targetId);
        if (ch == null) {
            return;
        }
        ch.bar.removeAllPlayers();
        ServerPlayer rescuer = server != null ? server.getPlayerList().getPlayer(ch.rescuer) : null;
        if (rescuer != null) {
            rescuer.displayClientMessage(Component.translatable("gui.dungeonmanager.revive_cancelled"), true);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] revive cancelled ({}), target {}", reason, targetId);
    }

    /** 把人拉起来（health 点血：读条救 3 心，引魂灯救回满）。rescuer 可能已离线（引魂灯飞行期间掉线）→ 照样救起。 */
    private static void revive(ServerPlayer rescuer, ServerPlayer target, float health) {
        Downed d = DOWNED.remove(target.getUUID());
        if (d == null) {
            return;
        }
        GameType back = d.prevMode == null || d.prevMode == GameType.SPECTATOR ? GameType.SURVIVAL : d.prevMode;
        target.setGameMode(back);
        if (target.level() instanceof ServerLevel level) {
            target.teleportTo(level, d.pos.x, d.pos.y, d.pos.z, target.getYRot(), target.getXRot());
            removeGrave(level, d.grave);
        }
        target.clearFire();
        target.setHealth(Math.min(health, target.getMaxHealth()));
        if (rescuer != null) {
            target.displayClientMessage(Component.translatable("gui.dungeonmanager.revived_self",
                    rescuer.getDisplayName()), false);
            rescuer.displayClientMessage(Component.translatable("gui.dungeonmanager.revived_teammate",
                    target.getDisplayName()), false);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] {} revived {} at {} ({} hp)",
                rescuer != null ? rescuer.getName().getString() : "soul lantern",
                target.getName().getString(), target.blockPosition(), Math.min(health, target.getMaxHealth()));
    }

    /**
     * 失救：切回生存、用「迷失」伤害源处死（正常掉落、正常死亡屏，D-023 全损）。
     */
    public static void fail(MinecraftServer server, ServerPlayer player, String reason) {
        Downed d = DOWNED.remove(player.getUUID());
        if (d == null) {
            return;
        }
        // 针对这个人的读条掐掉
        cancelChannel(player.getUUID(), server, reason);
        // 实测记录：失救（到点算 timeout，其他算 downed_lost）
        RaidStats.onEnd(player, d.key, "timeout".equals(reason) ? "timeout" : "downed_lost", reason);
        GameType back = d.prevMode == null || d.prevMode == GameType.SPECTATOR ? GameType.SURVIVAL : d.prevMode;
        player.setGameMode(back);
        player.setHealth(player.getMaxHealth());
        ServerLevel level = server.getLevel(d.key);
        if (level != null) {
            removeGrave(level, d.grave);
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
            if (d != null) {
                removeGrave(server.getLevel(key), d.grave);
            }
            if (p != null && d != null) {
                GameType back = d.prevMode == null || d.prevMode == GameType.SPECTATOR
                        ? GameType.SURVIVAL
                        : d.prevMode;
                p.setGameMode(back);
                p.setHealth(p.getMaxHealth());
            }
        }
        for (UUID id : List.copyOf(CHANNELS.keySet())) {
            if (!DOWNED.containsKey(id)) {
                cancelChannel(id, server, "dimension removed");
            }
        }
        for (Map.Entry<UUID, PendingFlight> e : Map.copyOf(FLIGHTS).entrySet()) {
            if (e.getValue().key.equals(key)) {
                FLIGHTS.remove(e.getKey(), e.getValue());
            }
        }
    }

    public static void reset() {
        for (Channel ch : CHANNELS.values()) {
            ch.bar.removeAllPlayers();
        }
        CHANNELS.clear();
        DOWNED.clear();
        FLIGHTS.clear();
    }
}
