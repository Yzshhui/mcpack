#!/usr/bin/env python3
"""离线复现 LootRun 式「锚点 + 配方累计推导」计价。

输入：
  - MC 客户端 jar（含 data/minecraft/recipe/*.json 与 data/minecraft/tags/item/*.json）
  - 任意数量的 mod jar（data/<ns>/recipe/*.json）
  - 锚点表：LootRun 的 BASE_MATERIAL_PRICES.md（markdown 表格）
输出：
  - prices.json：item -> 单位卖价
  - anchors.json：解析出来的锚点
规则（对齐 LootRun PRICE_CALCULATION.md）：
  - 深度上限 8，visiting 防环，撞环/超深回退锚点
  - 多配方取最便宜
  - 配方价 = ceil((Σ输入值×数量) / 产出数量) × 类型系数
  - tag 定额覆盖优先于「取最便宜成员」
"""
import json
import math
import re
import sys
import zipfile
from pathlib import Path

MAX_DEPTH = 8

MULTIPLIER_SMELT = 1.05
MULTIPLIER_CAMPFIRE = 1.03
MULTIPLIER_SMITHING = 1.10
MULTIPLIER_STONECUT = 1.00


def crafting_multiplier(distinct_ingredients: int) -> float:
    if distinct_ingredients >= 6:
        return 1.05
    if distinct_ingredients >= 3:
        return 1.02
    return 1.00


# ---- 锚点表解析 -------------------------------------------------------------
ROW_RE = re.compile(r"^\|(.+)\|\s*([\d,]+)\s*\|\s*$")
TOKEN_RE = re.compile(r"`([^`]+)`")


def parse_anchors(md_path: Path):
    anchors = {}
    group_rows = []  # (tokens, value)
    for line in md_path.read_text(encoding="utf-8").splitlines():
        m = ROW_RE.match(line.strip())
        if not m:
            continue
        cells, value = m.group(1), int(m.group(2).replace(",", ""))
        tokens = TOKEN_RE.findall(cells)
        if not tokens:
            continue
        for tok in tokens:
            tok = tok.strip()
            if tok.startswith("Any colored"):
                continue
            if tok.startswith("minecraft:*"):
                group_rows.append((tok, value))
                continue
            if ":" not in tok:
                tok = "minecraft:" + tok
            anchors[tok] = value
    return anchors, group_rows


# ---- recipe / tag 读取 ------------------------------------------------------
def read_json_dir(zf: zipfile.ZipFile, prefix: str):
    out = {}
    for name in zf.namelist():
        if not (name.startswith(prefix) and name.endswith(".json")):
            continue
        rel = name[len(prefix):-5]
        try:
            out[rel] = json.loads(zf.read(name))
        except Exception:
            continue
    return out


def load_pack(jars):
    recipes = {}
    tags = {}
    for jar in jars:
        with zipfile.ZipFile(jar) as zf:
            names = zf.namelist()
            for prefix in ("data/",):
                # recipe 目录在 1.21 是 data/<ns>/recipe，1.20 及以前是 recipes
                pass
            for name in names:
                if not name.endswith(".json"):
                    continue
                parts = name.split("/")
                if len(parts) < 4 or parts[0] != "data":
                    continue
                ns, kind = parts[1], parts[2]
                if kind in ("recipe", "recipes") and len(parts) >= 4:
                    rel = name.split(f"/{kind}/", 1)[1][:-5]
                    try:
                        recipes[(ns, rel)] = json.loads(zf.read(name))
                    except Exception:
                        pass
                elif kind == "tags" and len(parts) >= 5 and parts[3] == "item":
                    rel = name.split("/item/", 1)[1][:-5]
                    try:
                        tags[f"#{ns}:{rel}"] = json.loads(zf.read(name)).get("values", [])
                    except Exception:
                        pass
                elif kind == "tags" and len(parts) >= 5 and parts[3] in ("items",):
                    rel = name.split("/items/", 1)[1][:-5]
                    try:
                        tags[f"#{ns}:{rel}"] = json.loads(zf.read(name)).get("values", [])
                    except Exception:
                        pass
    return recipes, tags


