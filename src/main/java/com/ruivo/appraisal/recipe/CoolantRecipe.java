package com.ruivo.appraisal.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ruivo.appraisal.registry.ModRecipes;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

/**
 * 冷却液配方。这里把配方当作冷却液列表使用，不产出物品。
 * efficiency 是冷却效率，数值越高消耗越慢。
 */
public record CoolantRecipe(FluidSelector fluid, double efficiency) implements Recipe<CoolantRecipeInput> {

    public static final MapCodec<CoolantRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            FluidSelector.CODEC.fieldOf("fluid").forGetter(CoolantRecipe::fluid),
            Codec.DOUBLE.fieldOf("efficiency").forGetter(CoolantRecipe::efficiency)
    ).apply(instance, CoolantRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CoolantRecipe> STREAM_CODEC =
            StreamCodec.composite(
                    FluidSelector.STREAM_CODEC, CoolantRecipe::fluid,
                    ByteBufCodecs.DOUBLE, CoolantRecipe::efficiency,
                    CoolantRecipe::new);

    public CoolantRecipe {
        if (efficiency <= 0.0D) {
            throw new IllegalArgumentException("冷却液效率必须大于零");
        }
    }

    @Override
    public boolean matches(CoolantRecipeInput input, Level level) {
        return !input.fluid().isEmpty() && fluid.test(input.fluid().getFluid());
    }

    @Override
    public ItemStack assemble(CoolantRecipeInput input, HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return false;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider registries) {
        return ItemStack.EMPTY;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.COOLANT_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.COOLANT_TYPE.get();
    }

    @Override
    public boolean isSpecial() {
        return true;
    }
}
