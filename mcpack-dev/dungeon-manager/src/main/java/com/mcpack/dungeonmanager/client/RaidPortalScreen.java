package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.dimension.RaidRequirement;
import com.mcpack.dungeonmanager.dimension.RaidSeries;
import com.mcpack.dungeonmanager.dimension.RaidSpec;
import com.mcpack.dungeonmanager.dimension.RaidTier;
import com.mcpack.dungeonmanager.menu.RaidPortalMenu;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Inventory;

/**
 * 副本入口 UI（D-017 / D-045；三列改版）。
 *
 * <p>三列：最左「系列」列（WDA / 灾变 / 霓虹界，窄按钮）；中间是该系列的条目列表
 * （WDA：难度 1 档随机 + 难度 2–5 副本逐个单列 + 袭击副本；灾变 / 霓虹界：逐个单列），
 * 可滚轮滚动；右栏是选中项的简介（可滚，折行），「开始探索」固定在右下角（不随简介滚动），
 * 没选时不亮。</p>
 *
 * <p>选择状态存在 Screen 里（高亮 ▶）：点条目把 {@code BUTTON_SELECT_BASE + 全局序号}
 * 发给服务端记下来；点系列把 {@code BUTTON_SERIES_BASE + 系列序号} 发给服务端清空选中、
 * 同时本地清空选中并重排中间列表。所以不需要额外网络包。</p>
 */
public class RaidPortalScreen extends AbstractContainerScreen<RaidPortalMenu> {

    /** 面板压到 272×236：原版 GUI 缩放后可视高度最小 240，原 300×316 在缩放 4 下会被裁掉。 */
    private static final int PANEL_WIDTH = 272;
    private static final int PANEL_HEIGHT = 236;
    private static final int ROW_HEIGHT = 14;
    private static final int ROW_GAP = 15;
    private static final int LIST_TOP = 20;
    /** 最左系列列：x 6..52（宽 46）。 */
    private static final int SERIES_X = 6;
    private static final int SERIES_WIDTH = 46;
    /** 中间条目列表：x 56..136（宽 80）。 */
    private static final int LIST_X = 56;
    private static final int LIST_WIDTH = 80;
    /** 右栏简介：x 144 起，折行宽度 110（138 起是底色块，137 是分隔线）。 */
    private static final int INTRO_X = 144;
    private static final int INTRO_WIDTH = 110;
    private static final int VIEW_TOP = LIST_TOP;
    private static final int LINE_HEIGHT = 10;
    private static final int HEADER_GAP = 4;
    private static final int SCROLLBAR_WIDTH = 3;
    private static final int BOTTOM_PAD = 8;
    private static final int FOOTER_GAP = 4;
    private static final int START_BTN_WIDTH = 80;
    private static final int START_BTN_HEIGHT = 18;
    private static final String MARK = "\u25B6 ";
    private static final String BLANK = "    ";
    /** 中间列表一屏放得下几行（(236 - 20 - 8) / 15 = 13）。 */
    private static final int VISIBLE_ROWS = (PANEL_HEIGHT - LIST_TOP - BOTTOM_PAD) / ROW_GAP;

    /** 当前选中的全局序号（-1 = 未选），与服务端 selected 同一套编号。 */
    private int selected;
    /** 当前显示哪个系列（只存在客户端本地态）。 */
    private RaidSeries series;
    /** 右栏滚动偏移（像素），内容超出可视高度才能滚；换选项时清零。 */
    private int scroll;
    /** 中间列表滚动起点（第几项），条目超过一屏才用得上。 */
    private int leftScroll;
    private Button startButton;
    private final List<Button> seriesButtons = new ArrayList<>();
    private final List<Button> optionButtons = new ArrayList<>();

    /** 右栏的一行（已经按栏宽折好行）。{@code gapAfter} = 名字那行下面多留一点空。 */
    private record Row(FormattedCharSequence text, int color, boolean gapAfter) {
    }

