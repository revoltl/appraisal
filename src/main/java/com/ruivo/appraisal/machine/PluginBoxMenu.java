package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.PluginStats;
import com.ruivo.appraisal.plugin.tool.PluginSlotLayout;
import com.ruivo.appraisal.registry.ModBlocks;
import com.ruivo.appraisal.registry.ModMenus;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.SlotItemHandler;

import java.util.function.IntSupplier;

import static com.ruivo.appraisal.machine.PluginBoxBlockEntity.SLOTS;
import static com.ruivo.appraisal.machine.PluginBoxBlockEntity.TOOLS;

public final class PluginBoxMenu extends SharingMenu {
    private final PluginBoxBlockEntity box;
    private final DataSlot page = DataSlot.standalone();
    private final DataSlot energy, capacity, transfer;

    public PluginBoxMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, (PluginBoxBlockEntity) inventory.player.level().getBlockEntity(buf.readBlockPos()));
    }

    public PluginBoxMenu(int id, Inventory inventory, PluginBoxBlockEntity box) {
        super(ModMenus.PLUGIN_BOX.get(), id, box, inventory.player);
        this.box = box;
        addDataSlot(page);
        energy = sync(box::energy);
        capacity = sync(box::capacity);
        transfer = sync(box::transfer);
        for (int i = 0; i < TOOLS; i++) {
            addSlot(new BoxSlot(i, 71 + i % 2 * 18, 26 + i / 2 * 18));
        }
        for (int i = 0; i < SLOTS - TOOLS; i++) {
            addSlot(new BoxSlot(TOOLS + i, PluginSlotLayout.slotX(i), PluginSlotLayout.slotY(i)));
        }
        for (int i = 0; i < 27; i++) {
            addSlot(new Slot(inventory, 9 + i, 8 + i % 9 * 18, 84 + i / 9 * 18));
        }
        for (int i = 0; i < 9; i++) addSlot(new Slot(inventory, i, 8 + i * 18, 142));
    }

    private DataSlot sync(IntSupplier getter) {
        if (box.getLevel() != null && box.getLevel().isClientSide) return addDataSlot(DataSlot.standalone());
        return addDataSlot(new DataSlot() {
            @Override public int get() { return getter.getAsInt(); }
            @Override public void set(int value) {}
        });
    }

    public boolean plugins() { return page.get() == 1; }
    public int energy() { return energy.get(); }
    public int capacity() { return capacity.get(); }
    public int transfer() { return transfer.get(); }
    public PluginStats stats() { return box.pluginStats(); }
    public ItemStack getPluginStack(int i) { return getSlot(TOOLS + i).getItem(); }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id != 0 && id != 1 && id != PAGE_SHARE) return false;
        page.set(id);
        broadcastChanges();
        return true;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(box.getLevel(), box.getBlockPos()), player, ModBlocks.PLUGIN_BOX.get());
    }

    @Override
    public void clicked(int index, int button, net.minecraft.world.inventory.ClickType type, Player player) {
        if (index >= 0 && index < slots.size() && !slots.get(index).isActive()) return;
        super.clicked(index, button, type, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = getSlot(index);
        if (sharingPage() || !slot.isActive() || !slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        if (index < SLOTS) {
            if (!moveItemStackTo(stack, SLOTS, slots.size(), true)) return ItemStack.EMPTY;
        } else if (!moveItemStackTo(stack, plugins() ? TOOLS : 0, plugins() ? SLOTS : TOOLS, false)) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.setByPlayer(ItemStack.EMPTY);
        else slot.setChanged();
        slot.onTake(player, stack);
        return original;
    }

    private final class BoxSlot extends SlotItemHandler {
        BoxSlot(int index, int x, int y) { super(box.inventory, index, x, y); }

        @Override public boolean isActive() { return !sharingPage() && plugins() == (getContainerSlot() >= TOOLS); }
        @Override public boolean mayPickup(Player player) { return isActive() && super.mayPickup(player); }
        @Override public boolean mayPlace(ItemStack stack) {
            if (!isActive() || stack.isEmpty() || !box.inventory.isItemValid(getContainerSlot(), stack)) return false;
            int existing = ItemStack.isSameItemSameComponents(stack, getItem()) ? getItem().getCount() : 0;
            return getMaxStackSize(stack) > existing;
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            if (getContainerSlot() < TOOLS) return 1;
            if (!(stack.getItem() instanceof PluginItem plugin)) return 0;
            int elsewhere = box.installed(plugin) - (getItem().is(plugin) ? getItem().getCount() : 0);
            return Math.clamp(plugin.installLimit() - elsewhere, 0, stack.getMaxStackSize());
        }

        @Override public void setChanged() { box.slotChanged(getContainerSlot()); }
    }
    @Override public boolean sharingPage() { return page.get() == PAGE_SHARE; }
}
