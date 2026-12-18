package com.mcpack.dungeonmanager.dimension;

import com.mcpack.dungeonmanager.DungeonManager;
import com.mcpack.dungeonmanager.menu.QuartermasterMenu;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerData;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerType;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * 村庄袭击副本里的军械商（D-114，2026-12-17；D-160 改对话 NPC + 自绘商品页 + 每样存货 2）。
 *
 * <p>D-160（2026-12-19 用户定「用骑士同样的技术，对话『结果这群蠢货根本不会使用武器』，打开商品页面，每样存货 2」）：
 * 商人从「原版村民 + 村民交易界面」换成和骑士一样的成品对话 mod <b>Aviel's Dialogue Mischiefs</b> 的
 * {@code adm:dialogue_npc} 人形 NPC：右键弹它的对话窗（{@link #DIALOGUE_ID}），台词一句
 * 「结果这群蠢货根本不会使用武器」，选项「看看货」带一个自定义 action（{@link #ACTION_TYPE}）——
 * 我们的 action 处理器（反射 {@code AdmDialogueApi.registerActionType}）把玩家记进待开名单，
 * 下一 tick 由 {@link #tick} 打开自绘的商品页 {@link QuartermasterMenu}（绿宝石买 Epic Knights 钢装备，
 * 每样货一局只卖 {@link #STOCK_PER_ITEM} = 2 件，按副本维度共享库存）。
 * 这样绕开了村民 UI 的两条限制：每人最多 2 种物品当价格、以及挂不上库存/限购。</p>
 *
 * <p>兜底：没装 adm（类不在 / 老版本没有 registerActionType）就退回原来的原版村民交易界面
 * （NITWIT 职业、自定义货单收绿宝石，maxUses 也改成 2 当限购）。</p>
 *
 * <p>实体配置（对话 NPC 那条路）：名字「军械商」悬头顶、发光描边、永久存在、关掉 AI（站着不动好找），
 * 不设 invulnerable（照旧会挨打会死，用户之前的口径）。它站在村庄中心那块区块 —— 那块区块没有玩家 ticket，
 * 所以 spawn 时把区块设成强制加载，一直到维度被拆（{@link #forget}）才放开，不然实体下一 tick 就被
 * {@code UNLOADED_TO_CHUNK} 收走（和骑士踩过的坑一样）。</p>
 */
public final class RaidMerchant {

    /** 商人的身份 tag（判别「这是我们的商人」）。 */
    public static final String TAG = "dungeonmanager:quartermaster";
    /** 名字（lang：entity.dungeonmanager.quartermaster = 军械商）。 */
    public static final String NAME_KEY = "entity.dungeonmanager.quartermaster";

    /** 每样货这一局能卖几件（D-160，用户定 2）。 */
    public static final int STOCK_PER_ITEM = 2;

    /** 一条货：物品 id + 要多少绿宝石。绿宝石数 = 原钢锭数 × 2/3 向上取整（D-141），可调。 */
    public record Offer(String item, int emeralds) {
    }

    private static final List<Offer> GOODS = List.of(
            new Offer("magistuarmory:steel_shortsword", 3),
            new Offer("magistuarmory:steel_bastardsword", 4),
            new Offer("magistuarmory:steel_claymore", 5),
            new Offer("magistuarmory:steel_zweihander", 7),
            new Offer("magistuarmory:steel_kiteshield", 5),
            new Offer("magistuarmory:steel_concavehalberd", 6),
            new Offer("magistuarmory:steel_heavywarhammer", 6),
            new Offer("magistuarmory:greathelm", 6),
            new Offer("magistuarmory:knight_chestplate", 8));

    /** 每局（副本维度）一份库存：下标 = {@link #GOODS} 下标。 */
    private static final Map<ResourceKey<Level>, int[]> STOCK = new ConcurrentHashMap<>();

    /** spawn 时强制加载的区块（村庄中心那块，没玩家 ticket），维度被拆时放开。 */
    private static final Map<ResourceKey<Level>, ChunkPos> FORCED = new ConcurrentHashMap<>();

    /** 对话选项中奖的玩家：下一 tick 打开商品页（等 adm 先把对话窗关掉，免得被它盖掉/收掉）。 */
    private static final List<UUID> PENDING_OPEN = new CopyOnWriteArrayList<>();

    // ---- adm 对话 + 自定义 action ----

    /** 对话 id（带命名空间，registerDialogue 要求形如 `mod:name`）。 */
    public static final String DIALOGUE_ID = "dungeonmanager:quartermaster";
    /** 选项上挂的 action 类型（注册进 adm 的 Action 表）。 */
    public static final String ACTION_TYPE = "dungeonmanager:quartermaster_shop";

    private static final String ADM_API = "net.aviel.dialogue.api.AdmDialogueApi";
    private static final String ADM_ACTION_HANDLER = "net.aviel.dialogue.api.DialogueActionHandler";
    private static final ResourceLocation ADM_NPC_ID = ResourceLocation.fromNamespaceAndPath("adm", "dialogue_npc");

    /** 整段对话就一句台词；选项「看看货」带自定义 action 打开商品页（action 的 JSON 形状：type + 参数平铺）。 */
    private static final String DIALOGUE_JSON = """
            {
              "title": "军械商",
              "speaker": "军械商",
              "start": "intro",
              "nodes": {
                "intro": {
                  "speaker": "军械商",
                  "text": ["结果这群蠢货根本不会使用武器"],
                  "choices": [
                    {"text": "看看货", "close": true, "actions": [{"type": "dungeonmanager:quartermaster_shop"}]},
                    {"text": "算了", "close": true}
                  ]
                }
              }
            }
            """;

    /** 对话 mod 试过一次没成（没装 / 版本对不上）就不再反复试。 */
    private static boolean admUnavailable;
    private static boolean actionRegistered;

    private RaidMerchant() {
    }

    // ---- 货单 / 库存查询（商品页用） ----

    public static int goodsCount() {
        return GOODS.size();
    }

    public static Offer offer(int index) {
        return index >= 0 && index < GOODS.size() ? GOODS.get(index) : null;
    }

    /** 货品图标（物品不存在给空栈，界面照常显示 id 文本）。 */
    public static ItemStack stack(int index) {
        Offer o = offer(index);
        if (o == null) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(o.item()));
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    /** 某维度的库存数组（没有 = 这局没商人 / 不在副本里）。服务端读写同一个数组；客户端拿到的可能是 null。 */
    public static int[] stockOf(ResourceKey<Level> dim) {
        return STOCK.get(dim);
    }

    public static int[] newStock() {
        int[] s = new int[GOODS.size()];
        java.util.Arrays.fill(s, STOCK_PER_ITEM);
        return s;
    }

    // ---- 生成 ----

    /** 在村庄中心 (centerX, centerZ) 附近找个能站人的格子放一个军械商；失败不拦流程。 */
    public static void spawn(ServerLevel level, int centerX, int centerZ) {
        STOCK.put(level.dimension(), newStock());
        BlockPos spot = findSpot(level, centerX, centerZ);

        Entity npc = null;
        boolean admNpc = false;
        if (admRegister()) {
            EntityType<?> admType = BuiltInRegistries.ENTITY_TYPE.containsKey(ADM_NPC_ID)
                    ? BuiltInRegistries.ENTITY_TYPE.get(ADM_NPC_ID) : null;
            if (admType != null) {
                npc = admType.create(level);
                admNpc = npc != null;
            }
        }
        if (npc == null) {
            spawnVillagerMerchant(level, spot);
            return;
        }

        int cx = spot.getX() >> 4;
        int cz = spot.getZ() >> 4;
        // 村庄中心那块区块没玩家 ticket（玩家在撤离舱那边），不强制加载的话下一 tick 就被 UNLOADED_TO_CHUNK 收走
        level.getChunk(cx, cz);
        level.setChunkForced(cx, cz, true);
        FORCED.put(level.dimension(), new ChunkPos(cx, cz));

        npc.moveTo(spot.getX() + 0.5D, spot.getY(), spot.getZ() + 0.5D, 0.0F, 0.0F);
        npc.setCustomName(Component.translatable(NAME_KEY));
        npc.setCustomNameVisible(true);
        npc.setGlowingTag(true);
        npc.getTags().add(TAG);
        if (npc instanceof LivingEntity living && living instanceof Mob mob) {
            mob.setPersistenceRequired();
            mob.setNoAi(true);
        }
        invokeVoid(npc, "setDialogueFile", String.class, DIALOGUE_ID);
        invokeVoid(npc, "setLookDistance", float.class, 16.0F);
        level.addFreshEntity(npc);
        DungeonManager.LOGGER.info("[dungeonmanager] quartermaster spawned at {} as dialogue npc (admNpc={}, {} goods x {} stock, chunk forced)",
                spot, admNpc, GOODS.size(), STOCK_PER_ITEM);
    }

    /** 兜底：没装 adm 时退回原版村民 + 村民交易界面（D-114/D-141），maxUses = 每样 2 当限购。 */
    private static void spawnVillagerMerchant(ServerLevel level, BlockPos spot) {
        Villager v = EntityType.VILLAGER.create(level);
        if (v == null) {
            DungeonManager.LOGGER.warn("[dungeonmanager] quartermaster not spawned: Villager.create returned null");
            return;
        }
        v.moveTo(spot.getX() + 0.5, spot.getY(), spot.getZ() + 0.5, 0.0F, 0.0F);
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
            offers.add(new MerchantOffer(new ItemCost(Items.EMERALD, o.emeralds()), new ItemStack(item),
                    STOCK_PER_ITEM, 0, 0.0F));
        }
        v.setOffers(offers);
        level.addFreshEntity(v);
        DungeonManager.LOGGER.info("[dungeonmanager] quartermaster spawned at {} as villager fallback ({} offers, maxUses {})",
                spot, offers.size(), STOCK_PER_ITEM);
    }

    // ---- 每 tick：把对话里排队的「打开商品页」放掉 ----

    public static void tick(MinecraftServer server) {
        if (PENDING_OPEN.isEmpty()) {
            return;
        }
        List<UUID> todo = List.copyOf(PENDING_OPEN);
        PENDING_OPEN.removeAll(todo);
        for (UUID id : todo) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p == null || !p.isAlive() || p.isSpectator()) {
                continue;
            }
            p.openMenu(new SimpleMenuProvider(
                    (containerId, inventory, pl) -> new QuartermasterMenu(containerId, inventory),
                    Component.translatable(NAME_KEY)));
            DungeonManager.LOGGER.info("[dungeonmanager] quartermaster shop opened for {} in {}",
                    p.getName().getString(), p.level().dimension().location());
        }
    }

    // ---- 买 ----

    /**
     * 商品页按「购买」：校验库存 / 绿宝石 / 物品存在 → 扣绿宝石、扣库存、发货。
     * 由 {@link QuartermasterMenu#clickMenuButton} 在服务端调。
     */
    public static void buy(ServerPlayer player, int index) {
        Offer o = offer(index);
        if (o == null) {
            return;
        }
        int[] stock = STOCK.get(player.level().dimension());
        if (stock == null) {
            player.sendSystemMessage(Component.translatable("gui.dungeonmanager.qm_closed"));
            return;
        }
        if (stock[index] <= 0) {
            player.sendSystemMessage(Component.translatable("gui.dungeonmanager.qm_sold_out"));
            return;
        }
        Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(o.item()));
        if (item == Items.AIR) {
            DungeonManager.LOGGER.warn("[dungeonmanager] quartermaster goods missing item {}", o.item());
            return;
        }
        int have = countEmeralds(player.getInventory());
        if (have < o.emeralds()) {
            player.sendSystemMessage(Component.translatable("gui.dungeonmanager.qm_no_emeralds",
                    o.emeralds(), have));
            return;
        }
        takeEmeralds(player.getInventory(), o.emeralds());
        stock[index]--;
        ItemStack out = new ItemStack(item);
        // 名字要先取：placeItemBackInInventory 会把栈塞进背包、栈数量被扣成 0，
        // 之后 out.getHoverName() 就变「空气」（实测踩过）
        Component itemName = out.getHoverName();
        player.getInventory().placeItemBackInInventory(out);
        player.containerMenu.broadcastChanges();
        player.sendSystemMessage(Component.translatable("gui.dungeonmanager.qm_bought",
                itemName, o.emeralds(), stock[index]));
        DungeonManager.LOGGER.info("[dungeonmanager] quartermaster sold {} to {} for {} emerald(s), stock now {} in {}",
                o.item(), player.getName().getString(), o.emeralds(), stock[index],
                player.level().dimension().location());
    }

    public static int countEmeralds(Inventory inv) {
        int n = 0;
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(Items.EMERALD)) {
                n += s.getCount();
            }
        }
        return n;
    }

    private static void takeEmeralds(Inventory inv, int need) {
        int left = need;
        for (int i = 0; i < inv.getContainerSize() && left > 0; i++) {
            ItemStack s = inv.getItem(i);
            if (s.is(Items.EMERALD)) {
                int take = Math.min(left, s.getCount());
                s.shrink(take);
                left -= take;
            }
        }
    }

    // ---- 清理 ----

    /** 维度被拆 / 服务器停：放开强制区块、丢掉这局库存、清排队。 */
    public static void forget(MinecraftServer server, ResourceKey<Level> key) {
        STOCK.remove(key);
        ChunkPos pos = FORCED.remove(key);
        if (pos != null && server != null) {
            ServerLevel level = server.getLevel(key);
            if (level != null) {
                level.setChunkForced(pos.x, pos.z, false);
            }
        }
    }

    public static void reset() {
        STOCK.clear();
        FORCED.clear();
        PENDING_OPEN.clear();
        admUnavailable = false;
        actionRegistered = false;
    }

    // ---- adm 对话注册（反射接；没装就退回村民） ----

    private static boolean admRegister() {
        if (admUnavailable) {
            return false;
        }
        try {
            Class<?> api = Class.forName(ADM_API);
            api.getMethod("registerDialogue", String.class, String.class).invoke(null, DIALOGUE_ID, DIALOGUE_JSON);
            if (!actionRegistered) {
                Class<?> handlerType = Class.forName(ADM_ACTION_HANDLER);
                Object handler = Proxy.newProxyInstance(handlerType.getClassLoader(), new Class<?>[]{handlerType},
                        (proxy, method, args) -> {
                            switch (method.getName()) {
                                case "run": {
                                    if (args != null && args.length == 3 && args[0] instanceof ServerPlayer sp) {
                                        // 同一 tick 里 adm 还要把对话窗更新/关掉（它的包先发），
                                        // 我们拖到下一 tick 再开商品页，免得屏幕被对话窗盖回去
                                        PENDING_OPEN.add(sp.getUUID());
                                    }
                                    return null;
                                }
                                case "hashCode":
                                    return System.identityHashCode(proxy);
                                case "equals":
                                    return args != null && args.length == 1 && proxy == args[0];
                                case "toString":
                                    return "dungeonmanager quartermaster shop action";
                                default:
                                    return null;
                            }
                        });
                api.getMethod("registerActionType", String.class, handlerType).invoke(null, ACTION_TYPE, handler);
                actionRegistered = true;
            }
            return true;
        } catch (Throwable t) {
            admUnavailable = true;
            DungeonManager.LOGGER.warn(
                    "[dungeonmanager] dialogue mod adm unavailable for quartermaster ({}), falling back to villager trade: {}",
                    t.getClass().getSimpleName(), t.getMessage());
            return false;
        }
    }

    private static void invokeVoid(Object target, String name, Class<?> paramType, Object value) {
        try {
            Method m = target.getClass().getMethod(name, paramType);
            m.invoke(target, value);
        } catch (Throwable t) {
            DungeonManager.LOGGER.warn("[dungeonmanager] quartermaster {} failed on {}: {}", name,
                    target.getClass().getSimpleName(), t.toString());
        }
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
