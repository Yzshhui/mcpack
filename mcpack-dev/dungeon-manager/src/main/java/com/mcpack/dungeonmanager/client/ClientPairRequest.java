package com.mcpack.dungeonmanager.client;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.net.PairRejectPayload;
import com.mcpack.dungeonmanager.net.PairRequestPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 连结石「收到连结请求」的客户端状态（D-104）：服务端发一包，客户端在 HUD 固定位置画提示；
 * 提示在的时候按左键 = 拒绝（发包回服务端），不吃这次点击，免得顺手挖方块。
 */
@EventBusSubscriber(modid = DungeonManager.MODID, bus = EventBusSubscriber.Bus.GAME, value = Dist.CLIENT)
public final class ClientPairRequest {

    private static volatile Component from;
    private static volatile long expireAtMs;

    private ClientPairRequest() {
    }

    public static void accept(PairRequestPayload payload) {
        if (!payload.present()) {
            clear();
            return;
        }
        from = payload.from();
        expireAtMs = System.currentTimeMillis() + Math.max(0, payload.ttlSeconds()) * 1000L;
    }

    /** 当前有效的请求发出者；没有或已过期返回 null。 */
    public static Component from() {
        Component f = from;
        if (f == null || System.currentTimeMillis() > expireAtMs) {
            return null;
        }
        return f;
    }

    public static int remainSeconds() {
        return Math.max(0, (int) ((expireAtMs - System.currentTimeMillis()) / 1000L));
    }

    public static void clear() {
        from = null;
        expireAtMs = 0L;
    }

    /** 左键 = 拒绝：清 HUD + 发包让服务端把请求撤掉，并吞掉这次点击。 */
    @SubscribeEvent
    public static void onMouseButtonPre(InputEvent.MouseButton.Pre event) {
        // 0 = GLFW_MOUSE_BUTTON_LEFT，1 = GLFW_PRESS（GLFW 常量在客户端库，编译期不在 classpath，写成数字）
        if (event.getButton() != 0 || event.getAction() != 1) {
            return;
        }
        if (from() == null) {
            return;
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null || minecraft.player == null) {
            return;
        }
        clear();
        PacketDistributor.sendToServer(PairRejectPayload.INSTANCE);
        event.setCanceled(true);
    }
}
