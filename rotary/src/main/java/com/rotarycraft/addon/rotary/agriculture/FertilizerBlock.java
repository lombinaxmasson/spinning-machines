package com.rotarycraft.addon.rotary.agriculture;

import com.rotarycraft.addon.common.machine.FluidItemInteraction;
import com.rotarycraft.addon.common.machine.RotaryMachineBlock;
import java.util.function.Supplier;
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

public class FertilizerBlock extends RotaryMachineBlock<FertilizerBlockEntity> {

    private final Supplier<BlockEntityType<? extends FertilizerBlockEntity>> blockEntityType;

    public FertilizerBlock(Properties properties,
                           Supplier<BlockEntityType<? extends FertilizerBlockEntity>> blockEntityType) {
        super(properties);
        this.blockEntityType = blockEntityType;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        return this.onBlockEntityUseItemOn(level, pos, be -> {
            ItemInteractionResult fluid = FluidItemInteraction.tryUse(level, player, hand,
                    be.getFluidHandler(hitResult.getDirection()));
            if (fluid != ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION) {
                return fluid;
            }
            return be.tryInsertFertilizer(player, hand)
                    ? ItemInteractionResult.SUCCESS
                    : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        });
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof FertilizerBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        player.openMenu(be, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<FertilizerBlockEntity> getBlockEntityClass() {
        return FertilizerBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends FertilizerBlockEntity> getBlockEntityType() {
        return this.blockEntityType.get();
    }
}
