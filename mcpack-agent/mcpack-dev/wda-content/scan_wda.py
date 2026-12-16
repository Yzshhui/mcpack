"""WDA jar 结构内容扫描：箱子/loot表/刷怪笼/实体。

模板池总和 != 单局实际数量，只作相对量对比。
"""
import gzip, io, json, struct, zipfile, collections, sys

JAR = r"E:/Program Files/PCL2/.minecraft/versions/1.21.1-NeoForge_21.1.268/mods/DungeonsArise-1.21.1-2.1.68-release.jar"

# --- 最小 NBT reader ---
class R:
    def __init__(self, b):
        self.b = b; self.i = 0
    def u1(self):
        v = self.b[self.i]; self.i += 1; return v
    def i1(self):
        v = struct.unpack_from('>b', self.b, self.i)[0]; self.i += 1; return v
    def i2(self):
        v = struct.unpack_from('>h', self.b, self.i)[0]; self.i += 2; return v
    def u2(self):
        v = struct.unpack_from('>H', self.b, self.i)[0]; self.i += 2; return v
    def i4(self):
        v = struct.unpack_from('>i', self.b, self.i)[0]; self.i += 4; return v
    def i8(self):
        v = struct.unpack_from('>q', self.b, self.i)[0]; self.i += 8; return v
    def f4(self):
        v = struct.unpack_from('>f', self.b, self.i)[0]; self.i += 4; return v
    def f8(self):
        v = struct.unpack_from('>d', self.b, self.i)[0]; self.i += 8; return v
    def s(self):
        n = self.u2(); v = self.b[self.i:self.i+n].decode('utf-8', 'replace'); self.i += n; return v

def payload(r, t):
    if t == 1: return r.i1()
    if t == 2: return r.i2()
    if t == 3: return r.i4()
    if t == 4: return r.i8()
    if t == 5: return r.f4()
    if t == 6: return r.f8()
    if t == 7:
        n = r.i4(); v = bytes(r.b[r.i:r.i+n]); r.i += n; return v
    if t == 8: return r.s()
    if t == 9:
        et = r.u1(); n = r.i4()
        return [payload(r, et) for _ in range(n)]
    if t == 10:
        d = {}
        while True:
            tt = r.u1()
            if tt == 0: return d
            k = r.s()
            d[k] = payload(r, tt)
    if t == 11:
        n = r.i4(); return [r.i4() for _ in range(n)]
    if t == 12:
        n = r.i4(); return [r.i8() for _ in range(n)]
    raise ValueError('tag %d' % t)

def parse(raw):
    if raw[:2] == b'\x1f\x8b':
        raw = gzip.decompress(raw)
    r = R(raw)
    if r.u1() != 10: raise ValueError('root not compound')
    r.s()
    return payload(r, 10)

CONTAINER = {'minecraft:chest', 'minecraft:barrel', 'minecraft:shulker_box',
             'minecraft:trapped_chest', 'minecraft:dispenser', 'minecraft:dropper',
             'minecraft:hopper', 'minecraft:brewing_stand'}
BENAMED = {'Chest', 'Barrel', 'ShulkerBox', 'TrappedChest', 'Dispenser', 'Dropper', 'Hopper', 'BrewingStand'}

def be_id(be):
    i = be.get('id') or be.get('id ')
    if isinstance(i, str):
        return i if ':' in i else 'minecraft:' + i
    return i

def scan(z):
    out = {}
    for n in z.namelist():
        if not (n.startswith('data/dungeons_arise/structure/') and n.endswith('.nbt')):
            continue
        parts = n.split('/')
        struct = parts[3]
        try:
            d = parse(z.read(n))
        except Exception as e:
            out.setdefault(struct, {}).setdefault('errors', []).append(n + ': ' + repr(e))
            continue
        rec = out.setdefault(struct, {'templates': 0, 'chests': collections.Counter(),
                                     'spawners': collections.Counter(), 'entities': collections.Counter(),
                                     'blocks_with_nothing': 0})
        rec['templates'] += 1
        for blk in d.get('blocks', []):
            be = blk.get('nbt')
            if not isinstance(be, dict):
                continue
            bid = be_id(be)
            lt = be.get('LootTable')
            if isinstance(lt, str) and lt:
                rec['chests'][lt] += 1
            elif bid and bid.split(':')[-1].capitalize() in BENAMED:
                rec['blocks_with_nothing'] += 1
            if bid == 'minecraft:mob_spawner':
                sd = be.get('SpawnData') or {}
                ent = (sd.get('entity') or {})
                eid = ent.get('id') if isinstance(ent, dict) else None
                rec['spawners'][eid or 'unknown'] += 1
                for p in (be.get('SpawnPotentials') or []):
                    e2 = (p.get('data') or {}).get('entity') or {}
                    rec['spawners']['potential:' + str(e2.get('id'))] += 1
        for e in d.get('entities', []):
            eid = e.get('id') or (e.get('nbt') or {}).get('id')
            if isinstance(eid, str):
                rec['entities'][eid] += 1
    return out

if __name__ == '__main__':
    z = zipfile.ZipFile(JAR)
    res = scan(z)
    for k, v in res.items():
        v['chests'] = dict(v['chests']); v['spawners'] = dict(v['spawners']); v['entities'] = dict(v['entities'])
    dest = sys.argv[1] if len(sys.argv) > 1 else 'wda_scan.json'
    with open(dest, 'w', encoding='utf-8') as f:
        json.dump(res, f, indent=1, ensure_ascii=False)
    print('structs', len(res), '->', dest)
    for k in sorted(res):
        v = res[k]
        print(f"{k:24s} tpl={v['templates']:3d} chests={sum(v['chests'].values()):3d} "
              f"spawners={sum(v['spawners'].values()):3d} ents={sum(v['entities'].values()):3d}")
