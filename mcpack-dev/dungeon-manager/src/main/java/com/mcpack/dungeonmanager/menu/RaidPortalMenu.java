package com.mcpack.dungeonmanager.menu;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidDimensions;
import com.mcpack.dungeonmanager.dimension.RaidExtraction;
import com.mcpack.dungeonmanager.dimension.RaidPreparation;
import com.mcpack.dungeonmanager.dimension.RaidSeries;
import com.mcpack.dungeonmanager.dimension.RaidSpec;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * 副本选择菜单（D-045 / D-050；三列改版：最左系列 / 中间条目 / 右栏简介）。
 *
 * <p>按钮 id 编码：</p>
 * <ul>
 *   <li>选条目：{@code BUTTON_SELECT_BASE + 全局序号}。全局序号见 {@link RaidSeries#globalIndex}
 *       ——按枚举顺序把各系列 {@code options()} 首尾相接数出来，客户端和服务端用同一份
 *       {@link RaidSpec#POOL} 计算，服务端不需要持久系列状态。</li>
 *   <li>选系列（点击时清空当前选中）：{@code BUTTON_SERIES_BASE + 系列枚举序号}。服务端只把
 *       {@code selected} 清成 -1，不记系列。</li>
 * </ul>
 * <p>没选（-1）时「开始探索」不做事。</p>
 */
public class RaidPortalMenu extends AbstractContainerMenu {

    /** 按钮 id：开始探索。 */
    public static final int BUTTON_START_RAID = 0;

    /** 按钮 id：撤离（10 秒读条，D-028）。 */
    public static final int BUTTON_EXTRACT = 1;

    /** 按钮 id：选中间列表条目。id = BUTTON_SELECT_BASE + 全局序号。 */
    public static final int BUTTON_SELECT_BASE = 100;

    /** 按钮 id：选最左系列。id = BUTTON_SERIES_BASE + 系列枚举序号（WDA / 灾变 / 霓虹界）。 */
    public static final int BUTTON_SERIES_BASE = 200;

    private final boolean inRaid;

    /** 当前选中的全局序号；-1 = 还没选。客户端自己点，服务端收到同一个按钮 id 后记下来。 */
    private int selected = -1;

    public RaidPortalMenu(int containerId, Inventory playerInventory) {
        super(DungeonManager.RAID_MENU.get(), containerId);
        Player player = playerInventory.player;
        this.inRaid = player != null && RaidDimensions.isRaidDimension(player.level().dimension());
    }

    /** 面板是在副本维度里开的吗——UI 用它决定显示「开始探索」还是「撤离」。 */
    public boolean isInRaid() {
        return this.inRaid;
    }

    /** 全部系列的条目总数（＝选中序号的上界）。 */
    public static int optionCount() {
        return RaidSeries.totalOptions();
    }

    /** 当前选中的全局序号（-1 = 未选）。 */
    public int selectedIndex() {
        return this.selected;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        // TODO 里程碑 2：方块被拆后应关闭菜单，接 ContainerLevelAccess 校验。
        return true;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return super.clickMenuButton(player, id);
        }
        MinecraftServer server = serverPlayer.server;
        if (server == null) {
            return true;
        }
        try {
            int seriesCount = RaidSeries.values().length;
            if (!this.inRaid && id >= BUTTON_SERIES_BASE && id < BUTTON_SERIES_BASE + seriesCount) {
                // 切换系列：客户端本地已清空选中，服务端也只清选中，不持久系列状态
                this.selected = -1;
                return true;
            }
            if (!this.inRaid && id >= BUTTON_SELECT_BASE && id < BUTTON_SELECT_BASE + optionCount()) {
                this.selected = id - BUTTON_SELECT_BASE;
                return true;
            }
            if (id == BUTTON_START_RAID && !this.inRaid) {
                startRaid(server, serverPlayer);
                return true;
            }
            if (id == BUTTON_EXTRACT && this.inRaid) {
                RaidExtraction.start(serverPlayer);
                // 读条走 boss 栏进度条，界面收掉，让玩家看路
                serverPlayer.closeContainer();
                return true;
            }
        } catch (Exception e) {
            DungeonManager.LOGGER.error("[dungeonmanager] failed to handle menu button {}", id, e);
        }
        return super.clickMenuButton(player, id);
    }

    /**
     * D-035：点「开始探索」后交给 {@link RaidPreparation} 走准备期（locate → 5 秒倒计时 → 传送 → 报幕）。
     * 选的是难度档（WDA 难度 1）就在该档里随机抽；选的是具体副本就进那一个。
     */
    private void startRaid(MinecraftServer server, ServerPlayer player) {
        if (this.selected < 0 || this.selected >= optionCount()) {
            return;
        }
        RaidSeries.Resolved resolved = RaidSeries.resolve(this.selected);
        if (resolved == null) {
            return;
        }
        RaidSeries.Option option = resolved.option();
        boolean started = option.isTier()
                ? RaidPreparation.begin(server, player, option.tier())
                : RaidPreparation.begin(server, player, option.spec());
        if (started) {
            // 准备期不需要界面：进度走 boss 栏，人可以走开去整理背包
            player.closeContainer();
        }
    }
}
