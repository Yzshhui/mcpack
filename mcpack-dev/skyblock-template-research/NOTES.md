# 怎么改模板空岛（研究结论，2026-12-13）

Skyblock Builder 21.1.39 的世界预设 `skyblockbuilder:skyblock` 只决定「用哪套维度 + 用哪个岛模板」，
基地长什么样完全由 **模板文件 + templates.json5** 决定。所以改基地 = 换/改模板，不用碰预设。

## 一句话结论

模板就是一个 vanilla 结构文件 `config/skyblockbuilder/templates/islands/<name>.nbt`，配一条
`templates.json5` 的 `templateList`；`templateList` 的**第一项就是默认模板**。
做基地有三条路，推荐先走 A（游戏里搭 + 结构保存器直接存进配置），要批量/版本化再走 C（脚本生成）。

## 实测过的（不是推测）

我手写了一个 16×16 的模板丢进 config，把 `templateList` 第一项改成它，进游戏新建世界：

- 日志：`Loaded template "mcpack_base" from "mcpack_base.nbt"` /
  `Created team Spawn ... at (0,64,0) with template mcpack_base`
- 玩家出生在 (2.5, 65.0, 4.5)，站在自己做的石英平台上（截图 `evidence/01-custom-template-ingame.png`）

→ 说明「模板文件 + config 条目」这套链路可用，8×8 以上尺寸也没问题。

## 机制细节（反编译 21.1.39 + 实测）

| 事项 | 结论 |
|---|---|
| 模板放哪 | `config/skyblockbuilder/templates/islands/`（spreads → `spreads/`，下界门 → `portals/`），`.nbt` 或 `.snbt` 都吃 |
| 怎么挂上 | `config/skyblockbuilder/templates.json5` 的 `templateList`：**第一项 = 默认模板**；`name` 是显示/命令用的名字，`file` 是文件名 |
| 尺寸限制 | 模板本身**没有 48 格限制**（那是结构方块的 GUI 限制）。保存走 `StructureTemplate` + 自己扫区域 |
| 岛的落点 | 队岛中心在 `(0, 64, 0)`，多队之间隔 `world.json5` 的 `islandDistance`（默认 8192） |
| 出生点 | 不在 nbt 里，在 config：模板条的 `spawns` 指向 `spawnPointReferences`（north/east/south/west 各一组坐标）。坐标是**模板内的站立方块位置**，方向决定初始朝向 |
| 出生点怎么定 | 在游戏里把 `skyblockbuilder:spawn_block`（「生成方块」）放在想出生的地方，结构保存器保存时把它记成出生点、并在模板里换成空气 |
| 保存时必须有生成方块 | 结构保存器界面里，选区里**至少有一个生成方块**才能存（`StructureSaverScreen` 校验），界面里可以直接领生成方块物品 |
| 玩家能改世界类型吗 | 能（默认「推荐」，点一下可以换成普通/超平坦/…）。想锁死就设 `allowPaletteSelection: false`，或者干脆把我们的默认化 mod 也去掉 |
| 装饰 | `surroundingBlocks`（岛边缘包一层方块，防悬空边）、`spreads`（岛周围散落小结构，比如浮岛、遗迹）、`mainSpawnIsland`（世界出生点单独用另一个模板） |

默认模板现状（`default.nbt`）：`size 8×10×8`、153 个方块、L 形草地平台 + 一棵橡树 + 一个箱子
（箱子在 (7,3,7)，朝北），出生点 `south [6,3,5]`。想看剖面：

```bash
python mcpack-dev/skyblock-template-research/template.py inspect "<实例>/config/skyblockbuilder/templates/islands/default.nbt"
```

## 三条路

### A. 结构保存器（游戏里做，推荐）

1. 创造模式建一个超平坦/虚空世界（用现在的 Skyblock 预设也行），把基地搭出来
2. 拿到**结构保存器**（`skyblockbuilder:structure_saver`，创造物品栏或 `/give`）
3. Shift + 右键点两个对角，框住整个基地
4. 在要出生的地方放**生成方块**（界面里能直接领），朝向 = 玩家初始朝向
5. 右键打开界面：填名字、勾「保存到配置」（`save_to_config`）→ 它会写 `islands/<name>.nbt` +
   自动往 `templates.json5` 的 `templateList` 和 `spawnPointReferences` 追加条目并重载配置
6. 想让它当默认：把 `templateList` 里这条挪到第一位（或者把 `default.nbt` 覆盖掉）

代价：人肉操作、基地改一次要重来一遍；好处是不用碰 nbt，出生点由游戏自己算。

### B. 结构方块导出（不推荐，除非已有结构文件）

结构方块导出 `.nbt` 丢进 `islands/`，手写 `templateList` 条目 + `spawnPointReferences`。
坑：结构方块 GUI 最大 48×48×48；出生点得自己数坐标；没有生成方块记录机制，坐标错了玩家会掉虚空。

### C. 脚本生成 nbt（我这次用的，适合由设计参数生成）

`mcpack-dev/skyblock-template-research/template.py`：`inspect` 看剖面、`demo` 生成样例、
`write_structure()` 是写 nbt 的库函数。Sample：`mcpack_base-sample.nbt`（16×16 安山岩 + 3×3 金块）。

- 格式：`{size:[x,y,z], palette:[{Name,Properties?}], blocks:[{pos:[x,y,z], state:int}], entities:[], DataVersion:int}`
- `DataVersion` 写 2730（旧值）也会被 DataFixer 修上来，实测 1.21.1 正常
- 出生点还是得写进 `templates.json5` 的 `spawnPointReferences`（nbt 里的 spawn_block 会被当普通方块）
- 适合的场景：基地由规则生成（按 boss 数量扩展仓库格、按配方摆工作台），或者要版本化 diff

## 发布怎么带

`config/skyblockbuilder/` 整个目录随整合包发（PCL/Prism 的 overrides 里放 `config/`）。
已存在的玩家 config 不会被覆盖，所以第一进游戏就带上默认模板的包要保证包里的 config 就是最终版。
模板只在**建世界时**用一次，老存档不受影响。

## 还没定的

- 基地要放什么（仓库区、工作台、传送面板、缴费点摆哪）—— 这是设计问题，先定内容再搭
- 基地尺寸：现在的默认岛 8×8 太小，仓库 + 传送面板起码要 32×32 以上（未定）
- 要不要关掉玩家切换世界类型的入口（`allowPaletteSelection` 只控调色板，真要锁死得另做）
