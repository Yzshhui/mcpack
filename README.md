# mcpack — 奇幻 boss × 搜打撤 整合包

Minecraft **1.21.1 NeoForge** 整合包：主世界是空岛仓库，缴费进入一次性维度，维度里只生成一个 boss 建筑 + 一艘撤离舱，限时搜刮、活着撤离，离开即销毁，下次进入是全新地形。

## 目录

```
mcpack-agent/          项目知识库（改任何设计/数值前先看这里）
├── knowledge/
│   ├── index.md       唯一入口：项目现在到哪一步、下一步做什么
│   ├── decisions.md   决策台账（D-xxx：日期 / 决定 / 理由 / 状态）
│   ├── facts.md       硬数据（版本、尺寸、掉落统计，带来源）
│   ├── open-questions.md 待验证 / 待定
│   ├── numeric-design.md 数值设计
│   ├── raid-pool-tuning.md 副本池调参
│   └── archives/      被推翻的决策
└── AGENTS.md          协作/维护协议

mcpack-dev/            源码与工具
├── dungeon-manager/   副本主 mod（一次性维度、撤离、条件、HUD、双人同局）
├── economy/           经济 mod mcpack_economy（余额、价目表、硬币、商店方块）
├── default-skyblock/  客户端小 mod（默认空岛世界 + 难度锁困难）
├── price-baseline/    价目表生成脚本（prices.json）
├── wda-content/       WDA 结构箱子/掉落扫描脚本与结果
├── skyblock-template-research/ 基地模板生成（base-5x5.nbt）
├── terrain-staging/   Tectonic 配置
└── tools/             杂项工具脚本
```

## 构建

三个 mod 都是无 Gradle 构建（`javac` + `jar`）：

```bash
bash mcpack-dev/dungeon-manager/build.sh
bash mcpack-dev/economy/build.sh
bash mcpack-dev/default-skyblock/build.sh
```

`build.sh` 里的 `JDK_BIN`、`NF`、`LIB` 是本机路径（PCL2 实例 + 本地 JDK），换机器要改成自己的路径；`libs/` 下的官方名 jar 不入库，需要自备 1.21.1 NeoForge 21.1.268 的 client/universal jar 与 vanilla 官方名 jar。

## 协作约定

- 改数值不用重编：副本表 `data/dungeonmanager/raid/pool.json`、价目表 `data/mcpack_economy/prices.json`、货单 `shop.json` 都可走数据包覆盖 + `/reload`（见 knowledge 里 D-066）。
- 设计讨论出结论 → 写进 `mcpack-agent/knowledge/decisions.md`；查到硬数据 → 写进 `facts.md`（必须带来源）。
- 写之前先读，别覆盖别人刚写的东西。
