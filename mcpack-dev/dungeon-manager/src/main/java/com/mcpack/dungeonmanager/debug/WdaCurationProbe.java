package com.mcpack.dungeonmanager.debug;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidDimensionFactory;
import com.mojang.datafixers.util.Pair;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.storage.LevelResource;

/**
 * 实验三：每个副本自带结构白名单。
 *
 * 两局分别只允许 monastery / plague_asylum，看
 * ① 这个 level 快照下来的 structure set 列表是不是被剪过
 * ② 不在白名单里的结构是不是 locate 立刻 not found
 */
public final class WdaCurationProbe {

    private WdaCurationProbe() {
    }

    public static void run(MinecraftServer server) {
        List<String> out = new ArrayList<>();
        try {
            runOne(server, "monastery", "dungeons_arise:monastery", out);
            runOne(server, "plague_asylum", "dungeons_arise:plague_asylum", out);
        } catch (Throwable t) {
            log(out, "EXCEPTION " + t);
            DungeonManager.LOGGER.error("[wda-curation] failed", t);
        }
        try {
            Path p = server.getWorldPath(LevelResource.ROOT).resolve("wda-curation.txt");
            Files.write(p, out);
            DungeonManager.LOGGER.info("[wda-curation] wrote {}", p.toAbsolutePath());
        } catch (IOException e) {
            DungeonManager.LOGGER.error("[wda-curation] write failed", e);
        }
    }

    private static void runOne(MinecraftServer server, String tag, String targetId, List<String> out) {
        ResourceKey<Structure> target = ResourceKey.create(Registries.STRUCTURE,
                ResourceLocation.parse(targetId));
        ServerLevel raid = RaidDimensionFactory.create(server, 20261213L, Set.of(target));
        if (raid == null) {
            log(out, tag + ": raid creation FAILED");
            return;
        }
        ChunkGeneratorStructureState state = raid.getChunkSource().getGeneratorState();
        List<Holder<StructureSet>> sets = state.possibleStructureSets();
        log(out, tag + ": possibleStructureSets = " + sets.size());
        for (Holder<StructureSet> h : sets) {
            StructureSet set = h.value();
            List<String> ids = new ArrayList<>();
            for (StructureSet.StructureSelectionEntry e : set.structures()) {
                ids.add(e.structure().unwrapKey().map(k -> k.location().toString()).orElse("?"));
            }
            log(out, "    set structures=" + ids + " placement=" + set.placement());
        }
        // 白名单外的结构应该立刻 not found
        for (String id : new String[] {"dungeons_arise:shiraz_palace", "dungeons_arise:bandit_towers"}) {
            var opt = server.registryAccess().registryOrThrow(Registries.STRUCTURE)
                    .getHolder(ResourceLocation.parse(id));
            if (opt.isEmpty()) {
                continue;
            }
            long t0 = System.nanoTime();
            Pair<BlockPos, Holder<Structure>> res = raid.getChunkSource().getGenerator()
                    .findNearestMapStructure(raid, HolderSet.direct(List.of(opt.get())), new BlockPos(0, 64, 0), 4, false);
            long ms = (System.nanoTime() - t0) / 1_000_000L;
            log(out, "    locate " + id + " -> " + (res == null || res.getFirst() == null ? "not found"
                    : res.getFirst().toShortString()) + " (" + ms + " ms)");
        }
        // 白名单里的结构应该找得到
        var targetHolder = server.registryAccess().registryOrThrow(Registries.STRUCTURE).getHolder(target);
        if (targetHolder.isPresent()) {
            long t0 = System.nanoTime();
            Pair<BlockPos, Holder<Structure>> res = raid.getChunkSource().getGenerator()
                    .findNearestMapStructure(raid, HolderSet.direct(List.of(targetHolder.get())),
                            new BlockPos(0, 64, 0), 6, false);
            long ms = (System.nanoTime() - t0) / 1_000_000L;
            log(out, "    locate " + targetId + " -> " + (res == null || res.getFirst() == null ? "not found"
                    : res.getFirst().toShortString()) + " (" + ms + " ms)");
        }
        // 扫原点周围 16x16 chunk（256x256 格），确认一个原版结构都没漏进来
        java.util.Map<String, Integer> counts = new java.util.LinkedHashMap<>();
        long ts = System.nanoTime();
        for (int i = -8; i < 8; i++) {
            for (int j = -8; j < 8; j++) {
                var ch = raid.getChunk(i, j, net.minecraft.world.level.chunk.status.ChunkStatus.STRUCTURE_STARTS, true);
                for (var e : ch.getAllStarts().entrySet()) {
                    if (e.getValue() == null || !e.getValue().isValid()) {
                        continue;
                    }
                    counts.merge(e.getKey().toString(), 1, Integer::sum);
                }
            }
        }
        log(out, "    256x256 box around origin: " + counts + " (" + (System.nanoTime() - ts) / 1_000_000L + " ms)");
        RaidDimensionFactory.remove(server, raid.dimension());
    }

    private static void log(List<String> out, String line) {
        out.add(line);
        DungeonManager.LOGGER.info("[wda-curation] {}", line);
    }
}
