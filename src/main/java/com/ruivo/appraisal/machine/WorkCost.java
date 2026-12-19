package com.ruivo.appraisal.machine;

/** Integer FE charged across one uninterrupted cycle, including uneven divisions. */
final class WorkCost {
    private WorkCost() {}

    static boolean coolantDue(int worked, int interval) {
        return worked == 0 || worked >= interval;
    }

    static int afterCoolantTick(int worked, int interval) {
        return ((coolantDue(worked, interval) ? 0 : worked) + 1) % interval;
    }

    // Keep completed work when speed changes. Round down so repeated switches cannot earn free ticks.
    static int rescale(int progress, int oldDuration, int newDuration) {
        if (oldDuration <= 0 || progress <= 0) return 0;
        return (int) (Math.min(progress, oldDuration - 1L) * newDuration / oldDuration);
    }

    static int energyAt(int total, int duration, int progress) {
        int tick = net.minecraft.util.Mth.clamp(progress, 0, duration - 1);
        long previous = (long) total * tick;
        return (int) (((previous + total + duration - 1) / duration)
                - ((previous + duration - 1) / duration));
    }
}
