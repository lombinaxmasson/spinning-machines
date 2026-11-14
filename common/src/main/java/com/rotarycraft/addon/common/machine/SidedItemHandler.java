package com.rotarycraft.addon.common.machine;

import java.util.function.IntFunction;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

final class SidedItemHandler implements IItemHandler {

    private final IItemHandler parent;
    private final int[] slots;
    private final IntFunction<MachineIoMode> modes;

    SidedItemHandler(IItemHandler parent, int[] slots, IntFunction<MachineIoMode> modes) {
        this.parent = parent;
        this.slots = slots.clone();
        this.modes = modes;
    }

    @Override
    public int getSlots() {
        return this.slots.length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return this.parent.getStackInSlot(this.slots[slot]);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        int parentSlot = this.slots[slot];
        if (!this.modes.apply(parentSlot).canInsert()) {
            return stack;
        }
        return this.parent.insertItem(parentSlot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        int parentSlot = this.slots[slot];
        if (!this.modes.apply(parentSlot).canExtract()) {
            return ItemStack.EMPTY;
        }
        return this.parent.extractItem(parentSlot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return this.parent.getSlotLimit(this.slots[slot]);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        int parentSlot = this.slots[slot];
        return this.modes.apply(parentSlot).canInsert() && this.parent.isItemValid(parentSlot, stack);
    }
}
