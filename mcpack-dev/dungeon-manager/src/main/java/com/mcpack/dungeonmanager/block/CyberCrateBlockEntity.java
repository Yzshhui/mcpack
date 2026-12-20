package com.mcpack.dungeonmanager.block;

import com.mcpack.dungeonmanager.DungeonManager;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 赛博储物箱方块实体（2026-12-20）：霓虹界结构里的箱子替换成 {@link CyberCrateBlock} 后带的就是它。
 *
 * <p>直接继承 {@link ChestBlockEntity}：27 格容器、LootTable / LootTableSeed 随机战利品、开盖计数、
 * 比较器输出等全部沿用原版箱子；只是方块实体类型换成我们自己的
 * {@code dungeonmanager:cyber_crate}，配合 {@link CyberCrateBlock#getRenderShape} 走静态模型渲染。</p>
 */
public class CyberCrateBlockEntity extends ChestBlockEntity {

    public CyberCrateBlockEntity(BlockPos pos, BlockState state) {
        super(DungeonManager.CYBER_CRATE_BE.get(), pos, state);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.dungeonmanager.cyber_crate");
    }
}
