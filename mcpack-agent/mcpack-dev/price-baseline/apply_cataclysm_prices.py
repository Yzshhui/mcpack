#!/usr/bin/env python3
"""2026-12-17 价目表改版：
1) 修锻造模板自举（21 条模板 4290 → 850；9 条下界合金装备 + generatorgalore 两条按 850 重算）
2) 删 generatorgalore *_8x / *_64x（条件配方，正常玩不到，表里被算成 45 万–110 万）
3) 灾变 3.33 全量定价（口径 D-097）：
   - ignitium/cursium/ancient_metal/witherite/enderite 锭 + 掉落物锚点（写死在本脚本）
   - 装备按数值公式（见 ARMOR/WEAPONS）
   - 其余走配方推导（只认原版 recipe type；weapon_fusion 在 MANUAL 里手写）
   - 建材/祭坛/陷阱/刷怪蛋/唱片 = 0 价（不进表）

用法：python apply_cataclysm_prices.py [prices.json] [--write]
不传 --write 只打印报告。
"""
import json, math, sys, zipfile
from pathlib import Path

CLIENT = Path(r"E:\Hermes_Program_WorkSpace\mcpack-dev\dungeon-manager\libs\mc-1.21.1-official-client.jar")
CATJAR = Path(r"E:\Program Files\PCL2\.minecraft\versions\1.21.1-NeoForge_21.1.268\mods\L_Ender's Cataclysm 1.21.1-3.33.jar")
PRICES = Path(r"E:\Hermes_Program_WorkSpace\mcpack-dev\economy\src\main\resources\data\mcpack_economy\prices.json")
MIRROR = Path(r"E:\Hermes_Program_WorkSpace\mcpack-agent\mcpack-dev\price-baseline\prices.json")

TEMPLATE_PRICE = 850
NETHERITE_INGOT = 3792
DIAMOND = {"sword": 1178, "axe": 1768, "pickaxe": 1768, "shovel": 592, "hoe": 1180,
           "helmet": 2940, "chestplate": 4704, "leggings": 4116, "boots": 2352}

# ---- 灾变锚点（价值口径）--------------------------------------------------
CAT_ANCHORS = {
    "ignitium_ingot": 2200, "cursium_ingot": 2100, "ancient_metal_ingot": 1200,
    "witherite_ingot": 2400, "enderite_ingot": 4800,
    "lacrima": 1200, "essence_of_the_storm": 1500, "sandstorm_in_a_bottle": 1500,
    "monstrous_horn": 2000, "dying_ember": 200, "lava_power_cell": 1200, "void_shard": 300,
    "black_steel_ingot": 980, "coral_chunk": 320, "crystallized_coral_fragments": 260,
    "crystallized_coral": 1300, "void_jaw": 320, "koboleton_bone": 120,
    "amethyst_crab_shell": 280, "amethyst_crab_meat": 140, "monstrous_eye": 1600,
    "void_core": 4800, "sticky_gloves": 900, "strange_key": 3600, "abyssal_egg": 5200,
    "ignitium_upgrade_smithing_template": 1200, "cursium_upgrade_smithing_template": 1200,
}

# ---- 盔甲：数值公式（D-097）------------------------------------------------
# netherite 基准：同上表 DIAMOND 部位 + 锭 + 模板
NETHE = {k: math.ceil((v + NETHERITE_INGOT + TEMPLATE_PRICE) * 1.1) for k, v in DIAMOND.items()}
NETHE_STATS = {"helmet": (3, 3.0, 0.10, 407), "chestplate": (8, 3.0, 0.10, 592),
               "leggings": (6, 3.0, 0.10, 555), "boots": (3, 3.0, 0.10, 481)}

def armor_value(slot, df, tf, kb, dur, effect):
    ndf, ntf, nkb, ndur = NETHE_STATS[slot]
    return round(NETHE[slot] * (dur / ndur) + (df - ndf) * 50 + (tf - ntf) * 100 + (kb - nkb) * 600) + effect

