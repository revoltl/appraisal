package com.ruivo.appraisal.training;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.ruivo.appraisal.registry.ModDataComponents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 分类模型插件上的训练结果。按待鉴定方块分组，记录每个产物对应的倍率。
 */
public final class TrainingResults {

    private static final String ROOT = "training";
    private static final String SUPPRESS = "suppress_others";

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
        Model model = stack.get(ModDataComponents.TRAINING.get());
        if (model != null) {
            return model;
        }
        // Legacy model plugins stored their nested training map in minecraft:custom_data.
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null || !data.contains(ROOT) ? EMPTY : legacyModel(data.copyTag().getCompound(ROOT));
    }

    static Model legacyModel(CompoundTag training) {
        Map<ResourceLocation, Map<ResourceLocation, Double>> results = new LinkedHashMap<>();
        for (String blockKey : training.getAllKeys()) {
            if (SUPPRESS.equals(blockKey)) {
                continue;
            }
            ResourceLocation blockId = ResourceLocation.tryParse(blockKey);
            if (blockId == null) {
                continue;
            }
            CompoundTag items = training.getCompound(blockKey);
            Map<ResourceLocation, Double> entries = new LinkedHashMap<>();
            for (String itemKey : items.getAllKeys()) {
                ResourceLocation itemId = ResourceLocation.tryParse(itemKey);
                if (itemId != null) {
                    entries.put(itemId, items.getDouble(itemKey));
                }
            }
            if (!entries.isEmpty()) {
                results.put(blockId, entries);
            }
        }
        return new Model(results, training.getBoolean(SUPPRESS), false);
    }

    public static void write(ItemStack stack, Block block, Map<ResourceLocation, Double> entries,
                             boolean suppress, boolean infinite) {
        CustomData legacy = stack.get(DataComponents.CUSTOM_DATA);
        if (legacy != null && legacy.contains(ROOT)) {
            CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.remove(ROOT));
        }
        stack.set(ModDataComponents.TRAINING.get(),
                new Model(Map.of(BuiltInRegistries.BLOCK.getKey(block), entries), suppress, infinite));
    }
}
