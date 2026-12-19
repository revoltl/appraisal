package com.ruivo.appraisal.item;

import com.ruivo.appraisal.AppraisalConfig;
import com.ruivo.appraisal.machine.LavaGeneratorBlockEntity;
import com.ruivo.appraisal.plugin.PluginStats;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

/**
 * 熔岩发电机的方块物品。说明三行玩法，并显示当前的发电、传输、容量和两个储罐。
 */
public class LavaGeneratorItem extends BlockItem {

    public LavaGeneratorItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> tooltip,
                                TooltipFlag flag) {
        MachineTooltip.appendStatus(stack, tooltip);
        tooltip.add(Component.translatable("tooltip.appraisal.lava_generator.usage")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.appraisal.lava_generator.usage2")
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable("tooltip.appraisal.lava_generator.usage3")
                .withStyle(ChatFormatting.GRAY));

        PluginStats stats = GeneratorTooltip.readStats(stack, context,
                LavaGeneratorBlockEntity.SLOT_COUNT, LavaGeneratorBlockEntity.PLUGIN_START);
        GeneratorTooltip.addEnergyLines(tooltip, stats,
                AppraisalConfig.LAVA_GENERATOR_GENERATION.get(),
                AppraisalConfig.LAVA_GENERATOR_TRANSFER.get(),
                AppraisalConfig.LAVA_GENERATOR_CAPACITY.get(),
                "tooltip.appraisal.lava_generator.generation",
                "tooltip.appraisal.lava_generator.transfer",
                "tooltip.appraisal.lava_generator.capacity");
    }
}
