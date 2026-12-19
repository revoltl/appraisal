package com.ruivo.appraisal.compat.jei;

import com.ruivo.appraisal.recipe.CoolantRecipe;
import com.ruivo.appraisal.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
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

import java.util.Locale;

/**
 * 冷却液列表的 JEI 页面。左侧是流体，右侧显示冷却效率与对应的实际消耗比例。
 */
public final class CoolantJeiCategory implements IRecipeCategory<CoolantRecipe> {

    public static final RecipeType<CoolantRecipe> TYPE = new RecipeType<>(
            new ResourceLocation("appraisal", "03_coolant"), CoolantRecipe.class);

    private static final int WIDTH = 140;
    private static final int HEIGHT = 40;
    private static final int SLOT_X = 6;
    private static final int SLOT_Y = 11;

    private final IDrawable background;
    private final IDrawable icon;
    private final JeiSlotBackground slotBackground;

    public CoolantJeiCategory(IGuiHelper guiHelper) {
        this.slotBackground = new JeiSlotBackground(guiHelper);
        this.background = guiHelper.createBlankDrawable(WIDTH, HEIGHT);
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModItems.COOLANT_PLUGIN.get()));
    }

    @Override
    public RecipeType<CoolantRecipe> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("jei.appraisal.coolant.category");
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
    public void setRecipe(IRecipeLayoutBuilder builder, CoolantRecipe recipe, IFocusGroup focuses) {
        builder.addInputSlot(SLOT_X, SLOT_Y).addFluidStack(recipe.fluid().representativeFluid(), 1000L);
    }

    @Override
    public void draw(CoolantRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics graphics,
                     double mouseX, double mouseY) {
        slotBackground.draw(graphics, SLOT_X, SLOT_Y);
        Font font = Minecraft.getInstance().font;
        double efficiency = recipe.efficiency();
        String efficiencyText = String.format(Locale.ROOT, "%.0f%%", efficiency * 100.0D);
        String rateText = String.format(Locale.ROOT, "%.2f%%", 100.0D / efficiency);
        graphics.drawString(font, Component.translatable("jei.appraisal.coolant.efficiency",
                efficiencyText, rateText), 36, 15, 0x404040, false);
    }
}
