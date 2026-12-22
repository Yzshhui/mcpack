package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.client.ClientAbilityCore;
import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import java.lang.reflect.Field;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 汇流在玩家背包界面左侧塞的那个「额外物品栏」按钮（坐骑 / 矿车 / 抓钩 / 箭矢 / 钱币槽：
 * {@code ExtraInventoryScreen}），只在泰拉瑞亚维度里、或者玩家插着 {@code confluence} 世界规则之钥时
 * 才应该出现。其它情况下把按钮本身设为不可见（{@link AbstractWidget#visible}），既挡住渲染也挡住点击。
 *
 * <p>识别方式：{@code InventoryScreen} 自己没有 Button 类型的字段，它那个按钮是 `@Unique` 加进去的
 * {@code Button} 字段 —— 反射找「类型是 Button 的声明字段」即得，不用编译期依赖它的类。</p>
 */
@Mixin(InventoryScreen.class)
public abstract class MixinInventoryScreenHideExtraButton {

    private static Field dungeonmanager$extraButtonField;
    private static boolean dungeonmanager$extraButtonSearched;

    @Inject(method = "init", at = @At("TAIL"))
    private void dungeonmanager$hideExtraButton(CallbackInfo ci) {
        dungeonmanager$applyButtonVisibility();
    }

    @Inject(method = "render", at = @At("HEAD"))
    private void dungeonmanager$keepExtraButtonHidden(net.minecraft.client.gui.GuiGraphics graphics, int mouseX,
            int mouseY, float partialTick, CallbackInfo ci) {
        dungeonmanager$applyButtonVisibility();
    }

    private void dungeonmanager$applyButtonVisibility() {
        Minecraft mc = Minecraft.getInstance();
        boolean terraria = mc.level != null && RaidContentGuard.isTerrariaDimension(mc.level.dimension());
        boolean keyed = ClientAbilityCore.isActive("confluence");
        boolean wantVisible = terraria || keyed;
        Button button = dungeonmanager$extraButton();
        if (button == null) {
            return;
        }
        if (button.visible != wantVisible) {
            button.visible = wantVisible;
            if (!wantVisible) {
                DungeonManager.LOGGER.debug("[dungeonmanager] hid confluence extra inventory button");
            }
        }
    }

    private Button dungeonmanager$extraButton() {
        if (!dungeonmanager$extraButtonSearched) {
            dungeonmanager$extraButtonSearched = true;
            for (Field f : InventoryScreen.class.getDeclaredFields()) {
                if (Button.class.isAssignableFrom(f.getType())) {
                    f.setAccessible(true);
                    dungeonmanager$extraButtonField = f;
                    break;
                }
            }
        }
        if (dungeonmanager$extraButtonField == null) {
            return null;
        }
        try {
            return (Button) dungeonmanager$extraButtonField.get(this);
        } catch (IllegalAccessException | IllegalArgumentException e) {
            return null;
        }
    }
}
