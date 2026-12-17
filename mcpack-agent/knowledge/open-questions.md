# 待验证 / 待定

> 有结论后：删掉这里，把结论写进 `facts.md`（如果是事实）或 `decisions.md`（如果是决定）。

## 必须实测（决定设计成不成立）

- [ ] **维度直径 512 格里，灾变建筑会不会被边界截断？** 需要量被诅咒的金字塔的水平外接尺寸，再留缓冲。怎么验：1.21.1 超平坦虚空世界 + 灾变 + 世界边界 256 半径，观察生成是否完整。
- [ ] **同维度会不会生成第二个灾变建筑？** spacing 80 chunks 的放置参数在小维度里的实际表现未验证。
- [ ] **单个灾变建筑半小时能不能打完？** 决定入场券定价和时长档位。要按装备等级分档测。

## 技术待解

- [ ] **Brecher's 只能在服务器重启时轮换维度**，没有手动轮换命令。那"每次进入都是新地形 / 离开即销毁"要改成什么？**当前首选候选（用户 2026-12-13 提 + 我判断成立）：每次进副本 = 运行时 `createDimension` 新维度（唯一递增 key 如 `mcpack:run_1`），旧的**不实时删**，退出游戏/启动时统一清理。关键约束：必须挂 `PREVENT_DISK_SAVES`（不落盘）防体积失控，不然 30 局就是 30 份 512×512 地形；不落盘下"删"几乎不用做——退出内存自然释放，下次启动扫残留目录清掉；容量上限 **5**（D-016，超了删最旧，反正旧维度没人；删除仍统一放退出/启动时做）；单机成立，服务器上"关游戏"=重启、玩家触发不了要另想。判断依据：不会炸——注册表插条目 Brecher's 已趟过路、维度惰性不加载不占内存、空维度 tick 开销小，真正的风险是磁盘（不落盘已堵）、常驻区块（没玩家自卸）、无限增长（上限解决）。** 其它候选：改成"每天/每次重启刷新一轮"（所有队伍共享同一轮）、自己写命令触发维度重置（要 Java 模组，做不了）、换 mod。未定。**子问题：没玩家时 chunk 卸载会不会把方块状态真抹掉（开"不落盘"配置后进一次、破坏几块、退出再进，看是不是原样）；同一种子重进的布局是否完全一致。**

- [ ] **撤离飞船怎么稳定生成在建筑不远处？** 原生 worldgen 没有"结构 A 依赖结构 B"的机制。候选：StructureSpawn 的 `worldspawn` 放置类型、把飞船接进灾变结构的 jigsaw、或用 locate + place 脚本。三选一未定。
- [ ] **一次性维度的地形**：灾变的被诅咒金字塔只在沙漠群系生成，维度要能出沙漠。Brecher's 是运行时 worldgen + 新种子（不是复制存档，「空岛复制源」说法作废），沙漠怎么进维度（level_stem/维度配置 or Brecher's 参数）未定。子问题：每种 boss 一个模板维度，还是一个通用模板 + 群系控制？
- [ ] **出生点=撤离点 = 免费出口**。飞船要不要启动条件（缴材料/点亮信标/站满 60 秒）？未定。
- [ ] **禁掉结构后地形还在**（洞穴、矿脉），玩家可能去挖矿而不打 boss。要不要限制矿？未定。**与计价强耦合**：如果采用「锚点 + 配方累计推导」的计价（见上一条 + `facts.md`「LootRun 计价实现」），矿石是按锚点直接定价的，挖矿搬砖就成了最省力的收入来源，会压过打 boss 的收益。可选处置：压矿石锚点价、卖价按锚点的固定折扣（LootRun 那套是买价倍率）、或维度里直接禁矿。未定。
- [ ] **冰火传说用社区版 CE 还是非官方移植版？** 稳定性未知。
- [ ] **整合包发「单机存档」还是「服务器 + 客户端」？** 直接影响主世界空岛怎么实现。单机：现在的 `defaultskyblock` 客户端 mod 已够（建世界默认空岛，D-014）。服务器：建世界屏根本不出现，主世界空岛得靠服务端 level.dat 的 world preset（Skyblock Builder 的 `skyblockbuilder:skyblock`）或固定存档，客户端 mod 管不到。**连带**：Brecher's 的维度轮换也是服务端行为，选单机路线的话「离开即销毁 / 新地形」要重新设计。未定。
- [x] ~~**Skyblock Builder 布局 / 空岛类型是否出现**~~ → 已实测（2026-12-13）：SkyblockBuilder-21.1.39 + LibX-1.21.1-6.0.15 装进模板实例后，建世界屏世界类型共 6 项含「空岛」，默认选中空岛（`defaultskyblock` 生效），进去是虚空出生岛；schematic 自定义已按 D-012 砍掉。**剩下未验**：Skyblock Builder 与 Brecher's / 灾变是否冲突（维度轮换时 Skyblock 类型的主世界重生成会怎样）。

