package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.server.PlayerAdvancements;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 被隔离命名空间（汇流来世）的成就不在泰拉瑞亚维度以外授予（D-230）。
 *
 * <p>它有 1164 条 advancement，条件全挂在原版行为上（杀原版怪、拿原版方块、开原版箱子），
 * 主世界和别的副本里顺手就全解锁了，等于给玩家一整套泰拉瑞亚成就墙。
 * NeoForge 的 {@code AdvancementEvent.AdvancementEarnEvent} 是「已授予」之后才发，拦不住，
 * 所以直接掐 {@code PlayerAdvancements#award}（{@code revoke} 不拦，回滚要允许）。</p>
 */
@Mixin(PlayerAdvancements.class)
public abstract class MixinPlayerAdvancements {

    @Shadow
    @Final
    private ServerPlayer player;

    @Inject(method = "award(Lnet/minecraft/advancements/AdvancementHolder;Ljava/lang/String;)Z",
            at = @At("HEAD"), cancellable = true)
    private void dungeonmanager$blockIsolatedAdvancement(AdvancementHolder advancement, String criterionKey,
            CallbackInfoReturnable<Boolean> cir) {
        if (RaidContentGuard.blocksAdvancement(advancement.id(), player.level().dimension())) {
            cir.setReturnValue(false);
        }
    }
}
