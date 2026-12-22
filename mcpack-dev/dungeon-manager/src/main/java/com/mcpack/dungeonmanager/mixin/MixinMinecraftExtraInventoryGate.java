package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.client.ClientAbilityCore;
import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 汇流的「额外物品栏」界面（坐骑 / 矿车 / 抓钩 / 箭矢 / 钱币 / 饰品格）只在泰拉瑞亚维度里、
 * 或者玩家插着 {@code confluence} 世界规则之钥时才允许打开；其它维度点了不响应（客户端拦，不开界面）。
 *
 * <p>不直接摘它的按钮 widget：按钮是原版 {@code Button}、没有稳定的识别特征，误删容易连带别家按钮。
 * 这里拦「开界面」这个动作，语义一样且不碰别人的 UI。</p>
 */
@Mixin(Minecraft.class)
public abstract class MixinMinecraftExtraInventoryGate {

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void dungeonmanager$blockForeignExtraInventory(Screen screen, CallbackInfo ci) {
        if (screen == null) {
            return;
        }
        String className = screen.getClass().getName();
        if (!className.startsWith("org.confluence.mod.client.gui.container.ExtraInventoryScreen")) {
            return;
        }
        Minecraft mc = (Minecraft) (Object) this;
        boolean terraria = mc.level != null && RaidContentGuard.isTerrariaDimension(mc.level.dimension());
        boolean keyed = ClientAbilityCore.isActive("confluence");
        if (!terraria && !keyed) {
            ci.cancel();
            DungeonManager.LOGGER.debug("[dungeonmanager] blocked confluence extra inventory screen outside Terraria dimension");
        }
    }
}