## 设计待定

- [ ] **界面文案要不要按外部规范统一（去 AI 味）**（用户 2026-12-14 提）。候选口径见 `facts.md`「界面文案规范」。现在 `dungeon-manager` 的 `zh_cn.json` 里已能指出三处：① `gui.dungeonmanager.border_near`「前面就是副本边界，再往外走会被挡住」——D-033 已把边界改成软边界（不挡人、越界扣血 1→20/s 封顶），这句内容跟实现对不上，而且代码里已经没有任何地方引用它（死文案）；② `preparing`「飞船准备中」和 `preparing_assembly`「正在装配撤离舱…」在说同一件事；③ 三档 hint 是同一句式套三遍（「体量小、跑得快，剩下的时间够你多贪一趟」/「走完全程吃掉一半时间…」/「半小时打不完是常态…」），排比本身就是 AI 味的来源。未定：要不要写一份项目自己的文案规则进知识库，以及现有文案要不要按它过一遍。

- [ ] **副本维度要不要用地形放大 mod 做雄伟地形？** 用户 2026-12-14 明确不喜欢「把地形压平」，想装地形生成 mod 让部分副本更雄伟。冲突点：WDA 结构的地形门槛（地表无流体 + 部分结构 `landHeight < 75`）在雄伟地形上命中率更低，200+ 格宽的大建筑也难找到平台、容易骑在山脊或悬空；地形一放大，locate 的耗时会和「必出」的把握一起变差。候选：Tectonic（1850 万下载、**MIT**、垂直放得最狠）、Terralith（2570 万、Stardust Labs 许可）、Continents（142 万、同许可），三个都支持 1.21.1 且有 datapack 形态（见 `facts.md`「地形放大 mod」）。**2026-12-15 查清**：Tectonic 1.21.1 有 datapack（3.0.25）和 neoforge mod，两者都是**覆盖 `minecraft:overworld` 的 noise settings + 20 个原版 density_function**，不是新增一套——装上就是全局改，所有引用 `minecraft:overworld` 噪声设置的维度一起变（主世界是空岛不碍事，但「部分副本雄伟、部分常规」不能靠直接装实现）。备选路线：① 原版 jar 自带独立的 `minecraft:amplified` noise settings（放大化），零新依赖；② 把 Tectonic 的数据抄进自己命名空间按副本挂（MIT 可抄，要连它的 density_function 一起搬）。**唯一入口**：`RaidDimensionFactory.createInternal` 里 `noiseSettings.getHolderOrThrow(NoiseGeneratorSettings.OVERWORLD)`，换成按 `RaidSpec` 字段选 holder 即可按副本切档。待定：哪些副本用雄伟档、用哪一档。

