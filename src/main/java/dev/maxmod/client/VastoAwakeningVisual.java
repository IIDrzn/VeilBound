package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.HollowRebirth;
import dev.maxmod.MagicNetwork.Effect;
import net.minecraft.world.phys.Vec3;

/** The dark silhouette and travelling red current are rendered as separate surfaces. */
final class VastoAwakeningVisual {
    static final int RISE_TICKS = 36;
    private static final int INK = 0x140813;
    private static final int WINE = 0x67091e;
    private static final int SCARLET = 0xe92143;
    private static final int HOT = 0xff697b;
    private static final Vec3 UP = new Vec3(0, 1, 0);

    private VastoAwakeningVisual() {}

    static boolean supports(Effect effect) {
        return effect == Effect.REBIRTH_RITUAL || effect == Effect.REBIRTH_RISE;
    }

    static void draw(PoseStack.Pose pose, VertexConsumer vertices, Vec3 camera,
                     SpellMaterials.Surface surface, boolean current) {
        var effect = surface.effect();
        Vec3 feet = effect.start().subtract(camera);
        double size = effect.scale() == 0 ? 1 : Math.abs(effect.scale());
        Vec3 chest = effect.source() >= 0 ? effect.end().subtract(camera) : feet.add(0, 1.24 * size, 0);
        var out = new SpellSurfaces.Writer(pose, vertices, 0);
        out.moveStyle(effect,feet);
        float age = surface.age();
        var group=current?dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_VASTO_FLOW:dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_VASTO_INK;
        VeilFxNativeDraw.draw(out,effect,feet,new Vec3(1,0,0),UP,new Vec3(0,0,1),age,new dev.maxmod.client.veilfx.VeilFxGraph.Renderer[]{group},mask->{
        out.pickPrimitive(group);
        if (effect.scale() < 0) {
            if (effect.effect() == Effect.REBIRTH_RITUAL) concentrate(out, feet, chest, size, age, current);
            else controlledReveal(out, feet, chest, size, age, current);
        } else if (effect.effect() == Effect.REBIRTH_RITUAL) {
            ritual(out, feet, chest, size, age, current);
        } else {
            rise(out, feet, chest, size, age, current);
        }
        });
    }

    private static void concentrate(SpellSurfaces.Writer out, Vec3 feet, Vec3 chest, double size, float age,
                                    boolean current) {
        double life = age / dev.maxmod.Spell.SUDO_VASTO_WINDUP;
        double strength = ease(life / .28) * (1 - ease((life - .93) / .07));
        double gather = ease(life);
        for (int i = 0; i < 3; i++) {
            double turn = i * Math.TAU / 3 - age * .11;
            tendril(out, feet, chest, turn, size * (.32 + gather * 1.23),
                    size * (.74 - gather * .21), size * (.09 + gather * .04),
                    i, age, strength * .64, current);
        }
        if (current) {
            gather(out, feet, chest, size * .59, age, strength * (.42 + .46 * gather));
            pressureRing(out, feet, size * (.68 - .23 * gather), size * .065, age,
                    strength * .55, WINE, SCARLET, true);
            focus(out, chest, size * (.04 + .09 * gather), age, strength * .56, true);
        }
    }

    private static void controlledReveal(SpellSurfaces.Writer out, Vec3 feet, Vec3 chest, double size,
                                         float age, boolean current) {
        double impactTick = MagicClient.SUDO_MASK_REVEAL_TICK;
        double opening = ease((age - impactTick + 2) / 9);
        double fade = 1 - ease((age - impactTick) / (MagicClient.SUDO_REVEAL_TICKS - impactTick));
        double lift = ease(age / impactTick);
        double strength = (.46 + opening * .54) * fade;
        for (int i = 0; i < 4; i++) {
            double turn = i * Math.TAU / 4 - age * .13;
            double height = size * (.66 + lift * (.94 + i % 3 * .18));
            double radius = size * (.53 + opening * (1.1 + i % 2 * .20));
            Vec3 base = feet.add(radial(turn).scale(size * opening * .31));
            tendril(out, base, chest, turn, height, radius, size * (.15 - opening * .065), i, age,
                    strength, current);
        }
        if (current) {
            pressureRing(out, feet, size * (.34 + opening * 2.1), size * (.055 + opening * .05), age,
                    strength * .91, WINE, SCARLET, true);
            focus(out, chest, size * (.09 + lift * .06), age,
                    Math.max(.28 * fade, beat(age, MagicClient.SUDO_MASK_REVEAL_TICK, 4) * .79), true);
            double flying = ease((age - impactTick) / 12);
            if (flying > 0) {
                Vec3 normal = new Vec3(chest.x - feet.x, 0, chest.z - feet.z).normalize();
                Vec3 face = chest.add(normal.scale(.11 * size)).add(0, size * .26, 0);
                fragments(out, face.add(0, -.18 * size, 0), size * .49, (float) (age - impactTick), flying,
                        fade * .86, 8);
            }
        }
    }

