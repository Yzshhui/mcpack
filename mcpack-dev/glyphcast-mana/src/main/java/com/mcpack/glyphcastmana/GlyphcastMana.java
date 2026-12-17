package com.mcpack.glyphcastmana;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Glyphcast Mana — Unified Mana bridge for Drawn Magic (Glyphcast).
 *
 * <p>Adds a Unified Mana source (capacity / regeneration) for Glyphcast players, charges the shared
 * Unified Mana pool when a glyph is drawn (per stroke) and when a spell is cast (per spell), and can
 * block Glyphcast's automatic Spell Tome gift on first login.</p>
 */
@Mod(GlyphcastMana.MODID)
public final class GlyphcastMana {
    public static final String MODID = "glyphcastmana";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public GlyphcastMana(IEventBus modBus, ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.COMMON, GlyphcastManaConfig.SPEC);
        if (net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) {
            modContainer.registerConfig(ModConfig.Type.CLIENT, GlyphcastManaClientConfig.SPEC);
            modBus.addListener(com.mcpack.glyphcastmana.client.ClientManaHud::onRegisterGuiLayers);
        }
        modBus.addListener(this::commonSetup);
        modBus.addListener(this::registerPayloads);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Registered here (not in the constructor) so the config is loaded before we read it.
        event.enqueueWork(ManaBridge::registerSource);
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToServer(
                com.mcpack.glyphcastmana.net.StrokeChargePayload.TYPE,
                com.mcpack.glyphcastmana.net.StrokeChargePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
                        ManaBridge.chargeStroke(player);
                    }
                }));
        registrar.playToClient(
                com.mcpack.glyphcastmana.net.ManaDeniedPayload.TYPE,
                com.mcpack.glyphcastmana.net.ManaDeniedPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.mcpack.glyphcastmana.client.ClientDrawingGuard.onDenied(payload)));
    }
}
