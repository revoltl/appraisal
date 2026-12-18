package com.ruivo.appraisal.compat.allthemodium;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

/** 振金和难得素分别需要全钛合金镐、振金镐。 */
public final class AllTheModiumIntegration extends OreIntegration {

    public AllTheModiumIntegration() {
        super("allthemodium", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(new OreEntry("allthemodium:allthemodium_ore", 1D, 3)),
                Blocks.DEEPSLATE, List.of(new OreEntry("allthemodium:allthemodium_slate_ore", 1.5D, 3)),
                Blocks.NETHERRACK, List.of(new OreEntry("allthemodium:vibranium_ore", 0.75D, 4)),
                Blocks.END_STONE, List.of(new OreEntry("allthemodium:unobtainium_ore", 0.5D, 5))
        ));
    }
}
