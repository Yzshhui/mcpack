#!/usr/bin/env python3
"""cityworld_cyberpunk 家具/方块定价提案（2026-12-23，D-244）。

跟 revalue.py 同一套口径：价值 = 配方成本（燃料 2.375/次，多材料 ×1.02），小数两位；
没有配方的物品列出来交给人/模型定。输出 cityworld-values.json（id -> {value, recipe, en, zh}）。
"""
import json
import zipfile
from pathlib import Path
from pricelib import load_pack, tag_members, PRICES, MODS

HERE = Path(__file__).resolve().parent
L10N = Path(r"E:\Hermes_Program_WorkSpace\mcpack-dev\cityworld-l10n")
FUEL = 19.0 / 8.0
NS = "cityworld_cyberpunk"

# 没有配方的底材（原料价 0 或压根没配方）——人工锚，其余按配方推
MANUAL = {
    "asphalt": 2.4, "black_marble": 8, "white_marble": 8, "dark_concrete": 3,
    "white_composite_panel": 8, "dark_cabinet": 40, "grey_cabinet": 40, "sleek_cabinet": 40,
    "food_truck": 700, "hologram": 62, "raked_sand": 1, "stepping_stone": 1,
    "worn_chainlink_fence": 22, "worn_chainlink_fence_gate": 102,
    "worn_corrugated_fence": 36.69, "worn_corrugated_fence_gate": 77.38,
    "worn_sheet_fence": 35.5, "worn_sheet_fence_gate": 75, "worn_sofa": 97.5,
}


def main():
    current = {k: float(v) for k, v in json.loads(PRICES.read_text(encoding="utf-8")).items()}
    jars = [Path(r"E:\Program Files\PCL2\.minecraft\libraries\net\minecraft\client\1.21.1-20240808.144430\client-1.21.1-20240808.144430-extra.jar")] + sorted(MODS.glob("*.jar"))
    recipes, tags = load_pack(jars)

    by_out = {}
    for (ns, rel), rec in recipes.items():
        out = rec.get("result")
        if not isinstance(out, dict):
            continue
        oid = out.get("item") or out.get("id")
        if oid:
            by_out.setdefault(oid, []).append((ns, rel, rec))

    memo = {}

    def spec_name(spec):
        if isinstance(spec, str):
            return spec
        if isinstance(spec, list):
            return "|".join(spec_name(o) for o in spec)
        if isinstance(spec, dict):
            if "item" in spec:
                return spec["item"]
            if "tag" in spec:
                return "#" + spec["tag"]
            if "items" in spec:
                return "|".join(spec_name(o) for o in spec["items"])
        return "?"

    def ing_val(spec, depth):
        if isinstance(spec, str):
            if spec.startswith("#"):
                vals = [value(m, depth + 1) for m in tag_members(tags, spec)]
                vals = [v for v in vals if v > 0]
                return min(vals) if vals else 0.0
            return value(spec, depth + 1)
        if isinstance(spec, list):
            vals = [ing_val(o, depth) for o in spec]
            vals = [v for v in vals if v > 0]
            return min(vals) if vals else 0.0
        if isinstance(spec, dict):
            if "item" in spec:
                return value(spec["item"], depth + 1)
            if "tag" in spec:
                return ing_val("#" + spec["tag"], depth + 1)
            if "items" in spec:
                return ing_val(list(spec["items"]), depth)
        return 0.0

    def recipe_val(oid, depth):
        best, desc = None, ""
        for ns, rel, rec in by_out.get(oid, []):
            rtype = str(rec.get("type", "")).split(":")[-1]
            if rtype == "crafting_shaped":
                key = rec.get("key", {})
                ings = [key.get(c) for ch in rec.get("pattern", []) for c in ch if c != " "]
            elif rtype in ("crafting_shapeless", "crafting_transmute", "crafting_dye"):
                ings = rec.get("ingredients", [])
            elif rtype in ("smelting", "blasting", "smoking", "campfire_cooking", "stonecutting"):
                ings = [rec.get("ingredient")]
            elif rtype == "smithing_transform":
                ings = [rec.get("template"), rec.get("base"), rec.get("addition")]
            else:
                continue
            ings = [i for i in ings if i is not None]
            if not ings:
                continue
            vals = [ing_val(i, depth) for i in ings]
            if any(v <= 0 for v in vals):
                continue
            total = sum(vals)
            if rtype in ("smelting", "blasting", "smoking", "campfire_cooking"):
                total += FUEL
            distinct = len({json.dumps(i, sort_keys=True) for i in ings})
            mult = 1.02 if distinct >= 3 else 1.0
            out = rec.get("result")
            cnt = max(1, int(out.get("count", 1)))
            v = round(total * mult / cnt, 2)
            if v > 0 and (best is None or v < best):
                best = v
                desc = f"{rtype} {'+'.join(spec_name(i) for i in ings)} -> x{cnt}"
        return best, desc

    def value(oid, depth=0):
        if oid in memo:
            return memo[oid]
        if oid in current:
            memo[oid] = current[oid]
            return current[oid]
        if oid.startswith(NS + ":") and oid.split(":", 1)[1] in MANUAL:
            memo[oid] = float(MANUAL[oid.split(":", 1)[1]])
            return memo[oid]
        if depth > 10:
            return 0.0
        memo[oid] = -1.0
        rv, _ = recipe_val(oid, depth)
        ans = rv if rv is not None else 0.0
        memo[oid] = ans
        return ans

    items = json.loads((L10N / "cityworld-items.json").read_text(encoding="utf-8"))
    out = {}
    no_recipe = []
    for short, en, zh in items:
        if not short:
            continue
        oid = f"{NS}:{short}"
        rv, desc = recipe_val(oid, 0)
        if rv is None and short in MANUAL:
            rv, desc = float(MANUAL[short]), "人工锚（无配方）"
        out[oid] = {"value": rv, "recipe": desc, "en": en, "zh": zh}
        if rv is None:
            no_recipe.append((oid, en, zh))
    (HERE / "cityworld-values.json").write_text(json.dumps(out, ensure_ascii=False, indent=1), encoding="utf-8")
    print("items", len(out), "with recipe", sum(1 for v in out.values() if v["value"]), "no recipe", len(no_recipe))
    for r in no_recipe:
        print("  NO RECIPE", r)
    for oid, v in list(out.items())[:15]:
        print(f"  {oid:45s} {v['value']}  {v['recipe'][:70]}")


if __name__ == "__main__":
    main()
