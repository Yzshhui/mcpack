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
