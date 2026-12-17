package com.mcpack.glyphcastmana.net;

import com.mcpack.glyphcastmana.GlyphcastMana;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Client → server: the local player just started a new drawing stroke; charge one stroke's worth
 * of mana. Sent once per new stroke (pen-down), never while holding.
 */
public record StrokeChargePayload() implements CustomPacketPayload {
    public static final StrokeChargePayload INSTANCE = new StrokeChargePayload();

    public static final CustomPacketPayload.Type<StrokeChargePayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(GlyphcastMana.MODID, "stroke_charge"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StrokeChargePayload> STREAM_CODEC =
            StreamCodec.unit(INSTANCE);

    @Override
    public Type<StrokeChargePayload> type() {
        return TYPE;
    }
}
