package com.ruivo.appraisal.compat.xycraftworld;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

/** 五色 Xychorium 各自掉落对应的晶石，普通矿与深层矿各保留五种。 */
public final class XyCraftWorldIntegration extends OreIntegration {

    public XyCraftWorldIntegration() {
        super("xycraft_world", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(
                        new OreEntry("xycraft_world:aluminum_ore_stone", 12D, 0),
                        new OreEntry("xycraft_world:xychorium_ore_stone_blue", 2D, 0),
                        new OreEntry("xycraft_world:xychorium_ore_stone_green", 2D, 0),
                        new OreEntry("xycraft_world:xychorium_ore_stone_red", 2D, 0),
                        new OreEntry("xycraft_world:xychorium_ore_stone_light", 2D, 0),
                        new OreEntry("xycraft_world:xychorium_ore_stone_dark", 2D, 0)),
                Blocks.DEEPSLATE, List.of(
                        new OreEntry("xycraft_world:aluminum_ore_deepslate", 10D, 0),
                        new OreEntry("xycraft_world:xychorium_ore_deepslate_blue", 2D, 0),
                        new OreEntry("xycraft_world:xychorium_ore_deepslate_green", 2D, 0),
                        new OreEntry("xycraft_world:xychorium_ore_deepslate_red", 2D, 0),
                        new OreEntry("xycraft_world:xychorium_ore_deepslate_light", 2D, 0),
                        new OreEntry("xycraft_world:xychorium_ore_deepslate_dark", 2D, 0))
        ));
    }
}
