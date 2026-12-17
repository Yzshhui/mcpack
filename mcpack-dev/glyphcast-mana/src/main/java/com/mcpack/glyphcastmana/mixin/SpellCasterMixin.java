package com.mcpack.glyphcastmana.mixin;

import com.glyphcast.GlyphConfig;
import com.glyphcast.spell.Spell;
import com.glyphcast.spell.SpellCaster;
import com.mcpack.glyphcastmana.ManaBridge;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Charges the Unified Mana pool for a Glyphcast cast.
 *
 * <p>Injected at the head of {@code SpellCaster.handleCast}: when the player cannot pay, the cast is
 * cancelled before any of its checks/effects run. To avoid charging for casts that Glyphcast itself
 * would silently drop, we mirror its early exits first (dead/spectator, cast cooldown, fizzle,
 * unknown spell, spell disabled in Glyphcast's own config).</p>
 */
@Mixin(SpellCaster.class)
public abstract class SpellCasterMixin {
    @Shadow
    @Final
    private static Map<UUID, Long> LAST_CAST;

    @Inject(method = "handleCast", at = @At("HEAD"), cancellable = true)
    private static void glyphcastmana$chargeMana(ServerPlayer player, int spellIndex, Vec3 look,
                                                 Vec3 hand, CallbackInfo ci) {
        if (player == null || !player.isAlive() || player.isSpectator()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        long now = level.getGameTime();
        Long last = LAST_CAST.get(player.getUUID());
        if (last != null) {
            long delta = now - last;
            if (delta >= 0L && delta < GlyphConfig.castCooldownTicks()) {
                // Still on Glyphcast's own cooldown: it will return without casting; charge nothing.
                return;
            }
        }
        if (spellIndex < 0) {
            // Fizzle (the drawn glyph matched no spell): Glyphcast just plays the fizzle.
            return;
        }
        Spell spell = Spell.byIndex(spellIndex);
        if (spell == null || !GlyphConfig.isEnabled(spell)) {
            // Unknown index or a spell disabled in Glyphcast's config: no cast happens, no charge.
            return;
        }
        if (!ManaBridge.gateAllows(player)) {
            // 世界规则之钥门（D-129）：能力核心槽里不是本世界的钥匙（或空着），服务端兜底取消；
            // 正常情况客户端输入门已经拦掉了，这句文案只是在改包 / 不同步时兜底。
            player.displayClientMessage(
                    Component.translatable("gui.dungeonmanager.ability_locked")
                            .withStyle(ChatFormatting.RED),
                    true);
            ci.cancel();
            return;
        }
        if (!ManaBridge.chargeCast(player, spell)) {
            ci.cancel();
        }
    }
}
