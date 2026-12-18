package com.mcpack.dungeonmanager.item;

import com.mcpack.dungeonmanager.DungeonManager;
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
 * 村民的守护协议：对着玩家造的铁傀儡右键 → 和它立约（这一张协议变成「已立约」那一张，不能再立第二次）。
 * 立约之后铁傀儡会跟着主人走；血量掉到上限-25 时自动吃主人背包一块铁锭回 25 点血，上限 -1。
 *
 * <p>D-162（2026-12-19 用户）：一张协议只立一次约——立约成功就把手里这张换成
 * {@code villager_guardian_protocol_bound}（名字/模型/提示都变），已立约的那张右键铁傀儡只说一句不能再用。</p>
 */
public class VillagerGuardianProtocolItem extends Item {

    /** true = 已立约的那一张（只是凭证，不能再立约）。 */
    private final boolean bound;

    public VillagerGuardianProtocolItem(Properties properties) {
        this(properties, false);
    }

    public VillagerGuardianProtocolItem(Properties properties, boolean bound) {
        super(properties);
        this.bound = bound;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
            InteractionHand hand) {
        if (!(target instanceof IronGolem golem) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        if (this.bound) {
            serverPlayer.displayClientMessage(
                    Component.translatable("gui.dungeonmanager.guardian_contract_spent"), true);
            return InteractionResult.sidedSuccess(player.level().isClientSide());
        }
        if (GuardianProtocol.tryBind(serverPlayer, golem)) {
            // 一张协议只立一次约：手里这张直接换成「已立约」版（创造模式也换，不能一张无限用）
            stack.shrink(1);
            ItemStack boundStack = new ItemStack(DungeonManager.VILLAGER_GUARDIAN_PROTOCOL_BOUND.get());
            if (!serverPlayer.getInventory().add(boundStack)) {
                serverPlayer.drop(boundStack, false);
            }
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
            TooltipFlag flag) {
        String key = this.bound
                ? "item.dungeonmanager.villager_guardian_protocol_bound.tooltip"
                : "item.dungeonmanager.villager_guardian_protocol.tooltip";
        tooltip.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
    }
}
