# 霓虹界 · 系列副本详细策划 v1.0

> ⚠️ **2026-12-20 起本文多处作废（见 decisions.md D-181 / D-197）**：Sandevistan 已请离、`cyber_clinic` 已下线，力量体系改为 Cybernetics 自己的义体体系；旧 5 章（诊所→街区→黑市→工坊→霓虹塔）和 License II–IV / 义体医生 / 义体授权一套不再适用。当前骨架：1 `cyber_lab` → 2 `cyber_hideout` → 3 拟 `cybernetics:data_center` → 终章潜入大厦偷东西 + 中枢（炮台 boss），boss 不急。下面正文仅作历史参考。

> 2026-12-18 出 v0.1；2026-12-18 按用户「做详细规划」扩成 v1.0（档位 / 数量 / 掉落 / 条件 / 门控 / 实现清单全部落到数字）。
> 依据：D-147（赛博力量体系走世界规则之钥）、D-153（义体出界口径）、D-149（策划书 v0.1 及两次补记：不设界主、钥匙改副本奖励）。
> 读法：「已核」= 拆包 / 查过；「拟定」= 我提的、等拍板；「待测」= 进游戏或拆模板才知道。价格都是 `prices.json` 的**价值**口径（回收 = ×0.9）。

## 0 一句话

世界主线「我的空岛通万界」里的一界（**霓虹界**）：一座义体改造过了头的废弃都市，唯一力量体系是赛博义体（Cyberpunk Sandevistan 6.2.1）。这一界**没有界主**，规则不认人、认系统和证件；世界规则之钥「义体授权」是 `cyber_clinic` 通关的副本奖励。5 档：废弃诊所 → 废弃街区 → 义体黑市 → 机械工坊 → 霓虹塔（主控核心）。

## 1 已核的底子

- **力量体系 mod：Cyberpunk Sandevistan 6.2.1** [已核，拆 jar，未进游戏实测]
  - MIT，11,453,638 B，1.21.1 NeoForge，modid `sandevistan`；必选依赖 neoforge ≥21.1 + 1.21.1（Create 可选、没装）
  - 植入体 90+ 件：多数 I–III 档，喷气背包 / 方舟反应堆 / 螳螂刀有 IV 档；Sandevistan 5 个型号（Apogee / Falcon / Dynalar / Zetatech / QianT）
  - 义体医生：村民职业 `sandevistan:ripperdoc`（POI `sandevistan:ripperdoc`，诊所方块 `sandevistan:clinica_ripperdoc`）；装 / 拆 / 执照（License II–IV）全在他那，未做执照工作台对应档配方锁着（`bench.locked`）
  - 代价：Cyberware Load → Insanity → 赛博精神病（20% 起涨，100% 失控）；`pilula_sanidade`（300）/ `imunossupressor`（50）/ `estabilizador_neural`（500）三档药；芯片永久扣 Mind 上限
  - 怪 6 种：Scrap Drone / Mechanical Dog / Security Robot / Robot Zombie / Robot Skeleton / Robot Creeper，掉落表只掉 `sucata`（1–3，Security 3–6，Dog/Creeper 1–2）；`#minecraft:is_overworld` 会自然刷 + 4 种矿（锂 / 铅 / 铝土 / 钛）
  - 能源线 FE、按键（V 开关、TAB+滚轮 + R 用、G 眼、H 扫描、J 面板、Injector）
  - 机器人 raid（`sinal_de_alerta`）判维度是主世界，**副本维度里用不了**
