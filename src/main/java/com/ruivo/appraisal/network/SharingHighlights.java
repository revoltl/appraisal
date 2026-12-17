package com.ruivo.appraisal.network;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import java.util.Map;

public record SharingHighlights(BlockPos origin, Map<BlockPos, Integer> colors) implements CustomPacketPayload {
    public static final Type<SharingHighlights> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("appraisal", "sharing_highlights"));
    public static final StreamCodec<FriendlyByteBuf, SharingHighlights> CODEC = StreamCodec.of(
            (buf, value) -> {
                buf.writeBlockPos(value.origin);
                buf.writeMap(value.colors, (b,p) -> b.writeBlockPos(p), (b,c) -> b.writeInt(c));
            }, buf -> new SharingHighlights(buf.readBlockPos(), buf.readMap(b -> b.readBlockPos(), b -> b.readInt())));
    @Override public Type<?> type() { return TYPE; }
}
