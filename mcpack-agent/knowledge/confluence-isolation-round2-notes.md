# 汇流（ConfluenceOtherworld）隔离问题第二轮调查报告

- 调查对象：`ConfluenceOtherworld-neoforge-1.2.15-1.21.1-261212.jar`（实例 mods 目录）
- 方法：静态反编译（VineFlower 1.10.1）+ jar 内 JSON/lang 扫描，未进游戏
- 结论均给类全名 + 方法签名 + 关键代码；未核实的明确标注「未核实」

---

## A) 非泰拉维度不该出现的客户端效果

### A1) 受击/击杀汇流跳数字（伤害飘字）

**渲染管线（服务端 attachment → 客户端渲染）：**

1. `org.confluence.mod.common.attachment.InfoData`（服务端 attachment，`ModAttachmentTypes.SUMMONER_INFO`）——生物受击/死亡时 `post(...)` 写入数字，`sync()` 同步到客户端。
2. `org.confluence.mod.client.info.InfoRenderDispatcher` —— 客户端渲染入口：

```java
// InfoRenderDispatcher.render(Level level, Camera camera, PoseStack poseStack, MultiBufferSource bufferSource, float partialTick)
public static void render(Level level, Camera camera, PoseStack poseStack, MultiBufferSource bufferSource, float partialTick) {
   InfoData data = (InfoData)level.getData(ModAttachmentTypes.SUMMONER_INFO);
   if (!data.isEmpty()) { ... for (NumberInfo info : data.getNumbers()) info.render(...); }
}
```

3. `org.confluence.mod.client.info.NumberInfo.render(VertexConsumer consumer, PoseStack poseStack, Quaternionf baseRotation, Vec3 camPos, float partialTick)` —— 逐字符（0-9、`.`）从字体图集 `confluence:textures/font/damage_font.png`（`Info.TEXTURE`，11 字形 × 5px 宽）取四边形顶点绘制。
4. 基类 `org.confluence.mod.client.info.Info`：`tick()`（40 tick 生命周期）、`beginPose(...)`、`renderColor(float)`、`renderScale(float)`。

**按维度取消的最佳注入点：`InfoRenderDispatcher.render(...)`** —— 方法签名已带 `Level level` 参数，直接 `level.dimension()` 即可判定（泰拉维度 key = `dungeonmanager:terraria`，参考 dungeon-manager `RaidContentGuard.isTerrariaDimension`）。非泰拉维度直接 return，飘字全灭。也可在 NumberInfo.render 里加，但 dispatcher 一处覆盖数字+文本两类。

### A2) 生物死亡汇流死亡动画（断肢/血迹）

**类：`org.confluence.mod.client.handler.DeathEffectHandler`**

- 入口 `public static void onRendered(LivingEntity living)`（由 `GameClientEvents` 调用）：

```java
public static void onRendered(LivingEntity living) {
   if (!(living instanceof TheDestroyer)) {
      boolean dead = living.isDeadOrDying();
      IClientLivingEntity state = IClientLivingEntity.of(living);
      boolean wasDead = state.confluence$deadO(new boolean[0]);
      state.confluence$deadO(new boolean[]{dead});
      if (dead && !wasDead && building == null
          && living.level() instanceof ClientLevel level
          && level == Minecraft.getInstance().level
          && living != Minecraft.getInstance().player) {
         spawnBlood(living);
         if (!((GoreEffect)ModClientConfigs.GORE_EFFECT.get()).isInvalidFor(living, null)) {
            ((BiConsumer)BloodColors.EFFECTS.getOrDefault(living.getType(), DeathEffectHandler::gore)).accept(living, level);
         }
      }
   }
}
```

