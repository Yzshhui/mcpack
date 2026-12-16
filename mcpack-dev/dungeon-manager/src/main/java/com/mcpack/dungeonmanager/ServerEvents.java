package com.mcpack.dungeonmanager;

import com.mcpack.dungeonmanager.dimension.IRaidServerAccessor;
import com.mcpack.dungeonmanager.dimension.RaidClock;
import com.mcpack.dungeonmanager.dimension.RaidDimensions;
import com.mcpack.dungeonmanager.dimension.RaidDown;
import com.mcpack.dungeonmanager.dimension.RaidExtraction;
import com.mcpack.dungeonmanager.dimension.RaidPair;
import com.mcpack.dungeonmanager.dimension.RaidPod;
import com.mcpack.dungeonmanager.dimension.RaidObjectives;
import com.mcpack.dungeonmanager.dimension.RaidPreparation;
import com.mcpack.dungeonmanager.dimension.RaidRequirement;
import com.mcpack.dungeonmanager.dimension.RaidSpec;
import com.mcpack.dungeonmanager.dimension.RaidStats;
import com.mcpack.dungeonmanager.dimension.RaidTimeoutHandler;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;

/**
 * 启动时清理上次残留的副本维度目录（D-016：退出/启动统一清理）。
 *
 * 正常情况下不落盘，这里只做兜底——崩过一次之后磁盘上可能留下 region。
 */
