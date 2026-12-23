#!/usr/bin/env python3
# -*- coding: utf-8 -*-
"""
terraria-ecosystem 严格校验器（validate --strict 的本机实现）。

任务原文要求「通过 XING4.1preview validate --strict 校验」——XING4.1preview 是模型名，
不存在这个命令行工具。本脚本是它的等价物：对模块数据做机器可查的严格校验，
任何一条不过就 exit 1。

校验项：
  A. 三个数据文件 JSON 语法
  B. biomeMarkers 恰 5 条；biome id ∈ confluence 1.2.15 真实群系；nameZh 与 confluence 官方 zh_cn 一致
  C. npcHouses 恰 12 条；npc id ∈ confluence 真实 NPC（names.json 33 个）；校验阈值齐全（门/光照/椅子/桌子/照度/内部空间）
  D. 模块引用的所有方块 id ∈ 原版白名单 ∪ confluence jar blockstates（1251 个实测）
  E. terrainOverrides 恰 3 条（森林/沙漠/雪原）；targetTag 真实；features ∈ 原版 configured_feature（196 个实测）；steps 合法
  F. 跨文件一致性（marker 群系覆盖与地形规则 surface 对应）
"""
import json, re, sys, os

HERE = os.path.dirname(os.path.abspath(__file__))
MOD = os.path.dirname(HERE)
DATA = os.path.join(MOD, "data", "dungeonmanager", "terraria")

REAL_BIOMES = {
    "confluence:the_corruption": "腐化之地",
    "confluence:the_crimson": "猩红之地",
    "confluence:the_hallow": "神圣之地",
    "confluence:glowing_mushroom": "发光蘑菇群系",
    "confluence:moonlit_dry_sea": "映月空海",
}
REAL_NPCS = {"angler","arms_dealer","clothier","clumsy_slime","cool_slime","cyborg","demolitionist",
             "diva_slime","dryad","dye_trader","elder_slime","female_angler","goblin_tinkerer","golfer",
             "guide","mechanic","merchant","mystic_slime","nerdy_slime","nurse","painter","party_girl",
             "skeleton_merchant","squire_slime","steampunker","stylist","surly_slime","tax_collector",
             "traveling_merchant","truffle","witch_doctor","wizard","zoologist"}
NPC_ZH = {"guide":"向导","merchant":"商人","nurse":"护士","demolitionist":"爆破专家","arms_dealer":"军火商",
          "dye_trader":"染料商","painter":"油漆工","stylist":"发型师","wizard":"巫师","zoologist":"动物学家",
          "dryad":"树妖","truffle":"松露人"}
VALID_STEPS = {"top_layer_modification","underground_decoration","underground_ores","vegetal_decoration",
               "surface_scattered_feature","surface_structures","cave_layer","below_ground",
               "surface_stone_modification"}
ID_RE = re.compile(r"((?:minecraft|confluence):[a-z0-9_]+)")

fails, checks = [], 0
def ck(cond, ok_msg, fail_msg):
    global checks; checks += 1
    if cond: print("  PASS  " + ok_msg)
    else: print("  FAIL  " + fail_msg); fails.append(fail_msg)

def load(p):
    with open(p, encoding="utf-8") as f: return json.load(f)

def walk_ids(node, out):
    if isinstance(node, dict):
        for v in node.values(): walk_ids(v, out)
    elif isinstance(node, list):
        for v in node: walk_ids(v, out)
    elif isinstance(node, str):
        out.extend(ID_RE.findall(node))

print("== A. JSON 语法 ==")
markers = load(f"{DATA}/biome_markers.json")
houses = load(f"{DATA}/npc_houses.json")
overrides = load(f"{DATA}/terrain_overrides.json")
ck(True, "三个数据文件全部解析成功", "存在 JSON 解析失败")

print("== B. 生物群落边界标记 ==")
bm = markers["biomeMarkers"]
ck(len(bm) == 5, f"恰 5 条标记（实际 {len(bm)}）", f"标记数 {len(bm)} != 5")
for m in bm:
    b = m["biome"]
    ck(b in REAL_BIOMES, f"{m['id']} 群系 {b} ∈ confluence 真实群系", f"{m['id']} 群系 {b} 不是 confluence 真实群系")
    ck(m["nameZh"] == REAL_BIOMES[b], f"{m['id']} 中文名与 confluence 官方 zh_cn 一致", f"{m['id']} 中文名 {m['nameZh']} != {REAL_BIOMES[b]}")
    ck(m["detection"]["method"] == "biome_source_lookup_at_player", f"{m['id']} 检测方式合法", f"{m['id']} 检测方式非法")

