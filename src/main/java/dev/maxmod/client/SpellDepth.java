package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MagicNetwork;
import java.util.List;
import java.util.function.DoubleUnaryOperator;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

final class SpellDepth {
    private static final Vec3 UP = new Vec3(0, 1, 0);
    private static final dev.maxmod.client.veilfx.VeilFxGraph.Renderer DEPTH=dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_DEPTH;

    private SpellDepth() {}

    static void submit(SubmitNodeCollector collector, PoseStack stack, Vec3 camera, List<SpellMaterials.Surface> effects) {
        var flows = effects.stream().filter(surface -> switch (surface.effect().effect()) {
            case BLUE_ORB, REVERSAL_WAVE, CERO, CERO_DOBLE, GRAN_CERO, KI_BEAM, SWEEP_BEAM, BLACK_WHIP,
                    QUINCY_ASCENSION, QUINCY_RISE -> true;
            default -> false;
        }).toList();
        if (!flows.isEmpty()) SpellGeometry.submit(collector, stack, PortalMaterials.FLOW, (pose, out) -> {
            for (var surface : flows) {
                Vec3 start = surface.effect().start().subtract(camera);
                Vec3 end = surface.effect().end().subtract(camera);
                VeilFxNativeDraw.raw(surface.effect(),start,end,surface.age(),dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_DEPTH,()->{
                switch (surface.effect().effect()) {
                    case BLUE_ORB, REVERSAL_WAVE -> gravityGem(pose, out, surface, start, end);
                    case CERO, CERO_DOBLE, GRAN_CERO, KI_BEAM, SWEEP_BEAM, BLACK_WHIP ->
                            beam(pose, out, surface, start, end);
                    default -> aura(pose, out, surface, start);
                }
                });
            }
        });

        if(dev.maxmod.client.veilfx.VeilFxBloom.legacyRequested()){
            var boosted=flows.stream().filter(s->VeilFxNativeDraw.extraBloom(s.effect(),s.age(),DEPTH)).toList();
            if(!boosted.isEmpty()&&dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())SpellGeometry.submitEmission(collector,stack,PortalMaterials.depthEmission(),(pose,out)->{
                for(var surface:boosted){
                    Vec3 start=surface.effect().start().subtract(camera),end=surface.effect().end().subtract(camera);
                    VeilFxNativeDraw.rawEmission(surface.effect(),start,end,surface.age(),DEPTH,()->{
                        switch(surface.effect().effect()){
                            case BLUE_ORB,REVERSAL_WAVE->gravityGem(pose,out,surface,start,end);
                            case CERO,CERO_DOBLE,GRAN_CERO,KI_BEAM,SWEEP_BEAM,BLACK_WHIP->beam(pose,out,surface,start,end);
                            default->{}
                        }
                    });
                }
            });
        }
        var hollowBeams=flows.stream().filter(s->s.effect().effect()==MagicNetwork.Effect.GRAN_CERO&&s.effect().origin().transformedGran()
                ||s.effect().effect()==MagicNetwork.Effect.CERO_DOBLE&&s.effect().origin().transformedDoble()).toList();
        if(!hollowBeams.isEmpty()&&dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
            SpellGeometry.submitEmission(collector,stack,PortalMaterials.depthEmission(),(pose,out)->{
                for(var s:hollowBeams){
                    Vec3 start=s.effect().start().subtract(camera),end=s.effect().end().subtract(camera);
                    VeilFxNativeDraw.raw(s.effect(),start,end,s.age(),DEPTH,()->hollowCore(pose,out,s,start,end));
                }
            });
        var rebirths = effects.stream().filter(surface -> VastoAwakeningVisual.supports(surface.effect().effect())).toList();
        if (!rebirths.isEmpty()) {
            SpellGeometry.submit(collector, stack, SpellSurfaces.WHITE.layer, (pose, out) -> {
                for (var surface : rebirths) VastoAwakeningVisual.draw(pose, out, camera, surface, false);
            });
            SpellGeometry.submit(collector, stack, PortalMaterials.FLOW, (pose, out) -> {
                for (var surface : rebirths) VastoAwakeningVisual.draw(pose, out, camera, surface, true);
            });
            if (dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
                SpellGeometry.submitEmission(collector, stack, PortalMaterials.vastoFlowEmission(), (pose, out) -> {
                    for (var surface : rebirths) VastoAwakeningVisual.draw(pose, out, camera, surface, true);
                });
        }

        var swirls = effects.stream().filter(surface -> surface.effect().effect() == MagicNetwork.Effect.PHASE_SWIRL).toList();
        if (!swirls.isEmpty()) SpellGeometry.submit(collector, stack, PortalMaterials.RIFT, (pose, out) -> {
            for (var surface : swirls) {
                Vec3 at = surface.effect().start().subtract(camera);
                float size = surface.effect().scale();
                double life = Math.clamp(surface.age() / 24, 0, 1);
                float envelope = (float) Math.pow(Math.sin(life * Math.PI), .70);
                double radius = Math.max(.45, Math.abs(size)) * (1.42 * envelope + .05) * .73;
                Vec3 front = SpellVisuals.riftFacing(at, surface.effect().end().subtract(camera));
                Vec3 across = side(front), up = front.cross(across);
                lens(pose, out, at.add(front.scale(radius * .18)), across, up,
                        radius, radius, 1.0, color(size < 0 ? 0x674379 : 0x77658c,
                                envelope * (.26f + .70f * (float) Math.min(1, at.length() / .8))));
            }
        });
    }

    private static void gravityGem(PoseStack.Pose pose, VertexConsumer out, SpellMaterials.Surface surface,
                                   Vec3 start, Vec3 end) {
        boolean blue = surface.effect().effect() == MagicNetwork.Effect.BLUE_ORB;
        float age = surface.age();
        if (!blue && age >= dev.maxmod.Spell.RED_ORB_FLIGHT + 4) return;
        double radius = blue ? Math.max(.35, surface.effect().scale())
                : age < dev.maxmod.Spell.RED_ORB_FLIGHT ? .19 + Math.min(age, 1.8) * .11
                : .44 + (age - dev.maxmod.Spell.RED_ORB_FLIGHT) * .11;
        Vec3 center = blue ? start : start.lerp(end, Math.clamp(.075 + (age - 1.8) / 4 * .925, .075, 1));
        int core = blue ? 0x3ca6ff : 0xff334e;
        int halo = blue ? 0x409afa : 0xed1637;
        float opacity = (blue ? .80f : .80f * Math.min(1, surface.opacity() * 1.5f))
                *AnimeArtVisuals.supportWeight(surface.effect(),start,end,age,surface.opacity());
        double direction = blue ? -1 : 1;
        int layers = dev.maxmod.CurseBalance.spatialLayers();
        if (layers >= 2) sphere(pose, out, center, radius * .49, age * direction * .19,
                color(blue ? 0x101c56 : 0x611021, opacity * .94f));
        sphere(pose, out, center, radius * .86, age * direction * .09, color(core, opacity));
        if (layers >= 3) sphere(pose, out, center, radius * 1.10, age * -direction * .15, color(halo, opacity * .58f));
    }

    private static void sphere(PoseStack.Pose pose, VertexConsumer out, Vec3 center, double radius, double clock, int tint) {
        int sectors = dev.maxmod.CurseBalance.meshSegments();
        int rings = Math.max(5, sectors / 2 + 1);
        for (int row = 0; row < rings; row++) for (int sector = 0; sector < sectors; sector++) {
            double lo = row / (double) rings, hi = (row + 1d) / rings;
            double a = sector / (double) sectors, b = (sector + 1d) / sectors;
            sphereVertex(pose, out, center, radius, a, lo, clock, tint);
            sphereVertex(pose, out, center, radius, b, lo, clock, tint);
            sphereVertex(pose, out, center, radius, b, hi, clock, tint);
            sphereVertex(pose, out, center, radius, a, hi, clock, tint);
        }
    }

    private static void sphereVertex(PoseStack.Pose pose, VertexConsumer out, Vec3 at, double radius,
                                     double u, double v, double clock, int tint) {
        double latitude = (v - .5) * Math.PI, turn = u * Math.TAU;
        double y = Math.sin(latitude), width = radius * Math.cos(latitude);
        vertex(pose, out, at.add(width * Math.cos(turn), y * radius, width * Math.sin(turn)),
                (float) (u + clock % 1), (float) (v * 2 - clock), tint);
    }

    private static void beam(PoseStack.Pose pose, VertexConsumer out, SpellMaterials.Surface surface, Vec3 start, Vec3 end) {
        if (start.distanceToSqr(end) < .001 || surface.opacity() < .015) return;
        var effect = surface.effect();
        if(effect.origin().transformedPointBlank())return;
        float age = surface.age(), fade = surface.opacity();
        float support = AnimeArtVisuals.supportWeight(effect,start,end,age,fade);
        if(AnimeArtVisuals.adaptiveBeam(effect.effect())&&support<=.002f)return;
        boolean whip = effect.effect() == MagicNetwork.Effect.BLACK_WHIP;
        boolean gran = effect.effect() == MagicNetwork.Effect.GRAN_CERO;
        boolean hollowGran=gran&&effect.origin().transformedGran();
        boolean ki = effect.effect() == MagicNetwork.Effect.KI_BEAM || effect.effect() == MagicNetwork.Effect.SWEEP_BEAM;
        boolean dual = effect.effect() == MagicNetwork.Effect.CERO_DOBLE;
        boolean sustained = dual && effect.scale() != 0;
        boolean hollowDoble=dual&&effect.origin().transformedDoble();
        double reach = AnimeArtVisuals.adaptiveBeam(effect.effect()) ?
                AnimeArtVisuals.beamReach(effect.effect(),effect.scale(),age) : whip || sustained ? 1 : .27 + age * .56;
        reach = Math.clamp(reach, 0, 1);
        Vec3 tip = start.lerp(end, reach);
        if (whip) {
            cylinder(pose, out, start, tip, 12, t -> (.152 - t * .046), color(0x033d2a, Math.min(1, fade * 1.4f)), age * .11f, 0);
            return;
        }

        double width = hollowDoble?Math.abs(effect.scale())*Math.sqrt(fade):gran ? net.minecraft.util.Mth.lerp(reach, .35, Math.max(.35, effect.scale()))
                : (ki ? (effect.scale() > 0 ? effect.scale() : 1.12)
                : .58 * Math.max(1, Math.abs(effect.scale()))) * Math.sqrt(fade);
        DoubleUnaryOperator shape = t -> gran ? SpellVisuals.granRadius(width, t)
                : width * ((ki ? .42 : .31) + (ki ? .58 : .69) * Math.min(1, t * 4)) * roundedTip(t);
        int hue = switch (effect.effect()) {
            case GRAN_CERO -> hollowGran?0xff345c:0x97e8ff;
            case KI_BEAM, SWEEP_BEAM -> 0x417dff;
            case CERO_DOBLE -> effect.scale() < 0 ? 0xf02146 : 0xff8c27;
            default -> 0xff2746;
        };
        int plasma = gran ? (hollowGran?0xff869b:0xc2f0ff) : ki ? 0x71baff : dual && effect.scale() >= 0 ? 0xffb34d : 0xff4359;
        double distance = Math.min(start.lengthSqr(), tip.lengthSqr());
        int sides = ki ? 16 : Math.max(8, dev.maxmod.HollowBalance.beamSides() / (distance > 1024 ? 2 : 1));
        cylinder(pose, out, start, tip, sides, t -> shape.applyAsDouble(t) * .52,
                color(0xffffff, Math.min(1f, fade * 1.85f) * (AnimeArtVisuals.adaptiveBeam(effect.effect())?support:(support<1?.55f:1))), 0, 2);
        if (!ki) {
            cylinder(pose, out, start, tip, sides, t -> shape.applyAsDouble(t) * .73,
                    color(hollowDoble?0x31071d:gran ? (hollowGran?0x35071d:0x24598f) : dual && effect.scale() >= 0 ? 0x8d310e : 0x66102b, fade * .83f * support),
                    -age * .29f, 0);
            cylinder(pose, out, start, tip, sides, t -> shape.applyAsDouble(t) * 1.45,
                    color(hue, fade * .23f * support), age * .23f, 0);
        }
        cylinder(pose, out, start, tip, sides, t -> shape.applyAsDouble(t) * .84,
                color(plasma, Math.min(.92f, fade * 1.24f) * support), age * .24f, 0);
        cylinder(pose, out, start, tip, sides, t -> shape.applyAsDouble(t) * (1.08 + .05 * Math.sin(t * 19 - age * .54)),
                color(hue, fade * .63f * support), age * .42f, 0);
    }

    private static void hollowCore(PoseStack.Pose pose,VertexConsumer out,SpellMaterials.Surface surface,Vec3 start,Vec3 end){
        if(start.distanceToSqr(end)<.001||surface.opacity()<.015)return;
        var v=surface.effect();
        boolean gran=v.effect()==MagicNetwork.Effect.GRAN_CERO;
        double reach=AnimeArtVisuals.beamReach(v.effect(),v.scale(),surface.age());
        Vec3 tip=start.lerp(end,Math.clamp(reach,0,1));
        if(start.distanceToSqr(tip)<.001)return;
        float fade=surface.opacity();
        double width=gran?net.minecraft.util.Mth.lerp(reach,.35,Math.max(.35,v.scale())):Math.abs(v.scale())*Math.sqrt(fade);
        DoubleUnaryOperator shape=t->gran?SpellVisuals.granRadius(width,t):width*(.31+.69*Math.min(1,t*4))*roundedTip(t);
        int sides=Math.max(8,dev.maxmod.HollowBalance.beamSides()/2);
        cylinder(pose,out,start,tip,sides,t->shape.applyAsDouble(t)*.52,color(0xffffff,Math.min(1,fade*1.85f)),0,2);
    }

    private static double roundedTip(double t) {
        if (t <= .90) return 1;
        double cap = (t - .90) / .10;
        return Math.sqrt(Math.max(0, 1 - cap * cap));
    }

    private static void cylinder(PoseStack.Pose pose, VertexConsumer out, Vec3 start, Vec3 end, int sides,
                                 DoubleUnaryOperator radius, int tint, float clock, float uOffset) {
        Vec3 axis = end.subtract(start).normalize();
        Vec3 x = side(axis), y = axis.cross(x);
        double length = start.distanceTo(end);
        int rings = Math.clamp((int) Math.ceil(length * .78), 8, 44);
        for (int row = 0; row < rings; row++) {
            double a = row / (double) rings, b = (row + 1d) / rings;
            Vec3 low = start.lerp(end, a), high = start.lerp(end, b);
            double lower = radius.applyAsDouble(a), upper = radius.applyAsDouble(b);
            float v0 = (float) (a * length * .50) - clock, v1 = (float) (b * length * .50) - clock;
            for (int n = 0; n < sides; n++) {
                double u = n / (double) sides, v = (n + 1d) / sides;
                Vec3 left = radial(x, y, u), right = radial(x, y, v);
                vertex(pose, out, low.add(left.scale(lower)), uOffset + (float) u, v0, tint);
                vertex(pose, out, low.add(right.scale(lower)), uOffset + (float) v, v0, tint);
                vertex(pose, out, high.add(right.scale(upper)), uOffset + (float) v, v1, tint);
                vertex(pose, out, high.add(left.scale(upper)), uOffset + (float) u, v1, tint);
            }
        }
    }

    private static void aura(PoseStack.Pose pose, VertexConsumer out, SpellMaterials.Surface surface, Vec3 feet) {
        MagicNetwork.Visual effect = surface.effect();
        float time = surface.age(), opacity = surface.opacity();
        double size = SpellVisuals.auraSize(effect);
        double width, height;
        int rgb;
        switch (effect.effect()) {
            case SAIYAN_AURA, SAIYAN_CHARGE -> {
                double strength = effect.effect() == MagicNetwork.Effect.SAIYAN_AURA ? 1 : effect.scale();
                width = (.59 + .40 * strength) * size;
                height = (1.58 + 1.42 * strength) * size;
                rgb = 0xffdc66;
                opacity = .72f;
            }
            case LEGENDARY_AURA, LEGENDARY_RISE -> {
                boolean entry = effect.effect() == MagicNetwork.Effect.LEGENDARY_RISE;
                width = (entry ? .42 + Math.min(1, time / 75) * 1.08 : .76 + effect.scale() * .086) * size;
                height = width * 2.85;
                rgb = 0x68f325;
                opacity = entry ? Math.min(.78f, .13f + time * .009f) : .75f;
            }
            case FINAL_EXPLOSION_CHARGE -> {
                width = (.76 + effect.scale() * 1.27) * size;
                height = (2.8 + effect.scale() * 5.1) * size;
                rgb = 0xffd659;
                opacity = .35f;
            }
            case QUINCY_ASCENSION, QUINCY_RISE -> {
                boolean risen = effect.effect() == MagicNetwork.Effect.QUINCY_RISE;
                double rise = risen ? 1 : Math.clamp((time - 12) / 15, 0, 1);
                if (rise > 0) cylinder(pose, out, feet, feet.add(0, 38 * rise, 0), 16,
                        t -> .87 - .62 * t, color(dev.maxmod.FormColors.rgb((int) effect.scale(), 0x86d7ff), opacity * .62f),
                        time * .19f, 0);
                return;
            }
            default -> { return; }
        }
        if (effect.effect() != MagicNetwork.Effect.FINAL_EXPLOSION_CHARGE) {
            SaiyanFlames.draw(pose, out, feet, width, height, time, opacity, rgb);
            return;
        }
        int tint = color(rgb, opacity);
        for (int row = 0; row < 11; row++) {
            double a = row / 11d, b = (row + 1) / 11d;
            for (int column = 0; column < 24; column++) {
                double u = column / 24d, v = (column + 1) / 24d;
                auraVertex(pose, out, feet, width, height, time, a, u, tint);
                auraVertex(pose, out, feet, width, height, time, a, v, tint);
                auraVertex(pose, out, feet, width, height, time, b, v, tint);
                auraVertex(pose, out, feet, width, height, time, b, u, tint);
            }
        }
    }

    private static void auraVertex(PoseStack.Pose pose, VertexConsumer out, Vec3 feet, double width, double height,
                                   float time, double rise, double turn, int tint) {
        Vec3 at = SpellVisuals.auraPoint(feet, width * .88, height * .98, time, rise, turn * Math.TAU);
        vertex(pose, out, at, (float) turn, (float) (rise * 2.3 - time * .13), tint);
    }

    static void lens(PoseStack.Pose pose, VertexConsumer out, Vec3 center, Vec3 across, Vec3 up,
                     double width, double height, double power, int tint) {
        // A fixed world-space aperture masks the camera-dependent interior.
        for (int n = 0; n < 32; n++) {
            double a = n / 32d, b = (n + 1d) / 32;
            for (int band = 0; band < 4; band++) {
                double low = band / 4d, high = (band + 1d) / 4;
                lensVertex(pose, out, center, across, up, width, height, power, a, low, tint);
                lensVertex(pose, out, center, across, up, width, height, power, b, low, tint);
                lensVertex(pose, out, center, across, up, width, height, power, b, high, tint);
                lensVertex(pose, out, center, across, up, width, height, power, a, high, tint);
            }
        }
    }

    private static void lensVertex(PoseStack.Pose pose, VertexConsumer out, Vec3 center, Vec3 across, Vec3 up,
                                   double width, double height, double power, double turn, double r, int tint) {
        double angle = turn * Math.TAU;
        double x = r * Math.cos(angle), y = r * Math.sin(angle) * Math.pow(Math.abs(Math.sin(angle)), power - 1);
        vertex(pose, out, center.add(across.scale(width * x)).add(up.scale(height * y)),
                (float) (.5 + x * .5), (float) (.5 + y * .5), tint);
    }

    private static Vec3 radial(Vec3 x, Vec3 y, double turn) {
        return x.scale(Math.cos(turn * Math.TAU)).add(y.scale(Math.sin(turn * Math.TAU)));
    }

    private static Vec3 side(Vec3 axis) {
        Vec3 x = UP.cross(axis).normalize();
        return x.lengthSqr() < .01 ? new Vec3(1, 0, 0) : x;
    }

    static int color(int rgb, float alpha) {
        return Math.round(Math.clamp(alpha, 0, 1) * 255) << 24 | rgb;
    }

    static void vertex(PoseStack.Pose pose, VertexConsumer out, Vec3 at, float u, float v, int color) {
        at=VeilFxNativeDraw.rawPoint(at);color=VeilFxNativeDraw.rawColor(color);VeilFxNativeDraw.rawPick(pose,at,color);
        out.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor(color).setUv(u, v)
                .setOverlay(VeilFxNativeDraw.rawOverlay(OverlayTexture.NO_OVERLAY)).setLight(0xf000f0).setNormal(pose, 0, 1, 0);
    }
}
