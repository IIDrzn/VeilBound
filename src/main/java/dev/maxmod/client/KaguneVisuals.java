package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MagicNetwork.Effect;
import dev.maxmod.client.veilfx.VeilFxMoveProfiles;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/** Terrain-attached solid maws and blades, with separate animated crimson seams. */
public final class KaguneVisuals {
    public static final int BURROW_LAUNCH = 6;
    public static final int BURROW_EXIT = 26;
    public static final int BURROW_TICKS = 32;
    public static final int TUNNEL_TICKS = 10;
    public static final int PILLAR_TICKS = 18;
    private static final int SEGMENTS = 14;
    private static final Vec3 UP = KaguneMesh.UP;

    private KaguneVisuals() {}

    static boolean supports(Effect effect) {
        return effect == Effect.KAGUNE_MANIFEST || effect == Effect.KAGUNE_GROUND;
    }

    public static int dragonPhase(float age) {
        return age < BURROW_LAUNCH ? 1 : age < BURROW_EXIT ? 2 : 3;
    }

    public static int phaseOffset(float scale) {
        return scale >= 3 ? BURROW_EXIT : scale >= 2 ? BURROW_LAUNCH : 0;
    }

    static void submit(SubmitNodeCollector collector, PoseStack stack, Vec3 camera, List<SpellMaterials.Surface> all) {
        var effects = all.stream().filter(surface -> supports(surface.effect().effect())).toList();
        if (effects.isEmpty()) return;
        SpellGeometry.submit(collector, stack, KaguneMesh.SOLID, (pose, output) -> {
            for (var effect : effects) draw(pose, output, camera, effect, false);
        });
        SpellGeometry.submit(collector, stack, PortalMaterials.BLOOD, (pose, output) -> {
            for (var effect : effects) draw(pose, output, camera, effect, true);
        });
        if (dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())
            SpellGeometry.submitEmission(collector, stack, PortalMaterials.contactEmission(), (pose, output) -> {
                for (var effect : effects) draw(pose, output, camera, effect, true);
            });
    }

