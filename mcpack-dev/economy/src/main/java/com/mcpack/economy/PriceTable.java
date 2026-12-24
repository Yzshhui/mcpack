package com.mcpack.economy;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;

/**
 * 价目表：数值真源是数据包里的 data/mcpack_economy/prices.json（price-baseline/gen_prices.py 的产物），
 * jar 自带的同名文件是出厂兜底，服务端资源重载（首启 / {@code /reload}）时由 {@link EconomyDataPack} 从资源栈覆盖
 * （换表是整个快照引用换掉，读线程不会看到半张表）。
 * 键有三种：物品 id（minecraft:diamond）、通配（cataclysm:*_head）、tag（c:ingots/copper）。
 * 表里是「价值」口径（配方推出的单位价值）；玩家回收价 = ceil(价值 × RECYCLE_RATE)（D-145：价值的 90%），
 * 耐久再按剩余比例折（下限 5%；耐久打空但物品还在的一次性道具按原回收价 1/4，D-092）；0 价 = 不收。硬币走面值不打折。
 */
public final class PriceTable {
    /** 回收折扣：玩家卖物品给商店只给价值的这个比例（ceil 取整）。D-145：0.5 → 0.9（用户对半收太狠，改为价值的 90%；商店出售 = 价值 × 1.1）。 */
    public static final double RECYCLE_RATE = 0.9;

    /** 损坏物品残值地板：按剩余耐久比例折，最多折到 5% 为止（D-065 口径）。 */
    public static final double MIN_DURABILITY_RATE = 0.05;

    /** 耐久打空但物品还在（一次性道具，如引魂灯 D-091）：残值 = 原回收价的 1/4（D-092）。 */
    public static final double SPENT_DURABILITY_RATE = 0.25;

    /**
     * 附魔加价（D-088）：按原版的「附魔经验等级消耗」分档计价，不是一刀切每级同价。
     * 原版每条附魔在附魔台的消耗是一个 [minCost(L), maxCost(L)] 区间（数据包 data/minecraft/enchantment/*.json
     * 的 min_cost / max_cost），取区间中点再折半 = 该等级的需求经验等级；乘本系数得到「价值」口径（回收时再打 RECYCLE_RATE）。
     * 1 经验等级 = 10 价值（回收到手 9）。
     */
    public static final double ENCHANT_PRICE_PER_XP_LEVEL = 10.0;

    /** 多条附魔的协同加成（1+1>2）：每多一条，附魔总价值 × (1 + 0.15 × (条数 − 1))。 */
    public static final double ENCHANT_SYNERGY = 0.15;

    /**
     * 药水效果加价（D-178）：按效果计价，思路同附魔（D-088）——每个效果按「权重 × 等级 × 时长」加分，
     * 多效果乘协同系数；有害效果按进攻用途计正价（伤害药水 / 缓慢 / 虚弱 / 凋零…），中性效果也给小价
     * （发光按发光墨囊原料、不祥之兆 / 袭击之兆能引袭击、试炼之兆能开不祥试炼、厄运收藏）；有有效效果时再加地狱疣底价 28。
     * 权重 = 该效果 I 级每分钟的价值（instant_health 这种瞬时效果按「每级一次」计）。
     * 等级按原版最高 V 级封顶（amp 4）、持续按 8 分钟（9600 tick）封顶——
     * WDA 的恶搞药水有 jump_boost 80 / 15 分钟的，不能线性放开。
     */
    public static final int POTION_AMP_CAP = 4;
    public static final double POTION_DURATION_CAP_TICKS = 9600.0;
    public static final double POTION_SYNERGY = 0.15;
    public static final int POTION_BASE_VALUE = 28;
    /** 药水箭：1 瓶滞留药水 + 8 支箭 → 8 支药水箭，效果部分按 1/8 算（底价里已含材料）。 */
    public static final double TIPPED_ARROW_RATE = 0.125;

