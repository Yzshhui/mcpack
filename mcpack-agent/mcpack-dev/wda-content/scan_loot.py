"""WDA loot 表分析：每结构的箱子产出（件数 / 价值估算 / 稀有货清单）。

价值用 mcpack-dev/price-baseline/prices.json（离线锚点+配方推导，vanilla）。
附魔溢价、组件溢价都不算 —— 数字只用于横向比较，不是商店定价。
"""
import json, zipfile, statistics, sys
from collections import defaultdict, Counter

JAR = r"E:/Program Files/PCL2/.minecraft/versions/1.21.1-NeoForge_21.1.268/mods/DungeonsArise-1.21.1-2.1.68-release.jar"
PRICES = r"E:/Hermes_Program_WorkSpace/mcpack-agent/mcpack-dev/price-baseline/prices.json"

prices = json.load(open(PRICES, encoding='utf-8'))
if 'prices' in prices:
    prices = prices['prices']
print('# price entries', len(prices), file=sys.stderr)

z = zipfile.ZipFile(JAR)
LTP = 'data/dungeons_arise/loot_table/'

def load(p):
    return json.loads(z.read(p))

def rng(v, default=1.0):
    if isinstance(v, (int, float)): return float(v), float(v)
    if isinstance(v, dict): return float(v.get('min', default)), float(v.get('max', default))
    return float(default), float(default)

def val(name):
    if not isinstance(name, str): return 0.0
    return float(prices.get(name, 0) or 0)

def entry_value(e):
    """单次抽中该 entry 的价值期望（含 set_count 期望、tag 取均值）。"""
    t = e.get('type')
    lo, hi = 1.0, 1.0
    for f in (e.get('functions') or []):
        if f.get('function') == 'minecraft:set_count':
            lo, hi = rng(f.get('count'), 1)
        # 其它函数不改变价值估算（附魔/组件溢价不计）
    cnt = (lo + hi) / 2
    items = []
    if t == 'minecraft:empty':
        return 0.0, cnt
    if t == 'minecraft:item':
        items = [e.get('name')]
    elif t == 'minecraft:tag':
        items = [e.get('name')]  # tag 无展开时按名字查不到价 → 0
    elif t in ('minecraft:group', 'minecraft:alternatives'):
        vals = [entry_value(c) for c in e.get('children', [])]
        if not vals: return 0.0, cnt
        v = sum(x[0] for x in vals) / len(vals)
        return v, cnt
    elif t == 'minecraft:loot_table':
        return 0.0, cnt
    v = sum(val(i) for i in items) / max(1, len(items))
    return v, cnt

def table_stats(path):
    d = load(path)
    pools = d.get('pools', [])
    n = len(pools)
    exp_items = 0.0
    exp_val = 0.0
    best_single = 0.0
    rares = Counter()
    for p in pools:
        rlo, rhi = rng(p.get('rolls'), 1)
        entries = p.get('entries', [])
        if not entries: continue
        wsum = sum(e.get('weight', 1) for e in entries)
        ev_per_roll = 0.0
        it_per_roll = 0.0
        for e in entries:
            w = e.get('weight', 1) / wsum
            v, c = entry_value(e)
            ev_per_roll += w * v * c
            it_per_roll += w * c
            nm = e.get('name')
            if nm and v >= 3000:
                rares[nm] += 1
            if e.get('type') == 'minecraft:group' or e.get('type') == 'minecraft:alternatives':
                pass
        exp_items += (rlo + rhi) / 2 * it_per_roll
        exp_val += (rlo + rhi) / 2 * ev_per_roll
        best_single = max(best_single, max((entry_value(e)[0] for e in entries), default=0))
    return {'pools': n, 'exp_items': round(exp_items, 2), 'exp_val': round(exp_val, 1),
            'best_single': round(best_single, 1), 'rares': dict(rares)}

tables = {}
for n in z.namelist():
    if n.startswith(LTP) and n.endswith('.json'):
        try: tables[n] = table_stats(n)
        except Exception as e: tables[n] = {'error': repr(e)}

# 按结构归组
by_struct = defaultdict(list)
for n, st in tables.items():
    rel = n[len(LTP):]  # chests/<struct>/<table>.json
    parts = rel.split('/')
    if len(parts) >= 3:
        by_struct[parts[1]].append((n, st))
    elif len(parts) == 2:
        by_struct['(通用)'].append((n, st))

scan = json.load(open('wda_scan.json', encoding='utf-8'))

out = {}
for s in sorted(by_struct):
    rec = {'tables': {}, 'chest_instances_per_table': {}}
    sc = scan.get(s, {})
    chests = sc.get('chests', {})
    for n, st in sorted(by_struct[s]):
        key = n[len(LTP):]
        rec['tables'][key] = st
        # 模板里引用的次数
        ref = chests.get('dungeons_arise:chests/' + key.split('chests/', 1)[-1][:-5]) or chests.get(n[:-5].replace('loot_table/', '')) or 0
        rec['chest_instances_per_table'][key] = ref
    rec['templates'] = sc.get('templates', 0)
    rec['chest_total'] = sum(chests.values())
    rec['spawners'] = sc.get('spawners', {})
    rec['entities'] = sc.get('entities', {})
    out[s] = rec

json.dump(out, open('wda_loot.json', 'w', encoding='utf-8'), indent=1, ensure_ascii=False)

# 打印聚焦：D-034 池子里 13 个已实测结构
FOCUS = ['monastery','undead_pirate_ship','illager_corsair','wishing_well',
         'bandit_village','shiraz_palace','illager_campsite',
         'bandit_towers','thornborn_towers','foundry','mining_complex','plague_asylum','mechanical_nest']
for s in FOCUS:
    r = out.get(s)
    if not r: print('MISSING', s); continue
    print(f"\n### {s}  tpl={r['templates']} chestTotal={r['chest_total']} spawners={sum(r['spawners'].values())}")
    sp = {k: v for k, v in r['spawners'].items() if not k.startswith('potential:')}
    print('  spawners:', sp or '-')
    for k, st in r['tables'].items():
        if 'error' in st: print('  ERR', k, st); continue
        print(f"  {k:52s} pools={st['pools']:2d} items={st['exp_items']:5.1f} val={st['exp_val']:8.0f} best={st['best_single']:7.0f} rares={list(st['rares'])[:5]}")
