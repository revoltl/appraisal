package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.AppraisalConfig;
import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.PluginStats;
import com.ruivo.appraisal.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;


/**
 * 熔岩发电机。热流体只进不出，冷却液罐复用冷却系统。
 *
 * <p>中心槽是石头专用输出槽，不接收物品。四角插件槽不暴露给自动化。</p>
 */
public class LavaGeneratorBlockEntity extends SharingMachine {
    private final SolarGeneration.Panel solarPanel = new SolarGeneration.Panel();

    public static final int SLOT_CENTER = GeneratorPluginInventory.SLOT_CENTER;
    public static final int PLUGIN_START = GeneratorPluginInventory.PLUGIN_START;
    public static final int PLUGIN_COUNT = GeneratorPluginInventory.PLUGIN_COUNT;
    public static final int SLOT_COUNT = GeneratorPluginInventory.SLOT_COUNT;

    public static final int HOT_CAPACITY = 8_000;
    public static final int COOLANT_CAPACITY = 8_000;
    public static final int HOT_PER_TICK = 1;
    public static final int HOT_PULL_PER_TICK = 1_000;
    private static final int STONE_DISPLAY_MAX = 64;

    private final GeneratorEnergy energy = new GeneratorEnergy(
            AppraisalConfig.LAVA_GENERATOR_CAPACITY.get(),
            AppraisalConfig.LAVA_GENERATOR_TRANSFER.get());

    private CoolantSystem.Info coolantInfo = CoolantSystem.INVALID;
    private boolean coolantInfoDirty = true;
    private int coolantInfoGeneration = -1;
    private int stoneProgress;
    private int storedStone;
    private boolean working;
    private boolean fluidSyncDirty;

    private final GeneratorPluginInventory inventory =
            new GeneratorPluginInventory(() -> STONE_DISPLAY_MAX, this::onInventoryChanged);

    private final FluidTank hot = new FluidTank(HOT_CAPACITY) {
        @Override
        public boolean isFluidValid(FluidStack stack) {
            return stack.getFluid().isSame(Fluids.LAVA);
        }

        @Override
        protected void onContentsChanged() {
            setChanged();
            fluidSyncDirty = true;
        }
    };

    private final FluidTank coolant = new FluidTank(COOLANT_CAPACITY) {
        @Override
        protected void onContentsChanged() {
            setChanged();
            coolantInfoDirty = true;
            fluidSyncDirty = true;
        }
    };

    /**
     * 外部看到的两个罐。熔岩进入热罐，其他流体进入冷却罐。
     * 热罐抽取永远返回空，冷却罐可以正常抽出。
     */
    private final IFluidHandler fluids = new IFluidHandler() {
        @Override
        public int getTanks() {
            return 2;
        }

        @Override
        public FluidStack getFluidInTank(int tank) {
            return tank == 0 ? hot.getFluid() : coolant.getFluid();
        }

        @Override
        public int getTankCapacity(int tank) {
            return tank == 0 ? HOT_CAPACITY : COOLANT_CAPACITY;
        }

        @Override
        public boolean isFluidValid(int tank, FluidStack stack) {
            return tank == 0 ? stack.getFluid().isSame(Fluids.LAVA) : true;
        }

        @Override
        public int fill(FluidStack resource, FluidAction action) {
            if (resource.isEmpty()) {
                return 0;
            }
            if (resource.getFluid().isSame(Fluids.LAVA)) {
                return hot.fill(resource, action);
            }
            return coolant.fill(resource, action);
        }

        @Override
        public FluidStack drain(FluidStack resource, FluidAction action) {
            if (resource.isEmpty() || resource.getFluid().isSame(Fluids.LAVA)) {
                return FluidStack.EMPTY;
            }
            return coolant.drain(resource, action);
        }

        @Override
        public FluidStack drain(int maxDrain, FluidAction action) {
            return coolant.drain(maxDrain, action);
        }
    };

