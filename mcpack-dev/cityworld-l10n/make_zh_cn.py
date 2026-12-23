#!/usr/bin/env python3
"""生成 cityworld / cityworld_cyberpunk 的 zh_cn 语言文件 + 资源包 zip（2026-12-23，D-250；2026-12-24 复核）。

源：两个 jar 的 assets/<ns>/lang/en_us.json（只有 en_us，无 zh_cn），直接从 jar 读取。
产物：mcpack-dev/cityworld-l10n/zh_cn/{cityworld,cityworld_cyberpunk}.json + cityworld_zh_cn.zip
"""
import json
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
OUT = HERE / "zh_cn"
OUT.mkdir(parents=True, exist_ok=True)

# 实例 mods 目录（直接读 jar 内的 en_us.json，不依赖本地副本）
MODS = Path(r"E:\Program Files\PCL2\.minecraft\versions\1.21.1-NeoForge_21.1.268\mods")
JARS = {
    "cityworld_cyberpunk": MODS / "cityworld_cyberpunk-1.0.1+mc1.21.1.jar",
    "cityworld": MODS / "cityworld-7.7.1+mc1.21.1.jar",
}

CYBER = {
    # ---- 方块 161 ----
    "air_conditioner": "空调外机", "amber_glass": "琥珀玻璃", "amber_neon": "琥珀霓虹灯",
    "amber_neon_sign": "琥珀霓虹招牌", "asphalt": "沥青", "asphalt_crosswalk": "沥青斑马线",
    "asphalt_half_broken_line": "沥青半虚线", "asphalt_half_line": "沥青半实线",
    "asphalt_manhole": "沥青井盖", "asphalt_slab": "沥青台阶",
    "asphalt_slab_half_broken_line": "沥青台阶半虚线", "asphalt_slab_kerb": "沥青台阶路缘",
    "banner_bracket": "旗杆挂架", "billboard": "广告牌面板", "black_leather_sofa": "黑色皮沙发",
    "black_marble": "黑色大理石", "black_office_chair": "黑色办公椅", "blue_neon": "蓝色霓虹灯",
    "blue_neon_sign": "蓝色霓虹招牌", "cable_bracket": "线缆挂架", "carbon_panel": "碳纤维板",
    "cardboard_boxes": "纸箱堆", "chainlink_fence": "铁丝网围栏", "chainlink_fence_gate": "铁丝网围栏门",
    "chrome_plating": "镀铬板", "corporate_glass": "企业幕墙玻璃", "corrugated_fence": "波纹铁皮围栏",
    "corrugated_fence_gate": "波纹铁皮围栏门", "crane_cable": "吊机钢缆", "crane_grab": "吊机抓斗",
    "crane_hook": "吊机吊钩", "crane_magnet": "起重磁铁", "crate_stack": "木箱堆",
    "crt_terminal": "老式终端", "cyan_neon": "青色霓虹灯", "cyan_neon_sign": "青色霓虹招牌",
    "dark_cabinet": "深色复合柜", "dark_concrete": "深色混凝土", "dark_metal_panel": "深色金属板",
    "desktop_computer": "旧电脑", "dumpster": "垃圾箱", "executive_desk": "高管办公桌",
    "exhaust_fan": "排风扇", "failing_amber_neon": "坏掉的琥珀霓虹灯",
    "failing_blue_neon": "坏掉的蓝色霓虹灯", "failing_cyan_neon": "坏掉的青色霓虹灯",
    "failing_green_neon": "坏掉的绿色霓虹灯", "failing_pink_neon": "坏掉的粉色霓虹灯",
    "failing_purple_neon": "坏掉的紫色霓虹灯", "failing_white_neon": "坏掉的白色霓虹灯",
    "festoon_bracket": "灯串挂架", "fire_escape_grate": "消防梯格栅", "fire_escape_railing": "消防梯栏杆",
    "fire_escape_stairs": "消防梯", "flattened_cardboard": "压扁的纸板", "folding_table": "折叠桌",
    "food_truck": "餐车", "garbage_can": "垃圾桶", "glass_door": "玻璃门", "glass_table": "玻璃桌",
    "graffiti": "涂鸦", "green_marble": "绿色大理石", "green_neon": "绿色霓虹灯",
    "green_neon_sign": "绿色霓虹招牌", "grey_cabinet": "灰色复合柜", "grimy_concrete": "污渍混凝土",
    "grimy_tiles": "污渍瓷砖", "gunmetal_plating": "炮铜镀板", "hologram": "全息块",
    "hologram.of": "全息%s", "junction_box": "配电箱", "kiosk": "面摊亭", "kiosk_stool": "圆凳",
    "laptop": "笔记本电脑", "leather_sofa": "皮沙发", "light_truss": "灯架桁架",
    "market_paving": "集市铺地", "market_paving_slab": "集市铺地台阶", "market_stall": "集市摊位",
    "metal_bench": "金属长椅", "metal_desk": "钢制办公桌", "metal_ladder": "金属梯",
    "metal_locker": "凹陷储物柜", "mirror_glass": "镜面玻璃", "neon_hanging_sign": "霓虹悬挂招牌",
    "neon_sign": "霓虹招牌", "neon_wall_hanging_sign": "霓虹墙挂招牌", "neon_wall_sign": "霓虹墙招牌",
    "obsidian_panel": "黑曜石板", "office_chair": "办公椅", "old_tv": "老式电视",
    "patched_sheet_metal": "补丁铁皮", "paving_slab": "铺地台阶", "paving_slabs": "铺地石板",
    "pink_neon": "粉色霓虹灯", "pink_neon_sign": "粉色霓虹招牌", "plastic_chair": "塑料椅",
    "polished_black_marble": "抛光黑色大理石", "polished_white_marble": "抛光白色大理石",
    "power_cable": "电力线缆", "purple_neon": "紫色霓虹灯", "purple_neon_sign": "紫色霓虹招牌",
    "raked_sand": "耙纹沙地", "rat_cage": "鼠笼", "red_neon": "红色霓虹灯",
    "red_neon_sign": "红色霓虹招牌", "red_plastic_chair": "红色塑料椅", "ribbed_steel": "肋纹钢",
    "rubbish_bags": "垃圾袋堆", "rusted_panel": "锈蚀板", "rusted_ribbed_steel": "锈蚀肋纹钢",
    "rusty_chainlink_fence": "锈铁丝网围栏", "rusty_chainlink_fence_gate": "锈铁丝网围栏门",
    "rusty_corrugated_fence": "锈波纹铁皮围栏", "rusty_corrugated_fence_gate": "锈波纹铁皮围栏门",
    "rusty_metal_ladder": "锈金属梯", "rusty_post": "锈立柱", "rusty_sheet_fence": "锈铁皮围栏",
    "rusty_sheet_fence_gate": "锈铁皮围栏门", "rusty_truss": "锈桁架", "satellite_dish": "卫星天线",
    "seamless_glass": "无缝玻璃", "seamless_glass_pane": "无缝玻璃板", "searchlight": "探照灯",
    "server_rack": "服务器机架", "sheet_fence": "铁皮围栏", "sheet_fence_gate": "铁皮围栏门",
    "sidewalk_step": "路缘石", "sleek_cabinet": "复合柜", "smoked_glass": "烟熏玻璃",
    "stained_concrete": "染色混凝土", "statue_plinth": "雕像基座", "steel_post": "钢立柱",
    "steel_truss": "钢桁架", "stepping_stone": "踏脚石", "street_light": "路灯", "tv_stack": "电视堆",
    "vending_machine": "自动售货机", "vent_box": "通风箱", "vent_grille": "通风格栅",
    "vent_plate": "通风板", "wall_duct": "墙面风管", "wall_pipe": "墙面管道", "wall_screen": "墙面屏幕",
    "wall_vending_machine": "壁挂售货机", "warning_light": "警示灯", "wet_roots": "湿树根",
    "whip_aerial": "鞭状天线", "white_composite_panel": "白色复合板", "white_marble": "白色大理石",
    "white_neon": "白色霓虹灯", "white_neon_sign": "白色霓虹招牌", "workstation": "工作台",
    "worn_chainlink_fence": "磨损铁丝网围栏", "worn_chainlink_fence_gate": "磨损铁丝网围栏门",
    "worn_corrugated_fence": "磨损波纹铁皮围栏", "worn_corrugated_fence_gate": "磨损波纹铁皮围栏门",
    "worn_sheet_fence": "磨损铁皮围栏", "worn_sheet_fence_gate": "磨损铁皮围栏门",
    "worn_sofa": "旧沙发", "yagi_aerial": "八木天线",
    # ---- 物品 36 ----
    "cable_spool": "线缆卷", "cable_spool.cut": "这个挂架的线被剪断了",
    "cable_spool.hung": "线缆已挂好", "cable_spool.lost": "第一个挂架不见了，或者不是同一种",
    "cable_spool.started": "线缆起点已记下：现在点另一头的挂架",
    "cable_spool.too_far": "太远了：一卷线最远 32 格",
    "food_truck_red": "红色餐车", "food_truck_white": "白色餐车", "holographic_plate": "全息板",
    "hover_car": "通勤悬浮车", "hover_car.black": "黑色通勤悬浮车", "hover_car.blue": "蓝色通勤悬浮车",
    "hover_car.red": "红色通勤悬浮车", "hover_car.white": "白色通勤悬浮车",
    "hover_car.yellow": "黄色通勤悬浮车",
    "hover_car_executive": "高管悬浮车", "hover_car_executive.black": "黑色高管悬浮车",
    "hover_car_executive.blue": "蓝色高管悬浮车", "hover_car_executive.red": "红色高管悬浮车",
    "hover_car_executive.white": "白色高管悬浮车", "hover_car_executive.yellow": "黄色高管悬浮车",
    "hover_car_outrider": "游骑悬浮车", "hover_car_outrider.black": "黑色游骑悬浮车",
    "hover_car_outrider.blue": "蓝色游骑悬浮车", "hover_car_outrider.red": "红色游骑悬浮车",
    "hover_car_outrider.white": "白色游骑悬浮车", "hover_car_outrider.yellow": "黄色游骑悬浮车",
    "kiosk_news": "报刊亭", "kiosk_parts": "零件亭", "kiosk_tea": "茶摊亭",
    "market_stall_blue": "蓝色集市摊位", "market_stall_green": "绿色集市摊位",
    "market_stall_yellow": "黄色集市摊位", "rat_bed": "鼠窝", "rat_spawn_egg": "鼠刷怪蛋",
    "rat_tube": "鼠道管",
    # ---- 实体 / 村民职业 ----
    "entity.holo_figure": "全息人影", "entity.hover_car": "悬浮车", "entity.rat": "鼠",
    "entity.seat": "座位", "entity.minecraft.villager.newsagent": "报贩",
    "entity.minecraft.villager.noodle_vendor": "面摊贩", "entity.minecraft.villager.parts_dealer": "零件商",
    "entity.minecraft.villager.tea_seller": "茶贩",
    # ---- 配置 ----
    "holographicStatues": "全息雕像",
    "holographicStatues.tooltip": "雕像里有多少是蓝光人影而不是实体。",
    "playerStatues": "玩家雕像",
    "playerStatues.tooltip": "雕像基座上立着曾在这个世界玩过的人的放大形象（用他们的皮肤）。关掉：基座空着。",
    "statuePlayers": "雕像玩家",
    "statuePlayers.tooltip": "除了在本世界玩过的人，还要立雕像的玩家（按 Minecraft 名）。",
    "statueSize": "雕像尺寸",
    "statueSize.tooltip": "雕像按真人多少倍高。",
    "steadyLights": "稳定灯光",
    "steadyLights.tooltip": "霓虹灯管不闪、灯不眨、屏幕不花，广告牌只停一帧。给受不了闪灯的人。",
    "title": "CityWorld：赛博朋克",
    # ---- 字幕 / 生成器 / 物品组 ----
    "rat.death": "鼠死亡", "rat.hurt": "鼠尖叫", "rat.squeak": "鼠吱吱叫",
    "generator.cyberpunk": "CityWorld：赛博朋克", "itemGroup": "CityWorld：赛博朋克",
    # ---- 画 68 张（标题）----
    "painting.ad_equaliser.title": "均衡器", "painting.ad_equaliser_2x2.title": "均衡器",
    "painting.ad_eye.title": "眼睛", "painting.ad_eye_3x3.title": "眼睛",
    "painting.ad_glitch_2x1.title": "故障", "painting.ad_noodles_2x1.title": "面",
    "painting.ad_nosignal_4x2.title": "无信号", "painting.ad_orbital_2x1.title": "轨道",
    "painting.ad_rain_2x3.title": "雨", "painting.ad_sale_2x1.title": "促销",
    "painting.ad_soda_2x3.title": "汽水", "painting.ad_sushi_2x1.title": "寿司",
    "painting.ad_ticker_4x2.title": "行情条", "painting.ad_transit_2x3.title": "交通",
    "painting.ad_weather_4x2.title": "天气", "painting.ad_wire_4x2.title": "线缆",
    "painting.after_rain_3x3.title": "雨停之后", "painting.approved_balance_1x1.title": "批准的天平",
    "painting.bonsai_1x1.title": "借来的春天", "painting.borrowed_stars_4x2.title": "借星运河",
    "painting.boxing_night_2x2.title": "拳台打烊后", "painting.circuit.title": "电路板",
    "painting.circuit_2x2.title": "电路板·大", "painting.circuit_map_2x2.title": "城市即电路",
    "painting.company_sun_3x3.title": "公司太阳", "painting.courier_bike_1x2.title": "夜间配送",
    "painting.glyph_cyan.title": "招牌·青", "painting.glyph_pink.title": "招牌·粉",
    "painting.glyphs_1x2.title": "招牌·粉", "painting.glyphs_2x1.title": "招牌·青",
    "painting.green_room_1x2.title": "绿房间", "painting.grid.title": "地平线",
    "painting.grid_2x2.title": "地平线·大", "painting.grid_horizon_2x1.title": "透视中的明天",
    "painting.koi_1x1.title": "水的记忆", "painting.last_bowl_2x1.title": "最后一碗",
    "painting.last_light_1x1.title": "82 层的最后一盏灯", "painting.last_orchard_4x2.title": "最后的果园",
    "painting.long_rain_2x2.title": "漫长的雨", "painting.long_way_home_2x3.title": "回家的长路",
    "painting.lower_canal_2x1.title": "下水道", "painting.midnight_exchange_4x2.title": "午夜交易",
    "painting.missing_cat_1x1.title": "你见过皮普吗？", "painting.moon_pond_2x2.title": "月池",
    "painting.moth_1x1.title": "夜访者", "painting.oranges_1x1.title": "三颗小太阳",
    "painting.personal_flight_2x3.title": "私人飞行·C 版", "painting.rain_window_2x2.title": "雨窗外的路灯",
    "painting.rat_gilt_1x1.title": "管道之王", "painting.rat_patron_3x3.title": "管道的守护者",
    "painting.remembered_mountain_1x2.title": "记忆中的山", "painting.scanline_face_1x1.title": "残像 07",
    "painting.signal_self_2x2.title": "信号／自我", "painting.skyline.title": "堆叠之上的日落",
    "painting.skyline_4x2.title": "堆叠之上的日落·二", "painting.skyline_sunset_4x2.title": "堆叠之上的日落",
    "painting.slow_freight_1x2.title": "慢货运", "painting.specimen_09_2x3.title": "标本 09",
    "painting.static_bloom_2x2.title": "静电绽放——地下室场", "painting.sunset_wires_2x1.title": "线缆下的日落",
    "painting.tea_break_1x1.title": "安静的班次", "painting.tower_blueprint_1x2.title": "垂直未来",
    "painting.transit_map_2x1.title": "回家的路线", "painting.tunnel_car_2x1.title": "进站",
    "painting.visor.title": "面罩", "painting.visor_2x2.title": "面罩·大",
    "painting.visor_figure_1x2.title": "面罩之下", "painting.weather_office_2x2.title": "天总会放晴",
}

