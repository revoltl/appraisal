package com.ruivo.appraisal.plugin;

import com.ruivo.appraisal.training.TrainingResults;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;

import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/** Direct and advanced appraisal share model matching, but roll their outputs differently. */
public record ModelEffects(Map<Item, Double> bonusChances, boolean suppressOthers,
                           Set<Item> whitelist, Map<Item, Double> extra) {
    public static ModelEffects collect(Block block, Iterable<ItemStack> plugins) {
        Map<Item, Double> bonuses = new HashMap<>();
        Set<Item> whitelist = new HashSet<>();
        Map<Item, Double> extra = new LinkedHashMap<>();
        boolean suppress = false;
        if (block == null) return new ModelEffects(bonuses, false, whitelist, extra);
        var key = BuiltInRegistries.BLOCK.getKey(block);
        for (ItemStack stack : plugins) {
            if (!(stack.getItem() instanceof ModelPluginItem)) continue;
            var model = TrainingResults.model(stack);
            // Suppression applies to every input, even when this model has no matching entries.
            suppress |= model.suppress();
            var trained = model.entries().get(key);
            if (trained == null) continue;
            for (var entry : trained.entrySet()) {
                Item item = BuiltInRegistries.ITEM.get(entry.getKey());
                double value = entry.getValue();
                if (item == Items.AIR || !Double.isFinite(value)) continue;
                bonuses.merge(item, value, Double::sum);
                whitelist.add(item);
                if (model.infinite() && value > 0) extra.merge(item, value, Double::sum);
            }
        }
        return new ModelEffects(bonuses, suppress, whitelist, extra);
    }
}
