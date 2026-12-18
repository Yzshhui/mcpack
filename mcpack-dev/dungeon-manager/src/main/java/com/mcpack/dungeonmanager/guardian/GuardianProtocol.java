package com.mcpack.dungeonmanager.guardian;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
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
import net.minecraft.world.level.block.state.BlockState;

/**
 * 村民的守护协议：玩家造的铁傀儡绑定到一个玩家之后会跟着他走（狗 AI：近处跟、掉队远了传送到身边），
 * 血量掉到「上限 - 25」以下时自动吃主人背包里一块铁锭回 25 点血，代价是血量上限永久 -1。
 *
 * <p>绑定记在铁傀儡自己的持久 NBT 上（{@link #OWNER_KEY} = 主人 UUID），不存物品。
 * 绑定后的铁傀儡在 {@code hostileGolems} 副本里不会再被拉成敌对（见 RaidTimeoutHandler.angerIronGolems）。</p>
 */
public final class GuardianProtocol {

    /** 铁傀儡持久 NBT 上的主人键。 */
    public static final String OWNER_KEY = "dungeonmanager:guardian_owner";

    /** 跟随停下的距离（格）与掉队后传送到主人身边的距离（格）。 */
    private static final double FOLLOW_STOP = 3.0D;
    private static final double TELEPORT_DIST = 16.0D;

    /** 修复：血量 ≤ 上限 - 25 时触发，消耗 1 块铁锭回 25 点血，然后上限 -1。 */
    private static final float REPAIR_TRIGGER_GAP = 25.0F;
    private static final float REPAIR_HEAL = 25.0F;

    /** 每 10 tick（0.5 秒）跑一轮跟随 / 修复检查。 */
    private static final int TICK_INTERVAL = 10;

    private GuardianProtocol() {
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
     * 右键铁傀儡：签协议。成功返回 true（调用方负责扣道具）。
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
        for (ServerLevel level : server.getAllLevels()) {
            for (Entity entity : level.getAllEntities()) {
                if (!(entity instanceof IronGolem golem) || !golem.isAlive()) {
                    continue;
                }
                UUID ownerId = ownerOf(golem);
                if (ownerId == null) {
                    continue;
                }
                ServerPlayer owner = server.getPlayerList().getPlayer(ownerId);
                if (owner == null || owner.level() != golem.level()
                        || !owner.isAlive() || owner.isSpectator()) {
                    continue;
                }
                repairIfNeeded(golem, owner);
                follow(golem, owner);
            }
        }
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

    /** 狗 AI 的简化版：打架优先；离得远跟上去，掉队超过 16 格传送到主人身边。 */
    private static void follow(IronGolem golem, ServerPlayer owner) {
        LivingEntity target = golem.getTarget();
        if (target != null && target.isAlive()) {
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

    /** 在主人周围 3 格内找个「脚下实心、两格空气」的落点传送过去。 */
    private static boolean teleportNear(IronGolem golem, ServerPlayer owner) {
        ServerLevel level = (ServerLevel) owner.level();
        BlockPos origin = owner.blockPosition();
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int attempt = 0; attempt < 12; attempt++) {
            int dx = level.random.nextInt(7) - 3;
            int dz = level.random.nextInt(7) - 3;
            for (int dy = -2; dy <= 2; dy++) {
                pos.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                if (!level.isInWorldBounds(pos)) {
                    continue;
                }
                BlockState below = level.getBlockState(pos.below());
                if (!below.isFaceSturdy(level, pos.below(), Direction.UP)) {
                    continue;
                }
                if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) {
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
