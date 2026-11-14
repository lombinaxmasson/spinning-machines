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
        if (input.isEmpty() || this.ingredients.size() > input.size()) {
            return false;
        }
        for (int i = 0; i < this.ingredients.size(); i++) {
            if (!this.ingredients.get(i).test(input.getItem(i))) {
                return false;
            }
        }

        List<FluidStack> available = new ArrayList<>(input.fluids());
        for (SizedFluidIngredient ingredient : this.fluidIngredients) {
            boolean matched = false;
            for (int i = 0; i < available.size(); i++) {
                FluidStack stack = available.get(i);
                if (!ingredient.test(stack)) {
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

    public TimeCurve timeCurve() {
        return this.params.timeCurve();
    }

    public double curveFactor() {
        return this.params.curveFactor();
    }
}
