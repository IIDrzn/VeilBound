package dev.maxmod;

import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

/** Four ordered stake centers projected onto the horizontal plane. */
public final class CurtainShape {
    private static final double EPSILON = 1e-8;
    private final List<BlockPos> corners;
    private final List<Vec3> vertices;
    private final double minX, minZ, maxX, maxZ;

    public CurtainShape(List<BlockPos> corners) {
        if (corners.size() != 4) throw new IllegalArgumentException("Four corners required");
        this.corners = corners.stream().map(BlockPos::immutable).toList();
        vertices = this.corners.stream().map(Vec3::atBottomCenterOf).toList();
        minX = vertices.stream().mapToDouble(Vec3::x).min().orElseThrow();
        minZ = vertices.stream().mapToDouble(Vec3::z).min().orElseThrow();
        maxX = vertices.stream().mapToDouble(Vec3::x).max().orElseThrow();
        maxZ = vertices.stream().mapToDouble(Vec3::z).max().orElseThrow();
    }

    public List<BlockPos> corners() { return corners; }
    public List<Vec3> vertices() { return vertices; }

    public static int ceiling(net.minecraft.world.level.LevelHeightAccessor level) { return level.getMaxY() + 1; }

    /** Two triangles using the interior diagonal, also for a concave footprint. */
    public List<Vec3> roofTriangles() {
        int start = contains(vertices.get(0).lerp(vertices.get(2), .5)) ? 0 : 1;
        Vec3 a = vertices.get(start), b = next(start), c = next(start + 1), d = next(start + 2);
        return List.of(a, b, c, a, c, d);
    }

    boolean contains(Vec3 point, double top) { return point.y < top && contains(point); }

    public boolean near(Vec3 point, double margin) {
        return point.x >= minX - margin && point.x <= maxX + margin && point.z >= minZ - margin && point.z <= maxZ + margin;
    }

    boolean valid(double minimumSide, double maximumSide) {
        for (int i = 0; i < vertices.size(); i++) {
            Vec3 a = vertices.get(i), b = next(i), c = next(i + 1);
            double length = b.subtract(a).horizontalDistance();
            if (length < minimumSide || length > maximumSide || Math.abs(cross(a, b, c)) < EPSILON) return false;
        }
        return !touches(vertices.get(0), vertices.get(1), vertices.get(2), vertices.get(3))
                && !touches(vertices.get(1), vertices.get(2), vertices.get(3), vertices.get(0));
    }

    public boolean contains(Vec3 point) {
        if (!near(point, 0)) return false;
        boolean inside = false;
        for (int i = 0; i < vertices.size(); i++) {
            Vec3 a = vertices.get(i), b = next(i);
            if (onEdge(a, b, point)) return true;
            if ((a.z > point.z) != (b.z > point.z)
                    && point.x < a.x + (point.z - a.z) * (b.x - a.x) / (b.z - a.z)) inside = !inside;
        }
        return inside;
    }

    boolean overlaps(CurtainShape other) {
        if (minX > other.maxX || maxX < other.minX || minZ > other.maxZ || maxZ < other.minZ) return false;
        if (contains(other.vertices.getFirst()) || other.contains(vertices.getFirst())) return true;
        for (int i = 0; i < vertices.size(); i++)
            for (int j = 0; j < other.vertices.size(); j++)
                if (touches(vertices.get(i), next(i), other.vertices.get(j), other.next(j))) return true;
        return false;
    }

    /** Bit 0 denotes entry, bit 1 exit. Sampling between crossings also handles a concave notch. */
    int crossings(Vec3 from, Vec3 to) {
        return crossings(from, to, Double.POSITIVE_INFINITY);
    }

    int crossings(Vec3 from, Vec3 to, double top) { return trace(from, to, top).flags(); }

    double firstCrossing(Vec3 from, Vec3 to) {
        return firstCrossing(from, to, Double.POSITIVE_INFINITY);
    }

    double firstCrossing(Vec3 from, Vec3 to, double top) { return trace(from, to, top).first(); }

    private record Crossing(int flags, double first) {}
    private static final Crossing NONE = new Crossing(0, Double.POSITIVE_INFINITY);

    private Crossing trace(Vec3 from, Vec3 to, double top) {
        if (Math.min(from.y, to.y) >= top || Math.max(from.x, to.x) < minX || Math.min(from.x, to.x) > maxX
                || Math.max(from.z, to.z) < minZ || Math.min(from.z, to.z) > maxZ) return NONE;
        double[] cuts = new double[7];
        cuts[0] = 0;
        cuts[1] = 1;
        int count = 2;
        Vec3 delta = to.subtract(from);
        if ((from.y < top) != (to.y < top)) {
            double cap = (top - from.y) / delta.y;
            if (cap > EPSILON && cap < 1 - EPSILON) cuts[count++] = cap;
        }
        for (int i = 0; i < vertices.size(); i++) {
            Vec3 start = vertices.get(i), edge = next(i).subtract(start);
            double divisor = determinant(delta, edge);
            if (Math.abs(divisor) < EPSILON) continue;
            Vec3 offset = start.subtract(from);
            double location = determinant(offset, edge) / divisor;
            double along = determinant(offset, delta) / divisor;
            if (location > EPSILON && location < 1 - EPSILON && along >= -EPSILON && along <= 1 + EPSILON)
                cuts[count++] = location;
        }
        Arrays.sort(cuts, 0, count);
        boolean inside = contains(from, top);
        int crossed = 0;
        double first = Double.POSITIVE_INFINITY;
        for (int i = 1; i < count; i++) {
            if (cuts[i] - cuts[i - 1] < EPSILON) continue;
            boolean during = contains(from.lerp(to, (cuts[i] + cuts[i - 1]) * .5), top);
            if (during != inside) {
                crossed |= during ? 1 : 2;
                first = Math.min(first, cuts[i - 1]);
            }
            inside = during;
        }
        boolean endsInside = contains(to, top);
        if (endsInside != inside) {
            crossed |= endsInside ? 1 : 2;
            first = Math.min(first, 1);
        }
        return crossed == 0 ? NONE : new Crossing(crossed, first);
    }

    private Vec3 next(int i) { return vertices.get((i + 1) % vertices.size()); }

    private static boolean touches(Vec3 a, Vec3 b, Vec3 c, Vec3 d) {
        if (onEdge(a, b, c) || onEdge(a, b, d) || onEdge(c, d, a) || onEdge(c, d, b)) return true;
        return cross(a, b, c) * cross(a, b, d) < -EPSILON && cross(c, d, a) * cross(c, d, b) < -EPSILON;
    }

    private static boolean onEdge(Vec3 a, Vec3 b, Vec3 p) {
        return Math.abs(cross(a, b, p)) < EPSILON
                && p.x >= Math.min(a.x, b.x) - EPSILON && p.x <= Math.max(a.x, b.x) + EPSILON
                && p.z >= Math.min(a.z, b.z) - EPSILON && p.z <= Math.max(a.z, b.z) + EPSILON;
    }

    private static double cross(Vec3 a, Vec3 b, Vec3 p) { return determinant(b.subtract(a), p.subtract(a)); }

    private static double determinant(Vec3 a, Vec3 b) { return a.x * b.z - a.z * b.x; }
}
