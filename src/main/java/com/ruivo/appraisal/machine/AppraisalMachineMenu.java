package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.tool.PluginSlotLayout;
import com.ruivo.appraisal.registry.ModBlocks;
import com.ruivo.appraisal.registry.ModMenus;
import com.ruivo.appraisal.registry.ModTags;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * 鉴定机菜单。三个页面共用一个菜单，槽位全部注册，非当前页面的槽位通过 isActive 隐藏。
 */
public class AppraisalMachineMenu extends LearningMenu {

    public static final int PAGE_MAIN = 0;
    public static final int PAGE_STORAGE = 1;
    public static final int PAGE_PLUGIN = 2;

    public static final int DATA_ENERGY = 0;
    public static final int DATA_ENERGY_MAX = 1;
    public static final int DATA_COOLANT = 2;
    public static final int DATA_COOLANT_MAX = 3;
    public static final int DATA_LEVEL = 4;
    public static final int DATA_PAGE = 5;
    public static final int DATA_STORAGE_PAGE = 6;
    public static final int DATA_ENERGY_EXPECTED = 7;
    public static final int DATA_ENERGY_CURRENT = 8;
    public static final int DATA_COOLANT_EXPECTED = 9;
    public static final int DATA_COOLANT_CURRENT = 10;
    public static final int DATA_COOLANT_INTERVAL = 11;
    public static final int DATA_COOLANT_EFFICIENCY = 12;
    public static final int DATA_COOLANT_FLUID_ID = 13;
    public static final int DATA_THREADS = 14;
    public static final int DATA_AUTO_SPLIT = 15;
    public static final int INPUT_COUNT = AppraisalMachineBlockEntity.MAX_THREADS;
    public static final int DATA_PROGRESS = 16;
    public static final int DATA_PROGRESS_TOTAL = DATA_PROGRESS + INPUT_COUNT;
    public static final int DATA_REQUIRED_LEVEL = DATA_PROGRESS_TOTAL + INPUT_COUNT;
    public static final int DATA_OUTPUT_ISSUE = DATA_REQUIRED_LEVEL + INPUT_COUNT;
    public static final int DATA_TRANSFER = DATA_OUTPUT_ISSUE + INPUT_COUNT;
    public static final int DATA_COUNT = DATA_TRANSFER + 1;

    public static final int BUTTON_AUTO_SPLIT = 100;
    public static final int BUTTON_PAGE_PREV = 200;
    public static final int BUTTON_PAGE_NEXT = 201;

    /** 菜单槽位下标。注册顺序是输入槽、存储槽、插件槽、学习卡槽、玩家背包。 */
    public static final int INPUT_SLOT_INDEX = 0;
    public static final int STORAGE_SLOT_START = INPUT_SLOT_INDEX + INPUT_COUNT;
    public static final int STORAGE_SLOT_COUNT = StorageHandler.VISIBLE;
    public static final int STORAGE_SLOT_END = STORAGE_SLOT_START + STORAGE_SLOT_COUNT;
    public static final int PLUGIN_SLOT_START = STORAGE_SLOT_END;
    public static final int PLUGIN_SLOT_END = PLUGIN_SLOT_START + AppraisalMachineBlockEntity.PLUGIN_COUNT;
    public static final int PLAYER_SLOT_START = PLUGIN_SLOT_END + 1;

    private final AppraisalMachineBlockEntity machine;
    private final List<Slot> pluginSlots = new ArrayList<>();
    private final ContainerData data;
    // Server snapshot and client mirror use menu slot synchronization, independent of NBT key order.
    private final ItemStack[] visibleStorage = new ItemStack[STORAGE_SLOT_COUNT];
    private long displayedRevision = -1;
    private int displayedPage = -1;
    private final int[] cached = new int[DATA_COUNT];
    private int storagePage;

    public AppraisalMachineMenu(int containerId, Inventory inventory, FriendlyByteBuf buf) {
        this(containerId, inventory, (AppraisalMachineBlockEntity) inventory.player.level().getBlockEntity(buf.readBlockPos()));
    }

