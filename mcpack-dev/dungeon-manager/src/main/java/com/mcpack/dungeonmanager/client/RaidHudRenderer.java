package com.mcpack.dungeonmanager.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.net.RaidAnnouncePayload;
import com.mcpack.dungeonmanager.net.RaidHudPayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderGuiEvent;

/**
 * 副本 HUD（客户端自己画）：
 *
 * <ul>
 *   <li>屏幕左侧竖排：剩余时间 + 每条撤离条件各占一行（原来一条 actionbar 横着挤，字糊成一片）</li>
 *   <li>进本报幕：原版 title 的字是 4 倍大，改不了倍数，所以自己画——1.8 倍、持续更久</li>
 * </ul>
 */
@EventBusSubscriber(modid = DungeonManager.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class RaidHudRenderer {

    /** 侧栏离屏幕左边缘的距离（像素）。 */
    private static final int MARGIN_X = 6;

    /** 侧栏文字离屏幕上下边缘的最小留白。 */
    private static final int MARGIN_Y = 8;

    /** 行间距（像素，1 倍字体高约 9）。 */
    private static final int LINE_GAP = 2;

    /** 倒计时和条件清单之间的空隙。 */
    private static final int SECTION_GAP = 5;

    /** 侧栏底色的透明度（0-255）。 */
    private static final int BACKDROP_ALPHA = 0x66;

    /** 报幕主标题缩放（原版 title 是 4.0）。 */
    private static final float ANNOUNCE_TITLE_SCALE = 1.8F;

    /** 报幕副标题缩放（原版 subtitle 是 2.0）。 */
    private static final float ANNOUNCE_SUB_SCALE = 1.0F;

    /** 报幕主标题中心点的纵向位置（屏幕高度的比例）。 */
    private static final float ANNOUNCE_Y_RATIO = 0.28F;

    private RaidHudRenderer() {
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options == null || minecraft.options.hideGui) {
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        renderSidePanel(minecraft, graphics);
        renderAnnounce(minecraft, graphics);
        renderPairPrompt(minecraft, graphics);
    }

    // ---- 左侧竖排：剩余时间 + 撤离条件 ----

    private static void renderSidePanel(Minecraft minecraft, GuiGraphics graphics) {
        RaidHudPayload hud = ClientRaidHud.current();
        if (hud == null) {
            return;
        }
        Font font = minecraft.font;
        List<Component> lines = new ArrayList<>();
        if (hud.mode() == RaidHudPayload.MODE_POD) {
            // D-261：泰拉长线副本 —— 撤离舱要待满三天才开放，这一行显示开放倒计时（分钟）
            if (hud.remainingSeconds() <= 0) {
                lines.add(Component.translatable("gui.dungeonmanager.hud_pod_open")
                        .withStyle(ChatFormatting.GREEN));
            } else {
                int minutes = Math.max(1, (hud.remainingSeconds() + 59) / 60);
                lines.add(Component.translatable("gui.dungeonmanager.hud_pod_open_in", minutes)
                        .withStyle(ChatFormatting.YELLOW));
            }
        } else if (hud.remainingSeconds() < 0) {
            // D-051：不限时的局（灾变）不画倒计时
            lines.add(Component.translatable("gui.dungeonmanager.hud_untimed").withStyle(ChatFormatting.YELLOW));
        } else {
            lines.add(Component.literal("剩余 " + formatClock(hud.remainingSeconds()))
                    .withStyle(hud.warning() ? ChatFormatting.RED : ChatFormatting.YELLOW));
        }
        lines.addAll(hud.lines());

        int lineHeight = font.lineHeight + LINE_GAP;
        int totalHeight = 0;
        int maxWidth = 0;
        for (int i = 0; i < lines.size(); i++) {
            totalHeight += font.lineHeight;
            if (i < lines.size() - 1) {
                totalHeight += LINE_GAP;
            }
            if (i == 0) {
                totalHeight += SECTION_GAP;
            }
            maxWidth = Math.max(maxWidth, font.width(lines.get(i)));
        }
        // 整块竖着居中在左侧，避开顶部 boss 栏和底部快捷栏
        int y = Math.max(MARGIN_Y, (graphics.guiHeight() - totalHeight) / 2);

        // 一层淡底，亮天空上也看得清
        graphics.fill(MARGIN_X - 3, y - 3, MARGIN_X + maxWidth + 3, y + totalHeight + 3,
                BACKDROP_ALPHA << 24);

        for (int i = 0; i < lines.size(); i++) {
            graphics.drawString(font, lines.get(i), MARGIN_X, y, 0xFFFFFFFF, true);
            y += font.lineHeight + LINE_GAP;
            if (i == 0) {
                y += SECTION_GAP;
            }
        }
    }

    // ---- 连结石请求提示（D-104）：屏幕顶部正中固定位置，左键拒绝 ----

    private static final int PAIR_TOP_MARGIN = 8;

    private static void renderPairPrompt(Minecraft minecraft, GuiGraphics graphics) {
        Component from = ClientPairRequest.from();
        if (from == null) {
            return;
        }
        Font font = minecraft.font;
        Component title = Component.translatable("gui.dungeonmanager.pair_request_hud", from);
        Component ttl = Component.translatable("gui.dungeonmanager.pair_request_hud_ttl",
                ClientPairRequest.remainSeconds());
        Component hint = Component.translatable("gui.dungeonmanager.pair_request_hud_hint");
        List<Component> lines = List.of(title, ttl, hint);
        int width = 0;
        for (Component line : lines) {
            width = Math.max(width, font.width(line));
        }
        int lineStep = font.lineHeight + 2;
        int boxLeft = (graphics.guiWidth() - width) / 2;
        int top = PAIR_TOP_MARGIN;
        graphics.fill(boxLeft - 8, top - 5, boxLeft + width + 8, top + lineStep * lines.size() + 3,
                0xB4000000);
        int y = top;
        int[] colors = {0xFFFFE9A8, 0xFFFFD37A, 0xFFD0D0D0};
        for (int i = 0; i < lines.size(); i++) {
            Component line = lines.get(i);
            int x = (graphics.guiWidth() - font.width(line)) / 2;
            graphics.drawString(font, line, x, y, colors[i], true);
            y += lineStep;
        }
    }

    private static String formatClock(int seconds) {
        int s = Math.max(0, seconds);
        return String.format("%d:%02d", s / 60, s % 60);
    }

    // ---- 进本报幕 ----

    private static void renderAnnounce(Minecraft minecraft, GuiGraphics graphics) {
        RaidAnnouncePayload payload = ClientRaidHud.announce();
        if (payload == null) {
            return;
        }
        long elapsedMs = System.currentTimeMillis() - ClientRaidHud.announceAtMs();
        long fadeInMs = payload.fadeInTicks() * 50L;
        long stayMs = payload.stayTicks() * 50L;
        long fadeOutMs = payload.fadeOutTicks() * 50L;
        if (elapsedMs > fadeInMs + stayMs + fadeOutMs) {
            return;
        }
        float alpha;
        if (elapsedMs < fadeInMs) {
            alpha = fadeInMs <= 0 ? 1.0F : (float) elapsedMs / fadeInMs;
        } else if (elapsedMs > fadeInMs + stayMs) {
            alpha = fadeOutMs <= 0 ? 0.0F : 1.0F - (float) (elapsedMs - fadeInMs - stayMs) / fadeOutMs;
        } else {
            alpha = 1.0F;
        }
        int argb = (Math.max(0, Math.min(255, (int) (alpha * 255.0F))) << 24) | 0xFFFFFF;

        Font font = minecraft.font;
        float centerY = graphics.guiHeight() * ANNOUNCE_Y_RATIO;

        drawScaledCentered(graphics, font, payload.title(), ANNOUNCE_TITLE_SCALE, centerY, argb);
        drawScaledCentered(graphics, font, payload.subtitle(), ANNOUNCE_SUB_SCALE,
                centerY + font.lineHeight * ANNOUNCE_TITLE_SCALE + 6.0F, argb);
    }

    private static void drawScaledCentered(GuiGraphics graphics, Font font, Component text,
            float scale, float centerY, int argb) {
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.scale(scale, scale, 1.0F);
        float centerX = graphics.guiWidth() / 2.0F / scale;
        float x = centerX - font.width(text) / 2.0F;
        graphics.drawString(font, text, Math.round(x), Math.round(centerY / scale), argb, true);
        pose.popPose();
    }
}
