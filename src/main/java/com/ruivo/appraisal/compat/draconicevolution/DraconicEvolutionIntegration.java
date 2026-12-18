package com.ruivo.appraisal.compat.draconicevolution;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

public final class DraconicEvolutionIntegration extends OreIntegration {

    public DraconicEvolutionIntegration() {
        super("draconicevolution", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(new OreEntry("draconicevolution:overworld_draconium_ore", 1D, 0)),
                Blocks.DEEPSLATE, List.of(new OreEntry("draconicevolution:deepslate_draconium_ore", 1.5D, 0)),
                Blocks.NETHERRACK, List.of(new OreEntry("draconicevolution:nether_draconium_ore", 0.75D, 0)),
                Blocks.END_STONE, List.of(new OreEntry("draconicevolution:end_draconium_ore", 3D, 0))
        ));
    }
}
