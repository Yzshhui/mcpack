package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * D-252：放行 blizzardAmbience 在泰拉瑞亚维度里的客户端读取点。
 *
 * <p>读点在 {@code org.confluence.mod.client.handler.BlizzardAmbienceHandler.tick(LocalPlayer)}：
 * offset 0 读 {@code ModClientConfigs.BLIZZARD_AMBIENCE}（{@code BooleanValue.isFalse()}，
 * true = 关 → reset + return；false = 开 → 继续放风雪环境音）。</p>
 *
 * <p>泰拉维度里 {@code isFalse()} 返 false = 放行。主世界/其它维度照旧。</p>
 *
 * <p>目标类来自汇流 jar，{@code targets} 字符串 + {@code remap = false}。卸汇流时删 client 列表里这条。</p>
 */
@Mixin(targets = "org.confluence.mod.client.handler.BlizzardAmbienceHandler", remap = false)
public abstract class MixinConfluenceClientBlizzard {

    @Redirect(method = "tick(Lnet/minecraft/client/player/LocalPlayer;)V", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;isFalse()Z"), remap = false)
    private static boolean dungeonmanager$blizzardAmbience(ModConfigSpec.BooleanValue receiver) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level != null && RaidContentGuard.isTerrariaDimension(mc.level.dimension())) {
            return false;
        }
        return receiver.isFalse();
    }
}