    private static void ritual(SpellSurfaces.Writer out, Vec3 feet, Vec3 chest, double size, float age,
                               boolean current) {
        double life = Math.clamp(age / HollowRebirth.ENTRY_TICKS, 0, 1);
        double intake = ease(life / .21) * (1 - ease((life - .62) / .30));
        double eruption = ease((life - .18) / .40);
        double open = ease((life - .71) / .29);
        double pulse = Math.max(beat(age, 40, 7), beat(age, 70, 9));
        if (current) {
            gather(out, feet, chest, size, age, intake);
            pressureRing(out, feet, size * (.42 + pulse * 1.42), size * .13, age, intake * (.33 + pulse * .30),
                    WINE, SCARLET, true);
            focus(out, chest, size * (.13 + .18 * eruption + .08 * pulse), age, intake, true);
        }
        for (int i = 0; i < 7; i++) {
            double alpha = ease((life - .12 - (i % 3) * .024) / .16) * (1 - open * .96);
            double turn = i * Math.TAU / 7 - age * .115 - open * .72;
            double length = size * (1.25 + eruption * (2.05 + (i % 3) * .45));
            double span = size * (.60 + .82 * eruption + 2.08 * open);
            double width = size * (.14 + .29 * eruption + .09 * pulse) * (1 - open * .34);
            tendril(out, feet, chest, turn, length, span, width, i, age, alpha, current);
        }
    }

    private static void rise(SpellSurfaces.Writer out, Vec3 feet, Vec3 chest, double scale, float age,
                             boolean current) {
        double life = age / RISE_TICKS;
        if (life >= 1) return;
        double opening = ease((life + .015) / .70);
        double fade = 1 - ease((life - .16) / .84);
        int count = 8;
        for (int i = 0; i < count; i++) {
            double phase = life - .02 * (i % 3);
            double turn = i * Math.TAU / count + .19 * i - age * .09;
            double height = scale * (1.35 + .30 * (i % 3)) * (1 + .38 * opening);
            double reach = scale * (.66 + opening * 2.68);
            Vec3 base = feet.add(radial(turn).scale(scale * opening * .58));
            tendril(out, base, chest, turn, height, reach, scale * (.22 - opening * .13), i, age,
                    fade * (1 - ease((phase - .38) / .53)), current);
        }
        if (current) {
            pressureRing(out, feet, scale * (.51 + opening * 4.46),
                    scale * (.13 + .19 * opening), age, fade * .87, WINE, HOT, false);
            if (life > .12) {
                pressureRing(out, feet, scale * (.24 + ease((life - .12) / .70) * 3.55), scale * .16,
                        age + 7, fade * .43, WINE, SCARLET, true);
            }
            focus(out, chest, scale * (.19 + .24 * opening), age, Math.pow(fade, 3) * .73, false);
            fragments(out, feet, scale, age, opening, fade, 19);
        }
    }

    private static void tendril(SpellSurfaces.Writer out, Vec3 feet, Vec3 chest, double turn, double height,
                                double span, double width, int seed, float age, double alpha, boolean current) {
        if (alpha <= .002) return;
        for (int i = 0; i < 26; i++) {
            double a = i / 26.0, b = (i + 1) / 26.0;
            Vec3 p = ribbonPoint(feet, chest, turn, height, span, seed, age, a);
            Vec3 q = ribbonPoint(feet, chest, turn, height, span, seed, age, b);
            Vec3 sideA = ribbonSide(turn, a), sideB = ribbonSide(turn, b);
            double wa = width * ragged(a, age, seed), wb = width * ragged(b, age, seed);
            if (current) {
                double flicker = .73 + .18 * Math.sin(age * .23 - a * 13 + seed * .72);
                Vec3 pa = p.add(radial(turn + a * 2.1).scale(wa * .13));
                Vec3 pb = q.add(radial(turn + b * 2.1).scale(wb * .13));
                web(out, pa, pb, sideA, sideB, wa, wb, -.35, .62,
                        color(WINE, alpha * flicker * .63), color(SCARLET, alpha * flicker),
                        color(HOT, alpha * flicker * .80), color(WINE, alpha * flicker * .60), a, b, age);
                web(out, pa, pb, sideA, sideB, wa, wb, .52, 1.43,
                        color(SCARLET, alpha * .77), color(HOT, alpha * .66), color(WINE, 0), color(WINE, 0), a, b, age);
            } else {
                int ink = color(INK, alpha * .96), wine = color(WINE, alpha * .70);
                web(out, p, q, sideA, sideB, wa, wb, -1.00, .12, ink, ink, ink, ink, a, b, age);
                web(out, p, q, sideA, sideB, wa, wb, .12, .79, ink, ink, wine, wine, a, b, age);
            }
        }
    }

