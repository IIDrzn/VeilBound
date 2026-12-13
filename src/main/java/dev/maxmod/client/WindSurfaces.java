package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MagicNetwork.Effect;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

final class WindSurfaces {
    private static final Vec3 Y = new Vec3(0, 1, 0);

    private WindSurfaces() {}

    static boolean water(dev.maxmod.MagicNetwork.Visual visual) {
        return switch (visual.effect()) {
            case TIDAL_WALL, WATER_DRAW, TIDE_BODY, OCEAN_COLLAPSE_WATER, OCEANIC_PATH -> true;
            case TIDE_TRANSITION, LASH -> visual.scale() > 0;
            default -> false;
        };
    }

    static boolean steam(Effect effect) {
        return effect == Effect.STEAM || effect == Effect.STEAM_CLOUD || effect == Effect.STEAM_PRESSURE || effect == Effect.OCEAN_COLLAPSE_VAPOR;
    }

    static boolean supports(Effect effect) {
        return switch (effect) {
            case WIND_FUNNEL, WIND_HEAD, WIND_PRESSURE_SPHERE, WIND_BARRIER, WIND_GUST, WIND_STEP,
                    MEGA_WIND_CHARGE, WIND_UPDRAFT, STEAM_CLOUD, STEAM_PRESSURE, OCEANIC_PATH, TIDE_TRANSITION, OCEAN_COLLAPSE_WATER, OCEAN_COLLAPSE_VAPOR -> true;
            default -> false;
        };
    }

