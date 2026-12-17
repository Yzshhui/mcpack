# 绘制魔法界 · 副本策划书 v0.2

> 2026-12-18。依据 D-130（绘制魔法要世界观）/ D-132（不借铁魔法）/ D-133（可拼装，只要合理）/ D-134（法术书可见、配方改界主掉落）。
> ⚠️ **2026-12-18 用户否决（D-136）：§3 的组合作废——结构太小、原版怪当小兵不行、界主太热门出戏。三条新门槛见 D-136，组合待重定，下面 §3 只作废稿留档。**
> ⚠️ **再改（D-138 / D-139，2026-12-18）：调性定童话（简单轻松明亮）；地图素材改自制（Archivox + 方块工坊造结构，Fiw Bosses 捏小兵和界主）——§3 的现成结构包全弃、§5 第 5 条「装包」作废。**
> 读法：「已核」= 拆包或查过的；「拟定」= 我提的、等拍板；「待测」= 进游戏或拆模板才知道。截图全是作者 Modrinth 页上的图，不是我们进游戏拍的。

## 0 一句话

世界主线「我的空岛通万界」里的一界（暂名 **刻文界**）：界里到处是刻着图形的残墙、石柱和古塔，照着画就是法术——这一界**唯一的魔法体系是绘制魔法**；副本由 4 个没有自有法术体系的结构包 + 终章 boss 拼成；钥匙是法术书（`glyphcast:spell_tome`，＝ 世界规则之钥）。

## 1 已核的底子

- **Glyphcast 1.1.0 本体** `[已核]`（MIT，mods.toml）：**16 个法术**（fireball / lightning / shield / levitate / blink / freeze / heal / starfall / gust / wall / shockwave / tunnel / grow / light / recall / summon）、**16 个 glyph 形状**（triangle / zigzag / circle / caret / x / spiral / check / star / wave / square / w / line / plus / diamond / infinity / s）、1 件物品 `glyphcast:spell_tome`、2 个方块（conjured_stone / light_source）；**0 结构、0 维度、0 群系**。（早先记的「8 法术 8 形状」是 lang 只看了前 60 行的数漏，已更正。）
- **门已落地** `[已核]`（D-128 / D-129）：`ability_core` 槽 + `worldrule_keys.json`（现表只有 `glyphcast` → `glyphcast:spell_tome`）；不戴书时客户端输入全吞、施法侧服务端拒；`glyphcastmana` 过门扣蓝；`unifiedmana` 当池子、`mcpackmanabar` 画条。
- **四件套 2026-12-18 已改回 `.jar` 启用**（D-134，此前 D-118 停用）。
- **法术书** `[已核]`（D-134）：物品在 EMI 里可见、配方被 `RecipeManagerMixin` 删掉；**获取 = 界主掉落**（用户 2026-12-18 定），掉落逻辑还没写，现在仍只能 `/give`。

## 2 设定锚点（拟）

- 界的规则：**纹即法**。法术照界里留下的刻纹画，画得像就成（＝ Glyphcast 的笔画识别 + fizzle）。
- 界的样子：一个刻满符文的古文明残迹——遗址、石柱、塔、古墓、雪堡、独石。
- 玩家：空岛开异界的门过来，拿到这一界认你的凭证（世界规则之钥 / 法术书）才施得出法。
- 故事走 `pool.json` 的 `story` 字段（D-100 / D-106 已实现），腔调照 D-109。

## 3 组合（正式拼装：四档 + 终章）