- [ ] **到点/读条期间的「世界崩塌」效果做成什么**（用户 2026-12-14：嫌「收缩 worldborder + 音效 + 红字」不够震撼，否了；我给了四个候选，用户选了③方块侵蚀，评价「勉勉强强」，并要求补审美）。
  **设计方向（2026-12-14 重做，不是功能清单，是有节奏的序列）**：核心是「减法 + 被抽走」，不是爆炸。参考实测：Wither Storm 的震撼来自方块被从地里**抽出来、上浮、吞掉**（tractor beam），不是炸碎——「被摧毁」和「被抹掉」是两种恐惧。分层：① 剩 60 秒先做声音减法（雷暴/风声撤掉，只留低频嗡鸣 + `entity.warden.heartbeat` 加速），这条最便宜也最有效；② 地面从**玩家背后**开始消失，回头看已经没了——不给他看崩塌本身；③ 方块不碎，改成方块粒子（带 blockstate 的 `minecraft:block` 粒子）往上升成灰柱，不用实体，性能可控；④ 视野边缘持续生成 `ash`/`white_ash` 粒子雾往内压，玩家永远看不到世界尽头，只看到脚下的地变少；⑤ 撤离仓是唯一还稳的东西（强光 + 光柱），视线和脚步都被它吸过去；⑥ 收尾全黑 + 一声长失真（`block.respawn_anchor.deplete` 类）。
  **成本诚实账**：动态天空和雾要客户端渲染（dimension type 是静态的，改天要靠 mixin/客户端代码），几行服务端包做不到；方块侵蚀必须限半径（约 64 格）和每 tick 处理量，否则光照+区块更新拖死服务器；粒子量要实测。


- [ ] **副本池第一个 WDA 结构选哪个？** 标准：内部有纵深（分得出浅区/深区）、自带敌人密度够、水平外接尺寸塞得进 512 直径维度。**2.1.68 实测 bbox**：`mechanical_nest` 228×227、`plague_asylum` 224×220、`mining_complex` 215×209、`foundry` 192×187、`thornborn_towers` 165×187、`bandit_towers` 167×183、`shiraz_palace` 144×144、`bandit_village` 103×133、`monastery` 54×84、`wishing_well` 16×16（完整表见 `facts.md`「实测」）。512 直径装得下最宽的 228，尺寸这关不挡人；真正要挑的是内部纵深和敌人密度，得实走一遍。
- [ ] **WDA 结构怎么保证一维度只有一个？** **首选候选（用户 2026-12-13 提）：让边界跟着结构走**——维度按正常密度生成，`findNearestMapStructure` 拿到结构坐标，再把边界中心和出生点套到结构上。**2026-12-14 已实测大半**：① 世界边界**按维度独立**（`overworld.getWorldBorder() != raid.getWorldBorder()`），raid 设 center (16.5,848.5)/size 512 后主世界边界仍是 6.0e7 → **不需要 DimWorldBorder**；② 自建副本维度里 37/40 找得到；③ 结构 bbox 能读，`fullyInsideBorder=true`。**两个新坑**：locate 单结构要 **0.6–13.7 秒**（`coliseum` 9.3 s、`monastery` 半径 3 要 13.7 s、近处 0–70 ms），不能在服务端 tick 同步跑，得异步或进维度前预扫；512 框里混着**原版结构**（实测 `mineshaft`×7、`trial_chambers`×2、`village_plains`×1、`ruined_portal`×1、`trail_ruins`×1），得先把原版结构在副本维度里禁掉。待定：locate 返回 null 的兜底、边界断面长什么样（要截图）、要不要用 datapack 覆盖 structure_set 把目标结构密度调高让最近的离原点更近。**locate 延迟的处置（用户 2026-12-14 提，两版）**：不能「先传送再勘测」——传送目标就是还没算出来的结构坐标，先送进维度只能落在原点，等于白生成一片地再挪走。版一（卡屏）：点按钮 → 客户端盖自制加载屏 → 服务端分片 locate → 一次传送到结构旁，收尾交给原版「下载地形」屏。版二（用户后来改的，更优）：**不卡屏，玩家在基地自由移动，屏幕显示「搜寻副本中」**，而且再往前推一步——打开副本 UI（甚至进世界）就开始后台分片预扫，点「开始探索」时直接进。要定死的边界：预扫绑在请求上不是绑在玩家上（玩家中途下线/死亡/再点一次/多人排队都要有归属），扫不到时的兜底（扩大半径重扫 or 换种子重建维度），以及等待必须给可预期时长（进度条或秒数）。**2026-12-14 用户细化版二**：不是静态「搜寻中」，而是一段可行动的等待——界面显示「飞船准备中」，玩家在基地自由走动，准备完成后提示「还剩 5 秒」倒计时，归零才传送；进本后短暂报幕「副本名-结构名」。连带三件事要定/要改：① 真自由行动的前提是 locate 分片或提前预扫（`RaidPlacement.place` 现在是同步一把梭，单机主线程卡住玩家就定格，1–13 秒）；② `RaidTimeoutHandler` 会把「已建好但没人」的维度当空维度 3 秒回收，准备期必须登记成保留中，否则倒计时结束传过去是个不存在的维度；③ `RaidClock.begin` 在 `RaidDimensionFactory` 建维度时就跑，准备期白烧限时，得改成玩家真进来才起跑。未定：准备期能不能反悔、准备期长度。**2026-12-14 已定**：不能反悔（关终端/走开都不影响，照传）；空维度不做定时回收（坑②作废），统一在下次 `create` 开头清扫；剩「locate 要不要分片」未定（准备期死亡=作废这一局已定，见 D-035），见 `decisions.md` D-035。
  旧候选（已降级）：config 关掉其余结构 `Generates` + 目标结构 `Spacing` 调到大于维度直径（默认 25 chunks，512 直径 = 32 chunks 会出两个）+ 群系 tag 只留一个群系；问题是仍不保证出、也管不了「出在维度边缘被边界切」。
