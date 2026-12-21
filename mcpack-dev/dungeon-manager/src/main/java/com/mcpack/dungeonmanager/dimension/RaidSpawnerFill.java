package com.mcpack.dungeonmanager.dimension;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import com.mcpack.dungeonmanager.DungeonManager;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;

/**
 * D-222 刷怪笼填充：结构里摆好了位置、却没填怪的刷怪笼（MVS 那类包常见），
 * 进本时按副本主题把 {@code spawnerMob} 填进去；空笼不够 {@code spawnerExtra} 就在结构内部补放几个。
 *
 * <p>位置仍是结构作者设计的（填笼），补放只落在「脚下实心 + 上方两格空气 + 不在撤离舱保护区」
 * 的格子上，优先挑看不到天空的室内格（白天露天刷出来的僵尸骷髅会晒死）。
 * 不改 mod 自己的文件——跟「运行时往结构里放箱子」是同一套口径。</p>
 *
 * <p>准备期维度里没有玩家 ticket，写进去的方块区块一卸载就没了，所以改过的区块强制加载到进本
 * （{@link RaidPreparation#enter} 里 {@link #release} 放开）。</p>
 */
public final class RaidSpawnerFill {

    /** 准备期强制加载的区块（按维度登记，进本 / 拆维时放开）。 */
    private static final Map<ResourceKey<Level>, List<Long>> FORCED = new ConcurrentHashMap<>();

    /** 补放笼子的随机采样上限（取不到够了就少放几个，不硬凑）。 */
    private static final int MAX_EXTRA_ATTEMPTS = 900;

    private RaidSpawnerFill() {
    }

