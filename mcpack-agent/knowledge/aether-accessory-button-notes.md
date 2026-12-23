# 天境（Aether）背包界面按钮 & 饰品槽系统调查报告

> 调查日期：2026-12-24 ｜ 只读调查，未修改任何 mod jar / 实例文件 / dungeon-manager 源码
> 调查对象：`aether-1.21.1-1.5.10-neoforge.jar` + `owo-lib-neoforge-0.12.15.6-beta.1+1.21.jar`

---

## 一、背包界面里的两个按钮

### 1. 饰品按钮（打开天境专属饰品槽，含手套 gloves 槽）

| 项目 | 内容 |
|---|---|
| **按钮类** | `com.aetherteam.aether.client.gui.component.inventory.AccessoryButton`（继承 `net.minecraft.client.gui.components.ImageButton`） |
| **按钮贴图** | `aether:inventory/accessories_button` + `accessories_button_highlighted`（`AetherAccessoriesScreen.ACCESSORIES_BUTTON`） |
| **添加机制** | **不是 mixin**，是 NeoForge 事件 `net.neoforged.neoforge.client.event.ScreenEvent.Init.Post` 的监听器 |
| **监听器类** | `com.aetherteam.aether.client.event.listeners.GuiListener`，方法 `onGuiInitialize(Post event)` |
| **创建逻辑** | `GuiHooks.setupAccessoryButton(screen, offsets)` → `new AccessoryButton(parentScreen, x, y, ACCESSORIES_BUTTON)` → `event.addListener(button)` |
| **出现位置** | `InventoryScreen`（原版背包）、`CreativeModeInventoryScreen`（创造背包）、`AetherAccessoriesScreen`（天境饰品菜单内=返回按钮） |
| **点击行为** | 发送 `OpenAccessoriesPacket` 给服务端 → 打开 `AetherAccessoriesScreen`（含 gloves/ring/pendant/cape/shield/accessory 槽） |
| **门控条件** | `GuiHooks.isAccessoryButtonEnabled()` = `!disable_accessory_button && !use_default_accessories_menu` |

**隐藏方法一（推荐，零代码，改配置）**：
在实例 `config/aether-client.toml` 的 `[Gui]` 段设：
```toml
"Disables the accessories button" = true
```
（对应 config key `config.aether.client.gui.disable_accessory_button`）

**隐藏方法二（备选）**：
在 `config/aether-common.toml` 的 `[Gameplay]` 段设：
```toml
"Use default Accessories' menu" = true
```
（对应 config key `config.aether.common.gameplay.use_default_accessories_menu`）
⚠️ 此开关会改用 Accessories API 自带的默认菜单而非天境自制菜单，且警告「启用前需清空已装备的饰品」。

**隐藏方法三（mixin，如果需要按维度条件隐藏）**：
由于按钮是通过 `ScreenEvent.Init.Post` 事件添加的（不是 mixin 注入），无法用传统 mixin `@Inject` 拦截。但可以在 dungeon-manager 里注册一个**更高优先级**的 `ScreenEvent.Init.Post` 监听器，在 Aether 的监听器之后执行，遍历 `event.getListeners()`（或 `event.getScreen().children()`），找到 `AccessoryButton` 实例并设 `visible = false` / `active = false`。

> 注：`ScreenEvent.Init.Post` 没有直接的 `event.addListener` 公开 API 来移除已添加的 listener，但可以在 Post 阶段直接操作 screen 的 children 列表。参考写法：
> ```java
> @SubscribeEvent
> public static void onScreenInitPost(ScreenEvent.Init.Post event) {
>     Screen screen = event.getScreen();
>     if (screen instanceof InventoryScreen) {
>         for (GuiEventListener child : screen.children()) {
>             if (child instanceof AccessoryButton) {
>                 ((AccessoryButton) child).visible = false;
>                 ((AccessoryButton) child).active = false;
>             }
>         }
>     }
> }
> ```
> 但更简单的方式还是改配置——天境自带了 `disable_accessory_button` 开关，不需要自己写 mixin。

---

### 2. 云朵按钮（恐鸟皮肤按钮 / Moa Skins button）

