package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Socketed bone plates and fabric, attached to the live avatar pose. */
public final class VastoBodyVisuals {
    private static final RandomSource CUBE = RandomSource.create(0);
    private static final int INK = 0xff15131b;
    private static final int BONE = 0xffeee4ce;
    private static final int EDGE = 0xff8c746e;
    private static final int SCAR = 0xff853344;
    private static final int SHADOW = 0xff07060b;
    private static final int SIDES = 28;

    private VastoBodyVisuals() {}

    static void draw(PoseStack stack, SubmitNodeCollector collector, PlayerModel model,
                     int light, float time, boolean broken) {
        section(stack, collector, model.body, light, (out, fit) -> torso(out, fit, broken));
        section(stack, collector, model.leftArm, light, (out, fit) -> arm(out, fit, false, broken, time));
        section(stack, collector, model.rightArm, light, (out, fit) -> arm(out, fit, true, broken, time));
        section(stack, collector, model.leftLeg, light, (out, fit) -> leg(out, fit, 1, broken, time));
        section(stack, collector, model.rightLeg, light, (out, fit) -> leg(out, fit, -1, broken, time));
        float leftStride = model.leftLeg.xRot;
        float rightStride = model.rightLeg.xRot;
        section(stack, collector, model.body, light, (out, fit) -> skirt(out, time, leftStride, rightStride));
    }

    public static void firstPerson(PoseStack stack, SubmitNodeCollector collector, ModelPart part, int light) {
        var game = Minecraft.getInstance();
        var player = game.player;
        if (game.level == null || player == null || player.isInvisible() || player.isSpectator()
                || !MagicClient.vastoAppearance(player.getId(), game.level.getGameTime())) return;
        float age = player.tickCount + game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        boolean dark = part.x < 0;
        boolean broken = MagicClient.brokenVastoMask(player.getId());
        section(stack, collector, part, light, (out, fit) -> arm(out, fit, dark, broken, age));
    }

    private record Fit(double x, double z, double top, double bottom) {}

    @FunctionalInterface
    private interface PartDraw { void render(SpellSurfaces.Writer out, Fit fit); }

    private static void section(PoseStack stack, SubmitNodeCollector collector, ModelPart part,
                                int light, PartDraw draw) {
        if (part.isEmpty()) return;
        ModelPart.Cube cube = part.getRandomCube(CUBE);
        Fit fit = new Fit((cube.maxX - cube.minX) / 32d + .042,
                (cube.maxZ - cube.minZ) / 32d + .048, cube.minY / 16d - .035, cube.maxY / 16d + .035);
        stack.pushPose();
        part.translateAndRotate(stack);
        stack.translate((cube.minX + cube.maxX) / 32d, 0, (cube.minZ + cube.maxZ) / 32d);
        SpellGeometry.submit(collector, stack, PortalMaterials.VASTO_BODY, (pose, vertices) ->
                draw.render(new SpellSurfaces.Writer(pose, vertices, 0, light), fit));
        stack.popPose();
    }

    private static void torso(SpellSurfaces.Writer out, Fit fit, boolean broken) {
        bodyShell(out, fit, 0x121019, 0x25202b);
        hollowSocket(out, fit.z);
        for (int side = -1; side <= 1; side += 2) {
            boolean fractured = broken && side == -1;
            plate(out, fit.z, side, .026, .019, new double[]{
                    .018,.035, .090,.012, .239,.018, .271,.053, .203,.093, .151,.111, .063,.083});
            if (!fractured) {
                plate(out, fit.z, side, .033, .034, new double[]{
                        .148,.136, .223,.079, .274,.084, .277,.165, .246,.264, .164,.285, .129,.266, .151,.222});
            } else {
                plate(out, fit.z, side, .023, .024, new double[]{
                        .194,.112, .256,.089, .273,.103, .243,.153, .212,.169, .219,.205, .180,.168});
            }
            for (int rib = 0; rib < 4; rib++) {
                if (fractured && rib == 1) continue;
                double y = .322 + rib * .083;
                double width = .291 - rib * .013;
                double crack = fractured ? .025 : 0;
                plate(out, fit.z, side, .023, .030 - rib * .003, new double[]{
                        .021 + crack,y + .014, .079 + crack,y - .009, .167,y - .018, width,y - .031,
                        width - .015,y + .027, .188,y + .051, .081 + crack,y + .056, .033 + crack,y + .040});
            }
            plate(out, fit.z, side, .028, .022, new double[]{
                    .026,.648, .083,.629, .209,.610, .257,.647, .207,.694, .102,.714, .038,.733});
            plate(out, -fit.z, side, .025, .034, new double[]{
                    .030,.067, .116,.046, .247,.054, .279,.112, .236,.208, .136,.267, .069,.238});
            plate(out, -fit.z, side, .020, .028, new double[]{
                    .027,.305, .092,.277, .151,.271, .250,.299, .200,.390, .123,.434, .061,.407});
            plate(out, -fit.z, side, .028, .012, new double[]{
                    .022,.459, .141,.420, .222,.429, .178,.504, .137,.525, .037,.552});
        }
    }

