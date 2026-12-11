package com.ruivo.appraisal.compat.jei;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 插件页的展示数据。第一个记录铺开所有插件，后续记录每台机器一页，列出它能读取的参数。
 */
public record PluginJeiRecipe(List<ItemStack> plugins, ItemStack machine, List<Component> stats) {

    public PluginJeiRecipe(List<ItemStack> plugins) {
        this(plugins, ItemStack.EMPTY, List.of());
    }

    public boolean machinePage() {
        return !machine.isEmpty();
    }
}
