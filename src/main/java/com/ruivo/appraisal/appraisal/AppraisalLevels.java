package com.ruivo.appraisal.appraisal;

import com.ruivo.appraisal.effect.MendeleevInsightEffect;
import com.ruivo.appraisal.item.AppraisalTool;
import com.ruivo.appraisal.plugin.tool.PluginConfigurableTool;
import com.ruivo.appraisal.registry.ModAttachments;
import com.ruivo.appraisal.registry.ModAttributes;
import com.ruivo.appraisal.registry.ModEffects;
import com.ruivo.appraisal.registry.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * 有效鉴定等级是玩家属性（含药水）与实际使用的工具加成之和。
 *
 * <p>工具与附魔都从实际使用的那件物品读取。主手鉴定与副手鉴定各自按手里的工具计算，
 * 不需要额外的换手补偿。</p>
 */
public final class AppraisalLevels {

    private AppraisalLevels() {
    }

    public static int of(Player player, ItemStack tool) {
        int playerLevel = (int) player.getAttributeValue(ModAttributes.APPRAISAL_LEVEL);

        int toolLevel = tool.getItem() instanceof AppraisalTool appraisalTool
                ? appraisalTool.appraisalLevel(tool)
                : 0;

        int enchantLevel = 0;
        if (tool.getItem() instanceof AppraisalTool) {
            Holder<Enchantment> enchantment = player.level().registryAccess()
                    .holderOrThrow(ModEnchantments.LEEUWENHOEK);
            enchantLevel = tool.getEnchantmentLevel(enchantment);
        }

        int pluginLevel = 0;
        if (tool.getItem() instanceof PluginConfigurableTool configurable) {
            pluginLevel = configurable.pluginLevelBonus(tool);
        }

        long effective = (long) playerLevel + toolLevel + enchantLevel + pluginLevel;
        return (int) Math.clamp(effective, 0, Integer.MAX_VALUE);
    }

    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        AttributeInstance attribute = player.getAttribute(ModAttributes.APPRAISAL_LEVEL);
        if (attribute == null) {
            return;
        }

        Integer legacyLevel = player.removeData(ModAttachments.APPRAISAL_LEVEL.get());
        if (legacyLevel != null && attribute.getBaseValue() == 0.0D) {
            attribute.setBaseValue(Math.max(0, legacyLevel));
        }

        // Old saves can contain the active effect but not its new attribute modifier.
        MobEffectInstance insight = player.getEffect(ModEffects.MENDELEEV_INSIGHT);
        if (insight != null && !attribute.hasModifier(MendeleevInsightEffect.MODIFIER_ID)) {
            insight.getEffect().value().addAttributeModifiers(player.getAttributes(), insight.getAmplifier());
        }
    }
}
