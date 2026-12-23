package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.server.MinecraftServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * D-234/D-235：拦掉汇流的群系注入。
 *
 * <p>2026-12-22 探针实测：主世界被注入 10 个汇流群系（`{minecraft=44, confluence=10}`）、
 * 下界 2 个（`{minecraft=5, confluence=2}`），末地 0 个。注入走的是
 * {@code ConfluenceBiomeInjector.install(MinecraftServer)}（public static，给每个 LEVEL_STEM 挂
 * {@code BiomeSourceHandler}，它的 {@code MultiNoiseBiomeSourceMixin} 再改噪声采样）。
 * 现在还没有「泰拉瑞亚维度」，所以直接不装 handler —— 等泰拉瑞亚维度建出来再按维度放行。</p>
 *
 * <p>用 {@code targets} 字符串指它的类，避免我们编译期依赖汇流 jar；没装汇流时这条 mixin 只是
 * 打一行 warn，不影响启动。</p>
 */
@Mixin(targets = "org.confluence.mod.common.worldgen.biome.injector.ConfluenceBiomeInjector")
public abstract class MixinConfluenceBiomeInjector {

    @Inject(remap = false, method = "install(Lnet/minecraft/server/MinecraftServer;)V", at = @At("HEAD"), cancellable = true)
    private static void dungeonmanager$blockBiomeInjection(MinecraftServer server, CallbackInfo ci) {
        if (RaidContentGuard.blocksBiomeInjection()) {
            ci.cancel();
            DungeonManager.LOGGER.info(
                    "[dungeonmanager] blocked confluence biome injection (no Terraria dimension yet)");
        }
    }
}
