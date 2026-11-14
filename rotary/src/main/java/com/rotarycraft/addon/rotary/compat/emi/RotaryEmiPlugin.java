package com.rotarycraft.addon.rotary.compat.emi;

import com.rotarycraft.addon.common.machine.MachineDefinition;
import com.rotarycraft.addon.common.recipe.RotaryProcessingRecipe;
import com.rotarycraft.addon.common.recipe.RotaryRecipeType;
import com.rotarycraft.addon.rotary.machine.RotaryMachines;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;

@EmiEntrypoint
public class RotaryEmiPlugin implements EmiPlugin {

    @Override
    public void register(EmiRegistry registry) {
        Map<RotaryRecipeType, EmiRecipeCategory> categories = new LinkedHashMap<>();
        for (MachineDefinition machine : RotaryMachines.REGISTRY.machines()) {
            RotaryRecipeType type = machine.spec().recipeType();
            categories.computeIfAbsent(type,
                    t -> new EmiRecipeCategory(t.getId(), EmiStack.of(machine.item().get())));
        }
        for (Map.Entry<RotaryRecipeType, EmiRecipeCategory> entry : categories.entrySet()) {
            registry.addCategory(entry.getValue());
        }
        for (MachineDefinition machine : RotaryMachines.REGISTRY.machines()) {
            registry.addWorkstation(categories.get(machine.spec().recipeType()),
                    EmiStack.of(machine.item().get()));
        }
        for (Map.Entry<RotaryRecipeType, EmiRecipeCategory> entry : categories.entrySet()) {
            addRecipes(registry, entry.getKey(), entry.getValue());
        }

        addExtraCategory(registry, RotaryMachines.MELTING, RotaryMachines.LAVA_MAKER_ITEM.get());
        addExtraCategory(registry, RotaryMachines.OBSIDIANIZING, RotaryMachines.OBSIDIAN_ITEM.get());
    }

    private static void addExtraCategory(EmiRegistry registry, RotaryRecipeType type,
                                         net.minecraft.world.item.Item workstation) {
        EmiRecipeCategory category = new EmiRecipeCategory(type.getId(), EmiStack.of(workstation));
        registry.addCategory(category);
        registry.addWorkstation(category, EmiStack.of(workstation));
        addRecipes(registry, type, category);
    }

    @SuppressWarnings("unchecked")
    private static void addRecipes(EmiRegistry registry, RotaryRecipeType type, EmiRecipeCategory category) {
        RecipeType<RotaryProcessingRecipe> recipeType =
                (RecipeType<RotaryProcessingRecipe>) (RecipeType<?>) type.rawType();
        for (RecipeHolder<RotaryProcessingRecipe> holder : registry.getRecipeManager().getAllRecipesFor(recipeType)) {
            registry.addRecipe(new RotaryEmiRecipe(category, holder.id(), holder.value()));
        }
    }
}
