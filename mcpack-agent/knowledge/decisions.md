# 决策台账

> 格式：日期 / 决定 / 理由 / 状态（active / superseded）。推翻的移入 `archives/` 并在原条目标 superseded。

### D-033 删 debug spawn kit，副本终端改成不可破坏
状态：`active`
理由：用户定（2026-12-14）。「每次进游戏身上 5 个副本终端」来自 `ServerEvents.onPlayerJoin`（强切创造 + 塞 5 个 `raid_portal` + 视线前方摆方块，代码自标 TODO 测试期临时行为）——整段删掉，终端以后由基地模板放（D-015 的「模板只放出生点 + 副本入口」）。终端本身要求不可破坏：照撤离仓外壳的路子（D-027），`strength(-1.0F, 3600000.0F)` + `PushReaction.BLOCK`，挖不动、炸不掉、活塞推不动，右键 UI 不受影响；舱体里那份 BreakEvent 白名单保留（对终端冗余、对装饰件仍需要）。
代价：进游戏不再自动切创造、不再自动给终端——UI 测试要用存档里已有的终端或 `/give`；基地模板没放终端前，新存档没有入口方块。
落地：`ServerEvents` 删 `onPlayerJoin` + 清 import，`DungeonManager.RAID_PORTAL` 属性改不可破坏；重编译 exit=0，jar 已拷入实例 `mods/`（2026-12-14）。

## 2026-12-13

### D-001 版本定 1.21.1 NeoForge
状态：`active`
理由：这套「限大小 + 新种子维度 + 自动撤离」的技术路线，工具链只在这个版本齐全——Brecher's Exploration Dimensions 只有 1.21.1、Dimensional Structure Restrict 有 1.21.1 构建、DimWorldBorder 只有 1.21.x 分支。1.20.1 Forge 上这些工具不存在。
代价：冰火传说官方不支持 1.21.1，要用社区版 CE 或非官方移植。

### D-002 排除 1.20.1 Forge 路线
状态：`active`
理由：同上。虽然冰火官方支持 1.20.1、LootRun 也在 1.20.1，但撤离维度轮换的实现能力更关键。

### D-003 不手工摆建筑
状态：`active`
理由：用户明确要求——用 worldgen 自然生成，靠「维度小 + 禁掉该维度其它结构」保证一个维度只生成一个建筑。手工粘贴模板会让"全新世界"变成纯换地形，且工作量大。

### D-004 主世界 = 空岛仓库，不进主世界游玩
状态：`active`
理由：主世界的职能是仓库和出发地，游玩全部发生在一次性维度里。

### D-005 维度=一次性，限时约 30 分钟，离开即销毁
状态：`active`
理由：用时间稀缺替代空间稀缺，回答「一个维度里只有一种建筑一小片会不会单调」。

### D-006 撤离点 = 一个结构（飞船），出生点也是它
状态：`active`
理由：把"找撤离点"的成本降到零，把压力放在"打不打得完、要不要贪"。飞船生成在建筑不远处。

### D-007 智能体走 Hermes 自带 qqbot 插件，不用 AstrBot/NapCat
状态：`active`
理由：本机已装 qqbot v2.0.0、AppID 已配、gateway 在跑。零新增依赖，无封号风险。
代价：官方通道只能 @ 触发、不能主动发言。

### D-008 智能体用独立 profile（mcpack）+ 独立知识库
状态：`active`
理由：默认 profile 里有私人记忆与求职信息，群里任何人 @ 都可能被问出来。独立 profile 的 config/sessions/skills/memory 全隔离。

### D-009 权限边界放开：允许写 Java
状态：`active`
理由：用户明确允许写 Java 模组。之前 D-003 隐含的「不写 Java、只靠 worldgen datapack + 现成 mod」约束解除。
代价：Java 模组开发周期长、调试成本高；优先仍用现成 mod，Java 是最后手段。

### D-010 主世界空岛化 = 玩家新建世界时选「Skyblock」世界类型
状态：`active`
理由：用 Skyblock Builder mod（1.21.1 NeoForge 有构建）添加 "Skyblock" 世界类型到新建世界对话框，玩家新建时选它，主世界就是虚空 + 浮岛。比「预制存档默认启动」灵活——玩家可以自己建多个世界，每个都是空岛主世界。
代价：Skyblock Builder 是 Alpha 状态（21.1.23），需实测稳定性；它生成的是「虚空 + 单岛/多岛」，主世界如果要多岛 + 箱子 + 传送门需要 schematic 自定义。

### D-011 基地 = 固定 schematic 模板，新建世界默认直接给空岛
状态：`superseded` → 见 archives/D-011-基地schematic默认空岛.md
理由：用户定：主世界基地固定（虚空 + 建筑），要完全用同一个模板，且「玩家没的选」——不想每次手选世界类型。实现：Skyblock Builder 的 schematic 放固定基地 + 一个 NeoForge 客户端小 mod（mixin 进新建世界界面，初始世界类型设为 Skyblock，datapack 改不了默认值，见 facts 主世界工具链条 3）。
- 代价/顺序：小 mod 写在实测之后——先手选 Skyblock 建世界跑通（无 schematic 默认行为、配 schematic 效果），再写默认化 mod；否则默认指向一个没验证过的预设。

### D-012 默认空岛 = 客户端小 mod 改建世界屏默认，基地用 Skyblock Builder 默认岛
状态：`active`
理由：用户定：玩家不用选择，新建世界默认就是模板空岛。实现是 NeoForge 客户端小 mod：mixin 进新建世界屏（1.21.1 默认世界类型客户端写死，datapack 只能注册新类型、改不了初始默认），把初始选中项改成 `skyblockbuilder:skyblock`；基地不做 schematic 自定义，直接用 Skyblock Builder 的默认岛。取代 D-011。
代价：schematic 基地模板（D-011 的内容）搁置，要加基地内容再捡回来；mod 写完前测试仍要手选 Skyblock 类型建世界。

### D-014 默认空岛的客户端 mod 已实现并实测通过（D-012 的落地）
状态：`active`
理由：mixin 打在 `WorldCreationUiState.<init>` 尾部（不是 `CreateWorldScreen`），判断依据是构造参数里的种子：空 = 新建世界 → 把世界类型换成 `skyblockbuilder:skyblock` 并同步维度；非空 = 重建已有世界 → 不动。选这个注入点是因为 `setWorldType` 会一起改维度，界面和地形不会错位，而且改名发生在建世界屏 `init()` 之前，按钮显示是对的。
代价：工程放在 `mcpack-dev/default-skyblock/`，用 `build.sh`（javac + jar，本地 libs 官方名 jar）而不是 Gradle——`maven.neoforged.net` 在这台机器 DNS 被污染，拉不到 userdev。以后要加真正的 mod 依赖（NeoForge API 之外的库）时得先解决 maven 访问。
证据：`mcpack-dev/default-skyblock/evidence/`（建世界屏显示「世界类型：空岛」、进游戏是虚空出生岛、日志 `of 6 options`）。

### D-013 装 IMBlocker 解决中文输入法劫持 WASD
状态：`active`
理由：游戏内中文输入法开着时 WASD 会被输入法拦截导致移动卡住；IMBlocker 自动按焦点切换输入法状态（不在文本框时关、打开时开），1.21.1 NeoForge 有构建，活跃维护已有 1530 万下载。
代价：比轻量方案 yiche's No IME Stuck 重（候选框跟踪、游戏内输入法渲染等），但整合包后续还要在其他 GUI 界面里打中文，IMBlocker 对 REI/EMI/FTB Library 等主流界面 mod 有原生兼容适配。

### D-015 基地只保证「能进副本」，其余交给玩家自己搭
状态：`active`（模板内容已被 D-058 改：固定 5×5 石英平台 + 起始箱子 + 副本终端 + 商店终端；「不送仓库/工作台/熔炉」仍有效）
理由：用户定：模板空岛只需要让玩家能进入副本，其他布局玩家自己弄；不给仓库、不给工作台熔炉、不给基础物资——白送的东西会稀释搜打撤的压力。
代价：空岛没有木头就是死局，得单独解决「开局活路」（模板放一棵树 or `starter_inventory.json5` 给初始物资，见 open-questions）；基地从「能用的家」变成「一个入口」，玩家前期有一段纯开荒期，节奏会慢；以后要做「主世界传送面板」时，位置得和入口一起规划。
现状（2026-12-15 改，见 D-058）：模板岛已从 Skyblock Builder 默认岛（8×8 草皮 + 树 + 箱子）换成 5×5 石英平台 + 起始箱子 + 副本终端 + 商店终端；新存档建出来就是新基地，老存档不受影响（模板只在建世界时用一次）。

### D-016 副本维度上限 = 5，超了删最旧
状态：`active`
理由：用户定。一轮游戏里反复进出副本时，运行时建的维度不实时删（避开实时删维度的坑：玩家还在里面、chunk 缓存引用、注册表悬挂），靠上限防止注册表/内存无限增长；旧维度没玩家，删最旧无风险。删除动作统一放退出游戏/下次启动时做（配合 `PREVENT_DISK_SAVES` 不落盘）。
代价：同时最多保留 5 局副本对应的维度记录，第 6 次进入会顶掉最早那局；这个数字决定「一轮里最多能留几局存档」，后续按实测（内存曲线、注册表成本）再调。

### D-017 副本入口 = 可交互方块 + UI（选副本 / 缴费 / 状态）
状态：`active`
理由：用户定。基地入口用自定义方块 + 右键开 UI 的形态，替代传送门框/缴费台——UI 能承载选副本、查看状态、剩余次数、入场条件，传送门框只能「走进去」。这条同时回答了 D-015 里「副本入口长什么样」的未定项。
代价：方块 UI 是真正的服务端 mod 内容（Block/BlockEntity/Menu/Screen），比 defaultskyblock 那种客户端 mixin 内容多；UI 布局跟以后 boss 数量、收费方式联动，先定骨架再填充。

### D-018 副本入口方块 + UI 骨架已实现并实测通过
状态：`active`
理由：D-017 的落地。工程 `mcpack-dev/dungeon-manager/`（modid `dungeonmanager`）：方块 `raid_portal` 右键打开 `RaidPortalMenu` + `RaidPortalScreen`，UI 里有「开始探索」按钮，回调走 `clickMenuButton` 打日志。实测：/give 放置、右键弹「副本终端」UI、点按钮服务端收到（三条日志）。
代价：维度生命周期还没接（按钮目前只打日志）；方块没配方、没挂创造模式物品栏（测试靠 /give）；UI 是纯色填充没有背景纹理；`stillValid` 恒 true（方块拆了菜单不会自己关）。

### D-019 副本维度生命周期已跑通：进副本 = 新建维度 + 新种子 + 传送，保存不崩
状态：`active`
理由：D-018 之后的第一块。实现照 Brecher's 的 mixin 路子：按钮回调 → `RaidDimensionFactory.create` → `MixinMinecraftServer` 造 `ServerLevel` 并塞进 `MinecraftServer.levels` → 传送。实测日志 `runtime raid level created: raid_1 (seed -7559747896880583053)` 与 `created raid dimension raid_1 (seed -7559747896880583053)` 一致、`TestPlayer entered dungeonmanager:raid_1`，进副本后自动保存不崩。
关键决定：**不把 LevelStem 注册进 LEVEL_STEM 注册表**——注册后保存 level.dat 时 `WorldGenSettings.encode → WorldDimensions` 会重复 key 崩服；不注册反而让一次性维度天然不持久化。删除路径上仍清理历史残留条目。
代价/已知问题：① 不落盘没完全做到——chunk region 已拦住，但 entities/poi 仍会写约 336K（走独立保存路径，待加拦截）；② 上限 5 的「删最旧」和退出清理还没在游戏里实际触发验证；③ 玩家在副本里强退后，playerdata 指向已不存在的维度，靠原版 "Unknown respawn dimension" 回主世界兜底。

### D-020 撤离遥控器（仅创造模式）+ `/dungeon leave`
状态：`active`
理由：用户要「撤离遥控器，仅创造模式可获得」作为调试出口。物品 `raid_remote`（不给配方、不挂掉落，只挂进原版「工具与实用物品」创造页签），右键时若在 `raid_*` 维度里就 `RaidDimensionFactory.remove` → 玩家回主世界 + 维度销毁。另补 `/dungeon leave` 命令做保底。
代价：`CreativeModeTabs` 的页签 key 在 1.21.1 是 private 字段，只能手搓 `ResourceKey.create(Registries.CREATIVE_MODE_TAB, ResourceLocation.withDefaultNamespace("tools_and_utilities"))`。

### D-021 「进-离-再进 = 全新地图」已实测通过
状态：`active`
理由：用户实机验证：进入副本 → 用遥控器撤离 → 再进入，是全新地形。日志四个维度 `raid_1..raid_4` 种子各不相同（`-7560846147861285280` / `2570031778073998407` / `8532444104053677535`），遥控器撤离的 `raid_4` 有 `removed runtime level` 记录。
遗留问题：**自动销毁没生效**——前三次进入的 `raid_1/2/3` 没有 removed 记录（用户当时用 tp/命令离开，没走遥控器），说明「离开即销毁」还缺「无人维度自动回收」的定时检查；`dimensions/` 目录仍有约 444K（region/entities/poi 落盘）。
补：清扫策略按用户定的「下次进入时清扫」——`RaidDimensionFactory.create` 开头先 `cleanupEmptyRaids`，把没玩家的副本维度拆掉（覆盖 tp/命令离开、退存档的情况），不做定时器。

### D-022 限时到点 = 直接处死玩家 + 销毁维度
状态：`active`（到点处置已被 D-028 细化：正在读条撤离的人到点不死，读完照常走）
理由：用户定，不做「锁撤离口」或「传送回主世界」的软处置。到点即死、维度同销毁，时间压力一次性拉满——贪的收益和代价都是即时的，不留给玩家临时抱佛脚的窗口。
代价：死亡掉落叠上维度销毁 = 到点那一刻身上的东西全部找不回，没有尸体可捡；玩家被处死时身上有什么、掉落在哪、要不要保险（`open-questions.md`「带出物资的销毁判定和保险机制」）从可选项变成必答题；多人同时到点的处理、离线玩家的处理都要跟着定。
待定：处死方式（`/kill` 走正常死亡流程 = 会弹死亡屏、记死亡统计，还是直接移除）；计时粒度（维度级共享一个钟 vs 每人一份）。

### D-023 保险机制暂不做，到点死亡即全损
状态：`active`（暂定，用户原话「暂且不给」，以后可能捡回来）
理由：用户定。到点处死 + 维度销毁 = 物资全损，不给保险、不给尸体、不倒扣补偿。撤离成败只剩一条判定：活着上飞船，其余全算失败。
代价：容错为零，一次读秒失误就是整局白打，新玩家挫败感会比「死一次掉点东西」强得多；以后真要加保险，玩家会觉得是「本该有的东西被砍了」而不是「新增便利」。
做法要求：处死入口现在就得留干净——把「到点处置」写成单独一个方法（如 `RaidTimeoutHandler.killAndDestroy(level)`），别把死亡逻辑散进 tick 里。以后加保险只改这一处，不用翻整个生命周期代码。

### D-024 成败判定：只有「限时内手动撤离回主世界」算成功
状态：`active`
理由：用户定。失败两条——**副本内死掉**、**到点还没手动撤回主世界**（后者走 D-022 处死 + 销毁维度）。成功只有一条：活着主动撤离。
代价：撤离动作从「收尾流程」变成核心玩法，飞船/撤离口必须好用（找得到、用得上、有撤离耗时），不然玩家会死在撤离路上；「到点没撤」和「到点还在打」在实现上是同一件事，得靠「撤离是不是手动触发」来区分。
现状：**代码里没有任何死亡处理**——`ServerEvents` 只挂了命令注册、`ServerStarted/Stopping` 清理、玩家登录，没有任何 `LivingDeathEvent` / `PlayerRespawnEvent` 钩子。现在在副本里死掉就是原版普通死亡，回主世界复活，不算任何失败、不结算、不销毁维度。
待定：死亡后维度怎么处理（立即销毁 / 留到下次进入清扫）、死亡算失败时要不要当场把维度拆掉还是等玩家复活后再拆、多人时一人死一人还在打怎么算（两人各算各的，还是一人失败全队失败）、复活点定在哪（主世界出生点 vs 基地传送面板）。
实现从简（用户 2026-12-13 补）：**不挂死亡事件**。死亡天然等于「人不在维度里」——死了回主世界复活，掉落留在维度里，维度下次进副本时被 `cleanupEmptyRaids` 扫掉，失败后果自己就成立了。只需要一个 `ServerTickEvent`：每 N 秒扫 `raid_*` 维度，① 维度里还有玩家且 `gameTime - startTick >= 36000` → 处死里面所有玩家 + `RaidDimensionFactory.remove`；② 维度里没玩家 → 直接 remove（顺带解决 D-019 遗留的「无人维度自动回收」）。钟从**维度创建那一刻**算，不是玩家进入那一刻；维度级共享一个钟，不做每人一份。

### D-025 副本做成池子，第一版基础副本 = When Dungeons Arise 的结构
状态：`active`
理由：用户定。副本池的新鲜感来自换建筑换 boss，不是往同一个建筑里塞内容（灾变金字塔每局布局固定，跑三遍就背点位）。WDA 2.1.68 支持 1.21.1 NeoForge、30+ 结构、纯结构 mod，不用等灾变那堆未验证项（512 格截断、半小时打不完），能在 D-024 的成败判定下先把「进-搜-撤」跑通。
代价：WDA 不带 boss，第一版没有高潮，撤离压力全靠 D-022 的限时 + D-023 的零容错撑着；它的 loot 表是 mod 自己的，跟计价系统要单独接。

