#!/usr/bin/env python3
"""把 sandevistan-values.json（281 项，D-149）并进 prices.json 价值表。
默认只打印报告；加 --write 才写回（先备份 *.bak-before-sandevistan）。
0 价值（刷怪蛋）不进表。幂等：重复跑不会重复加。
用法：python apply_sandevistan_prices.py [--write]
"""
import json, sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
VALUES = HERE / "sandevistan-values.json"
PRICES = Path(r"E:\Hermes_Program_WorkSpace\mcpack-dev\economy\src\main\resources\data\mcpack_economy\prices.json")
MIRROR = HERE / "prices.json"

def main():
    write = "--write" in sys.argv
    vals = json.loads(VALUES.read_text(encoding="utf-8"))
    add = {k: v["value"] for k, v in vals.items() if v["value"] > 0}
    p = json.loads(PRICES.read_text(encoding="utf-8"))
    before = len(p)
    p.update(add)
    print(f"sandevistan entries: {len(vals)} (nonzero {len(add)})")
    print(f"prices.json: {before} -> {len(p)}")
    if write:
        (PRICES.with_suffix(".json.bak-before-sandevistan")).write_text(
            json.dumps(json.loads(PRICES.read_text(encoding="utf-8")), ensure_ascii=False, indent=1), encoding="utf-8")
        PRICES.write_text(json.dumps(p, ensure_ascii=False, indent=1), encoding="utf-8")
        print("written", PRICES)
    else:
        print("dry run (pass --write to apply)")

if __name__ == "__main__":
    main()
