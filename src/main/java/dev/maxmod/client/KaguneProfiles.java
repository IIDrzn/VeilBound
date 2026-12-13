package dev.maxmod.client;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import dev.maxmod.KaguneAnatomy;
import dev.maxmod.client.veilfx.VeilFxClient;
import dev.maxmod.client.veilfx.VeilFxPoseClip;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;

/** Local visual-only profile store. Bounded, immutable and atomically applied. */
public final class KaguneProfiles {
    private KaguneProfiles(){}
    private static final Gson GSON=new Gson();
    private static final int MAX=2*1024*1024;
    public enum PosePhase { SUMMON, IDLE, RETRACT, GUARD, MOVE, STRIKE, IMPALE, VAULT }
    private static Map<Integer,Profile> applied=Map.of();
    private static boolean loaded,blocked;
    public record Key(float time,float value){
        public Key{check(time,0,1);check(value,0,1);}
    }
    /** Normalized growth remap with fixed endpoints. Legacy profiles lacking curves retain native motion. */
    public record Curve(List<Key> keys){
        public static final Curve DEFAULT=new Curve(List.of(new Key(0,0),new Key(1,1)));
        public Curve{
            keys=List.copyOf(keys);
            if(keys.size()<2||keys.size()>32||!keys.getFirst().equals(new Key(0,0))||!keys.getLast().equals(new Key(1,1)))
                throw new IllegalArgumentException("Invalid curve endpoints or size");
            float prev=-1;
            for(Key k:keys){if(k.time()<=prev)throw new IllegalArgumentException("Unsorted keyframes");prev=k.time();}
        }
        public float sample(float t){
            t=Math.clamp(t,0,1);
            for(int i=1;i<keys.size();i++){
                Key b=keys.get(i),a=keys.get(i-1);
                if(t<=b.time()){float f=(t-a.time())/(b.time()-a.time());return a.value()+(b.value()-a.value())*f;}
            }
            return 1;
        }
        public Curve put(float t,float v){
            if(t<=0||t>=1)return this;
            var copy=new TreeMap<Float,Key>();
            for(Key k:keys)copy.put(k.time(),k);
            copy.put(t,new Key(t,v));return new Curve(List.copyOf(copy.values()));
        }
        public Curve remove(float t){
            if(t<=0||t>=1)return this;
            return new Curve(keys.stream().filter(k->k.time()!=t).toList());
        }
    }
    /** Editable offsets in player model space; point zero remains attached to the back. */
    public record Point(float x,float y,float z,float radius){
        public static final Point DEFAULT=new Point(0,0,0,1);
        public Point{check(x,-.65f,.65f);check(y,-.65f,.65f);check(z,-.65f,.65f);check(radius,.4f,1.8f);}
        public float value(int c){return switch(c){case 0->x;case 1->y;case 2->z;default->radius;};}
        public Point change(int c,float v){return new Point(c==0?v:x,c==1?v:y,c==2?v:z,c==3?v:radius);}
    }
    /** -1 tint means retain the native stage palette. */
    public enum TextureSlot { FLEXIBLE, SHELL, MASK, CHANNELS }
    public record Atlas(List<String> frames,int ticks){
        public Atlas{frames=List.copyOf(frames);if(frames.size()<2||frames.size()>8||ticks<1||ticks>40)throw new IllegalArgumentException("Atlas must contain 2–8 frames, 1–40 ticks each");for(String id:frames)validateTextureId(id);}
        String frame(long time){return frames.get((int)Math.floorMod(Math.floorDiv(time,ticks),frames.size()));}
    }
    private static void validateTextureId(String id){if(id==null||!id.matches("maxmod:textures/veilfx/imported/[0-9a-f]{64}\\.png"))throw new IllegalArgumentException("Invalid local texture ID");}
    public record Material(int flesh,int shell,float ridge,float aspect,Float fleshGlow,Float shellGlow,Map<TextureSlot,String> textures,Map<TextureSlot,Atlas> atlases){
        public Material(int flesh,int shell,float ridge,float aspect,Float fleshGlow,Float shellGlow,Map<TextureSlot,String> textures){this(flesh,shell,ridge,aspect,fleshGlow,shellGlow,textures,Map.of());}
        public Material(int flesh,int shell,float ridge,float aspect,Float fleshGlow,Float shellGlow){this(flesh,shell,ridge,aspect,fleshGlow,shellGlow,Map.of());}
        public Material(int flesh,int shell,float ridge,float aspect){this(flesh,shell,ridge,aspect,1f,1f);}
        public static final Material DEFAULT=new Material(-1,-1,1,1);
        public Material{if(flesh< -1||flesh>0xffffff||shell< -1||shell>0xffffff)throw new IllegalArgumentException("Invalid tint");check(ridge,0,2);check(aspect,.65f,1.25f);fleshGlow=fleshGlow==null?1f:fleshGlow;shellGlow=shellGlow==null?1f:shellGlow;check(fleshGlow,0,2);check(shellGlow,0,2);textures=textures==null?Map.of():Map.copyOf(textures);for(String id:textures.values())validateTextureId(id);atlases=atlases==null?Map.of():Map.copyOf(atlases);for(var slot:atlases.keySet())if(textures.containsKey(slot))throw new IllegalArgumentException("Ambiguous texture slot");}
        public int tint(boolean armor,int nativeColor){int rgb=armor?shell:flesh;return rgb<0?nativeColor:rgb;}
        public Material withTint(boolean armor,int rgb){return new Material(armor?flesh:rgb,armor?rgb:shell,ridge,aspect,fleshGlow,shellGlow,textures,atlases);}
        public Material texture(TextureSlot slot,String id){var copy=new EnumMap<TextureSlot,String>(TextureSlot.class);copy.putAll(textures);if(id==null)copy.remove(slot);else copy.put(slot,id);var a=new EnumMap<TextureSlot,Atlas>(TextureSlot.class);a.putAll(atlases);a.remove(slot);return new Material(flesh,shell,ridge,aspect,fleshGlow,shellGlow,copy,a);}
        public Material atlas(TextureSlot slot,Atlas atlas){var copy=new EnumMap<TextureSlot,String>(TextureSlot.class);copy.putAll(textures);copy.remove(slot);var a=new EnumMap<TextureSlot,Atlas>(TextureSlot.class);a.putAll(atlases);if(atlas==null)a.remove(slot);else a.put(slot,atlas);return new Material(flesh,shell,ridge,aspect,fleshGlow,shellGlow,copy,a);}
        public String textureAt(TextureSlot slot,long tick){var a=atlases.get(slot);return a==null?textures.get(slot):a.frame(tick);}
        public Set<String> assets(){var ids=new HashSet<String>(textures.values());for(var a:atlases.values())ids.addAll(a.frames());return Set.copyOf(ids);}
        public float glow(boolean armor){return armor?shellGlow:fleshGlow;}
        public Material withGlow(boolean armor,float v){return new Material(flesh,shell,ridge,aspect,armor?fleshGlow:v,armor?v:shellGlow,textures,atlases);}
        public Material shape(int c,float v){return new Material(flesh,shell,c==0?v:ridge,c==1?v:aspect,fleshGlow,shellGlow,textures,atlases);}
    }
    public record Limb(float length,float width,float spread,float lift,float delay,Curve summon,Curve retract,List<Point> points){
        public static final Limb DEFAULT=new Limb(1,1,1,0,0,Curve.DEFAULT,Curve.DEFAULT,null);
        public Limb(float length,float width,float spread,float lift,float delay){this(length,width,spread,lift,delay,Curve.DEFAULT,Curve.DEFAULT,null);}
        public Limb{
            check(length,.5f,1.8f);check(width,.45f,1.8f);check(spread,.5f,1.8f);
            check(lift,-.35f,.35f);check(delay,-5,5);
            summon=summon==null?Curve.DEFAULT:summon;retract=retract==null?Curve.DEFAULT:retract;
            points=points==null?Collections.nCopies(6,Point.DEFAULT):List.copyOf(points);
            if(points.size()!=6||!points.getFirst().equals(Point.DEFAULT))throw new IllegalArgumentException("Invalid control points or root");
        }
        public Limb change(int channel,float v){
            return new Limb(channel==0?v:length,channel==1?v:width,channel==2?v:spread,channel==3?v:lift,channel==4?v:delay,summon,retract,points);
        }
        public Limb curve(boolean ending,Curve c){return new Limb(length,width,spread,lift,delay,ending?summon:c,ending?c:retract,points);}
        public Point point(int i){return points.get(Math.clamp(i,0,5));}
        public Limb point(int i,Point p){if(i<1||i>5)throw new IllegalArgumentException("Root is fixed");var copy=new ArrayList<>(points);copy.set(i,p);return new Limb(length,width,spread,lift,delay,summon,retract,copy);}
        public Curve curve(boolean ending){return ending?retract:summon;}
        public float value(int c){return switch(c){case 0->length;case 1->width;case 2->spread;case 3->lift;default->delay;};}
    }
    public record Profile(List<Limb> limbs,float strainCurve,float strainShape,float armor,float vision,Material material,Map<PosePhase,VeilFxPoseClip> poses){
        public Profile(List<Limb> limbs,float strainCurve,float strainShape,float armor,float vision,Material material){this(limbs,strainCurve,strainShape,armor,vision,material,Map.of());}
        public Profile(List<Limb> limbs,float strainCurve,float strainShape,float armor,float vision){this(limbs,strainCurve,strainShape,armor,vision,Material.DEFAULT);}
        public Profile{
            limbs=List.copyOf(limbs);if(limbs.isEmpty()||limbs.size()>8)throw new IllegalArgumentException("Invalid appendage count");
            material=material==null?Material.DEFAULT:material;
            poses=poses==null?Map.of():Map.copyOf(poses);
            for(var clip:poses.values())if(clip.keys().size()>256)throw new IllegalArgumentException("Too many Kagune skeletal keys in one phase");
            check(strainCurve,.5f,2);check(strainShape,0,1.5f);check(armor,0,1.5f);check(vision,0,1);
        }
        public Profile limb(int i,Limb l){var copy=new ArrayList<>(limbs);copy.set(i,l);return new Profile(copy,strainCurve,strainShape,armor,vision,material,poses);}
        public Profile change(int c,float v){return new Profile(limbs,c==0?v:strainCurve,c==1?v:strainShape,c==2?v:armor,c==3?v:vision,material,poses);}
        public Profile material(Material m){return new Profile(limbs,strainCurve,strainShape,armor,vision,m,poses);}
        public VeilFxPoseClip pose(PosePhase phase){return poses.getOrDefault(phase,VeilFxPoseClip.EMPTY);}
        public Profile pose(PosePhase phase,VeilFxPoseClip clip){var copy=new EnumMap<PosePhase,VeilFxPoseClip>(PosePhase.class);copy.putAll(poses);if(clip.keys().isEmpty())copy.remove(phase);else copy.put(phase,clip);return new Profile(limbs,strainCurve,strainShape,armor,vision,material,copy);}
        public float value(int c){return switch(c){case 0->strainCurve;case 1->strainShape;case 2->armor;default->vision;};}
        public float strain(float d){return (float)Math.pow(Math.clamp(d,0,1),strainCurve);}
        public Limb at(int i){return i>=0&&i<limbs.size()?limbs.get(i):Limb.DEFAULT;}
    }
    private static void check(float f,float lo,float hi){if(!Float.isFinite(f)||f<lo||f>hi)throw new IllegalArgumentException("Visual value outside range");}
    public static int variantKey(dev.maxmod.KaguneTechnique.Visual v){return v.enhanced()?200+(v.variant()==dev.maxmod.KaguneTechnique.CLAW?0:3)+v.slot():100+v.variant().ordinal()*3+v.slot();}
    private static dev.maxmod.KaguneTechnique.Visual variant(int key){return key>=100?dev.maxmod.KaguneTechnique.visual(-key):null;}
    public static int count(int key){
        var v=variant(key);
        if(v==null)return KaguneAnatomy.limbs(key);
        return Math.max(v.variant().limbs,KaguneAnatomy.limbs(v.variant().shape.legacyAnatomy(v.variant().stage)));
    }
    public static Profile defaults(int stage){return new Profile(Collections.nCopies(count(stage),Limb.DEFAULT),1,1,1,1);}
    private static Path folder(){return Minecraft.getInstance().gameDirectory.toPath().resolve("config/veilfx");}
    private static Path file(){return folder().resolve("kagune-profiles.json");}
    public static synchronized Profile get(int stage){
        load();
        Profile p=applied.get(stage);if(p!=null)return p;
        var v=variant(stage);
        if(v==null)return defaults(stage);
        var parent=get(v.variant().shape.legacyAnatomy(v.variant().stage));
        var limbs=new ArrayList<Limb>();
        for(int i=0;i<count(stage);i++)limbs.add(parent.at(i));
        return new Profile(limbs,parent.strainCurve(),parent.strainShape(),parent.armor(),parent.vision(),parent.material(),parent.poses());
    }
    public static Profile render(int owner,int stage){
        var preview=KagunePreviewScreen.current(owner);
        if(preview!=null)return preview.profile(stage);
        var draft=dev.maxmod.client.veilfx.VeilFxPhaseProjects.previewForOwner(owner);
        if(draft!=null&&draft.phase().effect==dev.maxmod.MagicNetwork.Effect.KAGUNE_GROUND){
            var v=dev.maxmod.KaguneTechnique.visual(draft.phase().sampleScale);
            if(v!=null)return get(variantKey(v));
        }
        var game=Minecraft.getInstance();
        if(game.level!=null&&game.getSingleplayerServer()!=null){
            var sample=SpellVisuals.kaguneMove(owner,game.level.getGameTime(),0);
            var live=MagicClient.tendrils(owner);
            if(sample!=null&&live!=null&&sample.visual().variant().shape==live.shape()&&sample.visual().variant().stage==live.stage())
                return get(variantKey(sample.visual()));
        }
        return get(stage);
    }
    private static void load(){
        if(loaded)return;loaded=true;
        try{
            if(!Files.exists(file()))return;
            if(!Files.isRegularFile(file(),LinkOption.NOFOLLOW_LINKS)||Files.size(file())>MAX)throw new IllegalArgumentException("Invalid profile file");
            applied=decode(Files.readString(file()));
        }catch(Exception ex){blocked=true;com.mojang.logging.LogUtils.getLogger().warn("Kagune profiles rejected; preserving original",ex);}
    }
    public static Map<Integer,Profile> decode(String json){
        if(json.length()>MAX)throw new IllegalArgumentException("Profile exceeds limit");
        var root=JsonParser.parseString(json).getAsJsonObject();
        int schema=root.get("schema").getAsInt();if(schema!=1&&schema!=2&&schema!=3&&schema!=4&&schema!=5&&schema!=6&&schema!=7&&schema!=8)throw new IllegalArgumentException("Unsupported schema");
        var forms=root.getAsJsonObject("forms");var next=new HashMap<Integer,Profile>();
        if(forms.size()>(schema>=8?47:8))throw new IllegalArgumentException("Too many forms");
        for(var row:forms.entrySet()){
            int stage=Integer.parseInt(row.getKey());
            if((stage<1||stage>8)&&(schema<8||variant(stage)==null)||!Integer.toString(stage).equals(row.getKey()))throw new IllegalArgumentException("Invalid form");
            Profile p=GSON.fromJson(row.getValue(),Profile.class);
            if(p.limbs().size()!=count(stage))throw new IllegalArgumentException("Invalid count");
            next.put(stage,p);
        }
        if(next.isEmpty())throw new IllegalArgumentException("Empty profile");
        return Map.copyOf(next);
    }
    public static Map<Integer,Profile> importDraft()throws java.io.IOException{
        if(!VeilFxClient.studioAllowed())throw new java.io.IOException("Studio unavailable");
        Path path=folder().resolve("imports/kagune-visual-profiles.json");
        if(!Files.isRegularFile(path,LinkOption.NOFOLLOW_LINKS)||Files.size(path)>MAX)throw new java.io.IOException("Missing or oversized import");
        return decode(Files.readString(path));
    }
    static String encode(Map<Integer,Profile> profiles){
        var root=new com.google.gson.JsonObject();root.addProperty("schema",8);root.add("forms",GSON.toJsonTree(new TreeMap<>(profiles)));
        String json=GSON.toJson(root);if(json.length()>MAX)throw new IllegalArgumentException("Profile exceeds limit");return json;
    }
    private static void write(Path path,Map<Integer,Profile> profiles)throws java.io.IOException{
        String json=encode(profiles);
        Files.createDirectories(path.getParent());Path temp=Files.createTempFile(path.getParent(),"kagune-",".tmp");
        try{Files.writeString(temp,json);Files.move(temp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
        finally{Files.deleteIfExists(temp);}
    }
    public static synchronized boolean save(Map<Integer,Profile> drafts){
        if(!VeilFxClient.studioAllowed())return false;load();if(blocked)return false;
        if(drafts.isEmpty())return true;
        try{var next=new HashMap<>(applied);next.putAll(drafts);write(file(),next);applied=Map.copyOf(next);return true;}
        catch(Exception ex){com.mojang.logging.LogUtils.getLogger().warn("Kagune save rejected",ex);return false;}
    }
    static Path exchangeFolder(){return folder();}
    static Map<Integer,Profile> all(Map<Integer,Profile> drafts){
        load();var all=new HashMap<Integer,Profile>(applied);
        for(int i=1;i<=8;i++)all.putIfAbsent(i,get(i));
        all.putAll(drafts);return Map.copyOf(all);
    }
    public static boolean export(Map<Integer,Profile> drafts){
        if(!VeilFxClient.studioAllowed())return false;
        try{var all=all(drafts);
            write(folder().resolve("exports/kagune-visual-profiles.json"),all);return true;}
        catch(Exception ex){com.mojang.logging.LogUtils.getLogger().warn("Kagune export rejected",ex);return false;}
    }
}
