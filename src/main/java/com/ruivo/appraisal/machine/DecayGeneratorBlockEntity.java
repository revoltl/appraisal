package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.AppraisalConfig;

import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.PluginStats;
import com.ruivo.appraisal.recipe.DecayGenerationRecipe;
import com.ruivo.appraisal.registry.ModBlockEntities;
import com.ruivo.appraisal.registry.ModRecipes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;


/**
 * 衰变发电机。中心槽放衰变输入物，四个角放插件。
 *
 * <p>产能只和机器自身有关，输入物只决定衰变时长。能量不接受外部输入，
 * 每 tick 主动向相邻方块推送，推送总量受传输速度限制。</p>
 */
public class DecayGeneratorBlockEntity extends SharingMachine {
    private final SolarGeneration.Panel solarPanel = new SolarGeneration.Panel();

    public static final int SLOT_CENTER = GeneratorPluginInventory.SLOT_CENTER;
    public static final int PLUGIN_START = GeneratorPluginInventory.PLUGIN_START;
    public static final int PLUGIN_COUNT = GeneratorPluginInventory.PLUGIN_COUNT;
    public static final int SLOT_COUNT = GeneratorPluginInventory.SLOT_COUNT;

    public static final int BASE_CAPACITY = 100_000;
    public static final int BASE_TRANSFER = 400;
    public static final int BASE_GENERATION = 200;

    private DecayGenerationRecipe cachedRecipe;
    private Item cachedItem;
    private boolean recipeDirty = true;
    private int recipeEpoch = -1;

    private final GeneratorPluginInventory inventory =
            new GeneratorPluginInventory(() -> 1, this::onInventoryChanged);

    private final GeneratorEnergy energy = new GeneratorEnergy(
            AppraisalConfig.DECAY_GENERATOR_CAPACITY.get(),
            AppraisalConfig.DECAY_GENERATOR_TRANSFER.get());
    private final IItemHandler automation = new IItemHandler() {
        @Override
        public int getSlots() {
            return 1;
        }

        @Override
        public ItemStack getStackInSlot(int slot) {
            return inventory.getStackInSlot(SLOT_CENTER);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (stack.isEmpty() || !isDecayInput(stack)) {
                return stack;
            }
            if (!inventory.getStackInSlot(SLOT_CENTER).isEmpty()) {
                return stack;
            }
            if (!simulate) {
                inventory.setStackInSlot(SLOT_CENTER, stack.copyWithCount(1));
            }
            return stack.getCount() <= 1 ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - 1);
        }

