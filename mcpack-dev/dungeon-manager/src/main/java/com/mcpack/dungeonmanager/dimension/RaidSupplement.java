package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;

/**
 * 霓虹界补刷：撤离条件里 {@code KILL} 的怪如果在结构里拼不出来或刷不够
 * （jigsaw 随机权重太低 / 结构里本来就没摆几只），进本时在结构外接盒内找空地补刷到
 * 「条件数量 + {@link #BUFFER}」只。
 *
 * <p>只处理非 {@code minecraft} 命名空间的实体（mod 怪）；原版怪的副本照旧靠自然刷怪。
 * 结构 NBT 里本来就有的实体不动，补刷是在它们之上再加。</p>
 */
public final class RaidSupplement {

    /** 补刷出来的怪的持久化标记：noVanillaMobs 的 EntityJoinLevel 兜底据此放行（保守，防命名空间变化误杀）。 */
    public static final String SUPPLEMENT_TAG = "dungeonmanager:raid_supplement";

    /** 多刷几只，防掉虚空 / 闷墙里 / 玩家没看见漏杀导致差一只卡关。 */
    private static final int BUFFER = 3;
    private static final int MAX_ATTEMPTS_PER_MOB = 80;

    private RaidSupplement() {
    }

    /** 返回这一局实际补刷了几只。 */
    public static int spawnFor(ServerLevel raid, RaidSpec spec, RaidPlacement.Result placement) {
        if (spec == null || placement == null || !placement.found() || spec.requirements().isEmpty()) {
            return 0;
        }
        if (spec.kind() == RaidSpec.DimensionKind.AETHER) {
            // 天境三座地牢的 boss 就在结构模板的实体里（gold boss_room.nbt 带 sun_spirit 等），
            // 不能按「数量 + 缓冲」再补几只 boss 出来（实测会补出 4 只滑行魔石）。
            return 0;
        }
        Structure structure = raid.registryAccess().registryOrThrow(Registries.STRUCTURE).get(spec.structure());
        if (structure == null) {
            return 0;
        }
        LevelChunk chunk = raid.getChunk(placement.structurePos().getX() >> 4, placement.structurePos().getZ() >> 4);
        StructureStart start = chunk.getAllStarts().get(structure);
        if (start == null || !start.isValid()) {
            DungeonManager.LOGGER.warn("[dungeonmanager] supplement: no valid start for {} at {}",
                    spec.structure().location(), placement.structurePos().toShortString());
            return 0;
        }
        BoundingBox box = start.getBoundingBox();
        int spawned = 0;
        for (RaidRequirement req : spec.requirements()) {
            if (req.kind() != RaidRequirement.Kind.KILL) {
                continue;
            }
            ResourceLocation id = req.targetId();
            if ("minecraft".equals(id.getNamespace())) {
                continue;
            }
            EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.getOptional(id).orElse(null);
            if (type == null) {
                DungeonManager.LOGGER.warn("[dungeonmanager] supplement: unknown entity {} in requirements of {}",
                        id, spec.id());
                continue;
            }
            int want = req.count() + BUFFER;
            int done = 0;
            // 霓虹界副本（地下/室内）补刷只在看不到天空的位置，避免刷到屋顶/地表；
            // 第三章 cyber_data_center 是地表城市街区（露天），不限制。
            boolean indoorOnly = spec.id() != null && spec.id().startsWith("cyber_")
                    && !"cyber_data_center".equals(spec.id());
            for (int i = 0; i < want; i++) {
                BlockPos pos = findSpot(raid, box, indoorOnly);
                if (pos == null) {
                    break;
                }
                Entity e = type.create(raid);
                if (e == null) {
                    break;
                }
                e.moveTo(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D, raid.random.nextFloat() * 360.0F, 0.0F);
                if (e instanceof Mob mob) {
                    mob.setPersistenceRequired();
                    mob.getPersistentData().putBoolean(SUPPLEMENT_TAG, true);
                    mob.finalizeSpawn(raid, raid.getCurrentDifficultyAt(pos), MobSpawnType.STRUCTURE, null);
                }
                if (raid.addFreshEntity(e)) {
                    done++;
                    spawned++;
                }
            }
            if (done < want) {
                DungeonManager.LOGGER.warn("[dungeonmanager] supplement: only placed {}/{} {} for {}",
                        done, want, id, spec.id());
            }
        }
        return spawned;
    }

    /** 在外接盒里随机找一块「脚下能站、头两格是空气」的地方。 */
    private static BlockPos findSpot(ServerLevel raid, BoundingBox box, boolean indoorOnly) {
        for (int attempt = 0; attempt < MAX_ATTEMPTS_PER_MOB; attempt++) {
            int x = box.minX() + raid.random.nextInt(Math.max(1, box.getXSpan()));
            int z = box.minZ() + raid.random.nextInt(Math.max(1, box.getZSpan()));
            for (int y = box.maxY() - 2; y >= box.minY() + 1; y--) {
                BlockPos pos = new BlockPos(x, y, z);
                BlockState at = raid.getBlockState(pos);
                if (!at.isAir()) {
                    continue;
                }
                if (!raid.getBlockState(pos.above()).isAir()) {
                    continue;
                }
                if (indoorOnly && raid.canSeeSky(pos)) {
                    continue;
                }
                BlockState below = raid.getBlockState(pos.below());
                if (!below.isFaceSturdy(raid, pos.below(), Direction.UP)) {
                    continue;
                }
                return pos;
            }
        }
        return null;
    }
}
