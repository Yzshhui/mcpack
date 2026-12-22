package com.mcpack.dungeonmanager.debug;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidDimensionFactory;
import com.mcpack.dungeonmanager.isolation.RaidContentGuard;
import com.mcpack.dungeonmanager.mixin.MobSpawnTypeAccessor;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.carver.ConfiguredWorldCarver;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.storage.LevelResource;

/**
 * 副本内容隔离探测（{@code -Ddungeonmanager.probe=isolation}，D-226）。
 *
 * <p>建一个真副本维度（白名单只有 dungeons_arise:monastery），然后查三件事：</p>
 * <ol>
 *   <li>群系源里有没有 {@code confluence:} 的群系（应该 0 个）；</li>
 *   <li>生成 3×3 个完整区块，全量扫方块，有没有 {@code confluence:} 的方块（矿/植物/树，应该 0 个）；</li>
 *   <li>往这个维度里塞一只 {@code confluence:harpy}（NATURAL）和一只原版僵尸，看谁被拦：
 *       汇流怪应该进不来，原版僵尸应该照常进来。</li>
 * </ol>
 */
public final class IsolationProbe {

    private IsolationProbe() {
    }

    public static void run(MinecraftServer server) {
        List<String> out = new ArrayList<>();
        try {
            // 0a) direct_drops 到底谁赢：逐条问资源栈「这个路径由哪个数据包提供」
            //     汇流用 data/minecraft/direct_drops/{blocks,chests,entities}/*.json 直接替换原版掉落表；
            //     我们在自己的 jar 里放了一份原版内容想盖住它 —— 这里验优先级。
            for (String rel : new String[] {
                    "entities/zombie.json", "entities/skeleton.json", "blocks/oak_leaves.json",
                    "blocks/short_grass.json", "chests/simple_dungeon.json", "chests/buried_treasure.json" }) {
                var rl = net.minecraft.resources.ResourceLocation.parse("minecraft:direct_drops/" + rel);
                var res = server.getResourceManager().getResource(rl);
                if (res.isEmpty()) {
                    log(out, "direct_drops " + rel + " = <无>");
                    continue;
                }
                String head;
                try (var in = res.get().openAsReader()) {
                    char[] buf = new char[120];
                    int n = in.read(buf);
                    head = n > 0 ? new String(buf, 0, n).replaceAll("\\s+", " ") : "";
                }
                boolean confluence = head.contains("confluence");
                log(out, "direct_drops " + rel + " pack=" + res.get().sourcePackId()
                        + " confluenceItems=" + confluence);
            }

            // 0) 常驻维度（主世界/下界/末地/其它 mod 维度）：群系命名空间 + 结构集命名空间
            //    D-234 自查的遗漏项：汇流的群系注入挂 MultiNoiseBiomeSource、结构集是白名单之外，
            //    副本维度 D-226 验过是干净的，常驻维度没验过。
            for (ServerLevel lvl : server.getAllLevels()) {
                Map<String, Integer> ns = new LinkedHashMap<>();
                int cf = 0;
                for (Holder<Biome> h : lvl.getChunkSource().getGenerator().getBiomeSource().possibleBiomes()) {
                    String n = h.unwrapKey().map(k -> k.location().getNamespace()).orElse("?");
                    ns.merge(n, 1, Integer::sum);
                    if ("confluence".equals(n)) {
                        cf++;
                    }
                }
                log(out, "level " + lvl.dimension().location() + " biomes by namespace = " + ns
                        + " (confluence biomes = " + cf + ")");
                try {
                    Map<String, Integer> structNs = new LinkedHashMap<>();
                    for (var set : lvl.getChunkSource().getGeneratorState().possibleStructureSets()) {
                        for (var entry : set.value().structures()) {
                            String n = entry.structure().unwrapKey()
                                    .map(k -> k.location().getNamespace()).orElse("?");
                            structNs.merge(n, 1, Integer::sum);
                        }
                    }
                    log(out, "level " + lvl.dimension().location() + " structure sets by namespace = " + structNs);
                } catch (Throwable t) {
                    log(out, "level " + lvl.dimension().location() + " structure set probe failed: " + t);
                }
            }

            ResourceKey<Structure> target = ResourceKey.create(Registries.STRUCTURE,
                    ResourceLocation.parse("dungeons_arise:monastery"));
            ServerLevel raid = RaidDimensionFactory.create(server, 20261221L, Set.of(target));
            if (raid == null) {
                log(out, "raid creation FAILED");
                write(server, out);
                return;
            }
            log(out, "raid dimension = " + raid.dimension().location());

            // 1) 群系
            Map<String, Integer> biomeNs = new LinkedHashMap<>();
            Set<Holder<Biome>> biomes = raid.getChunkSource().getGenerator().getBiomeSource().possibleBiomes();
            int confluenceBiomes = 0;
            for (Holder<Biome> holder : biomes) {
                String ns = holder.unwrapKey().map(k -> k.location().getNamespace()).orElse("?");
                biomeNs.merge(ns, 1, Integer::sum);
                if ("confluence".equals(ns)) {
                    confluenceBiomes++;
                }
            }
            log(out, "biomes by namespace = " + biomeNs + " (confluence biomes = " + confluenceBiomes + ")");

            // 2) 3×3 区块全量扫方块
            Map<String, Integer> blockNs = new LinkedHashMap<>();
            int confluenceBlocks = 0;
            long t0 = System.nanoTime();
            for (int cx = -1; cx <= 1; cx++) {
                for (int cz = -1; cz <= 1; cz++) {
                    LevelChunk chunk = (LevelChunk) raid.getChunk(cx, cz, ChunkStatus.FULL, true);
                    LevelChunkSection[] sections = chunk.getSections();
                    for (int si = 0; si < sections.length; si++) {
                        LevelChunkSection section = sections[si];
                        if (section == null || section.hasOnlyAir()) {
                            continue;
                        }
                        for (int x = 0; x < 16; x++) {
                            for (int y = 0; y < 16; y++) {
                                for (int z = 0; z < 16; z++) {
                                    BlockState state = section.getBlockState(x, y, z);
                                    if (state.isAir()) {
                                        continue;
                                    }
                                    ResourceLocation id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
                                    if (id == null) {
                                        continue;
                                    }
                                    if (!"minecraft".equals(id.getNamespace())) {
                                        blockNs.merge(id.getNamespace(), 1, Integer::sum);
                                    }
                                    if ("confluence".equals(id.getNamespace())) {
                                        confluenceBlocks++;
                                    }
                                }
                            }
                        }
                    }
                }
            }
            long ms = (System.nanoTime() - t0) / 1_000_000L;
            log(out, "3x3 FULL chunks scanned in " + ms + " ms; non-vanilla block namespaces = " + blockNs
                    + " (confluence blocks = " + confluenceBlocks + ")");
            log(out, "guard hits so far: features=" + RaidContentGuard.featureHits()
                    + " carvers=" + RaidContentGuard.carverHits());

            // 2.5) 洞穴：副本群系上挂的 carver 里，汇流那几个应该被判为「拦下」
            RaidContentGuard.enterCarving(raid);
            Map<String, Integer> carverNs = new LinkedHashMap<>();
            int confluenceCarvers = 0;
            int carverHitsBefore = RaidContentGuard.carverHits();
            for (Holder<Biome> holder : biomes) {
                for (GenerationStep.Carving step : GenerationStep.Carving.values()) {
                    for (Holder<ConfiguredWorldCarver<?>> carverHolder : holder.value().getGenerationSettings()
                            .getCarvers(step)) {
                        ResourceLocation cid = carverHolder.unwrapKey()
                                .map(k -> k.location()).orElse(null);
                        if (cid == null) {
                            continue;
                        }
                        carverNs.merge(cid.getNamespace(), 1, Integer::sum);
                        if (RaidContentGuard.blockCarver(carverHolder.value())) {
                            confluenceCarvers++;
                        }
                    }
                }
            }
            RaidContentGuard.exitCarving();
            log(out, "carvers on raid biomes = " + carverNs + " (confluence carvers judged blocked = "
                    + confluenceCarvers + ", guard hit delta = "
                    + (RaidContentGuard.carverHits() - carverHitsBefore) + ")");

            // 3) 生物：汇流的应该被拦，原版的应该放行
            log(out, "mob test confluence:harpy -> " + trySpawn(raid, "confluence:harpy"));
            log(out, "mob test minecraft:zombie -> " + trySpawn(raid, "minecraft:zombie"));

            RaidDimensionFactory.remove(server, raid.dimension());
            log(out, "raid dimension removed");
        } catch (Throwable t) {
            log(out, "EXCEPTION " + t);
            DungeonManager.LOGGER.error("[isolation-probe] failed", t);
        }
        write(server, out);
    }

