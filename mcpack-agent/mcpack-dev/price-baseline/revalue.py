#!/usr/bin/env python3
"""价目表「小数一致化」提案（2026-12-23，D-243）。

跟 audit_prices.py 同一套配方/tag 加载，但用**小数**复算：
  - 燃料费 = 煤 19 ÷ 8 = 2.375（一次烧制）
  - 配方价 = (Σ 原料价值 + 燃料) / 产出数 × 折扣系数（多材料 1.02 / 1.05）
  - 有配方的物品 = min(所有配方)；无配方的 = 沿用现价（锚点）
只出提案清单，不改文件。用法：python revalue.py [--only minecraft] [--out report.tsv]
"""
import json
import sys
import zipfile
from pricelib import load_pack, tag_members
from pathlib import Path

ROOT = Path(__file__).resolve().parent
PRICES = Path(r"E:\Hermes_Program_WorkSpace\mcpack-dev\economy\src\main\resources\data\mcpack_economy\prices.json")
MODS = Path(r"E:\Program Files\PCL2\.minecraft\versions\1.21.1-NeoForge_21.1.268\mods")
CLIENT = Path(r"E:\Program Files\PCL2\.minecraft\libraries\net\minecraft\client\1.21.1-20240808.144430\client-1.21.1-20240808.144430-extra.jar")
FUEL = 19.0 / 8.0

# 锚点：这些物品的价值不跟配方走（矿石/锭/宝石/奇半点位，来自 LootRun 锚 + 历次已定）
# 值 = None 表示「沿用现价」；写数字 = 强制锚值。
ANCHORS = {k: None for k in [
    'minecraft:netherite_scrap', 'minecraft:ancient_debris', 'minecraft:raw_gold', 'minecraft:raw_iron',
    'minecraft:raw_copper', 'minecraft:diamond', 'minecraft:emerald', 'minecraft:gold_ingot',
    'minecraft:iron_ingot', 'minecraft:copper_ingot', 'minecraft:redstone', 'minecraft:lapis_lazuli',
    'minecraft:coal', 'minecraft:charcoal', 'minecraft:quartz', 'minecraft:flint', 'minecraft:clay_ball',
    'minecraft:glowstone_dust', 'minecraft:honeycomb', 'minecraft:amethyst_shard', 'minecraft:prismarine_shard',
    'minecraft:prismarine_crystals', 'minecraft:echo_shard', 'minecraft:disc_fragment_5',
    'minecraft:iron_nugget', 'minecraft:gold_nugget', 'minecraft:netherite_ingot',
    # 作物/天然产物（无配方，靠产出链定锚）
    'minecraft:wheat_seeds', 'minecraft:beetroot_seeds', 'minecraft:melon_seeds', 'minecraft:pumpkin_seeds',
    'minecraft:torchflower_seeds', 'minecraft:wheat', 'minecraft:sugar_cane', 'minecraft:sugar',
    'minecraft:egg', 'minecraft:cocoa_beans', 'minecraft:honey_bottle', 'minecraft:spider_eye',
    'minecraft:pufferfish', 'minecraft:tropical_fish', 'minecraft:ink_sac', 'minecraft:glow_ink_sac',
]}
# 生食材：1×饥饿 + 2×饱和（饱食度权重减半）；熟食/合成食物按配方走
ANCHORS.update({
    'minecraft:potato': 2.2, 'minecraft:carrot': 10.2, 'minecraft:beetroot': 3.4,
    'minecraft:beef': 6.6, 'minecraft:chicken': 4.4, 'minecraft:porkchop': 6.6, 'minecraft:mutton': 4.4,
    'minecraft:rabbit': 6.6, 'minecraft:cod': 2.8, 'minecraft:salmon': 2.8,
    'minecraft:apple': 8.8, 'minecraft:melon_slice': 4.4, 'minecraft:sweet_berries': 2.8,
    'minecraft:glow_berries': 2.8, 'minecraft:chorus_fruit': 8.8, 'minecraft:dried_kelp': 2.2,
    'minecraft:rotten_flesh': 5.6, 'minecraft:poisonous_potato': 2.8,
})

LEAF_PREFIX = ('minecraft:oak_leaves',)
PROCESS_MULT = {'crafting_shaped': 1.0, 'crafting_shapeless': 1.0, 'smelting': 1.0, 'blasting': 1.0,
                'smoking': 1.0, 'campfire_cooking': 1.0, 'crafting_transmute': 1.0, 'crafting_dye': 1.0}






