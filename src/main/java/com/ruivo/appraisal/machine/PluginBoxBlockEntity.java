package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.AppraisalConfig;
import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.PluginStats;
import com.ruivo.appraisal.registry.ModBlockEntities;
import com.ruivo.appraisal.registry.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.ItemStackHandler;

import java.util.ArrayList;
import java.util.List;

public final class PluginBoxBlockEntity extends SharingMachine implements MenuProvider {
    public static final int TOOLS = 4;
    public static final int SLOTS = TOOLS + 9;
    private final SolarGeneration.Panel panel = new SolarGeneration.Panel();
    private final List<Direction> neighbors = new ArrayList<>(6);
    private PluginStats stats = PluginStats.EMPTY;
    private int firstTool;
    private int firstFace;
    private final PowerPort port = new PowerPort();

    final ItemStackHandler inventory = new ItemStackHandler(SLOTS) {
        @Override
        public int getSlotLimit(int slot) {
            return slot < TOOLS ? 1 : super.getSlotLimit(slot);
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            if (slot < TOOLS) {
                IEnergyStorage tool = stack.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ENERGY).orElse(null);
                return tool != null && tool.canReceive();
            }
            return stack.getItem() instanceof PluginItem && stack.is(ModTags.Items.PLUGINS);
        }

        @Override
        protected void onContentsChanged(int slot) {
            slotChanged(slot);
        }
    };

    public PluginBoxBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PLUGIN_BOX.get(), pos, state);
    }

    private final Ports ports = new Ports();

    @Override public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(
            net.minecraftforge.common.capabilities.Capability<T> cap, net.minecraft.core.Direction face) {
        if (!isRemoved()) {
            if (cap == net.minecraftforge.common.capabilities.ForgeCapabilities.ENERGY) return ports.expose(cap, port);
        }
        return super.getCapability(cap, face);
    }

    @Override public void invalidateCaps() {
        super.invalidateCaps();
        ports.invalidate();
    }

    int installed(PluginItem plugin) {
        int count = 0;
        for (int i = TOOLS; i < SLOTS; ++i) {
            ItemStack stack = inventory.getStackInSlot(i);
            if (stack.is(plugin)) count += stack.getCount();
        }
        return count;
    }

    void slotChanged(int slot) {
        if (slot >= TOOLS) {
            refreshPlugins();
            port.updateLimits();
            if (sharing != null) sharing.boxChanged(worldPosition);
        }
        setChanged();
    }

    private void refreshPlugins() {
        List<ItemStack> plugins = new ArrayList<>(SLOTS - TOOLS);
        for (int i = TOOLS; i < SLOTS; ++i) plugins.add(inventory.getStackInSlot(i));
        stats = aggregatePlugins(plugins);
    }

    public PluginStats pluginStats() { return stats; }
    public int energy() { return port.stored; }
    public int capacity() {
        return (int)net.minecraft.util.Mth.clamp(Math.round(AppraisalConfig.PLUGIN_BOX_CAPACITY.get() * stats.capacityMultiplier()),
                1, Integer.MAX_VALUE);
    }
    public int transfer() {
        return (int)net.minecraft.util.Mth.clamp(Math.round(AppraisalConfig.PLUGIN_BOX_TRANSFER.get() * stats.transferMultiplier()),
                0, Integer.MAX_VALUE);
    }

    public void tick(Level level, BlockPos pos, BlockState state) {
        if (!(level instanceof ServerLevel server)) return;
        port.beginTick();
        int generated = panel.generate(stats, level, pos, port.maxStored - port.stored);
        if (generated > 0) {
            port.stored += generated;
            setChanged();
        }
        if (port.available() <= 0) return;
        chargeTools(port.available(), false);
        if (port.available() <= 0) return;
        if (neighbors.isEmpty()) {
            for (Direction face : Direction.values()) {
                neighbors.add(face);
            }
        }
        int nextFace = firstFace;
        for (int i = 0; i < neighbors.size() && port.available() > 0; ++i) {
            Direction face = neighbors.get((firstFace + i) % neighbors.size());
            IEnergyStorage target = Ports.find(server, net.minecraftforge.common.capabilities.ForgeCapabilities.ENERGY, pos.relative(face), face.getOpposite());
            // 相邻的两个插件盒不互相回灌。
            if (target != null && !(target instanceof PowerPort) && target.canReceive()) {
                int offered = port.available();
                int accepted = net.minecraft.util.Mth.clamp(target.receiveEnergy(offered, false), 0, offered);
                if (accepted > 0) {
                    port.spend(accepted);
                    nextFace = (firstFace + i + 1) % neighbors.size();
                }
            }
        }
        firstFace = nextFace;
    }

    /** 外部先抽电时，模拟工具本刻能接收的电量并为它们留出额度。 */
    private int chargeTools(int remaining, boolean simulate) {
        int nextTool = firstTool;
        for (int i = 0; i < TOOLS && remaining > 0; ++i) {
            ItemStack stack = inventory.getStackInSlot((firstTool + i) % TOOLS);
            if (stack.isEmpty()) continue;
            IEnergyStorage tool = stack.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ENERGY).orElse(null);
            if (tool == null || !tool.canReceive()) continue;
            int accepted = net.minecraft.util.Mth.clamp(tool.receiveEnergy(remaining, simulate), 0, remaining);
            if (!simulate && accepted > 0) {
                port.spend(accepted);
                nextTool = (firstTool + i + 1) % TOOLS;
            }
            remaining -= accepted;
        }
        firstTool = nextTool;
        return remaining;
    }

    private final class PowerPort implements IEnergyStorage {
        private long tick = Long.MIN_VALUE;
        private int stored, received, sent;
        private int maxStored, rate;

        void updateLimits() {
            maxStored = capacity();
            rate = transfer();
            stored = Math.min(stored, maxStored);
        }

        void beginTick() {
            long now = level == null ? 0 : level.getGameTime();
            if (tick != now) {
                tick = now;
                received = sent = 0;
                updateLimits();
            }
        }

        int available() {
            return Math.max(0, Math.min(stored, rate - sent));
        }

        void spend(int amount) {
            sent += amount;
            stored -= amount;
            setChanged();
        }

        @Override
        public int receiveEnergy(int amount, boolean simulate) {
            beginTick();
            int accepted = Math.max(0, Math.min(amount, Math.min(maxStored - stored, rate - received)));
            if (!simulate && accepted > 0) {
                received += accepted;
                stored += accepted;
                setChanged();
            }
            return accepted;
        }

        @Override
        public int extractEnergy(int amount, boolean simulate) {
            beginTick();
            if (amount <= 0 || available() == 0) return 0;
            int exported = Math.min(amount, chargeTools(available(), true));
            if (!simulate && exported > 0) spend(exported);
            return exported;
        }

        @Override public int getEnergyStored() { return stored; }
        @Override public int getMaxEnergyStored() { return capacity(); }
        @Override public boolean canExtract() { return true; }
        @Override public boolean canReceive() { return true; }
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("inventory", inventory.serializeNBT());
        tag.putInt("energy", energy());
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        inventory.deserializeNBT(tag.getCompound("inventory"));
        refreshPlugins();
        port.updateLimits();
        // The tower may load after this box. Final capacity applies on the first server tick.
        port.stored = Math.max(0, tag.getInt("energy"));
        port.maxStored = Math.max(port.maxStored, port.stored);
    }

    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override
    public PluginBoxMenu createMenu(int id, Inventory inventory, Player player) {
        return new PluginBoxMenu(id, inventory, this);
    }

    @Override void sharingChanged() { refreshPlugins(); }
}
