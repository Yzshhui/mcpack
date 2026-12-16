package com.mcpack.economy;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * 经济数值的数据包入口：价目表 {@code data/mcpack_economy/prices.json}、货单 {@code data/mcpack_economy/shop.json}。
 *
 * <p>服务端资源栈里（{@code ResourceManager}）直接取最上面那份：世界存档放一个数据包覆盖
 * （{@code datapacks/<包>/data/mcpack_economy/prices.json}，要 pack.mcmeta，{@code /reload} 生效）
 * 就盖掉 jar 自带的出厂值；被禁用的包不生效，zip 包也认得。资源栈里没有这份文件就退回 jar 自带的。
 * JSON 写错时解析失败、保持上一份表不动（不把商店/回收口弄空）。</p>
 */
public final class EconomyDataPack {

    private EconomyDataPack() {
    }

    /** 服务端资源重载（首启 / {@code /reload}）时调一次。永不抛异常。 */
    public static void reload(ResourceManager resources) {
        reloadPrices(resources);
        reloadShop(resources);
    }

    private static void reloadPrices(ResourceManager resources) {
        Optional<Resource> res = resources.getResource(PriceTable.PRICES_ID);
        if (res.isEmpty()) {
            EconomyMod.LOGGER.info("[mcpack_economy] prices.json not in resource packs, using bundled");
            PriceTable.loadBundled();
            return;
        }
        try (InputStream in = res.get().open()) {
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            if (PriceTable.loadFromJson(json)) {
                EconomyMod.LOGGER.info("[mcpack_economy] prices loaded from pack '{}' ({} entries)",
                        res.get().sourcePackId(), PriceTable.size());
            } else {
                EconomyMod.LOGGER.error("[mcpack_economy] prices from pack '{}' failed to parse, keeping previous table",
                        res.get().sourcePackId());
            }
        } catch (Exception e) {
            EconomyMod.LOGGER.error("[mcpack_economy] failed to read prices.json from pack '{}', keeping previous table",
                    res.get().sourcePackId(), e);
        }
    }

    private static void reloadShop(ResourceManager resources) {
        Optional<Resource> res = resources.getResource(ShopCatalog.SHOP_ID);
        if (res.isEmpty()) {
            EconomyMod.LOGGER.info("[mcpack_economy] shop.json not in resource packs, using bundled");
            ShopCatalog.loadBundled();
            return;
        }
        try (InputStream in = res.get().open()) {
            String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            if (ShopCatalog.loadFromJson(json)) {
                EconomyMod.LOGGER.info("[mcpack_economy] shop catalog loaded from pack '{}' ({} entries)",
                        res.get().sourcePackId(), ShopCatalog.entries().size());
            } else {
                EconomyMod.LOGGER.error("[mcpack_economy] shop.json from pack '{}' failed to parse, keeping previous catalog",
                        res.get().sourcePackId());
            }
        } catch (Exception e) {
            EconomyMod.LOGGER.error("[mcpack_economy] failed to read shop.json from pack '{}', keeping previous catalog",
                    res.get().sourcePackId(), e);
        }
    }
}
