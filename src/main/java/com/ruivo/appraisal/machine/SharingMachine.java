package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.plugin.PluginStats;
import com.ruivo.appraisal.registry.ModAttachments;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import java.util.List;

/** The view and aggregate are rebuilt together, including after local inventory changes. */
public abstract class SharingMachine extends BlockEntity {
    protected PluginSharing sharing;
    private PluginSharing.View view = PluginSharing.View.EMPTY;

    protected SharingMachine(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public abstract PluginStats pluginStats();
    abstract void sharingChanged();

    @Override public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel server) {
            sharing = server.getChunkAt(worldPosition).getData(ModAttachments.SHARING);
            sharing.join(this);
        }
    }

    private void detach() {
        if (sharing != null) sharing.leave(this);
        sharing = null;
    }

    @Override public void setRemoved() { detach(); super.setRemoved(); }
    @Override public void onChunkUnloaded() { detach(); super.onChunkUnloaded(); }

    protected PluginStats aggregatePlugins(List<ItemStack> local) {
        if (sharing != null) view = sharing.resolve(this, local);
        return view.aggregate(local);
    }

    public PluginSharing.View sharingView() {
        pluginStats();
        return view;
    }

    void clientView(PluginSharing.View value) {
        if (level != null && level.isClientSide) {
            view = value;
            sharingChanged();
        }
    }
}
