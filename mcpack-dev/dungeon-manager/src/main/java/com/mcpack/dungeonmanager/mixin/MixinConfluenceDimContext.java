package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * D-252：在 {@code TickEvents.levelTick$Post} 全程里挂一个「当前是不是泰拉瑞亚维度」的线程上下文，
 * 让第 1 步各 config 读取点的 {@code @Redirect} 知道要不要放行。主世界/别的维度里它是 false（照旧隔离）。
 *
 * <p>levelTick$Post 过了主闸门（{@link MixinConfluenceLevelTickGate}）后才会跑这一整条调用链
 * （克苏鲁之眼/小鹿、血月等事件、落星、陨石、风、NPC 回镇、困难模式补给），所以链上每个 config 读取点
 * 都在这个上下文里同步执行，能读到 TERRARIA_NOW。</p>
 */
@Mixin(targets = "org.confluence.mod.common.event.game.TickEvents")
public abstract class MixinConfluenceDimContext {
    static final ThreadLocal<Boolean> TERRARIA_NOW = new ThreadLocal<>();

    @Inject(method = "levelTick$Post(Lnet/neoforged/neoforge/event/tick/LevelTickEvent$Post;)V", at = @At("HEAD"))
    private static void dungeonmanager$enter(LevelTickEvent.Post e, CallbackInfo ci) {
        TERRARIA_NOW.set(RaidContentGuard.isTerrariaDimension(e.getLevel().dimension()));
    }

    @Inject(method = "levelTick$Post(Lnet/neoforged/neoforge/event/tick/LevelTickEvent$Post;)V", at = @At("RETURN"))
    private static void dungeonmanager$exit(LevelTickEvent.Post e, CallbackInfo ci) {
        TERRARIA_NOW.remove();
    }
}
