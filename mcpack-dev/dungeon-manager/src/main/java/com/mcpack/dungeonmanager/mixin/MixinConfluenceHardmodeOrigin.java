package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.TerrariaLevels;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.storage.ServerLevelData;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * D-255：困难模式世界转换（{@code HardmodeConvertor.start}）的圆心取的是
 * {@code server.getWorldData().overworldData().getSpawnPos()} —— 主世界出生点。
 * 维度已被 {@code MixinConfluenceOverworldLevel} 换到泰拉瑞亚那一维（D-249 的一律拦已解除），
 * 圆心也要跟着换成泰拉瑞亚这一局的落点（搭舱位置），不然会去改维度里 (0,0) 那一圈。
 */
@Mixin(targets = "org.confluence.mod.common.data.saved.HardmodeConvertor")
public abstract class MixinConfluenceHardmodeOrigin {

    @Redirect(remap = false, method = "start(Lnet/minecraft/server/MinecraftServer;)V",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/storage/ServerLevelData;getSpawnPos()Lnet/minecraft/core/BlockPos;"))
    private static BlockPos dungeonmanager$terrariaOrigin(ServerLevelData data) {
        BlockPos terraria = TerrariaLevels.spawnPos(ServerLifecycleHooks.getCurrentServer());
        if (terraria != null) {
            DungeonManager.LOGGER.info("[dungeonmanager] hardmode conversion centered on terraria spawn {}",
                    terraria);
            return terraria;
        }
        return data.getSpawnPos();
    }
}
