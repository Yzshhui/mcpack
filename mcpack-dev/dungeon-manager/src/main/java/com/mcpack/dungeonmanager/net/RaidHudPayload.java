package com.mcpack.dungeonmanager.net;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 副本里的 HUD 数据：剩余秒数 + 撤离条件（每条一行、带进度，颜色已经染好）。
 * 客户端画在屏幕左侧，竖着排（原来挤在 actionbar 一条里，字全糊在一起）。
 */
public record RaidHudPayload(int remainingSeconds, boolean warning, List<Component> lines)
        implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RaidHudPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, "raid_hud"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RaidHudPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, RaidHudPayload::remainingSeconds,
                    ByteBufCodecs.BOOL, RaidHudPayload::warning,
                    ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list()), RaidHudPayload::lines,
                    RaidHudPayload::new);

    @Override
    public Type<RaidHudPayload> type() {
        return TYPE;
    }
}
