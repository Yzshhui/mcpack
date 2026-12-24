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
- [ ] **童话维度能不能「仅在副本内」换资源包改方块质感（用户 2026-12-18 问）**：原版资源包是客户端全局的、服务端推送也全局；Modrinth 没搜到 1.21.1 NeoForge 的 per-dimension 资源包 mod。要做得自己写客户端：监听维度切换 → 进本时动态加 pack → 资源重载 → 出本卸掉（代价：进出各卡一顿，重载那一刻整客户端都换，背包里主世界物品贴图跟着变）。另一条不走资源包：自制结构用**自己的方块**（手绘纸板/蜡笔/玩具砖，只出现在结构里）+ 维度氛围（1.21 的 dimension_type 只认 overworld/nether/end 三套写死的 effects，自定义雾色/天色要自己写 `DimensionSpecialEffects` 或走 Iris 光影）。未定。
- [ ] **赛博力量体系选哪个 mod 当世界规则之钥（D-147，2026-12-18）**：我的倾向是 **Sandevistan 6.2.1**——自带阶梯（植入体 I–IV 档 + Ripperdoc License II/III/IV 任务 + 负载/精神病上限）、能力集中在 V / TAB 轮盘 / R 几个键上好掐门、11MB 体量；雷：矿与机器人刷怪走 `#minecraft:is_overworld`（副本维度也会长，得关/接受）、医生和绿宝石定价在村里、机器人 raid 只认主世界。**Cybernetics（81MB）** 内容最厚（100+ 植入体、Humanity、quickhack/cyberdeck、6 个 jigsaw 结构当副本素材、有 zh_cn），但等于再塞一整套赛博内容包，抢奇幻的调子；**Cyberware: Reforged（0.9MB）** 最轻但以永久被动为主、门控不好做成「戴钥匙才有能力」；**Minepunk** 未完成无中文，先排除。→ 2026-12-18 已按 Sandevistan 出了策划书（D-149）、2026-12-19 给它的 281 件物品逐个定了价（D-152）；还没定的是策划书 §7 那批（界名 / 档位与条件数字 / 钥匙物品 / 解救判定 / 结构来源）。
- [ ] **义体医生副本（用户 2026-12-18 提）**：「做解救义体医生副本，用废弃城市地图」。可走的点：Sandevistan 的医生 = 村民职业 `sandevistan:ripperdoc`（工作站点 POI `sandevistan:ripperdoc` 在 `data/minecraft/tags/point_of_interest_type/acquirable_job_site.json`，诊所方块 `sandevistan:clinica_ripperdoc`；另有 `entity.minecraft.villager.ripperdoc` lang）→ 自定义 NBT 里放个带该 profession 的村民就是义体医生。未定：① 撤离条件只有提交/携带/击杀三类，「解救成功」没有对应类型（要加第四类 or 换成击杀守卫/带出医生）；② 「废弃城市」用现成结构 mod 还是自建 NBT（自建才能保证尺寸/布局塞得进 512 维度）；③ 医生交易怎么定价（mod 原设计吃绿宝石）。
- [ ] **Sandevistan 机器人 raid 的主世界硬检**：`RobotRaid` 里有 `OVERWORLD` 字符串 + `sandevistan.raid.dimension`（"Only works in the Overworld."）→ 副本维度里使用警报信号只会提示不开打；要进副本得改 mod（MIT）或自写波次。
- [x] ~~**economy 的商店购买页在单机里会把世界暂停（D-160 顺带发现，2026-12-19）**~~ → 已修（2026-12-20，D-184）：`ShopBuyScreen` 已覆写 `isPauseScreen()` 返回 false，药水简介面板同一版。

- [x] ~~**D-164 副本卡顿修复待复验**~~（2026-12-21 已复验：`DH-World Gen Thread` 0 行，DH 已不是卡顿源；真凶归因见 `facts.md`「进副本卡顿实测归因」，剩余待办见下一条。副本远景画面仍未目测）原步骤留档：重启游戏开一局任意副本 → `logs/debug.log` 搜 `DH-World Gen Thread` 不应再出现 `dungeonmanager:raid_N` 的 `BlendingDataMixin`/地形生成行；`logs/latest.log` 的 `Can't keep up!` 应明显减少或消失（上一局 18 次 / 每次 2.0–2.9 s）。若仍有周期性 ~2 s 卡顿，说明还剩别的源头（候选：Tectonic 区块生成、G1 GC、服务端保存、`RaidPreparation` 同步 locate 的 1–4 s），得上 Spark 或 F3 帧时间再定。顺带看 `config/DistantHorizons.toml` 的 `PRE_EXISTING_ONLY` 后副本远景（只显示已生成区块的 LOD）。
  来源：D-164 / facts「撤离条件物品 tag、DH 生成半径、Let's Do 移除」

