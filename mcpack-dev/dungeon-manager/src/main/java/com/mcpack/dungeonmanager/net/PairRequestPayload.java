package com.mcpack.dungeonmanager.net;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 连结石「收到连结请求」的 HUD 提示（D-104）：不走聊天框，服务端发一包让客户端在屏幕固定位置画；
 * present=false = 清掉提示（确认 / 拒绝 / 过期）。
 */
public record PairRequestPayload(boolean present, Component from, int ttlSeconds) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PairRequestPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, "pair_request"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PairRequestPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, PairRequestPayload::present,
                    ComponentSerialization.STREAM_CODEC, PairRequestPayload::from,
                    ByteBufCodecs.VAR_INT, PairRequestPayload::ttlSeconds,
                    PairRequestPayload::new);

    public static PairRequestPayload clear() {
        return new PairRequestPayload(false, Component.empty(), 0);
    }

    @Override
    public Type<PairRequestPayload> type() {
        return TYPE;
    }
}
