package com.mcpack.killpop.client;

import com.mcpack.killpop.net.MobKillPopupPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;

/**
 * 击杀怪物弹窗的客户端状态（D-111）：哪只怪、什么时候杀的、连杀数。
 * 新包到了就重置计时，动画重播一遍（「再杀再弹」）。
 */
public final class ClientMobKillPopup {

    /** 两杀间隔短于这个毫秒数算连杀。 */
    private static final long COMBO_WINDOW_MS = 1500L;

    /** 连杀越多音调越高，最多抬 5 档。 */
    private static final int MAX_COMBO_PITCH_STEPS = 5;

    private static volatile ResourceLocation entityId;
    private static volatile long atMs;
    private static volatile int combo;

    private ClientMobKillPopup() {
    }

    /** 服务端下发（主线程排队后调用）。 */
    public static void accept(MobKillPopupPayload payload) {
        long now = System.currentTimeMillis();
        boolean chain = entityId != null && now - atMs <= COMBO_WINDOW_MS;
        combo = chain ? combo + 1 : 1;
        entityId = payload.entityId();
        atMs = now;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSoundManager() != null) {
            float pitch = 1.25F + Math.min(combo - 1, MAX_COMBO_PITCH_STEPS) * 0.06F;
            mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.PLAYER_ATTACK_STRONG, pitch, 0.55F));
        }
    }

    public static ResourceLocation entityId() {
        return entityId;
    }

    public static long atMs() {
        return atMs;
    }

    public static int combo() {
        return combo;
    }

    public static void clear() {
        entityId = null;
        atMs = 0L;
        combo = 0;
    }
}
