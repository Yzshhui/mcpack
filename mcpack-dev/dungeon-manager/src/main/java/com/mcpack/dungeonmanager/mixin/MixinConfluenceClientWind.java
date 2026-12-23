package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * D-252：放行 showWindParticles + windSlantsRainClouds 在泰拉瑞亚维度里的客户端读取点。
 *
 * <p>读点全在 {@code org.confluence.mod.client.handler.WeatherHandler}：</p>
 * <ul>
 *   <li>{@code windBlocksPerTick()} / {@code cloudDriftApplies()} / {@code tickCloudDrift()}
 *       读 {@code WIND_SLANTS_RAIN_CLOUDS}（{@code BooleanValue.isFalse()}，泰拉维度返 false = 放行）</li>
 *   <li>{@code particleThreshold()} 读 {@code SHOW_WIND_PARTICLES}（{@code IntValue.getAsInt()}，
 *       泰拉维度返 100 = 粒子阈值 &gt; 0 = 放行）</li>
 * </ul>
 *
 * <p>客户端维度取 {@code Minecraft.getInstance().level.dimension()}。</p>
 *
 * <p>目标类来自汇流 jar，{@code targets} 字符串 + {@code remap = false}。卸汇流时删 client 列表里这条。</p>
 */
@Mixin(targets = "org.confluence.mod.client.handler.WeatherHandler", remap = false)
public abstract class MixinConfluenceClientWind {

    private static boolean dungeonmanager$isTerraria() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && RaidContentGuard.isTerrariaDimension(mc.level.dimension());
    }

    @Redirect(method = "windBlocksPerTick", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;isFalse()Z"), remap = false)
    private static boolean dungeonmanager$windSlantsBlocks(ModConfigSpec.BooleanValue receiver) {
        return dungeonmanager$isTerraria() ? false : receiver.isFalse();
    }

    @Redirect(method = "cloudDriftApplies", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;isFalse()Z"), remap = false)
    private static boolean dungeonmanager$windSlantsCloud(ModConfigSpec.BooleanValue receiver) {
        return dungeonmanager$isTerraria() ? false : receiver.isFalse();
    }

    @Redirect(method = "tickCloudDrift", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;isFalse()Z"), remap = false)
    private static boolean dungeonmanager$windSlantsTick(ModConfigSpec.BooleanValue receiver) {
        return dungeonmanager$isTerraria() ? false : receiver.isFalse();
    }

    @Redirect(method = "particleThreshold", at = @At(value = "INVOKE",
            target = "Lnet/neoforged/neoforge/common/ModConfigSpec$IntValue;getAsInt()I"), remap = false)
    private static int dungeonmanager$showWindParticles(ModConfigSpec.IntValue receiver) {
        return dungeonmanager$isTerraria() ? 100 : receiver.getAsInt();
    }
}
