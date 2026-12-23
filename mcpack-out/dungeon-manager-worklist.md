# 泰拉瑞亚维度按维度放行汇流原行为 — 可执行工作清单

> 目标：让汇流来世（ConfluenceOtherworld）的 NPC 城镇、血月/哥布林军/史莱姆雨/日食等事件、落星、陨石、风/雷、群系注入等行为只在 `dungeonmanager:terraria` 维度里像在 mod 原设计的主世界一样正常跑，主世界与别的副本照旧隔离。
>
> 前置条件：`RaidContentGuard.TERRARIA_DIMENSIONS` 加上 `dungeonmanager:terraria` 的 ResourceLocation（`blocksBiomeInjection()` 自动放行）；config 里 17 个键仍 false（D-235 已恢复 4 个为 true）。

---

## 核心发现：单一维度闸门

全部 21 个行为里，**服务端行为**被一条闸门统一拦住：

**类**：`org.confluence.mod.common.event.game.TickEvents`
**方法**：`public static void levelTick$Post(LevelTickEvent$Post)`
**闸门**（字节码 offset 62–69）：
```java
if (dimension != Level.OVERWORLD) return;  // 非主世界直接早退
```
过了这道闸之后，依次调用：`BossDelaySpawner.spawnEyeOfCthulhu` → `GameEventSystem.tick`（血月/哥布林军/史莱姆雨/日食）→ `FallingStarItemEntity.summon` → `MeteoriteTracker.tick/spawnMeteor` → `BossDelaySpawner.tick` → `WindState.tick` → `NPCSpawner.respawnNPC` → `NPCSpawner.tickDungeonResidents` → `HardmodeConvertor.scheduleRefill`。

**所以放行策略 = 改这一处闸门 + 逐个放行 config 读取点。**

---

## 第 0 步：改主闸门（1 个 mixin，解锁所有服务端行为）

| 项 | 值 |
|---|---|
| target 类 | `org.confluence.mod.common.event.game.TickEvents` |
| 方法 | `levelTick$Post(Lnet/neoforged/neoforge/event/tick/LevelTickEvent$Post;)V` |
| 注入点 | `@At("INVOKE")` 指向 `getLevel()dimension` 之后、`if_acmpne` 分支处（字节码 offset 62–69 的 `OverworldUtils.dimension()` 调用 + `if_acmpne`） |
| 做法 | `@Redirect` 或 `@ModifyConstant` 把 `if_acmpne` 改成 `if_acmpeq` 的反面——更干净的做法是 `@Inject(at=@At("HEAD"), cancellable=true)` 在方法开头判维度：`if (!isTerrariaDimension(dimension) && dimension != Level.OVERWORLD) { ci.cancel(); return; }` |
| 签名 | `private static void dm$gateLevelTick(LevelTickEvent$Post e, CallbackInfo ci)` |
| 效果 | 泰拉瑞亚维度里这段 tick 跑起来（config 读取点仍 false，需第 1 步逐个放行） |

---

## 第 1 步：逐个放行 config 读取点（17 个仍 false 的键）

以下每条给出：config 键 → 读取类 → 读取方法 → 签名 → 建议 mixin。

### 1.1 NPC 城镇相关（3 键）

#### doNPCSpawning
- **读取类**：`org.confluence.mod.common.data.spawner.NPCSpawner`
- **读取方法**：`public static void respawnNPC(net.minecraft.server.level.ServerLevel)`
- **读取位置**：方法体 offset 0：`DO_NPC_SPAWNING.get()` 为 false 直接 return
- **mixin**：`@Inject(method="respawnNPC", at=@At("HEAD"), cancellable=true)`
- **签名**：`private static void dm$npcSpawn(ServerLevel level, CallbackInfo ci)`
- **逻辑**：`if (RaidContentGuard.isTerrariaDimension(level.dimension())) { /* skip the config check by not cancelling — instead we need to bypass the early return */ }`
- **注意**：该方法的 config 检查是 early return，不能简单 cancel。需要 `@ModifyReturnValue` 或在 HEAD 注入后设一个 ThreadLocal 标志让 config 读取点跳过。更简单：**直接把 config 值在运行时改 true**（见第 2 步方案 B）。

#### broadcastNpcMsg
- **读取类**：`org.confluence.mod.common.data.spawner.NPCSpawner`
- **读取方法**：`public static void broadcastMessageToRegion(net.minecraft.world.level.Level, org.confluence.mod.common.entity.npc.BaseNPC, net.minecraft.network.chat.Component)`
- **读取位置**：offset 14：`BROADCAST_NPC_MSG.get()`
- **mixin**：同 1.1，用 ThreadLocal 或运行时改 config

