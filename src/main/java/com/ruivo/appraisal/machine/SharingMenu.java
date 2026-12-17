package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.network.SharingPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.PacketDistributor;

/** The shared grid is a read-only projection, never part of the slot list. */
public abstract class SharingMenu extends AbstractContainerMenu {
    public static final int PAGE_SHARE = 3;

    private final SharingMachine target;
    private final Player viewer;
    private PluginSharing.View last;

    protected SharingMenu(MenuType<?> type, int id, SharingMachine target, Player viewer) {
        super(type, id);
        this.target = target;
        this.viewer = viewer;
    }

    public abstract boolean sharingPage();
    public abstract net.minecraft.world.item.ItemStack getPluginStack(int index);
    public PluginSharing.View view() { return target.sharingView(); }

    @Override public void broadcastChanges() {
        super.broadcastChanges();
        if (viewer instanceof ServerPlayer server && server.containerMenu == this) {
            var current = view();
            if (current != last) {
                PacketDistributor.sendToPlayer(server, new SharingPayload(containerId, current));
                last = current;
            }
        }
    }

    public void receive(PluginSharing.View view) { target.clientView(view); }

    @Override public void removed(Player player) {
        super.removed(player);
        target.clientView(PluginSharing.View.EMPTY);
    }
}
