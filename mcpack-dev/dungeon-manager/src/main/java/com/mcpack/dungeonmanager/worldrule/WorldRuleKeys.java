package com.mcpack.dungeonmanager.worldrule;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mcpack.dungeonmanager.DungeonManager;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 世界规则之钥表（D-129）：能力 id → 钥匙物品列表，决定「能力核心槽里放这件东西 = 解锁哪一界的能力」。
 *
 * <p>数据包单一真源：{@code data/dungeonmanager/world_rule_keys.json}，形状
 * {@code {"glyphcast": ["glyphcast:spell_tome"], ...}}（顶层 key = 能力 id，值 = 钥匙物品 id 数组）。
 * 跟 pool.json 同一套读法：服务端资源栈最上面那份覆盖，读不到或解析失败退回 jar 自带；{@code /reload} 生效。
 * 别的世界要加能力钥匙，只往这份 json 里加一条（或加物品）即可，不用改代码。</p>
 *
 * <p>查询走「物品 → 能力 id」快照表（{@code Map<Item,String>}），一次读取 O(1)，不扫 tag / 不扫列表。</p>
 */
public final class WorldRuleKeys {
    /** jar 自带默认值的 classpath 位置。 */
    private static final String BUNDLED_PATH = "/data/dungeonmanager/world_rule_keys.json";

    /** 数据包里的资源 id：{@code data/dungeonmanager/world_rule_keys.json}。 */
    public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(
            DungeonManager.MODID, "world_rule_keys.json");

    /** 物品 → 能力 id（不可变快照，换表整体替换）。 */
    private static volatile Map<Item, String> byItem = Map.of();

    private WorldRuleKeys() {
    }

    /** 读 jar 自带的默认表（构造期调；资源栈还没就绪时先当兜底）。 */
    public static void loadBundled() {
        try (InputStream in = WorldRuleKeys.class.getResourceAsStream(BUNDLED_PATH)) {
            if (in == null) {
                DungeonManager.LOGGER.warn("[dungeonmanager] bundled world_rule_keys.json missing");
                return;
            }
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            apply(parse(json));
            DungeonManager.LOGGER.info("[dungeonmanager] world rule keys loaded bundled: {} ({} key items)",
                    summary(byItem), byItem.size());
        } catch (Exception e) {
            DungeonManager.LOGGER.error("[dungeonmanager] failed to read bundled world_rule_keys.json", e);
        }
    }

    /** 服务端：从资源栈读（数据包覆盖 → jar 自带）。调用时物品注册表必须已 freeze。 */
    public static void load(ResourceManager resources) {
        Optional<Resource> res = resources.getResource(ID);
        if (res.isEmpty()) {
            DungeonManager.LOGGER.info("[dungeonmanager] world rule keys not in resource packs, using bundled");
            loadBundled();
            return;
        }
        try (InputStream in = res.get().open()) {
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            Map<Item, String> parsed = parse(json);
            apply(parsed);
            DungeonManager.LOGGER.info("[dungeonmanager] world rule keys loaded from pack '{}': {} ({} key items)",
                    res.get().sourcePackId(), summary(parsed), parsed.size());
        } catch (Exception e) {
            DungeonManager.LOGGER.error("[dungeonmanager] world rule keys resource present but failed to parse, keeping previous table", e);
        }
    }

    /** 这件物品是哪一界的能力钥匙；不是钥匙（或空）返回 {@code null}。 */
    public static String abilityOf(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        return byItem.get(stack.getItem());
    }

    private static void apply(Map<Item, String> table) {
        byItem = table;
    }

    private static String summary(Map<Item, String> table) {
        return table.toString();
    }

    /** 解析 {@code {"<ability>": ["<item id>", ...]}}；不认识的物品 id 记 warn 跳过。 */
    public static Map<Item, String> parse(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        Map<Item, String> out = new HashMap<>();
        for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
            String ability = entry.getKey();
            if (!entry.getValue().isJsonArray()) {
                continue;
            }
            JsonArray arr = entry.getValue().getAsJsonArray();
            for (JsonElement el : arr) {
                ResourceLocation id = ResourceLocation.tryParse(el.getAsString());
                Item item = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
                if (item == Items.AIR) {
                    DungeonManager.LOGGER.warn("[dungeonmanager] world rule key item unknown, skipped: {} -> {}",
                            ability, el.getAsString());
                    continue;
                }
                String prev = out.put(item, ability);
                if (prev != null && !prev.equals(ability)) {
                    DungeonManager.LOGGER.warn("[dungeonmanager] world rule key item claimed by two abilities: {} ({} and {})",
                            id, prev, ability);
                }
            }
        }
        return Map.copyOf(out);
    }

    /** 保留的读文件工具：给以后需要同一套读法的数据表复用。 */
    private static byte[] readAll(InputStream in) throws IOException {
        return in.readAllBytes();
    }
}
