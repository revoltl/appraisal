package com.ruivo.appraisal.network;

import com.ruivo.appraisal.machine.PluginSharing;

import com.ruivo.appraisal.plugin.PluginItem;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.Item;
import java.util.ArrayList;
import java.util.List;

/** Only the icon id and effective counts travel over the wire. No model components. */
public record SharingPayload(int menuId, PluginSharing.View view) {
    static void write(SharingPayload value,FriendlyByteBuf buf) {
                buf.writeVarInt(value.menuId);
                buf.writeCollection(value.view.pages(), (b, page) -> {
                    b.writeBlockPos(page.pos());
                    b.writeEnum(page.state());
                    for (var cell : page.cells()) {
                        b.writeVarInt(Item.getId(cell.item()));
                        if (cell.item() == null) continue;
                        b.writeVarInt(cell.count());
                        b.writeVarInt(cell.local());
                        b.writeVarInt(cell.applied());
                        b.writeEnum(cell.result());
                    }
                });
            }
    static SharingPayload read(FriendlyByteBuf buf){
        return new SharingPayload(buf.readVarInt(), new PluginSharing.View(buf.readList(b -> {
                var pos = b.readBlockPos();
                var state = b.readEnum(PluginSharing.State.class);
                var cells = new ArrayList<PluginSharing.Cell>(9);
                for (int i = 0; i < 9; i++) {
                    int id = b.readVarInt();
                    cells.add(id == 0 ? new PluginSharing.Cell(null, 0, 0, 0, PluginSharing.Result.EXCLUDED)
                            : new PluginSharing.Cell((PluginItem) Item.byId(id), b.readVarInt(), b.readVarInt(),
                                    b.readVarInt(), b.readEnum(PluginSharing.Result.class)));
                }
                return new PluginSharing.Page(pos, state, List.copyOf(cells));
            })));
    }
}
