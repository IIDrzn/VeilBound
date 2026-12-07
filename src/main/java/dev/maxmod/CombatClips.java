package dev.maxmod;

import com.google.gson.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

/** The shipped JSON is the authoritative server timing source and the client pose source.
 * A client resource-pack override is cosmetic only; server always validates its own bundled data. */
public final class CombatClips {
    public static final String PATH="assets/maxmod/player_animations/veilbound_combat.json";
    public static final String[] BONES={"torso","head","right_arm","left_arm","right_leg","left_leg"};
    private static final Map<String,Clip> BUILTIN=loadBuiltin();
    public record Key(float t,float[] xyz){}
    public record Clip(int ticks,float hit,float damage,String route,int mastery,boolean kick,boolean primary,String reaction,int stun,float lunge,float cancel,float defend,Map<String,List<Key>> channels){
        public float[] sample(String bone,String channel,float progress){
            var keys=channels.get(bone+"/"+channel);if(keys==null||keys.isEmpty())return new float[3];
            float t=Math.clamp(progress,0,1);
            if(t<=keys.getFirst().t())return keys.getFirst().xyz().clone();
            if(t>=keys.getLast().t())return keys.getLast().xyz().clone();
            int i=0;while(i+1<keys.size()-1&&t>keys.get(i+1).t())i++;
            Key a=keys.get(i),b=keys.get(i+1);float u=Math.clamp((t-a.t())/(b.t()-a.t()),0,1);
            u=u*u*(3-2*u);float[] v=new float[3];for(int j=0;j<3;j++)v[j]=a.xyz()[j]+(b.xyz()[j]-a.xyz()[j])*u;return v;
        }
        public int hitTick(int duration){return Math.clamp((int)Math.ceil(duration*hit),1,duration-1);}
        public int comboTick(int duration){return Math.clamp(Math.max(hitTick(duration)+1,(int)Math.ceil(cancel*duration)),2,duration);}
        public int defenseTick(int duration){return Math.clamp(Math.max(hitTick(duration)+2,(int)Math.ceil(defend*duration)),1,duration);}
    }
    private CombatClips(){}
    public static String id(FightingStyle style,int step){return style.id+"_"+(step+1);}
    public static Clip get(FightingStyle style,int step){
        Clip clip=BUILTIN.get(id(style,step));
        if(clip==null)throw new IllegalStateException("Missing built-in combat clip "+id(style,step));return clip;
    }
    public static int count(FightingStyle style){
        int n=0;while(BUILTIN.containsKey(id(style,n)))n++;
        if(n==0)throw new IllegalStateException("No clips for "+style.id);return n;
    }
    public static int[] normal(FightingStyle style){
        return java.util.stream.IntStream.range(0,count(style)).filter(i->get(style,i).route().equals("normal")).toArray();
    }
    public static int route(FightingStyle style,String route){
        for(int i=0;i<count(style);i++)if(get(style,i).route().equals(route))return i;
        return -1;
    }
    public static Map<String,Clip> read(Reader reader){
        var root=JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("animations");
        Map<String,Clip> out=new HashMap<>();
        for(var entry:root.entrySet()){
            var a=entry.getValue().getAsJsonObject();var m=a.getAsJsonObject("veilbound");
            if(m==null)continue;
            float seconds=a.get("animation_length").getAsFloat();int ticks=Math.round(seconds*20);
            float hit=m.get("hit").getAsFloat(),damage=m.get("damage").getAsFloat();
            if(!Float.isFinite(seconds)||ticks<4||ticks>40||!Float.isFinite(hit)||hit<=0||hit>=1||!Float.isFinite(damage)||damage<.1f||damage>2)throw new IllegalArgumentException("Invalid combat metadata "+entry.getKey());
            String reaction=m.has("reaction")?m.get("reaction").getAsString():"light";
            int stun=m.has("stun")?m.get("stun").getAsInt():4;
            float lunge=m.has("lunge")?m.get("lunge").getAsFloat():.4f,cancel=m.has("cancel")?m.get("cancel").getAsFloat():.65f,defend=m.has("defend")?m.get("defend").getAsFloat():.5f;
            if(!Set.of("light","heavy","launcher","air","slam","none").contains(reaction)||stun<0||stun>16
                ||!Float.isFinite(lunge)||lunge<0||lunge>1.5f||!Float.isFinite(cancel)||cancel<hit||cancel>1
                ||!Float.isFinite(defend)||defend<0||defend>1)throw new IllegalArgumentException("Invalid combat flow "+entry.getKey());
            Map<String,List<Key>> tracks=new HashMap<>();
            for(var bone:a.getAsJsonObject("bones").entrySet()){
                var object=bone.getValue().getAsJsonObject();
                for(String channel:new String[]{"rotation","position","bend"}){
                    if(!object.has(channel))continue;var track=object.getAsJsonObject(channel);var keys=new ArrayList<Key>();
                    for(var k:track.entrySet()){
                        float time=Float.parseFloat(k.getKey())/seconds;var value=k.getValue();JsonArray v;
                        if(value.isJsonArray())v=value.getAsJsonArray();else {var o=value.getAsJsonObject();v=o.has("vector")?o.getAsJsonArray("vector"):o.getAsJsonArray("post");}
                        if(v==null||v.size()!=3||!Float.isFinite(time)||time<0||time>1.0001f)throw new IllegalArgumentException("Invalid key "+entry.getKey());
                        float[] xyz=new float[3];for(int i=0;i<3;i++){xyz[i]=v.get(i).getAsFloat();if(!Float.isFinite(xyz[i])||Math.abs(xyz[i])>1440)throw new IllegalArgumentException("Invalid key value "+entry.getKey());}
                        keys.add(new Key(Math.clamp(time,0,1),xyz));
                    }
                    keys.sort(Comparator.comparingDouble(Key::t));for(int i=1;i<keys.size();i++)if(keys.get(i).t()<=keys.get(i-1).t())throw new IllegalArgumentException("Duplicate key "+entry.getKey());
                    tracks.put(bone.getKey()+"/"+channel,List.copyOf(keys));
                }
            }
            out.put(entry.getKey(),new Clip(ticks,hit,damage,m.get("route").getAsString(),m.get("mastery").getAsInt(),m.has("kick")&&m.get("kick").getAsBoolean(),!m.has("primary")||m.get("primary").getAsBoolean(),reaction,stun,lunge,cancel,defend,Map.copyOf(tracks)));
        }
        return Map.copyOf(out);
    }
    private static void validateBuiltin(Map<String,Clip> clips){
        for(String style:new String[]{"unarmed","cursed_energy","ghoul","swordsmanship"}){
            var routes=new HashMap<String,Integer>();int count=0,normal=0;
            for(var entry:clips.entrySet())if(entry.getKey().startsWith(style+"_")){
                count++;var clip=entry.getValue();routes.merge(clip.route(),1,Integer::sum);
                if(clip.route().equals("normal"))normal++;
            }
            if(count<8||normal<2||!clips.containsKey(style+"_1")||!clips.get(style+"_1").route().equals("normal"))
                throw new IllegalArgumentException("Invalid normal combat chain "+style);
            for(int i=1;i<=count;i++)if(!clips.containsKey(style+"_"+i))throw new IllegalArgumentException("Noncontiguous combat clip IDs "+style);
            for(String route:new String[]{"alternate_opener","dodge_counter","aerial","extension","alternate_finisher","signature","launcher","pursuit","air_one","air_two","air_finish"})
                if(routes.getOrDefault(route,0)!=1)throw new IllegalArgumentException("Invalid route "+style+"/"+route);
        }
    }
    private static Map<String,Clip> loadBuiltin(){
        try(var input=CombatClips.class.getClassLoader().getResourceAsStream(PATH)){
            if(input==null)throw new IOException(PATH);
            var clips=read(new InputStreamReader(input,StandardCharsets.UTF_8));
            validateBuiltin(clips);return clips;
        }catch(IOException|RuntimeException ex){throw new IllegalStateException("Invalid built-in combat animation data",ex);}
    }
}
