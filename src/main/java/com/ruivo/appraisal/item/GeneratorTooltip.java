package com.ruivo.appraisal.item;

import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.PluginSpec;
import com.ruivo.appraisal.plugin.PluginStats;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * 发电机方块物品共用的数值 Tooltip。描述文本由各自物品负责，这里只处理发电、传输和容量。
 */
public final class GeneratorTooltip {

    private GeneratorTooltip() {
    }

    public static PluginStats readStats(ItemStack stack, TooltipContext context,
                                        int slotCount, int pluginStart) {
        CustomData data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (data == null) {
            return PluginStats.EMPTY;
        }
        CompoundTag tag = data.copyTag();
        if (!tag.contains("inventory")) {
            return PluginStats.EMPTY;
        }
        ItemStackHandler handler = new ItemStackHandler(slotCount);
        handler.deserializeNBT(context.registries(), tag.getCompound("inventory"));
        List<PluginSpec> specs = new ArrayList<>();
        for (int index = pluginStart; index < slotCount; index++) {
            ItemStack pluginStack = handler.getStackInSlot(index);
            if (pluginStack.getItem() instanceof PluginItem plugin && !plugin.spec().isEmpty()) {
                for (int count = 0; count < pluginStack.getCount(); count++) {
                    specs.add(plugin.spec());
                }
            }
        }
        return PluginStats.combine(specs);
    }

    public static void addEnergyLines(List<Component> tooltip, PluginStats stats,
                                      double baseGeneration, int baseTransfer, int baseCapacity,
                                      String generationKey, String transferKey, String capacityKey) {
        int generation = (int) Math.round(baseGeneration * stats.generatorEfficiencyMultiplier());
        int transfer = (int) Math.round(baseTransfer * stats.transferMultiplier());
        int capacity = (int) Math.round(baseCapacity * stats.capacityMultiplier());

        tooltip.add(Component.translatable(generationKey,
                        withBonus(generation + " FE/t", generation - (int) Math.round(baseGeneration), " FE/t"))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(transferKey,
                        withBonus(String.format(Locale.ROOT, "%,d FE/t", transfer),
                                transfer - baseTransfer, " FE/t"))
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.translatable(capacityKey,
                        capacityWithBonus(capacity, baseCapacity))
                .withStyle(ChatFormatting.GRAY));
    }

    private static Component withBonus(String value, int bonus, String unit) {
        if (bonus <= 0) {
            return Component.literal(value);
        }
        return Component.translatable("tooltip.appraisal.decay_generator.with_bonus",
                value, bonus + unit);
    }

    private static Component capacityWithBonus(int capacity, int base) {
        int bonus = capacity - base;
        String value = formatEnergy(capacity);
        if (bonus <= 0) {
            return Component.literal(value);
        }
        return Component.translatable("tooltip.appraisal.decay_generator.with_bonus",
                value, formatEnergy(bonus));
    }

    private static String formatEnergy(int value) {
        if (value >= 1000 && value % 1000 == 0) {
            return (value / 1000) + "k";
        }
        return String.format(Locale.ROOT, "%,d", value);
    }
}
