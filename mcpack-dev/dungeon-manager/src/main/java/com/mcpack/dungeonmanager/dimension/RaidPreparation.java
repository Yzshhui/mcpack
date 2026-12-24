package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.net.RaidAnnouncePayload;
import com.mcpack.dungeonmanager.net.RaidWallPayload;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 进副本前的准备期（D-035，用户 2026-12-14 定）。D-058（2026-12-15）扩成多人：
 * 用连结石配对的两个玩家一起走同一套准备期（一次 locate、一个撤离舱、同一个倒计时）进同一局。
 *
 * <ol>
 *   <li><b>建维度</b>（同步，快的部分）</li>
 *   <li><b>locate</b>——一次 {@code findNearestMapStructure}</li>
 *   <li><b>摆位 + 搭舱体</b>（heightmap 要真生成区块，会卡一下）</li>
 *   <li><b>5 秒倒计时</b>，归零才传送</li>
 *   <li><b>进本后报幕</b>「副本档位 · 结构名」</li>
 * </ol>
 *
 * 全程只用一个 boss 栏当进度（双方挂在同一个条上），关掉终端界面、人走开都不影响。
 * 准备期任何一方死亡 / 掉线 = 这一局作废（不挂死亡事件，每 tick 看一眼），
 * 已建好的维度不即时拆，留给下次 {@code RaidDimensionFactory.create} 开头的清扫。
 */
public final class RaidPreparation {

    /** 预建完成后的倒计时：5 秒。按真实时间算，不按 tick（卡顿之后 tick 会补，秒数会被吞）。 */
    public static final long COUNTDOWN_MS = 5000L;

    /** locate 的搜索半径（区块）。实测这个参数不限制返回距离，给个常规值即可。 */
    private static final int SEARCH_RADIUS_CHUNKS = 32;

    /** 传送后等多久报幕：客户端还在下载地形，立刻发会白烧淡入时间。 */
    private static final int ANNOUNCE_DELAY_TICKS = 30;

    private enum Phase {
        /** locate 目标结构中。 */
        SEARCHING,
        /** 摆边界、下发淡墙数据。 */
        ASSEMBLING,
        /** 搭撤离舱（区块生成，几秒卡顿躲不掉）。 */
        BUILDING,
        /** 5 秒倒计时。 */
        COUNTDOWN,
        /** 已经传送，等人报幕。 */
        ANNOUNCING
    }

    private static final class Prep {
        /** 发起者的 UUID（只用来日志 / 去重）。 */
        final UUID leader;
        /** 这一局要进的人（发起者 + 连结的搭档）。 */
        final List<UUID> participants;
        /** 难度分档入口用（D-045）；{@code /dungeon test} 走指定副本时是 null。 */
        final RaidTier tier;
        /** 这一局的参数（限时 / 边界余量）；三档入口为 null 时用默认值。 */
        final RaidSpec spec;
        final ResourceKey<Structure> target;
        final ServerLevel raid;
        final ServerBossEvent bar;
        final long startedAt;

        Phase phase = Phase.SEARCHING;
        int nextTick;
        /** 倒计时起点（真实时间毫秒），不用 tick —— 卡顿后补 tick 会把 5 秒吞掉。 */
        long countdownStartMs;
        int lastSecond = -1;
        BlockPos structurePos;
        RaidPlacement.Result placement;
        Vec3 spawn;

        Prep(UUID leader, List<UUID> participants, RaidTier tier, RaidSpec spec,
                ResourceKey<Structure> target, ServerLevel raid, ServerBossEvent bar, long startedAt) {
            this.leader = leader;
            this.participants = participants;
            this.tier = tier;
            this.spec = spec;
            this.target = target;
            this.raid = raid;
            this.bar = bar;
            this.startedAt = startedAt;
        }
    }

    /** 每个参与者 UUID 都指向同一个 Prep（去重靠中的同一个对象）。 */
    private static final Map<UUID, Prep> PENDING = new ConcurrentHashMap<>();

    private RaidPreparation() {
    }

