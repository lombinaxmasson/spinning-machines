package com.rotarycraft.addon.common.recipe;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.fluids.FluidStack;

public final class RotaryRecipeInput implements RecipeInput {

    private final List<ItemStack> items;
    private final List<FluidStack> fluids;
    private final boolean empty;

    public RotaryRecipeInput(List<ItemStack> items, List<FluidStack> fluids) {
        this.items = List.copyOf(items);
        List<FluidStack> present = new ArrayList<>();
        boolean anyItem = false;
        for (ItemStack stack : this.items) {
            if (!stack.isEmpty()) {
                anyItem = true;
                break;
            }
        }
        for (FluidStack stack : fluids) {
            if (!stack.isEmpty()) {
                present.add(stack.copy());
            }
        }
        this.fluids = List.copyOf(present);
        this.empty = !anyItem && this.fluids.isEmpty();
    }

    @Override
    public ItemStack getItem(int index) {
        return index >= 0 && index < this.items.size() ? this.items.get(index) : ItemStack.EMPTY;
    }

    @Override
    public int size() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        return this.empty;
    }

    public List<FluidStack> fluids() {
        return this.fluids;
    }
}
