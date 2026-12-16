package com.mcpack.dungeonmanager.trinket;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.net.TrinketMusicPayload;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import top.theillusivec4.curios.api.CuriosApi;

/**
 * 走调八音盒（D-093）的服务端部分：盯每个玩家的水平位移速度，判断响不响，
 * 然后把「响 / 不响 + 速度」下发给佩戴者附近 24 格内的所有客户端。
 *
 * <p>为什么走「服务端下发状态 + 客户端自己放循环音轨」而不是服务端 playSound：
 * 服务端 playSound 是一次性的，停了没法收、变调只能整段重播（有接缝）。
 * 客户端自建 SoundInstance 才能循环无缝、平滑淡出、平滑变调，而且别人也听得见。</p>
 */
@EventBusSubscriber(modid = DungeonManager.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class TrinketMusicServer {

    /** 多远之内的玩家听得到。客户端那层 3D 衰减本身是 16 格内递减。 */
    private static final double HEAR_RANGE = 24.0D;
    /** 算「在走」的水平速度下限（格/tick）：潜行约 0.065、走路 0.215、疾跑 0.28。 */
    private static final double MOVE_SPEED_MIN = 0.03D;
    /** 多少 tick 算一次、发一次。 */
    private static final int INTERVAL = 3;

    private static final Map<UUID, State> STATES = new HashMap<>();

    private TrinketMusicServer() {
    }

    private static final class State {
        double lastX;
        double lastZ;
        int lastTick = -1;
        double speed;
        boolean equipped;
    }

    @SubscribeEvent
    public static void onTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        int tick = server.getTickCount();
        if (tick % INTERVAL != 0) {
            return;
        }
        var players = server.getPlayerList().getPlayers();
        for (ServerPlayer p : players) {
            State st = STATES.computeIfAbsent(p.getUUID(), k -> new State());
            int dt = st.lastTick < 0 || tick - st.lastTick > 40 ? INTERVAL : Math.max(1, tick - st.lastTick);
            double dx = p.getX() - st.lastX;
            double dz = p.getZ() - st.lastZ;
            double dist = Math.sqrt(dx * dx + dz * dz);
            // 传送 / 换维度那一下位移是几十格，不能当速度用
            double inst = dist > 2.0D * dt ? 0.0D : dist / dt;
            st.lastX = p.getX();
            st.lastZ = p.getZ();
            st.lastTick = tick;
            st.speed += (inst - st.speed) * 0.35D;

            boolean equipped = isEquipped(p);
            boolean moving = equipped && st.speed > MOVE_SPEED_MIN
                    && p.isAlive() && !p.isSpectator() && !p.isFallFlying() && !p.isPassenger();

            if (equipped) {
                broadcast(players, p, new TrinketMusicPayload(p.getId(), true, moving, (float) st.speed));
            } else if (st.equipped) {
                broadcast(players, p, new TrinketMusicPayload(p.getId(), false, false, 0.0F));
            }
            st.equipped = equipped;
        }
    }

    private static boolean isEquipped(ServerPlayer p) {
        return CuriosApi.getCuriosInventory(p)
                .map(inv -> inv.isEquipped(DungeonManager.MUSIC_BOX.get()))
                .orElse(false);
    }

    private static void broadcast(java.util.List<ServerPlayer> players, ServerPlayer wearer,
            TrinketMusicPayload msg) {
        double rangeSq = HEAR_RANGE * HEAR_RANGE;
        for (ServerPlayer other : players) {
            if (other.level() != wearer.level()) {
                continue;
            }
            if (other.distanceToSqr(wearer) > rangeSq) {
                continue;
            }
            PacketDistributor.sendToPlayer(other, msg);
        }
    }
}
