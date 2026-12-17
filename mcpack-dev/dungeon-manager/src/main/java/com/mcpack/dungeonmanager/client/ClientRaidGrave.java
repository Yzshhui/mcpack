package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.net.RaidGravePayload;

/**
 * 客户端侧记住墓碑坐标（D-072）：服务端每 10 tick 发给手持复活图腾的人。
 * 超过 {@link #STALE_MS} 没收到新包就当过期——图腾收起来 / 人救起了 / 离开副本，星屑指引自己消失。
 */
public final class ClientRaidGrave {

    /** 服务端每 0.5 秒一包，2.5 秒没动静就当过期了。 */
    private static final long STALE_MS = 2500L;

    private static volatile RaidGravePayload payload;
    private static volatile long atMs;

    private ClientRaidGrave() {
    }

    public static void accept(RaidGravePayload p) {
        payload = p;
        atMs = System.currentTimeMillis();
    }

    /** 当前有效的墓碑坐标；过期或没有返回 null。 */
    public static RaidGravePayload current() {
        RaidGravePayload p = payload;
        if (p == null || !p.present() || System.currentTimeMillis() - atMs > STALE_MS) {
            return null;
        }
        return p;
    }

    public static void clear() {
        payload = null;
    }
}
