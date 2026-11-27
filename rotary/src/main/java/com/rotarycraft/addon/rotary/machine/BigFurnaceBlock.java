package com.rotarycraft.addon.rotary.machine;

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

public class BigFurnaceBlock extends RotaryMachineBlock<BigFurnaceBlockEntity> {

    private final Supplier<BlockEntityType<? extends BigFurnaceBlockEntity>> blockEntityType;

    public BigFurnaceBlock(Properties properties,
                           Supplier<BlockEntityType<? extends BigFurnaceBlockEntity>> blockEntityType) {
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
            if (be.getItemHandler(hitResult.getDirection()) == null) {
                return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
            }
            return be.tryInsertItem(player, hand);
        });
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof BigFurnaceBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            return be.tryExtractOutput(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        player.openMenu(be, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<BigFurnaceBlockEntity> getBlockEntityClass() {
        return BigFurnaceBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends BigFurnaceBlockEntity> getBlockEntityType() {
        return this.blockEntityType.get();
    }
}
