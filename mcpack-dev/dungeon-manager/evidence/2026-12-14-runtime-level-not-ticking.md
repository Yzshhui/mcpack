# 副本维度不 tick 的根因（已修）

日期：2026-12-14 02:30~03:00

## 症状（用户实测）

- 副本里方块拆不掉（近处远处都不行，自己放的也不行）
- 动物完全不动
- 打动物只有第一下有反应（变红 + 叫），之后没反应
- 主世界一切正常

## 探针证据（修前）

```
dungeonmanager:raid_1 serverTick=1600 gameTime=57901 players=1 entities=197 entTick=true blkTick=true sample=entity.minecraft.wolf#6 tick=0
dungeonmanager:raid_1 serverTick=1700 gameTime=58001 players=1 entities=197 entTick=true blkTick=true sample=entity.minecraft.wolf#6 tick=0
dungeonmanager:raid_1 serverTick=1800 gameTime=58101 players=1 entities=197 entTick=true blkTick=true sample=entity.minecraft.wolf#6 tick=0
dungeonmanager:raid_1 serverTick=1900 gameTime=58201 players=1 entities=197 entTick=true blkTick=true sample=entity.minecraft.wolf#6 tick=0
```

`wolf#6 tick=0` 连续不变，而 serverTick 一直在涨 → 实体从未被 tick。
`entTick=true blkTick=true` 说明玩家区块票据正常，所以不是区块范围问题（也顺手排除了「手动补 chunkSource.move」这条思路）。

## 根因

`MinecraftServer.tickChildren` 遍历的是 `getWorldArray()` 返回的**缓存数组**，只有 `markWorldsDirty()`（NeoForge 的 `@Deprecated` 方法，体内 `worldArrayMarker++`）会让缓存失效。
dungeon-manager 直接往 `MinecraftServer.levels` 里 `put` 维度，没调 `markWorldsDirty()`，于是新维度从头到尾没被 tick 过一帧。

连带解释：无敌帧只在 tick 里递减，所以「只挨一下」；方块 tick / 实体 tick 全在一个被跳过的循环里。

## 修法

`MixinMinecraftServer` 里 `levels.put(...)` 和 `levels.remove(...)` 之后都调 `server.markWorldsDirty()`。
用户复测：「解决了」。

## 附带发现（性能，未处理）

强制生成新区块第一个 chunk 实测 **19.4 秒（无 Distant Horizons）/ 33.4 秒（有 DH）**，直接把服务器顶到 `Can't keep up! Running 21071ms or 421 ticks behind`。
方块放置不是瓶颈：600 个方块用 `Block.UPDATE_CLIENTS` 建完 < 1 秒。
