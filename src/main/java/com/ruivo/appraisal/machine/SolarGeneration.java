package com.ruivo.appraisal.machine;

import com.ruivo.appraisal.plugin.PluginStats;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

import java.util.WeakHashMap;

/**
 * 光伏发电的日照效率。按太阳角度计算，正午为 1，日出与日落约 0.39，夜晚为 0。
 * 天空不可见时为零，雨天与雷雨再乘折减系数。
 */
public final class SolarGeneration {

    private SolarGeneration() {
    }

    // Only accessed on the server tick thread. Values do not retain the level.
    private static final WeakHashMap<Level, Daylight> DAYLIGHT = new WeakHashMap<>();

    private static final class Daylight {
        long tick = Long.MIN_VALUE;
        float factor;
    }

    private static float daylight(Level level) {
        Daylight cached = DAYLIGHT.computeIfAbsent(level, ignored -> new Daylight());
        if (cached.tick == level.getGameTime()) {
            return cached.factor;
        }
        cached.tick = level.getGameTime();
        float sunAngle = level.getSunAngle(1.0F);
        if (sunAngle > Math.PI) {
            sunAngle = (float) (Math.PI * 2.0D - sunAngle);
        }
        float factor = Mth.clamp(1.5F * Mth.cos(sunAngle / 1.2F), 0.0F, 1.0F);
        float rain = level.getRainLevel(1.0F);
        float thunder = level.getThunderLevel(1.0F);
        factor *= 1.0F - rain * 0.5F;
        factor *= 1.0F - thunder * 0.75F;
        cached.factor = Mth.clamp(factor, 0.0F, 1.0F);
        return cached.factor;
    }

    public static int fePerTick(PluginStats stats, Level level, BlockPos pos) {
        if (stats.solarGeneration() <= 0.0D) {
            return 0;
        }
        return level.canSeeSky(pos.above()) ? generation(stats, level) : 0;
    }

    private static int generation(PluginStats stats, Level level) {
        double generation = stats.solarGeneration()
                * stats.generatorEfficiencyMultiplier()
                * daylight(level);
        return (int) Math.round(generation);
    }

    /** Fixed machines stagger sky checks. Moving scanners still check their current position. */
    public static final class Panel {
        private long nextCheck = Long.MIN_VALUE;
        private boolean exposed;

        public int generate(PluginStats stats, Level level, BlockPos pos, int space) {
            if (space <= 0 || stats.solarGeneration() <= 0) {
                return 0;
            }
            long now = level.getGameTime();
            if (now >= nextCheck) {
                exposed = level.canSeeSky(pos.above());
                nextCheck = now + 20 - Math.floorMod(now + pos.hashCode(), 20);
            }
            return exposed ? Math.min(space, generation(stats, level)) : 0;
        }
    }
}
