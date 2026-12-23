package com.mcpack.dungeonmanager.dimension;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

/**
 * D-255：汇流代码里到处把「主世界」当游戏世界（{@code OverworldUtils.getLevel(server)} 拿的是
 * {@code minecraft:overworld}）。我们的长线维度是 {@code dungeonmanager:terraria}，它们全指错地方。
 * 这里给「泰拉瑞亚维度存在时，就把它当汇流的主世界」一个统一入口。
 */
public final class TerrariaLevels {

    private TerrariaLevels() {
    }

    /** 泰拉瑞亚维度活着就返回它，否则 null（原样走主世界）。 */
    public static ServerLevel active(MinecraftServer server) {
        if (server == null) {
            return null;
        }
        return server.getLevel(RaidDimensions.terrariaKey());
    }

    /** 泰拉瑞亚这一局的落点（搭舱位置）；没有维度或没记过落点就 null。 */
    public static BlockPos spawnPos(MinecraftServer server) {
        ServerLevel level = active(server);
        if (level == null) {
            return null;
        }
        TerrariaRun.Data run = TerrariaRun.of(server);
        if (run.hasSpawn()) {
            Vec3 spawn = run.spawn();
            return BlockPos.containing(spawn.x, spawn.y, spawn.z);
        }
        return null;
    }

    /** 汇流代码里「主世界」现在指哪一维（验 D-255 的 {@code OverworldUtils.getLevel} 改向有没有生效）。 */
    public static String confluenceWorldLevel(MinecraftServer server) {
        try {
            Class<?> utils = Class.forName("org.confluence.mod.util.OverworldUtils");
            Object lvl = utils.getMethod("getLevel", MinecraftServer.class).invoke(null, server);
            return lvl instanceof ServerLevel sl ? sl.dimension().location().toString() : "null";
        } catch (Throwable t) {
            return "n/a";
        }
    }

    /** 这一维的群系源现在报多少个群系、其中汇流几个（验 D-254 群系注入有没有挂上）。 */
    public static String biomeSummary(ServerLevel level) {
        try {
            var biomes = level.getChunkSource().getGenerator().getBiomeSource().possibleBiomes();
            long confluence = biomes.stream()
                    .filter(h -> h.unwrapKey().map(k -> "confluence".equals(k.location().getNamespace())).orElse(false))
                    .count();
            return biomes.size() + " possible (" + confluence + " confluence)";
        } catch (Throwable t) {
            return "n/a";
        }
    }
}
