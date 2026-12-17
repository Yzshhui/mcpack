package com.mcpack.glyphcastmana;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Common config ({@code config/glyphcastmana-common.toml}).
 *
 * <p>All costs are in Unified Mana Points (UMP).</p>
 */
public final class GlyphcastManaConfig {
    /** Every spell id Glyphcast 1.1.0 ships, in the order of its {@code Spell} enum. */
    private static final List<String> SPELL_IDS = List.of(
            "fireball", "lightning", "shield", "levitate", "blink", "freeze", "heal", "starfall",
            "gust", "wall", "shockwave", "tunnel", "grow", "light", "recall", "summon");

    private static final Map<String, Double> DEFAULT_CAST_COSTS = Map.ofEntries(
            Map.entry("fireball", 15.0),
            Map.entry("lightning", 20.0),
            Map.entry("shield", 12.0),
            Map.entry("levitate", 8.0),
            Map.entry("blink", 8.0),
            Map.entry("freeze", 12.0),
            Map.entry("heal", 15.0),
            Map.entry("starfall", 25.0),
            Map.entry("gust", 8.0),
            Map.entry("wall", 10.0),
            Map.entry("shockwave", 12.0),
            Map.entry("tunnel", 8.0),
            Map.entry("grow", 5.0),
            Map.entry("light", 4.0),
            Map.entry("recall", 20.0),
            Map.entry("summon", 20.0));

    public static final ModConfigSpec.DoubleValue MAX_MANA;
    public static final ModConfigSpec.DoubleValue REGEN_PER_SECOND;
    public static final ModConfigSpec.DoubleValue STROKE_COST;
    public static final ModConfigSpec.BooleanValue BLOCK_AUTO_TOME_GIFT;
    public static final ModConfigSpec.BooleanValue REQUIRE_WORLD_RULE_KEY;
    private static final Map<String, ModConfigSpec.DoubleValue> CAST_COSTS;
    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("The Unified Mana pool this mod contributes for Glyphcast (Drawn Magic).")
                .push("mana");
        MAX_MANA = builder
                .comment("Capacity this source adds to the shared Unified Mana pool, in UMP (0 = no pool).")
                .defineInRange("max_mana", 100.0, 0.0, 1_000_000.0);
        REGEN_PER_SECOND = builder
                .comment("Mana regenerated per second by this source, in UMP.")
                .defineInRange("regen_per_second", 2.0, 0.0, 100_000.0);
        builder.pop();

        builder.comment("Cost of drawing a glyph.")
                .push("drawing");
        STROKE_COST = builder
                .comment("Mana charged each time a new stroke starts (one key press = one stroke). 0 disables.")
                .defineInRange("stroke_cost", 2.0, 0.0, 100_000.0);
        builder.pop();

        builder.comment("Mana charged when a spell is cast successfully. 0 disables the cost for that spell.")
                .push("casting");
        Map<String, ModConfigSpec.DoubleValue> costs = new LinkedHashMap<>();
        for (String id : SPELL_IDS) {
            costs.put(id, builder
                    .comment("Mana cost of casting " + id + ".")
                    .defineInRange(id, DEFAULT_CAST_COSTS.getOrDefault(id, 0.0), 0.0, 100_000.0));
        }
        CAST_COSTS = Map.copyOf(costs);
        builder.pop();

        builder.comment("First-login Spell Tome gift shipped by Glyphcast.")
                .push("tome_gift");
        BLOCK_AUTO_TOME_GIFT = builder
                .comment("When true, the automatic Spell Tome given to each player on first login is suppressed.")
                .define("block_auto_gift", true);
        builder.pop();

        builder.comment("World-rule key gate: abilities are unlocked by dungeon-manager's ability_core Curios slot (world_rule_keys.json maps items to ability ids).")
                .push("gate");
        REQUIRE_WORLD_RULE_KEY = builder
                .comment("When true, Glyphcast spells only work while the ability_core slot holds Glyphcast's world-rule key (glyphcast:spell_tome).")
                .define("require_world_rule_key", true);
        builder.pop();

        SPEC = builder.build();
    }

    private GlyphcastManaConfig() {
    }

    /** Configured cast cost for a Glyphcast spell id; unknown ids cost nothing. */
    public static double castCost(String spellId) {
        ModConfigSpec.DoubleValue value = CAST_COSTS.get(spellId);
        return value == null ? 0.0 : Math.max(0.0, value.get());
    }
}
