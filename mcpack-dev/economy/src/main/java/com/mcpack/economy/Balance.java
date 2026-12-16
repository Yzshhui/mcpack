package com.mcpack.economy;

import net.minecraft.nbt.CompoundTag;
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
            to.getPersistentData().putLong(KEY, Math.max(0L, old.getLong(KEY)));
        }
    }
}
