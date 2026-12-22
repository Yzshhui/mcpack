# 霓虹界 · 系列副本方案 v2.1（草案，2026-12-22）

> v2.1 = v2.0 拉长版：章节从 4 章扩到 6 章，**剧情按战力分层编排**（每一章对应一段改造深度，中枢对你的态度跟着改造率变）。
> 取代 `cyberpunk-world-plan.md`（v1.0，已按 D-181 / D-197 作废）。
> 读法：「已核」= 拆包 / 实测 / 读源码确认；「拟定」= 我提的，等拍板；「待测」= 进游戏才知道。

## 0 一句话

霓虹界 = 6 章，战力刻度是 **Humanity 改造率**：0 是肉人，100 是赛博精神病。中枢通过义体固件读得到每个人的改造率，所以**你越强，它越认得你**。六章依次是实验室 → 藏身处 → 数据中心 → 义体诊所 → 装配厂 → 大厦，前三次是「学怎么改造」，后三次是「改造的代价找上门」。

## 1 已落地的三章（已核）

| 章 | id | 结构 | 时长 | 撤离条件 | 教学位 |
|---|---|---|---|---|---|
| 1 | `cyber_lab` | `createcybernetics:lab`（地表入口 + 手术房必出 `lab_entry_surgery`） | 30 分 | 杀 cyberzombie×4 + cyberskeleton×1 + 携带报废义体×1 | 义体件、手术舱、说明碎片按 J 读、地表入口的义体医生（adm 对话树） |
| 2 | `cyber_hideout` | `dungeonmanager:cyber_hideout`（自制 33×14×33，地下） | 30 分 | 杀 cyberzombie×6 + cyberskeleton×2 + 携带 quickhack_shard×3 | Cyberdeck / 微程序 / 破解程序、服务器塔、潜客 NPC、自助手术位 |
| 3 | `cyber_data_center` | `dungeonmanager:cyber_data_center`（自制 45×18×45，地表）+ CityWorld 街区 | 40 分 | 杀 cyberzombie×8 + cyberskeleton×4 + 携带 quickhack_shard×4 | 撬箱、砸块、涨热值、五档追兵、线人 NPC |

通用：`cityBackground` / `noVanillaMobs` / 夜锁 / 自有 `cyber_*`·`city_*` 战利品表（无金币）/ 终端「霓虹界」系列。

## 2 战力分层：改造率（本方案的核心刻度）

**已核**：`createcybernetics-common.toml` 的 `humanity = 100` 是基础 Humanity；12 个义体槽（BRAIN / EYES / HEART / LUNGS / ORGANS / RARM / LARM / RLEG / LLEG / MUSCLE / BONE / SKIN），每装一件按槽位扣 Humanity，扣光 = 赛博精神病。mod 还提供 `setBonus` / `setPenalty`（`humanity_bonus_*` / `humanity_penalty_*`），也就是上限可以被装备/药剂抬高或压低。

**已核**：mod 自带 9 个 FBC（全身体改造）房 —— `lab_fbc_gemini / samson / eclipse / spyder / aquarius / dragoon / dymond / genos / kildare`，各有明确 Humanity 成本（lang 文案里的 `HUMANITY COST`）：

| 型号 | 定位 | Humanity 成本 | 主要加成 |
|---|---|---|---|
| GEMINI | 巅峰人类 | 64 | +100% 攻击强度 / 攻击速度 / 挖掘速度 |
| SAMSON | 力量·耐久 | 96 | +200% 攻击强度 / 挖掘速度、+8 护甲、-75% 水下机动 |
| ECLIPSE | 速度·潜行 | 104 | +20% 疾跑、+50% 潜行速度、含 Sandevistan |
| SPYDER | 机动·潜行 | 104 | +50% 潜行、+10% 跳跃、合成色素隐身 |
| AQUARIUS / DRAGOON / DYMOND / GENOS / KILDARE | 未拆文案 | 未核 | KILDARE 已知给手术成功率 +50% |

