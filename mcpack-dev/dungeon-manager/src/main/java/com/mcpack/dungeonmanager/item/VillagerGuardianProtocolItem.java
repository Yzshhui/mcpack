package com.mcpack.dungeonmanager.item;

import com.mcpack.dungeonmanager.guardian.GuardianProtocol;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.IronGolem;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 村民的守护协议：对着玩家造的铁傀儡右键 → 和它立约（扣掉这张协议，创造模式不扣）。
 * 立约之后铁傀儡会跟着主人走；血量掉到上限-25 时自动吃主人背包一块铁锭回 25 点血，上限 -1。
 */
public class VillagerGuardianProtocolItem extends Item {

    public VillagerGuardianProtocolItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
            InteractionHand hand) {
        if (!(target instanceof IronGolem golem) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        if (GuardianProtocol.tryBind(serverPlayer, golem) && !serverPlayer.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
            TooltipFlag flag) {
        tooltip.add(Component.translatable("item.dungeonmanager.villager_guardian_protocol.tooltip")
                .withStyle(ChatFormatting.GRAY));
    }
}
