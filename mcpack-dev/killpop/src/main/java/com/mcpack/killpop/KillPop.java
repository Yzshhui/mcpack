package com.mcpack.killpop;

import com.mcpack.killpop.client.ClientMobKillPopup;
import com.mcpack.killpop.net.MobKillPopupPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 击杀怪物弹窗 mod（D-111 → D-112 拆成独立 mod）：副本里杀一只怪，准星下方弹一下它自己的小模型。
 * 跟 dungeon-manager 不编译依赖——副本维度只按名字认（{@code dungeonmanager:raid_*}）。
 */
@Mod(KillPop.MODID)
public final class KillPop {
    public static final String MODID = "killpop";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public KillPop(IEventBus modBus) {
        modBus.addListener(this::registerPayloads);
        LOGGER.info("[killpop] init (mob kill popup)");
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToClient(
                MobKillPopupPayload.TYPE,
                MobKillPopupPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ClientMobKillPopup.accept(payload)));
    }
}
