package com.mcpack.dungeonmanager.worldrule;

import com.mcpack.dungeonmanager.client.ClientAbilityCore;
import com.mcpack.dungeonmanager.dimension.RaidDimensions;
import com.mcpack.dungeonmanager.dimension.RaidObjectives;
import com.mcpack.dungeonmanager.dimension.RaidSpec;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 天境装备出境削弱（D-242）：照 The Aether 自己削弱「别人家装备进天境」的方式镜像过来——
 * 天境的工具 / 武器 / 护甲离开天境维度（包括我们自己的天境副本）就被同样削弱。
 *
 * <p>aether 的原版判定（1.5.10 反编译 AbilityHooks$ToolHooks / $WeaponHooks）：</p>
 * <ul>
 *   <li>工具：非天境工具挖天境方块 → 速度 {@code max(pow(speed, speed>1 ? -0.5 : 1.5), 1.0)}；</li>
 *   <li>武器：非天境武器打天境生物 → 伤害 {@code max(pow(damage, damage>1 ? 0.6 : 1.6), 1.0)}；</li>
 *   <li>护甲：非天境护甲挡天境攻击 → 护甲值 {@code amount / 15} 加回伤害。</li>
 * </ul>
 *
 * <p>我们反过来用：天境装备打非天境的东西 / 被非天境的打 → 同一套公式。戴了「天境世界规则之钥」
 * （能力核心槽里放任意一把天境地牢钥匙，{@code world_rule_keys.json} 的 {@code aether} 项）
 * 就整套不削。</p>
 */
public final class AetherGearRule {

    /** world_rule_keys.json 里天境这一项的能力 id。 */
    public static final String RULE_ID = "aether";

    private static final TagKey<Item> AETHER_ITEM_TAG = TagKey.create(Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath("aether", "treated_as_aether_item"));
    private static final TagKey<Block> AETHER_BLOCK_TAG = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("aether", "treated_as_aether_block"));
    private static final TagKey<Block> VANILLA_LIKE_BLOCK_TAG = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath("aether", "treated_as_vanilla_block"));
    private static final TagKey<EntityType<?>> AETHER_ENTITY_TAG = TagKey.create(Registries.ENTITY_TYPE,
            ResourceLocation.fromNamespaceAndPath("aether", "treated_as_aether_entity"));

    private static volatile Boolean aetherConfigDebuff;

    private AetherGearRule() {
    }

    /** 这个维度是不是天境（aether:the_aether 本体 或 我们 kind=aether 的副本维度）→ 界内不削。 */
    public static boolean isAetherDimension(Level level) {
        if (level == null) {
            return false;
        }
        ResourceKey<Level> key = level.dimension();
        ResourceLocation loc = key.location();
        if ("aether".equals(loc.getNamespace()) && "the_aether".equals(loc.getPath())) {
            return true;
        }
        if (RaidDimensions.isRaidDimension(key)) {
            RaidSpec spec = RaidObjectives.specOf(key);
            return spec != null && spec.kind() == RaidSpec.DimensionKind.AETHER;
        }
        return false;
    }

    /** 这件物品是不是天境装备（{@code item.aether.*} 描述 id，或 aether 的 treated_as_aether_item tag）。 */
    public static boolean isAetherGear(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        return isAetherItem(stack.getItem());
    }

    public static boolean isAetherItem(Item item) {
        if (item == null) {
            return false;
        }
        return item.getDescriptionId().startsWith("item.aether.") || new ItemStack(item).is(AETHER_ITEM_TAG);
    }

    /** 这个方块是不是天境方块（{@code block.aether.*}，或 treated_as_aether_block 且没被 treated_as_vanilla_block）。 */
    public static boolean isAetherBlock(BlockState state) {
        if (state == null) {
            return false;
        }
        return state.getBlock().getDescriptionId().startsWith("block.aether.")
                || (state.is(AETHER_BLOCK_TAG) && !state.is(VANILLA_LIKE_BLOCK_TAG));
    }

    /** 这个实体类型是不是天境生物（{@code entity.aether.*}，或 treated_as_aether_entity tag）。 */
    public static boolean isAetherEntity(EntityType<?> type) {
        if (type == null) {
            return false;
        }
        return type.getDescriptionId().startsWith("entity.aether.") || type.is(AETHER_ENTITY_TAG);
    }

    /** 玩家此刻有没有「天境规则之钥」（能力核心槽里放天境地牢钥匙 → 能力 id = aether）。 */
    public static boolean ruleActive(Player player) {
        if (player instanceof ServerPlayer serverPlayer) {
            return AbilityCore.isActive(serverPlayer, RULE_ID);
        }
        return ClientAbilityCore.isActive(RULE_ID);
    }

    /**
     * 镜像削弱开关：跟 aether 自己的 {@code tools_debuff} 配置保持一致（默认 true）。
     * 反射读一次，读不到就当 true（不编译期依赖 aether 类）。
     */
    public static boolean debuffEnabled() {
        Boolean cached = aetherConfigDebuff;
        if (cached != null) {
            return cached;
        }
        try {
            Class<?> serverConfig = Class.forName("com.aetherteam.aether.AetherConfig$Server");
            Object value = serverConfig.getField("tools_debuff").get(null);
            Object got = value.getClass().getMethod("get").invoke(value);
            cached = got instanceof Boolean b ? b : Boolean.TRUE;
        } catch (Throwable t) {
            cached = Boolean.TRUE;
        }
        aetherConfigDebuff = cached;
        return cached;
    }

    /** 工具削弱公式（同 aether 的 reduceToolEffectiveness）。 */
    public static float toolSpeed(float speed) {
        return (float) Math.max(Math.pow(speed, speed > 1.0F ? -0.5D : 1.5D), 1.0D);
    }

    /** 武器削弱公式（同 aether 的 reduceWeaponEffectiveness）。 */
    public static float weaponDamage(float damage) {
        return (float) Math.max(Math.pow(damage, damage > 1.0F ? 0.6D : 1.6D), 1.0D);
    }
}
