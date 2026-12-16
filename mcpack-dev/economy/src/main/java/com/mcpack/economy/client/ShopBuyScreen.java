package com.mcpack.economy.client;

import com.mcpack.economy.ShopCatalog;
import com.mcpack.economy.menu.ShopTerminalMenu;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * 商店购买页（D-053）：两列货单，点一行照样走 clickMenuButton（id = 100 + 序号），
 * 服务端扣余额发物品；ESC 回商店终端页。货单和价格来自 data/mcpack_economy/shop.json。
 */
public class ShopBuyScreen extends Screen {

    private static final int COLUMNS = 2;
    private static final int COL_WIDTH = 168;
    private static final int COL_GAP = 8;
    private static final int LIST_TOP = 24;
    private static final int LIST_BOTTOM_GAP = 14;
    private static final int PANEL_W = 360;
    private static final int PANEL_H = 200;

    private static final int PANEL_BG = 0xFF202020;
    private static final int PANEL_BORDER = 0xFF8B8B8B;
    private static final int ROW_HOVER = 0xFF3A3A3A;
    private static final int TEXT_COLOR = 0xFFFFFF;
    private static final int PRICE_COLOR = 0xFFD700;
    private static final int MUTED_COLOR = 0xFF9A9A9A;

    private final ShopTerminalMenu menu;
    private final Inventory inventory;
    private int leftPos;
    private int topPos;

    public ShopBuyScreen(ShopTerminalMenu menu, Inventory inventory, Component title) {
        super(title);
        this.menu = menu;
        this.inventory = inventory;
    }

    @Override
    protected void init() {
        this.leftPos = (this.width - PANEL_W) / 2;
        this.topPos = (this.height - PANEL_H) / 2;
    }

    private int rowsPerCol() {
        int n = ShopCatalog.entries().size();
        return Math.max(1, (n + COLUMNS - 1) / COLUMNS);
    }

    private int rowHeight() {
        int available = PANEL_H - LIST_TOP - LIST_BOTTOM_GAP;
        return Math.max(10, Math.min(20, available / rowsPerCol()));
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, 0x88000000);
        guiGraphics.fill(this.leftPos - 1, this.topPos - 1,
                this.leftPos + PANEL_W + 1, this.topPos + PANEL_H + 1, PANEL_BORDER);
        guiGraphics.fill(this.leftPos, this.topPos,
                this.leftPos + PANEL_W, this.topPos + PANEL_H, PANEL_BG);

        guiGraphics.drawString(this.font, this.title, this.leftPos + 10, this.topPos + 8, TEXT_COLOR, false);
        Component balance = Component.translatable("gui.mcpack_economy.balance", this.menu.displayBalance());
        guiGraphics.drawString(this.font, balance,
                this.leftPos + PANEL_W - 10 - this.font.width(balance), this.topPos + 8, PRICE_COLOR, false);

        List<ShopCatalog.Entry> entries = ShopCatalog.entries();
        int rows = rowsPerCol();
        int rh = rowHeight();
        int hovered = entryAt(mouseX, mouseY);
        for (int i = 0; i < entries.size() && i < COLUMNS * rows; i++) {
            int col = i / rows;
            int row = i % rows;
            int x = this.leftPos + 10 + col * (COL_WIDTH + COL_GAP);
            int y = this.topPos + LIST_TOP + row * rh;
            if (i == hovered) {
                guiGraphics.fill(x - 2, y, x + COL_WIDTH - 2, y + rh - 1, ROW_HOVER);
            }
            ItemStack stack = ShopCatalog.stack(i);
            if (!stack.isEmpty()) {
                guiGraphics.renderItem(stack, x, y + Math.max(0, (rh - 16) / 2));
            }
            int price = entries.get(i).price();
            String priceText = Integer.toString(price);
            int priceW = this.font.width(priceText);
            int textY = y + Math.max(0, (rh - 8) / 2);
            guiGraphics.drawString(this.font, priceText, x + COL_WIDTH - 4 - priceW, textY, PRICE_COLOR, false);

            String name = stack.isEmpty() ? entries.get(i).itemId() : stack.getHoverName().getString();
            int maxNameW = COL_WIDTH - 20 - priceW - 12;
            if (this.font.width(name) > maxNameW && maxNameW > 0) {
                while (name.length() > 1 && this.font.width(name + "…") > maxNameW) {
                    name = name.substring(0, name.length() - 1);
                }
                name = name + "…";
            }
            guiGraphics.drawString(this.font, name, x + 20, textY, TEXT_COLOR, false);
        }

        guiGraphics.drawString(this.font,
                Component.translatable("gui.mcpack_economy.shop_hint"),
                this.leftPos + 10, this.topPos + PANEL_H - 12, MUTED_COLOR, false);
    }

    /** 屏幕坐标落在哪一行；不在任何一行返回 -1。 */
    private int entryAt(double mouseX, double mouseY) {
        List<ShopCatalog.Entry> entries = ShopCatalog.entries();
        int rows = rowsPerCol();
        int rh = rowHeight();
        int relX = (int) mouseX - (this.leftPos + 10);
        int relY = (int) mouseY - (this.topPos + LIST_TOP);
        if (relX < 0 || relY < 0) {
            return -1;
        }
        int col = relX / (COL_WIDTH + COL_GAP);
        if (col < 0 || col >= COLUMNS) {
            return -1;
        }
        int inColX = relX % (COL_WIDTH + COL_GAP);
        if (inColX >= COL_WIDTH) {
            return -1;
        }
        int row = relY / rh;
        if (row < 0 || row >= rows) {
            return -1;
        }
        int index = col * rows + row;
        if (index >= entries.size()) {
            return -1;
        }
        return index;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int index = entryAt(mouseX, mouseY);
        if (index >= 0) {
            if (this.minecraft != null && this.minecraft.gameMode != null) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                        ShopTerminalMenu.BUTTON_BUY_BASE + index);
            }
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void onClose() {
        if (this.minecraft != null) {
            this.minecraft.setScreen(new ShopTerminalScreen(this.menu, this.inventory, this.title));
        }
    }
}
