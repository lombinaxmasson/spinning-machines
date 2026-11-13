package com.rotarycraft.addon.common.recipe;

import com.simibubi.create.foundation.recipe.IRecipeTypeInfo;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class RotaryRecipeType implements IRecipeTypeInfo {

    private final ResourceLocation id;
    private final int maxItemInputs;
    private final int maxItemOutputs;
    private final int maxFluidInputs;
    private final int maxFluidOutputs;
    private final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<?>> serializer;
    private final DeferredHolder<RecipeType<?>, RecipeType<?>> type;

    public RotaryRecipeType(String modId, String name, int maxItemInputs, int maxItemOutputs,
                            int maxFluidInputs, int maxFluidOutputs,
                            DeferredRegister<RecipeSerializer<?>> serializers,
                            DeferredRegister<RecipeType<?>> types) {
        this.id = ResourceLocation.fromNamespaceAndPath(modId, name);
        this.maxItemInputs = maxItemInputs;
        this.maxItemOutputs = maxItemOutputs;
        this.maxFluidInputs = maxFluidInputs;
        this.maxFluidOutputs = maxFluidOutputs;
        Supplier<RecipeSerializer<?>> serializerSupplier = () -> new RotaryRecipeSerializer(this);
        this.serializer = serializers.register(name, serializerSupplier);
        this.type = types.register(name, () -> RecipeType.simple(this.id));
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

    public int maxItemInputs() {
        return this.maxItemInputs;
    }

    public int maxItemOutputs() {
        return this.maxItemOutputs;
    }

    public int maxFluidInputs() {
        return this.maxFluidInputs;
    }

    public int maxFluidOutputs() {
        return this.maxFluidOutputs;
    }

    public static DeferredRegister<RecipeSerializer<?>> serializers(String modId) {
        return DeferredRegister.create(Registries.RECIPE_SERIALIZER, modId);
    }

    public static DeferredRegister<RecipeType<?>> types(String modId) {
        return DeferredRegister.create(Registries.RECIPE_TYPE, modId);
    }
}
