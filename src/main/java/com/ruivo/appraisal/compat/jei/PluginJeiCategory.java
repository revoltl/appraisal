package com.ruivo.appraisal.compat.jei;

import com.ruivo.appraisal.client.PluginBadgeRenderer;
import com.ruivo.appraisal.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

import java.util.List;

/** 插件图鉴、机器支持的参数和工具参数。 */
public final class PluginJeiCategory implements IRecipeCategory<PluginJeiRecipe> {

    public static final RecipeType<PluginJeiRecipe> TYPE = new RecipeType<>(
            new ResourceLocation("appraisal", "02_plugin"), PluginJeiRecipe.class);

    private static final int WIDTH = 180;
    private static final int HEIGHT = 120;
    private static final int SLOT = 18;
    private static final int COLUMNS = 9;
    private static final int START_X = 9;
    private static final int START_Y = 8;
    private static final int MACHINE_SLOT_X = 5;
    private static final int MACHINE_SLOT_Y = 4;
    private static final int PANEL_TOP = 24;
    private static final int MARGIN = 4;
    private static final int GAP = 4;
    private static final int PAD = 4;
    private static final int ROW_HEIGHT = 9;

    private final IDrawable background;
    private final IDrawable icon;
    private final JeiSlotBackground slotBackground;

    public PluginJeiCategory(IGuiHelper guiHelper) {
        this.slotBackground = new JeiSlotBackground(guiHelper);
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.BLANK_PLUGIN.get()));
    }

    @Override
    public RecipeType<PluginJeiRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.appraisal.plugin.category");
    }

    @Override
    public IDrawable getBackground() {
        return background;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void draw(PluginJeiRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics,
                     double mouseX, double mouseY) {
        Font font = Minecraft.getInstance().font;
        if (recipe.machinePage()) {
            slotBackground.draw(graphics, MACHINE_SLOT_X, MACHINE_SLOT_Y);
            var name = recipe.machine().getHoverName();
            if (recipe.machine().getItem() instanceof com.ruivo.appraisal.plugin.tool.PluginConfigurableTool) {
                var type = Component.translatable("jei.appraisal.configurable_tool");
                graphics.drawString(font, font.substrByWidth(name, WIDTH - 30).getString(), 27, 3, 0x343434, false);
                graphics.drawString(font, type, 27, 13, 0x505050, false);
            } else {
                graphics.drawString(font, name, 27, 8, 0x343434, false);
            }
            StatLayout layout = new StatLayout(recipe);
            float scale = layout.scale(font);
            for (int column = 0; column < layout.columns(); column++) {
                int x = layout.left(column);
                int end = x + layout.width();
                int bottom = PANEL_TOP + layout.rows() * ROW_HEIGHT + 4;
                graphics.fill(x, PANEL_TOP, end, bottom, 0xFF444444);
                graphics.fill(x + 1, PANEL_TOP + 1, end, bottom, 0xFFFFFFFF);
                graphics.fill(x + 1, PANEL_TOP + 1, end - 1, bottom - 1, 0xFF101115);
                List<Component> labels = layout.labels(column);
                for (int row = 0; row < labels.size(); row++) {
                    int y = PANEL_TOP + 2 + row * ROW_HEIGHT;
                    if (layout.hovered(column, row, mouseX, mouseY)) {
                        graphics.fill(x + 1, y, end - 1, y + ROW_HEIGHT, 0xFF283F4A);
                    }
                    drawLabel(graphics, font, labels.get(row).getString().strip(), x + PAD, y, layout.textWidth(), scale);
                }
            }
            return;
        }
        for (int index = 0; index < recipe.plugins().size(); index++) {
            int x = START_X + (index % COLUMNS) * SLOT;
            int y = START_Y + (index / COLUMNS) * SLOT;
            slotBackground.draw(graphics, x, y);
            PluginBadgeRenderer.render(graphics, font, recipe.plugins().get(index), x, y);
        }
    }

    private record StatLayout(PluginJeiRecipe recipe) {
        int columns() { return recipe.right().isEmpty() ? 1 : 2; }
        int rows() { return Math.max(recipe.left().size(), recipe.right().size()); }
        List<Component> labels(int column) { return column == 0 ? recipe.left() : recipe.right(); }
        int width() { return (WIDTH - 2 * MARGIN - (columns() - 1) * GAP) / columns(); }
        int textWidth() { return width() - 2 * PAD; }
        int left(int column) { return MARGIN + column * (width() + GAP); }

        float scale(Font font) {
            for (int column = 0; column < columns(); column++) {
                for (Component label : labels(column)) {
                    if (font.width(label.getString().strip()) > textWidth()) return 0.75F;
                }
            }
            return 1F;
        }

        boolean hovered(int column, int row, double x, double y) {
            int top = PANEL_TOP + 2 + row * ROW_HEIGHT;
            return x >= left(column) && x < left(column) + width() && y >= top && y < top + ROW_HEIGHT;
        }
    }

    private static void drawLabel(GuiGraphics graphics, Font font, String text, int x, int y, int width, float scale) {
        int overflow = font.width(text) - (int) (width / scale);
        int shift = 0;
        if (overflow > 0) {
            // JEI 使用局部坐标，GUI 的裁剪框使用屏幕坐标。
            var pose = graphics.pose().last().pose();
            Vector3f min = pose.transformPosition(x, y, 0, new Vector3f());
            Vector3f max = pose.transformPosition(x + width, y + ROW_HEIGHT, 0, new Vector3f());
            graphics.enableScissor(Math.round(min.x), Math.round(min.y), Math.round(max.x), Math.round(max.y));
            // 两端各停 1.5 秒，所有超宽标签同步往返。
            long phase = Util.getMillis() % 8000L;
            double t = net.minecraft.util.Mth.clamp((Math.min(phase, 8000L - phase) - 750) / 2500.0, 0.0, 1.0);
            shift = (int) Math.round(overflow * t * t * (3 - 2 * t));
        }
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(x, y + (ROW_HEIGHT - 8 * scale) / 2, 0);
            graphics.pose().scale(scale, scale, 1);
            graphics.drawString(font, text, -shift, 0, 0xFFE8ECF0, false);
        } finally {
            graphics.pose().popPose();
            if (overflow > 0) graphics.disableScissor();
        }
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, PluginJeiRecipe recipe, IRecipeSlotsView slots,
                           double mouseX, double mouseY) {
        if (!recipe.machinePage()) return;
        StatLayout layout = new StatLayout(recipe);
        Font font = Minecraft.getInstance().font;
        for (int column = 0; column < layout.columns(); column++) {
            List<Component> labels = layout.labels(column);
            for (int row = 0; row < labels.size(); row++) {
                if (!layout.hovered(column, row, mouseX, mouseY)) continue;
                String label = labels.get(row).getString().strip();
                if (font.width(label) * layout.scale(font) > layout.textWidth()) {
                    tooltip.add(Component.literal(label));
                }
                return;
            }
        }
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, PluginJeiRecipe recipe, IFocusGroup focuses) {
        if (recipe.machinePage()) {
            builder.addInputSlot(MACHINE_SLOT_X, MACHINE_SLOT_Y)
                    .addItemStack(recipe.machine());
            return;
        }
        for (int index = 0; index < recipe.plugins().size(); index++) {
            int x = START_X + (index % COLUMNS) * SLOT;
            int y = START_Y + (index / COLUMNS) * SLOT;
            // 插件可用 U 查询。
            ItemStack stack = recipe.plugins().get(index).copy();
            stack.setCount(stack.getMaxStackSize());
            builder.addInputSlot(x, y).addItemStack(stack);
        }
    }
}
