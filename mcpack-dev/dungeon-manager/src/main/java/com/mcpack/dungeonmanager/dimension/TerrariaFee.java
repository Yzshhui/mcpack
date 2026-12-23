package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 泰拉瑞亚长线副本的撤离手续费（D-242 / D-243 / D-245）：
 * 手续费 =（带出总价值 − 带入总价值）× 10%，保险匣送出的那组不入账（它不走这条结算）。
 * 有价物品的价值按经济 mod 的 {@code PriceTable.unitValue}（表值 + 附魔 + 药水效果，不乘回收折扣）；
 * 无价物品（价值 0、没法计价）按数量 10% 向上取整直接从背包扣掉（D-242 口径，用户未反对）。
 * 费用从玩家余额（{@code mcpack_economy:balance}）扣，余额不够就扣到 0。
 */
public final class TerrariaFee {

    /** 进维度那一刻的背包价值快照（一次进入一份，撤离后清掉）。 */
    private static final Map<UUID, Long> ENTRY = new ConcurrentHashMap<>();

    private TerrariaFee() {
    }

    public static void snapshotEntry(ServerPlayer player) {
        long value = inventoryValue(player);
        ENTRY.put(player.getUUID(), value);
        DungeonManager.LOGGER.info("[dungeonmanager] {} terraria entry snapshot {} (carried-in value {})",
                player.getName().getString(), player.level().dimension().location(), value);
    }

    /** 撤离时结算；返回这条手续费（为了日志）。 */
    public static long settleExtraction(ServerPlayer player) {
        Long in = ENTRY.remove(player.getUUID());
        long inVal = in == null ? 0L : in;
        long outVal = inventoryValue(player);
        long due = Math.max(0L, outVal - inVal);
        long fee = due / 10L;
        long paid = 0L;
        if (fee > 0L) {
            paid = chargeBalance(player, fee);
        }
        int removed = removeUnpricedTenth(player);
        DungeonManager.LOGGER.info("[dungeonmanager] {} terraria extraction fee: in {}, out {}, net {} -> fee {} "
                        + "(balance paid {}), unpriced items removed {}",
                player.getName().getString(), inVal, outVal, due, fee, paid, removed);
        return fee;
    }

    /** 背包（物品栏 + 副手）总价值；经济 mod 不在 / 取不到就按 0 算。 */
    public static long inventoryValue(ServerPlayer player) {
        Method unitValue = unitValue();
        if (unitValue == null) {
            return 0L;
        }
        long total = 0L;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            try {
                int unit = (Integer) unitValue.invoke(null, stack);
                if (unit > 0) {
                    total += (long) unit * stack.getCount();
                }
            } catch (Throwable t) {
                DungeonManager.LOGGER.warn("[dungeonmanager] unitValue lookup failed", t);
                return 0L;
            }
        }
        return total;
    }

    /** 无价物品（价值 0）每堆扣掉 ceil(count × 10%) 个；数量 1 的堆按 ceil 也要扣 1 个（口径写明）。 */
    private static int removeUnpricedTenth(ServerPlayer player) {
        Method unitValue = unitValue();
        if (unitValue == null) {
            return 0;
        }
        int removed = 0;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            try {
                int unit = (Integer) unitValue.invoke(null, stack);
                if (unit > 0) {
                    continue;
                }
            } catch (Throwable t) {
                continue;
            }
            int cut = (int) Math.ceil(stack.getCount() * 0.1D);
            if (cut <= 0) {
                continue;
            }
            if (cut >= stack.getCount()) {
                inv.setItem(i, ItemStack.EMPTY);
                removed += stack.getCount();
            } else {
                stack.shrink(cut);
                removed += cut;
            }
        }
        return removed;
    }

    private static long chargeBalance(ServerPlayer player, long fee) {
        try {
            Class<?> balance = Class.forName("com.mcpack.economy.Balance");
            long have = (Long) balance.getMethod("get", net.minecraft.world.entity.player.Player.class)
                    .invoke(null, player);
            long pay = Math.min(have, fee);
            if (pay > 0L) {
                balance.getMethod("add", net.minecraft.world.entity.player.Player.class, long.class)
                        .invoke(null, player, -pay);
            }
            return pay;
        } catch (ClassNotFoundException ignored) {
            return 0L;
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] failed to charge terraria fee from balance", t);
            return 0L;
        }
    }

    private static Method unitValue() {
        try {
            return Class.forName("com.mcpack.economy.PriceTable")
                    .getMethod("unitValue", ItemStack.class);
        } catch (ClassNotFoundException ignored) {
            return null;
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] PriceTable.unitValue missing", t);
            return null;
        }
    }

    public static void reset() {
        ENTRY.clear();
    }
}