### D-026 限时 + 无人维度回收已实现并实测通过（D-022/D-024 的落地）
状态：`active`
理由：两个新类，`dimension/RaidClock.java`（开局 tick + 剩余时长，`Map<维度, startTick>`，30 分钟 = 36000 tick）+ `dimension/RaidTimeoutHandler.java`（`ServerTickEvent.Post` 每秒扫一次 `raid_*` 维度）。有人且剩余 ≤0 → `player.kill()` 处死，不拆维度（人还挂在死亡屏上，拆了会出岔子）；没人且连续 3 次检查都空 → `RaidDimensionFactory.remove`，顺带把 D-019 遗留的自动回收做掉了（「离开即销毁」不再靠定时器另写一套）——**这段空维度即时回收已被 D-034 取消**，只保留「有人 + 到点处死」。倒计时走 `displayClientMessage(msg, true)`（快捷栏上方），没写网络包也没写客户端代码，最后 60 秒转红。
实测（2026-12-14 00:04，证据 `mcpack-dev/dungeon-manager/evidence/2026-12-14-raid-timer-timeout.md`）：进副本时 `raid clock started ... (1200 ticks, started at tick 667)`，1200 tick 后 `raid timeout ...: killing 1 player(s)`，玩家复活离开后 3 秒 `reclaimed empty raid dimension`。
代价：倒计时是每秒一条 actionbar 文本，别的 mod 抢 actionbar 会盖掉，要做成真 HUD 得自己写 overlay + 网络包；`-Ddungeonmanager.raidSeconds=N` 是调试后门（实测就是靠它把 30 分钟缩成 60 秒），正式发版要不要留待定。
死亡提示（2026-12-14 补，用户要求「死亡画面提示改成迷失」）：不用 `player.kill()`——它走原版 `generic_kill`，提示固定是「XXX 死了」。改法是给 `DamageSource` 写子类 `RaidTimeoutSource`，覆 `getLocalizedDeathMessage` 返回 `death.dungeonmanager.raid_timeout`（zh：`%1$s 迷失在了副本里`），伤害类型仍是 `generic_kill`，所以照样穿无敌/护甲、创造模式也照死。实测日志 `TestPlayer 迷失在了副本里`。以后换措辞只改 lang json，不用重编译。

### D-027 撤离点做成结构：传送仓/飞船，兼出生点，不可破坏，内嵌交互方块
状态：`active`
理由：用户构想。副本维度里生成一个传送仓/飞船结构，玩家出生就在里面，撤离也从里面走——把 D-006「出生点=撤离点」落成一个看得见的建筑，而不是高空固定坐标。结构不可被玩家破坏，内部放交互方块，右键开 UI；同一个 UI 在副本内要多一个「可撤离」状态。
代价：结构本身要有人做（手工搭 NBT 还是借现成 mod 的建筑，未定）；「不可破坏」要拦 `BlockEvent.BreakEvent`（副本维度内全禁，或方块自带 `strength(-1.0F, 3600000)` 像基岩那样），拦的范围决定玩家在副本里能不能挖矿，跟 `open-questions` 里「禁矿」那条强耦合。
实现判断：这个结构**不该走 worldgen**。D-003「不手工摆建筑」针对的是 boss 建筑，撤离仓是小东西，建维度后直接 `StructureTemplate.placeInWorld` 摆到 `getHeight(WORLD_SURFACE, 0, 0)` 更省事——100% 存在、坐标确定、出生点直接对准，还避开「原生 worldgen 没有结构依赖」这个一直没解决的坑。
UI 分支做法：`RaidPortalMenu` 构造时拿 `ServerPlayer.level().dimension()` 判是不是 `raid_*`，是就在 UI 里亮出「撤离」按钮；客户端 Screen 只需要服务端下发的状态位（`DataSlot` 或 menu 里带的 boolean），不用写网络包。
落地状态（2026-12-14 已实现并实测，证据 `evidence/2026-12-14-extraction-pod.md`）：`dimension/RaidPod.java` 程序化搭 7×7×5 铁壳 + 玻璃窗 + 四角海晶灯 + 中央 `raid_portal` 控制台，建维度后摆到 `(0, 地表, 0)`，出生点 `(0.5, base+1, 2.5)`；`RaidExtraction.java` 管读条（200 tick）；`RaidPortalMenu` 加 `isInRaid()`，UI 在副本内变红、按钮变「撤离」；`ServerEvents.onBlockBreak` 拦 `BlockEvent.BreakEvent`。
踩过的坑：**新维度里 heightmap 是空的**，`getHeight` 直接返回最小建造高度，舱体整个埋到 y=-53。修法：`build()` 里先 `level.getChunk(0, 0)` 强制生成原点区块，再读高度。
**已知缺口**：不可破坏目前只拦「玩家手动挖掘」。爆炸、活塞、机械动力的钻头/机械手、末影人搬方块、凋灵拆方块都不走 `BreakEvent`。正解是把舱体换成自带 `strength(-1.0F, 3600000F)` 的自定义方块（挖不动、炸不掉、推不动），铁块/玻璃外观直接引用原版纹理，不用画图——这个改动还没做。
2026-12-14 二改（用户嫌仓体丑）：已按上面那条换成自定义方块 `pod_hull`（`strength(-1.0F, 3600000.0F)` + `PushReaction.BLOCK`，贴图引用 `minecraft:block/cut_copper`）和 `pod_glass`（贴图 `tinted_glass`），外壳从此不靠事件拦。造型重做：铜质外壳 + 深色观察窗 + 外扩一圈裙边 + 顶部铜网（`WAXED_COPPER_GRATE`）+ 四角海晶灯 + 顶部两根末地烛当天线 + 地板中央磁石台面 + 正面留 3×2 门洞。实测舱体建在 y=89（heightmap 修复生效，`getChunk(0,0)` 先强制生成）。
待改进：仓库内实拍偏暗、天花板被观察窗占太多，光还可以再加；方块堆的造型上限就在这，要真好看得做 NBT/模型。
破坏拦截修正（2026-12-14，用户实测：仓外的方块、自己手工放的也拆不了）：原来只按 AABB 判定，整个 9×9×11 的盒子都算保护范围，玩家在舱内放的箱子、舱边自己摆的方块全被拦。现在改成 **AABB + 方块白名单**（`RaidPod.isPodMaterial`：pod_hull / pod_glass / 海晶灯 / 末地烛 / 铜网 / 磁石 / 平滑石 / 副本终端），不在白名单里的方块照常能拆。外壳本身靠 `strength(-1)`，不依赖这个拦截。
**大坑（2026-12-14 修，证据 `evidence/2026-12-14-runtime-level-not-ticking.md`）**：之前「副本里方块拆不掉 + 生物不动 + 生物只挨一下」不是破坏拦截的锅——`MinecraftServer.tickChildren` 遍历 `getWorldArray()` 的缓存数组，直接往 `levels` 里 `put` 维度不调 `markWorldsDirty()` 的话，新维度**从头到尾没被 tick 过**（`Entity.tickCount` 恒 0，无敌帧永不递减）。现在 `MixinMinecraftServer` 的 put/remove 之后都调 `server.markWorldsDirty()`。这条比撤离仓本身重要，任何运行时建维度的场景都适用。

### D-028 撤离要读条 10 秒；结构来源只从许可放得开的包里拿
状态：`active`
理由：用户定。撤离不是点一下就传送——进仓启动，读条 10 秒才走，把「最后 10 秒被人堵在门口」变成真实风险。结构可以借现成 mod 的，但许可必须过关：只拿 MIT/Apache/CC0/CC-BY 的（可改可打包，留署名），ARR 的只能原样装、CC-ND 的一律不能改、CC-NC 的涉收费就不能用。
事实依据（Modrinth API 2026-12-14 查，明细见 `facts.md`「结构包许可」）：MVS - Moog's Voyager Structures 是 MIT、支持 1.21.1 NeoForge、130+ 结构；WDA（第一版副本来源）是 ARR，能用不能抠；Explorations 是 CC-BY-NC-ND、Towns and Towers 是 CC-BY-NC-SA，都别碰。
补充（2026-12-14 用户定，覆盖 D-022 的「到点即死」一方）：**不打断**——移动、受伤都不取消读条，只要不死就读到底；**有进度条**；**多人各自算**各自的读条。**到点时正在读条的继续读**，读完照常撤离成功，所以「到点」实际只杀没在读条的人。副作用是元游戏变成「卡着最后 10 秒起读」——贪到极限有回报，这正是搜打撤要的张力，但不是所有人都能活着走完这 10 秒。
读条进度条实现建议：服务端 `ServerBossEvent`（原版 boss 栏）或 actionbar 百分比，都不用写客户端 overlay；每玩家各自一个 boss 栏互不干扰。
待定：到点那一刻「正在读条」的判定粒度（开始读条就算，还是必须读到某一格）；读条中退出游戏/掉线怎么算。
修正（2026-12-14 用户实测后）：**「不打断」只对移动和受伤成立，离开撤离仓必须中断**。之前实现成"只要不死就一直读"，玩家跑出舱照样读完，等于免掉了「站桩 10 秒」的风险。现在每 tick 检查玩家是否还在舱体 AABB 内（`RaidPod.contains`），不在就取消并提示「撤离中断」。仍然不需要站着不动——可以边跑边读，但不能出舱。

### D-029 一次装齐 QoL + 性能层，排除小地图 / 背包 / BetterF3
状态：`active`
理由：用户点名「除了 Xaero 小地图+世界地图、Sophisticated Backpacks、BetterF3，都要」。最缺的是物品浏览器——整局搜打撤都在判断物资价值，而且自建计价系统本来就计划接 EMI；性能层在 DH 之外原本完全空白（DH 只管远景 LOD，不管主渲染）。EMI 与 JEI 二选一，取 EMI。
清单：EMI、ModernFix、FerriteCore、EntityCulling、ImmediatelyFast、Sodium、Iris、AppleSkin、Jade、Mouse Tweaks、Controlling（+ 必选依赖 Searchables）、Clumps；共 13 个 jar，已拷入模板实例 `mods/`（见 facts「整合包当前 mods 清单」）。
代价/风险：① Sodium + Iris + DH 三者叠一起必须实测光影，光影不兼容会让 DH 的 LOD 直接不渲染；② Iris 只有 beta 构建（1.8.14-beta.1）；③ Jade 许可 CC-BY-NC-SA，包一旦收费就得换掉（D-028 口径）；④ Clumps 是自主加的（经验球合并），用户没点名，可撤；⑤ 13 个 jar 都还没进游戏实跑，冲突/崩溃未验证；⑥ 加了渲染层改动后，之前 pod 造型/亮度那类实拍结论要在新渲染管线下重新看一眼。
回滚：`mcpack-dev/qol-staging/` 留着同一份 13 个 jar。

### D-030 每个副本维度自带结构白名单（`createForNormal` mixin）
状态：`active`
理由：用户定「不同副本不同生成规则」，且明确不担心版本迁移。技术上成立的关键：结构集列表不是全局共享，是 `ChunkGeneratorStructureState.createForNormal` 一次性快照进单个 level 的 `possibleStructureSets`，所以在快照那一刻裁剪就等于「这一局只有这些结构」。实现三件：`dimension/RaidCuration`（ThreadLocal 白名单 + 把结构集改写成只含白名单条目、placement 保留）、`mixin/MixinChunkGeneratorStructureState`（HEAD 注入，剪完用反射调私有构造器造新 state）、`RaidDimensionFactory.create(server, seed, curation)` 重载（顺手把开维度的种子注入和白名单都包进 try/finally）。
实测（`evidence/wda-curation/`，2026-12-14）：同一存档连开两局，白名单分别 `monastery` / `plague_asylum`，日志 `curated structure sets for raid: keep 1 of 19 sets`，各自 `possibleStructureSets = 1` 且只含目标；非白名单结构（shiraz_palace / bandit_towers）locate 立刻 `not found 0 ms`（未裁剪时它们是能找到的）。locate 白名单结构仍要 1.3–2.3 s，瓶颈在群系/地形门槛，不在结构数量。
代价：mixin + 反射调私有构造器，版本一换就得重找注入点（用户已确认不迁移，这条代价作废）；白名单只能填 STRUCTURE 注册表里已存在的 key，不能凭空造结构；这只管「哪些结构能长」，**原版结构（矿井/试炼密室等）不在 WDA 的 set 里，要另想办法禁**。
补充（2026-12-14 用户定「保证只生成 wda，不管以后还加什么 mod」）：`RaidDimensionFactory.create(server, seed)` 默认白名单改成 **`dungeons_arise` 命名空间下的全部结构**，其它一切结构集（原版矿井/试炼密室/村庄/废弃传送门，以及以后任何 mod 的）在 `createForNormal` 快照时直接剪掉——上面那条「原版结构要另想办法禁」的缺口就此补上。实测：`keep 1 of 19 sets`，原点周围 256×256 格扫 256 个 chunk，结构数为 **0**（未裁剪时同一片有 `mineshaft`×7、`trial_chambers`×2、`village_plains`、`ruined_portal`、`trail_ruins`）。证据 `evidence/wda-curation/wda-curation-defaultwhitelist.txt`。


### D-031 副本终端 UI 加副本选项：海 / 陆 / 空 三档
状态：`active`（**分类轴被 D-034 推翻**：海陆空 → 按体量；UI/枚举/按钮 id 那套实现继续用）
理由：用户定。终端 UI 从「一个开始探索按钮」改成「先选副本再开始」。三档是海 / 陆 / 空，每档是一小组候选结构（`RaidDungeon` 枚举），开一局时随机挑一个，白名单只放那一个 —— 保住 D-003「一个维度一个建筑」，同时同类副本每局长得不一样（D-025 池子思路）。
候选（只填 WDA 2.1.68 里地形门槛对得上的）：海 = `undead_pirate_ship` / `illager_galley` / `illager_corsair`（`#minecraft:is_ocean`，结构自己判断地表有流体）；空 = `heavenly_conqueror` / `heavenly_rider` / `heavenly_challenger`（`start_height.absolute = 200`，悬空）；陆 = `monastery` / `shiraz_palace` / `coliseum` / `plague_asylum` / `bandit_towers` / `keep_kayra`。
实现：`RaidDungeon`（枚举 + `pick(RandomSource)`）+ `RaidPortalMenu` 加 `BUTTON_SELECT_BASE = 100` 与 `selected` 字段（`clickMenuButton` 收 `100+n` 记选择，`startRaid` 用 `RaidDimensionFactory.create(server, seed, Set.of(target))`）+ `RaidPortalScreen` 三行选项（▶ 高亮）+ 开始探索按钮，面板 190×150。选择状态只在客户端 Screen 里，服务端靠同一个按钮 id 同步，不需要网络包。
代价/已知缺口：① 海档要求原点附近有海洋群系，撤离仓是摆在 `(0, 地表, 0)` 的，原点在陆地时船可能在几百格外——「出生点离副本多远算合理」还没解；② 空档 y=200 的悬空结构，撤离仓仍在地表，玩家要自己上去；③ 三档的候选仍然只是「这一类 WDA 结构」，没有做专属 boss / loot；④ 实测：见下条。

### D-032 舱体与出生点贴到目标结构旁边，世界边界套在结构上
状态：`active`
理由：用户定（2026-12-14）。D-031 的实测暴露了真问题：白名单只决定「能不能长」，不决定「长在多近」——海档 `illager_galley` 最近命中 1122 格，走路单程四五分钟，30 分钟的钟撑不住。所以摆位必须由「结构在哪」决定，不是维度原点。
实现：`dimension/RaidPlacement`——`findNearestMapStructure`（半径 32 chunk，单个结构白名单）→ 生成结构区块取 `StructureStart` 的 bbox → 舱体柱 = `bbox.maxX() + 8`、`(minZ+maxZ)/2` → `WorldBorder.setCenter(结构中心)` + `setSize(512)`；`RaidPod.build(level, x, z)` 改成按柱坐标搭（AABB / `center()` / 出生点全部跟着走）。找不到结构时退回原点并 warn，舱体照建。
代价/已知缺口：① 进副本那一下要同步跑 locate + 结构区块生成 + 舱体区块生成，耗时按秒算（日志 `locate ... ms` / `structure chunk ... ms` / `pod ... chunk ms`），服务端会卡一下；② 空档结构悬在 y=200，舱体仍在地表，玩家还得自己上得去；③ 舱体摆在结构东侧，东侧是水/悬崖时舱体会悬空或泡水（`getHeight` 只保证顶到地表，不保证地形平整）。

边界改自适应（2026-12-14 用户：「边界是不是太大了」）：512 原来按最大结构（`mechanical_nest` 228 宽）留的余量，小结构一圈空地看着像没边界。现在 `size = max(结构外接盒最大边 + 96, 128)`，找不到结构仍用 512。按已有 bbox 算：`wishing_well` 16 → 128、`monastery` 54×84 → 180、`shiraz_palace` 144 → 240、`mechanical_nest` 228 → 324。要更紧只改 `RaidPlacement.BORDER_MARGIN`。
边距再压（2026-12-14 二次实测「还是有点大」）：`BORDER_MARGIN` 96 → **40**、`MIN_BORDER_SIZE` 128 → **80**。`illager_corsair`（bbox 63×48×31）那局的边界从 159 变 **103**。不能再随便往下压的原因：舱体中心坐在 `bbox.maxX() + 8`、半宽 4（东边缘 = bbox.maxX + 12），边距每侧只有 `BORDER_MARGIN / 2`，40 时舱体离墙 8 格；压到 24 时舱体几乎贴墙、玩家会被边界推挤。

