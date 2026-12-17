package com.mcpack.dungeonmanager.mixin;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.IRaidServerAccessor;

import com.mcpack.dungeonmanager.dimension.RaidDimensions;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.progress.ChunkProgressListener;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.level.storage.DerivedLevelData;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.WorldData;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * 运行时建/删维度。核心逻辑照 Brecher's Exploration Dimensions 的
 * MixinMinecraftServer（参见 mcpack-dev/research/brecher/）。
 */
@Mixin(MinecraftServer.class)
public abstract class MixinMinecraftServer implements IRaidServerAccessor {

    @Shadow
    @Final
    private Map<ResourceKey<Level>, ServerLevel> levels;

    @Shadow
    @Final
    protected LevelStorageAccess storageSource;

    @Shadow
    @Final
    private Executor executor;

    @Shadow
    @Final
    private WorldData worldData;

    @Unique
    private final Map<ResourceKey<Level>, ServerLevel> dungeonmanager$runtimeLevels = new ConcurrentHashMap<>();

    @Unique
    @Override
    public ServerLevel dungeonmanager$createRuntimeDimension(ResourceKey<Level> key, LevelStem stem, long seed) {
        MinecraftServer server = (MinecraftServer) (Object) this;
        if (this.levels.containsKey(key)) {
            return this.levels.get(key);
        }
        try {
            // 注意：不把 LevelStem 注册进 LEVEL_STEM 注册表。
            // 注册表条目会在保存 level.dat 时被 WorldGenSettings.encode → WorldDimensions
            // 重建一次，byId 里还留着旧条目就重复 key 崩服。ServerLevel 构造不需要注册表。
            // 只在删除时清理历史残留（level.dat 里带过来的旧条目）。
            ServerLevel overworld = server.overworld();
            ServerLevelData overworldData = ((IServerLevelDataAccessor) overworld).dungeonmanager$getServerLevelData();
            // D-106：副本用自己那份 levelData——时间各走各的（以前 DerivedLevelData 借主世界时间，
            // 基地睡觉会把副本也调到天亮、副本睡觉又不动天色）
            ServerLevelData levelData = new com.mcpack.dungeonmanager.dimension.RaidLevelData(overworldData);

            // 3) 造 ServerLevel（此时线程上下文里有新种子，RandomState 会换掉种子）
            ChunkProgressListener noop = new ChunkProgressListener() {
                @Override
                public void updateSpawnPos(ChunkPos chunkPos) {
                }

                @Override
                public void onStatusChange(ChunkPos chunkPos, ChunkStatus chunkStatus) {
                }

                @Override
                public void start() {
                }

                @Override
                public void stop() {
                }
            };
            ServerLevel newLevel = new ServerLevel(server, this.executor, this.storageSource, levelData, key, stem,
                    noop, false, seed, List.of(), true, null);

            // 4) 挂进 levels
            this.levels.put(key, newLevel);
            this.dungeonmanager$runtimeLevels.put(key, newLevel);
            // 关键：tickChildren 遍历的是 getWorldArray() 这个缓存数组，
            // 只有 markWorldsDirty() 会让缓存失效。不调用的话新维度永远不会被 tick，
            // 表现就是怪物不动、方块拆不掉、无敌帧不消。
            server.markWorldsDirty();
            // 跟原版 createLevels 一样补发 LevelEvent.Load：其它 mod（Distant Horizons 等）靠这个事件登记
            // 这个 ServerLevel。不发的话 DH 从没给运行时维度建过 DhServerLevel，它的 WeakReference 被 GC
            // 后 chunk 加载事件会拿 null 去 ConcurrentHashMap.get → 崩服（crash 2026-12-17 14:41）
            NeoForge.EVENT_BUS.post(new LevelEvent.Load(newLevel));
            DungeonManager.LOGGER.info("[dungeonmanager] registered runtime level {}", key.location());
            return newLevel;
        } catch (Exception e) {
            DungeonManager.LOGGER.error("[dungeonmanager] failed to build runtime level {}", key.location(), e);
            this.levels.remove(key);
            this.dungeonmanager$runtimeLevels.remove(key);
            return null;
        }
    }

    @Unique
    @Override
    public void dungeonmanager$removeRuntimeDimension(ResourceKey<Level> key) {
        // 兜底：level.dat 里残留的维度不在 runtimeLevels 里，也要能拆
        ServerLevel level = this.dungeonmanager$runtimeLevels.remove(key);
        if (level == null) {
            level = this.levels.get(key);
        }
        if (level == null) {
            return;
        }
        MinecraftServer server = (MinecraftServer) (Object) this;
        ServerLevel overworld = server.overworld();
        if (overworld != null) {
            // 先把人送回主世界，再拆维度
            for (var player : List.copyOf(level.players())) {
                try {
                    Vec3 spawn = Vec3.atCenterOf(overworld.getSharedSpawnPos());
                    player.changeDimension(new DimensionTransition(overworld, spawn, Vec3.ZERO, 0.0F, 0.0F,
                            DimensionTransition.PLAY_PORTAL_SOUND));
                    // D-105：被送回主世界后清掉客户端那层边界墙（/dungeon leave 等路径）
                    net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                            com.mcpack.dungeonmanager.net.RaidWallPayload.clear());
                } catch (Exception e) {
                    DungeonManager.LOGGER.error("[dungeonmanager] failed to evacuate player from {}", key.location(), e);
                }
            }
        }
        try {
            // 跟原版 stopServer 一样先发 LevelEvent.Unload 再 close：让 DH 等 mod 把登记好的运行时维度卸掉
            NeoForge.EVENT_BUS.post(new LevelEvent.Unload(level));
            // 不落盘（D-016）：直接关，不写 region
            level.close();
        } catch (Exception e) {
            DungeonManager.LOGGER.error("[dungeonmanager] failed to close level {}", key.location(), e);
        }
        this.levels.remove(key);
        server.markWorldsDirty();

        // 注册表里拔掉 LevelStem
        try {
            Registry<LevelStem> stemRegistry = server.registryAccess().registryOrThrow(Registries.LEVEL_STEM);
            ResourceKey<LevelStem> stemKey = ResourceKey.create(Registries.LEVEL_STEM, key.location());
            ((com.mcpack.dungeonmanager.dimension.IRaidRegistryAccessor) stemRegistry)
                    .dungeonmanager$removeRuntimeEntry(stemKey);
        } catch (Exception e) {
            DungeonManager.LOGGER.warn("[dungeonmanager] failed to clean registry for {}", key.location(), e);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] removed runtime level {} ", key.location());
    }

}