拟定的玩家战力档（**只做叙事与敌人分档用，不写进代码当硬门槛**）：

| 档 | 改造率 | 玩家状态 | 中枢眼里 |
|---|---|---|---|
| T0 | 0–9 | 纯肉体 | 未登记生物，系统不看你 |
| T1 | 10–29 | 义眼/腿/手几件 | 有编号的散户 |
| T2 | 30–49 | 骨架 + 心 + 皮肤 | 活跃登记体 |
| T3 | 50–69 | 接近 GEMINI 的深度 | 高危登记体 |
| T4 | 70–100 | 一套 FBC | 未授权重型平台，主动猎杀 |

## 3 剧情分层机制：中枢读得到你的改造率

这一条是「剧情受战力分层影响」的落点，也解释了为什么后面几章越来越难：

- **设定**：这座城所有义体出厂都带中枢的握手协议。中枢不需要监视器，它通过你身上的件读你。
- **表现（拟定）**：改造率既是玩家状态，也是这一局的难度调节器 —— 同一个副本，T1 玩家进去遇到的是废料改造人巡逻，T3 玩家进去遇到的是保安小队 + 追猎者。敌人密度/档位跟改造率挂钩，跟「玩家等级/装备」解耦。
- **台词分层（拟定）**：三个 NPC 各有一套按玩家档位切分支的台词 —— 义体医生（看你的件说「你还想再上手术台？」）、潜客（肉人会被劝退）、线人（改造越深，他越不肯多说）。
- **终章三条路（拟定）**：低改造潜行 / 高改造硬闯 / 装 CPU 换掉人性走最强型号（细节与漏洞补丁见 §3.1）。三条都能通，代价不同，靠玩家身上装了什么自然分岔，不做分支动画。
- **不新增系统**：改造率读 Humanity 属性即可（现有），敌人分档复用第三章的 `CityHeat` 触发逻辑，台词复用 adm 对话树的多节点跳转。

## 3.1 漏洞与补丁（2026-12-22 用户「有没有漏洞？中枢可不可以关闭你的握手」）

原方案只写了「中枢读得到改造率」，没写它能不能动手，这是真漏洞 —— 能读的东西就能写。逐条补，全部落在 mod 现成机制上：

| 漏洞 | 补丁 | 成本 |
|---|---|---|
| 中枢能读你，那它为什么不直接关掉你的件 | **它确实能，而且只能这么关**：中枢不是神，它是个拿了 cyberdeck 的持有者，能发的就是 mod 已有的 quickhack（`microprogram_toggle_off` / `reboot` / `corrupt` / `drain` / `spike`）。玩家的对抗手段也现成：`brainupgrades_iceprotocol`（75% 概率拦截、-5 RAM、拦截耗 15 能量）。→ 终章中期直接变成一阶段：中枢周期性对你的义体发 quickhack，挡不住就随机一件失效约 10 秒 | 代码（中）：一条「中枢发 quickhack」的驱动 + 实测 ICE 在副本维度里生效 |
| 那它为什么不一开始就关掉所有人 | **政策分级，不是能力分级**：登记（遥测）→ 征费（通缉热值）→ 断件（高改造才做）→ 派 smasher（未授权重型平台）。全城居民装的是有签名的授权固件，关他们等于让城市停工 | 纯文案 |
| 玩家拆光义体躲起来怎么办 | **中枢记台账，不按当下改造率算**：登记过的峰值不撤销，临时拆件规避不了。另外拆件本来就要回医生（D-213 那条线） | 代码（轻）：一条 SavedData 记峰值 |
| 超过 100 Humanity 的 FBC 怎么装（DRAGOON 140 / GENOS 141 / KILDARE 128 / ECLIPSE·SPYDER 104 / COPERNICUS 101） | **只能靠 CPU 换掉人性**：`brainupgrades_cyberbrain`（Cerebral Processing Unit）把 Humanity 整个换成 Data Integrity，mod 自己的成就名就是「Cogito Ergo Sum — 装上它，放弃你的人性」。Data Integrity 会掉（75/50/25/0% 逐级警告，负数 = 赛博精神病临门），只能在床上 boot down 恢复 | 已有的东西，不用做；但「Humanity 上限 bonus 有没有别的来源」未核实 |
| 回空岛以后中枢还管不管 | **跨维度断线**：中枢的遥测只在霓虹界维度里有，走的是世界规则之钥那一套。所以空岛安全 | 纯文案 |
| 城里居民为什么没被关 | **授权固件（签名）**：玩家的件是报废件 / 黑市件拼的，没有签名 → 未授权设备。这跟 `scavenged_*` 与成品件两套掉落完全对上，不用造新物品 | 纯文案 + 掉落已就位 |

