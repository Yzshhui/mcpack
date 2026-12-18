#!/usr/bin/env python3
"""2026-12-19 原版价目审核（D-153）：修 bug + 食物按饱食度 + 花/染料统一 + 清虚假键。
用法：python apply_vanilla_audit.py [prices.json] [--write]
--write 前备份 prices.json.bak-before-vanilla-audit。
"""
import json, sys
from pathlib import Path

PRICES = Path(r"E:\Hermes_Program_WorkSpace\mcpack-dev\economy\src\main\resources\data\mcpack_economy\prices.json")
if len(sys.argv) > 1 and not sys.argv[1].startswith('--'):
    PRICES = Path(sys.argv[1])

COLORS = ['white','orange','magenta','light_blue','yellow','lime','pink','gray','light_gray','cyan','purple','blue','brown','green','red','black']

# 非 1.21.1 原版物品 / tag 被误当物品的键（lang 里没有）——全删
BOGUS = ['block_and_chain','camera','closed_eyeblossom','computer','cursed_eye','dragon_flute','dragon_stick',
         'fiery_tears','film','garage_kit','item_magnet_bauble','kappa_compass','keyboard','knightmetal_ingot',
         'logs','maid_backpack_big','maid_backpack_middle','maid_backpack_small','music_discs','mute_bauble',
         'nimble_fabric','open_eyeblossom','phantom_chestplate','phantom_helmet','photo','purple_tulip',
         'stone_crafting_materials','stone_tool_materials','trim_templates','trumpet','ultramarine_orb_elixir',
         'wandering_rose','wireless_io','wool','yellow_tulip']
# 竹子族归 0（和木头族/木棍一致，D-063）
BAMBOO = ['bamboo','bamboo_block','bamboo_chest_raft','bamboo_hanging_sign']

FIX = {
 # 金粒 bug（金锭/9 = 17）；金链跟着走
 'gold_nugget':17, 'golden_carrot':156, 'glistering_melon_slice':145, 'golden_apple':1243,
 'honey_bottle':17, 'honey_block':68,
 # 花：普通花 2，稀有(作物/洞)花 3；青苔花材料同价
 'dandelion':2,'poppy':2,'blue_orchid':2,'allium':2,'azure_bluet':2,'red_tulip':2,'orange_tulip':2,
 'white_tulip':2,'pink_tulip':2,'oxeye_daisy':2,'cornflower':2,'lily_of_the_valley':2,
 'lily_pad':2,'pink_petals':2,'torchflower':3,'pitcher_plant':3,'spore_blossom':3,
 'cocoa_beans':2,'cactus':2,
 # 染料：统一 2（前面定的花 2）
 **{f'{c}_dye':2 for c in COLORS},
 # 食物：饱食度分 N=2*hunger+4*saturation，取 max(N, 配方成本)；可可/曲奇按用户口径提到 36
 'apple':18,'baked_potato':34,'beef':13,'beetroot':7,'beetroot_soup':41,'bread':34,'carrot':20,
 'chicken':9,'chorus_fruit':18,'cod':6,'cooked_beef':67,'cooked_chicken':41,'cooked_cod':34,
 'cooked_mutton':50,'cooked_porkchop':67,'cooked_rabbit':34,'cooked_salmon':50,'cookie':36,
 'dried_kelp':5,'glow_berries':6,'melon_slice':9,'mushroom_stew':41,'mutton':9,'poisonous_potato':6,
 'porkchop':13,'potato':5,'pumpkin_pie':35,'rabbit':13,'rabbit_stew':68,'rotten_flesh':12,'salmon':6,
 'suspicious_stew':41,'sweet_berries':6,'cake':40,'popped_chorus_fruit':19,
 # 色系：跟着染料 2 统一重算（白底不动，染色 = 白 + 2 或配方摊薄）
 **{f'{c}_wool':14 for c in COLORS if c!='white'},
 **{f'{c}_carpet':10 for c in COLORS if c!='white'},
 **{f'{c}_stained_glass':5 for c in COLORS},
 **{f'{c}_stained_glass_pane':2 for c in COLORS},
 **{f'{c}_terracotta':28 for c in COLORS},
 **{f'{c}_glazed_terracotta':30 for c in COLORS},
 **{f'{c}_concrete_powder':2 for c in COLORS},
 **{f'{c}_bed':47 for c in COLORS if c!='white'},
 **{f'{c}_candle':49 for c in COLORS if c!='white'},
 **{f'{c}_banner':76 for c in COLORS if c!='white'},
}

def main():
    write = '--write' in sys.argv
    p = json.loads(PRICES.read_text(encoding='utf-8'))
    before = len(p)
    removed = []
    for n in BOGUS + BAMBOO:
        k = 'minecraft:' + n
        if k in p:
            removed.append(n); del p[k]
    changed = 0; added = 0
    for n, v in FIX.items():
        k = 'minecraft:' + n
        if p.get(k) != v:
            if k in p: changed += 1
            else: added += 1
            p[k] = v
    print(f"removed {len(removed)}, changed {changed}, added {added}; entries {before} -> {len(p)}")
    if write:
        bak = PRICES.with_suffix('.json.bak-before-vanilla-audit')
        if not bak.exists():
            bak.write_text(json.dumps(json.loads(PRICES.read_text(encoding='utf-8')), ensure_ascii=False, indent=1), encoding='utf-8')
        PRICES.write_text(json.dumps(p, ensure_ascii=False, indent=1), encoding='utf-8')
        print('written', PRICES)
    else:
        print('dry run (pass --write)')

if __name__ == '__main__':
    main()
