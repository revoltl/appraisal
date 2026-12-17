package com.ruivo.appraisal.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.ruivo.appraisal.machine.PluginSharing;
import com.ruivo.appraisal.machine.SharingTowerBlockEntity;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;

/** All geometry is in native block pixels. Four open arcs per band, with a solid rim and luminous inlays. */
public final class SharingTowerRenderer implements BlockEntityRenderer<SharingTowerBlockEntity> {
    private static final ResourceLocation ATLAS = ResourceLocation.fromNamespaceAndPath("appraisal",
            "textures/block/plugin_sharing_tower.png");
    private static final Axis[] AXES = {Axis.XP, Axis.YP, Axis.ZP};
    private static final float[] PERIOD = {80,-120,200};
    private static final Mesh CORE = core();
    private static final Mesh[] BANDS = {band(4.08f), band(5.24f), band(6.4f)};
    private final WeakHashMap<SharingTowerBlockEntity, Motion> motion = new WeakHashMap<>();

    public SharingTowerRenderer(BlockEntityRendererProvider.Context context) {}

    private static final class Motion {
        double last = -1;
        float phase, speed, lift;
        void update(double time, PluginSharing.State state) {
            float target = switch (state) { case ACTIVE -> 1f; case IDLE -> 0.18f; default -> 0f; };
            float height = state == PluginSharing.State.OFF ? 0f : 1f;
            if (last < 0 || time < last || time - last > 60) {
                speed = target;
                lift = height;
                phase = (float) (time % 2400) * target;
            } else {
                float dt = (float) (time-last);
                float k = (float) (1-Math.exp(-dt * 0.24));
                speed += (target-speed)*k;
                lift += (height-lift)*k;
                phase = (phase + dt * speed) % 2400;
            }
            last = time;
        }
    }

    @Override public AABB getRenderBoundingBox(SharingTowerBlockEntity tower) {
        return new AABB(tower.getBlockPos()).inflate(0,0.25,0);
    }

    @Override public void render(SharingTowerBlockEntity tower, float partialTick, PoseStack pose,
                                 MultiBufferSource buffers, int light, int overlay) {
        if (tower.getLevel() == null) return;
        double time = tower.getLevel().getGameTime() + (double) partialTick;
        Motion motionState = motion.computeIfAbsent(tower, t -> new Motion());
        motionState.update(time, tower.status());
        draw(tower.status(), motionState.phase, motionState.lift, (float) (time % 2400), pose, buffers, light, overlay);
    }

    static void draw(PluginSharing.State status, float t, float lift, float time, PoseStack pose,
                     MultiBufferSource buffers, int light, int overlay) {
        boolean fault = status == PluginSharing.State.CONFLICT;
        boolean off = status == PluginSharing.State.OFF;
        float vibration = fault && time % 36 < 5 ? (float) Math.sin(time*3)*3.5f : 0f;
        int glow = off ? light : LightTexture.FULL_BRIGHT;
        int strength = off ? 105 : fault ? (int) (185+70*Math.cos(time*Math.PI/12)) : 255;
        var vertices = buffers.getBuffer(RenderType.entityCutoutNoCull(ATLAS));
        pose.pushPose();
        pose.scale(1/16f,1/16f,1/16f);
        pose.translate(8, 10.9f + 0.3f*lift, 8);
        pose.pushPose();
        pose.translate(0, (lift-1)*1.2f + (float)Math.sin(t*Math.PI/40)*0.18f*lift, 0);
        pose.mulPose(Axis.YP.rotationDegrees(t*360/160));
        pose.mulPose(Axis.ZP.rotationDegrees(45 + vibration));
        pose.mulPose(Axis.XP.rotationDegrees(30));
        CORE.emit(vertices, pose.last(), pose.last(), glow,overlay,off ? 17 : fault ? 22 : 12,6,strength);
        pose.popPose();
        // Keep the bands in the same vanilla cutout pass as the core, including under Iris.
        // Use the stationary pedestal's up normal for every side of each luminous segment.
        var bandLight = pose.last();
        for (int i=0; i<3; ++i) {
            pose.pushPose();
            pose.mulPose(AXES[i].rotationDegrees(t*360/PERIOD[i] + 28*i + vibration));
            pose.mulPose(AXES[(i+1)%3].rotationDegrees(37 + i*19));
            pose.mulPose(Axis.ZP.rotationDegrees(12*i + t*360/PERIOD[i]));
            BANDS[i].emit(vertices, pose.last(), bandLight, glow, overlay, 12, fault ? 18 : off ? 19 : 12+i*2, strength);
            pose.popPose();
        }
        pose.popPose();
    }

