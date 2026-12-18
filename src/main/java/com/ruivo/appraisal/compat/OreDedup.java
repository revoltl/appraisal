package com.ruivo.appraisal.compat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

import java.util.HashSet;
import java.util.Set;

/**
 * 矿石去重。按通用矿物标签判断，而不是按物品 ID。
 *
 * <p>不同模组提供的同一种矿物会挂在同一个 c:ores 标签下，比如通用机械的锇矿与
 * AllTheOres 的锇矿都在 c:ores/osmium 里。只要候选矿石与配方里已有的矿石共享同一
 * 矿种标签，就视为同一种矿物，跳过追加。</p>
 */
public final class OreDedup {

    // 这是五种晶石的总标签。相同物品 ID 仍由 OreIntegration 去重。
    private static final ResourceLocation XYCHORIUM = ResourceLocation.fromNamespaceAndPath("c", "ores/xychorium");

    private final Set<TagKey<Block>> occupied = new HashSet<>();

    public void include(Block block) {
        block.defaultBlockState().getTags().filter(OreDedup::isOreTag).forEach(occupied::add);
    }

    public boolean conflicts(Block candidate) {
        return candidate.defaultBlockState().getTags().anyMatch(occupied::contains);
    }

    private static boolean isOreTag(TagKey<Block> tag) {
        return tag.location().getPath().startsWith("ores/") && !tag.location().equals(XYCHORIUM);
    }
}
