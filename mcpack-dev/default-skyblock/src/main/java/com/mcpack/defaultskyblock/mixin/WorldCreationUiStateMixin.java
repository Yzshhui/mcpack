package com.mcpack.defaultskyblock.mixin;

import com.mcpack.defaultskyblock.DefaultSkyblock;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.levelgen.presets.WorldPreset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.OptionalLong;

/**
 * 把新建世界界面的默认世界类型从「默认」改成「Skyblock」。
 *
 * 原理：CreateWorldScreen.openFresh 构造 UiState 时传的是
 * Optional.of(WorldPresets.NORMAL) 且种子为 OptionalLong.empty()，
 * 而 WorldCreationUiState 在构造里把这个 preset 转成 worldType。
 * 构造结束后如果列表里有 skyblockbuilder:skyblock，就用 setWorldType 换掉它 ——
 * setWorldType 同时会 updateDimensions，所以地形和按钮显示是一致的。
 *
 * 只处理「新建世界」：种子为空的才是新世界；已有的世界重建
 * （createFromExisting）会带种子，跳过，不动它的维度。
 */
@Mixin(WorldCreationUiState.class)
public abstract class WorldCreationUiStateMixin {
    private static final ResourceKey<WorldPreset> DEFAULT_SKYBLOCK_PRESET = ResourceKey.create(
            Registries.WORLD_PRESET,
            ResourceLocation.fromNamespaceAndPath("skyblockbuilder", "skyblock")
    );

    @Inject(method = "<init>", at = @At("TAIL"))
    private void defaultskyblock$selectSkyblockByDefault(Path savesFolder,
                                                        WorldCreationContext settings,
                                                        Optional<ResourceKey<WorldPreset>> preset,
                                                        OptionalLong seed,
                                                        CallbackInfo ci) {
        if (seed.isPresent()) {
            return;
        }

        WorldCreationUiState self = (WorldCreationUiState) (Object) this;
        // 新建世界默认难度 = 困难（配 GameTabMixin 把难度选择器值列表砍成只剩 HARD，
        // 按钮初始就落在困难，cycle 也动不了；createLevelSettings 读到的也是 HARD）。
        self.setDifficulty(Difficulty.HARD);

        List<WorldCreationUiState.WorldTypeEntry> types = self.getNormalPresetList();
        for (WorldCreationUiState.WorldTypeEntry entry : types) {
            Holder<WorldPreset> holder = entry.preset();
            if (holder == null) {
                continue;
            }
            if (holder.unwrapKey().map(key -> key.equals(DEFAULT_SKYBLOCK_PRESET)).orElse(false)) {
                self.setWorldType(entry);
                DefaultSkyblock.LOGGER.info("[defaultskyblock] default world type = skyblockbuilder:skyblock (of {} options)", types.size());
                return;
            }
        }

        DefaultSkyblock.LOGGER.warn("[defaultskyblock] skyblockbuilder:skyblock missing from world type list ({} options), keeping vanilla default", types.size());
    }
}
