package com.mcpack.economy.client;

import com.mcpack.economy.Money;
import com.mcpack.economy.menu.ShopTerminalMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

/**
 * 商店方块界面（D-043）：上面 9 格回收格 + 三个按钮（回收全部 / 硬币存入 / 取出硬币），
 * 标题右边显示余额。商店购买页还没做（货单未定）。
 */
public class ShopTerminalScreen extends AbstractContainerScreen<ShopTerminalMenu> {

    private static final int PANEL_BG = 0xFF202020;
    private static final int PANEL_BORDER = 0xFF8B8B8B;
    private static final int SLOT_BG = 0xFF373737;
    private static final int TEXT_COLOR = 0xFFFFFF;
    private static final int BALANCE_COLOR = 0xFFD700;

    public ShopTerminalScreen(ShopTerminalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 198;
    }

    @Override
    protected void init() {
        super.init();
        this.addRenderableWidget(Button.builder(Component.translatable("gui.mcpack_economy.sell"),
                        b -> this.click(ShopTerminalMenu.BUTTON_SELL))
                .bounds(this.leftPos + 8, this.topPos + 44, 160, 20)
                .build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.mcpack_economy.withdraw_coins"),
                        b -> this.click(ShopTerminalMenu.BUTTON_WITHDRAW_COINS))
                .bounds(this.leftPos + 8, this.topPos + 70, 160, 20)
                .build());
        this.addRenderableWidget(Button.builder(Component.translatable("gui.mcpack_economy.open_shop"),
                        b -> this.openShop())
                .bounds(this.leftPos + 8, this.topPos + 94, 160, 18)
                .build());
    }

    private void openShop() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.setScreen(new ShopBuyScreen(this.menu, this.minecraft.player.getInventory(), this.title));
        }
    }

    private void click(int buttonId) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
        }
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        int x0 = this.leftPos;
        int y0 = this.topPos;
        guiGraphics.fill(x0 - 1, y0 - 1, x0 + this.imageWidth + 1, y0 + this.imageHeight + 1, PANEL_BORDER);
        guiGraphics.fill(x0, y0, x0 + this.imageWidth, y0 + this.imageHeight, PANEL_BG);
        // 回收格 9 个底
        for (int i = 0; i < ShopTerminalMenu.INPUT_SLOTS; i++) {
            int sx = x0 + 8 + i * 18;
            guiGraphics.fill(sx, y0 + 20, sx + 16, y0 + 36, SLOT_BG);
        }
        // 玩家物品栏底
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                int sx = x0 + 8 + col * 18;
                int sy = y0 + 116 + row * 18;
                guiGraphics.fill(sx, sy, sx + 16, sy + 16, SLOT_BG);
            }
        }
        for (int col = 0; col < 9; col++) {
            int sx = x0 + 8 + col * 18;
            guiGraphics.fill(sx, y0 + 174, sx + 16, y0 + 190, SLOT_BG);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        Component balance = Component.translatable("gui.mcpack_economy.balance",
                Money.fmt(this.menu.displayBalance()));
        int bx = this.leftPos + this.imageWidth - 8 - this.font.width(balance);
        if (bx < this.leftPos + 50) {
            bx = this.leftPos + 50;
        }
        guiGraphics.drawString(this.font, balance, bx, this.topPos + 6, BALANCE_COLOR, false);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }
}
