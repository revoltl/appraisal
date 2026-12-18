package com.ruivo.appraisal.client;

import com.ruivo.appraisal.machine.ModelTrainerBlockEntity;
import com.ruivo.appraisal.machine.ModelTrainerMenu;
import com.ruivo.appraisal.plugin.MachinePluginStats;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

/**
 * 模型训练机界面。主页面放四个功能槽和开始按钮，插件页沿用鉴定机的九宫格布局。
 */
public class ModelTrainerScreen extends AppraisalContainerScreen<ModelTrainerMenu> {

    private static final ResourceLocation TEX_MAIN =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/model_trainer_main.png");
    private static final ResourceLocation PROGRESS_BACK =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/train_progress_back.png");
    private static final ResourceLocation PROGRESS_FULL =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/train_progress_full.png");
    private static final ResourceLocation BUTTON_BASE_9 =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/button_base_9.png");
    private static final ResourceLocation BUTTON_ICON_PLUGIN =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/button_plugin_icon.png");
    private static final ResourceLocation BUTTON_ICON_BACK =
            ResourceLocation.fromNamespaceAndPath("appraisal", "textures/gui/button_back_icon.png");

    private static final int PROGRESS_X = 62;
    private static final int PROGRESS_Y = 64;
    private static final int PROGRESS_WIDTH = 54;
    private static final int PROGRESS_HEIGHT = 5;
    private static final int START_X = 136;
    private static final int START_Y = 60;
    private static final int START_WIDTH = 32;
    private static final int START_HEIGHT = 18;
    private static final int PLUGIN_X = 159;
    private static final int PLUGIN_Y = 4;

    public ModelTrainerScreen(ModelTrainerMenu menu, Inventory inventory, Component title) {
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

        if (menu.getPage() == ModelTrainerMenu.PAGE_PLUGIN || menu.sharingPage()) {
            pluginPanel.render(graphics, font, menu.getPluginStats(), left, top);
            drawIconButton(graphics, left + PLUGIN_X, top + PLUGIN_Y, 9, 9,
                    BUTTON_BASE_9, BUTTON_ICON_BACK, mouseX, mouseY);
            return;
        }

        graphics.blit(TEX_MAIN, left, top, 0, 0, imageWidth, imageHeight, imageWidth, imageHeight);
        renderBars(graphics, left, top);
        renderLevel(graphics, left, top);
        renderProgress(graphics, left, top);
        renderStartButton(graphics, left, top, mouseX, mouseY);
        drawIconButton(graphics, left + PLUGIN_X, top + PLUGIN_Y, 9, 9,
                BUTTON_BASE_9, BUTTON_ICON_PLUGIN, mouseX, mouseY);
    }

    private void renderBars(GuiGraphics graphics, int left, int top) {
        MachineGauges.render(graphics, left, top, menu.getData(ModelTrainerMenu.DATA_ENERGY),
                menu.getData(ModelTrainerMenu.DATA_ENERGY_MAX), coolant(), menu.getData(ModelTrainerMenu.DATA_COOLANT_MAX));
    }

    private void renderLevel(GuiGraphics graphics, int left, int top) {
        int levelValue = menu.getData(ModelTrainerMenu.DATA_LEVEL);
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
        graphics.drawString(font, levelText, left + 89 - font.width(levelText) / 2, top + 18,
                0x404040, false);
        renderStatus(graphics, left, top);
    }

    private void renderStatus(GuiGraphics graphics, int left, int top) {
        int status = menu.getData(ModelTrainerMenu.DATA_STATUS);
        if (status == ModelTrainerBlockEntity.STATUS_TRAINING) {
            return;
        }
        Component text = Component.translatable(statusKey(status));
        graphics.drawString(font, text, left + 88 - font.width(text) / 2,
                top + 48, statusColor(status), false);
    }