    private static void draw(PoseStack.Pose pose, VertexConsumer output, Vec3 camera,
                             SpellMaterials.Surface surface, boolean emissive) {
        var visual = surface.effect();
        Vec3 start = visual.start().subtract(camera);
        Vec3 end = visual.end().subtract(camera);
        var style = VeilFxMoveProfiles.style(visual);
        if (style.opacity() < .02) return;
        var mesh = new KaguneMesh(pose, output, 0xa000a0, point -> style.point(point, start));
        var seam = new SpellSurfaces.Writer(pose, output, surface.age() * .041f);
        seam.deform(point -> style.point(point, start));
        seam.opacityScale((float) style.opacity());
        if (visual.effect() == Effect.KAGUNE_MANIFEST) {
            var preview = VeilFxMoveProfiles.rawPreview();
            float age = preview != null && preview.visual() == visual ? preview.age() + phaseOffset(visual.scale()) : surface.age();
            dragon(mesh, seam, start, end, age, emissive);
        } else if (dev.maxmod.KaguneTechnique.visual(visual.scale())!=null) {
            technique(mesh,seam,start,end,surface.age(),dev.maxmod.KaguneTechnique.visual(visual.scale()),emissive);
        } else if(visual.scale()<=-5f&&visual.scale()>=-9f){
            double growth=visual.scale()==-5f?1:Math.max(.18,(-visual.scale()-5)*.25);
            Vec3 tip=start.add(.18*Math.sin(surface.age()*.26),1.4*growth,.18*Math.cos(surface.age()*.26));
            if(!emissive){
                var frame=KaguneMesh.Basis.along(tip.subtract(start));
                mesh.keel(start,start.lerp(tip,.55),frame,.23*growth,.17*growth,.18*growth,.12*growth,KaguneMesh.CARAPACE,KaguneMesh.CREST);
                mesh.keel(start.lerp(tip,.55),tip,frame,.18*growth,.12*growth,.005,.005,KaguneMesh.BLADE,KaguneMesh.CREST);
            }else{
                ring(seam,start,.34+.38*growth,.8,surface.age());
                strip(seam,start,tip,new Vec3(.035,0,0),0xdfff4169,0x00341022);
            }
        } else if(visual.scale()==-10f){
            if(emissive)strip(seam,start,end,new Vec3(0,.055,0),0xdfff4169,0x00341022);
        } else if(visual.scale()==-12f){
            Vec3 axis=end.subtract(start);
            double w=Math.sin(Math.PI*Math.clamp(surface.age()/10d,0,1));
            if(axis.lengthSqr()>.01&&w>.02){
                var basis=KaguneMesh.Basis.along(axis);
                Vec3 tip=start.lerp(end,Math.min(1,surface.age()/5d));
                if(emissive)strip(seam,start,tip,basis.up().scale(.045*w),0xdfff4169,0x00341022);
                else mesh.keel(start,tip,basis,.17*w,.12*w,.002,.002,KaguneMesh.CARAPACE,KaguneMesh.CREST);
            }
        } else if(visual.scale()==-11f){
            Vec3 direction=end.subtract(start);
            if(direction.lengthSqr()>.01){
                var frame=KaguneMesh.Basis.along(direction);
                double w=Math.sin(Math.PI*Math.clamp(surface.age()/10d,0,1));
                Vec3 mid=start.lerp(end,.5).add(frame.side().scale(.8*w));
                if(emissive)strip(seam,mid,end,frame.up().scale(.1*w),0xdfff4169,0x00341022);
                else mesh.keel(mid,end,frame,.32*w,.10*w,.002,.002,KaguneMesh.BLADE,KaguneMesh.CREST);
            }
        } else if (visual.scale() == -4f) {
            rangedBlade(mesh,seam,start,end,surface.age(),emissive);
        } else if (visual.scale() == -3f) {
            double grow=Math.min(ease(surface.age()/2.0),ease((10-surface.age())/4.0));
            Vec3 direction=end.subtract(start).normalize();
            if(grow>.02 && direction.lengthSqr()>.01 && !emissive)
                dragonHead(mesh,start.lerp(end,.46),direction,.78*grow,surface.age());
        } else if (visual.scale() > 0) {
            pillar(mesh, seam, start, end, surface.age(), emissive);
        } else if (emissive) {
            tunnel(seam, start, end, surface.age(), visual.scale() > -.6f);
        }
    }

    /** Variant-native 3D impact geometry, with independent authored phase and bloom. */
    private static void technique(KaguneMesh mesh,SpellSurfaces.Writer out,Vec3 start,Vec3 end,float age,
                                  dev.maxmod.KaguneTechnique.Visual visual,boolean emissive){
        var v=visual.variant();int slot=visual.slot();
        double fade=1-ease((age-visual.duration()+5)/5d);
        if(age<0||fade<.02)return;
        if(visual.enhanced()&&emissive&&age<12)ring(out,start.add(0,-.9,0),.5+age*.28,fade*.85,age);
        Vec3 direction=end.subtract(start);
        if(direction.lengthSqr()<.01)direction=new Vec3(0,0,1);
        var frame=KaguneMesh.Basis.along(direction);
        if(slot==0){
            // The live attached appendages supply the propulsion pose; this is the surface-contact accent.
            if(emissive && (v==dev.maxmod.KaguneTechnique.LARGE||v==dev.maxmod.KaguneTechnique.CLAW||v.shape==dev.maxmod.KaguneForm.CENTIPEDE))
                ring(out,start.add(0,-.90,0),.35+age*.18,fade*.75,age);
            return;
        }
        if(slot==1&&(v==dev.maxmod.KaguneTechnique.LARGE||v==dev.maxmod.KaguneTechnique.REFINED))return; // server emits actual pillar(s)
        if(slot==2&&v==dev.maxmod.KaguneTechnique.REFINED)return; // individual server-timed ground contacts
        if(slot==2&&v==dev.maxmod.KaguneTechnique.MULTI)return; // individual server-timed blade packets
        // Short-lived impact crescents, never a second full-size detached Kagune.
        double tick=slot==1?age-8:age%v.interval;
        double weight=Math.sin(Math.PI*Math.clamp(tick/5,0,1))*fade;
        if(weight<.025)return;
        int count=slot==1?Math.min(6,v.limbs):v==dev.maxmod.KaguneTechnique.FRAYED?3:1;
        Vec3 axis=direction.normalize();
        for(int i=0;i<count;i++){
            double turn=Math.TAU*i/count+age*.12;
            Vec3 offset=frame.side().scale(Math.cos(turn)*.55).add(frame.up().scale(Math.sin(turn)*.45));
            Vec3 center=slot==1?end:start.add(axis.scale(Math.min(direction.length(),2.8)));
            Vec3 a=center.add(offset).subtract(axis.scale(.70*weight));
            Vec3 b=center.add(offset.scale(.22)).add(axis.scale(.45*weight));
            if(emissive)strip(out,a,b,frame.up().scale(.035+.045*weight),(int)(210*weight)<<24|0xff4169,0x00341022);
            else if(slot==1&&v.shape.dragon())mesh.taper(a,b,.075*weight,.035*weight,.002,.002,KaguneMesh.BLADE);
        }
    }

