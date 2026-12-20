package com.mcpack.dungeonmanager.item;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockDropsEvent;

/**
 * 资本的镰刀（D-167 补，2026-12-20 用户定）：连锁收完一大片时，所有掉落物统一落到玩家脚下，
 * 不用满地捡。
 *
 * <p>实现：镰刀循环期间 {@link #begin(ServerPlayer)} 记下当前玩家和落点，NeoForge 的
 * {@code BlockDropsEvent}（每个方块掉落时触发，由 {@code ServerPlayerGameMode.destroyBlock} 走
 * 正常破坏路径触发）里把本局产生的 ItemEntity 直接挪到脚下并清掉随机初速度；循环结束
 * {@link #end()} 清标记。只对当前拿镰刀那个玩家生效，不碰别的掉落。</p>
 */
@EventBusSubscriber(modid = DungeonManager.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class ScytheDropsEvents {

    private static ServerPlayer collector;
    private static Vec3 dropAt;

    private ScytheDropsEvents() {
    }

    public static void begin(ServerPlayer player) {
        collector = player;
        dropAt = player.position();
    }

    public static void end() {
        collector = null;
        dropAt = null;
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onBlockDrops(BlockDropsEvent event) {
        ServerPlayer player = collector;
        Vec3 target = dropAt;
        if (player == null || target == null) {
            return;
        }
        if (event.getLevel().isClientSide() || event.getBreaker() != player) {
            return;
        }
        for (ItemEntity drop : event.getDrops()) {
            drop.setPos(target.x, target.y + 0.1D, target.z);
            drop.setDeltaMovement(Vec3.ZERO);
        }
    }
}
