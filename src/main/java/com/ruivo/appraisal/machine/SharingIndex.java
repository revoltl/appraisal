package com.ruivo.appraisal.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.level.ChunkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import java.util.*;

@Mod.EventBusSubscriber(modid="appraisal")
public final class SharingIndex {
    private static final Map<Level, SharingIndex> LEVELS = new IdentityHashMap<>();
    private final Map<Long,PluginSharing> chunks = new HashMap<>();
    private final Set<PluginSharing> active = new HashSet<>();
    static PluginSharing at(Level level, BlockPos pos) {
        return LEVELS.computeIfAbsent(level,l->new SharingIndex()).chunks
                .computeIfAbsent(ChunkPos.asLong(pos), k->new PluginSharing());
    }
    static Set<PluginSharing> active(Level level) {
        return LEVELS.computeIfAbsent(level,l->new SharingIndex()).active;
    }
    @SubscribeEvent public static void unload(ChunkEvent.Unload event) {
        if (event.getLevel().isClientSide()) return;
        var index = LEVELS.get(event.getLevel());
        if (index != null) index.active.remove(index.chunks.remove(event.getChunk().getPos().toLong()));
    }
    @SubscribeEvent public static void close(LevelEvent.Unload event) {
        if (!event.getLevel().isClientSide()) LEVELS.remove(event.getLevel());
    }
}