| 项目 | 内容 |
|---|---|
| **按钮类** | `net.minecraft.client.gui.components.ImageButton`（在 `AetherAccessoriesScreen.createSkinsButton()` 内创建，匿名子类 `AetherAccessoriesScreen$1`） |
| **按钮贴图** | `aether:skins/skins_button` + `skins_button_highlighted`（`AetherAccessoriesScreen.SKINS_BUTTON`） |
| **出现位置** | ① `AetherAccessoriesScreen` 左侧（`getGuiLeft() - 22, getGuiTop() + 2`，20×20）<br>② `PauseScreen`（暂停菜单，通过 `GuiHooks.setupPerksButtons()` 添加） |
| **点击行为** | `Minecraft.setScreen(new MoaSkinsScreen(parentScreen))` → 打开恐鸟皮肤选择界面 |
| **门控条件** | `!disable_skins_button || PerkUtil.hasAnyMoaSkins().test(user)`（即：未禁用皮肤按钮，或玩家已拥有至少一个 Moa 皮肤时显示） |
| **lang 键** | `gui.aether.accessories.skins_button` = 「恐鸟皮肤」 |

**为什么叫「云朵按钮」**：Moa（恐鸟）是天境维度的云中之鸟，皮肤按钮的图标可能呈云朵状。用户将其称为「云朵按钮」。

**隐藏方法（改配置，零代码）**：
在实例 `config/aether-client.toml` 的 `[Gui]` 段设：
```toml
"Disables the Moa Skins button" = true
```
（对应 config key `config.aether.client.gui.disable_skins_button`）

> ⚠️ 如果玩家已经拥有 Moa 皮肤，即使设了 `disable_skins_button = true`，代码逻辑是 `!(Boolean)disable_skins_button.get() || PerkUtil.hasAnyMoaSkins().test(user)`——当玩家有皮肤时仍会显示。要完全隐藏，需要 mixin 或确保玩家没有皮肤。

---

## 二、天境饰品槽系统实现

### 结论：天境走的是 **Accessories API**（Wisp Forest / owo-lib），**不是 Curios**

证据：
- `AetherAccessorySlots` 实现 `io.wispforest.accessories.api.slot.UniqueSlotHandling.RegistrationCallback`
- 槽位注册走 `AccessoriesAPI.registerPredicate()` + `UniqueSlotBuilderFactory.create()`
- 槽位数据文件在 `packs/accessories/data/aether/accessories/slot/aether/*.json`
- `neoforge.mods.toml` 的 credits 里写明 "the Wisp Forest Team for Accessories"
- EntityListener 里有 `curios:inventory` 引用，但那是**死亡掉落兼容**（读取 Curios 槽位物品在死亡时掉出），不是槽位系统集成

### 槽位定义

| 槽位 ID（ResourceLocation） | 中文名（lang） | 数量 | 谓词（item tag） | 有效实体 |
|---|---|---|---|---|
| `aether:gloves_slot` | 手套 | 1 | `aether:gloves_items` → `#aether:accessories_gloves` | player, armor_stand, zombie, skeleton, piglin 等 |
| `aether:ring_slot` | 戒指 | 2 | `aether:ring_items` → `#aether:accessories_rings` | player |
| `aether:pendant_slot` | 项坠 | 1 | `aether:pendant_items` → `#aether:accessories_pendants` | player, armor_stand, zombie, skeleton 等 |
| `aether:cape_slot` | 披风 | 1 | `aether:cape_items` → `#aether:accessories_capes` | player, armor_stand |
| `aether:shield_slot` | 护盾 | 1 | `aether:shield_items` → `#aether:accessories_shields` | player, armor_stand |
| `aether:accessory_slot` | 饰品 | 2 | `aether:accessory_items` → `#aether:accessories_miscellaneous` | player, armor_stand |

### 注册代码位置

- **类**：`com.aetherteam.aether.inventory.AetherAccessorySlots`（单例 `INSTANCE`）
- **注册槽位方法**：`registerSlots(UniqueSlotBuilderFactory factory)`——仅当 `use_default_accessories_menu = false` 时执行
- **注册谓词方法**：构造器内 `AccessoriesAPI.registerPredicate()` 注册 6 个谓词
- **槽位显示配置**（数据文件，非注册表）：
  - `packs/accessories/data/aether/accessories/slot/aether/gloves_slot.json` → `{"order": 300, "icon": "aether:slot/gloves"}`
  - 同目录下 ring_slot / pendant_slot / cape_slot / shield_slot / accessory_slot 各一个 JSON