**补丁带来的剧情升级（这是这次最值钱的一条）**：战力分层由此变成**三条路**而不是两条 ——

1. **低改造**（Humanity 用量低）：中枢认不全你，但你也 jack 不进机房（同轴端口本身就吃 Humanity）
2. **高改造**（Humanity 拉满、FBC 在 100 以内）：够强，中枢按台账认你，追兵最狠
3. **放弃人性**（装 CPU 换 Data Integrity）：能上 140/141 的最强型号，但恢复只能睡床、副本里掉光就疯 —— 最快也最脆

三条路各有代价，终章不用做分支动画，靠玩家身上装了什么就自然分成三条。

## 3.2 攻防玩法的引导：义体医生当向导（用户 2026-12-22 提，采纳）

quickhack 攻防是这界独有的玩法，玩家从没在 MC 里见过。原方案想用 actionbar 提示教，不行 —— 那是开发说明。改成**让义体医生当向导**，教学长在对话里。

### 为什么这条路成本最低（已核 adm 0.10.0 能力）

- 医生的对话已经是 adm 对话窗：`dungeonmanager:ripper_guide`（`ServerEvents.java`），已经注册过一个自定义动作类型 `dungeonmanager:ripper_trade` 打开 mod 自带交易界面 —— 机制跑通了，只需扩 JSON
- adm 的 `NpcDialogueDefinition$Choice` 字段已经支持：`condition`（条件）、`requiresItems` / `takeItems` / `giveItems`（查物品/给物品/收物品）、`setFlags` / `requiresFlags` / `missingFlags`（玩家级标记）、`commands`、`requiresAdvancements`、`requiresKills`、`trade`
- 也就是说「你身上有没有 ICE」「给你一套 ICE」「你问过这个没有」**全都不用写代码**，写在对话 JSON 里就行
- 唯一要写的代码：一个自定义条件类型 `dungeonmanager:humanity_band`（读玩家 Humanity 用量返回档位），供「按改造率切台词」用；`AdmDialogueApi.registerConditionType` 已经现成

### 医生的四个身份（同一个角色，每章换位置）

| 章 | 医生在哪 | 教什么 |
|---|---|---|
| 1 `cyber_lab` | 地表入口（已做） | 装件、手术舱、说明书按 J 看 |
| 2 `cyber_hideout` | **不在场** | 这一章是潜客的场子（网潜入门），医生只在潜客嘴里被提到一句 |
| 3 `cyber_data_center` | 不在场 | 线人教街区规矩（已做） |
| 4 `cyber_ripper` | 黑市诊所常驻 | **攻防主场**：告诉你会被人黑、给你装 ICE、按你的改造率讲三种处境 |
| 5 `cyber_fbc_lab` | 不在场 | 玩家自己扛（这一章就是要你脱离向导） |
| 6 `cyber_tower` | 不在场 | 考试 |

### 引导节拍（先体验，后解释）