    /**
     * 点「开始探索」时调：建维度、挂 boss 栏、进准备队列。已经在准备中返回 false（防连点）。
     */
    public static boolean begin(MinecraftServer server, ServerPlayer player, RaidTier tier) {
        ServerLevel overworld = server.overworld();
        if (overworld == null) {
            return false;
        }
        // 难度档入口：本档里随机抽一个，参数就是抽中那个副本自己的（D-036 / D-045）
        RaidSpec spec = tier.pick(overworld.getRandom());
        if (spec == null) {
            // 这一档在池子里已经没有成员了（池子是数据包，难度改完档可能空掉）
            DungeonManager.LOGGER.warn("[dungeonmanager] difficulty tier {} has no dungeon in pool", tier.difficulty());
            player.displayClientMessage(Component.translatable("gui.dungeonmanager.prep_failed"), false);
            return false;
        }
        return begin(server, player, tier, spec, spec.structure());
    }

    /**
     * 指定副本开一局（D-036 逐副本精调）：{@code /dungeon test <结构>} 走这条，
     * 不随机、参数用 {@link RaidSpec} 里这一副本自己的值。
     */
    public static boolean begin(MinecraftServer server, ServerPlayer player, RaidSpec spec) {
        return begin(server, player, null, spec, spec.structure());
    }

    private static boolean begin(MinecraftServer server, ServerPlayer player, RaidTier tier,
            RaidSpec spec, ResourceKey<Structure> target) {
        UUID uuid = player.getUUID();
        if (PENDING.containsKey(uuid)) {
            DungeonManager.LOGGER.info("[dungeonmanager] {} already preparing, ignore",
                    player.getName().getString());
            return false;
        }
        ServerLevel overworld = server.overworld();
        if (overworld == null) {
            return false;
        }

        // D-058：连结的搭档一起进；搭档现在不可用就拦住，不默默单人开
        List<UUID> participants = new ArrayList<>();
        participants.add(uuid);
        UUID partnerId = RaidPair.partnerOf(uuid);
        if (partnerId != null) {
            ServerPlayer partner = server.getPlayerList().getPlayer(partnerId);
            if (partner == null) {
                blocked(player, "gui.dungeonmanager.pair_blocked_offline");
                return false;
            }
            if (PENDING.containsKey(partnerId)
                    || RaidDimensions.isRaidDimension(partner.level().dimension())
                    || !partner.isAlive() || partner.isDeadOrDying()
                    || partner.gameMode.getGameModeForPlayer() == GameType.SPECTATOR) {
                blocked(player, "gui.dungeonmanager.pair_blocked_busy");
                return false;
            }
            participants.add(partnerId);
        }

        long seed = overworld.getRandom().nextLong();

        long t0 = System.nanoTime();
        // D-045：按副本的维度地形族建（下界/末地建筑要用对应维度类型）
        // D-242：泰拉瑞亚长线副本的结构白名单 = confluence 命名空间全部结构（别家结构不进这一维）
        Set<ResourceKey<Structure>> curation = spec != null && spec.kind() == RaidSpec.DimensionKind.CONFLUENCE
                ? RaidCuration.allFromNamespace(server.registryAccess().registryOrThrow(
                        net.minecraft.core.registries.Registries.STRUCTURE), "confluence")
                : Set.of(target);
        ServerLevel raid = RaidDimensionFactory.create(server, seed, curation,
                spec != null ? spec.kind() : RaidSpec.DimensionKind.OVERWORLD,
                spec != null && spec.noVanillaMobs(),
                spec != null && spec.cityBackground());
        if (raid == null) {
            player.displayClientMessage(
                    Component.translatable("gui.dungeonmanager.prep_failed"), false);
            return false;
        }
        // 提前把这一局的 RaidSpec 绑到维度上：结构区块在准备期就生成，实体（霓虹界结构里的赛博骷髅 /
        // 世界观隔离判断）在 enter 之前就会 join 维度，等 enter 才 bind 会让隔离/识别逻辑把它当非霓虹副本。
        if (spec != null) {
            RaidObjectives.bind(player, raid.dimension(), spec);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] preparation started for {} ({}): dimension {} in {} ms",
                player.getName().getString(), target.location(), raid.dimension().location(),
                (System.nanoTime() - t0) / 1_000_000L);

        // 连结用掉了：这一局已经带上搭档
        if (participants.size() > 1) {
            RaidPair.clear(participants.get(0), participants.get(1));
        }

        // D-016：同时最多留 5 个副本维度，超了删最旧
        ResourceKey<Level> evicted = RaidDimensions.track(raid.dimension());
        if (evicted != null) {
            RaidDimensionFactory.remove(server, evicted);
        }

