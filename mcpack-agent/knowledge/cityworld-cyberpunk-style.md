# CityWorld: Cyberpunk 建筑风格拆解（v1）

> 2026-12-20。来源：拆 `cityworld_cyberpunk-1.0.1+mc1.21.1.jar`（8,171,581 B，md5 `10c806a55770974f9f2044c6d5451975`，GPL-3.0-only）+ `cityworld-7.7.1+mc1.21.1.jar`（3,411,191 B，md5 `40a60b7b5a274e050cf6e72e57fbac01`，GPL-3.0-only）两份 jar 的数据，加上进游戏生成世界实看（`cityworld-show`）。
> 配套色板页：`cityworld-cyberpunk-palette.html`（从 jar 抽的 85 个方块贴图，按用途分组）。

## 一句话

它的「好看」不是画出来的，是一套能写成表的规则：**每栋楼 8 个材质槽（wall/window/trim/floor/roof/foundation/post/door/stairs）+ 5 条立面语法（层高 / 内收 / 窗带 / 腰线 / 收分）+ 一整套立面附着件和街面道具 + 街区配比**。楼层、窗、门全是 CityWorld ReForged 的 ChunkGenerator（`cityworld:city`）按这些 JSON 现算的，不是手摆结构。

## 1. 它是怎么搭的（数据形态）

- 本体是**世界类型**不是结构：`data/cityworld_cyberpunk/worldgen/world_preset/cyberpunk.json`，generator = `cityworld:city`，`settings` = `cityworld_cyberpunk:cyberpunk`，`style` = `modern`，`biome_source` = `cityworld:climate`。
  - nether/end 也是 `cityworld:city` 的变体（`style: apocalypse` / `floating`），主世界才是 cyberpunk look。
- `world_settings/cyberpunk.json`：世界级参数（地段配比、楼高上限、市场街概率、车流、采光/衰败）。
- `cityworld/building/*.json` 5 条：5 种自定建筑（企业金字塔 / 企业尖塔 / 高管公寓 / 巨型公寓 / 集市广场）。每条 = 体量 + 立面语法 + 材质槽表 + 室内布局。
- `cityworld/spawn/*.json` 241 条 + `structure/**/*.nbt` 67 个：附着件/街头道具怎么撒、长什么样。
- `cityworld/shop_kind/*.json` 8 条、`cityworld/vehicle/hover_car.json`、`cityworld/airborne/aerostat.json`、`wrap/*.json` 3 条、`schematic_fitout/*.json` 10 条、`look_swap/no_wood.json`。
- 自带资源量：160 个 blockstate、14,276 个模型、1,550 张贴图、357 个 lang 键（**只有 en_us，无 zh_cn**）。

## 2. 建筑语法（5 条自定建筑逐条抄下来）

| 建筑 | 选址 | 体量 | 墙面语法 | 屋顶 | 材质槽（wall / window / trim / floor / roof） |
|---|---|---|---|---|---|
| 企业金字塔 `corporate_pyramid`（type `cityworld:pyramid`） | highrise · site 0.25 · width 3 | 层高 5、inset 2、不装饰外墙 | — | — | carbon_panel / corporate_glass / **cyan_neon** / dark_concrete / gunmetal_plating（另有 foundation polished_black_marble、post ribbed_steel、door glass_door、stairs polished_deepslate_stairs） |
| 企业尖塔 `corporate_spire` | highrise · infill 0.30 | 地面 28–60 层（above 28..60），层高 5，底层 8 | inset 1、flat、corners filled、taper [big_to_small ×2, straight]、pattern same、across [glass]、up [band, glass] | styles flat/edged，features helipad/skylight/plain | chrome_plating·obsidian_panel·white_composite_panel / mirror_glass / white_neon·cyan_neon·chrome_plating / polished_black_marble·polished_white_marble / obsidian_panel·chrome_plating |
| 高管公寓 `executive_apartments` | highrise · infill 0.20 | above 16..36 层，层高 4，底层 6 | inset 1–2、flat+rounded、taper straight、across [wgg, wwgg]、up [glass] | styles flat/edged，features skylight/plain/tile | white_composite_panel·polished_white_marble / corporate_glass·seamless_glass / blue_neon·white_neon / polished_white_marble |
| 巨型公寓 `megabuilding` | midrise · site 0.30 · width 3–4 | above 30..46 层，层高 4，底层 7 | inset 1、非 flat、taper straight、across [wwgg, wwg, wg]、up [sill, band] | styles flat/edged，features conditioners/plain/antennas | dark_concrete·grimy_concrete·stained_concrete / amber_glass·smoked_glass / pink_neon·amber_neon·grimy_tiles·vent_grille / grimy_tiles / dark_concrete |
| 集市广场 `market_square`（type `cityworld:square`） | midrise·lowrise·shopping·neighborhood · site 0.40 · width 1–2 | — | — | — | 地板 market_paving_slab |

