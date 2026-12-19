package com.ruivo.appraisal.recipe;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class AppraisalRecipeInput extends net.minecraft.world.SimpleContainer {
    private final BlockState state;
    public AppraisalRecipeInput(BlockState value) {
        super(new ItemStack(value.getBlock()));
        this.state=value;
    }
    public BlockState state() {return state;}
}
