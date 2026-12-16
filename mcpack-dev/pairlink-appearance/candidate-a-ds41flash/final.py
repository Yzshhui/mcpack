# -*- coding: utf-8 -*-
"""连结石 pair_link 候选 A（ds4.1-flash 版）：
两个斜扣的方环（金 + 紫晶）+ 下方 V 口一块小石头。
只用原版贴图，不新画图。生成 pair_link.json + 预览图。
"""
import json, os, sys

OUT = os.path.dirname(os.path.abspath(__file__))
sys.path.insert(0, r"E:/Hermes_Program_WorkSpace/mcpack-dev/tools/model-preview")
import render_model as R
from PIL import Image

TEX = {
    "particle": "minecraft:block/diorite",
    "gold": "minecraft:block/gold_block",
    "amethyst": "minecraft:block/amethyst_block",
    "stone": "minecraft:block/diorite",
}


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


elements = []
# 金环：左上，靠后，平面内 -22.5°
elements += ring("ring_gold", 5.6, 9.0, 4.0, 1.3, 6.2, 7.6, "#gold",
                 rot={"origin": [5.6, 9.0, 6.9], "axis": "z", "angle": -22.5})
# 紫晶环：右下，靠前，平面内 +22.5°（两环斜扣）
elements += ring("ring_amethyst", 10.4, 7.0, 4.0, 1.3, 8.4, 9.8, "#amethyst",
                 rot={"origin": [10.4, 7.0, 6.9], "axis": "z", "angle": 22.5})
# 连结石：卡在下方的 V 口里（三块小板堆成一块不规则石头）
elements.append(bar("stone_a", 6.6, 8.4, 2.0, 3.5, 7.4, 9.4, "#stone"))
elements.append(bar("stone_b", 8.0, 9.4, 2.3, 4.0, 7.6, 9.2, "#stone",
                    rot={"origin": [8.7, 3.15, 8.4], "axis": "z", "angle": 22.5}))
elements.append(bar("stone_c", 7.1, 8.0, 3.5, 4.4, 7.6, 9.2, "#stone",
                    rot={"origin": [7.55, 3.95, 8.4], "axis": "z", "angle": -22.5}))
elements.append(bar("stone_d", 8.4, 9.3, 1.5, 2.2, 7.7, 9.0, "#stone",
                    rot={"origin": [8.85, 1.85, 8.35], "axis": "y", "angle": 22.5}))

model = {
    "parent": "minecraft:block/block",
    "textures": TEX,
    "elements": elements,
    "display": {
        "gui": {"rotation": [30, 225, 0], "translation": [0, -2.5, 0], "scale": [0.72, 0.72, 0.72]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.4, 0.4, 0.4]},
        "fixed": {"rotation": [0, 0, 0], "translation": [0, 1, 0], "scale": [0.6, 0.6, 0.6]},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.45, 0.45, 0.45]},
        "thirdperson_lefthand": {"rotation": [75, 225, 0], "translation": [0, 2.5, 0], "scale": [0.45, 0.45, 0.45]},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 1.5, 0], "scale": [0.55, 0.55, 0.55]},
        "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 1.5, 0], "scale": [0.55, 0.55, 0.55]},
    },
}

mp = os.path.join(OUT, "pair_link.json")
with open(mp, "w", encoding="utf-8") as f:
    json.dump(model, f, ensure_ascii=False, indent=2)

quads = R.collect(mp)
a = R.render(quads, size=(520, 520), label="gui", rx=30, ry=225, px_per_unit=32, scale=0.72)
b = R.render(quads, size=(520, 520), label="front", rx=0, ry=180, px_per_unit=34, scale=0.72)
c = R.render(quads, size=(520, 520), label="hand", rx=12, ry=200, px_per_unit=32, scale=0.72)
d = R.render(quads, size=(520, 520), label="top", rx=65, ry=205, px_per_unit=32, scale=0.72)
sheet = Image.new("RGB", (1040, 1040), (20, 20, 20))
sheet.paste(a, (0, 0)); sheet.paste(b, (520, 0)); sheet.paste(c, (0, 520)); sheet.paste(d, (520, 520))
sheet.save(os.path.join(OUT, "preview.png"))

# 32px 图标检查：去掉标签、裁到内容框再缩
raw = R.render(quads, size=(400, 400), rx=30, ry=225, px_per_unit=30, scale=0.72)
bbox = raw.point(lambda v: 255 if v > 40 else 0).convert("L").getbbox()
crop = raw.crop(bbox)
sq = Image.new("RGB", (max(crop.size),) * 2, (28, 30, 34))
sq.paste(crop, ((sq.width - crop.width) // 2, (sq.height - crop.height) // 2))
icon = sq.resize((32, 32), Image.LANCZOS).resize((256, 256), Image.NEAREST)
icon.save(os.path.join(OUT, "preview_icon32.png"))

print("saved", mp, "elements:", len(elements), "content bbox:", bbox)
