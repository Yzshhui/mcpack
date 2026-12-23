#!/usr/bin/env python3
"""价目表审计（2026-12-23，D-243）。

读当前 prices.json + 实例 jar 里的配方/tag，找三类问题：
  1. 配方倒挂：把原料按 0.9 卖掉 < 把产物按 0.9 卖掉（能靠合成印钱），或反过来亏得离谱。
  2. 取整压平：几件不同的入门物品都被 ceil 压成同一个整数价（木板 / 台阶 / 木棍全 1 这种）。
  3. 食物：饱食度分 N=2×饥饿+4×饱和 与「原料 + 燃料」差太大（生土豆 5 / 烤土豆 34 这种）。
用法：python audit_prices.py [--mods 目录] [--json 输出]
"""
import json
import math
import sys
import zipfile
from pricelib import load_pack, tag_members
from collections import defaultdict
from pathlib import Path

ROOT = Path(__file__).resolve().parent
PRICES = Path(r"E:\Hermes_Program_WorkSpace\mcpack-dev\economy\src\main\resources\data\mcpack_economy\prices.json")
MODS = Path(r"E:\Program Files\PCL2\.minecraft\versions\1.21.1-NeoForge_21.1.268\mods")
CLIENT = Path(r"E:\Program Files\PCL2\.minecraft\libraries\net\minecraft\client\1.21.1-20240808.144430\client-1.21.1-20240808.144430-extra.jar")

# 1.21 原版 40 种食物的 (饥饿, 饱和)（wiki 数据）
FOOD = {
    'apple': (4, 2.4), 'baked_potato': (5, 6.0), 'beef': (3, 1.8), 'beetroot': (1, 1.2),
    'beetroot_soup': (6, 7.2), 'bread': (5, 6.0), 'carrot': (3, 3.6), 'chicken': (2, 1.2),
    'chorus_fruit': (4, 2.4), 'cod': (2, 0.4), 'cooked_beef': (8, 12.8), 'cooked_chicken': (6, 7.2),
    'cooked_cod': (5, 6.0), 'cooked_mutton': (6, 9.6), 'cooked_porkchop': (8, 12.8),
    'cooked_rabbit': (5, 6.0), 'cooked_salmon': (6, 9.6), 'cookie': (2, 0.4), 'dried_kelp': (1, 0.6),
    'glow_berries': (2, 0.4), 'golden_carrot': (6, 14.4), 'golden_apple': (4, 9.6),
    'honey_bottle': (6, 1.2), 'melon_slice': (2, 1.2), 'mushroom_stew': (6, 7.2), 'mutton': (2, 1.2),
    'poisonous_potato': (2, 0.4), 'porkchop': (3, 1.8), 'potato': (1, 0.6), 'pumpkin_pie': (8, 4.8),
    'rabbit': (3, 1.8), 'rabbit_stew': (10, 12.0), 'rotten_flesh': (4, 0.8), 'salmon': (2, 0.4),
    'sweet_berries': (2, 0.4), 'bread_x': (0, 0),
}

WILD = {}






