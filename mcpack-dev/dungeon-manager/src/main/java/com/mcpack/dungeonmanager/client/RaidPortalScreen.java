package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.dimension.RaidRequirement;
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
 * 副本入口 UI（D-017 / D-045）。
 *
 * <p>左栏选副本：WDA 难度 1–4（每档进本时随机抽一个）+ 灾变副本逐个并列；
 * 右栏开场是空的，点了左栏才显示这一项的介绍（难度档 = 副本数 + 成员名单，
 * 灾变 = 限时 / 维度 / 撤离条件）。「开始探索」固定在右栏右下角（不随简介滚动），
 * 没选时不亮。</p>
 *
 * <p>选择状态存在 Screen 里（高亮 ▶），点一下就把 {@code BUTTON_SELECT_BASE + 序号}
 * 发给服务端记下来，所以不需要额外网络包。</p>
 */
public class RaidPortalScreen extends AbstractContainerScreen<RaidPortalMenu> {

    /** 面板压到 272×236：原版 GUI 缩放后可视高度最小 240，原 300×316 在缩放 4 下会被裁掉。 */
    private static final int PANEL_WIDTH = 272;
    private static final int PANEL_HEIGHT = 236;
    private static final int ROW_HEIGHT = 14;
    private static final int ROW_GAP = 15;
    private static final int LIST_TOP = 20;
    private static final int LIST_X = 6;
    private static final int LIST_WIDTH = 92;
    private static final int INTRO_X = 108;
    private static final int INTRO_WIDTH = 146;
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
    /** 左栏一屏放得下几个按钮（难 1–5 + 灾变 9 + 袭击 1 = 15 项，一屏 13 个，滚着看）。 */
    private static final int VISIBLE_ROWS = (PANEL_HEIGHT - LIST_TOP - BOTTOM_PAD) / ROW_GAP;

    private int selected;
    /** 右栏滚动偏移（像素），内容超出可视高度才能滚；换选项时清零。 */
    private int scroll;
    /** 左栏滚动起点（第几项），选项超过一屏才用得上。 */
    private int leftScroll;
    private Button startButton;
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
        List<Component> labels = this.optionLabels();
        int maxLeft = Math.max(0, labels.size() - VISIBLE_ROWS);
        if (this.selected >= 0) {
            // 选中项滚出窗口时把它滚回可视区
            this.leftScroll = Math.max(0, Math.min(maxLeft,
                    this.selected < this.leftScroll ? this.selected
                            : (this.selected >= this.leftScroll + VISIBLE_ROWS ? this.selected - VISIBLE_ROWS + 1 : this.leftScroll)));
        }
        this.leftScroll = Math.max(0, Math.min(maxLeft, this.leftScroll));
        for (int i = 0; i < labels.size(); i++) {
            final int index = i;
            int row = i - this.leftScroll;
            Button option = Button.builder(this.label(labels.get(i), i == this.selected),
                            b -> this.select(index))
                    .bounds(this.leftPos + LIST_X, this.topPos + LIST_TOP + row * ROW_GAP,
                            LIST_WIDTH, ROW_HEIGHT)
                    .build();
            option.visible = row >= 0 && row < VISIBLE_ROWS;
            this.optionButtons.add(option);
            this.addRenderableWidget(option);
        }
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

    /** 左栏每一项的名字：有成员的 WDA 难度档（按难度升序）在前，灾变副本按 POOL 顺序逐个跟在后面（不合并）。 */
    private List<Component> optionLabels() {
        List<Component> out = new ArrayList<>();
        for (RaidTier tier : RaidTier.active()) {
            out.add(Component.translatable(tier.translationKey()));
        }
        for (RaidSpec spec : RaidSpec.individualPool()) {
            out.add(spec.nameComponent());
        }
        for (RaidSpec spec : RaidSpec.assaultPool()) {
            out.add(spec.nameComponent());
        }
        return out;
    }

    private void select(int index) {
        this.selected = index;
        this.scroll = 0;
        List<Component> labels = this.optionLabels();
        for (int i = 0; i < this.optionButtons.size() && i < labels.size(); i++) {
            this.optionButtons.get(i).setMessage(this.label(labels.get(i), i == index));
        }
        if (this.startButton != null) {
            this.startButton.active = true;
        }
        this.click(RaidPortalMenu.BUTTON_SELECT_BASE + index);
    }

    private Component label(Component name, boolean active) {
        return Component.literal(active ? MARK : BLANK).append(name);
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
        List<RaidTier> tiers = RaidTier.active();
        if (this.selected < 0) {
            return lines;
        }
        if (this.selected < tiers.size()) {
            RaidTier tier = tiers.get(this.selected);
            List<RaidSpec> members = tier.members();
            lines.add(Component.translatable(tier.translationKey()));
            lines.add(Component.translatable("gui.dungeonmanager.intro_tier_summary", members.size()));
            for (RaidSpec spec : members) {
                lines.add(Component.literal("· ").append(spec.nameComponent())
                        .append(Component.literal("  ")).append(this.durationLine(spec)));
            }
            return lines;
        }
        List<RaidSpec> cataclysm = RaidSpec.individualPool();
        int index = this.selected - tiers.size();
        RaidSpec spec;
        if (index < cataclysm.size()) {
            spec = cataclysm.get(index);
        } else {
            List<RaidSpec> assault = RaidSpec.assaultPool();
            int ai = index - cataclysm.size();
            if (ai >= assault.size()) {
                return lines;
            }
            spec = assault.get(ai);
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
        }
        lines.add(spec.hasTimeLimit()
                ? Component.translatable("gui.dungeonmanager.intro_time_limit", this.durationLine(spec))
                : Component.translatable("gui.dungeonmanager.intro_untimed"));
        for (RaidRequirement requirement : spec.requirements()) {
            lines.add(requirement.describeOnly());
        }
        return lines;
    }

    private Component durationLine(RaidSpec spec) {
        return spec.hasTimeLimit()
                ? Component.translatable("gui.dungeonmanager.minutes", spec.durationTicks() / 1200)
                : Component.translatable("gui.dungeonmanager.intro_untimed");
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!this.menu.isInRaid()) {
            int maxLeft = Math.max(0, this.optionLabels().size() - VISIBLE_ROWS);
            boolean overLeft = mouseX >= this.leftPos + LIST_X - 2
                    && mouseX <= this.leftPos + LIST_X + LIST_WIDTH + 2
                    && mouseY >= this.topPos + LIST_TOP
                    && mouseY <= this.topPos + this.imageHeight - BOTTOM_PAD;
            if (maxLeft > 0 && overLeft && scrollY != 0) {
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
            // 右栏：淡一点的底 + 一条竖线跟左栏隔开；底部一条横线隔出固定的按钮条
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
