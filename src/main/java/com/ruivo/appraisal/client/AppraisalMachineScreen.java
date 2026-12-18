package com.ruivo.appraisal.client;

import com.ruivo.appraisal.machine.AppraisalMachineMenu;
import com.ruivo.appraisal.machine.AppraisalMachineBlockEntity;
import com.ruivo.appraisal.plugin.MachinePluginStats;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/** 鉴定机主界面、库存和插件页共用菜单。 */
public class AppraisalMachineScreen extends AppraisalContainerScreen<AppraisalMachineMenu> {

    private static final ResourceLocation ARROW_BACK =
            ResourceLocation.withDefaultNamespace("textures/gui/container/furnace.png");
    private static final ResourceLocation ARROW_FULL =
            ResourceLocation.withDefaultNamespace("container/furnace/burn_progress");

    private static final ResourceLocation BUTTON_BASE_18 =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/button_base_18.png");
    private static final ResourceLocation BUTTON_ICON_STORAGE =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/button_storage_icon.png");
    private static final ResourceLocation BUTTON_BASE_9 =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/button_base_9.png");
    private static final ResourceLocation BUTTON_ICON_PLUGIN =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/button_plugin_icon.png");
    private static final ResourceLocation BUTTON_ICON_BACK =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/button_back_icon.png");
    private static final ResourceLocation BUTTON_ICON_PREV =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/button_prev_icon.png");
    private static final ResourceLocation BUTTON_ICON_NEXT =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/button_next_icon.png");

    private static final ResourceLocation TEX_STORAGE =
            ResourceLocation.withDefaultNamespace("textures/gui/container/shulker_box.png");

    private static final int STORAGE_BUTTON_X = 149;
    private static final int STORAGE_BUTTON_Y = 29;
    private static final int SPLIT_Y = 51;
    private static final int ARROW_OFFSET = 21;
    private static final int NAV_NEXT_X = 159;
    private static final int NAV_Y = 4;

    private static final int ARROW_WIDTH = 24;
    private static final int ARROW_HEIGHT = 16;

    public AppraisalMachineScreen(AppraisalMachineMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    private final SharingPanel sharing = new SharingPanel();

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        if (menu.learningPage()) {
            graphics.drawString(font, LearningPanel.text("title"), titleLabelX, titleLabelY, 0x404040, false);
            graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
        } else if (!menu.sharingPage()) super.renderLabels(graphics, mouseX, mouseY);
        else {
            sharing.label(graphics, font, menu);
            graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, 0x404040, false);
        }
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int left = leftPos;
        int top = topPos;
        if (menu.learningPage()) {
            LearningPanel.draw(graphics, font, menu, left, top, mouseX, mouseY);
            drawIconButton(graphics, left + 159, top + 4, 9, 9, BUTTON_BASE_9, BUTTON_ICON_BACK, mouseX, mouseY);
            return;
        }

        int page = menu.getPage();
        if (page == AppraisalMachineMenu.PAGE_STORAGE) {
            graphics.blit(TEX_STORAGE, left, top, 0, 0, imageWidth, imageHeight, 256, 256);
        } else if (page == AppraisalMachineMenu.PAGE_PLUGIN || menu.sharingPage()) {
            pluginPanel.render(graphics, font, menu.getPluginStats(), left, top);
        } else {
            MachineGui.background(graphics, left, top);
        }