    /** The near-black chest opening sits in front of the shell to cover the player skin. */
    private static void hollowSocket(SpellSurfaces.Writer out, double shellDepth) {
        double[] radius = {.112, .089, .073, 0};
        double[] depth = {shellDepth + .022, shellDepth + .042, shellDepth + .024, shellDepth + .009};
        int[] color = {0xff53505a, 0xff25212e, 0xff07060a, 0xff030206};
        for (int ring = 0; ring < radius.length - 1; ring++) {
            for (int i = 0; i < 32; i++) {
                double a = Math.TAU * i / 32, b = Math.TAU * (i + 1) / 32;
                out.vertex(socketPoint(a, radius[ring], -depth[ring]), color[ring], 0, 0);
                out.vertex(socketPoint(b, radius[ring], -depth[ring]), color[ring], 1, 0);
                out.vertex(socketPoint(b, radius[ring + 1], -depth[ring + 1]), color[ring + 1], 1, 1);
                out.vertex(socketPoint(a, radius[ring + 1], -depth[ring + 1]), color[ring + 1], 0, 1);
            }
        }
    }

    private static Vec3 socketPoint(double angle, double radius, double depth) {
        return new Vec3(radius * Math.cos(angle), .218 + radius * Math.sin(angle), depth);
    }

    /** Beveled relief; sign of surfaceDepth selects the side of the body, independent of view. */
    private static void plate(SpellSurfaces.Writer out, double surfaceDepth, int side, double bevel,
                              double height, double[] outline) {
        int points = outline.length / 2;
        double x = 0, y = 0;
        for (int i = 0; i < points; i++) {
            x += outline[2 * i];
            y += outline[2 * i + 1];
        }
        double z = Math.copySign(Math.abs(surfaceDepth) + .005, -surfaceDepth);
        double sign = Math.signum(z);
        Vec3 center = new Vec3(side * x / points, y / points, z + sign * (bevel + height));
        for (int i = 0; i < points; i++) {
            int next = (i + 1) % points;
            Vec3 a = new Vec3(side * outline[2 * i], outline[2 * i + 1], z);
            Vec3 b = new Vec3(side * outline[2 * next], outline[2 * next + 1], z);
            Vec3 c = b.lerp(center, .24).add(0, 0, sign * bevel * .68);
            Vec3 d = a.lerp(center, .24).add(0, 0, sign * bevel * .68);
            int rim = i > points / 2 ? 0xff917875 : 0xffbfa895;
            int top = i > points / 2 ? 0xffcdc0a9 : BONE;
            quad(out, a, b, c, d, rim, top, i / (float) points, (i + 1f) / points);
            quad(out, d, c, center, center, top, BONE, i / (float) points, (i + 1f) / points);
        }
    }

