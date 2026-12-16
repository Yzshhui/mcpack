# LootRun Base Material Prices

This document lists the current hardcoded unit base prices used by LootRun 1.0.6.

Notes:

- Values are unit sell values before stack count multiplication.
- Craftable or processable products are intentionally omitted unless LootRun gives them a special explicit value.
- Nuggets, metal blocks, sheets, plates, normal equipment, and machine parts should normally be recipe-derived.
- Optional-mod rows only apply when that item exists in the pack.
- `No explicit value` means the item should continue to recipe, generated recipe, runtime special, or no-price handling.

## Rarity Floors

Some optional mod artifacts still use helper floors when they are better treated as rare drops than recipe products.

| Tier | Value |
| --- | ---: |
| 1 | 0 |
| 2 | 90 |
| 3 | 220 |
| 4 | 900 |
| 5 | 2,800 |
| 6 | 6,200 |
| 7 | 12,000 |

## Vanilla Anchors

### Ores, Raw Materials, And Gems

| Item | Value |
| --- | ---: |
| `minecraft:netherite_scrap` | 700 |
| `minecraft:ancient_debris` | 760 |
| `minecraft:raw_gold` | 120 |
| `minecraft:raw_iron` | 56 |
| `minecraft:raw_copper` | 22 |
| `minecraft:diamond` | 520 |
| `minecraft:emerald` | 320 |
| `minecraft:gold_ingot` | 150 |
| `minecraft:iron_ingot` | 70 |
| `minecraft:copper_ingot` | 28 |
| `minecraft:redstone` | 22 |
| `minecraft:lapis_lazuli` | 28 |
| `minecraft:coal` | 18 |
| `minecraft:charcoal` | 16 |
| `minecraft:quartz` | 24 |
| `minecraft:flint` | 8 |
| `minecraft:clay_ball` | 6 |
| `minecraft:glowstone_dust` | 55 |
| `minecraft:honeycomb` | 35 |
| `minecraft:amethyst_shard` | 45 |
| `minecraft:prismarine_shard` | 45 |
| `minecraft:prismarine_crystals` | 70 |
| `minecraft:echo_shard` | 850 |
| `minecraft:disc_fragment_5` | 180 |

### Ore Blocks

| Item | Value |
| --- | ---: |
| `minecraft:coal_ore` | 18 |
| `minecraft:deepslate_coal_ore` | 24 |
| `minecraft:copper_ore` | 22 |
| `minecraft:deepslate_copper_ore` | 28 |
| `minecraft:iron_ore` | 58 |
| `minecraft:deepslate_iron_ore` | 68 |
| `minecraft:gold_ore` | 125 |
| `minecraft:deepslate_gold_ore` | 145 |
| `minecraft:redstone_ore` | 26 |
| `minecraft:deepslate_redstone_ore` | 32 |
| `minecraft:lapis_ore` | 34 |
| `minecraft:deepslate_lapis_ore` | 42 |
| `minecraft:emerald_ore` | 400 |
| `minecraft:deepslate_emerald_ore` | 400 |
| `minecraft:diamond_ore` | 560 |
| `minecraft:deepslate_diamond_ore` | 560 |
| `minecraft:nether_gold_ore` | 125 |
| `minecraft:nether_quartz_ore` | 32 |

### World Materials

| Item or group | Value |
| --- | ---: |
| `minecraft:dirt`, `grass_block`, `coarse_dirt`, `rooted_dirt`, `mud` | 2 |
| `minecraft:sand`, `red_sand`, `gravel` | 3 |
| `minecraft:cobblestone`, `stone`, `cobbled_deepslate`, `deepslate`, `tuff`, `calcite` | 8 |
| `minecraft:netherrack`, `soul_sand`, `soul_soil` | 4 |
| `minecraft:end_stone`, `blackstone`, `basalt` | 8 |
| `minecraft:obsidian` | 45 |
| `minecraft:crying_obsidian` | 95 |
| `minecraft:ice` | 8 |
| `minecraft:packed_ice` | 24 |
| `minecraft:blue_ice` | 180 |
| `minecraft:snowball` | 1 |
| `minecraft:snow_block` | 4 |
| `minecraft:terracotta` | 8 |
| Any colored `minecraft:*_terracotta` | 10 |