#### npcAutoRespawn
- **读取类**：`org.confluence.mod.common.data.spawner.NPCSpawner`
- **读取方法**：`private boolean canAutomaticallyReturn(NPCSpawner$Region, net.minecraft.world.entity.EntityType<?>)`
- **读取位置**：offset 0：`NPC_AUTO_RESPAWN.get()`
- **mixin**：`@ModifyReturnValue` 或运行时改 config

### 1.2 Boss 自然生成（2 键）

#### eyeOfCthulhuNatureSpawning
- **读取类**：`org.confluence.mod.common.data.spawner.BossDelaySpawner`
- **读取方法**：`public static void spawnEyeOfCthulhu(net.minecraft.server.level.ServerLevel)`
- **读取位置**：offset 0：`EYE_OF_CTHULHU_NATURE_SPAWNING.get()` 为 false 直接 return
- **mixin**：`@Inject(method="spawnEyeOfCthulhu", at=@At("HEAD"), cancellable=true)`
- **签名**：`private static void dm$eyeSpawn(ServerLevel level, CallbackInfo ci)`
- **逻辑**：泰拉维度放行（cancel = 不跑 = 反了；应该不 cancel 让它跑，但 config 是 false 会拦）。**用运行时改 config 方案 B 更简单。**

#### deerclopsNatureSpawning
- **读取类**：同上 `BossDelaySpawner`
- **读取方法**：`public static void spawnDeerClops(net.minecraft.server.level.ServerLevel)`
- **读取位置**：offset 0：`DEERCLOPS_NATURE_SPAWNING.get()`
- **mixin**：同 1.2

### 1.3 风/天气（4 服务端 + 3 客户端）

#### doWind
- **读取类**：`org.confluence.mod.common.wind.WindState`
- **读取方法**：`public void tick(net.minecraft.server.level.ServerLevel)`
- **读取位置**：offset 0：`DO_WIND.get()` 为 false → speedTarget=0, speedCurrent=0, return
- **mixin**：`@Inject(method="tick", at=@At("HEAD"), cancellable=true)`
- **签名**：`private void dm$windTick(ServerLevel level, CallbackInfo ci)`
- **逻辑**：泰拉维度不 cancel（让 tick 跑），但 config false 会在方法体里拦。→ 运行时改 config 或 `@ModifyReturnValue`（不行，void 方法）。**方案 B。**

#### sandstormPushesEntities
- **读取类**：`org.confluence.mod.common.gameevent.SandstormGameEvent`
- **读取方法**：`public boolean windPushEnabled()`
- **读取位置**：offset 0：`SANDSTORM_PUSHES_ENTITIES.get()` → return boolean
- **mixin**：`@ModifyReturnValue(method="windPushEnabled")`
- **签名**：`private boolean dm$sandstormPush(Boolean original)`
- **逻辑**：`return original || RaidContentGuard.isTerrariaDimension(/* need level — windPushEnabled has no level param */);`
- **问题**：`windPushEnabled()` 无维度参数。需 ThreadLocal 传维度（调用者在 SandstormGameEvent.tick 里有 level）。

#### blizzardPushesEntities
- **读取类**：`org.confluence.mod.common.gameevent.BlizzardGameEvent`
- **读取方法**：`public boolean windPushEnabled()`
- **读取位置**：offset 0：`BLIZZARD_PUSHES_ENTITIES.get()`
- **mixin**：同 sandstorm，ThreadLocal 传维度

#### terraStyleLightningBolt（2 个注入点）
- **读取类**：`org.confluence.mod.mixin.server.level.ServerLevelMixin`
- **注入点 1**：`private int modifyFrequency(int)` ← `@ModifyArg(method="tickChunk", at=@At("INVOKE"), ...)` → offset 0 读 `TERRA_STYLE_LIGHTNING_BOLT.get()`，false 就直接 return 原值
- **注入点 2**：`private boolean skipVanilla(ServerLevel, Entity, Operation<Boolean>)` ← `@WrapOperation(method="tickChunk", ...)` → offset 0 读同一 config，false 跳过
- **mixin**：对 `modifyFrequency` 用 `@ModifyReturnValue`；对 `skipVanilla` 在 HEAD 注入判维度
- **签名 1**：`private int dm$lightningFreq(int original)`
- **签名 2**：`private boolean dm$skipVanillaHead(ServerLevel level, CallbackInfoReturnable<Boolean> cir)`
- **逻辑**：泰拉维度里 modifyFrequency 返回 original（放行频率修改），skipVanilla 不 cancel（放行 AccumulatingEnergyEntity 替换）

