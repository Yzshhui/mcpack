package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.dimension.RaidStats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 实测记录（用户 2026-12-16 定）用：数开箱数。
 *
 * <p>{@code RandomizableContainer.unpackLootTable(Player)} 是每一个带战利品表的容器
 * （箱子 / 木桶 / 潜影盒…）第一次被打开、真正掷出掉落时都会走的那一个方法。
 * 在 HEAD 处记一笔：玩家在副本维度里开了一个战利品容器。</p>
 */
@Mixin(RandomizableContainer.class)
public interface MixinRandomizableContainer {

    @Inject(method = "unpackLootTable", at = @At("HEAD"))
    private void dungeonmanager$countLootContainer(Player player, CallbackInfo ci) {
        if (player instanceof ServerPlayer && ((RandomizableContainer) this).getLevel() != null) {
            RaidStats.onBoxOpened(((RandomizableContainer) this).getLevel());
        }
    }
}