CITYWORLD = {
    "city": "CityWorld", "floating": "CityWorld：浮空",
    "flooded": "CityWorld：水淹", "snowdunes": "CityWorld：雪丘",
    "sanddunes": "CityWorld：沙丘", "astral": "CityWorld：星界",
    "maze": "CityWorld：迷宫", "nature": "CityWorld：自然",
    "metro": "CityWorld：地铁", "sparse": "CityWorld：稀疏",
    "destroyed": "CityWorld：废墟", "classic": "CityWorld：经典",
    "apocalypse": "CityWorld：末日",
    "cityworld.customize.title": "CityWorld 设置", "cityworld.customize.style": "世界风格",
    "cityworld.style.classic": "经典", "cityworld.style.modern": "现代", "cityworld.style.floating": "浮空",
    "cityworld.style.flooded": "水淹", "cityworld.style.snowdunes": "雪丘",
    "cityworld.style.sanddunes": "沙丘", "cityworld.style.astral": "星界", "cityworld.style.maze": "迷宫",
    "cityworld.style.nature": "自然", "cityworld.style.metro": "地铁", "cityworld.style.sparse": "稀疏",
    "cityworld.style.destroyed": "废墟", "cityworld.style.apocalypse": "末日",
    "cityworld.lock.world_type": "被本整合包锁定（config/cityworld-startup.toml）",
    "cityworld.lock.style": "世界类型被本整合包锁定，风格也跟着锁",
}