### 手套等饰品 item tag

天境饰品物品通过 **item tag** 谓词过滤，tag 文件在 jar 内 `data/aether/tags/item/`：

| tag 文件 | 内容（物品 ID） |
|---|---|
| `data/aether/tags/item/accessories_gloves.json` | `aether:leather_gloves`, `chainmail_gloves`, `iron_gloves`, `golden_gloves`, `diamond_gloves`, `netherite_gloves`, `zanite_gloves`, `gravitite_gloves`, `neptune_gloves`, `phoenix_gloves`, `obsidian_gloves`, `valkyrie_gloves` |
| `data/aether/tags/item/accessories_rings.json` | `aether:iron_ring`, `golden_ring`, `zanite_ring`, `ice_ring` |
| `data/aether/tags/item/accessories_pendants.json` | `aether:iron_pendant`, `golden_pendant`, `zanite_pendant`, `ice_pendant` |
| `data/aether/tags/item/accessories_capes.json` | `aether:red_cape`, `blue_cape`, `yellow_cape`, `white_cape`, `swet_cape`, `invisibility_cloak`, `agility_cape`, `valkyrie_cape` |
| `data/aether/tags/item/accessories_shields.json` | `aether:shield_of_repulsion` |
| `data/aether/tags/item/accessories_miscellaneous.json` | `aether:golden_feather`, `regeneration_stone`, `iron_bubble` |
| `data/aether/tags/item/accessories.json` | 汇总 tag（引用以上 6 个子 tag） |

Java 侧引用：`AetherTags$Items.ACCESSORIES_GLOVES` = `TagKey<Item> create("aether", "accessories_gloves")`，即 `#aether:accessories_gloves`。

---

## 三、把天境饰品并入现有 Curios 体系的可行方案

### 现状

dungeon-manager 现有 Curios 槽位（`data/dungeonmanager/curios/entities/slots.json`，`replace: true`，`entities: ["player"]`）：

```
slots: ["head", "necklace", "rings", "waist", "hands", "feet", "charm", "talisman", "ability_core"]
```

各槽定义文件在 `data/dungeonmanager/curios/slots/*.json`，validators 统一为 `["curios:tag"]`（即只接受带对应 Curios tag 的物品）。

Curios item tag 文件在 `data/curios/tags/item/*.json`（dungeon-manager 资源目录下），目前有：ability_core, charm, feet, hands, head, necklace, talisman, waist（**无 rings.json**——rings 槽的 tag 可能由灾变 mod 或其他 mod 提供，或需要新建）。

### 映射方案

天境 6 类饰品 → 现有 Curios 槽位的映射建议：

| 天境槽 | 天境物品 tag | 建议映射到 Curios 槽 | 理由 |
|---|---|---|---|
| gloves_slot（手套） | `#aether:accessories_gloves` | **hands**（已有 2 位） | 语义最接近，手套=手部饰品 |
| ring_slot（戒指） | `#aether:accessories_rings` | **rings**（已有 2 位） | 语义完全一致 |
| pendant_slot（项坠） | `#aether:accessories_pendants` | **necklace**（已有 1 位） | 项坠=项链类 |
| cape_slot（披风） | `#aether:accessories_capes` | **charm**（已有 1 位）或新增 `back` 槽 | 披风=背部饰品，Curios 原生有 back 槽概念 |
| shield_slot（护盾） | `#aether:accessories_shields` | **talisman**（已有 1 位）或新增 | 护盾=防御饰品 |
| accessory_slot（杂项饰品） | `#aether:accessories_miscellaneous` | **talisman**（已有 1 位）或新增 | 金羽毛/再生石/铁气泡=杂项饰品 |

### 具体要改/要加的文件

#### 方案 A：复用现有 Curios 槽位（最小改动，推荐先试）

**不改槽位定义，只改 Curios item tag**，让天境饰品物品进入现有槽位：

