package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.network.SharingPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.DataSlot;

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
                com.ruivo.appraisal.network.ModNetwork.sendToPlayer(server, new SharingPayload(containerId, current));
                last = current;
            }
        }
    }

    public void receive(PluginSharing.View view) { target.clientView(view); }

    @Override public void removed(Player player) {
        super.removed(player);
        target.clientView(PluginSharing.View.EMPTY);
    }

    // 1.20.1 sends each container field as a signed short. Keep the full int in the menu.
    protected final DataSlot syncInt(DataSlot field) {
        for (int shift : new int[]{0,16}) {
            addDataSlot(new DataSlot() {
                @Override public int get() { return (field.get() >>> shift) & 0xffff; }
                @Override public void set(int part) {
                    field.set((field.get() & ~(0xffff << shift)) | ((part & 0xffff) << shift));
                }
            });
        }
        return field;
    }
}
