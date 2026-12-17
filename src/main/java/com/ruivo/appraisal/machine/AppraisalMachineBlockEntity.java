package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.AppraisalConfig;
import com.ruivo.appraisal.experience.ExperienceRules;
import com.ruivo.appraisal.appraisal.AppraisalDrop;
import com.ruivo.appraisal.appraisal.AppraisalEngine;
import com.ruivo.appraisal.appraisal.AppraisalMode;
import com.ruivo.appraisal.appraisal.ProbabilityCalculator;
import com.ruivo.appraisal.plugin.ModelPluginItem;
import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.PluginStats;
import com.ruivo.appraisal.recipe.AppraisalOutput;
import com.ruivo.appraisal.recipe.AppraisalRecipe;
import com.ruivo.appraisal.registry.ModBlockEntities;
import com.ruivo.appraisal.training.TrainingResults;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.energy.EnergyStorage;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.ItemStackHandler;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 鉴定机方块实体。
 *
 * <p>鉴定等级由机器等级与插件等级相加得到，与玩家、附魔、药水无关。只有进阶鉴定，
 * 产物按独立概率结算，每种产物的容量由堆叠插件调整。</p>
 */
public class AppraisalMachineBlockEntity extends LearningMachine implements MenuProvider {
    private final SolarGeneration.Panel solarPanel = new SolarGeneration.Panel();

    public static final int INPUT_SLOT = 0;
    public static final int PLUGIN_START = 1;
    public static final int PLUGIN_COUNT = 9;
    // 保留旧存档 0 号输入和 1–9 号插件。新输入追加到末尾。
    public static final int MAX_THREADS = 4;
    private static final int PLUGIN_END = PLUGIN_START + PLUGIN_COUNT;
    public static final int SLOT_COUNT = PLUGIN_END + MAX_THREADS - 1;

    public static int inputSlot(int thread) {
        return thread == 0 ? INPUT_SLOT : PLUGIN_END + thread - 1;
    }

    public int threadCount() {
        return Math.clamp(1 + pluginStats().parallelThreads(), 1, MAX_THREADS);
    }

    public static final int STORAGE_LIMIT = 64;
    public static final int COOLANT_CAPACITY = 8_000;

    private PluginStats cachedStats;
    private int expectedEnergyPerTick;
    private int currentEnergyPerTick;
    private int expectedCoolantPerInterval;
    private int currentCoolantPerInterval;
    public static final int MISSING_INFINITY = AppraisalEngine.MISSING_INFINITY;

    private record WorkPlan(List<AppraisalOutput> outputs, Map<Item, Integer> capacities,
                            int duration, int totalEnergy, int outputIssue) {}

    private static final class Lane {
        BlockState input;
        AppraisalRecipe recipe;
        WorkPlan plan;
        int epoch = -1;
        long checkedStorage = -1;
        boolean blocked;
        int progress;
        int duration;
        int requiredLevel;
        int coolantWorkTicks;

        void clearRecipe() {
            input = null;
            recipe = null;
            plan = null;
            epoch = -1;
            progress = duration = requiredLevel = 0;
        }
    }

    private final Lane[] lanes = {new Lane(), new Lane(), new Lane(), new Lane()};
    private boolean autoSplit;
    private boolean inputsDirty = true;
    private boolean sleeping;
    private int lastEpoch = -1;
    private long sleepRevision = -1;
    private List<Item> storageKeys;
    private long storageRevision;
    private CoolantSystem.Info coolantInfo = CoolantSystem.INVALID;
    private boolean coolantInfoDirty = true;
    private int coolantInfoGeneration = -1;

