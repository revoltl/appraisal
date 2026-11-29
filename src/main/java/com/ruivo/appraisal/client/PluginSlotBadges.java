package com.ruivo.appraisal.client;

import com.ruivo.appraisal.plugin.tool.PluginSlotLayout;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

import java.util.function.IntFunction;

/**
 * 插件区九宫格的安装上限角标。
 */
public final class PluginSlotBadges {

    private PluginSlotBadges() {
    }

    public static void render(GuiGraphics graphics, Font font, IntFunction<ItemStack> stacks,
                              int left, int top) {
        for (int index = 0; index < 9; index++) {
            PluginBadgeRenderer.render(graphics, font, stacks.apply(index),
                    left + PluginSlotLayout.slotX(index), top + PluginSlotLayout.slotY(index));
        }
    }
}