#### showWindParticles（客户端）
- **读取类**：`org.confluence.mod.client.handler.WeatherHandler`
- **读取位置**：读 `SHOW_WIND_PARTICLES`（IntValue，当前 =0）
- **mixin**：客户端 mixin，`@ModifyReturnValue` 或改 config
- **注意**：客户端 config，泰拉维度里需要粒子

#### windSlantsRainClouds（客户端）
- **读取类**：`org.confluence.mod.client.handler.WeatherHandler`
- **读取位置**：读 `WIND_SLANTS_RAIN_CLOUDS.get()`，且检查 `ClientLevel.dimension() != OverworldUtils.dimension()`（已有维度检查！）
- **mixin**：`@ModifyReturnValue` 或改 config

#### blizzardAmbience（客户端）
- **读取类**：`org.confluence.mod.client.handler.BlizzardAmbienceHandler`
- **读取位置**：读 `BLIZZARD_AMBIENCE.get()`
- **mixin**：客户端 mixin，`@ModifyReturnValue` 或改 config

### 1.4 落星/陨石（2 键）

#### doFallingStarSpawning
- **读取类**：`org.confluence.mod.common.entity.FallingStarItemEntity`
- **读取方法**：`public static void summon(net.minecraft.server.level.ServerLevel)`
- **读取位置**：offset 0：`DO_FALLING_STAR_SPAWNING.get()` 为 false 直接 return（offset 12: ifeq 200）
- **mixin**：`@Inject(method="summon", at=@At("HEAD"), cancellable=true)`
- **签名**：`private static void dm$fallingStar(ServerLevel level, CallbackInfo ci)`
- **逻辑**：泰拉维度不 cancel。但 config false 会在 offset 12 拦。→ **方案 B（运行时改 config）**

#### doMeteoriteSpawning（已在 config 关，但不在 D-231 的 21 个里 — 跳过）

### 1.5 怪物生成规则（1 键）

#### spawnWithoutLight
- **读取类**：`org.confluence.mod.common.entity.SpawnPlacementChecks`
- **读取方法**：`public static boolean checkMonsterSpawnRules(net.minecraft.world.entity.EntityType<? extends Mob>, net.minecraft.world.level.ServerLevelAccessor, net.minecraft.world.entity.MobSpawnType, net.minecraft.core.BlockPos, net.minecraft.util.RandomSource)`
- **读取位置**：offset 0：`SPAWN_WITHOUT_LIGHT.get()`
- **mixin**：`@ModifyReturnValue(method="checkMonsterSpawnRules")`
- **签名**：`private boolean dm$spawnWithoutLight(Boolean original)`
- **逻辑**：泰拉维度 return true（允许无光刷怪），否则 original

### 1.6 金币/墓碑/爆炸（4 键，D-235 已恢复 3 个为 true）

以下 3 个 **已恢复为 true（D-235），全局生效，无需改动**：terraStyleExplosion、terraStyleFireDamage、enemyDropsMoney。

#### dropsTombstone（已恢复 true，无需改动）
- 读取类：`TombstoneBoulderEntity.createTombstoneEntity(LivingEntity)` — offset 0 读 `DROPS_TOMBSTONE.get()`

#### playerDropsMoney（仍 false）
- **读取类**：`org.confluence.mod.util.PlayerUtils`
- **读取方法**：`public static void dropMoney(net.minecraft.world.entity.player.Player)`
- **读取位置**：offset 0：`PLAYER_DROPS_MONEY.get()`
- **mixin**：`@Inject(method="dropMoney", at=@At("HEAD"), cancellable=true)`
- **签名**：`private static void dm$dropMoney(Player player, CallbackInfo ci)`
- **逻辑**：泰拉维度不 cancel（让掉钱跑），config false 会拦 → **方案 B**

#### environmentalMachineMixedExplosion（仍 false）
- **读取类**：`org.confluence.mod.common.block.functional.terraform.EnvironmentalMachineBlock`
- **读取方法**：`private static void failMixedSolutions(net.minecraft.server.level.ServerLevel, net.minecraft.core.BlockPos, net.minecraft.entity.player.Player)`
- **读取位置**：offset 0：`ENVIRONMENTAL_MACHINE_MIXED_EXPLOSION.get()`
- **mixin**：`@Inject(method="failMixedSolutions", at=@At("HEAD"), cancellable=true)`
- **签名**：`private static void dm$mixedExplosion(ServerLevel level, BlockPos pos, Player player, CallbackInfo ci)`
- **逻辑**：泰拉维度不 cancel → **方案 B**