    public RaidPortalScreen(RaidPortalMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = PANEL_WIDTH;
        this.imageHeight = PANEL_HEIGHT;
        this.selected = menu.selectedIndex();
    }

    @Override
    protected void init() {
        if (this.menu.isInRaid()) {
            this.imageWidth = 190;
            this.imageHeight = 120;
        } else {
            this.imageWidth = PANEL_WIDTH;
            this.imageHeight = PANEL_HEIGHT;
        }
        super.init();
        this.clearWidgets();
        this.seriesButtons.clear();
        this.optionButtons.clear();
        this.startButton = null;
        this.selected = this.menu.selectedIndex();

        if (this.menu.isInRaid()) {
            this.addRenderableWidget(Button.builder(Component.translatable("gui.dungeonmanager.extract"),
                            b -> this.click(RaidPortalMenu.BUTTON_EXTRACT))
                    .bounds(this.leftPos + (this.imageWidth - 96) / 2, this.topPos + 60, 96, 20)
                    .build());
            return;
        }

        List<RaidSeries> active = RaidSeries.active();
        RaidSeries.Resolved resolved = this.selected >= 0 ? RaidSeries.resolve(this.selected) : null;
        this.series = resolved != null ? resolved.series() : (active.isEmpty() ? null : active.get(0));
        this.scroll = 0;
        this.leftScroll = 0;

        // 最左系列列：窄按钮，当前系列高亮
        for (int i = 0; i < active.size(); i++) {
            RaidSeries s = active.get(i);
            Button btn = Button.builder(this.label(s.nameComponent(), s == this.series, SERIES_WIDTH),
                            b -> this.switchSeries(s))
                    .bounds(this.leftPos + SERIES_X, this.topPos + LIST_TOP + i * ROW_GAP,
                            SERIES_WIDTH, ROW_HEIGHT)
                    .build();
            this.seriesButtons.add(btn);
            this.addRenderableWidget(btn);
        }

        this.rebuildOptionButtons();

        // 「开始探索」钉在右栏右下角（不随右栏内容滚动），没选时不亮
        this.startButton = this.addRenderableWidget(Button.builder(
                        Component.translatable("gui.dungeonmanager.start_raid"),
                        b -> this.click(RaidPortalMenu.BUTTON_START_RAID))
                .bounds(this.leftPos + this.imageWidth - BOTTOM_PAD - START_BTN_WIDTH,
                        this.topPos + this.imageHeight - BOTTOM_PAD - START_BTN_HEIGHT,
                        START_BTN_WIDTH, START_BTN_HEIGHT)
                .build());
        this.startButton.active = this.selected >= 0;
    }

    /** 按当前系列（重新）生成中间列表的按钮；低层滚动起点保留在当前系列范围内。 */
    private void rebuildOptionButtons() {
        for (Button b : this.optionButtons) {
            this.removeWidget(b);
        }
        this.optionButtons.clear();
        if (this.series == null) {
            return;
        }
        List<RaidSeries.Option> options = this.series.options();
        int maxLeft = Math.max(0, options.size() - VISIBLE_ROWS);
        if (this.selected >= 0) {
            RaidSeries.Resolved r = RaidSeries.resolve(this.selected);
            if (r != null && r.series() == this.series) {
                // 选中项滚出窗口时把它滚回可视区
                int sel = r.optionIndex();
                this.leftScroll = Math.max(0, Math.min(maxLeft,
                        sel < this.leftScroll ? sel
                                : (sel >= this.leftScroll + VISIBLE_ROWS ? sel - VISIBLE_ROWS + 1 : this.leftScroll)));
            }
        }
        this.leftScroll = Math.max(0, Math.min(maxLeft, this.leftScroll));
        for (int i = 0; i < options.size(); i++) {
            final int index = i;
            int global = RaidSeries.globalIndex(this.series, i);
            int row = i - this.leftScroll;
            Button option = Button.builder(this.label(options.get(i).nameComponent(), global == this.selected, LIST_WIDTH),
                            b -> this.select(index))
                    .bounds(this.leftPos + LIST_X, this.topPos + LIST_TOP + row * ROW_GAP,
                            LIST_WIDTH, ROW_HEIGHT)
                    .build();
            option.visible = row >= 0 && row < VISIBLE_ROWS;
            this.optionButtons.add(option);
            this.addRenderableWidget(option);
        }
    }