def main():
    only = 'minecraft'
    if '--only' in sys.argv:
        only = sys.argv[sys.argv.index('--only') + 1]
    current = {k: float(v) for k, v in json.loads(PRICES.read_text(encoding='utf-8')).items()}
    jars = [CLIENT] + sorted(MODS.glob('*.jar'))
    recipes, tags = load_pack(jars)

    by_out = {}
    for (ns, rel), rec in recipes.items():
        out = rec.get('result')
        if not isinstance(out, dict):
            continue
        oid = out.get('item') or out.get('id')
        if oid:
            by_out.setdefault(oid, []).append((ns, rel, rec))

    memo = {}
    DESC = {}

    def ing_val(spec, depth):
        if isinstance(spec, str):
            if spec.startswith('#'):
                vals = [value(m, depth + 1) for m in tag_members(tags, spec)]
                vals = [v for v in vals if v > 0]
                return min(vals) if vals else 0.0
            return value(spec, depth + 1)
        if isinstance(spec, list):
            vals = [ing_val(o, depth) for o in spec]
            vals = [v for v in vals if v > 0]
            return min(vals) if vals else 0.0
        if isinstance(spec, dict):
            if 'item' in spec:
                return value(spec['item'], depth + 1)
            if 'tag' in spec:
                return ing_val('#' + spec['tag'], depth + 1)
            if 'items' in spec:
                return ing_val(list(spec['items']), depth)
        return 0.0

    def spec_name(spec):
        if isinstance(spec, str):
            return spec
        if isinstance(spec, list):
            return '|'.join(spec_name(o) for o in spec)
        if isinstance(spec, dict):
            if 'item' in spec:
                return spec['item']
            if 'tag' in spec:
                return '#' + spec['tag']
            if 'items' in spec:
                return '|'.join(spec_name(o) for o in spec['items'])
        return '?'

    def recipe_val(oid, depth):
        best = None
        best_desc = ''
        for ns, rel, rec in by_out.get(oid, []):
            rtype = str(rec.get('type', '')).split(':')[-1]
            if rtype in ('crafting_shaped',):
                key = rec.get('key', {})
                ings = [key.get(c) for ch in rec.get('pattern', []) for c in ch if c != ' ']
            elif rtype in ('crafting_shapeless', 'crafting_transmute', 'crafting_dye'):
                ings = rec.get('ingredients', [])
            elif rtype in ('smelting', 'blasting', 'smoking'):
                ings = [rec.get('ingredient')]
            elif rtype == 'campfire_cooking':
                ings = [rec.get('ingredient')]
            elif rtype == 'stonecutting':
                ings = [rec.get('ingredient')]
            elif rtype == 'smithing_transform':
                ings = [rec.get('template'), rec.get('base'), rec.get('addition')]
            else:
                continue
            ings = [i for i in ings if i is not None]
            if not ings:
                continue
            vals = [ing_val(i, depth) for i in ings]
            if any(v <= 0 for v in vals):
                continue
            total = sum(vals)
            if rtype in ('smelting', 'blasting', 'smoking', 'campfire_cooking'):
                total += FUEL
            distinct = len({json.dumps(i, sort_keys=True) for i in ings})
            mult = 1.02 if distinct >= 3 else 1.0
            out = rec.get('result')
            cnt = max(1, int(out.get('count', 1)))
            v = round(total * mult / cnt, 2)
            if v > 0 and (best is None or v < best):
                best = v
                best_desc = f"{rtype} {'+'.join(spec_name(i) for i in ings)} -> x{cnt}"
        DESC[oid] = best_desc
        return best

    def value(oid, depth=0):
        if oid in memo:
            return memo[oid]
        if oid in ANCHORS:
            v = ANCHORS[oid]
            if v is None:
                v = current.get(oid, 0.0)
            memo[oid] = float(v)
            return float(v)
        if oid.endswith('_leaves') or oid.endswith('_sapling'):
            memo[oid] = 0.0
            return 0.0
        if depth > 10:
            return current.get(oid, 0.0)
        memo[oid] = -1.0  # cycle guard
        rv = recipe_val(oid, depth)
        cur = current.get(oid)
        if rv is None:
            ans = cur if cur is not None else 0.0
        elif cur is None:
            ans = rv
        else:
            ans = min(cur, rv)   # 只往下修：配方比现价便宜才改（杀掉合成印钱），不抬价
        memo[oid] = ans
        return ans

    rows = []
    for oid, cur in current.items():
        if not oid.startswith(only + ':'):
            continue
        if '*' in oid or '/' in oid:
            continue
        new = value(oid)
        if new is None:
            new = cur
        if abs(new - cur) >= 0.005:
            rows.append((oid, cur, new, round(new / cur, 2) if cur else 0))
    rows.sort(key=lambda r: -abs(r[3] - 1) if r[3] else 0)
    print(f'diffs {len(rows)} / {sum(1 for k in current if k.startswith(only + ":"))}')
    for oid, cur, new, ratio in rows[:80]:
        print(f'  {oid:45s} {cur:>9} -> {new:>9}  x{ratio}')
    out = Path(sys.argv[sys.argv.index('--out') + 1]) if '--out' in sys.argv else ROOT / 'revalue-report.tsv'
    out.write_text('\n'.join(f'{o}\t{c}\t{n}\t{r}\t{DESC.get(o, "")}' for o, c, n, r in rows), encoding='utf-8')
    print('written', out)


if __name__ == '__main__':
    main()
