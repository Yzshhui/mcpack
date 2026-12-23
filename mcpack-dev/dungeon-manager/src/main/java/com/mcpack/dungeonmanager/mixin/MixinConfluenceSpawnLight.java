package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import com.mcpack.dungeonmanager.dimension.TerrariaMixinContext;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * D-252：放行 spawnWithoutLight 在泰拉瑞亚维度里的读取点。{@code checkMonsterSpawnRules} 不在 levelTick$Post
 * 链里（走原版刷怪阶段），所以本 mixin 自己在方法入口设/清维度上下文，再让 {@code @Redirect} 读它。
 */
@Mixin(targets = "org.confluence.mod.common.entity.SpawnPlacementChecks")
public abstract class MixinConfluenceSpawnLight {
    @Redirect(method = "checkMonsterSpawnRules(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/entity/MobSpawnType;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)Z",
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;get()Ljava/lang/Object;", ordinal = 0),
            remap = false)
    private static Object dungeonmanager$spawnLight(ModConfigSpec.BooleanValue receiver) {
        return TerrariaMixinContext.isTerrariaNow() ? Boolean.TRUE : receiver.get();
    }

    @Inject(remap = false, method = "checkMonsterSpawnRules(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/entity/MobSpawnType;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)Z",
            at = @At("HEAD"))
    private static void dungeonmanager$enterSpawn(EntityType<? extends Mob> type, ServerLevelAccessor level,
            MobSpawnType spawnType, BlockPos pos, RandomSource rand, CallbackInfoReturnable<Boolean> cir) {
        TerrariaMixinContext.setTerraria(level != null && RaidContentGuard.isTerrariaDimension(level.getLevel().dimension()));
    }

    @Inject(remap = false, method = "checkMonsterSpawnRules(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/ServerLevelAccessor;Lnet/minecraft/world/entity/MobSpawnType;Lnet/minecraft/core/BlockPos;Lnet/minecraft/util/RandomSource;)Z",
            at = @At("RETURN"))
    private static void dungeonmanager$exitSpawn(CallbackInfoReturnable<Boolean> cir) {
        TerrariaMixinContext.clear();
    }
}
