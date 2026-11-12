package com.rotarycraft.addon.rotary.compat.emi;

import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeInput;
import net.neoforged.neoforge.fluids.FluidStack;

public class RotaryEmiRecipe extends BasicEmiRecipe {

    private final StandardProcessingRecipe<RecipeInput> recipe;

    public RotaryEmiRecipe(EmiRecipeCategory category, ResourceLocation id,
                           StandardProcessingRecipe<RecipeInput> recipe) {
        super(category, id, 134, 64);
        this.recipe = recipe;

        for (Ingredient ingredient : recipe.getIngredients()) {
            if (!ingredient.isEmpty()) {
                this.inputs.add(EmiIngredient.of(ingredient));
            }
        }
        for (ProcessingOutput output : recipe.getRollableResults()) {
            EmiStack stack = EmiStack.of(output.getStack());
            if (output.getChance() < 1.0F) {
                stack.setChance(output.getChance());
            }
            this.outputs.add(stack);
        }
        for (FluidStack fluid : recipe.getFluidResults()) {
            this.outputs.add(EmiStack.of(fluid.getFluid(), fluid.getAmount()));
        }
    }

    @Override
    public void addWidgets(WidgetHolder widgets) {
        int inputX = 8;
        for (int i = 0; i < this.inputs.size(); i++) {
            widgets.addSlot(this.inputs.get(i), inputX + i * 18, 22);
        }

        int arrowX = inputX + this.inputs.size() * 18 + 4;
        widgets.addFillingArrow(arrowX, 24, 40);

        int outputX = arrowX + 24;
        for (int i = 0; i < this.outputs.size(); i++) {
            widgets.addSlot(this.outputs.get(i), outputX + (i % 3) * 18, 22 + (i / 3) * 18);
        }

        int duration = this.recipe.getProcessingDuration();
        if (duration > 0) {
            widgets.addText(Component.literal(duration + " t"), 8, 50, 0x7F7F7F, false);
        }
    }
}
