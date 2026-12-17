package com.ruivo.appraisal.compat.jei;

import com.ruivo.appraisal.appraisal.AppraisalEngine;
import com.ruivo.appraisal.plugin.MachinePluginStats;
import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.tool.PluginConfigurableTool;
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
import java.util.Set;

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
                new CoolantJeiCategory(registration.getJeiHelpers().getGuiHelper()),
                new InfiniteBlacklistCategory(registration.getJeiHelpers().getGuiHelper()),
                new NeutronGuideRecipeCategory(registration.getJeiHelpers().getGuiHelper()),
                new DecayGenerationRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(PluginJeiCategory.TYPE, pluginPages());
        registration.addRecipes(InfiniteBlacklistCategory.TYPE, blacklistPages());
        registration.addItemStackInfo(new ItemStack(ModItems.INFINITE_PLUGIN.get()),
                Component.translatable("jei.appraisal.infinite.guide"));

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
        registration.addRecipeCatalyst(ModItems.PLUGIN_BOX.get(), PluginJeiCategory.TYPE);
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof PluginConfigurableTool) registration.addRecipeCatalyst(item, PluginJeiCategory.TYPE);
        }
        registration.addRecipeCatalyst(ModItems.INFINITE_PLUGIN.get(), InfiniteBlacklistCategory.TYPE);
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
        pages.add(machinePage(ModItems.APPRAISAL_MACHINE.get(), MachinePluginStats.APPRAISAL_MACHINE));
        pages.add(machinePage(ModItems.MODEL_TRAINER.get(), MachinePluginStats.MODEL_TRAINER));
        pages.add(machinePage(ModItems.DECAY_GENERATOR.get(), MachinePluginStats.DECAY_GENERATOR));
        pages.add(machinePage(ModItems.LAVA_GENERATOR.get(), MachinePluginStats.LAVA_GENERATOR));
        pages.add(machinePage(ModItems.PLUGIN_BOX.get(), MachinePluginStats.PLUGIN_BOX));
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof PluginConfigurableTool tool) {
                pages.add(machinePage(item, tool.supportedPluginStats()));
            }
        }
        return pages;
    }

    private static List<InfiniteBlacklistCategory.Page> blacklistPages() {
        List<InfiniteBlacklistCategory.Page> pages = new ArrayList<>();
        // 只索引标签中被禁用的物品，不把全物品注册表展开成鉴定配方。
        List<ItemStack> blocked = new ArrayList<>();
        for (Holder<Item> item : BuiltInRegistries.ITEM.getTagOrEmpty(ModTags.Items.INFINITE_BLACKLIST)) {
            blocked.add(new ItemStack(item.value()));
        }
        int size = InfiniteBlacklistCategory.PAGE_SIZE;
        for (int start = 0; start < Math.max(1, blocked.size()); start += size) {
            pages.add(new InfiniteBlacklistCategory.Page(blocked.subList(start, Math.min(start + size, blocked.size()))));
        }
        return pages;
    }

    private static PluginJeiRecipe machinePage(Item item, Set<PluginStat> accepted) {
        List<Component> left = new ArrayList<>();
        List<Component> right = new ArrayList<>();
        // 与 PluginStatPanel 共用参数分组和组内顺序。
        for (PluginStat stat : PluginStat.values()) {
            if (!accepted.contains(stat)) continue;
            List<Component> column = stat.group() == PluginStat.Group.LEFT ? left : right;
            column.add(switch (stat) {
                case VOID -> Component.translatable(item == ModItems.MODEL_TRAINER.get()
                        ? "jei.appraisal.plugin.suppression" : stat.labelKey());
                case EXPERIENCE_LEARNING -> Component.translatable(stat.tooltipKey());
                case INFINITE_POSSIBILITY -> Component.translatable(stat.labelKey());
                default -> Component.translatable(stat.tooltipKey(), "");
            });
        }
        return new PluginJeiRecipe(List.of(), new ItemStack(item), left, right);
    }
}
