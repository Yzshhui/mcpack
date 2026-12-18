package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.DungeonManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.minecraft.client.color.item.ItemColor;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(modid = DungeonManager.MODID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientEvents {

    private ClientEvents() {
    }

    @SubscribeEvent
    public static void registerScreens(RegisterMenuScreensEvent event) {
        event.register(DungeonManager.RAID_MENU.get(), RaidPortalScreen::new);
        event.register(DungeonManager.QUARTERMASTER_MENU.get(), QuartermasterScreen::new);
    }

    /** 引魂灯（D-089）：灯芯星（模型里 tintindex 1 的面）按状态染色——队友阵亡、墓碑坐标在手上有效时亮起（暖金），否则暗蓝灰。 */
    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        ItemColor star = (stack, tintIndex) -> {
            if (tintIndex != 1) {
                return 0xFFFFFF;
            }
            // 1.21.1 的 ItemRenderer.renderQuadList 用 FastColor.ARGB32 拆 alpha，返回值必须带 0xFF 前缀；
            // 只写 RGB（如 0x8C9CBF）alpha=0 → 星整个透明看不见（实测踩过）。
            return ClientRaidGrave.current() != null ? 0xFFFFE9A8 : 0xFF8C9CBF;
        };
        event.register(star, DungeonManager.SOUL_LANTERN.get());
    }
}