Packed ice and blue ice are intentionally economic anchors, not recipe-derived values. They are kept lower than full vanilla compression math because ice farms can otherwise inflate the economy too quickly.

Filled buckets are not hardcoded here. They are runtime-derived from the empty bucket recipe plus a small content premium.

### Plants And Raw Food

| Item or group | Value |
| --- | ---: |
| `minecraft:wheat_seeds`, `beetroot_seeds`, `melon_seeds`, `pumpkin_seeds`, `torchflower_seeds`, `pitcher_pod` | 3 |
| `minecraft:wheat`, `carrot`, `potato`, `beetroot` | 6 |
| `minecraft:poisonous_potato` | 12 |
| `minecraft:apple` | 10 |
| `minecraft:melon_slice` | 3 |
| `minecraft:melon`, `pumpkin` | 18 |
| `minecraft:sweet_berries` | 5 |
| `minecraft:glow_berries` | 16 |
| `minecraft:chorus_fruit` | 35 |
| `minecraft:sugar_cane`, `cactus`, `bamboo`, `kelp` | 4 |
| `minecraft:cocoa_beans` | 10 |
| `minecraft:nether_wart` | 28 |
| `minecraft:crimson_fungus`, `warped_fungus` | 14 |
| `minecraft:brown_mushroom`, `red_mushroom` | 10 |
| `minecraft:sea_pickle`, `lily_pad`, `vine`, `glow_lichen`, `hanging_roots`, `big_dripleaf`, `small_dripleaf` | 10 |
| `minecraft:torchflower`, `pitcher_plant`, `spore_blossom` | 35 |
| `minecraft:pink_petals` | 8 |
| `minecraft:grass`, `fern`, `dead_bush`, `seagrass` | 2 |
| Small vanilla flowers | 6 |
| Tall vanilla flowers | 9 |

### Mob Drops And Raw Meat

| Item or group | Value |
| --- | ---: |
| `minecraft:rotten_flesh` | 6 |
| `minecraft:bone` | 14 |
| `minecraft:string` | 12 |
| `minecraft:spider_eye` | 28 |
| `minecraft:gunpowder` | 38 |
| `minecraft:slime_ball` | 45 |
| `minecraft:magma_cream` | 75 |
| `minecraft:phantom_membrane` | 140 |
| `minecraft:rabbit_foot` | 95 |
| `minecraft:rabbit_hide` | 16 |
| `minecraft:leather` | 28 |
| `minecraft:feather` | 10 |
| `minecraft:egg` | 5 |
| `minecraft:ink_sac`, `glow_ink_sac` | 18 |
| `minecraft:scute` | 140 |
| Raw pork, beef, chicken, mutton, rabbit, cod, and salmon | 12 |
| `minecraft:pufferfish` | 55 |
| `minecraft:tropical_fish` | 28 |

### Treasure, Boss, And Structure Items

| Item or group | Value |
| --- | ---: |
| `minecraft:netherite_upgrade_smithing_template` | 850 |
| `minecraft:ender_pearl` | 170 |
| `minecraft:blaze_rod` | 210 |
| `minecraft:ghast_tear` | 420 |
| `minecraft:shulker_shell` | 900 |
| `minecraft:totem_of_undying` | 2,600 |
| `minecraft:nether_star` | 4,200 |
| `minecraft:dragon_breath` | 760 |
| `minecraft:dragon_egg` | 9,000 |
| `minecraft:heart_of_the_sea` | 1,600 |
| `minecraft:nautilus_shell` | 230 |
| `minecraft:enchanted_golden_apple` | 3,600 |
| `minecraft:saddle`, `name_tag` | 450 |
| `minecraft:elytra` | 5,200 |
| `minecraft:trident` | 2,200 |
| `minecraft:experience_bottle` | 95 |
| `minecraft:diamond_horse_armor` | 1,600 |
| `minecraft:golden_horse_armor` | 900 |
| `minecraft:iron_horse_armor` | 520 |
| Any `minecraft:music_discs` item tag entry | 1,200 |
| Any `minecraft:trim_templates` item tag entry | 850 |

### Item Tag Overrides

