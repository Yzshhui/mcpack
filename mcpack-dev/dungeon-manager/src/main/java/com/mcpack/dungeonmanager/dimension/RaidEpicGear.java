package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * 副本里的怪穿 Epic Knights（magistuarmory）中世纪装备（D-108）。
 *
 * <p>Epic Knights 自己的 {@code mobs_equipment} 只认「服务器启动那一刻已存在的维度 id」，
 * 我们的副本维度是运行时建的 {@code dungeonmanager:raid_N}，它管不到。所以白名单放在
 * {@code pool.json} 每条副本的 {@code epicGear: true} 上，装备清单放在
 * {@code data/dungeonmanager/raid/epic_gear.json}（跟 pool.json 同一套数据包覆盖）。</p>
 *
 * <p>钩子走 NeoForge {@code EntityJoinLevelEvent}（{@code ServerEvents.onEntityJoinLevel}），
 * 只在副本维度、{@code spec.epicGear()} 为 true、实体是怪物且类型在清单里才掷。
 * 每个槽位只在原槽为空时掷（不覆盖怪原本的弓/弩），概率照 Epic Knights 的做法：
 * {@code rand.nextInt((int)(n / chance)) < n}，主手/四甲用 chance，副手盾用 0.5 × chance。</p>
 *
 * <p>物品 id 走注册表字符串读（不编译依赖 magistuarmory 的类）；没装 Epic Knights 时
 * 注册表里查不到物品 → 直接不穿、不报错。</p>
 */
public final class RaidEpicGear {

    /** 装备清单：怪物类型 id + 每个槽位的候选物品 id + 概率（0..1）。 */
    public record Gear(
            Set<ResourceLocation> mobs,
            List<ResourceLocation> helmets,
            List<ResourceLocation> chestplates,
            List<ResourceLocation> leggings,
            List<ResourceLocation> boots,
            List<ResourceLocation> weapons,
            List<ResourceLocation> shields,
            double chance) {

        public boolean valid() {
            return chance > 0 && chance <= 1 && !mobs.isEmpty()
                    && (!helmets.isEmpty() || !chestplates.isEmpty() || !leggings.isEmpty()
                    || !boots.isEmpty() || !weapons.isEmpty() || !shields.isEmpty());
        }
    }

    /** 出厂默认（jar 里 epic_gear.json 读不到时兜底）：几件钢制/链甲 + 钢武器 + 钢盾。 */
    private static final Gear BUILTIN = new Gear(
            Set.of(id("minecraft:zombie"), id("minecraft:husk"), id("minecraft:drowned"),
                    id("minecraft:skeleton"), id("minecraft:stray"), id("minecraft:wither_skeleton"),
                    id("minecraft:pillager"), id("minecraft:vindicator"), id("minecraft:zombified_piglin"),
                    id("minecraft:piglin"), id("minecraft:piglin_brute")),
            List.of(id("magistuarmory:chainmail_helmet"), id("magistuarmory:norman_helmet"),
                    id("magistuarmory:maximilian_helmet"), id("magistuarmory:greathelm"),
                    id("magistuarmory:barbute")),
            List.of(id("magistuarmory:chainmail_chestplate"), id("magistuarmory:crusader_chestplate"),
                    id("magistuarmory:knight_chestplate"), id("magistuarmory:brigandine_chestplate")),
            List.of(id("magistuarmory:chainmail_leggings"), id("magistuarmory:crusader_leggings"),
                    id("magistuarmory:knight_leggings")),
            List.of(id("magistuarmory:chainmail_boots"), id("magistuarmory:crusader_boots"),
                    id("magistuarmory:knight_boots")),
            List.of(id("magistuarmory:steel_pike"), id("magistuarmory:steel_bastardsword"),
                    id("magistuarmory:steel_shortsword"), id("magistuarmory:steel_heavymace"),
                    id("magistuarmory:steel_lucernhammer"), id("magistuarmory:steel_lochaberaxe")),
            List.of(id("magistuarmory:steel_kiteshield"), id("magistuarmory:steel_roundshield"),
                    id("magistuarmory:steel_tartsche")),
            0.5);