- [ ] **进副本卡顿怎么治（2026-12-21 已定位、待用户拍板，未动任何文件）**：归因见 `facts.md`「进副本卡顿实测归因」——DH 已排除，剩下四处：①`RaidPreparation` 把 locate→结构区块→舱体→装饰串在一个 tick（实测一次 6046 ms，12-21 早三局 37–44 s）；②`RaidCyberDecor.applyCity` 半径 96 格逐块 `getChunk`（169 区块、chunk load 30 s）；③传送后/走动时主线程同步生成 Tectonic 地形 + 217 piece jigsaw（每 10–20 秒一次 3.7–7.4 s）；④撤离回主世界那 20.2 秒卡死未定位。候选改法（按改动量从小到大）：`options.txt` `simulationDistance` 7→5 / `RaidPreparation` 分帧（每 tick 限时间预算）/ `applyCity` 半径收小或不强制生成、只扫已加载区块 / 副本维度换一套不挂 Tectonic 的 noise settings。
- [ ] **撤离时那 20.2 秒卡死没定位**：17:56:14.948 `removed runtime level` 之后到 17:56:35.110 `Can't keep up 20473ms` 之间，`debug.log` 整份零行（服务端和客户端都没有输出），说明主线程被某段不打印的东西占住（候选：`level.close()` 收尾、DH 卸载 join、G1 full GC、主世界区块强制加载）。要定位得进一局副本按 F3 看帧时间曲线，或装 spark 抓一次 profiler。
- ~~D-163 渔夫小屋 tag 条件真撤离扣鱼未实测~~：渔夫小屋已从池子删除（D-189），本条作废。

