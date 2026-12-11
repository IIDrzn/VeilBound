package dev.maxmod.client.veilfx;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Pure spatial evaluation. Missing attachment transforms skip their entire subtree. */
public final class VeilFxTransforms {
    private VeilFxTransforms() {}
    public record V(double x,double y,double z) {
        public static final V ZERO=new V(0,0,0), X=new V(1,0,0), Y=new V(0,1,0), Z=new V(0,0,1);
        public V add(V v){return new V(x+v.x,y+v.y,z+v.z);}
        public V sub(V v){return new V(x-v.x,y-v.y,z-v.z);}
        public V mul(double k){return new V(x*k,y*k,z*k);}
        public double dot(V v){return x*v.x+y*v.y+z*v.z;}
        public V cross(V v){return new V(y*v.z-z*v.y,z*v.x-x*v.z,x*v.y-y*v.x);}
        public double lengthSquared(){return dot(this);}
        public V unit(){double l=Math.sqrt(lengthSquared());return l<1e-9?ZERO:mul(1/l);}
    }
    public record Pose(V origin,V right,V up,V forward) {
        public static Pose at(V origin){return new Pose(origin,V.X,V.Y,V.Z);}
        public V direction(V v){return right.mul(v.x).add(up.mul(v.y)).add(forward.mul(v.z));}
        public V point(V v){return origin.add(direction(v));}
        public Pose local(VeilFxGraph.Spatial s,double sx,double sy,double sz){
            V offset=new V(s.x()*sx,s.y()*sy,s.z()*sz);
            return new Pose(point(offset),direction(rotate(V.X,s)),direction(rotate(V.Y,s)),direction(rotate(V.Z,s)));
        }
    }
    private static V rotate(V v,VeilFxGraph.Spatial s){
        double r=Math.toRadians(s.roll()),p=Math.toRadians(s.pitch()),y=Math.toRadians(s.yaw());
        double cr=Math.cos(r),sr=Math.sin(r),cp=Math.cos(p),sp=Math.sin(p),cy=Math.cos(y),sy=Math.sin(y);
        double a=v.x*cr-v.y*sr,b=v.x*sr+v.y*cr,c=v.z;
        double d=b*cp-c*sp,e=b*sp+c*cp;
        return new V(a*cy+e*sy,d,-a*sy+e*cy);
    }
    @FunctionalInterface public interface Attachments {
        /** Returns null when the exact attachment is unavailable. */
        Pose resolve(VeilFxGraph.Attachment attachment);
    }
    public record Placed(VeilFxEvaluator.Evaluated evaluated,Pose pose,List<V> path) {
        public Placed {path=List.copyOf(path);}
        public Placed(VeilFxEvaluator.Evaluated evaluated,Pose pose){this(evaluated,pose,List.of());}
    }
    public static List<Placed> place(List<VeilFxEvaluator.Evaluated> evaluated,Attachments attachments){
        Map<String,VeilFxEvaluator.Evaluated> nodes=new HashMap<>();
        for(var e:evaluated)nodes.put(e.node().id(),e);
        Map<String,Pose> cache=new HashMap<>();
        List<Placed> result=new ArrayList<>();
        for(var e:evaluated){
            Pose pose=resolve(e,nodes,cache,attachments);
            if(pose!=null)result.add(new Placed(e,pose));
        }
        return List.copyOf(result);
    }
    private static Pose resolve(VeilFxEvaluator.Evaluated e,Map<String,VeilFxEvaluator.Evaluated> nodes,
                                Map<String,Pose> cache,Attachments attachments){
        String id=e.node().id();
        if(cache.containsKey(id))return cache.get(id);
        var parent=nodes.get(e.node().parent());
        Pose base;
        double x=1,y=1,z=1;
        if(parent==null)base=attachments.resolve(e.node().attachment());
        else {
            // A child inherits the parent's attachment frame; explicit reattachment requires a new root.
            base=resolve(parent,nodes,cache,attachments);
            x=parent.channels().width();y=parent.channels().height();z=parent.channels().depth();
        }
        Pose pose=base==null?null:base.local(e.node().spatial(),x,y,z);
        cache.put(id,pose);return pose;
    }
}