室内布局（`interior` 也写在建筑定义里）：ground = lobby / lounges / shop+cafe，floors = desk_rows / cubicles+offices / flats，top = boardroom / lounges / storage；layout = columns 或 walls。

**提炼成手搭可用的四条公式**：

1. **层高**：标准层 4–5 格（5 更「办公楼」，4 更「住宅」），底层大堂 6–8 格；总高 = 层数 × 层高 + 底层，尖塔 28–60 层、巨型公寓 30–46 层、公寓 16–36 层。
2. **立面三件套**：每层外墙内收（inset）1–2 格做阳台/窗台厚度；窗带按「w/g 串」规律排（`wg` / `wgg` / `wwgg` 是玻璃与墙的比例）；每层之间留 `band`（腰线）/ `sill`（窗台）/ `glass`（整圈玻璃带）做变奏。
3. **收分**：`taper` 用 `big_to_small` 往上缩一格或 `straight` 不缩；角柱用 `filled` 补角。
4. **屋顶**：`flat`（平）或 `edged`（女儿墙包边），顶上固定撒四类设备：`helipad` / `skylight` / `conditioners`（空调外机） / `antennas` / `tile`（水族缸式水箱）。

## 3. 街区与世界参数（`world_settings/cyberpunk.json` 原数）

- 地段配比（`districtMix`）：highrise 11 / midrise 18 / lowrise 13 / industrial 7 / municipal 2 / neighborhood 2 / shopping 6 / farm 1（展开自其他地段时各自再带子配比）。
- `maxBuildingFloors` 60、`boulevards` 0.15、`marketStreets` 0.2、`districtGrain` 2。
- 街道设施概率（`lots`）：marketRoundabouts 0.25、greenhouses 1.0、zenGardens 0.33、verticalFarms 0.5（9 层）、barns 1.0、streetAirships 0.04。
- 车流：streetVehicles 10（odds 1.0）、carParkVehicles 3（odds 0.6）、skybridges true。
- 衰败：`oddsOfDecayFire` 0.03（各 district 另外 4–8% ruin 概率）。
- 海：seas 0.8、rarity 0.62；居民 `spawns.residents.streets` 1.0。
- 采光：`world.look = "cyberpunk"`、`wildDecoration = "VANILLA"`；`cities.rivers` true。

## 4. 材质套件（160 个方块，按角色分）

- **路面**：`asphalt` 家族（crosswalk / half_line / half_broken_line / manhole / slab / kerb）、`paving_slab`、`sidewalk_step`、`market_paving(_slab)`、`raked_sand` + `stepping_stone`（枯山水）。
- **墙板/金属/混凝土**：`carbon_panel`、`chrome_plating`、`obsidian_panel`、`white_composite_panel`、`dark_metal_panel`、`gunmetal_plating`、`ribbed_steel`、`rusted_panel`、`rusted_ribbed_steel`、`patched_sheet_metal`、`dark_concrete`、`grimy_concrete`、`stained_concrete`、`grimy_tiles`、`black/white/green_marble` + `polished_*`。
- **玻璃**：`corporate_glass`（企业幕墙）、`mirror_glass`（镜面）、`seamless_glass`、`smoked_glass`、`amber_glass`、`glass_door`。
- **霓虹**：7 色 `neon`（cyan / amber / blue / green / pink / purple / red / white）+ 7 色 `*_neon_sign` + 7 个 `failing_*_neon`（坏灯管；进游戏能看见闪烁）；`neon_wall_sign`、`neon_hanging_sign`、`neon_wall_hanging_sign`、`wall_screen`。
- **立面附着**：`air_conditioner`、`wall_duct`、`vent_box`、`vent_grille`、`vent_plate`、`exhaust_fan`、`satellite_dish`、`whip_aerial`、`yagi_aerial`、`cable_bracket`、`junction_box`、`power_cable`、`banner_bracket`、`festoon_bracket`、`wall_pipe`、`wall_vending_machine`。
- **消防梯/结构件**：`fire_escape_grate / fire_escape_railing / fire_escape_stairs / metal_ladder / steel_post / light_truss / steel_truss`（各带 rusty 版）。
- **街具**：`kiosk`（4 种柜台 × 4 体型）、`kiosk_stool`、`market_stall`（4 色）、`food_truck`、`vending_machine`、`dumpster`、`garbage_can`、`crate_stack`、`cardboard_boxes`、`rubbish_bags`、`graffiti`（12 款）、`street_light`、`searchlight`、`warning_light`、`billboard`、`hologram`、`statue_plinth`、`rat_cage`。
- **围栏/工业**：`chainlink_fence(_gate)`、`corrugated_fence(_gate)`、`sheet_fence(_gate)`（含 worn/rusty 版）、`crane_cable / crane_hook / crane_grab / crane_magnet`、`power_cable`。
- **室内家具**：`leather_sofa / worn_sofa / black_leather_sofa`、`office_chair / plastic_chair / red_plastic_chair`、`executive_desk / metal_desk / folding_table / glass_table / metal_bench`、`dark_cabinet / grey_cabinet / sleek_cabinet / metal_locker`、`crt_terminal / desktop_computer / laptop / old_tv / tv_stack / server_rack / workstation`、`rat_cage`、`wet_roots`。

