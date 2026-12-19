package com.ruivo.appraisal.registry;

import com.mojang.serialization.Codec;
import com.ruivo.appraisal.training.TrainingResults;
import net.minecraft.nbt.NbtOps;
import net.minecraft.world.item.ItemStack;
import java.util.List;

/** Typed keys in the Forge stack tag. Empty reads never mutate a stack. */
public final class StackData<T> {
    private final String name;
    private final Codec<T> codec;
    private final T fallback;
    private record Decoded<T>(net.minecraft.nbt.Tag data,T value) {}
    // Only the most recent complex payload per game thread. FE changes do not invalidate plugin data.
    private final ThreadLocal<Decoded<T>> last = new ThreadLocal<>();
    private StackData(String name, Codec<T> codec,T fallback) {
        this.name=name;
        this.codec=codec;
        this.fallback=fallback;
    }
    @SuppressWarnings("unchecked")
    private T number(net.minecraft.nbt.NumericTag tag) {
        if (codec == Codec.INT) return (T) Integer.valueOf(tag.getAsInt());
        if (codec == Codec.DOUBLE) return (T) Double.valueOf(tag.getAsDouble());
        return fallback;
    }
    public static final StackData<Integer> STORED_EXPERIENCE = new StackData<>("xp", Codec.INT, 0);
    public static final StackData<Integer> SCANNER_ENERGY = new StackData<>("energy", Codec.INT, 0);
    public static final StackData<Double> SCANNER_CAPACITY_MULTIPLIER = new StackData<>("capacity", Codec.DOUBLE, null);
    public static final StackData<TrainingResults.Model> TRAINING = new StackData<>("model", TrainingResults.Model.CODEC, null);
    public static final StackData<List<ItemStack>> TOOL_PLUGINS = new StackData<>("plugins", ItemStack.CODEC.listOf(), List.of());
    public T read(ItemStack stack) {
        var root = stack.getTagElement("appraisal");
        if (root == null || !root.contains(name)) return fallback;
        var tag = root.get(name);
        if (tag instanceof net.minecraft.nbt.NumericTag n) return number(n);
        var cached = last.get();
        if (cached != null && cached.data().equals(tag)) return cached.value();
        T value = codec.parse(NbtOps.INSTANCE,tag).result().orElse(fallback);
        last.set(new Decoded<>(tag.copy(),value));
        return value;
    }
    public void write(ItemStack stack,T value) {
        if(value instanceof Integer i){stack.getOrCreateTagElement("appraisal").putInt(name,i);return;}
        if(value instanceof Double d){stack.getOrCreateTagElement("appraisal").putDouble(name,d);return;}
        var tag = codec.encodeStart(NbtOps.INSTANCE, value).result().orElseThrow();
        stack.getOrCreateTagElement("appraisal").put(name, tag);
    }
}
