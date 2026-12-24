package com.mcpack.economy.client;

import com.mcpack.economy.Money;
import com.mcpack.economy.ShopCatalog;
import com.mcpack.economy.menu.ShopTerminalMenu;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * 商店购买页（D-084，D-146 重排，D-184 加商品简介）：点货单只选中，不发货；数量选择（-16 / -1 / +1 / +16）和「购买」在下方，
 * 按下购买才发一次 clickMenuButton（id = 100 + 序号 * 64 + 数量 - 1），服务端扣款发货。
 * 面板 296x220；行高固定 18（16 图标 + 上下各 1），一屏 6 行 × 2 列 = 12 项，其余滚右侧独立滚动条。
 * 选中项下方是简介框（3 行，键 gui.mcpack_economy.desc.*，缺键就不画）。选中标记在列内左侧留 9px 位置。
 */
public class ShopBuyScreen extends Screen {

    private static final int COLUMNS = 2;
    private static final int PANEL_W = 296;
    private static final int PANEL_H = 220;
    private static final int MARGIN = 8;
    private static final int COL_GAP = 6;
    /** 滚动条占的右侧窄条（宽 4 + 与列表间隔 6）。 */
    private static final int TRACK_AREA = 10;
    private static final int TRACK_W = 4;
    private static final int CONTENT_W = PANEL_W - MARGIN * 2 - TRACK_AREA;
    private static final int COL_WIDTH = (CONTENT_W - COL_GAP) / COLUMNS;
    private static final int LIST_TOP = 20;
    /** 行高固定 18：16px 图标 + 上下各 1px，绝不压行。 */
    private static final int ROW_H = 18;
    /** 一屏 6 行（D-184 从 8 行缩下来，给下面 3 行简介腾位置）。 */
    private static final int VISIBLE_ROWS = 6;
    private static final int LIST_H = ROW_H * VISIBLE_ROWS;
    /** 简介框：3 行文字（行距 10）。 */
    private static final int DESC_H = 32;
    private static final int DESC_LINES = 3;
    private static final int DESC_LINE_H = 10;

    /** 列内布局：选中标记 0..7，图标 9..24，名字 28..，价格贴右。 */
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
    private static final int COUNT_BG = 0xFF101010;
    private static final int DESC_BG = 0xFF181818;
    private static final int DESC_TEXT = 0xFFBFBFBF;
    private static final int TRACK_BG = 0xFF141414;
    private static final int TRACK_THUMB = 0xFF6E6E6E;

    /** 数量条：-16 / -1 / 数量 / +1 / +16，五个小格贴在右沿。 */
    private static final int STEP_W = 18;
    private static final int STEP_BIG_W = 26;
    private static final int COUNT_W = 26;
    private static final int BAR_H = 18;
    private static final int BAR_W = STEP_BIG_W + STEP_W + COUNT_W + STEP_W + STEP_BIG_W;

    private static final int BUY_W = 80;
    private static final int BUY_H = 18;

    private final ShopTerminalMenu menu;
    private final Inventory inventory;
    private int leftPos;
    private int topPos;

    /** 当前选中的货单序号，-1 = 没选。只在客户端，按下购买时随按钮 id 带过去。 */
    private int selected = -1;
    private int amount = 1;
    /** 货单变长（商店解锁 D-107，52 条）时列表装不下，按行滚动的起始行。 */
    private int scrollRow = 0;

    public ShopBuyScreen(ShopTerminalMenu menu, Inventory inventory, Component title) {
        super(title);
        this.menu = menu;
        this.inventory = inventory;
    }

    @Override
    protected void init() {
        this.leftPos = (this.width - PANEL_W) / 2;
        this.topPos = (this.height - PANEL_H) / 2;
        if (this.selected >= ShopCatalog.entries().size()) {
            this.selected = -1;
            this.amount = 1;
        }
        this.scrollRow = clampScroll(this.scrollRow);
    }

    private int rowsPerCol() {
        int n = ShopCatalog.entries().size();
        return Math.max(1, (n + COLUMNS - 1) / COLUMNS);
    }

    private int maxScroll() {
        return Math.max(0, rowsPerCol() - VISIBLE_ROWS);
    }

    private int clampScroll(int row) {
        return Math.max(0, Math.min(maxScroll(), row));
    }

    /** 某个商品一次最多买几个：堆叠上限（铁剑、发电机、磁盘这类 = 1）。 */
    private int maxAmount(int index) {
        ItemStack stack = ShopCatalog.stack(index);
        return stack.isEmpty() ? 1 : Math.max(1, stack.getMaxStackSize());
    }

    private void select(int index) {
        if (index != this.selected) {
            this.selected = index;
            this.amount = 1;
        }
    }

