package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;

/**
 * D-261：进泰拉长线维度时把汇流的「向导」NPC 叫出来。
 *
 * <p>汇流自己的向导只在登录时出现（{@code PlayerEvents.loggedIn} → {@code NPCSpawner.trySpawnGuide}），
 * 而且那句里写死了 {@code serverLevel.dimension() == OverworldUtils.dimension()}（永远 {@code minecraft:overworld}）
 * —— 我们是传送到 {@code dungeonmanager:terraria} 的，登录事件也不在那一步触发，所以向导一直不出现。</p>
 *
 * <p>这里直接调它自己的 {@code NPCSpawner.INSTANCE.spawnAtPos(level, pos, GUIDE)}（用玩家脚下当落点，
 * 它会自己找安全位置、自己查「这个区域是不是已经有向导」），不造新 NPC、不改它的数据。
 * 调用期间挂上 {@link TerrariaMixinContext}（泰拉维度里的 NPC 开关按 D-252 强制放行）。</p>
 */
public final class TerrariaGuide {

    private static boolean warned;

    private TerrariaGuide() {
    }

    /** 在玩家旁边试放一只向导；已经在附近、找不到安全落点、没装汇流都返回 false。 */
    public static boolean trySpawn(ServerPlayer player) {
        if (player == null || !(player.level() instanceof ServerLevel level)) {
            return false;
        }
        if (!RaidDimensions.isTerrariaKey(level.dimension())) {
            return false;
        }
        boolean prev = TerrariaMixinContext.isTerrariaNow();
        TerrariaMixinContext.setTerraria(true);
        try {
            Class<?> spawnerClass = Class.forName("org.confluence.mod.common.data.spawner.NPCSpawner");
            Class<?> entitiesClass = Class.forName("org.confluence.mod.common.init.entity.NpcEntities");
            Object holder = entitiesClass.getField("GUIDE").get(null);
            EntityType<?> guide = (EntityType<?>) holder.getClass().getMethod("get").invoke(holder);
            Object spawner = spawnerClass.getField("INSTANCE").get(null);
            BlockPos pos = player.blockPosition();
            boolean ok = (Boolean) spawnerClass
                    .getMethod("spawnAtPos", ServerLevel.class, BlockPos.class, EntityType.class)
                    .invoke(spawner, level, pos, guide);
            if (ok) {
                DungeonManager.LOGGER.info("[dungeonmanager] terraria guide spawned near {} at {}",
                        player.getName().getString(), pos);
            } else {
                DungeonManager.LOGGER.info("[dungeonmanager] terraria guide not spawned for {} at {} "
                        + "(already nearby or no safe spot)", player.getName().getString(), pos);
            }
            return ok;
        } catch (ClassNotFoundException ignored) {
            return false;
        } catch (Throwable t) {
            if (!warned) {
                warned = true;
                DungeonManager.LOGGER.warn("[dungeonmanager] terraria guide spawn failed", t);
            }
            return false;
        } finally {
            if (prev) {
                TerrariaMixinContext.setTerraria(true);
            } else {
                TerrariaMixinContext.clear();
            }
        }
    }
}
