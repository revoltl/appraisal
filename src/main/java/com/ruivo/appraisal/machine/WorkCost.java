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

    static int energyAt(int total, int duration, int progress) {
        int tick = Math.clamp(progress, 0, duration - 1);
        long previous = (long) total * tick;
        return (int) (((previous + total + duration - 1) / duration)
                - ((previous + duration - 1) / duration));
    }
}