## 5. 附着件 / 街面道具（241 条 spawn 规则 + 67 个 NBT 模板）

- spawn 规则按「位置」分：`street_*` 24 / `square_*` 42 / `market_*` 28 / `round_*` 26 / `gap_*` 21（楼缝）/ `wall_*` 20（贴墙）/ `roof_*` 8 / `sign_*` 16 / `board_*` 8 / `blade_*` 4 / `alley_*` 8 / `industrial_*` 7 / `slum_*` 5 / `sky_*` 8 / `fire_escape_*` 3 / `rat_*` 2。每条都带 `styles: [cyberpunk]`、`districts`、`at`（sidewalk/roof/alley…）、`odds`、`count/count_max`。
- NBT 模板尺寸（实测）：
  - 天空全息：`holo_cat` 12×23×7（566 块）、`holo_koi` 21×18×7（257）、`holo_planet` 13×12×13（288）、`aerostat` 19×12×11（519）、`spinner` 7×5×11。
  - 消防梯：`bottom` 6×5×2 / `middle` 6×4×2 / `top` 6×4×2（窄版 6×4×1）。
  - 屋顶广告牌：`roof_3x3` 3×4×2、`roof_4x2` 4×4×2、`roof_6x3` 6×5×2。
  - 售货亭 kiosk：单 1×2×2、双 2×2×2、三 3×2×2、角 3×2×2、bare 1×2×1。
  - 摊位 stall：3×2×2 ~ 3×2×3；餐车 food_truck：4×2×2；贴墙件 ac：3×5×1、riser 2×4×1、fan_run 4×4×1。
  - 全息树：5×7×5 ~ 5×8×5。
- 街具的**密度感**：avg 一条街面（street/sidewalk）同时挂 8–10 个道具（cable span/bundle、festoon 灯串、banner、bags、vending、beam、beam_rusty）；楼缝补 cable/ac/beam；屋顶补 aerial/dish/fan/warning light。

## 6. 用在我们自己身上（霓虹界副本）

三个口子，从省到费：

1. **直接用方块**：两个 jar 已装实例，`cityworld_cyberpunk:<block>` 全部可用——我们的 NBT 结构（Archivox / BuilderMCP 搭的）直接引用这些 block id，不用画贴图。这是我们最该先用的：一套现成的沥青路、霓虹招牌、玻璃幕墙、消防梯、售货亭、广告牌。副作用：方块名是英文（mod 无 zh_cn，要显示中文得自己补 lang），配方/创造页也会一起进来。
2. **照它的「槽位表」写法**：给霓虹界 5 个副本（或以后每个手搭建筑）先列 8 槽（wall/window/trim/floor/roof/foundation/post/door/stairs）+ 层高 + 底层高 + across 窗带 + 屋顶设备，再按这个表摆方块。省得每面墙随意发挥、拼起来不像一座城。
3. **拿它的美术资产**：`art/` 下的招牌/广告/车模型、`textures/` 1550 张都是 GPL-3.0-only（GitHub 的 Licence and credits 写明）——可以直接拿去当我们的招牌/广告素材，但拷进我们自己的 mod 会让那份 mod 变成衍生作品，要按 GPL-3.0 兼容方式发布（署名 + 同许可）。只装 mod 引用方块不触发这条。

## 7. 已知没做 / 没验

