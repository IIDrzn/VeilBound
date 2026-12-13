package dev.maxmod.client.veilfx;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.regex.Pattern;

/**
 * Renderer-independent VeilFX graph model. No Minecraft or GPU dependencies.
 * Graphs are validated before publication; an adapter must explicitly render them.
 */
public record VeilFxGraph(String id, int schemaVersion, int durationTicks,
                          boolean looping, List<Node> nodes) {
    public static final int SCHEMA_VERSION = 1;
    public static final int MAX_NODES = 64;
    public static final int MAX_PARTICLES = 4096;
    public static final int MAX_DURATION = 72000;
    private static final Pattern RESOURCE_ID = Pattern.compile("[a-z0-9_.-]+:[a-z0-9/._-]+");
    private static final Pattern NODE_ID = Pattern.compile("[a-zA-Z0-9_.-]{1,64}");

    public VeilFxGraph {
        resourceId(id);
        if (schemaVersion != SCHEMA_VERSION) throw new IllegalArgumentException("Unsupported graph version");
        if (durationTicks < 1 || durationTicks > MAX_DURATION) throw new IllegalArgumentException("Invalid duration");
        nodes = List.copyOf(nodes);
        if (nodes.isEmpty() || nodes.size() > MAX_NODES+Math.min(5L,nodes.stream().filter(n->n.renderer().nativeImpact()).count())) throw new IllegalArgumentException("Invalid node count");
        Map<String, Node> index = new HashMap<>();
        long particles = 0;
        for (Node node : nodes) {
            if (index.putIfAbsent(node.id(), node) != null) throw new IllegalArgumentException("Duplicate node: " + node.id());
            particles += node.maxParticles();
        }
        if (particles > MAX_PARTICLES) throw new IllegalArgumentException("Graph particle budget exceeded");
        for (Node node : nodes) {
            Set<String> seen = new HashSet<>();
            Node current = node;
            while (current != null) {
                if (!seen.add(current.id())) throw new IllegalArgumentException("Graph cycle: " + current.id());
                String parent = current.parent();
                if (parent == null) break;
                current = index.get(parent);
                if (current == null) throw new IllegalArgumentException("Unknown parent: " + parent);
            }
        }
    }

    public enum Renderer {
        TRANSFORM, MESH, SPRITE, EMITTER, BEAM, TRAIL,
        NATIVE_IMPACT_CORE, NATIVE_IMPACT_STREAKS, NATIVE_IMPACT_RING, NATIVE_IMPACT_SHOCKWAVE, NATIVE_INITIAL_STREAKS, NATIVE_PENDING_STREAKS, NATIVE_HAND_WRAP, NATIVE_HAND_WISPS, NATIVE_AURA_SILHOUETTE, NATIVE_AURA_FIELD, NATIVE_AURA_CURRENTS, NATIVE_VASTO_INK, NATIVE_VASTO_FLOW, NATIVE_VASTO_ORB, NATIVE_VASTO_INTAKE, NATIVE_VASTO_SPARKS, NATIVE_VASTO_BEAM_CORE, NATIVE_VASTO_BEAM_SHELL, NATIVE_VASTO_BEAM_RINGS, NATIVE_VASTO_PRESSURE, NATIVE_PASS_SPATIAL, NATIVE_PASS_ART, NATIVE_PASS_DEPTH, NATIVE_PASS_FILAMENT, NATIVE_PASS_PROCEDURAL_DETAIL, NATIVE_PASS_CORE, NATIVE_PASS_ACCENT, NATIVE_PASS_SHADER, NATIVE_HELD_CORE, NATIVE_HELD_DETAIL, NATIVE_HELD_ACCENT, NATIVE_PASS_WIND_MATERIAL, NATIVE_LIMB_PRIMARY, NATIVE_LIMB_SECONDARY, NATIVE_LIMB_STORM, NATIVE_PASS_WATER_MATERIAL, NATIVE_PASS_STEAM_MATERIAL, NATIVE_PASS_PARTICLE_FLAME, NATIVE_PASS_PARTICLE_DUST, NATIVE_PASS_PARTICLE_DUST_RING, NATIVE_PASS_PARTICLE_LAVA, NATIVE_PASS_PARTICLE_SOUL_FLAME, NATIVE_PASS_PARTICLE_CLOUD, NATIVE_PASS_PARTICLE_FALLING_WATER, NATIVE_PASS_PARTICLE_SPLASH, NATIVE_PASS_PARTICLE_DRIPPING_WATER;
        public boolean nativePass(){return name().startsWith("NATIVE_PASS_");}
        public boolean nativeParticle(){return name().startsWith("NATIVE_PASS_PARTICLE_");}
        public boolean nativeVasto(){return name().startsWith("NATIVE_VASTO_");}
        public boolean nativeAura(){return this==NATIVE_AURA_SILHOUETTE||this==NATIVE_AURA_FIELD||this==NATIVE_AURA_CURRENTS;}
        public boolean nativeHeld(){return this==NATIVE_HELD_CORE||this==NATIVE_HELD_DETAIL||this==NATIVE_HELD_ACCENT;}
        public boolean nativeLimb(){return this==NATIVE_LIMB_PRIMARY||this==NATIVE_LIMB_SECONDARY||this==NATIVE_LIMB_STORM;}
        public boolean nativeHand(){return this==NATIVE_HAND_WRAP||this==NATIVE_HAND_WISPS||nativeHeld();}
        public boolean nativeImpact(){return this==NATIVE_IMPACT_CORE||this==NATIVE_IMPACT_STREAKS||this==NATIVE_IMPACT_RING||this==NATIVE_IMPACT_SHOCKWAVE||this==NATIVE_INITIAL_STREAKS||this==NATIVE_PENDING_STREAKS||nativeHand()||nativeLimb()||nativeAura()||nativeVasto()||nativePass();}
    }
    public enum Attachment { WORLD, ENTITY, MAIN_HAND, OFF_HAND, HEAD, WEAPON, RIGHT_ARM, LEFT_ARM, RIGHT_LEG, LEFT_LEG;
        public boolean limb(){return this==RIGHT_ARM||this==LEFT_ARM||this==RIGHT_LEG||this==LEFT_LEG;}
    }
    public enum Orientation { FIXED, HORIZONTAL, VERTICAL, BILLBOARD, VERTICAL_BILLBOARD, ADAPTIVE }
    public enum Blend { ALPHA, ADDITIVE, DARK_NON_ADDITIVE }

    public enum Interpolation { LINEAR, SMOOTH, STEP }
    public enum Motion { DRIFT, ORBIT, CONVERGE, REPEL, SPIRAL, NOISE }
    public enum Simulation { LOCAL, WORLD }
    public record Emitter(int rate,int burst,int lifetime,double radius,double speed,Motion motion,Simulation simulation) {
        public Emitter(int rate,int burst,int lifetime,double radius,double speed,Motion motion){this(rate,burst,lifetime,radius,speed,motion,Simulation.LOCAL);}
        public Emitter {
            if(rate<0||rate>64||burst<0||burst>256||lifetime<1||lifetime>200)
                throw new IllegalArgumentException("Invalid emitter schedule");
            range(radius,0,32,"emitter radius");range(speed,0,4,"emitter speed");
            Objects.requireNonNull(motion);Objects.requireNonNull(simulation);
            if(simulation==Simulation.WORLD&&lifetime>=VeilFxRuntime.MAX_HISTORY)throw new IllegalArgumentException("World emitter lifetime exceeds retained history");
        }
    }
    /** Normalized graph-age interval. Nodes outside the interval do not render. */
    public record Window(double start,double end) {
        public static final Window ALWAYS=new Window(0,1);
        public Window {range(start,0,1,"window start");range(end,0,1,"window end");
            if(start>=end)throw new IllegalArgumentException("Empty timeline window");}
        public boolean active(double t){return t>=start&&t<=end;}
        public double local(double t){return Math.clamp((t-start)/(end-start),0,1);}
    }

    public record Key(double time, double value) {
        public Key {
            range(time, 0, 1, "key time");
            finite(value, "key value");
        }
    }

    /** Linear interpolation in normalized lifetime; out-of-range samples clamp to endpoints. */
    public record Curve(List<Key> keys,Interpolation interpolation) {
        public Curve(List<Key> keys){this(keys,Interpolation.LINEAR);}
        public Curve {
            Objects.requireNonNull(interpolation);
            keys = List.copyOf(keys);
            if (keys.isEmpty() || keys.size() > 128) throw new IllegalArgumentException("Invalid curve key count");
            double previous = -1;
            for (Key key : keys) {
                if (key.time() <= previous) throw new IllegalArgumentException("Curve keys must be strictly increasing");
                previous = key.time();
            }
        }

        public static Curve constant(double value) { return new Curve(List.of(new Key(0, value))); }

        public double sample(double t) {
            finite(t, "sample time");
            Key first = keys.get(0);
            if (t <= first.time()) return first.value();
            for (int i = 1; i < keys.size(); i++) {
                Key a = keys.get(i - 1), b = keys.get(i);
                if (t <= b.time()) {
                    double f = (t - a.time()) / (b.time() - a.time());
                    f=switch(interpolation){case LINEAR->f;case SMOOTH->f*f*(3-2*f);case STEP->f<1?0:1;};
                    return (1 - f) * a.value() + f * b.value();
                }
            }
            return keys.getLast().value();
        }
    }

    public record Material(String id, Blend blend, double emissivity, double bloom,
                           double bloomRadius, boolean depthTest, boolean depthWrite,
                           double parallax, double distortion) {
        public Material(String id,Blend blend,double emissivity,double bloom,double bloomRadius,boolean depthTest,boolean depthWrite){
            this(id,blend,emissivity,bloom,bloomRadius,depthTest,depthWrite,0,0);
        }
        public Material {
            resourceId(id);
            Objects.requireNonNull(blend);
            range(emissivity, 0, 32, "emissivity");
            range(bloom, 0, 8, "bloom");
            range(bloomRadius, 0, 32, "bloom radius");
            range(parallax,0,1,"parallax");
            range(distortion,0,1,"distortion");
        }
    }

    public enum Shape { QUAD, ELLIPSOID, TUBE, RIBBON, CYLINDER, CONE, TORUS, ARC, CRESCENT;
        public boolean mesh(){return this==ELLIPSOID||this==CYLINDER||this==CONE||this==TORUS||this==ARC||this==CRESCENT;}
    }
    /** Local translation in blocks; rotations in degrees about local axes. */
    public record Spatial(double x,double y,double z,double yaw,double pitch,double roll) {
        public static final Spatial IDENTITY=new Spatial(0,0,0,0,0,0);
        public Spatial {
            range(x,-128,128,"offset x");range(y,-128,128,"offset y");range(z,-128,128,"offset z");
            range(yaw,-360,360,"yaw");range(pitch,-360,360,"pitch");range(roll,-360,360,"roll");
        }
    }
    /** Atlas frames are individually at most 64 pixels; the atlas may contain multiple frames. */
    public record Asset(String texture,Shape shape,int columns,int rows,int frameWidth,int frameHeight,int rgb) {
        public Asset {
            resourceId(texture);Objects.requireNonNull(shape);
            if(!texture.substring(texture.indexOf(':')+1).startsWith("textures/")||!texture.endsWith(".png"))
                throw new IllegalArgumentException("Expected texture PNG resource");
            if(columns<1||columns>16||rows<1||rows>16||frameWidth<1||frameWidth>64||frameHeight<1||frameHeight>64)
                throw new IllegalArgumentException("Invalid atlas dimensions");
            if(rgb<0||rgb>0xffffff)throw new IllegalArgumentException("Invalid RGB");
        }
        public Uv uv(int frame) {
            if(frame<0||frame>=columns*rows)throw new IllegalArgumentException("Invalid atlas frame");
            int x=frame%columns,y=frame/columns;
            double du=.5/(columns*frameWidth),dv=.5/(rows*frameHeight);
            return new Uv((double)x/columns+du,(double)y/rows+dv,(double)(x+1)/columns-du,(double)(y+1)/rows-dv);
        }
    }
    public record Uv(double u0,double v0,double u1,double v1) {}

    /** -1 inherits the original phase profile; overrides are independent for each procedural layer. */
    public record NativeLook(int rgb,double strength,double reach,double thickness,int count,double expansion){
        public static final NativeLook INHERIT=new NativeLook(-1,-1,-1,-1,-1,-1);
        public NativeLook{
            if(rgb< -1||rgb>0xffffff||count!=-1&&(count<3||count>32))throw new IllegalArgumentException("Invalid native palette/count");
            optional(strength,0,2,"strength");optional(reach,.5,2,"reach");optional(thickness,.25,2,"thickness");optional(expansion,.5,5,"expansion");
        }
        private static void optional(double v,double min,double max,String label){if(v!=-1)range(v,min,max,label);}
        public NativeLook with(int channel,double v){return new NativeLook(channel==0?(int)v:rgb,channel==1?v:strength,channel==2?v:reach,channel==3?v:thickness,channel==4?(int)Math.round(v):count,channel==5?v:expansion);}
        public double strength(double fallback){return strength<0?fallback:strength;}
        public double reach(double fallback){return reach<0?fallback:reach;}
        public double thickness(double fallback){return thickness<0?fallback:thickness;}
        public int count(int fallback){return count<0?fallback:count;}
        public double expansion(double fallback){return expansion<0?fallback:expansion;}
        public int tint(int fallback){return rgb<0?fallback:rgb;}
    }
    public enum SpatialAxis { X,Y,Z,YAW,PITCH,ROLL;
        public double bound(){return ordinal()<3?128:360;}
        public double value(Spatial s){return switch(this){case X->s.x();case Y->s.y();case Z->s.z();case YAW->s.yaw();case PITCH->s.pitch();case ROLL->s.roll();};}
    }
    public record Node(String id, String parent, Renderer renderer, Attachment attachment,
                       Orientation orientation, Material material, Curve width, Curve height,
                       Curve depth, Curve opacity, Curve emissiveMultiplier,
                       int frameCount, double framesPerTick, int maxParticles, Spatial spatial, Asset asset, Emitter emitter, Window window, NativeLook nativeLook, boolean enabled, Map<SpatialAxis,Curve> spatialCurves) {
        public Node(String id,String parent,Renderer renderer,Attachment attachment,Orientation orientation,Material material,Curve width,Curve height,Curve depth,Curve opacity,Curve emissiveMultiplier,int frameCount,double framesPerTick,int maxParticles,Spatial spatial,Asset asset,Emitter emitter,Window window,NativeLook nativeLook,boolean enabled){
            this(id,parent,renderer,attachment,orientation,material,width,height,depth,opacity,emissiveMultiplier,frameCount,framesPerTick,maxParticles,spatial,asset,emitter,window,nativeLook,enabled,Map.of());
        }
        public Node(String id,String parent,Renderer renderer,Attachment attachment,Orientation orientation,Material material,Curve width,Curve height,Curve depth,Curve opacity,Curve emissiveMultiplier,int frameCount,double framesPerTick,int maxParticles,Spatial spatial,Asset asset,Emitter emitter,Window window,NativeLook nativeLook){
            this(id,parent,renderer,attachment,orientation,material,width,height,depth,opacity,emissiveMultiplier,frameCount,framesPerTick,maxParticles,spatial,asset,emitter,window,nativeLook,true);
        }
        public Node(String id,String parent,Renderer renderer,Attachment attachment,Orientation orientation,Material material,Curve width,Curve height,Curve depth,Curve opacity,Curve emissiveMultiplier,int frameCount,double framesPerTick,int maxParticles,Spatial spatial,Asset asset,Emitter emitter,Window window){
            this(id,parent,renderer,attachment,orientation,material,width,height,depth,opacity,emissiveMultiplier,frameCount,framesPerTick,maxParticles,spatial,asset,emitter,window,NativeLook.INHERIT);
        }
        public Node withNativeLook(NativeLook look){return new Node(id,parent,renderer,attachment,orientation,material,width,height,depth,opacity,emissiveMultiplier,frameCount,framesPerTick,maxParticles,spatial,asset,emitter,window,look,enabled,spatialCurves);}
        public Node withEnabled(boolean value){return new Node(id,parent,renderer,attachment,orientation,material,width,height,depth,opacity,emissiveMultiplier,frameCount,framesPerTick,maxParticles,spatial,asset,emitter,window,nativeLook,value,spatialCurves);}
        public Node(String id,String parent,Renderer renderer,Attachment attachment,Orientation orientation,
                    Material material,Curve width,Curve height,Curve depth,Curve opacity,Curve emissiveMultiplier,
                    int frameCount,double framesPerTick,int maxParticles,Spatial spatial,Asset asset){
            this(id,parent,renderer,attachment,orientation,material,width,height,depth,opacity,emissiveMultiplier,
                    frameCount,framesPerTick,maxParticles,spatial,asset,null,Window.ALWAYS);
        }
        public Node(String id,String parent,Renderer renderer,Attachment attachment,Orientation orientation,
                    Material material,Curve width,Curve height,Curve depth,Curve opacity,Curve emissiveMultiplier,
                    int frameCount,double framesPerTick,int maxParticles) {
            this(id,parent,renderer,attachment,orientation,material,width,height,depth,opacity,emissiveMultiplier,
                    frameCount,framesPerTick,maxParticles,Spatial.IDENTITY,null);
        }
        public Node {
            if (id == null || !NODE_ID.matcher(id).matches()) throw new IllegalArgumentException("Invalid node ID");
            if (parent != null && !NODE_ID.matcher(parent).matches()) throw new IllegalArgumentException("Invalid parent ID");
            Objects.requireNonNull(renderer);
            Objects.requireNonNull(attachment);
            Objects.requireNonNull(orientation);
            Objects.requireNonNull(spatial);Objects.requireNonNull(window);Objects.requireNonNull(nativeLook);
            spatialCurves=Map.copyOf(spatialCurves);spatialCurves.forEach((axis,curve)->boundedCurve(curve,-axis.bound(),axis.bound(),"spatial "+axis));
            if(!renderer.nativeImpact()&&!nativeLook.equals(NativeLook.INHERIT))throw new IllegalArgumentException("Native look on ordinary graph node");
            if(renderer==Renderer.EMITTER&&(emitter==null||asset==null||asset.shape()!=Shape.QUAD||maxParticles<1))
                throw new IllegalArgumentException("Emitter requires quad asset, schedule and budget");
            if(emitter!=null&&emitter.simulation()==Simulation.WORLD&&(attachment!=Attachment.WORLD||parent!=null))throw new IllegalArgumentException("World emitters require root WORLD attachment");
            if(renderer!=Renderer.EMITTER&&emitter!=null)throw new IllegalArgumentException("Emitter on non-emitter node");
            if(renderer==Renderer.BEAM&&(asset==null||asset.shape()!=Shape.TUBE))throw new IllegalArgumentException("Beam requires tube asset");
            if(renderer==Renderer.TRAIL&&(asset==null||asset.shape()!=Shape.RIBBON||attachment!=Attachment.WORLD||parent!=null))throw new IllegalArgumentException("Trail requires root world attachment and ribbon asset");
            if(asset!=null && (frameCount>asset.columns()*asset.rows() || (renderer==Renderer.SPRITE && asset.shape()!=Shape.QUAD) || (renderer==Renderer.MESH && !asset.shape().mesh())))
                throw new IllegalArgumentException("Incompatible visual asset");
            if (renderer != Renderer.TRANSFORM&&!renderer.nativeImpact()) Objects.requireNonNull(material);
            if(renderer.nativeImpact()&&(material!=null||asset!=null||parent!=null||(renderer.nativeLimb()?!attachment.limb():renderer.nativeHand()?attachment!=Attachment.MAIN_HAND&&attachment!=Attachment.OFF_HAND:attachment!=Attachment.WORLD)||orientation!=Orientation.FIXED||maxParticles!=0||frameCount!=1||framesPerTick!=0))throw new IllegalArgumentException("Native impact layers use the original impact material and anchor");
            boundedCurve(width, 0, 128, "width");
            boundedCurve(height, 0, 128, "height");
            boundedCurve(depth, 0, 128, "depth");
            boundedCurve(opacity, 0, 1, "opacity");
            boundedCurve(emissiveMultiplier, 0, 32, "emissive multiplier");
            if (frameCount < 1 || frameCount > 256) throw new IllegalArgumentException("Invalid frame count");
            range(framesPerTick, 0, 64, "frame rate");
            if (maxParticles < 0 || maxParticles > MAX_PARTICLES) throw new IllegalArgumentException("Invalid emitter budget");
        }

        public Curve spatialCurve(SpatialAxis axis){var curve=spatialCurves.get(axis);return curve==null?Curve.constant(axis.value(spatial)):curve;}
        public Spatial spatialAt(double normalizedLocal){
            if(spatialCurves.isEmpty())return spatial;
            double[] values=new double[6];for(var axis:SpatialAxis.values()){var curve=spatialCurves.get(axis);values[axis.ordinal()]=curve==null?axis.value(spatial):curve.sample(normalizedLocal);}
            return new Spatial(values[0],values[1],values[2],values[3],values[4],values[5]);
        }
        public int frame(double ageTicks) {
            finite(ageTicks, "sprite age");
            double frame = Math.floor(Math.max(0, ageTicks) * framesPerTick);
            if (!Double.isFinite(frame)) throw new IllegalArgumentException("Sprite age overflow");
            return (int) (frame % frameCount);
        }
    }

    public double normalizedAge(double ageTicks) {
        finite(ageTicks, "age");
        double age = Math.max(0, ageTicks);
        return looping ? (age % durationTicks) / durationTicks : Math.min(1, age / durationTicks);
    }

    /** Supplementary billboard weight, not an instruction to remove the 3D core. */
    public static double billboardWeight(double absoluteNormalDotView, double low, double high) {
        range(absoluteNormalDotView, 0, 1, "coverage");
        range(low, 0, 1, "low threshold");
        range(high, 0, 1, "high threshold");
        if (low >= high) throw new IllegalArgumentException("Invalid adaptive thresholds");
        double x = Math.clamp((absoluteNormalDotView - low) / (high - low), 0, 1);
        return 1 - x * x * (3 - 2 * x);
    }

    private static void boundedCurve(Curve curve, double low, double high, String name) {
        Objects.requireNonNull(curve);
        for (Key key : curve.keys()) range(key.value(), low, high, name);
    }

    static void resourceId(String value) {
        if (value == null || value.length() > 256 || !RESOURCE_ID.matcher(value).matches())
            throw new IllegalArgumentException("Invalid resource ID: " + value);
        for (String part : value.substring(value.indexOf(':') + 1).split("/", -1))
            if (part.isEmpty() || part.equals(".") || part.equals("..")) throw new IllegalArgumentException("Invalid resource path");
    }

    static void finite(double value, String name) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("Non-finite " + name);
    }

    private static void range(double value, double low, double high, String name) {
        finite(value, name);
        if (value < low || value > high) throw new IllegalArgumentException("Out of range: " + name);
    }
}
