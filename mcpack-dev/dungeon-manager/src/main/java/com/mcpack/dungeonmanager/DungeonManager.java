package com.mcpack.dungeonmanager;

import com.mcpack.dungeonmanager.block.CyberCrateBlock;
import com.mcpack.dungeonmanager.block.CyberCrateBlockEntity;
import com.mcpack.dungeonmanager.block.GraveBlock;
import com.mcpack.dungeonmanager.block.RaidPortalBlock;
import com.mcpack.dungeonmanager.item.CapitalScytheItem;
import com.mcpack.dungeonmanager.item.MusicBoxItem;
import com.mcpack.dungeonmanager.item.PairLinkItem;
import com.mcpack.dungeonmanager.item.RaidRemoteItem;
import com.mcpack.dungeonmanager.item.SoulLanternItem;
import com.mcpack.dungeonmanager.item.VillagerGuardianProtocolItem;
import com.mcpack.dungeonmanager.menu.QuartermasterMenu;
import com.mcpack.dungeonmanager.menu.RaidPortalMenu;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 副本管理 mod：入口方块 + UI（D-017）。
 *
 * 当前是骨架阶段：方块右键开 UI，UI 里列出副本、一个「开始探索」按钮，
 * 点按钮只打日志。维度生命周期（运行时建/删维度）在下一个里程碑接进来。
 */
