package com.mcpack.dungeonmanager.menu;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidDimensions;
import com.mcpack.dungeonmanager.dimension.RaidExtraction;
import com.mcpack.dungeonmanager.dimension.RaidPreparation;
import com.mcpack.dungeonmanager.dimension.RaidSpec;
import com.mcpack.dungeonmanager.dimension.RaidTier;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * 副本选择菜单（D-045 / D-050）。
 *
 * <p>左栏选项：WDA 难度 1–4（各档随机抽）+ 灾变副本逐个并列（点了就是选它）；
 * 选中项用按钮 id {@code BUTTON_SELECT_BASE + 序号} 同步给服务端，序号 0–3 是难度档、
 * 4 起是 {@link RaidSpec#individualPool()} 的顺序。没选（-1）时「开始探索」不做事。</p>
 */
public class RaidPortalMenu extends AbstractContainerMenu {

    /** 按钮 id：开始探索。 */
    public static final int BUTTON_START_RAID = 0;

    /** 按钮 id：撤离（10 秒读条，D-028）。 */
    public static final int BUTTON_EXTRACT = 1;

    /** 按钮 id：选左栏选项。id = BUTTON_SELECT_BASE + 序号（D-045）。 */
    public static final int BUTTON_SELECT_BASE = 100;

    private final boolean inRaid;

    /** 当前选中的序号；-1 = 还没选。客户端自己点，服务端收到同一个按钮 id 后记下来。 */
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

    /** 左栏一共几项：有成员的难度档数 + 灾变副本数。 */
    public static int optionCount() {
        return RaidTier.active().size() + RaidSpec.individualPool().size() + RaidSpec.assaultPool().size();
    }

    /** 当前选中的序号（-1 = 未选）。 */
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
     * D-045：选的是难度档就在该档里随机抽；选的是灾变副本就进那一个。
     */
    private void startRaid(MinecraftServer server, ServerPlayer player) {
        if (this.selected < 0 || this.selected >= optionCount()) {
            return;
        }
        List<RaidTier> tiers = RaidTier.active();
        boolean started;
        if (this.selected < tiers.size()) {
            started = RaidPreparation.begin(server, player, tiers.get(this.selected));
        } else {
            List<RaidSpec> cataclysm = RaidSpec.individualPool();
            int index = this.selected - tiers.size();
            if (index < cataclysm.size()) {
                started = RaidPreparation.begin(server, player, cataclysm.get(index));
            } else {
                List<RaidSpec> assault = RaidSpec.assaultPool();
                started = RaidPreparation.begin(server, player, assault.get(index - cataclysm.size()));
            }
        }
        if (started) {
            // 准备期不需要界面：进度走 boss 栏，人可以走开去整理背包
            player.closeContainer();
        }
    }
}
