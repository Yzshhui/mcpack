package com.mcpack.dungeonmanager.block;

import com.mcpack.dungeonmanager.menu.RaidPortalMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * 副本入口方块（D-017）：右键打开副本选择 UI。
 */
public class RaidPortalBlock extends Block {

    public RaidPortalBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hit) {
        if (!level.isClientSide && player instanceof ServerPlayer serverPlayer) {
            // 副本内右键终端 = 打开撤离界面（D-027，撤离要读条 10 秒，见 D-028）
            player.openMenu(new SimpleMenuProvider(
                    (containerId, inventory, p) -> new RaidPortalMenu(containerId, inventory),
                    Component.translatable("block.dungeonmanager.raid_portal")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