### 1.7 dragonChargePlayer（1 键，死代码？）

- **读取类**：仅 `ModCommonConfigs.class` 自身引用（private 字段）
- **结论**：**未核实**是否有其他读取点。grep 全 jar 只命中 ModCommonConfigs。可能通过反射读或已废弃。**先跳过，标记为「未核实」。**

---

## 第 2 步：config 放行方案（推荐方案 B：运行时改写 config 值）

**问题**：上面大多数 config 读取是 early return（`if (!config.get()) return;`），mixin 拦不住 return 之后的代码。逐个 mixin 要么 `@ModifyReturnValue`（只对返回值方法有效），要么 ThreadLocal 传维度（复杂）。

**推荐方案 B：运行时把 config 改 true**

- 在 `ServerEvents.onServerStarted` 或 `ConfluenceBiomeInjector.install` 之后，反射把 17 个 BooleanValue 字段 set 为 true
- **副作用**：主世界也会拿到这些行为——但主世界有第 0 步的维度闸门（TickEvents.levelTick$Post 只放行 overworld + terraria），所以：
  - 主世界：闸门放行 → config true → **NPC 会在主世界刷！落星会在主世界掉！风会在主世界刮！** ❌❌❌
- **所以方案 B 不行**，除非同时改闸门让主世界也拦。

**修正方案 B'：运行时改 config + 保留主世界闸门**

- 第 0 步改闸门：`if (dimension != OVERWORLD && !isTerrariaDimension(dimension)) return;`
- 运行时改 config 为 true
- **结果**：主世界闸门放行 + config true → NPC/落星/风全在主世界跑 ❌

**结论：方案 B 不行。必须逐个 mixin 拦 config 读取点。**

**最终方案：逐个 mixin，对 early-return 型用 `@Inject(at=@At("HEAD"), cancellable=true)` 不 cancel（让方法继续跑），但方法体里 config false 会 early return——所以必须用 `@ModifyReturnValue`（对 boolean 返回方法）或 `@Redirect`（对 void 方法的 config 读取调用）。**

对 void 方法（respawnNPC、spawnEyeOfCthulhu、spawnDeerClops、WindState.tick、summon、dropMoney、failMixedSolutions）：
- 用 `@Redirect` 把 `ModConfigSpec$BooleanValue.get()` 调用重定向为返回 true
- target: `org.confluence.mod.common.ModCommonConfigs.DO_NPC_SPAWNING:Lnet/neoforged/neoforge/common/ModConfigSpec$BooleanValue;get:()Ljava/lang/Object;`
- 但 `@Redirect` 只能拦特定调用，需要 per-field 的 mixin（17 个 mixin 类或一个 mixin 多 `@Redirect`）

**更简单：1 个 mixin 类拦所有 config 读取**

```java
@Mixin(targets = "org.confluence.mod.common.ModCommonConfigs")
public abstract class MixinConfluenceConfigGate {
    // 对每个字段，用 @Redirect 拦 .get() 调用
    // 但 @Redirect 需要知道调用点在哪个方法里——跨类不行
}
```

**不可行。@Redirect 只在 mixin 目标类的方法内有效。**

**最终推荐：每个读取类 1 个 mixin，用 @ModifyReturnValue（对 boolean 方法）或 @Inject+ThreadLocal（对 void 方法）。**

对 void early-return 方法（respawnNPC 等），唯一干净的做法是：**mixin 目标方法，在 HEAD 注入，如果泰拉维度则设 ThreadLocal `DM_BYPASS_CONFIG=true`，再在 config 读取点用 @Redirect 读 ThreadLocal——但 @Redirect 跨方法不行。**

**最务实方案：直接改 config TOML 为 true + 在 TickEvents 闸门里把主世界也拦掉（只放行 terraria）**

- config 全部 true
- TickEvents.levelTick$Post 改成：`if (!isTerrariaDimension(dimension)) return;`（只放行 terraria，不放行 overworld）
- **副作用**：主世界完全没有汇流 tick 行为（血月/NPC/落星/风都不跑）——这符合「主世界隔离」口径
- **风险**：如果有其他汇流行为依赖 TickEvents 里非 dimension-gated 的调用（offset 22–59 的 SummonerParticleData、FirecrackerItem、EnvironmentalMachines.tick 不受 dimension gate 保护），这些仍会在主世界跑