        ServerBossEvent bar = new ServerBossEvent(
                prepStatus(spec, "gui.dungeonmanager.preparing"),
                BossEvent.BossBarColor.BLUE,
                BossEvent.BossBarOverlay.PROGRESS);
        bar.setProgress(0.0F);
        for (UUID id : participants) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p != null) {
                bar.addPlayer(p);
            }
        }

        Prep prep = new Prep(uuid, participants, tier, spec, target, raid, bar, System.nanoTime());
        prep.nextTick = server.getTickCount();
        for (UUID id : participants) {
            PENDING.put(id, prep);
        }
        return true;
    }

    /**
     * 准备期 boss 栏状态文字。无结构副本（D-241 天境云野）没撤离舱可装 —— 统一显示「撤离舱部署失败」，
     * 倒计时那条带秒数。
     */
    private static Component prepStatus(RaidSpec spec, String key, Object... args) {
        if (spec != null && spec.wild()) {
            return args.length > 0
                    ? Component.translatable("gui.dungeonmanager.pod_deploy_failed_go", args)
                    : Component.translatable("gui.dungeonmanager.pod_deploy_failed");
        }
        return Component.translatable(key, args);
    }

    private static void blocked(ServerPlayer player, String langKey) {
        player.displayClientMessage(Component.translatable(langKey), false);
        DungeonManager.LOGGER.info("[dungeonmanager] {} blocked from starting a raid: {}",
                player.getName().getString(), langKey);
    }

    /** 每 tick 推进所有准备中的局（一个 Prep 可能挂在多个 UUID 下，按对象去重）。 */
    public static void tick(MinecraftServer server) {
        if (PENDING.isEmpty()) {
            return;
        }
        int now = server.getTickCount();
        Set<Prep> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (Prep prep : List.copyOf(PENDING.values())) {
            if (!seen.add(prep)) {
                continue;
            }
            List<ServerPlayer> players = new ArrayList<>();
            boolean allOnline = true;
            for (UUID id : prep.participants) {
                ServerPlayer p = server.getPlayerList().getPlayer(id);
                if (p == null) {
                    allOnline = false;
                    break;
                }
                players.add(p);
            }
            if (!allOnline) {
                abort(server, prep, "offline");
                continue;
            }
            // 准备期死亡 = 这一局作废（D-035）。不挂死亡事件，轮询就够——死亡屏要挂好几秒
            if (prep.phase != Phase.ANNOUNCING) {
                boolean dead = false;
                for (ServerPlayer p : players) {
                    if (p.isDeadOrDying()) {
                        dead = true;
                        break;
                    }
                }
                if (dead) {
                    abort(server, prep, "died during preparation");
                    continue;
                }
            }
            switch (prep.phase) {
                case SEARCHING -> searchStep(prep, now);
                case ASSEMBLING -> assemble(prep, players, now);
                case BUILDING -> build(server, prep, now);
                case COUNTDOWN -> countdownStep(server, prep, players, now);
                case ANNOUNCING -> announce(prep, players, now);
                default -> {
                }
            }
        }
    }

    /** 只在这个维度正在准备时返回 true——清扫时要跳过它（准备期维度里没人，别被当空维度拆了）。 */
    public static boolean isPending(ResourceKey<Level> key) {
        for (Prep prep : PENDING.values()) {
            if (prep.raid.dimension().equals(key)) {
                return true;
            }
        }
        return false;
    }

    // ---- 阶段 1：locate 目标结构 ----

    private static void searchStep(Prep prep, int now) {
        if (now < prep.nextTick) {
            return;
        }
        prep.bar.setProgress(0.35F);
        if (prep.spec != null && prep.spec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
            // 泰拉瑞亚长线副本（D-242）：不找结构，舱体落点见 build（第一次现找，之后沿用存档里的）
            prep.structurePos = null;
            prep.phase = Phase.ASSEMBLING;
            prep.nextTick = now;
            return;
        }
        if (prep.spec != null && prep.spec.wild()) {
            // 无结构副本（D-241 天境采集）：没有要找的结构，直接进摆位
            prep.structurePos = null;
            prep.phase = Phase.ASSEMBLING;
            prep.nextTick = now;
            return;
        }
        // 一次到位。实测（2026-12-14）：findNearestMapStructure 的 radius 参数**不限制返回距离**
        // —— 传 4 也拿到了 183 区块外的结构，所以拆成 8 次小搜索只是重复扫同一片，纯浪费
        prep.structurePos = RaidPlacement.locateOnce(prep.raid, prep.target, SEARCH_RADIUS_CHUNKS);
        prep.phase = Phase.ASSEMBLING;
        prep.nextTick = now;
    }

    // ---- 阶段 2：摆边界（快，一 tick 内完成） ----

    private static void assemble(Prep prep, List<ServerPlayer> players, int now) {
        if (now < prep.nextTick) {
            return;
        }
        prep.bar.setName(prepStatus(prep.spec, "gui.dungeonmanager.preparing_assembly"));
        prep.bar.setProgress(0.65F);
        if (prep.spec != null && prep.spec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
            // 长线副本不设边界（D-242：不是每局一拆的图，跑多远都行）
            RaidBoundary.forget(prep.raid.dimension());
            RaidWallPayload clear = RaidWallPayload.clear();
            for (ServerPlayer p : players) {
                PacketDistributor.sendToPlayer(p, clear);
            }
            prep.placement = new RaidPlacement.Result(0, 0, 0, 0, BlockPos.ZERO, 0, false, null);
            prep.phase = Phase.BUILDING;
            prep.nextTick = now + 2;
            return;
        }
        int margin = prep.spec != null ? prep.spec.borderMargin() : RaidSpec.DEFAULT_BORDER_MARGIN;
        boolean floating = prep.spec != null && prep.spec.kind() == RaidSpec.DimensionKind.AETHER;
        if (prep.spec != null && prep.spec.wild()) {
            // 无结构副本：原点附近找岛面摆舱，边界用固定大圈（D-241）
            prep.placement = RaidPlacement.placeWild(prep.raid, RaidPlacement.WILD_BORDER_SIZE);
        } else {
            prep.placement = RaidPlacement.placeAt(prep.raid, prep.target, prep.structurePos, margin, floating);
        }
        // 边界数据下发：客户端靠近时才画那层淡墙（D-033）
        RaidWallPayload wall = new RaidWallPayload(
                prep.placement.areaX(), prep.placement.areaZ(), prep.placement.borderSize() / 2);
        for (ServerPlayer p : players) {
            PacketDistributor.sendToPlayer(p, wall);
        }
        prep.phase = Phase.BUILDING;
        // 隔两 tick 再搭舱：先让客户端把 boss 栏文字刷出来，别整段冻结
        prep.nextTick = now + 2;
    }

    // ---- 阶段 3：搭撤离舱（区块生成 + 一千多个方块，几秒卡顿躲不掉） ----

    private static void build(MinecraftServer server, Prep prep, int now) {
        if (now < prep.nextTick) {
            return;
        }
        if (prep.spec != null && prep.spec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
            // D-242 / D-243：长线副本的舱体第一次现找地表落点、之后沿用存档里的那一个
            TerrariaRun.Data run = TerrariaRun.of(server);
            boolean reused = run.hasSpawn();
            if (reused) {
                prep.spawn = run.spawn();
            } else {
                // D-258：首次落点要先找一块平地（9×9 高差 ≤1、实心地面、上方够空），别把舱塞在山坡/树上
                prep.placement = RaidPlacement.placeTerraria(prep.raid, RaidPlacement.WILD_BORDER_SIZE);
                RaidBoundary.forget(prep.raid.dimension());
                prep.spawn = RaidPod.build(prep.raid, prep.placement.podX(), prep.placement.podZ(),
                        prep.placement.podY());
                BlockPos podPos = BlockPos.containing(prep.spawn);
                prep.raid.setChunkForced(podPos.getX() >> 4, podPos.getZ() >> 4, true);
                run.setSpawn(prep.spawn);
            }
            DungeonManager.LOGGER.info("[dungeonmanager] terraria pod spawn {} (reused {})", prep.spawn, reused);
            prep.bar.setProgress(1.0F);
            prep.bar.setName(prepStatus(prep.spec, "gui.dungeonmanager.pod_ready"));
            prep.phase = Phase.COUNTDOWN;
            prep.countdownStartMs = System.currentTimeMillis();
            prep.lastSecond = -1;
            prep.nextTick = now;
            return;
        }
        long t0 = System.nanoTime();
        prep.spawn = RaidPod.build(prep.raid, prep.placement.podX(), prep.placement.podZ(), prep.placement.podY());
        // 入口辅助（2026-12-20）：结构和舱体都已生成后，给埋地结构修可见入口、给水淹入口排干密封
        RaidEntranceAid.apply(prep.raid, prep.placement, prep.target, prep.spec);
        // 入口 / 医生周围清树（2026-12-22）：CityWorld 野地按原版群系长树，糊住竖井入口和义体医生；
        // 只清这两处半径 14 格内的原木/树叶，其它地貌不动。必须在 cyber decor 之前（医生找落点前）
        RaidOvergrowth.apply(prep.raid, prep.placement, prep.target, prep.spec);
        // 霓虹界装饰替换（2026-12-20）：书架→机柜、箱子→赛博储物箱（保留战利品）、酿造台→赛博机壳
        RaidCyberDecor.apply(prep.raid, prep.placement, prep.target, prep.spec);
        // 第三章城市搜刮（2026-12-21）：撤离舱周边城市区域的 CityWorld 容器/箱子/书架换外观（保留战利品）+ 线人 NPC
        RaidCyberDecor.applyCity(prep.raid, prep.placement, prep.target, prep.spec);
        // D-222：结构里摆好位置却没填怪的刷怪笼，按副本主题填上；空笼不够就在结构内部补放
        RaidSpawnerFill.apply(prep.raid, prep.placement, prep.target, prep.spec);
        DungeonManager.LOGGER.info("[dungeonmanager] preparation built {} in {} ms (pod {}, spawn {})",
                prep.raid.dimension().location(), (System.nanoTime() - t0) / 1_000_000L,
                prep.placement.found() ? prep.placement.structurePos().toShortString() : "origin",
                prep.spawn);
        // 自检：搭完立刻读回出生点脚下方块。读回是空气说明 setBlock 没落到这一局玩家会进的
        // 那个 level 上（实测 2026-12-14：地形正常但舱体整片不存在，写方块只花了 224ms，
        // 比正常慢速的 1500ms 快一个数量级，像是被整片跳过）
        BlockPos floorPos = BlockPos.containing(prep.spawn.x, prep.spawn.y - 1.0D, prep.spawn.z);
        BlockState got = prep.raid.getBlockState(floorPos);
        DungeonManager.LOGGER.info("[dungeonmanager] pod self-check at {}: {} (level {}, players {})",
                floorPos, got, prep.raid.dimension().location(), prep.raid.players().size());
        if (got.isAir()) {
            prep.raid.setBlockAndUpdate(floorPos, net.minecraft.world.level.block.Blocks.SMOOTH_STONE.defaultBlockState());
            DungeonManager.LOGGER.warn("[dungeonmanager] pod self-check was air, rewrote floor -> {}",
                    prep.raid.getBlockState(floorPos));
        }
        prep.bar.setProgress(1.0F);
        // 舱体搭完 = 准备结束，别再退回「检索目标中」（玩家会以为卡住了）
        prep.bar.setName(prepStatus(prep.spec, "gui.dungeonmanager.pod_ready"));
        // 准备期这个区块没有玩家 ticket，区块一卸载，地形会重新生成把舱体盖回去
        // （实测 2026-12-14：出生点脚下从 smooth_stone 变成 oak_leaves，玩家落进树叶里看不到舱）。
        // 强制加载到传送那一刻，进本后玩家自己的 ticket 接上再放开。
        BlockPos podCenter = BlockPos.containing(prep.spawn);
        prep.raid.setChunkForced(podCenter.getX() >> 4, podCenter.getZ() >> 4, true);
        prep.phase = Phase.COUNTDOWN;
        prep.countdownStartMs = System.currentTimeMillis();
        prep.lastSecond = -1;
        prep.nextTick = now;
    }

    // ---- 阶段 4：5 秒倒计时（按真实时间算，卡顿补 tick 也不会被吞） ----

    private static void countdownStep(MinecraftServer server, Prep prep, List<ServerPlayer> players, int now) {
        if (now < prep.nextTick) {
            return;
        }
        long leftMs = COUNTDOWN_MS - (System.currentTimeMillis() - prep.countdownStartMs);
        int seconds = (int) Math.max(1, (leftMs + 999L) / 1000L);
        if (seconds != prep.lastSecond) {
            prep.lastSecond = seconds;
            prep.bar.setProgress(1.0F - Math.max(0.0F, (float) leftMs / COUNTDOWN_MS));
            // 倒计时写进 boss 栏自己的名字里（原来单独发 actionbar，条在屏幕上、字在屏幕下，分太开）
            prep.bar.setName(prepStatus(prep.spec, "gui.dungeonmanager.preparing_go", seconds));
        }
        prep.nextTick = now + 2;
        if (leftMs <= 0) {
            enter(server, prep, players, now);
        }
    }

    // ---- 阶段 4：传送 ----

    /** 补刷铁傀儡的落点半径（格）：绕撤离舱一圈、避开舱体本身。 */
    private static final double EXTRA_GOLEM_MIN_RADIUS = 10.0;
    private static final double EXTRA_GOLEM_MAX_RADIUS = 15.0;

    /**
     * D-087：进本时在撤离舱周围补刷 N 只敌对铁傀儡（数量来自 pool.json 的 {@code extraGolems}）。
     * 仇恨由 {@code RaidTimeoutHandler.angerIronGolems} 每秒拉给最近的活人玩家。
     * 落点按角度均分绕舱一圈（带点随机抖动），高度取 WORLD_SURFACE 高度图；刷不出来的跳过并计数。
     */
    private static int spawnExtraGolems(ServerLevel raid, Vec3 center, int count) {
        int spawned = 0;
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 * i) / count + (raid.random.nextDouble() - 0.5) * 0.4;
            double r = EXTRA_GOLEM_MIN_RADIUS
                    + raid.random.nextDouble() * (EXTRA_GOLEM_MAX_RADIUS - EXTRA_GOLEM_MIN_RADIUS);
            int x = (int) Math.floor(center.x + Math.cos(angle) * r);
            int z = (int) Math.floor(center.z + Math.sin(angle) * r);
            raid.getChunk(x >> 4, z >> 4);
            int y = raid.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
            IronGolem golem = EntityType.IRON_GOLEM.create(raid);
            if (golem == null) {
                continue;
            }
            golem.moveTo(x + 0.5D, y, z + 0.5D, raid.random.nextFloat() * 360.0F, 0.0F);
            golem.setPlayerCreated(false);
            golem.setPersistenceRequired();
            if (raid.addFreshEntity(golem)) {
                spawned++;
            }
        }
        return spawned;
    }

    private static void enter(MinecraftServer server, Prep prep, List<ServerPlayer> players, int now) {
        for (ServerPlayer p : players) {
            if (!p.isAlive() || p.isDeadOrDying()) {
                abort(server, prep, "died at go");
                return;
            }
            if (RaidDimensions.isRaidDimension(p.level().dimension())) {
                abort(server, prep, "already inside another raid");
                return;
            }
        }
        ServerLevel raid = server.getLevel(prep.raid.dimension());
        if (raid == null) {
            abort(server, prep, "dimension gone");
            return;
        }
        // 传送前再确认舱体还在（实测 2026-12-14）：准备期这个区块没有玩家 ticket，
        // 副本维度又不落盘，区块被卸载重建后舱体整片消失，而地形按种子重生成还在
        // —— 表现就是「地形正常、结构正常、就是没有撤离舱」。
        // 丢了就在这一刻补搭：玩家一进来就有 ticket，之后不会再丢。
        BlockPos footPos = BlockPos.containing(prep.spawn.x, prep.spawn.y - 1.0D, prep.spawn.z);
        BlockState foot = raid.getBlockState(footPos);
        // 判定不能只查 air：实测（2026-12-14）舱体被地形盖回去时，脚下是 oak_leaves 不是空气，
        // 旧判定放过 → 玩家落进树叶里，一个舱体都看不到。改成「不是我自己的方块就重搭」。
        // D-243：泰拉瑞亚长线副本落盘，舱体不丢也不重搭（落点坐标就存在舱里）
        if (prep.spec != null && prep.spec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
            DungeonManager.LOGGER.info("[dungeonmanager] terraria pod check skipped ({} at {})", foot, footPos);
        } else if (!RaidPod.isPodMaterial(foot)) {
            DungeonManager.LOGGER.warn("[dungeonmanager] pod missing before teleport ({} at {}), rebuilding",
                    foot, footPos);
            prep.spawn = RaidPod.build(raid, prep.placement.podX(), prep.placement.podZ(), prep.placement.podY());
        } else {
            DungeonManager.LOGGER.info("[dungeonmanager] pod intact before teleport ({} at {})", foot, footPos);
        }
        for (ServerPlayer p : players) {
            p.teleportTo(raid, prep.spawn.x, prep.spawn.y, prep.spawn.z, p.getYRot(), p.getXRot());
            // 手动补一次区块票据：运行时新建的维度里 DistanceManager 没登记，区块不 tick
            raid.getChunkSource().move(p);
        }
        // 放开准备期挂的强制加载（玩家自己的 ticket 已经接上了）
        BlockPos podCenter = BlockPos.containing(prep.spawn);
        raid.setChunkForced(podCenter.getX() >> 4, podCenter.getZ() >> 4, false);
        RaidEntranceAid.release(raid);
        // 清过树的区块也放开
        RaidOvergrowth.release(raid);
        // 装饰改动过的区块也放开（玩家自己的 ticket 已接上）
        RaidCyberDecor.release(raid);
        // 刷怪笼填过 / 补放过的区块也放开
        RaidSpawnerFill.release(raid);
        // 藏身处引导 NPC 所在的区块也放开
        HideoutNetrunner.release(raid);
        // 第三章线人 NPC 所在的区块也放开
        CityInformant.release(raid);
        // D-035：限时的钟从玩家真正进来那一刻起算，准备期不烧
        // D-036：时长是每副本参数
        int duration = prep.spec != null ? prep.spec.durationTicks() : RaidClock.DURATION_TICKS;
        RaidClock.begin(raid.dimension(), now, duration);
        // D-036：把这一局的撤离条件绑到维度上，撤离时按它校验
        RaidSpec activeSpec = prep.spec != null ? prep.spec
                : RaidSpec.byId(prep.target.location().getPath());
        for (ServerPlayer p : players) {
            RaidObjectives.bind(p, raid.dimension(), activeSpec);
            // 每局实测记录（用户 2026-12-16 定）：入场背包快照 + 开一局统计
            RaidStats.onEnter(p, raid.dimension(), activeSpec);
            // D-242：泰拉瑞亚长线副本记下这次带入的价值，撤离时算（带出 − 带入）× 10% 手续费
            if (activeSpec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
                TerrariaFee.snapshotEntry(p);
            }
        }
        // D-261：泰拉长线维度进来时把汇流的向导叫到玩家旁边（汇流自己只在登录时放向导、且只认主世界维度）
        if (activeSpec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
            for (ServerPlayer p : players) {
                TerrariaGuide.trySpawn(p);
            }
        }
        // D-087：进本补刷敌对铁傀儡（旅商营地这种没怪的富营地靠它加压力），仇恨靠 RaidTimeoutHandler.angerIronGolems
        if (activeSpec.extraGolems() > 0) {
            int spawned = spawnExtraGolems(raid, prep.spawn, activeSpec.extraGolems());
            DungeonManager.LOGGER.info("[dungeonmanager] spawned {} extra iron golem(s) for {} around pod {}",
                    spawned, activeSpec.id(), prep.spawn);
        }
        // 霓虹界：撤离条件里 KILL 的 mod 怪在结构外接盒里补刷到「数量 + 缓冲」（jigsaw 随机拼不到的靠它）
        int supplement = RaidSupplement.spawnFor(raid, activeSpec, prep.placement);
        if (supplement > 0) {
            DungeonManager.LOGGER.info("[dungeonmanager] spawned {} supplement mob(s) for {}",
                    supplement, activeSpec.id());
        }
        // D-114 / D-127：村庄袭击副本——军械商放在村子中心（钢锭换 Epic Knights 装备），
        // 撤离舱里放个骑士交代一句，10 分钟后袭击才开打
        if (RaidAssault.hasAssault(activeSpec)) {
            RaidMerchant.spawn(raid, prep.placement.areaX(), prep.placement.areaZ());
            int cx = prep.placement.areaX();
            int cz = prep.placement.areaZ();
            RaidAssault.arm(raid.dimension(),
                    new BlockPos(cx, raid.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, cx, cz), cz), now);
            if (!players.isEmpty()) {
                RaidKnight.spawn(raid, players.get(0));
            }
        }
        // 时间安排（2026-12-14 用户定）：进本先设成黄昏，之后时间正常往前走，涨到午夜钉住
        if (activeSpec.locksTime()) {
            raid.setDayTime(activeSpec.entryTime());
            DungeonManager.LOGGER.info("[dungeonmanager] time set to {} tick (hold at {}) for {}",
                    activeSpec.entryTime(), activeSpec.holdTime(), raid.dimension().location());
        }
        for (ServerPlayer p : players) {
            DungeonManager.LOGGER.info("[dungeonmanager] {} entered {} ({} / {}) at pod {}, clock started ({} ticks)",
                    p.getName().getString(), raid.dimension().location(),
                    prep.tier != null ? prep.tier.translationKey() : prep.spec.displayName(),
                    prep.target.location(), prep.spawn, duration);
        }
        // D-241 无结构副本（天境云野）：进本时把「撤离舱部署失败、跳下空岛离开」念一遍
        if (activeSpec.wild()) {
            for (ServerPlayer p : players) {
                p.displayClientMessage(Component.translatable("gui.dungeonmanager.pod_dead"), false);
            }
        }

        prep.bar.removeAllPlayers();
        prep.phase = Phase.ANNOUNCING;
        prep.nextTick = now + ANNOUNCE_DELAY_TICKS;
    }

    // ---- 阶段 5：报幕 ----

    /** 报幕淡入 / 停留 / 淡出（tick，50ms 一个）。原版 title 是 10/70/20，这里停得更久。 */
    private static final int ANNOUNCE_FADE_IN_TICKS = 10;
    private static final int ANNOUNCE_STAY_TICKS = 120;
    private static final int ANNOUNCE_FADE_OUT_TICKS = 20;

    private static void announce(Prep prep, List<ServerPlayer> players, int now) {
        if (now < prep.nextTick) {
            return;
        }
        for (UUID id : prep.participants) {
            PENDING.remove(id, prep);
        }
        // 报幕用 mod 自己的中文译名（gui.dungeonmanager.raid.<id>）；没有 spec 时才回退结构名
        Component raidName = prep.spec != null ? prep.spec.nameComponent() : structureName(prep.target);
        Component main = prep.tier != null
                ? Component.translatable(prep.tier.translationKey())
                        .append(Component.literal(" · "))
                        .append(raidName)
                : raidName;
        Component sub;
        if (prep.spec != null && prep.spec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
            // D-258：泰拉长线维度没有「击杀最终 boss 撤离」这一说 —— 待满三天才放行，出门抽一成（D-242/D-243）
            sub = Component.translatable("gui.dungeonmanager.arrived_hint_terraria");
        } else if (prep.spec != null && !prep.spec.hasTimeLimit()) {
            sub = Component.translatable("gui.dungeonmanager.arrived_hint_untimed");
        } else {
            sub = Component.translatable("gui.dungeonmanager.arrived_hint", durationText(prep));
        }
        // 不走原版 title 包（字固定 4 倍大、改不了）：发自己的包，客户端按 1.8 倍画、时长由这里定
        RaidAnnouncePayload payload = new RaidAnnouncePayload(main, sub,
                ANNOUNCE_FADE_IN_TICKS, ANNOUNCE_STAY_TICKS, ANNOUNCE_FADE_OUT_TICKS);
        for (ServerPlayer p : players) {
            PacketDistributor.sendToPlayer(p, payload);
            DungeonManager.LOGGER.info("[dungeonmanager] announced {} to {}",
                    main.getString(), p.getName().getString());
        }
    }

    private static void abort(MinecraftServer server, Prep prep, String reason) {
        boolean removed = false;
        for (UUID id : prep.participants) {
            if (PENDING.remove(id, prep)) {
                removed = true;
            }
        }
        if (!removed) {
            return;
        }
        prep.bar.removeAllPlayers();
        for (UUID id : prep.participants) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p != null) {
                p.displayClientMessage(
                        Component.translatable("gui.dungeonmanager.prep_aborted"), false);
            }
        }
        // 维度不即时拆（D-035）：没人就空着，等下次 create 开头的清扫
        DungeonManager.LOGGER.info("[dungeonmanager] preparation for {} aborted ({}), dimension {} left for cleanup",
                prep.participants, reason, prep.raid.dimension().location());
    }

    /** 结构显示名：优先吃 mod 自带的 lang（WDA 若提供就显示原名），没有就把资源名美化。 */
    private static Component structureName(ResourceKey<Structure> target) {
        String path = target.location().getPath();
        String pretty = Arrays.stream(path.split("_"))
                .filter(part -> !part.isEmpty())
                .map(part -> Character.toUpperCase(part.charAt(0)) + part.substring(1))
                .collect(Collectors.joining(" "));
        return Component.translatableWithFallback(
                "structure." + target.location().getNamespace() + "." + path, pretty);
    }

    /** 报幕副标题里的限时，形如「30:00」；不限时返回「不限时」。 */
    private static String durationText(Prep prep) {
        if (prep.spec != null) {
            return prep.spec.durationText();
        }
        int seconds = RaidClock.DURATION_TICKS / 20;
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    public static void reset() {
        for (Prep prep : PENDING.values()) {
            prep.bar.removeAllPlayers();
        }
        PENDING.clear();
    }
}
