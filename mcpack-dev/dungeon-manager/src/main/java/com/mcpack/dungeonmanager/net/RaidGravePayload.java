package com.mcpack.dungeonmanager.net;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 墓碑坐标（D-072）：只发给手里拿着复活图腾的玩家。
 * 客户端据此在自己的前方画一个 3D 箭头指过去；present=false 表示这个维度没有人在等救（清掉箭头）。
 */
public record RaidGravePayload(boolean present, int x, int y, int z) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RaidGravePayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, "raid_grave"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RaidGravePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.BOOL, RaidGravePayload::present,
                    ByteBufCodecs.VAR_INT, RaidGravePayload::x,
                    ByteBufCodecs.VAR_INT, RaidGravePayload::y,
                    ByteBufCodecs.VAR_INT, RaidGravePayload::z,
                    RaidGravePayload::new);

    public static RaidGravePayload clear() {
        return new RaidGravePayload(false, 0, 0, 0);
    }

    @Override
    public Type<RaidGravePayload> type() {
        return TYPE;
    }
}
