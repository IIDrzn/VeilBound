package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.maxmod.MaxMod;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

/** Independent new spiritual clothing and virtual weapon layer. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class FullbringManifestLayer extends RenderLayer<AvatarRenderState,PlayerModel>{
    private record Appearance(int bits,long began,long until){}
    private static final Map<Integer,Appearance> ACTIVE=new HashMap<>();
    private static final int INK = 0xff0b070d;
    private static final int BINDING = 0xffd5c8ae;
    private static final int CLOTH_SIDES = 32;
    private static final int BLADE_SLICES = 32;
    private static final net.minecraft.util.RandomSource PART_CUBE = net.minecraft.util.RandomSource.create(0);
    private FullbringManifestLayer(AvatarRenderer<AbstractClientPlayer> renderer){super(renderer);}
    static void update(int id,long now,int bits){if((bits&3)==0)ACTIVE.remove(id);else ACTIVE.compute(id,(k,old)->new Appearance(bits,old==null||old.until<=now||(old.bits&1)!=(bits&1)?now:old.began,now+14));}
    static void clear(){ACTIVE.clear();}
    private static Appearance appearance(int id){var game=Minecraft.getInstance();if(game.level==null)return null;long now=game.level.getGameTime();ACTIVE.values().removeIf(a->a.until<=now);return ACTIVE.get(id);}
    @SubscribeEvent public static void register(EntityRenderersEvent.AddLayers event){for(var skin:event.getSkins()){var renderer=event.getPlayerRenderer(skin);if(renderer!=null)renderer.addLayer(new FullbringManifestLayer(renderer));}}
    public static boolean bladeActive(int id){Appearance a=appearance(id);return a!=null&&(a.bits&2)!=0;}
    public static boolean replacesHeldItem(int id, ItemStack item) {
        if (!(item.is(ItemTags.SWORDS) || BuiltInRegistries.ITEM.getKey(item.getItem()).equals(MaxMod.id("lost_badge"))))
            return false;
        Appearance appearance = appearance(id);
        if (appearance == null || (appearance.bits & 2) == 0) return false;
        return bladeGrowth(appearance, Minecraft.getInstance().level.getGameTime() - appearance.began) > .01f;
    }

    private static float bladeGrowth(Appearance appearance, float age) {
        return (appearance.bits & 1) == 0 ? 1 : phase(age, 11, 11);
    }
    private static float phase(float age,float start,float duration){
        float t = Math.clamp((age - start) / duration, 0, 1);
        return t * t * (3 - 2 * t);
    }
    @Override public void submit(PoseStack stack,SubmitNodeCollector collector,int light,AvatarRenderState state,float yaw,float pitch){
        if(state.isInvisible||state.isSpectator)return;Appearance a=appearance(state.id);if(a==null)return;
        var model=getParentModel();boolean right=state.mainArm==HumanoidArm.RIGHT;float t=state.ageInTicks;
        float age=Minecraft.getInstance().level.getGameTime()-a.began+state.partialTick;
        ModelPart main=right?model.rightArm:model.leftArm,off=right?model.leftArm:model.rightArm;
        if((a.bits&1)!=0){
            shroud(stack,collector,main,phase(age,0,10),t,1);
            shroud(stack,collector,model.body,phase(age,4,12),t,0);
            shroud(stack,collector,off,phase(age,10,10),t,2);
            shroud(stack,collector,model.rightLeg,phase(age,13,11),t,3);
            shroud(stack,collector,model.leftLeg,phase(age,15,11),t,4);
            drape(stack,collector,model.body,phase(age,10,13),t,model.rightLeg.xRot,model.leftLeg.xRot);
            cladEntry(stack,collector,model.body,age,t);
        }
        if((a.bits&2)!=0)weapon(stack,collector,main,(a.bits&4)!=0,(a.bits&8)!=0,t,bladeGrowth(a, age),false);
    }
    public static void firstPerson(PoseStack stack,SubmitNodeCollector collector,ModelPart arm){
        var p=Minecraft.getInstance().player;if(p==null)return;Appearance a=appearance(p.getId());if(a==null)return;boolean main=(arm.x<0)==(p.getMainArm()==HumanoidArm.RIGHT);
        float partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float age=p.level().getGameTime()-a.began+partial, time=p.tickCount+partial;
        if((a.bits&1)!=0)shroud(stack,collector,arm,phase(age,main?0:10,10),time,main?1:2);
        if(main&&(a.bits&2)!=0)weapon(stack,collector,arm,(a.bits&4)!=0,(a.bits&8)!=0,time,bladeGrowth(a, age),true);
    }
    private record Cloth(double halfX, double halfZ, double top, double length, int piece) {
        Vec3 point(double angle, double down, double time) {
            double x = Math.cos(angle), z = Math.sin(angle);
            double hem = Math.pow(down, 5);
            double flare = 1 + (piece == 0 ? .10 : piece <= 2 ? .14 : .04) * hem;
            double pulse = 1 + hem * (.045 * Math.sin(5 * angle + time * .15)
                    + .025 * Math.sin(11 * angle - time * .21));
            double tear = hem * (.026 * Math.sin(5 * angle + piece * 1.7)
                    + .018 * Math.sin(9 * angle + piece + time * .13));
            double neckline = piece == 0 ? .26 * Math.pow(Math.max(0, -z), 9) * Math.pow(1 - down, 4) : 0;
            return new Vec3(Math.copySign(Math.pow(Math.abs(x), .42), x) * halfX * flare * pulse,
                    top + length * down + tear + neckline,
                    Math.copySign(Math.pow(Math.abs(z), .42), z) * halfZ * flare * pulse);
        }
    }

    private static void shroud(PoseStack stack, SubmitNodeCollector collector, ModelPart part,
                               float growth, float time, int piece) {
        if (growth <= .01f || part.isEmpty()) return;
        var cube = part.getRandomCube(PART_CUBE);
        stack.pushPose();
        part.translateAndRotate(stack);
        stack.translate((cube.minX + cube.maxX) / 32d, 0, (cube.minZ + cube.maxZ) / 32d);
        double top = cube.minY / 16d - .025;
        double bottom = cube.maxY / 16d + (piece == 0 ? .045 : piece <= 2 ? .024 : .075);
        Cloth cloth = new Cloth((cube.maxX - cube.minX) / 32d + .044,
                (cube.maxZ - cube.minZ) / 32d + .041, top, bottom - top, piece);
        SpellGeometry.submit(collector, stack, PortalMaterials.FULLBRING_CLOTH, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, 0);
            for (int row = 0; row < 16; row++) {
                double from = row / 16d;
                if (from >= growth) break;
                double to = Math.min(growth, (row + 1) / 16d);
                for (int side = 0; side < CLOTH_SIDES; side++) {
                    double a = side * Math.TAU / CLOTH_SIDES;
                    double b = (side + 1) * Math.TAU / CLOTH_SIDES;
                    int color = piece == 0 && row == 0 && Math.sin((a + b) * .5) < -.60 ? BINDING : INK;
                    clothQuad(out, cloth.point(a, from, time), cloth.point(b, from, time),
                            cloth.point(b, to, time), cloth.point(a, to, time), color,
                            side / (float) CLOTH_SIDES, (side + 1f) / CLOTH_SIDES, from, to);
                }
            }
            if (piece == 0 && growth > .72) {
                sash(out, cloth, time);
                shoulderWisp(out, cloth, .18, .13, new Vec3(.38, -.63, .39), .084, time, 0);
                shoulderWisp(out, cloth, .66, .25, new Vec3(.21, -.22, .54), .061, time, 1);
                shoulderWisp(out, cloth, 2.83, .19, new Vec3(-.43, -.35, .29), .069, time, 2);
                shoulderWisp(out, cloth, 3.24, .31, new Vec3(-.31, -.48, .21), .048, time, 3);
            } else if (piece == 1 && growth > .72) {
                shoulderWisp(out, cloth, 1.09, .59, new Vec3(.028, .25, .27), .032, time, 4);
                shoulderWisp(out, cloth, 2.15, .74, new Vec3(-.027, .19, .19), .021, time, 5);
            }
        });
        stack.popPose();
    }

    private static void sash(SpellSurfaces.Writer out, Cloth cloth, float time) {
        for (int i = 0; i < CLOTH_SIDES; i++) {
            double a = i * Math.TAU / CLOTH_SIDES, b = (i + 1) * Math.TAU / CLOTH_SIDES;
            double y0 = .914 + .031 * Math.cos(a + .41), y1 = .914 + .031 * Math.cos(b + .41);
            clothQuad(out, clothSurface(cloth, a, y0, time), clothSurface(cloth, b, y1, time),
                    clothSurface(cloth, b, y1 + .042, time), clothSurface(cloth, a, y0 + .042, time),
                    BINDING, i / (float) CLOTH_SIDES, (i + 1f) / CLOTH_SIDES, 0, 1);
        }
        Vec3 knot = clothSurface(cloth, -1.13, .92, time);
        wisp(out, knot, new Vec3(.032, .177, -.044), new Vec3(1, 0, 0), .022, time, 9, BINDING);
        wisp(out, knot, new Vec3(-.089, .124, -.054), new Vec3(1, 0, 0), .018, time, 10, BINDING);
    }

    private static Vec3 clothSurface(Cloth cloth, double angle, double down, float time) {
        return cloth.point(angle, down, time).add(.008 * Math.cos(angle), 0, .008 * Math.sin(angle));
    }

    private static void shoulderWisp(SpellSurfaces.Writer out, Cloth cloth, double angle, double down,
                                      Vec3 sweep, double width, float time, int index) {
        Vec3 start = clothSurface(cloth, angle, down, time);
        wisp(out, start, sweep, new Vec3(-Math.sin(angle), -.20, Math.cos(angle)), width, time, index, INK);
    }

    private static void wisp(SpellSurfaces.Writer out, Vec3 start, Vec3 sweep, Vec3 across, double width,
                             float time, int index, int color) {
        Vec3 tangent = across.normalize();
        Vec3 edge = sweep.cross(tangent).normalize();
        Vec3 first = start.add(tangent.scale(-width)), second = start.add(tangent.scale(width));
        for (int step = 1; step <= 14; step++) {
            double t = step / 14d, bend = Math.sin(t * 3.1), flow = time * .25 - t * 7 + index * 2.3;
            Vec3 center = start.add(sweep.scale(t)).add(edge.scale((.07 * bend + .068 * t * Math.sin(flow)) * width / .08))
                    .add(tangent.scale(.085 * t * t * Math.sin(flow * .72 + 1)));
            double lip = width * Math.pow(1 - t, .67) * (1 + .27 * bend + .20 * t * Math.sin(flow * 2.6));
            Vec3 a = center.add(tangent.scale(-lip)), b = center.add(tangent.scale(lip));
            clothQuad(out, first, second, b, a, color, 0, 1, (step - 1) / 14d, t);
            first = a;
            second = b;
        }
    }

    private static void drape(PoseStack stack, SubmitNodeCollector collector, ModelPart body, float growth,
                              float time, float rightStride, float leftStride) {
        if (growth <= .01f) return;
        stack.pushPose();
        body.translateAndRotate(stack);
        SpellGeometry.submit(collector, stack, PortalMaterials.FULLBRING_CLOTH, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, 0);
            int panels = 4;
            for (int section = 0; section < panels; section++) {
                double start = -.99 + section * 1.16, end = start + 1.21;
                for (int row = 0; row < 12; row++) {
                    double a = row / 12d;
                    if (a >= growth) break;
                    double b = Math.min(growth, (row + 1) / 12d);
                    for (int step = 0; step < 12; step++) {
                        double u = step / 12d, v = (step + 1) / 12d;
                        double first = start + (end - start) * u, second = start + (end - start) * v;
                        clothQuad(out, skirtVertex(first, u, a, section, time, rightStride, leftStride),
                                skirtVertex(second, v, a, section, time, rightStride, leftStride),
                                skirtVertex(second, v, b, section, time, rightStride, leftStride),
                                skirtVertex(first, u, b, section, time, rightStride, leftStride), INK,
                                (float) u, (float) v, a, b);
                    }
                }
                if (growth > .90) {
                    double angle = start + .72;
                    Vec3 root = skirtVertex(angle, .61, .88, section, time, rightStride, leftStride);
                    Vec3 direction = new Vec3(.08 * Math.cos(angle), .10 + .05 * (section % 2), .20 + .08 * (section % 3));
                    wisp(out, root, direction, new Vec3(-Math.sin(angle), .1, Math.cos(angle)), .043, time, section + 6, INK);
                }
            }
        });
        stack.popPose();
    }

    private static Vec3 skirtVertex(double angle, double face, double t, int panel, float time,
                                    float rightStride, float leftStride) {
        double motion = Math.min(1, Math.max(Math.abs(rightStride), Math.abs(leftStride)));
        double back = Math.max(0, Math.sin(angle)), side = Math.cos(angle);
        double phase = time * .23 + angle * 4 - t * 4.7 + panel;
        double edge = (1 - Math.abs(2 * face - 1));
        double depth = .44 + .27 * back + .082 * Math.sin(angle * 2 + 1)
                + .108 * edge + .036 * Math.sin(angle * 19 + panel * 2);
        double y = .69 + t * Math.min(.72, depth - .16 * motion * back)
                + .035 * t * t * Math.sin(phase);
        double x = side * (.275 + (.06 + .07 * motion) * t
                + .021 * t * Math.sin(phase + .6));
        double z = Math.sin(angle) * (.158 + .045 * t) + t * t * (.14 + .15 * motion * back)
                + .056 * t * t * Math.sin(phase - .8);
        return new Vec3(x, y, z);
    }

    private static void cladEntry(PoseStack stack, SubmitNodeCollector collector, ModelPart body, float age, float time) {
        if (age < 0 || age > 29) return;
        float alpha = phase(age, 0, 4) * (1 - phase(age, 17, 12));
        if (alpha <= .02f) return;
        stack.pushPose();
        body.translateAndRotate(stack);
        SpellGeometry.submit(collector, stack, PortalMaterials.FULLBRING_INK, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, 0);
            for (int strip = 0; strip < 3; strip++) {
                for (int i = 0; i < 32; i++) {
                    double t = i / 32d, u = (i + 1) / 32d;
                    Vec3 a = entryPoint(t, strip, age, time), b = entryPoint(u, strip, age, time);
                    double widthA = entryWidth(t, age), widthB = entryWidth(u, age);
                    int rim = (int) (alpha * 200) << 24 | 0xcb1737;
                    int ink = (int) (alpha * 255) << 24 | 0x0b070d;
                    out.vertex(a.add(0, -widthA, 0), rim, 0, (float) t);
                    out.vertex(b.add(0, -widthB, 0), rim, 0, (float) u);
                    out.vertex(b.add(0, -.62 * widthB, 0), ink, .2f, (float) u);
                    out.vertex(a.add(0, -.62 * widthA, 0), ink, .2f, (float) t);
                    out.vertex(a.add(0, -.62 * widthA, 0), ink, .2f, (float) t);
                    out.vertex(b.add(0, -.62 * widthB, 0), ink, .2f, (float) u);
                    out.vertex(b.add(0, widthB, 0), ink, 1, (float) u);
                    out.vertex(a.add(0, widthA, 0), ink, 1, (float) t);
                }
            }
        });
        stack.popPose();
    }

    private static Vec3 entryPoint(double t, int strip, float age, float time) {
        double angle = age * .31 + t * (Math.PI * 1.72) + strip * 2.1;
        double radius = (.52 + .30 * t - .26 * phase(age, 6, 12))
                * (1 + .12 * Math.sin(t * 16 + strip));
        double y = 1.00 - .82 * phase(age, 0, 23) + .74 * t + .088 * Math.sin(t * 12 + time * .51 + strip);
        return new Vec3(Math.cos(angle) * radius, y, Math.sin(angle) * radius);
    }

    private static double entryWidth(double t, float age) {
        return (.08 + .04 * Math.sin(23 * t - age * .27)) * Math.pow(Math.sin(Math.PI * t), .71);
    }

    private static void clothQuad(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d,
                                  int color, float fromU, float toU, double fromV, double toV) {
        out.vertex(a, color, fromU, (float) fromV);
        out.vertex(b, color, toU, (float) fromV);
        out.vertex(c, color, toU, (float) toV);
        out.vertex(d, color, fromU, (float) toV);
    }

    private record Blade(boolean complete, double length) {
        Vec3 point(double t, double width, double height) {
            double last = Math.clamp((1 - t) / (complete ? .17 : .24), 0, 1);
            double head = Math.pow(Math.sin(Math.PI * t), 1.3);
            double taper = Math.pow(last, .93);
            double center = (complete ? .114 : .49) * t * t;
            double outward = (complete ? .091 + .047 * head : .095 + .31 * head) * taper;
            double spine = (complete ? .070 + .037 * head : .080 + .16 * head) * taper;
            double chip = complete ? 0 : .035 * Math.pow(Math.max(0, Math.sin(t * 25 - 2)), 4) * head;
            double x = center + (width < 0 ? outward - chip : spine) * width;
            return new Vec3(x, .055 + length * t, height * .038 * taper);
        }
    }

    private static void weapon(PoseStack stack, SubmitNodeCollector collector, ModelPart part,
                               boolean complete, boolean infused, float time, float growth, boolean firstPerson) {
        if (growth <= .01f || part.isEmpty()) return;
        var cube = part.getRandomCube(PART_CUBE);
        stack.pushPose();
        part.translateAndRotate(stack);
        stack.translate((cube.minX + cube.maxX) / 32d, (cube.maxY - 1) / 16d, (cube.minZ + cube.maxZ) / 32d);
        stack.mulPose(Axis.XP.rotationDegrees(firstPerson ? -36 : complete ? 52 : 48));
        Blade blade = new Blade(complete, (complete ? 1.40 : 1.86) * growth);
        SpellGeometry.submit(collector, stack, PortalMaterials.FULLBRING_CLOTH, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, 0);
            int cuttingSeam = infused ? 0xff6d101e : 0xff3d0a16;
            for (int i = 0; i < BLADE_SLICES; i++) {
                double t = i / (double) BLADE_SLICES, u = (i + 1d) / BLADE_SLICES;
                for (int side = -1; side <= 1; side += 2) {
                    bladeQuad(out, blade, t, u, -1, -.947, 0, side * .13, cuttingSeam);
                    bladeQuad(out, blade, t, u, -.947, -.47, side * .13, side, INK);
                    bladeQuad(out, blade, t, u, -.47, .78, side, side * .78, INK);
                    bladeQuad(out, blade, t, u, .78, 1, side * .78, 0, INK);
                }
            }
            clothQuad(out, blade.point(0, -1, 0), blade.point(0, -.47, 1),
                    blade.point(0, 1, 0), blade.point(0, -.47, -1), INK, 0, 1, 0, 1);
            QuincyBowLayer.segment(out, new Vec3(0, -.21, 0), new Vec3(0, .055, 0), .044, .044, complete ? BINDING : INK);
            if (complete) {
                for (int i = 0; i < 6; i++)
                    QuincyBowLayer.segment(out, new Vec3(0, -.20 + i * .039, 0),
                            new Vec3(0, -.187 + i * .039, 0), .048, .048, 0xffa49b91);
                QuincyBowLayer.segment(out, new Vec3(-.16, .045, 0), new Vec3(.16, .045, 0), .046, .046, INK);
                QuincyBowLayer.segment(out, new Vec3(0, .045, -.095), new Vec3(0, .045, .095), .039, .039, INK);
            }
        });
        SpellGeometry.submit(collector, stack, PortalMaterials.FULLBRING_INK, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, 0);
            for (int i = 0; i < BLADE_SLICES; i++) {
                double t = i / (double) BLADE_SLICES, u = (i + 1d) / BLADE_SLICES;
                for (int side = -1; side <= 1; side += 2) {
                    energyEdge(out, blade, t, u, side, time, infused);
                }
            }
            if (infused) infusionWrap(out, time);
        });
        stack.popPose();
    }

    private static void bladeQuad(SpellSurfaces.Writer out, Blade blade, double t, double u,
                                  double from, double to, double low, double high, int color) {
        out.vertex(blade.point(t, from, low), color, 0, (float) t);
        out.vertex(blade.point(u, from, low), color, 0, (float) u);
        out.vertex(blade.point(u, to, high), color, 1, (float) u);
        out.vertex(blade.point(t, to, high), color, 1, (float) t);
    }

    private static void energyEdge(SpellSurfaces.Writer out, Blade blade, double t, double u, int side,
                                    float time, boolean infused) {
        double a = flare(t, time, side, infused), b = flare(u, time, side, infused);
        Vec3 root = blade.point(t, -.994, .034 * side).add(0, 0, .005 * side);
        Vec3 next = blade.point(u, -.994, .034 * side).add(0, 0, .005 * side);
        int bright = infused ? 0xe8e02035 : 0x8987172b;
        int haze = infused ? 0x00ad101f : 0x008b122c;
        out.vertex(root, bright, 0, (float) t);
        out.vertex(next, bright, 0, (float) u);
        out.vertex(next.add(-b, 0, .59 * b * side), haze, 1, (float) u);
        out.vertex(root.add(-a, 0, .59 * a * side), haze, 1, (float) t);
        if (infused) {
            double aGlow = edgePulse(t, time), bGlow = edgePulse(u, time);
            if (aGlow > .03 || bGlow > .03) {
                Vec3 core = blade.point(t, -.98, .041 * side).add(0, 0, .008 * side);
                Vec3 tail = blade.point(u, -.98, .041 * side).add(0, 0, .008 * side);
                int first = (int) (aGlow * 245) << 24 | 0xff5047;
                int second = (int) (bGlow * 245) << 24 | 0xff5047;
                out.vertex(core, first, 0, (float) t);
                out.vertex(tail, second, 0, (float) u);
                out.vertex(tail.add(-.014, 0, 0), second, 1, (float) u);
                out.vertex(core.add(-.014, 0, 0), first, 1, (float) t);
            }
        }
    }

    private static double edgePulse(double t, float time) {
        return Math.pow(Math.max(0, Math.sin(t * 22 - time * .7)), 4)
                * (.45 + .55 * Math.sin(Math.PI * t));
    }

    private static double flare(double position, float time, int side, boolean infused) {
        double wave = .50 + .25 * Math.sin(position * 38 - time * .72 + side)
                + .25 * Math.sin(position * 77 - time * .91);
        return (.010 + (infused ? .066 : .024) * wave) * Math.sin(Math.PI * position);
    }

    private static void infusionWrap(SpellSurfaces.Writer out, float time) {
        for (int i = 0; i < 25; i++) {
            double a = i / 25d, b = (i + 1d) / 25;
            double rotA = a * Math.TAU * 1.6 - time * .31, rotB = b * Math.TAU * 1.6 - time * .31;
            Vec3 first = new Vec3(.086 * Math.cos(rotA), -.10 + a * .26, .071 * Math.sin(rotA));
            Vec3 second = new Vec3(.086 * Math.cos(rotB), -.10 + b * .26, .071 * Math.sin(rotB));
            int glow = (int) (205 * Math.sin(Math.PI * (a + b) * .5)) << 24 | 0xd92935;
            clothQuad(out, first, second, second.add(0, .014, 0), first.add(0, .014, 0),
                    glow, 0, 1, a, b);
        }
    }
}
