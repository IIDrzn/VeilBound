package dev.maxmod.client.veilfx;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Pure graph evaluation, independent of Minecraft's renderer.
 * Parent nodes multiply size, opacity and emissive multiplier. Node-specific
 * orientation and attachment are retained for the later pose-resolution pass.
 * No draw calls, texture lookup or GPU bloom are performed here.
 */
public final class VeilFxEvaluator {
    private static final double MAX_SIZE = 128;
    private static final double MAX_EMISSIVE_MULTIPLIER = 32;
    private VeilFxEvaluator() {}

    public record Channels(double width, double height, double depth,
                           double opacity, double emissiveMultiplier) {
        private Channels times(Channels local) {
            return new Channels(Math.min(MAX_SIZE,width*local.width),
                    Math.min(MAX_SIZE,height*local.height), Math.min(MAX_SIZE,depth*local.depth),
                    opacity*local.opacity, Math.min(MAX_EMISSIVE_MULTIPLIER,emissiveMultiplier*local.emissiveMultiplier));
        }
    }

    public record Evaluated(VeilFxGraph.Node node, Channels channels, int spriteFrame,VeilFxGraph.Spatial spatial) {
        public Evaluated(VeilFxGraph.Node node,Channels channels,int spriteFrame){this(node,channels,spriteFrame,node.spatial());}
        public boolean drawable() {
            return node.renderer() != VeilFxGraph.Renderer.TRANSFORM&&!node.renderer().nativeImpact()
                    && channels.width > 0 && channels.height > 0 && channels.opacity > 0;
        }
        public double emissiveContribution() {
            return node.material() == null ? 0 : node.material().emissivity()*channels.emissiveMultiplier;
        }
    }

    /** Output order matches the original graph; parent definitions may occur anywhere. */
    public static List<Evaluated> evaluate(VeilFxGraph graph, double ageTicks) {
        Objects.requireNonNull(graph);
        double normalized = graph.normalizedAge(ageTicks);
        Map<String,VeilFxGraph.Node> nodes = new HashMap<>();
        for (var node : graph.nodes()) nodes.put(node.id(),node);
        Map<String,Channels> sampled = new HashMap<>();
        List<Evaluated> result = new ArrayList<>(graph.nodes().size());
        for (var node : graph.nodes()) {
            Channels channels = resolve(node,nodes,sampled,normalized);
            result.add(new Evaluated(node,channels,node.frame(ageTicks),node.spatialAt(node.window().local(normalized))));
        }
        return List.copyOf(result);
    }

    private static Channels resolve(VeilFxGraph.Node node, Map<String,VeilFxGraph.Node> nodes,
                                    Map<String,Channels> sampled,double normalized) {
        Channels found=sampled.get(node.id());
        if(found!=null)return found;
        double localAge=node.window().local(normalized);
        Channels local=new Channels(node.width().sample(localAge),node.height().sample(localAge),
                node.depth().sample(localAge),node.enabled()&&node.window().active(normalized)?node.opacity().sample(localAge):0,node.emissiveMultiplier().sample(localAge));
        Channels resolved=node.parent()==null?local:resolve(nodes.get(node.parent()),nodes,sampled,normalized).times(local);
        sampled.put(node.id(),resolved);
        return resolved;
    }
}