    private static String statusKey(int status) {
        return switch (status) {
            case ModelTrainerBlockEntity.STATUS_MISSING_MODEL_PLUGIN ->
                    "gui.appraisal.model_trainer.status.missing_model_plugin";
            case ModelTrainerBlockEntity.STATUS_MISSING_TARGET ->
                    "gui.appraisal.model_trainer.status.missing_target";
            case ModelTrainerBlockEntity.STATUS_LEVEL_TOO_LOW ->
                    "gui.appraisal.model_trainer.status.level_too_low";
            case ModelTrainerBlockEntity.STATUS_MISSING_BLOCK_CARD ->
                    "gui.appraisal.model_trainer.status.missing_block_card";
            case ModelTrainerBlockEntity.STATUS_NO_TRAINING_DATA ->
                    "gui.appraisal.model_trainer.status.no_training_data";
            case ModelTrainerBlockEntity.STATUS_MISSING_EXP_CARD ->
                    "gui.appraisal.model_trainer.status.missing_exp_card";
            case ModelTrainerBlockEntity.STATUS_DIMENSION_BREACH ->
                    "gui.appraisal.model_trainer.dimension_breach";
            case ModelTrainerBlockEntity.STATUS_NO_ENERGY ->
                    "gui.appraisal.model_trainer.status.no_energy";
            case ModelTrainerBlockEntity.STATUS_NO_COOLANT ->
                    "gui.appraisal.model_trainer.status.no_coolant";
            default -> "gui.appraisal.model_trainer.ready";
        };
    }

    private static int statusColor(int status) {
        return status == ModelTrainerBlockEntity.STATUS_READY ? 0x55FF55 : 0xFF5555;
    }

    private void renderProgress(GuiGraphics graphics, int left, int top) {
        graphics.blit(PROGRESS_BACK, left + PROGRESS_X, top + PROGRESS_Y, 0, 0,
                PROGRESS_WIDTH, PROGRESS_HEIGHT, PROGRESS_WIDTH, PROGRESS_HEIGHT);
        int progress = menu.getData(ModelTrainerMenu.DATA_PROGRESS);
        int total = Math.max(1, menu.getData(ModelTrainerMenu.DATA_PROGRESS_TOTAL));
        int fillWidth = PROGRESS_WIDTH * progress / total;
        if (fillWidth > 0) {
            graphics.blit(PROGRESS_FULL, left + PROGRESS_X, top + PROGRESS_Y, 0, 0,
                    fillWidth, PROGRESS_HEIGHT, PROGRESS_WIDTH, PROGRESS_HEIGHT);
        }
    }

    private void renderStartButton(GuiGraphics graphics, int left, int top, int mouseX, int mouseY) {
        boolean training = menu.getData(ModelTrainerMenu.DATA_TRAINING) != 0;
        boolean enabled = menu.getData(ModelTrainerMenu.DATA_CAN_START) != 0;
        Component label = Component.translatable(training
                ? "gui.appraisal.model_trainer.stop"
                : "gui.appraisal.model_trainer.start");
        MachineGui.textButton(graphics, font, left + START_X, top + START_Y, START_WIDTH, START_HEIGHT,
                label, enabled, mouseX, mouseY);
    }

    private void drawIconButton(GuiGraphics graphics, int x, int y, int width, int height,
                                ResourceLocation base, ResourceLocation icon, int mouseX, int mouseY) {
        graphics.blit(base, x, y, 0, 0, width, height, width, height);
        if (icon != null) {
            graphics.blit(icon, x, y, 0, 0, width, height, width, height);
        }
        if (inside(mouseX, mouseY, x, y, width, height)) {
            graphics.fill(x, y, x + width, y + height, 0x40FFFFFF);
        }
    }

