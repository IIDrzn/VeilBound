package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MaxMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

final class VastoHeadMesh {
    private static final net.minecraft.client.renderer.rendertype.RenderType SURFACE =
            RenderTypes.entityCutout(MaxMod.id("textures/entity/vasto_head_materials.png"));
    private static final Vec3 FRONT = new Vec3(0, 0, -1);
    private static final Vec3 UP = new Vec3(0, -1, 0);
    private static final Vec3 DOWN = new Vec3(0, 1, 0);
    private static final int BONE = 0xffece4d6;
    private static final int EDGE = 0xffa7a3a8;
    private static final int INK = 0xff211d29;
    private static final int CAVITY = 0xff130e18;
    private static final int TOOTH = 0xffe8e1cb;
    private static final int FRACTURE = 0xff716273;
    private static final int[] COPPER = {0xff74341f, 0xffbc5827, 0xffd66c31, 0xffa84724, 0xffe78338};
    private static final int PALE = 0, DARK = 1, HAIR = 2, CLEAN = 3;
    private static final List<Face> COMPLETE = mask(false);
    private static final List<Face> BROKEN = mask(true);

    private VastoHeadMesh() {}

    static void submit(PoseStack stack, SubmitNodeCollector collector, ModelPart head, int light, float time,
                       boolean broken) {
        stack.pushPose();
        head.translateAndRotate(stack);
        List<Face> mask = broken ? BROKEN : COMPLETE;
        collector.submitCustomGeometry(stack, SURFACE, (pose, out) -> {
            mane(pose, out, light, time);
            for (Face face : mask) face.draw(pose, out, light);
        });
        stack.popPose();
    }

    private static List<Face> mask(boolean broken) {
        var mesh = new Mesh();
        scalp(mesh, broken);
        for (int side : new int[]{-1, 1}) {
            boolean missing = broken && side > 0;
            if (missing) {
                // Only the cracked right crown and temple remain. Let the player's eye and skin show through.
                mesh.panel(side, EDGE, PALE, 0, -.562, -.325, .184, -.561, -.318, .278, -.496, -.282,
                        .264, -.369, -.324, .216, -.384, -.345, .201, -.430, -.361, .157, -.419, -.370);
                mesh.panel(side, BONE, PALE, 0, -.565, -.330, .177, -.554, -.324, .229, -.521, -.315,
                        .193, -.458, -.359, .151, -.434, -.376);
                mesh.panel(side, FRACTURE, DARK, .149, -.431, -.378, .199, -.433, -.363,
                        .214, -.385, -.347, .183, -.407, -.370);
                mesh.panel(side, INK, DARK, .093, -.561, -.335, .151, -.555, -.333, .150, -.492, -.352,
                        .164, -.451, -.376, .137, -.440, -.384, .112, -.478, -.368);
            } else {
                brow(mesh, side);
                cheek(mesh, side);
                jaw(mesh, side);
            }
            horn(mesh, side, missing);
        }
        return List.copyOf(mesh.faces);
    }

    private static void scalp(Mesh mesh, boolean broken) {
        double[][] levels = {
                {-.584, .125, .147}, {-.548, .294, .290}, {-.505, .309, .318},
                {-.333, .314, .321}, {-.167, .309, .316}, {.034, .304, .310}
        };
        int segments = 24;
        for (int row = 0; row < levels.length - 1; row++) {
            for (int segment = 0; segment < segments; segment++) {
                double a = segment * Math.TAU / segments;
                double b = (segment + 1) * Math.TAU / segments;
                double center = (a + b) * .5;
                if (broken && Math.cos(center) > -.04 && Math.sin(center) < -.08) continue;
                int color = row >= 2 && Math.sin(center) < -.25 ? CAVITY
                        : Math.sin(center) >= 0 ? 0xff50241d : row < 2 ? EDGE : INK;
                mesh.face(color, color == EDGE ? PALE : DARK, new Vec3(Math.cos(center), 0, Math.sin(center)),
                        scalpPoint(levels[row], a), scalpPoint(levels[row], b),
                        scalpPoint(levels[row + 1], b), scalpPoint(levels[row + 1], a));
            }
        }
        Vec3 top = new Vec3(0, -.587, .02);
        Vec3 bottom = new Vec3(0, .035, .04);
        for (int segment = 0; segment < segments; segment++) {
            double a = segment * Math.TAU / segments, b = (segment + 1) * Math.TAU / segments;
            if (broken && Math.cos((a + b) * .5) > -.04 && Math.sin((a + b) * .5) < -.08) continue;
            mesh.face(EDGE, PALE, UP, top, scalpPoint(levels[0], a), scalpPoint(levels[0], b), scalpPoint(levels[0], b));
            Vec3 c = scalpPoint(levels[5], b);
            mesh.face(INK, DARK, DOWN, bottom, scalpPoint(levels[5], a), c, c);
        }
    }