# ---- 计价 -------------------------------------------------------------------
class Pricer:
    def __init__(self, anchors, tag_overrides, recipes, tags):
        self.anchors = anchors
        self.tag_overrides = tag_overrides
        self.recipes = recipes
        self.tags = tags
        self.memo = {}
        self.by_output = {}
        for (ns, _rel), rec in recipes.items():
            outs = rec.get("result")
            if isinstance(outs, dict):
                item = outs.get("item") or outs.get("id")
                if item:
                    self.by_output.setdefault(item, []).append(rec)
            elif isinstance(outs, list):
                for o in outs:
                    item = o.get("item") or o.get("id")
                    if item:
                        self.by_output.setdefault(item, []).append(rec)

    def tag_members(self, tag, seen=None):
        seen = seen or set()
        if tag in seen:
            return []
        seen.add(tag)
        out = []
        for v in self.tags.get(tag, []):
            if isinstance(v, str):
                if v.startswith("#"):
                    out.extend(self.tag_members(v, seen))
                else:
                    out.append(v)
            elif isinstance(v, dict):
                name = v.get("id")
                if name and name.startswith("#"):
                    out.extend(self.tag_members(name, seen))
                elif name:
                    out.append(name)
        return out

    def ingredient_value(self, spec):
        """返回这一格输入的单位价值（不含数量）。"""
        if isinstance(spec, str):
            if spec.startswith("#"):
                if spec in self.tag_overrides:
                    return self.tag_overrides[spec]
                vals = [self.unit_value(m, set(), 0) for m in self.tag_members(spec)]
                vals = [v for v in vals if v > 0]
                return min(vals) if vals else 0
            return self.unit_value(spec, set(), 0)
        if isinstance(spec, list):
            vals = []
            for o in spec:
                v = self.ingredient_value(o)
                if v > 0:
                    vals.append(v)
            return min(vals) if vals else 0
        if isinstance(spec, dict):
            if "item" in spec:
                return self.unit_value(spec["item"], set(), 0)
            if "tag" in spec:
                return self.ingredient_value("#" + spec["tag"])
        return 0

    def recipe_value(self, item):
        best = None
        for rec in self.by_output.get(item, []):
            rtype = str(rec.get("type", "")).split(":")[-1]
            try:
                if rtype in ("crafting_shaped", "crafting_shapeless",
                             "crafting_transmute", "crafting_dye"):
                    ings = []
                    if rtype == "crafting_shaped":
                        key = rec.get("key", {})
                        for ch in rec.get("pattern", []):
                            for c in ch:
                                if c != " ":
                                    ings.append(key.get(c))
                    else:
                        ings = rec.get("ingredients", [])
                    if not ings:
                        continue
                    total = sum(self.ingredient_value(i) for i in ings)
                    distinct = len({json.dumps(i, sort_keys=True) for i in ings})
                    mult = crafting_multiplier(distinct)
                elif rtype in ("smelting", "blasting", "smoking"):
                    total = self.ingredient_value(rec.get("ingredient"))
                    mult = MULTIPLIER_SMELT
                elif rtype == "campfire_cooking":
                    total = self.ingredient_value(rec.get("ingredient"))
                    mult = MULTIPLIER_CAMPFIRE
                elif rtype == "smithing_transform":
                    total = (self.ingredient_value(rec.get("template"))
                             + self.ingredient_value(rec.get("base"))
                             + self.ingredient_value(rec.get("addition")))
                    mult = MULTIPLIER_SMITHING
                elif rtype == "stonecutting":
                    total = self.ingredient_value(rec.get("ingredient"))
                    mult = MULTIPLIER_STONECUT
                else:
                    continue
                if total <= 0:
                    continue
                out = rec.get("result")
                if isinstance(out, dict):
                    count = max(1, out.get("count", 1))
                elif isinstance(out, list):
                    count = max(1, out[0].get("count", 1))
                else:
                    continue
                val = math.ceil(total * mult / count)
                if val > 0 and (best is None or val < best):
                    best = val
            except Exception:
                continue
        return best

    def unit_value(self, item, visiting, depth):
        if item in self.memo:
            return self.memo[item]
        anchor = self.anchors.get(item, 0)
        if depth >= MAX_DEPTH or item in visiting:
            return anchor
        visiting.add(item)
        try:
            derived = self.recipe_value(item)
        finally:
            visiting.discard(item)
        val = anchor
        if derived and derived > 0:
            val = max(anchor, derived) if anchor else derived
        if val > 0:
            self.memo[item] = val
        return val


