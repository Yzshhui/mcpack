# 霓虹界 1 号副本 · 废弃诊所（cyber_clinic）规划书 v1.0

> 2026-12-18。依据：`cyberpunk-world-plan.md` v1.0（§4.1 难度 1）、D-149 / D-153 / D-154、用户 2026-12-18「先做第一个副本，给规划书」。
> 读法：**已核** = 拆包/代码查过；**拟定** = 我提的、等拍板；**待测** = 进游戏才知道。

## 0 一句话

霓虹界第一档：15 分钟、36×14×28 的小诊所；清 8 只机器人、开 6 箱、拿门卡开手术间铁门找到义体医生 → 撤离 → 首通得「义体授权」（世界规则之钥）。这是整条赛博线的入口。

## 1 范围

**v1 做（跑通「进 → 找医生 → 撤 → 拿钥匙」）**
- Sandevistan 6.2.1 进实例 + `prices.json` 并表（D-152 已算好，economy jar 未重编）
- 结构 NBT `cyber_clinic` + 结构 / 池 JSON
- 2 个新物品：`cyber_license` 义体授权、`clinic_keycard` 诊所门卡
- 新撤离条件 `RESCUE`（找医生）
- 首通发钥匙逻辑 + `world_rule_keys.json` 加 `cyberpunk` + `pool.json` 1 条 + 终端第 15 项
- 局内义体医生（mod 原生的村民职业，右键开它的手术界面）

**v1 先不做（Phase 2）**
- 门控 mixin（没戴钥匙吞掉 Sandevistan 的 V / TAB / R / G / H / Injector）—— 钥匙的意义所在，但先让「拿到钥匙」那一环跑通
- 医生回基地常驻（首通后）
- 其余 4 档副本、License 任务改（不再需要 Warden）、绿宝石来源

**验收线**：单人能在 15 分钟内进 `cyber_clinic` → 找到医生 → 读条撤离 → 背包里多一张「义体授权」，且 `/reload` 后 `world_rule_keys` 认得它。

## 2 关卡设计

### 2.1 结构（NBT `dungeonmanager:cyber_clinic`，40×19×32，**大楼街区的地下室**）

2026-12-19 用户改口：「诊所不要外观，做成地下室」「大楼街区的地下室」——不再有独立诊所门面：地上只有大楼底层门厅 + 街面，诊所主体在地下 B1（参考图 `cyber_refs/05_basement_entry.png`、`06_basement_clinic.png`）。

**已建**（方块工坊，`mcpack-dev/cyber-clinic-staging/cyber_clinic.nbt`，**40×67×32，23,763 方块，125,325 B**；预览 `cyber_clinic_shot4.png`；高楼版 2026-12-19 依参考图 02 加高）：

- y 0–11：地下岩层实心（stone + 随机 andesite/deepslate/gravel），中间掏空 B1
- y 12：街面铺装（石砖 / 裂纹石砖 / 灰混凝土 / 平滑石 / 砾石混铺）；楼梯井口 x31–34、z5–11 开洞；地面嵌「霓虹十字」海晶灯（x26–33 z17 横臂 + x29–30 z15–19 竖臂）
- y 13–18：地上门厅（x24–36、z2–13；墙浅灰混凝土）；南墙 z14 开口 x28–31（y13–15），上方玻璃 y16–17
- **地上街区（2026-12-19 加，高楼版）**：楼 A 诊所楼 y18–58 壳 + 屋顶 y59（窗带 y20–55 每 5 层）；楼 B 西北 x2–15 z1–11 灰混凝土 y13–50 屋顶 51（门 z11 x8–9）；楼 C 西南 x2–16 z19–30 浅灰 y13–40 屋顶 41（门 z19 x8–9）；楼 D 东南 x21–37 z20–30 灰 y13–56 屋顶 57（门 z20 x28–29，屋顶天线到 y66）；楼 A 屋顶水塔（y60–61）；街面斑马线（x30–33 z14–17 白混凝土）+ 2 盏路灯（x18 z15/18）
- B1（y5–9；地面 y4 = 磨制安山岩 / 手术间白混凝土；天花 y10 浅灰混凝土）：
  - 走廊：x6–34、z13–14（贯穿东西）
  - 北带 z4–11：档案/设备间 x6–12 ｜ 中间储物 x14–19 ｜ 手术间 x21–29 ｜ 楼梯间 x31–34
  - 南带 z16–24：候诊/药房 x6–14 ｜ 门厅/接待 x16–24 ｜ 东室 x26–34
  - 墙上门洞：z12（x8–9 档案、x16–17 储物、x25 手术间、x31–34 楼梯间→走廊）；z15（x8–9 候诊、x19–21 门厅、x29–30 东室）
  - 手术间门 = 铁门（x25, y5–6, z12，facing=south）
  - 楼梯：x31–34、z5–11，7 级石砖楼梯（facing=south，y=z）从街面 y12 下到 B1 地面；楼梯上方 y 至 12 已掏空
  - 楼梯（v7，2026-12-19 修）：用户「楼梯对着墙，下不去」——原 v4 从南(z11)高往北(z5)低，底落在 z4 一格死胡同（开口在 z12 走廊侧，等于没路）。**v7 改成从北(z5)高、向南下到 z11**：`y=16−z`（z5→y11 顶12 … z11→y5 顶6），`facing=north`，底级顶 6 顺接 z12 走廊洞（y5–6，地坪 y4 顶5）→ 走廊 z13–14；楼梯上方 y 至 12 已掏空一直通到门厅。`cyber_clinic.nbt` / `cyber_clinic_cutaway.nbt` 都已是 v7；v6（翻 facing 的错版）弃用作对照
  - 地表入口动线（2026-12-19 用户「看和地表入口方向是否融洽」核）：街面（z≥15，十字灯 z15–19）→ 南门洞 z14 x28–31 → 门厅（y13）→ 沿 x24–30 或 x35–36 绕过梯井到北端 z4 → 转南，踩 z5 梯顶（y11，顶12）下 7 级到 z11（y5，顶6）→ z12 洞（y5–6）进 B1 走廊 z13–14 → 往西进房间；下到底正好在门的正下方，顺；唯一折返点 = 绕井到北端再转身，嫌绕可改双跑/换梯段位置
  - 灯：B1 天花 12 盏海晶灯、门厅顶 4 盏
  - 已放：接待台（smooth_quartz x17–21, y5, z20）、手术台（iron_block 24,5,7–8 + 白地毯）、档案室书架（z4 墙 x7–11 y5–6）、药房木桶、6 个箱子占位（vanilla chest，待换模组柜）：药A(7,5,17) 药B(13,5,23) 零件A(7,5,14) 零件B(15,5,5) 门卡(20,5,21) 金库(10,5,7)
