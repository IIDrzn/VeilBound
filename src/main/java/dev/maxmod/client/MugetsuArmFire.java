package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

final class MugetsuArmFire {
    private static final int FACETS = 14;
    private static final int SEGMENTS = 30;
    private static final Vec3 OUT = new Vec3(0, 0, 1);

    private MugetsuArmFire() {}

    static void submit(PoseStack stack, SubmitNodeCollector collector, ModelPart arm, double center, float age,
                       float strength, float flare) {
        if (strength <= .04f) return;
        stack.pushPose();
        arm.translateAndRotate(stack);
        SpellGeometry.submit(collector, stack, PortalMaterials.MUGETSU_FIRE, (pose, out) -> {
            for (int tongue = 0; tongue < 8; tongue++) {
                double azimuth = tongue * Math.TAU / 8;
                double clock = age * .31 + tongue * 1.43;
                double x = Math.sin(azimuth), z = Math.cos(azimuth);
                Vec3 radial = new Vec3(x, 0, z);
                Vec3 root = new Vec3(center + .147 * x, .62 - (tongue % 4) * .12, .159 * z);
                double length = (.51 + .105 * (tongue % 3) + .075 * Math.sin(clock)) * strength + flare * .27;
                Vec3 rise = radial.scale(.46).add(0, -.80 - .10 * Math.cos(azimuth), .18).normalize();
                plume(pose, out, root, rise, radial, clock, length, .112 + flare * .036, strength, SEGMENTS);
            }
            for (int wisp = 0; wisp < 7; wisp++) {
                double lifetime = 7 + wisp % 4;
                double t = ((age + wisp * 4.076) / lifetime) % 1;
                double angle = wisp * 2.399963;
                Vec3 radial = new Vec3(Math.sin(angle), 0, Math.cos(angle));
                Vec3 root = new Vec3(center, .50 - .45 * t, 0).add(radial.scale(.31 + t * (.26 + flare * .16)));
                float alpha = (float)(Math.sin(t * Math.PI) * (1 - t)) * strength;
                plume(pose, out, root, radial.scale(.53).add(0, -.86, 0), radial, age * .36 + wisp,
                        .29 * (1 - t), .063 * (1 - t * .63), alpha, 9);
            }
        });
        stack.popPose();
    }

    /** Broad body-rooted tongues, never an orbiting ring or pixel particle cloud. */
    static void submitMantle(PoseStack stack, SubmitNodeCollector collector, ModelPart body,float age,float strength) {
        if (strength <= .04f) return;
        stack.pushPose();
        body.translateAndRotate(stack);
        SpellGeometry.submit(collector,stack,PortalMaterials.MUGETSU_FIRE,(pose,out)->{
            for(int i=0;i<8;i++) {
                double angle=i*Math.TAU/8;
                Vec3 radial=new Vec3(Math.sin(angle),0,Math.cos(angle));
                // Rear and side tongues are largest, front stays open for the wraps.
                double back=(Math.cos(angle)+1)*.5;
                double pulse=.08*Math.sin(age*.16+i*1.8);
                Vec3 root=new Vec3(radial.x*.30,.70-i%3*.07,radial.z*.22);
                Vec3 rise=radial.scale(.36+back*.26).add(0,-.88,.16+back*.24).normalize();
                plume(pose,out,root,rise,radial,age*.17+i*1.45,
                        (1.10+back*.65+pulse)*strength,.16+back*.10,strength*.94f,SEGMENTS);
            }
        });
        stack.popPose();
    }

    private static void plume(PoseStack.Pose pose, VertexConsumer out, Vec3 root, Vec3 direction, Vec3 radial,
                              double time, double length, double width, float opacity, int segments) {
        if (length < .015 || opacity < .028f) return;
        Vec3 across = direction.cross(radial).normalize();
        if (across.lengthSqr() < .01) across = direction.cross(OUT).normalize();
        Vec3 breadth = direction.cross(across).normalize();
        Vec3[] previous = new Vec3[FACETS];
        Vec3[] ring = new Vec3[FACETS];
        for (int step = 0; step <= segments; step++) {
            double t = step / (double)segments;
            double wind = Math.sin(t * 9.5 - time) * t * (.17 + length * .12);
            Vec3 middle = root.add(direction.scale(length * t)).add(radial.scale(length * t * t * .39))
                    .add(across.scale(wind));
            double radius = width * (.68 + Math.sin(t * Math.PI) * .63) * Math.pow(1 - t, .72);
            for (int k = 0; k < FACETS; k++) {
                double turn = k * Math.TAU / FACETS + t * 1.3;
                double ridge = 1 + .19 * Math.sin(turn * 3 + t * 14 - time);
                ring[k] = middle.add(across.scale(Math.cos(turn) * radius * ridge))
                        .add(breadth.scale(Math.sin(turn) * radius * ridge * .72));
            }
            if (step > 0) for (int k = 0; k < FACETS; k++) {
                int next = (k + 1) % FACETS;
                Vec3 normal = ring[k].subtract(middle).normalize();
                if (normal.lengthSqr() < .5) normal = radial;
                float u0 = k / (float)FACETS, u1 = (k + 1f) / FACETS;
                float v0 = (step - 1f) / segments, v1 = step / (float)segments;
                int alpha = Math.clamp(Math.round(opacity * 245), 0, 255);
                int tint = alpha << 24 | 0xa8aeca;
                vertex(out, pose, previous[k], u0, v0, normal, tint);
                vertex(out, pose, previous[next], u1, v0, normal, tint);
                vertex(out, pose, ring[next], u1, v1, normal, tint);
                vertex(out, pose, ring[k], u0, v1, normal, tint);
            }
            Vec3[] swap = previous;
            previous = ring;
            ring = swap;
        }
    }

    private static void vertex(VertexConsumer out, PoseStack.Pose pose, Vec3 point, float u, float v,
                               Vec3 normal, int color) {
        out.addVertex(pose, (float)point.x, (float)point.y, (float)point.z).setColor(color).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xf000f0)
                .setNormal(pose, (float)normal.x, (float)normal.y, (float)normal.z);
    }
}
