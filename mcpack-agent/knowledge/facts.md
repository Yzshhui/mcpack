# 硬数据（只许追加，不许改写；每条必须有来源）

> 规则：没有来源的数字不进这个文件。日期用 YYYY-MM-DD。

## 灾变（L_Ender's Cataclysm）

- 放置配置 `cataclysm:cursed_pyramid`：generation step `surface_structures`，**spacing 80 chunks、separation 50 chunks**，生成于沙漠群系。
  来源：9minecraft wiki（2026-12-13 查）。
- 被诅咒的金字塔**下半部分埋在沙下近 40 格**（wiki 描述）。
  来源：9minecraft wiki（2026-12-13 查）。
- 1.21.1 NeoForge 有版本，最新 3.33（2026-08-22）。
  来源：MC百科 class/5214 更新日志（2026-12-13 查）。
- 灾变 1.21.1-3.33 的**硬依赖**（Modrinth version 接口 dependencies）：`Lionfish-API`（动画 API，LGPL-3.0，最新 1.21.1 版 3.1，2026-06-30）+ `Curios API`（最新 1.21.1 版 9.6.1+1.21.1，2026-11-25）；3.33 的发布日期按接口为 2026-09-20（与 MC百科口径的 2026-08-22 不一致，以 Modrinth 文件时间戳为准）。
  来源：Modrinth API（2026-12-15 查）。
- 灾变的版本线是 **1.19.2 / 1.20.1 / 1.21.1 / 1.21.5**，加载器只有 Forge / NeoForge，**没有 Fabric**。
  来源：Modrinth 项目页（2026-12-13 查）。
- 对照：When Dungeons Arise 最高 1.21.1、Ars Nouveau 最高 1.21.1、冰火官方最高 1.20.1 → 与灾变取交集只剩 **1.21.1**（1.21.5 只有灾变能跟）。
  来源：Modrinth 项目页（2026-12-13 查）。
- 灾变 boss 强度（第三方 wiki/攻略，**未实测**）：Netherite Monstrosity（灵魂熔炉）600 血 / 12 护甲 / 5 韧性；Ender Guardian（废弃城堡，末地）333 血；焰魔（Ignis）攻击会挂「炽热视线」降护甲、老版本护甲套装 26 甲；废弃堡垒攻略给的开荒门槛是「至少附魔铁套、推荐附魔钻套，近战武器伤害 10+（推荐 20+）」。掉落可经融合砧合成超下界合金装备。
  来源：minecraft-guides.com / mcmod.cn 灾变帖（2026-12-15 查）。
- **灾变 3.33 结构清单/群系门槛（拆 `L_Ender's Cataclysm 1.21.1-3.33.jar` worldgen，2026-12-15）**：15 个 `data/cataclysm/worldgen/structure/*.json`、11 个 structure_set。8 个大 boss 建筑 + 1 个小 boss 巢 + 6 个小米级：`cursed_pyramid`（biome=desert）、`frosted_prison`（snowy_plains）、`acropolis`（warm_ocean）、`sunken_city`（4 种 deep_ocean）、`ancient_factory`（`#c:is_underground`，step underground_structures）、`burning_arena`（nether_wastes）、`soul_black_smith`（4 个下界群系）、`ruined_citadel`（end_highlands/end_midlands）、`amethyst_nest`（lush_caves，spawn override 紫水晶蟹 amethyst_crab）、小米级 `abandoned_spire/temple/village`（走 frosted_prison 群系 tag）+ `desert_temple/site/occupied_village`（走 cursed_pyramid 群系 tag，spawn override koboleton）。**在 overworld 噪声的副本维度里天然可出的 = 5 个大 boss（金字塔/冰霜监狱/卫城/沉没之城/远古工厂）+ 紫水晶巢 + 6 小米级；3 个（燃烧竞技场、灵魂铁匠铺、废墟城堡）要下界/末地群系，出不来**。另：`ancient_factory` 的 template_pool 里有 the_harbinger/the_prowler/the_watcher、`acropolis` 的 pool 里有 scylla。
  来源：拆 jar（2026-12-15）。
- **Curios 槽位现状（解包 `curios-neoforge-9.6.1` + `L_Ender's Cataclysm 3.33` 的 data，2026-12-15）**：
  - 基础 jar 定义 **10 种槽类型**（`data/curios/curios/slots/*.json`）：back(80) / belt(180) / body(100) / bracelet(120) / charm(200) / curio(20) / hands(140) / head(40) / necklace(60) / ring(160)（括号 = order）；9 种带 `validators: ["curios:tag"]`（物品要进对应 item tag 才能戴），`curio` 无 validator（推定啥都能戴，未进游戏验）。
  - 基础 jar **不给任何实体发槽**（无 `data/curios/curios/entities/`），实例 `config/curios-common.toml` 的 `slots = []` 也是空 → 玩家身上实际有哪些槽，完全由各 mod 自己的 entity 授予文件决定。
  - 灾变 3.33 经 `data/cataclysm/curios/entities/slots.json` 给 `player` 授予 7 种槽（共 8 个）：head 1 / necklace 1 / rings 2 / waist 1 / **talisman 0**（`slots/talisman.json` 的 `size: 0`，定义了但 0 个可用位）/ hands 2 / feet 1。
  - 灾变 11 个 curio 物品按 item tag `curios:<槽>` 归位：feet = `sturdy_boots`；hands = `sticky_gloves` / `blazing_grips` / `chitin_claw`；head = `kobolediator_skull` / `aptrgangr_head` / `draugr_head`；necklace = `vitality_ankh` / `berserker_soul_amulet`；rings = `ring_of_grudged`；talisman = `unbreakable_skull`（⚠️ 因 talisman 槽 size 0，这件目前玩家实际戴不上）；waist = `belt_of_beginner` / `belt_of_monstrosity`。tag json 在灾变 jar 的 `data/curios/tags/item/`（`replace: false`，其它 mod 可同 key 追加 values 合并）。
  - 含义：加自家饰品**不用新 jar**——数据路：做物品 + 往 `curios:<槽>` item tag 里加一条（基础 10 种里 back/belt/body/bracelet/charm/curio 没被灾变用，发槽只要写一个 entity json）；buff 路：物品要写成 Curios `CurioItem`（装备时应用 attribute container），这部分是 Java，可落 `mcpack_economy` 或 `dungeonmanager`。
  来源：解包两 jar 的 data 目录（2026-12-15）+ 实例 `config/curios-common.toml`。

- **Curios 槽位合并现状（2026-12-17，装 LSP 璀璨饰品后）**：玩家实际 24 种槽 / 34 个位（`talisman` 定了但 size 0 不算可用）。解包实例 mods 各 jar 的 `data/*/curios/entities|slots` + 读存档 `saves/新的世界/playerdata/*.dat` 的 `neoforge:attachments` → `curios:inventory` 逐个 `SavedBaseSize` 核对一致：
  - 灾变授予：head 1、necklace 1、rings 2（注意是复数 `rings`，和基础 `ring` 是两个槽，中文都叫「戒指」）、waist 1、talisman 0、hands 2、feet 1。
  - LSP（`lovely_sparkle_pieces`）授予：ring 4（把基础 `ring` 从 1 改 4）、boot 2、legendarycurios 6、unlegendarycurios 1、glasses 1、hipornament 1、information 1、charm 1、belt 1、body 1、bracelet 1、back 1、head 1、necklace 1；五个套装槽各 1：set_source 基源、set_diverse 叠域、set_unity 联构、set_threshold 阈界、set_final 终序。
  - 自家物品归位：`dungeonmanager:music_box` 进 `curios:charm`（护符）、`soul_lantern` 进 `curios:belt`（腰带）；`dungeonmanager` 自己不发新槽。
  - 已停用的铁魔法系 jar 里有 `spellbook` 槽，现 `.disabled` 不生效。
  来源：解包 `curios-neoforge-9.6.1` / `L_Ender's Cataclysm 3.33` / `lovely_sparkle_pieces-1.0.0.0` / `dungeon-manager-1.0.0` 的 jar data + 读实例存档 playerdata（2026-12-17）。
  - **LSP 2026-12-17 已请出整合包（D-120）**：上面 LSP 那批 17 种槽全部消失，玩家槽位回到灾变 7 种（head 1 / necklace 1 / rings 2 / waist 1 / hands 2 / feet 1 / talisman 0 = 8 个可用位）；`charm` / `belt` 槽随 LSP 一起没了。**2026-12-17 槽位统一由 dungeonmanager 授予（D-121 → D-124）** → 现玩家 8 种槽 / 10 个可用位：head 1、necklace 1、rings 2、hands 2、waist 1、talisman 1（原 0 放开）、feet 1、charm 1；槽 id 沿用灾变的 `rings`/`waist`/`talisman`（灾变饰品属性硬比对槽 id，不能换）；`belt`/`ring` 不再授予；item tag：`curios:charm` = music_box、`curios:waist` = soul_lantern + 灾变两条 belt + 原版 `minecraft:lantern` / `minecraft:soul_lantern`（D-125，移动光源由 Wick 扫佩戴 Curios 自动给：灯笼 15、灵魂灯笼 10）；存档副本进世界实测玩家数据落 8 handler / 10 位。

## 饰品内容 mod 候选（2026-12-15 查，Modrinth API，1.21.1 + neoforge）

用户问「有没有什么饰品 mod」。口径同前：Modrinth API `/v2/search`（facet versions 1.21.1 / loaders neoforge / project_type mod，query 词 curios / artifact / trinket / amulet / talisman）+ 各候选的 `/version` 接口核依赖。全部未装、未拆包、未进游戏实测。

| mod | slug | 下载 | 许可 | 1.21.1-neoforge 版 | 必选依赖 | 形态 |
|---|---|---|---|---|---|---|
| Artifacts | artifacts | 14,878,893 | **MIT** | 13.2.5 | 无（可选 Accessories / Cloth Config / Curios） | 官方描述「various treasure items found through exploration」，原版风宝藏物品 |
| Trinkets | trinkets | 25,958,004 | MIT | 无（1.21.1 无 neoforge 构建） | — | 另一套饰品框架，与已有 Curios 冲突，排除 |
| Terra Curio | terra-curio | 1,831,114 | LGPL-3.0-only | 1.1.1 | **Curios API（已有 ✓）** | 「Terraria 风格的配饰复刻」，槽位型 buff 饰品 |
| L2 Artifacts | l2artifacts | 871,763 | LGPL-2.1-only | 3.0.7 | Curios API + L2 Library | 自述「long progression RPG packs」设计，长线进度向 |
| Reliquified Artifacts | reliquified-artifacts | 678,411 | ARR | 1.0.13 | Relics + Artifacts 两个前置 | 兼容 addon，不是内容源 |
| Nameless Trinkets | nameless-trinkets | 64,452 | ARR | 1.2.5 | 未核 | 「探索时能找到的强力饰品」 |
| Convenient Curios Container | convenient_curios_container | 52,527 | LGPL-3.0-only | 3.3-1.21.1 | 未核 | 管理 Curios 物品的容器（QoL，不加内容） |
| More Curios Slots | more-curios-slots | 50,406 | MIT | 1.5 | 未核 | 合成出更多饰品槽 |
| Fancy Trinkets | fancy-trinkets | 23,958 | MIT | 1.21-4.0.2 | **McJtyLib + Curios API** | 「各种 buff bauble（走 Curios）」 |
| Curiosities! / 铜护符类小件 | curiosities-syndicate / copper-amulets 等 | <10 万 | 多为 ARR | 有 | — | 小体量散件，不优先 |

- **依赖 project id 对照**（`/v2/project/{id}` 核）：`vvuO3ImH` = Curios API、`jtmvUHXj` = Accessories、`4Vh3BQ3F` = L2 Library、`1Zu0uTEE` = McJtyLib、`oPrh3Lz3` 系列 = L2 Complements（可选）、The One Probe（Fancy 可选）。
  来源：Modrinth API project 接口（2026-12-15 查）。
- **与本项目口径的匹配**：Artifacts（探索找宝藏）最贴搜打撤的 loot 幻想且 MIT 可改掉落；Terra Curio 直接骑在已有 Curios 槽上（上轮 facts「Curios 槽位现状」的 tag 路）；L2 Artifacts 是长线进度设计、More Curios Slots 要合成加槽，都撞 D-052「不造工厂不走复杂合成」。要「只 boss 掉」还需改各家 loot 表（MIT 直接改，LGPL/ARR 原样装、用 loot modifier 覆盖）。
  来源：本包 D-052 / D-028 口径 + 上表描述（2026-12-15 推断，未实测）。

### 补查（2026-12-15 第二轮，用户问「只有这两个热门的吗」，query 词 relic / bauble / accessory）

| mod | slug | 下载 | 许可 | 1.21.1-neoforge 版 | 必选依赖 | 备注 |
|---|---|---|---|---|---|---|
| Elytra Slot | elytra-slot | 15,107,305 | LGPL-3.0-or-later | 9.0.2+1.21.1 | Curios API + Caelus API | 末影翼槽，飞行同时穿胸甲（单功能 QoL，非饰品内容） |
| Charm of Undying | charm-of-undying | 9,557,099 | LGPL-3.0-or-later | 9.1.0+1.21.1 | Curios API | 不死图腾可放槽位不靠手持（单功能 QoL） |
| Relics | relics-mod | 3,429,098 | ARR | 0.12.14 | ShatterLib (OctoLib) + Curios API | 「有用的、带独特机制的物品」，内容型 |
| Lost Relics | lost-relics | 1,671,708 | ARR | **无 1.21.1-neoforge 构建** | — | 「在古老结构里找强力神器」很贴搜打撤，但装不了，排除 |
| Dream Relics | dream-relics | 1,637,605 | **MIT** | 1.0.5-neoforge+mc1.21.1 | 无 | 「独特配饰与物品」，内容型 |
| Baubley Heart Canisters | baubley-heart-canisters | 471,789 | MIT | 1.21.1-1.4.2 | 无（ Curios 可选） | Tinkers 旧心罐复刻成 Curios 配饰 |
| Accessories（框架） | accessories | 16,042,170 | MIT | 1.1.0-beta.54+1.21.1（beta） | — | 与已有 Curios 重叠的框架，不装 |

- 结论：热门的内容型饰品 mod 共 4 个能装（Artifacts / Terra Curio / Relics / Dream Relics），其中两个 MIT（Artifacts / Dream Relics，掉落表可改最自由）；Charm of Undying / Elytra Slot 虽下载量高但是单功能 QoL，不是「饰品系统」本身；Lost Relics 最贴幻想但无 1.21.1-neoforge 构建。
  来源：Modrinth API `/v2/search` + 各 `/version` 依赖接口（2026-12-15 查，全部未装未实测）。

### 冷门补（2026-12-15 第三轮，用户说「热门的都玩腻了」，query 词 charm / rune / bauble / 各 index 词）

| mod | slug | 下载 | 许可 | 1.21.1-neoforge 版 | 必选依赖 | 备注 |
|---|---|---|---|---|---|---|
| Baubley Heart Canisters | baubley-heart-canisters | 471,545 | MIT | 1.21.1-1.4.2 | 无 | Tinkers 心罐复刻成 Curios 配饰，冷门里最干净的 |
| Relics (RPG Series) | relics-rpg | 514,564 | ARR | 1.4.0+1.21.1 | Ranged Weapon API + Spell Engine | 「powerful trinkets」，但拖整套法术框架 |
| More Relics | more-relics | 169,086 | ARR | 1.8.0 | Relics + ShatterLib + Curios + 另一前置 | Relics 的扩展 |
| Relics: Arcane Abilities | arcane-abilities | 151,381 | ARR | 0.2.8 | 无（该版无必选依赖） | 新物品 + 一个地牢 |
| Nameless Trinkets | nameless-trinkets | 64,452 | ARR | 1.2.5 | **仅 Curios API（已有）** | 「探索时找到的强力 trinkets」 |
| The Ancient Trinkets Index [More Magic Series] | the-ancient-trinkets-index | 43,087 | ARR | 1.0.0-1.21.1 | OR-Lib + Spell Power Attributes + Ranged Weapon API | 上古饰品与宝藏 |
| Fancy Trinkets | fancy-trinkets | 24,226 | MIT | 1.21-4.0.2 | Curios + 1 个未核实前置（疑似 McJtyLib） | — |
| The Cursed Trinkets Index [More Magic Series] | the-cursed-trinkets-index-more-magic-series | 25,984 | ARR | 1.0.0-1.21.1 | 同上（OR-Lib + Spell Power + RWA） | 「付出代价」的诅咒饰品，风险/增益 trade-off |
| Runic Curiosities | runic-curiosities | 459 | ARR | 1.21.1-1.0.1 | Curios + 1 个未核实前置 | 符文 |

- 无 1.21.1-neoforge 构建、排除：**Mythic Charms**（281 万，GPL，Hollow Knight 风 charms，主题最贴但没构建）、**Charm / Charm Forked**（43 / 289 万，MIT，都没构建）、Lost Relics（上表已记）。
- **More Magic Series 整个家族（Ancient/Cursed Trinkets Index、Relics RPG 系）都架在 Spell Engine + Ranged Weapon API + Spell Power Attributes 这套法术框架上**——装它们等于引入半个法术 mod，跟轻量搜打撤不搭，除非专门要那套法术体系。
- 结论：能装的冷门内容型就 3 个干净（Nameless Trinkets 只吃已有 Curios、Baubley Heart Canisters 零依赖 MIT、Relics: Arcane Abilities 无必选依赖但体量 15 万下载的小众货），其余要么没构建要么拖法术框架。1.21.1 neoforge 的冷门饰品内容池确实很薄，不是没找。
  来源：Modrinth API（2026-12-15 查，依赖项 project_id 已对到名字：8ooWzSQP=Spell Power Attributes、AqaIIO6D=Ranged Weapon API、XvoWJaA2=Spell Engine、2ij5JwkW=OR-Lib；1Zu0uTEE / 8BmcQJ2H 未核实。全部未装未实测）。

## 其它 mod

- 地牢浮现之时 When Dungeons Arise：2.1.68 支持 1.21–1.21.1 NeoForge。
  来源：Modrinth（2026-12-13 查）。
- 冰火传说 Ice and Fire：**官方不支持 1.21.1**（升级 issue 已关闭）；有社区版 CE 与非官方移植支持 1.21.1。
  来源：GitHub issue + CurseForge（2026-12-13 查）。
- 铁魔法 Iron's Spells 'n Spellbooks：1.21.1 NeoForge 有构建，最新 `1.21.1-3.16.4`（2026-11-19 发布，共 25 个 1.21.1 NeoForge 版本，13,900,016 字节，sha1 `6a3758ab1861176cebe5fb0b3b536a0b3f678213`），无必选依赖；许可 **ARR**（`LicenseRef-All-Rights-Reserved`，按 D-028 只能原样装、不能改数据/抠内容）；简介：100+ 法术、2 个法系 boss、9 个施法敌人/商人、11 个结构、12 套法师护甲，带铭刻台/卷轴炉等自有工作台；下载 631 万。
  来源：Modrinth API 项目页 + 版本接口（2026-12-15 查）。
- 联动附属 Cataclysm: Spellbooks（Modrinth `cataclysm-spellbooks`，LGPL-2.1，44.7 万下载）：铁魔法 + 灾变双前置的附属，最新 `1.1.15-1.21`（2026-10-26 发布，1,184,270 字节，sha1 `2083d49ebb1d222b682f5082e315277a17365342`），1.21.1 NeoForge 有 14 个版本；加 65 个法术 + 两个新学派（**Abyssal** 贴灾变的利维坦、**Technomancy** 贴先驱），页面标注「仍在开发中，还会加法术」。硬依赖：灾变 + 铁魔法 + `AzureLib`（最新 1.21.1 版 `azurelib-neo-1.21.1-3.2.11.jar`，2026-12-08，1,431,792 字节，sha1 `5e847e7c571992d37eeff0f8f099671ea0e4ab87`）+ `Ace's Spell Utils`（最新 `1.2.7.5-1.21.1`，2026-10-23，401,499 字节，sha1 `1890b948a0e4456b8d4df6c501170be03130759a`，自身依赖铁魔法）。法术获取路径见下一条开包实测。
  来源：Modrinth API 项目页 + 版本接口（2026-12-15 查）。
- **Cataclysm: Spellbooks 1.1.15 jar 开包实测（2026-12-15）**：灾变学派法术全部靠灾变 boss 掉落的知识物品解锁，不是独立掉落——`burning_knowledge_fragment`（使用后学 1 个随机 ignited 法术）来自 `ignited_berserker` / `ignited_revenant`，8 个碎片 + 1 × `cataclysm:ignitium_ingot` 合成 `burning_manuscript`（学 Ignis 的 blazing 法术）；`hieroglyph_manuscript` 掉自 `ancient_remnant`（被诅咒金字塔 boss）；`abyssal_manuscript`（Torn Manuscript）掉自 `the_leviathan`；`encoded_print` 掉自 `netherite_monstrosity`；`oracle_shulker_shell_script` 掉自 `ender_guardian`；`strange_disc_fragment` 掉自 `the_prowler` / `the_watcher` → 合成 `strange_disc` → 唱片机旁潜行播放解锁 ancient factory 法术。箱子：loot modifier 挂在灾变 `chests/amethyst_nest_chest`、`chests/frosted_prison_treasure`（加卷轴 `irons_spellbooks:scroll` + `randomize_spell`、`arcane_essence`、15% basic_curios）、考古表 `cataclysm:archaeology/cursed_pyramid`（加 `necklace_of_the_desert`）。学派符文：`abyssal_rune` = 8× `crystallized_coral` / `crystallized_coral_fragments` + `blank_rune`；`technomancy_rune` = 8× `cataclysm_spellbooks:arcane_cog` + `blank_rune`。配套装备 smithing 也吃灾变材料（`ignitium_ingot` + 铁魔法 `blaze_spell_book` → `ignis_spell_book`；`cursium_ingot` + `ice_spell_book` → `codex_of_malice_spell_book`）。lang 里 138 个 `spell.cataclysm_spellbooks.*` key；另有一个 spawn egg `ancient_ancient_remnant`。
  来源：拆 `cataclysm_spellbooks-1.1.15-1.21.jar` 的 `data/cataclysm_spellbooks/{recipe,loot_modifiers,loot_table}` + `assets/cataclysm_spellbooks/lang/en_us.json`（2026-12-15）。
- 遥远的地平线 The Far Horizons：tr3x00 的恐怖氛围 mod，把经典 Farlands 做成可探索区域；**1.21.1 NeoForge 有构建**（2026-12-13 查时最新 alpha，beta 文件名 `the_far_horizons-0.1.3.2-alpha-neoforge-1.21.1.jar`），依赖 GeckoLib 4.9+。**alpha 阶段、只完成三区中的第一区（完整流程 3-6 小时）、多人未测试（作者称偏好单机）、不支持已有存档必须新开世界、结构围绕玩家生成**。是完整内容 mod 不是氛围插件——装进我们 30 分钟搜打撤回路会冲突，且 512 半径维度放不下 Farlands。
  来源：CurseForge 项目页 + modpacks.ch（2026-12-13 查）

## 工具链（全部 1.21.1 NeoForge）

| 工具 | 作用 | 来源 |
|---|---|---|
| Brecher's Exploration Dimensions | 维度用新种子重生成；轮换前自动撤离玩家；可关闭磁盘保存 | qqmc.com 模组页（2026-12-13 查） |
| Dimensional Structure Restrict | 按维度 + 结构白名单控制生成 | Modrinth 1.0.1-1.21.1（2026-12-13 查） |
| DimWorldBorder | 按维度单独设世界边界 | GitLab elifian/dimworldborder（2026-12-13 查） |
| StructureSpawn | 含 `worldspawn` 放置类型，让结构落在出生点附近 | CurseForge（2026-12-13 查） |
| Customizable Player Spawn | 支持 .nbt 结构作为出生点 | CurseForge/Modrinth（2026-12-13 查） |
| No Structure Overlap | 防结构互相重叠 | CurseForge（2026-12-13 查） |
| Key Dimension: Escape from Dungeon | 钥匙进入地牢维度，塔科夫式 | modpacks.ch（2026-12-13 查） |

- Brecher's Exploration Dimensions **只有 1.21.1**（NeoForge / Fabric 各一份构建，最新 1.6.2-1.21.1，2026-07-05）。
  来源：CurseForge 项目页 + 文件列表（2026-12-13 查）。
- Brecher's 的轮换触发是**服务器重启**——"reset automatically and regenerated with a new seed on every server restart"，管理员命令只有 `returnall / info / stats / debug`，**没有"现在轮换这个维度"的命令**。
  来源：CurseForge 项目页描述 + Commands 段（2026-12-13 查）。
- Brecher's 自带「独立于普通维度的世界边界」配置项（config/brecher_dim-common.toml），可能替代 DimWorldBorder，未验证细节。
  来源：同上。
- Dimensional Structure Restrict 有 **1.20.1（Forge）和 1.21.1（NeoForge）** 两版，不是只有 1.21.1；Customizable Player Spawn 同样有 1.20.1（Forge）+ 1.21.1（NeoForge/Fabric）。
  来源：Modrinth 项目页版本列表（2026-12-13 查）。

- **KubeJS 2101.7.2（build 381，2026-11-01）支持 1.21.1 NeoForge**，可用于服务端脚本：计分、bossbar、维度切换、定时 teleport。KubeJS Additions 6.0.0 也有 1.21.1 NeoForge 构建。
  来源：Modrinth 版本接口（2026-12-13 查）。
- RFTools Dimensions 最高只到 **1.12.1**，1.20.1/1.21.1 都没有，不能当"运行时建/删维度"的方案。
  来源：Modrinth 项目版本列表（2026-12-13 查）。

- **1.19（22w11a）起，`noise` 生成器里的 `seed` 字段被移除，世界种子对所有维度一律生效**——数据包层面已经没法给单个维度指定种子。
  来源：minecraft.wiki "Dimension definition" 版本历史表（2026-12-13 查）。
- 推论（未实测）：Breacher's 能在每轮重建时换种子，只能是它自己构造 ServerLevel 时喂新种子，数据包做不到。删 region 文件 = 同种子重新生成 = 同一张图。
  来源：由上一行 + CurseForge 描述推断（2026-12-13）。

## Breacher's Exploration Dimensions 实现解剖（1.6.2 jar 反编译，2026-12-13）

- 它不是"复制维度"，是**运行时自己造 ServerLevel**：`DimensionHelper.createDimension(server, key, LevelStem, seed)` / `removeDimension(server, key)`，配合 `MixinMinecraftServer` + `MixinRegistryFixed` + `IRegistryAccessor.brecher_dim$registerRuntime/removeRuntimeEntry`，往已经冻结的维度注册表里插/拔条目。
- 绕开「1.19 删了 seed 字段」靠的是 `MixinRandomState`：造 `RandomState` 时问 `ExplorationSeedManager.modifySeed(key, seed)` 把种子换掉，种子表在 `ExplorationSeedManager`（维度→种子）+ `ThreadLocal` 当前维度。
- 换种子只发生在**开服那一刻**：`DimensionRegistrar.createDimensionsOnServerStart()` → `shouldReuseDimensions()` 根据 `PeriodPersistence`（存周期状态）决定复用旧维度还是用新种子造新的。种子策略是枚举 `SeedStrategy = RANDOM / DATE_BASED / WEEKLY / DEBUG`（DEBUG 用配置里的固定 `DEBUG_SEED`）。
- 旧维度的抹除是**删磁盘目录**：`DimensionCleanupUtil.cleanupOldDimensions()` 按最后修改时间排序，留 `OLD_DIMENSION_RETENTION_COUNT` 个，其余 `deleteDirectoryRecursively`。
- "不落盘"是 `MixinServerLevel` + `MixinServerChunkCache` 里判 `isPreventDiskSaves()` 直接拿 `CallbackInfo.cancel()` 把写盘掐了。
- 配置项里跟我们直接相关的：`EXPLORATION_BORDER`（维度边界，-1 = 跟随原维度）、`OLD_DIMENSION_RETENTION_COUNT`、`PREVENT_DISK_SAVES`、`SEED_STRATEGY` / `WEEKLY_RESET_DAY`、`DISABLE_ENDER_CHESTS`、`DISABLE_MODDED_PORTALS` / `PREVENT_MODDED_TELEPORTS`、`KEEP_INVENTORY_IN_EXPLORATION` / `CLEAR_INVENTORY_ON_RETURN`、`TELEPORT_COOLDOWN`、一整套 `PREGEN_*`（预生成 + 按 TPS/内存 AIMD 限流）。
- 还自带 `ExplorationPortalBlock` + 点火传送门、按成就锁维度（`AdvancementLockChecker`）、回程位置保存（`PlayerSnapshot` / `InventoryKeeper`）、`/explorationadmin returnall`。

## 版本生态（Modrinth 项目数，2026-12-13 查）

Modrinth 上标记支持该组合的 mod 项目总数（含只标了兼容的）：

| 组合 | 项目数 |
|---|---|
| 1.20.1 Forge | 26304 |
| 1.21.1 NeoForge | 23412 |
| 1.21.1 Fabric | 20998 |
| 1.21.8 NeoForge | 9707 |
| 1.21.4 NeoForge | 9934 |
| 1.21.5 NeoForge | 8146 |
| 1.21.1 Forge | 5914 |
| 1.20.1 NeoForge | 5424 |

- 1.20.1 Forge 上一款"按维度单独设边界"的替代品：**Border Overhaul**（只有 1.20.1，826 下载）。
  来源：Modrinth（2026-12-13 查）。

## 同类实现（做差异化时引用）

- **LootRun**（1.20.1 Forge）：藏身处 + 合约 + 限时 raid + 随机/自定义维度 + 撤离进全局仓库 + 保险。
  来源：CurseForge / GitHub Ku00115/LootRun（2026-12-13 查）。
- **Key Dimension: Escape from Dungeon**（1.21.1 NeoForge）：钥匙进地牢维度。
- **EXTRACTROOMS**：后室主题撤离，倒计时前逃出。
- **Dungeon Realm**：一张地图 = 一张有限门票，地图消耗制。
- **Vault Hunters**：宝库随机生成 + 限时 + 死亡掉落（标杆）。
- 中文：**烈阳调查局**（GTA 大世界 + 搜打撤 + boss 副本 + 凭掉落换通行证撤离）、**无路可逃:真菌（空岛）**（1.21.1 NeoForge，空岛 + 末日搜打撤）、然科夫 TACZ 搜打撤端、SRP 隔离区。

## QQ 通道事实

- 官方 QQ Bot：**2025-04-21 起停发主动消息**；群聊必须 @ 触发（`GROUP_AT_MESSAGE_CREATE`）；群聊被动回复窗口 5 分钟、单条最多 5 次。
  来源：QQ 官方 bot-docs + OneTHU 通道调研（2026-11-18）。
- 个人主体机器人**不支持公开添加群**，但创建者可把自己是群主/管理员的群添加。
  来源：QQ 机器人官方 FAQ（2026-12-13 查）。

- Distant Horizons 3.4.1-1.21.1-fabric-neoforge（2026-12-13 最新稳定，Modrinth 下）**已装入模板实例 mods/**，zip 完整性 + neoforge.mods.toml 校验通过，依赖无需额外安装。
  来源：实测（Modrinth API 下载 + 本地校验）（2026-12-13）
- Distant Horizons 是**客户端 LOD 渲染**：不改地形生成，只把远处区块画成近似几何，远视野靠它。服务端安装非必需（server 插件只去重缓存）；**光影不兼容 DH 的包会让 LOD 直接不渲染**（wiki 排查清单第一条），MakeUp 等光影要实测。LOD 对实体/部分结构不渲染（beacon beam 已知不渲染）→ 灾变建筑实体在 LOD 里大概率也不显示，远看只能看到地形。
  来源：DH GitLab wiki FAQ + issue #944（2026-12-13 查）
- **DH 3.4.1 自带「远景生成器」，实例配置里是开着的**：`config/DistantHorizons.toml` → `common.worldGenerator.chunkGeneratorMode = "FEATURES"`、`generatorPlan = "SURFACE_THEN_CHUNKS"`、`maxGenerationRequestDistance = 4096`。FEATURES = 不管真实区块，按世界噪声设置自己算地形（只是不生成结构），所以**虚空基地外面它照样按主世界噪声算出整片地形画出来**——这就是「基地一片虚空但远处有东西」的来源。可选值：`PRE_EXISTING_ONLY`（只用已生成过的区块建 LOD）/ `INTERNAL_SERVER`（叫服务器真生成区块，会写盘）/ `FEATURES`。
  来源：读实例 `config/DistantHorizons.toml`（2026-12-15 查）+ DH issue #1060（虚空/空岛世界内部生成器画出原版地形，只有 pre-existing 模式不犯）。
- 代价：改成 `PRE_EXISTING_ONLY` 后远处不会再凭空长地形，但**走不到就没 LOD**（新副本刚进时视野外也是空的），DH 生成器那份 CPU 也省了（facts 里记了有 DH 时首区块 33.4s vs 无 DH 19.4s，只证明 DH 会占主线程，没细分是哪个模式）。
- **DH 3.4.1 没有「按维度的生成模式」**：`chunkGeneratorMode` / `generatorPlan` 都是全局一项（`Config.Common.WorldGenerator` 里就这两个 Entry，没有按 level 的版本）。按维度能设的只有 `[client.advanced.graphics.experimental] ignoredDimensionCsv`（「DH 不渲染的维度」，写法 `minecraft:overworld` 这种全名，空格不敏感），实现是挂 `DhApiBeforeRenderEvent` 把该维度的渲染 cancel 掉，并临时把 `enableVanillaFog` 打开 / `vanillaFadeMode = NONE`；**只管渲染，不管生成**（overworld 会不会照样跑生成器写 LOD 没查）。另有给模组用的 `DhApiWorldGeneratorOverrideRegister.registerWorldGeneratorOverride(levelWrapper, IDhApiWorldGenerator)`，可按单个 level 换掉 DH 的世界生成器（接口要 implements `IDhApiWorldGenerator` + `close()` + `getReturnType()` 等）。
  来源：读实例 `config/DistantHorizons.toml` + javap `Config$Common$WorldGenerator` / `IgnoredDimensionCsvHandler` / `IDhApiWorldGenerator`（2026-12-15）。

## 启动器生态

- **PCL 社区版（PCL CE）2.15.1 起同样禁用大陆 MC 安装**（2026-10-20，读 Windows 地区/时区/语言判定，"unknown" 也按受限处理）。所以社区版在大陆也用不了。
  来源：PCL-Community/PCL-CE PR #3673 + release v2.15.1（2026-07-08 web 查）。
- **旧版 PCL 2.13.1.1 / 2.14.0.0 预览版仍保留下载功能**，社区当"拖时间"的自救方案；缺点是整合包一键安装、新版本下载没了，且随时可能失效。
  来源：luomo.moe 事件复盘 + GitHub 发布页（2026-07-08 web 查）。
- **Prism Launcher 不受影响**（不在大陆运营、无地区限制），支持一键导入 .mrpack / .zip 整合包，本体走 Mojang 官方源。适合当本项目的测试/管理启动器。
  来源：Prism Launcher wiki import 页（2026-07-08 web 查）。
- **PCL2 永久关闭「下载 MC 本体」入口**：10 月 20 日 2.99.0.0 起移除，文案「为遵守相关法律法规」，10-25 删除「暂时」二字、10-26 作者官宣永久不恢复；同期 CDN 遭 4 轮 DDoS/CC、作者 GitHub 账号被封（申诉未回复）。起因作者自述为私服充值被家长连带举报，无官方通报。HMCL 开发版、PCL CE 同日跟进（CE 禁大陆安装）；Prism Launcher、FCL 未受影响。启动器本体仍维护，已下载的版本/模组/存档照常启动。
  来源：PCL 作者（龙腾猫跃）B 站更新 + smzdm 事件复盘（2026-07-08 web 查，事件年份未在文中明确）。
- **事件后「PCL 修改版 / 一键恢复下载」类安装包在群和短视频疯传**，PCL CE 维护者（PCL-Community discussions）与 MineBBS 均公开警告此类来路不明 EXE 极易夹带木马——启动器握着微软账号与本地文件。结论：不用修改版，只认官方渠道（旧版走 GitHub 官方 release，或 Prism/官方启动器）。
  来源：MineBBS 紧急公告 + PCL CE discussion #3670（2026-07-08 web 查）。
- 对本项目：PCL2 仍可用于启动/导入整合包，只是不能代下本体；测试环境需先用官方启动器或 Prism/FCL 拿本体。
  来源：由上条推断（2026-07-08）。

## 测试环境（PCL2 空白模板）

- PCL2 空白模板实例已装好并验证：`E:\Program Files\PCL2`（另一台旧实例 `E:\PCL2` 是冬日救赎 TWR，与本项目无关）。版本 `1.21.1-NeoForge_21.1.268`，版本隔离开启（各版本 mods/config/saves 在 `versions\<版本>\` 内独立），实例目录 `E:\Program Files\PCL2\.minecraft\versions\1.21.1-NeoForge_21.1.268\`。
  实测内容：mods 目录为空；已建空世界「新的世界」；`logs/latest.log` 显示 NeoForge 正常初始化（`neoforge:default_handler`）、进入世界（yzshhui，-24,70,129）并正常存档退出；日志里 Realms 连接报错无影响。此世界目前只是复制源占位，地形（沙漠/冰原）未定，别直接拿它开 boss 维度。
  来源：实测（查实例目录 + latest.log）（2026-12-13）。
- **本机有两个 PCL，启动参数不一样，会直接决定进游戏时的两条 DH 警告**：`E:\Program Files\PCL2\Plain Craft Launcher 2.exe`（`-Dminecraft.launcher.brand=PCL`、version 408，PCL CE）给模板实例的是 `-Xmx8192m` + 调优过的 G1（`-XX:+UseG1GC -XX:G1NewSizePercent=20 -XX:G1ReservePercent=20 -XX:G1HeapRegionSize=32M -XX:MaxGCPauseMillis=50 ...`）；另一个 `brand=pcl2`、version **2.99** 的 PCL 起同一个 gameDir 时给的是 `-Xmx3G -Xms1G`、**不带任何 GC 参数**（Java 21 默认就是 G1）。JVM 是 `C:\Users\Administrator\AppData\Roaming\.minecraft\runtime\java-runtime-delta`（OpenJDK **21.0.7** Microsoft build），ZGC 可用（Java 21 需 `-XX:+ZGenerational` 才是分代版）。
  来源：实测（`PCL/Setup.ini` + `PCL/LatestLaunch.bat` + `PCL/Log1.txt` 的启动命令行，`wmic process get CommandLine` 抓运行中 java.exe，`java -version`）（2026-12-14）。
- **DH 3.4.1 的 `Low memory detected` 判定就是一行硬阈值**：`Runtime.maxMemory() < 4000000000L`（4e9 字节 ≈ 3.73 GiB，不是 4 GiB）才报，读字节码确认（`javap -c com.seibel.distanthorizons.core.api.internal.ClientApi#detectAndSendBootTimeWarnings`，常量 `ldc2_w 4000000000l`）。所以 `-Xmx3G` 必报、`-Xmx4096m`（4.29e9）不报、8G 更不报；把这条警告关掉只改 `Config.Common.Logging.Warning.showLowMemoryWarningOnStartup`，不影响性能本身。
  来源：实测（unzip DH jar + javap 反编译 + 与 `logs/latest.log` 的警告时间点对照）（2026-12-14）。

## 主世界工具链（Skyblock）

- Skyblock Builder（modId `skyblockbuilder`，Apache-2.0，作者明确允许进整合包）：客户端新建世界「More World Options...」里加 **Skyblock 世界类型**；岛型 = schematic 自定义（structure block 或 Structure Saver 存，可设出生点）；服务端用 `skyblockbuilder:skyblock` 当 world type。依赖：required LibX（modId `libx`），optional minemention、skyguis。
  来源：wiki.chaotictrials.de/swl/skyblock-builder + Modrinth 项目 por2AZc5（2026-12-13 查）
- 已装入模板实例并验证：`SkyblockBuilder-21.1.39.jar` + `LibX-1.21.1-6.0.15.jar`（均 1.21.1 NeoForge），位于 `E:\Program Files\PCL2\.minecraft\versions\1.21.1-NeoForge_21.1.268\mods\`；jar 大小、zip 完整性、neoforge.mods.toml 依赖声明核对通过。1.21.1 最新版是 21.1.39（21.1.23 已不是最新）。待实测：Skyblock 类型是否出现在建世界菜单、无 schematic 时默认行为、与 Brecher's/灾变是否冲突。
  来源：实测（Modrinth API 下载 + 本地校验）（2026-12-13）
- 新建世界屏的「世界类型」选项 1.19（22w11a）起可被 datapack 注册：`data/<ns>/worldgen/world_preset/<name>.json` + tag `#minecraft:normal`（显示文本走资源包 language `generator.<ns>.<name>`）。但屏幕初始默认值客户端写死，datapack 改不了——改默认需要客户端 mod（mixin 进建世界界面）。
  来源：minecraft.wiki "World preset definition" 版本史 + Usage 段（2026-12-13 查）

## 默认空岛客户端 mod（defaultskyblock，2026-12-13 实测）

- **默认世界类型改法（已验证可用）**：mixin `WorldCreationUiState.<init>` 尾部 → 从 `getNormalPresetList()` 找 `skyblockbuilder:skyblock` → `setWorldType(entry)`。`setWorldType` 内部会 `updateDimensions`，所以界面显示和实际维度一致（只改显示不改维度会「写着空岛、生成普通地形」）。
  来源：实测（源码走查 1.21.1 反编译 + 游戏内跑通，截图+日志见 `mcpack-dev/default-skyblock/evidence/`）（2026-12-13）。
- 1.21.1 建世界屏两条入口的区别（判「新建」vs「重建」的依据）：`CreateWorldScreen.openFresh` 传 `Optional.of(WorldPresets.NORMAL)` + `OptionalLong.empty()`；`createFromExisting` 传 `WorldPresets.fromSettings(...)` + `OptionalLong.of(seed)`。
  来源：1.21.1 client.jar 反编译（client_mappings + tiny-remapper 重映射后 Vineflower）（2026-12-13）。
- 装 SkyblockBuilder 21.1.39 + 本 mod 后的世界类型列表共 **6 项**：普通、超平坦、巨型生物群系、放大化、单一生物群系、空岛（`generator.skyblockbuilder.skyblock` = 「空岛」）。
  来源：实测日志 `default world type = skyblockbuilder:skyblock (of 6 options)`（2026-12-13）。
- SkyblockBuilder 的世界预设有两种：`data/skyblockbuilder/worldgen/world_preset/skyblock.json` 内容是 `{"type":"skyblockbuilder:skyblock"}`（自定义 codec 类型，不是标准 noise preset）。它把该 preset 塞进 `data/minecraft/tags/worldgen/world_preset/normal.json`。
  来源：jar 内文件（21.1.39）（2026-12-13 查）。
- 用该 preset 建出来的世界：`Successfully generated spawn` + `Created team Spawn ... at (0,64,0) with template default`，玩家在虚空出生岛上；模板来自 `config/skyblockbuilder/templates/islands/default.nbt`。
  来源：实测（新建世界跑通，日志）（2026-12-13）。

- **改世界类型显示文字**：建世界屏「世界类型」按钮文本来自 `WorldCreationUiState.WorldTypeEntry.describePreset()`（`CycleButton.builder(WorldTypeEntry::describePreset, ...)`）；mixin 这个方法 HEAD 处 `setReturnValue` 即可换成自己的 `Component.translatable(<自定 key>)`，比覆盖别的 mod 的 lang 稳（不受资源包加载顺序影响）。只改显示，level.dat 里的 preset key 不变。当前文案：`defaultskyblock.world_type` = 「推荐」/「Recommended」。
  来源：实测（mixin 生效，建世界屏显示「世界类型：推荐」，建出来仍是空岛）（2026-12-13）。
- `Component.translatable` 编译需要 `com.mojang.brigadier`（`Message` 接口）在 classpath 上；实例对应版本 `com/mojang/brigadier/1.3.10`。
  来源：实测（javac 报 `找不到com.mojang.brigadier.Message`，补 jar 后通过）（2026-12-13）。

## Skyblock Builder 模板机制（21.1.39 反编译 + 实测，2026-12-13）

改「模板空岛」= 换模板文件，不用碰世界预设（预设只决定用哪套维度 + 哪个模板）。

- 模板 = vanilla 结构文件 `config/skyblockbuilder/templates/islands/<name>.nbt`（`.snbt` 也吃）；spreads 在 `templates/spreads/`，下界门在 `templates/portals/`。挂载点是 `config/skyblockbuilder/templates.json5` 的 `templateList`，**第一项 = 默认模板**。
  来源：反编译 `SkyPaths` / `TemplatesConfig` / `TemplateInfo`（2026-12-13）。
- **模板没有 48 格限制**（那是结构方块 GUI 的限制）；保存走 `StructureTemplate` + 自扫包围盒。实测 16×16×2 模板正常加载。
  来源：反编译 `RandomUtility.fillTemplateFromWorld` + 实测（2026-12-13）。
- 队岛中心落在 `(0, 64, 0)`，多队按 `world.json5` 的 `islandDistance`（默认 8192）隔开。
  来源：实测日志 `Created team Spawn ... at BlockPos{x=0, y=64, z=0}`（2026-12-13）。
- 出生点不在 nbt 里，在 config 的 `spawnPointReferences`（north/east/south/west 各一组坐标，坐标是模板内站立方块位置，方向 = 初始朝向）。游戏里保存时靠选区内的 `skyblockbuilder:spawn_block`（「生成方块」）记录，并把它替换成空气；结构保存器要求选区里至少有一个生成方块才能存。
  来源：反编译 `ItemStructureSaver` / `StructureSaverScreen` / `TemplateUtil`（2026-12-13）。
- 结构保存器勾 `save_to_config` 会自动写 nbt + 往 `templates.json5` 的 `templateList`、`spawnPointReferences` 追加条目并重载配置，不用手写 JSON。
  来源：反编译 `ItemStructureSaver.exportToConfig`（2026-12-13）。
- 默认模板 `default.nbt` 实际内容：`8×10×8`、153 方块、L 形草地平台（y=2 草皮）+ 一棵橡树 + 一个箱子 (7,3,7)，出生点 `south [6,3,5]`。**默认岛只有 8×8，装不下仓库。**
  来源：实测（NBT 解析 `default.nbt`）（2026-12-13）。
- StructureTemplate 的 nbt：`{size:[x,y,z], palette:[{Name,Properties?}], blocks:[{pos,state}], entities:[], DataVersion}`；`DataVersion` 写旧值（2730）会被 DataFixer 修，1.21.1 加载正常。
  来源：实测（脚本生成 → 游戏加载成功）（2026-12-13）。
- 装饰能力都在但默认空：`surroundingBlocks`（岛边缘包方块）、`spreads`（岛周围散落结构）、`mainSpawnIsland`（世界出生点单独模板）、`allowPaletteSelection`（只控调色板，不控换世界类型）。
  来源：反编译 `ConfiguredTemplate`（2026-12-13）。
- 工具：`mcpack-dev/skyblock-template-research/template.py`（`inspect` 看剖面/调色板、`demo` 生成样例、`write_structure()` 当库用）；研究笔记 `NOTES.md`。
  来源：本次实现（2026-12-13）。

## 构建环境事实（2026-12-13 实测）

- **`maven.neoforged.net` 在本机 DNS 被污染**：解析到 `199.59.148.201` / `2a03:2880:f10f:83:face:b00c:0:25de`（Twitter/Facebook 段），curl 超时。→ NeoGradle / ModDevGradle 拉不到 userdev，**这台机器上用不了标准 Gradle MDK 流程**。`repo1.maven.org`、`piston-meta.mojang.com`、`maven.fabricmc.net` 都正常。
  来源：实测（curl + nslookup）（2026-12-13）。
- 替代构建法（已跑通）：Mojang `client_mappings.txt`(1.21.1) → 转 tiny v2 → `tiny-remapper 0.15.0` 重映射 vanilla client.jar 成官方名 jar → 直接 `javac` + `jar`。**NeoForge 1.21.1 生产运行时就是官方映射名**（`.minecraft/libraries/net/neoforged/neoforge/21.1.268/neoforge-21.1.268-client.jar` 里就是 `net/minecraft/...` 官方名类），所以 mod 字节码名字直接对得上，**不需要 refmap**（SkyblockBuilder 自己 refmap 缺失也只打一行 warn 照常工作）。
  来源：实测（编译 + 进游戏验证）（2026-12-13）。
- Windows 上 git-bash 调 javac/jar 时 classpath 分隔符是 `;` 不是 `:`；`taskkill` 要用 `MSYS_NO_PATHCONV=1`。
  来源：实测（2026-12-13）。

## dungeonmanager mod 骨架（2026-12-13 实测）

- 骨架实测通过：`/give @s dungeonmanager:raid_portal` 放置后右键弹「副本终端」UI，点「开始探索」服务端日志输出 `[dungeonmanager] start raid requested by TestPlayer`（连点三次三条）。
  来源：实测（游戏内操作 + `logs/latest.log`）（2026-12-13）。
- 无 Gradle 编译（除 default-skyblock 那套依赖外）还必须补：`com/mojang/datafixerupper/8.0.16`、`net/neoforged/bus/8.0.5/bus-8.0.5.jar`、`net/neoforged/mergetool/2.0.0/mergetool-2.0.0-api.jar`（`Dist` 类在这里）。且 `neoforge-*-client.jar` / `-universal.jar` 必须排在官方名 vanilla client jar **前面**：vanilla jar 里 `MenuType` 构造器是 private，NeoForge 补丁版才是 public。
  来源：实测（javac 报错 → 修 classpath 通过）（2026-12-13）。
- 1.21.1 客户端界面注册不能调 `MenuScreens.register`（NeoForge 改成私有），要监听 `RegisterMenuScreensEvent`（`net.neoforged.neoforge.client.event.RegisterMenuScreensEvent`，MOD bus），`event.register(MenuType, ScreenConstructor)`。`CreativeModeTabs.BUILDING_BLOCKS` 是 private 字段，无法直接引用，往原版物品栏塞东西得手搓 ResourceKey 或注册自己的 tab。
  来源：实测（反编译 MenuScreens + javac）（2026-12-13）。

## 物资计价 / 经济（2026-12-13 查）

- 用 Modrinth API 搜 `item value` / `economy price` / `shop currency`（过滤 versions:1.21.1 + neoforge）：**没有「按配方或标签自动估价」的 mod**，命中到的全是「手填价格表 + 买卖界面」类型。搜索结果总数分别 4 / 2 / 3，生态很薄。
  来源：Modrinth API `/v2/search`（2026-12-13 查）
- **AVECOINS - Shop & Economy**（slug `avecoins`，下载 2298）：可配置货币 + 门票 + 商品分类/价格/折扣 + 购物车 + 销售统计；`Selling Box` 让玩家卖物品换币；客户端与服务端都 required。
  来源：Modrinth `/v2/project/avecoins`（2026-12-13 查）
- **Tycoon Shop**（slug `tycoon-shop`，下载 1288）：买/卖两个 tab、批量卖（Ctrl×32 / Shift×64 / Ctrl+Shift 全卖）、单件可同时标多种硬币价格、支持带 components 的物品（附魔书/命名工具/药水）、可选销售税（`tax_enabled` / `tax_percent`）、价格表是**一分类一个 JSON**（`categories/<name>.json`），支持把 item 或整个分类锁到任务完成后再解锁；双端 required。
  来源：Modrinth `/v2/project/tycoon-shop`（2026-12-13 查）
- **Pomelo's Shop**（slug `pomelos-shop`，下载 449）：GUI 买卖 + 内置货币、玩家自己挂单设买卖价、物品禁用名单、价格 overlay；命令 `shop sell <price>` 等；双端 required。
  来源：Modrinth `/v2/project/pomelos-shop`（2026-12-13 查）
- 三者共同点：价格**逐条手填**，配置里没有按 tag / 配方 / 稀有度批量定价的声明；都要求客户端也装（不是纯服务端）。
  来源：同上三页描述（2026-12-13 查）
- **森罗物语（Kaleidoscope）系列 mod 自身没有计价系统**：厨房（KaleidoscopeCookery）/ 酒馆（KaleidoscopeTavern）源码里没有价格 / 货币 / 商店模块，只有厨师村民交易（新手：12 番茄 / 16 生菜 / 20 稻种 / 12 红辣椒 / 8 绿辣椒 / 1 毛毛虫 换 1 绿宝石；4 级卖汤 1–5 绿宝石）。别的整合包里出现的「森罗物语 食材价格 / 汤类售价」是那些整合包自己配的出货箱价格表，不是 mod 自带。当前整合包（2026-12-14 mods 清单 7 个 jar）没装森罗物语。
  来源：GitHub `KaleidoscopeMods/KaleidoscopeCookery` `ModTradesEvent.java` + 全仓库 grep（2026-12-15 查）
- 森罗物语厨房配方是数据驱动 JSON（1.21.1 路径 `data/kaleidoscope_cookery/recipes/`，491 条），type 全是自定义：`pot` 199 / `stockpot` 122 / `millstone` 85 / `flex_pot` 28 / `flex_stockpot` 28 / `chopping_board` 16 / `teapot` 7 / `steamer` 4 / `bamboo_tray` 2；`ingredients` 仍是原版 item/tag 对象数组。本项目 `gen_prices.py` 只认原版配方 type，要算它的菜品价得补这些 type 的解析。许可：代码 BSD-3-Clause、资源 CC BY-NC-SA 4.0。
  来源：GitHub 仓库 zip 实读 `src/generated/resources/data/kaleidoscope_cookery/recipes/`（2026-12-15 查）
- **Lightman's Currency `1.21-2.3.0.6` 已装实例**（2026-12-15）：文件 `lightmanscurrency-1.21-2.3.0.6.jar`（8,073,221 字节，sha1 `bb16d428902b6d83c5203e9cf50984ef4b9f769a`，Apache-2.0，Modrinth 351 万下载），双端 required；硬依赖 neoforge ≥21.1.197 + minecraft [1.21.1,1.21.2)，Curios/Patchouli 可选。内容：六档硬币（铜/铁/金/绿宝石/钻石/下界合金，另有巧克力币/古钱币）、钱包、ATM（面额兑换 + 存取）、个人/团队银行账户、交易机（卖/买/以物易物，管理员无限库存）、`/lcbank` 命令，jar 自带完整 zh_cn。未进游戏实测。
  来源：Modrinth API `/v2/project/lightmans-currency` `/version` + 下载后 sha1/sha512 校验一致 + jar 内 `META-INF/neoforge.mods.toml` 与 `lang/zh_cn.json` 实读（2026-12-15）
- **EconomyCraft 1.12.0（1.21.1 NeoForge，GPL-3.0，服务端 only、客户端不用装，923KB，Modrinth 45,858 下载）**：`/eco` 菜单含商店（买卖，无限库存）、Sell Items 回收页（丢进去看总价确认，无价物品不能卖，耐久折价、附魔加价）、拍卖、订单、每日奖励、排行榜、`/worth` 查价、`autosell`、交易记录；配置 `config/economycraft/{config,prices}.json`，`prices.json` 格式 `"<item>": {"category","stack","unit_buy","unit_sell"}`（jar 内默认表 224KB），可直接用我们的价格表生成；动态定价默认关。**入口全是命令**（`/eco` `/shop` `/sell` `/worth`），没有方块/物品入口，GUI 是箱子式容器菜单（`HubUi$HubMenu`、`SellUi$SellMenu` 等，客户端不需装 mod）；没有工具提示/EMI 查价。没查到银行/利息/存款，余额是玩家数字，无实物币。自带 zh_cn。
  来源：Modrinth `/v2/project/economycraft` `/version` + 下载 jar 实读 `assets/economycraft/prices.json` / `config.json` / `zh_cn.json` / `META-INF/neoforge.mods.toml`（2026-12-15 查）
- **Tyco 0.3.0（1.21.1 NeoForge，MIT，176KB，下载 86）**：六档硬币（实物）+ Seller 回收块 + Shop 商店块 + Banker 换面额；全数据驱动（datapack `data/tyco/recipe/tyco:selling|shop_entry|shop_category` 或 KubeJS），可批量生成我们的价目表。没有银行/储蓄账户、没有利息；1.21.1 只有这一个构建，太新。
  来源：Modrinth `/v2/project/tyco` `/version` + 项目页说明（2026-12-15 查）
- **Kuro's Economy 4.1.1（1.21.1 NeoForge，ARR，1.18MB，下载 7,069）**：ATM（存取现金/支票）、六档现金纸币（1 元硬币 + 5/10/50/100/500 纸币）、银行账户、PayDay 利息（默认 2%、最低余额 500）、自动售货机/商店（Server Shop 无限库存，只卖不收）、`/price` 给物品标价。**没有系统回收页**，价格靠 `/price` 标在物品上，不适合我们 1000 条价目表。
  来源：Modrinth 项目页 + 官方文档 kurodocs.gitbook.io（Blocks / PayDay / Items 页，2026-12-15 查）
- **「物品显示价值」没找到能直接用的现成 mod（2026-12-17，用户提「可以找现成 mod」）**：Modrinth 搜 `item value / item worth / price tooltip / value display / sell price tooltip / rarity tooltip` 等词，限 `versions:1.21.1` + `categories:neoforge`——没有「读自定义价目表、把价格写进物品提示框」的 mod。命中的全是 Paper/Spigot 插件（Simple Worth、HoverWorth、SellWorth、Worthify 等，要 ProtocolLib / EconomyShopGUI 那套插件环境）或自带价格表的服务端经济 mod（EconomyCraft 无提示框/EMI 查价见上，Kuro's Economy 的 `/price` 是手标价）。LootRun 的 RarityCore 联动是把卖价映射成 7 档稀有度，不显示价格，且 LootRun 只有 1.20.1 Forge。→ 自己加的代价很低：`mcpack_economy` 里 `PriceTable` 已有（D-066 数据包化），挂 `ItemTooltipEvent` 追加一行即可，跟回收终端同一份表同一个 `/reload`。
  来源：Modrinth API `/v2/search` + `/v2/project`（2026-12-17 查）
- **`mcpack_economy` 1.0.0 第一版（2026-12-15 写好、编译通过并部署）**：工程 `E:\Hermes_Program_WorkSpace\mcpack-dev\economy\`（无 Gradle，`build.sh` → `build/mcpack_economy-1.0.0.jar`，30KB，jar 已拷入实例 `mods/`，`lightmanscurrency` jar 已删）。modid `mcpack_economy`；方块 `shop_terminal`（贴图借金块占位，右键开菜单）、物品 `coin`（借金粒占位）、菜单 `shop_terminal`（上面 9 格回收格 + 两个按钮：回收全部 / 取出硬币（一次最多 64））；余额存玩家 `getPersistentData()` 的 `mcpack_economy:balance`（long），`Balance.COIN_VALUE = 1`；**硬币不需要单独的存入按钮**——直接扔回收格，按面值一起回收（用户 2026-12-15 定）；价目表打包在 `data/mcpack_economy/prices.json`（复制自 `price-baseline/prices.json`，支持精确 id / 通配 / tag 键），0 价禁卖、带内容物容器禁卖、耐久按剩余比例折（下限 5%）；**没做**附魔加价、商店购买页。未进游戏实测。
  来源：工程实跑 `bash build.sh` exit=0 + jar 内容核对 + 部署 md5 一致（2026-12-15）
- **`mcpack_economy` 1.0.0 模型重做（2026-12-15，D-049）**：`shop_terminal` 改成 21 元素的方块模型（`assets/mcpack_economy/models/block/shop_terminal.json`，贴图键全部指向 `minecraft:block/*`：deepslate_tiles / copper_block / cut_copper / black_concrete / diamond_block / gold_block / iron_block / light_gray_concrete / lime_concrete / sea_lantern / chiseled_copper），blockstate 改为 4 个 `facing=north|east|south|west` 变体（y 0/90/180/270）；`coin` 改成 3D 硬币堆（4 元素，`parent: minecraft:block/block`，三层金币 + 菱形压纹，uv 铺满 gold_block 整图）；`ShopTerminalBlock` 加 `FACING` 属性。jar 32,051 字节，md5 `53f8e8deffe328f5b9640a24708629dc`，已拷入实例 `mods/`（md5 一致）。无新贴图文件。
  来源：`bash build.sh` exit=0 + `unzip -l` 核对 jar 内文件 + md5sum 比对（2026-12-15）+ 预览渲染 `evidence-preview.png`

## LootRun 计价实现（源码 1.0.11 主分支，2026-12-13 实读）

克隆 `github.com/Ku00115/LootRun`（main，约 144 个 java 文件）+ 读作者自带文档 `PRICE_CALCULATION.md` / `BASE_MATERIAL_PRICES.md`。

- **版本**：1.0.11（2026-07-14），Forge，支持 1.20.1–1.20.6，**没有 1.21.x**。→ 我们的 1.21.1 NeoForge 装不了，只能抄算法。
  来源：Modrinth API `/v2/project/9BfkbLEO/version`（2026-12-13 查）
- **三层价格**：`unit value`（内部单位卖价，撤离估值/卖出/配方推导都用它）→ `shop price`（作者手填的商店买价）→ `buy price`（玩家实付 = unit × `buyMultiplier`，按分类规则可覆盖，默认 -1 = 未设）。卖价 = unit，玩家卖出价 = `round(shopPrice / buyMultiplier)`。
  来源：`PRICE_CALCULATION.md` + `TradePricingService.java:51-134`
- **定价主流程**：`ItemStack → 归一化定价身份（剥掉无关 NBT，枪械保留 GunId/AmmoId/AttachmentId）→ 算 unit value → 套交易配置/可见性/买价倍率 → 报价`。
- **递归推导**：`ItemValueService.unitValue` 深度上限 `MAX_RECIPE_DEPTH = 8`，用 `Set<String> visiting` 防环（命中环或超深就返回基础锚点值）；同一物品多条配方取**最便宜的有效配方**；结果进 `CACHE`。
  来源：`ItemValueService.java:59,390-433`
- **配方公式**：`ceil((Σ输入值×数量 + 加工费) / 产出数量)` 再乘类型系数——合成按占位材料数 1.00 / 1.02(3-5种) / 1.05(6+)，冶炼·高炉·烟熏 1.05，营火 1.03，锻造 1.10，Create 冲压 1.05 / 混合 1.10 / 序列组装 1.20，冰火龙炉 1.15，其它 1.10。
  来源：`PRICE_CALCULATION.md`「Recipe Formula」
- **手填只是种子**：作者在创造+OP2 打开交易终端编辑模式，给基础材料填价，再点「Scan JEI Prices」递归算出全库，落盘 `config/lootrun/generated/recipe_prices.json`（旧路径 `config/lootrun/generated_recipe_prices.json`）。`baseValues`（商店价）**不参与**配方推导，`manualBaseSeeds`（内部单位值）才参与——改成品商店价不会污染整套配方。
  来源：`PRICE_CALCULATION.md`「Manual Prices」+ CurseForge 说明
- **tag 定额覆盖**（防一个廉价替代品拖垮整个配方族）：`minecraft:logs` 12、`wool` 12、`stone_tool_materials` 8、`c:ingots/iron` 70、`gold` 150、`copper` 28、`silver`/`steel` 220、`lead` 120、`tungsten` 620、`zinc` 42。多选项的 tag 只有在所有非空选项同值时才算覆盖，否则退回「取最便宜选项」。
  来源：`PRICE_CALCULATION.md`「Tag Overrides」
- **硬编码基础锚点表**（`BASE_MATERIAL_PRICES.md`，可读全文）：钻石 520、铁锭 70、金锭 150、下界合金碎片 700、绿宝石 320、不死图腾 2600、下界之星 4200、鞘翅 5200、龙蛋 9000。**可合成/可加工的东西一律不硬编码**，留给配方推。
- **六种 PricePolicy** 决定 max 时谁优先：`MANUAL_SHOP_ONLY`（只影响商店）、`MANUAL_BASE_SEED`（当锚点参与推导）、`BASE_MATERIAL`（锚点优先、配方兜底）、`RECIPE_DERIVED`（配方优先、锚点兜底）、`LOCKED_SPECIAL`（boss 掉落/稀有物/奖杯锁死高价）、`RUNTIME_SPECIAL`（药水/附魔/纹饰/染色/桶/枪械附件，按当前栈现算）。
  来源：`PRICE_CALCULATION.md`「Price Policies」
- **附魔计价**：每级 `costLevels = avg(minCost,maxCost) × 稀有度倍率(1.0/1.15/1.35/1.65) × 1.35(宝箱) × 0.25(诅咒)`，累计封顶 100 级，再做 `premium = ceil(到该等级所需经验×0.20) + 等效等级×35 + 附魔条数×100`。
  来源：`PRICE_CALCULATION.md`「Enchanted Items And Books」
- **耐久只砍卖价**：`sellUnit = floor(sellUnit × 剩余耐久比例)`，比例下限 5%；买价不因耐久折。
- **防套利**：默认 `allowContainerSell = false`，装了东西的潜影盒/背包一律不能卖（查 `Items`/`Inventory`/`BlockEntityTag.Items`），要卖得进 `containerSellWhitelist`。
- **缓存失效签名**：generated 缓存里带 mod 列表签名 + 价格规则版本 + 手填种子签名，任一变化就丢弃重算。
- **JEI 是可选的**：扫描走客户端 JEI（`JeiPriceBridge` 用 `LinkageError` 把 JEI API 隔开，没装 JEI 也能跑），生成的价格库随整合包分发，玩家不需要装 JEI。
- **保险不花钱**：`InsuranceService` 只是给物品打 `INSURED` tag（记 owner UUID），玩家最多保险 `maxInsuredItems`（默认 4）件/叠，撤离失败归还；代码里没有任何保费计算。
  来源：`InsuranceService.java` 全文 + `PRICE_CALCULATION.md`
- **稀有度联动**：开 RarityCore 集成时按 LootRun 卖价映射 7 档，阈值 1 / 90 / 220 / 900 / 2800 / 6200 / 12000；同时清空 RarityCore 自己的自动稀有度表。

## dungeonmanager 维度生命周期（2026-12-13 实测）

- **`ServerLevel` 构造参数里的 seed 不参与 worldgen**：1.21.1 `ServerLevel.<init>` 用 `server.getWorldData().worldGenOptions().seed()`（世界种子），构造参数 seed 只传给 `ChunkMap` 之类。想给单个维度换种子只能改 `RandomState.create` 的入参。
- **RandomState 的 mixin 比 mod 类加载更早**：注入方法体里直接 `INVOKESTATIC` 到 mod 类会 `ClassNotFoundException → Attach error`，进而崩服。解法：状态放在 mixin 自己的 `@Unique` 字段里（只用 JDK 类），外部用反射调 `RandomState.class.getDeclaredMethod("dungeonmanager$setPendingSeed", long.class)` 设置。
- **`@Unique` 静态方法必须是 private**，否则 `InvalidMixinException: contains non-private static method`。
- **mixin 接口（`@Mixin(ServerLevel.class) interface ...Accessor`）必须列在 `mixins.json` 的 `"mixins"` 数组里**，且包名要和 `"package"` 一致，否则 `ClassNotFoundException` 或目标类根本没实现接口（`ClassCastException`）。
- **运行时注册进 LEVEL_STEM 注册表的 LevelStem 会在保存 level.dat 时崩服**：`PrimaryLevelData.setTagData → WorldGenSettings.encode → WorldDimensions.<init>` 把注册表条目收集成 map，`byId` 里残留旧条目就 `Duplicate key`。解法：**不要注册**（`ServerLevel` 构造不需要），顺便让一次性维度天然不持久化。
- **level.dat 会把运行时维度持久化**：如果维度注册进了 LEVEL_STEM 且玩家在维度里退出，重启后维度被自动加载、玩家回到旧维度。启动/退出时都要 purge（`getAllLevels` 里 key 属于 `dungeonmanager:raid_*` 的维度移除 + 玩家送回主世界）。
- **只拦 `ServerLevel.save` 不够**：chunk 从内存卸载走 `ChunkMap.save(ChunkAccess)`（已拦），但实体的 `entities/*.mca` 和 `poi/*.mca` 走独立保存路径，实测仍写约 336K（待补拦截）。
  来源：实测（`mcpack-dev/dungeon-manager/` 构建 + 游戏内跑通 + 崩溃复现/修复）（2026-12-13）。

## 离线计价生成器（本项目自建，2026-12-13 实测跑通）

- 脚本 `mcpack-dev/price-baseline/gen_prices.py`：不跑游戏，直接读客户端/mod jar 里的 `data/<ns>/recipe/*.json` + `data/minecraft/tags/item/*.json`，按 LootRun 的算法（锚点 + 递归配方推导 + tag 定额覆盖 + 深度 8 + 看环）离线生成价格表。
- 实测（1.21.1 官方客户端 jar）：`anchors=336 recipes=1290 tags=147 priced=1078`，产出 `prices.json` / `anchors.json`。
- 抽样与 LootRun 验收清单（`PRICE_ACCEPTANCE_CHECKLIST.md`）定性一致：原木 12、木板 3、木棍 2、圆石 8、石镐 28、熔炉 64、铁锭 70、铁粒 8、铁块 630、金块 1350、钻石 588（来自深层钻石矿 560×1.05 熔炼）、钻石剑 1178、水桶 210（3 铁锭）、下界合金锭 3792、鞘翅 5200。
  来源：实测（`python gen_prices.py <client.jar>`）（2026-12-13）
- **尚未覆盖**：附魔 premium、药水/喷溅/滞留、填充桶内容溢价、容器禁售、TACZ 类枪械附件、耐久折价——LootRun 是运行时算的，这部分脚本里还没做。锚点表里暮色森林/Create/冰火的行也在，但对应 mod 没装时不会生效。
- **许可注意**：LootRun 是 GPLv3，代码不能直接搬进我们的 mod；锚点数值和算法思路可以自己重写。
  来源：仓库 `LICENSE`（GNU GPL v3）
- **离线脚本与 LootRun 的策略差一处**：脚本 `unit_value` 是 `max(锚点, 配方推)`，LootRun 是 `BASE_MATERIAL` 锚点优先、配方兜底（见 `PRICE_CALCULATION.md`「Price Policies」）。结果：石头 LootRun 8 / 我们 9（熔炼推 8×1.05 取整）、钻石 LootRun 520 / 我们 588（深层钻石矿 560×1.05）、钻石剑 LootRun 1042 / 我们 1178。要做成正式价格表得把 policy 分层补上。
  来源：对比 `lootrun-reference/PRICE_CALCULATION.md`「Price Policies」与 `price-baseline/prices.json` 实测输出（2026-12-15 查）

## 输入法

- IMBlocker 1.21.x NeoForge 有构建；自动按焦点切换输入法状态（不敲字时关、打开聊天框/输入框时开），同时修候选框定位、命令自动切英文等。1530 万下载，活跃维护。
  来源：Modrinth + CurseForge + MC百科（2026-12-13 查）
- IMBlocker 5.6.3-neoforge+1.20.6-1.21.8（2026-11-28）已装入模板实例 `mods/`，无额外依赖，覆盖 1.21.1 NeoForge。
  来源：实测（Modrinth CDN 下载 + jar 校验）（2026-12-13）
- yiche's No IME Stuck：1.21.1 NeoForge 专用客户端 mod，5.5 KB 无依赖，只修 WASD 被输入法拦截这一个问题，无需配置。
  来源：CurseForge（2026-12-13 查）
- IMBlocker 已知性能坑：早期版本在 FTB 任务搜索框严重卡顿（#114，5.4.3.1 已修）；游戏内输入法渲染在原版权限字体系统 + 英特尔集显上可能导致显卡驱动崩溃画面冻结（1.20.x 上的坑，1.21.1 未确认）。
  来源：GitHub issue + Changelog（2026-12-13 查）

## When Dungeons Arise 可调层（2026-12-13 查）

控制「一个维度只生成一个 WDA 结构」有三层，全都不用改 jar：

- 配置 `config/when-dungeons-arise-common.toml` 是**逐结构参数**：每组含 `<name>Generates`（总开关）、`<name>Spacing` / `<name>Separation`（chunk 单位，spacing 必须大于 separation，调到 spacing 1 / separation 0 就是每个区块都生成）、`<name>Size`（jigsaw 迭代次数）、`<name>TransformsTerrain`（是否改造周围地形）、`<name>SpawnpointSeparation`（离 (0,0) 多远才允许生成，防止贴出生点）、`<name>MapTrades`。
  来源：GitHub 配置样例 `nico7731/config/…when-dungeons-arise-common.toml`（2026-12-13 查）
- 结构集 `data/dungeons_arise/worldgen/structure_set/minor_structures.json` 是 `minecraft:random_spread`，`spacing 25 / separation 20`，含 25 个结构各带 weight（权重 1–3）。
  来源：GitHub `Aureljz/WhenDungeonsArise--Forge` master 源码（2026-12-13 查）
- 群系限制是 datapack tag：`data/dungeons_arise/tags/worldgen/biome/has_structure/<structure>_biomes.json`（`replace` + `values`，各结构 tag 内容不同），可整表替换。作者自述 structure layout / loot / mobs 的进一步定制走 datapack。
  来源：同上 + CurseForge 描述（2026-12-13 查）
- 规模口径：官方描述「30+ unique structures」，作者把结构分成 minor / fortified / jungle / heavenly / campsite 等几组，每组有自己的生成参数。
  来源：CurseForge 描述 + 配置分组名（2026-12-13 查）

### 生成判定怎么算（读源码，2026-12-13）

- **1.21.1 的 2.1.68 jar 里只有两个 structure_set，没有 config toml、没有 Config 类**：`major_structures` 32 个结构、`spacing 50 / separation 45`（salt 88371663）；`minor_structures` 6 个（fishing_hut / wishing_well / jungle_tree_house / bathhouse / abandoned_temple / lighthouse）、`spacing 45 / separation 40`（salt 342415935）。注册表里 `dungeons_arise:` 命名空间共 **40** 个结构（有 2 个不在任何 set 里）。
  来源：jar 内文件 + 实测（`Registry` 枚举）（2026-12-14）
- ⚠️ 更正：之前记的「major 9 个 spacing 100/80、minor 25 个 25/20」以及「每个结构有 Generates / Spacing / SpawnpointSeparation / TransformsTerrain 配置项」都是 **master 分支（Forge 1.20 代码线）**的东西，2.1.68 已经没有了。要在 1.21.1 上改生成参数，只能覆盖 datapack 的 `structure_set/*.json` 和 `tags/.../has_structure/*_biomes.json`。
  来源：对比 GitHub master 与 2.1.68 jar（2026-12-14）
- **地形门槛写死在每个结构的 Java 类里**（`isFeatureChunk`），数据层改不了：取该 chunk 角点的 `WORLD_SURFACE_WG` 高度和地表首个方块——陆地结构要求 `topBlock.getFluidState().isEmpty()`（`shiraz_palace`、`mining_system`、`abandoned_temple` 等），水上结构要求**非空流体**（`undead_pirate_ship`、`illager_galley`、`illager_corsair`）。
  来源：同上 `structures/**/*.java`（2026-12-13 查）
- **高度门槛按结构各写各的**：`shiraz_palace` 要求 `landHeight < 75`，其它结构（如 `mining_system`）没有高度门槛。
  来源：同上（2026-12-13 查）
- **结构起点 Y 是从地表算的固定偏移**：`shiraz_palace` = 区块中央 `WORLD_SURFACE_WG` 之上 8 格，`mining_system` 之上 10 格，`undead_pirate_ship` 走 heightmap placement 贴水面；三者 generation step 都是 `SURFACE_STRUCTURES`，地下结构也是从地表起点往下长。
  来源：同上（2026-12-13 查）
- 群系限制举例：`shiraz_palace_biomes` = `minecraft:desert` + `#minecraft:has_structure/desert_pyramid`；`abandoned_temple_biomes` = `#is_taiga` + `#is_hill` + `#is_mountain`；`mining_system_biomes` = 丛林/森林/针叶林 + desert/plains/savanna 等九项。
  来源：同上 `tags/worldgen/biome/has_structure/*.json`（2026-12-13 查）
- ⚠️ 上面读的是 **master 分支（Forge 1.20 代码线）**，1.21.1 版没逐行核对；`StructureFeature` → `Structure` 的 API 换了，判定逻辑大概率一致但要现场验。
  来源：同上（2026-12-13 查）

### 实测（本机 1.21.1 NeoForge 21.1.268 + WDA 2.1.68，2026-12-14）

探针：`dungeon-manager/src/main/java/com/mcpack/dungeonmanager/debug/WdaProbe.java` + `WdaBorderProbe.java`，开关 `-Ddungeonmanager.probe=border`，证据 `mcpack-dev/dungeon-manager/evidence/wda-probe/`。

- 空岛（void）主世界：40 个 WDA 结构全部 `not found`，而且都是 **0 ms** 返回——没有地形就没有候选点，locate 直接空转结束。
- 自建副本维度（`RaidDimensionFactory.create`，overworld multi-noise + seed 20261213）：**37/40 找得到**；最近的 `wishing_well` 659 格，最远 `keep_kayra` 10731 格。半径参数 3 时多数找不到（只扫几个格子），半径 24 才基本全中。
- 单结构 `findNearestMapStructure` 耗时 **0–9315 ms**（`coliseum` 9315 ms、`scorched_mines` 8300 ms、`bandit_towers` 7108 ms；近处的 0–70 ms）。`monastery` 在半径 3 下花了 13746 ms 才找到（dist 848）。→ 不能在服务端 tick 里同步跑。
- 结构水平外接尺寸实测（bbox）：`mechanical_nest` 228×227、`plague_asylum` 224×220、`mining_complex` 215×209、`foundry` 192×187、`bandit_towers` 167×183、`thornborn_towers` 165×187、`shiraz_palace` 144×144、`illager_campsite` 174×159、`bandit_village` 103×133、`monastery` 54×84、`wishing_well` 16×16。
- 续：`undead_pirate_ship` 63×48（高 31）、`illager_corsair` 63×48（高 31）——来源：实例 `logs/2026-12-14-*.log.gz` 里 `placement for dungeons_arise:<结构>: ... bbox 63x48x31`（2026-12-14 查）。一共 13 个结构有实测尺寸，WDA 2.1.68 共 40 个。
- **世界边界是按维度独立的**：`overworld.getWorldBorder() == raid.getWorldBorder()` 为 false；把 raid 边界设成 center (16.5, 848.5) / size 512 后，主世界边界仍是 5.9999968E7。→ 「边界跟着结构走」不需要 DimWorldBorder。
- **512×512 框里混着原版结构**：扫 1024 个 chunk（STRUCTURE_STARTS，12.4 s）数出 `mineshaft` 7、`trial_chambers` 2、`ruined_portal` 1、`trail_ruins` 1、`village_plains` 1、`monastery` 1。→ 「一个维度一个建筑」得先把原版结构在副本维度里禁掉，WDA 的参数管不了这个。
- `Heightmap.WORLD_SURFACE` 在只生成到 `STRUCTURE_STARTS` 的 chunk 上返回 **-64**（默认值），量「结构悬不悬空」必须把 chunk 生成到 FULL 再取高度。
- **datapack 覆盖 WDA 的 structure_set 生效**（实测：把 `major_structures` 只留 `monastery`、spacing 从 50 压到 16/separation 12，`minor_structures` 的 spacing 拉到 500/450；结果 shiraz_palace / bandit_towers / plague_asylum 三个 locate 立刻 `not found 0 ms`，说明覆盖真的替掉了 mod 自带的那份）。文件放 `saves/<world>/datapacks/<name>/data/dungeons_arise/worldgen/structure_set/*.json`，`pack_format` 48。
- **结构集列表是每 level 一份，不是全局**：`ChunkGeneratorStructureState.createForNormal(RandomState, seed, BiomeSource, HolderLookup<StructureSet>)` 把过滤后的列表存进 `possibleStructureSets`，`ServerChunkCache#getGeneratorState()` 拿得到；过滤条件只有「这套结构集的群系能不能出现在这个维度的 biome source 里」。
- **按副本裁剪结构池已实现并实测**（`MixinChunkGeneratorStructureState` + `RaidCuration`）：注入 `createForNormal` HEAD，剪完用反射调私有构造器（`RandomState, BiomeSource, long, long, List`）造新 state 并 `setReturnValue`。实测同一存档两局，白名单 monastery / plague_asylum 分别 `possibleStructureSets = 1`（原 19 个），非白名单结构 locate `not found 0 ms`。证据 `mcpack-dev/dungeon-manager/evidence/wda-curation/`。
- 同一实验的耗时对比（同种子 20261213、同目标 monastery）：locate **13746 ms → 6912 ms**；扫 512 框里 1024 个 chunk **12433 ms → 2788 ms**；框里目标结构只剩 **1 个**（原版结构照旧：`mineshaft`×7、`trial_chambers`×1、`shipwreck`、`buried_treasure`、`ruined_portal`、`swamp_hut` 各 1）。
  → 结论：收 narrow 结构池 + 压 spacing 有效（折半），但**剩下的秒数在群系/地形门槛上**——monastery 在原点附近没有合法落点，照样要扫到 701 格才命中。
  来源：实测（同一探针两次跑，2026-12-14）
- **海档结构离出生点 1122 格（2026-12-14 实测）**：`raid_1`（seed `-8864414581909662764`，白名单只放 `dungeons_arise:illager_galley`），撤离仓出生点 `(0, 63, 0)`，玩家 `/locate structure dungeons_arise:illager_galley` 最近命中 **1122 格**。
  → 证明「白名单允许生成」不等于「生成在附近」：水上结构要 `#minecraft:is_ocean` + 地表有流体，原点附近是陆地时最近命中直接被推到上千米外。
  来源：用户游戏内实测（2026-12-14）

## 整合包当前 mods 清单（2026-12-14 实测）

实例 `E:\Program Files\PCL2\.minecraft\versions\1.21.1-NeoForge_21.1.268\mods\` 共 **7 个 jar**，没有别的内容 mod：
DistantHorizons 3.4.1-1.21.1 / DungeonsArise 2.1.68 / IMBlocker 5.6.3 / LibX 6.0.15 / SkyblockBuilder 21.1.39 / default-skyblock 1.0.0 / dungeon-manager 1.0.0。
来源：实测（目录列表）（2026-12-14）

QoL / 性能层 13 个 jar 已于 2026-12-14 凌晨全部拷入 `mods/`（原 7 + 新 13 = **20 个 jar**），`mcpack-dev/qol-staging/` 留了同一份副本可回滚；**尚未进游戏实测**（拷入时游戏已退出，下次启动才加载）。
下面的版本核对是安装前的来源记录（Modrinth API `/project/{slug}/version?game_versions=["1.21.1"]&loaders=["neoforge"]`，2026-12-14 查）：

| mod | 最新 1.21.1-neoforge 构建 | 日期 | 许可 |
|---|---|---|---|
| EMI | 1.1.24+1.21.1+neoforge | 2026-05-13 | MIT |
| JEI | 19.76.1.484 | 2026-11-29 | MIT |
| Jade | 15.11.0+neoforge | 2026-12-08 | CC-BY-NC-SA-4.0 |
| AppleSkin | 3.0.9+mc1.21 | 2026-04-01 | Unlicense |
| Mouse Tweaks | 1.21-2.26.1-neoforge | 2024-08-17 | BSD-3-Clause |
| Xaero's Minimap | neoforge-1.21.1-26.6.0 | 2026-10-05 | ARR |
| Xaero's World Map | neoforge-1.21.1-1.47.0 | 2026-10-05 | ARR |
| ModernFix | 5.28.0+mc1.21.1 | 2026-11-28 | LGPL-3.0 |
| FerriteCore | 7.0.3-neoforge | 2026-01-25 | MIT |
| EntityCulling | 1.12.3 | 2026-12-08 | tr7zw Protective License |
| ImmediatelyFast | 1.6.15+1.21.1-neoforge | 2026-10-13 | LGPL-3.0+ |
| Sodium | mc1.21.1-0.8.15-neoforge | 2026-12-08 | Polyform Shield 1.0.0 |
| Iris | 1.8.14-beta.1+1.21.1-neoforge | 2026-06-13 | LGPL-3.0 |
| Clumps | 19.0.0.1 | 2024-08-13 | MIT |
| Sophisticated Backpacks | 1.21.1-3.26.27.2292 | 2026-12-11 | ARR |
| Controlling | 19.0.7 | 2026-11-28 | MIIT→MIT |
| BetterF3 | 11.0.3 | 2024-11-04 | MIT |

- **实装与上表的差异**：Jade 取的是 release `15.10.6+neoforge`（`15.11.0+neoforge` 是 beta，跳过）。
  来源：Modrinth API version_type 字段 + 已拷入的 jar 文件名（2026-12-14）
- **新装 13 个 jar（实装清单）**：`emi-1.1.24+1.21.1+neoforge` / `modernfix-neoforge-5.28.0+mc1.21.1` / `ferritecore-7.0.3-neoforge` / `entityculling-neoforge-1.12.3-mc1.21.1` / `ImmediatelyFast-NeoForge-1.6.15+1.21.1` / `sodium-neoforge-0.8.15+mc1.21.1` / `iris-neoforge-1.8.14-beta.1+mc1.21.1` / `appleskin-neoforge-mc1.21-3.0.9` / `Jade-1.21.1-NeoForge-15.10.6` / `MouseTweaks-neoforge-mc1.21-2.26.1` / `Controlling-neoforge-1.21.1-19.0.7` / `Searchables-neoforge-1.21.1-1.0.2`（Controlling 的必选依赖）/ `Clumps-neoforge-1.21.1-19.0.0.1`。
  来源：实测（`mods/` 目录列表 + Modrinth 下载 + zip 完整性校验）（2026-12-14）
- 依赖核对结果（读各自 `META-INF/neoforge.mods.toml`）：除 Controlling → `searchables` 外，其余新装 mod 的必选依赖只有 `neoforge` / `minecraft`，没有别的要补。
  来源：实测（jar 内 toml 解析）（2026-12-14）

- slug `inventory-sorter` / `travelers-backpack` 在 Modrinth 404（这两个名字不是当前 slug）。
  来源：同上（2026-12-14 查）
- 许可注意：Jade 是 **CC-BY-NC-SA**（收费变现就不能用）、Xaero 两件是 **ARR**（只能原样装）、Sodium 是 Polyform Shield、EntityCulling 是 tr7zw 保护性许可——都按 D-028 的口径判定。
  来源：Modrinth `/v2/project/{slug}` license 字段（2026-12-14 查）

### 装备耐久显示 mod（2026-12-17 查，Modrinth API）
- **Durability Viewer Continuation** 1.2.0-neoforge-1.21.1（modid `durabilityviewer`，GPL-3.0，95,276 字节，sha1 `e76e17c121f9b443ab4925241ba031b3ee8a7878`，2026-11-04 发布，44,019 下载）：HUD 常驻显示护甲/工具耐久、弓的箭数、空背包格数、状态效果剩余时间；要求 neoforge ≥21.1.0、minecraft [1.21.1,1.22)；自带 zh_cn。
  来源：Modrinth API + 已装 jar（2026-12-17）
- **Durability Tooltip** 1.2.0-neoforge-mc1.21（modid `durabilitytooltip`，ARR，20,821 字节，sha1 `27015a66698570f06e5fa164433e4d80e7506ac7`，2026-09-07 发布，15,756,688 下载）：鼠标悬停物品显示耐久数值；要求 neoforge ≥21.0.78-beta、minecraft [1.21,1.21.11)、必选依赖 `supermartijn642configlib` ≥1.1.6；lang 仅 en_us 等、无 zh_cn。
  来源：Modrinth API + 已装 jar（2026-12-17）
- **SuperMartijn642's Config Lib** 1.1.8-neoforge-mc1.21（modid `supermartijn642configlib`，ARR，207,514 字节，sha1 `07452242e389975e8a88b97066f4bae6a4ebe574`）：Durability Tooltip 的必选前置。
  来源：Modrinth API（2026-12-17）
- 实测（2026-12-17，`tools/launch-instance.py` 启动到主菜单）：三个 jar 都在加载的 mod 列表里（`mod/durabilityviewer`、`mod/durabilitytooltip`、`mod/supermartijn642configlib`）、无报错；未进世界看 HUD/tooltip 实际观感。
  来源：实测（实例 `latest.log`）

## 结构包许可（借建筑前必须过这一关）

- **MVS - Moog's Voyager Structures**：许可 **MIT**，支持 1.21.1 + NeoForge，130+ 原版风格结构，948 万下载，最新 5.2.1（2026-12-09 发布）。
  来源：Modrinth API `/v2/project/moogs-voyager-structures`（2026-12-14 查）
- **When Dungeons Arise（我们定的第一版副本来源）**：许可 **All Rights Reserved**。整包装进整合包没问题，但**不能抠它的结构文件改/重新打包**。
  来源：Modrinth API `/v2/project/when-dungeons-arise`（2026-12-14 查）
- **Explorations**：**CC-BY-NC-ND-4.0** —— NC 挡商用变现、ND 挡改动，两个都踩，别碰。
  来源：同上（2026-12-14 查）
- **Towns and Towers / Wabi-Sabi Structures**：**CC-BY-NC-SA** —— 禁商用 + 传染，同样别碰。
  来源：同上（2026-12-14 查）
- **Structory**：自定义许可 `Stardust Labs License`，**Formations**：All Rights Reserved —— 都要逐个读原文才能确定能不能改。
  来源：同上（2026-12-14 查）

判定口径：**MIT / Apache / CC0 / CC-BY** 可以拿结构改并打包（留署名）；**ARR** 只能原样装；**ND** 一律不能改；**NC** 一旦整合包涉及收费就不能用。

## 地形放大 mod（2026-12-14 查，Modrinth API）

| 项目 | 下载 | 1.21.1 | 加载器 | 许可 |
|---|---|---|---|---|
| Tectonic | 18,352,342 | ✅ | datapack / fabric / forge / neoforge / quilt | **MIT** |
| Terralith | 25,709,217 | ✅ | 同上 | Stardust Labs License |
| Continents | 1,424,995 | ✅ | 同上 | Stardust Labs License |

- 三个都同时提供 datapack 形态，也就是说可以纯数据方式塞进存档。**未确认**：Tectonic 到底是替换 vanilla 的 `minecraft:overworld` noise settings，还是新增一套自带 settings——替换的话所有维度会一起变雄伟，没法「这个副本雄伟、那个副本常规」。
  来源：Modrinth `/v2/project/{tectonic,terralith,continents}`（2026-12-14 查）
- **Tectonic 1.21.1 是全局替换**（2026-12-15 解包 `tectonic-datapack-3.0.25.zip`，Modrinth 项目 `lWDHr9jE`）：覆盖 `data/minecraft/worldgen/noise_settings/overworld.json` + 20 个 `data/minecraft/worldgen/density_function/*` + 3 个 `data/minecraft/worldgen/noise/*`，自带 `data/tectonic/` 下 99 个 density_function、43 个 noise；`noise` 块仍是 `min_y -64 / height 384`，不覆盖 `dimension_type`。也就是说装上去就是「所有引用 `minecraft:overworld` noise settings 的维度一起变」；想按副本分档得把它那套数据抄进自己的命名空间（MIT 许可），而且要连 density_function 一起搬。
  来源：Modrinth API + `unzip -l` / 读 json（2026-12-15）
- **原版 1.21.1 自带独立的 `minecraft:amplified` noise settings**：官方名 client jar 里有 `data/minecraft/worldgen/noise_settings/amplified.json`（109,430 字节），放大化 world preset 就是 `biome_source: multi_noise preset overworld` + `settings: minecraft:amplified`——群系源和普通世界同一套，只有密度函数不同。
  来源：解包 `mc-1.21.1-official-client.jar`（2026-12-15）
- 副本维度的噪声设置**写死在 `RaidDimensionFactory.createInternal`**：`noiseSettings.getHolderOrThrow(NoiseGeneratorSettings.OVERWORLD)`（群系源固定是 `multi_noise preset minecraft:overworld`）。按副本切地形档只需要把这一行改成按 `RaidSpec` 字段选 holder。
  来源：源码走查 `RaidDimensionFactory.java` 77–85 行（2026-12-15）
- **同赛道其它候选（2026-12-15 Modrinth/CurseForge 查）**：`FT's Geology`（1.21.1 NeoForge、无必需依赖，**GPL-3.0-or-later**，把世界高度抬到 960 并加火山/间歇泉，有 Terralith 适配）；`ReTerraForged: From the Ashes`（1.21.1 NeoForge，要求 NeoForge 21.1.201+，复原 TerraForged 的大陆/山脉/侵蚀，Modrinth 搜不到，只在 CurseForge 见到）。Tectonic 3.0.28-neoforge-21.1（1.21.1）有必需依赖 Lithostitched（MIT，Modrinth 项目 `XaDC71GB`）。
  来源：Modrinth API `/v2/project/fts-geology`、`/v2/version/n4iyW7aB`、`/v2/search` + CurseForge 项目页（2026-12-15）
- WDA 结构位置跟着群系和地形门槛走：第三方 seed map（minecraft-guides）作者实测说，换 Terralith 能对上（1,500 点 4 处不一致），**Tectonic 这种改群系/地形的对不上**——可作为「雄伟档上 WDA locate 命中率会变」的旁证，但不算本项目实测。
  来源：`minecraft-guides.com/tools/when-dungeons-arise-seed-map`（2026-12-15 抓）
- **FT's Geology 不是数据包式地形**（2026-12-15 解包 `fts-geology-0.9.10-neoforge-1.21.1.jar`）：jar 里没有任何 `worldgen/noise_settings` / `dimension_type` / world preset 文件，地形逻辑在 Java 类里（`com/jeladastudios/ftsgeology/worldgen/*`）；`META-INF/neoforge.mods.toml` 写 `license="MIT"`，Modrinth API 标 `GPL-3.0-or-later`，两处不一致。Tectonic 的 1.21.1 数据包形态（`noise_settings/overworld.json` + density_function 覆盖）才是能按副本挂的那种。
  来源：下载解包 + Modrinth API `/v2/project/fts-geology`（2026-12-15）

## dungeonmanager 调试残留（源码走查，2026-12-14）

- `ServerEvents.onPlayerJoin`（`mcpack-dev/dungeon-manager/src/.../ServerEvents.java`）挂 `PlayerLoggedInEvent`，每次玩家进世界：① 强切 `CREATIVE`；② 背包里没有 `raid_portal` 就塞 **5 个**；③ 沿视线前方 3 格 `setBlockAndUpdate` 摆一个副本终端方块。代码注释自标「测试期临时行为……TODO 分配前删掉，或者改成配置开关」。
  来源：源码走查（2026-12-14）
- 这就是「每次进游戏身上多 5 个副本终端」的直接原因；②③ 还会让出生点前的方块和创造模式跟着变。

## 运行时新建维度的坑（2026-12-14 实测 + 反编译确认）
- **直接往 `MinecraftServer.levels` 里 `put` 的维度不会被 tick**。`MinecraftServer.tickChildren` 遍历的是 `getWorldArray()` 返回的**缓存数组**，只有 `markWorldsDirty()`（NeoForge 打的 `@Deprecated` 方法，体内就是 `worldArrayMarker++`）会让缓存失效。不调用的话新维度从头到尾没 tick 过一帧。
  表现：维度里**生物完全不动**（`Entity.tickCount` 永远是 0）、**方块拆不掉**、**生物挨打只有第一下有反应**（无敌帧只在 tick 里递减，所以永不消失）。
  来源：反编译 `neoforge-21.1.268-client.jar` 的 `MinecraftServer.tickChildren` / `getWorldArray` / `markWorldsDirty`（2026-12-14）+ 游戏内实测：修前探针连续 8 次输出 `cow#7 tick=0`，修后用户确认「解决了」。
- 排查时好用的两个判据（都对也不代表维度在 tick）：`ServerLevel.isPositionEntityTicking(pos)` 和 `shouldTickBlocksAt(chunkLong)` 为 true 只说明 `DistanceManager` 有票据，跟 level 有没有被 tick 是两件事。
- **新区块生成极慢**：运行时新建维度后第一次 `level.getChunk(0,0)` 实测 **19.4 秒（无 Distant Horizons）/ 33.4 秒（有 DH）**，直接把服务器顶到「Can't keep up! Running ~21s or 421 ticks behind」。耗时不在方块放置（600 个方块用 `UPDATE_CLIENTS` 建完 < 1s），在区块生成本身；测试实例装了 DungeonsArise 等 27 个 mod。
  - 来源：`dungeon-manager` 日志 `extraction pod built ... (chunk N ms, blocks N ms)`（2026-12-14 实测）

- **准备期搭的撤离舱会被地形盖回去，而且旧判定查不出来**（2026-12-14 实测）：日志里 `pod built ... spawn (-2260.5, 83.0, 818.5)`、自检 `smooth_stone`，但 6 秒后传送前再查同一个坐标是 `Block{minecraft:oak_leaves}`。原因同 D-035：准备期维度里没玩家、区块被卸载，地形重新生成时结构自带的树长回舱体位置。旧代码只在 `foot.isAir()` 时补搭，树叶不是空气所以放过 → 玩家落进树叶里，一个舱体都看不到。
  修法：① 判定改成 `!RaidPod.isPodMaterial(foot)`（不是我自己的方块就重搭）；② 搭完舱立刻 `ServerLevel.setChunkForced(x>>4, z>>4, true)`，传送后再放开，让准备期区块不被卸载。
  来源：`logs/latest.log` 20:06:31–20:06:37 三段日志 + 修复（2026-12-14）

## WDA 2.1.68 每个结构的箱子与产出（2026-12-14 解包实测）

方法：解 `DungeonsArise-1.21.1-2.1.68-release.jar`，解析 `data/dungeons_arise/structure/**/*.nbt`（自带 NBT reader）统计方块实体里的 `LootTable` 与 `mob_spawner` 的 `SpawnData`，再按 `loot_table/chests/<结构>/*.json` 的 `pools[].entries[].weight` 算单箱期望。脚本 `mcpack-dev/wda-content/scan_wda.py` / `scan_loot2.py`，结果 `wda_scan.json` / `wda_loot.json` / `wda_perchest.json`。

口径：**池箱数 = 模板池总和，是上界**，一局 jigsaw 只用其中一部分，单局实际数量未实测（可能差 2 倍以上）。

| 结构 | 模板数 | 池箱数 | 单箱期望件数 | 刷怪笼 | 每箱期望最高的货（个/箱） |
|---|---|---|---|---|---|
| monastery | 20 | 6 | 9.8 | 无 | 蜂蜜块 1.03 / 青金石 0.65 / 铁锭 0.35 |
| undead_pirate_ship | 7 | 28 | 19.3 | 骷髅×2、海豚 | 火药 3.77 / 铁锭 2.00 / 金锭 1.14 / 钻石 0.79 |
| illager_corsair | 5 | 15 | 9.7 | 卫道士 | 火药 1.35 / 铁锭 1.08 |
| wishing_well | 7 | **0** | — | 无 | 无（只有 5 个 area_effect_cloud） |
| illager_campsite | 21 | 9 | 28.6 | 无 | 羊毛 4.40 / 胡萝卜 1.39 / 铁锭 0.67 |
| bandit_village | 33 | 28 | 42.6 | 疣猪兽 | 铁锭 6.70 / 金锭 3.58 |
| shiraz_palace | 42 | 122 | 33.0 | 骷髅、卫道士、尸壳、牛、凋灵骷髅、洞穴蜘蛛 | 铁锭 5.35 / 金锭 5.17 / 钻石 3.67 / 绿宝石 1.83 |
| bandit_towers | 26 | 93 | 41.6 | 烟花、卫道士、骷髅 | 铁锭 7.43 / 金锭 3.59 / 钻石 0.20 |
| thornborn_towers | 34 | 25 | 22.6 | 骷髅、幻翼、女巫 | 铁锭 4.81 / 青金石 1.91 / 绿宝石 1.53 / 经验瓶 0.90 |
| foundry | 47 | 13 | 18.6 | 烈焰人、岩浆怪、猪灵蛮兵、凋灵骷髅、疣猪兽、幻翼 | 金矿 6.78 / 钻石 4.20 / 下界合金碎片 0.96 |
| mining_complex | 61 | 191 | 5.9 | 骷髅×6、卫道士 | 铁锭 0.37 / 钻石 0.23（单箱最薄） |
| plague_asylum | 33 | 26 | 27.8 | 唤魔者尖牙、骷髅、凋灵骷髅、女巫、尸壳 | 铁锭 7.60 / 金锭 2.64 / 金胡萝卜 0.85 |
| mechanical_nest | 160 | 90 | 28.9 | 药水、骷髅、僵尸、凋灵骷髅、劫掠兽 | 金锭 5.51 / 铁锭 4.91 / 钻石 3.43 / 金苹果 1.84 |
| keep_kayra | 10 | 84 | 30.2 | 骷髅、凋灵骷髅、史莱姆 | 金锭 8.72 / 铁锭 4.72 / 绿宝石 4.08 / 钻石 3.50 |
| kisegi_sanctuary | 23 | 138 | 11.5 | **试炼刷怪笼×12**（骷髅5/凋灵骷髅4/蜘蛛2/洞穴蜘蛛1；见下） | 金锭 1.32 / 经验瓶 1.15 / 绿宝石 1.02 |
| illager_fort | 21 | 46 | 18.6 | 洞穴蜘蛛 | 铁锭 3.12 / 经验瓶 1.89 / 烟花 1.29 |
| bathhouse | 20 | 91 | 13.2 | 尸壳、骷髅、青蛙 | 胡萝卜 1.66 / 甜菜根 1.50 / 苹果 1.50 |

三个零战利品结构（都是小体量，按体量分档会被当成小档副本）：`wishing_well`（0 箱 0 怪）、`coliseum`（0 箱，1 幻翼刷怪笼 + 1 骷髅实体——MC百科说是「骑幻翼的带甲骷髅」刷怪笼，周围还生成带甲骷髅，击杀有绿宝石/钻石掉落，不是纯空壳）、`illager_castle`（0 箱 0 怪 0 笼，**没有 `worldgen/structure/illager_castle.json`，2.1.68 里根本刷不出来**，只剩模板和 template_pool 了）。
`monastery` 只有 1 铁傀儡 + 1 村民、`illager_campsite` 只有 4 个巡卫实体（无刷怪笼）——「打」的环节是空的。`kisegi_sanctuary` 138 箱不是空的：它有 12 个**试炼刷怪笼**（`trial_spawner`，原先只数 `mob_spawner` 漏了它，2026-12-14 用户指出后补）。
⚠️ 上面统计的「刷怪笼」只数了 `minecraft:mob_spawner`，**漏了 `minecraft:trial_spawner`**：全 mod 只有 `kisegi_sanctuary`（12 个）有；`infested_temple` 有 5 个（不在池）。kisegi 的 12 个试炼笼：骷髅 5 处（`total_mobs` 合计 39 只/单次激活）、凋灵骷髅 4 处（17）、蜘蛛 2 处（8）、洞穴蜘蛛 1 处（16），normal/ominous_config 各带 `loot_tables_to_eject`（`dungeons_arise:spawners/kisegi_sanctuary/*`）。击杀计数按实体 id 走，试炼笼刷的怪跟普通笼一样算。
刷怪笼里有非生物用例：`bandit_village` / `bandit_towers` 的 `minecraft:firework_rocket`、`plague_asylum` 的 `evoker_fangs`、`mechanical_nest` 的 `potion`，是机关不是怪。
来源：实测（解包 jar + 解析 922 个模板 nbt + 205 张 loot 表）（2026-12-14）

### 群系门槛：末地专属 / 空 tag（2026-12-15 解包实测）

副本维度用的是主世界 multi-noise 群系源（`NoiseGeneratorSettings.OVERWORLD`），结构只有在 `tags/worldgen/biome/has_structure/<name>_biomes` 与主世界群系有交集时才可能 locate 到。反例：
- `aviary`（幻梦塔楼）的 tag 只有 `minecraft:end_midlands` / `minecraft:end_highlands` → **末地专属**，主世界群系维度里永远找不到（实测日志 `locate dungeons_arise:aviary -> not found (0 ms)`，pod 退回 (0,0)）。
- `mining_system` 的 `biomes` tag 是空 `values` → 任何维度都不生成。
- 其余 38 个结构的 biome tag 都含主世界群系（`heavenly_*` 是 y=200 悬空结构，另见 D-032）。

### 敌对刷怪笼的量化（同一次解包，2026-12-14）

按 `SpawnCount / ((MinSpawnDelay+MaxSpawnDelay)/2) × 36000` 算 30 分钟单笼理论上限，再乘 0.3 当「玩家实际能杀到的」。只数敌对生物，`firework_rocket` / `potion` / `evoker_fangs` / `dolphin` / `cow` 这些非敌对或机关笼已排除。

| 结构 | 敌对笼 | 30min 理论上限 | ×0.3 | 组成 |
|---|---|---|---|---|
| shiraz_palace | 13 | 4104 | 1231 | 骷髅3/尸壳4/凋灵骷髅3/卫道士1/洞穴蜘蛛2 |
| bandit_towers | 7 | 1698 | 509 | 骷髅6/卫道士1 |
| thornborn_towers | 7 | 2016 | 605 | 骷髅5/幻翼1/女巫1 |
| foundry | 8 | 2392 | 718 | 烈焰人/岩浆怪2/猪灵蛮兵/凋灵骷髅2/疣猪兽/幻翼 |
| mining_complex | 7 | 1504 | 451 | 骷髅6/卫道士1 |
| plague_asylum | 5 | 3072 | 922 | 骷髅2/凋灵骷髅/女巫/尸壳 |
| mechanical_nest | 6 | 2325 | 697 | 骷髅3/僵尸/凋灵骷髅/劫掠兽 |
| bandit_village | 2 | 576 | 173 | 疣猪兽2 |
| undead_pirate_ship | 2 | 576 | 173 | 骷髅2 |
| illager_corsair | 1 | 288 | 86 | 卫道士1 |
| keep_kayra | 9 | 1059 | 318 | 骷髅7/凋灵骷髅/史莱姆 |
| illager_fort | 4 | 1152 | 346 | 洞穴蜘蛛4 |
| bathhouse | 2 | 528 | 158 | 尸壳/骷髅 |
| monastery / illager_campsite | 0 | — | — | 无刷怪笼（kisegi_sanctuary 另有 12 个试炼刷怪笼，单列在上面） |

机关笼的真实参数（不是怪，别算进击杀）：`plague_asylum` 的 `evoker_fangs`（SpawnCount 10 / delay 1–10 tick / range 3）、`mechanical_nest` 6 个 `potion`（count 3 / delay 10–20 / range 4）、`bandit_village` 和 `bandit_towers` 的 `firework_rocket`（count 3 / delay 24000 / range 16）。
来源：实测（同上解包）（2026-12-14）

### ⚠️ 上表的「敌对笼数」低估了：多数副本的怪是 jigsaw 动态放的（2026-12-14 修正）

模板池里固定的刷怪笼只是**池子里的候选**，实际数量由 jigsaw 连接点决定。`illager_corsair` 是最好的例子：模板池里只有 1 个 `vindicator_spawner` 模板，但船体两半上共有 **14 个**指向 `aquatic/illager_corsair/illager_corsair_spawners` 的连接点（part_0：`ranged_pillager` ×7 + `vindicator` ×1 + `evoker` ×1；part_1：`ranged_pillager` ×5）。那个 pool 里三个元素等权重（`evoker_0` / `vindicator_spawner_0` / `pillager_0`）。

**实测（2026-12-14，用户进本数过）**：一局里 **12 个掠夺者 + 1 个唤魔者 + 1 个卫道士刷怪笼**，14 个位全被填满。
→ 说明实际选择**不是等概率三选一**：按等概率算，12/14 全是掠夺者的概率只有 7.6e-5。掠夺者占了绝对多数（推测是 `evoker_0` / `vindicator_spawner_0` 这两个模板放置失败后回退到 pillager，具体机制没查）。
来源：实测（解析 `illager_corsair_part_0/1.nbt` 的 jigsaw `pool` 字段 + `template_pool/aquatic/illager_corsair/*.json` + 用户游戏内点数）（2026-12-14）

教训：要算「这个副本单局有多少怪」，不能数模板池里的刷怪笼，得数 **jigsaw 连接点的 `pool` 指向**；而且**不能假设 pool 里等权重就等于等概率**——放置成功率会大幅倾斜结果，只有实测才算数。


### 顺带发现的计价基线问题（待复核，未见结论）

`mcpack-dev/price-baseline/prices.json` 里 `gold_nugget = 945`、`golden_carrot = 7566`、`glistering_melon_slice = 7563`，而 `gold_ingot = 150`——金粒按 1/9 应该是 17 左右，金胡萝卜（8 金粒 + 胡萝卜）不该到 7566。说明配方推导在这条链上有环或方向错，凡涉及金粒的成品价全部被抬高（金胡萝卜在 WDA 的 supply 表里权重不低，会污染按价值排序的结论）。
来源：读 `prices.json` / `anchors.json`（2026-12-14），根因未定位

### 界面文案规范：现成的「别解释」权威口径（2026-12-14 查）

用户问「AI 写的界面文案总爱加解释、画蛇添足，有没有规范可依」。三类可直接用，都是老规范，本来就在禁这件事：

- **Microsoft《User Interface Text》**（Win32 UX Guide）：原话「be explicit wherever necessary, but don't be redundant and **don't explain the obvious**」；「Avoid over-communication… **What doesn't add subtracts**」；静态文字按倒金字塔写，细节丢 Help 链接而不是塞在界面上。Visual Studio 的 UX 指南同一句：「Don't explain the obvious. Unless it is absolutely needed, do not include instructional text.」
- **GOV.UK《Writing for user interfaces》**：「there's usually no need to say 'This is the total cost'. Just say 'Total cost'」；错误提示不说「You have entered the wrong password」，说「Wrong password」。
- **NN/g**：命令文案 2–4 个词，「avoid overexplaining commands」；microcopy 定义是少于 3 句。

专治「AI 味」的那份是 **Wikipedia《Signs of AI writing》**（WP:AISIGNS，有中文版《Wikipedia:AI生成文的特徵》），但它是**症状清单不是规范**，页面自己写明「descriptive, not prescriptive」，并警告「别只把这些符号当问题去改，那样只会让检测更难」。跟界面文案对得上的症状：三段式排比、过度加粗、破折号补充说明、「这不只是 X，而是 Y」、把「为什么这很重要」硬塞进正文、聊天式寒暄（「希望这有帮助」「如需更多细节请告诉我」）漏进成品。

- 来源：learn.microsoft.com/en-us/windows/win32/uxguide/text-ui ｜ gov.uk/service-manual/design/writing-for-user-interfaces ｜ nngroup.com/articles/ui-copy ｜ en.wikipedia.org/wiki/Wikipedia:AISIGNS（2026-12-14 查）

## 实体掉率（2026-12-14 实测）

- **WDA 2.1.68 静态实体不丢手里的主手武器**（`illager_campsite` 实测）：9 个 campsite 模板里 3 个静态实体的 NBT 全部 `HandDropChances[主手] = 0.0`——2 个掠夺者的弩（含 1 把多重射击 I + 快速装填 II）和 1 个卫道士的铁斧，击杀后**永不掉落**。弩在 campsite 里的唯一来源是箱子（0.056/箱）。
  来源：实测（解包 WDA jar，解析 `data/dungeons_arise/structure/illager_campsite/*.nbt` 实体 NBT 的 `HandItems` / `HandDropChances`）（2026-12-14）
- **1.21.1 原版掠夺者 100% 主手持弩**（`Pillager.populateDefaultEquipmentSlots` 无条件 `setItemSlot(MAINHAND, CROSSBOW)`）；其死亡 loot 表 `entities/pillager.json` 只有灾厄瓶一条（队长），**没有弩条目**；主手物品掉率 = `Mob.handDropChances` 默认 **8.5%**（主/副手各 0.085）。「掠夺者 45% 掉弩」在 1.21.1 不成立（旧版本数值，1.21.1 已改走装备掉率路径）。
  来源：实测（反编译 1.21.1 官方名 client jar 的 `Pillager` / `Mob` + client jar 内原版 loot 表）（2026-12-14）

## 存储类 mod 候选（2026-12-15 查）

用户 2026-12-15 提「存储仓库需要一个 mod 了」。查询口径 Modrinth API `/v2/project/{slug}/version?game_versions=["1.21.1"]&loaders=["neoforge"]`：

| mod | slug | 最新 1.21.1-neoforge | 日期 | 许可 | 下载 | 依赖 |
|---|---|---|---|---|---|---|
| Storage Drawers | storagedrawers | 1.21.1-13.11.4 | 2025-09-14 | MIT | 4,521,468 | 无 |
| Functional Storage | functional-storage | 1.21-1.5.7 | 2026-06-01 | MIT | 1,213,352 | 必选 Titanium（MIT） |
| Tom's Simple Storage | toms-storage | 1.21-2.4.2 | 2026-08-30 | MIT | 21,950,492 | 无必选（5 个都是 optional） |
| Simple Storage Network | simple-storage-network | 1.21.1-1.13.2 | 2026-08-23 | ARR | 500,300 | 无 |
| Refined Storage | refined-storage | 2.0.9 | 2026-06-07 | MIT | 3,280,955 | 无 |
| Iron Chests | iron-chests | 1.21.1 neoForge 无版本（0 个） | — | GPL-3.0 | 2,962,963 | — |

- Storage Drawers 最新 jar：`StorageDrawers-neoforge-1.21.1-13.11.4.jar`（1,131,420 字节，sha1 `b8e11e3d1fd63fd1a0d9277ec3f966c7e5cff385`）；Functional Storage：`functionalstorage-1.21.1-1.5.7.jar`（776,635，sha1 `19ed7ed8edfddf26c5fc29fe66084b2c3b313981`）；Tom's：`toms_storage-1.21-2.4.2.jar`（856,803，sha1 `592af3bc4768c804c4929af16961ca2a1a916942`）。
- 状态：Tom's Simple Storage 已按 D-054 撤下（2026-12-15 用户「换掉吧」，jar 已从 `mods/` 删、staging 留副本），换成 Refined Storage 2.0.9。D-029 已排除 Sophisticated Backpacks，同系列 Sophisticated Storage 未查未装。

- **Refined Storage 2.0.9 细查（2026-12-15）**：jar `refinedstorage-neoforge-2.0.9.jar`（4,360,871 字节，sha1 `59d8e734ccb6eaab4cdf04093c55872af7a3e23a`，下到 `mcpack-dev/storage-staging/`，zip 完整）；`neoforge.mods.toml` 要求 neoforge ≥21.1.181（实例 21.1.268 满足）、无必需依赖、许可 MIT。**默认要电**：`ConfigImpl` 字节码里 `requireEnergy` 的 `define("requireEnergy", true)`，网络要 FE + Controller；jar 内没有任何发电机（block 列表只有 Controller/Cable/Disk Drive/Grid/Importer/Exporter/Autocrafter 等），包内也没有发电 mod。`config/refinedstorage-common.toml` 里 `requireEnergy` 设 false 即可免电（tooltip：「If false, networks do not need a Controller to function」），这条是配置行为、未实测。

## 灾变替代 / 副本内容源候选（2026-12-15 查）

用户 2026-12-15 问「除了灾变还有没有别的 mod 能做副本」。口径：Modrinth API `/v2/project/{slug}/version?game_versions=["1.21.1"]&loaders=["neoforge"]`。

| mod | slug | 最新 1.21.1-neoforge | 日期 | 许可 | 下载 | 必选依赖 | 形态 |
|---|---|---|---|---|---|---|---|
| Bosses of Mass Destruction Forge | bosses-of-mass-destruction-forge | 1.3.3 | 2026-07-17 | LGPL-3.0 | 4,901,139 | GeckoLib / Cloth Config / CERBON's API | 4 boss + 4 个 jigsaw 结构（2.0MB） |
| Bosses'Rise | bossesrise | 2.1.2 | 2026-05-21 | ARR | 2,764,748 | GeckoLib | 5 个魂类 boss，项目页称各自有手搭竞技场结构（23.9MB） |
| Mowzie's Mobs | mowzies-mobs | 1.8.2 | 2026-03-15 | 自定义许可 | 9,142,265 | GeckoLib | 项目页称 Wroughtnaut/Frostmaw/Barako 在 worldgen 时以结构生成（36MB） |
| The Graveyard | the-graveyard-fabric | 4.0.1 | 2026-10-27 | GPL-3.0 | 5,754,450 | GeckoLib + VillagersTradingPlus | 墓地/墓穴/被占村庄 + 1 boss（Corrupted Champion）（11MB） |
| Deadly Deadly Dungeon | deadly-deadly-dungeon | 1.0.4 | 2024-09-18 | 自定义（Limited Rights Granted） | 105,975 | 无 | 9 个随机地牢（平原/沙漠/冰原的主+小 + 三座塔），双层随机房间、钥匙分层、越往下越难；项目页说 major 地牢只在实验版 datapack 里（9.9MB） |
| The Lost Castle | the-lost-castle | 2.1.0 | 2026-05-09 | LGPL-3.0 | 6,178,252 | 无 | 大城堡结构、无 boss（0.55MB） |
| IDAS | idas | 1.14.0 | 2026-11-25 | ARR | 1,331,671 | 项目页要求 Integrated API + Create + Quark + Supplementaries | 重依赖，不优先（14.5MB） |
| Dungeons and Taverns | dungeons-and-taverns | v4.4.4+mod | 2024-09-29 | ARR | 22,734,712 | 无 | 纯结构包、无 boss（1.21.1 的 mod 构建是 2024 年老版） |

- **BOMD 1.3.3 jar 拆包实测**：4 个 jigsaw 结构 + 各自 structure_set、3 张箱子表（gauntlet/lich_tower/obsidilith）+ 2 张实体表；biome tag：`lich_tower` = `#collections/cold`（snowy_taiga/snowy_plains/ice_spikes/frozen_ocean 等原版寒冷群系）、`void_blossom` = is_ocean/is_river/is_beach/is_mountain/is_hill/is_taiga/is_jungle/is_forest/stony_shore/mushroom（主世界广谱）、`gauntlet_arena` = `#is_nether`、`obsidilith_arena` = `#collections/in_end`。我们副本维度群系源固定原版 multi_noise overworld 预设 → 只有 `lich_tower` 和 `void_blossom` 能生成，下界/末地那俩不能用（同 aviary 的坑）。`gauntlet_arena` start_height absolute 15、`obsidilith_arena` 90、`lich_tower` project_start_to_heightmap WORLD_SURFACE_WG。
  来源：拆 `BOMD-NeoForge-1.21-1.3.3.jar` 的 `data/bosses_of_mass_destruction/worldgen/structure/*.json` + `tags/worldgen/biome/**`（2026-12-15）
- **The Lost Castle 2.1.0 jar 拆包实测**：`tlc:lost_castle` jigsaw（size 30、max_distance 128、project_start_to_heightmap WORLD_SURFACE_WG），biome tag 全是原版主世界群系（taiga/plains/sunflower_plains/snowy_taiga/snowy_plains/old_growth_*/meadow/#is_forest），8 张箱子表（biblio/dungeon/food/hided/house/lab/throne/treasure），jar 里无 entity_type 数据、无 boss。
  来源：拆 `tlc-neoforge-1.21.1-2.1.0.jar`（2026-12-15）
- **未拆包核**（只有 API/项目页口径）：Bosses'Rise / The Graveyard / Deadly Deadly Dungeon / Mowzie's Mobs 的结构数量、群系门槛、boss 数值全没核。ARR 与自定义许可的按 D-028 只能原样装。
- **自带群系/整维度、不适配一次性副本的**：Aquamirae（7.2.13，1.21.1-neoforge，11,453,816 下载，自有冰海群系 + 沉船坟场）、The Aether（1.21.1-1.5.10，2025-09-28，10,799,548，自家维度 + 3 个地牢）、Born in Chaos（1.7.6，2026-06-17，2,031,399，怪 + 结构）。Aquamirae 的自有群系在 multi_noise overworld 预设维度里出不出现没验。
  来源：Modrinth API `/v2/project/{aquamirae,aether,borninchaos}` + 项目页（2026-12-15）

### 第二轮候选：撑维度的 / 机制恐怖 boss（2026-12-15 用户要「撑起一个维度玩法，哪怕一个机制恐怖 boss」）

用户筛选口径（2026-12-15）：Bosses of Mass Destruction / Bosses'Rise / The Lost Castle 可用；**Moog's Voyager 太小没难度**；**Deadly Deadly Dungeon 不行**（评论区：「富的就离谱，矿块成组成组的出，附魔金跟大白菜似的；怪都只有数值没没啥限制，卡点方块就磨过去了；服里的人一直刷资源直接溢出」）。

**整维度 / 大玩法类**

| mod | slug/来源 | 最新 1.21.1-neoforge | 日期 | 许可 | 下载 | 依赖 | 形态 |
|---|---|---|---|---|---|---|---|
| Twilight Forest | 官网 twilightforest.org / CurseForge（不在 Modrinth） | 4.8.3345（CurseForge 文件 `twilightforest-1.21.1-4.8.3260-universal.jar` 2025-12-24） | 2026-03-22 | 未声明部分默认 ARR（GitHub TeamTwilight）+ 部分代码开源 → 按 ARR 原样装 | — | 无 | 整维度 + 巫妖等 boss 进度链 |
| Deeper and Darker | deeperdarker | 1.4.1-neoforge-1.21.1 | 2026-06-05 | AGPL-3.0 | 16,734,622 | 无 | 新维度 Otherside、8 个 sculk 群系、远古神殿（守卫者之家）；项目页称 2.0.0 系列加了 3 个程序生成结构 + 更强 boss——1.21.1 的 1.4.1 含不含没核（3.9MB） |
| The Undergarden | the-undergarden | 0.9.7 | 2026-12-15 | ARR | 3,168,480 | 无 | 基岩下整维度、10+ 生物（45.3MB） |
| The Afterdark | the-afterdark | 1.1.0 | 2026-08-13 | LGPL-3.0 | 284,995 | 无 | 384 格高黑暗维度，资源按群系/地牢分锁（0.4MB） |
| Goety - The Dark Arts | goety | 3.2.3 | 2026-11-17 | MIT | 7,355,401 | Patchouli + Curios API（Curios 实例已装） | 黑暗法术 + 怪 + 结构 + boss（98.7MB，1.21.1 有 18 个版本） |
| Ice and Fire CE | CurseForge `iceandfire-ce`（IAFEnvoy，非官方 fork） | `IceAndFireCE-2.2.1-1.21.1-neoforge.jar` | 2026-11 更新页 | 未核 | 1190 万（项目总计） | 未核 | 官方冰火 1.21.1 无版，CE 补位（龙 + 巢穴） |
| Dungeons Content | dungeons-content | 1.19 | 2025-11-11 | ARR | 149,894 | 无 | MC 地下城内容移植（群系/结构/装备），开发中，1.21.1 只有 2 个版本 |

**机制恐怖 boss / stalker 类（实体型，不是建筑型）**

| mod | slug | 最新 1.21.1-neoforge | 日期 | 许可 | 下载 | 依赖 | 机制（项目页口径） |
|---|---|---|---|---|---|---|---|
| ArPhEx | arphex | 6.0.5c（1.21.1 有 20 个版本） | 2026-12-13 | MIT | 2,102,796 | GeckoLib | 节肢恐惧 + horror bosses + stalkers，明说可放进任意整合包、高度可配（16.8MB） |
| The Obsessed | obsessed | 1.5.2g（20 个 1.21.1 版本） | 2026-09-18 | MIT | 1,323,282 | GeckoLib | 单个模块化心理恐怖 arachnid stalker（3.5MB） |
| The Boiled One: Reimagined | the-boiled-one-reimagined | 1.0.12 | 2026-09-22 | ARR | 670,728 | GeckoLib | 跟踪、看床（贴到床边醒你 + 麻痹）、可配置袭击/惊吓/消失（4.9MB） |
| Hollow Steve | hollowsteve | 4.1.0 | 2026-10-14 | ARR | 70,475 | GeckoLib | 5 阶段 10 场遭遇（Stalker/Intruder/Hunter/Predator/Final），赢 10 次终结（2.1MB） |
| Mebahel's Creatures - Draugr Invasion | mebahels-creatures-draugr | 3.0.27-neoforge-1.21.1 | 2026-12-07 | ARR | 91,974 | GeckoLib + Mebahel's API + Mebahel's Elder Scrolls Core | 北欧地牢 + 谜题/暗门 + 3 场 boss + 入侵（8.7MB） |

- **1.21.1 NeoForge 无构建、排除**：Twilight Forest Unofficial（0）、Cracker's Wither Storm（0）、Scape and Run: Parasites（0）、The Man From The Fog（0）、Cave Dweller Evolved（0）、From The Fog（0）、Old Mutant More（0）、Terramity（0）、Alex's Caves（0）、Bosses of Mass Destruction 原 Fabric 项目（0）。
  来源：Modrinth API `/v2/project/{...}/version?game_versions=["1.21.1"]&loaders=["neoforge"]`（2026-12-15）
- 以上第二轮候选**全部没拆包**（结构数量/群系门槛/数值/boss 掉落未知）；维度类 mod 的维度能不能被 `RaidDimensionFactory` 用（群系源固定 multi_noise overworld 预设）也没验。

### 第三轮：Deeper and Darker / ArPhEx 拆包实测（2026-12-15）

用户 2026-12-15：Deeper and Darker 的远古寺庙也许可以用、ArPhEx 貌似也可以；**群系不限定主世界**（副本维度群系源可以换）。

- **Deeper and Darker 1.4.1-neoforge-1.21.1 jar 拆包**：1.21.1 构建里**只有 1 个结构** `ancient_temple`（jigsaw，size 7，start_pool `deeperdarker:ancient_temple/basement`，step `underground_structures`，`terrain_adaptation: beard_box`，start_height uniform `above_bottom` 18–28）；structure_set `ancient_temples` random_spread spacing 28 / separation 8；biome tag `#deeperdarker:has_structure/ancient_temple` = 只有 `deeperdarker:deeplands`。**这个群系只存在于 Otherside 维度**：`data/deeperdarker/dimension/otherside.json` = noise generator + multi_noise（deeplands / echoing_forest / blooming_caverns / overcast_columns 四个自有群系）+ settings `deeperdarker:otherside`；`dimension_type/otherside` = min_y 0 / height 128 / has_ceiling true / has_skylight false / fixed_time 18000 / ambient_light 0.05。箱子表 5 张（`ancient_temple_{apex,basement,fountain,secret,storage}`）+ `crystallized_amber`；boss 实体 `deeperdarker:stalker`（有 spawn egg、物品 `temple_gloomsherd`、成就 `find_ancient_temple`）；另有 `ancient_vase`（打碎惹 ancient lurker，项目页口径）、`anger_pot/fear_pot/sorrow_pot` 这些实体。项目页说的「2.0.0 三个程序生成结构 + 更强 boss」**不在 1.4.1 里**。
  来源：拆 `deeperdarker-neoforge-1.21.1-1.4.1.jar`（3,906,057 字节）（2026-12-15）
- **ArPhEx 6.0.5c jar 拆包**：**自带两个维度** — `the_crawling`（noise + multi_noise，5 个自有群系 webbed_wasteland / crawling_canopy / tormented_tunnels / decadent_desert / cryptic_complex；dimension_type min_y 0 / height 320 / fixed_time 9000 / 无天光 / ambient 0 / ultrawarm true）和 `the_webrooms`（multi_noise 只有 `minecraft:small_end_islands`，自定义 noise settings，default_block = `minecraft:cave_air`）。**8 个 jigsaw 结构**：`layer_one_dungeon`（biome `arphex:crawling_canopy`）、`layer_two_dungeon`（`arphex:cryptic_complex`）、`layer_three_dungeon`（`arphex:decadent_desert`）三个只吃自有群系；`crawling_castle`（`#minecraft:is_overworld`，step `strongholds`，terrain_adaptation `bury`，spacing 200 / separation 149，极稀有）；`spider_cave`（一大串原版主世界群系，spacing 40 / separation 29）；`altar_spawn`（dark_forest，spacing 30）；`ant_hill`（三种 taiga，spacing 8）；`termite_hill`（taiga/old_growth_spruce_taiga/savanna，spacing 50）。**箱子 loot 表只有 2 张**（`arphex_dungeon_basic`、`arphex_dungeon_spider_cave_loot`，全 mod 112 张表里其余都是实体/方块），搜打撤要的箱子密度存疑。boss 实体二十来个（`arthropleura_abomination`、`diabolos_decimator`、`hornet_harbinger`、`mantis_mutilator`、`centipede_evictor`、`dragonfly_dreadnought`、`beetle_bulwark`、`locust_landscourge`、`millipede_marauder`、`scorpion_striker/impaler`、`blood_worm`、`long_legs` 等），每个都有 spawn egg；配置项存在 `arphex.configuration.bossnaturalspawning` / `bossrarity` / `bossinclusion` / `bosseasy-mode` / `bossesrequireweather?` / `non-bossglobalspawnrates(biome-specific)` → 可关自然刷、由我们点名召。
  来源：拆 `ArPhEx-6.0.5c-neoforge-1.21.1.jar`（16,797,322 字节）（2026-12-15）
- **实现含义（群系不限定主世界）**：`RaidDimensionFactory.createInternal` 现在把 noise settings 写死 `NoiseGeneratorSettings.OVERWORLD`、群系源固定 `multi_noise` overworld 预设（facts「地形放大 mod」段）→ 要用远古寺庙 / ArPhEx 三层地牢 / BOMD 的下界末地两个结构，需要给 `RaidSpec` 加**维度模板**（dimension_type + noise_settings + biome_source，前两个按 registry key 取，biome_source 从 mod 自带的 dimension json 里解析），每个副本各选一个模板。
- **这批候选的内容细目（lang/advancement/loot 拆包，2026-12-17）**：
  - **ArPhEx**（1652 条 lang）：156 实体（大量投射物/召唤物）、318 物品、108 条成就。boss：Arthropleura Abomination、Diabolos Decimator、Hornet Harbinger、Mantis Mutilator、Centipede Evictor、Spider Matriarch、Beetle Bulwark、Termite Tunneler Queen、Dragonfly Dreadnought、Long Legs、Scorpion Striker/Impaler、隐藏 TORMENTOR（杀两次拿召唤物，Tormentor level 100 成就）；装备阶 Chitin（Tier 1–3）→ Infernal → Umbral/Spectral → 毕业武器（§c§l 档：Abyss Ascendant、Tormented Wrath、Singularity Scythe、Core of Eternal Suffering）；能力道具：Warp Staff、Ethereal Staff（穿墙+回原点）、Ascendant Staff（悬浮）、Chaos Gauntlet（让怪互打）、web sling 抓钩、Genesis Rifle、Hypnotic Hellblaster、Vortex Devastator、tamed 巨型蝴蝶/蜘蛛可骑；成就链 Crawling Compass → layer 2/3 dungeon → 三维恶魔 boss → Tormentor 100 → ArPhEx Master；无图鉴书。
  - **Deeper and Darker**：11 实体（Stalker 是 boss；Sculk Centipede/Leech/Snapper/Shriek Worm/Sludge、Angler Fish、Anger/Fear/Sorrow Pot）；91 物品：Resonarium 全家（斧镐锄铲/护甲四件）、Warden Armor（要 warden_upgrade_smithing_template，只在 ancient_temple_secret 箱）、Sculk Transmitter（16 色远程存储）、Sonorous Staff、Ancient Compass、Heart of the Deep、Gloomsherd 四形态、crystallized_amber；5 张 temple 箱表给钻石剑/钻甲/铁装备/echo_shard/经验瓶；22 条成就（Below the Bedrock → Otherside → 找 temple → 杀 Stalker → Warden heart）。
  - **BOMD**：4 boss = Nether Gauntlet（掉 blazing_eye）/ Obsidilith（obsidian_heart + end_city_treasure）/ Night Lich（ancient_anima + 钻石 + 书 ×5）/ Void Blossom（void_thorn + crystal_fruit）；8 条成就全是「击败 XX」；道具：Charged Ender Pearl（传送后给 resistance）、Brimstone Nectar（+30% 爆炸）、Earthdive Spear；无故事文本。
  - **The Graveyard**（504 条 lang）：22 个结构（小/中/大墓地、沙漠/沼泽墓地、crypt、great crypt、lich_prison 312KB nbt 最大、haunted_house、5 种 overrun_*_village、altar、giant_mushroom、memorial_tree、dead_tree、ruins…，共 217 个 nbt）；43 实体（Ghoul、Reaper、Revenant、Nightmare、Wraith、Corrupted Pillager/Vindicator/Evoker/Champion、Ghouling、Nameless Hanged、Cursed Skull、Corrupted Skeleton Creeper、Raven/Magpie/Crow）；45 物品：Bone Dagger、Vial of Blood、11 种木 Coffin、Sarcophagus、Staff of Zatraq'gul 等 5 根骨杖（有专属台词，lich 掉 5 根 bone_staff）、Corruption、Dark Iron Ingot、Chronicle 书页（`loot_table` pool0 里 pages_world → 故事碎片）；22 张箱表（crypt/great_crypt/large_graveyard…）给暗铁锭、钻石甲、经验瓶、附魔金苹果；98 条成就（Disturbing the Dead I/II、Invitation to the Tea Party、Corrupting the Paradise…）。
  - **The Lost Castle**：1 个 jigsaw 大城堡（size 30），8 张箱表（biblio/dungeon/food/hided/house/lab/throne/treasure，rolls 4–10，给铁/链甲/钻石剑/附魔金苹果），无实体/无 boss/无成就/无故事。

### 第四轮：条件放宽后的大素材池（2026-12-15 用户提「庞大结构 / 特殊维度 / 无尽城市丧尸故事」）

口径同前（Modrinth API 1.21.1 + neoforge）。「落日余晖」= 末日余晖：独自一人（1.20.1 Forge 整合包，城市探索 + 尸潮 + TACZ + 魔改失落城市建筑生成）→ 对应 The Lost Cities 那一路。

**无限城市 / 尸潮 / 感染**

| mod | slug | 最新 1.21.1-neoforge | 日期 | 许可 | 下载 | 依赖 | 形态 |
|---|---|---|---|---|---|---|---|
| The Lost Cities | the-lost-cities | 1.21-8.4.9 | 2026-12-05 | MIT | 11,882,748 | 无 | 废弃城市（摩天楼/公路/隧道/地铁/地下房间），24 个 1.21.1 版本（1.5MB） |
| The Hordes | the-hordes | 1.21.1-1.6.3g | 2026-12-13 | LGPL-2.1 | 1,673,956 | Atlas Lib | 尸潮入侵（午夜→清晨分波，夜/怪/时间可配）+ 玩家/马感染（0.4MB） |
| Undead Nights | undead-nights | 有 1.21.1-neoforge | — | ARR | 344,391 | — | 尸潮夜 |
| Zombie Apocalypse Addon | apocolypseaddon | 有 1.21.1-neoforge | — | ARR | 313,620 | — | 尸潮波次/血月/按天难度/围城/里程碑，仅服务端 |
| Fungal Infection: Spore | fungal-infectionspore | 有 1.21.1-neoforge | — | ARR | 1,241,838 | — | 真菌感染（血月感染） |
| Contagion | contagion | 有 1.21.1-neoforge | — | MIT | 260,402 | — | 僵尸咬伤感染（可配传染阶段） |

- **The Lost Cities 8.4.9 jar 拆包实测**：城市**不是结构**，是 biome modifier 给 `#minecraft:is_overworld` 所有群系加 placed_feature——`lostcities:lostcities`（step `raw_generation`，placement count 1 / chunk，configured_feature type `lostcities:lostcity`）+ `lostcities:spheres`（step `top_layer_modification`）；feature 按维度取 profile（`LostCityFeature.getProfileForDimension`），标准 profile 有 standard / cavern / biosphere / cavernspheres / wasteland / bio_wasteland（写进 `config/lostcities/profiles`）。`data/lostcities/dimension/lostcity.json` = 正常 noise overworld + multi_noise overworld 预设，dimtype `lostcities:lostcity`（min_y 0 / height 256）。箱子表 2 张：`chests/lostcitychest`（rolls 2–4，有 diamond_sword、gold_ingot 等）、`chests/raildungeonchest`。
  **坑**：装上之后**所有用主世界群系的维度都会被灌城市**（包括现有 31 个 WDA 副本维度，且分布受 profile 控制），要么按维度配 profile 把它关掉/只在指定副本维度开，要么副本维度用非主世界群系源。未实测。
  来源：拆 `lostcities-1.21-8.4.9.jar`（1,539,475 字节）（2026-12-15）

**特殊维度**

| mod | slug | 最新 1.21.1-neoforge | 日期 | 许可 | 下载 | 依赖 | 形态 |
|---|---|---|---|---|---|---|---|
| Eternal Starlight | eternal-starlight | 0.9.2-hotfix | 2026-11-30 | MIT | 783,723 | 无 | Starlight 维度 + 多个 boss（用 Seeking Eye / Glimmering Tablet 找），主世界有 Starlight Portal Ruins + 守门 boss；46 个 1.21.1 版本（60MB） |
| The Bumblezone | the-bumblezone | 7.20.2+1.21.1-neoforge | 2026-12-01 | ARR（代码 LGPLv3） | 4,364,314 | Resourceful Lib | 蜜蜂维度 + 若干结构（83.7MB） |
| Dimensional Dungeons | dimensional-dungeons | 203 | 2026-01-13 | ARR | 1,196,020 | 无 | 独立维度、无限程序生成地牢，维度内限制挖放（2.8MB） |
| Incendium Legacy | incendium | 5.4.4 | 2024-12-04 | Stardust Labs License | 10,896,991 | 无 | 下界大改 + 结构 + boss（Hovering Inferno） |
| Nullscape | nullscape | 1.2.14 | 2025-10-07 | Stardust Labs License | 6,099,643 | 无 | 末地大改 |

**大结构（主世界，建筑池备选）**

| mod | slug | 最新 1.21.1-neoforge | 日期 | 许可 | 下载 | 依赖 |
|---|---|---|---|---|---|---|
| Trek | trek | B0.6.2+mod | 2026-06-16 | MIT | 13,117,696 | 无（12.5MB） |
| Explorify | explorify | v1.6.6 | 2026-11-08 | ARR | 10,407,162 | 无 |
| Structory | structory | 1.3.17 | 2026-07-08 | Stardust Labs License | 9,800,158 | 无 |
| Valhelsia Structures | valhelsia-structures | 1.1.2 | 2025-07-26 | Valhelsia Structures License | 973,174 | Valhelsia Core |
| YUNG's 系列（Better Dungeons/Strongholds/Nether Fortresses/Desert Temples/Jungle Temples/Ocean Monuments/Witch Huts/Mineshafts/End Island 等） | yungs-* | 有 1.21.1-neoforge（Better Dungeons 1.21.1-NeoForge-5.1.4，2024-12-01） | — | LGPL-3.0 | 1900 万~2500 万/个 | YUNG's API |

- 没 1.21.1-neoforge：The Outer End。

### 第五轮：Mine Cells（死亡细胞）与「地牢维度」类（2026-12-15）

- **Mine Cells - Dead Cells Mod**（Modrinth `minecells`，ARR，5,033,654 下载）：1.21.1 的构建 2.0.4（2026-11-17，5,494,522 字节）**只有 Fabric/Quilt**（CurseForge 同版文件页也标 Fabric），必选依赖 oωo (owo-lib) + Fabric API；**没有官方 NeoForge 构建**。
- **Mine Cells 2.0.4 jar 拆包**：5 个维度 `prison` / `promenade` / `ramparts` / `black_bridge` / `insufferable_crypt`，各自带 dimension_type + 自有群系 + 结构；8 个结构：`prison`、`promenade`、`promenade_wall_x`、`promenade_wall_z`、`ramparts`、`black_bridge`、`black_bridge_walls`、`insufferable_crypt`（type `minecells:big_jigsaw`），外加主世界那扇门 `overworld_portal`（biome tag `#minecells:valid_portal_biomes`）。生成器：`prison` / `insufferable_crypt` = flat（`minecells:hardstone` 256 / 64 层）；`black_bridge` = flat（`minecells:prison_stone` 40 层 + 水 24 层）；`promenade` / `ramparts` = noise + `minecraft:fixed` 单群系（settings `minecells:promenade` / `minecells:ramparts`）。箱子表：promenade/prison/ramparts 各 common/uncommon/rare + 一张总表 + special（all/melee/ranged weapons、shields）+ overworld_portal。
  来源：拆 `minecells-2.0.4.jar`（2026-12-15）
- **在 1.21.1 NeoForge 上跑它的路**：Sinytra Connector（Modrinth `connector`，MIT，28,159,292 下载，1.21.1-neoforge 最新 `2.0.0-beta.17+1.21.1`，2026-08-15，必选 Forgified Fabric API `0.116.15+2.3.6+1.21.1`）+ oωo-lib 的 NeoForge 构建（`0.12.15.6-beta.1+1.21`，MIT）。三层兼容（Connector → Forgified Fabric API → oωo）未实测；入口得归我们（副本维度模板抄它的 dimension_type/生成器，`overworld_portal` 要关掉/白名单排除）；ARR 许可，结构数据不能抄。
- 同赛道 1.21.1 NeoForge 原生（不用 Connector）：Dimensional Dungeons（ARR，203）、ArPhEx 的 `the_crawling` 三层地牢、Deeper and Darker 的 Otherside；另有 **Dungeon Train**（`dungeon-train`，GPL-3.0-or-later，47,892 下载，1.21.1-neoforge，程序生成列车地牢）。
### 第六轮：冷门 boss / 维度候选（2026-12-15 用户「热门都玩腻了，要冷门」）

Modrinth facet（1.21.1 + neoforge + mod）按 relevance 捞，下载量 <40 万、有 boss/维度内容的；全部没拆包、没实测。

| mod | slug | 下载 | 许可 | 最新 1.21.1-neoforge | 日期 | 依赖 | 形态 |
|---|---|---|---|---|---|---|---|
| Grandia Dungeons | grandia-dungeons | 1,127 | ARR | 0.3-beta | 2026-06-06 | 无 | 暗黑风地牢 roguelike：楼层、职业、boss、诅咒战利品、商人（174.9MB） |
| Arda's Sculks | ardas-sculks | 137,327 | LGPL-2.1 | 1.5_2 | 2026-10-24 | GeckoLib | 远古城市传送门 / 深暗维度（4.4MB，16 个 1.21.1 版本） |
| The Backrooms Update | the-backrooms-update | 2,811 | ARR | 2.0.0 | 2026-07-27 | 无 | 独立 NeoForge 后室维度：无限房间 + 黑暗里的猎手（0.3MB，只用原版方块） |
| Toybox | toybox-mod | 6,144 | ARR | 1.1.1 | 2026-08-30 | 无 | 玩具/软体游乐场维度 + 小丑 boss + 小游戏（1.2MB） |
| Dungeon Descent | dungeon-descent | 912 | ARR | 1.0.2 | 2026-08-21 | 无 | 地下五层「Cursed Underhold」大要塞（19.3MB） |
| ReniDrags Molten Mayhem | renidrags-molten-mayhem | 1,699 | ARR | 1.0.0 | 2025-05-20 | 无 | 熔岩群系 + 地牢 + 维度 + boss（0.6MB） |
| SuperRH bosses | superrh-bosses | 517 | ARR | 1.6.0 | 2026-10-29 | 无 | 红色新群系 + 强力 boss（55.2MB） |
| AI Bosses | ai-bosses | 493 | ARR | 1.1.3.1 | 2026-11-09 | 无 | B站 UP 星光里的火焰：AI 设计 boss（虚空步行者=末地 boss 等，6 个 1.21.1 版本，12.5MB） |
| Fiw Bosses | fiw-bosses | 13,625 | GPL-3.0 | 1.3.3 | 2026-12-08 | 无 | **数据驱动 boss 框架**：文本文件定义多阶段/小怪/掉落/对话/皮肤，50+ 能力（2.0MB，12 个 1.21.1 版本） |
| Legendary Herobrine | legendary-herobrine | 3,802 | ARR | 2.0.0 | 2026-10-14 | 无 | 仪式召唤 + 三阶段、靠学招赢；2.0 为 1.21.1 NeoForge 重写（0.9MB） |
| LAir's Bosses | lair-bosses | 3,113 | **MIT** | 1.0.0 | 2024-12-08 | 无 | Zeus（ Olympus 天空结构）+ Spirit of the Forest（0.4MB） |
| The Day Of The Beast | the-day-of-the-beast | 32,831 | ARR | 1.1.1 | 2025-08-21 | 无 | The Devil，邪教仪式向心理恐怖（2.0MB） |
| Pumpkillager's Quest | pumpkillagers-quest | 103,256 | ARR | 1.21.1-5.8 | 2026-10-17 | e0M1UDsY | 任务线 + 多场遭遇 + boss 战（9 个 1.21.1 版本） |
| RPG Style More Bosses | rpg-style-more-bosses | 108,800 | ARR | 1.0.3 | 2026-01-26 | 无 | 1 个 boss + 武器，早期开发 |
| BossesChaos | bosseschaos | 718 | ARR | 1.0.7 | 2026-08-24 | 无 | 散落世界各处的 boss/小 boss（Yeti 等） |
| Bosses' addition | bosses-addition | 11,072 | Amethyst | 1.3.6+mod | 2025-10-25 | 无 | 原版向 boss 补充（8 个 1.21.1 版本） |
| Nasir's Null Boss | nasirs-null-boss | 8,751 | ARR | 1.2 | 2025-12-21 | 无 | 召唤型 boss（数据包/模组，5 个 1.21.1 版本） |
| Osimu Boss Fights | osimu-boss-fights | 152 | ARR | 1.0.0 | 2026-05-25 | 无 | 私服出身的不讲理 boss（玻璃大炮/机制） |
| Artifacts and Bosses | artifacts-and-bosses | 275 | ARR | 1.0.1 | 2026-03-05 | 无 | 3 个 boss + 宝石 Buff 槽 |
| Epic Bosses | epic-bosses | 4,807 | MIT | 0.2.0 | 2025-09-07 | GeckoLib | 作者自述有严重 bug 且丢了源文件访问 → 别碰 |
| Custom 100-Day BOSS | custom-100-day-boss | 20,206 | MIT | 1.4.0 | 2025-06-25 | 无 | 配置 100 天时刷什么 boss（0.1MB） |

- **内容细节（项目页口径，2026-12-15 查）**：
  - **Grandia Dungeons**：暗黑地牢 roguelike，改掉原版进度线——地牢 run 逐层推进（程序生成楼层 + boss 层 + 定制 boss 竞技场）、职业/子职业与技能树、诅咒武器/护甲/戒指/遗物、法杖/魔典、卷轴/药水/种子/符文、诅咒硬币货币、商人经济、炼金房、宝箱怪/陷阱、背包、**物品鉴定系统**（未鉴定战利品）、自定义 HUD、多人感知的战利品；作者说灵感来自 Shattered Pixel Dungeon。最像「搜打撤」的一整包（风险换回报）但 0.3-beta。
  - **The Backrooms Update**：0.3MB 纯原版方块。入场 = 主世界铁框架（两列 4 格铁柱 + 上下中间各 1 铁块 + 铁门 + 通红石）开传送门；开门后主世界开始出现「薄处」踩上去掉进 The Complex。维度 = 64 层垂直堆叠，主题段 Backrooms/Poolrooms/Grasslands 随机分布，竖井掉层、偶尔一次掉 10 层，最低层掉回顶层（无底）；猎手 Lifeform（盯着看会「裂开成黑」然后出现在别处）、Still Lifes（失败的「人」的复制体，打一下掉蘑菇煲然后静止）；地标是曾经去过的地点的残破微缩（村庄/末地城/废弃传送门等）；**主世界自己搭的东西会在同坐标出现在地牢里、埋进地板**。
  - **Dungeon Descent**：自然生成地下「Cursed Underhold」，五层主题（I 骨窟与废兵营 / II 监狱、锻炉、行刑室 / III 真菌腐坏与腐化花园 / IV…），安全房，打完每层统治者用残骸锻装备。
  - **Toybox**：玩具/软体游乐场/派对维度 + 小丑 boss + 小游戏 + 骰子 + 蹦床，游戏内引导书；2 个 1.21.1 版本；依赖 GeckoLib（项目页写 Requires Geckolib）。
  - **Fiw Bosses**：`config/fiw_bosses/bosses/*.json` + `/boss reload`，按 HP 阈值切阶段、每阶段技能表（例 chain_lightning / beam）、自带 AI 的小怪、战前/战死台词、自定义皮肤、自定义掉落；50+ 能力；双端需装；12 个 1.21.1 版本。
  - **Legendary Herobrine 2.0**：夜晚/地下出现白眼看你（盯着看或走过去就消失，第一次留一本 Tattered Journal）→ 仪式召唤（仪式要守住）→ 三阶段 boss，靠学招赢。
  - **LAir's Bosses**：Zeus 在 Olympus 天空结构（掉闪电武器）；Spirit of the Forest 由「非生态行为」扣 eco-score 触发。
  - **BossesChaos**：Yeti 在 Glacial Colosseum，冰锥/冰刺等冰系攻击，掉落可做专属神器；其余 boss 散在世界。
  - **Osimu Boss Fights**：用 Mimic Lure（单格 UI 放诱饵）召唤；难度不讲理，多玻璃大炮。
  - **ReniDrags Molten Mayhem**：熔岩群系 + 新传送门 → Molten 维度 → 熔岩地牢 → 底层摆「一鹅卵石 + 炉王之心 + …」召唤 FURNACE KING，掉 pandora 熔炉。
  - **AI Bosses**：虚空步行者（末地：光剑/瞬移/飞弹/黑洞）、狂徒（主世界：斧砍/撼地/投掷）；作者自注「仅供娱乐，目前不适合生存单人游玩」。
  - **Artifacts and Bosses**：3 个 boss + 1 隐藏最终 boss 掉宝石，装进新 Buffs 槽，永久增益、高风险高回报。
  - **The Day Of The Beast**：以撒旦/邪教仪式/心理恐怖为核心，boss = The Devil。
  - **Pumpkillager's Quest**：SpookyJam 2022，任务线 + 多场遭遇 + 自定义行为（用玩家头颅贴图当新方块、改渲染器变体型）+ boss 战。
  - **Arda's Sculks**：远古城市材料做 igniter 开远古世界传送门（Ancient World 维度）+ sculk 花等。
- 同批排除：Integrated Bosses of Mass Destruction（BOMD 的结构 overhaul，要 Integrated API + Quark + Amendments + Supplementaries 等 5 个前置）；daily-boss-more-bosses（Daily Boss 附属，39.6MB）。
  来源：Modrinth API `/v2/search` facet 1.21.1+neoforge+mod + `/v2/project/{slug}/version`（2026-12-15）

- **SCP: Overtime（MC百科 class/7942，Modrinth `scp-overtime`）**：用户 2026-12-15 贴的链接。只有 **Forge 1.16.5 + 1.20.1**（MC百科另列 1.12.2），**没有 1.21.1 / NeoForge**（Modrinth 项目 `game_versions=['1.16.5','1.20.1']`、`loaders=['forge']`，2026-08-20 更新，304,107 下载）；MC百科资料 252 条物品、60 条生物，MCreator 写的（正在重写成 Java），1.20.1 前置 GeckoLib + PlayerAnimator + KuroLIB；附加 `scp-overtime-sites`（MIT，7,859 下载，加地下站点）。1.21.1-neoforge 上的 SCP 类只有小体量：scp-foundation-requisites（82,492，装饰向）、scp-objects（23,167）、the-scp-containment-mod（6,543，CC-BY-4.0）。
  来源：MC百科页面 + Modrinth API `/v2/project/scp-overtime` + 1.21.1-neoforge facet 搜索（2026-12-15）


## 科技主题副本 / boss 候选（2026-12-15 查）

用户 2026-12-15 问「没有什么科技类型的地图或者 boss 吗」。

- **Mebahel's Creatures - Dwarven Automatons**（slug `mebahels-creatures-dwarven-automatons`）：1.21.1 NeoForge `1.5.0-neoforge-1.21.1`（2026-12-07 发布），31,821 下载，ARR（按 D-028 只能原样装）；必选依赖 Mebahel's API + Mebahel's Elder Scrolls Core + GeckoLib；形态：矮人机械阵营（Dwarven Spider / Spider Guardian / 变身 Sphere / Dwarven Centurion boss）+ 工业废墟/地下大厅/机械设施结构（项目页称跨多个维度）+ 齿轮/核心/废料组件与 Dwemer 装备，箱子是 personal loot。未拆包，结构数量/群系门槛未知。
  来源：Modrinth API `/v2/project/mebahels-creatures-dwarven-automatons` + version 接口 + 项目页（2026-12-15 查）
- **现有池里的科技味**：灾变 `ancient_factory`（古代工厂，boss The Harbinger，D-047 已入池）；WDA `mechanical_nest`（机械巢穴）、`foundry`（铸造厂）。
- **Create 系结构包**（1.21.1 neoforge 有构建；无 boss，需要 Create 本体，包内没有 Create）：`create-structures-arise`（Create: Structures Arise，1,743,210 dl）、`create-let-the-adventure-begin`（Create: Let The Adventure Begin，1,450,792 dl）、`create-rustic-structures`（465,486 dl）。
- Mowzie's Mobs 的 Ferrous Wroughtnaut 在 Wrought Chamber 地下结构（wiki 口径：Y 20–50 洞穴空地、除海洋外所有群系可生成）——同见上表 `mowzies-mobs` 行（结构数/群系门槛未拆包核）。



## 商店购买页 / RS 组件价格（2026-12-15）

- 算法：`price-baseline/gen_prices.py` 同一套（锚点 + 配方递归 + ceil / 产出数 × 系数）。算 RS 要把 jar 列表带上 `client-1.21.1-...-extra.jar` + `neoforge-21.1.268-universal.jar` + `refinedstorage-neoforge-2.0.9.jar`——不带 neoforge universal 不认 `c:` tag（`c:silicon`、`c:gems/quartz`、`c:strings`、`c:slime_balls`、`c:dusts/redstone`），硅/处理器那条链会算成 0。逐项按 `sorted(items)` 顺序算（memo 结果跟调用顺序有关）。
- 结果：priced 1154 项，其中 `refinedstorage:*` 76 项（已并入 economy 的 `prices.json`，1078 → 1154）。原料锚点：铁锭 70、铜锭 28、石英 34（下界石英矿熔炼 32×1.05）、红石 22、线 12、黏液球 45、玻璃 4、钻石 588。
- 商店买价 = `ceil(回收单价 × 1.5)`（照 LootRun buyMultiplier 1.50，见 D-042）。货单（回收价→买价）：基础处理器 147→221、进阶处理器 234→351、高级处理器 703→1055、1k 存储元件 244→366、4k 1432→2148、16k 5422→8133、64k 19545→29318、1k 存储磁盘 507→761、4k 1695→2543、16k 5685→8528、64k 19808→29712、线缆 18→27、控制器 1583→2375、磁盘驱动器 1621→2432、终端 1491→2237。
- 推导样例：硅 = 石英 34×1.05 → 36；石英富集铁 = (3×70 + 34)/4 → 61；处理器绑定 = (2×12 + 45)/8 → 9；基础处理器 = (绑定 9+铁 70+硅 36+红石 22)×1.02 → 140，烧 140×1.05 → 147；线缆 = (6×石英富集铜 30 + 2×玻璃 4 + 红石 22)/12 → 18。
- 落地：`mcpack_economy` 加 `ShopCatalog` / `ShopBuyScreen`，`ShopTerminalMenu` 加 `BUTTON_BUY_BASE=100`，`shop.json` 15 条货单；jar 40,015 字节 md5 `85e63eb0b4b696c7731dacdac766a1d4`，已拷入实例 `mods/`；未实测。

## 科技主题副本 / boss 补查（2026-12-15 第二轮，用户嫌 Dwarven Automatons 画风不搭）

- Mowzie's Mobs 1.8.2（1.21.1-neoforge，2026-03-15，9,142,265 下载，自定义许可，依赖 GeckoLib）：Ferrous Wroughtnaut 在 Wrought Chamber 地下结构里（wiki 口径：Y 20–50 洞穴空地，除海洋群系外都刷）。
- qraftyfied: Industrial Structures（`qraftyfied-industrial-structures`）：1.21.1-neoforge `1.0.0+mod`（2024-09-14），26,420 下载，ARR；12 个工业/蒸汽风小结构（oilrig / elevator / golem cycle / redstone_crack 等），无 boss。
- Underground Bunkers（`underground-bunkers`）：1.21.1-neoforge `1.0.4`（2024-09-04），671,633 下载，ARR；程序生成地下掩体，有 loot / 敌人 / 陷阱，无 boss。
- Dungeons Content（`dungeons-content`）：1.21.1-neoforge `1.19`（2025-11-11）/ `1.18`（2024-11-22），149,895 下载，ARR，依赖 GeckoLib；MC 地下城移植（项目页提到 Arch-Illager 等 boss；有没有 Redstone Monstrosity 没拆包核）。
- SLT's Redstone Golems（`redstone-golem`）：1.21.1-neoforge `1.0.1-backport+mod`（2026-11-06），1,455 下载，AGPL-3.0；红石傀儡 + Redstone Monstrosity；项目页要求 OptiFine 或 EMF 的自定义实体模型。
- Ad Astra 系：`ad-astra`（6,180,550 下载）+ 附属 `ad-astra-more-structures`（73,354 下载，项目页「adds lots of structures, dungeons and bosses in the Ad Astra planets」）；要走整条太空线（Ad Astra 本体 + 火箭/星球维度），不适合一次性维度。

## 现代城市结构 / 地图 mod 候选（2026-12-15 查，用户问「能生成现代化城市的地图或结构的 mod」）

- **The Lost Cities**（McJty，`the-lost-cities`，MIT，1.21.1-neoforge 最新 `1.21-8.4.9`，2026-12-05，11,883,147 下载，可选依赖 The One Probe）：把世界变成废弃都市，自带维度 `lostcities:lostcity`（dimension_type + noise overworld 预设 + `lostcities:lostcities` placed_feature）和世界预设/配置入口，profile 可选城市密度/废墟/安全建筑/穹顶等；项目页列了 skyscrapers / 公寓 / 工厂 / 道路 / 高速 / 地铁 / 公园。**不是可 locate 的单个结构**，跟「一个维度一个建筑」的副本不搭，要用得把副本维度接到它的生成器（未验证）。jar 已下到 staging（1,539,475 字节，sha1 `d75a32ad8eb2669fbf42acc5e8bbf042c553fe48`，含 `data/lostcities/dimension/lostcity.json`、`dimension_type/lostcity.json`）。
  - 配套 **Lost Cities Modern Tweaks**（`lost-cities-modern-tweaks`，MIT，2.1.1，2026-09-13，3,813,864 下载，必选 Lost Cities）：数据包（打包成 mod）给 Lost Cities 的城市换现代方块、加建筑细节。
- **the lost city**（berezka，`the-lost-city-by-berezka`，1.21.1-neoforge `1.4.0` → 文件名 `the_lost_city-1.2.0-Lite-neoforge-1.21.1.jar`，2025-09-17，116,065 下载，ARR，**必选依赖 `berezka_api`**）：jigsaw 现代废墟城市，15 个结构条目（`city`、`villages_city`、`factory`、`road`/`road_1`/`road_2`、`rails_0`/`rails_1`、`tower`、`train`、`camp`、`brocken_camp`、`post`、`lighthouse`、`survivorscamp`），`city` 的 size 7 / max_distance_from_center 116 / 群系 plains·snowy_plains·sunflower_plains·desert / start_height 64–80，180 个 nbt 模板；jar 拆过（2,306,394 字节，sha1 `d4cb67aa8590b8622023d9b0066e16a548eb8e53`）。**许可注意**：允许免费整合包（要署名），「收费整合包需作者书面许可」——收费就踩 D-028 的 NC 线。无 boss。
- **Big Lost City**（`big-lost-city`，1.21.1-neoforge `1.0.1`，2026-05-18，106,752 下载，ARR）：废弃城市结构默认生成，多个废弃建筑/街区；**未拆包**（9.0MB）。
- **Apocalypse structures: Abandoned city buildings**（`abandoned-city-buildings`，1.21.1-neoforge `1.0.0-fix`，2026-01-01，49,436 下载，ARR）：`postapocalypse_structures` 命名空间 4 个 jigsaw 结构（yellowhouse / redhouse / red_mansion / abandoned_brick_house），无 boss；jar 拆过（127,174 字节，sha1 `add9e355069f1d402c27dce4a93205cd2f780259`）。
- **Endless City**（`endless-city`，1.21.1-neoforge `2.1.0`，2025-08-24，15,227 下载，ARR，有必选依赖 + LITE 版）：把整个世界替换成无限城市（worldgen overhaul，不是单个副本结构）。
- **只加建材/装饰、不生成城市的**：CityMod: Modern life（`citymod`，CC-BY-NC-4.0 —— 收费不能碰，2.5.0/2026-12-10，82,985 下载）、City Craft（`rexs-city-craft`，ARR-Expanded，v2.11.2/2026-01-12，129,274 下载）、City Roads（`city-roads`，ARR，2.0/2026-07-19，14,225 下载）、Urban Decor（107,952 下载）等。

- **Lost Cities 8.4.9 生成机制（拆包，2026-12-15）**：城市不是结构，是特征——`data/lostcities/neoforge/biome_modifier/lostcities.json` 给 `#minecraft:is_overworld` 所有群系在 `raw_generation` 步加 `lostcities:lostcities`（configured_feature 自带 `lostcities:lostcity` 维度 json：noise overworld 预设 + multi_noise overworld）；`lostcyty_spheres` 同理（terrain 层）。`mcjty.lostcities.setup.Config` 里有 `DIMENSION_PROFILES`（格式 `<dimensionid>=<profilename>`，默认 `lostcities:lostcity=biosphere`）和 `DIMENSION`/`SELECTED_PROFILE`、`dimensionsWithProfiles`、`registerLostCityDimension`——**按维度读 profile**，说明可以用配置给任意主世界群系源的维度开城市；还带「结构避让名单」和「是否夷平带结构的地形」。这对「把副本维度做成城市」是可行入口（未实测）。

## 多人 / 联机现状（dungeonmanager 源码走查，2026-12-15）

- **入口是「每人一局」，没有团队**：`RaidPortalMenu.startRaid` → `RaidPreparation.begin` → `RaidDimensionFactory.create` 每次新建一个 `raid_N`。两个人各点各的终端 = 两个独立维度，没有「进别人那一局」的路径。
- **按玩家（UUID）分开的状态**：`RaidPreparation.PENDING`（一人一个准备中，防连点）、`RaidObjectives.KILLS`（击杀只记在击杀者头上）、提交/携带校验与提交扣除（玩家自己背包 `consume`）、`RaidExtraction.ACTIVE`（10 秒读条各算各的）、界外扣血 `OUTSIDE_SECONDS`、左侧 HUD 包（逐人发）。
- **按维度共享的状态**：`RaidClock`（第一个 `enter` 的人起钟，后进同维度的共享剩余时间）、到点处死（维度里所有人，`RaidExtraction.isExtracting` 的人豁免）、`RaidObjectives.SPEC_BY_DIM`（条件表）、`holdTime` 时间锁定、舱体 `RaidPod` 与边界 `RaidBoundary`。
- **上限 5 的淘汰会踢活人**：`RaidDimensions.track()` 超 5 返回最旧 key，`RaidPreparation.begin` 无条件 `RaidDimensionFactory.remove(evicted)`；`MixinMinecraftServer` 的 remove 会先把维度里的玩家 `changeDimension` 送回主世界（不算撤离、不结算）。单机时旧维度都是空的所以撞不到；多人并发 5 局后开第 6 局就会把最旧那局的人当场踢出。
- **准备期卡所有人生主线程**：`RaidPreparation` 的 locate（实测 0.6–13.7 秒）+ 结构区块生成 + `RaidPod.build`（约 0.5–1.5 秒）都在服务器主线程同步做；多人服上有人开副本，其他人（含正在打的）一起卡住。
- **服务器没有空岛入口**：`defaultskyblock` 是建世界屏的客户端 mixin，只作用于单机建世界；服务器/局域网存档不经过这个屏，空岛主世界要靠服务端预设或固定存档（对应 open-questions「单机存档还是服务器」那条）。

## RS 供电 / Generator Galore（2026-12-15）

- **Generator Galore**（`generatorgalore`，1.21.1-neoforge `1.21.1-1.3.4`，2025-03-03，92,334 下载，ARR，无必选依赖，jar 380,504 字节 sha1 `1cd7315f848b7427d0cd062fdf53138ae361e436`）：单方块发电机，档位 1x/8x/64x，项目页口径：铜 8 FE/t、铁 16、金 32、钻石 64、黑曜石 128、绿宝石 256、下界合金 256、下界之星 4092（均「烧任何固体燃料」）；另有岩浆（烧岩浆 40）、末影（末影珍珠 40/80）、食物、附魔、药水、蜂蜜、龙息等 specialty。支持配置按 `requiredMod` 禁掉不想要的档。只有 `en_us` 语言（无 zh_cn）。
- **RS 2.0.9 默认耗电**（config 实测值，`config/refinedstorage-common.toml`）：`cable` 0 FE/t、`controller` 能量容量 1000、`diskDrive` 10 + 4/盘、`grid` 10、`craftingGrid` 14、`patternGrid` 14、`importer/exporter` 2、`storageMonitor` 4、`networkReceiver` 8、`networkTransmitter` 32、`securityCard` 2、`fallbackSecurityCard` 4、`securityManager` 16。一个 controller + grid + 1 盘驱动器 ≈ 24 FE/t → 金发电机 32 起步够，铜/铁不够。
- **燃料来源（现成）**：WDA jar 151 张 loot 表里 25 张有 `minecraft:coal`、7 张有 `minecraft:charcoal`（例：`bathhouse_normal` 煤 2–4、`illager_corsair_barrels` 煤 1–8），另有 2 张有烈焰棒；cataclysm 只有 `amethyst_nest_chest` 有煤。Generator 烧原版固体燃料，所以不用新物品。
- 落地：`mods/` 已有 `generatorgalore-1.21.1-1.3.4.jar`（mods 生效 jar 27 → 28）；`requireEnergy = true`；`shop.json` 19 条（新增金/钻石/绿宝石/下界合金发电机：回收价 2477/6927/10267/16509，买价 3716/10391/15401/24764，= ceil(回收×1.5)）；`prices.json` 1213 条（generatorgalore 59 条）；jar 40,851 字节 md5 `eca89f93197516dfe0ac3735261d9653`。


## 观战 / 复活救助 mod 候选（2026-12-15 查，Modrinth API）

- **原版 spectator 本身就能观战**：spectator 的快捷栏变成观战菜单，可按数字键 / 菜单传送到服务器里的玩家（Minecraft Wiki「Spectator」）。
- **DeathSpectator**（`deathspectatormod`，CC-BY-4.0，13,812 下载，2026-09-08；NeoForge 1.21.1 最新 `1.3.8`，`DeathSpectator-Neoforge-1.21.1-1.3.8.jar` 116,346 字节，sha1 `ba874d72c30e8b548755f1eaeb1a2bb71bf79135`）：死亡自动切 spectator；配置项 enabled / deathMessage / inventoryDrop / consoleLogs / uhcMode / titleSubtitle，命令 `/deathspectator setconfig`；描述写「只需服务端装」；作者自标「不知道能不能和其他死亡相关 mod 兼容，别搭在一起」。
- **Respawn Delay**（`respawn-delay`，Serilum，ARR，15,439 下载；1.21.1 neoforge 5.2，2026-10-31）：PvP 向「死后 spectator 停留可配时长」。
- **Limited Spectator**（`limited-spectator`，MIT，1,779 下载；1.21.1 neoforge 2.0.1，2026-06-05）：受限 spectator 模式（可配置限制，F1 显示 HUD）。
- **Simple Revive**（`player-revive`，CC-BY-4.0，74,521 下载，2026-11-03；1.21.1 NeoForge 最新 `v3.3-mod` 2026-11-01，`simple-revive-3.3.jar` 84,451 字节）：致命伤变「倒地」而不是死亡，队友潜行靠近救起；datapack/mod 同源，配置菜单 `/function simplerevive:admin/config`。
- **Not Enough Revives**（`notenoughrevives`，ARR，6,156 下载；1.21.1 neoforge 2.1.0，2026-10-21，`not-enough-revives-neoforge-1.21.1-2.1.0.jar`）：倒地 60 秒内按住右键救起；倒地可爬行（留痕迹）、呼叫（发光+声音）、按 B 放弃、十字架自救。
- **Revive Me!**（`revive-me`，LGPL-3.0-only，41,819 下载；1.21.1 NeoForge，2026-12-15 更新）：致命伤进 fallen 状态，需前置 Invocore（`invocore-utility-mod`）。
- **Better Revive**（`better-revive`，ARR，4,256 下载，2026-11-22；1.21.1 neoforge）：倒地 + 受保护坟墓 + 复活药水 / 生命脉冲小游戏。
- 与自建逻辑的冲突点（dungeonmanager 源码走查）：`RaidTimeoutHandler` 到点处死是每秒重复 `player.hurt(source, Float.MAX_VALUE)`；`RaidDimensionFactory.cleanupEmptyRaids` 用 `level.players().isEmpty()` 判空维度（spectator 也算在 `level.players()` 里）；D-024 的「死亡=人不在维度里」依赖玩家真的死亡后回主世界。
- **Generator Galore 汉化（2026-12-15）**：该 mod 只有 `en_us`。在 `mcpack_economy` jar 里放了 `assets/generatorgalore/lang/zh_cn.json`（70 个 key 全翻：15 种发电机 × 3 档、14 个升级物品、screen 文案、创造标签页），靠资源包合并覆盖；jar 42,113 字节 md5 `4299ab4dfdef5baf4be8402bc33a2958` 已部署，未实测（需重启看是否生效，若 NeoForge 不做跨命名空间合并则改放 `resourcepacks/`）。

## 主世界基地模板（Skyblock Builder 岛模板，2026-12-15）

- 模板文件 `config/skyblockbuilder/templates/islands/default.nbt` 已换成 5×5 石英平台：size `[5,2,5]`、28 个方块条目（y=0 整层 25 块 `minecraft:quartz_block`；y=1 一层 3 个：`(1,1,1)` 箱子 / `(2,1,1)` `dungeonmanager:raid_portal` / `(3,1,1)` `mcpack_economy:shop_terminal`；箱子/终端必须在 y=1 才是摆在平台上，写 y=0 会嵌进地板还与平台石英同坐标重复），DataVersion 3955；`templates.json5` 的 `spawnPointReferences.default.south` 改成 `[2,1,0]`；md5 `60542a2304b3c389ce6f5448a480b69d`。
  来源：实测（脚本生成 `mcpack-dev/skyblock-template-research/build_base.py` → 覆盖实例 config → 自写 Java 校验器用 vanilla `StructureTemplate.load` 读出 size 5×2×5、28 blocks、箱子 `facing=north`，再用 `BlockEntity.loadStatic` 读成 `ChestBlockEntity`，槽位 0/1/2 = `minecraft:wooden_sword`×1 / `minecraft:bread`×8 / `minecraft:torch`×16；日志 `mcpack-dev/skyblock-template-research/evidence/2026-12-15-base-template-verify.txt`）（2026-12-15）。校验时 mod 方块名（raid_portal / shop_terminal）替换成 `minecraft:stone`，因为离线环境没有 mod 注册表；带 mod 方块的真实文件未进游戏加载过。
- 1.20.5+ 的箱子 block entity nbt 里物品格式是 `{Slot:<byte>, id:<string>, count:<int>}`（不是旧的 `Count` 字节）；`ContainerHelper.saveAllItems` 写的 `Slot` 仍是 byte。实测参考：`BlockEntity.loadStatic` 能原样读回 3 个 ItemStack。
  来源：javap 反查 `ContainerHelper`/`ItemStack` 1.21.1 官方名 jar + 上面那次离线加载（2026-12-15）。
- 1.21.1 原版没有「磨制石英」方块：zh_cn lang 里带「石英」的方块只有石英块 `quartz_block`、平滑石英块 `smooth_quartz`、雕纹石英块 `chiseled_quartz_block`、石英柱 `quartz_pillar`、石英砖 `quartz_bricks`（及对应台阶/楼梯）；实例 27 个 mod 的 zh_cn lang 里也没有「磨制石英」或 `polished_quartz`。基地按 `quartz_block` 做的。
  来源：实测（读 `.minecraft/assets` 的 zh_cn.json + 扫实例 `mods/*.jar` 的 lang 文件）（2026-12-15）。

## LSP 璀璨饰品（Lovely Sparkle Pieces，2026-12-16 查，D-068）

- `lovely_sparkle_pieces-1.0.0.0.jar`：1,139,865 字节，sha256 `d930b227c0a4326edc4e316225f817b20cff0f478b243b46cf0b76443bb6470e`；来源官方 GitHub 库 `roylinglrl/NEOFORGE-LovelyPieces1.21.1` release（tag 1.0.0.0，发于 2026-11-13/14）；CurseForge（项目 1274469）1.21.1 主文件同版本（2026-11-13，约 13K 下载）。
  来源：GitHub release 页 sha256 与实文件核对（2026-12-16）
- 依赖声明（jar 内 `META-INF/neoforge.mods.toml`）：neoforge `[21.1.60,21.2)` required + minecraft `[1.21.1]` required + curios `9.4.2+1.21.1` required（无上界 → 实例的 Curios 9.6.1+1.21.1 满足）；side BOTH；modid `lovely_sparkle_pieces`。
  来源：拆 jar 核对（2026-12-16）
- 许可 CC-BY-NC-SA（jar toml 写 "Creative Commons Attribution-NonCommercial-ShareAlike"，CF 页写 CC-BY-NC 3.0）——免费整合包可用，收费不可（D-028）；作者 FAQ 明示非商业用途可进整合包。
  来源：CurseForge / GitHub（2026-12-16 查）
- 内容与 1.0 改动（release notes）：大量 Curios 饰品（机动靴子 / 战斗戒指 / 工具 / 单筒·双筒·四筒夜视仪），唯一套装「赌徒」（3/5 件触发）；1.0 修复：亵渎契约不再翻倍玩家死亡掉落、光击/魔刃只响应直接近战伤害、新手保护伞改用 Curios 原生饰品保留流程 + 清过期死亡缓存；作者注明该版修复与验证由 AI（OpenAI Codex）完成；自带 zh_cn。
  来源：GitHub 1.0.0.0 release notes（2026-12-16 查）

## 新发 mod 扫描（2026-12-16，Modrinth `index=newest`，1.21.1 + neoforge + mod，前 500 条 = 发布日 2026-11-23 → 12-16）

- **Pocket Dungeons**（`mazmorras`，MIT，neoforge **仅 1.21.1**，12-04 发，76 下载）：把**自己搭的结构**做成可重复的实例副本——等候室排队、私有副本、按房间的 trial spawner、清完即毁；不走 worldgen，撞 D-003 手工摆建筑，只能当机制参考。
  来源：Modrinth API 项目页（2026-12-16）
- **Understructure: Liminal & Nostalgic Structures**（`understructure-liminal-nostalgic-builds`，MIT，1.20–1.21.1，neoforge + datapack，**全地下**，12-05 更新，1,128 下载）：**拆包实测**（`understructure-1.1.0+mc1.21.1.jar`，737,545 字节，sha1 `c311cd6d47ecb7998fd4eccb51cb7ff90101529d`，无源码仓库）：50 个结构全是**手搭小屋尺寸**（大多数 5–10 格，最大 abstract_library 33×15×11 / abstract_big_base 29×22×14、floor 长条 37×25×50），`start_height` -56…17、biome tag 全 `#minecraft:is_overworld`、`terrain_adaptation: bury`；**无刷怪笼**，实体只有 abstract_big_base 里 6 只鸡+3 个掉落物、dog_house 1 只狼；loot 表只有 1 张 `understructure:chests/old_player`（+ gear/armor 96 条目、gear/tools 40 条目，80 处带附魔，rolls 1）+ 箱子基本每结构 1 个（big_base 3、brick_house 8、faction_base 8）——产出偏肥（钻石/钻石矿 + 附魔皮甲链甲铁装）且风格是「旧玩家存档残骸」，不是副本料。
  来源：Modrinth API + 拆 jar 解析 NBT（2026-12-16）
- **Remnantia**（`remnantia`，ARR，1.18.2–1.21.1 neoforge，12-16 当天发）：结构 mod，简介写小/中/巨三级 + 「boss spires」；ARR 只能原样装（同 WDA 口径）。**拆包实测**（`Remnantia-1.21.1-1.01.jar`，1,998,184 字节，sha1 `18e5b5a83ea53eda99d2905b4c15f5a5a931635b`，MCreator 生成、v1.0.0，硬依赖 neoforge `[21.1.65,)`（本机 21.1.268 满足）、无其它依赖、无源码/仓库链接）：10 个 jigsaw 单块结构、全是 `surface_structures` + `beard_thin` + `WORLD_SURFACE_WG`、只挂原版主世界群系；**没有 loot_table、没有箱子、没有刷怪笼**，NBT 里预置的怪只有 remnant_evoker_spire 1 只 evoker、remnant_outpost 8 pillager + 3 vindicator、remnant_stage 4 个 armor_stand；全部原版方块，没有自有方块/物品（`textures/block/ddd.png` 无模型，孤立）；`ruined_bridge2.nbt`、`test_height.nbt`（1×300×1）是没被引用的残料。NBT 尺寸/方块数：verdant_citadel 67×151×67 / 671,148、remnant_evoker_spire 118×196×106 / 2,447,435、oculus_momolith 69×133×66 / 602,692、titan_column 56×158×56 / 456,430、ruined_bridge 125×75×29 / 266,803、tri_ruined_bridge 128×75×27 / 251,743、remnant_stage 54×28×43 / 64,179、remnant_rune_pillar 25×134×25 / 37,644、remnant_outpost 48×17×38 / 27,944、stone_circle 31×4×29 / 2,125；structure_set spacing/separation 55/40–178/135。
  来源：Modrinth API 项目页（2026-12-16）+ 拆 jar 解析 NBT 实测（2026-12-16）
- **Mountain Giant**（`mountain-giant`，MIT，仅 1.21.1 neoforge，11-25 发，90 下载）：世界唯一一只 28 格高石头巨人，夜间从雾里走出来在平原游荡到天亮；单 boss 遭遇，能否在副本维度触发未验。
  来源：同上
- **Bonded Pairs**（`bonded-pairs`，GPL-3.0-only，1.20.1/1.21.1 等，11-23，249 下载）：同组刷出的两只怪绑定成对、共享伤害、死后同伴加速并无视盾牌 + 双倍掉落——词缀向小机制。
  来源：同上
- **Zombie Sieges**（`zombie-sieges`，GPL-3.0-only，1.20.1/1.21.1 等，11-23，476 下载）：把原版僵尸围城改成有钟声、boss 栏、两波怪的正式事件——不新增围城，只改原版围城；副本维度没村庄触发不了。
  来源：同上
- **Ghost Crews**（`ghost-crews`，GPL-3.0-only，1.20.1/1.21.1 等，11-23，320 下载）：每个沉船结构生成一支溺尸船员守到箱子被搜空，船长掉航海日志 / 稀有大副帽——挂在 `shipwreck` 结构上，白名单不在池里就用不上。
  来源：同上
- **Hidden Spoils**（`hidden-spoils`，MIT，1.21–1.21.11，11-26，489 下载）：每玩家独立箱子 loot（每人的表首次开箱各 roll 一份，不换方块）——和 D-059 全队一份的口径冲突（双人局收益翻倍），暂不收。
  来源：同上
- **Echo Warrior**（`echo-warrior`，混合许可需细看，1.20.1/1.21.1 等，11-24，2,905 下载）：考古 + 召唤多动画战士同伴；细节/依赖/许可能不能进包未核。
  来源：同上
- 同批里纯客户端 / 装饰 / QoL 占大头（Squall、Colored Light、Wick、Starlit、Lidless 等），与本包玩法无关，未展开。

### 自带大型图 / 维度候选拆包（2026-12-16，1.21.1 neoforge）

- **Dungeon Descent**（`dungeon-descent`，ARR，v1.0.2 2026-08-21，920 下载，`Dungeon Descent-1.0.2 For NeoForge 1.21.1.jar` 19,344,310 字节，无前置依赖，1.21.1 只有 2 个版本）：**无 structure nbt、无箱子 loot 表**，全代码生成——`CursedUnderholdStructure` + `LevelOneTestGenerator`(140KB 类，走廊/房间/房型权重) + `DungeonSpawnerManager` + `DungeonLoot` + `DungeonGateBlock`/`DungeonTeleporterBlock` + `Soulforge`/`SoulShop` + `UnderholdJournal`（章节/图鉴）+ boss 血条 HUD；**5 个 boss**：The Twinbone Sentinel / The Iron Gaoler / The Rotbound / The Deepstone Colossus / The Ashen King（各带护甲+武器+神器+碎片，level_1..5_key 逐层钥匙）；loot_table 只有 5 张 boss 实体表；worldgen 结构 `dungeon_descent:cursed_underhold`（code 类型）挂 `#minecraft:is_overworld`、step `surface_structures`、structure_set random_spread **spacing 36 / separation 24**（很密）→ 会自然生成进所有用主世界群系的副本维度。
  来源：拆 jar 看类清单 + data json（2026-12-16）
- **Eternal Starlight**（`eternal-starlight`，MIT，0.9.2-hotfix+1.21.1，2026-11-30，60.0MB，78.5 万下载，无依赖，46 个 1.21.1 版本）：自带维度 `eternal_starlight:starlight` + **33 个自有群系**；11 个 worldgen 结构中 `golem_forge`（jigsaw size 20，`underground_structures`，above_bottom 48，24 个 nbt 小房间含 boss 房）、`cursed_garden`、`stranghoul_den`、`portal_ruins_{cold,common,desert,forest,jungle}`、`boss_landmarks`、`terrain_adaptive`；loot_table **834 张**（blocks 783 / entities 35 / game 6 / bosses 5 / chests 5），boss 表 `bosses/lunar_monstrosity`、`permafrost`、`starlight_golem`、`the_gatekeeper`；80 个实体。
- **Eternal Starlight 按副本标准数（拆 NBT/池/表，2026-12-16）**：能当副本的只有 `golem_forge`——jigsaw size 20、起始池直接是 boss 房 `golem_forge/boss`（25×12×25），房间池 common 5 / alloy 2 / storage 3 / frozen 3 / permafrost 1（均 25×12×25），装饰池 large 5 种（9×10×9）+ small 2 种；**单模板 6 个箱子**（alloy 房 4、decor large_3 和 large_5 各 1）——**方块工坊 `test_jigsaw_generation`（structure_id `eternal_starlight:golem_forge`，seed 0）拼出来**：bounds 225×12×225、pieceCount 378 = 房间 81（common 33 / storage 19 / frozen 17 / alloy 6 / permafrost 5 / boss 1）+ 装饰 297（small_1 100 / small_2 65 / large_3 42 / large_5 28 / large_4 24 / large_1 19 / large_2 19），164 个接口没拼上、预览跳过处理器 → **拼装后箱子 ≈ 6×4 + 42 + 28 = 94 个**（全部 `chests/golem_forge`；此前「只有 6 箱」是单模板数，已更正），0 刷怪笼，boss 房 1 间，全挂单表 `chests/golem_forge`，单箱 3 池 11 抽（矿料/煤/红石/火药/deepsilver；食物/补给/glacite；金苹果/附魔金苹果/药水/oxidized_golem_steel/两个 smithing 模板/accessories/music_discs）；**0 刷怪笼、0 静态实体**（怪全靠 starlight 群系自然刷）；boss 靠 `starlight_golem_spawner` 方块；`cursed_garden`（6 种 3×3 迷宫切块）、`stranghoul_den` 是 code 型结构，NBT 里没有箱子，`chests/cursed_garden` 那张表是代码/feature 放箱，未实测；`portal_ruins` 5 个 nbt 均无箱；副本落地要照 D-053 抄 dimension_type + 自定义 `biome_based` 生成器（非原版 multi_noise，Java 要特判）+ 白名单屏蔽其它结构。
- **Eternal Starlight 内容细目（拆 jar + lang，2026-12-16）**：维度 `dimension/starlight.json` = 自定生成器 `eternal_starlight:biome_based` + 自定 `multi_noise`（3 条河流带 shimmer_river / ether_river / the_abyss，仅海洋）+ 自定 noise settings；dimension_type min_y -64 / height 384 / fixed_time 12900 / 无天光底 ambient 0 / bed 可用 / 有天光；进度链：主世界打 The Gatekeeper（`the_gatekeeper_spawner` 方块）→ 拿 Orb of Prophecy 开 Starlight Portal → 进维度；维度内 3 个 boss：Permafrost（Ashen Snow 层）、Starlight Golem（Golem Forge；Frozen Tube 让它进充电、打掉 Energy Block 破防）、Lunar Monstrosity（点燃才破防）；另有 `boss_landmarks`。箱子表 5 张：`chests/accessories`、`cursed_garden`、`dusk_lockbox`、`golem_forge`、`music_discs`。规模：lang 787 方块 / 365 物品 / 80 实体（20+ 是投射物与召唤物），装备线 Starlit Diamond / Deepsilver / Unrealium / Golem Steel / Starfire（带 smithing 模板）/ Glacite / Amaramber / Thermal Springstone；24 张音乐唱片；玩法钩子：驯 Crystallized Moth、养 Starfire Bird（喂种繁殖出 Starfire）、用 Pungency Stew 雇 Stranghoul 一天、Aurora Deer 撞硬物取角、Aethersent 流星雨事件、Grimstone Golem 召唤；122 条进度指引。boss 掉落：Gatekeeper（图鉴书 + Orb of Prophecy + 四把 Glistering 武器随机一把 + 5–8 煤/金/铁/Seeking Eye）、Starlight Golem（oxidized_golem_steel_ingot + forge 纹饰模板 + oxidized_alloy_furnace + energy_sword）、Permafrost（coldsnap + 锭粒 + frozen_tube）、Lunar Monstrosity（moonring_bow + crescent_spear + wand_of_teleportation + crescent_pendant + twining 纹饰模板），四者都带 `bosses/boss_common`（5–8 抽箭/Seeking Eye/浆果/deepsilver/thermal_springstone/glacite/aethersent）；**无技能树/职业**（与 Grandia 相反），战力靠饰品槽（嵌进装备、槽位看装备、磨光同丢）+ 全套效果（Thermal Springstone 受击点燃 / Glacite 受击冰冻 / Deepsilver 解负面 / Unrealium 免窒息免挤压）+ Flowglaze/Starfire/Pungency Fruit 三条 smithing 升级线 + 双持副手攻击；图鉴书（Glimmering Tablet）与进度讲设定：Starlight 文明造 Golem 反被灭、Freeze→Permafrost、Lunar Monstrosity 与 cursed_garden 囚犯迷宫。
  来源：拆 `eternalstarlight-0.9.2-hotfix+1.21.1-neoforge.jar`（59,963,322 字节）（2026-12-16）
- **Grandia Dungeons**（`grandia-dungeons`，ARR，0.3-beta 2026-06-06，175.0MB，1,131 下载，作者 Mo-Mo，无前置声明依赖）：jar **无 structure/worldgen/loot_table json**，全代码——`ru/grandiarena/dungeons` 227 个类（dungeon 67 / inventory 29 / network 27 / client 25 / system 19 / data 15 / item 15…）；787 条 lang 显示像素地牢式 roguelike：职业/子职业选择屏 + 技能屏、银/金/白金钥匙、未鉴定药水/卷轴/戒指/魔杖/神器、诅咒、背包 I–V、Ankh、陷阱方块 `DungeonTrapBlock`、传送门 `DungeonPortalBlock`、boss 血条 overlay、全屏地图 `GrandiaFullMapScreen`；jar 内 `data/{arphex,cataclysm,simplyswords,epicfight,born_in_chaos_v1}/capabilities` 有集成数据。
  来源：拆 `grandia-dungeons-0.3-beta.jar`（174,926,044 字节）（2026-12-16）
- **Grandia 完善度补充（lang + 类字符串扫描，2026-12-16）**：7 职业（战士默认；刺客/法师/亡灵法师/圣骑士/猎人按条件解锁；召唤师要捡稀有 grimoire）+ 子职业（打完 10 层 boss 选，21 条）+ 每职业 9 个技能点的技能树；楼层制至少 30 层（怪 scaling 档 floor_1_3 / 4_5 / 6_10 / 11_15 / 16_20 / 21_25 / 26_30），boss 层按 `boss_floors_every` 配置、锁出口直到 boss 死，通关开新 run；特殊房 11 种（trap/rune/library/armory/sacrifice_altar/secret/mimic_chest/fire_barrier/poison_gas/frost/locked_treasure）+ vault 保险库 + 交易层 + 6 类 NPC 任务（炼金/铁匠/黑衣僧/迷路冒险者/商人/斥候）；炼金台、铁匠、鉴定/去诅咒/升级卷轴、充能法杖、戒指、12 个神器（B 键主动 + 被动 + 充能冷却诅咒）、dew 露水、Ankh（普通/祝福）重生、6 类专用袋 + 背包 I–V、HUD（HP/饥饿/EXP/护甲/金币/层数）、小地图/全屏地图、挑战、多人死亡观战（其他人活着 run 继续）；jar 里只有 `neoforge` required（`[21.1.233,)`，本机 21.1.268 满足）+ minecraft，Epic Fight 为可选兼容（`data/{epicfight,cataclysm,arphex,simplyswords,born_in_chaos_v1,...}/capabilities/weapons`）；**不是维度**：楼层竖排生成在同一个世界里（`FLOOR_SPACING`/`FLOOR_Y`/`AREA_SIZE`/`FLOOR_GENERATION_ATTEMPTS`、连通性校验失败重试），入口是 `DungeonPortalBlock`，提示语 superflat_hint 建议超平坦（mod 会把 run 搬进自家地牢）。
- **Trek**（`trek`，MIT，B0.6.2 2026-06-16，12.5MB，1,313 万下载，无依赖）：903 个结构 nbt（合计 10.8MB，最大 `trek/structure/overworld/very_rare/coves/coves_1.nbt` 743KB）+ 141 个 worldgen 结构 + 104 张 loot 表（overworld 93 / pillagers 7 / village 4）——量大但基本是中小建筑，不是大型地牢，无 boss 类。
  来源：拆 `trek-B0.6.2.jar`（12,461,621 字节）（2026-12-16）

**维护度核对（2026-12-16，Modrinth `/members` + `/version` + GitHub API）**

| mod | 团队 | 1.21.1-nf 版本（跨期） | GitHub | 结论 |
|---|---|---|---|---|
| Eternal Starlight | 3 人（Artist/Lead Programmer/Artist） | 46 版（2024-08-09 → 2026-11-30） | 128 star，push 2026-11-30，3 open issue，MIT | 最放心 |
| Deeper and Darker | 4 人（含 Lead Forge/NeoForge Dev） | 6 版（2024-08-21 → 2026-06-05） | 107 star，push 2026-12-16，AGPL-3.0 | 团队稳，1.21.1 内容薄（1 结构） |
| ArPhEx | 1 人 | 20 版（2024-12-22 → 2026-12-13） | 仓库 `Vllaxa/arthropod` **最后 push 2024-04-07**、2 star、11 open issue → 源码不同步，MIT 兜底打折 | 单作者但发版勤 |
| The Graveyard | 1 人（finallion） | 2 版（2026-10-22/27） | 11 star，push 2026-10-27，GPL-3.0，5.76M 下载 | 同作者还做 Occupied Villages / Ghost Crews / Zombie Sieges |
| BoMD Forge | 1 人（CERBON） | 4 版（2024-12-20 → 2026-07-17） | 6 star，push 2026-08-19，LGPL-3.0，4.92M 下载 | boss 竞技场向 |
| Dimensional Dungeons | 1 人 | 1 版（2026-01-13） | 18 star，push 2026-12-02，ARR，1.2M 下载 | 仓库活、发版慢 |
| Dungeon Descent | 1 人 | 2 版同一天（2026-08-21），之后没动 | 无仓库、无 issue、935 下载、4 关注，ARR | 和 Grandia 同类单人风险 |
| MVS | 2 人 | 26 版（2024-10-13 → 2026-12-09） | 7 star，push 2026-12-09，9.54M 下载 | 130+ 结构但多是中小建筑 |
| Mowzie's Mobs | 4 人 | 6 版（2025-06-19 → 2026-03-15） | GitHub 仓库 404（搬家/私有），自定义许可 | 非开源 |

### 灾厄营地（illager_campsite）箱子来源（2026-12-17 解包 WDA jar）
- 9 个池箱：`supply` 4（street_2 1 / street_3 1 / street_4 2）、`map` 1（**只在 `illager_campsite_street_6_main`，它是 `illager_campsite_start` 池唯一元素 = jigsaw 起始块、必生成**）、`tent` 4（tent_0 2 / tent_1 1 / tent_2 0 / tent_3 1；帐篷由街道模板的 `campsite_tent` 关节挂 `illager_campsite_tents` 池）。
- 铁锭唯一来源 = 地图箱那一池（`rolls 1–2`，木炭 8–24 / 煤炭 8–24 / 铁锭 8–16 权重各 1）→ 「局里铁锭 ≥4」约 44%（P(rolls=1)×1/3 + P(rolls=2)×(1−(2/3)²)=1/6+5/18）。
- 量最大的两种：羊毛（tent 表，单箱期望 ≈9.56，4 箱池计 4.40/箱）、小麦（supply 表 pool3 权重 20/72，池计 4.72/箱）。地图箱末尾还有 `minecraft:loot_table → chests/pillager_outpost`（原版表，未折算进 `wda_perchest.json`）。
  来源：解包 `DungeonsArise-1.21.1-2.1.68-release.jar`（structure nbt 的 jigsaw/LootTable + loot_table json；2026-12-17）

### 灾变物品在 prices.json 的覆盖（2026-12-17 对 jar + 表核对）
- `prices.json` 910 条里 `cataclysm:` 只有 18 条，其中 4 条是通配：`*_bucket` 420 / `*_head` 1400 / `*_skull` 1400 / `cursium_*` 6200 / `ignitium_*` 6200（另 14 条是单件：abyssal_egg 5200、amethyst_crab_meat 140、amethyst_crab_shell 280、black_steel_ingot 980、coral_chunk 320、crystallized_coral 1300、crystallized_coral_fragments 260、koboleton_bone 120、monstrous_eye 1600、sticky_gloves 900、strange_key 3600、void_core 4800、void_jaw 320）。
- 灾变 jar 的 item 名（`lang/en_us.json` 的 `item.cataclysm.*` ∪ `models/item/*.json`，含 `.desc` 等非物品键）约 385 个，落到价目表上的约 56 个 → **绝大多数无价**：全部 boss 武器（the_incinerator、void_forge、cursed_bow、wrath_of_the_desert、soul_render、zweiender、astrape、ceraunus、brontes、coral_bardiche、wither/void_assault_shoulder_weapon…）、锭（ancient_metal_ingot、enderite_ingot、witherite_ingot、black_steel_nugget…）、Curios 饰品（ring_of_grudged、belt_of_monstrosity、vitality_ankh、berserker_soul_amulet、chitin_claw、gauntlet_of_guard/maelstrom/bulwark…）、建筑/装饰方块（azure_seastone 全族、obsidian_* 装饰、chorus_* 木、purpur_tiles…）、boss 蛋、音乐唱片。
- 实现在 `PriceTable.lookup` 找不到就返回 0 → `unitSell` 0 → `isSellable` false：回收口不显示、不能卖，提示框也不显示「回收 N」（`TooltipEvents` 同样过 `isSellable`）。
- 这 18 条**不是自己定的**，是原样抄 LootRun 1.0.6 自带的 `BASE_MATERIAL_PRICES.md`（本机副本在 `mcpack-dev/lootrun-reference/BASE_MATERIAL_PRICES.md`，同内容在 `price-baseline/BASE_MATERIAL_PRICES.md`）：black_steel_ingot 980、void_core 4800 都是那张表里逐项列的；`cursium_*`/`ignitium_*` 6200 = 那张表「Rarity Floors」的 tier 6 地板（90/220/900/2800/6200/12000）当兜底通配（原文 "Any `cataclysm:ignitium_*` or `cataclysm:cursium_*` fallback"），所以块、锭、胸甲同价 6200——它是兜底值不是锭价。同一张表里同族的 `iceandfire:dragonsteel_*_ingot` 是 4900。
- 口径差：LootRun 那张表写的是 **unit sell value**（直接卖价），我们把它当「价值」又乘了一次 0.5 回收（D-065）→ 980 实际回收 490、4800 实际回收 2400、6200 实际 3100。
  来源：`mcpack-dev/price-baseline/{anchors.json,BASE_MATERIAL_PRICES.md}`、`lootrun-reference/BASE_MATERIAL_PRICES.md` 对照（2026-12-17）。

### 灾变 3.33 装备/武器数值（2026-12-17 拆 jar：javap `Armortier`/`ModItems`/`CMCommonConfig$*`）
- 盔甲材质（护甲点 头/胸/腿/靴，韧性，击退抗性，附魔能力，耐久倍率）：**ignitium（腾炎）6/11/9/6=32，4.0，0.15，15，45**；**cursium（咒魂）5/10/8/5=28，4.0，0.05，15，45**；crab 4/9/7/4=24，2.0，0.10，25；bone_reptile 6/11/7/4=28，2.5，0.25，15，35。对照原版下界合金 3/8/6/3=20，3.0，0.10，15，37；钻石 3/8/6/3=20，2.0，0，10（下界合金附魔能力 15 同腾炎/咒魂）。耐久 = 倍率 × 部位基数（11/16/15/13）：ignitium 头 495 胸 720 腿 675 靴 585；cursium 同；bone_reptile 385/560。腾炎鞘翅胸甲也用 45 倍（720）。盾：azure_sea_shield 514、black_steel_targe 840。
- 武器基础（attackDamage / attackSpeed，原版下界合金剑 8 / 1.6、钻石剑 7/1.6）：the_incinerator 14/1.4；soul_render 15/1.05（幻影戟 12）；brontes 13/1.0（风暴 10、范围 1）；void_forge 13/1.0（符文 7，CD 100t）；infernal_forge 13/1.0（CD 80t）；astrape 10.5/1.4（投掷 11、范围 2、CD 60t）；ceraunus 16/0.7（波 6、CD 150t）；gauntlet_of_guard 11/1.6；annihilator 8.5/1.6；immolator 8.5/1.6（CD 250t）；meat_shredder 8.5/1.4；tidal_claws 8/1.6；cursed_bow 箭伤 8（一弓 3 箭）；wrath_of_the_desert 7.5×3。
- 盔甲特效（lang zh `.desc`）：cursium 头 幽灵视觉（按头盔键标记墙后实体，默认 C）；胸 死亡回 7 血 + 5 秒无敌，之后削弱 6 分钟不能再触发；腿 低概率免伤（弹射物更高）；靴 减摔伤 + 按键后跳（默认 V）；ignitium 头 按键上炽热烙印（默认 C）；胸 可与鞘翅合；腿 灼烧攻击者；靴 熔岩行者（岩浆上走）；monstrous_helm 半血以下自动爆炸击退。
  来源：`L_Ender's Cataclysm 1.21.1-3.33.jar` 字节码 + `lang/zh_cn.json`（2026-12-17）；键位默认值 2026-12-18 用 javap 核 `ModKeybind`（旧记「按 G」是抄来的、与 3.33 字节码不符）。

### 灾变玩家能力怎么触发：盔甲走 4 个自定义键位，武器走右键（2026-12-18 拆 jar 核实）
- 灾变注册 4 个 `KeyMapping`（`ModKeybind`，分类 `key.categories.cataclysm` zh「灾变能力键位（Cataclysm）」）：`key.cataclysm.ability` **V**(86)、`helmet_ability` **C**(67)、`chestplate_ability` **Y**(89)、`boots_ability` **V**(86)（`KEYSYM` 键码，javap 核过）。
- 实际被 `consumeClick()` 消费的只有 3 个：`helmet_ability` → `Ignitium_Armor` / `Cursium_Armor` 头盔；`boots_ability` → `Cursium_Armor` 靴子；`chestplate_ability` → `Bloom_Stone_Pauldrons`（花岩肩甲）。`KEY_ABILITY`（V）在整个 `com/` 下只出现在 `ModKeybind` 与 `ClientSetup.registerKeybinds`，没有任何物品类消费 → 目前空挂。管线：客户端 `inventoryTick` 里 `consumeClick()` → `MessageArmorKey(equipmentSlot, playerId, typ=5)` → 服务端 → 物品 `onKeyPacket(player, stack, typ)`。
- 键位能力 4 件（数值来自 `onKeyPacket` 字节码）：**腾炎头盔** C — 以自己为中心 `AABB.inflate(16)` 内所有 LivingEntity（不含自己、队友也中）挂炽热烙印 160t（8 秒），已有烙印则等级 +1（夹 0..2），头盔冷却 300t（15 秒）；**咒魂头盔** C — `inflate(24)` 内除自己外全挂发光 160t（8 秒），至少命中 1 个才进冷却 200t（10 秒），无视线遮挡判定（desc 说"墙壁后方"其实就是 AABB 扫）；**咒魂靴子** V — 要求 `onGround()`，给 `deltaMovement` 朝背后水平 1.8 速度弹一下，冷却 200t（10 秒）；**花岩肩甲** Y — 绕自己一圈 8 个方向各发一枚紫水晶簇（角度 i·π/4）打实体的伤害弹，冷却 240t（12 秒）。其余盔甲全是被动（咒魂胸甲复活、咒魂腿概率免伤、咒魂靴减摔伤、腾炎靴熔岩行者、腾炎腿灼烧攻击者、腾炎胸接鞘翅、monstrous_helm 半血爆炸）。Curios 饰品 11 件无键位。
- 武器/手甲类技能全走原版 `use()`（右键/长按右键）：the_incinerator 长按右键 3 秒充能后松手、soul_render 长按右键冲刺、gauntlet_of_bulwark 按住蓄力松开冲锋、gauntlet_of_maelstrom 右键虚空漩涡、ceraunus / astrape 右键投掷、brontes 长按右键投掷、immolator/annihilator 双持蓄力 2 秒；`ancient_spear` 是左键（`ILeftClick`）发射小型沙尘暴。
- **和 glyphcast 的键位相撞 → 已用钥匙门处理（D-140，2026-12-18）**：glyphcast 的「脱手/取消」默认也是 **V**（见上 Drawn Magic 一条），与灾变的 `boots_ability` 同键；原版允许一个键挂多条绑定、各 KeyMapping 都会 consumeClick → 会两边一起响。现在 `world_rule_keys.json` 有 `"cataclysm": ["cataclysm:strange_key"]`（怪奇之钥），没激活 `cataclysm` 时三件盔甲的 `onKeyPacket` 被 `MixinCataclysmArmorKey` 直接 cancel（两端都挡）；9 条灾变副本 `worldRule=cataclysm`。`KEY_ABILITY` 空挂键没动。
- **世界规则之钥门对灾变的覆盖范围**：只挡键位技能（`onKeyPacket`）；灾变武器/手甲的右键 `use()`、`ancient_spear` 左键、Curios 饰品被动都不在门上（`WorldRuleGate`/`SpellCasterMixin`/`DrawingGateMixin` 仍是 glyphcast 专有）。
  来源：解包 `L_Ender's Cataclysm 1.21.1-3.33.jar`（javap `ModKeybind`/`ClientSetup`/`Ignitium_Armor`/`Cursium_Armor`/`Bloom_Stone_Pauldrons` + `lang/zh_cn.json` + items 目录 `use()` 扫描）＋ dungeon-manager 源码 `worldrule/`（2026-12-18）。

### 灾变没有官方世界观文本（2026-12-17 查）
- `L_Ender's Cataclysm 1.21.1-3.33.jar` 的 `assets/cataclysm/lang/zh_cn.json` 730 条：`item.cataclysm.*.desc` 全是机制/用法说明，`advancements.cataclysm.*` 42 条只有成就标题 + 一行「找到/击败 XX」，**没有任何世界观/lore 长文本**；jar 内无 wiki/patchouli/book 类文件。
- 官方 wiki（lendercataclysm.wiki.gg）的结构页/ boss 页是数据表 + stub（Cursed Pyramid 两行话、Ancient Remnant 只有数值和攻击名），也没有 lore 章节。
- 能借的官方味只有成就标题，例：acropolis「为什么在天上？」、kill_monstrosity「损坏的下界战争机器」、kill_remnant「死亡自有来路」、kill_all_bosses「灾变行者」。
- 全网也没现成故事：MC百科 `class/5214` 的「游戏设定」4 条是机制资料（饰品栏槽位 / 远程保护 / 动态减伤 / DPS 限制）；TV Tropes 页只有 tropes 条目（如「末影守卫是潜影贝驾驶的机甲」）；namu.wiki 结构/Boss 页是数值攻略 + 少量粉丝推测（脚注写「In fandom...」）；CurseForge 页只有一句「Discover mythical structures...」；WDA 是纯结构包，没有任何故事文本。
  来源：解包灾变 3.33 jar + 查 mcmod / tvtropes / en.namu.wiki / wiki.gg / CurseForge（2026-12-17）
- **网友二创只有英文侧、且是视频**：YouTube 频道 The Theory Crafters（@CraftingTheories）的「Game Theory」系列做了 7 条灾变故事向解读（每个 boss 一条，5–8K 播放，2025 年前后）：卫城/斯库拉 `O6ANxXWZ0Ak`、沉沦之城/利维坦 `PXw40rhYzJ0`、诅咒金字塔/远古遗魂 `-6z9QHz31f0`、苦寒监牢/咒翼灵骸 `iqTO7DfDcAM`、废弃堡垒 `bFKTWKiuQ8U`、古代工厂 `6CnrMOHqiDQ`、十字军/斗士 `TRjT7o270Fc`；是把现实神话 + 模组设定缝起来的粉丝考据，非官方。缺紫水晶巢、灵魂锻造厂两条，中文侧无剧情二创（B 站只有攻略实况）。
  来源：YouTube 频道页与播放列表抓取（2026-12-17）


### 现有 prices.json 的审计发现（2026-12-17 复跑 gen_prices.py 与现表比对）
- **锻造模板被复制配方自举**：锚点 `netherite_upgrade_smithing_template` = 850，表里却是 4289（21 条 `*_armor_trim_smithing_template`/`netherite_upgrade` 落在 4284–4547，锚点全是 850）。根因：`gen_prices.py` 的 `ingredient_value` 每次都传新的 `set()` 给 `unit_value`，`visiting` 防环形同虚设；复制配方「1 个模板 → 2 个同款模板」里输入含输出自身，于是自己给自己推高价。
- 连带：每件下界合金装备 smithing 都含 1 个模板（4289）→ 现表 头盔 12124 / 胸 14064 / 腿 13417 / 靴 11477 / 剑 10185；按模板 850 重算应为 8340 / 10280 / 9634 / 7693 / 6410。
- `generatorgalore:*_generator_64x` 表内 45 万–110 万（8x 为 2.5 万–13.7 万）——64 倍乘法的产物，表内存在但不在商店。
- 灾变 3.33 配方共 210 条：156 个有中文名的物品里 161 个有配方出口、92 个没有（掉落/饰品/武器/蛋/唱片…）。锭类（ignitium/cursium/witherite/ancient_metal/enderite）在表里无锚点就推不出来（配方只有 block↔9 ingot 的自环）。
  来源：`gen_prices.py` + `mcpack-dev/price-baseline/cataclysm-pricing-draft.md` 复跑（2026-12-17）。


### 2026-12-17 价格表改版落地（D-097）
- `prices.json` 911 → 964 条（灾变 101 条；`cataclysm:` 通配 `*_head/*_skull/*_bucket/cursium_*/ignitium_*` 全部删掉换逐条价）。
- 锻造模板 21 条 4284–4547 → 850；下界合金 9 件重算（头 8341 / 胸 10281 / 腿 9634 / 靴 7694 / 剑 6403 / 斧镐 7052 / 铲 5758 / 锄 6405）；generatorgalore `netherite_generator` 12726、`diamond_to_netherite_upgrade` 10037；删 `generatorgalore:*_8x`、`*_64x` 30 条。
- 脚本 `mcpack-dev/price-baseline/apply_cataclysm_prices.py`（锚点 + 数值公式 + 自写配方求解：锚点优先、深度 8、防环，系数同 gen_prices）；表 `cataclysm-pricing.md`；备份 `prices.json.bak-before-cataclysm-2026-12-17`。
- `mcpack_economy-1.0.0.jar` 56,778 字节 md5 `994e794a49b230b43d8846c96453e681` 已部署实例 mods；`tools/launch-instance.py` 起到主菜单，日志 `prices loaded bundled: 964 entries` / `init: 964 prices, 18 shop goods`，无新报错。
  来源：实跑（2026-12-17）。
- 方块工坊（BuilderMCP）经 MCP `import_resource_pack` 已导入实例 `mods/` 两个 jar：`DungeonsArise-1.21.1-2.1.68-release.jar`（blockStateCount 0，结构 mod 无自方块）、`L_Ender's Cataclysm 1.21.1-3.33.jar`（blockStateCount 138，`search_palette mod_id=cataclysm` 返回中文名如 深渊之卵/深渊祭坛）。`get_scene` 的 `resourcePacks` 两项 `loaded:true`。
  来源：实测（BuilderMCP MCP 工具调用，2026-12-17）。
- 方块工坊又经 MCP `import_resource_pack` 导入我们自己两个 mod 的 jar：`mcpack_economy-1.0.0.jar`（blockStateCount 1，`mcpack_economy:shop_terminal` 商店终端，有 `facing` 四向）、`dungeon-manager-1.0.0.jar`（blockStateCount 4：`dungeonmanager:raid_portal` 副本终端、`pod_hull` 撤离舱装甲、`pod_glass` 撤离舱观察窗、`grave` 墓碑，无 properties）。两端 `search_palette` 实测返回中文名。
  来源：实测（BuilderMCP MCP 工具调用，2026-12-17）。
- 方块工坊已导入 1.21.1 客户端 jar `versions\1.21.1-NeoForge_21.1.268\1.21.1-NeoForge_21.1.268.jar`（26.8MB，blockStateCount 1062，在列表里位于我们 mod jar 之下=低优先级）；导入后 `render_block_states` 渲染 `mcpack_economy:shop_terminal` 出的是正常纹理模型（红棕像素块、顶面一点青绿），不再是紫黑棋盘格——原版模型/纹理靠客户端 jar 提供，不导入就没有。
- **方块工坊本机信息（2026-12-17）**：应用路径 `C:\Users\Administrator\AppData\Local\Programs\BuilderMCP\buildermcp.exe`（启动后自动监听 127.0.0.1:38741，后台起即可）；MCP 走 Streamable HTTP（POST `/mcp`，initialize 拿 `Mcp-Session-Id` 头，之后每请求带该头，SSE 回 data:）。MCP 设置对话框在状态栏右下「MCP 读写」点开，里面「允许 MCP 导入资源包」复选框**默认关**，要勾上才允许 `import_resource_pack`（勾完 session 会掉，要重新 initialize）。已导入 `eternalstarlight-0.9.2-hotfix+1.21.1-neoforge.jar`（存 `mcpack-dev/eternal-starlight-staging/`，blockStateCount 790，`search_palette mod_id=eternal_starlight` 返回中文名如 渊焰/深渊间歇泉/星火鸟舍/蓄能箱）；`test_jigsaw_generation` 要 `datapack_path` 指向解出 `data/` 的目录（已解到 `eternal-starlight-staging/datapack/`）+ `structure_id: eternal_starlight:golem_forge`，预览截图存 `eternal-starlight-staging/golem_forge_preview.png` / `_angled.png`；**内部观看**用 `set_camera` 传 `projection: perspective` + `position`/`target` 放到房间坐标里（golem_forge 预览的 boss 房在 x/z -12..12，相机 [0.5,5.5,10.5]→[0.5,4,-6.5] 能拍到内部，截图 `golem_forge_inside1.png`）；视图菜单只有 网格/聚焦建筑/斜视角/等轴视角/透视或正交投影，没有剖面选项；鼠标操作 = 中键拖动旋转、右键平移、滚轮缩放（视口底部提示），切到透视投影后滚轮往里推可进建筑内部。

### Better Combat（近战战斗 mod）事实（2026-12-17 查）
- Modrinth 项目 `better-combat`（作者 ZsoltMolnarrr），1.21.1 NeoForge 最新 release 为 `2.4.0+1.21.1-neoforge`（2026-07-14 发布；文件 `bettercombat-neoforge-2.4.0+1.21.1.jar`，1,045,389 字节，sha1 `bacbc8c86671663e9998b141c5732250c1f4d4fb`），许可 LicenseRef-All-Rights-Reserved（ARR，原样装不加改），Modrinth 下载 1806 万。
- 必选前置两个：`cloth-config`（Cloth Config API，LGPL-3.0；neoforge 1.21.1 最新 `15.0.166+neoforge`，2026-12-13 发布，`cloth-config-15.0.166-neoforge.jar`，1,164,704 字节，sha1 `f884a24fd4ff2f6ad94bc6524e5a03611f4eeb28`）与 `playeranimator`（playerAnimator，MIT；1.21.1 最新 `2.0.4+1.21.1-forge`，beta，2025-12-28，`player-animation-lib-forge-2.0.4+1.21.1.jar`，203,149 字节，sha1 `05be8ddcc78532b9a5520c718edc6c971cd0057c`）。
- 功能（Modrinth 项目页）：挥砍/突刺/重砸动画、按武器碰撞盒判定命中（不用瞄像素）、起手（upswing）阶段、武器连招、任意单手武器双持（攻击键交替主副手）、横扫重做（多目标递减，要满伤需横扫之刃附魔）、按住攻击键连击、挥刀穿草。服务端配置在 `config/bettercombat/server.conf`（新版实际生成 `config/bettercombat/server.json5`）。跟「也改同一套机制」的 mod（如双持类）不兼容，项目页自述。
- 配置（启动到主菜单后实测生成，`config/bettercombat/`）：`client.json5`（isHoldToAttackEnabled/isMiningWithWeaponsEnabled/isSwingThruGrassEnabled true，isHighlightCrosshairEnabled true，isDebugOBBEnabled **true**，weaponSwingSoundVolume 100，weaponTrails 相关）、`server.json5`（upswing_multiplier 0.5、allow_fast_attacks true、attack_interval_cap 2、allow_vanilla_sweeping false、allow_reworked_sweeping true）、`fallback_compatibility.json`（按 item id 正则猜武器的预设：claymore/great_sword→bettercombat:claymore，war_hammer/maul→hammer，scythe→scythe，halberd、glaive、spear、lance、anchor、battlestaff、claw、fist/gauntlet、trident/javelin 等；blacklist_item_id_regex = pickaxe）、`weapon_trails.json`。
- 来源：Modrinth API 项目与版本接口（2026-12-17 查）+ 实例启动日志与生成配置（实测，并写入 `knowledge/decisions.md` D-107）。

### Epic Knights（magistuarmory）事实（2026-12-17 查）
- Modrinth `epic-knights-shields-armor-and-weapons`（作者 Magistu，modid `magistuarmory`），1.21.1 NeoForge 最新 10.17（2026-10-18，`epic-knights-1.21.1-neoforge-10.17.jar`，2,818,926 字节，sha1 对过），ARR（All Rights Reserved），1.79M dl。前置：Architectury API ≥13.0.8（必需）、Cloth Config ≥15.0.128（必需）；可选 Epic Fight [21.15.2,)。jar 内 229 条 `data/magistuarmory/weapon_attributes/*.json`（Better Combat 用）、zh_cn 845 条（479 个 item key）、422 个配方文件、11 张 loot 表。
- 内容：武器 20+ 种（每个材质一套：wood/stone/iron/gold/diamond/netherite + 自带 steel/bronze/silver/tin/copper）如 bastardsword、claymore、zweihander、estoc、heavymace、morgenstern、heavywarhammer、lucernhammer、lochaberaxe、guisarme、pike、ranseur、concavehalberd、chivalrylance、ahlspiess、shortsword、katzbalger、stylet、flamebladedsword…；盔甲十几套（gambeson/chainmail/crusader/gothic/maximilian/knight/jousting/cuirassier/lamellar/platemail/brigandine/kastenbrust/xivcenturyknight/wingedhussar…）；十几种盾（kite/round/heater/pavese/target/elliptical/rondache/tartsche/buckler/heatershield…）；3D 头盔/羽饰/王冠/角/披风情饰、马铠、长弓/重弩、旗帜纹章 pattern。钢 = 高炉烧铁锭。
- 机制（GeneralConfig）：special weapon effects（armorPiercing / attackReach / laceration / lanceCollision / twoHanded / weaponBlocking）与 `disable*` 开关；**装了 Epic Fight 或 Better Combat 时 `disableAttackReach`、`disableLanceCollision` 自动按 true**（`EpicKnights.checkBetterCombatOrEpicFightInstalled()`）。
- **怪物穿装备的生效范围（反编译 10.17 `util/MobEquipment`、`MobEquipmentHelper`、`event/CommonEvents`）**：`LifecycleEvent.SERVER_STARTING` 时调 `MobEquipment.setup(server)` 解析 `config/epicknights/mobs_equipment.json5` 的 `equipments[]`（每条空格分隔：实体 id / 物品 id / 维度 id / 纯数字 = 该条 chance，默认取 `equipChance` 0.5）；维度 token 只有 `server.getLevel(ResourceKey.create(DIMENSION, id)) != null` 才认（**只认启动那一刻已存在的维度**），一条里没解析出维度就落回 `server.getAllLevels()`（启动时的 overworld/nether/end）；**表格按 (实体类型, 维度) 建，`EntityEvent.ADD` 时 `MobEquipmentHelper.equip` 查表**，门槛 `equipMonsters`（true）且 `equipMonstersOnlyIfHard`（true，我们锁困难所以过）。→ 结果：**默认配置只对主世界/下界/末地的 zombie/skeleton/piglin_brute/zombified_piglin/wither_skeleton 生效，我们运行时建的 `dungeonmanager:raid_N` 维度不在表里，副本怪默认不会穿**；没有通配符/正则，配置里写 `dungeonmanager:raid_1` 启动时维度不存在也认不出。想按副本开关只能 dungeonmanager 自己做（pool.json 字段 + 副本维度 spawn 时按槽位随机穿，chance 逻辑照 MobEquipmentHelper.setRandomItemSlot：每槽 `rand.nextInt((int)(n/chance)) < n` 才给）。
  来源：Modrinth API（2026-12-17）+ 反编译 epic-knights-1.21.1-neoforge-10.17.jar 的 MobEquipment / MobEquipmentHelper / CommonEvents（vineflower 1.10.1，2026-12-17）。

### The Lost Castle（tlc，中世纪大城堡）拆包实测（2026-12-17，jar 2.1.0 1.21.1 neoforge）
- Modrinth `the-lost-castle`（作者 End Remastered 原班，LGPL-3.0，6.18M dl，`tlc-neoforge-1.21.1-2.1.0.jar` 551,284 字节 sha1 `419b6f9c…`）；结构 id `tlc:lost_castle`（自定义 structure type `tlc:lost_castle`，start_pool `tlc:lost_castle/start_pool`，jigsaw size 30，max_distance_from_center 128，project_start_to_heightmap WORLD_SURFACE_WG，biomes `#tlc:has_structure/structure_lost_castle_biomes` = taiga/sunflower_plains/snowy_taiga/snowy_plains/plains/old_growth_spruce_taiga/old_growth_pine_taiga/meadow/#is_forest）。
- 尺寸（读 NBT 的 size）：9 个拼块拼成 3×3 网格——单块 23–48 宽 × 48 高 × 24–47 深；按列/行相加约 **95 宽 × 48 高 × 128 深**（NBT 总 1.48MB，最大块 castle_mr 268KB）。比 WDA 大档（mechanical_nest 228×227）小一档，比 Grim Kingdoms 那种单模板 48³ 的城堡大。
- 内容：8 张箱子 loot 表（biblio/dungeon/food/hided/house/lab/throne/treasure）；3 个敌对生物模板（evoker/vindicator/witch）；另有一个 `tlc:lost_castle_map` 制图师地图（副本里用不上）；无刷怪笼 json。
- 来源：Modrinth API 版本接口 + jar 拆包（zipfile 读 structure/pool/tag/json、NBT 读 size）（2026-12-17）。

### WDA 没有官方难度评级 / 推荐装备（2026-12-17 查，用户反馈难度 2 穿铁套打不过）
- `DungeonsArise-1.21.1-2.1.68-release.jar` 的 lang 两份（en_us 119 条 / zh_cn 105 条）只有结构名和探险家地图名，没有难度、tier、推荐装备文案；mod 本身无 config、无 patchouli 手册。作者不给每个结构标难度。
- 第三方攻略（minecraft-guides.com When Dungeons Arise 页，标 1.21.1 2.1.68、2026-11-23 更新）只有三句粗口径：六个小结构（abandoned_temple / lighthouse / fishing_hut / wishing_well / jungle_tree_house / bathhouse）「quick to clear with Iron gear」；Keep Kayra 与 Shiraz Palace「bring Diamond gear at least」；Mechanical Nest 是主世界最危险、Aviary 是全 mod 最难（末地、推荐鞘翅）。其余结构没给装备档。
- 所以「难度 1–4」全是我们自评的，不是 WDA 自带。池里两处不是 WDA 原样：`merchant_campsite` 进本补刷 3 只敌对铁傀儡（D-087）、`monastery` 的铁傀儡改敌对（D-085）；`mushroom_house` 的 2 只猪灵蛮兵 + 1 只猪灵刷怪笼是 WDA 原数据。
  来源：解包 WDA jar + minecraft-guides.com 页面抓取（2026-12-17）
- **WDA 不全局改怪物数值，改的是模板 NBT 里的预置实体/刷怪笼数据（2026-12-18 解包核实）**：jar 只有 6 个 class（`DungeonsAriseMain` / `WDAStructures` / `WDAGenericStructures` / `ModifiedJigsawPlacement*`），无一引用 `Attributes`/`AttributeModifier`，无 `entity_type` 注册、无 attribute 数据文件，怪全是原版实体；但模板里的 `Attributes` 和 `Health`/`ArmorItems`/`HandItems` 带了自定值——难度 2 池里 `small_blimp` 刷怪笼骷髅 30 血（原版 20，铁靴+链甲腿+皮甲+金斧 / 打火石）、`illager_galley` 卫道士 30 血（原版 24）、`jungle_tree_house` 静态尸壳和骷髅 40 血（各穿链甲套+石斧/弓+金盔）、`illager_windmill` 的掠夺者带药箭、`mushroom_house` 猪灵蛮兵反而被写成 20 血（原版 50）但穿皮/金/链甲、`fishing_hut` 僵尸拿钓鱼竿；全 mod 刷怪笼 SpawnData 里 `Attributes` 103 处、`ArmorItems` 89 处、`HandItems` 86 处。2026-12-18 群内反馈：两人穿原版钻装进难度 2 被打飞（未说进的是哪一本；难度 2 池 7 本 = illager_campsite / illager_windmill / mushroom_house / fishing_hut / illager_galley / jungle_tree_house / small_blimp）
  来源：解包 `DungeonsArise-1.21.1-2.1.68-release.jar`（zipfile + NBT 读模板，2026-12-18）+ 群内反馈（2026-12-18）
- **WDA 装备门槛的社区口径（2026-12-18 查，仍无官方口径，也没逐结构装备表）**：minecraft-guides.com 只有粗话——六个小结构（含 bathhouse / fishing_hut / jungle_tree_house）铁套能清；Keep Kayra、Shiraz Palace 至少钻套；Mechanical Nest 主世界最危险、Aviary 全 mod 最难（需鞘翅）；三艘 Heavenly 要鞘翅或垫脚方块+水桶；Foundry 建议防火。日本个人站「ねこさまの実験場」（2026-12-17 更新）给 38 个结构各打 0–3 星体感难度：3★ = bandit_towers / foundry / keep_kayra / kisegi_sanctuary / mechanical_nest / mining_complex / shiraz_palace / thornborn_towers / aviary，2★ = bandit_village / greenwood_pub / heavenly_challenger / heavenly_conqueror / illager_campsite / illager_fort / illager_windmill / infested_temple / plague_asylum / scorched_mines / small_blimp / mushroom_mines，1★ = abandoned_temple / bathhouse / coliseum / fishing_hut / heavenly_rider / illager_corsair / illager_galley / jungle_tree_house / lighthouse / mushroom_house / mushroom_village / undead_pirate_ship，0★ = ceryneian_hind / merchant_campsite / monastery / typhon / wishing_well。YouTube「When Dungeons Arise Structure Tier List」（40Mdi0kW8Wg）按难度/战利品排、无装备档；9minecraft wiki 的装备准备页是通用套话（钻/下界合金+保护附魔）。
  来源：web 抓取 minecraft-guides.com / ねこさまの実験場（2026-12-18 查）
- **WDA 社区评级汇总表已落盘（2026-12-18）**：`wda-community-ratings.md`——33 个池内 WDA 逐条并列 ねこさま星 / Karat Feng 视频 S–F 档 / 社区要点 / 我推断的参考装备线；另附「社区 vs 我方难度档错位清单」（最明显：bathhouse 我方 5 档 vs 社区 1★、铁套能清）。来源里只有 Karat Feng 一位博主做了全结构 tier list（YouTube `40Mdi0kW8Wg`，2023-04-01，29.3 万播放，35 结构旧版，**评级含收益不是纯难度**）；TierMaker 只有 4 份提交，不采纳。
  来源：见 `wda-community-ratings.md` 来源表（2026-12-18）。
- **旅商营地补刷铁傀儡实测（2026-12-18 群内反馈）**：进本确实刷出 `extraGolems: 3` 的 3 只敌对铁傀儡，但能卡位打死、不算难度 → 战斗难度按原版 0★ 计（1 档）。
  来源：实测／群内反馈（2026-12-18）。
- **WDA 怪数值第二次被反馈「打不过」（2026-12-21 群内）**：用户原话「wda建筑质量很高，但是修改怪物数值太多，我们打不过」——跟 2026-12-18 那条钻装反馈同一个根：血量/护甲写死在模板 NBT 里，不是 WDA 全局改属性。用户这次问的是「有没有其他挑战 mod」，候选与解法记在 `open-questions.md`。
  来源：群内反馈（2026-12-21）。

### 替代/补充 WDA 的结构包实查（2026-12-21，用户要求「不改 WDA，找其他 mod，继续查」）

检索口径：Modrinth API `/v2/search` facets `versions:1.21.1` + `categories:neoforge` + `project_type:mod`，23 个关键词（dungeon / structure / castle / ruins / boss / fortress / tower / temple / catacomb / citadel / labyrinth / worldgen / tavern / keep / palace / crypt / outpost / raid / mobs / enemy / dungeons / adventure / exploration），去重 **514 个项目**，按下载量取前 190 人工筛，**19 个 jar 下载解包**（zipfile + gzip 解 NBT，统计 `data/*/worldgen/structure/*.json` 的 biomes/step/size、模板里 `Attributes` / `ArmorItems` / `HandItems` / `Health` 的写死次数与数值）。判据：**模板里写死血量的数值 = 打不过的真正来源**（WDA 就是这一条，见上）。

| mod | 1.21.1-neoforge | 许可 | 结构 json | 最大单块 NBT | 写死 Health | ArmorItems | 位置 |
|---|---|---|---|---|---|---|---|
| YUNG's Better Dungeons | 5.1.4（2024-12-01） | LGPL-3.0-only | 5（+227 模板） | 31×13×31 | **0** | **0** | 地下（y -50~51） |
| YUNG's Better Mineshafts | 5.1.1 | LGPL-3.0-only | 13（纯 jigsaw，无单块模板） | — | **0** | **0** | 地下 |
| YUNG's Better Strongholds | 5.1.3 | LGPL-3.0-only | 1（15 拼块） | 35×24×43 | 10 处，全 20 | 10 | 地下（y -30~11） |
| YUNG's Better Nether Fortresses | 3.1.5 | LGPL-3.0-only | 1（46 拼块） | 37×32×25 | 7 处（16/20） | 7 | 下界 y 80~100 |
| YUNG's Better Jungle Temples | 3.1.2 | LGPL-3.0-only | 1（10 拼块） | 60×54×51 | 9 处（8/10/30） | 6 | 地表（y -30~-25） |
| YUNG's Better Desert Temples | 4.1.5 | LGPL-3.0-only | 1（20 拼块） | 30×16×30 | 5 处（1/20/**60**） | 5 | 地表（y -24~-4） |
| YUNG's Better Ocean Monuments | 4.1.2 | LGPL-3.0-only | 1（20 拼块） | **115×64×126** | 4 处（14/30/74.1/80＝原版守卫者线） | 4 | 海底（y 54~64） |
| YUNG's Better Witch Huts | 4.1.1 | LGPL-3.0-only | 2 | 15×9×13 | 2 处（10/26） | 2 | 地表 |
| YUNG's Extras | 5.1.1 | LGPL-3.0-only | 0（62 个装饰 nbt） | 13×13×5 | 0 | 0 | 地表 |
| Decubed Dungeons | 1.10.1+mod | CC-BY-NC-SA-4.0 | 12（主题地牢变体） | 23×14×15 | **0** | **0** | 地下（y -55~32） |
| Golem Dungeons | 2.0.9 | LGPL-2.1-or-later | 3（7 拼块：废弃/猪灵/幽匿工厂） | 47×22×47 | **0** | **0** | 地表 0 / 下界 33 / 地下 -27 |
| Dungeon Crawl | 2.3.17 | GPL-3.0-only | 1（纯 jigsaw） | — | **0** | 0 | 地下 |
| Valhelsia Structures | 1.1.2 | Valhelsia 自有许可 | 11（城堡/城堡废墟/塔废墟/forge/沙漠屋/女巫小屋…） | — | **0** | 66 | 地表为主 + 3 个地下刷怪房 |
| Adventure Dungeons | 1.3.1 | ARR | 12（bygonedungeon/coldlair/murkydungeon/trialrooms/ruins…） | 47×31×47 | 21 处（6/20） | 21 | 地下 + 地表废墟 |
| Battle Towers | 1.3.0+mod | GPL-2.0-or-later | 2（主世界塔/下界塔） | 16×8×16 | 2 处 **200** | 2 | 地表 |
| Red's More Structures | 1.1.3 | ARR | 21（塔/神殿/狮身人面/先贤祠…） | 43×48×37 | 140 处（20/24/26 为主） | **138** | 地表 |
| Awesome Dungeon: Ocean | 3.3.0 | ARR | 10（大帆船/护卫舰/海底神殿…） | 48×48×25 | 24 处（5/6/20/24） | 15 | 海底 |
| Formations Overworld | 1.0.5c | ARR | 30（小村舍/塔/神庙/坟场…） | 21×49×21 | 3 处（20） | 3 | 地表 |
| Villages & Pillages | 2.0.1 | CC-BY-NC-ND-4.0 | 1（女巫村） | 15×10×19 | 5 处（10/20/26） | 5 | 地表 |
| WDA: Seven Seas | 1.0.4（2025-10-24，239KB） | ARR | 5（corsair_corvette / pirate_junk / small_yacht / unicorn_galleon / victory_frigate） | —（36 模板） | **71 处**（30×14、40×4、26×8…） | 63 | 海上 |
| Towns and Towers | 1.13.11（前置 Cristel Lib） | CC-BY-NC-SA-4.0 | 47（840 模板） | 76×65×27 | 104 处（>30 只 40×3 / 32×1） | 96 | 地表 |
| Structory | 1.3.17 | Stardust Labs 自有 | 16 | 32×25×40 | 89 处（1 处 100） | 87 | 地表 |
| Explorify | v1.6.6 | ARR | 13 | 25×23×25 | 4 处 | 2 | 地表 |
| Additional Structures | 6.3.2 | ARR-Expanded | **209** | 31×17×31 | 129 处（全 ≤30） | 129 | 地表 |
| Medieval Buildings | 1.1.1 | ARR | 5（fort 68×30×55） | 68×30×55 | 24 处（全 ≤30） | 23 | 地表 |
| The Lost Castle | 2.1.0 | LGPL-3.0 | 2 | 单块 44×48×47（12 块拼 ≈116×46×116） | **8 处（全 ≤30）** | 8 | 地表 |
| Hopo Better Underwater Ruins | 1.2.1b | LGPL-3.0-or-later | 4（shipwreck 系列） | 32×19×31 | 20 处（1 处 50） | 20 | 水下 |
| ATi Structures Vanilla | 1.4.7 | ARR | **55** | **48×48×48** | 1129 处，>24 血仅 **8%**（438 处 20、402 处 24；100 血 12、200 血 7、600 血 2＝精英/boss） | 1118 | 地表 |
| Grim Kingdoms (Vanilla) | 2.0.2+mod | ARR | **65** | **48×48×48** | 1966 处，>24 血仅 **8%**（515 处 20、413 处 24） | 1801 | 地表 |
| Repurposed Structures | 7.5.22 | LGPL-3.0 | **126**（3162 模板） | 38×48×38 | 784 处，>24 血仅 **10%**（321 处 20、178 处 24） | 773 | 地表/地下 |
| Dimensional Dungeons | 203（jar 标 202，1.21.0） | ARR | 0（**代码程序生成**，381 个房间 nbt） | 32×24×32 | 239 处，**>24 血 0 处**（128 处 20、90 处 3） | 248 | 自带维度 |

- **结论一：模板里写死血量的只有 5 个包** —— YUNG 全家（Better Dungeons / Mineshafts / Extras 是 0 处，其余 2–10 处且都是原版线数值）、Decubed Dungeons、Golem Dungeons、Dungeon Crawl、Valhelsia（0 处血量但 66 处怪穿甲）。**这六个是「怪不超模」的干净名单**。
- **结论二：干净的名单里，地表大建筑很少** —— 三个 YUNG 的 0 血量包（Dungeons / Mineshafts / Extras）全是地下或装饰件；Decubed / Dungeon Crawl 也全在地下；Golem 只有废弃工厂在地表（单块 47×22×47、7 拼块）。地表+干净 只有 YUNG 丛林神庙（60×54×51）、沙漠神庙（含 1 只 60 血精英）、海底神殿（115×64×126）。
- **结论三：地表大建筑 + 写死血量/穿甲 = WDA 同一个毛病** —— Red's More Structures（138 处 ArmorItems）、Valhelsia（66 处）、Awesome Dungeon Ocean（15 处）、Battle Towers（塔顶 200 血 boss）都属这类。
- **结论四：YUNG 全系列是 LGPL-3.0**（比 WDA 的 ARR 松，能改数据/结构），但它们的 structure key 在自家命名空间、biome tag 也是自家的（`#betterdungeons:has_structure/...`），入池要往副本维度结构白名单加 key；`start_height` 多为极窄的地下 y 区间，撤离舱还在地表 → 入口问题跟 WDA 的悬空/海底那批同类。
- **结论五：WDA 家族整体都这个毛病** —— WDA 自己的官方海上附属 `DungeonsAriseSevenSeas`（5 艘船）同样是写死怪：30 血 ×14、40 血 ×4、26 血 ×8、63 处穿甲。想在 WDA 谱系里找「低难度」没有出路。
- ~~**结论六：够大 + 怪干净，全批 27 个包里只有 The Lost Castle**~~ **← 已被下面这批推翻，别再用**（当时的样本只覆盖 WDA 系 + 小品结构包，漏了 ATi / Grim Kingdoms / Repurposed 三个多结构大包，是抽样偏差）。原话留档：~~12 块拼 ≈116×46×116，8 处写死血量全 ≤30，敌对模板只有唤魔者/卫道士/女巫，无刷怪笼，LGPL-3.0 可改 loot；次一档 Towns and Towers……「大 + 有新意 + 铁套能打」这三个条件在现成结构包里没有交集~~。
- **结论七（2026-12-21 晚，推翻结论六）**：补拆 4 个大包后数据反过来 —— `ATi Structures Vanilla`（55 结构、最大单块 48×48×48）1129 处写死血量里 **>24 只占 8%**（20 血 438、24 血 402 是主体）；`Grim Kingdoms`（65 结构、48×48×48）1966 处里 **>24 也 8%**（20 血 515、24 血 413）；`Repurposed Structures`（126 结构、3162 模板）**10%**。**「大建筑必然超模」这个说法不成立** —— 超模怪是某些包的作者习惯（WDA、Seven Seas、Red's、Battle Towers），不是大包的普遍属性。注意这三个包的 `ArmorItems` 也接近满配（1118 / 1801 / 773 处），穿甲普遍但血量在原版量级。
- **结论八：`Dimensional Dungeons` 203 是全批最贴「前期过渡副本」的**：结构 json 0 个，靠 `dimdungeons:dimdungeons_chunkgen` 代码生成（`data/dimdungeons/dimension/dungeon_dimension.json` + `build_dimension.json`，空 biome 无 spawners/features），381 个房间 nbt；**写死血量 239 处，>24 的 0 处**（128 处 20、90 处 3）；29 张战利品表本身就带梯度（`chestloot_basic_easy/hard` → `advanced_easy/hard` → `crazy`/`lucky` + `kit_*` 套件）；入口是传送门 + 钥匙充能（`portal_keyhole` / `portal_crown` / `key_charger`）。**许可 ARR**，它自己管维度生命周期（不是我们的「限时 + 不落盘」）——接入要么当独立入口原样用、要么我们这层改。
- **结论九（ATi Structures 逐怪拆核，2026-12-21）**：72 个结构模板里 **1118 只写死血的怪，1118 只全部带甲**（`ArmorItems` 与怪 1:1，没有一只裸怪）。血量：20 血 438 只、24 血 402 只、30 血 16、100 血 12、200 血 7、600 血 2，另有 0.1 血 79（装饰性小生物）。怪种：掠夺者 251、僵尸 224、卫道士 138、骷髅 89、尸壳 68、村民 45。**与 WDA 同档甚至更硬**（WDA 还有不穿甲的怪，ATi 是 100% 穿甲），单本密度也高（marble_chateau 59 只、granite_fort 51 只、fortified_temple 48 只）。
- **结论十（Grim Kingdoms 逐怪拆核，2026-12-21）**：五套群系主题（snowy 32 文件 626 只 / plains 51 文件 429 只 / taiga 37 文件 337 只 / water 13 文件 91 只 / forest 9 文件 62 只），合计 **1545 只写死血的怪**、`ArmorItems` 标记 1801 处（多件甲重复计数）。怪种：僵尸村民 277、掠夺者 174、卫道士 125、僵尸 167、骷髅 93、流髑 61、凋灵骷髅 10、盔甲架 116（装饰）。血量主体 20/24，另有 2/3/5 血小生物与 26/30/34/48 精英。**同为 WDA 档**。
- **结论十一（Golem Dungeons 是关键发现，2026-12-21）**：**0 处写死血量、0 处护甲**——怪是 `modulargolems`（Module Golems 模块化傀儡）的傀儡，用默认数值，不是原版怪也不是自定义怪。**硬依赖 `modulargolems` + `l2library` 两个前置**（mods.toml 里 required）。`data/cataclysm/golemdungeons_config/spawn/*.json` 是**可选的灾变联动配置**（把 ender_guardian / ignis / scylla / harbinger / monstrosity / meknight 做成傀儡派系，可配装备、材质、坐骑权重），我们本来就装灾变 → 这条天然接得上。三座工厂 = 废弃 / 猪灵 / 幽匿，单块 47×22×47、7 拼块，入口方块是 `golem_spawner`（有 activated / charging / victory 三种状态）。
- 本轮仍未核：Trek B0.6.2（MIT，12.17MB，Modrinth 下载超时没下完）；ATi 与 Repurposed 已在本轮补核完。
  来源：Modrinth API 搜索 + 版本接口 + 19 个 jar 解包（2026-12-21），jar 缓存在 `%TMPDIR%/structjars/`

### 第二批素材实查（2026-12-21 晚，用户给 Modrinth / CurseForge 后继续扩搜）

检索口径：Modrinth 按分类 `worldgen` + `adventure` × `versions:1.21.1` × `categories:neoforge` × `project_type:mod` 各拉 200 条（去重 268 个此前未核项目），按下载量排序后人工筛出 53 个结构类，取其中 10 个下载解包（同上一节的方法：逐模板抽 `Health` 并对齐最近实体 id + 数 `ArmorItems` + 读 `size`）。

| mod | 1.21.1-neoforge | 许可 | 结构 | 最大单块 | 写死血怪 | >26 血占比 | 甲 | 位置 |
|---|---|---|---|---|---|---|---|---|
| **MVS - Moog's Voyager Structures** | 5.2.1（前置 `moogs-structure-lib`） | **MIT** | **138** | 47×47×43 | **仅 14 处（10/20/24 全原版线）** | **0%** | 8 | 地表 |
| **MSS - Moog's Soaring Structures** | 2.3.1 | GPL-3.0-only | **48**（浮空） | 48×48×48 | **6 处（16/24）** | 0% | 4 | 浮空 |
| MNS - Moog's Nether Structures | 3.2.2 | LGPL-3.0-only | 67 | 48×41×47 | 109 处 | 28%（30/40/50/80/90/160） | 20 | 下界 |
| MES - Moog's End Structures | 2.2.1 | LGPL-3.0-only | 36 | 48×48×48 | 136 处 | **100%**（30×94、150×18） | 34 | 末地 |
| Tidal Towns | 2.0+mod | ARR | 1（潮汐城镇） | 27×21×27 | **0** | 0% | 0 | 水边 |
| Towers of the Wild Modded | 1.1.5 | ARR | 22（塔） | 18×48×18 | **0** | 0% | 0 | 地表 |
| AdoraBuild: Structures | 2.11.0 | ARR | 107 | 24×18×24 | 189 处 | 19%（50×14、100×2） | 162 | 地表 |
| Philips Ruins | 2.0 | ARR | 17 | 37×31×30 | 139 处 | 34%（60×18） | 101 | 地表 |
| Luki's Grand Capitals | 1.1.3+mod | ARR | 7（巨型首都） | 41×48×41 | 220 处 | **仅 3%**（8×70、20×96、24×18） | **220（全穿甲）** | 地表 |
| ChoiceTheorem's Overhauled Village | 3.6.4 | CC-BY-NC-ND-4.0 | 39 | 24×30×24 | 268 处 | 32%（60×21、100×21） | 268 | 地表 |

- **结论十二：Moog 系是这轮最大的收获** —— `MVS` 138 个结构、368 个模板、最大单块 47×47×43，写死血量的怪只有 14 只且全是原版线（10/20/24），护甲只有 8 处，**MIT 许可可以随便改**；`MSS` 48 个浮空结构、48×48×48、写死血 6 处，GPL-3.0；两者都靠 `moogs-structure-lib`（LGPL-3.0）。**这两个是「量大 + 够大 + 怪原版」第一次同时成立的组合。**
- **结论十三：末地那套不能用** —— `MES` 写死血怪 136 只里 100% 超过 26 血（30 血 94 只、150 血 18 只），跟 WDA 同级；`MNS` 下界 67 个结构里 28% 超 26 血（160 血 4 只），比 WDA 温和但不算干净。
- **结论十四：村庄/首都类要分两种** —— `Tidal Towns`、`ToTW Modded` 是 0 写死血（纯建筑）；`Luki's Grand Capitals` 血量温和（8/20/24）但 **220 只怪全部穿甲**；`CT Overhauled Village` 32% 超 26 血且有 60/100 血精英，村庄里藏着硬怪。
- **挑出来的大型件（2026-12-21，逐结构读 `size` + `step` + 群系 tag，全是 `surface_structures` 地表生成）**
  - MVS（138 结构 / 220 个 nbt / 89 个能对上尺寸）：`red_tower` 41×48×41（`#mvs:is_taiga`）、`ocean_tower` 32×44×30（`#mvs:is_ocean`）、`large_warped_tower` 24×44×30、`mine_with_campsite` 29×15×48、`tree_monument` 37×11×37、`log_ruin` 30×13×30、`castle_ruins` 21×22×18（后五个 `#mvs:is_overworld`）。
  - MSS（48 结构 / 94 nbt / 34 个能对上尺寸，全部 `#mss:has_structure/*` 群系子 tag）：`white_house`、`diorite_house`、`large_tower`、`desert_pyramid`、`leaf_hollow`、`castle_ruin` 40×35×43、`volcano` 48×41×48、`taiga` 45×48×42、`red_sand` 48×35×48、`castle_tower` 29×48×31、`frozen_pond` 36×38×35、`small_tower` 33×48×38。
  - 注意：MSS 是**浮空结构**（soaring，整岛悬在 y 高处），入口不能沿用 `RaidEntranceAid` 的竖井/水淹路线，得单独解决玩家怎么上去。
  - 前面这批里真正的「大件 + 怪原版」综合第一仍是 `The Lost Castle`（116×46×116，8 处写死血全 ≤30）。

### 第三批素材实查（2026-12-24，用户「找更多 mod，可以使用的」，目标是前期战力 + 世界观副本）

检索口径同前两轮：Modrinth API `/v2/search` facets `versions:1.21.1` + `categories:neoforge` + `project_type:mod`，24 个关键词（dungeon / structure / boss / dimension / adventure / rpg / magic / fortress / crypt / labyrinth / worldgen / exploration / realm / abyss / tower / temple / ruins / world / relic / bosses / loot / raid / portal / realm dimension）各拉 200 条 → 去重 **2007 个项目**，挑 22 个不在前两轮名单里的下载 jar 解包（脚本 `%TMPDIR%/modsearch.py` + `struct_probe.py`，jar 缓存在 `%TMPDIR%/structjars2/`）。**写死血 / 穿甲用的是关键词计数（粗口径，只看 `Health` / `ArmorItems` / `Attributes` 出现次数，可能虚高，只作横向比大小）**。

| mod | 1.21.1-neoforge | 许可 | 结构 json | nbt | 战利品表 | 写死血 / 甲 / 属性 | 血值抽样 | 依赖 | 结论 |
|---|---|---|---|---|---|---|---|---|---|
| **MTR - Moog's Temples Reimagined** | 2.1.1（2026-12-09，1.79MB） | **LGPL-3.0-only** | 13 | 128 | 36 | 见下方「更正」（NBT 解析重核：24 个模板的怪里 20 条写高血 / 穿甲） | 10/16/20/26/30/50/90 | `moogs-structure-lib`（**已装**） | 替换原版沙漠/丛林/恶地/下界神庙 + 要塞；`desert_temple` / `jungle_temple` / `badlands_temple` / `nether_temple` / `stronghold`。**不是干净的前期本**（husk 50 血金甲、bogged 穿钻石甲、piglin_brute 90 血下界合金） |
| **Better Archeology** | 1.3.9（2026-10-08，3.1MB） | **MIT** | 27 | 52 | 90 | 15 / 15 / 15 | 3/20 | Resourceful Config + Architectury（后者已装） | 考古主题：`catacombs` / 遗址 / 化石 / 勘探营地，写死血只有 3 和 20 → 前期搜刮本 |
| **The Graveyard** | 4.0.1（2026-10-27，11MB） | **GPL-3.0-only** | 23 | 217 | 185 | 34 / 31 / 1 | 6/10/15/20/45 | GeckoLib（已装）+ **VillagersTradingPlus** | 墓地主题 + 巫妖 boss（`lich_prison` 3.9MB）；有世界观（死灵/墓地），前期到中期过渡 |
| Immersive Structures | 2.2.1c（2026-03-12，0.46MB） | CC-BY-NC-SA-4.0 | 35 | 79 | 19 | 3 / 3 / 3 | 20/21 | 无 | 纯建筑（营地/工坊/飞艇），怪基本原版 → 只能当垫档，没故事 |
| Explorations | 1.6.5（2026-10-23，0.22MB） | CC-BY-NC-ND-4.0 | 10 | 55 | 16 | 1 / 1 / 1 | 20 | 无 | 体量太小（神龛/营地/小神庙） |
| Underground Worlds | 3.0.4（2026-12-17，3.8MB） | CC-BY-NC-ND-4.0 | 12 | 38 | 53 | 3 / 3 / 0 | 20/40 | 6 个可选 | 地下群系 + 地牢（冰地牢/沼泽屋/树屋），带新群系 → 维度模板要另接 |
| Katters Structures | 2.1（2024-11-27，6.1MB） | 自有许可 | 45 | 1087 | 164 | 119 / 113 / 58 | 最高 53 | 2 个可选 | 自带维度 `kattersstructures:deep_blue` + 45 结构（含空中地牢 3.9MB）→ 偏中期 |
| Qraftyfied | 9.1.1（2024-09-05，2.5MB） | CC-BY-NC-4.0 | 57 | 180 | 26 | 234 / 225 / 188 | 大量 | 无 | 超模倾向、2024 年停更，**不收** |
| Wabi-Sabi Structures | 3.0.1（2024-09-13，1.8MB） | CC-BY-NC-SA-4.0 | 83 | 538 | 109 | 209 / 205 / 209 | 最高 50 | 无 | 同上，怪写死属性和甲很多，**不收** |
| Spiral Tower Villages | 0.0.6（2026-12-23，10.6MB） | ARR | 2 | 124 | 46 | 325 / 264 / 264 | 最高 51 | 无 | 只是 2 个村庄，怪全穿甲 → 不收 |
| IDAS（Integrated Dungeons and Structures） | 1.14.0（2026-11-25，14.5MB） | ARR | 93 | 259 | 171 | 866 / 824 / 394 | 大量 | 无 | 单 NBT 可达 123MB、写死血 866 处 → 跟 WDA 同档，**不收** |
| Legendary Monsters | 2.2.4（2026-10-23，44.8MB） | ARR | 25 | 72 | 76 | 311 / 312 / 310 | 20→149.6 | 无 | 全是 boss 竞技场（`space_station` 212MB NBT 炸），怪写死属性 → 是 boss mod 不是前期本 |
| Aether Villages | 1.0.8（2024-11-12，0.65MB） | ARR | 1 | 43 | 3 | 1 / 1 / 1 | 20 | The Aether（已装） | 只 1 个 `olympic_citadel`（单 NBT 48MB），怪原版 → **天境界加一个大建筑** |
| Explore Ruins: The Aether | 1.0.0（2025-08-15，0.15MB） | ARR | 7 | 14 | 4 | 8 / 8 / 8 | 20/35/50 | The Aether（已装） | `valkyrie_library` / `valkyrie_ship` / `small_hellfire_dungeon` / `moa_nest` / 圣石圈 → **天境界小本，体量最小** |
| Deep Aether | 1.1.5.1（2026-03-29，46MB） | LGPL-3.0-only | — | — | — | 未拆 | — | The Aether + TerraBlender + AeroBlender（embedded） | 加天境群系/新内容，**带新群系**（跟 D-240 的 AETHER 维度模板要另接） |
| Mielon's The Sift | 2.0.7（2026-12-22，80MB） | **MIT** | — | — | — | 未拆 | — | GeckoLib（已装） | 新维度「裂缝」：Ichor / sculk / 古生物 / 共魂，**第 5 界的候选** |
| The Twilight Forest（CurseForge 不是 Modrinth） | 4.8.3260（2025-12-24，25.8MB，sha1 `972a93cbd1e4e2bfc32e759434b6643992cff620`） | LGPL-2.1 | 22 | 274 | 未数 | **0 / 0 / 0** | — | 无 | **本轮最大发现**：独立维度 `twilightforest:twilight_forest` + 22 个结构（`naga_courtyard` → `lich_tower` → `labyrinth` / `hydra_lair` / `knight_stronghold` → `dark_tower` → `final_castle`），怪物全是代码定的自有实体（模板里一个 Health 都没写死），自带"打 boss → 解锁下一层"的章节链，LGPL 可改数据。**世界观副本的最佳形态** |
| DivineRPG | 1.10.10.1（2026-12-23，63MB） | 自有许可 | — | — | — | 未拆 | — | 无 | 8 个维度 + 115 怪 + 多 boss，老牌大整合体系 → 体量太大，待议 |
| Advent of Ascension 3 | 3.7.16.1（2026-01-06，139MB） | 自有许可 | — | — | — | 未拆 | — | 无 | 同上，139MB，未拆 |
| Eternal Starlight | 0.9.2（D-133 旧候选） | MIT | — | — | — | 旧查：`golem_forge` | — | 无 | 仍是新界候选，未装 |

- **结论一（前期垫档）**：这轮真正能用、且不用开新界的有三个 —— `MTR 神庙重做`（LGPL、前置已装、0 属性写死、替换原版神庙）、`Better Archeology`（MIT、27 结构、写死血只 3/20）、`The Graveyard`（GPL、23 结构、最高 45 血、自带巫妖）。
- **结论二（世界观副本）**：`The Twilight Forest 4.8.3260` 是「一个界 + 逐 boss 递进 + 自带装备线 + 模板 0 写死属性」的唯一命中，且 1.21.1 NeoForge 有货；代价 = 第 5 个界，要像天境（D-240）那样接维度/世界规则/装备出境口径。
- **结论三（给已有天境界加内容）**：`Aether Villages`（48MB 单建筑）+ `Explore Ruins: The Aether`（7 个天境小结构）+ `Deep Aether`（加群系，接线成本高）——都不开新界。
- ~~**结论四（不收）**：Qraftyfied / Wabi-Sabi / Spiral Tower / IDAS / Legendary Monsters 都是 WDA 同一个毛病~~ —— **这条作废，见下方更正。**
- 未核：DivineRPG / Advent of Ascension / Deep Aether / Mielon's The Sift 的内部数据（只查了版本、许可、体积、依赖）；`The Graveyard` 和 `Better Archeology` 的箱子表还没接经济。
- 来源：Modrinth API（2026-12-24）+ 22 个 jar 解包 + CurseForge 文件页抓取（Twilight Forest 7371728）

**更正（2026-12-24 当天，用 NBT 解析重扫）**：上面那张表的「写死血 / 甲 / 属性」列是**关键词计数**（数 `Health` / `ArmorItems` / `Attributes` 三个字符串出现次数）——两个毛病：① 1.21 的生物属性键是小写 `attributes`，大写数不到；② `Health` 连原版血量的实体也一起数，前面几行拿它当「超模」是错的。改用真 NBT 解析（`%TMPDIR%/nbt.py` + `brief_scan.py`：逐模板读 entities，比原版血量表，统计 hp > 原版 或 ArmorItems 里有真 id 的）重扫结果：

| mod | 模板实体条数 | 超模 / 穿甲条数 | 说明 |
|---|---|---|---|
| **MTR 神庙重做** | 24 模板 / 30 条 | **20 条** | `mummified_sentinel` stray 30 血皮甲、`ancient_pharaoh` husk 50 血金甲、`mossy_crypt_keeper` bogged 16 血金甲、`overgrown_wanderer` bogged 16 血皮甲、`ancient_sentinel` bogged **16 血穿钻石全套**、`ember_acolyte` piglin 26 血金甲、`infernal_warlord` piglin_brute **90 血下界合金胸甲**、`blackstone_warden` piglin_brute 50 血铁甲 → **不是干净前期本** |
| **Better Archeology** | 5 模板 / 11 条 | **0** | 只有 villager / bat / allay / husk 20 / skeleton 20 / creeper 20 |
| **The Graveyard** | 11 模板 / 26 条 | **0** | bat 6（原版）、glow_squid 10、villager 20；自有的 `nameless_hanged` 45 不算（非原版怪） |
| Qraftyfied | 66 模板 / 234 条 | **0** | 全是原版血（villager 13–20、donkey 53 等）→ 之前「不收」**撤回** |
| Wabi-Sabi | 63 模板 / 65 条 | **2** | 只 `king_piglin_brute` / `persistent_armored_brute` 两只穿金甲 → 可收 |
| Spiral Tower Villages | 493 条 | **0** | 自有 `villager_brute` 47–52 血（mod 怪）→ 收 |
| Immersive Structures | 2 条 | **0** | horse 21 |
| Underground Worlds | 7 条 | **0** | iceologer 40 |
| Aether Villages | 1 条 | **0** | — |
| Explore Ruins: The Aether | 8 条 | **0** | moa 35 / valkyrie 50（aether 自有怪） |
| Explorations | 0 条 | **0** | 模板里没实体 |
| IDAS | 1421 条 | **27** | 自有 `forgotten` 60 血 + guard 戴一两件甲 → 可收 |
| Legendary Monsters | 327 条 | **0** | boss 数值全在代码里 → 模板干净但仍是 boss mod |
| **维度候选**（The Sift / Chrono Dawn / Valoria / Dive Into the Abyss / Eternal Starlight） | The Sift 78 模板带实体（0 写死血，全是原版实体）；Chrono Dawn / Valoria / Eternal Starlight / Dive Into the Abyss 模板里 **0 个实体**（怪由代码或自带刷怪点出） | — | 这几本的怪强度**模板里看不出来**，必须进游戏实测 |

- 教训：判断「怪超模」只能 NBT 解析 + 对原版血表（关键词计数会骗人，见 `lessons.md` 第四节）。
- 另查到的数据（同一天）：The Sift 覆盖 3 个原版结构模板（`data/minecraft/structure/ancient_city/city_center_1..3`），装它要确认跟原版古城/白名单不冲突。

### 第四批：新维度（世界观）mod 实查（2026-12-24，暮色森林被否之后）

口径：Modrinth API 筛 `versions:1.21.1` + `categories:neoforge` + `project_type:mod`，6 个关键词（dimension boss / new dimension / realm / boss dungeon / bosses progression / adventure dimension boss）× downloads + newest 各 40 → 去重 134 个，挑 12 个下载 jar 拆（脚本 `%TMPDIR%/dim_probe.py`，jar 在 `%TMPDIR%/dimjars/`）。判据同前：**模板里写死血量 = WDA 那个毛病**；维度 mod 的怪数值写在代码里，这里只算「模板干净」不等于「怪好打」。

| mod | 1.21.1-neoforge | 许可 | 体积 | 下载 | 自有维度 | 结构 json / nbt | 战利品表 | 写死血/甲/属性 | 依赖 | 备注 |
|---|---|---|---|---|---|---|---|---|---|---|
| **Mielon's The Sift 2.0** | 2.0.7（2026-12-22） | **MIT** | 80.6MB | 894,161 | `the_sift` | 27 / 299 | 152 | **0 / 0 / 0** | GeckoLib（已装） | 裂缝维度：Ichor / sculk / 古生物 / 共魂；`abandoned_camps` / `ichor_domes` / `sculkers_lair` / `main_portal` 系列；**本轮最新最热** |
| **Chrono Dawn** | 0.17.1（2026-11-20） | **LGPL-3.0-only** | 16.3MB | 20,965 | `chronodawn` | 12 / 38 | 220 | **0 / 0 / 0** | Architectury（已装） | 时间主题；`master_clock`（boss 房）/ `clockwork_depths` / `entropy_crypt` / `forgotten_library` / `guardian_vault` / `phantom_catacombs` / `desert_clock_tower`；boss 房要钥匙+齿轮、有 boss_room_locked 文案 |
| **Valoria** | 1.1.3（2026-11-18） | CC-BY-NC-4.0 | 37.1MB | 60,595 | `the_valoria` | 22 / 42 | 506 | **0 / 0 / 0** | Curios + GeckoLib（已装）+ Tridot | 亡灵/死灵巫师线：`necromancer_crypt` / `fortress` / `magmatic_halls` / `crypt` / `tower`；boss = necromancer（带专属音乐） |
| **Dive Into the Abyss** | 1.1.4（2026-03-20） | **GPL-3.0-only** | 28.0MB | 6,062 | `wardentools:abyssdim` | 11 / 104 | 98 | **0 / 0 / 0** | 无 | 远古文明沉没的深渊：`ancient_citadel` / `surface_ancient_city` / 5 个神庙（echo / amethyst / citrine / malachite / ruby）+ `ancient_laboratory` 2.9MB |
| **Eternal Starlight** | 0.9.2-hotfix（2026-11-30） | **MIT** | 60.0MB | 792,633 | `starlight` | 11 / 24 | 834 | **0 / 0 / 0** | 无 | D-133 旧候选；`golem_forge` / `cursed_garden` / `boss_landmarks` / `portal_ruins`；Gatekeeper → Orb of Prophecy → 维度 的章节链 |
| Aerial Hell | 0.7.9（2026-11-09） | CC-BY-NC-SA-4.0 | 74.9MB | 47,752 | `aerial_hell` | 15 / 1260 | 625 | 53 / 53 / 53（12–1400） | 无 | 天空维度 + 4 个 boss（mud / lunatic / lilith / golden_nether），有 200/600/1400 血 → 中后期；跟天境撞「浮空」概念 |
| Eternal Tales | 8.3（2026-12-22） | ARR | 146.6MB | 133,568 | 4+（comets / gardens_of_eden / kingdom_of_amber / lands_of_karvat） | 39 / 746 | 3237 | 381 / 331 / 222（最高 70+） | 无 | 大 RPG（技能/任务/boss 召唤商），体量过大、数值写死多 |
| Lands of Icaria | 2.3.1.1-beta（2026-11-12） | 自有许可 | 10.7MB | 15,179 | `icaria` | 24 / 542 | 681 | 6 / 6 / 6（16–128） | **JEI**（未装） | 希腊神话浮空维度，村庄 + 神庙；依赖 JEI 跟我们 EMI 路线冲突 |
| JITL（Journey Into The Light） | 2.2.3（2025-03-09） | MIT | 94.0MB | 12,834 | 4+（boil / cloudia / corba / depths） | 32 / 148 | 729 | 54 / 54 / 52（最高 350） | 无 | 多维度 + 多 boss（okoloo / eudor…），2025 年停更 |
| The Afterdark | 1.1.0（2026-08-13） | LGPL-3.0-or-later | 0.4MB | 289,251 | `afterdark` | 1 / 0 | 0 | 0 / 0 / 0 | 无 | 只有维度 + 一个 `teleport_altar`，没有结构/箱子 → 空壳 |
| Mebahel's Creatures - Draugr Invasion | 4.0.0（2026-12-17） | ARR | 10.1MB | 94,359 | 无（主世界结构） | 17 / 126 | 43 | 21 / 20 / 19（12–42，boss 400） | Mebahel's API + Elder Scrolls Core + GeckoLib | 天际风北欧古墓（`draugr_bastion` / `draugr_crypt` / `dragon_priest_mound`），有龙祭司 boss → 可当主世界结构包但不是「界」 |

- **结论一**：真正「新 + 干净（模板 0 写死属性）+ 1.21.1 NeoForge 有货」的是四个 —— `The Sift`（MIT，最新最热）、`Chrono Dawn`（LGPL，时间主题）、`Valoria`（亡灵线）、`Dive Into the Abyss`（GPL，远古文明）；加上 D-133 的 `Eternal Starlight`（MIT，33 群系 3 boss）。
- **结论二**：`Aerial Hell` / `Eternal Tales` / `JITL` 都有写死的高血 boss（200–1400 / 70+ / 350），是中期以上的量；`The Afterdark` 空壳（没结构没箱子）；`Lands of Icaria` 要 JEI，跟我们 EMI 冲突。
- **结论三**：这些都是新维度 = 第 5 界，接线成本跟天境（D-240）一个量级：`DimensionKind` 新增、维度来源、世界规则之钥、装备出境口径、汇流那套隔离别漏。
- 未核：所有候选的怪实际强度（代码数值，要进游戏实测）、箱子表接经济、Portal 进入方式（都是自己的传送门，要像天境那样拦掉另走终端）。

**第五批：候选的「新道具 / 新装备」家底（2026-12-24 当天加查，用户「最好有新道具新装备的」）**：解 jar 数 `assets/<ns>/lang/en_us.json` 的 `item.*` 条目 + 名字含 helmet/chestplate/leggings/boots 与 sword/pickaxe/axe/shovel/hoe/bow/staff/spear/scythe/hammer 的条目（`%TMPDIR%/gear_scan.py`）：

| mod | item 条目 | 甲件（套） | 武器 / 工具 | 样本 |
|---|---|---|---|---|
| **Valoria** | 516 | **53（约 13 套）** | **82** | Pyratite / Black Gold / Awakened Void / The Fallen Collector 全套甲；Bronze–Void Hammer、Lunar Sword/Scythe/Spear，Jade 弓/弩 |
| **Eternal Starlight** | 365 | 23（6 套） | 63 | Thermal Springstone / Glacite / Starlit Diamond / Aethersent 套甲与全套工具（含 Scythe / Hammer）+ Starfall Longbow |
| **Chrono Dawn** | 231 | 13（3 套） | 10 | Clockstone → Enhanced Clockstone → Temporal Amber；Entropy Crystal Sword、Spatially Linked Pickaxe；道具 Time Hourglass / Time Compass / 神器 |
| **The Sift** | 130 | **4（1 套）** | **4** | 只有 Siftite 一套甲 + 剑/铲/镐/锄 |
| **Dive Into the Abyss** | 64 | 8（2 套） | 3 | Deep / Radiant 两套甲 + Radiant Staff / Spear、Abyssal Scythe、Ring of Will |
| Better Archeology | 14 | 0 | 0 | 只有考古刷（铁/钻/下界合金）、Artifact（未鉴定/已鉴定）、Rusty Bomb、Totem of Torrents / Souls |

- 结论：**要「新道具新装备」Valoria / Eternal Starlight 是两档头**；The Sift 只有一套 Siftite（4 甲 + 4 工具），在装备线上最薄；Better Archeology 没有装备线（只有刷子和遗物）。

**前期能不能马上做（2026-12-24 追加，用户「有加前期装备吗」）**：数各 jar 的 `data/*/recipe/*.json`，挑结果是装备的配方，看材料是不是全 `minecraft:`：
- **Valoria**：1029 条配方、装备类 **78 条**，其中 **8 条纯原版材料**：`wooden_spear` / `stone_spear` / `iron_spear` / `iron_scythe` / `golden_spear` / `golden_scythe` / `diamond_spear` / `diamond_scythe`（都是 `stick` + 对应锭，形状是普通工作台配方）→ 开局就能做的新武器类型（矛 / 镰刀）。**甲没有早期的**：14 套甲（Awakened Void / Black Gold / Cobalt / Crimtane / Depth / Ethereal / Infernal / Marsh / Nature / Phantasm / Pyratite / Samurai / Spider / The Fallen Collector）全要 Valoria 材料；青铜 ingot 只能从块 / 粒互相换算，没看到原版路径。
- **Eternal Starlight**：1296 条配方、装备类 52 条，**纯原版材料 0 条**（全要星界维度材料）→ 不解决前期。
- The Sift（Siftite）/ Chrono Dawn（Clockstone）同样全是界内材料。
- 矛 / 镰刀的伤害数值写在代码里（数据文件里没有），要实测。

**第七批：像铁魔法那样「全过程有内容」的候选（2026-12-24，用户「类似铁魔法那种，全过程有内容」）**：现有 5 个维度候选都**不**满足——Valoria 主线在界里（主世界只放 8 条武器配方）、Eternal Starlight 52 条装备配方全要界内材料。另外**铁魔法 4 个 jar 本来就在 mods 里、全 `.disabled`**（`irons_spellbooks-1.21.1-3.16.4.jar.disabled` / `cataclysm_spellbooks-1.1.15-1.21.jar.disabled` / `azurelib-neo-1.21.1-3.2.11.jar.disabled` / `aces_spell_utils-1.2.7.5-1.21.1.jar.disabled`，D-043 停用原因是附属麻烦）。新扫 Modrinth（1.21.1 + neoforge + mod，magic/spell 4 组关键词）：

| mod | 1.21.1-neoforge | 许可 | 体积 | 下载 | 进度 json | 配方 | 结构 | item/甲件/道具 | entity lang | 依赖 | 备注 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| **Goety** | 3.2.4（2026-12-15） | **MIT** | 98.7MB | 7,379,383 | **407** | 1915 | **63** | 758 / 16（4 套）/ 163 | **313** | Patchouli + Curios（**都已在包**） | 灵魂 / 死灵仪式体系：Dark Wand + 9 种学派法杖（Necro/Geo/Wind/Storm/Frost/Wild/Abyss/Void/Nether）+ Cursed Knight/Paladin/Black Iron 甲；boss 是 Apostle、Warlock、Heresiarch 等；有 `goety-cataclysm`（126 万下载）跟灾变联动 → 跟我们已装的灾变接得上 |
| Ars Nouveau | 5.14.0（2026-11-30） | ARR | 20.0MB | 4,215,000 | 344 | 710 | 4 | 238 / 6（3 套）/ 24 | 49 | 无 | 法术书三档（Novice → Mage's → Archmage）+ 85 个 glyph，自带指南书；但**ARR 不能改数据**、结构只有 4 个 |
| Malum | 1.8.2（2026-01-12） | LGPL-3.0-or-later | 33.6MB | 639,563 | — 未拆 | — | — | — | — | 无 | 暗黑魔法（灵魂祭坛体系） |

- 结论：想要「铁魔法那种全过程」→ 第一选择是**把铁魔法重新启用**（jar 已在，零下载）；要找新样本，**Goety** 是唯一同量级且 MIT 可改的（前置已装、还能接灾变）。
- **后续（同日）用户反馈：铁魔法「太老套了」；Ars「魔法机关要求有点高，不适合搜打撤」→ 两个都排除。**

**第八批：不老套 + 不靠基地机关的「全过程」候选（2026-12-24）**。**注意进度数要扣掉配方解锁类**（1.21 每个配方会生成一条 `advancement`，`/recipes/` 路径）：Goety 407 条进度里 0 条是配方解锁（**407 条真进度**）；Ars Nouveau 344 条里只有 **39** 条是真的；Malum 867 条**全是**配方解锁（0 条真进度）；Eternal Starlight 1339→**61**；Valoria 499→**27**。

| mod | 1.21.1-neoforge | 许可 | 体积 | 下载 | 真进度 | 物品 / 甲 / 道具 | 实体 | 结构 | 依赖 | 备注 |
|---|---|---|---|---|---|---|---|---|---|---|
| **Goety** | 3.2.4（2026-12-15） | **MIT** | 98.7MB | 7,379,383 | **407** | 758 / 16（4 套）/ 163 | **313** | **51** | Patchouli + Curios（**都在包里**） | 主线从「Totem of Roots 新手包」→ Cursed Infuser → 各种 Focus/法杖 → `become_lich`（变成巫妖）一条长树；主世界就有 `crypt` / `crypt_boss` / `dark_manor` / `graveyard` / `mangrove_tower` / `black_assembly` / `blighted_shack` / `buried_ritual` 等可以当副本；有 `goety-cataclysm` 跟灾变联动 |
| Malum | 1.8.2（2026-01-12） | LGPL-3.0-or-later | 33.6MB | 639,563 | **0** | 244 / 10 / 16 | 16 | 1 | 无 | 灵魂 + 镰刀线（`crude_scythe` → `soulstained_steel_scythe` → `soulhunter` 甲）；950 条配方，但进度树全是配方解锁；`crude_scythe` 就要 `malum:refined_soulstone`（不是纯原版材料） |
| Eidolon Repraised | 0.5.0.9（2026-11-26） | GPL-3.0-only | 4.1MB | 288,346 | 79 | 170 / 6 / 18 | 9 | 4 | Apotheosis + Curios（Apotheosis **未装**） | 1.21.1 是社区非官方移植；银色装备 + 仪式；体量小 |
| Paradise Lost | 2.5.0-beta（2026-10-18） | MIT | 40.8MB | 2,462,230 | — | 101 / 15 / 16 | 17 | 7 | 无 | 新维度但**本体是 Aether 的重做**（实体里有 `Slider` / `Moa`）→ 跟我们已有的天境界撞，不收 |
| Mahou Tsukai | 1.36.32（2026-12-19） | ARR | 5.1MB | 468,905 | — | 82 / 0 / 6 | 4 | 0 | 无 | 法术特效派，体量太小（82 物品、19 条进度） |
| Psi | 1.21.1-110（2026-09-01） | 自有 | 2.6MB | 96,217 | — | 未拆 | — | — | 无 | 法术编程（编程 UI），跟搜打撤不合 |

- 结论：要「全过程有内容」且不老套、不靠基地机关，**Goety 是唯一大而全的（407 条真进度 + 51 个结构 + 313 个生物，MIT 可改、前置已装）**；要轻量同路线就是 **Malum**（但它的进度树是空的，全在配方里，早期还要先弄 `refined_soulstone`）。
- **同日用户把这两个也否了**：「Goety 太老套了。Malum 也是名扬天下」→ 口径再收紧到「**冷门**（不名扬天下）」。
- **口径更正**：`advancement` 只有带 `display` 才是进度界面上看得见的节点，前面数的「非配方 adv」偏高：Goety 407 → **138 可见**；Malum 867 → **0**；Ars 344 → 39；Eternal Starlight 1339 → 61；Valoria 499 → 27。（`json.loads` 要 `utf-8-sig`，Goety 的 json 带 BOM，不带会误判成 0。）

**第九批：冷门「全过程」候选（2026-12-24）**。扫 Modrinth facets `versions:1.21.1` + `categories:neoforge` + `project_type:mod`，32 个冷门题材词（occult / ritual / alchemy / sanity / dream / fate / grimoire / rune / sigil / blight …）× downloads + newest 各 30 → 去重 660 个，筛「下载 3k–40 万 + 2026 年还在更」剩 188 个，拆了 6 个（`%TMPDIR%/profile.py`，jar 在 `%TMPDIR%/dimjars/`）：

| mod | 1.21.1-neoforge | 许可 | 体积 | 下载 | 可见进度 | 非配方 adv | 物品 / 甲 / 道具 | 实体 | 结构 / 维度 | 前置（required） | 备注 |
|---|---|---|---|---|---|---|---|---|---|---|---|
| **neovitae** | 1.1.61（2026-12-20） | **MIT** | 12.7MB | 41,378 | **50** | 523 | 359 / 3+ / 8 | 20 | 0 / 1（`neovitae:dungeon`，虚空 noise 生成） | Modonomicon + GeckoLib | 血祭体系：12 种 ritual stone、`Sentient` 剑/斧/镐/镰/锹、10 种 `Daemonium *` 恶魔 + `The Foreman` + Undead Servant；进度标题 Discipulus → Dominus → Veneficus Orb of Vitae → Ritual Awakening → First Sigil → Hellfire Forge → Breaching the Edge of Demon Realm |
| **backwoods** | 1.8.1（2026-11-30） | ARR | 46.1MB | 18,002 | **18** | 102 | 141 / 0 / 20 | 24 | 24 / 6（`backwoods`、`loss`、`rotting`、`the_crossworks`、`the_familiar`、`the_grain`） | 无 | 阈限恐怖 + 理智压力 + 木缚怪（Splinter / Hollow / Lignum Gigas / Fractus Prime …）；装备线 `Rotten` → `Petrified` → `Faded` → `Recovered Faded` |
| **astral_dimension** | 3.1.0（2026-10-15） | ARR | 21.0MB | 24,629 | **38** | 38 | 237 / 26 / 14 | 88 | 35 / 2（`astral_dimension`、`setback`） | GeckoLib | 甲套 Astranite / Lucid / Harsh Leather / Magma Wings；结构 astral_hotel / faded_fortress / harsh_ice_keep / lunar_base_ruins；进度里有 Titan Slayer / Lucid Dreamer / Cruel God / Realm of Malice |
| reactive | 10.2.1（2026-09-27） | CC-BY-NC-4.0 | 1.6MB | 19,724 | 23 | 134 | 38 / 0 / 0 | 2 | 0 / 0 | 无 | 「in-world experimentation」炼金，体量太小 |
| theurgy | 1.80.1（2026-12-05） | MIT | 5.3MB | 241,890 | **0** | 9 | 1686 / 0 / 2 | 0 | 0 / 0 | Modonomicon + GeckoLib | 古典炼金（transmute），1686 个物品全是材料/产物，没有成长线骨架 |
| immersive-pillagers | 0.1.5（2026-09-27） | GPL-3.0-only | 0.8MB | 36,527 | 4 | 4 | 10 / 0 / 0 | 3 | 6 / 0 | 无 | 掠夺者营地/实验室 + 亡灵掠夺者三兄弟，小结构包 |

- 结论：冷门里能进「全过程」的是 **neovitae**（进度最密、MIT 可改、带虚空地牢维度）、**backwoods**（题材最不撞车：阈限恐怖 + 6 个互联维度，零前置）、**astral_dimension**（体量最足：35 结构 + 26 件甲 + 88 生物，只差 GeckoLib）。
- **用户看完百科的反馈（同日）**：**neovitae 否**（「仪式要求多而且内容大多需要自己制作，很难做副本」——mcmod 29756 页）；**backwoods 看起来还行**；**astral_dimension 疑似没装备玩法**（mcmod 7709 页，用户问「也可能是百科显示不完全？」）。
- **复核 astral_dimension（拆 jar 明细）**：百科确实不全 —— 它 237 个 item 条目里有 **5 套甲**（`Astranite` / `Lucid` / `Harsh Leather` / `Pajama` / `Tormented`，各头盔+胸+腿+靴 4 件）+ 两个 Titan 头盔（`Titan Helmet` / `Supreme Titan Helmet`）+ 2 个 smithing 模板（titan_helmet_upgrade / void_eater_upgrade）+ Lucid 整套工具 + `Pyrite Claw` / `Rose Rod` / `Meatball Shooter` / `Supreme Bubble Blower` 等；88 类实体、35 个结构、2 维度、38 条可见进度。**它不缺装备，缺的是养成体系**（偏打怪 + 结构探索）。
- **复核 astral_dimension 的数值 / 剧情（2026-12-24，用户要求看装备是否循序 + 有没有剧情设定）**：用 `javap` 拆 `net.mcreator.astraldimension.item.*`（`%TMPDIR%/astral_stats2.py`，MCreator 生成，数值全写在类里，数据文件没有）：
  - 护甲线（防御合计 / 韧性 / 击退抗）：`Harsh Leather` 11 / 0 / 0 → `Astranite` 15 / 1.0 / 0 → `Void Boots`(Titan 系) 17 / 2.0 / 0 → `Tormented` 15 / 0 / 0.1 → `Lucid` **29 / 3.0 / 0.1** → `Supreme Titan` **34 / 5.0 / 0.1**；另有胸位项链类 `Void Necklace` 6、`Amethyst Necklace` 10、`Magma Wings` 13、`Bouncy Boots` 16。
  - 武器线：`Astranite Sword` 伤害 5.0（铁级：耐久 840、采掘速 7.0、附魔值 15）→ `Lucid Sword` 7.0（钻石级：3660/11.0/28）→ `Astral Sword` **12.0**（下界合金级：4270/15.0/32，火焰免疫）；工具同档（Astranite 镐 3.0 / 斧 8.0、Lucid 镐 6.0 / 斧 9.0 / 锹 6.0）；升级用 smithing 模板 `titan_helmet_upgrade` / `void_eater_upgrade`。
  - **超模警告**：Lucid 甲 29 防 + 3 韧性已压过原版下界合金（20 / 3.0），Supreme 34 / 5.0 更超；进我们的战力线要单独定档位。
  - 剧情：**成段叙事只有那本 `Diary`**（16 段 GUI 文本：前一位探险者备了数周、造了黑曜石 + 深板岩的岛、「14 只末影之眼应该够到那儿」、赢了要在岛上建大基地；「如果你读到这本日记说明他没回来，随便拿」）。其余靠 38 条进度名 + 18 个群系（Sludgy Wasteland / Astral Badlands / Dark Hive / Synapse / Faded Electric Swamp…）+ 35 个结构（astral_hotel / amethyst_sanctuary / faded_fortress / faded_temple / harsh_ice_keep / lunar_base_ruins / long_faded_sewer…）拼设定：**虚空（Void）是支配者**（进度里有 Void Visage「残酷之神」、Void Titan、Void Menace、Anomal、Jailor），世界是被虚空吃剩的衰败带。**没有主线剧情推进，故事得我们自己写**。
- **复核 backwoods（拆 jar 明细）**：**9 个维度文件**（`backwoods` / `loss` / `rotting` / `the_crossworks` / `the_familiar` / `the_grain` / `the_petrified_weald` / `the_still` / `the_sub_strata`，前面只列了 6 个）；104 种方块，自带 `Backwoods Portal` / `Petrified Weald Portal` 传送门方块（要做成副本得拦掉，像天境那样）；**75 张战利品表**（含 `underground_chest1`–`5`）；24 个结构（`pillar_thicket_building_1..13` / `splinter_nest_structure` / `stair_to_nowhere` / `underground_1..8`）；117 个物品里**没有护甲**（只有工具线 `Rotten` → `Rotten Heartwood` → `Faded` 和 Faded 食物）；24 类生物（Splinter / Hollow / Lignum * / Fractus / Fractus Prime / Verdant Engine / Woodweaver…）；「mental strain」机制（Pale Remedy / Faded Bread 之类降低 mental strain）。许可 ARR（不能改它数据，钩子只能写我们自己 mod 里）。

**第六批：候选的「故事 / 世界观文本」家底（2026-12-24 当天加查，用户「哪个故事最好」）**：解 jar 数 `lang/en_us.json` 的叙事键（`codex.*` / `book.*` / `lore` / `advancement.*.description`）+ 游戏内图鉴文件（`%TMPDIR%/lore_scan.py`）：

| mod | 叙事键 | 实际写了什么 |
|---|---|---|
| **Valoria** | **282 条**，其中 `codex.valoria.*` 长条目 **105 条** | 探索者手记体的 codex：世界 Valoria 被「虚空」吞掉、进去要扛 nihility（虚空侵蚀）；四大元素（自然/深水/地狱/虚空）各有「天帝」守着封印；古文明要塞本是镇住世界边缘邪恶的封印，现在是墓；死灵巫师把墓穴改成仪式场；黑金合金 + 元素灌注 + 符文模具一条制作线；元素克制表；还有珠宝/石化裂解/炼金台升级等条目。**codex 页是设计成在副本里捡到的**（`codex.valoria.pages`：「Find new pages in dungeons … Random pages can drop from dungeon loot」）——捡到才解锁，天然贴搜打撤 |
| **Eternal Starlight** | 64 条 `book.eternal_starlight.*` + 54 个游戏内图鉴书文件（`assets/eternal_starlight/eternal_starlight/books/`）+ 1339 个 advancement | 生态图鉴为主（每个怪、每个 Biome 一段：Gleech 靠蜕卵喂后代、Lonestar Skeleton 是星之力控制的骷髅、Creteor 是陨星带来的五角星生物）；主线是 Gatekeeper 试炼 → Orb of Prophecy → 开星界门 → Permafrost / Starlight Golem 等 3 boss。**主线清楚、文本量大，但重心是生态不是故事** |
| The Graveyard | 102 条（多为 advancement） | 只有零星 lore（骨杖碎片三段的摆放说明） |
| The Sift | 78 条（多为物品/biome 说明） | 只有 1 条剧情 advancement（在古城中心吹山羊角）→ 基本没故事 |
| Dive Into the Abyss（wardentools） | 67 条 | 没成段叙事 |
| **Chrono Dawn** | **2 条** | 没故事 |

- 结论：**论故事厚度和写法，Valoria 第一**（探索者手记 + 105 条长文 + 主线有神/有封印/有元素体系 + codex 页靠副本捡，跟搜打撤天生一对）；**主线更明确的第二是 Eternal Starlight**（试炼→宝珠→开界→三 boss）；Chrono Dawn 和 The Sift 没故事。
- 代价：Valoria 许可 **CC-BY-NC-4.0**（不能商用）、要补 `Tridot` 前置、模板 0 实体（怪强度只能实测）。

### Drawn Magic（内部 modid `glyphcast`）候选 mod（2026-12-17 用户提；用户方向：用它做「绘符施法 + 外置法力值」，未定）
- CurseForge `drawn-magic`（项目 1786311，作者 ZombieFighter），1.21.1 只有 NeoForge 一版 `drawn-magic-1.21.1-neoforge.jar`（392,251 字节，sha1 `8378a618229f8a3e97b3c05619fca79cd665ca07`，2026-11-07 上传，总下载 8,176）。**jar 内 `META-INF/neoforge.mods.toml`：modId=`glyphcast`、version=`1.1.0`、displayName=Glyphcast、license=MIT**，唯一依赖 neoforge `[21.1.200,)` + mc `[1.21.1,1.21.2)`，无其它前置；CurseForge 页面标 All Rights Reserved —— **两处许可对不上**，按严格口径只原样装、不改它 jar（钩子写我们自己 mod 里）。
- 内容（jar lang/recipe 核）：物品只有一个 `glyphcast:spell_tome`「Spell Tome」（配方：书 + 青金石 + 荧光石粉；**`TomeGift.onLogin` 每个玩家登录自动发一本**）；16 个法术 enum：fireball / lightning / shield（8 秒）、levitate、blink（≤20 格）、freeze（8 格锥）、heal（6 心）、starfall、gust、wall（3×5×3，20 秒）、shockwave、tunnel（3×3×12，需 griefing 允许）、grow、light、recall（读条 3 秒回床）、summon（3 只灵狼 30 秒）；8 个图形（triangle / zigzag / circle / caret / x / spiral / check / star / wave / square / w / line / plus / diamond / infinity / s，按键 K 开法术书）。
- **法力/消耗：jar 里完全没有任何法力、耐久、物品消耗机制**。config（`config/glyphcast-common.toml` / `-client.toml`，`NeoForgeConfig`/`GlyphConfig`）只有：`griefing`（世界改写开关）、`castCooldownTicks`（全局施法冷却）、逐法术 enabled 开关（16 条）、识别阈值 / 拖尾淡出 / 手部灵敏度 / 调试。施法链路（字节码）：客户端画完按施法键 → `CastSpellMessage(spell 索引, look, hand)` → `glyphcast:cast_spell` payload → `CommonEvents.onCast(ServerPlayer, msg)` → `SpellCaster.handleCast`（里面查 `LAST_CAST` 冷却 + 法术开关）；**画画本身纯客户端（`client/DrawingController`），服务端看不见**。
- 键位（1.21.1 字节码里 `NeoForgeClientSetup` 默认值，按键设置 → Glyphcast 类可改）：脱手/取消 = **V**（86）、按住绘制 = **鼠标左键**（MOUSE 0，绘制上下文里生效，平时还是攻击）、释放 = **鼠标右键**（MOUSE 1）、法术书 = **K**（75）。
- 结论口径：想做「绘制耗蓝 + 释放耗蓝」= 必须自己写桥（mixin `CommonEvents.onCast` 或 `SpellCaster.handleCast` HEAD 拦施法扣蓝；绘制扣蓝要另钩客户端 `DrawingController`，服务端收不到绘制事件）；它自己零 API、零事件、零 mana。
  来源：下载 CurseForge CDN jar（mediafilez.forgecdn.net，2026-12-17）+ unzip + javap 反查 + CurseForge 项目页抓取（2026-12-17）
- **美术资产盘点（2026-12-17 拆 jar，用于定画风）**：全 jar 只有 7 张图 —— `textures/gui/tome.png` **512×320** 高清法术书面板（暖象牙纸页 #F4F0DC 系 + 深紫皮革装帧 + 旧金角饰/缝线，柔和解像与暗角，不是原版像素画）；`textures/item/spell_tome.png` **16×16** 原版路子的像素书（紫红封面 + 青色符纹 + 金包角，跟原版 `enchanted_book.png` 逐像素比 219/256 像素不同 → 自画，不是原版改色）；`textures/block/conjured_stone.png` 16×16（冷蓝灰石 + 淡紫纹）；`textures/entity/light_orb.png` 64×64；`textures/misc/glow.png` 64×64；`textures/mob_effect/hovering.png` 18×18；`logo.png` 256×256（霓虹蓝白五芒星 + 顶端绿光点，矢量发光风，游戏内不出现）。
- **画风归类（2026-12-17 用户让定）**：主体走**原版向 16×16 像素**（物品 / 方块 / 效果贴图）；唯一出格的是法术书界面那张 HD 奇幻羊皮纸面板（现代 RPG 书籍 UI 一挂，跟灾变 / 史诗骑士的中世纪写实不冲）。
- **力量体系 / 世界观归类（2026-12-17 判，供做获取副本用）**：归**抄本学院派（低魔）**——力量 = 会画符形 + 有一本可誊写的手册；16 个法术全是通用货（火球/闪电/护盾/浮空/闪现/冻结/治疗/星陨/风/墙/震荡/隧道/催熟/光/召回/召 3 只灵狼），无学派、无神名、无祭品，核心道具只有 `spell_tome` 一本（配方 书+青金石+荧光石粉；界面是紫皮金饰羊皮纸对开页）。不是灾变那套「神与诅咒」的史诗，是凡人学者手册那一档（比铁魔法更小更土）。
- **法术书获取副本草案（2026-12-17 作废——用户问「这个强度你看了吗」，重估后见下面两条）**：~~方向「抄经院 / 藏书楼」，不塞 boss，新加学院味结构，限时 20 分钟 / 难度 1 / 不锁时间，撤离条件 `CARRY glyphcast:spell_tome ×1`，首开必出不掷概率~~。前置坑仍成立：① 三 jar 现 `.disabled`（D-118）；② glyphcast 自带配方（书+青金石+荧光石粉）还在，不堵掉副本白做（按严许可口径不碰它 jar，要在我们自己的数据/附属里拦）；③ 登录送书已拦（D-109）。
- **Glyphcast 强度实测（2026-12-17 反编译 `SpellCaster / UtilitySpells / SpellProjectile / ShieldManager / RecallManager / SpellTomeItem / McServer` 核）**：① 唯一硬冷却是全局 `castCooldownTicks = 10`（0.5 秒），实际频率只受手画速度限制；② 法术数值：火球弹 6 伤 + 落点 `explode power 2.0`（准星 96 格）、星陨 9 发每发 8 伤 + `power 1.6`（48 格）、闪电 = 真 `LightningBolt` 64 格射线（5 伤 + 起火）、冻结锥 8 格 70°（4 伤 + 缓慢 IV 6s + 冻结 6s）、震荡波半径 6（5 伤 + 击飞）、治疗 12 血（6 心）瞬发、护盾 8 秒（160 tick、半径 1.7、反弹箭 + 推怪）、闪现 20 格、浮空 1.5s + 缓降；`allowGriefing = true` 时爆炸会炸方块；③ **施法不检查法术书**——`handleCast` / `onCast` 无任何背包检查，`SpellTomeItem.use` 只是开说明界面（K 键也开）→ 书是说明书不是许可证；④ **recall 是跨维度自由传送**：读条 60 tick（3 秒）→ `respawnDestination` 取玩家主世界床 → 跨维度 `teleportTo`，副本里画 recall 直接回主世界床上、绕过撤离条件/倒计时/边界，必须在 raid 维度拦掉。结论：这是能把灾变 boss 拉扯死的输出 + 免费医疗 + 传送，难度 1 搜一下就拿太便宜。
- **法术书获取设计（2026-12-17 待定，我提的口径）**：先把「施法要持书」做成硬检查（写进我们附属，否则副本拿书锁不住能力）；书 = 施法许可证。强度配获取：挂到高难副本（难度 4–5 / 限时 30 分钟、`CARRY glyphcast:spell_tome` + 一条击杀或提交条件），首开必出不掷概率（照 D-036 不赌脸）。先堵 recall 跨维度、堵掉自带配方（书+青金石+荧光石粉）；三 jar 现 `.disabled`（D-118）。**→ 2026-12-17 已实现（D-128）**：施法要戴书（`ability_core` 槽 / world_rule_key 标签）、配方已拦（`RecipeManagerMixin` 删 `glyphcast:spell_tome` + EMI 隐藏标签）、法力条拆成 `mcpackmanabar`；**recall 跨维度漏洞还没堵**（需要在 raid 维度拦 `RecallManager`）

### 「外置法力值容器」候选 mod（2026-12-17 查，供 Drawn Magic 挂钩用）
- **Sympathetic Attributes**（Modrinth `sympathetic-attributes`，1.21.1 NeoForge，ARR，无必选依赖，需 neoforge ≥21.1.235）：属性框架，自带每实体法力池（`max_mana` 默认 100、`mana_regeneration` 等 45 个属性）+ 六段法力条 HUD + **公共 API 0.3.0**（读/扣 Sympathetic 法力、给物品/实体挂牌）——当「蓝条容器」最直接。
- **Unified Mana**（CurseForge 项目 1793502，1.21.1 NeoForge 0.18.2 beta、ARR，需 neoforge ≥21.1.265）：把各魔法 mod 的蓝合并成一个 UMP 池 + 服务端 API（`UnifiedManaAPI` / `ManaSourceProvider`，可注册自定义法力源/花 UMP）。**但容量来自已装魔法 mod 的原生蓝（桥），没装别的魔法 mod 池子 = 0** —— 单装它当容器不行。
- Iron's Spells（铁魔法）自带蓝，但包里 4 个 jar 已 `.disabled`（D-043），启用要连 AzureLib/Aces Spell Utils 一起，重。
- **Unified Mana** 客户端 HUD（`config/unifiedmana-client.toml`）：蓝条是它自己的 `ManaHudLayer` 画的原版风 182×5 条 + 右侧「当前/上限」数字 + 小星，默认 `hide_when_full = false` 常驻；配置项有 `hud.enabled` / `hide_when_empty` / `hide_when_full` / `hide_when_full_delay_seconds`（默认 3）/ `show_numeric_value` / `offset_x|y` / `numeric_placement`。**2026-12-17 用户嫌常驻+丑+显示不对，已改 hide_when_full = true、hide_when_full_delay_seconds 保留默认 3**（原文件备份 `unifiedmana-client.toml.bak-before-hidefull`，游戏运行中改的，重启才生效）。它的条就是 5 张原版风 PNG（`assets/unifiedmana/textures/gui/mana_bar_{background,progress,progress_low,progress_silenced}.png` + `sprites/mana_window.png`），2026-12-17 查 CurseForge/Modrinth/GitHub **没有任何改它 HUD 的附属或材质包**（mod 11-30 才上、~2K 下载）；想换造型两条路：自己出资源包覆写这几张 PNG，或在我们附属里 mixin 掉 `ManaHudLayer.render` 自己画。
- 核过的其它：Mana Attributes（1.21.1 只有 Fabric，不可用）。
  来源：Modrinth/CurseForge 页面抓取（2026-12-17）
## 本机（21007）PCL 实例与更新（2026-12-17）

- **本机 PCL 在 `D:\MC\`**：启动器 `D:\MC\Plain Craft Launcher.exe`，实例 `D:\MC\.minecraft\versions\1.21.1-NeoForge_21.1.268\`（版本隔离，`mods/` 35 个 jar），存档 `saves\新的世界`（2026-12-17 更新前 89MB 整份备份在 `D:\MC\_backup_mcpack_20261217\`，含旧 3 个自制 jar 与 skyblockbuilder 配置）。
- 2026-12-17 按 GitHub main `59d1f5b` 源码重编部署：`dungeon-manager-1.0.0.jar`（646,782 字节 md5 `19228b3d847f070ca7d95360f4c341f5`，pool 42 / 9 条 story / 4 首 ogg）、`mcpack_economy-1.0.0.jar`（49,725 字节 md5 `12ec2e138dcbea0a53abf068896f8dc5`，prices 964 / shop 18）；`default-skyblock` 现有 jar（md5 `1b07058c`）与最新源码只有 MANIFEST 时间戳差别，未换。
- 补装 4 个第三方 mod（sha1 与 Modrinth API 一致）：`wick-neoforge-1.1.2+mc1.21-1.21.1.jar`、`durabilityviewer_continuation-1.2.0-neoforge-1.21.1.jar`、`durabilitytooltip-1.2.0-neoforge-mc1.21.jar`、`supermartijn642configlib-1.1.8-neoforge-mc1.21.jar`。
- `config/skyblockbuilder/spawn.json5` 改成 D-072 口径：`spawnProtectionRadius` 0→4、`spawnProtectionEvents` 只留 `mobs_spawn`+`mobs_spawn_egg`（备份 `spawn.json5.bak-before-nospawn`）。
- `tools/launch-instance.py`（`MC_ROOT=D:\MC\.minecraft`、`MC_JAVA=C:\Users\21007\AppData\Roaming\.minecraft\runtime\java-runtime-delta\bin\java.exe`）起到主菜单：`Game took 51.007 s`、0 ERROR、`prices loaded bundled: 964 entries` / `shop catalog loaded bundled: 18 entries` / `raid pool (42 entries)` / `coin tiers (5 tiers)`，生成 `config/wick.json`；存档目录与备份 diff 无变化。
  来源：实测（2026-12-17）。
- **本机编译链（21007）**：JDK 21 = `C:\Users\21007\AppData\Roaming\.minecraft\runtime\java-runtime-delta\bin`（OpenJDK 21.0.7，自带 javac/jar）；`NF=D:/MC/.minecraft/libraries/net/neoforged/neoforge/21.1.268`、`LIB=D:/MC/.minecraft/libraries`；`libs/mc-1.21.1-official-client.jar` 取自 `libraries/net/minecraft/client/1.21.1-20240808.144430/client-1.21.1-20240808.144430-srg.jar`；`libs/` 下另 5 个 jar 从 libraries/mods 拷（fancymodloader loader-4.0.45、sponge-mixin 0.16.4+mixin.0.8.7、slf4j 2.0.9、brigadier 1.3.10、curios 9.6.1）。三个 `build.sh` 已改成 `NF`/`LIB` 可被环境变量覆盖（默认仍是 E: 路径）、economy 的 `MC_JAR`/libs 改相对路径、打包前 `find build/classes -name '*.bak*' -delete`（否则 `price-baseline` 的 `.bak-before-cataclysm` 会被打进 jar，多 7.6KB）。
  来源：实测（2026-12-17）。
- **崩服记录 2026-12-17 14:41（桌面 `错误报告-2026-12-17_14.41.44.zip`）**：双人局（yzshhui/yu）里 yu 进 `dungeonmanager:raid_13`（monastery）、yzshhui 从 `raid_10` 撤离 4 秒后，`ChunkEvent.Load` 回调 DH 3.4.1 `AbstractDhServerWorld.getLevel` 抛 NPE（`ConcurrentHashMap.get(null)`）崩服；根因是运行时维度没发 `LevelEvent.Load`，DH 的 WeakReference 被 GC 后返回 null。已按 D-102 修复。
  来源：读用户错误报告 zip（crash report + latest.log/debug.log）+ javap DH jar（2026-12-17）。
- **2026-12-17 本地两项调整**：① `dungeonmanager:soul_lantern` 进 `data/curios/tags/item/belt.json`（`replace:false`，与 LSP 的 belt.json 合并；玩家的 `belt` 槽由 LSP `data/lovely_sparkle_pieces/curios/entities/slots.json` 授予，Curios 自带 belt 槽定义）；② Durability Viewer Continuation `config/durabilityviewer-common.toml` 的 `warningMode` 由 `BOTH` 改 `SOUND`（关掉低耐久全屏红闪，保留警告音）。`dungeon-manager-1.0.0.jar` md5 `e57a379b5ecc78a9b878bfc8c48b895e` 已部署，起主菜单 41.7 s、0 ERROR，配置未被改回。**未进游戏验佩戴与红闪**。
  来源：实测（2026-12-17）。
- **2026-12-17 连结石/修道院三项改动（D-104）**：新增 `PairRequestPayload`(S2C)/`PairRejectPayload`(C2S) 两个 payload + `ClientPairRequest` 客户端状态；`RaidHudRenderer.renderPairPrompt` 顶部正中固定 HUD 三行（名字/剩余秒数/左键拒绝·空手右键同意）；`RaidPair.request` 不再给被请求者发聊天消息（发出方改 actionbar `true`）、`reject()` 撤请求、`tick()` 过期清 HUD、`confirm()` 清 HUD；`PairLinkItem` 先试 `confirm` 再 `request`（持石同意不扣石）；`pool.json` monastery 要求只留 KILL iron_golem ×1。jar 653,179 字节 md5 `593b0224311d1b4b6df9392c34f1b649` 已部署，起主菜单 44.4 s、0 ERROR、pool 42 entries；**未进游戏实测**。
  来源：实跑（2026-12-17）。
- **2026-12-17 报幕中文/小气艇/边界墙三项（D-105）**：`RaidPreparation.announce` 结构名改走 `prep.spec.nameComponent()`（`gui.dungeonmanager.raid.<id>`）；`pool.json` small_blimp `durationTicks` 18000→36000；`RaidWallPayload.clear()`（halfSize 0）+ `ClientRaidWall.accept` 置空，`RaidExtraction.finish` / `removeRuntimeDimension` 疏散循环 / `onRespawnPosition` 三处发 clear。jar md5 `561e398fd12f65a23e1daac1a8b64780` 已部署，起主菜单 41.05 s、0 ERROR；**未进游戏实测**。
  来源：实跑（2026-12-17）。
- **2026-12-17 时间独立/硬币/灾变怪三项（D-106）**：新增 `dimension/RaidLevelData implements ServerLevelData`（自存 dayTime/gameTime/dayTimeFraction/dayTimePerTick，其余委托主世界；`MixinMinecraftServer` 创建运行时维度改用它）；`MixinRandomizableContainer` 硬币注入改 `@At(INVOKE LootTable.fill ... shift=AFTER)` + 开箱计数 `getLootTable()==null` 早退；`ServerEvents.onFinalizeSpawn` / `onEntityJoinLevel` 拦非灾变副本里的 `cataclysm:*` 实体。jar 656,210 字节 md5 `5f79d16d515d4491852cdca6164c7648` 已部署，起主菜单 42.66 s、0 ERROR；**未进游戏实测**。
  来源：实跑（2026-12-17）。
- **2026-12-17 撤离条件冻结 + 商店解锁（D-107）**：`RaidObjectives` 增 `COMPLETED_BY_DIM`（`progress()` 满足即记、之后恒返回 count）；economy `ShopCatalog.Entry` 加 `Unlock(difficulty, clears)` + `ALL_ENTRIES`/`ENTRIES` + `refresh()`；新增 `ShopUnlocks`（SavedData `mcpack_economy_unlocks`）+ `ShopUnlockPayload`(S2C) + 登录同步；`RaidExtraction.finish` 反射调 economy；`shop.json` 18→38 条（diff1 10 / diff2 10，价=ceil(回收×1.5)）；`ShopBuyScreen` 滚轮滚动。存档副本实测 d1=0→visible 18、d1=3/d2=3→visible 38（服务端+客户端同步一致）。economy md5 `2292101f3d5fe9601f5189895de6c13c`、dungeon-manager md5 `11d0e2b0397fba39eb032b533fab39b0` 已部署。
  来源：实跑（2026-12-17）。
- **2026-12-17 YUNG 下界要塞 + 副本（D-108）**：实例 mods/ 新增 `YungsBetterNetherFortresses-1.21.1-NeoForge-3.1.5.jar`（609,639 B，sha1 `4061ece2141475227646649046fc14c2da505922`）与 `YungsApi-1.21.1-NeoForge-5.1.6.jar`（388,678 B，sha1 `e1c394779fb9e038e4f7a1b4558d0432607d263b`），均从 Modrinth 下并核过 sha1；betterfortresses 结构 id = `betterfortresses:fortress`（`yungsapi:yung_jigsaw`，星系群系 tag `#betterfortresses:has_structure/better_fortress` = `#minecraft:is_nether`，start_height 80–100，structure_set 同 id spacing 30/separation 20），jar 内 mixin 含 `DisableVanillaFortressesMixin`（原版 `minecraft:fortress` 被关）。`pool.json` 43 条（新增 nether_fortress）；`dungeon-manager-1.0.0.jar` md5 `a062823917625ddc9e3948c11811ea8c`。存档副本实测 `/dungeon test nether_fortress`：locate (-336,0,-432)、bbox 222x132x235、传送进 `dungeonmanager:raid_1`、报幕「下界要塞」，0 新 ERROR。
  来源：实跑 + Modrinth API（2026-12-17）。
- **2026-12-17 堡垒遗迹副本 + 难度档顺延 + 下界合金商店（D-109）**：`pool.json` 44 条：nether_fortress difficulty 3，新增 piglin_bastion（`minecraft:bastion_remnant`，difficulty 3，nether，conditions KILL piglin_brute 5 / KILL piglin 5 / SUBMIT gilded_blackstone 8）；WDA diff3→4 12 条、diff4→5 12 条；cataclysm 9 条仍 diff0。`RaidTier` 加 DIFFICULTY_5，members 按全池 difficulty 过滤。`shop.json` 51 条（18+10 d1+10 d2+3 d3+10 d4）；难度3解锁 ancient_debris 1140 / netherite_scrap 1197 / netherite_upgrade_smithing_template 1275；难度4解锁 netherite_ingot 5688 + 全套工具/剑/甲（10578/10578/8637/9608/9605/12512/15422/14451/11541）。economy md5 `5134ea024845a94e45608d1fbc1a2a6d`、dungeon-manager md5 `3c2c843401fcf5578bf7c1125dc051f7`。存档副本实测：d3=3,d4=3 → visible 31 服务端+客户端一致；`/dungeon test piglin_bastion` locate bastion_remnant (32,0,240) bbox 67x56x50，报幕猪灵堡垒。
  来源：实跑（2026-12-17）。
- **2026-12-17 GitHub 合并（commit `c5b997a`）**：远程 f53b2e8（D-106 故事 / D-108 EpicGear / D-112 glyphcastmana / D-113 killpop / D-114 村庄袭击+军械商 / D-116 创造页签）+ 本处 D-102~D-109 三路合并推送 main；难度分列采用本处列表（pool 45 条：WDA 1/2/4/5 = 2/7/12/12、难度 3 = 下界要塞+猪灵堡垒、cataclysm 9 条 d0、village_plains assault 单独列 d3）；RaidTier 5 档且 members 排除 RAID_ENDED；左栏滚动合并；ServerEvents 两个 EntityJoinLevel 钩子合并；RaidObjectives 冻结 + RAID_ENDED 合并。本地重编（dungeon-manager md5 `df25d4c33a21541aa5c587138d9ab5fd`、economy md5 `40d38ea3b7d1138d9dfc6cc68d64cdc3`）；存档副本实测 pool 45 / epic gear 12 mobs 加载 / `/dungeon test nether_fortress` 走通报幕 / 商店 d1..d4 读档同步。兼容性问题：本机实例缺 CTOV 3.6.4 → `structure ctov:medium/village_plains missing from registry`、落到 (0,0) 平地（不崩但村庄副本要用得补装）；缺 Epic Knights/Better Combat/Glyphcast/UnifiedMana/DrawnMagic/killpop（EpicGear 静默跳过、军械商 warn 跳过，不崩）；village_plains difficulty 3 会算进难度 3 硬币档与商店解锁；decisions.md 本处 D-102~D-109 与远程同号并行重号。
  来源：实跑 + GitHub API（2026-12-17）。
- **2026-12-17 补装前置 mod + 村庄袭击修复（D-117）**：实例 mods 37→47；新增 `[neoforge]ctov-1.21.1-3.6.4.jar`（7,239,618 B sha1 `753b631f…`）、`epic-knights-1.21.1-neoforge-10.17.jar`（2,818,926 `10e69bab…`）、`architectury-13.0.12-neoforge.jar`（584,731 `646dace2…`）、`bettercombat-neoforge-2.4.0+1.21.1.jar`（1,045,389 `bacbc8c8…`）、`cloth-config-15.0.166-neoforge.jar`（1,164,704 `f884a24f…`）、`player-animation-lib-forge-2.0.4+1.21.1.jar`（203,149 `05be8ddc…`）、`drawn-magic-1.21.1-neoforge.jar`（392,251 `8378a618…`）、`unifiedmana-1.21.1-neoforge-0.18.2.jar`（234,886 `76de7885…`）、本地编 `killpop-1.0.0.jar`（9,561 B md5 `576ff6f7…`）、`glyphcastmana-1.0.0.jar`（23,323 B md5 `0d6adb6e…`）。`dungeon-manager-1.0.0.jar` md5 `4c4580384d5c7bc48ea18d65d2883211`（RaidAssault 传结构中心修村庄袭击秒结束）。实测 village_plains：locate (48,0,80)、bbox 176x44x146、quartermaster 9 offers、villager 穿 EpicGear、raid id 2 起后 35s 未结束。
  来源：实跑 + Modrinth/CurseForge（2026-12-17）。

## 绘制魔法界：法术主题副本素材候选（2026-12-18 拆包，用户要「去找哪些可以拼凑」）

前置事实：绘制魔法本体 **Drawn Magic / Glyphcast 1.1.0**（`drawn-magic-1.21.1-neoforge.jar.disabled`，392,251 B，125 个 zip 条目）**结构 0、structure_set 0、群系 tag 0、维度 0**，不含任何副本内容；Unified Mana 同样没有。⇒ 绘制魔法界的副本只能借别的 mod 结构拼。

- **铁魔法 Iron's Spells 3.16.4（`irons_spellbooks-1.21.1-3.16.4.jar.disabled`，13,900,016 B）拆包：9 个 jigsaw 结构 + 9 个 structure_set**（不是项目页说的 11 个），全带 `irons_spellbooks` 命名空间：
  - 吃原版主世界群系（副本维度现用的 overworld multi_noise 能 locate）：`catacombs`（幽窟，size 7，-40..20 地下，群系 tag 一堆主世界，#is_hill/taiga/jungle/forest + desert 等，spawn override 墓穴僵尸/骷髅/死灵法师）、`evoker_fort`（唤魔者要塞，size 7，surface，tag #is_hill/#is_forest/#c:is_desert/#c:is_plains，掠夺者×2-3/卫道士×4）、`ice_spider_den`（冰霜蜘蛛巢，size 13，tag #c:is_snowy/#c:is_icy）、`impaled_icebreaker`（冰封破冰船，size 4，frozen_ocean/deep_frozen_ocean/ice_spikes/frozen_peaks）、`mangrove_hut`（红树林小屋，size 2，tag #c:is_swamp）、`mountain_tower`（山巅塔，size 2，tag #is_mountain + snowy/ice_spikes）、`pyromancer_tower`（焰术师塔，size 7，tag #is_hill/#is_forest/#c:is_plains/#c:is_swamp）
  - 群系 tag 是 `#minecraft:has_structure/bastion_remnant`（= 下界群系）：`ancient_battleground`（军团前哨，size 4，y 35-75，underground_decoration）、`citadel`（城堡，size 7，y 33 绝对高度，全怪清空 spawn overrides）→ 在 overworld 副本维度里 locate 不到，要下界维度族（现成 `DimensionKind.NETHER`）才出
  - boss/怪：`dead_king`（亡灵君王，citadel 线，有 `dead_king_corpse`/`dead_king_soul`）、`fire_boss` = `Echo of Tyros, First Flamebearer`（提洛斯回响·原初受火者）、`archevoker` 高位唤魔者、`ice_spider` 冰霜蜘蛛、`catacombs_zombie`、`necromancer`、`pyromancer`、`cryomancer`、`cultist`、`priest`、`magehunter_vindicator` 等 95 个实体（大多投射物）
  - 箱子表 57 张（`citadel_vault` / `citadel_tomes` / `evoker_fort` / `mangrove_hut` / `dead_king_vault` / `tower` / `basement` / `dungeon` / `armory_loot` 等）+ `generic_magic_treasure`、`magic_bookshelf_loot`；另有 3 张地图物品（`ancient_battleground_map` 军团前哨 / `citadel_map` 城堡 / `ice_spider_den_map` 寄染废墟）和 lore 书（`lore.citadel_book.*`）
  - 许可是 ARR（项目页 & facts 既有口径）：只能原样装、不能改数据；四件套里的 4 个铁魔法系 jar 仍是 `.disabled`
  来源：拆 `irons_spellbooks-1.21.1-3.16.4.jar.disabled` 的 worldgen + lang（2026-12-18）
- **新找的法术主题结构 mod（1.21.1 / neoforge，Modrinth API 2026-12-18 查 + 拆包）**：
  - **Runeweaver - More Magic**（slug `runeweaver`，`runeweaver-r1.jar` 113,244 B，ARR，1,213 dl，无依赖，r1+mod 2026-03-11）：**14 个 jigsaw 结构**（全是 size 1 的小遗址/小屋：rwaywin / rwcarto 废墟 / rwcontracts / rwdither「Dithering Dungeons」/ rwfarm / rwguild / rwjapan / rwlantern / rwmine（spacing 8 很密）/ rwpillars / rwquarter / rwruins「Ruins of Velen」/ rwtrial（jungle 专属，spacing 60）/ rwwildhut），群系全写死原版主世界（jungle/desert/taiga/forest/plains/swamp/badlands/lush_caves/dripstone_caves）；**jar 里没有 `loot_table/**/chests` 表**（箱子战利品要进游戏看或拆模板 nbt）；无自有群系
  - **Relics: Arcane Abilities**（slug `arcane-abilities`，`arcane_abilities-0.2.8.jar` 567,138 B，ARR，151,769 dl，无依赖，0.2.8 2025-08-13）：**2 个 jigsaw 地牢**，命名空间 `dungeon_echo` —— `maze_manicore`（size 14，y=-80 绝对高度）、`snow_structure`（size 23，y=-24），群系 tag 吃 #is_jungle / #is_forest / desert / plains / savanna / snowy_plains；jar 里也没有 chest 表（同上）；项目页说给 Relics mod 加遗物 + 技能系统（Relics 本身没装，看是否软依赖）
  - **Hexalia**（slug `hexalia`，3,250,067 B，MIT，717,764 dl，1.3.8.3+1.21.1 2026-11-25）：只有 **1 个结构** `herbalist_hut`（size 2，swamp，1 张 `herbalist_hut_chest` 表）→ 体量太小，只能当小档或场景
  - **LNE Wizards Add-On**（slug `lne-wizards`，566,760 B，ARR，137,717 dl，1.3.2+1.21.1 2026-11-26）：**15 个 jigsaw 结构**（6 个 element monolith + arcane/earth/fire/frost/water/wind tower + 沙漠小塔 + plains 商队 + plains 小塔），但 **必选依赖 Wizards(RPG Series) + Spell Engine + 另两个 project**（XvoWJaA2 / Wkc3lwHo / 8ooWzSQP）→ 按之前「More Magic 家族拖整套法术框架」的口径要另议；而且 6 个 monolith 的群系 tag values 是空数组（earth/water/wind = `[]`）、arcane_tower 只吃末地 → 主世界能出的没几个
  - **等拆 / 未拆（只有 Modrinth 口径）**：Even More Magic（`even-more-magic`，28,649,529 B，ARR，9,694 dl，1.869 2025-04-18，依赖 curios + 一个前置，项目页称 160 小遗址 + 18 个特殊结构含浮空巫师塔，全带魔法战利品箱子）、Epic Structures: Witch Huts（`epic-structures-witch-huts`，2,200,720 B，ARR，266,820 dl，1.3.1，无依赖，替换原版女巫小屋为城堡塔楼）、Enchanted: Witchcraft（`enchanted-witchcraft`，3,120,843 B，ARR，574,039 dl，4.2.7，3 个必选前置）、Goety - The Dark Arts（`goety`，98,654,829 B，MIT，7,361,365 dl，3.2.4 2026-12-15，依赖 Curios + Patchouli，项目页提到 mobs/structures + 墓地/荒废小屋/风之祭坛/不祥铁匠铺/埋骨仪式等 builder 作品）、Malum（`malum`，33,585,331 B，LGPL-3.0，634,803 dl，1.8.2 2026-01-12，无必选依赖）、Wandering Wizardry（`wandering-wizardry`，3,060,166 B，MPL-with-ARR-assets，10,265 dl，带 3 个自有群系 + 1 结构 → 新群系不合现有维度模板）
  来源：Modrinth API `/v2/project/{slug}/version?game_versions=["1.21.1"]&loaders=["neoforge"]` + 拆 jar（2026-12-18）
- 不选 / 排除（口径）：**Wizards (RPG Series)**（4,519,814 B，ARR，5,803,850 dl，4 个必选依赖 XvoWJaA2/lP9Yrr1E/onz2NN2n/LrYZi08Q，含 Spell Engine 框架，且自带 village 结构）；**Occultism**（MIT，狂暴仪式自动化、4 个必选依赖，不走副本）；**Ars Nouveau**（ARR，20MB，无必选依赖，但没看到大 boss 结构线索）；**Primal Magick**（MIT，9.4MB，1 个必选依赖 HIuqnQpi，没有结构线索）；**Just Another Witchery Remake**（LGPL-3.0，9,435,962 B，75,733 dl，0.5.43 2026-12-11，无依赖，偏仪式/合成不偏结构）；**Grimoire of Gaia**（ARR，alpha）。
  来源：Modrinth API（2026-12-18）

- **同批补拆（2026-12-18，全部拆包）**：Enchanted: Witchcraft 4.2.7（3,120,843 B）**0 结构 / 0 structure_set**（1 个自有群系）→ 不是副本素材；Wandering Wizardry 1.1.18（3,060,166 B）只有 **1 个结构** `wwizardry:sculk_lab`，群系写死自有 `wwizardry:forgotten_fields`（自带 3 个群系）→ 主世界群系维度生不出，按 D-039/D-053 口径排除；Fiw Bosses 1.3.3（`fiw-bosses-neoforge-1.21.1-1.3.3.jar`，2,029,837 B，GPL-3.0-only，modid `fiw_bosses`）**0 结构 / 0 维度**，是纯数据驱动 boss 框架（jar 里只有 sounds.json，boss 配置运行时生成 `config/fiw_bosses/bosses/*.json`，`/boss reload`）；Grim Kingdoms 2.0.5（9,532,627 B）**65 个 jigsaw 结构**（塔/堡/要塞/独石/小屋，silentgale_citadel / winterhold_citadel / glimmervault_fortress / frostbloom_bastion / weathered_colosseum / decrown_monolith 等；群系 tag 是自有 `#grim_kingdoms:*` 但内容写的是原版主世界群系，抽 5 个核过；2 个 structure_set plains spacing 60 / water spacing 70）；Epic Witch Huts 1.3.1（2,200,720 B）**1 个结构** `epic:witch_hut`（spacing 32/8，swamp/mangrove，11 张箱子表含 magic.json / library.json）；Epic Jungle Temples 1.0.2（4,221,257 B）**3 个结构**（`epic:epic_temple` / `epic_temple_large` spacing 141/87 / `epic_temple_ruin` spacing 32/8，丛林群系，18 张箱子表带 magic.json）。
  来源：拆 `C:\Users\Administrator\AppData\Local\hermes\profiles\mcpack\cache\scratch\mr_magic\jars\*.jar`（2026-12-18）

- **Archivox 2.0.2 本机事实（2026-12-18）**：`ariamather/Archivox`，Apache-2.0，v2.0.2（2026-12-15T04:25:36Z 发），GitHub 22 star、仓库 2026-12-02 建；便携包 `Archivox_2.0.2_x64-portable.zip` 42,406,169 B sha256 `fcee312a8e78ee919947af5c8258cc904017320c5f1b05af5d40ec5ab1d7b63a`（与 Release asset digest 一致），解压在 `E:\Program Files\Archivox\`（挪过，原 C 盘 AppData 已删）。启动后 `archivox-node.exe` 监听 127.0.0.1:4189（Streamable HTTP，`/mcp`，**无状态**：initialize 不回 `Mcp-Session-Id`，之后直接 `tools/list` 也可），`serverInfo.name=Archivox version 2.0.0`，暴露 13 个工具（`scene_state` / `scene_selection` / `scene_context` / `scene_read_blocks` / `scene_parts` / `scene_inspect` / `scene_render` / `edit_preview` / `edit_commit` / `edit_discard` / `edit_receipt` / `domain_describe` / `domain_call`）；默认自带 starter 工程「云杉小屋」19×12×17、306 格。Hermes 连接 `url: http://127.0.0.1:4189/mcp` + `enabled: true` 即可，reconcile 日志 `registered 13 tool(s)`。导出格式：`.voxelproj`(v5) / Java **1.20.1** 平地世界 zip / WorldEdit `.schem` / Litematica `.litematic` / `.nbt` / `.mcfunction` / 基岩；材质库可导入 Java 1.20.1 原版资源或模组 JAR 查方块状态与亚体素（Create/Copycats+）。下载走 `api.github.com/repos/ariamather/Archivox/releases/assets/883258669` + `Accept: application/octet-stream`（github.com 直连被 reset，本机 42MB 下了约 20 分钟）。
  来源：GitHub Release API + README + 本机实测（2026-12-18）
- **2026-12-18 下界撤离舱落位修复（D-142）**：`RaidPod.findBaseY` 下界分支改「中部 [48,80] 找 7 格净空，兜底以 64 上下扩到 [40,108]」，新增 `clearNetherDoorway` 清门外 3×2×2 + 补石地板；`dungeon-manager-1.0.0.jar` md5 `9665d3f4b117df08885a5549369e5c38`。实测：piglin_bastion 舱 (85,80,264)、nether_fortress 舱 (-202,64,-421)，旧版两只都是 y=123。
  来源：实跑（2026-12-18）。
- **小粉彩色包三件已装进实例（2026-12-18 用户「那个小包的资源用起来」）**：`cute-soft-wool.zip`（Cute Pastel Wool，23,659 B，`pack_format` 15，只改了羊毛 16 张）、`Pastelotta.zip`（21,723 B，陶瓦 16 张）、`Pastelcrete.zip`（41,271 B，混凝土 + 混凝土粉 32 张）——三者都只含 `assets/minecraft/textures/block/*.png`，无模型无音效；全 ARR（原样装）。副本存 `E:\Hermes_Program_WorkSpace\mcpack-dev\resourcepacks\`，并拷进实例 `…\versions\1.21.1-NeoForge_21.1.268\resourcepacks\`；`options.txt` 的 `resourcePacks` 改为 `["vanilla","mod_resources","file/cute-soft-wool.zip","file/Pastelotta.zip","file/Pastelcrete.zip"]`，`incompatibleResourcePacks` 写 `["file/cute-soft-wool.zip"]`（它只有 format 15，1.21.1 是 34）。原版 vs 粉彩的对照图：scratch `mr_magic/renders/pastel_compare.png`。Archivox 渲染用的是自己的贴图，看不到这层效果，得进游戏看。还没进游戏目测。
  来源：Modrinth API + 拆 zip + 改 options.txt（2026-12-18）

- **童话感方块 mod 已进实例（2026-12-18，D-144）**：`mods/` 新增 9 个 jar：`handcrafted-neoforge-1.21.1-4.0.3.jar`（7,132,842 B md5 `0f875f57…`）、`arts_and_crafts-neoforge-1.21.1-1.6.1.jar`（4,547,904 `4a427a77…`）、`letsdo-meadow-neoforge-1.4.12.jar`（2,300,513 `bd627c1f…`）、`letsdo-farm_and_charm-neoforge-1.1.31.jar`（2,881,634 `1e5335a5…`）、`letsdo-lilis_pottery-neoforge-1.0.3.jar`（893,592 `8fa5ec82…`）、`letsdo-herbalbrews-neoforge-1.1.4.jar`（760,078 `5bc03aac…`）、`resourcefullib-neoforge-1.21-3.0.12.jar`（484,332 `32da8890…`）、`jinxedlib-neoforge-1.21.1-1.0.4.jar`（69,628 `e2875872…`）、`letsdo-foundation-neoforge-1.1.0.jar`（784,047 `25541640…`）；Architectury 13.0.12 原本有。按 jar 里 mods.toml 核过 required 依赖全齐（0 缺）、mods 目录共 77 个 modid。**未启动游戏验证**。
  来源：Modrinth API + 装 jar + 核 mods.toml（2026-12-18）
- **Archivox 材质库不认模组方块（2026-12-18 实测）**：`materials.search` 查 `chalk` / `handcrafted` / `meadow` / `pottery` 全 0 命中（只有原版 1.20+ 方块，`cherry_planks` 那种能查到）——Archivox 的 3D 预览用不了这些 mod 方块，除非在桌面端材质库里导入 jar（没试）。
- **方块工坊（BuilderMCP）能吃到童话方块 mod，已跑通（2026-12-18）**：MCP `import_resource_pack` 被应用设置禁用（回 `Resource pack import is disabled. Enable it in the editor's MCP settings.`）；改成直接写它的库：`%APPDATA%\com.iafenvoy.buildermcp\resource-packs\<毫秒时间戳>-<uuid4>\pack.json`（`{"id","name","kind":"jar","path"}` 指向 mods 里的 jar）+ `order.json` 追加 id，重启 `buildermcp.exe` 生效（`order.json.bak` 是备份）。**id 必须是 `<13位毫秒>-<标准uuid4>` 形，乱写的 id 会被忽略**。登记 handcrafted / arts_and_crafts / meadow / farm_and_charm / lilis_pottery / herbalbrews 六个 jar 后 `search_palette` 能查（如 `handcrafted:cherry_bench`、`arts_and_crafts:pink_plaster`、`meadow:pine_log`、`lilis_pottery:vase`、`herbalbrews:tea_kettle`）。用它 549 块造「童话茶屋」：粉刷墙 + 松木柱 + 粉玻璃 + 粉/白陶瓦碎片五层阶梯顶 + 樱桃长椅/粉坐垫/花瓶/茶壶/花盆/黄垩岩小径，`capture_screenshot`（preset isometric，width 900，正交）得图 `scratch/mr_magic/renders/bm_teahouse.png`；`save_project` 导出 `E:\Hermes_Program_WorkSpace\mcpack-dev\fairytale-staging\teahouse-test.nbt`（3,464 B，549 块）。注意 BuilderMCP 的 MCP 会话是 stateful 的（POST /mcp initialize 拿 `Mcp-Session-Id` 头，后续每请求带它）；Archivox 是无状态的（不带）。

## 赛博义体 mod 候选（2026-12-18 用户发的 B 站视频列了 7 个，逐个查了版本）

- 有 1.21.1 NeoForge 构建的 4 个：**Cyberware: Reforged**（CF `cyberware-reforged`，`cyber_ware_port-1.21.1-1.7.1.jar`，原作 cyberware 的非官方移植，164.3K 下载）、**Cybernetics**（CF `cybernetics`，作者 perigrine333，`createcybernetics-0.4.6b-neoforge-1.21.1.jar`，100+ 植入体，260.4K 下载，项目页写明 **REQUIRES IRON'S SPELLS 'N SPELLBOOKS**（我们已停用）/ 带魔法符文义体）、**Minepunk**（CF `minepunk`，`minepunk-6.0.2-neoforge-1.21.1.jar`，implants/guns/ripperdocs）、**Cyberpunk Sandevistan**（CF `cyberpunk-sandevistan`，`cyberpunksandevistan-2.0.3-neoforge-1.21.1.jar`，最新 6.2.0 对应版本未核）。
- 只有 1.20.1 Forge（1.21.1 用不了）的 3 个：**Project: Edgerunner**（Modrinth，1.2.0 是 1.20.1 Forge，Palladium 附属，CC-BY-NC-SA-4.0）、**Zoe Isn't Cyberpunk**（CF 最新 `zoe-2.2.5-forge-1.20.1.jar`，ARR，1.20.1/1.19.4）、**Cyber Craft Remake**（CF，1.20.1 Forge pre-release 1.1.4，ARR，3.3K 下载）。
  来源：CurseForge 项目/文件页 + Modrinth 版本页（2026-12-18 查）
- **Cyberpunk Sandevistan 6.2.1 拆 jar（2026-12-18 用户「你来了解内容」）**：`sandevistan-6.2.1.jar` 11,453,638 字节（1.21.1 NeoForge release，2026-12-14 上传，CF 项目 1426786 作者 QKThr4）。mods.toml：modid `sandevistan`、**license MIT**（CF 网页另标 All Rights Reserved，两处不一致）、只需 neoforge ≥21.1 + 1.21.1，Create 可选。内容：264 条物品 lang、98 条 JSON 配方、62 条配方进度、7 张实体掉落表、6 个 biome modifier（4 种矿 锂/铅/铝土/钛 + 6 种机器人 natural spawn，全走 `#minecraft:is_overworld` 标签 → 副本维度也会长）、1 个结构模板 `structure/village/ripperdoc_clinic.nbt`（无自有 structure_set）；类包 `com/sandevistanmod/{energy,robot,tool,net,jei,registry}`。档位：多数植入体 I–III，喷气背包 / 方舟反应堆 / 螳螂刀有 IV；92 个带档位后缀的物品键；Sandevistan 5 个型号（Militech Apogee / Falcon / Dynalar / Zetatech / QianT Warp Dancer，行为不同：dodge%、slow%、时长、Zetatech 伤害翻倍、QianT 防御）。内置阶梯：村庄义体医生（`entity.minecraft.villager.ripperdoc`，Ripperdoc）绿宝石卖/装/拆 + License II/III/IV 任务（`sandevistan.bench.locked`：没做执照对应档配方锁）；Cyberware Load 条（Sandevistan +30%、每臂 +10%、每芯片 +5%…）→ Insanity → Cyberpsychosis（20% 起涨，100% 失控）；Sanity Pill / Immunosuppressant / Neural Stabilizer 三种药可压；芯片永久扣 Mind 上限。操作键：V 开关、TAB+滚轮切能力 + R 用、G 眼、H 扫描、J 面板、Injector 键。能源线：FE 电池 2k–30k、充电器、燃料/热能/太阳能/风力发电、储能电池、电缆（可连任意 FE 方块，与 RS 共用 FE）。机器人 6 种（Scrap Drone / Mechanical Dog / Security Robot / Robot Zombie / Robot Skeleton / Robot Creeper）掉 Scrap；`sinal_de_alerta` 召 3 波机器人 raid，lang 写 Only works in the Overworld；Anti-Raid Statue 挡 150×150 内 raid。**全未进游戏实测。**
  来源：拆 jar（2026-12-18，下载副本 `scratch/sandevistan/sandevistan-6.2.1.jar`）
- **另外三只 1.21.1 赛博义体 mod 拆 jar（2026-12-18，用户「其他的mod呢」）**：
  - **Cyberware: Reforged**（Modrinth slug `cyberware-reforged`，`cyber_ware_port-1.21.1-1.7.0.jar` 882,721 B，MIT，modid `cyber_ware_port`，老牌 Flaxbeard's Cyberware / Robotic Parts 的非官方移植；CF 上已到 1.7.1；必选依赖只有 neoforge ≥21.1.217 + 1.21.1，JEI/EMI 可选）：12 个部位槽（arms/bones/boots/brain/eyes/hands/heart/legs/lungs/muscle/skin/stomach）的 cyberware + 升级件（70+ 物品）、**Essence 耐受度**（装太多会死，靠 neuropozyne 抑制剂压一天）、手术舱手术（装/拆会扣血、缺原件会残废/死——缺脑/缺骨/缺心/缺肺都有对应死法文案）、供电（battery/charger・FE 消耗与产能）、组件（actuator/plating/reactor/storage 等）；怪物：Cyber Zombie / Cyber Creeper / Cyber Skeleton / Cyber Wither Skeleton / Cyber Wither；结构只有 1 个（村庄 ripperdoc clinic 用 /place 或代码建，无 jigsaw structure json）；**自带 Better Combat 的 katana weapon_attributes**；loot modifier 把 `robo_surgeon` 塞进下界要塞箱子（30%）。
  - **Cybernetics**（Modrinth slug `createcybernetics`，`createcybernetics-0.5.3-neoforge-1.21.1-HOTFIX.jar` 81,459,553 B，MIT，modid `createcybernetics`，作者 perigrine333；**所有依赖都是 optional**（create / northstar / caelus / farmersdelight / create_enchantment_industry / cold_sweat / epicfight / bettercombat / corpse），铁魔法只是 `compat/ironsspells/*` 的软兼容，**不是硬依赖**——之前 CF 页搜索片段写「REQUIRES IRON'S SPELLS」已与 jar 不符）：1629 条 lang、638 个 item 键、100+ 植入体（按部位/器官；螳螂刀按材质分档 铜→铁→金→钻→下界合金→钛）、**Humanity 代价**、cyberpsychosis、quickhack/microprogram/macroprogram + cyberdeck + cyberspace、全身体换装 FBC（8 个型号的 lab 模板）、Tanner 画像等；**自带 6 个 jigsaw 结构**（data_center / lab / netrunner_hideout_surface / netrunner_hideout_underground / ripper_clinic / tattooist_hut，62 个 nbt 模板）、有 smasher / cyberzombie / ripper / hogboy 等 spawn egg；有 zh_cn。
  - **Minepunk**（CF `minepunk`，`minepunk-7.7.4.2-neoforge-1.21.1.jar` 9,480,580 B，**MCreator 生成**，license「Not specified」，modid `minepunk`，version 标 1.0.0）：973 条 lang（**只有 en_us + ru_ru，没有 zh_cn**）、属性点（Body/Reflex/Cool/Intelligence/Tech）+ 阈值解锁 + token、植入体菜单 [I]、Ripperdoc 实体 + 植入体商店、Sandevistan 多型号（Dynalar/Zetatech/Falcon/Apogee/QianT/David's）、Berserk、Kerenzikov、螳螂刀/大猩猩臂/Kiroshi 眼、quickhack（RAM/cyberdeck）、酒/食物/NPC、**自带月球维度**（`data/minepunk/dimension/moon.json`）+ 2 个结构（ripperdoc_station/space_village，jigsaw）+ 矿（cyberium_ore）。
  - 另外 3 个（Project: Edgerunner / Zoe Isn't Cyberpunk / Cyber Craft Remake）只有 1.20.1 Forge，没拆。
  来源：拆 jar（2026-12-18，副本在 `scratch/cybermods/`）

- **Sandevistan 6.2.1 的 License 任务实际要求（jawa 反编译 `com/sandevistanmod/logic/Quests.build`，2026-12-19）**：三档任务，按 `Quest(tier, objs, emeralds, levels)` 构造——
  - License II：杀机器人 ×10；交 `sandevistan:lingote_aco`(220)×16、`componente_melhorado`(80)×6、`capacitor`(90)×4；奖励 24 绿宝石 + 5 级 + 解锁 II 档（料值 4,360）
  - License III：杀机器人 ×20；交 `componente_alta_precisao`(250)×6、`nucleo_computacional`(730)×2、`fluido_refrigerante`(50)×4；奖励 48 绿宝石 + 10 级（料值 3,160）
  - License IV：杀机器人 ×30；**杀 `minecraft:wither` ×1**；交 `componente_alta_precisao` ×8、`nucleo_computacional` ×6；奖励 96 绿宝石 + 20 级（料值 6,380）
  - **没有 Warden 目标**——`sandevistan.quest.rip.accept.4` 的台词 “Bring me the Warden and the Wither” 只是嘴炮；`quest.obj.active`（时停累计）lang 键存在但 build 里没用到（之前记的「要杀 Warden + Wither」是只看台词，已更正）
  来源：jawa 反编译 `sandevistan-6.2.1.jar` 的 `Quests.class`（2026-12-19）

### 原版村民交易界面的条数上限（2026-12-19，javap 反查 mc-1.21.1-official-client.jar `MerchantScreen`）

- **没有硬数量上限**：一屏 `NUMBER_OF_OFFER_BUTTONS = 7` 行，`MerchantOffers.size() > 7` 就有滚动条（`renderScroller`：`offers.size()+1-7 > 1` 才画）；滚轮 `mouseScrolled` 把 `scrollOff` 夹在 `[0, size-7]`，`mouseDragged` 拖滚动条同一套。所以军械商 9 条货全部点得到，只是后 2 条要滚一下（8–9 条时滚动条才出现）。
- 真正受限的是**价格形态**：每条 `MerchantOffer` 只能收最多两种物品（`ItemCost` 各 ≤ 堆叠上限 64），挂不了余额数字、批量购买、条件解锁；条目多了就得滚。
- 界面上每条只画物品图标 + 物品名（名字长的会被截，hover 出全名）。
  来源：`javap -p -c` `net.minecraft.client.gui.screens.inventory.MerchantScreen`（本机 2026-12-19）

### 1.21.1 实体跨维度 `teleportTo` 的实体/字段去向（2026-12-19，javap 反查 neoforge-21.1.268-client.jar `Entity`/`LivingEntity`/`ServerLevel`）

- `Entity.teleportTo(ServerLevel, x, y, z, Set<RelativeMovement>, yRot, xRot)`：目标 level == 自己 level → `moveTo + teleportPassengers + setYHeadRot`（同一实体）；跨维度 → `getType().create(pLevel)` 造**新实体** → `restoreFrom(this)` → `moveTo` → 旧实体 `setRemoved(CHANGED_DIMENSION)` → `pLevel.addDuringTeleport(新实体)`（再走 `addPlayer`/`addEntity`）。
- `Entity.saveWithoutId` 写 `UUID`（`putUUID`），`Entity.load` 读回 `UUID`（`hasUUID` → `this.uuid`）→ 跨维度 `restoreFrom` 出的新实体 **UUID 不变**；`NeoForgeData`（守护协议的 owner）、`PlayerCreated`、`HurtByTimestamp`（→ `lastHurtByMobTimestamp`）也往返；`remainingPersistentAngerTime` 在 LivingEntity 的持久愤怒数据里同样往返。
- **`tickCount` 不落盘**（`saveWithoutId` 无它，只有 ServerLevel 的 tick 里 `tickCount++`）→ 读档 / `restoreFrom` 后 `tickCount` 从 0 起；而 `lastHurtByMobTimestamp` 会带回来。`lastHurtMobTimestamp` 不落盘（回来是 0）。
- 更正 D-162 里「新实体 UUID 会变（saveWithoutId 不带 UUID）」：实测字节码是 UUID 保留。

### IronGolem 持久愤怒计时（2026-12-19，javap 反查 `IronGolem`/`NeutralMob`）

- `IronGolem.PERSISTENT_ANGER_TIME = TimeUtil.rangeOfSeconds(20, 39)`（20–39 秒）。
- `NeutralMob.updatePersistentAnger(level, flag)`：目标换了（≠ persistentAngerTarget）→ `startPersistentAngerTimer()`（重置成 20–39 s 随机）；`remaining > 0` 时只有「目标 != null 且 目标类型 == PLAYER 且 flag=true」不递减，其余情况每 tick -1；目标没了且 persistentAngerTarget 解析出来是 `Mob` → 直接 `stopBeingAngry()` 清零。
- 即：对**玩家**结仇的计时不会自己走完（玩家必须死/失去目标），对怪结仇的正常倒计时；绑了守护协议的铁傀儡（`isPlayerCreated()==true`）`canAttackType(PLAYER)==false`，不会以玩家为目标。来源：上述类字节码（本机 2026-12-19）
- 附：`offerFlower(true)` 把 `offerFlowerTick=400` 并 `broadcastEntityEvent(11)`（客户端 `handleEntityEvent(11)` 同样置 400；byte 34 置 0），`aiStep` 每 tick 递减；客户端 `IronGolemFlowerLayer.render` 只看 `getOfferFlowerTick()!=0` 就画手持虞美人（原版模型/贴图，纯服务端状态即可见）。来源：`javap -c -p` `IronGolem` / `IronGolemFlowerLayer`（2026-12-19）

### 撤离条件物品 tag、DH 生成半径、Let's Do 移除（2026-12-19）

- **1.21.1 原版物品标签 `#minecraft:fishes`** 内容（`data/minecraft/tags/item/fishes.json`，取自 `D:\MC\.minecraft\libraries\net\minecraft\client\1.21.1-20240808.144430\client-1.21.1-20240808.144430-extra.jar`）：`minecraft:cod`、`cooked_cod`、`salmon`、`cooked_salmon`、`pufferfish`、`tropical_fish`（6 种，生熟都含）。
  来源：unzip 读 jar 内文件（本机 2026-12-19）。
- **渔夫小屋 tag 条件实测**（2026-12-19，存档副本 `d163-test` + datapack `d163`，1 名玩家）：`dungeon status` 交 `salmon 3` + `tropical_fish 2` 后从 `✘ 提交 鱼 0/5` 变 `✔ 提交 鱼 5/5`（清掉玩家原背包为初始，未持鱼 0/5）；证据 `mcpack-dev/dungeon-manager/evidence/2026-12-19-d163-fishing-hut-tag.txt`。
  来源：本机实测（2026-12-19）。
- **Distant Horizons 3.4.1 的 `[server] maxGenerationRequestDistance` 单位是区块**：`AbstractDhServerLevel` 的 `lambda$registerNetworkHandlers$0` 里算 `DhSectionPos.getChebyshevSignedBlockDistance(sectionPos, playerPos) / 16`（int）再跟 `Config.Server.maxGenerationRequestDistance` 比，超了抛 `RequestOutOfRangeException("Distance too large: X > N")`；默认 4096 = 4096 区块。`chunkGeneratorMode = "FEATURES"`（默认）让 DH 世界生成线程自己算地形（挂 Tectonic 的 mixin），`PRE_EXISTING_ONLY` = 只用真实已生成区块建 LOD。
  来源：javap `com/seibel/distanthorizons/core/level/AbstractDhServerLevel` / `core/multiplayer/server/FullDataSourceRequestHandler`（本机 2026-12-19）。
- **上一局副本卡顿的日志证据（2026-12-19 用户局，15:18–16:38）**：`logs/2026-12-19-2.log.gz` 里 `Can't keep up!` 共 18 次，两次进副本后的第一小时内差不多每 30–60 秒一次 `Running 2054–2864ms or ~40–57 ticks behind`（max 6476ms/129 ticks @16:10:40 撤离时）；`logs/debug-2.log.gz` 里 `DH-World Gen Thread[1..4]` 共 17 行、`15:58:20` 起加载 Tectonic `BlendingDataMixin` 并在副本维度里生成。副本创建时 DH 对每个 `dungeonmanager:raid_N` 都起 `DhClientServerLevel` + `WorldGenerationQueue`（`Started DhClientServerLevel ...@dungeonmanager:raid_N`）。
  来源：读 `D:\MC\.minecraft\versions\1.21.1-NeoForge_21.1.268\logs\`（2026-12-19）。
- **实例配置现状（2026-12-19 改后）**：`config/DistantHorizons.toml`：`realTimeUpdateDistanceRadiusInChunks = 32`、`maxSyncOnLoadRequestDistance = 32`、`maxGenerationRequestDistance = 32`、`chunkGeneratorMode = "PRE_EXISTING_ONLY"`、`ignoredDimensionCsv = "minecraft:overworld"`；备份 `DistantHorizons.toml.bak-before-d163-raidgen`。
- **Let's Do 系列已从实例移除（2026-12-19）**：`mods/` 移走 5 个 jar（`letsdo-meadow 1.4.12` 2,300,513B / `letsdo-farm_and_charm 1.1.31` 2,881,634B / `letsdo-lilis_pottery 1.0.3` 893,592B / `letsdo-herbalbrews 1.1.4` 760,078B / `letsdo-foundation 1.1.0` 784,047B）+ 6 个配置（`farm_and_charm-common/-startup`、`foundation-common`、`herbalbrews-common`、`meadow-common/-startup`），存 `mcpack-dev/letsdo-staging/{mods,config}/`；`mods/` 生效 jar 数 57 → 52。`handcrafted` / `arts_and_crafts` / `resourcefullib` / `jinxedlib` 保留。起主菜单 0 ERROR。
  来源：本机文件操作 + `launch-instance.py` 启动日志（2026-12-19）。

## 抖音「三位一体x熵」126 集那个赛博义体模组 = Create: Chromeware（2026-12-20 查）

- 识别依据：视频章节里 手术台/机械臂、普通+军用两级抗排异药剂（金苹果+粗制药水 → 附魔金苹果升级）、义体容量→人性值/赛博精神病、Cyberdeck 快速破解（要义眼）、全身机械改造（Body Pod）都对上 CF 项目 `cyberpunk2077-mod`（breenihilation，标题 **Create: Chromeware**，modid `chromeware`）。1.21.1 NeoForge（另有 1.20.1 Forge 不稳定 beta）；**硬依赖 Create（机械动力）6.0.x**——我们实例 63 个 jar 里没有 Create；可选依赖 TACZ / Superb Warfare / Vista / SecurityCraft / Hemodynamics 等。
- 内容：5 个方块（Surgery Chair / Augment Table / Body Pod / Standard Grade Immunosuppressant / Military Grade Immunosuppressant）+ 229 物品、70+ 植入物；3D 斯安威斯坦 / 螳螂刀 / 单分子线 / 投射物发射系统、Gorilla Arms；Cyberdeck 快速破解；手术椅 + 机械臂手术（不用义体医生）；人性/负荷/赛博精神病（0% 变赛博精神病，周围怪敌对，军用免疫抑制剂或死亡才恢复）；肢体系统/假肢、义体可重染色。
- 成熟度/许可：作者自标 WIP（数值/效果/配方全是占位，许多功能没做）、FAQ 明说「不是为多人游戏设计的」；不做 NPC / MaxTac / 任务 / 枪 / 载具 / 死亡掉植入体；CF 记录 All Rights Reserved（MC百科标闭源）→ 只能原样装，不能抠资源/改；CF 173.5K 下载、项目约创建 1 个月前、12-08 发 1.4.0、12-11 发 1.4.3（版本翻得快）。附属 Immersive Chromeware（Coffej_co，ARR，3.0.0，12-08）：冰浴进网络 + 破译协议小游戏、Soulkiller/Mikoshi、断肢、cosmetic 义体、Cyberbody（Eclipse / Synthetic / 亚当·重锤 2.5 格高）、注射器式免疫抑制剂（10 发，标准/军用）。
- 对照现行选型 **Cybernetics 0.5.3**（`createcybernetics`，MIT，无硬依赖，81MB，1629 lang / 638 item 键，100+ 植入物、螳螂刀 6 档材质、骨骼 sandevistan、cyberdeck + quickhack shard + micro/macroprogram + cyberspace 维度、Humanity / cyberpsychosis、FBC 8 型号、6 个 jigsaw 结构、自带 zh_cn 1154 + 我们补 527）：已为它铺两章（cyber_lab / cyber_hideout）、347 件定价进 prices.json、生化刷怪与钛矿隔离、残骸义体去弓改臂炮、lab 战利品表覆盖；D-181（12-20）已请离 Sandevistan 6.2.1 并删 cyber_clinic，霓虹界现在只剩这两个副本、义体授权/cyberpunk 钥匙门尚未进 world_rule_keys。
  来源：CurseForge 项目页 + blocksitems.com + 抖音视频章节文本（2026-12-20 查）。

## 用户拿来对比的两家地图（2026-12-20 用户发抖音链接，「人家地图」）

- **血月月月月《凌城》系列**：「【MC】耗时一年制作真正能玩的赛博朋克世界！？丨RPG剧情向地图丨」——B 站/抖音的**手工 RPG 剧情向地图**，凌城系列从 2022-10 起更（B 站个人空间「系列·凌城RPG地图进度」8 期，2023-07「凌城：九龙天基」自称两年打造），单人搭城，靠光影+材质出效果。不是可复用的副本/结构资产。
  来源：B 站空间与搜索页、233乐园转载（2026-12-20 查）。
- **糖羊东京日记本《Bleed Zone 7 / 痕：七号区》**：1.20.1 Forge 大型生存模组（+ 整合包 1.0/1.1），修仙十境 + 世界道武器 + 「机械纪元」维度（赛博废土 + 霓虹城市，城市由**成批预制建筑**生成，0.0.9 版起换成全新建筑组并给了维度重置入口）；另有团队/人数缩放 Boss/多人仇恨；BBSMC 整合包页标「保留所有权益/无许可证」。1.20.1 Forge，不兼容我们 1.21.1 NeoForge。
  来源：CurseForge 文件页、modpacks.ch、bbsmc.net（2026-12-20 查）。
- **我方霓虹界实际尺寸（2026-12-20 量）**：`cyber_hideout.nbt` 33×14×33、palette 31、blocks 11025；`cyber_lab` 用的 `createcybernetics` 自带结构全是小块 jigsaw（ripper_clinic 9×7×14、netrunner_hideout1 12×6×7、data_center1 15×6×10、tattooist_hut 5×5×5，lab/ 下 62 个模板）。对照上文两家的体量，用户评「小儿过家家」成立。
  来源：本机解 NBT（2026-12-20）。
- **可借的现成赛博城美术源（2026-12-20 查，未装未测 → 2026-12-20 晚已装实测）**：`CityWorld ReForged`（Sablednah，GPL-3.0-only，NeoForge 21.1.251+ / 1.21.1，世界类型级程序化城市生成）+ `CityWorld: Cyberpunk`（同作者，**GPL-3.0-only，art/ 贴图/招牌/广告/车模型同许可**（GitHub `Sablednah/CityWorld-Cyberpunk`「Licence and credits」），需 CityWorld ReForged 7.5+；霓虹赛博城世界类型：招牌塔楼、小吃街、小巷垃圾涂鸦、公司金字塔、全息、飞车，自己没抄 Neon Alley 那三个）；街道细节模组 `Neon Alley`（线缆/售货机/空调外机/蒸汽/涂鸦，1.21.1 NeoForge）、`Neon Signs Unlimited`、`One Thousand Cyberpunk City Signs`（1000 块现成招牌，1.21.1 NeoForge）。注意：CityWorld 是 world-type 整城生成，不是可塞进 512 格一次性副本维度的结构，可行性未测。
  - 已装版本：`cityworld-7.7.1+mc1.21.1.jar`（md5 `40a60b7b5a274e050cf6e72e57fbac01`）+ `cityworld_cyberpunk-1.0.1+mc1.21.1.jar`（md5 `10c806a55770974f9f2044c6d5451975`，required 依赖 `cityworld [7.5,)`，无其它必需依赖）。两 jar 已进实例 mods/ 和 `mcpack-dev/cityworld-staging/`。实测：改 `level.dat` 的 overworld generator 为 `cityworld:city`（settings `cityworld_cyberpunk:cyberpunk`、style `modern`、biome_source `cityworld:climate`）能生成整城（存档 `cityworld-show`）。风格拆解与 85 个方块贴图色板见 `cityworld-cyberpunk-style.md` / `cityworld-cyberpunk-palette.html`；160 blockstates、1550 贴图、只有 en_us（357 键）。
  来源：CurseForge 项目页 + GitHub Sablednah/CityWorld-ReForged、Sablednah/CityWorld-Cyberpunk（2026-12-20 查）。

## 进副本卡顿实测归因（2026-12-21）

- **DH 已排除**：`logs/debug.log`（12-21 17:50–18:03，玩家 yzshhui，幽灵海盗船 + 荆棘城堡两局）`DH-World Gen Thread` **0 行**，副本维度仍照常起 `DhClientServerLevel`/`WorldGenerationQueue` 但不再自己算地形 → D-164 的 `PRE_EXISTING_ONLY` + 32 区块 cap 生效，卡顿另有源头。
- **卡顿全部落在服务端主线程的同步世界生成**（`latest.log` 5 次 `Can't keep up`：3721 / 4280 / 6916 / 7413 / **20473** ms）：
  - 准备期 `RaidPreparation` 把 locate → 结构区块 → 舱体 → 装饰串在一个 tick 里：`locate` 770 / 3623 ms、`structure chunk ... generated in 2744 ms (217 pieces)`、`extraction pod ... chunk 2002 ms`、`preparation built ... in 6046 ms`
  - 传送后 17:52:48.7→17:52:54.5 六秒 debug 整份无输出（主线程生成玩家周围区块），紧接着报 6916 ms
  - 进本后走动每 10–20 秒一次 3.7–7.4 秒（新到区块 = 全套 overworld 噪声 + WDA jigsaw）
  - 撤离 17:56:14.948 → 17:56:35.110 之间 **20.2 秒整份 debug.log 零行**（服务端和客户端都没输出）、409 ticks behind —— 这段未定位，需 spark/F3 帧时间
- **霓虹界数据中心另有自家代码账**：`RaidCyberDecor.applyCity` 以撤离舱为心扫半径 96 格 = 169 区块，逐块 `level.getChunk` 强制生成；12-21 早上 3 局 `preparation built` 37916 / 44090 / 42077 ms，日志里 `city decor: scanned 169 chunk(s) r=94 ... in 37964 ms (chunk load 30050 ms, scan 7906 ms)`。同一段在 cyber_hideout 上是 7560 ms（半径被边界收小）。
- **为什么主世界不卡**：主世界是空岛（Skyblock 生成器 + 5×5 平台），基地附近几乎不触发地形生成；副本维度是 overworld 噪声（Tectonic 3.0.28 重写 density function）+ 上百 piece 的 jigsaw 结构，而且一次性维度每次都是全新种子、没有旧区块可复用。
- 实例现状：Intel Core 5 210H（8C/12T）、16 GB、Samsung NVMe；`options.txt` `renderDistance=5` / `simulationDistance=7` / `maxFps=60` / `graphicsMode=0` / 无光影包；`mods/` 57 个 jar（含 tectonic 3.0.28、cityworld 7.7.1 + cyberpunk 1.0.1、DistantHorizons 3.4.1）。
- **实例路径变更（2026-12-21 核对）**：实例现在在 `E:\Program Files\PCL2\.minecraft\versions\1.21.1-NeoForge_21.1.268\`（旧记录里的 `D:\MC\.minecraft\...` 已不存在），日志在其 `logs/` 子目录。

  来源：读本机实例 `logs/latest.log`、`logs/debug.log`、`logs/2026-12-21-*.log.gz` + `dungeon-manager` 源码 `RaidPreparation` / `RaidDimensionFactory` / `RaidCyberDecor`（2026-12-21）。

## 用户 2026-12-21 深夜~12-22 零点提的 11 个候选 mod：1.21.1 NeoForge 版本核实

油炸石灰在群里连发 11 个 CurseForge 链接（原话「加」「我想要这个」「还有监狱副本」「还有成品」「还有猎人」），以下逐个查 files 页确认能否进本包（1.21.1 NeoForge）。

**有 1.21.1 NeoForge 文件（能装）**

- **Witcher Creatures**（sikorski1）：`witcher_creatures-neoforge-1.21.1-0.7.0.jar`，6.7 MB，2026-12-06 上传，37 下载。mod 自标 alpha；1.21.1 停在 0.7.0，而 26.1.2 / 26.3 已到 0.8.0（`...-neoforge-26.3-0.8.0.jar` 2026-12-14）。内容 = 猎魔人风格怪物 + 炼金台/药水/剑油/炸弹 + 法印（独立选择菜单 + 耐力 HUD，按键可在控制里改）。全项目只有 5 个文件。
- **Orient's Hotpot Chronicles 之晗的火锅物语**（Orient / 蘧白川 mryt233）：1.21.1 Fabric/NeoForge（主版本），当前 `0.3.1-alpha`，最低 NeoForge 21.1.186，内置 `orient_framework 0.2.2` 无需另下。纯生活玩法：灶台+铁/铜锅、6 汤底 4 档辣度、9 作物 9 野植、豆腐工坊、15 蘸料、竹筷互动、桌子 16 层叠、围裙、2 个火锅小游戏、24 成就、JEI/REI/Jade 原生支持、71 套 LabPBR 贴图。源码 MIT，素材 CC BY-NC-SA 4.0。
- **Crazy Hunters: Manhunt AI**（DeamON）：`Crazy Hunters - 3.1.0 Neoforge 1.21.1`，1.6 MB，2026-12-21 上传。猎手 AI（会建会挖会追，躲墙后也不安全）。老版本 1.20.1 名 `CrazySpeedrunManhunt` 已标 Legacy。
- **Straja**（dwurdy）：NeoForge **21.1.x / 1.21.1 / Java 21**（项目页 Requirements 明写）。警局/监狱/军队 RP 系统：NPC 柜台（接待员/教官/秘书/军械师/档案员/指挥官/狱警）、6 题入警考试、按分钟发实体硬币工资、巡逻 NPC 抓通缉玩家入狱、保释/上诉/越狱/造假证件/面具。**前置 Envelope 0.6.2+ 必需**；可选 Ady's Decorations 当默认硬币、Vampirism。自带 64:1 四级硬币阶梯（bronze/brass/silver/gold），**与 `mcpack_economy` 是两套货币**；游戏内文本为罗马尼亚语（物品名与部分界面有英文）；LGPL-3.0-only；`/straja setup` 三步配置；约 120 条规则可 `/straja policy set` 热调。

**没有 1.21.1（装不上）**

- **The_Stalker**（pajaropvp）：全部 9 个文件只有 26.3 / 26.4 两个游戏版本（最早 `stalker-1.0.0.jar` 也是 26.3），**没有 1.21.1**。
- **The Outriders Anomaly Infection**（ApocolucciaZ）：4 个文件全是 `outriders_monster-*-forge-1.20.1.jar`（最新 1.132.3，60.5 MB，2026-12-21），**只有 1.20.1 Forge**。内容体量大（81 种生物、9 个 Enoch 群系、三阶段感染扩散到主世界、Trench Town / Rift Town / Infested Munot 三座城、10 件武器、3 套传奇甲、4 个职业核心）。
- **METRA ULTIMAL**（DUCANHBIN / TEAM DAB）：项目页 Technical Information 明写 **Minecraft Java 1.20.1 / Forge 47.x / Java 17**，GeckoLib 4 可选。60 格可变形的 LUNA Metra 机甲 + 100 格 Metragodzilla boss。
- **Project Ascension**（Autocrat）：**Beta 1 / Minecraft 1.20.1 / Forge**，**必需 BioForge 2.2（单独下载）**。实验室派系 + 雇佣研究员 + 病毒/寄生虫/DNA 三条变身路线 + 克隆 Vatborn 兵团。
- **Make Tarkov**（immse_，项目名 Make Tarkov / 文件名 `extraction-raid-forge-*`）：46 个文件全为 `extraction-raid-forge-1.20.1-*`（最新 1.6.18，8.4 MB，2026-12-21），**只有 1.20.1 Forge**。这是个搜打撤（extraction raid）玩法的 mod，玩点与本包骨架高度重合但版本不符。
- **Soul Link Speedrun**（zenzty）：Fabric Loader 0.18.4+ / Fabric API，**只有 Fabric，且只支持 1.21.11 / 26.1 / 26.2**；服务端 only，自带 Fantasy 库做每局临时世界生成，玩法是共享血量/饥饿/背包 + 一死全灭 + 打末影龙计时。与本包的维度体系、双人同局存档逻辑是两套。
- **cosy-fair还有游乐场**：用户贴的 `https://www.curseforge.com/minecraft/mc-mods/cosy-fair还有游乐场` 是 404（CurseForge 的笑话 404 页），链接本身带中文后缀，抓不到项目 → **slug 未核实，需用户重发**。

**版本够但要注意的**

- **Simple Voice Chat: Voice Physics**（Shamanalle）：1.21.1 走 `voice-physics-forge-neoforge-…` 同一个文件（NeoForge 1.20.1–26.3 覆盖），**但它是 [Simple Voice Chat](https://www.curseforge.com/minecraft/mc-mods/simple-voice-chat) 的附属**，规则是客户端/服务端各自独立生效（不装的人也会听到穿墙闷音）；与 Sound Physics Remastered 可共存（一个开关决定声音走谁的墙）。本包当前**没有装 Simple Voice Chat**，要装得连前置一起。

**判断口径（2026-12-22）**：11 条里 4 条能装进 1.21.1 NeoForge（Witcher Creatures / 火锅 / Manhunt AI / Straja），4 条卡 1.20.1 Forge、1 条卡 26.x、1 条只有 Fabric、1 条链接 404。能不能装 ≠ 该不该装：Straja 自带另一套硬币经济与 Envelope 前置、罗马尼亚语文本，和 `mcpack_economy` 直接撞；火锅是纯生活向，不影响搜打撤但会增加 jar 数与加载（实例已 57 个 jar，Intel Core 5 210H / 16 GB）。

  来源：各项目 CurseForge files 页（`/files/all?page=1&pageSize=20`）与项目页 Requirements 段，2026-12-22 逐条查。


## MVS 三本刷怪笼的真实内容（2026-12-22 实机确认，修正旧结论）

`knowledge/decisions.md` 的 D-221 里写过「三本结构自身没有怪，15 个笼子 `SpawnData.entity` 是空 compound」。**这条只对模板 NBT 文件成立，对运行时是错的**：结构在副本维度里生成完之后，笼子里是有怪的。

实测读到的一手 NBT（`RaidSpawnerFill` 日志原样打印 `BaseSpawner.save()` 结果）：

| 结构 | 笼子数 | 笼里的怪 | 原参数 |
|---|---|---|---|
| `mvs:red_tower` | 0 | — | — |
| `mvs:mine_with_campsite` | 1 | `minecraft:skeleton` | `SpawnCount 4` / `MaxNearbyEntities 6` / `MinSpawnDelay 200` / `MaxSpawnDelay 800` / `RequiredPlayerRange 16` / `SpawnRange 4` |
| `mvs:ocean_tower` | 14 | `minecraft:drowned` | 同上 |

- `SpawnData:{entity:{id:"minecraft:drowned"}}`、`SpawnPotentials:[{data:{entity:{id:"minecraft:drowned"}},weight:1}]` —— 真填了，不是空壳。
- 所以「进本没怪」的真实原因不是没笼子，是**笼子要玩家进 16 格才启动**，而撤离舱在建筑外，站着不动时一只都不刷。`red_tower` 才是真的一个笼子都没有（连模板都没有）。
- 这推翻了「MVS 留了一堆空笼白送」的假设，也推翻了 D-222 最初的「按主题覆盖作者的笼子」写法：覆盖等于把作者配好的 4 只/6 nearby 改成 1 只/3 nearby，把望海塔的溺者密度砍掉。

来源：2026-12-22 本机实跑 `/dungeon test` + `dungeonmanager` 日志（`spawner fill: first cage nbt = {...}`）。

## 汇流来世（Confluence: Otherworld）事实（2026-12-21 查，D-223 已回滚）

- **身份**：Modrinth `confluence`（project id `9kp7blvl`）、CurseForge 项目 `1209464`、modid `confluence`、仓库 GitHub `Magic-team-jvav/confluence`（默认分支 `neoforge/1.21.1`，LGPL-3.0-only，jar 内 `license = "GNU LGPL 3.0"`；自带 jarjar：TheTrackers / ParticleStorm / OpalLight / TerraCurio / TerraFurniture / DataTip / confluence_magic_lib / LanguageFixer，官方提示不要另装 TerraCurio）。1.21.1 NeoForge 版本线：1.2.15（2026-12-21，53,647,236 B，sha1 `12c884cdb29a638873145f3a7af8bb11b8d675fb`）/ 1.2.13（11-23，57,143,270 B）/ 1.2.12 / 1.2.11（10-24，53,972,882 B，sha1 `30ab4b972b95e6a4fea5fe7f3c8b65cf1aa181ed`）。
- **硬依赖**（jar 内 neoforge.mods.toml；Modrinth API 的 dependencies 字段是空的，别信）：neoforge（1.2.15 要 ≥21.1.265；1.2.11 要 ≥21.1.235）、curios（1.2.15 要 ≥9.6.0+1.21.1；1.2.11 要 ≥9.5.1+1.21.1）、geckolib（≥4.8.4）；可选 create ≥6.0.9。
- **坑 A（汇流 × Unified Mana）**：`org.confluence.mod.common.attachment.ManaStorage#getMaxMana()` 在 1.2.11 是 `int`，1.2.13 / 1.2.15 是 `float`（javap 核过三个 jar）。Unified Mana 0.18.2 的 `ConfluenceManaStorageMixin` `@Shadow int getMaxMana()`（0.19.0-beta / 0.20.0-beta 12-14 也一样，适配器 gate 只认前缀 `1.2.`）→ 配 1.2.13+ 注册阶段 `@Shadow method getMaxMana ... was not located`、GameData 回滚、起不到主菜单。Unified Mana 在 CurseForge 1793502（ARR），1.21.1 neoforge 文件 id：0.18.2 = 9974510、0.19.0-beta = 10139762、0.20.0-beta = 10305131。
- **坑 B（汇流 × Curios）**：1.2.11 的 `integration.curios.CuriosUtilMixinHooksMixin` 打 `top.theillusivec4.curios.mixin.CuriosUtilMixinHooks#getFortuneLevel`，Curios 9.6.0/9.6.1 没有 → 1.2.11 必须配 Curios 9.5.1+1.21.1（410,690 B，sha1 `418fcd42e3a7844c9bdc71c9b6401fdb3894e0c4`，Modrinth version `yohfFbgD`）；1.2.13+ 才配 Curios 9.6。dungeon-manager / 灾变只要求 curios ≥9.2.2。
- **坑 C（汇流 1.2.11 × Sodium 0.8.15）**：进世界渲染区块崩 `java.lang.NoSuchMethodError: 'net.minecraft.core.Direction net.caffeinemc.mods.sodium.client.model.quad.ModelQuadView.getLightFace()'`，栈顶 `sodium BlockRenderer.handler$zgp000$confluence$cacheColor`（`confluence.mixins.json:integration.sodium.BlockRendererMixin`）← `ChunkBuilderMeshingTask.execute`。即它的 Sodium 集成 mixin 按别的 Sodium 版本编的。
- **世界生成（源码读法）**：群系注入按 `BiomeSource` 实例挂 handler（`MultiNoiseBiomeSourceMixin` handler==null 透传原版），`ConfluenceBiomeInjector.install(server)` 只遍历注册表 LEVEL_STEM（overworld / nether / end）→ 运行时新建的副本维度不注入；BossDelaySpawner / GameEventSystem（克苏鲁之眼、血月等）/ 陨石在 `TickEvents` 里先判 `dimension != Level.OVERWORLD` 就 return → 副本维度不触发；jar 内带 `data/confluence/worldgen/structure_set/*`，30 结构 / 20 群系，走原版结构集生成，不在副本白名单（D-030）里。启动日志标记：`Registered 3 overworld biome regions and 2 nether biome regions`、`Enabled Confluence mana bridge (version …)`。
- **CurseForge 文件直链规律**：`https://mediafilez.forgecdn.net/files/<floor(id/1000)>/<id%1000>/<filename>`，文件名里的 `+` 必须写 `%2B`（否则 403）；CF 网页 `/download/<id>` 和 API 都被 Cloudflare 挡，cfwidget `https://api.cfwidget.com/minecraft/mc-mods/<slug>?version=1.21.1` 能拿 file id / 文件名 / 大小（slug：汇流是 `confluence`）。CDN 比 Modrinth CDN 快很多（54MB <1.5 分钟）。
- 来源：Modrinth API、jar 内 neoforge.mods.toml、GitHub 源码（ConfluenceBiomeInjector / MultiNoiseBiomeSourceMixin / TickEvents / OverworldUtils / ModSecretSeeds）、cfwidget、本机 javap、用户 21:46 崩溃报告 `错误报告-2026-12-21_21.46.34.zip`。

## 汇流来世 1.2.15 重新装（2026-12-21 晚，D-224）

- **1.2.15 的 mixin 面比 1.2.11 干净**：`confluence.mixins.json` 的 `mixins` 列表里没有任何 `integration.sodium.*`（库里还留着 `mixin/integration/sodium/HouseLevelSliceMixin`、`iris/IdMapMixin`、`iris/ShadowRendererMixin` 的 class，但没注册）；整包 class 里搜不到 `getLightFace` 引用 → 与本机 Sodium 0.8.15 不冲突。1.2.11 的 `integration.sodium.BlockRendererMixin`（崩溃根源）已删。
- **1.2.15 自带独立维度** `confluence:xen`（jar 内 `data/confluence/dimension/xen.json`、`data/confluence/dimension_type/xen.json`），进存档会生成该维度目录；`/execute in confluence:xen` 可用于查看。进法（有没有门/物品）未查。
- **Unified Mana 0.18.2 去桥补丁**：`unifiedmana.mixins.json` 的 `mixins` 里去掉 `confluence.ConfluenceManaStorageMixin` 后重打包即可，jar 从 246,799 B 变 233,981 B、md5 `912365fd97580fa91c3114bc116da201` → `63047c2808e88c3aaf3cb5c0a7b07c7a`；原版备份 `mcpack-dev/confluence-staging/unifiedmana-0.18.2-orig.jar`。配合 `confluence_enabled=false`（`IntegrationManager.isActive` 的第 63-76 行为 config 读取路径，disabled 后 `ConfluenceBridge$1` 的 `getCapacityUmp` 不会被调用）即可，主界面日志仍会打印 `Enabled Confluence mana bridge (version 1.2.15)`（那行只表示 adapter gate 通过，不代表 provider 活跃）。
- **隐藏原生蓝条会连带藏掉汇流蓝**：Unified Mana 的 `unifiedmana-client.toml` `hide_native_mana_bars=true` 会隐藏其它 mod 自带蓝条；桥删掉后要把这项改回 `false`，汇流自己的蓝条才显示。
- **配置项位置**：`confluence-common.toml` 里 `[Gameplay] enemyDropsMoney`、`[NPC] doNPCSpawning`、`[Enemies]`、`[Weather]`、`[Spawning] doMeteoriteSpawning` / `[Spawning."Falling Star"]`、`[PlayerDeath]`、`[WorldRules]`、`[WorldGeneration]`；`[Compatibility.ArsNouveau/IronsSpell]` 各有 `convert*Mana`（都默认 false，跟 Unified Mana 桥互斥）。
- **实测**：主菜单 80.3s、0 ERROR；`MC_GAME_EXTRA='--quickPlaySingleplayer 新的世界'` 进存档成功（暂停菜单、`Saving and pausing game...`），无新 crash-report；`Registered 3 overworld biome regions and 2 nether biome regions`。

## 冰火传说 / 九头蛇心脏（2026-12-21 查）

> 2026-12-23：`hydra-heart` 小 mod 已按用户要求删除（仓库 `mcpack-dev/hydra-heart/` + 实例 jar），以下只留作冰火传说的事实存档。

- **Ice and Fire: Dragons（冰火传说）版本**：Modrinth `ice-and-fire-dragons`（7.0M 下载）、CurseForge 项目 `264231`；支持版本 1.10.2 / 1.11.2 / 1.12.2 / 1.15.2 / 1.16.5 / 1.17.1 / 1.18.2 / 1.19.2 / **1.20.1（最后一版，`iceandfire-2.1.13-1.20.1-beta-5.jar`，2024-08-15）**——**没有 1.21.1**，本包装不了整包。许可 **LGPL-3.0-only**；源码 GitHub `AlexModGuy/Ice_and_Fire`（默认分支 `1.18.2`，有 `1.20` 分支）。
- **九头蛇心脏**：item id `iceandfire:hydra_heart`，`stacksTo(1)`；`ItemHydraHeart.inventoryTick` 里只在快捷栏 slot 0-8 生效、只看 `Player`：`amplifier` 从 0 起，<0.75 → 1、<0.5 → 2、<0.25 → 3（**amplifier 3 显示出来就是生命恢复 IV**，别按「I/II/III」读），满血一点不给，`addEffect(new MobEffectInstance(REGENERATION, 900, amp, true, false))`（ambient=true、无粒子），已有更高/同级再生就不覆盖。本包 `hydraheart` 版在此之上加了 <10% → amplifier 4（五级）；用户明确不要 <5% 的六级，最终档位受伤 I / <75% II / <50% III / <25% IV / <10% V。tooltip 三条：`§6传奇武器` + `在快捷栏中时，会持续为持有者附加生命恢复的效果` + `效果等级则取决于持有者受伤的严重程度`。贴图 `textures/item/hydra_heart.png` 699 B。
- **1.21.1 移植注意**：`Item.appendHoverText` 签名是 `(ItemStack, Item.TooltipContext, List<Component>, TooltipFlag)`；`CreativeModeTabs.INGREDIENTS` 等页签 key 在 1.21.1 是 **private**，要加进创造列表得自己注册一个 `CreativeModeTab`（`DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ...)`）；`javax.annotation.Nullable` 不在编译 classpath 上，别 import。

## 汇流来世内容挂法 / 副本隔离事实（2026-12-21，D-226）

- **生物**：`data/confluence/neoforge/biome_modifier/` 里 52 个文件：23 个 `neoforge:add_spawns`、24 个 `add_features`、3 个 `add_carvers`、其余（名单见 `common_*.json`）。生物挂的群系是**原版 tag**：`#c:is_overworld`（nymph / armored_skeleton / rock_golem / harpy / firefly / goldfish）、`#c:is_forest`、`#c:is_desert`（+badlands）、`#c:is_beach`、`#c:is_ocean`、`#c:is_jungle`（+lush）、`#c:is_snowy`/`#c:is_icy`、`#c:is_swamp`、`#c:is_flower_forest`、`minecraft:mushroom_fields`、`minecraft:dark_forest`、`#c:is_nether` / `basalt_deltas` / `soul_sand_valley` / `warped_forest`；另有几条只挂自家群系（`#confluence:the_hallow`、`confluence:glowing_mushroom`）和自家 tag `#confluence:is_forest`。
- **地物**：`#c:is_overworld` 上挂 `overworld_uo/ud/vd/tlm`（deepslate_adamantite 系列矿、宝石树、life_mushroom、no_traps_sculk_sensor_with_tnt）、沙漠/雪原/丛林/沼泽/海滩/热带草原各有矿+植物+罐子+宝箱地物；下界挂 `netherrack_hellstone` / `additional_ancient_debris`。
- **洞穴**：`overworld_air.json` / `desert_air.json` / `jungle_air.json` 三个 `add_carvers` 分别挂 `#c:is_overworld` / `#c:is_desert` / `#c:is_jungle`。
- **群系注入是实例级的**：1.2.15 的 `ConfluenceBiomeInjector.install(server)` 只遍历 `Registries.LEVEL_STEM`（overworld / the_nether / the_end），给 `BiomeSource` 实例挂 `BiomeSourceHandler`；`MultiNoiseBiomeSourceMixin` 里 handler == null 就 `original.call` 透传 → 运行时新建的副本维度不受影响（实测副本维度 `possibleBiomes` = 53 个全 `minecraft`）。
- **隔离实现**：`RaidContentGuard`（`BLOCKED_NAMESPACES = {confluence}`）+ 3 个 mixin（`MixinPlacedFeature` / `MixinNoiseBasedChunkGenerator` / `MixinConfiguredWorldCarver`）+ `ServerEvents.blockForeignMob`；雕刻维度用 ThreadLocal 传（`NoiseBasedChunkGenerator.applyCarvers` HEAD/RETURN）。
- **探测命令**：`MC_JVM_EXTRA='-Ddungeonmanager.probe=isolation'` 启动 → 进任意世界后 100 tick 跑 `IsolationProbe`，结果写在存档根目录 `isolation-probe.txt`。2026-12-21 实测：汇流群系 0、汇流方块 0、地物拦 1400 次、57 个汇流 carver 全拦、`confluence:harpy` 拦下 / 原版僵尸放行。

<!-- 以下为本工作区并行会话的拆包事实（2026-12-22），pull 时从本地保留 -->

## 霓虹界终章素材：smasher 与 cyberspace（2026-12-22 拆 `createcybernetics-0.5.3`）

- **`createcybernetics:smasher` 是 mod 唯一的 boss 级实体**：`SmasherEntity extends AbstractIllager`，属性 `MAX_HEALTH 150` / `ATTACK_DAMAGE 18` / `ATTACK_KNOCKBACK 2.0` / `MOVEMENT_SPEED 0.3` / `ATTACK_SPEED 4.0`，五套动画（smash / knockback / kick / grab&slam），覆盖 `applyRaidBuffs`。mod 自己的生成器 `MansionSmasherChunkLoadHandler` 只在**林地府邸（mansion）**结构内刷（chunk 加载时找 interior 落点，96 格内已有同族就跳过）。没有 turret / cannon / drone 类实体（57 个已装 jar 的 `entity.*` lang 全扫 0 命中）。
  来源：`javap -p -c` `entity/custom/SmasherEntity.class`、`event/MansionSmasherChunkLoadHandler.class`；lang 扫描（本机 2026-12-22）。
- **`createcybernetics:cyberspace` 维度是每人一条的程序化副本**：`CyberspaceDungeonManager.getOrGenerateProvisionedDungeon(server, uuid)` 按玩家 UUID 生成，片段来自 `data/createcybernetics/structure/cyberspace_architecture/`（entrance1-3 / hall1-3 / loot1-4 / xhall1-3 共 13 个 nbt）；`CyberspaceTravelManager` 记录 `ServerTowerId/Dimension/X/Y/Z` 作为返回点，退出回 jack in 的那座 `server_tower`；拒绝消息键 = `requires_coaxial_port` / `requires_link_cable` / `missing_power` / `unprovisioned_server`，另有 `synapse_burnout`（不安全 jack out 有惩罚）。`ModDimensions` 注册 `createcybernetics:cyberspace` 维度 + dimension_type。
  来源：`javap -p -c` `cyberspace/CyberspaceDungeonManager.class`、`cyberspace/CyberspaceTravelManager.class`、`world/dimension/ModDimensions.class`；jar 内 `data/createcybernetics/dimension/cyberspace.json`（本机 2026-12-22）。
- **对终章的影响**：「炮台 boss」没有现成实体可接，能接的是 smasher（物理层）+ cyberspace 的 ICE/破解小游戏（数据层）；jack in 有硬前置（同轴端口义体 + 连接线缆 + 供电 + 塔已 provisioned）。前置件的来源已核：`createcybernetics:chests/data_center/netrunning_gear` 一张表里同时给 `scavenged_coaxialport` 10% / `brainupgrades_coaxialport` 6% / `link_cable` 65%×1–3 / `scavenged_cyberdeck` 10% / `data_shard_microprograms` 35%（我方第三章数据中心的 netrunning 箱就挂这张表）。

## 霓虹界战力分层素材：Humanity 与 FBC 型号（2026-12-22 拆包）

- **Humanity 基础值 100**：实例 `config/createcybernetics-common.toml` 的 `humanity = 100`（同文件还有 `useForgeEnergy = false`、`batteryEnergyReceivedPerDamage = 5000`、`batteryEnergyExtractedPerDamage = 2500`、`entitySlotRolls` / `entityCyberwareRolls` 两组怪穿义体配置）。
  来源：读实例 config（本机 2026-12-22）。
- **12 个义体槽**：`CyberwareSlot` 枚举 = BRAIN / EYES / HEART / LUNGS / ORGANS / RARM / LARM / RLEG / LLEG / MUSCLE / BONE / SKIN（各带 `size`）。Humanity 上限可被 `HumanityAttributeModifiers.setBonus/setPenalty`（键 `humanity_bonus_*` / `humanity_penalty_*`）抬高或压低。
  来源：`javap -p -c` `api/CyberwareSlot.class`、`common/humanity/HumanityAttributeModifiers.class`（本机 2026-12-22）。
- **9 个 FBC 房（全身体改造）**：`data/createcybernetics/structure/lab/` 下 `lab_fbc_gemini / samson / eclipse / spyder / aquarius / dragoon / dymond / genos / kildare`。lang 文案给出 4 个型号的 `HUMANITY COST`：GEMINI 64（+100% 攻击强度/攻速/挖掘）、SAMSON 96（+200% 攻击强度/挖掘、+8 护甲、-75% 水下机动）、ECLIPSE 104（+20% 疾跑、+50% 潜行、含 Sandevistan）、SPYDER 104（+50% 潜行、+10% 跳跃、合成色素）；KILDARE 给手术成功率 +50%。ECLIPSE / SPYDER 的 104 超过基础 100，需先抬上限。
  来源：拆 jar 内 `lab/*.nbt` 清单 + `assets/createcybernetics/lang/en_us.json` 的 FBC Guide 文案（本机 2026-12-22）。
- **义体诊所结构 `createcybernetics:ripper_clinic` 尺寸 9×7×14**（mod 自带 jigsaw 结构；同批另有 `lab` / `data_center` / `netrunner_hideout_surface` / `netrunner_hideout_underground` / `tattooist_hut` 5×5×5）。
  来源：知识库既有实测记录（2026-12-20 量 NBT）+ 本机 jar 结构清单。
- **怪的基础数值（已核实体）**：`cyberzombie` 与 `cyberskeleton` 都是 35 血 / 6 攻（速度 0.23 / 0.25），`ripper` 28 血 / 4 攻 / 0.3 速，`smasher` 150 血 / 18 攻（见上一节）；帮派三只（`hogboy` / `punklin` / `pigstrom`）继承 `AbstractCyberPiglinGangEntity`，带 `cc_hogboy_barter_*` 以物易物行为。
  来源：`javap -p -c` `entity/custom/*.class`（本机 2026-12-22）。

## 中枢能不能「关掉握手」：mod 侧现成手段（2026-12-22 拆包核对）

- **能，走的就是 quickhack**：`microprogram_*` 里有 `toggle_off` / `toggle_on` / `reboot` / `corrupt` / `drain` / `spike` / `overclock` / `burnout` / `malfunction` / `ping` / `trace` 等 40 种功能件，另有 15 种 `macroprogram_*`（data_miner / bit_crusher / icebreaker / ping / ddos / banhammer / firewall / 四档 armor / packet_sniffer / vpn_shroud）。`microprogram_function_corrupt` 的文案 = 「把目标每件义体的 Humanity 惩罚提高 25%，持续到效果结束」。
  来源：`assets/createcybernetics/lang/en_us.json`（本机 2026-12-22）。
- **玩家的对抗手段**：`brainupgrades_iceprotocol`「ICE Defense Protocol」= **75% 概率抵消 quickhack**，-5 RAM、+2 RAM/5s、每次尝试拦截耗 15 能量；`message.createcybernetics.quickhack.target.ice_blocked` = `[ICE DEFENSE PROTOCOL]: %s NEUTRALIZED`。quickhack 有成功率（如 overheat 75% / reboot 65% / behind_you 95% / cyberpsychosis 15%），发射后 cyberdeck 冷却 10 秒。
  来源：同上 lang 文案（本机 2026-12-22）。
- **Cerebral Processing Unit（`brainupgrades_cyberbrain`）把 Humanity 换成 Data Integrity**：+20 RAM、+5 RAM/5s、3 倍经验、免疫失眠 6 天、耗 15 能量；Data Integrity 会随使用下降（75% / 50% / 25% / 0% 逐级提示，掉成负数 = `Cyberpsychosis Imminent`），**只能在床上 boot down 恢复**；成就是 `cogito_ergo_sum`「Installed A Cerebral Processing Unit And Abandoned Your Humanity」。
  来源：同上 lang 文案 + `common/humanity/DataIntegrityHandler.class`（本机 2026-12-22）。
- **全部 12 个 FBC 型号与 Humanity 成本（lang `data_shard_infolog_fbc_guide.*`）**：GEMINI 64（巅峰人类）、WINGMAN 92（飞行）、AQUARIUS 91（水下）、DYMOND 100（挖矿）、SAMSON 96（力耐）、ECLIPSE 104（速潜）、SPYDER 104（机动潜行）、COPERNICUS 101（氧气）、KILDARE 128（手术）、DRAGOON 140（战斗耐久，+700% 攻击伤害）、GENOS 141（战斗机动，+400% 攻击伤害）、HEXBORG 96（能量转魔力）。基础 Humanity 只有 100 → **101 及以上的型号必须先把 Humanity 换掉（CPU）或抬上限**；抬上限的物品来源未核实（API 有 `setBonus`，但没找到用它加 Humanity 的物品）。
  来源：同上 lang 文案（本机 2026-12-22）。
- **降排斥的两件现成物**：`skinupgrades_immuno`（免疫抑制剂植入：降排斥、但对负面状态更弱）、`neuropozyne_autoinjector`（临时压排斥症状 20 分钟，注射后可延到一整天）。两者都**不是** Humanity 上限 bonus。
  来源：同上（本机 2026-12-22）。

## 攻防引导素材：ICE 防御协议的可获得性与汉化缺口（2026-12-22 核对）

- **ICE 防御协议（`brainupgrades_iceprotocol` / `scavenged_iceprotocol`）在 mod 的全部 loot 表里只出现在一处**：`data/createcybernetics/loot_table/gameplay/hogboy_bartering.json`（`minecraft:barter` 类型，帮派以物易物随机出货，权重低）。我们的 `cyber_*` / `city_*` 表里都没有它 —— 对核心防御玩法来说是断链。
  来源：扫 jar 内全部 `data/createcybernetics/loot_table/**/*.json`（本机 2026-12-22）。
- **说明碎片 `data_shard_infolog_cyberdeck_security_brief`** 是 mod 自带的「CYBERINTRUSION AWARENESS」安全简报，正文讲清楚「会被快速破解、症状清单、尽量常开 ICE、ICE 不是绝对护盾」—— 现成教程文本。
  来源：`assets/createcybernetics/lang/en_us.json`（本机 2026-12-22）。
- **汉化包 `resourcepacks/cybernetics-zh_cn.zip`（527 键）缺口**：`tooltip.createcybernetics.brainupgrades_iceprotocol.tooltip1`（75% 概率抵消快速破解）、`message.createcybernetics.quickhack.target.ice_blocked`、`message.createcybernetics.quickhack.caster.ice_blocked` 三条没有中文；已有的三条是 `...iceprotocol.ram` / `...ramregen` / `...energy`。
  来源：解 zip 读 `assets/createcybernetics/lang/zh_cn.json`（本机 2026-12-22）。

## 汇流来世（Confluence: Otherworld）的授权（2026-12-22 查证）

- **协议 = LGPL-3.0-only**（不是 MIT，也不是 All Rights Reserved）。Modrinth / CurseForge 项目页、GitHub `Magic-team-jvav/confluence`（默认分支 `neoforge/1.21.1`）三处一致。
  来源：modrinth.com/mod/confluence、curseforge.com/minecraft/mc-mods/confluence（Project ID 1209464）、github.com/Magic-team-jvav/confluence（2026-12-22 查）。
- **对我们的实际含义**：原样打包进整合包并分发 OK（附协议原文 + 署名）；**改了它 jar 里的代码/资源再分发，改动部分必须以 LGPL 公开源码**。整合包本体（任务书、配置、我们自己的 mod）不受传染，可以闭源。所以「魔改它内部」和「只改它外面的数据表/战利品表」代价完全不同 —— 后者不碰 jar，不触发开源义务。

## 汇流来世的隔离开关清单（2026-12-22 查实例与 jar）

- **在用的实例是 `E:\Program Files\PCL2\.minecraft\versions\1`（62 个 mod，含汇流 1.2.15 + geckolib 4.9.6 + hydraheart，dungeon-manager md5 `ee88ffd5…`；日志 2026-12-22 16:41 还在写）**；`versions\1.21.1-NeoForge_21.1.268`（65 个 mod、无汇流、有存档「新的世界」、日志停在 05:05）是另一套，别改错。
  来源：`ls mods` / `md5sum` / `logs/latest.log` mtime（本机 2026-12-22）。
- **`config/confluence-common.toml` 里现成的布尔开关（335 行，逐条读出）**：`[NPC] doNPCSpawning`、`[Boss.Spawning] eyeOfCthulhuNatureSpawning` / `deerclopsNatureSpawning`、`[Weather] doWind` / `sandstormPushesEntities` / `blizzardPushesEntities`、`[Weather.LightningBolt] terraStyleLightningBolt`、`[Spawning] spawnWithoutLight` / `doMeteoriteSpawning`（已关）/ `[Spawning."Falling Star"] doFallingStarSpawning`、`[Gameplay] enemyDropsMoney`。
  来源：读 `versions\1\config\confluence-common.toml`（本机 2026-12-22）。
- **没有开关的**：血月 / 史莱姆雨 / 哥布林大军三个事件只有频率与触发门槛（`bloodMoonEventRequiredPlayerMaxHealth` 这类数值），没有 `do*` 布尔（386 行扫完）；群系注入是代码级（`ConfluenceBiomeInjector.install` 遍历 `Registries.LEVEL_STEM`），配置管不到。
  来源：同 config + jar 内 `worldgen/biome/injector/ConfluenceBiomeInjector.class`（本机 2026-12-22）。
- **数据层可覆盖的路径**：jar 内 `data/confluence/neoforge/biome_modifier/` 共 52 个文件（23 个 `add_spawns`、24 个 `add_features`、3 个 `add_carvers`），另有 `data/confluence/worldgen/structure_set/*.json`。同名同路径被更高优先级数据包覆盖即可整类失效（不碰 jar，不触发 LGPL 分发义务）。
  来源：`unzip -l` 该 jar（本机 2026-12-22）。
- **现有代码隔离只管副本维度**：`isolation/RaidContentGuard` 三个入口都先判 `RaidDimensions.isRaidDimension(dimension)`，主世界不拦。
  来源：`mcpack-dev/dungeon-manager/.../isolation/RaidContentGuard.java` 第 47/70/77/104 行（本机 2026-12-22）。
- **群系注入的落闸点**：`ConfluenceBiomeInjector.install` 被 `org/confluence/mod/common/event/game/ServerEvents` 调用（`ModBiomes` 也引用它）；要拦就是 mixin 这个静态方法本身，不用碰它的 ServerEvents。事件系统服务端那侧不在 `GameEventSystem` 这个名下（grep 命中的都是 client/gameevent），要拦得先定位 common 里的触发类。
  来源：解 jar 后 `grep -rl` class 常量池（本机 2026-12-22）。

## 守护协议在赛博副本里「放不下铁傀儡」的根因（2026-12-22 代码级定位，未进游戏对照）

- 提示文案 `gui.dungeonmanager.guardian_release_blocked`「这里放不下铁傀儡」只有两个来源：`GuardianProtocol.releaseProtocol` 的落点搜索 `findSpotNear` 返回 null，或 `level.addFreshEntity(golem)` 返回 false。
- 大空地也复现的那条是后者：`EntityType.create()` 造出来的铁傀儡 `Mob.spawnType` 没设置 = **null**（NeoForge 的 `Mob#getSpawnType()` 直接返回该字段，不兜底成 COMMAND；见 `neoforged/NeoForge` 1.21.1 `patches/net/minecraft/world/entity/Mob.java.patch`）。赛博三本 `noVanillaMobs=true`（`pool.json`：cyber_lab / cyber_hideout / cyber_data_center），`WorldIsolationEvents.onEntityJoinNoVanillaMobs` 只放行 `createcybernetics` / `dungeonmanager` / `adm` 命名空间、带 `RaidSupplement.SUPPLEMENT_TAG`、或 spawnType ∈ {COMMAND, SPAWN_EGG, BUCKET, CONVERSION, DISPENSER} 的实体 → `minecraft:iron_golem` + null spawnType 被 `setCanceled(true)`，`addFreshEntity` 返回 false → 协议 discard、保留存储态、提示放不下。
- 同一条隔离也会拦「绑定铁傀儡跨维度跟到赛博副本」（`teleportTo` 跨维度 = 移除后重建实体，spawnType 仍是 null），表现为傀儡不见了。
- 待游戏内对照（未做）：在同一个赛博副本用**铁傀儡刷怪蛋**放 —— 能放出来就坐实是这条隔离而不是落点搜索（SPAWN_EGG 在放行名单里）。
- 实例 jar 核对：`versions\1\mods\dungeon-manager-1.0.0.jar` md5 `ee88ffd5b33357a80c1f32fb6220e0c6`，`GuardianProtocol.class` / `WorldIsolationEvents.class` 都在，常量池含 `addFreshEntity` / `noCollision` / `isFaceSturdy` / `blocking automatic mob join` / `COMMAND` / `SPAWN_EGG`，与 `mcpack-dev` 源码同版本。
  来源：`mcpack-dev/dungeon-manager/src/main/java/com/mcpack/dungeonmanager/guardian/GuardianProtocol.java` 250-303、`isolation/WorldIsolationEvents.java` 104-146、`pool.json`、实例 jar 常量池 + NeoForge patch（本机 2026-12-22）。

## 汇流到底是什么形态：mixin 面清点（2026-12-22 解 jar）

- **它不是零件库，是一套改装原版的整体包**：`confluence.mixins.json` 里 **common mixin 89 条 + client mixin 72 条**，全挂在原版类上（`ItemStackMixin` / `ItemMixin` / `LootTableMixin` / `AnvilMenuMixin` / `InventoryMixin` / `PlayerMixin` / `MobMixin` / `BlockBehaviourMixin` / `TreeFeatureMixin` / `SectionCompilerMixin` …）。
  来源：读 jar 内 `confluence.mixins.json`（本机 2026-12-22）。
- **物品词条（Terraria 式前缀）是全局的**：`common/component/prefix/ModPrefix` + `core/component/DataComponentsMixin`（往 DataComponents 塞它的组件）+ `world/item/ItemStackMixin` + `world/loot/LootTableMixin`，lang 里 `prefix.*` 115 条；另有铁砧改词条（`AnvilMenuMixin`）与 NPC 重铸界面（`NPCReforgeScreen`）。所以**我们自己的物品进副本箱子也会被打上词条**。
- **它留了 API 钩子，词条这条能低成本关**：`api/event/item/PrefixPoolEvent`（`Event`，带 `getStack()` / `getPrefixType()` / 可取可改的 `getPrefixes()` 列表）+ `api/event/loot/ContainerLootPrefixEvent`（`LootParams` + `getStack()` + `Mode`）。在我们自己的 mod 里监听、把非它命名空间的物品的候选前缀池清空即可，不用 mixin。
  来源：解 jar 读 class 常量池（本机 2026-12-22，无反编译器，方法名与描述符核过）。
- **额外饰品栏没有配置开关**：它把 Terraria 的饰品栏做成自己的 `common/attachment/ExtraInventory`（`ExtraInventory$CurioStackWithDye`）+ 菜单 `common/menu/ToggleCurioSlot`，走 TerraCurio 集成（`mixin/integration/terracurio/AccessoriesAttachmentMixin` 等 8 条）；`confluence-client.toml` 只有 `extraInventoryButtonOffsetX/Y` 两个 UI 偏移，没有开关。
- **树叶/树生成被它全局包过**：`world/level/levelgen/feature/TreeFeatureMixin` 用 MixinExtras `@WrapOperation` 包了 `TreeFeature` 里的 `WorldGenLevel.setBlock(BlockPos, BlockState, int)`；客户端 `client/renderer/chunk/SectionCompilerMixin` 也包了取方块状态的调用。**具体是哪一处把粒子挂到别家树叶上还没定位**（要进游戏按 mixin 二分），别猜。
  来源：同上（常量池里 `WrapOperation` / `setBlock` / `defaultBlockState` 描述符）。

## 汇流的「额外饰品槽」到底是谁的，怎么掐（2026-12-22 查到数据层）

- **槽来自 jar-in-jar 的 TerraCurio 1.3.4，是标准 Curios 数据包槽**：`data/terra_curio/curios/slots/accessory.json` = `{"size": 6, "add_cosmetic": true, "icon": "terra_curio:slot/accessory"}`，`data/terra_curio/curios/entities/common.json` = `{"entities":["player"],"slots":["accessory"]}` → 玩家拿到 6 个饰品槽 + 6 个装饰槽。
  来源：解汇流 jar 内 `META-INF/jarjar/org.confluence.mod.TerraCurio-neoforge-1.3.4+1.21.1.jar`（本机 2026-12-22）。
- **Curios 官方有配置级覆盖，比数据包优先级高**：`config/curios-common.toml` 的 `slots = [...]`，条目语法 `id=…;size=…;operation=SET|ADD|REMOVE;order=…`，文档明说「These settings will override any settings from the datapack configurations」。注意数据包那条路走不通：Curios 对 `size` 的合并规则是 **取最大值**，写 `{"size":0}` 压不掉 6。
  来源：docs.illusivesoulworks.com/curios/configuration 与 /curios/slots/slot-register（2026-12-22 取）。
- **已落地（2026-12-22）**：实例 `versions/1/config/curios-common.toml` 改成 `slots = ["id=accessory;size=0;operation=SET"]`，备份 `curios-common.toml.bak-before-accessory0`。**未进游戏验**（该实例没有存档，槽是在玩家进世界时才分配）。
- 我们的 9 类 11 位槽在 `data/dungeonmanager/curios/slots/*.json` + `entities/slots.json`，id 与 `accessory` 不冲突，这条配置不动它们。
- **已知无害报错**：启动日志里 2 条 `ICurioStacksHandler.getSlots() … iCurioStacksHandler is null`，来自 TerraCurio `DemonHeart.appendHoverText`（EMI 给物品烤 tooltip 时没有玩家上下文）。

## TerraCurio 饰品的槽位归属（2026-12-22 分类，已落进 tag）

- `#curios:accessory` 标签共 **206 件**（全部 `terra_curio:` 命名空间）：翅膀 30+ 种、靴子 15+ 种、气球/马掌 20+ 种、信息类（表/指南针/雷达/PDA）20 种、各种 ankh/盾/宝石、徽章 5 种。
- 按部位分：feet 83 / talisman 34 / head 32 / charm 22 / hands 18 / necklace 16 / waist 5，rings 0；完整表在 `knowledge/terraria-accessory-slot-map.json`。
- 落地形态：`mcpack-dev/dungeon-manager/src/main/resources/data/curios/tags/item/<slot>.json` 追加值（`replace:false`），不写代码；我们的槽 `validators` 是 `curios:tag`，所以进 tag 即可装。
## adm 0.10.0 对话系统能做什么（2026-12-22 拆包，做 NPC 教学前必读）

- **API**：`net.aviel.dialogue.api.AdmDialogueApi` 提供 `registerDialogue(id, json/String)`、`registerConditionType(name, DialogueConditionHandler)`、`registerActionType(name, DialogueActionHandler)`、`openDialogue(player, entity, id)`、`openTrade(...)`、`registerDialogueTranslation(...)`。已装 jar：`adm-0.10.0.jar`。
  来源：`javap -p` `api/AdmDialogueApi.class`（本机 2026-12-22）。
- **对话 JSON 里 choice 支持的字段（`NpcDialogueDefinition$Choice`）**：`text` / `next` / `close` / `action` / `trade` / `commands` / `addTags`·`removeTags` / `setFlags`·`addFlags`·`clearFlags`·`removeFlags` / `requiresFlags`·`missingFlags`·`requiresMissingFlags` / `requiresTags`·`missingTags` / `requiresChoices` / `requiresAdvancements`·`missingAdvancements` / `requiresKills` / `condition` / `requiresItems`·`takeItems`·`giveItems`（后两者为 `ItemRule`）。
  含义：**判断玩家有没有某物品、直接给物品、记/查玩家级 flag、按条件显示选项，都不用写代码**，写在对话 JSON 即可。
  来源：`javap -p` `npc/dialogue/NpcDialogueDefinition$Choice.class`（本机 2026-12-22）。
- **条件对象结构（`DialogueCondition$Predicate`）**：`type` / `id` / `value` / `objective` / `count` / `min` / `max` / `expected` / `arguments`；另有 `All` / `Any` / `Not` 组合节点。内置类型含 opinion（好感）/ advancement / kills / gamemode / score / time / weather / permission 等（`DialogueConditionEvaluator` 的 SUPPORTED_TYPES）。
  来源：`javap -p` `npc/dialogue/DialogueCondition*.class`、`DialogueConditionEvaluator.class`（本机 2026-12-22）。
- **本项目已在用的部分**：`dungeonmanager:ripper_guide`（第一章义体医生，`createcybernetics:ripper` 右键开对话）+ 自定义动作 `dungeonmanager:ripper_trade`（下一 tick 打开 mod 自带交易界面）；`dungeonmanager:city_informant`（第三章线人，`adm:dialogue_npc`）；第二章潜客 `HideoutNetrunner`。
  来源：`mcpack-dev/dungeon-manager` 源码 `ServerEvents.java` / `dimension/CityInformant.java`（本机 2026-12-22）。


## 汇流对其它维度的入侵面清单（2026-12-22 逐类查 jar；不是数值问题）

**A. 会真的改到别的维度内容的（世界观入侵）**

1. **44 条全局战利品修饰符挂原版表——最大的漏点**：`data/neoforge/loot_modifiers/global_loot_modifiers.json` 里 44 条 `neoforge:add_table`，条件全是 `neoforge:loot_table_id`，指向**原版**表：13 个实体（zombie/skeleton/slime/bat/parrot/piglin/guardian/elder_guardian/warden/wither_skeleton/zombified_piglin/evoker/frog）、9 个方块（oak/birch/spruce/dark_oak/jungle/cherry leaves、short/tall grass、fern）、22 个原版结构箱子（simple_dungeon / abandoned_mineshaft / desert_pyramid / jungle_temple / ruined_portal / shipwreck_supply|treasure / spawn_bonus_chest / stronghold_corridor|crossing / underwater_ruin_big|small / trial_chambers×8 / buried_treasure）。
   → WDA / CTOV / MVS 那些副本结构自带的就是这些原版表，所以**副本箱子会被追加泰拉瑞亚物品**；D-226 拦的是实体与地物，拦不到战利品表这一层。
   来源：`unzip -p` 该 jar 的 `global_loot_modifiers.json` 与 `data/confluence/loot_modifiers/{entities,blocks,chests}/*.json`（本机 2026-12-22）。
2. **群系注入是代码级、跨维度**：`MultiNoiseBiomeSourceMixin` 把 `BiomeSource` 包成 `BiomeSourceHandler`/`BiomeSourceInjector`，改的是噪声采样；但 D-226 探针实测副本维度 `raid_1` 群系 `{minecraft=53}`、汇流群系 0 个 → **副本实测没被注入**。注进来的群系自带 `sky_color`/`fog_color`（`the_corruption` = `-10726554`），一旦出现就是天空和雾改色；无 music 字段。
3. **105 个结构 + 结构集**：不进副本（D-030 只留本 spec 命名空间），但任何非副本维度都会出它那套建筑（`obsidian_castle`/`sky_village`/`pyramid`…）。

**B. 全局改原版行为的（不限维度，跟玩家/物品走）**

- 词条：`DataComponentsMixin` + `ItemStackMixin` + `LootTableMixin` + `AnvilMenuMixin`（原版铁砧被接管）。
- 食物：`world/food/FoodDataMixin`。死亡：`PlayerDeath.dropsTombstone`（与我们 D-073 墓碑系统重复）。
- 天气：`doWind` / `sandstormPushesEntities` / `blizzardPushesEntities` 只在 `Level.OVERWORLD`。
- UI/知识层：1164 条 advancement、593 条 bestiary、471 条 NPC 对话、272 个创造模式物品组、115 个词条名、849 个音效文件及字幕 —— 没有配置开关，属于「IP 存在感」，EMI/成就界面里全看得见。

**C. 关压根没关掉的方式现状**

- NeoForge 21.1.268 只有 `neoforge:add_table` 一种战利品修饰符类型（jar 内只有 `AddTableLootModifier`），**没有 no-op 类型**，所以 A.1 只能整表覆盖 `global_loot_modifiers.json`（`replace:true` + 白名单别家的）或把那 44 张 `confluence:with/**` 补充表清空。都还没做、未验。
## 入场条件：现在没有，实现点在哪（2026-12-22 核源码）

- **撤离条件**（`RaidRequirement.Kind`）只有四类：`KILL`（本维度击杀累计）、`SUBMIT`（撤离时扣）、`CARRY`（带够放行不扣）、`RAID_ENDED`；同一副本多条默认「且」。解析 `RaidPoolLoader`（`requirements` 数组），详情页在 `RaidPortalScreen` 逐条显示进度。
- **入场条件完全不存在**：`RaidPortalMenu.startRaid()` 校验完 `selected` 就直接 `RaidPreparation.begin(server, player, spec)`，**不查玩家背包**。要加「进度道具当入场条件」必须动三处：`RaidSpec` 新字段、`RaidPoolLoader` 解析、`RaidPortalMenu` 校验 + `RaidPortalScreen` 显示。
  来源：读 `mcpack-dev/dungeon-manager` 源码 `dimension/RaidRequirement.java` / `dimension/RaidSpec.java` / `raid/RaidPoolLoader.java` / `menu/RaidPortalMenu.java` / `client/RaidPortalScreen.java`（本机 2026-12-22）。
- **植入体不能当入场钥匙**：cyberdeck / 同轴端口 / ICE / FBC 装上就进义体槽、离开背包，装完反而进不去；`data_shard_infolog_*` 这类说明碎片才是稳定可携带的进度物（但「插进芯片槽后是否还留在背包」未实测）。


## 汇流的血条/蓝条/成就/战利品：具体粒度（2026-12-22）

- **HUD 有开关（客户端配置，纯数据）**：`confluence-client.toml` 的 `[HUD.Health] terraStyleHealth = true` + `healthStyle = "OVERLAY"`、`[HUD.Food] terraStyleFood = true`、`[HUD.Mana] manaStyle = "OVERLAY"`、`[HUD.Boss] bossBarStyle = "STATIC"`。关掉这些只影响显示。
  来源：读 `versions/1/config/confluence-client.toml`（本机 2026-12-22）。
- **魔力是它自己的一套值，不是显示**：`common/attachment/ManaStorage` + `api/event/mana/{ManaChangeEvent,ManaMendingEvent,ManaStarCountChangedEvent}`；我们的 `mcpackmanabar` 和它是两套，互不相通。
- **血量上限靠物品抬**：`item.confluence.life_crystal` 的 tooltip 是 `Permanently increases maximum life by 4`，另有 `mana_crystal`；不给获取渠道就没人拿得到。
- **成就 1164 条挂在原版行为上**（杀原版怪 / 拿原版方块 / 开原版箱子），所以不门控就等于送一整套成就墙。门控已落（D-230，`MixinPlayerAdvancements`）。
- **战利品修饰符实测剔除数**：进游戏日志 `[dungeonmanager] dropped 44 isolated global loot modifiers (585 kept)` —— 585 = arts_and_crafts 11 + createcybernetics 539 + FarmersDelight 37 里实际解码成功的部分（createcybernetics 有 2 条因 `scavenged_elytra` 物品不存在本就解码失败）。

## 汇流还改了哪些原版行为（2026-12-22 逐个 mixin 读注入点，未处理的剩余清单）

判定方式：解 jar、读 89 条 common mixin 的常量池，看它 @Inject/@WrapOperation 的目标方法与被引用的自家字段。**结论都是「从注入点看」，行为要进游戏验。**

- **全局伪装系统 `GlobalCloakData`（最需要定性的一条）**：`common/data/saved/GlobalCloakData` 里有 `blockMap` / `itemMap` / `backups` / `version`，配套 `block/natural/StepRevealingBlock`、`api/event/player/RegisterCloakDataEvent`、`network/s2c/GlobalCloakSyncPacketS2C`；注入点是 `world/level/LevelMixin#getBlockState`（@WrapOperation）、`world/level/block/state/StateHolderMixin`（属性判定）、`world/item/ItemMixin#getName`（物品名）。也就是说**任何方块的状态读取、任何物品的显示名都能被它按数据改写**，触发条件还没查清。
- **按「秘密种子」改生成**：`world/level/chunk/ChunkMapMixin` 引用 `secret_seed/DrunkWorld`，注入 `modifyDepth` / `modifySettings`（对应 config `drunkWorldRaiseSurface`）；`server/DifficultyMixin` 改难度显示名（`SecretSeed`、`ftw`）；客户端 `CreateWorldScreenMixin` / `WorldCreationUiStateMixin` 在建世界界面加秘密种子开关（`confluence$resetSecretFlag`、`WorldOptionsExt`）。
- **原版实体被改**：`ZombieMixin#wantsToPickUp`（僵尸能捡它的 `MaterialItems`）；`VillagerMixin`（`setVillagerType` / `hasSpecialOffer` / 按 `AccessoryItems` 改交易）；`EnderDragonMixin#aiStep`（冲锋可配置 `dragonChargePlayer`）；`MobMixin#checkGraveyard`（按墓碑计数判「墓地」）；`AbstractMinecartMixin#getDropItem` / `createMinecart`（矿车掉落换成它的矿车）；`EntityMixin`（`isInShimmer` 微光状态）；`EntityTypeMixin`（`Immunity$Type` 免疫表）。
- **原版方块/物品被改**：`CropBlockMixin`（爆炸时的作物处理）、`FarmBlockMixin#hasRainBlock`（耕地雨天判定）、`BlockBehaviourMixin#getDestroyProgress`（按它的方块 tag 改挖掘速度）、`ItemUtilsMixin`（空物品判定）、`AbstractContainerMenuMixin#onSwap`（`checkLucyTheAxe` 防换某饰品）、`AnvilMenuMixin#createResult`（`couldAnvilForceMerge` 强制合并）、`InventoryMixin`（捡物进 `ExtraInventory` + `sortCoins` 硬币排序）、`FoodDataMixin#addExhaustion`（秘密种子下饥饿翻倍）、`LivingEntityMixin`（`VoidSeaConstants`、`takeXpDelay`、`getExperienceValue`）。
- **只影响自家物品、基本无害**：`BowItemMixin` / `CrossbowItemMixin`（按 `ModTags.Items` 判自家短弓/连弩）。
- **界面被改**：`DeathScreenMixin`（`confluence$respawnWaitTime` 复活等待）、`InventoryScreenMixin`（额外背包按钮）、`GuiMixin` / `LevelRendererMixin` / `LightTextureMixin` / `SpriteLoaderMixin` 等渲染面。
- **还没动的开关**：词条（`PrefixPoolEvent` 钩子可用）、额外背包（`ExtraInventory` 弹药/钱币/染料/垃圾桶格，代码常量）、`HUD.Health/Food/Mana` 显示、伪装系统、秘密种子界面。
- **本机 push/pull 慢的真实瓶颈是 api.github.com 单连接，不是网络抖动**：github.com 的 https（git push/fetch）被 reset，同步只能全走 REST API。实测单连接 12–45 KB/s（均值 ~28 KB/s）；抽测 6 个 100–400KB blob 有 1 次 `IncompleteRead`（278KB 的 facts.md 读到 374KB 后多读 18KB 失败）；2.3MB 的 blob 下到 22.6s 只读到 369KB 就断。仓库 main 树 467 个 blob / 43.5MB，`GET trees?recursive=1` 单次 15.5s。故一次 push/pull = 15s 树比对 + 逐文件串行 GET/POST blob，>1MB 文件基本必断要从头重试；树里最大三个都是 `mcpack-dev/dungeon-manager/evidence/*.png`（2.30/2.25/2.24MB）。
  来源：实测（2026-12-22），`gh auth token` + urllib 直连 api.github.com，脚本 scratch/speedtest_gh.py、speedtest_gh2.py

## D-231 闸门反转 + 词条清空：实测日志（2026-12-22 20:44–20:46，`versions/1` 载入旧存档副本）

- `346: [dungeonmanager] 词条池闸门已挂上（org.confluence.mod.api.event.item.PrefixPoolEvent）` —— 反射注册成功，说明它的 `PrefixPoolEvent` 拿得到、`getPrefixes()` 取得到。
- `1165: [dungeonmanager] dropped 44 isolated global loot modifiers (585 kept)` —— 战利品剔除仍然生效（沿用 D-230）。
- `1400: Time elapsed: 9419 ms`（overworld 世界生成完成）+ 我们的 raid pool / coin tiers / epic gear / world rule keys 全部照常加载。
- `grep -c "MixinTransformerError|Mixin apply failed|ERROR.*dungeonmanager"` = **0**。
- 之后客户端自己 `Stopping!`（无 crash-report、无我们这边的异常），jar md5 `a3d99d608d14e3056374b8b74a8f2828` 已部署；测试存档已删。
- 附带噪音：Distant Horizons 对 `confluence:xen` 维度报了一串 NPE（`ServerPlayerStateManager` / `ClientLevelModule` 为 null），是 DH 自己的问题，发生在存档里的 xen 维度上。

## 汇流 jar 实改记录（2026-12-22，D-233）

- 原始 jar md5 `ac3f3685d7bf04c0704e3a7b457b9293`，改后 md5 `c0641b4ae1e79f9831dd1859ff3a05e4`；`confluence.mixins.json` 的 `mixins` 89 → 86（摘 `MobMixin` / `AnvilMenuMixin` / `InventoryMixin`），`client` 72 条未动。
- 三条被摘的类都不带 `@Implements`（常量池核过）；另外五个行为混入带 `@Implements`，不能整条摘。
- 实测日志：mixin 报错计数 0，`词条池闸门已挂上`、`dropped 44 isolated global loot modifiers (585 kept)`、overworld 生成 5963ms。
- ASM 在实例库里：`libraries/org/ow2/asm/asm/9.10.1/asm-9.10.1.jar`（阶段二剥注解要用）。

## 汇流 HUD 造型按「维度无关」关掉（2026-12-22，D-234 落地第一批）

- `confluence-client.toml` 改三处（备份 `confluence-client.toml.bak-before-d234`）：`[HUD.Health] terraStyleHealth = false`、`[HUD.Food] terraStyleFood = false`、`[HUD.Boss] bossBarStyle = "VANILLA"`。
- `[HUD.Mana] manaStyle` 只有 `LEGACY` / `OVERLAY` 两档，**没有 off**，所以汇流的魔力 HUD 还在；我们自己的 `mcpackmanabar` 是另一套。
- 依据：HUD 造型是外观彩蛋，按用户「世界规则只在本维度生效」的口径，关掉后泰拉瑞亚维度内也回原版外观（可接受，等以后要再做维度闸）。
- **可行性与代价（做字节码闸前必须知道）**：只有返回 `void` 的注入能在方法头插「不在泰拉瑞亚维度就 return」——已核：`MobMixin#checkGraveyard`、`InventoryMixin#add2Extra` / `initPrefix` 是 void；而 `AnvilMenuMixin#wrap`（返回 boolean）、`AbstractMinecartMixin`（getDropItem 返回 Item）、`LivingEntityMixin` 的经验那两个都返回值，插早退得写「返回值版守卫」（每条 30–40 分钟）。

## D-231~233 隔离的误伤面与遗漏面自查（2026-12-22）

**可能是误伤（我们拦得比需要的多）**

1. **战利品修饰符是无条件剔的**：`blocksLootModifier` 按命名空间整条剔，拿不到维度 → 以后泰拉瑞亚维度建出来，它自己的箱子也不会掉它的东西。要恢复得改成在 `LootParams` 里判维度（`ContainerLootPrefixEvent` 那条路能拿到）。
2. **成就同理**：`blocksAdvancement` 靠 `isTerrariaDimension`，现在白名单为空 → 哪儿都不能完成，包括以后的泰拉瑞亚维度（除非该维度的结构用 `confluence:` 命名空间，见 `isTerrariaDimension` 的第二条认法）。
3. **config 21 个开关里有几条改了它自己的手感**：`terraStyleExplosion` / `terraStyleFireDamage`（它自己的爆炸物、火伤回到原版表现）、`enemyDropsMoney`（它的怪不掉钱币）、`dropsTombstone`（它自己的墓碑不掉了）。这些是「关在全世界」，泰拉瑞亚维度里也一样没有。
4. **jar 里摘掉的 `InventoryMixin` 不只管「捡物进额外背包」**：同一个类里还有 `initPrefix`（给物品初始化词条组件）、`collectOverflow`（溢出回收）、`withExtra` / `hasRemainingSpaceForItem`（背包满时的判断）。全摘之后：主背包满了不再往额外背包塞（符合预期），但 `ExtraInventory` 附件本身还在注册、界面按钮也在 —— 旧存档里已装进去的物品能不能取出**未验**。
5. `MobMixin` 摘掉后，「墓地」mini-biome 判定整个没了 —— 如果它的其它内容（比如某些怪只在墓地刷）依赖这个判定，那部分内容也跟着失效（未验）。

**还没拦的（遗漏）**

1. **主世界的群系注入没验过**：D-226 探针只测了副本维度（`raid_1` 里 confluence 群系 0 个）。`ConfluenceBiomeInjector` 挂的是 `MultiNoiseBiomeSource`，主世界是空岛但群系仍来自 noise source → 主世界有没有被注入汇流群系（ash_forest / moonblight / the_hallow 那些，带 sky/fog 改色）**没验**。这是目前最大的未知。
2. **结构**：105 个结构 + 结构集只在我们自己的副本维度里被 `RaidCuration` 白名单挡住；任何别的常驻维度（其它 mod 自带维度、我们以后加的常驻界）都可能长出 `obsidian_castle` / `sky_village` / `pyramid` 那套建筑，**未拦、未验**。
3. `confluence:xen` 维度仍然每个存档自动新建（DH 日志里能看到它在被处理），是个留坑维度，**没禁**。
4. **伪装系统**（`Level#getBlockState` / 属性判定 / `Item#getName`）未定性 —— 子代理在查。
5. **树叶/方块外观替换**（`TreeFeatureMixin` 包 `setBlock`、客户端 `SectionCompilerMixin`）未定性、未拦。
6. **死亡界面复活等待**、**建世界界面秘密种子**未处理（按 D-234 前者应挂维度闸、后者直接关）。
7. 铁砧 / 矿车 / 经验三条按引用看是它自家物品与召唤物的路径（`ModUtils` 引 `CoinItem`/`PotionItems`/`ModItems`；矿车走 `BaseMinecartItem`；经验是 `confluence$summonExperienceRecipient`），**方法体未反编译确认**，暂按「自带、不拦」处理。

## 常驻维度探针结果：群系注入 + 结构集（2026-12-22 21:49 实测，填 D-234 自查的两条遗漏）

`-Ddungeonmanager.probe=isolation` 起 `versions/1` 旧存档副本，`IsolationProbe` 新加的「常驻维度」段输出：

- 群系命名空间（confluence 计数）：
  - `minecraft:overworld` = `{minecraft=44, confluence=10}` → **主世界被注入 10 个汇流群系**
  - `minecraft:the_nether` = `{minecraft=5, confluence=2}` → **下界被注入 2 个**
  - `minecraft:the_end` = `{minecraft=5}`（0）、`createcybernetics:cyberspace` = `{minecraft=1}`（0）、`cityworld:city` = `{minecraft=53}`（0）、`confluence:xen` = `{minecraft=1}`（0）
- 结构集命名空间（汇流条数）：
  - overworld = `{cataclysm=10, confluence=26, minecraft=27, dungeonmanager=2, createcybernetics=5, dungeons_arise=38, ctov=74}` → **主世界挂着 26 个汇流结构集**
  - the_nether = `{cataclysm=2, betterfortresses=1, minecraft=10, confluence=2}` → 下界 2 个
  - the_end = `{minecraft=1, dungeons_arise=32, cataclysm=1}`（无汇流）
- 所以：D-226 只在副本维度做的隔离**漏了常驻维度**；群系注入靠 `ConfluenceBiomeInjector.install` 挂 `BiomeSourceHandler`，结构走结构集（我们只在副本用 `RaidCuration` 白名单，常驻维度没人挡）。
- 已修（D-235）：新增 `MixinConfluenceBiomeInjector`（`@Mixin(targets="org.confluence...ConfluenceBiomeInjector")`，`install` HEAD cancel）——现在没有泰拉瑞亚维度，直接不装 handler。注意：这条 mixin 用 `targets` 字符串，**将来卸掉汇流时要把这一条从 `dungeonmanager.mixins.json` 删掉**，否则 config 里 `required:true` 会因找不到目标而失败。
- 还没修：常驻维度的 confluence 结构集（overworld 26 + nether 2）——需要在拿得到维度的挂点过滤（`ChunkGenerator#createStructures` 之类），下一轮做。

## 难度选择弹窗（Ask for Softcore）的来源与关闭（2026-12-22）

- 截图那个「难度选择 / 你现在处于中核模式（死亡掉落物品）！是否更改为软核模式」是汇流的：`client/gui/AskForSoftcoreScreen` + `network/AskForSoftcorePacket`，文本键 `confluence.difficulty_notice.ask`。
- 触发条件（反编译 `util/PlayerUtils#askForSoftcore`）：config `STOP_ASK_FOR_SOFTCORE` 为 false **且** 主世界 `keepInventory` 为 false **且** 存档 SavedData `ConfluenceData.isStopAskForSoftcore()` 为 false → 发 S2C 包弹窗。
- 关闭办法（纯数据）：`confluence-common.toml` 的 `stopAskForSoftcore = true`（tooltip：When enabled, the server will not ask for the Softcore）。它**只抑制询问，不改难度**——按钮才改；我们的死亡规则是掉物品（中核），正好不需要它切软核。已改。
- 附：`ConfluenceData` 里还有 `revealStep`（伪装揭示进度，初值 -1）与 `evilBrokenCount`，都是它的世界状态。

## 子代理反编译结论：墓地判定与伪装系统都不用拦（2026-12-22，填 D-234 自查的遗漏 4/5）

**墓地（`MobMixin#checkGraveyard`）**
- 判定 = 按方块计数 + 通用 block tag **`c:tombstone`**：窗口 16×12、净计数 ≥ 7（向日葵每个 -1）；`data/c/tags/block/tombstone.json` 里默认只有汇流自家 11 个墓碑方块，扫过整个 mods 目录只有它定义这个标签。
- 判定链路**没有维度判断**（`ModBlockCounters.isGraveyard(level,pos)`）。
- 结论：我们的墓碑只要不往 `c:tombstone` 里加就完全不受影响；一旦加进去，任何维度（含空岛主世界）都会触发墓地行为。**所以「墓地判怪」不用拦，只要别把我们的墓碑塞进那个 tag。**

**伪装（`GlobalCloakData` + `StepRevealingBlock`）**
- 固定白名单：9 个 `StepRevealingBlock`（深层钴/钯/秘银/山铜/精金/钛金矿 × reveal_step 0-2，共 18 个 state）+ 叶绿矿 = 19 个 BlockState；`blockMap`/`itemMap` 在 `FMLLoadCompleteEvent` 一次性填满（`GlobalCloakData#initialize`）。
- 揭示只在「硬模式下玩家挖掉它的祭坛」推进（`AltarBlock#playerDestroy` → `ConfluenceData#increaseRevealStep`），`revealStep` 初值 -1，没有定时器/群系/命令驱动。
- 结论：世界里没有它的矿和祭坛 → 表为空或永不命中，`getTarget` 原样返回，**伪装系统不用拦**。

**顺手记下的全局开销（不改行为，只花性能）**：`Level#getBlockState` 被 `@WrapMethod` 全量包一层查表；`BlockCounterMixin` 每个 chunk section 维护 22 个计数器；`StateHolder#getValue` 被注入；`Item#getName` 全量过一遍 cloak 查询；`StructureTemplate#place` 系列注入。

## 实例现状盘点（2026-12-22 22:40 实测）

- **`versions/1`（62 mod，带汇流 1.2.15 + geckolib 4.9.6 + hydraheart）已不存在** —— 目录被删，我这个会话的部署目标随之消失。删除不是用户做的（用户说「我没有动，今天好几个会话工作了」），是并行会话干的。
- **主实例 `versions/1.21.1-NeoForge_21.1.268` 才是真在用的那套**：65 个 jar，**没有汇流、没有 geckolib**，`config/` 里也没有 confluence-* 配置（只有 curios-*）。所以创造模式物品栏看不到汇流物品是正常的。
- 主实例的 `dungeon-manager-1.0.0.jar` 是 **22:36 的新构建**（md5 `9ba6ab8130add91076d63c0628e17399`，900,357 B），内容已含本会话 D-231~D-236 的隔离改动 —— 说明有并行会话在同一个源码树上 build 并往主实例部署。
- 汇流的两个 jar 安全落在 `mcpack-dev/confluence-patch/`：原始 `ac3f3685…`、改过（摘 3 条 mixin）`c0641b4a…`。
- 结论/纪律：**多个会话并行改同一个实例已经造成一次「部署目标消失」**。以后动实例前先确认目标存在，并且不要在没约定的时候两个会话同时往同一个 `mods/` 写。

## 2026-12-22 多会话工作足迹审计（谁在哪干了什么）

证据来源：`git log --since`、未提交 `git status`、实例 `mods/`、`config/`、`logs/latest.log` 的 mtime 与内容。

- **本会话（作者 `hermes`，16:44–22:37，共 22 个提交）**：改动全在 `mcpack-agent/knowledge/`（20 条）+ `mcpack-dev/dungeon-manager/src`（隔离 4 个新类 + 探针 + `mixins.json` + `is_overworld` tag）+ `mcpack-dev/confluence-patch/`（汇流原版/补丁 jar）。**部署与实测目标一直是 `versions/1`**（该实例已不存在）。
- **并行会话 B（现在还活着）**：做 D-237「第三章数据中心不设边界」（`borderMargin -1`），22:26 启动主实例进 `mvs_red_tower` 实测（日志有 `yzshhui entered …raid_1`、22:29 建本 9892ms、22:30 拆除），22:36 用同一份源码 build 并部署 `dungeon-manager-1.0.0.jar`（md5 `9ba6ab81…`）到主实例，之后还在写 `decisions.md`/`index.md`（D-237 未提交）。22:27 那批 config 默认值也是它那次启动写出来的。
- **更早的**：05:07 本地提交 `1206f5e`（作者 Yzshhui，MVS 三本补怪）；远端那串 D-223~D-226（汇流装/回滚/重装 + 九头蛇心脏 + 副本内容隔离）是别的会话 06:12Z 推到远端的，我 16:44 pull 下来。
- **`versions/1` 是被某个并行会话删的**，具体哪个没有直接证据（用户没动）。
- **本会话的过失**：22:35 提交 `ea9f0dc` 时 `git add -A src` 把并行会话未提交的 4 个文件（`RaidWallRenderer` / `RaidPlacement` / `RaidSpec` / `pool.json`）一起带进了我的提交。内容没丢，但归属混了。
- **好消息**：主实例现装的 jar 里，我的代码级隔离全在（`MixinConfluenceBiomeInjector`、`MixinLootModifierManager`、`MixinPlayerAdvancements`、`ForeignPrefixGuard`、`RaidContentGuard`、`is_overworld` 53 条、7 个 Curios 槽位 tag 全有）——因为 B 会话 22:36 就是用这份源码 build 的。
- **没有的**：汇流本体（主实例从未装过）+ 全部 confluence 配置（`stopAskForSoftcore`、HUD 三项、21 个开关）——那些落在被删的 `versions/1` 里。

## 误删核对（2026-12-22 22:50，用户问「pull 下来的有没有被误删」）

- pull 进来的 20 个文件**全部都在**：`knowledge/archives/D-223-汇流来世安装与回滚.md`、`open-questions.md`、`isolation/RaidContentGuard.java`、`debug/IsolationProbe.java`、`MixinPlacedFeature` / `MixinConfiguredWorldCarver` / `MixinNoiseBasedChunkGenerator`、`hydra-heart/` 整个工程 8 个文件（含贴图 `hydra_heart.png`）。
- `git log --diff-filter=D --since 2026-12-22` 为空 → **今天没有任何一次提交删过文件**；工作区 `git status` 只有 M 和 ??，没有 D。
- 唯一被删的是实例目录 `versions/1`（不在 git 里）：里面是部署用的 jar + 配置。汇流两个 jar 在 `mcpack-dev/confluence-patch/`（原版 `ac3f3685…` / 补丁 `c0641b4a…`），`hydra-heart` 可从源码重编，只有 `geckolib 4.9.6` 需要重新下载。

## 汇流在「别的维度」还会漏什么：弹药格 / 装备格 / 法力条（2026-12-23 反编译核实）

现状基线：主实例 `versions/1.21.1-NeoForge_21.1.268`（`versions/1` 已不存在）里装的是 D-233 阶段一的补丁 jar，**md5 `c0641b4ae1e79f9831dd1859ff3a05e4`**（= `mcpack-dev/confluence-patch/…-patched.jar`，摘掉 3 条纯行为 mixin）。反编译工具：`E:\HermesWorkspace\rea-toolchain\jdk-21.0.12.1+1` + vineflower 1.11.1（maven 可达，本机 `java -jar vineflower.jar`）。

- **`ExtraInventory` 的分格**（`org.confluence.mod.common.attachment.ExtraInventory`）：4 时装护甲 + 4 时装染料 + **4 硬币** + **4 弹药** + **5 装备**（宠物 / 光源宠物 / 矿车 / 钩爪 / 坐骑，各带染料格）+ 1 垃圾桶 + 饰品染料（大小 = Curios accessory 槽数，D-230 压到 0 后为 0）。容器总格 27（不含饰品染料）。
- **弹药格怎么供弹**：`LivingEntityEvents.getProjectile(LivingGetProjectileEvent)`（`common/event/game/entity`）先调 `ExtraInventory.getProjectile(...)`——**只在原版查找结果为空时**才遍历 4 个弹药格，命中就返回**槽里那份 ItemStack 的引用**（后续 `shrink(1)` 直接改槽位）。**全程没有维度判断、没有钥匙判断**；手里/背包有箭时优先用背包的，弹药格是后备不是优先。也要注意：`neoforge` 的 `LivingGetProjectileEvent` 服务端与客户端各触发一次。
- **自动收箭进弹药格的那条已失效**：`InventoryMixin.add2Extra` 在 `Inventory#add` HEAD 把 `#confluence:ammo` 标签物品塞进弹药格并 `setReturnValue(true)`（黑名单键 `Gameplay.ammoSlotsBlacklist`，默认 `["confluence:falling_star","#c:seeds"]`）——这条随 D-233 阶段一**摘掉了**（`InventoryMixin` 整条不在 `confluence.mixins.json` 里），所以现在捡箭进背包，只有手动放进弹药格才会被当弹药。
- **装备格跨维度生效**：装备格被 `MountManager`（坐骑）、`BaseHookItem` / `HookThrowingHandler`（钩爪）、各钓鱼竿（渔具）、`AbstractHookEntity` 读取，读的是玩家 attachment（持久 NBT），**入口没有维度闸** → 带出副本照常生效。
- **饰品跨维度生效**：D-230 把 TerraCurio 的 6 个 `accessory` 槽压到 0、206 件饰品按部位并进我们 8 个标准 Curios 槽；Curios 饰品本身不判维度 → 全局生效。
- **「泰拉瑞亚的世界规则之钥」目前不存在**：`dungeon-manager/src/main/resources/data/dungeonmanager/world_rule_keys.json` 只有 `glyphcast` / `cataclysm` 两项，没有 `confluence`；D-234 已定口径「世界规则 = 维度闸，不是钥匙开关」，汇流那些规则不该由钥匙拨动。
- **法力条没有开关**：`client/gui/hud/TerraStyleManaHud`（`Layer#render`）只排除 `hideGui` / 创造 / 观战，**无条件画**，OVERLAY 版先把 `gui.rightHeight += 10` 再画（所以固定在饱食度上方）；`confluence-client.toml` 的 `[HUD.Mana]` 只有 `manaStyle`（LEGACY/OVERLAY）+ `manaOffsetX/Y`，**没有关闭项、没有按维度项**。同理 `TerraStyleHealthHud` / `TerraStyleFoodHud` / `TerraStyleArmorHud`。
- **配方没有维度条件可用**：原版 `Recipe` / `RecipeManager` 不带维度维度判据，数据包层面做不到「仅某维度生效」；要做得在服务端合成结果处按玩家维度拦（`CraftingMenu` / `InventoryMenu` 有 player 字段，`ItemCraftedEvent` 兜底）＋客户端配方书/EMI 过滤，两块都要写。
- 来源：2026-12-23 解实例 jar（vineflower 反编译上述类）+ 读 `config/confluence-client.toml` / `confluence-common.toml`。

## 天境（aether）前置 owo（2026-12-23）

- `aether-1.21.1-1.5.10-neoforge.jar` jar-in-jar 的 `accessories-neoforge-1.1.0-beta.48+1.21.1` 要求 `owo 0.12.15.0+1.21`；缺 owo → FML `Mod loading failures`、起不到主菜单（`crash-reports/crash-2026-12-23_04.55.06-fml.txt`）。
- 已装 `owo-lib-neoforge-0.12.15.6-beta.1+1.21.jar`（Modrinth project `owo-lib` version `wbdHEItB`，sha1 `3a7f843ce3a4d24f8765a74bc5dde914b316b992`，1,223,197 B，1.21.1 neoforge 线最新）→ 启动恢复正常。
  来源：Modrinth API（2026-12-23）。

## 天境（The Aether 1.5.10）结构事实（2026-12-23，解 jar 实查）

- `aether-1.21.1-1.5.10-neoforge.jar` 40,223,909 B，md5 `457006464bfb2c19d5323e2d97407b17`，Modrinth project `aether`（YhmgMVyu）version `K5X5qMwG`；jar 内 jarjar：`cumulus_menus-1.21.1-2.0.7`、`accessories-neoforge-1.1.0-beta.48+1.21.1`、`nitrogen_internals-1.21.1-1.1.25`；除 neoforge ≥ 21.1.72 / minecraft 1.21.1 外无硬依赖（owo 是 accessories 要的，见上）。
- **维度**：`data/aether/dimension/the_aether.json` = 普通 `minecraft:noise` 生成器 + 内联 `minecraft:multi_noise`（4 个群系：skyroot_meadow / skyroot_forest / skyroot_grove / skyroot_woodland）+ `settings: aether:skylands`（`data/aether/worldgen/noise_settings/skylands.json`，默认方块 `aether:holystone` double_drops）。不是自定义 ChunkGenerator → 可以直接把 `LEVEL_STEM` 里的 `aether:the_aether` 那条 LevelStem 拿来当别的维度的 stem（实测：`ChunkGenerator.CODEC` 不用自己拼，生成器为 `NoiseBasedChunkGenerator` + `MultiNoiseBiomeSource`，4 biomes）。
- **维度类型**：`aether:the_aether`，`min_y: 0` / `height: 256` / `effects: aether:the_aether` / `natural: true` / `has_raids: false` / `bed_works: true`。
- **结构**：`aether:bronze_dungeon`（type `aether:bronze_dungeon`，biome tag `#aether:has_bronze_dungeon` = `#aether:is_aether`）、`aether:silver_dungeon`、`aether:gold_dungeon`、`aether:large_aercloud`。
- **结构集**：`aether:bronze_dungeon` spacing 6 / separation 5 / triangular（≈96 格一座）；`aether:silver_and_gold_dungeons` spacing 36 / separation 24，silver weight 3 : gold weight 1（互相 exclusion 4 chunks）。
- **boss 在模板 NBT 里**：`data/aether/structure/bronze_dungeon/boss_room.nbt` 带 `aether:slider` 实体；`silver_dungeon/boss_room.nbt` 带 `aether:valkyrie_queen`；`gold_dungeon/boss_room.nbt` 带 `aether:sun_spirit`（`setFinalizeEntities(true)`）。结构本身没有代码 spawn boss。
- **宝箱**：`aether:treasure_chest`（boss 掉青铜/白银/黄金钥匙，钥匙开 boss 房里的宝箱；`treasure_chest.json` 战利品表）。滑行魔石只有**镐子**能伤（游戏内提示「Perhaps I need to attack it with a Pickaxe?」）；武神女王要 10 枚胜利勋章才应战；烈阳巨灵要冻住才挨打；打死烈阳巨灵后「永恒白昼」结束。
- **跌落**：`mixin/mixins/common/EntityMixin.travel` 里判 `serverLevel.dimension().equals(LevelUtil.destinationDimension())`（默认 `aether:the_aether`，config `portal_destination_dimension_ID`）且 `entity.getY() < level.getMinBuildHeight()` → `entityFell`：`DimensionTransition(returnDimension, new Vec3(x, level.getMaxBuildHeight() - bbHeight, z), …)` + `changeDimension` —— **同 x/z 落到主世界最高处（y≈320）**，从天上掉下来；其它维度（我们的 `dungeonmanager:raid_N`）**不触发** → 掉下岛 = 虚空伤害。config 还有 `disable_falling_to_overworld`。D-241 我们自己的跳岛撤离照这个落点写（出生点 x/z + `getMaxBuildHeight()-2`）。
- **配置**（实例 `config/aether-server.toml` 实测值）：`Debuff non-Aether tools = true`、`Beds explode = false`、`Disables eternal day = false`、`Sets portal destination dimension = "aether:the_aether"`。
- **萤石门**：`DimensionListener.onWaterExistsInsidePortalFrame`（`BlockEvent.NeighborNotifyEvent`）与 `onInteractWithPortalFrame`（`PlayerInteractEvent.RightClickBlock`）触发 `AetherPortalShape` 建门；出门走 `EntityTravelToDimensionEvent`（`DimensionListener.onEntityTravelToDimension`）→ 我们的 `ServerEvents.onTravelToDimension` 能拦。
- **削弱公式**（`AbilityHooks$ToolHooks` / `$WeaponHooks`，`javap -c` 实读，`AetherConfig$Server.tools_debuff` 开关）：
  - `reduceToolEffectiveness(player, state, stack, speed)`：方块是 `block.aether.*` 或 `treated_as_aether_block` 且不是 `treated_as_vanilla_block`、`stack.isCorrectToolForDrops(state)`、物品不是 `item.aether.*` / `treated_as_aether_item` → `max(pow(speed, speed>1 ? -0.5 : 1.5), 1.0)`（>1 全压成 1）；挂在 `PlayerEvent.BreakSpeed`。
  - `reduceWeaponEffectiveness(victim, source, dmg)`：受害者是 `entity.aether.*` / `treated_as_aether_entity`（非 vanilla）且攻击者主手 `ATTACK_DAMAGE` 词条和 > 基础值、物品非天境 → `max(pow(dmg, dmg>1 ? 0.6 : 1.6), 1.0)`；`LivingDamageEvent.Pre`。
  - `reduceArmorEffectiveness(victim, source, dmg)`：来源是 aether 实体 → 受害者每件非天境 `ArmorItem` 的 `Attributes.ARMOR` 词条和 `/15` 加回伤害。
  - tag 默认空：`data/aether/tags/item/treated_as_aether_item.json`、`data/aether/tags/entity_type/treated_as_aether_entity.json` 都是 `{"values":[]}`；`treated_as_vanilla_block` 有内容（原版方块按普通方块算）。
- 来源：解 `aether-1.21.1-1.5.10-neoforge.jar`（json + `javap` `DimensionHooks`/`DimensionListener`/`AetherPortalBlock`/`EntityMixin`/`AetherDimensions`/`AbilityHooks`）+ 读实例 `config/aether-server.toml`（2026-12-23）。



## 价目表审计数据（2026-12-23，D-249 / D-250，脚本实跑）

- 审计脚本 `mcpack-dev/price-baseline/audit_prices.py`（读 `prices.json` + 实例 jar 的配方/tag）：原版配方 9405 条、tag 849 条、mod jar 64 个；**配方印钱 100 项（按产物去重）**、血亏 41 项；整数价扎堆：1 元 36 项、2 元 121 项、3 元 50 项、4 元 62 项。
- 原版配方/tag 来源：`E:\Program Files\PCL2\.minecraft\libraries\net\minecraft\client\1.21.1-20240808.144430\client-1.21.1-20240808.144430-extra.jar`（12.4MB，含 `data/minecraft/recipe/*`）；`economy/libs/mc-1.21.1-official-client.jar` 只有 class、没有 data。
- tag 必须**跨 jar 合并**（`pricelib.py`）：按 key 覆盖会让 `#minecraft:planks` 只剩 `cataclysm:chorus_planks` 一个成员，整个木族算错。
- 复算（`revalue.py`，只往下修）出 318 条改价；`apply_revalue.py` 写回后 `prices.json` 1925 → 2098 条（含 cityworld 173 条）、`shop.json` 19 条买价重算。
- 天翼 `xing4.1-preview`（`https://api-maas.teleai.com.cn/v1/chat/completions`，key 在 `profiles/mcpack/.env` 的 `HERMES_PROVIDER_TELEAI_9B8AD92A_API_KEY`）：**这类清单任务必须 `enable_thinking: false`**，否则 reasoning 吃满 max_tokens、正文为空（24k/16k/8k/4k 都试过）；关掉后 40 条/批 3–6 秒。318 条回 158 条异议，多数是拿旧价当锚，未采纳。
- cityworld 两个 jar 的 lang：`cityworld_cyberpunk` 357 键（block 161 / painting 136 / item 36 / config 11 / entity 8 / subtitles 3 / generator 1 / itemGroup 1）、`cityworld` 30 键；`cityworld_cyberpunk` 有 194 个配方文件、175 个 item model（174 个有名字，1 个空名）。
- 实例 `options.txt` 的 resourcePacks 现为 `["vanilla","mod_resources","file/cybernetics-zh_cn.zip","file/cityworld_zh_cn.zip"]`。
- 汇流 1.2.15 群系注入挂点（反编译 `ConfluenceBiomeInjector` / `BiomeSourceInjector` / `MultiNoiseBiomeSourceMixin` / `NoiseBasedChunkGeneratorMixin`）：`install(server)` 只扫 LEVEL_STEM 里 `IInjectChunkGenerator`（原版 `NoiseBasedChunkGenerator` 运行时已实现）+ `IInjectBiomeSource`（`MultiNoiseBiomeSource` 运行时已实现）；`BiomeRegionType` 只有 OVERWORLD(25,512 格) / NETHER(17,256 格) 两档；OVERWORLD 的 3 个 region = `TheCorruptionRegion` / `TheCrimsonRegion` / `GlowingMushroomRegion`，`BiomeRegionTable.build` 的 remap 签名吃 `ResourceKey<Biome>`（不是 Holder）；`RegionBiomeHandler(table, postProcessor)` 的 postProcessor 可空；表面规则走 `SurfaceRuleRegistry.categoryOf(Holder<DimensionType>)` + `compose(category, vanillaRules)` 挂到 `IInjectChunkGenerator.confluence$setSurfaceRulesTransform`。
- 汇流「主世界」入口 `OverworldUtils.getLevel(MinecraftServer)`：全 jar 28 个类引用 OverworldUtils，直调 getLevel 的是 12 个 GameEvent 子类 `open()` + `HardmodeConvertor.start` + `ConfluenceData.get` + `ServerEvents` 的 `GlobalCloakData.fix`；`HardmodeConvertor.start` 的圆心取 `server.getWorldData().overworldData().getSpawnPos()`；`prepareHardmode()` 还会更新 secret flag(4L) 和叶绿矿 reveal。`ModCommonConfigs.DRAGON_CHARGE_PLAYER` 全 jar 只有定义处，无读取点（死开关，2026-12-23 核实）。
- 2026-12-23 泰拉瑞亚维度实机（`terraria-test`）：`possibleBiomes` 原版 53 → 注入后 55（腐化类 2，猩红/腐化按秘密种子二选一），生成期日志 `Biome region confluence:the_crimson / the_corruption / glowing_mushroom took over at block (...)`。
- 汇流 1.2.15 房屋机制（官方文档 `assets/confluence/ageratum/zh_cn/detailed_information/mechanic/npc_house.md` + tags 实测）：房屋判定四条件 = 大小（内部空间至少 5×2×5，任一轴向达宽即可，如 5×1x1+1×2×1+1×1×5 的空腔组合）+ 光照（内有光源方块即可，不要求照亮全屋）+ 椅子（`confluence:npc_house_chair`：`#minecraft:beds` + refurbished_furniture 椅子 + terra_furniture）+ 桌子（`confluence:npc_house_table`：crafting_table + refurbished/terra 桌子）；`confluence:npc_house_constitute` = 椅子/桌子标签 + 光源（原版火把/灯笼/海灯笼/灵魂灯笼/南瓜灯/蛙灯/红石灯 + 汇流各色火把）。**官方四条件不含门**。33 个 NPC（`data/confluence/npc/names.json`），常用镇民 12：guide / merchant / nurse / demolitionist / arms_dealer / dye_trader / painter / stylist / wizard / zoologist / dryad / truffle。
- 汇流 1.2.15 原版向群系（`data/confluence/worldgen/biome/` 实测 12 个文件）：the_corruption 腐化之地 / the_crimson 猩红之地 / the_hallow 神圣之地 / glowing_mushroom 发光蘑菇群系 / moonlit_dry_sea 映月空海 + 各自 desert/tundra 变体 + ash_forest / ash_wasteland / chorus_forest / chorus_plains / dark_moon_flats / inverse_forest / inverse_plains / moonblight_forest / moonblight_plains；中文名取自官方 zh_cn `biome.confluence.*` 键。
- 原版 1.21.1 群系标签实测（实例 jar `data/minecraft/tags/worldgen/biome/`，70 个）：**只有 `is_forest`，没有 is_desert / is_icy**——这两个是汇流自己的标签（`data/c/tags/worldgen/biome/`，只装三种邪恶群系的 desert/tundra 变体）。原版 configured_feature 实测 196 个，`flower_default` / `patch_grass` / `patch_cactus` / `patch_dead_bush` / `pile_snow` 均在。
- `SurfaceRuleRegistry$Category` 实测（反编译 class）：只有 OVERWORLD / NETHER / END 三档——汇流表面规则按**维度类型**挂（`categoryOf(dimType)`），不是按森林/沙漠/雪原分；森林/沙漠/雪原的区分走 biome tag（is_forest / confluence:is_desert / confluence:is_icy）。

## 泰拉瑞亚地下/洞穴层密度探针（2026-12-24，t_16e25362 attempt 7 被叫停前的状态）

- dungeon-manager 新增 `debug/TerrariaUndergroundProbe.java`（`-Ddungeonmanager.probe=terrariagen`：进维度 150 tick 后统计地下/洞穴层结构密度，结果写存档根目录 `terraria-gen-probe.txt`）+ `ServerEvents` 钩子（关联 t_16e25362「补全地下层与洞穴层结构密度及事件触发器」）
- 已编译部署：`E:\Program Files\PCL2\.minecraft\versions\1.21.1-NeoForge_21.1.268\mods\dungeon-manager-1.0.0.jar` md5 `df861dc91fdf117a6d76e72fe4cb4c20`（2026-12-24 01:14，1,008,719 B，`unzip -l` 确认含 `TerrariaUndergroundProbe.class`）——与 D-254/D-255 记录的 `95acb4f2…` 不是同一份，此后部署以这份为准
- 实测未完成：quickplay 世界 `E:/terraria-gen-test` 起服，游戏启动 140 秒没起完、01:57 被用户叫停，探针文件没产出；探针代码留在源码，未常态化接线
- 任务书「XING4.1preview simulate --depth=2」不存在（XING4.1preview 是模型名，D-256 同坑）；「每 200×200 区块 ≥1 矿脉 / ≥2 隐藏洞穴 / 1 事件触发点」「碰撞掩码」「光照衰减参数」在项目里没有对应物——泰拉维度地下内容由汇流 worldgen 自带（structure set / add_features / add_carvers），事件走 GameEventSystem 时间触发，没有「判定锚点」概念
- 来源：本机 `unzip -l` + `md5sum` + workspace 残留脚本（run_probe_direct.py / game-direct.log，2026-12-24）

## cityworld / cityworld_cyberpunk 汉化资源包复核（2026-12-24）

- 两个 jar 的 en_us 全量比对（cityworld_cyberpunk-1.0.1 = 357 键、cityworld-7.7.1 = 30 键）：现有 zip 的 zh_cn **本来就已 100% 覆盖**（161 方块 + 36 物品 + 68 画标题/作者 + 实体 + 村民职业 + 配置 + 字幕 + itemGroup），缺键数 = 0；方块家具「汉化不完全」的真因是 **options.txt 里 `resourcePacks:[]`——包根本没启用**（PCL2 实例 options.txt 2026-12-23 22:50 被改写后丢掉了启用项），不是缺键
- 已修：`make_zh_cn.py` 改为直接从实例 mods 的 jar 内读 en_us（不再依赖本地副本）+ 内置自检；重生成 zip（5778 B，md5 `e5817ab85504fe27c6dbaf79f268012b`）覆盖到实例 resourcepacks，并把 options.txt 第 51 行改为 `resourcePacks:[file/cityworld_zh_cn.zip]`（2026-12-24 03:0x 修正：这写法不是合法 JSON 数组 → 整份 Options 解析失败 `Failed to load options`，已改成 `resourcePacks:["file/cityworld_zh_cn.zip"]`）
- 赛博城市场景结构（NBT 解析实测）只用 cityworld_cyberpunk + 原版方块；look_swap 只换到 cw 方块——地图内家具全部有中文，无其他 mod 家具混入
- 来源：本机 zipfile/json 全量比对 + NBT 结构解析（2026-12-24）

## D-258 本轮实测/反编译事实（2026-12-24 凌晨）

- 汇流客户端收口类（javap 实测自 ConfluenceOtherworld 1.2.15 jar）：伤害飘字 `org.confluence.mod.client.info.InfoRenderDispatcher.render(Level,Camera,PoseStack,MultiBufferSource,float)`；死亡特效 `org.confluence.mod.client.handler.DeathEffectHandler.onRendered(LivingEntity)`；流星雨 `org.confluence.mod.client.gameevent.MeteorShowerSprite.renderMeteorShower(LocalPlayer,RenderLevelStageEvent)`（内部维度判断认 `OverworldUtils.dimension()` = 主世界）；泰拉 HUD `org.confluence.mod.client.gui.hud.TerraStyleHealthHud` / `TerraStyleFoodHud`（render(GuiGraphics,DeltaTracker)）；取消原版图层的闸门 `org.confluence.mod.client.event.GameClientEvents.renderGuiOverlay$Pre(RenderGuiLayerEvent$Pre)`。
- 汇流村民无敌：`org.confluence.mod.common.event.game.entity.EntityEvents.invulnerabilityCheck`（`EntityInvulnerabilityCheckEvent`）读 `confluence-common.toml` 的 `villagerInvulnerableToPlayer`（原 true，全局）；已设 false（备份 `confluence-common.toml.bak-d258`）。
- 汇流配置改动（备份 `*.bak-d258`）：`confluence-client.toml` `terraStyleHealth=true`、`terraStyleFood=true`；`confluence-common.toml` `villagerInvulnerableToPlayer=false`。
- 天境饰品按钮/云朵按钮：`com.aetherteam.aether.client.gui.component.inventory.AccessoryButton`（`ScreenEvent.Init.Post` 加进背包）；恐鸟皮肤按钮在 `AetherAccessoriesScreen`/暂停菜单；`aether-client.toml` 的 `"Disables the accessories button"` / `"Disables the Moa Skins button"` 均已设 true。
- 天境饰品走 **Accessories API**（aether jar 内 jar-in-jar：accessories-neoforge-1.1.0-beta.48+1.21.1、nitrogen_internals、cumulus_menus），不走 Curios；槽位数据在 jar 内 `packs/accessories/data/aether/accessories/slot/aether/*.json`；物品 tag `data/aether/tags/item/accessories_{gloves,rings,pendants,capes,shields,miscellaneous}.json`。
- 盾牌配方冲突实测（读 jar JSON）：`confluence:shield_from_lead_and_iron` 是 `minecraft:crafting_shaped`，产 `minecraft:shield`，形状 `#O#/###/ #`（#=planks, O=铁/铅锭）与原版盾牌完全相同 → 旧的汇流配方闸命中它 -> 返回空 → 主世界盾牌合不出来。
- 铁皮药水：`confluence:alchemy_table/iron_skin_potion`（类型 `confluence:alchemy_table`，基底 bottled_water + daybloom + 生铁/生铅）；EMI 是否索引该自定义 recipe type **未核实**。
- 天境饰品图标贴图在 aether jar：`assets/aether/textures/slot/{ring,gloves,shield,pendant,cape,misc}.png` → Curios 槽 icon 写 `aether:slot/<名>`。
- 实例 options.txt 的 `resourcePacks` 值必须是 JSON 数组字符串（`["file/xxx.zip"]`）；写成不带引号会让整份 Options 解析失败、全部设置回默认（2026-12-24 实测日志 `net.minecraft.client.Options Failed to load options`）。
- 本次部署：dungeon-manager md5 `c816cf483cf7465a84f0fc79bcd8ed8b`（1,018,202 B）、mcpack_economy `5ff79be33c5df34e81771b8f5ffa8b89`、killpop `cb6f888a7c4a02a9aacce1045e4fdf21`；quickplay 启动到主菜单 107 秒、0 条 mixin 失败（新 5 条 mixin 中 DeathFxGate/TerraHudGate(2)/HudUncancel 有 Mixed 日志，InfoGate/SkyGate 目标类在主菜单尚未加载，**进游戏才真正跑到**）。
- killpop 工程原先缺 `libs/` 目录（构建报找不到 net.minecraft.*）；已从 dungeon-manager/libs 拷一份（mc-1.21.1-official-client / fancymodloader-loader / mixin / slf4j / brigadier / curios）。
- 二次启动实测（2026-12-24 02:55–02:57，pid 26412，98.7 秒到主菜单）：`Failed to load options` 0 条；`Reloading ResourceManager: vanilla, file/cityworld_zh_cn.zip, …`（pack 已生效）；日志 0 ERROR；`Mixing MixinConfluence*` 20 条，无 `InvalidInjection`/`Mixin apply failed`。

- 2026-12-24 04:00 最新部署：dungeon-manager md5 `22cddf2b709ea05a5b3669afcd5cb42a`（1,023,496 B，含 AetherAccessoryBridge + 霓虹副本战利品过滤修正）；economy `5ff79be33c5df34e81771b8f5ffa8b89`；killpop `cb6f888a7c4a02a9aacce1045e4fdf21`。

## 本机实例（D:/MC，1.21.1-NeoForge_21.1.268）同步到 head 70e7a341（2026-12-23 晚）

- 拉取远端 177 个变更/新增文件（head `70e7a34146`，含 D-236~D-255 的泰拉瑞亚长线维度、天境 aether、cityworld 汉化、D-249 审价）。
- 重编并部署：`dungeon-manager-1.0.0.jar` md5 `fecf84db21f7390b0e4e600b0f163f8e`、`mcpack_economy-1.0.0.jar` md5 `a52e12ecc8ba1fc35efd21058485bf9d`、`hydraheart-1.0.0.jar` md5 `e46a31e6341bf6afe329461b175b318e`。
- 新装依赖：`aether-1.21.1-1.5.10-neoforge.jar`（40,223,909 B，md5 `457006464bfb2c19d5323e2d97407b17`，Modrinth `YhmgMVyu` / `K5X5qMwG`）+ `owo-lib-neoforge-0.12.15.6-beta.1+1.21.jar`（1,223,197 B，sha1 `3a7f843ce3a4d24f8765a74bc5dde914b316b992`）；mods 62 → 64。
- 资源包 `cityworld_zh_cn.zip` 复制进实例 `resourcepacks/`、`options.txt` 的 `resourcePacks` 改为 `["vanilla","mod_resources","file/cityworld_zh_cn.zip"]`。
- `confluence-common.toml` 按 D-231/D-235 改：关 `doNPCSpawning` / `broadcastNpcMsg` / `npcAutoRespawn` / `dragonChargePlayer` / `eyeOfCthulhuNatureSpawning` / `deerclopsNatureSpawning` / `doWind` / `sandstormPushesEntities` / `blizzardPushesEntities` / `terraStyleLightningBolt` / `spawnWithoutLight` / `doFallingStarSpawning` / `playerDropsMoney` / `environmentalMachineMixedExplosion`，开 `stopAskForSoftcore = true`（`doMeteoriteSpawning` 先前已 false；enemyDropsMoney / terraStyleExplosion / terraStyleFireDamage / dropsTombstone 保持 true）；`confluence-client.toml` 改 `showWindParticles=0` / `windSlantsRainClouds=false` / `blizzardAmbiioned=false`（原文 `blizzardAmbience`）。备份 `*.bak-before-update-1223`。
- 启动实测：主菜单 97–101s、0 FATAL / 0 mixin 失败，quickplay 进「新的世界」成功（`Time elapsed: 3351 ms`）；日志 `loaded bundled raid pool (55 entries)`、`blocked confluence biome injection (no Terraria dimension yet)`、`[confluence-gate] hid confluence mana hud in minecraft:overworld`。
- 注意：另一实例 `D:/MC/.minecraft/versions/1.21.1-NeoForge` 是旧副本（60 mods，有 Moog、无汇流/天境），没动。
- git 同步注意（2026-12-24）：本地 main 的提交链（fb8ce6b → 1ea03d8 …）与远端 main 的提交链（70e7a341 → d748fdaf → 9bf2f5bc → a63ff90f）**历史分叉但树内容完全一致**（615 文件逐 blob sha 相同）。因为 github.com https 仍被 reset，本机推送走 GitHub REST API（gh api 建 blob/tree/commit + PATCH ref）；以后同步先用 `gh api repos/Yzshhui/mcpack/commits/main` 拿远端 head，再比 `git ls-tree -r HEAD` 与远端 tree 的 blob sha 找差量，别直接 `git push`。

## Aether 旋风 bug 与青铜副本卡顿（2026-12-24 07:00 实测日志 + 上游核查）

- 实例日志 `logs/latest.log` 06:47–06:52：进 `dungeonmanager:raid_1`（aether_bronze）10.6 s（locate 472 ms、结构区块 3245 ms、舱区块 647 ms、搭舱 256 ms、倒计时 5 s）；之后 `Can't keep up` 2–3.7 s/刻、`ModernFix watchdog` 单刻 40001 ms。
- 6 份线程转储 `Server thread` 全部 = `com.aetherteam.aether.entity.monster.AbstractWhirlwind.aiStep` → `LivingEntity.travel` → `Entity.move` → `BlockCollisions.computeNext` / `BlockGetter.clip`（旋风互推导致大位移遍历）。
- 上游：The-Aether-Team/The-Aether issues #2782 / #2809，修复 commit `c93e0bc`（PR #2810，2025-10-08）= `#aether:whirlwind_unaffected` 加 `aether:whirlwind`+`aether:evil_whirlwind` + 删 `discard()`；Modrinth 1.21.1 最新版仍 1.5.10（2025-09-28），未含修复。
- 本机旋风尺寸 `EntityType` `sized(0.6F, 0.8F)`；`aiStep` 里 `getEntities(bb+2.5)` 过滤 `#aether:whirlwind_unaffected`；`MoveGoal.tick` 每刻 `level.getHeight(WORLD_SURFACE,…)`（未加载区块返回 minBuildHeight，便宜）。
- 本地修复：dungeon-manager 数据包 `data/aether/tags/entity_type/whirlwind_unaffected.json`（replace:false + 两个旋风 id）；jar md5 `6f14dadaf748fab509febc4259806a02`（2026-12-24 07:00 已部署，未重启实测）。
- **Windows 上 `DistantHorizons.sqlite*` 会在副本维度关闭后继续占着文件句柄**（实测 2026-12-24 08:20–08:21，日志 `saves/d261-test` quickplay）：`terraria\data\DistantHorizons.sqlite-wal: 另一个程序正在使用此文件` → 单次 `Files.walk` 删除会抛异常中断，`Files.move` 整个目录也失败（Python `os.rename` 实测 `WinError 5 拒绝访问`）；但 `region/*.mca`、`entities/`、`poi/`、`data/*.dat` 这些世界数据都能删掉（逐文件 try/catch 时只剩 DH 那三个文件）。→ 判「重置成功」只看世界数据有没有了，DH 缓存留给后台重试或下次启动清扫。来源：`dungeon-manager` 08:20–08:29 latest.log + 手动 rm 试验。
