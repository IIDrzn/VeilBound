package dev.maxmod.client.veilfx;
import java.util.*;
import static dev.maxmod.client.veilfx.VeilFxGraph.*;
import static dev.maxmod.client.veilfx.VeilFxMoveProfiles.*;

/** Native second-impact primitives: graph tracks drive the existing production geometry. */
public final class VeilFxNativeImpactLayers {
    private VeilFxNativeImpactLayers(){}
    public static final int MAX_LAYERS=16;
    public static boolean supports(Phase p){return p==Phase.FIST_DELAYED||p==Phase.FIST_CRIMSON;}
    private static final List<Node> DEFAULTS=List.of(
        node("core_flash",Renderer.NATIVE_IMPACT_CORE),node("energy_streaks",Renderer.NATIVE_IMPACT_STREAKS),
        node("broken_ring",Renderer.NATIVE_IMPACT_RING),node("shockwave",Renderer.NATIVE_IMPACT_SHOCKWAVE));
    public static List<Node> defaults(){return DEFAULTS;}
    private static Node node(String id,Renderer renderer){
        if(!renderer.nativeImpact())throw new IllegalArgumentException("Not a native impact primitive");
        var one=Curve.constant(1);return new Node(id,null,renderer,Attachment.WORLD,Orientation.FIXED,null,one,one,one,one,one,1,0,0);
    }
    public static VeilFxGraph migrate(VeilFxGraph graph){
        if(graph.nodes().stream().anyMatch(n->n.renderer().nativeImpact()))return graph;
        var nodes=new ArrayList<>(graph.nodes());var used=new HashSet<String>();nodes.forEach(n->used.add(n.id()));
        for(Node n:defaults()){
            String id=n.id();int i=1;while(!used.add(id))id=n.id()+"_native"+i++;
            nodes.add(node(id,n.renderer()));
        }
        return new VeilFxGraph(graph.id(),graph.schemaVersion(),graph.durationTicks(),graph.looping(),nodes);
    }
    public static VeilFxGraph add(VeilFxGraph graph,Renderer renderer){
        if(graph.nodes().stream().filter(n->n.renderer().nativeImpact()).count()>=MAX_LAYERS)throw new IllegalArgumentException("Native impact layer budget exceeded");
        String base=defaults().stream().filter(n->n.renderer()==renderer).findFirst().orElseThrow().id();
        var used=new HashSet<String>();graph.nodes().forEach(n->used.add(n.id()));
        String id=base;int i=1;while(used.contains(id))id=base+"_"+i++;
        var nodes=new ArrayList<>(graph.nodes());nodes.add(node(id,renderer));
        return new VeilFxGraph(graph.id(),graph.schemaVersion(),graph.durationTicks(),graph.looping(),nodes);
    }
    public static boolean unmodified(VeilFxGraph graph){
        var nativeNodes=graph.nodes().stream().filter(n->n.renderer().nativeImpact()).toList();
        var defaults=defaults();
        if(nativeNodes.size()!=defaults.size())return false;
        for(int i=0;i<defaults.size();i++){
            Node actual=nativeNodes.get(i);
            Node d=defaults.get(i);if(actual.renderer()!=d.renderer()||!actual.width().equals(d.width())||!actual.height().equals(d.height())||!actual.depth().equals(d.depth())||!actual.opacity().equals(d.opacity())||!actual.emissiveMultiplier().equals(d.emissiveMultiplier())||!actual.spatial().equals(d.spatial())||!actual.window().equals(d.window()))return false;
        }
        return true;
    }
    public static Impact isolate(Impact style,Renderer renderer){
        return new Impact(renderer==Renderer.NATIVE_IMPACT_CORE?style.core():0,
            renderer==Renderer.NATIVE_IMPACT_STREAKS?style.rays():0,
            renderer==Renderer.NATIVE_IMPACT_RING?style.ring():0,style.reach(),style.thickness(),style.count(),style.expansion(),style.color(),
            renderer==Renderer.NATIVE_IMPACT_SHOCKWAVE?style.shockwave():0);
    }
}
