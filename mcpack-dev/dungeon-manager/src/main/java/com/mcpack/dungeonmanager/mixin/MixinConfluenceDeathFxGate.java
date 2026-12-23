package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * D-258：汇流的死亡特效（{@code DeathEffectHandler.onRendered}：喷血粒子 + 断肢 gore 动画）
 * 只在泰拉瑞亚维度里播。
 *
 * <p>2026-12-24 试玩反馈：「wda 副本中生物被击杀和被击中出现汇流的……死亡动画」。
 * {@code onRendered(LivingEntity)} 是 {@code GameClientEvents} 每帧对所有活着的实体调的单一收口点，
 * HEAD 处按 {@code living.level().dimension()} 取消即可（非泰拉维度不喷血、不生成断肢）。</p>
 *
 * <p>{@code targets} 字符串 + {@code remap = false}，编译期不依赖汇流 jar；卸汇流时记得删本条。</p>
 */
@Mixin(targets = "org.confluence.mod.client.handler.DeathEffectHandler", remap = false)
public abstract class MixinConfluenceDeathFxGate {

    @Inject(method = "onRendered(Lnet/minecraft/world/entity/LivingEntity;)V",
            at = @At("HEAD"), cancellable = true, remap = false)
    private static void dungeonmanager$hideDeathFxOutsideTerraria(LivingEntity living, CallbackInfo ci) {
        if (living == null) {
            return;
        }
        var level = living.level();
        if (level != null && !RaidContentGuard.isTerrariaDimension(level.dimension())) {
            ci.cancel();
        }
    }
}
