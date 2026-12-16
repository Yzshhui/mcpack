#!/usr/bin/env python3
"""基础方块 0 价 + 烧制燃料费补丁（用户 2026-12-15 定）。

口径：
1. 泥土 / 石头 / 木头这一族不值钱；
2. 完全只用 0 价材料做出来的东西跟着 0 价（木板、木棍、木剑、木工具、箱子、船…）；
3. **烧制（熔炉/高炉/烟熏炉）要算燃料钱**——一起烧一次 ≈ 煤价 / 8（1 个煤烧 8 件），
   所以木炭、石、玻璃这类「0 价原料 + 燃料」的东西能卖个一两块，火把跟着从木炭/煤里出来；
4. 只要配方里还压着正经材料，原价不动——没被波及的项目一个数都不变。

用法：python apply_base_zero.py <prices_in.json> <prices_out.json> [jars...]
"""
import json
import math
import sys
from pathlib import Path

import gen_prices as gp

# 基础方块（跟 gen_prices.py 里 ZERO 那套同一口径）
ZERO_EXACT = {
    "minecraft:dirt", "minecraft:coarse_dirt", "minecraft:rooted_dirt", "minecraft:mud",
    "minecraft:grass_block", "minecraft:grass",
    "minecraft:stone", "minecraft:cobblestone", "minecraft:deepslate", "minecraft:cobbled_deepslate",
    "minecraft:tuff", "minecraft:calcite", "minecraft:sand", "minecraft:red_sand",
    "minecraft:gravel", "minecraft:netherrack", "minecraft:basalt", "minecraft:blackstone",
    "minecraft:end_stone",
}
ZERO_SUFFIXES = ("_log", "_wood", "_stem", "_hyphae", "_planks")
SMELT_TYPES = {"smelting", "blasting", "smoking"}


def is_base_zero(item: str) -> bool:
    return item in ZERO_EXACT or item.endswith(ZERO_SUFFIXES)


def collect_recipes(jars):
    recipes, tags = gp.load_pack(jars)
    by_output = {}
    for (_ns, _rel), rec in recipes.items():
        outs = rec.get("result")
        if isinstance(outs, dict):
            item = outs.get("item") or outs.get("id")
            if item:
                by_output.setdefault(item, []).append(rec)
        elif isinstance(outs, list):
            for o in outs:
                item = o.get("item") or o.get("id")
                if item:
                    by_output.setdefault(item, []).append(rec)
    return by_output, tags