- **待做 / 待测**：① 模组方块替换占位（`sandevistan:clinica_ripperdoc`、Paladin's 柜子——资源包导入被编辑器禁用，要先在 MCP 设置里打开）；② 8 怪 + 医生实体不进 NBT，由生成时刷；③ 结构顶层街面在 y=12，进维度要让街面对齐超平坦地表（≈-61）→ jigsaw `start_height` 绝对 / placement 减 12，待实现验证
### 2.8 箱子与家具外观（2026-12-18 用户：箱子要专门外观 + 家具内饰，原版画风不合）

候选（Modrinth，1.21.1 neoforge 已查，jar 已拆）：

| mod | 许可 / 体积 / 下载 | 有什么 | 能挂 LootTable 吗 |
|---|---|---|---|
| **Paladin's Furniture 1.5.0**（`pfm`）| LGPL-3.0-only / 6.7MB / 1.9M | 180 方块：白·灰·铁冰箱、冷冻柜、厨房柜·抽屉·墙柜、书桌柜、沙发、扶手椅、办公椅、床、台灯 | **能**（`GenericStorageBlockEntity3x3/9x3`、`FridgeBlockEntity` 都 extends `RandomizableContainerBlockEntity`）；mods.toml 只依赖 neoforge + mc |
| **Macaw's Furniture 3.4.1** | ARR / 2MB / 7.8M | 652 方块：衣柜、抽屉、书桌、椅子（木系 15 种木）| 能（`StorageTileEntity extends RandomizableContainerBlockEntity`），但偏家居不赛博 |
| **Deco+（moderndeco）4.0.2** | ARR / 875KB | 77 方块：笔记本、电视、咖啡机、冰箱（BE）、沙发、扶手椅 | 冰箱是 BE（是否 Randomizable 未拆）；其余纯装饰 |
| **NeonDeco 1.2.0.a** | ARR / 3.3MB | 397 个霓虹灯牌 / 字母 / 条形灯 | 纯装饰 |
| **Assorted Containers 21.1.0.0** | GPL-3.0 / 338KB（需 Assorted Lib 1.08MB）| Locker / Glass Cabinet / Wood Cabinet / Warehouse Crate / Safe —— 外观最像「储物柜」 | **不能**（BE 是自研 `BaseStorageBlockEntity extends BlockEntity`，不吃 vanilla 战利品表）→ 要自己写代码填内容 |
| Hospitals 4.1.0 | MIT / 22.6MB | 150+ 医疗方块 + 血 / 医生机制 | 太重，暂不用 |