1. **第二章**：进本约 3 分钟，被摸一次 —— 中枢发 `behind_you`（听觉 bug，零伤害，95% 成功率）+ 一行 actionbar。**不解释**。潜客的对话里只加一句「耳机里有声就回去找医生，他会看」
2. **第三章**：热值 Lv2 起真攻击（追兵里夹一个带 deck 的，用现有 `cyberzombie` 改名），玩家这时可能已经把第二章拿到的 ICE 用上了
3. **第四章**：医生说第一句就是「你身上有东西响过」——然后才解释这是探路、这城的人不砍你而是黑你、ICE 只是不容易被摸到不是不会被摸到。选项「给我装一个」直接 `giveItems` 给一套，选项「谁会黑我」按 `humanity_band` 分三支（低改造「没人管你」/ 中档「巡警开始在你身上找接口」/ 高档「中枢亲自点名」）
4. **终章**：常态攻击

### 断链修补（必须做）

- ICE 防御协议在 mod 里**只出现在 `loot_table/gameplay/hogboy_bartering.json`**（帮派以物易物）—— 玩家既不知道有这东西也不知道去哪换。所以：第二章入门箱 `cyber_netrunner_kit` 必出 `scavenged_iceprotocol ×1`；`city_shop_cyberdecks` / `cyber_data_cache` 低频出；第四章医生 `giveItems` 送一套（前面都没走到的玩家兜底）
- 教程文本用现成的：`data_shard_infolog_cyberdeck_security_brief`（mod 自带《CYBERINTRUSION AWARENESS》，全文讲会被黑、症状、开 ICE）
- 汉化包 `cybernetics-zh_cn.zip`（527 键）缺三条关键文本，要补：`tooltip...iceprotocol.tooltip1`（75% 抵消）、`message...quickhack.target.ice_blocked`、`message...quickhack.caster.ice_blocked`

### 为什么这样比发卡片好

玩家是**先被摸了一次、带着疑问回来的**，医生再解释，这就是记忆点。发卡片、发教学书是「先看说明书再去经历」，玩家永远不看。而且这套台词天然按改造率分叉，同一个医生对三个人说三种话 —— 剧情分层不用另做系统。


## 3.3 进度道具：入场条件 + 撤退条件（用户 2026-12-22 提，采纳）

诉求：别让人靠蛮力打，打到后面不知道该干嘛 —— 用「进度道具」当**入场条件**和**撤退条件**，玩家手上的东西就是他的任务清单。

### 现状（已核）

- 撤离条件已有三类：`KILL`（本维度击杀累计）、`SUBMIT`（撤离时扣掉）、`CARRY`（带够就放行不扣），另有 `RAID_ENDED`；多条默认「且」。解析在 `RaidPoolLoader`，UI 在 `RaidPortalScreen` 详情页逐条显示进度。
- **入场条件目前没有**：`RaidPortalMenu.startRaid()` 直接调 `RaidPreparation.begin()`，不查玩家背包。所以要做，得加一个字段 + 一处校验 + 一处显示。

### 进度道具选什么（这一步选错会锁死玩家）

**绝对不能选「会被装进身体的件」**：cyberdeck、同轴端口、ICE、FBC 全是植入体，一装上背包里就没了 —— 装完了反而进不去，逻辑反了。

选 **情报碎片 `data_shard_infolog_*`**：mod 自带、不占义体槽、不会自动消耗，一串文档正好把整个系列串起来。玩家背包里攒的那串碎片，就是他的行程表。

### 链条（每章一进一出，用现有物品，一件不新造）

| 章 | 入场（带入） | 撤出（带出） |
|---|---|---|
| 1 `cyber_lab` | —（第一本，谁都能进） | `data_shard_infolog_getting_started`（义体入门指南，手术房必出）×1 |
| 2 `cyber_hideout` | 入门指南 ×1 | `quickhack_shard ×3` + `data_shard_infolog_cyberdeck`（网潜入门箱已有）×1 |
| 3 `cyber_data_center` | Cyberdeck 手册 ×1 | `quickhack_shard ×4` + `data_shard_infolog_cyberdeck_security_brief`（被人黑的简报）×1 |
| 4 `cyber_ripper` | 安全简报 ×1 | `data_shard_infolog_fbc_guide`（全身改造指南）×1 |
| 5 `cyber_fbc_lab` | FBC 指南 ×1 | `data_shard_infolog_cpu_install`（CPU 安装文档）×1 |
| 6 `cyber_tower` | CPU 安装文档 ×1 | `data_shard_microprograms`（中枢数据盘）×1 + 杀 cyberzombie ×6 |