- [ ] **WDA 怪打不过怎么处理（2026-12-21 群内，用户原话「wda建筑质量很高，但是修改怪物数值太多，我们打不过。有没有其他挑战mod」）**：根因不是 WDA 全局改属性，是模板 NBT 里把血量/护甲写死了（事实见 `facts.md`：难度 2 池 `small_blimp` 骷髅 30 血带铁靴链甲腿、`illager_galley` 卫道士 30 血、`jungle_tree_house` 尸壳骷髅 40 血整身链甲；全 mod 刷怪笼 `Attributes` 103 处 / `ArmorItems` 89 处）。三条路按改动量排：
  - ① 只改数据：把明显超模的副本降档（`pool.json` 的 `difficulty`），或加一条「怪属性回落」开关由我们自己接管。
  - ② 改机制：`dungeon-manager` 在 `EntityJoinLevelEvent` 里对副本维度内的 WDA 预置实体（NBT 带 `Attributes` / `ArmorItems` 的）按难度重置成原版血量、剥掉甲；刷怪笼与静态实体都走这条路，WDA jar 不动（ARR，本来也只能原样装）。代价：WDA 副本怪整体变弱，难度得靠数量和我们自己的撤离条件撑；要实测「哪些怪该保留甲、哪些清」。
  - ③ 加 mod（用户这次问的方向）：知识库已核 1.21.1 NeoForge 可用的 —— Bosses of Mass Destruction 1.3.3（LGPL-3.0，4 boss + 4 结构，群系门槛只 `lich_tower` / `void_blossom` 能在主世界群系副本刷）、The Lost Castle 2.1.0（LGPL-3.0，单城堡约 95×48×128，8 张 loot 表、3 个敌对模板、无 boss）、Bosses'Rise 2.1.2（ARR，5 个魂类 boss，23.9MB，未拆包核）。**注意**：这些是 boss/结构包，会跟灾变那条 boss 线撞，且不解决「WDA 怪太强」本身；词缀/强化类挑战 mod 只会更打不过。
  - **2026-12-21 又一轮**：①「原版结构」那条被否（用户：「原版太无聊了，没有新意」）→ 只剩装新 mod 一条。② 推荐改成**主题化小结构包**：Decubed Dungeons（12 个主题地牢：冰窖/水下/沙尘墓/焦黑墓/蛛网/菌苔/霉变/侵染/泥沼/废墟，0 处写死血量，最大单块 23×14×15）+ Golem Dungeons（废弃工厂/猪灵工厂/幽匿工厂，0 写死，单块 47×22×47、7 拼块）；体量都比 WDA 小，适合 15–20 分钟前期局，视觉主题互不重复＝「新意」；YUNG's Better Dungeons 可当同期第三本补建筑（227 模板 0 写死）。代价：全是地下结构（入口走 `RaidEntranceAid`）、箱子表要接经济（Decubed CC-BY-NC-SA / Golem LGPL-2.1 / YUNG LGPL-3.0 都能改）。待用户在这三本里挑。
  - 谁验：三种方向都要用户拍板；方案 ② 由我做，改完进副本实测刷出的怪血量和甲。
  - **2026-12-21 用户补口径（关键）**：真正缺的不是「换掉 WDA」，是**一档前期过渡副本**——「铁套进去被抽飞，钻石套进去当沙包」。所以要在现有池子低端以下再垫一档：怪必须原版数值、限时短、撤离条件低、箱子有基础物资。候选（实查数据见 `facts.md`「替代/补充 WDA 的结构包实查」）：① 零新 mod，放原版结构进白名单（`minecraft:monster_room` 地牢 / 废弃矿井 / 沙漠神殿 / 丛林神庙），怪 100% 原版，代价是建筑单一、箱子价值低；② YUNG's Better Dungeons（LGPL-3.0，227 模板 **0 处写死血量/护甲**，单块 31×13×31，地下 y -50~51）+ Decubed Dungeons（CC-BY-NC-SA，12 个主题地牢，0 写死），建筑比原版地牢高一档；两者都是地下结构，入口可走现成的 `RaidEntranceAid`（竖井/水淹排水）。代价：战利品表是它们自己的，要接经济得改 loot（YUNG 是 LGPL 允许改）或挂 loot modifier。WDA 那批照旧留在难度 3 以上不动。
  - **2026-12-24 用户又提（原话「需要更多世界观副本，前期太乏力了，缺少战力，打不了wda」）**：和 12-21 同一个坑，但口径加了「世界观」——要的不是纯主题地牢，是带故事/力量体系的前期界。查了现状：`pool.json` 里 **difficulty:1 只有两条**，而且撤离条件都自锁——`monastery` 杀 1 只敌对铁傀儡（开局木剑+面包，铁傀儡 100 血高伤）、`merchant_campsite` 交 4 铁锭（开局无铁）；难度 2 的 7 本要杀骷髅/掠夺者、还要交 8–24 铁锭、携带金粒/末影珍珠。已装世界观四界全在 T1 以上：`cyber_lab` 要 TALK 义体医生 + 带 1 件义体出本、`aether_bronze` 要杀滑行魔石（要镐）、灾变是 boss、泰拉要待满 3 天。→ 前期没有任何一个能稳定出装备的地方。我给的候选：① 把**泰拉（汇流）提成第一界**（零门槛进、挖矿→做甲→打怪自带完整战力线、装备能带出；风险 = D-238 三条维度闸把弹药/魔法出界掐了，能用的只有护甲和近战，要实测）＝只改终端排序+文案；② 难度 1 那两条自锁条件改成本局内能拿到的东西（羊毛/小麦型）；③ 真要新界 = 装 **Eternal Starlight**（0.9.2-hotfix+1.21.1，MIT，Starlight 维度 + 33 群系 + 3 boss + `golem_forge`，自带 Gatekeeper→Orb of Prophecy→维度 的章节链，D-133 待选）。**都未拍板。**

---

## 汇流来世 1.2.15（D-224，2026-12-21 重装）

- [ ] **汇流物品进不进经济**：3599 个物品模型，全都没进 `prices.json`（回收口没价、不能卖）也没进 `shop.json`；它的 `enemyDropsMoney=true` 会掉自己的铜/银币，跟本包 `mcpack_economy` 的币是不是两套，待定。
- [ ] **群系注入对主世界的观感**：`Registered 3 overworld biome regions` → 主世界新生成区块会出腐化/猩红/发光蘑菇等群系（空岛本身不受影响，但周边新地形会变）。要不要关（`confluence-common.toml` 有没有开关待查）或者接受。
- [ ] **Unified Mana 更新要重打补丁**：我们改过 `unifiedmana.mixins.json`（去掉汇流那一条），CF 出新版后要重新删一次，否则旧 bug 复现。

