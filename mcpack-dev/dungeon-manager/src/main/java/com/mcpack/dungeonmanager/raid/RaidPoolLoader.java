package com.mcpack.dungeonmanager.raid;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidCoins;
import com.mcpack.dungeonmanager.dimension.RaidEpicGear;
import com.mcpack.dungeonmanager.dimension.RaidRequirement;
import com.mcpack.dungeonmanager.dimension.RaidSpec;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * 副本调参的单一真源：数值全部住在一个数据包 JSON 里（{@code data/dungeonmanager/raid/pool.json}），
 * 不再写死在 {@code RaidSpec.POOL} 的 Java 里。
 *
 * <p>读取优先级：</p>
 * <ol>
 *   <li>服务端资源栈：{@code ResourceManager} 里 {@code dungeonmanager:raid/pool.json} 最上面那份。
 *       世界存档 {@code datapacks/<包>/data/dungeonmanager/raid/pool.json} 放一个覆盖（要 pack.mcmeta，
 *       经 {@code /reload} 生效）就盖掉 jar 自带的出厂值；被禁用的包不生效，zip 形态的包同样认得。</li>
 *   <li>兜底：mod jar 自带的同名文件（出厂默认值），客户端没服务端时也用它。</li>
 * </ol>
 *
 * <p>读不到 / 解析失败一律回退到 jar 自带那份，保证副本终端不会因为 JSON 写错就空掉。</p>
 */
public final class RaidPoolLoader {

    /** jar 自带默认值的 classpath 位置。 */
    private static final String BUNDLED = "/data/dungeonmanager/raid/pool.json";

    /** 数据包里的资源 id：{@code data/dungeonmanager/raid/pool.json}。 */
    public static final ResourceLocation POOL_ID = ResourceLocation.fromNamespaceAndPath(
            DungeonManager.MODID, "raid/pool.json");

    /** 硬币掉落表（D-092）：{@code data/dungeonmanager/raid/coins.json}，跟副本表同一套数据包覆盖。 */
    public static final ResourceLocation COINS_ID = ResourceLocation.fromNamespaceAndPath(
            DungeonManager.MODID, "raid/coins.json");

    /** jar 自带硬币表的 classpath 位置。 */
    private static final String COINS_BUNDLED = "/data/dungeonmanager/raid/coins.json";

    /** 怪物穿 Epic Knights 装备的清单（D-108）：{@code data/dungeonmanager/raid/epic_gear.json}。 */
    public static final ResourceLocation EPIC_GEAR_ID = ResourceLocation.fromNamespaceAndPath(
            DungeonManager.MODID, "raid/epic_gear.json");

    /** jar 自带的史诗装备清单 classpath 位置。 */
    private static final String EPIC_GEAR_BUNDLED = "/data/dungeonmanager/raid/epic_gear.json";

    private RaidPoolLoader() {
    }

    /**
     * 读 jar 自带的默认 pool（classpath），填充 {@link RaidSpec#POOL}，再读硬币掉落表。
     * 客户端构造时、服务端构造时各调一次，保证两边都有可用池子。永不抛异常。
     */
    public static void loadBundled() {
        loadBundledPool();
        loadBundledCoins();
        loadBundledEpicGear();
    }

    private static void loadBundledEpicGear() {
        try (InputStream in = RaidPoolLoader.class.getResourceAsStream(EPIC_GEAR_BUNDLED)) {
            if (in == null) {
                DungeonManager.LOGGER.warn("[dungeonmanager] bundled epic_gear.json not found on classpath, using builtin gear");
                RaidEpicGear.setGear(RaidEpicGear.builtin());
                return;
            }
            String json = new String(readAll(in), StandardCharsets.UTF_8);
            RaidEpicGear.Gear gear = parseEpicGear(json);
            RaidEpicGear.setGear(gear);
            DungeonManager.LOGGER.info("[dungeonmanager] loaded bundled epic gear ({} mobs, chance {})",
                    gear.mobs().size(), gear.chance());
        } catch (Exception e) {
            DungeonManager.LOGGER.error("[dungeonmanager] failed to load bundled epic_gear.json, keeping current", e);
        }
    }