- **关键价格（D-152 / `sandevistan-values.json`）**：`sucata` 10、`componente_comum` 30、`componente_melhorado` 80、`componente_alta_precisao` 250、`chip` 75、`chip_*` 2000–2500（I 档）、`imunossupressor` 50、`pilula_sanidade` 300、`estabilizador_neural` 500、`seringa` 20、Sandevistan I 9000 → IV 39000–43000
- **世界规则之钥门** [已核，D-128 / D-129 / D-135 / D-140]：`ability_core` 槽 1 位 + `world_rule_keys.json`；`RaidSpec.worldRule` 兜底；门控现成两条路（`DrawingGateMixin` 客户端吞输入 / `MixinCataclysmArmorKey` 取消键）
- **副本系统** [已核]：`pool.json` 45 条；难度档 1–5 从 `dungeons_arise` 抓成员；灾变 9 条 `difficulty: 0` 单独并列；撤离条件三类（提交 / 携带 / 击杀），**条件之间是「或」**；`DimensionKind.FLAT` 已有；512 直径一次性维度 + 单结构白名单；`story` 字段可显示
- **候选现成城市结构** [待拆]：`the-lost-city-by-berezka`（ARR 2.3MB）、`abandoned-city-buildings`（ARR 127KB）—— ARR 只能原样用（D-028）
- **自制结构路子** [已核]：Archivox 2.0.2（D-143 造过 16×14×16 小楼）+ 方块工坊

## 2 世界观与故事

- 界名：**霓虹界**（备选 义体界 / 铁躯界）
- 法则：**肉体可换**；义体改造普及到街头巷尾；义体医生是这一界最后还讲规矩的人
- 死法：改造过头的人发疯（赛博精神病），城市被机器人接管、街区废弃
- **没有界主**：规则不认人，认系统和证件
- 世界规则之钥：**义体授权** `dungeonmanager:cyber_license`（新物品）
- 5 条 `story`（拟，D-106 腔；走 `pool.json`）：

| 副本 | story（拟） |
|---|---|
| cyber_clinic | 「诊所的灯还亮着。手术台上留着没缝完的线，门外是还在巡逻的铁皮东西——医生没走，他被困在自己的手术间里了。」 |
| cyber_block | 「商业街只剩招牌还在闪。橱窗里摆的是义体，货架上是没人收的快递——风一吹，满街的铁皮声。」 |
| cyber_market | 「地下黑市没有街名。摊上卖的不是货，是别人身上拆下来的东西——谈价的、管账的，都是机器。」 |
| cyber_foundry | 「产线还在转。机械臂、传送带、成箱的零件，全都按旧章程走着——只是没人记得，是为谁生产的。」 |
| cyber_tower | 「塔顶的主控还在轮询年报。它不知道公司没了，只知道自己该护住这座城——杀进去，把闸拉了。」 |

## 3 力量体系详设

### 3.1 档位阶梯（拟）

| 档 | 玩家可拿到 | 前置 | 来源 |
|---|---|---|---|
| 入门 | `cyber_license`（世界规则之钥）+ 医生回基地 | `cyber_clinic` 首通 | 副本奖励 |
| I 档 | 属性植入体 I（皮 / 骨 / 腿 / 心 / 神经 / 肺…）+ Sandevistan t1 | 有钥匙、医生能装 | 医生处买（绿宝石）/ 组装 |
| II 档 | I/II 档 + `chip` 类 + 药 II | License II（医生任务） | 医生任务 |
| III 档 | III 档植入体 + Sandevistan t2 | License III | 医生任务 |
| IV 档 | 喷气背包 IV / 方舟反应堆 IV / 螳螂刀 IV / Sandevistan IV | License IV | 医生任务 + 四阶材料（霓虹塔） |

### 3.2 医生与执照（已核文本，具体数值待拆代码）

- **License 任务实际要求** [已核，jawa 反编译 `Quests.build`，2026-12-19]：
  - License II：杀机器人 ×10 + 交 `lingote_aco`（钢锭，220）×16 + `componente_melhorado` ×6 + `capacitor` ×4（奖励 24 绿宝石 + 5 级）
  - License III：杀机器人 ×20 + `componente_alta_precisao` ×6 + `nucleo_computacional`（730）×2 + `fluido_refrigerante` ×4（48 绿宝石 + 10 级）
  - License IV：杀机器人 ×30 + **杀 `minecraft:wither` ×1** + `componente_alta_precisao` ×8 + `nucleo_computacional` ×6（96 绿宝石 + 20 级）
  - **没有 Warden 目标**（`quest.rip.accept.4` 的 “Bring me the Warden and the Wither” 只是台词）；`quest.obj.active`（时停分钟）lang 键存在但没进这三个任务
  - 需要的料折算价值：II 4,360 / III 3,160 / IV 6,380；IV 的凋灵得自己召唤（灵魂沙 + 凋灵骷髅头，下界要塞副本能出）
