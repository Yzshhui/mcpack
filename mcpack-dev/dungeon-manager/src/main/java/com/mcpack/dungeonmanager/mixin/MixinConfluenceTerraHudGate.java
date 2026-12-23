package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * D-258：汇流的泰拉风血条 / 饱食度 HUD（{@code TerraStyleHealthHud} / {@code TerraStyleFoodHud}）
 * 只在泰拉瑞亚维度里画。
 *
 * <p>配置 {@code [HUD.Health] terraStyleHealth} 与 {@code [HUD.Food] terraStyleFood} 现在是全局开的
 * （不然泰拉维度里换不了图标，见 {@code MixinConfluenceHudUncancel} 把非泰拉维度的原版图层翻回来）。
 * 这里把这两个替代层在非泰拉维度取消，主世界照旧是原版心 / 鸡腿。</p>
 *
 * <p>{@code targets} 写成两个类名；卸汇流时记得删本条。同类作法见 {@code MixinConfluenceManaHudGate}。</p>
 */
@Mixin(targets = {
        "org.confluence.mod.client.gui.hud.TerraStyleHealthHud",
        "org.confluence.mod.client.gui.hud.TerraStyleFoodHud"}, remap = false)
public abstract class MixinConfluenceTerraHudGate {

    @Inject(method = "render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void dungeonmanager$hideTerraHudOutsideTerraria(GuiGraphics graphics, DeltaTracker deltaTracker,
            CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && !RaidContentGuard.isTerrariaDimension(minecraft.level.dimension())) {
            ci.cancel();
        }
    }
}
