package dev.maxmod;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** Optional persistent field journal; rewards are ordinary materials, never exclusive unlocks. */
final class WeatherResearch {
    private static final String KEY="weather_field_research";
    private WeatherResearch(){}
    static String interact(ServerPlayer p,boolean observe){
        if(!WeatherGameplay.eligible(p))return "Field research requires an awakened survival player outside restricted encounters.";
        var l=p.level();long now=SupernaturalWeather.time(l);
        var e=SupernaturalWeather.natural(l,p.blockPosition().getX(),p.blockPosition().getZ());
        if(e==null||e.phase(now)!=WeatherCycle.Phase.PEAK||e.region().edge(p.getX(),p.getZ())<.75||!WeatherGameplay.exposed(p))return "Field research requires a natural weather peak, open sky and an interior regional location.";
        long window=Math.floorDiv(now,WeatherCycle.WINDOW);
        String key=l.dimension().identifier()+"/"+e.region().x()+"/"+e.region().z()+"/"+e.start()+"/"+e.kind().id();
        var extras=ExtrasData.get(p);var state=extras.getCompoundOrEmpty(KEY);
        if(state.getLongOr("claimed_window",-1)>=window)return "Field research reward already collected this schedule window.";
        boolean same=key.equals(state.getStringOr("event",""));
        int count=same?Math.clamp(state.getIntOr("count",0),0,2):0;
        var profile=WeatherProfile.of(e.kind());
        if(!observe)return e.kind().label+" | Observations "+count+"/3 | "+profile.description()+" | Use /veil weather observe at separated locations.";
        if(same){
            if(now-state.getLongOr("last",0)<400)return "Wait 20 seconds between observations.";
            double dx=p.getX()-state.getDoubleOr("x",p.getX()),dz=p.getZ()-state.getDoubleOr("z",p.getZ());
            if(dx*dx+dz*dz<48*48)return "Move at least 48 horizontal blocks from the previous observation.";
            if(count==2){
                dx=p.getX()-state.getDoubleOr("first_x",p.getX());dz=p.getZ()-state.getDoubleOr("first_z",p.getZ());
                if(dx*dx+dz*dz<48*48)return "Find a third distinct observation location.";
            }
        }
        if(!same){state.putString("event",key);state.putDouble("first_x",p.getX());state.putDouble("first_z",p.getZ());}
        state.putLong("last",now);state.putDouble("x",p.getX());state.putDouble("z",p.getZ());
        if(++count>=3){
            ItemStack reward=new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("minecraft",profile.sample())),2);
            if(reward.isEmpty())return "Research reward unavailable.";
            state.putLong("claimed_window",window);state.putInt("count",0);extras.put(KEY,state);
            if(!p.addItem(reward))p.drop(reward,false);
            p.giveExperiencePoints(12);
            return "Field research complete: "+e.kind().label+". Received two ordinary samples and 12 XP.";
        }
        state.putInt("count",count);extras.put(KEY,state);
        return "Recorded "+e.kind().label+" observation "+count+"/3. Move to another location.";
    }
}
