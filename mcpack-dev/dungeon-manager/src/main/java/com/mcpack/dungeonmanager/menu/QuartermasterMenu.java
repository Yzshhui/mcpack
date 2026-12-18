package com.mcpack.dungeonmanager.menu;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidMerchant;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;

/**
 * 军械商商品页的菜单（D-160，2026-12-19）。没有物品槽，只是个壳：库存走 {@link ContainerData} 同步给客户端，
 * 购买走 {@link #clickMenuButton}（id = {@link #BUTTON_BUY_BASE} + 货号）。
 *
 * <p>面板：9 条货（{@link RaidMerchant#goodsCount()}），每条剩几件点 {@link #stock(int)} 读。</p>
 */
public class QuartermasterMenu extends AbstractContainerMenu {

    /** 按钮 id：买第 i 条货 = BUTTON_BUY_BASE + i。 */
    public static final int BUTTON_BUY_BASE = 100;

    private final ContainerData stockData;

    public QuartermasterMenu(int containerId, Inventory playerInventory) {
        super(DungeonManager.QUARTERMASTER_MENU.get(), containerId);
        int n = RaidMerchant.goodsCount();
        int[] stock = new int[n];
        Player player = playerInventory.player;
        if (player != null) {
            int[] live = RaidMerchant.stockOf(player.level().dimension());
            if (live != null && live.length == n) {
                stock = live; // 服务端：直接看这局那份库存数组（端游单机同 JVM 也是它）
            }
        }
        this.stockData = new StockData(stock);
        this.addDataSlots(this.stockData);
    }

    /** 第 index 条货还剩几件（客户端读同步过来的值）。 */
    public int stock(int index) {
        return index < 0 || index >= this.stockData.getCount() ? 0 : this.stockData.get(index);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (player instanceof ServerPlayer serverPlayer) {
            if (id >= BUTTON_BUY_BASE && id < BUTTON_BUY_BASE + RaidMerchant.goodsCount()) {
                RaidMerchant.buy(serverPlayer, id - BUTTON_BUY_BASE);
                this.broadcastChanges();
                return true;
            }
            return true;
        }
        return super.clickMenuButton(player, id);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }

    /** 把 int[] 当成 ContainerData（addDataSlots 会按它同步、on 客户端写入同一数组）。 */
    private static final class StockData implements ContainerData {
        private final int[] values;

        StockData(int[] values) {
            this.values = values;
        }

        @Override
        public int get(int index) {
            return index >= 0 && index < this.values.length ? this.values[index] : 0;
        }

        @Override
        public void set(int index, int value) {
            if (index >= 0 && index < this.values.length) {
                this.values[index] = value;
            }
        }

        @Override
        public int getCount() {
            return this.values.length;
        }
    }
}
