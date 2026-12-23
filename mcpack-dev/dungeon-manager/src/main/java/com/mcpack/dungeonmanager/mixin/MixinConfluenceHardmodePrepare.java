package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * D-249：拦掉汇流的困难模式世界转换。
 *
 * <p>{@code ModUtils.prepareHardmode()} 会拉起 {@code HardmodeConvertor.start(server)}，那是按**主世界出生点**
 * 附近生成一圈柱子、把主世界方块整片换成神圣/腐化（约 90 秒后台任务）。长线副本里这一步不该打到主世界
 * （主世界是我们的空岛基地），泰拉瑞亚维度里也没有对应的转换目标 → 直接取消，阶段推进仍由
 * {@code KillBoard} 的 boss 击杀表走（见 D-248）。</p>
 */
@Mixin(targets = "org.confluence.mod.util.ModUtils")
public abstract class MixinConfluenceHardmodePrepare {

    @Unique
    private static boolean dungeonmanager$loggedSkip = false;

    @Inject(remap = false, method = "prepareHardmode()V", at = @At("HEAD"), cancellable = true)
    private static void dungeonmanager$skipHardmodeConversion(CallbackInfo ci) {
        if (RaidContentGuard.blocksHardmodeConversion()) {
            ci.cancel();
            if (!dungeonmanager$loggedSkip) {
                dungeonmanager$loggedSkip = true;
                DungeonManager.LOGGER.info(
                        "[dungeonmanager] blocked confluence hardmode world conversion (would rewrite overworld spawn area)");
            }
        }
    }
}
