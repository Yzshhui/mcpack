#!/usr/bin/env python3
"""生成「走调八音盒」的物品模型 JSON（全借原版贴图，不画图）。

输出 assets/dungeonmanager/models/item/music_box.json，并顺手出一张预览图（要 pillow）。
"""
import json
import os

OUT = os.path.join(
    os.path.dirname(os.path.abspath(__file__)),
    "..", "..", "dungeon-manager", "src", "main", "resources",
    "assets", "dungeonmanager", "models", "item", "music_box.json",
)

FACES = ("north", "south", "east", "west", "up", "down")


def box(name, frm, to, tex):
    return {
        "name": name,
        "from": list(frm),
        "to": list(to),
        "faces": {f: {"texture": tex} for f in FACES},
    }


elements = [
    # 盒身
    box("body", (2, 0, 2), (14, 8, 14), "#wood"),
    # 盒盖边（比盒身外扩一圈）
    box("lid", (1.5, 8, 1.5), (14.5, 9.5, 14.5), "#trim"),
    # 盖上的音梳（金）
    box("comb", (5, 9.5, 5.5), (11, 12, 10.5), "#gold"),
    # 音梳上一排小齿（深色，做出「齿」的节奏感）
    box("teeth", (5.8, 12, 6.4), (10.2, 12.6, 9.6), "#dark"),
    # 侧面的发条轴
    box("crank_hub", (14.5, 3.5, 6.8), (15.4, 6.5, 9.2), "#iron"),
    # 发条摇柄（一根横出来再往下的 L 臂）
    box("crank_arm", (15.4, 4.8, 5.2), (16.2, 5.6, 9.0), "#dark"),
    box("crank_knob", (15.4, 2.8, 5.2), (16.2, 5.6, 6.0), "#dark"),
]

model = {
    "parent": "minecraft:block/block",
    "textures": {
        "particle": "minecraft:block/oak_planks",
        "wood": "minecraft:block/oak_planks",
        "trim": "minecraft:block/spruce_planks",
        "gold": "minecraft:block/gold_block",
        "iron": "minecraft:block/iron_block",
        "dark": "minecraft:block/dark_oak_planks",
    },
    "elements": elements,
    "display": {
        "gui": {"rotation": [30, 225, 0], "translation": [0, -1.5, 0], "scale": [0.72, 0.72, 0.72]},
        "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.4, 0.4, 0.4]},
        "fixed": {"rotation": [0, 0, 0], "translation": [0, 1, 0], "scale": [0.6, 0.6, 0.6]},
        "thirdperson_righthand": {"rotation": [75, 45, 0], "translation": [0, 2.5, 0], "scale": [0.45, 0.45, 0.45]},
        "thirdperson_lefthand": {"rotation": [75, 225, 0], "translation": [0, 2.5, 0], "scale": [0.45, 0.45, 0.45]},
        "firstperson_righthand": {"rotation": [0, 45, 0], "translation": [0, 1.5, 0], "scale": [0.55, 0.55, 0.55]},
        "firstperson_lefthand": {"rotation": [0, 225, 0], "translation": [0, 1.5, 0], "scale": [0.55, 0.55, 0.55]},
    },
}

with open(OUT, "w", encoding="utf-8") as f:
    json.dump(model, f, ensure_ascii=False, indent=2)
print("wrote", os.path.normpath(OUT))
