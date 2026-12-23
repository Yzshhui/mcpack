package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.dimension.TerrariaMixinContext;

import net.neoforged.neoforge.common.ModConfigSpec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * D-252：放行 NPC 城镇三个开关（doNPCSpawning / broadcastNpcMsg / npcAutoRespawn）在泰拉瑞亚维度里的读取点。
 * 这些方法在 {@code TickEvents.levelTick$Post} 调用链里，维度上下文由 {@link MixinConfluenceDimContext} 维护。
 */
@Mixin(targets = "org.confluence.mod.common.data.spawner.NPCSpawner")
public abstract class MixinConfluenceNPCSpawn {
    private static final String GET = "Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;get()Ljava/lang/Object;";

    @Redirect(method = "respawnNPC(Lnet/minecraft/server/level/ServerLevel;)V",
            at = @At(value = "INVOKE", target = GET, ordinal = 0), remap = false)
    private static Object dungeonmanager$npcSpawning(ModConfigSpec.BooleanValue receiver) {
        return TerrariaMixinContext.isTerrariaNow() ? Boolean.TRUE : receiver.get();
    }

    @Redirect(method = "broadcastMessageToRegion(Lnet/minecraft/world/level/Level;Lorg/confluence/mod/common/entity/npc/BaseNPC;Lnet/minecraft/network/chat/Component;)V",
            at = @At(value = "INVOKE", target = GET, ordinal = 0), remap = false)
    private static Object dungeonmanager$broadcastMsg(ModConfigSpec.BooleanValue receiver) {
        return TerrariaMixinContext.isTerrariaNow() ? Boolean.TRUE : receiver.get();
    }

    @Redirect(method = "canAutomaticallyReturn(Lorg/confluence/mod/common/data/spawner/NPCSpawner$Region;Lnet/minecraft/world/entity/EntityType;)Z",
            at = @At(value = "INVOKE", target = GET, ordinal = 0), remap = false)
    private static Object dungeonmanager$npcAutoRespawn(ModConfigSpec.BooleanValue receiver) {
        return TerrariaMixinContext.isTerrariaNow() ? Boolean.TRUE : receiver.get();
    }
}