1. **`data/curios/tags/item/hands.json`**（追加天境手套）：
```json
{
  "replace": false,
  "values": [
    "terra_curio:ancient_chisel",
    ... 原有内容 ...
    "aether:leather_gloves",
    "aether:chainmail_gloves",
    "aether:iron_gloves",
    "aether:golden_gloves",
    "aether:diamond_gloves",
    "aether:netherite_gloves",
    "aether:zanite_gloves",
    "aether:gravitite_gloves",
    "aether:neptune_gloves",
    "aether:phoenix_gloves",
    "aether:obsidian_gloves",
    "aether:valkyrie_gloves"
  ]
}
```

2. **新建 `data/curios/tags/item/rings.json`**（如果不存在）：
```json
{
  "replace": false,
  "values": [
    "aether:iron_ring",
    "aether:golden_ring",
    "aether:zanite_ring",
    "aether:ice_ring"
  ]
}
```

3. **`data/curios/tags/item/necklace.json`**（追加天境项坠）：
```json
{
  "replace": false,
  "values": [
    ... 原有内容 ...,
    "aether:iron_pendant",
    "aether:golden_pendant",
    "aether:zanite_pendant",
    "aether:ice_pendant"
  ]
}
```

4. **`data/curios/tags/item/charm.json`**（追加天境披风）：
```json
{
  "replace": false,
  "values": [
    ... 原有内容 ...,
    "aether:red_cape",
    "aether:blue_cape",
    "aether:yellow_cape",
    "aether:white_cape",
    "aether:swet_cape",
    "aether:invisibility_cloak",
    "aether:agility_cape",
    "aether:valkyrie_cape"
  ]
}
```

5. **`data/curios/tags/item/talisman.json`**（追加天境护盾+杂项饰品）：
```json
{
  "replace": false,
  "values": [
    ... 原有内容 ...,
    "aether:shield_of_repulsion",
    "aether:golden_feather",
    "aether:regeneration_stone",
    "aether:iron_bubble"
  ]
}
```

> ⚠️ **方案 A 的局限**：天境的披风/护盾/杂项饰品与现有 charm/talisman 槽里的物品共用同一槽位，可能冲突（槽位数量有限）。且天境饰品的**能力效果**（如手套套装能力 `require_gloves`、披风被动）在 Curios 槽里是否触发取决于天境的 `AbilityHooks` 是否读 Curios 槽——大概率**不触发**，因为天境能力系统读的是 Accessories API 的 `AccessoriesCapability`，不是 Curios。这意味着饰品能放进 Curios 槽但**能力不生效**。

#### 方案 B：新增天境专属 Curios 槽位（完整适配，推荐）

**新增 6 个 Curios 槽位**，让天境饰品有自己的槽位，能力效果通过 mixin 桥接：

1. **`data/dungeonmanager/curios/entities/slots.json`**（追加 6 个槽 id）：
```json
{
  "replace": true,
  "entities": ["player"],
  "slots": ["head", "necklace", "rings", "waist", "hands", "feet", "charm", "talisman", "ability_core",
            "aether_gloves", "aether_rings", "aether_pendant", "aether_cape", "aether_shield", "aether_misc"]
}
```

2. **新建 6 个槽定义文件**（`data/dungeonmanager/curios/slots/`）：

`aether_gloves.json`:
```json
{ "size": 1, "order": 300, "icon": "aether:slot/gloves", "validators": ["curios:tag"] }
```

`aether_rings.json`:
```json
{ "size": 2, "order": 300, "icon": "aether:slot/ring", "validators": ["curios:tag"] }
```

`aether_pendant.json`:
```json
{ "size": 1, "order": 300, "icon": "aether:slot/pendant", "validators": ["curios:tag"] }
```

`aether_cape.json`:
```json
{ "size": 1, "order": 300, "icon": "aether:slot/cape", "validators": ["curios:tag"] }
```

`aether_shield.json`:
```json
{ "size": 1, "order": 300, "icon": "aether:slot/shield", "validators": ["curios:tag"] }
```

`aether_misc.json`:
```json
{ "size": 2, "order": 300, "icon": "aether:slot/misc", "validators": ["curios:tag"] }
```

