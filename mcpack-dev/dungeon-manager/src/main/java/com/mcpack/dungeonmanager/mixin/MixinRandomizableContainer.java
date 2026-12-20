package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.dimension.RaidCoins;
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
        RandomizableContainer self = (RandomizableContainer) this;
        // D-106：只有真的带战利品表（第一次打开）才算新开箱；已经开过的不算
        if (self.getLootTable() == null) {
            return;
        }
        if (player instanceof ServerPlayer && self.getLevel() != null) {
            RaidStats.onBoxOpened(self.getLevel());
        }
    }

    /**
     * 概率硬币（D-092）：原版 loot 掷完后，再掷一次按难度的硬币，塞进容器空槽。
     * 只有服务端玩家打开、且在副本维度里（RaidCoins 里按 {@code specOf} 判）才生效。
     *
     * <p>D-106 修：注入点从 {@code @At("TAIL")} 改到 {@code LootTable.fill} 调用之后——这个方法只有一个
     * return，战利品表为空时（已经开过的木桶/箱子）提前跳到 return 也会经过 TAIL，硬币就会每开一次重掷一次。</p>
     */
    @Inject(method = "unpackLootTable",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/storage/loot/LootTable;fill(Lnet/minecraft/world/Container;Lnet/minecraft/world/level/storage/loot/LootParams;J)V",
                    shift = At.Shift.AFTER))
    private void dungeonmanager$injectCoins(Player player, CallbackInfo ci) {
        if (player instanceof ServerPlayer && ((RandomizableContainer) this).getLevel() != null) {
            RandomizableContainer self = (RandomizableContainer) this;
            RaidCoins.onContainerUnpacked(self.getLevel(), self);
        }
    }

    /**
     * 世界观隔离（2026-12-20）：非霓虹副本维度里开箱时清掉 {@code createcybernetics:*} 物品
     * （Cybernetics 的 global loot modifier 给原版箱子战利品表加义体部件）。
     * 放在 LootTable.fill 之后、硬币注入之后；硬币注入是另一个 inject，顺序不影响——
     * 硬币不是 createcybernetics 命名空间，不会被误删。
     */
    @Inject(method = "unpackLootTable",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/storage/loot/LootTable;fill(Lnet/minecraft/world/Container;Lnet/minecraft/world/level/storage/loot/LootParams;J)V",
                    shift = At.Shift.AFTER))
    private void dungeonmanager$stripCyberLoot(Player player, CallbackInfo ci) {
        RandomizableContainer self = (RandomizableContainer) this;
        com.mcpack.dungeonmanager.isolation.WorldIsolationEvents.cleanContainerLoot(self, self.getLevel());
    }
}
