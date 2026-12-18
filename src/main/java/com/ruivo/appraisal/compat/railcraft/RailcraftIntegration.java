package com.ruivo.appraisal.compat.railcraft;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

public final class RailcraftIntegration extends OreIntegration {

    public RailcraftIntegration() {
        super("railcraft", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(
                        new OreEntry("railcraft:lead_ore", 9D, 0),
                        new OreEntry("railcraft:nickel_ore", 8D, 0),
                        new OreEntry("railcraft:silver_ore", 6D, 0),
                        new OreEntry("railcraft:sulfur_ore", 4D, 0),
                        new OreEntry("railcraft:tin_ore", 12D, 0),
                        new OreEntry("railcraft:zinc_ore", 11D, 0),
                        new OreEntry("railcraft:saltpeter_ore", 6D, 0)),
                Blocks.DEEPSLATE, List.of(
                        new OreEntry("railcraft:deepslate_lead_ore", 11D, 0),
                        new OreEntry("railcraft:deepslate_nickel_ore", 10D, 0),
                        new OreEntry("railcraft:deepslate_silver_ore", 9D, 0),
                        new OreEntry("railcraft:deepslate_sulfur_ore", 4D, 0),
                        new OreEntry("railcraft:deepslate_tin_ore", 10D, 0),
                        new OreEntry("railcraft:deepslate_zinc_ore", 8D, 0)),
                Blocks.NETHERRACK, List.of(new OreEntry("railcraft:firestone_ore", 2D, 2))
        ));
    }
}
