package com.ruivo.appraisal.compat.jei;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.helpers.IGuiHelper;
import net.minecraft.client.gui.GuiGraphics;

/** Coordinates refer to the 16x16 ingredient inside the JEI slot. */
record JeiSlotBackground(IDrawable slot) {
    JeiSlotBackground(IGuiHelper helper) {
        this(helper.getSlotDrawable());
    }

    void draw(GuiGraphics graphics, int x, int y) {
        slot.draw(graphics, x - 1, y - 1);
    }
}
