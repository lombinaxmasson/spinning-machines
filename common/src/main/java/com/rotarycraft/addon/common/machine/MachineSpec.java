package com.rotarycraft.addon.common.machine;

import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import com.rotarycraft.addon.common.recipe.RotaryRecipeType;
import java.util.List;
import java.util.function.Predicate;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.fluids.FluidStack;

public record MachineSpec(ResourceLocation id, RotaryProfile profile, RotaryRecipeType recipeType,
                          int inputSlots, int outputSlots, List<TankSpec> inputTanks,
                          int outputTankCapacity, int defaultDurationTicks, boolean noShaft,
                          MachineSideConfig sideConfig) {

    public MachineSpec {
        if (inputSlots < 0 || outputSlots < 0) {
            throw new IllegalArgumentException("Slot counts must not be negative");
        }
        if (inputTanks == null || inputTanks.isEmpty()) {
            throw new IllegalArgumentException("At least one input tank spec is required");
        }
        if (outputTankCapacity < 0) {
            throw new IllegalArgumentException("Tank capacities must not be negative");
        }
        if (defaultDurationTicks < 1) {
            throw new IllegalArgumentException("Default duration must be positive");
        }
        if (sideConfig == null) {
            throw new IllegalArgumentException("Side config is required");
        }
        inputTanks = List.copyOf(inputTanks);
    }

    public record TankSpec(int capacity, Predicate<FluidStack> filter) {

        public TankSpec {
            if (capacity < 0) {
                throw new IllegalArgumentException("Tank capacity must not be negative");
            }
            if (filter == null) {
                filter = stack -> true;
            }
        }
    }
}
