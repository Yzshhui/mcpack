package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.net.AbilityCorePayload;
import java.util.Objects;

/**
 * 客户端侧的能力核心状态（D-129）：服务端同步过来的「当前激活的是哪个世界的能力」。
 *
 * <p>给附属的客户端输入门用（例如没激活 glyphcast 时，glyphcast 的 V / 按住左键 / K 全部不响应）。
 * 读的是一次 volatile 字符串比较，能在每 tick 调，不做分配。</p>
 */
public final class ClientAbilityCore {
    private static volatile String active = "";

    private ClientAbilityCore() {
    }

    public static void accept(AbilityCorePayload payload) {
        String ability = payload.ability();
        active = ability == null ? "" : ability;
    }

    /** 该能力此刻在客户端看来是否激活。 */
    public static boolean isActive(String abilityId) {
        return abilityId != null && abilityId.equals(active);
    }

    public static String active() {
        return Objects.requireNonNullElse(active, "");
    }

    /** 退出世界 / 被服务器清空时重置（下次同步前按未激活处理）。 */
    public static void clear() {
        active = "";
    }
}