**拟**：第一版用 **Paladin's Furniture** 的厨房柜 / 抽屉 / 冰箱 当 6 个「箱子」（`LootTable` 直接写进 NBT，沿用 6 张表名）+ 它的床 / 椅子 / 台灯 / 沙发当家具；候诊室/办公室再补 **Deco+**（笔记本/电视/咖啡机）+ **NeonDeco**（霓虹灯牌）——这两加不加待拍板。外观不足再加，不一次塞满。
- 风险：Paladin's 的容器是 mod 的菜单/界面，不是原版箱子 GUI；方块朝向 / 打开的动画要进游戏看；1 个 BE 可能只认 3×3 / 9×3 格；结构 NBT 要写对它的 blockstate（`facing` 等）

### 2.2 敌人策划 v3（2026-12-19 定稿）

**总纲**：1 号本「后巷手术间」15 分钟、难度 1，**静态 NBT 预置、不设刷怪笼**。怪不要求全是赛博造物：**行为模板照用现成的（近战冲锋 / 远程点射 / 重甲+电击），模型用谁家都行，故事设定我们自己写**。

**故事**：诊所的灯还亮着。手术台上留着没缝完的线，门外是还在巡逻的铁皮东西——医生没走，他被困在自己的手术间里了。

#### A. 主线 9 实体（v11 已落 NBT：8 怪 + 医生）

| 战场名 | 实体 id（来源） | 模板 | 数量 | 坐标（feet） | 设定 |
|---|---|---|---|---|---|
| 废料无人机 | `sandevistan:robo_drone` | 远程点射 | 3 | 门厅上方 (20.5,8,18.5)｜候诊 (9.5,7,19.5)｜走廊 (22.5,7,13.5) | 大楼旧清洁/送药无人机，程序没停，扫到人就当垃圾清 |
| 机械狗 | `sandevistan:robo_cao` | 近战冲锋 | 2 | 候诊口 (8.5,5,22.5)｜梯底 (32.5,5,12.5) | 大楼保安的巡逻犬，就是故事里的「门外还在巡逻的铁皮东西」 |
| 安保机器人 | `sandevistan:robo_seguranca` | 重甲 + 电击 | 1 | 地上门厅 (29.5,13,8.5) | 大楼原装保安，堵在楼梯口；医生出不来它也有份 |
| 移动哨兵 | `sandevistan:robo_esqueleto` | 远程 | 1 | 走廊·手术间门口 (25.5,5,13.5) | 安保系统的走地哨戒机，堵在医生手术间门外 |
| 自爆小车 | `sandevistan:robo_creeper` | 近战自爆 | 1 | 中间储物 (16.5,5,7.5) | 大楼拆迁/清运用的小推车，见人就撞上来炸（会炸墙炸箱） |
| 义体医生（不攻击） | `minecraft:villager`，`VillagerData.profession=sandevistan:ripperdoc` | — | 1 | (25.5,5,8.5) | 被困手术间，RESCUE 目标 |

- 译名（zh_cn 资源包已同步）：`robo_esqueleto`→移动哨兵、`robo_creeper`→自爆小车；`robo_zumbi` 仍删（设定拉胯）
- 用户 2026-12-19：自爆小车、骷髅改移动哨兵都行（推翻之前「creeper 不用」）

#### B. 换设定扩充（别的模组/原版现成实体，直接刷进结构，可混进 A 组）

| 战场名 | 实体 id（来源） | 模板 | 拟放 | 设定 |
|---|---|---|---|---|
| 太平间残躯 | `cataclysm:draugr`（Cataclysm） | 近战 | 东室/档案间 2 只 | 排异死在诊所的病人，旧义体还带着动 |
| 麻醉幻觉 | `cataclysm:the_watcher`（Cataclysm） | 远程悬浮 | 候诊 1–2 只 | 候诊室残余麻醉气没散，人看到的东西 |
| 医疗废物虫 | `minecraft:cave_spider` | 近战 | 中间储物 2 只 | 医疗废料桶后面滋生的 |

- cataclysm 实体掉落是奇幻物：生成 NBT 加 `DeathLootTable:"minecraft:empty"`（或改 sucata 表）防串味
- 直接用别的模组的成品实体不需要许可；只有拿它的模型/贴图做**新实体**才要看许可
- 已删：`robo_zumbi`（给原版僵尸换皮的拉胯设计）

#### C. 数值 / 进度

- v10：4 废料无人机 + 医生（zumbi/skeleton 删过一轮）
- **v11（已写 repo structure + staging out/cyber_clinic_v11.nbt）**：+ 机械狗×2、安保×1、移动哨兵×1、自爆小车×1 → 共 10 实体
- 游戏开着 jar 被锁：v11 的完整 jar 候补放 `Downloads/dungeon-manager-1.0.0_v11.jar`，关游戏替换进 mods 即可
- 数值全是模组自带、未测（`RoboZombie` 30 血 / 4 伤只是参考），1 号本打不打得动进游戏测
- 掉落：机器人照 mod（`sandevistan:sucata` 1–3），与 2.3 的 ~1,113 价值预算联动；B 组另算

### 2.3 箱子 6 个（各自独立 loot table）