    private static Vec3 scalpPoint(double[] row, double angle) {
        double x = Math.cos(angle), z = Math.sin(angle);
        return new Vec3(row[1] * Math.copySign(Math.pow(Math.abs(x), .32), x), row[0],
                row[2] * Math.copySign(Math.pow(Math.abs(z), .32), z) + .015);
    }

    private static void brow(Mesh mesh, int side) {
        // Heavier bone ledges shade the cut-in sockets. The forehead markings curve into those sockets.
        mesh.panel(side, BONE, PALE, 0, -.568, -.329, .112, -.583, -.332, .216, -.550, -.331,
                .264, -.478, -.329, .267, -.394, -.352, .184, -.399, -.393, .099, -.357, -.418, 0, -.382, -.395);
        mesh.panel(side, EDGE, PALE, .216, -.548, -.330, .299, -.481, -.253, .296, -.365, -.297,
                .272, -.380, -.352, .263, -.472, -.337);
        mesh.panel(side, INK, DARK, .079, -.574, -.336, .136, -.574, -.337, .151, -.495, -.351,
                .174, -.445, -.378, .227, -.399, -.386, .186, -.372, -.403, .133, -.417, -.398, .098, -.486, -.360);
        mesh.panel(side, INK, DARK, .188, -.553, -.336, .228, -.529, -.337, .250, -.478, -.342,
                .279, -.442, -.335, .273, -.410, -.355, .234, -.437, -.371, .209, -.485, -.355);
        mesh.panel(side, EDGE, PALE, .008, -.489, -.393, .049, -.467, -.415, .088, -.411, -.428,
                .091, -.360, -.414, .023, -.381, -.424);
        mesh.panel(side, BONE, PALE, 0, -.485, -.403, .025, -.458, -.423, .062, -.414, -.431,
                .061, -.373, -.418, 0, -.391, -.431);
        mesh.panel(side, EDGE, PALE, .055, -.348, -.415, .146, -.382, -.421, .245, -.388, -.357,
                .222, -.355, -.377, .132, -.347, -.406);
        mesh.panel(side, CAVITY, DARK, .054, -.347, -.408, .128, -.373, -.404,
                .257, -.388, -.360, .226, -.338, -.370, .148, -.309, -.383, .089, -.319, -.394);
        mesh.triangle(0xffffab29, CLEAN, FRONT, 0xf000f0,
                point(side, .082, -.338, -.416), point(side, .155, -.348, -.412), point(side, .218, -.367, -.395));
        mesh.triangle(0xffffe86e, CLEAN, FRONT, 0xf000f0,
                point(side, .098, -.338, -.419), point(side, .165, -.353, -.412), point(side, .142, -.330, -.415));
    }

    private static void cheek(Mesh mesh, int side) {
        mesh.panel(side, EDGE, PALE, .245, -.351, -.372, .293, -.382, -.298, .311, -.300, -.310,
                .278, -.238, -.349, .260, -.156, -.335, .191, -.134, -.360, .181, -.194, -.396);
        mesh.panel(side, BONE, PALE, .226, -.344, -.393, .298, -.364, -.316, .306, -.296, -.326,
                .266, -.263, -.377, .211, -.246, -.405, .180, -.271, -.420, .182, -.294, -.412);
        mesh.panel(side, INK, DARK, .212, -.275, -.417, .267, -.275, -.385, .243, -.214, -.377,
                .208, -.183, -.394, .181, -.195, -.410);
        // Split bridge and pointed cheekbone instead of a flat muzzle or a printed nose.
        mesh.panel(side, EDGE, PALE, 0, -.376, -.424, .047, -.346, -.441, .059, -.315, -.442,
                .115, -.270, -.420, .077, -.219, -.441, 0, -.223, -.474);
        mesh.panel(side, BONE, PALE, 0, -.369, -.439, .034, -.359, -.445, .028, -.312, -.457,
                .081, -.267, -.446, .056, -.229, -.459, 0, -.229, -.475);
        mesh.panel(side, CAVITY, DARK, .027, -.267, -.470, .064, -.265, -.464,
                .072, -.245, -.466, .048, -.229, -.470, .023, -.231, -.476);
    }