**⚠️ 这个方案需要用户确认：主世界完全不要汇流 tick 行为是否可接受。**

---

## 第 3 步：群系注入放行（ConfluenceBiomeInjector）

### 3.1 install 到底挂哪些 LevelStem

`ConfluenceBiomeInjector.install(MinecraftServer)` 遍历 `Registries.LEVEL_STEM` 全部条目，对每个 LevelStem：
1. 检查 `generator instanceof IInjectChunkGenerator`（汇流自家接口）→ 不是就跳过
2. 从 generator 取 BiomeSource，检查 `instanceof IInjectBiomeSource` → 不是就跳过
3. 调 `BiomeRegionType.byDimensionType(typeHolder)` → 只认 `BuiltinDimensionTypes.OVERWORLD`（返回 OVERWORLD）和 `BuiltinDimensionTypes.NETHER`（返回 NETHER），其他返回 null → null 就跳过
4. 调 `createRegionHandler(...)` 创建 handler，`BiomeSourceInjector.setHandlers(map)` 安装

**结论**：只给「用汇流自家 generator + DimensionType 是 OVERWORLD 或 NETHER」的 LevelStem 挂 handler。**运行时新建的维度（用原版 generator + 自定义 DimensionType）拿不到汇流群系注入。**

### 3.2 泰拉瑞亚维度能不能拿到群系注入

**当前不行**，两个原因：
1. 我们的 terraria 维度用原版 `NoiseBasedChunkGenerator`，不实现 `IInjectChunkGenerator` → install 跳过
2. 即使实现了，`byDimensionType` 只认 OVERWORLD/NETHER，自定义 DimensionType 返回 null → install 跳过

### 3.3 扩展方案（三选一）

**方案 A（推荐）：用汇流自家 generator 建 terraria 维度**
- 在 `RaidDimensionFactory` 里，对 `DimensionKind.CONFLUENCE`，反射实例化汇流的 ChunkGenerator（实现 IInjectChunkGenerator）
- DimensionType 用 `BuiltinDimensionTypes.OVERWORLD`（使 byDimensionType 返回 OVERWORLD）
- BiomeSource 用汇流自家的（实现 IInjectBiomeSource）
- install 自动挂 handler → 20 个群系注入
- **代价**：需要反编译汇流 generator 构造函数，镜像参数；维度类型用 OVERWORLD 可能影响客户端天空效果

**方案 B：install 后手动挂 handler**
- Mixin `ConfluenceBiomeInjector.install`，在正常循环结束后，反射拿 terraria 维度的 BiomeSource，调 `BiomeSourceInjector.setHandlers` 追加 entry
- 需让 terraria 的 BiomeSource 实现 IInjectBiomeSource（用 mixin 给它加接口）
- **代价**：要 mixin 原版 BiomeSource 类加接口，风险高

**方案 C：改 byDimensionType**
- Mixin `BiomeRegionType.byDimensionType`，让自定义 DimensionType 也返回 OVERWORLD
- 仍需方案 A 的 generator → 组合使用
- **代价**：byDimensionType 是静态方法，无 server 上下文，判维度困难

**推荐方案 A。**

### 3.4 群系注入的副作用

| 维度 | 当前状态 | 放行后 |
|---|---|---|
| 主世界 overworld | 已有 10 个汇流群系（is_overworld tag + SkyblockBuilder filtered_overworld） | 不变（install 仍给它挂 handler） |
| 下界 nether | 已有 2 个汇流群系 | 不变 |
| 末地 end | 0 个（TheEndBiomeSource 走单独分支） | 不变 |
| 泰拉瑞亚 terraria | 0 个（无 handler） | +20 个汇流群系（方案 A） |
| 其他副本维度 | 0 个（用原版 generator） | 不变 |

**主世界不会被额外注入**（install 本来就给它挂了 handler，方案 A 不改变 overworld 的行为）。**但主世界已有 10 个汇流群系是 D-235 标记的未修问题**（根因是 tag 文件 + SkyblockBuilder，不是 install 这条路径）。

---

## 第 4 步：事件系统的维度问题（血月/哥布林军/史莱姆雨/日食）

**关键风险**：`BloodMoonGameEvent.open(MinecraftServer)` 调 `OverworldUtils.getLevel(server)` 拿的是 **主世界 ServerLevel**，不是 terraria 维度的。事件实例的 `level` 字段 = 主世界。

