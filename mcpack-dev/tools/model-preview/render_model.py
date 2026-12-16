# -*- coding: utf-8 -*-
"""Isometric-ish preview renderer for MC JSON block/item element models (PIL only)."""
import json, math, re, sys, zipfile
from PIL import Image

JAR = r"E:/Program Files/PCL2/.minecraft/versions/1.21.1-NeoForge_21.1.268/1.21.1-NeoForge_21.1.268.jar"
ASSETS = r"E:/Hermes_Program_WorkSpace/mcpack-dev/economy/src/main/resources/assets"
_zf = zipfile.ZipFile(JAR)
_tex_cache = {}

FACES = ("north", "south", "east", "west", "up", "down")


def load_texture(ref):
    # ref like "minecraft:block/cut_copper" or "mcpack_economy:block/x"
    ns, path = ref.split(":", 1)
    if ns == "minecraft":
        data = _zf.read("assets/minecraft/textures/%s.png" % path)
        import io
        im = Image.open(io.BytesIO(data)).convert("RGBA")
    else:
        im = Image.open("%s/%s/textures/%s.png" % (ASSETS, ns, path)).convert("RGBA")
    if im.size != (16, 16):
        im = im.resize((16, 16), Image.NEAREST)
    return im


def tex_of(ref):
    if ref not in _tex_cache:
        _tex_cache[ref] = load_texture(ref)
    return _tex_cache[ref]


def face_quad(fname, x0, y0, z0, x1, y1, z1, uv):
    if fname == "north":  # at z0, viewed from -z: right is -x
        TL = (x1, y1, z0); TR = (x0, y1, z0); BR = (x0, y0, z0); BL = (x1, y0, z0)
        auto = (16 - x1, 16 - y1, 16 - x0, 16 - y0)
    elif fname == "south":  # at z1, viewed from +z: right is +x
        TL = (x0, y1, z1); TR = (x1, y1, z1); BR = (x1, y0, z1); BL = (x0, y0, z1)
        auto = (x0, 16 - y1, x1, 16 - y0)
    elif fname == "east":  # at x1, viewed from +x: right is -z
        TL = (x1, y1, z1); TR = (x1, y1, z0); BR = (x1, y0, z0); BL = (x1, y0, z1)
        auto = (16 - z1, 16 - y1, 16 - z0, 16 - y0)
    elif fname == "west":  # at x0, viewed from -x: right is +z
        TL = (x0, y1, z0); TR = (x0, y1, z1); BR = (x0, y0, z1); BL = (x0, y0, z0)
        auto = (z0, 16 - y1, z1, 16 - y0)
    elif fname == "up":  # at y1, viewed from above: north up -> z0 top
        TL = (x0, y1, z0); TR = (x1, y1, z0); BR = (x1, y1, z1); BL = (x0, y1, z1)
        auto = (x0, z0, x1, z1)
    elif fname == "down":
        TL = (x0, y0, z1); TR = (x1, y0, z1); BR = (x1, y0, z0); BL = (x0, y0, z0)
        auto = (x0, 16 - z1, x1, 16 - z0)
    else:
        raise ValueError(fname)
    if uv is not None:
        auto = tuple(uv)
    u1, v1, u2, v2 = auto
    uvq = [(u1, v1), (u2, v1), (u2, v2), (u1, v2)]
    return [(TL, uvq[0]), (TR, uvq[1]), (BR, uvq[2]), (BL, uvq[3])]


def rot_mat(axis, deg):
    a = math.radians(deg)
    c, s = math.cos(a), math.sin(a)
    if axis == "x":
        return [[1, 0, 0], [0, c, -s], [0, s, c]]
    if axis == "y":
        return [[c, 0, s], [0, 1, 0], [-s, 0, c]]
    return [[c, -s, 0], [s, c, 0], [0, 0, 1]]


def matmul(a, b):
    return [[sum(a[i][k] * b[k][j] for k in range(3)) for j in range(3)] for i in range(3)]


def apply(m, p):
    return (m[0][0] * p[0] + m[0][1] * p[1] + m[0][2] * p[2],
            m[1][0] * p[0] + m[1][1] * p[1] + m[1][2] * p[2],
            m[2][0] * p[0] + m[2][1] * p[1] + m[2][2] * p[2])


SHADE = {"up": 1.0, "down": 0.45, "north": 0.86, "south": 0.62, "east": 0.72, "west": 0.72}
NORMAL = {"up": (0, 1, 0), "down": (0, -1, 0), "north": (0, 0, -1), "south": (0, 0, 1),
          "east": (1, 0, 0), "west": (-1, 0, 0)}


