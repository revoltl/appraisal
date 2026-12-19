package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.appraisal.AppraisalEngine;
import com.ruivo.appraisal.item.BlockDataCardItem;
import com.ruivo.appraisal.item.ExperienceDataCardItem;
import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.tool.PluginSlotLayout;
import com.ruivo.appraisal.registry.ModBlocks;
import com.ruivo.appraisal.registry.ModMenus;
import com.ruivo.appraisal.registry.ModTags;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.SlotItemHandler;

import java.util.ArrayList;
import java.util.List;

/**
 * 模型训练机菜单。主页面四个功能槽，插件页面九个插件槽，两页共用一个菜单。
 */
public class ModelTrainerMenu extends LearningMenu {

    public static final int PAGE_MAIN = 0;
    public static final int PAGE_PLUGIN = 1;

    public static final int DATA_ENERGY = 0;
    public static final int DATA_ENERGY_MAX = 1;
    public static final int DATA_COOLANT = 2;
    public static final int DATA_COOLANT_MAX = 3;
    public static final int DATA_PROGRESS = 4;
    public static final int DATA_PROGRESS_TOTAL = 5;
    public static final int DATA_LEVEL = 6;
    public static final int DATA_REQUIRED_LEVEL = 7;
    public static final int DATA_TRAINING = 8;
    public static final int DATA_PAGE = 9;
    public static final int DATA_STATUS = 10;
    public static final int DATA_CAN_START = 11;
    public static final int DATA_ENERGY_EXPECTED = 12;
    public static final int DATA_ENERGY_CURRENT = 13;
    public static final int DATA_COOLANT_EXPECTED = 14;
    public static final int DATA_COOLANT_CURRENT = 15;
    public static final int DATA_COOLANT_INTERVAL = 16;
    public static final int DATA_EXPECTED_DURATION = 17;
    public static final int DATA_COOLANT_EFFICIENCY = 18;
    public static final int DATA_COOLANT_FLUID_ID = 19;
    public static final int DATA_TRANSFER = 20;
    public static final int DATA_COUNT = DATA_TRANSFER + 1;

    public static final int BUTTON_START = 100;
    public static final int BUTTON_STOP = 103;
    public static final int BUTTON_PAGE_MAIN = 101;
    public static final int BUTTON_PAGE_PLUGIN = 102;

    public static final int MACHINE_SLOT_COUNT = ModelTrainerBlockEntity.SLOT_COUNT;
    public static final int PLAYER_SLOT_START = MACHINE_SLOT_COUNT + 1;

    private final ModelTrainerBlockEntity machine;
    private final List<Slot> pluginSlots = new ArrayList<>();
    private final ContainerData data;
    private final int[] cached = new int[DATA_COUNT];

    public ModelTrainerMenu(int containerId, Inventory inventory, FriendlyByteBuf buf) {
        this(containerId, inventory,
                (ModelTrainerBlockEntity) inventory.player.level().getBlockEntity(buf.readBlockPos()));
    }

