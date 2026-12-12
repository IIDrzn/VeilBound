package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Independent transient modifiers, never derived from an operator's cosmetic preview. */
@EventBusSubscriber(modid=MaxMod.ID)
final class WeatherGameplay {
    private WeatherGameplay(){}
    static boolean eligible(ServerPlayer p){
        return p.isAlive()&&!p.isCreative()&&!p.isSpectator()&&!ClosedDomains.locked(p)&&!TemporalMagic.locked(p)
            &&!DimensionalGates.simulated(p)&&!CurtainVeils.noMagic(p)&&StarterQuest.allowed(p);
    }
    static boolean exposed(ServerPlayer p){return p.level().canSeeSky(p.blockPosition());}
    @SubscribeEvent static void tick(PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p)||p.tickCount%20!=0)return;
        var l=p.level();
        var natural=eligible(p)&&exposed(p)?SupernaturalWeather.natural(l,p.blockPosition().getX(),p.blockPosition().getZ()):null;
        double strength=natural==null?0:natural.strength(SupernaturalWeather.time(l))*natural.region().edge(p.getX(),p.getZ());
        var profile=natural==null?WeatherProfile.CLEAR:WeatherProfile.of(natural.kind());
        double move=profile.move(),mine=profile.mining(),gravity=profile.gravity();
        if(natural!=null){
            var suit=CelestialArmor.equipped(p);
            boolean divine=suit==CelestialArmor.Set.CELESTIAL;
            if(natural.kind()==WeatherCycle.Kind.GLACIAL_FRONT&&(divine||suit==CelestialArmor.Set.CRYOGENIC||Accessories.wearing(p,Accessories.CRYO_SEAL)))move=0;
            if((natural.kind()==WeatherCycle.Kind.SOLAR_FLARE||natural.kind()==WeatherCycle.Kind.ASHFALL)&&(divine||suit==CelestialArmor.Set.SOLAR_FORGED||Accessories.wearing(p,Accessories.SOLAR_WARD)))mine=0;
            if(divine||suit==CelestialArmor.Set.VOIDWALKER||suit==CelestialArmor.Set.NEUTRON||Accessories.wearing(p,Accessories.GRAVITY_STABILIZER))gravity=0;
        }
        if(p.getAbilities().flying||l.dimension()==SpacePlanets.LEVEL||!p.onGround())gravity=0;
        modifier(p.getAttribute(Attributes.MOVEMENT_SPEED),"movement",move*strength,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        modifier(p.getAttribute(Attributes.BLOCK_BREAK_SPEED),"mining",mine*strength,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        modifier(p.getAttribute(Attributes.GRAVITY),"gravity",gravity*strength,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        modifier(p.getAttribute(Attributes.FALL_DAMAGE_MULTIPLIER),"fall",profile.fall()*strength,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        modifier(p.getAttribute(Attributes.LUCK),"luck",profile.luck()*strength,AttributeModifier.Operation.ADD_VALUE);
    }
    private static void modifier(AttributeInstance attr,String name,double raw,AttributeModifier.Operation operation){
        if(attr==null)return;
        double value=Math.round(raw*100)/100.0;
        var id=MaxMod.id("regional_weather_"+name);
        var old=attr.getModifier(id);
        if(old==null&&value==0||old!=null&&old.amount()==value&&old.operation()==operation)return;
        attr.removeModifier(id);
        if(value!=0)attr.addTransientModifier(new AttributeModifier(id,value,operation));
    }
}
