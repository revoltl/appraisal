package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.plugin.PluginStats;
import com.ruivo.appraisal.recipe.CoolantRecipe;
import com.ruivo.appraisal.recipe.CoolantRecipeInput;
import com.ruivo.appraisal.registry.ModRecipes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * 冷却液的共享计算。
 *
 * <p>流体能力仍然接受任意流体，是否算作冷却液由配方列表决定。
 * 效率越高，同样百分比下实际消耗越少。查询结果按流体缓存，
 * 数据包重载时清空。</p>
 */
public final class CoolantSystem {

    public record Info(boolean valid, double efficiency, Fluid fluid) {
    }

    public static final Info INVALID = new Info(false, 0.0D, null);

    private static final Map<Fluid, Info> CACHE = new ConcurrentHashMap<>();
    private static final AtomicInteger GENERATION = new AtomicInteger();

    private CoolantSystem() {
    }

    public static int generation() {
        return GENERATION.get();
    }

    public static void invalidate() {
        CACHE.clear();
        GENERATION.incrementAndGet();
    }

    public static Info resolve(Level level, FluidStack stack) {
        if (level == null || stack.isEmpty()) {
            return INVALID;
        }
        return CACHE.computeIfAbsent(stack.getFluid(), fluid -> lookup(level, fluid));
    }

    private static Info lookup(Level level, Fluid fluid) {
        var recipes = level.getRecipeManager().getAllRecipesFor(ModRecipes.COOLANT_TYPE.get());
        for (net.minecraft.world.item.crafting.RecipeHolder<CoolantRecipe> holder : recipes) {
            CoolantRecipe recipe = holder.value();
            if (recipe.fluid().test(fluid)) {
                return new Info(true, recipe.efficiency(), fluid);
            }
        }
        if (fluid.isSame(net.minecraft.world.level.material.Fluids.WATER)) {
            return new Info(true, 1.0D, fluid);
        }
        return INVALID;
    }

    public static int expectedPerInterval(FluidTank tank, PluginStats stats, Info info) {
        if (!info.valid()) {
            return 0;
        }
        double fraction = stats.coolantFraction();
        if (fraction <= 0.0D) {
            return 0;
        }
        return (int) Math.ceil(tank.getCapacity() * fraction / info.efficiency());
    }

    public static int consume(FluidTank tank, PluginStats stats, Info info) {
        int amount = expectedPerInterval(tank, stats, info);
        if (amount <= 0 || tank.getFluidAmount() < amount) {
            return 0;
        }
        tank.drain(amount, IFluidHandler.FluidAction.EXECUTE);
        return amount;
    }

    public static int interval() {
        return Math.max(1, com.ruivo.appraisal.AppraisalConfig.COOLANT_INTERVAL.get());
    }

    public static CoolantRecipe recipe(Level level, FluidStack stack) {
        if (level == null || stack.isEmpty()) {
            return null;
        }
        return level.getRecipeManager()
                .getRecipeFor(ModRecipes.COOLANT_TYPE.get(), new CoolantRecipeInput(stack), level)
                .map(net.minecraft.world.item.crafting.RecipeHolder::value)
                .orElse(null);
    }
}
