# LootRun Price Calculation

This document describes the current LootRun 1.0.6 price flow.

## Overview

LootRun separates three price concepts:

| Name | Meaning |
| --- | --- |
| Unit value | Internal sell value of one item. This is used by extraction value, sell quotes, RarityCore mapping, and recipe derivation. |
| Shop price | Optional author-entered buy price shown in the trade terminal. |
| Buy price | Final price paid by the player when buying from the trade terminal. |

Normal flow:

```text
ItemStack
-> normalize pricing identity
-> calculate unit value
-> apply trade config, visibility, and buy multiplier
-> final buy/sell quote
```

## Manual Prices

Manual shop prices and recipe seeds are now separate.

| Field | Stored in | Affects shop buy/sell quote | Affects recipe-derived prices |
| --- | --- | ---: | ---: |
| `baseValues` | `config/lootrun/trade/catalog.json` | yes | no |
| `manualBaseSeeds` | `config/lootrun/trade/catalog.json` | indirectly through unit value | yes |

The trade terminal's **Set Price** button writes a shop price only:

```text
buyUnit = configured shop price
sellUnit = round(configured shop price / buyMultiplier)
```

This does not seed the recipe economy. Editing one finished item price no longer makes all recipes using that item inherit the edited shop value.

The existing network action `base_value` writes `manualBaseSeeds`. That value is an internal unit value and participates in recipes. This is intended for pack authors who deliberately want to define a missing raw material seed.

## Unit Value Sources

`ItemValueService.unitValue` calculates one item's internal unit value. LootRun no longer treats all sources as equal `max(...)` candidates. Each source is interpreted through `PricePolicy` before values are combined, so ordinary recipe products are not accidentally locked by a stray hardcoded value.

Current raw inputs before policy interpretation:

```text
manualBaseSeeds
hardcoded base material / drop / rare-item value
generated recipe cache value
live server recipe value
potion and brewing value
enchantment premium
dye, armor-trim, painting, and suspicious-stew modifiers
smithing upgrade value
bucket content runtime value
TaCZ installed attachment value
```

TaCZ-family guns with installed attachments use:

```text
unitValue = max(unitValue, bareGunValue + unique installed AttachmentId values)
```

Normal incidental NBT is stripped before pricing. TaCZ-family stacks keep stable `GunId`, `AmmoId`, or `AttachmentId` identity NBT.

## Enchanted Items And Books

Enchanted books and enchanted gear use `StoredEnchantments` / `Enchantments` as runtime price data. An enchanted book is priced as a normal book plus enchantment premium.

For each enchantment:

```text
costLevels = average(enchantment.minCost(level), enchantment.maxCost(level))
costLevels *= rarityMultiplier
costLevels *= 1.35 if treasure enchantment
costLevels *= 0.25 if curse enchantment
```

Rarity multipliers are `COMMON x1.0`, `UNCOMMON x1.15`, `RARE x1.35`, and `VERY_RARE x1.65`.

The summed cost levels are capped to 100 effective levels, then converted to a premium:

```text
premium =
  ceil(experienceToReachLevel(effectiveLevels) * 0.20)
  + effectiveLevels * 35
  + enchantmentCount * 100
```

This keeps low-level enchants modest while making high-level books such as Protection IV and Feather Falling IV meaningfully more valuable than plain books.

## Price Policies

LootRun currently uses these policies:

| Policy | Meaning | Priority behavior |
| --- | --- | --- |
| `MANUAL_SHOP_ONLY` | Author-entered Shop Price in `baseValues`. | Controls trade-terminal buy price and derived sell quote only. It does not seed recipes. |
| `MANUAL_BASE_SEED` | Author-entered recipe seed in `manualBaseSeeds`. | Treated as a base material anchor and participates in recipes. |
| `BASE_MATERIAL` | Raw materials, ores, common drops, world materials, and explicit mod material anchors. | Used as raw material anchor and recipe seed. It keeps the anchor value even if a recipe also exists. |
| `RECIPE_DERIVED` | Ordinary craftable or processable products. | Preferred for craftable or processable products. Generated/live recipe value wins before hardcoded fallback. |
| `LOCKED_SPECIAL` | Boss drops, rare artifacts, economy-locked items, trophies, blueprints, functional special items, and explicit special prices. | Uses the locked value first. Runtime modifiers may still add their own current-stack value where applicable. |
| `RUNTIME_SPECIAL` | Potions, enchantments, trims, dyed items, buckets, TaCZ NBT identity, installed attachments, and similar current-stack data. | Calculated from the current stack and then compared against the policy result. |

