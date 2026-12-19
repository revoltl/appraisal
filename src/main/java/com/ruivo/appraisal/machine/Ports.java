package com.ruivo.appraisal.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.util.LazyOptional;
import java.util.IdentityHashMap;

final class Ports {
    private final IdentityHashMap<Capability<?>,LazyOptional<?>> handles=new IdentityHashMap<>();
    <T> LazyOptional<T> expose(Capability<T> cap,Object port) {
        return handles.computeIfAbsent(cap,k->LazyOptional.of(()->port)).cast();
    }
    void invalidate(){
        var old=java.util.List.copyOf(handles.values());
        handles.clear();
        old.forEach(LazyOptional::invalidate);
    }
    static <T> T find(Level level,Capability<T> capability,BlockPos pos,Direction side){
        var target=level.hasChunkAt(pos)?level.getBlockEntity(pos):null;
        return target==null?null:target.getCapability(capability,side).orElse(null);
    }
}
