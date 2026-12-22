package com.mcpack.hydraheart;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 九头蛇心脏：从冰火传说（Ice and Fire: Dragons, LGPL-3.0，AlexModGuy/Ice_and_Fire）单独搬过来的一件物品。
 * 原版行为：放在快捷栏（0-8 槽）里时，按已损失血量给自己挂生命恢复（最高 IV，900 tick）。
 */
@Mod(HydraHeart.MODID)
public class HydraHeart {
    public static final String MODID = "hydraheart";

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    public static final DeferredItem<Item> HYDRA_HEART =
            ITEMS.register("hydra_heart", () -> new ItemHydraHeart(new Item.Properties().stacksTo(1)));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("hydraheart",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.hydraheart"))
                    .icon(() -> new ItemStack(HYDRA_HEART.get()))
                    .displayItems((parameters, output) -> output.accept(HYDRA_HEART.get()))
                    .build());

    public HydraHeart(IEventBus modBus) {
        ITEMS.register(modBus);
        TABS.register(modBus);
    }
}