- [x] ~~**空岛开局的「活路」怎么给？**~~ → 已定（2026-12-15，D-058）：基地模板直接给起始箱子（木剑 ×1、面包 ×8、火把 ×16）+ 副本终端 + 商店终端，不放树；木头来源靠副本/商店（待补齐）。
- [ ] **要不要锁死玩家换世界类型的入口？** 现在玩家能把「推荐」点成普通/超平坦（`allowPaletteSelection` 只控调色板）。要锁死得再做 mixin 把世界类型按钮禁掉。未定。
- [ ] 入场券用什么货币（物品？经验？专用代币？）
- [ ] **物资计价系统做成什么形态**：现成商店 mod（AVECOINS / Tycoon Shop / Pomelo's）当买卖台，还是 dungeonmanager 里内置「撤离时结算总价」（只算收益，不开商店界面）。连带的未定：价格表来源（逐物品手填 / 按 tag 批量 / 从配方递归推导）、耐久与附魔要不要折价、堆叠是否线性计价。**保险机制已定不做（D-023），到点死亡即全损。** 事实见 `facts.md`「物资计价 / 经济」。**参考实现已解剖**：LootRun 是「手填基础材料锚点 + 按配方递归推导 + 结果缓存成 JSON」，细节见 `facts.md`「LootRun 计价实现」，源代码存档在 `mcpack-dev/lootrun-reference/`。它只有 1.20.1 Forge，算法可抄、mod 不可用。
- [x] ~~带出物资的销毁判定和保险机制~~ → 2026-12-17 用户要「类似保险的道具、能送一组物品出副本」→ D-098 保险匣（一组提前送出、回主世界到手；背包/容器不收），已实现未实测；**其余情况仍是零保险全损（D-023）**
- [ ] **经济体系待定项（2026-12-15 起，D-043 口径下）**：① 实物硬币面额几档、1 币兑多少余额（已定在商店方块里兑换，比例未定）；② 死亡掉不掉硬币/余额，撤离结算要不要把余额算进去；③ 商店页卖什么、卖价口径（用户：以后再说）；④ 入场缴费用什么（货币/物品/经验，与上面「入场券」那条合并考虑）；⑤ 硬币进副本箱子的概率与数量档位（低概率少量 / 极低概率大额）。
- [ ] 恐怖副本（"怪物无敌"）是否做独立维度
- [ ] 第一个做的 boss 是哪个（建议从低阶开始）
- [ ] **RS 组件（存储元件 / 处理器等）怎么获取？**（2026-12-15 用户提）除了商店卖组件之外，设想走「科技册 / 研究」路线：副本掉科技册类物品 → 解锁 RS 组件配方。候选 mod（1.21.1 NeoForge，Modrinth 查过）：**Chapters**（MIT，1.6，2026-11-22，1,797 dl；stage 锁配方/物品/流体/维度，stage 用 `/chapters`、KubeJS、FTB Quests 或 datapack 给；「科技册」加 stage 要写一点 KubeJS）｜**History Stages**（6.3.0-1.21.1，2026-12-12，7,521 dl，自定义许可 + 必需依赖 Lootr；游戏内编辑器，锁物品/配方/结构/群系/生物/战利品，研究台/进度/任务解锁）｜**Researchd**（1.2.5，2026-08-19，1,364 dl，Porting Dead Mods 那套许可，依赖 Porting Dead Libs；Factorio 式研究，KubeJS/datapack 定义 research + research pack 物品，效果有 `unlockRecipe`）｜**Research Station**（ARR，1.0.6，2025-03-14，270,670 dl，依赖 ARLib ARR；研究 JSON 在 config，只解锁它自己工程台的配方，管不到 RS 原配方）｜**Research Tree**（Apache-2.0，1.21.1-0.0.2，2026-03-25，153 dl，早期开发）。选哪个 / 做不做未定。**2026-12-15 用户补口径（D-052）**：搜打撤不做工厂/复杂合成 → RS 组件直接掉成品或商店买，科技册只做解锁/收集、不挂配方链；研究解锁配方的 mod 大概率不需要。

