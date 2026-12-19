package com.ruivo.appraisal.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.items.ItemStackHandler;

/**
 * 发电机共用的能量输出、满电判断和红石判断。
 */
public final class GeneratorOutput {

    private GeneratorOutput() {
    }

    public static boolean isFull(GeneratorEnergy energy) {
        return energy.getEnergyStored() >= energy.getMaxEnergyStored();
    }

    public static boolean isPowered(Level level, BlockPos pos) {
        return level.hasNeighborSignal(pos);
    }

    public static void chargeTools(ItemStackHandler inventory, int pluginStart, int slotCount,
                                   GeneratorEnergy energy, int budget) {
        for (int index = pluginStart; index < slotCount; index++) {
            if (budget <= 0 || energy.getEnergyStored() <= 0) {
                return;
            }
            ItemStack stack = inventory.getStackInSlot(index);
            if (stack.isEmpty()) {
                continue;
            }
            IEnergyStorage tool = stack.getCapability(net.minecraftforge.common.capabilities.ForgeCapabilities.ENERGY).orElse(null);
            if (tool == null || !tool.canReceive()) {
                continue;
            }
            int available = Math.min(budget, energy.getEnergyStored());
            int accepted = tool.receiveEnergy(available, true);
            if (accepted <= 0) {
                continue;
            }
            int extracted = energy.extractEnergy(accepted, false);
            if (extracted > 0) {
                tool.receiveEnergy(extracted, false);
                inventory.setStackInSlot(index, stack);
                budget -= extracted;
            }
        }
    }

    public static void pushEnergy(Level level, BlockPos pos, GeneratorEnergy energy, int budget) {
        for (Direction direction : Direction.values()) {
            if (budget <= 0 || energy.getEnergyStored() <= 0) {
                return;
            }
            IEnergyStorage target = Ports.find(level,net.minecraftforge.common.capabilities.ForgeCapabilities.ENERGY,
                    pos.relative(direction), direction.getOpposite());
            if (target == null || !target.canReceive()) {
                continue;
            }
            int available = Math.min(budget, energy.getEnergyStored());
            int accepted = target.receiveEnergy(available, true);
            if (accepted <= 0) {
                continue;
            }
            int extracted = energy.extractEnergy(accepted, false);
            if (extracted > 0) {
                target.receiveEnergy(extracted, false);
                budget -= extracted;
            }
        }
    }
}