这条链顺带把三条路摆到明面上：终章入场必须是那份 **CPU 安装文档** —— 玩家拿着"放弃人性"的说明书去打中枢，选择在进门前就已经摆在手里了。

### 安全线（不做成硬墙）

- 缺件时不是静默拒绝，但**只说缺什么，不解释去哪拿**：详情页分两行写「入场需要：X（你有 N/1）」「撤离要求：Y」，缺的标红；点开始探索时一句话「还差 1 份 <名字>」。玩家自己会想（多解释就是剧透 + 啰嗦，D-204 的账）
- 碎片随时能补：副本是一次性维度，重进上一章会重新生成，箱子里会再出
- 入场条件只加在霓虹界六个具体副本上，**WDA 难度档随机那条不查**（随机出来的没有"上一章"）

### 要改的地方（机制改动，中等偏小）

1. `RaidSpec` 加一个字段 `List<RaidRequirement> entryRequirements()`（默认空），构造器补参数
2. `RaidPoolLoader` 解析 `entryRequirements`（写法与 `requirements` 一致）
3. `RaidPortalMenu.startRaid()` 校验：不足就发提示并 return（计数逻辑复用撤离条件那套）
4. `RaidPortalScreen` 详情页加一段入场条件显示
5. `pool.json` 六条各加 `entryRequirements`，并补上撤退条件里的"带出"项

## 4 六章总表（拟）

| 章 | id | 名字 | 结构来源 | 时长 | 玩家该到什么档 | 中枢认知 |
|---|---|---|---|---|---|---|
| 1 | `cyber_lab` | 废弃义体实验室 | mod `lab`（已做） | 30 分 | T0 → T1 | 未登记 |
| 2 | `cyber_hideout` | 潜客藏身处 | 自制（已做） | 30 分 | T1 | 第一次登记（脑部植入） |
| 3 | `cyber_data_center` | 数据中心 | 自制 + 街区（已做） | 40 分 | T1 → T2 | 活跃登记体，通缉上线 |
| 4 | `cyber_ripper` | 义体诊所·黑市 | mod `ripper_clinic` + 街区（拟） | 25 分 | T2 | 高危，但这条街不报系统 |
| 5 | `cyber_fbc_lab` | 义体装配厂 | 自制（拟，约 60×30×60） | 35 分 | T2 → T3/T4 | 未授权重型平台 |
| 6 | `cyber_tower` | 中枢大厦 | 自制（拟，约 60×90×60） | 45 分 | T3/T4 | 目标本体 |

节奏说明：前三次「学」，第四次「补给与代价」，第五次「跃迁」，第六次「收账」。第 4 章刻意做短（25 分）——它是一章喘息，不是升级关。

## 5 新章详设

### 5.1 第 4 章 `cyber_ripper` 义体诊所·黑市（拟，25 分）

- **结构**：`createcybernetics:ripper_clinic`（已核：mod 自带 jigsaw 结构，尺寸 9×7×14 —— 很小），配 CityWorld 街区当背景。**不往诊所旁边搭任何东西**（D-211/D-213）。诊所小就小，它是一个点，不是一个地牢。
- **内容**：义体医生（`createcybernetics:ripper`，28 血 4 攻，会做手术）驻场；周围街区的 dumpster / garbage_can / 储物柜走第三章那套 `city_*` 表（`remapCityLoot` 已实现，直接复用）。
- **教学/产出**：报废件 → 成品件的翻新（医生的交易界面，绿宝石收费）、免疫抑制剂（`neuropozyne_autoinjector`）、第一次明确的 Humanity 压力提示。产出偏低价值，主要是「补给 + 听医生讲中枢的真相」。
- **热值**：这条街**不报系统**（拟定：本章 `CityHeat` 关闭或阈值拉高到 2 倍）——黑市在这座城里的存在感就是「系统懒得管的地方」。这也给玩家一个安全的补给点。
- **撤离条件**：携带报废义体×3（把上一章攒的废件带来换）。