    private static void arm(SpellSurfaces.Writer out, Fit fit, boolean dark, boolean broken, float time) {
        bodyShell(out, fit, dark ? 0x101019 : 0x1a171e, dark ? 0x2b2430 : 0x544652);
        double width = fit.x;
        double y = fit.top;
        if (!dark) {
            double elbow = broken ? .211 : .37;
            for (int face = -1; face <= 1; face += 2) {
                plate(out, face * fit.z, 1, .022, .020, new double[]{
                        -width*.72,y+.047, width*.37,y+.028, width*.79,y+.104, width*.54,y+elbow,
                        -width*.15,y+elbow+.026, -width*.68,y+.192});
                if (!broken) plate(out, face * fit.z, -1, .014, .015, new double[]{
                        -width*.64,y+.375, width*.51,y+.356, width*.68,y+.518, width*.47,y+.572,
                        -width*.52,y+.574, -width*.70,y+.474});
            }
        } else {
            plate(out, fit.z, -1, .008, .014, new double[]{
                    -width*.68,y+.22, width*.54,y+.17, width*.20,y+.251, width*.39,y+.352,
                    -width*.15,y+.301, -width*.41,y+.409, -width*.61,y+.382});
        }
        fringe(out, fit, y + .070, .215, time, dark ? 3 : 6, true);
        fringe(out, fit, fit.bottom - .198, .14, time, dark ? 6 : 4, false);
        claws(out, fit, dark);
    }

    private static void claws(SpellSurfaces.Writer out, Fit fit, boolean dark) {
        for (int i = 0; i < 4; i++) {
            double x = (i - 1.5) * fit.x * .37;
            double span = fit.x * .14;
            double y = fit.bottom - .12 + .012 * Math.abs(i - 1.5);
            double reach = .135 + .029 * (1.5 - Math.abs(i - 1.5));
            Vec3 a = new Vec3(x - span, y, -fit.z - .012);
            Vec3 b = new Vec3(x + span, y - .020, -fit.z - .015);
            Vec3 knuckle = new Vec3(x, y + .073, -fit.z - .038);
            Vec3 point = new Vec3(x * 1.10, y + reach, -fit.z + .041);
            quad(out, a, b, knuckle.add(span * .52, 0, 0), knuckle.add(-span * .52, 0, 0),
                    dark ? EDGE : BONE, dark ? 0xff3a303c : EDGE, 0, 1);
            quad(out, knuckle.add(-span * .52, 0, 0), knuckle.add(span * .52, 0, 0), point, point,
                    0xff211725, SHADOW, 0, 1);
        }
    }

    private static void leg(SpellSurfaces.Writer out, Fit fit, int side, boolean broken, float time) {
        bodyShell(out, fit, 0x111018, 0x2d252f);
        double width = fit.x, end = fit.bottom, start = broken && side < 0 ? end - .240 : end - .335;
        plate(out, fit.z, side, .016, .017, new double[]{
                -width*.73,start+.044, -width*.39,start, width*.49,start+.031, width*.76,end-.086,
                width*.30,end-.018, -width*.60,end-.054, -width*.84,end-.104});
        fringe(out, fit, end - .173, .087, time, 4, false);
    }

    private static void bodyShell(SpellSurfaces.Writer out, Fit fit, int dark, int light) {
        for (int col = 0; col < SIDES; col++) {
            double a = Math.TAU * col / SIDES, b = Math.TAU * (col + 1) / SIDES;
            for (int row = 0; row < 8; row++) {
                double t = row / 8d, u = (row + 1) / 8d;
                int hue = mix(dark, light, .14 + .52 * Math.pow(Math.abs(Math.sin((a + b) * .5)), 2)
                        * (1 - Math.abs(.8 - 2 * t) * .55));
                quad(out, skinPoint(fit, a, t), skinPoint(fit, b, t), skinPoint(fit, b, u), skinPoint(fit, a, u),
                        hue, hue, col / (float) SIDES, (col + 1f) / SIDES);
            }
            Vec3 top = new Vec3(0, fit.top - .014, 0), foot = new Vec3(0, fit.bottom, 0);
            quad(out, skinPoint(fit, a, 0), skinPoint(fit, b, 0), top, top,
                    0xff302632, 0xff231d28, 0, 1);
            quad(out, skinPoint(fit, a, 1), skinPoint(fit, b, 1), foot, foot, INK, INK, 0, 1);
        }
    }

    private static Vec3 skinPoint(Fit fit, double angle, double t) {
        double x = Math.cos(angle), z = Math.sin(angle);
        double shape = 1 + .037 * Math.sin(t * Math.PI);
        return new Vec3(Math.copySign(Math.pow(Math.abs(x), .29), x) * fit.x * shape,
                fit.top + t * (fit.bottom - fit.top),
                Math.copySign(Math.pow(Math.abs(z), .29), z) * fit.z * shape);
    }

