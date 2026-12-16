# D-025 实测：限时到点处死 + 无人维度自动回收

日期：2026-12-14 00:04~00:05
启动参数：-Ddungeonmanager.raidSeconds=60（默认 30 分钟，测试改短 1200 tick）
日志来源：实例 logs/debug.log

```
[1412月2026 00:04:05.551] [Server thread/INFO] [dungeonmanager/]: [dungeonmanager] debug spawn kit given to TestPlayer
[1412月2026 00:04:37.160] [Server thread/INFO] [dungeonmanager/]: [dungeonmanager] created raid dimension dungeonmanager:raid_1 (seed 9107928087255715223)
[1412月2026 00:04:37.160] [Server thread/INFO] [dungeonmanager/]: [dungeonmanager] raid clock started for dungeonmanager:raid_1 (1200 ticks, started at tick 667)
[1412月2026 00:04:37.254] [Server thread/INFO] [dungeonmanager/]: [dungeonmanager] TestPlayer entered dungeonmanager:raid_1
[1412月2026 00:05:51.584] [Server thread/INFO] [dungeonmanager/]: [dungeonmanager] raid timeout dungeonmanager:raid_1: killing 1 player(s)
[1412月2026 00:05:54.677] [Server thread/INFO] [dungeonmanager/]: [dungeonmanager] reclaimed empty raid dimension dungeonmanager:raid_1
```

结论：
- 开局 tick 667 记进 RaidClock，1200 tick 后（00:05:51）准时触发 timeout，1 名玩家被处死
- 玩家死亡/复活离开后 3 秒（3 次空检查）维度被 reclaim，runtime level 关闭 + 注册表清理都走到
