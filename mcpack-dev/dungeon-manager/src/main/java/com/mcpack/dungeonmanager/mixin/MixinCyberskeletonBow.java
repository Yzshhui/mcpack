package com.mcpack.dungeonmanager.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 残骸义体（{@code createcybernetics:cyberskeleton}）去弓（补 D-180）：
 * {@code CyberskeletonEntity} 构造器 / {@code populateDefaultEquipmentSlots} 里写死 {@code forceBow()}
 * 给主手塞弓，且 {@code reassessWeaponGoal()} 覆写无条件重新加回
 * {@code CyberentityDynamicBowAttackGoal}——原版 {@code Skeleton.tick()} 每 tick 都会调
 * {@code reassessWeaponGoal()}，所以我们 join 时剥一次弓/删一次 goal 会被它立刻加回来，
 * 于是还在射箭。这里直接把这两个方法在 HEAD 取消：不给弓、不再挂弓 goal；
 * 近战 + 臂炮由 {@code RaidCyberMobs} 负责。
 */
@Mixin(remap = false, targets = "com.perigrine3.createcybernetics.entity.custom.CyberskeletonEntity")
public abstract class MixinCyberskeletonBow {

    @Inject(method = "forceBow", at = @At("HEAD"), cancellable = true)
    private void dungeonmanager$noForceBow(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "reassessWeaponGoal", at = @At("HEAD"), cancellable = true)
    private void dungeonmanager$noReassessBow(CallbackInfo ci) {
        ci.cancel();
    }
}
