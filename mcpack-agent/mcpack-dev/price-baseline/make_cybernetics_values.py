#!/usr/bin/env python3
"""生成 cybernetics-values.json（Cybernetics 0.5.3 两个副本的箱子战利品定价，D-182）。

口径照 D-145：prices.json 存「价值」；回收 = 价值的 90%，商店 = ceil(价值×1.1)。
定价依据：与已定价的 Sandevistan（titanio 180 / 神经纤维 100 / 铝 30）及原版锚点
（铁锭 70、金锭 150、钻石 294、绿宝石 420、redstone 28、string 12）对齐。
成品义体按「部位/功率」分档；拆机义体（scavenged_*）= 同名成品 × 0.55（二手拆机价）。
输出：cybernetics-values.json  {id: {value, reason}}
用法：python make_cybernetics_values.py
"""
import json
from pathlib import Path

HERE = Path(__file__).resolve().parent

# ---- 成品 / 非拆机物品：name -> (value, reason) ----
V = {}


def add(name, value, reason):
    V[name] = (value, reason)


# 零件（12）
for n, v in [("component_led", 18), ("component_wiring", 22), ("component_diodes", 28),
             ("component_mesh", 45), ("component_plating", 50), ("component_titaniumrod", 45),
             ("component_fiberoptics", 60), ("component_actuator", 75), ("component_storage", 85),
             ("component_synthnerves", 95), ("component_ssd", 110), ("component_graphicscard", 150)]:
    add(n, v, "义体零件，工程台材料")

# 钛料
add("rawtitanium", 120, "粗钛，钛锭原料（对齐 Sandevistan 钛锭 180 的原料档）")

# 基础义体（18）
for side in ("leftarm", "rightarm", "leftleg", "rightleg"):
    add(f"basecyberware_{side}", 350, "基础义体肢体")
    add(f"basecyberware_{side}_copperplated", 380, "基础义体肢体（铜镀层）")
    add(f"basecyberware_{side}_ironplated", 420, "基础义体肢体（铁镀层）")
    add(f"basecyberware_{side}_goldplated", 520, "基础义体肢体（金镀层）")
add("basecyberware_cybereyes", 300, "基础义体义眼")
add("basecyberware_linearframe", 900, "线性框架，全身义体底座")

# 手臂升级（17）
for n, v in [("reinforcedknuckles", 220), ("pneumaticwrist", 260), ("heavyknuckles", 300),
             ("flywheel", 300), ("crafthands", 380), ("claws", 420), ("ripperclaw", 420),
             ("drillfist", 520), ("firestarter", 520), ("mantisblade_copper", 700),
             ("mantisblade_iron", 900), ("armcannon", 900), ("mantisblade_gold", 1100),
             ("arccannon", 1100), ("mantisblade_diamond", 1500), ("mantisblade_netherite", 1800),
             ("mantisblade_titanium", 2000)]:
    add(f"armupgrades_{n}", v, "手臂义体升级")

# 眼部升级（14）
for n, v in [("hudlens", 180), ("underwatervision", 180), ("zoom", 200), ("multioptics1", 250),
             ("nightvision", 250), ("biomonitor", 300), ("hudjack", 300), ("targeting", 320),
             ("navigationchip", 320), ("trajectorycalculator", 350), ("monovision", 380),
             ("multioptics2", 380), ("multioptics3", 520), ("multioptics4", 700)]:
    add(f"eyeupgrades_{n}", v, "义眼升级模块")

# 骨骼升级（9）
for n, v in [("boneflex", 260), ("bonelacing", 320), ("bonebattery", 420), ("cyberskull", 420),
             ("piezo", 500), ("spinalinjector", 520), ("capacitorframe", 600), ("elytra", 900),
             ("sandevistan", 1600)]:
    add(f"boneupgrades_{n}", v, "骨骼义体升级")

