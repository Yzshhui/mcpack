package com.mcpack.dungeonmanager.net;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 八音盒状态（D-093）：服务端每 3 tick 发给佩戴者附近 24 格内的每个客户端。
 * active=false = 这个玩家不再佩戴（或不再该响），客户端把那条音轨淡出停掉。
 * speed 是水平位移速度（格/tick），客户端据此把音调顶高。
 */
public record TrinketMusicPayload(int entityId, boolean active, boolean moving, float speed)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<TrinketMusicPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, "trinket_music"));

    public static final StreamCodec<RegistryFriendlyByteBuf, TrinketMusicPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, TrinketMusicPayload::entityId,
                    ByteBufCodecs.BOOL, TrinketMusicPayload::active,
                    ByteBufCodecs.BOOL, TrinketMusicPayload::moving,
                    ByteBufCodecs.FLOAT, TrinketMusicPayload::speed,
                    TrinketMusicPayload::new);

    @Override
    public Type<TrinketMusicPayload> type() {
        return TYPE;
    }
}
