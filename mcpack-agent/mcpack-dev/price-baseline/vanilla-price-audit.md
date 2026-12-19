# 原版（minecraft:）价目审核（2026-12-19，D-153）

> 口径：一张价值表；回收 0.9、出售 1.1（D-145）。食物价值 = max(饱食度分 N = 2×饥饿 + 4×饱和度, 配方成本)；配方成本照老规则（多配方取最便宜、×1.02–1.05）。
> 写法：`apply_vanilla_audit.py`（可重跑、幂等），备份 `prices.json.bak-before-vanilla-audit`；表 1284 → 1261 条。

## 1 修掉的 bug / 明显不合理的

| 物品 | 旧 | 新 | 依据 |
|---|---:|---:|---|
| gold_nugget | 945 | 17 | 金锭 150 ÷ 9；原来把「熔炼金工具→1 金粒」的多选一配方当成九件一起算，整个金粒链都炸了 |
| golden_carrot | 7566 | 156 | 8 金粒 136 + 胡萝卜 20 |
| glistering_melon_slice | 7563 | 145 | 8 金粒 136 + 西瓜片 9 |
| golden_apple | 1210 | 1243 | 8 金锭 1200 + 苹果 18，×1.02 |
| honey_bottle | 492 | 17 | 食物分 6×2+1.2×4=16.8；旧值按蜂蜜块对半等于 1 瓶蜂蜜=7 铁锭 |
| honey_block | 1952 | 68 | 4 瓶×17 |
| bamboo / bamboo_block / bamboo_chest_raft / bamboo_hanging_sign | 4 / 36 / 114 / … | 删（0 价） | 木族 0 价（D-063）：木棍（竹子 2→1 木棍）已经是 0；竹子一个价、木棍白给是漏洞 |

## 2 花与染料

- 花：17 种普通小花统一 **2**（原 1）；睡莲/粉红花瓣 2（原 10/8）；火把花/瓶子草/孢子花 **3**（原 35，作物/洞穴稀有）。
- 染料：16 色统一 **2**（原 3–36 一团乱：蓝 36 来自青金石、白 5、橙 3）；可可豆 2、仙人掌 2。
- 色系跟着摊平：染色羊毛 14（白 12）、染色地毯 10、染色玻璃 5、玻璃板 2、染色陶瓦 28、带釉陶瓦 30、混凝土粉末 2、床 47、蜡烛 49、旗帜 76。

## 3 食物（40 种，全部有价；原来 16 种根本没进表）

| 物品 | 饥饿 | 饱和 | 价值 | 备注 |
|---|---:|---:|---:|---|
| apple | 4 | 2.4 | 18 |  |
| baked_potato | 5 | 6.0 | 34 |  |
| beef | 3 | 1.8 | 13 |  |
| beetroot | 1 | 1.2 | 7 |  |
| beetroot_soup | 6 | 7.2 | 41 |  |
| bread | 5 | 6.0 | 34 | 3 麦 18，饱食度分 34 |
| carrot | 3 | 3.6 | 20 |  |
| chicken | 2 | 1.2 | 9 |  |
| chorus_fruit | 4 | 2.4 | 18 |  |
| cod | 2 | 0.4 | 6 |  |
| cooked_beef | 8 | 12.8 | 67 |  |
| cooked_chicken | 6 | 7.2 | 41 |  |
| cooked_cod | 5 | 6.0 | 34 |  |
| cooked_mutton | 6 | 9.6 | 50 |  |
| cooked_porkchop | 8 | 12.8 | 67 |  |
| cooked_rabbit | 5 | 6.0 | 34 |  |
| cooked_salmon | 6 | 9.6 | 50 |  |
| cookie | 2 | 0.4 | 36 | 按用户口径：甜品(可可豆+糖) 要 ≥ 面包 34 → 36；按饱食度只值 6 |
| dried_kelp | 1 | 0.6 | 5 |  |
| enchanted_golden_apple | 4 | 9.6 | 3600 | 锚点 3600 没动 |
| golden_apple | 4 | 9.6 | 1243 | 配方主导 |
| glow_berries | 2 | 0.4 | 6 |  |
| golden_carrot | 6 | 14.4 | 156 | 配方主导 |
| honey_bottle | 6 | 1.2 | 17 | 新值 17 |
| melon_slice | 2 | 1.2 | 9 |  |
| mushroom_stew | 6 | 7.2 | 41 |  |
| mutton | 2 | 1.2 | 9 |  |
| poisonous_potato | 2 | 0.4 | 6 |  |
| porkchop | 3 | 1.8 | 13 |  |
| potato | 1 | 0.6 | 5 |  |
| pufferfish | 1 | 0.2 | 55 | 酿造/收藏用途，保留原锚（不是只当食物） |
| pumpkin_pie | 8 | 4.8 | 35 |  |
| rabbit | 3 | 1.8 | 13 |  |
| rabbit_stew | 10 | 12.0 | 68 |  |
| rotten_flesh | 4 | 0.8 | 12 |  |
| salmon | 2 | 0.4 | 6 |  |
| spider_eye | 2 | 0.8 | 28 | 酿造/收藏用途，保留原锚（不是只当食物） |
| suspicious_stew | 6 | 7.2 | 41 |  |
| sweet_berries | 2 | 0.4 | 6 |  |
| tropical_fish | 1 | 0.2 | 28 | 酿造/收藏用途，保留原锚（不是只当食物） |

