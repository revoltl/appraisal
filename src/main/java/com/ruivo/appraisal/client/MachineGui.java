package com.ruivo.appraisal.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;

/** 空白工作区。槽位参数统一为 16×16 物品的左上角。 */
final class MachineGui {
    private static final ResourceLocation BACKGROUND =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/machine_config.png");

    private static final ResourceLocation BUTTON = ResourceLocation.withDefaultNamespace("widget/button");
    private static final ResourceLocation BUTTON_HOVER = ResourceLocation.withDefaultNamespace("widget/button_highlighted");
    private static final ResourceLocation BUTTON_DISABLED = ResourceLocation.withDefaultNamespace("widget/button_disabled");

    private MachineGui() {}

    /** 文字按钮沿用原版三态精灵，图案按钮使用各自的像素图标。 */
    static void textButton(GuiGraphics graphics, Font font, int x, int y, int width, int height,
                           Component label, boolean enabled, int mouseX, int mouseY) {
        boolean hover = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
        graphics.blitSprite(!enabled ? BUTTON_DISABLED : hover ? BUTTON_HOVER : BUTTON, x, y, width, height);
        graphics.drawString(font, label, x + (width - font.width(label)) / 2, y + (height - 8) / 2,
                enabled ? 0xffffff : 0xaaaaaa, true);
    }

    static void background(GuiGraphics graphics, int left, int top) {
        graphics.blit(BACKGROUND, left, top, 0, 0, 176, 166, 176, 166);
    }

    static void slot(GuiGraphics graphics, int itemX, int itemY) {
        // 从底板的背包首格取 18×18，包括四周各 1 px 的凹槽边缘。
        graphics.blit(BACKGROUND, itemX - 1, itemY - 1, 7, 83, 18, 18, 176, 166);
    }

    static void text(GuiGraphics graphics, Font font, Component line, int x, int y,
                     int width, int color) {
        int w = font.width(line);
        float scale = Math.min(1F, (float) width / Math.max(1, w));
        graphics.pose().pushPose();
        graphics.pose().translate(x, y + (1 - scale) * 4, 0);
        graphics.pose().scale(scale, scale, 1F);
        graphics.drawString(font, line, 0, 0, color, false);
        graphics.pose().popPose();
    }
}
