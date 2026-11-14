package com.rotarycraft.addon.common.machine;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;

public final class MachineSides {

    private MachineSides() {
    }

    public static IItemHandler items(Direction facing, Direction side, MachineInventory inventory,
                                     MachineSideConfig config) {
        if (side == null) {
            return inventory;
        }
        int[] slots = config.itemSlots(MachineFace.relative(facing, side));
        return slots.length == 0 ? null : new SidedItemHandler(inventory, slots, inventory::mode);
    }

    public static IFluidHandler fluids(Direction facing, Direction side, MachineFluidHandler handler,
                                       MachineSideConfig config) {
        if (side == null) {
            return handler;
        }
        int[] tanks = config.fluidTanks(MachineFace.relative(facing, side));
        return tanks.length == 0 ? null : new SidedFluidHandler(handler, tanks);
    }
}
