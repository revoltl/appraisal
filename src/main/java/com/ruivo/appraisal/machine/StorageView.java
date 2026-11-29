package com.ruivo.appraisal.machine;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 产物存储的公共只读视图。容器和物品处理器共用同一套索引与数量读取。
 */
public final class StorageView {

    private final AppraisalMachineBlockEntity machine;

    public StorageView(AppraisalMachineBlockEntity machine) {
        this.machine = machine;
    }

    public Item itemAt(int index) {
        List<Item> keys = machine.getStorageKeys();
        if (index < 0 || index >= keys.size()) {
            return null;
        }
        return keys.get(index);
    }

    public int countAt(int index) {
        Item item = itemAt(index);
        if (item == null) {
            return 0;
        }
        return machine.getStorage().getOrDefault(item, 0);
    }

    public ItemStack stackAt(int index) {
        Item item = itemAt(index);
        if (item == null) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = new ItemStack(item);
        stack.setCount(machine.getStorage().getOrDefault(item, 0));
        return stack;
    }
}