def main():
    root = Path(__file__).resolve().parent
    client_jar = Path(sys.argv[1]) if len(sys.argv) > 1 else None
    extra = [Path(p) for p in sys.argv[2:]]
    anchors, wildcard = parse_anchors(root / "BASE_MATERIAL_PRICES.md")

    # tag 定额覆盖：LootRun 文档里「Tag Overrides」那段
    tag_overrides = {
        "#minecraft:logs": 12,
        "#minecraft:wool": 12,
        "#minecraft:stone_tool_materials": 8,
        "#c:ingots/iron": 70,
        "#c:ingots/gold": 150,
        "#c:ingots/copper": 28,
        "#c:ingots/silver": 220,
        "#c:ingots/steel": 220,
        "#c:ingots/lead": 120,
        "#c:ingots/tungsten": 620,
        "#c:ingots/zinc": 42,
        "#c:nuggets/zinc": 4,
    }

    jars = ([client_jar] if client_jar else []) + extra
    recipes, tags = load_pack(jars)

    # tag 定额覆盖要落到具体物品上：原木/羊毛这类没有单件锚点的，靠它给初值
    for tag, value in tag_overrides.items():
        if tag not in tags:
            continue
        stack = [tag]
        seen = set()
        while stack:
            t = stack.pop()
            if t in seen:
                continue
            seen.add(t)
            for v in tags.get(t, []):
                if isinstance(v, str):
                    if v.startswith("#"):
                        stack.append(v)
                    elif v not in anchors:
                        anchors[v] = value
                elif isinstance(v, dict) and v.get("id"):
                    if v["id"].startswith("#"):
                        stack.append(v["id"])
                    elif v["id"] not in anchors:
                        anchors[v["id"]] = value

    pricer = Pricer(anchors, tag_overrides, recipes, tags)

    items = set(pricer.by_output) | set(anchors)
    prices = {}
    for item in sorted(items):
        v = pricer.unit_value(item, set(), 0)
        if v > 0:
            prices[item] = v

    (root / "anchors.json").write_text(
        json.dumps(anchors, ensure_ascii=False, indent=1, sort_keys=True), encoding="utf-8")
    (root / "prices.json").write_text(
        json.dumps(prices, ensure_ascii=False, indent=1, sort_keys=True), encoding="utf-8")

    print(f"anchors={len(anchors)} recipes={len(recipes)} tags={len(tags)} priced={len(prices)}")
    checks = ["minecraft:oak_log", "minecraft:oak_planks", "minecraft:stick",
              "minecraft:cobblestone", "minecraft:stone_pickaxe", "minecraft:furnace",
              "minecraft:iron_ingot", "minecraft:iron_nugget", "minecraft:iron_block",
              "minecraft:gold_ingot", "minecraft:gold_block", "minecraft:diamond",
              "minecraft:diamond_sword", "minecraft:iron_sword", "minecraft:bucket",
              "minecraft:water_bucket", "minecraft:lava_bucket", "minecraft:shulker_box",
              "minecraft:netherite_ingot", "minecraft:netherite_sword",
              "minecraft:enchanted_golden_apple", "minecraft:elytra"]
    for c in checks:
        print(f"  {c} = {prices.get(c, '-')}")


if __name__ == "__main__":
    main()
