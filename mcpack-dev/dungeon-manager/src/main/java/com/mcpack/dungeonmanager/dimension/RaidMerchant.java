package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * 村庄袭击副本里的军械商（D-114，2026-12-17 用户改口：别站桩别无敌，正常村民样式放进村里）。
 *
 * <p>做法：一只原版 Villager，普通平原村民长相（{@link VillagerType#PLAINS}），会走会跑会挨打会死
 * （没有 NoAi、没有 invulnerable），但是保留发光描边（2026-12-17 用户「发光保留」）：隔墙也能认出来。职业用 {@link VillagerProfession#NITWIT}：
 * 傻瓜的职业「招工」谓词恒假、也没有工位/trade_set，所以不会去抢村子里的工作台变成别的职业、
 * 也不会 restock 时把我们的货单刷掉（{@code setOffers} 挂的自定义货单能一直留着，maxUses 9999 当不限量）。
 * 头顶保留自定义名字「军械商」用来认人。</p>
 *
 * <p>交易：货单写死在本类（Epic Knights 的钢制武器 / 盔甲），**以物易物：要钢锭**
 * （{@code magistuarmory:steel_ingot}）——没用经济 mod 的硬币（村民交易界面只认物品，
 * 硬币面值 1 要摆几百枚不现实）。maxUses 给 9999 当不限量，经验 0、不加价。</p>
 *
 * <p>跟 D-087「副本里村民拒绝交易」的关系：商人身上挂了 {@link #TAG}，{@code ServerEvents}
 * 的拦截看到这个 tag 就放行。</p>
 */
public final class RaidMerchant {

    /** 商人的身份 tag：ServerEvents 放行交易用，也是判别「这是我们的商人」的标记。 */
    public static final String TAG = "dungeonmanager:quartermaster";
    /** 名字（lang：entity.dungeonmanager.quartermaster）。 */
    public static final String NAME_KEY = "entity.dungeonmanager.quartermaster";
    /** 以物易物里的货币物品（不直接依赖 Epic Knights 的类，按 id 查）。 */
    private static final ResourceLocation INGOT_ID =
            ResourceLocation.fromNamespaceAndPath("magistuarmory", "steel_ingot");

    /** 一条货：物品 id + 要多少锭。钢锭数按配方里的钢量再往上一丢丢（hilt/手艺算进去），可调。 */
    private record Offer(String item, int ingots) {
    }

    private static final List<Offer> GOODS = List.of(
            new Offer("magistuarmory:steel_shortsword", 4),
            new Offer("magistuarmory:steel_bastardsword", 6),
            new Offer("magistuarmory:steel_claymore", 7),
            new Offer("magistuarmory:steel_zweihander", 10),
            new Offer("magistuarmory:steel_kiteshield", 7),
            new Offer("magistuarmory:steel_concavehalberd", 8),
            new Offer("magistuarmory:steel_heavywarhammer", 8),
            new Offer("magistuarmory:greathelm", 9),
            new Offer("magistuarmory:knight_chestplate", 12));

    private RaidMerchant() {
    }

    /** 在村庄中心 (centerX, centerZ) 附近找个能站人的格子放一个军械商；失败返回 null（不拦流程）。 */
    public static Villager spawn(ServerLevel level, int centerX, int centerZ) {
        Item ingot = BuiltInRegistries.ITEM.get(INGOT_ID);
        if (ingot == Items.AIR) {
            DungeonManager.LOGGER.warn("[dungeonmanager] quartermaster not spawned: item {} missing", INGOT_ID);
            return null;
        }
        Villager v = EntityType.VILLAGER.create(level);
        if (v == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] quartermaster not spawned: Villager.create returned null");
            return null;
        }
        BlockPos spot = findSpot(level, centerX, centerZ);
        v.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0.0F, 0.0F);
        // 外观（D-114 改）：普通平原村民 + NITWIT 职业（不会被工位改职业、不会刷掉货单）；
        // 会走会跑会挨打会死，发光保留（用户留）
        v.setVillagerData(new VillagerData(VillagerType.PLAINS, VillagerProfession.NITWIT, 1));
        v.setPersistenceRequired();
        v.setGlowingTag(true);
        v.setCustomName(Component.translatable(NAME_KEY));
        v.setCustomNameVisible(true);
        v.getTags().add(TAG);

        MerchantOffers offers = new MerchantOffers();
        for (Offer o : GOODS) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(o.item()));
            if (item == Items.AIR) {
                DungeonManager.LOGGER.warn("[dungeonmanager] quartermaster skips missing item {}", o.item());
                continue;
            }
            offers.add(new MerchantOffer(new ItemCost(ingot, o.ingots()), new ItemStack(item), 9999, 0, 0.0F));
        }
        v.setOffers(offers);
        level.addFreshEntity(v);
        DungeonManager.LOGGER.info("[dungeonmanager] quartermaster spawned at {} ({} offers for steel ingots)",
                spot, offers.size());
        return v;
    }

    /** 绕村庄中心由近到远找一个能站人的落点：脚下一格实、上面两格空；优先村道 / 草土。 */
    private static BlockPos findSpot(ServerLevel level, int centerX, int centerZ) {
        BlockPos fallback = null;
        for (int r = 0; r <= 16; r++) {
            for (int dx = -r; dx <= r; dx++) {
                for (int dz = -r; dz <= r; dz++) {
                    if (Math.max(Math.abs(dx), Math.abs(dz)) != r) {
                        continue;
                    }
                    int x = centerX + dx;
                    int z = centerZ + dz;
                    int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
                    BlockPos pos = new BlockPos(x, y, z);
                    if (!level.getBlockState(pos).isAir() || !level.getBlockState(pos.above()).isAir()) {
                        continue;
                    }
                    var below = level.getBlockState(pos.below());
                    if (below.isAir()) {
                        continue;
                    }
                    if (below.is(net.minecraft.tags.BlockTags.DIRT)
                            || below.is(net.minecraft.world.level.block.Blocks.DIRT_PATH)
                            || below.is(net.minecraft.world.level.block.Blocks.GRAVEL)
                            || below.is(net.minecraft.world.level.block.Blocks.COBBLESTONE)) {
                        return pos;
                    }
                    if (fallback == null) {
                        fallback = pos;
                    }
                }
            }
        }
        return fallback != null ? fallback : new BlockPos(centerX, 64, centerZ);
    }
}
