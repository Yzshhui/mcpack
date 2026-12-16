# -*- coding: utf-8 -*-
"""连结石候选 A：第二轮 —— 斜环链节感 / 金箍。"""
import json, os, sys

OUT = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, r"E:/Hermes_Program_WorkSpace/mcpack-dev/tools/model-preview")
import render_model as R
from PIL import Image

TEX = {"particle": "minecraft:block/amethyst_block",
       "gold": "minecraft:block/gold_block",
       "amethyst": "minecraft:block/amethyst_block"}


def bar(name, x0, x1, y0, y1, z0, z1, tex, rot=None):
    f = {k: {"texture": tex} for k in ("north", "south", "east", "west", "up", "down")}
    e = {"name": name, "from": [x0, y0, z0], "to": [x1, y1, z1], "faces": f}
    if rot:
        e["rotation"] = rot
    return e


def ring(prefix, cx, cy, w, t, z0, z1, tex, rot=None):
    x0, x1, y0, y1 = cx - w, cx + w, cy - w, cy + w
    els = [
        bar(prefix + "_top", x0, x1, y1 - t, y1, z0, z1, tex),
        bar(prefix + "_bottom", x0, x1, y0, y0 + t, z0, z1, tex),
        bar(prefix + "_left", x0, x0 + t, y0 + t, y1 - t, z0, z1, tex),
        bar(prefix + "_right", x1 - t, x1, y0 + t, y1 - t, z0, z1, tex),
    ]
    if rot:
        for e in els:
            e["rotation"] = rot
    return els


def model_of(elements):
    return {"parent": "minecraft:block/block", "textures": TEX, "elements": elements,
            "display": {"gui": {"rotation": [30, 225, 0], "translation": [0, -2.5, 0],
                                "scale": [0.72, 0.72, 0.72]}}}


def variant_e():
    # 两个方环在平面内各转 22.5°（一正一反），链节感
    els = ring("g", 5.6, 9.0, 4.0, 1.3, 6.2, 7.6, "#gold",
               rot={"origin": [5.6, 9.0, 6.9], "axis": "z", "angle": -22.5})
    els += ring("a", 10.4, 7.0, 4.0, 1.3, 8.4, 9.8, "#amethyst",
                rot={"origin": [10.4, 7.0, 6.9], "axis": "z", "angle": 22.5})
    return els


def variant_f():
    els = variant_e()
    els.append(bar("gem", 7.3, 8.7, 7.3, 8.7, 7.2, 8.8, "#amethyst",
                   rot={"origin": [8, 8, 8], "axis": "z", "angle": 22.5}))
    return els


def variant_g():
    # a 的平放版 + 中间金箍（跨两环内孔交叠处，压在最前面）
    els = ring("g", 5.2, 8.6, 4.0, 1.3, 6.2, 7.6, "#gold")
    els += ring("a", 10.8, 7.4, 4.0, 1.3, 8.4, 9.8, "#amethyst")
    els.append(bar("band_v", 7.4, 8.6, 6.6, 9.8, 7.1, 8.9, "#gold"))
    els.append(bar("gem", 7.7, 8.3, 7.6, 8.8, 6.9, 9.1, "#amethyst"))
    return els


def variant_h():
    # a 的平放版 + 中间一块方口结石（金框包紫晶，尺寸小一点）
    els = ring("g", 5.2, 8.6, 4.0, 1.3, 6.2, 7.6, "#gold")
    els += ring("a", 10.8, 7.4, 4.0, 1.3, 8.4, 9.8, "#amethyst")
    els.append(bar("gem", 7.3, 8.7, 7.3, 8.7, 7.3, 8.7, "#amethyst"))
    els.append(bar("frame_t", 7.0, 9.0, 8.7, 9.0, 7.0, 9.0, "#gold"))
    els.append(bar("frame_b", 7.0, 9.0, 7.0, 7.3, 7.0, 9.0, "#gold"))
    return els


variants = {"e": variant_e, "f": variant_f, "g": variant_g, "h": variant_h}
sheet = Image.new("RGB", (360 * 4, 360 * 2), (20, 20, 20))
for i, (k, fn) in enumerate(variants.items()):
    p = os.path.join(OUT, "v2_%s.json" % k)
    with open(p, "w", encoding="utf-8") as f:
        json.dump(model_of(fn()), f, ensure_ascii=False, indent=2)
    q = R.collect(p)
    im1 = R.render(q, size=(360, 360), label="%s gui" % k, rx=30, ry=225, px_per_unit=22, scale=0.72)
    im2 = R.render(q, size=(360, 360), label="%s front" % k, rx=0, ry=180, px_per_unit=24, scale=0.72)
    sheet.paste(im1, (i * 360, 0)); sheet.paste(im2, (i * 360, 360))
out = os.path.join(OUT, "variants2.png")
sheet.save(out)
print("saved", out)