# 脑部升级（17）
for n, v in [("coaxialport", 380), ("chipwareslots", 420), ("enderjammer", 420), ("eyeofdefender", 420),
             ("iceprotocol", 520), ("neuralprocessor", 520), ("neuralcontextualizer", 520),
             ("ramdeck", 520), ("spelljammer", 520), ("idem", 600), ("matrix", 600),
             ("consciousnesstransmitter", 700), ("kerenzikov", 700), ("cyberbrain", 800),
             ("berserk", 900), ("corticalstack", 900), ("cyberdeck", 1500)]:
    add(f"brainupgrades_{n}", v, "脑部义体升级")

# 心脏（7）
for n, v in [("platelets", 300), ("coupler", 380), ("creeperheart", 420), ("defibrillator", 420),
             ("stemcell", 420), ("cyberheart", 700), ("anomaly", 900)]:
    add(f"heartupgrades_{n}", v, "心脏义体升级")

# 肺（4）
for n, v in [("oxygen", 320), ("hyperoxygenation", 320), ("vampyres", 320), ("synthlungs", 520)]:
    add(f"lungsupgrades_{n}", v, "肺部义体升级")

# 肌肉（4）
for n, v in [("ballisticgel", 300), ("reinforcedtendons", 320), ("synthmuscle", 420),
             ("wiredreflexes", 520)]:
    add(f"muscleupgrades_{n}", v, "肌肉义体升级")

# 皮肤（15）
for n, v in [("immuno", 260), ("sweat", 260), ("synthskin", 300), ("faceplate", 300),
             ("syntheticsetules", 300), ("chromatophores", 320), ("metalplating", 380),
             ("arterialturbine", 380), ("empthreading", 420), ("solarskin", 420),
             ("subdermalspikes", 420), ("ultraviolent", 420), ("manaskin", 520),
             ("subdermalarmor", 520), ("netheriteplating", 700)]:
    add(f"skinupgrades_{n}", v, "皮肤义体升级")

# 腿（6）
for n, v in [("anklebracers", 220), ("metaldetector", 220), ("jumpboost", 260),
             ("ocelotpaws", 260), ("spurs", 260), ("propellers", 320)]:
    add(f"legupgrades_{n}", v, "腿部义体升级")

# 内脏/能源（13，含两个不带 s 的重复键）
for n, v in [("adrenaline", 420), ("battery", 420), ("metabolic", 380), ("liverfilter", 320),
             ("oregrinder", 420), ("dualisticconverter", 520), ("heatengine", 520),
             ("manabattery", 520), ("densebattery", 600), ("magiccatalyst", 600),
             ("diamondwaferstack", 700), ("creativebattery", 800)]:
    add(f"organsupgrades_{n}", v, "内脏/能源义体升级")
add("organsupgrade_densebattery", 600, "内脏/能源义体升级（重复键）")
add("organsupgrade_creativebattery", 800, "内脏/能源义体升级（重复键）")

# 人体部件（13）
for n, v in [("skin", 60), ("muscle", 80), ("intestines", 100), ("leftarm", 120), ("rightarm", 120),
             ("leftleg", 120), ("rightleg", 120), ("eyeballs", 160), ("liver", 180),
             ("lungs", 260), ("skeleton", 260), ("heart", 320), ("brain", 400)]:
    add(f"bodypart_{n}", v, "人体部件（手术/移植用）")

# 数据碎片（38）
for c in ("black", "blue", "brown", "cyan", "gray", "green", "orange", "pink", "purple", "red", "yellow"):
    add(f"data_shard_{c}", 12, "空白数据碎片")
add("data_shard_game_chess", 45, "小游戏数据碎片")
add("data_shard_game_minesweeper", 45, "小游戏数据碎片")
add("data_shard_microprograms", 400, "微程序开发库（存赛博空间下载的微程序）")
for n in ("ai_chat", "chromatophore_field_note", "cpu_install", "cyberchems", "cyberdeck_security_brief",
          "cyberpsycho_transcript", "datura", "dense_battery_ad", "drillfist_ad", "fbc_guide",
          "getting_started", "house_rules", "idem_article", "immunosuppressor_advisory", "lunch_break",
          "mom_im_fine", "omniscient_optics_ad", "private_ward_report", "robosurgeon_manual",
          "sunset_shift", "surgery_table_manual", "the_breach", "the_raise", "wait_your_turn"):
    add(f"data_shard_infolog_{n}", 15, "信息日志碎片（文本）")
