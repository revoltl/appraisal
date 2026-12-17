package com.ruivo.appraisal.recipe;

import com.mojang.serialization.MapCodec;
import com.ruivo.appraisal.registry.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

public final class BlackHoleOrbRecipe extends ShapedRecipe {
    private BlackHoleOrbRecipe(ShapedRecipe recipe) {
        // The vanilla shaped result is a fixed stack and does not use the registry provider.
        super(recipe.getGroup(), recipe.category(), recipe.pattern,
                recipe.getResultItem(null), recipe.showNotification());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        // 龙息沿用原版的玻璃瓶返还。龙首和龙蛋各返还一件，保留自定义组件。
        NonNullList<ItemStack> remaining = super.getRemainingItems(input);
        for (int i = 0; i < input.size(); i++) {
            ItemStack stack = input.getItem(i);
            if (stack.is(Items.DRAGON_HEAD) || stack.is(Items.DRAGON_EGG)) {
                remaining.set(i, stack.copyWithCount(1));
            }
        }
        return remaining;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.BLACK_HOLE_ORB_SERIALIZER.get();
    }

    public static final class Serializer implements RecipeSerializer<BlackHoleOrbRecipe> {
        private static final MapCodec<BlackHoleOrbRecipe> CODEC =
                ShapedRecipe.Serializer.CODEC.xmap(BlackHoleOrbRecipe::new, recipe -> recipe);
        private static final StreamCodec<RegistryFriendlyByteBuf, BlackHoleOrbRecipe> STREAM_CODEC =
                ShapedRecipe.Serializer.STREAM_CODEC.map(BlackHoleOrbRecipe::new, recipe -> recipe);

        @Override
        public MapCodec<BlackHoleOrbRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, BlackHoleOrbRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