    public static void apply(ServerLevel level, RaidPlacement.Result placement,
            ResourceKey<Structure> target, RaidSpec spec) {
        if (spec == null || spec.spawnerMob() == null || spec.spawnerMob().isBlank()) {
            return;
        }
        String sid = target == null ? "?" : target.location().toString();
        if (placement == null || !placement.found() || placement.box() == null) {
            DungeonManager.LOGGER.info("[dungeonmanager] spawner fill: skipped {} (no structure bbox)", sid);
            return;
        }
        EntityType<?> type;
        try {
            type = BuiltInRegistries.ENTITY_TYPE
                    .getOptional(ResourceLocation.parse(spec.spawnerMob())).orElse(null);
        } catch (RuntimeException e) {
            type = null;
        }
        if (type == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] spawner fill: unknown mob {} for {}",
                    spec.spawnerMob(), sid);
            return;
        }

        BoundingBox box = placement.box();
        long t0 = System.nanoTime();
        int[] seen = new int[1];
        String[] firstTag = new String[1];
        List<BlockPos> empty = scanEmptySpawners(level, box, seen, firstTag);
        int want = spec.spawnerCount();
        // 作者自己填好怪的笼子也算数：望海塔自带 14 个溺者笼，不该再往里塞
        int existing = Math.max(0, seen[0] - empty.size());
        Collections.shuffle(empty, new Random(level.getRandom().nextLong()));
        int filled = 0;
        for (BlockPos pos : empty) {
            if (want > 0 && existing + filled >= want) {
                break;
            }
            if (fill(level, pos, type)) {
                filled++;
            }
        }
        int placed = 0;
        if (want > 0 && existing + filled < want) {
            placed = placeExtra(level, box, placement.structurePos(), type, want - existing - filled);
        }
        DungeonManager.LOGGER.info(
                "[dungeonmanager] spawner fill: {} -> scanned {} spawner block(s); filled {}, placed {} ({} ms, {}x {}), center {}, box [{}]",
                sid, seen[0], filled, placed, (System.nanoTime() - t0) / 1_000_000L,
                filled + placed, BuiltInRegistries.ENTITY_TYPE.getKey(type),
                placement.structurePos().toShortString(), box);
        if (firstTag[0] != null) {
            DungeonManager.LOGGER.info("[dungeonmanager] spawner fill: first cage nbt = {}", firstTag[0]);
        }
    }

    // ---- 扫结构 bbox 里的空笼 ----

    private static List<BlockPos> scanEmptySpawners(ServerLevel level, BoundingBox box,
            int[] seenOut, String[] firstTag) {
        List<BlockPos> out = new ArrayList<>();
        int yMin = Math.max(level.getMinBuildHeight(), box.minY());
        int yMax = Math.min(level.getMaxBuildHeight() - 1, box.maxY());
        for (int cx = box.minX() >> 4; cx <= box.maxX() >> 4; cx++) {
            for (int cz = box.minZ() >> 4; cz <= box.maxZ() >> 4; cz++) {
                // 结构分块生成：没生成的区块在这里按种子补出来，否则扫不到它的方块
                LevelChunk chunk = level.getChunk(cx, cz);
                LevelChunkSection[] sections = chunk.getSections();
                for (int si = 0; si < sections.length; si++) {
                    LevelChunkSection section = sections[si];
                    if (section == null || section.hasOnlyAir()
                            || !section.getStates().maybeHas(s -> s.is(Blocks.SPAWNER))) {
                        continue;
                    }
                    int baseY = chunk.getSectionYFromSectionIndex(si) << 4;
                    for (int ly = 0; ly < 16; ly++) {
                        int y = baseY + ly;
                        if (y < yMin || y > yMax) {
                            continue;
                        }
                        for (int lx = 0; lx < 16; lx++) {
                            for (int lz = 0; lz < 16; lz++) {
                                BlockState state = section.getBlockState(lx, ly, lz);
                                if (!state.is(Blocks.SPAWNER)) {
                                    continue;
                                }
                                seenOut[0]++;
                                int x = (cx << 4) + lx;
                                int z = (cz << 4) + lz;
                                if (x < box.minX() || x > box.maxX()
                                        || z < box.minZ() || z > box.maxZ()) {
                                    continue;
                                }
                                BlockPos pos = new BlockPos(x, y, z);
                                if (RaidPod.isProtected(level.dimension(), pos)) {
                                    continue;
                                }
                                if (!(level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner)) {
                                    continue;
                                }
                                if (firstTag[0] == null) {
                                    firstTag[0] = spawner.getSpawner().save(new CompoundTag()).toString();
                                }
                                if (!isEmpty(spawner)) {
                                    continue;  // 作者填好怪的笼子不动，只统计数
                                }
                                out.add(pos);
                            }
                        }
                    }
                }
            }
        }
        return out;
    }

    /** 笼子里没有指定实体（MVS 那种 {@code SpawnData:{entity:{}}} 或者干脆没 SpawnData）。 */
    private static boolean isEmpty(SpawnerBlockEntity spawner) {
        CompoundTag tag = spawner.getSpawner().save(new CompoundTag());
        if (!tag.contains("SpawnData")) {
            return true;
        }
        CompoundTag data = tag.getCompound("SpawnData");
        if (data.contains("entity")) {
            return data.getCompound("entity").isEmpty();
        }
        return data.isEmpty();
    }

    private static boolean fill(ServerLevel level, BlockPos pos, EntityType<?> type) {
        if (!(level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner)) {
            return false;
        }
        writeMob(level, pos, spawner, type);
        BlockState state = level.getBlockState(pos);
        level.sendBlockUpdated(pos, state, state, 3);
        forceChunk(level, pos.getX() >> 4, pos.getZ() >> 4);
        DungeonManager.LOGGER.info("[dungeonmanager] spawner fill: wrote {} at {}",
                BuiltInRegistries.ENTITY_TYPE.getKey(type), pos.toShortString());
        return true;
    }

    /**
     * 把笼子写成「只刷这一种怪、节奏放慢」：每次 1 只、附近最多 3 只、20~60 秒一次。
     * 作者留的笼子原参数是每次 4 只 / 附近 6 只 / 10~40 秒 —— 群体副本里十几个笼一起开会压死前期玩家。
     * 用自造 NBT 走 {@code BaseSpawner.load} 一次覆盖，其余字段（SpawnRange 等）保留原版默认。
     */
    private static void writeMob(ServerLevel level, BlockPos pos, SpawnerBlockEntity spawner, EntityType<?> type) {
        CompoundTag tag = new CompoundTag();
        CompoundTag entity = new CompoundTag();
        entity.putString("id", BuiltInRegistries.ENTITY_TYPE.getKey(type).toString());
        CompoundTag spawnData = new CompoundTag();
        spawnData.put("entity", entity);
        tag.put("SpawnData", spawnData);
        tag.putShort("SpawnCount", (short) 1);
        tag.putShort("MaxNearbyEntities", (short) 3);
        tag.putShort("RequiredPlayerRange", (short) 16);
        tag.putShort("SpawnRange", (short) 4);
        tag.putShort("MinSpawnDelay", (short) 400);
        tag.putShort("MaxSpawnDelay", (short) 1200);
        spawner.getSpawner().load(level, pos, tag);
    }

    // ---- 空笼不够时在结构内部补放 ----

    private static int placeExtra(ServerLevel level, BoundingBox box, BlockPos center,
            EntityType<?> type, int need) {
        RandomSource random = level.getRandom();
        int yMin = Math.max(level.getMinBuildHeight() + 1, box.minY() + 1);
        int yMax = Math.min(level.getMaxBuildHeight() - 2, box.maxY() - 1);
        if (yMax <= yMin || box.maxX() <= box.minX() || box.maxZ() <= box.minZ()) {
            return 0;
        }
        List<BlockPos> openAir = new ArrayList<>();
        int placed = 0;
        int attempts = 0;
        while (placed < need && attempts < MAX_EXTRA_ATTEMPTS) {
            attempts++;
            // 前 2/3 的尝试圈在结构中心 6~22 格内：玩家从撤离舱进门走几步就该撞上，
            // 不是要绕完整座塔才碰得到；剩下 1/3 放开，凑不够再往结构边缘找
            boolean nearCenter = attempts <= MAX_EXTRA_ATTEMPTS * 2 / 3;
            int x;
            int z;
            if (nearCenter) {
                double angle = random.nextDouble() * Math.PI * 2.0D;
                double radius = 6.0D + random.nextDouble() * 16.0D;
                x = center.getX() + (int) Math.round(Math.cos(angle) * radius);
                z = center.getZ() + (int) Math.round(Math.sin(angle) * radius);
                if (x < box.minX() || x > box.maxX() || z < box.minZ() || z > box.maxZ()) {
                    continue;
                }
            } else {
                x = box.minX() + random.nextInt(box.maxX() - box.minX() + 1);
                z = box.minZ() + random.nextInt(box.maxZ() - box.minZ() + 1);
            }
            int y = yMin + random.nextInt(yMax - yMin);
            BlockPos pos = new BlockPos(x, y, z);
            if (!standable(level, pos) || RaidPod.isProtected(level.dimension(), pos)) {
                continue;
            }
            // 优先室内（看不到天空），白天刷出来的僵尸骷髅不会晒死
            if (!level.canSeeSky(pos)) {
                if (spawnHere(level, pos, type)) {
                    placed++;
                }
            } else {
                openAir.add(pos);
            }
        }
        for (BlockPos pos : openAir) {
            if (placed >= need) {
                break;
            }
            if (spawnHere(level, pos, type)) {
                placed++;
            }
        }
        return placed;
    }

    /** 脚下一格实心、本位与上方两格是空气。 */
    private static boolean standable(ServerLevel level, BlockPos pos) {
        BlockState here = level.getBlockState(pos);
        BlockState above = level.getBlockState(pos.above());
        BlockState below = level.getBlockState(pos.below());
        if (!here.isAir() || !above.isAir()) {
            return false;
        }
        return !below.isAir() && !below.getFluidState().isSource()
                && below.getFluidState().isEmpty();
    }

    private static boolean spawnHere(ServerLevel level, BlockPos pos, EntityType<?> type) {
        level.setBlockAndUpdate(pos, Blocks.SPAWNER.defaultBlockState());
        if (!(level.getBlockEntity(pos) instanceof SpawnerBlockEntity spawner)) {
            return false;
        }
        writeMob(level, pos, spawner, type);
        BlockState state = level.getBlockState(pos);
        level.sendBlockUpdated(pos, state, state, 3);
        forceChunk(level, pos.getX() >> 4, pos.getZ() >> 4);
        DungeonManager.LOGGER.info("[dungeonmanager] spawner fill: placed {} at {}",
                BuiltInRegistries.ENTITY_TYPE.getKey(type), pos.toShortString());
        return true;
    }

    // ---- 强制加载管理 ----

    private static void forceChunk(ServerLevel level, int cx, int cz) {
        List<Long> list = FORCED.computeIfAbsent(level.dimension(), k -> new ArrayList<>());
        long key = packChunk(cx, cz);
        if (!list.contains(key)) {
            list.add(key);
            level.setChunkForced(cx, cz, true);
        }
    }

    /** 进本时放开准备期挂的强制加载（玩家自己的 ticket 已接上）。 */
    public static void release(ServerLevel level) {
        List<Long> forced = FORCED.remove(level.dimension());
        if (forced == null || forced.isEmpty()) {
            return;
        }
        for (long key : forced) {
            level.setChunkForced(unpackX(key), unpackZ(key), false);
        }
        DungeonManager.LOGGER.info("[dungeonmanager] spawner fill: released {} forced chunk(s)",
                forced.size());
    }

    /** 维度被拆掉时清登记（区块跟着维度一起没了，不用再放开）。 */
    public static void forget(ResourceKey<Level> key) {
        FORCED.remove(key);
    }

    private static long packChunk(int cx, int cz) {
        return ((long) cx << 32) ^ (cz & 0xFFFFFFFFL);
    }

    private static int unpackX(long key) {
        return (int) (key >> 32);
    }

    private static int unpackZ(long key) {
        return (int) key;
    }
}