    private static void rangedBlade(KaguneMesh mesh,SpellSurfaces.Writer out,Vec3 start,Vec3 end,float age,boolean emissive){
        Vec3 delta=end.subtract(start);
        if(delta.lengthSqr()<.01)return;
        Vec3 axis=delta.normalize();
        var frame=KaguneMesh.Basis.along(axis);
        double progress=Math.clamp(age/7d,0,1);
        double strength=1-ease((age-7)/3d);
        if(strength<.02)return;
        Vec3 tip=start.lerp(end,progress),hilt=tip.subtract(axis.scale(Math.min(start.distanceTo(tip),Math.min(2.25,delta.length())*strength)));
        if(hilt.distanceToSqr(tip)<.002)return;
        Vec3 middle=hilt.lerp(tip,.28);
        if(!emissive){
            mesh.keel(hilt,middle,frame,.18*strength,.075*strength,.23*strength,.08*strength,KaguneMesh.CARAPACE,KaguneMesh.CREST);
            mesh.keel(middle,tip,frame,.23*strength,.08*strength,.002,.002,KaguneMesh.BLADE,KaguneMesh.CREST);
        }else for(int side:new int[]{-1,1}){
            Vec3 edge=middle.add(frame.side().scale(side*.23*strength));
            strip(out,edge,tip,frame.up().scale(.035*strength),(int)(strength*230)<<24|0xfc4168,0x00341022);
        }
    }

