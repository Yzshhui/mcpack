package com.mcpack.dungeonmanager.worldrule;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * 天境装备出境削弱的事件钩子（D-242）：工具 / 武器 / 护甲三条，公式全部照 copy aether 的
 * （见 {@link AetherGearRule}）。界内不削、戴天境规则之钥不削。
 */
@EventBusSubscriber(modid = DungeonManager.MODID, bus = EventBusSubscriber.Bus.GAME)
public final class AetherGearEvents {

    /** 三条削法的首次命中日志（每种只打一条，给 quickplay 实测看）。 */
    private static final java.util.concurrent.atomic.AtomicBoolean LOGGED_TOOL =
            new java.util.concurrent.atomic.AtomicBoolean();
    private static final java.util.concurrent.atomic.AtomicBoolean LOGGED_WEAPON =
            new java.util.concurrent.atomic.AtomicBoolean();
    private static final java.util.concurrent.atomic.AtomicBoolean LOGGED_ARMOR =
            new java.util.concurrent.atomic.AtomicBoolean();

    private AetherGearEvents() {
    }

    /**
     * 工具：天境工具挖非天境方块，速度按 aether 的公式削（aether 原版是「非天境工具挖天境方块」）。
     * 客户端也要削——不然进度条按没削的算、实际敲不动。
     */
    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (!AetherGearRule.debuffEnabled()) {
            return;
        }
        Player player = event.getEntity();
        if (player == null || AetherGearRule.isAetherDimension(player.level())) {
            return;
        }
        if (AetherGearRule.ruleActive(player)) {
            return;
        }
        ItemStack tool = player.getMainHandItem();
        if (!AetherGearRule.isAetherGear(tool)) {
            return;
        }
        BlockState state = event.getState();
        if (AetherGearRule.isAetherBlock(state)) {
            return;
        }
        if (!tool.isCorrectToolForDrops(state)) {
            return;
        }
        float speed = event.getNewSpeed();
        float reduced = AetherGearRule.toolSpeed(speed);
        if (reduced != speed) {
            event.setNewSpeed(reduced);
            if (LOGGED_TOOL.compareAndSet(false, true)) {
                DungeonManager.LOGGER.info("[aether-gear] tool debuff {} -> {} ({} vs {})",
                        speed, reduced, tool, state.getBlock().getDescriptionId());
            }
        }
    }

    /**
     * 武器 + 护甲：天境武器打非天境生物 → 伤害按公式削；穿着天境护甲被非天境的东西打 → 护甲值 /15 加回伤害。
     * 都是 aether 原版「非天境装备打天境生物 / 被天境生物打」的镜像。
     */
    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onLivingDamagePre(LivingDamageEvent.Pre event) {
        if (!AetherGearRule.debuffEnabled()) {
            return;
        }
        LivingEntity victim = event.getEntity();
        Level level = victim.level();
        if (level.isClientSide() || AetherGearRule.isAetherDimension(level)) {
            return;
        }
        float damage = event.getNewDamage();
        // 直接来源（近战 / 弹射物）优先，没有就给降级到「造成者」（/damage ... by <entity> 这种只填 causing）
        Entity source = event.getSource().getDirectEntity() != null
                ? event.getSource().getDirectEntity()
                : event.getSource().getEntity();

        // 武器：天境武器（主手、靠 ATTACK_DAMAGE 词条加成的才算武器）打非天境生物
        if (source instanceof LivingEntity attacker
                && !AetherGearRule.isAetherEntity(victim.getType())
                && !AetherGearRule.isAetherEntity(attacker.getType())
                && !(attacker instanceof Player attackerPlayer && AetherGearRule.ruleActive(attackerPlayer))) {
            ItemStack weapon = attacker.getMainHandItem();
            if (AetherGearRule.isAetherGear(weapon) && attackDamageFromWeapon(attacker, weapon)) {
                float reduced = AetherGearRule.weaponDamage(damage);
                if (reduced != damage) {
                    if (LOGGED_WEAPON.compareAndSet(false, true)) {
                        DungeonManager.LOGGER.info("[aether-gear] weapon debuff {} -> {} ({} vs {})",
                                damage, reduced, weapon, victim.getType().getDescriptionId());
                    }
                    damage = reduced;
                }
            }
        }

        // 护甲：穿着天境护甲的受害者被非天境来源打 → 护甲值 /15 加回伤害（同 aether 的 reduceArmorEffectiveness）
        if (source != null && !AetherGearRule.isAetherEntity(source.getType())
                && !(victim instanceof Player victimPlayer && AetherGearRule.ruleActive(victimPlayer))) {
            double extra = 0.0D;
            for (ItemStack stack : victim.getArmorSlots()) {
                if (!(stack.getItem() instanceof ArmorItem armor) || !AetherGearRule.isAetherGear(stack)) {
                    continue;
                }
                double[] acc = {0.0D};
                stack.forEachModifier(armor.getEquipmentSlot(), (holder, modifier) -> {
                    if (holder.is(Attributes.ARMOR)) {
                        acc[0] += modifier.amount() / 15.0D;
                    }
                });
                extra += acc[0];
            }
            if (extra > 0.0D) {
                if (LOGGED_ARMOR.compareAndSet(false, true)) {
                    DungeonManager.LOGGER.info("[aether-gear] armor debuff +{} armor points returned (victim {})",
                            extra, victim.getType().getDescriptionId());
                }
                damage += (float) extra;
            }
        }

        if (damage != event.getNewDamage()) {
            event.setNewDamage(damage);
        }
    }

    /** 主手这把「武器」的 ATTACK_DAMAGE 词条加成是不是高于基础值（同 aether 的判断，避免拿方块也算武器）。 */
    private static boolean attackDamageFromWeapon(LivingEntity attacker, ItemStack weapon) {
        double[] acc = {0.0D};
        weapon.forEachModifier(EquipmentSlotGroup.MAINHAND, (holder, modifier) -> {
            if (holder.is(Attributes.ATTACK_DAMAGE)) {
                acc[0] += modifier.amount();
            }
        });
        AttributeInstance attr = attacker.getAttribute(Attributes.ATTACK_DAMAGE);
        return attr != null && acc[0] > attacker.getAttributeBaseValue(Attributes.ATTACK_DAMAGE);
    }
}
