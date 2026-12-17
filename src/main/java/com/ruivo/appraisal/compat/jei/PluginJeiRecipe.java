package com.ruivo.appraisal.compat.jei;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 插件、机器参数与工具参数共用的 JEI 页面数据。
 */
public record PluginJeiRecipe(List<ItemStack> plugins, ItemStack machine,
                              List<Component> left, List<Component> right) {

    public PluginJeiRecipe(List<ItemStack> plugins) {
        this(plugins, ItemStack.EMPTY, List.of(), List.of());
    }

    public boolean machinePage() {
        return !machine.isEmpty();
    }
}