边界同步补丁（2026-12-14 用户反馈「看不见墙」）：根因查到了——`javap -c` 反查 1.21.1 官方名 jar，`ServerPlayer` 字节码里对 `ClientboundInitializeBorderPacket` 的引用是 **0** 次，`ServerGamePacketListenerImpl` 也是 0。也就是说玩家被传进新维度时 vanilla **不会**补发边界；而我们的边界是在玩家进维度之前设的，那一刻维度里没人，`WorldBorder` 的变更包广播出去没人收——客户端就一直挂着默认的巨大边界（服务端照旧挡人，所以是「看不见的墙」）。
修法：新增 `dimension/RaidBorder`，进维度后（`RaidPortalMenu.startRaid` 传送 + `move` 之后）手动 `player.connection.send(new ClientboundInitializeBorderPacket(level.getWorldBorder()))`；每秒体检里 `ensureSynced` 兜底重登/换维度；日志 `border synced to <玩家>: size N center (x,z)` 可验证。
### D-034 副本档位改成按体量分，不再按海 / 陆 / 空
状态：`active`
理由：用户定（2026-12-14）。海陆空把「地形」当分类轴，代价全落在摆位上——海档要求原点附近有海（实测 `illager_galley` 最近命中 1122 格外）、空档结构悬在 y=200 而舱体还在地表；体量档只承诺这一局的规模，正好叠上 D-032 的自适应边界和 D-022 的限时，等于把「档位」变成难度旋钮。
阈值（用户不管、由我定，2026-12-14）：按实测水平外接尺寸最大边切，小 **≤100** / 中 **101–180** / 大 **≥181**。切点取在实测数据天然的空档上（100–103 之间只有一个 103，170–183 之间只有一个 174），不硬套整十。
候选（只用实测过尺寸的 13 个结构；来源 facts「WDA 实测」+ 日志实测）：
- 小 = `monastery` 54×84 / `undead_pirate_ship` 63×48 / `illager_corsair` 63×48 / `wishing_well` 16×16
- 中 = `bandit_village` 103×133 / `shiraz_palace` 144×144 / `illager_campsite` 174×159
- 大 = `bandit_towers` 167×183 / `thornborn_towers` 165×187 / `foundry` 192×187 / `mining_complex` 215×209 / `plague_asylum` 224×220 / `mechanical_nest` 228×227
落地：`RaidDungeon` 枚举改成 SMALL / MEDIUM / LARGE（lang id `dungeon.small|medium|large`），`RaidPortalMenu` 的 `BUTTON_SELECT_BASE` / `RaidPortalScreen` 行数不变，只改 id 和 lang；重编译 exit=0，jar 已拷入模板实例 `mods/`（2026-12-14，md5 与 build 一致）。
代价/已知缺口：① 只收了 40 个 WDA 结构里的 13 个，剩下 27 个等跑 probe 出 bbox 再按同一阈值往里加；② `heavenly_conqueror/rider/challenger` 是 y=200 悬空的，撤离仓还在地表（D-032 缺口），先不入池；③ 没实测进游戏验证三档选完能不能各自 locate（下一步）。
被否掉的路子：想不跑游戏、直接从 jar 里的 template_pool + structure nbt 静态重装 jigsaw 算外接尺寸（写了装配器，用 12 个实测值做验证）——不准，误差 -70%~+50%（`thornborn_towers` 仿出 51 实测 187、`shiraz_palace` 仿出 215 实测 144），原因是 vanilla 的碰撞/深度语义没法从数据反推干净。所以尺寸一律以游戏里实测为准。

边界提示（用户要求「离开边界时候需要提示」）：`RaidTimeoutHandler.warnBorder` 每玩家一个状态机（FAR / NEAR≤8 格 / OUTSIDE），只在状态切换时发一条聊天消息（`gui.dungeonmanager.border_near / border_outside / border_back`），不刷屏、也不跟每秒倒计时的 actionbar 抢位置。

### D-035 进副本改成「预建 → 飞船准备中 → 5 秒倒计时 → 传送」，取消空维度定时回收
状态：`active`（2026-12-14 已实现并实测通过）
理由：用户定（2026-12-14）。点「开始探索」后不盖遮罩屏，而是把维度预建（locate 结构 + 摆边界 + 搭舱体）塞进玩家自由行动的时间：屏幕显示「飞船准备中」，玩家该走走、该整理背包整理，关终端、离开基地都不影响，**不能反悔**；预建完成后提示「还剩 5 秒」倒计时，归零才传送；进本后短暂报幕「副本名-结构名」。空维度不再做每秒扫描回收——运行时维度懒加载、空着不占内存，统一在下次 `RaidDimensionFactory.create` 开头清扫（D-021 本来就是这策略，两套并一套）。
代价：① 磁盘不受控——D-019 遗留的 entities/poi 每局约 336K 没拦住，现在没人拆，堆积会比之前明显；② D-016「上限 5 删最旧」从备用路径变成**唯一**清理路径，那条至今没在游戏里真实触发过，得补测一次；③ 预建耗时由 locate 决定（实测 0.6–13.7 秒），玩家不知道要等多久，所以「飞船准备中」只能转圈/给不确定的进度，报秒数只报最后 5 秒；④ 「离开即销毁」（D-005）的实际口径从现在起是「下次进场时清」，不再有离开那一刻的即时销毁。
待改（按顺序）：`RaidTimeoutHandler.check` 删掉空维度回收分支，只留「有人 + 到点处死」；`RaidClock.begin` 从 `RaidDimensionFactory` 挪到玩家真正进本那一刻，准备期不算限时；`RaidPlacement.place` 的同步 locate 要么分片要么提前预扫，否则「自由行动」那几秒玩家是定格的（单机集成服务器主线程被占）；待进场请求的状态不能放 `RaidPortalMenu`（玩家关掉终端 Menu 就没了），得挂玩家身上。
已定（2026-12-14 用户）：**准备期玩家死亡就作废这一局**——不传送，已预建的维度留着等下次 `create` 清扫，不为此挂 `LivingDeathEvent`，在倒计时归零那一刻查一次 `player.isAlive()` / 是否还在线就够（跟 D-024「从简」同路子）；掉线按同一口径算作废。仍待定：同一玩家连点两次要锁，一人同时只能有一个待进场请求。

落地（2026-12-14 实测通过，证据日志见下）：`dimension/RaidPreparation` 一个类全包——`begin` 建维度（实测 130–190ms）+ 挂蓝色 boss 栏「飞船准备中」→ `SEARCHING` 一次 locate → `ASSEMBLING` 摆边界 + 下发 `RaidWallPayload` → `BUILDING` 搭舱（换 tick 做，让客户端先刷出文字）→ `COUNTDOWN` 5 秒 → `enter` 传送 → `ANNOUNCING` 延迟 30 tick 报幕（主标题「档位 · 结构名」，副标题「撤离仓已就位 · 限时 30:00」）。`RaidTimeoutHandler` 的空维度回收分支已删、`RaidClock.begin` 已从 `RaidDimensionFactory` 挪到 `enter`。
实测踩到的三个坑：① **倒计时不能按 tick 算**——前面 locate + 生成结构区块把 tick 拖住 11 秒，之后服务端补 tick，按 tick 算的 5 秒被瞬间跑完（实测 0.45 秒就传送了），改真实时间 `System.currentTimeMillis()` 才稳；② **`findNearestMapStructure` 的 radius 参数不限制返回距离**——传 4 也拿回了 183 区块外的结构，所以「拆成 8 次小搜索」是白拆，直接一次调用（monastery 4.0s / wishing_well 1.95s）；③ **舱体会被卸载吃掉**（见下）。
最大的坑：**准备期搭的舱体会在传送前消失**。维度里没玩家就没有区块 ticket，副本维度又拦了写盘（`MixinChunkMap.save` 返回 false），区块被卸载重建后运行时写入的方块整片消失——地形和结构按种子重生成反而还在，玩家看到的就是「地形正常、结构正常、能交互，就是没有撤离舱」。自检在搭完的同一 tick 读回是 `smooth_stone`，7.5 秒后再读就是 `air`。修法：`enter` 里传送前再读一次出生点脚下方块，是 air 就当场补搭（实测补搭只要 0.5 秒，玩家一落地就有 ticket 不会再丢）。

### D-033 边界改成「软边界」：不挡人、越界递增扣血、只在近处才画一层淡墙
状态：`active`
理由：用户 2026-12-14 定。原版 `WorldBorder` 三条都不合要求——会真的挡住玩家（要能越过去）、画的是会动的条纹贴图（「太花、晃眼」）、也没法定制「只在近处显示」。所以边界拆成两件事：服务端一个逻辑方框（`RaidBoundary`）+ 客户端一层自己画的墙。
实现：
- `dimension/RaidBoundary`：`Rect(centerX, centerZ, halfSize)` 按维度存（`Map<ResourceKey<Level>, Rect>`），只回答「离边界多少格」，不碰原版 border。
- 扣血：`RaidTimeoutHandler.damageOutside` 每秒一次，界外第 1 秒 1 点、之后每秒 +0.5、封顶 20/秒，回界清零；伤害类型 `minecraft:generic`（护甲能减），死亡提示 `death.dungeonmanager.raid_boundary`（「被副本边界吞噬了」）。日志 `outside raid area for N s, X damage/s`（每 5 秒一条）。
- 提示：只有「出界瞬间」和「回界瞬间」各一条聊天消息，靠近不提示（`gui.dungeonmanager.border_outside / border_back`）。
- 墙：自定义 payload `net/RaidWallPayload`（centerX/centerZ/halfSize）→ 客户端 `ClientRaidWall` 存 → `client/RaidWallRenderer` 在 `RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS` 用 `RenderType.debugQuads()` 画四个竖面；离边界 24 格内才画，alpha 随距离线性升到 0.30，淡青、静态。
- 进副本时 `PacketDistributor.sendToPlayer` 下发一次；payload 注册在 `DungeonManager.registerPayloads`（`RegisterPayloadHandlersEvent`）。
代价/风险：① 渲染没在游戏里看过，颜色/透明度/可见距离都要按实际画面调；② `debugQuads` 是否带深度测试未验证，若看到墙穿地形就得换自定义 RenderType；③ 边界不再限制活动范围，玩家能跑到几千格外（区块生成开销），目前只靠扣血压着；④ 构建 classpath 补了 `joml-1.10.5` 和 `netty-buffer/netty-common 4.1.97`（渲染和 payload 编译需要）。

### D-033 修：一进副本就被边界扣血扣死（2026-12-14）
现象：进 `raid_1`（`undead_pirate_ship`）8 秒后「被副本边界吞噬了」。
日志证据：`locate ... -> -736, 0, 848` / `bbox 63x48x31, pod column (-666, 863), area center (-736, 848) size 103` / `outside raid area for 5 s, 3.0 damage/s` → 死亡。
根因：**`findNearestMapStructure` 返回的是结构起点那个 chunk 的坐标，不是结构外接盒中心**。这局的船整片铺在起点以东：bbox `minX=-737 / maxX=-674`，真实中心 x ≈ -706；拿起点当中心 → 区域东边界只到 `-736+51=-685`，而舱体在 `-666`，**在区域外 19 格**。玩家一落地就在界外，每秒扣血递增，8 秒死。
修法：① 区域中心改用 `((minX+maxX)/2, (minZ+maxZ)/2)`；② 兜底一：算完直径后检查舱体是否在区域内，不够就按 `2*(舱体偏移 + POD_GAP)` 往外扩并 warn；③ 兜底二：`RaidTimeoutHandler.damageOutside` 开头先判 `RaidPod.contains(...)`，舱体永远免伤——摆位再错也不会一进门就掉血。
教训：任何「以结构为锚点摆东西」的代码都不能信 locate 返回的坐标，一律用 `StructureStart.getBoundingBox()`。

### D-036 撤离要交货：条件按副本设定，且必须保证打完能凑够
状态：`active`（第一个副本 `illager_corsair` 参数已定稿；条件系统已实现并编译通过，未进游戏实测）
理由：用户 2026-12-14 定。「活着上飞船」不够，撤离要收通行费——每局按该副本能出的珍贵物资或生物设定条件，且保证这一局打完一定凑得够；不能靠随机 loot 赌脸。配套要求：现在的体量三档分类太干巴，副本要逐个精调，不是整批套同一套参数。
技术事实（决定能做到什么程度，来源见 `facts.md`「WDA 每个结构的箱子与产出」）：随机 loot 表每张都有 `empty` 条目和权重，最坏一箱空手，所以「交 3 个指定物品」永远是概率不是保证；能 100% 保证的只有「件数/总量门槛」和「我们 mod 自己预置的东西」两类。
实现口径（2026-12-14 用户定三类，见 `raid-pool-tuning.md`「撤离条件：三类」）：条件分**提交**（背包够数→扣掉→放行，当通行费）、**携带**（够数就放行不扣，当「拿到过」的证明）、**击杀**（本副本维度内敌对生物击杀计数）；每副本从三类里挑着配，三类之间是**或**的关系，满足任意一条即放行。配法原则：提交只给每箱期望高的常见货（火药/铁锭/钻石），携带只给稀有感强但概率低的货（骷髅头/下界合金碎片/经验瓶/金苹果/药水），击杀只给有敌对刷怪笼的副本（`monastery`/`illager_campsite`/`kisegi_sanctuary` 三个无笼，不能设）。交货动作放在撤离仓 UI 里，先装货再起 10 秒读条（D-028 的压力保留）。
代价：条件一旦按副本写死，池子里每加一个结构都要配一张条件表；击杀要求要挂 `LivingDeathEvent` 按维度+玩家计数（跟 D-024「不挂死亡事件」不冲突，那条只是说失败判定不用挂），等于多一处状态要清；限时 30 分钟对不同体量副本不公平，可能要跟着改成按档位给时长。

落地（2026-12-14）：**第一个副本 `illager_corsair` 定稿** —— 限时 10 分钟、边界余量 40、击杀掠夺者 10 / 提交火药 25（图腾那条用户第二轮试玩后取消）。两轮都是用户实测调的：第一轮按概率压到「掠夺者 2 + 火药 12」，实测一局 12 只掠夺者、木桶火药量足，第二轮直接上调到 10 / 25。
代码：`RaidSpec` 加 `requirements` 字段（`POOL` 里逐副本配）、`RaidRequirement`（KILL / SUBMIT / CARRY）、`RaidObjectives`（击杀计数 + 背包校验 + 提交扣除 + 维度绑 spec）、`RaidExtraction.start` 条件不满足就不起读条并把缺什么念出来、`ServerEvents.onLivingDeath` 记击杀、`/dungeon status` 看进度。编译 exit=0，jar 已拷入模板实例。
**改判**：上面「三类之间是或」作废——用户实际给 `illager_corsair` 配的是三条全要（且）。现在的实现就是且。
**难度分级（2026-12-14 用户新提，接在 D-034 的体量档之后）**：用户给调完的副本打了一个人工难度分，刻度 **10 分制**（用户 2026-12-14 定，先按 10 分算）。已进代码：`RaidSpec` 加 `difficulty` 字段（0 = 未评），终端「调试通道」那行显示成 `名字 [3/10] 20:00`。已评的：`illager_corsair` = 3、`undead_pirate_ship` = 3、`bandit_village` = 3。调试这个副本本身到此收尾：2026-12-14 20:39 那局实测走完完整流程（进本 → 击杀 + 交火药 25 → `met extraction requirements (consumed 25 items)` → 读条 → `extracted`）。

**第二个副本 `undead_pirate_ship` 条件已定（2026-12-14 用户）**：限时 10 分钟、边界余量 40，四条且——提交火药 20 + 铁锭 5、携带末影之眼 2、击杀骷髅 15。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署。⚠️ 我的异议记录在案：末影之眼每箱期望 0.036，一局凑到 2 个的只有 4–10% 的局，这条会让大半局白打，替代方案是钻石×3（每箱 0.79）。**这个异议没实测验证过，算数据推算不是实测。**
**第三个副本 `bandit_village` 已定（2026-12-14 用户）**：限时 **20 分钟**、边界余量 40、**难度 3**、击杀疣猪兽 15、提交铁锭 16 + 金锭 8。另加一个新机制：**时间从黄昏走到午夜、午夜钉住**（用户原话「时间可以允许稍微走一走，只要不被玩家感知到」）——进本设 `TIME_DUSK` 13000（入夜、怪能刷），时间照常流逝，涨过 `TIME_MIDNIGHT` 18000 就压回 18000。
实现口径：`RaidSpec` 加两个字段 `entryTime`（进本设定值）/ `holdTime`（回卷点），都 <0 = 不锁时间；`RaidPreparation.enter` 传送后 `setDayTime(entryTime)`；`RaidTimeoutHandler.holdTime` 每秒取 `floorMod(dayTime,24000)`，低于 entry 拉回 entry（防 `/time set day`），高于 hold 拉回 hold——每次最多回退 20 tick，天空看不出跳。**不用 `gamerule doDaylightCycle=false`**：GameRules 是主世界那一份共享的，关掉会把玩家正常世界的日夜循环一起停掉（1.21 vanilla 事实，但「共享」这条没在本机实测）。
时间账：13000 → 18000 是 5000 tick ≈ 4 分 10 秒，一局 20 分钟里前 4 分钟天色在变暗，剩下 16 分钟恒定全黑。
编译 exit=0、jar 已部署（md5 `6d2467aba9ad2e6fa46b5fc13268f524`）。**时间流逝的观感、20 分钟够不够、猪村夜里的刷怪量，都还没进游戏实测。**

