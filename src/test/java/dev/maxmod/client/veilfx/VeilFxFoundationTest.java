package dev.maxmod.client.veilfx;

import java.util.List;
import java.util.UUID;

import static dev.maxmod.client.veilfx.VeilFxGraph.*;

/** Run main with assertions implemented as explicit checks; no test library needed. */
public final class VeilFxFoundationTest {
    private static final String WORLD = "minecraft:overworld";
    private static final Curve ONE = Curve.constant(1);
    private static final Material MAT = new Material("maxmod:test", Blend.ALPHA, 1, 1, 2, true, false);

    private static Node node(String id, String parent, int particles) {
        return new Node(id, parent, Renderer.SPRITE, Attachment.ENTITY, Orientation.ADAPTIVE,
                MAT, ONE, ONE, ONE, ONE, ONE, 8, 0.5, particles);
    }
    private static VeilFxGraph graph(boolean looping, int particles) {
        return new VeilFxGraph("maxmod:test", 1, 20, looping, List.of(node("core", null, particles)));
    }
    private static void check(boolean success, String label) {
        if (!success) throw new AssertionError(label);
    }
    private static void invalid(Runnable action) {
        try { action.run(); }
        catch (IllegalArgumentException expected) { return; }
        throw new AssertionError("Expected validation failure");
    }
    private static VeilFxRuntime.Start start(UUID id, long tick) {
        return new VeilFxRuntime.Start(id, "maxmod:test", WORLD, null, null,
                new VeilFxRuntime.Position(1, 2, 3), 123L, tick);
    }

    public static void main(String[] args) {
        Curve curve = new Curve(List.of(new Key(0, 0), new Key(1, 2)));
        check(curve.sample(-1) == 0 && curve.sample(.25) == .5 && curve.sample(2) == 2, "linear and clamped");
        invalid(() -> new Curve(List.of(new Key(.5, 1), new Key(.5, 2))));
        invalid(() -> new Key(Double.NaN, 0));
        invalid(() -> new VeilFxGraph("maxmod:test", 2, 20, false, List.of(node("a", null, 1))));
        invalid(() -> new VeilFxGraph("maxmod:test", 1, 20, false, List.of(node("a", "b", 1), node("b", "a", 1))));
        invalid(() -> new VeilFxGraph("maxmod:test", 1, 20, false, List.of(node("a", "missing", 1))));
        invalid(() -> new VeilFxGraph("maxmod:test", 1, 20, false, List.of(node("a", null, 1), node("a", null, 1))));
        invalid(() -> new VeilFxGraph("maxmod:test", 1, 20, false, List.of(node("a", null, 4096), node("b", null, 1))));
        check(billboardWeight(0, .1, .9) == 1 && billboardWeight(1, .1, .9) == 0, "adaptive endpoints");
        check(Math.abs(billboardWeight(.5, .1, .9) - .5) < 1e-9, "adaptive midpoint");
        check(node("a", null, 0).frame(17) == 0, "sprite loop");
        check(graph(true, 0).normalizedAge(25) == .25, "graph loop");

        VeilFxRuntime runtime = new VeilFxRuntime();
        VeilFxGraph first = graph(false, 4096);
        runtime.publish(List.of(first));
        invalid(() -> runtime.publish(List.of(first, first)));
        check(runtime.graphs().get(first.id()) == first, "atomic failed publication");
        UUID a = UUID.randomUUID(), b = UUID.randomUUID(), c = UUID.randomUUID();
        check(!runtime.start(start(a, 10), 10), "no active world");
        runtime.resetWorld(WORLD);
        check(runtime.start(start(a, 10), 10), "start");
        check(!runtime.start(start(a, 10), 10), "duplicate");
        check(runtime.start(start(b, 10), 10), "second start");
        check(!runtime.start(start(c, 10), 10), "global particle budget");
        check(runtime.reservedParticles() == 8192, "reservation accounting");
        check(runtime.snapshot(15, .5).getFirst().ageTicks() == 5.5, "fractional age");
        check(!runtime.update(new VeilFxRuntime.Update(a, WORLD, new VeilFxRuntime.Position(4, 5, 6), 9)), "stale update");
        check(runtime.update(new VeilFxRuntime.Update(a, WORLD, new VeilFxRuntime.Position(4, 5, 6), 11)), "valid update");
        check(runtime.snapshot(15, .5).getFirst().position().x() == 4, "updated position");
        runtime.publish(List.of(graph(true, 0)));
        check(runtime.snapshot(15, 0).getFirst().graph() == first, "active graph retained after reload");
        runtime.tick(30);
        check(runtime.activeCount() == 0 && runtime.reservedParticles() == 0, "expiration releases budget");
        check(runtime.start(start(c, 30), 30), "loop start");
        runtime.tick(100);
        check(runtime.activeCount() == 1, "loop persists");
        check(runtime.stop(new VeilFxRuntime.Stop(c, WORLD)) && runtime.activeCount() == 0, "stop");
        runtime.start(start(a, 100), 100);
        runtime.resetWorld(WORLD);
        check(runtime.activeCount() == 0 && runtime.snapshot(100, 0).isEmpty(), "level reset");
        System.out.println("VeilFX foundation checks passed");
    }
}