def collect(model_path, textures_root=None):
    with open(model_path, encoding="utf-8") as f:
        model = json.load(f)
    textures = dict(model.get("textures", {}))
    quads = []
    for el in model["elements"]:
        x0, y0, z0 = el["from"]
        x1, y1, z1 = el["to"]
        rot = el.get("rotation")
        origin = rot["origin"] if rot else (8, 8, 8)
        R = None
        if rot:
            R = rot_mat(rot["axis"], rot["angle"])  # MC rotates clockwise when negative; sign cosmetic here
        for fname, fdef in el["faces"].items():
            tref = fdef["texture"]
            if tref.startswith("#"):
                tref = textures[tref[1:]]
            quad = face_quad(fname, x0, y0, z0, x1, y1, z1, fdef.get("uv"))
            pts = []
            for (p, uv) in quad:
                if R:
                    v = (p[0] - origin[0], p[1] - origin[1], p[2] - origin[2])
                    v = apply(R, v)
                    p = (v[0] + origin[0], v[1] + origin[1], v[2] + origin[2])
                pts.append((p, uv))
            n = NORMAL[fname]
            if R:
                n = apply(R, n)
            quads.append((fname, tref, pts, n))
    return quads


def render(quads, size=(420, 420), rx=20, ry=-35, px_per_unit=16.0, center=(8, 8, 8), scale=1.0,
           label=None):
    W, H = size
    img = Image.new("RGBA", size, (28, 30, 34, 255))
    pix = img.load()
    R = matmul(rot_mat("x", rx), rot_mat("y", ry))

    def proj(p):
        v = (p[0] - center[0], p[1] - center[1], p[2] - center[2])
        v = apply(R, v)
        v = (v[0] * scale, v[1] * scale, v[2] * scale)
        return v

    # gather faces, sort by depth
    faces = []
    for fname, tref, pts, n in quads:
        vp = []
        for (p, uv) in pts:
            v = proj(p)
            vp.append((v, uv))
        depth = sum(v[2] for v, _ in vp) / 4.0
        nn = apply(R, n)
        # light dir
        light = (0.35, 0.75, 0.55)
        d = max(0.0, nn[0] * light[0] + nn[1] * light[1] + nn[2] * light[2])
        faces.append((depth, tref, vp, min(1.0, 0.45 + 0.6 * d)))
    faces.sort(key=lambda t: t[0])

    def to_px(v):
        return (W / 2 + v[0] * px_per_unit, H / 2 - v[1] * px_per_unit)

    for depth, tref, vp, bright in faces:
        tex = tex_of(tref)
        tp = tex.load()
        # two triangles: 0,1,2 and 0,2,3
        p3 = [(to_px(v), uv) for v, uv in vp]
        for tri in ((0, 1, 2), (0, 2, 3)):
            (ax, ay), (au, av) = p3[tri[0]]
            (bx, by), (bu, bv) = p3[tri[1]]
            (cx, cy), (cu, cv) = p3[tri[2]]
            minx = int(math.floor(min(ax, bx, cx)))
            maxx = int(math.ceil(max(ax, bx, cx)))
            miny = int(math.floor(min(ay, by, cy)))
            maxy = int(math.ceil(max(ay, by, cy)))
            den = (by - cy) * (ax - cx) + (cx - bx) * (ay - cy)
            if abs(den) < 1e-9:
                continue
            minx = max(0, minx); maxx = min(W - 1, maxx)
            miny = max(0, miny); maxy = min(H - 1, maxy)
            for y in range(miny, maxy + 1):
                for x in range(minx, maxx + 1):
                    px, py = x + 0.5, y + 0.5
                    w0 = ((by - cy) * (px - cx) + (cx - bx) * (py - cy)) / den
                    w1 = ((cy - ay) * (px - cx) + (ax - cx) * (py - cy)) / den
                    w2 = 1.0 - w0 - w1
                    if w0 < -1e-6 or w1 < -1e-6 or w2 < -1e-6:
                        continue
                    u = w0 * au + w1 * bu + w2 * cu
                    v = w0 * av + w1 * bv + w2 * cv
                    tx = int(max(0, min(15, u)))
                    ty = int(max(0, min(15, v)))
                    r, g, b, a = tp[tx, ty]
                    if a < 8:
                        continue
                    pix[x, y] = (int(r * bright), int(g * bright), int(b * bright), 255)
    img = img.convert("RGB")
    if label:
        from PIL import ImageDraw
        ImageDraw.Draw(img).text((8, 6), label, fill=(200, 200, 200))
    return img


if __name__ == "__main__":
    base = ASSETS + "/mcpack_economy/models/"
    term = collect(base + "block/shop_terminal.json")
    coin = collect(base + "item/coin.json")
    a = render(term, label="front", rx=18, ry=145, px_per_unit=16)
    b = render(term, label="back", rx=18, ry=-35, px_per_unit=16)
    c = render(coin, label="coin gui", rx=30, ry=225, px_per_unit=20)
    d = render(coin, label="coin low (25,250)", rx=25, ry=250, px_per_unit=18)
    sheet = Image.new("RGB", (a.width * 2, a.height * 2), (20, 20, 20))
    sheet.paste(a, (0, 0)); sheet.paste(b, (a.width, 0))
    sheet.paste(c, (0, a.height)); sheet.paste(d, (a.width, a.height))
    out = sys.argv[1] if len(sys.argv) > 1 else "preview.png"
    sheet.save(out)
    print("saved", out)
