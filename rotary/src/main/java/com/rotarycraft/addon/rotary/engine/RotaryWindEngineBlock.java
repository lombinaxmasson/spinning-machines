package com.rotarycraft.addon.rotary.engine;

import com.rotarycraft.addon.common.kinetics.RotaryDirectionalKineticBlock;
import com.simibubi.create.foundation.block.IBE;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class RotaryWindEngineBlock extends RotaryDirectionalKineticBlock implements IBE<RotaryWindEngineBlockEntity> {

    public RotaryWindEngineBlock(Properties properties) {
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
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        return this.onBlockEntityUse(level, pos, be -> be.toggleEnabled(player));
    }

    @Override
    public Class<RotaryWindEngineBlockEntity> getBlockEntityClass() {
        return RotaryWindEngineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RotaryWindEngineBlockEntity> getBlockEntityType() {
        return RotaryEngines.WIND_ENGINE_BE.get();
    }
}