**第四个副本 `shiraz_palace` 已定（2026-12-14 用户）**：限时 **45 分钟**（用户定，池里第一个超过默认 30 的）、难度 **4**、边界余量 40、不锁时间；条件三条且：击杀尸壳 30 + 提交钻石 12 + 携带喷溅药水 2（草案条件，我提的，击杀挑尸壳是因为 4 个尸壳笼是池里最多的单类笼）。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `a6e8d1e8`）。45 分钟够不够搜完 122 箱上界、三条条件实际凑得齐不齐，游戏内实测。
**第五个副本 `illager_campsite` 已定（2026-12-14 用户）**：限时 30 分钟、**难度 1**（用户定，全池最低）、边界余量 40、不锁时间；击杀不设（0 刷怪笼）、提交不设（货薄），条件只剩 **携带铁锭 ×4**（铁剑 ×1 用户不要了，弩 ×1 此前已废：WDA 静态实体主手掉率 0.0）。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `1c9637b1`）。
**合并挂起（用户 2026-12-14：先不合并）**：campsite「太小了」后用户考虑与另一个掠夺者小结构合并一局。候选数据（`wda_loot.json`）：只有 illager_fort 值得合（46 箱 / 4 洞穴蜘蛛笼 / 4 静态掠夺者系，掠夺者系最肥）；galley 11 箱水上、windmill 14 箱 0 笼、merchant_campsite 9 箱无怪都太薄。合并口径：白名单本来就是 `Set`，两结构一起放行都生成，舱体 / 边界跟主结构 fort 走；前置是 fort bbox 实测 + 两结构同框 locate 未验。**用户定先不合并**，campsite 以难度 1、携带铁锭 ×4 单结构走，想合再按此重启。
**第六个副本 `bandit_towers` 已定（2026-12-14 用户）**：大档第一个，167×183、93 箱单箱 41.6 件、7 笼（骷髅6/卫道士1）+ 烟花机关笼（非怪不计击杀）。**限时 50 分钟**（用户定，池里最长）、边界余量 40、不锁时间、**难度 4**（用户定）；条件：击杀骷髅 30 + 提交铁锭 30 + 提交金锭 20（不设携带——货全铁金无稀有感）。金锭 20 是全条件里最紧的一条（3.59/箱，开 6 箱期望才 21）。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `27e4c589`）。
**第七个副本 `thornborn_towers` 已定（2026-12-14 用户）**：大档 165×187、池 25 箱单箱 22.6 件、7 笼（骷髅5/幻翼/女巫），唯一稳定出经验瓶的塔。**限时 45 分钟**、边界余量 40、不锁时间、**难度 3**（用户试玩后定）；条件：击杀骷髅 30 + **提交绿宝石 12**（用户要求上调：每箱期望 1.535＝木桶 0.74 / rooms 3.27 / top_rooms 5.0 / top_treasure 2.75 按 19/2/3/1 箱加权；开 7-8 箱期望 11-12，12 接近均值）+ **提交铁锭 20**（4.815/箱，开 7-8 箱期望 34-39）；**携带经验瓶 4 那条用户 2026-12-14 取消**（原话：附魔之瓶先不要了，就犄角旮旯藏起来一点——经验瓶留在塔里当稀有掉落，不设条件）。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `14b1020e`），`DEBUG_TARGET` 指到它。**木桶已计入**：25 个容器里 19 个是木桶（绿宝 0.74/桶、铁 4.29/桶），加权就是 1.53/4.81；只开木桶 7-8 个绿宝期望才 5-6，绿宝 12 得靠 rooms/top_rooms。
**第八个副本 `foundry` 已定（2026-12-14 用户）**：大档 192×187、池 13 箱单箱 18.6 件、8 笼 6 种（岩浆怪2/凋灵骷髅2/烈焰人1/猪灵蛮兵1/疣猪兽1/幻翼1），箱少货硬。**限时 35 分钟**、边界余量 40、不锁时间、**难度 4**（用户定）；条件：击杀岩浆怪 40（2 笼，上限 230）+ **提交金矿 64**（用户试玩一把光开箱金矿就 64+64+5＝133，原 20 太便宜）+ **提交钻石 16**（同一把拿了 15 钻 + 15 钻块）+ 携带下界合金碎片 2（0.96/箱）。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `14b1020e`），`DEBUG_TARGET` 指到它。⚠️ 实测 133 金矿超过 13 箱池的期望 88（6.78×13）——单局开箱数比「池箱数×0.3」假设高得多（或结构里还有别的矿源），门槛与池期望的换算要多留实测修正。
**第九个副本 `mining_complex` 已定（2026-12-14 用户）**：大档 215×209、池 191 箱单箱 5.9 件（其中 147 个是木桶）、7 笼（骷髅6/卫道士1）。池里箱子最多也最薄（铁锭 0.375/箱、钻石 0.233/箱），箱子货撑不起提交门槛，主力得靠挖矿。**限时 60 分钟**（池里最长）、边界余量 40、不锁时间、**难度 3**（用户定）；条件：击杀骷髅 20（上限 403）+ 携带钻石 4。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `49885a72`）。
**第十个副本 `plague_asylum` 已定（2026-12-14 用户）**：大档 224×220、池 26 箱单箱 27.8 件、5 笼（骷髅2/凋灵骷髅1/女巫1/尸壳1）+ 唤魔者尖牙机关笼（非怪不计）。药剂主题（有专属 potions 表），唯一「药水」能当凭证的副本。**限时 40 分钟**、边界余量 40、不锁时间、**难度 3**（用户定）；条件：击杀尸壳 25（1 笼，上限 576）+ **提交铁锭 64** + **提交钻石 5**（用户定，从 16 降下来）+ 携带药水 2（potion 0.142/箱 + splash 0.071/箱）。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `5f04b6b0`），`DEBUG_TARGET` 指到它。
**第十一个副本 `mechanical_nest` 已定（2026-12-14 用户）**：大档 228×227、池 90 箱单箱 28.9 件（模板 160 个，池里最多）、5 笼（骷髅3/僵尸1/凋灵骷髅1/劫掠兽1）+ 6 个药水机关笼（非怪不计）。金苹果全池最高频：金锭 5.51 / 铁锭 4.91 / 红石 3.81 / 钻石 3.43 / 金苹果 1.84（每箱）。**限时 70 分钟**（池里最长）、边界余量 40、不锁时间、**难度 4**（用户定）；条件：击杀骷髅 30（3 笼，上限 302）+ 提交钻石 8（3.43/箱）+ 携带金苹果 4（1.84/箱）。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `54953c42`），`DEBUG_TARGET` 指到它。
**`monastery`（修道院）不加入匹配池（2026-12-14 用户定：先留着，不加入匹配池）**：已从 `RaidSpec.POOL` 移出，结构还在 jar 里；`/dungeon test monastery` 仍可临时进（`byId` 找不到会给默认 30 分钟 / 40 余量 / 无条件）。
**第十二个副本 `keep_kayra`（创世神殿）已定（2026-12-14 用户）**：池外候选转正，中档（主模板 163×163）、池 84 箱单箱 30.2 件、9 笼（骷髅7/凋灵骷髅1/史莱姆1）。金锭 8.72 / 铁锭 4.72 / 绿宝石 4.08 / 钻石 3.50 / 经验瓶 1.58（每箱）。**限时 70 分钟**、边界余量 40、不锁时间、**难度 4**（用户定）；条件：击杀骷髅 30（上限 253）+ 提交金锭 64 + 提交钻石 16 + 携带经验瓶 4。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `a6a72047`）。
**第十三个副本 `kisegi_sanctuary`（奇迹圣所）已定（2026-12-14 用户）**：池外候选第二个，中档（主模板 125×125）、池 138 箱单箱 11.5 件、**12 个试炼刷怪笼**（`trial_spawner`，用户指出、scan 当时漏了；骷髅5/凋灵骷髅4/蜘蛛2/洞穴蜘蛛1，骷髅合计 39 只/次）。金锭 1.32 / 经验瓶 1.15 / 绿宝石 1.02 / 钻石 0.49（每箱；面包 2.6、胡萝卜 0.9 最多）。**限时 60 分钟**、边界余量 40、不锁时间、**难度 4**（用户定）；条件：击杀骷髅 20（试炼笼 39 只封顶）+ 提交金锭 16 + 提交绿宝石 8 + 携带经验瓶 4。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `dc71ebc9`）。试炼笼战利品（`loot_table/spawners/kisegi_sanctuary/kisegi_sanctuary_normal|ominous`）：normal 每笼必掉试炼钥匙×1 + 箭/经验瓶/熟鸡肉/面包/烤马铃薯/再生·迅捷药水；ominous 多一档钻石 20%/铁 40%/金 40% + 金苹果/金胡萝卜 + 不祥试炼钥匙×1。
**第十四个副本 `illager_fort`（灾厄要塞）已定（2026-12-14 用户）**：池外候选第三个，模板 21 个拼装（单块最大 32×43×27，整体尺寸未实测）、池 46 箱单箱 18.6 件（木桶 30/treasure 8/normal 6/fortress_small 2）、4 个洞穴蜘蛛笼（上限 346），静态实体 唤魔者/幻觉师/掠夺者/卫道士 各 1。金粒 6.36 / 铁锭 3.12 / 经验瓶 1.89 / 烟花 1.29 / 金锭 1.23 / 火药 1.14 / 绿宝石 1.14 / 钻石 0.52（每箱）。**限时 40 分钟**、边界余量 40、不锁时间、**难度 4**（用户定）；条件：击杀洞穴蜘蛛 30 + 提交铁锭 24 + 提交绿宝石 8 + 携带经验瓶 4。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `8dc9dc00`）。
**第十五个副本 `bathhouse`（祸水澡堂）已定（2026-12-14 用户）**：池外候选第四个，小档（模板最大 31×31）、池 91 箱单箱 13.2 件（木桶 69/normal 22）、2 个敌对笼（尸壳1 上限 86 / 骷髅1 上限 72；另有 1 个青蛙笼不算）。面包 2.0 / 胡萝卜 1.66 / 甜菜根 1.5 / 苹果 1.5 / 铁锭 1.32 / 南瓜派 1.0 / 金锭 0.88 / 蘑菇煲 0.83（每箱）。**限时 35 分钟**、边界余量 40、不锁时间、**难度 4**（用户定，用户说这个熟）；条件：击杀尸壳 25 + 提交铁锭 16 + 提交金锭 8 + 携带药水 2（药水 0.11/箱，期望 1.6，得碰运气）。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `c5eddb1c`）。
**第十六个副本 `coliseum`（斗兽场）已定（2026-12-14 用户）**：小档 32×32×32、0 箱（没箱子，靠打）。中心 1 个幻翼刷怪笼（SpawnCount 2、延迟 11420 tick ≈9.5 分钟一批），刷「骑幻翼的带甲角斗士骷髅」，角斗士骷髅带 `DeathLootTable dungeons_arise:entities/gladiator_loot`（1-3 roll：钻石 8-12 权重3 / 绿宝石 8-16 权重2 / 铁锭 8-24 权重6 / 金锭 4-16 权重3）。**限时 15 分钟**、边界余量 40、不锁时间、**难度 3**（用户定）；条件：击杀幻翼 2 + 击杀骷髅 1。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `823ee541`）。
**`illager_castle`（灾厄城堡）不要了（2026-12-14 用户定）**：没有 `worldgen/structure/illager_castle.json`，2.1.68 刷不出来，用户直接弃。
**第十七个副本 `aviary`（幻梦塔楼）撤回（2026-12-15）**：它只在末地群系生成（`has_structure/aviary_biomes` 只有 `minecraft:end_midlands` / `minecraft:end_highlands`），而副本维度用的是主世界 multi-noise 群系源（`NoiseGeneratorSettings.OVERWORLD`），永远生不出末地群系 → `locate dungeons_arise:aviary` 在副本维度里必然 not found（日志：`locate dungeons_arise:aviary -> not found`，pod 退回 (0,0)），世界里根本没有塔楼，玩家没法找。已从 `RaidSpec.POOL` 撤回（连同 lang），`DEBUG_TARGET` 退回 `coliseum`。要收编末地专属结构得另做末地群系副本维度（`TheEndBiomeSource` + `NoiseGeneratorSettings.END`），属于另一件事。
**第十七个副本 `greenwood_pub`（绿荫酒吧）已定（2026-12-15 用户）**：aviary 撤回后换的主世界候选。模板最大 31×48×31（小档）、群系 tag 有 dark_forest / sunflower_plains / #is_forest（主世界群系维度可 locate）、池 60 箱单箱 8.2 件（normal 6 / barrels_normal 16 / barrels_hallways 38，54 个是木桶）、2 个敌对笼（骷髅1 SpawnCount 4 / 200–800 上限 86；僵尸1 上限 86）、静态实体 村民 18 / 展示框 2 / 卫道士 2。玻璃瓶 2.25 / 铁锭 1.29 / 金锭 1.10 / 药水 0.46 / 闪烁的西瓜片 0.38 / 发酵蛛眼 0.37 / 绿宝石 0.34（每箱）。**限时 23 分钟**（先报 18，随即改 23）、边界余量 40、不锁时间、**难度 3**（用户定）；条件：击杀骷髅 20 + 击杀僵尸 20 + 提交铁锭 32 + 提交金锭 16 + 携带药水 4。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `92759d14`），`DEBUG_TARGET` 指到它。
**第十八个副本 `illager_windmill`（灾厄磨坊）已定（2026-12-15 用户）**：模板最大 48×32×34（小档）、群系 tag plains / meadow / sunflower_plains（主世界群系维度可 locate）、池 14 箱单箱 32 件（treasure 3 / barrels 11）、**无刷怪笼（0 个）**、静态实体 僵尸村民 10（只在 field_0..4 五个 terrain_matching 小片里）/ 掠夺者 2 / 卫道士 1 / 女巫 1。金粒 11.0 / 铁锭 6.46 / 绿宝石 5.0 / 煤 2.05 / 小麦 1.31 / 线 1.18 / 火药 1.17 / 金锭 0.86 / 红石 0.52（每箱）。**限时 20 分钟**（用户先说 25 多了）、边界余量 40、不锁时间、**难度 2**（用户定）；**僵尸村民不悬赏**（户外乱跑，用户定）。条件：击杀掠夺者 2 + 提交铁锭 24 + 提交绿宝石 16 + 携带金粒 16（用户说收费贵凑不够，提交/携带从 48/32/32 减半）。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `078c5622`），`DEBUG_TARGET` 指到它。
**第十九个副本 `infested_temple`（蚀败之楼）已定（2026-12-15 用户）**：模板最大 101×181×101（中档）、群系 tag #is_taiga / #is_hill（主世界群系维度可 locate）、start_height -32（地下）、池 12 箱单箱 11.0 件（normal 5 / garden 2 / table 2 / forge 1 / supply 1 / bookshelf 1）、**5 个试炼刷怪笼**（0_ominous 洞穴蜘蛛 normal 2 / ominous 20；1_spider 洞穴蜘蛛 8 / 12；2_spider 蜘蛛 5 / 8；3_skeleton 骷髅 4；4_wither_skeleton 凋灵骷髅 4；normal 合计 洞穴蜘蛛 10 / 蜘蛛 5 / 骷髅 4 / 凋灵骷髅 4）+ 3 个 vault（要试炼钥匙 / Treasure Key / 不祥钥匙）。面包 4.5 / 绿宝石 1.73 / 金锭 1.03 / 金胡萝卜 0.67 / 铁锭 0.46 / 钻石 0.13（每箱）。**限时 60 分钟**、边界余量 40、不锁时间、**难度 4**（用户定）；条件：击杀洞穴蜘蛛 8 + 击杀骷髅 4 + 提交绿宝石 12 + 提交金锭 8 + 携带金胡萝卜 4。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `e78d9c8c`）。
**第二十个副本 `scorched_mines`（焦黑矿井）已定（2026-12-15 用户）**：模板最大 25×26×25（小档）、start_height -14（地下）、群系 tag desert（主世界群系维度可 locate）、池 23 箱单箱 6.2 件（barrels 7 / housing 7 / treasure 4 / normal 3 / hub 2）、3 个敌对笼各 1（凋灵骷髅 SpawnCount 5 / 100–240 上限 318；骷髅 4 / 160–300 上限 188；尸壳 6 / 100–200 上限 432）。金锭 1.58 / 铁锭 0.97 / 钻石 0.64 / 金苹果 0.45 / 铁镐 0.44 / 锁链胸甲 0.33 / 猪排 0.33 / 下界合金碎片 0.18 / 凋灵骷髅头 0.07（每箱）。**限时 45 分钟**、边界余量 40、不锁时间、**难度 3**（用户定）；条件：击杀尸壳 30 + 提交金锭 24 + 提交钻石 8 + 携带金苹果 2。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `421c8061`）。
**第二十一个副本 `mushroom_mines`（蘑菇矿山）已定（2026-12-15 用户）**：模板最大 32×32×32（小档）、start_height -8（地下）、群系 tag #is_forest（主世界群系维度可 locate）、池 44 箱单箱 13.0 件（全是通用矿井表 mines_treasure_small 37 / medium 5 / big 2）、**无刷怪笼**、静态实体 骷髅 1 / 僵尸 2。铁锭 2.8 / 煤 2.76 / 铁矿 2.27 / 烤马铃薯 1.26 / 金锭 0.9 / 红蘑菇 0.81 / 棕蘑菇 0.61 / 金矿 0.45 / 黏液球 0.36 / 钻石 0.26 / 绿宝石 0.08（每箱）。**限时 30 分钟**、边界余量 40、不锁时间、**难度 3**（用户定）；条件：击杀僵尸 2 + 提交铁锭 48 + 提交金锭 12 + 携带钻石 2。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `d648bc8a`），`DEBUG_TARGET` 指到它。
**第二十二个副本 `mushroom_house`（蘑菇小屋）已定（2026-12-15 用户）**：模板最大 31×31×31（小档）、start_height 0（地表）、群系 tag #is_forest、池 20 个箱子里的 18 个有表（barrels 9 / treasure 6 / normal 3，单箱 11.1 件；另 2 个箱子表不存在：mushroom_house_barrel 1、mushroom_village_weaponry 1 → 空的）、3 个敌对笼（猪灵蛮兵 2 各 86 / 猪灵 1 86）。铁锭 2.57 / 青金石 2.24 / 金锭 0.83 / 骨头 0.61 / 铁栏杆 0.47 / 书 0.45 / 箭 0.39 / 铁剑 0.27 / 绿宝石 0.23 / 黏液球 0.21 / 末影珍珠 0.09（每箱）。**限时 10 分钟**、边界余量 40、不锁时间、**难度 2**（用户定）；**条件砍到原来的 1/4**（用户：要求太高、不好凑）：击杀猪灵蛮兵 5 + 提交铁锭 8 + 提交青金石 6 + 携带末影珍珠 1。已写进 `RaidSpec.POOL`、编译 exit=0、jar 已部署（md5 `631ff871`）。

