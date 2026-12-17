package com.mcpack.killpop;

import com.mcpack.killpop.net.MobKillPopupPayload;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 服务端侧（D-111）：副本维度里玩家杀非玩家生物 → 给击杀者本人发一个弹窗包。
 * 只按维度名字认副本（{@code dungeonmanager:raid_*}，跟 dungeon-manager 的 RaidDimensions 同一口径），
 * 不依赖 dungeon-manager 的类，两个 mod 可以各装各的。
 */
@EventBusSubscriber(modid = KillPop.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class KillPopupEvents {

    private static final String RAID_NAMESPACE = "dungeonmanager";
    private static final String RAID_PATH_PREFIX = "raid_";

    private KillPopupEvents() {
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer killer)) {
            return;
        }
        if (event.getEntity() instanceof Player) {
            return;
        }
        ResourceLocation dim = killer.level().dimension().location();
        if (!dim.getNamespace().equals(RAID_NAMESPACE) || !dim.getPath().startsWith(RAID_PATH_PREFIX)) {
            return;
        }
        ResourceLocation victimId = BuiltInRegistries.ENTITY_TYPE.getKey(event.getEntity().getType());
        if (victimId == null) {
            return;
        }
        PacketDistributor.sendToPlayer(killer, new MobKillPopupPayload(victimId));
    }
}
