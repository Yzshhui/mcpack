#!/usr/bin/env python3
"""生成主世界基地模板（Skyblock Builder 岛模板）。

基地规格（2026-12-15 用户定）：
  5×5×1 石英块平台，出生点在北边中间朝南；
  前排（z=1）从左到右：箱子（木剑/面包/火把）、副本终端（raid_portal）、商店终端（shop_terminal）。

模板坐标：x 0..4（西→东），z 0..4（北→南），y=0 是平台面。
平台落在世界 y=64（模板原点在 (0,64,0)），出生点 [2,1,0] → 世界里 (2.5,65,0.5)。
出生点写在 config/skyblockbuilder/templates.json5 的 spawnPointReferences（不在这份 nbt 里）。

用法：python build_base.py <out.nbt>
"""
import sys
sys.path.insert(0, r'E:/Hermes_Program_WorkSpace/mcpack-dev/skyblock-template-research')
from template import write_structure, b, i, st, lst, comp

DATA_VERSION = 3955  # 1.21.1

# 调色板
PALETTE = [
    {"Name": "minecraft:quartz_block"},
    {"Name": "minecraft:chest", "Properties": {"facing": "north", "type": "single", "waterlogged": "false"}},
    {"Name": "dungeonmanager:raid_portal"},
    {"Name": "mcpack_economy:shop_terminal", "Properties": {"facing": "north"}},
]

CHEST_NBT = {
    "id": st("minecraft:chest"),
    "Items": lst(10, [
        comp({"Slot": b(0), "id": st("minecraft:wooden_sword"), "count": i(1)}),
        comp({"Slot": b(1), "id": st("minecraft:bread"), "count": i(8)}),
        comp({"Slot": b(2), "id": st("minecraft:torch"), "count": i(16)}),
    ]),
}

def build():
    blocks = []
    # y=0 整层 5×5 石英块
    for x in range(5):
        for z in range(5):
            blocks.append(((x, 0, z), 0))
    # z=1 一排：箱子 / 副本终端 / 商店终端 —— 放在平台上面一层（y=1）
    blocks.append(((1, 1, 1), 1, CHEST_NBT))
    blocks.append(((2, 1, 1), 2))
    blocks.append(((3, 1, 1), 3))
    return (5, 2, 5), blocks


if __name__ == '__main__':
    out = sys.argv[1] if len(sys.argv) > 1 else 'base-5x5.nbt'
    size, blocks = build()
    write_structure(out, size, PALETTE, blocks, data_version=DATA_VERSION)
    print('wrote', out, 'size', size, 'blocks', len(blocks))
