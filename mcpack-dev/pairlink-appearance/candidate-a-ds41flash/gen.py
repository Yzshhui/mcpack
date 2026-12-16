# -*- coding: utf-8 -*-
"""生成 连结石(pair_link) 候选 A 模型 JSON + 预览图。只用原版贴图，不画新图。"""
import json, os, sys

OUT = os.path.dirname(os.path.abspath(__file__))


def bar(name, x0, x1, y0, y1, z0, z1, tex):
    """一个元素，六面都用同一张贴图。"""
    f = {k: {"texture": tex} for k in ("north", "south", "east", "west", "up", "down")}
    return {"name": name, "from": [x0, y0, z0], "to": [x1, y1, z1], "faces": f}


def ring(prefix, cx, cy, w, t, z0, z1, tex):
    """方形环：上/下/左/右四根条。"""
    x0, x1 = cx - w, cx + w
    y0, y1 = cy - w, cy + w
    return [
        bar(prefix + "_top", x0, x1, y1 - t, y1, z0, z1, tex),
        bar(prefix + "_bottom", x0, x1, y0, y0 + t, z0, z1, tex),
        bar(prefix + "_left", x0, x0 + t, y0 + t, y1 - t, z0, z1, tex),
        bar(prefix + "_right", x1 - t, x1, y0 + t, y1 - t, z0, z1, tex),
    ]


elements = []
# 甲环：金，偏左上，靠后
elements += ring("ring_gold", 5.2, 8.6, 4.0, 1.3, 6.2, 7.6, "#gold")
# 乙环：紫晶，偏右下，靠前（两环相扣）
elements += ring("ring_amethyst", 10.8, 7.4, 4.0, 1.3, 8.4, 9.8, "#amethyst")
# 中间的结石：一小块紫晶，嵌在两环内孔交叠处（不压环条）
elements.append(bar("gem", 7.2, 8.8, 7.4, 9.0, 7.2, 8.8, "#amethyst"))

model = {
    "parent": "minecraft:block/block",
    "textures": {
        "particle": "minecraft:block/amethyst_block",
        "gold": "minecraft:block/gold_block",
        "amethyst": "minecraft:block/amethyst_block",
    },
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

with open(os.path.join(OUT, "pair_link.json"), "w", encoding="utf-8") as f:
    json.dump(model, f, ensure_ascii=False, indent=2)

sys.path.insert(0, r"E:/Hermes_Program_WorkSpace/mcpack-dev/tools/model-preview")
import render_model as R
from PIL import Image

mp = os.path.join(OUT, "pair_link.json")
quads = R.collect(mp)
a = R.render(quads, label="gui 32px-ish", rx=30, ry=225, px_per_unit=26, scale=0.72, center=(8, 8, 8))
b = R.render(quads, label="hand", rx=10, ry=200, px_per_unit=22, scale=0.72, center=(8, 8, 8))
c = R.render(quads, label="flat front", rx=0, ry=180, px_per_unit=26, scale=0.72, center=(8, 8, 8))
d = R.render(quads, label="back-ish", rx=25, ry=40, px_per_unit=26, scale=0.72, center=(8, 8, 8))
sheet = Image.new("RGB", (a.width * 2, a.height * 2), (20, 20, 20))
sheet.paste(a, (0, 0)); sheet.paste(b, (a.width, 0))
sheet.paste(c, (0, a.height)); sheet.paste(d, (a.width, a.height))
out = os.path.join(OUT, "preview.png")
sheet.save(out)
print("saved", out, "elements:", len(elements))