    private static void fringe(SpellSurfaces.Writer out, Fit fit, double y, double sweep, float time,
                               int count, boolean shoulder) {
        double t = Math.clamp((y - fit.top) / (fit.bottom - fit.top), 0, 1);
        for (int i = 0; i < count; i++) {
            double angle = i * Math.TAU / count + (shoulder ? .24 : -.21);
            Vec3 root = skinPoint(fit, angle, t);
            Vec3 radial = new Vec3(Math.cos(angle), 0, Math.sin(angle));
            Vec3 side = new Vec3(-radial.z, 0, radial.x);
            Vec3 a = root.add(side.scale(-.051)), b = root.add(side.scale(.051));
            for (int j = 1; j <= 7; j++) {
                double step = j / 7d, curl = Math.sin(time * .24 - 5 * step + i) * step;
                Vec3 ridge = root.add(radial.scale(sweep * step * (.7 + .18 * curl)))
                        .add(side.scale(.053 * curl))
                        .add(0, sweep * step * (shoulder ? -.92 : -.68) + .028 * curl, 0);
                double width = .051 * Math.pow(1 - step, .75);
                Vec3 nextA = ridge.add(side.scale(-width)), nextB = ridge.add(side.scale(width));
                double highlight = Math.sin((j - .5) * Math.PI / 7);
                quad(out, a, b, nextB, nextA, SCAR, mix(0x6b1c32, 0xd85159, .68 * highlight), 0, 1);
                a = nextA;
                b = nextB;
            }
        }
    }

    private static void skirt(SpellSurfaces.Writer out, float time, float leftStride, float rightStride) {
        double stride = Math.min(1, Math.max(Math.abs(leftStride), Math.abs(rightStride)));
        for (int panel = 0; panel < 5; panel++) {
            double first = -.96 + panel * .89, last = first + .935;
            for (int i = 0; i < 12; i++) {
                double u = i / 12d, v = (i + 1) / 12d;
                double a = first + (last - first) * u, b = first + (last - first) * v;
                for (int j = 0; j < 9; j++) {
                    double t = j / 9d, s = (j + 1) / 9d;
                    int drape = mix(0x100e18, 0x37303a, .24 + .32 * Math.sin(i * Math.PI / 12));
                    quad(out, skirtPoint(a, t, u, panel, time, stride), skirtPoint(b, t, v, panel, time, stride),
                            skirtPoint(b, s, v, panel, time, stride), skirtPoint(a, s, u, panel, time, stride),
                            drape, drape, (float) u, (float) v);
                }
            }
        }
    }

    private static Vec3 skirtPoint(double angle, double t, double edge, int panel, float time, double stride) {
        double rear = Math.max(0, Math.sin(angle));
        double torn = .051 * Math.sin(angle * 14 + panel) + .103 * Math.sin(Math.PI * edge);
        double wind = Math.sin(time * .21 - t * 7 + angle * 3) * t * t;
        double y = .705 + Math.min(.649, .425 + .208 * rear + torn - .135 * stride) * t + .024 * wind;
        double radiusX = .272 + (.064 + .035 * stride) * t + .047 * rear * t * t + .018 * wind;
        double radiusZ = .172 + .062 * t + (.118 + .12 * stride) * t * t * rear + .033 * wind;
        return new Vec3(Math.cos(angle) * radiusX, y, Math.sin(angle) * radiusZ);
    }

    private static void quad(SpellSurfaces.Writer out, Vec3 a, Vec3 b, Vec3 c, Vec3 d,
                             int start, int end, float u, float v) {
        out.vertex(a, start, u, 0);
        out.vertex(b, start, v, 0);
        out.vertex(c, end, v, 1);
        out.vertex(d, end, u, 1);
    }

    private static int mix(int from, int to, double blend) {
        int r = (int) (((from >> 16) & 255) * (1 - blend) + ((to >> 16) & 255) * blend);
        int g = (int) (((from >> 8) & 255) * (1 - blend) + ((to >> 8) & 255) * blend);
        int b = (int) ((from & 255) * (1 - blend) + (to & 255) * blend);
        return 0xff000000 | r << 16 | g << 8 | b;
    }
}