    static void world(PoseStack.Pose pose, VertexConsumer out, SpellMaterials.Surface surface, Vec3 camera) {
        var effect = surface.effect();
        Vec3 start = effect.start().subtract(camera), end = effect.end().subtract(camera);
        double distance = Math.min(start.length(), end.length());
        double radius = Math.abs(effect.scale());
        if (distance > 144 + radius) return;
        int steps = distance < 32 ? 28 : distance < 72 ? 18 : 10;
        surface=AnimeArtVisuals.supportSurface(surface,camera);
        if(surface.opacity()<.002f)return;
        float time = surface.age();
        int alpha = Math.clamp((int)(surface.opacity() * 155), 0, 255);
        int color = (alpha << 24) | (steam(effect.effect()) ? 0xffffff : 0xa8e4ea);
        switch (effect.effect()) {
            case TIDE_BODY -> tideCurrents(pose, out, start, radius, time, steps, Math.min(255, alpha + 95) << 24 | 0xffffff);
            case TIDAL_WALL -> tidalWall(pose, out, start, end, radius, time, Math.min(255, alpha + 85) << 24 | 0xffffff);
            case WATER_DRAW, LASH -> waterStream(pose, out, start, end, radius, time, effect.effect() == Effect.LASH,
                    Math.min(255, alpha + 40) << 24 | 0xffffff);
            case WIND_FUNNEL, WIND_HEAD, MEGA_WIND_CHARGE, WIND_UPDRAFT -> {
                boolean head = effect.effect() == Effect.WIND_HEAD;
                boolean charge = effect.effect() == Effect.MEGA_WIND_CHARGE;
                double height = Math.max(.4, start.distanceTo(end));
                if (charge) radius = .6 + 4 * radius;
                int layers = head ? 2 : radius > 7 ? 4 : 3;
                for (int i = 0; i < layers; i++) current(pose, out, start, radius * (1 - i * .14),
                        height, time + i * 11, i, steps, head || effect.effect() == Effect.WIND_UPDRAFT, color);
            }
            case OCEAN_COLLAPSE_WATER, OCEAN_COLLAPSE_VAPOR -> {
                int stage = (int) Math.round(end.y - start.y);
                boolean vapor = effect.effect() == Effect.OCEAN_COLLAPSE_VAPOR;
                boolean liquid = effect.scale() < 0;
                int hue = vapor ? 0xe1f4fa : liquid ? 0x4dc9f6 : 0x8bdcf1;
                int tint = (alpha << 24) | hue;
                int layers = liquid || vapor ? 4 : 3;
                for (int layer = 0; layer < layers; layer++) {
                    double size = radius * (1 - .14 * layer);
                    if (stage == 3 && !vapor)
                        current(pose, out, start.add(0, -.7, 0), size, Math.min(2.6, size * .32),
                                time, layer, steps, true, tint);
                    if (stage == 3 || stage == 4)
                        disc(pose, out, start.add(0, -.45 + .19 * layer, 0), size, time * 2, steps, tint);
                    if (stage != 4) shell(pose, out, start, size, time * (stage == 2 ? 3 : 1.5f), layer, steps, tint);
                    if (stage <= 2) current(pose, out, start.add(0, -size * .65, 0), size * .78,
                            size * 1.3, -time * 2, layer, steps, true, tint);
                }
            }
            case OCEANIC_PATH -> {
                double expansion = Math.clamp(time / 5, .15, 1) * Math.clamp((end.y - start.y - time) / 8, .06, 1);
                for (int ring = 1; ring <= 4; ring++)
                    disc(pose, out, start.add(0, ring * .008, 0), radius * ring / 4 * expansion,
                            time, steps, (alpha << 24) | 0xff00ff);
            }
            case TIDE_TRANSITION -> {
                double height = start.distanceTo(end);
                for (int i = 0; i < 4; i++)
                    current(pose, out, start, radius * (.42 + .14 * i), height,
                            time + i * 4, i, steps, true, (alpha << 24) | (effect.scale() < 0 ? 0xe0f5fa : 0x6bd8f4));
            }
            case STEAM -> {
                Vec3 direction = end.subtract(start).normalize();
                Vec3 side = direction.cross(Y).normalize();
                if (side.lengthSqr() < .01) side = new Vec3(1, 0, 0);
                Vec3 up = side.cross(direction);
                for (int layer = 0; layer < 3; layer++) {
                    for (int ring = 0; ring < 12; ring++) {
                        double a = ring * Math.TAU / 12, b = (ring + 1) * Math.TAU / 12;
                        Vec3 ra = side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                        Vec3 rb = side.scale(Math.cos(b)).add(up.scale(Math.sin(b)));
                        double width = (.10 + .16 * layer) * (radius > 0 ? radius : 1);
                        Vec3 p = start.add(ra.scale(width * .55)), q = start.add(rb.scale(width * .55));
                        Vec3 r = end.add(rb.scale(width * (1.4 + .16 * Math.sin(b * 3 + time))));
                        Vec3 s = end.add(ra.scale(width * (1.4 + .16 * Math.sin(a * 3 + time))));
                        vertex(pose, out, p, 0, ring / 12f, color);
                        vertex(pose, out, q, 0, (ring + 1) / 12f, color);
                        vertex(pose, out, r, 4, (ring + 1) / 12f, color);
                        vertex(pose, out, s, 4, ring / 12f, color);
                    }
                }
            }
            case STEAM_CLOUD -> {
                if (radius < .1) return;
                for (int lobe = 0; lobe < (distance < 56 ? 7 : 4); lobe++) {
                    double angle = lobe * 2.399963 + time * .024;
                    Vec3 at = start.add(Math.cos(angle) * radius * .43,
                            radius * .15 * Math.sin(time * .28 + lobe), Math.sin(angle) * radius * .43);
                    shell(pose, out, at, radius * (.48 + .09 * Math.sin(time * .25 + lobe)),
                            time, lobe % 3, steps, color);
                }
            }
            case WIND_PRESSURE_SPHERE, WIND_BARRIER, STEAM_PRESSURE -> {
                if (effect.effect() == Effect.WIND_BARRIER && effect.scale() >= 0) {
                    shield(pose, out, start, end.subtract(start).normalize(), radius, time, steps, color);
                    return;
                }
                if (effect.effect() == Effect.WIND_BARRIER) radius *= 1.42;
                for (int layer = 0; layer < 3; layer++) {
                    shell(pose, out, start, radius * (1 - layer * .13), time, layer, steps, color);
                }
            }
            case WIND_GUST -> {
                Vec3 direction = end.subtract(start).normalize();
                Vec3 side = direction.cross(Y).normalize();
                if (side.lengthSqr() < .1) side = new Vec3(1, 0, 0);
                Vec3 vertical = side.cross(direction);
                for (int layer = 0; layer < 3; layer++) {
                    Vec3 center = start.lerp(end, Math.clamp((time - layer * .7 + 1) / 8, 0, 1));
                    for (int step = 0; step < steps; step++) {
                        float a = step / (float) steps, b = (step + 1f) / steps;
                        Vec3 p = crest(center, side, direction, a, radius);
                        Vec3 q = crest(center, side, direction, b, radius);
                        ribbon(pose, out, p, q, vertical.scale(radius * (.1 + .21 * layer) * Math.sin(Math.PI * a)),
                                vertical.scale(radius * (.1 + .21 * layer) * Math.sin(Math.PI * b)), a, b, color);
                    }
                }
            }
            case WIND_STEP -> current(pose, out, start.add(0, -.12, 0), radius * .52, .26,
                    time, 0, steps, true, color);
            default -> {}
        }
    }

