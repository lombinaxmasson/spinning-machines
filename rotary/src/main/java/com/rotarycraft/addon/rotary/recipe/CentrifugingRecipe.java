package com.rotarycraft.addon.rotary.recipe;

import com.simibubi.create.content.processing.recipe.ProcessingRecipeParams;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.Level;

public class CentrifugingRecipe extends StandardProcessingRecipe<RecipeInput> {

    public CentrifugingRecipe(ProcessingRecipeParams params) {
        super(RotaryRecipeTypes.CENTRIFUGING, params);
    }

    @Override
    public boolean matches(RecipeInput input, Level level) {
        return !input.isEmpty() && this.ingredients.get(0).test(input.getItem(0));
    }

    @Override
    protected int getMaxInputCount() {
        return 1;
    }

    @Override
    protected int getMaxOutputCount() {
        return 3;
    }

    @Override
    protected int getMaxFluidOutputCount() {
        return 1;
    }

    @Override
    protected boolean canSpecifyDuration() {
        return true;
    }
}
