package dev.maxmod.client.veilfx;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import static dev.maxmod.client.veilfx.VeilFxGraph.*;

/** Pure authoring operations. Invalid candidates never replace the working graph. */
public final class VeilFxGraphEdits {
    private VeilFxGraphEdits(){}
    public enum Channel { WIDTH, HEIGHT, DEPTH, OPACITY, EMISSIVITY, X, Y, Z, YAW, PITCH, ROLL;
        public SpatialAxis spatialAxis(){return ordinal()<5?null:SpatialAxis.values()[ordinal()-5];}
    }
    public static Curve curve(Node n,Channel c){
        return switch(c){
            case WIDTH->n.width();case HEIGHT->n.height();case DEPTH->n.depth();
            case OPACITY->n.opacity();case EMISSIVITY->n.emissiveMultiplier();default->n.spatialCurve(c.spatialAxis());
        };
    }
    public static double max(Channel c){return c.spatialAxis()!=null?c.spatialAxis().bound():switch(c){case OPACITY->1;case EMISSIVITY->32;default->128;};}
    public static double min(Channel c){return c.spatialAxis()==null?0:-max(c);}
    public static boolean explicit(Node n,Channel c){return c.spatialAxis()==null||n.spatialCurves().containsKey(c.spatialAxis());}
    private static Node copy(Node n,String id,String parent,Channel channel,Curve value){
        var spatial=new java.util.EnumMap<SpatialAxis,Curve>(SpatialAxis.class);spatial.putAll(n.spatialCurves());
        if(channel!=null&&channel.spatialAxis()!=null)spatial.put(channel.spatialAxis(),value);
        return new Node(id,parent,n.renderer(),n.attachment(),n.orientation(),n.material(),
                channel==Channel.WIDTH?value:n.width(),channel==Channel.HEIGHT?value:n.height(),
                channel==Channel.DEPTH?value:n.depth(),channel==Channel.OPACITY?value:n.opacity(),
                channel==Channel.EMISSIVITY?value:n.emissiveMultiplier(),n.frameCount(),n.framesPerTick(),
                n.maxParticles(),n.spatial(),n.asset(),n.emitter(),n.window(),n.nativeLook(),n.enabled(),spatial);
    }
    private static VeilFxGraph graph(VeilFxGraph g,List<Node> nodes){
        return new VeilFxGraph(g.id(),g.schemaVersion(),g.durationTicks(),g.looping(),nodes);
    }
    public static VeilFxGraph putKey(VeilFxGraph g,int index,Channel channel,double time,double value){
        Node n=g.nodes().get(index);Curve old=curve(n,channel);
        if(!Double.isFinite(time)||time<0||time>1||!Double.isFinite(value)||value<min(channel)||value>max(channel))
            throw new IllegalArgumentException("Invalid keyframe");
        var keys=new TreeMap<Double,Key>();
        for(Key k:old.keys())keys.put(k.time(),k);
        keys.put(time,new Key(time,value));
        var nodes=new ArrayList<>(g.nodes());nodes.set(index,copy(n,n.id(),n.parent(),channel,new Curve(List.copyOf(keys.values()),old.interpolation())));
        return graph(g,nodes);
    }
    public static VeilFxGraph removeKey(VeilFxGraph g,int index,Channel channel,double time){
        Node n=g.nodes().get(index);Curve old=curve(n,channel);
        var keys=old.keys().stream().filter(k->Math.abs(k.time()-time)>1e-8).toList();
        if(keys.isEmpty())throw new IllegalArgumentException("Keep at least one key");
        var nodes=new ArrayList<>(g.nodes());nodes.set(index,copy(n,n.id(),n.parent(),channel,new Curve(keys,old.interpolation())));
        return graph(g,nodes);
    }
    /** Move a real key, retaining the original value and interpolation; never overwrite another key. */
    public static VeilFxGraph moveKey(VeilFxGraph g,int index,Channel c,double from,double to){
        var old=curve(g.nodes().get(index),c);
        if(from==to)return g;
        Key moved=old.keys().stream().filter(k->Math.abs(k.time()-from)<1e-8).findFirst().orElseThrow(()->new IllegalArgumentException("No key at source time"));
        if(old.keys().stream().anyMatch(k->Math.abs(k.time()-to)<1e-8))throw new IllegalArgumentException("Another key already occupies that time");
        var keys=new ArrayList<>(old.keys());keys.remove(moved);keys.add(new Key(to,moved.value()));keys.sort(java.util.Comparator.comparingDouble(Key::time));
        return replaceCurve(g,index,c,new Curve(keys,old.interpolation()));
    }
    /** Change both coordinates of one key, without replacing any other key. */
    public static VeilFxGraph editKey(VeilFxGraph g,int index,Channel c,double from,double to,double value){
        if(!Double.isFinite(value)||value<min(c)||value>max(c))throw new IllegalArgumentException("Key value out of range");
        var old=curve(g.nodes().get(index),c);
        var key=old.keys().stream().filter(k->Math.abs(k.time()-from)<1e-8).findFirst().orElseThrow(()->new IllegalArgumentException("No key at source time"));
        if(old.keys().stream().anyMatch(k->k!=key&&Math.abs(k.time()-to)<1e-8))throw new IllegalArgumentException("Another key occupies that time");
        var keys=new ArrayList<>(old.keys());keys.remove(key);keys.add(new Key(to,value));keys.sort(java.util.Comparator.comparingDouble(Key::time));
        return replaceCurve(g,index,c,new Curve(keys,old.interpolation()));
    }
    public static VeilFxGraph pasteCurve(VeilFxGraph g,int index,Channel c,Curve source){
        for(Key k:source.keys())if(k.value()<min(c)||k.value()>max(c))throw new IllegalArgumentException("Copied curve is outside this channel's range");
        return replaceCurve(g,index,c,source);
    }
    public static VeilFxGraph editAt(VeilFxGraph g,int index,Channel channel,double time,double value){
        var old=curve(g.nodes().get(index),channel);return old.keys().size()==1?setCurveValue(g,index,channel,value):putKey(g,index,channel,time,value);
    }
    public static VeilFxGraph setCurveValue(VeilFxGraph g,int index,Channel channel,double value){
        var old=curve(g.nodes().get(index),channel);
        var keys=old.keys().stream().map(k->new Key(k.time(),value)).toList();
        return replaceCurve(g,index,channel,new Curve(keys,old.interpolation()));
    }
    public static VeilFxGraph interpolation(VeilFxGraph g,int index,Channel c,Interpolation mode){
        return replaceCurve(g,index,c,new Curve(curve(g.nodes().get(index),c).keys(),mode));
    }
    private static VeilFxGraph replaceCurve(VeilFxGraph g,int index,Channel c,Curve v){
        var nodes=new ArrayList<>(g.nodes());Node n=nodes.get(index);nodes.set(index,copy(n,n.id(),n.parent(),c,v));return graph(g,nodes);
    }
    public static VeilFxGraph rename(VeilFxGraph g,int index,String id){
        Node old=g.nodes().get(index);if(old.id().equals("root"))throw new IllegalArgumentException("Root cannot be renamed");
        if(old.id().equals(id))return g;
        var nodes=new ArrayList<Node>();for(Node n:g.nodes())nodes.add(copy(n,n==old?id:n.id(),old.id().equals(n.parent())?id:n.parent(),null,null));
        return graph(g,nodes);
    }
    public static VeilFxGraph reorder(VeilFxGraph g,int index,int target){
        var nodes=new ArrayList<>(g.nodes());Node n=nodes.remove(index);nodes.add(target,n);return graph(g,nodes);
    }
    /** Group a regular layer/subtree under an identity transform, retaining its original attachment and local pose. */
    public static VeilFxGraph group(VeilFxGraph g,int index){
        Node n=g.nodes().get(index);if(n.id().equals("root")||n.renderer().nativeImpact())throw new IllegalArgumentException("Native layers and the root anchor cannot be grouped");
        var used=g.nodes().stream().map(Node::id).collect(java.util.stream.Collectors.toSet());
        int i=1;while(used.contains("group_"+i))i++;
        String id="group_"+i;var one=Curve.constant(1);var nodes=new ArrayList<>(g.nodes());
        nodes.set(index,copy(n,n.id(),id,null,null));
        nodes.add(index,new Node(id,n.parent(),Renderer.TRANSFORM,n.attachment(),Orientation.FIXED,null,one,one,one,one,one,1,0,0));
        return graph(g,nodes);
    }
    /** Local coordinates are retained; selecting a different parent deliberately changes the world pose. */
    public static VeilFxGraph reparent(VeilFxGraph g,int index,String parent){
        Node n=g.nodes().get(index);if(n.id().equals("root")||n.renderer().nativeImpact())throw new IllegalArgumentException("Root/native layer cannot be reparented");
        if(parent!=null){Node target=g.nodes().stream().filter(a->a.id().equals(parent)).findFirst().orElseThrow(()->new IllegalArgumentException("Unknown group"));
            if(target.renderer()!=Renderer.TRANSFORM||target.id().equals(n.id()))throw new IllegalArgumentException("Select a transform group");
        }
        var nodes=new ArrayList<>(g.nodes());nodes.set(index,copy(n,n.id(),parent,null,null));return graph(g,nodes);
    }
    public static int depth(VeilFxGraph g,Node n){
        int depth=0;String parent=n.parent();while(parent!=null){String id=parent;Node p=g.nodes().stream().filter(a->a.id().equals(id)).findFirst().orElseThrow();depth++;parent=p.parent();}
        return depth;
    }
    /** Transient preview only: keep the chosen subtree, its ancestors and existing child visibility.
     * The source graph and its authored visibility remain immutable. */
    public static VeilFxGraph isolate(VeilFxGraph g,String selected){
        var byId=new java.util.HashMap<String,Node>();for(Node n:g.nodes())byId.put(n.id(),n);
        if(!byId.containsKey(selected)||selected.equals("root"))throw new IllegalArgumentException("Choose a visual layer or group");
        var ancestors=new java.util.HashSet<String>();String parent=selected;
        while(parent!=null){ancestors.add(parent);parent=byId.get(parent).parent();}
        var nodes=new ArrayList<Node>();
        for(Node n:g.nodes()){
            if(ancestors.contains(n.id())){nodes.add(n.withEnabled(true));continue;}
            boolean descendant=false;String at=n.parent();
            while(at!=null){if(at.equals(selected)){descendant=true;break;}at=byId.get(at).parent();}
            nodes.add(descendant?n:n.withEnabled(false));
        }
        return graph(g,nodes);
    }
    /** Capture an ordinary layer/subtree with local coordinates, excluding the external parent. */
    public static VeilFxGraph preset(VeilFxGraph source,String selected){
        if(selected.equals("root"))throw new IllegalArgumentException("Choose a visual layer or group");
        var byId=new java.util.HashMap<String,Node>();for(Node n:source.nodes())byId.put(n.id(),n);
        if(!byId.containsKey(selected))throw new IllegalArgumentException("Unknown layer");
        var nodes=new ArrayList<Node>();
        for(Node n:source.nodes()){
            String at=n.id();while(at!=null&&!at.equals(selected))at=byId.get(at).parent();
            if(at==null)continue;
            if(n.renderer().nativeImpact())throw new IllegalArgumentException("Native geometry is phase-specific; use a move bundle");
            nodes.add(copy(n,n.id(),n.id().equals(selected)?null:n.parent(),null,null));
        }
        var result=new VeilFxGraph("maxmod:veilfx/preset",1,source.durationTicks(),source.looping(),nodes);
        validatePreset(result);return result;
    }
    public static void validatePreset(VeilFxGraph preset){
        if(!preset.id().equals("maxmod:veilfx/preset")||preset.nodes().stream().filter(n->n.parent()==null).count()!=1||
            preset.nodes().stream().anyMatch(n->n.id().equals("root")||n.renderer().nativeImpact())||
            preset.nodes().stream().allMatch(n->n.renderer()==Renderer.TRANSFORM))
            throw new IllegalArgumentException("Preset must contain one ordinary visual subtree");
    }
    /** Append a copy with collision-free IDs and internal parent remapping. Target phase owns the clock. */
    public static VeilFxGraph appendPreset(VeilFxGraph target,VeilFxGraph preset){
        validatePreset(preset);
        var used=new java.util.HashSet<String>();target.nodes().forEach(n->used.add(n.id()));
        var ids=new java.util.HashMap<String,String>();
        for(Node n:preset.nodes()){
            String base=n.id().substring(0,Math.min(52,n.id().length())),id=n.id();int i=1;
            while(!used.add(id))id=base+"_preset"+i++;
            ids.put(n.id(),id);
        }
        var nodes=new ArrayList<>(target.nodes());
        for(Node n:preset.nodes())nodes.add(copy(n,ids.get(n.id()),n.parent()==null?null:ids.get(n.parent()),null,null));
        return graph(target,nodes);
    }
    /** Duplicate one selected layer, not its descendants. New ID is deterministic and unique. */
    public static VeilFxGraph duplicate(VeilFxGraph g,int index){
        Node n=g.nodes().get(index);
        String base=n.id().substring(0,Math.min(52,n.id().length()));
        var used=g.nodes().stream().map(Node::id).collect(java.util.stream.Collectors.toSet());
        String id;
        int suffix=1;do{id=base+"_copy"+suffix++;}while(used.contains(id));
        var nodes=new ArrayList<>(g.nodes());nodes.add(copy(n,id,n.parent(),null,null));return graph(g,nodes);
    }
    /** Refuse deleting a parent rather than silently reparenting or deleting children. */
    public static VeilFxGraph removeNode(VeilFxGraph g,int index){
        Node n=g.nodes().get(index);
        if(g.nodes().stream().anyMatch(child->n.id().equals(child.parent())))
            throw new IllegalArgumentException("Remove child layers first");
        var nodes=new ArrayList<>(g.nodes());nodes.remove(index);return graph(g,nodes);
    }
    public static VeilFxGraph addTransform(VeilFxGraph g){
        var used=g.nodes().stream().map(Node::id).collect(java.util.stream.Collectors.toSet());
        int i=1;while(used.contains("transform_"+i))i++;
        var one=Curve.constant(1);var nodes=new ArrayList<>(g.nodes());
        nodes.add(new Node("transform_"+i,null,Renderer.TRANSFORM,Attachment.WORLD,Orientation.FIXED,
                null,one,one,one,one,one,1,0,0));
        return graph(g,nodes);
    }
}
