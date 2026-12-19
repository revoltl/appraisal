package com.ruivo.appraisal.compat.biggerreactors;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

public final class BiggerReactorsIntegration extends OreIntegration {
    public BiggerReactorsIntegration() {
        super("biggerreactors", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(
                        new OreEntry("biggerreactors:uranium_ore", 4D, 0)
                ),
                Blocks.DEEPSLATE, List.of(
                        new OreEntry("biggerreactors:deepslate_uranium_ore", 7D, 0)
                )
        ));
    }
}
