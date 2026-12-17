package com.mcpack.manabar.client;

import com.mcpack.manabar.Manabar;
import com.mcpack.manabar.ManabarClientConfig;
import com.unifiedmana.client.ClientManaData;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;

/**
 * The replacement mana bar (client only).
 *
 * <p>Drawn over the HUD as a slim horizontal bar centred above the vanilla status rows, with an
 * optional "current / max" readout. Hidden while the pool is full and has not changed for the
 * configured delay. It reads Unified Mana's synced client data ({@code ClientManaData}) — this mod
 * does not keep a mana value of its own, so any mod or addon feeding the shared pool gets the same
 * bar for free.</p>
 *
 * <p>Unified Mana's own bar is suppressed by {@code ManaHudLayerMixin} when
 * {@code hud.replace_unified_bar} is true; when that option is false this layer draws nothing.</p>
 */
public final class ClientManaHud implements LayeredDraw.Layer {
    private static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath(Manabar.MODID, "mana_bar");

    private static final int BAR_WIDTH = 92;
    private static final int BAR_HEIGHT = 4;
    /** Default Y: guiHeight - 58 — above the health/food/armour rows, clear of the hotbar. */
    private static final int BASE_Y_FROM_BOTTOM = 58;

    private static final int COLOR_BORDER = 0xCC000000;
    private static final int COLOR_TRACK = 0xF0151722;
    private static final int COLOR_FILL = 0xFF58C7F3;
    private static final int COLOR_FILL_LOW = 0xFFFF6B6B;
    private static final int COLOR_FILL_SILENCED = 0xFF6B7280;
    private static final int COLOR_GLOSS = 0x40FFFFFF;
    private static final int COLOR_TEXT = 0xFFDDEFFB;
    private static final int COLOR_TEXT_LOW = 0xFFFFB4B4;

    public static void onRegisterGuiLayers(RegisterGuiLayersEvent event) {
        event.registerAboveAll(LAYER_ID, new ClientManaHud());
    }

    @Override
    public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        if (!ManabarClientConfig.REPLACE_UNIFIED_BAR.get()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui || !ClientManaData.isInitialized()) {
            return;
        }
        double max = ClientManaData.getMaxUmp();
        if (max <= 0.0) {
            return;
        }
        double current = ClientManaData.getCurrentUmp();
        double ratio = Math.max(0.0, Math.min(1.0, ClientManaData.getRatio()));
        boolean silenced = ClientManaData.isSilenced();
        boolean full = current >= max - 1.0e-6;
        if (ManabarClientConfig.HIDE_WHEN_FULL.get() && !silenced && full
                && ClientManaData.getMillisSinceChange()
                        >= ManabarClientConfig.HIDE_WHEN_FULL_DELAY_SECONDS.get() * 1000L) {
            return;
        }

        int x = (graphics.guiWidth() - BAR_WIDTH) / 2 + ManabarClientConfig.OFFSET_X.get();
        int y = graphics.guiHeight() - BASE_Y_FROM_BOTTOM + ManabarClientConfig.OFFSET_Y.get();
        int fillWidth = (int) Math.round(BAR_WIDTH * ratio);

        boolean low = !silenced && ratio <= 0.25;
        int fillColor = silenced ? COLOR_FILL_SILENCED : (low ? COLOR_FILL_LOW : COLOR_FILL);

        // 1px dark frame, dark track, fill with a 1px top gloss.
        graphics.fill(x - 1, y - 1, x + BAR_WIDTH + 1, y + BAR_HEIGHT + 1, COLOR_BORDER);
        graphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, COLOR_TRACK);
        if (fillWidth > 0) {
            graphics.fill(x, y, x + fillWidth, y + BAR_HEIGHT, fillColor);
            graphics.fill(x, y, x + fillWidth, y + 1, COLOR_GLOSS);
        }

        if (ManabarClientConfig.SHOW_NUMERIC_VALUE.get()) {
            String text = Math.round(current) + "/" + Math.round(max);
            float scale = 0.75F;
            int textX = x + BAR_WIDTH + 6;
            int textY = y - 2;
            graphics.pose().pushPose();
            graphics.pose().scale(scale, scale, 1.0F);
            graphics.drawString(mc.font, text,
                    Math.round(textX / scale), Math.round(textY / scale),
                    low ? COLOR_TEXT_LOW : COLOR_TEXT, true);
            graphics.pose().popPose();
        }
    }
}