def _short(key, ns):
    for prefix in (f"block.{ns}.", f"item.{ns}.", f"entity.minecraft.villager.{ns}.",
                   f"entity.{ns}.", f"subtitles.{ns}.", f"generator.{ns}.", f"painting.{ns}.",
                   f"{ns}.configuration.", "cityworld."):
        if key.startswith(prefix):
            return key[len(prefix):]
    if key == f"itemGroup.{ns}":
        return "itemGroup"
    return key


def build(ns, table, jar_path):
    with zipfile.ZipFile(jar_path) as j:
        en = json.loads(j.read(f"assets/{ns}/lang/en_us.json").decode("utf-8"))
    norm = {}
    for k, v in table.items():
        for pre in ("painting.", "entity.minecraft.villager.", "entity.", "generator."):
            if k.startswith(pre):
                k = k[len(pre):]
                break
        norm[k] = v
    out = {}
    missing = []
    for k, v in en.items():
        if k.startswith("painting.") and k.endswith(".author"):
            out[k] = "CityWorld：赛博朋克"
            continue
        short = _short(k, ns)
        if short in norm:
            out[k] = norm[short]
        elif k in norm:
            out[k] = norm[k]
        else:
            missing.append(k)
    (OUT / f"{ns}.json").write_text(json.dumps(out, ensure_ascii=False, indent=1), encoding="utf-8")
    print(ns, "keys", len(en), "translated", len(out), "missing", len(missing), missing[:10])
    return out


