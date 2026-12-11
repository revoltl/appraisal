package com.ruivo.appraisal.compat.jei;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI 联动页的槽位底图。使用 JEI 自带的 18x18 容器槽贴图，物品和流体会居中落在里面。
 */
public final class JeiSlotBackground {

    private static final ResourceLocation SLOT =
            ResourceLocation.fromNamespaceAndPath("jei", "textures/gui/sprites/slot.png");

    private JeiSlotBackground() {
    }

    public static void draw(GuiGraphics graphics, int x, int y) {
        graphics.blit(SLOT, x - 1, y - 1, 0, 0, 18, 18, 18, 18);
    }
}
