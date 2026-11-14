package com.rotarycraft.addon.common.machine;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

public interface RotaryItemFluidAccess {

    IItemHandler getItemHandler(Direction side);

    IFluidHandler getFluidHandler(Direction side);
}