| 箱 | 位置 | 内容 | EV 价值 |
|---|---|---|---|
| 药箱 A/B ×2 | 候诊 / 药房柜子 | `imunossupressor` ×1–2（100%）、`seringa` ×1–2（100%）、`pilula_sanidade` ×1（25%） | ~180 ×2 |
| 零件箱 A/B ×2 | 走廊 / 候诊角落 | `sucata` ×4–8、`componente_comum` ×1–2 | ~105 ×2 |
| 门卡箱 ×1 | 门厅台后 | `clinic_keycard` ×1（**100%**）、`sucata` ×2–4 | ~30 |
| 金库箱 ×1 | 二层档案室 | `chip` ×1–2、`chip_ram` ×1（15%） | ~337 |

- 6 箱 ≈ 937 + 机器人掉落 ≈ 176 ≈ **1,113 价值**（回收到手 ~1,000；另有 coins.json difficulty 0 的箱内硬币）
- 目标产出写 1,100–1,400 价值；**首通额外** + `cyber_license`（价值 0，不可回收）

### 2.4 门卡与铁门

- 新物品 `dungeonmanager:clinic_keycard`「诊所门卡」（价值 0）
- 机制（拟定）：`ClinicKeycardItem.useOnBlock`：右键 `minecraft:iron_door` 且门关着 → 置 OPEN=true、播音效；**不消耗**；不拿卡右键 → 无反应（可选动作栏「需要诊所门卡」）
- 手术间门 = 铁门，两侧铁栏杆；铁门/栏杆理论上可挖（围厚一点 / 不拦破坏型玩家，只是费时间）
- 门卡箱 100% 出卡，保证不卡关

### 2.5 义体医生（局内）

- 实体：`minecraft:villager`，NBT：`VillagerData:{profession:"sandevistan:ripperdoc", type:"minecraft:plains", level:2}`、`CustomName:"义体医生"`、`NoAI:1b`、`Invulnerable:1b`、`PersistenceRequired:1b`
- 位置：手术间床边；同房间角落放 `sandevistan:clinica_ripperdoc`（工作站点方块，防失业 + 该 mod 原设计）
- 交互：右键 = mod 原生的义体医生界面（装 / 拆 / 执照），我们不做改造
- **NoAI + 无敌**：不让它乱走 / 被误杀 → RESCUE 判定稳定（待拍板）

### 2.6 撤离条件 `RESCUE`（新增条件类型）

- `pool.json` 条件：`{"kind":"RESCUE","target":"sandevistan:ripperdoc","count":1}`
- 判定（`RaidObjectives.progress`）：扫该玩家 12 格内是否存在 `minecraft:villager`、profession id == `sandevistan:ripperdoc`、`isAlive()` → 有则 1；**达标后沿用现有 `COMPLETED_BY_DIM` 冻结**（见着医生就算救到，不要求带回撤离舱）
- HUD 文案：「找到义体医生 0/1」；describe：「找到义体医生」；医生死了 → 进度恒 0（HUD 红）
- 改动面：`RaidRequirement.Kind` 加 `RESCUE`、`RaidObjectives.progress`、`describe`、`/dungeon status`
- **备用（零 Java）**：条件改成 `CARRY clinic_keycard×1`（拿到卡就算），叙事弱一档；没时间时用它

### 2.7 奖励与钥匙

- 首通 / 每次撤离成功 → 发 `dungeonmanager:cyber_license` ×1（重刷照发，丢了能补；价值记 0 不可回收 → 不会印钞）
- 发放在撤离完成成功处（`RaidExtraction`）调 `CyberUnlocks.award(player, spec)`；`SavedData` 记已领（若改「只首通」就靠它）
- `data/dungeonmanager/world_rule_keys.json` 加 `"cyberpunk": ["dungeonmanager:cyber_license"]`
- `pool.json` 条挂 `"worldRule": "cyberpunk"`（空槽在本副本里也按 cyber 算，同灾变 9 条）

## 3 数据 / 实现清单

### 3.1 `pool.json` 追加一条（拟）

```json
{
  "id": "cyber_clinic",
  "structure": "dungeonmanager:cyber_clinic",
  "durationTicks": 18000,
  "borderMargin": 40,
  "difficulty": 0,
  "entryTime": -1,
  "holdTime": -1,
  "kind": "flat",
  "worldRule": "cyberpunk",
  "requirements": [{"kind": "RESCUE", "target": "sandevistan:ripperdoc", "count": 1}],
  "story": "诊所的灯还亮着。手术台上留着没缝完的线，门外是还在巡逻的铁皮东西——医生没走，他被困在自己的手术间里了。"
}
```

- 终端入口：左栏加第 15 项「废弃诊所」（照 `village_plains` 单列一行的做法：`RaidPortalMenu.optionCount/startRaid` + `RaidPortalScreen.optionLabels/introLines`，`ROW_GAP` 保持 15 或改滚轮）

