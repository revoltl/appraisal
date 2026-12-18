package com.ruivo.appraisal.appraisal;

import com.ruivo.appraisal.compat.Integrations;
import com.ruivo.appraisal.recipe.OutputKind;
import com.ruivo.appraisal.registry.ModTags;
import net.minecraft.world.item.BlockItem;
import com.ruivo.appraisal.recipe.AppraisalOutput;
import com.ruivo.appraisal.recipe.AppraisalRecipe;
import com.ruivo.appraisal.registry.ModRecipes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 鉴定统一入口。世界交互与机器加工都经由这里取配方和结算。
 *
 * <p>取到配方后会经过内置联动增补，结果按配方对象缓存。标签更新时主动清空缓存。</p>
 */
public final class AppraisalEngine {

    private static final Map<AppraisalRecipe, AppraisalRecipe> AUGMENTED =
            Collections.synchronizedMap(new IdentityHashMap<>());

    public static void invalidateIntegrations() {
        AUGMENTED.clear();
    }

    private AppraisalEngine() {
    }

    /**
     * 对配方执行全部内置联动，同一份配方只计算一次。
     */
    public static AppraisalRecipe augment(AppraisalRecipe recipe) {
        if (recipe.integrations().isEmpty()) return recipe;
        return AUGMENTED.computeIfAbsent(recipe, Integrations::augment);
    }

    /**
     * 按方块状态查找鉴定配方。客户端同样可用，前提是配方已同步。
     */
    @Nullable
    public static AppraisalRecipe findRecipe(Level level, BlockState state) {
        return findRecipe(level, state, null);
    }

    @Nullable
    public static AppraisalRecipe findRecipe(Level level, BlockState state, @Nullable AppraisalMode mode) {
        if (state.isAir() || state.hasBlockEntity()) {
            return null;
        }
        for (RecipeHolder<AppraisalRecipe> holder : level.getRecipeManager().getAllRecipesFor(ModRecipes.APPRAISAL_TYPE.get())) {
            AppraisalRecipe recipe = holder.value();
            if ((mode == null || recipe.allows(mode)) && recipe.input().test(state)) {
                return augment(recipe);
            }
        }
        return null;
    }

    public static List<AppraisalDrop> roll(AppraisalRecipe recipe, AppraisalMode mode, int level, RandomSource random) {
        return roll(recipe, mode, level, random, 1.0D);
    }

    /**
     * 带产物概率倍率的结算。倍率为一时与原行为完全一致，小于一或大于一时
     * 先把每个可行产物的概率乘上倍率，再交给概率核心。
     */
    public static List<AppraisalDrop> roll(AppraisalRecipe recipe, AppraisalMode mode, int level,
                                           RandomSource random, double chanceMultiplier) {
        return roll(recipe, mode, level, random, chanceMultiplier, Map.of(), false, Set.of());
    }

    /**
     * 带产物概率倍率、模型插件加算与抑制白名单的结算。
     *
     * <p>模型插件的训练结果按倍率存储，换算成百分数后直接加到对应产物的概率上。
     * 开启抑制时只保留白名单内的产物。</p>
     */
    public static List<AppraisalDrop> roll(AppraisalRecipe recipe, AppraisalMode mode, int level,
                                           RandomSource random, double chanceMultiplier,
                                           Map<Item, Double> bonusChances,
                                           boolean suppressOthers,
                                           Set<Item> whitelist) {
        if (!recipe.allows(mode)) {
            return List.of();
        }
        List<AppraisalOutput> available = prepareOutputs(recipe, level, chanceMultiplier,
                bonusChances, suppressOthers, whitelist);
        if (available.isEmpty()) {
            return List.of();
        }
        return switch (mode) {
            case DIRECT -> ProbabilityCalculator.rollWeighted(available, random);
            case ADVANCED -> ProbabilityCalculator.rollIndependent(available, random);
        };
    }

    public static final int MISSING_INFINITY = 1;
    public static final int BLACKLISTED = 2;
    public record ModelOutputs(List<AppraisalOutput> outputs, int issue) {}

    public static ModelOutputs prepareModelOutputs(AppraisalRecipe recipe, int level, double chanceMultiplier,
            Map<Item, Double> bonusChances, boolean suppressOthers, Set<Item> whitelist,
            Map<Item, Double> extra, boolean infinite) {
        List<AppraisalOutput> outputs = prepareOutputs(recipe, level,
                chanceMultiplier, bonusChances, suppressOthers, whitelist);
        int issue = 0;
        if (!extra.isEmpty()) {
            // 包括未解锁的条目，避免等级绕过或同一产物重复抽取。
            var unlisted = new java.util.LinkedHashMap<>(extra);
            for (AppraisalOutput listed : recipe.outputs()) unlisted.remove(listed.result().item().value());
            if (!unlisted.isEmpty()) {
                List<AppraisalOutput> combined = new ArrayList<>(outputs);
                for (var entry : unlisted.entrySet()) {
                    Item item = entry.getKey();
                    if (item.builtInRegistryHolder().is(ModTags.Items.INFINITE_BLACKLIST)) {
                        if (issue == 0) issue = BLACKLISTED;
                        continue;
                    }
                    if (!infinite) {
                        issue = MISSING_INFINITY;
                        continue;
                    }
                    OutputKind kind = item instanceof BlockItem ? OutputKind.BLOCK : OutputKind.ITEM;
                    combined.add(new AppraisalOutput(new AppraisalOutput.Entry(kind, item.builtInRegistryHolder()),
                            entry.getValue() * 100.0D * chanceMultiplier, recipe.minLevel()));
                }
                outputs = List.copyOf(combined);
            }
        }
        return new ModelOutputs(outputs, issue);
    }

    public static List<AppraisalOutput> prepareOutputs(AppraisalRecipe recipe, int level, double chanceMultiplier,
                                                        Map<Item, Double> bonusChances, boolean suppressOthers,
                                                        Set<Item> whitelist) {
        List<AppraisalOutput> available = new ArrayList<>();
        for (AppraisalOutput output : recipe.outputs()) {
            if (output.minLevel() > level) {
                continue;
            }
            Item item = output.result().item().value();
            if (suppressOthers && !whitelist.contains(item)) {
                continue;
            }
            double probability = (output.probability()
                    + bonusChances.getOrDefault(item, 0.0D) * 100.0D) * chanceMultiplier;
            available.add(new AppraisalOutput(output.result(), probability, output.minLevel()));
        }
        return List.copyOf(available);
    }
}
