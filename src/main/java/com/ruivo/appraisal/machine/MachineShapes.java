package com.ruivo.appraisal.machine;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * 机器的粗略碰撞与选择形状。只用少量包围盒，避免复杂 VoxelShape 拖慢碰撞、
 * 射线与光照查询。
 */
public final class MachineShapes {

    private static final VoxelShape BASE = Block.box(0, 0, 0, 16, 13, 16);

    public static final VoxelShape PLUGIN_BOX = BASE;
    public static final VoxelShape APPRAISAL_MACHINE = withUpper(1, 1, 15, 29.25, 15);
    public static final VoxelShape MODEL_TRAINER_NS = withUpper(1.5, 5, 14.5, 28, 11);
    public static final VoxelShape MODEL_TRAINER_EW = withUpper(5, 1.5, 11, 28, 14.5);
    public static final VoxelShape DECAY_GENERATOR = withUpper(6, 6, 10, 15.5, 10);
    public static final VoxelShape NEUTRON_GUIDE_TOWER = withUpper(0.25, 0.25, 15.75, 32, 15.75);

    /**
     * 熔岩发电机的外框碰撞箱。顶面与外框上沿齐平，中心腔体只靠视觉表现。
     */
    public static final VoxelShape LAVA_GENERATOR = BASE;

    private static VoxelShape withUpper(double minX, double minZ, double maxX, double maxY, double maxZ) {
        return Shapes.or(BASE, Block.box(minX, 13, minZ, maxX, maxY, maxZ));
    }

    private MachineShapes() {
    }
}
