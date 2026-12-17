package com.ruivo.appraisal.plugin;

import java.util.Set;

import static com.ruivo.appraisal.plugin.PluginStat.*;

/** 机器面板、JEI 和分享塔共同使用的参数范围。 */
public final class MachinePluginStats {
    private MachinePluginStats() {}

    public static final Set<PluginStat> APPRAISAL_MACHINE = Set.of(
            APPRAISAL_LEVEL, PARALLEL_THREADS, APPRAISAL_SPEED, PRODUCT_CHANCE, BLOCK_CONSUMPTION,
            COOLANT_CONSUMPTION, STACK_SIZE, VOID, EXPERIENCE_LEARNING, INFINITE_POSSIBILITY,
            ENERGY_CONSUMPTION, CAPACITY, TRANSFER, GENERATOR_EFFICIENCY, SOLAR_GENERATION);
    public static final Set<PluginStat> MODEL_TRAINER = Set.of(
            APPRAISAL_LEVEL, APPRAISAL_SPEED, PRODUCT_CHANCE, BLOCK_CONSUMPTION,
            COOLANT_CONSUMPTION, VOID, EXPERIENCE_LEARNING, INFINITE_POSSIBILITY,
            ENERGY_CONSUMPTION, CAPACITY, TRANSFER, GENERATOR_EFFICIENCY, SOLAR_GENERATION);
    public static final Set<PluginStat> DECAY_GENERATOR = Set.of(
            CAPACITY, TRANSFER, GENERATOR_EFFICIENCY, SOLAR_GENERATION);
    public static final Set<PluginStat> LAVA_GENERATOR = Set.of(
            CAPACITY, TRANSFER, GENERATOR_EFFICIENCY, SOLAR_GENERATION, COOLANT_CONSUMPTION, STACK_SIZE, VOID);
    public static final Set<PluginStat> PLUGIN_BOX = Set.of(
            CAPACITY, TRANSFER, GENERATOR_EFFICIENCY, SOLAR_GENERATION);
}