- [ ] **数值体系要不要建起来（2026-12-16 调研，见 `numeric-design.md`）**：现状 = 数据齐（pool.json 40 / prices.json 948 / wda_loot 每箱期望）但缺统一算式：难度 2/3/4 的收益不可横向比、条件达成率只算期望不算分布、战力线没有表。候选三件（可单做）：① 体验目标清单（数字要用户定）；② `mcpack-dev/balance/calc.py` 算账脚本（我倾向先做这个）；③ 机制条目模板。未定。
- [ ] **阵亡救助可见化：已按 D-073 实现（墓碑 + 复活图腾 3D 箭头），待实测**：墓碑模型/光照是否一眼看得见、3D 箭头的大小与方向对不对、空手右键 3 秒读条与图腾满血救是否走通 → 2026-12-17 改成「2 格内持续右键墓碑 5 秒救起」+「手持图腾墓碑 10 格内右键一下满血救起」，两路都要实测、3900 的价合不合适（照不死图腾定）、要不要在墓碑上加名字浮字。未进游戏实测。

- [ ] **城市副本（七日杀式）做不做，怎么做？**（2026-12-15 用户提「难道不能有一个庞大的世界吗？难道不能有七日杀副本吗？」）现在副本是「小维度 + 世界边界 512 + locate 一个结构 + 结构白名单（D-016/030/032）」的形态；若做城市副本：新开一种「城市副本」形态（不 locate、不锁结构、边界放大到 1024–2048、出生点=撤离舱、限时/撤离/不落盘照旧），世界生成用 Lost Cities（MIT；biome modifier 给 `#minecraft:is_overworld` 群系加 `lostcities:lostcities` 特征，按维度读 `DIMENSION_PROFILES` profile——见 facts「Lost Cities 8.4.9 生成机制」）。代价：维度工厂要加不走 locate 的分支、边界/限时要调、城市生成重（要实测单机性能）、箱子 loot 要不要注经济另说、7DTD 式尸潮目前没有刷怪波支持。未定。

