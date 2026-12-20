package com.mcpack.dungeonmanager.item;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.PitcherCropBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 资本的镰刀（D-167）：右键羊毛或成熟作物 → 把和它相连的一整片一起收走。
 *
 * <p>「相连」按六个方向逐格扩散，从点的那一格起算；只穿同类可收的方块（羊毛或成熟作物），
 * 中间隔了别的方块就断开。**不设块数上限、不限半径**——连到哪算哪。
 * 收的方式是逐个走 {@code ServerPlayerGameMode.destroyBlock}——
 * 正常掉落、正常音效、正常过别的 mod 的破坏拦截，和玩家自己挖掉一模一样。</p>
 *
 * <p>耐久 1000（D-167 补，用户定）：每收掉一块扣 1 点，扣完镰刀消失、连锁停在当前那一块。
 * 潜行时不触发（留给别的右键交互）；没成熟、或者点到的既不是羊毛也不是作物，直接放行。</p>
 */
public class CapitalScytheItem extends Item {

    public CapitalScytheItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos origin = context.getClickedPos();
        // 潜行 = 不当镰刀用；点的不是羊毛 / 成熟作物也放行
        if (player.isShiftKeyDown() || !isHarvestable(level.getBlockState(origin))) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        List<BlockPos> chain = collectChain(origin,
                pos -> isHarvestable(level.getBlockState(pos)));
        ItemStack stack = context.getItemInHand();
        EquipmentSlot slot = context.getHand() == InteractionHand.MAIN_HAND
                ? EquipmentSlot.MAINHAND
                : EquipmentSlot.OFFHAND;
        // 2026-12-20：连锁收下来的掉落物统一落到玩家脚下（ScytheDropsEvents 在 BlockDropsEvent 里挪）
        ScytheDropsEvents.begin(serverPlayer);
        try {
            for (BlockPos pos : chain) {
                if (stack.isEmpty()) {
                    break; // 耐久扣完了，连锁停在这
                }
                if (serverPlayer.gameMode.destroyBlock(pos)) {
                    // 每收掉一块扣 1 点耐久（创造模式 ItemStack.hurtAndBreak 自己跳过、不扣）
                    stack.hurtAndBreak(1, serverPlayer, slot);
                }
            }
        } finally {
            ScytheDropsEvents.end();
        }
        player.swing(context.getHand());
        return InteractionResult.SUCCESS;
    }

    /**
     * 从 {@code origin} 起按六邻接扩散，把 {@code harvestable} 为真的连成一片收集出来。
     * 不设块数上限、不限半径（走到哪算哪）。纯逻辑，不碰世界，离线也能跑。
     */
    public static List<BlockPos> collectChain(BlockPos origin, Predicate<BlockPos> harvestable) {
        List<BlockPos> out = new ArrayList<>();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        seen.add(origin);
        queue.add(origin);
        while (!queue.isEmpty()) {
            BlockPos cur = queue.poll();
            out.add(cur);
            for (Direction dir : Direction.values()) {
                BlockPos next = cur.relative(dir);
                if (!seen.add(next)) {
                    continue;
                }
                if (harvestable.test(next)) {
                    queue.add(next);
                }
            }
        }
        return out;
    }

    /** 镰刀能收的方块：羊毛（任意颜色）或成熟作物。 */
    public static boolean isHarvestable(BlockState state) {
        if (state.is(BlockTags.WOOL)) {
            return true;
        }
        Block block = state.getBlock();
        if (block instanceof CropBlock crop) {
            return crop.isMaxAge(state);
        }
        // 瓶子草是双格高、自己一套 age（不继承 CropBlock），成熟 = AGE 4；
        // 火把花的作物长到顶就变成 minecraft:torchflower 那朵花（FlowerBlock），不是 CropBlock
        if (block instanceof PitcherCropBlock) {
            return state.getValue(PitcherCropBlock.AGE) >= PitcherCropBlock.MAX_AGE;
        }
        if (block == Blocks.TORCHFLOWER) {
            return true;
        }
        if (block instanceof NetherWartBlock) {
            return state.getValue(NetherWartBlock.AGE) >= 3;
        }
        if (block instanceof CocoaBlock) {
            return state.getValue(CocoaBlock.AGE) >= 2;
        }
        return block == Blocks.MELON || block == Blocks.PUMPKIN || block == Blocks.SUGAR_CANE;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
            TooltipFlag flag) {
        tooltip.add(Component.translatable("item.dungeonmanager.capital_scythe.tooltip")
                .withStyle(ChatFormatting.GRAY));
    }
}
