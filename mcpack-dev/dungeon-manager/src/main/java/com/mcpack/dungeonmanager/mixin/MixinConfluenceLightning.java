package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.dimension.TerrariaMixinContext;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * D-252：放行 terraStyleLightningBolt 在泰拉瑞亚维度里的两个读取点。
 *
 * <p>读点在汇流自家 {@code ServerLevelMixin} 的 {@code modifyFrequency(int)} 与
 * {@code skipVanilla(ServerLevel, Entity, Operation)} 里，都读
 * {@code ModCommonConfigs.TERRA_STYLE_LIGHTNING_BOLT}（{@code BooleanValue.get()}，offset 0）。</p>
 *
 * <p>两个方法都无 ServerLevel 入参给 modifyFrequency（{@code @ModifyArg} 注入），skipVanilla 有但
 * 回调签名要 {@code Operation} 类型而编译 classpath 没 mixinextras。改由
 * {@link MixinServerLevelTickLightning} 在 {@code ServerLevel.tickChunk} HEAD 统一设上下文——
 * {@code @ModifyArg}（modifyFrequency）和 {@code @WrapOperation}（skipVanilla）都在 tickChunk 内执行，
 * 上下文已就绪。</p>
 */
@Mixin(targets = "org.confluence.mod.mixin.server.level.ServerLevelMixin")
public abstract class MixinConfluenceLightning {

    @Redirect(method = "modifyFrequency(I)I",
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;get()Ljava/lang/Object;", ordinal = 0),
            remap = false)
    private static Object dungeonmanager$lightningFreq(ModConfigSpec.BooleanValue receiver) {
        return TerrariaMixinContext.isTerrariaNow() ? Boolean.TRUE : receiver.get();
    }

    @Redirect(method = "skipVanilla(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/Entity;Lcom/llamalad7/mixinextras/injector/wrapoperation/Operation;)Z",
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;get()Ljava/lang/Object;", ordinal = 0),
            remap = false)
    private static Object dungeonmanager$lightningSkip(ModConfigSpec.BooleanValue receiver) {
        return TerrariaMixinContext.isTerrariaNow() ? Boolean.TRUE : receiver.get();
    }
}
