package com.rotarycraft.addon.rotary.machine;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

public class MachineInventory extends ItemStackHandler {

    private final int inputSlots;
    private final Runnable onChanged;

    public MachineInventory(int inputSlots, int outputSlots, Runnable onChanged) {
        super(inputSlots + outputSlots);
        this.inputSlots = inputSlots;
        this.onChanged = onChanged;
    }

    public int inputSlots() {
        return this.inputSlots;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot < this.inputSlots;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (slot >= this.inputSlots) {
            return stack;
        }
        return super.insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot < this.inputSlots) {
            return ItemStack.EMPTY;
        }
        return super.extractItem(slot, amount, simulate);
    }

    @Override
    protected void onContentsChanged(int slot) {
        this.onChanged.run();
    }

    public ItemStack consumeInput(int slot, int amount) {
        return super.extractItem(slot, amount, false);
    }

    public boolean canFitOutput(ItemStack stack) {
        if (stack.isEmpty()) {
            return true;
        }
        ItemStack remaining = stack.copy();
        for (int slot = this.inputSlots; slot < this.getSlots(); slot++) {
            ItemStack existing = this.getStackInSlot(slot);
            if (existing.isEmpty()) {
                remaining.shrink(Math.min(remaining.getCount(), this.getSlotLimit(slot)));
            } else if (ItemStack.isSameItemSameComponents(existing, remaining)) {
                int space = Math.min(this.getSlotLimit(slot), existing.getMaxStackSize()) - existing.getCount();
                remaining.shrink(Math.max(0, Math.min(space, remaining.getCount())));
            }
            if (remaining.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    public void addOutput(ItemStack stack) {
        ItemStack remaining = stack.copy();
        for (int slot = this.inputSlots; slot < this.getSlots() && !remaining.isEmpty(); slot++) {
            ItemStack existing = this.getStackInSlot(slot);
            if (existing.isEmpty()) {
                int moved = Math.min(remaining.getCount(), this.getSlotLimit(slot));
                ItemStack placed = remaining.copyWithCount(moved);
                this.setStackInSlot(slot, placed);
                remaining.shrink(moved);
            } else if (ItemStack.isSameItemSameComponents(existing, remaining)) {
                int space = Math.min(this.getSlotLimit(slot), existing.getMaxStackSize()) - existing.getCount();
                int moved = Math.min(Math.max(0, space), remaining.getCount());
                if (moved > 0) {
                    existing.grow(moved);
                    this.setStackInSlot(slot, existing);
                    remaining.shrink(moved);
                }
            }
        }
    }
}