The simplified selection logic is:

```text
recipeSource = max(generatedRecipeValue, liveRecipeValue, smithingUpgradeValue)
policyValue =
  LOCKED_SPECIAL  -> locked/base value, fallback recipe
  BASE_MATERIAL   -> anchor value, fallback recipe
  RECIPE_DERIVED  -> recipe value, fallback base
  NONE            -> recipe value only

unitValue = max(policyValue, runtimeSpecialValue)
TaCZ gun  = max(unitValue, bareGunPolicyValue + installedAttachmentValues)
```

This means a normal item that has a recipe should be recipe-led. If a future hardcoded entry accidentally covers a craftable product but is not classified as `BASE_MATERIAL` or `LOCKED_SPECIAL`, the recipe value wins.

## Base Values

Hardcoded values live in `ItemValueService.explicitBaseValue` and are documented in `BASE_MATERIAL_PRICES.md`.

The base table is limited to:

- base raw materials and ores
- common world materials
- plants, raw food, and mob drops
- structure, boss, and treasure items
- selected optional-mod raw materials and rare drops

Craftable or processable outputs should usually not be hardcoded. Nuggets, metal blocks, sheets, plates, machine parts, normal tools, normal armor, and most intermediate components are expected to come from recipes.

`explicitBaseValue` now uses a no-explicit-value sentinel internally instead of treating `0` as a real item price.

The trade editor's Base Material Filter is intentionally wider than the priced anchor table. It shows priced anchors, manual base seeds, common material tag anchors, and no-price ingredient-only recipe inputs so pack authors can quickly find missing raw-material seeds without LootRun inventing a price for them.

## Tag Overrides

Ingredient alternatives normally use the cheapest valid option. Some tags are standardized so one cheap substitute cannot drag down an entire recipe family.

| Ingredient group | Override value |
| --- | ---: |
| `minecraft:stone_tool_materials` | 8 |
| `minecraft:stone_crafting_materials` | 8 |
| overworld base stone fallback items | 8 |
| `minecraft:logs` | 12 |
| `minecraft:wool` | 12 |
| `forge:ingots/iron` and `c:ingots/iron` | 70 |
| `forge:ingots/gold` and `c:ingots/gold` | 150 |
| `forge:ingots/copper` and `c:ingots/copper` | 28 |
| `forge:ingots/silver` and `c:ingots/silver` | 220 |
| `forge:ingots/steel` and `c:ingots/steel` | 220 |
| `forge:ingots/lead` and `c:ingots/lead` | 120 |
| `forge:ingots/tungsten` and `c:ingots/tungsten` | 620 |
| `forge:ingots/zinc` and `c:ingots/zinc` | 42 |
| `forge:nuggets/zinc` and `c:nuggets/zinc` | 4 |

`minecraft:planks` is not a fixed base value. It is derived from logs through recipes.

For common material tags, every non-empty ingredient option must match the same override value. Mixed tags without a shared override still fall back to the cheapest valid option.

## Recipe Formula

Live server recipe pricing uses:

```text
recipeValue = ceil((sum(inputValue * count) + processingCost) / outputCount)
recipeValue = ceil(recipeValue * recipeMultiplier)
```

If multiple recipes produce the same item, LootRun uses the cheapest valid recipe.

Default multipliers:

| Recipe type | Multiplier |
| --- | ---: |
| crafting, 1-2 occupied ingredients | 1.00 |
| crafting, 3-5 occupied ingredients | 1.02 |
| crafting, 6+ occupied ingredients | 1.05 |
| stonecutting | 1.00 |
| smelting | 1.05 |
| blasting | 1.05 |
| smoking | 1.05 |
| campfire cooking | 1.03 |
| smithing | 1.10 |
| Create pressing | 1.05 |
| Create mixing | 1.10 |
| Create sequenced assembly | 1.20 |
| Ice and Fire dragonforge | 1.15 |
| other supported mod recipe types | 1.10 |

Cooking still adds a small fuel-based processing cost. Ice and Fire dragonforge adds a fixed processing cost plus its multiplier.

## Bucket Runtime Values

Filled buckets are not fixed base materials. They are valued from the empty bucket recipe plus a small content premium:

| Item | Formula |
| --- | --- |
| `minecraft:water_bucket` | bucket + 0 |
| `minecraft:lava_bucket` | bucket + 10 |
| `minecraft:powder_snow_bucket` | bucket + 10 |
| `minecraft:milk_bucket` | bucket + 15 |

With the default iron ingot anchor, the empty bucket is recipe-derived from three iron ingots.

## Visibility And Sellability

`TradePricingService.quote` decides whether an item can appear in buy/sell actions after the price is known.

Important rules:

- Items with no price source are hidden from normal buy and sell lists.
- Hard-hidden internal items are never tradable.
- `cannotBuyItems` blocks buying by base item ID.
- `cannotSellItems` blocks selling by base item ID.
- Hidden/shown item lists and category rules can override normal terminal visibility.
- Filled containers cannot be bought by default.
- Filled containers cannot be sold unless `allowContainerSell` is enabled or the item is listed in `containerSellWhitelist`.
- Filled-container detection checks non-empty `Items`, `Inventory`, and `BlockEntityTag.Items` or `BlockEntityTag.Inventory` lists.

The container rule exists to prevent shulker boxes, backpacks, modded storage items, and similar containers from being used for nested item value exploits.

Default:

```text
allowContainerSell = false
```

Use `containerSellWhitelist` only for items that are known safe in the pack.

## Durability

Damageable items apply durability only to sell value:

```text
sellUnit = floor(sellUnit * remainingDurabilityRatio)
```

The remaining durability ratio is clamped to at least `5%`, so a nearly broken tool or weapon still has a small salvage value. Buy price is not reduced by the item's current durability because bought items should normally be full-quality shop entries.

## Generated Recipe Cache

Generated recipe prices are saved at:

```text
config/lootrun/generated/recipe_prices.json
```

Legacy path:

```text
config/lootrun/generated_recipe_prices.json
```

The generated cache now includes:

- cache format version
- loaded mod signature
- LootRun price-rule signature
- manual base seed signature

If any of those change, LootRun ignores the old generated cache so stale prices cannot keep overriding the new economy.

Manual shop price edits do not trigger a recipe rescan. Manual base seed edits, JEI scan output, `/reload`, or a restart/re-enter can refresh derived prices.

## RarityCore Mapping

When RarityCore price integration is enabled, LootRun maps the current LootRun sell value to the seven configured RarityCore tiers.

Default minimum sell values:

| Level | Minimum sell value |
| ---: | ---: |
| 1 | 1 |
| 2 | 90 |
| 3 | 220 |
| 4 | 900 |
| 5 | 2,800 |
| 6 | 6,200 |
| 7 | 12,000 |

LootRun no longer writes its calculated rarity into RarityCore's shared item registry map, no longer generates RarityCore NBT files, and no longer installs TaCZ cache-bypass NBT marker rules.

While `rarityCorePriceIntegration` is enabled, LootRun clears RarityCore's automatic rarity map, keeps RarityCore's `auto_rarity.json` empty so the auto scheduler does not repopulate it, and disables RarityCore's runtime ID/NBT caches. This makes RarityCore ask LootRun for the current stack's price-based rarity instead of reusing automatic or item-ID cached results. TaCZ guns and attachments still use LootRun's NBT-aware price identity, but the rarity level is decided only by the final LootRun sell value and the configured thresholds.