    private static void tideCurrents(PoseStack.Pose pose, VertexConsumer out, Vec3 center, double scale,
                                     float time, int steps, int color) {
        for (int current = 0; current < 2; current++) {
            for (int segment = 0; segment < steps; segment++) {
                double t = segment / (double) steps, next = (segment + 1d) / steps;
                Vec3 a = dev.maxmod.TideCurrents.offset(t, time, current, scale);
                Vec3 b = dev.maxmod.TideCurrents.offset(next, time, current, scale);
                Vec3 tangentA = dev.maxmod.TideCurrents.offset(t + .002, time, current, scale)
                        .subtract(dev.maxmod.TideCurrents.offset(t - .002, time, current, scale));
                Vec3 tangentB = dev.maxmod.TideCurrents.offset(next + .002, time, current, scale)
                        .subtract(dev.maxmod.TideCurrents.offset(next - .002, time, current, scale));
                double aWidth = scale * (.13 + .12 * (.5 + .5 * Math.sin(t * Math.TAU - time * .16)));
                double bWidth = scale * (.13 + .12 * (.5 + .5 * Math.sin(next * Math.TAU - time * .16)));
                float u = (float) (t * 6 - time * .04), v = (float) (next * 6 - time * .04);
                tubeSegment(pose, out, center.add(a), center.add(b), tangentA, tangentB, aWidth, bWidth, u, v, 10, color);
            }
        }
    }

    private static void waterStream(PoseStack.Pose pose, VertexConsumer out, Vec3 start, Vec3 end,
                                    double scale, float time, boolean lash, int color) {
        Vec3 direction = end.subtract(start);
        if (direction.lengthSqr() < .001) return;
        double reach = lash ? Math.min(1, (time + 1) / 2.5) : 1;
        Vec3 previous = start;
        double lastWidth = .042 * scale;
        for (int segment = 1; segment <= 16; segment++) {
            double t = segment / 16d;
            Vec3 point = start.lerp(end, t * reach).add(0, Math.sin(Math.PI * t) * scale * (lash ? .10 : .19), 0);
            double width = scale * (.035 + .095 * Math.sin(Math.PI * t));
            tubeSegment(pose, out, previous, point, direction, direction, lastWidth, width,
                    (segment - 1) * .16f - time * .07f, segment * .16f - time * .07f, 8, color);
            previous = point;
            lastWidth = width;
        }
    }

    private static void tubeSegment(PoseStack.Pose pose, VertexConsumer out, Vec3 a, Vec3 b, Vec3 aTangent, Vec3 bTangent,
                                    double aWidth, double bWidth, float u, float v, int sides, int color) {
        Vec3 aNormal = tubeNormal(aTangent), bNormal = tubeNormal(bTangent);
        Vec3 aBinormal = aNormal.cross(aTangent).normalize();
        Vec3 bBinormal = bNormal.cross(bTangent).normalize();
        for (int face = 0; face < sides; face++) {
            float lo = face / (float) sides, hi = (face + 1f) / sides;
            double loX = Math.cos(lo * Math.TAU), loY = .74 * Math.sin(lo * Math.TAU);
            double hiX = Math.cos(hi * Math.TAU), hiY = .74 * Math.sin(hi * Math.TAU);
            vertex(pose, out, a.add(aNormal.scale(aWidth * loX)).add(aBinormal.scale(aWidth * loY)), u, lo, color);
            vertex(pose, out, b.add(bNormal.scale(bWidth * loX)).add(bBinormal.scale(bWidth * loY)), v, lo, color);
            vertex(pose, out, b.add(bNormal.scale(bWidth * hiX)).add(bBinormal.scale(bWidth * hiY)), v, hi, color);
            vertex(pose, out, a.add(aNormal.scale(aWidth * hiX)).add(aBinormal.scale(aWidth * hiY)), u, hi, color);
        }
    }