    private final ItemStackHandler inventory = new ItemStackHandler(SLOT_COUNT) {
        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot >= PLUGIN_START && slot < PLUGIN_END) {
                return stack.getItem() instanceof PluginItem;
            }
            int thread = slot == INPUT_SLOT ? 0 : slot - PLUGIN_END + 1;
            return thread < threadCount() && acceptsInput(stack);
        }

        @Override
        protected void onContentsChanged(int slot) {
            setChanged();
            if (slot >= PLUGIN_START && slot < PLUGIN_END) {
                invalidatePlugins();
            } else {
                inputsDirty = true;
                int index = slot == INPUT_SLOT ? 0 : slot - PLUGIN_END + 1;
                Lane lane = lanes[index];
                if (lane.input != stateOf(getStackInSlot(slot))) lane.clearRecipe();
                sync();
            }
        }
    };

    @Override void invalidatePlugins() {
        cachedStats = null;
        inputsDirty = true;
        for (Lane lane : lanes) lane.plan = null;
    }

    void inputsChanged() {
        inputsDirty = true;
    }

    public boolean acceptsInput(ItemStack stack) {
        BlockState state = stateOf(stack);
        if (level == null || state == null) return false;
        for (Lane lane : lanes) {
            if (state == lane.input && lane.epoch == RecipeEpoch.current()) return lane.recipe != null;
        }
        return AppraisalEngine.findRecipe(level, state, AppraisalMode.ADVANCED) != null;
    }

    public boolean autoSplit() {
        return autoSplit;
    }

    void toggleAutoSplit() {
        autoSplit = !autoSplit;
        inputsDirty = true;
        setChanged();
    }

    // 只在输入数量、插件或开关变化后运行。不同数据组件的物品不合并。
    private void balanceInputs(int count) {
        boolean changed = false;
        while (true) {
            int gap = 1;
            int from = -1;
            int to = -1;
            for (int i = 0; i < count; i++) {
                ItemStack source = inventory.getStackInSlot(inputSlot(i));
                if (source.getCount() <= gap) continue;
                for (int j = 0; j < count; j++) {
                    ItemStack target = inventory.getStackInSlot(inputSlot(j));
                    int difference = source.getCount() - target.getCount();
                    if (difference > gap && (target.isEmpty() || ItemStack.isSameItemSameComponents(source, target))) {
                        from = inputSlot(i);
                        to = inputSlot(j);
                        gap = difference;
                    }
                }
            }
            if (from < 0) break;
            ItemStack source = inventory.getStackInSlot(from);
            ItemStack target = inventory.getStackInSlot(to);
            if (target.isEmpty()) {
                inventory.setStackInSlot(to, source.split(gap / 2));
            } else {
                source.shrink(gap / 2);
                target.grow(gap / 2);
            }
            changed = true;
        }
        if (changed) setChanged();
    }

    private final MachineEnergyStorage energy = new MachineEnergyStorage(
            AppraisalConfig.MACHINE_ENERGY_CAPACITY.get(),
            AppraisalConfig.MACHINE_ENERGY_TRANSFER.get(),
            0);

    /**
     * 能量存储。容量和传输上限随电容插件变化，拆下插件时把多余能量压回新容量。
     */
    private final class MachineEnergyStorage extends EnergyStorage {

        MachineEnergyStorage(int capacity, int maxReceive, int maxExtract) {
            super(capacity, maxReceive, maxExtract, 0);
        }

        void setCapacity(int value) {
            this.capacity = Math.max(1, value);
            if (this.energy > this.capacity) {
                this.energy = this.capacity;
            }
        }

        void setTransferLimit(int value) {
            this.maxReceive = Math.max(1, value);
        }

        @Override
        public boolean canExtract() {
            return false;
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            return 0;
        }

        /**
         * 机器自身消耗能量。外部无法抽取，所以内部消耗单独走这里，不经过 extractEnergy。
         */
        int consume(int amount) {
            int consumed = Math.min(this.energy, Math.max(0, amount));
            this.energy -= consumed;
            return consumed;
        }

        void addEnergy(int amount) {
            if (amount <= 0) {
                return;
            }
            this.energy = Math.min(this.capacity, this.energy + amount);
            // Charging does not change a comparator output.
            if (level != null) {
                level.blockEntityChanged(worldPosition);
            }
        }

        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            int received = super.receiveEnergy(toReceive, simulate);
            if (received > 0 && !simulate) {
                setChanged();
            }
            return received;
        }
    }

    private final FluidTank coolant = new FluidTank(COOLANT_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            coolantInfoDirty = true;
        }
    };

    private final Map<Item, Integer> storage = new LinkedHashMap<>();
    private final AutomationHandler automationHandler = new AutomationHandler(this);

    private final int[] faceConfig = new int[6];
    private int redstoneMode;

    private int machineLevel;

    public AppraisalMachineBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.APPRAISAL_MACHINE.get(), pos, state);
        this.machineLevel = AppraisalConfig.MACHINE_LEVEL.get();
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) {
            return;
        }
        int epoch = RecipeEpoch.current();
        if (sleeping && !inputsDirty && sleepRevision == storageRevision && !coolantInfoDirty
                && lastEpoch == epoch && coolantInfoGeneration == CoolantSystem.generation()
                && (cachedStats.solarGeneration() <= 0 || energy.getEnergyStored() >= energy.getMaxEnergyStored())
                && (level.getGameTime() + pos.hashCode()) % 20 != 0) {
            return;
        }
        sleeping = false;
        resetConsumption();
        if (level.hasNeighborSignal(pos)) {
            return;
        }

        PluginStats stats = pluginStats();
        if (coolantInfoDirty || coolantInfoGeneration != CoolantSystem.generation()) {
            coolantInfo = CoolantSystem.resolve(level, coolant.getFluid());
            coolantInfoDirty = false;
            coolantInfoGeneration = CoolantSystem.generation();
        }
        int coolantCost = CoolantSystem.expectedPerInterval(coolant, stats, coolantInfo);
        int targetCapacity = energyCapacity(stats);
        if (energy.getMaxEnergyStored() != targetCapacity) {
            energy.setCapacity(targetCapacity);
        }
        energy.setTransferLimit((int) Math.round(AppraisalConfig.MACHINE_ENERGY_TRANSFER.get() * stats.transferMultiplier()));
        energy.addEnergy(solarPanel.generate(stats, level, pos, energy.getMaxEnergyStored() - energy.getEnergyStored()));

        int count = threadCount();
        if (inputsDirty) {
            if (autoSplit && count > 1) balanceInputs(count);
            inputsDirty = false;
        }
        int levelValue = getMachineLevel() + stats.levelBonus();
        int interval = coolantInterval();
        boolean pending = false;
        boolean worked = false;
        boolean emptied = false;
        // 轮换优先级，供电不足时各线程都有机会运行。
        int first = (int) (level.getGameTime() % count);
        for (int offset = 0; offset < count; offset++) {
            int index = (first + offset) % count;
            Lane lane = lanes[index];
            ItemStack input = inventory.getStackInSlot(inputSlot(index));
            BlockState inputState = stateOf(input);
            if (inputState == null) {
                if (lane.input != null || lane.progress != 0) lane.clearRecipe();
                continue;
            }
            if (lane.input != inputState || lane.epoch != epoch) {
                if (lane.input != null && lane.input != inputState) lane.progress = 0;
                lane.input = inputState;
                lane.epoch = epoch;
                lane.recipe = AppraisalEngine.findRecipe(level, inputState, AppraisalMode.ADVANCED);
                lane.plan = null;
            }
            lane.requiredLevel = lane.recipe == null ? 0 : lane.recipe.minLevel();
            if (lane.recipe == null || levelValue < lane.requiredLevel) {
                lane.progress = lane.duration = 0;
                continue;
            }
            if (lane.plan == null) {
                lane.plan = prepare(lane.recipe, levelValue, stats);
                lane.checkedStorage = -1;
            }
            WorkPlan plan = lane.plan;
            if (plan.outputIssue() != 0) {
                lane.blocked = true;
                continue;
            }
            lane.duration = plan.duration();
            int cost = WorkCost.energyAt(plan.totalEnergy(), lane.duration, lane.progress);
            expectedEnergyPerTick = (int) Math.min(Integer.MAX_VALUE, (long) expectedEnergyPerTick + cost);
            expectedCoolantPerInterval += coolantCost;
            if (lane.checkedStorage != storageRevision) {
                lane.blocked = !canProduce(plan, stats.voidEnabled());
                lane.checkedStorage = storageRevision;
            }
            if (lane.blocked) continue;
            pending = true;
            boolean due = coolantCost > 0 && WorkCost.coolantDue(lane.coolantWorkTicks, interval);
            if (energy.getEnergyStored() < cost || (stats.coolantFraction() > 0 && !coolantInfo.valid())
                    || (due && coolant.getFluidAmount() < coolantCost)) {
                continue;
            }

            energy.consume(cost);
            currentEnergyPerTick += cost;
            currentCoolantPerInterval += coolantCost;
            if (due) CoolantSystem.consume(coolant, stats, coolantInfo);
            if (coolantCost > 0) {
                lane.coolantWorkTicks = WorkCost.afterCoolantTick(lane.coolantWorkTicks, interval);
            }
            worked = true;
            if (++lane.progress < lane.duration) continue;
            lane.progress = 0;
            for (AppraisalDrop drop : ProbabilityCalculator.rollIndependent(plan.outputs(), level.random)) {
                Item item = drop.item().value();
                insert(item, drop.count(), plan.capacities().get(item));
            }
            if (stats.experienceLearning()) learn(ExperienceRules.appraisalReward(lane.requiredLevel));
            if (level.random.nextDouble() < stats.blockConsumeChance()) {
                input.shrink(1);
                inputsDirty = true;
                if (input.isEmpty()) {
                    lane.clearRecipe();
                    emptied = true;
                }
            }
        }
        if (worked) level.blockEntityChanged(pos);
        if (emptied) sync();
        sleeping = !pending;
        sleepRevision = storageRevision;
        lastEpoch = epoch;
    }

    public int getAppraisalLevel() {
        return getMachineLevel() + pluginStats().levelBonus();
    }

    /**
     * 汇总九个插件槽的参数。只在插件或存档变化后重算。
     */
    public PluginStats pluginStats() {
        if (cachedStats == null) {
            List<ItemStack> stacks = new java.util.ArrayList<>(PLUGIN_COUNT);
            for (int i = PLUGIN_START; i < PLUGIN_END; i++) {
                stacks.add(inventory.getStackInSlot(i));
            }
            cachedStats = aggregatePlugins(stacks);
        }
        return cachedStats;
    }

    private void resetConsumption() {
        expectedEnergyPerTick = 0;
        currentEnergyPerTick = 0;
        expectedCoolantPerInterval = 0;
        currentCoolantPerInterval = 0;
    }

    private WorkPlan prepare(AppraisalRecipe recipe, int levelValue, PluginStats stats) {
        Map<Item, Double> bonusChances = new HashMap<>();
        Set<Item> whitelist = new HashSet<>();
        // 只有带标记且匹配当前配方的模型才能引入额外产物。
        Map<Item, Double> extra = new LinkedHashMap<>();
        boolean suppressOthers = false;
        ResourceLocation trainedBlock = null;
        for (int index = PLUGIN_START; index < PLUGIN_END; index++) {
            ItemStack pluginStack = inventory.getStackInSlot(index);
            if (!(pluginStack.getItem() instanceof ModelPluginItem)) {
                continue;
            }
            if (trainedBlock == null) {
                trainedBlock = BuiltInRegistries.BLOCK.getKey(recipe.input().representativeBlock());
            }
            var model = TrainingResults.model(pluginStack);
            Map<ResourceLocation, Double> trained = model.entries().get(trainedBlock);
            if (trained != null) {
                for (Map.Entry<ResourceLocation, Double> entry : trained.entrySet()) {
                    Item item = BuiltInRegistries.ITEM.get(entry.getKey());
                    if (item == Items.AIR || !Double.isFinite(entry.getValue())) continue;
                    bonusChances.merge(item, entry.getValue(), Double::sum);
                    whitelist.add(item);
                    if (model.infinite() && entry.getValue() > 0) {
                        extra.merge(item, entry.getValue(), Double::sum);
                    }
                }
            }
            if (model.suppress()) {
                suppressOthers = true;
            }
        }

        var plan = AppraisalEngine.prepareModelOutputs(recipe, levelValue, stats.chanceMultiplier(),
                bonusChances, suppressOthers, whitelist, extra, stats.infinitePossibility());
        List<AppraisalOutput> outputs = plan.outputs();
        int issue = plan.issue();
        Map<Item, Integer> capacities = new HashMap<>();
        for (AppraisalOutput output : outputs) {
            if (output.probability() > 0) {
                capacities.computeIfAbsent(output.result().item().value(), this::storageCapacity);
            }
        }
        int duration = Math.max(1, (int) Math.round(Math.max(1, recipe.duration()) / stats.speedMultiplier()));
        int totalEnergy = (int) Math.ceil(recipe.energy() * stats.energyMultiplier());
        return new WorkPlan(outputs, Map.copyOf(capacities), duration, totalEnergy, capacities.isEmpty() ? issue : 0);
    }

    public int coolantInterval() {
        return CoolantSystem.interval();
    }

    public double getCoolantEfficiency() {
        return coolantInfo.valid() ? coolantInfo.efficiency() : 0.0D;
    }

    public net.neoforged.neoforge.fluids.FluidStack getCoolantFluid() {
        return coolant.getFluid();
    }

    public int getExpectedEnergyPerTick() {
        return expectedEnergyPerTick;
    }

    public int getCurrentEnergyPerTick() {
        return currentEnergyPerTick;
    }

    public int getExpectedCoolantPerInterval() {
        return expectedCoolantPerInterval;
    }

    public int getCurrentCoolantPerInterval() {
        return currentCoolantPerInterval;
    }

    /**
     * 当前等级下的可行产物是否还有存储空间。正常模式任意一个产物满就停，
     * 虚空插件开启后只要还有一个产物未满就继续。
     */
    private boolean canProduce(WorkPlan work, boolean voidEnabled) {
        for (var entry : work.capacities().entrySet()) {
            boolean room = storage.getOrDefault(entry.getKey(), 0) < entry.getValue();
            if (voidEnabled && room) {
                return true;
            }
            if (!voidEnabled && !room) {
                return false;
            }
        }
        return !voidEnabled && !work.capacities().isEmpty();
    }

    public int storageCapacity(Item item) {
        for (Lane lane : lanes) {
            if (lane.plan == null) continue;
            Integer capacity = lane.plan.capacities().get(item);
            if (capacity != null) {
                return capacity;
            }
        }
        int base = new ItemStack(item).getMaxStackSize();
        return (int) Math.round(base * pluginStats().stackMultiplier());
    }

    private static BlockState stateOf(ItemStack stack) {
        if (stack.getItem() instanceof BlockItem blockItem) {
            return blockItem.getBlock().defaultBlockState();
        }
        return null;
    }

    // A final batch may overflow even without a void plugin. Excess is deliberately discarded.
    private void insert(Item item, int count, int capacity) {
        int current = storage.getOrDefault(item, 0);
        if (count <= 0 || current >= capacity) {
            return;
        }
        if (current == 0) {
            storageKeys = null;
        }
        storage.put(item, current + Math.min(capacity - current, count));
        storageRevision++;
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), 3);
        }
    }

    public java.util.List<Item> getStorageKeys() {
        if (storageKeys == null) {
            storageKeys = List.copyOf(storage.keySet());
        }
        return storageKeys;
    }

    public void removeStorage(Item item, int amount) {
        int current = storage.getOrDefault(item, 0);
        if (amount <= 0 || current <= 0) {
            return;
        }
        storageRevision++;
        int left = current - amount;
        if (left <= 0) {
            storage.remove(item);
            storageKeys = null;
        } else {
            storage.put(item, left);
        }
        setChanged();
    }

    public ItemStack takeStorage(int index, int amount) {
        java.util.List<Item> keys = getStorageKeys();
        if (index < 0 || index >= keys.size()) {
            return ItemStack.EMPTY;
        }
        Item item = keys.get(index);
        int stored = storage.getOrDefault(item, 0);
        int taken = Math.min(stored, amount);
        if (taken <= 0) {
            return ItemStack.EMPTY;
        }
        removeStorage(item, taken);
        ItemStack stack = new ItemStack(item);
        stack.setCount(taken);
        return stack;
    }

    public void dropContents() {
        if (level == null) {
            return;
        }
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (!stack.isEmpty()) {
                Containers.dropItemStack(level, worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D,
                        worldPosition.getZ() + 0.5D, stack);
            }
        }
        for (Map.Entry<Item, Integer> entry : storage.entrySet()) {
            Containers.dropItemStack(level, worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D,
                    worldPosition.getZ() + 0.5D, new ItemStack(entry.getKey(), entry.getValue()));
        }
        storage.clear();
        storageRevision++;
        storageKeys = null;
    }

    public int getFaceConfig(int index) {
        return faceConfig[index];
    }

    public void cycleFaceConfig(int index) {
        faceConfig[index] = (faceConfig[index] + 1) % 3;
        setChanged();
        sync();
    }

    public int getRedstoneMode() {
        return redstoneMode;
    }

    public void setRedstoneMode(int mode) {
        redstoneMode = Math.max(0, Math.min(2, mode));
        setChanged();
        sync();
    }

    public AutomationHandler getAutomationHandler() {
        return automationHandler;
    }

    public net.neoforged.neoforge.energy.IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public net.neoforged.neoforge.fluids.capability.IFluidHandler getCoolantTank() {
        return coolant;
    }

    public int countPlugin(PluginItem plugin) {
        int count = 0;
        for (int index = PLUGIN_START; index < PLUGIN_END; index++) {
            ItemStack stack = inventory.getStackInSlot(index);
            if (stack.getItem() == plugin) {
                count += stack.getCount();
            }
        }
        return count;
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    long storageRevision() {
        return storageRevision;
    }

    int storedCount(Item item) {
        return storage.getOrDefault(item, 0);
    }

    public Map<Item, Integer> getStorage() {
        return java.util.Collections.unmodifiableMap(storage);
    }

    public int getEnergyStored() {
        return energy.getEnergyStored();
    }

    public int getMaxEnergyStored() {
        return energy.getMaxEnergyStored();
    }

    public int getEnergyTransfer() {
        return (int) Math.round(AppraisalConfig.MACHINE_ENERGY_TRANSFER.get() * pluginStats().transferMultiplier());
    }

    private static int energyCapacity(PluginStats stats) {
        return (int) Math.round(AppraisalConfig.MACHINE_ENERGY_CAPACITY.get() * stats.capacityMultiplier());
    }

    public int getCoolantAmount() {
        return coolant.getFluidAmount();
    }

    public int getCoolantCapacity() {
        return coolant.getCapacity();
    }

    public int outputIssue(int index) {
        WorkPlan plan = lanes[index].plan;
        return plan == null ? 0 : plan.outputIssue();
    }

    public int getRequiredLevel(int index) {
        return lanes[index].requiredLevel;
    }

    public int getProgress(int index) {
        return lanes[index].progress;
    }

    public int getProgressTotal(int index) {
        return lanes[index].duration;
    }

    @Override public int getMachineLevel() {
        return machineLevel + upgrades();
    }

    public boolean hasCoolant() {
        return !coolant.isEmpty();
    }

    public static void registerCapabilities(net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.APPRAISAL_MACHINE.get(), (machine, side) -> machine.automationHandler);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.APPRAISAL_MACHINE.get(), (machine, side) -> machine.energy);
        event.registerBlockEntity(net.neoforged.neoforge.capabilities.Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.APPRAISAL_MACHINE.get(), (machine, side) -> machine.coolant);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("block.appraisal.appraisal_machine");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new AppraisalMachineMenu(containerId, inventory, this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        tag.put("energy", energy.serializeNBT(registries));
        CompoundTag coolantTag = new CompoundTag();
        coolant.writeToNBT(registries, coolantTag);
        tag.put("coolant", coolantTag);
        tag.putInt("machineLevel", machineLevel);
        for (int i = 0; i < faceConfig.length; i++) {
            tag.putInt("face" + i, faceConfig[i]);
        }
        tag.putInt("redstone", redstoneMode);
        tag.putBoolean("autoSplit", autoSplit);
        for (int i = 0; i < MAX_THREADS; i++) {
            String suffix = i == 0 ? "" : "_" + i;
            tag.putInt("progress" + suffix, lanes[i].progress);
            tag.putInt("coolantWorkTicks" + suffix, lanes[i].coolantWorkTicks);
            tag.putInt("progressTotal" + suffix, lanes[i].duration);
        }

        CompoundTag storageTag = new CompoundTag();
        for (Map.Entry<Item, Integer> entry : storage.entrySet()) {
            storageTag.putInt(BuiltInRegistries.ITEM.getKey(entry.getKey()).toString(), entry.getValue());
        }
        tag.put("storage", storageTag);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("inventory")) {
            CompoundTag saved = tag.getCompound("inventory").copy();
            saved.putInt("Size", SLOT_COUNT);
            inventory.deserializeNBT(registries, saved);
        }
        if (tag.contains("energy")) {
            energy.deserializeNBT(registries, tag.get("energy"));
        }
        cachedStats = null;
        sleeping = false;
        inputsDirty = true;
        coolantInfoDirty = true;
        coolantInfoGeneration = -1;
        PluginStats stats = pluginStats();
        // Do not truncate shared capacity before the chunk has finished loading.
        energy.setCapacity(Math.max(energy.getEnergyStored(), energyCapacity(stats)));
        energy.setTransferLimit((int) Math.round(AppraisalConfig.MACHINE_ENERGY_TRANSFER.get() * stats.transferMultiplier()));
        if (tag.contains("coolant")) {
            coolant.readFromNBT(registries, tag.getCompound("coolant"));
        }
        machineLevel = tag.contains("machineLevel") ? tag.getInt("machineLevel") : AppraisalConfig.MACHINE_LEVEL.get();
        for (int i = 0; i < faceConfig.length; i++) {
            faceConfig[i] = tag.getInt("face" + i);
        }
        redstoneMode = tag.getInt("redstone");
        autoSplit = tag.getBoolean("autoSplit");
        for (int i = 0; i < MAX_THREADS; i++) {
            String suffix = i == 0 ? "" : "_" + i;
            Lane lane = lanes[i];
            lane.clearRecipe();
            lane.input = stateOf(inventory.getStackInSlot(inputSlot(i)));
            lane.progress = Math.max(0, tag.getInt("progress" + suffix));
            lane.coolantWorkTicks = Math.max(0, tag.getInt("coolantWorkTicks" + suffix));
            lane.duration = tag.getInt("progressTotal" + suffix);
        }

        storage.clear();
        storageRevision++;
        storageKeys = null;
        CompoundTag storageTag = tag.getCompound("storage");
        for (String key : storageTag.getAllKeys()) {
            Item item = BuiltInRegistries.ITEM.get(ResourceLocation.parse(key));
            if (item != Items.AIR) {
                int amount = storageTag.getInt(key);
                if (amount > 0) {
                    storage.put(item, amount);
                }
            }
        }
    }

    @Override void sharingChanged() { invalidatePlugins(); }
}
