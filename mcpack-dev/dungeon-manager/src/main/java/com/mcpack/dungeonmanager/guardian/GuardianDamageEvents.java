package com.mcpack.dungeonmanager.guardian;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.animal.IronGolem;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

/**
 * 守护协议绑定铁傀儡的免伤规则：已立约（{@link GuardianProtocol#ownerOf} 非空）的铁傀儡
 * 不吃 {@code minecraft:in_wall}（卡墙窒息）伤害——传送落点偶尔擦到墙角也不会掉血。
 *
 * <p>单独一个监听类，不动 ServerEvents，避免和别的改动打架。</p>
 */
@EventBusSubscriber(modid = DungeonManager.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class GuardianDamageEvents {

    /** {@code minecraft:in_wall} 的 DamageType msgId（原版 {@code DamageTypes.IN_WALL}）。 */
    private static final String IN_WALL_MSG_ID = "in_wall";

    private GuardianDamageEvents() {
    }

    @SubscribeEvent
    public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof IronGolem golem)) {
            return;
        }
        if (golem.level().isClientSide()) {
            return;
        }
        // 只管已立约（有主人）的守护傀儡；没立约的、副本刷的敌对铁傀儡照常吃卡墙伤害
        if (GuardianProtocol.ownerOf(golem) == null) {
            return;
        }
        if (isInWall(event.getSource())) {
            event.setCanceled(true);
        }
    }

    private static boolean isInWall(DamageSource source) {
        return source.is(DamageTypes.IN_WALL) || IN_WALL_MSG_ID.equals(source.getMsgId());
    }
}