add("quickhack_shard", 250, "快速破解程序碎片（编译好的 .exe）")

# 微程序（41）
for n in ("active_cyberware", "arms", "auditory", "cyberdeck", "cyberoptics", "dermal", "highest_draw",
          "internal_organs", "legs", "motor_control", "neural_system", "power_system", "processor",
          "random_implant", "skeleton", "system_all"):
    add(f"microprogram_{n}", 60, "微程序·目标")
for n in ("ping", "toggle_off", "toggle_on", "trace", "purge", "spike"):
    add(f"microprogram_{n}", 80, "微程序·功能（低）")
for n in ("drain", "loop", "malfunction", "reboot", "overclock"):
    add(f"microprogram_{n}", 100, "微程序·功能（中）")
for n in ("burnout", "corrupt", "desync"):
    add(f"microprogram_{n}", 130, "微程序·功能（高）")
for n, v in [("delay", 80), ("silent", 90), ("duration_plus", 100), ("randomize", 100),
             ("efficiency", 110), ("intensity_plus", 110), ("cascade", 120), ("persistent", 120),
             ("repeat", 120), ("contagion", 130), ("duration_plus_plus", 140)]:
    add(f"microprogram_{n}", v, "微程序·修饰")

# 宏程序（14）
for n, v in [("ping", 140), ("basic_armor", 180), ("ddos", 180), ("data_miner", 220),
             ("secure_shell", 220), ("bit_crusher", 260), ("firewall", 260), ("intermediate_armor", 260),
             ("packet_sniffer", 260), ("vpn_shroud", 260), ("stack_overflow", 300),
             ("icebreaker", 320), ("advanced_armor", 360), ("banhammer", 420),
             ("administrator_access_armor", 520)]:
    add(f"macroprogram_{n}", v, "宏程序（赛博空间工具/武器）")

# 其它
add("emp_grenade", 80, "EMP 手雷")
add("empty_autoinjector", 40, "空注射器")
add("neuropozyne_autoinjector", 240, "Neuropozyne 注射器（免疫抑制剂，撑一天）")
add("potion_autoinjector", 120, "药水注射器")
add("link_cable", 180, "连接线（jack in 服务器用）")

# ---- 拆机版：scavenged_* = 成品 × 0.55（四舍五入到 5）----
SCAV_RATE = 0.55


def base_for(scav_name):
    """scavenged_xxx -> 找成品 V 里后缀匹配 xxx 的那条（最长后缀优先）。"""
    body = scav_name[len("scavenged_"):]
    cands = [k for k in V if k == body or k.endswith("_" + body)]
    if not cands:
        return None
    return max(cands, key=len)


def main():
    # 从 NBT 箱子战利品清单里读 item id（chest_loot_items.json 是扫描产物）
    loot = json.loads(Path(
        r"C:\Users\Administrator\AppData\Local\hermes\profiles\mcpack\cache\scratch\chest_loot_items.json"
    ).read_text(encoding="utf-8"))
    out = {}
    unmatched = []
    for full in loot:
        ns, name = full.split(":", 1)
        if ns != "createcybernetics":
            continue
        if name.startswith("scavenged_"):
            base = base_for(name)
            if base is None:
                unmatched.append(name)
                continue
            fv = V[base][0]
            v = max(20, int(round(fv * SCAV_RATE / 5.0)) * 5)
            out[full] = {"value": v, "reason": f"拆机义体（成品 {base} 的 {int(SCAV_RATE*100)}%）"}
        else:
            if name not in V:
                unmatched.append(name)
                continue
            v, r = V[name]
            out[full] = {"value": v, "reason": r}
    out_path = HERE / "cybernetics-values.json"
    out_path.write_text(json.dumps(out, ensure_ascii=False, indent=1), encoding="utf-8")
    print("priced", len(out), "of", sum(1 for x in loot if x.startswith("createcybernetics:")))
    if unmatched:
        print("UNMATCHED:", unmatched)


if __name__ == "__main__":
    main()
