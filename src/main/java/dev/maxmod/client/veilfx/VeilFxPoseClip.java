package dev.maxmod.client.veilfx;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.TreeMap;

/** Model-space keys in degrees and model units; legacy additive and captured absolute tracks. */
public record VeilFxPoseClip(List<Key> keys) {
    public enum Joint {
        HEAD, BODY, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG,
        HEIAN_RIGHT_SHOULDER, HEIAN_RIGHT_ELBOW, HEIAN_LEFT_SHOULDER, HEIAN_LEFT_ELBOW;
        public boolean heian(){return ordinal()>=6;}
        public static Joint[] vanilla(){return new Joint[]{HEAD,BODY,RIGHT_ARM,LEFT_ARM,RIGHT_LEG,LEFT_LEG};}
        public static Joint[] heianArms(){return new Joint[]{HEIAN_RIGHT_SHOULDER,HEIAN_RIGHT_ELBOW,HEIAN_LEFT_SHOULDER,HEIAN_LEFT_ELBOW};}
    }
    public enum Axis { PITCH, YAW, ROLL, X, Y, Z }
    public record Key(Joint joint,Axis axis,double time,double value,boolean absolute) {
        public Key(Joint joint,Axis axis,double time,double value){this(joint,axis,time,value,false);}
        public Key{
            Objects.requireNonNull(joint);Objects.requireNonNull(axis);
            double limit=axis.ordinal()<3?180:absolute?32:8;
            if(!Double.isFinite(time)||time<0||time>1||!Double.isFinite(value)||Math.abs(value)>limit)
                throw new IllegalArgumentException("Invalid animation key");
        }
    }
    public static final int MAX_KEYS=2048,MAX_HEIAN_KEYS=3072;
    public static final VeilFxPoseClip EMPTY=new VeilFxPoseClip(List.of());
    public VeilFxPoseClip {
        keys=List.copyOf(keys);
        int budget=keys.stream().anyMatch(k->k.joint().heian())?MAX_HEIAN_KEYS:MAX_KEYS;
        if(keys.size()>budget)throw new IllegalArgumentException("Too many animation keys");
        var used=new java.util.HashSet<String>();
        var modes=new java.util.HashMap<String,Boolean>();
        for(Key k:keys){
            String track=k.joint()+":"+k.axis();
            if(!used.add(track+":"+k.time()))throw new IllegalArgumentException("Duplicate animation key");
            Boolean mode=modes.putIfAbsent(track,k.absolute());
            if(mode!=null&&mode!=k.absolute())throw new IllegalArgumentException("Mixed animation track modes");
        }
    }
    public VeilFxPoseClip put(Key key){
        var out=new ArrayList<>(keys);out.removeIf(k->k.joint()==key.joint()&&k.axis()==key.axis()&&k.time()==key.time());
        out.add(key);return new VeilFxPoseClip(out);
    }
    /** Materialize only an unedited track, keeping every unrelated native and authored axis intact. */
    public VeilFxPoseClip promoteAxis(Joint joint,Axis axis,VeilFxPoseClip reference){
        if(keys.stream().anyMatch(k->k.joint()==joint&&k.axis()==axis))return this;
        var source=reference.keys().stream().filter(k->k.joint()==joint&&k.axis()==axis&&k.absolute()).toList();
        if(source.isEmpty())return this;
        var out=new ArrayList<>(keys);out.addAll(source);return new VeilFxPoseClip(out);
    }
    /** Atomic multi-axis frame authoring: validate the final clip once, never publish half a pose. */
    public VeilFxPoseClip putAll(List<Key> frame){
        var out=new ArrayList<>(keys);
        for(Key key:frame){
            out.removeIf(k->k.joint()==key.joint()&&k.axis()==key.axis()&&Math.abs(k.time()-key.time())<1e-8);
            out.add(key);
        }
        return new VeilFxPoseClip(out);
    }
    public VeilFxPoseClip removeFrame(double time){
        return new VeilFxPoseClip(keys.stream().filter(k->Math.abs(k.time()-time)>1e-8).toList());
    }
    public VeilFxPoseClip resetAxis(Joint joint,Axis axis){
        return new VeilFxPoseClip(keys.stream().filter(k->k.joint()!=joint||k.axis()!=axis).toList());
    }
    public VeilFxPoseClip moveAxis(Joint joint,Axis axis,double from,double to){
        if(from==to)return this;
        Key source=keys.stream().filter(k->k.joint()==joint&&k.axis()==axis&&Math.abs(k.time()-from)<1e-8).findFirst().orElseThrow(()->new IllegalArgumentException("No authored axis key at this frame"));
        if(keys.stream().anyMatch(k->k.joint()==joint&&k.axis()==axis&&Math.abs(k.time()-to)<1e-8))throw new IllegalArgumentException("A key already occupies the destination");
        var out=new ArrayList<>(keys);out.remove(source);out.add(new Key(joint,axis,to,source.value(),source.absolute()));return new VeilFxPoseClip(out);
    }
    public VeilFxPoseClip moveFrame(Joint joint,double from,double to){
        if(from==to)return this;
        var frame=keys.stream().filter(k->k.joint()==joint&&Math.abs(k.time()-from)<1e-8).toList();
        if(frame.isEmpty())throw new IllegalArgumentException("No authored joint key at this frame");
        var out=new ArrayList<>(keys);out.removeAll(frame);
        for(Key key:frame){
            if(out.stream().anyMatch(k->k.joint()==joint&&k.axis()==key.axis()&&Math.abs(k.time()-to)<1e-8))
                throw new IllegalArgumentException("A key already occupies the destination");
            out.add(new Key(joint,key.axis(),to,key.value(),key.absolute()));
        }
        return new VeilFxPoseClip(out);
    }
    public VeilFxPoseClip remove(Joint j,Axis a,double t){
        return new VeilFxPoseClip(keys.stream().filter(k->k.joint()!=j||k.axis()!=a||Math.abs(k.time()-t)>1e-8).toList());
    }
    public boolean absolute(Joint j,Axis a){return keys.stream().anyMatch(k->k.joint()==j&&k.axis()==a&&k.absolute());}
    public VeilFxPoseClip replaceJoint(Joint j,List<Key> track){
        var out=new ArrayList<>(keys.stream().filter(k->k.joint()!=j).toList());
        for(var key:track){if(key.joint()!=j)throw new IllegalArgumentException("Wrong joint");out.add(key);}
        return new VeilFxPoseClip(out);
    }
    public double resolve(Joint j,Axis a,double t,double nativeValue){
        double value=sample(j,a,t);return absolute(j,a)?value:nativeValue+value;
    }
    /** Compile sorted tracks once for repeated live rendering; no per-frame map allocations. */
    public Sampler sampler(){return new Sampler(keys);}
    public static final class Sampler{
        private final List<List<Key>> tracks;
        private static int index(Joint j,Axis a){return j.ordinal()*Axis.values().length+a.ordinal();}
        private Sampler(List<Key> keys){
            var lists=new ArrayList<List<Key>>();
            for(int i=0;i<Joint.values().length*Axis.values().length;i++)lists.add(new ArrayList<>());
            for(Key k:keys)lists.get(index(k.joint(),k.axis())).add(k);
            for(var track:lists)track.sort(java.util.Comparator.comparingDouble(Key::time));
            tracks=lists.stream().map(List::copyOf).toList();
        }
        public boolean has(Joint j,Axis a){return !tracks.get(index(j,a)).isEmpty();}
        public double resolve(Joint j,Axis a,double t,double base){
            var track=tracks.get(index(j,a));if(track.isEmpty())return base;
            int lo=0,hi=track.size()-1;double value;
            if(t<=track.getFirst().time())value=track.getFirst().value();
            else if(t>=track.getLast().time())value=track.getLast().value();
            else{
                while(hi-lo>1){int mid=(lo+hi)/2;if(track.get(mid).time()<=t)lo=mid;else hi=mid;}
                var left=track.get(lo);var right=track.get(hi);double u=(t-left.time())/(right.time()-left.time());u=u*u*(3-2*u);value=left.value()+(right.value()-left.value())*u;
            }
            return track.getFirst().absolute()?value:base+value;
        }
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
