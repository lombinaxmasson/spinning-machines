package com.rotarycraft.addon.rotary.compat.emi;

import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.machine.RotaryMachines;
import com.rotarycraft.addon.rotary.recipe.RotaryRecipeTypes;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeType;

@EmiEntrypoint
public class RotaryEmiPlugin implements EmiPlugin {

    public static final EmiRecipeCategory GRINDING = category("grinding", RotaryMachines.GRINDER_ITEM.get());
    public static final EmiRecipeCategory FERMENTING = category("fermenting", RotaryMachines.FERMENTER_ITEM.get());
    public static final EmiRecipeCategory CENTRIFUGING = category("centrifuging", RotaryMachines.CENTRIFUGE_ITEM.get());

    private static EmiRecipeCategory category(String path, net.minecraft.world.level.ItemLike icon) {
        return new EmiRecipeCategory(ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, path),
                EmiStack.of(icon));
    }

    @Override
    public void register(EmiRegistry registry) {
        registry.addCategory(GRINDING);
        registry.addCategory(FERMENTING);
        registry.addCategory(CENTRIFUGING);

        registry.addWorkstation(GRINDING, EmiStack.of(RotaryMachines.GRINDER_ITEM.get()));
        registry.addWorkstation(FERMENTING, EmiStack.of(RotaryMachines.FERMENTER_ITEM.get()));
        registry.addWorkstation(CENTRIFUGING, EmiStack.of(RotaryMachines.CENTRIFUGE_ITEM.get()));

        addRecipes(registry, RotaryRecipeTypes.GRINDING.rawType(), GRINDING);
        addRecipes(registry, RotaryRecipeTypes.FERMENTING.rawType(), FERMENTING);
        addRecipes(registry, RotaryRecipeTypes.CENTRIFUGING.rawType(), CENTRIFUGING);
    }

    @SuppressWarnings("unchecked")
    private static void addRecipes(EmiRegistry registry, RecipeType<?> rawType, EmiRecipeCategory category) {
        RecipeType<StandardProcessingRecipe<RecipeInput>> type =
                (RecipeType<StandardProcessingRecipe<RecipeInput>>) (RecipeType<?>) rawType;
        for (RecipeHolder<StandardProcessingRecipe<RecipeInput>> holder : registry.getRecipeManager()
                .getAllRecipesFor(type)) {
            registry.addRecipe(new RotaryEmiRecipe(category, holder.id(), holder.value()));
        }
    }
}
