package com.rotarycraft.addon.common.machine;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class RotaryMenuSlot extends Slot {

    private static final Container EMPTY_CONTAINER = new SimpleContainer(0);

    private final MachineInventory inventory;
    private final int slotIndex;

    public RotaryMenuSlot(MachineInventory inventory, int index, int x, int y) {
        super(EMPTY_CONTAINER, index, x, y);
        this.inventory = inventory;
        this.slotIndex = index;
    }

    @Override
    public ItemStack getItem() {
        return this.inventory.getStackInSlot(this.slotIndex);
    }

    @Override
    public void set(ItemStack stack) {
        this.inventory.setStackInSlot(this.slotIndex, stack);
    }

    @Override
    public ItemStack remove(int amount) {
        ItemStack stack = this.inventory.getStackInSlot(this.slotIndex);
        ItemStack split = stack.split(amount);
        this.inventory.setStackInSlot(this.slotIndex, stack);
        return split;
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return this.inventory.isItemValid(this.slotIndex, stack);
    }

    @Override
    public boolean mayPickup(Player player) {
        return true;
    }

    @Override
    public boolean isSameInventory(Slot other) {
        return other instanceof RotaryMenuSlot menuSlot && menuSlot.inventory == this.inventory;
    }

    @Override
    public int getMaxStackSize() {
        return this.inventory.getSlotLimit(this.slotIndex);
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return Math.min(this.getMaxStackSize(), stack.getMaxStackSize());
    }

    @Override
    public void setChanged() {
    }
}
