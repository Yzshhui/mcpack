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
 * 进本报幕（原版 title 包字太大、持续时间也改不动倍数，所以自己画）。
 * 时长用 tick 给，客户端按真实时间来放，卡顿也不影响淡入淡出。
 */
public record RaidAnnouncePayload(Component title, Component subtitle,
        int fadeInTicks, int stayTicks, int fadeOutTicks) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RaidAnnouncePayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, "raid_announce"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RaidAnnouncePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ComponentSerialization.STREAM_CODEC, RaidAnnouncePayload::title,
                    ComponentSerialization.STREAM_CODEC, RaidAnnouncePayload::subtitle,
                    ByteBufCodecs.VAR_INT, RaidAnnouncePayload::fadeInTicks,
                    ByteBufCodecs.VAR_INT, RaidAnnouncePayload::stayTicks,
                    ByteBufCodecs.VAR_INT, RaidAnnouncePayload::fadeOutTicks,
                    RaidAnnouncePayload::new);

    @Override
    public Type<RaidAnnouncePayload> type() {
        return TYPE;
    }
}
