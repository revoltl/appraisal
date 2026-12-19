package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class SharingTowerBlockEntity extends BlockEntity {
    private PluginSharing network;
    private PluginSharing.State status = PluginSharing.State.OFF;
    private boolean powered;

    public SharingTowerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.SHARING_TOWER.get(), pos, state);
    }

    @Override public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) {
            powered = level.hasNeighborSignal(worldPosition);
            network = SharingIndex.at(server, worldPosition);
            network.join(this);
        }
    }

    private void detach(boolean unloading) {
        if (network != null) network.leave(this, unloading);
        network = null;
    }

    @Override public void setRemoved() { detach(false); super.setRemoved(); }
    @Override public void onChunkUnloaded() { detach(true); super.onChunkUnloaded(); }

    PluginBoxBlockEntity box() {
        return level != null && level.getBlockEntity(worldPosition.below()) instanceof PluginBoxBlockEntity box
                && !box.isRemoved() ? box : null;
    }

    boolean enabled() { return !powered && box() != null; }
    PluginSharing network() { return network; }
    public PluginSharing.State status() { return status; }

    void updatePower() {
        if (network != null && powered != level.hasNeighborSignal(worldPosition)) {
            powered = !powered;
            network.rebuild();
        }
    }

    void setStatus(PluginSharing.State value) {
        if (status == value) return;
        status = value;
        level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
    }

    @Override public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override public CompoundTag getUpdateTag() {
        var tag = new CompoundTag();
        tag.putInt("sharing", status.ordinal());
        return tag;
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        if (tag.contains("sharing")) {
            var states = PluginSharing.State.values();
            status = states[net.minecraft.util.Mth.clamp(tag.getInt("sharing"), 0, states.length - 1)];
        }
    }
    @Override public net.minecraft.world.phys.AABB getRenderBoundingBox() {
        return new net.minecraft.world.phys.AABB(getBlockPos()).inflate(0,0.25,0);
    }
}
