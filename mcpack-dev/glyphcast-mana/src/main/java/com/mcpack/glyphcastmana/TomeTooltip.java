package com.mcpack.glyphcastmana;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * 法术书的悬浮说明（D-135）：这本书干什么用的（世界规则之钥 / 右键翻开 / 画歪了哑火）。
 *
 * <p>只对 {@code glyphcast:spell_tome} 生效；文案在 {@code assets/glyphcastmana/lang/*.json} 的
 * {@code tooltip.glyphcastmana.spell_tome.*}。物品先查一次注册表缓存住，之后每次悬浮就是一次引用比较。</p>
 */
@EventBusSubscriber(modid = GlyphcastMana.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class TomeTooltip {
    private static final ResourceLocation TOME_ID =
            ResourceLocation.fromNamespaceAndPath("glyphcast", "spell_tome");

    /** 懒缓存：第一次用到时查注册表，之后直接比对象引用。 */
    private static Item tome;

    private TomeTooltip() {
    }

    private static boolean isTome(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        Item cached = tome;
        if (cached == null) {
            cached = BuiltInRegistries.ITEM.get(TOME_ID);
            if (cached == Items.AIR) {
                return false;
            }
            tome = cached;
        }
        return stack.is(cached);
    }

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        if (!isTome(event.getItemStack())) {
            return;
        }
        List<Component> lines = event.getToolTip();
        lines.add(Component.translatable("tooltip.glyphcastmana.spell_tome.1").withStyle(ChatFormatting.GOLD));
        lines.add(Component.translatable("tooltip.glyphcastmana.spell_tome.2").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.glyphcastmana.spell_tome.3").withStyle(ChatFormatting.GRAY));
        lines.add(Component.translatable("tooltip.glyphcastmana.spell_tome.4").withStyle(ChatFormatting.DARK_GRAY));
    }
}
