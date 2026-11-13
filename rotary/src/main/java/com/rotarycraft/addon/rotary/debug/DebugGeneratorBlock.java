package com.rotarycraft.addon.rotary.debug;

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

public class DebugGeneratorBlock extends RotaryDirectionalKineticBlock implements IBE<DebugGeneratorBlockEntity> {

    public DebugGeneratorBlock(Properties properties) {
        super(properties);
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return face.getAxis() == state.getValue(FACING).getAxis();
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
        if (player.isShiftKeyDown()) {
            return this.onBlockEntityUse(level, pos, be -> be.cycleGear(player));
        }
        return this.onBlockEntityUse(level, pos, be -> be.cyclePreset(player));
    }

    @Override
    public Class<DebugGeneratorBlockEntity> getBlockEntityClass() {
        return DebugGeneratorBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends DebugGeneratorBlockEntity> getBlockEntityType() {
        return DebugBlocks.DEBUG_GENERATOR_BE.get();
    }
}