---

## 天境（D-240，2026-12-23）

- [ ] **萤石门拦截没实测**：主世界拿萤石搭框、水桶倒进去会生成 `aether:aether_portal`，站进去应被 `ServerEvents.onTravelToDimension` 取消并提示「天境之门不通，走副本终端」。要进游戏搭一次看是否真拦住（`EntityTravelToDimensionEvent` 对 aether 门是否走同一条传闻路径没验过）。
- [ ] **终端左栏「天境」系列没目测**：`RaidSeries` 多了 `AETHER`（枚举最后一项），`active()` 动态列 → 应有 5 个系列按钮 + 中间 4 条（青铜地牢 / 白银神庙 / 黄金要塞 / 天境云野）；右栏应有「维度 天境」那行 + 天境云野的 story。画面没看。
- [ ] **天境云野（D-241）三处只能人眼看**：准备期 boss 栏应显示「撤离舱部署失败」/「撤离舱部署失败 · N 秒后传送」（`prepStatus`，日志层没打这几句）；右键失控撤离舱应只弹 actionbar 那句规则（不弹撤离菜单）；跳岛后从 y=318 落到基地会摔（用户明确「自己想办法活着落回基地」，不加减伤）。
- [ ] **天境装备削弱的放行侧没实测**（D-244）：Curios `ability_core` 槽里放一把天境地牢钥匙（青铜/白银/黄金任一）→ 主世界 `rule=true`、天境装备不削。Curios 槽没有命令注入手段，只能人进游戏放；主世界 `rule=false` + 三条削弱 + 天境副本内不削 都实测过。
- [ ] **KILL 条件计数没实测**：三条副本的撤离条件是 `KILL aether:slider/valkyrie_queen/sun_spirit ×1`，boss 实体在（探针验过），但真打死一只让计数变绿没试。
- [ ] **滑行魔石要镐子**：故事文案写了「带把镐子」，但基地箱子只有木剑/面包/火把 —— 没带镐的玩家会在青铜地牢卡住。要不要给基地箱子补一把木镐 / 或把这条写进终端简介，等用户定。
- [ ] **掉出岛**：`aether_wild`（天境云野，D-241）已经改成跳岛 = 撤离（落到主世界出生点上方 y=318）；其余三本天境地牢（bronze/silver/gold）**仍是掉下去就虚空死**（aether 的 fall-to-overworld 只认 `aether:the_aether` 维度）。要不要给那三本也换成跳岛撤离 / 还是保持舱内撤离 + 摔死，待用户定。
- [ ] **`aether:the_aether` 常驻维度**：装了 aether 后每个存档都多一个 `aether:the_aether` 维度，DH 也会给它生成 LOD（日志 `Started DhClientServerLevel ... @aether:the_aether`）。它进来只能走门（已拦），要不要把 DH 忽略它 / 关 aether 自带维度生成，待性能实测。
- [ ] **测试存档陷阱（流程）**：模板存档 `saves/新的世界` 的 `level.dat` 里 `Data.Player` 是「掉在 y≈-2431、Health=0、DeathTime=6830」的状态 —— 复制它做 quickplay 测试时玩家一进游戏就死（`died during preparation`）。修法：删 `playerdata/` + 把 `level.dat` 的 `Data.Player` 整个删掉（下次启动会在世界出生点新建玩家）。这条也记进 `neoforge-mod-nogradle` 技能。

---

## 泰拉瑞亚长线副本（D-242，2026-12-23）