- `gore(LivingEntity living, ClientLevel level)` → `DeathAnimUtils.livingDeath(living, level)` 生成 `DeadBodyPartEntity` 断肢实体；`tick(ClientLevel level)` 把 pending 的断肢加入世界。
- 配置开关：`ModClientConfigs.BLOODY_EFFECT`（血液粒子，`spawnBlood` 里 `ModClientConfigs.BLOODY_EFFECT.isTrue()` 才喷粒子）、`ModClientConfigs.GORE_EFFECT`（断肢动画，`isInvalidFor` 判定哪些实体不播）。
- 相关：`org.confluence.mod.client.effect.death.DeathAnimUtils.livingDeath(...)`、`GeoDeathModelAdapter` / `VanillaDeathModelAdapter`（GeckoLib/原版模型适配）、`org.confluence.mod.mixin.client.renderer.entity.LivingEntityRendererMixin`（只取消 dummy buffer 渲染，不是死亡动画本体）。

**按维度取消的注入点：`DeathEffectHandler.onRendered(LivingEntity)` 开头** —— `living.level().dimension()` 判定，非泰拉维度直接 return（不喷血、不生成断肢）。这是单一收口点，数字飘字（A1）与死亡动画（A2）各一个闸门。

---

## B) WDA 副本里原版村民无敌

**根源：`org.confluence.mod.common.event.game.entity.EntityEvents.invulnerabilityCheck`**（监听 NeoForge `EntityInvulnerabilityCheckEvent`，全局事件总线，无维度判断）：

```java
@SubscribeEvent
public static void invulnerabilityCheck(EntityInvulnerabilityCheckEvent event) {
   if (!event.isInvulnerable() && event.getEntity() instanceof LivingEntity victim) {
      if (ILivingEntity.of(victim).confluence$getExtraInvulnerableTicks() <= 0) {
         DamageSource damageSource = event.getSource();
         if (!damageSource.is(DamageTypes.FELL_OUT_OF_WORLD)
            && !damageSource.is(DamageTypes.GENERIC_KILL)
            && !damageSource.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            ...
            if ((victim instanceof Villager
                  ? (Boolean)ModCommonConfigs.VILLAGER_INVULNERABLE_TO_PLAYER.get()
                  : (Boolean)ModCommonConfigs.NPC_INVULNERABLE_TO_PLAYER.get()
                     && victim.getType().is(ModTags.EntityTypes.NPC_INVULNERABLE_TO_PLAYER))
               && LibEntityUtils.getOwner(damageSource) instanceof Player player
               && !player.isCreative()) {
               event.setInvulnerable(true);
            }
         }
      }
   }
}
```

**判断：**
- 村民无敌 = `ModCommonConfigs.VILLAGER_INVULNERABLE_TO_PLAYER`（confluence-common.toml，实测 `true`），**全局生效**（主世界、WDA 副本、所有一次性维度），排除项仅「creative 玩家造成的伤害」。
- `VillagerMixin`（`org.confluence.mod.mixin.world.entity.npc.VillagerMixin`）只改村民交易价格（`getPriceModifier`），**不是**无敌判定，别找错地方。
- `org.confluence.mod.common.data.map.LivingInvulnerableEffects` 是「实体类型 → 无敌伤害类型集合」数据地图，供 LivingEntityMixin 等查询，是另一套机制（未核实其完整消费点）。
- 另有前置分支：SHIMMER 效果、岩浆鲨坐骑/黑曜皮肤免疫、玩家不能打小动物（PvP 关闭）等，也都在这个监听器里。

**按维度放行（不改编译 confluence jar 的方案）：** 本项目 dungeon-manager 注册自己的 `EntityInvulnerabilityCheckEvent` 监听（`EventPriority.LOWEST`，晚于 confluence 执行），条件 `非泰拉维度 && victim instanceof Villager && event.isInvulnerable()` → `event.setInvulnerable(false)` 覆盖回去。注意 WDA 副本维度是 `dungeonmanager:terraria` 以外的 key，需按 `isTerrariaDimension` 语义放行「所有非泰拉维度」。

---

