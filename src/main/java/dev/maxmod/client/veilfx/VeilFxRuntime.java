package dev.maxmod.client.veilfx;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** Client-thread-owned simulation state. Render snapshots contain immutable data only.
 * No automatic Minecraft registration yet; adapters must call these methods explicitly.
 */
public final class VeilFxRuntime {
    public static final int MAX_GRAPHS = 4096;
    public static final int MAX_INSTANCES = 256;
    public static final int MAX_TOTAL_PARTICLES = 8192;
    public static final int MAX_RETIRED = 4096;
    public static final int RETIRED_TICKS = 1200;
    public static final int INTERPOLATION_TICKS = 2;
    public static final int MAX_HISTORY = 64;
    private static final double MAX_TRAIL_STEP = 16;

    public record Position(double x, double y, double z) {
        public Position {
            VeilFxGraph.finite(x, "x");
            VeilFxGraph.finite(y, "y");
            VeilFxGraph.finite(z, "z");
            if (Math.abs(x) > 32000000 || Math.abs(y) > 32000000 || Math.abs(z) > 32000000)
                throw new IllegalArgumentException("Position outside visual bounds");
        }
        Position lerp(Position other, double t) {
            return new Position(x + (other.x - x) * t, y + (other.y - y) * t, z + (other.z - z) * t);
        }
    }

    public record Start(UUID instanceId, String graphId, String worldId,
                        UUID owner, UUID target, Position position, long seed, long startTick) {
        public Start {
            Objects.requireNonNull(instanceId);
            VeilFxGraph.resourceId(graphId);
            VeilFxGraph.resourceId(worldId);
            Objects.requireNonNull(position);
            if (startTick < 0) throw new IllegalArgumentException("Negative start tick");
        }
    }

    public record Update(UUID instanceId, String worldId, Position position, long tick) {
        public Update {
            Objects.requireNonNull(instanceId);
            VeilFxGraph.resourceId(worldId);
            Objects.requireNonNull(position);
            if (tick < 0) throw new IllegalArgumentException("Negative update tick");
        }
    }

    public record Stop(UUID instanceId, String worldId) {
        public Stop {
            Objects.requireNonNull(instanceId);
            VeilFxGraph.resourceId(worldId);
        }
    }

    public record Sample(long tick,Position position) {}
    public record Frame(Start start, VeilFxGraph graph, Position position, double ageTicks,
                        double normalizedAge,List<Sample> history) {
        public Frame { history=List.copyOf(history); }
        public Frame(Start start,VeilFxGraph graph,Position position,double ageTicks,double normalizedAge){
            this(start,graph,position,ageTicks,normalizedAge,List.of());
        }
    }

    private record Instance(Start start, VeilFxGraph graph, Position from, Position position,
                            long lastTick, int particleBudget) {
        Position at(long tick, double partial) {
            double fraction = Math.clamp(((double) (tick - lastTick) + partial) / INTERPOLATION_TICKS, 0, 1);
            return from.lerp(position, fraction);
        }
    }
    private Map<String, VeilFxGraph> graphs = Map.of();
    private final Map<UUID, Instance> instances = new LinkedHashMap<>();
    private final Map<UUID, Long> retired = new LinkedHashMap<>();
    private final Map<UUID,java.util.ArrayDeque<Sample>> histories=new LinkedHashMap<>();
    private long clock;
    private String world;
    private int reservedParticles;

    /** All-or-nothing publication. Active instances retain the graph they started with. */
    public void publish(Collection<VeilFxGraph> candidates) {
        Objects.requireNonNull(candidates);
        if (candidates.size() > MAX_GRAPHS) throw new IllegalArgumentException("Too many effects");
        Map<String, VeilFxGraph> validated = new LinkedHashMap<>();
        for (VeilFxGraph graph : candidates) {
            Objects.requireNonNull(graph);
            if (validated.putIfAbsent(graph.id(), graph) != null)
                throw new IllegalArgumentException("Duplicate graph: " + graph.id());
        }
        graphs = Map.copyOf(validated);
    }

    public Map<String, VeilFxGraph> graphs() { return graphs; }

    /** Pass null on disconnect; call on level identity change even if dimension ID is unchanged. */
    public void resetWorld(String worldId) {
        if (worldId != null) VeilFxGraph.resourceId(worldId);
        instances.clear();
        retired.clear();
        histories.clear();
        clock = 0;
        reservedParticles = 0;
        world = worldId;
    }