        switch (menu.getPage()) {
            case AppraisalMachineMenu.PAGE_MAIN -> {
                drawIconButton(graphics, left + STORAGE_BUTTON_X, top + STORAGE_BUTTON_Y, 18, 18, BUTTON_BASE_18, BUTTON_ICON_STORAGE, mouseX, mouseY);
                drawIconButton(graphics, left + 159, top + 4, 9, 9, BUTTON_BASE_9, BUTTON_ICON_PLUGIN, mouseX, mouseY);
                renderMain(graphics, left, top);
                drawSplitButton(graphics, left + STORAGE_BUTTON_X, top + SPLIT_Y, mouseX, mouseY);
            }
            case AppraisalMachineMenu.PAGE_STORAGE -> {
                drawIconButton(graphics, left + 159, top + 4, 9, 9, BUTTON_BASE_9, BUTTON_ICON_BACK, mouseX, mouseY);
                drawIconButton(graphics, left + 148, top + 72, 9, 9, BUTTON_BASE_9, BUTTON_ICON_PREV, mouseX, mouseY);
                drawIconButton(graphics, left + 159, top + 72, 9, 9, BUTTON_BASE_9, BUTTON_ICON_NEXT, mouseX, mouseY);
            }
            case AppraisalMachineMenu.PAGE_PLUGIN, AppraisalMachineMenu.PAGE_SHARE -> {
                drawIconButton(graphics, left + 159, top + 4, 9, 9, BUTTON_BASE_9, BUTTON_ICON_BACK, mouseX, mouseY);
            }
            default -> {
            }
        }
    }

    private void drawIconButton(GuiGraphics graphics, int x, int y, int width, int height,
                                ResourceLocation base, ResourceLocation icon, int mouseX, int mouseY) {
        graphics.blit(base, x, y, 0, 0, width, height, width, height);
        if (icon != null) {
            graphics.blit(icon, x, y, 0, 0, width, height, width, height);
        }
        boolean hovered = mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        if (hovered) {
            graphics.fill(x, y, x + width, y + height, 0x40FFFFFF);
        }
    }

    private void renderMain(GuiGraphics graphics, int left, int top) {
        MachineGauges.render(graphics, left, top, menu.getData(AppraisalMachineMenu.DATA_ENERGY),
                menu.getData(AppraisalMachineMenu.DATA_ENERGY_MAX), coolant(), menu.getData(AppraisalMachineMenu.DATA_COOLANT_MAX));
        int levelValue = menu.getData(AppraisalMachineMenu.DATA_LEVEL);
        int pluginBonus = menu.getPluginStats().levelBonus();
        int levelColor = LevelPalette.color(levelValue);
        Component levelText = Component.translatable("gui.appraisal.machine_level.prefix")
                .append(Component.translatable("gui.appraisal.machine_level.value",
                        Component.literal(String.valueOf(levelValue))
                                .withStyle(style -> style.withColor(levelColor))))
                .append(Component.translatable("gui.appraisal.machine_level.bonus",
                                Component.literal("+" + pluginBonus)
                                        .withStyle(style -> style.withColor(levelColor)))
                        .withStyle(style -> style.withColor(levelColor)));
        MachineGui.text(graphics, font, levelText, left + 38, top + 17, 103, 0x404040);
        String count = menu.activeThreads() + "/" + AppraisalMachineMenu.INPUT_COUNT;
        graphics.drawString(font, count, left + 158 - font.width(count) / 2, top + 17, 0x404040, false);
        for (int i = 0; i < AppraisalMachineMenu.INPUT_COUNT; i++) {
            int x = left + AppraisalMachineMenu.inputX(i);
            int y = top + AppraisalMachineMenu.inputY(i);
            MachineGui.slot(graphics, x, y);
            if (i >= menu.activeThreads()) {
                graphics.fill(x, y, x + 16, y + 16, 0x80303030);
                if (!menu.getSlot(i).hasItem()) {
                    graphics.fill(x + 5, y + 3, x + 11, y + 9, 0xFFCCCCCC);
                    graphics.fill(x + 6, y + 4, x + 10, y + 8, 0xFF606060);
                    graphics.fill(x + 4, y + 7, x + 12, y + 13, 0xFFE4E4E4);
                    graphics.fill(x + 7, y + 9, x + 9, y + 11, 0xFF606060);
                }
                continue;
            }
            int arrowX = x + ARROW_OFFSET;
            if (menu.getData(AppraisalMachineMenu.DATA_REQUIRED_LEVEL + i) > levelValue
                    || menu.getData(AppraisalMachineMenu.DATA_OUTPUT_ISSUE + i) != 0) {
                graphics.drawString(font, "!", arrowX + 10, y + 4, 0xFF4949, true);
                continue;
            }
            graphics.blit(ARROW_BACK, arrowX, y, 79, 34, ARROW_WIDTH, ARROW_HEIGHT, 256, 256);
            int progress = menu.getData(AppraisalMachineMenu.DATA_PROGRESS + i);
            int total = Math.max(1, menu.getData(AppraisalMachineMenu.DATA_PROGRESS_TOTAL + i));
            int fill = Math.clamp((long) ARROW_WIDTH * progress / total, 0, ARROW_WIDTH);
            if (fill > 0) {
                graphics.blitSprite(ARROW_FULL, ARROW_WIDTH, ARROW_HEIGHT, 0, 0, arrowX, y, fill, ARROW_HEIGHT);
            }
        }
    }

    private void drawSplitButton(GuiGraphics g, int x, int y, int mouseX, int mouseY) {
        drawIconButton(g, x, y, 18, 18, BUTTON_BASE_18, null, mouseX, mouseY);
        boolean enabled = menu.getData(AppraisalMachineMenu.DATA_AUTO_SPLIT) != 0;
        int ink = enabled ? 0xFF90FFAB : 0xFF333941;
        if (enabled) g.fill(x + 2, y + 2, x + 16, y + 16, 0xFF24543E);
        g.fill(x + 3, y + 8, x + 8, y + 10, ink);
        g.fill(x + 7, y + 5, x + 8, y + 13, ink);
        for (int dy = 5; dy <= 12; dy += 7) {
            g.fill(x + 8, y + dy, x + 15, y + dy + 1, ink);
            for (int d = 1; d <= 2; d++) {
                g.fill(x + 14 - d, y + dy - d, x + 15 - d, y + dy + d + 1, ink);
            }
        }
    }

    private final PluginStatPanel pluginPanel = new PluginStatPanel(MachinePluginStats.APPRAISAL_MACHINE);

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && (menu.learningPage() || menu.getPage() == AppraisalMachineMenu.PAGE_MAIN)
                && LearningPanel.click(menu, mouseX-leftPos, mouseY-topPos, AppraisalMachineMenu.PAGE_MAIN, this::sendButton)) return true;
        if (button == 0 && (menu.getPage() == AppraisalMachineMenu.PAGE_PLUGIN || menu.sharingPage())
                && sharing.click(menu, mouseX - leftPos, mouseY - topPos, AppraisalMachineMenu.PAGE_PLUGIN, this::sendButton)) return true;
        if (button == 0) {
            int left = leftPos;
            int top = topPos;
            int page = menu.getPage();
            if (page == AppraisalMachineMenu.PAGE_MAIN) {
                if (inside(mouseX, mouseY, left + STORAGE_BUTTON_X, top + SPLIT_Y, 18, 18)) {
                    sendButton(AppraisalMachineMenu.BUTTON_AUTO_SPLIT);
                    return true;
                }
                if (inside(mouseX, mouseY, left + STORAGE_BUTTON_X, top + STORAGE_BUTTON_Y, 18, 18)) {
                    sendButton(AppraisalMachineMenu.PAGE_STORAGE);
                    return true;
                }
                if (inside(mouseX, mouseY, left + NAV_NEXT_X, top + NAV_Y, 10, 10)) {
                    sendButton(AppraisalMachineMenu.PAGE_PLUGIN);
                    return true;
                }
            } else {
                if (inside(mouseX, mouseY, left + NAV_NEXT_X, top + NAV_Y, 10, 10)) {
                    sendButton(AppraisalMachineMenu.PAGE_MAIN);
                    return true;
                }
            }
            if (menu.getPage() == AppraisalMachineMenu.PAGE_STORAGE) {
                if (inside(mouseX, mouseY, left + 148, top + 72, 9, 9)) {
                    playClick();
                    packetPage(menu.getData(AppraisalMachineMenu.DATA_STORAGE_PAGE) - 1);
                    return true;
                }
                if (inside(mouseX, mouseY, left + 159, top + 72, 9, 9)) {
                    playClick();
                    packetPage(menu.getData(AppraisalMachineMenu.DATA_STORAGE_PAGE) + 1);
                    return true;
                }
            }
        }
        // 通过菜单在服务端按当前展示的物品类型扣减。
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if ((menu.getPage() == AppraisalMachineMenu.PAGE_PLUGIN || menu.sharingPage())
                && pluginPanel.scroll(mouseX - leftPos, mouseY - topPos, scrollY)) {
            return true;
        }
        if (menu.getPage() == AppraisalMachineMenu.PAGE_STORAGE && scrollY != 0.0D) {
            int current = menu.getData(AppraisalMachineMenu.DATA_STORAGE_PAGE);
            packetPage(current + (scrollY > 0.0D ? -1 : 1));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    private void sendButton(int id) {
        if (id != AppraisalMachineMenu.UPGRADE) playClick();
        if (minecraft != null && minecraft.gameMode != null) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, id);
        }
    }

    private void packetPage(int page) {
        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                new com.ruivo.appraisal.network.StorageScrollPayload(page));
    }

    private void playClick() {
        if (minecraft != null) {
            minecraft.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                    net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
        }
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }

    @Override
    protected void renderTooltip(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderTooltip(graphics, mouseX, mouseY);
        List<Component> lines = customTooltip(mouseX, mouseY);
        if (!lines.isEmpty()) {
            graphics.renderComponentTooltip(font, lines, mouseX, mouseY);
        }
    }

    private FluidStack coolant() {
        return CoolantTooltip.syncedFluid(menu.getData(AppraisalMachineMenu.DATA_COOLANT_FLUID_ID),
                menu.getData(AppraisalMachineMenu.DATA_COOLANT), menu.getMachine().getCoolantFluid());
    }

    private List<Component> customTooltip(int mouseX, int mouseY) {
        if (menu.learningPage() || menu.getPage() == AppraisalMachineMenu.PAGE_MAIN) {
            var lines = LearningPanel.tooltip(menu, mouseX-leftPos, mouseY-topPos);
            if (menu.learningPage() || !lines.isEmpty()) return lines;
        }
        int left = leftPos;
        int top = topPos;
        int page = menu.getPage();
        if (page == AppraisalMachineMenu.PAGE_MAIN) {
            if (inside(mouseX, mouseY, left + MachineGauges.ENERGY_X, top + MachineGauges.Y,
                    MachineGauges.ENERGY_WIDTH, MachineGauges.HEIGHT)) {
                return List.of(
                        Component.translatable("gui.appraisal.energy",
                                menu.getData(AppraisalMachineMenu.DATA_ENERGY),
                                menu.getData(AppraisalMachineMenu.DATA_ENERGY_MAX)),
                        Component.translatable("gui.appraisal.energy.transfer",
                                menu.getData(AppraisalMachineMenu.DATA_TRANSFER)),
                        Component.translatable("gui.appraisal.energy.expected",
                                menu.getData(AppraisalMachineMenu.DATA_ENERGY_EXPECTED)),
                        Component.translatable("gui.appraisal.energy.current",
                                menu.getData(AppraisalMachineMenu.DATA_ENERGY_CURRENT)));
            }
            if (inside(mouseX, mouseY, left + MachineGauges.COOLANT_X, top + MachineGauges.Y,
                    MachineGauges.COOLANT_WIDTH, MachineGauges.HEIGHT)) {
                return CoolantTooltip.lines(
                        menu.getData(AppraisalMachineMenu.DATA_COOLANT),
                        menu.getData(AppraisalMachineMenu.DATA_COOLANT_MAX),
                        coolant(),
                        menu.getData(AppraisalMachineMenu.DATA_COOLANT_EFFICIENCY),
                        menu.getData(AppraisalMachineMenu.DATA_COOLANT_EXPECTED),
                        menu.getData(AppraisalMachineMenu.DATA_COOLANT_CURRENT),
                        menu.getData(AppraisalMachineMenu.DATA_COOLANT_INTERVAL));
            }
            if (inside(mouseX, mouseY, left + STORAGE_BUTTON_X, top + SPLIT_Y, 18, 18)) {
                boolean split = menu.getData(AppraisalMachineMenu.DATA_AUTO_SPLIT) != 0;
                return List.of(Component.translatable("gui.appraisal.split." + (split ? "on" : "off")),
                        Component.translatable("gui.appraisal.split.hint"));
            }
            for (int i = 0; i < AppraisalMachineMenu.INPUT_COUNT; i++) {
                int x = left + AppraisalMachineMenu.inputX(i);
                int y = top + AppraisalMachineMenu.inputY(i);
                if (i >= menu.activeThreads()) {
                    if (!menu.getSlot(i).hasItem() && inside(mouseX, mouseY, x - 1, y - 1, 18, 18)) {
                        return List.of(Component.translatable("gui.appraisal.thread.locked"));
                    }
                    continue;
                }
                if (!inside(mouseX, mouseY, x + ARROW_OFFSET, y, ARROW_WIDTH, ARROW_HEIGHT)) continue;
                int required = menu.getData(AppraisalMachineMenu.DATA_REQUIRED_LEVEL + i);
                if (required > menu.getData(AppraisalMachineMenu.DATA_LEVEL)) {
                    return List.of(Component.translatable("gui.appraisal.level_too_low", required));
                }
                int issue = menu.getData(AppraisalMachineMenu.DATA_OUTPUT_ISSUE + i);
                if (issue != 0) {
                    return List.of(Component.translatable(issue == AppraisalMachineBlockEntity.MISSING_INFINITY
                            ? "gui.appraisal.thread.missing_infinity" : "gui.appraisal.thread.blacklisted"));
                }
                int progress = menu.getData(AppraisalMachineMenu.DATA_PROGRESS + i);
                int total = menu.getData(AppraisalMachineMenu.DATA_PROGRESS_TOTAL + i);
                return List.of(Component.translatable("gui.appraisal.thread", i + 1),
                        Component.translatable("gui.appraisal.progress", (progress * 100L / Math.max(1, total)) + "%"),
                        Component.translatable("gui.appraisal.progress.expected_time", total),
                        Component.translatable("gui.appraisal.progress.current_time", progress));
            }
            if (inside(mouseX, mouseY, left + STORAGE_BUTTON_X, top + STORAGE_BUTTON_Y, 18, 18)) {
                return List.of(Component.translatable("gui.appraisal.storage"));
            }
            if (inside(mouseX, mouseY, left + 159, top + 4, 10, 10)) {
                return List.of(Component.translatable("gui.appraisal.plugin"));
            }
        }
        if (menu.getPage() == AppraisalMachineMenu.PAGE_STORAGE) {
            if (inside(mouseX, mouseY, left + 148, top + 72, 9, 9)) {
                return List.of(Component.translatable("gui.appraisal.prev_page"));
            }
            if (inside(mouseX, mouseY, left + 159, top + 72, 9, 9)) {
                return List.of(Component.translatable("gui.appraisal.next_page"));
            }
        } else if (inside(mouseX, mouseY, left + 159, top + 4, 10, 10)) {
            return List.of(Component.translatable("gui.appraisal.back"));
        }
        return List.of();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        if (menu.getPage() == AppraisalMachineMenu.PAGE_MAIN) {
            LearningPanel.icon(graphics, leftPos, topPos, mouseX, mouseY);
        } else if (menu.getPage() == AppraisalMachineMenu.PAGE_PLUGIN) {
            PluginSlotBadges.render(graphics, font, menu::getPluginStack, leftPos, topPos);
        }
        if (menu.getPage() == AppraisalMachineMenu.PAGE_PLUGIN || menu.sharingPage()) sharing.draw(graphics, font, menu, pluginPanel, leftPos, topPos, mouseX, mouseY);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