规则补充：以后加「满汉全席」这类 mod 菜，同样 饥饿+饱和 但配方原料贵 → 配方成本那一项自然把它的价值抬上去，普通烤肉（配方只是一块生肉）只吃 N 分。

## 4 删掉的假键（34 个）

`minecraft:` 命名空间下不是 1.21.1 原版物品的条目（别的 mod 的物品/旧版道具/tag 名被误写成物品）：block_and_chain、camera、closed_eyeblossom、computer、cursed_eye、dragon_flute、dragon_stick、fiery_tears、film、garage_kit、item_magnet_bauble、kappa_compass、keyboard、knightmetal_ingot、logs、maid_backpack_big/middle/small、mute_bauble、nimble_fabric、open_eyeblossom、phantom_chestplate/helmet、photo、purple_tulip、stone_crafting_materials、stone_tool_materials、trim_templates、trumpet、ultramarine_orb_elixir、wandering_rose、wireless_io、wool、yellow_tulip。

## 5 还留着、等你看的

- 附魔台 1461 / 铁砧 2170 / 信标 4443 / 末地水晶 738 / 回响碎片 850 —— 锚点或按配方推的，量级看着还行，但没逐条审。
- 刷怪蛋、唱片、模板：模板统一 850 是 D-097 的修正；唱片没动。
- 蜂蜜瓶 17 让蜂蜜块从 1952 掉到 68（原来按 LootRun 锚点太贵）；想蜂蜜保住身价，说得给它一个单独锚点。
- 染色色系只按染料 2 摊平，没有逐色重算配方细节（混凝土粉末给 2 是估的）。


## 6 木族回填低价（D-157，用户：木族允许有价，但是很低）

- 原木/木/菌柄/菌核（含去皮）4、竹子 1、竹块 4；木板 1（竹板 2）、木棍 1、碗 1
- 木制品：楼梯 2、台阶 1、门 2、活板门 3、栅栏 2、栅栏门 6、告示牌 3、船 5、运输船 13、箱子 8、工作台 4、桶 8、梯子 3、拉杆 1、木剑 3、木镐/斧 5、木铲 3、木锄 4
- 带非木料按配方：书架 234、讲台 238、唱片机 596、蜂箱 111、营火 19、灵魂营火 20、绊线钩 37
- 树苗/树叶仍 0 价；文件 `wood-family-values.json` + `apply_wood_family.py`，备份 `prices.json.bak-before-wood`，表 1261 → 1442
- 待定：木炭 3 比原木 4 还便宜（烧木头做炭小亏，无套利），要不要提木炭；火把 1、煤 19 没动


## 7 自洽补齐（D-159，用户 2026-12-19「允许你的自洽改动」）

- 木炭 3→5（原木 4 烧 1 次）；火把 1→2（木棍 1 + 煤/木炭 5 取便宜 → 4 根）；灵魂火把 6→3；灯笼 69→65；南瓜灯 5→2
- 墨囊 18→2、发光墨囊 18→2（黑染料 2 来自墨囊才对得上）；暗海晶石 378→362
- 盔甲架 3→9、砂轮 3→7、投掷器 84→28（圆石 0 价 + 红石 28）、发射器 129→72（弓 42 + 红石 28）、苔石砖 9→3
- 仍不动 / 有意保留：锻造模板 850（复制配方要 7 钻石 2533 只是「复制成本」，模板本身是 D-097 定的 850）、西瓜种子 3 与西瓜片 9 的差（D-145 种子 3–5）、竹块 4 与 9 竹（木族锚，宁低不高）、树苗树叶 0 价


## 8 补漏（D-171，2026-12-20 用户指出破铁砧 / 玫瑰花丛没价）

根因：表是「锚点 + 配方递归」推的，没配方也没锚点的原版物品整条不进表；D-156 只列了 17 种单层小花。补 8 条（`apply_vanilla_gaps.py` 幂等，备份 `prices.json.bak-before-vanilla-gaps`）：

| 物品 | 值 | 依据 |
|---|---:|---|
| rose_bush / peony / lilac / sunflower | 4 | 1 大花 → 2 染料；染料 2（D-156）→ 2×2 |
| wither_rose | 3 | 1 黑染料（2），但凋灵掉落 / 副本箱子稀有来源 → 稀有花 3 档 |
| chipped_anvil | 1447 | anvil 2170 自洽（3 铁块 630×3 + 4 铁锭 70×4 = 2170）；使用一次 12% 降档，三档剩 25 / 16.7 / 8.3 次 = 3:2:1 → ceil(2170×2/3) |
| damaged_anvil | 724 | 同上 → ceil(2170/3) |
| cobweb | 12 | 无配方，WDA 26 张箱子表掉；剑挖 = 1 弦（12）→ 同弦价 |

