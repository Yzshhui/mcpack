package com.mcpack.dungeonmanager.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 引魂灯（D-089 / D-091）：商店售卖的道具，取代 D-073 的复活图腾。
 * 队友阵亡时灯里的星会亮起（客户端按状态给星染色）；手持时前方箭头指向队友墓碑；
 * 墓碑 10 格内右键一下 → 星从手里飞向墓碑，落地满血救起队友。
 *
 * <p>耐久 1（D-091）：用一次耐久打空，星消失（模型 overrides 走 minecraft:damaged → 空灯），
 * 道具作废但留在背包里当个记号；耐久条常显（金 / 用后红）。</p>
 */
public class SoulLanternItem extends Item {

    public SoulLanternItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
            TooltipFlag flag) {
        tooltip.add(Component.translatable("item.dungeonmanager.soul_lantern.tooltip")
                .withStyle(ChatFormatting.GRAY));
        if (stack.getDamageValue() >= stack.getMaxDamage()) {
            tooltip.add(Component.translatable("item.dungeonmanager.soul_lantern.spent")
                    .withStyle(ChatFormatting.RED));
        }
    }

    /** 耐久条常显：一眼看出这是一次性的。 */
    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    /** 耐久条颜色：有星（还能用）暖金，星没了（作废）红。 */
    @Override
    public int getBarColor(ItemStack stack) {
        return stack.getDamageValue() >= stack.getMaxDamage() ? 0xFF5555 : 0xFFE9A8;
    }
}