ARMOR = [
    # name, slot, 护甲, 韧性, 击退, 耐久, 特效价
    ("ignitium_helmet", "helmet", 6, 4.0, 0.15, 495, 2500),
    ("ignitium_chestplate", "chestplate", 11, 4.0, 0.15, 720, 800),
    ("ignitium_leggings", "leggings", 9, 4.0, 0.15, 675, 1500),
    ("ignitium_boots", "boots", 6, 4.0, 0.15, 585, 3000),
    ("cursium_helmet", "helmet", 5, 4.0, 0.05, 495, 800),
    ("cursium_chestplate", "chestplate", 10, 4.0, 0.05, 720, 7800),
    ("cursium_leggings", "leggings", 8, 4.0, 0.05, 675, 4000),
    ("cursium_boots", "boots", 5, 4.0, 0.05, 585, 1500),
]
MONSTROUS_HELM_EFFECT = 1500
BONE_REPTILE = {"bone_reptile_helmet": math.ceil((2 * 1200 + 2 * 120 + 1400) * 1.02),
                "bone_reptile_chestplate": math.ceil((4 * 1200 + 4 * 120) * 1.0)}

# ---- 武器：DPS 公式（剑基准 6403=8×1.6，镐 7052）---------------------------
SWORD_BASE = NETHE["sword"]; PICK_BASE = NETHE["pickaxe"]; BASE_DPS = 8 * 1.6
WEAPONS = [
    ("the_incinerator", 14, 1.4, "sword", 2500),
    ("soul_render", 15, 1.05, "sword", 3000),
    ("ceraunus", 16, 0.7, "sword", 2500),
    ("astrape", 10.5, 1.4, "sword", 3000),
    ("brontes", 13, 1.0, "pick", 3000),
    ("void_forge", 13, 1.0, "pick", 2500),
    ("infernal_forge", 13, 1.0, "pick", 2500),
    ("gauntlet_of_guard", 11, 1.6, "sword", 2000),
    ("gauntlet_of_bulwark", 11, 1.6, "sword", 2500),
    ("gauntlet_of_maelstrom", 11, 1.6, "sword", 2500),
    ("the_annihilator", 8.5, 1.6, "sword", 0),
    ("the_immolator", 8.5, 1.6, "sword", 2000),
    ("meat_shredder", 8.5, 1.4, "sword", 1000),
    ("tidal_claws", 8, 1.6, "sword", 2000),
    ("coral_bardiche", 9, 0.8, "sword", 0),
    ("coral_spear", 5.5, 1.1, "sword", 0),
]

# ---- 手写（weapon_fusion / 混合）-------------------------------------------
def manual(d):
    base = d["base"]; cb = None
    out = {}
    return out

# ---- 0 价的建材/祭坛/蛋/唱片（不进表）-------------------------------------
# 由 block.cataclysm.* 名称里剔除「有价值」的之后自动得到（见 build_cataclysm）。
VALUED_BLOCKS = {"ignitium_block", "cursium_block", "witherite_block", "ancient_metal_block",
                 "enderite_block", "black_steel_block", "mechanical_fusion_anvil"}


def load_recipes_tags():
    recipes, tags = [], {}
    for j in (CLIENT, CATJAR):
        z = zipfile.ZipFile(j)
        for n in z.namelist():
            if not n.endswith(".json"):
                continue
            if "/recipe/" in n:
                try:
                    recipes.append(json.loads(z.read(n).decode("utf-8-sig")))
                except Exception:
                    pass
            elif "/tags/item/" in n:
                try:
                    tags["#" + n.split("/tags/item/", 1)[1][:-5]] = json.loads(z.read(n)).get("values", [])
                except Exception:
                    pass
    return recipes, tags