    private final IItemHandler automation = new IItemHandler() {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            if (storedStone <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = new ItemStack(Items.STONE, storedStone);
            return stack;
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            return stack;
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            return extractStone(amount, simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return stoneCapacity();
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return false;
        }
    };

    public LavaGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.LAVA_GENERATOR.get(), pos, state);
    }

    private void onInventoryChanged(int slot) {
        setChanged();
        sync();
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) {
            return;
        }
        updateLit();

        PluginStats stats = pluginStats();
        int targetCapacity = (int) Math.round(
                AppraisalConfig.LAVA_GENERATOR_CAPACITY.get() * stats.capacityMultiplier());
        if (energy.getMaxEnergyStored() != targetCapacity) {
            energy.setCapacity(targetCapacity);
        }
        int transfer = (int) Math.round(
                AppraisalConfig.LAVA_GENERATOR_TRANSFER.get() * stats.transferMultiplier());
        energy.setTransfer(transfer);

        if (GeneratorOutput.isPowered(level, pos)) {
            setWorking(false);
            GeneratorOutput.chargeTools(inventory, PLUGIN_START, SLOT_COUNT, energy, transfer);
            GeneratorOutput.pushEnergy(level, pos, energy, transfer);
            return;
        }

        energy.addEnergy(solarPanel.generate(stats, level, pos, energy.getMaxEnergyStored() - energy.getEnergyStored()));

        pullHotLava();
        if (coolantInfoDirty || coolantInfoGeneration != CoolantSystem.generation()) {
            coolantInfo = CoolantSystem.resolve(level, coolant.getFluid());
            coolantInfoDirty = false;
            coolantInfoGeneration = CoolantSystem.generation();
        }

        int interval = CoolantSystem.interval();
        boolean coolantTick = level.getGameTime() % interval == 0;
        int coolantCost = stats.coolantFraction() > 0.0D
                ? CoolantSystem.expectedPerInterval(coolant, stats, coolantInfo)
                : 0;
        boolean coolantReady = stats.coolantFraction() <= 0.0D
                || (coolantInfo.valid()
                && (!coolantTick || coolantCost <= 0 || coolant.getFluidAmount() >= coolantCost));
        int stoneCost = stoneCost();
        boolean outputBlocked = stoneCost > 0
                && !canStoreStone(stats)
                && !stats.voidEnabled();
        boolean energyFull = GeneratorOutput.isFull(energy);
        boolean canRun = hot.getFluidAmount() >= HOT_PER_TICK
                && coolantReady
                && !outputBlocked
                && !energyFull;

        if (canRun) {
            hot.drain(HOT_PER_TICK, IFluidHandler.FluidAction.EXECUTE);
            int generation = (int) Math.round(
                    AppraisalConfig.LAVA_GENERATOR_GENERATION.get()
                            * stats.generatorEfficiencyMultiplier());
            energy.addEnergy(generation);
            setWorking(true);

            if (coolantTick && stats.coolantFraction() > 0.0D && coolantCost > 0) {
                int consumed = CoolantSystem.consume(coolant, stats, coolantInfo);
                if (consumed > 0) {
                    addCoolantStone(consumed, stoneCost, stats);
                }
            }
        } else {
            setWorking(false);
        }

        GeneratorOutput.chargeTools(inventory, PLUGIN_START, SLOT_COUNT, energy, transfer);
        GeneratorOutput.pushEnergy(level, pos, energy, transfer);
        updateLit();
        if (fluidSyncDirty && level.getGameTime() % 10 == 0) {
            fluidSyncDirty = false;
            sync();
        }
    }

    private void updateLit() {
        boolean lit = hot.getFluidAmount() > 0;
        BlockState state = getBlockState();
        if (state.hasProperty(LavaGeneratorBlock.LIT)
                && state.getValue(LavaGeneratorBlock.LIT) != lit) {
            level.setBlock(worldPosition, state.setValue(LavaGeneratorBlock.LIT, lit),
                    Block.UPDATE_ALL);
        }
    }

    private void pullHotLava() {
        int space = hot.getCapacity() - hot.getFluidAmount();
        if (space <= 0) {
            return;
        }
        for (Direction direction : Direction.values()) {
            if (space <= 0) {
                return;
            }
            IFluidHandler source = level.getCapability(Capabilities.FluidHandler.BLOCK,
                    worldPosition.relative(direction), direction.getOpposite());
            if (source == null) {
                continue;
            }
            FluidStack request = new FluidStack(Fluids.LAVA, Math.min(HOT_PULL_PER_TICK, space));
            FluidStack simulated = source.drain(request, IFluidHandler.FluidAction.SIMULATE);
            if (simulated.isEmpty()) {
                continue;
            }
            int accepted = hot.fill(simulated, IFluidHandler.FluidAction.SIMULATE);
            if (accepted <= 0) {
                continue;
            }
            FluidStack drained = source.drain(new FluidStack(Fluids.LAVA, accepted),
                    IFluidHandler.FluidAction.EXECUTE);
            if (!drained.isEmpty()) {
                int filled = hot.fill(drained, IFluidHandler.FluidAction.EXECUTE);
                space -= filled;
            }
        }
    }

    private void addCoolantStone(int consumed, int cost, PluginStats stats) {
        if (cost <= 0) {
            return;
        }
        stoneProgress += consumed;
        while (stoneProgress >= cost) {
            if (canStoreStone(stats)) {
                insertStone();
                stoneProgress -= cost;
            } else if (stats.voidEnabled()) {
                stoneProgress = 0;
                return;
            } else {
                return;
            }
        }
        setChanged();
    }

    private boolean canStoreStone(PluginStats stats) {
        return storedStone < stoneCapacity(stats);
    }

    private void insertStone() {
        if (storedStone >= stoneCapacity()) {
            return;
        }
        storedStone++;
        updateStoneDisplay();
        setChanged();
    }

    private void updateStoneDisplay() {
        int count = Math.min(storedStone, STONE_DISPLAY_MAX);
        if (count <= 0) {
            inventory.setStackInSlot(SLOT_CENTER, ItemStack.EMPTY);
            return;
        }
        ItemStack display = new ItemStack(Items.STONE, count);
        inventory.setStackInSlot(SLOT_CENTER, display);
    }

    /**
     * 从逻辑石头缓存中取出，单次最多返回一组，避免把超过 99 的数量塞进 ItemStack。
     */
    public ItemStack extractStone(int amount, boolean simulate) {
        int count = Math.min(Math.min(amount, storedStone), STONE_DISPLAY_MAX);
        if (count <= 0) {
            return ItemStack.EMPTY;
        }
        if (!simulate) {
            storedStone -= count;
            updateStoneDisplay();
            setChanged();
            sync();
        }
        return new ItemStack(Items.STONE, count);
    }

    private int stoneCost() {
        if (!coolantInfo.valid() || pluginStats().coolantFraction() <= 0.0D) {
            return 0;
        }
        return Math.max(1, (int) Math.ceil(
                AppraisalConfig.LAVA_GENERATOR_STONE_MB.get() / coolantInfo.efficiency()));
    }

    private int stoneCapacity() {
        return stoneCapacity(pluginStats());
    }

    private int stoneCapacity(PluginStats stats) {
        long capacity = Math.round(64.0D * stats.stackMultiplier());
        return (int) Math.max(1L, Math.min(Integer.MAX_VALUE, capacity));
    }

    private void setWorking(boolean value) {
        if (working != value) {
            working = value;
            setChanged();
            sync();
        }
    }

    private void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public PluginStats pluginStats() {
        return inventory.pluginStats(this);
    }

    public int countPlugin(PluginItem plugin) {
        return inventory.countPlugin(plugin);
    }

    public ItemStackHandler getInventory() {
        return inventory;
    }

    public GeneratorPluginInventory pluginInventory() {
        return inventory;
    }

    public IEnergyStorage getEnergy() {
        return energy;
    }

    public boolean isWorking() {
        return working;
    }

    public int getStoneProgress() {
        return stoneProgress;
    }

    public FluidStack getHotFluid() {
        return hot.getFluid();
    }

    public FluidStack getCoolantFluid() {
        return coolant.getFluid();
    }

    public int getHotAmount() {
        return hot.getFluidAmount();
    }

    public int getCoolantAmount() {
        return coolant.getFluidAmount();
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.LAVA_GENERATOR.get(), (generator, side) -> generator.automation);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.LAVA_GENERATOR.get(), (generator, side) -> generator.energy);
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.LAVA_GENERATOR.get(), (generator, side) -> generator.fluids);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        inventory.clampSlot(SLOT_CENTER, STONE_DISPLAY_MAX);
        tag.put("inventory", inventory.serializeNBT(registries));
        tag.putInt("storedStone", storedStone);
        tag.putInt("energy", energy.getEnergyStored());
        CompoundTag hotTag = new CompoundTag();
        hot.writeToNBT(registries, hotTag);
        tag.put("hot", hotTag);
        CompoundTag coolantTag = new CompoundTag();
        coolant.writeToNBT(registries, coolantTag);
        tag.put("coolant", coolantTag);
        tag.putInt("stoneProgress", stoneProgress);
        tag.putBoolean("working", working);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        if (tag.contains("displayItems")) {
            inventory.deserializeNBT(registries, tag.getCompound("displayItems"));
            hot.readFromNBT(registries, tag.getCompound("hot"));
            coolant.readFromNBT(registries, tag.getCompound("coolant"));
            working = tag.getBoolean("working");
            return;
        }
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        inventory.clampSlot(SLOT_CENTER, STONE_DISPLAY_MAX);
        storedStone = tag.contains("storedStone")
                ? tag.getInt("storedStone")
                : inventory.getStackInSlot(SLOT_CENTER).getCount();
        updateStoneDisplay();
        inventory.invalidateStats();
        coolantInfoDirty = true;
        coolantInfoGeneration = -1;
        PluginStats stats = pluginStats();
        // Do not truncate shared capacity before the chunk has finished loading.
        energy.setCapacity(Math.max(tag.getInt("energy"), (int) Math.round(
                AppraisalConfig.LAVA_GENERATOR_CAPACITY.get() * stats.capacityMultiplier())));
        energy.setTransfer((int) Math.round(
                AppraisalConfig.LAVA_GENERATOR_TRANSFER.get() * stats.transferMultiplier()));
        energy.setEnergy(tag.getInt("energy"));
        hot.readFromNBT(registries, tag.getCompound("hot"));
        coolant.readFromNBT(registries, tag.getCompound("coolant"));
        stoneProgress = tag.getInt("stoneProgress");
        working = tag.getBoolean("working");
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        tag.put("displayItems", inventory.serializeNBT(registries));
        var hotTag = new CompoundTag();
        hot.writeToNBT(registries, hotTag);
        tag.put("hot", hotTag);
        var coolantTag = new CompoundTag();
        coolant.writeToNBT(registries, coolantTag);
        tag.put("coolant", coolantTag);
        tag.putBoolean("working", working);
        return tag;
    }

    @Override void sharingChanged() { inventory.invalidateStats(); }
}
