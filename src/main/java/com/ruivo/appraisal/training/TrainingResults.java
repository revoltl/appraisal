package com.ruivo.appraisal.training;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ruivo.appraisal.registry.StackData;
import net.minecraft.core.registries.BuiltInRegistries;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 分类模型插件上的训练结果。按待鉴定方块分组，记录每个产物对应的倍率。
 */
public final class TrainingResults {

    public record Model(Map<ResourceLocation, Map<ResourceLocation, Double>> entries, boolean suppress, boolean infinite) {
        private static final Codec<Map<ResourceLocation, Double>> PRODUCTS =
                Codec.unboundedMap(ResourceLocation.CODEC, Codec.DOUBLE);
        public static final Codec<Model> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.unboundedMap(ResourceLocation.CODEC, PRODUCTS).fieldOf("entries").forGetter(Model::entries),
                Codec.BOOL.optionalFieldOf("suppress", false).forGetter(Model::suppress),
                Codec.BOOL.optionalFieldOf("infinite", false).forGetter(Model::infinite)
        ).apply(instance, Model::new));

        public Model {
            var copy = new LinkedHashMap<ResourceLocation, Map<ResourceLocation, Double>>();
            entries.forEach((id, values) -> copy.put(id, java.util.Collections.unmodifiableMap(new LinkedHashMap<>(values))));
            entries = java.util.Collections.unmodifiableMap(copy);
        }
    }

    private static final Model EMPTY = new Model(Map.of(), false, false);

    private TrainingResults() {
    }

    public static Model model(ItemStack stack) {
        Model model = StackData.TRAINING.read(stack);
        return model == null ? EMPTY : model;
    }

    public static void write(ItemStack stack, Block block, Map<ResourceLocation, Double> entries,
                             boolean suppress, boolean infinite) {
        StackData.TRAINING.write(stack,
                new Model(Map.of(BuiltInRegistries.BLOCK.getKey(block), entries), suppress, infinite));
    }
}