    private static void jaw(Mesh mesh, int side) {
        // Recess the dark mouth between continuous upper and lower bone plates.
        mesh.panel(side, CAVITY, DARK, 0, -.225, -.432, .108, -.225, -.422, .203, -.201, -.388,
                .231, -.164, -.364, .186, -.098, -.385, .128, -.071, -.401, 0, -.065, -.426);
        mesh.panel(side, BONE, PALE, 0, -.239, -.473, .075, -.237, -.466, .145, -.239, -.441,
                .224, -.222, -.401, .243, -.194, -.368, .179, -.197, -.411, .087, -.197, -.455, 0, -.200, -.475);
        mesh.panel(side, EDGE, PALE, 0, -.098, -.452, .101, -.107, -.444, .163, -.126, -.419,
                .221, -.177, -.371, .244, -.168, -.349, .223, -.100, -.367, .147, -.033, -.397,
                .083, -.014, -.439, 0, .009, -.450);
        mesh.panel(side, BONE, PALE, 0, -.101, -.465, .092, -.104, -.454, .168, -.128, -.430,
                .215, -.163, -.389, .216, -.141, -.376, .167, -.088, -.422, .114, -.063, -.445, 0, -.041, -.460);
        mesh.panel(side, BONE, PALE, 0, -.077, -.460, .100, -.075, -.448, .078, -.018, -.448,
                .043, .015, -.447, 0, .024, -.455);
        for (int index = 0; index < 6; index++) {
            double x = .013 + index * .033;
            double z = -.477 + x * x * 1.80;
            double upperY = -.206 + .022 * (x / .18) * (x / .18);
            double lowerY = -.105 - .033 * (x / .18) * (x / .18);
            double toothLength = index == 3 ? .051 : .033 + .004 * ((index + 1) % 3);
            tooth(mesh, side, x, upperY, z, toothLength, true);
            tooth(mesh, side, x + .006, lowerY, z + .016, .024 + .003 * (index % 2), false);
        }
    }

    private static void tooth(Mesh mesh, int side, double x, double y, double z, double size, boolean upper) {
        double direction = upper ? 1 : -1;
        Vec3 a = point(side, x - .013, y, z);
        Vec3 b = point(side, x + .014, y - .003 * direction, z + .004);
        Vec3 c = point(side, x + (upper ? .004 : -.006), y + size * direction, z - .003);
        Vec3 root = point(side, x + .007, y, z + .018);
        mesh.triangle(TOOTH, PALE, FRONT, 0, a, b, c);
        mesh.triangle(EDGE, PALE, new Vec3(side, 0, 0), 0, b, root, c);
        mesh.triangle(EDGE, PALE, new Vec3(-side, 0, 0), 0, root, a, c);
    }

    private static void horn(Mesh mesh, int side, boolean fractured) {
        Vec3[] path = fractured ? new Vec3[]{
                point(side, .248, -.413, -.237), point(side, .350, -.495, -.231), point(side, .418, -.562, -.225)
        } : new Vec3[]{
                point(side, .248, -.413, -.237), point(side, .360, -.510, -.231),
                point(side, .541, -.648, -.181), point(side, .604, -.621, -.252),
                point(side, .562, -.528, -.423), point(side, .476, -.572, -.681),
                point(side, .442, -.621, -.867), point(side, .426, -.677, -1.026)
        };
        double[] widths = fractured ? new double[]{.095, .079, .056}
                : new double[]{.101, .088, .076, .072, .060, .046, .027, .002};
        Vec3[][] rings = new Vec3[path.length][6];
        for (int ring = 0; ring < path.length; ring++) {
            Vec3 tangent = tangent(path, ring);
            Vec3 axis = tangent.cross(new Vec3(0, 1, 0)).normalize();
            Vec3 up = axis.cross(tangent).normalize();
            for (int face = 0; face < 6; face++) {
                double angle = (face + .5) * Math.TAU / 6;
                Vec3 at = path[ring].add(axis.scale(widths[ring] * Math.cos(angle)))
                        .add(up.scale(widths[ring] * .69 * Math.sin(angle)));
                if (fractured && ring == path.length - 1) at = at.add(tangent.scale(.02 * (face % 3 - 1)));
                rings[ring][face] = at;
            }
        }
        for (int ring = 0; ring < rings.length - 1; ring++) {
            for (int face = 0; face < 6; face++) {
                int next = (face + 1) % 6;
                Vec3 a = rings[ring][face], b = rings[ring][next];
                Vec3 normal = a.add(b).scale(.5).subtract(path[ring]);
                int color = face == 1 || face == 4 ? EDGE : face == 3 ? 0xffc8bcbc : BONE;
                mesh.face(color, PALE, normal, a, b, rings[ring + 1][next], rings[ring + 1][face]);
            }
        }
        if (fractured) for (int face = 0; face < 6; face++) {
            Vec3 a = rings[2][face], b = rings[2][(face + 1) % 6];
            mesh.triangle(face % 2 == 0 ? FRACTURE : INK, DARK, tangent(path, 2), 0, a, b, path[2]);
        }
    }

