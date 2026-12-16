#!/usr/bin/env python3
"""Skyblock Builder 模板 (StructureTemplate .nbt) 的读/写小工具。

用法：
    python template.py inspect <file.nbt>            # 看尺寸/调色板/逐层剖面/生成方块位置
    python template.py demo <out.nbt>                # 生成一个 16x16 石英金块样例模板

为什么自己写：Structure Saver 靠游戏里点选，适合人做；要批量/版本化/由设计脚本生成时，
直接产出 .nbt 更快。格式就是 vanilla StructureTemplate：
    { size:[x,y,z], palette:[{Name,Properties?}], blocks:[{pos:[x,y,z],state:int,nbt?}],
      entities:[], DataVersion:int }
pos 是相对模板最小角的坐标，state 是 palette 下标。DataVersion 写旧值（2730）也能被
StructureTemplate.load 的 DataFixer 修上来，实测 1.21.1 正常。

注意：模板里不要放 skyblockbuilder:spawn_block —— 那个方块只在「保存」时用来记录出生点，
存进模板时会被替换成空气。出生点写在 config/skyblockbuilder/templates.json5 的
spawnPointReferences / 模板条的 spawns 里。
"""
import gzip
import struct
import sys

# ---------- NBT 读 ----------

class R:
    def __init__(s, b):
        s.b = b
        s.i = 0

    def u1(s):
        v = s.b[s.i]; s.i += 1; return v

    def i4(s):
        v = struct.unpack('>i', s.b[s.i:s.i + 4])[0]; s.i += 4; return v

    def i8(s):
        v = struct.unpack('>q', s.b[s.i:s.i + 8])[0]; s.i += 8; return v

    def s_(s):
        n = struct.unpack('>H', s.b[s.i:s.i + 2])[0]; s.i += 2
        v = s.b[s.i:s.i + n].decode('utf-8', 'replace'); s.i += n; return v


def _payload(r, t):
    if t == 1: v = struct.unpack('>b', r.b[r.i:r.i + 1])[0]; r.i += 1; return v
    if t == 2: v = struct.unpack('>h', r.b[r.i:r.i + 2])[0]; r.i += 2; return v
    if t == 3: return r.i4()
    if t == 4: return r.i8()
    if t == 5: v = struct.unpack('>f', r.b[r.i:r.i + 4])[0]; r.i += 4; return v
    if t == 6: v = struct.unpack('>d', r.b[r.i:r.i + 8])[0]; r.i += 8; return v
    if t == 7:
        n = r.i4(); r.i += n; return f"<byte[{n}]>"
    if t == 8: return r.s_()
    if t == 9:
        et = r.u1(); n = r.i4(); return [_payload(r, et) for _ in range(n)]
    if t == 10:
        d = {}
        while True:
            tt = r.u1()
            if tt == 0: return d
            key = r.s_()          # 必须先读名字再读值：d[key]=val 会先算右边
            d[key] = _payload(r, tt)
    if t == 11:
        n = r.i4(); return [r.i4() for _ in range(n)]
    if t == 12:
        n = r.i4(); return [r.i8() for _ in range(n)]
    raise ValueError(f"unknown tag {t}")


def read_nbt(path):
    b = gzip.open(path, 'rb').read()
    r = R(b)
    t = r.u1(); r.s_()
    return _payload(r, t)


# ---------- NBT 写 ----------

class W:
    def __init__(s):
        s.b = bytearray()

    def _tag(s, t):
        s.b += struct.pack('>b', t)

    def _str(s, v):
        e = v.encode('utf-8'); s.b += struct.pack('>H', len(e)); s.b += e

    def payload(s, t, v):
        if t == 1: s.b += struct.pack('>b', v)
        elif t == 3: s.b += struct.pack('>i', v)
        elif t == 8: s._str(v)
        elif t == 9:
            et, items = v
            s._tag(et); s.b += struct.pack('>i', len(items))
            for it in items:
                s.payload(et, it[1] if isinstance(it, tuple) else it)
        elif t == 10:
            for name, (tt, val) in v.items():
                s._tag(tt); s._str(name); s.payload(tt, val)
            s._tag(0)
        else:
            raise ValueError(f"unsupported tag {t}")

    def root(s, d):
        s._tag(10); s._str(""); s.payload(10, d)


