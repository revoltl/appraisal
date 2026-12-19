package com.ruivo.appraisal.item;

import com.ruivo.appraisal.AppraisalConfig;

import com.ruivo.appraisal.machine.DecayGeneratorBlockEntity;
import com.ruivo.appraisal.plugin.PluginStats;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * 衰变发电机的方块物品。Tooltip 读取方块数据里的插件槽，按插件状态显示容量、传输和产出，
 * 有加成时在括号里标出增加量。
 */
public class DecayGeneratorItem extends BlockItem {

    public DecayGeneratorItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> tooltip,
                                TooltipFlag flag) {
        PluginStats stats = GeneratorTooltip.readStats(stack, context,
                DecayGeneratorBlockEntity.SLOT_COUNT, DecayGeneratorBlockEntity.PLUGIN_START);
        MachineTooltip.appendStatus(stack, tooltip);
        tooltip.add(Component.translatable("tooltip.appraisal.decay_generator.usage")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.appraisal.decay_generator.usage2")
                .withStyle(ChatFormatting.GRAY));
        GeneratorTooltip.addEnergyLines(tooltip, stats,
                AppraisalConfig.DECAY_GENERATOR_GENERATION.get(),
                AppraisalConfig.DECAY_GENERATOR_TRANSFER.get(),
                AppraisalConfig.DECAY_GENERATOR_CAPACITY.get(),
                "tooltip.appraisal.decay_generator.generation",
                "tooltip.appraisal.decay_generator.transfer",
                "tooltip.appraisal.decay_generator.capacity");
    }
}
