package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 汇流的法力条（{@code TerraStyleManaHud}）只在泰拉瑞亚维度里画。
 *
 * <p>它是无条件每帧画的：{@code Layer#render} 只排除隐藏 GUI / 创造 / 观战，配置里
 * {@code [HUD.Mana]} 只有样式（LEGACY / OVERLAY）和偏移，没有关闭项、没有按维度项 ——
 * 所以主世界的饱食度上方永远挂着一条泰拉瑞亚蓝条。这里在 {@code render} 的 HEAD 直接取消，
 * 顺带把 OVERLAY 版那句 {@code gui.rightHeight += 10} 一起跳过，不会在主世界白占一行。</p>
 *
 * <p>只影响显示：法力值本身照旧在玩家身上（法术物品该扣还是扣，物品自带效果跟物品走）。</p>
 *
 * <p>目标类来自汇流 jar，{@code targets} 字符串 + {@code remap = false}，编译期不依赖它。
 * 卸掉汇流时要把本条从 {@code dungeonmanager.mixins.json} 的 {@code client} 列表里删掉。</p>
 */
@Mixin(targets = "org.confluence.mod.client.gui.hud.TerraStyleManaHud", remap = false)
public abstract class MixinConfluenceManaHudGate {

    @Unique
    private static boolean dungeonmanager$logged;

    @Inject(method = "render", at = @At("HEAD"), cancellable = true, remap = false)
    private void dungeonmanager$hideOutsideTerraria(GuiGraphics graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null && !RaidContentGuard.isTerrariaDimension(minecraft.level.dimension())) {
            ci.cancel();
            if (!dungeonmanager$logged) {
                dungeonmanager$logged = true;
                DungeonManager.LOGGER.info(
                        "[confluence-gate] hid confluence mana hud in {} (outside Terraria dimension)",
                        minecraft.level.dimension().location());
            }
        }
    }
}
