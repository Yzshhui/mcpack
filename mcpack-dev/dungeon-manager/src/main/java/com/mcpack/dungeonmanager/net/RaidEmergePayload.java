package com.mcpack.dungeonmanager.net;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 粒子汇成人形（D-123）：引魂灯之星落到墓碑后服务端立刻发一发给维度里所有人，
 * 客户端在 {@code ticks} 里把光点在新身体落点（{@code x/y/z} = 脚底）四周汇成一个站着的人形，最后一闪。
 * 这一秒里被救的人还是观战（没实体、不被怪盯），汇完服务端才把他切成生存。
 */
public record RaidEmergePayload(double x, double y, double z, int ticks) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RaidEmergePayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, "raid_emerge"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RaidEmergePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, RaidEmergePayload::x,
                    ByteBufCodecs.DOUBLE, RaidEmergePayload::y,
                    ByteBufCodecs.DOUBLE, RaidEmergePayload::z,
                    ByteBufCodecs.VAR_INT, RaidEmergePayload::ticks,
                    RaidEmergePayload::new);

    @Override
    public Type<RaidEmergePayload> type() {
        return TYPE;
    }
}
