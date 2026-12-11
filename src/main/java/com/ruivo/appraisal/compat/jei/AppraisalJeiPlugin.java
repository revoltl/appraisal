package com.ruivo.appraisal.compat.jei;

import com.ruivo.appraisal.appraisal.AppraisalEngine;
import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.PluginStat;
import com.ruivo.appraisal.recipe.AppraisalRecipe;
import com.ruivo.appraisal.recipe.CoolantRecipe;
import com.ruivo.appraisal.recipe.DecayGenerationRecipe;
import com.ruivo.appraisal.recipe.NeutronGuideRecipe;
import com.ruivo.appraisal.registry.ModItems;
import com.ruivo.appraisal.registry.ModRecipes;
import com.ruivo.appraisal.registry.ModTags;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@JeiPlugin
public class AppraisalJeiPlugin implements IModPlugin {

    @Override
    public ResourceLocation getPluginUid() {
        return ResourceLocation.fromNamespaceAndPath("appraisal", "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new AppraisalRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
                new PluginJeiCategory(registration.getJeiHelpers().getGuiHelper()),
                new NeutronGuideRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
                new DecayGenerationRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
                new CoolantJeiCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(PluginJeiCategory.TYPE, pluginPages());

        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        List<AppraisalRecipe> recipes = level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.APPRAISAL_TYPE.get())
                .stream()
                .sorted(Comparator
                        .comparingInt((RecipeHolder<AppraisalRecipe> holder) -> holder.value().minLevel())
                        .thenComparing(holder -> holder.id().toString()))
                .map(holder -> AppraisalEngine.augment(holder.value()))
                .toList();
        registration.addRecipes(AppraisalRecipeCategory.TYPE, recipes);

        List<NeutronGuideRecipe> neutronRecipes = level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.NEUTRON_GUIDE_TYPE.get())
                .stream()
                .map(RecipeHolder::value)
                .toList();
        registration.addRecipes(NeutronGuideRecipeCategory.TYPE, neutronRecipes);

        List<DecayGenerationRecipe> decayRecipes = level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.DECAY_GENERATION_TYPE.get())
                .stream()
                .map(RecipeHolder::value)
                .toList();
        registration.addRecipes(DecayGenerationRecipeCategory.TYPE, decayRecipes);

        List<CoolantRecipe> coolantRecipes = level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.COOLANT_TYPE.get())
                .stream()
                .map(RecipeHolder::value)
                .toList();
        registration.addRecipes(CoolantJeiCategory.TYPE, coolantRecipes);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(ModTags.Items.APPRAISAL_TOOLS)) {
            registration.addRecipeCatalyst(holder.value(), AppraisalRecipeCategory.TYPE);
        }
        registration.addRecipeCatalyst(ModItems.APPRAISAL_MACHINE.get(), AppraisalRecipeCategory.TYPE);

        registration.addRecipeCatalyst(ModItems.APPRAISAL_MACHINE.get(), PluginJeiCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.MODEL_TRAINER.get(), PluginJeiCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.DECAY_GENERATOR.get(), PluginJeiCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.LAVA_GENERATOR.get(), PluginJeiCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.NEUTRON_GUIDE_TOWER.get(), NeutronGuideRecipeCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.DECAY_GENERATOR.get(), DecayGenerationRecipeCategory.TYPE);

        registration.addRecipeCatalyst(ModItems.APPRAISAL_MACHINE.get(), CoolantJeiCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.MODEL_TRAINER.get(), CoolantJeiCategory.TYPE);
        registration.addRecipeCatalyst(ModItems.LAVA_GENERATOR.get(), CoolantJeiCategory.TYPE);
        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(ModTags.Items.PLUGINS)) {
            if (holder.value() instanceof PluginItem plugin
                    && plugin.spec().get(PluginStat.COOLANT_CONSUMPTION) != 0.0D) {
                registration.addRecipeCatalyst(holder.value(), CoolantJeiCategory.TYPE);
            }
        }
    }

    private static PluginJeiRecipe pluginRecipe() {
        List<ItemStack> plugins = new ArrayList<>();
        for (Holder<Item> holder : BuiltInRegistries.ITEM.getTagOrEmpty(ModTags.Items.PLUGINS)) {
            plugins.add(new ItemStack(holder.value()));
        }
        return new PluginJeiRecipe(plugins);
    }

    private static List<PluginJeiRecipe> pluginPages() {
        List<PluginJeiRecipe> pages = new ArrayList<>();
        pages.add(pluginRecipe());
        pages.add(machinePage(ModItems.APPRAISAL_MACHINE.get(),
                PluginStat.APPRAISAL_LEVEL, PluginStat.APPRAISAL_SPEED, PluginStat.PRODUCT_CHANCE,
                PluginStat.BLOCK_CONSUMPTION, PluginStat.ENERGY_CONSUMPTION,
                PluginStat.COOLANT_CONSUMPTION, PluginStat.STACK_SIZE, PluginStat.VOID,
                PluginStat.CAPACITY, PluginStat.TRANSFER, PluginStat.SOLAR_GENERATION));
        pages.add(machinePage(ModItems.MODEL_TRAINER.get(),
                PluginStat.APPRAISAL_LEVEL, PluginStat.APPRAISAL_SPEED, PluginStat.PRODUCT_CHANCE,
                PluginStat.BLOCK_CONSUMPTION, PluginStat.ENERGY_CONSUMPTION,
                PluginStat.COOLANT_CONSUMPTION, PluginStat.VOID,
                PluginStat.CAPACITY, PluginStat.TRANSFER, PluginStat.SOLAR_GENERATION));
        pages.add(machinePage(ModItems.DECAY_GENERATOR.get(),
                PluginStat.CAPACITY, PluginStat.TRANSFER,
                PluginStat.GENERATOR_EFFICIENCY, PluginStat.SOLAR_GENERATION));
        pages.add(machinePage(ModItems.LAVA_GENERATOR.get(),
                PluginStat.CAPACITY, PluginStat.TRANSFER,
                PluginStat.GENERATOR_EFFICIENCY, PluginStat.SOLAR_GENERATION,
                PluginStat.COOLANT_CONSUMPTION, PluginStat.STACK_SIZE, PluginStat.VOID));
        return pages;
    }

    private static final List<PluginStat> STAT_LAYOUT = List.of(
            PluginStat.APPRAISAL_LEVEL,
            PluginStat.APPRAISAL_SPEED,
            PluginStat.PRODUCT_CHANCE,
            PluginStat.BLOCK_CONSUMPTION,
            PluginStat.COOLANT_CONSUMPTION,
            PluginStat.ENERGY_CONSUMPTION,
            PluginStat.CAPACITY,
            PluginStat.TRANSFER,
            PluginStat.GENERATOR_EFFICIENCY,
            PluginStat.SOLAR_GENERATION,
            PluginStat.STACK_SIZE,
            PluginStat.VOID);

    private static PluginJeiRecipe machinePage(Item item, PluginStat... supported) {
        List<Component> labels = new ArrayList<>(STAT_LAYOUT.size());
        for (PluginStat stat : STAT_LAYOUT) {
            boolean accepted = false;
            for (PluginStat candidate : supported) {
                if (candidate == stat) {
                    accepted = true;
                    break;
                }
            }
            labels.add(accepted
                    ? (stat == PluginStat.VOID
                            ? Component.translatable("gui.appraisal.plugin.stat.void.combined")
                            : Component.translatable(stat.tooltipKey(), ""))
                    : Component.empty());
        }
        return new PluginJeiRecipe(List.of(), new ItemStack(item), labels);
    }
}
