package com.mcpack.dungeonmanager;

import com.mcpack.dungeonmanager.dimension.IRaidServerAccessor;
import com.mcpack.dungeonmanager.dimension.RaidClock;
import com.mcpack.dungeonmanager.dimension.RaidEpicGear;
import com.mcpack.dungeonmanager.dimension.RaidMerchant;
import com.mcpack.dungeonmanager.dimension.RaidCyberDecor;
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
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerRespawnPositionEvent;
import net.neoforged.neoforge.event.entity.player.PlayerSetSpawnEvent;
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

    /** D-148：已经记过「平原村庄禁史莱姆」日志的维度（每维度只记一条）。 */
    private static final java.util.Set<ResourceKey<Level>> SLIME_GUARD_LOGGED = ConcurrentHashMap.newKeySet();

    /** noVanillaMobs 兜底拦截：已经记过日志的维度（每维度只记一条）。 */
    private static final java.util.Set<ResourceKey<Level>> NO_VANILLA_GUARD_LOGGED = ConcurrentHashMap.newKeySet();

    private ServerEvents() {
    }

    /** 调试用：世界加载后 5 秒跑一次结构生成探测。 */
    @SubscribeEvent
    public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        // 能力核心同步（D-129）：每 10 tick 一次，激活的能力变了才发包
        com.mcpack.dungeonmanager.worldrule.AbilityCore.tick(event.getServer());
        // 村民的守护协议：绑定的铁傀儡跟随主人 + 残血吃铁锭修复
        com.mcpack.dungeonmanager.guardian.GuardianProtocol.tick(event.getServer());
        tickRipperPending(event.getServer());
        // 第三章通缉追踪：actionbar / 热值衰减 / 追兵（只对 cyber_data_center 副本维度生效）
        com.mcpack.dungeonmanager.dimension.CityHeat.tick(event.getServer());
        if (probeDelayTicks < 0) {
            return;
        }
        if (--probeDelayTicks > 0) {
            return;
        }
        probeDelayTicks = -1;
        String mode = System.getProperty("dungeonmanager.probe", "");
        if ("isolation".equals(mode)) {
            com.mcpack.dungeonmanager.debug.IsolationProbe.run(event.getServer());
        } else if ("curation".equals(mode)) {
            com.mcpack.dungeonmanager.debug.WdaCurationProbe.run(event.getServer());
        } else if ("border".equals(mode)) {
            com.mcpack.dungeonmanager.debug.WdaBorderProbe.run(event.getServer());
        } else if ("confluencegate".equals(mode)) {
            com.mcpack.dungeonmanager.debug.ConfluenceGateProbe.run(event.getServer());
        } else {
            com.mcpack.dungeonmanager.debug.WdaProbe.run(event.getServer());
        }
        // D-256：泰拉瑞亚地下/洞穴层密度探针（terrariagen）——进维度 150 tick 后跑一次
        tickTerrariaGenProbe(event.getServer());
    }

    /** 泰拉瑞亚密度探针：玩家在泰拉维度里待满 150 tick 才采样（等落点周边区块生成完）。 */
    private static boolean terrariaGenDone = false;

    private static int terrariaGenWait = 0;

    private static void tickTerrariaGenProbe(MinecraftServer server) {
        if (terrariaGenDone || !"terrariagen".equals(System.getProperty("dungeonmanager.probe", ""))) {
            return;
        }
        ServerLevel terraria = server.getLevel(com.mcpack.dungeonmanager.dimension.RaidDimensions.terrariaKey());
        if (terraria == null) {
            return;
        }
        boolean inside = server.getPlayerList().getPlayers().stream()
                .anyMatch(p -> p.level() == terraria);
        if (!inside) {
            terrariaGenWait = 0;
            return;
        }
        if (terrariaGenWait == 0) {
            DungeonManager.LOGGER.info("[terraria-gen] armed, sampling in 150 ticks");
        }
        if (++terrariaGenWait >= 150) {
            terrariaGenDone = true;
            com.mcpack.dungeonmanager.debug.TerrariaUndergroundProbe.run(server);
        }
    }

    /** 调试/保底出口：/dungeon leave 把玩家送回主世界并拆掉副本维度。 */
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("dungeon")
                .then(leaveCommand())
                .then(testCommand())
                .then(statusCommand())
                .then(targetCommand())
                .then(addTimeCommand())
                .then(gearCheckCommand()));
    }

    /**
     * {@code /dungeon addtime <分钟>}：给当前这一局副本的倒计时临时加时间。
     * 只改内存里这一局的时钟（RaidClock），不动 pool.json / 配置；维度一拆或重启就失效。
     */
    private static LiteralArgumentBuilder<CommandSourceStack> addTimeCommand() {
        return Commands.literal("addtime")
                .then(Commands.argument("minutes", FloatArgumentType.floatArg(0.1F, 600.0F))
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            ResourceKey<Level> key = player.level().dimension();
                            if (!RaidDimensions.isRaidDimension(key)) {
                                player.displayClientMessage(Component.literal("[副本] 不在副本里，没有倒计时可加"), false);
                                return 0;
                            }
                            float minutes = ctx.getArgument("minutes", Float.class);
                            int seconds = Math.round(minutes * 60.0F);
                            int now = player.server.getTickCount();
                            int left = RaidClock.addTime(key, now, seconds * 20);
                            if (left < 0) {
                                player.displayClientMessage(Component.literal("[副本] 这一局不限时，没有倒计时可加"), false);
                                return 0;
                            }
                            String remain = String.format("%d:%02d", (left / 20) / 60, (left / 20) % 60);
                            String minutesText = minutes == Math.round(minutes)
                                    ? String.valueOf(Math.round(minutes)) : String.valueOf(minutes);
                            Component msg = Component.literal("[副本] 加时 " + minutesText + " 分钟，剩余 " + remain);
                            for (ServerPlayer p : player.serverLevel().players()) {
                                p.displayClientMessage(msg, false);
                            }
                            DungeonManager.LOGGER.info("[dungeonmanager] addtime {} +{} min by {} (remaining {})",
                                    key.location(), minutesText, player.getName().getString(), remain);
                            return 1;
                        }));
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

    /**
     * {@code /dungeon gearchk}（D-242 调试）：打一行天境装备出境削弱的当前状态给 quickplay 实测看——
     * 主手工具挖 oak_log 的 getDestroySpeed（走 BreakSpeed 事件 → 我们的钩子）、规则之钥是否生效、当前维度是不是天境。
     */
    private static LiteralArgumentBuilder<CommandSourceStack> gearCheckCommand() {
        return Commands.literal("gearchk").executes(ctx -> {
            ServerPlayer player = ctx.getSource().getPlayerOrException();
            net.minecraft.world.level.block.state.BlockState state =
                    net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
            float speed = player.getDestroySpeed(state);
            boolean aetherDim = com.mcpack.dungeonmanager.worldrule.AetherGearRule.isAetherDimension(player.level());
            boolean rule = com.mcpack.dungeonmanager.worldrule.AetherGearRule.ruleActive(player);
            boolean gear = com.mcpack.dungeonmanager.worldrule.AetherGearRule.isAetherGear(player.getMainHandItem());
            DungeonManager.LOGGER.info("[aether-gear] gearchk dim={} aetherDim={} rule={} gear={} mainhand={} "
                    + "destroySpeed(stone)={}", player.level().dimension().location(), aetherDim, rule, gear,
                    player.getMainHandItem(), speed);
            return 1;
        });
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
        com.mcpack.dungeonmanager.dimension.TerrariaFee.reset();
        RaidPreparation.reset();
        RaidObjectives.reset();
        com.mcpack.dungeonmanager.dimension.RaidCyberDecor.reset();
        com.mcpack.dungeonmanager.dimension.RaidOvergrowth.reset();
        com.mcpack.dungeonmanager.dimension.CityHeat.reset();
        RaidDown.reset();
        RaidPair.reset();
        RaidStats.reset();
        com.mcpack.dungeonmanager.guardian.GuardianProtocol.reset();
        MinecraftServer server = event.getServer();
        com.mcpack.dungeonmanager.raid.RaidPoolLoader.load(server.getResourceManager());
        com.mcpack.dungeonmanager.worldrule.WorldRuleKeys.load(server.getResourceManager());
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
            java.nio.file.Path terrariaDir = raidDir.resolve(com.mcpack.dungeonmanager.dimension.RaidDimensions.TERRARIA_PATH);
            boolean keepTerraria = java.nio.file.Files.isDirectory(terrariaDir)
                    && com.mcpack.dungeonmanager.dimension.TerrariaRun.of(server).isActive();
            if (keepTerraria) {
                // D-243：泰拉瑞亚长线副本的存档目录留给这个存档（跨重启接着玩），只清其它副本残留
                try (Stream<Path> kids = Files.list(raidDir)) {
                    for (Path kid : kids.toList()) {
                        if (!kid.equals(terrariaDir)) {
                            deleteRecursively(kid);
                        }
                    }
                }
                DungeonManager.LOGGER.info("[dungeonmanager] kept terraria dimension folder {}, cleaned other raid folders",
                        terrariaDir);
            } else {
                deleteRecursively(raidDir);
                DungeonManager.LOGGER.info("[dungeonmanager] cleaned leftover raid dimension folder {}", raidDir);
            }
        } catch (IOException e) {
            DungeonManager.LOGGER.warn("[dungeonmanager] failed to clean leftover raid dimensions at {}", raidDir, e);
        }
    }

    /**
     * 主人换维度（进副本 / 撤离回主世界，D-162）：绑定的铁傀儡跟着跨维度过去。
     * 走事件是因为玩家一走旧区块就可能卸载，等每 10 tick 的轮询会找不到它。
     */
    // 2026-12-21 用户定：开局不要赠送手册。Provisioner's Delight 没有配置项，首次登录无条件塞一本 Patchouli 手册；
    // 在它的事件之前把「已领」标记写上，并在登录完再扫一遍背包兜底删掉已存在的 PD 手册。
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.HIGHEST)
    public static void suppressProvisionersManual(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        net.minecraft.nbt.CompoundTag data = player.getPersistentData();
        net.minecraft.nbt.CompoundTag persisted = data.getCompound("PlayerPersisted");
        persisted.putBoolean("provisionersdelight.received_manual", true);
        data.put("PlayerPersisted", persisted);
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public static void stripProvisionersManual(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack st = inv.getItem(i);
            if (st.isEmpty()) {
                continue;
            }
            ResourceLocation id = BuiltInRegistries.ITEM.getKey(st.getItem());
            if (id != null && id.getNamespace().equals("patchouli") && id.getPath().equals("guide_book")) {
                inv.setItem(i, ItemStack.EMPTY);
            }
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            com.mcpack.dungeonmanager.guardian.GuardianProtocol.onOwnerChangedDimension(player, event.getFrom());
            // D-261：随时进泰拉长线维度（终端进本 / 传送命令 / 掉线重连）都把汇流的向导叫到玩家身边
            if (RaidDimensions.isTerrariaKey(event.getTo())) {
                com.mcpack.dungeonmanager.dimension.TerrariaGuide.trySpawn(player);
            }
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
            // D-243：死在泰拉瑞亚长线维度里 → 下一拍拆维度、删目录、进度重置
            if (RaidDimensions.isTerrariaKey(level.dimension())) {
                com.mcpack.dungeonmanager.dimension.TerrariaRun.requestDeathReset();
                DungeonManager.LOGGER.info("[dungeonmanager] {} died inside the terraria dimension, wiping the run",
                        player.getName().getString());
            }
        }
    }

    /**
     * D-087：副本维度里村民不交易。右键村民（普通/流浪商人都算）直接取消，交易界面不打开，
     * 动作栏给一句「村民拒绝交易」。两个事件都挂：不同点击路径各走一个。
     */
    // 2026-12-21：手术房义体医生（Ripper）走 adm 对话窗（同骑士/军械商），台词用方块正式名称；选项里的「买/翻新」下一 tick 打开 mod 自带交易界面。
    // 2026-12-22：第一章入本任务改成「先找义体医生说话」——开场第一句就把这地方是什么、要拿什么、
    // 从哪儿走说清楚，不再让玩家自己猜；测试里医生会乱走，所以对话时钉住 AI（setNoAi）+ 永久站桩在落点旁。
    private static final String RIPPER_DIALOGUE_ID = "dungeonmanager:ripper_guide";
    private static final String RIPPER_ACTION_TYPE = "dungeonmanager:ripper_trade";
    private static final String RIPPER_DIALOGUE_JSON = """
            {
              "title": "义体医生",
              "speaker": "义体医生",
              "start": "intro",
              "nodes": {
                "intro": {
                  "speaker": "义体医生",
                  "text": ["这底下是废弃义体实验室。黑户想装义体，货只能从这种地方捡。", "我要的是手术舱房里那份说明碎片，再捡一件能用的报废义体（可回收义体）给我瞧瞧。捞到就从撤离舱走，我在这儿等。"],
                  "choices": [
                    {"text": "手术舱房在哪？", "next": "where"},
                    {"text": "义体怎么装？碎片怎么看？", "next": "install"},
                    {"text": "买义体 / 翻新", "close": true, "actions": [{"type": "dungeonmanager:ripper_trade"}]},
                    {"text": "明白了，进去看看", "close": true}
                  ]
                },
                "where": {
                  "speaker": "义体医生",
                  "text": ["入口就在这道井口，顺着梯子下去。竖着手术舱的那间屋就是手术舱房，碎片就在那屋里。", "里头的实验品早就不认人了，撞上就绕，别跟它们硬拼。"],
                  "choices": [
                    {"text": "再问别的", "next": "intro"},
                    {"text": "明白了", "close": true}
                  ]
                },
                "install": {
                  "speaker": "义体医生",
                  "text": ["义体放进机械手术仪槽位，变蓝就是排上了；再进手术舱关上门，等它响一声就行。", "碎片塞进芯片槽的插槽，按 J 打开看。"],
                  "choices": [
                    {"text": "再问别的", "next": "intro"},
                    {"text": "明白了", "close": true}
                  ]
                }
              }
            }
            """;
    private static boolean ripperAdmUnavailable;
    private static boolean ripperActionRegistered;
    private static final List<UUID> RIPPER_PENDING_TRADE = new java.util.concurrent.CopyOnWriteArrayList<>();

    private static boolean ripperAdmRegister() {
        if (ripperAdmUnavailable) return false;
        try {
            Class<?> api = Class.forName("net.aviel.dialogue.api.AdmDialogueApi");
            api.getMethod("registerDialogue", String.class, String.class).invoke(null, RIPPER_DIALOGUE_ID, RIPPER_DIALOGUE_JSON);
            if (!ripperActionRegistered) {
                Class<?> handlerType = Class.forName("net.aviel.dialogue.api.DialogueActionHandler");
                Object handler = java.lang.reflect.Proxy.newProxyInstance(handlerType.getClassLoader(), new Class<?>[]{handlerType},
                        (proxy, method, args) -> {
                            switch (method.getName()) {
                                case "run": {
                                    if (args != null && args.length >= 1 && args[0] instanceof ServerPlayer sp) {
                                        RIPPER_PENDING_TRADE.add(sp.getUUID());
                                    }
                                    return null;
                                }
                                case "hashCode":
                                    return System.identityHashCode(proxy);
                                case "equals":
                                    return args != null && args.length == 1 && proxy == args[0];
                                case "toString":
                                    return "dungeonmanager ripper trade action";
                                default:
                                    return null;
                            }
                        });
                api.getMethod("registerActionType", String.class, handlerType).invoke(null, RIPPER_ACTION_TYPE, handler);
                ripperActionRegistered = true;
            }
            return true;
        } catch (Throwable t) {
            ripperAdmUnavailable = true;
            DungeonManager.LOGGER.warn("[dungeonmanager] dialogue mod adm unavailable for ripper ({}), fallback chat line",
                    t.getClass().getSimpleName());
            return false;
        }
    }

    private static boolean ripperAdmOpen(ServerPlayer player, Entity speaker) {
        if (!ripperAdmRegister()) return false;
        try {
            Class<?> api = Class.forName("net.aviel.dialogue.api.AdmDialogueApi");
            api.getMethod("openDialogue", ServerPlayer.class, Entity.class, String.class)
                    .invoke(null, player, speaker, RIPPER_DIALOGUE_ID);
            return true;
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] ripper dialogue failed to open: {}", t.toString());
            return false;
        }
    }

    private static void tickRipperPending(net.minecraft.server.MinecraftServer server) {
        if (RIPPER_PENDING_TRADE.isEmpty()) return;
        for (UUID id : new ArrayList<>(RIPPER_PENDING_TRADE)) {
            RIPPER_PENDING_TRADE.remove(id);
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null || !player.isAlive()) continue;
            for (Entity e : player.level().getEntities(player, player.getBoundingBox().inflate(8.0D),
                    ent -> {
                        ResourceLocation k = BuiltInRegistries.ENTITY_TYPE.getKey(ent.getType());
                        return k != null && "createcybernetics".equals(k.getNamespace()) && "ripper".equals(k.getPath());
                    })) {
                if (e instanceof Mob mob) {
                    // mobInteract 是 protected；Mob.interact 是 public final，内部就是转调 mobInteract
                    mob.interact(player, net.minecraft.world.InteractionHand.MAIN_HAND);
                }
                break;
            }
        }
    }

    /** 返回 true 表示已由 adm 对话窗接管，调用方应取消原版交互。 */
    private static boolean ripperHint(Entity target, Player actor) {
        if (!(actor instanceof ServerPlayer player)) return false;
        ResourceLocation tid = BuiltInRegistries.ENTITY_TYPE.getKey(target.getType());
        if (tid == null || !"createcybernetics".equals(tid.getNamespace()) || !"ripper".equals(tid.getPath())) return false;
        ResourceLocation dim = player.level().dimension().location();
        if (!"dungeonmanager".equals(dim.getNamespace()) || !dim.getPath().startsWith("raid_")) return false;
        // 2026-12-22：对话期间医生不许乱跑（实测它会走开，对话窗还挂着人已经走了）——钉住 AI
        if (target instanceof Mob mob) {
            mob.setNoAi(true);
            mob.setPersistenceRequired();
        }
        // 第一章「找到并且和义体医生说话」这条入本任务：对话窗弹出来（或兜底提示）就算搭上话
        RaidObjectives.onTalk(player, target.getType());
        if (ripperAdmOpen(player, target)) {
            return true;
        }
        long now = player.level().getGameTime();
        Long last = RIPPER_HINT_AT.get(player.getUUID());
        if (last != null && now - last < 200L) return false;
        RIPPER_HINT_AT.put(player.getUUID(), now);
        player.displayClientMessage(Component.literal(
                "§b[义体医生] §f这底下是废弃义体实验室。手术舱房里有说明碎片，再捡一件能用的可回收义体给我瞧瞧。\n§7入口：顺着井口的梯子下去，竖着手术舱的那间屋就是手术舱房。\n§7捞到就从撤离舱走，我在这儿等。"), false);
        return false;
    }

    private static final Map<UUID, Long> RIPPER_HINT_AT = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onRipperInteract(PlayerInteractEvent.EntityInteract event) {
        if (ripperHint(event.getTarget(), event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onRipperInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (ripperHint(event.getTarget(), event.getEntity())) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void onVillagerInteract(PlayerInteractEvent.EntityInteract event) {
        if (refuseVillagerTrade(event.getTarget(), event.getEntity())) {
            event.setCanceled(true);
        }
    }

    /** D-087：同上（EntityInteractSpecific 那条点击路径）。 */
    @SubscribeEvent
    public static void onVillagerInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (refuseVillagerTrade(event.getTarget(), event.getEntity())) {
            event.setCanceled(true);
        }
    }

    private static boolean refuseVillagerTrade(Entity target, Player actor) {
        if (!(target instanceof AbstractVillager) || !(actor instanceof ServerPlayer player)
                || player.level().isClientSide()) {
            return false;
        }
        if (!RaidDimensions.isRaidDimension(player.level().dimension())) {
            return false;
        }
        // D-114：我们的军械商（带 tag）要能交易，D-087 的「村民拒绝交易」不拦他
        if (target.getTags().contains(RaidMerchant.TAG)) {
            return false;
        }
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.villager_refuses"), true);
        return true;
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

    /** D-073：手持复活图腾 → 墓碑 10 格内右键满血救起；否则 2 格内右键墓碑 = 持续右键读条。 */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (tryTokenRevive(event)) {
            event.setCanceled(true);
            return;
        }
        if (tryGraveClick(event)) {
            event.setCanceled(true);
        }
    }

    /** D-073：右键墓碑 = 不用道具的救助（2 格内、要一直点着，见 RaidDown.onGraveClicked）。 */
    private static boolean tryGraveClick(PlayerInteractEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return false;
        }
        if (!RaidDimensions.isRaidDimension(player.level().dimension())) {
            return false;
        }
        if (!event.getLevel().getBlockState(event.getPos()).is(DungeonManager.GRAVE.get())) {
            return false;
        }
        return RaidDown.onGraveClicked(player, event.getPos());
    }

    /** D-073：手持复活图腾右键空气 = 同上。 */
    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (tryTokenRevive(event)) {
            event.setCanceled(true);
        }
    }

    private static boolean tryTokenRevive(PlayerInteractEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.level().isClientSide()) {
            return false;
        }
        if (!RaidDimensions.isRaidDimension(player.level().dimension())) {
            return false;
        }
        ItemStack stack = player.getItemInHand(event.getHand());
        if (!stack.is(DungeonManager.SOUL_LANTERN.get())) {
            return false;
        }
        return RaidDown.reviveWithSoulLantern(player, stack);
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
     * 禁用下界传送门（D-073）：点亮黑曜石框时拦下传送门生成。
     * BaseFireBlock.onPlace → EventHooks.onTrySpawnPortal → 这里取消 → 不生成 portal 方块。
     */
    @SubscribeEvent
    public static void onPortalSpawn(BlockEvent.PortalSpawnEvent event) {
        event.setCanceled(true);
        if (event.getLevel() instanceof ServerLevel level) {
            Vec3 center = Vec3.atCenterOf(event.getPos());
            for (ServerPlayer player : level.players()) {
                if (player.position().distanceToSqr(center) <= 64.0) {
                    notifyPortalDisabled(player);
                }
            }
        }
        DungeonManager.LOGGER.info("[dungeonmanager] blocked nether portal at {}", event.getPos());
    }

    /**
     * 禁用下界传送门（D-073）+ 天境之门（2026-12-23）：已经摆好的门、别的 mod 生成的门也传不过去——
     * 任何实体要去 minecraft:the_nether 或 aether:the_aether 一律取消。
     * 天境只能走副本终端缴费进（天境萤石门搭出来也过不去，提示走终端）。
     */
    @SubscribeEvent
    public static void onTravelToDimension(EntityTravelToDimensionEvent event) {
        boolean nether = Level.NETHER.equals(event.getDimension());
        boolean aether = AETHER_DIMENSION.equals(event.getDimension());
        if (!nether && !aether) {
            return;
        }
        event.setCanceled(true);
        if (event.getEntity() instanceof ServerPlayer player) {
            if (aether) {
                notifyAetherPortalDisabled(player);
            } else {
                notifyPortalDisabled(player);
            }
        }
    }

    /** 天境维度 key（{@code aether:the_aether}）。 */
    private static final ResourceKey<Level> AETHER_DIMENSION = ResourceKey.create(
            net.minecraft.core.registries.Registries.DIMENSION,
            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("aether", "the_aether"));

    private static void notifyAetherPortalDisabled(ServerPlayer player) {
        long now = System.currentTimeMillis();
        Long prev = LAST_AETHER_NOTICE.get(player.getUUID());
        if (prev != null && now - prev < 3000L) {
            return;
        }
        LAST_AETHER_NOTICE.put(player.getUUID(), now);
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.aether_portal_disabled"), true);
    }

    private static final Map<UUID, Long> LAST_AETHER_NOTICE = new ConcurrentHashMap<>();

    private static final Map<UUID, Long> LAST_PORTAL_NOTICE = new ConcurrentHashMap<>();

    /** 站在门里每 tick 都会重试传送，提示按 3 秒节流。 */
    private static void notifyPortalDisabled(ServerPlayer player) {
        long now = System.currentTimeMillis();
        Long prev = LAST_PORTAL_NOTICE.get(player.getUUID());
        if (prev != null && now - prev < 3000L) {
            return;
        }
        LAST_PORTAL_NOTICE.put(player.getUUID(), now);
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.portal_disabled"), true);
    }

    /**
     * 副本里不能设出生点（D-077）：床照常能睡，但任何想把出生点记进副本维度的调用
     * （睡觉——白天点床也会先设点、/spawnpoint）一律取消。NeoForge 在
     * {@code ServerPlayer.setRespawnPosition} 开头触发本事件，取消 = 整个方法直接 return，
     * 玩家的出生点保持原样。清空出生点（新位置 null）时 NeoForge 传进来的维度是 overworld，
     * 不会被这里拦。下界/末地族的副本维度本来就睡不了（dimension type natural=false）。
     */
    @SubscribeEvent
    public static void onSetSpawn(PlayerSetSpawnEvent event) {
        if (event.getNewSpawn() == null || !(event.getEntity() instanceof ServerPlayer player)
                || !RaidDimensions.isRaidDimension(event.getSpawnLevel())) {
            return;
        }
        event.setCanceled(true);
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.spawn_blocked"), false);
        DungeonManager.LOGGER.info("[dungeonmanager] blocked respawn point in {} at {} (by {})",
                event.getSpawnLevel().location(), event.getNewSpawn(), player.getName().getString());
    }

    /**
     * D-106：非灾变副本（结构不在 cataclysm 命名空间）里禁止灾变（cataclysm）的怪物生成。
     * 两条都拦：自然刷怪走 FinalizeSpawnEvent，结构模板刷出 / 刷怪笼 / 命令召唤走 EntityJoinLevelEvent。
     */
    @SubscribeEvent
    public static void onFinalizeSpawn(FinalizeSpawnEvent event) {
        if (blockForeignMob(event.getEntity())) {
            event.setSpawnCancelled(true);
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide()) {
            // D-106：非灾变副本里不刷灾变怪
            if (!event.loadedFromDisk() && event.getEntity() instanceof Mob mob && blockForeignMob(mob)) {
                event.setCanceled(true);
                return;
            }
        }
        // D-108：按副本白名单给怪穿 Epic Knights 装备（内部自己判客户端 / 读档）
        RaidEpicGear.onEntityJoin(event.getLevel(), event.getEntity(), event.loadedFromDisk());
        // 2026-12-20：残骸义体去弓改近战（只在副本维度里）
        if (event.getEntity() instanceof Mob cm
                && com.mcpack.dungeonmanager.dimension.RaidDimensions.isRaidDimension(
                        event.getLevel().dimension())) {
            com.mcpack.dungeonmanager.dimension.RaidCyberMobs.onEntityJoin(cm, event.loadedFromDisk());
        }
    }

    /**
     * 这个怪是不是要被副本拦下来的「别家内容」——是就返回 true。
     *
     * <p>两类：① D-106 的非灾变副本里的灾变怪；② D-226 副本里一律不许出场的隔离命名空间
     * （{@code confluence}：它的 add_spawns 挂在原版群系 tag 上，副本维度用的就是原版群系）。</p>
     */
    private static boolean blockForeignMob(Mob mob) {
        if (mob == null || mob.level().isClientSide) {
            return false;
        }
        ResourceKey<Level> key = mob.level().dimension();
        ResourceLocation id = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (id == null) {
            return false;
        }
        // D-231：被隔离命名空间（confluence）的生物只许在泰拉瑞亚维度出现，主世界和其它副本一律拦。
        if (com.mcpack.dungeonmanager.isolation.RaidContentGuard.blocksEntity(id, key)) {
            return true;
        }
        if (!RaidDimensions.isRaidDimension(key)) {
            return false;
        }
        if (!"cataclysm".equals(id.getNamespace())) {
            return false;
        }
        RaidSpec spec = RaidObjectives.specOf(key);
        if (spec == null) {
            return false;
        }
        return !"cataclysm".equals(spec.structure().location().getNamespace()); // 灾变副本本身放行
    }

    /**
     * D-148：超平坦副本（平原村庄，{@link RaidSpec.DimensionKind#FLAT}）不刷史莱姆。
     * 原因：超平坦地表在 y=-60，永远低于原版史莱姆的「y &lt; 40 的史莱姆区块」门槛
     * （{@code Slime.checkSlimeSpawnRules}），1/10 区块是史莱姆区块 → 整个村子白天黑夜都在刷。
     * 用 {@code MobSpawnEvent.PositionCheck} 在生成位置检查阶段直接 FAIL（NaturalSpawner 与刷怪笼都走这里），
     * 只拦自然刷怪，不拦刷怪蛋 / 命令召唤。
     *
     * <p>noVanillaMobs（霓虹界）：这里按「任何命名空间」拦自然刷怪 + 刷怪笼（含其它 mod 生物、CityWorld 自己
     * 的生成 / 刷怪笼）；CityWorld 直接往区块 NBT / 世界塞实体的路径绕不过 PositionCheck，另由
     * {@code WorldIsolationEvents} 的 {@code EntityJoinLevelEvent} 兜底。</p>
     */
    @SubscribeEvent
    public static void onMobSpawnPositionCheck(MobSpawnEvent.PositionCheck event) {
        Mob mob = event.getEntity();
        if (mob == null) {
            return;
        }
        net.minecraft.world.entity.MobSpawnType spawnType = event.getSpawnType();
        boolean natural = spawnType == net.minecraft.world.entity.MobSpawnType.NATURAL
                || spawnType == net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION
                || spawnType == net.minecraft.world.entity.MobSpawnType.REINFORCEMENT
                || spawnType == net.minecraft.world.entity.MobSpawnType.PATROL;
        boolean spawner = spawnType == net.minecraft.world.entity.MobSpawnType.SPAWNER
                || spawnType == net.minecraft.world.entity.MobSpawnType.TRIAL_SPAWNER;
        if (!natural && !spawner) {
            return;
        }
        if (!(event.getLevel().getLevel() instanceof ServerLevel level)) {
            return;
        }
        ResourceKey<Level> key = level.dimension();
        if (!RaidDimensions.isRaidDimension(key)) {
            return;
        }
        RaidSpec spec = RaidObjectives.specOf(key);
        if (spec == null) {
            return;
        }
        // noVanillaMobs（霓虹界）：副本里只保留结构 NBT 与 RaidSupplement 的怪。任何命名空间的生物
        // 走自然刷怪（NATURAL / CHUNK_GENERATION / REINFORCEMENT / PATROL）或刷怪笼（SPAWNER / TRIAL_SPAWNER）
        // 一律 FAIL——其它 mod 的生物、CityWorld 的刷怪笼也一样。结构模板（STRUCTURE）、补刷（MOB_SUMMONED /
        // COMMAND）、刷怪蛋（SPAWN_EGG）、桶（BUCKET）、转换（CONVERSION）、发射器（DISPENSER）不在这里拦。
        if (spec.noVanillaMobs()) {
            ResourceLocation entityId = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
            if (NO_VANILLA_GUARD_LOGGED.add(key)) {
                DungeonManager.LOGGER.info("[dungeonmanager] blocking any-namespace natural/spawner spawns in "
                        + "noVanillaMobs raid {} (first: {} via {})", key.location(), entityId, spawnType);
            }
            return;
        }
        // D-148：超平坦副本（平原村庄）不刷史莱姆——只处理剩下的史莱姆自然/区块生成刷怪
        if (!natural) {
            return;
        }
        if (mob.getType() != EntityType.SLIME || spec.kind() != RaidSpec.DimensionKind.FLAT) {
            return;
        }
        if (spawnType != net.minecraft.world.entity.MobSpawnType.NATURAL
                && spawnType != net.minecraft.world.entity.MobSpawnType.CHUNK_GENERATION) {
            return;
        }
        event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
        if (SLIME_GUARD_LOGGED.add(key)) {
            DungeonManager.LOGGER.info("[dungeonmanager] blocking slime spawns in flat raid {}", key.location());
        }
    }

    /** 维度拆掉时清掉「已经记过日志」的那条（D-148 / noVanillaMobs 兜底）。 */
    public static void forgetSpawnGuard(ResourceKey<Level> key) {
        SLIME_GUARD_LOGGED.remove(key);
        NO_VANILLA_GUARD_LOGGED.remove(key);
    }

    /** 进世界时清掉指向副本维度的脏出生点记录（D-077：副本里的出生点不算数）。 */
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && isRaidRespawn(player)) {
            DungeonManager.LOGGER.info("[dungeonmanager] cleared stale raid respawn point of {} ({})",
                    player.getName().getString(), player.getRespawnDimension().location());
            clearRaidRespawn(player);
        }
        // D-261：玩家在泰拉长线维度里断线重连 / 重启后登进来，向导照样要有
        if (event.getEntity() instanceof ServerPlayer player
                && RaidDimensions.isTerrariaKey(player.level().dimension())) {
            com.mcpack.dungeonmanager.dimension.TerrariaGuide.trySpawn(player);
        }
    }

    /**
     * 兜底（D-077）：存档里带着脏记录时，重生算出来的落点可能是副本维度——改成回主世界
     * 世界出生点，并且不把旧出生点抄给新身体（新的 ServerPlayer 出生点就是「没设过」）。
     */
    @SubscribeEvent
    public static void onRespawnPosition(PlayerRespawnPositionEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        DimensionTransition transition = event.getDimensionTransition();
        if (transition == null || transition.newLevel() == null
                || !RaidDimensions.isRaidDimension(transition.newLevel().dimension())) {
            return;
        }
        ServerLevel overworld = player.server.overworld();
        if (overworld == null) {
            return;
        }
        event.setDimensionTransition(new DimensionTransition(overworld, player, DimensionTransition.DO_NOTHING));
        event.setCopyOriginalSpawnPosition(false);
        clearRaidRespawn(player);
        // D-105：从副本重生回主世界也清掉客户端边界墙
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                com.mcpack.dungeonmanager.net.RaidWallPayload.clear());
        DungeonManager.LOGGER.info("[dungeonmanager] redirected respawn of {} out of raid dimension {}",
                player.getName().getString(), transition.newLevel().dimension().location());
    }

    private static boolean isRaidRespawn(ServerPlayer player) {
        return player.getRespawnDimension() != null
                && RaidDimensions.isRaidDimension(player.getRespawnDimension());
    }

    /** 清回「没设过」（位置 null、维度 overworld，是原版 setRespawnPosition(null) 的语义）。 */
    private static void clearRaidRespawn(ServerPlayer player) {
        player.setRespawnPosition(null, null, 0.0F, false, false);
    }

    /**
     * 处理 level.dat 里持久化的 raid 维度：启动时（残留恢复）和退出时（防写入）都走这里。
     */
    private static void purgePersistedRaidLevels(MinecraftServer server) {
        List<ServerLevel> raidLevels = new ArrayList<>();
        for (ServerLevel level : server.getAllLevels()) {
            if (RaidDimensions.isRaidDimension(level.dimension())
                    && !RaidDimensions.keepsDisk(level.dimension())) {
                raidLevels.add(level);
            }
        }
        if (raidLevels.isEmpty()) {
            return;
        }
        ServerLevel overworld = server.overworld();
        for (ServerLevel raid : raidLevels) {
            ResourceKey<Level> key = raid.dimension();
            // D-168：拆维度前先把还留在里面的绑定铁傀儡送出去（这条路不走 RaidDimensionFactory.remove，得自己补）
            com.mcpack.dungeonmanager.guardian.GuardianProtocol.evacuate(server, key);
            if (overworld != null) {
                for (ServerPlayer player : List.copyOf(raid.players())) {
                    Vec3 spawn = Vec3.atCenterOf(overworld.getSharedSpawnPos());
                    player.teleportTo(overworld, spawn.x, spawn.y, spawn.z, 0.0F, 0.0F);
                }
            }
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