def solve(anchors):
    """锚点优先；其余按配方取最便宜；深度 8、防环（同一套系数）。"""
    recipes, tags = load_recipes_tags()
    by_out = {}
    for r in recipes:
        o = r.get("result"); outs = []
        if isinstance(o, dict): outs = [(o.get("id") or o.get("item"), o.get("count", 1))]
        elif isinstance(o, list): outs = [(x.get("id") or x.get("item"), x.get("count", 1)) for x in o]
        for oid, cnt in outs:
            if oid: by_out.setdefault(oid, []).append((r, cnt))

    def members(tag, seen=frozenset()):
        if tag in seen: return []
        out = []
        for v in tags.get(tag, []):
            if isinstance(v, str):
                out += members(v, seen | {tag}) if v.startswith("#") else [v]
            elif isinstance(v, dict) and v.get("id"):
                out += members(v["id"], seen | {tag}) if v["id"].startswith("#") else [v["id"]]
        return out

    memo = {}

    def ing(spec, depth, vis):
        if isinstance(spec, str):
            if spec.startswith("#"):
                vs = [val(x, depth, vis) for x in members(spec)]
                vs = [v for v in vs if v > 0]
                return min(vs) if vs else 0
            return val(spec, depth, vis)
        if isinstance(spec, list):
            vs = [ing(o, depth, vis) for o in spec]; vs = [v for v in vs if v > 0]
            return min(vs) if vs else 0
        if isinstance(spec, dict):
            if "item" in spec: return val(spec["item"], depth, vis)
            if "tag" in spec: return ing("#" + spec["tag"], depth, vis)
        return 0

    def val(it, depth=0, vis=frozenset()):
        if it in anchors: return anchors[it]
        if it in memo: return memo[it]
        if it in vis or depth > 8: return 0
        best = None
        for r, cnt in by_out.get(it, []):
            t = str(r.get("type", "")).split(":")[-1]
            try:
                if t == "crafting_shaped":
                    key = r.get("key", {}); ings = []
                    for ch in r.get("pattern", []):
                        for c in ch:
                            if c != " ": ings.append(key.get(c))
                    distinct = len({json.dumps(s, sort_keys=True) for s in ings})
                    mul = 1.05 if distinct >= 6 else (1.02 if distinct >= 3 else 1.0)
                    total = sum(ing(s, depth + 1, vis | {it}) for s in ings)
                elif t == "crafting_shapeless":
                    ings = r.get("ingredients", [])
                    distinct = len({json.dumps(s, sort_keys=True) for s in ings})
                    mul = 1.05 if distinct >= 6 else (1.02 if distinct >= 3 else 1.0)
                    total = sum(ing(s, depth + 1, vis | {it}) for s in ings)
                elif t in ("smelting", "blasting", "smoking"):
                    total = ing(r.get("ingredient"), depth + 1, vis | {it}); mul = 1.05
                elif t == "stonecutting":
                    total = ing(r.get("ingredient"), depth + 1, vis | {it}); mul = 1.0
                elif t == "smithing_transform":
                    total = (ing(r.get("template"), depth + 1, vis | {it})
                             + ing(r.get("base"), depth + 1, vis | {it})
                             + ing(r.get("addition"), depth + 1, vis | {it})); mul = 1.1
                else:
                    continue
                if total <= 0: continue
                v = math.ceil(total * mul / cnt)
                if best is None or v < best: best = v
            except Exception:
                continue
        memo[it] = best or 0
        return memo[it]

    return val


