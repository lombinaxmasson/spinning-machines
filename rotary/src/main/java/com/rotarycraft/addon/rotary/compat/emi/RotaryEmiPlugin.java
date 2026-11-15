package com.rotarycraft.addon.rotary.compat.emi;

import com.rotarycraft.addon.common.machine.MachineDefinition;
import com.rotarycraft.addon.common.recipe.RotaryProcessingRecipe;
import com.rotarycraft.addon.common.recipe.RotaryRecipeType;
import com.rotarycraft.addon.rotary.RotaryAddon;
import com.rotarycraft.addon.rotary.engine.RotaryEngines;
import com.rotarycraft.addon.rotary.fluid.RotaryFluids;
import com.rotarycraft.addon.rotary.heat.RotaryHeatSources;
import com.rotarycraft.addon.rotary.machine.RotaryMachines;
import com.rotarycraft.addon.rotary.material.RotaryMaterials;
import com.rotarycraft.addon.rotary.power.RotaryPower;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.stack.EmiStack;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.material.Fluids;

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
        addExtraCategory(registry, RotaryMachines.COMPOSTING, RotaryMachines.COMPOSTER_ITEM.get());
        registry.addWorkstation(VanillaEmiRecipeCategories.SMELTING, EmiStack.of(RotaryMachines.BIG_FURNACE_ITEM.get()));

        addInfo(registry, "woodcutter_info", RotaryMachines.WOODCUTTER_ITEM.get(),
                List.of(EmiStack.of(Items.OAK_LOG), EmiStack.of(Items.OAK_LEAVES),
                        EmiStack.of(Items.OAK_SAPLING)),
                "createrotary.emi.woodcutter.line1", "createrotary.emi.woodcutter.line2",
                "createrotary.emi.woodcutter.line3");
        addInfo(registry, "sprinkler_info", RotaryMachines.SPRINKLER_ITEM.get(),
                List.of(EmiStack.of(Fluids.WATER, 1000), EmiStack.of(Items.WHEAT_SEEDS),
                        EmiStack.of(Items.WHEAT)),
                "createrotary.emi.sprinkler.line1", "createrotary.emi.sprinkler.line2",
                "createrotary.emi.sprinkler.line3");
        addInfo(registry, "fertilizer_info", RotaryMachines.FERTILIZER_ITEM.get(),
                List.of(EmiStack.of(Items.BONE_MEAL), EmiStack.of(Fluids.WATER, 1000),
                        EmiStack.of(Items.WHEAT)),
                "createrotary.emi.fertilizer.line1", "createrotary.emi.fertilizer.line2",
                "createrotary.emi.fertilizer.line3");
        addInfo(registry, "bedrock_breaker_info", RotaryMachines.BEDROCK_BREAKER_ITEM.get(),
                List.of(EmiStack.of(Items.BEDROCK), EmiStack.of(RotaryMaterials.BEDROCK_DUST.get())),
                "createrotary.emi.bedrock_breaker.line1", "createrotary.emi.bedrock_breaker.line2",
                "createrotary.emi.bedrock_breaker.line3");
        addInfo(registry, "pile_driver_info", RotaryMachines.PILE_DRIVER_ITEM.get(),
                List.of(EmiStack.of(Items.STONE), EmiStack.of(Items.COBBLESTONE),
                        EmiStack.of(Items.STONE_BRICKS), EmiStack.of(Items.CRACKED_STONE_BRICKS)),
                "createrotary.emi.pile_driver.line1", "createrotary.emi.pile_driver.line2",
                "createrotary.emi.pile_driver.line3");
        addInfo(registry, "grindstone_info", RotaryMachines.GRINDSTONE_ITEM.get(),
                List.of(EmiStack.of(Items.IRON_PICKAXE), EmiStack.of(Fluids.WATER, 1000)),
                "createrotary.emi.grindstone.line1", "createrotary.emi.grindstone.line2",
                "createrotary.emi.grindstone.line3");
        addInfo(registry, "aggregator_info", RotaryMachines.AGGREGATOR_ITEM.get(),
                List.of(EmiStack.of(Fluids.WATER, 1000)),
                "createrotary.emi.aggregator.line1", "createrotary.emi.aggregator.line2",
                "createrotary.emi.aggregator.line3");
        addInfo(registry, "gas_tank_info", RotaryMachines.GAS_TANK_ITEM.get(),
                List.of(EmiStack.of(Fluids.WATER, 1000), EmiStack.of(Items.BUCKET)),
                "createrotary.emi.gas_tank.line1", "createrotary.emi.gas_tank.line2",
                "createrotary.emi.gas_tank.line3");
        addInfo(registry, "engines_info", RotaryMachines.GAS_ENGINE_ITEM.get(),
                List.of(EmiStack.of(RotaryMachines.GAS_ENGINE_ITEM.get()),
                        EmiStack.of(RotaryEngines.HP_GAS_ENGINE_ITEM.get()),
                        EmiStack.of(RotaryEngines.MICRO_TURBINE_ITEM.get()),
                        EmiStack.of(RotaryEngines.JET_ENGINE_ITEM.get()),
                        EmiStack.of(RotaryFluids.ETHANOL_BUCKET.get()),
                        EmiStack.of(RotaryFluids.JET_FUEL_BUCKET.get())),
                "createrotary.emi.engines.line1", "createrotary.emi.engines.line2",
                "createrotary.emi.engines.line3", "createrotary.emi.engines.line4");
        addInfo(registry, "heat_sources_info", RotaryHeatSources.HEATER_ITEM.get(),
                List.of(EmiStack.of(RotaryHeatSources.HEATER_ITEM.get()),
                        EmiStack.of(RotaryHeatSources.FRICTION_HEATER_ITEM.get()),
                        EmiStack.of(RotaryHeatSources.IGNITER_ITEM.get())),
                "createrotary.emi.heat_sources.line1", "createrotary.emi.heat_sources.line2",
                "createrotary.emi.heat_sources.line3");
        addInfo(registry, "fe_bridge_info", RotaryPower.FE_MOTOR_ITEM.get(),
                List.of(EmiStack.of(RotaryPower.FE_MOTOR_ITEM.get()),
                        EmiStack.of(RotaryPower.FE_GENERATOR_ITEM.get())),
                "createrotary.emi.fe_bridge.line1", "createrotary.emi.fe_bridge.line2",
                "createrotary.emi.fe_bridge.line3");
    }

    private static void addInfo(EmiRegistry registry, String path, Item workstation,
                                List<EmiStack> displays, String... lineKeys) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, path);
        EmiRecipeCategory category = new EmiRecipeCategory(id, EmiStack.of(workstation));
        registry.addCategory(category);
        registry.addWorkstation(category, EmiStack.of(workstation));
        List<Component> lines = Arrays.stream(lineKeys)
                .<Component>map(Component::translatable).toList();
        registry.addRecipe(new RotaryInfoEmiRecipe(category, id, displays, lines));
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
