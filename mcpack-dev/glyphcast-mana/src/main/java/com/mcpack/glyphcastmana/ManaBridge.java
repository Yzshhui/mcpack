package com.mcpack.glyphcastmana;

import com.unifiedmana.api.ManaSourceProvider;
import com.unifiedmana.api.ManaSnapshot;
import com.unifiedmana.api.UnifiedManaAPI;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Glue between Glyphcast (Drawn Magic) and Unified Mana.
 *
 * <p>Everything here is server-authoritative: the client only asks to pay for a new stroke; the
 * server decides whether the shared Unified Mana pool can afford it.</p>
 */
public final class ManaBridge {
    /** Unified Mana source id; also used as the "spent from" attribution on consumptions. */
    public static final ResourceLocation SOURCE_ID =
            ResourceLocation.fromNamespaceAndPath(GlyphcastMana.MODID, "glyphcast");

    private static final ManaSourceProvider PROVIDER = new ManaSourceProvider() {
        @Override
        public ResourceLocation id() {
            return SOURCE_ID;
        }

        @Override
        public boolean isAvailable() {
            return true;
        }

        @Override
        public double getCapacityUmp(ServerPlayer player) {
            return Math.max(0.0, GlyphcastManaConfig.MAX_MANA.get());
        }

        @Override
        public double getInitialManaUmp(ServerPlayer player) {
            return getCapacityUmp(player);
        }

        @Override
        public double getRegenerationPerSecondUmp(ServerPlayer player) {
            return Math.max(0.0, GlyphcastManaConfig.REGEN_PER_SECOND.get());
        }
    };

    private ManaBridge() {
    }

    /** Called once during common setup to publish our mana source to Unified Mana. */
    public static void registerSource() {
        UnifiedManaAPI.registerSource(PROVIDER);
        GlyphcastMana.LOGGER.info("registered Unified Mana source {} (capacity={}, regen={}/s)",
                SOURCE_ID,
                GlyphcastManaConfig.MAX_MANA.get(),
                GlyphcastManaConfig.REGEN_PER_SECOND.get());
    }

    /**
     * Charges the mana cost of a spell. Returns {@code false} (and tells the player) when the pool
     * cannot cover it; the caller must then cancel the cast.
     */
    public static boolean chargeCast(ServerPlayer player, com.glyphcast.spell.Spell spell) {
        double cost = GlyphcastManaConfig.castCost(spell.id());
        if (cost <= 0.0) {
            return true;
        }
        if (UnifiedManaAPI.tryConsume(player, cost, SOURCE_ID)) {
            return true;
        }
        double have = currentUmp(player);
        player.displayClientMessage(
                Component.translatable("message.glyphcastmana.not_enough_mana", fmt(cost), fmt(have))
                        .withStyle(ChatFormatting.RED),
                true);
        return false;
    }

    /** 能力 id：对应 dungeon-manager 的 data/dungeonmanager/world_rule_keys.json 里的 key。 */
    public static final String ABILITY_ID = "glyphcast";

    /** 世界规则之钥门（D-129）：统一由 dungeon-manager 的 ability_core 槽判定，这里只问一句布尔。 */
    public static boolean gateAllows(ServerPlayer player) {
        return !GlyphcastManaConfig.REQUIRE_WORLD_RULE_KEY.get()
                || com.mcpack.dungeonmanager.worldrule.AbilityCore.isActive(player, ABILITY_ID);
    }

    /**
     * Charges the cost of starting a new drawing stroke. When the pool cannot cover it, the client
     * is told to abort the current drawing.
     */
    public static void chargeStroke(ServerPlayer player) {
        double cost = GlyphcastManaConfig.STROKE_COST.get();
        if (cost <= 0.0 || !player.isAlive() || player.isSpectator()) {
            return;
        }
        if (!gateAllows(player)) {
            // Ability locked (no world-rule key worn): don't burn mana on strokes that can't cast.
            return;
        }
        if (UnifiedManaAPI.tryConsume(player, cost, SOURCE_ID)) {
            return;
        }
        double have = currentUmp(player);
        PacketDistributor.sendToPlayer(player, new com.mcpack.glyphcastmana.net.ManaDeniedPayload(cost, have));
    }

    private static double currentUmp(ServerPlayer player) {
        ManaSnapshot snapshot = UnifiedManaAPI.getSnapshot(player);
        return snapshot == null ? 0.0 : snapshot.currentUmp();
    }

    private static String fmt(double value) {
        if (Math.abs(value - Math.rint(value)) < 1.0e-6) {
            return Long.toString(Math.round(value));
        }
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