    private record Point(float x, float y, float z) {}
    private record Face(Point a, Point b, Point c, Point d, float nx, float ny, float nz,
                        int w, int h, int tint) {}
    private record Mesh(List<Face> faces) {
        void emit(VertexConsumer out, PoseStack.Pose pose, PoseStack.Pose normals, int light, int overlay, int u, int v, int strength) {
            for (Face f : faces) {
                int y = v;
                int x = u + Math.max(0, f.tint);
                vertex(out,pose,normals,f,f.a,x,y,light,overlay,strength);
                vertex(out,pose,normals,f,f.b,x+f.w,y,light,overlay,strength);
                vertex(out,pose,normals,f,f.c,x+f.w,y+f.h,light,overlay,strength);
                vertex(out,pose,normals,f,f.d,x,y+f.h,light,overlay,strength);
            }
        }
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, PoseStack.Pose normals, Face f, Point p, int u, int v,
                               int light, int overlay, int color) {
        out.addVertex(pose,p.x,p.y,p.z).setColor(color,color,color,255).setUv(u/32f,v/32f)
                .setOverlay(overlay).setLight(light);
        out.setNormal(normals,f.nx,f.ny,f.nz);
    }

    private static Mesh core() {
        List<Face> faces = new ArrayList<>();
        for (int sign : new int[]{-1,1}) {
            float r = sign*2f;
            faces.add(new Face(new Point(-2,2,r),new Point(2,2,r),new Point(2,-2,r),new Point(-2,-2,r),0,0,sign,4,4,-1));
            faces.add(new Face(new Point(r,2,-2),new Point(r,2,2),new Point(r,-2,2),new Point(r,-2,-2),sign,0,0,4,4,-1));
            faces.add(new Face(new Point(-2,r,2),new Point(2,r,2),new Point(2,r,-2),new Point(-2,r,-2),0,sign,0,4,4,-1));
        }
        return new Mesh(faces);
    }

    private static Point point(double angle,float radius,float z) {
        return new Point((float)Math.cos(angle)*radius,(float)Math.sin(angle)*radius,z);
    }

    private static Mesh band(float r) {
        List<Face> faces = new ArrayList<>();
        for (int i=0; i<16; ++i) {
            double a = Math.toRadians(22.5*i + (i%4 == 0 ? 5 : 0));
            double b = Math.toRadians(22.5*(i+1) - (i%4 == 3 ? 5 : 0));
            float out=r+0.36f, in=r-0.36f, h=0.46f;
            Point p=point(a,out,h), q=point(b,out,h), s=point(a,in,h), t=point(b,in,h);
            Point u=point(a,out,-h), v=point(b,out,-h), w=point(a,in,-h), z=point(b,in,-h);
            int tint = i % 4;
            faces.add(new Face(p,q,v,u,0,1,0,1,1,tint));
            faces.add(new Face(s,t,z,w,0,1,0,1,1,tint));
            faces.add(new Face(p,q,t,s,0,1,0,1,1,tint));
            faces.add(new Face(u,v,z,w,0,1,0,1,1,tint));
            if (i%4==0) faces.add(new Face(p,s,w,u,0,1,0,1,1,tint));
            if (i%4==3) faces.add(new Face(q,t,z,v,0,1,0,1,1,tint));
        }
        return new Mesh(faces);
    }
}
