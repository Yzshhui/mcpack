package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.dimension.TerrariaMixinContext;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * D-252：放行 Boss 自然生成两开关（eyeOfCthulhuNatureSpawning / deerclopsNatureSpawning）在泰拉瑞亚维度里的读取点。
 * 在 {@code TickEvents.levelTick$Post} 调用链里，维度上下文由 {@link MixinConfluenceDimContext} 维护。
 */
@Mixin(targets = "org.confluence.mod.common.data.spawner.BossDelaySpawner")
public abstract class MixinConfluenceBossSpawn {
    private static final String GET = "Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;get()Ljava/lang/Object;";

    @Redirect(method = "spawnEyeOfCthulhu(Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "INVOKE", target = GET, ordinal = 0), remap = false)
    private static Object dungeonmanager$eyeSpawn(ModConfigSpec.BooleanValue receiver) {
        return TerrariaMixinContext.isTerrariaNow() ? Boolean.TRUE : receiver.get();
    }

    @Redirect(method = "spawnDeerClops(Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "INVOKE", target = GET, ordinal = 0), remap = false)
    private static Object dungeonmanager$deerSpawn(ModConfigSpec.BooleanValue receiver) {
        return TerrariaMixinContext.isTerrariaNow() ? Boolean.TRUE : receiver.get();
    }
}
