package com.mcpack.glyphcastmana.mixin;

import com.google.gson.JsonElement;
import com.mcpack.glyphcastmana.GlyphcastMana;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.item.crafting.RecipeManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Removes Glyphcast's own Spell Tome recipe ({@code glyphcast:spell_tome} = book + lapis + glowstone
 * dust) while recipes load, so the tome can only come from a raid.
 *
 * <p>Hooked at the head of {@code RecipeManager.apply(Map, ResourceManager, ProfilerFiller)}: the
 * entry is dropped from the parsed JSON map before any recipe holder is built, so it is absent from
 * {@code byName}/{@code recipes}, never synced to clients (EMI/REI/JEI won't show it as craftable)
 * and {@code /reload} keeps it gone. Glyphcast's jar is untouched.</p>
 */
@Mixin(RecipeManager.class)
public abstract class RecipeManagerMixin {
    private static final ResourceLocation REMOVED_RECIPE =
            ResourceLocation.fromNamespaceAndPath("glyphcast", "spell_tome");

    @Inject(
            method = "apply(Ljava/util/Map;Lnet/minecraft/server/packs/resources/ResourceManager;Lnet/minecraft/util/profiling/ProfilerFiller;)V",
            at = @At("HEAD"))
    private void glyphcastmana$removeSpellTomeRecipe(Map<ResourceLocation, JsonElement> map,
                                                     ResourceManager resourceManager,
                                                     ProfilerFiller profiler,
                                                     CallbackInfo ci) {
        if (map.remove(REMOVED_RECIPE) != null) {
            GlyphcastMana.LOGGER.info("removed Glyphcast's own {} recipe (tome is raid-only)",
                    REMOVED_RECIPE);
        }
    }
}
