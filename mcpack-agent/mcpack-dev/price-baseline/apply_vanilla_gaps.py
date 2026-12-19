#!/usr/bin/env python3
"""原版价目补漏（D-171 / D-178，2026-12-20）。

用户 2026-12-20 指出：破损铁砧、玫瑰花丛没有价值——价目表漏了「没有配方也没有锚点」的原版物品，
随后定「定价吧，药水根据效果定价（WDA 会加多效果药剂）」。
价值口径照 D-145：只写价值；回收 0.9、出售 1.1。脚本幂等，备份 prices.json.bak-before-vanilla-gaps。

## D-171（第一轮，8 条）
- 双层大花：rose_bush / peony / lilac / sunflower = 4（1 大花 → 2 染料；染料 2 → 2×2）
- wither_rose = 3（1 黑染料，但凋灵掉落 / 副本箱子的稀有来源，稀有花档）
- chipped_anvil = 1447 / damaged_anvil = 724（anvil 2170 自洽：3 铁块 630×3 + 4 铁锭 70×4；
  每用一次 12% 降一档，三档剩 25 / 16.7 / 8.3 次 = 3:2:1 → ceil(2170×2/3)、ceil(2170/3)）
- cobweb = 12（无配方，WDA 26 张箱子表掉；剑挖 = 1 弦 12 → 同弦价）

## D-178（第二轮：其余缺价的原版掉落 + 药水底价）
- 药水底价（效果部分由 mod 里 PriceTable.potionValue 现算）：potion 3（玻璃瓶）、
  splash_potion 41（+ 火药 38）、lingering_potion 801（+ 龙息 760）、tipped_arrow 106
  （箭 6 + (瓶 3 + 火药 38 + 龙息 760)/8；效果部分再按 1/8）
- 锁链甲 = 铁甲价 × 护甲点比例（ArmorMaterials.CHAIN 2/5/6/2 vs IRON 3/6/8/3；铁甲 350/560/490/280）：
  helmet 350 / chestplate 420 / leggings 408 / boots 187
- 头颅：skeleton_skull 150、wither_skeleton_skull 450（召唤凋灵材料）、zombie_head 120、
  creeper_head 150、piglin_head 150
- sponge 200、wet_sponge 197（湿海绵烧干 = 海绵，倒扣一次燃料 3）
- trial_key 450、ominous_trial_key 900（不祥宝库奖励更肥）、ominous_bottle 200
- 唱片：表里只有 music_disc_5 = 1620（旧锚点），其余 18 张同档 1620
- 改 id：`minecraft:scute` 是 1.21.1 已改名的废键（真实 id 是 `turtle_scute`）→ 删 scute、补 turtle_scute 140；
  海龟壳 = 5 鳞甲 → 700
- 同日追加（用户改口）：收藏品 / 战利品方向 → goat_horn 600、dragon_head 2000、sniffer_egg 1000、
  turtle_egg 150、armadillo_scute 140、wolf_armor 840、23 种 pottery_sherd 120、flow/guster 旗图 240、
  globe/piglin 旗图 120（药水的有害/中性效果权重在 PriceTable 里，不在本表）

用法：python apply_vanilla_gaps.py [prices.json] [--write]
"""
import json
import sys
from pathlib import Path

PRICES = Path(
    r"E:\Hermes_Program_WorkSpace\mcpack-dev\economy\src\main\resources\data\mcpack_economy\prices.json"
)

FIX_D171 = {
    "minecraft:rose_bush": 4,
    "minecraft:peony": 4,
    "minecraft:lilac": 4,
    "minecraft:sunflower": 4,
    "minecraft:wither_rose": 3,
    "minecraft:chipped_anvil": 1447,
    "minecraft:damaged_anvil": 724,
    "minecraft:cobweb": 12,
}

MUSIC_DISCS = [
    "11", "13", "blocks", "cat", "chirp", "creator", "creator_music_box", "far", "mall",
    "mellohi", "otherside", "pigstep", "precipice", "relic", "stal", "strad", "wait", "ward",
]