- [ ] **手续费「无价物品照比例扣」的口径**：我按「数量 × 10% 向上取整」理解（从背包扣掉对应数量），没跟用户逐字确认过；他说不同意就改。
- [ ] **带入价值的算法**：进本时背包快照按 `prices.json` 的价值算，附魔加价 / 耐久折价要不要一起算（回收口那套口径与「价值」不同）待定。
- [ ] **保险匣（D-098）送出的那组要不要进手续费账**：~~没定~~ → **已定（D-243）：保险匣不收税，送出的那组不计手续费、不算带出价值**。
- [ ] **「呆满三天」的口径**：我按「在该维度累计 3 个游戏日（72,000 tick ≈ 60 分钟）」理解并记进 D-243；用户原话「每次重新进入后在里面呆满三天可以撤离」也可能是每次进入重新计三天，待确认。
- [ ] **退出游戏 / 玩家掉线时泰拉瑞亚维度留不留**：D-243 说「失败之前不删维度」，关服 `purgePersistedRaidLevels` 与空维度回收要跳过它；但玩家退游戏再进、重连是否继续同一局，要实测（维度 key 也要跨重启稳定）。
- [ ] **汇流 NPC 城镇在副本维度里能不能活几个小时**：NPC 是实体，落盘后存不存得住、住房判定、以及 D-226 查过的 BossDelaySpawner / GameEventSystem / 陨石在 `TickEvents` 里先判 `dimension != Level.OVERWORLD` 就 return —— 按 D-242 这批要逐个改成「泰拉瑞亚维度也触发」。（D-251/253 主闸门 + config 按维度放行已落，D-255 把汇流的「主世界」指到泰拉瑞亚维度；**还差游戏里长时间实测**：进本挂机看 NPC 会不会来、血月/史莱姆雨刷的怪是否在泰拉瑞亚维度里、退游戏重进 NPC 还在不在）
- [ ] **腐化/猩红地表方块目测（D-254）**：群系注入 + 表面规则 transform 已挂（日志 `took over at block (...)`），但没进游戏飞过去看地表是不是黑檀石/猩红一系、发光蘑菇群系长什么样。可用 `/confluence judgeBiome` 在落点附近、或 `/locate biome confluence:the_corruption` 飞过去看
- [ ] **困难模式转换真触发没跑过（D-255）**：打死血肉之墙 → 看日志 `hardmode conversion centered on terraria spawn <pos>`，约 90 秒后泰拉瑞亚维度落点周围该变成神圣一系方块；主世界空岛不该被动到（D-249 的一律拦已改成「没泰拉瑞亚维度才拦」）
- [ ] **事件刷怪实测没做（D-255）**：进本后 `/confluence gameEvent start confluence:blood_moon`（需 op 2），看刷出的怪是不是在泰拉瑞亚维度玩家周围而不是空岛主世界（`OverworldUtils.getLevel` 已实测返回 `dungeonmanager:terraria`，但整条刷怪链没跑过）

---

## D-258 试玩反馈修复后待实测/待定（2026-12-24）

