package com.ruivo.appraisal.item;

import net.minecraft.ChatFormatting;
import com.ruivo.appraisal.AppraisalMod;
import com.ruivo.appraisal.registry.ModAttributes;
import com.ruivo.appraisal.registry.ModEnchantments;
import com.ruivo.appraisal.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

import java.util.List;
import java.util.function.ToIntFunction;

public final class AppraiserGoggles extends ArmorItem {
    private static final ResourceLocation BONUS_ID =
            ResourceLocation.fromNamespaceAndPath(AppraisalMod.MOD_ID, "appraiser_goggles");
    public static final ArmorMaterial.Layer LAYER = new ArmorMaterial.Layer(BONUS_ID);

    private static ToIntFunction<Player> curioBonus = player -> 0;

    public AppraiserGoggles(Properties properties) {
        super(ModItems.GOGGLES_MATERIAL, Type.HELMET, properties);
    }

    public static void setCurioBonus(ToIntFunction<Player> provider) {
        curioBonus = provider;
    }

    public static boolean isGoggles(ItemStack stack) {
        return stack.getItem() instanceof AppraiserGoggles;
    }

    public static int bonus(ItemStack stack) {
        if (!isGoggles(stack)) {
            return 0;
        }
        for (var entry : stack.getEnchantments().entrySet()) {
            if (entry.getKey().is(ModEnchantments.LEEUWENHOEK)) {
                return 1 + entry.getIntValue();
            }
        }
        return 1;
    }

    public static void refreshBonus(Player player) {
        if (player.level().isClientSide) {
            return;
        }
        var attribute = player.getAttribute(ModAttributes.APPRAISAL_LEVEL);
        if (attribute == null) {
            return;
        }
        int amount = Math.max(bonus(player.getItemBySlot(EquipmentSlot.HEAD)), curioBonus.applyAsInt(player));
        var previous = attribute.getModifier(BONUS_ID);
        if ((previous == null ? 0.0D : previous.amount()) == amount) {
            return;
        }
        attribute.removeModifier(BONUS_ID);
        if (amount > 0) {
            attribute.addTransientModifier(new AttributeModifier(BONUS_ID, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    public static void onEquipmentChange(LivingEquipmentChangeEvent event) {
        if (event.getSlot() == EquipmentSlot.HEAD && event.getEntity() instanceof Player player
                && (isGoggles(event.getFrom()) || isGoggles(event.getTo()))) {
            refreshBonus(player);
        }
    }

    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        refreshBonus(event.getEntity());
    }

    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        refreshBonus(event.getEntity());
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("item.appraisal.appraiser_goggles.bonus", bonus(stack))
                .withStyle(ChatFormatting.BLUE));
    }
}
