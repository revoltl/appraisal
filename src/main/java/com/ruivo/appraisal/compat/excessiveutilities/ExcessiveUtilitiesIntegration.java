package com.ruivo.appraisal.compat.excessiveutilities;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

public final class ExcessiveUtilitiesIntegration extends OreIntegration {

    public ExcessiveUtilitiesIntegration() {
        super("excessive_utilities", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(new OreEntry("excessive_utilities:moon_stone_ore", 2D, 0)),
                Blocks.DEEPSLATE, List.of(new OreEntry("excessive_utilities:deepslate_moon_stone_ore", 3D, 0))
        ));
    }
}
