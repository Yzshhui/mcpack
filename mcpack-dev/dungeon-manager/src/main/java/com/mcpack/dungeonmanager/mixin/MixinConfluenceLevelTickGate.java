package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * D-251：放行汇流服务端 tick 主闸门（工作清单核心发现，D-250）。
 *
 * <p>{@code TickEvents.levelTick$Post} 里有一句 {@code if (dimension != OverworldUtils.dimension()) return;}
 * （字节码 offset 62–69），过了它才跑克苏鲁之眼/小鹿、血月等事件、落星、陨石、风、NPC 回镇、困难模式补给。
 * 这里把那次比较的右值替换掉：主世界维度与泰拉瑞亚维度都返回「自己的维度」（比较相等 → 继续），
 * 其它维度返回一个不存在的键（比较不等 → 提前 return，照旧不跑）。</p>
 */
@Mixin(targets = "org.confluence.mod.common.event.game.TickEvents")
public abstract class MixinConfluenceLevelTickGate {

    private static final ResourceKey<Level> dungeonmanager$BLOCKED =
            ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION,
                    ResourceLocation.fromNamespaceAndPath("dungeonmanager", "tick_gate_blocked"));

    @Redirect(remap = false, method = "levelTick$Post(Lnet/neoforged/neoforge/event/tick/LevelTickEvent$Post;)V",
            at = @At(value = "INVOKE",
                    target = "Lorg/confluence/mod/util/OverworldUtils;dimension()Lnet/minecraft/resources/ResourceKey;"))
    private static ResourceKey<Level> dungeonmanager$gateDimension(LevelTickEvent.Post event) {
        ResourceKey<Level> dim = event.getLevel().dimension();
        if (Level.OVERWORLD.equals(dim) || RaidContentGuard.isTerrariaDimension(dim)) {
            DungeonManager.LOGGER.debug("[dungeonmanager] confluence tick gate open for {}", dim.location());
            return dim;
        }
        return dungeonmanager$BLOCKED;
    }
}