def main():
    c1 = build("cityworld_cyberpunk", CYBER, JARS["cityworld_cyberpunk"])
    c2 = build("cityworld", CITYWORLD, JARS["cityworld"])
    pack = HERE / "cityworld_zh_cn.zip"
    with zipfile.ZipFile(pack, "w", zipfile.ZIP_DEFLATED) as z:
        z.writestr("pack.mcmeta", json.dumps({
            "pack": {"pack_format": 34, "supported_formats": [34, 34],
                     "description": "CityWorld / CityWorld: Cyberpunk 简体中文（方块+物品+画+配置）"}
        }, ensure_ascii=False, indent=2))
        z.write(OUT / "cityworld_cyberpunk.json", "assets/cityworld_cyberpunk/lang/zh_cn.json")
        z.write(OUT / "cityworld.json", "assets/cityworld/lang/zh_cn.json")
    print("pack", pack, pack.stat().st_size)

    # 自检：zip 可开、jar 的每个 en_us 键在 zh_cn 里都有对应
    with zipfile.ZipFile(pack) as z:
        names = z.namelist()
        assert "pack.mcmeta" in names, "pack.mcmeta missing"
        total_missing = 0
        for ns, jar in JARS.items():
            with zipfile.ZipFile(jar) as j:
                en = json.loads(j.read(f"assets/{ns}/lang/en_us.json").decode("utf-8"))
            zh = json.loads(z.read(f"assets/{ns}/lang/zh_cn.json").decode("utf-8"))
            missing = sorted(set(en) - set(zh))
            untranslated = sorted(k for k, v in zh.items() if v.strip() == "")
            print(f"verify {ns}: en_us={len(en)} zh_cn={len(zh)} missing={len(missing)} empty={len(untranslated)}")
            if missing:
                print("  MISSING:", missing)
            total_missing += len(missing)
        print("TOTAL MISSING:", total_missing)


if __name__ == "__main__":
    main()
