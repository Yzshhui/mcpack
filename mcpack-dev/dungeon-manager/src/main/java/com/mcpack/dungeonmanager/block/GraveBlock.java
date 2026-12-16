package com.mcpack.dungeonmanager.block;

import net.minecraft.world.level.block.Block;

/**
 * 墓碑（D-073）：副本里阵亡的人留在原地的标记。
 * 不带方块自身的交互——右键全走 ServerEvents 的钩子：2 格内持续右键墓碑读 5 秒救起（RaidDown.onGraveClicked），
 * 手持复活图腾 10 格内右键一下就满血救起。
 */
public class GraveBlock extends Block {

    public GraveBlock(Properties properties) {
        super(properties);
    }
}
