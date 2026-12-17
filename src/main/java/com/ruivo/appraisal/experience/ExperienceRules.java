package com.ruivo.appraisal.experience;

/**
 * 经验相关的数值。暂时集中在这里，后续改成配置项时只改这一处。
 */
public final class ExperienceRules {

    public static final int CARD_CAPACITY = 4020;
    public static final int PRIOR_ONE = 315;
    public static final int PRIOR_TWO = 1395;
    public static final int PRIOR_THREE = 4020;

    public static final int MAX_UPGRADES = 3;

    public static int upgradeCost(int upgrades) {
        return switch (upgrades) {
            case 0 -> PRIOR_ONE;
            case 1 -> PRIOR_TWO;
            case 2 -> PRIOR_THREE;
            default -> 0;
        };
    }

    /** 鉴定机和直接鉴定共用的经验奖励，不改变配方等级门槛。 */
    public static int appraisalReward(int recipeLevel) {
        return (int) Math.min(Integer.MAX_VALUE, (long) recipeLevel + 1);
    }

    public static int trainingBase(int kinds) {
        return kinds <= 9 ? PRIOR_ONE : kinds <= 18 ? PRIOR_TWO : PRIOR_THREE;
    }

    public static int nextStoreTarget(int stored) {
        return stored < PRIOR_ONE ? PRIOR_ONE : stored < PRIOR_TWO ? PRIOR_TWO : CARD_CAPACITY;
    }

    private ExperienceRules() {
    }
}