**2026-12-15 批量定稿（第 23–31 个 + 排除项，用户一次给完）**：
- 第 23 `abandoned_temple`（废弃寺庙）：14 分钟 / 难度 3 / 不锁时间；击杀幻术师 1 + 击杀骷髅 2（用户 2026-12-15 从 4 改成 2，跟数据里的静态 2 只对齐）+ 提交铁锭 10 + 提交钻石 3。
- 第 24 `fishing_hut`（渔夫小屋）：5 分钟 / 难度 2 / **固定夜晚**（18000 钉住）；提交生鳕鱼 5（用户说 fish×5，按 cod 算）。
- 第 25 `heavenly_challenger`（天际挑战者战舰）：20 分钟 / 难度 4 / **固定夜晚**；携带下界合金碎片 1（0.82/箱，用户定 1 个）。悬空 y=200，撤离仓还在地表（D-032 缺口）。
- 第 26 `heavenly_conqueror`（天际征服者战舰）：20 分钟 / 难度 4 / **固定夜晚**；击杀凋灵骷髅 20（2 笼，上限 173，用户「杀几个怪物得了」）。悬空。
- 第 27 `heavenly_rider`（天际骑士团战舰）：18 分钟 / 难度 4 / **固定夜晚**；提交金锭 16 + 钻石 4（用户「提交一点金和钻石就行」）。悬空。
- 第 28 `illager_galley`（灾厄桨帆船）：10 分钟 / 难度 2 / 不锁时间；提交火药 8（用户「交点火药得了」）。
- 第 29 `jungle_tree_house`（丛林树屋）：15 分钟 / 难度 2 / 不锁时间；提交恼鬼盔甲纹饰锻造模板 1（minecraft:vex_armor_trim_smithing_template）。来源：barrels 箱第 2 池 3 选 1 抽林地府邸表、该表 50% 出模板 → 每个 barrels 箱 1/6，7 个全开约 72%。
- 第 30 `mushroom_village`（蘑菇村落）：20 分钟 / 难度 3 / 不锁时间；提交金锭 10（3.52/箱）。
- 第 31 `small_blimp`（小气艇）：15 分钟 / 难度 2 / 不锁时间；提交红石 10（4.8/箱）。
- **不进池**：`ceryneian_hind`（一个骨架 + 一个箱子，用户当场景，后续考虑加 boss）、`lighthouse`（啥也没有，后续当布景）、`merchant_campsite`（是个小村庄）、`typhon`（水下骨架，啥也不是）、`giant_mushroom`（用户进去没找到刷点，先放着）。

### D-037 界面文案按「状态 + 信息」写，不用祈使句催玩家
状态：`active`
理由：用户 2026-12-14 提「AI 的界面文案总爱加解释，画蛇添足」，并点名 `extracting`「撤离中，别停」恶心。判断依据是界面文案的老规范（见 `facts.md`「界面文案规范」）：微软《User Interface Text》的 `don't explain the obvious` / `What doesn't add subtracts`，GOV.UK 的「帮文别写 This is the total cost，写 Total cost」。三条判据：删掉这句用户会不会做错事（不会就删）、删完还通不通（通就留删掉的版本）、能不能只留名词。
具体：「别停」不只是味儿，还是**错的**——D-028 定的是「站着不动也能读完，只要不出舱」，那句把真约束（别出舱）盖掉了。改成带秒数的 `撤离中 %s 秒`，boss 栏每秒更新一次（只在秒数变化时 `setName`，别每 tick 刷包），秒数上取整（剩 1 tick 也显示 1 秒）。
代价：boss 栏多一个每秒发包；「别停」那种有温度的句子以后都不用了，界面会偏冷。用户明确说准备期那两段文字**保留**、有点变化也好（原「飞船准备中」→「正在装配撤离舱…」），不是所有冗余都要砍。
落地（2026-12-14 二改，用户圈定范围后全量过了一遍玩家可见文案）：术语统一到**「撤离舱」**（原「传送舱装甲/观察窗」「撤离仓」「撤离通道」「飞船」五种叫法，`pod_hull`/`pod_glass` 方块名一起改）；准备期 boss 栏第一段「飞船准备中」→**「检索目标中」**，舱体搭完那条不再退回准备中（原先进 `build` 结尾把名字设回 `preparing`，玩家看到装完又回头），改用新键 `pod_ready`「撤离舱已就位」；任务清单标题「—— 撤离条件（N 条全要完成）——」→「撤离条件 · N 项」并删掉末尾那句「（进度一直显示在快捷栏上方）」；`border_outside`「已经越界，往回走」→「已经越界」，`border_back`→「已回到副本内」；三档名「小 · 短局 / 中 · 常规 / 大 · 长局」→「小 / 中 / 大」，三条 hint 重写成不同句式；`requirements_met` 从「条件已满足，交出 N 件」改成**「已提交：火药×25」**——`RaidObjectives.consume` 返回 `record Consumed(int total, List<Component> lines)` 带出每项实际扣掉的件数，不再只报总数；删死键 `status`（无引用）和 `border_near`（无引用，内容还跟 D-033 的软边界矛盾）；`arrived_hint` 从「撤离舱已就位 · 限时 %s」砍成「限时 %s」——那句跟准备期 boss 栏的 `pod_ready` 重复，进本又说一遍。编译 exit=0，jar 已部署（md5 `8b8f52215c3e0411f491916ba8171d0f`）。**全部未进游戏实测**，渲染和字宽待看。
**调试通道保留**（用户 2026-12-14 定，测试期还要用）：终端 UI 那行「调试通道 · <结构 id> [难度/10] 时长」、`/dungeon test|target|status` 都不加权限检查、不隐藏，正式发版前要处理。

### D-038 结构名在界面里用译名，不自造译名（2026-12-14 用户定）
状态：`active`
理由：用户「这一堆英文我也记不住」，要求界面和讨论都用中文译名；又补一句「你别自己瞎翻译嗷」。
译名来源（按优先级）：WDA 自带 `assets/dungeons_arise/lang/zh_cn.json` 的探险家地图名 / 进度描述；它没覆盖的用 MC百科词条。对照表在 `raid-pool-tuning.md`「中文译名对照」，全量 29 个结构的 zh_cn 名在 `wda_zh_names.json`。
落地：`RaidSpec.nameKey()` → `gui.dungeonmanager.raid.<id>`，`nameComponent()` = `Component.translatableWithFallback(key, displayName())`；`zh_cn.json` / `en_us.json` 各加 12 条；终端调试通道行、`/dungeon target|status|test` 的提示改为译名（`/dungeon test <id>` 的参数仍是英文 id）。编译 exit=0，jar 已部署（md5 `134e08c2`），未进游戏实测。
遗留：① `plague_asylum` 两份来源不一致——WDA zh_cn 叫「瘟疫疯人院」，MC百科叫「瘟疫避难所」，先用了 WDA 的；② `mining_complex` 没有任何中文译名（WDA zh_cn 缺、MC百科也是英文），界面暂留 "Mining Complex"，名字等用户定。

### D-039 雄伟地形选型口径：可以抬世界高度，不接受新增群系
状态：`active`
理由：用户 2026-12-15 定（「世界高度抬高我不介意，不要新群系就行」）。WDA 结构的群系门槛 tag 是按原版群系写的，加群系的地形 mod（Terralith、Continents）会把结构分布搅乱，排除；只改噪声、不动群系源的才在考虑范围——Tectonic（MIT，1.21.1 数据包/NeoForge 版）和原版自带的 `minecraft:amplified`。
代价/口径：世界高度抬高本身不是否决理由，但抬高度要连 `dimension_type` 一起改（`RaidDimensionFactory` 取的是 `minecraft:overworld` 这个 dim type holder，若 mod 覆盖它，副本维度跟着变）；dungeon-manager 里没有写死的 y 常量（墙用 `getMinBuildHeight/getMaxBuildHeight`，舱体用 `getHeight(WORLD_SURFACE)`），高度变化不挡代码。
排除记录：`FT's Geology` 虽然抬高度到 960 / 不改群系，但它是 Java 代码生成器（jar 里无 worldgen 数据文件），没法按副本挂 noise settings；且 Modrinth 标 GPL-3.0 而 jar 内 `mods.toml` 写 MIT，两处对不上，先不用。

落地（2026-12-15 首试，全局装法）：`tectonic-3.0.28-neoforge-21.1.jar` + 必需依赖 `lithostitched-1.8.1-neoforge-21.1.jar` + `apollib-1.2.0-neoforge-21.1.jar`（Tectonic 自己 jarjar 带 apollib 1.1.6，但 Lithostitched 1.8.1 要求 ≥1.2.0，所以单独补 1.2.0）拷入模板实例 `mods/`，staging 在 `mcpack-dev/terrain-staging/`。Tectonic 打的是 `resourcepacks/tectonic/data/minecraft/worldgen/noise_settings/overworld.json`，属于**全局覆盖 overworld 噪声**，所以所有引用 `NoiseGeneratorSettings.OVERWORLD` 的副本维度会自动变雄伟，不改代码就能看到效果；主世界空岛走 SkyblockBuilder 自己的世界类型，不读这套 settings。日志验证：06:16 用户重启后 mod 列表含 Tectonic 3.0.28 / Lithostitched 1.8.1 / Apollib 1.2.0，无加载报错。待实测：WDA locate 命中率与耗时、大结构是否骑山脊/悬空、撤离舱落点。

### D-040 副本维度削减洞穴与地表裂隙（改 Tectonic 配置，不动代码）
状态：`active`（2026-12-15 改完配置，待用户重启游戏实测）
理由：用户 2026-12-15 定（「这些副本都减少洞穴和地表裂隙的生成吧」）。走 Tectonic 自己的 `config/tectonic.json` 开关而不是写 noise settings：vanilla 1.21.1 的群系仍带 carver（`cave` / `cave_extra_underground` / `canyon`，`canyon` 就是地表峡谷裂隙），Tectonic 用 `caves.carvers_enabled` 控制它（关掉走 `overlay.no_carvers` + `WorldCarverMixin`），noise settings 层管不到它。
改的值：`caves.carvers_enabled: false`（原版洞穴/峡谷裂隙关）、`noodle_enabled: false`、`spaghetti_enabled: false`、`continents.underground_rivers: false`、`global_terrain.lava_tunnels: false`、`cheese_additive: 0.27 → 0.5`（cheese 大洞保留但大幅缩小，注释口径「数值越大洞越小」；`cheese_enabled` 仍 true，要全关改 false）。
影响范围：配置是全局的，但只有用 overworld 噪声设置的维度受影响 = 副本维度；主世界空岛不受影响。生效要重启游戏（`carvers_enabled` 官方注释标了 Game restart required）。改动前原文件备份在 `mcpack-dev/terrain-staging/tectonic.json.bak-before-cave-tweak`，改后副本 `terrain-staging/tectonic.json`。
代价：按副本差异化（某个副本洞多/洞少）靠这个配置做不到，得把 Tectonic 的 noise settings + density_function 搬进 dungeonmanager 命名空间另做；Tectonic 的恶地 canyon 地形是地形样条不是 carver，没有开关。**未实测**（改配置时用户正在副本里玩，要重启才读新配置）。

### D-041 经济体系先装 Lightman's Currency（货币 + 银行账户 + 交易机）
状态：`active`（jar 已拷入实例 `mods/`，未进游戏实测）
理由：用户 2026-12-15 定「先装一个货币和银行之类的 mod 实现经济体系」。选 Lightman's Currency（Modrinth `lightmans-currency`，Apache-2.0 符合 D-028，351 万下载）：六档硬币（铜/铁/金/绿宝石/钻石/下界合金，另有巧克力币、古钱币）、钱包、ATM 机（面额兑换 + 存/取）、个人银行账户、交易机（卖/买/以物易物，管理员无限库存可做收购台）、团队账户、`/lcbank` 命令，自带完整 zh_cn。
落地：版本 `1.21-2.3.0.6`（2026-10-03 发布，唯一硬依赖 neoforge ≥21.1.197 + minecraft [1.21.1,1.21.2)，Curios/Patchouli 可选），文件 `lightmanscurrency-1.21-2.3.0.6.jar`（8,073,221 字节，sha1 `bb16d428902b6d83c5203e9cf50984ef4b9f769a`、sha512 与 Modrinth 一致），已放进 `E:\Program Files\PCL2\.minecraft\versions\1.21.1-NeoForge_21.1.268\mods\`。
代价/待开：① 硬币面值和我们计价单位的换算没定；② 它有怪物掉币、箱子散币这类配置项，跟副本 loot 结算冲突，进游戏后要确认关掉（默认值没查）；③ 未启动实测，与现有 jar（EMI/Sodium/Iris 等）的兼容性未验；④ 双端都要装（客户端 required）。

### D-042 经济体系照 LootRun 路子自建：玩家余额 + dungeonmanager 回收终端
状态：`active`（口径定，未实现）
理由：用户 2026-12-15 定「那我们也这样吧」。LootRun 不依赖外部货币 mod：玩家 coins 余额存玩家数据（`<data>/lootrun/players/<uuid>.json`），交易终端只在藏身处可开，选中仓库物品按 unit value 卖成余额（高价值二次确认），买价 = 商铺价或 `ceil(unit × 1.5)`（默认倍率 1.50）；价目表是 `config/lootrun/trade/catalog.json` + `generated/recipe_prices.json`；没有银行、没有硬币物品。对应到我们：dungeonmanager 里加玩家余额 + 回收终端，读 `price-baseline` 生成的 `prices.json` 结算。
代价/待定：① **实物硬币要做（用户 2026-12-15 补）**：箱子 loot 里能低概率摸出一点、极低概率摸出一大把——这是实物币的爽点来源；受此影响硬币物品可采用 dungeonmanager 自建或 Lightman's Currency 六档硬币（Apache-2.0），待定；② LC 去留未定（若不用它的币/银行，这个 jar 可以撤）；③ 回收终端入口放哪（基地方块 or 副本终端 UI 内）未定；④ 硬币只能进副本维度箱子的 loot，主世界空岛箱子不能出币。

### D-043 经济形态定稿：自建商店方块（回收 + 硬币兑换），余额纯数字，0 价禁卖
状态：`active`（口径定，未实现）
理由：用户 2026-12-15 定：储蓄只要玩家余额数字（不做银行账户/利息）；客户端装不装无所谓（不再要求 server-only）；实体硬币要，硬币 ↔ 余额在商店方块里兑换；0 价物品禁卖；一个商店方块同时是回收入口，方块我们自己在 dungeonmanager 里做（不等外部 mod）。
口径：dungeonmanager 新增商店方块（右键开 UI）：回收页（放物品 → 按 prices.json 算总价 → 确认入余额，0 价 = 不显示/不能卖）+ 硬币兑换页（硬币 ↔ 余额）；商店购买页先留位，货单以后定。余额 = 玩家名下一个数字（持久玩家数据）。硬币物品也做在 dungeonmanager 里（不需要额外货币 mod，客户端照样装 dungeonmanager 即可）。
代价/待定：① 硬币面额档位、1 币兑多少余额未定；② 死亡掉不掉硬币/余额、撤离结算算不算余额未定；③ 商店卖什么以后定；④ 硬币进副本箱子的概率/数量未定；⑤ Lightman's Currency 不需要了（待确认后撤 jar）。

### D-043 下一阶段走「提升战斗力」路线：先装灾变，铁魔法 + 联动附属随后
状态：`active`（2026-12-15 晚改：**只保留灾变**；铁魔法 + 附属 + AzureLib 已改名 `.disabled` 移出生效集合，`aces_spell_utils-1.2.7.5-1.21.1.jar` 因游戏还在运行被锁、未移成，退出游戏后要补移。用户口径：「铁魔法后续加确实麻烦，我现在还不想那么鼓捣」）
理由：用户 2026-12-15 定：不再拘泥原版机制，现在做的是提升战斗力这条线。顺序是先装灾变（L_Ender's Cataclysm）当 boss / 装备层，再上铁魔法（Iron's Spells 'n Spellbooks）+ 联动附属 Cataclysm: Spellbooks（65 法术、深渊/机械两学派，硬依赖除两者本体外加 AzureLib + Ace's Spell Utils）。三者版本均已核：灾变 1.21.1 NeoForge 3.33、铁魔法 1.21.1-3.16.4（ARR，原样装不加改）、附属 1.1.15-1.21（LGPL-2.1，作者标开发中）。灾变结构不污染现有副本维度：D-030 白名单默认只放 `dungeons_arise` 命名空间，主世界是空岛也不会自然长出来。
代价/待定：① 灾变 boss 数值远超原版（灵魂熔炉 Netherite Monstrosity 600 血 12 甲 5 韧、废弃堡垒前置「至少附魔铁、推荐附魔钻」），现有 19 个副本最高难度 4 的战力上限是原版装备，灾变副本的档位/限时要重新按 boss 定，不能直接套现有档位；② 铁魔法自带的铭刻台/卷轴炉放基地还是只在副本里捡，未定（破 D-015 基地最小化）；③ 灾变/铁魔法物品不在原版计价锚点里，要进计价/商店另配。
落地（2026-12-15）：`1.21.1-NeoForge_21.1.268/mods/` 已放三个 jar，sha1 均与 Modrinth 一致——`L_Ender's Cataclysm 1.21.1-3.33.jar`（73,375,667 字节，sha1 `f0310277167c82fd16a5c2bab220b5c5c262f133`）、`lionfishapi-3.1.jar`（91,596 字节，`353ca00ed118eb67cf11085abbbd699884722326`）、`curios-neoforge-9.6.1+1.21.1.jar`（411,934 字节，`0655348ff267e114dff016332ea7ed4527b43284`）。**未启动游戏实测**（下一步：进游戏看灾变结构能否在副本维度 locate 到、boss 战 + 限时够不够）。
落地补（2026-12-15 下午，用户问「铁魔法也加进去不」，已装 4 个 jar，sha1 全核过）：`irons_spellbooks-1.21.1-3.16.4.jar`（13,900,016 字节，`6a3758ab1861176cebe5fb0b3b536a0b3f678213`）、`cataclysm_spellbooks-1.1.15-1.21.jar`（1,184,270，`2083d49ebb1d222b682f5082e315277a17365342`）、`azurelib-neo-1.21.1-3.2.11.jar`（1,431,792，`5e847e7c571992d37eeff0f8f099671ea0e4ab87`）、`aces_spell_utils-1.2.7.5-1.21.1.jar`（401,499，`1890b948a0e4456b8d4df6c501170be03130759a`）。游戏同样未启动实测。

