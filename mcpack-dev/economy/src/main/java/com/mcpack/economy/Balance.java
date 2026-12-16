package com.mcpack.economy;

import net.minecraft.world.entity.player.Player;

/**
 * 玩家余额：存在玩家持久数据（Entity#getPersistentData，随玩家存档落盘）。
 * 纯数字，没有银行账户/利息（D-043）。硬币按面值换入换出（比例未定，先定 1 币 = 1 单位）。
 */
public final class Balance {
    public static final String KEY = "mcpack_economy:balance";
    /** 1 枚硬币 = 多少余额。D-043 里比例未定，先按 1:1，改这里一处即可。 */
    public static final long COIN_VALUE = 1L;

    private Balance() {
    }

    public static void setup() {
        // 占位：目前用玩家持久 NBT，不需要额外注册。
    }

    public static long get(Player player) {
        if (player == null) {
            return 0L;
        }
        return player.getPersistentData().getLong(KEY);
    }

    public static void set(Player player, long value) {
        if (player == null) {
            return;
        }
        player.getPersistentData().putLong(KEY, Math.max(0L, value));
    }

    public static long add(Player player, long delta) {
        long v = Math.max(0L, get(player) + delta);
        set(player, v);
        return v;
    }
}
