package com.mcpack.glyphcastmana.client;

import com.glyphcast.client.DrawingController;
import com.glyphcast.client.GlyphKeys;
import com.mcpack.glyphcastmana.GlyphcastMana;
import com.mcpack.glyphcastmana.net.ManaDeniedPayload;
import com.mcpack.glyphcastmana.net.StrokeChargePayload;
import java.lang.reflect.Method;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Client side of the drawing cost.
 *
 * <p>Glyphcast draws entirely on the client: {@code DrawingController} is in the DRAWING mode while
 * the hand is detached and starts a new stroke whenever the draw key is newly pressed after a short
 * arming delay. We watch the same public state ({@code DrawingController.mode()} and
 * {@code GlyphKeys.input.drawDown()}) and ask the server to charge one stroke per pen-down. The
 * server decides; if the shared mana pool cannot cover it, {@link #onDenied} aborts the drawing.</p>
 */
@EventBusSubscriber(modid = GlyphcastMana.MODID, value = Dist.CLIENT)
public final class ClientDrawingGuard {
    /** Same arming delay Glyphcast uses before a held draw key turns into a new stroke (seconds). */
    private static final double STROKE_DELAY_SECONDS = 0.176;

    private static long modeStartNanos = -1L;
    private static boolean strokeCharged;
    private static Method cancelMethod;

    private ClientDrawingGuard() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null
                || DrawingController.mode() != DrawingController.Mode.DRAWING) {
            modeStartNanos = -1L;
            strokeCharged = false;
            return;
        }
        long now = System.nanoTime();
        if (modeStartNanos < 0L) {
            modeStartNanos = now;
        }
        boolean down = mc.screen == null && GlyphKeys.input != null && GlyphKeys.input.drawDown();
        if (!down) {
            strokeCharged = false;
            return;
        }
        if (strokeCharged) {
            return;
        }
        if ((now - modeStartNanos) / 1.0e9 < STROKE_DELAY_SECONDS) {
            return;
        }
        strokeCharged = true;
        PacketDistributor.sendToServer(StrokeChargePayload.INSTANCE);
    }

    /** Server could not pay for the new stroke: abort the drawing and say so on the action bar. */
    public static void onDenied(ManaDeniedPayload payload) {
        cancelDrawing();
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            mc.player.displayClientMessage(
                    Component.translatable("message.glyphcastmana.draw_interrupted",
                                    fmt(payload.requiredUmp()), fmt(payload.currentUmp()))
                            .withStyle(ChatFormatting.RED),
                    true);
        }
        // Do not re-charge the same held key press while the pool is still empty.
        strokeCharged = true;
    }

    /** 取消 Glyphcast 正在进行的绘制（D-129：能力门关掉时用）。 */
    static void cancelGlyphcastDrawing() {
        cancelDrawing();
    }

    /** Calls Glyphcast's package-private {@code DrawingController.cancel()} without touching its jar. */
    private static void cancelDrawing() {
        try {
            if (cancelMethod == null) {
                cancelMethod = DrawingController.class.getDeclaredMethod("cancel");
                cancelMethod.setAccessible(true);
            }
            cancelMethod.invoke(null);
        } catch (ReflectiveOperationException e) {
            GlyphcastMana.LOGGER.warn("could not cancel the ongoing Glyphcast drawing", e);
        }
    }

    private static String fmt(double value) {
        if (Math.abs(value - Math.rint(value)) < 1.0e-6) {
            return Long.toString(Math.round(value));
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
