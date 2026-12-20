package com.mcpack.dungeonmanager.mixin;

import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 写 {@code Mob.spawnType}（私有字段，没有公开 setter）。
 * 世界观隔离用：把非霓虹维度里原版僵尸 / 骷髅的 spawnType 改成 COMMAND，
 * 让 Cybernetics 的 VanillaMobReplacementHandler 放弃替换。
 */
@Mixin(Mob.class)
public interface MobSpawnTypeAccessor {

    @Accessor("spawnType")
    void dungeonmanager$setSpawnType(MobSpawnType type);
}
