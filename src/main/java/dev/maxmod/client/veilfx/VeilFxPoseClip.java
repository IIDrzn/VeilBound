package dev.maxmod.client.veilfx;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TreeMap;

/** Local additive model-space keys: degrees and model units, not entity movement. */
public record VeilFxPoseClip(List<Key> keys) {
    public enum Joint { HEAD, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG }
    public enum Axis { PITCH, YAW, ROLL, X, Y, Z }
    public record Key(Joint joint,Axis axis,double time,double value) {
        public Key{
            Objects.requireNonNull(joint);Objects.requireNonNull(axis);
            double limit=axis.ordinal()<3?180:8;
            if(!Double.isFinite(time)||time<0||time>1||!Double.isFinite(value)||Math.abs(value)>limit)
                throw new IllegalArgumentException("Invalid animation key");
        }
    }
    public static final VeilFxPoseClip EMPTY=new VeilFxPoseClip(List.of());
    public VeilFxPoseClip {
        keys=List.copyOf(keys);
        if(keys.size()>512)throw new IllegalArgumentException("Too many animation keys");
        var used=new java.util.HashSet<String>();
        for(Key k:keys)if(!used.add(k.joint()+":"+k.axis()+":"+k.time()))
            throw new IllegalArgumentException("Duplicate animation key");
    }
    public VeilFxPoseClip put(Key key){
        var out=new ArrayList<>(keys);out.removeIf(k->k.joint()==key.joint()&&k.axis()==key.axis()&&k.time()==key.time());
        out.add(key);return new VeilFxPoseClip(out);
    }
    public VeilFxPoseClip remove(Joint j,Axis a,double t){
        return new VeilFxPoseClip(keys.stream().filter(k->k.joint()!=j||k.axis()!=a||Math.abs(k.time()-t)>1e-8).toList());
    }
    public double sample(Joint j,Axis a,double t){
        var track=new TreeMap<Double,Double>();
        for(Key k:keys)if(k.joint()==j&&k.axis()==a)track.put(k.time(),k.value());
        if(track.isEmpty())return 0;
        var lo=track.floorEntry(t);var hi=track.ceilingEntry(t);
        if(lo==null)return hi.getValue();if(hi==null)return lo.getValue();
        if(lo.getKey().equals(hi.getKey()))return lo.getValue();
        double u=(t-lo.getKey())/(hi.getKey()-lo.getKey());u=u*u*(3-2*u);
        return lo.getValue()+(hi.getValue()-lo.getValue())*u;
    }
}
