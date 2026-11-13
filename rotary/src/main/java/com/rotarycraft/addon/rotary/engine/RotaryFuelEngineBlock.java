package com.rotarycraft.addon.rotary.engine;

import com.rotarycraft.addon.common.kinetics.RotaryDirectionalKineticBlock;
import com.rotarycraft.addon.common.machine.FluidItemInteraction;
import com.simibubi.create.foundation.block.IBE;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class RotaryFuelEngineBlock extends RotaryDirectionalKineticBlock implements IBE<RotaryFuelEngineBlockEntity> {

    private final Supplier<BlockEntityType<? extends RotaryFuelEngineBlockEntity>> blockEntityType;

    public RotaryFuelEngineBlock(Properties properties,
                                 Supplier<BlockEntityType<? extends RotaryFuelEngineBlockEntity>> blockEntityType) {
        super(properties);
        this.blockEntityType = blockEntityType;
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
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        return this.onBlockEntityUseItemOn(level, pos,
                be -> FluidItemInteraction.tryUse(level, player, hand, be.getFluidHandler(hitResult.getDirection())));
    }

    @Override
    public Class<RotaryFuelEngineBlockEntity> getBlockEntityClass() {
        return RotaryFuelEngineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RotaryFuelEngineBlockEntity> getBlockEntityType() {
        return this.blockEntityType.get();
    }
}
