package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BarrelBlock;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

/**
 * 第三章「数据中心」（{@code dungeonmanager:cyber_data_center}）的通缉追踪系统（2026-12-21）。
 *
 * <p>只对这个副本维度生效（{@link RaidObjectives#specOf} 的 id 是 {@code cyber_data_center}）。
 * 街区搜刮会涨「热值」，热值分 5 档（Lv.1=15、Lv.2=35、Lv.3=60、Lv.4=90、Lv.5=130）：</p>
 * <ul>
 *   <li><b>开箱</b>：右键打开任意容器（原版箱子 / 木桶 / 潜影盒、我们的加密储物柜、CityWorld 的
 *       dumpster / garbage_can——方块实体都是 {@link RandomizableContainerBlockEntity}）+8 热；
 *       同一个容器（维度 + 坐标）只记一次。</li>
 *   <li><b>破坏方块</b>：副本维度里每破坏一个方块 +1 热；容器被破坏额外 +4。</li>
 *   <li><b>显示</b>：每 20 tick 给维度里每个玩家发一条 actionbar（如 {@code §c通缉 Lv.2 §7热值 40/60}）；
 *       升档时聊天栏弹一句剧情向短句。</li>
 *   <li><b>追兵</b>：热值 ≥ Lv.1 后每 30-45 秒在玩家附近 8-16 格的露天安全地面刷一队赛博怪
 *       （{@code createcybernetics:cyberzombie} / {@code cyberskeleton}），档位越高数量越多，
 *       Lv.4 起混 1 只更强的「追猎者」；同维度追兵上限 {@link #PURSUER_CAP} 只。</li>
 *   <li><b>衰减</b>：5 分钟没有新增热值就每 5 秒掉 1 点（慢慢冷却）。</li>
 * </ul>
 *
 * <p>撤离 / 维度被拆时 {@link #forget} 清状态，服务器启动 {@link #reset} 清空。</p>
 */
