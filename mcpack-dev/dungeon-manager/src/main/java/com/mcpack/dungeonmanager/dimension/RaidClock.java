package com.mcpack.dungeonmanager.dimension;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;

/**
 * 副本计时（D-022 / D-024）。
 *
 * 钟从**维度创建那一刻**开始算，不是玩家进入那一刻；整局共享一个钟，不做每人一份。
 * 时间用 MinecraftServer.getTickCount() 记，暂停/卡顿时不会跳变。
 */
public final class RaidClock {

    /**
     * 默认限时长：30 分钟。每局的实际时长由 {@link RaidSpec#durationTicks()} 决定
     * （D-036 逐副本精调；{@code -Ddungeonmanager.raidSeconds=N} 只改这个默认值）。
     */
    public static final int DURATION_TICKS = resolveDurationTicks();

    /** 最后一段进警告配色：60 秒，短局按比例缩。不限时的局不警告。 */
    public static int warningTicks(ResourceKey<Level> key) {
        int duration = durationOf(key);
        if (duration <= 0) {
            return 0;
        }
        return Math.min(60 * 20, duration / 2);
    }

    private static int resolveDurationTicks() {
        String raw = System.getProperty("dungeonmanager.raidSeconds");
        if (raw != null) {
            try {
                int seconds = Integer.parseInt(raw.trim());
                if (seconds > 0) {
                    return seconds * 20;
                }
            } catch (NumberFormatException e) {
                // 忽略，回落默认值
            }
        }
        return 30 * 60 * 20;
    }

    private static final Map<ResourceKey<Level>, Integer> START = new ConcurrentHashMap<>();
    private static final Map<ResourceKey<Level>, Integer> DURATION = new ConcurrentHashMap<>();
    private static final Map<ResourceKey<Level>, Boolean> FIRED = new ConcurrentHashMap<>();

    private RaidClock() {
    }

    /** 维度造好时调一次，记下开局 tick（用默认时长）。 */
    public static void begin(ResourceKey<Level> key, int tickCount) {
        begin(key, tickCount, DURATION_TICKS);
    }

    /** 按这一局自己的时长开局（D-036：限时是每个副本的参数，不是全局常量）。 */
    public static void begin(ResourceKey<Level> key, int tickCount, int durationTicks) {
        START.put(key, tickCount);
        DURATION.put(key, durationTicks);
        FIRED.remove(key);
    }

    /** 这一局的限时；没有记录就当默认值。 */
    public static int durationOf(ResourceKey<Level> key) {
        return DURATION.getOrDefault(key, DURATION_TICKS);
    }

    /** 这一局是不是不限时（D-051：durationTicks <= 0 = 不限时，到点不处死）。 */
    public static boolean isUnlimited(ResourceKey<Level> key) {
        return durationOf(key) <= 0;
    }

    public static boolean hasClock(ResourceKey<Level> key) {
        return START.containsKey(key);
    }

    /** 剩余 tick；负数 = 已超时。没有记录就当刚开局（返回全长）。 */
    public static int remaining(ResourceKey<Level> key, int tickCount) {
        Integer start = START.get(key);
        if (start == null) {
            return durationOf(key);
        }
        return durationOf(key) - (tickCount - start);
    }

    /** 首次到点返回 true，之后一直 false——防每秒重复处死、重复刷日志。 */
    public static boolean markTimedOut(ResourceKey<Level> key) {
        return FIRED.putIfAbsent(key, Boolean.TRUE) == null;
    }

    /**
     * 临时给这一局的倒计时加时（只改内存里这一局的时长，不碰 pool.json / 配置；
     * 维度一拆就随 {@link #forget} 没掉，重启服务端也失效）。
     * 返回加完之后的剩余 tick；这一局不限时（没有倒计时可加）返回 -1。
     */
    public static int addTime(ResourceKey<Level> key, int tickCount, int extraTicks) {
        int duration = durationOf(key);
        if (duration <= 0) {
            return -1;
        }
        if (extraTicks <= 0) {
            return remaining(key, tickCount);
        }
        DURATION.put(key, duration + extraTicks);
        // 之前到过点（FIRED 置位）的局加时后要让到点判定重新生效
        FIRED.remove(key);
        if (!START.containsKey(key)) {
            START.put(key, tickCount);
        }
        return remaining(key, tickCount);
    }

    public static void forget(ResourceKey<Level> key) {
        START.remove(key);
        DURATION.remove(key);
        FIRED.remove(key);
    }

    public static void reset() {
        START.clear();
        DURATION.clear();
        FIRED.clear();
    }
}
