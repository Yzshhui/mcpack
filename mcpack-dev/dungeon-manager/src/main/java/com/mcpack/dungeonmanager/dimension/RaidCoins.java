package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

/**
 * 副本箱子里的概率硬币（D-092）：所有带战利品表的容器（箱子 / 木桶 / 潜影盒…）第一次被打开、
 * 原版 loot 掷完之后，按这一局的难度再掷一次硬币。
 *
 * <p>数值住数据包 {@code data/dungeonmanager/raid/coins.json}（由 {@link
 * com.mcpack.dungeonmanager.raid.RaidPoolLoader} 读），每个难度一档：普通掉率 chance + 数量
 * [min, max]、大把（掉落爽点）jackpotChance + 数量 [jackpotMin, jackpotMax]；两者互斥，
 * 先掷大把、没中再掷普通。difficulty 0（未评 / 灾变 boss 副本）用 tiers 里 {@code difficulty=0}
 * 那一档（出厂值 = 难度 4 同档）。</p>
 *
 * <p>只在副本维度里生效（{@link RaidObjectives#specOf} 有绑过的维度）；主世界空岛基地的箱子不出硬币。
 * 硬币物品 id 走注册表字符串 {@code mcpack_economy:coin}，不直接依赖经济 mod 的类。</p>
 */
public final class RaidCoins {

    /** 硬币物品 id（实物硬币，面值见 economy 的 Balance.COIN_VALUE = 1）。 */
    public static final ResourceLocation COIN_ID = ResourceLocation.fromNamespaceAndPath("mcpack_economy", "coin");

    /** 一档难度：普通掉率与数量、大把掉率与数量。chance 是 0..1 的概率。 */
    public record Tier(double chance, int min, int max,
                       double jackpotChance, int jackpotMin, int jackpotMax) {
        public boolean valid() {
            return chance >= 0 && chance <= 1 && min > 0 && max >= min
                    && jackpotChance >= 0 && jackpotChance <= 1
                    && jackpotMin > 0 && jackpotMax >= jackpotMin;
        }
    }

    /** 出厂值 = jar 里 coins.json 的兜底（读取失败时用这一份）。 */
    private static final Map<Integer, Tier> BUILTIN = Map.of(
            0, new Tier(0.50, 12, 48, 0.03, 64, 160),
            1, new Tier(0.20, 4, 12, 0.005, 24, 48),
            2, new Tier(0.30, 6, 24, 0.01, 40, 80),
            3, new Tier(0.40, 10, 40, 0.02, 64, 128),
            4, new Tier(0.50, 12, 48, 0.03, 64, 160));

    private static volatile Map<Integer, Tier> TIERS = BUILTIN;

    private RaidCoins() {
    }

    /** 数据包 / 出厂值读入后替换（读失败保留上一份）。key = difficulty，0 = 未评/灾变。 */
    public static void setTiers(Map<Integer, Tier> next) {
        if (next == null || next.isEmpty()) {
            return;
        }
        TIERS = Map.copyOf(next);
    }

    /** 出厂默认档（解析失败 / 找不到时兜底）。 */
    public static Map<Integer, Tier> builtinTiers() {
        return BUILTIN;
    }

    /** 这一局难度对应的档：优先精确匹配，没有就用 0 号档（再没有就出厂 4 档）。 */
    public static Tier tierFor(int difficulty) {
        Tier t = TIERS.get(difficulty);
        if (t == null) {
            t = TIERS.get(0);
        }
        return t != null ? t : BUILTIN.get(4);
    }

    /**
     * 某个带战利品表的容器刚掷完原版 loot（{@code RandomizableContainer.unpackLootTable} 尾部调）。
     * 副本维度里才掷硬币；掷中就往容器的空槽里塞硬币堆（每堆不超过堆叠上限）。
     */
    public static void onContainerUnpacked(Level level, Container container) {
        if (level == null || container == null || level.isClientSide) {
            return;
        }
        RaidSpec spec = RaidObjectives.specOf(level.dimension());
        if (spec == null) {
            return;
        }
        Tier tier = tierFor(spec.difficulty());
        if (tier == null || !tier.valid()) {
            return;
        }
        RandomSource rnd = level.getRandom();
        double roll = rnd.nextDouble();
        int count = 0;
        boolean jackpot = false;
        if (roll < tier.jackpotChance()) {
            count = uniform(rnd, tier.jackpotMin(), tier.jackpotMax());
            jackpot = true;
        } else if (roll < tier.jackpotChance() + tier.chance()) {
            count = uniform(rnd, tier.min(), tier.max());
        }
        if (count <= 0) {
            return;
        }
        Item coin = BuiltInRegistries.ITEM.get(COIN_ID);
        if (coin == Items.AIR) {
            DungeonManager.LOGGER.warn("[dungeonmanager] coin item {} not registered, skipping coin loot", COIN_ID);
            return;
        }
        int maxStack = new ItemStack(coin).getMaxStackSize();
        int left = count;
        for (int i = 0; i < container.getContainerSize() && left > 0; i++) {
            if (container.getItem(i).isEmpty()) {
                int n = Math.min(left, maxStack);
                container.setItem(i, new ItemStack(coin, n));
                left -= n;
            }
        }
        int placed = count - left;
        if (placed > 0) {
            container.setChanged();
            DungeonManager.LOGGER.info("[dungeonmanager] coin loot: +{} coin(s){} in {} (difficulty {})",
                    placed, jackpot ? " [jackpot]" : "", level.dimension().location(), spec.difficulty());
        }
    }

    private static int uniform(RandomSource rnd, int min, int max) {
        if (max <= min) {
            return Math.max(0, min);
        }
        return min + rnd.nextInt(max - min + 1);
    }
}