### 3.2 结构文件

- `data/dungeonmanager/worldgen/structure/cyber_clinic.json`（`minecraft:jigsaw`，biomes `minecraft:plains` / 维度 FLAT 群系，start_pool `dungeonmanager:cyber_clinic`，`start_height` 绝对 0，`project_start_to_heightmap` 或绝对）
- `data/dungeonmanager/worldgen/template_pool/cyber_clinic.json`（单元素 `minecraft:single_pool_element` → `dungeonmanager:cyber_clinic`）
- `data/dungeonmanager/worldgen/structure_set/cyber_clinic.json`（random_spread；FLAT 的 `structureOverrides` 白名单要能从注册表找到含它的 set，D-114 的机制）
- `data/dungeonmanager/structure/cyber_clinic.nbt`（结构 NBT，含预置实体 = 8 怪 + 医生）
- 6 张 `data/dungeonmanager/loot_table/cyber_clinic_*.json`（药 / 零件 / 门卡 / 金库）
- 工具：Archivox 2.0.2 + 方块工坊造 NBT；造完进 `/dungeon test cyber_clinic` 量 locate / bbox / 舱体落点

### 3.3 新物品（2 件）

| id | 名 | 用途 | 模型 |
|---|---|---|---|
| `dungeonmanager:cyber_license` | 义体授权 | 世界规则之钥，`curios` ability_core 槽可戴；`data/dungeonmanager/tags/item/world_rule_key.json` 加它 | 借原版贴图（如 `minecraft:item/potion`? 待选） |
| `dungeonmanager:clinic_keycard` | 诊所门卡 | 右键铁门开门 | 借原版 `paper`/`map` |

- 两个都要 zh_cn + en_us lang、创造页签「工具与实用物品」、tips（tooltip 说明用途）

### 3.4 Java（v1）

1. `RaidRequirement.Kind.RESCUE` + `RaidObjectives.progress()` 分支 + describe / HUD 文案 + `/dungeon status`
2. `ClinicKeycardItem.useOnBlock`（iron_door → open）
3. 撤离成功 → `CyberUnlocks.award`（`cyber_license` 入包，满了掉脚边；SavedData 记已领）
4. `world_rule_keys.json` 加一行（数据，非 Java）
5. Phase 2：门控 mixin（`DrawingGateMixin` 式吞键，或 `MixinCataclysmArmorKey` 式 cancel 键）；医生回基地（世界出生点旁召唤村民 + 放 `clinica_ripperdoc`）

### 3.5 装包

- `sandevistan-6.2.1.jar` → 实例 `mods/`（staging 备份照 D-076）
- `prices.json` 并表 Sandevistan 281 件（D-152 的值在 `price-baseline/sandevistan-values.json`，脚本 `apply_sandevistan_prices.py`）→ 重编 `mcpack_economy` jar 部署
- `dungeon-manager` 重编（新条件 + 物品 + 互动物）→ 部署

## 4 验收清单（单人一轮）

- [ ] 终端左栏出现「废弃诊所」；`/dungeon test cyber_clinic` 日志有 locate / bbox≈36×14×28 / 舱体落点在南 8 格
- [ ] 地形纯平（FLAT），无草花无水；结构完整不嵌地
- [ ] 8 只机器人都是 sandevistan 的（Drone 会飞 / Zombie / Skeleton），击杀掉 `sucata`
- [ ] 6 个箱子都开得开、6 张表都对（门卡箱必出卡；药箱出 `imunossupressor` + `seringa`；金库出 `chip`）
- [ ] 拿卡右键铁门 → 门开 + 声效；没卡右键 → 不开
- [ ] 手术间里医生右键 → 开义体医生界面（装 / 拆 / 执照）
- [ ] 靠近医生 12 格 → HUD「找到义体医生 1/1」变绿 → 回撤离舱读条 10s → 撤离成功
- [ ] 撤离后背包有 `义体授权`；`/reload` 后戴进 `ability_core` 槽，日志显示 cyberpunk 激活（`AbilityCore.isActive`）
- [ ] 医生被打死（若无敌方会打他就不测杀他）/ 用 `/kill` 模拟医生死 → 条件永远 0、不放行
- [ ] 重刷：第二次也发钥匙（按拍板）；旧的难度档 / 灾变 / 村庄副本照常
- [ ] 启动到主菜单 + 进本：0 ERROR，无 mixin 报错

## 5 待拍板

1. 救医生判定：`RESCUE` 新条件（我走这条）还是 `CARRY 门卡×1` 变通
2. 医生 `NoAI` + 无敌，行不行
3. 钥匙重刷照发 还是 只首通
4. 结构尺寸 36×14×28、6 箱、8 怪、15 分钟 —— 照不照
5. 医生回基地（Phase 2）现在做，还是只发钥匙先
6. 门卡作用范围：只开铁门，还是连「门被挖开」也接受（当普通可破门）