## C) 泰拉瑞亚血条/饱食度图标替换

**机制（客户端 GUI 图层替换）：**

1. 闸门：`org.confluence.mod.client.event.GameClientEvents.renderGuiOverlay$Pre`（`net.neoforged.neoforge.client.event.RenderGuiLayerEvent.Pre` 监听）：

```java
@SubscribeEvent
public static void renderGuiOverlay$Pre(RenderGuiLayerEvent.Pre event) {
   ResourceLocation name = event.getName();
   if (ModClientConfigs.TERRA_STYLE_HEALTH.isTrue() && VanillaGuiLayers.PLAYER_HEALTH.equals(name)
      || ModClientConfigs.TERRA_STYLE_FOOD.isTrue() && VanillaGuiLayers.FOOD_LEVEL.equals(name)
      || ModClientConfigs.TERRA_STYLE_ARMOR.isTrue() && VanillaGuiLayers.ARMOR_LEVEL.equals(name)
      ...) {
      event.setCanceled(true);   // 取消原版图层，由替代层绘制
   }
}
```

2. 替代绘制层：
   - `org.confluence.mod.client.gui.hud.TerraStyleHealthHud`（实现 `net.minecraft.client.gui.LayeredDraw.Layer`）：`render(GuiGraphics, DeltaTracker)`，内部按 `ModClientConfigs.HEALTH_STYLE`（枚举 LEGACY/OVERLAY）绘制。贴图来自 `ModClientSetups.LEGACY_SPRITE = confluence:hud/icon`（128×128 泰拉心形图集）、`ModClientSetups.OVERLAY_SPRITE = confluence:hud/overlay`——**程序化 blit，不是资源包换贴图**。
   - `org.confluence.mod.client.gui.hud.TerraStyleFoodHud`（同结构，饱食度泰拉样式）。

3. 配置键（`config/confluence-client.toml`，实测值）：
   - `terraStyleHealth = false`（泰拉样式生命值）
   - `terraStyleFood = false`（泰拉样式饥饿值）
   - `terraStyleArmor = false`（泰拉样式护甲值）
   - 相关：`healthStyle`（LEGACY/OVERLAY 枚举）、`healthOffsetX/Y`、`bloodyEffect`、`goreEffect`、`damageIndicator`（枚举，含 VIRTUAL 等模式）

**「只在泰拉维度替换、别处保持原版」的做法：** 在 `GameClientEvents.renderGuiOverlay$Pre` 里给取消条件加维度判断——非泰拉维度时不取消 `PLAYER_HEALTH`/`FOOD_LEVEL`/`ARMOR_LEVEL` 原版图层（`Minecraft.getInstance().level.dimension()` 判定，泰拉 = `dungeonmanager:terraria`）。由于 confluence 源码不可改（只读调查），实现位置在本项目 dungeon-manager：监听同一个 `RenderGuiLayerEvent.Pre`（优先级 HIGHEST，在 confluence 之后取消），非泰拉维度时……注意 confluence 已 `setCanceled(true)`，原版图层不会渲染——需要在 confluence 之前（HIGHEST 之前的更高优先级）介入不可行；可行方案是监听 `RenderGuiLayerEvent.Pre` 后自行恢复：在非泰拉维度取消事件后，手动调用原版图层渲染（`VanillaGuiLayers.PLAYER_HEALTH` 对应的原版渲染逻辑在 `Gui.render()` 内，外部难以直接补画）——**更实际的方案**：在 dungeon-manager 里对 `RenderGuiLayerEvent.Pre` 用 `EventPriority.LOWEST` + 非泰拉维度时把 `event.setCanceled(false)` 翻回来？不行，Pre 事件的 cancel 语义是「该层不渲染」。**结论：最干净的是给 confluence 打 jar patch（本项目已有 confluence.mixins.json 定制先例），在 `renderGuiOverlay$Pre` 的取消条件里加维度判断**；或改用「非泰拉维度时把 terraStyleHealth/terraStyleFood 配置临时置 false」的思路不可行（配置是静态的）。建议走 patch 路线。