### 5.2 第 5 章 `cyber_fbc_lab` 义体装配厂（拟，35 分）

- **结构**：自制 NBT（约 60×30×60），中枢自己的产线：装配大厅（传送带/机械臂造型）→ 料仓（钛件/元件）→ 样品间（FBC 展示舱，材质照 mod 的 `lab_fbc_*` 房）→ 测试舱（关着的改造体）。
- **为什么自制**：第一章用的是 mod 的 `lab` 结构，第五章不能再拿来用（会与第一章长得一样，用户在 D-199 就批过「二三章结构长得像」）。而且 mod 的 FBC 房是零散小块，拼成一个大厂得自己来。
- **产出**：FBC 套件（`lab/fbc_room` 表已有 FBC 件，已核），钛/元件，第一套 T3 装备。
- **难度**：本章是「敌人最强的一章」——被中枢识别为未授权平台，保安 + 追猎者全上。smasher **不**放在这里（留终章）。
- **撤离条件**：杀 cyberzombie×10 + 携带 1 件 FBC 件（拟定；FBC 件是本章主产出，必带出）。

### 5.3 第 6 章 `cyber_tower` 中枢大厦（拟，45 分）

沿用 v2.0 的设计，不重复展开，要点：

- 自制竖向大厦 NBT（约 60×90×60，四段：服务通道 → 办公层 → 机房层 → 顶层中枢室）+ CityWorld 背景，`borderMargin` 只包住大厦（约 80），不扫全城。
- **中枢不造实体**：物理层用 `createcybernetics:smasher`（已核：150 血 / 18 攻 / 击退 2.0 / 移速 0.3，抓摔 + 范围砸 + 踢击，原本是 mod 的林地府邸 boss，我们 spawn 一具），数据层用 `createcybernetics:cyberspace`（已核：per-player 程序化维度，13 个片段，ICE + BreachProtocol 破解小游戏，退出回 jack in 的塔）。
- **偷的东西**：一张数据盘（拟定用现成 `data_shard_microprograms` 或 `macroprogram_*`，不造新物品），撤离走现成 `CARRY`。
- **门控**：jack in 要同轴端口 + 线缆 + 供电，这套件只在 `createcybernetics:chests/data_center/netrunning_gear`（端口报废 10% / 成品 6%、线缆 65%）出，即第三章 netrunning 箱 → 想打终章得先在第三章把网潜套件搜齐，不用给终端加锁。
- **三条路结局**：低改造潜行 / 高改造硬闯 / 装 CPU 放弃人性（见 §3.1）。

## 6 剧情节拍（按战力推进）

1. **实验室（T0→T1）**：你是黑户，摸进废弃实验室，第一次把不属于自己的东西装进身体。医生只说「疼是正常的」。
2. **藏身处（T1）**：潜客告诉你这行的规矩：脑子一动，中枢就多一条关于你的记录。你不信，但他给你的入门箱里全是教程。
3. **数据中心（T1→T2）**：你在街区撬箱子，第一次被系统标记。追兵不再是废料改造人，是有编制的。
4. **黑市诊所（T2）**：医生看了你的件，说「你已经过了能退回去的量」。这条街不报系统，因为它自己就是系统的盲区。
5. **装配厂（T2→T3/T4）**：你发现自己在造的东西有出厂编号 —— 这座厂本来就是中枢给人换身体的产线。你装的每件都在替它记账。
6. **大厦（T3/T4）**：中枢本体。低改造可以摸进去偷走数据、不留名；高改造会从正门被请进去，赢了也是它记录里的一个新型号。

## 7 落地顺序

