package com.ruivo.appraisal.compat.oritech;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

public final class OritechIntegration extends OreIntegration {

    public OritechIntegration() {
        super("oritech", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(new OreEntry("oritech:nickel_ore", 8D, 0)),
                Blocks.DEEPSLATE, List.of(
                        new OreEntry("oritech:deepslate_nickel_ore", 10D, 0),
                        new OreEntry("oritech:deepslate_platinum_ore", 4D, 1),
                        new OreEntry("oritech:deepslate_uranium_ore", 7D, 1)),
                Blocks.END_STONE, List.of(new OreEntry("oritech:endstone_platinum_ore", 5D, 1))
        ));
    }
}