## 6 风险

- **结构 NBT 谁造**：Archivox 能否导出带实体的 NBT（医生 VillagerData、机器人 entity id）+ 方块 NBT 要写对 1.21.1；没实测过
- **自定义 structure_set 能不能被 FLAT 白名单读到**（D-114 只走过 CTOV 自带的 set）；`kind: flat` 的 `structureOverrides` 依赖这一步 —— 第一件要测的事
- `RESCUE` 要从 `RaidRequirement` / `RaidObjectives` / HUD / describe / `/dungeon status` 全链路加
- 机器人数值未知（mod 自带），难度 1 可能偏难或偏易
- 医生被杀 / 走掉 → 条件永远 0：靠 NoAI + 无敌堵，但要看 mod 的 ryp 医生会不会主动开界面（NoAI 不影响交互）
- `cyber_license` 价值 0 会被 `prices.json` 的「0 价不收」逻辑处理（正确，但不能上商店/回收）
- 机器人 detail：`sandevistan:robo_drone` 等实体 id 已核（lang `entity.sandevistan.*`）
- 沙德维斯坦 mod 装进实例后它自己的 6 种怪 + 4 种矿走 `#is_overworld`，别的副本维度会跟着刷（本副本靠 `kind: flat` 不含它们？待测）

### 2.1b 临时副本接入（2026-12-19，让用户进游戏看地图）
- `dungeon-manager` 资源：`data/dungeonmanager/structure/cyber_clinic.nbt`；`worldgen/structure_set/cyber_clinic.json`（random_spread spacing16 sep8 salt1648723）；`worldgen/structure/cyber_clinic.json`（jigsaw，biomes [minecraft:plains]，`start_pool` → `worldgen/template_pool/cyber_clinic.json` 单个 rigid single_pool_element，`size 1`，`start_height {"absolute": -3}` + `project_start_to_heightmap WORLD_SURFACE_WG`，`terrain_adaptation none`）；`raid/pool.json` 加 `id cyber_clinic`（difficulty 0，kind flat，requirements []，durationTicks 18000，story「临时副本」）；lang 加 `gui.dungeonmanager.raid.cyber_clinic`。build 后部署 `1.21.1-NeoForge_21.1.268/mods/`。
- **坐标算账（2026-12-19 用户实测）**：FLAT 层 = 基岩 1 + 土 2 + 草 1 → 世界底 −64、草顶层 −61，`getFirstFreeHeight` 返回 −60。`start_height=-12` → startY −72：local y0–7 落 −72..−65（世界底以下被截掉）、地形 −64..−61 正好压在 B1 空腔（local 8..11）里 → 「被截断 + 空气被地形替换」。**改 `start_height=-3`** → startY −63 → local0 在 −63（贴 bedrock 上方）、B1 空腔 −58..−54、街面 −51（比平地草顶高 10 格，整块像高台）。若以后要「街面贴地、地下室真在地下」，得把 FLAT 预设施土层加厚（现在是 1+2+1，世界底 −64 塞不下 12 层地下）——那会同时影响 village_plains。
- **结构 NBT 用用户手改版**（`~/Downloads/霓虹界·废弃诊所.nbt`，已存 `mcpack-dev/cyber-clinic-staging/cyber_clinic_user.nbt`）：相对 v7 删 9 格——z12 楼梯/走廊洞口 y7–8 的 8 格 light_gray_concrete（洞口从 y5–6 开到 y5–8）、加删 (32,10,7) 一盏海晶灯。其余同 v7。23,754 块。

### 2.1c 内饰（2026-12-19，全原版方块，nbtlib 直接改结构）
- 街面海晶灯十字删除（恢复原混铺，按 seed23 复算）；改到门厅北墙内侧 z=1：竖 x29–30 y14–16 + 横 x28–31 y15 共 8 盏海晶灯十字
- 走廊：oxidized_copper 顶管（z14 y9 x6–34）、门牌 cyan_concrete（z12 门洞上方 x8/16/25；z15 x8/20/29）、cauldron 垃圾桶 (7,5,13)/(34,5,14)
- 手术间：无影灯吊臂 (25,9,8) iron_bars + (25,8,8) sea_lantern；器械台 (26,5,7) iron_block+(26,6,7) white_carpet；清洗池 (27,5,10) cauldron；监护仪 (29,5..6,4) black_concrete + (28,5,3) sea_lantern；器械柜 (21–22,5–6,11) white_concrete；输液架 (23,5–6,9) iron_bars
- 档案/设备间：机柜 (6,5–6,8–9) gray_concrete；桌 (8–9,5,9) smooth_stone + 椅 (8,5,10) slab；木桶 (11,5,10/11)(12,5,11)
- 中间储物：木桶 (18–19,5–6,4)(14,5,10/11)；铁箱 (19,5–6,10)
- 候诊：排椅 z18/z21（x8–12 smooth_stone_slab，靠背 y6 z19/z22 iron_bars）；药房柜台 (6–9,5,16) white_concrete +(6–9,6,16) glass；桶 (14,5,24)
- 门厅B1：叫号屏 (17–18,6,15) black_concrete + (19,6,15) sea_lantern；座位 slab (16–17,5,18/19)
- 东室：机柜 (33–34,5–6,23–24) gray_concrete；铁箱 (26–27,5,23)；桶 (32,5,16)；slab (30–31,5,18)
- 地上门厅：灰柱 (27,13–17,6)(35,13–17,4)；长椅 slab (35,13,7–8)；木桶 (25,13,3–4)；cauldron 花盆 (24,13,13)(36,13,2)；闸机 iron_block (26,13,11)(33,13,11)；破玻璃 rm (28,16,14)(31,17,14)
- 总 23,879 块 / 31 种状态；jar 已重打并部署（754,788 B）

