package com.ruivo.appraisal.registry;

import com.ruivo.appraisal.AppraisalMod;
import com.ruivo.appraisal.item.AppraiserGoggles;
import com.ruivo.appraisal.item.AppraisalMachineItem;
import com.ruivo.appraisal.item.BlockDataCardItem;
import com.ruivo.appraisal.item.DecayGeneratorItem;
import com.ruivo.appraisal.item.ElectricScannerItem;
import com.ruivo.appraisal.item.ExperienceDataCardItem;
import com.ruivo.appraisal.item.LavaGeneratorItem;
import com.ruivo.appraisal.item.ModelTrainerItem;
import com.ruivo.appraisal.item.PluginBoxItem;
import com.ruivo.appraisal.item.NeutronGuideTowerItem;
import com.ruivo.appraisal.plugin.ModelFamily;
import com.ruivo.appraisal.plugin.ModelPluginItem;
import com.ruivo.appraisal.item.MagnifyingGlassItem;
import com.ruivo.appraisal.plugin.PluginItem;
import com.ruivo.appraisal.plugin.PluginSpec;
import com.ruivo.appraisal.plugin.PluginStat;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.core.registries.Registries;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModItems {

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, AppraisalMod.MOD_ID);
    public static final RegistryObject<MagnifyingGlassItem> MAGNIFYING_GLASS = ITEMS.register(
            "magnifying_glass",
            () -> new MagnifyingGlassItem(new Item.Properties().stacksTo(1).durability(256), 0)
    );

    public static final RegistryObject<MagnifyingGlassItem> AMETHYST_MAGNIFYING_GLASS = ITEMS.register(
            "amethyst_magnifying_glass",
            () -> new MagnifyingGlassItem(new Item.Properties().stacksTo(1).durability(2048), 1)
    );

    public static final RegistryObject<ElectricScannerItem> ELECTRIC_SCANNER = ITEMS.register(
            "electric_scanner",
            () -> new ElectricScannerItem(new Item.Properties().stacksTo(1))
    );

    public static final RegistryObject<BlockDataCardItem> BLOCK_DATA_CARD = ITEMS.register(
            "block_data_card",
            () -> new BlockDataCardItem(new Item.Properties()
                    .stacksTo(1)));

    public static final RegistryObject<Item> EXPERIENCE_DATA_CARD = ITEMS.register(
            "experience_data_card",
            () -> new ExperienceDataCardItem(new Item.Properties()
                    .stacksTo(1)));

    public static final RegistryObject<AppraiserGoggles> APPRAISER_GOGGLES = ITEMS.register(
            "appraiser_goggles", () -> new AppraiserGoggles(new Item.Properties()
                    .durability(407).fireResistant()));

    public static final RegistryObject<Item> INSIGHT_ORB = simpleItem("insight_orb");

    public static final RegistryObject<Item> BLACK_HOLE_ORB = simpleItem("black_hole_orb");

    public static final RegistryObject<Item> PLUTONIUM_TITANIUM_THALLIUM = simpleItem(
            "plutonium_titanium_thallium", new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(10).saturationMod(0.4F)
                    .effect(() -> new MobEffectInstance(MobEffects.POISON, 600, 3), 1F)
                    .effect(() -> new MobEffectInstance(MobEffects.WITHER, 600, 1), 1F)
                    .effect(() -> new MobEffectInstance(MobEffects.GLOWING, 600), 1F).build()));

    public static final RegistryObject<Item> URANIUM_TITANIUM_THALLIUM = simpleItem(
            "uranium_titanium_thallium", new Item.Properties().food(new FoodProperties.Builder()
                    .nutrition(5).saturationMod(0.25F)
                    .effect(() -> new MobEffectInstance(MobEffects.POISON, 600, 2), 1F)
                    .effect(() -> new MobEffectInstance(MobEffects.GLOWING, 600), 1F).build()));

    public static final RegistryObject<BlockItem> APPRAISAL_MACHINE = ITEMS.register(
            "appraisal_machine",
            () -> new AppraisalMachineItem(ModBlocks.APPRAISAL_MACHINE.get(), new Item.Properties())
    );

    public static final RegistryObject<BlockItem> MODEL_TRAINER = ITEMS.register(
            "model_trainer",
            () -> new ModelTrainerItem(ModBlocks.MODEL_TRAINER.get(), new Item.Properties())
    );

    public static final RegistryObject<BlockItem> NEUTRON_GUIDE_TOWER = ITEMS.register(
            "neutron_guide_tower",
            () -> new NeutronGuideTowerItem(ModBlocks.NEUTRON_GUIDE_TOWER.get(), new Item.Properties())
    );

    public static final RegistryObject<BlockItem> DECAY_GENERATOR = ITEMS.register(
            "decay_generator",
            () -> new DecayGeneratorItem(ModBlocks.DECAY_GENERATOR.get(), new Item.Properties())
    );

    public static final RegistryObject<BlockItem> LAVA_GENERATOR = ITEMS.register(
            "lava_generator",
            () -> new LavaGeneratorItem(ModBlocks.LAVA_GENERATOR.get(), new Item.Properties())
    );

    public static final RegistryObject<BlockItem> PLUGIN_BOX = ITEMS.register(
            "plugin_box",
            () -> new PluginBoxItem(ModBlocks.PLUGIN_BOX.get(), new Item.Properties())
    );

    public static final RegistryObject<BlockItem> SHARING_TOWER = ITEMS.register(
            "plugin_sharing_tower", () -> new BlockItem(ModBlocks.SHARING_TOWER.get(), new Item.Properties()));

    public static final RegistryObject<PluginItem> BLANK_PLUGIN = ITEMS.register(
            "blank_plugin",
            () -> new PluginItem(new Item.Properties().stacksTo(64), PluginSpec.builder().build()));

    public static final RegistryObject<PluginItem> LEVEL_PLUGIN = registerPlugin(
            "level_plugin", PluginSpec.builder()
                    .put(PluginStat.APPRAISAL_LEVEL, 1.0D)
                    .put(PluginStat.ENERGY_CONSUMPTION, 1.0D)
                    .installLimit(4)
                    .build());

    public static final RegistryObject<PluginItem> SPEED_PLUGIN = registerPlugin(
            "speed_plugin", PluginSpec.builder()
                    .put(PluginStat.APPRAISAL_SPEED, 0.5D)
                    .put(PluginStat.ENERGY_CONSUMPTION, 0.7D)
                    .build());

    public static final RegistryObject<PluginItem> PRODUCTIVITY_PLUGIN = registerPlugin(
            "productivity_plugin", PluginSpec.builder()
                    .put(PluginStat.PRODUCT_CHANCE, 0.1D)
                    .put(PluginStat.BLOCK_CONSUMPTION, -0.05D)
                    .put(PluginStat.APPRAISAL_SPEED, -0.15D)
                    .put(PluginStat.ENERGY_CONSUMPTION, 0.8D)
                    .build());

    public static final RegistryObject<PluginItem> COOLANT_PLUGIN = registerPlugin(
            "coolant_plugin", PluginSpec.builder()
                    .put(PluginStat.PRODUCT_CHANCE, 0.05D)
                    .put(PluginStat.APPRAISAL_SPEED, 0.05D)
                    .put(PluginStat.COOLANT_CONSUMPTION, 0.01D)
                    .build(), 4);

    public static final RegistryObject<PluginItem> PARALLEL_PLUGIN = registerPlugin(
            "parallel_plugin", PluginSpec.builder()
                    .put(PluginStat.PARALLEL_THREADS, 1.0D)
                    .put(PluginStat.ENERGY_CONSUMPTION, 0.9D)
                    .installLimit(3)
                    .build());

    public static final RegistryObject<PluginItem> ENERGY_SAVING_PLUGIN = registerPlugin(
            "energy_saving_plugin", PluginSpec.builder()
                    .put(PluginStat.ENERGY_CONSUMPTION, -0.5D)
                    .build());

    public static final RegistryObject<PluginItem> CAPACITOR_PLUGIN = registerPlugin(
            "capacitor_plugin", PluginSpec.builder()
                    .put(PluginStat.CAPACITY, 0.5D)
                    .put(PluginStat.TRANSFER, 0.5D)
                    .build(), 2);

    public static final RegistryObject<PluginItem> PHOTOVOLTAIC_PLUGIN = registerPlugin(
            "photovoltaic_plugin", PluginSpec.builder()
                    .put(PluginStat.SOLAR_GENERATION, 32.0D)
                    .build());

    public static final RegistryObject<PluginItem> EFFICIENCY_PLUGIN = registerPlugin(
            "efficiency_plugin", PluginSpec.builder()
                    .put(PluginStat.GENERATOR_EFFICIENCY, 1.0D)
                    .build());

    public static final RegistryObject<PluginItem> STACKING_PLUGIN = registerPlugin(
            "stacking_plugin", PluginSpec.builder()
                    .put(PluginStat.STACK_SIZE, 4.0D)
                    .installLimit(8)
                    .build(), 2);

    public static final RegistryObject<PluginItem> VOID_PLUGIN = registerPlugin(
            "void_plugin", PluginSpec.builder()
                    .put(PluginStat.VOID, 1.0D)
                    .installLimit(1)
                    .build());

    public static final RegistryObject<PluginItem> EXPERIENCE_PLUGIN = registerPlugin(
            "experience_plugin", PluginSpec.builder().put(PluginStat.EXPERIENCE_LEARNING, 1.0D).installLimit(1).build());

    public static final RegistryObject<PluginItem> INFINITE_PLUGIN = registerPlugin(
            "infinite_plugin", PluginSpec.builder()
                    .put(PluginStat.APPRAISAL_LEVEL, 1.0D)
                    .put(PluginStat.ENERGY_CONSUMPTION, 1.0D)
                    .put(PluginStat.INFINITE_POSSIBILITY, 1.0D)
                    .installLimit(1)
                    .build());

    public static final RegistryObject<PluginItem> STATISTICS_PLUGIN = ITEMS.register(
            "statistics_plugin",
            () -> new ModelPluginItem(new Item.Properties().stacksTo(1),
                    PluginSpec.builder()
                            .put(PluginStat.APPRAISAL_LEVEL, 1.0D)
                            .put(PluginStat.ENERGY_CONSUMPTION, 1.0D)
                            .installLimit(1)
                            .build(), 0xFFFFFF, ModelFamily.STATISTICS, 0.55D));

    public static final RegistryObject<PluginItem> INTEGRATION_PLUGIN = ITEMS.register(
            "integration_plugin",
            () -> new ModelPluginItem(new Item.Properties().stacksTo(1),
                    PluginSpec.builder()
                            .put(PluginStat.APPRAISAL_LEVEL, 1.0D)
                            .put(PluginStat.ENERGY_CONSUMPTION, 1.0D)
                            .installLimit(1)
                            .build(), 0x62C8FF, ModelFamily.INTEGRATION, 0.7D));

    public static final RegistryObject<PluginItem> LAYER_FEATURE_PLUGIN = ITEMS.register(
            "layer_feature_plugin",
            () -> new ModelPluginItem(new Item.Properties().stacksTo(1),
                    PluginSpec.builder()
                            .put(PluginStat.APPRAISAL_LEVEL, 1.0D)
                            .put(PluginStat.ENERGY_CONSUMPTION, 1.0D)
                            .installLimit(1)
                            .build(), 0xFFD044, ModelFamily.LAYER_FEATURE, 0.85D));

    public static final RegistryObject<PluginItem> ATTENTION_PLUGIN = ITEMS.register(
            "attention_plugin",
            () -> new ModelPluginItem(new Item.Properties().stacksTo(1),
                    PluginSpec.builder()
                            .put(PluginStat.APPRAISAL_LEVEL, 1.0D)
                            .put(PluginStat.ENERGY_CONSUMPTION, 1.0D)
                            .installLimit(1)
                            .build(), 0xFF85BF, ModelFamily.ATTENTION, 1.0D));

    private static RegistryObject<PluginItem> registerPlugin(String name, PluginSpec spec) {
        return registerPlugin(name, spec, 1);
    }

    private static RegistryObject<PluginItem> registerPlugin(String name, PluginSpec spec, int maxStackSize) {
        return ITEMS.register(name, () -> new PluginItem(new Item.Properties().stacksTo(maxStackSize), spec));
    }

    private static RegistryObject<Item> simpleItem(String name) {
        return simpleItem(name, new Item.Properties());
    }
    private static RegistryObject<Item> simpleItem(String name, Item.Properties props) {
        return ITEMS.register(name, () -> new Item(props));
    }

    private ModItems() {
    }

    public static void register(IEventBus modBus) {

        ITEMS.register(modBus);
    }
}
