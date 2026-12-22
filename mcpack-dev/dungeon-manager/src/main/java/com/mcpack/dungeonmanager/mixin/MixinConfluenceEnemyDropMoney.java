package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 「不带幸运币也掉汇流钱币」的根因：汇流的 `LivingEntityEvents` 在**任何**敌对生物死亡时（玩家击杀、
 * `doMobLoot` 开着、且不是它的召唤物）都会调 `ModUtils.enemyDropMoney(...)` 掉它的铜/银/金币 ——
 * 这条只要 config `enemyDropsMoney = true` 就全维度生效，跟「幸运币」饰品是两条独立路径。
 *
 * <p>用户口径：幸运币掉钱可以接受（那条走 `AccessoryItems.applyLuckyCoin`，本 mixin 不碰它），
 * 但「杀怪自动掉钱」是它的世界规则 → 只在泰拉瑞亚维度生效。这里在 `enemyDropMoney` 入口按维度拦。</p>
 */
@Mixin(targets = "org.confluence.mod.util.ModUtils")
public abstract class MixinConfluenceEnemyDropMoney {

    @Inject(
            method = "enemyDropMoney(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;)V",
            at = @At("HEAD"),
            cancellable = true,
            remap = false)
    private static void dungeonmanager$blockCoinDropOutsideTerraria(LivingEntity victim, ServerLevel level,
            DamageSource damageSource, CallbackInfo ci) {
        if (level == null || !RaidContentGuard.isTerrariaDimension(level.dimension())) {
            ci.cancel();
        }
    }
}