    private static Vec3 tubeNormal(Vec3 tangent) {
        Vec3 normal = tangent.cross(Y).normalize();
        return normal.lengthSqr() < .1 ? new Vec3(1, 0, 0) : normal;
    }

    private static void tidalWall(PoseStack.Pose pose, VertexConsumer out, Vec3 start, Vec3 end,
                                  double width, float time, int color) {
        Vec3 aim = end.subtract(start).multiply(1, 0, 1).normalize();
        Vec3 side = Y.cross(aim);
        double height = 1 + Math.max(0, end.y - start.y);
        for (int column = 0; column < 20; column++) for (int row = 0; row < 8; row++) {
            float a = column / 10f - 1, b = (column + 1f) / 10 - 1;
            float c = row / 8f, d = (row + 1f) / 8;
            float u = column * .10f, v = c * 2 + time * .048f;
            vertex(pose, out, SpellMaterials.wavePoint(start, aim, side, width, time, a, c, height), u, v, color);
            vertex(pose, out, SpellMaterials.wavePoint(start, aim, side, width, time, b, c, height), u + .10f, v, color);
            vertex(pose, out, SpellMaterials.wavePoint(start, aim, side, width, time, b, d, height), u + .10f, v + .25f, color);
            vertex(pose, out, SpellMaterials.wavePoint(start, aim, side, width, time, a, d, height), u, v + .25f, color);
        }
    }

    private static void disc(PoseStack.Pose pose, VertexConsumer out, Vec3 at, double radius,
                             float time, int steps, int color) {
        for (int step = 0; step < steps; step++) {
            double a = step * Math.TAU / steps + time * .045, b = (step + 1) * Math.TAU / steps + time * .045;
            Vec3 ar = new Vec3(Math.cos(a), 0, Math.sin(a)), br = new Vec3(Math.cos(b), 0, Math.sin(b));
            ribbon(pose, out, at.add(ar.scale(radius * (1 + .02 * Math.sin(a * 6)))),
                    at.add(br.scale(radius * (1 + .02 * Math.sin(b * 6)))),
                    ar.scale(radius * .14), br.scale(radius * .14), step / 4f, (step + 1) / 4f, color);
        }
    }

    private static void shield(PoseStack.Pose pose, VertexConsumer out, Vec3 center, Vec3 forward,
                               double radius, float time, int steps, int color) {
        Vec3 side = Y.cross(forward).normalize();
        Vec3 up = forward.cross(side);
        for (int layer = 0; layer < 3; layer++) {
            double ring = radius * (1.18 - .27 * layer);
            Vec3 at = center.add(forward.scale(.07 + layer * .11));
            for (int step = 0; step < steps; step++) {
                double a = step * Math.TAU / steps + time * .06;
                double b = (step + 1) * Math.TAU / steps + time * .06;
                Vec3 ar = side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
                Vec3 br = side.scale(Math.cos(b)).add(up.scale(Math.sin(b)));
                ribbon(pose, out, at.add(ar.scale(ring)), at.add(br.scale(ring)),
                        ar.scale(radius * .16), br.scale(radius * .16), step / 6f, (step + 1) / 6f, color);
            }
        }
    }

    private static Vec3 crest(Vec3 center, Vec3 side, Vec3 forward, float t, double size) {
        return center.add(side.scale((2 * t - 1) * size * 1.35))
                .subtract(forward.scale((1 - Math.sin(Math.PI * t)) * size * .79));
    }

