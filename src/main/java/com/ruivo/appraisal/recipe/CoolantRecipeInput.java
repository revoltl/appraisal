package com.ruivo.appraisal.recipe;

import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;

/**
 * 冷却液配方查询输入。只携带流体，不涉及物品槽。
 */
public final class CoolantRecipeInput extends net.minecraft.world.SimpleContainer {
    private final FluidStack fluid;
    public CoolantRecipeInput(FluidStack value) {
        super(1);
        this.fluid=value;
    }
    public FluidStack fluid() {return fluid;}
    public Fluid fluidType(){return fluid.getFluid();}
}
