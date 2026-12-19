package com.ruivo.appraisal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.systems.RenderSystem;
import com.ruivo.appraisal.network.SharingHighlights;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.client.event.RenderLevelStageEvent;

public final class SharingOverlay {
    private static final class Outline extends RenderType {
        private Outline() {
            super("sharing_outline", DefaultVertexFormat.POSITION_COLOR_NORMAL, VertexFormat.Mode.LINES,
                    1536, false, false, () -> {}, () -> {});
        }

        static final RenderType TYPE = create("sharing_outline", DefaultVertexFormat.POSITION_COLOR_NORMAL,
                VertexFormat.Mode.LINES, 1536, false, false, CompositeState.builder()
                        .setShaderState(RENDERTYPE_LINES_SHADER)
                        .setDepthTestState(NO_DEPTH_TEST)
                        .setWriteMaskState(COLOR_WRITE)
                        .setLineState(new LineStateShard(java.util.OptionalDouble.of(2.5)))
                        .setTransparencyState(TRANSLUCENT_TRANSPARENCY)
                        .setCullState(NO_CULL).createCompositeState(false));
    }

    private static SharingHighlights current;
    private static java.lang.ref.WeakReference<ClientLevel> world;
    private static long until;

    public static void show(SharingHighlights packet) {
        current = packet;
        world = new java.lang.ref.WeakReference<>(Minecraft.getInstance().level);
        until = Util.getMillis() + 5000;
    }

    static void render(RenderLevelStageEvent event) {
        if (current == null || event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        var mc = Minecraft.getInstance();
        var level = world.get();
        if (level == null || level != mc.level || Util.getMillis() >= until) {
            current = null;
            world = null;
            return;
        }
        PoseStack pose = event.getPoseStack();
        var camera = event.getCamera().getPosition();
        pose.pushPose();
        pose.translate(-camera.x, -camera.y, -camera.z);
        var buffers = mc.renderBuffers().bufferSource();
        var lines = buffers.getBuffer(Outline.TYPE);
        float alpha = Math.min(1, (until - Util.getMillis()) / 600f);
        current.colors().forEach((pos, rgb) -> {
            var bounds = new AABB(pos).inflate(0.012);
            if (event.getFrustum().isVisible(bounds)) {
                LevelRenderer.renderLineBox(pose, lines, bounds, (rgb >> 16 & 255) / 255f,
                        (rgb >> 8 & 255) / 255f, (rgb & 255) / 255f, alpha);
            }
        });
        int x = current.origin().getX() & ~15, z = current.origin().getZ() & ~15;
        // The four vertical edges span the entire build height, independent of tower altitude.
        for (int i = 0; i < 4; ++i) {
            int px = x + (i & 1) * 16, pz = z + (i >> 1) * 16;
            lines.vertex(pose.last().pose(), px, level.getMinBuildHeight(), pz)
                    .color(0.45f, 0.75f, 1f, alpha * 0.48f).normal(pose.last().normal(), 0, 1, 0).endVertex();
            lines.vertex(pose.last().pose(), px, level.getMaxBuildHeight(), pz)
                    .color(0.45f, 0.75f, 1f, alpha * 0.48f).normal(pose.last().normal(), 0, 1, 0).endVertex();
        }
        // NO_DEPTH_TEST leaves existing GL state untouched in 1.21.1.
        RenderSystem.disableDepthTest();
        try {
            buffers.endBatch(Outline.TYPE);
        } finally {
            RenderSystem.enableDepthTest();
        }
        pose.popPose();
    }
}
