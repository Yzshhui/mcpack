package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.net.TrinketMusicPayload;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/**
 * 走调八音盒（D-093）的客户端：给每个附近正在戴八音盒的玩家维护一条循环音轨
 * （{@link TrinketMusicInstance}）。状态包到了就更新「在不在走 + 多快」，
 * 单条音轨在 tick 里自己淡入淡出、自己停掉。
 */
@EventBusSubscriber(modid = DungeonManager.MODID,
        bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ClientTrinketMusic {

    private static final Map<Integer, TrinketMusicInstance> VOICES = new HashMap<>();
    private static final RandomSource RANDOM = RandomSource.create();
    private static int lastTrack = -1;

    private ClientTrinketMusic() {
    }

    /** 从曲库里随机挑一首，别跟上一次那首重复（四首时 1/3 概率重复偏吵）。 */
    private static SoundEvent pickTrack() {
        int n = DungeonManager.TRINKET_MUSICS.size();
        int idx = RANDOM.nextInt(n);
        if (n > 1 && idx == lastTrack) {
            idx = (idx + 1 + RANDOM.nextInt(n - 1)) % n;
        }
        lastTrack = idx;
        return DungeonManager.TRINKET_MUSICS.get(idx).get();
    }

    /** 服务端下发（主线程排队后调用）。 */
    public static void accept(TrinketMusicPayload p) {
        TrinketMusicInstance voice = VOICES.get(p.entityId());
        if (!p.active()) {
            if (voice != null) {
                voice.fadeOut();
            }
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        Entity e = mc.level.getEntity(p.entityId());
        if (e == null) {
            return;
        }
        if (voice == null) {
            // 站着不起音轨：没人听就不占声道，下次起步从曲头开始、还能换一首
            if (!p.moving()) {
                return;
            }
            voice = new TrinketMusicInstance(p.entityId(), e, pickTrack());
            VOICES.put(p.entityId(), voice);
            mc.getSoundManager().play(voice);
        }
        voice.hear(p.moving(), p.speed(), System.currentTimeMillis());
    }

    @SubscribeEvent
    public static void onTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            VOICES.clear();
            return;
        }
        VOICES.entrySet().removeIf(en -> en.getValue().isStopped());
    }
}