def b(v): return (1, v)
def i(v): return (3, v)
def st(v): return (8, v)
def lst(et, items): return (9, (et, items))
def comp(d): return (10, d)


def write_structure(path, size, palette, blocks, data_version=2730):
    """palette: [{"Name": "minecraft:stone", "Properties": {...}}]
       blocks: [((x,y,z), palette_index)] 或 ((x,y,z), palette_index, block_entity_nbt_dict)"""
    blk = []
    for entry in blocks:
        p, idx = entry[0], entry[1]
        d = {"pos": lst(3, list(p)), "state": i(idx)}
        if len(entry) > 2 and entry[2]:
            d["nbt"] = comp(entry[2])
        blk.append(comp(d))
    pal = []
    for e in palette:
        d = {"Name": st(e["Name"])}
        if e.get("Properties"):
            d["Properties"] = comp({k: st(v) for k, v in e["Properties"].items()})
        pal.append(comp(d))
    root = {
        "size": lst(3, list(size)),
        "entities": lst(10, []),
        "blocks": lst(10, blk),
        "palette": lst(10, pal),
        "DataVersion": i(data_version),
    }
    w = W(); w.root(root)
    open(path, 'wb').write(gzip.compress(bytes(w.b)))


# ---------- 命令 ----------

def cmd_inspect(path):
    nbt = read_nbt(path)
    size = nbt["size"]
    pal = nbt.get("palette") or []
    blocks = nbt.get("blocks") or []
    print("size:", size, "DataVersion:", nbt.get("DataVersion"), "blocks:", len(blocks),
          "entities:", len(nbt.get("entities") or []))
    for idx, e in enumerate(pal):
        print(f"  [{idx}] {e.get('Name')} {e.get('Properties') or ''}")
    grid = {}
    for b in blocks:
        x, y, z = b["pos"]
        grid[(x, y, z)] = (pal[b["state"]].get("Name") or "?")
    # 每个名字一个字母，画剖面
    names = sorted({v for v in grid.values()})
    letters = {n: (chr(ord('A') + k) if k < 26 else chr(ord('a') + k - 26)) for k, n in enumerate(names)}
    print("legend:", ", ".join(f"{letters[n]}={n}" for n in names))
    for y in range(size[1]):
        layer = [(x, y, z) for (x, yy, z) in grid if yy == y]
        if not layer:
            continue
        print(f"---- y={y}  ({len(layer)} blocks)")
        for z in range(size[2]):
            row = ""
            for x in range(size[0]):
                v = grid.get((x, y, z))
                row += ("." if v is None else letters[v])
            print("   ", row)
    spawns = [p for p in grid if "spawn_block" in grid[p]]
    if spawns:
        print("spawn_block at:", spawns)


def cmd_demo(path):
    size = 16
    palette = [{"Name": "minecraft:polished_andesite"}, {"Name": "minecraft:gold_block"}]
    blocks = []
    for x in range(size):
        for z in range(size):
            blocks.append(((x, 0, z), 0))
    for x in range(7, 10):
        for z in range(7, 10):
            blocks.append(((x, 1, z), 1))
    write_structure(path, (size, 2, size), palette, blocks)
    print("wrote", path, "blocks:", len(blocks))


if __name__ == '__main__':
    if len(sys.argv) != 3 or sys.argv[1] not in ('inspect', 'demo'):
        print(__doc__)
        sys.exit(1)
    {'inspect': cmd_inspect, 'demo': cmd_demo}[sys.argv[1]](sys.argv[2])