@EventBusSubscriber(modid = DungeonManager.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class CityHeat {

    /** 生效的副本 id（pool.json）。 */
    public static final String CITY_SPEC_ID = "cyber_data_center";

    /** 热值分档阈值：下标 0..4 = Lv.1..Lv.5。 */
    public static final int[] THRESHOLDS = {15, 35, 60, 90, 130};

    /** 打开容器涨的热值。 */
    private static final int HEAT_OPEN_CONTAINER = 8;
    /** 破坏方块涨的热值。 */
    private static final int HEAT_BREAK_BLOCK = 1;
    /** 破坏容器额外涨的热值。 */
    private static final int HEAT_BREAK_CONTAINER = 4;

    /** 同维度追兵上限（含所有玩家招来的）。 */
    private static final int PURSUER_CAP = 12;
    /** 第一次升到 Lv.1 后多久来第一队（tick）：3 秒，让玩家立刻看到反应。 */
    private static final int FIRST_SQUAD_DELAY = 60;
    /** 之后每队间隔 30-45 秒。 */
    private static final int SQUAD_MIN_INTERVAL = 600;
    private static final int SQUAD_MAX_INTERVAL = 900;
    /** 5 分钟没涨热值开始衰减，每 5 秒掉 1 点。 */
    private static final long DECAY_IDLE_TICKS = 6000L;
    private static final int DECAY_EVERY_TICKS = 100;

    /** 追兵标记（持久化数据），用来数同维度追兵数、也方便以后清理。 */
    public static final String PURSUER_TAG = "dungeonmanager:city_pursuer";

    /** 升档聊天提示（Lv.1..Lv.5）。 */
    private static final String[] TIER_LINES = {
            "",
            "§c[通缉] §f巡逻队出动了。",
            "§c[通缉] §f追猎者循着你的脚印来了。",
            "§c[通缉] §f中枢加派了人手，街上不安全了。",
            "§c[通缉] §f街区的探头全转过来对着你。",
            "§c[通缉] §f整片街区都在找你。"
    };

    private static final class Heat {
        int value;
        long lastGainTick;
        long nextSquadTick;
    }

    /** 维度 → (玩家 → 热值)。 */
    private static final Map<ResourceKey<Level>, Map<UUID, Heat>> STATE = new ConcurrentHashMap<>();
    /** 维度 → 已经开过的容器坐标（BlockPos.asLong）。 */
    private static final Map<ResourceKey<Level>, Set<Long>> OPENED = new ConcurrentHashMap<>();

    private CityHeat() {
    }

    /** 这一维度是不是第三章数据中心。 */
    public static boolean isCityDimension(ResourceKey<Level> key) {
        if (key == null || !RaidDimensions.isRaidDimension(key)) {
            return false;
        }
        RaidSpec spec = RaidObjectives.specOf(key);
        return spec != null && CITY_SPEC_ID.equals(spec.id());
    }

    /** 热值对应的档位：0 = 还没到通缉线，1..5 = Lv.1..Lv.5。 */
    public static int tierOf(int heat) {
        int tier = 0;
        for (int threshold : THRESHOLDS) {
            if (heat >= threshold) {
                tier++;
            }
        }
        return tier;
    }

    // ---- 热值来源 ----

    /** 右键打开容器：同一容器只记一次，+8 热。 */
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!isCityDimension(level.dimension())) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!isContainer(level, pos, state)) {
            return;
        }
        if (!markOpened(level.dimension(), pos)) {
            return;
        }
        addHeat(level, player, HEAT_OPEN_CONTAINER, "open " + BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    /** 破坏方块：每块 +1 热；破坏的是容器额外 +4。 */
    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player) || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        if (!isCityDimension(level.dimension())) {
            return;
        }
        BlockPos pos = event.getPos();
        BlockState state = event.getState();
        int delta = HEAT_BREAK_BLOCK + (isContainer(level, pos, state) ? HEAT_BREAK_CONTAINER : 0);
        addHeat(level, player, delta, "break " + BuiltInRegistries.BLOCK.getKey(state.getBlock()));
    }

    /** 是不是能装东西的容器：原版箱子 / 木桶 / 潜影盒、我们的加密储物柜，或任何带可随机战利品的方块实体（CityWorld 的 dumpster / garbage_can）。 */
    private static boolean isContainer(ServerLevel level, BlockPos pos, BlockState state) {
        if (state.is(DungeonManager.CYBER_CRATE.get()) || state.getBlock() instanceof ChestBlock
                || state.getBlock() instanceof BarrelBlock || state.getBlock() instanceof ShulkerBoxBlock) {
            return true;
        }
        return level.getBlockEntity(pos) instanceof RandomizableContainerBlockEntity;
    }

    private static boolean markOpened(ResourceKey<Level> dim, BlockPos pos) {
        Set<Long> set = OPENED.computeIfAbsent(dim, k -> ConcurrentHashMap.newKeySet());
        return set.add(pos.asLong());
    }

    /** 加 / 减热值，处理升档提示和追兵计时起点。 */
    public static void addHeat(ServerLevel level, ServerPlayer player, int delta, String reason) {
        Map<UUID, Heat> map = STATE.computeIfAbsent(level.dimension(), k -> new ConcurrentHashMap<>());
        Heat heat = map.computeIfAbsent(player.getUUID(), k -> new Heat());
        long now = level.getGameTime();
        int beforeTier = tierOf(heat.value);
        heat.value = Math.max(0, heat.value + delta);
        if (delta > 0) {
            heat.lastGainTick = now;
        }
        int afterTier = tierOf(heat.value);
        if (afterTier > beforeTier) {
            if (beforeTier == 0 && heat.nextSquadTick == 0L) {
                heat.nextSquadTick = now + FIRST_SQUAD_DELAY;
            }
            player.displayClientMessage(Component.literal(TIER_LINES[Math.min(afterTier, TIER_LINES.length - 1)]), false);
            DungeonManager.LOGGER.info("[dungeonmanager] city heat: {} Lv.{} -> Lv.{} (heat {}, {})",
                    player.getName().getString(), beforeTier, afterTier, heat.value, reason);
        }
    }

    // ---- 每 tick：actionbar / 衰减 / 追兵 ----

    /** 由 {@code ServerEvents.onServerTick} 调。 */
    public static void tick(MinecraftServer server) {
        if (STATE.isEmpty()) {
            return;
        }
        for (ResourceKey<Level> key : new ArrayList<>(STATE.keySet())) {
            ServerLevel level = server.getLevel(key);
            if (level == null || !isCityDimension(key)) {
                STATE.remove(key);
                OPENED.remove(key);
                continue;
            }
            Map<UUID, Heat> map = STATE.get(key);
            long now = level.getGameTime();
            for (ServerPlayer player : level.players()) {
                Heat heat = map.get(player.getUUID());
                if (heat == null) {
                    continue;
                }
                // 衰减：5 分钟没涨过就每 5 秒掉 1 点
                if (heat.value > 0 && now - heat.lastGainTick >= DECAY_IDLE_TICKS && now % DECAY_EVERY_TICKS == 0) {
                    heat.value--;
                }
                // actionbar 每 20 tick 一次
                if (now % 20L == 0L) {
                    sendActionbar(player, heat);
                }
                // 追兵：到通缉线后每 30-45 秒一队
                int tier = tierOf(heat.value);
                if (tier >= 1 && now >= heat.nextSquadTick) {
                    heat.nextSquadTick = now + SQUAD_MIN_INTERVAL
                            + level.random.nextInt(SQUAD_MAX_INTERVAL - SQUAD_MIN_INTERVAL + 1);
                    spawnSquad(level, player, tier);
                }
            }
        }
    }

    private static void sendActionbar(ServerPlayer player, Heat heat) {
        int tier = tierOf(heat.value);
        if (tier <= 0) {
            if (heat.value > 0) {
                player.displayClientMessage(
                        Component.literal("§7热值 " + heat.value + "/" + THRESHOLDS[0] + " §8(通缉线)"), true);
            }
            return;
        }
        if (tier >= THRESHOLDS.length) {
            player.displayClientMessage(
                    Component.literal("§c通缉 Lv." + tier + " §7热值 " + heat.value + " §4(满级)"), true);
        } else {
            player.displayClientMessage(
                    Component.literal("§c通缉 Lv." + tier + " §7热值 " + heat.value + "/" + THRESHOLDS[tier]), true);
        }
    }

    // ---- 追兵 ----

    private static void spawnSquad(ServerLevel level, ServerPlayer player, int tier) {
        int existing = countPursuers(level);
        int room = PURSUER_CAP - existing;
        if (room <= 0) {
            DungeonManager.LOGGER.info("[dungeonmanager] city heat: pursuer cap {} reached in {}, squad skipped",
                    PURSUER_CAP, level.dimension().location());
            return;
        }
        int zombies;
        int skeletons;
        boolean elite;
        switch (tier) {
            case 1 -> {
                zombies = 2;
                skeletons = 0;
                elite = false;
            }
            case 2 -> {
                zombies = 2;
                skeletons = 1;
                elite = false;
            }
            case 3 -> {
                zombies = 3;
                skeletons = 2;
                elite = false;
            }
            case 4 -> {
                zombies = 3;
                skeletons = 2;
                elite = true;
            }
            default -> {
                zombies = 4;
                skeletons = 2;
                elite = true;
            }
        }
        List<String> plan = new ArrayList<>();
        for (int i = 0; i < zombies; i++) {
            plan.add("cyberzombie");
        }
        for (int i = 0; i < skeletons; i++) {
            plan.add("cyberskeleton");
        }
        int want = Math.min(room, plan.size() + (elite ? 1 : 0));
        int spawned = 0;
        for (int i = 0; i < plan.size() && spawned < want; i++) {
            if (spawnPursuer(level, player, plan.get(i), false)) {
                spawned++;
            }
        }
        if (elite && spawned < want && spawnPursuer(level, player, "cyberzombie", true)) {
            spawned++;
        }
        DungeonManager.LOGGER.info("[dungeonmanager] city heat: tier {} squad spawned {}/{} pursuer(s) near {} "
                        + "(pursuers in dim {})",
                tier, spawned, want, player.blockPosition().toShortString(), existing + spawned);
    }

    private static boolean spawnPursuer(ServerLevel level, ServerPlayer player, String path, boolean elite) {
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE
                .getOptional(ResourceLocation.fromNamespaceAndPath("createcybernetics", path)).orElse(null);
        if (type == null) {
            return false;
        }
        BlockPos spot = findSpawnSpot(level, player);
        if (spot == null) {
            return false;
        }
        Entity entity = type.create(level);
        if (entity == null) {
            return false;
        }
        entity.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, level.random.nextFloat() * 360.0F, 0.0F);
        if (entity instanceof Mob mob) {
            mob.setPersistenceRequired();
            mob.getPersistentData().putBoolean(PURSUER_TAG, true);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(spot), MobSpawnType.MOB_SUMMONED, null);
            mob.setTarget(player);
            mob.setCustomName(Component.literal(elite ? "§c追猎者" : "§c巡逻队"));
            mob.setCustomNameVisible(true);
        }
        if (elite && entity instanceof LivingEntity living) {
            var maxHp = living.getAttribute(Attributes.MAX_HEALTH);
            if (maxHp != null) {
                maxHp.setBaseValue(40.0D);
            }
            var atk = living.getAttribute(Attributes.ATTACK_DAMAGE);
            if (atk != null) {
                atk.setBaseValue(atk.getBaseValue() + 3.0D);
            }
            var spd = living.getAttribute(Attributes.MOVEMENT_SPEED);
            if (spd != null) {
                spd.setBaseValue(spd.getBaseValue() * 1.2D);
            }
            living.setHealth(living.getMaxHealth());
        }
        if (!level.addFreshEntity(entity)) {
            return false;
        }
        return true;
    }

    private static int countPursuers(ServerLevel level) {
        int count = 0;
        for (Entity e : level.getAllEntities()) {
            if (e instanceof Mob mob && e.isAlive() && mob.getPersistentData().getBoolean(PURSUER_TAG)) {
                count++;
            }
        }
        return count;
    }

    /**
     * 玩家附近 8-16 格找一块露天安全地面：脚 / 头两格空气、脚下实心、不泡水、不在撤离舱保护范围里，
     * 高度和玩家差不多（同一条街），避免刷进楼体夹缝 / 屋顶 / 虚空。
     */
    private static BlockPos findSpawnSpot(ServerLevel level, ServerPlayer player) {
        double baseY = player.getY();
        for (int attempt = 0; attempt < 32; attempt++) {
            double angle = level.random.nextDouble() * Math.PI * 2.0D;
            double r = 8.0D + level.random.nextDouble() * 8.0D;
            int x = (int) Math.floor(player.getX() + Math.cos(angle) * r);
            int z = (int) Math.floor(player.getZ() + Math.sin(angle) * r);
            level.getChunk(x >> 4, z >> 4);
            int y = level.getHeight(Heightmap.Types.WORLD_SURFACE, x, z);
            if (y <= level.getMinBuildHeight() + 1 || Math.abs(y - baseY) > 6.0D) {
                continue;
            }
            BlockPos feet = new BlockPos(x, y, z);
            if (RaidPod.isProtected(level.dimension(), feet)) {
                continue;
            }
            if (!standable(level, feet) || !level.canSeeSky(feet)) {
                continue;
            }
            return feet;
        }
        return null;
    }

    private static boolean standable(ServerLevel level, BlockPos feet) {
        BlockState f = level.getBlockState(feet);
        BlockState up = level.getBlockState(feet.above());
        BlockState below = level.getBlockState(feet.below());
        return f.isAir() && up.isAir() && below.blocksMotion()
                && f.getFluidState().isEmpty() && below.getFluidState().isEmpty();
    }

    // ---- 清理 ----

    /** 维度被拆时清记录。 */
    public static void forget(ResourceKey<Level> key) {
        STATE.remove(key);
        OPENED.remove(key);
    }

    public static void reset() {
        STATE.clear();
        OPENED.clear();
    }
}
