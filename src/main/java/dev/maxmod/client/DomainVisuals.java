package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.phys.Vec3;

final class DomainVisuals {
    private record Grid(Vec3[][] points, int rows, int columns) {}
    private static final Grid NEAR = grid(64, 96);
    private static final Grid MID = grid(32, 48);
    private static final Grid FAR = grid(16, 24);

    private DomainVisuals() {}

    private static Grid grid(int rows, int columns) {
        Vec3[][] points = new Vec3[rows + 1][columns + 1];
        for (int row = 0; row <= rows; row++) {
            double angle = Math.PI * row / rows;
            double y = Math.cos(angle), horizontal = Math.sin(angle);
            for (int column = 0; column <= columns; column++) {
                double yaw = Math.TAU * column / columns;
                points[row][column] = new Vec3(horizontal * Math.cos(yaw), y, horizontal * Math.sin(yaw));
            }
        }
        return new Grid(points, rows, columns);
    }

    static void shell(PoseStack.Pose pose, VertexConsumer out, Vec3 center, double radius,
                      boolean shrine, float opacity, float time, boolean layered) {
        double distance = center.length();
        if (opacity <= 0) return;
        boolean inside = distance < radius + .03;
        Grid grid = Math.abs(distance - radius) < 13 ? NEAR : distance < 55 ? MID : FAR;
        int color = layered ? (shrine ? 0xff3a47 : 0x566dff) : (shrine ? 0x240917 : 0x101731);
        int tint = Math.clamp((int) (opacity * 255), 0, 255) << 24 | color;
        for (int row = 0; row < grid.rows; row++) for (int column = 0; column < grid.columns; column++) {
            if (!layered && !inside) {
                Vec3 normal = grid.points[row][column];
                if (normal.dot(center) + radius > radius * .16) continue;
            }
            vertex(pose, out, grid, row, column, center, radius, inside, tint, time);
            vertex(pose, out, grid, inside ? row + 1 : row, inside ? column : column + 1, center, radius, inside, tint, time);
            vertex(pose, out, grid, row + 1, column + 1, center, radius, inside, tint, time);
            vertex(pose, out, grid, inside ? row : row + 1, inside ? column + 1 : column, center, radius, inside, tint, time);
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer out, Grid grid, int row, int column,
                               Vec3 center, double radius, boolean inside, int tint, float time) {
        Vec3 normal = grid.points[row][column];
        double pulse = .017 * Math.sin(normal.y * 9 + time * .14) * Math.cos(normal.z * 7);
        Vec3 at = center.add(normal.scale(radius + (inside ? .04 : .02) + pulse));
        float v = (row / (float) grid.rows) * .999f + (inside ? 2 : 0);
        double side = inside ? -1 : 1;
        at=VeilFxNativeDraw.rawPoint(at);tint=VeilFxNativeDraw.rawColor(tint);
        VeilFxNativeDraw.rawPick(pose,at,tint);
        out.addVertex(pose, (float) at.x, (float) at.y, (float) at.z).setColor(tint)
                .setUv(column / (float) grid.columns, v).setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xf000f0)
                .setNormal(pose, (float) (normal.x * side), (float) (normal.y * side), (float) (normal.z * side));
    }

    static void shrineFloor(PoseStack.Pose pose, VertexConsumer out, Vec3 center, double radius,
                            float opacity, boolean layered, boolean incomplete) {
        double height = dev.maxmod.ClosedDomains.FLOOR_OFFSET;
        if (center.lengthSqr() >= radius * radius) return;
        double reach = Math.sqrt(Math.max(0, radius * radius - height * height));
        Vec3 base = center.add(0, -height + .036, 0);
        int tint = Math.round(opacity * (layered ? 155 : 135)) << 24 | (incomplete ? (layered ? 0xff2838 : 0x4b0711) : (layered ? 0xffffff : 0x174858));
        for (int i = 0; i < 64; i++) {
            double a = i * Math.TAU / 64, b = (i + 1) * Math.TAU / 64;
            floorVertex(pose, out, base, 0, 0, reach, tint);
            floorVertex(pose, out, base, Math.cos(b), Math.sin(b), reach, tint);
            floorVertex(pose, out, base, Math.cos(a), Math.sin(a), reach, tint);
            floorVertex(pose, out, base, 0, 0, reach, tint);
        }
    }

    private static void floorVertex(PoseStack.Pose pose, VertexConsumer out, Vec3 base,
                                    double x, double z, double radius, int tint) {
        Vec3 at=VeilFxNativeDraw.rawPoint(base.add(x*radius,0,z*radius));tint=VeilFxNativeDraw.rawColor(tint);
        VeilFxNativeDraw.rawPick(pose,at,tint);
        out.addVertex(pose, (float) at.x, (float) at.y, (float) at.z)
                .setColor(tint).setUv((float) (x * .5 + .5), (float) (z * .5 + 4.5))
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(0xf000f0).setNormal(pose, 0, 1, 0);
    }
}
