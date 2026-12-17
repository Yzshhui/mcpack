package com.mcpack.economy;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 商店解锁进度同步（D-107 / D-109）：服务端把难度 1–4 的成功撤离次数发给客户端，
 * 客户端据此把 shop.json 里带 unlock 条件的货品摆出来（两边索引必须一致，不能只服务端改）。
 */
public record ShopUnlockPayload(int clearsDifficulty1, int clearsDifficulty2,
        int clearsDifficulty3, int clearsDifficulty4) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ShopUnlockPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(EconomyMod.MODID, "shop_unlocks"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ShopUnlockPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, ShopUnlockPayload::clearsDifficulty1,
                    ByteBufCodecs.VAR_INT, ShopUnlockPayload::clearsDifficulty2,
                    ByteBufCodecs.VAR_INT, ShopUnlockPayload::clearsDifficulty3,
                    ByteBufCodecs.VAR_INT, ShopUnlockPayload::clearsDifficulty4,
                    ShopUnlockPayload::new);

    @Override
    public Type<ShopUnlockPayload> type() {
        return TYPE;
    }
}
