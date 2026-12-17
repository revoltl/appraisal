package com.ruivo.appraisal.registry;

import com.ruivo.appraisal.AppraisalMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModAttributes {
    private static final DeferredRegister<Attribute> ATTRIBUTES =
            DeferredRegister.create(Registries.ATTRIBUTE, AppraisalMod.MOD_ID);

    public static final DeferredHolder<Attribute, Attribute> APPRAISAL_LEVEL =
            ATTRIBUTES.register("appraisal_level", () -> new RangedAttribute(
                    "attribute.name.appraisal.appraisal_level", 0.0D, 0.0D, Integer.MAX_VALUE)
                    .setSyncable(true));

    private ModAttributes() {
    }

    public static void register(IEventBus modBus) {
        ATTRIBUTES.register(modBus);
        modBus.addListener(ModAttributes::addPlayerAttributes);
    }

    private static void addPlayerAttributes(EntityAttributeModificationEvent event) {
        event.add(EntityType.PLAYER, APPRAISAL_LEVEL);
    }
}
