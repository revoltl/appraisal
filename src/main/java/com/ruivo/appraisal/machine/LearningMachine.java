package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.experience.ExperienceRules;
import net.minecraft.core.BlockPos;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Learned levels belong to the machine, independently of its plugins and configured base. */
public abstract class LearningMachine extends SharingMachine {
    private int experience;
    private int upgrades;

    protected LearningMachine(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public final int experience() { return experience; }
    public final int upgrades() { return upgrades; }
    public abstract int getMachineLevel();
    abstract void invalidatePlugins();

    // Both completion paths already mark the chunk dirty.
    final void learn(int amount) {
        if (amount > 0) experience = (int) Math.min(Integer.MAX_VALUE, (long) experience + amount);
    }

    final boolean upgrade() {
        int cost = ExperienceRules.upgradeCost(upgrades);
        if (cost == 0 || experience < cost) return false;
        experience -= cost;
        upgrades++;
        invalidatePlugins();
        setChanged();
        return true;
    }

    final int withdraw(int requested) {
        int amount = net.minecraft.util.Mth.clamp(requested, 0, experience);
        if (amount > 0) {
            experience -= amount;
            setChanged();
        }
        return amount;
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.putInt("learningXp", experience);
        tag.putInt("learningLevels", upgrades);
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        experience = Math.max(0, tag.getInt("learningXp"));
        upgrades = net.minecraft.util.Mth.clamp(tag.getInt("learningLevels"), 0, ExperienceRules.MAX_UPGRADES);
    }
}
