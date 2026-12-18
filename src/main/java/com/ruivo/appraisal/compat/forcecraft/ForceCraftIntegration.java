package com.ruivo.appraisal.compat.forcecraft;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

public final class ForceCraftIntegration extends OreIntegration {

    public ForceCraftIntegration() {
        super("forcecraft", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(new OreEntry("forcecraft:power_ore", 6D, 1)),
                Blocks.DEEPSLATE, List.of(new OreEntry("forcecraft:deepslate_power_ore", 4D, 1))
        ));
    }
}