1. **医生向导的第一版（纯 JSON + 1 个条件类型）**：扩 `dungeonmanager:ripper_guide`（第一章医生）加「你会被人黑」「给我装 ICE（giveItems）」「谁会黑我（humanity_band 三分支）」，同时做断链修补（`cyber_netrunner_kit` 必出 `scavenged_iceprotocol`、两条城市表低频出、补 3 条 lang）—— 这一版不碰副本结构、不改难度，先把「拿得到、有人讲」打通
2. **入场条件机制**（§3.3）：`RaidSpec` 加 `entryRequirements` + `RaidPoolLoader` 解析 + `RaidPortalMenu.startRaid` 校验（缺件只说缺什么，不解释去哪拿）+ `RaidPortalScreen` 详情页显示 —— 这是导航骨架，越早做后面越好排
3. **进度道具链（纯数据）**：`pool.json` 六条各加 `entryRequirements` 与「带出」项，保证每章那份碎片必出（第 1 章手术房已必出、第 2 章入门箱已有、第 3 章要进 netrunning 箱的固定项、第 4 章医生 `giveItems`）
4. **第 4 章进池子**：`pool.json` 加 `cyber_ripper`（结构 `createcybernetics:ripper_clinic`，25 分，无热值或高阈值），验证「小诊所 + 街区背景」跑得起来
5. **台词分层**：三个 NPC 的 adm 对话树按改造率分支（医生先做，潜客/线人跟上）
6. **hack 驱动**：第二章无害版 `behind_you` → 第三章真攻击，实测 ICE 拦截
7. **敌人分档**：把「按改造率决定追兵档位」接进 `CityHeat`（第 3、6 章共用）
8. **第 5 章结构**：自制装配厂 NBT + worldgen（照 D-206 的 `cityworld:structure_fit` 路径写 reserve）
9. **第 6 章**：大厦 NBT → smasher 落位 → 机房 jack in 实测
10. 数值回填：每章时长、敌人密度、产出

## 8 风险

- **smasher 偏软**（150 血）：满配 T4 玩家可能一刀带走，实测后再说要不要加护甲/加只数，不预调
- **cyberspace 是每人一条**：多人同局各进各自实例，数据盘人人都能拿 → 撤离条件的队伍合计口径要核对
- **第 4 章结构太小**（9×7×14）：一章只有一个小诊所会显得空，得靠街区搜刮撑，实测再定要不要扩（扩也是改 mod 的 jigsaw 权重，不自建）
- **Humanity 上限**：ECLIPSE / SPYDER 成本 104 > 基础 100，玩家必须先搞到抬上限的东西（免疫相关植入/药），这条链路要实测确认存在，否则 T4 玩家可能根本装不上
- **进度道具会不会被"用掉"**：说明碎片插进芯片槽后还算不算在背包里，直接决定入场条件能不能用碎片当钥匙 —— **必须实测**（插进槽 → 看背包还在不在）。要是插上就消失，入场条件得换成不会装进身体的物品
- **缺件提示要准**：入场条件如果只说「条件不足」，等于没说；必须说清楚缺哪一份、去哪拿，否则比不做还糟
- **改造率驱动难度**：要小心别把低改造玩家逼死（低改造 = 敌人少，但玩家也弱，两条曲线要对齐）

## 9 待拍板

- 六章这个长度和顺序（4 章诊所、5 章装配厂）行不行
- 「改造率决定敌人档位 + NPC 台词 + 终章三条路」这套剧情分层做不做（这是本次新增的最大一块）
- 第 4 章用 mod 自带的 `ripper_clinic`（小、现成）还是也自制一个黑市（大、要工期）
- 进度道具链（§3.3）这个选法认不认 —— 特别是「用情报碎片当钥匙、不用植入体件」这条，以及终章入场要那份 CPU 安装文档
- 攻防引导已经按你的意思改成「义体医生当向导」（§3.2）；要你点头的只剩一处 —— 第二章那次**零伤害的 `behind_you`** 做不做（医生教学不依赖它，但有它才有「先体验后解释」的那一下）