| Tag or group | Value |
| --- | ---: |
| `minecraft:logs` | 12 |
| `minecraft:stone_tool_materials` | 8 |
| `minecraft:stone_crafting_materials` | 8 |
| Overworld base stone fallback items | 8 |
| `minecraft:wool` | 12 |
| `forge:ingots/iron`, `c:ingots/iron` | 70 |
| `forge:ingots/gold`, `c:ingots/gold` | 150 |
| `forge:ingots/copper`, `c:ingots/copper` | 28 |
| `forge:ingots/silver`, `c:ingots/silver` | 220 |
| `forge:ingots/steel`, `c:ingots/steel` | 220 |
| `forge:ingots/lead`, `c:ingots/lead` | 120 |
| `forge:ingots/tungsten`, `c:ingots/tungsten` | 620 |
| `forge:ingots/zinc`, `c:ingots/zinc` | 42 |
| `forge:nuggets/zinc`, `c:nuggets/zinc` | 4 |

`minecraft:planks` has no explicit value and is recipe-derived from logs.

## Optional Mod Anchors

### Create

| Item or group | Value |
| --- | ---: |
| `create:raw_zinc` | 34 |
| `create:zinc_ingot` | 42 |
| `create:crushed_raw_zinc` | 38 |
| `create:experience_nugget` | 40 |
| `create:zinc_ore` | 46 |
| `create:deepslate_zinc_ore` | 54 |

Create alloys, sheets, nuggets, tubes, rose quartz parts, precision mechanisms, and blaze cakes are recipe-derived.

### The Twilight Forest

| Item or group | Value |
| --- | ---: |
| `twilightforest:uncrafting_table` | 12,000 |
| `twilightforest:ore_magnet`, `block_and_chain`, `phantom_helmet`, `phantom_chestplate` | 900 |
| Giant tools and named boss trophies | 6,200 |
| `twilightforest:liveroot` | 110 |
| `twilightforest:raw_ironwood` | 200 |
| `twilightforest:steeleaf_ingot` | 420 |
| `twilightforest:fiery_blood`, `fiery_tears` | 3,200 |
| `twilightforest:armor_shard` | 220 |
| `twilightforest:armor_shard_cluster`, `knightmetal_ingot` | 1,400 |
| `twilightforest:arctic_fur` | 120 |
| `twilightforest:alpha_yeti_fur` | 760 |
| `twilightforest:borer_essence` | 140 |
| `twilightforest:carminite` | 1,600 |
| `twilightforest:raven_feather` | 160 |
| `twilightforest:torchberries` | 120 |
| `twilightforest:magic_map_focus` | 320 |
| `twilightforest:maze_map_focus` | 1,200 |
| `twilightforest:maze_wafer` | 48 |
| `twilightforest:raw_meef` | 60 |
| Any `twilightforest:*_trophy` | 6,200 |
| Any `twilightforest:arctic_*` fallback | 220 |
| Any `twilightforest:phantom_*` fallback | 900 |
| Any `twilightforest:giant_*` fallback | 6,200 |

Ironwood ingots, fiery ingots, fiery equipment, and knightmetal equipment are recipe-derived when recipes exist.

### Ice and Fire

| Item or group | Value |
| --- | ---: |
| `iceandfire:silver_ingot` | 240 |
| `iceandfire:raw_silver` | 170 |
| `iceandfire:sapphire_gem` | 300 |
| `iceandfire:dragonbone` | 1,200 |
| Fire, ice, and lightning dragon blood | 4,200 |
| Fire, ice, and lightning dragon heart | 3,200 |
| `iceandfire:dragon_horn`, `dragon_flute`, `dragon_stick` | 420 |
| `iceandfire:manuscript` | 90 |
| `iceandfire:bestiary` | 320 |
| Dragon summoning crystals | 480 |
| `iceandfire:hippogryph_talon` | 420 |
| `iceandfire:hippogryph_egg` | 1,400 |
| `iceandfire:hippocampus_fin` | 620 |
| `iceandfire:shiny_scales` | 260 |
| `iceandfire:siren_tear` | 1,600 |
| `iceandfire:hydra_fang` | 920 |
| `iceandfire:hydra_heart` | 3,600 |
| `iceandfire:cyclops_eye` | 2,200 |
| `iceandfire:dread_shard` | 420 |
| `iceandfire:wither_shard` | 320 |
| `iceandfire:witherbone` | 240 |
| `iceandfire:gorgon_head` | 5,200 |
| Listed lich and dread boss weapons | 6,200 |
| Any `iceandfire:dragonsteel_*_ingot` | 4,900 |
| Any `iceandfire:dragonscales_*` | 1,600 |
| Any `iceandfire:sea_serpent_scales_*` | 900 |
| Any `iceandfire:dragonegg_*` | 2,600 |
| Any `iceandfire:dragon_skull_*` | 1,600 |
| Any other `iceandfire:*_skull` | 1,400 |
| Any `iceandfire:deathworm_chitin_*` | 260 |
| Any `iceandfire:troll_leather_*` | 340 |

