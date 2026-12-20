#!/usr/bin/env python3
"""世界生成 / 战利品 / 生物替换越界审计（只读扫描实例 mods 目录）。

用法:
    python3 tools/isolation_audit.py [mods_dir] [--json out.json]

扫描内容:
1. 每个 jar 的 data/*/neoforge/biome_modifier/*.json（以及旧的 data/*/forge/biome_modifier）：
   - 目标是共享群系标签（#minecraft:is_overworld / #minecraft:is_nether / #minecraft:is_end 等）的注入
   - 输出的 step / features / entity_types / spawn_id
2. data/neoforge/loot_modifiers/global_loot_modifiers.json + 对应 loot_modifiers/*.json：
   - 按条件 loot_table_id 统计实体掉落（minecraft:entities/*）与箱子掉落（其它）
3. 类文件里对 EntityJoinLevelEvent / FinalizeSpawnEvent / LivingDropsEvent / LivingDeathEvent /
   SpawnHijack / VanillaMobReplacement / 原版 ZOMBIE/SKELETON 的引用（候选越界拦截点）
"""
import json
import os
import re
import sys
import zipfile

SHARED_BIOME_PREFIXES = (
    "#minecraft:is_overworld",
    "#minecraft:is_nether",
    "#minecraft:is_end",
    "#minecraft:is_mountain",
    "#minecraft:is_savanna",
    "#minecraft:is_forest",
    "#minecraft:is_hill",
    "#minecraft:is_jungle",
    "#minecraft:is_taiga",
    "#minecraft:is_river",
    "#minecraft:is_beach",
    "#minecraft:is_badlands",
    "#minecraft:has_structure/",
)
EVENT_MARKERS = (
    b"EntityJoinLevelEvent",
    b"FinalizeSpawnEvent",
    b"LivingDropsEvent",
    b"LivingDeathEvent",
    b"MobSpawnEvent",
    b"SpawnHijack",
    b"VanillaMobReplacement",
)


def biome_list(raw):
    if raw is None:
        return []
    if isinstance(raw, str):
        return [raw]
    return list(raw)


def load_biome_tags(mods_dir):
    """所有 jar 的 data/<ns>/tags/worldgen/biome/<name>.json 汇总成 '#ns:name' -> values。"""
    tags = {}
    for fname in os.listdir(mods_dir):
        if not fname.endswith(".jar"):
            continue
        try:
            zf = zipfile.ZipFile(os.path.join(mods_dir, fname))
        except Exception:  # noqa: BLE001
            continue
        with zf:
            for n in zf.namelist():
                if n.startswith("data/") and "/tags/worldgen/biome/" in n and n.endswith(".json"):
                    ns = n.split("/")[1]
                    name = n.split("/tags/worldgen/biome/", 1)[1][:-5]
                    try:
                        d = json.loads(zf.read(n).decode("utf-8-sig"))
                    except Exception:  # noqa: BLE001
                        continue
                    vals = d.get("values", []) if isinstance(d, dict) else d
                    vals = [v["id"] if isinstance(v, dict) else v for v in vals]
                    # 同名 tag 多个 mod 定义时合并（近似动态加载行为）
                    tags.setdefault(f"#{ns}:{name}", []).extend(vals)
    return tags


def expand_biome_ref(ref, tags, seen=None):
    """把 '#ns:tag' 展开成底层群系 id（递归，防环）。"""
    if seen is None:
        seen = set()
    if ref in seen:
        return []
    seen.add(ref)
    if not ref.startswith("#"):
        return [ref]
    out = []
    for v in tags.get(ref, []):
        out.extend(expand_biome_ref(v, tags, seen))
    return out


def scan_biome_modifiers(zf, tags=None):
    out = []
    for n in sorted(zf.namelist()):
        if not n.endswith(".json"):
            continue
        if "/biome_modifier/" not in n:
            continue
        if n.startswith("data/neoforge/") or n.startswith("data/forge/"):
            continue
        try:
            d = json.loads(zf.read(n).decode("utf-8-sig"))
        except Exception as e:  # noqa: BLE001
            out.append({"file": n, "error": str(e)})
            continue
        mod = n.split("/")[1]
        biomes = biome_list(d.get("biomes"))
        shared = [b for b in biomes if any(b.startswith(p) for p in SHARED_BIOME_PREFIXES)]
        if not shared and tags:
            # 解析 mod 自定义群系标签，看是否最终落到共享群系 / 共享标签
            for b in biomes:
                if not b.startswith("#"):
                    continue
                vals = tags.get(b, [])
                if any(any(v.startswith(p) for p in SHARED_BIOME_PREFIXES) for v in vals):
                    shared.append(b)
                elif any(x.startswith("minecraft:") or x.startswith("terralith:")
                         for x in expand_biome_ref(b, tags)):
                    # 直接/间接展开到具体原版群系，也算共享群系（可能不是所有维度都有）
                    shared.append(b + "->vanilla-biomes")
        out.append({
            "file": n,
            "mod": mod,
            "id": os.path.basename(n)[:-5],
            "type": d.get("type"),
            "biomes": biomes,
            "shared_biomes": shared,
            "features": d.get("features"),
            "entity_types": d.get("entity_types"),
            "spawn_id": d.get("spawn_id"),
            "step": d.get("step"),
            "steps": d.get("steps"),
            "raw": d,
        })
    return out