| 档 | 副本 id（拟） | 结构 | 来源包 | 群系 | start_height | 拟限时 |
|---|---|---|---|---|---|---|
| 难度 1 | `rune_ruins` | `runeweaver:rwruins` 维伦遗址 | Runeweaver | jungle / forest | 0 | 15 分钟 |
| 难度 2 | `battle_tower` | `battle_towers:overworld` 战斗塔 | Battle Towers | 全主世界（#is_overworld） | -1 | 25 分钟 |
| 难度 3 | `ancient_crypt` | `philipsruins:ancient_crypt` 古墓 | Philips Ruins | plains / snowy_plains / sunflower_plains / savanna / swamp / mangrove_swamp | -5 | 35 分钟 |
| 难度 4 | `glimmervault_fortress` | `grim_kingdoms:glimmervault_fortress` 暮光堡 | Grim Kingdoms | snowy_taiga / snowy_plains / ice_spikes / frozen_river / snowy_beach | 0 | 45 分钟 |
| 终章 | `crypt_lich`（拟） | `bosses_of_mass_destruction:lich_tower` 或 Fiw Bosses 自定义 | BOMD / Fiw Bosses | 未定 | 未定 | 不限时 |

### 难度 1 · 维伦遗址 `runeweaver:rwruins`
![Runeweaver · Ruins of Velen](https://cdn.modrinth.com/data/8wXJLc6a/images/4f835f19fdf236f2b262f793c264492d76beaee9.png)

Runeweaver（ARR，无依赖，14 个 size 1 小遗址，这局白名单只放这一个）；拟条件：提交 青金石 ×N（待实测箱子量）。

### 难度 2 · 战斗塔 `battle_towers:overworld`
![Battle Towers · run-down battle tower](https://cdn.modrinth.com/data/LSxfjfLO/images/b6f056a46e79eb5671862eae44b38a90bfe3485a.png)
![Battle Towers · inside](https://cdn.modrinth.com/data/LSxfjfLO/images/b46f8eb8206e2a43d60b4015f9fd5569b0e8f323.png)

Battle Towers（GPL-2.0-or-later，2 个结构：主世界塔 / 下界塔，spacing 24）。爬塔；拟条件 击杀 ×N + 提交 青金石 ×N。

### 难度 3 · 古墓 `philipsruins:ancient_crypt`
![Philips Ruins · ancient crypt 1](https://cdn.modrinth.com/data/KdJhOYVV/images/3f7a58d9f2d84e1a46a5bd6f4719863081237e01.png)
![Philips Ruins · ancient crypt 2](https://cdn.modrinth.com/data/KdJhOYVV/images/166decb2e788fed6eee54843c20be1d76beb5108.png)

Philips Ruins（ARR，17 个结构，这局白名单只放古墓），地下墓，y=-5；拟条件 击杀 骷髅 ×N + 提交 金锭 ×N。

### 难度 4 · 暮光堡 `grim_kingdoms:glimmervault_fortress`
![Grim Kingdoms · glimmervault_fortress 1](https://cdn.modrinth.com/data/f4d4E9De/images/423ea4f318e52404283d4efc317b52aa2a24bfed.png)
![Grim Kingdoms · glimmervault_fortress 2](https://cdn.modrinth.com/data/f4d4E9De/images/0ca7ed8e4242f596692503bbf68a8a0c36438aa8.png)

Grim Kingdoms（ARR，65 个结构，这局白名单只放这一个），雪原堡；拟条件 击杀 ×N + 提交 钻石 ×N + 携带 刻文碎片 ×N。

### 终章 · 界主（未定）
![BOMD · Night Lich](https://cdn.modrinth.com/data/hFUzfDsn/images/5fc5ed48d64a195160f10aa7b64f85f428cd9b64.png)
![BOMD · Void Blossom](https://cdn.modrinth.com/data/hFUzfDsn/images/f28ca9070d38ee2cc18dccd57fa72c991d08d02b.png)

二选一：BOMD 的 `lich_tower`（巫妖，LGPL-3.0，主世界群系可 locate）；或 Fiw Bosses（GPL-3.0，数据驱动 boss 框架，捏一个界主）。击杀界主 = 撤离条件 + 掉法术书（D-134）。

### 可替换的同位素材
| 结构 | 换掉的档 | 图 |
|---|---|---|
| `runeweaver:rwpillars` 圣洁石柱 | 难度 1 | ![rwpillars](https://cdn.modrinth.com/data/8wXJLc6a/images/43544db7efc5dc4a94cd2cf60b287ec4e2f000e3_350.webp) |
| `runeweaver:rwwildhut` 野地小屋 | 难度 1 | ![rwwildhut](https://cdn.modrinth.com/data/8wXJLc6a/images/7b6b7585b8ce9b96178896213a5e847567d734f4_350.webp) |
| `structory_towers:sacred_relic_temple` 圣物神庙 | 难度 2/3 | ![sacred_relic_temple](https://cdn.modrinth.com/data/j3FONRYr/images/c46c7831b80ff4d206a5ad156d2fe477f83dcf7a_350.webp) |
| `epic:epic_temple_large` 大丛林神庙 | 难度 3/4 | ![epic_temple_large](https://cdn.modrinth.com/data/Zs1qzXyd/images/781ef3f11a95f6439c567cb7667304e7ef31cb31_350.webp) |
| `epic:witch_hut` 女巫小屋 | 难度 2 | ![witch_hut](https://cdn.modrinth.com/data/7KOwcKlK/images/e1b86a886d78da0f820be99bcaf1f514a5e05540_350.webp) |
| `grim_kingdoms:winterhold_citadel` 冬堡 | 难度 4 | ![winterhold](https://cdn.modrinth.com/data/f4d4E9De/images/e7ace03b0fff488330a5a6e3a152ececb783099d_350.webp) |

其余候选、拆包数据和排除理由都在 `facts.md`「绘制魔法界：法术主题副本素材候选」段 + D-132 / D-133，不往这里抄。全部截图见 `drawn-magic-world-gallery.html`。

## 4 钥匙怎么产

- **A. 界主必掉**（用户 2026-12-18 定，D-134）：第一次击杀界主掉 1 本 `glyphcast:spell_tome`。
- **B. 首通保底**（我提的，待定）：第一次在这界任一副本成功撤离 → 回主世界下一 tick 塞进背包 1 本，防 A 卡死。
- 数量、能不能重复拿 —— 未定。

## 5 落地要接的东西

1. **数据**：`pool.json` 加 5 条，字段照现格式（`id` / `structure` / `durationTicks` / `borderMargin` / `difficulty` / `entryTime` / `holdTime` / `kind` / `requirements` / `story` / `epicGear` / `hostileGolems` / `extraGolems`）。
2. **白名单**：不用改——`RaidPreparation` 开局传的是 `Set.of(target)` 单结构，跨命名空间照放。
3. **终端入口**：`RaidTier` 目前只从 `dungeons_arise` 里挑成员；这 4 条要进左栏得单列一栏「刻文界」（照灾变那栏的做法）或改 `RaidTier` 的成员来源 —— **待定**。
4. **掉落**：界主掉法术书（§4）；若加「刻文碎片」新物品，要进 `prices.json`（0 价既不显示也不收）。
5. **装包**：下载 → 许可核对 → `mods/` → staging（照 D-076）。
6. **实测**：`/dungeon test <id>` 量 locate / bbox / 截断 / 舱体落点（照 D-047）。
7. **story**：写 5 条（D-106 腔）。

## 6 风险与待测

- 尺寸没量：四档按名字和体量排的，实测 bbox 后回填难度 / 限时 / 条件。
- `philipsruins:ancient_crypt` y=-5 地下结构：要实测会不会被地形埋 / 截。
- Runeweaver 带 5 个 `rw*` 物品模型（`assets/minecraft/models/item/rwclaw` 等），有没有自带能力待确认。
- ARR 包的箱子表不能改（D-028）：接受它们的战利品当杂物回收，或挂全局 loot modifier 加我们的东西（现有硬币注入同一条路，D-093）。
- 模组全是纯 worldgen 数据、无客户端代码，但没实跑过。

## 7 等拍板

- 界名（拟「刻文界」）
- §3 组合照不照（尤其难度 4 用 Grim Kingdoms 雪原堡、终章 boss 选 BOMD 还是 Fiw Bosses）
- 钥匙产出：D-134 已定界主掉，B 首通保底要不要
- 新结构进终端的形态：单列一栏「刻文界」还是混进现有难度档
