package com.ruivo.appraisal.compat.mekmm;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

public final class MekMMIntegration extends OreIntegration {

    public MekMMIntegration() {
        super("mekmm", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(new OreEntry("mekmm:silver_ore", 6D, 1)),
                Blocks.DEEPSLATE, List.of(new OreEntry("mekmm:deepslate_silver_ore", 9D, 1))
        ));
    }
}