### D-044 经济拆成独立 mod，作为 dungeonmanager 的必需前置（单向依赖）
状态：`active`（第一版已实现并部署，jar 在实例 `mods/`，未进游戏实测）
理由：用户 2026-12-15 定「要不要另外做出单独 mod，功能分割一下」「那经济 mod 就是主 mod 的前置了」。两边迭代节奏不同（价目表/商店货单会反复调），拆开后改价不用重编重装整个副本 mod。
边界：**经济 mod** = 玩家余额（纯数字，存玩家数据）+ 价目表（吃 `price-baseline` 生成的 prices.json）+ 硬币物品 + 商店方块（回收页 / 硬币兑换页 / 商店购买页留位）；**dungeonmanager** = 副本（入口、维度、限时、撤离、以及**由副本难度决定的硬币 loot 注入**——难度在 `RaidSpec`，掉哪、掉多少归它）。依赖方向单向：dungeonmanager 在 `neoforge.mods.toml` 里把经济 mod 声明为 required 前置（load after），构建 classpath 加经济 mod 的 jar；经济 mod 不知道副本存在。工程目录暂定 `mcpack-dev/economy/`（modid `mcpack_economy`，可改）。
代价/待开：① 两个 jar 双端都要装、版本配套；② 经济 mod 先出第一版（余额/价表/硬币/商店方块）dungeonmanager 才能编；③ Lightman's Currency 坐实不需要，jar 待撤。

### D-054 存储终端换成 Refined Storage 2.0.9，Tom's Simple Storage 撤下
状态：`active`（jar 已换，未进游戏实测）
理由：用户 2026-12-15 定「换掉吧」。Refined Storage 2.0.9（MIT，1.21.1-neoforge 最新构建，2026-06-07，3,280,955 下载，要求 neoforge ≥21.1.181，无必需依赖）。
落地：`mods/` 删掉 `toms_storage-1.21-2.4.2.jar`（staging 留副本）；拷入 `refinedstorage-neoforge-2.0.9.jar`（4,360,871 字节，sha1 `59d8e734ccb6eaab4cdf04093c55872af7a3e23a`，与 Modrinth API 一致，zip 完整）；新建 `config/refinedstorage-common.toml` 写 `requireEnergy = false`——RS 默认要电（字节码 `define("requireEnergy", true)`），jar 里没有发电机，包里也没有发电 mod，免电先跑（改成要电就删这文件里那行/改 true）；生效 `.jar` 仍 27 个。
代价/待验：① `requireEnergy=false` 是手写的最小 config（只有一行），NeoForge 首次启动会补全其余项，免电有没有生效要进游戏看；② 未实测（RS 能不能进世界、Grid 开 UI）；③ 回收终端（`mcpack_economy` 商店方块）依然没有自动化接口，RS 的 exporter 也接不进去。

