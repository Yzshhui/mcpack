package com.mcpack.dungeonmanager.net;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * 把副本软边界（方形区域）发给客户端，客户端只在靠近时画一层淡墙（D-033）。
 *
 * 不用原版 {@code WorldBorder}：原版边界会真的挡住玩家、会画那张会动的条纹贴图（晃眼），
 * 也没法定制「只在近处显示」。所以边界数据走自己的包，服务端只管判定和扣血。
 */
public record RaidWallPayload(int centerX, int centerZ, int halfSize) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<RaidWallPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, "raid_wall"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RaidWallPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, RaidWallPayload::centerX,
                    ByteBufCodecs.VAR_INT, RaidWallPayload::centerZ,
                    ByteBufCodecs.VAR_INT, RaidWallPayload::halfSize,
                    RaidWallPayload::new);

    public static RaidWallPayload clear() {
        // halfSize <= 0 表示「没有边界」，客户端收到就清掉
        return new RaidWallPayload(0, 0, 0);
    }

    @Override
    public Type<RaidWallPayload> type() {
        return TYPE;
    }
}