Dragonsteel equipment, dragonbone weapons, tide equipment, and dragon armor are recipe-derived when recipes exist.

### Cataclysm

| Item or group | Value |
| --- | ---: |
| `cataclysm:black_steel_ingot` | 980 |
| `cataclysm:coral_chunk` | 320 |
| `cataclysm:crystallized_coral_fragments` | 260 |
| `cataclysm:crystallized_coral` | 1,300 |
| `cataclysm:void_jaw` | 320 |
| `cataclysm:koboleton_bone` | 120 |
| `cataclysm:amethyst_crab_shell` | 280 |
| `cataclysm:amethyst_crab_meat` | 140 |
| `cataclysm:monstrous_eye`, `cursed_eye` | 1,600 |
| Elemental eye items | 2,200 |
| `cataclysm:void_core` | 4,800 |
| `cataclysm:sticky_gloves` | 900 |
| `cataclysm:strange_key` | 3,600 |
| `cataclysm:abyssal_egg` | 5,200 |
| Ignitium and cursium upgrade templates | 1,200 |
| Listed Cataclysm boss artifacts and gear | 6,200 |
| Any `cataclysm:ignitium_*` or `cataclysm:cursium_*` fallback | 6,200 |
| Any `cataclysm:*_head` or `cataclysm:*_skull` | 1,400 |
| Any `cataclysm:*_bucket` | 420 |

### Touhou Little Maid

| Item or group | Value |
| --- | ---: |
| `maid_backpack_small` | 140 |
| `maid_backpack_middle` | 280 |
| `maid_backpack_big` | 520 |
| Crafting table, furnace, tank, and ender chest backpacks | 900 |
| `film` | 280 |
| `camera` | 220 |
| `photo` | 320 |
| Gohei, servant bell, broom, fox scrolls, maid beacon | 900 |
| `ultramarine_orb_elixir` | 2,100 |
| Protection baubles | 1,700 |
| `item_magnet_bauble` | 2,200 |
| `mute_bauble` | 700 |
| `nimble_fabric` | 900 |
| `garage_kit`, `computer` | 520 |
| `keyboard`, `wireless_io`, `kappa_compass`, `trumpet` | 320 |
| Listed furniture and decor | 180 |

### Superb Warfare

| Item or group | Value |
| --- | ---: |
| `superbwarfare:lead_ingot` | 120 |
| `superbwarfare:silver_ingot` | 220 |
| `superbwarfare:tungsten_ingot` | 620 |
| `superbwarfare:steel_ingot` | 220 |
| `superbwarfare:cemented_carbide_ingot` | 780 |
| `superbwarfare:raw_cemented_carbide_powder` | 640 |
| `superbwarfare:iron_powder` | 90 |
| `superbwarfare:coal_powder` | 24 |
| Common blueprints | 900 |
| Epic blueprints | 2,400 |
| Legendary blueprints | 5,400 |
| Galena ore | 90 |
| Deepslate galena ore | 105 |
| Silver ore | 160 |
| Deepslate silver ore | 180 |
| Scheelite ore | 320 |
| Deepslate scheelite ore | 360 |

Superb Warfare plates, powders made from recipes, batteries, material packs, CPUs, cores, drones, motors, propellers, missile engines, gun parts, and armament modules are recipe-derived when recipes exist.

Superb Warfare blueprint matcher:

| Blueprint tier | Matcher |
| --- | --- |
| Common | Any path ending with `_blueprint` that is not epic or legendary. |
| Epic | Item path starts with `epic_` or ends with `_epic_blueprint`. |
| Legendary | Item path starts with `legendary_` or ends with `_legendary_blueprint`. |
