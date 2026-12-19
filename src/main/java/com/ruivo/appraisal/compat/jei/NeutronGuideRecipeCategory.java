package com.ruivo.appraisal.compat.jei;

import com.ruivo.appraisal.recipe.NeutronGuideRecipe;
import com.ruivo.appraisal.recipe.WeightedResult;
import com.ruivo.appraisal.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Locale;

/**
 * 中子引导配方的 JEI 页面。左侧输入，右侧按权重列出产物，产物槽的 tooltip 显示百分比。
 */
public final class NeutronGuideRecipeCategory implements IRecipeCategory<NeutronGuideRecipe> {

    public static final RecipeType<NeutronGuideRecipe> TYPE = new RecipeType<>(
            new ResourceLocation("appraisal", "05_neutron_guide"),
            NeutronGuideRecipe.class);

    private static final int WIDTH = 160;
    private static final int HEIGHT = 42;
    private static final int INPUT_X = 23;
    private static final int INPUT_Y = 6;
    private static final int OUTPUT_X = 93;
    private static final int OUTPUT_Y = 6;
    private static final int SLOT = 18;
    private static final int ARROW_X = 68;
    private static final int ARROW_Y = 6;

    private final IDrawable background;
    private final IDrawable icon;
    private final JeiSlotBackground slotBackground;
    private final IDrawableAnimated arrow;

    public NeutronGuideRecipeCategory(IGuiHelper guiHelper) {
        this.slotBackground = new JeiSlotBackground(guiHelper);
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(
                new ItemStack(ModItems.PLUTONIUM_TITANIUM_THALLIUM.get()));
        this.arrow = guiHelper.createAnimatedRecipeArrow(40);
    }

    @Override
    public RecipeType<NeutronGuideRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.appraisal.neutron_guide");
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
    public void setRecipe(IRecipeLayoutBuilder builder, NeutronGuideRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(INPUT_X, INPUT_Y).addItemStacks(List.of(recipe.input().getItems()));

        int total = recipe.results().stream().mapToInt(WeightedResult::weight).sum();
        for (int index = 0; index < recipe.results().size(); index++) {
            WeightedResult result = recipe.results().get(index);
            int x = OUTPUT_X + index * SLOT;
            int y = OUTPUT_Y;
            builder.addOutputSlot(x, y)
                    .addItemStack(result.stack())
                    .addRichTooltipCallback((slotView, tooltip) -> {
                        double chance = total > 0 ? (double) result.weight() / total * 100.0D : 0.0D;
                        tooltip.add(Component.translatable("jei.appraisal.neutron_guide.chance",
                                        String.format(Locale.ROOT, "%.0f", chance))
                                .withStyle(ChatFormatting.GOLD));
                    });
        }
    }

    @Override
    public void draw(NeutronGuideRecipe recipe, IRecipeSlotsView slotsView, GuiGraphics graphics,
                     double mouseX, double mouseY) {
        slotBackground.draw(graphics, INPUT_X, INPUT_Y);
        for (int index = 0; index < recipe.results().size(); index++) {
            slotBackground.draw(graphics, OUTPUT_X + index * SLOT, OUTPUT_Y);
        }
        arrow.draw(graphics, ARROW_X, ARROW_Y);
        Font font = Minecraft.getInstance().font;
        graphics.drawString(font,
                Component.translatable("jei.appraisal.neutron_guide.time", recipe.time()),
                5, 28, 0x404040, false);
    }
}
