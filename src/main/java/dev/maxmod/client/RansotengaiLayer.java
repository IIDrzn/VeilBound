package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MaxMod;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import org.joml.Vector3f;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
final class RansotengaiLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private record Threads(long began, long through, float penalty, boolean winged) {}
    private static final Map<Integer, Threads> ACTIVE = new HashMap<>();
    private static final Vec3 UP = new Vec3(0, -1, 0);

    private RansotengaiLayer(AvatarRenderer<AbstractClientPlayer> renderer) { super(renderer); }

    @SubscribeEvent
    static void layers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new RansotengaiLayer(renderer));
        }
    }

    static void clear() { ACTIVE.clear(); }

    static void receive(int id, long tick, float profile) {
        var previous = ACTIVE.get(id);
        if (profile != 0) ACTIVE.put(id, new Threads(previous == null || previous.through <= tick ? tick : previous.began,
                tick + 12, Math.min(1, Math.abs(profile)), profile < 0));
        else if (previous != null) ACTIVE.put(id, new Threads(previous.began, tick + 5, previous.penalty, previous.winged));
    }

    @Override public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState state,
                                 float yaw, float pitch) {
        var level = Minecraft.getInstance().level;
        if (level == null || state.isInvisible || state.isSpectator) return;
        long now = level.getGameTime();
        ACTIVE.values().removeIf(threads -> threads.through <= now);
        var threads = ACTIVE.get(state.id);
        if (threads == null) return;
        float partial = state.partialTick;
        float intensity = Math.clamp((now - threads.began + partial) / 7, 0, 1)
                * Math.clamp((threads.through - now - partial) / 6, 0, 1);
        if (intensity <= .015f) return;
        var model = getParentModel();
        float age = state.ageInTicks;
        float walking = Math.clamp(state.walkAnimationSpeed * 1.3f, 0, 1);
        for (int sign : new int[]{-1, 1}) {
            boolean left = sign > 0;
            ModelPart arm = left ? model.leftArm : model.rightArm;
            ModelPart leg = left ? model.leftLeg : model.rightLeg;
            double z = threads.winged ? .35 : .11;
            double outer = threads.winged ? .76 : .51;
            Vec3 anchor = new Vec3(sign * outer, -.67 + .046 * Math.sin(age * .16 + sign), z);
            Vec3 shoulder = joint(arm, sign * .041f, .015f, .035f);
            Vec3 elbow = joint(arm, sign * .064f, .29f, .044f);
            Vec3 wrist = joint(arm, sign * .064f, .59f, .038f);
            Vec3 knee = joint(leg, 0, .34f, .062f);
            Vec3 ankle = joint(leg, 0, .66f, .090f);
            PoseStack hand = stack;
            SpellGeometry.submit(collector, hand, PortalMaterials.FLOW, (pose, vertices) -> {
                var out = new SpellSurfaces.Writer(pose, vertices, age * .025f);
                thread(out, shoulder, anchor.add(0, -.07, -.045), age, walking, threads, intensity, 0, false);
                thread(out, elbow, anchor.add(sign * .15, .07, 0), age, walking, threads, intensity, 1, false);
                thread(out, wrist, anchor.add(sign * .25, .13, .05), age, walking, threads, intensity, 2, false);
                thread(out, knee, anchor.add(sign * .05, 0, .13), age, walking, threads, intensity, 3, false);
                thread(out, ankle, anchor.add(sign * .21, .08, .25), age, walking, threads, intensity, 4, false);
            });
            SpellGeometry.submit(collector, hand, SpellSurfaces.WHITE.layer, (pose, vertices) -> {
                var out = new SpellSurfaces.Writer(pose, vertices, 0);
                thread(out, shoulder, anchor.add(0, -.07, -.045), age, walking, threads, intensity, 0, true);
                thread(out, elbow, anchor.add(sign * .15, .07, 0), age, walking, threads, intensity, 1, true);
                thread(out, wrist, anchor.add(sign * .25, .13, .05), age, walking, threads, intensity, 2, true);
                thread(out, knee, anchor.add(sign * .05, 0, .13), age, walking, threads, intensity, 3, true);
                thread(out, ankle, anchor.add(sign * .21, .08, .25), age, walking, threads, intensity, 4, true);
                marker(out, anchor, age, intensity);
            });
        }
        Vec3 upper = joint(model.body, 0, .12f, .14f);
        Vec3 central = new Vec3(0, -.78, threads.winged ? .34 : -.12);
        SpellGeometry.submit(collector, stack, SpellSurfaces.WHITE.layer, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, 0);
            thread(out, upper, central, age, walking, threads, intensity, 5, true);
            marker(out, central, age, intensity);
        });
    }

    private static Vec3 joint(ModelPart part, float x, float y, float z) {
        var local = new PoseStack();
        part.translateAndRotate(local);
        Vector3f point = local.last().pose().transformPosition(new Vector3f(x, y, z));
        return new Vec3(point.x, point.y, point.z);
    }

    private static void thread(SpellSurfaces.Writer out, Vec3 joint, Vec3 anchor, float age, float walking,
                               Threads threads, float intensity, int index, boolean core) {
        var end = anchor;
        var start = anchor.lerp(joint, intensity);
        var axis = end.subtract(start).normalize();
        Vec3 tangent = axis.cross(new Vec3(0, 0, 1)).normalize();
        if (tangent.lengthSqr() < .5) tangent = new Vec3(1, 0, 0);
        Vec3 depth = tangent.cross(axis).normalize();
        double slack = (.10 - walking * .075) * (1 - .39 * threads.penalty);
        Vec3 previous = start;
        for (int i = 1; i <= 16; i++) {
            double t = i / 16d;
            double wave = Math.sin(t * Math.PI) * slack;
            Vec3 next = start.lerp(end, t).add(depth.scale(wave))
                    .add(tangent.scale(Math.sin(t * 8 + age * .19 + index) * wave * .54));
            double pulse = .5 + .5 * Math.cos(t * 12 + age * .61 + index * 1.8);
            double width = core ? .0029 + pulse * .0033 : .012 + pulse * .0037;
            int rgb = core ? (pulse > .84 ? 0xf2ffff : 0x9ce6ff) : 0x3eafec;
            int alpha = (int)(255 * intensity * (core ? (threads.winged ? .68 : .49) + pulse * .27 : .44));
            int tint = Math.min(255, alpha) << 24 | rgb;
            band(out, previous, next, tangent.scale(width), tint);
            band(out, previous, next, depth.scale(width), tint);
            previous = next;
        }
    }

    private static void marker(SpellSurfaces.Writer out, Vec3 center, float age, float strength) {
        double size = (.033 + .006 * Math.sin(age * .36)) * strength;
        int color = (int)(strength * 232) << 24 | 0xb7f4ff;
        for (Vec3 axis : new Vec3[]{new Vec3(1, 0, 0), new Vec3(0, 0, 1)}) {
            out.vertex(center.add(UP.scale(size)), color);
            out.vertex(center.add(axis.scale(size)), color);
            out.vertex(center.subtract(UP.scale(size)), color);
            out.vertex(center.subtract(axis.scale(size)), color);
        }
    }

    private static void band(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 side, int color) {
        out.vertex(a.subtract(side), color);
        out.vertex(b.subtract(side), color);
        out.vertex(b.add(side), color);
        out.vertex(a.add(side), color);
    }
}
