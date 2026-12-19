package com.ruivo.appraisal.compat;

import com.ruivo.appraisal.recipe.AppraisalOutput;
import com.ruivo.appraisal.recipe.AppraisalRecipe;
import com.ruivo.appraisal.recipe.BlockSelector;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.Tags;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 矿石联动的公共模板。子类只提供联动 ID、产物类型和每种输入方块对应的矿石列表，
 * 匹配输入、去重、等级叠加和配方重建都在这里完成。
 */
public abstract class OreIntegration implements AppraisalIntegration {

    public record OreEntry(String id, double probability, int toolLevel) {
    }

    private final String integrationId;
    private final OutputKind kind;
    private final Map<Block, List<OreEntry>> entries;

    protected OreIntegration(String integrationId, OutputKind kind,
                             Map<Block, List<OreEntry>> entries) {
        this.integrationId = integrationId;
        this.kind = kind;
        this.entries = Map.copyOf(entries);
    }

    @Override
    public final AppraisalRecipe augment(AppraisalRecipe recipe) {
        if (!recipe.allowsIntegration(integrationId)) {
            return recipe;
        }
        Block input = matchedInput(recipe.input());
        if (input == null) {
            return recipe;
        }
        List<OreEntry> candidates = entries.get(input);
        if (candidates == null || candidates.isEmpty()) {
            return recipe;
        }

        Set<Item> existing = new HashSet<>();
        OreDedup ores = new OreDedup();
        for (AppraisalOutput output : recipe.outputs()) {
            Item item = output.result().item().value();
            existing.add(item);
            if (kind == OutputKind.BLOCK && item instanceof BlockItem blockItem) {
                ores.include(blockItem.getBlock());
            }
        }

        List<AppraisalOutput> merged = new ArrayList<>(recipe.outputs());
        for (OreEntry entry : candidates) {
            Optional<Holder.Reference<Item>> holder = BuiltInRegistries.ITEM
                    .getHolder(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.ITEM,new ResourceLocation(entry.id())));
            if (holder.isEmpty()) {
                continue;
            }
            Item item = holder.get().value();
            if (existing.contains(item)) {
                continue;
            }
            Block block = null;
            if (kind == OutputKind.BLOCK) {
                if (!(item instanceof BlockItem blockItem) || ores.conflicts(blockItem.getBlock())) {
                    continue;
                }
                block = blockItem.getBlock();
                ores.include(block);
            }
            merged.add(new AppraisalOutput(
                    new AppraisalOutput.Entry(kind, holder.get()),
                    entry.probability(),
                    (int) Math.min(Integer.MAX_VALUE, (long) recipe.minLevel() + toolLevel(block, entry))));
            existing.add(item);
        }

        if (merged.size() == recipe.outputs().size()) {
            return recipe;
        }
        return new AppraisalRecipe(recipe.getId(),recipe.input(), merged, recipe.duration(), recipe.energy(),
                recipe.modes(), recipe.minLevel(), recipe.integrations());
    }

    // 同一矿石在不同整合包中可能被重新标记。只在配方增补时读取最终标签。
    // 高于下界合金的专属工具、非方块产物以及没有镐挖掘标签的矿沿用联动表的值。
    private static int toolLevel(@Nullable Block block, OreEntry entry) {
        if (block == null || entry.toolLevel() > 3) return entry.toolLevel();
        var state = block.defaultBlockState();
        if (state.is(net.minecraft.tags.BlockTags.create(new ResourceLocation("forge","needs_netherite_tool")))) return 3;
        if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) return 2;
        if (state.is(BlockTags.NEEDS_IRON_TOOL)) return 1;
        if (state.is(BlockTags.MINEABLE_WITH_PICKAXE) || state.is(BlockTags.NEEDS_STONE_TOOL)
                || state.is(Tags.Blocks.NEEDS_WOOD_TOOL)) return 0;
        return entry.toolLevel();
    }

    @Nullable
    private Block matchedInput(BlockSelector selector) {
        if (selector.block() != null) {
            return entries.containsKey(selector.block()) ? selector.block() : null;
        }
        for (Holder<Block> holder : BuiltInRegistries.BLOCK.getTagOrEmpty(selector.tag())) {
            if (entries.containsKey(holder.value())) {
                return holder.value();
            }
        }
        return null;
    }
}
