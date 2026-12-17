# 项目现状（唯一入口）

> 更新规则：每次有实质进展就改这里，改完在 `decisions.md` 留一条记录。
> 最后更新：2026-12-17

## 一句话

MC **1.21.1 NeoForge** 整合包：空岛主世界当仓库，缴费进入**一次性维度**，维度里只有一个**灾变 boss 建筑** + 一艘**撤离飞船**，限时约 30 分钟，离开即销毁，下次进入全新地形。boss 建筑 = 夜莺老巢，维度 = 地图，飞船 = 撤离点（同时也是出生点）。

## 已定的骨架

- 版本：**1.21.1 NeoForge**（理由见 decisions）
- 建筑不手工摆，用 worldgen 自然生成；靠「维度小 + 禁其它结构」保证一个维度只有一个建筑
- 撤离点是结构（飞船），生成在建筑不远处；出生点就是它
- 灾变建筑本身够大，撑得起探索，不需要额外塞内容
- 副本做成**池子**（D-025）：新鲜感靠换建筑换 boss，不靠往同一个建筑里塞内容；第一个基础副本用 **When Dungeons Arise** 的结构（不带 boss，先把「进-搜-撤」跑通）
- 终端里选副本按**体量**分三档（D-034，取代 D-031 的海/陆/空）：小 ≤100 格 / 中 101–180 / 大 ≥181，按实测结构外接尺寸划线，`RaidDungeon` 枚举已改 SMALL/MEDIUM/LARGE、13 个实测结构入池
- **难度档（2026-12-17 合并后以本处列表为准，commit `c5b997a`）**：5 档 —— 难度 1 = 2 个 WDA / 难度 2 = 7 个 WDA / 难度 3 = 下界要塞 + 猪灵堡垒（进档随机抽，两本都限时 30 分钟，D-119）/ 难度 4 = 原难度 3 的 12 个 WDA / 难度 5 = 原难度 4 的 12 个 WDA；灾变 9 条 `difficulty:0` 逐个并列；`village_plains` 走 `assaultPool()` 单独列（`difficulty:3` 只影响硬币档与商店解锁计数，不进难度档随机池）；`pool.json` 45 条；左栏 15 项走滚轮滚动
- **本处已并入 main 的改动（D-102~D-109，commit `c5b997a`）**：连结石请求 HUD（D-104）、副本时间独立/硬币不重复刷/非灾变副本禁灾变怪（D-106）、撤离条件冻结 + 商店按难度 1–4 成功撤离 3 次解锁铁/钻/下界合金货品（D-107/D-109，shop 51 条）、YUNG 下界要塞优化 + 下界要塞/堡垒遗迹副本（D-108/D-109）
- 主世界空岛 = Skyblock 世界类型（Skyblock Builder 21.1.39 + LibX，已装模板实例），新建世界默认直接给空岛 = 客户端小 mod `defaultskyblock`（`mcpack-dev/default-skyblock/`，mixin `WorldCreationUiState`；D-010/D-012/D-014，D-011 作废）——**已实现并实测通过**：建世界屏直接显示「世界类型：推荐」（原「空岛」，`WorldTypeEntry.describePreset` 改名，文案在 mod 的 lang 文件里）；**难度也锁死困难**（D-067，同 mod 新增 `GameTabMixin` @Redirect 把 `Difficulty.values()` 砍成只剩 HARD + `WorldCreationUiState` 默认设 HARD；jar md5 `1b07058c` 已部署，**未进游戏实测**）
- 基地最小化（D-015）+ 基地模板定稿（D-058，2026-12-15）：模板岛 = 5×5×1 石英平台（`default.nbt`）+ 出生点北沿朝南 `[2,1,0]`；平台上一排摆箱子（木剑 ×1、面包 ×8、火把 ×16，数量为暂定）、副本终端 `raid_portal`、商店终端 `shop_terminal`；不再放树，不做仓库/工作台/熔炉；已替换进实例 config，未进游戏建世界实测；基地不刷怪走 SkyblockBuilder 保护圈（D-072：`spawn.json5` 只留 `mobs_spawn`+`mobs_spawn_egg`、半径 4 chunk，2026-12-17 改，未实测）
- 双人同局（D-059，2026-12-15 已实现、jar 已部署，未实测）：商店卖连结石 `dungeonmanager:pair_link`（50 余额）→ 右键对方发出请求、对方空手右键确认 → 任一方开一局两人同进同维度；撤离条件**全队一份**（击杀按维度共享、提交/携带全队背包合计、通行费只交一次）；副本内阵亡（非到点）→ 取消死亡转 spectator 观战等待，阵亡点立墓碑（D-073）：站墓碑旁 4 格内 5 秒自动救起（回 3 心）→ 改：2 格内持续右键墓碑 5 秒救起（回 3 心），或手持引魂灯 `dungeonmanager:soul_lantern`（商店 3900，D-090/D-091：耐久 1 且耐久条常显，队友阵亡时灯里星亮起，10 格内右键星飞向墓碑、12 tick 落地满血救起；用后星消失（spent 模型）、灯留在背包作废、右键没反应）；没救到 / 到点 → 真死掉落；连结石外观 2026-12-17 定稿（D-088）：用户选 ds4.1-flash 版（金环+紫晶环斜扣+下方小石头，原版贴图），已进 `models/item/pair_link.json` 并重编 jar `fe52a81e` 部署，启动到主菜单无模型报错（未进游戏看真实图标）
- 数值数据包化（D-066，2026-12-16 已实现、jar 已部署，未实测）：副本表搬进 `data/dungeonmanager/raid/pool.json`（40 条，与旧 `RaidSpec.POOL` 逐字段等价），经济 `prices.json`（948）/`shop.json`（20）同套；读取走服务端 `ResourceManager`（数据包覆盖，要 pack.mcmeta、`/reload` 生效），jar 自带值为兜底；热更走 `AddReloadListenerEvent` 监听（没 mixin）；jar md5 dungeon-manager `db6c78a9` / economy `07961d39`
- 副本入口 = 自定义方块 `raid_portal` + UI（D-017）：右键开菜单，菜单里选副本/看状态/缴费（D-018 骨架已实测通过，`mcpack-dev/dungeon-manager/`）
- 知识库：`E:\Hermes_Program_WorkSpace\mcpack-agent\`
- 经济体系底层：**独立经济 mod `mcpack_economy`**（D-044，`mcpack-dev/economy/`，第一版已部署，未实测）——余额（玩家持久 NBT）、价目表（打包 `prices.json`，**基础方块 0 价见 D-063 / 烧制燃料费见 D-064**：泥土/石头/木头一族和纯 0 价配方链产物共 265 项删掉 = 不收，烧制链上 40 项按「煤价/8」的燃料费回价（木炭 3、火把 1、石 3、玻璃 3…），余 908 项原价不动；**回收打五折**（D-065：表里是价值，回收 = ceil(价值×0.5)，硬币按面值；**紫水晶系降价见 D-084**：碎片 45→15、紫水晶块 180→60、染色玻璃 92→32、望远镜 101→71、校准幽匿感测体 135→45），jar md5 `2bb5a5e2` 已部署未实测）、硬币物品、商店方块 `shop_terminal`（回收 + 硬币↔余额兑换，商店购买页留位）；dungeonmanager 是它的下游；Lightman's Currency jar 已撤。模型已重做（D-049，多元素方块模型 + 水平朝向 + 3D 硬币堆，全借原版贴图，未实测视觉）；D-060（2026-12-15）商店方块补 `noOcclusion()` 修「贴着它的方块面被剔除/透视」，jar md5 `546497a1` 已部署，未进游戏目测
- 供电（D-056，2026-12-15）：Generator Galore 已装、`requireEnergy` 改回 true；商店加 4 档发电机（金 3716 / 钻 10391 / 绿宝石 15401 / 下界合金 24764），燃料 = 副本箱子的煤/木炭；jar md5 `eca89f93` 已部署，未实测
- 商店购买页（D-055 → D-079 → D-093，2026-12-17）：`mcpack_economy` 加「商店」页，17 条货单（`data/mcpack_economy/shop.json`，买价 = prices.json 价值 × 1.5）：煤炭 29 / 铁剑 213（木炭 5 已下架，D-093，回收价 2 照旧） / 线缆 27 / 控制器 2375 / 磁盘驱动器 2432 / 终端 2237 / 合成终端 3377 / 1k·4k·16k·64k 存储磁盘 761·2543·8528·29712 / 4 档发电机 3716·10391·15401·24764 / 连结石 50 / 复活图腾 3900；RS 三档处理器与四档存储元件共 7 条已下架（D-079）；**点货单只选中，数量条（-16/-1/+1/+16）+ 右下角「购买」才扣款（D-086，面板 296×220）**；jar md5 `078a443a` 已部署（含 D-084 紫水晶降价、D-080 修 余额修复、D-086 购买页改版），未实测
- 副本 HUD（D-048，2026-12-15）：准备期倒计时写进 boss 栏名字；进本报幕客户端自绘（1.8 倍、停 6 秒）；副本内倒计时 + 撤离条件走 `RaidHudPayload` 画在屏幕左侧竖排（每秒一包，客户端 2.5 秒收不到就消失）
- 存储仓库：**Refined Storage 2.0.9**（D-054，MIT，jar 已装实例、`config/refinedstorage-common.toml` 设 `requireEnergy = false`，未实测）；原 Tom's Simple Storage（D-046）已撤下；回收终端和它没自动化接口
- 动态光源（D-081 → D-083，2026-12-17 已换 jar：**Wick 1.1.2** 单 jar、101,847 字节、零依赖、纯客户端，MIT；撤掉 Sodium Dynamic Lights + TxniLib + Sodium Options API 三件；`config/wick.json` 生成、启动加载通过，未进游戏实测；回退在 `mcpack-dev/dynamiclights-staging/`）
- 装备显示耐久（D-076，2026-12-17 三个 jar 已装实例、启动到主菜单加载通过，未进游戏实测）：Durability Viewer Continuation 1.2.0（HUD 常驻显示护甲/工具耐久 + 箭数 + 空格 + 状态效果时长，GPL-3.0）+ Durability Tooltip 1.2.0（鼠标悬停看耐久数值，ARR）+ 必选前置 SuperMartijn642's Config Lib 1.1.8；staging 在 `mcpack-dev/durability-staging/`
- 战力/boss 层：**灾变 L_Ender's Cataclysm 3.33**（+ Lionfish-API、Curios）已装实例（D-043）；9 个灾变结构已入 `RaidSpec.POOL`，维度地形族（主世界 6 / 下界 2 / 末地 1）已实现（D-047，jar md5 `9e1fa71b`，未实测），`DEBUG_TARGET`=`cursed_pyramid`；终端已有「灾变副本（自选）」入口、调试通道行已从 UI 撤掉（D-050，jar md5 `e4591ebf`；D-051 不限时 + 击杀最终 boss 撤离，jar md5 `93a45ad3`）；铁魔法 + 联动附属的 jar 已装但先 `.disabled`（2026-12-15 用户：后续再加）；LSP 璀璨饰品（Lovely Sparkle Pieces）1.0.0.0（Curios 饰品，CC-BY-NC-SA，D-068）已进实例，未实测；「新手保护伞 / 亵渎契约」两件与 D-023 全损口径冲突，先不进副本 loot 和商店
- 近战战斗层（D-107，2026-12-17 三个 jar 已装实例、启动到主菜单加载通过，未进游戏实测）：**Better Combat 2.4.0**（`bettercombat-neoforge-2.4.0+1.21.1.jar`，ARR，原样装）+ 两个必选前置 Cloth Config 15.0.166（LGPL-3.0）+ playerAnimator 2.0.4（MIT，beta）；动画、武器碰撞盒判定命中、双持、横扫重做、长按连击；配置生成在 `config/bettercombat/`（`client.json5` / `server.json5` / `fallback_compatibility.json` / `weapon_trails.json`），灾变武器没专属数据、走 fallback 正则猜；staging 在 `mcpack-dev/combat-staging/`
- 中世纪装备层（D-108，2026-12-17 三个 jar 已装实例、dungeon-manager jar 已部署、启动到主菜单加载通过，未进游戏实测）：**Epic Knights 10.17**（`epic-knights-1.21.1-neoforge-10.17.jar`，ARR）+ 必选前置 Architectury 13.0.12；副本白名单开关 `pool.json` 每条副本 `"epicGear": true`（**现为空**：用户 2026-12-17 定 WDA 不要动，原 6 条 WDA 白名单已撤，等非 WDA 中世纪副本入池再挂），装备清单在 `data/dungeonmanager/raid/epic_gear.json`（chance 0.5、11 种怪、每槽位候选），进本时 `EntityJoinLevelEvent` 给空槽掷装备（不覆盖原有武器）；staging 在 `mcpack-dev/combat-staging/`
- 走调八音盒（D-096，2026-12-17 已实现、dungeon-manager jar 已部署、启动加载通过，未进游戏实测）：Curios 护符槽社交小玩具 `dungeonmanager:music_box`，戴上后走动放自研 8-bit 循环小调、站住约半秒淡出停、走得越快音调越高（潜行 ≈0.91 / 走路 ≈1.18 / 疾跑 1.30）；服务端每 3 tick 把「响不响 + 速度」发给佩戴者 24 格内的客户端，客户端给每个佩戴者建一条跟人的循环音轨（所以别人也听得见）；声音曲库 4 首 `trinket_music_1..4`（各 11–13 秒无缝循环，`mcpack-dev/tools/music-box/gen_tracks.py` 合成，无版权），每次起步随机挑一首不重复，模型 `music_box.json` 木盒+金梳+侧面摇柄；无配方、进创造「工具与实用物品」页签，未上架商店

- 绘画魔法层 ⏸ **已停用（D-118，2026-12-17 三 jar 改 `.disabled`，启不启用等定）**——原记录（D-110 / D-112，2026-12-17 三个 jar 已装实例、启动到主菜单加载通过，未进游戏实测）：**Glyphcast 1.1.0**（CurseForge `drawn-magic`，modid `glyphcast`，jar toml MIT / CF 页 ARR 对不上、按严口径原样装）+ **Unified Mana 0.18.2**（`unifiedmana`，ARR，beta）+ 附属 **`glyphcastmana` 1.0.0**（`mcpack-dev/glyphcast-mana/`，MIT，README/LICENSE/build.sh/中英 lang，jar md5 `ab4a4f7749e368fa623ea3932bb9954a`）——注册法力源 `glyphcastmana:glyphcast`（100 UMP、2 UMP/s）、施法按法术扣 UMP（mixin `SpellCaster.handleCast`，glyphcast 冷却/哑火/禁用不扣）、绘制每新一笔扣 2（客户端 `ClientDrawingGuard` 边沿检测发 `stroke_charge`，服务端 `tryConsume`，不够回 `mana_denied` → 取消绘制 + 动作栏）、mixin `TomeGift.onLogin` 拦住登录送法术书（D-109）；配置 `config/glyphcastmana-common.toml`（16 法术消耗全是我拍的默认值）；法术书配方（书+青金石+荧光石粉）没拦；自绘法力条（D-115：`config/glyphcastmana-client.toml` 开关 `hud.replace_unified_bar=true` 时用 client mixin 拦掉 Unified Mana 的 `ManaHudLayer.render`，`ClientManaHud` 画 92×4 细条 + 0.75 倍「当前/上限」，满 3 秒隐藏，改色/偏移全在 client toml；jar 已换 md5 `52d4e32f`）

## 下一步（按优先级）

- ⏸ ~~**实测 Glyphcast Mana（D-112）**~~：**已停用（D-118）不用再测**；以下旧步骤留档——重启游戏 → 开单人看 Unified Mana 蓝条是否出现（应 100/100、2/s 回）；断开手画一笔看扣 2（连起几笔连扣）；法力打空再画应中断绘制 + 动作栏「法力耗尽 · 绘制中断」；施法看按 `casting.*` 扣（fireball 15 等），不够出「法力不足 · 需要 X，当前 Y」且不施放；glyphcast 冷却中 / 画歪哑火 / 被禁用法术不扣；登录不再收到 Spell Tome（日志 `blocked the automatic Glyphcast spell tome gift for <名>`）；法术书配方（书+青金石+荧光石粉）还在，获取途径待定；**自绘法力条（D-115）也一起看**：满池 3 秒后隐藏、花蓝立刻出现、显示在血/甲行上方不叠、右数字「当前/上限」大小色对不对；`config/glyphcastmana-client.toml` 的 `replace_unified_bar=false` 应还原成 Unified Mana 原条
- 副本终端挂进创造页签（D-116，2026-12-17 jar md5 `f9562043`，未进游戏实测）：`addCreative` 的 TOOLS_TAB 里加 `RAID_PORTAL_ITEM`，创造搜「副本」可见（以前只能 `/give dungeonmanager:raid_portal`）
- **实测村庄袭击副本 + 军械商（D-114，2026-12-17 jar 已部署、启动到主菜单加载通过，未进游戏实测）**：CTOV 3.6.4（`[neoforge]ctov-1.21.1-3.6.4.jar`）+ 新 `DimensionKind.FLAT`（基岩+土+草超平坦、plains、无草花无湖，flat 用 structureOverrides 白名单）+ `ctov:medium/village_plains` 入池（id `village_plains`，限时 30 分钟，难度 3，epicGear true，`RAID_ENDED` 条件）+ 原版 Raid 触发（`RaidAssault`：给首个玩家挂 raid_omen → `level.getRaids().createOrExtendRaid`，每秒看 `isOver/isStopped` → 结束置标记）+ 终端左栏第 14 项「平原村庄」；`epic_gear.json` mobs 加 `minecraft:villager`；军械商 `RaidMerchant`（普通平原村民 + NITWIT 职业 + 名字「军械商」+ 发光描边，会走会死，放村庄中心，以钢锭换 9 种 Epic Knights 钢装备；`ServerEvents` 对其放行交易）；jar md5 `5991cb4e`
- **实测村庄袭击副本（D-114）**：开终端左栏第 14 项「平原村庄」→ 进本看平地形无草花、村子 locate 到 ctov:medium/village_plains；日志看 `assault started in ...`；袭击波次起没起、打完 `assault ... ended` → HUD「袭击结束 0/1」变绿 → 撤离放行；顺带看村民有没有穿钢甲；看军械商是不是落在村子中心、会不会乱走/被灾厄村民打死、右键有没有交易界面
- **实测击杀怪物弹窗（D-113，2026-12-17 `killpop-1.0.0.jar` 已装入 mods、启动到主菜单通过，未进游戏实测）**：重启游戏（新 jar 才加载）→ 进一局任意副本杀几只怪：准星下方应弹一个小框（淡金边+黑底）画着那只怪的模型，120ms 弹起再回落、约 0.7 秒消失，配一声短的击中音（连杀音调渐高），1.5 秒内连杀右下角出 `×N`；杀玩家不该弹、主世界杀怪不该弹；日志看 `Kill Pop 1.0.0 (killpop)`
- **实测 Epic Knights 怪物穿装备（D-108，2026-12-17 jar 已部署未实测）**：开一局白名单副本（如难度 1 修道院 / 灾厄营地）看日志 `epic gear: <实体> equipped in dungeonmanager:raid_N (#k)`、怪身上是否真穿着钢甲拿着钢武器；非白名单副本（如 fishing_hut）不该有；`epic_gear.json` 改 chance / 清单后 `/reload` 生效
- **实测 Better Combat（D-107，2026-12-17 三个 jar 已装实例、启动到主菜单加载通过，未进游戏实测）**：重启游戏（新 jar 才加载）→ 进副本挥几刀看三件事：动画/挥砍手感、武器碰撞盒命中（不用瞄准像素，看刀会不会扫到旁边的怪）、双持（主副手各一把剑，攻击键交替出手）；挥砍时如果出现红框调试线，把 `config/bettercombat/client.json5` 的 `isDebugOBBEnabled` 改 false；看灾变武器（炎葬/断魂战戟/天罚长戟…）的挥砍预设对不对（`config/bettercombat/fallback_compatibility.json` 按 id 正则猜，猜错了给它加一条专属 `weapon_attributes`）；横扫是重做的（`allow_vanilla_sweeping=false` / `allow_reworked_sweeping=true`），多目标伤害变低要有心理准备
- **实测副本故事显示（D-100，2026-12-17 jar 已部署未实测）**：重启游戏 → 开副本终端 → 点任一灾变（如被诅咒的金字塔）看右栏名字下面是否多出几行灰色故事、和后面限时/撤离条件之间隔一行；滚动条照常；点 WDA 难度档右栏不应出现故事
- 保险匣（D-098，2026-12-17 已实现、两 jar 已部署、启动加载通过，未进游戏实测）：商店卖 `dungeonmanager:insurance_case`（3000 余额；价目表价值 2000）；副本里一手拿匣子、另一手拿要保的那组右键 → 整叠立刻送出副本记进主世界寄存账（SavedData 落盘），回主世界（撤离 / 阵亡重生 / 被送出）后下一秒塞回背包、满则掉脚边；潜影盒 / 装着东西的容器 / 背包类（按 id·类名·组件名关键词挡）不收；不给撤离条件计数；D-023 的零保险口径改为「只有保险匣能保一组」
- **实测保险匣（D-098，2026-12-17 两 jar 已部署未实测）**：重启游戏 → 商店买保险匣（3000）→ 进一局任意副本 → 一手拿匣子另一手拿一组东西右键：应扣 1 个匣子、那组从背包消失、动作栏「已送出：X ×N」；故意阵亡或撤离回主世界 → 下一秒背包里出现那组（满了掉脚边）+「寄存送达」；副本里用潜影盒 / 装满的收纳袋试一遍应被拒（「背包和装着东西的容器不能寄存」）；主世界拿匣子右键应提示「只能在一局副本里用」；退游戏重进看寄存账是否还在（存档 `data/dungeonmanager_insured.dat`）；日志核对 `sent out ... via insurance case` / `delivered insured ...`
- **实测走调八音盒（D-096，2026-12-17 dungeon-manager jar 已部署未实测）**：重启游戏 → 拿 `dungeonmanager:music_box`（创造「工具与实用物品」页签或 `/give`）→ 装进 Curios 护符槽 → 走动：应放一小段滑稽小调、站住约半秒停、疾跑调变高；开双人（或第二个客户端）验证 24 格内另一个人也听得到、摘下来立刻停
- **实测副本箱子概率硬币（D-093，2026-12-17 dungeon-manager jar 已部署未实测）**：重启游戏（新 jar 才加载）→ 进一局任意 WDA 副本开几个箱子，看日志有没有 `coin loot: +N coin(s) [jackpot] in dungeonmanager:raid_N (difficulty X)`、背包里出现 `mcpack_economy:coin`（可去商店兑余额）；主世界基地箱子不该出硬币；数值在 `data/dungeonmanager/raid/coins.json` 可调（难度 1–4 + 0/灾变同 4 档）
- **实测附魔加价 + 杂碎 0 价（D-088，2026-12-17 economy jar 已部署未实测）**：重启游戏后悬停看附魔书/附魔装备的「回收 N」是否带附魔加价（锋利 V 书 138、经验修补 125；钻石剑锋利 V + 抢夺 III + 耐久 III 回收 1106）；花岗岩/闪长岩/安山岩/雪球/种子不显示价、不能卖，羊毛/纸/线/砖照旧有价
- **实测旅商营地补刷铁傀儡 + 村民拒绝交易（D-087，2026-12-17 jar 已部署未实测）**：进一局旅商营地看日志 `spawned 3 extra iron golem(s)`、三只铁傀儡是否追人；进任意有村民的副本右键村民 → 只出动作栏「村民拒绝交易」、交易界面不打开
- **实测死亡后余额不归零（D-080，2026-12-17 jar 已部署未实测）**：重启游戏（新 jar 才加载）→ 记下余额 → 故意死一次（主世界或副本到点）→ 重生后看余额还在不在
- **实测难度 1 两本新副本 + 铁傀儡敌对（D-085，2026-12-17 jar 已部署未实测）**：开终端左栏 13 项（难度 1–4 + 9 灾变）；点难度 1 右栏 2 个成员（修道院 / 旅商营地）；进一局修道院看铁傀儡是否主动追人、击杀计数 +1、`提交蜜脾 3` 够不够；旅商营地能否 locate 到、9 箱够不够交铁锭 4
- **实测灾厄营地改难度 2（D-082，2026-12-17 jar 已部署未实测）**：开终端看左栏是否只剩「难度 2/3/4 + 9 个灾变」共 12 行（难度 1 空档不列）、点难度 2 右栏是 7 个成员且含灾厄营地、简介两条「提交 白色羊毛 × 16 / 小麦 × 16」；进一局营地确认帐篷/补给箱实际够不够凑 16+16
- **实测副本终端 UI 新布局（D-077，2026-12-17 jar 已部署未实测）**：进游戏在 GUI 缩放 3/4 下开终端 → 面板完整不裁；左栏 13 项名字是否完整；点选后右栏简介滚动、右下角「开始探索」不动；未选时按钮是灰的、选后变亮
- **实测副本内不能设出生点（D-078，2026-12-17 jar 已部署未实测）**：重启游戏进副本 → 放张床右键 → 聊天栏出「副本内不能设置出生点」、日志 `blocked respawn point in ...`；之后故意死一次，应回主世界出生点、不回副本；关掉重进世界看日志有没有 `cleared stale raid respawn point` / `redirected respawn`（老存档有脏记录时）
- **实测物品提示框回收价（D-075，2026-12-17 jar 已部署未实测）**：重启游戏悬停看提示框末尾有没有「回收 N」那行（铁锭 35、钻石 294、硬币 1）；0 价物品（泥土/木头）不显示；顺手看 EMI 物品列表里会不会一起显示
- **实测装备耐久显示（D-076，2026-12-17 已装、启动加载通过，未进游戏）**：进世界看 Durability Viewer HUD 的位置/字号、会不会跟副本左侧倒计时 HUD 叠；悬停物品看 Durability Tooltip 的耐久数字
- **实测基地不刷怪（D-072，2026-12-17 已改 skyblockbuilder 配置，未进游戏）**：重启游戏、夜里待在基地看有没有怪；顺带试放/拆方块、TNT 是否照常（保护圈只保留 `mobs_spawn` + `mobs_spawn_egg`，半径 4 chunk）；幻翼夜里可能还会来
- **实测阵亡救助可见化（D-073，2026-12-17 已实现、两 jar 已部署，未实测）**：阵亡点立墓碑（2 格内持续右键墓碑 5 秒救起、回 3 心）；商店卖**引魂灯**（D-090：`dungeonmanager:soul_lantern`，3900 余额 照不死图腾价值 2600 × 1.5 定，3D 提灯模型，队友阵亡时灯里的星亮起，手持时前方 3D 箭头指向墓碑，墓碑 10 格内右键星飞向墓碑、落地满血救起、消耗 1 个）→ 进双人局死一次看墓碑找不找得到、箭头对不对、道具救是否满血（D-095 修了「未亮的星整片透明看不见」：`ItemColor` 返回值缺 `0xFF` alpha，jar `62a5a2b3` 已部署、待重启复验）
- **实测禁用下界传送门（D-074，2026-12-17 已实现、jar 已部署，未实测）**：进世界摆黑曜石框点火 → 不出传送门（只见火）；有现成 `nether_portal` 方块的话走进去不传送 + 快捷栏上方「下界传送门已禁用」；日志看 `blocked nether portal at`
- **玩法丰富三条方向已认可（D-070，2026-12-16）**：副本词缀 / 撤离阶段追猎 / 长期目标线，顺序未定（我倾向词缀先）；词缀调参前先跑出 raid-log 样本
- **实测每局副本记录（D-069，jar 已部署未实测）**：开一局（任意 WDA 或灾变）→ 开几个箱子、打几只怪 → 撤离 / 到点 / 战死，看 `<存档>/dungeonmanager/raid-log.jsonl` 有没有一行，核对 `boxes_opened`、`kills`、`players[].in_items/out_items`、`outcome`；顺带看日志 `raid stats appended to ...` 和 `raid stats began for ...`
- **实测难度锁困难（D-067，jar 已部署未实测）**：重启游戏（新 jar 才加载）→ 单人 → 新建世界，确认难度那行选择器只显示「困难」且点不动；建出来后进游戏 `/difficulty` 应显示 hard；顺带看 D-014 的默认空岛还在不在（`GameTabMixin` 没挂上的话两个会一起失效，翻启动日志 `defaultskyblock` Mixin 报错）
- **实测双人同局（D-059，已部署未实测）**：连结石商店买 → 右键对方发请求、对方空手右键确认 → 开一局看两人同进同维度；副本里死一次看是否变 spectator 观战、队友潜行右键读条 3 秒救起；到点/没人救是否真死掉落；全队条件的 HUD 和「已交费放行」
- **灾变 9 个副本调试（D-047，2026-12-15 已入池、jar 已部署）**：逐个 `/dungeon test <id>` 看 locate / bbox / 边界 / 舱体落点；`cursed_pyramid` 是当前 `DEBUG_TARGET`；下界（`burning_arena` / `soul_black_smith`）和末地（`ruined_citadel`）走新的维度地形族，重点看舱体落在哪、boss 战拖多久；调完把限时/难度/条件写进 `RaidSpec.POOL`
2. **实测 Refined Storage（D-054）**：进游戏看 RS 能否正常加载、Grid 开 UI、`requireEnergy = false` 有没有生效
2. **实测商店购买页（D-055 / D-086）**：开终端 → 商店 → 点一行只选中（行变深色 + `>`）→ 数量条 ±1/±16 改数量、合计跟着变 → 按右下角「购买」才扣款发货；不够钱时合计红、购买按钮灰；铁剑/磁盘这类只能选 1 个
2. **定 RS 组件获取途径（用户 2026-12-15 提，未定）**：商店卖组件之外，考虑「科技册/研究」类 mod（候选 Chapters / History Stages / Researchd …，见 open-questions）
- 副本终端 UI（D-045 / D-061，2026-12-17 改 D-077 / D-082 / D-085）：左栏 WDA 难度 1–4（空档由 `RaidTier.active()` 滤掉，D-082；现难度 1 = 修道院 + 旅商营地，D-085）+ 灾变 9 个逐个并列（共 13 项），右栏点选显示简介（可滚）、右下角固定「开始探索」（没选不亮、不随滚动）；面板缩到 272×236（原 300×316，逻辑屏最小 320×240 会顶出）；`RaidTier` 成员取 `RaidSpec.POOL` 同难度（现数 2/7/12/12，池 42 条）；dungeon-manager jar md5 `0f204b2f` 已部署，未进游戏看界面；右栏名字下面现在显示副本故事（D-100，2026-12-17：`pool.json` 的 `story` 字段，灾变 9 条有、WDA 留空）；内容按 D-102 改用 Theory Crafters 视频解读的故事线（赛特与项链 / 国王的诅咒 / 斯库拉养伤 / 渊灵召利维坦等）；D-103 又改成九种残文体（碑文/牢规/口述/刻文/值班牌等），43–63 字；D-104 照 MC 百科中文条目口吻 + 去 AI 腔清单重写（结构布局 + 一句来历，71–89 字）；D-105 按「文艺」重写成画面 + 留白（80–109 字）；D-106 按用户挑的西幻翻译腔重写（92–129 字）；D-107/108 微调病句；D-109 改请 Kimi（dashscope kimi-k3.1-pro）重写（135–160 字）
2. **逐个精调副本（D-036，用户要求）**：数据底座已出（`raid-pool-tuning.md` + `facts.md`「WDA 每个结构的箱子与产出」），13 个结构逐个 review；三个零战利品结构（`wishing_well` / `coliseum` / `illager_castle`）建议直接踢出池子
   - ✅ 单副本调试入口已实现（2026-12-14）：`RaidSpec`（每副本 id / 限时 / 边界余量，`POOL` 里 12 个结构）+ 命令 `/dungeon test <结构> [秒] [边界余量]`，不随机、不走三档；`RaidClock` 改成每维度独立时长，`RaidPlacement.placeAt` 收 borderMargin 参数。jar 已拷入模板实例（md5 一致）
   - 下一步：逐个进游戏看内容 → 用户反馈 → 把参数写进 `RaidSpec.POOL`
   - ✅ 已调完 3 个（2026-12-14，难度都是 3/10）：`illager_corsair`（10 分钟、掠夺者 10 + 火药 25）、`undead_pirate_ship`（10 分钟、骷髅 15 + 火药 20 + 铁 5 + 末影之眼 2，眼那条我提了异议待验）、`bandit_village`（20 分钟、疣猪兽 15 + 铁 16 + 金 8，**时间锁黄昏夜袭**）；第 4 个起调中（2026-12-14）：`shiraz_palace`（中档、122 箱单箱 33 件、13 个笼，全池最肥）——参数用户定：**限时 45 分钟**、难度 **4**、不锁时间、击杀尸壳 30 + 提交钻石 12 + 携带喷溅药水 2，已写进 `RaidSpec.POOL` 并部署 jar（md5 `a6e8d1e8`），`DEBUG_TARGET` 指到它；游戏内试玩中
   - 第 5 个已定（2026-12-14 用户）：`illager_campsite`（中档 174×159、9 箱、0 刷怪笼，纯搜局）——30 分钟 / **难度 1** / 不锁时间 / 携带铁锭 4（弩、铁剑两条都不要了），jar 已部署（md5 `1c9637b1`）；合并 illager_fort 一事**挂起**（用户：先不合并）。**后改（D-082，2026-12-17）**：难度 1 → 2，条件换 提交羊毛×16 + 提交小麦×16
   - 第 6 个已定（2026-12-14 用户）：`bandit_towers`（大档 167×183、93 箱单箱 41.6 件、7 笼骷髅6/卫道士1 + 烟花机关笼）——**限时 50 分钟**（池里最长）/ 不锁时间 / **难度 4** / 击杀骷髅 30 + 提交铁锭 30 + 提交金锭 20（不设携带），jar 已部署（md5 `27e4c589`）
   - 第 7 个已定（2026-12-14 用户）：`thornborn_towers`（大档 165×187、25 箱单箱 22.6 件、7 笼骷髅5/幻翼/女巫）——**限时 45 分钟** / 不锁时间 / **难度 3** / 击杀骷髅 30 + 提交绿宝石 12 + 提交铁锭 20（经验瓶条件取消，留作稀有掉落），jar 已部署（md5 `14b1020e`）
   - 第 8 个已定（2026-12-14 用户）：`foundry`（大档 192×187、13 箱单箱 18.6 件、8 笼 6 种）——**限时 35 分钟** / 不锁时间 / **难度 4** / 击杀岩浆怪 40 + 提交金矿 64 + 提交钻石 16 + 携带下界合金碎片 2，jar 已部署（md5 `14b1020e`），`DEBUG_TARGET` 指到它
   - 第 9 个已定（2026-12-14 用户）：`mining_complex`（大档 215×209、191 箱单箱 5.9 件、7 笼骷髅6/卫道士1）——**限时 60 分钟** / 不锁时间 / **难度 3** / 击杀骷髅 20 + 携带钻石 4，jar 已部署（md5 `49885a72`）
   - 第 10 个已定（2026-12-14 用户）：`plague_asylum`（大档 224×220、26 箱单箱 27.8 件、5 笼 + 唤魔者尖牙机关）——**限时 40 分钟** / 不锁时间 / **难度 3** / 击杀尸壳 25 + 提交铁锭 64 + 提交钻石 5 + 携带药水 2，jar 已部署（md5 `5f04b6b0`）
   - 第 11 个已定（2026-12-14 用户）：`mechanical_nest`（大档 228×227、90 箱单箱 28.9 件、5 笼 + 药水机关 6）——**限时 70 分钟**（池里最长）/ 不锁时间 / **难度 4** / 击杀骷髅 30 + 提交钻石 8 + 携带金苹果 4，jar 已部署（md5 `54953c42`）
   - 第 12 个已定（2026-12-14 用户）：`keep_kayra`（创世神殿，中档 163×163、84 箱单箱 30.2 件、9 笼骷髅7/凋灵骷髅1/史莱姆1）——**限时 70 分钟** / 不锁时间 / **难度 4** / 击杀骷髅 30 + 提交金锭 64 + 提交钻石 16 + 携带经验瓶 4，jar 已部署（md5 `a6a72047`）
   - 第 13 个已定（2026-12-14 用户）：`kisegi_sanctuary`（奇迹圣所，中档 125×125、138 箱单箱 11.5 件、12 个试炼刷怪笼 骷髅5/凋灵骷髅4/蜘蛛2/洞穴蜘蛛1）——**限时 60 分钟** / 不锁时间 / **难度 4** / 击杀骷髅 20 + 提交金锭 16 + 提交绿宝石 8 + 携带经验瓶 4，jar 已部署（md5 `dc71ebc9`）
   - 第 14 个已定（2026-12-14 用户）：`illager_fort`（灾厄要塞，46 箱单箱 18.6 件、4 洞穴蜘蛛笼 + 4 静态掠夺者系）——**限时 40 分钟** / 不锁时间 / **难度 4** / 击杀洞穴蜘蛛 30 + 提交铁锭 24 + 提交绿宝石 8 + 携带经验瓶 4，jar 已部署（md5 `8dc9dc00`）
   - 第 15 个已定（2026-12-14 用户）：`bathhouse`（祸水澡堂，小档 31×31、91 箱单箱 13.2 件、2 敌对笼 尸壳1/骷髅1 + 青蛙笼1）——**限时 35 分钟** / 不锁时间 / **难度 4** / 击杀尸壳 25 + 提交铁锭 16 + 提交金锭 8 + 携带药水 2，jar 已部署（md5 `c5eddb1c`）
   - 第 16 个已定（2026-12-14 用户）：`coliseum`（斗兽场，小档 32×32×32、0 箱、1 幻翼笼刷「骑幻翼的带甲角斗士骷髅」）——**限时 15 分钟** / 不锁时间 / **难度 3** / 击杀幻翼 2 + 击杀骷髅 1，jar 已部署（md5 `823ee541`）
   - 第 17 个 `aviary`（幻梦塔楼）**已撤回（2026-12-15）**：末地专属群系（end_midlands/end_highlands），主世界群系副本维度 locate 不到，已从 `RaidSpec.POOL` 撤回
   - 第 17 个（改）`greenwood_pub`（绿荫酒吧）已定（2026-12-15 用户）：模板最大 31×48×31、60 箱单箱 8.2 件（54 个木桶）、2 笼 骷髅1/僵尸1——**限时 23 分钟** / 不锁时间 / **难度 3** / 击杀骷髅 20 + 击杀僵尸 20 + 提交铁锭 32 + 提交金锭 16 + 携带药水 4，jar 已部署（md5 `92759d14`）
   - 第 18 个 `illager_windmill`（灾厄磨坊）已定（2026-12-15 用户）：模板最大 48×32×34、14 箱单箱 32 件、无刷怪笼（静态 僵尸村民10/掠夺者2/卫道士1/女巫1，僵尸村民不悬赏）——**限时 20 分钟** / 不锁时间 / **难度 2** / 击杀掠夺者 2 + 提交铁锭 24 + 提交绿宝石 16 + 携带金粒 16，jar 已部署（md5 `078c5622`）
   - 第 19 个 `infested_temple`（蚀败之楼）已定（2026-12-15 用户）：模板最大 101×181×101、12 箱单箱 11.0 件、5 个试炼笼（洞穴蜘蛛/蜘蛛/骷髅/凋灵骷髅）+ 3 vault——**限时 60 分钟** / 不锁时间 / **难度 4** / 击杀洞穴蜘蛛 8 + 击杀骷髅 4 + 提交绿宝石 12 + 提交金锭 8 + 携带金胡萝卜 4，jar 已部署（md5 `e78d9c8c`）
   - 第 20 个 `scorched_mines`（焦黑矿井）已定（2026-12-15 用户）：模板最大 25×26×25、23 箱单箱 6.2 件、3 笼（凋灵骷髅1/骷髅1/尸壳1）——**限时 45 分钟** / 不锁时间 / **难度 3** / 击杀尸壳 30 + 提交金锭 24 + 提交钻石 8 + 携带金苹果 2，jar 已部署（md5 `421c8061`）
   - 第 21 个 `mushroom_mines`（蘑菇矿山）已定（2026-12-15 用户）：模板最大 32×32×32、44 箱单箱 13.0 件、无刷怪笼（静态 骷髅1/僵尸2）——**限时 30 分钟** / 不锁时间 / **难度 3** / 击杀僵尸 2 + 提交铁锭 48 + 提交金锭 12 + 携带钻石 2，jar 已部署（md5 `d648bc8a`）
   - 第 22 个 `mushroom_house`（蘑菇小屋）已定（2026-12-15 用户）：模板最大 31×31×31、20 箱（18 有表）单箱 11.1 件、3 笼 猪灵蛮兵2/猪灵1——**限时 10 分钟** / 不锁时间 / **难度 2** / 击杀猪灵蛮兵 5 + 提交铁锭 8 + 提交青金石 6 + 携带末影珍珠 1（条件砍到 1/4），jar 已部署（md5 `631ff871`）
   - 第 23–31 个已定（2026-12-15 用户一次给完，jar md5 `3e368dbb`）：`abandoned_temple` 14 分钟/难度3（击杀幻术师1+骷髅2、提交铁锭10+钻石3）、`fishing_hut` 5 分钟/难度2/**固定夜晚**（提交生鳕鱼5）、`heavenly_challenger` 20 分钟/难度4/**固定夜晚**（携带下界合金碎片1）、`heavenly_conqueror` 20 分钟/难度4/**固定夜晚**（击杀凋灵骷髅20）、`heavenly_rider` 18 分钟/难度4/**固定夜晚**（提交金锭16+钻石4）、`illager_galley` 10 分钟/难度2（提交火药8）、`jungle_tree_house` 15 分钟/难度2（提交恼鬼盔甲纹饰锻造模板1）、`mushroom_village` 20 分钟/难度3（提交金锭10）、`small_blimp` 15 分钟/难度2（提交红石10）
   - 不进池（2026-12-15 用户定）：`ceryneian_hind`（当场景，后续考虑加 boss）、`lighthouse`（后续当布景）、`merchant_campsite`（小村庄）、`typhon`（水下骨架）、`giant_mushroom`（进去没找到刷点，先放着）
   - `monastery`（修道院）2026-12-14 用户定：**先留着，不加入匹配池**（已从 `RaidSpec.POOL` 移出，结构还在 jar 里）
   - `illager_castle`（灾厄城堡）2026-12-14 用户定**不要了**（没有 worldgen structure json，刷不出来）
   - WDA 2.1.68 的 40 个注册结构现在过完了：**31 个进池**；`monastery` 留着不进池；`aviary`（末地专属）、`mining_system`（biome tag 空）、`wishing_well`（0 箱）、`ceryneian_hind`、`lighthouse`、`merchant_campsite`、`typhon`、`giant_mushroom` 不收；`illager_castle`、`greenwood_towers`、`illager_hall`、`mushroom_village_old` 没有 `worldgen/structure/*.json`，刷不出来
2. **撤离交货条件落地**（D-036）：三级条件（特色凭证 / 保底件数 / 兜底价值）+ 撤离仓 UI 装货环节，参数等上面 review 完再写进代码
3. **维度生命周期的收尾**（D-019/D-021 已跑通主体）：
   - ✅ 限时 + 无人回收已实现并实测（D-026）：`RaidClock` + `RaidTimeoutHandler`，到点处死、空维度 3 秒回收
   - 不落盘补全：`entities/*.mca`、`poi/*.mca` 还在写（约 336K/局），拦 `PersistentEntitySectionManager` / `PoiManager` 的保存
   - 上限 5 的「删最旧」实际触发一次
   - 副本出生点从 y=120 高空改成合理落点（目前是测试用固定点）
2. **第一个 WDA 基础副本落地**（D-025）：挑一个内部有纵深（分得出浅区/深区）、水平外接尺寸塞得进 512 直径的结构；config 关掉其余结构的 `Generates`、目标结构 `Spacing` 调到大于维度直径（默认 25 chunks，32 chunks 直径的维度可能出两个）；群系 tag 只留维度里那个群系；第一版用 `raid_remote` 撤离，不做飞船
3. **实测三项**（决定设计成不成立）：
   - 维度直径 512 格里，灾变建筑会不会被边界截断
   - 同维度会不会生成第二个灾变建筑
   - 单个灾变建筑半小时能不能打完
2. 解决「撤离飞船怎么稳定生成在建筑附近」（原生 worldgen 没有结构依赖）
3. 解决「一次性维度的地形」（灾变结构在沙漠群系生成，维度要能出沙漠；原「空岛复制源」说法已作废——Brecher's 是运行时 worldgen + 新种子，不是复制存档，见 facts）
4. 解决「出生点=撤离点 = 免费出口」（飞船要启动条件；主世界的传送面板也挂同类条件，联动定）
5. 定「整合包是单机存档还是服务器」——两条线的空岛/维度实现完全不同（见 open-questions）

## 关联文档

- 阶段方案与背景调研：`E:\HermesWorkspace\qq-agent\PLAN.md`（含通道/人格/知识库设计）
- 硬数据：`facts.md` ｜ 决策：`decisions.md` ｜ 待验证：`open-questions.md`
- **补装前置 mod + 村庄袭击修复（D-117，2026-12-17）**：本机实例 mods 37→47（CTOV 3.6.4 / Epic Knights 10.17 + Architectury 13.0.12 / Better Combat 2.4.0 + Cloth Config 15.0.166 + player-animation-lib 2.0.4 / Drawn Magic 1.1.0 + Unified Mana 0.18.2 / 本地编 killpop 1.0.0 与 glyphcastmana 1.0.0）；`RaidAssault.start` 改用结构中心 `arm` 的 BlockPos 触发原版袭击（撤离舱离村 ~96 格时原版秒结束的 bug）；`dungeon-manager` md5 `4c458038…` 已部署，实测 village_plains 袭击 35s 未结束、军械商 9 offers、村民穿 EpicGear
