package com.mcpack.dungeonmanager.net;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 引魂灯之星飞向墓碑（D-089）：右键后服务端发一发，
 * 客户端画一颗星从救援者手里沿弧线飞到墓碑（{@code ticks} tick）。
 * 墓碑坐标压成 {@code BlockPos.asLong()} 一个 long 传（StreamCodec.composite 最多 6 个分量）。
 */
public record RaidSoulFlightPayload(double sx, double sy, double sz, long gravePos, int ticks)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RaidSoulFlightPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, "soul_flight"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RaidSoulFlightPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, RaidSoulFlightPayload::sx,
                    ByteBufCodecs.DOUBLE, RaidSoulFlightPayload::sy,
                    ByteBufCodecs.DOUBLE, RaidSoulFlightPayload::sz,
                    ByteBufCodecs.VAR_LONG, RaidSoulFlightPayload::gravePos,
                    ByteBufCodecs.VAR_INT, RaidSoulFlightPayload::ticks,
                    RaidSoulFlightPayload::new);

    @Override
    public Type<RaidSoulFlightPayload> type() {
        return TYPE;
    }
}