def scan_loot_modifiers(zf, mod):
    out = {"entries": 0, "entity_tables": {}, "chest_tables": {}, "modifiers": {}}
    glm = "data/neoforge/loot_modifiers/global_loot_modifiers.json"
    if glm not in zf.namelist():
        return out
    try:
        g = json.loads(zf.read(glm).decode("utf-8-sig"))
    except Exception:  # noqa: BLE001
        return out
    entries = g.get("entries", []) if isinstance(g, dict) else g
    out["replace"] = bool(g.get("replace")) if isinstance(g, dict) else False
    for e in entries:
        out["entries"] += 1
        ns, path = e.split(":", 1) if ":" in e else (mod, e)
        fn = f"data/{ns}/loot_modifiers/{path}.json"
        if fn not in zf.namelist():
            out["modifiers"][e] = {"missing": fn}
            continue
        try:
            d = json.loads(zf.read(fn).decode("utf-8-sig"))
        except Exception as ex:  # noqa: BLE001
            out["modifiers"][e] = {"error": str(ex)}
            continue
        tables = []
        for c in d.get("conditions", []):
            if c.get("condition") == "neoforge:loot_table_id":
                tables.append(c.get("loot_table_id"))
            elif c.get("condition") in ("neoforge:loot_table_id", "forge:loot_table_id"):
                tables.append(c.get("loot_table_id"))
        kind = "entity" if any(t and t.startswith("minecraft:entities/") for t in tables) else "chest"
        out["modifiers"][e] = {
            "type": d.get("type"),
            "tables": tables,
            "kind": kind,
            "item": d.get("item") or d.get("items"),
            "conditions": [c.get("condition") for c in d.get("conditions", [])],
        }
        bucket = out["entity_tables"] if kind == "entity" else out["chest_tables"]
        for t in tables or ["<none>"]:
            bucket.setdefault(t, []).append(e)
    return out


def scan_classes(zf):
    hits = []
    for n in zf.namelist():
        if not n.endswith(".class") or n.startswith("META-INF/"):
            continue
        if "/client/" in n or n.endswith("Client.class"):
            continue
        data = zf.read(n)
        markers = [m.decode() for m in EVENT_MARKERS if m in data]
        if not markers:
            continue
        vanilla_mob = (b"ZOMBIE" in data or b"SKELETON" in data or b"Monster" in data
                       or b"Creeper" in data or b"Spider" in data)
        hijack = (b"SpawnHijack" in data or b"VanillaMobReplacement" in data
                  or b"ReplacementDefinition" in data)
        hits.append({
            "class": n[:-6].replace("/", "."),
            "events": markers,
            "vanilla_mob": vanilla_mob,
            "replacement": hijack,
        })
    return hits


def main():
    mods_dir = sys.argv[1] if len(sys.argv) > 1 and not sys.argv[1].startswith("--") else \
        r"E:/Program Files/PCL2/.minecraft/versions/1.21.1-NeoForge_21.1.268/mods"
    json_out = None
    if "--json" in sys.argv:
        json_out = sys.argv[sys.argv.index("--json") + 1]
    report = {"biome_modifiers": [], "loot": {}, "class_hits": {}}
    tags = load_biome_tags(mods_dir)
    for fname in sorted(os.listdir(mods_dir)):
        if not fname.endswith(".jar"):
            continue
        path = os.path.join(mods_dir, fname)
        try:
            zf = zipfile.ZipFile(path)
        except Exception:  # noqa: BLE001
            continue
        with zf:
            bms = scan_biome_modifiers(zf, tags)
            if bms:
                report["biome_modifiers"].extend(bms)
            loot = scan_loot_modifiers(zf, fname)
            if loot["entries"]:
                report["loot"][fname] = loot
            hits = scan_classes(zf)
            if hits:
                report["class_hits"][fname] = hits
    if json_out:
        with open(json_out, "w", encoding="utf-8") as f:
            json.dump(report, f, ensure_ascii=False, indent=2)
    # ---- 摘要 ----
    print("== biome modifiers touching shared biome tags ==")
    by_mod = {}
    for b in report["biome_modifiers"]:
        if b.get("error"):
            print("  ERR", b["file"], b["error"])
            continue
        if b["shared_biomes"]:
            by_mod.setdefault(b["mod"], []).append(b)
    for mod, items in sorted(by_mod.items()):
        print(f"[{mod}] {len(items)} modifier(s):")
        for b in items:
            desc = (b["features"] or b["entity_types"] or b["spawn_id"] or "")
            step = b["step"] or b["steps"] or ""
            print(f"   - {b['id']} type={b['type']} biomes={','.join(b['shared_biomes'])} "
                  f"target={desc} step={step}")
    print("\n== loot modifiers ==")
    for fname, loot in report["loot"].items():
        ent = sum(len(v) for v in loot["entity_tables"].values())
        chest = sum(len(v) for v in loot["chest_tables"].values())
        print(f"  {fname}: entries={loot['entries']} entity={ent} chest={chest} "
              f"replace={loot.get('replace')}")
        for t in sorted(loot["entity_tables"]):
            print(f"      entity<- {t}: {len(loot['entity_tables'][t])}")
        for t in sorted(loot["chest_tables"]):
            print(f"      chest <- {t}: {len(loot['chest_tables'][t])}")
    print("\n== class hits (entity events / replacement) ==")
    for fname, hits in report["class_hits"].items():
        for h in hits:
            flags = []
            if h["replacement"]:
                flags.append("REPLACE")
            if h["vanilla_mob"]:
                flags.append("vanilla-mob")
            print(f"  {fname}: {h['class']} events={','.join(h['events'])} {' '.join(flags)}")


if __name__ == "__main__":
    main()