    private static void mane(PoseStack.Pose pose, VertexConsumer out, int light, float time) {
        // Two tiers of swept locks. Each lock has a continuous atlas wrap and weighs more toward the root.
        for (int i = 0; i < 17; i++) {
            boolean longLock = i < 11;
            int part = longLock ? i : i - 11;
            double spread = (part / (longLock ? 10.0 : 5.0) - .5) * 2;
            double distance = Math.abs(spread);
            double sway = Math.sin(time * .17 + i * .72);
            double wake = Math.sin(time * .10 - i * .91);
            Vec3 a = new Vec3(spread * .265, -.553 + distance * .10, .19 + (1 - distance) * .118);
            Vec3 b = new Vec3(spread * (longLock ? .322 : .350), -.37 + distance * .09, .32 + .06 * (1 - distance));
            Vec3 c = new Vec3(spread * (longLock ? .49 : .63) + sway * .037,
                    longLock ? .05 + distance * .18 : -.02 + distance * .10,
                    (longLock ? .511 : .61) + wake * .045);
            Vec3 d = new Vec3(spread * (longLock ? .56 : .78) + sway * .096,
                    (longLock ? .61 + (i % 3) * .076 - distance * .084 : .24 + (i % 3) * .043) + wake * .048,
                    (longLock ? .63 : .73) + sway * .080);
            streamLock(pose, out, light, a, b, c, d, COPPER[(i * 3) % COPPER.length], longLock);
        }
    }

    private static void streamLock(PoseStack.Pose pose, VertexConsumer out, int light, Vec3 a, Vec3 b, Vec3 c,
                                   Vec3 d, int color, boolean longLock) {
        int rows = 8, sides = 6;
        Vec3[][] rings = new Vec3[rows + 1][sides];
        Vec3[] centers = new Vec3[rows + 1];
        for (int row = 0; row <= rows; row++) {
            double t = row / (double) rows;
            centers[row] = bezier(a, b, c, d, t);
            Vec3 axis = bezier(a, b, c, d, Math.min(1, t + .02))
                    .subtract(bezier(a, b, c, d, Math.max(0, t - .02))).normalize();
            Vec3 side = axis.cross(new Vec3(0, 0, 1)).normalize();
            Vec3 up = side.cross(axis).normalize();
            double width = (longLock ? .103 : .078) * (.79 + .45 * Math.sin(t * Math.PI)) * (1 - Math.pow(t, 2.55)) + .002;
            for (int facet = 0; facet < sides; facet++) {
                double angle = (facet + .5) * Math.TAU / sides;
                rings[row][facet] = centers[row].add(side.scale(Math.cos(angle) * width))
                        .add(up.scale(Math.sin(angle) * width * .50));
            }
        }
        for (int row = 0; row < rows; row++) for (int facet = 0; facet < sides; facet++) {
            int next = (facet + 1) % sides;
            Vec3 p = rings[row][facet], q = rings[row][next], r = rings[row + 1][next], s = rings[row + 1][facet];
            Vec3 normal = p.add(q).scale(.5).subtract(centers[row]);
            float u = facet / (float) sides, u1 = (facet + 1) / (float) sides;
            float v = row / (float) rows, v1 = (row + 1) / (float) rows;
            emitFace(pose, out, color, HAIR, light, normal, p, q, r, s, u, v, u1, v1);
        }
    }