    private static Vec3 ribbonPoint(Vec3 feet, Vec3 chest, double turn, double height, double span,
                                    int seed, float age, double t) {
        double spiral = turn + t * (2.2 + (seed % 3) * .16) + .27 * Math.sin(t * 5 - age * .12 + seed);
        double reach = span * (.18 + .65 * t + .28 * Math.sin(t * Math.PI));
        Vec3 center = feet.lerp(chest, .63 * Math.pow(1 - t, 2));
        return center.add(radial(spiral).scale(reach))
                .add(0, height * (1.01 * t + .075 * Math.sin(t * 7 - age * .18 + seed)), 0);
    }

    private static Vec3 ribbonSide(double angle, double t) {
        return radial(angle + 2.18 * t + Math.PI * .5).add(0, .29 - .60 * t, 0).normalize();
    }

    private static double ragged(double t, float age, int seed) {
        double taper = Math.pow(Math.max(0, 1 - t), .67) * ease(t * 5 + .23);
        return taper * (.77 + .19 * Math.sin(t * 24 + seed - age * .17)
                + .12 * Math.sin(t * 55 - seed - age * .31));
    }

    private static void web(SpellSurfaces.Writer out, Vec3 p, Vec3 q, Vec3 sideA, Vec3 sideB, double wa, double wb,
                            double low, double high, int a, int b, int c, int d, double from, double to, float age) {
        out.vertex(p.add(sideA.scale(wa * low)), a, 0, (float) (from * 2 - age * .10));
        out.vertex(q.add(sideB.scale(wb * low)), b, 0, (float) (to * 2 - age * .10));
        out.vertex(q.add(sideB.scale(wb * high)), c, 1, (float) (to * 2 - age * .10));
        out.vertex(p.add(sideA.scale(wa * high)), d, 1, (float) (from * 2 - age * .10));
    }

    private static void gather(SpellSurfaces.Writer out, Vec3 feet, Vec3 chest, double size, float age, double fade) {
        if (fade <= .001) return;
        for (int thread = 0; thread < 9; thread++) {
            double turn = thread * Math.TAU / 9 + age * .10;
            for (int i = 0; i < 13; i++) {
                double a = i / 13.0, b = (i + 1) / 13.0;
                Vec3 p = gatherPoint(feet, chest, size, turn, a);
                Vec3 q = gatherPoint(feet, chest, size, turn, b);
                double surge = Math.pow(.5 + .5 * Math.sin(age * .59 - a * 10 + thread), 3);
                int heat = color(SCARLET, fade * surge * Math.sin(Math.PI * a) * .75);
                web(out, p, q, UP, UP, size * .029, size * .025, -.28, .82,
                        color(WINE, 0), color(WINE, 0), heat, heat, a, b, age);
            }
        }
    }

    private static Vec3 gatherPoint(Vec3 feet, Vec3 chest, double size, double turn, double t) {
        return feet.lerp(chest, ease(t)).add(radial(turn + t * 1.9).scale(size * 1.38 * (1 - t) * (1 - t)))
                .add(0, size * (.065 + .21 * Math.sin(Math.PI * t)), 0);
    }

