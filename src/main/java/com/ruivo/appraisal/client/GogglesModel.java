package com.ruivo.appraisal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.entity.LivingEntity;

import java.util.List;

public final class GogglesModel extends HumanoidModel<LivingEntity> {
    private static final LayerDefinition LAYER = createLayer();
    private final ModelPart glow;

    public GogglesModel() {
        super(LAYER.bakeRoot());
        setAllVisible(false);
        head.visible = true;
        glow = head.getChild("glow");
        glow.visible = false;
    }

    private static CubeListBuilder shell(int v) {
        return CubeListBuilder.create().texOffs(0, v)
                .addBox(-4.0F, -8.0F, -4.0F, 8.0F, 8.0F, 8.0F,
                        new CubeDeformation(0.75F, 1.0F, 0.75F));
    }

    private static LayerDefinition createLayer() {
        var mesh = HumanoidModel.createMesh(CubeDeformation.NONE, 0.0F);
        var head = mesh.getRoot().addOrReplaceChild("head", shell(0), PartPose.ZERO);
        head.addOrReplaceChild("glow", shell(16), PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 32);
    }

    @Override
    protected Iterable<ModelPart> bodyParts() {
        // Vanilla helmet visibility can re-enable the hat, which has no goggles UVs.
        return List.of();
    }

    @Override
    public void renderToBuffer(PoseStack pose, VertexConsumer buffer, int light, int overlay, float red, float green, float blue, float alpha) {
        if (!head.visible || head.skipDraw) {
            return;
        }
        // Complementary cutout masks share the same head transform and animation clock.
        super.renderToBuffer(pose, buffer, light, overlay, red, green, blue, alpha);
        head.skipDraw = true;
        glow.visible = true;
        try {
            super.renderToBuffer(pose, buffer, LightTexture.FULL_BRIGHT, overlay, red, green, blue, alpha);
        } finally {
            glow.visible = false;
            head.skipDraw = false;
        }
    }
}
