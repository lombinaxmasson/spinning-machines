package com.rotarycraft.addon.common.recipe;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class RotaryRecipeSerializer implements RecipeSerializer<RotaryProcessingRecipe> {

    private final MapCodec<RotaryProcessingRecipe> codec;
    private final StreamCodec<RegistryFriendlyByteBuf, RotaryProcessingRecipe> streamCodec;

    public RotaryRecipeSerializer(RotaryRecipeType type) {
        ProcessingRecipe.Factory<RotaryProcessingRecipeParams, RotaryProcessingRecipe> factory =
                params -> new RotaryProcessingRecipe(type, params);
        this.codec = ProcessingRecipe.codec(factory, RotaryProcessingRecipeParams.CODEC);
        this.streamCodec = ProcessingRecipe.streamCodec(factory, RotaryProcessingRecipeParams.STREAM_CODEC);
    }

    @Override
    public MapCodec<RotaryProcessingRecipe> codec() {
        return this.codec;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, RotaryProcessingRecipe> streamCodec() {
        return this.streamCodec;
    }
}