- [ ] **泰拉维度血/饱食度图标替换未进游戏看**：`confluence-client.toml` 已开 `terraStyleHealth/terraStyleFood` + 新 mixin `MixinConfluenceTerraHudGate` / `MixinConfluenceHudUncancel`；要验证：(1) 进泰拉维度看心/鸡腿是不是泰拉样式；(2) 主世界仍是原版心/鸡腿（且没有两层叠画）；(3) 护甲 HUD 保持原样不叠。
- [ ] **WDA 村民可攻击未实测**：改的是 `confluence-common.toml` `villagerInvulnerableToPlayer=false`（全局），进 WDA 打村民应掉血；汇流自家 NPC（BaseNPC）不受影响。
- [ ] **WDA 战利品过滤未实测**：`WorldIsolationEvents.isForeignWorldItem` 按物品命名空间（confluence/terra_curio/aether）+ 任何 `ItemEnchantments` 组件里的这些附魔筛选，在 `LootTable.fill` 后清容器、`LivingDropsEvent` 清掉落。要开几个 WDA 箱子确认：没有汇流药水/饰品/泰拉鱼/天境手套、没有带「召唤师契约」的附魔书；泰拉长线维度与天境副本里的掉落不被误删。
- [ ] **WDA 汇流飘字/死亡动画是否真消失未实测**：`MixinConfluenceInfoGate` / `MixinConfluenceDeathFxGate` 目标类主菜单还没加载到（debug 日志无 Mixing 行）；进 WDA 杀怪看没有跳数字、没有断肢/喷血，进泰拉维度看两层还在。
- [ ] **基地夜晚流星雨是否已消失未实测**：`MixinConfluenceSkyGate`；主世界夜晚天空不该再有汇流流星。
- [ ] **天境两个按钮是否消失 + Curios 新槽是否出现未实测**：`aether-client.toml` 两个开关已设 true；背包界面应有 6 个新 Curios 槽（aether_gloves/aether_ring×2/aether_pendant/aether_cape/aether_shield/aether_misc×2），图标用 `aether:slot/*`（若 Curios 不认这个图标路径会显示缺贴图，换 `curios:slot/empty_*` 即可）。
- [ ] **天境饰品 Curios↔Accessories 镜像桥已写、未实测（D-259）**：`AetherAccessoryBridge` 每 10 tick 把 Curios 里 6 个 `aether_*` 槽的饰品镜像进 Accessories 自己的槽（带标记、死亡清零防复制、耐久取 max 互抄）。要验证：①戴上天境手套/戒指/项坠看能力是否真生效（挖矿加速、隐身、护盾反弹、岩浆免伤等）；②披风/手套/项坠渲染有没有出来；③脱下后能力消失、镜像被删；④死亡只掉一份；⑤日志有没有 `aether accessory bridge failed`。已知缺口：镜像耐久被扣爆后下次同步会按最后耐久重镜像（最后 1 点耐久会续）。
- [ ] **铁皮药水 EMI 搜不到**：配方是 `confluence:alchemy_table` 自定义类型；EMI 有没有索引该类型没核实（要进游戏在 EMI 里搜「铁皮药水 / iron_skin_potion」看有没有配方页）。若真没有，需要给 EMI 补该分类或改用其它展示方式（不属于「误杀」）。
- [ ] **泰拉首次落点是否落在平地未实测**：`RaidPlacement.placeTerraria` 需要在**没有已存落点**的新档/新维度里看日志 `terraria placement: flat pod site (x, z) surface y=…` 或 fallback warn；旧存档 `dungeonmanager_terraria_run.dat` 已有 spawn 的话会沿用旧落点（要测就得删档/删那个 dat）。
- [x] **资源包 options.txt 已修并实测生效（2026-12-24 02:56 二次启动）**：`resourcePacks:["file/cityworld_zh_cn.zip"]` 合法，日志 0 条 `Failed to load options`，`Reloading ResourceManager: vanilla, file/cityworld_zh_cn.zip, mod_resources, …` 资源包已加载（游戏内中文名观感仍要目测）。
- [ ] **金币贴图回退观感 / 击杀播报位置未目测**：金币回到 3D 硬币堆（D-049 版，原版金块贴图）；击杀弹窗 `ICON_Y_RATIO` 0.62→0.72。

## 青铜地牢卡顿修复（D-260，2026-12-24 07:00）

- [ ] **旋风 tag 修复未实测**：重启游戏后再进 `aether:bronze_dungeon`，看日志 `Can't keep up`/`ModernTick watchdog` 是否消失、TPS 是否回 20；同时确认旋风仍存在但不再互相甩飞（上游 #2782 的修复等价物）。若仍卡：查 `latest.log` 线程转储的 Server thread 栈是不是还在 whirlwind，必要时再调 Aether 出生权重/减少旋风生成。
- [ ] **进入那 5 秒倒计时要不要缩短**：`RaidPreparation.COUNTDOWN_MS`=5000 是当前每次进本都等的（与卡顿无关）；要删/缩再定。

---

## D-261 修复后待实测（2026-12-24）

- [ ] **泰拉 HUD 开放倒计时画面未目测**：进泰拉维度看左侧栏第一行应是 `N 分钟后撤离仓开放`（黄），满 72,000 tick 后变绿 `撤离仓已开放`；灾变副本应仍是「不限时」、限时副本仍是 `剩余 m:ss`（避免 `RaidHudPayload.mode` 串包）。
- [ ] **多人泰拉双死复验**：两人进泰拉 → A 先死（观战墓碑）→ B 再死 → A 应同时真死（掉落留在维度里被删、回主世界空手），日志应有 `terraria run wiped` + `terraria dimension destroyed and progress reset (world data wiped true, folder left …)`；下次进应是新种子新地形。还要看单人「只剩 DH sqlite 残留时开新局」日志 `terraria dimension dungeonmanager:terraria started (seed …, old world wiped true)`。
- [ ] **向导只生成一只、位置在玩家身边**：单机 quickplay 已见 `terraria guide spawned near TestPlayer at BlockPos{…}` + 第二次 `already nearby`（2026-12-24 08:12 / 08:20 / 08:28 三次都出现）；还要进游戏看向导是不是真站在旁边、名字/模型正常、能对话，以及重置后新局是否又会来一只。