    private static void dragon(KaguneMesh mesh, SpellSurfaces.Writer out, Vec3 start, Vec3 end,
                               float age, boolean emissive) {
        Vec3 forward = end.subtract(start);
        if (forward.horizontalDistanceSqr() < .001) forward = new Vec3(0, 0, 1);
        forward = forward.multiply(1, 0, 1).normalize();
        Vec3 side = forward.cross(UP);
        double travel = Math.clamp((age - BURROW_LAUNCH) / (BURROW_EXIT - BURROW_LAUNCH), 0, 1);
        double birth = ease(age / BURROW_LAUNCH);
        double settle = ease((BURROW_TICKS - age) / (BURROW_TICKS - BURROW_EXIT));
        double strength = Math.min(birth, settle);
        if (strength <= .014) return;
        Vec3 anchor = start.lerp(end, travel);
        Vec3[] spine = new Vec3[SEGMENTS + 1];
        for (int i = 0; i <= SEGMENTS; i++) {
            double tail = i / (double) SEGMENTS;
            double arch = Math.sin(tail * Math.PI);
            double rise = (1.58 - 2.55 * tail + .51 * Math.sin(age * .54 - tail * 9) * arch) * strength;
            spine[i] = anchor.subtract(forward.scale(tail * (1.22 + 6.8 * strength)))
                    .add(side.scale(Math.sin(age * .46 - tail * 9) * arch * .71 * strength))
                    .add(0, rise, 0);
        }
        var head = spine[0];
        for (int i = SEGMENTS; i > 0; i--) {
            Vec3 from = spine[i], to = spine[i - 1];
            double tail = i / (double) SEGMENTS;
            double radius = strength * (.24 + .56 * Math.pow(1 - tail, .81));
            if (from.y < anchor.y - .24 && to.y < anchor.y - .24) continue;
            if (emissive) {
                var frame = KaguneMesh.Basis.along(to.subtract(from));
                for (int sign : new int[] {-1, 1}) {
                    Vec3 rib = frame.point(from, sign * radius * .92, radius * .14, 0);
                    Vec3 edge = frame.point(from.lerp(to, .88), sign * radius * .99, radius * .19, 0);
                    int glow = (int) ((.70 + .22 * Math.sin(i * .9 - age * .46)) * strength * 255) << 24 | 0xfc4168;
                    strip(out, rib, edge, frame.up().scale(.045 * strength), glow, 0x00341022);
                }
            } else {
                mesh.taper(from, to, radius * .76, radius * .55, radius * .83, radius * .61, KaguneMesh.JOINT);
                Vec3 crown = from.add(0, radius * .12, 0);
                mesh.plate(crown.lerp(to, .12), to.lerp(crown, .10), radius, radius * .61,
                        i % 3 == 0 ? KaguneMesh.CREST : KaguneMesh.CARAPACE);
                if (i % 2 == 0 && tail < .85) {
                    Vec3 top = crown.lerp(to, .57).add(0, radius * .43, 0);
                    Vec3 tip = top.subtract(forward.scale(radius * .42)).add(0, radius * .48, 0);
                    mesh.taper(top, tip, radius * .27, radius * .20, .015, .011, KaguneMesh.STINGER);
                }
            }
        }
        if (emissive) {
            double radius = .47 + (2.33 + Math.sin(age * .8) * .23) * strength;
            ring(out, anchor.add(0, .055, 0), radius, strength * .88, age);
            for (int i = 0; i < 11; i++) {
                double t = i / 11.0;
                double turn = i * 2.399963 + age * .063;
                Vec3 direction = radial(turn);
                Vec3 footing = anchor.add(direction.scale((.42 + t * 1.31) * strength));
                Vec3 tip = footing.add(direction.scale((.13 + t * .54) * strength))
                        .add(0, (.26 + t * 1.10) * strength, 0);
                strip(out, footing, tip, UP.cross(direction).scale(.035 + .044 * t),
                        (int) (strength * 165) << 24 | 0xf23361, 0x002e1228);
            }
        } else {
            dragonHead(mesh, head, forward, strength, age);
        }
    }

    private static void dragonHead(KaguneMesh mesh, Vec3 origin, Vec3 forward, double scale, float age) {
        var frame = KaguneMesh.Basis.along(forward);
        Vec3 brow = frame.point(origin, 0, .19 * scale, .40 * scale);
        Vec3 snout = frame.point(origin, 0, .03 * scale, 1.26 * scale);
        Vec3 jaw = frame.point(origin, 0, -.31 * scale, .13 * scale);
        double bite = (.34 + .18 * Math.sin(age * .68)) * scale;
        mesh.plate(frame.point(origin, 0, 0, -.54 * scale), brow, .85 * scale, .51 * scale, KaguneMesh.CARAPACE);
        mesh.taper(brow, snout, .72 * scale, .36 * scale, .35 * scale, .24 * scale, KaguneMesh.CREST);
        mesh.taper(jaw, frame.point(snout, 0, -bite, .075), .63 * scale, .18 * scale,
                .31 * scale, .135 * scale, KaguneMesh.UNDERPLATE);
        for (int side = -1; side <= 1; side += 2) {
            Vec3 cheek = frame.point(brow, side * .713 * scale, .025 * scale, .10 * scale);
            Vec3 corner = frame.point(brow, side * .47 * scale, -.067 * scale, .61 * scale);
            mesh.eye(frame, cheek, side, .165 * scale);
            mesh.eye(frame, corner, side, .092 * scale);
            Vec3 horn = frame.point(brow, side * .50 * scale, .38 * scale, -.34 * scale);
            mesh.taper(horn, frame.point(horn, side * .28 * scale, .57 * scale, -.32 * scale),
                    .20 * scale, .16 * scale, .014, .021, KaguneMesh.STINGER);
            for (int tooth = 0; tooth < 3; tooth++) {
                Vec3 base = frame.point(brow, side * (.55 - .078 * tooth) * scale,
                        -.12 * scale, (.17 + .20 * tooth) * scale);
                mesh.taper(base, base.add(0, -.215 * scale, -.035 * scale),
                        .072 * scale, .049 * scale, .01, .01, KaguneMesh.BLADE);
            }
        }
    }

