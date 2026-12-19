package com.ruivo.appraisal;

import net.minecraftforge.common.ForgeConfigSpec;

public final class AppraisalConfig {

    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue DURABILITY_COST;
    public static final ForgeConfigSpec.IntValue SCANNER_CAPACITY;
    public static final ForgeConfigSpec.BooleanValue ALLOW_BLOCK_ENTITIES;
    public static final ForgeConfigSpec.IntValue MACHINE_LEVEL;
    public static final ForgeConfigSpec.IntValue MACHINE_ENERGY_CAPACITY;
    public static final ForgeConfigSpec.IntValue MACHINE_ENERGY_TRANSFER;
    public static final ForgeConfigSpec.IntValue MODEL_TRAINER_LEVEL;
    public static final ForgeConfigSpec.IntValue MODEL_TRAINER_ENERGY_CAPACITY;
    public static final ForgeConfigSpec.IntValue MODEL_TRAINER_ENERGY_TRANSFER;
    public static final ForgeConfigSpec.IntValue MODEL_TRAINER_TRAINING_TIME;
    public static final ForgeConfigSpec.IntValue COOLANT_INTERVAL;
    public static final ForgeConfigSpec.IntValue MAX_SHARING_TOWERS;
    public static final ForgeConfigSpec.IntValue PLUGIN_BOX_CAPACITY;
    public static final ForgeConfigSpec.IntValue PLUGIN_BOX_TRANSFER;
    public static final ForgeConfigSpec.IntValue DECAY_GENERATOR_CAPACITY;
    public static final ForgeConfigSpec.IntValue DECAY_GENERATOR_TRANSFER;
    public static final ForgeConfigSpec.IntValue DECAY_GENERATOR_GENERATION;
    public static final ForgeConfigSpec.IntValue LAVA_GENERATOR_CAPACITY;
    public static final ForgeConfigSpec.IntValue LAVA_GENERATOR_TRANSFER;
    public static final ForgeConfigSpec.IntValue LAVA_GENERATOR_GENERATION;
    public static final ForgeConfigSpec.IntValue LAVA_GENERATOR_STONE_MB;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

        DURABILITY_COST = builder
                .comment("每次成功鉴定消耗的放大镜耐久点数\nDurability consumed from the magnifying glass per successful appraisal.")
                .translation("appraisal.configuration.durabilityCost")
                .defineInRange("durabilityCost", 1, 0, 64);

        SCANNER_CAPACITY = builder
                .comment("电动扫描仪的基础能量容量，单位 FE。电容插件按倍率放大这个值\nBase energy capacity of the electric scanner in FE. Capacitor plugins multiply this value.")
                .translation("appraisal.configuration.scannerCapacity")
                .defineInRange("scannerCapacity", 100_000, 1_000, 10_000_000);

        ALLOW_BLOCK_ENTITIES = builder
                .comment("是否允许鉴定带方块实体的方块，例如箱子与熔炉\nWhether blocks with block entities, such as chests and furnaces, can be appraised.")
                .translation("appraisal.configuration.allowBlockEntities")
                .define("allowBlockEntities", false);

        MACHINE_LEVEL = builder
                .comment("鉴定机的默认鉴定等级，机器等级与插件等级相加后生效\nDefault appraisal level of the Appraisal Machine. Machine and plugin levels are added.")
                .translation("appraisal.configuration.machineLevel")
                .defineInRange("machineLevel", 2, 0, 1024);

        MACHINE_ENERGY_CAPACITY = builder
                .comment("鉴定机的基础能量容量，单位 FE。电容插件按倍率放大这个值\nBase energy capacity of the Appraisal Machine in FE. Capacitor plugins multiply this value.")
                .translation("appraisal.configuration.machineEnergyCapacity")
                .defineInRange("machineEnergyCapacity", 10_000, 1_000, 10_000_000);

        MACHINE_ENERGY_TRANSFER = builder
                .comment("鉴定机的基础能量传输速度，单位 FE/t。电容插件按倍率放大这个值\nBase energy transfer rate of the Appraisal Machine in FE/t. Capacitor plugins multiply this value.")
                .translation("appraisal.configuration.machineEnergyTransfer")
                .defineInRange("machineEnergyTransfer", 256, 10, 1_000_000);

        MODEL_TRAINER_LEVEL = builder
                .comment("模型训练机的默认鉴定等级，机器等级与插件等级相加后生效\nDefault appraisal level of the Model Trainer. Machine and plugin levels are added.")
                .translation("appraisal.configuration.modelTrainerLevel")
                .defineInRange("modelTrainerLevel", 2, 0, 1024);

        MODEL_TRAINER_ENERGY_CAPACITY = builder
                .comment("模型训练机的基础能量容量，单位 FE。电容插件按倍率放大这个值\nBase energy capacity of the Model Trainer in FE. Capacitor plugins multiply this value.")
                .translation("appraisal.configuration.modelTrainerEnergyCapacity")
                .defineInRange("modelTrainerEnergyCapacity", 10_000, 1_000, 10_000_000);

