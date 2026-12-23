package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * D-258：把非泰拉瑞亚维度里的原版血量 / 饱食度图层「翻回来」。
 *
 * <p>汇流 {@code GameClientEvents.renderGuiOverlay$Pre} 在 {@code terraStyleHealth} / {@code terraStyleFood}
 * 为 true 时会把原版 {@code minecraft:player_health} / {@code minecraft:food_level} 图层取消掉，
 * 由它自己的 {@code TerraStyleHealthHud} / {@code TerraStyleFoodHud} 顶替（那两个替代层在非泰拉维度
 * 已被 {@code MixinConfluenceTerraHudGate} 取消）。所以：非泰拉维度里在原 handler 末尾把它刚设的
 * cancel 还原成 {@code false}，原版心 / 鸡腿照常画；泰拉维度里保持取消 → 走泰拉样式，图标就被替换了。</p>
 *
 * <p>只处理血量与饱食度两层；护甲（{@code terraStyleArmor} 原本就是全局开）不动，避免和
 * D-238 的现状打架。</p>
 */
@Mixin(targets = "org.confluence.mod.client.event.GameClientEvents", remap = false)
public abstract class MixinConfluenceHudUncancel {

    private static final ResourceLocation DUNGEONMANAGER$PLAYER_HEALTH =
            ResourceLocation.withDefaultNamespace("player_health");
    private static final ResourceLocation DUNGEONMANAGER$FOOD_LEVEL =
            ResourceLocation.withDefaultNamespace("food_level");

    @Inject(method = "renderGuiOverlay$Pre(Lnet/neoforged/neoforge/client/event/RenderGuiLayerEvent$Pre;)V",
            at = @At("TAIL"), remap = false)
    private static void dungeonmanager$restoreVanillaHudOutsideTerraria(RenderGuiLayerEvent.Pre event, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || RaidContentGuard.isTerrariaDimension(minecraft.level.dimension())) {
            return;
        }
        ResourceLocation name = event.getName();
        if (!DUNGEONMANAGER$PLAYER_HEALTH.equals(name) && !DUNGEONMANAGER$FOOD_LEVEL.equals(name)) {
            return;
        }
        ICancellableEvent cancellable = event;
        if (cancellable.isCanceled()) {
            cancellable.setCanceled(false);
        }
    }
}
