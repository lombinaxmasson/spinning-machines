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

public class ObsidianBlock extends RotaryMachineBlock<ObsidianBlockEntity> {

    private final Supplier<BlockEntityType<? extends ObsidianBlockEntity>> blockEntityType;

    public ObsidianBlock(Properties properties,
                         Supplier<BlockEntityType<? extends ObsidianBlockEntity>> blockEntityType) {
        super(properties);
        this.blockEntityType = blockEntityType;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        return this.onBlockEntityUseItemOn(level, pos,
                be -> FluidItemInteraction.tryUse(level, player, hand, be.getFluidHandler(hitResult.getDirection())));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
                                               BlockHitResult hitResult) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        return this.onBlockEntityUse(level, pos, be ->
                be.getItemHandler(hitResult.getDirection()) != null && be.tryExtractOutput(player)
                        ? InteractionResult.SUCCESS : InteractionResult.PASS);
    }

    @Override
    public Class<ObsidianBlockEntity> getBlockEntityClass() {
        return ObsidianBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ObsidianBlockEntity> getBlockEntityType() {
        return this.blockEntityType.get();
    }
}
