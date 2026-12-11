package com.ruivo.appraisal.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.RecipeSerializer;

public final class CoolantRecipeSerializer implements RecipeSerializer<CoolantRecipe> {

    @Override
    public MapCodec<CoolantRecipe> codec() {
        return CoolantRecipe.CODEC;
    }

    @Override
    public StreamCodec<RegistryFriendlyByteBuf, CoolantRecipe> streamCodec() {
        return CoolantRecipe.STREAM_CODEC;
    }
}
