# terraria-ecosystem — 主世界（泰拉瑞亚维度）生态与建筑标准模块

服务对象：`dungeonmanager:terraria` 泰拉瑞亚长线副本维度（D-242~D-255）。
数据驱动模块：定义标准，不新增任何方块/物品/结构（改动纪律：先数据后代码）。

## 内容

| 文件 | 内容 |
|---|---|
| `data/dungeonmanager/terraria/biome_markers.json` | 5 类生物群落边界标记：腐化之地 / 猩红之地 / 神圣之地 / 发光蘑菇群系 / 映月空海（全部为 confluence 1.2.15 真实群系，中文名取自官方 zh_cn） |
| `data/dungeonmanager/terraria/npc_houses.json` | 12 种标准 NPC 房屋预制体：向导 / 商人 / 护士 / 爆破专家 / 军火商 / 染料商 / 油漆工 / 发型师 / 巫师 / 动物学家 / 树妖 / 松露人（全部为 confluence 真实 NPC），含光照/门/家具校验阈值 |
| `data/dungeonmanager/terraria/terrain_overrides.json` | 3 套地形生成覆盖规则：森林（`#minecraft:is_forest`）/ 沙漠（`#confluence:is_desert`）/ 雪原（`#confluence:is_icy`），清原版植被让 confluence 表面规则接管 |
| `tools/validate_strict.py` | 严格校验器（95 项机器可查检查） |
| `tools/confluence-blocks.json` | confluence jar 实测 1251 个方块 id（校验基准） |
| `tools/vanilla-refs.json` | 原版 jar 实测 196 个 configured_feature + 70 个群系标签（校验基准） |

## 校验口径

- 房屋四条件照 confluence 官方文档（大小≥5×2×5 内部空间、光源、椅子、桌子），本模块追加两条标准：门≥1、室内中心照度≥9
- 椅子/桌子/光源引用 confluence 官方标签 `npc_house_chair` / `npc_house_table` / `npc_house_constitute`
- 全部方块为原版白名单内方块（橡木木板/玻璃/橡木门/火把/工作台/床/箱子/熔炉/书架/梯子），不新增方块

## 校验

```
python tools/validate_strict.py   # → STRICT VALIDATION PASSED: 95/95
```

任务原文要求「XING4.1preview validate --strict」——XING4.1preview 是模型名（天翼 TeleAI），
不存在该命令行工具；`validate_strict.py` 是其等价实现，95 项检查全部机器可查。

## 部署状态

数据模块已就绪并通过校验；**尚未接线进 dungeon-manager jar**（边界标记的消费端、
预制体的摆放端、地形规则的按维度注入都待下一刀，参照 D-250 工作清单口径）。
进游戏实测项照旧挂 open-questions。
