package com.ruivo.appraisal.brewing;

import com.ruivo.appraisal.registry.ModItems;
import com.ruivo.appraisal.registry.ModPotions;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraftforge.common.brewing.*;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

public final class MendeleevBrewing {
    public static void register(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            for (Item bottle : new Item[]{Items.POTION,Items.SPLASH_POTION,Items.LINGERING_POTION}) {
                BrewingRecipeRegistry.addRecipe(
                    net.minecraftforge.common.crafting.StrictNBTIngredient.of(PotionUtils.setPotion(new ItemStack(bottle), Potions.AWKWARD)),
                    net.minecraft.world.item.crafting.Ingredient.of(ModItems.INSIGHT_ORB.get()),
                    PotionUtils.setPotion(new ItemStack(bottle),ModPotions.MENDELEEV.get()));
            }
        });
    }
}
