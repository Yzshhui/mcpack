# -*- coding: utf-8 -*-
"""连结石候选 A：试几个环的摆法，出对比图。"""
import json, os, sys, copy

OUT = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, r"E:/Hermes_Program_WorkSpace/mcpack-dev/tools/model-preview")
import render_model as R
from PIL import Image, ImageDraw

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
    x0, x1 = cx - w, cx + w
    y0, y1 = cy - w, cy + w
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


def variant_a():  # 原方案：两个平行的方环，前后错开
    els = ring("g", 5.2, 8.6, 4.0, 1.3, 6.2, 7.6, "#gold")
    els += ring("a", 10.8, 7.4, 4.0, 1.3, 8.4,9.8, "#amethyst")
    els.append(bar("gem", 7.2, 8.8, 7.4, 9.0, 7.2, 8.8, "#amethyst"))
    return els


def variant_b():  # 紫环绕竖轴转 45°，扣进金环
    els = ring("g", 5.2, 8.8, 4.0, 1.3, 6.2, 7.6, "#gold")
    els += ring("a", 10.2, 7.2, 4.0, 1.3, 6.2, 7.6, "#amethyst",
                rot={"origin": [10.2, 7.2, 6.9], "axis": "y", "angle": 45})
    return els


def variant_c():  # 紫环转 90°，垂直穿过金环内孔
    els = ring("g", 5.4, 8.8, 4.2, 1.3, 6.2, 7.6, "#gold")
    els += ring("a", 8.0, 8.0, 4.2, 1.3, 6.2, 7.6, "#amethyst",
                rot={"origin": [8.0, 8.0, 6.9], "axis": "y", "angle": 90})
    return els


def variant_d():  # 金环平放、紫环立着插进它内孔，中心磁石
    els = ring("g", 8.0, 5.0, 3.8, 1.3, 6.2, 7.6, "#gold",
               rot={"origin": [8.0, 5.0, 6.9], "axis": "x", "angle": 22.5})
    els += ring("a", 8.0, 10.5, 3.8, 1.3, 6.2, 7.6, "#amethyst",
                rot={"origin": [8.0, 10.5, 6.9], "axis": "y", "angle": 45})
    els.append(bar("gem", 7.3, 8.7, 7.3, 8.7, 6.6, 8.0, "#amethyst"))
    return els


variants = {"a": variant_a, "b": variant_b, "c": variant_c, "d": variant_d}
tiles = []
for k, fn in variants.items():
    p = os.path.join(OUT, "v_%s.json" % k)
    with open(p, "w", encoding="utf-8") as f:
        json.dump(model_of(fn()), f, ensure_ascii=False, indent=2)
    q = R.collect(p)
    im1 = R.render(q, size=(360, 360), label="%s gui" % k, rx=30, ry=225, px_per_unit=22, scale=0.72)
    im2 = R.render(q, size=(360, 360), label="%s front" % k, rx=0, ry=180, px_per_unit=24, scale=0.72)
    tiles.append((k, im1, im2))

sheet = Image.new("RGB", (360 * 4, 360 * 2), (20, 20, 20))
for i, (k, im1, im2) in enumerate(tiles):
    sheet.paste(im1, (i * 360, 0))
    sheet.paste(im2, (i * 360, 360))
out = os.path.join(OUT, "variants.png")
sheet.save(out)
print("saved", out)
