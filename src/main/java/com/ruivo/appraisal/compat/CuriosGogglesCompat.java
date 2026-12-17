package com.ruivo.appraisal.compat;

import com.mojang.blaze3d.vertex.PoseStack;
import com.ruivo.appraisal.client.GogglesModel;
import com.ruivo.appraisal.item.AppraiserGoggles;
import com.ruivo.appraisal.registry.ModItems;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.client.CuriosRendererRegistry;
import top.theillusivec4.curios.api.client.ICurioRenderer;
import top.theillusivec4.curios.api.event.CurioChangeEvent;
import top.theillusivec4.curios.api.event.SlotModifiersUpdatedEvent;

public final class CuriosGogglesCompat {
    private static final String HEAD = "head";

    private CuriosGogglesCompat() {
    }

    public static void register() {
        AppraiserGoggles.setCurioBonus(CuriosGogglesCompat::bonus);
        NeoForge.EVENT_BUS.addListener(CuriosGogglesCompat::onCurioChange);
        NeoForge.EVENT_BUS.addListener(CuriosGogglesCompat::onSlotChange);
    }

    private static int bonus(Player player) {
        var head = CuriosApi.getCuriosInventory(player).flatMap(inv -> inv.getStacksHandler(HEAD)).orElse(null);
        if (head == null) {
            return 0;
        }
        var stacks = head.getStacks();
        var active = head.getActiveStates();
        int best = 0;
        for (int i = 0; i < stacks.getSlots(); i++) {
            if (i < active.size() && active.get(i)) {
                best = Math.max(best, AppraiserGoggles.bonus(stacks.getStackInSlot(i)));
            }
        }
        return best;
    }

    private static void onCurioChange(CurioChangeEvent event) {
        if (HEAD.equals(event.getIdentifier()) && event.getEntity() instanceof Player player
                && (AppraiserGoggles.isGoggles(event.getFrom()) || AppraiserGoggles.isGoggles(event.getTo()))) {
            AppraiserGoggles.refreshBonus(player);
        }
    }

    private static void onSlotChange(SlotModifiersUpdatedEvent event) {
        if (event.getTypes().contains(HEAD) && event.getEntity() instanceof Player player) {
            AppraiserGoggles.refreshBonus(player);
        }
    }

    public static final class Client implements ICurioRenderer {
        private final GogglesModel goggles = new GogglesModel();

        public static void register() {
            CuriosRendererRegistry.register(ModItems.APPRAISER_GOGGLES.get(), Client::new);
        }

        @Override
        public <T extends LivingEntity, M extends EntityModel<T>> void render(
                ItemStack stack, SlotContext slot, PoseStack pose, RenderLayerParent<T, M> parent,
                MultiBufferSource buffers, int light, float limbSwing, float limbSwingAmount,
                float partialTick, float age, float yaw, float pitch) {
            if (!(parent.getModel() instanceof HumanoidModel<?> model)
                    || AppraiserGoggles.isGoggles(slot.entity().getItemBySlot(EquipmentSlot.HEAD))) {
                return;
            }
            goggles.head.copyFrom(model.head);
            goggles.young = model.young;
            var type = RenderType.armorCutoutNoCull(AppraiserGoggles.LAYER.texture(false));
            goggles.renderToBuffer(pose, ItemRenderer.getArmorFoilBuffer(buffers, type, stack.hasFoil()),
                    light, OverlayTexture.NO_OVERLAY);
        }
    }
}
