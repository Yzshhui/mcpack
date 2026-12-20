package com.mcpack.dungeonmanager.block;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.material.Fluids;

/**
 * 赛博储物箱（2026-12-20）：霓虹界副本结构里的箱子 / 陷阱箱统一替换成它。
 *
 * <p>方案①：继承 {@link ChestBlock}，方块状态（facing / type / waterlogged）、右键开箱 GUI、
 * 比较器输出、掉落逻辑全沿用原版箱子；只改三处：</p>
 * <ul>
 *   <li><b>渲染</b>：{@link #getRenderShape} 返回 {@link RenderShape#MODEL}，客户端按
 *       blockstates/cyber_crate.json 的静态模型画（引用 cityworld_cyberpunk 的板条箱堆模型），
 *       不需要箱子方块实体渲染器；</li>
 *   <li><b>方块实体</b>：{@link #newBlockEntity} 换成 {@link CyberCrateBlockEntity}（同包，
 *       同一套 27 格容器 + LootTable 逻辑）；</li>
 *   <li><b>不拼双箱</b>：{@link #getStateForPlacement} 强制 type=single、{@link #updateShape}
 *       不改 type，避免静态模型被双箱状态拆坏；也不注册开盖动画 ticker。</li>
 * </ul>
 *
 * <p>破坏时掉自己的逻辑走原版：{@code ChestBlock.onRemove → Containers.dropContentsOnDestroy}
 * 把容器内容物撒出来，方块本身由方块掉落表掉自己。</p>
 */
public class CyberCrateBlock extends ChestBlock {

    public CyberCrateBlock(Properties properties,
            Supplier<BlockEntityType<? extends ChestBlockEntity>> blockEntityType) {
        super(properties, blockEntityType);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new CyberCrateBlockEntity(pos, state);
    }

    /** 不开盖子动画 ticker：静态模型不需要每 tick recheckOpen / 触发开箱方块事件。 */
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
            BlockEntityType<T> type) {
        return null;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context).setValue(TYPE, ChestType.SINGLE);
    }

    /**
     * 只保留原版对含水流体的 tick 调度，不跟相邻的 cyber_crate 拼成双箱
     * （模型只有单箱；结构替换出来的箱子一律 facing + type=single + waterlogged=false）。
     */
    @Override
    protected BlockState updateShape(BlockState state, Direction facing, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return state;
    }
}
