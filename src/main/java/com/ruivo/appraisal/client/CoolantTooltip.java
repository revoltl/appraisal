package com.ruivo.appraisal.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.fluids.FluidStack;

import java.util.List;
import java.util.Locale;

/**
 * 冷却液 tooltip 的统一构造。容量、当前流体、效率、预计消耗、当前消耗。
 */
public final class CoolantTooltip {

    private CoolantTooltip() {
    }

    public static FluidStack syncedFluid(int id, int amount, FluidStack local) {
        Fluid fluid = BuiltInRegistries.FLUID.byId(id);
        if (amount <= 0 || fluid == null || fluid == Fluids.EMPTY) return FluidStack.EMPTY;
        if (local.getFluid() != fluid) return new FluidStack(fluid, amount);
        return local.getAmount() == amount ? local : new net.minecraftforge.fluids.FluidStack(local, amount);
    }

    public static List<Component> lines(int amount, int capacity, FluidStack fluid, int efficiencyBasisPoints,
                                        int expected, int current, int interval) {
        Component fluidName = fluid.isEmpty()
                ? Component.translatable("gui.appraisal.coolant.none")
                : fluid.getDisplayName();
        Component efficiency;
        if (fluid.isEmpty()) {
            efficiency = Component.translatable("gui.appraisal.coolant.efficiency.none");
        } else if (efficiencyBasisPoints <= 0) {
            efficiency = Component.translatable("gui.appraisal.coolant.efficiency.invalid");
        } else {
            efficiency = Component.translatable("gui.appraisal.coolant.efficiency",
                    percent(efficiencyBasisPoints / 100.0D, 0),
                    percent(10000.0D / efficiencyBasisPoints * 100.0D, 2));
        }
        return List.of(
                Component.translatable("gui.appraisal.coolant", amount, capacity),
                Component.translatable("gui.appraisal.coolant.fluid", fluidName),
                efficiency,
                Component.translatable("gui.appraisal.coolant.expected", expected, interval),
                Component.translatable("gui.appraisal.coolant.current", current, interval));
    }

    private static String percent(double value, int decimals) {
        return String.format(Locale.ROOT, "%." + decimals + "f%%", value);
    }
}
