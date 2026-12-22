package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 汇流来世的合成配方只在泰拉瑞亚维度里成立（D-234 的维度闸口径）。
 *
 * <p>原版 {@code Recipe} / {@code RecipeManager} 没有任何维度条件，数据包也表达不了「仅某维度」，
 * 所以只能拦配方解析这一层：所有「摆好材料 → 找配方」的路径（工作台菜单、玩家 2×2、配方书一键摆放、
 * {@code ServerPlaceRecipe}）都过 {@link RecipeManager#getRecipeFor}，在这里把被隔离命名空间的配方
 * 当成不存在即可。</p>
 *
 * <p>拦在 RETURN：如果这一维不是泰拉瑞亚维度、而命中的配方 id 属于被隔离命名空间
 * （{@code confluence:*} / {@code terra_curio:*}，见 {@link RaidContentGuard#blocksNamespace}），
 * 就把结果改成空 → 结果位不亮、装不出东西、一键摆放也找不到配方。</p>
 *
 * <p>合成永远发生在玩家所在维度，所以 {@code level} 就是玩家这一维，不需要再拿玩家。</p>
 *
 * <p>代价：EMI / JEI 这类客户端配方浏览器是静态索引，这里拦不到，所以它们仍会列出这些配方条目 ——
 * 点进去能在主世界摆，只是合不出来。要在面板里也消失得另做客户端过滤（EMI 的隐藏 API），
 * 那是另一件事。</p>
 */
@Mixin(RecipeManager.class)
public abstract class MixinRecipeManagerConfluenceGate {

    /** {@code getRecipeFor(type, input, level, lastRecipe)} —— 菜单与配方书的主路径。 */
    @Inject(
            method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/item/crafting/RecipeHolder;)Ljava/util/Optional;",
            at = @At("RETURN"),
            cancellable = true)
    private void dungeonmanager$gateByLastRecipe(RecipeType<?> type, RecipeInput input, Level level,
            RecipeHolder<?> lastRecipe, CallbackInfoReturnable<Optional<RecipeHolder<?>>> cir) {
        if (level == null || RaidContentGuard.isTerrariaDimension(level.dimension())) {
            return;
        }
        Optional<RecipeHolder<?>> result = cir.getReturnValue();
        if (result == null || result.isEmpty()) {
            return;
        }
        RecipeHolder<?> holder = result.get();
        if (holder != null && holder.id() != null && RaidContentGuard.blocksNamespace(holder.id().getNamespace())) {
            cir.setReturnValue(Optional.empty());
        }
    }

    /** {@code getRecipeFor(type, input, level, id)} —— 按 id 直查（部分快速摆放路径走这条）。 */
    @Inject(
            method = "getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeType;Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/world/level/Level;Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;",
            at = @At("RETURN"),
            cancellable = true)
    private void dungeonmanager$gateById(RecipeType<?> type, RecipeInput input, Level level, ResourceLocation id,
            CallbackInfoReturnable<Optional<RecipeHolder<?>>> cir) {
        if (level == null || RaidContentGuard.isTerrariaDimension(level.dimension())) {
            return;
        }
        Optional<RecipeHolder<?>> result = cir.getReturnValue();
        if (result == null || result.isEmpty()) {
            return;
        }
        RecipeHolder<?> holder = result.get();
        if (holder != null && holder.id() != null && RaidContentGuard.blocksNamespace(holder.id().getNamespace())) {
            cir.setReturnValue(Optional.empty());
        }
    }
}
