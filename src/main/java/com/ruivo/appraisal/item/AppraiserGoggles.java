package com.ruivo.appraisal.item;

import net.minecraft.ChatFormatting;

import com.ruivo.appraisal.registry.ModAttributes;
import com.ruivo.appraisal.registry.ModEnchantments;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.event.entity.living.LivingEquipmentChangeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import java.util.List;
import java.util.function.ToIntFunction;

public final class AppraiserGoggles extends ArmorItem {
    private static final java.util.UUID BONUS_ID = java.util.UUID.fromString("23bcec4c-2a5f-4bc7-9845-ebb0167433e2");
    public static final ResourceLocation TEXTURE = new ResourceLocation("appraisal","textures/models/armor/appraiser_goggles_layer_1.png");
    @Override public String getArmorTexture(ItemStack stack, net.minecraft.world.entity.Entity entity, EquipmentSlot slot,String type){
        return TEXTURE.toString();
    }
    @Override public void initializeClient(java.util.function.Consumer<net.minecraftforge.client.extensions.common.IClientItemExtensions> consumer) {
        consumer.accept(com.ruivo.appraisal.client.ClientSetup.goggles());
    }
    private static ToIntFunction<Player> curioBonus = player -> 0;

    public AppraiserGoggles(Properties properties) {
        super(GogglesMaterial.INSTANCE, Type.HELMET, properties);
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
        return 1 + stack.getEnchantmentLevel(ModEnchantments.LEEUWENHOEK.get());
    }

    public static void refreshBonus(Player player) {
        if (player.level().isClientSide) {
            return;
        }
        var attribute = player.getAttribute(ModAttributes.APPRAISAL_LEVEL.get());
        if (attribute == null) {
            return;
        }
        int amount = Math.max(bonus(player.getItemBySlot(EquipmentSlot.HEAD)), curioBonus.applyAsInt(player));
        var previous = attribute.getModifier(BONUS_ID);
        if ((previous == null ? 0.0D : previous.getAmount()) == amount) {
            return;
        }
        attribute.removeModifier(BONUS_ID);
        if (amount > 0) {
            attribute.addTransientModifier(new AttributeModifier(BONUS_ID, "Appraiser goggles", amount, AttributeModifier.Operation.ADDITION));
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
    public void appendHoverText(ItemStack stack, net.minecraft.world.level.Level context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        tooltip.add(Component.translatable("item.appraisal.appraiser_goggles.bonus", bonus(stack))
                .withStyle(ChatFormatting.BLUE));
    }
}
