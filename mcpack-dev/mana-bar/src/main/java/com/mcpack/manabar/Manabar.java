package com.mcpack.manabar;

import com.mcpack.manabar.client.ClientManaHud;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Mcpack Mana Bar — a standalone, client-side replacement for Unified Mana's HUD bar.
 *
 * <p>It reads the synced Unified Mana pool (whoever contributes to it — Glyphcast, another magic
 * mod, or any addon) and draws a slim bar instead of Unified Mana's own. It knows nothing about
 * any specific magic mod, so several addons can share one bar. Set
 * {@code hud.replace_unified_bar = false} in {@code mcpackmanabar-client.toml} to restore Unified
 * Mana's own bar.</p>
 */
@Mod(Manabar.MODID)
public final class Manabar {
    public static final String MODID = "mcpackmanabar";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public Manabar(IEventBus modBus, ModContainer modContainer) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modContainer.registerConfig(ModConfig.Type.CLIENT, ManabarClientConfig.SPEC);
            modBus.addListener(ClientManaHud::onRegisterGuiLayers);
        }
    }
}