    public ModelTrainerMenu(int containerId, Inventory inventory, ModelTrainerBlockEntity machine) {
        super(ModMenus.MODEL_TRAINER.get(), containerId, machine, inventory.player);
        this.machine = machine;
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
                    case DATA_PROGRESS -> machine.getProgress();
                    case DATA_PROGRESS_TOTAL -> machine.getProgressTotal();
                    case DATA_LEVEL -> machine.getAppraisalLevel();
                    case DATA_REQUIRED_LEVEL -> machine.getRequiredLevel();
                    case DATA_TRAINING -> machine.isTraining() ? 1 : 0;
                    case DATA_PAGE -> page;
                    case DATA_STATUS -> machine.status();
                    case DATA_CAN_START -> machine.canStartTraining() ? 1 : 0;
                    case DATA_ENERGY_EXPECTED -> machine.getExpectedEnergyPerTick();
                    case DATA_ENERGY_CURRENT -> machine.getCurrentEnergyPerTick();
                    case DATA_COOLANT_EXPECTED -> machine.getExpectedCoolantPerInterval();
                    case DATA_COOLANT_CURRENT -> machine.getCurrentCoolantPerInterval();
                    case DATA_COOLANT_INTERVAL -> machine.coolantInterval();
                    case DATA_EXPECTED_DURATION -> machine.getExpectedDuration();
                    case DATA_COOLANT_EFFICIENCY -> (int) Math.round(machine.getCoolantEfficiency() * 10000.0D);
                    case DATA_COOLANT_FLUID_ID -> net.minecraft.core.registries.BuiltInRegistries.FLUID.getId(
                            machine.getCoolantFluid().getFluid());
                    default -> 0;
                };
                return cached[index];
            }

            @Override
            public void set(int index, int value) {
                cached[index] = value;
                if (index == DATA_PAGE) {
                    page = value;
                }
            }

            @Override
            public int getCount() {
                return DATA_COUNT;
            }
        };

        addSlot(new MachineSlot(machine.getInventory(), ModelTrainerBlockEntity.SLOT_BLOCK_CARD,
                62, 30, PAGE_MAIN));
        addSlot(new MachineSlot(machine.getInventory(), ModelTrainerBlockEntity.SLOT_MODEL_PLUGIN,
                80, 30, PAGE_MAIN));
        addSlot(new MachineSlot(machine.getInventory(), ModelTrainerBlockEntity.SLOT_EXP_CARD,
                98, 30, PAGE_MAIN));
        addSlot(new MachineSlot(machine.getInventory(), ModelTrainerBlockEntity.SLOT_TARGET,
                131, 30, PAGE_MAIN));

        for (int index = 0; index < ModelTrainerBlockEntity.PLUGIN_COUNT; index++) {
            MachineSlot slot = new MachineSlot(machine.getInventory(), ModelTrainerBlockEntity.PLUGIN_START + index,
                    PluginSlotLayout.slotX(index), PluginSlotLayout.slotY(index), PAGE_PLUGIN);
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

    private boolean isClientSide() {
        return machine.getLevel() != null && machine.getLevel().isClientSide();
    }

    public ModelTrainerBlockEntity getMachine() {
        return machine;
    }

    public ItemStack getPluginStack(int index) {
        return pluginSlots.get(index).getItem();
    }

    public int getData(int index) {
        return data.get(index);
    }

    public int getPage() {
        return page;
    }

    public com.ruivo.appraisal.plugin.PluginStats getPluginStats() {
        return machine.pluginStats();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id == PAGE_LEARNING || (id >= WITHDRAW && id <= DEPOSIT_ALL)) return learningButton(player, id);
        if (id == BUTTON_START || id == BUTTON_STOP) {
            // Two viewers can click the same action before receiving the next menu update.
            if (isClientSide() || page != PAGE_MAIN || !stillValid(player) || machine.isRemoved()
                    || player.level().getBlockEntity(machine.getBlockPos()) != machine
                    || machine.isTraining() != (id == BUTTON_STOP)) return false;
            boolean changed = machine.startTraining();
            broadcastChanges();
            return changed;
        }
        if (id == BUTTON_PAGE_MAIN || id == BUTTON_PAGE_PLUGIN || id == PAGE_SHARE) {
            return changePage(player, id == PAGE_SHARE ? PAGE_SHARE : id == BUTTON_PAGE_MAIN ? PAGE_MAIN : PAGE_PLUGIN);
        }
        return false;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(machine.getLevel(), machine.getBlockPos()),
                player, ModBlocks.MODEL_TRAINER.get());
    }

    @Override
    public void clicked(int index, int button, net.minecraft.world.inventory.ClickType type, Player player) {
        if (index >= 0 && index < slots.size() && !slots.get(index).isActive()) return;
        super.clicked(index, button, type, player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        if (learningPage()) return moveLearningCard(index);
        Slot slot = slots.get(index);
        if (sharingPage() || !slot.isActive() || !slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < MACHINE_SLOT_COUNT) {
            if (!moveItemStackTo(stack, PLAYER_SLOT_START, slots.size(), true)) {
                return ItemStack.EMPTY;
            }
        } else if (page == PAGE_PLUGIN) {
            if (!moveItemStackTo(stack, ModelTrainerBlockEntity.PLUGIN_START,
                    MACHINE_SLOT_COUNT, false)) {
                return ItemStack.EMPTY;
            }
        } else if (!moveItemStackTo(stack, 0, ModelTrainerBlockEntity.SLOT_TARGET + 1, false)) {
            return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) {
            slot.set(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return copy;
    }

    private class MachineSlot extends SlotItemHandler {

        private final int visiblePage;

        MachineSlot(IItemHandler handler, int index, int x, int y, int visiblePage) {
            super(handler, index, x, y);
            this.visiblePage = visiblePage;
        }

        @Override
        public boolean isActive() {
            return page == visiblePage;
        }

        @Override
        public void setChanged() {
            super.setChanged();
            // Shift 合并同类插件只修改原栈数量，可能不会触发 handler 的回调。
            if (getContainerSlot() >= ModelTrainerBlockEntity.PLUGIN_START) {
                machine.invalidatePlugins();
                machine.setChanged();
            }
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            if (!isActive()) return false;
            int index = getContainerSlot();
            if (index == ModelTrainerBlockEntity.SLOT_BLOCK_CARD) {
                return stack.getItem() instanceof BlockDataCardItem;
            }
            if (index == ModelTrainerBlockEntity.SLOT_MODEL_PLUGIN) {
                return stack.is(ModTags.Items.MODEL_TRAINING_PLUGINS);
            }
            if (index == ModelTrainerBlockEntity.SLOT_EXP_CARD) {
                return stack.getItem() instanceof ExperienceDataCardItem;
            }
            if (index == ModelTrainerBlockEntity.SLOT_TARGET) {
                if (!(stack.getItem() instanceof BlockItem blockItem)) {
                    return false;
                }
                return machine.getLevel() != null && AppraisalEngine.findRecipe(
                        machine.getLevel(), blockItem.getBlock().defaultBlockState()) != null;
            }
            if (!(stack.getItem() instanceof PluginItem plugin)) {
                return false;
            }
            if (!stack.is(ModTags.Items.PLUGINS)) {
                return false;
            }
            int limit = plugin.installLimit();
            return limit == Integer.MAX_VALUE || machine.countPlugin(plugin) + stack.getCount() <= limit;
        }
    }
    @Override public boolean sharingPage() { return page == PAGE_SHARE; }
}
