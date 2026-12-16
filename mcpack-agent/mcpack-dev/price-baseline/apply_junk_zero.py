#!/usr/bin/env python3
"""杂碎归零补丁（D-088，2026-12-17）。

背景：D-063 的「基础方块 0 价」只砍了泥土 / 石头 / 木头那一族，花岗岩、闪长岩、安山岩、
砂岩、雪、种子、黏土这类随手挖/随手种的碎货还挂着价（花岗岩 76、闪长岩 42、安山岩 25、
小麦种子 3…）。用户 2026-12-17 定：这类碎货一律 0 价；**羊毛 / 砖 / 纸 / 线 / 蘑菇不归零**。

做法：从 economy 的 prices.json 里删掉这批键（PriceTable 跳过 ≤0 的条目 = 不收）。
gen_prices.py 的配方链会把它们推回来；**重跑生成脚本后要再执行本脚本**。幂等。
"""
import json
import pathlib

TARGET = pathlib.Path(
    r"E:\Hermes_Program_WorkSpace\mcpack-dev\economy\src\main\resources\data\mcpack_economy\prices.json"
)

ROCKS = ("granite", "diorite", "andesite")

KEYS = set()
for r in ROCKS:
    for suffix in ("", "_slab", "_stairs", "_wall"):
        KEYS.add(f"minecraft:{r}{suffix}")
        KEYS.add(f"minecraft:polished_{r}{suffix}")

KEYS.update(
    """minecraft:smooth_sandstone
minecraft:smooth_sandstone_slab
minecraft:smooth_sandstone_stairs
minecraft:smooth_red_sandstone
minecraft:smooth_red_sandstone_slab
minecraft:smooth_red_sandstone_stairs
minecraft:smooth_basalt
minecraft:snow
minecraft:snow_block
minecraft:snowball
minecraft:clay
minecraft:clay_ball
minecraft:wheat_seeds
minecraft:beetroot_seeds
minecraft:melon_seeds
minecraft:pumpkin_seeds
minecraft:torchflower_seeds
minecraft:pitcher_pod""".split()
)


def main() -> int:
    p = json.loads(TARGET.read_text(encoding="utf-8"))
    removed = []
    for k in sorted(KEYS):
        if k in p:
            removed.append((k, p.pop(k)))
    TARGET.write_text(
        json.dumps(p, ensure_ascii=False, indent=1, sort_keys=True) + "\n",
        encoding="utf-8",
    )
    print(f"junk zero patch: {len(removed)} removed, {len(p)} entries left")
    for k, v in removed:
        print(f"  {k}: {v} -> 0")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
