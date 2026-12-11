package com.ruivo.appraisal.machine;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * 配方查询的代次。数据包重载时加一，各个机器的配方缓存发现代次变化后重新查询。
 */
public final class RecipeEpoch {

    private static final AtomicInteger GENERATION = new AtomicInteger();

    private RecipeEpoch() {
    }

    public static int current() {
        return GENERATION.get();
    }

    public static void invalidate() {
        GENERATION.incrementAndGet();
    }
}
