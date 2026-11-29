package com.ruivo.appraisal.client;

import com.ruivo.appraisal.plugin.PluginItem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/**
 * 插件安装上限角标的统一绘制。GUI 和 JEI 共用，z 层抬高避免被物品盖住。
 */
public final class PluginBadgeRenderer {

    private static final int COLOR = 0xFFD700;
    private static final float Z_OFFSET = 300.0F;

    private PluginBadgeRenderer() {
    }

    public static void render(GuiGraphics graphics, Font font, ItemStack stack, int slotX, int slotY) {
        if (!(stack.getItem() instanceof PluginItem plugin)) {
            return;
        }
        int limit = plugin.installLimit();
        String text = limit == Integer.MAX_VALUE ? "∞" : Integer.toString(limit);
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, Z_OFFSET);
        int x = slotX + 16 - font.width(text);
        graphics.drawString(font, text, x, slotY, COLOR, true);
        graphics.pose().popPose();
    }
}
