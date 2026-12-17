package com.mcpack.dungeonmanager.net;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** 连结石请求被拒（D-104）：客户端在 HUD 提示上按左键 → 发这包，服务端撤掉请求。 */
public record PairRejectPayload() implements CustomPacketPayload {

    public static final PairRejectPayload INSTANCE = new PairRejectPayload();

    public static final CustomPacketPayload.Type<PairRejectPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, "pair_reject"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PairRejectPayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<PairRejectPayload> type() {
        return TYPE;
    }
}
