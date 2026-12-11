package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.plugin.PluginAggregator;
import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.PluginStats;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * 发电机的通用库存：中心槽加四角插件槽。
 * 插件槽变化时清空参数缓存，中心槽上限由机器自行提供。
 */
public class GeneratorPluginInventory extends ItemStackHandler {

    public static final int SLOT_CENTER = 0;
    public static final int PLUGIN_START = 1;
    public static final int PLUGIN_COUNT = 4;
    public static final int SLOT_COUNT = PLUGIN_START + PLUGIN_COUNT;

    private final IntSupplier centerLimit;
    private final IntConsumer changed;
    private PluginStats cachedStats;

    public GeneratorPluginInventory(IntSupplier centerLimit, IntConsumer changed) {
        super(SLOT_COUNT);
        this.centerLimit = centerLimit;
        this.changed = changed;
    }

    @Override
    public int getSlotLimit(int slot) {
        return slot == SLOT_CENTER ? centerLimit.getAsInt() : 64;
    }

    @Override
    protected void onContentsChanged(int slot) {
        if (slot >= PLUGIN_START) {
            cachedStats = null;
        }
        changed.accept(slot);
    }

    public PluginStats pluginStats() {
        if (cachedStats == null) {
            List<ItemStack> stacks = new ArrayList<>(PLUGIN_COUNT);
            for (int index = PLUGIN_START; index < SLOT_COUNT; index++) {
                stacks.add(getStackInSlot(index));
            }
            cachedStats = PluginAggregator.aggregate(stacks);
        }
        return cachedStats;
    }

    public int countPlugin(PluginItem plugin) {
        int count = 0;
        for (int index = PLUGIN_START; index < SLOT_COUNT; index++) {
            ItemStack stack = getStackInSlot(index);
            if (stack.getItem() == plugin) {
                count += stack.getCount();
            }
        }
        return count;
    }

    public void invalidateStats() {
        cachedStats = null;
    }

    /**
     * 直接压低某个槽位的堆叠数量，不触发方块实体同步。
     * 用于修复旧存档中超过 ItemStack 序列化上限的中心槽。
     */
    public void clampSlot(int slot, int max) {
        if (slot < 0 || slot >= getSlots()) {
            return;
        }
        ItemStack stack = super.getStackInSlot(slot);
        if (stack.getCount() > max) {
            ItemStack copy = stack.copy();
            copy.setCount(max);
            stacks.set(slot, copy);
        }
    }
}
