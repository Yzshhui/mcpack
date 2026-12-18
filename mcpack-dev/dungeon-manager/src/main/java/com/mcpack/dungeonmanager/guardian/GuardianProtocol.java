package com.mcpack.dungeonmanager.guardian;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 村民的守护协议：玩家造的铁傀儡绑定到一个玩家之后会跟着他走（狗 AI：近处跟、掉队远了传送到身边），
 * 血量掉到「上限 - 25」以下时自动吃主人背包里一块铁锭回 25 点血，代价是血量上限永久 -1。
 *
 * <p>绑定记在铁傀儡自己的持久 NBT 上（{@link #OWNER_KEY} = 主人 UUID），不存物品。
 * 绑定后的铁傀儡在 {@code hostileGolems} 副本里不会再被拉成敌对（见 RaidTimeoutHandler.angerIronGolems）。</p>
 *
 * <p>D-162（2026-12-19 用户）：① 主人进副本 / 撤离回主世界时铁傀儡要跟过去（跨维度传送到主人身边）——
 * 之前只在同维度跟，主人一进副本它就留在主世界看起来「不见了」；② 传送只在**脱战**之后做：
 * 有活目标、3 秒内挨过打 / 出过手、还挂着怒气都算没脱战，打架中途不抢路也不拉走。</p>
 */
public final class GuardianProtocol {

    /** 铁傀儡持久 NBT 上的主人键。 */
    public static final String OWNER_KEY = "dungeonmanager:guardian_owner";

    /** 跟随停下的距离（格）与掉队后传送到主人身边的距离（格）。 */
    private static final double FOLLOW_STOP = 3.0D;
    private static final double TELEPORT_DIST = 16.0D;

    /** 脱战判定余量（tick）：刚挨打 / 刚出手打过人 / 还有怒气 → 还没脱战，不传送。3 秒。 */
    private static final int COMBAT_GRACE_TICKS = 60;

    /** 修复：血量 ≤ 上限 - 25 时触发，消耗 1 块铁锭回 25 点血，然后上限 -1。 */
    private static final float REPAIR_TRIGGER_GAP = 25.0F;
    private static final float REPAIR_HEAL = 25.0F;

    /** 每 10 tick（0.5 秒）跑一轮跟随 / 修复检查。 */
    private static final int TICK_INTERVAL = 10;

    /** 主人换维度那次兜底用：记得铁傀儡最后在哪，区块被卸了也能强制载回来取实体。2 分钟没见到就不留了。 */
    private static final int TRACK_TTL_TICKS = 20 * 120;

    private record Track(UUID owner, ResourceKey<Level> dim, BlockPos pos, int seenAtTick) {
    }

    private static final Map<UUID, Track> TRACKED = new HashMap<>();

    private GuardianProtocol() {
    }

    /** 服务端启动时清一下内存里的位置表。 */
    public static void reset() {
        TRACKED.clear();
    }

    /** 这只铁傀儡签过协议没有。 */
    public static boolean isBound(IronGolem golem) {
        return ownerOf(golem) != null;
    }

    /** 铁傀儡的主人 UUID；没签协议返回 null。 */
    public static UUID ownerOf(IronGolem golem) {
        CompoundTag data = golem.getPersistentData();
        return data.hasUUID(OWNER_KEY) ? data.getUUID(OWNER_KEY) : null;
    }

    /**
     * 右键铁傀儡：签协议。成功返回 true（调用方负责把那张协议换成「已立约」那张）。
     * 不是玩家造的铁傀儡 / 已经有主 → 动作栏说一句，返回 false，不扣道具。
     */
    public static boolean tryBind(ServerPlayer player, IronGolem golem) {
        if (!golem.isPlayerCreated()) {
            player.displayClientMessage(
                    Component.translatable("gui.dungeonmanager.guardian_not_player_made"), true);
            return false;
        }
        if (isBound(golem)) {
            player.displayClientMessage(
                    Component.translatable("gui.dungeonmanager.guardian_already_bound"), true);
            return false;
        }
        golem.getPersistentData().putUUID(OWNER_KEY, player.getUUID());
        // 别让它在区块卸载 / 距离太远时被自然清掉
        golem.setPersistenceRequired();
        TRACKED.put(golem.getUUID(), new Track(player.getUUID(), golem.level().dimension(),
                golem.blockPosition(), player.server == null ? 0 : player.server.getTickCount()));
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.guardian_bound"), true);
        DungeonManager.LOGGER.info("[dungeonmanager] guardian protocol: {} bound iron golem {} at {}",
                player.getName().getString(), golem.getUUID(), golem.blockPosition());
        return true;
    }

    /** 服务端每 tick 调（内部自己按 {@link #TICK_INTERVAL} 降频）。 */
    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % TICK_INTERVAL != 0) {
            return;
        }
        int now = server.getTickCount();
        for (ServerLevel level : server.getAllLevels()) {
            // 传送会动实体表，先抄一份再处理
            List<IronGolem> golems = new ArrayList<>();
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof IronGolem golem && golem.isAlive() && isBound(golem)) {
                    golems.add(golem);
                }
            }
            for (IronGolem golem : golems) {
                handleGolem(golem, level, server, now);
            }
        }
        prune(now);
    }

    private static void handleGolem(IronGolem golem, ServerLevel level, MinecraftServer server, int now) {
        if (!golem.isAlive()) {
            TRACKED.remove(golem.getUUID());
            return;
        }
        UUID ownerId = ownerOf(golem);
        if (ownerId == null) {
            return;
        }
        TRACKED.put(golem.getUUID(), new Track(ownerId, level.dimension(), golem.blockPosition(), now));
        ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
        if (owner == null || !owner.isAlive() || owner.isSpectator()) {
            return;
        }
        if (owner.level() != level) {
            // 主人换了维度（进副本 / 撤离回主世界）：脱战之后跟过去（D-162）
            if (!inCombat(golem) && teleportNear(golem, owner)) {
                DungeonManager.LOGGER.info(
                        "[dungeonmanager] guardian follow: golem {} followed {} from {} to {}",
                        golem.getUUID(), owner.getName().getString(),
                        level.dimension().location(), owner.level().dimension().location());
            }
            return;
        }
        repairIfNeeded(golem, owner);
        follow(golem, owner);
    }

    /**
     * 主人刚换维度（PlayerChangedDimensionEvent）：马上把还在旧维度里的绑定铁傀儡带过去。
     * 玩家一走旧区块可能很快卸载 → 用 {@link #TRACKED} 记的坐标先把区块强制载回来再取实体；
     * 已经在打架（没脱战）的跳过，回头 tick 里脱战了再跟。
     */
    public static void onOwnerChangedDimension(ServerPlayer owner, ResourceKey<Level> fromKey) {
        MinecraftServer server = owner.server;
        if (server == null) {
            return;
        }
        ServerLevel from = server.getLevel(fromKey);
        if (from == null) {
            return;
        }
        for (Map.Entry<UUID, Track> entry : new ArrayList<>(TRACKED.entrySet())) {
            Track t = entry.getValue();
            if (!t.owner().equals(owner.getUUID()) || !t.dim().equals(fromKey)) {
                continue;
            }
            BlockPos pos = t.pos();
            from.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
            Entity entity = from.getEntity(entry.getKey());
            if (!(entity instanceof IronGolem golem) || !golem.isAlive() || inCombat(golem)) {
                continue;
            }
            if (teleportNear(golem, owner)) {
                TRACKED.put(entry.getKey(), new Track(owner.getUUID(), owner.level().dimension(),
                        owner.blockPosition(), server.getTickCount()));
                DungeonManager.LOGGER.info(
                        "[dungeonmanager] guardian followed {} across dimension: golem {} {} -> {}",
                        owner.getName().getString(), entry.getKey(), fromKey.location(),
                        owner.level().dimension().location());
            }
        }
    }

    /** 2 分钟没见到的位置记录丢掉（铁傀儡被清掉了 / 下线太久）；tick 回卷（重启）的一并清。 */
    private static void prune(int now) {
        TRACKED.entrySet().removeIf(e -> {
            int seen = e.getValue().seenAtTick();
            return seen > now || now - seen > TRACK_TTL_TICKS;
        });
    }

    /**
     * 还在打架吗：有活着的目标、3 秒内挨过打 / 出手打过、或者还挂着怒气（NeutralMob 的持续愤怒）。
     * 没脱战就不传送也不抢路（D-162）。
     */
    private static boolean inCombat(IronGolem golem) {
        LivingEntity target = golem.getTarget();
        if (target != null && target.isAlive()) {
            return true;
        }
        int now = golem.tickCount;
        if (now - golem.getLastHurtByMobTimestamp() < COMBAT_GRACE_TICKS) {
            return true;
        }
        if (now - golem.getLastHurtMobTimestamp() < COMBAT_GRACE_TICKS) {
            return true;
        }
        return golem.getRemainingPersistentAngerTime() > 0;
    }

    /** 血量 ≤ 上限 - 25：从主人背包（含副手）扣一块铁锭 → 回 25 血 → 上限 -1。没铁锭就等。 */
    private static void repairIfNeeded(IronGolem golem, ServerPlayer owner) {
        float max = golem.getMaxHealth();
        if (golem.getHealth() > max - REPAIR_TRIGGER_GAP) {
            return;
        }
        if (!consumeIronIngot(owner)) {
            return;
        }
        golem.heal(REPAIR_HEAL);
        AttributeInstance attr = golem.getAttribute(Attributes.MAX_HEALTH);
        if (attr != null) {
            attr.setBaseValue(Math.max(1.0D, attr.getBaseValue() - 1.0D));
            if (golem.getHealth() > golem.getMaxHealth()) {
                golem.setHealth(golem.getMaxHealth());
            }
        }
        owner.displayClientMessage(Component.translatable("gui.dungeonmanager.guardian_repair"), true);
        DungeonManager.LOGGER.info(
                "[dungeonmanager] guardian repair: golem {} +{} hp, max -> {}, consumed 1 iron ingot from {}",
                golem.getUUID(), (int) REPAIR_HEAL, golem.getMaxHealth(), owner.getName().getString());
    }

    /** 主人背包里找一块铁锭扣掉（主背包 + 副手）。 */
    private static boolean consumeIronIngot(ServerPlayer owner) {
        Inventory inv = owner.getInventory();
        for (ItemStack stack : inv.items) {
            if (stack.is(Items.IRON_INGOT)) {
                stack.shrink(1);
                return true;
            }
        }
        for (ItemStack stack : inv.offhand) {
            if (stack.is(Items.IRON_INGOT)) {
                stack.shrink(1);
                return true;
            }
        }
        return false;
    }

    /** 狗 AI 的简化版：没脱战就原地打；离得远跟上去，被拉脱（超过 16 格）且脱战后传送到主人身边。 */
    private static void follow(IronGolem golem, ServerPlayer owner) {
        if (inCombat(golem)) {
            return;
        }
        double d2 = golem.distanceToSqr(owner);
        if (d2 > TELEPORT_DIST * TELEPORT_DIST) {
            if (teleportNear(golem, owner)) {
                return;
            }
        }
        if (d2 > FOLLOW_STOP * FOLLOW_STOP) {
            golem.getNavigation().moveTo(owner, 1.0D);
        } else if (d2 < 2.0D * 2.0D) {
            golem.getNavigation().stop();
        }
    }

    /**
     * 副本维度要被拆之前：还留在这个维度里的绑定铁傀儡送到主人身边（主人不在线 / 也在本维度 → 送主世界出生点）。
     * 不检查战斗状态——维度马上没了，留下就是没了。
     */
    public static void evacuate(MinecraftServer server, ResourceKey<Level> key) {
        ServerLevel doomed = server.getLevel(key);
        if (doomed == null) {
            return;
        }
        List<IronGolem> golems = new ArrayList<>();
        for (Entity entity : doomed.getAllEntities()) {
            if (entity instanceof IronGolem golem && golem.isAlive() && isBound(golem)) {
                golems.add(golem);
            }
        }
        for (IronGolem golem : golems) {
            UUID ownerId = ownerOf(golem);
            if (ownerId == null) {
                continue;
            }
            ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
            ServerLevel target = null;
            BlockPos origin = null;
            if (owner != null && owner.level() != doomed && owner.level() instanceof ServerLevel ownerLevel) {
                target = ownerLevel;
                origin = owner.blockPosition();
            }
            if (target == null) {
                target = server.overworld();
                if (target != null) {
                    origin = target.getSharedSpawnPos();
                }
            }
            if (target == null || origin == null) {
                continue;
            }
            if (teleportNear(golem, target, origin)) {
                TRACKED.remove(golem.getUUID());
                DungeonManager.LOGGER.info(
                        "[dungeonmanager] guardian evacuated: golem {} left doomed dimension {} -> {} at {}",
                        golem.getUUID(), key.location(), target.dimension().location(), origin);
            }
        }
    }

    /** 在主人周围 3 格内找个落点传过去（同维度 / 跨维度都走这里）。 */
    private static boolean teleportNear(IronGolem golem, ServerPlayer owner) {
        return teleportNear(golem, (ServerLevel) owner.level(), owner.blockPosition());
    }

    /** 在 origin 周围 3 格内找个「脚下实心、三格空气」的落点（铁傀儡 2.7 格高）传送过去。 */
    private static boolean teleportNear(IronGolem golem, ServerLevel level, BlockPos origin) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int attempt = 0; attempt < 16; attempt++) {
            int dx = level.random.nextInt(7) - 3;
            int dz = level.random.nextInt(7) - 3;
            for (int dy = -2; dy <= 2; dy++) {
                pos.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                if (!level.isInWorldBounds(pos) || !level.isInWorldBounds(pos.above(2))) {
                    continue;
                }
                BlockState below = level.getBlockState(pos.below());
                if (!below.isFaceSturdy(level, pos.below(), Direction.UP)) {
                    continue;
                }
                if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()
                        || !level.getBlockState(pos.above(2)).isAir()) {
                    continue;
                }
                if (golem.teleportTo(level, pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D,
                        Set.<RelativeMovement>of(), golem.getYRot(), golem.getXRot())) {
                    return true;
                }
            }
        }
        return false;
    }
}
