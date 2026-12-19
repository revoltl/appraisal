package com.ruivo.appraisal.compat.thermal;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

public final class ThermalIntegration extends OreIntegration {
    public ThermalIntegration() {
        super("thermal", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(
                        new OreEntry("thermal:apatite_ore", 8D, 0),
                        new OreEntry("thermal:cinnabar_ore", 6D, 0),
                        new OreEntry("thermal:niter_ore", 8D, 0),
                        new OreEntry("thermal:sulfur_ore", 4D, 0),
                        new OreEntry("thermal:tin_ore", 12D, 0),
                        new OreEntry("thermal:lead_ore", 9D, 0),
                        new OreEntry("thermal:nickel_ore", 8D, 0),
                        new OreEntry("thermal:silver_ore", 6D, 0),
                        new OreEntry("thermal:ruby_ore", 1D, 0),
                        new OreEntry("thermal:sapphire_ore", 1D, 0)
                ),
                Blocks.DEEPSLATE, List.of(
                        new OreEntry("thermal:deepslate_apatite_ore", 7D, 0),
                        new OreEntry("thermal:deepslate_cinnabar_ore", 8D, 0),
                        new OreEntry("thermal:deepslate_niter_ore", 7D, 0),
                        new OreEntry("thermal:deepslate_sulfur_ore", 5D, 0),
                        new OreEntry("thermal:deepslate_tin_ore", 10D, 0),
                        new OreEntry("thermal:deepslate_lead_ore", 11D, 0),
                        new OreEntry("thermal:deepslate_nickel_ore", 10D, 0),
                        new OreEntry("thermal:deepslate_silver_ore", 8D, 0),
                        new OreEntry("thermal:deepslate_ruby_ore", 2D, 0),
                        new OreEntry("thermal:deepslate_sapphire_ore", 2D, 0)
                )
        ));
    }
}
