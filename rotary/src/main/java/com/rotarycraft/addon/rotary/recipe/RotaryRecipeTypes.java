package com.rotarycraft.addon.rotary.recipe;

import com.rotarycraft.addon.rotary.RotaryAddon;
import com.simibubi.create.content.processing.recipe.StandardProcessingRecipe;
import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public enum RotaryRecipeTypes implements IRecipeTypeInfo {

    GRINDING(() -> new StandardProcessingRecipe.Serializer<>(GrindingRecipe::new)),
    FERMENTING(() -> new StandardProcessingRecipe.Serializer<>(FermentingRecipe::new)),
    CENTRIFUGING(() -> new StandardProcessingRecipe.Serializer<>(CentrifugingRecipe::new));

    private final ResourceLocation id;
    private final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> serializer;
    private final DeferredHolder<RecipeType<?>, RecipeType<?>> type;

    RotaryRecipeTypes(Supplier<RecipeSerializer<?>> serializerSupplier) {
        this.id = ResourceLocation.fromNamespaceAndPath(RotaryAddon.MOD_ID, this.name().toLowerCase(Locale.ROOT));
        this.serializer = Registers.SERIALIZERS.register(this.id.getPath(), serializerSupplier);
        this.type = Registers.TYPES.register(this.id.getPath(), () -> RecipeType.simple(this.id));
    }

    @Override
    public ResourceLocation getId() {
        return this.id;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T extends RecipeSerializer<?>> T getSerializer() {
        return (T) this.serializer.get();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <I extends RecipeInput, R extends Recipe<I>> RecipeType<R> getType() {
        return (RecipeType<R>) this.type.get();
    }

    public RecipeType<?> rawType() {
        return this.type.get();
    }

    public static void register(IEventBus modBus) {
        Registers.SERIALIZERS.register(modBus);
        Registers.TYPES.register(modBus);
    }

    private static final class Registers {

        private static final DeferredRegister<RecipeSerializer<?>> SERIALIZERS =
                DeferredRegister.create(Registries.RECIPE_SERIALIZER, RotaryAddon.MOD_ID);
        private static final DeferredRegister<RecipeType<?>> TYPES =
                DeferredRegister.create(Registries.RECIPE_TYPE, RotaryAddon.MOD_ID);

        private Registers() {
        }
    }
}
