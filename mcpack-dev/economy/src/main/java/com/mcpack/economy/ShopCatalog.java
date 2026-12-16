package com.mcpack.economy;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 商店货单（D-053）：数值真源是数据包里的 data/mcpack_economy/shop.json（jar 自带同名文件当出厂兜底），
 * 服务端资源重载（首启 / {@code /reload}）时由 {@link EconomyDataPack} 从资源栈覆盖。
 * 每项 = 物品 id + 买价（价格来源：price-baseline 配方推导的回收价 × 1.5，取整）。
 */
public final class ShopCatalog {

    public record Entry(String itemId, int price) {
    }

    /** 数据包里的资源 id：{@code data/mcpack_economy/shop.json}。 */
    public static final ResourceLocation SHOP_ID = ResourceLocation.fromNamespaceAndPath(
            EconomyMod.MODID, "shop.json");
    private static final String BUNDLED = "/data/mcpack_economy/shop.json";

    /** 一份不可变的货单快照；换表 = 整个引用换掉（volatile），读线程不会看到半张表。 */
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
                next.add(new Entry(o.get("item").getAsString(), price));
            }
            ENTRIES = List.copyOf(next);
            return true;
        } catch (Exception e) {
            EconomyMod.LOGGER.error("[mcpack_economy] failed to parse shop json, keeping current catalog", e);
            return false;
        }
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
        ResourceLocation rl = ResourceLocation.tryParse(list.get(index).itemId());
        if (rl == null) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(rl);
        if (item == null || item == Items.AIR) {
            return ItemStack.EMPTY;
        }
        return new ItemStack(item);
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
