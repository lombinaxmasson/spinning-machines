package com.rotarycraft.addon.rotary.agriculture;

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

public class ComposterBlock extends RotaryMachineBlock<ComposterBlockEntity> {

    private final Supplier<BlockEntityType<? extends ComposterBlockEntity>> blockEntityType;

    public ComposterBlock(Properties properties,
                          Supplier<BlockEntityType<? extends ComposterBlockEntity>> blockEntityType) {
        super(properties);
        this.blockEntityType = blockEntityType;
    }

    @Override
    protected boolean noShaft() {
        return true;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        return this.onBlockEntityUseItemOn(level, pos, be -> be.tryInsertItem(player, hand)
                ? ItemInteractionResult.SUCCESS
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
                                               Player player, BlockHitResult hitResult) {
        if (!(level.getBlockEntity(pos) instanceof ComposterBlockEntity be)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        player.openMenu(be, pos);
        return InteractionResult.SUCCESS;
    }

    @Override
    public Class<ComposterBlockEntity> getBlockEntityClass() {
        return ComposterBlockEntity.class;
    }

    @Override
    public BlockEntityType<? extends ComposterBlockEntity> getBlockEntityType() {
        return this.blockEntityType.get();
    }
}
