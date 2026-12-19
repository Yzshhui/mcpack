package com.mcpack.economy;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;

/**
 * 商店货单（D-053）：数值真源是数据包里的 data/mcpack_economy/shop.json（jar 自带同名文件当出厂兜底），
 * 服务端资源重载（首启 / {@code /reload}）时由 {@link EconomyDataPack} 从资源栈覆盖。
 * 每项 = 物品 id + 买价（价格来源：price-baseline 配方推导的回收价 × 1.5，取整）。
 */
public final class ShopCatalog {

    /** 解锁条件（D-107）：difficulty 难度的副本成功撤离满 clears 次后，这条货品才摆出来。 */
    public record Unlock(int difficulty, int clears) {
    }

    /**
     * potionId 可选（D-184）：填了就是「这个物品 + 这个药水效果」的货（药水 / 喷溅药水），
     * 空 = 普通物品。药水靠组件分效果，光给物品 id 出来的是一瓶水。
     */
    public record Entry(String itemId, int price, Unlock unlock, String potionId) {
        public boolean hasPotion() {
            return potionId != null && !potionId.isEmpty();
        }
    }

    /** 数据包里的资源 id：{@code data/mcpack_economy/shop.json}。 */
    public static final ResourceLocation SHOP_ID = ResourceLocation.fromNamespaceAndPath(
            EconomyMod.MODID, "shop.json");
    private static final String BUNDLED = "/data/mcpack_economy/shop.json";

    /** 整张货单（含还没解锁的）；解锁状态变化时由 {@link #refresh()} 过滤出可见的那份。 */
    private static volatile List<Entry> ALL_ENTRIES = List.of();

    /** 当前可见的货单快照（索引 = 客户端显示 / 购买按钮用的序号）；换表 = 整个引用换掉。 */
    private static volatile List<Entry> ENTRIES = List.of();

    private ShopCatalog() {
    }

    /** 从 jar 的 classpath 读出厂货单（构造期用，也是数据包缺这份文件时的兜底）。永不抛异常。 */
    public static void loadBundled() {
        try (InputStream in = ShopCatalog.class.getResourceAsStream(BUNDLED)) {
            if (in == null) {
                EconomyMod.LOGGER.warn("[mcpack_economy] shop.json not found in jar resources");
                return;
            }
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            if (loadFromJson(json)) {
                EconomyMod.LOGGER.info("[mcpack_economy] shop catalog loaded bundled: {} entries", ENTRIES.size());
            }
        } catch (Exception e) {
            EconomyMod.LOGGER.error("[mcpack_economy] failed to read bundled shop.json", e);
        }
    }

    /** 从 JSON 文本整表替换货单；解析失败保持原来的货单不动并返回 false。 */
    public static boolean loadFromJson(String json) {
        try {
            JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
            JsonArray goods = obj.getAsJsonArray("goods");
            if (goods == null) {
                EconomyMod.LOGGER.error("[mcpack_economy] shop json has no 'goods' array, keeping current catalog");
                return false;
            }
            List<Entry> next = new ArrayList<>();
            for (JsonElement e : goods) {
                if (!e.isJsonObject()) {
                    continue;
                }
                JsonObject o = e.getAsJsonObject();
                if (!o.has("item") || !o.has("price")) {
                    continue;
                }
                int price = o.get("price").getAsInt();
                if (price <= 0) {
                    continue;
                }
                Unlock unlock = null;
                if (o.has("unlock") && o.get("unlock").isJsonObject()) {
                    JsonObject u = o.getAsJsonObject("unlock");
                    if (u.has("difficulty") && u.has("clears")) {
                        unlock = new Unlock(u.get("difficulty").getAsInt(), u.get("clears").getAsInt());
                    }
                }
                String potionId = null;
                if (o.has("potion") && o.get("potion").isJsonPrimitive()) {
                    String p = o.get("potion").getAsString();
                    if (!p.isEmpty()) {
                        potionId = p;
                    }
                }
                next.add(new Entry(o.get("item").getAsString(), price, unlock, potionId));
            }
            ALL_ENTRIES = List.copyOf(next);
            refresh();
            return true;
        } catch (Exception e) {
            EconomyMod.LOGGER.error("[mcpack_economy] failed to parse shop json, keeping current catalog", e);
            return false;
        }
    }

    /**
     * 按当前解锁进度重新过滤可见货单（D-107）：没有 unlock 条件的永远在；
     * 带条件的等 {@link ShopUnlocks#clears(int)} 达到要求的次数才出现。索引顺序 = shop.json 里的顺序。
     */
    public static void refresh() {
        List<Entry> all = ALL_ENTRIES;
        List<Entry> visible = new ArrayList<>(all.size());
        for (Entry e : all) {
            if (e.unlock() == null || ShopUnlocks.clears(e.unlock().difficulty()) >= e.unlock().clears()) {
                visible.add(e);
            }
        }
        ENTRIES = List.copyOf(visible);
    }

    public static List<Entry> entries() {
        return ENTRIES;
    }

    /** 第 index 个商品的展示用物品栈；索引越界或物品不存在返回空。 */
    public static ItemStack stack(int index) {
        List<Entry> list = entries();
        if (index < 0 || index >= list.size()) {
            return ItemStack.EMPTY;
        }
        Entry entry = list.get(index);
        ResourceLocation rl = ResourceLocation.tryParse(entry.itemId());
        if (rl == null) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(rl);
        if (item == null || item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        if (entry.hasPotion()) {
            ResourceLocation prl = ResourceLocation.tryParse(entry.potionId());
            Optional<Holder.Reference<Potion>> holder = prl == null
                    ? Optional.empty()
                    : BuiltInRegistries.POTION.getHolder(prl);
            if (holder.isPresent()) {
                return PotionContents.createItemStack(item, holder.get());
            }
            EconomyMod.LOGGER.warn("[mcpack_economy] shop potion '{}' (index {}) not found, showing plain item",
                    entry.potionId(), index);
        }
        return new ItemStack(item);
    }

    /**
     * 第 index 个商品的简介翻译键（D-184）：{@code gui.mcpack_economy.desc.<命名空间>.<路径>}，
     * 药水再加效果 id（去掉 minecraft: 前缀）——{@code gui.mcpack_economy.desc.minecraft.potion.strong_healing}。
     * 越界返回 null。键在 lang 里缺了就照原样返回键本身，界面按「没有简介」处理。
     */
    public static String descriptionKey(int index) {
        List<Entry> list = entries();
        if (index < 0 || index >= list.size()) {
            return null;
        }
        Entry entry = list.get(index);
        String key = "gui.mcpack_economy.desc." + entry.itemId().replace(':', '.');
        if (entry.hasPotion()) {
            String p = entry.potionId();
            if (p.startsWith("minecraft:")) {
                p = p.substring("minecraft:".length());
            }
            key += "." + p.replace(':', '.');
        }
        return key;
    }

    /** 第 index 个商品的价格；越界返回 -1。 */
    public static int price(int index) {
        List<Entry> list = entries();
        if (index < 0 || index >= list.size()) {
            return -1;
        }
        return list.get(index).price();
    }
}
