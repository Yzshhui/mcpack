#!/usr/bin/env python3
"""把 revalue.py 的提案（+ 人工覆盖）写进 prices.json，并同步 shop.json 的买价（ceil(价值×1.1)）。

用法：python apply_revalue.py [--write]
备份：prices.json.bak-before-d243 / shop.json.bak-before-d243
"""
import json
import math
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
RES = Path(r"E:\Hermes_Program_WorkSpace\mcpack-dev\economy\src\main\resources\data\mcpack_economy")
PRICES = RES / "prices.json"
SHOP = RES / "shop.json"

# 人工覆盖（模型复核后 / 用户口径）
OVERRIDE = {
    # 曲奇：用户定过「曲奇不该比面包便宜」；一块按配方 1.75，8 块 = 20 > 面包 18
    "minecraft:cookie": 2.5,
}


def main():
    write = "--write" in sys.argv
    prices = json.loads(PRICES.read_text(encoding="utf-8"))
    rows = [l.split("\t") for l in (HERE / "revalue-report.tsv").read_text(encoding="utf-8").splitlines()]
    changed = {}
    for r in rows:
        oid, old, new = r[0], float(r[1]), float(r[2])
        changed[oid] = round(new, 2)
    changed.update(OVERRIDE)
    # 只写和现价不同的
    applied = {k: v for k, v in changed.items() if abs(float(prices.get(k, 0)) - v) > 0.005}
    print(f"apply {len(applied)} price changes (of {len(changed)} candidates)")
    for k, v in list(applied.items())[:10]:
        print("  ", k, prices.get(k), "->", v)

    shop = json.loads(SHOP.read_text(encoding="utf-8"))
    shop_changes = []
    for g in shop["goods"]:
        it = g["item"]
        if it in applied:
            new_price = math.ceil(applied[it] * 1.1 - 1e-9)
            if new_price != g["price"]:
                shop_changes.append((it, g["price"], new_price))
                g["price"] = new_price
    print(f"shop price changes: {len(shop_changes)}")
    for it, a, b in shop_changes:
        print("  ", it, a, "->", b)

    if write:
        for p, bak in ((PRICES, "prices.json.bak-before-d243"), (SHOP, "shop.json.bak-before-d243")):
            b = p.with_name(bak)
            if not b.exists():
                b.write_text(p.read_text(encoding="utf-8"), encoding="utf-8")
        for k, v in applied.items():
            prices[k] = v
        PRICES.write_text(json.dumps(prices, ensure_ascii=False, indent=1), encoding="utf-8")
        SHOP.write_text(json.dumps(shop, ensure_ascii=False, indent=1), encoding="utf-8")
        print("written", PRICES, SHOP)
    else:
        print("dry run (pass --write)")


if __name__ == "__main__":
    main()