@EventBusSubscriber(modid = DungeonManager.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class ServerEvents {

    /** -Ddungeonmanager.probe=true 时，延迟若干 tick 跑一次 WDA 生成探测（WdaProbe）。 */
    private static int probeDelayTicks = -1;

    private ServerEvents() {
    }

    /** 调试用：世界加载后 5 秒跑一次结构生成探测。 */
    @SubscribeEvent
    public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        if (probeDelayTicks < 0) {
            return;
        }
        if (--probeDelayTicks > 0) {
            return;
        }
        probeDelayTicks = -1;
        String mode = System.getProperty("dungeonmanager.probe", "");
        if ("curation".equals(mode)) {
            com.mcpack.dungeonmanager.debug.WdaCurationProbe.run(event.getServer());
        } else if ("border".equals(mode)) {
            com.mcpack.dungeonmanager.debug.WdaBorderProbe.run(event.getServer());
        } else {
            com.mcpack.dungeonmanager.debug.WdaProbe.run(event.getServer());
        }
    }

    /** 调试/保底出口：/dungeon leave 把玩家送回主世界并拆掉副本维度。 */
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("dungeon")
                .then(leaveCommand())
                .then(testCommand())
                .then(statusCommand())
                .then(targetCommand()));
    }

    /**
     * {@code /dungeon target [结构]}：看 / 改终端 UI 上那条「调试通道」指向哪个副本（D-036）。
     * 改一次之后，终端点「调试通道」就直接进这一个，不用再敲命令。
     */
    private static LiteralArgumentBuilder<CommandSourceStack> targetCommand() {
        return Commands.literal("target")
                .executes(ctx -> {
                    ctx.getSource().sendSuccess(() -> Component.literal("[调试通道] 当前目标：")
                            .append(RaidSpec.byId(RaidSpec.debugTarget()).nameComponent()), false);
                    return 1;
                })
                .then(Commands.argument("structure", StringArgumentType.word())
                        .executes(ctx -> {
                            String id = ctx.getArgument("structure", String.class);
                            RaidSpec.setDebugTarget(id);
                            RaidSpec spec = RaidSpec.byId(id);
                            ctx.getSource().sendSuccess(() -> Component.literal("[调试通道] 已切到 ")
                                    .append(spec.nameComponent())
                                    .append(Component.literal("（限时 " + spec.durationText()
                                            + "，边界余量 " + spec.borderMargin() + "，条件 "
                                            + spec.requirements().size() + " 条）")), false);
                            DungeonManager.LOGGER.info("[dungeonmanager] debug target -> {} ({} reqs)",
                                    spec.id(), spec.requirements().size());
                            return 1;
                        }));
    }

    /** {@code /dungeon leave}：把玩家送回主世界并拆掉副本维度。 */
    private static LiteralArgumentBuilder<CommandSourceStack> leaveCommand() {
        return Commands.literal("leave").executes(ctx -> {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            MinecraftServer server = player.server;
            if (server == null || !RaidDimensions.isRaidDimension(player.level().dimension())) {
                return 0;
            }
            com.mcpack.dungeonmanager.dimension.RaidDimensionFactory.remove(server,
                    player.level().dimension());
            return 1;
        });
    }

    /**
     * {@code /dungeon test <结构> [秒] [边界余量]}（D-036 逐副本精调）：
     * 直接进指定的那一个副本，不随机、不走三档，用来逐个看内容和调参数。
     */
    private static LiteralArgumentBuilder<CommandSourceStack> testCommand() {
        return Commands.literal("test")
                .then(Commands.argument("structure", StringArgumentType.word())
                        .executes(ctx -> testRaid(ctx, ctx.getArgument("structure", String.class), -1, -1))
                        .then(Commands.argument("seconds", IntegerArgumentType.integer(10, 7200))
                                .executes(ctx -> testRaid(ctx, ctx.getArgument("structure", String.class),
                                        ctx.getArgument("seconds", Integer.class), -1))
                                .then(Commands.argument("margin", IntegerArgumentType.integer(0, 512))
                                        .executes(ctx -> testRaid(ctx,
                                                ctx.getArgument("structure", String.class),
                                                ctx.getArgument("seconds", Integer.class),
                                                ctx.getArgument("margin", Integer.class))))));
    }

    /** {@code /dungeon status}：看当前这一局的撤离条件进度。 */
    private static LiteralArgumentBuilder<CommandSourceStack> statusCommand() {
        return Commands.literal("status").executes(ctx -> {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            RaidSpec spec = RaidObjectives.specOf(player.level().dimension());
            if (spec == null || spec.requirements().isEmpty()) {
                player.displayClientMessage(Component.literal("[副本] 这一局没有撤离条件"), false);
                return 0;
            }
            player.displayClientMessage(Component.literal("[副本] ")
                    .append(spec.nameComponent())
                    .append(Component.literal(" · 限时 " + spec.durationText())), false);
            for (RaidRequirement req : spec.requirements()) {
                int have = RaidObjectives.progress(player, req);
                boolean ok = have >= req.count();
                player.displayClientMessage(
                        Component.literal(ok ? "  ✔ " : "  ✘ ").append(req.describeComponent(have)), false);
            }
            return 1;
        });
    }

    /** {@code /dungeon test} 的实现：指定结构开一局。 */
    private static int testRaid(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> ctx,
            String structureId, int seconds, int margin) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        ServerPlayer player = ctx.getSource().getPlayerOrException();
        MinecraftServer server = player.server;
        if (server == null) {
            return 0;
        }
        RaidSpec spec = RaidSpec.byId(structureId);
        if (seconds > 0) {
            spec = spec.withDuration(seconds * 20);
        }
        if (margin >= 0) {
            spec = spec.withBorderMargin(margin);
        }
        boolean ok = RaidPreparation.begin(server, player, spec);
        if (ok) {
            player.displayClientMessage(Component.literal("[副本测试] ")
                    .append(spec.nameComponent())
                    .append(Component.literal(" 准备中 · 限时 " + spec.durationText()
                            + " · 边界余量 " + spec.borderMargin())), false);
        } else {
            player.displayClientMessage(Component.literal("[副本测试] 已经在准备中，忽略"), false);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] /dungeon test {} by {} -> {} ({} ticks, margin {})",
                spec.id(), player.getName().getString(), ok, spec.durationTicks(), spec.borderMargin());
        return ok ? 1 : 0;
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        RaidDimensions.reset();
        RaidClock.reset();
        RaidTimeoutHandler.reset();
        RaidPod.reset();
        RaidExtraction.reset();
        RaidPreparation.reset();
        RaidObjectives.reset();
        RaidDown.reset();
        RaidPair.reset();
        RaidStats.reset();
        MinecraftServer server = event.getServer();
        com.mcpack.dungeonmanager.raid.RaidPoolLoader.load(server.getResourceManager());
        purgePersistedRaidLevels(server);

        String probeMode = System.getProperty("dungeonmanager.probe", "false");
        if (!probeMode.isEmpty() && !"false".equalsIgnoreCase(probeMode)) {
            probeDelayTicks = 100;
            DungeonManager.LOGGER.info("[wda-probe] armed (mode={}), running in 100 ticks", probeMode);
        }

        Path dimensionsDir = server.getWorldPath(LevelResource.ROOT).resolve("dimensions");
        Path raidDir = dimensionsDir.resolve(DungeonManager.MODID);
        if (!Files.exists(raidDir)) {
            return;
        }
        try {
            deleteRecursively(raidDir);
            DungeonManager.LOGGER.info("[dungeonmanager] cleaned leftover raid dimension folder {}", raidDir);
        } catch (IOException e) {
            DungeonManager.LOGGER.warn("[dungeonmanager] failed to clean leftover raid dimensions at {}", raidDir, e);
        }
    }

    /** 退出前把玩家送回主世界并拆掉所有副本维度，保证 level.dat 不残留维度注册表条目。 */
    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        MinecraftServer server = event.getServer();
        // 实测记录：关服时还没收尾的局按 abandoned 写掉，别丢在内存里
        RaidStats.flushAll("abandoned");
        purgePersistedRaidLevels(server);
    }

    /**
     * 撤离条件里的击杀计数（D-036）：只记玩家在副本维度里造成的击杀。
     */
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer killer)) {
            return;
        }
        RaidObjectives.onKill(killer, event.getEntity().getType());
    }

    /**
     * D-058：副本里阵亡 → 取消这次死亡、转观战等队友救（到点处死 / 没人能救的不拦）。
     */
    @SubscribeEvent
    public static void onPlayerDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        boolean downed = RaidDown.onDeath(player, event.getSource(), event);
        if (!downed && player.level() instanceof ServerLevel level
                && RaidDimensions.isRaidDimension(level.dimension())) {
            // 实测记录：副本里真死（单人局 / 没人能救 / 到点）→ died，带上伤害来源。
            // 到点处死在 hurt 之前已记成 timeout，RaidStats 是 first-wins，不会被这里覆盖
            RaidStats.onEnd(player, level.dimension(), "died", event.getSource().getMsgId());
        }
    }

    /**
     * D-058：空手右键队友 = 确认连结请求；潜行空手右键已连结的队友 = 解除。
     */
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (player.level().isClientSide()) {
            return;
        }
        if (!(event.getTarget() instanceof ServerPlayer target)) {
            return;
        }
        if (!player.getItemInHand(event.getHand()).isEmpty()) {
            return; // 手里拿着东西：走物品自己的逻辑（连结石在 PairLinkItem 里）
        }
        if (player.isShiftKeyDown()) {
            if (RaidPair.isLinked(player.getUUID(), target.getUUID())) {
                RaidPair.unlink(player);
                event.setCanceled(true);
            }
            return;
        }
        if (RaidPair.confirm(player, target)) {
            event.setCanceled(true);
        }
    }

    /** D-058：潜行右键方块 = 尝试救助 4 格内的阵亡队友。 */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (tryRescue(event)) {
            event.setCanceled(true);
        }
    }

    /** D-058：潜行右键空气 = 同上。 */
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (tryRescue(event)) {
            event.setCanceled(true);
        }
    }

    private static boolean tryRescue(PlayerInteractEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return false;
        }
        if (player.level().isClientSide()) {
            return false;
        }
        if (!player.isShiftKeyDown()) {
            return false;
        }
        if (!RaidDimensions.isRaidDimension(player.level().dimension())) {
            return false;
        }
        return RaidDown.tryStartRescue(player);
    }

    /**
     * 撤离舱不可破坏（D-027）：命中保护范围的破坏请求直接取消。
     */
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) {
            return;
        }
        ResourceKey<Level> key = player.level().dimension();
        if (!RaidDimensions.isRaidDimension(key) || !RaidPod.isProtected(key, event.getPos())
                || !RaidPod.isPodMaterial(event.getState())) {
            return;
        }
        event.setCanceled(true);
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.pod_protected"), true);
    }

    /**
     * 处理 level.dat 里持久化的 raid 维度：启动时（残留恢复）和退出时（防写入）都走这里。
     */
    private static void purgePersistedRaidLevels(MinecraftServer server) {
        List<ServerLevel> raidLevels = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            if (RaidDimensions.isRaidDimension(level.dimension())) {
                raidLevels.add(level);
            }
        }
        if (raidLevels.isEmpty()) {
            return;
        }
        ServerLevel overworld = server.overworld();
        for (ServerLevel raid : raidLevels) {
            if (overworld != null) {
                for (ServerPlayer player : List.copyOf(raid.players())) {
                    Vec3 spawn = Vec3.atCenterOf(overworld.getSharedSpawnPos());
                    player.teleportTo(overworld, spawn.x, spawn.y, spawn.z, 0.0F, 0.0F);
                }
            }
            ResourceKey<Level> key = raid.dimension();
            ((IRaidServerAccessor) server).dungeonmanager$removeRuntimeDimension(key);
            RaidDimensions.untrack(key);
            DungeonManager.LOGGER.info("[dungeonmanager] purged persisted raid level {}", key.location());
        }
    }

    private static void deleteRecursively(Path dir) throws IOException {
        try (Stream<Path> walk = Files.walk(dir)) {
            for (Path p : walk.sorted(Comparator.reverseOrder()).toList()) {
                Files.deleteIfExists(p);
            }
        }
    }
}
