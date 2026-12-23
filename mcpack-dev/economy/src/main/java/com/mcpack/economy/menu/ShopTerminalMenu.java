package com.mcpack.economy.menu;

import com.mcpack.economy.Balance;
import com.mcpack.economy.EconomyMod;
import com.mcpack.economy.PriceTable;
import com.mcpack.economy.ShopCatalog;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * 商店方块菜单（D-043）：上面 9 格是回收格，点「回收全部」按价目表结算进余额；
 * 另外两个按钮是硬币 ↔ 余额兑换（都走 clickMenuButton，不需要自定义网络包）。
 */
public class ShopTerminalMenu extends AbstractContainerMenu {

    public static final int BUTTON_SELL = 0;
    public static final int BUTTON_WITHDRAW_COINS = 1;
    /**
     * 购买按钮起始 id（D-084）：{@code BUTTON_BUY_BASE + 商品序号 * BUY_COUNT_RANGE + (数量 - 1)}。
     * 数量上限 64（堆叠上限），一次点击就带上序号和数量，服务端不用记状态。
     */
    public static final int BUTTON_BUY_BASE = 100;
    public static final int BUY_COUNT_RANGE = 64;

    public static final int INPUT_SLOTS = 9;
    private static final int WITHDRAW_MAX = 64;

    private final Container input;
    private final Player owner;
    private int clientLow;
    private int clientHigh;

    public ShopTerminalMenu(int containerId, Inventory playerInventory) {
        super(EconomyMod.SHOP_MENU.get(), containerId);
        this.owner = playerInventory.player;
        this.input = new SimpleContainer(INPUT_SLOTS);

        for (int i = 0; i < INPUT_SLOTS; i++) {
            this.addSlot(new Slot(this.input, i, 8 + i * 18, 20));
        }
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, 9 + row * 9 + col, 8 + col * 18, 116 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 174));
        }

        // 余额（long）拆成两个 int DataSlot 同步到客户端。
        this.addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return (int) (Balance.get(ShopTerminalMenu.this.owner) & 0xFFFFFFFFL);
            }

            @Override
            public void set(int value) {
                ShopTerminalMenu.this.clientLow = value;
            }
        });
        this.addDataSlot(new DataSlot() {
            @Override
            public int get() {
                return (int) (Balance.get(ShopTerminalMenu.this.owner) >>> 32);
            }

            @Override
            public void set(int value) {
                ShopTerminalMenu.this.clientHigh = value;
            }
        });
    }

    /** 界面显示用的余额：客户端读同步值，服务端读持久数据。 */
    public long displayBalance() {
        if (this.owner != null && this.owner.level().isClientSide) {
            return (Integer.toUnsignedLong(this.clientHigh) << 32) | Integer.toUnsignedLong(this.clientLow);
        }
        return Balance.get(this.owner);
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return super.clickMenuButton(player, id);
        }
        if (id >= BUTTON_BUY_BASE) {
            int code = id - BUTTON_BUY_BASE;
            this.buy(serverPlayer, code / BUY_COUNT_RANGE, code % BUY_COUNT_RANGE + 1);
            return true;
        }
        switch (id) {
            case BUTTON_SELL -> {
                this.sellAll(serverPlayer);
                return true;
            }
            case BUTTON_WITHDRAW_COINS -> {
                this.withdrawCoins(serverPlayer);
                return true;
            }
            default -> {
                return super.clickMenuButton(player, id);
            }
        }
    }

    /** D-084 商店购买：按 shop.json 的买价 × 数量扣余额、给 count 个物品（数量夹在 1..堆叠上限）。 */
    private void buy(ServerPlayer player, int index, int count) {
        ItemStack goods = ShopCatalog.stack(index);
        int price = ShopCatalog.price(index);
        if (goods.isEmpty() || price <= 0) {
            return;
        }
        int max = Math.max(1, goods.getMaxStackSize());
        count = Math.max(1, Math.min(max, count));
        long total = (long) price * count;
        long balance = Balance.get(player);
        if (balance < total) {
            player.displayClientMessage(Component.translatable(
                    "message.mcpack_economy.cannot_afford", goods.getHoverName(), total), true);
            return;
        }
        long after = Balance.add(player, -total);
        ItemStack out = goods.copyWithCount(count);
        if (!player.getInventory().add(out)) {
            player.drop(out, false);
        }
        player.displayClientMessage(Component.translatable(
                "message.mcpack_economy.bought", goods.getHoverName(), count, total, after), true);
        this.broadcastChanges();
    }

    private void sellAll(ServerPlayer player) {
        // D-243：先把所有格子的「未取整回收价」加起来，最后整体向上取整一次——
        // 单件 ceil 会把 0.5 的台阶/木棍抬成 1，木板→台阶/木棍就能凭空翻倍。
        double sum = 0.0;
        int sold = 0;
        for (int i = 0; i < INPUT_SLOTS; i++) {
            ItemStack stack = this.input.getItem(i);
            if (stack.isEmpty() || !PriceTable.isSellable(stack)) {
                continue;
            }
            sum += PriceTable.sellValue(stack) * stack.getCount();
            sold += stack.getCount();
            this.input.setItem(i, ItemStack.EMPTY);
        }
        long total = sum > 0 ? (long) Math.ceil(sum - 1e-9) : 0L;
        if (total > 0) {
            long after = Balance.add(player, total);
            player.displayClientMessage(Component.translatable("message.mcpack_economy.sold", sold, total, after), true);
        } else {
            player.displayClientMessage(Component.translatable("message.mcpack_economy.nothing_sellable"), true);
        }
        this.broadcastChanges();
    }

    private void withdrawCoins(ServerPlayer player) {
        long balance = Balance.get(player);
        long canTake = Math.min(WITHDRAW_MAX, balance / Balance.COIN_VALUE);
        if (canTake <= 0) {
            player.displayClientMessage(Component.translatable("message.mcpack_economy.no_balance"), true);
            return;
        }
        int count = (int) canTake;
        long after = Balance.add(player, -count * Balance.COIN_VALUE);
        ItemStack coins = new ItemStack(EconomyMod.COIN.get(), count);
        if (!player.getInventory().add(coins)) {
            player.drop(coins, false);
        }
        player.displayClientMessage(Component.translatable("message.mcpack_economy.withdrawn", count, after), true);
        this.broadcastChanges();
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (player != null && !player.level().isClientSide) {
            for (int i = 0; i < INPUT_SLOTS; i++) {
                ItemStack stack = this.input.getItem(i);
                if (!stack.isEmpty()) {
                    this.input.setItem(i, ItemStack.EMPTY);
                    if (!player.getInventory().add(stack)) {
                        player.drop(stack, false);
                    }
                }
            }
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (slot == null || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < INPUT_SLOTS) {
            if (!this.moveItemStackTo(stack, INPUT_SLOTS, this.slots.size(), false)) {
                return ItemStack.EMPTY;
            }
        } else {
            if (!this.moveItemStackTo(stack, 0, INPUT_SLOTS, false)) {
                if (index >= 36) {
                    if (!this.moveItemStackTo(stack, INPUT_SLOTS, INPUT_SLOTS + 27, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(stack, INPUT_SLOTS + 27, INPUT_SLOTS + 36, false)) {
                    return ItemStack.EMPTY;
                }
            }
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return true;
    }
}
