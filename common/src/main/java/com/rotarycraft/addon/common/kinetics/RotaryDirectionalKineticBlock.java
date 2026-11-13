package com.rotarycraft.addon.common.kinetics;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

public abstract class RotaryDirectionalKineticBlock extends DirectionalKineticBlock {

    protected RotaryDirectionalKineticBlock(Properties properties) {
        super(properties);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction preferred = this.getPreferredFacing(context);
        if (preferred != null && (context.getPlayer() == null || !context.getPlayer().isShiftKeyDown())) {
            return this.defaultBlockState().setValue(FACING, preferred);
        }
        return super.getStateForPlacement(context);
    }
}
