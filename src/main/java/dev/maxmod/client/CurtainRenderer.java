package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MagicNetwork;
import dev.maxmod.MaxMod;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class CurtainRenderer {
    private static final ContextKey<Frame> FRAME = new ContextKey<>(MaxMod.id("curtain_veils"));
    private static MagicNetwork.Curtains state;
    private record Frame(Vec3 camera, int bottom, int top, List<MagicNetwork.Curtain> veils) {}

    private CurtainRenderer() {}

    public static void receive(MagicNetwork.Curtains curtains) { state = curtains; }
    static void clear() { state = null; }

    @SubscribeEvent
    public static void extract(ExtractLevelRenderStateEvent event) {
        var level = Minecraft.getInstance().level;
        if (level == null || state == null || !level.dimension().identifier().equals(state.dimension())) return;
        Vec3 camera = event.getCamera().position();
        List<MagicNetwork.Curtain> nearby = state.walls().stream()
                .filter(wall -> wall.shape().near(camera, 160)).toList();
        if (!nearby.isEmpty()) event.getRenderState().setRenderData(FRAME,
                new Frame(camera, level.getMinY(), dev.maxmod.CurtainShape.ceiling(level), nearby));
    }

    @SubscribeEvent
    public static void submit(SubmitCustomGeometryEvent event) {
        Frame frame = event.getLevelRenderState().getRenderData(FRAME);
        if (frame == null) return;
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), PortalMaterials.VOID, (pose, out) -> {
            for (var wall : frame.veils()) if (wall.opaque()) draw(wall, frame, pose, out);
        });
        event.getSubmitNodeCollector().submitCustomGeometry(event.getPoseStack(), PortalMaterials.GLASS, (pose, out) -> {
            for (var wall : frame.veils()) if (!wall.opaque()) draw(wall, frame, pose, out);
        });
    }

    private static void draw(MagicNetwork.Curtain wall, Frame frame, PoseStack.Pose pose, VertexConsumer out) {
        List<Vec3> points = wall.shape().vertices();
        float scale = .24f;
        float u = 0;
        for (int edge = 0; edge < points.size(); edge++) {
            Vec3 a = points.get(edge).subtract(frame.camera());
            Vec3 b = points.get((edge + 1) % points.size()).subtract(frame.camera());
            float length = (float) b.subtract(a).horizontalDistance();
            if (length < .01) continue;
            // Vanilla fog interpolates distances from vertices. Short panels avoid fogging
            // a nearby wall as though its ceiling and bedrock vertices were at eye level.
            int spans = Math.max(1, (int) Math.ceil(length / 12));
            for (int section = 0; section < spans; section++) {
                float a0 = (float) section / spans, a1 = (float) (section + 1) / spans;
                Vec3 from = a.lerp(b, a0), to = a.lerp(b, a1);
                for (int y = frame.bottom(); y < frame.top(); y += 12) {
                    int ceiling = Math.min(y + 12, frame.top());
                    face(pose, out, from, to, y - frame.camera().y, ceiling - frame.camera().y,
                            u + a0 * length * scale, u + a1 * length * scale,
                            y * scale, ceiling * scale);
                }
            }
            u += length * scale;
        }
        var roof = wall.shape().roofTriangles();
        double y = frame.top() - frame.camera().y;
        if (Math.abs(y) > 160) return;
        for (int i = 0; i < roof.size(); i += 3) {
            roof(pose, out, roof.get(i).subtract(frame.camera()).with(Direction.Axis.Y, y),
                    roof.get(i + 1).subtract(frame.camera()).with(Direction.Axis.Y, y),
                    roof.get(i + 2).subtract(frame.camera()).with(Direction.Axis.Y, y), y, frame.camera(), scale);
        }
    }

    private static void roof(PoseStack.Pose pose, VertexConsumer out, Vec3 a, Vec3 b, Vec3 c,
                             double y, Vec3 camera, float scale) {
        if (Math.max(a.distanceToSqr(b), Math.max(b.distanceToSqr(c), c.distanceToSqr(a))) > 144) {
            Vec3 ab = a.lerp(b, .5), bc = b.lerp(c, .5), ca = c.lerp(a, .5);
            roof(pose, out, a, ab, ca, y, camera, scale);
            roof(pose, out, ab, b, bc, y, camera, scale);
            roof(pose, out, ca, bc, c, y, camera, scale);
            roof(pose, out, ab, bc, ca, y, camera, scale);
            return;
        }
        // Both curtain pipelines use quads. Repeating the final vertex emits one triangle.
        for (Vec3 point : new Vec3[]{a, b, c, c})
            vertex(pose, out, point, y, (float) ((point.x + camera.x) * scale), (float) ((point.z + camera.z) * scale));
    }

    private static void face(PoseStack.Pose pose, VertexConsumer out, Vec3 a, Vec3 b, double low, double high,
                             float u0, float u1, float v0, float v1) {
        vertex(pose, out, a, low, u0, v0);
        vertex(pose, out, b, low, u1, v0);
        vertex(pose, out, b, high, u1, v1);
        vertex(pose, out, a, high, u0, v1);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, Vec3 point, double y,
                               float u, float v) {
        out.addVertex(pose, (float) point.x, (float) y, (float) point.z).setColor(0xffffffff).setUv(u, v)
                .setLight(0xf000f0).setOverlay(OverlayTexture.NO_OVERLAY)
                .setNormal(pose, 0, 1, 0);
    }
}
