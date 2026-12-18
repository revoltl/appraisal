package com.ruivo.appraisal.compat.forbiddenarcanus;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

public final class ForbiddenArcanusIntegration extends OreIntegration {

    public ForbiddenArcanusIntegration() {
        super("forbidden_arcanus", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(
                        new OreEntry("forbidden_arcanus:arcane_crystal_ore", 2D, 1),
                        new OreEntry("forbidden_arcanus:runic_stone", 3D, 2),
                        new OreEntry("forbidden_arcanus:stella_arcanum", 0.5D, 2)),
                Blocks.DEEPSLATE, List.of(
                        new OreEntry("forbidden_arcanus:deepslate_arcane_crystal_ore", 3D, 1),
                        new OreEntry("forbidden_arcanus:runic_deepslate", 5D, 2),
                        new OreEntry("forbidden_arcanus:stella_arcanum", 1D, 2))
        ));
    }
}
