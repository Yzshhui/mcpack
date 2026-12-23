#!/usr/bin/env python3
"""价目审计/复算共用的 jar 读取（2026-12-23，D-243）。

要点：tag 是跨 jar **合并**的（原版 + 各 mod 的 data/<ns>/tags/item/*.json 叠加，
带 "replace": true 的才整份替换）——直接按 key 覆盖会把原版 #minecraft:planks 只剩一个 mod 成员。
"""
import json
import zipfile
from pathlib import Path

CLIENT = Path(r"E:\Program Files\PCL2\.minecraft\libraries\net\minecraft\client\1.21.1-20240808.144430\client-1.21.1-20240808.144430-extra.jar")
MODS = Path(r"E:\Program Files\PCL2\.minecraft\versions\1.21.1-NeoForge_21.1.268\mods")
PRICES = Path(r"E:\Hermes_Program_WorkSpace\mcpack-dev\economy\src\main\resources\data\mcpack_economy\prices.json")


def load_pack(jars=None):
    jars = jars or ([CLIENT] + sorted(MODS.glob("*.jar")))
    recipes, tags = {}, {}
    for jar in jars:
        try:
            zf = zipfile.ZipFile(jar)
        except Exception:
            continue
        with zf:
            for name in zf.namelist():
                if not name.endswith(".json") or not name.startswith("data/"):
                    continue
                parts = name.split("/")
                if len(parts) < 4:
                    continue
                ns, kind = parts[1], parts[2]
                if kind in ("recipe", "recipes"):
                    rel = name.split(f"/{kind}/", 1)[1][:-5]
                    try:
                        recipes[(ns, rel)] = json.loads(zf.read(name))
                    except Exception:
                        pass
                elif kind == "tags" and len(parts) >= 5 and parts[3] in ("item", "items"):
                    rel = name.split(f"/{parts[3]}/", 1)[1][:-5]
                    try:
                        body = json.loads(zf.read(name))
                    except Exception:
                        continue
                    key = f"#{ns}:{rel}"
                    vals = body.get("values", [])
                    if body.get("replace"):
                        tags[key] = list(vals)
                    else:
                        tags.setdefault(key, [])
                        tags[key].extend(vals)
    return recipes, tags


def tag_members(tags, tag, seen=None):
    seen = seen if seen is not None else set()
    if tag in seen:
        return []
    seen.add(tag)
    out = []
    for v in tags.get(tag, []):
        if isinstance(v, str):
            out.extend(tag_members(tags, v, seen) if v.startswith("#") else [v])
        elif isinstance(v, dict):
            n = v.get("id")
            if n:
                out.extend(tag_members(tags, n, seen) if n.startswith("#") else [n])
    return out
