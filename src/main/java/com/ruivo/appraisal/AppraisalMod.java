package com.ruivo.appraisal;

import com.mojang.logging.LogUtils;
import com.ruivo.appraisal.appraisal.AppraisalEngine;
import com.ruivo.appraisal.appraisal.AppraisalLevels;
import com.ruivo.appraisal.brewing.MendeleevBrewing;
import com.ruivo.appraisal.client.ClientSetup;
import com.ruivo.appraisal.command.AppraisalCommands;
import com.ruivo.appraisal.compat.CuriosGogglesCompat;
import com.ruivo.appraisal.compat.Integrations;
import com.ruivo.appraisal.compat.ftbultimine.FTBUltimineCompat;

import com.ruivo.appraisal.item.AppraiserGoggles;

import com.ruivo.appraisal.machine.CoolantSystem;

import com.ruivo.appraisal.machine.RecipeEpoch;
import com.ruivo.appraisal.plugin.PluginTooltipHandler;
import com.ruivo.appraisal.registry.ModAttributes;
import com.ruivo.appraisal.registry.ModBlockEntities;
import com.ruivo.appraisal.registry.ModBlocks;

import com.ruivo.appraisal.registry.ModEffects;
import com.ruivo.appraisal.registry.ModItems;
import com.ruivo.appraisal.registry.ModMenus;
import com.ruivo.appraisal.registry.ModPotions;
import com.ruivo.appraisal.registry.ModRecipes;
import com.ruivo.appraisal.registry.ModTabs;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

@Mod(AppraisalMod.MOD_ID)
public final class AppraisalMod {

    public static final String MOD_ID = "appraisal";
    public static final Logger LOGGER = LogUtils.getLogger();

    public AppraisalMod() {
        var modBus = net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext.get().getModEventBus();
        var container = net.minecraftforge.fml.ModLoadingContext.get();
        com.ruivo.appraisal.network.ModNetwork.register(modBus);
        modBus.addListener((net.minecraftforge.fml.event.config.ModConfigEvent.Reloading event) -> {
            if (event.getConfig().getSpec() != AppraisalConfig.SPEC) return;
            var server = net.minecraftforge.server.ServerLifecycleHooks.getCurrentServer();
            if (server != null) server.execute(() -> com.ruivo.appraisal.machine.PluginSharing.reload(server));
        });
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.OnDatapackSyncEvent event) -> {
            if (event.getPlayer() == null) com.ruivo.appraisal.machine.PluginSharing.reload(event.getPlayerList().getServer());
        });
        ModBlocks.register(modBus);
        ModItems.register(modBus);
        com.ruivo.appraisal.registry.ModEnchantments.ALL.register(modBus);
        ModBlockEntities.register(modBus);
        ModMenus.register(modBus);
        ModRecipes.register(modBus);
        ModTabs.register(modBus);
        ModAttributes.register(modBus);
        ModEffects.register(modBus);
        ModPotions.register(modBus);

        MinecraftForge.EVENT_BUS.addListener(AppraisalCommands::register);
        MinecraftForge.EVENT_BUS.addListener(AppraisalLevels::onPlayerLogin);
        MinecraftForge.EVENT_BUS.addListener(AppraiserGoggles::onPlayerLogin);
        MinecraftForge.EVENT_BUS.addListener(AppraiserGoggles::onPlayerRespawn);
        MinecraftForge.EVENT_BUS.addListener(AppraiserGoggles::onEquipmentChange);
        modBus.addListener(MendeleevBrewing::register);
        MinecraftForge.EVENT_BUS.addListener(PluginTooltipHandler::onTooltip);
        MinecraftForge.EVENT_BUS.addListener(AppraisalMod::onAddReloadListener);
        MinecraftForge.EVENT_BUS.addListener((net.minecraftforge.event.TagsUpdatedEvent event) -> AppraisalEngine.invalidateIntegrations());

        boolean hasCurios = ModList.get().isLoaded("curios");
        if (hasCurios) {
            CuriosGogglesCompat.register();
        }
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientSetup.init(modBus);
            if (hasCurios) {
                modBus.addListener((FMLClientSetupEvent event) -> event.enqueueWork(CuriosGogglesCompat.Client::register));
            }
        }

        Integrations.registerAll();
        FTBUltimineCompat.init();

        container.registerConfig(ModConfig.Type.COMMON, AppraisalConfig.SPEC, "appraisal-common.toml");
    }

    private static void onAddReloadListener(AddReloadListenerEvent event) {
        event.addListener(new SimplePreparableReloadListener<Void>() {
            @Override
            protected Void prepare(ResourceManager resourceManager, ProfilerFiller profiler) {
                return null;
            }

            @Override
            protected void apply(Void value, ResourceManager resourceManager, ProfilerFiller profiler) {
                CoolantSystem.invalidate();
                RecipeEpoch.invalidate();
            }
        });
    }
}
