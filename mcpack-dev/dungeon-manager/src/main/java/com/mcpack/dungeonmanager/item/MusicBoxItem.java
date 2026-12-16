package com.mcpack.dungeonmanager.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/**
 * 走调八音盒（D-093）：Curios「护符」槽饰品，走动时放一段滑稽小调，站住就停。
 *
 * <p>物品本身没有逻辑（没有右键、没有事件），只负责挂到 curios:charm 标签里；
 * 响不响、多高音由服务端 {@code TrinketMusicServer} 每 3 tick 算移动速度下发，
 * 客户端 {@code ClientTrinketMusic} 给每个附近的佩戴者起一条循环音轨。</p>
 */
public class MusicBoxItem extends Item {

    public MusicBoxItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip,
            TooltipFlag flag) {
        tooltip.add(Component.translatable("item.dungeonmanager.music_box.tooltip")
                .withStyle(ChatFormatting.GRAY));
    }
}
