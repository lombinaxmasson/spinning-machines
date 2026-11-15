package com.rotarycraft.addon.common.recipe;

import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public class RotaryProcessingRecipe extends ProcessingRecipe<RotaryRecipeInput, RotaryProcessingRecipeParams> {

    private final RotaryRecipeType rotaryType;

    public RotaryProcessingRecipe(RotaryRecipeType type, RotaryProcessingRecipeParams params) {
        super(type, params);
        this.rotaryType = type;
    }

    @Override
    public boolean matches(RotaryRecipeInput input, Level level) {
        return !input.isEmpty() && this.matchItemSlots(input) != null && this.matchesFluids(input);
    }

    public int[] matchItemSlots(RotaryRecipeInput input) {
        int[] remaining = new int[input.size()];
        for (int slot = 0; slot < input.size(); slot++) {
            remaining[slot] = input.getItem(slot).getCount();
        }
        int[] matched = new int[this.ingredients.size()];
        for (int i = 0; i < this.ingredients.size(); i++) {
            matched[i] = -1;
            for (int slot = 0; slot < input.size(); slot++) {
                if (remaining[slot] > 0 && this.ingredients.get(i).test(input.getItem(slot))) {
                    matched[i] = slot;
                    remaining[slot]--;
                    break;
                }
            }
            if (matched[i] < 0) {
                return null;
            }
        }
        return matched;
    }

    public boolean matchesFluids(RotaryRecipeInput input) {
        List<FluidStack> available = new ArrayList<>();
        for (FluidStack stack : input.fluids()) {
            available.add(stack.copy());
        }
        for (SizedFluidIngredient ingredient : this.fluidIngredients) {
            boolean matched = false;
            for (int i = 0; i < available.size(); i++) {
                FluidStack stack = available.get(i);
                if (!ingredient.test(stack) || stack.getAmount() < ingredient.amount()) {
                    continue;
                }
                stack.shrink(ingredient.amount());
                if (stack.isEmpty()) {
                    available.remove(i);
                }
                matched = true;
                break;
            }
            if (!matched) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected int getMaxInputCount() {
        return this.rotaryType.maxItemInputs();
    }

    @Override
    protected int getMaxOutputCount() {
        return this.rotaryType.maxItemOutputs();
    }

    @Override
    protected int getMaxFluidInputCount() {
        return this.rotaryType.maxFluidInputs();
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return this.rotaryType.maxFluidOutputs();
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }

    @Override
    protected boolean canRequireHeat() {
        return true;
    }

    public double requiredTorqueNm(double fallback) {
        return this.params.requiredTorqueNm(fallback);
    }

    public double requiredSpeedRadPerSec(double fallback) {
        return this.params.requiredSpeedRadPerSec(fallback);
    }

    public int requiredTemperatureCelsius() {
        return this.params.temperatureCelsius();
    }

    public int requiredTemperatureMaxCelsius() {
        return this.params.temperatureMaxCelsius();
    }

    public long energyJoules() {
        return this.params.energyJoules();
    }

    public boolean matchesTemperature(int celsius) {
        if (celsius < this.requiredTemperatureCelsius()) {
            return false;
        }
        int max = this.params.temperatureMaxCelsius();
        return max <= 0 || celsius <= max;
    }

    public TimeCurve timeCurve() {
        return this.params.timeCurve();
    }

    public double curveFactor() {
        return this.params.curveFactor();
    }
}
