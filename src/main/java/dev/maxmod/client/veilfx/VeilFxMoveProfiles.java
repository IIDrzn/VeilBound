package dev.maxmod.client.veilfx;

import dev.maxmod.MagicNetwork;
import dev.maxmod.Spell;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.EnumMap;
import java.util.List;
import java.util.Properties;

/** Local visual-only overrides. Stable phase keys; no packet, spell cast or gameplay mutation. */
public final class VeilFxMoveProfiles {
    private VeilFxMoveProfiles(){}
    public enum Phase {
        SSJ(Spell.SUPER_SAIYAN,"Aura",MagicNetwork.Effect.SAIYAN_AURA,1,40,true),
        SSJ_CHARGE(Spell.SUPER_SAIYAN,"Charging aura",MagicNetwork.Effect.SAIYAN_CHARGE,1,40,true),
        LSSJ(Spell.LEGENDARY_SUPER_SAIYAN,"Aura",MagicNetwork.Effect.LEGENDARY_AURA,2,40,true),
        INSTINCT(Spell.ULTRA_INSTINCT,"Aura",MagicNetwork.Effect.INSTINCT_AURA,1,40,true),
        ROSE(Spell.SUPER_SAIYAN_ROSE,"World aura",MagicNetwork.Effect.ROSE_AURA,1,40,true),
        FIST_COATING(Spell.DIVERGENT_FIST,"Hand coating",MagicNetwork.Effect.DIVERGENT_HANDS,1,60,false),
        FIST_INITIAL(Spell.DIVERGENT_FIST,"Initial contact",MagicNetwork.Effect.DIVERGENT_HIT,.7f,5,false),
        FIST_PENDING(Spell.DIVERGENT_FIST,"Pending energy",MagicNetwork.Effect.DIVERGENT_HIT,25,15,false),
        FIST_DELAYED(Spell.DIVERGENT_FIST,"Second impact",MagicNetwork.Effect.DIVERGENT_HIT,1.4f,15,false),
        FIST_CRIMSON(Spell.DIVERGENT_FIST,"Crimson impact",MagicNetwork.Effect.DIVERGENT_HIT,-1.4f,16,false);
        public final Spell spell;public final String label;public final MagicNetwork.Effect effect;
        public final float sampleScale;public final int duration;public final boolean aura;
        Phase(Spell spell,String label,MagicNetwork.Effect effect,float sampleScale,int duration,boolean aura){
            this.spell=spell;this.label=label;this.effect=effect;this.sampleScale=sampleScale;this.duration=duration;this.aura=aura;
        }
    }
    public record Style(double width,double height,double opacity){
        public static final Style DEFAULT=new Style(1,1,1);
        public Style {
            if(!Double.isFinite(width)||!Double.isFinite(height)||!Double.isFinite(opacity)||
                width<.5||width>2||height<.5||height>2||opacity<0||opacity>1)throw new IllegalArgumentException("Invalid visual profile");
        }
        public Vec3 point(Vec3 point,Vec3 origin){
            if(width==1&&height==1)return point;
            Vec3 d=point.subtract(origin);
            return origin.add(d.x*width,d.y*height,d.z*width);
        }
    }
    public record Preview(MagicNetwork.Visual visual,Style style,float age,int duration,boolean aura){}
    private static volatile java.util.Map<Phase,Style> saved=java.util.Map.of();
    private static volatile Preview preview;
    private static boolean loaded;
    public static List<Phase> phases(Spell spell){return java.util.Arrays.stream(Phase.values()).filter(p->p.spell==spell).toList();}
    public static Phase phase(MagicNetwork.Visual v){
        for(Phase p:Phase.values()){
            if(v.effect()!=p.effect)continue;
            if(v.effect()!=MagicNetwork.Effect.DIVERGENT_HIT)return p;
            float s=v.scale();
            return s==0?null:s<0?Phase.FIST_CRIMSON:s>=10?Phase.FIST_PENDING:s<1?Phase.FIST_INITIAL:Phase.FIST_DELAYED;
        }
        return null;
    }
    private static Path file(){return Minecraft.getInstance().gameDirectory.toPath().resolve("config/veilfx-move-visuals.properties");}
    private static synchronized void load(){
        if(loaded)return;loaded=true;
        var next=new EnumMap<Phase,Style>(Phase.class);var props=new Properties();
        try{
            if(!Files.exists(file()))return;
            if(Files.size(file())>65536)throw new IOException("Oversized visual profiles");
            try(var reader=Files.newBufferedReader(file())){props.load(reader);}
            for(Phase p:Phase.values()){
                String raw=props.getProperty(p.name());if(raw==null)continue;
                String[] values=raw.split(",",-1);if(values.length!=3)continue;
                try{next.put(p,new Style(Double.parseDouble(values[0]),Double.parseDouble(values[1]),Double.parseDouble(values[2])));}
                catch(IllegalArgumentException ignored){}
            }
            saved=java.util.Map.copyOf(next);
        }catch(IOException|RuntimeException ex){LogUtils.getLogger().warn("VeilFX visual profiles could not load",ex);}
    }
    public static Style saved(Phase phase){load();return saved.getOrDefault(phase,Style.DEFAULT);}
    public static boolean save(Phase phase,Style style){
        if(!VeilFxClient.studioAllowed())return false;
        load();var next=new EnumMap<Phase,Style>(Phase.class);next.putAll(saved);
        if(style.equals(Style.DEFAULT))next.remove(phase);else next.put(phase,style);
        Path temp=null;
        try{
            var file=file();Files.createDirectories(file.getParent());
            var props=new Properties();next.forEach((key,value)->props.setProperty(key.name(),value.width+","+value.height+","+value.opacity));
            temp=Files.createTempFile(file.getParent(),"veilfx-moves-",".tmp");
            try(var writer=Files.newBufferedWriter(temp)){props.store(writer,"VeilFX local visual profiles — no gameplay settings");}
            Files.move(temp,file,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);
            saved=java.util.Map.copyOf(next);return true;
        }catch(IOException|RuntimeException ex){LogUtils.getLogger().warn("VeilFX visual profile save failed",ex);return false;}
        finally{if(temp!=null)try{Files.deleteIfExists(temp);}catch(IOException ignored){}}
    }
    public static Style style(MagicNetwork.Visual v){
        Preview sample=preview;
        if(sample!=null&&v==sample.visual)return sample.style;
        // Saved customization is local single-player only; multiplayer preserves the server's ordinary appearance.
        if(Minecraft.getInstance().getSingleplayerServer()==null)return Style.DEFAULT;
        Phase phase=phase(v);return phase==null?Style.DEFAULT:saved(phase);
    }
    public static void sample(Phase phase,Style draft,float age){
        if(!VeilFxClient.studioAllowed()||phase==null){clear();return;}
        var p=Minecraft.getInstance().player;
        Vec3 aim=p.getLookAngle();
        Vec3 facing=Vec3.directionFromRotation(0,p.getYRot());
        Vec3 feet=p.position();
        Vec3 start=phase.aura?feet:feet.add(0,p.getBbHeight()*.67,0).add(facing.scale(.72));
        Vec3 end=phase.aura?start.add(0,2.8,0):start.add(facing);
        var visual=new MagicNetwork.Visual(phase.effect,start,end,-1,phase.sampleScale);
        preview=new Preview(visual,draft,Math.clamp(age,0,phase.duration-.01f),phase.duration,phase.aura);
    }
    public static Preview preview(){
        Preview sample=preview;
        return VeilFxClient.studioAllowed()&&sample!=null&&sample.visual.effect()!=MagicNetwork.Effect.DIVERGENT_HANDS?sample:null;
    }
    public static boolean handPreview(int owner){
        var game=Minecraft.getInstance();var sample=preview;
        return VeilFxClient.studioAllowed()&&game.player.getId()==owner&&sample!=null&&sample.visual.effect()==MagicNetwork.Effect.DIVERGENT_HANDS;
    }
    public static Style handStyle(int owner){
        if(handPreview(owner)){var sample=preview;if(sample!=null)return sample.style;}
        return Minecraft.getInstance().getSingleplayerServer()!=null?saved(Phase.FIST_COATING):Style.DEFAULT;
    }
    public static float handAge(int owner,float fallback){var sample=preview;return handPreview(owner)&&sample!=null?sample.age:fallback;}
    public static void clear(){preview=null;}
}
