package com.ruivo.appraisal.item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 机器方块物品的第一行状态。带有方块实体数据时视为保存过内容，否则是崭新出厂。
 */
public final class MachineTooltip {

    private MachineTooltip() {
    }

    public static void appendStatus(ItemStack stack, List<Component> tooltip) {
        boolean saved = stack.has(DataComponents.BLOCK_ENTITY_DATA);
        Component status = Component.translatable(saved
                        ? "tooltip.appraisal.machine.saved"
                        : "tooltip.appraisal.machine.new")
                .withStyle(ChatFormatting.YELLOW);
        // 名称由 ItemStack 自己放在第 0 位，状态插在名称之后。
        tooltip.add(1, status);
    }
}