    /**
     * 每种效果 I 级每分钟的价值（instant_health 是每级一次）；没列的效果 = 0 = 不计价。
     * 标定依据：原版酿造配方里该效果的原料价 ÷ 基础时长——再生（恶魂之泪 420 / 45 秒）= 560/分、
     * 力量（烈焰粉 105 / 3 分）= 35/分、跳跃（兔脚 95 / 3 分）≈ 32/分、防火（岩浆膏 150 / 3 分）= 50/分、
     * 迅捷（糖 4 / 3 分）≈ 2/分、夜视（金胡萝卜 156 / 3 分）≈ 50/分、缓降（幻翼膜 140 / 90 秒）≈ 90/分、
     * 治疗（闪烁的西瓜 145 一次）= 145；吸收 / 抵抗 / 急迫这些没有酿造配方按强弱给档。
     * 有害效果按进攻用途计正价（用户定：玩家可以用它进攻）：伤害 185/级（治疗 145 + 发酵蛛眼 43）、
     * 缓慢 30/分（糖 4 + 发酵蛛眼 43 / 1.5 分）、虚弱 30/分（发酵蛛眼 43 / 1.5 分）、中毒 35/分（蜘蛛眼 28 / 45 秒）、
     * 凋零 60/分、漂浮 40/分、失明 / 黑暗 25/分、饥饿 / 挖掘疲劳 10/分、反胃 5/分、渗浆 / 寄生 / 织网 / 蓄风 10/分；
     * 中性效果（用户 2026-12-20 定「中性也计价」）：发光 1/分（发光墨囊 2 ÷ 3 分 ≈ 0.7）、不祥之兆 20/分（触发袭击）、
     * 袭击之兆 20/分、试炼之兆 15/分（不祥试炼）、厄运 2/分（收藏/恶作剧）。所有 39 个原版效果现在都有权重。
     */
    private static final Map<String, Double> POTION_EFFECT_MINUTE_VALUE = Map.ofEntries(
            Map.entry("minecraft:speed", 2.0),
            Map.entry("minecraft:slowness", 30.0),
            Map.entry("minecraft:haste", 30.0),
            Map.entry("minecraft:mining_fatigue", 10.0),
            Map.entry("minecraft:strength", 35.0),
            Map.entry("minecraft:instant_health", 145.0),
            Map.entry("minecraft:instant_damage", 185.0),
            Map.entry("minecraft:jump_boost", 32.0),
            Map.entry("minecraft:nausea", 5.0),
            Map.entry("minecraft:regeneration", 560.0),
            Map.entry("minecraft:resistance", 100.0),
            Map.entry("minecraft:fire_resistance", 50.0),
            Map.entry("minecraft:water_breathing", 20.0),
            Map.entry("minecraft:invisibility", 70.0),
            Map.entry("minecraft:blindness", 25.0),
            Map.entry("minecraft:night_vision", 50.0),
            Map.entry("minecraft:hunger", 10.0),
            Map.entry("minecraft:weakness", 30.0),
            Map.entry("minecraft:poison", 35.0),
            Map.entry("minecraft:wither", 60.0),
            Map.entry("minecraft:health_boost", 120.0),
            Map.entry("minecraft:absorption", 80.0),
            Map.entry("minecraft:saturation", 20.0),
            Map.entry("minecraft:levitation", 40.0),
            Map.entry("minecraft:luck", 60.0),
            Map.entry("minecraft:slow_falling", 90.0),
            Map.entry("minecraft:conduit_power", 50.0),
            Map.entry("minecraft:dolphins_grace", 20.0),
            Map.entry("minecraft:hero_of_the_village", 2.0),
            Map.entry("minecraft:darkness", 25.0),
            Map.entry("minecraft:wind_charged", 10.0),
            Map.entry("minecraft:weaving", 10.0),
            Map.entry("minecraft:oozing", 10.0),
            Map.entry("minecraft:infested", 10.0),
            Map.entry("minecraft:glowing", 1.0),
            Map.entry("minecraft:bad_omen", 20.0),
            Map.entry("minecraft:raid_omen", 20.0),
            Map.entry("minecraft:trial_omen", 15.0),
            Map.entry("minecraft:unluck", 2.0));

    /** 物品上的附魔挂这两个组件之一：装备/附魔书各一个。 */
    private static final List<DataComponentType<ItemEnchantments>> ENCHANT_COMPONENTS =
            List.of(DataComponents.ENCHANTMENTS, DataComponents.STORED_ENCHANTMENTS);
    private record Wildcard(Pattern pattern, int literalLength, double value) {}
    private record TagPrice(TagKey<Item> tag, double value) {}

    /** 一份不可变的价目表快照；换表 = 整个引用换掉（volatile），读线程不会看到半张表。 */
    private record Snapshot(Map<String, Double> exact, List<Wildcard> wildcards, List<TagPrice> tags) {
        int size() {
            return exact.size() + wildcards.size() + tags.size();
        }
    }

    private static final Snapshot EMPTY = new Snapshot(Map.of(), List.of(), List.of());
    private static volatile Snapshot SNAPSHOT = EMPTY;

    /** 数据包里的资源 id：{@code data/mcpack_economy/prices.json}。 */
    public static final ResourceLocation PRICES_ID = ResourceLocation.fromNamespaceAndPath(
            EconomyMod.MODID, "prices.json");
    private static final String BUNDLED = "/data/mcpack_economy/prices.json";

    private PriceTable() {
    }

    public static int size() {
        return SNAPSHOT.size();
    }