    private void refreshSeriesLabels() {
        List<RaidSeries> active = RaidSeries.active();
        for (int i = 0; i < this.seriesButtons.size() && i < active.size(); i++) {
            RaidSeries s = active.get(i);
            this.seriesButtons.get(i).setMessage(this.label(s.nameComponent(), s == this.series, SERIES_WIDTH));
        }
    }

    private void refreshOptionLabels() {
        if (this.series == null) {
            return;
        }
        List<RaidSeries.Option> options = this.series.options();
        for (int i = 0; i < this.optionButtons.size() && i < options.size(); i++) {
            int global = RaidSeries.globalIndex(this.series, i);
            this.optionButtons.get(i).setMessage(this.label(options.get(i).nameComponent(), global == this.selected, LIST_WIDTH));
        }
    }

    private void switchSeries(RaidSeries target) {
        if (target == this.series) {
            return;
        }
        this.series = target;
        this.selected = -1;
        this.scroll = 0;
        this.leftScroll = 0;
        this.refreshSeriesLabels();
        this.rebuildOptionButtons();
        if (this.startButton != null) {
            this.startButton.active = false;
        }
        this.click(RaidPortalMenu.BUTTON_SERIES_BASE + target.ordinal());
    }

    private void select(int optionIndex) {
        if (this.series == null) {
            return;
        }
        int global = RaidSeries.globalIndex(this.series, optionIndex);
        if (global < 0) {
            return;
        }
        this.selected = global;
        this.scroll = 0;
        this.refreshOptionLabels();
        if (this.startButton != null) {
            this.startButton.active = true;
        }
        this.click(RaidPortalMenu.BUTTON_SELECT_BASE + global);
    }

    /** 按钮文案：高亮加 ▶，太宽时按按钮宽度截断加省略号（中文长名放得下，英文长名兜底）。 */
    private Component label(Component name, boolean active, int buttonWidth) {
        String mark = active ? MARK : BLANK;
        String text = name.getString();
        int avail = buttonWidth - 4 - this.font.width(mark);
        if (this.font.width(text) > avail) {
            while (text.length() > 1 && this.font.width(text + "…") > avail) {
                text = text.substring(0, text.length() - 1);
            }
            text = text + "…";
        }
        return Component.literal(mark + text);
    }

