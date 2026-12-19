package com.ruivo.appraisal.recipe;

import com.ruivo.appraisal.registry.ModItems;
import com.ruivo.appraisal.registry.ModRecipes;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;

public final class AmethystMagnifyingGlassRecipe extends ShapedRecipe {
    private AmethystMagnifyingGlassRecipe(ShapedRecipe recipe) {
        // The vanilla shaped result is a fixed stack and does not use the registry provider.
        super(recipe.getId(), recipe.getGroup(), recipe.category(), recipe.getWidth(), recipe.getHeight(), recipe.getIngredients(),
                recipe.getResultItem(null), recipe.showNotification());
    }

    @Override
    public ItemStack assemble(CraftingContainer input, net.minecraft.core.RegistryAccess registries) {
        ItemStack result = super.assemble(input, registries);
        for (int i=0;i<input.getContainerSize();i++) {
            ItemStack stack=input.getItem(i);
            if (stack.is(ModItems.MAGNIFYING_GLASS.get())) {
                if (stack.isEnchanted()) result.addTagElement("Enchantments", stack.getEnchantmentTags().copy());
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
        private final ShapedRecipe.Serializer vanilla = new ShapedRecipe.Serializer();
        @Override public AmethystMagnifyingGlassRecipe fromJson(net.minecraft.resources.ResourceLocation id, com.google.gson.JsonObject obj){
            return new AmethystMagnifyingGlassRecipe(vanilla.fromJson(id,obj));
        }
        @Override public AmethystMagnifyingGlassRecipe fromNetwork(net.minecraft.resources.ResourceLocation id, net.minecraft.network.FriendlyByteBuf buf){
            return new AmethystMagnifyingGlassRecipe(vanilla.fromNetwork(id,buf));
        }
        @Override public void toNetwork(net.minecraft.network.FriendlyByteBuf buf, AmethystMagnifyingGlassRecipe recipe){
            vanilla.toNetwork(buf,recipe);
        }
    }
}
