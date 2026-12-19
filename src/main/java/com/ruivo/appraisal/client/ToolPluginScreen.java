package com.ruivo.appraisal.client;

import com.ruivo.appraisal.machine.ToolPluginMenu;
import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.tool.PluginConfigurableTool;
import com.ruivo.appraisal.plugin.PluginTooltip;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 工具插件配置面板，复用鉴定机的插件页背景。
 */
public class ToolPluginScreen extends AppraisalContainerScreen<ToolPluginMenu> {

    private final PluginStatPanel pluginPanel;

    public ToolPluginScreen(ToolPluginMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        pluginPanel = new PluginStatPanel(inventory.player.getMainHandItem().getItem() instanceof PluginConfigurableTool tool
                ? tool.supportedPluginStats() : Set.of());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        PluginSlotBadges.render(graphics, font, menu::getPluginStack, leftPos, topPos);
        this.renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        pluginPanel.render(graphics, font, menu.getPluginStats(), leftPos, topPos);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
        return pluginPanel.scroll(mouseX - leftPos, mouseY - topPos, scrollY)
                || super.mouseScrolled(mouseX, mouseY, scrollY);
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        if (hoveredSlot != null && hoveredSlot.hasItem()) {
            ItemStack stack = hoveredSlot.getItem();
            if (stack.getItem() instanceof PluginItem plugin) {
                List<Component> lines = new ArrayList<>(getTooltipFromContainerItem(stack));
                for (Component line : PluginTooltip.lines(plugin.spec())) {
                    if (!lines.contains(line)) {
                        lines.add(line);
                    }
                }
                graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
                return;
            }
        }
        super.renderTooltip(graphics, mouseX, mouseY);
    }
}
