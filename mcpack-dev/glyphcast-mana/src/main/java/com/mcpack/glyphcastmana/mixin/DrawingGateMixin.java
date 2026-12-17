package com.mcpack.glyphcastmana.mixin;

import com.glyphcast.client.DrawingController;
import com.mcpack.glyphcastmana.client.ClientAbilityGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 客户端能力门（D-129）：没激活 glyphcast 时，直接吞掉 {@code DrawingController.onClientTickEnd}
 * 这一 tick 的全部输入处理（V / 按住左键 / 右键 / K），把 queued 点击清掉，正在画的取消。
 *
 * <p>这样没装备世界规则之钥时按键不会进入绘制态、也不占键位，别的 mod 的同一按键才能正常用它。</p>
 */
@Mixin(DrawingController.class)
public abstract class DrawingGateMixin {
    @Inject(method = "onClientTickEnd", at = @At("HEAD"), cancellable = true)
    private static void glyphcastmana$gateTick(CallbackInfo ci) {
        if (ClientAbilityGate.unlocked()) {
            return;
        }
        ClientAbilityGate.drainQueuedClicks();
        ClientAbilityGate.cancelDrawingIfNeeded();
        ci.cancel();
    }
}
