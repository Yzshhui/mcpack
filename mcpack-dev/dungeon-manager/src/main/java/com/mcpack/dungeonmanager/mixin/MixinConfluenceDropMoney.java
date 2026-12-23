package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import com.mcpack.dungeonmanager.dimension.TerrariaMixinContext;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * D-252：放行 playerDropsMoney 在泰拉瑞亚维度里的读取点。{@code PlayerUtils.dropMoney} 不在 levelTick$Post
 * 链里（走实体死亡事件），本 mixin 自己在方法入口设/清维度上下文，再让 {@code @Redirect} 读它。
 */
@Mixin(targets = "org.confluence.mod.util.PlayerUtils")
public abstract class MixinConfluenceDropMoney {
    @Redirect(method = "dropMoney(Lnet/minecraft/world/entity/player/Player;)V",
            at = @At(value = "INVOKE", target = "Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;get()Ljava/lang/Object;", ordinal = 0),
            remap = false)
    private static Object dungeonmanager$dropMoney(ModConfigSpec.BooleanValue receiver) {
        return TerrariaMixinContext.isTerrariaNow() ? Boolean.TRUE : receiver.get();
    }

    @Inject(remap = false, method = "dropMoney(Lnet/minecraft/world/entity/player/Player;)V", at = @At("HEAD"))
    private static void dungeonmanager$enterDrop(Player player, CallbackInfo ci) {
        TerrariaMixinContext.setTerraria(player != null && player.level() != null
                && RaidContentGuard.isTerrariaDimension(player.level().dimension()));
    }

    @Inject(remap = false, method = "dropMoney(Lnet/minecraft/world/entity/player/Player;)V", at = @At("RETURN"))
    private static void dungeonmanager$exitDrop(CallbackInfo ci) {
        TerrariaMixinContext.clear();
    }
}