- 没有把我们自己的 NBT 用这套方块搭过样板间（还没动手）。
- 没量过 CityWorld 世界的生成耗时 / 内存 / 跟 Tectonic、DH、Skyblock 的共存细节（只跑了一局 `cityworld-show`）。
- 只看了 1 个种子（20261220）和 1 个 `style: modern` / `settings: cyberpunk` 组合；其它 preset/style（city/classic/metro/apocalypse…）没看。
- 方块英文名叫「Air Conditioner」、mod 无中文；要本地化得自写 `assets/cityworld_cyberpunk/lang/zh_cn.json` 资源包覆盖（照 Cybernetics 汉化那套）。

## 8. 全息（虚拟行道树 / 全息雕像）是怎么做的

**一句话**：不是做新模型，是把普通方块（橡木原木 / 树叶）在生成那一刻偷偷换成 `cityworld_cyberpunk:hologram` 方块，客户端拿「它假装是的那块方块」的模型半透明发光重画一遍。

- **方块本体** `hologram`：`BaseEntityBlock`，`RenderShape.INVISIBLE`（世界里不画本体），`noCollission` + `noOcclusion`、`lightLevel 7`、`strength 0.1`、`SoundType.GLASS`、`pushReaction DESTROY`、`propagatesSkylightDown`、`getShadeBrightness 1.0`。
- **BlockEntity** 只存一个字段 `shown`（BlockState）：它要「显示成」哪块方块。NBT 键 `shown`，另兼容 CityWorld 核心写的旧键 `cityworld_wrapped`（`read("shown").or(() -> read("cityworld_wrapped"))`）。
- **生成时怎么换**（CityWorld ReForged 侧）：
  - `cityworld:wrap` 是 datapack 注册表（`Wraps.WRAPS`），规则字段 `target / block / odds / under / looks / styles / districts`。cyberpunk 自带三条：`holo_street_tree`（target `street_tree`，odds **0.75**，under `cyan_neon`，looks `[cyberpunk]`）、`holo_tree`（target `tree`，odds 0.30，under 同）、`holo_art`（target `art`，odds 0.40，无 under）。
  - `TreeProvider.generateStreetTree/generate` 走 `wrapped(...)` → `Wraps.draw(gen, target, keyOf(x,y,z), runnable)`：按 `keyOf(x,y,z)` 的确定性哈希抽中规则且 odds 过 → 给线程局部 `WRAPPING` 塞上 hologram 的默认方块状态 → 跑原本「普通树」的建造 runnable。`compat/Block.setBlockData` 一看到 `Wraps.wrapping()` 非空就不放原方块，改调 `Wraps.place(level, pos, wrappingState, 原方块state, 34)`：放 hologram 方块，并把 BlockEntity NBT `cityworld_wrapped` 写成原方块状态——于是每根橡木原木 / 每片树叶都变成了「假装是它的全息块」。
  - 建完树，`draw` 返回 `under` 状态；`wrapped()` 看坐标下面 y-1 那格不是空的，就把地面那块换成 `under`（cyan_neon）——投影底座。
  - 所以行道树本身还是原版橡树那套形状，只是 75% 概率被全息化；树下那块青霓虹是它改的。
- **客户端怎么画**（`client/HologramRenderer`，BlockEntityRenderer）：
  - 取 `shown` 的 BakedModel 全部方向 quads，但**邻居也是 hologram 的面就跳过**（一坨全息块拼起来是一个连续体，不会每块露六个面）；
  - 用 `RenderType.entityTranslucentEmissive(blocks 图集)` 画——半透明、自发光、不吃环境光，颜色系数 `(0.8, 0.94, 1.0)`（微偏青蓝）；
  - alpha = `0.5 + 0.08 * sin((gameTime + phase) * 0.05236)`（周期 120 tick = 6 秒的呼吸），`phase = (blockPos.asLong() * 31) mod 160`（每个方块相位不同，不会整片树一起闪）；每 160 tick 有 3 tick 的「抖一下」：alpha 乘 0.6、往 x 方向偏 1/16 格（`0.0625`）；
  - 东方第二遍叠加：把方块自己的 `hologram.png`（32×32，整张几乎透明青、只有第一行亮）按顶点 x/z 重新映射 UV，再画一层发光——全息扫面层的来源；
  - 客户端配置「Steady lights」打开时 `ticks = -1`：不呼吸、不抖，alpha 固定 0.5。
