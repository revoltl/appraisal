package com.ruivo.appraisal.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;

/** Shared label positions for the 176 × 166 container layouts. */
abstract class AppraisalContainerScreen<M extends AbstractContainerMenu> extends AbstractContainerScreen<M> {
    static final int TITLE_Y = 5;

    protected AppraisalContainerScreen(M menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        titleLabelY = TITLE_Y;
        inventoryLabelY = imageHeight - 93;
    }
}
