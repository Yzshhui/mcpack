package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.dimension.RaidMerchant;
import com.mcpack.dungeonmanager.menu.QuartermasterMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 军械商商品页（D-160，2026-12-19）：对话「看看货」之后打开。点一行只选中，右下角「购买」才发
 * clickMenuButton（id = 100 + 货号）找服务端扣绿宝石发货（照商店购买页 D-086 的防误触口径）。
 * 每行右侧显示价格（绿宝石）和这一局还剩几件（存货 x/2，卖完那行变红、名字变灰）。
 */
public class QuartermasterScreen extends Screen implements MenuAccess<QuartermasterMenu> {

    private static final int PANEL_W = 280;
    private static final int MARGIN = 8;
    private static final int LIST_TOP = 20;
    private static final int ROW_H = 18;
    private static final int BUY_W = 80;
    private static final int BUY_H = 18;

    private static final int MARK_X = 1;
    private static final int ICON_X = 9;
    private static final int NAME_X = 28;

    private static final int PANEL_BG = 0xFF202020;
    private static final int PANEL_BORDER = 0xFF8B8B8B;
    private static final int ROW_HOVER = 0xFF3A3A3A;
    private static final int ROW_SELECTED = 0xFF4A4A4A;
    private static final int SEPARATOR = 0xFF555555;
    private static final int TEXT_COLOR = 0xFFFFFF;
    private static final int PRICE_COLOR = 0xFFD700;
    private static final int MUTED_COLOR = 0xFF9A9A9A;
    private static final int DANGER_COLOR = 0xFFFF5555;
    private static final int BUTTON_BG = 0xFF4A4A4A;
    private static final int BUTTON_BG_HOVER = 0xFF5E5E5E;
    private static final int BUTTON_BG_OFF = 0xFF2E2E2E;
    private static final int BUTTON_BORDER = 0xFF9A9A9A;
    private static final int BUTTON_BORDER_OFF = 0xFF4A4A4A;
    private static final int BUY_BG = 0xFF2E7D32;
    private static final int BUY_BG_HOVER = 0xFF3C9440;

    private final QuartermasterMenu menu;
    private final Inventory inventory;
    private int leftPos;
    private int topPos;
    /** 选中的货号，-1 = 没选；只在客户端，按购买时随按钮 id 带过去。 */
    private int selected = -1;

    public QuartermasterScreen(QuartermasterMenu menu, Inventory inventory, Component title) {
        super(title);
        this.menu = menu;
        this.inventory = inventory;
    }

    /** 单机里开 Screen 默认会把服务端暂停（Minecraft.runTick 看 isPauseScreen），商品页不能停世界（副本时钟会停）。 */
    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public QuartermasterMenu getMenu() {
        return this.menu;
    }

    private static int rows() {
        return Math.max(1, RaidMerchant.goodsCount());
    }

    private static int panelH() {
        return LIST_TOP + rows() * ROW_H + 6 + BUY_H + MARGIN;
    }

    private static int contentW() {
        return PANEL_W - MARGIN * 2;
    }

    @Override
    protected void init() {
        this.leftPos = (this.width - PANEL_W) / 2;
        this.topPos = (this.height - panelH()) / 2;
        if (this.selected >= RaidMerchant.goodsCount()) {
            this.selected = -1;
        }
    }

    private int listBottom() {
        return this.topPos + LIST_TOP + rows() * ROW_H;
    }

    private int buyX() {
        return this.leftPos + PANEL_W - MARGIN - BUY_W;
    }

    private int buyY() {
        return this.topPos + panelH() - MARGIN - BUY_H;
    }

    private int emeralds() {
        return this.inventory == null ? 0 : this.inventory.countItem(Items.EMERALD);
    }

    private boolean canBuy() {
        if (this.selected < 0) {
            return false;
        }
        RaidMerchant.Offer o = RaidMerchant.offer(this.selected);
        return o != null && this.menu.stock(this.selected) > 0 && this.emeralds() >= o.emeralds();
    }

    private static boolean inside(int x, int y, int w, int h, double mx, double my) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private int rowAt(double mouseX, double mouseY) {
        int relX = (int) mouseX - (this.leftPos + MARGIN);
        int relY = (int) mouseY - (this.topPos + LIST_TOP);
        if (relX < 0 || relY < 0 || relX >= contentW() || relY >= rows() * ROW_H) {
            return -1;
        }
        int row = relY / ROW_H;
        return row < 0 || row >= RaidMerchant.goodsCount() ? -1 : row;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, 0x88000000);
        int h = panelH();
        guiGraphics.fill(this.leftPos - 1, this.topPos - 1,
                this.leftPos + PANEL_W + 1, this.topPos + h + 1, PANEL_BORDER);
        guiGraphics.fill(this.leftPos, this.topPos,
                this.leftPos + PANEL_W, this.topPos + h, PANEL_BG);

        guiGraphics.drawString(this.font, this.title, this.leftPos + 10, this.topPos + 7, TEXT_COLOR, false);
        Component wallet = Component.translatable("gui.dungeonmanager.qm_wallet", this.emeralds());
        guiGraphics.drawString(this.font, wallet,
                this.leftPos + PANEL_W - MARGIN - this.font.width(wallet), this.topPos + 7, PRICE_COLOR, false);

