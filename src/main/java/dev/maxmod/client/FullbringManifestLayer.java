package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/** Independent new spiritual clothing and virtual weapon layer. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class FullbringManifestLayer extends RenderLayer<AvatarRenderState,PlayerModel>{
    private record Appearance(int bits,long began,long until){}
    private static final Map<Integer,Appearance> ACTIVE=new HashMap<>();
    private static final int INK = 0xff0b070d;
    private static final int BINDING = 0xffd5c8ae;
    private static final int CLOTH_SIDES = 32;
    private static final net.minecraft.util.RandomSource PART_CUBE = net.minecraft.util.RandomSource.create(0);
    private FullbringManifestLayer(AvatarRenderer<AbstractClientPlayer> renderer){super(renderer);}
    static void update(int id,long now,int bits){if((bits&1)==0)ACTIVE.remove(id);else ACTIVE.compute(id,(k,old)->new Appearance(bits,old==null||old.until<=now||(old.bits&1)!=(bits&1)?now:old.began,now+14));}
    static void clear(){ACTIVE.clear();}
    private static Appearance appearance(int id){var game=Minecraft.getInstance();if(game.level==null)return null;long now=game.level.getGameTime();ACTIVE.values().removeIf(a->a.until<=now);return ACTIVE.get(id);}
    @SubscribeEvent public static void register(EntityRenderersEvent.AddLayers event){for(var skin:event.getSkins()){var renderer=event.getPlayerRenderer(skin);if(renderer!=null)renderer.addLayer(new FullbringManifestLayer(renderer));}}
    public static boolean cladActive(int id) { return appearance(id) != null; }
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
            shoulders(stack, collector, model.body, model.leftArm, model.rightArm, phase(age, 5, 11), t);
            shroud(stack,collector,model.rightLeg,phase(age,13,11),t,3);
            shroud(stack,collector,model.leftLeg,phase(age,15,11),t,4);
            drape(stack,collector,model.body,phase(age,10,13),t,model.rightLeg.xRot,model.leftLeg.xRot);
            cladEntry(stack,collector,model.body,age,t);
        }
    }
    public static void firstPerson(PoseStack stack,SubmitNodeCollector collector,ModelPart arm){
        var p=Minecraft.getInstance().player;if(p==null)return;Appearance a=appearance(p.getId());if(a==null)return;boolean main=(arm.x<0)==(p.getMainArm()==HumanoidArm.RIGHT);
        float partial = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false);
        float age=p.level().getGameTime()-a.began+partial, time=p.tickCount+partial;
        if((a.bits&1)!=0)shroud(stack,collector,arm,phase(age,main?0:10,10),time,main?1:2);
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
            double fabric = piece == 1 || piece == 2 ? .30 : .39;
            return new Vec3(Math.copySign(Math.pow(Math.abs(x), fabric), x) * halfX * flare * pulse,
                    top + length * down + tear + neckline,
                    Math.copySign(Math.pow(Math.abs(z), fabric), z) * halfZ * flare * pulse);
        }
    }

    private static void shroud(PoseStack stack, SubmitNodeCollector collector, ModelPart part,
                               float growth, float time, int piece) {
        if (growth <= .01f || part.isEmpty()) return;
        var cube = part.getRandomCube(PART_CUBE);
        stack.pushPose();
        part.translateAndRotate(stack);
        stack.translate((cube.minX + cube.maxX) / 32d, 0, (cube.minZ + cube.maxZ) / 32d);
        Cloth cloth = clothBounds(cube, piece);
        SpellGeometry.submit(collector, stack, PortalMaterials.FULLBRING_CLOTH, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, 0);
            for (int row = 0; row < 16; row++) {
                double from = row / 16d;
                if (from >= growth) break;
                double to = Math.min(growth, (row + 1) / 16d);
                for (int side = 0; side < CLOTH_SIDES; side++) {
                    double a = side * Math.TAU / CLOTH_SIDES;
                    double b = (side + 1) * Math.TAU / CLOTH_SIDES;
                    clothQuad(out, cloth.point(a, from, time), cloth.point(b, from, time),
                            cloth.point(b, to, time), cloth.point(a, to, time), INK,
                            side / (float) CLOTH_SIDES, (side + 1f) / CLOTH_SIDES, from, to);
                }
            }
            if (piece == 0) collar(out, cloth, time);
            if (piece == 1 || piece == 2) capSleeve(out, cloth, time);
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

    private static Cloth clothBounds(ModelPart.Cube cube, int piece) {
        boolean sleeve = piece == 1 || piece == 2;
        double top = cube.minY / 16d - (sleeve ? .035 : .025);
        double bottom = cube.maxY / 16d + (piece == 0 ? .045 : piece <= 2 ? .024 : .075);
        return new Cloth((cube.maxX - cube.minX) / 32d + (sleeve ? .058 : .047),
                (cube.maxZ - cube.minZ) / 32d + (sleeve ? .054 : .046), top, bottom - top, piece);
    }

    private static void capSleeve(SpellSurfaces.Writer out, Cloth cloth, float time) {
        Vec3 cap = new Vec3(0, cloth.top - .020, 0);
        for (int i = 0; i < CLOTH_SIDES; i++) {
            double a = i * Math.TAU / CLOTH_SIDES, b = (i + 1) * Math.TAU / CLOTH_SIDES;
            clothQuad(out, cloth.point(a, 0, time), cloth.point(b, 0, time), cap, cap, INK,
                    i / (float) CLOTH_SIDES, (i + 1f) / CLOTH_SIDES, 0, 1);
        }
    }

    private static void collar(SpellSurfaces.Writer out, Cloth cloth, float time) {
        for (int i = 0; i < CLOTH_SIDES; i++) {
            double a = i * Math.TAU / CLOTH_SIDES, b = (i + 1) * Math.TAU / CLOTH_SIDES;
            double middle = (a + b) * .5;
            // The two sides reach the base of the neck; only the front drops into the V.
            Vec3 innerA = collarPoint(cloth, a), innerB = collarPoint(cloth, b);
            clothQuad(out, cloth.point(a, 0, time), cloth.point(b, 0, time), innerB, innerA,
                    INK, i / (float) CLOTH_SIDES, (i + 1f) / CLOTH_SIDES, 0, 1);
            if (Math.sin(middle) < -.54) {
                Vec3 lipA = innerA.lerp(cloth.point(a, 0, time), .16).add(0, -.004, -.003);
                Vec3 lipB = innerB.lerp(cloth.point(b, 0, time), .16).add(0, -.004, -.003);
                clothQuad(out, lipA, lipB, innerB.add(0, -.004, -.002), innerA.add(0, -.004, -.002),
                        BINDING, i / (float) CLOTH_SIDES, (i + 1f) / CLOTH_SIDES, 0, 1);
            }
        }
    }

    private static Vec3 collarPoint(Cloth cloth, double angle) {
        double x = Math.cos(angle), z = Math.sin(angle);
        double fall = Math.pow(Math.max(0, -z), 6);
        return new Vec3(.106 * x, cloth.top - .018 + fall * .245,
                z * (.093 + .067 * fall));
    }

    private static void shoulders(PoseStack stack, SubmitNodeCollector collector, ModelPart body,
                                  ModelPart leftArm, ModelPart rightArm, float growth, float time) {
        if (growth <= .01f || body.isEmpty()) return;
        var bodyCube = body.getRandomCube(PART_CUBE);
        var torso = clothBounds(bodyCube, 0);
        Matrix4f relative = partFrame(body).invert();
        stack.pushPose();
        body.translateAndRotate(stack);
        if (!leftArm.isEmpty()) shoulder(stack, collector, torso, leftArm, relative, 1, growth, time);
        if (!rightArm.isEmpty()) shoulder(stack, collector, torso, rightArm, relative, -1, growth, time);
        stack.popPose();
    }

    private static Matrix4f partFrame(ModelPart part) {
        return new Matrix4f().translation(part.x / 16f, part.y / 16f, part.z / 16f)
                .rotateZYX(part.zRot, part.yRot, part.xRot)
                .scale(part.xScale, part.yScale, part.zScale);
    }

    private static void shoulder(PoseStack stack, SubmitNodeCollector collector, Cloth torso, ModelPart arm,
                                 Matrix4f inverseBody, int side, float growth, float time) {
        var cube = arm.getRandomCube(PART_CUBE);
        Cloth sleeve = clothBounds(cube, 1);
        Matrix4f sleeveToBody = new Matrix4f(inverseBody).mul(partFrame(arm))
                .translate((cube.minX + cube.maxX) / 32f, 0, (cube.minZ + cube.maxZ) / 32f);
        int steps = 16;
        SpellGeometry.submit(collector, stack, PortalMaterials.FULLBRING_CLOTH, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, 0);
            for (int arc = 0; arc < steps; arc++) {
                double a = arc / (double) steps, b = (arc + 1d) / steps;
                for (int row = 0; row < 5; row++) {
                    double from = row / 5d, to = Math.min(growth, (row + 1d) / 5);
                    if (from >= growth) break;
                    Vec3 p = shoulderPoint(torso, sleeve, sleeveToBody, side, a, from, time);
                    Vec3 q = shoulderPoint(torso, sleeve, sleeveToBody, side, b, from, time);
                    Vec3 r = shoulderPoint(torso, sleeve, sleeveToBody, side, b, to, time);
                    Vec3 s = shoulderPoint(torso, sleeve, sleeveToBody, side, a, to, time);
                    int shade = row == 3 ? 0xff322c35 : INK;
                    clothQuad(out, p, q, r, s, shade, (float) a, (float) b, from, to);
                }
            }
        });
    }

    private static Vec3 shoulderPoint(Cloth torso, Cloth sleeve, Matrix4f sleeveToBody, int side,
                                      double cross, double along, float time) {
        double arc = (cross - .5) * Math.PI * .90;
        double angle = side > 0 ? arc : Math.PI - arc;
        double fall = Math.pow(Math.abs(2 * cross - 1), 5);
        Vec3 inside = torso.point(angle, .05 + .13 * fall, time);
        Vec3 neck = new Vec3(inside.x * .68, inside.y - .026 * (1 - fall), inside.z + .010 * Math.sin(arc));
        Vec3 rim = sleeve.point(angle, .12 + .13 * fall, time);
        Vector3f joint = sleeveToBody.transformPosition(new Vector3f((float) rim.x, (float) rim.y, (float) rim.z));
        double fold = Math.sin(along * Math.PI) * (1 - .80 * fall);
        return neck.lerp(new Vec3(joint.x(), joint.y(), joint.z()), along)
                .add(0, -.069 * fold, .030 * fold * Math.sin(arc));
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

}