---

## D) 基地夜晚空岛天空出现汇流流星

**渲染链：**

1. `org.confluence.mod.client.event.GameClientEvents.renderLevelStage`（`RenderLevelStageEvent` 监听），`Stage.AFTER_SKY` 分支：

```java
if (stage == Stage.AFTER_SKY) {
   MeteorLandingHandler.render(event);
   ClientGameEventSystem.afterRenderSky(event, player);
   ClientBiomeEffectSystem.renderSky(player, event);
   DukeFishronSkyRenderer.render(event);
   ...
}
```

2. `org.confluence.mod.client.gameevent.MeteorShowerSprite`（由 `ClientGameEventSystem.afterRenderSky` 调用）：**已有维度闸门，但只认主世界**：

```java
// render(LocalPlayer player, RenderLevelStageEvent event) 内
ResourceKey<Level> dimension = Minecraft.getInstance().level.dimension();
if (dimension == OverworldUtils.dimension()) {   // OverworldUtils.dimension() == Level.OVERWORLD
   ... // 流星动画绘制
}
```

`OverworldUtils.dimension()` 返回 `Level.OVERWORLD`（主世界维度 key）——**基地空岛就在主世界，所以流星照常渲染**，这正是「串到基地夜空」的原因。服务端事件侧 `org.confluence.mod.common.gameevent.MeteorShowerGameEvent`（`open(MinecraftServer)` 取 `OverworldUtils.getLevel(server)`，也只服务主世界）。

3. 相关接口：`org.confluence.mod.client.gameevent.AfterRenderSky`、`org.confluence.mod.client.effect.biome.BiomeSkyRenderer`（均为 `@FunctionalInterface`，实现分别在 `ClientGameEventSystem` / `ClientBiomeEffectSystem`）。

**按维度取消的注入点：** `MeteorShowerSprite.render(LocalPlayer, RenderLevelStageEvent)` 开头的 dimension 判断处——把 `dimension == OverworldUtils.dimension()` 改为「泰拉维度才渲染」（即非泰拉维度全部跳过）。这是单一收口点；`MeteorLandingHandler.render` / `DukeFishronSkyRenderer.render` / `ClientBiomeEffectSystem.renderSky` 是否也带维度闸门**未逐一核实**（本次只反编译到接口与调用链，实现类未展开）。

---

## E) 战利品污染 + 「泰拉的鱼」

**除 global loot modifier 外的第二条塞物品路径（已坐实）：**

confluence jar 内 `data/neoforge/loot_modifiers/global_loot_modifiers.json` 注册了 **`neoforge:add_table` 修饰符族**（见 `data/confluence/loot_modifiers/chests/*.json`，57 个箱子表），把 `confluence:with/chests/*` 表挂到**原版箱子表**上，例如：

```json
// data/confluence/loot_modifiers/chests/simple_dungeon.json
{ "function": "neoforge:add_table", "loot_table": "confluence:with/chests/simple_dungeon", "targets": ["minecraft:chests/simple_dungeon"] }
```

WDA（`DungeonsArise-1.21.1-2.1.68-release.jar`）的箱子战利品表**内部引用原版箱子表**（实测 17 个原版表被引用，例如 `minecraft:chests/simple_dungeon` 被 9 个 WDA 表引用、`minecraft:chests/nether_bridge` 被 14 个引用、`minecraft:chests/village/village_weaponsmith` 被 16 个引用）。于是：WDA 箱子 → 原版表 → confluence `add_table` 修饰符 → `confluence:with/chests/*` 物品混入。