        int hovered = rowAt(mouseX, mouseY);
        for (int i = 0; i < RaidMerchant.goodsCount(); i++) {
            int x = this.leftPos + MARGIN;
            int y = this.topPos + LIST_TOP + i * ROW_H;
            int w = contentW();
            if (i == this.selected) {
                guiGraphics.fill(x, y, x + w, y + ROW_H - 1, ROW_SELECTED);
            } else if (i == hovered) {
                guiGraphics.fill(x, y, x + w, y + ROW_H - 1, ROW_HOVER);
            }
            int textY = y + (ROW_H - 8) / 2;
            if (i == this.selected) {
                guiGraphics.drawString(this.font, ">", x + MARK_X, textY, PRICE_COLOR, false);
            }
            ItemStack stack = RaidMerchant.stack(i);
            if (!stack.isEmpty()) {
                guiGraphics.renderItem(stack, x + ICON_X, y + (ROW_H - 16) / 2);
            }
            RaidMerchant.Offer offer = RaidMerchant.offer(i);
            if (offer == null) {
                continue;
            }
            int stock = this.menu.stock(i);
            Component stockText = Component.translatable("gui.dungeonmanager.qm_stock", stock, RaidMerchant.STOCK_PER_ITEM);
            int stockW = this.font.width(stockText);
            guiGraphics.drawString(this.font, stockText, x + w - 4 - stockW, textY,
                    stock > 0 ? MUTED_COLOR : DANGER_COLOR, false);

            Component priceText = Component.translatable("gui.dungeonmanager.qm_price", offer.emeralds());
            int priceW = this.font.width(priceText);
            int priceRight = x + w - 4 - stockW - 10;
            guiGraphics.drawString(this.font, priceText, priceRight - priceW, textY, PRICE_COLOR, false);

            String name = stack.isEmpty() ? offer.item() : stack.getHoverName().getString();
            int maxNameW = priceRight - priceW - 6 - (x + NAME_X);
            if (this.font.width(name) > maxNameW && maxNameW > 0) {
                while (name.length() > 1 && this.font.width(name + "…") > maxNameW) {
                    name = name.substring(0, name.length() - 1);
                }
                name = name + "…";
            }
            guiGraphics.drawString(this.font, name, x + NAME_X, textY, stock > 0 ? TEXT_COLOR : MUTED_COLOR, false);
        }

        // 底部：分隔线 + 选中名字 / 提示 + 购买按钮
        int sepY = listBottom() + 4;
        guiGraphics.fill(this.leftPos + MARGIN, sepY, this.leftPos + PANEL_W - MARGIN, sepY + 1, SEPARATOR);
        int nameY = buyY() + (BUY_H - 8) / 2;
        String selectedName = null;
        if (this.selected >= 0) {
            ItemStack sel = RaidMerchant.stack(this.selected);
            selectedName = sel.isEmpty() ? RaidMerchant.offer(this.selected).item() : sel.getHoverName().getString();
        }
        int maxSelW = buyX() - (this.leftPos + MARGIN) - 8;
        if (selectedName == null) {
            guiGraphics.drawString(this.font, Component.translatable("gui.dungeonmanager.qm_hint"),
                    this.leftPos + MARGIN, nameY, MUTED_COLOR, false);
        } else {
            if (this.font.width(selectedName) > maxSelW && maxSelW > 0) {
                while (selectedName.length() > 1 && this.font.width(selectedName + "…") > maxSelW) {
                    selectedName = selectedName.substring(0, selectedName.length() - 1);
                }
                selectedName = selectedName + "…";
            }
            guiGraphics.drawString(this.font, selectedName, this.leftPos + MARGIN, nameY, TEXT_COLOR, false);
        }
        drawButton(guiGraphics, buyX(), buyY(), BUY_W, BUY_H,
                Component.translatable("gui.dungeonmanager.qm_buy"),
                inside(buyX(), buyY(), BUY_W, BUY_H, mouseX, mouseY), canBuy(), true);
    }

    private void drawButton(GuiGraphics guiGraphics, int x, int y, int w, int h, Component label,
                            boolean hovered, boolean enabled, boolean accent) {
        int bg;
        int border;
        if (!enabled) {
            bg = BUTTON_BG_OFF;
            border = BUTTON_BORDER_OFF;
        } else if (accent) {
            bg = hovered ? BUY_BG_HOVER : BUY_BG;
            border = BUTTON_BORDER;
        } else {
            bg = hovered ? BUTTON_BG_HOVER : BUTTON_BG;
            border = BUTTON_BORDER;
        }
        guiGraphics.fill(x - 1, y - 1, x + w + 1, y + h + 1, border);
        guiGraphics.fill(x, y, x + w, y + h, bg);
        guiGraphics.drawCenteredString(this.font, label, x + w / 2, y + (h - 8) / 2,
                enabled ? TEXT_COLOR : MUTED_COLOR);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        int row = rowAt(mouseX, mouseY);
        if (row >= 0) {
            this.selected = row;
            return true;
        }
        if (inside(buyX(), buyY(), BUY_W, BUY_H, mouseX, mouseY)) {
            if (canBuy() && this.minecraft != null && this.minecraft.gameMode != null) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                        QuartermasterMenu.BUTTON_BUY_BASE + this.selected);
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }
}