    public AppraisalMachineMenu(int containerId, Inventory inventory, AppraisalMachineBlockEntity machine) {
        super(ModMenus.APPRAISAL_MACHINE.get(), containerId, machine, inventory.player);
        this.machine = machine;
        java.util.Arrays.fill(visibleStorage, ItemStack.EMPTY);
        StorageContainer storageContainer = new StorageContainer(machine, () -> storagePage);
        this.data = new ContainerData() {
            @Override
            public int get(int index) {
                if (isClientSide()) {
                    return cached[index];
                }
                cached[index] = switch (index) {
                    case DATA_ENERGY -> machine.getEnergyStored();
                    case DATA_TRANSFER -> machine.getEnergyTransfer();
                    case DATA_ENERGY_MAX -> machine.getMaxEnergyStored();
                    case DATA_COOLANT -> machine.getCoolantAmount();
                    case DATA_COOLANT_MAX -> machine.getCoolantCapacity();
                    case DATA_LEVEL -> machine.getAppraisalLevel();
                    case DATA_THREADS -> machine.threadCount();
                    case DATA_AUTO_SPLIT -> machine.autoSplit() ? 1 : 0;
                    case DATA_PAGE -> page;
                    case DATA_STORAGE_PAGE -> storagePage;
                    case DATA_ENERGY_EXPECTED -> machine.getExpectedEnergyPerTick();
                    case DATA_ENERGY_CURRENT -> machine.getCurrentEnergyPerTick();
                    case DATA_COOLANT_EXPECTED -> machine.getExpectedCoolantPerInterval();
                    case DATA_COOLANT_CURRENT -> machine.getCurrentCoolantPerInterval();
                    case DATA_COOLANT_INTERVAL -> machine.coolantInterval();
                    case DATA_COOLANT_EFFICIENCY -> (int) Math.round(machine.getCoolantEfficiency() * 10000.0D);
                    case DATA_COOLANT_FLUID_ID -> net.minecraft.core.registries.BuiltInRegistries.FLUID.getId(
                            machine.getCoolantFluid().getFluid());
                    default -> index >= DATA_OUTPUT_ISSUE ? machine.outputIssue(index - DATA_OUTPUT_ISSUE)
                            : index >= DATA_REQUIRED_LEVEL ? machine.getRequiredLevel(index - DATA_REQUIRED_LEVEL)
                            : index >= DATA_PROGRESS_TOTAL ? machine.getProgressTotal(index - DATA_PROGRESS_TOTAL)
                            : machine.getProgress(index - DATA_PROGRESS);
                };
                return cached[index];
            }

            @Override
            public void set(int index, int value) {
                cached[index] = value;
                if (index == DATA_PAGE) {
                    page = value;
                }
                if (index == DATA_STORAGE_PAGE) {
                    storagePage = value;
                }
            }

            @Override
            public int getCount() {
                return DATA_COUNT;
            }
        };

        for (int i = 0; i < INPUT_COUNT; i++) {
            addSlot(new PageSlot(machine.getInventory(), AppraisalMachineBlockEntity.inputSlot(i),
                    inputX(i), inputY(i), PAGE_MAIN, i));
        }

        for (int i = 0; i < StorageHandler.VISIBLE; i++) {
            int column = i % 9;
            int row = i / 9;
            addSlot(new StorageSlot(storageContainer, i, 8 + column * 18, 18 + row * 18));
        }

        for (int i = 0; i < AppraisalMachineBlockEntity.PLUGIN_COUNT; i++) {
            PageSlot slot = new PageSlot(machine.getInventory(), AppraisalMachineBlockEntity.PLUGIN_START + i,
                    PluginSlotLayout.slotX(i), PluginSlotLayout.slotY(i), PAGE_PLUGIN, -1);
            addSlot(slot);
            pluginSlots.add(slot);
        }

        addLearningSlot();
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(inventory, column + row * 9 + 9, 8 + column * 18, 84 + row * 18));
            }
        }
        for (int column = 0; column < 9; column++) {
            addSlot(new Slot(inventory, column, 8 + column * 18, 142));
        }

        for (int i=0; i<data.getCount(); ++i) syncInt(net.minecraft.world.inventory.DataSlot.forContainer(data,i));
        addLearningData();
    }

    public static int inputX(int thread) {
        return 39 + (thread % 2) * 55;
    }

    public static int inputY(int thread) {
        return 30 + (thread / 2) * 22;
    }

    public int activeThreads() {
        return net.minecraft.util.Mth.clamp(getData(DATA_THREADS), 1, INPUT_COUNT);
    }

    private boolean isClientSide() {
        return machine.getLevel() != null && machine.getLevel().isClientSide();
    }

    public AppraisalMachineBlockEntity getMachine() {
        return machine;
    }

    public ItemStack getPluginStack(int index) {
        return pluginSlots.get(index).getItem();
    }

    public com.ruivo.appraisal.plugin.PluginStats getPluginStats() {
        return machine.pluginStats();
    }

    public int getData(int index) {
        return data.get(index);
    }

    public int getPage() {
        return page;
    }

    public int getStoragePages() {
        int size = machine.getStorageKeys().size();
        return Math.max(1, (size + StorageHandler.VISIBLE - 1) / StorageHandler.VISIBLE);
    }

    public void handleStoragePage(int target) {
        storagePage = net.minecraft.util.Mth.clamp(target, 0, getStoragePages() - 1);
        broadcastChanges();
    }

    @Override
    public void broadcastChanges() {
        if (!isClientSide() && page == PAGE_STORAGE
                && (displayedRevision != machine.storageRevision() || displayedPage != storagePage)) {
            storagePage = Math.min(storagePage, getStoragePages() - 1);
            var view = new StorageView(machine);
            for (int i = 0; i < STORAGE_SLOT_COUNT; i++) {
                visibleStorage[i] = view.stackAt(storagePage * STORAGE_SLOT_COUNT + i);
            }
            displayedPage = storagePage;
            displayedRevision = machine.storageRevision();
        }
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == PAGE_LEARNING || (id >= WITHDRAW && id <= DEPOSIT_ALL)) return learningButton(player, id);
        if (id == BUTTON_AUTO_SPLIT && page == PAGE_MAIN && !isClientSide() && stillValid(player)) {
            machine.toggleAutoSplit();
            broadcastChanges();
            return true;
        }
        if (id >= PAGE_MAIN && id <= PAGE_SHARE) {
            return changePage(player, id);
        }
        if (id == BUTTON_PAGE_PREV || id == BUTTON_PAGE_NEXT) {
            int pages = getStoragePages();
            storagePage = net.minecraft.util.Mth.clamp(
                    storagePage + (id == BUTTON_PAGE_PREV ? -1 : 1), 0, pages - 1);
            broadcastChanges();
            return true;
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(machine.getLevel(), machine.getBlockPos()),
                player, ModBlocks.APPRAISAL_MACHINE.get());
    }

    @Override
    public void clicked(int index, int button, ClickType type, Player player) {
        if (index >= 0 && index < PLAYER_SLOT_START && !slots.get(index).isActive()) return;
        if (index < STORAGE_SLOT_START || index >= STORAGE_SLOT_END) {
            super.clicked(index, button, type, player);
            return;
        }
        // Virtual stacks may exceed vanilla stack limits. Never swap, clone or write into them.
        if (isClientSide() || page != PAGE_STORAGE || !stillValid(player) || !getCarried().isEmpty()) {
            return;
        }
        if (type == ClickType.QUICK_MOVE) {
            quickMoveStack(player, index);
        } else if (type == ClickType.PICKUP && (button == 0 || button == 1)) {
            ItemStack stack = availableStack(index);
            if (!stack.isEmpty()) {
                int count = button == 0 ? stack.getCount() : (stack.getCount() + 1) / 2;
                machine.removeStorage(stack.getItem(), count);
                setCarried(stack.copyWithCount(count));
            }
        }
    }

    private ItemStack availableStack(int index) {
        ItemStack shown = visibleStorage[index - STORAGE_SLOT_START];
        if (shown.isEmpty() || displayedPage != storagePage) {
            return ItemStack.EMPTY;
        }
        int stored = machine.storedCount(shown.getItem());
        return shown.copyWithCount(Math.min(stored, Math.min(shown.getCount(), shown.getMaxStackSize())));
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (learningPage()) return moveLearningCard(index);
        Slot slot = slots.get(index);
        if (!slot.isActive() || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index >= STORAGE_SLOT_START && index < STORAGE_SLOT_END) {
            if (isClientSide() || page != PAGE_STORAGE || !stillValid(player)) {
                return ItemStack.EMPTY;
            }
            ItemStack transfer = availableStack(index);
            int count = transfer.getCount();
            if (count == 0 || !moveItemStackTo(transfer, PLAYER_SLOT_START, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
            int moved = count - transfer.getCount();
            machine.removeStorage(copy.getItem(), moved);
            return copy.copyWithCount(moved);
        }

        if (index >= PLUGIN_SLOT_START && index < PLUGIN_SLOT_END) {
            if (!moveItemStackTo(stack, PLAYER_SLOT_START, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (index < STORAGE_SLOT_START) {
            if (!moveItemStackTo(stack, PLAYER_SLOT_START, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (page == PAGE_PLUGIN) {
            if (!moveItemStackTo(stack, PLUGIN_SLOT_START, PLUGIN_SLOT_END, false)) {
                return ItemStack.EMPTY;
            }
        } else if (page == PAGE_MAIN) {
            if (!moveItemStackTo(stack, INPUT_SLOT_INDEX, INPUT_SLOT_INDEX + activeThreads(), false)) {
                return ItemStack.EMPTY;
            }
        } else {
            // 存储页只处理取出，背包物品不在这里进入机器。
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    private class StorageSlot extends Slot {

        StorageSlot(StorageContainer container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean isActive() {
            return page == PAGE_STORAGE;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public int getMaxStackSize() {
            return Integer.MAX_VALUE;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public boolean allowModification(Player player) {
            return false;
        }

        @Override
        public void set(ItemStack stack) {
            if (isClientSide()) {
                visibleStorage[getContainerSlot()] = stack;
            }
        }

        @Override
        public ItemStack getItem() {
            return visibleStorage[getContainerSlot()];
        }
    }

    private class PageSlot extends SlotItemHandler {

        private final int visiblePage;
        private final int thread;

        PageSlot(IItemHandler handler, int index, int x, int y, int visiblePage, int thread) {
            super(handler, index, x, y);
            this.visiblePage = visiblePage;
            this.thread = thread;
        }

        @Override
        public boolean isActive() {
            return page == visiblePage && (thread < 0 || thread < activeThreads() || hasItem());
        }

        @Override
        public void set(ItemStack stack) {
            // The handler already invalidates caches and marks the block changed.
            machine.getInventory().setStackInSlot(getContainerSlot(), stack);
        }

        @Override
        public void setChanged() {
            // Shift-click merging can grow a stack in place without calling setStackInSlot.
            if (thread < 0) {
                machine.invalidatePlugins();
            } else {
                machine.inputsChanged();
            }
            if (!isClientSide()) {
                machine.setChanged();
            }
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (thread >= 0) {
                return thread < activeThreads() && machine.acceptsInput(stack);
            }
            if (!(stack.getItem() instanceof PluginItem plugin)) {
                return false;
            }
            if (!stack.is(ModTags.Items.PLUGINS)) {
                return false;
            }
            int limit = plugin.installLimit();
            if (limit != Integer.MAX_VALUE && machine.countPlugin(plugin) + stack.getCount() > limit) {
                return false;
            }
            return true;
        }
    }
    @Override public boolean sharingPage() { return page == PAGE_SHARE; }
}
