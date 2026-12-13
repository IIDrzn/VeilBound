package dev.maxmod;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Regional weather remains independent of vanilla precipitation and planetary gravity. */
@EventBusSubscriber(modid=MaxMod.ID)
final class SupernaturalWeather {
    private SupernaturalWeather(){}
    private static final Map<ServerLevel,LinkedHashMap<WeatherCycle.Region,WeatherCycle.Event>> PREVIEWS=new WeakHashMap<>();
    private static final Map<ServerPlayer,String> LAST=new WeakHashMap<>();
    private static final String VISUALS="weather_visuals";
    private static final Map<ServerPlayer,Boolean> VISUAL_ACTIVE=new WeakHashMap<>();
    static String dimension(ServerLevel l){
        var id=l.dimension().identifier();
        if(l.dimension()==Level.OVERWORLD)return "overworld";
        return id.getNamespace().equals(MaxMod.ID)?id.getPath():"";
    }
    static long time(ServerLevel l){return l.getGameTime();}
    static WeatherCycle.Event current(ServerLevel l,int x,int z){
        var region=WeatherCycle.Region.at(x,z);
        var map=PREVIEWS.get(l);long now=time(l);
        if(map!=null){
            var event=map.get(region);
            if(event!=null){if(event.phase(now)!=WeatherCycle.Phase.CLEAR)return event;map.remove(region);}
        }
        if(!enabled(l))return null;
        return WeatherCycle.current(l.getSeed(),dimension(l),region,now);
    }
    static WeatherCycle.Event natural(ServerLevel l,int x,int z){return enabled(l)?WeatherCycle.current(l.getSeed(),dimension(l),WeatherCycle.Region.at(x,z),time(l)):null;}
    static boolean enabled(ServerLevel l){return !l.getServer().overworld().getDataStorage().computeIfAbsent(WeatherSettings.TYPE).disabled;}
    static void setEnabled(ServerLevel l,boolean enabled){
        var s=l.getServer().overworld().getDataStorage().computeIfAbsent(WeatherSettings.TYPE);
        s.disabled=!enabled;s.setDirty();
        if(!enabled)PREVIEWS.clear();
    }
    static void preview(ServerPlayer p,WeatherCycle.Kind kind){preview(p,kind,false);}
    static void preview(ServerPlayer p,WeatherCycle.Kind kind,boolean immediate){
        if(!enabled(p.level())||!kind.supports(dimension(p.level())))return;
        var l=p.level();var r=WeatherCycle.Region.at(p.blockPosition().getX(),p.blockPosition().getZ());
        var map=PREVIEWS.computeIfAbsent(l,k->new LinkedHashMap<>());
        if(map.size()>=32&&!map.containsKey(r))map.remove(map.keySet().iterator().next());
        long now=time(l);
        long start=immediate?now-WeatherCycle.FORMATION:now;
        map.put(r,new WeatherCycle.Event(kind,start,start+WeatherCycle.DURATION,r,true));
    }
    static void clear(ServerPlayer p){var map=PREVIEWS.get(p.level());if(map!=null)map.remove(WeatherCycle.Region.at(p.blockPosition().getX(),p.blockPosition().getZ()));}
    static int visualMode(ServerPlayer p){return Math.clamp(ExtrasData.get(p).getIntOr(VISUALS,2),0,2);}
    static void visualMode(ServerPlayer p,int mode){ExtrasData.get(p).putInt(VISUALS,Math.clamp(mode,0,2));}
    static String report(ServerPlayer p){
        var l=p.level();var event=current(l,p.blockPosition().getX(),p.blockPosition().getZ());long now=time(l);
        if(event==null)return enabled(l)?"Regional weather: clear":"Supernatural weather is disabled.";
        return event.kind().label+" | "+event.phase(now).name().toLowerCase(java.util.Locale.ROOT)+" | "+Math.max(1,(event.end()-now+1199)/1200)+" min remaining"+(event.preview()?" | cosmetic preview":" | "+WeatherProfile.of(event.kind()).description());
    }
    static String forecast(ServerPlayer p){
        if(!enabled(p.level()))return "Supernatural weather is disabled.";
        var l=p.level();long now=time(l);var region=WeatherCycle.Region.at(p.blockPosition().getX(),p.blockPosition().getZ());
        WeatherCycle.Event soon=null;
        for(int i=0;i<3;i++){
            var e=WeatherCycle.scheduled(l.getSeed(),dimension(l),region,now+i*WeatherCycle.WINDOW);
            if(e!=null&&e.end()>now){soon=e;break;}
        }
        if(soon==null)return "No supernatural event forecast in this region over the next three schedule windows.";
        return soon.kind().label+" | "+(soon.start()<=now?"active now":"formation in "+((soon.start()-now+1199)/1200)+" min")+" | region X "+region.centerX()+" Z "+region.centerZ();
    }
    static java.util.List<String> survey(ServerPlayer p){
        if(!enabled(p.level()))return java.util.List.of("Supernatural weather is disabled.");
        var l=p.level();long now=time(l);var origin=WeatherCycle.Region.at(p.blockPosition().getX(),p.blockPosition().getZ());
        var found=new java.util.ArrayList<WeatherCycle.Event>();
        for(int dx=-1;dx<=1;dx++)for(int dz=-1;dz<=1;dz++){
            var r=new WeatherCycle.Region(origin.x()+dx,origin.z()+dz);
            if(!l.getWorldBorder().isWithinBounds(new net.minecraft.core.BlockPos(r.centerX(),128,r.centerZ())))continue;
            var e=WeatherCycle.scheduled(l.getSeed(),dimension(l),r,now);
            if(e!=null&&e.end()>now)found.add(e);
        }
        found.sort(java.util.Comparator.comparingLong(e->Math.max(now,e.start())));
        var result=new java.util.ArrayList<String>();
        result.add("Regional survey | current and neighboring regions (3 × 3)");
        for(var e:found){
            var r=e.region();String when=e.start()<=now?e.phase(now).name().toLowerCase(java.util.Locale.ROOT):"forms in "+((e.start()-now+1199)/1200)+" min";
            result.add(e.kind().label+" | "+when+" | X "+r.centerX()+" Z "+r.centerZ());
        }
        if(found.isEmpty())result.add("No upcoming or active natural events in survey range during this window.");
        return java.util.List.copyOf(result);
    }
    @SubscribeEvent static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0)return;
        var l=p.level();var event=p.isAlive()&&!p.isSpectator()?current(l,p.blockPosition().getX(),p.blockPosition().getZ()):null;
        long now=time(l);String key=event==null?"":l.dimension().identifier()+"/"+event.region()+"/"+event.kind()+"/"+event.phase(now);
        String old=LAST.put(p,key);
        if(!key.equals(old)&&(!key.isEmpty()||old!=null&&!old.isEmpty()))p.sendSystemMessage(Component.literal(report(p)),true);
        int mode=visualMode(p);
        boolean exposed=l.canSeeSky(p.blockPosition());
        double strength=event==null||!exposed?0:event.strength(now)*event.region().edge(p.getX(),p.getZ());
        boolean render=event!=null&&mode>0&&strength>.005;
        boolean prior=Boolean.TRUE.equals(VISUAL_ACTIVE.put(p,render));
        if(render||prior)net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,new MagicNetwork.RegionalWeather(
            l.dimension().identifier().toString(),render?event.kind().id():"",render?(float)strength:0,mode));
        if(!render||strength<.025)return;
        int count=Math.max(1,(int)Math.round((mode==1?2:6)*strength));
        var rng=p.getRandom();var center=p.position();
        for(int i=0;i<count;i++){
            double x=center.x+(rng.nextDouble()-.5)*24,z=center.z+(rng.nextDouble()-.5)*24,y=center.y+1+rng.nextDouble()*8;
            int rgb=i%3==0?event.kind().accent:event.kind().color;
            var dust=new DustParticleOptions(rgb,visualMode(p)==1?.65f:1.1f);
            l.sendParticles(p,dust,false,false,x,y,z,1,.05,.1,.05,0);
        }
    }
    /** Existing magical mobs retain ordinary acquisition; natural peak offers only a local spawn opportunity. */
    static int magicMobOdds(Mob mob,MagicMobs.Kind kind){
        if(!(mob.level() instanceof ServerLevel l))return 12;
        var e=natural(l,mob.blockPosition().getX(),mob.blockPosition().getZ());
        if(e==null||e.preview()||e.phase(time(l))!=WeatherCycle.Phase.PEAK||e.region().edge(mob.getX(),mob.getZ())<.75)return 12;
        boolean match=switch(e.kind()){
            case ASHFALL,SOLAR_FLARE->kind==MagicMobs.Kind.CINDER;
            case SPIRITUAL_STORM,GLACIAL_FRONT->kind==MagicMobs.Kind.TIDE;
            case THUNDER_SURGE,SPATIAL_STORM->kind==MagicMobs.Kind.GALE;
            case CURSED_ECLIPSE,BLOOD_MOON,HOLLOW_NIGHT->kind==MagicMobs.Kind.RUNE;
            default->false;
        };
        return match?8:12;
    }
    private static final class WeatherSettings extends net.minecraft.world.level.saveddata.SavedData {
        static final net.minecraft.world.level.saveddata.SavedDataType<WeatherSettings> TYPE=new net.minecraft.world.level.saveddata.SavedDataType<>(MaxMod.id("supernatural_weather"),WeatherSettings::new,net.minecraft.nbt.CompoundTag.CODEC.xmap(WeatherSettings::load,WeatherSettings::save));
        boolean disabled;
        static WeatherSettings load(net.minecraft.nbt.CompoundTag t){var s=new WeatherSettings();s.disabled=t.getBooleanOr("disabled",false);return s;}
        net.minecraft.nbt.CompoundTag save(){var t=new net.minecraft.nbt.CompoundTag();t.putBoolean("disabled",disabled);return t;}
    }
}
