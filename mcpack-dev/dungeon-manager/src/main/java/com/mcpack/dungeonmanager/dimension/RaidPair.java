package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.net.PairRequestPayload;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 连结（D-058）：两个玩家用「连结石」结对，下一局一起进同一个副本维度。
 *
 * <p>流程：A 对着 B 用连结石（当场扣掉）→ B 收到请求，60 秒内空手右键 A 确认 → 双向配对。
 * 任意一方点终端开一局时两人一起进准备期，开局成功后配对自动解除。潜行空手右键对方 = 解除。</p>
 *
 * <p>状态只在内存里，不落盘；服务器重启就没了（一局最多用一次，本来就该这样）。</p>
 */
public final class RaidPair {

    /** 连结请求有效期：60 秒。 */
    public static final int REQUEST_TTL_TICKS = 1200;

    private record Request(UUID from, int expireTick) {
    }

    /** 已连结的配对（双向都存）。 */
    private static final Map<UUID, UUID> LINKED = new ConcurrentHashMap<>();
    /** 待确认的请求：被请求者 → (发出者, 过期 tick)。 */
    private static final Map<UUID, Request> REQUESTS = new ConcurrentHashMap<>();

    private RaidPair() {
    }

    public static UUID partnerOf(UUID player) {
        return LINKED.get(player);
    }

    public static boolean isLinked(UUID a, UUID b) {
        return b.equals(LINKED.get(a));
    }

    /** 发出连结请求。返回 true = 请求记下了（调用方扣道具）。 */
    public static boolean request(ServerPlayer from, ServerPlayer to) {
        if (from.getUUID().equals(to.getUUID())) {
            return false;
        }
        if (isLinked(from.getUUID(), to.getUUID())) {
            from.displayClientMessage(Component.translatable("gui.dungeonmanager.pair_already",
                    to.getDisplayName()), false);
            return false;
        }
        int expire = from.server != null ? from.server.getTickCount() + REQUEST_TTL_TICKS : 0;
        REQUESTS.put(to.getUUID(), new Request(from.getUUID(), expire));
        from.displayClientMessage(Component.translatable("gui.dungeonmanager.pair_request_sent",
                to.getDisplayName()), true);
        // D-104：收到请求的提示不走聊天框，发一包给客户端在 HUD 固定位置画（带 60 秒倒计时，左键拒绝）
        PacketDistributor.sendToPlayer(to, new PairRequestPayload(true, from.getDisplayName(),
                REQUEST_TTL_TICKS / 20));
        DungeonManager.LOGGER.info("[dungeonmanager] pair request {} -> {}", from.getName().getString(),
                to.getName().getString());
        return true;
    }

    /** 被请求者空手右键发出者 = 确认。返回 true = 配对成立。 */
    public static boolean confirm(ServerPlayer confirmer, ServerPlayer requester) {
        Request r = REQUESTS.get(confirmer.getUUID());
        if (r == null || !r.from().equals(requester.getUUID())) {
            return false;
        }
        REQUESTS.remove(confirmer.getUUID());
        int now = requester.server != null ? requester.server.getTickCount() : 0;
        if (now > r.expireTick()) {
            return false;
        }
        // 先断掉双方各自可能存在的旧配对
        UUID oldA = LINKED.remove(requester.getUUID());
        if (oldA != null) {
            LINKED.remove(oldA, requester.getUUID());
        }
        UUID oldB = LINKED.remove(confirmer.getUUID());
        if (oldB != null) {
            LINKED.remove(oldB, confirmer.getUUID());
        }
        LINKED.put(requester.getUUID(), confirmer.getUUID());
        LINKED.put(confirmer.getUUID(), requester.getUUID());
        PacketDistributor.sendToPlayer(confirmer, PairRequestPayload.clear());
        requester.displayClientMessage(Component.translatable("gui.dungeonmanager.pair_confirmed",
                confirmer.getDisplayName()), false);
        confirmer.displayClientMessage(Component.translatable("gui.dungeonmanager.pair_confirmed",
                requester.getDisplayName()), false);
        DungeonManager.LOGGER.info("[dungeonmanager] paired {} <-> {}", requester.getName().getString(),
                confirmer.getName().getString());
        return true;
    }

    /** D-104：被请求者在 HUD 提示上按左键 = 拒绝。返回 true = 确实撤掉了一条请求。 */
    public static boolean reject(ServerPlayer confirmer) {
        Request r = REQUESTS.remove(confirmer.getUUID());
        if (r == null) {
            return false;
        }
        PacketDistributor.sendToPlayer(confirmer, PairRequestPayload.clear());
        confirmer.displayClientMessage(Component.translatable("gui.dungeonmanager.pair_rejected_self"), true);
        MinecraftServer server = confirmer.server;
        if (server != null) {
            ServerPlayer requester = server.getPlayerList().getPlayer(r.from());
            if (requester != null) {
                requester.displayClientMessage(Component.translatable("gui.dungeonmanager.pair_request_rejected",
                        confirmer.getDisplayName()), true);
            }
        }
        DungeonManager.LOGGER.info("[dungeonmanager] pair request {}-{} rejected by target",
                r.from(), confirmer.getName().getString());
        return true;
    }

    /** 解除这个玩家的配对（潜行空手右键对方走这里）。返回 true = 确实解除了。 */
    public static boolean unlink(ServerPlayer player) {
        UUID partnerId = LINKED.remove(player.getUUID());
        if (partnerId == null) {
            return false;
        }
        LINKED.remove(partnerId, player.getUUID());
        ServerPlayer partner = player.server != null
                ? player.server.getPlayerList().getPlayer(partnerId)
                : null;
        player.displayClientMessage(Component.translatable("gui.dungeonmanager.pair_unlinked",
                partner != null ? partner.getDisplayName() : Component.literal("?")), false);
        if (partner != null) {
            partner.displayClientMessage(Component.translatable("gui.dungeonmanager.pair_unlinked",
                    player.getDisplayName()), false);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] unpaired {}", player.getName().getString());
        return true;
    }

    /** 开局成功：这一对用掉了。 */
    public static void clear(UUID a, UUID b) {
        if (b != null) {
            LINKED.remove(a, b);
            LINKED.remove(b, a);
        } else {
            LINKED.remove(a);
        }
    }

    /** 每秒检查：过期的请求清掉，通知发出者。 */
    public static void tick(MinecraftServer server) {
        if (REQUESTS.isEmpty()) {
            return;
        }
        int now = server.getTickCount();
        for (Map.Entry<UUID, Request> e : Map.copyOf(REQUESTS).entrySet()) {
            if (now <= e.getValue().expireTick()) {
                continue;
            }
            if (REQUESTS.remove(e.getKey(), e.getValue())) {
                ServerPlayer from = server.getPlayerList().getPlayer(e.getValue().from());
                if (from != null) {
                    from.displayClientMessage(Component.translatable("gui.dungeonmanager.pair_expired"), false);
                }
                ServerPlayer to = server.getPlayerList().getPlayer(e.getKey());
                if (to != null) {
                    PacketDistributor.sendToPlayer(to, PairRequestPayload.clear());
                }
            }
        }
    }

    public static void reset() {
        LINKED.clear();
        REQUESTS.clear();
    }
}
