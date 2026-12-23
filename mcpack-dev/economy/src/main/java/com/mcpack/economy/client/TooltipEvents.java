package com.mcpack.economy.client;

import com.mcpack.economy.EconomyMod;
import com.mcpack.economy.PriceTable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

/**
 * 物品提示框追加一行回收价（D-072）：跟回收终端同一份 {@link PriceTable}、同一个 /reload，
 * 显示的就是 terminal 会付的到手价（含五折与耐久折价）。0 价 / 带内容物容器不显示。
 */
@EventBusSubscriber(modid = EconomyMod.MODID, value = Dist.CLIENT)
public final class TooltipEvents {

    private TooltipEvents() {
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (stack.isEmpty() || !PriceTable.isSellable(stack)) {
            return;
        }
        long price = PriceTable.stackSell(stack);
        if (price <= 0) {
            return;
        }
        // D-243：显示这一组能卖多少（整组结算向上取整），单件 0.5 的台阶/木棍不再显示成 1
        String key = stack.getCount() > 1
                ? "tooltip.mcpack_economy.recycle_price_stack"
                : "tooltip.mcpack_economy.recycle_price";
        Component amount = Component.literal(String.valueOf(price)).withStyle(ChatFormatting.GOLD);
        if (stack.getCount() > 1) {
            event.getToolTip().add(Component.translatable(key, amount,
                    Component.literal(String.valueOf(stack.getCount()))).withStyle(ChatFormatting.DARK_GRAY));
        } else {
            event.getToolTip().add(Component.translatable(key, amount).withStyle(ChatFormatting.DARK_GRAY));
        }
    }
}