    private void step(int delta) {
        if (this.selected < 0) {
            return;
        }
        int max = maxAmount(this.selected);
        this.amount = Math.max(1, Math.min(max, this.amount + delta));
    }

    /** 合计（D-266：余额可以是小数，合计按 double 算；商品单价仍是整数）。 */
    private double totalCost() {
        if (this.selected < 0) {
            return 0.0;
        }
        return (double) ShopCatalog.price(this.selected) * this.amount;
    }

    private double money() {
        return this.menu.displayBalance();
    }

    private boolean canBuy() {
        return this.selected >= 0 && this.amount >= 1 && totalCost() > 0 && totalCost() <= money() + 1e-9;
    }

    // ── 布局 ────────────────────────────────────────────────────────────

    private int listBottom() {
        return this.topPos + LIST_TOP + LIST_H;
    }

    /** 简介框上沿（列表下方隔 8px）。 */
    private int descTop() {
        return listBottom() + 8;
    }

    private int barX() {
        return this.leftPos + PANEL_W - MARGIN - BAR_W;
    }

    private int barY() {
        return descTop() + DESC_H + 4;
    }

    private int minus16X() {
        return barX();
    }

    private int minus1X() {
        return barX() + STEP_BIG_W;
    }

    private int countX() {
        return barX() + STEP_BIG_W + STEP_W;
    }

    private int plus1X() {
        return barX() + STEP_BIG_W + STEP_W + COUNT_W;
    }

    private int plus16X() {
        return barX() + STEP_BIG_W + STEP_W + COUNT_W + STEP_W;
    }

    private int buyX() {
        return this.leftPos + PANEL_W - MARGIN - BUY_W;
    }

    private int buyY() {
        return this.topPos + PANEL_H - MARGIN - BUY_H;
    }

    private int trackX() {
        return this.leftPos + PANEL_W - MARGIN - TRACK_W;
    }

    private int thumbHeight() {
        int rows = rowsPerCol();
        if (rows <= 0) {
            return LIST_H;
        }
        return Math.max(14, LIST_H * VISIBLE_ROWS / rows);
    }

    private int thumbY() {
        int max = maxScroll();
        if (max <= 0) {
            return this.topPos + LIST_TOP;
        }
        return this.topPos + LIST_TOP + (LIST_H - thumbHeight()) * this.scrollRow / max;
    }

