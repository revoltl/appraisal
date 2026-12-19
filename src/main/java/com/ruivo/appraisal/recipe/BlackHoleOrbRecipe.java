package com.ruivo.appraisal.recipe;

import com.ruivo.appraisal.registry.ModRecipes;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

public final class BlackHoleOrbRecipe extends ShapedRecipe {
    private BlackHoleOrbRecipe(ShapedRecipe recipe) {
        // The vanilla shaped result is a fixed stack and does not use the registry provider.
        super(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getWidth(), recipe.getHeight(), recipe.getIngredients(),
                recipe.getResultItem(null), recipe.showNotification());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingContainer input) {
        // 龙息沿用原版的玻璃瓶返还。龙首和龙蛋各返还一件，保留自定义组件。
        NonNullList<ItemStack> remaining = super.getRemainingItems(input);
        for (int i = 0; i < input.getContainerSize(); i++) {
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
        private final ShapedRecipe.Serializer vanilla = new ShapedRecipe.Serializer();
        @Override public BlackHoleOrbRecipe fromJson(net.minecraft.resources.ResourceLocation id, com.google.gson.JsonObject obj){
            return new BlackHoleOrbRecipe(vanilla.fromJson(id,obj));
        }
        @Override public BlackHoleOrbRecipe fromNetwork(net.minecraft.resources.ResourceLocation id, net.minecraft.network.FriendlyByteBuf buf){
            return new BlackHoleOrbRecipe(vanilla.fromNetwork(id,buf));
        }
        @Override public void toNetwork(net.minecraft.network.FriendlyByteBuf buf, BlackHoleOrbRecipe recipe){
            vanilla.toNetwork(buf,recipe);
        }
    }
}
