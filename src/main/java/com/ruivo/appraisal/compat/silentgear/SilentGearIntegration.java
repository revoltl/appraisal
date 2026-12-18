package com.ruivo.appraisal.compat.silentgear;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

public final class SilentGearIntegration extends OreIntegration {

    public SilentGearIntegration() {
        super("silentgear", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(new OreEntry("silentgear:bort_ore", 2D, 1)),
                Blocks.DEEPSLATE, List.of(new OreEntry("silentgear:deepslate_bort_ore", 3D, 1)),
                Blocks.NETHERRACK, List.of(new OreEntry("silentgear:crimson_iron_ore", 11D, 1)),
                Blocks.END_STONE, List.of(new OreEntry("silentgear:azure_silver_ore", 6D, 3))
        ));
    }
}