    private static boolean inside(int x, int y, int w, int h, double mx, double my) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    // ── 渲染 ────────────────────────────────────────────────────────────

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, 0x88000000);
        guiGraphics.fill(this.leftPos - 1, this.topPos - 1,
                this.leftPos + PANEL_W + 1, this.topPos + PANEL_H + 1, PANEL_BORDER);
        guiGraphics.fill(this.leftPos, this.topPos,
                this.leftPos + PANEL_W, this.topPos + PANEL_H, PANEL_BG);

        guiGraphics.drawString(this.font, this.title, this.leftPos + 10, this.topPos + 7, TEXT_COLOR, false);
        Component balance = Component.translatable("gui.mcpack_economy.balance",
                Money.fmt(this.menu.displayBalance()));
        guiGraphics.drawString(this.font, balance,
                this.leftPos + PANEL_W - MARGIN - this.font.width(balance), this.topPos + 7, PRICE_COLOR, false);

        renderEntries(guiGraphics, mouseX, mouseY);
        renderScrollbar(guiGraphics);
        renderDescription(guiGraphics);
        renderFooter(guiGraphics, mouseX, mouseY);
    }

    /** 简介框（D-184）：只画选中商品的；键在 lang 里缺了（翻译回来还是键本身）就不画。 */
    private void renderDescription(GuiGraphics guiGraphics) {
        int x = this.leftPos + MARGIN;
        int top = descTop();
        guiGraphics.fill(x, top, this.leftPos + PANEL_W - MARGIN, top + DESC_H, DESC_BG);
        if (this.selected < 0) {
            return;
        }
        String key = ShopCatalog.descriptionKey(this.selected);
        if (key == null) {
            return;
        }
        Component desc = Component.translatable(key);
        if (desc.getString().equals(key)) {
            return;
        }
        List<FormattedCharSequence> lines = this.font.split(desc, CONTENT_W - 8);
        int y = top + 2;
        for (int i = 0; i < lines.size() && i < DESC_LINES; i++) {
            guiGraphics.drawString(this.font, lines.get(i), x + 4, y, DESC_TEXT, false);
            y += DESC_LINE_H;
        }
    }

    /** 自绘界面默认会把单机整合服暂停（在副本里开商店等于停表），这里必须返回 false。 */
    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private void renderEntries(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        List<ShopCatalog.Entry> entries = ShopCatalog.entries();
        int rows = rowsPerCol();
        int hovered = entryAt(mouseX, mouseY);
        for (int i = 0; i < entries.size() && i < COLUMNS * rows; i++) {
            int col = i / rows;
            int row = i % rows;
            if (row < this.scrollRow || row >= this.scrollRow + VISIBLE_ROWS) {
                continue; // 滚出可视区的行不画
            }
            int x = this.leftPos + MARGIN + col * (COL_WIDTH + COL_GAP);
            int y = this.topPos + LIST_TOP + (row - this.scrollRow) * ROW_H;
            if (i == this.selected) {
                guiGraphics.fill(x, y, x + COL_WIDTH, y + ROW_H - 1, ROW_SELECTED);
            } else if (i == hovered) {
                guiGraphics.fill(x, y, x + COL_WIDTH, y + ROW_H - 1, ROW_HOVER);
            }
            int textY = y + (ROW_H - 8) / 2;
            if (i == this.selected) {
                guiGraphics.drawString(this.font, ">", x + MARK_X, textY, PRICE_COLOR, false);
            }
            ItemStack stack = ShopCatalog.stack(i);
            if (!stack.isEmpty()) {
                guiGraphics.renderItem(stack, x + ICON_X, y + (ROW_H - 16) / 2);
            }
            int price = entries.get(i).price();
            String priceText = Integer.toString(price);
            int priceW = this.font.width(priceText);
            guiGraphics.drawString(this.font, priceText, x + COL_WIDTH - 4 - priceW, textY, PRICE_COLOR, false);

            String name = stack.isEmpty() ? entries.get(i).itemId() : stack.getHoverName().getString();
            int maxNameW = COL_WIDTH - NAME_X - 4 - priceW - 4;
            if (this.font.width(name) > maxNameW && maxNameW > 0) {
                while (name.length() > 1 && this.font.width(name + "…") > maxNameW) {
                    name = name.substring(0, name.length() - 1);
                }
                name = name + "…";
            }
            guiGraphics.drawString(this.font, name, x + NAME_X, textY, TEXT_COLOR, false);
        }
    }

    private void renderScrollbar(GuiGraphics guiGraphics) {
        int maxScroll = maxScroll();
        if (maxScroll <= 0) {
            return;
        }
        int tx = trackX();
        guiGraphics.fill(tx, this.topPos + LIST_TOP, tx + TRACK_W, listBottom(), TRACK_BG);
        guiGraphics.fill(tx, thumbY(), tx + TRACK_W, thumbY() + thumbHeight(), TRACK_THUMB);
    }

    private void renderFooter(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int sepY = listBottom() + 4;
        guiGraphics.fill(this.leftPos + MARGIN, sepY, this.leftPos + PANEL_W - MARGIN, sepY + 1, SEPARATOR);

        // 选中行：名字
        int nameY = barY() + (BAR_H - 8) / 2;
        if (this.selected < 0) {
            guiGraphics.drawString(this.font, Component.translatable("gui.mcpack_economy.no_selection"),
                    this.leftPos + MARGIN, nameY, MUTED_COLOR, false);
        } else {
            ItemStack stack = ShopCatalog.stack(this.selected);
            String name = stack.isEmpty()
                    ? ShopCatalog.entries().get(this.selected).itemId()
                    : stack.getHoverName().getString();
            int maxW = barX() - (this.leftPos + MARGIN) - 6;
            if (this.font.width(name) > maxW && maxW > 0) {
                while (name.length() > 1 && this.font.width(name + "…") > maxW) {
                    name = name.substring(0, name.length() - 1);
                }
                name = name + "…";
            }
            guiGraphics.drawString(this.font, name, this.leftPos + MARGIN, nameY, TEXT_COLOR, false);
        }

        // 数量条
        boolean hasSel = this.selected >= 0;
        int max = hasSel ? maxAmount(this.selected) : 1;
        boolean canDec = hasSel && this.amount > 1;
        boolean canInc = hasSel && this.amount < max;
        int by = barY();
        drawButton(guiGraphics, minus16X(), by, STEP_BIG_W, BAR_H, "-16",
                inside(minus16X(), by, STEP_BIG_W, BAR_H, mouseX, mouseY), canDec, false);
        drawButton(guiGraphics, minus1X(), by, STEP_W, BAR_H, "-1",
                inside(minus1X(), by, STEP_W, BAR_H, mouseX, mouseY), canDec, false);
        // 数量显示格
        guiGraphics.fill(countX() - 1, by - 1, countX() + COUNT_W + 1, by + BAR_H + 1, BUTTON_BORDER_OFF);
        guiGraphics.fill(countX(), by, countX() + COUNT_W, by + BAR_H, COUNT_BG);
        guiGraphics.drawCenteredString(this.font, Integer.toString(hasSel ? this.amount : 1),
                countX() + COUNT_W / 2, by + (BAR_H - 8) / 2, hasSel ? TEXT_COLOR : MUTED_COLOR);
        drawButton(guiGraphics, plus1X(), by, STEP_W, BAR_H, "+1",
                inside(plus1X(), by, STEP_W, BAR_H, mouseX, mouseY), canInc, false);
        drawButton(guiGraphics, plus16X(), by, STEP_BIG_W, BAR_H, "+16",
                inside(plus16X(), by, STEP_BIG_W, BAR_H, mouseX, mouseY), canInc, false);

        // 合计
        if (hasSel) {
            double total = totalCost();
            boolean afford = total <= money() + 1e-9;
            guiGraphics.drawString(this.font,
                    Component.translatable("gui.mcpack_economy.total", Money.fmt(total)),
                    this.leftPos + MARGIN, buyY() + (BUY_H - 8) / 2, afford ? PRICE_COLOR : DANGER_COLOR, false);
        }

        // 购买按钮（右下角）
        drawButton(guiGraphics, buyX(), buyY(), BUY_W, BUY_H,
                Component.translatable("gui.mcpack_economy.buy"),
                inside(buyX(), buyY(), BUY_W, BUY_H, mouseX, mouseY), canBuy(), true);
    }

    private void drawButton(GuiGraphics guiGraphics, int x, int y, int w, int h, Object label,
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
        Component text = label instanceof Component c ? c : Component.literal(String.valueOf(label));
        guiGraphics.drawCenteredString(this.font, text, x + w / 2, y + (h - 8) / 2,
                enabled ? TEXT_COLOR : MUTED_COLOR);
    }

    /** 屏幕坐标落在哪一行；不在任何一行返回 -1。 */
    private int entryAt(double mouseX, double mouseY) {
        List<ShopCatalog.Entry> entries = ShopCatalog.entries();
        int rows = rowsPerCol();
        int relX = (int) mouseX - (this.leftPos + MARGIN);
        int relY = (int) mouseY - (this.topPos + LIST_TOP);
        if (relX < 0 || relY < 0 || relX >= CONTENT_W || relY >= LIST_H) {
            return -1;
        }
        int col = relX / (COL_WIDTH + COL_GAP);
        if (col < 0 || col >= COLUMNS) {
            return -1;
        }
        if (relX % (COL_WIDTH + COL_GAP) >= COL_WIDTH) {
            return -1;
        }
        int row = relY / ROW_H + this.scrollRow;
        if (row < this.scrollRow || row >= rows || row >= this.scrollRow + VISIBLE_ROWS) {
            return -1;
        }
        int index = col * rows + row;
        if (index >= entries.size()) {
            return -1;
        }
        return index;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (maxScroll() > 0 && scrollY != 0) {
            int next = this.scrollRow - (int) Math.signum(scrollY);
            this.scrollRow = clampScroll(next);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) {
            return super.mouseClicked(mouseX, mouseY, button);
        }
        // 滚动条：点轨道上下半翻页
        if (maxScroll() > 0 && inside(trackX(), this.topPos + LIST_TOP, TRACK_W, LIST_H, mouseX, mouseY)) {
            if (mouseY < thumbY()) {
                this.scrollRow = clampScroll(this.scrollRow - VISIBLE_ROWS);
            } else if (mouseY >= thumbY() + thumbHeight()) {
                this.scrollRow = clampScroll(this.scrollRow + VISIBLE_ROWS);
            }
            return true;
        }
        int index = entryAt(mouseX, mouseY);
        if (index >= 0) {
            select(index);
            return true;
        }
        if (this.selected >= 0) {
            int by = barY();
            if (inside(minus16X(), by, STEP_BIG_W, BAR_H, mouseX, mouseY)) {
                step(-16);
                return true;
            }
            if (inside(minus1X(), by, STEP_W, BAR_H, mouseX, mouseY)) {
                step(-1);
                return true;
            }
            if (inside(plus1X(), by, STEP_W, BAR_H, mouseX, mouseY)) {
                step(1);
                return true;
            }
            if (inside(plus16X(), by, STEP_BIG_W, BAR_H, mouseX, mouseY)) {
                step(16);
                return true;
            }
        }
        if (inside(buyX(), buyY(), BUY_W, BUY_H, mouseX, mouseY)) {
            if (canBuy() && this.minecraft != null && this.minecraft.gameMode != null) {
                this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId,
                        ShopTerminalMenu.BUTTON_BUY_BASE + this.selected * ShopTerminalMenu.BUY_COUNT_RANGE
                                + (this.amount - 1));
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