- 医生收费是绿宝石（`clinic.noemerald`）；绿宝石价值 420（`prices.json`），来源：现有渠道 + 我们往副本箱/机器人里注（loot modifier，D-093 同路）

### 3.3 出界口径（D-153 已定）

- **被动属性常驻**（血上限 / 护甲 / 移速…，出界也生效）
- **代价常驻**：Load → Insanity → 赛博精神病、Mind 上限扣
- **主动技走钥匙门**：V 开关 / TAB 轮盘 / R 用 / G 眼 / H 扫描 / Injector，没戴钥匙被吞；在霓虹界副本里空槽也生效（`worldRule` 兜底，同灾变）
- 卸植入体只能回义体医生那

### 3.4 被判「常驻被动」还是「主动锁」边界表（拟，分类级）

| 常驻被动 | 主动锁 |
|---|---|
| 皮肤系（implante_pele I–VI，减伤）、骨 / 腿 / 心 / 神经 / 肺 / 肾上腺（属性类）、RAM / 武术 / 止痛 / 行走 / 采矿芯片（属性类）、XP 植入体、太阳能、方舟反应堆（产能被动） | Sandevistan（V）、臂炮（轮盘 + R）、螳螂刀、大猩猩臂、喷气背包 / 飞行靴（空中机动键）、眼（缩放 / 夜视 / 激光 / 战术）、矿石扫描、自动注射器 |

> 分不清的归主动锁；真实实现要照 jar 里逐件 `Item` 的实际效果再校。

### 3.5 钥匙产出

`cyber_clinic` 通关撤离结算时直接发 `cyber_license` ×1（首通必出；重刷照发，丢了能补）。医生不签发。

## 4 系列副本详设（5 档）

全部 `difficulty: 0`，终端左栏单列「霓虹界」栏（照灾变 9 条）；地形 `FLAT`；`story` 见 §2；`epicGear` 空、`hostileGolems` 空。

| 档 | id | 暂名 | 外接尺寸拟 | 限时 | 撤离条件（拟，或关系） | 主产出 |
|---|---|---|---|---|---|---|
| 1 | `cyber_clinic` | 废弃诊所 | ≤60 | 15 分 | **RESCUE 医生**（新条件；降级：携带 诊所门卡×1） | 钥匙（首通）、药、`sucata`、`componente_comum`、门卡 |
| 2 | `cyber_block` | 废弃街区 | 80–140 | 25 分 | 提交 `sucata`×24 ／ 击杀 机器人×12 | `sucata`、`componente_comum`、`chip` |
| 3 | `cyber_market` | 义体黑市 | 100–160 | 35 分 | 提交 `componente_comum`×12 ／ 击杀 机器人×15 | `componente_melhorado`、药、`chip_*` |
| 4 | `cyber_foundry` | 机械工坊 | 180–220 | 45 分 | 提交 `componente_melhorado`×6 ／ 击杀 机械守卫×8 | `componente_alta_precisao`、芯片、材料 |
| 5 | `cyber_tower` | 霓虹塔 | 180–220 | 不限时 | 击杀 主控核心×1 | 四阶材料、主控核心、`componente_alta_precisao` |

### 4.1 `cyber_clinic` 废弃诊所（15 分 · 小）

- 结构（NBT 自制，约 36×14×28）：一间两层诊所 + 半塌门厅 + 一间地下室手术间；入口朝南，外围 3 条残街当缓冲
- 怪（静态，无笼）：Scrap Drone ×4、Robot Zombie ×3、Robot Skeleton ×1（在门厅 / 走廊）；手术间门口 2 只 Robot Zombie 当看守
- 箱子 6：药材箱 ×2（`imunossupressor` 1–2、`seringa` 1–2、`pilula_sanidade` 0–1 概率 20%）、零件箱 ×2（`sucata` 4–8、`componente_comum` 1–2）、门卡箱 ×1（**诊所门卡 ×1 必出**）、金库箱 ×1（`chip` 1–2）
- 「门卡」：新物品 `dungeonmanager:clinic_keycard`（不是撤离条件，是开手术间门的钥匙；开门不消耗）
- 医生：手术间里 `sandevistan:ripperdoc` 村民（名字「义体医生」，开局不可交易——门卡开了门、把 2 只看守杀掉才可交易）
- 撤离条件：**RESCUE 义体医生**（医生存活 + 撤离读条时在玩家 12 格内）——需新条件类型 `RESCUE`；降级（零代码）：携带 诊所门卡 ×1
- 首通奖励：`cyber_license` ×1 + 医生回基地（§6.4）；普通产出：约 1,200–1,800 价值
- 设计意图：第一次进赛博世界的门槛最低；同时把人（医生）救出来，接长期线