    private static String trySpawn(ServerLevel level, String entityId) {
        ResourceLocation id = ResourceLocation.parse(entityId);
        EntityType<?> type = BuiltInRegistries.ENTITY_TYPE.get(id);
        if (type == null) {
            return "type missing";
        }
        Mob mob = (Mob) type.create(level);
        if (mob == null) {
            return "create failed";
        }
        mob.moveTo(0.5, 200.0, 0.5, 0.0F, 0.0F);
        if (mob instanceof MobSpawnTypeAccessor accessor) {
            accessor.dungeonmanager$setSpawnType(MobSpawnType.NATURAL);
        }
        boolean added = level.addFreshEntity(mob);
        boolean alive = level.getEntity(mob.getUUID()) != null;
        return "addFreshEntity=" + added + " presentInLevel=" + alive
                + (added || alive ? "  (ALLOWED)" : "  (BLOCKED)");
    }

    private static void log(List<String> out, String line) {
        out.add(line);
        DungeonManager.LOGGER.info("[isolation-probe] {}", line);
    }

    private static void write(MinecraftServer server, List<String> out) {
        try {
            Path path = server.getWorldPath(LevelResource.ROOT).resolve("isolation-probe.txt");
            Files.write(path, out);
            DungeonManager.LOGGER.info("[isolation-probe] wrote {}", path.toAbsolutePath());
        } catch (IOException e) {
            DungeonManager.LOGGER.error("[isolation-probe] write failed", e);
        }
    }
}
