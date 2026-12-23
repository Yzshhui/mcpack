package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.TerrariaLevels;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * D-255：汇流把「主世界」写死在 {@code OverworldUtils.getLevel(server)} 里 —— 血月 / 哥布林军 /
 * 史莱姆雨 / 日食 / 流星雨 / 派对等事件的 {@code open()} 都用它拿 {@code level} 来刷怪，
 * {@code HardmodeConvertor.start} 也用它拿转换的维度。直接放行 tick 的话这些全发生在主世界（空岛）。
 *
 * <p>这里在 {@code getLevel} 开头判：泰拉瑞亚长线维度活着就返回它 —— 汇流的「世界」= 泰拉瑞亚那一维，
 * 主世界不再接汇流这套行为。</p>
 */
@Mixin(targets = "org.confluence.mod.util.OverworldUtils")
public abstract class MixinConfluenceOverworldLevel {

    @Inject(remap = false, method = "getLevel(Lnet/minecraft/server/MinecraftServer;)Lnet/minecraft/server/level/ServerLevel;",
            at = @At("HEAD"), cancellable = true)
    private static void dungeonmanager$terrariaLevel(MinecraftServer server, CallbackInfoReturnable<ServerLevel> cir) {
        ServerLevel terraria = TerrariaLevels.active(server);
        if (terraria != null) {
            DungeonManager.LOGGER.debug("[dungeonmanager] confluence overworld level -> terraria");
            cir.setReturnValue(terraria);
        }
    }
}
