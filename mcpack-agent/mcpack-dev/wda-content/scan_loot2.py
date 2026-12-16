"""WDA loot 表分析 v2：按结构归组所有 loot 表（chests/pots/spawners/archeology/旧 loot_tables）。

口径：
- items = 单次开箱的期望件数（rolls 期望 × 每 roll 期望件数，含 empty 权重）
- val   = 单次开箱的期望价值（prices.json 单位卖价；附魔/组件溢价不计）
- tag 条目无法定价 → 价值 0、件数按 1 计（保守）
"""
import json, zipfile
from collections import defaultdict, Counter

JAR = r"E:/Program Files/PCL2/.minecraft/versions/1.21.1-NeoForge_21.1.268/mods/DungeonsArise-1.21.1-2.1.68-release.jar"
PRICES = r"E:/Hermes_Program_WorkSpace/mcpack-agent/mcpack-dev/price-baseline/prices.json"
prices = json.load(open(PRICES, encoding='utf-8'))
if 'prices' in prices: prices = prices['prices']
z = zipfile.ZipFile(JAR)

def rng(v, d=1.0):
    if isinstance(v, (int, float)): return float(v), float(v)
    if isinstance(v, dict): return float(v.get('min', d)), float(v.get('max', d))
    return float(d), float(d)

def val(name):
    return float(prices.get(name, 0) or 0) if isinstance(name, str) else 0.0

def entry(e):
    lo, hi = 1.0, 1.0
    for f in (e.get('functions') or []):
        if f.get('function') == 'minecraft:set_count':
            lo, hi = rng(f.get('count'), 1)
    cnt = (lo + hi) / 2
    t = e.get('type'); nm = e.get('name')
    if t == 'minecraft:empty': return 0.0, 0.0, None
    if t == 'minecraft:item':
        v = val(nm); return v * cnt, cnt, (nm if v >= 3000 else None)
    if t == 'minecraft:tag': return 0.0, cnt, None
    if t in ('minecraft:group', 'minecraft:alternatives'):
        ch = e.get('children', [])
        if not ch: return 0.0, cnt, None
        vs = [entry(c) for c in ch]
        return sum(x[0] for x in vs) / len(vs) * cnt, cnt, next((x[2] for x in vs if x[2]), None)
    return 0.0, cnt, None

def table(path):
    d = json.loads(z.read(path))
    pools = d.get('pools', [])
    ei = ev = 0.0; best = 0.0; rares = Counter()
    for p in pools:
        rlo, rhi = rng(p.get('rolls'), 1)
        ents = p.get('entries', [])
        if not ents: continue
        wsum = sum(e.get('weight', 1) for e in ents)
        for e in ents:
            w = e.get('weight', 1) / wsum
            v, c, r = entry(e)
            ei += (rlo + rhi) / 2 * w * c
            ev += (rlo + rhi) / 2 * w * v
            best = max(best, v / max(c, 1e-9))
            if r: rares[r] += 1
    return {'pools': len(pools), 'items': round(ei, 1), 'val': round(ev),
            'best_unit': round(best), 'rares': dict(rares)}

GROUP_KINDS = ('loot_table', 'loot_tables', 'pots', 'spawners', 'archeology')
tables = {}
for n in z.namelist():
    if not n.endswith('.json') or not n.startswith('data/dungeons_arise/'): continue
    rel = n[len('data/dungeons_arise/'):]
    parts = rel.split('/')
    if not parts or parts[0] not in GROUP_KINDS: continue
    struct = parts[2] if len(parts) > 3 else '(通用)'
    try: st = table(n)
    except Exception as e: st = {'error': repr(e)}
    tables.setdefault(struct, {})['/'.join(parts[1:])] = st

scan = json.load(open('wda_scan.json', encoding='utf-8'))
out = {}
for s, t in tables.items():
    sc = scan.get(s, {})
    chests = sc.get('chests', {})
    inst = 0
    for k in t:
        base = k[:-5]
        for ck, cv in chests.items():
            if ck.endswith(base) or ck.endswith(base.split('/')[-1]):
                inst += cv
    out[s] = {'templates': sc.get('templates', 0), 'chest_total': sum(chests.values()),
              'chest_instances': inst, 'spawners': sc.get('spawners', {}),
              'entities': sc.get('entities', {}), 'tables': t}

json.dump(out, open('wda_loot.json', 'w', encoding='utf-8'), indent=1, ensure_ascii=False)

POOL = ['monastery', 'undead_pirate_ship', 'illager_corsair', 'wishing_well',
        'bandit_village', 'shiraz_palace', 'illager_campsite',
        'bandit_towers', 'thornborn_towers', 'foundry', 'mining_complex', 'plague_asylum', 'mechanical_nest']
print(f"{'struct':18s} {'tpl':>4s} {'chst':>5s} {'inst':>5s} {'spwn':>5s}  treasure-ish")
for s in POOL:
    r = out.get(s)
    if not r:
        print(f"{s:18s}  MISSING"); continue
    tre = {k: v for k, v in r['tables'].items() if any(x in k for x in ('treasure', 'elite', 'top', 'vault'))}
    ti = sum(v.get('items', 0) for v in tre.values())
    tv = sum(v.get('val', 0) for v in tre.values())
    mons = {k: v for k, v in r['spawners'].items() if not k.startswith('potential:')}
    print(f"{s:18s} {r['templates']:4d} {r['chest_total']:5d} {r['chest_instances']:5d} {len(mons):5d}  "
          f"{len(tre)}tbl {ti:.0f}it val{tv:.0f}  {list(mons)[:4]}")
