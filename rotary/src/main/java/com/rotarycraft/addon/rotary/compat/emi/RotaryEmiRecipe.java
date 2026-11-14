package com.rotarycraft.addon.rotary.compat.emi;

import com.rotarycraft.addon.common.kinetics.RotaryMath;
import com.rotarycraft.addon.common.recipe.RotaryProcessingRecipe;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingOutput;
import dev.emi.emi.api.recipe.BasicEmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

public class RotaryEmiRecipe extends BasicEmiRecipe {

    private final RotaryProcessingRecipe recipe;

    public RotaryEmiRecipe(EmiRecipeCategory category, ResourceLocation id, RotaryProcessingRecipe recipe) {
        super(category, id, 160, 110);
        this.recipe = recipe;

        for (Ingredient ingredient : recipe.getIngredients()) {
            if (!ingredient.isEmpty()) {
                this.inputs.add(EmiIngredient.of(ingredient));
            }
        }
        for (SizedFluidIngredient ingredient : recipe.getFluidIngredients()) {
            List<EmiStack> stacks = new ArrayList<>();
            for (FluidStack fluid : ingredient.getFluids()) {
                stacks.add(EmiStack.of(fluid.getFluid(), fluid.getAmount()));
            }
            if (!stacks.isEmpty()) {
                this.inputs.add(EmiIngredient.of(stacks));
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
            widgets.addSlot(this.inputs.get(i), inputX + i * 18, 18);
        }

        int arrowX = inputX + this.inputs.size() * 18 + 4;
        widgets.addFillingArrow(arrowX, 20, 40);

        int outputX = arrowX + 24;
        for (int i = 0; i < this.outputs.size(); i++) {
            widgets.addSlot(this.outputs.get(i), outputX + (i % 3) * 18, 18 + (i / 3) * 18);
        }

        int duration = this.recipe.getProcessingDuration();
        double torque = this.recipe.requiredTorqueNm(0.0D);
        double speed = this.recipe.requiredSpeedRadPerSec(0.0D);
        widgets.addText(Component.translatable("createrotary.emi.torque",
                        torque > 0.0D ? number(torque) : "-"), 8, 48, 0x7F7F7F, false);
        widgets.addText(Component.translatable("createrotary.emi.speed",
                        speed > 0.0D ? number(RotaryMath.mappedRpm(speed)) : "-"), 8, 58, 0x7F7F7F, false);
        widgets.addText(Component.translatable("createrotary.emi.time",
                        duration > 0 ? duration : 160, this.recipe.timeCurve().getSerializedName()), 8, 68, 0x7F7F7F, false);

        HeatCondition heat = this.recipe.getRequiredHeat();
        if (heat != HeatCondition.NONE) {
            widgets.addText(Component.translatable("createrotary.emi.heat",
                            Component.translatable("createrotary.heat." + heat.getSerializedName())),
                    8, 78, 0xB16A00, false);
        }
        int temperature = this.recipe.requiredTemperatureCelsius();
        int temperatureMax = this.recipe.requiredTemperatureMaxCelsius();
        if (temperatureMax > 0) {
            widgets.addText(Component.translatable("createrotary.emi.temperature_range",
                            temperature, temperatureMax), 8, 88, 0xB16A00, false);
        } else if (temperature > 0) {
            widgets.addText(Component.translatable("createrotary.emi.temperature", temperature),
                    8, 88, 0xB16A00, false);
        }
        if (this.recipe.energyJoules() > 0) {
            widgets.addText(Component.translatable("createrotary.emi.energy",
                            this.recipe.energyJoules()), 8, 98, 0xB16A00, false);
        }
    }

    private static String number(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }
}