    static void limb(PoseStack.Pose pose, VertexConsumer out, float time, boolean storm, boolean fist) {
        limb(pose,out,time,storm,fist,7,0xffffff,1);
    }
    static void limb(PoseStack.Pose pose,VertexConsumer out,float time,boolean storm,boolean fist,int mask,int tint,double opacity){
        double radius = fist ? .24 : .19;
        if((mask&1)!=0)current(pose, out, new Vec3(0, -.44, 0), radius, fist ? .60 : .66, time, 0, 26, true, limbColor(0xbac7f8f9,tint,opacity));
        if((mask&2)!=0)current(pose, out, new Vec3(0, -.37, 0), radius * 1.16, .58, time, 1, 22, true, limbColor(0x8497e1e6,tint,opacity));
        if (storm&&(mask&4)!=0) current(pose, out, new Vec3(0, -.50, 0), radius * 1.4, .72, time, 2, 24, true, limbColor(0x98dffaff,tint,opacity));
    }
    private static int limbColor(int color,int tint,double opacity){
        return ((int)((color>>>24)*Math.clamp(opacity,0,1))<<24)|(((color>>16&255)*(tint>>16&255)/255)<<16)|(((color>>8&255)*(tint>>8&255)/255)<<8)|((color&255)*(tint&255)/255);
    }

    private static void current(PoseStack.Pose pose, VertexConsumer out, Vec3 center, double radius,
                                double height, float time, int layer, int steps, boolean even, int color) {
        for (int i = 0; i < steps; i++) {
            float t = i / (float) steps, next = (i + 1f) / steps;
            Vec3 a = spiral(center, radius, height, t, time, layer, even);
            Vec3 b = spiral(center, radius, height, next, time, layer, even);
            double width = Math.min(radius * .39, height * .19) * (.65 + layer * .11);
            ribbon(pose, out, a, b, Y.scale(width * Math.sin(Math.PI * t)),
                    Y.scale(width * Math.sin(Math.PI * next)), t * 2, next * 2, color);
        }
    }

    private static Vec3 spiral(Vec3 at, double radius, double height, float t, float time, int layer, boolean even) {
        double angle = Math.TAU * (1.55 + layer * .24) * t + layer * 2.399963 + time * (layer % 2 == 0 ? .21 : -.13);
        double flare = even ? .90 + .08 * Math.sin(t * Math.PI) : .14 + .86 * t;
        double r = radius * flare * (1 + .10 * Math.sin(3 * angle + t * 6));
        return at.add(r * Math.cos(angle), height * t, r * Math.sin(angle));
    }

    private static void shell(PoseStack.Pose pose, VertexConsumer out, Vec3 at, double radius,
                              float time, int layer, int steps, int color) {
        for (int band = 0; band < 4; band++) {
            double latitude = (band - 1.5) * .44;
            for (int i = 0; i < steps; i++) {
                float a = i / (float) steps, b = (i + 1f) / steps;
                double spin = time * (.10 + layer * .035) * (layer == 1 ? -1 : 1);
                double ax = a * Math.TAU + spin, bx = b * Math.TAU + spin;
                double aw = latitude + .17 * Math.sin(ax * 2 + band + time * .19);
                double bw = latitude + .17 * Math.sin(bx * 2 + band + time * .19);
                double width = .065 + layer * .021;
                vertex(pose, out, globe(at, radius, ax, aw - width), a * 3, 0, color);
                vertex(pose, out, globe(at, radius, ax, aw + width), a * 3, 1, color);
                vertex(pose, out, globe(at, radius, bx, bw + width), b * 3, 1, color);
                vertex(pose, out, globe(at, radius, bx, bw - width), b * 3, 0, color);
            }
        }
    }

    private static Vec3 globe(Vec3 at, double r, double angle, double elevation) {
        return at.add(r * Math.cos(angle) * Math.cos(elevation), r * Math.sin(elevation),
                r * Math.sin(angle) * Math.cos(elevation));
    }

    private static void ribbon(PoseStack.Pose pose, VertexConsumer out, Vec3 a, Vec3 b, Vec3 aw, Vec3 bw,
                               float u, float v, int color) {
        vertex(pose, out, a.subtract(aw), u, 0, color);
        vertex(pose, out, a.add(aw), u, 1, color);
        vertex(pose, out, b.add(bw), v, 1, color);
        vertex(pose, out, b.subtract(bw), v, 0, color);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, Vec3 point, float u, float v, int color) {
        point=VeilFxNativeDraw.rawPoint(point);color=VeilFxNativeDraw.rawColor(color);dev.maxmod.client.veilfx.VeilFxPickCapture.vertex(pose,new dev.maxmod.client.veilfx.VeilFxTransforms.V(point.x,point.y,point.z),color);
        out.addVertex(pose, (float)point.x, (float)point.y, (float)point.z).setColor(color).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xf000f0).setNormal(pose, 0, 1, 0);
    }
}
