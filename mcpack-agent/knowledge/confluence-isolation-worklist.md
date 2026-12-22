# 汇流隔离：剩余条目与工作量预估（2026-12-22 排期）

> 前提（用户 2026-12-22 定）：**这个整合包不考虑汇流版本更新**，所以「跟着上游重核补丁」的成本不计入。补丁链一次写完就封版。
> 已完成的：生物、地物、洞穴、成就、战利品表（44 条 GLM）、词条池、21 个配置开关 —— 见 D-226 / D-229 / D-230 / D-231。
> 下面是**还没隔离的**，注入点都是从 jar 常量池核过的；行数是**我的预估**，不是实测。

| # | 条目 | 做法 | 预计新增行数 | 预计工时 | 风险/说明 |
|---|---|---|---|---|---|
| 1 | 伪装系统 `GlobalCloakData` | 先定性触发条件（读 `StepRevealingBlock` / `RegisterCloakDataEvent` 的调用者）；再在 `Level#getBlockState`、`BlockState` 属性判定、`Item#getName` 三处按维度放行 | 定性 0 行 · 闸门 60–100 行 | 2–3 小时 | 最后定；不确定它是「事件期间临时伪装」还是「常驻」，定性错了后面全白写 |
| 2 | 秘密种子 + 建世界界面 | 客户端 mixin 取消 `CreateWorldScreenMixin` 的 `resetWorldOptions` 追加、`WorldCreationUiStateMixin` 的种子入口 | 30–50 行 | 1 小时 | 纯客户端，改完只需看建世界界面没它的按钮 |
| 3 | 矿车掉落被换 | `AbstractMinecartMixin#getDropItem` / `createMinecart` 取消替换 | 15–25 行 | 40 分钟 | 会改变原版矿车回收体验，实测要拆一辆矿车看掉什么 |
| 4 | 墓地判定 | `MobMixin#checkGraveyard` 直接返回 false | 10–20 行 | 30 分钟 | 它按墓碑数判「墓地」再刷怪；我们已有自己的墓碑系统（D-073），必须关 |
| 5 | 铁砧强制合并 | `AnvilMenuMixin#createResult` 取消 `couldAnvilForceMerge` | 15–25 行 | 40 分钟 | 与词条同源（重铸台），词条已关这条也会残一段 |
| 6 | 额外背包捡物 + 硬币排序 | `InventoryMixin` 取消 `insert2Extra` / `sortCoins` | 25–40 行 | 1 小时 | 它的 `ExtraInventory`（弹药/钱币/染料/垃圾桶格）还在，只是不再自动收；要不要连格子一起隐藏是另一个决定（+40 行） |
| 7 | 经验掉落 | `LivingEntityMixin#takeXpDelay` / `getExperienceValue` 取消改写 | 20–30 行 | 1 小时 | 影响升级手感，实测要打怪看经验 |
| 8 | 死亡界面复活等待 | 客户端 `DeathScreenMixin` 取消 `confluence$respawnWaitTime` | 15–25 行 | 40 分钟 | 纯显示 + 按钮延时，风险最低 |
| 9 | HUD 血量/饥饿/魔力外观 | **改配置，不写代码**：`HUD.Health.terraStyleHealth=false`、`HUD.Food.terraStyleFood=false`、`HUD.Mana.manaStyle` 收掉 | 0 行 | 10 分钟 | 已确认这几个键存在（`confluence-client.toml`） |

**合计**：约 **200–320 行 mixin**（9 条里 1 条是配置），预计 **7–9 小时**，其中 3–4 小时是写代码、3 小时左右是实测定性（每条都要进一次游戏看现象）。

## 另一条路：直接改它的 jar

不考虑版本更新的话，**把上面 8 条在它 jar 里直接删掉/改掉**比写 mixin 省，我们这边 0 行代码，工作量大约 2–3 小时（解包、改字节码或改 class 里那几处条件、重打包、起游戏验）。

代价是许可：汇流是 **LGPL-3.0-only**，改过它 jar 内的代码再分发，改动部分必须以 LGPL 公开源码（facts 里已记）。我们自己玩/小范围不分发没问题；一旦要发整合包给外人，就得按这条走。

## 建议顺序

1（伪装）值得先定性 —— 它是唯一「不知道什么时候会发生」的东西，其它 8 条都是确定会发生的已知行为。定性完剩下的按 3→4→6→7→5→8→2 的顺序做，每做完 2–3 条进一次游戏统一验。
