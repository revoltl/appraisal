package com.ruivo.appraisal.plugin.tool;

import com.ruivo.appraisal.plugin.ModelEffects;
import com.ruivo.appraisal.plugin.PluginAggregator;
import com.ruivo.appraisal.plugin.PluginStats;
import com.ruivo.appraisal.registry.ModDataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 工具插件参数合计。普通插件汇总成 {@link PluginStats}，分类模型插件按当前方块
 * 提供产物权重增幅和抑制白名单。
 */
public record ToolPluginStats(PluginStats general, Map<Item, Double> bonusChances,
                              boolean suppressOthers, Set<Item> whitelist, Map<Item, Double> extra) {

    public ToolPluginStats(PluginStats general, Map<Item, Double> bonusChances, boolean suppressOthers, Set<Item> whitelist) {
        this(general, bonusChances, suppressOthers, whitelist, Map.of());
    }

    public static final ToolPluginStats EMPTY = new ToolPluginStats(
            PluginStats.EMPTY, Map.of(), false, Set.of());

    public static PluginStats general(ItemStack tool) {
        List<ItemStack> plugins = tool.getOrDefault(ModDataComponents.TOOL_PLUGINS.get(), List.of());
        return plugins.isEmpty() ? PluginStats.EMPTY : PluginAggregator.aggregate(plugins);
    }

    public static ToolPluginStats of(ItemStack tool, Block block) {
        List<ItemStack> plugins = tool.getOrDefault(ModDataComponents.TOOL_PLUGINS.get(), List.of());
        var effects = ModelEffects.collect(block, plugins);
        return new ToolPluginStats(general(tool), effects.bonusChances(), effects.suppressOthers(),
                effects.whitelist(), effects.extra());
    }
}
