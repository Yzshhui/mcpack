package com.mcpack.dungeonmanager.debug;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidDimensionFactory;
import com.mojang.datafixers.util.Pair;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.LevelResource;

/**
 * 一次性实验：WDA 结构在「一次性副本维度」里到底生不生成、多远、多大、locate 多快。
 *
 * 开关：-Ddungeonmanager.probe=true（见 ServerEvents）。结果同时进日志和存档目录的 wda-probe.txt。
 */
public final class WdaProbe {

    private WdaProbe() {
    }

    public static void run(MinecraftServer server) {
        List<String> out = new ArrayList<>();
        try {
            Registry<Structure> reg = server.registryAccess().registryOrThrow(Registries.STRUCTURE);
            List<Holder.Reference<Structure>> wda = reg.holders()
                    .filter(h -> h.key().location().getNamespace().equals("dungeons_arise"))
                    .toList();
            out.add("registry structures under dungeons_arise: " + wda.size());

            ServerLevel overworld = server.overworld();
            if (overworld != null) {
                probe(overworld, wda, new BlockPos(0, 64, 0), 96, "overworld(default)", out);
            }

            ServerLevel raid = RaidDimensionFactory.create(server, 20261213L);
            if (raid == null) {
                out.add("raid dimension creation FAILED");
            } else {
                out.add("raid dimension = " + raid.dimension().location());
                probe(raid, wda, new BlockPos(0, 64, 0), 24, "raid(radius24chunk)", out);
                probe(raid, wda, new BlockPos(0, 64, 0), 8, "raid(radius8chunk)", out);
            }
        } catch (Throwable t) {
            out.add("EXCEPTION " + t);
            DungeonManager.LOGGER.error("[wda-probe] failed", t);
        }

        for (String line : out) {
            DungeonManager.LOGGER.info("[wda-probe] {}", line);
        }
        try {
            Path p = server.getWorldPath(LevelResource.ROOT).resolve("wda-probe.txt");
            Files.write(p, out);
            DungeonManager.LOGGER.info("[wda-probe] wrote {}", p.toAbsolutePath());
        } catch (IOException e) {
            DungeonManager.LOGGER.error("[wda-probe] write failed", e);
        }
    }

    private static void probe(ServerLevel level, List<Holder.Reference<Structure>> all, BlockPos center,
            int radiusChunks, String tag, List<String> out) {
        int found = 0;
        for (Holder.Reference<Structure> h : all) {
            String id = h.key().location().toString();
            long t0 = System.nanoTime();
            Pair<BlockPos, Holder<Structure>> res;
            try {
                res = level.getChunkSource().getGenerator().findNearestMapStructure(
                        level, HolderSet.direct(List.of(h)), center, radiusChunks, false);
            } catch (Throwable t) {
                out.add(String.format("%s | %-44s | EXCEPTION %s", tag, id, t));
                continue;
            }
            long ms = (System.nanoTime() - t0) / 1_000_000L;
            if (res == null || res.getFirst() == null) {
                out.add(String.format("%s | %-44s | not found (%d ms)", tag, id, ms));
                continue;
            }
            found++;
            BlockPos pos = res.getFirst();
            double dist = Math.sqrt(pos.distSqr(center));
            String size;
            try {
                size = bbox(level, pos, h.value());
            } catch (Throwable t) {
                size = "bbox-error " + t;
            }
            out.add(String.format("%s | %-44s | %s dist=%.0f bbox=%s (%d ms)",
                    tag, id, pos.toShortString(), dist, size, ms));
        }
        out.add(tag + ": found " + found + "/" + all.size());
    }

    private static String bbox(ServerLevel level, BlockPos pos, Structure structure) {
        LevelChunk chunk = level.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
        StructureStart start = chunk.getAllStarts().get(structure);
        if (start == null) {
            return "no-start-in-chunk";
        }
        if (!start.isValid()) {
            return "invalid-start";
        }
        BoundingBox bb = start.getBoundingBox();
        return String.format("%dx%dx%d(minX=%d,minZ=%d,pieces=%d)",
                bb.getXSpan(), bb.getYSpan(), bb.getZSpan(), bb.minX(), bb.minZ(), start.getPieces().size());
    }
}
