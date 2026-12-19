package com.ruivo.appraisal.compat.jei;

import com.ruivo.appraisal.registry.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

final class InfiniteBlacklistCategory implements IRecipeCategory<InfiniteBlacklistCategory.Page> {
    record Page(List<ItemStack> items) {}
    static final RecipeType<Page> TYPE = new RecipeType<>(
            new ResourceLocation("appraisal", "04_infinite_blacklist"), Page.class);
    private static final int COLUMNS = 9;
    static final int PAGE_SIZE = COLUMNS * 3;
    private final IDrawable icon;
    private final JeiSlotBackground slotBackground;

    InfiniteBlacklistCategory(IGuiHelper helper) {
        this.slotBackground = new JeiSlotBackground(helper);
        icon = helper.createDrawableItemStack(new ItemStack(ModItems.INFINITE_PLUGIN.get()));
    }

    @Override public RecipeType<Page> getRecipeType() { return TYPE; }
    @Override public Component getTitle() { return Component.translatable("jei.appraisal.infinite.blacklist"); }
    @Override public int getWidth() { return 180; }
    @Override public int getHeight() { return 68; }
    @Override public IDrawable getIcon() { return icon; }

    private static int x(int index) { return 10 + 18 * (index % COLUMNS); }
    private static int y(int index) { return 8 + 18 * (index / COLUMNS); }

    @Override public void setRecipe(IRecipeLayoutBuilder builder, Page page, IFocusGroup focuses) {
        for (int i = 0; i < page.items().size(); i++) {
            builder.addInputSlot(x(i), y(i)).addItemStack(page.items().get(i));
        }
    }

    @Override public void draw(Page page, IRecipeSlotsView slots, GuiGraphics graphics, double mouseX, double mouseY) {
        if (page.items().isEmpty()) {
            var font = Minecraft.getInstance().font;
            var empty = Component.translatable("jei.appraisal.infinite.empty");
            graphics.drawString(font, empty, (180 - font.width(empty)) / 2, 30, 0x505050, false);
        }
        for (int i = 0; i < page.items().size(); i++) slotBackground.draw(graphics, x(i), y(i));
    }
}