同批扫出、仍缺价待定（未补）：锁链甲四件、骷髅头 / 凋零骷髅头、海绵 / 湿海绵、试炼钥匙 / 不祥试炼钥匙 / 不祥之瓶、唱片、药水整类（物品 id 不分效果）。不是漏的是故意 0 价：圆石 / 石头 / 沙子 / 凝灰岩 / 各类混凝土 / 潜影盒 / 树苗树叶 / 黏土 / 雪。

## 9 药水按效果定价 + 其余缺价补齐（D-178，2026-12-20 用户「定价吧…药水根据效果定价喔，类似附魔」）

**代码侧（`PriceTable.potionValue`，同 `enchantValue` 思路）**：读 `POTION_CONTENTS.getAllEffects()`（底药 + WDA `custom_effects` 都算）。
每个效果 = 权重（每分钟 I 级；瞬时效果按每级一次）× 等级 × 时长(分)；等级封顶 IV（amp 4）、时长封顶 8 分钟（9600 tick）；
多效果 × `1 + 0.15×(条数−1)`（同附魔协同）；有有效效果 +28（地狱疣）。药水箭效果 × 1/8。

| 效果 | 权重/分 | 标定 |
|---|---:|---|
| regeneration | 560 | 恶魂之泪 420 / 45 秒 |
| instant_health | 145/级 | 闪烁的西瓜 145 |
| resistance | 100 | 无酿造配方，按强度档 |
| slow_falling | 90 | 幻翼膜 140 / 90 秒 |
| absorption | 80 | — |
| invisibility | 70 | (金胡萝卜+发酵蛛眼) / 3 分 |
| luck | 60 | — |
| fire_resistance / night_vision | 50 | 岩浆膏 150·金胡萝卜 156 / 3 分 |
| strength / poison | 35 | 烈焰粉 105 / 3 分·蜘蛛眼 28 / 45 秒（中毒是唯一计入的有害效果） |
| jump_boost / haste | 32 / 30 | 兔脚 95 / 3 分·按档 |
| water_breathing / saturation / dolphins_grace | 20 | 河豚 55 / 3 分 |
| speed | 2 | 糖 4 / 3 分 |
| health_boost | 120 | 按档 |
| hero_of_the_village | 2 | 本包村民拒绝交易，几乎没用 |
| 其余有害 / 中性（harming/slowness/wither/levitation/nausea/…） | 0 | 不计价、也不计入协同条数 |

**同日追加（用户两次改口）**：
- 有害效果也计正价（「玩家可以用它进攻」）：伤害 185/级、缓慢 30、虚弱 30、中毒 35、凋零 60、漂浮 40、失明 / 黑暗 25、饥饿 / 挖掘疲劳 10、反胃 5、渗浆 / 寄生 / 织网 / 蓄风 10（每分钟 I 级）。
- 中性效果也计价（「中性也计价。发光根据原料来吧，不祥可以触发袭击，有点用的」）：发光 1/分（发光墨囊 2 ÷ 3 分）、不祥之兆 20/分、袭击之兆 20/分、试炼之兆 15/分、厄运 2/分 → 39 个原版效果全有正权重。
- 收藏品 / 战利品方向（「比如山羊角」）：山羊角 600、龙头 2000、嗅探兽蛋 1000、海龟蛋 150、犰狳鳞甲 140、狼铠 840、23 种陶片 120、flow / guster 旗图 240、globe / piglin 旗图 120。
- 表 1488 → 1521；jar md5 `21337e00…`。

**物品底价**：potion 3、splash_potion 41、lingering_potion 801、tipped_arrow 106。

**其它补价**：锁链甲 350/420/408/187（铁甲价 × 护甲点比，CHAIN 2/5/6/2 vs IRON 3/6/8/3）；头颅 skeleton 150 /
wither_skeleton 450 / zombie 120 / creeper 150 / piglin 150；sponge 200、wet_sponge 197；trial_key 450 /
ominous_trial_key 900 / ominous_bottle 200；18 张唱片 1620（同 music_disc_5）；删废键 `scute` → `turtle_scute` 140、`turtle_helmet` 700。
表 1451 → 1488。

**实跑探针结果**（scratch/PotionProbe，离线 bootstrap）：力量 3:00 = 136、强效力量 II = 136、治疗 = 176、强效治疗 II = 321、
再生 0:45 = 451、迅捷 = 37、喷溅治疗 = 214、滞留治疗 = 974、纯有害药水 = 3；
WDA 多效果：Tequila（力量 II 90s + 反胃 + 瞬间伤害）= 189、吸收 III + 治疗 = 934、跳跃提升 80（封顶）= 138、防火 II 15:00（封顶 8 min）= 831、防火+力量+迅捷 1:00 = 144。