- [x] ~~**副本里睡觉改了出生点会不会出事**~~ → 已定并实现（2026-12-17，D-078）：副本内设出生点一律不算数（`ServerEvents` 拦 `PlayerSetSpawnEvent` + 登录清脏记录 + `PlayerRespawnPositionEvent` 兜底改回主世界），jar 已部署未进游戏实测。
- [ ] **中世纪武器 mod 选型（2026-12-17 用户提「有没有中世纪武器 mod 来加入」，刚装完 Better Combat，待选）**：1.21.1 NeoForge 有构建且带 `weapon_attributes`（Better Combat 专用）的候选三个——
  - **Simply Swords 1.70.2-1.21.1**（Modrinth `simply-swords`，1.70.2，2026-08-27，10,687,582 dl，自定义许可；jar 16,282,660 字节，sha1 `05b074ff…`，454 个 weapon_attributes、863 个物品中文名、14 种武器类型，另有「只能从箱子开出的稀有武器」loot 注入）。必选前置 3 个：Architectury API（LGPL-3.0）、Fzzy Config（TDL-M）、Simply Tooltips（TDL）；Better Combat 是 optional。代价：16MB + 3 个前置、箱子 loot 注入要跟我们的箱子表/价目表另接。
  - **Basic Weapons 2.1.5+1.21.1**（`basicweapons`，GPL-3.0，2026-10-01，498,505 dl；jar 223,105 字节，零依赖，49 个 weapon_attributes，zh_cn 72 条/54 个物品，6 种武器 × 木石铁金钻下界合金 6 档：匕首/锤/棒/长戟/刺矛/棍）。最轻。
  - **Epic Knights 10.17**（`epic-knights-shields-armor-and-weapons`，ARR，2026-10-18，1.79M dl；jar 2,818,926 字节，229 个 weapon_attributes，zh_cn 845 条；历史风武器 + 盔甲 + 盾 + 3D 头盔，自带钢材料）。前置 Architectury API + Cloth Config（Cloth Config 已随 Better Combat 装）。带盔甲会牵动难度/定价。
  - 排除：**MedievalWeapons**（Globox1997，197 万 dl，MIT）NeoForge 支持从 mc 26.3 起，1.21.1 只有 Fabric 构建（Modrinth 版本接口查）；Epic Fight 类改同一套近战机制的同样排除（跟 Better Combat 冲突，项目页自述）。
  - 候选 jar 在 `mcpack-dev/combat-staging/candidates/`，未部署。待用户选。
  - **Epic Knights「怪物穿装备」按副本白名单（2026-12-17 已实现初版，见 D-108）**：`pool.json` `epicGear` 开关 + `epic_gear.json` 清单。**WDA 条目一律不动（用户 2026-12-17 定）**，第一版 6 条 WDA 白名单已撤 → 现为空，等非 WDA 中世纪副本入池再挂。待定：白名单名单、chance 0.5 合不合适、钢件掉落率要不要调。
  - **非 WDA 的中世纪结构 mod 选型（2026-12-17 用户：「找找别的。或者说参考现有的成品整合包」）**：参考成品包——Antique Runes: Medieval RPG（1.21.1，250+ mods）用的结构层 = Dungeons and Taverns、Repurposed Structures、Moog's 系列、Tidal Towns、Towns and Towers、YUNG's 系列；Medieval MC [NEOFORGE] MMC5 = WDA + Luki's Grand Capitals；ElderGuard = YUNG's 全家 + Tectonic + Medieval Buildings + Better Combat。候选（Modrinth 2026-12-17 查，1.21.1 neoforge 构建、有 worldgen/structure json）：**Dungeons and Taverns v4.4.4**（ARR，22.76M dl，24.8MB，136 结构/34 set，酒馆/瞭望塔/村落/掠夺者庄园/孤堡，同时 overhaul 原版结构）、**Structory 1.3.17**（Stardust Labs 许可，9.8M，1.26MB，16 结构：礼拜堂/旧庄园/墓地/废墟）、**Structory: Towers 1.0.17**（10.4M，492KB，22 结构：要塞塔/巫师塔/古庙/灯塔）、**Towns and Towers 1.13.11**（CC-BY-NC-SA，19.4M，3.55MB，64 结构：town/村庄/前哨/船，前置 Cristel Lib 3.1.7）、**CTOV 3.6.4**（ChoiceTheorem's Overhauled Village，CC-BY-NC-ND，11.3M，7.2MB，村庄/前哨 overhaul，1 个必选前置）、**Explorify v1.6.6**（ARR，10.4M，775KB，23 结构：陵墓/林间聚落/农庄/废墟）、**MVS - Moog's Voyager Structures 5.2.1**（MIT，9.5M，2.35MB，138 结构：大教堂/风车/谷仓/绞架，前置 Moog's Structure Lib）、**The Lost Castle 2.1.0**（LGPL-3.0，6.18M，551KB，2 结构：lost_castle 超大城堡）、**Grim Kingdoms: Lost structures & ruins 2.0.5**（ARR，27万，9.5MB，65 结构：城堡/要塞/塔，glacierfall_keep/glimmervault_fortress 等）、**Medieval Buildings 1.1.1**（ARR，4.36M，214KB，5 结构：fort/house/ship/tower，很小）、**Luki's Grand Capitals 1.1.3**（ARR，5.8M，9MB，7 结构=替换原版村庄 5 种+前哨+女巫小屋）。待用户选哪几个。**2026-12-17 用户后补「不想要轻的，想要一个庞大的」**→ 首推 **The Lost Castle 2.1.0**（单城堡 9 拼块约 95×48×128，8 张 loot 表、唤魔者/卫道士/女巫，LGPL-3.0；细节见 facts「The Lost Castle 拆包实测」）；Grim Kingdoms 单模板最大 48³（镇/堡/塔很多）。**方块工坊 jigsaw 预览（2026-12-17，scratch/struct-dp 数据包 + start_pool）实测外接尺寸**：Dungeons and Taverns `lone_citadel` 112×84×114 / 6 拼块；Grim Kingdoms `winterhold_citadel` 157×87×156 / 19 拼块（目前最大）；Structory `old_manor` 48×24×68 / 17 拼块；Medieval Buildings `fort` 54×19×68 / 1 块；The Lost Castle 116×46×116 / 63 拼块。MVS `cathedral` 预览失败（工具认不了 `moogs_structures:versioned_single_pool_element`）；Towns and Towers 的 `town` 是 tag 不是结构，得点 `village_*`。截图在 `mcpack-dev/dungeon-manager/evidence/2026-12-17-cand-*.png`。
