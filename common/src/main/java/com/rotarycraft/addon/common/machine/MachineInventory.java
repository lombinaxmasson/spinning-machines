package com.rotarycraft.addon.common.machine;

import java.util.ArrayList;
import java.util.List;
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
        return this.canFitOutputs(List.of(stack));
    }

    public boolean canFitOutputs(List<ItemStack> stacks) {
        List<ItemStack> simulated = new ArrayList<>();
        for (int slot = this.inputSlots; slot < this.getSlots(); slot++) {
            simulated.add(this.getStackInSlot(slot).copy());
        }
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }
            int remaining = stack.getCount();
            for (int i = 0; i < simulated.size(); i++) {
                int slot = this.inputSlots + i;
                ItemStack existing = simulated.get(i);
                if (existing.isEmpty()) {
                    int moved = Math.min(remaining, this.getSlotLimit(slot));
                    if (moved > 0) {
                        simulated.set(i, stack.copyWithCount(moved));
                        remaining -= moved;
                    }
                } else if (ItemStack.isSameItemSameComponents(existing, stack)) {
                    int space = Math.min(this.getSlotLimit(slot), existing.getMaxStackSize()) - existing.getCount();
                    int moved = Math.min(Math.max(0, space), remaining);
                    if (moved > 0) {
                        existing.grow(moved);
                        remaining -= moved;
                    }
                }
                if (remaining <= 0) {
                    break;
                }
            }
            if (remaining > 0) {
                return false;
            }
        }
        return true;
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