### D-046 存储仓库用 Tom's Simple Storage（搜索终端），jar 已装
状态：`superseded`（2026-12-15 用户「换掉吧」→ D-054）
理由：用户 2026-12-15 提「存储仓库需要一个 mod 了」，选「想要一个搜索终端」。Tom's Simple Storage（Modrinth `toms-storage`，MIT 符合 D-028，最新 1.21.1-neoforge 构建 `1.21-2.4.2`，2026-08-30 发布，21,950,492 下载）把一圈箱子连成一个可搜索、可一键存取的终端；jar 的 neoforge.mods.toml 必选依赖只有 neoforge ≥21.0.0-beta + minecraft [1.21,1.21.2)，sophisticatedstorage 是 optional。
落地：jar 下到 `mcpack-dev/storage-staging/toms_storage-1.21-2.4.2.jar`（856,803 字节，sha1 `592af3bc4768c804c4929af16961ca2a1a916942`，与 Modrinth API 一致，zip 校验通过），已拷入 `E:\Program Files\PCL2\.minecraft\versions\1.21.1-NeoForge_21.1.268\mods\`。恰好此时 D-043 遗留的 `aces_spell_utils-1.2.7.5-1.21.1.jar` 也已被移成 `.disabled`（4 个铁魔法系 jar 全部 disabled），mods 里生效 `.jar` 共 27 个。
代价/待验：① 未进游戏实测（是否进世界、终端和线缆方块能不能正常开 UI）；② 终端里的物品要接到我们自己的回收终端（`mcpack_economy` 商店方块）没有自动化接口，得手动取出来放——用户要的「搜索后一键卖」做不到，除非以后给商店方块接读取箱网；③ D-015「基地不送仓库」没改，这只是给玩家自己搭仓库的工具，基地模板仍只管副本入口。

### D-045 副本终端 UI 重做：左边选副本 + 右边介绍；副本选择既随机又可选
状态：`active`（用户 2026-12-15 定方向，布局细节和随机粒度未拍板）
理由：用户 2026-12-15 提「副本方块的 UI 该重做了，左边选副本，右边分栏出现介绍」。现在的 UI 只有小 / 中 / 大三档按钮 + 调试通道一行（D-031/D-034），31 个结构进了池但界面上看不见。
第二个诉求：WDA 副本「既想随机又想让玩家有的选，毕竟跨度太大了」——池里限时 5 分钟（`fishing_hut`）到 70 分钟（`mechanical_nest`）、难度 2–4，纯随机一局玩家没心理准备，纯自选又少了 D-025 的新鲜感。
现状（代码）：`RaidDungeon` 枚举的候选还是 D-031 时代的 13 个（含已出池的 `monastery`/`wishing_well`），跟 `RaidSpec.POOL` 31 个对不上；右侧介绍所需数据（名字 / 档位 / 限时 / 难度 / 撤离条件）`RaidSpec` 里都有，双端都有 jar，可直接客户端读，不一定加网络包。
**已定（用户 2026-12-15 第二轮）**：不按小/中/大，**按难度分档随机**——「wda 难度 2 / 3 / 4 这样的，进去随机」。玩家选的只有难度档，具体结构在该难度里随机抽，不提供点名单个副本。按 `RaidSpec.POOL` 现数：难度 2 = 6 个（5–20 分钟）、难度 3 = 12 个（10–60 分钟）、难度 4 = 12 个（18–70 分钟）；难度 1 只有 `illager_campsite` 一个，独立一行。
待定：右栏在随机档下展示什么（档位、该档结构数、限时范围）；依赖 `RaidDungeon` 枚举的按档随机要不要随着 UI 重做整个删掉。


### D-047 灾变（Cataclysm）副本入池：9 个结构 + 维度地形族（主世界/下界/末地）
状态：`active`（2026-12-15 代码改完、jar 已部署，未进游戏实测）
理由：用户 2026-12-15「另做副本维度没问题的。开始把它们加进去，然后准备调试」。
改法：`RaidSpec` 加 `DimensionKind`（OVERWORLD / NETHER / END）字段（老构造仍默认 OVERWORLD）；`RaidDimensionFactory.create` 多一个 kind 参数，NETHER 用 `the_nether` 维度类型 + multi-noise `nether` 预设 + `NoiseGeneratorSettings.NETHER`，END 用 `the_end` + `TheEndBiomeSource.create(biomeRegistry.asLookup())` + `NoiseGeneratorSettings.END`；`RaidPreparation` 按 `spec.kind()` 建维度；`RaidPod.findBaseY` 处理带顶棚维度（下界 WORLD_SURFACE 高度图会落在 y=127 基岩顶 → 改成从顶棚下（y≤122）往下扫第一块实心方块）。
入池 9 条（id = 结构路径，key 走 `cataclysm:<path>`；参数全是默认值：30 分钟 / 余量 40 / 难度 0 / 不锁时间 / 无撤离条件，待逐个进游戏调）：主世界 6 个 = `cursed_pyramid`（金字塔，沙漠）、`frosted_prison`（苦寒监牢，雪原）、`acropolis`（卫城，暖海）、`sunken_city`（沉沦之城，深海）、`ancient_factory`（古代工厂，地下群系）、`amethyst_nest`（紫水晶巢，lush_caves 小 boss 紫水晶蟹）；下界 2 个 = `burning_arena`（熔岩竞技场）、`soul_black_smith`（灵魂锻造厂）；末地 1 个 = `ruined_citadel`（废弃堡垒）。`DEBUG_TARGET` 改成 `cursed_pyramid`。lang 补了 9 个 `gui.dungeonmanager.raid.*` + 9 个 `structure.cataclysm.*`（中文名取自灾变自带的 zh_cn 成就名）。
落地：build 成功，`dungeon-manager-1.0.0.jar`（129,599 字节，md5 `9e1fa71b06e4035e7bee0a6f62bce8c4`）已拷进实例 `mods/`。
代价/待验：① 9 个结构全部未实测（locate 能不能找到、bbox/边界多宽、下界舱体落点、末地离原点距离、海底/地下的入口怎么进）；② 三档随机 `RaidDungeon` 没加灾变（还是 WDA 13 个老候选）；③ 6 个灾变小结构（沙漠 3 + 雪原 3）没入池（其中 `abandoned_temple` 跟 WDA 的 id 撞名）；④ 下界/末地副本里 D-040 的 Tectonic 配置只管 overworld 噪声，不受影响。

### D-048 副本 HUD 改版：准备期倒计时并进 boss 栏、报幕自绘缩小加长、倒计时与撤离条件移到屏幕左侧竖排
状态：`active`（代码改完已编进部署 jar，**未进游戏目测**）
理由：用户 2026-12-15 三条 UI 反馈——「进入前倒计时和 boss 条分太开了，放一起」「报幕字体小一点，再持续久一点」「副本倒计时和任务要求放左面，竖着放」。原来是：准备期 5 秒倒计时走 actionbar（屏幕下方），boss 条在屏幕上方；报幕走原版 title 包（字固定 4 倍大、改不了倍数，停留 70 tick）；倒计时 + 撤离条件挤在一条 actionbar 里横着排。
改法：① `RaidPreparation.countdownStep` 不再发 actionbar，把倒计时写进 boss 栏自己的名字（新 lang `gui.dungeonmanager.preparing_go`「撤离舱已就位 · %s 秒后传送」，替换掉死键 `preparing_countdown`）；② 报幕改走自定义包 `RaidAnnouncePayload`，客户端 `RaidHudRenderer` 按主 1.8 倍 / 副 1.0 倍自己画（原版是 4 倍 / 2 倍），时长 10/120/20 tick（原 10/70/20，停 6 秒）；③ 新增 `RaidHudPayload`（剩余秒数 + warning 标记 + 每条撤离条件的 Component 列表，颜色服务端染好），`RaidTimeoutHandler.showCountdown` 每秒发一包，客户端画在屏幕左侧竖排（左边缘 6px、整块竖向居中、淡黑底 `0x66`、倒计时黄/报警红、条件完成绿未完成灰）；④ 删掉进本时往聊天栏打的那份「撤离条件 · N 项」清单（左侧 HUD 常驻了，重复）；⑤ 客户端 2.5 秒收不到新包就算过期（死了/撤离回主世界后侧栏自己消失，不用发清空包）。
代价：① 客户端渲染未实测（字体大小、位置、底色透明度都是先给的值，要看实际画面调）；② 原版 title 的字幕淡入淡出换成自己算，卡顿不影响但和原版 title 混用时会叠在一起；③ `RaidObjectives.progressLine` / `RaidRequirement.shortComponent` 变成无引用（先留着没删）。
落地：build exit=0；`dungeon-manager-1.0.0.jar` 含 `RaidHudRenderer/ClientRaidHud/RaidHudPayload/RaidAnnouncePayload`（17:26 与 D-047 同一次构建，md5 `9e1fa71b06e4035e7bee0a6f62bce8c4`）已在实例 `mods/`。
顺带（实测 2026-12-15 17:15）：mods 里只留 `aces_spell_utils` 而 `irons_spellbooks` 是 `.disabled` 时游戏启动直接崩（`NoClassDefFoundError: io/redspace/ironsspellbooks/api/registry/SchoolRegistry`，Sodium 跟着报 broken state）——四个铁魔法系 jar 要一起 enabled 或一起 disabled，现在 4 个都是 `.disabled`。

### D-049 经济 mod 的方块/硬币模型重做：不用占位贴图，改多元素模型（全借原版贴图）
状态：`active`（2026-12-15 改完、编译部署，jar md5 `53f8e8deffe328f5b9640a24708629dc`；**未进游戏实测**）
理由：用户 2026-12-15「经济 mod 的建模太丑了，解决一下」。原来 `shop_terminal` 就是 `cube_all` 金块、`coin` 是金粒的 2D 贴图——两个都是占位。改法：`shop_terminal` 换 21 个元素的自积累方块模型（深板岩底座 + 铜机身 + 黑框青屏 + 六键小键盘（右下键绿）+ 金板硬币槽 + 屋顶窄金条 + 海晶灯天线），全部引用原版方块贴图，没有新画贴图；`coin` 换 3D 硬币堆（三层错转 14°/-12° 的金币 + 中心菱形压纹），父模型 `minecraft:block/block` 自带展示变换。**新增水平朝向**：`ShopTerminalBlock` 加 `FACING`（`BlockStateProperties.HORIZONTAL_FACING`，`getStateForPlacement` 取玩家朝向的反向），blockstate 4 个 `facing=*` 变体，模型正面是北面；老存档里已放的终端加载时默认朝北。
没做的：不画新贴图/材质（那是美术活），青屏只是 `diamond_block`、机身是 `cut_copper`，细看还是原版方块的像素纹；这一版只解决「造型是一整块金子」的问题。
验证方式：自写预览渲染器 `mcpack-dev/tools/model-preview/render_model.py`（读模型 JSON + 从客户端 jar 取原版贴图，PIL 画正交/斜视图，输出 `economy/evidence-preview.png`），正面立面核对过键盘/硬币槽/屏幕/绿键位置；游戏内观感待测。

### D-050 灾变副本单独入口、玩家自选；WDA 保持随机；调试通道从 UI 移走
状态：`active`（2026-12-15 代码改完、jar 已部署，未进游戏实测）
理由：用户 2026-12-15「玩家不需要调试通道，在 WDA 之外单独有入口就行；WDA 难度比较低完全可以随机，灾变要玩家自己选副本」。
改法：`RaidPortalScreen` 主页面去掉调试通道那一行，加「灾变副本（自选）」按钮 → 翻到灾变页（`RaidSpec.cataclysmPool()` 逐行列出，点哪行直接开哪一局，带返回按钮）；`RaidPortalMenu` 删 `BUTTON_DEBUG`/`debugTargetId`，新增 `BUTTON_CATACLYSM_BASE = 300`（序号 → 对应灾变 spec → `RaidPreparation.begin`）；`RaidSpec.cataclysmPool()` = `POOL` 里 structure 命名空间为 `cataclysm` 的条目（9 个，顺序 = POOL 顺序）；WDA 三档随机（`RaidDungeon`）原样不动，D-045 的按难度分档重做仍未做。调试只留命令 `/dungeon test <id>`、`/dungeon target <id>`，不再进玩家 UI。
落地：build 成功，`dungeon-manager-1.0.0.jar`（131,491 字节，md5 `e4591ebfde822f835a1ff1897769ceb2`）已拷进实例 `mods/`。
待验：未进游戏实测（UI 高度 66+9×24=282 是否正常、按钮行数/文字是否溢出、点一行是否直接进准备期）。

### D-052 搜打撤原则：不让玩家造工厂 / 走复杂合成，RS 组件走成品产出
状态：`active`（口径，未落地）
理由：用户 2026-12-15「我们是搜打撤，尽量不让玩家造工厂走复杂工序合成」。RS 原版线（石英富集铁→硅→处理器→存储部件→磁盘）就是一条工厂线，和搜打撤的「带出去就有」不搭。
含义：① RS 组件不走自己搓——副本箱子按难度/档位直接掉成品（处理器、存储部件、磁盘、线缆、控制器、磁盘驱动器、网格），商店用余额直接卖成品当保底；② 「科技册」只做解锁/收集，不再承担解锁配方，Chapters / Researchd 这类「研究解锁配方」的 mod 可以不要（科技册若做，只是自定义物品 + 商店/掉落联动）；③ 以后挑副本内容（包括 Dwarven Automatons 这类机械副本）只看掉什么成品，不看它的合成链。

### D-051 灾变副本不限时：击杀最终 boss 即可撤离
状态：`active`（2026-12-15 代码改完、jar 已部署，未进游戏实测）
理由：用户 2026-12-15「不限时，击杀最终 boss 即可撤离」。
改法：`RaidSpec.NO_TIME_LIMIT = -1`（`durationTicks <= 0` = 不限时，`hasTimeLimit()`、`durationText()` 返回「不限时」）；9 个灾变副本全部改成 `NO_TIME_LIMIT`，撤离条件 = `RaidRequirement.kill(<boss>, 1)`：`cursed_pyramid`→`cataclysm:ancient_remnant`、`frosted_prison`→`cataclysm:maledictus`、`acropolis`→`cataclysm:scylla`、`sunken_city`→`cataclysm:the_leviathan`、`ancient_factory`→`cataclysm:the_harbinger`、`amethyst_nest`→`cataclysm:amethyst_crab`、`burning_arena`→`cataclysm:ignis`、`soul_black_smith`→`cataclysm:netherite_monstrosity`、`ruined_citadel`→`cataclysm:ender_guardian`（对照灾变 jar 的 advancement `find_*`→`kill_*` 链 + 模板池确认）。`RaidClock.isUnlimited` / `warningTicks` 护栏；`RaidTimeoutHandler` 不限时分支不再倒计时/到点处死，只发撤离条件进度；`RaidHudPayload.remainingSeconds = -1` → `RaidHudRenderer` 显示「不限时」；报幕副标题新增 lang `gui.dungeonmanager.arrived_hint_untimed`（「不限时 · 击杀最终 boss 即可撤离」）。
落地：build 成功，`dungeon-manager-1.0.0.jar`（132,027 字节，md5 `93a45ad3dd4af248e267d81fb015cd1b`）已拷进实例 `mods/`。
待验：未进游戏实测（不限时 HUD、boss 击杀计数是否触发、到点不再处死、WDA 副本的限时流程不受影响）。

### D-053 副本维度群系不限定主世界；Deeper and Darker 远古寺庙 / ArPhEx 进候选
状态：`active`（用户 2026-12-15 口径，未落地）
理由：用户 2026-12-15「Deeper and Darker 的远古寺庙结构也许可以使用。ArPhEx 貌似也可以。群系不限定主世界的」——推翻了此前「副本维度只吃原版主世界群系（aviary/下界末地结构一律排除）」的隐含前提。
含义：副本维度按**每个副本一个维度模板**来配（dimension_type + noise_settings + biome_source），不再写死 `NoiseGeneratorSettings.OVERWORLD` + 原版 multi_noise 预设；这样远古寺庙（只认 `deeperdarker:deeplands`）、ArPhEx 三层地牢（只认 `arphex:*` 群系）、BOMD 的 `gauntlet_arena`（下界）/ `obsidilith_arena`（末地）都重新可用。拆包事实见 facts「第三轮」。
代价/待验：① `RaidDimensionFactory.createInternal` 要改成读 `RaidSpec` 的维度模板（biome_source 得从 mod 自带 dimension json 解析）；② ArPhEx 箱子 loot 表只有 2 张，搜打撤的箱子密度要先实测；③ ArPhEx boss 自然刷要关（`arphex.configuration.bossnaturalspawning` 等配置项）再点名召；④ 两个 mod 都没进实例、没实测。

### D-055 商店购买页上线：15 种 RS 组件，买价 = 配方推导回收价 × 1.5
状态：`active`（mcpack_economy 代码改完、jar 已部署，未进游戏实测）
理由：用户 2026-12-15「商店里面添加这些商品吧，价格你计算，然后告诉我怎么算的」。接 D-043/D-047 的「商店购买页留位」和 D-052 的「组件走成品」。
算法：跟回收价目表同一套离线推导（`price-baseline/gen_prices.py`，LootRun 锚点 + 配方递归，算 RS 时 jar 列表要带 `neoforge-21.1.268-universal.jar` 才认 `c:` tag）。原料值→配方 ceil(Σ 输入 × 系数 / 产出数)→得到「回收单价」；**买价 = ceil(回收单价 × 1.5)**（照 LootRun 默认 buyMultiplier 1.50）。例：硅 = 烧石英 34×1.05→36；石英富集铁 = (3×铁 70+石英 34)/4→61；处理器绑定 = (2×线 12+黏液球 45)/8→9；基础处理器 = (9+70+36+22)×1.02→140，烧→147；回收 147、买价 221。
货单（15 条，回收价 → 买价）：基础处理器 147→221、进阶处理器 234→351、高级处理器 703→1055、1k 存储元件 244→366、4k 1432→2148、16k 5422→8133、64k 19545→29318、1k 存储磁盘 507→761、4k 1695→2543、16k 5685→8528、64k 19808→29712、线缆 18→27、控制器 1583→2375、磁盘驱动器 1621→2432、终端 1491→2237。
落地：`data/mcpack_economy/shop.json`（`goods` 数组：item+price）；`ShopCatalog`（读 shop.json，双端共用）、`ShopTerminalScreen` 加「商店」按钮开 `ShopBuyScreen`（两列 15 行、点一行走 `clickMenuButton` id=100+序号、ESC 回终端页）、`ShopTerminalMenu` 加 `BUTTON_BUY_BASE=100` 与 `buy()`（扣余额、给 1 个、背包满掉落）；`prices.json` 新增 76 条 `refinedstorage:` 回收价（1078→1154）；lang 4 条新文案。`mcpack_economy-1.0.0.jar` 40,015 字节 md5 `85e63eb0b4b696c7731dacdac766a1d4` 已拷入实例 `mods/`。
代价/待验：① 未进游戏实测（BuyScreen 渲染/点击区域/ESC 回跳都要看）；② 价格是配方推导值，跟实际刷本收入的比例没对过；③ 买家只卖 1 个/次，没有批量购买；④ 买来的东西能按回收价卖回去（亏 1/3），不算套利。

### D-056 RS 供电：装 Generator Galore，商店卖 4 档发电机，燃料是副本里掉的原版煤/木炭
状态：`active`（jar 已装、config 已改、商店已加货，未进游戏实测）
理由：用户 2026-12-15「先搁置城市副本…目前先用商店购买…现在要解决的是 RS 需要供电的问题。我们可以卖发电机，燃料让玩家自己去副本内获取」。D-054 当时把 `requireEnergy` 设 false 只是兜底，现在改回要电。
落地：① `mods/` 加 `generatorgalore-1.21.1-1.3.4.jar`（380,504 字节，sha1 `1cd7315f848b7427d0cd062fdf53138ae361e436`，ARR，无必选依赖；铜/铁/金/钻/绿宝石/黑曜石/下界合金/下界之星/岩浆/末影/食物/附魔/药水等发电 + 8x/64x，烧任何固体燃料的档位）；② `config/refinedstorage-common.toml` 的 `requireEnergy` 改回 true；③ `shop.json` 加 4 条：金发电机 3716、钻石发电机 10391、绿宝石发电机 15401、下界合金发电机 24764（回收价 2477/6927/10267/16509 ×1.5 取整）；`prices.json` 并入 generatorgalore 59 条回收价（1078→1213）；④ `ShopBuyScreen` 改成行高自适应的两列（19 条也放得下）；jar 40,851 字节 md5 `eca89f93197516dfe0ac3735261d9653` 已部署。
供电依据：RS 默认耗电（config 实测值）grid 10 FE/t、diskDrive 10 + 4/盘、craftingGrid 14、controller 容量 1000、cable 0、importer/exporter 2——一个 grid + 一个 1 盘驱动器 ≈ 24 FE/t，所以金发电机 32 FE/t 起步，铜 8 / 铁 16 带不动；钻石 64 才够加几块盘。
燃料：**不用新物品**——WDA 箱子本来掉煤（25 张 loot 表）和木炭（7 张），例：bathhouse_normal 煤 2–4、illager_corsair_barrels 煤 1–8；煤烧一次 1600 tick，金发电机 32 FE/t 理论约 51,200 FE。
代价/待验：① 未进游戏实测（Generator Galore 能不能开 UI、FE 能不能推进 RS Controller、夹具接不接邻格）；② 发电机与燃料的产出/消耗比例没实测；③ Generator Galore 只有 en_us 语言（无 zh_cn），商店和物品名是英文；④ 店里还存在铜/铁这类带不动基本网络的档（没上架）；⑤ 城市副本（Lost Cities 形态）已挂起（见 open-questions）。

### D-057 连结道具走商店售卖，定价 50（廉价）
状态：`active`（口径定；2026-12-15 落地见 D-059）
理由：用户 2026-12-15 定「那个道具先售卖吧」「不能太贵，很廉价就行」，价格交我定。定为 **50 余额**：价目表锚点铁锭回收 70、面包 18、钻石 588，50 ≈ 0.7 块铁锭，作为每局消耗品算廉价。
代价/待定：① 道具本身（右键另一玩家连结、下一局两人进同一维度）还没写；② 双人局撤离条件口径未定（我提议全队一份：击杀按维度共享、提交全队合计由先读条的人扣、携带全队合计）；③ 一死一活怎么算未定；④ 观战 + 救助方案未定（见 open-questions）。

补充（2026-12-15）：用户问汉化 → 在 `mcpack_economy` jar 里自带 `assets/generatorgalore/lang/zh_cn.json`（70 key 全翻，金发电机 → 「金发电机」等），jar md5 `4299ab4dfdef5baf4be8402bc33a2958`；未实测。

### D-058 主世界基地模板改成固定的 5×5 石英平台（起始箱子 + 副本终端 + 商店终端）
状态：`active`（2026-12-15 模板已生成并替换进实例 config，未进游戏建世界实测）
理由：用户 2026-12-15 定「主世界基地模板改一下，5x5x1 的磨制石英，摆上箱子（木剑、食物、火把）、副本方块、商店方块就行」。取代 D-015 里「模板只放出生点 + 副本入口、不给基础物资」的那部分（仓库/工作台/熔炉仍不给）。
内容：`config/skyblockbuilder/templates/islands/default.nbt` 换成 5×5×2 结构（25 块 `minecraft:quartz_block` 平台在 y=0；z=1 一排放在平台**上面一层 y=1**：x=1 箱子 facing=north、x=2 `dungeonmanager:raid_portal`、x=3 `mcpack_economy:shop_terminal` facing=north）；箱子 3 格：木剑 ×1（Slot0）、面包 ×8（Slot1）、火把 ×16（Slot2），数量是我定的；出生点 `spawnPointReferences.default.south` 从 `[6,3,5]` 改成 `[2,1,0]`（模板内坐标，站在平台北沿朝南）。生成脚本 `mcpack-dev/skyblock-template-research/build_base.py`，原模板备份 `backup/default-original.nbt`。⚠️ 第一版把这 3 个方块错放在 y=0（和地板同层、还跟平台石英在同一坐标重复），用户指出后改成 y=1。
说明：「磨制石英」在 1.21.1 原版里没有这个方块名（原版只有石英块/平滑石英块/雕纹石英块/石英柱/石英砖，mods 里也没有 `polished_quartz`），按 `minecraft:quartz_block`（石英块）做的。
代价/待验：① 没放树、没木头来源（按 D-015 的旧警告，空岛开局要靠副本/商店拿木头——商店目前只卖 RS 组件和发电机）；② 未进游戏建世界实测（离线用 vanilla `StructureTemplate.load` + `ChestBlockEntity.loadStatic` 验过 nbt 结构与箱子物品，mod 方块名在离线验证里被替换成石头）；③ 模板只对新建世界生效，已有存档的岛不变。


### D-059 双人同局落地：连结石配对 + 全队一份撤离条件 + 阵亡观战/救助
状态：`active`（2026-12-15 代码改完、jar 已部署，**未进游戏实测**）
理由：用户 2026-12-15 定「可以，搞吧」——上一轮讨论的连结道具 + 阵亡观战 + 同伴救助一起做；观战/救助采用自写方案，不装外部 mod（数据见 facts「观战 / 复活救助 mod 候选」，外挂 mod 会和到点处死抢 `LivingDeathEvent`）。
落地（dungeonmanager）：
- **连结石** `dungeonmanager:pair_link`（`PairLinkItem` + `RaidPair`）：对着另一个玩家使用 → 当场扣 1 个、发出请求（60 秒 TTL）；对方**空手右键你** = 确认；潜行空手右键已连结的对方 = 解除。开局成功（`RaidPreparation.begin` 建成维度）后配对清掉。商店售卖 50（`mcpack_economy` shop.json 加 1 条，买价 50，见 D-057）。
- **准备期改多人**（`RaidPreparation.Prep.participants`）：任一方点终端开一局 → 两人同一套准备期（一次 locate、一个撤离舱、同一个 5 秒倒计时）；搭档不在线 / 在准备中 / 已在副本 / 观战中 → 拦住并提示，不默默单人开；准备期任一方死亡或掉线 → 整局作废；进本两人都传送、都 bind。
- **撤离条件全队一份**（`RaidObjectives`）：击杀改按维度记（`KILLS_BY_DIM`，队友共用；单人局等价原行为）；提交/携带按同维度全队背包合计；提交从全队背包凑（自己先扣再扣队友）；通行费只交一次——`CLEARED` 标记，同维度后面起读条的人直接放行（`RaidExtraction.start` 跳过条件校验）。`RaidObjectives.forget` 接进 `RaidDimensionFactory.remove`（原来没人调，按维度存之后会漏）。
- **阵亡观战 + 救助**（`RaidDown` + `ServerEvents` 钩子）：副本维度内死亡（非到点处死、且维度里还有非观战队友）→ 取消 `LivingDeathEvent`、血量回满、下一 tick 切 spectator 留在副本（原版观战菜单可跳队友视角），装备不掉；到点处死 / 没人能救 / 单人局 → 不拦，走原版死亡。队友走到阵亡点 4 格内潜行右键（方块或空气）→ 3 秒读条（boss 栏「救助中 %s 秒」），离远/死亡/掉线中断；读完变回生存、回阵亡点、血 3 心。失救（维度里没有活着的队友 / 到点 / 维度被拆）→ 切回生存用「迷失」伤害源真死（正常掉落、正常死亡屏）。
- 观战者不计越界扣血，撤离读条遇阵亡会中断，左侧 HUD（倒计时/条件）照常发给他们；`RaidTimeoutHandler.timeoutSource` 改包可见 + 加 `isTimeoutSource`。
- 口径变化：D-024「死亡=失败」只对单人生效；双人里阵亡 = 观战待救，没救到才算失败（D-023 全损不变）。
落地记录：编译 exit=0；`dungeon-manager-1.0.0.jar` 146,869 字节 md5 `2b237394ff4094eba874d5f8a8204dfc`、`mcpack_economy-1.0.0.jar` md5 `f18a55027ed66d44b3fa430ef900c08c`（shop 20 条），已拷入实例 mods/。
启动验证（2026-12-15 20:55，只起到主菜单没进世界）：日志 `shop catalog: 20 entries`、dungeonmanager init 无报错、mod 列表两个 jar 都在。顺带修了既有问题：`mcpack_economy:models/item/coin.json` 模型加载失败（`Invalid rotation 14.0 found, only -45/-22.5/0/22.5/45 allowed`，D-049 的 3D 硬币堆模型）——三层旋转 14/-12/33 改成 22.5/-22.5/45（原版只允许这四个角度），重编后启动日志里模型报错消失；economy jar md5 变成 `892f9dcbcb54bc3d09947ffe683d142c` 已部署。
- 待验（全部未进游戏实测）：① 连结石右键玩家发请求 / 空手右键确认（空手右键玩家会触发 `PlayerInteractEvent.EntityInteract` 是推断）；② 双人准备期与同局传送；③ 取消 `LivingDeathEvent` 是否真的拦住死亡、切 spectator 后再切回生存的观感；④ 潜行右键方块起救助会不会和开箱子/放方块打架；⑤ 全队条件的 HUD 数字与「已交费放行」。

### D-060 商店方块没写 `noOcclusion()`，贴着的方块面被剔除（透视）
状态：`active`（2026-12-15 已修、jar 已部署，未进游戏目测）
理由：用户实测「贴着商店方块的方块的面将会被透视」。根因（javap 反查 `mc-1.21.1-official-client.jar` 核实）：`Block.shouldRenderFace` 里邻居 `canOcclude()` 为 true 且其面遮挡形状盖住本面就剔除；`BlockBehaviour.getOcclusionShape` 默认返回 `state.getShape()`、`getShape` 默认 `Shapes.block()` 整方块，而 `shop_terminal` 的属性（D-049 做多元素模型时）没加 `noOcclusion()` → 邻居面被当成整面遮住剔掉，模型正面 z=2.3 起有凹口、边缘内收，露出来的就是穿帮。
修法：`EconomyMod` 里 `SHOP_TERMINAL` 属性加 `.noOcclusion()`；碰撞形状不变（仍整块），连带变成不透光/不藏怪（同玻璃口径）。
代价：`noOcclusion` 副作用是光照穿过、怪不在上面刷——空岛基地无影响；**没进游戏目测过**修复效果；`raid_portal`（副本终端）如果以后也换非整方块模型，同样要记得加 `noOcclusion()`。
落地：重编译 exit=0，`mcpack_economy-1.0.0.jar` 42,149 字节 md5 `546497a1f5524309f8a9378acd3cab27` 已拷入实例 `mods/`。

### D-061 副本终端 UI 落地：左栏 WDA 难度 1–4 + 灾变逐个并列，右栏点选显示简介
状态：`active`（2026-12-15 代码改完、jar 已部署，未进游戏看界面）
理由：用户 2026-12-15 定（补完 D-045）：「左栏选 wda 难度 1 / 2 / 3 / 4，灾变地图不合并、并列陈列；右栏空着，玩家点左栏后右栏展示副本简介，依旧注意 AI 味儿」。WDA 按难度档随机（进本在本档里抽），灾变逐条并列、点哪个进哪个（不随机）。
落地：删 `RaidDungeon`（体量三档）→ 新增 `RaidTier`（DIFFICULTY_1..4，成员 = `RaidSpec.POOL` 里同难度的 `dungeons_arise` 条目）；`RaidSpec.wdaPool()` 新增；`RaidPortalMenu` 改成 13 项单选（`selected` 默认 -1，未选时「开始探索」不做事；序号 0–3 = 难度档、4 起 = `cataclysmPool()`）；`RaidPortalScreen` 重写成 300×316 双栏——左 x 8..118 十三行按钮 + 开始探索，右 x 120..292 淡底面板，未选空、选中后首行名字白字其余灰字（难度档 =「副本 N 个 · 进入时随机」+ 成员名单带分钟数；灾变 = 维度（下界/末地）+ 不限时 + 撤离条件 `describeOnly`）；删旧灾变翻页 / 返回按钮 / 小中大 lang 键和 hint 键，新增 `dungeon.difficulty_1..4`、`intro_*`、`minutes` 等 11 条（zh/en）；`RaidPreparation` 的 `RaidDungeon dungeon` 字段换成 `RaidTier tier`。
代价/待验：① 未进游戏看画面（右栏 164px 宽换行、难度 3/4 档 12 个成员会不会顶到底部）；② 灾变条目现在点一下只是选中，要点「开始探索」才开局（D-050 原来是点行直接进）；③ 灾变简介没写难度（difficulty=0 未评）；④ 难度档右栏会把该档 12 个结构名全列出来。
验证：编译 exit=0；jar md5 `de59dcee049ff3c3e38432616fd5ffb3` 已部署实例 mods/；离线探针跑过 `RaidTier.members()` 得 1/6/12/12，tier3 抽 400 次覆盖全部 12 个。
补（2026-12-15 用户「加一个滚动条」）：右栏内容超出可视高度时可滚——`mouseScrolled` 在右栏区域内按滚轮挪 2 行（20px），`enableScissor` 用**绝对坐标**裁剪（applyScissor 不吃 pose 位移），只画可视区里的行；右侧 3px 轨道 + 按可视比例缩的滑块，不超出不画；换选项清零滚动。右栏折行宽度 164 → 156 给滚动条让位。未进游戏实测。

### D-062 主世界关掉 DH 渲染（ignoredDimensionCsv = minecraft:overworld），副本维度照常
状态：`active`（2026-12-15 已改配置，待重启游戏实测）
理由：用户定（2026-12-15）——DH 3.4.1 的 `chunkGeneratorMode = "FEATURES"` 是全局的，会在虚空基地外按主世界噪声自己算出并画出地形（「基地一片虚空但远处有东西」的来源，facts 记了）。DH 没有按维度的生成模式，只有按维度的「不渲染」开关 `[client.advanced.graphics.experimental] ignoredDimensionCsv`：写成 `minecraft:overworld` = 主世界不画 DH，副本（`dungeonmanager:raid_*`）不在名单里照常。
代价：只管渲染——主世界后台是否还在跑生成器写 LOD 库没验证；取消渲染时 DH 会把原版雾打开、渐隐模式设成 NONE（略过渲染的那一下）；副本里仍是 DH 自己的生成器画远景，跟真实地形可能有差（`SURFACE_THEN_CHUNKS` 不画结构）。原配置备份 `config/DistantHorizons.toml.bak-before-ignore-overworld`；改的时候游戏没开。
落地：改前确认无 java 进程；`ignoredDimensionCsv = ""` → `"minecraft:overworld"`（唯一改动），需重启游戏生效。

### D-063 基础方块 0 价：泥土 / 石头 / 木头这一族不收，纯 0 价配方链上的产物跟着归零
状态：`active`（2026-12-15 已落地、jar 已部署，未进游戏实测）
理由：用户 2026-12-15 早先就定过「泥土、木头、石头这类基础方块设 0 价值」（挖矿搬砖不该有收益、箱子零碎不该值钱），当时这条**没落地也没进知识库**——`prices.json` 还是 LootRun 原锚点（原木 12、木板 3、圆石 8），木剑被配方推成 8，用户 2026-12-15 晚点出来才发现。
口径（我按上面那条执行，没另起口径）：基础方块锚点删掉（dirt/grass/stone/cobblestone/deepslate/cobbled_deepslate/tuff/calcite/sand/red_sand/gravel/netherrack/basalt/blackstone/end_stone + 全部 `_log/_wood/_stem/_hyphae/_planks`）；**完全只用 0 价材料就能做出来的东西**也跟着 0 价（闭包）——木棍、木剑、木工具、石工具、箱子、船、木桶、梯子、书桌全没了；炭（炭=烧木头）0 → 火把 0、营火 0。有正经材料压着的配方原价不动。
落地：`mcpack-dev/price-baseline/apply_base_zero.py`（读原 `prices.json` 做闭包，不重跑 `gen_prices.py`——那个脚本的 memo/「tag 取最便宜正值」规则会让清完价通表多出一百多项不相关变动，踩过；备份 `prices.json.bak-before-basezero`）。结果 `prices.json` 1213 → 908 项，删掉的 305 项**全是 minecraft**，剩下 908 项价格一个没变；`PriceTable` 跳过 ≤0 的条目 = 不收（回收口不显示、不能卖）。`shop.json` 20 条货单一分没动（pair_link 本来就不在价目表）。economy jar 重编部署，md5 `90658ebd46c4f61efc75264333ebb834`。
代价：① 起始箱那把木剑现在是 0 价，回收口卖不出钱（给的是开荒武器，不是启动资金）；② 火把 = 0，副本箱子里的火把/木炭/木头类战利品也不算钱了；③ 矿脉锚点（煤 19 / 铁矿石 58 / 钻石 588…）没动，挖矿这条线还在；④ 未进游戏看回收终端（0 价物品是不是真的不显示/不能卖）。

### D-064 烧制工序算燃料费：煤价 / 8，一次烧制链上的东西跟着回到一两块
状态：`active`（2026-12-15 已落地、jar 已部署，未进游戏实测）
理由：用户 2026-12-15 补——「烧制过程中消耗的燃料工序算点钱呗」。D-063 里木炭 0 → 火把 0 是把燃料当空气了：1 个煤烧 8 次，一次熔炉/高炉/烟熏就是 19/8 ≈ 2.375 的燃料成本（营火不烧煤，不加）。
落地：`apply_base_zero.py` 在零价闭包之后多跑一遍「补价」——烧制链上的东西按 `ceil((原料值×系数 + 煤价/8) / 产出数)` 重新给价，其余不动。结果 `prices.json` 908 → 948 项（比 D-063 多回 40 项，值都很小）：木炭 3、火把 1、营火 4、石 3、圆石阶/砖那串 2–12、玻璃 3、玻璃板 2、深板岩 3、平滑石 6、下界砖系 3–15、展示架 3、磨石 3。跟 D-063 比：265 项仍是 0（原木/木板/木棍/木剑/木工具/石工具/箱子/船/木桶/梯子…），另外 908 项原价一分没动（变更的 39 项全是 minecraft 烧制链，跨命名空间 0 变动）。economy jar md5 `0ae98dc4d0d6030f6d11480013ee57d8` 已部署。
代价：① 石剑不是石头做的（用的是圆石）所以还是 0；② 玻璃 4→3、石 9→3 这些比原来便宜，但对整体回收影响很小；③ 未进游戏实测。

### D-065 回收二手打狠折：表里是价值口径，回收 = ceil(价值 × 0.5)，硬币按面值
状态：`active`（2026-12-15 已落地、jar 已部署，未进游戏实测）
理由：用户 2026-12-15 问「你算的是价值还是回收价格，回收二手要狠狠折扣」——之前 `prices.json` 是配方推的「价值」，而 `PriceTable.unitSell` 直接拿它当回收价全额给（只对耐久有折价），等于没有二手折价。D-043/D-055 里写的「回收价 = 表的 unit」也一直是这么实现的。
落地：`PriceTable` 加 `RECYCLE_RATE = 0.5`，非硬币物品 `unitSell = ceil(lookup × 0.5)`（系数在打折前，所以 1 价值的不会变 0）；硬币仍按 `COIN_VALUE` 面值、不打折；耐久折价（剩余比例、floor 5%）照旧在折扣之后。举例：铁锭 70→35、金锭 150→75、钻石 588→294、煤 19→10、木炭 3→2、火把 1→1、1k 存储元件 244→122、控制器 1583→792。
代价：① `shop.json` 买价没动（仍 = 价值 × 1.5），所以现在买价 = 回收价 × 3，买回头再卖回亏 2/3（D-055 里「买价 = 回收×1.5、卖回亏 1/3」那句作废）；② 五折是默认值，嫌不够狠改 `PriceTable.RECYCLE_RATE` 一个数重编即可；③ jar md5 `2bb5a5e281aef90e9be195abdb478241` 已部署，未进游戏实测。

### D-066 数值数据包化：副本表 + 经济价目表 / 货单搬进数据包
状态：`active`（2026-12-16 已实现、两个 jar 已部署，**未进游戏实测**）
理由：用户定——副本调参数值全部做进数据包，改数值不用重编 jar，`/reload` 生效；经济的 prices / shop 同一套。
落地：副本表 `RaidSpec.POOL` 从 Java 硬编码改成 `volatile` + `setPool()`，出厂值放 `data/dungeonmanager/raid/pool.json`（40 条）；经济 `prices.json`（948 条）与 `shop.json`（20 条）同理，出厂值仍在 jar 的 `data/mcpack_economy/`。读取统一走**服务端资源栈** `ResourceManager`（id：`dungeonmanager:raid/pool.json`、`mcpack_economy:prices.json`、`mcpack_economy:shop.json`）——存档放数据包覆盖（要 `pack.mcmeta`，`/reload` 生效，被禁用的包不生效，zip 包也认）；构造期各读一次 jar 自带值当兜底（客户端也有数据），解析失败保留上一份表。热更入口是 NeoForge `AddReloadListenerEvent`（游戏总线）里挂 `ResourceManagerReloadListener`，不用 mixin（dungeon-manager 原先进 `reloadResources` 的 TAIL 注入已删）；`ServerEvents.onServerStarted` 另补一次 `load(server.getResourceManager())`。换表按快照整体替换（PriceTable 一个 `Snapshot` 引用、ShopCatalog 一个 `List`，都 volatile），读线程不会看到半张表。迁移前快照 `mcpack-dev/_backup_2026-12-16-datapack-migrate/`。
验证（2026-12-16 离线）：pool.json 40 条与旧 Java POOL 逐字段等价（31 WDA + 9 灾变、顺序不变、难度 1/6/12/12/9）；探针实跑 `RaidPoolLoader.parse` → 40 条、首尾对；`PriceTable.loadBundled()` 948 条、`ShopCatalog.loadBundled()` 20 条、`loadFromJson` 读源码文件成功、喂坏 JSON 返回 false 且原表不变。jar：dungeon-manager md5 `db6c78a9e3ba6eac4674269abe5709c9`、mcpack_economy md5 `07961d390470e2e1bb6f55ad23d90a7b`，已部署实例 mods。
代价/待验：① 未进游戏实测（起服 / `/reload` 读资源栈，日志 `raid pool loaded from pack '...'`、`prices loaded from pack '...'`）；② 覆盖包得是真数据包（要 `pack.mcmeta`）；③ 独立服务器上客户端仍用 jar 自带那份（单机集成服共用静态所以没事），改条目数会和服务端序号对不上；④ 原 Java 里的调参理由注释删掉了，数值依据只剩知识库。

### D-067 新建世界界面难度锁死「困难」
状态：`active`（2026-12-16 default-skyblock 客户端 mod 加两处 mixin、jar 已部署，**未进游戏实测**）
理由：用户定（2026-12-16）「让创建新世界里面只允许选困难」。整合包全程搜打撤、零保险（D-022/D-023），主世界空岛只是仓库，世界难度统一钉在困难最省事。
落地（工程 `mcpack-dev/default-skyblock/`，沿用 D-014 无 Gradle 的 `build.sh` 编译路子）：
- `GameTabMixin`（新增，client）：`@Redirect` 打 `CreateWorldScreen$GameTab`（**private 内部类**，`@Mixin` 得走 `targets=` 字符串，不能直接引用类型）构造器里那唯一一次 `Difficulty.values()`（javap 反查 offset 225，构造器里仅此一处，喂给难度 `CycleButton` 的 `withValues`），返回值换成 `new Difficulty[]{ Difficulty.HARD }`。难度选择器从 4 档砍成 1 档——按钮仍显示「困难」，但 cycle 不动、其它难度选不到。
- `WorldCreationUiStateMixin`（改）：`<init>` TAIL 里新建世界（seed 空）那支，除原有的默认世界类型外多调 `self.setDifficulty(Difficulty.HARD)`，保证按钮初始落在困难、`createLevelSettings` 读到的也是 HARD。
- 代价/副作用：难度选择器是「新建世界」和「编辑已有世界」两个屏共用的 `GameTab`，砍成单档对编辑旧世界也生效（旧世界若原是非困难，编辑屏只会显示困难）；对本包（全程困难）可接受，不单独绕开。
- jar：`default-skyblock-1.0.0.jar` md5 `1b07058c`（7501 字节，含 GameTabMixin.class + mixins.json 已加 "GameTabMixin"），已拷入实例 `mods/`；游戏当时在跑（PID 15020），**要重启才加载新 jar**。
待验（进游戏）：开「单人 → 新建世界」，难度那行选择器应只显示「困难」且点不动；实际建出来的世界进 `/difficulty` 是 hard。若 `GameTab` 注入器没挂上（target 漂移）会连 D-014 的默认空岛一起失效，启动日志翻 `defaultskyblock` 的 Mixin 报错。

### D-068 装 LSP 璀璨饰品（Lovely Sparkle Pieces），Curios 饰品战斗力层
状态：`active`（jar 已进实例 mods/，**未进游戏实测**）
理由：用户 2026-12-16 指着 MC 百科页（class/19947）定装。战斗力路线（D-043）的饰品 mod：一批 Curios 饰品（机动靴子、战斗戒指、夜视仪、赌徒套装 3/5 件触发）。依赖 Curios 已在包里（D-043 装的 9.6.1+1.21.1），jar 声明 `curios 9.4.2+1.21.1`（无上界）、`neoforge [21.1.60,21.2)`——实例 21.1.268 满足。
核过：`lovely_sparkle_pieces-1.0.0.0.jar`（1,139,865 字节，sha256 `d930b227c0a4326edc4e316225f817b20cff0f478b243b46cf0b76443bb6470e`，与 GitHub release 页标注一致；来源官方库 `roylinglrl/NEOFORGE-LovelyPieces1.21.1` release，1.0.0.0 发于 2026-11-14；CF 页无直接下载走 GitHub）。自带 zh_cn。许可 CC-BY-NC-SA（jar toml 与 CF 一致）——按 D-028 口径免费包可用。
代价/风险：① 作者自标「测试阶段，数值配方不保证平衡」，MC 百科标停更（末版 2026-11-14）；② 两件装备与 D-023 零保险冲突：「新手保护伞」死亡保留装备、「亵渎契约」（1.0 已改成不再翻倍玩家死亡掉落）——**先不进副本 loot 和商店**，真出物品了再定；③ 物品在 prices.json / shop.json 没有锚点，进箱子/商店要另配价；④ 套装效果会抬高副本战力，档位限时可能要重审；⑤ 全部未实测，要重启游戏才加载。
落地：staging `mcpack-dev/lsp-staging/`，实例 `mods/`（生效 .jar 31 个），与灾变/Cataclysm 共用 Curios 无冲突。

### D-069 每局副本落一份实测记录（raid-log.jsonl），当平衡依据
状态：`active`（2026-12-16 已实现、jar 已部署、启动加载通过，**未进游戏实测**）
理由：用户 2026-12-16 定「玩家每次副本都记录一下收获、击败，当平衡参考」。算账脚本给的是理论分布，这是真样本，能补数字设计三个缺口的原料：开箱数、撤离条件达成率分布、带入/带出净值（判玩家是否在变得保守）。
落地：新增 `dimension/RaidStats.java`——按维度记：spec id / 难度 / 维度族 / 限时、每个玩家的入场与离开背包快照（物品 id→件数）、开箱数、击杀（生物 id→只数，抄 `RaidObjectives.killsOf`）、提交扣掉的物品、撤离条件最终进度、结果（extracted / timeout / died / downed_lost / left / abandoned）与耗时。一局所有人都有结果时 append 一行 JSON 到 `<存档>/dungeonmanager/raid-log.jsonl`；维度被拆 / 关服时把剩下的收尾再写。**不存价格**——价值离线用 `prices.json` 折（价格表会改，记录只留事实）。
钩子：`RaidPreparation.enter`→onEnter（入场背包快照）；`RaidExtraction.finish`→extracted（传送前快照）；`RaidTimeoutHandler` 到点处死、`RaidDown.fail`→timeout / downed_lost；`ServerEvents.onPlayerDeath`（未被取消的）→died + 伤害来源 msgId；`RaidDimensionFactory.remove`→left；`ServerEvents.onServerStopping`→abandoned。开箱数用新 mixin `MixinRandomizableContainer`（打在 `RandomizableContainer.unpackLootTable` HEAD，player 是 ServerPlayer 时按维度 +1）。
代价：记录里不含价值字段（要离线算）；背包只拍净值，中途吃掉/丢掉/被怪偷走的看不出；`out_items` 在死亡局是「死时身上那份」= 丢失物；维度被拆时人已不在线的那一栏 `out_items` 是空 map。
验证：build exit=0；`dungeon-manager-1.0.0.jar` md5 `0d9e47883ac0a1b561d7405e61eef533` 已部署实例 `mods/`；启动到主菜单无 mixin/加载报错（05:57 日志：mod 列表含 dungeonmanager、bundled raid pool 40 条）。**还没进游戏跑过一局，raid-log.jsonl 一行还没生成。**

### D-070 玩法丰富三条方向都认可：副本词缀 / 撤离阶段追猎 / 长期目标线
状态：`active`（方向定，顺序和细节未定）
理由：用户 2026-12-16 对三条方向回「都不错」。三条都接在现有循环上（局与局之间只靠余额一根线）：**副本词缀**最便宜（`pool.json` 已数据包化，D-066，限时/收益倍率/额外条件/夜袭这类每局随机挂一条，改数值不用重编）；**撤离阶段追猎**居中（有人起读条就放精英或低配灾变 boss 追进舱，把站 10 秒变成真事）；**长期目标线**最重（进度/收集解锁灾变二周目或新商店货，缺它打完 40 个副本就没了再进的理由）。
代价：三条都没开工；词缀调参依赖 raid-log 真实样本（D-069 未实测，不能靠推算定倍率）；追猎要跟全队读条、到点处死、阵亡观战口径对齐（D-028/D-059）；目标线载体（任务书 / 进度 / 自定义收集）未定。顺序未定（我倾向词缀先行，追猎其次，目标线最后）；城市副本不在这一批里。

### D-071 项目上 GitHub 私库协作（Yzshhui/mcpack）
状态：`active`
理由：用户 2026-12-16 定「上传到 github，我将与朋友协作」。仓库 `https://github.com/Yzshhui/mcpack`（**private**，默认分支 main），根目录 `E:\Hermes_Program_WorkSpace\`，一次提交 161 个文件：`mcpack-agent/`（知识库 + AGENTS/README）+ `mcpack-dev/`（三个 mod 源码、build.sh、价目表脚本、WDA 扫描脚本、基地模板脚本、evidence 截图/日志）。不入库（`.gitignore`）：所有 `*.jar`/`*.class`/`build/`（含 Mojang 官方 jar 与第三方 mod jar，Mojang jar 和 ARR mod 不能进仓库）、三个 `libs/`、`_backup_*/`、缓存与临时文件、`research/` 与 `lootrun-reference/trade-src/`（第三方 mod 反编译源码）。
代价/待办：① 已发 collaborator 邀请给 GitHub 用户 `Eliotoliver`（write 权限，邮箱 210070142@qq.com，2026-12-16），待对方接受；② `build.sh` 里 `JDK_BIN`/`NF`/`LIB` 是这台机器的路径，换机器要改；③ 这台机器 `github.com` 的 https 直连被 reset（`api.github.com` 直连正常），所以本次是用 GitHub REST API（blobs→tree→commit→ref）推的，`git push` 走不通——本地 .git 的 HEAD 和远端 commit 内容相同但对象不同（远端 `17c1506`），以后推送要用 API 脚本或修好代理；④ 仓库目前 private，要公开得手动改。
