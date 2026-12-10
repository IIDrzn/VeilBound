package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MaxMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = MaxMod.ID, value = Dist.CLIENT)
public final class FullbringArmorLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private static final net.minecraft.client.renderer.rendertype.RenderType SURFACE =
            RenderTypes.entityCutout(MaxMod.id("textures/entity/fullbring_mantle_panels.png"));
    private static final Vec3 FRONT = new Vec3(0, 0, -1);
    private static final Vec3 BACK = new Vec3(0, 0, 1);
    private static final Vec3 TOP = new Vec3(0, -1, 0);
    private static final Vec3 BOTTOM = new Vec3(0, 1, 0);
    private static final RandomSource ARM_CUBE = RandomSource.create(0);

    private enum Material {
        IVORY(0xfff5f0e8, 0), BEVEL(0xffb6bac4, 0), RECESS(0xff747d8b, 0),
        SUIT(0xff1f2530, 1), MINT(0xffb2efd9, 2);

        final int color;
        final int tile;

        Material(int color, int tile) {
            this.color = color;
            this.tile = tile;
        }
    }

    private static final List<Facet> CHEST = chest();
    private static final List<Facet> COLLAR = collar();
    private static final List<Facet> VISOR = visor();
    private static final List<Facet> BOOT = boot();
    private static final List<Facet> LEFT_HIP = hip(1);
    private static final List<Facet> RIGHT_HIP = hip(-1);
    private static final List<Facet> SLEEVE = sleeve(2.29);
    private static final List<Facet> SLIM_SLEEVE = sleeve(1.79);
    private static final List<Facet> GAUNTLET = gauntlet(2.28);
    private static final List<Facet> SLIM_GAUNTLET = gauntlet(1.78);
    private static final List<Facet> LEFT_SHOULDER = shoulder(1, 2.36);
    private static final List<Facet> RIGHT_SHOULDER = shoulder(-1, 2.36);
    private static final List<Facet> SLIM_LEFT_SHOULDER = shoulder(1, 1.86);
    private static final List<Facet> SLIM_RIGHT_SHOULDER = shoulder(-1, 1.86);

    private FullbringArmorLayer(AvatarRenderer<AbstractClientPlayer> renderer) {
        super(renderer);
    }

    @SubscribeEvent
    public static void addLayers(EntityRenderersEvent.AddLayers event) {
        for (var skin : event.getSkins()) {
            var renderer = event.getPlayerRenderer(skin);
            if (renderer != null) renderer.addLayer(new FullbringArmorLayer(renderer));
        }
    }

    @Override
    public void submit(PoseStack stack, SubmitNodeCollector collector, int light, AvatarRenderState state,
                       float yaw, float pitch) {
        var game = Minecraft.getInstance();
        if (game.level == null || state.isInvisible || state.isSpectator
                || !MagicClient.mantle(state.id, game.level.getGameTime())) return;
        float progress = MagicClient.mantleAssembly(state.id, game.level.getGameTime(), state.partialTick);
        var model = getParentModel();
        piece(stack, collector, model.leftLeg, BOOT, light, 0, 8, stage(progress, .63f, .86f));
        piece(stack, collector, model.rightLeg, BOOT, light, 0, 8, stage(progress, .63f, .86f));
        piece(stack, collector, model.leftLeg, LEFT_HIP, light, 0, 1, stage(progress, .65f, .89f));
        piece(stack, collector, model.rightLeg, RIGHT_HIP, light, 0, 1, stage(progress, .65f, .89f));
        piece(stack, collector, model.body, CHEST, light, 0, 8, stage(progress, .57f, .84f));
        piece(stack, collector, model.body, COLLAR, light, 0, 1, stage(progress, .72f, .91f));
        arm(stack, collector, model.leftArm, light, progress, state.mainArm == net.minecraft.world.entity.HumanoidArm.LEFT, true);
        arm(stack, collector, model.rightArm, light, progress, state.mainArm == net.minecraft.world.entity.HumanoidArm.RIGHT, true);
        piece(stack, collector, model.head, VISOR, light, 0, -3.6, stage(progress, .77f, .96f));
    }

    public static void firstPerson(PoseStack stack, SubmitNodeCollector collector, ModelPart arm, int light) {
        var game = Minecraft.getInstance();
        var player = game.player;
        if (game.level == null || player == null || player.isInvisible() || player.isSpectator()
                || !MagicClient.mantle(player.getId(), game.level.getGameTime())) return;
        float progress = MagicClient.mantleAssembly(player.getId(), game.level.getGameTime(),
                game.getDeltaTracker().getGameTimeDeltaPartialTick(false));
        boolean main = (arm.x < 0) == (player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT);
        arm(stack, collector, arm, light, progress, main, false);
    }

    private static void arm(PoseStack stack, SubmitNodeCollector collector, ModelPart model, int light,
                            float progress, boolean main, boolean shoulder) {
        var cube = model.getRandomCube(ARM_CUBE);
        boolean slim = cube.maxX - cube.minX < 3.5f;
        double x = (cube.minX + cube.maxX) * .5;
        piece(stack, collector, model, slim ? SLIM_SLEEVE : SLEEVE, light, x, 5, stage(progress, .55f, .85f));
        piece(stack, collector, model, slim ? SLIM_GAUNTLET : GAUNTLET, light, x, 8,
                stage(progress, main ? .34f : .59f, main ? .67f : .86f));
        if (shoulder) {
            var plate = model.x < 0 ? (slim ? SLIM_RIGHT_SHOULDER : RIGHT_SHOULDER)
                    : (slim ? SLIM_LEFT_SHOULDER : LEFT_SHOULDER);
            piece(stack, collector, model, plate, light, x, 1, stage(progress, .61f, .86f));
        }
    }

    private static float stage(float progress, float start, float end) {
        float fraction = Math.clamp((progress - start) / (end - start), 0, 1);
        return fraction * fraction * (3 - 2 * fraction);
    }

    private static void piece(PoseStack stack, SubmitNodeCollector collector, ModelPart anchor, List<Facet> shape,
                              int light, double x, double centerY, float growth) {
        if (growth <= .01f) return;
        stack.pushPose();
        anchor.translateAndRotate(stack);
        stack.translate(x / 16, centerY / 16, 0);
        stack.scale(.83f + growth * .17f, growth, .9f + growth * .10f);
        stack.translate(0, -centerY / 16, 0);
        collector.submitCustomGeometry(stack, SURFACE, (pose, vertices) -> {
            for (Facet face : shape) face.write(pose, vertices, light);
        });
        stack.popPose();
    }

    private static List<Facet> chest() {
        var mesh = new Mesh();
        mesh.shell(Material.SUIT, new Slice(-.27, 4.30, 2.30, 0), new Slice(2.8, 4.32, 2.32, 0),
                new Slice(7.9, 4.30, 2.31, 0), new Slice(12.28, 4.30, 2.31, 0));
        for (int sign : new int[]{-1, 1}) {
            // These plates leave a broad black U across the upper chest, with exposed ribs beneath it.
            mesh.front(Material.IVORY, 2.69, sign, 2.80, -.12, 4.14, .24, 4.35, 3.35,
                    3.98, 5.35, 3.20, 6.53, 1.78, 7.16, .32, 6.99, .72, 5.47, 2.14, 4.99, 2.81, 3.54);
            mesh.front(Material.BEVEL, 2.76, sign, 2.31, .17, 2.88, .03, 2.59, 2.86, 1.72, 4.75,
                    .46, 5.73, .24, 5.29, 1.32, 4.19, 2.10, 2.58);
            mesh.front(Material.IVORY, 2.83, sign, 2.43, .13, 2.75, .06, 2.48, 2.88, 1.61, 4.64,
                    .46, 5.56, .32, 5.39, 1.42, 4.28, 2.21, 2.66);
            for (int rib = 0; rib < 4; rib++) {
                double y = 6.93 + rib * 1.16;
                mesh.front(Material.BEVEL, 2.73 - rib * .04, sign, 1.4, y, 3.97, y - .43,
                        3.81, y + .46, 3.06, y + .92, 2.05, y + .84, 1.29, y + .37);
                mesh.front(Material.IVORY, 2.79 - rib * .04, sign, 1.46, y + .11, 3.89, y - .34,
                        3.72, y + .41, 3.04, y + .78, 2.07, y + .69, 1.41, y + .31);
            }
            mesh.front(Material.IVORY, 2.92, sign, .05, 4.95, .45, 5.05, 1.07, 6.09,
                    1.04, 11.65, .69, 12.35, .13, 12.14, .09, 8.12);
            mesh.rear(Material.BEVEL, 2.40, sign, .51, .29, 3.92, .77, 3.97, 5.10, 2.77, 6.94,
                    1.65, 9.78, .56, 11.99, .34, 8.76);
            mesh.rear(Material.IVORY, 2.49, sign, .79, .48, 3.79, .94, 3.81, 5.09, 2.62, 6.86,
                    1.37, 9.91, .69, 11.48, .56, 8.68);
            mesh.rear(Material.MINT, 2.54, sign, .8, .95, 1.09, 1.08, .97, 5.22, .77, 6.33, .65, 5.15);
        }
        return List.copyOf(mesh.faces);
    }

    private static List<Facet> collar() {
        var mesh = new Mesh();
        mesh.shell(Material.SUIT, new Slice(-1.30, 2.06, 2.12, .32), new Slice(.7, 2.27, 2.26, .05));
        for (int sign : new int[]{-1, 1}) {
            mesh.front(Material.IVORY, 2.30, sign, .16, -.78, .92, -.86, 1.92, -1.19, 2.08, -.98,
                    1.98, -.60, 1.08, -.42, .23, -.43);
            mesh.front(Material.IVORY, 2.43, sign, .03, -.70, .29, -.70, .29, 2.47, .10, 3.12, .03, 2.33);
            mesh.front(Material.BEVEL, 2.38, sign, .20, 1.00, 1.13, .78, 1.98, .44, 1.83, .78,
                    1.11, 1.15, .19, 1.42);
        }
        return List.copyOf(mesh.faces);
    }

    private static List<Facet> visor() {
        var mesh = new Mesh();
        for (int sign : new int[]{-1, 1}) {
            Vec3 centerTop = new Vec3(0, -4.02, -4.36);
            Vec3 slopeTop = new Vec3(sign * 2.1, -3.66, -4.34);
            Vec3 outerTop = new Vec3(sign * 4.22, -2.99, -4.14);
            Vec3 centerBottom = new Vec3(0, -3.40, -4.42);
            Vec3 slopeBottom = new Vec3(sign * 2.1, -2.91, -4.39);
            Vec3 outerBottom = new Vec3(sign * 4.22, -2.19, -4.15);
            mesh.quad(Material.IVORY, FRONT, centerTop, slopeTop, slopeBottom, centerBottom);
            mesh.quad(Material.IVORY, FRONT, slopeTop, outerTop, outerBottom, slopeBottom);
            mesh.quad(Material.BEVEL, BOTTOM, centerBottom, slopeBottom, slopeBottom.add(0, -.02, .26), centerBottom.add(0, -.02, .26));
            mesh.quad(Material.BEVEL, BOTTOM, slopeBottom, outerBottom, outerBottom.add(0, -.03, .24), slopeBottom.add(0, -.02, .26));
            mesh.quad(Material.IVORY, new Vec3(sign, 0, 0), outerTop, new Vec3(sign * 4.26, -2.88, -2.51),
                    new Vec3(sign * 4.25, -2.14, -2.58), outerBottom);
        }
        return List.copyOf(mesh.faces);
    }

    private static List<Facet> sleeve(double width) {
        var mesh = new Mesh();
        mesh.shell(Material.SUIT, new Slice(-2.22, width, 2.28, 0), new Slice(10.23, width, 2.29, 0));
        for (int sign : new int[]{-1, 1}) {
            mesh.front(Material.BEVEL, 2.33, sign, width - .10, .15, width, 6.6, width - .4, 7.3,
                    width - .65, 3.5, width - .66, .73);
        }
        return List.copyOf(mesh.faces);
    }

    private static List<Facet> gauntlet(double width) {
        var mesh = new Mesh();
        mesh.shell(Material.BEVEL, new Slice(4.45, width * .58, 2.06, -.17),
                new Slice(5.52, width * 1.08, 2.48, -.06), new Slice(8.95, width * 1.02, 2.49, -.04),
                new Slice(10.23, width * .92, 2.33, 0));
        mesh.front(Material.IVORY, 2.63, 1, -width * .50, 4.66, 0, 4.47, width * .62, 4.83, width * .95, 5.63,
                width * .87, 9.70, width * .61, 10.21, -width * .60, 10.22, -width * .90, 9.86,
                -width * .97, 5.83);
        mesh.front(Material.BEVEL, 2.65, 1, -width * .37, 5.37, -width * .17, 5.10, -.11, 8.95,
                -width * .23, 9.70, -width * .48, 9.63);
        mesh.rear(Material.IVORY, 2.56, 1, -width * .64, 5.05, width * .67, 5.05, width * .92, 7.01,
                width * .73, 9.94, -width * .73, 9.99, -width * .91, 7.10);
        return List.copyOf(mesh.faces);
    }

    private static List<Facet> shoulder(int sign, double width) {
        var mesh = new Mesh();
        double outerWidth = width + .38;
        mesh.shell(Material.BEVEL, new Slice(-2.84, width * .66, 1.91, .03),
                new Slice(-2.24, outerWidth, 2.37, .02), new Slice(-.08, outerWidth, 2.54, .04),
                new Slice(1.24, width, 2.30, .02));
        mesh.front(Material.IVORY, 2.59, sign, -width * .73, -2.30, outerWidth * .59, -2.49,
                outerWidth * .90, -1.83, outerWidth, -.64, width * .86, 1.47, width * .32, 1.74,
                -width * .27, 1.60, -width * .61, .71, -width * .80, -.78);
        mesh.front(Material.SUIT, 2.64, sign, -width * .63, .17, -width * .42, -.47, -width * .19, -.05,
                -width * .09, .68, -width * .37, 1.20, -width * .60, .82);
        mesh.rear(Material.IVORY, 2.57, sign, -width * .78, -2.11, outerWidth * .51, -2.41,
                outerWidth * .92, -1.67, outerWidth * .94, -.03, width * .55, 1.51,
                -width * .37, 1.37, -width * .72, .50);
        return List.copyOf(mesh.faces);
    }

    private static List<Facet> hip(int sign) {
        var mesh = new Mesh();
        mesh.front(Material.BEVEL, 2.42, sign, .05, -.30, 1.61, -.59, 2.21, -.05,
                2.28, 1.61, 1.51, 5.12, .96, 5.84, 1.01, 3.64);
        mesh.front(Material.IVORY, 2.54, sign, .22, -.31, 1.57, -.45, 2.11, -.03,
                2.15, 1.56, 1.36, 5.13, 1.04, 5.63, 1.16, 3.56);
        mesh.front(Material.IVORY, 2.32, sign, .65, 4.09, 1.12, 3.79, 1.17, 6.06,
                .41, 7.37, .12, 7.06, .53, 5.61);
        mesh.rear(Material.IVORY, 2.38, sign, .17, -.40, 1.91, -.26, 2.06, .60,
                1.67, 3.96, .92, 4.84, .78, 2.55);
        return List.copyOf(mesh.faces);
    }

    private static List<Facet> boot() {
        var mesh = new Mesh();
        mesh.shell(Material.SUIT, new Slice(-.28, 2.31, 2.30, 0), new Slice(12.27, 2.31, 2.30, 0));
        mesh.shell(Material.BEVEL, new Slice(6.47, 1.97, 2.21, -.01), new Slice(7.29, 2.29, 2.45, -.05),
                new Slice(10.48, 2.06, 2.32, 0), new Slice(11.58, 2.06, 2.55, -.31),
                new Slice(12.24, 2.17, 2.53, -.34));
        mesh.front(Material.IVORY, 2.57, 1, -1.64, 6.84, -.66, 6.0, .60, 5.98, 1.61, 6.83,
                1.84, 8.34, 1.56, 10.79, 1.87, 11.66, 1.75, 12.19, -1.78, 12.19,
                -1.86, 11.66, -1.57, 10.78, -1.84, 8.35);
        mesh.front(Material.RECESS, 2.60, 1, -.72, 6.72, -.13, 6.42, .62, 6.65, .83, 7.35, .56, 8.18, -.52, 8.20, -.83, 7.33);
        mesh.front(Material.IVORY, 2.63, 1, -.59, 6.80, -.12, 6.55, .53, 6.78, .68, 7.35, .49, 7.94, -.40, 7.99, -.68, 7.32);
        return List.copyOf(mesh.faces);
    }

    private record Slice(double y, double width, double depth, double z) {
        Vec3 point(int index) {
            double cut = .10;
            return switch (index) {
                case 0 -> new Vec3(-width + cut, y, z - depth);
                case 1 -> new Vec3(width - cut, y, z - depth);
                case 2 -> new Vec3(width, y, z - depth + cut);
                case 3 -> new Vec3(width, y, z + depth - cut);
                case 4 -> new Vec3(width - cut, y, z + depth);
                case 5 -> new Vec3(-width + cut, y, z + depth);
                case 6 -> new Vec3(-width, y, z + depth - cut);
                default -> new Vec3(-width, y, z - depth + cut);
            };
        }
    }

    private record Facet(Vec3 a, Vec3 b, Vec3 c, Vec3 d, Vec3 normal, Material material) {
        void write(PoseStack.Pose pose, VertexConsumer target, int light) {
            float u = (4 + 16 * material.tile) / 64f;
            float v = 4 / 16f;
            emit(pose, target, a, u, v, light);
            emit(pose, target, b, u + .125f, v, light);
            emit(pose, target, c, u + .125f, v + .5f, light);
            emit(pose, target, d, u, v + .5f, light);
        }

        private void emit(PoseStack.Pose pose, VertexConsumer target, Vec3 point, float u, float v, int light) {
            target.addVertex(pose, (float) point.x / 16, (float) point.y / 16, (float) point.z / 16)
                    .setColor(material.color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                    .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
        }
    }

    private static final class Mesh {
        final List<Facet> faces = new ArrayList<>();

        void front(Material material, double depth, int side, double... outline) {
            flat(material, depth, side, FRONT, outline);
        }

        void rear(Material material, double depth, int side, double... outline) {
            flat(material, depth, side, BACK, outline);
        }

        void flat(Material material, double depth, int side, Vec3 normal, double[] outline) {
            var points = new ArrayList<Vec3>(outline.length / 2);
            for (int i = 0; i < outline.length; i += 2)
                points.add(new Vec3(outline[i] * side, outline[i + 1], depth * normal.z));
            polygon(material, normal, points);
        }

        // Triangulate the concave armor silhouettes so the edges follow the cutouts.
        void polygon(Material material, Vec3 normal, List<Vec3> points) {
            double orientation = 0;
            for (int i = 0; i < points.size(); i++) {
                Vec3 a = points.get(i), b = points.get((i + 1) % points.size());
                orientation += a.x * b.y - b.x * a.y;
            }
            while (points.size() > 3) {
                boolean clipped = false;
                for (int i = 0; i < points.size(); i++) {
                    Vec3 a = points.get((i + points.size() - 1) % points.size());
                    Vec3 b = points.get(i), c = points.get((i + 1) % points.size());
                    if (turn(a, b, c) * orientation <= .00001) continue;
                    boolean occupied = false;
                    for (Vec3 p : points) {
                        if (p == a || p == b || p == c) continue;
                        if (turn(a, b, p) * orientation >= 0 && turn(b, c, p) * orientation >= 0
                                && turn(c, a, p) * orientation >= 0) {
                            occupied = true;
                            break;
                        }
                    }
                    if (occupied) continue;
                    quad(material, normal, a, b, c, c);
                    points.remove(i);
                    clipped = true;
                    break;
                }
                if (!clipped) break;
            }
            if (points.size() == 3) quad(material, normal, points.get(0), points.get(1), points.get(2), points.get(2));
        }

        private double turn(Vec3 a, Vec3 b, Vec3 c) {
            return (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x);
        }

        void shell(Material material, Slice... rings) {
            for (int row = 0; row < rings.length - 1; row++) {
                Slice high = rings[row], low = rings[row + 1];
                for (int edge = 0; edge < 8; edge++) {
                    int next = (edge + 1) % 8;
                    Vec3 a = high.point(edge), b = high.point(next);
                    Vec3 out = a.add(b).scale(.5).subtract(0, high.y, high.z).normalize();
                    quad(material, out, a, b, low.point(next), low.point(edge));
                }
            }
            cap(material, rings[0], TOP);
            cap(material, rings[rings.length - 1], BOTTOM);
        }

        void cap(Material material, Slice ring, Vec3 out) {
            Vec3 center = new Vec3(0, ring.y, ring.z);
            for (int edge = 0; edge < 8; edge++) {
                Vec3 a = ring.point(edge), b = ring.point((edge + 1) % 8);
                quad(material, out, a, b, center, center);
            }
        }

        void quad(Material material, Vec3 out, Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
            Vec3 normal = b.subtract(a).cross(c.subtract(a)).normalize();
            if (normal.dot(out) < 0) faces.add(new Facet(a, d, c, b, normal.scale(-1), material));
            else faces.add(new Facet(a, b, c, d, normal, material));
        }
    }
}