- **玩家自己拿**：合成 `城市全息` 物品 = `holographic_plate`（Holographic Plate）+ 任意非全息方块（原方块不消耗，只耗板）；物品名变成 `Holographic <方块名>`，`shown` 组件记它。放下即得同款全息块。
- **jar 里另有 3 个预制全息树模板**（`structure/holo/*.nbt`）：`tree` 5×8×5 56 块（51 hologram(shown=oak_leaves) + 4 hologram(oak_log) + 1 cyan_neon）、`palm` 5×8×5 16 块、`blossom` 5×7×5 55 块；都是「全息块 + BE 里 shown」同一套写法。

**我们自己用**：NBT 里放 `cityworld_cyberpunk:hologram`，BlockEntity nbt 写 `{shown:{Name:"minecraft:oak_leaves"}}`（或模板里自动带）；底座放一块 `cyan_neon`。想换显示内容只改 shown。

## 9. 开关：地下水道战利品箱 / 居民实体列表（D-186）

- **地下水道（sewer）的战利品箱**：`RoadLot.generateTreat` 生成，门在 `world_settings.treasures`（`CityWorldSettingsData$Treasures` 14 字段）：
  `treasuresInSewers`（布尔，false 全关）、`spawnersInSewers`（水道刷怪笼）、`oddsOfTreasureInSewers`（0.0–1.0，默认 0.5）；同族还有 `treasuresInMines/Bunkers/Buildings`、`spawnersInMines/Bunkers`、`oddsOfTreasureInMines/Bunkers/Buildings`、`oddsOfAlcoveInMines`、`oddsOfFinds`、`interiors`。`cyberpunk.json` 原文件没有 `treasures` 块（吃默认：全 true / 0.5）。
  改法：在存档 datapack 放 `data/cityworld_cyberpunk/cityworld/world_settings/cyberpunk.json` = 复制原文件再塞 `"treasures":{"treasuresInSewers":false,"spawnersInSewers":false,"oddsOfTreasureInSewers":0.0}`（datapack registry 按 id 整份覆盖，不能只放一个块）。已做到 `cityworld-show` 存档 `datapacks/cw_cyber_no_sewer_loot/`（源在 `mcpack-dev/cityworld-staging/datapack-sewer-no-loot/`），`pack_format 48`；进过一次世界无解析报错、`level.dat` 的 `DataPacks.Enabled` 含 `file/cw_cyber_no_sewer_loot`。**还没下地下水道实巡确认。**
- **居民 / 怪物列表**：`world_settings.mobs`（`CityWorldSettingsData$Mobs`）：`goodies`（街区居民；代码里 `BeingList("Entities_For_Goodies")` = 10× `minecraft:villager`）、`baddies`、`animals`、`seaAnimals`、`vagrants`（流浪者， villagers ×2）、`sewers`、`mine`、`bunker`、`waterPit`、`lavaPit`、`append`（默认 false：给了非空列表就是整表替换；true = 追加）。值是字符串实体 id，`EntityType.of(id)` 走 `BuiltInRegistries.ENTITY_TYPE`，未知名 `CityWorld: mob list "{}" names unknown entity "{}" — skipping it` 跳过。`SpawnProvider.placeEntity` 对非村民实体只走 `finalizeSpawn`/持久化，村民专用的就业起名会跳过（`instanceof Villager` 才走）——所以替换成任意实体（含 `adm:dialogue_npc`）结构上成立。**未实测。**
- **`adm:dialogue_npc` 的还手**：实体 `PathfinderMob`，自带战斗档 `NpcCombatProfile`（`health/damage/armor/speed/radius/movement_multiplier/attack_speed/policy/targets/targeting/melee/survival`），`policy` 枚举 = `PASSIVE / RETALIATE / DEFEND_OWNER / HOSTILE`（**RETALIATE = 被打还手**）；`targeting` = `switch_on_attack / protect_owner / switch_cooldown / lost_sight_ticks`；`melee` = `attack_range/knockback/knockback_resistance`；`survival` = `retreat_health/regeneration`。默认档 `DEFAULT` 是 HOSTILE（20 血 / 3 伤 / 0.5 甲）。模板 JSON 放 `config/adm-dialogues/npc_templates/<id>.json`（键：`name/dialogue/dialogue_file/scale/name_visible/invulnerable/look_distance/skin/model/player_model/combat/social/dialogue_style/dialogue_color/routine/equipment/companion`），实体 NBT 键 `NpcTemplate` 指模板；CityWorld 生成不带 NBT → 要生成出来就带皮肤 + 还手，得在 `EntityJoinLevelEvent`（dungeonmanager）上给 NPC 套模板。
