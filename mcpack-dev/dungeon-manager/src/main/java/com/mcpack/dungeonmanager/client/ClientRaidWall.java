package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.net.RaidWallPayload;

/**
 * 客户端侧记住当前副本的边界（服务端通过 {@link RaidWallPayload} 下发）。
 * 渲染在 {@link RaidWallRenderer} 里，判定用不着它——扣血是服务端的事。
 */
public final class ClientRaidWall {

    private static volatile RaidWallPayload current;

    private ClientRaidWall() {
    }

    public static void accept(RaidWallPayload payload) {
        // D-105：halfSize <= 0 = 服务端发来的「清掉边界」
        current = payload != null && payload.halfSize() > 0 ? payload : null;
    }

    public static RaidWallPayload current() {
        return current;
    }

    public static void clear() {
        current = null;
    }
}