def main():
    prices = json.loads(PRICES.read_text(encoding='utf-8'))
    jars = [CLIENT] + sorted(MODS.glob('*.jar'))
    recipes, tags = load_pack(jars)
    print(f'recipes {len(recipes)} tags {len(tags)} mods {len(jars)}')

    def price(item):
        if item in prices:
            return float(prices[item])
        for k, v in prices.items():
            if '*' in k:
                pass
        return 0.0

    def ing_value(spec):
        if isinstance(spec, str):
            if spec.startswith('#'):
                vals = [price(m) for m in tag_members(tags, spec)]
                vals = [v for v in vals if v > 0]
                return min(vals) if vals else 0.0
            return price(spec)
        if isinstance(spec, list):
            vals = [ing_value(o) for o in spec]
            vals = [v for v in vals if v > 0]
            return min(vals) if vals else 0.0
        if isinstance(spec, dict):
            if 'item' in spec:
                return price(spec['item'])
            if 'tag' in spec:
                return ing_value('#' + spec['tag'])
            if 'items' in spec:
                return ing_value(list(spec['items']))
        return 0.0

    rows = []
    for (ns, rel), rec in recipes.items():
        rtype = str(rec.get('type', '')).split(':')[-1]
        out = rec.get('result')
        if not isinstance(out, dict):
            continue
        oid = out.get('item') or out.get('id')
        cnt = out.get('count', 1)
        if not oid or oid.split(':')[0] != 'minecraft':
            continue
        if rtype == 'crafting_shaped':
            key = rec.get('key', {})
            ings = [key.get(c) for ch in rec.get('pattern', []) for c in ch if c != ' ']
        elif rtype in ('crafting_shapeless', 'crafting_transmute', 'crafting_dye'):
            ings = rec.get('ingredients', [])
        elif rtype in ('smelting', 'blasting', 'smoking', 'campfire_cooking', 'stonecutting'):
            ings = [rec.get('ingredient')]
        elif rtype == 'smithing_transform':
            ings = [rec.get('template'), rec.get('base'), rec.get('addition')]
        else:
            continue
        ings = [i for i in ings if i is not None]
        if not ings:
            continue
        vals = [ing_value(i) for i in ings]
        if any(v <= 0 for v in vals):
            continue
        incost = sum(vals)
        op = price(oid)
        if op <= 0:
            continue
        outval = op * cnt
        rows.append({
            'recipe': f'{ns}:{rel}', 'type': rtype, 'out': oid, 'count': cnt,
            'in_cost': round(incost, 2), 'out_value': round(outval, 2),
            'ratio': round(outval / incost, 3),
        })

    # ---- 1. 配方倒挂 ----
    arb = sorted([r for r in rows if r['ratio'] > 1.08], key=lambda r: -r['ratio'])
    loss = sorted([r for r in rows if r['ratio'] < 0.55], key=lambda r: r['ratio'])
    print(f'\n== 1a 配方印钱（产物价值/原料价值 > 1.08）：{len(arb)} 条')
    for r in arb[:60]:
        print(f"  +{r['ratio']:.2f}  {r['out']} x{r['count']}={r['out_value']}  <-  {r['in_cost']}  [{r['type']}] {r['recipe']}")
    print(f'\n== 1b 配方血亏（产物价值/原料价值 < 0.55）：{len(loss)} 条')
    for r in loss[:40]:
        print(f"  {r['ratio']:.2f}  {r['out']} x{r['count']}={r['out_value']}  <-  {r['in_cost']}  [{r['type']}] {r['recipe']}")

    # ---- 2. 取整压平 ----
    by_val = defaultdict(list)
    for k, v in prices.items():
        if k.startswith('minecraft:') and isinstance(v, int):
            by_val[v].append(k.split(':', 1)[1])
    print('\n== 2 低价扎堆（同一整数价上的物品数，看 ceil 压平）')
    for v in sorted(by_val):
        if v <= 6 and len(by_val[v]) >= 4:
            print(f'  {v}: {len(by_val[v])} 项 -> {by_val[v][:30]}')

    # ---- 3. 食物 ----
    print('\n== 3 食物：N 分 vs 表价')
    for name, (h, s) in sorted(FOOD.items()):
        if name == 'bread_x':
            continue
        n = 2 * h + 4 * s
        p = price('minecraft:' + name)
        print(f'  {name:20s} N={n:6.1f}  表={p:7.1f}  比={p and round(p / max(n, .01), 2)}')

    out = {'arbitrage': arb, 'loss': loss, 'recipes': rows}
    dest = Path(sys.argv[sys.argv.index('--json') + 1]) if '--json' in sys.argv else ROOT / 'audit-report.json'
    dest.write_text(json.dumps(out, ensure_ascii=False, indent=1), encoding='utf-8')
    print('\nwritten', dest)


if __name__ == '__main__':
    main()