        @Override
        public ItemStack extractItem(int slot, int amount, boolean simulate) {
            ItemStack existing = inventory.getStackInSlot(SLOT_CENTER);
            if (existing.isEmpty() || !isDecayOutput(existing)) {
                return ItemStack.EMPTY;
            }
            return inventory.extractItem(SLOT_CENTER, Math.min(amount, 1), simulate);
        }

        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return isDecayInput(stack);
        }
    };

    private int progress;

    public DecayGeneratorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.DECAY_GENERATOR.get(), pos, state);
    }

    private void onInventoryChanged(int slot) {
        if (slot == SLOT_CENTER) {
            recipeDirty = true;
        }
        setChanged();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (level.isClientSide) {
            return;
        }

        PluginStats stats = pluginStats();
        int targetCapacity = (int) Math.round(
                AppraisalConfig.DECAY_GENERATOR_CAPACITY.get() * stats.capacityMultiplier());
        if (energy.getMaxEnergyStored() != targetCapacity) {
            energy.setCapacity(targetCapacity);
        }
        int transfer = (int) Math.round(
                AppraisalConfig.DECAY_GENERATOR_TRANSFER.get() * stats.transferMultiplier());
        energy.setTransfer(transfer);

        if (GeneratorOutput.isPowered(level, pos)) {
            GeneratorOutput.chargeTools(inventory, PLUGIN_START, SLOT_COUNT, energy, transfer);
            GeneratorOutput.pushEnergy(level, pos, energy, transfer);
            return;
        }

        int solar = solarPanel.generate(stats, level, pos, energy.getMaxEnergyStored() - energy.getEnergyStored());
        energy.addEnergy(solar);

        if (GeneratorOutput.isFull(energy)) {
            GeneratorOutput.chargeTools(inventory, PLUGIN_START, SLOT_COUNT, energy, transfer);
            GeneratorOutput.pushEnergy(level, pos, energy, transfer);
            return;
        }

        DecayGenerationRecipe recipe = findRecipe();
        if (recipe != null) {
            progress++;
            int base = (int) Math.round(
                    AppraisalConfig.DECAY_GENERATOR_GENERATION.get()
                            * stats.generatorEfficiencyMultiplier());
            energy.addEnergy(base);
            if (progress >= recipe.time()) {
                inventory.setStackInSlot(SLOT_CENTER, recipe.output().copy());
                progress = 0;
            }
            setChanged();
        } else if (progress != 0) {
            progress = 0;
            setChanged();
        }

        GeneratorOutput.chargeTools(inventory, PLUGIN_START, SLOT_COUNT, energy, transfer);
        GeneratorOutput.pushEnergy(level, pos, energy, transfer);
    }

    public DecayGenerationRecipe findRecipe() {
        ItemStack stack = inventory.getStackInSlot(SLOT_CENTER);
        if (stack.isEmpty() || level == null) {
            return null;
        }
        Item item = stack.getItem();
        if (recipeDirty || recipeEpoch != RecipeEpoch.current() || cachedItem != item) {
            cachedRecipe = level.getRecipeManager()
                    .getRecipeFor(ModRecipes.DECAY_GENERATION_TYPE.get(), new SingleRecipeInput(stack), level)
                    .map(RecipeHolder::value)
                    .orElse(null);
            cachedItem = item;
            recipeDirty = false;
            recipeEpoch = RecipeEpoch.current();
        }
        return cachedRecipe;
    }

    public boolean isDecayInput(ItemStack stack) {
        if (stack.isEmpty() || level == null) {
            return false;
        }
        return level.getRecipeManager()
                .getRecipeFor(ModRecipes.DECAY_GENERATION_TYPE.get(), new SingleRecipeInput(stack), level)
                .isPresent();
    }

    public boolean isDecayOutput(ItemStack stack) {
        if (stack.isEmpty() || level == null) {
            return false;
        }
        for (RecipeHolder<DecayGenerationRecipe> holder : level.getRecipeManager()
                .getAllRecipesFor(ModRecipes.DECAY_GENERATION_TYPE.get())) {
            if (stack.is(holder.value().output().getItem())) {
                return true;
            }
        }
        return false;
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

    public int getProgress() {
        return progress;
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.DECAY_GENERATOR.get(), (generator, side) -> generator.automation);
        event.registerBlockEntity(Capabilities.EnergyStorage.BLOCK,
                ModBlockEntities.DECAY_GENERATOR.get(), (generator, side) -> generator.energy);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("inventory", inventory.serializeNBT(registries));
        tag.putInt("energy", energy.getEnergyStored());
        tag.putInt("progress", progress);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        if (tag.contains("displayItems")) {
            inventory.deserializeNBT(registries, tag.getCompound("displayItems"));
            return;
        }
        super.loadAdditional(tag, registries);
        inventory.deserializeNBT(registries, tag.getCompound("inventory"));
        inventory.invalidateStats();
        recipeDirty = true;
        recipeEpoch = -1;
        PluginStats stats = pluginStats();
        // Do not truncate shared capacity before the chunk has finished loading.
        energy.setCapacity(Math.max(tag.getInt("energy"), (int) Math.round(
                AppraisalConfig.DECAY_GENERATOR_CAPACITY.get() * stats.capacityMultiplier())));
        energy.setTransfer((int) Math.round(
                AppraisalConfig.DECAY_GENERATOR_TRANSFER.get() * stats.transferMultiplier()));
        energy.setEnergy(tag.getInt("energy"));
        progress = tag.getInt("progress");
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        var tag = new CompoundTag();
        tag.put("displayItems", inventory.serializeNBT(registries));
        return tag;
    }


    @Override void sharingChanged() { inventory.invalidateStats(); }
}
