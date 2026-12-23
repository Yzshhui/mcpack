package com.mcpack.dungeonmanager.debug;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.dimension.RaidDimensions;
import com.mcpack.dungeonmanager.dimension.TerrariaLevels;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.storage.LevelResource;

/**
 * 泰拉瑞亚维度地下层 / 洞穴层结构密度探针（{@code -Ddungeonmanager.probe=terrariagen}，D-256）。
 *
 * <p>采样进本落点周围 5×5 区块（80×80 格），列步长 4 格，扫描两条深度带：</p>
 * <ul>
 *   <li>地下层 y 0 ~ -300：矿脉普查（minecraft + confluence 命名空间里路径带 ore 的方块）</li>
 *   <li>洞穴层 y -300 ~ -600：同上 + 空气格数（隐藏洞穴代理量）+ 熔岩格数</li>
 * </ul>
 *
 * <p>同时验事件锚点：{@code OverworldUtils.getLevel} 被 D-255 改向后返回的是不是泰拉瑞亚维度
 * （血月 / 史莱姆雨 / 哥布林军 / 日食的事件 open() 全走它）。</p>
 *
 * <p>结果写进存档根目录 {@code terraria-gen-probe.txt}，同时也打在日志里。</p>
 */
public final class TerrariaUndergroundProbe {

    private TerrariaUndergroundProbe() {
    }

    public static void run(MinecraftServer server) {
        List<String> out = new ArrayList<>();
        out.add("=== terraria underground/cave density probe (2026-12-24) ===");

        ServerLevel level = server.getLevel(RaidDimensions.terrariaKey());
        if (level == null) {
            out.add("no terraria dimension loaded -> skip");
            write(server, out);
            return;
        }
        ServerPlayer player = firstPlayerIn(server, level);
        if (player == null) {
            out.add("no player inside terraria dimension -> skip");
            write(server, out);
            return;
        }

        BlockPos center = player.blockPosition();
        out.add("center = " + center + " dim = " + level.dimension().location());
        out.add("timeOfDay = " + (level.getDayTime() % 24000) + " (night if >= 13000)");
        out.add("confluence world level (event anchor) = " + TerrariaLevels.confluenceWorldLevel(server));
        out.add("biomes = " + TerrariaLevels.biomeSummary(level));

        Map<String, Long> undergroundOres = new HashMap<>();
        Map<String, Long> caveOres = new HashMap<>();
        long undergroundAir = 0;
        long caveAir = 0;
        long lavaCave = 0;
        long columns = 0;

        try {
            int cx0 = center.getX() >> 4;
            int cz0 = center.getZ() >> 4;
            // 先把 5×5 区块全生成出来（同步生成，调试探针可以卡几秒）
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    level.getChunkSource().getChunk(cx0 + dx, cz0 + dz, ChunkStatus.FULL, true);
                }
            }
            for (int dx = -2; dx <= 2; dx++) {
                for (int dz = -2; dz <= 2; dz++) {
                    for (int i = 0; i < 16; i += 4) {
                        for (int j = 0; j < 16; j += 4) {
                            int x = (cx0 + dx) * 16 + i;
                            int z = (cz0 + dz) * 16 + j;
                            columns++;
                            BlockPos pos = new BlockPos(x, 0, z);
                            for (int y = 0; y >= -600; y--) {
                                BlockState st = level.getBlockState(pos.offset(0, y, 0));
                                if (st.isAir()) {
                                    if (y > -300) {
                                        undergroundAir++;
                                    } else {
                                        caveAir++;
                                    }
                                    continue;
                                }
                                ResourceLocation id = BuiltInRegistries.BLOCK.getKey(st.getBlock());
                                if (id != null && (id.getPath().endsWith("_ore") || id.getPath().contains("ore"))) {
                                    if (y > -300) {
                                        undergroundOres.merge(id.toString(), 1L, Long::sum);
                                    } else {
                                        caveOres.merge(id.toString(), 1L, Long::sum);
                                    }
                                }
                                if (y <= -300 && st.is(Blocks.LAVA)) {
                                    lavaCave++;
                                }
                            }
                        }
                    }
                }
            }
        } catch (Throwable t) {
            out.add("sampling failed: " + t);
        }

        out.add("sampled = 5x5 chunks (80x80 blocks), " + columns + " columns x 601 depth steps");
        reportBand(out, "underground (y 0 ~ -300)", undergroundOres, undergroundAir);
        reportBand(out, "cave (y -300 ~ -600)", caveOres, caveAir);
        out.add("cave lava blocks = " + lavaCave);

        write(server, out);
    }

    private static void reportBand(List<String> out, String label, Map<String, Long> ores, long air) {
        long total = ores.values().stream().mapToLong(Long::longValue).sum();
        out.add(label + ": ore blocks = " + total + ", distinct ore types = " + ores.size()
                + ", air blocks (hidden-cave proxy) = " + air);
        ores.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .limit(12)
                .forEach(e -> out.add("  " + e.getKey() + " x" + e.getValue()));
    }

    private static ServerPlayer firstPlayerIn(MinecraftServer server, ServerLevel level) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.level() == level) {
                return player;
            }
        }
        return null;
    }

    private static void write(MinecraftServer server, List<String> lines) {
        for (String line : lines) {
            DungeonManager.LOGGER.info("[terraria-gen] {}", line);
        }
        Path path = server.getWorldPath(LevelResource.ROOT).resolve("terraria-gen-probe.txt");
        try {
            Files.createDirectories(path.getParent());
            Files.write(path, lines);
            DungeonManager.LOGGER.info("[terraria-gen] written to {}", path);
        } catch (IOException e) {
            DungeonManager.LOGGER.warn("[terraria-gen] failed to write probe result", e);
        }
    }
}