    private static void loadBundledPool() {
        try (InputStream in = RaidPoolLoader.class.getResourceAsStream(BUNDLED)) {
            if (in == null) {
                DungeonManager.LOGGER.warn("[dungeonmanager] bundled pool.json not found on classpath, pool left as-is");
                return;
            }
            String json = new String(readAll(in), StandardCharsets.UTF_8);
            RaidSpec.setPool(parse(json));
            DungeonManager.LOGGER.info("[dungeonmanager] loaded bundled raid pool ({} entries)", RaidSpec.POOL.size());
        } catch (Exception e) {
            DungeonManager.LOGGER.error("[dungeonmanager] failed to load bundled raid pool, keeping current", e);
        }
    }

    private static void loadBundledCoins() {
        try (InputStream in = RaidPoolLoader.class.getResourceAsStream(COINS_BUNDLED)) {
            if (in == null) {
                DungeonManager.LOGGER.warn("[dungeonmanager] bundled coins.json not found on classpath, using builtin tiers");
                RaidCoins.setTiers(RaidCoins.builtinTiers());
                return;
            }
            String json = new String(readAll(in), StandardCharsets.UTF_8);
            Map<Integer, RaidCoins.Tier> tiers = parseCoins(json);
            RaidCoins.setTiers(tiers);
            DungeonManager.LOGGER.info("[dungeonmanager] loaded bundled coin tiers ({} tiers)", tiers.size());
        } catch (Exception e) {
            DungeonManager.LOGGER.error("[dungeonmanager] failed to load bundled coins.json, keeping current", e);
        }
    }

    /**
     * 服务端：从资源栈读 {@code dungeonmanager:raid/pool.json} 与 {@code raid/coins.json}
     * （数据包覆盖 → jar 自带，按优先级取最上面那份）。
     * 服务端资源重载（首启 / {@code /reload}）各调一次；资源栈里没有就退回 classpath 的出厂值。
     */
    public static void load(ResourceManager resources) {
        boolean poolLoaded = false;
        Optional<Resource> res = resources.getResource(POOL_ID);
        if (res.isPresent()) {
            try (InputStream in = res.get().open()) {
                String json = new String(readAll(in), StandardCharsets.UTF_8);
                RaidSpec.setPool(parse(json));
                DungeonManager.LOGGER.info("[dungeonmanager] raid pool loaded from pack '{}' ({} entries)",
                        res.get().sourcePackId(), RaidSpec.POOL.size());
                poolLoaded = true;
            } catch (Exception e) {
                DungeonManager.LOGGER.error("[dungeonmanager] raid pool resource present but failed to parse, falling back to bundled", e);
            }
        } else {
            DungeonManager.LOGGER.info("[dungeonmanager] raid pool not in resource packs, using bundled");
        }
        if (!poolLoaded) {
            loadBundledPool();
        }

        boolean coinsLoaded = false;
        Optional<Resource> cres = resources.getResource(COINS_ID);
        if (cres.isPresent()) {
            try (InputStream in = cres.get().open()) {
                String json = new String(readAll(in), StandardCharsets.UTF_8);
                Map<Integer, RaidCoins.Tier> tiers = parseCoins(json);
                RaidCoins.setTiers(tiers);
                DungeonManager.LOGGER.info("[dungeonmanager] coin tiers loaded from pack '{}' ({} tiers)",
                        cres.get().sourcePackId(), tiers.size());
                coinsLoaded = true;
            } catch (Exception e) {
                DungeonManager.LOGGER.error("[dungeonmanager] coin tiers resource present but failed to parse, falling back to bundled", e);
            }
        } else {
            DungeonManager.LOGGER.info("[dungeonmanager] coin tiers not in resource packs, using bundled");
        }
        if (!coinsLoaded) {
            loadBundledCoins();
        }

        boolean gearLoaded = false;
        Optional<Resource> gres = resources.getResource(EPIC_GEAR_ID);
        if (gres.isPresent()) {
            try (InputStream in = gres.get().open()) {
                String json = new String(readAll(in), StandardCharsets.UTF_8);
                RaidEpicGear.Gear gear = parseEpicGear(json);
                RaidEpicGear.setGear(gear);
                DungeonManager.LOGGER.info("[dungeonmanager] epic gear loaded from pack '{}' ({} mobs, chance {})",
                        gres.get().sourcePackId(), gear.mobs().size(), gear.chance());
                gearLoaded = true;
            } catch (Exception e) {
                DungeonManager.LOGGER.error("[dungeonmanager] epic gear resource present but failed to parse, falling back to bundled", e);
            }
        } else {
            DungeonManager.LOGGER.info("[dungeonmanager] epic gear not in resource packs, using bundled");
        }
        if (!gearLoaded) {
            loadBundledEpicGear();
        }
    }