**实测进 WDA 箱子的 confluence 物品（`confluence:with/chests/*` 表内容，中文名来自 confluence zh_cn.json）：** 治疗药水、魔力药水、箭术药水、危险感药水、鱼鳃药水、挖矿药水、敏捷药水、再生药水、光芒药水、回忆药水、猎手弓、狩猎图腾、宝匣药水、弹药储备药水、再生药水、狱火药水、铁皮药水、魔能药水、魔力再生药水、召唤药水、洞穴探险药水、水上漂药水、荆棘药水、寒晶、琥珀、欧泊、黏晶、海沫、霜髓、孢根、坚固化石、残破微光、神秘纸条、铅锭/银锭/钨锭、手里剑、铜斧/铜镐/铜短剑、minecraft:apple/bread/arrow/iron_ingot/torch/oak_log/breeze_rod/heavy_core，以及 `terra_curio:*` 饰品（aglet、flipper、sailfish_boots、water_walking_boots、flying_carpet、sandstorm_in_a_bottle、tsunami_in_a_bottle、flashlight、shot_put、dunerider_boots、anklet_of_the_wind、feral_claws 等）。

**其他相关 mixin（已反编译确认）：**
- `org.confluence.mod.mixin.world.level.storage.loot.LootTableMixin`：在战利品表生成时挂 `ContainerLootPrefixEvent`（SecretSeeds 前缀注入），与箱子物品污染无直接关系。
- `org.confluence.mod.mixin.neoforge.common.loot.LootModifierManagerMixin`：只剔除 invalid 全局修饰符，不注入物品。
- 本项目 `MixinLootModifierManager` 按命名空间剔除 confluence/terra_curio 的 global modifier 方向正确，**但挡不住 `add_table` 型修饰符**（它修改的是原版表而非 confluence 命名空间的表，剔除后 WDA 箱子仍会漏 confluence 物品）。要根治需按表清理或监听 `ChestLootGeneratedEvent`（`org.confluence.mod.api.event.loot.ChestLootGeneratedEvent`，未核实是否有现成监听者做移除）。

**「泰拉的鱼」物品 id：未找到。** 全量扫描了 confluence jar（所有 JSON/lang）、实例 mods 目录全部 jar（DungeonsArise 含）、实例 resourcepacks 递归目录，均**无「泰拉的鱼」字符串**。confluence 里有大量鱼物品（`confluence:goldfish` 金鱼、`confluence:trout` 鳟鱼、`confluence:tuna` 金枪鱼、`confluence:salmon` 三文鱼、`confluence:shark` 等数十种），但**均不在 `confluence:with/chests/*` 箱子里**。可能：(1) 玩家看到的「泰拉的鱼」是其他 mod（未安装于本实例）或记忆偏差；(2) 实际进箱的是上列药水/材料/饰品。若玩家实测箱子里有鱼物品，需进游戏开箱核实具体 id（未核实）。

---

## 附：注入点汇总（按维度闸的落点）

| 问题 | 收口类.方法 | 判定 | 备注 |
|---|---|---|---|
| A1 伤害飘字 | `InfoRenderDispatcher.render(Level,...)` | `level.dimension()` | 一处覆盖数字+文本 |
| A2 死亡动画 | `DeathEffectHandler.onRendered(LivingEntity)` | `living.level().dimension()` | 含血液粒子+断肢 |
| B 村民无敌 | 外部监听 `EntityInvulnerabilityCheckEvent`（LOWEST） | 非泰拉维度 + Villager → `setInvulnerable(false)` | confluence 全局置 true，需覆盖 |
| C 泰拉血条/饱食度 | `GameClientEvents.renderGuiOverlay$Pre` | 非泰拉维度不取消原版图层 | confluence 源码需 patch（有定制先例） |
| D 流星 | `MeteorShowerSprite.render` 的 dimension 判断 | 改为仅泰拉维度渲染 | 现闸门只认主世界，基地空岛即主世界 |
| E 战利品 | global modifier 剔除挡不住 `add_table` | 需按表/事件清理 | 「泰拉的鱼」id 未找到 |