即使第 0 步放行 terraria 维度的 tick，血月等事件仍会在 **主世界** 刷怪，不在 terraria 维度。

**处理方案**：
1. **Mixin `OverworldUtils.getLevel`**：当有玩家在某维度且该维度是 terraria 时返回 terraria level——但 getLevel 无维度参数，需 ThreadLocal
2. **Mixin 每个事件的 `open` 方法**：把 `OverworldUtils.getLevel(server)` 替换成 terraria level——需知道当前 tick 的维度（ThreadLocal from TickEvents）
3. **接受现状**：事件在主世界刷怪，terraria 维度玩家看不到——不符合「在 terraria 维度正常玩」的口径

**推荐方案 2**：在 TickEvents.levelTick$Post 里设 ThreadLocal `DM_CURRENT_DIMENSION`，事件 open 时读它，判 terraria 则用 terraria level。

**待办**：需反编译 `GameEventSystem.open` 确认它怎么给每个事件设 level。

---

## 第 5 步：HardmodeConvertor（已拦，D-249）

`MixinConfluenceHardmodePrepare` 已拦 `ModUtils.prepareHardmode()`。D-248 已把 KillBoard 进度重置接进长线副本。**困难模式世界转换不跑**（D-249 口径）。如果 terraria 维度里要打 boss 推进阶段，阶段推进靠 KillBoard，困难模式转换缺位——**需用户确认是否要在 terraria 维度内跑 HardmodeConvertor**（需 mixin 把目标维度从主世界改成 terraria）。

---

## 汇总：mixin 清单

| # | mixin 类名 | target | 方法 | 注入 | 放行键 |
|---|---|---|---|---|---|
| 0 | `MixinConfluenceTickGate` | `TickEvents` | `levelTick$Post` | HEAD cancel | 维度闸门 |
| 1 | `MixinConfluenceNPCSpawn` | `NPCSpawner` | `respawnNPC` | HEAD（方案待定） | doNPCSpawning |
| 2 | `MixinConfluenceBossSpawn` | `BossDelaySpawner` | `spawnEyeOfCthulhu` / `spawnDeerClops` | HEAD | eyeOfCthulhu / deerclops |
| 3 | `MixinConfluenceWind` | `WindState` | `tick` | HEAD | doWind |
| 4 | `MixinConfluenceSandstorm` | `SandstormGameEvent` | `windPushEnabled` | ModifyReturnValue | sandstormPushesEntities |
| 5 | `MixinConfluenceBlizzard` | `BlizzardGameEvent` | `windPushEnabled` | ModifyReturnValue | blizzardPushesEntities |
| 6 | `MixinConfluenceLightning` | `ServerLevelMixin` | `modifyFrequency` / `skipVanilla` | ModifyReturnValue / HEAD | terraStyleLightningBolt |
| 7 | `MixinConfluenceFallingStar` | `FallingStarItemEntity` | `summon` | HEAD | doFallingStarSpawning |
| 8 | `MixinConfluenceSpawnLight` | `SpawnPlacementChecks` | `checkMonsterSpawnRules` | ModifyReturnValue | spawnWithoutLight |
| 9 | `MixinConfluenceDropMoney` | `PlayerUtils` | `dropMoney` | HEAD | playerDropsMoney |
| 10 | `MixinConfluenceMachineExplosion` | `EnvironmentalMachineBlock` | `failMixedSolutions` | HEAD | environmentalMachineMixedExplosion |
| 11 | `MixinConfluenceClientWind` | `WeatherHandler` | (多个) | ModifyReturnValue | showWindParticles / windSlantsRainClouds |
| 12 | `MixinConfluenceClientBlizzard` | `BlizzardAmbienceHandler` | (tick) | ModifyReturnValue | blizzardAmbience |
| 13 | `MixinConfluenceEventLevel` | `BloodMoonGameEvent` 等 | `open` | HEAD redirect | 事件维度修正 |
| 14 | `MixinConfluenceBiomeInjector`（改） | `ConfluenceBiomeInjector` | `install` | 改为按维度放行 | 群系注入 |

---

## 未核实项

- `dragonChargePlayer`：grep 全 jar 只命中 ModCommonConfigs，可能死代码——**未核实**
- `GameEventSystem.open` 怎么给事件设 level——**未反编译**
- `HardmodeConvertor` 在 terraria 维度内跑的可行性——**未评估**
- 汇流 generator 的构造函数参数——**未反编译**（方案 A 需要）
