package com.mcpack.defaultskyblock.mixin;

import net.minecraft.world.Difficulty;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * 把「新建世界」界面的难度选择器值列表从 Difficulty.values()（4 个）
 * 砍成只剩 HARD（1 个）。
 *
 * 注入点：GameTab 构造器里
 *   CycleButton.builder(...)
 *       .withValues(Difficulty.values())      ← 这里
 *       ...
 * 用 @Redirect 直接把这唯一一次 Difficulty.values() 的返回值换成 {HARD}。
 * 结果：按钮仍显示「Hard」，但点一下也还是「Hard」，cycle 不动。
 *
 * 同时 WorldCreationUiStateMixin 在 <init> TAIL 把默认 difficulty 设成 HARD，
 * 保证 openFresh（新建世界）一进来就选 Hard，不依赖用户操作。
 */
@Mixin(targets = "net.minecraft.client.gui.screens.worldselection.CreateWorldScreen$GameTab")
public abstract class GameTabMixin {

    @Redirect(
        method = "<init>",
        at = @At(
            value = "INVOKE",
            target = "net/minecraft/world/Difficulty.values()[Lnet/minecraft/world/Difficulty;"
        )
    )
    private static Difficulty[] mcpack$hardOnly() {
        return new Difficulty[] { Difficulty.HARD };
    }
}
