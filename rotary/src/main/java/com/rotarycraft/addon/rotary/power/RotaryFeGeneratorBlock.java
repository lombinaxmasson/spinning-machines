package com.rotarycraft.addon.rotary.power;

import com.rotarycraft.addon.common.kinetics.RotaryDirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public class RotaryFeGeneratorBlock extends RotaryDirectionalKineticBlock implements IBE<RotaryFeGeneratorBlockEntity> {

    public RotaryFeGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face == state.getValue(FACING);
    }

    @Override
    public Direction.Axis getRotationAxis(BlockState state) {
        return state.getValue(FACING).getAxis();
    }

    @Override
    public Class<RotaryFeGeneratorBlockEntity> getBlockEntityClass() {
        return RotaryFeGeneratorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RotaryFeGeneratorBlockEntity> getBlockEntityType() {
        return RotaryPower.FE_GENERATOR_BE.get();
    }
}
