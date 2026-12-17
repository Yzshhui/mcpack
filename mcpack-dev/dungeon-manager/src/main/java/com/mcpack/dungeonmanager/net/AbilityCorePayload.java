package com.mcpack.dungeonmanager.net;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 能力核心同步（D-129）：服务端告诉本人客户端「现在激活的是哪个世界的能力」（空串 = 没有）。
 *
 * <p>客户端拿它给输入层做门（没激活的能力连按键都不响应，免得和别的 mod 抢键），
 * 所以只在激活能力变化 / 首次登录时发一包，不每 tick 发。</p>
 */
public record AbilityCorePayload(String ability) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<AbilityCorePayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, "ability_core"));

    public static final StreamCodec<RegistryFriendlyByteBuf, AbilityCorePayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.STRING_UTF8, AbilityCorePayload::ability,
                    AbilityCorePayload::new);

    @Override
    public Type<AbilityCorePayload> type() {
        return TYPE;
    }
}
