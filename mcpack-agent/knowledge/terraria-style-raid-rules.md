# 泰拉瑞亚风格副本：内容规律（v0.1 草案，2026-12-22）

> 用途：库里已经装了汇流来世（Terraria 移植，1.2.15），这条线回答「拿它做副本时，里面的东西该按什么规律摆」。
> 已知前提：它整套世界生成/怪/事件打算全关（见 `facts.md`「汇流来世的隔离开关清单」），只留物品与合成 → 那么副本里的内容必须由我们自己按泰拉瑞亚的次序摆。
> 数字全部来自本机 jar 清点（2026-12-22）：2122 个物品 / 1302 个方块 / 2126 个配方 / 1484 张战利品表 / 1164 个成就 / 105 个结构 / 20 个群系 / 706 个实体（含 48 个 boss 级）。

## 一、泰拉瑞亚自己怎么排内容（七条，逐条对我们有用）

1. **一档矿 → 一档装 → 一个 boss → 下一档矿**。铜铁银金 → 陨石/狱石 → 肉山 → 钴/秘银/精金 → 叶绿。挖矿是喂装备的，装备是打 boss 的，boss 掉的材料又是下一档的入场券。库里对得上：169 个矿冶物品（`cobalt_ingot` … `chlorophyte_ingot` 全系盔甲武器工具）+ 2126 个配方。
2. **boss 是召唤来的，不是撞见的**。现成召唤物：`suspicious_looking_eye`（克苏鲁之眼）、`slime_crown`（史莱姆王）、`worm_food`（世界吞噬者）、`bloody_spine`（克苏鲁之脑）、`abeemination`（蜂后），另有 `mechanical_lens` 一类机械件和 `guide_voodoo_doll`（引出肉山）。**召唤物是合成品**，玩家自己决定什么时候在哪儿用 → 「准备」是玩家的事。
3. **地牢/神庙靠前置 boss 拿通行**。泰拉瑞亚：不打骷髅王进地牢就是被地牢守卫秒。库里有 `dungeon` / `dungeon_altar` 结构、`skeletron`、`skeletron_prime`、`temple_key`。
4. **群系绑定产出与钥匙**。20 个汇流群系（`the_corruption` / `the_crimson` / `the_hallow` 各带 desert、tundra 变体 + ash / chorus / dark_moon / moonblight / inverse / moonlit_dry_sea / glowing_mushroom）；16 把钥匙（`corruption_key` / `crimson_key` / `jungle_key` / `desert_key` / `frozen_key` / `hallowed_key` / `ocean_key` / `golden_dungeon_key` / `golden_key` / `key_of_light` / `key_of_night` / `shadow_key` / `rust_iron_key` / `mechanic_safe_key` …）。**钥匙只从对应群系的怪身上掉**，箱子锁在钥匙上，不锁在门上。
5. **场地准备本身就是玩法**。boss 战前铺平台、插心形灯、架篝火、喝药，战斗一半的胜负在准备期。
6. **事件波是压力源**。血月、哥布林军队、史莱姆雨、日食，定时来一波，逼你放下手头事回家守。我们已经有 `RaidAssault` 那套袭击引擎可以直接借。
7. **死亡有代价也有回收**。掉钱、留墓碑、能捡回来——对应我们 D-023 全损口径 + D-073 墓碑/引魂灯。

## 二、落到我们的搜打撤：六条硬规则（建议口径）

- **R1 一个副本 = 一个群系 + 一个 boss**。维度地形族与群系按章节定死，boss 用汇流实体（king_slime / eye_of_cthulhu / eater_of_worlds / brain_of_cthulhu / queen_bee / skeletron / the_twins / the_destroyer / skeletron_prime / plantera / golem / duke_fishron / lunatic_cultist / queen_slime / deerclops / wall_of_flesh 现成），不自己造 boss。
- **R2 锁在箱子上，不锁在门上**。不做「没打 boss 不许进下一章」这种硬门，改成钥匙/召唤物自然排序：本章只出本章群的钥匙，开本群的箱。撤离条件用现成的 `CARRY`（携带钥匙/核心），不新增条件类型。
- **R3 掉落即材料**。boss 掉的东西必须是「下一章要用/能做」的材料，顺手把物品来源接上——这也是给汇流 2122 个物品找渠道的最省办法：boss 掉落表 + 钥匙箱战利品表，而不是另造一套商店。
- **R4 准备期拿来做场地**。进本先搜刮/布置，召唤物握在玩家手里，什么时候召、在哪儿召由他定；撤离窗口开在 boss 死后。限时整体不变（25–45 分钟一档看体量）。
- **R5 事件波只在副本里响**。血月 / 哥布林军队 / 史莱姆雨按 R5 只允许在副本维度触发（主世界基地一响，基地就废了，这是这次隔离的初衷）。
- **R6 数值要按我们的战力线缩**。汇流用的是泰拉瑞亚数值（几百上千血），直接摆进来会把我们的 35 血僵尸、150 血 smasher 体系冲垮；缩放系数待定，先做一只 boss 测手感。

## 三、现成资产对应表（哪个结构配哪个 boss）

| 结构（jar 内 nbt，105 个里挑得出手的） | 天然对应的 boss / 玩法 |
|---|---|
| `dungeon` + `dungeon_altar` | skeletron 线、钥匙箱集中地 |
| `obsidian_castle` / `_bridge` / `_center` + `obsidian_pillar` | wall_of_flesh（肉山）场地 |
| `queen_bee_hive` | queen_bee |
| `pyramid` | 沙漠线 + `desert_key` |
| `jungle_shrine` | plantera / golem 线 |
| `crimson_cave` / `crimson_fossil` | brain_of_cthulhu 线 |
| `marble_cave` / `granite_cave` | 小 boss（granite_golem / rock_golem 现成实体） |
| `spider_nest` / `enchanted_sword_shrine` | 搜刮点 / 稀有武器点 |
| `mine_tunnels*`（6 变体）/ `underground_cabins` | 矿脉与钥匙掉落层 |
| `sky_village*` / `cloud_field` / `heaven_islands` | 空岛主题副本（和我们的基地世界观最贴） |
| `nether_tower*` / `oasis` / `shimmer_lake` | 章节 scenery |

## 四、待拍板

1. 章节数与该章节配哪几个 boss（按战力线排，先定前 3 章）。
2. 钥匙环、召唤物环是都做，还是先做召唤物（我建议两个都做，它们是「为什么往副本深处走」的全部答案）。
3. 汇流数值缩放系数（先拿一只 boss 实测再说）。
