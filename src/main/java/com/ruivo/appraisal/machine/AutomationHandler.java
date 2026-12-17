package com.ruivo.appraisal.machine;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

import java.util.List;

/**
 * 面向物流的自动化视图。
 *
 * <p>前 1–4 格为已解锁的输入槽，只能插入不能抽取。其余槽位是产物存储，只能抽取不能插入。
 * 插件槽不暴露，外部物流看不到也碰不到。</p>
 */
public class AutomationHandler implements IItemHandler {

    private final AppraisalMachineBlockEntity machine;

    public AutomationHandler(AppraisalMachineBlockEntity machine) {
        this.machine = machine;
    }

    @Override
    public int getSlots() {
        return machine.threadCount() + machine.getStorageKeys().size();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        if (slot >= 0 && slot < machine.threadCount()) {
            return machine.getInventory().getStackInSlot(AppraisalMachineBlockEntity.inputSlot(slot));
        }
        List<Item> keys = machine.getStorageKeys();
        int index = slot - machine.threadCount();
        if (index < 0 || index >= keys.size()) {
            return ItemStack.EMPTY;
        }
        Item item = keys.get(index);
        return new ItemStack(item, machine.storedCount(item));
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (slot < 0 || slot >= machine.threadCount()) {
            return stack;
        }
        return machine.getInventory().insertItem(AppraisalMachineBlockEntity.inputSlot(slot), stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (slot >= 0 && slot < machine.threadCount()) {
            return ItemStack.EMPTY;
        }
        List<Item> keys = machine.getStorageKeys();
        int index = slot - machine.threadCount();
        if (index < 0 || index >= keys.size()) {
            return ItemStack.EMPTY;
        }
        Item item = keys.get(index);
        int stored = machine.storedCount(item);
        int taken = Math.min(stored, amount);
        if (taken <= 0) {
            return ItemStack.EMPTY;
        }
        if (!simulate) {
            machine.removeStorage(item, taken);
        }
        return new ItemStack(item, taken);
    }

    @Override
    public int getSlotLimit(int slot) {
        if (slot >= 0 && slot < machine.threadCount()) {
            return 64;
        }
        List<Item> keys = machine.getStorageKeys();
        int index = slot - machine.threadCount();
        if (index < 0 || index >= keys.size()) {
            return AppraisalMachineBlockEntity.STORAGE_LIMIT;
        }
        return machine.storageCapacity(keys.get(index));
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slot >= 0 && slot < machine.threadCount()
                && machine.getInventory().isItemValid(AppraisalMachineBlockEntity.inputSlot(slot), stack);
    }
}
