package com.mcpack.hydraheart;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

/** 搬运自 iceandfire 的 ItemHydraHeart，行为一致：只在服务端生效，快捷栏 0-8 槽。 */
public class ItemHydraHeart extends Item {
    private static final int DURATION = 900;

    public ItemHydraHeart(Properties properties) {
        super(properties);
    }

    @Override
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return !ItemStack.isSameItem(oldStack, newStack);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
        if (level.isClientSide() || !(entity instanceof Player player)) return;
        if (slot < 0 || slot > 8) return;
        float percentage = player.getHealth() / Math.max(1.0F, player.getMaxHealth());
        if (percentage >= 1.0F) return;
        int amplifier = 0;
        if (percentage < 0.05F) {
            amplifier = 5;
        } else if (percentage < 0.10F) {
            amplifier = 4;
        } else if (percentage < 0.25F) {
            amplifier = 3;
        } else if (percentage < 0.5F) {
            amplifier = 2;
        } else if (percentage < 0.75F) {
            amplifier = 1;
        }
        MobEffectInstance current = player.getEffect(MobEffects.REGENERATION);
        if (current == null || current.getAmplifier() < amplifier) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, DURATION, amplifier, true, false));
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.hydraheart.hydra_heart.desc_0").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("item.hydraheart.hydra_heart.desc_1").withStyle(ChatFormatting.GRAY));
    }
}
