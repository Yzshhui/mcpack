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
状态：`active`（暂定，用户原话「暂且不给」，以后可能捡回来；**2026-12-17 部分修订：D-098 保险匣可在副本里把一组物品提前送出，其余照旧全损**）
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
理由：用户 2026-12-16 定「上传到 github，我将与朋友协作」。仓库 `https://github.com/Yzshhui/mcpack`（**2026-12-16 建库 private → 2026-12-17 已改 public**，用户定「不要隐藏了，让其他人可以下载」，默认分支 main），根目录 `E:\Hermes_Program_WorkSpace\`，一次提交 161 个文件：`mcpack-agent/`（知识库 + AGENTS/README）+ `mcpack-dev/`（三个 mod 源码、build.sh、价目表脚本、WDA 扫描脚本、基地模板脚本、evidence 截图/日志）。不入库（`.gitignore`）：所有 `*.jar`/`*.class`/`build/`（含 Mojang 官方 jar 与第三方 mod jar，Mojang jar 和 ARR mod 不能进仓库）、三个 `libs/`、`_backup_*/`、缓存与临时文件、`research/` 与 `lootrun-reference/trade-src/`（第三方 mod 反编译源码）。
代价/待办：① 已发 collaborator 邀请给 GitHub 用户 `Eliotoliver`（write 权限，邮箱 210070142@qq.com，2026-12-16），待对方接受；② `build.sh` 里 `JDK_BIN`/`NF`/`LIB` 是这台机器的路径，换机器要改；③ 这台机器 `github.com` 的 https 直连被 reset（`api.github.com` 直连正常），所以本次是用 GitHub REST API（blobs→tree→commit→ref）推的，`git push` 走不通——本地 .git 的 HEAD 和远端 commit 内容相同但对象不同（远端 `17c1506`），以后推送要用 API 脚本或修好代理；④ 已办（2026-12-17）：仓库由 private 改 public（`gh api -X PATCH repos/Yzshhui/mcpack -F private=false`，匿名 API 200、`archive/refs/heads/main.zip` 可直接下）。

### D-075 物品提示框加一行「回收 X」到手价（没有现成 mod，自己加在 mcpack_economy）
状态：`active`（2026-12-17 已实现、jar 已部署，**未进游戏实测**）
理由：用户 2026-12-17 提「鼠标悬浮到物品上显示物品详情，加一行价格」；Modrinth 没有能读自定义价目表往提示框写价的现成 mod（扫过，见 facts），自己加的代价是一行监听。口径定「显示到手价（回收价）」——跟回收终端同一份 `PriceTable`，玩家看到的数就是卖出去拿到的数；表里的「价值」不露出来。
落地：`mcpack_economy` 新增 `client/TooltipEvents`（`@EventBusSubscriber(modid = ..., value = Dist.CLIENT)` 监听 `ItemTooltipEvent`，在提示框末尾追加 `Component.translatable("tooltip.mcpack_economy.recycle_price", 金色数字)`）；取值走 `PriceTable.unitSell` + `isSellable` 过滤（含五折、耐久折价、硬币面值；0 价物品和带内容物容器不显示）。lang 加 `tooltip.mcpack_economy.recycle_price`：zh「回收 %s」/ en「Sells for %s」。jar 45,942 字节，md5 `7917c0a22274cb87700d70a34d6bad38`，已部署实例 `mods/`。
代价/待验：① 未进游戏看（位置、颜色、EMI 物品列表里会不会一起显示都要实测）；② 独立服务器上客户端价目表还是 jar 自带那份（D-066 口径），服务端 `/reload` 改过表后提示框的数会和服务端不一致——单机集成服共用静态表不受影响；③ 提示框悬停期间反复重建会反复调 `unitSell`（通配匹配有开销，量小、未测）。

### D-072 基地（主世界空岛）不刷怪：靠 SkyblockBuilder 的 spawn protection，只留刷怪这一类
状态：`active`（2026-12-17 已改配置，未进游戏实测）
理由：用户 2026-12-17 提「基地需要不生成怪物」。5×5 石英平台夜里就是合法刷怪面，空岛基地只是仓库，不该有怪。不写代码、不碰 gamerule：SkyblockBuilder 自带 `spawnProtectionEvents`（含 `mobs_spawn`）+ `spawnProtectionRadius`（chunk 半径、以原点 0,0 为中心、`|chunkX| < 半径` 且 `|chunkZ| < 半径`），`isOnSpawn` 还要求该维度是 skyblock 且是 spawnDimension（overworld）→ 副本维度（`dungeonmanager:raid_*`）完全不受影响。
改法（`config/skyblockbuilder/spawn.json5`，备份 `spawn.json5.bak-before-nospawn`）：`spawnProtectionEvents` 从 10 项砍到只剩 `mobs_spawn` + `mobs_spawn_egg`，`spawnProtectionRadius` 0 → 4（7×7 chunk ≈ 112×112 格）。砍其它 8 项是必须的——半径一开，`interact_blocks` 会连放/拆方块一起禁（非 op），`explosions`/`damage`/`healing` 也在圈里生效，基地直接没法用。**`mobs_spawn_egg` 必须留着**：`SpawnProtectionEvents.mobSpawn` 的开关判的是 `Type.MOBS_SPAWN_EGG`（javap 反查 SkyblockBuilder-21.1.39.jar 确认，像是 mod 写串了），只有 `mobs_spawn` 时处理器直接返回、什么都不拦；加上它之后天然刷怪会被取消，而刷怪蛋（SPAWN_EGG）/铁桶（BUCKET）/召唤（MOB_SUMMONED）/命令（COMMAND）四种 spawnType 仍放行。
代价：① 保护圈是硬边界，岛扩到 112 格以外就会重新刷怪，改 `spawnProtectionRadius` 一个数即可；② 只拦走 `SpawnPlacementCheck` 的刷怪，**幻翼（PhantomSpawner 走 finalizeSpawn）大概率不在内**，夜里三天不睡可能还会来；③ 未进游戏实测，要重启游戏才读配置。

### D-073 阵亡救助可见化：阵亡点立墓碑，复活图腾（商店道具）手持时前方 3D 箭头指向墓碑
状态：`active`（2026-12-17 已实现、两 jar 已部署实例，**未进游戏实测**）
理由：2026-12-17 实测反馈 D-059 的阵亡救助不可发现——切 spectator 后人从世界消失、只剩一条带坐标的聊天消息，救助入口「4 格内潜行右键方块/空气」也没提示。用户定：阵亡点摆个尸体或墓碑；指示箭头做成商店道具卖（例「满血复活队友」），手持时屏幕出现 3D 箭头指向尸体。
落地（`mcpack-dev/dungeon-manager/` + `economy/`）：
- 新方块 `dungeonmanager:grave`「墓碑」（`strength(-1)` 不可破坏 + `noOcclusion` + 光 7；多元素模型借原版 deepslate_tiles / polished_deepslate / gold_block 贴图，无 BlockItem、不进创造页）；阵亡时立在阵亡点（原地 air 就原地，被占往上挪 ≤4 格，再不成就硬放），救起 / 失救 / 维度被拆时移除。
- 不用道具（用户 2026-12-17 晚再次改口）：「墓碑 2 格内**持续右键墓碑**」读满 5 秒救起、回 3 心（`REVIVE_RANGE = 2`、`REVIVE_TICKS = 100`、`REVIVE_IDLE_TICKS = 12` tick 没再点到墓碑就断、进度归零重来）。实现：`ServerEvents.onRightClickBlock` 先走图腾，不是图腾且点的是 GRAVE 方块 → `RaidDown.onGraveClicked(player, pos)` 建/续读条（`Channel.lastClickTick`）；`RaidDown.tick` 推剩余、检查距离/右键间隔，超了就 `cancelChannel`。墓碑方块本身（GraveBlock）仍无方块交互。
- 新道具 `dungeonmanager:revive_token`「复活图腾」（贴图借原版不死图腾）；`shop.json` 加 1 条 **3900 余额**（20 → 21 条）——用户 2026-12-17 定「照着不死图腾定价」：prices.json 里 `minecraft:totem_of_undying` 价值 2600，`shop.json` 统一口径买价 = 价值 × 1.5 → ceil(2600 × 1.5) = 3900；手持（主手或副手）且在副本维度 → 服务端每 10 tick 发 `RaidGravePayload`（墓碑坐标；同维度没人等救就发 clear）→ 客户端 `RaidGraveArrowRenderer` 在视平面前方 2.6 格画金色 3D 箭头指向墓碑。
- 道具救（用户 2026-12-17 晚改口）：**墓碑 10 格内右键一下**（右键方块/空气都算，`ServerEvents.onRightClickBlock/Item` → `RaidDown.reviveWithTokenNear` 找同维度 10 格内最近的墓碑）立刻满血救起、消耗 1 个图腾；10 格内没有墓碑时右键**没有任何反应**（不取消事件、不给提示）。不再是「必须右键到墓碑方块」。旧的「潜行右键方块/空气」救助钩子已删。
- `downed_teammate` 文案去坐标改成「%s 阵亡了 · 墓碑留在原地」；downed 日志加墓碑坐标。
验证：两个 jar 编译 exit=0、已拷入实例 `mods/`（dungeon-manager md5 `1d4763879f77dc5a0d8529fd5df5728c`（2 格 / 持续右键改后重编）、mcpack_economy 现为 `7917c0a22274cb87700d70a34d6bad38`（另一会话后来重编，shop.json 仍是 21 条含 revive_token 3900））；用 `tools/launch-instance.py` 启动到主菜单正常（`Game took 70.684 s`，shop catalog 21 entries）。（有一次启动日志出现 `raid pool ... failed to parse (EOFException: Unexpected end of ZLIB input stream)`——那是读 jar 时撞上另一个会话正在重编覆盖同一个 jar，不修也恢复了，不是代码问题。）
代价/待验：① **没进游戏实测**（墓碑观感/位置/光、箭头大小角度、2 格内持续右键墓碑 5 秒是否救起、10 格内右键图腾满血救是否生效）；② 单人局仍直接原版死亡、不立墓碑（只有「维度里还有能救的人」才拦死亡）；③ 聊天消息去掉了坐标，玩家靠箭头找；④ 没拿图腾就没有方向指引（靠跑图看见墓碑）；⑤ 持续右键的间隔阈值 `REVIVE_IDLE_TICKS = 12`（0.6 秒）是估的——「按住右键时 vanilla 多久重发一次 use」没实测，太短容易点断、太长变宽，要进游戏调。

### D-076 装备显示耐久：装 Durability Viewer Continuation + Durability Tooltip 两个
状态：`active`（2026-12-17 三个 jar 已装实例、启动到主菜单加载通过，**未进游戏实测**）
理由：用户 2026-12-17 提「装备显示耐久（可以找现成 mod）」，问装哪个，用户「都要吧」。
落地：三个 jar 从 Modrinth 下载（sha1 与 API 一致）拷入实例 `mods/`，staging 在 `mcpack-dev/durability-staging/`——Durability Viewer Continuation 1.2.0-neoforge-1.21.1（HUD 常驻显示护甲/工具耐久 + 箭数 + 空格数 + 状态效果时长，GPL-3.0，md5 `52f4bdb4d48af1ca53d90989669059ba`）、Durability Tooltip 1.2.0-neoforge-mc1.21（鼠标悬停显示耐久数值，ARR 只能原样装，md5 `b9376510a3bd6c40b8b5de3f75722eff`）+ 它的必选前置 SuperMartijn642's Config Lib 1.1.8-neoforge-mc1.21（ARR，md5 `0428149c5db7bad43d75e6f758f47678`）。
待验：进游戏看 HUD 位置/字号、跟副本左侧倒计时 HUD 会不会叠；tooltip 耐久数字；config lib 首次启动生成的配置。

### D-074 禁用下界传送门：取消传输门生成 + 取消任何实体去 the_nether 的维度旅行
状态：`active`（2026-12-17 已实现、jar 已部署，**未进游戏实测**）
理由：用户 2026-12-17 说「禁用下界传送门」。主世界空岛只是仓库、游玩全在一次性副本维度（D-004/D-005），原版下界一开就能无限采集，把搜打撤的稀缺性整个绕过去；已经存在的门（命令/别的机制生成的）也要堵死。走 dungeonmanager 里两个事件，不装新 mod。
落地（`ServerEvents`）：① `BlockEvent.PortalSpawnEvent` 取消——`BaseFireBlock.onPlace → EventHooks.onTrySpawnPortal`，点亮黑曜石框时不生成传送门方块（火照点，框不变成门）；② `EntityTravelToDimensionEvent` 目标 `Level.NETHER` 取消——已存在的门、别的 mod 生成的门都传不过去（对所有实体生效）；③ 玩家在门边 8 格内 / 撞门时发 actionbar「下界传送门已禁用」（`gui.dungeonmanager.portal_disabled`；站在门里每 tick 都会重试传送，提示按 3 秒节流）；④ 日志 `blocked nether portal at <pos>` 可验证。
事实（javap 反查 21.1.268 的 `BaseFireBlock`）：`inPortalDimension` 只认 `Level.OVERWORLD` / `Level.NETHER` 两个维度 key，副本维度 key 是 `dungeonmanager:raid_N` 本来就不在列——副本里点火本来就生不成下界门，这条禁的实际是主世界基地（以及以后任何真下界门）。
事实（下界系灾变副本不受影响）：`burning_arena` / `soul_black_smith` 是运行时维度 `dungeonmanager:raid_N`（只借了 the_nether 的 dimension_type + 噪声/群系预设），进本走 `RaidPreparation.enter` 的 `teleportTo`，`EntityTravelToDimensionEvent` 比对的是目标 key 是否等于 `Level.NETHER` → 不等，不拦；副本里点火也生不成门。禁下界只堵「去真的 minecraft:the_nether」这一条路。
代价/待验：① 未进游戏实测（点火 → 不出门只见火、已有门走进不传 + 提示）；② 只禁下界，末地传送门和其它 mod 的传送门不管；③ 已存在的 `nether_portal` 方块不删，只拦传送；④ 这次构建把 D-073 的墓碑/复活图腾一起编进了 jar，D-073 记的 dungeon-manager md5 `f246fbf5` 已被覆盖，当前部署 md5 `84efa3c4`（172,352 字节）。

### D-078 副本内不能设置出生点：睡觉/命令把 respawn 设进副本维度一律不算数
状态：`active`（2026-12-17 已实现、jar 已部署，**未进游戏实测**）
理由：用户 2026-12-17 定「副本内复活点不算数，在副本内不能设置出生地」。原版 `ServerPlayer.startSleepInBed` 在判白天之前就调 `setRespawnPosition`（白天点床也设点），把出生点绑进副本维度会出四件事：死在副本里被床拉回副本（D-023/D-024 全损口径失效）、到点处死后复活又被 `RaidTimeoutHandler` 处死成死循环、撤离后主世界死亡被拉回旧副本、维度销毁后落主世界世界出生点且旧记录不清（`missingRespawnBlock=false` 分支会 `copyRespawnPosition` 抄旧点）+ 跨重启 `RaidDimensions.NEXT_ID` 从 1 重来导致 `raid_1` key 复用会撞上新局。机制逐条核过 1.21.1 官方 jar 字节码。
落地（`ServerEvents` 三个钩子 + 2 个方法，lang 加 `gui.dungeonmanager.spawn_blocked` zh「副本内不能设置出生点」/ en「Spawn points cannot be set inside a raid」）：
- `onSetSpawn` 拦 `PlayerSetSpawnEvent`（NeoForge 在 `ServerPlayer.setRespawnPosition` 开头调 `EventHooks.onPlayerSpawnSet`，可 cancel；取消 = 整个方法直接 return）：`getSpawnLevel()` 是 raid 维度且 `getNewSpawn() != null` → 取消 + 聊天栏提示 + 日志 `blocked respawn point in <dim> at <pos> (by <name>)`。床照常能睡（只是不算数）；清出生点（新位置 null）时 NeoForge 传进来的维度是 overworld，不会被拦。下界/末地族副本维度本来 `natural=false` 睡不了、床还会炸（`BedBlock.canSetSpawn = dimensionType.bedWorks()`）。
- `onPlayerLoggedIn` 清脏记录：`getRespawnDimension()` 是 raid 维度 → `setRespawnPosition(null, null, 0, false, false)`（= 没设过），日志 `cleared stale raid respawn point of ...`。
- `onRespawnPosition` 兜底：`PlayerRespawnPositionEvent` 里 `DimensionTransition.newLevel()` 是 raid 维度 → 换 `new DimensionTransition(overworld, player, DimensionTransition.DO_NOTHING)`（主世界世界出生点）+ `setCopyOriginalSpawnPosition(false)`（旧点不抄给新身体）+ 清旧记录，日志 `redirected respawn of ... out of raid dimension ...`。
验证：build exit=0（只有既有 deprecation 警告）；`dungeon-manager-1.0.0.jar` 173,729 字节 md5 `96a5e0801286d73b8471a543e113253a` 已拷入实例 `mods/`（这次构建的源码已含 D-077 的终端面板 272×236 改动，覆盖 D-077 记的 `4550277b`）；`tools/launch-instance.py` 启动到主菜单，dungeonmanager 正常加载（`loaded bundled raid pool (40 entries)` / `init`）、无新报错，启动后已关掉。D-073/D-074 记的旧 md5 被本次覆盖。
代价/待验：① 未进游戏实测（副本里点床 → 聊天栏出提示 + 日志 blocked；之后死一次回主世界且不再回副本；重进世界清脏记录）；② 不拦「睡」本身——床还能睡（跳夜），只是不算出生点；③ 老存档里已指向 raid 的 respawn 记录进世界时自动清掉，玩家原来的主世界床早已被覆盖、回不去；④ `/spawnpoint` 在副本里同样被拦。

### D-077 副本终端面板缩到 272×236，「开始探索」钉在右栏右下角
状态：`active`（2026-12-17 已改、jar 已部署，**未进游戏实测**）
理由：用户 2026-12-17 提「副本终端 UI 太大，可能显示不完全」+「进入副本的按钮放到右侧详情页右下角固定（不随滚动滚动）」。原面板 300×316 在小窗口 / GUI 缩放 4 下会顶出屏幕：javap 反查 21.1.268 `com.mojang.blaze3d.platform.Window.calculateScale`，缩放循环条件是 `width/(scale+1) ≥ 320 && height/(scale+1) ≥ 240`，逻辑屏最小 320×240。
落地（`mcpack-dev/dungeon-manager/.../client/RaidPortalScreen.java`）：`PANEL_WIDTH/PANEL_HEIGHT` 300×316 → 272×236；左栏 13 项 `ROW_HEIGHT/ROW_GAP` 18/20 → 14/16、`LIST_TOP` 22→20、`LIST_X` 8→6、`LIST_WIDTH` 110→92；右栏 `INTRO_X` 126→108、`INTRO_WIDTH` 156→146、`VIEW_TOP` = LIST_TOP = 20；「开始探索」从左栏底部移到右栏右下角（80×18，贴 `BOTTOM_PAD` 8 → y=210..228），固定不随滚动，滚动区在它上方结束（`viewHeight() = imageHeight − 8 − 18 − 4 − VIEW_TOP = 186`），中间加一条横线隔开；没选中时 `startButton.active = false`（点选项后变亮）。副本内撤离面板 190×120 没动；滚轮判定/剪裁/滚动条都跟着 `viewHeight()` 走，无需另改。
几何核对：13 行末行底 226 < 236；左栏按钮右沿 98 < 竖线 101；右栏文字右沿 254、滚动条 261..264、按钮 184..264 × 210..228。
验证：`build.sh` exit=0（只有既有警告）；`dungeon-manager-1.0.0.jar` 172,291 字节 md5 `4550277bdae9e8c23ddab8360ebc3c79` 已拷入实例 `mods/`（覆盖 D-074 记的 `84efa3c4`）。
代价/待验：① 未进游戏看画面（14 高的左栏按钮字是否完整、右栏 146 宽折行、固定按钮条观感）；② 面板 236 高在逻辑屏 240 时表头上只剩 2px 余量，比原来紧。

### D-081 动态光源装 Sodium Dynamic Lights（+ TxniLib、Sodium Options API 两个前置）
状态：`superseded` → 同一天改按「最轻量」口径换成 Wick（见 D-083）
理由：用户 2026-12-17 提「需要动态光源」。包里已有 Sodium 0.8.15，选 LambDynLights 系的 Sodium 移植版最省事——手举火把 / 燃烧生物 / 发光掉落物照亮周围，跟现有 Sodium+Iris 渲染管线走同一套 light data。
落地（Modrinth API 2026-12-17 查，版本均为 1.21.1 neoforge 的最新构建，sha1 与 API 一致）：`sodium_dynamic_lights-2.0.1+1.21.1-neoforge.jar`（510,312 字节，sha1 `852dd14306bbe67f89da9ec7d8edb6f71a08c975`，MIT，20.9M 下载，2026-12-14 发布）+ 必选前置 `txnilib-2.1.0+1.21.1-neoforge.jar`（718,922 字节，sha1 `5e1bf8d61cb1f7af8d13adda8913770066e7ae45`，MIT）+ `sodium_options_api-2.0.0+1.21.1-neoforge.jar`（404,846 字节，sha1 `d5dd256b2dad4860366a9712a31c9531c3f1ebab`，LGPL-3.0-only）。三个 jar 已拷入实例 `mods/`，staging 在 `mcpack-dev/dynamiclights-staging/`。
验证：`tools/launch-instance.py` 启动到主菜单 41.5 s 正常，日志 `[LambDynLights] Initializing SodiumDynamicLights...`、`Sodium Options API: Gave the settings of 1 mod(s) to Sodium`，生成 `config/sodiumdynamiclights-client.toml`，无崩溃；`mixins.json` 的 minVersion 0.8、`sodium.*` 三个 mixin 同时带 `me.jellysquid`（旧包名）和 `net.caffeinemc`（Sodium 0.8 的包名）两套目标，启动日志里只有旧的 `me/jellysquid/...` ClassNotFound 警告（Sodium 0.8 已改名，预期内无害）。
代价/待验：① 未进游戏实测（手持火把/火把丢地上/燃烧的怪是否照出光、跟 Iris 光影同开有没有冲突、DH 远景亮度）；② 没装它之前包里没有任何动态光，这是新增的客户端渲染层；③ 换 Sodium 版本要重查 mixin 目标包名；④ 顺带发现 `lovely_sparkle_pieces` 有个 `new_item` 模型加载失败（既有问题，非本次引入）。

### D-079 商店货单重排：下架 RS 合成中间件，上架合成终端 / 煤炭 / 木炭 / 铁剑
状态：`active`（2026-12-17 已改、jar 已部署，**未进游戏实测**）
理由：用户 2026-12-17 定「商店卖铁剑、合成终端和用于发电的煤炭；RS 的基础组件不要卖了没啥用」（附一句：不了解 RS 怎么用才会卖这么离谱）。按 D-052 搜打撤口径——商店卖的是能直接用的成品，不是合成链中间件：三档处理器（basic/improved/advanced_processor）和四档存储元件（1k/4k/16k/64k_storage_part）买回去还要自己搓，下架 7 条。
落地：`data/mcpack_economy/shop.json` 21 → 18 条。
- 下架：refinedstorage 的 basic_processor / improved_processor / advanced_processor / 1k_storage_part / 4k_storage_part / 16k_storage_part / 64k_storage_part
- 新增：minecraft:coal 29（价值 19 ×1.5，发电机燃料）、minecraft:charcoal 5（价值 3 ×1.5）、minecraft:iron_sword 213（价值 142 ×1.5）、refinedstorage:crafting_grid 3377（「合成终端」，RS jar zh_cn 确认 name 就是「合成终端」，价值 2251 ×1.5）
- 保留：cable 27、controller 2375、disk_drive 2432、grid 2237（终端）、1k/4k/16k/64k 存储磁盘 761/2543/8528/29712、4 档发电机 3716/10391/15401/24764、pair_link 50、revive_token 3900
定价口径沿用 D-055/D-065：买价 = ceil(prices.json 价值 × 1.5)；crafting_grid 的 2251 本来就在 D-055 加的 76 条 refinedstorage 价里，不用动 prices.json。
验证：`build.sh` exit=0；jar 内 `shop.json` 18 条、`prices.json` 948 条（未动）；`mcpack_economy-1.0.0.jar` 45,917 字节 md5 `5b6ac4ae8dff87446068194e1cbc860d` 已拷入实例 `mods/`；未启动游戏。
代价/待验：① 未进游戏看商店页（两列 18 行、物品名和价格显示、扣款发货）；② 铁剑按满耐久价值卖 213（没做耐久折价），回收只给 71（142×0.5）；③ 木炭 5 是自家「烧制燃料费」价值（D-064）推出来的，等于变相卖燃料；④ 线缆还留着（网络必需消耗品，不算合成中间件），要一起下架就删这一条；⑤ 显示顺序改成煤炭→铁剑→RS 套装→磁盘→发电机→道具，ShopBuyScreen 按 shop.json 顺序排。

### D-084 紫水晶系降价：碎片 45→15，派生的块 / 染色玻璃 / 望远镜 / 校准幽匿感测体跟着算
状态：`active`（2026-12-17 已改、jar 已部署，**未进游戏实测**）
理由：用户 2026-12-17 提「紫水晶适当降价，玩家找到一个紫水晶洞就大发特发」。原价碎片 45（回收 23/片）：副本维度里紫水晶洞可挖（紫水晶块 = 4 碎片，晶簇也掉 4 片），一洞几百片 → 四五千余额，比一局副本其他收益都肥，风险却只有运气。
落地（`prices.json` 价值表，回收仍 = ceil(价值 × 0.5)）：
- `minecraft:amethyst_shard` 45 → **15**（回收 23 → 8，跟铜锭回收 14、煤回收 10 相比低一档）
- `minecraft:amethyst_block` 180 → **60**（4 碎片 = 1 块，同步；回收 90 → 30）
- `minecraft:tinted_glass` 92 → **32**（4 碎片 + 1 玻璃 = 2 块，ceil((4×15+3)/2)）
- `minecraft:spyglass` 101 → **71**（2 铜 28×2 + 1 碎片 15）
- `minecraft:calibrated_sculk_sensor` 135 → **45**（3 碎片；sculk_sensor 本身无价）
后三条必须一起改，不然「碎片便宜 → 搓成 tinted_glass 卖回去」会套利。配方按 `mc-1.21.1-official-client.jar` 的 `data/minecraft/recipe/*.json` 核过。
落地方式：直接改 `mcpack-dev/economy/src/main/resources/data/mcpack_economy/prices.json`；补丁脚本 `mcpack-agent/mcpack-dev/price-baseline/apply_amethyst_price.py`（幂等）——`gen_prices.py` 的锚点 `minecraft:amethyst_shard` 仍是 45，**重跑生成脚本后要再跑一次补丁**，不然退回原价。
验证：jar 内 prices.json 948 条、五条新值核对（15/60/32/71/45）、shop.json 18 条不变；`mcpack_economy-1.0.0.jar` 46,177 字节 md5 `40f493a9fe124deb63111e7729baaabd` 已拷入实例 `mods/`（覆盖 D-079 的 `5b6ac4ae` 和 D-080 修 的 `a11aca1c`，本次构建含 `Balance.copy` 余额修复）；未启动游戏。
代价/待验：① WDA 箱子里也会出紫水晶碎片（`wda_perchest.json` 0.13/箱），开箱收益跟着略降，量很小；② 紫水晶蟹掉落物 `cataclysm:amethyst_crab_meat 140` / `_shell 280` 没动（boss 掉落，不是晶洞货）；③ 紫水晶簇/芽/母岩本来就无价；④ 15 是拍的，真手感要看实测（一洞现在约千五余额）；⑤ 未进游戏看回收口/提示框数值。

### D-080 修：玩家死亡后余额清零（持久 NBT 根键不随玩家实体克隆）
状态：`active`（2026-12-17 已实现、jar 已部署，**未进游戏实测**）
理由：用户 2026-12-17 反馈「阵亡时候银行里面的钱也会清零什么鬼」。根因（javap 反查 neoforge-21.1.268-client.jar 字节码）：余额存在玩家 `getPersistentData()` 的根键 `mcpack_economy:balance`，而 `ServerPlayer.restoreFrom`（只有 `PlayerList.respawn` 在死亡重生时调）只把持久 NBT 里的 `"PlayerPersisted"` 子标签抄给新实体（字节码偏移 362–394），其它根键全丢 → 死一次余额归 0。换维度（进/离副本走 `changeDimension`）不克隆实体、不经过 `restoreFrom`，所以只有死亡这条路丢钱。
落地：`Balance.copy(from, to)`（旧实体有该键就拷到新实体，值仍 clamp ≥0）；`EconomyMod` 构造器挂 `NeoForge.EVENT_BUS.addListener(EconomyMod::onPlayerClone)`，`PlayerEvent.Clone` 里无条件调 `Balance.copy(event.getOriginal(), event.getEntity())`（不依赖 `isWasDeath()`）。键名/位置不变，老存档余额不用迁移。
验证：`build.sh` exit=0（只有既有警告）；`mcpack_economy-1.0.0.jar` 46,173 字节 md5 `a11aca1c5649e192fd2c1ac103922799` 已拷入实例 `mods/`（覆盖 D-079 的 `5b6ac4ae`）；javap 确认 `onPlayerClone` 已编译进 jar、`<init>` 里注册；**未启动/未进游戏实测**（游戏当时还开着，要重启才加载新 jar）。
代价/待验：① 已经丢掉的余额没得救（旧存档里那些玩家余额已是 0）；② 待验：进世界记下余额 → 死一次（主世界或副本到点处死）→ 重生后余额还在；③ 顺带确认 `PlayerEvent.Clone` 在「难度锁困难 / 双人阵亡取消死亡事件」这些路径上不互相干扰（阵亡被取消时不走 restoreFrom，不触发 Clone）；④ 持久 NBT 里其它根键若以后有人存东西，同样会丢，要存就存 `PlayerPersisted` 子标签或也挂 Clone。

### D-083 动态光源改选 Wick（单 jar、无前置、客户端），撤掉 Sodium Dynamic Lights 三件
状态：`active`（2026-12-17 已换 jar 实装、启动加载通过，**未进游戏实测**）
理由：用户 2026-12-17 在 D-081 装完后提「要求最轻量」。已装的 Sodium Dynamic Lights 要拖 3 个 jar（SDL + TxniLib + Sodium Options API，约 1.6MB）和两个额外 mod；Wick 是 1 个 jar、101,847 字节、零依赖、纯客户端，声明支持 Sodium/Embeddium/Iris，还带配置能关掉别的玩家和怪的光源省性能。
对比过的候选（Modrinth API 2026-12-17）：Wick 1.1.2+neoforge-mc1.21-1.21.1（`wick-neoforge-1.1.2+mc1.21-1.21.1.jar`，101,847 字节，sha1 `3b02017cd2d7a7a9868933d9df8a3d8ded3a40e9`，MIT，2026-12-16 发布，下载量只有 89，很新）；CreepermeYT 的 Dynamic Lights 是服务端 datapack 打包成 mod（347KB，无依赖，但要走每 tick 的 function/predicate 占服务端 tick、跟副本/保护逻辑抢世界，排除）；Lightweight Lights 只有 4 种手持物、24KB datapack；Tschipcraft 的 Dynamic Lights 在 neoforge 上还要求 Fabric API/QFAPI，排除。
落地：从实例 `mods/` 删掉 `sodium_dynamic_lights-2.0.1+1.21.1-neoforge.jar`、`txnilib-2.1.0+1.21.1-neoforge.jar`、`sodium_options_api-2.0.0+1.21.1-neoforge.jar`，删 `config/sodiumdynamiclights-client.toml`，拷入 Wick 到 `mods/`；staging `mcpack-dev/dynamiclights-staging/` 里两份 jar 都留着可回退。
验证：`tools/launch-instance.py` 启动（进程 36876），日志 `Found mod file "wick-neoforge..."`、mod 列表含 `Wick 1.1.2+mc1.21-1.21.1 (wick)`、无 Wick 相关报错/Mixin 报错；生成 `config/wick.json`（默认 enabled/heldItems/others/droppedItems/burning/glowingMobs true，enchantedGlow false，range 64，maxSources 48）；跑到资源重载后被手动结束，日志无异常。**没在游戏里看过光**。
代价/待验：① 很新（1.1.2 发布仅一天、下载 89），混入 mixin 插件按 Sodium 是否存在决定是否挂 `sodium.AoFaceDataMixin`，启动无报错但不能替代实测；② 用户当时还开着的那局游戏（进程 24116，02:29 启动）里加载的仍是旧 SDL、要重启才换成 Wick；③ 待验：手持火把/丢地上/燃烧怪发光、跟 Iris 光影同开、DH 远景；④ 配置 `config/wick.json` 可整体关动态光或只留自己的光。

### D-082 灾厄营地（illager_campsite）难度 1 → 2，撤离条件换提交羊毛×16 + 小麦×16；终端空难度档不列
状态：`active`（2026-12-17 已改池子数据 + RaidTier 空档过滤，jar 已部署、启动加载通过，**未进游戏实测**）
理由：用户 2026-12-17 定「现有的难度1灾厄营地升级为难度2，撤离条件也相应修改」。原条件「携带铁锭 ×4」有硬伤——营地 9 个池箱里只有主街 `illager_campsite_street_6_main`（`start_pool` 唯一元素、必生成）那 1 个地图箱给铁，其 `rolls 1–2` 一池三选一（木炭 8–24 / 煤炭 8–24 / 铁锭 8–16，各权 1），所以任何铁锭门槛约 44% 的局才凑得够，不合 D-036「一定凑够」口径（全结构铁期望 0.67/箱 ×9 = 6 正好只来自这一个箱）。新条件取营地最稳的两类货、从「不扣的携带」变「要交的通行费」：羊毛 16（帐篷表，每箱期望 4.40，池 39.6）+ 小麦 16（补给表，4.72，池 42.5）。
改法：`data/dungeonmanager/raid/pool.json` illager_campsite → difficulty 2、requirements = SUBMIT white_wool 16 + SUBMIT wheat 16（限时 30 分钟 / 余量 40 / 不锁时间不动）；难度 1 档因此空掉 → `RaidTier.active()` 只列有成员的档（终端左/右栏、按钮计数全改走它），`RaidTier.pick` 空档回 null、`RaidPreparation.begin` 记 warn 返回 false；左栏 4 档变 3 档（难度 2/3/4，成员 7/12/12），总项 13 → 12。
验证：build exit=0；jar 173,964 字节 md5 `9d72b5df7bf9300a20364ef302a6f8d0` 已拷入实例 `mods/`（覆盖 D-078 记的 `96a5e080`）；`launch-instance.py` 起到主菜单，日志 `raid pool loaded from pack 'mod/dungeonmanager' (40 entries)`，dungeonmanager 无报错，已关。
代价/待验：① 未进游戏实测（左栏是否只剩难度 2/3/4 + 9 个灾变 = 12 行、点难度 2 右栏 7 个成员含灾厄营地、两条提交条件名字正常）；② 16/16 按模板池上界估（帐篷箱 4 + 补给箱 4），单局实际生成几个帐篷/补给箱没实测，凑不够就降；③ 难度 1 档没了，以后要难度 1 得往池子里加条目。

### D-085 难度 1 档补上：修道院（monastery）+ 旅商营地（merchant_campsite）入池；副本里铁傀儡默认敌对
状态：`active`（2026-12-17 已改 pool.json + 铁傀儡拉仇恨，jar 已部署、启动加载通过 42 条，**未进游戏实测**）
理由：用户 2026-12-17 定「难度1换成那个村庄或者修道院，并且铁傀儡默认敌对」——D-082 把灾厄营地升到难度 2 后难度 1 空档，现在用两个之前判「太穷没进池」的补上，两个都放（难度 1 随机），想只留一个删一条即可。修道的静态实体是 1 铁傀儡 + 1 村民（无刷怪笼），原版铁傀儡中立，所以把副本维度里的铁傀儡改成默认敌对，它的「打」才算数（击杀铁傀儡 1 当条件）。
改法：
- `pool.json` 追加两条（放在 WDA 段末尾、灾变之前，池子 40 → 42）：`monastery` 20 分钟 / 难度 1 / 不锁 / 击杀铁傀儡 1 + 提交蜜脾 3（每箱期望 1.03）；`merchant_campsite` 15 分钟 / 难度 1 / 不锁 / 提交铁锭 4（帐篷表 4.33/箱 + 地图箱 2.25/箱，9 箱池合计 ~15）。两条都 borderMargin 40、overworld。
- `RaidTimeoutHandler.angerIronGolems`：每秒（`check` 里、有玩家时）遍历副本维度所有 `IronGolem`，目标不是活人玩家就在 48 格内找最近的活人玩家（跳过观战/阵亡），`setPlayerCreated(false)` + `setPersistentAngerTarget(uuid)` + `setRemainingPersistentAngerTime(1200)` + `setTarget(player)`。依据（javap 核过 1.21.1 字节码）：`IronGolem` 实现 `NeutralMob`，`aiStep` 每 tick 调 `updatePersistentAnger(level, true)`；目标是玩家且 flag=true 时仇恨计时**不递减**，所以一旦钉上就持续敌对，丢目标后下一轮补。击杀条件按 `minecraft:iron_golem` 走现有 `RaidObjectives.onKill`。
- `zh_cn/en_us` lang 补 `gui.dungeonmanager.raid.merchant_campsite`（旅商营地 / Merchant Campsite，WDA zh_cn 地图名来源）；monastery 的 key 早就有。`RaidTier` 成员现数 **2/7/12/12**，终端左栏 13 项（原先 D-082 的空档过滤保留，以后再有空档照样不列）。
验证：build exit=0；`dungeon-manager-1.0.0.jar` 174,690 字节 md5 `0f204b2f3713d19781306f0685f0c9b6` 已拷入实例 `mods/`（覆盖 D-082 的 `9d72b5df`）；`launch-instance.py` 起到主菜单 44 s，日志 `loaded bundled raid pool (42 entries)`，无 ERROR，已关。
代价/待验：① 未进游戏实测（左栏 13 项 = 难度 1–4 + 9 灾变、点难度 1 右栏 2 个成员；修道院铁傀儡是否主动追人、击杀计数是否 +1、`提交蜜脾 3` 够不够；旅商营地能否 locate 到、9 箱实际开几箱）；② 「那个村庄」我按 `merchant_campsite`（旅商营地，之前说它是小村庄那个）理解——若要的是疆盗村落/蘑菇村落（已在难度 3 池里）得挪；③ 修道院 jigsaw 的 villagers 关节每次还会再抽鬼/村民（`iron_golem_normal_0` / `villager_normal_0`），实际可能不止 1 只敌对铁傀儡，实测若太狠可把拉仇恨范围再收小；④ `merchant_campsite_iron_golem_normal_0.nbt` 里只有 1 个 jigsaw 块没有实体，所以旅商营地实际可能一只铁傀儡都不出（WDA 自己的怪）；⑤ 阈值都是按池上界估，凑不够就降。

### D-086 商店购买页改成「选中 + 右下角购买」，加数量选择（防误点即买）
状态：`active`（2026-12-17 已实现、jar 已部署，**未进游戏实测**）
理由：用户 2026-12-17 提「不能点击即购买，误触怎么办？在右下角添加购买按键和数量选项」。原来点一行货单直接发 `clickMenuButton(100+序号)` 扣款发货，点歪一下钱就没了。参考：LootRun 官方指南第 6 节（左栏货单 → Select entry → Select amount → Press **Buy**，同一套经济来源的参考实现）；SimpleShop 插件把数量做成 `-64/-16/-1/+1/+16/+64` 一排快捷按钮。
改法（`mcpack_economy/client/ShopBuyScreen` 重写 + `ShopTerminalMenu`）：
- 点货单只设 `selected`（客户端本地状态），选中行深色底 + 左侧 `>`，再点同一行不动、换行数量重置 1。ESC 仍回商店终端页。
- 右下角：`-16 / -1 / [数量] / +1 / +16` 数量条 + 绿色「购买」按钮（80×18），合计金额在按钮左边（够钱金色、不够红色），没选商品/不够钱时购买按钮灰掉点不动。
- 数量上限 = 该物品堆叠上限（铁剑、发电机、磁盘、连结石、复活图腾 → 1，煤炭/线缆/煤炭一类 64）；`ShopTerminalMenu.BUY_COUNT_RANGE = 64`，按钮 id = `100 + 序号*64 + (数量-1)`，服务端一次解出 index+count（不记状态、不加网络包）；`buy()` 按 `price × count` 扣款、`copyWithCount` 发货、数量夹到 1..堆叠上限（服务端也校验，防改包）。
- 面板 360×200 → **296×220**：逻辑屏最小 320×240（`Window.calculateScale`），原来 360 宽在高 GUI 缩放下会被裁。两列各 137 宽、行高 14（18 条 = 9 行），列表到 y146，分隔线 y150，数量条 y152，购买按钮 x208..288 / y194..212。
- 删 `gui.mcpack_economy.shop_hint`（「点击购买 1 个」），新增 `buy`「购买」/ `total`「合计 %s」/ `no_selection`「未选中商品」（中英）；`message.mcpack_economy.bought` 参数变 4 个（名 × 数量，花费，余额）。
验证：build exit=0；jar `mcpack_economy-1.0.0.jar` 48,596 字节 md5 `078a443a4bfe9ccaeb521ea067b16e43` 已拷入实例 `mods/`（覆盖 `40f493a9`），jar 内 shop.json 18 条 / lang 新键在 / class 条目与上一份一一对应；流水核对过 18×64 个按钮 id 无撞号（100..1251）、几何不重叠。未启动游戏（当时另一个会话在用实例）。
代价/待验：① 未进游戏看画面（行高 14 的图标是否挤、数量条 5 个小格的字、按钮灰色态、点击区域）；② 货单加到超过 18 条时没滚动条、行高会压到 10 下限后溢出（原来也一样，要加滚动再说）；③ 每次购买数量不记住（换行重置 1），要连买多个非堆叠物得点多次；④ 数量步进只做了 ±1/±16 按钮，没做右键/滚轮。

### D-088 连结石外观重做：两个模型各出一版，用户挑（候选 A = ds4.1-flash 版已出，未部署）
状态：`active`（2026-12-17 用户「用ds的吧」选了候选 A = ds4.1-flash 版，**已写进 mod + 重编 jar + 拷进实例 mods**；B = minimax-m3 版不用，文件留在 staging 备查）
落地：`dungeon-manager/src/main/resources/assets/dungeonmanager/models/item/pair_link.json` 换成候选 A（md5 `b244f822`）；`dungeon-manager-1.0.0.jar` 188,028 字节 md5 `fe52a81e`（覆盖上一版 `76c19012`）已拷入实例 `mods/`，jar 内该文件与 staging 一致；`launch-instance.py` 起到主菜单（168 s），日志无 pair_link 模型报错/无 Invalid rotation/无新 ERROR，已杀进程。未进游戏翻背包看真实图标。
理由：用户 2026-12-17 定「连接石的外观需要弄，让 ds4.1fl 和 minimaxm3 弄，我选」。原外观是占位（`models/item/pair_link.json` 直接引用 `minecraft:item/amethyst_shard` 平面贴图，D-059 那版就没做过模型）。
候选 A（ds4.1-flash，`mcpack-dev/pairlink-appearance/candidate-a-ds41flash/`，`final.py` 生成 `pair_link.json` + `preview.png` + `preview_icon32.png`）：parent `minecraft:block/block` 的多元素模型，不新画贴图、全借原版——金环（`gold_block`，左上、平面内 −22.5°）+ 紫晶环（`amethyst_block`，右下、平面内 +22.5°）斜扣，两环下方 V 口塞一块 4 片错落的闪长岩（`diorite`）石头；12 个元素；display 里 gui 旋转 [30,225,0]、scale 0.72。试过并否掉的：两环同向平行（只读成前后叠的两个框）、把一环转 45°/90° 立起来（GUI 视角里那环缩成一根竖条）、中央金扣/金箍（把相扣处盖乱）。预览用 `mcpack-dev/tools/model-preview/render_model.py`（本机 PIL 装坏了缺 Image.py，临时用 uv 装的 Pillow 3.12 + PYTHONPATH 跑的）。
候选 B（minimax-m3，`mcpack-dev/pairlink-appearance/candidate-b-minimaxm3/`）：派发方式是直接走 opencode-go 网关调 minimax-m3（`delegate_task` 的子代理只会继承我的模型，不能按子代理指定模型）；它回了 10 个元素——竖着的青金石环（`lapis_block`）+ 横着的金环（`gold_block`），中间深板岩/红石小方块 45° 转角当结点，JSON 校验全过（角度合法、贴图原版存在），预览同目录 `preview.png`。
代价/待验：① 没进游戏看真实观感（GUI 图标、手持、掉地上）；② 贴图是原版方块像素纹，不是画的材质；③ 用户挑完才写进 dungeonmanager 资源目录并重编 jar。

### D-087 旅商营地进本补刷 3 只敌对铁傀儡；副本维度里村民拒绝交易
状态：`active`（2026-12-17 已实现、jar 已部署、启动加载通过 42 条，**未进游戏实测**）
理由：用户 2026-12-17「三只吧，然后这两个副本的村民都拒绝交易」——旅商营地（merchant_campsite）在难度 1 池里，用户反馈「这营地又肥又安全」（9 箱、单箱 13.6 件，全是铁/煤/羊毛/粮，原结构一只敌怪都没有）。铁傀儡前一步已改成副本内默认敌对（D-085），补刷数量直接变压力；村民交易会绕开搜打撤的经济（副本里拿绿宝石换物资），统一禁掉。
改法：
- `pool.json` 的 merchant_campsite 加 `"extraGolems": 3`；`RaidSpec` 加 record 分量 `int extraGolems`（默认 0，四个简构造 + with* 都带过去，`RaidPoolLoader` 读 `extraGolems` 缺省 0）；`RaidPreparation.enter` 进本后 `spawnExtraGolems` 绕撤离舱 10–15 格、按角度均分 + 随机抖动取 WORLD_SURFACE 落点（先 `raid.getChunk` 载区块），`EntityType.IRON_GOLEM.create` + `setPlayerCreated(false)` + `setPersistenceRequired()` + `addFreshEntity`，日志 `spawned N extra iron golem(s) for <id> around pod <pos>`。
- `ServerEvents.onVillagerInteract` / `onVillagerInteractSpecific` 两个事件都挂（不同点击路径）：目标是 `AbstractVillager`（村民 + 流浪商人）、玩家在副本维度 → `setCanceled(true)` + 动作栏 `gui.dungeonmanager.villager_refuses`（zh「村民拒绝交易」/ en「The villagers refuse to trade」）。规则对**全部副本维度**生效，不只难度 1 这两本（池里有村民的还有绿荫酒吧）。
验证：build exit=0（Heightmap 在 `net.minecraft.world.level.levelgen`）；jar 175,977 字节 md5 `3ffdf95d8d7ba88b5d49817a50511776` 已拷入实例 `mods/`（覆盖 D-085 的 `0f204b2f`）；`launch-instance.py` 起到主菜单，日志 `loaded bundled raid pool (42 entries)`、无 ERROR，已关；jar 内 pool.json merchant_campsite extraGolems=3、zh_cn 有 villager_refuses 键。
代价/待验：① 未进游戏实测（开一局旅商营地看日志 `spawned 3 extra iron golem(s)`、三只是否追人、落点在地面还是悬空/落水；右键村民只出动作栏「村民拒绝交易」且交易界面不打开，修道院/绿荫酒吧同理）；② 3 只一起上对难度 1 可能偏狠（100 血、15 伤、48 格仇恨）；③ 落点只看高度图，悬崖/水里会摔/泡水；④ 补刷在 `enter` 一次做完，双人局共用同一批 3 只。

### D-088 0 价范围扩到「随手捡到的杂碎」；附魔物品价值要显著更高
状态：`active`（2026-12-17 已实现、economy jar 已部署，**未进游戏实测**）
理由：用户 2026-12-17 指出。D-063 的 0 价只砍了泥土/石头/木头那一族，`prices.json` 里现在仍有 granite 76、diorite 42、andesite 25、smooth_basalt 3、snowball 1、snow_block 4、wheat_seeds 3 / beetroot_seeds 3 / melon_seeds 3 / pumpkin_seeds 5 这类杂碎；`minecraft:enchanted_book` 在价目表里**没有条目**（不收、不显示）；附魔装备/工具只按物品 id 算价不看附魔（`PriceTable.unitSell` 只按耐久折一次）。
口径：能随手挖到/种出来的碎货一律 0 价（岩石族含磨制/台阶/楼梯/墙、砂岩族、雪球/雪块/雪、各类种子、黏土球……）；附魔是价值来源——附魔书有底价 + 每条附魔按等级加价，附魔的工具/装备同样在耐久折价之前加。
定稿（用户 2026-12-17）：**羊毛 / 砖 / 纸 / 线 / 蘑菇这类不归零**（「不归零」）；附魔**分档**，按原版附魔的「经验等级消耗」计价 + 多附魔协同 1+1>2。
落地：
- 0 价：`price-baseline/apply_junk_zero.py` 从 `prices.json` 删 39 条（花岗岩/闪长岩/安山岩三族各 7 条含磨制·台阶·楼梯·墙、平滑砂岩族 6 条、平滑玄武岩、雪/雪块/雪球、黏土/黏土球、6 种种子）→ 948 → **909 条**；羊毛 12 / 纸 4 / 线 12 / 砖 7 没动。
- 附魔加价（`PriceTable.enchantValue(stack)` + `unitSell`）：每条附魔取 `(getMinCost(L) + getMaxCost(L)) / 4` = 该等级的需求经验等级（原版附魔台 cost 区间中点折半），× `ENCHANT_PRICE_PER_XP_LEVEL = 10.0` 进「价值」口径；多条附魔整体再 × `1 + 0.15 × (条数 − 1)`（`ENCHANT_SYNERGY`，1+1>2）；诅咒（`EnchantmentTags.CURSE`）不计价也不计入条数；装备挂 `DataComponents.ENCHANTMENTS`、附魔书挂 `STORED_ENCHANTMENTS` 两个都读。`value = lookup + enchantValue` 后照旧 × 0.5 回收、再按耐久折——附魔书表里没条目（lookup 0），现在单靠附魔可卖。
- 示例（价值 → 回收）：锋利 V 275→138、效率 V 330→165、经验修补 250→125、抢夺 III / 时运 III 290→145、耐久 III 230→115、保护 IV 198→99、精准采集 200→100、荆棘 III 375→188、迅捷潜行 III 500→250、水下亲和 105→53。钻石剑（锋利 V + 抢夺 III + 耐久 III）：附魔 795 × 1.3 = 1034，加剑 1178 = 2212 → 回收 1106（素剑 589）。经验修补/锋利 V 附魔书回收 125/138。
- 验证：build exit=0；`mcpack_economy-1.0.0.jar` 49,075 字节 md5 `9fa401f99704d9a1821bb04fab3f3489` 已拷入实例 `mods/`（覆盖 D-086 的 `078a443a`）；jar 内 prices 909 条、granite/diorite/andesine/snowball/wheat_seeds/clay_ball 已无、白羊毛 12 仍在；未启动游戏。
- 坑：`ItemEnchantments.entrySet()` 返回 fastutil `Object2IntMap.Entry`，economy 的 build classpath 没有 fastutil → 编译失败，改走 `ench.keySet()` + `ench.getLevel(holder)`。
代价/待验：① 未进游戏看（附魔书/附魔装备提示框回收价、等级数字）；② 两个系数是我拍的（10 价值/经验等级、协同 15%/条），要调改 `PriceTable` 两个常量重编；③ 附魔书只有附魔值、没有「书」本身底价 76；④ 0 价物品若带附魔仍可卖（value = 附魔值）；⑤ 诅咒书 0 价不收。

### D-089 墓碑正面去掉金铭牌改雕纹深板岩刻面；复活图腾概念要换（3 个候选待选）
状态：`active`（墓碑已改、jar 已部署，未进游戏看；复活图腾新概念未定）
理由：用户 2026-12-17 看离线预览图反馈「金色的牌子太突兀了」「图腾不好，换个概念」。
落地（墓碑，`dungeon-manager` `models/block/grave.json`）：plate `gold_block` → `inscription` `chiseled_deepslate`，尺寸 4.5×5×0.3 → 4×5×0.15（x 6..10 / y 5.5..10.5 / z 6.35..6.5，贴齐碑面只凸 0.15），正面 uv 裁 [4,3,12,13] 取刻纹中心；其余（底座 polished_deepslate、碑身 deepslate_tiles、压顶 polished_deepslate）不动。`dungeon-manager-1.0.0.jar` 175,989 字节 md5 `8e32043e60af053762caa59d4b2d6ad1` 已拷入实例 `mods/`（覆盖 D-087 的 `3ffdf95d`）。代价：整碑现在是深灰到黑一片，暗副本里远看辨识度低（靠自带光 7 + 手持图腾的箭头），嫌不够显眼可把刻面换成抛光深板岩（浅一档）。
复活图腾候选（离线预览 `evidence/2026-12-17-revive-token-concepts.png`，都借原版贴图、未做模型）：A 引魂灯（提灯，建议做 3D 小提灯：铁架 + 灯芯贴图，概念「提灯引路领回魂」）/ B 归魂星（下界之星贴图，概念「封着魂魄的星」）/ C 回响晶体（回响碎片贴图，概念「阵亡者的回响」）。换概念要改 item id、lang 名、模型、shop.json 那条（现在 id `dungeonmanager:revive_token`、名「复活图腾」、3900 余额——3900 是照不死图腾价值 2600×1.5 定的，换概念后价要不要动未定）。

### D-090 救助道具定稿为「引魂灯」（soul_lantern）：队友阵亡时灯里的星亮起，右键墓碑星飞过去救起
状态：`active`（2026-12-17 已实现、两 jar 已部署、启动到主菜单加载通过，**未进游戏实测**）
理由：用户 2026-12-17 在 D-089 三个候选里选 A 灯，并补玩法「队友死亡后里面星亮起，右键星飞向坟墓」。
落地（`dungeon-manager` + `mcpack_economy`）：
- 物品改名：`dungeonmanager:revive_token`「复活图腾」→ **`dungeonmanager:soul_lantern`「引魂灯」**（`SoulLanternItem` 取代 `ReviveTokenItem`、lang `item.dungeonmanager.soul_lantern(.tooltip)`、商店 `shop.json` 那条同步改 id、价仍 3900——照旧是不死图腾价值 2600×1.5，用户没让改价）；老存档里发过的 revive_token 会变无效物品（未实测阶段没人正式拿过）。
- 模型 `models/item/soul_lantern.json`（单模型，parent `minecraft:block/block`）：深色提灯——`netherite_block` 底座/顶板/阶梯顶/顶钮/提手 + 四角立柱，无玻璃（四面开口看得到灯芯）；灯芯是 3D 六芒星（核心 + 上下左右前后六根尖刺，贴图借 `minecraft:block/quartz_block_top`，面标 `tintindex: 1`）。
- 星亮起：客户端 `ClientEvents.registerItemColors`（`RegisterColorHandlersEvent.Item`）给 `tintindex==1` 的面按 `ClientRaidGrave.current() != null` 染色——有墓碑坐标（手持灯 + 同维度有人阵亡，服务端每 10 tick 的 `RaidGravePayload`）→ 暖金 `0xFFE9A8`，否则暗蓝灰 `0x8C9CBF`；其余面 `0xFFFFFF` 不染。**这是推断（tintindex 在 block/block 派生的物品模型上生效），离线预览用 PIL 模拟染色，未进游戏看。**
- 右键星飞向墓碑：`RaidDown.reviveWithSoulLantern`（原 `reviveWithTokenNear`）改为找到 10 格内墓碑后**不立刻救**：发 `RaidSoulFlightPayload(sx,sy,sz, gravePos.asLong(), 12 tick)` 给维度里所有人、扣 1 个灯、记 `PendingFlight`；`RaidDown.tick` 里倒计时到 0 才调 `revive(rescuer, target, 满血)`（rescuer 掉线为 null 也照样救起）。客户端 `ClientSoulFlight`（收到包记飞行、到点清掉并在墓碑处放 12 个 `END_ROD` + 1 个 `FLASH` 粒子）+ `SoulFlightRenderer`（`RenderLevelStageEvent.AFTER_TRANSLUCENT_BLOCKS` 用 `debugQuads` 画面向相机的菱形星：外圈金 0.30、内圈白 0.13，沿弧线抛物线抬 1.1 格，尺寸随时间 sin 脉冲）。
- 箭头渲染 `RaidGraveArrowRenderer` 未动（仍指墓碑）；`ServerEvents.tryTokenRevive` 改成判 `SOUL_LANTERN`。
验证：两工程 build exit=0；`dungeon-manager-1.0.0.jar` 185,986 字节 md5 `8a10b204a77fbc1b94b95c254db4ac48`、`mcpack_economy-1.0.0.jar` 49,074 字节 md5 `306ab231cff3dfdd45f4dbb55cb8889f`，已拷入实例 `mods/`（覆盖 `8e32043e` / `9fa401f9`）；`tools/launch-instance.py` 启动到主菜单（`shop catalog loaded bundled: 18 entries`、`loaded bundled raid pool (42 entries)`、无新模型/mixin 报错、无 soul_lantern 相关加载失败），启动后已关掉。离线预览图 `evidence/2026-12-17-soul-lantern-model-v5.png`（PIL 模拟染色，v1–v4 是迭代过程）。
代价/待验：① **全部未进游戏实测**：图标/手持/掉落观感、星亮起染色是否生效（ItemColor + tintindex 推断）、右键后星从手里飞到墓碑的轨迹/大小/颜色/落地粒子、12 tick 延迟救起的手感、rescuer 中途掉线仍救起；② 模型贴图全借原版方块纹（netherite/quartz），没画新贴图；③ 星飞行包发给维度里所有人（双人局两人都看得见），没有跨维度；④ 商店里引魂灯图标是 3D 提灯，名称/价格 3900 没动；⑤ 停顿阈值 `SOUL_FLIGHT_TICKS`/`pending` 期间到点会怎样：`RaidTimeoutHandler` 到点处死不受影响（阵亡者走 fail 真死，pending 下一 tick 发现 `DOWNED.get == null` 直接丢弃），未实测。

### D-091 引魂灯改耐久 1：用掉后星消失（spent 模型）、道具作废但留在背包
状态：`active`（2026-12-17 已实现、jar 已部署、启动到主菜单加载通过，**未进游戏实测**）
理由：用户 2026-12-17 定「使用后里面的星星消失，表示道具作废，耐久为 1」——取代 D-090 里「右击消耗 1 个灯（`stack.shrink(1)`）」。
落地（`dungeon-manager`）：
- `SOUL_LANTERN` 注册带 `new Item.Properties().durability(1)`（最大耐久 1；自动不可堆叠、会画耐久条）；`SoulLanternItem` 覆 `isBarVisible` 恒 true（耐久条常显）、`getBarColor` 有星 `0xFFE9A8` 暖金 / 打空 `0xFF5555` 红；`appendHoverText` 打空时多一行红字 `item.dungeonmanager.soul_lantern.spent`（zh「星已熄灭 · 这盏灯作废了」/ en「The star is gone · this lantern is spent」）。
- 使用：`RaidDown.reviveWithSoulLantern` 开头挡 `stack.getDamageValue() >= stack.getMaxDamage()` → 作废的灯右键无反应；成功时不 `shrink`，改 `stack.setDamageValue(stack.getMaxDamage())`（创造模式不变、仍不扣）。
- 模型：`models/item/soul_lantern.json` 加 `overrides`：`predicate {"minecraft:damaged": 1.0}` → `dungeonmanager:item/soul_lantern_spent`；新模型 `soul_lantern_spent.json` = 同款灯架 12 个元素、去掉 7 个星元素（空灯，没星）。
验证：build exit=0；`dungeon-manager-1.0.0.jar` 187,272 字节 md5 `76c19012935788c8250a5beea3191ac0` 已拷入实例 `mods/`（覆盖 `8a10b204`）；`tools/launch-instance.py` 启动到主菜单，`shop catalog 18 entries` / `raid pool 42 entries`、无 soul_lantern 模型加载报错，已关掉。离线预览 `evidence/2026-12-17-soul-lantern-model-v6.png`（三格：未亮 / 亮起 / spent 空灯）。
代价/待验：① 未进游戏实测（耐久条显示与颜色、用后模型切 spent、作废灯右键没反应、tooltip 红字）；② `minecraft:damaged` 覆写 + 耐久 1 的耐久条在物品栏/快捷栏的观感未看；③ 旧存档/手里已有的 soul_lantern 仍是完整耐久（刚做的道具，没发出去过）；④ 商店买新灯照旧 3900、满耐久；⑤ `soul_lantern` 现在不可堆叠（耐久物品默认 maxStack 1）——之前也没要求叠。

### D-092 引魂灯进价目表（价值 2600）+ 耐久打空回收价 = 原回收价 1/4
状态：`active`（2026-12-17 已实现、economy jar 已部署、启动到主菜单加载通过，**未进游戏实测**）
理由：用户 2026-12-17 定「它的空耐久回收价格是原本的 1/4」——引魂灯（D-091）耐久 1，用掉星后耐久条是空的，此时回收价按满耐久回收价的 1/4 算。
改法：
- `prices.json` 新增 `dungeonmanager:soul_lantern`: **2600**（价值口径；跟商店价 3900 = 2600×1.5 对齐，跟 `minecraft:totem_of_undying` 2600 同档——之前表里没有 dungeonmanager 条目，引魂灯本来不收、提示框也不显示价）→ 909 → **910 条**。
- `PriceTable` 加常量 `MIN_DURABILITY_RATE = 0.05`（原内联 0.05，D-065 口径）、`SPENT_DURABILITY_RATE = 0.25`；`unitSell` 耐久分支：`damage >= max`（耐久打空但物品没消失，一次性道具）→ 按 0.25；其余照旧线性 `1 - damage/max`、地板 5%。
- 价格算：满耐久回收 `ceil(2600 × 0.5) = 1300`；空耐久（spent）`floor(1300 × 0.25) = 325`（先 0.5 回收、再折 1/4）。提示框「回收 1300 / 回收 325」。
验证：economy build exit=0；`mcpack_economy-1.0.0.jar` 49,0xx 字节 md5 `aa551714ad144115a81d8efd714183e4` 已拷入实例 `mods/`（覆盖 `306ab231`）；jar 内 prices 910 条含 soul_lantern 2600；`tools/launch-instance.py` 起到主菜单，日志 `prices loaded bundled: 910 entries` / `init: 910 prices, 18 shop goods`，已关掉。（较新 dungeon-manager jar md5 `fe52a81e…` 是别的会话在 05:41 重编的，含 D-088 连结石模型 + 本次引魂灯代码，一起在用。）
- 代价/待验：① 未进游戏看回收口/提示框数字（满 1300 / 空 325）；② 顺手把 dungeonmanager 物品纳入价目表，以后 dungeonmanager 新道具要回收价得手动加条目（`gen_prices.py` 重跑会丢，要补脚本）；③ 耐久打空的判定只对「物品还在」的情况有意义（普通工具在耐久打空时会碎掉，不走这个分支）；④ 空灯现在能回收 325 而不是 0，能在商店卖。

### D-095 修：引魂灯未亮的星整个透明看不见（ItemColor 返回值缺 alpha）
状态：`active`（2026-12-17 已修、dungeon-manager jar 已部署，未重启复验）
理由：用户实测反馈「新买的、耐久 1、拿着里面看不见任何星星，只有灯架子」。根因（javap 反查 1.21.1 `ItemRenderer.renderQuadList`）：1.21.1 的 `ItemColor` 返回值走 `FastColor.ARGB32.alpha/red/green/blue` 拆成 RGBA，**alpha 取返回值的最高字节**——D-090 写的未亮色 `0x8C9CBF` 没有 `0xFF` 前缀 → alpha = 0 → 星的 7 个面（tintindex 1）整片全透明；只有亮起态 `0xFFE9A8` 恰好带 FF 所以看得见。也就是说「队友阵亡时星才出现」，不是「变亮」。之前只看离线 PIL 预览（PIL 不读 alpha），没抓到。
修法：`client/ClientEvents.registerItemColors` 两个返回值补 alpha → `0xFFFFE9A8` / `0xFF8C9CBF`；`SoulLanternItem.getBarColor` 的 `0xFF5555`/`0xFFE9A8` 不受影响（耐久条是 `fill` 用颜色，原版自己 OR alpha，且这两个值本来就带 FF）。
验证：build exit=0（193,400 字节）；`dungeon-manager-1.0.0.jar` md5 `62a5a2b3566bd5c8a442e6e4599c3c6d` 已拷入实例 `mods/`（覆盖 06:00 那份 `bb2b6cfa`，源码树含 D-093 硬币那次的 RaidCoins/coins.json，jar 内已核在这几个文件、没丢别人的改动）；javap `ClientEvents` 常量确认 `0xFFFFE9A8`(-5720) / `0xFF8C9CBF`(-7562049)。**待重启游戏进游戏看**：新买的灯拿着能看到一颗暗蓝灰的星。
教训：1.21.1 的 `ItemColor` 返回值是 ARGB，写 RGB 常量等于 alpha 0；离线预览要按 ARGB 校。

### D-093 副本所有箱子按难度掉概率硬币（实物 `mcpack_economy:coin`，数据包 `coins.json` 可调）
状态：`active`（2026-12-17 已实现、dungeon-manager jar 已部署、启动到主菜单加载通过，**未进游戏实测**）
理由：用户 2026-12-17 提「所有箱子加入概率随机金币，根据难度，你决定」。接 D-042/D-043 的「实物硬币低概率摸出一点、极低概率摸出一大把」口径，难度档由 `RaidSpec.difficulty` 决定。
数值（`data/dungeonmanager/raid/coins.json`，`RaidCoins` 读，跟 pool.json 同一套数据包覆盖 / `/reload` 生效）：每档「普通」与「大把」互斥，先掷大把（`jackpotChance`）再掷普通（`chance`），数量闭区间均匀取：
- 难度 1：20% 掉 4–12 枚；大把 0.5% 掉 24–48（每箱期望 ~1.8）
- 难度 2：30% 掉 6–24 枚；大把 1% 掉 40–80（~5.1）
- 难度 3：40% 掉 10–40 枚；大把 2% 掉 64–128（~11.9）
- 难度 4 / 0（灾变 boss 副本未评难度）：50% 掉 12–48 枚；大把 3% 掉 64–160（~18.4）
硬币面值 1 余额（`Balance.COIN_VALUE`），枚数按堆叠上限分堆塞进容器的空槽（最多 64/堆），容器没空槽就丢剩余；只进副本维度（`RaidObjectives.specOf` 有绑的维度），主世界空岛箱子不出。
落地：`dimension/RaidCoins.java`（`onContainerUnpacked`：判服务端 + `specOf` + 按难度掷骰 + 塞硬币 + 日志 `coin loot: +N coin(s) [jackpot] in <dim> (difficulty X)`；硬币 id 用注册表字符串取，不加编译依赖）；`MixinRandomizableContainer` 加 `@Inject(method="unpackLootTable", at=TAIL)`（原版 loot 掷完再掷硬币，跟 D-069 开箱计数同一个注入点）；`RaidPoolLoader` 增加 `COINS_ID`/`loadBundledCoins`/`parseCoins`，`load(ResourceManager)` 同时读 pool 与 coins（原来 pool 读完就 return，改成读完 pool 继续读 coins）。
验证：dungeon-manager build exit=0；jar 193,400 字节 md5 `bb2b6cfa80c82fb5ffb623cf3c274588` 已拷入实例 `mods/`（覆盖别的会话 05:41 的 `fe52a81e`，diff 只有 RaidCoins/RaidPoolLoader/MixinRandomizableContainer/coins.json 四处变化）；`tools/launch-instance.py` 起到主菜单 74.3 s，日志 `loaded bundled raid pool (42 entries)` + `loaded bundled coin tiers (5 tiers)`、无 Mixin 报错，已关掉。
代价/待验：① 未进游戏实测（开箱看硬币是否落进空槽、日志、难度档差异、大把概率、主世界箱子不该出）；② 只覆盖带战利品表、走 `RandomizableContainer.unpackLootTable` 的容器（箱子/木桶/潜影盒）；试验钥匙 vault、矿车箱子、mod 自己实现的容器不算；③ 箱子被 loot 填满时硬币放不下会被丢（没做掉落物兜底）；④ 数值是按「铁锭回收 35、面包回收 9」的现有经济拍的，没跑过 raid-log 样本，实测后可在 coins.json 调；⑤ 日志每箱一条（只有掷中才打），大副本一局几十条。

### D-094 商店下架木炭，回收照样收（木炭价值 3 不动）
状态：`active`（2026-12-17 已改 shop.json、economy jar 已部署，**未进游戏实测**）
理由：用户 2026-12-17 定「不卖木炭，照样回收」——上一轮问的木炭/煤炭同热量不同价（煤炭 29 / 木炭 5，都是 1600 tick）的处置：商店不卖木炭，价目表里木炭 3 不动 → 回收 2 照旧。
落地：`data/mcpack_economy/shop.json` 删 `minecraft:charcoal` 一条（18 → 17 条）；重编部署 `mcpack_economy-1.0.0.jar` 49,147 字节 md5 `8f10c9228c8553179cda42c0af45f763`（jar 内 prices 910 条，charcoal 3 / coal 19 未动）。
代价：① 零成本印钱的口子没收——原木/木板 0 价（D-063）还能当燃料，烧成木炭回收 2 块，玩家照样能白烧白卖；要堵得给木头定价，或把木炭回收也给 0（用户没要求，先留着）；② 发电机燃料只剩商店的煤 29 和副本掉落；③ 未进游戏看商店页（17 条）和回收口。


### D-096 走调八音盒（music_box）：Curios 护符槽社交小玩具，走动就放小调、站住就停、附近的人也听得见
状态：`active`（2026-12-17 已实现、dungeon-manager jar 已部署、启动到主菜单加载通过，**未进游戏实测**）
理由：用户 2026-12-17 提「一个小饰品，诙谐或者好笑的音乐，移动时候会响，不动的时候就不响」→ 接着定「你来做，社交性小玩具，需要其他人也能听到」、「移速越高音调越高」。
做法（不走服务端 playSound，那是发出去就收不回的）：**服务端下状态 + 客户端自己放循环音轨**。
- 物品 `dungeonmanager:music_box`（`MusicBoxItem`，stacksTo 1，无配方，进「工具与实用物品」创造页签；不开商店）。挂 Curios：`data/curios/tags/item/charm.json` 里放它 → 只能进「护符」槽；`neoforge.mods.toml` 加 curios 必选依赖（`[9.2.2+1.21.1,)`，AFTER），build.sh classpath 加 `libs/curios-neoforge-9.6.1+1.21.1.jar`。
- 服务端 `trinket/TrinketMusicServer`：每 3 tick 遍历玩家，水平位移速度（`dist/dt`，位移 > 2 格/tick 当传送丢弃，指数平滑 0.35）> 0.03 格/tick 算在走（潜行 0.065 也算），再滤掉观战/鞘翅/坐骑/非存活；`CuriosApi.getCuriosInventory(p).isEquipped(MUSIC_BOX)` 判佩戴。对佩戴者附近 **24 格**内同维度的所有玩家发 `net/TrinketMusicPayload(entityId, active, moving, speed)`；脱下/掉线时补发一条 `active=false`。
- 客户端 `client/ClientTrinketMusic` + `TrinketMusicInstance`（`AbstractSoundInstance` + `TickableSoundInstance`，`looping=true`、`canStartSilent=true`、`attenuation=LINEAR`、`SoundSource.PLAYERS`）：每个佩戴者一条音轨，tick 里跟上实体坐标；`moving` → 音量推向 0.9，站住/1.5 秒没收到包 → 推向 0，低于 0.004 就停；音调按速度 `0.85 + 0.45 × clamp((speed-0.03)/0.25, 0, 1)`（潜行 ≈0.91、走路 ≈1.18、疾跑 1.30；2026-12-17 用户定「移速慢的话会不会低调」→「搞吧」，原映射 1.0 下限不下探，现下探到 0.85）。静音时仍循环（下次起步不从乐句开头重来）→ **已改**：只在 `moving=true` 时建音轨（站着不建、不占声道），停下来淡出到 0 音轨销毁，下次起步从曲头放、随机换一首（`ClientTrinketMusic.pickTrack`，不与上一首重复）。
- 声音 `dungeonmanager:trinket_music_1..4`（`SOUNDS` DeferredRegister 四个 SoundEvent + `assets/dungeonmanager/sounds.json` 四条 + `sounds/trinket_music_1..4.ogg`）：**4 首原创 8-bit 循环小调**（2026-12-17 用户「太短了太少了，也许可以多个曲目」后从 1 首 6.4 秒扩成 4 首 11–13 秒）：1 = 耍宝 oom-pah（150 BPM、8 小节 12.8 s）、2 = 泄气长号（112 BPM、4 句下行滑音哇哇哇哇 12.9 s）、3 = 走调八音盒（3/4 拍玩具盒音色、每音随机偏 ±14 音分 11.0 s）、4 = 马戏团快步（2/4 拍 160 BPM、16 小节 12.0 s）；首尾 4ms 淡入淡出做无缝循环。生成脚本 `mcpack-dev/tools/music-box/gen_tracks.py`（numpy→wav→ffmpeg libvorbis），**全自创旋律，没用任何现成 meme 音频**（网上 meme 音效基本都是影视/游戏/名曲录音，版权不干净；真要「像某首」得用过了版权期的老曲自己合成）。
- 物品模型 `models/item/music_box.json`（`tools/music-box/gen_model.py` 生成）：木盒 + 外扩盖 + 金色音梳 + 侧面铁轴/L 形摇柄，全借原版贴图（oak/spruce/dark_oak_planks、gold_block、iron_block），`tools/music-box/music_box_preview.png` 目测过。
- lang 三条（item 名「走调八音盒」/ tooltip / 声音字幕）；`MusicBoxItem.appendHoverText` 显示一行灰字提示。
验证：dungeon-manager build exit=0；`dungeon-manager-1.0.0.jar` 278,587 字节 md5 `fc96522069881590341e313025bd5692` 已拷入实例 `mods/`；`tools/launch-instance.py` 启动到主菜单，日志无 `Missing sound for event: dungeonmanager:trinket_music`、无 `Unable to load model ... music_box`、无新 ERROR；`SoundEngine.tickNonPaused` 字节码核过 tickable 声音每 tick 会重读 volume/pitch/坐标（所以淡入淡出、变调、跟人走都成立）。07:22 加 4 曲库后重编：`dungeon-manager-1.0.0.jar` 646,785 字节 md5 `38c43a75c4077c37687e976b6c72d847` 已部署（jar 内 4 个 ogg 都在、`DungeonManager` 含 trinket_music_1..4、无空 class；这次也含另一会话新加的东西，class 共 88 个），07:24 起服 `Game took 74.226 s`、`Sound engine started`、无 missing sound、无报错。
⚠️ **并发重编踩坑（06:43–06:52）**：另一会话同时在同一个 `dungeon-manager/` 源码树里重编（加 `RaidInsurance`/`InsuranceCaseItem` 保险功能），两次 `build.sh` 撞车导致部署出去的 jar 里 `RaidPortalScreen.class` 是 **0 字节** → 启动直接崩（`ModFile.getScanResult` → `ArrayIndexOutOfBoundsException: Index 6 out of bounds for length 0`，不是本功能代码的问题）。06:52 重编修好：`dungeon-manager-1.0.0.jar` 287,394 字节 md5 `74febf5d5b89c89138f414f494eed134`（含另一会话的保险代码，一并编进去了）已部署，zip 里无 0 字节 class，`launch-instance.py` 06:54 起到主菜单（`Game took 108.158 s`）、`Sound engine started`、无 missing sound / model 报错、06:56 自动退出。教训：**重编前先看有没有别的会话在同一个 build/ 里跑 javac/jar**（`tasklist | grep -i java`、build 目录 mtime），撞车会产出带空 class 的坏 jar，而不只是编译失败。07:04 改音调映射后重编（先等另一会话源码 mtime 静默、无 java 进程再动手）：`dungeon-manager-1.0.0.jar` 289,019 字节 md5 `e9cdf4fb200bbf5e6ae6ac5773e611a2` 已部署（顺带含另一会话 07:01 改的 RaidPortalScreen/RaidSpec/RaidPoolLoader），zip 无空 class，07:06 启动到主菜单 `Game took 153.11 s`、`Sound engine started`、无报错。
代价/待验：① **未进游戏实测**（戴在护符栏走两步听不听得到、站住半秒是否停、疾跑调是否变高、另一个客户端/第二个玩家是否听得到、24 格边界）；② 两个人都戴会各放各的、互不同步，叠在一起吵——是没做同步相位；③ 骑船/鞘翅飞行不响（被滤掉），水里游泳算走；④ 无限时/声音归 `PLAYERS` 音量滑块；⑤ 还没进商店、还没价目表条目（`prices.json` 没有 music_box，回收口不收）；⑥ 已改成只在走动时建音轨（站住不占声道），代价是每次起步都会从曲头放、并且换一首——想听同一首连贯地放就得多走几步；曲库只有 4 首，走停几趟后会重复。


### D-097 灾变装备定价口径：按数值（等效原版甲/附魔尺子）定价 + 特效按「一次性 / 可重复 / 常驻」分级，材料价从装备反推
状态：`active`（2026-12-17 用户「你决定」→ 我拍板并已落表：`prices.json` 911 → 964 条（灾变 101 条），economy jar 重编部署 md5 `994e794a49b230b43d8846c96453e681`，启动到主菜单 `prices loaded bundled: 964 entries`）
理由：用户 2026-12-17 否掉 LootRun 锚点口径（「lootrun 给的不知道什么标准」）：「根据装备数值定价格（等效保护几附魔的什么甲），再算一同特效价格，从功效和稀有度定价」；再补「免死一次和有冷却或者可以充能可不一样，我将狠狠收费」；且「现有参考价目表不完美，没审核过，去把其他的也推算一下子」。
口径：
- 盔甲 `= 同槽位下界合金价 × (耐久/下界合金耐久) + (护甲点差)×50 + (韧性差)×100 + (击退抗性差)×600 + 特效`；武器 `= 同型下界合金武器价 × (DPS/12.8) + 特效`（剑基准 8×1.6=12.8，剑价 10185、镐价 10834）。50 的依据：原版 1 护甲点 ≈ 4% 减伤 ≈ 保护 I，D-088 保护 IV = 198。
- 特效分级（价值口径，回收再 ×0.5）：一次性消耗 2600（图腾锚点）；**装备自带可重复（CD / 充能）≥ 6500**（咒魂胸甲免死，6 分钟弱化 = 局内 2–3 次）；常驻概率免伤 4000；常驻位移/环境免疫 3000；主动技能 CD ≤5s 3000 / 5–15s 2500 / ≥15s 2000；辅助 800；常驻每击类 1500。
- 材料从装备反推：ignitium_ingot 3000、cursium_ingot 3000（四件甲 stat 价 − 下界合金基价取均值 3041/2931）；**不要**再用 6200 通配（`cursium_*` / `ignitium_*` 要拆成单件价）。
- 建材/装饰/祭坛/刷怪蛋 = 0 价（不收），跟 D-063/D-088 土石杂碎同口径。
- 我拍的板（用户放权）：① 模板自举 bug **修**（21 条模板→850；下界合金 9 件重算：头 12124→8341 / 胸 14064→10281 / 腿 13417→9634 / 靴 11477→7694 / 剑 10185→6403 / 斧·镐 10834→7052 / 铲 9541→5758 / 锄 10188→6405；generatorgalore 下界合金发电机 16509→12726、钻石→下界合金升级 13820→10037；删 `*_8x`/`*_64x` 30 条）；② 系数照上面；③ 咒魂胸甲特效价 6500 → **7800**（= 3 个图腾，可重复用往死里收）；④ 古代金属锭 1200，骸龙套走配方价 4121/5280（不是 stat 价）；⑤ 反推的锭价跟着新基线走：ignitium 2200、cursium 2100（原来写 3000 是按旧基线算的）。
- 已落表（`mcpack-dev/price-baseline/apply_cataclysm_prices.py`，幂等；表见 `cataclysm-pricing.md`；备份 `prices.json.bak-before-cataclysm-2026-12-17`）：装备值 ignitium 头 12924 / 胸 13584 / 腿 13497 / 靴 12638；cursium 头 11114 / 胸 20474 / 腿 15887 / 靴 11028；炎葬 12305、断魂战戟 10879、天罚长戟 10353、掣雷巨锤 10162、虚空锻锤 9662、咒魂弓 7821、沙暴之怒 9321；锭 ignitium 2200 / cursium 2100 / 古代金属 1200 / 凋灵合金 2400 / 末影合金 4800；装饰/祭坛/陷阱/刷怪蛋/唱片 0 价不进表；athame、khopesh、zweiender、final_fractal 和几个饰品数值没取到，留未定价。
- 代价/待验：① 武器 `attackDamage` 我是按 config 默认值当显示伤害算的（原版显示 = 1 + 修饰符），若差 1 要整体微调；② 几个建议锚点（凋灵合金 2400、末影合金 4800、lacrima 1200、风暴精华 1500、香瓶沙暴 1500、巨兽角 2000、熔岩电池 1200、虚空碎片 300）是量级拍的；③ 只到主菜单验证加载，未进游戏看回收口/提示框数字；④ `apply_cataclysm_prices.py` 依赖旧表里已有 insurance_case 等条目，重跑前看备份。

### D-098 保险匣（insurance_case）：一次性的「把一组东西提前送出副本」，背包 / 容器不收
状态：`active`（2026-12-17 已实现、两 jar 已部署、启动到主菜单加载通过，**未进游戏实测**；用户 2026-12-17 看完设定回「可以的我认可了」——价格 3000、另一只手选物品的交互一并认可）
理由：用户 2026-12-17 提「制作一个类似保险的道具，能够送一组物品出副本（不包括背包，如果以后加背包的话）」。**部分修订 D-023 的零保险口径**：只有保险匣能保一组，别的照旧全损。
设定（我给的）：
- 物品 `dungeonmanager:insurance_case`「保险匣」（`InsuranceCaseItem`，一次性、可堆叠，进「工具与实用物品」创造页签）；商店 `shop.json` 卖 **3000 余额**（照 soul_lantern 的不死图腾锚点时代价格系：保险匣价值 2000 ×1.5 = 3000；`prices.json` 加 `dungeonmanager:insurance_case` 2000 → 回收 1000，910 → 911 条，shop 17 → 18 条）。
- 用法：**副本维度里**，一只手拿保险匣、另一只手拿要送出的那组，右键 → 另一只手里那整叠立刻从背包移走，记进主世界存档的寄存账（SavedData `dungeonmanager_insured`，按 UUID 存物品 NBT，崩了 / 关游戏都在），扣 1 个匣子（创造模式不扣）。主世界用不了（动作栏「只能在一局副本里用」）。
- 到手：玩家回到主世界（正常撤离 / 阵亡重生 / 被 `/dungeon leave` 送回 / 维度被拆挪出）后，下一次每秒体检把寄存的东西塞回背包（满就掉脚边），动作栏「寄存送达：%s ×%s」。进寄存账之后这一局后面死了、到点、维度被拆都不影响它 → 等于「这一组东西已经出副本了」。
- 不收：潜影盒这类 `canFitInsideContainerItems()==false` 的、带 `minecraft:container` / `minecraft:bundle_contents` 组件（装着东西的容器）、物品 id / 类名 / 数据组件路径里带 `backpack` / `contents` / `inventory` / `item_handler` / `_bag` 字样的（**为以后加背包 mod 留的启发式**：现在包里没有背包 mod，真装上要实测确认挡得住）。
- 不进撤离条件、不进撤离时的背包快照（`RaidObjectives` 只数背包里有的；被保险的东西提交/携带都不算）。
落地：`item/InsuranceCaseItem`（`use` 返回 success 不再试另一只手）、`dimension/RaidInsurance`（`insure` / `deliverAll` / `isInsurable` + 内嵌 `Stash extends SavedData`）、`DungeonManager.INSURANCE_CASE` 注册 + 创造页签、`RaidTimeoutHandler.onServerTick` 每秒调 `RaidInsurance.deliverAll(server)`、lang zh/en 各 8 条、模型 `models/item/insurance_case.json`（10 元素深板岩箱体 + 金箍 + 绿宝石徽记 + 提手，全借原版贴图；预览 `evidence/2026-12-17-insurance-case-model.png` 目测过）。
验证：两工程 build exit=0；`dungeon-manager-1.0.0.jar` 287,394 字节 md5 `74febf5d5b89c89138f414f494eed134`（含并发会话的 D-096 八音盒）、`mcpack_economy-1.0.0.jar` 49,178 字节 md5 `d16f5558ccccbeb01ed3848e3e974608`，已拷入实例 `mods/`；`launch-instance.py` 起到主菜单（108 s）：日志 `shop catalog loaded bundled: 18 entries`、`init: 911 prices, 18 shop goods`、`raid pool 42`，无 insurance 相关模型/注册报错（只有既有的 lovely_sparkle_pieces 模型 warn），06:56 进程停了；**离线探针**（Bootstrap 起注册表后反射跑）：铁锭×64 / 钻石×64 / 书 insurable=true；潜影盒 false、空/装满收纳袋 false、箱子物品 false、塞了 `container` 组件的铁锭 false；Stash add→save→load→take 往返 2 件（钻石 32、附魔书）数量与 id 都对。
代价/待验：① 未进游戏实测（右键扣 1 个并拿走另一只手、动作栏提示、主世界收到、死亡后收到、背包满掉脚边、重启后账本还在）；② 靠「另一只手」选物品，没有选物品的界面——嫌别扭可改 Menu/Screen；③ 背包 mod 的识别是启发式（id/类名/组件名关键词），真装 Sophisticated Backpacks 之类要复测；④ 匣子价格 3000 是我拍的（一叠钻石回收 ~1.88 万，保回来很值）——要贵/便宜改 `shop.json`、价值改 `prices.json` 即可；⑤ 保险匣本身能保另一叠保险匣、也能被回收 1000；⑥ 寄存账只在主世界存档（单机 / 集成服 OK，真服务器上每世界一份）。

### D-099 装 BuilderMCP（桌面 + 本机 MCP）备用；撤离舱暂不重做
状态：`active`（工具已装、MCP 已写进 profile 配置；撤离舱不动）
理由：用户 2026-12-17 贴 B 站视频 `BV1R31qzbEdb`「这个貌似很好用」，接着说「装一个这个工具？你的撤离仓真的丑爆了」，随即改口「先不要修改撤离仓，目前勉强能用，先将就」。
工具事实（GitHub API + README 2026-12-17 查）：IAFEnvoy/BuilderMCP，AGPL-3.0，v0.4.1（2026-12-10），Tauri 桌面程序 + 本机 MCP 服务（`http://127.0.0.1:38741/mcp`，Streamable HTTP）；读写 Java `.nbt` / Litematica `.litematic` / 基岩 `.mcstructure`，Java 导出版本默认 1.21.1，可导入 mod 的 `.jar` 当方块库（灾变/WDA 方块可查），能编方块实体（箱子 lootTable、拼图方块参数），带 `test_jigsaw_generation`（平坦空间拼图预览，跳过地形/模板处理器 → 算不出可用外接尺寸，跟 D-034 否掉的离线装配器同路子，别当游戏内实测用）。视频置顶的 `curseforge.com/minecraft/mc-mods/sect` 是展示样本 mod（Sect，只有 26.1.2 NeoForge 构建），不是工具本身。
落地：`buildermcp-x86_64-pc-windows-msvc.exe` 下到 `C:\Users\Administrator\AppData\Local\Programs\BuilderMCP\buildermcp.exe`（17,036,800 字节，sha256 `6f0631d7fe975da075b5d54ac66ed96885ff639d7154b5a7b2a19e44c4778f96`，与 GitHub API 附件 digest 一致）。**github.com 直连被 reset**，下法：`api.github.com/repos/IAFEnvoy/BuilderMCP/releases/assets/859910660` + `Accept: application/octet-stream`（302 到 release-assets.githubusercontent.com，通）。用 PowerShell `Start-Process` 起（`cmd //c start` 在 git-bash 里不起作用），进程起来后 38741 在 LISTENING，POST initialize 回 200 + `mcp-session-id`。profile 配置用 `hermes config set mcp_servers.buildermcp.url http://127.0.0.1:38741/mcp` + `...enabled true` 写入（patch 工具拒写 config.yaml，走官方 CLI）。
代价/待验：① **MCP 工具尚未真正调用过**（本会话工具列表已固定，下个会话才加载；到时 `tool_search` 找 buildermcp 工具名）；② 应用不常驻——关掉窗口/重启机器 MCP 服务就没了，用前要先把 exe 起着；③ 撤离舱造型仍是 D-027 的老样子（代码里堆方块的方块堆）；以后重做的路线是用它导 `.nbt`、在 `RaidPod` 里读模板，这步没做；④ 首次连接时应用里「MCP 设置」的访问权限（不允许/只读/读写）可能要手动确认一次。

### D-100 终端右侧详情页显示副本故事（灾变 9 条各写一段，走 pool.json `story` 字段）
状态：`active`（2026-12-17 已实现、jar 已部署，**未进游戏实测**）
理由：用户 2026-12-17 定「右侧详情页可以讲述副本故事」。灾变没有官方世界观文本（见 facts），现成二创只有 YouTube 上 The Theory Crafters 的 7 条故事向解读；故事自己写，只借官方碎片（成就标题 / boss 形象 / 机制名词）。
落地：`RaidSpec` record 末尾加 `String story`（默认空串，`with*` 全带过去）；`RaidPoolLoader.parse` 读可选字段 `story`；`pool.json` 9 个灾变条目各写一段 57–82 字（巨蟹的肉给沉沦之城祭坛赐福、末影守卫里坐着潜影贝、焰魔没有腿这些取自带内机制）；`RaidPortalScreen.introLines` 在名字下加 story（灰字）再空一行接维度/限时/撤离条件，折行/滚动照旧。
验证：`build.sh` exit=0；jar 内 pool.json 42 条、9 条带 story；离线探针调 `RaidPoolLoader.parse` 读出 `withStory=9`；`launch-instance.py` 起到主菜单、日志 `raid pool loaded from pack 'mod/dungeonmanager' (42 entries)` 无报错；jar md5 `38c43a75c4077c37687e976b6c72d847`（646,785 字节，含另一会话的走调八音盒资源）已进实例 mods。
代价/待验：① 未进游戏看右栏折行（146px 宽、4–6 行）和滚动；② WDA 31 条没写 story（留空 = 不显示），要写照抄 JSON 不改代码；③ 故事中文硬编码在 pool.json（en 客户端也显中文）；④ 没借 Theory Crafters 视频的文案，只参考了设定方向。

### D-101 副本故事口吻重写：走「实测笔记 / 告示牌」平实路线，不用文学腔
状态：`active`（2026-12-17 重写并部署，**未进游戏实测**）
理由：用户 2026-12-17 看过 D-100 那版说「AI 味儿太重了，再试试？或者允许你调用文笔好的模型」。问题在 D-100 每段都是「短句断句 + 悬念收尾」的套路腔（像是没听说…的文明、它只记得…、有人叫它囚犯也有人叫它典狱长）。
做法：按用户授权调外部模型试写（脚本 `scratch/story_rewrite/gen.py`、`gen2.py`）：qwen-max（dashscope）两轮都写成电报体、弃；siliconflow DeepSeek-V4-Pro 402 余额不足；agnes-3.0-pro 返回空；最后用 siliconflow `zai-org/GLM-5.2` 第二轮（禁文学腔/禁排比比喻/禁「你」/禁攻略建议/禁成就名）的平实版为底，手工修了 4 处（删「柱子上没有海鸥」「水底哪来的这种祭坛」「齿轮上全是油污」「门缝在漏火光」这类硬加的怪细节，改回带内名词：骸龙、渊灵、紫水晶祭坛、炽燃余烬、紫水晶巨蟹）。
结果：9 段 47–70 字，纯陈述 + 具体物件，名字全用 jar 里的官方中文名（再行魂尸/冥行武弁/先驱者/徘徊者/渊灵/珊瑚傀儡/炽燃遗魂/炽燃余烬/远古遗魂/咒翼灵骸/紫水晶巨蟹/下界合金巨兽/末影守卫/潜影贝）。jar md5 `daf0fc35f4407075e34e16b9ab8f511c` 已拷进实例 mods（上次的自动同步是另一会话在拷它的 build，不是自动的，这次自己 cp）。
代价/待验：① 仍没进游戏看右栏折行；② 这版是否对味要用户点头，方向可调（更冷 / 更土 / 更残卷）；③ GLM-5.2 的原始候选在 `scratch/story_rewrite/out2_glm52.txt`；④ deepseek-v4-pro 在 siliconflow 上要充值。

### D-102 副本故事改用 Theory Crafters 的视频解读做底（9 条全重写）
状态：`active`（2026-12-17 重写、jar 已拷进实例，**未进游戏实测**）
理由：用户 2026-12-17 连否 D-100 / D-101（「AI 味儿太重」「拉完了」「你不是发现了参考吗」），指我用之前找到的 YouTube 网友解读。D-101 只借了方向没借内容；这次把 7 条视频字幕扒下来当底稿，写成有头有尾的故事。
底稿（2026-12-17 用 youtubetotranscript.com 拉字幕，每篇 1.7–2.4 万字符）：
- 被诅咒的金字塔 `-6z9QHz31f0`：沙漠王赛特（Set）向神求来项链 → 繁荣数百年 → 自认功劳惹怒诸神 → 河干、庄稼死、沙暴埋城；神剥去族人皮肉只留骨架再吹进生命（骸龙/诅咒）；赛特扯下项链长眠 = 远古遗魂，戴回项链即唤醒。
- 苦寒监牢 `iqTO7DfDcAM`：咒翼灵骸生前是国王（视频作 Har Kraki），被半个妹妹（命运女神 Skuld）带兵讨伐而死；怨气化不死，每次从墓碑 + 魂灯重组重打最后一仗，已忘本名（拉丁 maladictus = 被诅咒）。
- 卫城 `O6ANxXWZ0Ak`：斯库拉是海怪出身的女神；与利维坦大战、闪电击退后逃出，在暖海上空建卫城养伤，造手下守城，自己在城顶长眠。
- 沉沦之城 `PXw40rhYzJ0`：渊灵把利维坦当神拜、想召出来借力统治世界，从没成功；紫水晶祭坛给蟹肉赐福抵深渊负面。
- 古代工厂 `6CnrMOHqiDQ`：工厂原是工匠的伐木木料厂（Prowler 是锯、Watcher 侦察）；战争时造先驱者（喷气背包机械凋灵、下界之星供能、EMP 停机法），战后关机、供能物失传。
- 熔岩竞技场 + 灵魂锻造厂 `TRjT7o270Fc`：焰魔是下界竞技场常胜角斗士、抽观众魂补力，竞技场衰落后最后一场落败封进火坛；下界合金巨兽是给它打兵器的铁匠，只认熟人。
- 废弃堡垒 `bFKTWKiuQ8U`：末影人打不过末影守卫，抓潜影贝当人质逼它退进大厅中央祭坛、点亮祭坛把它封进去；城荒废，潜影贝只余末影城与废堡。
- 紫水晶巢：没有对应视频，照带内机制自写（紫水晶巨蟹、祭坛赐福）。
落地：9 段 78–97 字，全用 jar 官方中文名；`pool.json` story 全换；`build.sh` exit=0，md5 `7a6143579edf0f4cbf4cad4fef6e11ad` 已 cp 到实例 mods（42 条、9 条带 story 已核）。
代价/待验：① 视频作者自己说「not to be regarded as fact」——是粉丝推演不是官方设定；② 仍没进游戏看右栏折行（故事 6–7 行，加上名字/限时/条件约 110–120px，可视 186px 应够）；③ 字幕音译有错（Skyla→Scylla、Harraki→Hrolf Kraki），落稿按官方中文名/通用译名改了；④ 故事里的情节含视频推测（人质、祭坛封印），按二创算。

### D-103 副本故事第三版：每条换一种文体，去掉全知旁白和点睛收尾
状态：`active`（2026-12-17 重写、jar 已拷进实例，**未进游戏实测**）
理由：用户评价 D-102「好多了但是依旧 AI 味儿」——D-102 九条都是同一副全知旁白、同一个三段结构（起因→转折→收尾），读着像 AI 复述剧情梗概。
做法：不再用旁白，改成游戏里能捡到的残文，九条各一种来源：金字塔门楣刻字（后半截被凿掉）、牢规最后一条、渔夫口述、祭坛刻文、车间值班牌、洞穴短记、看台见闻、铺子记、末影人战记；字数 43–63 错开；删「后来/从此/一直」这类把因果讲圆的连接词，删每条的点睛收尾句（「像还在等谁下令」「像不知道仗打完了」）。内容仍按 D-102 视频故事线。
落地：`build.sh` exit=0，md5 `fdf0c5b0f827e1e21336bde89f65d133` 已 cp 进实例 mods，42 条 / 9 story 已核。
代价/待验：① 仍没进游戏看折行（现在每条 3–4 行）；② 已请用户贴一段他觉得不 AI 的文字当参照（纯猜三轮了）；③ 文体化带来自造细节（门楣半句、值班牌那行、牢规），按二创算。

### D-104 副本故事第四版：先查资料（中文 wiki 写法 + 去 AI 腔清单）再写，改 MC 百科口吻
状态：`active`（2026-12-17 重写、jar 已拷进实例，**未进游戏实测**）
理由：用户批 D-103「闭门造车试图自己消 AI 味儿不去找资料」。这次先翻资料：
- 去 AI 腔清单：GitHub `YunyueLi/de-ai-prose-zh`《反 AI 腔自查清单》（17 条 + grep：否定—修正句、三连排比、明喻滥用、破折号伪深刻金句、解说体 closer、短句堆砌、做作「唤」、抽象情绪概括…）；`non-convex/chinese-humanizer` 的 SKILL（讲清楚别压缩 / 说具体 / 不预告洞见 / 用完整句写清因果）；36kr《消除“罪证”：给写作去除“AI味”的不完全手册》。
- 人类写的同类样本：MC百科灾变条目的编辑原文——沉沦之城（「深海类群系的海面上…昔日辉煌的…古代遗址…渊灵…召唤渊薮之种——利维坦」）、古代工厂（「深埋于地下深处，这里已多年无人造访…一进门便是一个小型锻造所，角落里堆着粗铁块」）、灵魂锻造厂（「猪灵们为了创造恐怖的战争机器而在下界修建…」）、废弃堡垒（「一共分为4层」）、卫城（「最底部是一个巨大的锚…海晶石…大锁链…水流」）、紫水晶巨蟹（「对玩家中立，在水中会下沉」）、末影守卫（紫珀 + 黑曜石 + 虚空石，背后虚空石当动力）、烈焰祭坛 / 深渊祭坛 / 深渊祭品。
做法：九条统一改成百科 / 攻略编辑口吻：先讲结构布局或怎么走，再顺手带一句来历（视频故事线），该用「你」就用；删掉伪文言（「得神之链，沙为田」）、渔夫 / 值班牌 / 牢规这些残文场景和机灵收尾；按清单避否定修正、比喻、破折号、三连排比；字数 71–89。
落地：`build.sh` exit=0，md5 `cb9aa7f1bd97b94a2c05b1036f030898` 已 cp 进实例 mods，42 条 / 9 story 核过。
代价/待验：① 未进游戏看折行（71–89 字约 5–6 行）；② MC百科文本是 CC BY-NC-SA，只借写法和小细节，没整段照抄；③ 新加的具体细节（卫城水柱、古代工厂锻造所、四层迷宫、紫水晶巨蟹中立）来自百科，不是视频；④ 用户还没确认这版口吻。

### D-105 副本故事第五版：按「文艺」重写——先给画面，再落故事，不用百科腔也不用金句
状态：`active`（2026-12-17 重写、jar 已拷进实例，**未进游戏实测**）
理由：用户看 D-104 反问「你懂什么叫文艺吗？」——D-104 走的是百科 / 攻略口吻（布局、数字、怎么走），信息对但没味道。
做法：每条先给一个看得见的画面（沙吞塔尖 / 监牢越往下越冷 / 暖海上的石头城与垂下海的水柱 / 海底亮着灯的城 / 空转的工厂 / 晶簇长成壳 / 空看台还亮着魂灯 / 没灭的炉火 / 四层古堡断墙），再把 D-102 的视频故事线化成动作（项链挂回颈骨、夜夜重打最后一仗、劈一道闪电逃回天上养伤、求了几百年那东西始终没来…）；删掉百科式的布局明细和数字；仍守 D-104 的去 AI 腔清单（无否定修正、无三连排比、无破折号金句、无解说 closer）。字数 80–109。
落地：`build.sh` exit=0，md5 `f3ec93b6917c6f08d08db9ba4b05dfdc` 已 cp 进实例 mods，42 条 / 9 story 核过。
代价/待验：① 仍未进游戏看折行（80–109 字约 5–7 行）；② 这是第五版口吻（金句→梗概→残文→百科→文艺），翻车太多，用户若再否就必须让他给一段参照文本，别再猜。

### D-106 副本故事第六版：按用户挑的「西幻翻译腔」写全九条
状态：`active`（2026-12-17 重写、jar 已拷进实例，**未进游戏实测**）
理由：用户对 D-105 四选样例（同一座金字塔的四种味道）评语：「1 3 差劲极了，2 4 都还行，再加把劲」——魂系物品描述风和轻松玩家口吻被否，古风散文（2）与西幻翻译腔（4）可用。
做法：九条统一用西幻翻译腔（类似 MC / 魔兽官方中文译文的腔调：「在……深处」「当……之时」「那一位」「它被关上了机」「受一道祝福」「那头巨物始终没有回应」），保留 D-102 的视频故事线；开头各写各的（风沙…… / 雪原之下…… / 暖海面上…… / 海底的城市…… / 地底深处…… / 繁茂洞穴…… / 下界还有…… / 下界的铁匠铺…… / 末地外岛之上……），字数 92–129。
落地：`build.sh` exit=0，md5 `1e3e1831fb40535248121d84e54f39a2` 已 cp 进实例 mods，42 条 / 9 story 核过。
代价/待验：① 仍未进游戏看折行（最长 129 字约 8–9 行，加名字/限时/条件约 120px，可视 186px 应够）；② 若用户想换 D-105 的 2 号古风，可整篇再换；③ 口吻史：金句 → 梗概 → 残文 → 百科 → 文艺 → 西幻翻译腔。

### D-107 副本故事第六版微调（用户抓的病句）
状态：`active`（2026-12-17，jar 已拷进实例）
理由 / 改动：① 金字塔「那条项链仍带着神的低语；当它重新回到王的颈间」被用户改成「当那条仍带着神的低语的项链重新回到王的颈间」（去代词指代，合成一个长定语）；② 苦寒监牢「他半个妹妹的军队攻破城堡」——「半个妹妹」不是人话，改「他同父异母的妹妹率军攻破城堡」；③ 顺手把古代工厂「它被关上了机」改「它被关掉了」。
落地：md5 `c87ce68b641b479a87263d307406ba5a` 已 cp 实例 mods，42 条 / 9 story 核过。
教训：写西幻翻译腔别把中文写坏——长定语从句可以，「半个妹妹」「关上了机」这种生造词会被一眼揪出来；代词指代上一句时宁可并成长定语。

### D-108 其余七条副本故事润色（按 D-107 的改法对齐）
状态：`active`（2026-12-17，jar 已拷进实例）
改动：卫城「以希腊之石筑成」→「用希腊石料筑成的城」；沉沦之城「凿开祭坛」「紫水晶台子」→「凿出一座祭坛」「紫水晶祭坛」、「巨物」→「巨兽」；古代工厂补上名号「被称作先驱者」；紫水晶巢补「紫水晶巨蟹」；熔岩竞技场「下界还有一座」→「下界有一座」；灵魂锻造厂「一旦认出你不是熟人」→「可当它发现来的是生人，便会动手」；废弃堡垒补「当作人质」、「逃走吧」→「逃走」。金字塔、苦寒监牢保持 D-107 的用户改法不动。
落地：md5 `cf94a2f3b321d78a515494e0b9bde513` 已 cp 实例 mods，42 条 / 9 story 核过。

### D-109 副本故事第七版：请 Kimi（kimi-k3.1-pro）重写九条
状态：`active`（2026-12-17 重写、jar 已拷进实例，**未进游戏实测**）
理由：用户被我的文笔磨烦了，直接点名「请 KIMI 来」，并补一句「不准用轨迹流动的」（= 不走硅基流动 / SiliconFlow）。
调用口径（已实测）：用 dashscope 的 `kimi-k3.1-pro`（模型清单在 `cache/endpoint_model_metadata.json` 的 dashscope 条目下，key 是 .env 的 `DASHSCOPE_API_KEY`）；坑：① `temperature` 只能为 1，传 0.9 报 400（Parameter 'temperature'=0.9 is not supported for kimi-k3 model）；② 必须带 `enable_thinking: false`，否则思考内容吃光 max_tokens、`content` 为空（8000 token 都不够）；③ `enable_thinking: false` + `max_tokens: 16000` 正常出 JSON。脚本 `scratch/story_rewrite/kimi_gen.py`，输出 `kimi_out_kimi-k3.1-pro.txt`。
结果：九条 135–160 字（比要求的 90–130 长），保留西幻翻译腔和 D-102 故事线，Kimi 自己加了几个收尾句（「直到石碑重新记下王的名讳」「只有巨兽的沉默比这座城市还要古老」「像守着一件迟迟无人来取的订单」等），未做删改、原样进 `pool.json`。
落地：`build.sh` exit=0，md5 `9a44e5567e2325a36bfaf9e9d7c60805` 已 cp 实例 mods，42 条 / 9 story 核过。
代价/待验：① 仍未进游戏看折行（最长 160 字，约 10 行，加名字/限时/条件约 140px，可视 186px 应够，但没实测）；② Kimi 加的收尾句里有几处像 AI 金句，用户是否认要看他；③ 紫水晶巢「长须随水声摆动」是 Kimi 自加细节，百科没这说。

### D-101 方块工坊（BuilderMCP）的 MCP 链接打通：Hermes 要设 `protocol: legacy`
状态：`active`（2026-12-17 已改 profile config、工具实测通）
理由：用户 2026-12-17 要「连接方块工坊（本地装好的）」。现象：Hermes 调 `mcp__buildermcp__get_scene` 等全回 `This MCP session has disconnected. Reconnect before editing.`，但 38741 活着、curl/SDK 先 `initialize` 都能通。
根因（读 Hermes `tools/mcp/connection.py::_negotiate_session` + BuilderMCP `src-tauri/src/mcp.rs` + 本机 SDK 实测）：Hermes 的 MCP 客户端 `protocol=auto` 会先试 2026-07-28 现代协议的 `server/discover`，rmcp 3.11.0 应答成功 → 走无状态路径、**不调 `initialize`**；而 BuilderMCP 的会话表只在 `McpServer::initialize` 里 `sessions.insert` → JS `mcpSessions.get(sessionId)` 查不到就抛那句话。curl/python SDK 用 `initialize` 起步所以不走这条。
落地：`hermes config set mcp_servers.buildermcp.protocol legacy`（写进 profile `mcpack/config.yaml`；`protocol` 属 TransportIdentity，运行时 reconcile 自动断开重连，约 1 分钟内生效）；重连日志 `registered 33 tool(s)` 后 `get_scene` 正常返回（project 60d4fdf7…），方块工坊「MCP 设置」对话框的会话列表显示 `hermes-agent · 8e2cc2e8`。
代价/待验：① 升 Hermes 或 BuilderMCP 版本要复查（Hermes 去掉 legacy 值或 rmcp 改了会话登记时机就会复发）；② 期间重启过一次方块工坊以排除旧进程（重启后 PID 37564，端口 38741 重新监听）；③ 应用不常驻——窗口关了 MCP 服务就没了；④ 之前「调试跳过」用的 `/mcp` 会话 id 与工具注册无关，别混。

### D-107 装 Better Combat 2.4.0（近战战斗层：动画 / 武器碰撞盒命中 / 双持 / 横扫重做）
状态：`active`（2026-12-17 三个 jar 已装实例、启动到主菜单加载通过，**未进游戏实测**）
理由：用户 2026-12-17 提「更好的战斗 mod」。Better Combat（ZsoltMolnarrr）在 1.21.1 NeoForge 有官方构建，是成熟近战手感 mod（Minecraft Dungeons 风格：挥砍动画、按武器碰撞盒判定命中、武器攻击距离不同、双持交替出手、横扫重做、长按连击），跟「搜打撤 + 灾变 boss」的近战体验直接对口。
落地（`mods/` 三个 jar 已拷入，staging 在 `mcpack-dev/combat-staging/`，sha1 与 Modrinth API 一致）：
- `bettercombat-neoforge-2.4.0+1.21.1.jar`（1,045,389 字节，sha1 `bacbc8c8…`，ARR → 按 D-028 原样装不改；2026-07-14 发布；jar 内 jarjar 带 tiny-config）
- 必选前置 `cloth-config-15.0.166-neoforge.jar`（1,164,704 字节，sha1 `f884a24f…`，LGPL-3.0，2026-12-13 发布）
- 必选前置 `player-animation-lib-forge-2.0.4+1.21.1.jar`（203,149 字节，sha1 `05be8ddc…`，MIT，beta；文件名带 forge、mods.toml 里声明的是 neoforge）
依赖核对：bettercombat 要 neoforge ≥21.0 / mc [1.21,) / playeranimator ≥1 / cloth_config ≥15.0.0，实例 21.1.268 全满足；playeranimator 要 mc [1.21,1.21.2) 满足；cloth_config 要 neoforge ≥21.0.110-beta 满足。
验证：`tools/launch-instance.py` 启动到主菜单（`Game took 38.056 s`、Sound engine started），日志 mod 列表含 Better Combat 2.4.0+1.21.1 / Cloth Config v15 API 15.0.166 / Player Animator 2.0.4+1.21.1，无 bettercombat 相关报错（唯一 ERROR 是 DH 的 Modrinth 连通超时，既有）；启动生成了 `config/bettercombat/`（client.json5 / server.json5 / fallback_compatibility.json / weapon_trails.json）。进程已关。
代价/待验：① 未进游戏实测（手感、动画、命中判定、双持、长按连击）；② 灾变武器没有专属 weapon_attributes，走 `fallback_compatibility.json` 的 id 正则猜（scythe/spear/halberd/claymore…），猜得不对要补专属 JSON；③ 横扫口径变了——`allow_vanilla_sweeping=false`、`allow_reworked_sweeping=true`，挥一刀打多只怪伤害递减（要满伤得附魔横扫之刃），D-036 按原版近战调的难度分档可能要重审；④ 武器攻击距离有变化，影响 boss 风筝手感；⑤ `client.json5` 生成出来 `isDebugOBBEnabled: true`（挥砍时可能画碰撞盒调试线），看着别扭就改 false；⑥ 改的是全局近战，没有「只对副本生效」的开关。

### D-108 装 Epic Knights + 副本白名单开关 epicGear（怪物穿中世纪装备）
状态：`active`（2026-12-17 已装 jar + 已实现、dungeon-manager jar 已部署、启动到主菜单加载通过，**未进游戏实测**；⚠️ 用户先问「这个功能可以做上」，我直接动了手没先讲方案，用户后来说「你在制作什么，我还不知道你的方案」——方案细节待用户过目）
理由：用户 2026-12-17 定「这个功能可以做上」——按副本白名单让怪穿 Epic Knights 装备。Epic Knights 自己的 `mobs_equipment` 只认启动时已存在的维度（副本维度 `dungeonmanager:raid_N` 认不到，见 facts「Epic Knights 事实」），所以开关放 `pool.json` 每条副本的 `epicGear`。
落地：
- 实例 `mods/` 加 `epic-knights-1.21.1-neoforge-10.17.jar`（10.17，ARR 原样装）+ `architectury-13.0.12-neoforge.jar`（584,731 字节，sha1 `646dace2…`，Epic Knights 必选前置；Cloth Config 15.0.166 已随 Better Combat 装了）。jar 数 40。
- `dungeon-manager`：`RaidSpec` record 末尾加 `boolean epicGear`（全部老构造/with* 补 false）；`RaidPoolLoader` 读 pool.json 可选字段 `epicGear`（缺省 false）+ 读 `data/dungeonmanager/raid/epic_gear.json`（同 coins.json 一套数据包覆盖，出厂兜底在 `RaidEpicGear.BUILTIN`）；新类 `dimension/RaidEpicGear`（record Gear：mobs 集合 + 每槽位 id 列表 + chance；`onEntityJoin` 走 `ServerEvents.onEntityJoinLevel(EntityJoinLevelEvent)`，条件是副本维度 + `spec.epicGear()` + 实体是 `Mob` 且类型在 mobs 清单里 + `!loadedFromDisk()`；**只在空槽位掷**不覆盖原有弓/弩；概率照 Epic Knights 的 `rand.nextInt((int)(n/chance)) < n`，主手和四甲用 chance，副手盾 0.5×chance；物品 id 走注册表字符串不编译依赖 magistuarmory，没装就查不到 AIR 不穿）。
- `epic_gear.json` 出厂清单：chance 0.5；mobs 11 种（zombie/husk/drowned/skeleton/stray/wither_skeleton/pillager/vindicator/zombified_piglin/piglin/piglin_brute）；helmets 12（chainmail/norman/maximilian/cuirassier/face_helmet + armet/barbute/bascinet/greathelm/kettlehat/sallet/stechhelm）、chestplates 14、leggings 10、boots 12、weapons 19（全是 `magistuarmory:steel_*`：pike/bastardsword/estoc/claymore/zweihander/shortsword/heavymace/morgenstern/heavywarhammer/lucernhammer/lochaberaxe/concavehalberd/ranseur/ahlspiess/katzbalger/stylet/flamebladedsword/chivalrylance/chainmorgenstern）、shields 9（steel_kiteshield/roundshield/pavese/target/rondache/buckler/tartsche/ellipticalshield/heatershield）。id 都对过 epic-knights 10.17 jar 里的 item model 列表（`steel_guisarme`、`steel_heater` 不存在，已避开）。
- **白名单当前为空（2026-12-17 用户定：现有的 WDA 不要动，「人家的体系已经很完善了」）**：第一版曾给 6 条 WDA 副本（illager_campsite / illager_fort / greenwood_pub / illager_windmill / bandit_towers / monastery）挂过 `epicGear`，用户否决后已从 pool.json 删掉（42 条全部无该字段 = false），重编部署 `build3/dungeon-manager-1.0.0.jar` 654,756 字节 md5 `f51c63243e3192a333d273d7f63ff403`（/reload 已生效的旧 jar 是 build2 的 md5 `2047d34e…`）。开关代码/清单保留，等非 WDA 的中世纪副本入池再挂。
验证：javac exit=0；`build2/dungeon-manager-1.0.0.jar` 654,739 字节 md5 `2047d34ef1730a1e8872a89da0e287eb` 已拷入实例 `mods/`（build/ 下那份 jar 被锁「Device or resource busy」→ 改在 build2/ 编的），zip 无 0 字节 class、含 RaidEpicGear.class / epic_gear.json / pool.json 6 条 epicGear=true；`tools/launch-instance.py` 起到主菜单（Game took 39.747 s、Sound engine started），日志 `loaded bundled epic gear (11 mobs, chance 0.5)`、mod 列表含 Epic Knights 10.17 / Architectury 13.0.12，无本次新增报错（Epic Knights 自带 `steel_pavise` blockstate 与 `cat_ears_decoration` 模型 warn 是它自己的既有问题），进程已关。**未进游戏实测**。
代价/待验：① 未进游戏实测（进这 6 个副本之一看日志 `epic gear: ... equipped in dungeonmanager:raid_N (#k)`、怪是不是真的身上有甲、穿甲后难度涨多少）；② Epic Knights `equipMonsters` 保持默认 true（只对主世界/下界/末地生效，副本维度不受它影响；主世界空岛不刷怪所以没感知）；③ 掉落率没动（`setItemSlot` 默认丢弃率 8.5%，要不要让钢件能掉、掉率多少待定）；④ 穿装备会抬难度分档，6 个白名单里有难度 1 和 4 各几个，要实测后再定；⑤ 只有 `Mob` 会被穿，铁傀儡/村民不穿；死亡后装备进掉落表与否看默认；⑥ 白名单里 `greenwood_pub` 那局村民多、怪是骷髅僵尸——穿甲合理；`bandit_towers` 里是骷髅（原版主手空 → 会拿到钢武器）。

### D-106 难度档按推荐装备重划：铁装 / 附魔铁 / 钻石装 / 附魔钻石
状态：`active`（2026-12-17 已改 pool.json、jar 已部署、启动加载通过，**未进游戏实测**）
理由：用户 2026-12-17 反馈「难度二是快速定的，很明显不合理」「按推荐难度变档」。WDA 无官方难度评级（facts「WDA 没有官方难度评级」），攻略只有小结构铁装 / Keep Kayra·Shiraz 至少钻石 / Mechanical Nest 最危险几句粗口径。四档口径：难度 1 = 铁装（白板铁套 + 铁剑盾）；难度 2 = 附魔铁（或铁套带盾 + 金苹果）；难度 3 = 钻石装；难度 4 = 附魔钻石（带图腾，foundry 带抗火）。
清单（改后 WDA 33 条按 6/4/13/10；灾变 9 条自选不评）：
- 难度 1（6）：monastery、merchant_campsite、illager_campsite(2→1)、fishing_hut(2→1)、jungle_tree_house(2→1)、mushroom_mines(3→1)
- 难度 2（4）：illager_galley、illager_windmill、small_blimp、undead_pirate_ship(3→2)
- 难度 3（13）：mushroom_house(2→3)、infested_temple(4→3)、abandoned_temple、bathhouse(4→3)、illager_corsair、bandit_village、coliseum、greenwood_pub、scorched_mines、thornborn_towers、mining_complex、plague_asylum、mushroom_village
- 难度 4（10）：shiraz_palace、keep_kayra、kisegi_sanctuary、illager_fort、heavenly_challenger、heavenly_conqueror、heavenly_rider、bandit_towers、foundry、mechanical_nest
用户当场修正：bathhouse「很危险」4→3；abandoned_temple「幻术师和骷髅很难缠」3→1 撤回、留 3；merchant_campsite 的 3 只补刷铁傀儡「不要管，村庄太简单」留难度 1。依据（除攻略几句外是我推算）：WDA jar 的刷怪笼/静态怪清单 + 原版怪强度（卫道士 13 伤、猪灵蛮兵、凋灵骷髅凋零、唤魔者尖牙、劫掠兽、绿荫酒吧卫道士 40 伤）。
落地：`pool.json` 改 8 条 difficulty（undead_pirate_ship 3→2、illager_campsite 2→1、bathhouse 4→3、infested_temple 4→3、mushroom_mines 3→1、mushroom_house 2→3、fishing_hut 2→1、jungle_tree_house 2→1）；`build.sh` exit=0；`dungeon-manager-1.0.0.jar` 646,980 字节 md5 `4990749816708e7864851c6033d38743` 已拷入实例 mods；jar 内 pool.json 核过 42 条（9 灾变 + 6/4/13/10）；`launch-instance.py` 起到主菜单 33.39 s，日志 `loaded bundled raid pool (42 entries)` 无新报错，已关进程。
代价/待验：① 未进游戏实测新档；② bathhouse 最初按攻略「小结构铁装」判 1 被用户否（「很危险」），攻略那句口径当反例记；③ 最没底：infested_temple 4→3（5 个试炼笼按原版机制算）、undead_pirate_ship 3→2（2 个骷髅笼 + 80 血船长）、mushroom_house 2→3（2 个猪灵蛮兵笼）；④ 只改 difficulty 数值，限时和撤离条件一条没动。

### D-109 拦住 glyphcast「登录送法术书」：法术书不能白给
状态：`active`（口径定，未实现——桥 mod 还没写）
理由：用户 2026-12-17 定「拦住拦住拦住，这么珍贵的道具我可不能让他们那么轻易获得」。glyphcast 的 `TomeGift.onLogin` 在每个玩家第一次登录时直接塞一本 `glyphcast:spell_tome`（无配置开关），搜打撤里等于白送起手法术书，与「搜」的稀缺性冲突。
口径：登录自动发法术书要拦掉；法术书获取途径另定（副本掉落 / 商店 / 配方，未定）。
代价：实现要走我们自己的附属 mod（mixin `TomeGift.onLogin` 或 `CommonEvents.onLogin` 把赠送拦掉），glyphcast jar 本身不动（许可 MIT/ARR 两边对不上，按严口径不碰它 jar）；未实现、未实测。

### D-110 外置法力容器选定 Unified Mana（glyphcast 走它的 UMP 共享池）
状态：`active`（口径定，未实现：jar 未装、桥 mod 未写）
理由：用户 2026-12-17 选「Unified Mana」。Glyphcast 自己零 mana，要靠外置蓝条 + 我们的桥；选 Unified Mana 是为了以后包里的魔法 mod 共用一条 UMP 池（1.21.1 NeoForge 页列 18 个桥：Mahou Tsukai / Ars Nouveau / Iron's Spells / Botania Revived / Roots Classic / Eidolon / Psi / Tensura 等，服务端 API `UnifiedManaAPI` / `ManaSourceProvider` 可注册自定义法力源并花 UMP）。
代价/待办：① 它的容量来自已装魔法 mod 的原生蓝（倍率折算），单装它 + glyphcast 池子是 0 → 我们的桥必须自己注册 glyphcast 法力源供容量（API 里自定义源能不能供容量要读 jar 核实）；② 1.21.1 NeoForge 0.18.2 是 beta（0.19.0 也标 beta）、ARR、需 neoforge ≥21.1.265（实例 21.1.268 满足）；③ 要写附属 mod：服务端拦 `CommonEvents.onCast`/`SpellCaster.handleCast` 查扣 UMP、客户端钩 `DrawingController` 收绘制费；④ 消耗数值未定。

### D-112 附属 mod `glyphcastmana` 1.0.0 落地（Glyphcast × Unified Mana 桥，按可发布标准写）
状态：`active`（2026-12-17 已实现、jar 已部署实例、启动到主菜单加载通过，**未进游戏实测**）
落地：新工程 `mcpack-dev/glyphcast-mana/`（包 `com.mcpack.glyphcastmana`，MIT，mods.toml 带 README/LICENSE/build.sh/中英 lang；modId `glyphcastmana` 1.0.0，依赖 neoforge ≥21.1.265、mc 1.21.1、glyphcast ≥1.1.0、unifiedmana ≥0.18.2，均 required）。
做的东西：① 注册 Unified Mana 法力源 `glyphcastmana:glyphcast`（容量 100 UMP、初始满、2 UMP/s；`FMLCommonSetupEvent` 里注册；`ManaSourceProvider` 读配置）；② 施法扣蓝：mixin `SpellCaster.handleCast` HEAD，先镜像 glyphcast 自己的早退（死亡/观战、`LAST_CAST` 冷却、index<0 哑火、法术未知或被 glyphcast 禁用）再扣，不足取消 + 动作栏；③ 绘制扣蓝：客户端 `ClientDrawingGuard`（`ClientTickEvent.Post` 读公开 `DrawingController.mode()==DRAWING` + `GlyphKeys.input.drawDown()` 边沿，延迟 0.176s 同原实现）每新一笔发 C2S `glyphcastmana:stroke_charge`，服务端扣 `stroke_cost`，不够回 S2C `glyphcastmana:mana_denied` → 客户端反射调私有 `DrawingController.cancel()` 取消绘制 + 动作栏；④ 登录自动发法术书：mixin `TomeGift.onLogin` HEAD 取消（D-109，配置 `tome_gift.block_auto_gift` 默认 true）；⑤ 配置 `config/glyphcastmana-common.toml`：`mana.max_mana=100` / `regen_per_second=2`、`drawing.stroke_cost=2`、`casting.*` 16 张表（fireball 15 / lightning 20 / shield 12 / levitate 8 / blink 8 / freeze 12 / heal 15 / starfall 25 / gust 8 / wall 10 / shockwave 12 / tunnel 8 / grow 5 / light 4 / recall 20 / summon 20；0 = 免）、`tome_gift.block_auto_gift=true`。数值全是我拍的默认值，改 toml 即调。
验证：`build.sh` javac exit=0（仅原版 jar 缺 jetbrains 注解的既有警告）；`glyphcastmana-1.0.0.jar` 18,118 字节 md5 `ab4a4f7749e368fa623ea3932bb9954a`；三 jar 已拷入实例 `mods/`（`drawn-magic-1.21.1-neoforge.jar` sha1 `8378a618…`、`unifiedmana-1.21.1-neoforge-0.18.2.jar` sha1 `76de7885…`、`glyphcastmana-1.0.0.jar`），mods 计数 44 → 47；`tools/launch-instance.py` 启动到主菜单（`Game took 98.838 s`），日志：mod 列表含 Glyphcast 1.1.0 / Glyphcast Mana 1.0.0 / Unified Mana 0.18.2；`Registered Unified Mana source provider: glyphcastmana:glyphcast` + 我们自己的 `registered Unified Mana source glyphcastmana:glyphcast (capacity=100.0, regen=2.0/s)`；生成 `config/glyphcastmana-common.toml`、`glyphcast-common.toml`、`unifiedmana-common.toml`；无 ERROR/FATAL、无本 mod mixin 报错；已关掉进程。
代价/待验：① **全未进游戏实测**：蓝条 HUD 是否出现（Unified Mana 客户端 HUD 在只有我们一个源时显示不显示未验）、画一笔记扣 2、法力打空时绘制是否被中断 + 动作栏红字、施法扣表、冷却/哑火不扣、登录不再送书（日志 `blocked the automatic Glyphcast spell tome gift for ...`）、`/reload` 后配置生效；② mixin 打的是 glyphcast 内部方法（`handleCast`/`TomeGift.onLogin`/私有 `LAST_CAST` 字段）与反射 `DrawingController.cancel()`——glyphcast 升版改这四处会断，mixin config `required:true` 会让它报出来；③ 绘制扣蓝是客户端合作制（服务端仍权威扣钱，改客户端能少扣笔画费但省不了施法费）；④ glyphcast 自带法术书配方（书+青金石+荧光石粉）没拦，获取途径仍待定；⑤ 三 jar 都是硬依赖，服务端/客户端都要装齐；⑥ 还没做 Git 提交/推送（D-071 仓库走 GitHub REST API 脚本）。

### D-111 击杀怪物弹窗：自己写进 dungeon-manager，弹怪自己的小模型 + 短音效 + 连杀 ×N
状态：`superseded`（2026-12-17 用户要求拆成单独 mod）
→ 见 archives/D-111-击杀怪物弹窗-写进dungeon-manager.md
理由：用户 2026-12-17：「只需要击杀怪物的时候，屏幕上当的一下弹出来一个小图标，再杀再弹，很有打击感」，图标口径选「怪物头」。现成 mod 走不通（Krylix 的击杀条只在死者是玩家时触发、杀怪只进左上角统计；Modrinth `kill-feed` 只有 Fabric 且 ARR）。
口径：副本维度里玩家杀**非玩家**生物 → 只给击杀者本人发 `MobKillPopupPayload(ResourceLocation entityTypeId)`；客户端在准星下方（屏幕高度 0.62 处）画约 30px 小框（淡金边 + 半透明黑底），用原版 `InventoryScreen.renderEntityInInventory` 画那只怪自己的 3D 小模型（正脸偏 22°、scissor 裁到框里），120ms 内 0.5→1.18 倍弹起、160ms 回落 1 倍、总 720ms，末尾 160ms 淡掉底衬；同时播原版 `entity.player.attack.strong`（1.25 起，连杀每杀 +0.06、最多 5 档）；1.5 秒内连杀算连杀，框右下角 `×N`。杀玩家不弹；主世界杀怪不弹。
落地：新类 `net/MobKillPopupPayload`、`client/ClientMobKillPopup`、`client/MobKillPopupRenderer`；`ServerEvents.onLivingDeath` 发（`!(victim instanceof Player) && isRaidDimension`）；`DungeonManager.registerPayloads` 注册 `mob_kill_popup`。`build.sh` exit=0；jar 661,328 字节 md5 `6d0722724eef3d8420da3793f1d8907a` 已拷入实例 mods（比上版 655,387 / `9a44e556` 多 3 个 class，无 0 字节 class）；`launch-instance.py` 起到主菜单（Sound engine started、Game took 95.8 s），日志 `loaded bundled raid pool (42 entries)`、mod 列表含 Dungeon Manager 1.0.0，无本次新增报错；进程已关。
代价/待验：① 未进游戏实测：模型朝向/大小/位置、弹出节奏、音量音调、×N 位置；② 画的是整只怪的小模型（没有截脸），恶魂/蜘蛛/幻翼这类宽扁模型可能被框边裁；③ 模型不跟着淡出（末尾直接消失）；④ 新建的干净实体，不显示装备/粒子（例如穿 Epic Knights 钢甲的怪这里光着）；⑤ 每人各自弹自己的击杀，队友击杀不通知。

### D-113 击杀弹窗拆成独立 mod `killpop`（D-111 推翻）
状态：`active`（2026-12-17 已实现、jar 已部署、启动到主菜单加载通过，**未进游戏实测**）
理由：用户 2026-12-17：「这个拆成单独的 mod 的呀，不要把它加在一起了」。功能口径与 D-111 完全一样（副本里杀非玩家生物 → 准星下方 30px 小框弹怪自己的模型、弹起回落 720ms、短音效、1.5 秒内连杀 ×N），只换住的地方。
落地：新工程 `mcpack-dev/killpop/`（modId `killpop`，包 `com.mcpack.killpop`，MIT，无 mixin、无 Curios 依赖，只要求 neoforge ≥21.1.118 + mc 1.21.1）：`KillPop`（@Mod + 注册 payload `killpop:mob_kill_popup`）、`KillPopupEvents`（GAME bus 的 `LivingDeathEvent`，副本维度按名字认——`killpop` 不编译依赖 dungeon-manager，只判 `killer.level().dimension().location()` 的 namespace=`dungeonmanager` 且 path 以 `raid_` 开头，跟 dungeon-manager 的 `RaidDimensions` 同口径）、`net/MobKillPopupPayload`、`client/ClientMobKillPopup`、`client/MobKillPopupRenderer`（代码从 dungeon-manager 原样搬）。dungeon-manager 已撤回 D-111 的全部改动（删 3 个类、`ServerEvents.onLivingDeath` 发包含金 + `DungeonManager.registerPayloads` 注册行 + 加的 2 行 import），重编到 `build2/`（`build/` 下旧 jar 被锁）→ `build2/dungeon-manager-1.0.0.jar` 655,387 字节 md5 `c632c7adb3d164e8099bf29f080c6217` 已拷入实例 mods，zip 核对就是老 jar 的 class 集合（无 Popup 类）。
验证：`killpop` 的 `build.sh` exit=0，`build/killpop-1.0.0.jar` 9,564 字节 md5 `97758c5fd8c9439fbfc1180c0e58a0ca`，zip 含 5 个 class 无 0 字节，已拷入实例 `mods/killpop-1.0.0.jar`；`launch-instance.py` 起到主菜单（Sound engine started 19:07:50、Game took 80.1 s），日志 `Found mod file "killpop-1.0.0.jar"`、mod 列表 `Kill Pop 1.0.0 (killpop)`、`[killpop] init (mob kill popup)`，无 killpop 相关报错；进程已关。
代价/待验：① 未进游戏实测（同 D-111 五条）；② 副本维度判断是字符串约定，哪天 dungeon-manager 改维度前缀（`raid_`）要同步改 `killpop/KillPopupEvents`；③ 以后别的维度想弹不会生效（只认 `dungeonmanager:raid_*`）；④ 装不装 `killpop` 与 dungeon-manager 互不影响。

### D-114 村庄袭击副本（CTOV 中村 + 超平坦 + 原版袭击 + RAID_ENDED）+ 军械商 NPC
状态：`active`（2026-12-17 已实现、dungeon-manager jar 已部署、起到主菜单无报错，**未进游戏实测**）
理由：用户 2026-12-17 定「村庄袭击副本」「中世纪建筑群，有村民」「地形很平、草少视野好、没坑坑洞洞」「撤离条件是袭击结束」「走原版 Raid」「村民穿 Epic Knights 装备」「限时」「不判玩家赢没赢，袭击结束就算」「村民不能打架先期接受」「商人换一个外观」。大村 252×256 被否（「太大游戏体验会很差」）→ 选 CTOV **`ctov:medium/village_plains`**（方块工坊拼图预览 116×18×129、100 拼块）。
落地（袭击）：
- 实例 `mods/` 加 `[neoforge]ctov-1.21.1-3.6.4.jar`（CTOV 3.6.4；前置 lithostitched 1.8.1 已随 Tectonic 在）。CTOV 没有自己的 structure_set，它在 java 里把村结构加进 `minecraft:villages` 集。
- `RaidSpec.DimensionKind` 加 **FLAT**：`RaidDimensionFactory` 的 FLAT 分支造 `FlatLevelSource`——基岩 1 + 土 2 + 草 1、biome plains、无 decoration / 无 lakes（没草花没湖没坑）；结构白名单读 `RaidCuration.pending()`，在 STRUCTURE_SET 注册表里找含白名单结构的集、剪成只留该 entry 的 `Holder.direct(new StructureSet(kept, placement))` 塞进 `FlatLevelGeneratorSettings` 的 structureOverrides（flat 走 `createForFlat`，不经过 createForNormal 的 mixin）。维度类型借 overworld（`hasRaids()` 为 true，原版 Raid 要）。
- 原版袭击：新类 `dimension/RaidAssault`（`RaidTimeoutHandler.check` 每秒调 `RaidAssault.tick(level)`）：spec 带 `RAID_ENDED` 条件、维度没开始过 → 给首个活人挂 1 级 `MobEffects.RAID_OMEN`（20 tick）→ `level.getRaids().createOrExtendRaid(player, player.blockPosition())` → 记住 `raid.getId()`；每秒 `raid == null || isOver() || isStopped()` 就置 ENDED。`RaidDimensionFactory.remove` 里 `RaidAssault.forget(key)`、`RaidTimeoutHandler.reset` 里 `RaidAssault.reset()`。
- 新条件 `RaidRequirement.Kind.RAID_ENDED`（target `-`、count 1；`RaidObjectives.progress` 读 `RaidAssault.isEnded(dim)`；describe「袭击结束」/「等袭击结束」；HUD 显示「袭击结束 0/1」）。`RaidSpec.assaultPool()`；终端左栏把它排在灾变后（`RaidPortalMenu.optionCount/startRaid`、`RaidPortalScreen.optionLabels/introLines`，ROW_GAP 16→15，第 14 项）。
- `pool.json` 第 43 条：`id village_plains`、`structure ctov:medium/village_plains`、`durationTicks 36000`（30 分钟）、`difficulty 3`、`kind flat`、`epicGear true`、`requirements [RAID_ENDED 1]`。lang zh「平原村庄」/ en「Plains Village」。
- `epic_gear.json` mobs 加 `minecraft:villager`（11→12 种）：村民生成按 0.5 穿钢甲拿钢武器（村民没攻击 AI，看着像民兵）。
落地（军械商，D-114）：
- 新类 `dimension/RaidMerchant`：**普通平原村民**（`VillagerType.PLAINS`）+ `VillagerProfession.NITWIT`（傻瓜职业：招工谓词恒假、没有工位/trade_set → 不会去抢村里的工作台变职业、也不会 restock 刷掉我们 `setOffers` 挂的货单；`Villager.mobInteract` 只看 offers 非空就开交易界面，不看职业）+ 头顶 `entity.dungeonmanager.quartermaster`（zh「军械商」/ en「Quartermaster」）+ tag `dungeonmanager:quartermaster`。**会走会跑、能被打能死**（没有 NoAi / invulnerable）。**发光保留**（`setGlowingTag(true)`，用户 2026-12-17「发光保留」）。
  **2026-12-17 用户改口**（先前版本是雪原大衣 + 无 AI 站桩 + 无敌 + 发光描边，用户说「站着不动、打不死不好，正常村民样式儿就行，扔进村庄」→ 撤了雪原/站桩/无敌；发光后来又留回来）。落点：村庄中心 = `prep.placement.areaX()/areaZ()`（结构外接盒中心）往外扩半径 16 找能站人的格子（优先 dirt/草径/沙砾/圆石，其次任意实心面上方两格空）。
- 交易：**以物易物，要钢锭** `magistuarmory:steel_ingot`（村民交易界面只认物品，硬币面值 1 摆几百枚不现实；也不加对 economy 的编译依赖——物品按 id `BuiltInRegistries.ITEM.get` 查）：shortsword 4 / bastardsword 6 / claymore 7 / zweihander 10 / kiteshield 7 / concavehalberd 8 / heavywarhammer 8 / greathelm 9 / knight_chestplate 12；maxUses 9999、xp 0、价格系数 0；缺物品的条目跳过并记 warn。数量是按配方钢量拍的，可调。
- 生成时机：`RaidPreparation.enter` 的 `spawnExtraGolems` 之后，条件 `RaidAssault.hasAssault(activeSpec)`（带 RAID_ENDED 的就是袭击副本）。
- D-087 的「副本里村民拒绝交易」对商人放行：`ServerEvents.refuseVillagerTrade` 里 `target.getTags().contains(RaidMerchant.TAG)` → 不拦。
验证：`build.sh` exit=0；最新构建 `build/dungeon-manager-1.0.0.jar` 665,049 字节 md5 `5991cb4eff762af0bb760cfbc5f6bb0a` 已部署实例 mods（加了发光；前一版 665,021 / `3d7dcbcc` = 正常村民不发光版；更早 664,812 / `765c4310` = 雪原+站桩+无敌版）；`launch-instance.py` 起到主菜单（Game took 68.31 s、Sound engine started），日志无 ERROR；进程已关。**未进游戏实测**。
代价/待验：① 未进游戏实测（进村看平地形无草花、村 locate 到 ctov:medium/village_plains；日志 `assault started in ...` 有没有、波次起没起、打完 `assault ... ended` → HUD 变绿 → 撤离放行；村民穿甲照不跑；商人站对地方没、右键出不出交易界面、搜索引擎 / 发光是否有用）；② 原版 Raid 要 `level.isVillage(center)`（床 POI）为真、玩家在中心 96 格内才算这一局的人，村 116×129 角上可能超 96 格；床被拆/烧 → 原版判 LOSS/stop → 也算「结束」（按用户口径可接受）；③ FLAT 白名单只作用于 FLAT 分支；④ 30 分钟 / 难度 3 / 钢锭价全是拍的；⑤ 商人交易界面是原版村民界面（不是 economy 的余额界面），要按余额买的话得另写；⑥ 终端左栏 14 行、ROW_GAP 15 很挤；⑦ 商人现在会乱走、会挨打会死（用户要的），袭击里可能跟着村民一起被灾厄村民打死——实测看要不要再调。


### D-115 glyphcastmana 加自绘法力条（可开关取代 Unified Mana 的 HUD）：细横条 + 数字 + 满池隐藏
状态：`active`（2026-12-17 已实现、jar 已部署实例、启动到主菜单加载通过，**未进 HUD 实测**）
理由：用户 2026-12-17：「这个法力条长得好丑还显示不太对」「造型很丑」→「自己画一个吧」；查过没有改 Unified Mana HUD 的附属/材质包（facts「Unified Mana 客户端 HUD」）。
落地（`mcpack-dev/glyphcast-mana/`，glyphcastmana 1.0.0 加内容，非新 mod）：
- 新 CLIENT 配置 `config/glyphcastmana-client.toml`（`modContainer.registerConfig(Type.CLIENT, …)`，仅 `FMLEnvironment.dist.isClient()` 注册；mod ctor 里 `modBus.addListener(ClientManaHud::onRegisterGuiLayers)`）：`hud.replace_unified_bar = true`（开关：true = 隐藏 Unified Mana 的条 + 显示我们的条；false = 还原它的条、我们不画）、`hide_when_full = true`、`hide_when_full_delay_seconds = 3`（保持 3 秒）、`show_numeric_value = true`、`offset_x = 0` / `offset_y = 0`。
- 抑制原条：client mixin `ManaHudLayerMixin` 打在 `com.unifiedmana.client.ManaHudLayer.render(GuiGraphics, DeltaTracker)` HEAD，`replace_unified_bar` 为 true 时 `ci.cancel()`（写进 mixins.json 的 `"client"` 数组；池/同步/消耗不动，只拦渲染）。
- 自己画：`client/ClientManaHud implements LayeredDraw.Layer`，用 NeoForge `RegisterGuiLayersEvent.registerAboveAll(glyphcastmana:mana_bar, …)`；读 `com.unifiedmana.client.ClientManaData`（isInitialized / getCurrentUmp / getMaxUmp / getRatio / isSilenced / getMillisSinceChange）。造型：`GuiGraphics.fill` 纯色——1px 黑边 + 深色底轨（0xF0151722）+ 天蓝填充 0xFF58C7F3（≤25% 变红 0xFFFF6B6B、silenced 灰 0xFF6B7280）+ 顶部 1px 白光泽，92×4，屏幕水平居中、`guiHeight - 58`（在血/饥饿/护甲行上方）；右侧 0.75 倍字「当前/上限」（整数，带阴影，低量变浅红）；满池且 3 秒没变化且没被 silenced → 隐藏（同 Unified Mana 语义）。
验证：`build.sh` exit=0；`glyphcastmana-1.0.0.jar` 23,326 字节 md5 `52d4e32f96958b0fb2eed84027ffa47c` 已拷入实例 mods（覆盖旧 `ab4a4f77`）；`launch-instance.py` 起至主菜单（`Game took 71.893 s`），mod 列表含 Glyphcast Mana 1.0.0、`registered Unified Mana source glyphcastmana:glyphcast (capacity=100.0, regen=2.0/s)`、生成 `config/glyphcastmana-client.toml`（默认值全对上）、无 ERROR/FATAL、无 mixin 注入报错；已关进程。
代价/待验：① **没进游戏看 HUD**（条的位置跟护甲/生命/饥饿/其它 mod HUD 会不会叠、颜色/字大小顺不顺眼、满 3 秒会不会藏、再花蓝会否立刻出现）；② `RegisterGuiLayersEvent` 是在 mod ctor 里用 `modBus.addListener` 挂的（没走 `@EventBusSubscriber`，那个 bus 参数已弃用）；③ `ManaHudLayerMixin` 依赖 Unified Mana 的类名/方法名，升版改名要跟；④ 我们的条只在 `replace_unified_bar=true` 时画（两者互斥），但 Unified Mana 自己的 `client/hide_when_full` 也仍生效于它自己（开着时反正被我们 cancel 了）；⑤ 无文字样式/渐变，纯色条；想换颜色/粗细改 `ClientManaHud` 常量重编。

### D-116 副本终端挂进创造页签（用户说「副本方块怎么找不到了」）
状态：`active`（2026-12-17 已改、jar 已部署、启动到主菜单无报错，**未进游戏点开创造页签实测**）
背景：用户 2026-12-17 说「我的副本方块怎么找不到了」。翻了下：`dungeonmanager:raid_portal`（lang 名「副本终端」）从 D-019/D-033 起就**没挂任何创造模式页签**（测试靠 `/give dungeonmanager:raid_portal`），`addCreative` 里只有 raid_remote/pair_link/soul_lantern/insurance_case/music_box。基地模板 `config/skyblockbuilder/templates/islands/default.nbt` 还在（5×5 石英台 + 箱子 + raid_portal + 商店终端，314B gz 里 palettes 有 raid_portal），没被动过。
改动：`DungeonManager.addCreative` 的 TOOLS_TAB 分支开头加 `event.accept(RAID_PORTAL_ITEM)` → 创造「工具与实用物品」页签能搜到「副本终端」了。pod_hull / pod_glass 的 BlockItem 没挂（没要求，先不动）。
验证：`build.sh` exit=0；`build/dungeon-manager-1.0.0.jar` 665,057 字节 md5 `f9562043594defcbc64e3c27e5c2ca7b` 已部署实例 mods；起到主菜单 54.631 s、Sound engine started、无 ERROR；进程已关。
待验：① 进游戏开创造搜「副本终端」/「副本」能不能看到（页签 = 工具与实用物品）；② 如果用户说的其实是存档里放好的方块没了（不是创造栏），那这个改动不解决——要再问。
### D-102 运行时副本维度建/删要补发 LevelEvent.Load/Unload
状态：`active`（2026-12-17 已改源码重编部署，主菜单启动通过，**未复测进副本**）
理由：2026-12-17 14:41 双人局崩服（`Exception during promotion of chunk to FULL status` → DH 3.4.1 `AbstractDhServerWorld.getLevel` 里 `ConcurrentHashMap.get(null)` NPE）。`dungeonmanager$createRuntimeDimension` 直接 `new ServerLevel` 没发 NeoForge `LevelEvent.Load`，DH 从没给它建 `DhServerLevel`；DH 的 `ServerLevelWrapper_neoforge.getWrapper` 只在 `WeakHashMap` 里放 `WeakReference`，被 GC 清掉后下一个 chunk 加载事件返回 null → DH 拿 null 当 key 崩服。
落地：`MixinMinecraftServer` 在 `levels.put` + `markWorldsDirty` 后补发 `NeoForge.EVENT_BUS.post(new LevelEvent.Load(newLevel))`，删维度时在 `level.close()` 前补发 `LevelEvent.Unload(level)`（对齐原版 `createLevels` / `stopServer`）；`dungeon-manager-1.0.0.jar` 646,993 字节 md5 `528f76c045d54cd5bcc2f83c628cfb59` 已部署，`launch-instance.py` 起到主菜单 75.5 s、0 ERROR。
代价/待验：① DH 现在会给每个 raid 维度建 `DhServerLevel`（LOD 生成开销 + DH 数据文件），要不要把副本维度从 DH 里排除另说；② 未复测双人进副本（只验到主菜单）；③ 崩服后 14:42 用户/PCL 重开的那局加载的还是旧 jar，要重启才生效。

### D-103 引魂灯可戴腰带槽；关掉低耐久全屏红闪
状态：`active`（2026-12-17 已落地，未进游戏验）
理由：用户 2026-12-17 提两条本地修改。① 引魂灯（`dungeonmanager:soul_lantern`）加 Curios `belt` 标签进腰带槽：本包玩家 `belt` 槽由 LSP 授予、Curios 自带 belt 槽定义，新建 `data/curios/tags/item/belt.json`（`replace:false`，同路径标签跨包合并，跟 `charm.json` 同一套路）；② 低耐久全屏红闪来自 Durability Viewer Continuation 的 `warningMode = "BOTH"`，改 `SOUND` 只留警告音。
落地：`dungeon-manager-1.0.0.jar` md5 `e57a379b5ecc78a9b878bfc8c48b895e` 已部署，起主菜单 41.7 s、0 ERROR；`config/durabilityviewer-common.toml` 已改且重载没被改回。代价：① 腰带挂着时不等于"手持"，引魂灯的箭头/右键救人不生效，得拿在手里；② 警告音还在，连声音也要关就改 `NONE`。

### D-104 连结石提示改 HUD 固定 + 左键拒绝；持石同意不扣石；修道院删蜜脾条件
状态：`active`（2026-12-17 已实现重编部署，主菜单启动通过，**未进游戏实测双人流程**）
理由：用户 2026-12-17 三条本地修改。① 收到连结请求不再走聊天框：服务端发 `PairRequestPayload`（`net/`），客户端 `ClientPairRequest` 存状态、`RaidHudRenderer.renderPairPrompt` 在屏幕顶部正中固定位置画三行（想与你连结 / 剩余秒数 / 左键拒绝·空手右键同意），`InputEvent.MouseButton.Pre` 左键（button 0、无 GUI 时）发 `PairRejectPayload` 并吞掉点击 → `RaidPair.reject()` 撤请求；发出方提示改 actionbar。② 玩家2拿着连结石右键玩家1 = 同意时不扣石头：`PairLinkItem.interactLivingEntity` 先试 `RaidPair.confirm(from, to)`，成功直接返回不 shrink。③ `pool.json` 的 monastery 删 `SUBMIT minecraft:honeycomb ×3`，只留 `KILL minecraft:iron_golem ×1`。
落地：`dungeon-manager-1.0.0.jar` 653,179 字节 md5 `593b0224311d1b4b6df9392c34f1b649` 已部署；起源 44.4 s、0 ERROR、raid pool 42 entries。
代价/待验：① 双人连结石流程（HUD 位置/左键拒绝/持石同意不扣石）没进游戏实测；② 提示在的时候左键会被吞（无 GUI 时），顺手挖方块会没反应；③ `pair_request_received` 那条旧 lang key 现在没人用了。

### D-105 报幕用中文名 + 小气艇限时翻倍 + 离本清边界墙
状态：`active`（2026-12-17 已改重编部署，主菜单启动通过，**未进游戏实测**）
理由/落地：① 报幕 `RaidPreparation.announce` 之前用 `structureName(target)`（key `structure.dungeons_arise.<id>`，WDA jar 没有这条 lang → 回退英文 "Small Blimp"）；改成 `prep.spec.nameComponent()`（`gui.dungeonmanager.raid.<id>`，zh_cn 有全部 42 条），没 spec 才回退 structureName。② `small_blimp`（难度 2 飞艇）`durationTicks` 18000 → 36000（15 → 30 分钟）。③ 边界墙残留：`ClientRaidWall` 只在准备期收过一次墙坐标，`/dungeon leave`、正常撤离、副本内阵亡重生都只传送不通知客户端，回到基地附近就被画出「不扣血的边界」。给 `RaidWallPayload` 加 `clear()`（halfSize<=0），`ClientRaidWall.accept` 见 <=0 置空；在 `RaidExtraction.finish`、`MixinMinecraftServer.removeRuntimeDimension`（疏散循环）、`ServerEvents.onRespawnPosition` 三处向离开的玩家发 clear。
验证：`dungeon-manager-1.0.0.jar` md5 `561e398fd12f65a23e1daac1a8b64780` 已部署；起主菜单 41.05 s、0 ERROR、raid pool 42 entries；jar 内 small_blimp 36000、monastery 只剩 KILL iron_golem ×1。
代价/待验：① 30 分钟只是翻倍，要更长/更短说一声；② 未进游戏实测报幕文字与离本后墙是否消失；③ 墙渲染仍只看坐标不分维度，若还有别的传送路径没发 clear 仍可能残留。

### D-106 副本时间独立 + 硬币不再重复刷新 + 非灾变副本禁刷灾变怪
状态：`active`（2026-12-17 已实现重编部署，主菜单启动通过，**未进游戏实测**）
理由/落地：
① 硬币重复刷新（bug）：`MixinRandomizableContainer` 把「注硬币」挂在 `unpackLootTable` 的 `@At("TAIL")`，而该方法只有一个 return——战利品表为空（已开过）时提前跳到 return 也会走到 TAIL，于是每开一次木桶/箱子都重掷硬币。改注到 `@At(INVOKE, target=LootTable.fill(...)... , shift=AFTER)`；开箱计数同样加 `getLootTable()==null` 早退。
② 非灾变副本禁灾变怪：`ServerEvents.onFinalizeSpawn`（自然刷怪 `setSpawnCancelled`）+ `onEntityJoinLevel`（模板刷出/刷怪笼/召唤 `setCanceled`）；条件是副本维度 `RaidObjectives.specOf(key)` 存在、其结构命名空间 ≠ `cataclysm`、实体 type 命名空间 = `cataclysm`（灾变副本放行）。
③ 时间独立：原来 `DerivedLevelData` 的 `getDayTime()` 读主世界、`setDayTime()` 空操作 → 副本天色永远跟主世界走（基地睡觉副本一起天亮、副本睡觉谁都不动、锁时间也白锁）。新建 `dimension/RaidLevelData implements ServerLevelData`：dayTime/gameTime/dayTimeFraction/dayTimePerTick 自存（构造时复制主世界当前值，dayTimePerTick=-1 每 tick 走 1），其余全委托主世界；`MixinMinecraftServer` 造运行时维度改用它（NeoForge 给 ServerLevelData 加的那几个 dayTime* 方法也得实现）。
验证：`dungeon-manager-1.0.0.jar` 656,210 字节 md5 `5f79d16d515d4491852cdca6164c7648` 已部署；起主菜单 42.66 s、0 ERROR、raid pool 42 entries、无 Mixin 注入失败日志。
代价/待验：① 未进游戏实测（副本里睡觉是否只把副本跳到天亮、基地睡觉是否不动副本、已开过的木桶是否不再出币、WDA 副本里灾变怪是否不再生成）；② 副本现在真的自己走时间了，`RaidPreparation` 的 entryTime / `RaidTimeoutHandler.holdTime` 之前空转，现在生效，lockTime 类副本要实测；③ 天气仍共用主世界那份。

### D-107 撤离条件冻结完成态 + 商店按难度撤离次数解锁铁/钻货品
状态：`active`（2026-12-17 已实现重编部署，快速进存档实测解锁读取/同步，**未游戏内走完整流程**）
理由/落地：
① 撤离条件全局冻结（`RaidObjectives`）：新增 `COMPLETED_BY_DIM`（维度 → 已满足条件 key `kind|target|count`）。`progress()` 先查是否已记完成（是 → 直接返回 count），否则算 `rawProgress`，达到数量就记进去。HUD / `/dungeon status` / `missing()` 都走 progress → 标成完成 ✔ 后不再回落（提交扣掉物品、丢东西都不会变回未完成）；`forget` / `reset` 一起清。
② 商店解锁（economy）：`shop.json` 货品可选 `unlock: {difficulty, clears}`；`ShopCatalog` 分 `ALL_ENTRIES`（含未解锁）与可见 `ENTRIES`，`refresh()` 按 `ShopUnlocks.clears(difficulty) >= clears` 过滤（索引 = shop.json 顺序，客户端服务端同一份可见表）。新增 `ShopUnlocks`（主世界 SavedData `mcpack_economy_unlocks`，存难度→成功撤离次数，落盘 `data/mcpack_economy_unlocks.dat`）+ `ShopUnlockPayload`(S2C)：登录读存档并同步；每次成功撤离（`RaidExtraction.finish` 反射调 `com.mcpack.economy.ShopUnlocks.onRaidExtracted(player, difficulty)`，只记难度 1/2）计数 +1、落盘、广播；刚好解锁新货时全员聊天提示 `shop_unlocked`。
③ 加货：难度 1 满 3 次 → 铁锭 105、铁镐/铁斧 321、铁铲 111、铁锄 216、铁头盔 525、铁胸甲 840、铁护腿 735、铁靴 420、灯笼 104；难度 2 满 3 次 → 钻石 882、钻镐/钻斧 2652、钻铲 888、钻锄 1770、钻剑 1767、钻头盔 4410、钻胸甲 7056、钻护腿 6174、钻靴 3528（价 = ceil(prices 回收价 × 1.5)；铁剑基础货单已有 213，没重复加）；`shop.json` 18 → 38 条。
④ `ShopBuyScreen` 支持滚轮滚动（38 条一屏放不下：`scrollRow` + 上下箭头；`mouseScrolled` 改 scrollRow）。
验证：economy md5 `2292101f3d5fe9601f5189895de6c13c`、dungeon-manager md5 `11d0e2b0397fba39eb032b533fab39b0` 已部署；用存档副本 `shop_test_world` 快速进世界实测：没有解锁文件 → `d1=0 d2=0 visible goods 18`（服务端）→ 客户端 synced 18；手工塞 `data/mcpack_economy_unlocks.dat` 写 d1=3 d2=3 → 服务端 `d1=3 d2=3 (visible goods 38)`、客户端 synced 38。测试副本已删，真存档未动。
代价/待验：① 未在游戏内走完整流程（撤离读条 → 计数 → 解锁提示 → 买新货）；② 计数口径 = 每次成功撤离 +1，同局两人都撤 = +2；③ 旧档没有这份 SavedData，默认 0 重新累计；④ dungeon-manager 调 economy 是反射，改名会静默失效（只打 warn）。



### D-108 装 YUNG 下界要塞优化 + 下界要塞做成终端可选副本
状态：`active`（2026-12-17 已装模组、改池子重编部署；存档副本实测 `/dungeon test nether_fortress` 全程走通，**没在里面手玩**）
理由/落地：
① 模组：从 Modrinth 下 `YungsBetterNetherFortresses-1.21.1-NeoForge-3.1.5.jar`（sha1 `4061ece2141475227646649046fc14c2da505922`）+ 依赖 `YungsApi-1.21.1-NeoForge-5.1.6.jar`（sha1 `e1c394779fb9e038e4f7a1b4558d0432607d263b`，mods.toml 要求 yungsapi ≥ 5.1.4），两个 jar 进实例 mods/。它的 `DisableVanillaFortressesMixin` 会把原版 `minecraft:fortress` 关掉，下界自然生成改成自己的 `betterfortresses:fortress`（structure_set 同 id，spacing 30/separation 20，高度 80–100，星系群系 `#minecraft:is_nether`）。
② 副本池：`pool.json` 加一条 `id: nether_fortress`，`structure: betterfortresses:fortress`，`kind: nether`，不限时（`durationTicks: -1`），`difficulty: 0`（跟灾变副本同一档），`borderMargin: 40`，`entryTime/holdTime: -1`；story 写了一段；撤离条件 = KILL `minecraft:wither_skeleton` ×5 + KILL `minecraft:blaze` ×5 + SUBMIT `minecraft:blaze_rod` ×3。
③ 选择列表：`RaidSpec.cataclysmPool()` 改名 `individualPool()`（过滤条件从「命名空间 == cataclysm」改成「命名空间 != dungeons_arise」），终端左栏在 4 个难度档 + 9 个灾变副本后面多一条「下界要塞」；lang 加 `gui.dungeonmanager.raid.nether_fortress` = 下界要塞 / Nether Fortress。
④ 左栏滚动：选项从 13 变 14，一屏只放得下 13 个（`VISIBLE_ROWS=(236-20-8)/16=13`），给左栏加了 `leftScroll`（鼠标在左栏上滚轮滚一格、按钮 `setY`/`visible` 换位；打开界面时选中项自动滚回可视区）。
验证：`dungeon-manager-1.0.0.jar` md5 `a062823917625ddc9e3948c11811ea8c` 已部署；存档副本 `fortress_test_world`（datapack tick 函数自动跑 `/dungeon test nether_fortress`）实测：pool 43 entries → preparation started for betterfortresses:fortress → locate 到 (-336,0,-432) bbox 222x132x235（547 格，827 ms）→ 摆位搭舱 875 ms → 传送进 `dungeonmanager:raid_1` → 报幕「下界要塞」；全程 0 新 ERROR（只有旧的 generatorgalore loot/tag/advancement 报错）。测试副本已删，真存档未动。
代价/待验：① 没在要塞里手玩：YUNG 要塞里宝箱/刷怪/结构完整度只是 locate 出 bbox，没走一遍；② 撤离条件（5 凋灵骷髅 + 5 烈焰人 + 3 烈焰棒）是我定的，要改说一声；③ `difficulty: 0` 跟灾变副本共用硬币档 0（掉落偏高）且不计入商店解锁的难度 1/2 计数；④ 装这两个模组后自然下界也不再是原版要塞了，旧存档里已生成的原版要塞区块不变。


### D-109 堡垒遗迹并入难度三 + 难度档顺延（4/5）+ 难度 3/4 商店解锁下界合金系货品
状态：`active`（2026-12-17 已改重编部署；存档副本实测堡垒遗迹 `/dungeon test piglin_bastion` 全程走通 + 商店解锁 d3=3 d4=3 读档/同步，**没在界面点难度档、没真撤离走完整流程**）
理由/落地：
① 池子（`pool.json`，44 条）：新增 `piglin_bastion` = `minecraft:bastion_remnant`，`kind: nether`，不限时，`difficulty: 3`，`borderMargin: 40`，story 一段，撤离条件 KILL `minecraft:piglin_brute` ×5 + KILL `minecraft:piglin` ×5 + SUBMIT `minecraft:gilded_blackstone` ×8；`nether_fortress` difficulty 0→3；原 WDA 难度 3 的 12 条 → 4，原难度 4 的 12 条 → 5。
② 难度档（`RaidTier`）：枚举加 `DIFFICULTY_5(5)`；`members()` 不再只看 `wdaPool()`，改成 `RaidSpec.POOL` 里 `difficulty == 本档` 的全部条目 → 难度 3 = {下界要塞, 猪灵堡垒}（进本随机抽一个），难度 4 = 原难度 3 的 12 个 WDA，难度 5 = 原难度 4 的 12 个 WDA；`RaidSpec.individualPool()` 改成 `difficulty <= 0`（只剩灾变 9 条逐个并列）。左栏 = 5 档 + 9 灾变 = 14 项，仍走 D-108 的左栏滚动。
③ 文案：`gui.dungeonmanager.dungeon.difficulty_*` 从「WDA 难度 N」改成「难度 N」（zh）/「Difficulty N」（en），补 difficulty_5；加 `gui.dungeonmanager.raid.piglin_bastion` = 猪灵堡垒 / Piglin Bastion。
④ 商店解锁扩到难度 3/4：`ShopUnlocks` 增 clears3/clears4（`MAX_DIFFICULTY=4`，`readCounts()` 统一读 1–4）；`ShopUnlockPayload` 加两个 VAR_INT（record 4 字段）；`RaidExtraction.notifyShopUnlock` 允许 difficulty 1–4（难度 5 不计数）。`shop.json` 38→51 条：难度 3 满 3 次 → ancient_debris 1140、netherite_scrap 1197、netherite_upgrade_smithing_template 1275；难度 4 满 3 次 → netherite_ingot 5688、pickaxe 10578、axe 10578、shovel 8637、hoe 9608、sword 9605、helmet 12512、chestplate 15422、leggings 14451、boots 11541（都 = ceil(prices 回收价 × 1.5)）。
验证：`economy` md5 `5134ea024845a94e45608d1fbc1a2a6d`、`dungeon-manager` md5 `3c2c843401fcf5578bf7c1125dc051f7` 已部署；存档副本 `bastion_test_world` 写死 `d3=3,d4=3`：服务端 `loaded d1=0 d2=0 d3=3 d4=3 (visible goods 31)`、客户端 synced 31（18 + 3 + 10）；datapack tick 自动 `/dungeon test piglin_bastion` → 建维度 99 ms → locate minecraft:bastion_remnant (32,0,240) bbox 67x56x50（242 格）→ 摆位搭舱 1127 ms → 报幕「猪灵堡垒」；0 新 ERROR（只有旧的 generatorgalore loot / tag / advancement 和 DH 联网超时）。测试副本已删，真存档未动。
代价/待验：① 界面左栏点「难度 3」随机抽要塞/堡垒没在 UI 里点过；② 堡垒遗迹没在里面手玩（箱子、猪灵刷怪未验）；③ 难度 3/4 撤离计满 3 次的提示链路没真撤离走过（只验了读档 + 可见货单 + 客户端同步）；④ 难度 5 不计入商店解锁；⑤ 撤离条件（5 蛮兵 + 5 猪灵 + 8 镶金黑石）是我定的，要改说一声。


### D-117 补装合并后缺的前置 mod（本机 37→47 jar）+ 修村庄袭击开 0.4 秒就结束
状态：`active`（2026-12-17 已装入本机实例并部署修好的 jar；存档副本实测村庄袭击走通，**没长期手玩/没打完一波袭击**）
理由/落地：
① 补装（CTOV/Epic Knights/Better Combat/Glyphcast 这些是远程会话装在他们实例的，本机没有）：CTOV 3.6.4、Epic Knights 10.17、Architectury 13.0.12、Better Combat 2.4.0、Cloth Config 15.0.166、player-animation-lib 2.0.4（以上 Modrinth 下，sha1 全核对）、Drawn Magic 1.1.0（CF 9483921）、Unified Mana 0.18.2（CF 9974510）——CF 两个从 CurseForge CDN 下，sha1 对过 facts；killpop 1.0.0、glyphcastmana 1.0.0 本地编（killpop/build.sh 的 NF/LIB 改成 `${NF:-…}` 可被环境变量覆盖；glyphcast-mana/libs 补了 mc 官方 jar + glyphcast/unifiedmana 两个被适配 jar）。实例 mods 37 → 47。
② 修 bug（实测发现）：`RaidAssault.start` 把玩家位置当袭击中心给 `createOrExtendRaid`，而撤离舱离村中心约 96 格、周围没床没工位 → 原版找不到可刷点立刻 `isOver`（日志 `assault started ... raid id 2` 后 0.4 s 就 `assault ... ended (raiders alive 0)`）。改成 `RaidPreparation` 摆完结构后 `RaidAssault.arm(raid.dimension(), new BlockPos(areaX, raid.getHeight(MOTION_BLOCKING_NO_LEAVES, areaX, areaZ), areaZ))`，`start` 用 CENTER（没有才回退玩家位置）；`forget/reset` 一起清。
验证：`dungeon-manager-1.0.0.jar` md5 `4c4580384d5c7bc48ea18d65d2883211` 已部署；存档副本自动 `/dungeon test village_plains`：locate `ctov:medium/village_plains` (48,0,80) bbox 176x44x146、摆位搭舱 276 ms、`quartermaster spawned at (37,-60,85) (9 offers for steel ingots)`、villager 穿 Epic Knights（#1..#20）、`assault started ... at BlockPos{40,-51,88} (raid id 2)` 且 35 s 后没再出现 ended、glyphcastmana `blocked the automatic Glyphcast spell tome gift`、killpop init；0 新 ERROR（只有旧的 loot/tag/模型 warn 和 DH 联网超时）。
代价/待验：① 没真打完一波袭击验 `RAID_ENDED` 放行撤离；② 袭击在玩家还在撤离舱时就开了（离村 96 格），得走进村打；③ 10 个新 jar 都是第三方（多数 ARR）原样装，没进 git（`*.jar` ignore）。

### D-118 停用绘制魔法层（Glyphcast + Unified Mana + glyphcastmana）：三个 jar 改 `.disabled`，先不启用
状态：`active`（2026-12-17 已改实例 mods/、启动到主菜单通过）
理由：用户 2026-12-17 定「禁用绘制魔法的能力先，不启用」。
改法：实例 `mods/` 三个 jar 改名加 `.disabled` —— `drawn-magic-1.21.1-neoforge.jar`（glyphcast）、`unifiedmana-1.21.1-neoforge-0.18.2.jar`、`glyphcastmana-1.0.0.jar`；生效 jar 45 → 42。**必须三个一起停**：glyphcastmana 的 neoforge.mods.toml 把 glyphcast、unifiedmana 声明为 required 依赖，留它一个会因缺依赖崩；反过来说，只停 glyphcastmana 的话 glyphcast 还照跑（无蓝条、登录送书法术书恢复、绘制免消耗）。
不动的东西：config 里 `glyphcast-common/client.toml`、`unifiedmana-common/client.toml`（`hide_when_full=true`）、`glyphcastmana-common/client.toml` 原样留着，重启用时把 jar 改回 `.jar` 即可沿用；`mcpack-dev/glyphcast-mana/` 源码留在仓库。
依赖核对：dungeon-manager / mcpack_economy / killpop 的 mods.toml 与源码不引用 glyphcast/unifiedmana；`pool.json` / `shop.json` 也没有 glyphcast 物品条目（法术书没有掉落/商店来源）。
验证：`tools/launch-instance.py` 起到主菜单（`Game took 52.159 s`、`Sound engine started`），日志 mod 列表无 Glyphcast / Unified Mana / Glyphcast Mana，无新 ERROR/FATAL/mixin 报错；进程已关。
代价：① D-109~D-115 的整套（施法/绘制扣蓝、自绘法力条、拦登录送书、Unified Mana 蓝条）停转；② 老存档里若有人手里有 `glyphcast:spell_tome` 会变缺失物品（之前登录送书已被拦，实际没人拿到过）；③ 以后想启用要把三个 jar 一起改回。

### D-119 难度 3 的两本下界副本（下界要塞 / 猪灵堡垒）改成限时 30 分钟
状态：`active`（2026-12-17 已改 `pool.json`、重编部署 jar，启动到主菜单加载通过 45 条，**未进游戏实测**）
理由：用户 2026-12-17 定「难度 3 的猪灵堡垒和下界要塞副本都限时半个小时」。D-108/D-109 入池时这两条照灾变口径写了 `durationTicks: -1`（不限时），跟难度 3 其余副本的限时口径不一致。
落地：`pool.json` 里 `nether_fortress` / `piglin_bastion` 的 `durationTicks` -1 → **36000**（30 分钟 = 1800 s × 20 tick，跟 `village_plains` / `small_blimp` 同值）；难度 / 撤离条件 / 其余字段不动。
顺带：实例 `mods/dungeon-manager-1.0.0.jar` 之前是旧构建（md5 `f9562043`，池子 43 条，缺 D-104~D-117 的改动），本次按仓库 HEAD 重编覆盖 —— `dungeon-manager-1.0.0.jar` 676,776 字节 md5 `1ecf362af18409549a216d350e02661e`（池子 45 条，含 RaidLevelData / 连结石 HUD 包 / RaidAssault 中心点修复）。启动到主菜单 45 s，日志 `loaded bundled raid pool (45 entries)`、0 ERROR / 0 FATAL，已关进程。
代价/待验：① 未进游戏实测（进难度 3 看 HUD 是不是 30 分钟倒计时、到点处死 + 销毁照旧走）；② 30 分钟是 36000 tick 不是 18000；③ 这次部署顺带把之前没进实例的 D-104~D-117 改动一起带进去了。

### D-120 LSP 璀璨饰品（lovely_sparkle_pieces）请出整合包
状态：`active`（2026-12-17 已移出实例，jar + config 存 `mcpack-dev/lsp-staging/`，未启动复验）
理由：用户 2026-12-17 说「lsp请出整合包，真乱」。它一口气给玩家塞 19 种槽（ring 4、boot 2、legendarycurios 6、五个套装槽、glasses / hipornament / information 等），还和灾变自己的 `rings` 撞出两套「戒指」槽并存的局面。
落地：`mods/lovely_sparkle_pieces-1.0.0.0.jar`（1,139,865 字节 md5 `0c438d82d5b99ecff40bc4294d1d2024`）和 `config/lovely_sparkle_pieces-common.toml` 挪到 `mcpack-dev/lsp-staging/`；实例生效 jar 49 → 48；逐个查过 jar 的 `neoforge.mods.toml`，没有别的 mod 依赖它。D-068（装它）等于作废。
代价（要接住）：① 玩家槽位回到只有灾变那 7 种：head 1 / necklace 1 / rings 2 / waist 1 / hands 2 / feet 1 / talisman 0 = 8 个可用位；② **`charm`（护符）和 `belt`（腰带）两个槽的唯一授予者是 LSP，现在槽没了 → `dungeonmanager:music_box`（走 charm）和 `soul_lantern`（走 belt）戴不上**（item tag 还在）；要救就二选一：给 dungeonmanager 补 `data/dungeonmanager/curios/entities/slots.json` 自己给玩家授 charm+belt（一个数据文件 + 重编 jar），或把这两件挪到现有槽/改成手持；③ 老存档里的 LSP 物品变缺失物品，玩家 NBT 的 `lsp_*` 键残留无害；`config/skyblockbuilder/data/{dimensions,features}.txt` 还留着 `lovely_sparkle_pieces:*` 缓存名（SkyblockBuilder 自己的列表，无影响）。

### D-121 dungeonmanager 自授 `belt` 腰带槽（补回 LSP 移走后缺的槽）
状态：`superseded`（→ 见 archives/D-121-belt槽.md；被 D-124 取代）
理由：用户 2026-12-17 「没有腰带槽位吗，可以补一个」。LSP 移出（D-120）后 `charm` / `belt` 两个槽随它一起没了，而 `dungeonmanager:soul_lantern`（引魂灯）挂在 `curios:belt`；灾变的 `waist` 槽中文也叫「腰带」但那是另一个槽，引魂灯挂不进去。
落地：新增 `mcpack-dev/dungeon-manager/src/main/resources/data/dungeonmanager/curios/entities/slots.json` = `{"entities": ["player"], "slots": ["belt"]}`（Curios 数据格式，给 player 授 belt）；槽定义仍用 `curios-neoforge-9.6.1` 自带的 `data/curios/curios/slots/belt.json`（order 180、`validators: ["curios:tag"]`、size 默认 1），dungeonmanager 里的 `data/curios/tags/item/belt.json`（`replace:false`）本来就有 `dungeonmanager:soul_lantern`。重编 `dungeon-manager-1.0.0.jar` 677,283 字节 md5 `fbede12d8cf290f6f286ad68c72ea236`（覆盖 D-119 的 `1ecf362a`）已拷入实例 `mods/`；`tools/launch-instance.py` 起到主菜单 76.889 s、curios 无数据解析报错（唯一 ERROR 是 DH 连 Modrinth 超时旧噪声），已关进程。
代价：① 只补了 `belt`（腰带）一个槽，`charm`（护符）没补 → `dungeonmanager:music_box` 仍无槽可戴（要补就在 slots.json 的 slots 里加 `"charm"`）；② 两个「腰带」并存：灾变 `waist`（1 位，belt_of_beginner 等用）和基础 `belt`（1 位，引魂灯用），中文同名但不通用；③ 要重启游戏才生效，老存档玩家的 Curios 栏会多 1 个腰带位。

### D-122 引魂灯演出升级：星飞 2 秒 + 尾迹粒子；方向指引从 3D 箭头贴片改成粒子星屑流
状态：`active`（2026-12-17 已实现、jar 已部署（md5 `0ea623ff`，与另一会话的村庄袭击改动同一个包）、**未进游戏实测**）
理由：用户 2026-12-17「星星飞行慢一点，特效要对得起价格，允许使用一点粒子特效」「指向队友的箭头太丑了，纯贴图，改成指向墓碑的粒子特效，注意性能优化」。
落地（`dungeon-manager`）：
- `RaidDown.SOUL_FLIGHT_TICKS` 12 → **40**（0.6 秒 → 2 秒，到点才救起）。
- `ClientSoulFlight`：起手放 5 颗 END_ROD 碎光；飞行途中每 2 客户端 tick 在星当前位置放 1 颗 END_ROD（带随机横漂，20 tick/秒 → 2 秒共约 20 颗，1/3 概率再补 1 颗 ELECTRIC_SPARK）；落地爆改成内外两圈 END_ROD（12 + 8）+ 6 颗 ELECTRIC_SPARK + 1 颗 FLASH；`minecraft.isPaused()` 时不放。
- `SoulFlightRenderer`：星本体加大（金 0.30→0.34、白 0.13→0.15），后加两层更小更淡的淡影（t−0.03 / t−0.06，α 0.28）当尾迹（每帧多 4 个 quad）。
- 删 `client/RaidGraveArrowRenderer.java`（原相机视平面前 2.6 格的金色 quad 箭头）；新增 `client/RaidGraveGuide.java`：在 `ClientTickEvent.Post` 里每 4 tick（5 颗/秒）从身前（眼睛 + 视线×0.8 + 下 0.2）朝墓碑方向 spawn 一颗 END_ROD，初速 = clamp(距离/10.5, 0.06, 0.70) 格/tick（END_ROD 摩擦 0.91 → 总行程约 11 倍初速，大致停在墓碑附近），离墓碑 <2 格不放；不建渲染层、不每帧算、不发包，同时最多约 20 颗在飞；`ClientRaidGrave.current()` 过期（2.5 秒没同步）就自动停。
- 文案：zh「手持时前方星屑飘向墓碑」/ en「sparks drift toward their grave while held」；注释里的「箭头」全部改「星屑指引」。
验证：全工程编译通过（与另一会话并发构建时一并编入我的改动）；实例 `dungeon-manager-1.0.0.jar` md5 `0ea623ffb9bfd5789419e974078428c7` 已含新 class（RaidGraveGuide / ClientSoulFlight / SoulFlightRenderer），javap 确认 `SOUL_FLIGHT_TICKS = 40`、`RaidGraveGuide` 调 `ClientLevel.addParticle(ParticleTypes.END_ROD …)`；旧 `RaidGraveArrowRenderer` class 已不在 jar 里。
代价/待验：① **全部未进游戏看**（尾迹亮度/密度、星屑流的观感与速度、方向感）；② 寿命 60–72 tick、摩擦 0.91、每 tick 速度 ×0.91 是 javap 查的字节码值——飞太远/太慢就调 `REACH_DISTANCE` / `MAX_SPEED`；③ 粒子是各客户端本地放，队友看不见你看到的星屑指引；④ 并发：另一会话同时在改 RaidAssault/RaidKnight/RaidPreparation，本次构建目录和 jar 与它共用；⑤ 「被复活的玩家要不要起身动画」未做（回答：可以走已装的 player-animation-lib，Better Combat 的前置：写关键帧动画 JSON + dungeon-manager 加它做编译依赖 + 一个 S2C 包让周围客户端播放；不引它就没有原版姿势可用）。

### D-123 世界主线「我的空岛通万界」：副本串成故事线、战力线要保持完整
状态：`active`（2026-12-17 用户提方向；章节表 / 战力档表未定）
理由：用户 2026-12-17「我的整合包世界观是『我的空岛通万界』，一系列副本讲述一个完整的故事也不错，顺便保证战力线完整」。空岛 = 基地，每个副本维度 = 一界，副本不只是刷子而是章节；故事直接写进 `pool.json` 的 `story` 字段（D-100 已落地、终端右栏显），不用新做 UI。
含义：① 后续新增 mod 候选（如 Eternal Starlight，见 facts）按「能撑起一个章节」筛，比「单副本能抠多少箱子」权重更高；② 要补一张战力线表（章节 → 入口装备档 → boss 破防要求 → 本章产出 → 下一章门槛），目前 `numeric-design.md` 记为缺；③ 故事可以借 mod 自带进度链/图鉴（Eternal Starlight 的 Gatekeeper → Orb of Prophecy → 维度 → Golem Forge / cursed_garden 是一条现成章节链）。
代价/待验：WDA 31 条目前 `story` 留空，补故事是纯文本活；新 mod 的装备线要进 `prices.json` / `shop.json` 才算接上经济；「诸天万界」口径要解释空岛为何能直接开异界门（设定一句话，暂无文本）。

### D-124 Curios 槽位统一由 dungeonmanager 授予：沿用灾变槽 id，8 种 10 位
状态：`active`（2026-12-17 已改 dungeon-manager 数据 + 重编部署 jar，用存档副本进世界实测通过）
理由：用户 2026-12-17 「怎么腰带还不一样，统一度量衡吧，可以咱们manager规定槽位，灾变饰品装进来吗」——灾变 `waist`/`rings` 与基础 `belt`/`ring` 两套「腰带」「戒指」并存。查灾变字节码：`CuriosItem.getAttributeModifiers` 只在 `slotContext.identifier()` 等于 `attributeSlot` 时才应用属性，`ModItems` 注册时写死了 `"waist"/"rings"/"talisman"/"hands"/"feet"/"head"/"necklace"` → 灾变饰品不能换槽 id，统一只能统一到灾变的 id 上。
落地（全在 `mcpack-dev/dungeon-manager/src/main/resources/`）：
- `data/dungeonmanager/curios/entities/slots.json` → `{"replace": true, "entities": ["player"], "slots": ["head","necklace","rings","waist","hands","feet","charm","talisman"]}`。Curios `CuriosEntityManager` 里 `replace: true` 会一次性顶掉该实体之前累加的槽位（D-121 的 belt 授权作废），玩家槽位只由 dungeonmanager 这一份决定；沿用灾变 id 所以即使文件顺序反过来（灾变 `putAll` 补同一批 id）结果也一样。
- 槽定义 8 个文件 `data/dungeonmanager/curios/slots/<id>.json`（与 `curios`/灾变同 id 定义按 id 合并，size 取大、validators 并集）：head 1(40) / necklace 1(60) / rings 2(110) / hands 2(140) / waist 1(170) / talisman **1**(180，灾变原 size 0，`unbreakable_skull` 现在能戴) / feet 1(190) / charm 1(200)；全部 `validators: ["curios:tag"]`。
- 物品 tag：删 `data/curios/tags/item/belt.json`；新增 `data/curios/tags/item/waist.json`（`soul_lantern`，与灾变 waist tag 两条 belt 合并）；`charm.json` 仍 `music_box`；灾变 head/necklace/hands/feet/rings/talisman tag 不动。
- 结果：8 种槽 / 10 个可用位：head 1、necklace 1、rings 2、hands 2、waist 1、talisman 1、feet 1、charm 1；八音盒（charm）与引魂灯（waist）都能戴，灾变 11 件饰品槽 id 没变、属性照常。
验证（实测）：重编 `dungeon-manager-1.0.0.jar` 687,956 字节 md5 `0ea623ffb9bfd5789419e974078428c7` 已部署（与另一会话 D-122 的改动同一个包）；复制 `saves/新的世界` → `curios-test`，`MC_GAME_EXTRA="--quickPlaySingleplayer curios-test"` 进世界等自动存盘（`Saving chunks …`）后读副本 `playerdata/00000000-…-000000000000.dat` 的 `curios:inventory`：恰好 8 个 handler / 10 位 = 上表；日志 `Loaded 14 curio slots` / `Loaded 1 curio entities`、无解析错（14 = 基础 10 + 灾变 feet/rings/talisman/waist，我们的定义并到同名 id）。副本已删，原存档没动。
代价/待验：① `talisman` 0→1 顺带解禁 `unbreakable_skull`（要按原样禁就改回 0）；② 以后加新饰品 mod 要往 dungeonmanager 的 slots 列表里加它的槽 id（或把 `replace` 拿掉让它自己授）；③ 没逐件进游戏摸佩戴/属性，只验了槽位落档；④ 别的旧存档里若已戴着 `belt`/`ring`/LSP 槽的饰品，换包后那些槽消失——本存档查过是空的。

### D-125 原版灯笼 / 灵魂灯笼进腰带槽（waist），移动光源靠 Wick 佩戴饰品发光
状态：`active`（2026-12-17 已改 tag + 重编部署 jar，进世界加载通过，**未佩戴实测**）
理由：用户 2026-12-17「灯笼和灵魂灯笼做成腰带，支持移动光源」。
落地：`mcpack-dev/dungeon-manager/src/main/resources/data/curios/tags/item/waist.json` 加 `minecraft:lantern`、`minecraft:soul_lantern`（与 `dungeonmanager:soul_lantern` 并列、`replace:false`，与灾变 waist tag 两条 belt 合并）→ 走 D-124 的 waist 槽（size 1、validators `curios:tag`）就能把两盏原版灯笼别在腰带上。
动态光不动代码：Wick 1.1.2 的 `EntityLights.level` 在 `heldItems` 开时经反射 `Accessories.forEach` 扫玩家佩戴的 Curios（启动日志 `Curios found: worn curios give light`），`ItemLights.builtIn` 对 BlockItem 取方块默认状态光照（`BlockStateBase.lightEmission` 缓存值）→ 灯笼 15、灵魂灯笼 10；`config/wick.json` 默认 `heldItems/others = true`，不用改。要自定义亮度/进水熄灭可写数据包 `data/<ns>/dynamiclights/item/*.json` 规则。
验证：重编 `dungeon-manager-1.0.0.jar` 689,373 字节 md5 `80d731cd0344ede9818b4eddf98e0cc8` 已部署；副本存档 `curios-test` quickplay 进世界，日志 `Loaded 14 curio slots` / `Loaded 1 curio entities`、无新解析错。未把灯笼实际放进腰带看光效。
代价/待验：① 灯笼占掉腰带唯一一个位（与引魂灯、灾变腰带三选一），且别在腰上就不能当方块摆；② 老存档残留 LSP 的自定义维度 `lovely_sparkle_pieces:the_wildfireland` 进世界时有一条 decode ERROR（不挡进世界，要清得改 level.dat）；③ 灯笼不在 Wick `isFlame` 名单里 → 泡水不会灭；④ 佩戴与光效未实测。

---

### D-126 被救起前的「粒子汇成人形」：星落地后 1 秒里人还是观战（没实体、不拉仇恨），汇完才救起
状态：`active`（2026-12-17 已实现、jar 已部署（md5 `b5afa394`）、启动到主菜单通过，**未进游戏实测**）
理由：用户 2026-12-17 定「粒子汇成人形吧，不能变身动画被怪兽打啊，没复活完呢仇恨拉来了」——否掉「星落地先把人放下来、再播身体展开动画」（那一秒人是生存、有实体，会挨打也会被怪盯上），改用粒子演化：粒子（人形）汇完那一刻人才真的存在。
落地（`dungeon-manager`）：
- `RaidDown`：`EMERGE_TICKS = 20`（1 秒）；新增 `PendingEmerge` + `EMERGES` 表。2b 里星飞到墓碑后不再直接 `revive()`：给该维度所有玩家发 `RaidEmergePayload(d.pos.x, d.pos.y, d.pos.z, 20)`、挂 `PendingEmerge`；新 2c 里倒计时到 0 才 `revive()`（切回生存、传到落点、满血、移墓碑）。这 1 秒里目标一直是观战 = 隐身、无碰撞、不掉血、不被怪选中；`tick` 早退条件加上 `EMERGES.isEmpty()`。
- 新包 `net/RaidEmergePayload`（double x/y/z = 新身体落点、VAR_INT ticks），`DungeonManager.registerPayloads` 注册 `raid_emerge` → `client/ClientEmerge.accept`。
- 新 `client/ClientEmerge`：32 点人形骨架（腿 8 / 胯 2 / 躯干 4 / 肩 4 / 臂 8 / 头 6，相对脚底，从下往上排），`ClientTickEvent.Post` 里按时间表（5%→65% 时长）逐点 `END_ROD` 到位；每 150ms 一颗 `ELECTRIC_SPARK` 从人形四周 0.6–0.95 格朝中心飘（最多 7 颗）；满 1 秒胸口 `FLASH` + 脚边 10 颗 END_ROD 一圈 + 5 颗 ELECTRIC_SPARK 上飘。纯客户端 `level.addParticle`，不建渲染层、不每帧算，一次合计约 55 颗；暂停/没世界/离开就清。
- 没引 player-animation-lib；`SOUL_FLIGHT_TICKS`（40）和读条救（5 秒，读完直接 `revive`）没动。
验证：`build.sh` exit=0；`dungeon-manager-1.0.0.jar` 696,968 字节 md5 `b5afa39479c45802543267435b679fee` 已拷入实例 `mods/`；`tools/launch-instance.py` 起到主菜单（Game took 69.05 s、Sound engine started、dungeonmanager init / pool 45 / coin 5 / epic gear 12，无 ERROR/FATAL、无 payload 注册报错），进程已杀；jar 内含 `ClientEmerge(.$Emerge)`、`RaidEmergePayload`、`RaidDown$PendingEmerge`，无 0 字节 class。
代价/待验：① **全未进游戏看**（32 颗 END_ROD 读不读得成人形、点大小密度、光环闪、跟星落地的衔接）；② 这 1 秒里被救的人观战镜头没锁，最后才被拉回身体位置（相机瞬移），没做过渡；③ 旁人看到的是一团金光，没有名字标签；④ 读条救没走这套，仍读完直接起；⑤ 总等待 = 星飞 2 秒 + 汇人形 1 秒 = 3 秒，嫌久调 `EMERGE_TICKS` / `SOUL_FLIGHT_TICKS`；⑥ 本 jar 是在另一会话 22:12:26 改 lang 之前编的，它下次重编会再覆盖一版。

---

### D-127 村庄袭击副本改流程：进本先骑士交代一句 → 倒计时 10 分钟 → 袭击才开打；修「进去就已完成」根因
状态：`active`（2026-12-17 已实现、jar 已部署、存档副本实测走通：进本→骑士→对话窗打开→15 秒(调试值)后袭击开打→骑士走开→掠夺者刷出；**正式 10 分钟值 / 打完结终局 / HUD 与对话窗画面未目测**）
理由：用户 2026-12-17 两条——①「袭击副本进入后袭击立即消失的 bug 还在，进去之后就提示已完成可以撤离」；②「进去之后先有骑士和玩家交流『你终于来了，快点，袭击快要到了，我们腾不出人手，这个村庄交给你了』，然后骑士离开，倒计时十分钟后袭击开始」；并补「骑士的交流允许使用成品 mod，后续也可能有剧情对话」；**盔甲架方案被用户当场否掉**。
根因（javap 反查 1.21.1 `Raid.tick` / `findRandomSpawnPos`）：原版 Raid 建好后 `raidCooldownTicks=300`，第一次刷波次要在中心外 64/32 格环带找满足「3×3 区块已加载 + entity-ticking + 可站人」的点，4 次外圈尝试都失败就当场 `stop()`；旧 `RaidAssault.tick` 把 `isStopped()` 一律当「袭击结束」写 ENDED → HUD 立刻「袭击结束 1/1」可撤离。
落地（`dungeon-manager`）：
- `RaidAssault`：进本不再立刻 `createOrExtendRaid`；`arm(key, center, now)` 记 `ASSAULT_AT = now + assaultDelayTicks()`（默认 `ASSAULT_DELAY_TICKS=12000` 10 分钟；调试 `-Ddungeonmanager.assaultDelayTicks=N`），每秒体检 `tick(level, now)` 到点才 `start`。新 `WAVES` 区分「没起来」和「打完了」：`isStarted()/groupsSpawned()>0` 才记 WAVES；没刷出过波次就 `isStopped()` / 从 raidMap 消失 / `createOrExtendRaid` 返回 null → `retry()`（清 STARTED，`RETRY_TICKS=100` 5 秒后再试，日志 `assault in … did not start (…), retrying in 5s`），**不置 ENDED**；WAVES 之后 `isOver()||isStopped()` 才 `end()` 置 ENDED。新增 `hasStarted` / `secondsUntil`。
- `RaidTimeoutHandler`：`RaidAssault.tick(level, now)`；`onServerTick` 每 tick 调 `RaidKnight.tick(server)`；`showCountdown(…, now)` 里 RAID_ENDED 条件未满足且袭击未开始 → HUD 那行显示 `gui.dungeonmanager.assault_countdown`「袭击将至 MM:SS」（到 0 后「袭击将至」），开了才显示「袭击结束 0/1」。
- 新 `dimension/RaidKnight.java`：骑士 = 成品对话 mod **Aviel's Dialogue Mischiefs 0.10.0** 的 `adm:dialogue_npc`（modid `adm`，Modrinth `aviel-dialogue-mischiefs`，Apache-2.0，1.21.1 NeoForge，要求 neoforge ≥21.1.228，无依赖，569,054 字节 sha1 `caf0492ce79052c7c27971c4dcb701b4ecb9684c`；`mcpack-dev/dialogue-staging/adm-0.10.0.jar` 已拷入实例 `mods/adm-0.10.0.jar`）——人形 Player 模型、带 HumanoidArmorLayer / ItemInHandLayer（会渲染护甲和手持物）。`RaidPreparation.enter` 的袭击分支里 `RaidKnight.spawn(raid, players.get(0))`：在**玩家自己那块区块**里的空位（`findSpotNear` 先取同 chunk 的 2–3.2 格候选，再退别的 chunk；撤离舱有顶棚，y 用玩家脚底高度当参照不用 heightmap）放 NPC，名字「骑士」（`entity.dungeonmanager.knight`），穿 Epic Knights 全套（`greathelm / knight_chestplate / knight_leggings / knight_boots / steel_bastardsword`，缺件跳过），`setInvulnerable(true)` + `setPersistenceRequired()` + 反射 `setDialogueFile("dungeonmanager:knight")` / `setDialogueInvulnerable(true)` / `setLookDistance(16)`；`level.getChunk` + `setChunkForced` 顶 100 tick 再放开。
- 台词走它的对话窗：反射 `AdmDialogueApi.registerDialogue("dungeonmanager:knight", json)`（JSON `{title,speaker,start,nodes{intro{text[],choices[{text:"交给我吧",close:true}]}}}`）+ `openDialogue(player, npc, "dungeonmanager:knight")`；每 tick 轮询 `DialogueSessionManager.isTalkingTo(player, speakerUuid)` 等对话关掉（600 tick 超时兜底）→ 反射 `NpcMovement.walkTo(BlockPos, MoveSpeed.WALK)` 让 NPC 自己走开 16 格留在村里（以后剧情对话直接右键他，他身上就带这份 dialogue）；`admNpc=false`（没装 adm）退回普通村民 + 聊天栏 `message.dungeonmanager.knight`，手动挪 40 tick 后 POOF 收掉。交出去后不再被我们盯（`ACTIVE.remove`），区块强制加载先 `setChunkForced(...,false)`。
- **关键坑（实测踩到）**：`level.addFreshEntity` 在运行时副本维度里把实体加进还没加载 / 没 entity-ticking 的区块（玩家隔壁 chunk），下一 tick 就被 `UNLOADED_TO_CHUNK` 收走（副本维度不落盘 → 不会回来）——表现就是骑士刷出来 1 tick 后没了、`level.getEntity(uuid)` 立刻 null、对话永远打不开。修法：位置限定在玩家自己已加载的那块区块 + `getChunk(chunkX, chunkZ)` + `setChunkForced` 100 tick；实体引用直接攥手里不再按 UUID 查。
- lang（zh/en 各 4 条）：`entity.dungeonmanager.knight`、`message.dungeonmanager.knight`、`gui.dungeonmanager.assault_countdown`、`gui.dungeonmanager.assault_imminent`。
验证（实测，证据 `dungeon-manager/evidence/2026-12-17-knight-assault-flow.txt`）：`dungeon-manager-1.0.0.jar` md5 `d7c5740866e8bd86d147d4a509def75e` 已部署（与另一会话共用同一 jar）；存档副本 `knight_test`（`新的世界` 副件 + datapack `knighttest`：tick 200 时 `execute as @a at @s run dungeon test village_plains`）+ 启动参数 `-Ddungeonmanager.assaultDelayTicks=300`：`preparation started` → `knight spawned at (213,-52,224) (admNpc=true, added=true, removed=false, lookup=true)` → 1 秒后 `knight opened dialogue for 1 player(s)`（adm 对话会话打开）→ 进本约 47 秒（含卡顿，300 tick=15 s 到点）`assault started in raid_1 at (142,-58,228) (raid id 2)` → 30 秒对话超时后 `knight walking away to 229,-60,224`（adm walkTo 成功）→ `epic gear: minecraft:pillager equipped (#20/#30)`（袭击在刷波次、没被结束）。更早一次（修 chunk 前）也验证了延迟生效：进本 15 s 后才 `assault started`，之后 3 分钟没 `ended`。测试副本已删，原存档未动。
代价/待验：① 10 分钟等待**含在 30 分钟限时里**（`village_plains` durationTicks 36000，`RaidClock` 进本即起算）→ 袭击开打后只剩 20 分钟；想给足 30 分钟打就把 `pool.json` 那条改 48000（数据包，`/reload` 生效）；② 正式 10 分钟延迟没等满测（用的 300 tick 调试值），`-Ddungeonmanager.assaultDelayTicks` 留作调试口；③ 对话窗**画面**、ESC 关窗、双人时一人关窗另一人（`admAnyoneTalking` 要全员关完才走）没目测，只验了会话开启；④ 骑士模型/皮肤/铠甲渲染观感没截图看（adm 默认皮肤，穿 Epic Knights 钢甲）；⑤ adm 很新（0.10.0 发 2026-12-03、该版下载 54），双端 required；⑥ 袭击打完结 → ENDED → 放行撤离、以及 wave 没起来 retry 的路径没真跑完；⑦ 骑士走开后留在村里当 NPC（不删），要收掉再改；⑧ 另一会话同时在改同仓（D-122~D-126），jar 共用，测试留意别互相覆盖。

### D-128 世界规则之钥 / 能力核心槽起步：法力条拆成独立 mod `mcpackmanabar`；法术书配方拦截（RecipeManager mixin）
状态：`active`（2026-12-17 已实现；门的部分已被 D-129 改成 dungeon-manager 统一管理）
理由：用户 2026-12-17 四条——「再做一个附属，法力条当独立、其他人可以复用」「拦截自带配方（能不能删配方让 EMI 也搜不到）」「法术书加世界规则之钥标签、manager 开一个能力核心饰品槽，仅装备这本书才解锁能力」。
落地：
- **新 mod `mcpackmanabar`**（`mcpack-dev/mana-bar/`，modId `mcpackmanabar` 1.0.0，纯客户端，只依赖 `unifiedmana`）：D-115 的法力条搬过来（`ClientManaHud` 92×4 条 + 0.75 倍「当前/上限」+ 满 3 秒隐藏；client mixin `ManaHudLayerMixin` 在 `replace_unified_bar=true` 时 cancel `ManaHudLayer.render`；`config/mcpackmanabar-client.toml` 字段同旧）。读 `ClientManaData`、不认识 glyphcast → 任何接 Unified Mana 的附属共用。jar 7,714 字节 md5 `993ce24748fb8d50e0b9203e050aab7c`。
- **glyphcastmana**：删掉自带 HUD 三件；加 `RecipeManagerMixin`（`RecipeManager.apply(Map, ResourceManager, ProfilerFiller)` HEAD `map.remove(glyphcast:spell_tome)` → 不建 RecipeHolder、不同步客户端、`/reload` 回不来）+ `data/c/tags/item/hidden_from_recipe_viewers.json`（EMI 认的隐藏标签）；日志 `removed Glyphcast's own glyphcast:spell_tome recipe (tome is raid-only)`。mods.toml 依赖改成 dungeonmanager（不再直接依赖 curios）。
- **dungeon-manager 开槽**：`ability_core` 槽（size 1 / order 210 / icon `curios:slot/empty_curio_slot` / `curios:tag`），entities slots 加进第 9 个槽（共 11 位）；`data/curios/tags/item/ability_core.json` → `#dungeonmanager:world_rule_key`；`data/dungeonmanager/tags/item/world_rule_key.json` = `glyphcast:spell_tome`；lang `curios.identifier.ability_core`（能力核心 / Ability Core）、`gui.dungeonmanager.ability_locked`。
验证（实测）：四件 jar 临时启用进存档副本：`Loaded 15 curio slots`（14→15）、`removed Glyphcast's own glyphcast:spell_tome recipe` 在 `Loaded 2393 recipes` 前、玩家存档 `curios` 含 9 个 handler（含 ability_core）。测试存档已删，四件改回 `.disabled`。

### D-129 世界规则之钥系统化：能力门收进 dungeon-manager（`worldrule` 包），附属只问一句布尔 + 客户端输入门
状态：`active`（2026-12-17 已实现并实测：`curios replace` 把法术书塞进槽 → 激活能力同步到 `glyphcast`；四件套仍 `.disabled`）
理由：用户 2026-12-17 指出 D-128 的第一版写法不对——「门写死在 glyphcastmana、文案还点名法术书很诡异；不同力量体系各用各的钥匙（以后装铁魔法力量钥匙也用它那套键），本来想借这个解决按键冲突」。→ 槽 + 钥匙表 + 同步归 dungeon-manager 一家，附属只问「我的能力现在激活没有」；没激活的能力连客户端输入都吞掉，键就不打架了。
落地：
- **dungeon-manager `worldrule` 包**（新）：
  - `WorldRuleKeys`：数据包表 `data/dungeonmanager/world_rule_keys.json`（`{"<能力id>": ["<钥匙物品id>", ...]}`，现在 `{"glyphcast":["glyphcast:spell_tome"]}`；`/reload` 生效、数据包可覆盖、解析失败保留上份），归一成 `Map<Item,String>` 不可变快照，`abilityOf(stack)` 一次 HashMap get（O(1)）。注意**不能**在 mod 构造器读（item 注册表还没 freeze，拿到全是 AIR）→ 放服务端资源重载 + `onServerStarted`。
  - `AbilityCore`：`activeAbility(player)` 读 Curios `ability_core` 槽 0 号栈 → `WorldRuleKeys.abilityOf`；`isActive(player, abilityId)` 给附属；`tick(server)` 每 10 tick 扫在线玩家（每玩家一次槽读 + 字符串比较），激活能力变了 / 首次见到该连接（记 entityId，重登会重发）才发 `AbilityCorePayload`（`net/AbilityCorePayload`，STRING_UTF8）；登出清理。
  - `client/ClientAbilityCore`：收包存 `volatile String active`，`isActive(id)`；payload 在 `DungeonManager.registerPayloads` 注册。
- **glyphcastmana**：删 `WorldRuleGate` 与那条点名法术书的文案；`ManaBridge.gateAllows` 改成 `AbilityCore.isActive(player, "glyphcast")`（`ABILITY_ID` 常量，对应表里 key），不过门 cancel + 通用文案 `gui.dungeonmanager.ability_locked`（「没有装备世界规则之钥 · 能力未解锁」）；`chargeStroke` 不过门也不扣蓝。**客户端输入门**：`DrawingGateMixin`（client mixin，打 `DrawingController.onClientTickEnd` HEAD）在 `ClientAbilityCore` 未激活 glyphcast 时整 tick 吞掉：清掉 queued 的 draw/cast/detach/spellbook 点击、正在画的调 `ClientDrawingGuard.cancelGlyphcastDrawing()`（反射 `DrawingController.cancel()`）再 `ci.cancel()`。V / 左键 / K 全不响应，也不进绘制态。
- 编译：glyphcastmana 依赖改为 dungeonmanager（`libs/dungeonmanager-1.0.0.jar`，compileOnly 式运行依赖），不再直接依赖 curios。
- 验证（实测）：`dungeon-manager-1.0.0.jar` md5 `80b489b7a685ed9b37169d98e87cf0b9`（708,844 字节，含本次 worldrule + 另一会话的改动）已部署，`glyphcastmana-1.0.0.jar` 22,423 字节 md5 `4d0aac4cac2fd1bbe92abda3326645ec`（`.disabled`）。存档副本 `acgate-test`（`新的世界` 副件 + datapack `acgtest`：load → `schedule function acgtest:step1 8s` → `curios replace ability_core 0 @p with glyphcast:spell_tome 1`）quickplay：`world rule keys loaded from pack 'mod/dungeonmanager': {glyphcast:spell_tome=glyphcast} (1 key items)` → 登录 `ability core synced for TestPlayer -> ''` → 8 s 后 `-> 'glyphcast'`（证明：槽 validator 的嵌套 tag 放行法术书进入 ability_core 槽、表映射正确、payload 发出）；无 ERROR / 无 mixin 报错。测试存档已删，四件改回 `.disabled`。
代价/待验：① 客户端输入门没在画面上目测（进游戏戴/摘书看 V 是否被吞、和别的 mod 同键时是否只剩一个响应）；② 同步延迟最多 0.5 秒（10 tick 扫一次）——换钥匙到客户端门生效有 ≤0.5 s 窗口，施法侧服务端每发即时查不受影响；③ `world_rule_keys.json` 是能力 id 唯一来源，加世界要在 dungeon-manager 表里加条目（数据包可加，不用重编）；④ `ability_core` 图标还是借 `curios:slot/empty_curio_slot`；⑤ recall 跨维度漏洞还没堵；⑥ 四件套仍 `.disabled`（D-118），要启用把 `drawn-magic` / `unifiedmana` / `glyphcastmana` / `mcpackmanabar` 四个一起改回 `.jar`。

### D-130 绘制魔法层也要一个世界观说法，副本同样接进世界观
状态：`active`（2026-12-17 用户提方向；文本/载体未定）
理由：用户 2026-12-17：「绘制魔法需要一个世界观，副本」。四件套停用（D-118）后，要重新启用绘制魔法先在设定上说得通它为什么存在、谁能用、法术书从哪来；副本本身也不只是刷子，得挂进世界观（现有骨架是 D-123 的空岛通万界）。
方向（我提的，待用户定）：不另写一份设定文档——「空岛通万界」里每条界有自己的规则，D-128/D-129 落地的能力核心/世界规则之钥（`worldrule_keys.json`）就是设定本体：在这一界能用的法术，来自这一界给的钥匙；以后加新能力体系（如铁魔法）就在世界观里给它一个来源界。
代价/待验：① 法术书 `glyphcast:spell_tome` 的获取途径未定（D-119 配方拦截 + 物品列表隐藏后只能靠给），要先定它落在哪个界的产出里；② 章节表 + 战力线表（D-123）仍缺，世界观要落成「界 → 章节 → 产出 → 钥匙/能力」的清单才算落地；③ 世界观文本放哪（终端简介 / 别的载体）未定。

### D-132 绘制魔法界的副本不借铁魔法：它自带整套施法体系，会让绘制魔法变配角
状态：`active`（2026-12-18 用户否决）
理由：用户 2026-12-18：「铁魔法人家自己有体系，施法途径道具体系，你看人家鸟你不」——铁魔法 3.16.4 自带 100+ 法术、法术书 / 卷轴 / 奥术精华 / 学派与进度链，它的结构（幽窟 / 城堡 / 焰术师塔…）里掉的和挣的全是那一套；拿它当绘制魔法界的主素材，玩家在这界学的是铁魔法，绘制魔法只是多出来一个按键。前一天的方案（该次会话里提的「铁魔法 7 主世界结构 + 2 下界结构」）作废。
口径：绘制魔法界的副本只借**没有自有法术体系**的结构包 / boss 包（纯 worldgen 结构、boss 本体不带施法系统），这一界唯一的魔法体系就是绘制魔法 + 世界规则之钥（D-128/D-129）。
已拆包入围（2026-12-18）：Runeweaver - More Magic（`runeweaver`，ARR，113,244 B，无依赖，14 个 size 1 符文小遗址，eat 原版主世界群系，全 14 个 structure_set；组里发现它改 `minecraft` 命名空间加了 5 个自定义物品模型 rwclaw/rwdash/rwdisp/rwfly/rwgun，要再看有没有自带能力）、Relics: Arcane Abilities（`arcane-abilities`，ARR，567,138 B，无依赖，2 个地牢 `dungeon_echo:maze_manicore` / `dungeon_echo:snow_structure`，原版主世界群系，项目页另有 Relics 遗物 + 技能书系统）、Hexalia（MIT，1 个草药师小屋，太小）。
只有 Modrinth 口径、未拆包：Philips Ruins（ARR，9,147,613 dl，1,365,582 B）、Forest Ruins（ARR，40,487 dl，32,794 B）、Epic Structures: Witch Huts（ARR，266,833 dl，2,200,720 B，无依赖）/ Jungle Temples（ARR，62,743 dl，4,221,257 B）、Structory + Structory Towers（Stardust Labs License，9.8M / 10.4M dl）、YUNG's 系列（LGPL-3.0，需 YUNG's API）、Grim Kingdoms: Lost Structures（ARR，273,412 dl，9.5MB，2.0.5+mod 2026-12-14）、Battle Towers（GPL-2.0-or-later，861,197 dl）、Hopo Better Underwater Ruins（LGPL-3.0-or-later，2.8M dl）、Towns and Towers（CC-BY-NC-SA，19.4M dl——按 D-028 涉收费不能用）。
同口径排除：Even More Magic（自带 90 法杖 / 260 饰品体系）、Wizards (RPG Series) + LNE Wizards（拖 Spell Engine 整套）、Iron's Spells 全系（本次否决）。
代价/待验：① 纯结构包大多不带 boss，boss 要另找「只出怪不施法」的 boss 包（BOMD / Fiw Bosses / Mowzie's Mobs / Bosses'Rise 一类）或自己配；② Runeweaver 与 Ancient Remnants: Monoliths 这类描述里带「rune / power」的还要拆一遍确认没有自带能力体系；③ ARR 只能原样装，结构里的箱子表改不了（想控掉落得另挂 loot modifier 或让它们只出普通杂物）；④ 没进游戏实测。

### D-133 绘制魔法界的副本可以跨 mod 拼装（结构包 + boss 包），前提是合理
状态：`active`（2026-12-18 用户口径「可以组装，只要合理」）
口径：不再要求一个 mod 包办一个界——结构从没有自有法术体系的纯结构包挑、boss 从「只出怪不施法」的 boss 包挑、钥匙和掉落由我们自己的数据配，绘制魔法是这一界唯一的魔法体系（承接 D-132）。拼装后每局仍守 D-003/D-030/D-032 的「一维一结构白名单 + 尺寸以 bbox 为准 + 自适应边界」。
已拆包核过的结构包（2026-12-18，全部只吃原版主世界群系、无自有群系/维度）：
- Philips Ruins（`philips-ruins`，ARR，1.21.1-2.0，1,365,582 B，9,147,613 dl）：**17 个 jigsaw 结构**——ancient_crypt（y=-5）、ancient_dungeon（y=-30）、ancient_ruins、ancient_towers、level_one/two/three_ruins、field_stone_ruins（+rocks）、lost_soul_city（y=-40）、lost_soul_dungeon（y=-27，只吃 deep_dark）、ocean_fortress（y=-5）、pumpkin_ruins、rare_ruin（spacing 360，jungle/mangrove）等；群系 tag 全是原版主世界列表；jar 里没有独立 chest 表
- Structory: Towers（`structory-towers`，Stardust Labs License，1.0.17，491,515 B，10,419,740 dl）：18 个塔结构（ancient_temple、sacred_relic_temple、quarter_outpost、small_firetower、wizard_tower（只吃 Terralith 群系 → 原版群系维度生不出）、ocean_pillar、mirage_outpost、nomad_outpost、great_toadstool 等），5 个 structure_set（towers spacing 40 / rare 55 / ultra_rare 80 / nether 33 / end 82）；带 17 个自有群系标签文件（不是群系）
- Battle Towers（`battle-towers`，GPL-2.0-or-later，1.3.0+mod，58,886 B，861,197 dl）：2 个结构 overworld 塔（#is_overworld，spacing 24）和 nether 塔（#is_nether，spacing 22）
- YUNG's Better Witch Huts（LGPLv3，4.1.1，174,789 B，19,150,485 dl，依赖 YUNG's API 项目 Ua7DFN59）：2 个结构 witch_hut + witch_circle（swamp/mangrove_swamp；witch_hut spacing 30 / circle spacing 40），1 张箱子表 hut_0
- Forest Ruins（ARR，1.0.0，32,794 B，40,487 dl）：7 个 size 1 遗迹（ruin_1..7），全吃森林系群系（birch_forest/dark_forest/flower_forest/forest/old_growth_birch_forest/windswept_forest），spacing 45 全部重叠（会互相挤）
- Runeweaver（见 D-132）：14 个 size 1 符文小遗址；另有 5 个 `assets/minecraft/models/item/rw*`（rwclaw/rwdash/rwdisp/rwfly/rwgun），性质待确认（可能自带小道具/能力）
- Hopo Better Underwater Ruins（ARR，1.2.1b，686,447 B，2,822,790 dl）：6 个 structure_set（水下城 spacing 42 / 化石 16 / 小遗迹 11 / 暖海小遗迹 11 / 海洋遗迹 19 / 沉船 35），8 张箱子表——海副本素材，非魔法主题
问题点：**Arcane Abilities 的 `maze_manicore` start_height y=-80、`snow_structure` y=-24**，主世界 noise settings min_y=-64 → -80 那个会起在地底以下，大概率截断/出不来，要实测；同包有两个 y 绝对值为负的地下城也提醒其它包照样要核 start_height。
- 待办：Structory / Epic Structures: Witch Huts / Epic Structures: Jungle Temples / Grim Kingdoms: Lost Structures / Fiw Bosses 还在下载拆包（25KB/s 很慢）；boss 包（BOMD 的 lich_tower 巫妖 / void_blossom、Fiw Bosses 数据驱动）与钥匙（glyphcast:spell_tome）的落点未定。

### D-145 回收 = 价值的 90%、商店出售 = 价值的 110%（一张价值表按比例推两个价）；泥土/种子/花/岩石族恢复小价，石头（刷石机）和雪保持 0
状态：`active`（2026-12-18 已改、重编部署、启动到主菜单验证通过，**未进游戏看数字**；本条先写错过一版「回收 10%」当轮即改对）
理由：用户 2026-12-18 定——①「泥土允许零点几，石头不行，因为会有刷石机。种子允许零点几，花也是。雪不行，因为有刷雪机；安山岩花岗岩允许给点」；②「对半收太过分了」→ 明确口径「**回收是价值的 90%，出售是价值 110%，只需要一个价值表，出售回收按比例推算**」（±10% 的窄价差取代旧的 ±50%）。
落地：
- `PriceTable.RECYCLE_RATE` 0.5 → **0.9**（D-065 的五折作废）；硬币面值、耐久折价（地板 5%）、spent 道具 = 回收价 1/4 全不动；**商店出售价 = ceil(价值 × 1.1)**（D-055 的 ×1.5 作废）——`shop.json` 52 条里 50 条按 prices.json 价值重算（pair_link / villager_guardian_protocol 表里没价值条目、价不动）：煤炭 29→21、铁剑 213→157、铁锭 105→77、下界合金锭 5688→4172、下界合金胸甲 15422→11310；买完再卖回亏 ~18%（付 110% 收 90%），价差是故意的但不再狠。
- 到手价示例：铁锭回收 35→63、钻石 294→529、煤 10→17、锋利 V 附魔书 138→248、满耐久引魂灯 1300→2340（空灯 585）。
- `prices.json` 964 → **1009 条**：删 `minecraft:stone`（=3 是 D-064 烧制链回价，刷石机+熔炉能印钱）；恢复岩石族 21 条（andesite 25 / diorite 42 / granite 76 全链含磨制·台阶·楼梯·墙，闪长岩同族顺手一起）；恢复种子 5 条（wheat/beetroot/melon/pumpkin/torchflower_seeds，3/3/3/5/3）；泥土 dirt / grass_block / grass = 2；**花 17 种各 1**（dandelion/poppy/blue_orchid/allium/cornflower/lily_of_the_valley/oxeye_daisy/azure_bluet/6 种 tulip/wandering_rose=2/closed+open_eyeblossom——此前表里根本没有花条目）；雪 / 雪球 / 圆石 / 石头保持 0 价不收。
- 备份 `prices.json.bak-before-d145` / `shop.json.bak-before-d145`（资源目录内，build.sh 剔掉 *.bak* 不进 jar）。
验证：`build.sh` exit=0；`mcpack_economy-1.0.0.jar` md5 `b2b69e321f7581e5d4b32327f99f59e8` 已拷入实例 mods/（jar 内 prices 1009 条、shop 52 条、煤炭 21 / 铁锭 77 核过）；启动到主菜单日志 `prices loaded bundled: 1009 entries` / `init: 1009 prices, 18 shop goods, coin value 1`（18 = 未解锁可见货），唯一 ERROR 是 DH Modrinth 联网超时（既有噪声）。
顺带踩坑：economy 的 `libs/`（mc 官方 jar + fancymodloader/mixin/slf4j/brigadier 五个）已不在，从 `dungeon-manager/libs/` 复制回来才编得过——以后 economy 编不过先查 libs/。
代价/待验：① 硬币（面值 1）相对物品到手价的分量变轻（一局收入感受会变），raid-log 有样本后重对 coins.json；② 价值 1 的花回收 ceil(0.9)=1，小值物品折扣被 ceil 吃掉；③ 泥土 2 是从 basezero 备份恢复的原值；④ 石头删了之后「石→圆石」熔炉路线彻底无价，刷石机口径干净；⑤ 提示框/回收口/商店页数字没进游戏目测；⑥ 军械商绿宝石价（D-141）不受这次改动影响。

### D-131 骑士收场：开场说完直接消失；袭击结束后再出场褒奖（1 颗钻石占位 + 情况不乐观）然后消失
状态：`active`（2026-12-17 已实现、jar 已部署、存档副本实测走通全流程：开场骑士→袭击开打→袭击结束→收场骑士发钻石→消失，**钻石以外的观感没目测**）
理由：用户 2026-12-17「骑士对话完成直接离开消失，等袭击结束之后再找到玩家褒奖玩家，并且告诉玩家情况不乐观，奖励玩家一颗钻石（先占位）然后离开消失」。
改法（`dungeon-manager`）：
- `RaidKnight` 去掉「走开留在村里」那段（`NpcMovement.walkTo` / 手动挪步全删）：开场（`spawn`）与收场（`onAssaultEnded`）两个骑士都是对话关掉（或 600 tick 超时）→ `finish()`：POOF 粒子 + `discard()` + 解除区块强制加载 + `knight (intro|reward) left` 日志。
- 收场骑士：`RaidAssault.end(...)` 置 ENDED 后调 `RaidKnight.onAssaultEnded(level)` → 记 `REWARD_PENDING`，找到活着的非观战玩家就 `spawnInternal(level, player, true)` 在他旁边再出一个（同一套 `adm:dialogue_npc` + 骑士套 + 「骑士」名 + 玩家区块内刷 + getChunk/setChunkForced 100 tick）；暂时没活人就留 pending，`RaidKnight.tick` 每 tick 重试（`reset()` 清）。收场台词 ID `dungeonmanager:knight_reward`，文本「袭击暂时退了，可情况不乐观——他们还会再来。这颗钻石你拿着，别客气。」选项「收下」close；开口同时给维度里每个玩家 **1 颗 `minecraft:diamond`**（`placeItemBackInInventory`，背包满掉脚边，日志 `knight reward: gave 1 diamond(s) to <名>`）。常量 `REWARD_DIAMONDS=1` 占位。
- `admRegister()` 一次注册两段 JSON（`dungeonmanager:knight` / `dungeonmanager:knight_reward`）；`admOpen(player, speaker, id)` 带 id。没装 adm 时开场/收场各走聊天栏 lang `message.dungeonmanager.knight` / `message.dungeonmanager.knight_reward`（zh/en 各加一条）。
验证（实测，证据 `dungeon-manager/evidence/2026-12-17-knight-assault-flow.txt` 第二段）：jar md5 `e80794c331f4aa086b47371f95ce3fbe` 已部署；存档副本 `knight_test` + datapack（tick 200 `dungeon test village_plains`、tick 1300 `difficulty peaceful` 把已出波次的袭击掐停，`-Ddungeonmanager.assaultDelayTicks=200`）：`knight spawned (intro)` → `knight (intro) opened dialogue` → `assault started … (raid id 2)` → `knight (intro) left` → `assault in raid_1 ended (raid id 2, raiders alive 8, isOver=false, isStopped=true)` → `knight spawned (reward) at (211,-52,226)` → `knight reward: gave 1 diamond(s) to TestPlayer` → `knight (reward) opened dialogue` → `knight (reward) left`。测试副本已删，原存档未动。
代价/待验：① 收场是「袭击结束」那一刻触发（含打输/床被拆/和平难度这种 stop），不判玩家赢没赢；② 收场时维度里没活人（全灭/都退）就等有人活着回来才出场，若维度已被清扫则不出（`REWARD_PENDING` 找不到 level 就丢）；③ 奖励是每人 1 颗钻石（双人各一颗），不设上限、不记账（先占位）；④ 收场对话文本是我写的，要改措辞改 `REWARD_DIALOGUE_JSON`；⑤ 对话窗/钻石到包的画面与声音没目测；⑥ 另一会话同时在改同仓（D-128/D-129 等），jar 共用。

### D-133 Eternal Starlight 计入待选（先不装，以后可能搞）
状态：`active`（2026-12-17 用户定「这个模组先计入待选，以后可能会搞」——未装进实例，jar/资料在 `mcpack-dev/eternal-starlight-staging/`）
理由：用户 2026-12-17 就它和一批「自带大图」候选 ① 认可内容/故事/战力线（空岛通万界→副本串故事，D-123），② 结论是先记待选不马上装。
已核（详见 facts「新发 mod 扫描 / 自带大型图 / 维度候选拆包 / 拆包实测」段）：MIT，0.9.2-hotfix+1.21.1，46 个 1.21.1 版本（2024-08→2026-11-30），3 人团队 + GitHub 128 star（push 11-30），无前置依赖；自带维度 `eternal_starlight:starlight`（min_y -64 / 高 384 / fixed_time 12900 / 33 自有群系，生成器 `biome_based` 非原版 multi_noise → Java 要特判）；进度链 主世界 portal_ruins 打 Gatekeeper → Orb of Prophecy → Starlight Portal → 维度内 Permafrost / Starlight Golem（Golem Forge）/ Lunar Monstrosity；**golem_forge 用方块工坊拼图实测 225×12×225、378 拼块（房间 81 + 装饰 297）、约 94 个箱子（单表 `chests/golem_forge`）、0 刷怪笼 0 静态怪**；4 boss 各带掉落、无职业/技能树、战力靠饰品槽+全套效果+三条 smithing 升级线；图鉴书 Glimmering Tablet 有完整设定文本。
代价/待验：要用得补怪（0 刷怪笼）、改维度模板（D-053）、箱表产出入 `prices.json` / `shop.json`；方块工坊已导入（blockStateCount 790）可直接看方块；未装实例、未实测。

### D-134 法术书可见、配方改界主掉落：删 EMI 隐藏标签；`glyphcast:spell_tome` 回到物品列表
状态：active（2026-12-18 已改并部署；未进游戏目测 EMI）
理由：用户 2026-12-18：「应该可以看到但是配方被变成界主掉落」——物品在 EMI/创造里要能搜到，但配方不显示；法术书获取 = 界主掉落（`drawn-magic-world-plan.md` §4-A）。
落地：删 `glyphcastmana` 里的 `data/c/tags/item/hidden_from_recipe_viewers.json`（EMI 的索引不再过滤它）；`RecipeManagerMixin` 照旧删 `glyphcast:spell_tome` 配方（能看到物品、没有合成配方）；重编 `glyphcastmana-1.0.0.jar` 22,171 字节 md5 `717524abffeaf7db5b020430571f7499` 已部署。四件套（drawn-magic / unifiedmana / glyphcastmana / mcpackmanabar）2026-12-18 起已改回 `.jar` 启用（D-118 的停用状态结束）——用户上一局（00:41 那局）它们还是 `.disabled`，所以创造物品栏里没这个东西（D-118 停用的后果，已改回）。
代价/待验：① EMI 里 Item 可见但无配方没实机目测；② 界主 / 终章副本 / 掉落逻辑都还没做，`spell_tome` 现在实际仍只能 `/give`；③ 界主掉 1 本、首通保底、能不能重复掉（plan §4）还没定。

### D-135 绘制魔法汉化 + 法术书 tooltip + 能力核心「空槽按所在副本的界兜底」
状态：active（2026-12-18 已实现、实测兜底通过；汉化/tooltip 只验了 json 键一致 + 进服无报错，画面没目测）
理由：用户 2026-12-18 三条——「需要汉化」「书再加注释解释用途（注意 AI 味儿）」「没有装备世界规则之钥时默认装备了你所在副本世界类型的钥匙，如果装备了就没有变化」。
落地：
- **汉化**：`glyphcastmana` jar 里放 `assets/glyphcast/lang/zh_cn.json`（112 个 key，跟 glyphcast 自带 en_us 的 112 个一一对应；glyphcast 本体只有 en_us，所以这个文件没有覆盖冲突，跟当年 mcpack_economy 给 generatorgalore 放 zh_cn 一个路子）。法术/符形/书页面/提示全翻（火球、闪电、护盾、浮空、闪现、冻结、治疗、星陨、疾风、石墙、震荡波、掘道、催熟、照明、归返、召唤；符形三角形/折线/圆/螺旋/…）。
- **tooltip**（`glyphcastmana` 新 `TomeTooltip`，GAME 总线 `ItemTooltipEvent`，只对 `glyphcast:spell_tome`；物品查一次注册表缓存，每次悬浮一次引用比较）：4 行 —— `tooltip.glyphcastmana.spell_tome.1` 世界规则之钥（金）/ `2` 戴进能力核心槽，才能施放这一界的法术（灰）/ `3` 右键翻开，照着上面的笔画描（灰）/ `4` 符形画歪了会哑火（深灰）；en_us 同步。
- **兜底**：`RaidSpec` 新增字段 `worldRule`（能力 id，空串 = 不属任何界；pool.json 可写 `"worldRule":"glyphcast"`，`RaidPoolLoader` 读、缺省 `""`；`withDuration/withBorderMargin/withRequirements` 与 5 个构造器同步加参数）。`AbilityCore.activeAbility` 改成：槽里**有**东西 → `WorldRuleKeys.abilityOf(stack)`（按钥匙算，在哪界都一样；戴了表里没有的 → null，不兜底）；槽**空** → `dimensionWorldRule(player)`：在副本维度里（`RaidDimensions.isRaidDimension`）取 `RaidObjectives.specOf(dim)` 的 `worldRule`，不在副本 / 这一局没挂界 → null。客户端输入门/同步包照旧（active 变了 ≤0.5 s 内同步，进本/出本自动切）。
- 验证（实测）：`dungeon-manager` 709,149 字节 md5 `fda80e96d4878e85f23e09ceb7a7ebf0`、`glyphcastmana` 27,053 字节 md5 `985a75f882892bbb686cf01c1a00d094` 已部署（四件启用状态）。存档副本 `wrfallback-test`（`新的世界` 副件 + datapack `wrtest`：pool.json 给 `village_plains` 加 `"worldRule":"glyphcast"`，load 8 s 后 `curios clear @p ability_core` + `execute as @a at @s run dungeon test village_plains`）：登录 `synced -> 'glyphcast'`（复制的存档槽里本来戴着书）→ 清槽后 `synced -> ''`（主世界 + 空槽 = 没能力）→ 进 raid_1（空槽）`synced -> 'glyphcast'`（兜底生效）。测试存档已删。
代价/待验：① 汉化和 tooltip 画面没目测（只保证 key 对齐、游戏加载 zh_cn 无报错）；② 现在 pool.json 里还没有任何条目写 `worldRule`（刻文界副本还没做）；③ 兜底只认「界 id」= world_rule_keys.json 里的 key，界名统一要靠那张表；④ 还没做「戴了别界钥匙进本 → 按钥匙算」的实测（逻辑上戴了就不兜底）；⑤ `drawn-magic-world-plan` §1 的「法术书获取」、index 的绘制魔法层行同步更新。

### D-136 刻文界 v0.2 组合被否：结构太小、不能拿原版怪当小兵、界主太热门出戏
状态：`active`（2026-12-18 用户口径）
理由：用户 2026-12-18：「你这几个除了塔会不会太小了，还有这个副本需要他自己的世界观，不能照搬原版生物当小兵，界主也拉完了，太热门了，很出戏」——v0.2 四档里 Runeweaver `rwruins`、Philips `ancient_crypt` 都是 size 1 小遗址，只有 `battle_towers:overworld` 算塔还行；小兵写的是原版骷髅一类；界主拟 BOMD 巫妖（4.9M 下载的大热门）撞脸。
新要求：① 结构体量撑得住一局（中/大档，jigsaw size ≥7 或实测 bbox 说话，不拿 size 1 小遗址当一局）；② 这一界得有**自己的世界观和自家小兵**（不许原版生物冒充，要自带敌怪 faction 或数据驱动自捏）；③ 界主要冷门或自捏，不能拿热门 boss。
候选方向（2026-12-18 Modrinth 查；Golem Dungeons 已拆包）：**Golem Dungeons**（`golem-dungeons`，LGPL-2.1-or-later，523,165 dl，2.0.9 2026-04-10，719,253 B；依赖 L2 Library + Modular Golems；**3 个 jigsaw 结构 size 7**：`golem_dungeons:abandoned_factory`（plains，y=0，spacing 64）、`piglin_factory`（crimson_forest，y=33，spacing 32）、`sculk_factory`（deep dark，y=-27，spacing 32）；怪是 Modular Golems 的敌对魔像阵营（铜/铁/金/下界合金/sculk 魔像 + 大量盔甲），试炼数据驱动可自己加 → 可当「刻文界守碑魔像」）；Mebahel's Creatures - Draugr Invasion（ARR，92,450 dl，4.0.0 2026-12-17，10,065,494 B，依赖 GeckoLib + Mebahel's API + Elder Scrolls Core；北欧墓穴+智能尸鬼+3 boss）；Mebahel's Dwarven Automatons（ARR，32,146 dl，2.0.1 2026-12-17，6,253,736 B，依赖同上；矮人机械阵营+遗迹）；Dungeon Descent（ARR，935 dl，19,344,310 B，五层地下城）；Fiw Bosses（GPL-3.0，14,057 dl，数据驱动 boss+小兵，可自捏界主）。
代价/待验：Draugr / Automatons / Dungeon Descent 还没拆包（群系门槛、boss、自带生物名未核）；Golem Dungeons 要拖 Modular Golems + L2 Library 两个前置，Modular Golems 本身带玩家造魔像的玩法（要确认它不抢绘制魔法的牌面）；v0.2 组合作废，界名/四档重定。

### D-139 绘制魔法界的地图改自制：不找现成结构包，自己造
状态：`active`（2026-12-18 用户口径；推翻「从 mod 结构包里挑」的素材来源）
理由：用户 2026-12-18「算了，自制吧」——童话向 + 体量够 + 无自有法术体系三条同时满足的现成包几乎没有（Toybox 是自带维度的、Down The Rabbit Hole 要 5 个前置才 348 下载、其余结构包都太小），不如自己造。
口径：刻文界的四档地图 → **自制结构**，工具用 Archivox 2.0.2（D-137，造整栋 + 导出 nbt）+ 方块工坊 BuilderMCP（改已有 nbt / 拼图预览）；小兵和界主 → **Fiw Bosses**（D-136）数据驱动自捏，童话向（纸偶 / 玩具兵 / 蜡笔小怪；界主走橡皮 / 涂改方向，D-138）；钥匙法术书照 D-134 = 界主掉落；世界规则之钥兜底 field `worldRule` 照 D-135。
待定：自制结构怎么进副本维度（jigsaw 单元素模板 + structure_set 走数据包，还是 dungeonmanager 直接 `StructureTemplate.placeInWorld` 照 RaidPod 那套）、四档主题命名与尺寸目标、模板放哪（mod jar 资源 / 数据包）。
代价/待验：自制结构要 4 个能撑一局的建筑模板 + 配套 worldgen json 或摆位代码，美术和工程量都在我们这边；没有现成 mod 的箱表可蹭，掉落也要自己配。D-133 装包那条作废。

### D-138 绘制魔法界的调性定成童话：简单、轻松、明亮
状态：`active`（2026-12-18 用户口径，承接 D-130 / D-132 / D-136）
理由：用户 2026-12-18：「而且我觉得更偏童话风格，简单轻松」——跟 glyphcast 本体的气质一致（16 个小孩涂鸦级形状、画得像就成、画歪哑火报百分比、书是画样本加练习册，见 drawn-magic-world-plan §1/§2）。
口径：这一界走童话向——明亮、手绘 / 纸艺 / 玩具 / 绘本感；规则轻（画对就灵，不靠学识 / 神明 / 血统）；小兵与界主也轻（纸偶 / 玩具兵 / 蜡笔小怪一类；界主方向拟「把画擦掉的东西 / 橡皮 / 涂改」这种反着来的角色，不是审判者、不是热门 boss）。
意味：D-136 那批暗黑向候选（Mebahel 北欧墓穴 / 矮人机械遗迹、Grim Kingdoms 雪堡、Philips 古墓、Golem Dungeons 工厂）风格全部不合，弃；结构要童话 / 玩具 / 绘本感且体量够，小兵用 Fiw Bosses 数据驱动自捏。
代价/待验：童话感 + 体量够 + 无自有法术体系三条同时在 1.21.1 NeoForge 现成结构包里很薄，现有线索只有 facts 里的 Toybox（玩具 / 软体游乐场维度，ARR，1.1.1 2026-08-30，6,144 dl，带小丑 boss）；候选未查未拆。

### D-137 装 Archivox 2.0.2 当第二个造建筑工具（和方块工坊并存）
状态：`active`（2026-12-18 用户「可以搞一搞」）
理由：Archivox（`ariamather/Archivox`，Apache-2.0，2.0.2，2026-12-15 发）是桌面三维工作台 + 本机 MCP 让 agent 造/改建筑，比方块工坊多的是整套 AI 造楼流程：X/Y/Z 剖切看楼梯净高与门洞净空、动线可达性强制检查、模组方块亚体素、多格式导出（.voxelproj / .schem / .litematic / 1.20.1 平地世界 / mcfunction / nbt）；**专补我们手工摆不出来的整栋建筑**（撤离舱那类，D-099 搁下的事）。方块工坊不撤，两者分工：改已有 .nbt / 拼图预览还走方块工坊。
落地：便携版 `Archivox_2.0.2_x64-portable.zip`（42,406,169 B，sha256 `fcee312a…`）解压到 `E:\Program Files\Archivox\`（`voxel-studio-desktop.exe` + `archivox-node.exe` + `relay/`；2026-12-18 用户要求挪出 C 盘 AppData），启动后本机 MCP 自动监听 `http://127.0.0.1:4189/mcp`；Hermes 配置 `mcp_servers.archivox.{url,enabled:true}`（**不用 legacy**，它无状态、initialize 不回 Mcp-Session-Id），reconcile 日志 `registered 13 tool(s)`（`scene_*` / `edit_*` / `domain_describe` / `domain_call`），直连 `scene_state` 返回 starter 工程 19×12×17、306 格。下一个会话才出现在工具表里。
代价/待验：① 导出写死 Java 1.20.1，我们是 1.21.1 NeoForge —— 平地世界直接不能用，实用路径是导 .schem/.litematic 进来再转（还没试通）；② 应用不常驻，窗口关了 4189 就没了（和方块工坊一样）；③ 还没拿真实结构试过工作流，也没和方块工坊比过同一栋楼的手感；④ 文档要的 `domain_describe` 域（workflow/几何原语/色彩渐变/动线检查/红石试跑）没展开。

### D-140 灾变也挂世界规则之钥：怪奇之钥（`cataclysm:strange_key`）进能力核心槽，灾变盔甲键位技能没激活就吞掉（治和 glyphcast 的 V 撞车）
状态：`active`（2026-12-18 用户「本意就是处理快捷键问题。加钥匙吧」；已实现、jar 已部署、进世界实测槽位同步通过，按键画面未目测）
理由：glyphcast 的脱手键 V 和灾变咒魂靴子的靴子键 V 同键（facts 2026-12-18 条），原版一个键挂多条绑定两边都会响。照 D-129 的路子把灾变也挂上能力核心门：没激活 `cataclysm` 时，四件盔甲的键位技能（腾炎头盔 C / 咒魂头盔 C / 咒魂靴子 V / 花岩肩甲 Y）直接不响应，V 就只剩 glyphcast 一家。
落地：
- **钥匙表**：`data/dungeonmanager/world_rule_keys.json` 加 `"cataclysm": ["cataclysm:strange_key"]`（灾变自带的**怪奇之钥**，desc「可以打开封印之门」，aptrgangr 掉落）；`data/dungeonmanager/tags/item/world_rule_key.json` 加同一件 → 进 `ability_core` 槽（嵌套 tag 校验，实测塞得进去）。
- **闸门**：新 mixin `MixinCataclysmArmorKey`（dungeon-manager，`@Mixin(remap = false, targets = { Ignitium_Armor, Cursium_Armor, Bloom_Stone_Pauldrons })`，注入 `onKeyPacket(Player, ItemStack, int)` HEAD、cancellable）：没激活 `cataclysm` 就 cancel。**两端都要挡**——三件盔甲的客户端 `inventoryTick` 在 `consumeClick()` 后先发包、再当场调一次 `onKeyPacket`（咒魂靴子的 `setDeltaMovement` 后跳就在那），只拦服务端它照样把人弹出去。客户端读 `ClientAbilityCore.isActive("cataclysm")`、服务端读 `AbilityCore.isActive(player, "cataclysm")`。目标类用字符串 `targets` 点名，不把 73MB 灾变 jar 挂进编译 classpath。
- **副本归属**：`pool.json` 9 条灾变副本加 `"worldRule": "cataclysm"`（D-135 兜底：空槽进灾变副本自动算灾变能力；进刻文界副本照旧 glyphcast）。结果：主世界要用那 4 件盔甲的键位得戴怪奇之钥；戴法术书就只剩 glyphcast；在灾变副本里空槽 = 灾变。
- **范围**：只挡键位技能。灾变武器/手甲的右键 `use()` 和 `ancient_spear` 左键没挡，Curios 饰品被动也没挡（用户口径是处理快捷键问题）。
验证：build exit=0；`dungeon-manager-1.0.0.jar` 710,341 字节 md5 `345e8fed1fab8273e59ec1b1a36d8f56` 已部署实例 mods。带 `-Dmixin.debug.verbose=true` 起主菜单，日志 `Mixing MixinCataclysmArmorKey ... into Bloom_Stone_Pauldrons / Cursium_Armor / Ignitium_Armor`（三处注入成功、无 Critical injection failure）。存档副本 `wrct-test`（`新的世界` 复制 + datapack `wrct`：load → 8 s 后 `curios clear @p ability_core` + `curios replace ability_core 0 @p with cataclysm:strange_key 1`）quickplay：`world rule keys loaded ... {glyphcast:spell_tome=glyphcast, cataclysm:strange_key=cataclysm} (2 key items)`、`ability core synced for TestPlayer -> 'glyphcast'` → 8 s 后 `-> 'cataclysm'`。证据 `mcpack-dev/dungeon-manager/evidence/2026-12-18-cataclysm-world-rule-key.txt`；测试存档已删。
代价/待验：① 按键行为没进游戏真按（V/C/Y 被吞、戴钥匙后恢复、后跳不再被踢出画面都没目测）；② 启动日志 3 条 WARN「@Mixin target ... is public ... should be specified in value」——用 `targets` 字符串点名所致，无害；③ 客户端激活状态最多 0.5 s 延迟（10 tick 一同步），刚摘下钥匙的半秒内按下去客户端还当已激活；④ 怪奇之钥在灾变结构里本来是开门消耗品，戴着当钥匙时得先摘下来才能用；⑤ `key.cataclysm.ability`（V）空挂键没动；⑥ 灾变武器右键能力仍不要钥匙，要一起挡得挂 `PlayerInteractEvent.RightClickItem`（没做）。

### D-141 村庄袭击副本的军械商改用绿宝石收费（原钢锭）
状态：`active`（2026-12-18 已改、jar 已部署实例，**未进游戏实测**）
理由：用户 2026-12-18 定「灾厄袭击副本里面的武器商改用绿宝石收费」。村庄袭击（`village_plains`，D-114）里村民拒绝交易（D-087）拿不到绿宝石兑换，绿宝石只剩两条路：击杀掠夺者 / 唤魔者 0–1 颗（原版 loot_table，`killed_by_player` 条件）+ CTOV 村庄箱子零星出，正好当这一局的通货；原来的 `magistuarmory:steel_ingot` 还得有熔炉把铁锭烧成钢（1 铁锭 → 1 钢锭，blast 40 tick），村庄里不一定找得到炉子。
定价（我定，可一句话调）：绿宝石数 = 原钢锭数 × 2/3 向上取整——9 条货：steel_shortsword 3、steel_bastardsword 4、steel_claymore 5、steel_zweihander 7、steel_kiteshield 5、steel_concavehalberd 6、steel_heavywarhammer 6、greathelm 6、knight_chestplate 8。没按 `prices.json` 换（表里绿宝石 420 价值 = 6 铁锭，按表换全套只剩 1–2 颗，太便宜）。
落地：`RaidMerchant.java` 删 `INGOT_ID`（steel_ingot 查找与缺物品判断一起删，绿宝石永远存在）；`Offer` 分量 `ingots` → `emeralds`；`MerchantOffer` 的 `ItemCost` 换成 `Items.EMERALD`；日志改成 `... offers for emeralds`。货单仍写死在类里（9 条、maxUses 9999、经验 0、不加价），没进数据包。
验证：`build.sh` exit=0（53 个既有警告）；`dungeon-manager-1.0.0.jar` 710,201 字节 md5 `b4ea5387518e52ae0a967d6193b5840a` 已拷入实例 `mods/`（覆盖 `345e8fed…`；中间重编过一次，只因另一会话已占了 D-139/D-140 编号、把注释里的编号改成 D-141）；`zipfile` 核过无 0 字节 class、class 条目数 194 与旧 jar 一致、RaidMerchant.class 字节串里 `steel_ingot` 引用 0 次、`emerald` 2 次。游戏当时开着（javaw），**重启才生效**。
代价/待验：① 未进游戏看交易界面（9 条货数对不对、非钢锭收绿宝石、买得动）；② 8 颗绿宝石的板甲 ≈ 一整场袭击的绿宝石收入（每只卫道士 / 唤魔者 0–1 颗），偏贵还是合适要实测；③ 绿宝石也能去商店回收（210/颗），买装备等于放弃那笔钱。


### D-142 下界副本撤离舱不再按「顶棚第一块实心方块」落位：改在地狱中部找 7 格净空，浮空搭舱 + 清门外两格
状态：`active`（2026-12-18 已实现、重编部署；存档副本实测 piglin_bastion 舱 y=80 / nether_fortress 舱 y=64，**没实际走进去从门出**）
理由/落地：用户反映「猪灵堡垒和下界要塞副本里撤离仓有概率刷在基岩中导致无法进出，改生成位置、尽量在地狱中部」。根因：下界维度顶棚不只是基岩，还有倒挂的下界岩，`RaidPod.findBaseY` 以前从 `min(maxBuildHeight-10, 122)` 往下找第一块有碰撞的实心方块 → 常常直接命中顶棚/倒挂岩（实测旧版两只副本舱底都在 y=123），舱体嵌在基岩/岩里，门一开外面还是实心方块。
改法（`dimension/RaidPod.java`）：`hasCeiling()` 维度不再踩「地表」，改成找一柱净空浮空搭舱——先在地狱中部 `[48, 80]` 从高往低找 `y+1..y+7` 全是无碰撞非流体的柱子；中部没空位就以 `y=64` 为基准上下扩着找最近净空（限制 `[40, 108]`，保证舱体 + 天线不会顶到顶棚）；都没有就落 `y=64`。另加 `clearNetherDoorway()`：下界副本舱建好后把门外正前方 `z+1..z+2`（3 宽 × 2 高）清成空气、补一段石地板，就算舱旁是岩壁/倒挂地形也不会把门堵死。主世界/末地 `findBaseY` 原逻辑不动。
验证：`dungeon-manager-1.0.0.jar` md5 `9665d3f4b117df08885a5549369e5c38` 已部署实例；存档副本 quickplay 两次：`/dungeon test piglin_bastion` → locate minecraft:bastion_remnant (32,0,240) bbox 67x56x50 → `extraction pod built ... at (85, 80, 264)` (spawn y=81)；`/dungeon test nether_fortress` → locate betterfortresses:fortress (-336,0,-432) bbox 222x132x235 → `extraction pod built ... at (-202, 64, -421)` (spawn y=65)；两只都 0 新 ERROR；测试副本已删，`新的世界` 未动。
代价/待验：① 舱体现在是浮空平台（没有踩地形，靠 3 层石地基撑），在 y=48–80 空中，从结构出来可能要垫方块/用末影珍珠上来；② 没实机走到门口看出门是否顺畅（只验了净空检测 + 门外两格清空逻辑）；③ 舱位还在结构 bbox 外侧 +8 的同一根柱子上，如果那根柱子在 40–108 全被岩/顶棚塞满会落 64 强搭（门清两格，但可能四周仍被包住，极少数情况）；④ 末地下界外的舱位逻辑未动。

### D-143 装 Archivox 2.0.2 之后：第一次用 Archivox MCP 造出「童话小楼」预览（16×14×16，551 块）
状态：`active`（2026-12-18 跑通，Archivox 桌面端启动 → 127.0.0.1:4189 无状态 MCP；`tools/list` 13 个工具；`project.create` → `construction.preview_operations` → `edit_commit`（commit 的 opId 必须和 preview 那次不同，否则 `op_id_conflict`）→ `scene_render direction:isometric` 返回 base64 JPEG 640×480）
做法：樱桃木板+樱桃原木角柱、粉玻璃窗、粉白羊毛五层阶梯蛋糕顶、顶灯+门边 fence 灯、花盆（郁金香/樱花树苗）、粉花瓣、樱桃木板小路；工程名「刻文界·童话小楼」，projectId `ac816c0b-b104-4909-b983-cad40be1ba88`，产出图在 scratch `mr_magic/renders/fairy_isometric.jpg` / `fairy_front.jpg`。
代价/待验：Archivox 用的是自带烘焙贴图（原版），看不到资源包/模组贴图；`scene_render` 的 `view` 没细调；后续要导 nbt 还得试 `project` 域的导出动作。

### D-144 童话感方块改走现成 mod（Let's Do / Handcrafted / Arts & Crafts），不上粉彩色包
状态：`active`（2026-12-18 用户口径「不是用材质包，用更稳的是现成的童话感方块 mod」）
理由：用户 2026-12-18 否决资源包路线——粉彩三包是全局生效、只改贴图不改体验；现成童话感方块 mod 更稳（原版贴图不动，只在结构里用它的方块）。
落地/进行中：`options.txt` 的 `resourcePacks` 已还原 `["vanilla","mod_resources"]`、`incompatibleResourcePacks` 还原 `[]`，实例 `resourcepacks/` 里三个 zip 已删（项目副本仍留 `mcpack-dev/resourcepacks/` 与 facts 记录）；要装的 mod（1.21.1 neoforge）：Handcrafted 4.0.3（7,132,842 B，要 Resourceful Lib）、Arts & Crafts 1.6.1（4,547,904 B，要 JinxedLib）、Let's Do: Meadow 1.4.12（2,300,513 B，要 Architectury + Let's Do Foundation）、Let's Do: Lili's Pottery 1.0.3（893,592 B，要 Architectury）、Let's Do: HerbalBrews 1.1.4（760,078 B，要 Architectury）、Let's Do: Farm & Charm 1.1.31（2,881,634 B，要 Architectury + Foundation）；Architectury 13.0.12 已在实例，Resourceful Lib / JinxedLib / Let's Do Foundation 不在、要新下。下载在跑（约 25 KB/s），尚未完成。
代价/待验：许可（Handcrafted=Terrarium Licence、Let's Do=custom、A&C=ARR、Friendly Furnishings=ARR——原样装可、别改资源）；装完要进游戏看方块手感；Archivox 能不能读 1.21.1 mod 方块 state 没试。

### D-146 新道具「村民的守护协议」：绑定玩家造的铁傀儡跟随主人，残血吃主人背包铁锭修复（上限 -1）
状态：`active`（2026-12-18 已实现、jar 已部署、启动到主菜单加载通过，**未进游戏实测**）
理由：用户 2026-12-18 提「制作一个道具：[村民的守护协议]；右键绑定一个玩家造的铁傀儡，铁傀儡会主动跟随玩家（狗ai?），铁傀儡血量=上限-25时候消耗玩家背包一块铁锭回复25点血并且血量上限-1」。
落地（`dungeon-manager`）：
- 物品 `dungeonmanager:villager_guardian_protocol`「村民的守护协议」（`VillagerGuardianProtocolItem`）——`interactLivingEntity` 右键 `IronGolem`：不是 `playerCreated` → 动作栏「只能和玩家造的铁傀儡立约」；已绑定 → 「这只铁傀儡已经立过约了」；成功写铁傀儡持久 NBT `dungeonmanager:guardian_owner`（UUID）+ `setPersistenceRequired()`、扣 1 张协议（创造不扣）。模型借原版 `minecraft:item/paper` 贴图；挂进「工具与实用物品」创造页签，无配方、没上商店。
- `guardian/GuardianProtocol`（服务端每 tick，内部 10 tick 一次）：遍历各维度铁傀儡，主人同维度在线时 ① `health <= maxHealth - 25` 且主人背包/副手有铁锭 → 扣 1 铁锭、`heal(25)`、`Attributes.MAX_HEALTH` base -1（clamp 到新上限、base 下限 1），动作栏「守护协议 · 铁傀儡回复 25 点生命（上限 -1）」+ 日志 `guardian repair: ...`；没铁锭就等下一次检查。② 跟随：有活目标（打架）时不抢路；距离 > 3 格 `getNavigation().moveTo(owner, 1.0)`，> 16 格在主人周围 3 格找「脚下实心 + 两格空气」落点 `teleportTo` 过去（同维度才传）。
- `RaidTimeoutHandler.angerIronGolems` 跳过已绑定的铁傀儡（否则 hostileGolems 副本会 `setPlayerCreated(false)` 把它改成敌对、回头打主人）。
验证：`build.sh` exit=0；`dungeon-manager-1.0.0.jar` 716,952 字节 md5 `2b40e3f3f2d975af74965c45b43eb1cb` 已部署实例 `mods/`；`launch-instance.py` 起到主菜单（`Sound engine started`、0 ERROR、无 `Unable to load model: dungeonmanager:item/villager_guardian_protocol`、无 Mixin 报错）。注：第一次拉起时另一会话正在重编/覆盖 `mcpack_economy` jar，撞上 `Failed to load class com.mcpack.economy.EconomyMod` 崩在主菜单前，与本次改动无关，重拉即正常（那时间段同时有两个游戏实例）。
代价/待验：① 未进游戏实测（右键绑定、跟随手感/速度、16 格传送、残血扣铁锭回血、上限逐次 -1、在修道院/旅商营地副本里绑定铁傀儡不被拉敌对）；② 铁傀儡默认移速 0.25，可能跟得偏慢；③ 触发是 `≤ 上限-25`（伤害可能跨过这个数），上限降到 ≤25 后不再触发修复；④ 协议是一次性消耗品、没上商店也没进 loot（价格待定）；⑤ 不跟随不同维度（主人进副本铁傀儡留主世界）；⑥ 绑定后没有解绑/转移。
补（2026-12-18 用户「上商店，你定价并且给我理由」）：已上商店 **2600 余额**（`data/mcpack_economy/shop.json` 插在 `insurance_case` 后面、无 unlock 条件，18 → 52 条中第 19 条）。定价理由：一只铁傀儡的材料价 = 4 铁块 ×630 + 南瓜 18 = 2,538（`prices.json` 口径），协议只管「绑」，铁傀儡本体还得自己造/出铁，所以定在材料价取整 2600；比救命用的引魂灯 3900、保住一局物资的保险匣 3000 低一档，比一次性社交用的连结石 50 高；它跟铁傀儡一起会死、要反复买，再低就变廉价肉盾。economy jar 重编部署：`mcpack_economy-1.0.0.jar` 58,566 字节 md5 `ffd717159a5f0bf5adb0297a6b4dbbdc`（与上一版唯一差异条目 = `data/mcpack_economy/shop.json`，`zipfile` 核过 52 条、无 0 字节 class）；要重启游戏才读到新商品。
再改（同日用户「修铁傀儡比造新的省吧，省多少。而且远程低价格回血」）：定价 2600 → **3900 余额**（和引魂灯同档）。算账：修 25 血 = 1 铁锭（价值 70）= 2.8 价值/血；新造一只 = 36 铁锭 + 南瓜 = 2,538 价值 / 100 血 = 25.38 价值/血 → 修比造省 89%（约 9 倍）；上限每次 -1，100→25 能修 75 次，共 75 铁锭（5,250 价值）扛 1,875 点伤害 ≈ 造 18.75 只（47,587 价值）。且同维度内不看距离、不用手持铁锭，0.5 秒内扣背包铁锭即时回血（远程）。economy jar 重编部署 md5 `15405af068dc35cfc731060cad68e009`（58,566 字节；与上一版唯一差异条目 `data/mcpack_economy/shop.json`，52 条）。
定稿（同日用户「就1万了」）：**10000 余额**——用户拍板，不再改；我提过 1 万偏贵（比下界合金剑 9605 还贵、约半套钻石甲 21168，前期没人买、死了再用 1 万买），用户仍定 1 万，已改并重编部署。回本对照：修比造省约 22.6 价值/血，1 万要扛约 443 点伤害（约 18 次修复）才省回来，全寿命最多省 4.2 万。economy jar md5 `196a723b1511de33da4cd1e07a40ae4a`（58,569 字节，仅 `shop.json` 变）。

### D-147 赛博朋克力量体系走世界规则之钥（能力核心槽），与 glyphcast / cataclysm 并列
状态：`active`（口径定；选哪个 mod、门控怎么挂未定）
理由：用户 2026-12-18 定「可以有赛博朋克力量体系，戴上世界规则之钥」——把赛博义体当「一界的能力」（`ability_core` 槽戴对应钥匙才生效），不是普通饰品/装备层。
候选（1.21.1 NeoForge，明细见 facts「赛博义体 mod 候选」）：Cyberware: Reforged（MIT，手术舱装义体、多数是永久被动）、Cyberpunk Sandevistan（植入体 + Sandevistan 时停 / 螳螂刀 / 大猩猩手臂，ALT+滚轮切能力，带赛博精神病条）、Minepunk（20+ 植入体、Sandevistan、cyberdeck、属性点，作者自标未完成）；Cybernetics 要铁魔法（已停用）先排除。
待定：① 选哪个 mod；② 门控挂法——照 glyphcast（客户端吞输入）或灾变甲（`MixinCataclysmArmorKey` 取消技能键）的路子，没戴钥匙时掐掉该 mod 的能力键，被动属性加成一并不一并掐；③ 钥匙物品是什么、`world_rule_keys.json` 加 `cyberpunk` 一条；④ 哪些副本挂这个 worldRule（现有 9 条灾变之外的新池/新维度）。

### D-148 平原村庄副本禁自然刷史莱姆（超平坦地表在 y=-60，永远满足原版「y<40 的史莱姆区块」）
状态：`active`（2026-12-18 已实现、jar 已部署实例，**未进游戏实测**）
理由：用户 2026-12-18 报「平原村庄副本会刷好多史莱姆」。根因（javap 核过 1.21.1 `Slime.checkSlimeSpawnRules`）：超平坦地表 y=-60 永远 < 40，1/10 区块是史莱姆区块（`WorldgenRandom.seedSlimeChunk`），平原村庄整片都落在可刷高度 → 白天黑夜不停刷。
落地：`ServerEvents.onMobSpawnPositionCheck` 监听 `MobSpawnEvent.PositionCheck`（NeoForge 21.1.268 走 `EventHooks.checkSpawnPosition`，由 NaturalSpawner / BaseSpawner 调用）：实体是 `minecraft:slime`、spawnType ∈ {NATURAL, CHUNK_GENERATION}、维度是副本维度且 `RaidSpec.kind() == FLAT` → `Result.FAIL`；刷怪蛋 / 命令召唤 / 刷怪笼不拦。每维度首次拦时日志 `blocking slime spawns in flat raid <dim>`（`SLIME_GUARD_LOGGED`，`RaidDimensionFactory.remove` 调 `ServerEvents.forgetSpawnGuard` 清）。
注意：`FinalizeSpawnEvent` 在本版只由 BaseSpawner / TrialSpawner 触发（反查 neoforge jar 只有这两处引用），自然刷怪不走它，所以没挂 FinalizeSpawnEvent。
验证：`build.sh` exit=0（53 条既有警告）；`dungeon-manager-1.0.0.jar` 717,728 字节 md5 `53e2ec2b8df0f15b67715b960ad1277a` 已拷入实例 `mods/`（覆盖 D-146 的 `2b40e3f3…`）；zipfile 无 0 字节 class、javap 见到 `onMobSpawnPositionCheck` 与日志串。游戏当时开着（javaw），重启才加载新 jar。
代价/待验：① 未进游戏实测（重启后开一局平原村庄，日志出现 `blocking slime spawns in flat raid ...`、村里野外白天不再见史莱姆；其它副本照常）；② 只拦自然刷怪——玩家自带史莱姆刷怪蛋 / 命令召唤仍可；③ 只作用于 FLAT 副本（目前只有 `village_plains`）；④ 大型史莱姆被杀分裂出的小史莱姆走 `MobSplit` → `addFreshEntity`，不过自然不刷就没有源头。

### D-149 霓虹界（赛博界）系列副本策划书 v0.1 出稿
状态：`active`（草案，等用户拍板）
理由：用户 2026-12-18 提「义体医生可以做解救义体医生副本，用废弃城市地图」+「规划系列副本，给我策划书」。
落点：新文件 `knowledge/cyberpunk-world-plan.md`——5 档（`cyber_clinic` 废弃诊所救医生 → `cyber_block` 废弃街区 → `cyber_market` 义体黑市 → `cyber_foundry` 机械工坊 → `cyber_tower` 霓虹塔终章）、力量体系 Sandevistan 6.2.1、钥匙拟新物品 `dungeonmanager:cyber_license`、全走 `difficulty: 0` 单列「霓虹界」栏、地形试 `FLAT`、结构自制（Archivox）、终章 boss 拟 Fiw Bosses；门控照 glyphcast / 灾变甲路子写客户端 mixin + 服务端校验。
待拍板（文档 §7）：界名 / 五档档位与条件数字 / 救医生判定 A 新条件类型 还是 B 门卡变通 / 医生常驻基地与否 / 钥匙用新物品还是 mod 现成件 / 城市结构自制还是先用 the-lost-city-by-berezka、abandoned-city-buildings / 终章 boss 选型。
风险（文档 §6）：Sandevistan 的矿与机器人走 `#minecraft:is_overworld` 会刷进副本维度、机器人 raid 只认主世界、License 任务提 Warden/Wither 可能卡、医生绿宝石定价、90+ 新物品要进 `prices.json`。
补（2026-12-18 用户「界主没必要吧？谁家科技世界个人掌握世界规则」）：**霓虹界不设界主**——世界规则之钥「义体授权」改由首通救出的义体医生签发（不再是界主掉落）；终章霓虹塔的 boss 改称「主控核心 / 主控守卫」（城市主控的安全程序），击杀给四阶材料 + 主控核心，不产钥匙。已改策划书 §0 / §3 / §4 / 终章。
再补（2026-12-18 用户「要不钥匙改为副本奖励？」）：**义体授权改为 `cyber_clinic` 通关撤离结算发放的副本奖励**（首通必出、不走箱子概率；重刷照发，丢了能补）；医生不再签发，只管装/拆/执照。已改策划书 §4 / 难度 1。

### D-150 商店购买页列表重排：修「挤在一起 + 错位」
状态：`active`（2026-12-19 已实现、jar 已部署实例，**未进游戏目测**）
理由：用户 2026-12-19 报「商店商品列表 UI 需要优化，挤在一起了，还会错位」。根因（读 `ShopBuyScreen.java` 算出来的）：52 条货单 2 列 = 26 行塞进 126px 的 `LIST_H`，`rowHeight() = max(10, min(16, 126/26)) = 10` → 10px 行高放 16px 图标，每行图标上下叠 6px；选中高亮画在 `x-2 .. x+COL_WIDTH-2`（比图标/文字左移 2px），选中标记 `>` 画在 `x-7` = 列缝隙里/压左列高亮边缘；滚动箭头画在 `x=PANEL_W-14`，正好压右列价格数字。
落地：`ShopBuyScreen.java` 重排——行高固定 18（16 图标 + 上下各 1），`VISIBLE_ROWS=8`（一屏 8 行×2 列 = 16 项），`COL_WIDTH=132` 给右侧留 4px 独立滚动条轨道（`TRACK_AREA=10`），滚动条画轨道 + 滑块、点轨道上下半翻页；选中高亮画 `x..x+COL_WIDTH`，`>` 挪进列内 `x+1`（图标 `x+9`、名字 `x+28`）；底部布局改成 列表底 164 → 分隔线 168 → 数量条 y=172 → 合计/购买 y=194；面板仍 296×220。`entryAt` 按新几何重算。
验证：`build.sh` exit=0；`mcpack_economy-1.0.0.jar` md5 `78c0acfa18636a5d29df0432bf53dc5a` 已拷入实例 `mods/`（覆盖 `196a723b…`）；zipfile 21 个 class 无 0 字节、文件清单与旧 jar 逐一相同。
代价/待验：未进游戏目测（需开存档右键商店终端→「商店」：行距宽松、高亮框与图标左对齐、右侧滚动条不再压价格、滚轮/点轨道能翻到第 52 条）；一屏只显示 16 项，26 行要滚 18 行。

### D-151 商店货单调整：铁系 / 钻系取消解锁条件（直接可买），锄头移出货单
状态：`active`（2026-12-19 已改 `shop.json`、重编 jar 已部署实例，**未进游戏实测**）
理由：用户 2026-12-19 定「钻石和铁商品取消购买条件。锄头移出表」——难度 1/2 档撤离 3 次的解锁门槛去掉，铁锭/铁工具/铁甲/灯笼/钻石/钻石工具/钻石甲全部直接可买；锄头（iron_hoe / diamond_hoe）从货单删掉。
落地：`data/mcpack_economy/shop.json`——删 `minecraft:iron_hoe`（159）与 `minecraft:diamond_hoe`（1298）两条；铁系 10 条（iron_ingot / pickaxe / axe / shovel / helmet / chestplate / leggings / boots / lantern）+ 钻系 8 条（diamond / pickaxe / axe / shovel / helmet / chestplate / leggings / boots）的 `unlock` 字段全删；下界合金系 12 条 unlock 不动。货单 52 → 50 条。
验证：`build.sh` 编译 exit=0（既有警告）；`mcpack_economy-1.0.0.jar` md5 `a1ad010e72ce618a184b73ae74f6ece7`（58,838 字节）已部署实例 `mods/`（覆盖 `78c0acfa…`）；zipfile 核过 `shop.json` 50 条、无 iron_hoe / diamond_hoe、无 unlock 字段在铁/钻条目。游戏当时开着（javaw），**重启才生效**。
代价/待验：① 未进游戏看商店页（铁/钻条目直接显示可买、无锁定灰态）；② 锄头没了，玩家要锄只能自己合成或副本掉落；③ 下界合金系仍要难度 4 撤离 3 次解锁，和铁/钻的解锁口径不一致（用户没让改下界合金，没动）。

### D-153 义体出界口径：被动属性常驻、代价常驻、主动技走世界规则之钥
状态：`active`（2026-12-18 用户「义体改造带来的一部分属性提升允许享受吧，我都改造身体了」）
理由：给「改造身体」留回报（改造是真的换了肉体），同时保住世界规则之钥的作用（主动技进门）。
口径（已写进 `cyberpunk-world-plan.md` §5.1）：被动属性类改造跨世界常驻；Cyberware Load / Insanity / 赛博精神病条 / Mind 上限扣同样常驻；主动技（V / TAB 轮盘 / R / G / H / Injector）没戴钥匙被门吞；霓虹界副本里空槽也生效（`worldRule` 兜底，同灾变副本）；卸植入体只能回义体医生那。
待定：被动 / 主动的边界表（逐件植入体分；分不清的一律归主动锁）。
（编号说明：写下时 D-150、D-152 都被并行会话的条目占用，本条从 D-150 一路改到 D-153。）

### D-152 Sandevistan 6.2.1 全物品定价（281 件，天翼 xing4.1-preview 分批算 + 本地校对）
状态：`active`（2026-12-19 已定价并写进 `prices.json`（1009 → 1284，275 条非零），economy jar 未重编）
理由：用户 2026-12-19「每个物品逐个定价并且给出理由」，指定派给天翼 `xing4.1-preview`（profile 里的 `teleai` 供应商）省主会话 token；口径照 D-145（只存价值；回收 = 0.9、出售 = 1.1）。
做法：拆 jar 取 264 个 item + 17 个方块物品 = 281 件，连同配方 / 掉落 / 指南摘要，分 7 批直调 `https://api-maas.teleai.com.cn/v1/chat/completions`（`xing4.1-preview`，每批 17–59 件，`max_tokens` 24000）；一批 29 件 reasoning 撞 24000 上限截断，拆两半（各 29）重跑成功。模型逐件给 value + 中文理由。本地校对：
- 配方链重算（锚点 + 1.02–1.05 系数）：改 8 条明显对不上的（原值低于配方成本，或高于成本可合成套利）：`painel_solar` 550→210、`nucleo_computacional` 150→730、`micro_computador` 500→960、`componente_alta_precisao` 120→250、`turbina_eolica` 600→2120、`reciclador_sucata` 850→2320、`carregador_baterias` 1050→1900、`pigmento_dynalar` 30→45（蓝染料 36）
- 跨批档位：`reator_arc` I 6000 而 II/III/IV 3000/5000/8000 → 改 9500/15000/20000；`jetpack_4` 9000 < III 14000 → 22000
- 6 个刷怪蛋 0 价不进表；`chip` 75 低于配方价是价目表里 `gold_nugget = 945` 的旧 bug（facts 已记），按金粒真实 ≈17 算的
产出：`mcpack-agent/mcpack-dev/price-baseline/sandevistan-pricing.md`（281 行全表 + 每件理由，校对项标「校对」）、`sandevistan-values.json`（id→value/reason）、`apply_sandevistan_prices.py`（可重跑，备份 `prices.json.bak-before-sandevistan`）；`E:\Hermes_Program_WorkSpace\mcpack-dev\economy\src\main\resources\data\mcpack_economy\prices.json` 已并表 1284 条。
价格量级：Sandevistan I 9000 → IV 39000–43000（贴义体医生绿宝石价锚：load×3 颗、1 绿宝石 420 价值）；手臂/心/骨/神经/腿 4500–5000 → III 15000–17000；芯片 1500–2500 → III 6000–9000；眼/肺/肾上腺 1200–12000；皮肤 1200–12000；模块 300–1500；钢工具 230–1000 / 钛 350–1000 / 赛博 750–1800；材料 10–3000。
代价/待验：① economy jar 没重编（mod 还没装），装 Sandevistan 时一起重编部署；② 值大半是模型拍的、我按配方/档位校对过，没实测；③ 义体医生的绿宝石价只是量级锚（load<15 时 +20 颗），没逐件算 `ImplantCatalog.ripperdocPrice`；④ `sandevistan`（无后缀）= Apogee IV，做档位校验时当 t4 看。


### D-154 霓虹界详细策划 v1.0 + 天翼 xing4.1-preview 模拟游玩
状态：`active`（2026-12-18 用户「做详细规划吧，完了之后派个天翼的xing4.1pre（免费）模拟游玩过程，看看能不能联系起来」）
做法：`cyberpunk-world-plan.md` 从 v0.1 扩到 v1.0（5 档逐档尺寸/怪/箱/条件/产出、医生与 License 阶梯、常驻被动/主动锁边界表、玩家流程、落地清单）；把 v1.0 压成 1.6k token 提示词直调 teleai `xing4.1-preview`（`https://api-maas.teleai.com.cn/v1/chat/completions`，max_tokens 16000，97 秒，completion 14.5k 其中 reasoning 12.2k，答 3,921 字），让它单人推演打到终章并挑刺；原文 `scratch/neonworld/sim_answer.md`，摘要进策划书 §9。
模拟结论：链条大体接得上（clinic 首通→攒 t1 9000→License II→t2→License III→满配 III 档→tower，约 21–23 局；净入 clinic 1,200 / block 2,200 / market 3,800 / foundry 8,000 / tower 20,000 价值）；最重断点 = **License IV 要杀 Warden+Wither，霓虹界 5 个副本里没有 → t4 配方死锁**；其次：医生首通带走后重刷 clinic 的 RESCUE 条件不成立、绿宝石没来源、License 数量/门票/手术费没实数、`clinic_keycard`/`seringa`/`mainframe_core`/四阶材料没进 `prices.json`、钥匙重刷照发有印钞风险（若可回收）、tower 不限时 + 单人全损。
待拍板：License IV 改法（换成「tower 首通 + 时停累计」还是改杀 Wither）、医生重刷二选一（每次新的被囚医生 / 重刷改携带门卡）、医生收费绿宝石 vs 改废料零件、tower 限时改 90 分钟、钥匙只首通发还是重刷照发。


### D-155 童话界的方块质感走「光滑系」：陶瓦/混凝土/平滑石英/抛光皂石为主，粗纹理少用
状态：`active`（2026-12-18 用户口径）
理由：用户 2026-12-18：「没有更多光滑质感的办法了吗，感觉还不如使用原版的陶瓦质感好」——茶屋 v1 用的 `arts_and_crafts:pink_plaster`、`pink/white_terracotta_shingles`、`*_chalk`、`meadow:pine_planks/pine_log` 纹理都偏碎偏糙，花的是大面墙和屋顶，视觉噪声比原版陶瓦高。
口径：童话界结构的主材走光滑系——原版 `minecraft:white_terracotta` / `pink_terracotta`（墙、屋顶）、`minecraft:smooth_quartz`（地板、檐口）、`stripped_cherry_log` / `cherry_door`（柱、门）、`light_blue_stained_glass`（窗）；`arts_and_crafts:*_polished_soapstone` 当粉彩点缀（皂石有柔和云纹，比纯混凝土细腻）；木/布（`handcrafted` 长椅/坐垫、`lilis_pottery` 瓶、`herbalbrews` 茶壶）只当家具做对比。粗纹理（plaster / shingles / chalk / 原木）退出大面。观察：粉混凝土太艳、白混凝土太冷，不当大面主材。
落地：方块工坊新工程「童话茶屋·光滑版」550 块（白陶瓦墙、平滑石英地板+檐、粉陶瓦屋顶、去皮樱木角柱、淡蓝玻璃、樱木门，同款家具/花盆/彩皂石小径），截图 scratch `mr_magic/renders/bm_teahouse_smooth.png`，nbt 导 `E:\Hermes_Program_WorkSpace\mcpack-dev\fairytale-staging\teahouse-smooth.nbt`（3,468 B）。
代价/待验：只测了建筑观感，没进游戏；`polished_soapstone` 云纹在小块上表现如何还没单独看。

### D-156 原版价目审核：金粒链 bug / 花与染料 / 食物按饱食度 / 清假键
状态：`active`（2026-12-19 已写进 `prices.json`（1284 → 1261 条），economy jar 未重编）
理由：用户 2026-12-19「原版订过价的也需要审核，我发现很多不合理的东西」「比如染料和花，金粒和金锭」「原版食物也需要定价，根据饱食度」「不仅根据饱食度，还需要看配方和其他的：曲奇饼干不该比面包便宜；普通烤肉不应该比肩一样饱食度的满汉全席」「竹子为什么一个两块钱」。
落地（`mcpack-agent/mcpack-dev/price-baseline/apply_vanilla_audit.py` 幂等；备份 `prices.json.bak-before-vanilla-audit`；报告 `vanilla-price-audit.md`）：
- 金链：`gold_nugget` 945→17（根因：熔炼金工具→1 金粒的多选一配方被当成九件一起加）；`golden_carrot` 7566→156、`glistering_melon_slice` 7563→145、`golden_apple` 1210→1243；`honey_bottle` 492→17、`honey_block` 1952→68
- 花/染料：17 种小花 1→2、睡莲/粉红花瓣 10/8→2、火把花/瓶子草/孢子花 35→3、可可豆 10→2、仙人掌 4→2；16 色染料统一 2（原 3–36）；色系跟着摊平（染色羊毛 14、地毯 10、染色玻璃 5、玻璃板 2、陶瓦 28、带釉陶瓦 30、混凝土粉 2、床 47、蜡烛 49、旗帜 76）
- 食物 40 种全有价（补 16 种没进表的生/熟肉与炖菜）：价值 = max(N=2×饥饿+4×饱和, 配方成本)。面包 18→34、烤土豆 7→34、胡萝卜 6→20、南瓜派 28→35、兔肉煲 27→68；曲奇按用户口径 3→36（按饱食度只值 6，甜品+可可豆配方加成）；蜘蛛眼/河豚/热带鱼按酿造/收藏保留原锚
- 删 34 个假 `minecraft:*` 键（knightmetal_ingot / fiery_tears / maid_backpack_* / phantom_* / logs / wool 等 mod 物品/tag 被当原版物品）；竹子族（bamboo/bamboo_block/bamboo_chest_raft/bamboo_hanging_sign）归 0（木族 0 价、木棍本来 0）
代价/待验：① economy jar 未重编；② 食物普涨（面包 34、烤土豆 34、胡萝卜 20…）会抬高 WDA 箱子/食物 loot 的估值，raid 收入需实测/raid-log 对；③ 色系按染料 2 摊平是估算（混凝土粉 2 没逐色按配方）；④ 没审的：附魔台 1461 / 铁砧 2170 / 信标 4443 / 末影水晶 738 / 模板 850 / 唱片
补（2026-12-19 反编译 `Quests.build`）：上条写「License IV 要杀 Warden + Wither」错了——实际只有「杀 1 只 `minecraft:wither`」+ 杀机器人 30 + 交 `componente_alta_precisao`×8 + `nucleo_computacional`×6；Warden 只在台词里。License II = 杀机器人 10 + 钢锭16 + 改进件6 + 电容4；License III = 杀机器人 20 + 高精度6 + 计算核心2 + 冷却液4。必须改的只剩「凋灵要玩家自己召唤（灵魂沙+凋灵骷髅头）」→ 给引导或改任务。明细见 facts，策划书 §3.2 / §5 / §7 / §9 已改。

### D-157 木族回填低价（原木 4 / 木板 1 / 木棍 1 / 竹子 1）
状态：`active`（2026-12-19 已写进 `prices.json`，1261 → 1442 条；economy jar 未重编）
理由：用户 2026-12-19「木族允许有价，但是很低吧先」——D-063 把木族全砍 0 之后，木棍 / 竹子 / 木板都是 0，捡到一堆木头卖不掉。
落地：`mcpack-agent/mcpack-dev/price-baseline/wood-family-values.json` + `apply_wood_family.py`（备份 `prices.json.bak-before-wood`），214 条：
- 锚：原木 / 木 / 菌柄 / 菌核（含去皮）4（oak·spruce·birch·jungle·acacia·dark_oak·mangrove·cherry + crimson·warped）；竹子 1、竹块 4
- 推（按配方）：木板 1（竹板 2）、木棍 1、碗 1、木剑 3、木镐/斧 5、木铲 3、木锄 4、楼梯 2、台阶 1、门 2、活板门 3、栅栏 2、栅栏门 6、告示牌 3、船 5、运输船 13、箱子 8、工作台 4、桶 8、梯子 3、拉杆 1
- 带非木料按配方：书架 234、讲台 238、唱片机 596、蜂箱 111、营火 19、灵魂营火 20、绊线钩 37；原先残留的旧价（书架 246、讲台 254、唱片机 612、蜂箱 123、告示牌 41…）对齐新值
- 树苗 / 树叶仍 0 价
代价/待验：① 木炭 3 < 原木 4（烧木头做炭小亏，没套利），木炭提不提待定；② 火把 1、煤炭 19 没动；③ 整数取整的 1 价地板（3 木板 → 6 台阶 = 1/片）；④ 1.21.1 没 pale_oak，没加；⑤ economy jar 未重编



### D-158 霓虹界 1 号副本「废弃诊所」规划书 v1.0 出稿
状态：`active`（2026-12-18 用户「先做第一个副本，给规划书」）
落点：新文件 `knowledge/cyberpunk-dungeon-cyber_clinic-plan.md`——36×14×28 小诊所 / 15 分 / `kind: flat` / `difficulty 0` / `worldRule: cyberpunk`；8 只静态机器人（Drone×4、Zombie×3、Skeleton×1，`sandevistan:robo_*` 已核 id）+ 6 箱（门卡箱必出 `clinic_keycard`）；手术间铁门用门卡开；义体医生 `sandevistan:ripperdoc` 村民（`NoAI`+`Invulnerable` 拟）；新撤离条件 `RESCUE`（12 格内找到医生，达标后按 `COMPLETED_BY_DIM` 冻结）；撤离成功发 `dungeonmanager:cyber_license`（重刷照发、价值 0）；`world_rule_keys.json` 加 `cyberpunk`；终端左栏第 15 项。
v1 范围：结构 NBT + 池条 + 2 新物品 + RESCUE + 首通发钥匙 + Sandevistan 6.2.1 装包 + prices 并表；**Phase 2 才做** 门控 mixin 与医生回基地。验收清单见文档 §4。
待拍板（§5）：RESCUE 新条件 vs 门卡变通、医生 NoAI+无敌、钥匙重刷是否照发、36×14×28/6 箱/8 怪/15 分、医生回基地现在做否、门能否被挖开。
风险：带实体的 NBT 谁造（Archivox 导不了就方块工坊）、自定义 structure_set 能否被 FLAT 白名单读到、机器人数值未知。

### D-159 原版价目自洽补齐（木炭/火把/墨囊/红石机器等 13 条）
状态：`active`（2026-12-19 已写回 `prices.json`；**已重编并部署 economy jar**：`mcpack_economy-1.0.0.jar` 61,739 B md5 `108bc299ea9fb0b1e069af3bd595f7fd`，启动到主菜单日志 `prices loaded bundled: 1442 entries` / `shop catalog loaded bundled: 36 entries` / 无 ERROR）
理由：用户 2026-12-19「允许你的自洽改动」；D-156/D-157 之后残留的配方不自洽项清掉。
落地（直接改 `prices.json`，报告 `vanilla-price-audit.md` §7）：`charcoal` 3→5（原木 4 一次）、`torch` 1→2（木棍 1+木炭 5 ÷4）、`soul_torch` 6→3、`lantern` 69→65、`jack_o_lantern` 5→2；`ink_sac` 18→2、`glow_ink_sac` 18→2（黑染料 2 有来源了）、`dark_prismarine` 378→362；`armor_stand` 3→9、`grindstone` 3→7、`dropper` 84→28（圆石 0 价+红石 28）、`dispenser` 129→72（弓 42+红石 28）、`mossy_stone_bricks` 9→3。
有意保留：锻造模板 850（复制配方 7 钻 2533 是复制成本）、西瓜种子 3（D-145 种子 3–5）、竹块 4（木族锚宁低不高）、树苗/树叶 0 价。
- 代价/待验：① 已重编部署（见状态行；旧 jar 留 `mods/mcpack_economy-1.0.0.jar.bak1442`）；② 火把从 1 涨到 2（loot 表里火把价值翻倍，raid 收益略涨）；③ 墨囊/发光墨囊降到 2，黑染料 / 暗海晶石链变便宜；④ 游戏要重启才加载新 jar。

### D-160 军械商换对话 NPC（和骑士同一套 adm 对话）+ 自绘商品页，每样货一局限 2 件
状态：`active`（2026-12-19 已实现、jar 已部署；存档副本 quickplay 实测走通，商品页画面未目测）
理由：用户 2026-12-19 提「用骑士同样的技术，对话『结果这群蠢货根本不会使用武器』，打开商品页面，每样存货 2」——村民 UI 一屏 7 行、有滚动条、没有硬条数上限（facts 2026-12-19 条），但挂不上库存/限购也做不了别的形态，干脆换成自绘页面。
改法：
- `RaidMerchant`：商人实体换成和骑士同一套 `adm:dialogue_npc`（名字「军械商」、发光、关 AI 站着、永久存在、仍可挨打可死）；村庄中心那块区块 `getChunk` + `setChunkForced` 到维度被拆才放开（那块没玩家 ticket，不强制下一 tick 就被 UNLOADED_TO_CHUNK 收走）。对话 `dungeonmanager:quartermaster`（反射 `AdmDialogueApi.registerDialogue`）台词一句「结果这群蠢货根本不会使用武器」，选项「看看货」挂自定义 action `dungeonmanager:quartermaster_shop`（`AdmDialogueApi.registerActionType` + `java.lang.reflect.Proxy` 处理器）→ 记进待开名单、**下一 tick** 才开菜单（同一 tick 里 adm 还要发关窗/刷新包，立刻开会屏幕被盖回去）。
- 商品页：新 `QuartermasterMenu`（`MenuType dungeonmanager:quartermaster`，库存走 `ContainerData` 同步；按「购买」= `clickMenuButton(100+货号)` → `RaidMerchant.buy` 扣绿宝石/扣库存/发货）+ 客户端 `QuartermasterScreen`（280 宽单列 9 行：图标 / 名字 / 绿宝石价 / 存货 x/2；点行只选中、右下角「购买」才买，照 D-086 防误触；`isPauseScreen()` 覆写 false）。lang 加 `gui.dungeonmanager.qm_*` 9 条 zh/en。
- 库存：按副本维度 `Map<维度,int[]>`，`spawn` 时每样填 `STOCK_PER_ITEM = 2`；`RaidDimensionFactory.remove` 里 `RaidMerchant.forget` 放开强制区块 + 清库存；一局全队共享一份。
- 没装 adm 退回原版村民交易（NITWIT + 9 条绿宝石货单，maxUses 也改 2），RaidKnight 那套 fallback 口径。
验证：`build.sh` exit=0；`dungeon-manager-1.0.0.jar` 729,732 字节 md5 `2ebabd49393a621816b4ee444264e081` 已部署（临时 `/dungeon qm shop|buy` 测试命令测完已删、重编）；存档副本 `qmt-test` quickplay（`新的世界` 拷贝 + datapack 调度命令）：`quartermaster spawned at ... as dialogue npc (admNpc=true, 9 goods x 2 stock, chunk forced)` → `shop opened`（`menu=true`，当前 containerMenu 就是 QuartermasterMenu、客户端开界面没崩）→ 买 0 两次 `quartermaster sold magistuarmory:steel_shortsword ... stock now 1 / 0`、第三次不出 sold、聊天栏「这件卖完了」→ 买 8 `knight_chestplate` 8 绿宝石 stock 1、买 1 `steel_bastardsword` 4、买 3 `steel_zweihander` 7，库存数组逐次对上。
**踩到两个坑**：① `Screen.isPauseScreen()` 默认 true → 单机里一开商品页整合服就被暂停（日志 `Saving and pausing game...`），副本时钟跟着停；已覆写 false（顺带查出 economy 的 `ShopBuyScreen` 是 `extends Screen` 没覆写 `isPauseScreen()`，同样会停世界，记 open-questions 没动）；② `placeItemBackInInventory(stack)` 会把栈数量扣成 0，之后 `stack.getHoverName()` 变「空气」→ 买到提示成了「买到 空气」；名字改成发货前取（复测显示「买到 钢制短剑」）。
代价/待验：① 「每样 2 件」是**一局全队共享**（不是每人 2 件），要每人 2 件得把 key 改成（维度,玩家）；② 没进游戏亲眼看过商品页（行布局/图标/名字截断/「购买」灰态）、没真右键对话 NPC（mobInteract 自动开对话走 entity.getDialogueFile + 同一个 registerDialogue 机制，没在游戏里点过）、没真点「购买」按钮（走的是同一 clickMenuButton 入口的测试命令）；③ 商人站着不动（setNoAi）会挨打会死，真被打死这局就没店（原来也会死）；④ 对话里选项文案「看看货」「算了」是我写的，要改改 `RaidMerchant.DIALOGUE_JSON`。

### D-161 废弃诊所（临时副本）从终端左栏隐藏：`pool.json` 加 `hidden` 开关
状态：`active`（2026-12-19 已实现、jar 已部署、启动到主菜单加载通过 46 条 / 0 ERROR；终端界面未进游戏目测）
理由：用户 2026-12-19「隐藏诊所副本，然后 push」——`cyber_clinic` 是 2026-12-19 临时接进池子给用户进游戏看自己手改的结构用的（`pool.json` 里 story 写着「临时副本：废弃诊所（自由看地图用）」，difficulty 0 → 走 `individualPool()` 直接出现在终端左栏），现在不该再让它在终端里露出来。
改法（不删条目：`/dungeon test cyber_clinic` 还要靠 `RaidSpec.byId` 拿到 kind=flat / 限时 18000）：
- `RaidSpec` record 末尾加 `boolean hidden`（老 4 个简构造 / `byId` 默认 / 3 个 with* 都带过去，默认 false）
- `RaidPoolLoader.parse` 读 `hidden`（缺省 false）
- `RaidSpec.wdaPool() / assaultPool() / individualPool()` 和 `RaidTier.members()` 各加 `.filter(!hidden)` —— 终端左栏（`RaidPortalMenu.optionCount/startRaid` + `RaidPortalScreen.optionLabels/introLines` 都走这四个入口）自然看不到；`RaidSpec.POOL` 本身不动，`byId` / `/dungeon test` / `/dungeon status` 照旧
- `pool.json` 的 `cyber_clinic` 条目加 `"hidden": true`
验证：`build.sh` exit=0；`dungeon-manager-1.0.0.jar` 755,212 B md5 `de107a877d179cfec0dda319912de006` 已部署（覆盖 04:51 那版 `720ac5b5`），jar 内 pool.json 46 条、cyber_clinic 带 hidden=true、class 无 0 字节；`launch-instance.py` 起到主菜单 79 s，日志 `loaded bundled raid pool (46 entries)`、`dungeonmanager init`、0 ERROR，已杀进程。旧 jar 备份 `scratch/dungeon-manager-1.0.0.jar.bak-before-d161`。
代价/待验：① 没进游戏开终端看左栏（应只剩 5 个难度档 + 9 灾变 + 平原村庄，共 15 项，原来是 16 项含 `cyber_clinic`，它不再出现）；② `hidden` 只是「不在终端列出」，任何地方知道 id 的人仍可 `/dungeon test cyber_clinic` 进（测试期要的就是这个）；③ 以后诊所正式上线，把 `hidden` 去掉（或删字段）即可，不用改代码。

### D-162 守护协议修复：铁傀儡跨维度跟随主人（脱战后才传）＋ 一张协议只立一次约、立约后换「已立约」版
状态：`active`（2026-12-19 已实现、jar 已部署；存档副本 datapack 脚本实测「进别的维度 → 铁傀儡跟过来」通过，物品外观/脱战手感未进游戏目测）
理由：用户 2026-12-19 报三件——「进入副本后已经绑定的铁傀儡不见了」「铁傀儡需要在拉脱并且脱战之后传送到玩家附近」「一个契约只能绑定一次，绑定后契约要有变化」。
根因：`GuardianProtocol.tick` 原来写的是 `owner.level() != golem.level()` 就 `continue`（主人进副本铁傀儡留在主世界，看着就是没了）；物品是 `shrink(1)` 消耗，没有任何状态变化。
改法（`mcpack-dev/dungeon-manager`）：
- **跨维度**：`owner.level() != level` 时不再跳过——脱战就 `teleportNear(golem, owner)` 把铁傀儡传到主人身边（`Entity.teleportTo(ServerLevel…)` 跨维度走 `restoreFrom`，`saveWithoutId` 带 `NeoForgeData`，owner UUID 跟着过去；javap 核过 neoforge-21.1.268）。同维度「>16 格传送」也加上脱战门槛。
- **脱战判定** `inCombat(golem)`：有活目标、`tickCount - getLastHurtByMobTimestamp() < 60`、`tickCount - getLastHurtMobTimestamp() < 60`、`getRemainingPersistentAngerTime() > 0` 任一算没脱战 → 不抢路、不传送（原来只看 `getTarget()`）。
- **换维度兜底**：静态 `TRACKED` 记每只绑定铁傀儡最后位置（维度 + 坐标，2 分钟过期、重启清）；`ServerEvents.onPlayerChangedDimension` → `GuardianProtocol.onOwnerChangedDimension` 先 `from.getChunk(...)` 强制载回旧区块再 `from.getEntity(uuid)`（玩家一走旧区块可能马上卸载），脱战就传。**实测里这条没打日志**（`execute in … tp` 跨维度没走到这条事件），真正干活的是 tick 轮询——兜底留着。
- **维度拆除**：`RaidDimensionFactory.remove` 在拆之前调 `GuardianProtocol.evacuate(server, key)`——还留在副本维度里的绑定铁傀儡送回主人（主人不在线/也在本维度 → 主世界出生点），不看战斗状态。
- **落点**：`teleportNear` 从「两格空气」改三格（铁傀儡 2.7 格高）、尝试 12→16 次；另抽出 `teleportNear(golem, ServerLevel, origin)` 供没有玩家锚点的场合用。
- **契约**：新物品 `dungeonmanager:villager_guardian_protocol_bound`「村民的守护协议（已立约）」——模型 `models/item/villager_guardian_protocol_bound.json`（5 个元素：白纸板 `quartz_block_top` + 红章 `red_concrete` + 三行字 `gray_concrete`，全借原版贴图，display 抄 pair_link；离屏预览 `scratch/bound_protocol_preview.png` 看过）；`VillagerGuardianProtocolItem(props, bound)`：立约成功 → `stack.shrink(1)` + 发 1 张 bound 版（创造也换，去掉 `instabuild` 跳过）；bound 版右键铁傀儡 → 动作栏「这张协议已经立过约了」；创造页签也挂了。lang 4 新键 + 原 tooltip 加一句「一张协议只立一次约」（zh/en）。
验证：`build.sh` exit=0（54 条既有警告）；`dungeon-manager-1.0.0.jar` 760,284 B md5 `8e7ecc5a83afdf453af7558cb6acfdbf` 已部署（覆盖 `de107a87`，旧 jar 备份 `scratch/dungeon-manager-1.0.0.jar.bak-before-d162`），jar 内新模型/新 lang/新物品类在、无 0 字节 class；启动到主菜单 0 新 ERROR、日志里没有 `villager_guardian_protocol_bound` 的模型加载报错。
实测（存档副本 `guardian-test`，测完已删；`MC_GAME_EXTRA=--quickPlaySingleplayer guardian-test` + datapack `gtest` 按 tick 调度）：tick 20 `summon iron_golem {PlayerCreated:1b}` + `data modify entity @e[tag=gt,limit=1] NeoForgeData."dungeonmanager:guardian_owner" set from entity @p UUID`（tick 30 打出 `GT_OWNER_OK`）→ tick 40 末地 forceload → tick 60 `fill` 7×7 石台 + `tp @a` 到 `the_end (0.5,101,0.5)` → 日志 `guardian follow: golem 4fc4b2f8-… followed TestPlayer from minecraft:overworld to minecraft:the_end` → tick 200 `execute as @a at @s if entity @e[tag=gt,distance=..30]` 打出 `GT_GOLEM_NEAR_PLAYER`。
坑（测法）：`execute in <dim> if entity @e[tag=gt]` 在服务端控制台来源下不可靠（End / Nether / Overworld 三个都报 has），校验得用 `execute as @a at @s if entity @e[tag=gt,distance=..N]` 拿玩家当锚；`data modify … NeoForgeData` 用 `set from entity @p UUID` 能直接写绑定（int array 对得上 `hasUUID`）。
代价/待验：① 没在游戏里亲眼看右键立约后手里换「已立约」版的画面、bound 模型在 GUI 的观感、脱战 60 tick 余量的手感；② `onOwnerChangedDimension` 那条事件路径实测没触发（见上），跨维度靠 tick 轮询（0.5 秒内）；③ 跨维度传送是「旧实体移除 + 新实体 restoreFrom」（**2026-12-19 更正：新实体 UUID 不变**——`Entity.saveWithoutId` 写 `UUID`、`load` 读回，javap 核过；原记「UUID 会变（saveWithoutId 不带 UUID）」有误，`TRACKED`/别处按 UUID 记账不会断；但 `tickCount` 不落盘会清零，`lastHurtByMobTimestamp` 会带回 → `inCombat` 误判，见 open-questions「守护协议复查」）；绑定 NBT 照旧；④ 「脱战」里 `getRemainingPersistentAngerTime()>0` 是 NeutralMob 的怒气计时，玩家打自己铁傀儡会触发（20–40 秒不跟传）；⑤ 契约消耗逻辑对创造模式也生效（测试要用创造就得多拿几张）。


### D-163 渔夫小屋撤离条件改成「提交鱼 ×5（任意种类）」：撤离条件支持物品 tag（`#minecraft:fishes`）
状态：`active`（2026-12-19 已实现、jar 已部署；存档副本实测混合鱼计数通过：0/5 → 5/5）
理由：用户 2026-12-19 定「渔夫小屋撤离条件修改为五条鱼类，不局限于具体种类」。原条件是 `SUBMIT minecraft:cod ×5`（只认生鳕鱼），渔夫小屋箱里其它鱼不算。`#minecraft:fishes` 标签（1.21.1 原版，`data/minecraft/tags/item/fishes.json` 实测）含 cod / cooked_cod / salmon / cooked_salmon / pufferfish / tropical_fish 六种——生熟都算，最贴合「鱼类」口径。
落地：
- `RaidRequirement`（dungeon-manager）：`target` 以 `#` 开头 = 物品 tag；新增 `isTag()/targetId()/itemTag()/matches(ItemStack)/matchesItemId(String)`，`fullTarget()` 保留 `#`（`#fishes` 也补 `minecraft:`），`describe()` 日志写 `tag minecraft:fishes`，`targetName()` 走 lang `gui.dungeonmanager.tag.<ns>.<path>`（新增 `gui.dungeonmanager.tag.minecraft.fishes`：zh 鱼 / en Fish）。
- `RaidObjectives`：`rawProgress` 的计数 `countItem(player, req)` 和 `consume` 的提交扣除都改成 `req.matches(stack)`（tag 用 `stack.is(tag)`），非 tag 条件的匹配逻辑不变。
- `RaidStats.recordProgress`：tag 条件的 `have` 按 `outItems` 里属于该 tag 的件数合计。
- `pool.json` `fishing_hut`：`target` `minecraft:cod` → `#minecraft:fishes`，`count` 5 不变（6000 tick / 固定夜 18000 / 难度 2 不动）。
验证：`dungeon-manager-1.0.0.jar` 761,185 B md5 `c6b2fae934541e3b6c8cabf2eeec64f5` 已部署（构建 source 与上一版差异 = 本次三个类 + pool.json + 两个 lang）；存档副本 `d163-test` quickplay + datapack `d163` 实测：`/dungeon status` → `✘ 提交 鱼 0/5` → `give @a salmon 3` + `give @a tropical_fish 2` → `✔ 提交 鱼 5/5`（两种鱼混着、不是鳕鱼）；证据 `dungeon-manager/evidence/2026-12-19-d163-fishing-hut-tag.txt`。**未实测**：真从撤离舱读条扣掉 5 条混搭鱼（`consume` 与计数同一 `matches`，已走查）、终端/Chat 报幕里的「提交 鱼 × 5」文字画面。
代价/待办：① 数据包把 target 写成 `#` 开头就按 tag 匹配，写错 tag = 永远 0；② `RaidStats` 的 `submitted` 这条记的是 `#minecraft:fishes` 而不是具体物品 id（离线按价折算收益时得特判）；③ 标签含熟鱼，玩家若把钓来的鱼烤熟一样算。

### D-164 副本卡顿：掐掉 Distant Horizons 的远景世界生成（`PRE_EXISTING_ONLY` + 半径 4096→32 区块）
状态：`active`（2026-12-19 已改实例 `config/DistantHorizons.toml`，起主菜单加载通过；**未重启后进副本复测**）
理由：用户 2026-12-19 提「解决在副本中会卡顿的问题」。查上一局日志（`logs/2026-12-19-2.log.gz` + `debug-2.log.gz`，15:18–16:38）：整局 `Can't keep up!` 18 次，进每个新副本后 30–60 秒就报一次 `Running 2054–2864ms or ~40–57 ticks behind`（进本那一刻最大 5.8s）；同时每次开新副本维度 DH 都起 `DhClientServerLevel` + `WorldGenerationQueue`，`DH-World Gen Thread[1..4]` 挂着 Tectonic 的 mixin 不断在副本维度生成 LOD（debug 17 行，`15:58:20` 起）。根因：DH `chunkGeneratorMode = "FEATURES"`（自己按噪声算地形）+ `[server] maxGenerationRequestDistance = 4096`——**单位是区块**（javap 反查 `AbstractDhServerLevel`：`DhSectionPos.getChebyshevSignedBlockDistance(...)/16` 后跟 `Config.Server.maxGenerationRequestDistance` 比）→ 每个新副本都是全新维度、没有旧 LOD 缓存，等于每进一次本都要在 4096 区块半径里把 Tectonic 地形重算一遍。`ignoredDimensionCsv` 只管渲染，且只认精确维度 id（`dungeonmanager:raid_N` 动态 id 列不进去）。
改法（`config/DistantHorizons.toml`，备份 `DistantHorizons.toml.bak-before-d163-raidgen`）：① `[common.worldGenerator] chunkGeneratorMode` `"FEATURES"` → **`"PRE_EXISTING_ONLY"`**（只用真实已生成区块建 LOD，不再自己跑噪声世界生成、不再让 Tectonic 地形在 DH 世界生成线程里重算）；② `[server] maxGenerationRequestDistance` 4096 → **32**、`maxSyncOnLoadRequestDistance` 4096 → **32**、`realTimeUpdateDistanceRadiusInChunks` 256 → **32**（32 区块 = 512 格，覆盖最大副本边界半径 160 格）；`ignoredDimensionCsv = "minecraft:overworld"` 不动。
验证：起主菜单 108.7s、0 ERROR、`raid pool (46 entries)`、DH `Config initialised` + ignore overworld 正常；`config` 四值核过；前一天实测（D-163 的 `d163-test`）在 32 区块 cap 下 raid 期间 `DH-World Gen Thread` 0 行（同配置再切 PRE_EXISTING_ONLY）。**未做**：改完 PRE_EXISTING_ONLY 后进副本看画面/再看 `Can't keep up` 次数。
代价：DH 在副本里只有「走过/已生成区块」的远景（不是全图 FEATURES 远景）；想要更远先把 `chunkGeneratorMode` 改回 `FEATURES`（32 区块 cap 仍生效）或调大 32。主世界空岛照旧不渲染 DH。副产物：每个副本维度 `data/DistantHorizons.sqlite`（此前 4–24MB/局写盘）应明显变小。

### D-165 删除 Let's Do 系列模组（实例撤 5 个 jar + 6 个配置）
状态：`active`（2026-12-19 已从实例移除；staging 在 `mcpack-dev/letsdo-staging/`）
理由：用户 2026-12-19 定「删除let us do系列模组」。
落地：从 `D:\MC\.minecraft\versions\1.21.1-NeoForge_21.1.268\mods\` 移走 `letsdo-meadow-neoforge-1.4.12.jar`、`letsdo-farm_and_charm-neoforge-1.1.31.jar`、`letsdo-lilis_pottery-neoforge-1.0.3.jar`、`letsdo-herbalbrews-neoforge-1.1.4.jar`、`letsdo-foundation-neoforge-1.1.0.jar`（Foundation 是 Let's Do 系前置；Architectury 13.0.12 保留，Epic Knights 还要用）；同时移走 `config/` 的 `farm_and_charm-common.toml` / `farm_and_charm-startup.toml` / `foundation-common.toml` / `herbalbrews-common.toml` / `meadow-common.toml` / `meadow-startup.toml`。实例 `mods/` 57 → 52 个 jar。
保留：`handcrafted`、`arts_and_crafts`、`resourcefullib`、`jinxedlib`（不属 Let's Do 系）。
验证：起主菜单 108.7s、0 ERROR、无 letsdo/meadow 系模组名出现在 mod 列表引用里。
影响/待办：D-144 的「童话感方块 mod」里 Let's Do 三套（meadow 松木/家具、lilis_pottery 陶器、herbalbrews 茶具）现在不可用；`mcpack-dev/fairytale-staging/teahouse-smooth.nbt` 用到它们的方块需重做；目前池子里没有已部署结构或存档依赖这些方块（那几张茶屋 nbt 只在 staging、未进游戏/池子）。

### D-166 守护协议：协议外观重做＋绑定傀儡换样（主人名字/捧花）＋立约给铁傀儡编码（协议不消耗）＋手持协议按编码配对收回
状态：`active`（2026-12-19 已实现、jar 已部署、起主菜单 0 ERROR 加载过；**未进游戏实操**）

理由：用户 2026-12-19 定「村民守护协议修改外观，绑定铁傀儡前后样貌不一样，绑定时对铁傀儡编码且协议不会消失。被绑定的铁傀儡显示主人是谁。玩家手持协议右键收回协议绑定的铁傀儡，当玩家背包有多个协议时自动配对协议和铁傀儡并收回」——取代当天早先那版「右键收离主人最近 / 摸到的那只」的临时收走逻辑。

落地（`mcpack-dev/dungeon-manager`）：
- **协议外观**：`models/item/villager_guardian_protocol.json` 从 `item/generated`＋原版 paper 贴图 换成 5 元素契约模型：石英纸面（`quartz_block_top`）＋顶部卷轴轴（`quartz_pillar`）＋金印章（`gold_block`）＋两行墨字（`gray_concrete`），四张贴图在 1.21.1 版本 jar 里核过；已立约版（红印＋三行字，D-162）不动 → 两版一眼分得开。离屏预览 `scratch/protocol_preview.png`（Pillow 渲，金印像素 464 在右下）。display 抄 bound 版。
- **编码**：`GuardianProtocol.CODE_KEY = "dungeonmanager:guardian_code"`。立约时 `newCode(player)` 出 6 位号（100000–999999；避开玩家背包里已有已立约协议的号 + 他名下加载中绑定傀儡的号，最多试 64 次）→ 写进铁傀儡持久 NBT（`putInt`）＋写进协议物品 `CustomData.update(DataComponents.CUSTOM_DATA, boundStack, tag -> tag.putInt(...))`。**协议不消失**：未立约协议 `shrink(1)` 换出 1 张带同号的「已立约」版（背包满丢脚下），不是消耗掉。
- **绑定后样貌**（`applyBoundLook`：绑定瞬间 + 之后每 10 tick 维持，主人在线就打）：`setCustomName("entity.dungeonmanager.guardian_golem" = "%s 的守护傀儡")` + `setCustomNameVisible(true)`（头顶常显）；`offerFlower(true)` 且 `getOfferFlowerTick() < 300` 就续 → 常捧原版小红花（`IronGolemFlowerLayer` 只看 `getOfferFlowerTick() != 0`，纯服务端状态 + entity event 11，不用客户端代码/新贴图）。名字只在文本变了才写。
- **收回**：`VillagerGuardianProtocolItem.use()`（手持协议右键地面/空气）→ `recallAllPaired(player)`：遍历背包每一张「已立约」协议，按它自己的编码 `GuardianProtocol.recallByCode(server, player, code)` 找同主人同号傀儡（先扫 `level.getAllEntities()`，找不到再用 `TRACKED` 强载区块取）→ `discard()` + `TRACKED.remove`，那张协议槽位换回未立约版；**背包里多张协议时每张各自配对自己的傀儡**，一只对一只，没配到的协议原样不动。收回 0 只：已立约协议 → 动作栏「没有找到已立约的铁傀儡」，未立约协议 → `PASS`（两边用 `hasBoundProtocol` 判，客户端也一致）。对着自己已绑定的铁傀儡右键 → `recallGolem` 收它＋背包里同号协议换回未立约；别人的傀儡 →「这只铁傀儡的主人是别人」；已立约协议摸没立约的傀儡 →「这张协议已经立过约了」。
- **tooltip**：已立约协议第二行金边「契约编号 %s」（`item.dungeonmanager.villager_guardian_protocol_bound.code`）；未立约/已立约 tooltip 改了措辞（编号不消耗 / 右键收回）。lang zh/en 新增 2 键 + 改 4 条。
- 删掉旧的 `GuardianProtocol.recall(server, owner, preferred)` + `containsGolem`，换成 `recallByCode / recallGolem / discard / findOwnedByCode / newCode / codeOf(golem) / codeOf(stack) / writeCode`。

验证：`build.sh` exit=0（54 条既有警告）；`dungeon-manager-1.0.0.jar` 765,218 B md5 `f684fd73f6ec2869180aeb69e1fce0b4` 已拷入实例 `mods/`（覆盖 17:48 那版 `3f843252`，备份 `scratch/dungeon-manager-1.0.0.jar.bak-before-d166`；这一版源码含 D-163 渔夫小屋 tag 改动，等于把 D-163 的 jar 一起带上了）；jar 内两版模型 / 新 lang 键 / `GuardianProtocol.class` 含 `dungeonmanager:guardian_code` 读写 + `guardian recall` 日志 / `VillagerGuardianProtocolItem.class` 都核过；`launch-instance.py` 拉起实例到主菜单（19:28→19:29，65 s）`/ERROR` 0 条、无 `villager_guardian` 模型告警、`loaded bundled raid pool (46 entries)`，随后杀进程。

代价/待验：① 没进游戏真操作（未实测：右键立约换已立约 + 编号行、傀儡名字/花、手持右键收走、两张协议各对各傀儡）——**重启游戏后要测**；② 收回是 `discard()` 不带掉落，协议恢复未立约（「收进协议再放出来」要另存血量 NBT，用户没提，没做）；③ 6 位随机编号只避开自己背包 + 自己加载中傀儡，箱子里的协议撞号概率 ~1e-6；④ open-questions「守护协议复查」那三条旧 bug（inCombat tickCount 误判 / evacuate 只扫 ticking / 关服 purge 不 evacuate）这次没动；⑤ `use()` 对着可交互方块（箱子/门）不触发（原版 useOn 先吃），要对着空气/地面或傀儡。

### D-167 资本的镰刀（`capital_scythe`）接入：连片收羊毛/成熟作物、耐久 1000，价值 2500 / 商店 2750
状态：`active`（2026-12-19 已接入、jar 已部署、起主菜单 0 ERROR 加载过；**未进游戏真右键**）

理由：用户 2026-12-19 给压缩包 `capital-scythe-2026-12-19(1).zip`（另一会话做好的单独代码剥离：`CapitalScytheItem.java` + 模型 + patch + README）并定「将镰刀加入游戏并列入商店，注意价格的计算」。

落地（照包接，注释里包原写的 D-163 撞号 → 改 D-167）：
- 拷 `item/CapitalScytheItem.java`、`models/item/capital_scythe.json`（6 元素：深色木柄 + 金柄尾/金箍 + 三片铁刃，全借原版贴图 `dark_oak_planks/iron_block/gold_block`）；`DungeonManager.CAPITAL_SCYTHE = ITEMS.registerItem("capital_scythe", CapitalScytheItem::new, new Item.Properties().durability(1000))` + 进口 + 创造「工具与实用物品」页签 `event.accept(CAPITAL_SCYTHE)`；lang zh/en 加 `item.dungeonmanager.capital_scythe(.tooltip)`。
- 行为（包自带）：右键羊毛（`#minecraft:wool`）或成熟作物 → 六向 BFS 连片（不设块数上限/半径），逐块 `ServerPlayerGameMode.destroyBlock` 正常掉落/音效/过其它 mod 破坏拦截，每块 `hurtAndBreak(1)`（耐久 1000）；潜行不触发；未成熟/非目标方块 `PASS`。
- **价格（按 D-145 口径算）**：`prices.json` 加 `"dungeonmanager:capital_scythe": 2500`（价值；之前包里漏了这条 → 回收价会算 0、也进不了价目表）；商店买价 = **ceil(价值 × 1.1) = 2500×1.1 = 2750**（与现有 49 条货对照全表的 `ceil(val*1.1)` 规则一致：如 2600→2861、2000→2200），`shop.json` 在 `villager_guardian_protocol` 后面加 `{item: dungeonmanager:capital_scythe, price: 2750}`（无 unlock，永远可见）；玩家回收 = ceil(价值 × 0.9 × 剩余耐久比例) = 满耐久 2250、按耐久折（下限 5%）。

验证：`dungeon-manager` 与 `economy` 两个 `build.sh` 都 exit=0（54 / 6 警告）；`dungeon-manager-1.0.0.jar`（与守护协议改一起编的，md5 见 D-168）、`mcpack_economy-1.0.0.jar` 61,641 B md5 `3f2375ed33b9b1119eae9018366d70ce` 已拷入实例 `mods/`（备份 `scratch/*.bak-before-d167`）；起主菜单日志 `prices loaded bundled: 1443 entries`（1442+1）、`shop catalog loaded bundled: 37 entries`（可见货 36+1）、0 ERROR、无 `capital_scythe` 模型告警。

代价/待验：① 没在游戏里真右键过（进创造拿一把点麦田 / 羊毛堆）；② `#minecraft:wool` 标签在离线没绑，要在游戏里验；③ 回收价按耐久折——刚买未用的镰刀回收 2250（亏 500），打过的更少；④ 无配方（只能商店买 / 创造拿）。

### D-168 守护协议：收走改成「收进协议 / 再右键放出」（存血量与上限）＋修复查 3 个 bug＋重构
状态：`active`（2026-12-19 已实现、jar 已部署、起主菜单 0 ERROR 加载过；**未进游戏实操**）

理由：用户 2026-12-19 定「① 把 open-questions 里那三个 bug 也修了；② 收走是指存储在协议中，需要的时候对空气或地面右键再放出；③ 完成后检查村民守护协议相关代码，保证代码简单有效不会堆成屎山」。

落地（`mcpack-dev/dungeon-manager`，在 D-166 的编码配对基础上改）：
- **收进协议**（`GuardianProtocol.recallToProtocol`）：按物品 CUSTOM_DATA 里的编码找同主人同号傀儡 → 把 `health`（float）与 `MAX_HEALTH` 基数（double）写进协议 CUSTOM_DATA（key `dungeonmanager:guardian_stored_health` / `..._stored_max`，有 health 键 = 「存着」状态）→ `discard()` 移出世界（不带掉落）+ `TRACKED.remove` + 日志 `guardian recall: ... stored by`。
- **放出**（`releaseProtocol`）：`EntityType.IRON_GOLEM.create(level)` 在主人周围 3 格（先跳过主人那格，找不到才允许叠主人格）落点生成 → `setPlayerCreated(true)` + owner + code + `MAX_HEALTH` 基数按存的恢复 + `setHealth` 按存的（clamp 到上限、下限 1）+ `setPersistenceRequired` + `addFreshEntity` + `applyBoundLook`（名字/花）+ `TRACKED` 记账 → 协议清掉存储 key（编码保留）→ 日志 `guardian release: ... ({}/{} hp)`。周围放不下返回 false，协议保持存储态并提示「这里放不下铁傀儡」。
- **物品交互**（`VillagerGuardianProtocolItem`）：`use()`（手持协议右键地面/空气）—— 背包里**有**存储态协议 → 全部放出；**没有** → 把世界里配对的傀儡逐张收进各自协议（按编码，多张协议各对各的）；两种都没找到：已立约协议 →「没有找到已立约的铁傀儡」，未立约且背包无已立约协议 → `PASS`。对着自己的傀儡右键 → 收它，存进背包里同号那张协议。tooltip 按 `isStored` 切「收在协议里（右键放出）」那行，第二行金边编号不变。lang 加 `..._bound.stored` / `guardian_released` / `guardian_release_blocked`，改 `guardian_recalled` / `guardian_recall_none` / 两条 tooltip。
- **修 bug**（open-questions「守护协议复查」①-④，这条已从 open-questions 删）：① `inCombat` 换成 `recentHit(now, ts)`：`ts > 0 && now >= ts && now - ts < 60`（tickCount 不落盘、`HurtByTimestamp` 会带回来 → 旧戳 `ts > now` 不算「刚挨打」；`ts == 0` 也不算）→ 进本/读档后不再误判一直「在打架」；② `evacuate` 在扫 ticking 实体之后，再按 `TRACKED` 里属于这个维度的记录 `loadTracked`（强载区块 + `getEntity(uuid)` + 同号验证）捞卸载了的；③ `ServerEvents.purgePersistedRaidLevels` 在拆维度前补 `GuardianProtocol.evacuate(server, key)`（关服/退世界时绑定的傀儡不再随副本没）；④ `findSpotNear(..., skipOrigin)` 跳过 origin 那一格（不再跟主人叠住）。
- **重构**（清理 D-166 的一坨）：`findSpotNear` 抽出来给 `teleportNear` 和 `releaseProtocol` 共用；`loadTracked` 给 `onOwnerChangedDimension` / `findOwnedByCode` / `evacuate` 三处共用；`protocolTag(stack)` 统一读 CUSTOM_DATA（`codeOf(stack)` / `isStored(stack)` 都走它）；删 `recallByCode / recallGolem / discard` 旧方法、`handleGolem` 里 tick 外层已过滤的死分支；item 里 `boundProtocols(player)` 一个入口给 `use / recallGolem` 共用。

验证：`build.sh` exit=0（54 警告 0 错）；`dungeon-manager-1.0.0.jar` 770,856 B md5 `28b89711bf91c97686a917380f2cbe51` 已部署（备份 `scratch/dungeon-manager-1.0.0.jar.bak-before-d167`）；jar 内 `GuardianProtocol.class` 含 `guardian release` / `stored by` 日志串、lang 167 键、两版协议模型 + `capital_scythe` 模型在；起主菜单两次（19:55、19:58，各 ~70 s）`/ERROR` 0、`raid pool (46 entries)`、无守护协议/镰刀模型告警，每次测完杀进程。

代价/待验：① 没进游戏真操作：右键收进协议（血/上限是否还原、再右键放出、多张协议各对各、放不下提示）；② 放出的傀儡是新建实体、新 UUID（编码/主人/血量/上限/名字/花都在，`TRACKED` 重记）；③ 傀儡在副本里被留下且 `TRACKED` 过期（2 分钟没见）的釜底：`evacuate` 仍找不到（TRACKED 会被 prune）；④ 关服疏散依赖 `ServerStoppingEvent` 在 `stopServer()` 存档之前发（字节码核过顺序：`handleServerStopping` → 再 `stopServer` 存盘）；⑤ 存储态的协议丢掉 = 傀儡没了（设计如此）。

### D-169 商店加弓 / 弩 / 箭；守护协议剩余尾巴用户拍板「无所谓」（不再修）
状态：`active`（2026-12-19 已改 economy jar 并部署、起主菜单 0 ERROR 加载过；未进游戏看货单画面）

理由：用户 2026-12-19 定「修不了算了，傀儡没收走跟副本一起消失也无所谓，保证协议功能正常使用就行。另外在商店增加弓、弩和箭，记得定价」。→ D-168 代价③（`TRACKED` 过期后被落在副本里的傀儡 evacuation 捞不到）**接受不修**，守护协议代码不再动；只补商店三条货。

落地（`mcpack-dev/economy`，只改 `shop.json` 三条，价目表现成就有不用动）：
- `prices.json` 原值：`minecraft:bow` 42、`minecraft:crossbow` 142、`minecraft:arrow` 6 → 按 D-145 口径 商店买价 = **ceil(价值 × 1.1)**：**弓 47**（46.2→47）、**弩 157**（156.2→157）、**箭 7**（6.6→7）。回收照旧 ceil(价值 × 0.9)：弓 ~38 / 弩 ~128 / 箭 ~6（弓弩按剩余耐久折）。
- `shop.json` 插在铁系之后（`iron_boots` 与 `lantern` 之间），无 unlock 直接可见；货单 50 → 53 条（可见 37 → 40）。

验证：economy `build.sh` exit=0；`mcpack_economy-1.0.0.jar` 61,663 B md5 `31d51f72990e00f8542412bf56415098` 已拷入实例 `mods/`（备份 `scratch/mcpack_economy-1.0.0.jar.bak-before-d169`）；jar 内 `shop.json` goods 53 条、三条新货在；起主菜单 `prices loaded bundled: 1443 entries`、`shop catalog loaded bundled: 40 entries`、`/ERROR` 0，测完杀进程。dungeon-manager jar 没动（仍 `28b89711`）。

代价/待验：① 没进游戏看货单里三条新货的名字/价格/购买画面；② 箭一次只能买 1 支（购买页数量条 1 起）——要成组买得按数量条凑；③ 弓弩回收按耐久折（新弓回收 38、用过的更少）。

### D-170 霓虹界副本：关原版刷怪（noVanillaMobs）＋ 补刷 KILL 条件的 mod 怪 ＋ Cybernetics 中文名
状态：`active`（2026-12-20 已实现、jar 已部署、未进游戏实测）

理由：用户 2026-12-20 定：① cyberzombie / cyberskeleton 不叫僵尸/骷髅，按 mod 自带设定（死后尸体被残余义体驱动）定名「义体残躯」「残骸义体」；② 霓虹界副本维度要禁原版生物生成；③ lab 结构 jigsaw 权重太低（cyberzombie 5 个 piece 各 weight 1 / main 池总权重 251）拼不到怪，得补。

落地（`mcpack-dev/dungeon-manager`）：
- `RaidSpec` 加字段 `noVanillaMobs`（pool.json 同名 bool，默认 false）；`RaidDimensionFactory.create(..., kind, noVanillaMobs)`：噪声维度换一份 `disable_mob_generation=true` 的 `NoiseGeneratorSettings` 副本（`quiet()`），FLAT 维度换 `the_void` 群系（plains 会刷怪）。结构 NBT 实体 / 刷怪笼 / 命令刷的怪不受影响。**WDA 等靠自然刷怪的副本必须留 false**。
- 新类 `RaidSupplement.spawnFor(raid, spec, placement)`：进本（`RaidPreparation.enter`）时对撤离条件里 `KILL` 且非 `minecraft` 命名空间的实体，在结构外接盒里随机找「脚下可站+头两格空气」补刷到 `count + 3` 只，并 `setPersistenceRequired` + `finalizeSpawn(STRUCTURE)`。
- `pool.json`：`cyber_lab`、`cyber_clinic` 加 `"noVanillaMobs": true`。
- 汉化：`resourcepacks/cybernetics-zh_cn.zip`（pack_format 34）最小集——实体名 cyberzombie=义体残躯 / cyberskeleton=残骸义体 / ripper=义体医生 / smasher=重锤 + 手术舱/手术台/手术机器人/电脑/电脑机箱/服务器机柜/数据缓存/工程台/移植台/全息投影器；已加进 options.txt 的 resourcePacks。
- 构建：libs/ 之前丢失，已从 PCL libraries 重新拷回（`client-1.21.1-20240808.144430-srg.jar`→`mc-1.21.1-official-client.jar`、fancymodloader loader-4.0.45、sponge-mixin 0.16.4+mixin.0.8.7→改名 mixin-0.8.5、slf4j 2.0.9、brigadier 1.3.10、curios 9.6.1）。`build.sh` exit=0（56 警告 0 错）。

待验：进 `/dungeon test cyber_lab` 看补刷数量/位置是否在实验室内、原版刷怪是否真停（overworld kind）；FLAT（cyber_clinic）换 the_void 群系后画面/刷怪是否正常。

### D-171 原版价目补漏：双层大花 / 凋零玫瑰 / 开裂·破损铁砧 / 蜘蛛网（8 条）
状态：`active`（2026-12-20 已写进 `prices.json` 1443 → 1451 条，economy jar 已重编部署；未进游戏看）

理由：用户 2026-12-20 指出「破损铁砧、玫瑰花丛都没有价值，定价时候漏了东西」。根因：价目表靠「锚点 + 配方递归」生成，既没配方也没锚点的原版物品就不进表；D-156 审核只列了 17 种单层小花，漏了 4 种双层大花和凋零玫瑰；铁砧只给可合成的 `anvil` 推了价，`chipped_anvil` / `damaged_anvil` 没有配方所以没条目。
落地（`price-baseline/apply_vanilla_gaps.py` 幂等，备份 `prices.json.bak-before-vanilla-gaps`；报告 `vanilla-price-audit.md` §8）：
- `rose_bush` / `peony` / `lilac` / `sunflower` = **4**：配方 1 大花 → 2 染料，染料 2（D-156）→ 2×2。
- `wither_rose` = **3**：只合成 1 黑染料（2），但来源是凋灵 / 副本箱子，按稀有花 3 档（WDA 8 张表掉）。
- `chipped_anvil` = **1447**、`damaged_anvil` = **724**：`anvil` 2170 已自洽（3 铁块 630×3 + 4 铁锭 70×4）；每用一次 12% 降一档 → 三层剩余可用次数 25 / 16.7 / 8.3 = 3:2:1 → ceil(2170×2/3)、ceil(2170/3)。
- `cobweb` = **12**：无配方、WDA 26 张箱子表都掉；剑挖掉 1 弦（12），剪刀得方块本身 → 同弦价。
- 同批扫出但仍缺价、**未补**（留给用户定）：锁链甲四件（WDA 13–18 张表掉，没配方，得定和铁甲同价还是打折）、骷髅头 / 凋零骷髅头、海绵 / 湿海绵、试炼钥匙 / 不祥试炼钥匙 / 不祥之瓶、唱片、整类药水（`potion` / `splash_potion` / `lingering_potion` 靠物品 id 不能分效果，要单独设计）；另有大量「故意 0 价」的方块（圆石 / 石头 / 沙子 / 凝灰岩 / 混凝土 / 潜影盒 / 树苗树叶 / 黏土 / 雪）不是漏。
验证：economy `build.sh` exit=0；`mcpack_economy-1.0.0.jar` 61,784 B md5 `20b305180a636febd43f4246e591122d` 已拷入实例 `mods/`（备份 `scratch/mcpack_economy-1.0.0.jar.bak-before-d171` = 旧 jar md5 `e2772f…`，1442 条/50 货 滞后于源码的 D-167/D-169）；jar 内 prices 1451 条（8 条新值已核，含 capital_scythe 2500）、shop 53 条、无 0 字节 class。游戏当时没开（tasklist 无 java）。**未进游戏看**回收口 / 提示框 / 商店页数字。
代价/待验：① 提示框、回收口、商店页新数字没进游戏目测；② `cobweb` 12 让 WDA 箱子收益略涨（26 张表都有蜘蛛网）；③ 大花 4、凋零玫瑰 3 是我按染料链 / 稀有档定的，嫌不对一句话改；④ 重跑 `gen_prices.py` 后要再跑 `apply_vanilla_gaps.py`；⑤ 这次重编顺带把源码里已写好的 D-167 镰刀 2500、D-169 三货（弓 47 / 弩 157 / 箭 7）带进了实例 jar。

### D-172 霓虹界第二章：潜客藏身处（cyber_hideout）
状态：`active`（2026-12-20 已加 pool.json + lang、jar 已部署；未进游戏实测）

理由：用户 2026-12-20 说「往下做」——第一章（lab，入门拆机义体）之后接 Cybernetics 的网络潜客线。
落地：`pool.json` 加 `cyber_hideout` → 结构 `createcybernetics:netrunner_hideout_underground`（start_height -18 埋地下，12×6×7 单 piece）；`kind overworld`、`noVanillaMobs true`、`difficulty 0`、`durationTicks 36000`；撤离条件 KILL cyberzombie×6 + KILL cyberskeleton×2（结构里没怪，靠 D-170 补刷）+ CARRY `createcybernetics:quickhack_shard`×3（netrunning_gear/pc_tower 表有 quickhack shard）；lang 名「潜客藏身处」。详细见 `cyberpunk-dungeon-cyber_hideout-chapter2.md`。
待验：underground 变体在副本维度里的落点；小屋外接盒小，补刷可能塞不满（看日志 supplement only placed）。

### D-173 隔离 Cybernetics：去掉它的自然刷怪和钛矿（biome modifier）
状态：`active`（2026-12-20 已写进 dungeon-manager 资源并部署；未进游戏验证）

理由：用户 2026-12-20 说「你要隔离赛博朋克模组，阻止它的生物矿物机制什么的影响其他副本」。
落地：`data/dungeonmanager/neoforge/biome_modifier/` 三个 JSON（NeoForge BiomeModifier 的 REMOVE 阶段，晚于 ADD）：
- `isolate_cybernetics_remove_titanium_ore.json`：`neoforge:remove_features`，biomes `#minecraft:is_overworld`，features `createcybernetics:titaniumore_placed_key`，step underground_ores → 所有主世界群系不再长钛矿（主世界 + 所有 overworld kind 副本维度，包括我们自己的赛博副本）
- `isolate_cybernetics_remove_overworld_spawns.json`：`neoforge:remove_spawns`，`#minecraft:is_overworld` 去掉 `createcybernetics:cyberzombie` / `cyberskeleton` 的自然刷怪
- `isolate_cybernetics_remove_nether_spawns.json`：`remove_spawns`，soul_sand_valley / crimson_forest / warped_forest 去掉 hogboy / pigstrom / punklin
影响面：全局（同一套群系注册表，没法只针对某维度）；赛博副本里的怪靠 NBT + RaidSupplement 补刷不受影响，钛靠 lab 的 `chests/lab/common` 里的 `rawtitanium`（+ 拆机义体）兜。
未隔离的：Cybernetics 自己的结构（lab/data_center/ripper_clinic/netrunner_hideout）在主世界仍会按 biome tag 生成（副本维度有 RaidCuration 白名单所以不进别的副本）；它还有个自己的 cyberspace 维度（cyberdeck 入侵用）。

### D-174 霓虹界总因：总控中枢失控（终章霓虹塔/主控核心）
状态：`active`（2026-12-20 用户提出并采纳；已改 cyber_lab / cyber_hideout 的 story 并部署）

理由：用户 2026-12-20 提「失控义体设定成总控中枢失控」——给 Cybernetics 线一个总因，串起 1→终章：中枢（霓虹塔的 mainframe_core）失控后还在给全城义体下指令 → 死人身上的义体继续供电、残躯/残骸会动；实验室是它维护的实验体，潜客藏身处是它养的节点。
落地：pool.json 两条 story 加「中枢」——
- cyber_lab：「…中枢还在给它们下指令：死在这儿的人没被抬走，身上的义体还在替他们动。清掉它们，从撤离舱走。」
- cyber_hideout：「…数据可以拿，先问问看门的东西——它们听的不是潜客，是中枢。」
待定：终章（霓虹塔 + 主控核心 boss/物品）仍没做；mod 自己的 cyberbestiary 说的是「残余义体供能」，中枢是上位解释，不冲突。

### D-175 第二章改成自制结构：cyber_hideout（潜客藏身处）
状态：`active`（2026-12-20 已构建 NBT、worldgen、pool 改 flat、jar 已部署；未进游戏实测）

理由：用户 2026-12-20 说「第二章制作吧」。原版第二章借用 `createcybernetics:netrunner_hideout_underground`（12×6×7 单间，没怪，塞不下补刷）。
落地：`scratch/build_hideout.py`（nbtlib）生成 33×14×33 自制结构 `data/dungeonmanager/structure/cyber_hideout.nbt`：灰混凝土盒子楼（西入口 + 工作区 + 储藏区 + 服务器机房），容器挂 mod 战利品表（netrunning_gear×3、pc_tower×3、data_cache×3、lab/common×2），预置 cyberzombie×4 + cyberskeleton×1；新增 `worldgen/{structure,template_pool,structure_set}/cyber_hideout.json`；pool 里 cyber_hideout 改 `structure=dungeonmanager:cyber_hideout`、`kind=flat`，story 改「废弃机房…」。
关键坑：FLAT 维度 noVanillaMobs 用 the_void 群系（D-170）→ 结构 biomes 必须带 `minecraft:the_void`，否则 StructureSet 不登记 locate 不到；`cyber_clinic.json` 的 biomes 也补了 the_void。`server_tower_part` 有 part_index 0–11 不能单放；`titanium_clad_copper`/`computer_tower`/`computer` 要 facing 等属性。
详见 `cyberpunk-dungeon-cyber_hideout-chapter2.md`。

### D-176 修 D-173：biome_modifier remove_spawns 字段名是 entity_types（不是 entityTypes）
状态：`active`（2026-12-20 已改 JSON、重打 jar 部署）

2026-12-20 用户进世界报「数据包错误，世界无法加载」。latest.log：`Errors in registry neoforge:biome_modifier` → `No key entity_types in MapLike[...]`。NeoForge `neoforge:remove_spawns` 的 JSON 字段是 **`entity_types`**（snake_case），不是 record 组件名 entityTypes；`remove_features` 的 `features`/`steps` 没问题（那个文件解析通过了）。已改 `isolate_cybernetics_remove_overworld_spawns.json`、`isolate_cybernetics_remove_nether_spawns.json`，jar 重新部署。教训：改 biome_modifier 后至少看 latest.log 有没有 registry 解析错误。

### D-177 修 RaidPod 在 FLAT 副本里浮空 7 格（findBaseY 的 clamp 太狠）
状态：`active`（2026-12-20 改 RaidPod.findBaseY，jar 已部署；未进游戏复测）

2026-12-20 用户报「貌似卡地里面了」→ clarify 选「能看到建筑但它埋在地里/位置不对」。日志：cyber_hideout 副本里 pod 建在 (56,-53,16)，结构 bbox 33x14x33（x16..48, z0..32, y-63..-50），FLAT 世界地表 -61（getHeight=-60）。`RaidPod.findBaseY` 原 clamp `Math.max(h, minBuildHeight + FOUNDATION + 8)` = max(-60,-53) = -53 → 舱底被抬高 7 格浮空，从舱里看地面/建筑像埋在地里。改成 `minBuildHeight + FOUNDATION`（-61）→ 舱底 = -60，正好落在地表。
注意：之前 cyber_clinic（67 高）和 ctov 村庄测试时 pod 也在 -53，只是建筑高没暴露；改完后 FLAT 副本 pod 落在地表（-60）。

### D-178 药水按效果定价（同附魔思路）＋ 其余缺价原版掉落补齐（锁链甲 / 头颅 / 海绵 / 试炼钥匙 / 唱片 / 海龟鳞甲）
状态：`active`（2026-12-20 已实现、economy jar 已重编部署（md5 `21337e00…`）；离线探针跑过 `potionValue` 数值，**未进游戏实测**；同日两次追加：① 有害效果按进攻用途也计价；② 中性效果也计价（发光按原料）+ 收藏品方向价值）

理由：用户 2026-12-20 接 D-171 的漏价清单说「定价吧。药水要根据效果定价喔，类似附魔（wda好像会加多效果药剂）」。
落地（`mcpack-dev/economy`，`price-baseline/apply_vanilla_gaps.py` 扩成 D-171 + D-178 两段，幂等，备份 `prices.json.bak-before-vanilla-gaps`；报告 `vanilla-price-audit.md` §9）：
- **药水效果加价 `PriceTable.potionValue(stack)`**（与附魔 `enchantValue` 并列，`unitSell` 里 `value = lookup + enchanted + effects`）：读 `DataComponents.POTION_CONTENTS` 的 `getAllEffects()`（原版底药效果 + WDA `custom_effects` 一起算，所以多效果药剂有效）。每个效果 `权重(每分钟 I 级) × 等级 × 时长(分)` 加分（`instant_health` 这种瞬时效果按每级一次）；等级封顶 V 级（amp 4）、时长封顶 8 分钟（9600 tick）——WDA 有 jump_boost 80 / 15 分钟的恶搞药水，不封顶会爆。多效果乘协同 `1 + 0.15×(条数−1)`（和附魔同一个系数）；有有效效果再加地狱疣底价 28。药水箭效果 × 1/8（1 滞留药水兑 8 箭）。
- **权重表**（`PriceTable.POTION_EFFECT_MINUTE_VALUE`，按原版酿造原料价 ÷ 基础时长标定）：再生 560、力量 35、治疗 145/级、跳跃 32、防火 50、迅捷 2、夜视 50、隐身 70、水肺 20、缓降 90、吸收 80、抗性 100、急迫 30、生命提升 120、饱和 20、幸运 60、村庄英雄 2；**有害效果也按进攻用途计正价**（用户 2026-12-20 定「玩家可以用它进攻」）：伤害 185/级（治疗 145 + 发酵蛛眼 43）、缓慢 30/分（糖 4 + 发酵蛛眼 43 / 1.5 分）、虚弱 30/分（发酵蛛眼 43 / 1.5 分）、中毒 35/分（蜘蛛眼 28 / 45 秒）、凋零 60/分、漂浮 40/分、失明 / 黑暗 25/分、饥饿 / 挖掘疲劳 10/分、反胃 5/分、渗浆 / 寄生 / 织网 / 蓄风 10/分；**中性效果也计价**（用户「中性也计价。发光根据原料来吧，不祥可以触发袭击，有点用的」）：发光 1/分（发光墨囊 2 ÷ 3 分 ≈ 0.7，四舍五入）、不祥之兆 20/分（能触发袭击）、袭击之兆 20/分、试炼之兆 15/分（开不祥试炼）、厄运 2/分（收藏/恶作剧）——39 个原版效果全部有正权重。**收藏品 / 战利品方向价值**（用户「可以考虑收藏品战利品方向价值，比如山羊角」）：goat_horn 600、dragon_head 2000、sniffer_egg 1000、turtle_egg 150、armadillo_scute 140、wolf_armor 840（6 鳞甲）；23 种陶片 120/片（kisegi_sanctuary 考古等 loot）；flow / guster 旗帜图案 240（不祥宝库独占）、globe / piglin 120。
- **药水物品底价**（prices.json，效果再叠上去）：potion 3（玻璃瓶）、splash_potion 41（+火药 38）、lingering_potion 801（+龙息 760）、tipped_arrow 106（箭 6 + (瓶+火药+龙息)/8）。
- **其余缺价原版掉落**：锁链甲 = 铁甲价 × 护甲点比例（ArmorMaterials.CHAIN 2/5/6/2 vs IRON 3/6/8/3；铁甲 350/560/490/280）→ helmet 350 / chest 420 / legs 408 / boots 187；头颅 skeleton_skull 150、wither_skeleton_skull 450、zombie_head 120、creeper_head 150、piglin_head 150；sponge 200、wet_sponge 197（倒扣一次燃料 3）；trial_key 450、ominous_trial_key 900、ominous_bottle 200；18 张唱片 = 1620（照表里已有的 music_disc_5 = 1620 旧锚点）；`minecraft:scute` 是 1.21.1 改名后的废键（D-156 漏的）→ 删掉、补 `turtle_scute` 140 + `turtle_helmet` 700（5 鳞甲）。
- `prices.json` 1451 → 1488（+38、−1 废键 scute）→ **1521**（再 +33 收藏品：山羊角 / 龙头 / 嗅探兽蛋 / 海龟蛋 / 犰狳鳞甲 / 狼铠 6 件 + 4 个旗帜图案 + 23 种陶片）。
验证：economy `build.sh` exit=0；`mcpack_economy-1.0.0.jar` 64,253 B md5 `21337e00d223ba5a8735361dfcc2359a` 已拷入实例 `mods/`（备份 `scratch/mcpack_economy-1.0.0.jar.bak-before-d178-neutral` = 上一版 `bc0f0533…`；再往前 `bak-before-d178-harmful` = `bf784a2a`、`bak-before-d178` = D-171 那版 `20b30518`）；jar 内 prices 1521 条、shop 53 条、无 0 字节 class。离线探针 `scratch/PotionProbe.java`（喂空 LoadingModList + `Bootstrap.bootStrap()` + 加载 jar 的价目表，**实跑输出**）：
  - 力量 3:00 → value 136（回收 123，配方成本 3+28+105=136），强效力量 II/迅捷 II 同样 136（等级 × 时长互换，总量不变）；治疗 176、强效治疗 II 321；再生 0:45 451（回收 406）；再生 8:00 871；迅捷 37；**有害**：伤害药水 216（回收 195）、强效伤害 II 401、缓慢 / 虚弱 76、长缓慢 / 长虚弱 4:00 151、中毒 0:45 57（长 84）、喷溅伤害 254；
  - 喷溅治疗 214、滞留治疗 974；WDA「Tequila」（力量 II 90s + 反胃 + 瞬间伤害）478；WDA 吸收 III 2:00 + 治疗 934；WDA 跳跃提升 80（封顶 IV）+ 不祥之兆 4:00 → 246；WDA 防火 II 15:00（封顶 8:00）831；WDA 防火+力量+迅捷 1:00 三效果 144（含协同）；WDA 凋零 III 20:00（封顶 8:00）1951、漂浮 II 8:00 671、发光 5:00 36、不祥之兆 4:00 111、试炼之兆 4:00 91、厄运 3:00 37；
  - 药水箭（中毒）113、箭 6；锁链胸甲 420、骷髅头 150、海绵 200、试炼钥匙 450、唱片 11 1620；**收藏品**：山羊角 600（回收 540）、龙头 2000、嗅探兽蛋 1000、海龟蛋 150、犰狳鳞甲 140、狼铠 840、陶片 120、flow 旗帜图案 240；玫瑰花丛 4、开裂铁砧 1447、破损铁砧 724。
代价/待验：① 提示框 / 回收口 / 商店页数字**没进游戏目测**；② 权重、协同 15%、等级/时长封顶、地狱疣 +28 都是拍的（附魔那套同款拍法），调参改 `PriceTable` 常量重编；③ 现在 39 个效果全有正权重（有害按进攻用途、中性给小价：发光 1/分、厄运 2/分、不祥 / 袭击之兆 20/分、试炼之兆 15/分），只有完全没效果的水瓶 / 粗制药水值底价 3；④ `lingering_potion` 底价 801 让滞留药水回收 721 起步（来自表里龙息 760），可能偏高；⑤ 唱片 1620、山羊角 600、龙头 2000、陶片 120、旗帜图案 120–240 是照「收藏品 / 稀有掉落」拍的，贵了贱了一句话改；⑥ 重跑 `gen_prices.py` 后要再跑 `apply_vanilla_gaps.py`。

### D-179 server_tower 是多段方块：core + 12 个 server_tower_part（part_index 0..11）
状态：`active`（2026-12-20 cyber_hideout 机房重排并部署；未进游戏复测）

用户报机房里的 server_tower「没有实体、可以穿过、贴图乱闪」——只放 `createcybernetics:server_tower`（core）不行，它是多段方块：mod 自己 netrunner_hideout1 里是 core（facing west，nbt {Energy:0,Provisioned:1}）+ 12 个 `server_tower_part`（facing west, part_index 0..11）拼成 3×3×2 的塔。相对 core 的偏移（facing west）：y0: (+1,0,+1)=0,(+1,0,0)=1,(+1,0,-1)=2,(0,0,+1)=3,(0,0,-1)=4,(-1,0,0)=5；y+1: (+1,+1,+1)=6,(+1,+1,0)=7,(+1,+1,-1)=8,(0,+1,+1)=9,(0,+1,0)=10,(0,+1,-1)=11。
cyber_hideout 改成 18 座塔（cx 20/24/28 × cz 5/9/13/20/24/28，core y3），computer_tower/data_cache 挪到 x=30 一排。校验：core 18、part 216 = 18×12。

### D-180 残骸义体去弓：副本里改成无弓近战
状态：`active`（2026-12-20 新类 RaidCyberMobs + ServerEvents 挂 EntityJoinLevelEvent，jar 已部署；未进游戏复测）

用户 2026-12-20 说「骷髅还拿着弓，这不合理吧」。查 `CyberskeletonEntity`（extends Skeleton）：`populateDefaultEquipmentSlots -> forceBow()` 写死主手弓，`registerGoals/reassessWeaponGoal` 加 `CyberentityDynamicBowAttackGoal`（+ Sandevistan、PneumaticCalvesJump goal）。
落地：`RaidCyberMobs.onEntityJoin(mob, loadedFromDisk)`（只在副本维度里触发）：识别 `createcybernetics:cyberskeleton` → 清主手（dropChance 0）→ 移除类名含 `BowAttack` 的所有 goal（原版 BowAttackGoal + mod 的 CyberentityDynamicBowAttackGoal）→ 补 `MeleeAttackGoal(pm, 1.1, true)`（原版骷髅没近战 goal）→ 打日志 `cyberskeleton: stripped bow (...)`。mod 的 Sandevistan / 跳跃 goal 保留。

### D-181 请离 Sandevistan + 删后巷手术间；Cybernetics 汉化现状；改 lab 战利品；残骸义体臂炮远程
状态：`active`（2026-12-20 已改 jar 并部署；未进游戏复测）

用户 2026-12-20 四件事：
1. **手术间/后巷手术间（cyber_clinic）下线 + Sandevistan 请离**：删 `mods/sandevistan-6.2.1.jar`、`resourcepacks/sandevistan-zh_cn.zip`、options.txt 里那条；dungeonmanager 资源里删 `structure/cyber_clinic.nbt` + `worldgen/{structure,template_pool,structure_set}/cyber_clinic.json`，pool.json 删 `cyber_clinic`（48→47 条），lang 删 `gui.dungeonmanager.raid.cyber_clinic`。现在霓虹界只剩 cyber_lab、cyber_hideout。
2. **汉化**：Cybernetics 0.5.3 自带 `assets/createcybernetics/lang/zh_cn.json`（1154/1629 条，translation_authors=OrzMirror、MoFish）→ 有现成汉化，不用等百科；但里面 cyberzombie=改造僵尸、cyberskeleton=改造骷髅 → 由我们的 `resourcepacks/cybernetics-zh_cn.zip` 覆盖成义体残躯/残骸义体（资源包在 mod_resources 之后，优先级高）。缺 475 条（长文本/提示）。
3. **战利品铁矿**：`createcybernetics:chests/lab/common` pool3（70%）有 raw_iron/raw_copper/raw_gold/coal/lapis/diamond/emerald。在 dungeonmanager jar 里放同名 `data/createcybernetics/loot_table/chests/lab/common.json` 覆盖：删掉那 7 种原版矿，rawtitanium 权重 10→24，保留 redstone，新增 crushedtitanium(10)、titaniumnugget(12)。（靠 mod 包顺序 dungeonmanager 在 createcybernetics 后，覆盖是否生效待进游戏看）
4. **残骸义体远程**：`RaidCyberMobs` 加 `ArmCannonGoal`（priority 2，只占 LOOK flag）：目标 16 格内 + 有视线 → 每 45–65 tick 朝目标打一发 `createcybernetics:nugget_projectile`（ArmCannon 的弹丸，有伤害，item 设 iron_nugget）。近战 MeleeAttackGoal 保留。不再拿弓。

### D-182 README / AGENTS 的项目一句话改回「我的空岛通万界」主线口径
状态：`active`（2026-12-20 已改 README.md 标题与简介、mcpack-agent/AGENTS.md 项目一句话）
理由：用户 2026-12-20 指出「mcpack — 奇幻 boss × 搜打撤」这个介绍过时了，新理念早说过——即 D-123 的「我的空岛通万界」：空岛是家、一扇门通一界，每一界自己的世界观、规则、力量体系、自家小兵与界主，副本按章节串成故事线、战力逐章递进；搜打撤只是每局的玩法骨架，不是标题的全部。旧标题的「奇幻 boss」也不准（WDA 副本无 boss、霓虹界不设界主）。
代价：README 简介里的「自家小兵与界主」是通用口径，霓虹界无界主属例外（D-149/D-147 策划书里已写）；目录树同批更新（六个 mod / 子目录位置修正）。

### D-183 Cybernetics 汉化补全：514 条缺的译进 cybernetics-zh_cn.zip
状态：`active`（2026-12-20 已重打资源包并放进实例 resourcepacks + Downloads；未进游戏看）

mod 自带 zh_cn 1154/1629（OrzMirror、MoFish），缺 514 条（item 175、gui 77、tooltip 70、microprogram 46、message 37、macroprogram 34、config 21、hud 15、block 13、screen 10、jei 9…）。脚本 `scratch/build_zh_cn_pack.py` 里手写全部 514 条译文（含 microprogram/macroprogram 名称与描述、quickhack IDE 界面、导航数据库、赛博空间消息、tooltips、surgery warnings、config 项、长文 quickhack_tutorial.text 整篇），合并原 16 条改名覆盖 → 527 条写进 `assets/createcybernetics/lang/zh_cn.json`；资源包 pack_format 34，options.txt 已开（在 mod_resources 之后，覆盖 mod 自带同名 key）。
校验：与 missing_zh.json 对照，未覆盖 0 条；zip 527 条，cyberzombie=义体残躯 / cyberskeleton=残骸义体。

### D-184 商店上 8 种药水 + 商品简介面板；shop.json 加 potion 字段；ShopBuyScreen 覆写 isPauseScreen
状态：`active`（2026-12-20 已实现、economy jar 已重编部署 md5 `c4d655337acb414ba96348098904ca05`、起主菜单加载通过；离线探针实跑；**未进游戏看画面**）

用户 2026-12-20：药水清单「批准了」，另提「点击商品需要显示商品简介，比如连接石，新手不知道怎么用，不会买」。

- **药水 8 条**（买价 = D-178 效果价值 × 1.1，插在箭后面，shop.json 53 → 61 条）：治疗 II 354（价值 321）、喷溅治疗 II 395（359）、力量 II 1:30 150（136）、迅捷 II 1:30 41（37）、防火 8:00 475（431）、夜视 8:00 475（431）、水肺 8:00 211（191）、缓降 4:00 431（391）。没上的：伤害 442、再生 497 起、隐身 266、缓慢/虚弱/中毒 76。
- **shop.json 加可选 `"potion": "<药水 id>"`**：药水靠组件分效果，只给物品 id 出来是水瓶。`ShopCatalog.Entry` 加 `potionId`，`stack()` 走 `PotionContents.createItemStack(item, BuiltInRegistries.POTION.getHolder(prl))`，查不到就打 warn 退回普通物品。药水不堆叠 → 一次买一瓶。
- **商品简介面板**：`ShopBuyScreen` 列表一屏 8 → 6 行，列表下方加 32px 简介框（3 行，`font.split` 折行），只画选中项；键 `gui.mcpack_economy.desc.<命名空间>.<路径>`（药水再拼效果 path，如 `gui.mcpack_economy.desc.minecraft.potion.strong_healing`），`ShopCatalog.descriptionKey(index)` 生成，lang 缺键不画。zh_cn / en_us 各补 61 条简介（联结石、引魂灯、保险匣、守护协议、镰刀、RS 套、发电机……全写了）。面板仍 296×220，数量条 y172、购买 y194 不动。
- 同批修 `ShopBuyScreen.isPauseScreen()` → false（D-160 记的「单机开商店停表」缺口）。
- 验证：`build.sh` exit=0；jar 72,431 B md5 见上已部署（⚠ 另一会话 07:01 改的 prices.json（1868 条）+ PriceTable 也在这次重编里）；离线探针 `scratch/ShopProbe.java` 实跑输出：可见货 48（61 − 13 条下界合金未解锁）、8 条药水 `effects=1`、`value=321/359/136/37/431/431/191/391`、`calcBuy` 与 shop 价逐条相等、61 条简介键全有；起主菜单（pid 33028）日志 `prices loaded bundled: 1868 entries`、`shop catalog loaded bundled: 48 entries`、0 ERROR，已杀进程。
- 代价/待验：① 没进游戏目测（6 行列表 + 3 行简介框的行距字宽、药水图标/名字、点购买、简介折行）；② 原版 1.21.1 药水名不带等级/时长（strong_healing 显示也叫「治疗药水」），等级时长靠简介；③ 一次买一瓶，批量得点多次；④ 回收仍按 D-145（价值 × 0.9），药水买回再卖亏差价。

### D-185 CityWorld ReForged 7.7.1 + CityWorld: Cyberpunk 1.0.1 装进实例看地图；风格拆解出稿
状态：`active`（2026-12-20 两个 jar 已装实例 mods/（65 项）；试验存档 `cityworld-show` 留实例 saves/；风格文档出稿；**去留待用户定**）

用户 2026-12-20 提「构建包，让我看看 CityWorld: Cyberpunk 地图什么样」→ 装好并生成了一局给用户进去看，用户看完评「地图很强」，问能不能学它的建筑风格。

- 两个 jar 从 GitHub release 下（本机走 `api.github.com/.../releases/assets/<id>` + `Accept: application/octet-stream`；`github.com` 直连被 reset）：`cityworld-7.7.1+mc1.21.1.jar`（3,411,191 B，sha256 `c07c282…`，md5 `40a60b7b5a274e050cf6e72e57fbac01`，modid `cityworld`）、`cityworld_cyberpunk-1.0.1+mc1.21.1.jar`（8,171,581 B，sha256 `a9ab787…`，md5 `10c806a55770974f9f2044c6d5451975`，modid `cityworld_cyberpunk`，required 依赖 `cityworld [7.5,)`）。都 GPL-3.0-only。staging：`mcpack-dev/cityworld-staging/`（两个 jar 副本，别入库）。
- 生成试验世界：不动原存档，复制 `新的世界` → `saves/cityworld-show`，只留 `level.dat` 然后改它——`WorldGenSettings.dimensions.minecraft:overworld.generator` 换成 preset `data/cityworld_cyberpunk/worldgen/world_preset/cyberpunk.json` 那套：`{type: cityworld:city, made_with: 75, settings: cityworld_cyberpunk:cyberpunk, style: modern, biome_source: {type: cityworld:climate}}`，seed 20261220，`GameType=1`(创造)、`Difficulty=0`、`allowCommands=1`、spawn (0,100,0)；nether/end 保留原 skyblock 生成器。`launch-instance.py` 带 `MC_GAME_EXTRA="--quickPlaySingleplayer cityworld-show"` 进世界，日志 `CityWorld: no mod supplies #cityworld:...` 一堆 fallback 提示（`#cityworld:fittings` 标签没供应商时就回退原版方块，正常）、无崩溃；进世界后是楼里/地下，传送到路面外围后是成片赛博城（霓虹招牌、广告牌、消防梯、售货机、飞车）。用户随后自己进去看了。
- 风格拆解（文档 `knowledge/cityworld-cyberpunk-style.md` + 色板页 `cityworld-cyberpunk-palette.html` 85 个贴图）：它的好看来自可写成表的规则——5 条自定建筑定义（corporate_pyramid / corporate_spire / executive_apartments / megabuilding / market_square）每条 = 体量 + 立面语法（层高 4–5、底层 6–8、inset 1–2、across 窗带 wg/wgg/wwgg、up band/sill/glass、taper、屋顶 flat/edged + helipad/skylight/conditioners/antennas/tile）+ 材质槽表（wall/window/trim/floor/roof/foundation/post/door/stairs）+ 室内布局；160 个方块（路面/面板/玻璃/7 色霓虹+闪烁版/立面附着/消防梯/街具/围栏/家具）；241 条 spawn 规则 + 67 个 NBT 道具模板（全息猫 12×23×7、飞艇 19×12×11、屋顶广告牌 6×5×2、kiosk 1–3 宽、消防梯 6×4×2 等）；world_settings 区配比 highrise11/midrise18/lowrise13/industrial7/municipal2/neighborhood2/shopping6/farm1、marketStreets 0.2、boulevards 0.15、maxBuildingFloors 60、streetVehicles 10。
- 可用性：方块已在实例可用，可直接写进我们自己的 NBT（英文名、无 zh_cn 要自补 lang）；美术（art/ 贴图/招牌/广告/车模型）同为 GPL-3.0，拷进我们自己 mod 就要 GPL 兼容发布，只装 mod 引用方块不触发。
- 代价/待验：① 两个 jar 留不留包（用户未拍板）——留着会把 160 方块/配方/创造页签/Create World 世界类型列表一起带进来，跟空岛主线不冲突；② 没量生成耗时分/内存/和 Tectonic/DH 同开；③ 没用这套方块搭样板间；④ `cityworld-show` 存档 69MB+ 占实例 saves，用户不要可直接删。

### D-186 CityWorld 世界设置开关：地下水道战利品箱（已做 datapack）/ 居民实体列表（可行，待做）
状态：`active`（2026-12-20；sewer 数据包已进 `cityworld-show` 并启用，未下井实巡；居民替换未动）
理由：用户 2026-12-20 问「可以禁用地下水系统的战利品箱生成吗」「城市里的村民我不喜欢，可以替换成那种 npc 吗，另外会还手」。
- 地下水道战利品箱走 `world_settings.treasures`：`treasuresInSewers:false` + `spawnersInSewers:false` + `oddsOfTreasureInSewers:0.0`（`RoadLot.generateTreat` 判这两个字段）。datapack registry 覆盖要整份文件：`data/cityworld_cyberpunk/cityworld/world_settings/cyberpunk.json` = mod 原文件 + `treasures` 块。已在 `saves/cityworld-show/datapacks/cw_cyber_no_sewer_loot/` 做好（源 `mcpack-dev/cityworld-staging/datapack-sewer-no-loot/`，pack_format 48）；开过一次世界：日志无 world_settings 解析错、`level.dat` DataPacks.Enabled 含 `file/cw_cyber_no_sewer_loot`。
- 居民：`SpawnProvider` 的 `itemsEntities_Goodies` 写死 10× `minecraft:villager`；世界设置 `mobs.goodies` 可整表覆盖（`append:false` 默认）成任意实体 id（`adm:dialogue_npc` 可），非村民实体不走进 `instanceof Villager` 的就业/起名分支。`adm:dialogue_npc` 的 `NpcCombatProfile.policy = RETALIATE` 就是被打还手；模板 JSON 在 `config/adm-dialogues/npc_templates/`，CityWorld 生成不带 NBT → 要套模板得加 `EntityJoinLevelEvent` 钩子。街区售货摊/商店里的村民不在 goodies 里（`shop_kind`/结构室内）还是村民，要一起换得同一钩子处理。
- 待定：居民换 `adm:dialogue_npc` 还是别的实体；是否真的动手改（要改 dungeonmanager 加事件）；数据包放存档还是放全局（pack 级）。

### D-187 守护协议立约/收回修复 + 绑定铁傀儡卡墙免伤
状态：`active`（2026-12-20 已实现并入部署 jar；未进游戏实测）
用户报「立约后协议消失，没出现已立约的协议，更别说收起来；铁傀儡传送卡墙掉血，允许取消卡墙掉血加强它」。
根因：`Player.interactOn` 在 `interactLivingEntity` 返回 consumesAction 后会检查手里原 stack 是否为空，为空就 `setItemInHand(EMPTY)`；我们 `shrink(1)` 后 `Inventory.add(boundStack)` 通常正好放回同一格，随后被 EMPTY 覆盖 → 协议凭空消失，D-166/D-168 收回链路本身没问题（只是没物品可收）。修法：`VillagerGuardianProtocolItem.handOverBoundProtocol`——手里多张时照常 add；最后一张则 `server.execute(...)` 等交互收尾后再处理（手空则 `setItemInHand`，否则进背包/掉脚边 + 动作栏提示）。另加 `inCombat` 落点优化（`scanSpotNear` 查 3 格高碰撞箱），新增 `GuardianDamageEvents` 取消已绑定铁傀儡的 `in_wall` 伤害。代价：未实测 `server.execute` 时机、观感；对着箱子等交互方块右键不触发放出（照旧）。

### D-188 世界观隔离：Cybernetics 越界拦截 + Arts & Crafts 白垩岩移除 + 审计
状态：`active`（2026-12-20 已实现并入部署 jar；起服加载过，未实机复测）
根因：Cybernetics 两个 `EntityJoinLevelEvent` 监听（`SpawnHijackHandler` / `VanillaMobReplacementHandler`）不看维度，把各维度原版僵尸/骷髅换 cyberzombie/cyberskeleton；322 条实体 `loot_modifiers/bodypart_*` 给所有生物掉义体部件。白垩岩是 Arts & Crafts 的 `chalk_patch`/`shore_chalk_patch` 等 9 个 biome_modifier 注入 `#minecraft:is_overworld`（WDA 副本复用 overworld 群系源所以长了出来）。
落地：新 `isolation/WorldIsolationEvents`（HIGHEST 给非霓虹维度的僵尸/骷髅置 `cc_no_hijack`+spawnType COMMAND；LOWEST 兜底取消非霓虹副本的 cyber 怪并补回原版；`LivingDropsEvent` 非霓虹副本清 `createcybernetics:*` 掉落；`MixinRandomizableContainer` 开箱后清 cyber 物品）+ `Mixin(Mob)` accessor `MobSpawnTypeAccessor`。新增 4 个 `neoforge:remove_features` biome_modifier 对 `#minecraft:is_overworld` 全部移除 Arts&Crafts 世界生成（chalk/shore_chalk/cork_tree/gypsum/soapstone/4×pietraforte）。审计脚本 `mcpack-dev/tools/isolation_audit.py`（实例 mods 扫描：biome_modifier 仅 A&C/Cybernetics/Cataclysm/Architectury，loot modifier 仅 Cybernetics/A&C，实体替换只有 Cybernetics）。`RaidPreparation` 里把 `RaidObjectives.bind` 提前到建维度后：准备期结构生成时实体 join 也认得出霓虹副本（不然隔离误把赛博怪当非霓虹）。代价：主世界 cyber 自然替换也一并禁掉；cyber 箱子 modifier 对灾变 simple_dungeon/end_city 表仍注入 → 由开箱清理兜底（非霓虹副本）。

### D-189 终端三列「系列选择」；WDA 除难度 1 外单列自选；删渔夫小屋
状态：`active`（2026-12-20 已实现并入部署 jar；未进游戏目测）
用户定「WDA 除难度 1 都拆分不再随机、删渔夫小屋、终端最左加选系列」。落地：新 `RaidSeries`（WDA / 灾变 / 霓虹界；按 `worldRule=cataclysm` / structure 命名空间 `createcybernetics` 或 id 前缀 `cyber_` / 其余推导，无硬编码名单）。WDA 列表 = 难度 1 档保留随机 + 难度 2–5/袭击副本逐个单列；灾变 9 单列；霓虹 2 单列。按钮 id：选条目 `100+全局序号`、选系列 `200+枚举序号`；服务端只存 selected 全局序号，两边同一份 POOL 算。布局 272×236：系列列 46 宽 / 中列 80 宽可滚 / 右栏 110 宽折行；池子 47→46（删 `fishing_hut` 及 lang 键）。代价：未目测按钮/中文截断；Screen 重开丢选中沿用旧行为。

### D-190 通用副本入口辅助：地下结构打竖井+标记柱，水淹入口排干密封
状态：`active`（2026-12-20 已实现并入部署 jar；实测 cyber_lab 走 CityWorld 时 `entrance aid: skipped（top 65=surface）`，水患路径未实测）
新 `dimension/RaidEntranceAid`：只对 overworld 类生效（NETHER/END/纯 FlatLevelSource 跳过并日志）。在 `RaidPod.build` 之后调用：结构 `bbox.maxY < surfaceY-1` 且中心柱没有直通空气柱 → 判定埋地；从 bbox 中心与舱同 z 轴挖 1×1 梯子竖井到地表，3×3 石壳、每 5 格海晶灯、井口 3×3 磨制石沿 + 4 格高荧光/海晶标记柱，再横向 1×2 短通道接结构顶部空腔。检测到流体则：井段石壳密封、地表 5×5 干平台、从平台到舱侧铺 3 宽石栈桥（只替换水/空气），入口空腔 3×3 抽水+外壳石头防回流；舱体 AABB 与结构原有固体不动。`RaidPlacement.Result` 加 `BoundingBox box` 传下去；传送后/拆维度释放强制区块。

### D-191 霓虹界副本背景改用 CityWorld: Cyberpunk 生成器（codec 运行时解析 + 回退）
状态：`active`（2026-12-20 已实现并入部署 jar；quickplay 实测 `cyber_lab` 用上 CityWorld：`city background ready: CityWorldChunkGenerator (settings dungeonmanager:cyber_raid, biome source CityWorldClimateBiomeSource, biomes 53)` → 创建维度 → locate/建舱/进本成功；cyber_hideout 因测试存档玩家死亡没走完，未实测）
新 `dimension/RaidCityBackground.create()` 用 `ChunkGenerator.CODEC.parse(RegistryOps, json)` 解析 `{type:cityworld:city, made_with:75, settings:dungeonmanager:cyber_raid, style:modern, biome_source:{type:cityworld:climate}}`（不自带 wildernessOnly 时用 own world_settings 显式 `structures.wildernessOnly=false`，否则 CityWorld modern 会把结构全当野地剪掉）；失败/类缺失/资源缺失 catch → warn 回退现行生成器。新增 `data/dungeonmanager/cityworld/world_settings/cyber_raid.json`（quiet：wildernessOnly=false + spawns/treasures/spawners 全关）、`cyber_raid_lively.json`；`data/cityworld/data_maps/worldgen/structure/dungeonmanager_raid_fit.json`（lab/cyber_hideout reserve）；`RaidSpec` 加 `cityBackground` 字段，pool 两条 cyber 显式 true（kind 保留作回退）；`RaidEntranceAid` 把 cityBackground 视为类主世界。CityWorld `createStructures` 先调 super → 原版 structure placement 与 `MixinChunkGeneratorStructureState` 白名单照生效。代价：CityWorld 楼体可能盖住结构（结构方块在 placeStructures 后写，会覆盖楼体；reserve 对埋地结构 SKIP buried）；真实画面/性能未目测；CityWorld 生成器 53 个 climate 原版群系，结构 biome 匹配才 locate 得到。

### D-192 霓虹副本 noVanillaMobs 真正生效 + 残骸义体去弓补齐
状态：`active`（2026-12-20 已实现并入部署 jar；quickplay 实测：`blocking vanilla natural spawns in noVanillaMobs raid dungeonmanager:raid_3 (first: minecraft:bat)`；`cyberskeleton: stripped bow (1 bow goal(s) removed, melee=added, cannon=added)`）
① `NoiseGeneratorSettings.disable_mob_generation` 只在 `NoiseBasedChunkGenerator.spawnOriginalMobs`（区块生成期）生效，拦不住 NaturalSpawner 持续自然刷怪 → `ServerEvents.onMobSpawnPositionCheck` 对所有 `noVanillaMobs` 副本维度按 `minecraft` 命名空间对 NATURAL/CHUNK_GENERATION/REINFORCEMENT/PATROL 统一 FAIL（结构 NBT/刷怪笼/RaidSupplement/命令/刷怪蛋不拦）。
② `CyberskeletonEntity.reassessWeaponGoal()` 覆写每 tick 无条件把 `CyberentityDynamicBowAttackGoal` 加回来，`Skeleton.tick()` 每 tick 调它；join 时剥一次会被立刻加回。新增 `MixinCyberskeletonBow`（`targets` 字符串点名 `remap=false`）HEAD 取消 `forceBow()` 与 `reassessWeaponGoal()`；`RaidCyberMobs` join 清主/副手弓 + 删全部 `BowAttack` goal + 补近战/臂炮。基础是 D-180/D-181。

### D-193 Let's Do 系列从实例真正移走（补 D-179/D-165 的路径错位）
状态：`active`（2026-12-20 已从实例 `E:\Program Files\PCL2\...\mods` 移走 5 个 letsdo jar + `config/` 6 个配置到 `mcpack-dev/letsdo-staging/`）
理由：用户说删除 letsdo 系列但实例里还在——D-165 当年删的是另一份 D:\MC 路径，PCL2 实例 E 路径没删。mods 现剩 52 个 jar；Architectury 保留（Epic Knights 还要）。代价：童话系方块（meadow/lilis_pottery/herbalbrews）不可用；手头没有已部署结构依赖它们。

### D-194 霓虹界副本夜锁 + 空气炮归位残骸义体
状态：`active`（2026-12-20 已部署 jar md5 `bf8860e5e1c2be4a300fe5f972f3bd9b`；起服到主菜单无错，未进本实测）
用户定「进赛博世界优先调到夜晚」「空气炮跑到赛博僵尸手上、骷髅空手」。
① `pool.json` 两条 cyber 副本加 `entryTime=18000`、`holdTime=18000`（现有 `RaidTimeoutHandler.holdTime` 时间锁钉在午夜）。② 那个「锥形/空气炮」是 Cybernetics 的 `CyberentityAttachmentLayer` 按已装义体渲染的 3D 臂炮：结构 NBT 里 `lab_cyberzombie2/5` 的 cyberzombie 装了 `armupgrades_armcannon`，骷髅模板没装。`RaidCyberMobs` 现在：cyberzombie join 时 `commandRemove(armupgrades_armcannon)` 并清主副手 cannon 物品；cyberskeleton join 时 `commandInstall(armupgrades_armcannon)`（反射调 `ModMobAttachments.CYBERENTITY_CYBERWARE` 附件数据，装不上则退回主手 `scavenged_armcannon`）。代价：反射调用未实测（hasSpecificItem/commandInstall/commandRemove 靠 mod 类名，mod 改名/移除会静默跳过）。

### D-195 资本镰刀掉落物集中到玩家脚下
状态：`active`（2026-12-20 已部署 jar；未实机测）
用户定「镰刀破坏后掉落物全集中到玩家脚下」。新 `item/ScytheDropsEvents`（`@EventBusSubscriber` GAME，`BlockDropsEvent` LOWEST）：`CapitalScytheItem.useOn` 连锁循环期间 `begin(player)` 记玩家+落点，事件里 `event.getBreaker()==player` 的掉落 `setPos(脚下)` + 速度归零；`finally end()`。仍走 `ServerPlayerGameMode.destroyBlock`，掉落表/拦截/耐久照旧。代价：经验球没挪（只挪 ItemEntity）；同 tick 玩家自己破别的方块也会被一起挪到脚下（循环是同步的，正常碰不到）。

### D-196 霓虹副本赛博装饰替换 + 全命名空间禁自动刷怪（含刷怪笼/地铁）
状态：`active`（2026-12-20 已合入部署 jar；未实机测）
① `RaidCyberDecor`（`RaidPreparation.build` 入口辅助之后调用）：扫描 `placement.box`，只在霓虹副本（spec id `cyber_*` / createcybernetics 命名空间 / cyber_hideout）里替换：`bookshelf`→`cityworld_cyberpunk:server_rack`（`BlockDropsEvent` 改成掉 3 本 `minecraft:book`）、`chest`/`trapped_chest`→新方块 `dungeonmanager:cyber_crate`（`CyberCrateBlock extends ChestBlock` + 自注册 BE，`RenderShape.MODEL` 用 `cityworld_cyberpunk:block/crate_stack` 模型；替换前保存旧 BE NBT 再 `loadWithComponents` 保留 LootTable/Items，先摘旧 BE 防 `dropContentsOnDestroy` 撒一地）、`brewing_stand`→`createcybernetics:machine_casing`；改过的区块钉强制加载到进本再释放。② 刷怪：`ServerEvents.onMobSpawnPositionCheck` 对 `noVanillaMobs` 副本任何命名空间的 NATURAL/CHUNK_GENERATION/REINFORCEMENT/PATROL/SPAWNER/TRIAL_SPAWNER 全部 FAIL（结构 NBT/RaidSupplement/命令/刷怪蛋/桶/转换/发射器放行）；`WorldIsolationEvents.onEntityJoinNoVanillaMobs` 兜底取消 CityWorld `SpawnProvider`（`STRUCTURE` spawnType）和其它 mod 直接 addFreshEntity 的怪，白名单 = createcybernetics/dungeonmanager 命名空间 + `RaidSupplement.SUPPLEMENT_TAG` 标记 + 手动 spawnType；`cyber_raid.json` 补 `subways.spawners=false`（原来漏了，CityWorld 地铁会放刷怪笼）。代价：未实测 cyber_crate 模型/GUI/破坏掉内容物、bbox 扫描耗时、`server_rack` 掉落事件在 CityWorld 方块自定义 playerDestroy 时是否仍走 BlockDropsEvent。

### D-197 霓虹界力量体系改 Cybernetics 义体；终章改为潜入大厦偷东西 + 中枢（炮台 boss）
状态：`active`（2026-12-20 用户定；仅设定，代码未动）
用户定：① 霓虹界的力量体系换成 **Cybernetics 自己的义体体系**（Sandevistan 已于 D-181 请离；义体装/拆/升级、义体件与组件产出都走 createcybernetics，不再有 sandevistan 执照线；旧策划书里的 License II–IV / 义体医生 / cyber_clinic 一套全部作废）；② 终章不急，方向是**潜入大厦偷某样东西**，期间与**中枢（炮台 boss）**战斗（不是单纯打主控核心木桩；CityWorld 高楼可当大厦背景，结构/炮台 boss 未定）。
章节骨架顺延 D-196 后讨论：1 `cyber_lab`、2 `cyber_hideout` 已落地；3 拟 `cybernetics:data_center`（数据中心节点）；终章 = 潜入大厦 + 中枢炮台 boss。
待定：旧 `dungeonmanager:cyber_license` 钥匙/门控是否保留或取消；义体体系的门槛（义体槽/人性/零件）怎么串章节；炮台 boss 用现有 mod 实体还是自制；偷的东西是什么（mainframe_core / 某数据碎片 / 义体原型）。

### D-198 霓虹界第三章「数据中心」落地（自制 41×16×41 结构 + 撤离条件 + CityWorld 夜城）
状态：`active`（2026-12-20 已部署 jar md5 `6cd3770ec1bcf44f61d3c345cc39723b`；quickplay 实测 `cyber_data_center` 定位/建舱/进本成功）
用户「继续往下做副本，保证可玩性平衡性丰富性」。落地：
- 结构 `dungeonmanager:cyber_data_center`（自制 NBT，`scratch/build_data_center.py` → `mcpack-dev/cyber-data-center-staging/cyber_data_center.nbt`，41×16×41）：西入口 + 中区服务器大厅（12 座 server_tower 多段塔）+ 西北控制室 + 西南冷却储藏 + 东北数据金库 + 东南备份机房；8 扇门洞互通；预置 cyberzombie×5 + cyberskeleton×2；容器：netrunning_gear 箱×4、`lab/fbc_room` 箱×1（义体件）、`lab/common` 箱×1 + 桶×3（钛/矿）、computer_tower 带 pc_tower 表×3、data_cache 带 data_cache 表×10；书架/箱子/酿造台走 RaidCyberDecor 自动换赛博外观。
- worldgen：`worldgen/{structure,template_pool,structure_set}/cyber_data_center.json`（jigsaw size 1，biomes plains+the_void，start_height -3 + WORLD_SURFACE_WG，spacing 16/separation 8/salt 5271904）；`dungeonmanager_raid_fit.json` 加 `reserve:true`（CityWorld 留空地）。
- pool.json 47 条，插在 cyber_hideout 后：`cyber_data_center`，48000 ticks（40 分）、borderMargin 48、difficulty 0、entryTime/holdTime 18000（夜锁）、kind overworld、cityBackground true、noVanillaMobs true；撤离条件 KILL cyberzombie×8 + KILL cyberskeleton×4 + CARRY quickhack_shard×4；story「中枢把整座城的记忆都存在这里…」。lang 加 `gui.dungeonmanager.raid.cyber_data_center`（数据中心 / Data Center）。
- 实测日志（`/dungeon test cyber_data_center` quickplay）：`city background ready` → `created raid dimension` → locate `bbox 41x16x41` → `cyber decor: replaced bookshelf 0, chest 6, brewing 0 ... in 2162 ms` → `pod intact before teleport` → `spawned 18 supplement mob(s)` → `entered ... (Cyber Data Center)`；`blocking automatic mob join ... first: cityworld_cyberpunk:rat`、`blocking any-namespace natural/spawner ... first: minecraft:bat`；无掉虚空、无 registry 报错。
代价/待验：未实际走通内部房间/开门/开箱（只验证到进本）；decor 扫描 2.1s；金库 fbc_room 箱掉落内容未实开；第三章的「偷东西」终章关联未做。

### D-199 霓虹界 2/3 章地下化 + 美术/战利品返工 + 赛博食物（2026-12-21）
用户反馈：二三章结构长得像、放地表不合理且房顶刷怪、赛博储物箱名字/木外观、数据缓存里有金币、还有木桶。处理：
- **地下化**：`cyber_hideout` start_height -24、`cyber_data_center` -28，结构本体埋到地表下 10+ 格；两结构在 bbox 正中留 1×1 竖井（hideout (16,16)、data center (22,22)）通到室内地板；`RaidEntranceAid.findEntryCavity` 先扫中心柱再扫半径 6，避免被机柜/箱顶空腔截胡。实测 hideout：buried=true bboxTop=53 surfaceY=65 shaft=(96,16) y43..64 ladder=yes lights=3 marker 17x4 cavity=96,43,16 corridorCells=0，decor 箱 23（含木桶）、补刷 14、进本成功。
- **数据中心重做**：45×18×45（旧 41×16×41 灰盒子），深色工业风：polished_blackstone/deepslate/tuff 壳 + 黑混凝土吊顶 + 海晶灯 + 青色/浅蓝地灯带；中央大厅 16 座 server_tower（cores 12/17/27/32 网格）+ 北档案（data_cache×12、pc_tower×2、netrunning 箱）+ 东金库（data_cache×6、fbc 箱、netrunning×2、pc_tower×2）+ 南冷却（blue_ice/铜管/cyber_common 箱×2）+ 西控制室（terminal/电脑/箱）；预置 5 僵尸+2 骷髅；容量同前：箱 7、机箱 4、data_cache 14。
- **屋顶/表面刷怪修**：`RaidSupplement` 对 `cyber_*` 副本 findSpot 加 `!raid.canSeeSky(pos)`，只刷室内/地下。
- **赛博储物箱→加密储物柜**：lang 改名（zh 加密储物柜 / en Encrypted Locker），模型换成自制 `models/block/cyber_crate.json`（CWC furniture/dark+front_dark+chrome + cyan_neon + pink_neon 霓虹灯条），方块 `lightLevel 7`；`RaidCyberDecor` 把 `minecraft:barrel` 也换成它并保留 NBT（修木桶）。
- **战利品去金币**：容器改用自有表 `dungeonmanager:chests/cyber_common / cyber_fbc / cyber_data_cache`（复制并改造自 cybernetics 表，无金币/绿宝石/钻石；data_cache 加 quickhack_shards×1-2 + microprogram 碎片）。原 mod lab/common 覆盖保留。
- **赛博食物 6 种**（dungeonmanager 新物品，自制 16×16 像素贴图）：合成蛋白棒（6 饿快吃）、义体营养膏（8 饿）、霓虹能量饮（迅捷 I 45s+夜视 30s）、街头合成拉面（10 饿+再生 I 5s）、数据薄荷糖（夜视 20s+迅捷 10s）、中枢特调（稀有：力量 I+吸收 I+迅捷 I 15-20s）。
  获取：合成（棒=小麦×3+纸+糖→2；膏=小麦+海带+碗→2；能量饮=玻璃瓶+糖+红石；拉面=碗+小麦+熟鸡肉+海带；薄荷糖=糖+萤石粉→2；中枢特调无配方）、副本箱（cyber_common 55% 池 4 种、lab/common 同池、data_cache 40% 池含薄荷糖/能量饮/中枢特调）、基地商店（economy 加 5 种，价 12-40，无中枢特调）。
  经济包：shop 66 条、prices +6、描述 zh/en；实测主菜单无报错（shop 需进存档由 data pack 重载为 66）。
状态：jar dungeon-manager md5 `52167719c9d3efb09050df7c701a868f`、economy `55ed8027d11e0a5065adca12b300fad6` 已部署。待验：新数据中心进本/室内观感、加密储物柜霓虹模型观感、食物贴图观感。

### D-200 现成食物 mod 扩量（2026-12-21）
用户：别全自制，找现成 mod 弄更多种类；可以没配方、只能副本里买/拿；没特殊效果也行，形式不同就是内容。
- 实例新装（NeoForge 1.21.1）：`FarmersDelight-1.21.1-1.3.4.jar`（97 物品）、`FastFoodDelightUnofficial-neoforge-1.21.1-1.0.5.jar`（26 街头快餐/汽水/冰淇淋，依赖 FD）、`provisionersdelight-0.9.31neoforge.jar`（172 罐头/口粮/干粮，依赖 FD+Patchouli）、`Patchouli-1.21.1-93-NEOFORGE.jar`；另检 `fast_food-2.0.0`（仅 13 实物品 + 17MB 贴图，弃）、`vending-1.0.1`（玩家自设交易售货机，未装）。
- 集成：economy shop 123 条（运行时解析 110，历史恒定过滤 13 条促销/重复）、prices 1931；新增 57 条食物/开罐器（FFD 街头快餐、PD 罐头+口粮+干肉+hardtack+can_opener、FD 家常菜/热饮），价格 buy 9-45，卖价 55%。dungeon 战利品表：cyber_common & lab/common 加 60% 食物大池（街头+口粮+家常）+ 35% can_opener；cyber_fbc 80% 口粮池；cyber_data_cache 50% 汽水/冰淇淋池。
- 罐头需 `provisionersdelight:can_opener`（已进掉落/商店）；自制 6 种保留为霓虹界招牌食物，如要纯 mod 可再删。
- 实测：装齐 4 个 mod 后主菜单+存档 mt1 加载无新增报错（商规 110 条含全部 57 新增；loot 表解析无误；旧有 wares/generatorgalore/createcybernetics 缺 Create 配方报错照旧）。                   
- 注意：FD 自带 overworld 野生作物 biome modifier 与 vanilla 箱子 loot modifier、FFD 带 village fastfood 模板；目前不影响 WDA/赛博维度，后续如见串味按隔离原则处理。jar md5 dungeon `020ae441200f1c52d89c74464814257f`、economy `26de0ce97065c79cdf24c1288a105a74`。

### D-201 副本特产不进商店 + 第二章网潜入门箱 + 城市可进入待定（2026-12-21）
用户反馈：第二章的东西不会用（截图显示 `MicroprogramItem` Processor.mprog 界面：TARGET/以安装在大脑与处理子系统的义体为目标/RAM Cost 2/Hold Right Click to Download）；商店不要卖这些，它们是副本特产；问什么时候能进入城市。
- **商店**：economy shop 移除全部 62 条赛博食物（57 条 FD/FFD/PD + 自制 6 个），现 61 条（只留原非赛博货）；prices 保留录入价供回收。食物获取 = 副本箱（cyber_common/lab/common/cyber_fbc/cyber_data_cache 池）或自带配方（mod 食物配方保留）。
- **第二章可用性**：截图物品是 CreateCybernetics 的微程序（microprogram），本身不是直接消耗品，需要 Cyberdeck（`scavenged_cyberdeck`）+ `data_shard_microprograms`（微程序设计库）+ Quickhack IDE 才能用；之前第二章出微程序/quickhack shard 却不担保出 Cyberdeck/库，是断链。已在 hideout 工作间 chest (14,3,14) 的战利品表换成 `dungeonmanager:chests/cyber_netrunner_kit`：必出 scavenged_cyberdeck×1、data_shard_microprograms×1、`data_shard_infolog_cyberdeck`、`data_shard_infolog_quickhack_tutorial`、`data_shard_infolog_robosurgeon_manual`、quickhack_shard×2，50% 加 `data_shard_infolog_cpu_install`。安装路径：Robosurgeon+Surgery Chamber 自装或 Surgery Table 找 Ripper；如玩家需要基地/藏身处放手术舱，后续再加。
- **城市**：当前 CityWorld 霓虹城只是 raid 维度的背景（边界锁 + noVanillaMobs，打完撤离），不可自由进入；要做「可进入的霓虹城」= 新独立维度（CityWorld 生成整城）+ 固定入口/传送 + 安全区/商店/终章大厦地标，建议在终章前做，用户拍板即可开工。
- jar md5 economy `2edb983c9018814e5258736f24c5177e`、dungeon `d356d46c31b4c29b29752a2f14c599ae`。

### D-202 删掉自制 6 种赛博食物（2026-12-21）
用户：自制食物贴图丑、名字像无厘头拼接。决定不自制，全部用现成 mod 食物。已从 dungeon-manager 删除 6 个物品注册/贴图/模型/配方/语言/掉落表池，economy 删对应价格与描述；食物来源 = FD/FFD/Provisioner's Delight（D-200 的 57 种进副本掉落，不进商店）。jar：dungeon `9fc6cdd5ef759fd002071a9dc7024832`、economy `fbfa28a3fac27b0a9ea1a6720251bce4`。


### D-203 引导补丁 + 城市搜刮/通缉模式提案（2026-12-21）
用户：建议副本可以搜城市，拿箱子/破坏方块叠加通缉被追捕；另吐槽 CreateCybernetics 引导弱，进副本拿了东西不会用；前一条还提了 NPC/机器人点餐商店。
- 已做（引导）：`RaidPreparation.enter` 对 cyber_* 副本进本时发一条 chat 提示：先开工作间加密储物柜（网潜入门箱：废 Cyberdeck / 微程序设计库 / 教程碎片）→ 找手术台或 Robosurgeon 手术舱装义体 → 装 Cyberdeck 后快捷键打开 / Quickhack IDE 用 微程序 Target+Function+Modifier 拼程序 → 装 Quickhack 程序碎片对赛博怪用 → 电脑/服务器塔 jack in 赛博空间拿微程序（长按右键下载）。jar md5 `671d36af90d447f12139634b2e054b73`。
- 待拍板（城市搜刮/通缉）：新 raid spec（CityWorld 城市维度放开街区范围），容器/方块破坏加 heat 分级（0-5），按 heat 刷追兵（保安→小队→封锁撤离/ boss），撤离清零；NPC/机器人点餐售货机放城里用副本硬币买食物（不进基地商店，不触发或微加 heat）。引导后续可加 Patchouli/告示牌。

### D-204 进本引导文案重写（2026-12-21）
用户批 D-203 的 chat 引导像开发说明（快捷列堆术语，玩家不想看）。改为两句人话：`[霓虹界] 工作间角落的柜子里留了一套网潜装备和教程碎片，先拿上` / `把废终端装进脑子后，打开它就能把捡到的碎片拼成破解程序；不会就先看教程碎片`。不再在 chat 写快捷键/IDE/步骤清单，深层教学交给教程碎片与后续指南书。jar md5 `91fe4ba432df9fe7963dcaa8ac6a2534`。

### D-205 禁止开局赠手册 + 引导只在第二章藏身处播（2026-12-21）
用户：开局不要赠送手册，以后加模组注意；在第一章两个加密柜子里找不到网潜设备和教程碎片。
- Provisioner's Delight 自带 Patchouli 手册（无配置）在 PlayerLoggedInEvent 首次登录无条件塞背包。dungeonmanager 里 `suppressProvisionersManual`（HIGHEST）先写 `PlayerPersisted.provisionersdelight.received_manual=true` 拦截；`stripProvisionersManual`（LOWEST）扫背包移除 `patchouli:guide_book` 兜底。以后选 mod 先查有没有首次登录送物品/手册。
- 引导之前对所有 cyber_* 副本播，导致第一章 `cyber_lab` 也出现「工作间角落柜子留了网潜装备」，而网潜入门箱只在第二章 `cyber_hideout` 工作间 (14,3,14)；已改为 `"cyber_hideout".equals(spec.id())` 才播。第一章两个柜子只有普通实验室补给（钛/义体件/数据碎片）。
- jar md5 `a703a885d330a5ac8f8aa846f7885126`。

### D-206 修 CityWorld structure_fit 数据图路径（第一章穿模）（2026-12-21）
用户：第一章 `createcybernetics:lab` 结构里很多穿模方块。根因：之前写的 `data/cityworld/data_maps/worldgen/structure/dungeonmanager_raid_fit.json` 文件名不是 CityWorld 注册的 DataMap 名 `cityworld:structure_fit`，一直被忽略 → `fitReserves()` 对 lab/藏身处/数据中心都是 false → CityWorld 城市建筑/道路照常生成、与 lab 结构重叠穿模。
修法：删旧文件，新写 `data/cityworld/data_maps/worldgen/structure/structure_fit.json`（同路径覆盖 CityWorld 原表：拷入原 14 条默认 + 新增 `createcybernetics:lab`、`dungeonmanager:cyber_hideout`、`dungeonmanager:cyber_data_center` 各 `{"reserve": true}`，共 17 条）。quickplay 实测 cyber_lab：无 datapack/数据图解析错误，CityWorld 背景 ready、结构 bbox 178..215/24..65/47..71、decor 书柜28/箱4/酿造2、补刷11、进本成功。待用户进游戏看穿模是否消失。jar md5 `81b470f486de87f3b997bfdf15f9c687`。

### D-207 第一章定位反思（待拍板）（2026-12-21）
用户问第一章进度是做什么、能否引导入门/了解 mod/获取有用物品。现状核查：`cyber_lab` 条件只有 KILL 4 cyberzombie + 1 cyberskeleton、36000 ticks、入口夜锁、difficulty 0；lab 结构自带 `lab_surgery_chamber` 件；lab/common 池有 scraped/finished cyberware、component_item、钛/组件、data shards、quickhack shards、bodypart、neuropozyne autoinjector + mod food，但全随机且无任何提示。= 有料但没教学，不算入门章。
建议改成入门章：撤离条件加 CARRY 1 件义体件（或一个入门标记物）；进本一句目标式提示「找一件义体件，到手术舱装上，再撤离」；箱子里固定给 1 件报废义体+手术/安装说明碎片（放在副本内，不是开局送）；第一关只教「义体/手术舱」，网潜/Quickhack 留第二章藏身处，第三章综合。待用户点头再改。

### D-208 第一章改入门章（2026-12-21 已落地）
用户：「这是你的策划问题，想办法」。落地：
- `cyber_lab` 撤离条件加 `CARRY #createcybernetics:scavenged_cyberware ×1`（lab/common 每箱必出报废义体，必满足）；击杀线保持 4 zombie + 1 skeleton；story 改为「柜子里能翻到义体件…拿一件带在身上，清掉看守，从撤离舱走」。
- 进本提示只在 cyber_lab 播两行：「这层是废弃义体实验室。柜子里翻一件义体件带上，清掉看守，再从撤离舱走 / 手术舱房里有说明碎片，想装义体就照着看」；lang 加 `gui.dungeonmanager.tag.createcybernetics.scavenged_cyberware`（义体件（报废义体））。
- `lab/common` 加 40% 概率 `data_shard_infolog_getting_started` 碎片池。手术舱房（lab_surgery_chamber 件）自带 getting_started/robosurgeon manual/fbc guide 碎片；注意 mod 的 Robosurgeon 需要 100 FE/t，lab 件里只有 charging_block + redstone_block，自装义体供电链路未实测；第一章现阶段目标是「认识义体件+搜刮撤离」，安装留待后续补供电/手术台。
- jar md5 `28d82ddf4ee6d703865039528d9fbd43`。

### D-209 进本不再弹 chat 提示 + 第一章简介定稿（2026-12-21）
用户：进副本不要弹乱七八糟的；第一章简介改成「这是废弃义体实验室。实验品貌似成为了看守；手术舱房里存放着说明碎片，或许可以为想装义体的黑户提供一些指导」。
已删 RaidPreparation.enter 里 cyber_lab / cyber_hideout 的两段 displayClientMessage 提示；pool.json cyber_lab story 改为用户原话（引导只靠简介+副本内说明碎片）。jar md5 `2fb842cb743c4278737f70cb4e2aa533`。

### D-210 第一章补「入门诊所」：想让第一章真能装芯片槽读说明碎片（2026-12-21）
用户问第一章能不能做到（装 Chipware Slots + 放说明碎片按 J 读）。核查：mod 的 Robosurgeon 在 config `createcybernetics-common.toml` 里 `useForgeEnergy=false` → 走红石信号供电，不需要 FE；lab 的 surgery_chamber 件只有空手术舱+充电站+红石块（红石块位置正好邻接舱顶上方），没放 robosurgeon；芯片槽也不保证掉。
已做：`RaidCyberDecor.buildLabClinic(level, spawn)` —— 在 `cyber_lab` 撤离舱旁（spawn+7x,+2z）程序化搭 7×7 石砖平台：`surgery_chamber`(floor+1)+`surgery_chamber_top`(floor+2, connected=true)+`robosurgeon`(floor+3)+邻接 `redstone_block`，旁边箱子 LootTable `dungeonmanager:chests/cyber_field_clinic` = 报废芯片槽×1、报废义眼×1、赛博义体入门指南、机械手术仪操作手册、手术台操作手册；平台 chunk 用 forceChunk 固定到进本释放。RaidPreparation 建舱与重建舱时都调用。实测 quickplay cyber_lab：`lab clinic placed at 230, 67, 62 (chamber 2, chest 228, 67, 62)`，进本成功，无新报错。未实测：实际右键机械手术仪装芯片槽/躺舱手术流程、connected 状态是否够用。jar md5 `01614fce08708ef4cb4eb8a1187f3bf7`。

### D-211 撤掉撤离舱旁平台，改成修实验室自己的手术舱房（2026-12-21）
用户：「直接搭建？合理吗堆在那里？」+「要考虑可推进、剧情合理性、平衡性，记起来」（三原则已写进 index 顶部 + 记忆）。
- 删掉 `buildLabClinic` 平台逻辑与 `cyber_field_clinic` 表；不再在撤离舱旁凭空堆方块。
- 改为覆盖 createcybernetics 自己的 `lab_surgery_chamber.nbt`：在 [3,3,1] 补 `createcybernetics:robosurgeon`（就在舱顶上方、紧挨着原有红石块供电），舱顶 connected=true；覆盖 `lab/main.json` 把手术舱房权重 6→30（更常见但不刷屏）；覆盖 `lab/surgery_chamber` 箱表，加 100% 报废芯片槽、100% 报废义眼，80% 三张说明碎片（入门/机械手术仪/手术台）。原有 40% lab/common 入门指南池保留。
- 第一章撤离条件仍只是「杀 4+1 + 带 1 件报废义体」，不强制手术，进度不会卡；手术舱房出现时是完整可用的教学房。实测 quickplay cyber_lab 生成进本正常无解析错误（jar md5 `7c0d2e786de5b8d949c72e7cf0856d4f`）；尚未实测机械手术仪 UI 与手术流程。

### D-212 第一章手术位必出（撤离舱附医疗舱）+ 上手卡（2026-12-21）
用户：手术房必刷；玩家拿到指南依旧不会用。
- 必出手术位：`RaidCyberDecor.buildPodMedBay(level, spawn)` 在 `cyber_lab` 撤离舱东侧接一间 7×7 医疗舱（与撤离舱同材质 hull/POD_GLASS/smooth_stone/海晶灯、带门洞打通舱壁），内置 surgery_chamber+top+robosurgeon+邻接红石块+箱子（`cyber_field_clinic`：上手卡、报废芯片槽、报废义眼、三张说明碎片）。`RaidPreparation` 建舱/补建舱时调用，条件 `isCyberLab(spec,target)`（`/dungeon test` 时 spec=null 走 target=createcybernetics:lab）。实测 quickplay：`pod med bay built beside pod at 227, 66, 45`，进本成功。实验室自带手术房的 robosurgeon 补丁与权重 30 保留作加餐。
- 上手卡：新物品 `dungeonmanager:quickstart_card`（QuickstartCardItem，悬停直接显示四步：①箱子给你芯片槽/义眼/说明碎片 ②对机械手术仪右键把芯片槽放脑部槽（变蓝）→进手术舱关门听“叮” ③芯片槽装好后把说明碎片放芯片槽按 J 读 ④义眼同理，带 1 件报废义体撤离；红石块别拆）。放医疗舱箱子与 lab 手术房箱表里；模型借原版 paper 贴图。
- jar md5 `78e75a900e5129786d9b1d7698db914f`。待实测：机械手术仪 UI 安装/芯片槽读碎片流程。

### D-213 手术房改成原版固定入口房 + 驻场义体医生（删掉医疗舱/上手卡）（2026-12-21）
用户：拒绝在撤离舱旁搭医疗舱（不是这个世界的）；「原本结构不是就会生成这些吗？让它百分百生成」；批义体上手卡是元说明、玩家想不到；要求符合剧情的引导。
- 删：`buildPodMedBay` 及其调用、`cyber_field_clinic` 表、`dungeonmanager:quickstart_card` 物品/模型/lang。
- 必出手术房：复制 mod 原 `lab_surgery_chamber` NBT（已补 robosurgeon+红石供电）为 `lab_entry_surgery.nbt`（7×5×9，加南北两个 lab_connector jigsaw，池 lab/main），并覆盖 `createcybernetics:lab/entry.json` 只放这一个元素——实验室入口接出的第一间房固定是原版手术舱房（不再走随机权重，也不额外搭结构）。删掉之前的 lab_hall_clinic / lab_entrance / surgery_forced 尝试。surgery_chamber 战利品表保留（芯片槽/义眼/三张说明碎片）。
- 剧情化引导：在手术房内刷 mod 自带的 `createcybernetics:ripper`（义体医生）——黑市诊所里有医生，玩家直接找她交易/做手术；不再是教程卡。`RaidCyberDecor` 扫到 surgery_chamber_top 后在旁边找落点 spawn Ripper（仅 createcybernetics:lab），带 PersistenceRequired。
- 实测 quickplay cyber_lab：`lab surgery room present (1 chamber top)`、`lab ripper doctor placed at 190, 25, 58`、preparation 11.8s、进本成功。未实测：Ripper 交互/手术流程、手术舱自装流程。jar md5 `9f278dea615606805608874f55f7d2a7`。

### D-214 义体医生回归 + NPC 台词引导（2026-12-21）
用户：医生不能告诉玩家怎么做、告诉这里没手术台做不了吗？玩家能自己装医生还有什么用。
- Ripper 重新在 `cyber_lab` 手术房刷出（`RaidCyberDecor.spawnRipperDoctor`，surgery_chamber_top 旁找空位，PersistenceRequired）；右键 Ripper（EntityInteract/EntityInteractSpecific）时 dungeonmanager 在聊天栏发他的台词（200 tick 冷却，不拦 mod 交易界面）：「这地方连手术台都没有，我动不了刀。要装义体就自己钻进那个舱——对着顶上那台机器把东西排进槽位，变蓝就是排上了，关上门等它响一声。说明书在箱子里；脑子里的芯片槽装上以后，把说明碎片插进去按 J 看。想买义体、翻新报废件，再来找我。」
- 医生在 mod 里的定位：手术台手术（收费绿宝石）+ 买卖/翻新报废义体（手术舱自助是另一条线：需要 robosurgeon+供电，免费但要自己排槽位）。本房只摆了手术舱+robosurgeon，医生＝交易/翻新+口头指路。若要把医生做成唯一安装途径，可改成只留手术台+医生、不放 robosurgeon。
- jar md5 `a2afc600c46c23ceb8ebca8683bc20e2`；未实测：右键台词与交易 UI 同触发表现、手术流程。

### D-215 义体医生右键改走 adm 对话窗（2026-12-21）
- 修 ServerEvents 编译错误 2 个：`mob.mobInteract` 是 protected → 改 `mob.interact`（public final，内部转调 mobInteract）；`PlayerInteractEvent` 基类无 setCanceled → `ripperHint` 改返回 boolean，由 `EntityInteract`/`EntityInteractSpecific` 两个子类事件里各自 `setCanceled(true)`。
- 行为保持：adm（Aviel's Dialogue Mischiefs）可用时 raid 维度右键 `createcybernetics:ripper` 打开 `dungeonmanager:ripper_guide` 对话窗并取消原版交互；选项「买义体 / 翻新」动作 `dungeonmanager:ripper_trade` 入队，ServerTick 下一 tick 用 `Mob.interact` 打开 RipperTradeMenu；adm 不可用时退回聊天栏文本（正式方块名：机械手术仪、手术舱）。
- 实测 quickplay cyber_lab（labtest_agent 存档拷贝，tick 140 执行 `/dungeon test cyber_lab`）：`lab surgery room present (1 chamber top)`、`lab ripper doctor placed at 190, 25, 58`、`entered dungeonmanager:raid_1 (Cyber Lab / createcybernetics:lab)`，dungeonmanager 无 ERROR/异常。jar md5 `286c40b84e639b74cb65494ed9dd43ab`。
- 验证边界：未实测实际右键 Ripper 触发 adm 对话窗/选项下一 tick 开交易菜单（需人工交互），也未测 adm 缺失时的聊天退回路径；本次只验证编译、部署与进本生成。

### D-216 第二章潜客藏身处：自助手术位 + 入门箱补芯片槽 + 潜客引导 NPC（2026-12-21）
- NBT `cyber_hideout.nbt` 工作间局部坐标（33×14×33，室内 y3..8，地板 y2）：`surgery_chamber` (11,3,13, slave=false,facing=north,opened=false,surgery_done=false)、`surgery_chamber_top` (11,4,13, connected=true,slave=true,facing=north,opened=false)、`robosurgeon` (11,5,13)、邻接 `redstone_block` (12,5,13)。选点原为空地（y3..5 air、y2 polished_andesite），未覆盖任何箱子/机柜/电脑/怪。注意 jigsaw 会把整座结构旋转 180°（实测世界坐标 chamber=101,43,19、入门箱=98,43,18），代码里按 bbox 扫描手术舱找落点，不能按局部坐标硬算。
- `cyber_netrunner_kit` 表：quickhack_shard 2→3，新增必出 `scavenged_chipwareslots`×1（原必出 Cyberdeck / 微程序库 / 三张说明碎片保留）。
- `pool.json`：`cyber_hideout` 的 kind `flat`→`overworld`（与 cyber_lab / cyber_data_center / CityWorld 一致；cityBackground 优先，kind 只影响回退生成器）。
- 新类 `dimension/HideoutNetrunner.java`：`RaidCyberDecor.apply` 里对 cyber_hideout 调 `spawn(level, box)`，扫 bbox 找 surgery_chamber，在旁边空地刷 `adm:dialogue_npc`「潜客」（NoAI / 无敌 / PersistenceRequired / setDialogueFile=dungeonmanager:netrunner；注册对话 JSON 一段人话讲清 Cyberdeck→微程序→程序碎片→对怪用、服务器塔长按右键下载、旁边手术舱自装）；getChunk+setChunkForced，进本 `RaidPreparation.enter` 调 `release` 放开；`RaidDimensionFactory.remove` 调 `forget`；`RaidCyberDecor.reset` 调 `reset`。没装 adm 只 log 跳过。
- 修 `WorldIsolationEvents.onEntityJoinNoVanillaMobs`：放行 `adm` 命名空间（原来 noVanillaMobs 副本把 adm:dialogue_npc 当普通怪拦掉，实测 `addFreshEntity failed`）。
- 实测 quickplay cyber_hideout（hidetest_agent 存档拷贝，tick 140 执行 `/dungeon test cyber_hideout`）：`hideout surgery bay at 101, 43, 19: createcybernetics:surgery_chamber`、`hideout netrunner spawned at 100, 43, 19 in dungeonmanager:raid_1 (admNpc=true, dialogue=dungeonmanager:netrunner, chunk 6 1 forced)`、`hideout netrunner: released forced chunk 6 1`、`TestPlayer entered dungeonmanager:raid_1 (Cyber Hideout / dungeonmanager:cyber_hideout)`、`announced 潜客藏身处`；dungeonmanager 无 ERROR/异常、无 UNLOADED_TO_CHUNK。部署 jar md5 `c1480808566676a4e7032153ecd6336c`（与 D-215 并发重建后的 jar，含 ServerEvents 修改与本次改动；本会话自建中间 jar md5 `0e9221d825b08d94766c6ddca3c35fbf`）。未实测：实际右键潜客弹对话窗与选项关闭（需人工交互）、躺舱自装流程、开箱实际掉落。

### D-217 义体医生移到第一章实验室地表入口 + adm 多节点短句对话树（2026-12-21）
- 落点：`RaidCyberDecor.spawnRipperDoctor(level, placement)` 不再用手术房 `surgery_chamber_top`，改以 `placement.structurePos()`（lab_entrance 竖井地表开口，结构起点）为圆心、半径 2..10 格逐环找 `getHeight(WORLD_SURFACE)` 处「脚/头两格空气、脚下实心、不泡水」的露天格；找不到只 log warn 不强刷。自定义名「义体医生」、`PersistenceRequired`，`forceChunk` 钉住到进本 `release` 放开（走 RaidCyberDecor.FORCED）。
- 对话：`dungeonmanager:ripper_guide` 改 4 节点短句树 `intro` / `install`（怎么装义体）/ `why`（为什么不下刀）/ `manual`（说明书在哪怎么看），子节点均带「再问别的」回 `intro` 与「明白了」关闭；`intro` 保留「买义体 / 翻新」→ `actions:[{type:dungeonmanager:ripper_trade}]` 开交易界面 + 「先走了」关闭。跳转字段经 `javap` 核实 adm-0.10.0 `NpcDialogueDefinition$Choice` 有 `next`（另有 `close`/`action`/`actions`/`trade`）；文本全用方块名手术舱 / 机械手术仪 / 芯片槽，每句 ≤ 35 字。fallback 聊天栏同步改短句。
- 实测 quickplay cyber_lab（labdoc_agent 存档拷贝，tick 140 `/dungeon test cyber_lab`）：`locate createcybernetics:lab -> 192, 0, 64`、bbox `181..193/24..65/34..68`、`lab ripper doctor placed at 190, 65, 62 (surface entrance near 192, 0, 64)`（离撤离舱 201,65,51 约 15 格、不在手术房 y24-40）、`entered dungeonmanager:raid_1 (Cyber Lab / createcybernetics:lab)`、`released 3 forced chunk(s)`；dungeonmanager 无 ERROR、adm/dialogue 无解析报错。另用 adm jar 的 `NpcDialogueDefinition.fromJson` 离线校验该 JSON：4 节点、next/close/actions 解析正确。部署 jar md5 `c1480808566676a4e7032153ecd6336c`（含 D-216 hideout 全部类与资源）。
- 未实测：实际右键医生开对话窗、点选项跳节点/「再问别的」/开交易界面（需人工交互）；医生保留 AI 可能自行走动，未验证是否一直守在入口。


### D-218 第三章数据中心改地表 CityWorld 霓虹街区搜刮 + 通缉追捕（2026-12-21）
用户：「第三章怎么还在草地地下，审美疲劳了」+「第三关把搜东西和追捕端上来」；追加：不许程序化自摆藏货箱，用 CityWorld 自带容器换外观保留战利品；城市区域的书架/箱子/木桶都换外观；第二章 HideoutNetrunner / pool story 别覆盖。
- 地表化：`worldgen/structure/cyber_data_center.json` start_height absolute -28→-3（+WORLD_SURFACE_WG：结构底 = 地表-3，45×18×45 底三层埋入、地板与地表齐平、顶高 14 格）；NBT 四面外墙各开 2 宽×3 高门洞（局部 y3..5、z/x=21..22；jigsaw 随机旋转 4 向，四面都开保证有一面门朝撤离舱）。实测 bbox `68..112 / 61..78 / 64..108`、surface 64、`entrance aid: skipped (top 78 vs surface 64, buried=false, openColumn=true)`。
- CityWorld 容器调查（cityworld_cyberpunk 1.0.1 + cityworld 7.7.1）：`data/cityworld_cyberpunk/cityworld/spawn/*.json`（cityworld:spawn 数据图，base 的 `worldgen/Spawns.apply` 世界生成时摆放）→ `cityworld_cyberpunk:dumpster{LootTable:"cityworld_cyberpunk:chests/dumpster"}`（DumpsterBlock，27 格 `BinBlockEntity extends RandomizableContainerBlockEntity`，巷子/gap odds 0.3-0.9）、`cityworld_cyberpunk:garbage_can{LootTable:"cityworld_cyberpunk:chests/garbage_can"}`（BinBlock 9 格，人行道/巷口 odds 0.25-0.8）；`crate_stack` / `vending_machine` 只是装饰不带战利品。原版箱子（`LootProvider_LootTable` 给 cityworld:<loc>_N）受 treasures.treasuresInBuildings 控制，我们的 cyber_raid.json 已关（false/0）→ 建筑里不刷原版箱；但城市里仍有大量 CityWorld 家具/房间自带 vanilla barrel 556、chest 63、bookshelf 1192。
- 城市装饰替换（`RaidCyberDecor.applyCity`，`RaidPreparation.build` 在 `apply` 之后调）：以撤离舱为圆心 r=96（按 border 收窄，实测 94）扫 169 区块，section palette `maybeHas` 先筛；dumpster / garbage_can / chest / trapped_chest / barrel → `dungeonmanager:cyber_crate`（`replaceChest` 改名 `replaceContainer`：旧 BE `saveWithFullMetadata` → `removeBlockEntity` → `setBlock` → `loadWithComponents`，保留 LootTable/LootTableSeed/Items；BinBlockEntity 的 saveAdditional 确认写的就是标准 LootTable/Items 键），bookshelf → `cityworld_cyberpunk:server_rack`；避开 RaidPod 保护区；改动区块 forceChunk，进本 `release`（实测 released 75 forced chunk(s)）。日志：`city decor: scanned 169 chunk(s) r=94 around pod (120, 86) in 33235 ms (chunk load 25405 ms, scan 7822 ms), replaced bookshelf 1192, chest 63, container 633 (dumpster 41, garbage_can 36, barrel 556) failed 0`。
- pool.json：只改 cyber_data_center：borderMargin 48→220（边界半 132 容下城市搜索半径；出界会扣血）、story 改街区搜刮/通缉调；cyber_hideout story 与 HideoutNetrunner 未动。
- 新类 `dimension/CityHeat`（@EventBusSubscriber GAME，只对 spec.id=cyber_data_center 维度）：阈值 15/35/60/90/130；RightClickBlock 开容器（ChestBlock/BarrelBlock/ShulkerBoxBlock/CYBER_CRATE/BE instanceof RandomizableContainerBlockEntity）+8（维度+坐标去重只记一次）；BreakEvent 每块 +1、容器 +4；每 20 tick actionbar（`§c通缉 Lv.2 §7热值 40/60`，未到线 `§7热值 x/15`）；升档 chat 剧情短句；≥Lv1 首队 3s 后、之后每 30-45s 在玩家 8-16 格露天安全地面（脚/头空气、脚下实心、无液体、不在撤离舱保护区、与玩家高差≤6、canSeeSky）刷队：Lv1 2 僵尸 / Lv2 2+1 骷髅 / Lv3 3+2 / Lv4 3+2+1 追猎者 / Lv5 4+2+1；追猎者=cyberzombie 40 血 / +3 攻 / 1.2 速 / 名「追猎者」；同维度追兵上限 12（PURSUER_TAG 计数）；5 分钟没涨热值每 5 秒 -1；`forget` 在 RaidDimensionFactory.remove，`reset` 在 ServerEvents.onServerStarted，tick 挂 ServerEvents.onServerTick。离线探针验 tierOf：14→0、15→1、34→1、35→2、59→2、60→3、89→3、90→4、129→4、130→5。
- 新类 `dimension/CityInformant`：撤离舱旁地面刷 `adm:dialogue_npc`「线人」（NoAI/无敌/PersistenceRequired/setDialogueFile=dungeonmanager:city_informant），3 节点短句树 intro（街区规矩）/how（怎么搜）/heat（通缉会怎么样）+「再问别的」「明白了」；getChunk+setChunkForced，进本 release、拆维 forget；没装 adm 只 log。实测 `city informant spawned at 114, 65, 86 in dungeonmanager:raid_1 (admNpc=true, dialogue=dungeonmanager:city_informant, chunk 7 5 forced)` + `released forced chunk 7 5`；JSON 用 adm jar `NpcDialogueDefinition.fromJson` 离线校验通过（3 节点、choices next/close 正确）。lang 加 `entity.dungeonmanager.city_informant`（线人 / Informant）。
- 补刷放开地表：`RaidSupplement` indoorOnly 只对 cyber_lab / cyber_hideout 生效，cyber_data_center 不限制；实测 `spawned 18 supplement mob(s)`。
- 修 `WorldIsolationEvents`：NEON_SPEC_IDS / NEON_STRUCTURES 加 cyber_data_center（原来不在 → onEntityJoinLowest 会把 cyberskeleton/cyberzombie 当非霓虹副本取消、LivingDrops/开箱剥 createcybernetics 物品，追兵和城市箱子战利品都靠这条放行）。
- 实测 quickplay cyber_data_center（citytest_agent 存档拷贝 + datapack tick 140）：`city background ready (CityWorldChunkGenerator, settings dungeonmanager:cyber_raid, biomes 53)` → `locate -> 112, 0, 64` → `bbox 45x18x45` → `extraction pod built at (120, 65, 86)` → `entrance aid: skipped (... buried=false)` → decor（结构内 chest 7）→ city decor → 线人 → `preparation built in 37916 ms` → `spawned 18 supplement mob(s)` → `entered dungeonmanager:raid_1 (Cyber Data Center / dungeonmanager:cyber_data_center) at pod (120.5, 66.0, 87.5)`；dungeonmanager 无 ERROR；已杀进程、删测试存档。部署 jar md5 `5846848c4c10feb6e970dc6b023a0b6e`。
- 未实测 / 代价：准备期 38s（169 区块生成 25.4s + 扫描 7.8s，玩家等 boss 栏；嫌长可把 CITY_SCAN_RADIUS 降到 64→81 区块）；右键开箱/破坏涨热、actionbar、升档 chat、追兵刷出与追猎者属性、5 分钟衰减、adm 对话窗右键交互都需人工实机验证；门洞旋转后的朝向、地表起伏处建筑底边可能露缝；半径 94 内强制区块进本 release 后若被卸载重生成会退回原 CityWorld 外观（默认视距下一般不会）；城市容器换成加密储物柜后外观统一（原 cityworld 战利品表不变）。


### D-219 第三章城市装饰与战利品修正：金属书架 + 只换带 LootTable 容器 + CityWorld 垃圾表重映射（2026-12-21）
用户反馈：城市书架换 `cityworld_cyberpunk:server_rack` 不搭、机箱掉 3 本书不合逻辑；CityWorld 自带 dumpster/garbage_can 战利品表是原版垃圾（rotten_flesh/paper/bone 等），且 556 个木桶被换成空 `CYBER_CRATE` 满城空箱还触发通缉。追加纠正：不要原版木书架，也不要用 server_rack。
- 新方块 `dungeonmanager:metal_bookshelf`（`DungeonManager.METAL_BOOKSHELF`，普通整方块，strength 1.5F / METAL，无 BE、无自定义类）；blockstate/model/item 模型用 `minecraft:block/bookshelf` 书本侧板 + `cityworld_cyberpunk:block/furniture/chrome` 金属框架（顶底盖板 + 四角立柱）；lang `block.dungeonmanager.metal_bookshelf` = 金属书架 / Metal Bookshelf；创造页签已加。掉落走 `data/dungeonmanager/loot_table/blocks/metal_bookshelf.json`：`alternatives` + `match_tool` 带 `minecraft:enchantments` silk_touch min 1 → 掉方块本身，否则 `minecraft:book` ×3。撤掉 `RaidCyberDecor.onBlockDrops`（BlockDropsEvent 拦截 server_rack 掉 3 本书）与 `CYBER_DIMS`/`isCyberDimension`，`RaidCyberDecor` 不再挂 `@EventBusSubscriber`。
- `RaidCyberDecor.apply`（第一章等结构 bbox）与 `applyCity`（第三章 r=94 城市）的 bookshelf 都统一换成 `dungeonmanager:metal_bookshelf`；日志 `cyber decor: replaced bookshelf N -> metal_bookshelf, chest C, brewing B ...` / `city decor: ... replaced bookshelf N -> metal_bookshelf, ...`。
- 城市容器只替换**真正带 LootTable 的容器**：扫描 dumpster/garbage_can/chest/trapped_chest/barrel，读 BE（`instanceof RandomizableContainerBlockEntity` + `getLootTable()!=null`），无 LootTable 的跳过（skippedEmpty，保持原方块不动）；有 LootTable 的保留 NBT（LootTableSeed/Items/CustomName）并把 LootTable 改写后写入 `cyber_crate`。`remapCityLoot` 规则：`cityworld_cyberpunk:chests/dumpster`→`dungeonmanager:chests/city_dumpster`、`garbage_can`→`city_garbage_can`、`shop_cyberdecks`→`city_shop_cyberdecks`、`shop_noodle_bar`→`city_shop_noodle`、`shop_street_doc`→`city_shop_doc`、其他 `shop_*`→`city_shop_cyberdecks`；另发现 CityWorld 本体 ContainerLoot 会给建筑里的木桶/箱子挂 `cityworld:chests/*`（modern/building、warehouse、nightstand、shop_* 等原版杂物/金币表），也一并重映射：food/bakery/cafe/grocer/butcher/fishmonger/greengrocer→`city_shop_noodle`，pharmacy/hospital/apothecary/medical→`city_shop_doc`，shop*→`city_shop_cyberdecks`，其余（building/warehouse/nightstand/bunker…）→`city_garbage_can`；`minecraft:chests/*` 保留原表。日志带 `loot tables {...}` 映射计数。
- 新战利品表（均 `minecraft:chest`，无金币，只用现有 mod 物品）：`city_dumpster` 3-6 抽主池（component_wiring/diodes/led/mesh/fiberoptics/actuator/ssd/graphicscard、raw_data_fragment、plastic_sheet、crushedtitanium、titaniumnugget）+ 3-6 抽 15% quickhack_shard ×1-2 + 30% 食物 + 12% 药（neuropozyne/potion autoinjector）+ 3% 报废义体件（tag scavenged_cyberware）；`city_garbage_can` 1-3 抽主池 + 1-3 抽 8% quickhack_shard ×1 + 25% 食物 + 6% 药 + 1.5% 报废义体件；`city_shop_cyberdecks`（元件/数据碎片/25% microprograms 碎片/10% quickhack/10% 报废义体）；`city_shop_noodle`（fastfooddelight/provisionersdelight/farmersdelight 食物）；`city_shop_doc`（potion/empty/neuropozyne autoinjector、免疫抑制剂说明碎片、12% 报废芯片槽/义眼、8% quickhack）。77 个 dumpster/garbage_can 期望 quickhack 约 47+，足够 CARRY quickhack_shard×4；结构内 netrunner 箱未动。
- 实测 quickplay cyber_data_center（citytest_agent 存档拷贝 + datapack tick 140）：`cyber decor: replaced bookshelf 0 -> metal_bookshelf, chest 7, brewing 0`；`city decor: scanned 169 chunk(s) r=94 ... replaced bookshelf 1192 -> metal_bookshelf, replaced container 685 (dumpster 39, garbage_can 41, chest 63, barrel 542), skippedEmpty 14, failed 0; loot tables {...}`（其中 542 桶来自 cityworld:chests/modern/building 147、warehouse 291、nightstand 29 等 + shop_*，全部重映射；仅 2 个 minecraft:chests/simple_dungeon 保留）；进本 `TestPlayer entered dungeonmanager:raid_1 (Cyber Data Center / dungeonmanager:cyber_data_center)`；dungeonmanager 无 ERROR、无 loot table 解析错误（仅其他 mod wares/generatorgalore 原有解析错误）、无 metal_bookshelf 模型/blockstate 报错；已杀进程并删临时存档。部署 jar md5 `3d0a1e560297e069e0b88dd9df9c9548`。
- 未实测：实机打开 city_dumpster/city_garbage_can/city_shop_* 看实际掉落列表与 quickhack 出率（按 loot table 权重静态核对）；金属书架破坏/精准采集掉 3 书/掉方块本身的实际挖取验证（仅确认 loot JSON 已进 jar 且运行时无解析错误）；右键金属书架/开箱触发通缉热值联动。

### D-220 用户连发的 11 个候选 mod 暂不加入，留作素材库（2026-12-22）
用户：「这些都是不错的素材，先不加以后再说」。不装任何 jar、不动实例 mods/。
- 版本核实结论（详见 `facts.md`「用户 2026-12-21 深夜~12-22 零点提的 11 个候选 mod」）：只有 4 条有 1.21.1 NeoForge 文件——Witcher Creatures（0.7.0，26.3 已到 0.8.0）、Orient's Hotpot Chronicles 火锅（0.3.1-alpha）、Crazy Hunters Manhunt AI（3.1.0）、Straja（21.1.x，需 Envelope 0.6.2+）；卡 1.20.1 Forge 的四条是 The Outriders Anomaly Infection、METRA ULTIMAL、Project Ascension（还必需 BioForge 2.2）、Make Tarkov（`extraction-raid-forge-*`，本身是搜打撤玩法）；The_Stalker 只有 26.3/26.4；Soul Link Speedrun 只有 Fabric（1.21.11/26.1/26.2）；「cosy-fair还有游乐场」链接 404，slug 未核实。Voice Physics 版本够但是 Simple Voice Chat 附属，包内没前置。
- 以后真要挑的顺序（我的判断，用户未拍板）：Manhunt AI 接「撤离阶段追猎」线（D-070 三方向之一）、Witcher Creatures 当某一界的怪源、火锅当空岛生活玩法；Straja 因自带第二套硬币经济 + 罗马尼亚语，除非改用它替 `mcpack_economy` 否则不装。
- 状态 active（= 暂不加入，素材备选）。

### D-221 Moog's Voyager Structures 独立成「遗构」系列，三本分开入口不随机（2026-12-22）
用户：「先做，分开入口不要随机。浮空就正常做，像 wda 的浮空结构」。
- 装 `MoogsVoyagerStructures-universal-1.21-5.2.1.jar` + 前置 `MoogsStructureLib-neoforge-1.21.1-4.1.1.jar` 进实例 mods。jar 内 `mods.toml` 声明的许可是 **LGPL-3.0**（Modrinth 项目页标 MIT，以 jar 为准），可改可分发。
- 加系列枚举 `RaidSeries.MVS`（`gui.dungeonmanager.series.mvs` = 遗构 / Voyager），`RaidSeries.of()` 里 `"mvs".equals(namespace)` → MVS，放在 CYBER 判断之前。理由：WDA 的难度 1 档是「合并成一行随机抽」（`RaidTier.options()` 对 `difficulty==1` 且非袭击的条目 `continue`），MVS 混进去就没有确定入口；单开系列后三本各自一行，`RaidPreparation` 本来就用 `Set.of(target)` 单条白名单，放置逻辑一行没改。
- `pool.json` 加三条，全 `difficulty: 2`（>1 才单列）、`kind: overworld`、`borderMargin: 40`、`entryTime/holdTime: -1`：`mvs_red_tower`（`mvs:red_tower`，41×48×41，24000 tick=20 分，KILL skeleton×6 + CARRY arrow×16）、`mvs_mine_with_campsite`（29×15×48，21600 tick=18 分，KILL zombie×6 + SUBMIT raw_iron×6）、`mvs_ocean_tower`（32×44×30，24000 tick=20 分，KILL drowned×6 + CARRY prismarine_shard×8）。三条都是原版怪 + 原版材料，零写死属性，不碰 WDA 那批。
- lang：zh_cn 加 `series.mvs` 与三本中文名（赤红高塔 / 矿坑营地 / 望海塔），en_us 同步。
- 实测（2026-12-22 quickplay 启动到主菜单）：`Moog's Structure Lib 4.1.1 (moogs_structures)` 与 `MoogsVoyagerStructures 5.2.1 (mvs)` 均正常注册、`loaded bundled raid pool (50 entries)`、latest.log 里 `ERROR` 计数 0。部署 jar md5 `4e9d0a459eea0223a8e71e49b98521a0`。
- 三本逐本实测（quickplay「新的世界」+ 存档 datapack `minecraft:tick` 在第 140 tick 执行 `/dungeon test <id>`，测完删包删 `dimensions/dungeonmanager`）：
  - `mvs:red_tower`：locate 1072/12768 → `bbox 65x97x65`，`surface 134~136`、`top 148~150`（塔身高约 14 格），`entrance aid: skipped (buried=false, openColumn=true)` 即露天地表塔不用挖竖井，`preparation built` 5.0~5.7s，`TestPlayer entered ... clock started (24000 ticks)`。locate 耗时 3.2s / 25.3s。
  - `mvs:mine_with_campsite`：locate 1472,0,0 → `bbox 72x51x53`，`top 88 vs surface 63`，同样 skip entrance aid，进本成功（21600 ticks）。locate 6.8s / 21.6s。
  - `mvs:ocean_tower`：locate -12752,0,3920 → `bbox 32x44x30`，`top 78 vs surface 74`，进本成功（24000 ticks）。**locate 46.8s / 97.7s** —— 海洋群系在该维度稀疏，搜索距离 13340~17380 格，明显比其他两本慢。
  - 三本都 `kind: overworld` 走默认回退生成器，`#mvs:is_overworld` / `#mvs:is_ocean` 群系 tag 在副本维度里能匹配，jigsaw 依赖 `moogs_structures` 正常。
- 测试方法坑：玩家已在副本维度里再执行 `/dungeon test` 会被 `RaidPreparation.enter` 的 `already inside another raid` 挡掉（`preparation ... aborted`，维度留着等清理）。连测多本必须先 `/dungeon leave` 再 test，否则第二本只建维度不传送。
- **三本结构自身没有怪（2026-12-22 解析 NBT 确认）**：`entities` 段全为 0、无任何写死 `Health`/`ArmorItems`；刷怪笼共 15 个（`ocean_tower` 14 + `mine_with_campsite_lower` 1），但 `SpawnData.entity` 是空 compound、`SpawnPotentials` 空数组 —— **空笼，不刷任何东西**。`mine_with_campsite_lower` 里那两处 `minecraft:skeleton` 是 `skeleton_skull` 装饰方块，不是怪。容器倒是足量且都挂 MVS 自家战利品表：`red_tower` 112 桶 + 8 箱（common 34 / uncommon 17 / treasure 2）、`ocean_tower` 16 箱（common 9 / uncommon 5 / treasure 2）、`mine_with_campsite` 主体 12 + lower 14 容器（general 5 / rare 4 / abandoned 2 / houses_* 11）。`WorldIsolationEvents.cleanContainerLoot` 只摘 `createcybernetics:*`，不动这些表。
- **由此暴露的卡关风险**：`RaidSupplement.spawnFor` 对 `minecraft` 命名空间的实体直接 `continue`（只补 mod 怪），而三本撤离条件全是「杀 6 只原版怪」→ 补刷不兜底，怪只能靠副本维度自然刷；白天露天塔里刷不够 6 只骷髅/溺者就撤不出去。要么把条件换成搜刮类（改动仅 `pool.json`），要么放开 `RaidSupplement` 支持原版怪（同时得处理白天露天僵尸骷髅烧死的问题）。
- 未实测：进终端 UI 点「遗构」栏三本（走的是同一条 `preparation started` 路径，但 UI 分组与按钮翻译没实际看过）、实际战利品与刷怪密度、20 分钟限时在三本里的松紧。
- 浮空那批（MSS / Moog's Soaring Structures）按用户「浮空就正常做，像 WDA 的浮空结构」处理：WDA 的 `heavenly_*` 三本本来就跑得通，照它的 entryTime/holdTime 配即可，不进这一轮。
### D-222 刷怪笼填充：只补作者没给的，不覆盖作者已给的（2026-12-22，状态 active）

**决定**：`dungeonmanager` 在准备期多跑一道 `RaidSpawnerFill`，按 `pool.json` 的两个新字段给结构配怪：

- `spawnerMob`：这一局要往笼子里放什么怪（实体 id，空 = 不干预）
- `spawnerCount`：这一局总共要有几个笼子在刷（作者自己填好怪的笼子算数，不够才填空笼、再不够在结构内部补放）

当前配置：`mvs_red_tower` = 6 只 `minecraft:skeleton`（它一个笼子都没有，全靠补放）；`mvs_mine_with_campsite` = 目标 4 个，作者那 1 个 skeleton 笼保留，补 3 个 zombie；`mvs_ocean_tower` = **不配**（作者已经给了 14 个 drowned 笼，再塞就是画蛇添足）。

**为什么这么切**：
- 玩家「铁套进去被抽飞 / 进去是空副本」两个抱怨是同一件事的两头：MVS 的建筑做得好但**笼子要玩家走近 16 格才启动**，撤离舱在建筑外，所以进门那一段永远安静。补放位置因此圈在结构中心 6~22 格内，走几步就该撞上，不是绕完整座塔才碰到东西。
- 作者的笼子一律不动。起初我写成了「按主题覆盖所有笼子」，实测发现望海塔 14 个是配好的 `drowned`（4 只/6 nearby/10~40 秒），覆盖等于把密度砍到四分之一，属于没事找事。改成「作者笼子算数、只补差额」。
- 我们补/填的笼子用保守参数：每次 1 只、附近最多 3 只、20~60 秒一次，避免十几个笼同时开火把前期玩家压死。
- 只改数据（`pool.json` 两条字段）+ 一个新 pass，不新增结构、不往建筑上贴东西，符合改动纪律的「先改数据、再改机制」。

**实测（2026-12-22 本机 `/dungeon test` 连跑两本）**：
- `mvs:red_tower`：`scanned 0 spawner block(s); filled 0, placed 6 (4183 ms, 6x minecraft:skeleton)`，6 个笼子落在 `center -1392,0,-4960` 周围 6~22 格；进本后 45 秒采样 `SKEL_1200` **18 只骷髅**。
- `mvs:mine_with_campsite`：`scanned 1 spawner block(s); filled 0, placed 3 (2864 ms, 3x minecraft:zombie)` —— 作者那 1 个笼子保留；进本后 45 秒采样 **19 只骷髅（作者笼刷的）+ 15 只僵尸（补的）**。
- 前一轮对照（覆盖写法）：`mvs:ocean_tower scanned 14, filled 5` 把作者笼改成 1 只/20~60 秒后，进本 40 秒内 `DROWNED` 采样 0 只 —— 反证覆盖是错的。

**已知未解决**：玩家站在撤离舱不动时，离笼子超过 16 格的那些仍然不刷（原版 `RequiredPlayerRange` 行为）。这不违背「可推进」，但意味着「进门先安静一段」是常态。要做「一进门就热闹」得另加一条「入口附近必刷点」的规则，不在这一条里。

**测试方法坑（继承 D-221 并补充）**：`raidtest` datapack 的 `raidtick` 记分板会在结束时被设成 `-1000000`，下次启动得先 `execute as @a[scores={raidtick=-1000000..-1}] run scoreboard players set @s raidtick 0` 复位，否则 tick 函数要跑 100 万 tick 才触发。

### D-223 汇流来世（Confluence: Otherworld）试装后全部回滚（2026-12-21）
状态：`superseded`（当晚即回滚；记录移入 `archives/D-223-汇流来世安装与回滚.md`）
- 用户 21:46 群里让装「汇流来世」，装上后进世界崩，报错分析后用户要求「把你加的东西都删掉」。
- 两版都不行：1.2.15 与 Unified Mana 0.18.2 的汇流法力桥 mixin 冲突（`@Shadow int getMaxMana()` vs 1.2.13+ 的 `float getMaxMana()`），注册阶段崩、起不到主菜单；降到 1.2.11（`ManaStorage.getMaxMana()` 还是 int，但要求 Curios 9.5.1）后能起主菜单，进世界渲染区块时 `NoSuchMethodError: ModelQuadView.getLightFace()`（`confluence.mixins.json:integration.sodium.BlockRendererMixin` 按别的 Sodium 版本编的，本机 Sodium 0.8.15 没这方法）。Unified Mana 0.18.2 / 0.19.0-beta / 0.20.0-beta 都不支持 1.2.13+，所以 1.2.15 那条路也堵着。
- 回滚：删 `ConfluenceOtherworld-…1.2.11….jar` + `geckolib-neoforge-1.21.1-4.9.6.jar`，Curios 9.5.1 → 恢复 9.6.1；mods 61 → 59 文件。汇流生成的 11 个配置（confluence-*、confluence_magic_lib-*、datatrap/opallight/particlestorm/terra_curio/trackers）挪到 `mcpack-dev/confluence-staging/generated-configs/`；jar 与 Curios 备份留在 `mcpack-dev/confluence-staging/`。回滚后起主菜单 55.9s、0 ERROR、日志无汇流。
- 存档提醒：21:46 崩之前进过一次「新的世界」，存档被写过（level.dat / region / entities / data/neoforge_data_attachments.dat），12-17 之后无备份，没法回滚；下次进世界需确认正常。
- 教训：装大 mod 之前先查它自带哪些 mixin 集成（Sodium/Curios 这类），版本对不上不是「能启动」就算完，要进世界。

### D-224 汇流来世重新加入：1.2.15 + 删掉 Unified Mana 的汇流法力桥（2026-12-21）
状态：`active`（启动到主菜单 + 进「新的世界」通过；视觉/饰品实际效果待实机）
- 用户要求重新加入，「汇流来世法力桥与其他冲突就把它删掉，饰品部分必须保留，其他可斟酌改或删」。
- 选用 **1.2.15**（2026-12-21 最新，sha1 `12c884cd…`；1.2.15 已彻底移除 Sodium 集成 mixin——1.2.11 版那个 `integration.sodium.BlockRendererMixin` 正是 21:46 崩溃的根源，本机 Sodium 0.8.15 没有 `ModelQuadView.getLightFace()`；静态核过 1.2.15 jar 无任何 `getLightFace` 引用），配 `geckolib-neoforge-1.21.1-4.9.6.jar`（sha1 `56a92ca5…`），Curios 保持 9.6.1（1.2.15 要求 ≥9.6.0）。mods 59 → 61。
- **法力桥处理（按用户指令删掉）**：Unified Mana 0.18.2 的 `ConfluenceManaStorageMixin` 对 1.2.13+ 的 `float getMaxMana()` 失效（它 @Shadow 的是 `int`）。做法：解压重打包实例里的 `unifiedmana-1.21.1-neoforge-0.18.2.jar`，从 `unifiedmana.mixins.json` 移除 `confluence.ConfluenceManaStorageMixin` 这一条（30 → 29 条），md5 变 `63047c2808e88c3aaf3cb5c0a7b07c7a`（原版 `912365fd…` 备份在 `mcpack-dev/confluence-staging/unifiedmana-0.18.2-orig.jar`）；config `unifiedmana-common.toml` 的 `confluence_enabled = false`（`IntegrationManager.isActive` 读它，provider 变成不可用，`ConfluenceBridge$1.getCapacityUmp` 里那句 `ManaStorage.getMaxMana()I` 就不会被调用），`unifiedmana-client.toml` 的 `hide_native_mana_bars = false`（让汇流自己的蓝条显示出来）。其余集成（glyphcastmana 100 UMP 源）不受影响，日志 `Active source providers: 1`。
- **饰品保留**：汇流自带 TerraCurio 1.3.4（jar-in-jar），Curios 9.6.1 不动；饰品/Cuio 槽位相关 mixin 只剩 `integration.curios.CuriosServerPayloadHandlerMixin`（1.2.15 不再引用 Curios 的 `getFortuneLevel`，所以 9.6.1 兼容）。
- **改了一个数据**：`confluence-common.toml` 的 `Spawning.doMeteoriteSpawning = false`（防陨石砸空岛基地）；其余全省默认（含 NPC 生成、血月等事件，事件只在 `Level.OVERWORLD` 触发，源码核过）。
- 新发现：1.2.15 自带 **`confluence:xen` 维度**（`data/confluence/dimension/xen.json` + dimension_type），进存档时会新建这个维度（日志 `Saving chunks for level …/confluence:xen`）。怎么进、要不要让它出现在我们的世界里待定，见 open-questions。
- `confluence:xen` 定性（2026-12-21 晚）：`XenChunkGenerator` 是固定 `the_void` 群系的纯虚空、无地形、384 高、原版天光；jar 里没有任何代码/物品/传送门引用它（连 `confluence:xen` 字符串都没有），lang 也没名字 → 是留坑维度。用户说「不管了」→ 不接入、不处理，存档里多出的 `dimensions/confluence/xen` 空目录放着。
- 实测：主菜单 80.3s、`Game took` 正常、0 ERROR/FATAL；`--quickPlaySingleplayer 新的世界` 直接进存档，日志 `Saving and pausing game...`（进世界成功、暂停菜单），无新 crash-report；此前 21:46 的 Sodium 崩溃不再复现。世界群系注入仍注册（`Registered 3 overworld biome regions and 2 nether biome regions`），只影响主世界新生成的区块。
- 待办：实机看饰品栏/汇流 UI/新群系生成/`confluence:xen` 怎么进；汇流物品仍未进 `prices.json` / `shop.json`；Unified Mana 更新时要重做一次 jar 补丁。

### D-225 单独搬入「九头蛇心脏」：新建 hydra-heart 小 mod（2026-12-21）
状态：`superseded`（2026-12-23 用户「去掉九头蛇心脏，保证完全和 GitHub 一致」→ hydra-heart 从仓库与实例删除，记录移入 archives/D-225-九头蛇心脏.md）
- 用户要求：搜冰火传说（Ice and Fire: Dragons）里的九头蛇心脏，「把它单独加入 MC」。
- 事实：冰火传说 1.21.1 没有版本（Modrinth/CF 最新是 1.20.1：`iceandfire-2.1.13-1.20.1-beta-5.jar`，2024-08），整包装不进本包；所以只搬这一件。
- 来源（LGPL-3.0-only，GitHub `AlexModGuy/Ice_and_Fire` 分支 `1.20`）：`ItemHydraHeart.java`、`assets/iceandfire/textures/item/hydra_heart.png`（699 B）、`models/item/hydra_heart.json`、`lang/zh_cn|en_us.json` 里 `item.iceandfire.hydra_heart*` 三条。原版行为：`stacksTo(1)`；在快捷栏 0-8 槽时看已损失血量给药，amplifier 0/1/2/3 对应受伤即 生命恢复 I、<75% II、<50% III、<25% IV（我之前把显示等级说低了一级），满血不给；时长 900 tick、`ambient=true`（无粒子），已有同效且等级不低于目标档就不覆盖。
- 2026-12-21 晚按用户要求加低血档：<10% → amplifier 4（生命恢复 V）。最初还加了 <5% → VI，用户随后要求删掉，最终档位是 **受伤 I / <75% II / <50% III / <25% IV / <10% V**。最终 jar `hydraheart-1.0.0.jar` md5 `d9568e51d5bbed25c7b691ca9674a59a`（中间版 `2fbbf110…` 含 VI 档，已作废），启动 82.5s、0 ERROR、`Hydra Heart 1.0.0` 正常加载。
- 落地：新建 `mcpack-dev/hydra-heart`（无 Gradle，复用 killpop 的 build.sh 模板与 `libs/`），modid `hydraheart`，物品 id `hydraheart:hydra_heart`；自己注册创造页签「九头蛇心脏」（1.21.1 的 `CreativeModeTabs.INGREDIENTS` 是 private，加不进原版页签）；tooltip 两条灰字照原文，lang zh_cn/en_us 都有。jar `hydraheart-1.0.0.jar` 7,299 B md5 `db8ed0e2e0282d071b248d85d05dd1b4`，已拷进实例 `mods/`（61 → 62 个文件）。
- 实测：`--quickPlaySingleplayer 新的世界` 启动 90.0s、日志 `Hydra Heart 1.0.0 (hydraheart)` 已加载、0 条 hydraheart 相关 ERROR、无缺失模型/贴图警告、进存档正常（`Saving and pausing game...`）。已杀进程。
- 待定：怎么获得（现在只有 `/give @s hydraheart:hydra_heart` 和创造页签）、要不要进 `prices.json` / `shop.json`、要不要挂到某个 boss 掉落或做合成；数值是否要按本包战力线调（现在是原版冰火的数值，等价「随身小再生」）。

### D-226 副本内容隔离：拦掉汇流来世的怪 / 矿植 / 洞穴，副本维度只留自己那套（2026-12-21）
状态：`active`（实测通过，见下）
- 用户要求「保证汇流来世的内容（群系、生物等）不参与到其他副本，各个副本隔离」。
- **查出来的漏点**：汇流 1.2.15 的内容挂法分四类——
  ① 群系：`ConfluenceBiomeInjector.install` 只遍历 `Registries.LEVEL_STEM`（overworld/nether/end），按 `BiomeSource` 实例挂 handler，`MultiNoiseBiomeSourceMixin` 没 handler 就透传原版 → **副本维度（运行时新建、不在 LEVEL_STEM）本来就是原版群系，不受影响**（javap 1.2.15 的 install 核过）；
  ② 结构：走结构集白名单（D-030 那套 `RaidCuration`），副本只留本 spec 命名空间的结构，`confluence:` 的结构进不来；
  ③ **生物**：23 个 `neoforge:add_spawns` 挂在 `#c:is_overworld` / `#c:is_forest` / `#c:is_desert` / `#c:is_beach` / `#c:is_ocean` / `#c:is_jungle` / `#c:is_snowy` / `#c:is_swamp` / `minecraft:mushroom_fields` / 下界各群系等**原版群系 tag** 上 → 副本维度用的就是原版群系 → 会刷；
  ④ **地物/洞穴**：24 个 `add_features`（金刚石/叶绿/琥珀/寒晶矿、宝石树、花、苔…）和 3 个 `add_carvers` 同样挂原版 tag → 副本里会挖出汇流的矿、长它的树和花、多出它加的洞穴。③④ 是真正的漏点。
- 处理（新代码，全在 dungeon-manager）：
  - 新增 `isolation/RaidContentGuard`：隔离命名空间集合（现在只有 `confluence`）+ 判定三入口（生物 / PlacedFeature / ConfiguredWorldCarver），按注册表对象身份 WeakHashMap 缓存「这个对象是不是被隔离的」，稳态每次只做一次 map 命中；
  - `ServerEvents.blockCataclysmMob` 泛化成 `blockForeignMob`：副本维度里 `confluence` 命名空间的怪一律拦（D-106 的灾变规则保留），`FinalizeSpawnEvent` + `EntityJoinLevelEvent` 两条路都拦（`loadedFromDisk` 的旧实体不碰）；
  - 三个 mixin：`MixinPlacedFeature`（`placeWithBiomeCheck` HEAD 拦地物）、`MixinNoiseBasedChunkGenerator`（`applyCarvers` HEAD/RETURN 把当前维度+registryAccess 塞进 ThreadLocal）、`MixinConfiguredWorldCarver`（`carve` HEAD 拦洞穴）——雕刻线程没有 level 参数，只能这样传维度；
  - 新增调试探针 `debug/IsolationProbe`，`-Ddungeonmanager.probe=isolation` 触发：建一个真副本维度（白名单只 monastery）→ 查群系 → 生成 3×3 完整区块全量扫方块 → 判定群系上的 carver → 塞一只汇流怪和一只原版僵尸对比。
- 实测（`saves/新的世界/isolation-probe.txt` + 日志）：raid_1 群系 `{minecraft=53}`（汇流群系 0 个）；3×3 FULL 区块 5.3s 扫完，非原版方块命名空间 `{}`（汇流方块 0 个）；地物拦截命中 1400 次；副本群系上挂的 carver `{minecraft=159, confluence=57}`，57 个汇流 carver 全部判定拦住；`confluence:harpy` 塞进副本 `addFreshEntity=false / presentInLevel=false`（BLOCKED），原版僵尸 `true/true`（ALLOWED）。
- 代价/注意：每次地物/carver 判定多一次小 map 命中（只在副本维度才算）；雕刻走 ThreadLocal，`applyCarvers` 抛异常时该线程的 scope 会留到下次（下次 HEAD 会覆盖，无实际影响）；`confluence` 这一条写死在 `BLOCKED_NAMESPACES`，以后要拦别家 mod 往里加就行。jar `dungeon-manager-1.0.0.jar` md5 `ee88ffd5b33357a80c1f32fb6220e0c6`，已进实例。
- 没动的地方：汇流物品（矿/宝石/花掉了才有）不进副本是因为矿都不长了；它的钱币/战利品只有怪死才掉，怪拦了就没有；主世界和它自己的 `confluence:xen` 维度照旧。

<!-- 以下为本工作区并行会话的赛博方案记录，pull 时与远端 D-223~D-226 撞号，已重编为 D-227 -->

### D-227 霓虹界系列方案 v2.0（草案，待拍板）（2026-12-22）
状态：`proposed`
（编号说明：本条原记 D-223，2026-12-22 pull 时发现远端已用掉 D-223~D-226 给汇流/九头蛇/内容隔离，故重编为 D-227；内容是同一份赛博方案记录）
用户要「赛博系列副本方案」。出 `knowledge/cyberpunk-series-plan-v2.md`（取代 v1.0，v1.0 早已按 D-181/D-197 作废）。核心判断：
- **4 章收官，不加中间章**：1 `cyber_lab` 只教义体 → 2 `cyber_hideout` 只教网潜 → 3 `cyber_data_center` 练搜刮+通缉 → 终章 `cyber_tower` 潜入偷数据。不做解锁门，顺序靠料卡（终章 jack in 要同轴端口义体，端口只在后面章节出）。
- **终章不造 boss 实体**：「炮台」没有现成骸子（57 个 jar 扫过，0 个 turret 类实体），接 smasher（150 血 / 18 攻 / 灾厄系，mod 自带、原本当林地府邸 boss）+ cyberspace（per-player 程序化维度 + ICE + BreachProtocol）→ 物理层看门、数据层偷东西，撤离条件走现成 `CARRY`，不写新条件类型。
- 场景 = 自制一栋竖向大厦 NBT（60×90×60 四段）+ CityWorld 当背景（不借整城）；热值复用 `city_heat`（`CityHeat`）只加 jack in 源，Lv5 锁舱放最后做。
- 明确不做：撤离舱旁搭东西、自制 boss 实体、自制「中枢核心」物品、再扫 169 区块做城市替换（第三章准备期 38–44s 的账）。
待拍板：4 章收官 / 中枢改「smasher 看门 + 赛博空间偷数据」/ 45 分 + 杀 6 + 带 1 盘。用户点头才动代码。

**修订（同日，用户「可以再拉长一点，剧情是受战力分层影响的」）→ v2.1**：章节由 4 拉到 6 —— 1 `cyber_lab`（T0→T1）→ 2 `cyber_hideout`（T1）→ 3 `cyber_data_center`（T1→T2）→ 4 `cyber_ripper` 义体诊所·黑市（T2，用 mod 自带 `createcybernetics:ripper_clinic` 9×7×14 + 街区背景，25 分，本章关热值当补给喘息）→ 5 `cyber_fbc_lab` 义体装配厂（T2→T3/T4，自制约 60×30×60，出 FBC 套件，敌人最强）→ 6 `cyber_tower`（同前）。战力刻度 = Humanity 改造率（基础 100，FBC 型号 64/96/104）；剧情分层 = 中枢通过义体固件读改造率 → 敌人档位按玩家改造率调、三个 NPC 台词按档切分支、终章低改造潜行/高改造硬闯双路。不写硬门槛，改造率只当叙事 + 敌人分档。
修订后待拍板：六章长度与顺序 / 改造率驱动难度这套做不做 / 第 4 章用现成小诊所还是自制黑市。

**进度道具（同日，用户「进度道具可以设置为入场和撤退条件，避免蛮力打到后面不知道怎么办」）**：采纳，写进 §3.3。现状核准：撤离条件已有 `KILL`/`SUBMIT`/`CARRY`/`RAID_ENDED`，**入场条件完全没有**（`RaidPortalMenu.startRaid()` 直接 `RaidPreparation.begin()`，不查背包）。链条用 mod 自带的 `data_shard_infolog_*` 情报碎片一章一份（前章撤出带出、后章入场带入），**不用植入体件当钥匙**——cyberdeck/端口/ICE/FBC 一装上背包就没了，装完反而进不去。链条：入门指南 → Cyberdeck 手册 → 安全简报 → FBC 指南 → CPU 安装文档 → 中枢数据盘；终章入场要 CPU 安装文档（等于把「放弃人性」那条路摆在进门前）。实现：`RaidSpec` 加 `entryRequirements` + `RaidPoolLoader` 解析 + `startRaid` 校验（缺件只说缺什么，不解释去哪拿）+ 详情页显示。待实测：碎片插进芯片槽后还算不算在背包里，决定这条链成不成立。

**补丁（同日，用户「中枢可不可以关闭你的握手」）**：承认这条是漏洞 —— 能读就能写。补丁全部用现成机制：中枢 = 有 cyberdeck 的持有者，能发的就是 `microprogram_*`（toggle_off / reboot / corrupt / drain），玩家用 `brainupgrades_iceprotocol`（75% 拦截）挡，终章中期变成一阶段；中枢不动全城是因为居民装的是有签名的授权固件（政策分级：登记→征费→断件→派 smasher）；玩家临时拆件无效，因为中枢记**历史峰值**（一条 SavedData）；超过 100 Humanity 的型号（DRAGOON 140 / GENOS 141 / KILDARE 128 等）现成路径只有 CPU 换 Data Integrity（成就文本就是「放弃你的人性」），且只能在床上恢复 → 战力分层从两条路变三条路（低改造潜行 / 高改造硬闯 / 放弃人性最强最脆）。详见 `cyberpunk-series-plan-v2.md` §3.1。

**引导（同日，用户「攻防这种玩法太新颖，需要引导教程」）**〔已被下面「向导」一条取代，保留记录〕：四层引导写进 `cyberpunk-series-plan-v2.md` §3.2 —— 层0 只改数据（`cyber_netrunner_kit` 必出 `scavenged_iceprotocol`、`city_shop_cyberdecks` / `cyber_data_cache` 低频出、补 3 条 lang）；层1 用 mod 自带 `data_shard_infolog_cyberdeck_security_brief` 当教程文本；层2 第二章一次无害 `behind_you` 演示 + 一句 actionbar；层3 第三章 Lv2 起追兵真发 `toggle_off`（玩家已有 ICE 能挡）；层4 终章常态；兜底 = 第四章医生收费装 ICE。不造新物品、不在 chat 刷术语（D-204）。核出的断链：ICE 全 mod 只在 `hogboy_bartering` 帮派兑换表里出。
**向导（同日，用户「要不义体医生扮演向导，让它教学」）**：采纳。攻防引导从 actionbar/说明卡片改成「义体医生当向导」（`cyberpunk-series-plan-v2.md` §3.2）：第二章只被摸一次不解释，第四章黑市医生才解释（「你身上有东西响过」）并 giveItems 送 ICE，选项按 `humanity_band` 三分支讲处境；第五、六章医生不在场（脱离向导）。已核 adm 0.10.0 的 choice 支持 `requiresItems`/`giveItems`/`setFlags`/`condition`，所以这套基本纯 JSON，只需注册一个自定义条件类型 `dungeonmanager:humanity_band`。

### D-228 霓虹界隔离放行「玩家造的铁傀儡」，修守护协议在赛博副本放不出（2026-12-22）
状态：`active`（jar 已部署，未进游戏实测）

- 用户 2026-12-22 报「赛博世界放铁傀儡提示空间不足，哪怕在大空地」，澄清后是「守护协议里的铁傀儡放不出来」。
- 根因（代码级，见 `facts.md` 同节）：协议放出走 `EntityType.create` → `Mob.spawnType = null`；赛博三本 `noVanillaMobs=true`，`WorldIsolationEvents.onEntityJoinNoVanillaMobs` 只放行 cyber / dungeonmanager / adm 命名空间、`SUPPLEMENT_TAG` 补刷标记、或 spawnType ∈ {COMMAND, SPAWN_EGG, BUCKET, CONVERSION, DISPENSER} → `minecraft:iron_golem` 被 `setCanceled(true)`，`addFreshEntity` 返回 false，`releaseProtocol` 走 discard 并提示「这里放不下铁傀儡」。跟地形/落点无关，所以空地也失败。
- 改动（一个判断，`isolation/WorldIsolationEvents.java`，namespace 判定之后、SUPPLEMENT_TAG 之前）：`if (mob instanceof IronGolem golem && golem.isPlayerCreated()) return;` —— 玩家造的铁傀儡是玩家召唤物，不是这个世界刷出来的怪。顺带修好「绑定傀儡跨维度跟到赛博副本被吞」（`teleportTo` 跨维度重建实体、`isPlayerCreated` 保留 → 同样放行）。
- 没动的：结构 NBT 里原版铁傀儡（`isPlayerCreated=false`）照旧拦；`hostileGolems` 拉敌对逻辑不变；玩家用刷怪蛋放本来就放行（SPAWN_EGG 在名单）。
- 验证：`bash build.sh` exit=0（78 个既存 removal 警告）；jar `dungeon-manager-1.0.0.jar` 889,523 B md5 `14035c8f2e29e2f3b0337921824cd337`，145 个 class 无 0 字节，`WorldIsolationEvents.class` 常量池含 `net/minecraft/world/entity/animal/IronGolem` + `isPlayerCreated`，pool 50 条、mixins/lang/mods.toml 齐；已拷进 `versions\1`（旧 `ee88ffd5…`）和 `1.21.1-NeoForge_21.1.268`（旧 `f84ad7f8…`）两个实例 `mods/`。
- 待实测：重启游戏 → 进任一赛博副本（cyber_lab / cyber_hideout / cyber_data_center）→ 手持已立约协议右键放出，日志应出现 `guardian release: golem … released by … (hp)`；再验证绑定的傀儡跨维度跟进来不被吞。

### D-229 用汇流来世做「泰拉瑞亚风格副本」：内容按泰拉瑞亚规律摆（2026-12-22）
状态：`proposed`（规律清单待用户拍板章节/钥匙环/数值缩放）
- 用户提「制作泰拉瑞亚风格副本，里面的东西遵循哪些规律」。前提是汇流的世界生成/怪/事件全关（`facts.md` 隔离清单），物品与合成保留 → 副本内容全由我们按次序摆。
- 出 `knowledge/terraria-style-raid-rules.md` v0.1：泰拉瑞亚七条规律（矿档→装备→boss→下一档材料 / boss 靠合成召唤物自选时机 / 地牢神庙靠前置 boss 拿通行 / 群系绑定产出与 16 把钥匙 / 场地准备即玩法 / 事件波施压 / 死亡有代价可回收）、落到搜打撤的六条硬规则（一群系一 boss、锁在箱子不锁在门、掉落即材料、准备期做场地、事件波只在副本里响、数值按战力线缩）、结构↔boss 对应表。
- 顺带回答上一条悬着的问题：汇流物品的来源走「boss 掉落 + 钥匙箱战利品表」，不另造商店或自建合成。
- 现成件（本机 jar 清点）：48 个 boss 级实体（king_slime / eye_of_cthulhu / eater_of_worlds / brain_of_cthulhu / queen_bee / skeletron / the_twins / the_destroyer / skeletron_prime / plantera / golem / duke_fishron / lunatic_cultist / queen_slime / deerclops / wall_of_flesh…）、5 个召唤物（suspicious_looking_eye / slime_crown / worm_food / bloody_spine / abeemination）、16 把钥匙、20 个群系、105 个结构。
- 待拍板：章节数与配哪几个 boss（先定前 3 章）、钥匙环与召唤物环做不做（建议都做）、数值缩放系数（先拿一只 boss 实测）。

### D-230 汇流的饰品改用我们的标准槽位装，不另开 accessory 槽（2026-12-22）
状态：`active`（jar md5 `dd1353834261ace0cdbc7b488b381c57` 已部署 `versions/1`；实机装戴未验）
- 用户：「它的饰品可以标准槽位融合到我们的里面」。做法两条，都是数据层，代码没改逻辑。
- 一、`config/curios-common.toml` 的 `slots = ["id=accessory;size=0;operation=SET"]` 把 TerraCurio 自带的 6 个 `accessory` 槽压到 0（曲文档明说配置覆盖数据包；数据包那条路走不通，Curios 对 size 取最大值）。备份 `curios-common.toml.bak-before-accessory0`。
- 二、把 TerraCurio 的 `#curios:accessory` 标签里 206 件饰品按部位分进我们 8 个标准槽的 tag（`data/curios/tags/item/{feet 83, talisman 34, head 32, charm 22, hands 18, necklace 16, waist 5}`，`rings` 没有对应件）；映射表存 `knowledge/terraria-accessory-slot-map.json`。
- 理由：我们没有 6 个额外槽的余量（9 类 11 位已定，D-124），新增一套槽等于绕开我们的槽位设计；而 Curios 的「槽位校验 = tag」本身就让同一件饰品可以落在我们已有槽里，不用写代码。
- 平衡：一个玩家现在最多戴 10 件（head1 necklace1 rings2 hands2 waist1 feet1 talisman1 charm1），泰拉瑞亚那套几千血/无限飞的强度会溢出一截；`terraspark_boots` / `ankh_shield` / `celestial_starboard` / 各类翅膀是过强候选，等实测再裁。

### D-230 汇流再收三刀：战利品表剔掉、成就门控、泰拉瑞亚维度白名单预埋（2026-12-22）
状态：`active`（jar md5 `e2dfe92eeefa49210eca3362f9d43776` 已部署 `versions/1`；战利品表已在游戏里验过）
- 用户口径：「战利品表堵上。或者仅允许在泰拉瑞亚维度生效」「1164 条成就尽量让仅在泰拉瑞亚维度可以完成」「道具发出的音效玩家在任何地方用都没意见」。
- **战利品表（已验）**：新增 `mixin/MixinLootModifierManager`，在 `LootModifierManager#apply` 返回前把被隔离命名空间的条目从 `registeredLootModifiers` 摘掉（字段是 ImmutableMap，只能整体换新 map）。为什么不能数据包单条关：NeoForge 21.1 只有 `neoforge:add_table` 一种修饰符类型、没有 no-op，整表替换 `global_loot_modifiers.json` 又会连带清掉 arts_and_crafts / createcybernetics / FarmersDelight 的 585 条。
- **成就**：新增 `mixin/MixinPlayerAdvancements`，掐 `PlayerAdvancements#award` 的 HEAD（`AdvancementEvent` 是授予后事件，拦不住）；`revoke` 不拦。
- **泰拉瑞亚维度白名单**：`RaidContentGuard.TERRARIA_DIMENSIONS`（现在空集合 = 这些内容哪儿都不生效）。以后泰拉瑞亚副本维度建出来，把它的 `ResourceLocation` 加进去，成就立刻变成「只在该维度可完成」，战利品修饰符则需要在运行期按维度判（GLM 决定得太早，现在只能按命名空间整条剔，这条限制写在代码注释里）。
- 音效不动：849 个音效是道具/事件触发的，按用户口径允许。
- 实测（`versions/1` 载入旧存档副本，已删）：`[dungeonmanager] dropped 44 isolated global loot modifiers (585 kept)`；无 mixin apply 失败；世界正常加载（16113ms）、玩家进得去。
- 血条蓝条待定：见 facts 里 HUD 配置项，先记录不动手。

### D-231 汇流的最终口径：只保留物品和生物，其余一律只许出现在泰拉瑞亚维度（2026-12-22）
状态：`active`（jar md5 `a3d99d608d14e3056374b8b74a8f2828` 已部署 `versions/1`）
- 用户原话「太可恶了，一定要全部隔离到他自己的副本里面」，随后自己给出可执行口径：「仅保留物品和生物？获取途径暂且不担心，到时候一点一点加进去」。
- **闸门方向反转（关键改动）**：`RaidContentGuard` 从「是副本维度就拦」改成「**不是泰拉瑞亚维度就拦**」——生物（`ServerEvents.blockForeignMob` 改成先问 `blocksEntity`，主世界也拦）、地物（`MixinPlacedFeature`）、洞穴（`MixinConfiguredWorldCarver`）、成就（`MixinPlayerAdvancements`）全走同一套判据。
- **泰拉瑞亚维度的认法**：`isTerrariaDimension()` = 显式白名单 `TERRARIA_DIMENSIONS` ∪ 「该副本维度的结构属于被隔离命名空间」（泰拉瑞亚章节的 spec 用 `confluence:` 结构）。现在两条都不成立 → 这些内容哪儿都不出场，等章节做出来自动放行。
- **物品保留**：2122 物品 / 1302 方块不动，获取途径以后逐条加（boss 掉落、箱子表、商店）。
- **生物保留注册但无生成渠道**：群系刷怪的 add_spawns 随 biome_modifier 一起被闸门挡住，自然 boss 生成/NPC 生成/落星在 config 里关掉；以后副本里要用就 `spawn` 或刷怪笼，靠 `isTerrariaDimension` 放行。
- **词条**：新增 `isolation/ForeignPrefixGuard`，反射挂它的 `PrefixPoolEvent`，把非 `confluence` 命名空间物品的候选前缀池清空（编译期不依赖它的 jar，没装汇流自动跳过）。
- **配置全关（21 个键，`confluence-common/client.toml`，备份 `*.bak-before-d231`）**：`doNPCSpawning`、`eyeOfCthulhuNatureSpawning`、`deerclopsNatureSpawning`、`doWind`、`sandstormPushesEntities`、`blizzardPushesEntities`、`terraStyleLightningBolt`、`spawnWithoutLight`、`doFallingStarSpawning`、`dragonChargePlayer`、`terraStyleExplosion`、`terraStyleFireDamage`、`enemyDropsMoney`、`broadcastNpcMsg`、`npcAutoRespawn`、`playerDropsMoney`、`dropsTombstone`、`environmentalMachineMixedExplosion`、`showWindParticles=0`、`windSlantsRainClouds`、`blizzardAmbience`。
- **还没隔离的（要逐条补 mixin，见 facts）**：`GlobalCloakData` 伪装系统、秘密种子/建世界界面、矿车掉落、墓地判定、铁砧强制合并、额外背包捡物+硬币排序、经验掉落、死亡界面复活等待。这些是它 mixin 写死进原版类的，配置管不到。

### D-232 汇流补丁链按「一次性封版」排期，不再考虑它的版本更新（2026-12-22）
状态：`active`
- 用户：「这个整合包不考虑版本更新问题。每条都写预计写多少」。→ 跟上游重核的成本不计入，隔离补丁一次写完封版。
- 出 `knowledge/confluence-isolation-worklist.md`：剩余 9 条（伪装系统 / 秘密种子界面 / 矿车掉落 / 墓地判定 / 铁砧强制合并 / 额外背包收物+硬币排序 / 经验掉落 / 死亡界面复活等待 / HUD 造型）逐条写了做法、预计行数（合计约 200–320 行 mixin，7–9 小时）、风险与验证方式。
- 同时记录另一条路：不考虑版本更新时可以**直接改它 jar**（我们 0 行代码，2–3 小时），代价是 LGPL-3.0 分发义务（改过再分发要公开改动部分）。

### D-233 汇流改成改 jar（用户接受 LGPL 开源），阶段一摘掉 3 条纯行为 mixin（2026-12-22）
状态：`active`（已部署并实测）
- 用户：「可以接受开源」→ 走「直接改它 jar」这条路，我们这边少写 200–320 行 mixin。
- **阶段一（已完成，0 行 Java）**：从 jar 内 `confluence.mixins.json` 的 `mixins` 列表摘掉 3 条纯行为混入 —— `world.entity.MobMixin`（墓地判定）、`world.inventory.AnvilMenuMixin`（铁砧强制合并）、`world.entity.player.InventoryMixin`（捡物进 ExtraInventory + 硬币排序）。89 → 86 条，client 72 条未动。
- 只摘这 3 条的依据：核过它们的常量池，**没有 `@Implements`**（别家代码不会强转它们），摘掉不会 CCE；另外 5 条（`AbstractMinecartMixin`/`LivingEntityMixin`/`DeathScreenMixin`/`CreateWorldScreenMixin`/`WorldCreationUiStateMixin`）带 `@Implements IAbstractMinecart / ILivingEntity / IDeathScreen / IWorldOptions`，整条摘掉会留下失败的强转，得改用「保留类、剥掉注入注解」的字节码处理。
- 产物：`mcpack-dev/confluence-patch/ConfluenceOtherworld-…-patched.jar`（md5 `c0641b4a…` 已进实例 `mods/`，原名覆盖），原始 jar 备份同目录 `…-original.jar`（md5 `ac3f3685…`）。
- 实测（2026-12-22 21:01–21:03）：`Mixin apply failed / InvalidInjectionException / MixinTransformerError / CrashReport` 计数 **0**；`词条池闸门已挂上`、`dropped 44 isolated global loot modifiers (585 kept)` 照常；overworld 生成 5963ms。
- 阶段二（做的时候照这张单）：用 ASM 9.10.1（`libraries/org/ow2/asm/asm/9.10.1/asm-9.10.1.jar`）把目标类里 `org/spongepowered/asm/mixin/injection/*` 这批注解剥掉 —— 类还在、接口还在、注入不再生效。目标：上面 5 条 + 伪装系统（`LevelMixin` / `StateHolderMixin` / `ItemMixin` 只剥与 `GlobalCloakData` 相关的注入）。
- LGPL-3.0 义务：改动部分是「mixin 配置删 3 条」与（阶段二）「剥注解的字节码」，要随整合包公开；原始 jar 与 patch 脚本都在 `mcpack-dev/confluence-patch/`，可以直接一起发。

### D-234 世界规则 = 维度闸，不是一个「钥匙」开关（2026-12-22，用户纠正 D-233/前一轮口径）
状态：`active`（口径已定，代码未改）
- 用户：「铁砧强制合并、矿车掉落、经验改写、墓地判怪、死亡界面复活等待、HUD 造型、建世界界面秘密种子这些属于泰拉瑞亚的规则吧。不然玩家带着泰拉瑞亚钥匙去了赛博朋克世界，矿车要变化吗？经验变化吗？」
- 结论：**这些全走维度闸，只在泰拉瑞亚维度生效**；钥匙（`world_rule_keys.json` 的 `confluence` 项）不该是它们的开关——带钥匙进别的世界不该改那边的物理/规则。
- 分类定稿：
  - **维度闸（泰拉瑞亚维度内才生效）**：额外背包与硬币排序、铁砧强制合并、矿车掉落、经验改写、墓地判怪、死亡界面复活等待、HUD 血量/饥饿/魔力造型、伪装系统（`GlobalCloakData`）。另有已落的：生物、地物、洞穴、战利品修饰符、成就（这批现在是「非泰拉瑞亚维度就拦」，等价于维度闸）。
  - **直接关（跟维度无关）**：建世界界面的秘密种子入口 —— 建世界时没有维度，而且我们的泰拉瑞亚维度是程序化建的、不走原版建世界流程，留着只会污染主世界创建。
  - **不拦**：物品/道具自带效果（带出副本照常生效）；墓碑导致的刷怪，用户认为「摆他家墓碑招怪」可以接受。
- 后果：D-233 阶段一「摘掉 3 条 mixin」要改成「保留这 3 条、在注入前加维度判据」；原始 jar 已备份在 `mcpack-dev/confluence-patch/`。
- 待查（未完成，别拍）：墓地判定走 lib 的 mini-biome 计数器（`ModBlockCounters` → `BlockCounters.Counter`），是否只认它自己的墓碑方块还没反编译确认 —— 决定「我们的墓碑会不会也招怪」。

### D-235 按准则补三处：误伤修正 + 群系注入拦截 + 探针加常驻维度（2026-12-22）
状态：`active`（jar md5 `a135067293b8ec3cfbd83b288db0f6b1` 已部署）
- **误伤修正（数据）**：`confluence-common.toml` 恢复 4 个开关 —— `terraStyleExplosion`、`terraStyleFireDamage`、`enemyDropsMoney`、`dropsTombstone` 回 `true`。理由：这四条只影响汇流自家物品/怪/墓碑（物品自带、可带出），不该被我们关。
- **群系注入拦截（代码，我们的 mod）**：新增 `mixin/MixinConfluenceBiomeInjector`（`@Mixin(targets="org.confluence...ConfluenceBiomeInjector")`，`install(MinecraftServer)` HEAD cancel）+ `RaidContentGuard.blocksBiomeInjection()`（泰拉瑞亚白名单空时返回 true）。
- **探针扩展**：`debug/IsolationProbe` 开头新增「常驻维度」段，打每个维度的群系命名空间统计 + 结构集命名空间统计。
- **实测（22:11）**：下界 `{minecraft=5, confluence=2}` → `{minecraft=5}` ✅；**主世界仍 `{minecraft=44, confluence=10}`** ❌（不是 handler 那条路：根因已缩到 SkyblockBuilder 的 `filtered_overworld` 预设 + 汇流往 `data/minecraft/tags/worldgen/biome/is_overworld.json` 里加自家群系，jar 内确认这个 tag 文件存在）。
- **未修**：常驻维度的汇流结构集（overworld 26 / nether 2）；主世界 10 群系；`confluence:xen` 维度自动新建。
- **注意**：`MixinConfluenceBiomeInjector` 用 `targets` 字符串指汇流类，将来卸掉汇流要把这条从 `dungeonmanager.mixins.json` 删掉，否则 `required:true` 会因找不到目标失败。

### D-237 第三章「数据中心」不设边界（2026-12-22）
状态：`active`（jar md5 `9ba6ab8130add91076d63c0628e17399` 已部署；未进游戏实测）
- 用户：「赛博第三个副本不设边界」。原 D-218 是 `borderMargin` 220（边界半 132，出街区每秒扣血 + 靠近才可见的淡青墙）。
- 实现（一个开关，不动其它副本）：`pool.json` 的 `cyber_data_center` `borderMargin` 220 → **-1**；`RaidPlacement.placeAt` 判断 `borderMargin < 0` → `RaidBoundary.forget` 后直接返回、不记矩形（结构没 locate 到的兜底分支同样跳过）；`RaidSpec.NO_BORDER = -1`；客户端 `RaidWallRenderer` 见 `halfSize <= 0` 不画墙。结果：这一局没有出界扣血、没有墙，城市跑多远都行；`borderMargin >= 0` 的副本行为一字未变。
- 生效范围没跟着变大：城市容器/书架替换仍是 `CITY_SCAN_RADIUS = 96`（以撤离舱为圆心，准备期扫 169 区块 ≈ 25–38s）；出 96 格后的 dumpster / garbage_can / 箱子保持 CityWorld 原生战利品表（原版垃圾）。要扩只能提高扫描半径，代价是准备期按面积增长。
- 通缉（`CityHeat`）不受影响：追兵刷在玩家身边 8–16 格，本来与边界无关；撤离/拆维度照旧清状态。
- 并发说明：本次重编（22:37）的源码树里带着另一会话正在推的汇流隔离改动（`MixinChunkGeneratorStructureState` 等），jar 149 个 class、无 0 字节 class；本站只验到编译 exit=0 与 jar 内容（`borderless` 常量池、pool 里 `-1`），进游戏实测未做——需进第三章看日志 `placement for ...: borderless`、出街区不再扣血也无淡墙。

### D-238 汇流三条世界规则落维度闸：弹药格/装备格、合成配方、法力条（2026-12-23）
状态：`active`（jar md5 `5f090580e2d89d9b835ed40512e0b69a` 已部署主实例 `versions/1.21.1-NeoForge_21.1.268`；探针实测双向通过）

- 用户 2026-12-23 四条原话：弹药格里放了箭、离开汇流世界且不装钥匙，射箭还会优先射里面的东西吗；里面装备还影响游戏吗；能不能让汇流的合成配方仅在汇流世界生效；主世界饱食度上方依旧出现汇流添加的法力条。随后确认「这些就是我的构想，需要实现的目标」。
- 口径照 D-234：全走维度闸（`RaidContentGuard.isTerrariaDimension`），不走钥匙。全部做在我们自己的 dungeon-manager，不碰汇流 jar，3 条新 mixin：
  1. `MixinConfluenceExtraInventory`（`targets` 字符串 + `remap=false`）：`ExtraInventory.getAmmo(int)` 与 `getEquipment(int,boolean)` 在非泰拉瑞亚维度返回空。弹药格：汇流的 `ExtraInventory.getProjectile` 只在原版背包没箭时才遍历 4 个弹药格 → 读空即无后备（顺带纠正：那一档其实是后备，不是优先）；装备格（宠物 / 光源宠物 / 矿车 / 钩爪 / 坐骑）被 `MountManager`、`BaseHookItem`、渔具读 → 读空即不生效。存档安全：`serializeNBT` 直读内部字段不经 getter，东西不丢。
  2. `MixinRecipeManagerConfluenceGate`：`RecipeManager.getRecipeFor(type,input,level,lastRecipe)` 与 `(…,ResourceLocation)` 两个重载 RETURN 处，非泰拉瑞亚维度且配方 id 命名空间属于 `BLOCKED_NAMESPACES` → `Optional.empty()`。工作台、玩家 2×2、配方书一键摆放（`ServerPlaceRecipe`）全过这里。
  3. `MixinConfluenceManaHudGate`（client，`targets` `TerraStyleManaHud`）：`render` HEAD cancel 当玩家不在泰拉瑞亚维度（连同 OVERLAY 的 `gui.rightHeight += 10` 一起跳过）；首次拦到打一条 `[confluence-gate] hid confluence mana hud in <dim>`。
- 调试钩子：`RaidContentGuard.DEBUG_TERRARIA_DIMENSION`（`-Ddungeonmanager.terrariaDimension=<dim>`）把一维当泰拉瑞亚维度，用来验放行侧；不设则无影响。`blocksBiomeInjection()` 也把它算进「已配置」。
- 探针 `debug/ConfluenceGateProbe`（`-Ddungeonmanager.probe=confluencegate`，100 tick 后跑，结果写存档根 `confluence-gate-probe.txt` + 日志）：查 handler 是否存在（`contains` 匹配，Mixin 会加前缀）、反射塞箭/塞鞍再读回、原版配方是否误伤、汇流无序配方构造匹配输入后 `getRecipeFor` 是否为空。
- 实测（2026-12-23 04:16–04:41，存档「新的世界」，两次启动，0 条 `Mixin apply failed` / `InvalidInjectionException`）：
  - 默认启动：4 条 handler present；`getAmmo(0)` / `getEquipment(0,false)` / `getItem(12)` 全 empty（BLOCKED ok）；原版 `oak_log → minecraft:oak_planks` 照常；`confluence:floating_wheat_heads_from_decompacting` 的 `matches(input)=true` 但 `getRecipeFor=<empty>`（GATED ok）；客户端日志 `hid confluence mana hud in minecraft:overworld`。
  - 带 `-Ddungeonmanager.terrariaDimension=minecraft:overworld`：ammo / equipment / 配方全部放行（读回 5×箭、saddle、查到该配方）；同一维的汇流群系注入也照常装（日志 `Biome region confluence:glowing_mushroom took over`），不带属性重进即恢复拦回。闸门双向都对。
- 没做的：EMI / JEI 静态索引拦不到，面板里仍列着汇流配方（只是合不出），要隐藏得另做 EMI 客户端过滤；汇流硬币格、时装护甲格没进闸（用户没提）；护甲造型 HUD（`terraStyleArmor=true`）与血条/饥饿（配置已关）未加闸。
- 卸汇流时要删的 mixin 条目（`required:true` 找不到目标会失败）：`MixinConfluenceExtraInventory`、`MixinRecipeManagerConfluenceGate`、`MixinConfluenceManaHudGate` + 之前那几条。

### D-239 钱币换 2D 金币贴图 + 引魂灯 stacksTo(1)（2026-12-23）
状态：`active`（economy md5 `9ba3e9289d7b22f6ed628029891e12c9`、dungeon-manager md5 `fed5e2dde7151e15fb57c3f975f8c0bb` 已部署主实例；实测通过）

- 用户两句：「钱币太丑了」「灯笼挂腰上时候也可以堆叠这不对」。
- **钱币**：原 D-049 的 3D 硬币堆（4 个扁平方块，全部借 `minecraft:block/gold_block` 贴图）在物品栏里像一摞金块饼 → 换成 2D 图标。新自绘 16×16 金币 `economy/src/main/resources/assets/mcpack_economy/textures/item/coin.png`（阶梯圆 + 深棕外轮廓 + 内圈 + 5 级金色 + 左上高光），`models/item/coin.json` 改 `minecraft:item/generated` 指向 `mcpack_economy:item/coin`。要回退 3D 版看 git 历史（旧 4 元素模型 + display 参数被整份替换）。
- **引魂灯**：`DungeonManager.SOUL_LANTERN` 只给了 `durability(1)` 没设 stacks → 默认堆叠 64，挂 Curios `waist` 槽时能叠成一摞 → 加 `.stacksTo(1)`。探针实测 `soul_lantern maxStackSize=1 -> stacksTo(1) ok`。
- **附带（解阻塞）**：启动时被并行会话 04:48 装进来的 `aether-1.21.1-1.5.10-neoforge.jar` 拦下 —— 它 jar-in-jar 的 accessories 要 `owo 0.12.15.0+1.21`，没装 → FML `Mod loading failures` 起不到主菜单（见 `crash-reports/crash-2026-12-23_04.55.06-fml.txt`）。补装 `owo-lib-neoforge-0.12.15.6-beta.1+1.21.jar`（Modrinth version `wbdHEItB`，sha1 `3a7f843ce3a4d24f8765a74bc5dde914b316b992`，1,223,197 B）→ 启动恢复正常。
- 实测（2026-12-23 05:00–05:03，quickplay 进「新的世界」，日志 0 mixin 失败）：`soul_lantern maxStackSize=1`；coin 模型/贴图 0 warning（日志无 mcpack_economy 相关 warn/error）；D-238 的三条闸照旧（ammo/equipment 空、汇流配方 GATED、主世界 hid mana hud 日志）；owo + aether 正常加载进世界。
- 没做：金币新图标在物品栏/商店/手持尺寸的目测（要用户进游戏看）；D-049 那条「多元素方块模型」记录被本条取代，状态不回改（D-049 原本就写着未实测视觉）。

### D-240 天境（The Aether）= 第四界：三座地牢做成三条一次性副本（2026-12-23）
状态：`active`（dungeon-manager jar md5 `e8f749f0cec72b2825578477509c26d4` 已部署主实例；quickplay 实测三本都能进、boss 在、撤离舱落在岛面）

- 用户：「这个（mcmod 94 天境）做成副本怎么做」→ 我给了判断（不搬建筑，把天境的生成器接到我们的一次性维度上，整界当一章）→ 用户「你来策划制作」。
- 口径：**天境 = 一整界**，不拆建筑。天境的维度就是 vanilla `minecraft:noise` + 内联 multi_noise（4 个天境群系）+ `aether:skylands` 噪声设置，连 `aether:the_aether` 的 LevelStem 一起挂在 `LEVEL_STEM` 注册表里 → **直接取这条 LevelStem 当副本维度的生成器 + 维度类型**（`RaidAetherBackground`，同 `RaidCityBackground` 的路子，不编译期依赖 aether 类）。维度类型走 `aether:the_aether`（客户端是 aether 自己的天空效果）。
- 三条副本（`pool.json`，kind `"aether"`，difficulty 0 → 终端左栏新系列 `AETHER`「天境」逐个列）：
  - `aether_bronze` → `aether:bronze_dungeon`，20 分钟，撤离条件 `KILL aether:slider ×1`；
  - `aether_silver` → `aether:silver_dungeon`，25 分钟，`KILL aether:valkyrie_queen ×1`；
  - `aether_gold` → `aether:gold_dungeon`，25 分钟，`KILL aether:sun_spirit ×1`。
  - 三座地牢彼此没有钥匙依赖（只按装备强度递进）、boss 是结构模板 NBT 里的实体（bronze/silver/gold boss_room.nbt 各自带 slider / valkyrie_queen / sun_spirit）→ 一局一销毁不卡进度。
- 间距：aether 自己的结构集 spacing 6（青铜）/36（银+金，weight 3:1）是按「整个世界都是天境」调的。新增 `RaidCuration.setSpacing/clearSpacing`（ThreadLocal，`apply` 里把 kept 集的 placement 换成 `new RandomSpreadStructurePlacement(spacing, separation, 原 spreadType, salt 0x51A7)`）；`RaidDimensionFactory.create` 对 `DimensionKind.AETHER` 传 **20 / 6**。
- 浮空岛落点：`RaidPlacement.placeAt(..., boolean floating)` → `floatingPodColumn`：先试结构外侧那列（原逻辑），高度图 <16（下面虚空）退到结构中心柱，再没有就把舱底抬到结构顶 +2。`Result` 加 `podY`（-1 = 照旧高度图），`RaidPod.build(level,x,z,baseY)` 新重载。实测三本都踩在岛面上：y=99 / 85 / 59 / 69 / 94 / 120（不同种子岛高不一样）——**注意**只有一次用了「结构中心柱」分支（gold，结构外侧那列是虚空）。
- 补刷要跳过：`RaidSupplement` 原逻辑按 `KILL 目标数量+3` 补刷，第一轮实测给青铜地牢补了 **4 只滑行魔石**（模板里本来就有一只）→ `spawnFor` 对 `kind == AETHER` 直接返回 0。
- 天境自己的维度 / 门：`aether:the_aether` 会作为常驻维度存在（开局建世界就有，DH 也会给它生成 LOD）；`ServerEvents.onTravelToDimension` 加拦 `aether:the_aether`（提示 `gui.dungeonmanager.aether_portal_disabled`「天境之门不通，走副本终端」），门本身还能搭出来但传不过去。
- 没动别的：`tools_debuff`（`config/aether-server.toml` 「Debuff non-Aether tools」= true）保持开 = 这一界的力量体系；`noVanillaMobs=false`（天境生物要自然刷）；`RaidContentGuard` 的隔离白名单不含 aether，天境怪不受影响。
- 实测（2026-12-23 05:45–05:55，quickplay 存档副本 `aether-test`，日志 `evidence/2026-12-23-aether-three-dungeons.log`，截图 `evidence/2026-12-23-aether-island.png` / `-silver-pod.png` / `-inside-pod.png`）：
  - 建维度 186–446 ms，日志 `aether background ready: NoiseBasedChunkGenerator / MultiNoiseBiomeSource / biomes 4` → `curated structure sets: keep 1 of 3 sets`；
  - locate：bronze (80,736) 740 格外 4.6 s / gold (112,0) 112 格 0.24 s / silver (112,0) 0.86 s（银金同属一个结构集、剪成单结构后落点相同）；
  - 进本三条全成功：`entered dungeonmanager:raid_1/2/3` + HUD「剩余 17:16 / 击杀 滑行魔石 0/1」等；datapack 探针 `AETEST_SLIDER_PRESENT` / `AETEST_SUN_SPIRIT_PRESENT` / `AETEST_VALKYRIE_QUEEN_PRESENT` 全中；`AETEST_POD_FLOOR_OK`（脚下方块 smooth_stone）；截图里是云上浮空岛（天根林、螢石/金树、苔石路）。
  - 三条 `AETEST_*` 里没有 `supplement mob` 日志（补刷已关）。
- 没实测（进 open-questions）：萤石门/旅行的拦截（要玩家搭门站进去试）、终端左栏「天境」系列画面、真打死 boss 让 KILL 计数变绿、玩家掉出岛（按 aether 的 EntityMixin 判定：只有 `level.dimension()==aether:the_aether` 才送回主世界，我们 `dungeonmanager:raid_N` 不触发 → 虚空伤害/掉出世界，等同于正常阵亡，未实测）。
- 并发：本次重编（05:32）源码树里带着并发会话 D-238/D-239 的改动（MixinConfluence* / soul_lantern stacksTo(1) / 金币贴图）；jar 957,526 B、160 class、无 0 字节 class。当前 mods/ 里的 dungeon-manager md5 `e8f749f0…` 取代 D-239 写的 `fed5e2dd…`。

### D-241 天境云野：无结构纯群系采集副本，撤离舱失效、跳下空岛回基地（2026-12-23）
状态：`active`（dungeon-manager jar md5 `85c1326aac74eda8aec15b2f1f478f8b` 已部署主实例；quickplay 实测进本 + 跳岛传送落点 y=318 通过）

- 用户串起来的三句：「生物群系要不要也做成副本」→ 澄清「只有群系没有结构」→ 看完天境从 0 天境攻略后「那就不分群系，随机吧。记得圈大一点。另外让撤离仓失效，玩家跳下空岛回到基地？好像天境本来就有这个机制」→ 后补「提示词 / story」「做成落到出生点最上方」「加载过程中的提示也该变成『撤离仓部署失败』」「离开副本需要玩家自己想办法活着落回基地，你不用操心」。
- 做成第四条天境副本 `aether_wild`「天境云野」：`kind: aether` + **`wild: true`**（`RaidSpec` 新字段，`pool.json` 可写）、无 structure（`structure: "aether:wild"` 只是占位给系列归属用，注册表里没有这个结构 → 白名单剪完 `keep 0 of 3 sets`，维度里不生成任何结构）、`requirements: []`、限时 20 分钟、不设撤离条件。
- 落点与圈：`RaidPreparation.searchStep` 对 wild 跳过 locate；`RaidPlacement.placeWild(raid, borderSize)` 在原点 112 格内螺旋找一列「高度图 ≥16」的岛面摆舱（实测 (0,0) 就有，y=58 / 49 / 80…），`box = null`（所以入口辅助 / 装饰 / 补刷 / 刷怪笼填充全自动跳过）；边界固定 **1024 直径**（`WILD_BORDER_SIZE`，用户「圈大一点」），`RaidBoundary.set(dim, 0, 0, 1024)`。
- 撤离舱失效：`RaidPortalBlock.useWithoutItem` 在 wild 维度里不开菜单，只回 actionbar `gui.dungeonmanager.pod_dead`；`RaidExtraction.start` 也直接 return false 兜底。准备期 boss 栏文字改走 `RaidPreparation.prepStatus`：wild 全程显示 `pod_deploy_failed`「撤离舱部署失败」/ 倒计时那行 `pod_deploy_failed_go`「撤离舱部署失败 · %s 秒后传送」。
- 跳岛撤离：`RaidTimeoutHandler.check` 每秒体检里加一条——wild 维度且 `player.getY() < level.getMinBuildHeight() - 8` → `RaidExtraction.completeOnFall(player)`：跟舱内撤离**同一条结算**（`RaidStats.onEnd(..., "extracted", null)` → `notifyShopUnlock` → 传回主世界 + 清客户端边界墙 + 「已撤离」）。**落点照用户要求 = 主世界出生点正上方最高处**：`(spawnX+0.5, getMaxBuildHeight()-2, spawnZ+0.5)`，实测日志 `dropped above the overworld spawn at (2.5, 318.0, 0.5)`；**不给缓降 / 不给任何保护**（用户：「离开副本需要玩家自己想办法活着落回基地，你不用操心」——同 aether 原版 entityFell 落点，原版也是摔回主世界，靠水桶 / 银翼 / 缓降）。舱内撤离（其它副本）照旧落在出生点地面。
- 文案（用户原文照抄）：`pool.json` story「一片天境，浮岛一座接一座。这一趟你需要为下一步的挑战做准备：天根木、圣石、紫晶、神能晶、重力晶」；`gui.dungeonmanager.pod_dead`「天境的世界规则特殊，撤离舱部署失败。但是安全地从空岛跃下就可离开，这是这个世界本身的规则」（进本时给全员念一遍 + 右键失控舱读到它）。
- 实测（2026-12-23 07:00–07:20，quickplay 存档副本 `aether-test`，日志 `evidence/2026-12-23-aether-wild-fall.log`）：
  - 两轮：`wild placement: pod island column 0 0 surface y=58` / `0 80 surface y=49`（同种子不同次），`wild placement: border 1024 (no structure, origin-centred)`，`curated structure sets for raid: keep 0 of 3 sets (allow 1)`；
  - 进本：`entered dungeonmanager:raid_1 (Aether Wild / aether:wild) at pod (0.5, 50.0, 81.5)`，HUD 倒计时 24000 ticks；
  - 跳岛：datapack `execute as @a at @s positioned ~ -9 ~ run tp @s ~ ~ ~` 把玩家放到 y=-9 → 同一秒内 `dropped above the overworld spawn at (2.5, 318.0, 0.5)` + `extracted from dungeonmanager:raid_1` + `fell out of dungeonmanager:raid_1 and got extracted`；
  - 落点 318 → 自由落体回基地（会摔；这一轮机器上没进画面确认死没死，按用户口径不用管）。
- 没实测：终端左栏「天境云野」条目 + story 排版目测、`pod_deploy_failed` 那行 boss 栏文字目测（只在日志/代码层确认）、右键失控舱的 actionbar（要人点鼠标）。
- 其它三本天境地牢（bronze/silver/gold）**没动**：照旧舱内撤离 + KILL 条件；它们的「掉出岛 = 虚空死」仍未改（open-questions 里那条还挂着）。

### D-242 泰拉瑞亚线改成整包长线副本：一维到底、正常玩、落盘、随时撤离扣 10%（2026-12-23）
状态：`active`（口径已定，代码未动）

- 用户口径：不按章切了，汇流整个端上来做长线副本；让玩家在泰拉瑞亚副本像在 mod 原设计的在主世界一样正常游玩（NPC、城镇、阶段、困难模式转换都在里面）；允许带东西进去；死了空手回来、维度消失、进度重置；保险匣允许使用；泰拉瑞亚维度禁用其他 mod 的结构生成和地形方块侵入；允许落盘（「你看着办」）；撤离舱放在那里、允许随时撤离，结算带出−带入价值扣 10% 当手续费，无价的物品照比例扣除
- 我拍板/实现口径（照这条做）：
  - 一条长线副本维度（kind 走 confluence），汇流原版世界生成全套放行：D-231/235 那批 config 关（21 个键）+ mixin 闸改成按维度——泰拉瑞亚维度放行、主世界照旧隔离
  - 落盘：该维度正常写盘（不拦 `isPreventDiskSaves`）；**2026-12-23 D-243 修订：撤离回主世界不删、下次进接着玩，死在维度里才删 `dimensions/dungeonmanager/<该维度>` 目录 = 重置**；其它副本照旧不落盘。理由：不落盘时长局区块卸载会让箱子/方块回种子原样，等于刷箱漏洞
  - 阶段：GamePhase 按维度一份——`KillBoard` 读写、`HardmodeConvertor`（本来改主世界出生点附近方块）都收进维度闸，困难模式转换改到本维度内执行
  - 侵入闸反向：泰拉瑞亚维度里只放 `confluence` 命名空间 + 原版的结构/地物/洞穴/群系修饰；别家（WDA / 灾变 / CityWorld / aether / createcybernetics / Arts&Crafts 等）一律不进；结构集照旧 keep 白名单（只留 confluence）
  - 保险匣照旧可用（D-098）
  - 撤离：舱在本维度，随时可撤；手续费 =（带出总价值 − 带入总价值）× 10%，带入取进本时背包快照
  - 无价物品按 10% 数量比例扣（我的理解：数量 × 10% 向上取整；不同意就改）
- 代价：一局占数小时 + 要生成一整张汇流世界；落盘后每局写 region 文件、拆维度删目录要稳；汇流那批隔离开关要改成按维度拦，活比上一轮三条闸多
- 第一刀：垂直切片（一维、3–4 小时、死了重置、撤离收手续费），验手感再端整包

### D-243 泰拉瑞亚长线副本生命周期改版：不删维度、待满三天才能撤离、死在维度里才销毁；保险匣免税（2026-12-23）
状态：`active`（口径已定，代码未动；**修订 D-242 的销毁时机与保险匣口径**）

- 用户口径：「要不然玩家在泰拉瑞亚维度失败之前不删维度？每次重新进入后在里面呆满三天可以撤离，一旦死在里面维度就没了。保险匣不收税了。那就逐个拦截。允许使用天翼云平台的 xing4.1preview 做子代理做杂活」
- **生命周期（改 D-242）**：泰拉瑞亚维度持久存在（落盘），撤离回主世界**不删**——下次进还是同一张图、同一进度；在维度里呆满三天（我的理解：累计 3 个游戏日 = 72,000 tick ≈ 60 分钟）之后撤离舱才放行撤离；**死在维度里 → 维度销毁**（下次进新图 = 进度重置、空手回）。唯一销毁出口 = 在维度里死掉
- **保险匣不收税**：保险匣（D-098）送出的那组不计手续费、不算带出价值（替换掉 open-questions 里那条）
- **逐个拦截**：D-231/235 那 21 个 config 关 + mixin 闸（生物/地物/洞穴/成就/战利品/群系注入/额外背包/配方/法力条…）逐条改成按维度判——泰拉瑞亚维度里放行原版汇流行为，主世界与别的副本照旧隔离
- 实现要注意（代码未动）：
  - `cleanupEmptyRaids` 空维度 3 秒回收、关服 `purgePersistedRaidLevels`、上限 5 删最旧：三条都要跳过泰拉瑞亚维度（否则一走人就没了）
  - 维度 key 要跨重启稳定：`raid_N` 的 `NEXT_ID` 每次启动从 1 重来会撞，泰拉瑞亚维度用固定 key（如 `dungeonmanager:terraria`）
  - 撤离结算手续费仍按 D-242「（带出 − 带入）× 10%」，保险匣送出的那组不入账
  - 死亡销毁 = 删 `dimensions/dungeonmanager/<该维度>` 目录 + 清该维度的阶段/计时/撤离计数
- 代价：维度常驻会一直占内存/磁盘、世界一直长；跨重启的维度恢复要实测；玩家得待满三天才能带东西走，一局时间更长

### D-245 泰拉瑞亚长线副本第一刀：维度骨架落地（2026-12-23）
状态：`active`（dungeon-manager jar md5 `155414b7339417a6fb6ba408147d9a71`、973,107 B、164 class、0 个 0 字节 class，已部署主实例 `1.21.1-NeoForge_21.1.268`；**未进游戏实测**）

- 做了（D-242/D-243 的骨架）：`DimensionKind.CONFLUENCE`；`RaidDimensions` 加固定 key `dungeonmanager:terraria`（`terrariaKey/isTerrariaKey/keepsDisk`，`track` 不把它算进「上限 5 删最旧」）；新 `TerrariaRun`（overworld SavedData：active/seed/spawn/ticksInside，`REQUIRED_TICKS = 3×24000`）；`RaidDimensionFactory`：同 kind 活着就复用、跨重启按存档种子重建、`remove` 时删 `dimensions/dungeonmanager/terraria` 并 reset、`cleanupEmptyRaids` 跳过它；`RaidPreparation`：curation = confluence 命名空间全部结构（30 个）、不 locate、首次 `placeWild` 找落点搭舱并记进 `TerrariaRun`、之后沿用、不设边界（`RaidBoundary.forget` + 清墙包）、跳过落盘前的舱体自检；`RaidTimeoutHandler`：每秒累计在维度时长（有玩家才走）、`deathResetPending` 下一拍拆维度；`RaidExtraction.start` 三天门槛（不够弹 `gui.dungeonmanager.terraria_not_ready`「还差 %s 天才能撤离」）；`MixinServerLevel`/`MixinChunkMap` 对 `keepsDisk` 放行写盘；`ServerEvents`：purge 跳过它、启动清残留维度目录时保留 terraria 目录、玩家在该维度真死 → `TerrariaRun.requestDeathReset()`；`RaidSeries.TERRARIA` 系列；`pool.json` 加 `terraria` 条目（structure `confluence:dungeon`、kind confluence、durationTicks -1、borderMargin -1、difficulty 0、worldRule confluence、story）；lang zh/en 三条新 key
- 没做（下一刀）：撤离手续费 10%（带出−带入；无价物品按数量 10% 上取整；保险匣不入账）、GamePhase 按维度（`KillBoard` 读写 + `HardmodeConvertor` 改到本维度）、D-231/235 那 21 个 config 关逐个改成按维度放行、别家 mod 地物/方块反向白名单、汇流群系注入放行（现在仍被 `MixinConfluenceBiomeInjector` 拦，所以这一维只有原版群系 + 汇流结构/方块）
- 并发：覆盖前实例里那份 jar md5 `50687e09…`（并行会话 07:37 的 aether 档位改动）；本 jar 是共享源码树同批重编，含那批改动（`AetherGearRule/AetherGearEvents` 等 class 在 jar 里），不是旧件
- 实测记录：`evidence/2026-12-23-terraria-longform-slice1.txt`；待进游戏验：终端左栏「泰拉瑞亚」→ 进本建 `raid` 固定维度/搭舱、三天门槛提示、死在维度里 → 维度目录被删+进度重置、撤离后重进同一张图、日志里 chunk save 拦截不再作用到 terraria 维度

### D-246 泰拉瑞亚撤离手续费落地：带出−带入 ×10%、无价物品按数量 10%、保险匣不入账（2026-12-23）
状态：`active`（economy jar md5 `21d6e7b20b44ac0b6913c1194f4ce6ac` 新增 `PriceTable.unitValue(ItemStack)`、dungeon-manager jar md5 `8fbf9e8a04abaf5c1238181ae199bdcd` 新增 `TerrariaFee`；两件已部署主实例，**未进游戏实测结算**）

- `economy/PriceTable` 加 `unitValue(ItemStack)`：表值 + 附魔加价 + 药水效果 = 物品「价值」（不乘回收 0.9 折扣、不折耐久）；0 = 无价。回收口都还走旧的 `unitSell`
- `dungeon-manager` 新 `TerrariaFee`：进泰拉瑞亚维度时按背包（物品栏 + 副手）快照「带入价值」；撤离结算时算 带出 − 带入 → 净值 ×10%（向下取整）当手续费，从玩家余额 `mcpack_economy:balance` 扣（不够就扣到 0）；无价物品（价值 0）每堆扣 `ceil(count × 10%)` 个直接从背包拿走；日志一行 `terraria extraction fee: in … out … net … → fee … (balance paid …), unpriced items removed …`；保险匣送出的那组不过这条结算 = 免税（D-243）
- 挂钩：`RaidPreparation.enter` 进本时快照、`RaidExtraction.complete` 传送前结算（`spec.kind == CONFLUENCE` 才走）、`ServerEvents.onServerStarted` 清空快照表；snapshot 存在内存里（跨重启的带出结算不管：进来就重新快照）
- 已知口径待用户复核：数量 1 的无价物品按 ceil 会扣掉那 1 个；余额不足时只扣到 0（没从物品折抵）

### D-247 泰拉瑞亚维度反向白名单：只放原版+confluence+我们自己的地物/洞穴/实体（2026-12-23）
状态：`active`（dungeon-manager jar md5 `2ca15714771f58e49089918273d79a64` 已部署主实例，**未实测**）

- 用户口径「泰拉瑞亚维度记得禁用其他 mod 的结构生成和地形方块之类的侵入」→ `RaidContentGuard` 三处判定在泰拉瑞亚维度里方向反过来：`TERRARIA_ALLOWED_NAMESPACES = {minecraft, confluence, dungeonmanager}`，别的命名空间一律拦
  - `blocksEntity`：泰拉瑞亚维度里拦别家 mod 实体（原版 + confluence + 我们自己的照常）；外面维度照旧拦 confluence 实体
  - `blockFeature`（地物）/`blockCarver`（洞穴）：泰拉瑞亚维度里拦别家 mod 命名空间，用独立的 `TERRARIA_FEATURE_CACHE/TERRARIA_CARVER_CACHE` 缓存；外部维度行为不变
- 结构层面早已是白名单：`RaidPreparation` 对 CONFLUENCE 维度 curation = confluence 命名空间全部 30 个结构，别家结构集被 `MixinChunkGeneratorStructureState` 剪掉
- 没做（下一刀）：GamePhase 按维度（KillBoard 的读/写 + HardmodeConvertor 的目标维度要 decompile 后写 mixin 或改 jar）、汇流那 21 个 config 关改成按维度放行（现在是全局关，泰拉瑞亚维度里 NPC/事件/落星等仍不跑）、汇流群系注入放行

### D-248 汇流进度重置接进长线副本：新开/死在维度里都把 KillBoard 清回开头（2026-12-23）
状态：`active`（dungeon-manager jar md5 `b0956b4447dd9814d4b27333a994bb4f` 已部署主实例，**未实测**）

- 反编译核清：`KillBoard`（枚举单例 `INSTANCE`）字段 `defeatedBosses` / `defeatedEvents` / `gamePhase` 都是非 final 可写；`KillBoard.updateProgressFromKills()` / `ModUtils.isHardmode()` / `ModUtils.prepareHardmode()` 都是**无参**、读的就是这份全局（没有维度入参，没法按维度分）
- 结论：汇流玩法内容已全隔离到泰拉瑞亚维度（D-231/247），这份全局进度事实上就是「泰拉瑞亚这一局」的进度 → 「死了进度重置 / 新开一局从头」= 在重置点把 `gamePhase` 写回 `BEFORE_SKELETRON`、`defeatedBosses`/`defeatedEvents` 清空
- 新 `TerrariaProgress.resetConfluenceProgress()`（纯反射，不走混入；没装汇流就跳过）；挂两处：`RaidDimensionFactory.createInternal` 首次开泰拉瑞亚维度（`TerrariaRun.start` 后）、`RaidDimensionFactory.remove` 的泰拉瑞亚分支（死亡销毁）；log `terraria run progress reset (confluence KillBoard -> BEFORE_SKELETRON)`
- 仍未做：`HardmodeConvertor` 的转换目标仍是主世界出生点附近（没改到泰拉瑞亚维度内跑）；21 个 config 关的按维度放行；群系注入

### D-249 拦掉汇流困难模式世界转换（打的是主世界出生点，长线副本不要）（2026-12-23）
状态：`active`（dungeon-manager jar md5 `2c7f9cff406894c4fdc5a1224f326c1e` 已部署主实例，**未实测**）

- 反编译核清：`ModUtils.prepareHardmode()`（static void）→ `HardmodeConvertor.start(MinecraftServer)` 按 `OverworldUtils.getLevel`（主世界）出生点附近生成转换柱、整片换主世界方块（约 90 秒后台）；`HardmodeConvertorItem.useOn` 调它
- 新混入 `MixinConfluenceHardmodePrepare`（targets `org.confluence.mod.util.ModUtils`、`prepareHardmode()V` HEAD cancel），`RaidContentGuard.blocksHardmodeConversion()` 恒 true；已加进 `dungeonmanager.mixins.json`；首拦打一行 `blocked confluence hardmode world conversion (would rewrite overworld spawn area)`
- 影响：空岛主世界不会再被那个 90 秒转换改方块；阶段推进仍由 `KillBoard` 的 boss 击杀表走（D-248）；代价是「困难模式世界转换」这一步不跑，神圣群系/原地块转化的内容缺位（未实测影响面）
- 仍没做：21 个 config 关按维度放行（NPC 城镇 / 血月 / 落星等在泰拉维度内仍不跑）、汇流群系注入放行（`blocksBiomeInjection()` 仍 true）

### D-250 汇流按维度放行的工作清单（子代理产出，2026-12-23）
状态：`active`（工作清单文件 `mcpack-out/dungeon-manager-worklist.md` 已产出；**未写代码**）

- 核心发现：21 条服务端行为全被 `TickEvents.levelTick$Post` 一处「`dimension != Level.OVERWORLD` 就 return」的闸门拦住，过闸后才调 `BossDelaySpawner.spawnEyeOfCthulhu` / 事件系统 / 落星 / 陨石 / 风 / `NPCSpawner` / `HardmodeConvertor.scheduleRefill`
- 思路：先 mixin 改这道主闸门（允许泰拉维度过），再逐个处理 17 个仍 false 的 config 读取点（多数是 void 方法里的 early-return，不能 `@ModifyReturnValue`，要 `@Redirect` config `.get()` 或运行时翻值）；风险：事件系统 `open` 调 `OverworldUtils.getLevel(server)` 拿的是主世界 level，放行后会在主世界刷怪，要改事件 level 或 ThreadLocal 传维度
- 群系注入：`ConfluenceBiomeInjector.install` 只给 LEVEL_STEM 挂 handler、我们的运行时维度不走它，因此这个维度拿不到汇流群系（除非换汇流自家 generator，方案 A 待做）
- 待办（工作清单里的）：逐条 mixin、运行时翻 config 方案安全性、群系注入方案、`HardmodeConvertor.scheduleRefill` 是否也在泰拉维度放行
- 第一小步（2026-12-23）：`RaidContentGuard.TERRARIA_DIMENSIONS` 显式放进 `dungeonmanager:terraria`（认维不再只靠结构命名空间绑定）；`blocksBiomeInjection()` 仍恒 true（不放行 install，免得主世界被注入 10 个汇流群系）；jar md5 `5f0c46b7ea2fc520a6aab0aaff8fb1d0` 已部署，未实测

### D-251 主闸门 + 12 条 config 读取点按维度放行已落（2026-12-23）
状态：`active`（dungeon-manager jar md5 `08e9cfb41901eeeee6ddd917cf201894`、178 class、0 个 0 字节 class，已部署主实例；**运行时混入未实测**）

- 主闸门 `MixinConfluenceLevelTickGate`（`@Redirect` `TickEvents.levelTick$Post` 里的 `OverworldUtils.dimension()` 比较）：主世界与 `dungeonmanager:terraria` 放行、其它维度返回 `dungeonmanager:tick_gate_blocked` 照旧早退
- 子代理写了 12 个读取点混入（共 10 新类 + `MixinConfluenceDimContext` 线程上下文；`dungeonmanager.mixins.json` 已注册，jar 内 17 条 confluence 混入）：NPCSpawner 三处 respawnNPC/broadcastMessageToRegion/canAutomaticallyReturn、BossDelaySpawner 的 克苏鲁之眼/小鹿自然生成、WindState.tick、FallingStarItemEntity.summon、Sandstorm/Blizzard windPushEnabled、SpawnPlacementChecks.checkMonsterSpawnRules、PlayerUtils.dropMoney、EnvironmentalMachineBlock.failMixedSolutions；做法 = `@Redirect` config `BooleanValue.get()`，泰拉瑞亚维度返 true、否则原值（线程上下文由 levelTick$Post 设、三条链外读取自己 HEAD/RETURN 设/清）
- 子代理自己报的未做 5 条：`terraStyleLightningBolt`（读点在它自家 `ServerLevelMixin`，改混入类太险）、`showWindParticles` / `windSlantsRainClouds` / `blizzardAmbience`（客户端线程拿不到维度）、`dragonChargePlayer`（疑死代码）
- 未实测风险：`broadcastMessageToRegion` 按位置取 ordinal 0；三条链外 ThreadLocal 用 set/remove 不是 save/restore（嵌套理论上会串）；混入运行期是否真应用没起游戏验

### D-252 泰拉瑞亚维度实机首验通过：混入全部应用、维度跨重启从盘重建、进本成功（2026-12-23）
状态：`active`（dungeon-manager jar md5 `309841a97e1543d9b1e38112c73b2dee` 已部署；quickplay `terraria-test` 存档实测）

- 修的混入坑（全是启动即崩，逐轮改的）：① `TerrariaMixinContext` 不能放在 mixin 包（`IllegalClassLoadError: ... cannot be referenced directly`）→ 移到 `dimension` 包；② 混入类不能有非 private static 字段（`InvalidMixinException`）→ 线程上下文挪到普通类 `TerrariaMixinContext`；③ `@At(target=...)` 描述符写成 `BooleanValue;.get:()...` 错误、应为 `BooleanValue;get()...`；④ `SpawnPrediction` 类方法名是 `checkMobSpawnRules` 不是 `checkMonsterSpawnRules`，且 @Inject 到返回 boolean 的方法要 `CallbackInfoReturnable`；⑤ 门制 mixin target `ModUtils.prepareHardmode` / `MachineExplosion`（`failMixedSolutions` 里没有 `BooleanValue.get()` 调用点）→ 临时摘掉 `MixinConfluenceMachineExplosion`、`MixinConfluenceSpawnLight`（spawnWithoutLight 那条没放行）；⑥ confluence 目标混入 `@Inject/@Redirect` 都要 `remap = false`
- 实机证据（`terraria-test` 副本，latest.log）：`kept terraria dimension folder ...`（重启保留目录）→ `terraria dimension dungeonmanager:terraria reloaded from disk (seed -6389698585134765153)` → `created raid dimension dungeonmanager:terraria (seed ...) in 1504 ms` → `curated structure sets for raid: keep 21 of 167 sets (allow 30)` → `terraria pod spawn (0.5, 80.0, 1.5) (reused true)` → `entered dungeonmanager:terraria ... at pod (0.5, 80.0, 1.5), clock started (-1 ticks)` → `terraria entry snapshot ... (carried-in value 0)` → `ability core synced ... -> 'confluence'`；无 `Mixin apply ... failed` / `Game crashed`
- 仍未做：`blocksBiomeInjection()` 仍恒 true（无汇流群系）；17 里 5 条没放行（SpawnLight 已摘、闪电、3 条客户端、dragonChargePlayer 疑死代码）;`MixinConfluenceMachineExplosion` 摘着；事件系统打主世界风险没变

### D-253 剩余 4 条 config 开关放行落地（SpawnLight/MachineExplosion/客户端风/客户端暴雪），闪电那条目标不可碰（2026-12-23）
状态：`active`（dungeon-manager jar md5 `37f4ee43d3052068cd5095c39ad4f3f4` 已部署；quickplay `terraria-test` 复测通过：无 mixin 失败、无崩溃、进本成功）

- 子代理改的：① `SpawnPlacementChecks` 的方法名是 `checkMonsterSpawnRules`（不是 checkMobSpawnRules——前轮改错方向了），改回并重注册 `MixinConfluenceSpawnLight`；② `MixinConfluenceMachineExplosion` 其实是对的，重新注册；③ 新 `MixinConfluenceClientWind`（`WeatherHandler` 读的是 `BooleanValue.isFalse()` 和 `IntValue.getAsInt()`，客户端用 `Minecraft.getInstance().level` 判维度）放行 showWindParticles/windSlantsRainClouds；④ 新 `MixinConfluenceClientBlizzard`（`BlizzardAmbienceHandler.tick` 的 `isFalse()`）放行 blizzardAmbience
- **闪电那条（terraStyleLightningBolt）不可做**：读点在汇流自家混入类 `org.confluence.mod.mixin.server.level.ServerLevelMixin`，启动直接 `Cannot add target .../ServerLevelMixin`（混入不能混入混入类）→ 已把子代理写的 `MixinConfluenceLightning`、`MixinServerLevelTickLightning` 从 `dungeonmanager.mixins.json` 摘掉，jar 里类留着但未注册
- mixins.json 清理时连带正则删了行尾逗号（JSON 能解析，但格式有改动）
- 仍缺：汇流群系注入；事件系统 `OverworldUtils.getLevel` 拿主世界 level 的风险；`dragonChargePlayer` 疑死代码

### D-244 天境装备出境也削（照 aether 削别人家的方式镜像）+ 天境世界规则之钥让出境正常（2026-12-23）
状态：`active`（dungeon-manager jar md5 `50687e09a02334f0de8b4ba8d7d488c5` 已部署主实例；quickplay 实测主世界三条削弱全命中、天境副本内不削）

- 用户：「那天境的装备离开天境也削弱吧，按照它削弱别人的方式。然后天境世界规则之钥可以让天境装备离开天境正常工作。完成后push」。
- 先解 aether 1.5.10 拿原版公式（`AbilityHooks$ToolHooks` / `$WeaponHooks`，`javap -c` 实读，facts 有记）——
  - 工具：非天境工具挖天境方块（`isCorrectToolForDrops` 才削）→ `speed = max(pow(speed, speed>1 ? -0.5 : 1.5), 1.0)`（即 >1 的速度全压到 1）；
  - 武器：非天境武器打天境生物（主手 `ATTACK_DAMAGE` 词条和 > 基础值）→ `damage = max(pow(damage, damage>1 ? 0.6 : 1.6), 1.0)`；
  - 护甲：非天境护甲挡天境攻击 → 每件非天境 `ArmorItem` 的 `Attributes.ARMOR` 词条和 /15 加回伤害。
- 我们镜像（新包 `worldrule/`）：`AetherGearRule`（`isAetherDimension` = `aether:the_aether` 或 `kind=aether` 的副本；`isAetherGear` = `item.aether.*` 或 `aether:treated_as_aether_item`；`ruleActive` = `AbilityCore.isActive(player,"aether")`（客户端读 `ClientAbilityCore`）；`debuffEnabled` 反射读 `AetherConfig$Server.tools_debuff` 配置、读不到当 true）；`AetherGearEvents`（`PlayerEvent.BreakSpeed` + `LivingDamageEvent.Pre`）：
  - 工具：天境工具挖**非天境方块**（且 `isCorrectToolForDrops`）→ 同一公式；
  - 武器：天境武器打**非天境生物**（主手 ATTACK_DAMAGE 词条和 > 基础值）→ 同一公式；
  - 护甲：穿天境护甲被**非天境来源**打（来源 = `getDirectEntity()` 空则降级 `getEntity()`，给 `/damage ... by` 这种只填 causing 的人测用）→ 护甲值 /15 加回伤害。
  - 三条都：界内不削；戴天境规则之钥不削（`ruleActive`）。每次命中首次打一条 `[aether-gear] ...` 日志（每类一条/JVM）。
- 天境世界规则之钥：`data/dungeonmanager/world_rule_keys.json` 加 `"aether": ["aether:bronze_dungeon_key", "aether:silver_dungeon_key", "aether:gold_dungeon_key"]`（三把天境地牢钥匙任一，放能力核心槽即激活 aether 规则）；4 条 aether 条目（bronze/silver/gold/wild）`pool.json` 加 `"worldRule": "aether"`（槽空时在天境副本里兜底激活，跟其它界同口径）。
- 调试：`/dungeon gearchk`（ServerEvents）+ 探针命令。给 quickplay 实测用：打一行 `dim / aetherDim / rule / gear / mainhand / destroySpeed(stone)`。
- 实测（2026-12-23 07:47–07:56，quickplay 存档副本 `gear-test`，日志 `evidence/2026-12-23-aether-gear-debuff.log`）：
  - 主世界：`[aether-gear] tool debuff 3.0 -> 1.0 (zanite_pickaxe vs block.minecraft.stone)`；`weapon debuff 9.84 -> 3.9427302 (zanite_sword vs zombie)`；`armor debuff +0.5333 armor points returned (victim player)`（武神铠甲 8 护甲 /15）；`gearchk aetherDim=false rule=false gear=true destroySpeed(stone)=1.0`；
  - 进 `aether_wild`（`dungeonmanager:raid_1`）：`gearchk dim=dungeonmanager:raid_1 aetherDim=true rule=true gear=true destroySpeed(stone)=3.0` → 不削（3.0 原速）；
  - 脚本坑：测试 datapack 里 `/damage ... by zombie` 那步会把玩家推下 5×5 空岛摔出世界（`掉出了这个世界`）→ 后面排的 `/dungeon test` 被 `died during preparation` 卡掉；要么别在同一局里打玩家，要么打完立刻 `tp` 回原登录点。
- 没实测（进 open-questions）：把天境地牢钥匙装进 Curios `ability_core` 槽拿 `rule=true` 的放行侧（Curios 槽没有命令注入手段，靠 AbilityCore 既有链路；主世界 `rule=false` 已验证）。


### D-249 审价第二轮：价值表改小数 + 食物按配方 + 全表配方倒挂清理（2026-12-23）
状态：`active`（2026-12-23 已写回 `prices.json`（1925 → 2098 条，含 D-250 的 173 条）、`shop.json` 19 条买价重算；economy jar md5 `7d95b0f9bc084177e6017b3256c4c697` 已部署实例，启动到主菜单日志 `prices loaded bundled: 2098 entries` / `shop catalog loaded bundled: 48 entries` / 0 ERROR；**未进游戏看提示框/回收口/商店页数字**）
理由：用户 2026-12-23「木板1元钱，木台阶一元钱，木棍一元钱，我认为这不对」「生土豆个位数，烤土豆三十多，这对吗，你的定价依旧有误。我说过允许小数点。依旧审价，依旧使用天翼云的xing4.1preview」。
根因（`price-baseline/audit_prices.py` 实跑）：① 价值表全整数 + 单件 `ceil` → 0.5 的台阶/木棍被压成 1，和木板同价；更糟的是 2 木板（回收 2）→ 4 木棍（回收 4）凭空翻倍；② 食物按 N=2×饥饿+4×饱和 定价，烤土豆 34 而原料生土豆 5，烧一下 7 倍；③ 配方链倒挂 100 项（玻璃板 16 片、染色玻璃、苔石砖族、紫颂/紫珀、床/蜡烛/地毯、脚手架、梯子、弓/弩/箭、下界合金升级、鞍、盾牌…）。
新口径（写进 `revalue.py`）：
- 价值 = 原料成本链（配方/烧制/切石），烧制一次燃料 **2.375**（煤 19÷8），多材料 ×1.02，**小数两位**；
- **只往下修**：配方比现价便宜才改（杀掉合成印钱），不抬价；锚点（矿石/锭/宝石/种子/天然产物）不动；
- 食物：生食材按 **1×饥饿 + 2×饱和**（生土豆 2.2、生牛肉 6.6、生鸡肉 4.4、胡萝卜 10.2、生鱼 2.8、苹果 8.8、甜浆果 2.8），熟食/合成食物按配方（生 + 燃料），不再用 N 分；曲奇 2.5（8 块 = 20 > 面包 18，满足旧口径「曲奇不比面包便宜」）；
- 木族：原木 4 锚 → 木板 1、台阶 0.5、木棍 0.5、楼梯 1.5、栅栏 1.67、栅栏门 4、告示牌 2.17、梯子 1.17、碗 0.75、木剑 2.5、木镐/斧 4、木锹 2、木锄 3。
落地：
- economy `PriceTable` 改 double（exact/wildcard/tag 全 double，`getAsDouble`）；新增 `rawValue` / `sellValue` / `stackSell`；回收终端 `sellAll` 把所有格子未取整回收价加总后**整体 ceil 一次**；提示框显示整组回收价（新 lang key `tooltip.mcpack_economy.recycle_price_stack`）；`unitValue` 仍返回 int（dungeonmanager `TerrariaFee` 反射按 Integer 接，别改签名）。
- 脚本：`price-baseline/audit_prices.py`（审计）、`revalue.py`（小数复算提案）、`apply_revalue.py`（写回 + shop 买价 `ceil(价值×1.1)` 同步）、`pricelib.py`（**tag 跨 jar 合并**，按 key 覆盖会把 `#minecraft:planks` 只剩 1 个 mod 成员）。
- 数据：319 条改价（318 条提案 + 曲奇人工覆盖）；`shop.json` 19 条买价跟着重算（弓 47→25、弩 157→137、箭 7→6、铁剑 157→155、下界合金装备约 -7%）。
- 天翼 `xing4.1-preview` 复核：318 条分 8 批（40 条/批）发过去，回 158 条异议，逐条核过——绝大多数是它拿旧价当锚（以为小麦 20、玻璃 2、羊毛 12），不成立，未采纳。**坑：这个模型对这类清单会一直推理不输出正文，必须 `enable_thinking: false`（3–6 秒/批），否则 24k token 全烧在 reasoning 上、正文为空**。
代价/待验：① 提示框/回收口/商店页数字没进游戏目测；② 整体物价往下走（熟食、玻璃板、床/蜡烛/地毯、弓弩、下界合金装备），副本 loot 估值跟着降，raid-log 有样本后重对；③ 0.5 的单件回收仍向上取整成 1（整组结算才准），单卖一根木棍还是 1 币；④ 附魔台/信标/末影水晶等大件只做了配方一致性微调，没逐条审。

### D-250 cityworld / cityworld_cyberpunk 家具方块汉化 + 定价（2026-12-23）
状态：`active`（资源包 `cityworld_zh_cn.zip` 已进实例 `resourcepacks/` 并写进 `options.txt` 的 resourcePacks；173 条价格已进 `prices.json`；**未进游戏看中文名**）
理由：用户 2026-12-23「赛博世界的地图里面家具方块什么的都是英文需要翻译，需要定价，你也一并做了」。
- 汉化：两个 jar 只有 `en_us`（`cityworld_cyberpunk` 357 键、`cityworld` 30 键）→ 自写 zh_cn 资源包（`pack_format 34`，`assets/cityworld_cyberpunk/lang/zh_cn.json` + `assets/cityworld/lang/zh_cn.json`）：161 方块 + 36 物品 + 8 实体/职业 + 68 张画标题 + 11 配置 + 3 字幕 + 生成器/物品组全译；源 `mcpack-dev/cityworld-l10n/make_zh_cn.py`（可重跑）。
- 定价：174 个物品里 140 个有配方 → 按 D-249 同一套小数口径推（燃料 2.375、多材料 ×1.02）；34 个无配方底材人工锚（沥青 2.4、黑白大理石 8、深色混凝土 3、白色复合板 8、复合柜 40、餐车 700、全息块 62、耙纹沙地/踏脚石 1、磨损围栏=对应原版、鼠刷怪蛋 0 不进表）；共 173 条写进 `prices.json`（`cityworld_cyberpunk:*`）。
- 例子：皮沙发 97.5、霓虹灯 15.81、霓虹招牌 17.14、空调外机 277.95、服务器机架 504、悬浮车 2322.54、高管悬浮车 3791.34、沥青 2.4、沥青台阶 1.2。

### D-254 泰拉瑞亚维度挂上汇流群系注入（腐化/猩红/发光蘑菇 + 表面规则），主世界照旧不注入（2026-12-23）
状态：`active`（dungeon-manager jar md5 `95acb4f23541fa1e52e9e170e1007142` 已部署实例；quickplay `terraria-test` 实测进本、日志见 `evidence/2026-12-23-terraria-rest-biomes-events.txt`）
理由：D-253 留下的三件之一 —— 泰拉瑞亚维度只有原版群系（`MixinConfluenceBiomeInjector` 把 `install` 整条拦死，我们的运行时维度又不在 LEVEL_STEM 里）。
- 做法（新 `dimension/TerrariaBiomes`，纯反射、不依赖汇流编译期）：`BiomeRegionType.OVERWORLD` 的 3 个 region → `BiomeRegionTable.build(type, seed, biomeRegistry, regions, remap)` → `new RegionBiomeHandler(table, null)` → `biomeSource.confluence$setHandler(handler)`；再做 `generator.confluence$setSurfaceRulesTransform(rules -> SurfaceRuleRegistry.compose(categoryOf(dimType), rules))`（不给表面规则，腐化群系长出来还是普通草/石）。
- 复用汇流现成挂点：它自己的 `MultiNoiseBiomeSourceMixin`（priority 1100）对**所有** MultiNoiseBiomeSource 生效、`NoiseBasedChunkGeneratorMixin` 对所有原版 NoiseBasedChunkGenerator 生效（运行时都已实现它两个接口），我们只要在建好这一维的生成器/群系源上把 handler 与 transform 挂上去。`RaidDimensionFactory.createInternal` 里 `kind == CONFLUENCE` 时调 `TerrariaBiomes.install(server, generator, dimType, useSeed)`。
- remap 照汇流自己的秘密种子口径：`confluence$getBiomePair()` 给 from→to（一个世界只留一种邪恶群系）；拿不到就 identity。坑：`BiomeRegionTable.build` 的 remap 吃 `ResourceKey<Biome>`、`getBiomePair()` 给的是 `Holder<Biome>`，必须两头 `unwrapKey()`（第一版直接回 Holder → `ClassCastException` 注入失败）。
- 跳过它的 `OverworldPostProcessor`（私有内部类，只做「邪恶群系别贴着主世界出生点 128 格」和 notTheBees 秘密种子），传 null。
- 实测：日志 `terraria biome injection installed: 3 regions, 2 confluence biomes, possibleBiomes now 55`（原版 53 + 腐化类 2）、`terraria surface rules transform attached (OVERWORLD)`、`terraria biomes check: 55 possible (2 confluence)`；生成期汇流自己打 `Biome region confluence:the_crimson / the_corruption / glowing_mushroom took over at block (...)`（证明 handler 在真宽度上被调用）；无 mixin 失败、进本成功（`entered dungeonmanager:terraria at pod (0.5, 99.0, 1.5)`）。
- 没实测：地表方块是否真换成黑檀石/猩红一系（表面规则 transform 只打了 attach 日志，没进游戏看方块）；腐化群系里的怪/植物（`blockFeature` 对 confluence 命名空间放行，照理正常）。

### D-255 汇流的「主世界」改指向泰拉瑞亚维度：事件 level + 困难模式转换目标解除 D-249 的一律拦（2026-12-23）
状态：`active`（jar md5 `95acb4f23541fa1e52e9e170e1007142` 已部署；getLevel 改向实测命中，困难模式转换**未实机触发**）
理由：D-253 留的另外两件 —— 血月/哥布林军/史莱姆雨/日食等事件的 `open()` 都调 `OverworldUtils.getLevel(server)` 拿**主世界** `level` 来刷怪；`HardmodeConvertor.start` 也用它拿转换维度。放行 tick 后这些全会打到空岛主世界。
- 新 `MixinConfluenceOverworldLevel`（targets `org.confluence.mod.util.OverworldUtils`，`getLevel(MinecraftServer)` HEAD `setReturnValue`）：泰拉瑞亚维度活着就返回它 → 汇流的「世界」= 泰拉瑞亚那一维。反编译核实全 jar 只 28 处引用它，直调 `OverworldUtils.getLevel(server)` 的是 12 个 GameEvent 子类 `open()` + `HardmodeConvertor.start` + `ConfluenceData.get` + `ServerEvents` 的 `GlobalCloakData.fix`（ConfluenceData 改成存泰拉维度的 DataStorage，跟着死亡重置一起清 → 与 D-248 一致）。辅助类 `dimension/TerrariaLevels`（`active(server)` / `spawnPos(server)`）。
- 新 `MixinConfluenceHardmodeOrigin`（targets `HardmodeConvertor`，`@Redirect` `start` 里 `ServerLevelData.getSpawnPos()`）：圆心换成 `TerrariaRun.spawn()`（搭舱落点），不然改的是维度里 (0,0) 那一圈。
- `RaidContentGuard.blocksHardmodeConversion()` 改口径（D-249 的一律拦解除）：**没有泰拉瑞亚维度才拦**；有它就放行 `ModUtils.prepareHardmode()`（副作用一起放：secret flag 4L、neodymium/叶绿矿 reveal）。日志文案改为 `blocked confluence hardmode world conversion (no terraria dimension yet)`。
- 实测：`terraria biomes check ...; confluence world level -> dungeonmanager:terraria`（维度建好那一刻反射调 `OverworldUtils.getLevel` 返回的就是泰拉瑞亚维度）；进本后 tick、事件循环照常无报错。**未实测**：真打死血肉之墙触发 `prepareHardmode` → 看日志 `hardmode conversion centered on terraria spawn` + 约 90 秒后该维方块变成神圣一系（要游戏里打到那一步）。
- `dragonChargePlayer`（D-250 清单里"疑死代码"）：全 jar 扫一遍，只有 `ModCommonConfigs` 自己定义了这个字段，无任何读取点 → **确认是死开关**，不管它。
- 主世界的隔离不靠这条：主世界照旧被 D-251 那 12 条按维度 config 闸（线程上下文=主世界时返原值 false）挡住；`TickEvents.levelTick$Post` 本身仍对主世界+泰拉瑞亚放行（D-251 原样）。

### D-256 主世界（泰拉瑞亚维度）生态与建筑标准模块落地：5 群系边界标记 + 12 NPC 房屋预制体 + 3 地形覆盖规则（2026-12-24）
状态：`active`（数据模块 `mcpack-dev/terraria-ecosystem/` 已建并通过 95 项严格校验；**未接线进 jar、未进游戏实测**）

- 触发：kanban t_9d045654（auto-decomposer 从 t_e8177591「按照标准补全完成泰拉瑞亚维度建设」拆出）
- 做了（数据驱动标准模块，不新增方块/物品/结构——改动纪律第 1 条）：`data/dungeonmanager/terraria/` 三件——`biome_markers.json`（腐化之地/猩红之地/神圣之地/发光蘑菇群系/映月空海 5 类边界标记，群系 id 与中文名全部实测自 confluence 1.2.15 jar）、`npc_houses.json`（向导/商人/护士/爆破专家/军火商/染料商/油漆工/发型师/巫师/动物学家/树妖/松露人 12 种预制体，校验口径 = confluence 官方房屋四条件 + 本模块追加的门≥1 与室内中心照度≥9）、`terrain_overrides.json`（森林 `#minecraft:is_forest` / 沙漠 `#confluence:is_desert` / 雪原 `#confluence:is_icy` 三套 neoforge:remove_features 覆盖规则，清原版植被让 confluence 表面规则接管）
- 校验：任务原文「XING4.1preview validate --strict」**不存在这个命令行工具**（XING4.1preview 是模型名）→ 本机等价实现 `tools/validate_strict.py`（95 项：JSON 语法 / 数量恰 5·12·3 / 群系与 NPC 真实 / 方块 id 对照 confluence 1251 + 原版白名单 / 标签真实 / feature id 对照原版 196 实测），`STRICT VALIDATION PASSED: 95/95`，报告 `validate-report.txt`；打包 `mcpack-out/mcpack-terraria-ecosystem.zip`（18,030 B，md5 `288ceaab7c76c0b1f71c4352e9be1f67`）
- 没做（下一刀）：边界标记消费端接线（HUD/动作栏走 dungeon-manager 现有通道）、预制体摆放端（confluence 房屋探测器绑定 NPC）、地形规则按维度注入（参照 D-250 工作清单）；进游戏实测照旧挂 open-questions
- 教训：auto-decomposer 拆出的子任务里混着不存在的工具名，按「能落地的等价物」执行并如实说明，不硬编不存在的东西

### D-257 用户叫停 auto-decomposer 拆出的层级任务链；t_58bd959a「地狱层」核查为不可执行（2026-12-24）
状态：`active`
- 触发：kanban t_58bd959a（auto-decomposer 从 t_e8177591「按照标准补全完成泰拉瑞亚维度建设」拆出）。根任务正文是「杂活记得使用天翼的XING4.1preview」——**模型名被当成工具/规范名**，拆出「XING4.1preview test --mode=stress」这类不存在的命令。用户 2026-12-24 02:04 在兄弟卡 t_4a618f5d 评论「BLOCKED: 用户叫停：非用户本人布置的自动分解任务」。
- 核查结论（mcpack 复核）：①「XING4.1preview」是本模型名（xing4.1-preview，天翼），不是工具名，`test --mode=stress` 命令在本项目和 Hermes 里都不存在；②「地狱层 Y<-600」物理不存在——MC 1.21.1 下界 Y 0–127、主世界基岩底 -64，没有任何维度有 Y<-600 地形；③熔岩流模拟器（温度梯度/蒸发冷却/矿物结晶反馈）、3 处地狱祭坛（召唤物交互/音效/粒子）在 decisions/facts/open-questions、mcpack-dev 仓库、git log 里零记录——从没讨论过，不是没做完。
- 处理：**不编造内容施工**（红线：不新增自造结构/物品，自制必须先问）。若真实意图是下界主题（项目已有 burning_arena / soul_black_smith / 猪灵堡垒 / 下界要塞，D-108/D-109/D-142），Y<-600 那句是错的，其余可谈；若是通万界新加一「地狱界」，属设计决定，知识库零记录，需先过群内设计流程。选哪个由人定。
- 教训（同管道第三次幻觉规格，前科 validate --strict / check --layer，均已按等价物落地并如实说明；本次规格整体不可执行只能 block）：已补进 lessons.md。

### D-258 2026-12-24 凌晨试玩反馈批量修复：看板清理 + 汇流/天境按维度隔离第三轮 + 泰拉落点/提示/配方 + 天境饰品并入 Curios + 金币回退/播报下移/镰刀口径（2026-12-24）
状态：`active`（dungeon-manager jar md5 `c816cf483cf7465a84f0fc79bcd8ed8b`、economy `5ff79be33c5df34e81771b8f5ffa8b89`、killpop `cb6f888a7c4a02a9aacce1045e4fdf21` 已部署实例；启动到主菜单 0 mixin 失败，**未进游戏实测各画面**）

**A. 看板（kanban）清理**（用户 02:20「看板弄得乱七八糟，检查一下擦屁股」）
- 旧 6 张卡全是 auto-decomposer 从 t_e8177591 拆出的幻觉规格（D-257 已定性）：全部加评论后 archive；t_5d90e795 产出（与项目无关的自造云层/星宇层资源包 + 伪造 CSV）随 archive 清掉；t_9d045654 的真实产出已在 D-256。
- 新建 6 张真卡（assignee mcpack）：泰拉维度试玩修复 / 天境饰品槽隐藏+并入 Curios / WDA 战利品污染 / WDA 汇流串味 / 赛博家具汉化 / 金币贴图+击杀播报+镰刀。

**B. 汇流隔离第三轮（调查报告 `confluence-isolation-round2-notes.md`）**
- **伤害飘字**：`MixinConfluenceInfoGate`（client，targets `org.confluence.mod.client.info.InfoRenderDispatcher`，`render(Level,…)` HEAD cancel）→ 非泰拉维度不画跳数字。
- **死亡动画/喷血**：`MixinConfluenceDeathFxGate`（targets `DeathEffectHandler.onRendered(LivingEntity)` HEAD cancel）→ 非泰拉维度不生成断肢、不喷血。
- **流星雨天空动画**：`MixinConfluenceSkyGate`（targets `MeteorShowerSprite.renderMeteorShower` HEAD cancel）→ 基地主世界不再画（它自己内部只认 `OverworldUtils.dimension()` = 主世界，所以漏到空岛）。
- **血量/饱食度图标只在泰拉维度替换**：config `confluence-client.toml` `terraStyleHealth=true` / `terraStyleFood=true`（之前为躲主世界全局关着）；`MixinConfluenceTerraHudGate`（targets `TerraStyleHealthHud`+`TerraStyleFoodHud`，非泰拉 cancel）+ `MixinConfluenceHudUncancel`（targets `GameClientEvents.renderGuiOverlay$Pre` TAIL：非泰拉维度把 `minecraft:player_health` / `minecraft:food_level` 被汇流设上的 cancel 还原为 false → 原版心/鸡腿照画）。护甲层不动（`terraStyleArmor` 原本全局开，避免和 D-238 现状打架）。
- **WDA 村民无法被攻击**：根源 `EntityEvents.invulnerabilityCheck` 全局用 `confluence-common.toml` 的 `villagerInvulnerableToPlayer`（原 true）；**只改数据**把它设 false（备份 `.bak-d258`）→ 原版村民在各维度都能被打，汇流自家 NPC 走另一条 tag 分支不受影响。
- **战利品污染（汇流 add_table + 天境手套 + 召唤师契约附魔）**：`WorldIsolationEvents` 新增 `stripsForeignWorldLoot(dim)`（副本维度里排除泰拉长线维度与天境副本）与 `isForeignWorldItem(stack)`（物品命名空间 ∈ confluence/terra_curio/aether，或身上任何 `ItemEnchantments` 组件里有这些命名空间的附魔）；接到既有的 `cleanContainerLoot`（`MixinRandomizableContainer` 在 `LootTable.fill` 后调）和 `LivingDropsEvent` 过滤上。`MixinLootModifierManager` 继续按命名空间剔 global loot modifier（兜第一层）。
- 反编译结论存档在 `knowledge/confluence-isolation-round2-notes.md`。

**C. 泰拉长线维度体验**
- 报幕副标题：`RaidPreparation.announce` 对 `DimensionKind.CONFLUENCE` 改用新 lang 键 `gui.dungeonmanager.arrived_hint_terraria`「待满三天才能撤离 · 出门抽一成」（原来落到「不限时 · 击杀最终 boss 即可撤离」）。
- 首次落点：`RaidPlacement.placeTerraria`（D-258 新）——从原点螺旋扫 512 格，先只认平原类群系（biomes 路径含 plains/meadow/prairie），找不到放宽到任意平地；判据 9×9 高差 ≤1、脚下实心且非水/树叶/原木、上方 5 格空；`RaidPreparation.build` 的 CONFLUENCE 分支改用它替代 `placeWild`。
- **配方闸删除**：删 `MixinRecipeManagerConfluenceGate`（含 mixins.json 条目）——用户新口径「来自泰拉的配方不需要杀，除非与原版冲突」。旧闸副作用坐实：`confluence:shield_from_lead_and_iron` 产出 `minecraft:shield`，与主世界原版盾牌配方形状/材料完全相同 → `getRecipeFor` 命中汇流那条就被闸成空 → 主世界盾牌合不出来（被误杀的就是它）。铁皮药水 `confluence:alchemy_table/iron_skin_potion` 是 EMI 分类问题（EMI 无该 recipe type 分类），**未核实 EMI 现在能不能搜到**，记 open-questions。

**D. 天境（Aether）饰品并进 Curios + 隐藏两个按钮**（调查报告 `aether-accessory-button-notes.md`）
- 隐藏按钮（改 config `aether-client.toml`，备份 `.bak-d258`）：`"Disables the accessories button"=true`（背包里打开天境饰品槽那个）、`"Disables the Moa Skins button"=true`（云朵/恐鸟皮肤按钮）。
- 并入 Curios（数据）：`data/dungeonmanager/curios/slots/` 新增 6 个槽 `aether_gloves(1)/aether_ring(2)/aether_pendant(1)/aether_cape(1)/aether_shield(1)/aether_misc(2)`（icon 用 `aether:slot/*`，order 210–215），`curios/entities/slots.json` 挂给 player；`data/curios/tags/item/aether_*.json` 按天境 jar 的 `accessories_*` tag 物品逐条列出。
- **未做（open-questions）**：天境饰品效果读的是 Accessories API 的 `AccessoriesCapability`，装在 Curios 槽里**效果不会触发** —— 需要写 Curios↔Accessories 效果桥（Accessories 有 `attemptToEquipAccessory` / `equipAccessory` 可反射调），这段未实现。
- 另：天境自带 `owo-lib` 依赖、Accessories/nitrogen 是 aether jar 内 jar-in-jar（实例 mods 目录里没有独立 jar）。

**E. 小修**
- 金币贴图回退（用户「更丑了」）：`economy` 的 `models/item/coin.json` 恢复 D-049 的 3D 硬币堆模型（原版 `gold_block` 贴图），删 D-239 自绘 2D `textures/item/coin.png`。
- 击杀播报下移：`killpop` `MobKillPopupRenderer.ICON_Y_RATIO` 0.62 → 0.72（重编 killpop；killpop 缺 `libs/` 已从 dungeon-manager 拷一份）。
- 镰刀斜角判定：代码本来就是**六面相邻**扩散（`Direction.values()` 不含斜角），把口径写进 tooltip「六面相连的一整片一次收走（斜角不算相连）」。
- 赛博汉化：zip 387 键本来 100% 覆盖，真因是 `options.txt` 的 `resourcePacks` 没启用；子代理写成 `resourcePacks:[file/cityworld_zh_cn.zip]`（**非合法 JSON 数组字符串**）导致整份 options 解析失败（日志 `Failed to load options`）；本轮已改成 `resourcePacks:["file/cityworld_zh_cn.zip"]`，**待再启动一次确认 options 正常加载 + 包生效**。
- 顺带：`ServerEvents` 的 terrariagen 探针钩子 + `TerrariaUndergroundProbe.java`（上一轮未提交）保留在源码里，随本次重编进 jar。

**未实测清单**（都挂 open-questions）：泰拉维度血/饱食度换图标、WDA 村民可攻击、WDA 箱子/掉落过滤（含召唤师契约附魔书）、流星雨不再出现在基地、寿命/飘字/死亡动画消失、天境两按钮消失 + Curios 新槽显示、金币 3D 回退观感、击杀播报位置、赛博汉化生效、选择落点落在平地。

### D-259 天境饰品 Curios↔Accessories 效果桥（续 D-258，2026-12-24 04:00）
状态：`active`（dungeon-manager jar md5 `22cddf2b709ea05a5b3669afcd5cb42a` 已部署（D-259 桥的 589ac850 + 04:00 补的霓虹副本战利品过滤缺口；589ac850 启动到主菜单 84 秒 0 ERROR、事件订阅已挂）；**进游戏戴天境饰品的效果/渲染未实测**）

- 背景：D-258 把天境 6 个槽并进了 Curios，但天境的能力/渲染读的是 Accessories API（`EquipmentUtil` → `AccessoriesCapability.get(entity).getFirstEquipped(...)`；`EntityHooks` 披风/手套/项坠渲染读 `AccessoriesContainer`；`AbilityHooks$AccessoryHooks` 扣耐久走 `SlotEntryReference`），装在 Curios 槽里什么都不生效。用户 03:52 质问「怎么又停了」——不该把这张卡 block 着等拍板，直接补桥。
- 新类 `com.mcpack.dungeonmanager.curios.AetherAccessoryBridge`（`@EventBusSubscriber` 游戏总线）：
  - `PlayerTickEvent.Post` 每 10 tick 对一次账；`LivingDeathEvent`（ServerPlayer）先把镜像清掉防复制。
  - 读玩家 Curios 的 6 个 `aether_*` 槽（`CuriosApi.getCuriosInventory(player)` → `getStacksHandler(slot)` → `getStacks()`）。
  - 在 Accessories 侧找带 `CUSTOM_DATA.dungeonmanager_aether_mirror=true` 的镜像（`cap.getContainers()` → `getAccessories()`）；同种物品配对，**两边耐久取 max 互抄**；Curios 没有的镜像删（`setItem(EMPTY)` + `markChanged()`）；Curios 新戴上的用 `cap.attemptToEquipAccessory(copy, false)` 装一份（`javap -c` 确认 boolean=false 是真装，不是模拟）。
  - 所有阶段 try/catch(Throwable)，首个异常只记一条 `[dungeonmanager] aether accessory bridge (...) failed` warn，不炸 tick。
- 构建：`dungeon-manager/libs/` 新增 `accessories-neoforge-1.1.0-beta.48+1.21.1.jar`（从 aether jar 的 jar-in-jar 里抠出来），`build.sh` 的 CP 加它和 `libraries/it/unimi/dsi/fastutil/8.5.12/fastutil-8.5.12.jar`。晚点卸天境时要一起删这条 CP 和 `AetherAccessoryBridge`。
- 已知缺口：Accessories 那边把镜像耐久扣爆时会直接清空 Accessories 槽，下一次同步会把 Curios 那件按最后同步到的耐久重新镜像 —— 相当于最后 1 点耐久会续一下；不影响功能/复制平衡。
- 未实测：戴上手套/戒指/项坠看能力是否生效、披风和手套渲染是否出、死亡是否只掉一份、摘下来能力是否消失。

- D-258 补丁（04:00）：`WorldIsolationEvents.cleanContainerLoot` / `onLivingDrops` 之前整段被 `isNonNeonRaidDimension` 挡着，霓虹副本（赛博三章）不会剔别的界物品 —— 已改成两个开关各自判维度：非霓虹副本剔义体+别的界，霓虹副本只剔别的界。

### D-260 青铜地牢（Aether 副本）进入慢 / 进去后卡死的根因：Aether 旋风互推 bug → 用一条 tag 数据修（2026-12-24 07:00）
状态：`active`（dungeon-manager jar md5 `6f14dadaf748fab509febc4259806a02` 已部署，**未重启游戏实测**）

- 触发：用户 06:48 进 `aether:bronze_dungeon`（raid_1）后问「为什么加载那么慢」。查 `logs/latest.log`（06:47–06:52）。
- **进入那 10.6 秒是正常账**：`preparation started` 06:48:18.147 → `entered` 06:48:28.961。拆开 = locate 472 ms + 结构区块同步生成 **3245 ms**（44 个 piece）+ 舱所在区块 647 ms + 搭舱 256 ms + **5 秒倒计时**（`COUNTDOWN_MS`，旧设计，不是卡）+ 传送前检查；这段期间 `Can't keep up 4759ms` 就是结构区块同步生成堵住服务端线程。
- **进去后 2–40 秒的假死不是 dungeon-manager，是 Aether 的旋风（Whirlwind）**：06:50:45 起 `Can't keep up 2013/3728/3044 ms`，06:52:07 `ModernFix watchdog: A single server tick has taken 40001 ms`，6 份线程转储的 `Server thread` 全部停在 `AbstractWhirlwind.aiStep → LivingEntity.travel → Entity.move → BlockCollisions/BlockGetter.clip`（旋风互相用 `setDeltaMovement` 把对方甩飞 → `Entity.move` 每刻大涨位移，遍历海量方块）。
- **上游确认**：The-Aether-Team/The-Aether #2782（Whirlwind's pathfinding can cause server to hang and crash，1.5.9）与 #2809（Evil Whirlwinds 卡顿，1.5.10）同一根因；修复提交 `c93e0bc`（PR #2810，2025-10-08）改动 = 把 `aether:whirlwind` / `aether:evil_whirlwind` 加进实体 tag `aether:whirlwind_unaffected` + 删掉 `if (entity instanceof AbstractWhirlwind) entity.discard()`。**Modrinth 上 1.21.1 最新仍只有 1.5.10（2025-09-28），修复没发版。**
- **修法（只改数据，不动 jar）**：dungeon-manager 数据包里加 `data/aether/tags/entity_type/whirlwind_unaffected.json`（`replace:false`：加 `aether:whirlwind`、`aether:evil_whirlwind`）。`AbstractWhirlwind.aiStep` 的循环本来就按 `#aether:whirlwind_unaffected` 过滤 → 旋风不再互推，上游修复等价（那个 `discard()` 分支随过滤永不命中）。
- 没做：没把 5 秒倒计时砍短（旧设计，砍要另定）；没找旋风生成权重来减少青铜副本里的旋风数量（先看这条 tag 够不够）；游戏要**重启**才加载新 jar 数据包。

### D-261 2026-12-24 试玩反馈四条修复：泰拉 HUD 改撤离舱开放倒计时 + 向导进维度就生成 + 天境饰品槽译文改通用名 + 多人泰拉双死的失救/删目录（2026-12-24 08:40）
状态：`active`（dungeon-manager jar md5 `57f876e6405d639779d88c5f3095d22d`、195 class、0 个 0 字节 class，已部署实例；主菜单 0 mixin 失败/0 ERROR；**单机 quickplay 实测：进泰拉维度生成向导、死亡重置日志与目录清理通过；HUD 画面、多人心跳、新局清残留未实测**）

**A. 泰拉副本「不限时」→「N 分钟后撤离仓开放 / 撤离仓已开放」**
- `RaidHudPayload` 加 `mode`（0 常规限时 / 1 泰拉撤离舱倒计时 / 2 不限时；`MODE_CLOCK/MODE_POD/MODE_UNLIMITED`）。`RaidTimeoutHandler.showCountdown` 传 `server`，`spec.kind()==CONFLUENCE` 时 `seconds = ceil((REQUIRED_TICKS − TerrariaRun.ticksInside())/20)`，到 0 表示已开放。`RaidHudRenderer` 按 mode 画：>0「%s 分钟后撤离仓开放」（分钟向上取整）、=0「撤离仓已开放」（绿）。新 lang 3 条（zh/en）：`gui.dungeonmanager.hud_pod_open_in / hud_pod_open / hud_untimed`（原 `"不限时"` 字面量也改走 key）。
- 终端右栏：泰拉详情页「限时/不限时」那行改 `arrived_hint_terraria`（待满三天才能撤离 · 出门抽一成）；`durationLine` 对 CONFLUENCE 返回「60 分钟」（系列列表里不再写「不限时」）。

**B. 进泰拉副本没有向导**
- 根因：汇流只在 `PlayerEvents.loggedIn` 调 `NPCSpawner.INSTANCE.trySpawnGuide`，那句写死 `serverLevel.dimension() == OverworldUtils.dimension()`（恒 `minecraft:overworld`）；D-255 只改了 `getLevel(server)`，所以泰拉维度永远不满足，而且进维度不是登录事件。
- 修：新 `dimension/TerrariaGuide.trySpawn(player)` —— 仅泰拉维度，反射调汇流自己的 `NPCSpawner.INSTANCE.spawnAtPos(level, player.blockPosition(), NpcEntities.GUIDE.get())`（复用它自己的「区域内已有向导」判重与安全落点搜索，不造新 NPC、不改汇流数据）；调用期间挂 `TerrariaMixinContext`（D-252 的 NPC 开关放行）。挂在三处：`RaidPreparation.enter`（CONFLUENCE）、`ServerEvents.onPlayerChangedDimension`（to=terraria）、`ServerEvents.onPlayerLoggedIn`（已在 terraria 维度里）。连调两次只生成一只（实测第二次 `already nearby`）。

**C. 6 个天境饰品槽没有译文 / 名字带「天境」**
- 只补 lang + 改显示名（数据）：`curios.identifier.aether_gloves 手套 / aether_ring 戒指 / aether_pendant 吊坠 / aether_cape 披风 / aether_shield 护盾 / aether_misc 饰品`（zh/en 各 6 条）。槽 id / 容量 / tag 一律不动（D-259 的桥认 `aether_*` 这 6 个 id；没并进 D-124 的 `rings/hands` 通用槽 —— 那是另一套容量与 tag，改它等于换机制，用户没要求）。

**D. 多人泰拉「都死出来」：先死的背包没清 + 世界不重置**
- 根因 1（背包没清）：A 先死 → `RaidDown` 判成可救阵亡（观战）；B 后死 → `hasRescuer` 把「还在死亡屏上、血 0 等重生」的 B 当成能救人的人 → A 一直卡观战；随后死亡重置的 `remove()` 里 `RaidDown.forget` 把 A 恢复成生存、满血、**背包原样**传回主世界。修：`hasRescuer` 跳过 `!isAlive() || isDeadOrDying()` 的玩家；`RaidDown.failDimension(server, key, reason)` 在拆泰拉维度前把还在等救的人全判失救（走真死 + 掉落留维度里随维度删），`RaidTimeoutHandler` 的死亡重置分支先 `failDimension` 再 `remove`（之后清掉 fail 又立起来的 flag）。
- 根因 2（世界不重置）：实测（08:20–08:21 日志）`deleteTerrariaFolder` 单次 `Files.walk` 遇到 `data/DistantHorizons.sqlite-wal: 另一个程序正在使用此文件` 就抛异常中断；且 DH 的 sqlite 句柄在维度关掉后仍被占着，目录改名也不行（`WinError 5`）。修：`RaidDimensionFactory` 改成 `wipeTerrariaFolder` —— 逐个文件删、删不掉的跳过不中断，判据改为「世界数据没了」= `region/entities/poi` 无文件且 `data` 下除 `DistantHorizons.sqlite*` 外无内容；残留的 DH 缓存由 `tickTerrariaDelete` 每秒静默重试 60 次（不刷日志），删不掉就留一句 INFO 交给下次启动清理（`ServerEvents` 启动清扫会删）。另：`remove()` 对泰拉先把 `TerrariaRun.reset()` + 汇流进度重置放到最前面（后面任一步抛异常也不让下一局沿用旧种子）；新开泰拉局时（`run` 非 active）建维度前再 wipe 一次并记 `old world wiped`。
- 待实测：多人真双死（本次单机只验了「死在维度里 → 重置 + 清目录」这条链）；HUD 倒计时画面；新开泰拉局（`dungeonmanager_terraria_run.dat` 为 inactive 且目录里只剩 DH sqlite）能否直接用新种子起图。

### D-262 2026-12-24 天境世界规则之钥只留黄金钥匙（用户拍板）
状态：`active`（纯数据改动：`data/dungeonmanager/world_rule_keys.json` 的 `aether` 数组三把砍成一把；dungeon-manager jar md5 `9cf986657e6fc0062131658b9f9700f3` 已部署实例，重启生效）

- 用户原话：「钥匙仅保留黄金钥匙吧」。`world_rule_keys.json` 的 `aether` 只留 `aether:gold_dungeon_key`；青铜/白银钥匙从能力核心槽不再激活天境规则。
- 影响面：`aether:bronze_dungeon_key` / `aether:silver_dungeon_key` 的掉落和「钥匙开 boss 房宝箱」是 aether 原版机制，不受影响；青铜/白银副本内空槽兜底激活（pool.json `worldRule: aether`）也不受影响——兜底跟钥匙无关。变的只有出境：主世界戴青铜/白银钥匙不再放行天境装备削弱，只有黄金钥匙放行。
- D-244 open-questions 里「钥匙放行侧没实测」那条现在口径收窄为只测黄金钥匙。

### D-263 暮色森林（Twilight Forest）被否——「太老套了」；新界候选改到 2026 年的新维度 mod（2026-12-24）

状态：`active`（只是候选口径，未拍板、未装）

- 用户原话：「暮色太老套了」。2026-12-24 第三批素材实查里推的 `The Twilight Forest 4.8.3260` 作废，不再作为第 5 界候选；jar 留在 `%TMPDIR%/structjars2/`，不进实例。
- 改推的候选（都在 facts「第四批：新维度（世界观）mod 实查」里，1.21.1 NeoForge 有货、已拆包）：**Mielon's The Sift**（MIT，89.4 万下载，2026-12-22 更新，裂缝维度 / Ichor+sculk，27 结构，模板 0 写死属性）、**Chrono Dawn**（LGPL-3.0，时间主题，boss 房要钥匙+齿轮，12 结构，0 写死属性）、**Valoria**（CC-BY-NC，亡灵/死灵巫师线，22 结构，0 写死属性）、**Dive Into the Abyss**（GPL-3.0，远古文明沉没的深渊，11 结构含 5 神庙，0 写死属性）、**Eternal Starlight**（MIT，D-133 旧候选，33 群系 3 boss，0 写死属性）。
- 判断口径：**模板里没有写死血量的才是能用的**（WDA 就是栽在这条），维度 mod 的怪数值写在代码里，进游戏实测前不给结论。

### D-264 终端的「遗构（MVS）」系列并进 WDA 系列，系列名改叫「原版」（2026-12-24）

状态：`active`（已实现、jar 已部署实例，待重启游戏目测）

- 用户原话：「WDA 和你之前弄的三个结构那个都属于 mc 原版世界观，其实可以合并分类了」→ MVS 三本（赤红高塔 / 矿坑营地 / 望海塔）和 WDA 是一类（MC 原版世界观、原版怪），不该单占一个系列。
- 改动（`RaidSeries.java`）：删掉 `MVS` 枚举常量 + `of()` 里 `mvs` 命名空间那一支（落到兜底 → WDA）；系列列表现 5 个 —— 原版 / 灾变 / 霓虹界 / 天境 / 泰拉瑞亚。`RaidTier.members()` 只筛 `DIFFICULTY_1`（mvs 三本是难度 2，不受影响）。
- 文案：`gui.dungeonmanager.series.wda` 中文改「原版」、英文改「Vanilla」；`gui.dungeonmanager.series.mvs` 中英两键删除。
- 数据面：`pool.json` 没动。原版系列 38 条（WDA 31 + 下界要塞 / 猪灵堡垒 + mvs 三本 + village_plains）；中间列表 = 难度 1 档随机行 + 其余 36 个单列（难度 1 的 monastery / merchant_campsite 并进随机档）。
- dungeon-manager jar md5 `5a935e127c11f32e82a830f09cd9f254` 已部署实例（`mods/` md5 一致），**未进游戏看界面**（当时有一个游戏进程在跑，重启才加载新 jar）。

### D-265 `/dungeon addtime <分钟>`：临时的副本倒计时加时指令（2026-12-24）

状态：`active`（已实现、已进游戏实测通过）

- 用户要求：加一个给副本倒计时加时间的指令，**临时那种，不会动配置**；单位定「分钟」（先按秒提，用户改成分钟）。
- 做法：`RaidClock.addTime(key, tickCount, extraTicks)` 只改内存里的 `DURATION` 表（并清 `FIRED`、没开局记录就补 `START`），返回加完后的剩余 tick；不限时局（`duration <= 0`，灾变 / 泰拉）返回 -1。`/dungeon` 挂 `addtime <minutes>`（`FloatArgumentType` 0.1–600，支持 1.5 这种小数），不在副本维度里 / 不限时局各回一句拒绝；成功后给该维度所有玩家弹 `[副本] 加时 X 分钟，剩余 M:SS`，日志 `addtime <dim> +X min by <玩家> (remaining M:SS)`。
- 不改 `pool.json`、不改 `RaidClock.begin` 的配置值；维度一拆 `RaidClock.forget` 就没了，重启也失效（`/dungeon status` 那行「限时」仍打印配置值，只有 HUD 倒计时体现加时）。
- 实测（quickplay 存档副本 `addtime-test`，jar md5 `5a935e127c11f32e82a830f09cd9f254`= 含 D-264 的部署包）：主世界里先敲 `addtime` 无 `addtime` 日志（被拒）→ `dungeon test fishing_hut` 进本 `clock started (36000 ticks)` → `addtime 2` 日志 `remaining 31:46` → `addtime 1.5` 日志 `remaining 32:54` → 游戏内 HUD 左侧实拍「剩余 32:13」。证据 `dungeon-manager/evidence/2026-12-24-addtime-command.txt`。测试存档已删，`新的世界` 未动。
- 未实测分支：不限时局（灾变 / 泰拉）那句拒绝只走查、没进游戏敲；多玩家同时收到提示只走查。

### D-266 铁魔法、Ars Nouveau 都被否；「全过程有内容」的候选只剩 Goety（2026-12-24）

状态：`active`（只是口径，未拍板、未装）

- 用户原话：「铁魔法太老套了」「ars 的魔法机关要求有点高，不适合搜打撤」→ `Iron's Spells`（D-043 停用的 4 个 jar）和 `Ars Nouveau` 都不再考虑；同时否掉了「内容全在界内」那一类（Valoria 主世界只有 8 条武器配方、Eternal Starlight 52 条装备配方全要界内材料）。
- 口径固定三条：**全过程有内容**（像铁魔法那样从头到尾都有新东西）+ **不靠基地摆机关**（搜打撤，捡到就能用）+ **不老套**。
- 按这三条筛第二轮（facts「第八批」）：**Goety**（MIT，407 条真进度、758 物品、51 结构、313 生物，前置 Patchouli + Curios 已装，还有 goety-cataclysm 接灾变）是唯一大而全的；**Malum** 轻量同路线（但 867 条进度全是配方解锁、真进度 0，早期还要先弄 `refined_soulstone`）；Paradise Lost 是 Aether 重做跟天境撞车；Eidolon Repraised 是非官方移植且要 Apotheosis；Mahou Tsukai / Psi 体量或形态不合。
- 注意：**判「内容量」时 `advancement` 要扣掉配方解锁**（1.21 每个配方生成一条 `/recipes/` 路径的 advance）——Goety 407/407 真，Ars 39/344，Malum 0/867，Eternal Starlight 61/1339，Valoria 27/499。

### D-267 回收价与余额不取整：允许小数（2026-12-24）

状态：`active`（已实现、两 jar 已部署实例、起客户端到主菜单 0 ERROR；未进游戏看真实数字）

- 用户原话：「不取整，允许小数点在余额里面」（起因：问「一个木棍会显示价值为小数吗」→ 答现在提示框是整数「回收 1」→ 用户改口径）。D-243 那次「价值表允许小数、只在整组结算时 ceil 一次」的整组向上取整也一并作废。
- 口径：价值表小数（木板 1 / 台阶 0.5 / 木棍 0.5 / 烤土豆 4.58）原样算；计算全程 double，**只在两处落到分（0.01，四舍五入）**：进余额、界面显示（去掉多余尾零：0.45 / 28.8 / 12）。木棍：单根显示「回收 0.45」，一组 64 根「回收 28.8（整组 64 个）」；烤土豆 4.58→4.12（×0.9 后 4.122）。
- economy 改：新增 `Money.java`（round2 / fmt）；`Balance` 改 double 存储（NBT 同键，`getDouble` 对老 long 存档自动兼容）、`add/set/copy` 改 double；`PriceTable.sellValue` 硬币按面值不打折（以前 raw 1×0.9 再 ceil 成 1，现在必须显式按面值，否则硬币变 0.9），`stackSell/unitSell` 返回 double 到分；提示框、回收口、商店两屏、`ShopTerminalMenu` 余额同步（按分拆两个 int DataSlot）全部改小数显示/比较；取硬币 = `floor(余额)`（28.8 取 28 枚，0.8 留着）。商品单价仍是整数（shop.json 没动）。
- dungeon-manager 改：`TerrariaFee` 改反射 `PriceTable.rawValue`（double）算带入/带出价值、手续费 `round2(净额 × 10%)`、`Balance.get/add` 反射改 double 签名（原来按 `long` / `Integer` 接，参数类型对不上会 NoSuchMethod → 两 jar 必须一起部署）。
- jar：economy `3fe2195d56f364270a920c356e1c5e0e`、dungeon-manager `10155021b6f818c835edb9804e0b4e17`，实例 `mods/` 已覆盖（旧包备份 `.bak-before-d266`），`latest.log` 0 ERROR / 0 mixin 失败、`init: 2098 prices, 48 shop goods, coin value 1.0`。
- 待实测：进游戏悬停木棍看「回收 0.45」、卖一组看余额 28.8、商店买卖合计与余额显示、取硬币抹零、泰拉撤离手续费日志。

### D-268 余额允许为负数（泰拉手续费交不起就欠着），但不许欠钱买东西（2026-12-24）

状态：`active`（已实现、两 jar 已部署实例、起客户端到主菜单 0 ERROR；未进游戏实测负数）

- 用户原话：「余额允许为负数得了，但是不能欠钱买东西」。D-266 里「手续费余额不够就扣到 0（缺口免掉）」作废——那等于进本前把余额花光就能逃掉大部分手续费。
- 改：`Balance.get/set/add/copy` 去掉 `Math.max(0, …)` 钳制，余额可为负、下不封顶（NBT 仍是 `mcpack_economy:balance` 一个 double）；`TerrariaFee.chargeBalance` 不再按余额夹取，手续费全数扣，余额不够就变负，日志多打 `balance now X`。
- 不许欠钱买东西：商店购买那条路本来就有余额检查（`ShopTerminalMenu.buy` 余额 < 合计直接回「余额不足」；`ShopBuyScreen.canBuy` 余额为负时购买键灰）；取硬币 `floor(余额)` 在负数时取不到（回「余额不足」）。军械商是绿宝石交易，不碰余额。
- jar：economy `96fd651f7c877c748281d0a1c4f78cb4`、dungeon-manager `d0557e57af660d2944f20360e49472cf`，实例 `mods/` 已覆盖。
- 待实测：余额不足时撤离看日志 `fee X (balance paid X, balance now -Y)`、之后开商店看余额显示负数且购买键灰、卖东西后余额回升。