    private static void pillar(KaguneMesh mesh, SpellSurfaces.Writer out, Vec3 start, Vec3 end,
                               float age, boolean emissive) {
        double growth = Math.min(ease((age + .44) / 4.5), ease((PILLAR_TICKS - age) / 6));
        if (growth <= .016) return;
        Vec3 delta = end.subtract(start);
        double radius = (.18 + delta.length() * .056) * growth;
        Vec3 tip = start.add(delta.scale(growth)).add(.19 * growth, 0, .14 * growth);
        Vec3 knuckle = start.lerp(tip, .56).add(-.07, 0, .06);
        if (emissive) {
            ring(out, start.add(0, .048, 0), .21 + growth * .61, .70 * growth, age);
            for (int side = -1; side <= 1; side += 2) {
                Vec3 a = start.add(side * radius, .05, 0);
                Vec3 b = tip.add(side * .035, 0, 0);
                strip(out, a, b, new Vec3(0, 0, radius * .32), (int) (215 * growth) << 24 | 0xfc4e70, 0x00341022);
            }
        } else {
            mesh.plate(start, knuckle, radius, radius * .68, KaguneMesh.MUSCLE);
            mesh.taper(knuckle, tip, radius * .89, radius * .55, .01, .008, KaguneMesh.STINGER);
            for (int sign : new int[] {-1, 1}) {
                Vec3 origin = start.lerp(knuckle, .66).add(sign * radius * .37, 0, 0);
                mesh.taper(origin, origin.lerp(tip, .37).add(sign * radius * 1.18, .09, radius * .47),
                        radius * .48, radius * .37, .013, .01, KaguneMesh.BLADE);
            }
        }
    }

    private static void tunnel(SpellSurfaces.Writer out, Vec3 start, Vec3 end, float age, boolean marker) {
        if (marker) {
            ring(out, end.add(0, .039, 0), .24 + age * .017, .48 * (1 - ease(age / 16)), age);
            return;
        }
        Vec3 direction = end.subtract(start).multiply(1, 0, 1).normalize();
        Vec3 side = direction.cross(UP);
        double head = Math.clamp(age / 8.0, .035, 1);
        double first = Math.max(0, head - .54);
        for (int i = 0; i < 12; i++) {
            double a = first + (head - first) * i / 12, b = first + (head - first) * (i + 1) / 12;
            Vec3 from = start.lerp(end, a).add(0, .053, 0).add(side.scale(Math.sin(a * 36) * .14));
            Vec3 to = start.lerp(end, b).add(0, .064, 0).add(side.scale(Math.sin(b * 36) * .14));
            strip(out, from, to, side.scale(.015 + .025 * i / 12d), 0xffdc314e, 0x00221726);
        }
    }

    private static void ring(SpellSurfaces.Writer out, Vec3 center, double radius, double alpha, float age) {
        for (int i = 0; i < 32; i++) {
            if (i % 8 == 7) continue;
            double a = i * Math.TAU / 32, b = (i + 1) * Math.TAU / 32;
            Vec3 from = center.add(radial(a).scale(radius + .023 * Math.sin(a * 7 + age)));
            Vec3 to = center.add(radial(b).scale(radius + .023 * Math.sin(b * 7 + age)));
            strip(out, from, to, radial((a + b) * .5).scale(.055), (int) (238 * alpha) << 24 | 0xe93058, 0x003a1522);
        }
    }

    private static void strip(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 edge, int ink, int falloff) {
        out.vertex(a.subtract(edge), falloff, 0, 0);
        out.vertex(a.add(edge), ink, 1, 0);
        out.vertex(b.add(edge), ink, 1, 1);
        out.vertex(b.subtract(edge), falloff, 0, 1);
    }

    private static Vec3 radial(double turn) { return new Vec3(Math.cos(turn), 0, Math.sin(turn)); }

    private static double ease(double t) {
        double x = Math.clamp(t, 0, 1);
        return x * x * (3 - 2 * x);
    }
}