### 2.1d 模组家具内饰（2026-12-19，用户：用模组家具 + 按故事设定摆）
- 安装 `paladin-furniture-mod-1.5.0-neoforge-mc1.21.1.jar`（Modrinth 下，6.7MB，dev 依赖只有 neoforge/mc；已放 mods 目录并随 dungeon-manager 重打部署）；另用已在实例的 `handcrafted 4.0.3`（oak_desk / oak_chair / oak_side_table / oak_cupboard，color=none/light_gray）。
- 故事设定：「诊所的灯还亮着。手术台上留着没缝完的线，门外是还在巡逻的铁皮东西——医生没走，他被困在自己的手术间里了。」→ 摆法围绕「医生困守手术间 + 外面还在运转」：
  - 候诊/药房：3+3 张 `pfm:white_arm_chair`（facing=north）排椅、`oak_side_table`（light_gray）茶几、`pfm:white_fridge` 冷藏药柜 (6,5,19)、`oak_cupboard` 药柜 (6,5,20)、`pfm:trashcan`、`white_modern_pendant` 吊灯 (10,9,20)、light_switch (13,6,15)
  - 门厅/接待：`oak_chair` 两张 (17/19,5,18)、柜台后 `white_arm_chair` (19,5,22)、`oak_desk` (22,5,21)、light_switch (23,6,15)
  - 档案/设备间：`oak_cupboard`×2（6,5,8/9 朝东）、`oak_desk` (8,5,9) + `oak_chair` (8,5,10)
  - 手术间（医生困守）：`working_table` 器械台 (26,5,7)、`oak_cupboard`×2 (21–22,5,11)、`white_arm_chair` (29,5,9)、`oak_side_table` (28,5,10)、`trashcan` (29,5,10)、light_switch (29,6,3)、手术台上方 `cobweb` 两格 (24,7,7/8)＝没缝完的线
  - 东室→值班/休息：`white_fridge` (33,5,24)、`gray_freezer` (34,5,24)、`white_simple_sofa`×2 (30–31,5,18 朝北) + (29,5,23 朝南)、`oak_side_table` (30,5,20) 上放 `iron_microwave` (30,6,20)、`white_modern_pendant` (30,9,20)、light_switch (28,6,15)
  - 走廊：`trashcan` (7,5,13)、`mesh_trashcan` (34,5,14)；地上门厅：`white_simple_sofa`×2 (35,13,7/8 朝西)、`trashcan` (24,13,13)
  - 删了此前原版 slab 排椅 6+4 张、灰混凝土机柜、药房木桶 2 只、旧 cauldron 垃圾桶等；原版柜台/叫号屏/管线/灯/书架留着
- 校验：所有 pfm/handcrafted 状态的属性组合都对过各自 blockstate variants（0 bad）；block 总数 23,864、palette 52。**朝向（facing/shape）是猜的语义，进游戏看歪了再调**；模组 BE 与战利品表未接（箱子占位仍原版 chest）。

