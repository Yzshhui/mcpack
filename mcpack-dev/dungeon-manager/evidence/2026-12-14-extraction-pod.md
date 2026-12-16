# 撤离仓 + 10 秒读条实测

日期：2026-12-14 01:11~01:12（用户手动操作，我读日志）
启动参数：-Ddungeonmanager.raidSeconds=25
结论：进副本 → 舱内出生 → 控制台开 UI → 点撤离 → 200 tick 后回主世界（10.018 秒）；玩家手动挖舱壁被拦（BlockEvent.BreakEvent 生效）

```
[1412月2026 01:11:57.805] [Server thread/INFO] [dungeonmanager/]: [dungeonmanager] extraction pod built in dungeonmanager:raid_1 at y=-53 (spawn (0.5, -52.0, 2.5))
[1412月2026 01:12:12.181] [Server thread/INFO] [dungeonmanager/]: [dungeonmanager] TestPlayer started extraction from dungeonmanager:raid_1
[1412月2026 01:12:22.199] [Server thread/INFO] [dungeonmanager/]: [dungeonmanager] TestPlayer extracted from dungeonmanager:raid_1
[1412月2026 01:12:52.959] [Server thread/INFO] [dungeonmanager/]: [dungeonmanager] extraction pod built in dungeonmanager:raid_2 at y=-53 (spawn (0.5, -52.0, 2.5))
[1412月2026 01:14:19.287] [Server thread/INFO] [dungeonmanager/]: [dungeonmanager] raid timeout dungeonmanager:raid_2: killing 1 player(s)
```

已知缺陷（同批已修）：舱体建在 y=-53 —— 新维度里 heightmap 为空，getHeight 返回最小建造高度，build() 里先 getChunk(0,0) 强制生成再读高度。
已知缺口：不可破坏只拦了玩家手动挖掘（BreakEvent），爆炸、活塞、机械钻头/机械手、末影人搬方块都不走这条路径，需要专门测。
