package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import dev.maxmod.MaxMod;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.special.NoDataSpecialModelRenderer;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterSpecialModelRendererEvent;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** The full item's shape is submitted under Minecraft's held-item transform. */
@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class FullbringSwordModel implements NoDataSpecialModelRenderer {
    private static final Identifier CLAD = MaxMod.id("fullbring_clad_sword");
    private static final Identifier COMPLETE = MaxMod.id("fullbring_complete_sword");
    private static final int SEGMENTS = 32;
    private static final int INK = 0xff0c0c10;
    private static final int SPINE = 0xff26282f;
    private static final int BEVEL = 0xff303238;
    private static final int CUTTING_EDGE = 0xff4a1920;
    private static final int WRAP = 0xff393338;
    // ItemTransform applies a -0.5 center offset after the handheld display transform.
    // The geometry therefore starts at the source sword's grip in 0..1 model coordinates.
    private static final float GRIP_XY = 4f / 16;
    private static final float GRIP_Z = 8f / 16;

    public record Unbaked(boolean complete) implements SpecialModelRenderer.Unbaked<Void> {
        public static final MapCodec<Unbaked> CODEC = Codec.BOOL.optionalFieldOf("complete", false)
                .xmap(Unbaked::new, Unbaked::complete);

        @Override public SpecialModelRenderer<Void> bake(SpecialModelRenderer.BakingContext context) {
            return new FullbringSwordModel(complete);
        }

        @Override public MapCodec<Unbaked> type() { return CODEC; }
    }

    @SubscribeEvent
    public static void register(RegisterSpecialModelRendererEvent event) {
        event.register(MaxMod.id("fullbring_sword"), Unbaked.CODEC);
    }

    private final boolean complete;

    private FullbringSwordModel(boolean complete) {
        this.complete = complete;
    }

    public static Identifier forPlayer(Player player) {
        if (player.isSpectator()) return null;
        if (MagicClient.mantle(player.getId(), player.level().getGameTime())) return COMPLETE;
        return FullbringManifestLayer.cladActive(player.getId()) ? CLAD : null;
    }

    @Override
    public void getExtents(Consumer<Vector3fc> points) {
        for (float x : new float[]{.04f, 1.67f})
            for (float y : new float[]{.04f, 1.60f})
                for (float z : new float[]{.38f, .62f})
                    points.accept(new Vector3f(x, y, z));
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, int overlay,
                       boolean foil, int outlineColor) {
        var game = Minecraft.getInstance();
        float time = game.level == null ? 0 : game.level.getGameTime() % 12000
                + game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        stack.pushPose();
        stack.translate(GRIP_XY, GRIP_XY, GRIP_Z);
        stack.mulPose(Axis.ZP.rotationDegrees(-45));
        SpellGeometry.submit(collector, stack, PortalMaterials.FULLBRING_CLOTH, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, 0, light);
            buildBlade(out);
            buildGrip(out);
        });
        SpellGeometry.submit(collector, stack, PortalMaterials.FULLBRING_INK, (pose, vertices) -> {
            var out = new SpellSurfaces.Writer(pose, vertices, time * .02f);
            animateEdge(out, time);
        });
        stack.popPose();
    }

    private Vec3 blade(double t, double edge, double height) {
        double tip = Math.pow(Math.clamp((1 - t) / (complete ? .19 : .24), 0, 1), .87);
        double shoulder = Math.sin(Math.PI * Math.sqrt(t));
        double sweep = (complete ? .055 : .16) * t * t * t;
        double shortEdge = (.046 + (complete ? .012 : .026) * shoulder) * tip;
        double longEdge = (.064 + (complete ? .018 : .044) * shoulder) * tip;
        double bevel = (.021 + .012 * shoulder) * tip;
        return new Vec3(sweep + edge * (edge < 0 ? longEdge : shortEdge), .133 + (complete ? 1.42 : 1.70) * t,
                height * bevel);
    }

    private void buildBlade(SpellSurfaces.Writer out) {
        for (int i = 0; i < SEGMENTS; i++) {
            double a = i / (double) SEGMENTS, b = (i + 1d) / SEGMENTS;
            for (int side = -1; side <= 1; side += 2) {
                panel(out, a, b, -1, -.93, 0, .14 * side, CUTTING_EDGE);
                panel(out, a, b, -.93, -.65, .14 * side, .62 * side, BEVEL);
                panel(out, a, b, -.65, .34, .62 * side, side, INK);
                panel(out, a, b, .34, 1, side, 0, SPINE);
            }
        }
        quad(out, blade(0, -1, 0), blade(0, .34, 1), blade(0, 1, 0), blade(0, .34, -1),
                INK, INK, 0, 1);
    }

    private void buildGrip(SpellSurfaces.Writer out) {
        QuincyBowLayer.segment(out, new Vec3(0, -.147, 0), new Vec3(0, .139, 0), .040, .047, INK);
        QuincyBowLayer.segment(out, new Vec3(0, -.163, 0), new Vec3(0, -.135, 0), .047, .041, SPINE);
        for (int i = 0; i < 5; i++) {
            double y = -.12 + i * .041;
            QuincyBowLayer.segment(out, new Vec3(0, y, 0), new Vec3(0, y + .013, 0), .043, .044, WRAP);
        }
        QuincyBowLayer.segment(out, new Vec3(-.094, .108, 0), new Vec3(.085, .124, 0),
                .032, .023, SPINE);
    }

    private void animateEdge(SpellSurfaces.Writer out, float time) {
        for (int i = 0; i < SEGMENTS; i++) {
            double a = i / (double) SEGMENTS, b = (i + 1d) / SEGMENTS;
            for (int side = -1; side <= 1; side += 2) {
                Vec3 heel = blade(a, -.996, 0).add(0, 0, .004 * side);
                Vec3 tip = blade(b, -.996, 0).add(0, 0, .004 * side);
                double heelWidth = .008 + .043 * energy(a, time);
                double tipWidth = .008 + .043 * energy(b, time);
                Vec3 outsideHeel = heel.add(-heelWidth, 0, side * heelWidth * .36);
                Vec3 outsideTip = tip.add(-tipWidth, 0, side * tipWidth * .36);
                int glow = (int) (74 + 145 * energy((a + b) * .5, time)) << 24 | 0xef243a;
                quad(out, heel, tip, outsideTip, outsideHeel, glow, 0x00a50e2e, a, b);
            }
        }
    }

    private static double energy(double at, float time) {
        double travel = .5 + .34 * Math.sin(at * 23 - time * .46) + .16 * Math.sin(at * 61 + time * .24);
        return Math.sin(Math.PI * at) * travel * travel;
    }

    private void panel(SpellSurfaces.Writer out, double a, double b, double from, double to,
                       double lower, double upper, int color) {
        quad(out, blade(a, from, lower), blade(b, from, lower), blade(b, to, upper), blade(a, to, upper),
                color, color, a, b);
    }

    private static void quad(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, int inner, int outer,
                             double from, double to) {
        out.vertex(a, inner, 0, (float) from);
        out.vertex(b, inner, 0, (float) to);
        out.vertex(c, outer, 1, (float) to);
        out.vertex(d, outer, 1, (float) from);
    }
}
