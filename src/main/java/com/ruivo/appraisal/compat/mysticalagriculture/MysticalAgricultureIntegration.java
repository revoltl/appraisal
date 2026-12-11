package com.ruivo.appraisal.compat.mysticalagriculture;

import com.ruivo.appraisal.compat.OreIntegration;
import com.ruivo.appraisal.recipe.OutputKind;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

/**
 * 神秘农业的矿石增补。基础矿按工具等级划分：下级精华是石镐，活化水晶是铁镐；
 * 离魂矿在下界，下界与末地变种由神秘农业扩展提供，按对应工具等级叠加。
 */
public final class MysticalAgricultureIntegration extends OreIntegration {

    public MysticalAgricultureIntegration() {
        super("mysticalagriculture", OutputKind.BLOCK, Map.of(
                Blocks.STONE, List.of(
                        new OreEntry("mysticalagriculture:inferium_ore", 10D, 0),
                        new OreEntry("mysticalagriculture:prosperity_ore", 8D, 1)
                ),
                Blocks.DEEPSLATE, List.of(
                        new OreEntry("mysticalagriculture:deepslate_inferium_ore", 10D, 0),
                        new OreEntry("mysticalagriculture:deepslate_prosperity_ore", 8D, 1)
                ),
                Blocks.NETHERRACK, List.of(
                        new OreEntry("mysticalagriculture:soulium_ore", 5D, 2),
                        new OreEntry("mysticalagradditions:nether_inferium_ore", 9D, 1),
                        new OreEntry("mysticalagradditions:nether_prosperity_ore", 7D, 2)
                ),
                Blocks.END_STONE, List.of(
                        new OreEntry("mysticalagradditions:end_inferium_ore", 9D, 2),
                        new OreEntry("mysticalagradditions:end_prosperity_ore", 7D, 2)
                )
        ));
    }
}
