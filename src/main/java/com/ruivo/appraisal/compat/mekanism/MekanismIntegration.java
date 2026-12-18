package com.ruivo.appraisal.compat.mekanism;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

/**
 * 通用机械的矿石增补。未提供挖掘标签时按石镐处理，有标签时以整合包为准。
 */
public final class MekanismIntegration extends OreIntegration {

    public MekanismIntegration() {
        super("mekanism", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(
                        new OreEntry("mekanism:tin_ore", 12D, 0),
                        new OreEntry("mekanism:osmium_ore", 8D, 0),
                        new OreEntry("mekanism:uranium_ore", 4D, 0),
                        new OreEntry("mekanism:fluorite_ore", 8D, 0),
                        new OreEntry("mekanism:lead_ore", 9D, 0)
                ),
                Blocks.DEEPSLATE, List.of(
                        new OreEntry("mekanism:deepslate_tin_ore", 10D, 0),
                        new OreEntry("mekanism:deepslate_osmium_ore", 10D, 0),
                        new OreEntry("mekanism:deepslate_uranium_ore", 7D, 0),
                        new OreEntry("mekanism:deepslate_fluorite_ore", 10D, 0),
                        new OreEntry("mekanism:deepslate_lead_ore", 11D, 0)
                )
        ));
    }
}
