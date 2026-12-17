package com.mcpack.killpop.net;

import com.mcpack.killpop.KillPop;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 击杀怪物弹小图标（D-111）：只发给击杀者本人，客户端拿实体 id 建一个迷你模型来画。
 * 连杀靠客户端自己比时间算，不发计数。
 */
public record MobKillPopupPayload(ResourceLocation entityId) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<MobKillPopupPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(KillPop.MODID, "mob_kill_popup"));

    public static final StreamCodec<RegistryFriendlyByteBuf, MobKillPopupPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ResourceLocation.STREAM_CODEC, MobKillPopupPayload::entityId,
                    MobKillPopupPayload::new);

    @Override
    public Type<MobKillPopupPayload> type() {
        return TYPE;
    }
}
