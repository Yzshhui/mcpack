package com.mcpack.dungeonmanager.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

/**
 * 一条跟着某个玩家跑的循环音轨（D-096）：位置每 tick 追随那个玩家，
 * 走的时候淡入（音量 0.9）、站住淡出到 0 就自己停；音调按速度走（0.85 → 1.30）。
 *
 * <p>每首歌是一个 SoundEvent（trinket_music_1..4），创建时由 {@code ClientTrinketMusic} 随机挑一首，
 * 起步从曲头放；停下来淡出后音轨销毁，下次再走换一首。</p>
 */
public final class TrinketMusicInstance extends AbstractSoundInstance implements TickableSoundInstance {

    private static final float MAX_VOLUME = 0.9F;
    /** 服务端 3 tick 一包，1.5 秒没收到下一包就认定对方不响了。 */
    private static final long STALE_MS = 1500L;
    /** 音调映射（2026-12-17 用户定「移速慢要低调」）：0.03 格/tick → 0.85，0.28 格/tick 封顶 1.30。
     *  潜行 ~0.065 → ~0.91、走路 ~0.215 → ~1.18、疾跑 ~0.28 → 1.30。pitch 低也意味着播放变慢（拖沓）。 */
    private static final float PITCH_LOW_SPEED = 0.03F;
    private static final float PITCH_SPAN = 0.25F;
    private static final float PITCH_LOW = 0.85F;
    private static final float PITCH_MAX_ADD = 0.45F;

    private final int entityId;
    private boolean stopped;
    private boolean moving;
    private float targetPitch = 1.0F;
    private long lastHeardMs;

    public TrinketMusicInstance(int entityId, Entity e, SoundEvent event) {
        super(event, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
        this.entityId = entityId;
        this.looping = true;
        this.volume = 0.0F;
        this.pitch = PITCH_LOW;
        this.attenuation = SoundInstance.Attenuation.LINEAR;
        this.x = e.getX();
        this.y = e.getY() + 1.0D;
        this.z = e.getZ();
        this.lastHeardMs = System.currentTimeMillis();
    }

    /** 起始音量为 0，不 override 这个的话引擎不会给它分配声道。 */
    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public boolean isStopped() {
        return this.stopped;
    }

    public void hear(boolean moving, float speed, long nowMs) {
        this.moving = moving;
        this.lastHeardMs = nowMs;
        this.targetPitch = pitchFor(speed);
    }

    /** 对方不再佩戴（收到 active=false）：马上开始淡出。 */
    public void fadeOut() {
        this.moving = false;
        this.lastHeardMs = 0L;
    }

    static float pitchFor(float speed) {
        float t = Mth.clamp((speed - PITCH_LOW_SPEED) / PITCH_SPAN, 0.0F, 1.0F);
        return PITCH_LOW + PITCH_MAX_ADD * t;
    }

    @Override
    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        Entity e = mc.level == null ? null : mc.level.getEntity(entityId);
        if (e == null || !e.isAlive()) {
            this.volume = 0.0F;
            this.stopped = true;
            return;
        }
        this.x = e.getX();
        this.y = e.getY() + 1.0D;
        this.z = e.getZ();

        boolean stale = System.currentTimeMillis() - lastHeardMs > STALE_MS;
        float target = (stale || !moving) ? 0.0F : MAX_VOLUME;
        // 起音快、收尾再快一点（站住半秒左右就听不见了）
        this.volume += (target - this.volume) * (target > this.volume ? 0.25F : 0.4F);
        if (target <= 0.0F && this.volume < 0.004F) {
            this.volume = 0.0F;
            this.stopped = true;
        }
        this.pitch += (targetPitch - this.pitch) * 0.15F;
    }
}
