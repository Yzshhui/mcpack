package com.mcpack.economy;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 商店解锁进度（D-107）：按难度记成功撤离次数，主世界存档里落盘
 * （{@code data/mcpack_economy_unlocks.dat}），死亡重生/关服重启都还在。
 *
 * <p>谁记：dungeon-manager 每次成功撤离（{@code RaidExtraction.finish}）按这一局的难度调
 * {@link #onRaidExtracted}（反射，经济 mod 不在也能跑）。解锁规则写在 shop.json 每条货品的
 * {@code unlock: {difficulty, clears}} 上，由 {@link ShopCatalog#refresh()} 算。</p>
 */
public final class ShopUnlocks {

    /** 主世界 SavedData 的名字。 */
    public static final String DATA_NAME = "mcpack_economy_unlocks";

    /** 会计数的最高难度（D-109：难度 3 / 4 也要解锁商店）。 */
    public static final int MAX_DIFFICULTY = 4;

    /** 当前生效的成功撤离次数（难度 1–4）；客户端由 {@link ShopUnlockPayload} 同步。 */
    private static volatile int clears1;
    private static volatile int clears2;
    private static volatile int clears3;
    private static volatile int clears4;

    private ShopUnlocks() {
    }

    /** 难度 difficulty 目前成功撤离了几次。 */
    public static int clears(int difficulty) {
        return switch (difficulty) {
            case 1 -> clears1;
            case 2 -> clears2;
            case 3 -> clears3;
            case 4 -> clears4;
            default -> 0;
        };
    }

    public static ShopUnlockPayload snapshot() {
        return new ShopUnlockPayload(clears1, clears2, clears3, clears4);
    }

    /** 客户端收到同步包：更新计数并重算可见货单。 */
    public static void applySynced(ShopUnlockPayload payload) {
        clears1 = Math.max(0, payload.clearsDifficulty1());
        clears2 = Math.max(0, payload.clearsDifficulty2());
        clears3 = Math.max(0, payload.clearsDifficulty3());
        clears4 = Math.max(0, payload.clearsDifficulty4());
        ShopCatalog.refresh();
        EconomyMod.LOGGER.info("[mcpack_economy] shop unlocks synced on client: d1={} d2={} d3={} d4={} (visible goods {})",
                clears1, clears2, clears3, clears4, ShopCatalog.entries().size());
    }

    /** 服务端：玩家登录 → 读存档补上静态计数并给这个玩家发一份。 */
    public static void onPlayerLogin(ServerPlayer player) {
        if (player.server == null) {
            return;
        }
        ServerLevel overworld = player.server.overworld();
        if (overworld == null) {
            return;
        }
        UnlockData data = overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(UnlockData::new, UnlockData::load), DATA_NAME);
        readCounts(data);
        ShopCatalog.refresh();
        EconomyMod.LOGGER.info("[mcpack_economy] shop unlocks loaded for {}: d1={} d2={} d3={} d4={} (visible goods {})",
                player.getName().getString(), clears1, clears2, clears3, clears4, ShopCatalog.entries().size());
        PacketDistributor.sendToPlayer(player, snapshot());
    }

    /**
     * dungeon-manager 成功撤离一次后调：这个难度 +1，落盘，广播给所有在线玩家；
     * 如果这一步恰好让货单变长了，全员聊天里提示一句。
     */
    public static void onRaidExtracted(ServerPlayer player, int difficulty) {
        if (player == null || player.server == null || difficulty < 1 || difficulty > MAX_DIFFICULTY) {
            return;
        }
        MinecraftServer server = player.server;
        ServerLevel overworld = server.overworld();
        if (overworld == null) {
            return;
        }
        int visibleBefore = ShopCatalog.entries().size();
        UnlockData data = overworld.getDataStorage().computeIfAbsent(
                new SavedData.Factory<>(UnlockData::new, UnlockData::load), DATA_NAME);
        int after = data.add(difficulty, 1);
        readCounts(data);
        ShopCatalog.refresh();
        int visibleAfter = ShopCatalog.entries().size();
        ShopUnlockPayload payload = snapshot();
        for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(p, payload);
        }
        EconomyMod.LOGGER.info("[mcpack_economy] difficulty {} extracted {} time(s) by {} (shop goods {} -> {})",
                difficulty, after, player.getName().getString(), visibleBefore, visibleAfter);
        if (visibleAfter > visibleBefore) {
            Component msg = Component.translatable("message.mcpack_economy.shop_unlocked",
                    visibleAfter - visibleBefore);
            for (ServerPlayer p : server.getPlayerList().getPlayers()) {
                p.displayClientMessage(msg, false);
            }
            EconomyMod.LOGGER.info("[mcpack_economy] shop unlocked {} new goods (difficulty {} clears {})",
                    visibleAfter - visibleBefore, difficulty, after);
        }
    }

    private static void readCounts(UnlockData data) {
        clears1 = data.count(1);
        clears2 = data.count(2);
        clears3 = data.count(3);
        clears4 = data.count(4);
    }

    /** 主世界存档里的计数账本：难度 → 成功撤离次数。 */
    public static final class UnlockData extends SavedData {

        private final Map<Integer, Integer> clears = new HashMap<>();

        public UnlockData() {
        }

        public int count(int difficulty) {
            return clears.getOrDefault(difficulty, 0);
        }

        public int add(int difficulty, int n) {
            int after = count(difficulty) + n;
            clears.put(difficulty, after);
            setDirty();
            return after;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            for (Map.Entry<Integer, Integer> e : clears.entrySet()) {
                tag.putInt("d" + e.getKey(), e.getValue());
            }
            return tag;
        }

        private static UnlockData load(CompoundTag tag, HolderLookup.Provider registries) {
            UnlockData data = new UnlockData();
            for (String key : tag.getAllKeys()) {
                if (key.startsWith("d")) {
                    try {
                        data.clears.put(Integer.parseInt(key.substring(1)), tag.getInt(key));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
            return data;
        }
    }
}