    public boolean start(Start event, long nowTick) {
        Objects.requireNonNull(event);
        if (!Objects.equals(world, event.worldId()) || nowTick < 0 || event.startTick() > nowTick
                || instances.containsKey(event.instanceId()) || retired.containsKey(event.instanceId()) || instances.size() >= MAX_INSTANCES) return false;
        VeilFxGraph graph = graphs.get(event.graphId());
        if (graph == null || (!graph.looping() && nowTick - event.startTick() >= graph.durationTicks())) return false;
        int budget = graph.nodes().stream().mapToInt(VeilFxGraph.Node::maxParticles).sum();
        if (reservedParticles + budget > MAX_TOTAL_PARTICLES) return false;
        instances.put(event.instanceId(), new Instance(event, graph, event.position(), event.position(), event.startTick(), budget));
        if(graph.nodes().stream().anyMatch(n->n.renderer()==VeilFxGraph.Renderer.TRAIL||(n.emitter()!=null&&n.emitter().simulation()==VeilFxGraph.Simulation.WORLD))){
            var history=new java.util.ArrayDeque<Sample>();
            history.add(new Sample(nowTick,event.position()));histories.put(event.instanceId(),history);
        }
        reservedParticles += budget;
        return true;
    }

    public boolean update(Update event) {
        Objects.requireNonNull(event);
        if (!Objects.equals(world, event.worldId())) return false;
        Instance old = instances.get(event.instanceId());
        if (old == null || event.tick() <= old.lastTick()) return false;
        var history=histories.get(event.instanceId());
        var a=old.at(event.tick(),0);var b=event.position();
        double dx=a.x()-b.x(),dy=a.y()-b.y(),dz=a.z()-b.z();
        boolean discontinuity=dx*dx+dy*dy+dz*dz>MAX_TRAIL_STEP*MAX_TRAIL_STEP;
        if(discontinuity&&history!=null)history.clear();
        instances.put(event.instanceId(), new Instance(old.start(), old.graph(), discontinuity?b:a, event.position(),
                event.tick(), old.particleBudget()));
        return true;
    }

    public boolean stop(Stop event) {
        Objects.requireNonNull(event);
        if (!Objects.equals(world, event.worldId())) return false;
        boolean removed = remove(event.instanceId());
        retire(event.instanceId());
        return removed;
    }

    private boolean remove(UUID id) {
        Instance old = instances.remove(id);
        if (old == null) return false;
        histories.remove(id);
        reservedParticles -= old.particleBudget();
        return true;
    }

    private void retire(UUID id) {
        retired.put(id, clock);
        while (retired.size() > MAX_RETIRED) retired.remove(retired.keySet().iterator().next());
    }

    public void tick(long nowTick) {
        if (nowTick < 0) throw new IllegalArgumentException("Negative clock");
        clock = Math.max(clock, nowTick);
        retired.entrySet().removeIf(e -> clock - e.getValue() >= RETIRED_TICKS);
        var it = instances.values().iterator();
        while (it.hasNext()) {
            Instance value = it.next();
            if (!value.graph().looping() && nowTick - value.start().startTick() >= value.graph().durationTicks()) {
                reservedParticles -= value.particleBudget();
                retire(value.start().instanceId());
                histories.remove(value.start().instanceId());
                it.remove();
            }else{
                var history=histories.get(value.start().instanceId());
                if(history!=null&&(history.isEmpty()||history.getLast().tick()<nowTick)){
                    var at=value.at(nowTick,0);
                    if(!history.isEmpty()){
                        var prev=history.getLast().position();double x=at.x()-prev.x(),y=at.y()-prev.y(),z=at.z()-prev.z();
                        if(x*x+y*y+z*z>MAX_TRAIL_STEP*MAX_TRAIL_STEP)history.clear();
                    }
                    history.addLast(new Sample(nowTick,at));
                    while(history.size()>MAX_HISTORY||(!history.isEmpty()&&nowTick-history.getFirst().tick()>=MAX_HISTORY))history.removeFirst();
                }
            }
        }
    }

    public List<Frame> snapshot(long nowTick, double partialTick) {
        if (nowTick < 0 || !Double.isFinite(partialTick) || partialTick < 0 || partialTick > 1)
            throw new IllegalArgumentException("Invalid frame clock");
        List<Frame> frames = new ArrayList<>(instances.size());
        for (Instance value : instances.values()) {
            double age = Math.max(0, (double) (nowTick - value.start().startTick()) + partialTick);
            if (!value.graph().looping() && age >= value.graph().durationTicks()) continue;
            var history=histories.get(value.start().instanceId());
            frames.add(new Frame(value.start(), value.graph(), value.at(nowTick, partialTick), age, value.graph().normalizedAge(age),
                    history==null?List.of():List.copyOf(history)));
        }
        return List.copyOf(frames);
    }

    public int activeCount() { return instances.size(); }
    public int reservedParticles() { return reservedParticles; }
}
