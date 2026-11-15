package com.rotarycraft.addon.rotary.special;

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

public class BedrockBreakerBlock extends RotarySpecialMachineBlock<BedrockBreakerBlockEntity> {

    public BedrockBreakerBlock(Properties properties,
                               Supplier<BlockEntityType<? extends BedrockBreakerBlockEntity>> blockEntityType) {
        super(properties, BedrockBreakerBlockEntity.class, blockEntityType);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos,
                                              Player player, InteractionHand hand, BlockHitResult hitResult) {
        return this.onBlockEntityUseItemOn(level, pos, be -> player.getItemInHand(hand).isEmpty()
                && be.tryExtractOutput(player)
                ? ItemInteractionResult.SUCCESS
                : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION);
    }
}
