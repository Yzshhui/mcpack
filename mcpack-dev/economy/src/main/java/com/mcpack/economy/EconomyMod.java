package com.mcpack.economy;

import com.mcpack.economy.block.ShopTerminalBlock;
import com.mcpack.economy.menu.ShopTerminalMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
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
 * 经济 mod（D-043 / D-044）：玩家余额（纯数字）+ 价目表 + 硬币物品 + 商店方块。
 * 副本那边（dungeonmanager）是本 mod 的下游，依赖方向单向：它要硬币物品 id 和余额接口。
 */
@Mod(EconomyMod.MODID)
public final class EconomyMod {
    public static final String MODID = "mcpack_economy";
    public static final Logger LOGGER = LoggerFactory.getLogger(MODID);

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MODID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, MODID);

    /** 商店方块 / 回收入口（D-043）：右键开 UI。 */
    public static final DeferredBlock<ShopTerminalBlock> SHOP_TERMINAL = BLOCKS.register("shop_terminal",
            () -> new ShopTerminalBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.GOLD)
                    .strength(3.5F)
                    .sound(SoundType.METAL)
                    .noOcclusion()
                    .pushReaction(PushReaction.BLOCK)));

    public static final DeferredItem<BlockItem> SHOP_TERMINAL_ITEM =
            ITEMS.registerSimpleBlockItem("shop_terminal", SHOP_TERMINAL);

    /** 实物硬币（D-042）：副本箱子 loot 低概率掉，本 mod 只提供物品本身。 */
    public static final DeferredItem<Item> COIN = ITEMS.registerSimpleItem("coin");

    private static final ResourceKey<CreativeModeTab> TOOLS_TAB = ResourceKey.create(
            Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("tools_and_utilities"));

    public static final DeferredHolder<MenuType<?>, MenuType<ShopTerminalMenu>> SHOP_MENU =
            MENUS.register("shop_terminal", () -> new MenuType<>(ShopTerminalMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public EconomyMod(IEventBus modBus) {
        BLOCKS.register(modBus);
        ITEMS.register(modBus);
        MENUS.register(modBus);
        modBus.addListener(this::addCreative);
        modBus.addListener(this::registerPayloads);
        // 数值真源在数据包（data/mcpack_economy/prices.json、shop.json）：构造时先把 jar 自带的读进来当出厂值；
        // 服务端资源重载（首启 / /reload）再由下面这个 listener 从资源栈里读数据包覆盖。
        PriceTable.loadBundled();
        Balance.setup();
        ShopCatalog.loadBundled();
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(EconomyMod::onAddReloadListener);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(EconomyMod::onPlayerClone);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(EconomyMod::onPlayerLoggedIn);
        LOGGER.info("[mcpack_economy] init: {} prices, {} shop goods, coin value {}",
                PriceTable.size(), ShopCatalog.entries().size(), Balance.COIN_VALUE);
    }

    /** 服务端资源重载（首启 / {@code /reload}）：从 ResourceManager 资源栈重读 prices.json / shop.json。 */
    private static void onAddReloadListener(net.neoforged.neoforge.event.AddReloadListenerEvent event) {
        event.addListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) rm -> {
            try {
                EconomyDataPack.reload(rm);
            } catch (Throwable t) {
                LOGGER.error("[mcpack_economy] failed to reload economy data on resource reload", t);
            }
        });
    }

    /** 商店解锁同步包（D-107）：服务端发计数，客户端重算可见货单。 */
    private void registerPayloads(net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");
        registrar.playToClient(
                ShopUnlockPayload.TYPE,
                ShopUnlockPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> ShopUnlocks.applySynced(payload)));
    }

    /** 登录时把商店解锁计数从存档读出来并同步给这个玩家（D-107）。 */
    private static void onPlayerLoggedIn(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof net.minecraft.server.level.ServerPlayer player) {
            ShopUnlocks.onPlayerLogin(player);
        }
    }

    /**
     * 死亡重生 / 换维度时 NeoForge 会克隆玩家实体，根上的持久 NBT 不跟着走（见 Balance.copy），
     * 余额得自己搬过去：不搬的话死一次余额清零。
     */
    private static void onPlayerClone(net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone event) {
        Balance.copy(event.getOriginal(), event.getEntity());
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey().equals(TOOLS_TAB)) {
            event.accept(SHOP_TERMINAL_ITEM);
            event.accept(COIN);
        }
    }
}
