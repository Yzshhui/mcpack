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
 * 副本里的 HUD 数据：倒计时 + 撤离条件（每条一行、带进度，颜色已经染好）。
 * 客户端画在屏幕左侧，竖着排（原来挤在 actionbar 一条里，字全糊在一起）。
 *
 * <p>{@code mode}（D-261）：这一行倒计时是什么口径 —— 普通限时（剩余 mm:ss）／
 * 泰拉长线副本的「撤离舱还差几分钟开放」（D-243 待满三天放行）／不限时（灾变）。</p>
 */
public record RaidHudPayload(int remainingSeconds, boolean warning, int mode, List<Component> lines)
        implements CustomPacketPayload {

    /** 常规限时局：剩余 mm:ss。 */
    public static final int MODE_CLOCK = 0;
    /** 泰拉长线副本：撤离舱开放倒计时（remainingSeconds = 离开放还差几秒，0 = 已开放）。 */
    public static final int MODE_POD = 1;
    /** 不限时（灾变 D-051）：不做倒计时。 */
    public static final int MODE_UNLIMITED = 2;

    public static final CustomPacketPayload.Type<RaidHudPayload> TYPE =
            new CustomPacketPayload.Type<>(
                    ResourceLocation.fromNamespaceAndPath(DungeonManager.MODID, "raid_hud"));

    public static final StreamCodec<RegistryFriendlyByteBuf, RaidHudPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_INT, RaidHudPayload::remainingSeconds,
                    ByteBufCodecs.BOOL, RaidHudPayload::warning,
                    ByteBufCodecs.VAR_INT, RaidHudPayload::mode,
                    ComponentSerialization.STREAM_CODEC.apply(ByteBufCodecs.list()), RaidHudPayload::lines,
                    RaidHudPayload::new);

    @Override
    public Type<RaidHudPayload> type() {
        return TYPE;
    }
}
