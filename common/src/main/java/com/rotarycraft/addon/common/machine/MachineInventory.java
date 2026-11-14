package com.rotarycraft.addon.common.machine;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

public class MachineInventory extends ItemStackHandler {

    private final int inputSlots;
    private final MachineIoMode[] modes;
    private final Runnable onChanged;

    public MachineInventory(int inputSlots, int outputSlots, Runnable onChanged) {
        super(inputSlots + outputSlots);
        this.inputSlots = inputSlots;
        this.modes = new MachineIoMode[inputSlots + outputSlots];
        for (int i = 0; i < this.modes.length; i++) {
            this.modes[i] = i < inputSlots ? MachineIoMode.INPUT : MachineIoMode.OUTPUT;
        }
        this.onChanged = onChanged;
    }

    public int inputSlots() {
        return this.inputSlots;
    }

    public MachineIoMode mode(int slot) {
        return this.modes[slot];
    }

    public void setMode(int slot, MachineIoMode mode) {
        this.modes[slot] = mode;
    }

    public int[] outputSlots() {
        List<Integer> slots = new ArrayList<>();
        for (int i = 0; i < this.modes.length; i++) {
            if (this.modes[i].canExtract()) {
                slots.add(i);
            }
        }
        return slots.stream().mapToInt(Integer::intValue).toArray();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return this.modes[slot].canInsert();
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (!this.modes[slot].canInsert()) {
            return stack;
        }
        return super.insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (!this.modes[slot].canExtract()) {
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
        List<Integer> outputSlots = new ArrayList<>();
        for (int i = 0; i < this.modes.length; i++) {
            if (this.modes[i].canExtract()) {
                outputSlots.add(i);
                simulated.add(this.getStackInSlot(i).copy());
            }
        }
        for (ItemStack stack : stacks) {
            if (stack.isEmpty()) {
                continue;
            }
            int remaining = stack.getCount();
            for (int i = 0; i < simulated.size(); i++) {
                int slot = outputSlots.get(i);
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
        for (int slot = 0; slot < this.modes.length && !remaining.isEmpty(); slot++) {
            if (!this.modes[slot].canExtract()) {
                continue;
            }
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
