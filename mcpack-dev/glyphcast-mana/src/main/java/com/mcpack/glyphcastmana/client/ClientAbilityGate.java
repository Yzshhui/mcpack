package com.mcpack.glyphcastmana.client;

import com.glyphcast.client.DrawingController;
import com.glyphcast.client.GlyphKeys;
import com.mcpack.dungeonmanager.client.ClientAbilityCore;

/**
 * 客户端能力门（D-129）：dungeon-manager 同步过来的「当前激活能力」不是 glyphcast 时，
 * glyphcast 的输入层整块静默——V（脱手）/按住左键（绘制）/K（法术书）都不响应，
 * 正在画的直接取消。这样没装备法术书时不会空放，也不会和别的 mod 的 V 抢键。
 *
 * <p>只读 dungeon-manager 的一个 volatile 字符串，每 tick 一次字符串比较。</p>
 */
public final class ClientAbilityGate {
    public static final String ABILITY_ID = "glyphcast";

    private ClientAbilityGate() {
    }

    /** 当前激活的能力是不是 glyphcast。 */
    public static boolean unlocked() {
        return ClientAbilityCore.isActive(ABILITY_ID);
    }

    /** 能力被关掉时，把 glyphcast 正在进行的绘制取消掉（反射调它的私有 cancel）。 */
    public static void cancelDrawingIfNeeded() {
        if (DrawingController.mode() == DrawingController.Mode.DRAWING) {
            ClientDrawingGuard.cancelGlyphcastDrawing();
        }
    }

    /** 把 glyphcast 键位队列里攒着的点击清掉，免得下次解锁时这些旧点击一次性放出来。 */
    public static void drainQueuedClicks() {
        GlyphKeys.Input in = GlyphKeys.input;
        if (in == null) {
            return;
        }
        while (in.consumeDraw()) {
        }
        while (in.consumeCast()) {
        }
        while (in.consumeDetach()) {
        }
        while (in.consumeSpellbook()) {
        }
    }
}