    private static Vec3 bezier(Vec3 a, Vec3 b, Vec3 c, Vec3 d, double t) {
        double s = 1 - t;
        return a.scale(s * s * s).add(b.scale(3 * s * s * t)).add(c.scale(3 * s * t * t)).add(d.scale(t * t * t));
    }

    private static Vec3 tangent(Vec3[] path, int at) {
        return path[Math.min(path.length - 1, at + 1)].subtract(path[Math.max(0, at - 1)]).normalize();
    }

    private static Vec3 point(int side, double x, double y, double z) {
        return new Vec3(x * side, y, z);
    }

    private static void emitFace(PoseStack.Pose pose, VertexConsumer out, int color, int material, int light,
                                 Vec3 direction, Vec3 a, Vec3 b, Vec3 c, Vec3 d,
                                 float u, float v, float u1, float v1) {
        Vec3 normal = b.subtract(a).cross(c.subtract(a)).normalize();
        boolean reverse = normal.dot(direction) < 0;
        if (reverse) normal = normal.scale(-1);
        vertex(pose, out, color, material, light, a, normal, u, v);
        if (reverse) {
            vertex(pose, out, color, material, light, d, normal, u, v1);
            vertex(pose, out, color, material, light, c, normal, u1, v1);
            vertex(pose, out, color, material, light, b, normal, u1, v);
        } else {
            vertex(pose, out, color, material, light, b, normal, u1, v);
            vertex(pose, out, color, material, light, c, normal, u1, v1);
            vertex(pose, out, color, material, light, d, normal, u, v1);
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, int color, int material, int light,
                               Vec3 position, Vec3 normal, float u, float v) {
        out.addVertex(pose, (float) position.x, (float) position.y, (float) position.z).setColor(color)
                .setUv((material * 32 + 1 + u * 30) / 128, (1 + v * 30) / 32)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(light)
                .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
    }

    private record Face(int color, int material, int fullLight, Vec3 direction, Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
        void draw(PoseStack.Pose pose, VertexConsumer out, int light) {
            emitFace(pose, out, color, material, fullLight == 0 ? light : fullLight, direction, a, b, c, d, 0, 0, 1, 1);
        }
    }

    private static final class Mesh {
        final List<Face> faces = new ArrayList<>();

        void panel(int side, int color, int material, double... coordinates) {
            var vertices = new ArrayList<Vec3>(coordinates.length / 3);
            for (int i = 0; i < coordinates.length; i += 3)
                vertices.add(point(side, coordinates[i], coordinates[i + 1], coordinates[i + 2]));
            double orientation = 0;
            for (int i = 0; i < vertices.size(); i++) {
                Vec3 a = vertices.get(i), b = vertices.get((i + 1) % vertices.size());
                orientation += a.x * b.y - b.x * a.y;
            }
            while (vertices.size() > 3) {
                boolean clipped = false;
                for (int i = 0; i < vertices.size(); i++) {
                    Vec3 a = vertices.get((i + vertices.size() - 1) % vertices.size());
                    Vec3 b = vertices.get(i), c = vertices.get((i + 1) % vertices.size());
                    if (turn(a, b, c) * orientation <= 0 || overlaps(vertices, a, b, c, orientation)) continue;
                    triangle(color, material, FRONT, 0, a, b, c);
                    vertices.remove(i);
                    clipped = true;
                    break;
                }
                if (!clipped) break;
            }
            if (vertices.size() == 3) triangle(color, material, FRONT, 0, vertices.get(0), vertices.get(1), vertices.get(2));
        }

        private static boolean overlaps(List<Vec3> vertices, Vec3 a, Vec3 b, Vec3 c, double orientation) {
            for (Vec3 p : vertices)
                if (p != a && p != b && p != c && turn(a, b, p) * orientation >= 0
                        && turn(b, c, p) * orientation >= 0 && turn(c, a, p) * orientation >= 0) return true;
            return false;
        }

        private static double turn(Vec3 a, Vec3 b, Vec3 c) {
            return (b.x - a.x) * (c.y - a.y) - (b.y - a.y) * (c.x - a.x);
        }

        void face(int color, int material, Vec3 outward, Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
            faces.add(new Face(color, material, 0, outward, a, b, c, d));
        }

        void triangle(int color, int material, Vec3 outward, int emission, Vec3 a, Vec3 b, Vec3 c) {
            faces.add(new Face(color, material, emission, outward, a, b, c, c));
        }
    }
}
