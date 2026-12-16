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
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;

/**
 * 价目表：数值真源是数据包里的 data/mcpack_economy/prices.json（price-baseline/gen_prices.py 的产物），
 * jar 自带的同名文件是出厂兜底，服务端资源重载（首启 / {@code /reload}）时由 {@link EconomyDataPack} 从资源栈覆盖
 * （换表是整个快照引用换掉，读线程不会看到半张表）。
 * 键有三种：物品 id（minecraft:diamond）、通配（cataclysm:*_head）、tag（c:ingots/copper）。
 * 表里是「价值」口径（配方推出的单位价值）；玩家回收价 = ceil(价值 × RECYCLE_RATE)（二手狠折，D-065），
 * 耐久再按剩余比例折（下限 5%）；0 价 = 不收。硬币走面值不打折。
 */
public final class PriceTable {
    /** 回收折扣：玩家卖物品只给价值的这个比例（ceil 取整，1 价值的东西不会变 0）。 */
    public static final double RECYCLE_RATE = 0.5;
    private record Wildcard(Pattern pattern, int literalLength, int value) {}
    private record TagPrice(TagKey<Item> tag, int value) {}

    /** 一份不可变的价目表快照；换表 = 整个引用换掉（volatile），读线程不会看到半张表。 */
    private record Snapshot(Map<String, Integer> exact, List<Wildcard> wildcards, List<TagPrice> tags) {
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
            Map<String, Integer> exact = new HashMap<>();
            List<Wildcard> wildcards = new ArrayList<>();
            List<TagPrice> tags = new ArrayList<>();
            for (Map.Entry<String, JsonElement> e : obj.entrySet()) {
                String k = e.getKey();
                int v;
                try {
                    v = e.getValue().getAsInt();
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

    private static int lookup(ItemStack stack) {
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id == null) {
            return 0;
        }
        String key = id.toString();
        Snapshot snap = SNAPSHOT;
        Integer exact = snap.exact().get(key);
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

    /** 这件东西的回收单价；0 = 不收。硬币本身也走回收，按面值算。 */
    public static int unitSell(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return 0;
        }
        int base;
        if (stack.is(EconomyMod.COIN.get())) {
            base = (int) Balance.COIN_VALUE;
        } else {
            int lookup = lookup(stack);
            // 回收二手折扣：只对物品打，硬币按面值
            base = lookup > 0 ? (int) Math.ceil(lookup * RECYCLE_RATE) : 0;
        }
        if (base <= 0) {
            return 0;
        }
        if (stack.isDamageableItem()) {
            int max = stack.getMaxDamage();
            if (max > 0) {
                double remaining = 1.0 - (double) stack.getDamageValue() / (double) max;
                remaining = Math.max(0.05, Math.min(1.0, remaining));
                base = (int) Math.floor(base * remaining);
            }
        }
        return Math.max(0, base);
    }

    /** 能不能收：0 价不收、带内容物的容器不收（D-043 + LootRun 防套娃规则）。 */
    public static boolean isSellable(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (unitSell(stack) <= 0) {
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