### 4.2 `cyber_block` 废弃街区（25 分 · 中）

- NBT 约 110×26×90：一条主街 + 两栋可上楼的多层（3 层、屋顶露台）；远景放一棵霓虹塔剪影（或直接用 `cyber_tower` 的远景版 NBT 当布景）
- 怪：Robot Zombie ×8、Robot Skeleton ×4、Robot Creeper ×2（静态）；楼上 2 只 Robot Zombie 当哨
- 箱子 8：零件箱 ×4（同 4.1 零件箱）、`chip` 箱 ×2（`chip` 1、5% `chip_ram` ×1）、药箱 ×1、武器箱 ×1（钢系工具：prices 里钢工具 230–1000）
- 撤离条件：提交 `sucata`×24（机器人掉落 12×≈2.5 + 箱 ≈ 15 → 期望 ~45） ／ 击杀 机器人×12
- 产出估 2,400–3,200 价值；期望 `sucata` 约 45、`componente_comum` 约 10

### 4.3 `cyber_market` 义体黑市（35 分 · 中）

- NBT 约 130×40×110：地下 2 层黑市（摊位 / 仓库 / 小隔间）+ 地面入口；灯光橙红
- 怪：Robot Zombie ×8、Robot Skeleton ×6、Security Robot ×2（守卫）
- 箱子 10：零件箱 ×3、`componente_melhorado` 箱 ×2（`componente_melhorado` 1–2、`componente_comum` 2–4）、药箱 ×2（`pilula_sanidade` 1–2、`estabilizador_neural` 1）、芯片箱 ×2（`chip`、20% `chip_*` I 档）、废料箱 ×1
- 撤离条件：提交 `componente_comum`×12 ／ 击杀 机器人×15
- 产出估 3,800–5,500 价值

### 4.4 `cyber_foundry` 机械工坊（45 分 · 大）

- NBT 约 200×48×120：产线大厅（传送带 / 机械臂造型）+ 料仓 + 控制室；可走的高架通道
- 怪：Security Robot ×6、Robot Skeleton ×6、Robot Zombie ×4、Robot Creeper ×2（静态 + 2 个刷怪笼？——**不用刷怪笼**，用静态巡逻，避免和机器人 raid 混淆）
- 箱子 12：零件箱 ×3、高精度箱 ×3（`componente_alta_precisao` 1–2）、材料箱 ×2（铝 / 锂 / 钛 / 铅锭 2–6）、芯片箱 ×2（I–II 档芯片）、药箱 ×1、金库箱 ×1
- 撤离条件：提交 `componente_melhorado`×6 ／ 击杀 机械守卫（Security Robot）×8
- 产出估 8,000–12,000 价值

### 4.5 `cyber_tower` 霓虹塔（不限时 · 大 · 终章）

- NBT 约 200×80×200：塔基 + 3 段塔身 + 塔顶主控室；每段主角 + 小怪
- 怪：各段 Security Robot / Skeleton / Drone 巡逻；顶层 **主控核心**（拟用 Fiw Bosses 数据驱动捏，GPL-3.0；或灾变 boss 换皮——待定）：会时停 / 闪现 / 召机器人
- 箱子 12（分布各段）
- 撤离条件：击杀 主控核心 ×1
- 产出估 18,000–25,000 价值（四阶材料 / 主控核心 / `componente_alta_precisao` / 药 III）
- 注意：**不产世界规则之钥**（钥匙在 `cyber_clinic` 首通）