3. **新建 6 个 Curios item tag 文件**（`data/curios/tags/item/`），内容直接引用天境的物品 ID：

`aether_gloves.json`:
```json
{ "replace": false, "values": ["aether:leather_gloves", "aether:chainmail_gloves", ...] }
```

（其余 5 个同理，从 `data/aether/tags/item/accessories_*.json` 抄物品 ID）

4. **能力效果桥接（mixin 或事件，需额外开发）**：

天境饰品的能力（如手套套装能力 `config.aether.server.gameplay.require_gloves`、披风被动、戒指效果等）绑定在 Accessories API 的 `AccessoriesCapability` 上。如果饰品放进了 Curios 槽而不是 Accessories 槽，天境的能力系统**不会自动触发**。

要桥接，需要在 dungeon-manager 里：
- 监听 Curios 槽变化事件（`net.neoforged.neoforge.event.entity.player.ItemAttributeCuriosEvent` 或 `CuriosEvent`）
- 当检测到天境饰品被放入对应 Curios 槽时，手动调用天境的能力注册器（`com.aetherteam.aether.event.hooks.AbilityHooks$AccessoryHooks`）
- 或更简单：写一个 mixin，在天境的能力检查方法里同时读 Curios 槽

> 这部分需要额外开发，且天境的能力系统内部 API（`AbilityHooks`）不是公开 API，mixin 目标需反编译确认。

#### 方案 C：直接用 Accessories API，不并入 Curios（最简单）

如果目标是「让玩家能在天境副本里用饰品」，最简单的做法是：
- **不动 Curios 体系**，保留天境自己的 Accessories 槽
- 在天境副本维度里保持天境饰品按钮可见（`disable_accessory_button = false`）
- 在非天境维度里隐藏天境饰品按钮（`disable_accessory_button = true`，或 mixin 按维度条件隐藏）

这样天境饰品走天境自己的槽和能力系统，不需要任何数据包改动。

---

## 四、配置文件速查

实例 `config/aether-client.toml` 的 `[Gui]` 段：

| 配置项 | 默认值 | 作用 |
|---|---|---|
| `"Disables the accessories button"` | `false` | 隐藏天境饰品按钮（背包/创造/饰品菜单内） |
| `"Disables the Moa Skins button"` | `false` | 隐藏恐鸟皮肤按钮（饰品菜单 + 暂停菜单） |
| `"Button x-coordinate in inventory menus"` | `27` | 饰品按钮在背包界面的 x 坐标 |
| `"Button y-coordinate in inventory menus"` | `68` | 饰品按钮在背包界面的 y 坐标 |

实例 `config/aether-common.toml` 的 `[Gameplay]` 段：

| 配置项 | 默认值 | 作用 |
|---|---|---|
| `"Use default Accessories' menu"` | `false` | 改用 Accessories API 默认菜单而非天境自制菜单（会禁用天境饰品按钮） |

---

## 五、关键类索引

| 类全名 | 作用 |
|---|---|
| `com.aetherteam.aether.client.gui.component.inventory.AccessoryButton` | 饰品按钮（背包界面那个） |
| `com.aetherteam.aether.client.event.listeners.GuiListener` | 注册 ScreenEvent.Init.Post 监听器，添加饰品按钮 |
| `com.aetherteam.aether.client.event.hooks.GuiHooks` | 按钮创建/门控逻辑（`isAccessoryButtonEnabled()` / `setupAccessoryButton()`） |
| `com.aetherteam.aether.client.gui.screen.inventory.AetherAccessoriesScreen` | 天境饰品菜单界面（含手套等槽 + 皮肤按钮 + 返回按钮） |
| `com.aetherteam.aether.inventory.AetherAccessorySlots` | 槽位注册（Accessories API RegistrationCallback） |
| `com.aetherteam.aether.item.accessories.AccessoryItem` | 天境饰品物品基类（实现 Accessories API `Accessory` 接口） |
| `com.aetherteam.aether.AetherTags$Items` | Item tag 引用（`ACCESSORIES_GLOVES` 等） |
| `com.aetherteam.aether.network.packet.serverbound.OpenAccessoriesPacket` | 打开饰品菜单的网络包 |
