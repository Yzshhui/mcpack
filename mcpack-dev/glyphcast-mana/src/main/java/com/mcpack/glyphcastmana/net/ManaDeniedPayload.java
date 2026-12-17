package com.mcpack.glyphcastmana.net;

import com.mcpack.glyphcastmana.GlyphcastMana;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Server → client: the shared mana pool could not pay for the new stroke. The client aborts the
 * drawing and shows how much was needed versus how much was left.
 */
public record ManaDeniedPayload(double requiredUmp, double currentUmp) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<ManaDeniedPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(GlyphcastMana.MODID, "mana_denied"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ManaDeniedPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.DOUBLE, ManaDeniedPayload::requiredUmp,
                    ByteBufCodecs.DOUBLE, ManaDeniedPayload::currentUmp,
                    ManaDeniedPayload::new);

    @Override
    public Type<ManaDeniedPayload> type() {
        return TYPE;
    }
}