def main():
    prices_in = Path(sys.argv[1])
    prices_out = Path(sys.argv[2])
    jars = [Path(p) for p in sys.argv[3:]]

    base = json.loads(prices_in.read_text(encoding="utf-8"))
    by_output, tags = collect_recipes(jars)

    def members(tag):
        out, stack, seen = [], [tag], set()
        while stack:
            t = stack.pop()
            if t in seen:
                continue
            seen.add(t)
            for v in tags.get(t, []):
                if isinstance(v, str):
                    (stack if v.startswith("#") else out).append(v)
                elif isinstance(v, dict) and v.get("id"):
                    (stack if v["id"].startswith("#") else out).append(v["id"])
        return out

    def ingredients(spec):
        """这一格输入展开成候选物品列表；返回 None = 这格不认（复杂配方）。"""
        if isinstance(spec, str):
            if spec.startswith("#"):
                return members(spec)
            return [spec]
        if isinstance(spec, list):
            out = []
            for o in spec:
                m = ingredients(o)
                if m is None:
                    return None
                out.extend(m)
            return out
        if isinstance(spec, dict):
            if "item" in spec:
                return [spec["item"]]
            if "tag" in spec:
                return members("#" + spec["tag"])
        return None

    def recipe_info(rec):
        """返回 (每格候选物品列表, 系数, 产出数量, 是否烧制)；不认的配方返回 None。"""
        rtype = str(rec.get("type", "")).split(":")[-1]
        if rtype in ("crafting_shaped", "crafting_shapeless", "crafting_transmute", "crafting_dye"):
            if rtype == "crafting_shaped":
                key = rec.get("key", {})
                specs = [key.get(c) for ch in rec.get("pattern", []) for c in ch if c != " "]
            else:
                specs = rec.get("ingredients", [])
            distinct = len({json.dumps(s, sort_keys=True) for s in specs})
            mult = 1.05 if distinct >= 6 else (1.02 if distinct >= 3 else 1.00)
            smelt = False
        elif rtype in ("smelting", "blasting", "smoking"):
            specs = [rec.get("ingredient")]
            mult = 1.05
            smelt = True
        elif rtype == "campfire_cooking":
            specs = [rec.get("ingredient")]
            mult = 1.03
            smelt = False  # 营火不烧煤
        elif rtype == "smithing_transform":
            specs = [rec.get("template"), rec.get("base"), rec.get("addition")]
            mult = 1.10
            smelt = False
        elif rtype == "stonecutting":
            specs = [rec.get("ingredient")]
            mult = 1.00
            smelt = False
        else:
            return None
        if not specs or any(s is None for s in specs):
            return None
        cands = []
        for s in specs:
            m = ingredients(s)
            if m is None:
                return None
            cands.append(m)
        out = rec.get("result")
        if isinstance(out, dict):
            count = max(1, out.get("count", 1))
        elif isinstance(out, list) and out:
            count = max(1, out[0].get("count", 1))
        else:
            return None
        return cands, mult, count, smelt

    # 一、零价闭包：基础方块 + 「存在一条配方，每格都能从零价清单里拿到」的产物
    zeroed = {k for k in base if is_base_zero(k)}
    changed = True
    while changed:
        changed = False
        for item in sorted(set(by_output) - zeroed):
            for rec in by_output[item]:
                info = recipe_info(rec)
                if info is None:
                    continue
                cands = info[0]
                if all(any(m in zeroed for m in cc) for cc in cands):
                    zeroed.add(item)
                    changed = True
                    break

    # 二、零价清单里，凡是「烧出来的」都补一次燃料钱（煤价 / 8）
    coal_price = base.get("minecraft:coal", 19)
    fee = coal_price / 8.0  # 1 煤烧 8 次 → 一次燃料 ≈ 2.375
    val = {k: 0 for k in zeroed}

    def item_val(m):
        if m in zeroed:
            return val.get(m, 0)
        return base.get(m, 0)

    for _ in range(8):
        for item in sorted(zeroed):
            best = None
            for rec in by_output.get(item, []):
                info = recipe_info(rec)
                if info is None:
                    continue
                cands, mult, count, smelt = info
                cost = sum(min(item_val(m) for m in cc) for cc in cands)
                total = cost * mult + (fee if smelt else 0.0)
                v = math.ceil(total / count) if total > 0 else 0
                if best is None or v < best:
                    best = v
            val[item] = best or 0

    new = {k: v for k, v in base.items() if k not in zeroed}
    new.update({k: v for k, v in val.items() if v > 0})
    new = dict(sorted(new.items()))

    prices_out.write_text(json.dumps(new, ensure_ascii=False, indent=1, sort_keys=True), encoding="utf-8")

    priced_zero = {k: v for k, v in sorted(val.items()) if v > 0}
    print(f"in={len(base)} out={len(new)} zeroed={len(zeroed)} 仍为 0={len(zeroed) - len(priced_zero)}")
    print("补价的（烧制链）:", json.dumps(priced_zero, ensure_ascii=False))
    for k in ["minecraft:charcoal", "minecraft:coal", "minecraft:torch", "minecraft:campfire",
              "minecraft:oak_log", "minecraft:stick", "minecraft:wooden_sword", "minecraft:stone",
              "minecraft:glass", "minecraft:iron_ingot", "minecraft:diamond_sword"]:
        print(f"  {k} = {new.get(k, '0(不收)')} (was {base.get(k, '-')})")


if __name__ == "__main__":
    main()