    /**
     * 解析 epic_gear.json：{@code {"chance":0.5,"mobs":[...],"helmets":[...],"chestplates":[...],
     * "leggings":[...],"boots":[...],"weapons":[...],"shields":[...]}}。缺的槽位列表当空表；
     * chance 缺省 0.5；mobs 或所有槽位全空 → 抛（调用方回退到上一份/出厂值）。
     */
    public static RaidEpicGear.Gear parseEpicGear(String json) {
        JsonObject o = JsonParser.parseString(json).getAsJsonObject();
        Set<ResourceLocation> mobs = new LinkedHashSet<>();
        for (JsonElement el : arr(o, "mobs")) {
            mobs.add(ResourceLocation.parse(el.getAsString()));
        }
        double chance = o.has("chance") ? o.get("chance").getAsDouble() : 0.5;
        RaidEpicGear.Gear gear = new RaidEpicGear.Gear(
                mobs,
                idList(o, "helmets"),
                idList(o, "chestplates"),
                idList(o, "leggings"),
                idList(o, "boots"),
                idList(o, "weapons"),
                idList(o, "shields"),
                chance);
        if (!gear.valid()) {
            throw new IllegalArgumentException("epic_gear.json has no valid mobs/slots/chance");
        }
        return gear;
    }

    private static JsonArray arr(JsonObject o, String field) {
        return o.has(field) && o.get(field).isJsonArray() ? o.getAsJsonArray(field) : new JsonArray();
    }

    private static List<ResourceLocation> idList(JsonObject o, String field) {
        List<ResourceLocation> out = new ArrayList<>();
        for (JsonElement el : arr(o, field)) {
            out.add(ResourceLocation.parse(el.getAsString()));
        }
        return List.copyOf(out);
    }

    /**
     * 解析 coins.json：{@code {"tiers":[{"difficulty":1,"chance":0.2,"min":4,"max":12,
     * "jackpotChance":0.005,"jackpotMin":24,"jackpotMax":48}, ...]}}。
     * 每条至少要 difficulty + chance + min + max；大把四个字段缺省 = 不掉大把。
     */
    public static Map<Integer, RaidCoins.Tier> parseCoins(String json) {
        JsonObject root = JsonParser.parseString(json).getAsJsonObject();
        JsonArray arr = root.getAsJsonArray("tiers");
        Map<Integer, RaidCoins.Tier> out = new LinkedHashMap<>();
        for (JsonElement el : arr) {
            JsonObject o = el.getAsJsonObject();
            int difficulty = o.get("difficulty").getAsInt();
            RaidCoins.Tier tier = new RaidCoins.Tier(
                    o.get("chance").getAsDouble(),
                    o.get("min").getAsInt(),
                    o.get("max").getAsInt(),
                    o.has("jackpotChance") ? o.get("jackpotChance").getAsDouble() : 0.0,
                    o.has("jackpotMin") ? o.get("jackpotMin").getAsInt() : 1,
                    o.has("jackpotMax") ? o.get("jackpotMax").getAsInt() : 1);
            if (tier.valid()) {
                out.put(difficulty, tier);
            } else {
                DungeonManager.LOGGER.warn("[dungeonmanager] coin tier for difficulty {} invalid, skipped", difficulty);
            }
        }
        if (out.isEmpty()) {
            throw new IllegalArgumentException("coins.json has no valid tiers");
        }
        return out;
    }

