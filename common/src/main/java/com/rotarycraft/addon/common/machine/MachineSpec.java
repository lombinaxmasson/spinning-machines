package com.rotarycraft.addon.common.machine;

import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.recipe.RotaryRecipeType;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

public record MachineSpec(ResourceLocation id, RotaryProfile profile, RotaryRecipeType recipeType,
                          int inputSlots, int outputSlots, int inputTankCapacity, int outputTankCapacity,
                          int defaultDurationTicks, Predicate<FluidStack> inputFluidFilter) {

    public MachineSpec {
        if (inputSlots < 0 || outputSlots < 0) {
            throw new IllegalArgumentException("Slot counts must not be negative");
        }
        if (inputTankCapacity < 0 || outputTankCapacity < 0) {
            throw new IllegalArgumentException("Tank capacities must not be negative");
        }
        if (defaultDurationTicks < 1) {
            throw new IllegalArgumentException("Default duration must be positive");
        }
        if (inputFluidFilter == null) {
            inputFluidFilter = stack -> true;
        }
    }
}