@Mod(DungeonManager.MODID)
public final class DungeonManager {
    public static final String MODID = "dungeonmanager";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
            DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MODID);

    /** 副本入口方块：右键开 UI。不可破坏（D-033）：挖不动、炸不掉、活塞推不动，交互不受影响。 */
    public static final DeferredBlock<RaidPortalBlock> RAID_PORTAL = BLOCKS.register("raid_portal",
            () -> new RaidPortalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(-1.0F, 3600000.0F)
                    .pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> 10)));

    public static final DeferredItem<BlockItem> RAID_PORTAL_ITEM =
            ITEMS.registerSimpleBlockItem("raid_portal", RAID_PORTAL);

    /** 撤离舱外壳：挖不动、炸不掉、活塞推不动（D-027）。 */
    public static final DeferredBlock<Block> POD_HULL = BLOCKS.register("pod_hull",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.TERRACOTTA_ORANGE)
                    .strength(-1.0F, 3600000.0F)
                    .pushReaction(PushReaction.BLOCK)
                    .sound(SoundType.COPPER)));

    /** 撤离舱观察窗：同样不可破坏。 */
    public static final DeferredBlock<Block> POD_GLASS = BLOCKS.register("pod_glass",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(-1.0F, 3600000.0F)
                    .pushReaction(PushReaction.BLOCK)
                    .sound(SoundType.GLASS)));

    public static final DeferredItem<BlockItem> POD_HULL_ITEM =
            ITEMS.registerSimpleBlockItem("pod_hull", POD_HULL);

    public static final DeferredItem<BlockItem> POD_GLASS_ITEM =
            ITEMS.registerSimpleBlockItem("pod_glass", POD_GLASS);

    /**
     * 赛博储物箱（2026-12-20）：霓虹界副本结构里的箱子 / 陷阱箱替换成的方块。
     * 继承原版 ChestBlock（GUI / 战利品 / 比较器照旧），渲染走静态模型（cityworld 的板条箱堆）。
     */
    public static final DeferredBlock<CyberCrateBlock> CYBER_CRATE = BLOCKS.register("cyber_crate",
            () -> new CyberCrateBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(2.5F)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 7), () -> DungeonManager.CYBER_CRATE_BE.get()));

    public static final DeferredItem<BlockItem> CYBER_CRATE_ITEM =
            ITEMS.registerSimpleBlockItem("cyber_crate", CYBER_CRATE);

    /**
     * 金属书架（2026-12-21）：霓虹界副本（实验室 / 城市）里的原版书架统一换成它。
     * 普通整方块，无方块实体；掉落走 data/dungeonmanager/loot_table/blocks/metal_bookshelf.json：
     * 无精准采集掉 3 本书，精准采集掉方块本身。
     */
    public static final DeferredBlock<Block> METAL_BOOKSHELF = BLOCKS.register("metal_bookshelf",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(1.5F)
                    .sound(SoundType.METAL)));

    public static final DeferredItem<BlockItem> METAL_BOOKSHELF_ITEM =
            ITEMS.registerSimpleBlockItem("metal_bookshelf", METAL_BOOKSHELF);

    /** 赛博储物箱的方块实体类型（ChestBlockEntity 子类；CYBER_CRATE 的 supplier 延迟取，声明顺序无所谓）。 */
    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CyberCrateBlockEntity>> CYBER_CRATE_BE =
            BLOCK_ENTITIES.register("cyber_crate",
                    () -> BlockEntityType.Builder.of(CyberCrateBlockEntity::new, CYBER_CRATE.get()).build(null));

    /** 撤离遥控器：仅创造模式可获得（无配方、无掉落）。 */
    public static final DeferredItem<Item> RAID_REMOTE =
            ITEMS.registerItem("raid_remote", RaidRemoteItem::new);

    /** 连结石（D-058）：对着另一个玩家使用 → 请求连结，下一局两人一起进同一个副本。商店售卖（50 余额）。 */
    public static final DeferredItem<Item> PAIR_LINK =
            ITEMS.registerItem("pair_link", PairLinkItem::new);

    /** 墓碑（D-072）：副本里阵亡的人留在原地，空手右键起读条救人。不可破坏。 */
    public static final DeferredBlock<GraveBlock> GRAVE = BLOCKS.register("grave",
            () -> new GraveBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .strength(-1.0F, 3600000.0F)
                    .pushReaction(PushReaction.BLOCK)
                    .lightLevel(state -> 7)
                    .noOcclusion()));

    /** 保险匣（D-096）：商店售卖。副本里一手拿它、另一手拿一组物品右键 → 那组送出副本，回主世界时到手。 */
    public static final DeferredItem<Item> INSURANCE_CASE =
            ITEMS.registerItem("insurance_case", com.mcpack.dungeonmanager.item.InsuranceCaseItem::new);

    /** 引魂灯（D-089 / D-091）：商店售卖。队友阵亡时灯里的星亮起（客户端染色）；手持时身前星屑飘向墓碑（D-120）；
     *  墓碑 10 格内右键，星飞向墓碑、落地满血救起队友；耐久 1，用后星消失（切 spent 模型）、道具作废（不消失）。 */
    public static final DeferredItem<Item> SOUL_LANTERN = ITEMS.registerItem("soul_lantern", SoulLanternItem::new,
            new Item.Properties().durability(1).stacksTo(1));

    /** 走调八音盒（D-093）：Curios「护符」槽社交小玩具，走动时放滑稽小调，附近的人也听得见，站住就停。 */
    public static final DeferredItem<Item> MUSIC_BOX = ITEMS.registerItem("music_box", MusicBoxItem::new,
            new Item.Properties().stacksTo(1));

    /** 村民的守护协议：右键一只玩家造的铁傀儡立约，它会跟着你；残血时吃你背包的铁锭修复（上限 -1）。 */
    public static final DeferredItem<Item> VILLAGER_GUARDIAN_PROTOCOL =
            ITEMS.registerItem("villager_guardian_protocol", VillagerGuardianProtocolItem::new);

    /** 已立约的那张协议（D-162）：立约成功时由上面那张换过来，只是凭证、不能再用来立约。 */
    public static final DeferredItem<Item> VILLAGER_GUARDIAN_PROTOCOL_BOUND =
            ITEMS.registerItem("villager_guardian_protocol_bound",
                    props -> new VillagerGuardianProtocolItem(props, true));

    /** 资本的镰刀（D-167）：右键羊毛或成熟作物 → 把相连的一整片一起收走；不设块数上限，耐久 1000（每块扣 1）。 */
    public static final DeferredItem<Item> CAPITAL_SCYTHE =
            ITEMS.registerItem("capital_scythe", CapitalScytheItem::new,
                    new Item.Properties().durability(1000));


    /** 声音注册（sounds.json 里同名条目的 JSON 侧在 assets/dungeonmanager/sounds.json）。 */
    public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, MODID);
    public static final DeferredHolder<SoundEvent, SoundEvent> TRINKET_MUSIC_1 = regTrinketMusic("trinket_music_1");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRINKET_MUSIC_2 = regTrinketMusic("trinket_music_2");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRINKET_MUSIC_3 = regTrinketMusic("trinket_music_3");
    public static final DeferredHolder<SoundEvent, SoundEvent> TRINKET_MUSIC_4 = regTrinketMusic("trinket_music_4");
    /** 八音盒的曲库（D-096）：客户端每次起步随机挑一首，不连着放同一首。 */
    public static final List<DeferredHolder<SoundEvent, SoundEvent>> TRINKET_MUSICS =
            List.of(TRINKET_MUSIC_1, TRINKET_MUSIC_2, TRINKET_MUSIC_3, TRINKET_MUSIC_4);

    private static DeferredHolder<SoundEvent, SoundEvent> regTrinketMusic(String name) {
        return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(
                ResourceLocation.fromNamespaceAndPath(MODID, name)));
    }

    /** 原版「工具与实用物品」创造页签的 key（1.21.1 常量是 private，这里手搓）。 */
    private static final ResourceKey<CreativeModeTab> TOOLS_TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("tools_and_utilities"));

    public static final DeferredHolder<MenuType<?>, MenuType<RaidPortalMenu>> RAID_MENU =
            MENUS.register("raid_portal", () -> new MenuType<>(RaidPortalMenu::new, FeatureFlags.DEFAULT_FLAGS));

    /** 军械商商品页（D-160）：对话 NPC 的选项触发，绿宝石买钢装备，每样一局限 2 件。 */
    public static final DeferredHolder<MenuType<?>, MenuType<QuartermasterMenu>> QUARTERMASTER_MENU =
            MENUS.register("quartermaster", () -> new MenuType<>(QuartermasterMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public DungeonManager(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        SOUNDS.register(modBus);
        MENUS.register(modBus);
        BLOCK_ENTITIES.register(modBus);
        modBus.addListener(this::addCreative);
        modBus.addListener(this::registerPayloads);
        // 数值真源在数据包（data/dungeonmanager/raid/pool.json）：构造时先把 jar 自带的读进来，
        // 服务端资源重载（首启 / /reload）再由下面的 listener 从资源栈里读覆盖。
        com.mcpack.dungeonmanager.raid.RaidPoolLoader.loadBundled();
        // 世界规则之钥表（D-129）：表里是物品 → 能力，必须等 item 注册表 freeze 之后再读（服务端资源重载时读），
        // 构造期读会拿到全是 AIR 的空表。
        // /reload 热更入口：NeoForge 的 AddReloadListenerEvent（游戏总线）在每次服务端资源重载时发，
        // 挂一个 ResourceManagerReloadListener 就能从资源栈里重读数据包覆盖，不用 mixin 进 reloadResources。
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(DungeonManager::onAddReloadListener);
        // D-231：汇流的词条池闸门（反射注册，没装汇流就跳过）
        com.mcpack.dungeonmanager.isolation.ForeignPrefixGuard.register();
        LOGGER.info("[dungeonmanager] init (skeleton: portal block + UI + raid remote)");
    }

    /** 副本边界下发给客户端（D-033）：客户端只在靠近时画那层淡墙。 */
    private void registerPayloads(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(
                com.mcpack.dungeonmanager.net.RaidWallPayload.TYPE,
                com.mcpack.dungeonmanager.net.RaidWallPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.mcpack.dungeonmanager.client.ClientRaidWall.accept(payload)));
        // 左侧 HUD：剩余时间 + 撤离条件，每秒一包
        registrar.playToClient(
                com.mcpack.dungeonmanager.net.RaidHudPayload.TYPE,
                com.mcpack.dungeonmanager.net.RaidHudPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.mcpack.dungeonmanager.client.ClientRaidHud.accept(payload)));
        // 进本报幕：客户端自己画（比原版 title 小、久）
        registrar.playToClient(
                com.mcpack.dungeonmanager.net.RaidAnnouncePayload.TYPE,
                com.mcpack.dungeonmanager.net.RaidAnnouncePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.mcpack.dungeonmanager.client.ClientRaidHud.acceptAnnounce(payload)));
        // 墓碑方向指引（D-072 / D-089；D-120 改粒子）：手持引魂灯时服务端下发墓碑坐标，客户端飘星屑指引 + 灯里的星亮起
        registrar.playToClient(
                com.mcpack.dungeonmanager.net.RaidGravePayload.TYPE,
                com.mcpack.dungeonmanager.net.RaidGravePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.mcpack.dungeonmanager.client.ClientRaidGrave.accept(payload)));
        // 引魂灯之星飞向墓碑（D-089）：右键后一发，客户端画星飞过去
        registrar.playToClient(
                com.mcpack.dungeonmanager.net.RaidSoulFlightPayload.TYPE,
                com.mcpack.dungeonmanager.net.RaidSoulFlightPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.mcpack.dungeonmanager.client.ClientSoulFlight.accept(payload)));
        // 粒子汇成人形（D-123）：星落地后一发给维度里所有人，客户端在落点把光点汇成人形，汇完服务端才把人切成生存
        registrar.playToClient(
                com.mcpack.dungeonmanager.net.RaidEmergePayload.TYPE,
                com.mcpack.dungeonmanager.net.RaidEmergePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.mcpack.dungeonmanager.client.ClientEmerge.accept(payload)));
        // 走调八音盒（D-093）：佩戴者附近每 3 tick 一包，客户端自己起循环音轨
        registrar.playToClient(
                com.mcpack.dungeonmanager.net.TrinketMusicPayload.TYPE,
                com.mcpack.dungeonmanager.net.TrinketMusicPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.mcpack.dungeonmanager.client.ClientTrinketMusic.accept(payload)));
        // 连结石请求提示（D-104）：收到请求 → 客户端 HUD 固定位置画；present=false 清掉
        registrar.playToClient(
                com.mcpack.dungeonmanager.net.PairRequestPayload.TYPE,
                com.mcpack.dungeonmanager.net.PairRequestPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.mcpack.dungeonmanager.client.ClientPairRequest.accept(payload)));
        // 连结石请求被拒（D-104）：客户端 HUD 上按左键 → 服务端撤掉请求
        registrar.playToServer(
                com.mcpack.dungeonmanager.net.PairRejectPayload.TYPE,
                com.mcpack.dungeonmanager.net.PairRejectPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof net.minecraft.server.level.ServerPlayer player) {
                        com.mcpack.dungeonmanager.dimension.RaidPair.reject(player);
                    }
                }));
        // 能力核心激活世界同步（D-129）：激活的能力变了 / 首次登录才发一包，客户端拿去挡输入层
        registrar.playToClient(
                com.mcpack.dungeonmanager.net.AbilityCorePayload.TYPE,
                com.mcpack.dungeonmanager.net.AbilityCorePayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(
                        () -> com.mcpack.dungeonmanager.client.ClientAbilityCore.accept(payload)));
    }


    /** 数据包重载（首启 / {@code /reload}）：从 ResourceManager 资源栈重读 pool.json。 */
    private static void onAddReloadListener(net.neoforged.neoforge.event.AddReloadListenerEvent event) {
        event.addListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) rm -> {
            try {
                com.mcpack.dungeonmanager.raid.RaidPoolLoader.load(rm);
            } catch (Throwable t) {
                LOGGER.error("[dungeonmanager] failed to reload raid pool on resource reload", t);
            }
            try {
                com.mcpack.dungeonmanager.worldrule.WorldRuleKeys.load(rm);
            } catch (Throwable t) {
                LOGGER.error("[dungeonmanager] failed to reload world rule keys on resource reload", t);
            }
        });
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(TOOLS_TAB)) {
            // 副本终端（D-114 补）：挂进创造页签，不然只能 /give
            event.accept(RAID_PORTAL_ITEM);
            event.accept(RAID_REMOTE);
            event.accept(PAIR_LINK);
            event.accept(SOUL_LANTERN);
            event.accept(INSURANCE_CASE);
            event.accept(MUSIC_BOX);
            event.accept(VILLAGER_GUARDIAN_PROTOCOL);
            event.accept(VILLAGER_GUARDIAN_PROTOCOL_BOUND);
            event.accept(CAPITAL_SCYTHE);
            event.accept(METAL_BOOKSHELF_ITEM);
        }
    }
}
