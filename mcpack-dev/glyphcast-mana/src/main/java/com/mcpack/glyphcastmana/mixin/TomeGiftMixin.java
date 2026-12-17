package com.mcpack.glyphcastmana.mixin;

import com.glyphcast.item.TomeGift;
import com.mcpack.glyphcastmana.GlyphcastMana;
import com.mcpack.glyphcastmana.GlyphcastManaConfig;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Suppresses Glyphcast's automatic Spell Tome on a player's first login (config
 * {@code tome_gift.block_auto_gift}, default true). Glyphcast has no config switch for this and
 * hands the tome out from {@code TomeGift.onLogin}, so cancelling there is the whole fix.
 */
@Mixin(TomeGift.class)
public abstract class TomeGiftMixin {
    @Inject(method = "onLogin", at = @At("HEAD"), cancellable = true)
    private static void glyphcastmana$blockAutoGift(ServerPlayer player, CallbackInfo ci) {
        if (GlyphcastManaConfig.BLOCK_AUTO_TOME_GIFT.get()) {
            ci.cancel();
            GlyphcastMana.LOGGER.info("blocked the automatic Glyphcast spell tome gift for {}",
                    player.getName().getString());
        }
    }
}
