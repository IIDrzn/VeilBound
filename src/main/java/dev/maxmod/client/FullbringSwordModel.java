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
    private static final int INK = 0xff100b15;
    private static final int RIDGE = 0xff292136;
    private static final int CUTTING_EDGE = 0xff431124;
    private static final int WRAP = 0xff3d3345;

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
        points.accept(new Vector3f(-.52f, -.52f, -.15f));
        points.accept(new Vector3f(1.55f, 1.55f, .15f));
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, int overlay,
                       boolean foil, int outlineColor) {
        var game = Minecraft.getInstance();
        float time = game.level == null ? 0 : game.level.getGameTime() % 12000
                + game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        stack.pushPose();
        stack.translate(-.22, -.22, 0);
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
        double tip = Math.pow(Math.clamp((1 - t) / .23, 0, 1), .85);
        double body = Math.sin(Math.PI * t);
        double sweep = (complete ? .21 : .42) * t * t * t;
        double shortEdge = (.066 + (complete ? .041 : .074) * body) * tip;
        double longEdge = (.087 + (complete ? .063 : .101) * body) * tip;
        double bevel = (.026 + .021 * body) * tip;
        return new Vec3(sweep + edge * (edge < 0 ? longEdge : shortEdge), .105 + (complete ? 1.59 : 1.85) * t,
                height * bevel);
    }

    private void buildBlade(SpellSurfaces.Writer out) {
        for (int i = 0; i < SEGMENTS; i++) {
            double a = i / (double) SEGMENTS, b = (i + 1d) / SEGMENTS;
            for (int side = -1; side <= 1; side += 2) {
                panel(out, a, b, -1, -.9, 0, .24 * side, CUTTING_EDGE);
                panel(out, a, b, -.9, -.14, .24 * side, side, INK);
                panel(out, a, b, -.14, .08, side, .95 * side, RIDGE);
                panel(out, a, b, .08, .78, .95 * side, .58 * side, INK);
                panel(out, a, b, .78, 1, .58 * side, 0, RIDGE);
            }
        }
        quad(out, blade(0, -1, 0), blade(0, -.14, 1), blade(0, 1, 0), blade(0, -.14, -1),
                INK, INK, 0, 1);
    }

    private void buildGrip(SpellSurfaces.Writer out) {
        QuincyBowLayer.segment(out, new Vec3(0, -.25, 0), new Vec3(0, .108, 0), .046, .055, INK);
        QuincyBowLayer.segment(out, new Vec3(0, -.272, 0), new Vec3(0, -.23, 0), .057, .052, RIDGE);
        for (int i = 0; i < 7; i++) {
            double y = -.224 + i * .044;
            QuincyBowLayer.segment(out, new Vec3(0, y, 0), new Vec3(0, y + .015, 0), .048, .051, WRAP);
        }
        QuincyBowLayer.segment(out, new Vec3(-.15, .065, -.04), new Vec3(.13, .107, .022),
                .035, .021, RIDGE);
    }

    private void animateEdge(SpellSurfaces.Writer out, float time) {
        for (int i = 0; i < SEGMENTS; i++) {
            double a = i / (double) SEGMENTS, b = (i + 1d) / SEGMENTS;
            for (int side = -1; side <= 1; side += 2) {
                Vec3 heel = blade(a, -.996, 0).add(0, 0, .004 * side);
                Vec3 tip = blade(b, -.996, 0).add(0, 0, .004 * side);
                double heelWidth = .012 + .082 * energy(a, time);
                double tipWidth = .012 + .082 * energy(b, time);
                Vec3 outsideHeel = heel.add(-heelWidth, 0, side * heelWidth * .36);
                Vec3 outsideTip = tip.add(-tipWidth, 0, side * tipWidth * .36);
                int glow = (int) (115 + 118 * energy((a + b) * .5, time)) << 24 | 0xff3048;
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
