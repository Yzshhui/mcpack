package com.mcpack.dungeonmanager.item;

import com.mcpack.dungeonmanager.dimension.RaidDimensionFactory;
import com.mcpack.dungeonmanager.dimension.RaidDimensions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * 撤离遥控器：仅创造模式可获得（不给配方、不挂掉落，只在创造物品栏里）。
 * 在副本维度里右键 = 撤离回主世界并销毁这个维度。
 */
public class RaidRemoteItem extends Item {

    public RaidRemoteItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            if (RaidDimensions.isRaidDimension(level.dimension())) {
                var server = serverPlayer.server;
                if (server != null) {
                    RaidDimensionFactory.remove(server, level.dimension());
                }
            }
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }
}
