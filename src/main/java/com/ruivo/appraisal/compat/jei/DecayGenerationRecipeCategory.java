package com.ruivo.appraisal.compat.jei;

import com.ruivo.appraisal.recipe.DecayGenerationRecipe;
import com.ruivo.appraisal.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableAnimated;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 衰变发电配方的 JEI 页面。左侧输入物，右侧衰变产物，下方显示时长和固定产能。
 */
public final class DecayGenerationRecipeCategory implements IRecipeCategory<DecayGenerationRecipe> {

    public static final RecipeType<DecayGenerationRecipe> TYPE = new RecipeType<>(
            new ResourceLocation("appraisal", "06_decay_generation"),
            DecayGenerationRecipe.class);

    private static final int WIDTH = 160;
    private static final int HEIGHT = 40;
    private static final int INPUT_X = 23;
    private static final int INPUT_Y = 6;
    private static final int OUTPUT_X = 111;
    private static final int OUTPUT_Y = 6;
    private static final int ARROW_X = 68;
    private static final int ARROW_Y = 6;

    private final IDrawable background;
    private final IDrawable icon;
    private final JeiSlotBackground slotBackground;
    private final IDrawableAnimated arrow;

    public DecayGenerationRecipeCategory(IGuiHelper guiHelper) {
        this.slotBackground = new JeiSlotBackground(guiHelper);
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(
                new ItemStack(ModItems.URANIUM_TITANIUM_THALLIUM.get()));
        this.arrow = guiHelper.createAnimatedRecipeArrow(40);
    }

    @Override
    public RecipeType<DecayGenerationRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.appraisal.decay_generation");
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
    public void setRecipe(IRecipeLayoutBuilder builder, DecayGenerationRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(INPUT_X, INPUT_Y).addItemStacks(List.of(recipe.input().getItems()));
        builder.addOutputSlot(OUTPUT_X, OUTPUT_Y).addItemStack(recipe.output());
    }

    @Override
    public void draw(DecayGenerationRecipe recipe, IRecipeSlotsView slotsView, GuiGraphics graphics,
                     double mouseX, double mouseY) {
        slotBackground.draw(graphics, INPUT_X, INPUT_Y);
        slotBackground.draw(graphics, OUTPUT_X, OUTPUT_Y);
        arrow.draw(graphics, ARROW_X, ARROW_Y);
        Font font = Minecraft.getInstance().font;
        graphics.drawString(font,
                Component.translatable("jei.appraisal.decay_generation.time", recipe.time()),
                5, 28, 0x404040, false);
    }
}
