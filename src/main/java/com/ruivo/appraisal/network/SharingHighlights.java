package com.ruivo.appraisal.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import java.util.Map;

public record SharingHighlights(BlockPos origin, Map<BlockPos, Integer> colors) {
    static void write(SharingHighlights value,FriendlyByteBuf buf) {
                buf.writeBlockPos(value.origin);
                buf.writeMap(value.colors, (b,p) -> b.writeBlockPos(p), (b,c) -> b.writeInt(c));
            }
    static SharingHighlights read(FriendlyByteBuf buf){
        return new SharingHighlights(buf.readBlockPos(), buf.readMap(b -> b.readBlockPos(), b -> b.readInt()));
    }
}