SHERDS = [
    "angler", "archer", "arms_up", "blade", "brewer", "burn", "danger", "explorer", "flow",
    "friend", "guster", "heart", "heartbreak", "howl", "miner", "mourner", "plenty", "prize",
    "scrape", "sheaf", "shelter", "skull", "snort",
]

# D-178 追加：收藏品 / 战利品方向（用户「可以考虑收藏品战利品方向价值，比如山羊角」）
FIX_COLLECT = {
    "minecraft:goat_horn": 600,
    "minecraft:dragon_head": 2000,
    "minecraft:sniffer_egg": 1000,
    "minecraft:turtle_egg": 150,
    "minecraft:armadillo_scute": 140,
    "minecraft:wolf_armor": 840,  # 6 个犰狳鳞甲（140×6）
    "minecraft:flow_banner_pattern": 240,
    "minecraft:guster_banner_pattern": 240,
    "minecraft:globe_banner_pattern": 120,
    "minecraft:piglin_banner_pattern": 120,
    **{f"minecraft:{s}_pottery_sherd": 120 for s in SHERDS},
}

FIX_D178 = {
    # 药水底价（效果加价由 PriceTable.potionValue 现算）
    "minecraft:potion": 3,
    "minecraft:splash_potion": 41,
    "minecraft:lingering_potion": 801,
    "minecraft:tipped_arrow": 106,
    # 锁链甲
    "minecraft:chainmail_helmet": 350,
    "minecraft:chainmail_chestplate": 420,
    "minecraft:chainmail_leggings": 408,
    "minecraft:chainmail_boots": 187,
    # 头颅
    "minecraft:skeleton_skull": 150,
    "minecraft:wither_skeleton_skull": 450,
    "minecraft:zombie_head": 120,
    "minecraft:creeper_head": 150,
    "minecraft:piglin_head": 150,
    # 海绵
    "minecraft:sponge": 200,
    "minecraft:wet_sponge": 197,
    # 试炼钥匙 / 不祥之瓶
    "minecraft:trial_key": 450,
    "minecraft:ominous_trial_key": 900,
    "minecraft:ominous_bottle": 200,
    # 海龟
    "minecraft:turtle_scute": 140,
    "minecraft:turtle_helmet": 700,
    **{f"minecraft:music_disc_{d}": 1620 for d in MUSIC_DISCS},
}

# 1.21.1 已改名的废键（D-156 清假键时漏掉的）
STALE_KEYS = ["minecraft:scute"]


def main() -> int:
    global PRICES
    args = [a for a in sys.argv[1:] if not a.startswith("--")]
    if args:
        PRICES = Path(args[0])
    write = "--write" in sys.argv

    p = json.loads(PRICES.read_text(encoding="utf-8"))
    removed = []
    for k in STALE_KEYS:
        if k in p:
            removed.append((k, p.pop(k)))
    added = []
    changed = []
    for k, v in {**FIX_D171, **FIX_D178, **FIX_COLLECT}.items():
        if k not in p:
            p[k] = v
            added.append((k, v))
        elif p[k] != v:
            changed.append((k, p[k], v))
            p[k] = v

    print(f"removed {len(removed)}, added {len(added)}, changed {len(changed)}; entries total {len(p)}")
    for k, v in removed:
        print(f"  - {k} (was {v})")
    for k, v in added:
        print(f"  + {k} = {v}")
    for k, old, new in changed:
        print(f"  ~ {k}: {old} -> {new}")

    if write:
        bak = PRICES.with_suffix(".json.bak-before-vanilla-gaps")
        if not bak.exists():
            bak.write_text(
                json.dumps(json.loads(PRICES.read_text(encoding="utf-8")), ensure_ascii=False, indent=1)
                + "\n",
                encoding="utf-8",
            )
        PRICES.write_text(
            json.dumps(p, ensure_ascii=False, indent=1, sort_keys=True) + "\n",
            encoding="utf-8",
        )
        print("written", PRICES)
    else:
        print("dry run (pass --write)")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
