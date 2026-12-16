#!/usr/bin/env python3
"""紫水晶系降价补丁（D-080，2026-12-17）。

背景：`minecraft:amethyst_shard` 原值 45（回收 23/片），副本维度里能挖到紫水晶洞，
一洞几百片碎片 = 四五千余额，玩家找到就发财。

降价后（价值 → 回收 = ceil(价值 × 0.5)）：
  amethyst_shard            45 → 15  （回收 23 → 8）
  amethyst_block           180 → 60  （4 碎片 = 1 块，跟着走）
  tinted_glass              92 → 32  （4 碎片 + 1 玻璃 = 2 块，ceil((4×15+3)/2)=32）
  spyglass                 101 → 71  （2 铜 + 1 碎片，2×28+15）
  calibrated_sculk_sensor  135 → 45  （3 碎片，sculk_sensor 本身 0 价）

gen_prices.py 的锚点里 amethyst_shard 还是 45；**重跑生成脚本后要再执行本脚本**，
否则价目表会回到 45。脚本只改真源 economy 的 prices.json，幂等。
"""
import json
import pathlib
import sys

CHANGES = {
    "minecraft:amethyst_shard": 15,
    "minecraft:amethyst_block": 60,
    "minecraft:tinted_glass": 32,
    "minecraft:spyglass": 71,
    "minecraft:calibrated_sculk_sensor": 45,
}

TARGET = pathlib.Path(
    r"E:\Hermes_Program_WorkSpace\mcpack-dev\economy\src\main\resources\data\mcpack_economy\prices.json"
)


def main() -> int:
    p = json.loads(TARGET.read_text(encoding="utf-8"))
    changed = []
    for k, v in CHANGES.items():
        if k not in p:
            print(f"missing key: {k}", file=sys.stderr)
            return 1
        if p[k] != v:
            changed.append((k, p[k], v))
            p[k] = v
    TARGET.write_text(
        json.dumps(p, ensure_ascii=False, indent=1, sort_keys=True) + "\n",
        encoding="utf-8",
    )
    print(f"amethyst price patch: {len(changed)} changed, {len(p)} entries")
    for k, old, new in changed:
        print(f"  {k}: {old} -> {new}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
