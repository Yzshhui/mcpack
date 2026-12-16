package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.net.RaidAnnouncePayload;
import com.mcpack.dungeonmanager.net.RaidHudPayload;

/**
 * 客户端侧记住副本 HUD 的当前数据（服务端每秒下发一次）。
 * 超过 {@link #STALE_MS} 没收到新包就当过期——玩家死了 / 撤离回主世界后，
 * 服务端不再发，侧栏自己消失，不需要额外发「清空」包。
 */
public final class ClientRaidHud {

    /** 服务端每秒发包一次，2.5 秒没动静说明已经不在副本里了。 */
    private static final long STALE_MS = 2500L;

    private static volatile RaidHudPayload hud;
    private static volatile long hudAtMs;

    private static volatile RaidAnnouncePayload announce;
    private static volatile long announceAtMs;

    private ClientRaidHud() {
    }

    public static void accept(RaidHudPayload payload) {
        hud = payload;
        hudAtMs = System.currentTimeMillis();
    }

    /** 当前有效的侧栏数据；过期返回 null。 */
    public static RaidHudPayload current() {
        RaidHudPayload p = hud;
        if (p == null || System.currentTimeMillis() - hudAtMs > STALE_MS) {
            return null;
        }
        return p;
    }

    public static void acceptAnnounce(RaidAnnouncePayload payload) {
        announce = payload;
        announceAtMs = System.currentTimeMillis();
    }

    public static RaidAnnouncePayload announce() {
        return announce;
    }

    public static long announceAtMs() {
        return announceAtMs;
    }

    public static void clear() {
        hud = null;
        announce = null;
    }
}
