package com.rotarycraft.addon.rotary.engine;

import com.rotarycraft.addon.common.kinetics.RotaryProfile;
import java.util.function.Predicate;
import net.neoforged.neoforge.fluids.FluidStack;

public record FuelEngineSpec(RotaryProfile profile, Predicate<FluidStack> fuelFilter,
                             Predicate<FluidStack> coolantFilter, int fuelPerBurn, int coolantPerBurn,
                             int burnInterval, int fuelCapacity, int coolantCapacity) {

    public FuelEngineSpec {
        if (fuelPerBurn <= 0 || burnInterval <= 0) {
            throw new IllegalArgumentException("Fuel rate must be positive");
        }
        if (fuelCapacity <= 0) {
            throw new IllegalArgumentException("Fuel capacity must be positive");
        }
        if (fuelFilter == null) {
            fuelFilter = stack -> false;
        }
        if (coolantFilter == null) {
            coolantFilter = stack -> false;
        }
    }

    public boolean needsCoolant() {
        return this.coolantCapacity > 0 && this.coolantPerBurn > 0;
    }
}
