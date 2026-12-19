# 赛博义体实验室（cyber_lab）· 第一章

> 2026-12-20。用 Cybernetics（createcybernetics 0.5.3-HOTFIX，MIT，1.21.1 NeoForge）自带 jigsaw 结构 `createcybernetics:lab` 直接当副本。
> 状态：pool.json 已加条目并打进部署 jar；**未进游戏实测**。

## 0 一句话

地下义体实验室 —— 清掉跑出来的实验体（cyberzombie ×4 + cyberskeleton ×1）就可以从撤离舱走。30 分钟、单人可打。

## 1 结构：`createcybernetics:lab`（mod 自带，不要改它的文件）

- jigsaw：`start_pool = createcybernetics:lab/start`（起点 piece `lab/lab_entrance`，5×42×5 竖井梯子）、`size 8`、`start_height -40` + `project_start_to_heightmap WORLD_SURFACE_WG`（＝往地表下 40 格埋）、`terrain_adaptation none`
- biomes：`#createcybernetics:has_structure/lab`；structure_set 在 `data/createcybernetics/worldgen/structure_set/lab.json`
- 46 个 piece：入口 / 大厅 / 走廊(T/L/十字/楼梯井/梯井/竖井) / 办公室×3 / `lab_hospice` / `lab_alchemy` / `lab_wetware` / `lab_surgery_chamber` / `lab_cyberzombie1–5` / `lab_fbc_*`×9（Full-Body-Conversion 展示房，item_frame 挂义体）/ old_elevator
- 自带实体（拆 nbt 统计）：`createcybernetics:cyberzombie` ×9（cyberzombie1=2、2=2、3=1、4=1、5=3）、`createcybernetics:cyberskeleton` ×2（cyberzombie4=1、t_hall3=1）、item_frame ×255；**没有 spawner 方块**

## 2 副本配置（pool.json `cyber_lab`）

```json
{
  "id": "cyber_lab",
  "structure": "createcybernetics:lab",
  "durationTicks": 36000,
  "borderMargin": 40,
  "difficulty": 0,
  "entryTime": -1,
  "holdTime": -1,
  "kind": "overworld",
  "requirements": [
    {"kind": "KILL", "target": "createcybernetics:cyberzombie", "count": 4},
    {"kind": "KILL", "target": "createcybernetics:cyberskeleton", "count": 1}
  ],
  "story": "地下义体实验室还亮着灯——手术舱没停。死在这儿的人没被抬走，身上的义体还在替他们动。清掉它们，从撤离舱走。",
  "hidden": false
}
```

- `kind: overworld`（噪声地形）：lab 是 `start_height -40` 埋地下的；flat 超平坦（底 -64）会戳到世界底被截所以不用 flat。
- lang：`gui.dungeonmanager.raid.cyber_lab` = 「赛博义体实验室」/ “Cybernetics Lab”
- `worldRule` 先不挂（`world_rule_keys.json` 还没有 `cyberpunk` 这个 key）

## 2.5 mod 自带设定（cyberbestiary，2026-12-20 核）
- `createcybernetics:cyberzombie` = **Undead Cybernetic Human**（死后尸体；残留义体还在给肌肉/器官供能，只会本能扑人）；`cyberskeleton` = 烂到只剩骨架+义体框架的 cyberzombie，更轻更快、可能还有远程（Threat High）。所以它们是「尸体被残余义体带着走」，**不是义体成精**——故事文案别写成义体自己活。mod 里同族的还有 Smasher（重装改造的灾厄村民，Extreme）。
- lore 来源：lang 里 `item.createcybernetics.data_shard_infolog_cyberbestiary.text`（游戏内可读的数据碎片）。

## 3 第一章目标（为什么是这两条）

- 撤离条件之间是「与」关系（`RaidObjectives.missing` 全满足才放行），所以两條都要算数：
  - 杀 `createcybernetics:cyberzombie` ×4 —— lab 5 个 cyberzombie 房间 piece 里一共 9 只，按 jigsaw 随机拼，正常应该够
  - 杀 `createcybernetics:cyberskeleton` ×1 —— 只在 2 个 piece 里出现（cyberzombie4 / t_hall3），**随机拼接可能一间都不刷 → 卡关风险，实测后视情况降到 0 或换条件**
- 撤离：走 `RaidExtraction.start`（跑到撤离舱/读条）；`isCleared` 冻结沿用
- 难度：`difficulty 0`（和灾变并列的特殊档）；数值全是 Cybernetics 自带，未测

## 4 待测 / 待办

1. 进游戏 `/dungeon test cyber_lab` 看：副本维度里 lab 能不能正常生成（overworld kind 白名单 → StructureSet 过滤是否命中 createcybernetics 的 structure_set）、落点会不会在井里/埋墙里
2. 实际刷出来多少 cyberzombie / cyberskeleton（jigsaw 拼接随机）；不够就把数字调低
3. Cybernetics 怪的战斗数值（regeneration/护甲）、掉落是什么（它的 loot_table）
4. 奖励/钥匙（cyber_license）没接；`worldRule: cyberpunk` + `world_rule_keys.json` 待补
5. 难度档归位：`difficulty 0` 跟灾变一起排；想进难度 1 档就得改数字

## 5 2026-12-20 改动（D-170）

- 名字：cyberzombie =「义体残躯」、cyberskeleton =「残骸义体」（`resourcepacks/cybernetics-zh_cn.zip`，已开）
- `noVanillaMobs: true`（pool.json）：副本维度关原版自然刷怪（overworld 走 `disable_mob_generation`，flat 换 the_void 群系）
- 补刷：`RaidSupplement.spawnFor` 进本时在结构外接盒里补 KILL 的 mod 怪到 count+3（lab 的 jigsaw 权重拼不到那几间）
- `cyber_clinic` 也加了 `noVanillaMobs: true`
