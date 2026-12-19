package com.ruivo.appraisal.item;

import com.ruivo.appraisal.AppraisalConfig;
import com.ruivo.appraisal.machine.PluginBoxBlockEntity;
import com.ruivo.appraisal.plugin.PluginStats;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

public class PluginBoxItem extends BlockItem {

    public PluginBoxItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> tooltip,
                                TooltipFlag flag) {
        PluginStats stats = GeneratorTooltip.readStats(stack, context,
                PluginBoxBlockEntity.SLOTS, PluginBoxBlockEntity.TOOLS);
        MachineTooltip.appendStatus(stack, tooltip);
        tooltip.add(Component.translatable("tooltip.appraisal.plugin_box.usage")
                .withStyle(ChatFormatting.GRAY));
        // 方块物品没有日照环境，显示无遮挡晴天正午的光伏产出。
        GeneratorTooltip.addEnergyLines(tooltip, stats,
                stats.solarGeneration(),
                AppraisalConfig.PLUGIN_BOX_TRANSFER.get(),
                AppraisalConfig.PLUGIN_BOX_CAPACITY.get(),
                "tooltip.appraisal.decay_generator.generation",
                "tooltip.appraisal.decay_generator.transfer",
                "tooltip.appraisal.decay_generator.capacity");
    }
}
