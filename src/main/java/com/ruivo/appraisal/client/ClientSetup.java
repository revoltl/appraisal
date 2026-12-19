package com.ruivo.appraisal.client;

import com.ruivo.appraisal.registry.ModBlockEntities;

import com.ruivo.appraisal.registry.ModMenus;
import net.minecraft.client.model.HumanoidModel;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;

import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import net.minecraftforge.common.MinecraftForge;

/**
 * 客户端专用注册。只有在 Dist.CLIENT 下才会被加载。
 */
public final class ClientSetup {

    private ClientSetup() {
    }

    public static void init(IEventBus modBus) {
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(GogglesArmorTexture::register));
        modBus.addListener(ClientSetup::registerGuiLayers);
        modBus.addListener(ScannerAnimation::stitched);
        MinecraftForge.EVENT_BUS.addListener(ScannerAnimation::tick);
        modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(ClientSetup::registerScreens));
        modBus.addListener(ClientSetup::registerBlockEntityRenderers);

        MinecraftForge.EVENT_BUS.addListener(AppraisalOverlay::onRenderLevelStage);
        MinecraftForge.EVENT_BUS.addListener(AppraisalOverlay::onScroll);
        MinecraftForge.EVENT_BUS.addListener(SharingOverlay::render);
        MinecraftForge.EVENT_BUS.addListener(AppraisalToolTooltip::onTooltip);
    }

    public static IClientItemExtensions goggles() {
        return new IClientItemExtensions() {
            private final GogglesModel model = new GogglesModel();

            @Override
            public HumanoidModel<?> getHumanoidArmorModel(LivingEntity entity, ItemStack stack, EquipmentSlot slot,
                    HumanoidModel<?> original) {
                return model;
            }
        };
    }

    private static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.SHARING_TOWER.get(),
                SharingTowerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.APPRAISAL_MACHINE.get(),
                AppraisalMachineRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.NEUTRON_GUIDE_TOWER.get(),
                NeutronGuideTowerRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.DECAY_GENERATOR.get(),
                DecayGeneratorRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.LAVA_GENERATOR.get(),
                LavaGeneratorRenderer::new);
    }

    private static void registerGuiLayers(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll(
                "appraisal_info",
                (gui,graphics,partial,w,h) -> AppraisalOverlay.render(graphics,partial));
    }

    private static void registerScreens() {
        net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.APPRAISAL_MACHINE.get(), AppraisalMachineScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.BLOCK_DATA_CARD.get(), BlockDataCardScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.MODEL_TRAINER.get(), ModelTrainerScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.PLUGIN_BOX.get(), PluginBoxScreen::new);
        net.minecraft.client.gui.screens.MenuScreens.register(ModMenus.TOOL_PLUGINS.get(), ToolPluginScreen::new);
    }
}
