package com.ruivo.appraisal.client;

import com.ruivo.appraisal.machine.PluginBoxMenu;
import com.ruivo.appraisal.plugin.MachinePluginStats;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

import java.util.List;

public final class PluginBoxScreen extends AppraisalContainerScreen<PluginBoxMenu> {
    private static final ResourceLocation BUTTON_BASE_9 =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/button_base_9.png");
    private static final ResourceLocation BUTTON_ICON_PLUGIN =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/button_plugin_icon.png");
    private static final ResourceLocation BUTTON_ICON_BACK =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/button_back_icon.png");

    private final PluginStatPanel panel = new PluginStatPanel(MachinePluginStats.PLUGIN_BOX);

    public PluginBoxScreen(PluginBoxMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    private final SharingPanel sharing = new SharingPanel();

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        if (!menu.sharingPage()) super.renderLabels(graphics, mouseX, mouseY);
        else {
            sharing.label(graphics, font, menu);
            graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
        }
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTick, int mouseX, int mouseY) {
        if (menu.plugins() || menu.sharingPage()) {
            panel.render(g, font, menu.stats(), leftPos, topPos);
        } else {
            MachineGui.background(g, leftPos, topPos);
            MachineGauges.renderEnergy(g, leftPos, topPos, menu.energy(), menu.capacity());
            for (int i = 0; i < 4; ++i) {
                MachineGui.slot(g, leftPos + menu.getSlot(i).x, topPos + menu.getSlot(i).y);
            }
        }
        int x = leftPos + 159, y = topPos + 4;
        g.blit(BUTTON_BASE_9, x, y, 0, 0, 9, 9, 9, 9);
        g.blit((menu.plugins() || menu.sharingPage()) ? BUTTON_ICON_BACK : BUTTON_ICON_PLUGIN, x, y, 0, 0, 9, 9, 9, 9);
        if (isHovering(159, 4, 9, 9, mouseX, mouseY)) g.fill(x, y, x + 9, y + 9, 0x40FFFFFF);
    }

    @Override
    public boolean mouseScrolled(double x, double y, double dx, double dy) {
        return (menu.plugins() || menu.sharingPage()) && panel.scroll(x - leftPos, y - topPos, dy) || super.mouseScrolled(x, y, dx, dy);
    }

    @Override
    public boolean mouseClicked(double x, double y, int button) {
        if (button == 0 && (menu.plugins() || menu.sharingPage())
                && sharing.click(menu, x - leftPos, y - topPos, 1, this::sendButton)) return true;
        if (button == 0 && isHovering(159, 4, 9, 9, x, y)) {
            sendButton((menu.plugins() || menu.sharingPage()) ? 0 : 1);
            return true;
        }
        return super.mouseClicked(x, y, button);
    }

    private void sendButton(int id) {
        playClick();
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    private void playClick() {
        if (minecraft != null) {
            minecraft.getSoundManager().play(
                    net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                            net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }

    @Override
    public void render(GuiGraphics g, int x, int y, float partialTick) {
        super.render(g, x, y, partialTick);
        if (menu.plugins()) PluginSlotBadges.render(g, font, menu::getPluginStack, leftPos, topPos);
        if (menu.plugins() || menu.sharingPage()) sharing.draw(g, font, menu, panel, leftPos, topPos, x, y);
        renderTooltip(g, x, y);
        if (isHovering(159, 4, 9, 9, x, y)) {
            g.renderTooltip(font, Component.translatable((menu.plugins() || menu.sharingPage()) ? "gui.appraisal.back" : "gui.appraisal.plugin"), x, y);
        } else if (!(menu.plugins() || menu.sharingPage()) && isHovering(MachineGauges.ENERGY_X, MachineGauges.Y,
                MachineGauges.ENERGY_WIDTH, MachineGauges.HEIGHT, x, y)) {
            g.renderComponentTooltip(font, List.of(
                    Component.translatable("gui.appraisal.energy", menu.energy(), menu.capacity()),
                    Component.translatable("gui.appraisal.energy.transfer", menu.transfer())), x, y);
        }
    }
}
