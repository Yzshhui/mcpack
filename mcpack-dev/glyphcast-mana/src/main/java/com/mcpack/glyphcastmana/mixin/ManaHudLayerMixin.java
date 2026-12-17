package com.mcpack.glyphcastmana.mixin;

import com.mcpack.glyphcastmana.GlyphcastManaClientConfig;
import com.unifiedmana.client.ManaHudLayer;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Suppresses Unified Mana's own HUD layer when our replacement bar is enabled
 * ({@code hud.replace_unified_bar} in {@code glyphcastmana-client.toml}). The unified mana pool,
 * sync and everything else stay untouched — only its bar rendering is skipped.
 */
@Mixin(ManaHudLayer.class)
public abstract class ManaHudLayerMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void glyphcastmana$replaceUnifiedBar(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (GlyphcastManaClientConfig.REPLACE_UNIFIED_BAR.get()) {
            ci.cancel();
        }
    }
}