- 顺带：新武器物品要在 `prices.json` 补价才有回收价（提示框/商店），否则 0 价不收。

- [x] ~~**绘画魔法（Drawn Magic / glyphcast）加「法力值」怎么做**~~ → 已定并实现（D-110 / D-112：Unified Mana + 附属 `glyphcastmana` 1.0.0，jar 已部署、启动加载通过，未进游戏实测；拦登录送书 D-109）。原记录：（用户 2026-12-17 提：「用它来实现，可以用附属来做；绘制消耗法力、释放消耗法力；法力值需要外置一个法力容器」）。事实见 `facts.md`「Drawn Magic」「外置法力值容器候选」：glyphcast 自己零 mana、零 API、零事件，画画纯客户端，施法走 `CommonEvents.onCast` → `SpellCaster.handleCast`。要做只能写我们自己的桥（mixin 拦 `onCast`/`handleCast` 扣法力；绘制扣法力需另钩客户端 `DrawingController`——服务端收不到画的过程）。外置蓝条候选：Sympathetic Attributes（带属性法力池 + HUD + 公共 API，1.21.1 NeoForge，ARR）当容器最直接；Unified Mana 单独装池子是 0（容量要靠别的魔法 mod 桥）；铁魔法自带蓝但 4 jar 已 disabled。待定：选哪个容器、自己写桥还是等 API、绘制是否也扣、法力上限/回复/每法术消耗数值、法术书获得途径（**登录自动发放已定拦住，见 D-109**）。

（已落地：D-113 击杀怪物弹窗，独立 mod `killpop`，2026-12-17）
- [ ] **军械商的交易货币（D-114）**：现在是以物易物——收 `magistuarmory:steel_ingot`（4–12 锭换一件钢装备，9 种），走原版村民交易界面。没用 economy 的余额/硬币：村民界面只认物品，`mcpack_economy:coin` 面值 1、摆几百枚一个槽位放不下；要按余额买就得另写菜单（dungeon-manager 现在也不依赖 economy 的类）。用户要的是「换一个外观」，这个先用；若觉得该收余额/硬币，回头改。
- [ ] **Epic Knights 装备没进 `prices.json` / `shop.json`（D-114 顺带发现）**：价格表里只有 `c:ingots/steel` 220、没有 `magistuarmory:*` 物品条目 → 回收 0 价、商店也没有。要不要按配方推导补价待定（D-114 商人临时按钢锭数当价）。
- [ ] **村庄袭击副本里村民不会打架（用户 2026-12-17 先期接受）**：现在只是穿钢甲拿钢武器（`epic_gear.json` mobs 里有 `minecraft:villager` 了），没有反击 AI。要让他们参战得另做（给 Villager 加 target/attack goal，或者不加）。先期这样。

- [ ] **军械商会死（D-114 改口后）**：用户要「正常村民样式、会打架(不)、打不死不好」→ 现在没有 invulnerable / NoAi，袭击里可能被灾厄村民打死或跑丢。若实测发现商人被打死太亏，可考虑给个轻微保护（不是无敌）。
