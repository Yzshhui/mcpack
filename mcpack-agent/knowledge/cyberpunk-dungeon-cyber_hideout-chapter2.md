# 潜客藏身处（cyber_hideout）· 第二章

> 2026-12-20 初版（借用 mod 的 netrunner_hideout_underground）→ 同日改成**自制结构**。
> 状态：NBT / worldgen / pool / lang 已打进部署 jar；**未进游戏实测**。

## 0 一句话

废弃机房改的潜客窝：33×14×33，平地上起的一栋灰混凝土盒子楼，里面三间（工作区 / 储藏区 / 服务器机房）。
撤离条件：杀 义体残躯 ×6 + 残骸义体 ×2 + 带 3 张 `createcybernetics:quickhack_shard` 撤离。
故事：「废弃机房里的服务器还在转，机柜的灯一闪一闪。潜客跑路前只留了一句话：数据可以拿，先问问看门的东西——它们听的不是潜客，是中枢。」

## 1 结构：`dungeonmanager:cyber_hideout`（自制）

- 构建脚本：`scratch/build_hideout.py`（nbtlib），产物 `mcpack-dev/cyber-hideout-staging/cyber_hideout.nbt` → `dungeon-manager/src/main/resources/data/dungeonmanager/structure/cyber_hideout.nbt`
- 尺寸 33×14×33，DataVersion 3955；local y0 = 世界 −63（FLAT 世界：y2 = 草皮 −61 作地板层，y3..8 室内 6 高，y9 天花，y10 女儿墙，y11.. 屋顶铁块 + 避雷针）
- 布局：x=16 隔墙分东西两翼（门洞 z=8..9 / z=24..25，3 高）；西翼 z=16 再隔一道墙（门洞 x=7..8）→ 西北 工作区（z1..15）、西南 储藏区（z17..31）；东翼（x17..31）整间 服务器机房
- 入口：西墙 x=0、z=7..8、y3..5 的 2×3 门洞（青色门框）；地板 y2 十字青色条（z=16 全宽、x=16 全深）
- 墙：灰混凝土 + y5 黑混凝土带 + y8 浅灰带；y6 四面每 8 格嵌海晶灯；天花 y9 每 8×8 嵌海晶灯
- 机房：6 列服务器塔（x=19,21,23,25,27,29，z 3..13 与 19..29，z%4==0 留过道），每列 y3+y4 两层 `server_tower`；北墙一排电脑桌（`titanium_clad_copper` 桌 + `computer`，带 ComputerCode）
- 箱子/容器（全部带 mod 战利品表）：
  - `chests/data_center/netrunning_gear`：东机房 (30,3,5)、(30,3,27)，工作区 (14,3,14) — 3 个
  - `chests/data_center/pc_tower`：`computer_tower` (29,3,12)、(29,3,21)，储藏区箱子 (14,3,30) — 3 个
  - `chests/data_cache`：`data_cache` (28,3,6)、(28,3,18)、(28,3,29) — 3 个
  - `chests/lab/common`：工作区木桶 (13,3,14)、储藏区箱子 (2,3,30)
  - 其余木桶/书架/海晶灯落地灯为摆设
- 预置实体 5 只：cyberzombie ×4（20,20 / 24,8 / 9,6 / 20,5），cyberskeleton ×1（27,24）；另有 `RaidSupplement` 进本补刷到 6+3 / 2+3 只
- 注意：`server_tower_part` 是带 `part_index` 0–11 的多段方块，结构里别单放（用了 `server_tower` 代替）；`titanium_clad_copper` 有 `facing` 属性；`computer_tower` 要 `facing`+`stored_shards`；`computer` 要 `connected`/`facing`/`powered`

## 2 配置（pool.json `cyber_hideout`）

```json
{
  "id": "cyber_hideout",
  "structure": "dungeonmanager:cyber_hideout",
  "durationTicks": 36000,
  "borderMargin": 40,
  "difficulty": 0,
  "kind": "flat",
  "requirements": [
    {"kind": "KILL", "target": "createcybernetics:cyberzombie", "count": 6},
    {"kind": "KILL", "target": "createcybernetics:cyberskeleton", "count": 2},
    {"kind": "CARRY", "target": "createcybernetics:quickhack_shard", "count": 3}
  ],
  "story": "废弃机房里的服务器还在转……",
  "noVanillaMobs": true,
  "hidden": false
}
```

- worldgen：`worldgen/structure/cyber_hideout.json`（jigsaw，biomes `[plains, the_void]`，start_pool `dungeonmanager:cyber_hideout`，size 1，start_height −3 + project_start_to_heightmap WORLD_SURFACE_WG）、`template_pool/cyber_hideout.json`、`structure_set/cyber_hideout.json`（spacing 16 / separation 8 / salt 5271903）
- **biomes 里必须带 `minecraft:the_void`**：FLAT 副本维度在 `noVanillaMobs` 时用 the_void 群系（D-170），StructureSet 只会登记「群系与可能群系有交集」的结构 → 不带就 locate 不到。`cyber_clinic.json` 也一起补了 the_void
- lang：`gui.dungeonmanager.raid.cyber_hideout` =「潜客藏身处」/“Netrunner Hideout”

## 3 待验

1. `/dungeon test cyber_hideout`：flat 世界 the_void 群系下结构能不能生成、locate 到、落点是不是在楼里
2. 门洞/走道能走通（西入口 → 工作区 → x=16 门洞 → 机房；工作区 → z=16 门洞 → 储藏区）
3. 箱子战利品表能不能开（mod 的表挂在 mod 方块/原版箱子上）、quickhack shard 够不够 3 张
4. 补刷的怪位置（外接盒 33×14×33 够塞）
5. the_void 群系的天空/雾颜色跟原来 plains 不同（flat 副本全部会变），看接不接受

## 4 2026-12-20 修

- D-177：`RaidPod.findBaseY` clamp 从 `minBuild+FOUNDATION+8`（-53，舱浮空 7 格）改成 `minBuild+FOUNDATION`（-61）→ 舱落在地表 -60
- D-178：NBT 里把室内空格显式写成 `minecraft:air`（blocks 5794→11025）——不然草方块/地形会顶进房间