    private void click(int buttonId) {
        if (this.minecraft == null || this.minecraft.gameMode == null) {
            return;
        }
        this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, buttonId);
    }

    /** 右栏内容：选中项的简介。第一行是名字，后面是数据行。没选就是空列表。 */
    private List<Component> introLines() {
        List<Component> lines = new ArrayList<>();
        RaidSeries.Resolved resolved = this.selected >= 0 ? RaidSeries.resolve(this.selected) : null;
        if (resolved == null) {
            return lines;
        }
        RaidSpec spec = resolved.option().spec();
        if (resolved.option().isTier()) {
            RaidTier tier = resolved.option().tier();
            List<RaidSpec> members = tier.members();
            lines.add(Component.translatable(tier.translationKey()));
            lines.add(Component.translatable("gui.dungeonmanager.intro_tier_summary", members.size()));
            for (RaidSpec member : members) {
                lines.add(Component.literal("· ").append(member.nameComponent())
                        .append(Component.literal("  ")).append(this.durationLine(member)));
            }
            return lines;
        }
        lines.add(spec.nameComponent());
        if (!spec.story().isBlank()) {
            lines.add(Component.literal(spec.story()));
            lines.add(Component.literal(""));
        }
        if (spec.kind() == RaidSpec.DimensionKind.NETHER) {
            lines.add(Component.translatable("gui.dungeonmanager.intro_dimension",
                    Component.translatable("gui.dungeonmanager.dimension.nether")));
        } else if (spec.kind() == RaidSpec.DimensionKind.END) {
            lines.add(Component.translatable("gui.dungeonmanager.intro_dimension",
                    Component.translatable("gui.dungeonmanager.dimension.end")));
        } else if (spec.kind() == RaidSpec.DimensionKind.AETHER) {
            lines.add(Component.translatable("gui.dungeonmanager.intro_dimension",
                    Component.translatable("gui.dungeonmanager.dimension.aether")));
        }
        if (spec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
            // D-261：泰拉长线副本没有限时，但也不是「不限时」——待满三天才开撤离舱
            lines.add(Component.translatable("gui.dungeonmanager.arrived_hint_terraria"));
        } else {
            lines.add(spec.hasTimeLimit()
                    ? Component.translatable("gui.dungeonmanager.intro_time_limit", this.durationLine(spec))
                    : Component.translatable("gui.dungeonmanager.intro_untimed"));
        }
        for (RaidRequirement requirement : spec.requirements()) {
            lines.add(requirement.describeOnly());
        }
        return lines;
    }

    private Component durationLine(RaidSpec spec) {
        if (spec.hasTimeLimit()) {
            return Component.translatable("gui.dungeonmanager.minutes", spec.durationTicks() / 1200);
        }
        if (spec.kind() == RaidSpec.DimensionKind.CONFLUENCE) {
            // 泰拉：HUD 上那行「撤离舱开放」倒计时从进本开始累计，约 60 分钟（3 个游戏日）
            return Component.translatable("gui.dungeonmanager.minutes", 60);
        }
        return Component.translatable("gui.dungeonmanager.intro_untimed");
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!this.menu.isInRaid()) {
            int optionCount = this.series == null ? 0 : this.series.options().size();
            int maxLeft = Math.max(0, optionCount - VISIBLE_ROWS);
            boolean overList = mouseX >= this.leftPos + LIST_X - 2
                    && mouseX <= this.leftPos + LIST_X + LIST_WIDTH + 2
                    && mouseY >= this.topPos + LIST_TOP
                    && mouseY <= this.topPos + this.imageHeight - BOTTOM_PAD;
            if (maxLeft > 0 && overList && scrollY != 0) {
                this.leftScroll = Math.max(0, Math.min(maxLeft, this.leftScroll - (int) Math.signum(scrollY)));
                for (int i = 0; i < this.optionButtons.size(); i++) {
                    Button b = this.optionButtons.get(i);
                    int row = i - this.leftScroll;
                    b.visible = row >= 0 && row < VISIBLE_ROWS;
                    if (b.visible) {
                        b.setY(this.topPos + LIST_TOP + row * ROW_GAP);
                    }
                }
                return true;
            }
            int max = this.maxScroll();
            boolean overPane = mouseX >= this.leftPos + INTRO_X - 6
                    && mouseX <= this.leftPos + this.imageWidth - 8
                    && mouseY >= this.topPos + VIEW_TOP
                    && mouseY <= this.topPos + VIEW_TOP + this.viewHeight();
            if (max > 0 && overPane) {
                int step = (int) Math.round(scrollY * LINE_HEIGHT * 2);
                this.scroll = Math.max(0, Math.min(max, this.scroll - step));
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    /** 右栏折好行的全部内容。 */
    private List<Row> introRows() {
        List<Row> rows = new ArrayList<>();
        List<Component> lines = this.introLines();
        for (int i = 0; i < lines.size(); i++) {
            List<FormattedCharSequence> split = this.font.split(lines.get(i), INTRO_WIDTH);
            for (int j = 0; j < split.size(); j++) {
                boolean lastOfHeader = i == 0 && j == split.size() - 1;
                rows.add(new Row(split.get(j), i == 0 ? 0xFFFFFF : 0xB8B8B8, lastOfHeader));
            }
        }
        return rows;
    }

    /** 右栏滚动区高度：底部留给固定的「开始探索」按钮条。 */
    private int viewHeight() {
        return this.imageHeight - BOTTOM_PAD - START_BTN_HEIGHT - FOOTER_GAP - VIEW_TOP;
    }

    private int introHeight() {
        int height = 0;
        for (Row row : this.introRows()) {
            height += LINE_HEIGHT + (row.gapAfter() ? HEADER_GAP : 0);
        }
        return height;
    }

    private int maxScroll() {
        return Math.max(0, this.introHeight() - this.viewHeight());
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        boolean inRaid = this.menu.isInRaid();
        int edge = inRaid ? 0xFFB04A4A : 0xFF6A4A9A;
        guiGraphics.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + this.imageHeight,
                0xC0100018);
        guiGraphics.fill(this.leftPos, this.topPos, this.leftPos + this.imageWidth, this.topPos + 1, edge);
        guiGraphics.fill(this.leftPos, this.topPos + this.imageHeight - 1, this.leftPos + this.imageWidth,
                this.topPos + this.imageHeight, edge);
        if (!inRaid) {
            // 系列列淡淡底色，跟中间列表隔开
            guiGraphics.fill(this.leftPos + SERIES_X - 2, this.topPos + LIST_TOP,
                    this.leftPos + LIST_X - 2, this.topPos + this.imageHeight - BOTTOM_PAD, 0x30000000);
            // 右栏：淡一点的底 + 一条竖线跟中间列表隔开；底部一条横线隔出固定的按钮条
            guiGraphics.fill(this.leftPos + INTRO_X - 6, this.topPos + LIST_TOP,
                    this.leftPos + this.imageWidth - 8, this.topPos + this.imageHeight - BOTTOM_PAD, 0x50000000);
            guiGraphics.fill(this.leftPos + INTRO_X - 7, this.topPos + LIST_TOP,
                    this.leftPos + INTRO_X - 6, this.topPos + this.imageHeight - BOTTOM_PAD, 0x40FFFFFF);
            int footer = VIEW_TOP + this.viewHeight() + 1;
            guiGraphics.fill(this.leftPos + INTRO_X - 6, this.topPos + footer,
                    this.leftPos + this.imageWidth - 8, this.topPos + footer + 1, 0x30FFFFFF);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        guiGraphics.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFFFFF, false);
        if (this.menu.isInRaid()) {
            guiGraphics.drawString(this.font, Component.translatable("gui.dungeonmanager.ready_extract"),
                    this.titleLabelX, this.imageHeight - 16, 0xE0A0A0, false);
            return;
        }
        int max = this.maxScroll();
        if (this.scroll > max) {
            this.scroll = max;
        }
        List<Row> rows = this.introRows();
        int top = VIEW_TOP;
        int bottom = VIEW_TOP + this.viewHeight();
        int y = top - this.scroll;
        // 剪裁用绝对坐标（applyScissor 不吃 pose 的位移）；折好行的行在可视区里才画
        guiGraphics.enableScissor(this.leftPos + INTRO_X - 4, this.topPos + top,
                this.leftPos + this.imageWidth - 8, this.topPos + bottom);
        for (Row row : rows) {
            if (y + LINE_HEIGHT > top && y < bottom) {
                guiGraphics.drawString(this.font, row.text(), INTRO_X, y, row.color(), false);
            }
            y += LINE_HEIGHT + (row.gapAfter() ? HEADER_GAP : 0);
        }
        guiGraphics.disableScissor();
        if (max > 0) {
            // 右栏滚动条：内容超出可视高度才画，滑块高度按可视比例缩
            int barX = this.imageWidth - 8 - SCROLLBAR_WIDTH;
            guiGraphics.fill(barX, top, barX + SCROLLBAR_WIDTH, bottom, 0x30FFFFFF);
            int thumb = Math.max(16, (int) ((long) this.viewHeight() * this.viewHeight() / this.introHeight()));
            int thumbY = top + (int) ((long) (this.viewHeight() - thumb) * this.scroll / max);
            guiGraphics.fill(barX, thumbY, barX + SCROLLBAR_WIDTH, thumbY + thumb, 0xA8FFFFFF);
        }
    }
}
