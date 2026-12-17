package com.ruivo.appraisal.recipe;

import com.mojang.serialization.MapCodec;
import com.ruivo.appraisal.registry.ModItems;
import com.ruivo.appraisal.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.enchantment.ItemEnchantments;

public final class AmethystMagnifyingGlassRecipe extends ShapedRecipe {
    private AmethystMagnifyingGlassRecipe(ShapedRecipe recipe) {
        // The vanilla shaped result is a fixed stack and does not use the registry provider.
        super(recipe.getGroup(), recipe.category(), recipe.pattern,
                recipe.getResultItem(null), recipe.showNotification());
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack result = super.assemble(input, registries);
        for (ItemStack stack : input.items()) {
            if (stack.is(ModItems.MAGNIFYING_GLASS.get())) {
                result.set(DataComponents.ENCHANTMENTS,
                        stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
                break;
            }
        }
        return result;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.AMETHYST_MAGNIFYING_GLASS_SERIALIZER.get();
    }

    public static final class Serializer implements RecipeSerializer<AmethystMagnifyingGlassRecipe> {
        private static final MapCodec<AmethystMagnifyingGlassRecipe> CODEC =
                ShapedRecipe.Serializer.CODEC.xmap(AmethystMagnifyingGlassRecipe::new, recipe -> recipe);
        private static final StreamCodec<RegistryFriendlyByteBuf, AmethystMagnifyingGlassRecipe> STREAM_CODEC =
                ShapedRecipe.Serializer.STREAM_CODEC.map(AmethystMagnifyingGlassRecipe::new, recipe -> recipe);

        @Override
        public MapCodec<AmethystMagnifyingGlassRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, AmethystMagnifyingGlassRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
