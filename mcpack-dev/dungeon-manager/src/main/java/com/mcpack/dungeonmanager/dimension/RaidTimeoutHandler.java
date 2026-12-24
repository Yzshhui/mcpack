package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.net.RaidHudPayload;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 副本维度每秒体检（D-022 / D-024）。一个 handler 管两件事：
 *
 * ① 维度里还有人 + 到点 → 处死里面所有玩家（D-022「到点即死」，不做软处置）。
 *    不在这里拆维度：刚被处死的玩家还挂在死亡屏上，拆了会出岔子。
 * ② 维度里没玩家 → **什么都不做**（D-035 取消了空维度即时回收：运行时维度懒加载、空着不占内存，
 *    统一等下次 {@code RaidDimensionFactory.create} 开头的清扫）。
 *
 * 到点后不结算、不给保险（D-023）：掉落留在维度里，维度一拆就是全损。
 */
@EventBusSubscriber(modid = DungeonManager.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class RaidTimeoutHandler {

    /** 每秒检查一次（20 tick）。 */
    private static final int CHECK_INTERVAL = 20;

    /** 每个玩家上一次是不是在界外，只在「出界 / 回界」那一刻说话，靠近不说话。 */
    private static final Map<ServerPlayer, Boolean> OUTSIDE = new ConcurrentHashMap<>();

    /** 每个玩家已经在界外待了多少秒，用来算越来越疼的扣血（D-033）。 */
    private static final Map<ServerPlayer, Integer> OUTSIDE_SECONDS = new ConcurrentHashMap<>();

    /** 界外第一秒的伤害，之后每秒 +STEP，上限 MAX。 */
    private static final float BOUNDARY_BASE_DAMAGE = 1.0F;
    private static final float BOUNDARY_DAMAGE_STEP = 0.5F;
    private static final float BOUNDARY_MAX_DAMAGE = 20.0F;

    private RaidTimeoutHandler() {
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        // 读条要每 tick 推进（10 秒 = 200 tick），不能跟每秒的维度体检合并
        RaidExtraction.tick(server);
        // 阵亡观战 / 救助读条 / 连结请求过期也每 tick 推进（D-058）
        RaidDown.tick(server);
        // 准备期（D-035）也每 tick 推进：分片 locate 的节奏和 5 秒倒计时都靠它
        RaidPreparation.tick(server);
        // 村庄袭击副本的骑士 NPC（D-127）：到点开口、走开、消失
        RaidKnight.tick(server);
        // 军械商（D-160）：对话选项排队的「打开商品页」下一 tick 放掉
        RaidMerchant.tick(server);
        int now = server.getTickCount();
        if (now % CHECK_INTERVAL != 0) {
            return;
        }
        // 保险匣（D-096）：已经回到主世界的玩家，把寄存账上的东西还给他
        RaidInsurance.deliverAll(server);
        // D-243：死在泰拉瑞亚维度里 → 拆维度 + 删存档目录 + 进度重置（事件里不直接拆）
        if (TerrariaRun.deathResetPending()) {
            TerrariaRun.clearDeathReset();
            ResourceKey<Level> terrariaKey = RaidDimensions.terrariaKey();
            ServerLevel terraria = server.getLevel(terrariaKey);
            if (terraria != null) {
                // D-261：先死的那个还在维度里等救（观战）—— 能救他的那个人已经死了，这一局已经作废，
                // 一律判失救真死（掉落留在维度里，随维度一起删）。以前这里直接 forget 把人放回生存模式
                // 送回主世界，背包一件没掉
                RaidDown.failDimension(server, terrariaKey, "terraria run wiped");
                RaidDimensionFactory.remove(server, terrariaKey);
                // 上面 fail 的人真死时会再立一次 flag，维度已经拆了，清掉别在下一秒又跑一遍
                TerrariaRun.clearDeathReset();
                DungeonManager.LOGGER.info("[dungeonmanager] terraria run wiped: died inside the dimension");
            } else {
                TerrariaRun.of(server).reset();
                DungeonManager.LOGGER.info("[dungeonmanager] terraria run state reset (dimension already gone)");
            }
        }
        // D-261：泰拉维度目录被删时文件还被占着（DH 异步关库 / 区块 IO）→ 之后每秒再试，删干净为止
        RaidDimensionFactory.tickTerrariaDelete(server, now);
        List<ServerLevel> raids = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            if (RaidDimensions.isRaidDimension(level.dimension())) {
                raids.add(level);
            }
        }
        for (ServerLevel level : raids) {
            check(server, level, now);
        }
    }

    private static void check(MinecraftServer server, ServerLevel level, int now) {
        ResourceKey<Level> key = level.dimension();
        List<ServerPlayer> players = List.copyOf(level.players());

        // 空维度不即时拆（D-035）：运行时维度懒加载、空着不占内存，
        // 统一等下次 RaidDimensionFactory.create 开头的清扫
        if (players.isEmpty()) {
            return;
        }

        // 铁傀儡默认敌对（D-085 / D-128）：副本里没有村庄声望这套逻辑，原版铁傀儡是中立——
        // 只有 pool.json 里开了 hostileGolems 的副本（修道院 / 旅商营地）才每秒拉仇恨，别的副本不碰
        RaidSpec spec = RaidObjectives.specOf(key);
        // D-243：泰拉瑞亚长线副本在维度里待的时长累计（呆满三天 = 3×24000 tick 才允许撤离）
        if (spec != null && spec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
            TerrariaRun.of(server).addTicks(CHECK_INTERVAL);
        }
        if (spec != null && spec.hostileGolems()) {
            angerIronGolems(level, players);
        }
        // 村庄袭击副本（D-109 / D-127）：到点触发、检查原版 Raid 结束没（没起来会自己重试）
        RaidAssault.tick(level, now);

        for (ServerPlayer player : players) {
            // 阵亡观战中的队友（spectator）不参与越界/扣血判定（D-058）
            if (RaidDown.isDowned(player)) {
                continue;
            }
            // D-241：无结构副本（天境采集）——掉到维度底部以下 = 跳岛撤离，回基地
            if (spec != null && spec.wild() && player.getY() < level.getMinBuildHeight() - 8) {
                RaidExtraction.completeOnFall(player);
                continue;
            }
            warnBoundary(player);
            damageOutside(level, player);
        }
        holdTime(level, key);

        if (!RaidClock.hasClock(key)) {
            // 兜底：注册表里带过来的旧维度没有开局时间，当成刚开
            RaidClock.begin(key, now);
        }

        // D-051：不限时的局（灾变）不设倒计时、不到点处死，只发撤离条件进度
        if (RaidClock.isUnlimited(key)) {
            showCountdown(server, key, players, -1, now);
            return;
        }

        int remaining = RaidClock.remaining(key, now);
        if (remaining > 0) {
            showCountdown(server, key, players, remaining, now);
            return;
        }

        if (RaidClock.markTimedOut(key)) {
            DungeonManager.LOGGER.info("[dungeonmanager] raid timeout {}: killing {} player(s)",
                    key.location(), players.size());
        }
        DamageSource source = timeoutSource(level);
        for (ServerPlayer player : players) {
            // D-058：到点是终局，观战等救的人也不给救，直接失救真死
            if (RaidDown.isDowned(player)) {
                RaidDown.fail(server, player, "timeout");
                continue;
            }
            // D-028：到点时正在读条撤离的人继续读，读完照常走
            if (RaidExtraction.isExtracting(player)) {
                continue;
            }
            if (!player.isDeadOrDying()) {
                // 实测记录：到点处死（在 hurt 之前记，等下 LivingDeathEvent 里会当成 died，靠 first-wins 保住 timeout）
                RaidStats.onEnd(player, key, "timeout", "timeout");
                // 不用 player.kill()：那个死亡提示是原版的「被杀死」，改成「迷失」
                player.hurt(source, Float.MAX_VALUE);
            }
        }
    }

    /** 到点致死用的伤害来源：类型还是 generic_kill（穿无敌/护甲），只有死亡提示换掉。 */
    static DamageSource timeoutSource(ServerLevel level) {
        Holder<DamageType> type = level.registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(DamageTypes.GENERIC_KILL);
        return new RaidTimeoutSource(type);
    }

    /** 这个伤害是不是「到点处死」那道（RaidDown 用它区分真死与可救的阵亡）。 */
    public static boolean isTimeoutSource(DamageSource source) {
        return source instanceof RaidTimeoutSource;
    }

    private static final class RaidTimeoutSource extends DamageSource {

        RaidTimeoutSource(Holder<DamageType> type) {
            super(type);
        }

        @Override
        public Component getLocalizedDeathMessage(LivingEntity entity) {
            return Component.translatable("death.dungeonmanager.raid_timeout", entity.getDisplayName());
        }
    }

    /**
     * 只在「出界那一刻」和「回到界内那一刻」各说一句。靠边界本身不挡人（D-033），
     * 所以这里纯提示，不改位置、不扣血。
     */
    private static void warnBoundary(ServerPlayer player) {
        double distance = RaidBoundary.distance(player);
        if (distance == Double.MAX_VALUE) {
            return;
        }
        boolean outside = distance < 0.0D;
        Boolean before = OUTSIDE.put(player, outside);
        if (before == null || before == outside) {
            return;
        }
        player.displayClientMessage(
                Component.translatable(outside
                                ? "gui.dungeonmanager.border_outside"
                                : "gui.dungeonmanager.border_back")
                        .withStyle(outside ? ChatFormatting.RED : ChatFormatting.GRAY),
                false);
    }

    /**
     * 界外扣血（D-033）：出去第一秒 1 点，之后每秒 +0.5，封顶 20——待得越久越疼，
     * 逼玩家赶紧回界内。回界就清零重算。
     */
    private static void damageOutside(ServerLevel level, ServerPlayer player) {
        // 舱体永远是安全区：摆位出错时至少不会一进副本就掉血
        if (RaidPod.contains(level.dimension(), player.position())) {
            OUTSIDE_SECONDS.remove(player);
            return;
        }
        double distance = RaidBoundary.distance(player);
        if (distance == Double.MAX_VALUE || distance >= 0.0D) {
            OUTSIDE_SECONDS.remove(player);
            return;
        }
        int seconds = OUTSIDE_SECONDS.merge(player, 1, Integer::sum);
        float damage = Math.min(BOUNDARY_BASE_DAMAGE + (seconds - 1) * BOUNDARY_DAMAGE_STEP,
                BOUNDARY_MAX_DAMAGE);
        player.hurt(boundarySource(level), damage);
        if (seconds % 5 == 0) {
            DungeonManager.LOGGER.info("[dungeonmanager] {} outside raid area for {} s, {} damage/s",
                    player.getName().getString(), seconds, String.format("%.1f", damage));
        }
    }

    /**
     * 时间安排（2026-12-14 用户定，猪村夜袭）：进本设成黄昏（{@code entryTime}），
     * 时间**照常往前走**，涨到 {@code holdTime}（午夜）就不许再走——一路压回午夜。
     *
     * <p>「允许稍微走一走，只要不被玩家感知到」因此这么实现：每秒检查一次，每次最多
     * 回退 20 tick（1 秒游戏时间），天空几乎没变化。玩家看到的是「天一直黑着」，
     * 而不是「天色被冻住」。</p>
     *
     * <p>不用 gamerule {@code doDaylightCycle=false}：GameRules 是主世界那一份共享的，
     * 关掉会把玩家正常世界的日夜循环一起停掉。</p>
     */
    private static void holdTime(ServerLevel level, ResourceKey<Level> key) {
        RaidSpec spec = RaidObjectives.specOf(key);
        if (spec == null || !spec.locksTime()) {
            return;
        }
        long t = Math.floorMod(level.getDayTime(), 24000L);
        if (t < spec.entryTime()) {
            // 被外部改早了（/time set day 之类）→ 拉回黄昏，别让局里天亮
            level.setDayTime(spec.entryTime());
            return;
        }
        if (t > spec.holdTime()) {
            level.setDayTime(spec.holdTime());
        }
    }

    /** 界外扣血的伤害来源：类型是 generic（护甲能减），死亡提示换成「被副本边界吞噬」。 */
    private static DamageSource boundarySource(ServerLevel level) {
        Holder<DamageType> type = level.registryAccess()
                .registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(DamageTypes.GENERIC);
        return new RaidBoundarySource(type);
    }

    private static final class RaidBoundarySource extends DamageSource {

        RaidBoundarySource(Holder<DamageType> type) {
            super(type);
        }

        @Override
        public Component getLocalizedDeathMessage(LivingEntity entity) {
            return Component.translatable("death.dungeonmanager.raid_boundary", entity.getDisplayName());
        }
    }

    /** 倒计时 + 撤离条件进度：打包给客户端，画在屏幕左侧竖排（RaidHudRenderer）。 */
    private static void showCountdown(MinecraftServer server, ResourceKey<Level> key, List<ServerPlayer> players,
            int remaining, int now) {
        RaidSpec spec = RaidObjectives.specOf(key);
        int mode;
        int seconds;
        boolean warning = false;
        if (spec != null && spec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
            // D-261：泰拉长线副本没有限时，但撤离舱要「待满三天」才开放（D-243）——
            // HUD 不写「不限时」，改成「N 分钟后撤离仓开放」／「撤离仓已开放」
            long left = TerrariaRun.REQUIRED_TICKS - TerrariaRun.of(server).ticksInside();
            mode = RaidHudPayload.MODE_POD;
            seconds = left <= 0 ? 0 : (int) ((left + CHECK_INTERVAL - 1) / CHECK_INTERVAL);
        } else if (remaining < 0) {
            // remaining < 0 = 不限时（D-051），客户端按 -1 显示「不限时」
            mode = RaidHudPayload.MODE_UNLIMITED;
            seconds = -1;
        } else {
            mode = RaidHudPayload.MODE_CLOCK;
            seconds = (remaining + CHECK_INTERVAL - 1) / CHECK_INTERVAL;
            warning = remaining <= RaidClock.warningTicks(key);
        }
        for (ServerPlayer player : players) {
            List<Component> lines = new ArrayList<>();
            if (spec != null) {
                for (RaidRequirement req : spec.requirements()) {
                    int have = RaidObjectives.progress(player, req);
                    net.minecraft.network.chat.MutableComponent line = req.describeComponent(have).copy();
                    // 村庄袭击副本（D-127）：袭击还没开打就显示开打倒计时（10 分钟），开了才显示「袭击结束 0/1」
                    if (req.kind() == RaidRequirement.Kind.RAID_ENDED && have < req.count()
                            && !RaidAssault.hasStarted(key)) {
                        int left = RaidAssault.secondsUntil(key, now);
                        line = left > 0
                                ? Component.translatable("gui.dungeonmanager.assault_countdown", mmss(left))
                                : Component.translatable("gui.dungeonmanager.assault_imminent");
                    }
                    lines.add(line.withStyle(have >= req.count() ? ChatFormatting.GREEN : ChatFormatting.GRAY));
                }
            }
            PacketDistributor.sendToPlayer(player, new RaidHudPayload(seconds, warning, mode, lines));
        }
    }

    /** 秒数 → 「M:SS」。 */
    private static String mmss(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    /** 铁傀儡够得着的距离（格）：这个范围内有活人才拉仇恨，不跨半张地图追。 */
    private static final double GOLEM_AGGRO_RANGE = 48.0;

    /**
     * 铁傀儡敌对玩家（D-085 / D-128）：副本维度里没有村庄声望这套逻辑，原版铁傀儡是中立。
     * 只对 pool.json 里 {@code hostileGolems=true} 的副本生效（修道院 / 旅商营地），
     * 其它副本（例如村庄袭击里的自然铁傀儡）不碰。
     * 每秒给够得着的铁傀儡钉一个最近的活人玩家当目标——{@code setTarget} 之后它每 tick 的
     * {@code updatePersistentAnger} 会把中立怪的仇恨目标记成该玩家（目标是在场玩家时仇恨计时
     * 不递减），失去目标后下一轮这里再补。观战/阵亡的队友不算目标。
     */
    private static void angerIronGolems(ServerLevel level, List<ServerPlayer> players) {
        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof IronGolem golem) || !golem.isAlive()) {
                continue;
            }
            // 签了村民守护协议的铁傀儡不拉仇恨（它得跟着主人，不能被改成敌对）
            if (com.mcpack.dungeonmanager.guardian.GuardianProtocol.isBound(golem)) {
                continue;
            }
            LivingEntity current = golem.getTarget();
            if (current instanceof ServerPlayer p && p.isAlive() && !p.isDeadOrDying() && !p.isSpectator()) {
                continue;
            }
            ServerPlayer nearest = null;
            double best = GOLEM_AGGRO_RANGE * GOLEM_AGGRO_RANGE;
            for (ServerPlayer p : players) {
                if (!p.isAlive() || p.isDeadOrDying() || p.isSpectator()) {
                    continue;
                }
                double d = p.distanceToSqr(golem);
                if (d <= best) {
                    best = d;
                    nearest = p;
                }
            }
            if (nearest == null) {
                continue;
            }
            golem.setPlayerCreated(false);
            golem.setPersistentAngerTarget(nearest.getUUID());
            golem.setRemainingPersistentAngerTime(1200);
            golem.setTarget(nearest);
        }
    }

    /** 服务器启动时清掉残留的空白计数。 */
    public static void reset() {
        OUTSIDE.clear();
        OUTSIDE_SECONDS.clear();
        RaidBoundary.reset();
        RaidAssault.reset();
        RaidKnight.reset();
        RaidMerchant.reset();
    }
}