### 2.1e 家具重摆（2026-12-19，**只在外面**做：用户已提交整合包，禁改仓库/实例）
- 用户：上一版家具「乱放一气，方向、逻辑、风格都不适合」。输出只写 `mcpack-agent/mcpack-dev/cyber-clinic-staging/out/cyber_clinic_v8.nbt`（+ `_cutaway.nbt`），**仓库 `mcpack-dev/dungeon-manager`、实例 mods、jar 一律未动**；要合由用户拍板。
- **facing 语义（按模型/代码核）**：blockstate `facing` = 靠背/靠墙那一侧（和原版楼梯满半格同套；arm_chair facing=north 模型 y=90 → 靠背在北、人朝南）。Paladin FridgeBlock.getStateForPlacement = getHorizontalDirection() → 玩家贴墙放时 facing=墙那侧。**上一版全按「朝向人」填反了**。
- 风格：handcrafted 橡木桌/椅/柜全撤（木和水泥诊所不搭），只用 Paladin's 白/灰/铁系列 + 白色混凝土柜体。
- 修硬伤：叫号屏海晶灯 (19,6,15) 卡在门洞 y6；候诊药房台占 (8–9,5,16) 挡门后（删）；走廊垃圾桶 (7,5,13) + 零件箱 (7,5,14) 把 2 宽走廊堵死（删桶）；东室沙发悬中间朝墙；档案桌/椅挪 x8→x7 让开门口。
- 新摆（facing=墙侧）：候诊南墙一排 3 张 `white_arm_chair` facing=south（人朝北）；药房台 x6–7 z16 + `white_fridge` (6,5,19) facing=west；门厅访客椅 (17,5,18) facing=north、职员椅 (19,5,22) facing=south、叫号屏旁灯 (22,6,15)；手术间无影灯改 x24 (24,9,8)+(24,8,8)、器械台 working_table (26,5,7) facing=east、白柜 (21–22,5–6,11)、医生椅 (29,5,9) facing=east；档案 working_table (7,5,9)+扶手椅 (7,5,10) facing=south；东室 sofa×2 (29–30,5,24) facing=south、扶手椅 (34,5,21) facing=east、冰箱+冷冻柜 (26,5,22/23) facing=west；地上门厅沙发 (35,13,7/8) facing 改 east。light_switch 一律 facing=north（墙 z15/z3，板朝房间）。

### 2.1g 副本正式名（2026-12-19）
- 用户吐槽「废弃诊所(临时)」→ 最终定名 **后巷手术间**（en: Back Alley Operating Room）；理由：黑诊所发「义体授权」逻辑冲突、拆线人备选未选。
- 改了 `assets/dungeonmanager/lang/{zh_cn,en_us}.json` 的 `gui.dungeonmanager.raid.cyber_clinic`，并直接替换部署 jar 里的两个 lang 条目（build.sh 仍因缺 libs 跑不了，改 zip 资源）。

### 2.1h sandevistan 汉化（2026-12-19）
- 该 mod 只有 en_us/pt_br/pt_pt，缺 zh_cn；769 键翻译完（子任务，逐条人工式重写非机翻 API）：术语 斯安威斯坦/义体医生/赛博精神病/神经稳定剂/免疫抑制剂/义体/心智/疯狂/义体负荷；占位符 %s %d 等校验 0 差异；4 条原样留英文（两首歌名、LED、纯格式串）。
- 许可核：jar 的 mods.toml 写 `license="MIT"`，但 CF 页面片段写 All Rights Reserved（互相冲突，CF 页被 Cloudflare 挡没能核实原文）→ 用户「要分发」→ **不发改过的 jar**，改发独立资源包：`resourcepacks/sandevistan-zh_cn.zip`（pack_format 34 / 1.21.1；`assets/sandevistan/lang/zh_cn.json` + README/LICENSE；已拷 Downloads）。改过的 jar 已挪到 scratch 备份不再分发。
- 另外查到 12 个 mod 也没有 zh_cn（adm/apollib/drawn-magic/generatorgalore/letsdo-foundation/lilis_pottery/LibX/lionfishapi/sandevistan/tectonic/unifiedmana/wick），未动。

### 2.1i 删掉 robot zombie/skeleton（2026-12-19）
- 用户「机器人僵尸/骷髅设定太拉胯——不要他们了」→ 从结构 entities 里删掉 robo_zumbi×3 和 robo_esqueleto×1，只剩 robo_drone×4（门厅上方/候诊×2/走廊）+ 义体医生。`out/cyber_clinic_v10.nbt` → 已同步仓库 structure 并 patched 部署 jar（jar 66,211 B nbt 条目）。
- 所以 2.2 表里的 8 怪变成 4 只（全是废料无人机）；要补怪待定（候选 robo_seguranca 安保机器人，未加）。

### 2.1j 敌人 v11（2026-12-19）
- 用户补：「自爆小车（robo_creeper）、骷髅改移动哨兵（robo_esqueleto）为什么不行」→ 收回之前 creeper 不用的判断，两只都进 v11（自爆小车 (16.5,5,7.5) 中间储物；移动哨兵 (25.5,5,13.5) 手术间门口走廊）；另加机械狗×2 (8.5,5,22.5)/(32.5,5,12.5)、安保×1 (29.5,13,8.5)。
- zh_cn 资源包改名：robo_esqueleto→移动哨兵(+刷怪蛋)、robo_creeper→自爆小车(+刷怪蛋)，guide.6.b 列表同步；两个 zip（resourcepacks、Downloads）都更新为 769 键。
- staging `out/cyber_clinic_v11.nbt` → repo structure 已换；jar 被 java.exe 锁 → 候补 `Downloads/dungeon-manager-1.0.0_v11.jar`。
