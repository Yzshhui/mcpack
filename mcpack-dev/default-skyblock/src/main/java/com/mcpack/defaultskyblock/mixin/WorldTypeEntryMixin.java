package com.mcpack.defaultskyblock.mixin;

import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 改世界类型的显示文字。
 *
 * 建世界屏「世界类型」那个按钮的文本来自 WorldTypeEntry.describePreset()，
 * 原本是 Component.translatable(generator.skyblockbuilder.skyblock) = 「空岛」。
 * 这里只把 skyblockbuilder:skyblock 这一项换成我们自己的 key，
 * 文本在 assets/defaultskyblock/lang/*.json 里，改字不用重新编译。
 *
 * 只改显示，不改存档里的 preset key。
 */
@Mixin(WorldCreationUiState.WorldTypeEntry.class)
public abstract class WorldTypeEntryMixin {
    private static final ResourceKey<WorldPreset> DEFAULT_SKYBLOCK_PRESET = ResourceKey.create(
            Registries.WORLD_PRESET,
            ResourceLocation.fromNamespaceAndPath("skyblockbuilder", "skyblock")
    );

    @Inject(method = "describePreset", at = @At("HEAD"), cancellable = true)
    private void defaultskyblock$renameSkyblockEntry(CallbackInfoReturnable<Component> cir) {
        WorldCreationUiState.WorldTypeEntry self = (WorldCreationUiState.WorldTypeEntry) (Object) this;
        Holder<WorldPreset> holder = self.preset();
        if (holder != null && holder.unwrapKey().map(key -> key.equals(DEFAULT_SKYBLOCK_PRESET)).orElse(false)) {
            cir.setReturnValue(Component.translatable("defaultskyblock.world_type"));
        }
    }
}
