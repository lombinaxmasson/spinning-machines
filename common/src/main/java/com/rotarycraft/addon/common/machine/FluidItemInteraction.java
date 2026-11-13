package com.rotarycraft.addon.common.machine;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

public final class FluidItemInteraction {

    private FluidItemInteraction() {
    }

    public static ItemInteractionResult tryUse(Level level, Player player, InteractionHand hand,
                                               IFluidHandler blockHandler) {
        if (blockHandler == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty()) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        IFluidHandlerItem itemHandler = held.getCapability(Capabilities.FluidHandler.ITEM);
        if (itemHandler == null) {
            return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
        }
        if (level.isClientSide) {
            return ItemInteractionResult.SUCCESS;
        }

        FluidStack itemFluid = itemHandler.getFluidInTank(0);
        if (!itemFluid.isEmpty()) {
            int accepted = blockHandler.fill(itemFluid, IFluidHandler.FluidAction.SIMULATE);
            if (accepted > 0) {
                int drained = itemHandler.drain(itemFluid.copyWithAmount(accepted),
                        IFluidHandler.FluidAction.EXECUTE).getAmount();
                if (drained > 0) {
                    blockHandler.fill(itemFluid.copyWithAmount(drained), IFluidHandler.FluidAction.EXECUTE);
                    player.setItemInHand(hand, itemHandler.getContainer());
                    return ItemInteractionResult.SUCCESS;
                }
            }
        }

        for (int tank = 0; tank < blockHandler.getTanks(); tank++) {
            FluidStack available = blockHandler.getFluidInTank(tank);
            if (available.isEmpty()) {
                continue;
            }
            int accepted = itemHandler.fill(available, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0) {
                continue;
            }
            FluidStack drained = blockHandler.drain(available.copyWithAmount(accepted),
                    IFluidHandler.FluidAction.EXECUTE);
            if (!drained.isEmpty()) {
                itemHandler.fill(drained, IFluidHandler.FluidAction.EXECUTE);
                player.setItemInHand(hand, itemHandler.getContainer());
                return ItemInteractionResult.SUCCESS;
            }
        }
        return ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
    }
}