## 5 玩家流程（从空岛到终章）

1. 空岛起步（木剑 / 面包 / 火炬）→ 进现有副本池刷钱（原计划）
2. 终端左栏出现「霓虹界」→ 第一步进 `cyber_clinic`（15 分，难度最低）：拿门卡 → 开手术间 → 清 2 只僵尸 → 带医生撤离
3. 首通结算：得 `cyber_license` + 医生回基地；把钥匙装 `ability_core`（和能力核心互斥：戴它就不能戴 glyphcast 法术书 / cataclysm 怪奇之钥）
4. 医生回基地后：装 Sandevistan t1（9000 价值，绿宝石收）、接 License II 任务（杀机器人 / 累积时停 / 交零件）
5. `cyber_block` 刷 `sucata` + `componente_comum`；`cyber_market` 刷 `componente_melhorado` + 药；`cyber_foundry` 刷高精度 + 芯片
6. License II（杀机器人 10 + 钢锭16 + 改进件6 + 电容4）→ II 档 → License III（杀机器人 20 + 高精度6 + 计算核心2 + 冷却液4）→ III 档 → License IV（杀机器人 30 + **杀 1 只凋灵** + 高精度8 + 计算核心6）→ IV 档；凋灵要自己搭（灵魂沙 + 凋灵骷髅头），下界要塞副本能出
7. `cyber_tower` 主控核心：带 IV 档 / 满药 / 喷气背包挑战
8. 长期目标：医生常驻基地（D-070 长期线）；赛博义体 = 跨世界常驻被动

## 6 落地清单（按依赖顺序）

### 6.1 数据（`pool.json` 等）
1. `pool.json` 加 5 条（字段照现格式；`worldRule: "cyberpunk"` 只给 `cyber_clinic`？——**拟定**：5 条全挂 `cyberpunk`，空槽兜底）
2. `data/dungeonmanager/world_rule_keys.json` 加 `"cyberpunk": ["dungeonmanager:cyber_license"]`
3. 撤离条件：新增 `RESCUE` 类型（`RaidObjectives` + HUD + describe）——工作量 1 个 Java 类 + 2 处 UI
4. 新物品：`cyber_license`、`clinic_keycard`、`mainframe_core`（主控核心）——lang + 模型（借原版贴图）+ 创造页签
5. `prices.json`：3 件新物品 + 没定过价的（已由 D-152 790 件定价，覆盖了 mod 内容）+ 按本策划的掉落物核对

### 6.2 门控
- 客户端 mixin：`!AbilityCore.isActive(player,"cyberpunk")` 时吞 / cancel V / TAB / R / G / H / Injector
- 服务端校验（防绕过）
- `ability_core` 单槽互斥已存在
- 落地前先拆一下：哪些键是 `KeyMapping`、绑定名（1.21.1 映射名可能是 `key.sandevistan.*`），写死 id 还是反射

### 6.3 结构（自制 5 个 NBT）
- Archivox 造 + 方块工坊校；尺寸按 §4；每个要留：门卡点、医生站位、箱子位、怪站位、撤离舱落点
- 先做 `cyber_clinic`（小），跑通后再做 2→5

### 6.4 医生回基地（拟）
- 首通撤离结算时：在空岛基地（`default.nbt` 出生点旁）召唤 `sandevistan:ripperdoc` 村民（`setPersistenceRequired`），名字「义体医生」；不可被怪打（放在保护圈内）
- 一局只放一个（SavedData 记已放）；重复首通不重复放

### 6.5 终端 UI
- 左栏加「霓虹界」栏 5 项（照灾变条目做法）

### 6.6 实测
- `/dungeon test cyber_clinic` → locate / bbox / 舱体落点 / 医生可交互 / 门卡开得了门 / RESCUE 判定
- 每档测一轮：箱子数量、掉落、条件达成率

## 7 风险（按严重度）

