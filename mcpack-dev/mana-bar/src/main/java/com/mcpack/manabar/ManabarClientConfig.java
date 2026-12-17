package com.mcpack.manabar;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * Client config ({@code config/mcpackmanabar-client.toml}): the replacement mana bar.
 *
 * <p>When {@code hud.replace_unified_bar} is true, Unified Mana's own HUD layer is suppressed and
 * this mod draws a slim mana bar instead. Setting it to false restores Unified Mana's bar
 * untouched (and this mod draws nothing).</p>
 */
public final class ManabarClientConfig {
    public static final ModConfigSpec.BooleanValue REPLACE_UNIFIED_BAR;
    public static final ModConfigSpec.BooleanValue HIDE_WHEN_FULL;
    public static final ModConfigSpec.IntValue HIDE_WHEN_FULL_DELAY_SECONDS;
    public static final ModConfigSpec.BooleanValue SHOW_NUMERIC_VALUE;
    public static final ModConfigSpec.IntValue OFFSET_X;
    public static final ModConfigSpec.IntValue OFFSET_Y;
    public static final ModConfigSpec SPEC;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();

        builder.comment("Replacement mana bar drawn by this mod instead of Unified Mana's own bar.")
                .push("hud");
        REPLACE_UNIFIED_BAR = builder
                .comment("When true, Unified Mana's built-in mana bar is hidden and this mod's slim bar is shown instead. False restores Unified Mana's bar.")
                .define("replace_unified_bar", true);
        HIDE_WHEN_FULL = builder
                .comment("Hide the bar while the pool is full and unchanged.")
                .define("hide_when_full", true);
        HIDE_WHEN_FULL_DELAY_SECONDS = builder
                .comment("Seconds a full pool must stay unchanged before the bar hides (only with hide_when_full).")
                .defineInRange("hide_when_full_delay_seconds", 3, 0, 60);
        SHOW_NUMERIC_VALUE = builder
                .comment("Show 'current / max' to the right of the bar.")
                .define("show_numeric_value", true);
        OFFSET_X = builder
                .comment("Horizontal screen offset in pixels from the default centred position.")
                .defineInRange("offset_x", 0, -4000, 4000);
        OFFSET_Y = builder
                .comment("Vertical screen offset in pixels from the default position (above the status bars).")
                .defineInRange("offset_y", 0, -1000, 1000);
        builder.pop();

        SPEC = builder.build();
    }

    private ManabarClientConfig() {
    }
}
