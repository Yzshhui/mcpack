package com.mcpack.economy;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;

/**
 * 玩家余额：存在玩家持久数据（Entity#getPersistentData，随玩家存档落盘）。
 * 纯数字，没有银行账户/利息（D-043）。硬币按面值换入换出（1 币 = 1 余额）。
 * D-266（2026-12-24 用户定）：余额允许小数（木棍回收 0.45 这类不再取整），存 double、落到分（0.01）。
 * D-268（2026-12-24 用户定）：**余额允许为负数**（泰拉撤离手续费交不起就欠着，下不封顶）；
 * 但买东西一律不许欠钱——扣款前必须余额够（见 ShopTerminalMenu.buy 的余额检查）。
 * 老存档里是 long 的整数余额——{@code getDouble} 对任意数值型 NBT 都能取值，读档自动兼容。
 */
public final class Balance {
    public static final String KEY = "mcpack_economy:balance";
    /** 1 枚硬币 = 多少余额。D-043 里比例未定，先按 1:1，改这里一处即可。 */
    public static final double COIN_VALUE = 1.0;

    private Balance() {
    }

    public static void setup() {
        // 占位：目前用玩家持久 NBT，不需要额外注册。
    }

    public static double get(Player player) {
        if (player == null) {
            return 0.0;
        }
        return Money.round2(player.getPersistentData().getDouble(KEY));
    }

    public static void set(Player player, double value) {
        if (player == null) {
            return;
        }
        player.getPersistentData().putDouble(KEY, Money.round2(value));
    }

    public static double add(Player player, double delta) {
        double v = Money.round2(get(player) + delta);
        set(player, v);
        return v;
    }

    /**
     * 重生 / 换维度时把余额从旧实体搬到新实体。
     * 根上的持久 NBT 不会自动跟着走：NeoForge 的 {@code ServerPlayer.restoreFrom} 只把
     * "PlayerPersisted" 这个子标签抄过去（21.1.268 字节码核实），其它键在玩家死亡重生后全丢。
     * 由 {@code EconomyMod.onPlayerClone}（PlayerEvent.Clone）调用。
     */
    public static void copy(Player from, Player to) {
        if (from == null || to == null) {
            return;
        }
        CompoundTag old = from.getPersistentData();
        if (old.contains(KEY)) {
            to.getPersistentData().putDouble(KEY, Money.round2(old.getDouble(KEY)));
        }
    }
}
