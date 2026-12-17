package com.ruivo.appraisal.effect;

import com.ruivo.appraisal.AppraisalMod;
import com.ruivo.appraisal.registry.ModAttributes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

public class MendeleevInsightEffect extends MobEffect {
    public static final ResourceLocation MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(AppraisalMod.MOD_ID, "mendeleev_insight");

    public MendeleevInsightEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x9A68CA);
        addAttributeModifier(ModAttributes.APPRAISAL_LEVEL, MODIFIER_ID, 1.0D,
                AttributeModifier.Operation.ADD_VALUE);
    }
}