    private static void pressureRing(SpellSurfaces.Writer out, Vec3 feet, double radius, double width, float age,
                                     double alpha, int base, int ember, boolean broken) {
        if (alpha <= .001) return;
        for (int i = 0; i < 64; i++) {
            if (broken && i % 16 >= 12) continue;
            double a = i * Math.TAU / 64, b = (i + 1) * Math.TAU / 64;
            Vec3 da = radial(a), db = radial(b);
            double wa = radius * (.98 + .034 * Math.sin(a * 8 - age * .16));
            double wb = radius * (.98 + .034 * Math.sin(b * 8 - age * .16));
            Vec3 p = feet.add(da.scale(wa)).add(0, .075 + width * .27, 0);
            Vec3 q = feet.add(db.scale(wb)).add(0, .075 + width * .27, 0);
            double wave = .50 + .50 * Math.sin(a * 7 + age * .18);
            int luminous = color(ember, alpha * (.37 + .63 * wave));
            web(out, p, q, da, db, width, width, -1.30, -.28, color(base, 0), color(base, 0),
                    luminous, luminous, i / 64.0, (i + 1) / 64.0, age);
            web(out, p, q, da, db, width, width, -.28, 1.46, luminous, luminous,
                    color(base, 0), color(base, 0), i / 64.0, (i + 1) / 64.0, age);
            web(out, p, q, UP, UP, width, width, -.22, 1.10, luminous, luminous,
                    color(base, 0), color(base, 0), i / 64.0, (i + 1) / 64.0, age);
        }
    }

    private static void focus(SpellSurfaces.Writer out, Vec3 chest, double size, float age, double alpha,
                              boolean drawOuter) {
        if (alpha <= .002) return;
        Vec3 normal = chest.normalize();
        Vec3 side = UP.cross(normal).normalize();
        if (side.lengthSqr() < .01) side = new Vec3(1, 0, 0);
        Vec3 up = normal.lengthSqr() < .01 ? UP : normal.cross(side).normalize();
        if (chest.length() < .60) return;
        for (int i = 0; i < 24; i++) {
            double a = i * Math.TAU / 24 + age * .072, b = a + Math.TAU / 24;
            Vec3 da = side.scale(Math.cos(a)).add(up.scale(Math.sin(a)));
            Vec3 db = side.scale(Math.cos(b)).add(up.scale(Math.sin(b)));
            int hot = color(HOT, alpha * .84), scarlet = color(SCARLET, alpha * .65);
            out.vertex(chest, hot, .5f, .5f);
            out.vertex(chest.add(da.scale(size)), scarlet, 1, .5f);
            out.vertex(chest.add(db.scale(size)), scarlet, 1, 1);
            out.vertex(chest, hot, .5f, .5f);
            if (drawOuter) {
                double tip = size * (i % 3 == 0 ? 2.49 : 1.61);
                out.vertex(chest.add(da.scale(size * .87)), scarlet, 0, 0);
                out.vertex(chest.add(da.scale(tip)), color(WINE, 0), 0, 1);
                out.vertex(chest.add(db.scale(size * 1.55)), color(WINE, 0), 1, 1);
                out.vertex(chest.add(db.scale(size * .87)), scarlet, 1, 0);
            }
        }
    }

    private static void fragments(SpellSurfaces.Writer out, Vec3 origin, double size, float age,
                                  double spread, double fade, int count) {
        for (int i = 0; i < count; i++) {
            double a = i * 2.399963 + .25;
            Vec3 radial = radial(a);
            double distance = size * (.37 + spread * (1.52 + .37 * (i % 5)));
            Vec3 at = origin.add(radial.scale(distance))
                    .add(0, size * (.14 + spread * (1.44 + .26 * (i % 4)) - age * age * .00061), 0);
            Vec3 wing = UP.cross(radial).scale(size * (.023 + i % 3 * .015) * fade);
            Vec3 tip = at.add(radial.scale(size * .27)).add(0, size * .20, 0);
            int bright = color(i % 3 == 0 ? HOT : SCARLET, fade * .87);
            out.vertex(at.subtract(wing), color(WINE, 0), 0, 0);
            out.vertex(at.add(wing), bright, 1, 0);
            out.vertex(tip, color(SCARLET, 0), 1, 1);
            out.vertex(at.lerp(tip, .35).subtract(wing), color(WINE, 0), 0, 1);
        }
    }

    private static Vec3 radial(double angle) {
        return new Vec3(Math.cos(angle), 0, Math.sin(angle));
    }

    private static double beat(float age, int center, double width) {
        return Math.max(0, 1 - Math.abs(age - center) / width);
    }

    private static double ease(double t) {
        double x = Math.clamp(t, 0, 1);
        return x * x * (3 - 2 * x);
    }

    private static int color(int rgb, double alpha) {
        return (int) (255 * Math.clamp(alpha, 0, 1)) << 24 | rgb;
    }
}
