package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/**
 * 泰拉瑞亚长线副本的撤离手续费（D-242 / D-243 / D-245 / D-266）：
 * 手续费 =（带出总价值 − 带入总价值）× 10%，保险匣送出的那组不入账（它不走这条结算）。
 * 有价物品的价值按经济 mod 的 {@code PriceTable.rawValue}（表值 + 附魔 + 药水效果，不乘回收折扣，小数口径）；
 * 无价物品（价值 0、没法计价）按数量 10% 向上取整直接从背包扣掉（D-242 口径，用户未反对）。
 * 费用从玩家余额（{@code mcpack_economy:balance}，double，D-266 起可为小数）全数扣走；
 * D-268：余额允许为负数——扣不起就欠着（余额变负），但商店买东西有余额检查，欠钱买不了东西。
 */
public final class TerrariaFee {

    /** 进维度那一刻的背包价值快照（一次进入一份，撤离后清掉）。 */
    private static final Map<UUID, Double> ENTRY = new ConcurrentHashMap<>();

    private TerrariaFee() {
    }

    public static void snapshotEntry(ServerPlayer player) {
        double value = inventoryValue(player);
        ENTRY.put(player.getUUID(), value);
        DungeonManager.LOGGER.info("[dungeonmanager] {} terraria entry snapshot {} (carried-in value {})",
                player.getName().getString(), player.level().dimension().location(), fmt(value));
    }

    /** 撤离时结算；返回这条手续费（为了日志）。 */
    public static double settleExtraction(ServerPlayer player) {
        Double in = ENTRY.remove(player.getUUID());
        double inVal = in == null ? 0.0 : in;
        double outVal = inventoryValue(player);
        double due = Math.max(0.0, outVal - inVal);
        double fee = round2(due * 0.1);
        double paid = 0.0;
        if (fee > 0.0) {
            paid = chargeBalance(player, fee);
        }
        int removed = removeUnpricedTenth(player);
        double balanceAfter = balanceOf(player);
        DungeonManager.LOGGER.info("[dungeonmanager] {} terraria extraction fee: in {}, out {}, net {} -> fee {} "
                        + "(balance paid {}, balance now {}), unpriced items removed {}",
                player.getName().getString(), fmt(inVal), fmt(outVal), fmt(due), fmt(fee), fmt(paid),
                fmt(balanceAfter), removed);
        return fee;
    }

    /** 背包（物品栏 + 副手）总价值；经济 mod 不在 / 取不到就按 0 算。 */
    public static double inventoryValue(ServerPlayer player) {
        Method rawValue = rawValue();
        if (rawValue == null) {
            return 0.0;
        }
        double total = 0.0;
        var inv = player.getInventory();
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            try {
                double unit = (Double) rawValue.invoke(null, stack);
                if (unit > 0.0) {
                    total += unit * stack.getCount();
                }
            } catch (Throwable t) {
                DungeonManager.LOGGER.warn("[dungeonmanager] rawValue lookup failed", t);
                return 0.0;
            }
        }
        return round2(total);
    }

    /** 无价物品（价值 0）每堆扣掉 ceil(count × 10%) 个；数量 1 的堆按 ceil 也要扣 1 个（口径写明）。 */
    private static int removeUnpricedTenth(ServerPlayer player) {
        Method rawValue = rawValue();
        if (rawValue == null) {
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
                double unit = (Double) rawValue.invoke(null, stack);
                if (unit > 0.0) {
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

    /**
     * 从余额扣费（D-266：余额是 double；D-268：余额允许为负，手续费照收，扣不起就欠着）。
     * 不按余额夹取——一分不减地扣，余额可能变成负数（买东西那条路有余额检查，欠钱买不了）。
     */
    private static double chargeBalance(ServerPlayer player, double fee) {
        try {
            Class<?> balance = Class.forName("com.mcpack.economy.Balance");
            balance.getMethod("add", net.minecraft.world.entity.player.Player.class, double.class)
                    .invoke(null, player, -fee);
            return fee;
        } catch (ClassNotFoundException ignored) {
            return 0.0;
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] failed to charge terraria fee from balance", t);
            return 0.0;
        }
    }

    /** 只看一眼当前余额（日志用）；经济 mod 不在返回 0。 */
    private static double balanceOf(ServerPlayer player) {
        try {
            Class<?> balance = Class.forName("com.mcpack.economy.Balance");
            return (Double) balance.getMethod("get", net.minecraft.world.entity.player.Player.class)
                    .invoke(null, player);
        } catch (Throwable t) {
            return 0.0;
        }
    }

    /** 经济 mod 的价值口径（小数）；经济 mod 不在就返回 null。 */
    private static Method rawValue() {
        try {
            return Class.forName("com.mcpack.economy.PriceTable")
                    .getMethod("rawValue", ItemStack.class);
        } catch (ClassNotFoundException ignored) {
            return null;
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] PriceTable.rawValue missing", t);
            return null;
        }
    }

    /** 四舍五入到分（0.01），跟经济 mod 的 Money.round2 同口径。 */
    private static double round2(double v) {
        return Math.round(v * 100.0) / 100.0;
    }

    private static String fmt(double v) {
        double r = round2(v);
        return r == Math.floor(r) ? Long.toString((long) r) : Double.toString(r);
    }

    public static void reset() {
        ENTRY.clear();
    }
}
