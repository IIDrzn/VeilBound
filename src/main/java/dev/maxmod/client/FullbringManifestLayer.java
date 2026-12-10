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
    private static final int BINDING = 0xffe4ded2;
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
            double flare = 1 + (piece == 0 ? .12 : .22) * hem;
            double pulse = 1 + hem * (.045 * Math.sin(5 * angle + time * .15)
                    + .025 * Math.sin(11 * angle - time * .21));
            double tear = hem * (.055 * Math.sin(5 * angle + piece * 1.7)
                    + .034 * Math.sin(9 * angle + piece + time * .13));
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
                int color = piece == 0 && (row == 0 || row == 13) ? BINDING : INK;
                for (int side = 0; side < CLOTH_SIDES; side++) {
                    double a = side * Math.TAU / CLOTH_SIDES;
                    double b = (side + 1) * Math.TAU / CLOTH_SIDES;
                    clothQuad(out, cloth.point(a, from, time), cloth.point(b, from, time),
                            cloth.point(b, to, time), cloth.point(a, to, time), color,
                            side / (float) CLOTH_SIDES, (side + 1f) / CLOTH_SIDES, from, to);
                }
            }
            int tongues = piece == 0 ? 10 : piece <= 2 ? 6 : 5;
            for (int i = 0; i < tongues; i++) {
                boolean shoulder = piece == 0 && i < 4;
                double down = shoulder ? .13 + .04 * (i % 2) : .83 + .035 * (i % 4);
                if (growth <= down + .03) continue;
                double angle = 2.399963 * i + .89 * piece;
                double wind = time * .20 - .7 * i + piece;
                double open = Math.min(1, (growth - down) * (shoulder ? 4 : 12));
                double span = open * (shoulder ? .39 : piece <= 2 ? .22 : .30) * (.62 + .14 * (i % 4));
                Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
                Vec3 side = new Vec3(-radial.z, 0, radial.x);
                Vec3 a = cloth.point(angle - .21, down, time), b = cloth.point(angle + .21, down + .024, time);
                Vec3 base = a.lerp(b, .5);
                double drop = shoulder ? -.51 : piece <= 2 ? .20 : .42;
                Vec3 fold = base.add(radial.scale(span * .55)).add(side.scale(.05 * Math.sin(wind))).add(0, drop * open * .45, 0);
                Vec3 tip = base.add(radial.scale(span)).add(side.scale(.12 * Math.sin(wind - 1.2))).add(0, (drop + .085 * Math.sin(wind - .7)) * open, 0);
                Vec3 left = fold.add(side.scale(-.024)), right = fold.add(side.scale(.024));
                clothQuad(out, a, b, right, left, INK, 0, 1, 0, .55);
                clothQuad(out, left, right, tip, tip, INK, 0, 1, .55, 1);
            }
        });
        stack.popPose();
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
            double taper = Math.pow(1 - t, complete ? .24 : .38);
            double half = (complete ? .107 : .143) * taper * (1 + .12 * Math.sin(t * 4));
            double bend = (complete ? .10 : .22) * t * t;
            return new Vec3(bend + half * width, .055 + length * t, height * .037 * taper);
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
        Blade blade = new Blade(complete, (complete ? 1.28 : 1.52) * growth);
        SpellGeometry.submit(collector, stack, PortalMaterials.FULLBRING_CLOTH, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, 0);
            int edge = complete && !infused ? 0xff8f253d : 0xffbd2041;
            for (int i = 0; i < BLADE_SLICES; i++) {
                double t = i / (double) BLADE_SLICES, u = (i + 1d) / BLADE_SLICES;
                for (int side = -1; side <= 1; side += 2) {
                    bladeQuad(out, blade, t, u, -1, -.53, 0, side, edge);
                    bladeQuad(out, blade, t, u, -.53, .78, side, side * .78, INK);
                    bladeQuad(out, blade, t, u, .78, 1, side * .78, 0, INK);
                }
            }
            clothQuad(out, blade.point(0, -1, 0), blade.point(0, -.53, 1),
                    blade.point(0, 1, 0), blade.point(0, -.53, -1), INK, 0, 1, 0, 1);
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
        Vec3 root = blade.point(t, -.94, .24 * side).add(0, 0, .005 * side);
        Vec3 next = blade.point(u, -.94, .24 * side).add(0, 0, .005 * side);
        int bright = infused ? 0xfffb4763 : 0xddda2d4c;
        int haze = infused ? 0x00bd112e : 0x008b122c;
        out.vertex(root, bright, 0, (float) t);
        out.vertex(next, bright, 0, (float) u);
        out.vertex(next.add(-b, 0, .59 * b * side), haze, 1, (float) u);
        out.vertex(root.add(-a, 0, .59 * a * side), haze, 1, (float) t);
        if (infused) {
            double phase = t * 10 - time * .20;
            if (Math.sin(phase) > .12) {
                Vec3 core = blade.point(t, -.79, .60 * side).add(0, 0, .009 * side);
                Vec3 tail = blade.point(u, -.79, .60 * side).add(0, 0, .009 * side);
                out.vertex(core, 0xfffd7b82, 0, (float) t);
                out.vertex(tail, 0xfffd7b82, 0, (float) u);
                out.vertex(tail.add(-.013, 0, 0), 0xfffd7b82, 1, (float) u);
                out.vertex(core.add(-.013, 0, 0), 0xfffd7b82, 1, (float) t);
            }
        }
    }

    private static double flare(double position, float time, int side, boolean infused) {
        double wave = .50 + .25 * Math.sin(position * 38 - time * .72 + side)
                + .25 * Math.sin(position * 77 - time * .91);
        return (.016 + (infused ? .109 : .060) * wave) * Math.sin(Math.PI * position);
    }
}
