package com.ruivo.appraisal.registry;

import com.ruivo.appraisal.AppraisalMod;
import net.minecraft.core.registries.Registries;
import com.ruivo.appraisal.machine.AppraisalMachineBlock;
import com.ruivo.appraisal.machine.DecayGeneratorBlock;
import com.ruivo.appraisal.machine.LavaGeneratorBlock;
import com.ruivo.appraisal.machine.ModelTrainerBlock;
import com.ruivo.appraisal.machine.PluginBoxBlock;
import com.ruivo.appraisal.machine.NeutronGuideTowerBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;

public final class ModBlocks {

    public static final DeferredRegister<net.minecraft.world.level.block.Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, AppraisalMod.MOD_ID);

    public static final RegistryObject<AppraisalMachineBlock> APPRAISAL_MACHINE = BLOCKS.register(
            "appraisal_machine",
            () -> new AppraisalMachineBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final RegistryObject<ModelTrainerBlock> MODEL_TRAINER = BLOCKS.register(
            "model_trainer",
            () -> new ModelTrainerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final RegistryObject<NeutronGuideTowerBlock> NEUTRON_GUIDE_TOWER = BLOCKS.register(
            "neutron_guide_tower",
            () -> new NeutronGuideTowerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final RegistryObject<DecayGeneratorBlock> DECAY_GENERATOR = BLOCKS.register(
            "decay_generator",
            () -> new DecayGeneratorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final RegistryObject<LavaGeneratorBlock> LAVA_GENERATOR = BLOCKS.register(
            "lava_generator",
            () -> new LavaGeneratorBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()
                    .lightLevel(state -> state.getValue(LavaGeneratorBlock.LIT) ? 13 : 0)
                    .sound(SoundType.METAL)));

    public static final RegistryObject<PluginBoxBlock> PLUGIN_BOX = BLOCKS.register(
            "plugin_box",
            () -> new PluginBoxBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL)
                    .strength(3.5F)
                    .noOcclusion()
                    .requiresCorrectToolForDrops()
                    .sound(SoundType.METAL)));

    public static final RegistryObject<com.ruivo.appraisal.machine.SharingTowerBlock> SHARING_TOWER = BLOCKS.register(
            "plugin_sharing_tower",
            () -> new com.ruivo.appraisal.machine.SharingTowerBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.METAL).strength(3.5F).noOcclusion().requiresCorrectToolForDrops()
                    .pushReaction(net.minecraft.world.level.material.PushReaction.BLOCK).sound(SoundType.METAL)));

    private ModBlocks() {
    }

    public static void register(IEventBus modBus) {
        BLOCKS.register(modBus);
    }
}
