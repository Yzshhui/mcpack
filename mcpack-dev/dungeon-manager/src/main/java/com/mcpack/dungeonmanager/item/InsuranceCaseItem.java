package com.mcpack.dungeonmanager.item;

import com.mcpack.dungeonmanager.dimension.RaidInsurance;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/**
 * 保险匣（D-096）：一次性道具。在副本维度里右键，把<b>另一只手</b>拿着的那一组物品送出副本——
 * 立刻从背包里消失、记进主世界存档的寄存账上，等玩家回到主世界（撤离 / 阵亡重生 / 被送出）时
 * 一并到手；这一局后面死了也不丢。只收一组，背包和装着东西的容器不收（见 {@link RaidInsurance#isInsurable}）。
 *
 * <p>用掉一个匣子（创造模式不扣）。主手/副手都行：哪只手拿着匣子，就送另一只手里的那组。</p>
 */
public class InsuranceCaseItem extends Item {

    public InsuranceCaseItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player instanceof ServerPlayer serverPlayer) {
            RaidInsurance.insure(serverPlayer, hand, stack);
        }
        // 客户端也返回 success：别再让客户端去试另一只手的 use（双端各发一次会重复触发）
        return InteractionResultHolder.success(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
            TooltipFlag flag) {
        tooltip.add(Component.translatable("item.dungeonmanager.insurance_case.tooltip")
                .withStyle(ChatFormatting.GRAY));
    }
}
