package com.rotarycraft.addon.common.machine;

import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class RotaryProcessingBlock extends RotaryMachineBlock<RotaryProcessingBlockEntity> {

    private final boolean noShaft;
    private final Supplier<BlockEntityType<? extends RotaryProcessingBlockEntity>> blockEntityType;

    public RotaryProcessingBlock(Properties properties, boolean noShaft,
                                 Supplier<BlockEntityType<? extends RotaryProcessingBlockEntity>> blockEntityType) {
        super(properties);
        this.noShaft = noShaft;
        this.blockEntityType = blockEntityType;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return !this.noShaft && super.hasShaftTowards(world, pos, state, face);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        return this.onBlockEntityUseItemOn(level, pos,
                be -> FluidItemInteraction.tryUse(level, player, hand, be.getFluidHandler(hitResult.getDirection())));
    }

    @Override
    public Class<RotaryProcessingBlockEntity> getBlockEntityClass() {
        return RotaryProcessingBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends RotaryProcessingBlockEntity> getBlockEntityType() {
        return this.blockEntityType.get();
    }
}
