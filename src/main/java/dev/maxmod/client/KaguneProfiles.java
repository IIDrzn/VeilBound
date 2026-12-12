package dev.maxmod.client;

import com.google.gson.Gson;
import com.google.gson.JsonParser;
import dev.maxmod.KaguneAnatomy;
import dev.maxmod.client.veilfx.VeilFxClient;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;

/** Local visual-only profile store. Bounded, immutable and atomically applied. */
public final class KaguneProfiles {
    private KaguneProfiles(){}
    private static final Gson GSON=new Gson();
    private static final int MAX=131072;
    private static Map<Integer,Profile> applied=Map.of();
    private static boolean loaded,blocked;
    public record Limb(float length,float width,float spread,float lift,float delay){
        public static final Limb DEFAULT=new Limb(1,1,1,0,0);
        public Limb{
            check(length,.5f,1.8f);check(width,.45f,1.8f);check(spread,.5f,1.8f);
            check(lift,-.35f,.35f);check(delay,-5,5);
        }
        public Limb change(int channel,float v){
            return new Limb(channel==0?v:length,channel==1?v:width,channel==2?v:spread,channel==3?v:lift,channel==4?v:delay);
        }
        public float value(int c){return switch(c){case 0->length;case 1->width;case 2->spread;case 3->lift;default->delay;};}
    }
    public record Profile(List<Limb> limbs,float strainCurve,float strainShape,float armor,float vision){
        public Profile{
            limbs=List.copyOf(limbs);if(limbs.isEmpty()||limbs.size()>8)throw new IllegalArgumentException("Invalid appendage count");
            check(strainCurve,.5f,2);check(strainShape,0,1.5f);check(armor,0,1.5f);check(vision,0,1);
        }
        public Profile limb(int i,Limb l){var copy=new ArrayList<>(limbs);copy.set(i,l);return new Profile(copy,strainCurve,strainShape,armor,vision);}
        public Profile change(int c,float v){return new Profile(limbs,c==0?v:strainCurve,c==1?v:strainShape,c==2?v:armor,c==3?v:vision);}
        public float value(int c){return switch(c){case 0->strainCurve;case 1->strainShape;case 2->armor;default->vision;};}
        public float strain(float d){return (float)Math.pow(Math.clamp(d,0,1),strainCurve);}
        public Limb at(int i){return i>=0&&i<limbs.size()?limbs.get(i):Limb.DEFAULT;}
    }
    private static void check(float f,float lo,float hi){if(!Float.isFinite(f)||f<lo||f>hi)throw new IllegalArgumentException("Visual value outside range");}
    public static Profile defaults(int stage){return new Profile(Collections.nCopies(KaguneAnatomy.limbs(stage),Limb.DEFAULT),1,1,1,1);}
    private static Path folder(){return Minecraft.getInstance().gameDirectory.toPath().resolve("config/veilfx");}
    private static Path file(){return folder().resolve("kagune-profiles.json");}
    public static synchronized Profile get(int stage){
        load();return applied.getOrDefault(stage,defaults(stage));
    }
    public static Profile render(int owner,int stage){
        var preview=KagunePreviewScreen.current(owner);
        return preview==null?get(stage):preview.profile(stage);
    }
    private static void load(){
        if(loaded)return;loaded=true;
        try{
            if(!Files.exists(file()))return;
            if(!Files.isRegularFile(file(),LinkOption.NOFOLLOW_LINKS)||Files.size(file())>MAX)throw new IllegalArgumentException("Invalid profile file");
            var root=JsonParser.parseString(Files.readString(file())).getAsJsonObject();
            if(root.get("schema").getAsInt()!=1)throw new IllegalArgumentException("Unsupported schema");
            var forms=root.getAsJsonObject("forms");var next=new HashMap<Integer,Profile>();
            for(var row:forms.entrySet()){
                int stage=Integer.parseInt(row.getKey());
                if(stage<1||stage>8)throw new IllegalArgumentException("Invalid form");
                Profile p=GSON.fromJson(row.getValue(),Profile.class);
                if(p.limbs().size()!=KaguneAnatomy.limbs(stage))throw new IllegalArgumentException("Invalid count");
                next.put(stage,p);
            }
            applied=Map.copyOf(next);
        }catch(Exception ex){blocked=true;com.mojang.logging.LogUtils.getLogger().warn("Kagune profiles rejected; preserving original",ex);}
    }
    private static void write(Path path,Map<Integer,Profile> profiles)throws java.io.IOException{
        var root=new com.google.gson.JsonObject();root.addProperty("schema",1);root.add("forms",GSON.toJsonTree(new TreeMap<>(profiles)));
        String json=GSON.toJson(root);if(json.length()>MAX)throw new java.io.IOException("Profile exceeds limit");
        Files.createDirectories(path.getParent());Path temp=Files.createTempFile(path.getParent(),"kagune-",".tmp");
        try{Files.writeString(temp,json);Files.move(temp,path,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
        finally{Files.deleteIfExists(temp);}
    }
    public static synchronized boolean save(Map<Integer,Profile> drafts){
        if(!VeilFxClient.studioAllowed())return false;load();if(blocked)return false;
        try{var next=new HashMap<>(applied);next.putAll(drafts);write(file(),next);applied=Map.copyOf(next);return true;}
        catch(Exception ex){com.mojang.logging.LogUtils.getLogger().warn("Kagune save rejected",ex);return false;}
    }
    public static boolean export(Map<Integer,Profile> drafts){
        if(!VeilFxClient.studioAllowed())return false;
        try{var all=new HashMap<Integer,Profile>();for(int i=1;i<=8;i++)all.put(i,drafts.getOrDefault(i,get(i)));
            write(folder().resolve("exports/kagune-visual-profiles.json"),all);return true;}
        catch(Exception ex){com.mojang.logging.LogUtils.getLogger().warn("Kagune export rejected",ex);return false;}
    }
}
