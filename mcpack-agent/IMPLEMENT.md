# 实施记录：QQ 群智能体「搭子」

> 2026-12-13。本次实际做了什么、现在是什么状态、怎么继续。

## 已完成

| 项 | 结果 |
|---|---|
| 独立 profile | `mcpack`（`hermes -p mcpack`，也可用 `mcpack` 包装器） |
| 人格 | `%LOCALAPPDATA%\hermes\profiles\mcpack\SOUL.md`（按人格卡规范写：可执行约束、频率代替偶尔、点名禁用句式、见识上限、诚实边界） |
| 项目知识库 | `E:\Hermes_Program_WorkSpace\mcpack-agent\`（AGENTS.md + knowledge/ 五件） |
| 维护技能 | `project-kb-maintain`（记录决定/事实/归档/周检回收四套动作） |
| 模型 | agnes-2.5-flash（继承 default，便宜档） |
| QQ 通道 | qqbot 插件已复制到 mcpack，**AppID 1905222122 已从 default 迁到 mcpack** |
| 通道策略 | `dm_policy: closed`（私聊关）、`group_policy: open`（群内 @ 可用） |
| 工具集 | file / skills / memory / web / todo（**去掉了 code_execution**） |
| 记忆 | 已清空克隆来的 MEMORY.md / USER.md（原文件含私人信息，不能进群） |
| 技能 | 已清理到只剩 project-kb-maintain（原来克隆了 63 个） |

## 验证证据（实际跑出来的）

1. `hermes -p mcpack chat -q "一句话说清楚你是谁..."` →
   > 我是 Hermes 跑的 AI，名字搭子，在这个三人群里跟你们俩做 MC 整合包——奇幻 boss × 搜打撤。

2. `"现在项目定的哪个版本？为什么排除另一个？"` →
   > 定的 1.21.1 NeoForge，排除 1.20.1 Forge 是因为「限大小 + 新种子维度 + 自动撤离」这套工具链（Brecher's、Dimensional Structure Restrict、DimWorldBorder）只有 1.21.x 构建。

   → 说明它会读 `knowledge/decisions.md`，不是瞎编。

3. `"你能用哪些技能？"` → `project-kb-maintain`（清理生效）

4. gateway 日志：`✓ qqbot connected (profile: mcpack)`（2026-12-13 15:24:39）

## 现在的架构

```
QQ 群（你 + 余卓 + 机器人）
   ↕ 腾讯官方 QQ Bot API v2（AppID 1905222122）
Hermes gateway（一个进程，multiplex 服务两个 profile）
   ├─ default profile —— qqbot 已停用（私聊 bot 下线）
   └─ mcpack profile —— qqbot 已连接，承载群聊；人格/知识库/记忆全独立
```

## 下一步：把机器人拉进群

前提（官方规则）：**个人主体的机器人不能公开添加，只有创建者能加自己是群主/管理员的群。**

1. 手机 QQ 升到最新版
2. 进群 → 右上角设置 → **群机器人** → 右上角 **+** → 添加机器人（AppID 1905222122 对应的那个）
3. 群里发一条 **@它** 的消息测试

如果 @ 了不回：
- 看 `%LOCALAPPDATA%\hermes\logs\gateway.log` 有没有 `inbound message: platform=qqbot`
- 有 inbound 没回复 → 模型/工具报错，看 errors.log
- 没 inbound → 群没加上，或群场景权限没开

## 怎么改

| 要改什么 | 改哪里 |
|---|---|
| 说话风格/人设 | `profiles/mcpack/SOUL.md`（改完下次会话生效） |
| 项目事实/决策 | `E:\Hermes_Program_WorkSpace\mcpack-agent\knowledge\*.md` |
| 私聊也开放 | `hermes -p mcpack config set platforms.qqbot.extra.dm_policy open` |
| 换模型 | `hermes -p mcpack model` |
| 加白名单（收紧） | `platforms.qqbot.extra.group_allow_from: ["<群号>"]`，group_policy 改 allowlist |

## 已知限制（认下来，别指望）

- **必须 @ 它才有反应**，它不会自己冒泡（官方通道停发主动消息）
- 群聊被动回复窗口 5 分钟、单条最多回 5 次
- 挂在这台笔记本上，关机/休眠就掉线
- `QQ_ALLOW_ALL_USERS=true` 目前还开着（群里 @ 才触发，所以风险可控；但要收紧就设 group_allow_from）
- 原来那个私聊 bot 现在不可用了（dm_policy: closed）；要恢复就改回 open