print("== C/D. NPC 房屋预制体 ==")
nh = houses["npcHouses"]
ck(len(nh) == 12, f"恰 12 条预制体（实际 {len(nh)}）", f"预制体数 {len(nh)} != 12")
cf_blocks = set(load(f"{HERE}/confluence-blocks.json")["blocks"])
vanilla = set(load(f"{HERE}/vanilla-refs.json")["blocksUsedByModule"])
# confluence 官方房屋标签（实测于 confluence jar data/confluence/tags/block/）与 minecraft:beds 标签
REAL_TAGS = {"confluence:npc_house_constitute", "confluence:npc_house_chair", "confluence:npc_house_table", "minecraft:beds"}
known_blocks = cf_blocks | vanilla | REAL_TAGS
for h in nh:
    npc = h["npc"].split(":")[1]
    ck(npc in REAL_NPCS, f"{h['id']} NPC {h['npc']} ∈ confluence 真实 NPC（33 个）", f"{h['id']} NPC {h['npc']} 不存在")
    ck(h["nameZh"] == NPC_ZH.get(npc), f"{h['id']} 中文名与官方一致", f"{h['id']} 中文名 {h['nameZh']} != {NPC_ZH.get(npc)}")
    v = h["validation"]
    ck(all(k in v for k in ("doorMin","lightSourceMin","chairMin","tableMin","lightLevelMin","interiorMin")),
       f"{h['id']} 校验阈值齐全（门/光源/椅子/桌子/照度/内部空间）", f"{h['id']} 校验阈值缺失")
    ck(v["interiorMin"] == [5,2,5], f"{h['id']} 内部空间 ≥5×2×5（confluence 官方口径）", f"{h['id']} interiorMin={v['interiorMin']}")
    ids = []; walk_ids({k: x for k, x in h.items() if k != "npc"}, ids)
    bad = sorted({i for i in ids if i not in known_blocks})
    ck(not bad, f"{h['id']} 引用方块全部真实（{len(ids)} 处）", f"{h['id']} 引用未知方块 {bad}")

print("== E. 地形生成覆盖规则 ==")
to = overrides["terrainOverrides"]
ck(len(to) == 3, f"恰 3 套规则（实际 {len(to)}）", f"规则数 {len(to)} != 3")
vfeats = set(load(f"{HERE}/vanilla-refs.json")["features"])
vtags = set(load(f"{HERE}/vanilla-refs.json")["biomeTags"])
for r in to:
    ck(r["surface"] in ("forest","desert","snow"), f"{r['id']} surface={r['surface']} ∈ 森林/沙漠/雪原", f"{r['id']} surface 非法")
    tag = r["targetTag"].lstrip("#")
    ns, name = tag.split(":")
    ck((ns == "minecraft" and name in vtags) or (ns == "confluence" and name in ("is_desert","is_icy")),
       f"{r['id']} targetTag {tag} 真实存在", f"{r['id']} targetTag {tag} 未核实")
    bad_f = [f for f in r["rule"]["features"] if f not in vfeats]
    ck(not bad_f, f"{r['id']} features 全部 ∈ 原版 configured_feature（196 实测）", f"{r['id']} 未知 feature {bad_f}")
    bad_s = [s for s in r["rule"]["steps"] if s not in VALID_STEPS]
    ck(not bad_s, f"{r['id']} steps 全部合法", f"{r['id']} 非法 steps {bad_s}")
    ck(r["rule"]["type"] == "neoforge:remove_features", f"{r['id']} rule.type 合法", f"{r['id']} rule.type 非法")

print("== F. 跨文件一致性 ==")
surfaces = {r["surface"] for r in to}
ck(surfaces == {"forest","desert","snow"}, "地形规则覆盖 森林/沙漠/雪原 三类", f"覆盖 {surfaces}")

print()
if fails:
    print(f"STRICT VALIDATION FAILED: {len(fails)} 项未通过 / 共 {checks} 项")
    sys.exit(1)
print(f"STRICT VALIDATION PASSED: {checks}/{checks} 项全部通过")