def main():
    write = "--write" in sys.argv
    args = [a for a in sys.argv[1:] if a != "--write"]
    path = Path(args[0]) if args else PRICES
    prices = json.loads(path.read_text(encoding="utf-8"))
    orig = dict(prices)

    # --- 1) template fix
    for k in list(prices):
        if k.startswith("minecraft:") and k.endswith("_smithing_template"):
            prices[k] = TEMPLATE_PRICE
    for part, dv in DIAMOND.items():
        prices[f"minecraft:netherite_{part}"] = math.ceil((dv + NETHERITE_INGOT + TEMPLATE_PRICE) * 1.1)
    prices["generatorgalore:netherite_generator"] = math.ceil((6927 + NETHERITE_INGOT + TEMPLATE_PRICE) * 1.1)
    prices["generatorgalore:diamond_to_netherite_upgrade"] = math.ceil((4482 + NETHERITE_INGOT + TEMPLATE_PRICE) * 1.1)
    for k in [k for k in prices if k.startswith("generatorgalore:") and (k.endswith("_8x") or k.endswith("_64x"))]:
        del prices[k]

    # --- 2) cataclysm: clear old entries then rebuild
    for k in [k for k in prices if k.startswith("cataclysm:")]:
        del prices[k]

    anchors = dict(prices)
    for n, v in CAT_ANCHORS.items():
        anchors["cataclysm:" + n] = v
    for n in ("aptrgangr_head", "draugr_head", "kobolediator_skull", "remnant_skull", "unbreakable_skull"):
        anchors["cataclysm:" + n] = 1400
    for n in ("modern_remnant_bucket", "netherite_ministrosity_bucket", "the_baby_leviathan_bucket"):
        anchors["cataclysm:" + n] = 420

    val = solve(anchors)

    z = zipfile.ZipFile(CATJAR)
    zh = json.loads(z.read("assets/cataclysm/lang/zh_cn.json").decode())
    item_names = sorted({k[len("item.cataclysm."):] for k in zh
                         if k.startswith("item.cataclysm.") and ".desc" not in k})
    block_names = sorted({k[len("block.cataclysm."):] for k in zh
                          if k.startswith("block.cataclysm.") and ".desc" not in k and ".message" not in k})

    cat = {}
    for n in item_names + block_names:
        cat[n] = val("cataclysm:" + n)

    # --- gear overrides
    for name, slot, df, tf, kb, dur, eff in ARMOR:
        cat[name] = armor_value(slot, df, tf, kb, dur, eff)
    for name, d, s, bt, eff in WEAPONS:
        base = SWORD_BASE if bt == "sword" else PICK_BASE
        cat[name] = round(base * (d * s) / BASE_DPS) + eff
    cat["monstrous_helm"] = cat["monstrous_helm"] + MONSTROUS_HELM_EFFECT
    cat.update(BONE_REPTILE)
    cat["ignitium_elytra_chestplate"] = cat["ignitium_chestplate"] + 5200
    cat["enderite_block"] = 9 * CAT_ANCHORS["enderite_ingot"]
    # fusion / 特殊手写
    cat["cursed_bow"] = cat["cursed_bow"] + 2500                      # 三箭
    cat["wrath_of_the_desert"] = cat["cursed_bow"] + 1500             # fusion: 弓 + 瓶中沙暴
    cat["wither_assault_shoulder_weapon"] = cat["wither_assault_shoulder_weapon"] + 2500
    cat["void_assault_shoulder_weapon"] = cat["wither_assault_shoulder_weapon"] + 4800
    cat["laser_gatling"] = cat["laser_gatling"] + 2500
    cat["black_steel_targe"] = cat["black_steel_targe"] + 800
    cat["azure_sea_shield"] = cat["azure_sea_shield"] + 2000
    cat["blessed_amethyst_crab_meat"] = 280
    cat["ancient_spear"] = cat["ancient_spear"] or 4800

    # --- 0 价 / 不进表
    for n in block_names:
        if n in VALUED_BLOCKS or n in item_names or ("cataclysm:" + n) in anchors:
            continue
        cat[n] = 0
    for n in list(cat):
        if n.endswith("_spawn_egg") or n.startswith("music_disc") or n in ("shift_desc",):
            cat[n] = 0
    # 未定价（数值没取到）
    UNPRICED = ["athame", "khopesh", "zweiender", "final_fractal", "berserker_soul_amulet",
                "chain_of_soul_binding", "chitin_claw", "necklace_of_the_desert", "ring_of_grudged",
                "sturdy_boots", "vitality_ankh", "lionfish", "lionfish_spike", "phantom_arrow",
                "void_forge_extra", "cursed_tombstone"]
    for n in UNPRICED:
        cat.pop(n, None)

    added = {("cataclysm:" + n): v for n, v in cat.items() if v > 0}
    dropped = [n for n, v in cat.items() if v == 0]
    prices.update(added)

    # --- report
    print(f"templates->850, netherite gear recomputed ({NETHE})")
    print(f"cataclysm priced: {len(added)}  not-priced: {len(dropped)}")
    changed = {k: (orig.get(k), v) for k, v in prices.items() if orig.get(k) != v}
    removed = sorted(set(orig) - set(prices))
    print(f"changed/added {len(changed)}  removed {len(removed)}  total {len(prices)}")
    for k in sorted(changed):
        print(f"  {k:44s} {changed[k][0]} -> {changed[k][1]}")
    print("removed:", removed)

    if write:
        out = json.dumps(prices, ensure_ascii=False, indent=1, sort_keys=True)
        path.write_text(out, encoding="utf-8")
        if path != MIRROR:
            MIRROR.write_text(out, encoding="utf-8")
        print("written", path, MIRROR)


if __name__ == "__main__":
    main()
