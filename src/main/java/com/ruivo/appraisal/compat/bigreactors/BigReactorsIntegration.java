package com.ruivo.appraisal.compat.bigreactors;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

public final class BigReactorsIntegration extends OreIntegration {

    public BigReactorsIntegration() {
        super("bigreactors", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(new OreEntry("bigreactors:yellorite_ore", 4D, 1)),
                Blocks.DEEPSLATE, List.of(new OreEntry("bigreactors:deepslate_yellorite_ore", 7D, 1)),
                Blocks.NETHERRACK, List.of(new OreEntry("bigreactors:benitoite_ore", 6D, 1)),
                Blocks.END_STONE, List.of(new OreEntry("bigreactors:anglesite_ore", 6D, 1))
        ));
    }
}