        MODEL_TRAINER_ENERGY_TRANSFER = builder
                .comment("模型训练机的基础能量传输速度，单位 FE/t。电容插件按倍率放大这个值\nBase energy transfer rate of the Model Trainer in FE/t. Capacitor plugins multiply this value.")
                .translation("appraisal.configuration.modelTrainerEnergyTransfer")
                .defineInRange("modelTrainerEnergyTransfer", 256, 10, 1_000_000);

        MODEL_TRAINER_TRAINING_TIME = builder
                .comment("模型训练机每次训练的基础时长，单位游戏刻。速度插件按倍率缩短这个值\nBase training time of the Model Trainer in ticks. Speed plugins divide this value.")
                .translation("appraisal.configuration.modelTrainerTrainingTime")
                .defineInRange("modelTrainerTrainingTime", 6_000, 20, 1_000_000);

        COOLANT_INTERVAL = builder
                .comment("冷却液的消耗间隔，单位游戏刻\nCoolant consumption interval in ticks.")
                .translation("appraisal.configuration.coolantInterval")
                .defineInRange("coolantInterval", 20, 1, 1_200);

        MAX_SHARING_TOWERS = builder
                .comment("每区块同时工作的分享塔上限，0 禁用，-1 不限。超限时全部停机。\nActive sharing towers per chunk. 0 disables, -1 unlimited. All stop on conflict.")
                .translation("appraisal.configuration.maxSharingTowersPerChunk")
                .defineInRange("maxSharingTowersPerChunk", 1, -1, Integer.MAX_VALUE);

        PLUGIN_BOX_CAPACITY = builder
                .comment("插件盒的基础能量容量，单位 FE。电容插件按倍率放大这个值\nBase energy capacity of the Plugin Box in FE. Capacitor plugins multiply this value.")
                .translation("appraisal.configuration.pluginBoxCapacity")
                .defineInRange("pluginBoxCapacity", 100_000, 1_000, 10_000_000);

        PLUGIN_BOX_TRANSFER = builder
                .comment("插件盒的基础能量传输速度，单位 FE/t。电容插件按倍率放大这个值\nBase energy transfer rate of the Plugin Box in FE/t. Capacitor plugins multiply this value.")
                .translation("appraisal.configuration.pluginBoxTransfer")
                .defineInRange("pluginBoxTransfer", 256, 10, 1_000_000);

        DECAY_GENERATOR_CAPACITY = builder
                .comment("衰变发电机的基础能量容量，单位 FE。电容插件按倍率放大这个值\nBase energy capacity of the Decay Generator in FE. Capacitor plugins multiply this value.")
                .translation("appraisal.configuration.decayGeneratorCapacity")
                .defineInRange("decayGeneratorCapacity", 100_000, 1_000, 10_000_000);

        DECAY_GENERATOR_TRANSFER = builder
                .comment("衰变发电机的基础能量传输速度，单位 FE/t。电容插件按倍率放大这个值\nBase energy transfer rate of the Decay Generator in FE/t. Capacitor plugins multiply this value.")
                .translation("appraisal.configuration.decayGeneratorTransfer")
                .defineInRange("decayGeneratorTransfer", 256, 10, 1_000_000);

        DECAY_GENERATOR_GENERATION = builder
                .comment("衰变发电机的基础发电量，单位 FE/t。产能插件按倍率放大这个值\nBase generation rate of the Decay Generator in FE/t. Productivity plugins multiply this value.")
                .translation("appraisal.configuration.decayGeneratorGeneration")
                .defineInRange("decayGeneratorGeneration", 128, 0, 1_000_000);

        LAVA_GENERATOR_CAPACITY = builder
                .comment("熔岩发电机的基础能量容量，单位 FE。电容插件按倍率放大这个值\nBase energy capacity of the Lava Generator in FE. Capacitor plugins multiply this value.")
                .translation("appraisal.configuration.lavaGeneratorCapacity")
                .defineInRange("lavaGeneratorCapacity", 100_000, 1_000, 10_000_000);

        LAVA_GENERATOR_TRANSFER = builder
                .comment("熔岩发电机的基础能量传输速度，单位 FE/t。电容插件按倍率放大这个值\nBase energy transfer rate of the Lava Generator in FE/t. Capacitor plugins multiply this value.")
                .translation("appraisal.configuration.lavaGeneratorTransfer")
                .defineInRange("lavaGeneratorTransfer", 256, 10, 1_000_000);

        LAVA_GENERATOR_GENERATION = builder
                .comment("熔岩发电机的基础发电量，单位 FE/t。产能插件按倍率放大这个值\nBase generation rate of the Lava Generator in FE/t. Productivity plugins multiply this value.")
                .translation("appraisal.configuration.lavaGeneratorGeneration")
                .defineInRange("lavaGeneratorGeneration", 128, 0, 1_000_000);

        LAVA_GENERATOR_STONE_MB = builder
                .comment("每产生一块石头需要消耗的冷却液量，单位 mB。实际需求会按冷却液效率换算\nCoolant required per stone in mB. The actual amount is scaled by coolant efficiency.")
                .translation("appraisal.configuration.lavaGeneratorStoneMb")
                .defineInRange("lavaGeneratorStoneMb", 200, 1, 10_000);

        SPEC = builder.build();
    }

    private AppraisalConfig() {
    }
}
