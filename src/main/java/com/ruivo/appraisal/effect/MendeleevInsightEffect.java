package com.ruivo.appraisal.effect;

import com.ruivo.appraisal.registry.ModAttributes;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class MendeleevInsightEffect extends MobEffect {
    public static final String MODIFIER_ID = "ec8f8bfc-bdb2-44ad-af48-8af94c7b64af";

    public MendeleevInsightEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x9A68CA);
        addAttributeModifier(ModAttributes.APPRAISAL_LEVEL.get(), MODIFIER_ID, 1.0D,
                AttributeModifier.Operation.ADDITION);
    }
}
