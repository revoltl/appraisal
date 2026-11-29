package com.ruivo.appraisal.plugin.tool;

/**
 * 插件区九宫格的统一坐标。鉴定机、训练机和工具面板共用同一套布局。
 */
public final class PluginSlotLayout {

    public static final int COLUMNS = 3;
    public static final int SLOT_STEP = 18;
    public static final int ORIGIN_X = 62;
    public static final int ORIGIN_Y = 17;

    private PluginSlotLayout() {
    }

    public static int slotX(int index) {
        return ORIGIN_X + (index % COLUMNS) * SLOT_STEP;
    }

    public static int slotY(int index) {
        return ORIGIN_Y + (index / COLUMNS) * SLOT_STEP;
    }
}
