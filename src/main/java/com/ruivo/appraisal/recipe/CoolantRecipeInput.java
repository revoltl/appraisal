package com.ruivo.appraisal.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;

/**
 * 冷却液配方查询输入。只携带流体，不涉及物品槽。
 */
public record CoolantRecipeInput(FluidStack fluid) implements RecipeInput {

    @Override
    public ItemStack getItem(int slot) {
        return ItemStack.EMPTY;
    }

    @Override
    public int size() {
        return 1;
    }

    public Fluid fluidType() {
        return fluid.getFluid();
    }
}
