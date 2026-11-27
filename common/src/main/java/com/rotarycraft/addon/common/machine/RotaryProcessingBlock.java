package com.rotarycraft.addon.common.machine;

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
    protected boolean noShaft() {
        return this.noShaft;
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
            return be.tryInsertItem(player, hand, hitResult.getDirection());
        });
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof RotaryProcessingBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (be.menuInputSlots() + be.menuOutputSlots() >= 12) {
            if (level.isClientSide) {
                return InteractionResult.SUCCESS;
            }
            if (player.isShiftKeyDown()) {
                return be.tryExtractAllOutputs(player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
            }
            player.openMenu(be, pos);
            return InteractionResult.SUCCESS;
        }
        if (level.isClientSide) {
            return be.hasExtractableOutput(hitResult.getDirection())
                    ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }
        return be.tryExtractOutput(player, hitResult.getDirection())
                ? InteractionResult.SUCCESS : InteractionResult.PASS;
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