    /** 从 jar 自带的 classpath 读出厂价目表（构造期用，也当数据包缺这份文件时的兜底）。永不抛异常。 */
    public static void loadBundled() {
        try (InputStream in = PriceTable.class.getResourceAsStream(BUNDLED)) {
            if (in == null) {
                EconomyMod.LOGGER.warn("[mcpack_economy] prices.json not found in jar resources");
                return;
            }
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            if (loadFromJson(json)) {
                EconomyMod.LOGGER.info("[mcpack_economy] prices loaded bundled: {} entries", size());
            }
        } catch (Exception e) {
            EconomyMod.LOGGER.error("[mcpack_economy] failed to read bundled prices.json", e);
        }
    }

    /** 从 JSON 文本整表替换价目表；解析失败保持原来的表不动并返回 false。 */
    public static boolean loadFromJson(String json) {
        try {
            JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
            Map<String, Double> exact = new HashMap<>();
            List<Wildcard> wildcards = new ArrayList<>();
            List<TagPrice> tags = new ArrayList<>();
            for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                String k = e.getKey();
                double v;
                try {
                    v = e.getValue().getAsDouble();
                } catch (Exception ex) {
                    continue;
                }
                if (v <= 0) {
                    continue;
                }
                if (k.contains("*")) {
                    wildcards.add(new Wildcard(wildcardToPattern(k), k.replace("*", "").length(), v));
                } else if (k.indexOf('/') >= 0) {
                    ResourceLocation rl = ResourceLocation.tryParse(k);
                    if (rl != null) {
                        tags.add(new TagPrice(TagKey.create(Registries.ITEM, rl), v));
                    }
                } else {
                    exact.put(k, v);
                }
            }
            wildcards.sort(Comparator.comparingInt(Wildcard::literalLength).reversed());
            SNAPSHOT = new Snapshot(Map.copyOf(exact), List.copyOf(wildcards), List.copyOf(tags));
            return true;
        } catch (Exception e) {
            EconomyMod.LOGGER.error("[mcpack_economy] failed to parse prices json, keeping current table", e);
            return false;
        }
    }

    private static Pattern wildcardToPattern(String key) {
        StringBuilder sb = new StringBuilder();
        for (String part : key.split("\\*", -1)) {
            if (sb.length() > 0) {
                sb.append(".*");
            }
            sb.append(Pattern.quote(part));
        }
        return Pattern.compile(sb.toString());
    }

    private static double lookup(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id == null) {
            return 0;
        }
        String key = id.toString();
        Snapshot snap = SNAPSHOT;
        Double exact = snap.exact().get(key);
        if (exact != null) {
            return exact;
        }
        for (Wildcard w : snap.wildcards()) {
            if (w.pattern().matcher(key).matches()) {
                return w.value();
            }
        }
        for (TagPrice t : snap.tags()) {
            if (stack.is(t.tag())) {
                return t.value();
            }
        }
        return 0;
    }

    /**
     * 这件物品上所有附魔的加价（价值口径、未打折、未算耐久）；0 = 没附魔或只有诅咒。
     * 每条附魔：经验等级消耗 = (minCost(L)+maxCost(L)) / 4；乘 ENCHANT_PRICE_PER_XP_LEVEL 进「价值」；
     * 多条时整体再乘协同系数（ENCHANT_SYNERGY）。诅咒不计价也不计入条数。
     */
    public static int enchantValue(ItemStack stack) {
        double sum = 0;
        int count = 0;
        for (DataComponentType<ItemEnchantments> type : ENCHANT_COMPONENTS) {
            ItemEnchantments ench = stack.get(type);
            if (ench == null || ench.isEmpty()) {
                continue;
            }
            for (Holder<Enchantment> holder : ench.keySet()) {
                int level = ench.getLevel(holder);
                if (level <= 0) {
                    continue;
                }
                if (holder.is(EnchantmentTags.CURSE)) {
                    continue;
                }
                Enchantment def = holder.value();
                double midCost = (def.getMinCost(level) + def.getMaxCost(level)) / 2.0;
                double xpLevels = midCost / 2.0;
                sum += xpLevels * ENCHANT_PRICE_PER_XP_LEVEL;
                count++;
            }
        }
        if (count == 0) {
            return 0;
        }
        double synergy = 1.0 + ENCHANT_SYNERGY * (count - 1);
        return (int) Math.round(sum * synergy);
    }

    /**
     * 药水效果加价（价值口径、未打折）；0 = 没效果或只有不计价的效果（D-178）。
     * 读 {@code POTION_CONTENTS} 的 {@code getAllEffects()}——原版基础药水效果 + WDA 自定义的 custom_effects 一起算，
     * 所以「多效果药剂」每个效果各自计分再乘协同。喷溅 / 滞留只差表里的物品底价；药水箭效果部分 × 1/8。
     */
    public static int potionValue(ItemStack stack) {
        PotionContents contents = stack.get(DataComponents.POTION_CONTENTS);
        if (contents == null) {
            return 0;
        }
        double sum = 0;
        int count = 0;
        for (MobEffectInstance eff : contents.getAllEffects()) {
            MobEffect def = eff.getEffect().value();
            String id = eff.getEffect().unwrapKey().map(k -> k.location().toString()).orElse("");
            double weight = POTION_EFFECT_MINUTE_VALUE.getOrDefault(id, 0.0);
            if (weight <= 0) {
                continue;
            }
            int level = Math.min(Math.max(eff.getAmplifier(), 0), POTION_AMP_CAP) + 1;
            if (def.isInstantenous()) {
                sum += weight * level;
            } else {
                double ticks = Math.min(Math.max(eff.getDuration(), 0), POTION_DURATION_CAP_TICKS);
                sum += weight * level * (ticks / 1200.0);
            }
            count++;
        }
        if (count == 0) {
            return 0;
        }
        double synergy = 1.0 + POTION_SYNERGY * (count - 1);
        double value = Math.round(sum * synergy) + POTION_BASE_VALUE;
        if (stack.is(Items.TIPPED_ARROW)) {
            value *= TIPPED_ARROW_RATE;
        }
        return (int) Math.round(value);
    }

    /** 这件东西的价值（表值 + 附魔 + 药水效果，不乘回收折扣、不折耐久）；0 = 无价、没法计价（D-242 手续费口径）。
     *  返回 int（向上取整）：dungeonmanager 的 TerrariaFee 用反射按 Integer 接，别改签名。 */
    public static int unitValue(ItemStack stack) {
        double v = rawValue(stack);
        return v > 0 ? (int) Math.ceil(v - 1e-9) : 0;
    }

    /**
     * 这件东西的「价值」（未打回收折、未算耐久）：表里的价值 + 附魔加价 + 药水效果加价。
     * 0 = 表里没价（不收）。硬币按面值。
     */
    public static double rawValue(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0.0;
        }
        if (stack.is(EconomyMod.COIN.get())) {
            return Balance.COIN_VALUE;
        }
        return lookup(stack) + enchantValue(stack) + potionValue(stack);
    }

    /**
     * 单件回收价（不取整）：价值 × RECYCLE_RATE × 耐久折价。0 = 不收。硬币按面值、不打折。
     * D-243：价值表允许小数（木板 1 / 台阶 0.5 / 木棍 0.5），取整只在「整组结算」时做一次；
     * D-266：连那一次也不向上取整了——回收口/提示框都按 {@link #stackSell} 的分精度小数结算。
     */
    public static double sellValue(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0.0;
        }
        if (stack.is(EconomyMod.COIN.get())) {
            return Balance.COIN_VALUE;
        }
        double value = rawValue(stack);
        if (value <= 0) {
            return 0.0;
        }
        double base = value * RECYCLE_RATE;
        if (stack.isDamageableItem()) {
            int max = stack.getMaxDamage();
            if (max > 0) {
                double remaining;
                if (stack.getDamageValue() >= max) {
                    // 耐久打空但物品没消失（一次性道具，D-091/D-092）：残值按原回收价 1/4
                    remaining = SPENT_DURABILITY_RATE;
                } else {
                    remaining = 1.0 - (double) stack.getDamageValue() / (double) max;
                    remaining = Math.max(MIN_DURABILITY_RATE, Math.min(1.0, remaining));
                }
                base *= remaining;
            }
        }
        return Math.max(0.0, base);
    }

    /**
     * 这一组（stack.getCount() 件）在回收终端能拿到的余额：不取整，四舍五入到分（D-266）。
     * 提示框和回收口都读这一个数，所以显示的价就是实际到手的价。
     */
    public static double stackSell(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0.0;
        }
        double v = sellValue(stack) * stack.getCount();
        return v > 0 ? Money.round2(v) : 0.0;
    }

    /** 单件回收价（四舍五入到分）：旧调用点用。 */
    public static double unitSell(ItemStack stack) {
        double v = sellValue(stack);
        return v > 0 ? Money.round2(v) : 0.0;
    }

    /** 能不能收：0 价不收、带内容物的容器不收（D-043 + LootRun 防套娃规则）。 */
    public static boolean isSellable(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (rawValue(stack) <= 0) {
            return false;
        }
        ItemContainerContents container = stack.get(DataComponents.CONTAINER);
        if (container != null && container.nonEmptyStream().findAny().isPresent()) {
            return false;
        }
        CustomData be = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (be != null) {
            CompoundTag tag = be.copyTag();
            for (String k : new String[]{"Items", "Inventory"}) {
                if (tag.contains(k, Tag.TAG_LIST) && !tag.getList(k, Tag.TAG_COMPOUND).isEmpty()) {
                    return false;
                }
            }
        }
        return true;
    }
}
