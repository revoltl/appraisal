package com.ruivo.appraisal.registry;

import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraftforge.registries.*;

public final class ModEnchantments {
    public static final DeferredRegister<Enchantment> ALL = DeferredRegister.create(Registries.ENCHANTMENT, "appraisal");
    private static final TagKey<net.minecraft.world.item.Item> TOOLS =
            TagKey.create(Registries.ITEM,new ResourceLocation("appraisal","enchantable/leeuwenhoek"));
    public static final RegistryObject<Enchantment> LEEUWENHOEK = ALL.register("leeuwenhoek",
            () -> new Enchantment(Enchantment.Rarity.VERY_RARE,
                    EnchantmentCategory.create("APPRAISAL_TOOLS", item -> item.builtInRegistryHolder().is(TOOLS)),
                    new EquipmentSlot[]{EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND, EquipmentSlot.HEAD}) {
                @Override public boolean isTreasureOnly(){return true;}
                @Override public int getMinCost(int level){return 1;}
                @Override public int getMaxCost(int level){return 50;}
            });
}
