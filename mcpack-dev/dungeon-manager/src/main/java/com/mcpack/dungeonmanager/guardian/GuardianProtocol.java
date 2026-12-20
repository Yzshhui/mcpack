package com.mcpack.dungeonmanager.guardian;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.RelativeMovement;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * 村民的守护协议：玩家造的铁傀儡绑定到一个玩家之后跟着他走（狗 AI：近处跟、掉队远了传送到身边），
 * 血量掉到「上限 - 25」以下时自动吃主人背包里一块铁锭回 25 点血，代价是血量上限永久 -1。
 *
 * <p>绑定 = 铁傀儡持久 NBT 上的 主人 UUID（{@link #OWNER_KEY}）+ 契约编码（{@link #CODE_KEY}）；
 * 同一个编码也写在协议物品的 CUSTOM_DATA 里，一张协议和一只铁傀儡一对一配对（D-166）。</p>
 *
 * <p>D-162（2026-12-19）：主人换维度（进副本 / 撤离）时铁傀儡跟过去——脱战之后才传：
 * 有活目标、3 秒内挨过打 / 出过手、还挂着怒气都算没脱战，打架中途不抢路也不拉走。</p>
 *
 * <p>D-166（2026-12-19）：① 绑定后的铁傀儡换样——名字挂主人（「XX 的守护傀儡」）+ 常捧小红花；
 * ② 协议不消耗，变成「已立约」那张留在手里（带契约编号）。</p>
 *
 * <p>D-168（2026-12-19）：收走 = <b>收进协议</b>：把配对的傀儡血量和血量上限存进协议物品的 CUSTOM_DATA、
 * 实体从世界移走（{@link #recallToProtocol}）；再对空气 / 地面右键就把它放回主人身边
 * （{@link #releaseProtocol}）。同时修了 3 个复查 bug：{@code inCombat} 时间戳误判、
 * {@code evacuate} 看不到区块卸载了的傀儡、关服 purge 不疏散。</p>
 */
public final class GuardianProtocol {

    /** 铁傀儡持久 NBT 上的主人键。 */
    public static final String OWNER_KEY = "dungeonmanager:guardian_owner";

    /** 契约编码（D-166）：铁傀儡持久 NBT 和协议物品 CUSTOM_DATA 各存一份，同号即配对。 */
    public static final String CODE_KEY = "dungeonmanager:guardian_code";

    /** 收进协议时存下的血量（float）和血量上限基数（double）；有 HEALTH_KEY 就是「存着的」状态（D-168）。 */
    private static final String HEALTH_KEY = "dungeonmanager:guardian_stored_health";
    private static final String MAX_KEY = "dungeonmanager:guardian_stored_max";

    /** 绑定的铁傀儡身上的名字（D-166）：%s = 主人显示名。 */
    public static final String GOLEM_NAME_KEY = "entity.dungeonmanager.guardian_golem";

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

    /** 主人换维度/疏散时兜底用：记得铁傀儡最后在哪，区块被卸了也能强制载回来取实体。2 分钟没见到就不留了。 */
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

    // ---- 绑定 / 编码 / 协议物品上的读写 ----

    /** 这只铁傀儡签过协议没有。 */
    public static boolean isBound(IronGolem golem) {
        return ownerOf(golem) != null;
    }

    /** 铁傀儡的主人 UUID；没签协议返回 null。 */
    public static UUID ownerOf(IronGolem golem) {
        CompoundTag data = golem.getPersistentData();
        return data.hasUUID(OWNER_KEY) ? data.getUUID(OWNER_KEY) : null;
    }

    /** 铁傀儡身上的契约编码；没编码返回 0。 */
    public static int codeOf(IronGolem golem) {
        CompoundTag data = golem.getPersistentData();
        return data.contains(CODE_KEY, Tag.TAG_INT) ? data.getInt(CODE_KEY) : 0;
    }

    /** 协议物品 CUSTOM_DATA 的拷贝（没有就是空 tag）。 */
    private static CompoundTag protocolTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    /** 协议物品上的契约编码；没有返回 0。 */
    public static int codeOf(ItemStack stack) {
        CompoundTag tag = protocolTag(stack);
        return tag.contains(CODE_KEY, Tag.TAG_INT) ? tag.getInt(CODE_KEY) : 0;
    }

    /** 这张协议里是不是存着一只铁傀儡（D-168）。 */
    public static boolean isStored(ItemStack stack) {
        return protocolTag(stack).contains(HEALTH_KEY, Tag.TAG_FLOAT);
    }

    /** 把契约编码写进协议物品的 CUSTOM_DATA。 */
    public static void writeCode(ItemStack stack, int code) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(CODE_KEY, code));
    }

    /**
     * 给新契约编个 6 位号（100000–999999），避开这个玩家手里已有的协议号、也避开他名下已经绑着的铁傀儡号，
     * 保证「协议 ↔ 傀儡」一对一配得上。
     */
    public static int newCode(ServerPlayer player) {
        Inventory inv = player.getInventory();
        for (int attempt = 0; attempt < 64; attempt++) {
            int code = 100000 + player.getRandom().nextInt(900000);
            boolean clash = false;
            for (int i = 0; i < inv.getContainerSize() && !clash; i++) {
                ItemStack stack = inv.getItem(i);
                if (!stack.isEmpty() && stack.is(DungeonManager.VILLAGER_GUARDIAN_PROTOCOL_BOUND.get())
                        && codeOf(stack) == code) {
                    clash = true;
                }
            }
            if (!clash && player.server != null) {
                for (ServerLevel level : player.server.getAllLevels()) {
                    for (Entity entity : level.getAllEntities()) {
                        if (entity instanceof IronGolem golem && golem.isAlive()
                                && code == codeOf(golem) && player.getUUID().equals(ownerOf(golem))) {
                            clash = true;
                            break;
                        }
                    }
                    if (clash) {
                        break;
                    }
                }
            }
            if (!clash) {
                return code;
            }
        }
        return 100000 + player.getRandom().nextInt(900000);
    }

    /**
     * 右键铁傀儡：签协议 + 编号。成功返回 true（调用方把那张协议换成「已立约」那张并写上同一个 code）。
     * 不是玩家造的 / 已经有主 → 动作栏说一句，返回 false。
     */
    public static boolean tryBind(ServerPlayer player, IronGolem golem, int code) {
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
        golem.getPersistentData().putInt(CODE_KEY, code);
        // 别让它在区块卸载 / 距离太远时被自然清掉
        golem.setPersistenceRequired();
        applyBoundLook(golem, player);
        TRACKED.put(golem.getUUID(), new Track(player.getUUID(), golem.level().dimension(),
                golem.blockPosition(), player.server == null ? 0 : player.server.getTickCount()));
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.guardian_bound"), true);
        DungeonManager.LOGGER.info(
                "[dungeonmanager] guardian protocol: {} bound iron golem {} (code {}) at {}",
                player.getName().getString(), golem.getUUID(), code, golem.blockPosition());
        return true;
    }

    /**
     * 绑定后的样貌：名字挂上主人（「XX 的守护傀儡」，头顶常显），手里一直捧着原版 offerFlower 的那朵小红花
     * （纯服务端状态，客户端铁傀儡渲染自带手持虞美人层）。名字变了才改（防刷包），花快谢了（<300 tick）续一朵。
     */
    private static void applyBoundLook(IronGolem golem, ServerPlayer owner) {
        Component want = Component.translatable(GOLEM_NAME_KEY, owner.getDisplayName());
        Component have = golem.getCustomName();
        if (have == null || !have.getString().equals(want.getString())) {
            golem.setCustomName(want);
            golem.setCustomNameVisible(true);
        }
        if (golem.getOfferFlowerTick() < 300) {
            golem.offerFlower(true);
        }
    }

    // ---- 收进协议 / 放出来（D-168）----

    /**
     * 收进协议：把世界里和这张协议同号的那只傀儡收起来——血量、血量上限基数写进协议 CUSTOM_DATA，
     * 实体从世界移走（discard，不带掉落）。已经是存储态 / 没编码 / 找不到傀儡都返回 false。
     */
    public static boolean recallToProtocol(MinecraftServer server, ServerPlayer owner, ItemStack protocol) {
        int code = codeOf(protocol);
        if (code <= 0 || isStored(protocol)) {
            return false;
        }
        IronGolem golem = findOwnedByCode(server, owner.getUUID(), code);
        if (golem == null) {
            return false;
        }
        float health = golem.getHealth();
        AttributeInstance maxAttr = golem.getAttribute(Attributes.MAX_HEALTH);
        double maxBase = maxAttr != null ? maxAttr.getBaseValue() : golem.getMaxHealth();
        CustomData.update(DataComponents.CUSTOM_DATA, protocol, tag -> {
            tag.putFloat(HEALTH_KEY, health);
            tag.putDouble(MAX_KEY, maxBase);
        });
        // 协议物品的 CUSTOM_DATA 变了：让背包容器尽快把这一格同步给客户端（tooltip 的「收在协议里」）
        owner.getInventory().setChanged();
        discardStoring(owner, golem);
        return true;
    }

    /**
     * 放出来：把协议里存着的傀儡放到主人身边（血量和上限按存着的恢复，名字 / 花照绑定样貌），
     * 协议清掉存储态（编码保留 → 回到「已立约、傀儡在世界里」）。
     * 周围找不到落点返回 false，协议保持存储态不丢。
     */
    public static boolean releaseProtocol(MinecraftServer server, ServerPlayer owner, ItemStack protocol) {
        int code = codeOf(protocol);
        if (code <= 0 || !isStored(protocol)) {
            return false;
        }
        CompoundTag tag = protocolTag(protocol);
        float health = tag.getFloat(HEALTH_KEY);
        double maxBase = tag.contains(MAX_KEY, Tag.TAG_DOUBLE) ? tag.getDouble(MAX_KEY) : 0.0D;
        ServerLevel level = (ServerLevel) owner.level();
        BlockPos spot = findSpotNear(level, owner.blockPosition(), true);
        if (spot == null) {
            spot = findSpotNear(level, owner.blockPosition(), false);
        }
        if (spot == null) {
            return false;
        }
        IronGolem golem = EntityType.IRON_GOLEM.create(level);
        if (golem == null) {
            return false;
        }
        golem.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, owner.getYRot(), 0.0F);
        golem.setPlayerCreated(true);
        golem.getPersistentData().putUUID(OWNER_KEY, owner.getUUID());
        golem.getPersistentData().putInt(CODE_KEY, code);
        AttributeInstance maxAttr = golem.getAttribute(Attributes.MAX_HEALTH);
        if (maxAttr != null && maxBase > 0.0D) {
            maxAttr.setBaseValue(maxBase);
        }
        golem.setHealth(Math.max(1.0F, Math.min(health, golem.getMaxHealth())));
        golem.setPersistenceRequired();
        if (!level.addFreshEntity(golem)) {
            // 没能放进世界：把临时造出来的实体清掉，协议保持存储态，别让傀儡凭空消失
            golem.discard();
            return false;
        }
        applyBoundLook(golem, owner);
        TRACKED.put(golem.getUUID(), new Track(owner.getUUID(), level.dimension(),
                golem.blockPosition(), server.getTickCount()));
        CustomData.update(DataComponents.CUSTOM_DATA, protocol, t -> {
            t.remove(HEALTH_KEY);
            t.remove(MAX_KEY);
        });
        owner.getInventory().setChanged();
        DungeonManager.LOGGER.info(
                "[dungeonmanager] guardian release: golem {} (code {}) released by {} at {} {} ({}/{} hp)",
                golem.getUUID(), code, owner.getName().getString(),
                level.dimension().location(), golem.blockPosition(), golem.getHealth(), golem.getMaxHealth());
        return true;
    }

    /** 按「主人 + 编码」找世界里那只傀儡：先扫已加载实体，再用 TRACKED 强载区块捞卸载了的。 */
    private static IronGolem findOwnedByCode(MinecraftServer server, UUID uid, int code) {
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (entity instanceof IronGolem golem && golem.isAlive() && code == codeOf(golem)
                        && uid.equals(ownerOf(golem))) {
                    return golem;
                }
            }
        }
        for (Map.Entry<UUID, Track> entry : new ArrayList<>(TRACKED.entrySet())) {
            Track t = entry.getValue();
            if (!t.owner().equals(uid)) {
                continue;
            }
            ServerLevel level = server.getLevel(t.dim());
            if (level == null) {
                continue;
            }
            IronGolem golem = loadTracked(level, entry.getKey(), t.pos());
            if (golem != null && code == codeOf(golem) && uid.equals(ownerOf(golem))) {
                return golem;
            }
        }
        return null;
    }

    /** 把铁傀儡从世界里收掉（discard，不带掉落），清掉位置记录，记一条日志。 */
    private static void discardStoring(ServerPlayer owner, IronGolem golem) {
        ResourceKey<Level> dim = golem.level().dimension();
        BlockPos pos = golem.blockPosition();
        int code = codeOf(golem);
        golem.discard();
        TRACKED.remove(golem.getUUID());
        DungeonManager.LOGGER.info(
                "[dungeonmanager] guardian recall: golem {} (code {}) stored by {} from {} {}",
                golem.getUUID(), code, owner.getName().getString(), dim.location(), pos);
    }

    // ---- 每 10 tick 的跟随 / 修复 / 疏散 ----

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
        UUID ownerId = ownerOf(golem);
        if (ownerId == null) {
            return;
        }
        TRACKED.put(golem.getUUID(), new Track(ownerId, level.dimension(), golem.blockPosition(), now));
        ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
        if (owner == null) {
            return;
        }
        // 绑定后的样貌（主人名字 + 手里的花）不管主人在不在打架、是不是观战都保持
        applyBoundLook(golem, owner);
        if (!owner.isAlive() || owner.isSpectator()) {
            return;
        }
        if (owner.level() != level) {
            // 主人换了维度（进副本 / 撤离回主世界）：脱战之后跟过去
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
     * 玩家一走旧区块可能很快卸载 → 先把 {@link #TRACKED} 记的坐标所在区块载回来再取实体；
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
            IronGolem golem = loadTracked(from, entry.getKey(), t.pos());
            if (golem == null || inCombat(golem)) {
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

    /** 按记下的位置把区块强载回来再取实体，取到且还活着、还绑着才算数。 */
    private static IronGolem loadTracked(ServerLevel level, UUID uuid, BlockPos pos) {
        level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        Entity entity = level.getEntity(uuid);
        return entity instanceof IronGolem golem && golem.isAlive() && isBound(golem) ? golem : null;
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
        if (recentHit(now, golem.getLastHurtByMobTimestamp())
                || recentHit(now, golem.getLastHurtMobTimestamp())) {
            return true;
        }
        return golem.getRemainingPersistentAngerTime() > 0;
    }

    /**
     * 这次出手/挨打还在 3 秒余量内吗。注意 tickCount 不落盘（读档 / 跨维度 restoreFrom 从 0 起），
     * 而 lastHurtByMobTimestamp（NBT HurtByTimestamp）会被带回来 → 时间戳比 tickCount 还大时是旧戳，不算（D-168 修）。
     */
    private static boolean recentHit(int now, int timestamp) {
        return timestamp > 0 && now >= timestamp && now - timestamp < COMBAT_GRACE_TICKS;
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
     * D-168 修：区块卸载了的铁傀儡不在 ticking 列表里，按 TRACKED 记的坐标强载区块再捞出来。
     */
    public static void evacuate(MinecraftServer server, ResourceKey<Level> key) {
        ServerLevel doomed = server.getLevel(key);
        if (doomed == null) {
            return;
        }
        List<IronGolem> golems = new ArrayList<>();
        Set<UUID> seen = new HashSet<>();
        for (Entity entity : doomed.getAllEntities()) {
            if (entity instanceof IronGolem golem && golem.isAlive() && isBound(golem)) {
                golems.add(golem);
                seen.add(golem.getUUID());
            }
        }
        for (Map.Entry<UUID, Track> entry : new ArrayList<>(TRACKED.entrySet())) {
            Track t = entry.getValue();
            if (!t.dim().equals(key) || seen.contains(entry.getKey())) {
                continue;
            }
            IronGolem golem = loadTracked(doomed, entry.getKey(), t.pos());
            if (golem != null) {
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

    // ---- 传送落点 ----

    /** 在主人周围 3 格内找个落点传过去（同维度 / 跨维度都走这里）。 */
    private static boolean teleportNear(IronGolem golem, ServerPlayer owner) {
        return teleportNear(golem, (ServerLevel) owner.level(), owner.blockPosition());
    }

    /** 在 origin 周围 3 格内找个「脚下实心、三格空气」的落点（铁傀儡 2.7 格高）传送过去。 */
    private static boolean teleportNear(IronGolem golem, ServerLevel level, BlockPos origin) {
        BlockPos spot = findSpotNear(level, origin, true);
        if (spot == null) {
            return false;
        }
        return golem.teleportTo(level, spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D,
                Set.<RelativeMovement>of(), golem.getYRot(), golem.getXRot());
    }

    /** 铁傀儡碰撞箱宽 1.4 / 高 2.7（格）；落点按这个尺寸留余量，别让它贴墙挤进 in_wall。 */
    private static final double GOLEM_HALF_WIDTH = 0.65D;
    private static final double GOLEM_HEIGHT = 2.7D;

    /**
     * 在 origin 周围 3 格内找一个「脚下实心 + 三格空气」的落脚点，找不到返回 null。
     * {@code skipOrigin} 时跳过 origin 那一格（不跟主人自己叠住，D-168 修）。
     *
     * <p>先按严格标准找（铁傀儡整个碰撞箱 {@code level.noCollision} 不碰任何方块，贴着墙 / 天花板的不算，
     * 避免传送进去卡墙掉血）；16 次尝试都找不到再退回只查三格空气的老标准。</p>
     */
    private static BlockPos findSpotNear(ServerLevel level, BlockPos origin, boolean skipOrigin) {
        BlockPos strict = scanSpotNear(level, origin, skipOrigin, true);
        return strict != null ? strict : scanSpotNear(level, origin, skipOrigin, false);
    }

    private static BlockPos scanSpotNear(ServerLevel level, BlockPos origin, boolean skipOrigin, boolean requireRoom) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int attempt = 0; attempt < 16; attempt++) {
            int dx = level.random.nextInt(7) - 3;
            int dz = level.random.nextInt(7) - 3;
            for (int dy = -2; dy <= 2; dy++) {
                if (skipOrigin && dx == 0 && dz == 0 && dy == 0) {
                    continue;
                }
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
                if (requireRoom) {
                    double x = pos.getX() + 0.5D;
                    double y = pos.getY();
                    double z = pos.getZ() + 0.5D;
                    AABB box = new AABB(x - GOLEM_HALF_WIDTH, y, z - GOLEM_HALF_WIDTH,
                            x + GOLEM_HALF_WIDTH, y + GOLEM_HEIGHT, z + GOLEM_HALF_WIDTH);
                    // 铁傀儡碰撞箱和周围方块（相邻墙 / 低天花板）有交叠 → 会卡墙掉血，跳过这个点
                    if (!level.noCollision(box)) {
                        continue;
                    }
                }
                return pos.immutable();
            }
        }
        return null;
    }
}