    private static volatile Gear GEAR = BUILTIN;

    /** 每个副本维度已经穿过装备的只数（日志用，避免刷屏）。 */
    private static final Map<ResourceKey<Level>, AtomicInteger> EQUIPPED = new ConcurrentHashMap<>();

    private RaidEpicGear() {
    }

    /** 数据包 / 出厂值读入后替换（读失败 / 无效保留上一份）。 */
    public static void setGear(Gear next) {
        if (next != null && next.valid()) {
            GEAR = next;
        }
    }

    public static Gear gear() {
        return GEAR;
    }

    public static Gear builtin() {
        return BUILTIN;
    }

    /** 某个副本维度已经有几只怪穿上了（给日志/探针看）。 */
    public static int equippedCount(ResourceKey<Level> dimension) {
        AtomicInteger n = EQUIPPED.get(dimension);
        return n == null ? 0 : n.get();
    }

    /**
     * 实体进入世界（{@code EntityJoinLevelEvent}）时试一把：副本维度 + spec.epicGear() 白名单
     * + 实体是 Mob 且类型在清单里 → 给空槽位掷装备。
     */
    public static void onEntityJoin(Level level, Entity entity, boolean fromDisk) {
        if (fromDisk || level == null || level.isClientSide || !(entity instanceof Mob mob)) {
            return;
        }
        ResourceKey<Level> dim = level.dimension();
        RaidSpec spec = RaidObjectives.specOf(dim);
        if (spec == null || !spec.epicGear()) {
            return;
        }
        Gear g = GEAR;
        if (g == null || !g.valid()) {
            return;
        }
        ResourceLocation mobId = BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType());
        if (mobId == null || !g.mobs().contains(mobId)) {
            return;
        }
        if (equip(mob, g, level.getRandom())) {
            int n = EQUIPPED.computeIfAbsent(dim, k -> new AtomicInteger()).incrementAndGet();
            if (n <= 3 || n % 10 == 0) {
                DungeonManager.LOGGER.info("[dungeonmanager] epic gear: {} equipped in {} (#{})",
                        mobId, dim.location(), n);
            }
        }
    }

    /** 给一只怪的空槽位按概率随机穿装备。返回有没有穿上任何一件。 */
    public static boolean equip(Mob mob, Gear g, RandomSource rand) {
        boolean any = false;
        any |= trySlot(mob, EquipmentSlot.HEAD, g.helmets(), g.chance(), rand);
        any |= trySlot(mob, EquipmentSlot.CHEST, g.chestplates(), g.chance(), rand);
        any |= trySlot(mob, EquipmentSlot.LEGS, g.leggings(), g.chance(), rand);
        any |= trySlot(mob, EquipmentSlot.FEET, g.boots(), g.chance(), rand);
        any |= trySlot(mob, EquipmentSlot.MAINHAND, g.weapons(), g.chance(), rand);
        any |= trySlot(mob, EquipmentSlot.OFFHAND, g.shields(), 0.5 * g.chance(), rand);
        return any;
    }

    /**
     * 单个槽位：槽位里已经有东西就不动（不覆盖怪原本的弓/弩/武器）；
     * 概率照 Epic Knights 的 MobEquipmentHelper.setRandomItemSlot：
     * {@code rand.nextInt((int)(n / chance)) < n} 才给。
     */
    private static boolean trySlot(Mob mob, EquipmentSlot slot, List<ResourceLocation> ids, double chance,
                                   RandomSource rand) {
        if (ids.isEmpty() || chance <= 0) {
            return false;
        }
        if (!mob.getItemBySlot(slot).isEmpty()) {
            return false;
        }
        int n = ids.size();
        int bound = Math.max(1, (int) (n / Math.min(1.0, chance)));
        if (rand.nextInt(bound) >= n) {
            return false;
        }
        Item item = BuiltInRegistries.ITEM.get(ids.get(rand.nextInt(n)));
        if (item == Items.AIR) {
            return false;
        }
        mob.setItemSlot(slot, new ItemStack(item));
        return true;
    }

    private static ResourceLocation id(String s) {
        return ResourceLocation.parse(s);
    }
}
