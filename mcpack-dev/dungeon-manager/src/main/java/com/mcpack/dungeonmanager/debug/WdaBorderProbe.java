package com.mcpack.dungeonmanager.debug;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidDimensionFactory;
import com.mojang.datafixers.util.Pair;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.LevelResource;

/**
 * 实验二：「边界跟着结构走」。
 *
 * 1) 副本维度里 locate 若干候选结构，记录坐标/距离/耗时
 * 2) 把世界边界中心和尺寸套到目标结构上，验证结构是不是全在框内
 * 3) 把 512×512 框里的所有地层（STRUCTURE_STARTS）扫一遍，数一共有几个结构
 * 4) 记录结构底部 y 与地表 y 的关系（判断悬空/埋山）
 */
public final class WdaBorderProbe {

    private static final String[] TARGETS = {
            "dungeons_arise:shiraz_palace",
            "dungeons_arise:bandit_towers",
            "dungeons_arise:monastery",
            "dungeons_arise:plague_asylum",
    };

    private WdaBorderProbe() {
    }

    public static void run(MinecraftServer server) {
        List<String> out = new ArrayList<>();
        try {
            Registry<Structure> reg = server.registryAccess().registryOrThrow(Registries.STRUCTURE);
            ServerLevel overworld = server.overworld();
            double overworldBorderSize = overworld == null ? -1 : overworld.getWorldBorder().getSize();
            log(out, "overworld border size before = " + overworldBorderSize);

            ServerLevel raid = RaidDimensionFactory.create(server, 20261213L);
            if (raid == null) {
                log(out, "raid creation FAILED");
                return;
            }
            log(out, "raid = " + raid.dimension().location());
            log(out, "raid border before = size " + raid.getWorldBorder().getSize()
                    + " center " + raid.getWorldBorder().getCenterX() + "," + raid.getWorldBorder().getCenterZ());

            Holder.Reference<Structure> target = null;
            BlockPos targetPos = null;
            for (String id : TARGETS) {
                var opt = reg.getHolder(net.minecraft.resources.ResourceLocation.parse(id));
                if (opt.isEmpty()) {
                    log(out, "  " + id + " -> not in registry");
                    continue;
                }
                Holder.Reference<Structure> h = opt.get();
                long t0 = System.nanoTime();
                Pair<BlockPos, Holder<Structure>> res = raid.getChunkSource().getGenerator()
                        .findNearestMapStructure(raid, HolderSet.direct(List.of(h)), new BlockPos(0, 64, 0), 3, false);
                long ms = (System.nanoTime() - t0) / 1_000_000L;
                if (res == null || res.getFirst() == null) {
                    log(out, "  " + id + " -> not found (" + ms + " ms)");
                    continue;
                }
                BlockPos p = res.getFirst();
                log(out, "  " + id + " -> " + p.toShortString() + " dist=" + (long) Math.sqrt(p.distSqr(BlockPos.ZERO))
                        + " (" + ms + " ms)");
                if (target == null) {
                    target = h;
                    targetPos = p;
                }
            }
            if (target == null) {
                log(out, "no target found, stop");
                return;
            }

            // 2) 把边界套到结构上
            int cx = targetPos.getX();
            int cz = targetPos.getZ();
            int size = 512;
            WorldBorder wb = raid.getWorldBorder();
            wb.setCenter(cx + 0.5D, cz + 0.5D);
            wb.setSize(size);
            log(out, "border set: center " + wb.getCenterX() + "," + wb.getCenterZ() + " size " + wb.getSize()
                    + " -> minX " + (int) wb.getMinX() + " maxX " + (int) wb.getMaxX()
                    + " minZ " + (int) wb.getMinZ() + " maxZ " + (int) wb.getMaxZ());
            if (overworld != null) {
                log(out, "overworld border size after = " + overworld.getWorldBorder().getSize()
                        + " (same instance? " + (overworld.getWorldBorder() == wb) + ")");
            }

            // 3) 扫 512 框里所有 STRUCTURE_STARTS
            int chunkMinX = (cx - size / 2) >> 4;
            int chunkMinZ = (cz - size / 2) >> 4;
            int chunkSpan = size >> 4;
            long t0 = System.nanoTime();
            Map<String, Integer> counts = new LinkedHashMap<>();
            List<String> detail = new ArrayList<>();
            for (int i = 0; i < chunkSpan; i++) {
                for (int j = 0; j < chunkSpan; j++) {
                    var chunk = raid.getChunk(chunkMinX + i, chunkMinZ + j, ChunkStatus.STRUCTURE_STARTS, true);
                    for (Map.Entry<Structure, StructureStart> e : chunk.getAllStarts().entrySet()) {
                        StructureStart st = e.getValue();
                        if (st == null || !st.isValid()) {
                            continue;
                        }
                        String key = reg.getKey(e.getKey()).toString();
                        counts.merge(key, 1, Integer::sum);
                        if (detail.size() < 40) {
                            BoundingBox bb = st.getBoundingBox();
                            detail.add(String.format("    %s chunk=%d,%d bbox=%dx%dx%d min=(%d,%d,%d)",
                                    key, st.getChunkPos().x, st.getChunkPos().z, bb.getXSpan(), bb.getYSpan(),
                                    bb.getZSpan(), bb.minX(), bb.minY(), bb.minZ()));
                        }
                    }
                }
            }
            long scanMs = (System.nanoTime() - t0) / 1_000_000L;
            log(out, "scanned " + (chunkSpan * chunkSpan) + " chunks of the 512 box in " + scanMs + " ms");
            log(out, "structures inside box: " + counts);
            out.addAll(detail);

            // 4) 目标结构的完整性 + 地表关系
            var chunk = raid.getChunk(cx >> 4, cz >> 4, ChunkStatus.STRUCTURE_STARTS, true);
            StructureStart start = chunk.getAllStarts().get(target.value());
            if (start == null || !start.isValid()) {
                log(out, "TARGET START MISSING in chunk " + (cx >> 4) + "," + (cz >> 4));
            } else {
                BoundingBox bb = start.getBoundingBox();
                boolean inside = bb.minX() >= wb.getMinX() && bb.maxX() <= wb.getMaxX()
                        && bb.minZ() >= wb.getMinZ() && bb.maxZ() <= wb.getMaxZ();
                log(out, "target " + reg.getKey(target.value()) + " bbox " + bb.getXSpan() + "x" + bb.getYSpan() + "x"
                        + bb.getZSpan() + " minY=" + bb.minY() + " maxY=" + bb.maxY()
                        + " pieces=" + start.getPieces().size() + " fullyInsideBorder=" + inside);
                int surface = raid.getHeight(Heightmap.Types.WORLD_SURFACE, cx, cz);
                log(out, "terrain surface at structure center y=" + surface + " (bbox minY " + bb.minY()
                        + ", bbox maxY " + bb.maxY() + ")");
            }
        } catch (Throwable t) {
            log(out, "EXCEPTION " + t);
            DungeonManager.LOGGER.error("[wda-border] failed", t);
        }
        try {
            Path p = server.getWorldPath(LevelResource.ROOT).resolve("wda-border.txt");
            Files.write(p, out);
            DungeonManager.LOGGER.info("[wda-border] wrote {}", p.toAbsolutePath());
        } catch (IOException e) {
            DungeonManager.LOGGER.error("[wda-border] write failed", e);
        }
    }

    private static void log(List<String> out, String line) {
        out.add(line);
        DungeonManager.LOGGER.info("[wda-border] {}", line);
    }
}
