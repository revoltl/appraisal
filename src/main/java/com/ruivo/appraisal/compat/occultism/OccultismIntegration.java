package com.ruivo.appraisal.compat.occultism;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

public final class OccultismIntegration extends OreIntegration {

    public OccultismIntegration() {
        super("occultism", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(new OreEntry("occultism:silver_ore", 6D, 1)),
                Blocks.DEEPSLATE, List.of(new OreEntry("occultism:silver_ore_deepslate", 9D, 1)),
                Blocks.NETHERRACK, List.of(new OreEntry("occultism:iesnium_ore", 1D, 0))
        ));
    }
}