    /** 解析 pool.json（一个 entry 数组）成 {@code List<RaidSpec>}。缺字段的 entry 用默认值补。 */
    public static List<RaidSpec> parse(String json) {
        JsonArray arr = JsonParser.parseString(json).getAsJsonArray();
        List<RaidSpec> out = new ArrayList<>(arr.size());
        for (JsonElement el : arr) {
            JsonObject o = el.getAsJsonObject();
            String id = o.get("id").getAsString();
            String structure = o.get("structure").getAsString();
            int duration = intOf(o, "durationTicks", RaidSpec.DEFAULT_DURATION_TICKS);
            int margin = intOf(o, "borderMargin", RaidSpec.DEFAULT_BORDER_MARGIN);
            int difficulty = intOf(o, "difficulty", 0);
            int entryTime = intOf(o, "entryTime", RaidSpec.NO_LOCK_TIME);
            int holdTime = intOf(o, "holdTime", RaidSpec.NO_LOCK_TIME);
            String kindStr = o.has("kind") ? o.get("kind").getAsString() : "overworld";
            RaidSpec.DimensionKind kind = RaidSpec.DimensionKind.valueOf(kindStr.toUpperCase());
            List<RaidRequirement> reqs = new ArrayList<>();
            JsonArray ra = o.has("requirements") ? o.getAsJsonArray("requirements") : new JsonArray();
            for (JsonElement re : ra) {
                JsonObject ro = re.getAsJsonObject();
                RaidRequirement.Kind rk = RaidRequirement.Kind.valueOf(ro.get("kind").getAsString());
                String target = ro.get("target").getAsString();
                int count = ro.get("count").getAsInt();
                reqs.add(new RaidRequirement(rk, target, count));
            }
            String story = o.has("story") && !o.get("story").isJsonNull() ? o.get("story").getAsString() : "";
            boolean epicGear = o.has("epicGear") && !o.get("epicGear").isJsonNull() && o.get("epicGear").getAsBoolean();
            boolean hostileGolems = o.has("hostileGolems") && !o.get("hostileGolems").isJsonNull()
                    && o.get("hostileGolems").getAsBoolean();
            // D-135：这一局属于哪个「界」（world_rule_keys.json 的能力 id），能力核心槽空着时按它兜底解锁
            String worldRule = o.has("worldRule") && !o.get("worldRule").isJsonNull() ? o.get("worldRule").getAsString() : "";
            // D-161：hidden 条目不进终端左栏（临时副本用），只剩 /dungeon test 能进
            boolean hidden = o.has("hidden") && !o.get("hidden").isJsonNull() && o.get("hidden").getAsBoolean();
            // 霓虹界副本：副本维度里关掉原版自然刷怪（noVanillaMobs）
            boolean noVanillaMobs = o.has("noVanillaMobs") && !o.get("noVanillaMobs").isJsonNull()
                    && o.get("noVanillaMobs").getAsBoolean();
            // 霓虹界副本：维度地形背景用 CityWorld 赛博城市生成器（显式字段优先，缺省按 id 前缀 cyber_ 判定）
            boolean cityBackground = o.has("cityBackground") && !o.get("cityBackground").isJsonNull()
                    ? o.get("cityBackground").getAsBoolean()
                    : id.startsWith("cyber_");
            out.add(new RaidSpec(id, RaidSpec.key(structure), duration, margin, difficulty,
                    entryTime, holdTime, List.copyOf(reqs), kind, intOf(o, "extraGolems", 0), hostileGolems, story,
                    epicGear, worldRule, hidden, noVanillaMobs, cityBackground,
                    o.has("spawnerMob") && !o.get("spawnerMob").isJsonNull()
                            ? o.get("spawnerMob").getAsString() : "",
                    intOf(o, "spawnerCount", 0),
                    // D-241：无结构副本（天境采集）——不 locate 结构、撤离靠跳下空岛
                    o.has("wild") && !o.get("wild").isJsonNull() && o.get("wild").getAsBoolean()));
        }
        return out;
    }

    private static int intOf(JsonObject o, String field, int def) {
        return o.has(field) && !o.get(field).isJsonNull() ? o.get(field).getAsInt() : def;
    }

    private static byte[] readAll(InputStream in) throws IOException {
        try (in) {
            return in.readAllBytes();
        }
    }
}