    private final PluginStatPanel pluginPanel = new PluginStatPanel(MachinePluginStats.MODEL_TRAINER);

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if ((menu.getPage() == ModelTrainerMenu.PAGE_PLUGIN || menu.sharingPage())
                && pluginPanel.scroll(mouseX - leftPos, mouseY - topPos, scrollY)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && (menu.learningPage() || menu.getPage() == ModelTrainerMenu.PAGE_MAIN)
                && LearningPanel.click(menu, mouseX-leftPos, mouseY-topPos, ModelTrainerMenu.BUTTON_PAGE_MAIN, this::sendButton)) return true;
        if (button == 0 && (menu.getPage() == ModelTrainerMenu.PAGE_PLUGIN || menu.sharingPage())
                && sharing.click(menu, mouseX - leftPos, mouseY - topPos, ModelTrainerMenu.BUTTON_PAGE_PLUGIN, this::sendButton)) return true;
        if (button == 0) {
            int left = leftPos;
            int top = topPos;
            if (menu.getPage() == ModelTrainerMenu.PAGE_MAIN) {
                if (inside(mouseX, mouseY, left + PLUGIN_X, top + PLUGIN_Y, 9, 9)) {
                    sendButton(ModelTrainerMenu.BUTTON_PAGE_PLUGIN);
                    return true;
                }
                if (inside(mouseX, mouseY, left + START_X, top + START_Y,
                        START_WIDTH, START_HEIGHT)) {
                    if (menu.getData(ModelTrainerMenu.DATA_CAN_START) != 0) {
                        sendButton(menu.getData(ModelTrainerMenu.DATA_TRAINING) != 0
                                ? ModelTrainerMenu.BUTTON_STOP : ModelTrainerMenu.BUTTON_START);
                    }
                    return true;
                }
            } else if (inside(mouseX, mouseY, left + PLUGIN_X, top + PLUGIN_Y, 9, 9)) {
                sendButton(ModelTrainerMenu.BUTTON_PAGE_MAIN);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void sendButton(int id) {
        if (id != ModelTrainerMenu.UPGRADE) playClick();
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
        return CoolantTooltip.syncedFluid(menu.getData(ModelTrainerMenu.DATA_COOLANT_FLUID_ID),
                menu.getData(ModelTrainerMenu.DATA_COOLANT), menu.getMachine().getCoolantFluid());
    }

    private List<Component> customTooltip(int mouseX, int mouseY) {
        if (menu.learningPage() || menu.getPage() == ModelTrainerMenu.PAGE_MAIN) {
            var lines = LearningPanel.tooltip(menu, mouseX-leftPos, mouseY-topPos);
            if (menu.learningPage() || !lines.isEmpty()) return lines;
        }
        int left = leftPos;
        int top = topPos;
        if (menu.getPage() == ModelTrainerMenu.PAGE_MAIN) {
            if (inside(mouseX, mouseY, left + MachineGauges.ENERGY_X, top + MachineGauges.Y,
                    MachineGauges.ENERGY_WIDTH, MachineGauges.HEIGHT)) {
                return List.of(
                        Component.translatable("gui.appraisal.energy",
                                menu.getData(ModelTrainerMenu.DATA_ENERGY),
                                menu.getData(ModelTrainerMenu.DATA_ENERGY_MAX)),
                        Component.translatable("gui.appraisal.energy.transfer",
                                menu.getData(ModelTrainerMenu.DATA_TRANSFER)),
                        Component.translatable("gui.appraisal.energy.expected",
                                menu.getData(ModelTrainerMenu.DATA_ENERGY_EXPECTED)),
                        Component.translatable("gui.appraisal.energy.current",
                                menu.getData(ModelTrainerMenu.DATA_ENERGY_CURRENT)));
            }
            if (inside(mouseX, mouseY, left + MachineGauges.COOLANT_X, top + MachineGauges.Y,
                    MachineGauges.COOLANT_WIDTH, MachineGauges.HEIGHT)) {
                return CoolantTooltip.lines(
                        menu.getData(ModelTrainerMenu.DATA_COOLANT),
                        menu.getData(ModelTrainerMenu.DATA_COOLANT_MAX),
                        coolant(),
                        menu.getData(ModelTrainerMenu.DATA_COOLANT_EFFICIENCY),
                        menu.getData(ModelTrainerMenu.DATA_COOLANT_EXPECTED),
                        menu.getData(ModelTrainerMenu.DATA_COOLANT_CURRENT),
                        menu.getData(ModelTrainerMenu.DATA_COOLANT_INTERVAL));
            }
            if (inside(mouseX, mouseY, left + PROGRESS_X, top + PROGRESS_Y,
                    PROGRESS_WIDTH, PROGRESS_HEIGHT)) {
                int progress = menu.getData(ModelTrainerMenu.DATA_PROGRESS);
                int total = Math.max(1, menu.getData(ModelTrainerMenu.DATA_PROGRESS_TOTAL));
                return List.of(
                        Component.translatable("gui.appraisal.progress",
                                (progress * 100 / total) + "%"),
                        Component.translatable("gui.appraisal.progress.expected_time",
                                menu.getData(ModelTrainerMenu.DATA_EXPECTED_DURATION)),
                        Component.translatable("gui.appraisal.progress.current_time", progress));
            }
            if (menu.getMachine().getInventory()
                    .getStackInSlot(ModelTrainerBlockEntity.SLOT_BLOCK_CARD).isEmpty()
                    && inside(mouseX, mouseY, left + 62, top + 30, 18, 18)) {
                return List.of(Component.translatable(
                        "gui.appraisal.model_trainer.slot.block_card"));
            }
            if (menu.getMachine().getInventory()
                    .getStackInSlot(ModelTrainerBlockEntity.SLOT_MODEL_PLUGIN).isEmpty()
                    && inside(mouseX, mouseY, left + 80, top + 30, 18, 18)) {
                return List.of(Component.translatable(
                        "gui.appraisal.model_trainer.slot.model_plugin"));
            }
            if (menu.getMachine().getInventory()
                    .getStackInSlot(ModelTrainerBlockEntity.SLOT_EXP_CARD).isEmpty()
                    && inside(mouseX, mouseY, left + 98, top + 30, 18, 18)) {
                return List.of(Component.translatable(
                        "gui.appraisal.model_trainer.slot.exp_card"));
            }
            if (menu.getMachine().getInventory()
                    .getStackInSlot(ModelTrainerBlockEntity.SLOT_TARGET).isEmpty()
                    && inside(mouseX, mouseY, left + 131, top + 30, 18, 18)) {
                return List.of(Component.translatable(
                        "gui.appraisal.model_trainer.slot.target"));
            }
            if (inside(mouseX, mouseY, left + START_X, top + START_Y,
                    START_WIDTH, START_HEIGHT)) {
                boolean training = menu.getData(ModelTrainerMenu.DATA_TRAINING) != 0;
                return List.of(Component.translatable(training
                        ? "gui.appraisal.model_trainer.stop"
                        : "gui.appraisal.model_trainer.start"));
            }
            if (inside(mouseX, mouseY, left + PLUGIN_X, top + PLUGIN_Y, 9, 9)) {
                return List.of(Component.translatable("gui.appraisal.plugin"));
            }
        } else if (inside(mouseX, mouseY, left + PLUGIN_X, top + PLUGIN_Y, 9, 9)) {
            return List.of(Component.translatable("gui.appraisal.back"));
        }
        return List.of();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics, mouseX, mouseY, partialTick);
        super.render(graphics, mouseX, mouseY, partialTick);
        if (menu.getPage() == ModelTrainerMenu.PAGE_MAIN) {
            LearningPanel.icon(graphics, leftPos, topPos, mouseX, mouseY);
        } else if (menu.getPage() == ModelTrainerMenu.PAGE_PLUGIN) {
            PluginSlotBadges.render(graphics, font, menu::getPluginStack, leftPos, topPos);
        }
        if (menu.getPage() == ModelTrainerMenu.PAGE_PLUGIN || menu.sharingPage()) sharing.draw(graphics, font, menu, pluginPanel, leftPos, topPos, mouseX, mouseY);
        renderTooltip(graphics, mouseX, mouseY);
    }
}
