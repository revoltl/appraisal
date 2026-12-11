package com.ruivo.appraisal.machine;

import net.neoforged.neoforge.energy.EnergyStorage;

/**
 * 发电机的能量存储。只允许内部写入和外部抽取，外部不能反向充电。
 */
public class GeneratorEnergy extends EnergyStorage {

    public GeneratorEnergy(int capacity, int maxExtract) {
        super(capacity, 0, maxExtract, 0);
    }

    @Override
    public int receiveEnergy(int maxReceive, boolean simulate) {
        return 0;
    }

    @Override
    public boolean canReceive() {
        return false;
    }

    public void addEnergy(int amount) {
        if (amount <= 0) {
            return;
        }
        energy = Math.min(capacity, energy + amount);
    }

    public void setEnergy(int value) {
        energy = Math.max(0, Math.min(capacity, value));
    }

    public void setCapacity(int value) {
        capacity = Math.max(1, value);
        if (energy > capacity) {
            energy = capacity;
        }
    }

    public void setTransfer(int value) {
        maxExtract = Math.max(1, value);
    }
}
