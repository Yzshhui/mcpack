# mcpack-agent — 项目知识库

这个目录是「搭子」这个智能体的项目知识库。它跑在 Hermes profile `mcpack` 上，接在 QQ 群里。

## 目录

```
mcpack-agent/
├── AGENTS.md            # 项目规则 + 知识库维护协议（agent 每次会话先读）
├── knowledge/
│   ├── index.md         # 唯一入口：现在项目到哪一步了
│   ├── facts.md         # 硬数据（有来源，不许改写）
│   ├── decisions.md     # 决策台账（做了什么决定、为什么、现在是否有效）
│   ├── open-questions.md# 待验证 / 待定
│   ├── numeric-design.md / raid-pool-tuning.md / wda-community-ratings.md
│   ├── drawn-magic-world-plan.md / cyberpunk-world-plan.md 等  # 各「界」副本策划书
│   └── archives/        # 被推翻的决策（不删除，移到这里）
└── README.md            # 本文件
```

## 规则

- 任何一条写进 `facts.md` 的数据，必须带来源（wiki / MC百科 / 官方 issue / 实测）。
- 任何一条 `decisions.md` 的记录，必须有日期和理由；被推翻时状态改 `superseded` 并移到 `archives/`。
- 不许删除历史。删除等于下次重犯。
