package com.mcpack.dungeonmanager.item;

import com.mcpack.dungeonmanager.dimension.RaidPair;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * 连结石（D-058）：对着另一个玩家使用 → 扣掉一个、发出连结请求；
 * 对方 60 秒内空手右键你确认，下一局两人一起进同一个副本。
 */
public class PairLinkItem extends Item {

    public PairLinkItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
            InteractionHand hand) {
        if (!(player instanceof ServerPlayer from) || !(target instanceof ServerPlayer to)) {
            return InteractionResult.PASS;
        }
        // D-104：对方（to）正等着我（from）的连结确认时，手里拿着连结石右键他 = 同意，不扣自己的石头
        if (RaidPair.confirm(from, to)) {
            return InteractionResult.sidedSuccess(player.level().isClientSide());
        }
        if (RaidPair.request(from, to) && !from.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide());
    }
}
