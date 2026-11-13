package com.rotarycraft.addon.rotary.machine;

import com.rotarycraft.addon.common.machine.FluidItemInteraction;
import com.rotarycraft.addon.common.machine.RotaryMachineBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class GasEngineBlock extends RotaryMachineBlock<GasEngineBlockEntity> {

    public GasEngineBlock(Properties properties) {
        super(properties);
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
    public Class<GasEngineBlockEntity> getBlockEntityClass() {
        return GasEngineBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends GasEngineBlockEntity> getBlockEntityType() {
        return RotaryMachines.GAS_ENGINE_BE.get();
    }
}
