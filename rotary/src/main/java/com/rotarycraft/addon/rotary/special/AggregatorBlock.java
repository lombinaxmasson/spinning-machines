package com.rotarycraft.addon.rotary.special;

import com.rotarycraft.addon.common.machine.FluidItemInteraction;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class AggregatorBlock extends RotarySpecialMachineBlock<AggregatorBlockEntity> {

    public AggregatorBlock(Properties properties,
                           Supplier<BlockEntityType<? extends AggregatorBlockEntity>> blockEntityType) {
        super(properties, AggregatorBlockEntity.class, blockEntityType);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        return this.onBlockEntityUseItemOn(level, pos,
                be -> FluidItemInteraction.tryUse(level, player, hand, be.getFluidHandler(hitResult.getDirection())));
    }
}