1. **License IV 要杀 1 只凋灵**（代码实锤，没有 Warden；首次拆包只看了台词，2026-12-19 反编译已更正）——我们副本里没有现成的凋灵，玩家得自己搭（灵魂沙 + 凋灵骷髅头）；是半断点不是死锁。要么在副本里放材料 + 给引导，要么改任务（MIT 可改）为「主控核心 ×1」
2. 4 种矿 + 6 种机器人 `#minecraft:is_overworld` 会刷进副本维度（覆盖 biome_modifier 待测，或接受）
3. 机器人 raid（警报信号）只认主世界 → 副本里是哑的
4. 医生收绿宝石；绿宝石我们自己也要（D-141 军械商）→ 是否改成「废料/零件」要拍板（改 mod 代码）
5. 门控要写 Java + mixin；被吞键后要确认不跟其他 mod 抢键
6. 5 个 NBT 结构 0 进度，工作量大头
7. `Rescue` 新条件类型 + 医生 12 格判定要做
8. 数值（箱数 / 数量 / 价格）全靠估，实测回填

## 8 待拍板

- 界名（霓虹界？）
- 五档尺寸 / 限时 / 条件数字照不照
- 救医生判定：A 新条件类型 `RESCUE` 还是 B 门卡变通
- 医生回基地：是/否
- 钥匙物品：新物品 `cyber_license` 还是 mod 现成件
- 是否 5 条全挂 `worldRule: cyberpunk`
- 城市结构自制 还是 先借 the-lost-city-by-berezka / abandoned-city-buildings 的现成件
- 终章 boss：Fiw Bosses 捏 还是 灾变 boss 换皮
- License IV：改任务（换成主控核心）还是别的
- 医生收费：绿宝石原样 还是 改废料/零件

## 9 模拟游玩（天翼 xing4.1-preview，2026-12-18，答 3921 字，原文 `scratch/neonworld/sim_answer.md`）

**推演结果（单人）**：21–23 局能打到终章——`cyber_clinic` 首通（钥匙 + 医生）→ 6 局攒 t1（9000）→ License II → t2 → License III → 10 局满配 III 档 → **卡 License IV** → 硬打 tower。各级产出/花费（回收 0.9 口径）大体自洽：clinic 净 ~1,200、block 净 ~2,200、market ~3,800、foundry ~8,000、tower ~20,000。

**模拟点出的硬伤（我认的）**：
1. **License IV 卡凋灵**（模拟当它 Warden+Wither 双缺：提示词照台词写了 Warden，代码实查只有「凋灵 ×1」，2026-12-19 更正）——凋灵要玩家自己召唤，霓虹界 5 本里没有现成的；不是绝对死锁，但要补引导或改任务。模拟给的改法（换成「tower 首通 + 时停累计」）只当备选。
2. **医生重刷矛盾**：首通把医生带回基地后，重刷 clinic 里的医生没了 → `RESCUE` 条件永远不满足。二选一：重刷时每次放「新的被囚医生」，或重刷条件改「携带门卡×1」。
3. **绿宝石没来源**：医生收绿宝石（价值 420），我们没渠道 → 往箱子/机器人注绿宝石，或改用废料/零件（改 mod）。
4. **关键数字缺**：License II/III 的任务数量（杀多少机器人 / 开时停多少分钟 / 交多少件）没查代码，模拟只能自编（X=20 分钟 / 杀 15 / 零件 30）；门票金额没定（模拟按 150 估）；医生手术费颗数（按 2 颗估）。
5. **新物品没价**：`clinic_keycard`、`seringa`、`mainframe_core`、四阶材料没进 `prices.json` → 0 价不收。
6. **钥匙重刷照发 = 印钞风险**（若可卖店）：要么钥匙价值记 0 不可回收，要么重刷不再发（只首通）。
7. **规则句要写清**：「没戴钥匙不能放主动技」vs「霓虹界副本里空槽也生效」——后者是本界法则生效（`worldRule` 兜底），不矛盾，但文案要说明。
8. **终章不限时 + 单人全损**：模拟说是全损漩涡，拟把 tower 限时改 90 分钟（待拍板）。
9. 商店 1.1 / 回收 0.9 的口径（模拟自己没分清——这是我们既有规则，不算策划问题）。

落地前必须补：第 1、2、3、5、6 条 + §6.6 的代码实数（License 数量、门票、手术费）。
