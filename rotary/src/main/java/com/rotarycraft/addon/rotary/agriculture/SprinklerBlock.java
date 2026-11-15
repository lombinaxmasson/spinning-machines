package com.rotarycraft.addon.rotary.agriculture;

import com.rotarycraft.addon.common.machine.FluidItemInteraction;
import com.rotarycraft.addon.common.machine.RotaryMachineBlock;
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

public class SprinklerBlock extends RotaryMachineBlock<SprinklerBlockEntity> {

    private final Supplier<BlockEntityType<? extends SprinklerBlockEntity>> blockEntityType;

    public SprinklerBlock(Properties properties,
                          Supplier<BlockEntityType<? extends SprinklerBlockEntity>> blockEntityType) {
        super(properties);
        this.blockEntityType = blockEntityType;
    }

    @Override
    public boolean hasShaftTowards(LevelReader world, BlockPos pos, BlockState state, Direction face) {
        return false;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        return this.onBlockEntityUseItemOn(level, pos,
                be -> FluidItemInteraction.tryUse(level, player, hand, be.getFluidHandler(hitResult.getDirection())));
    }

    @Override
    public Class<SprinklerBlockEntity> getBlockEntityClass() {
        return SprinklerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends SprinklerBlockEntity> getBlockEntityType() {
        return this.blockEntityType.get();
    }
}
