package dev.maxmod;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/** Natural, bounded encounter variants; never adds extra mobs or changes base loot. */
@EventBusSubscriber(modid=MaxMod.ID)
final class WeatherEncounters {
    private static final String MARK="regional_weather_encounter";
    private static final String WINDOW="weather_encounter_reward_day";
    private static final String NAME="weather_encounter_name";
    private WeatherEncounters(){}
    static String title(WeatherCycle.Kind kind){
        return switch(kind){
            case BLOOD_MOON->"Crimson";case SPIRITUAL_STORM->"Spectral";case CURSED_ECLIPSE->"Eclipsed";
            case SPATIAL_STORM->"Rift-touched";case GLACIAL_FRONT->"Frostbound";case SOLAR_FLARE->"Sunscorched";
            case THUNDER_SURGE->"Charged";case GRAVITY_STORM->"Gravity-bound";case TEMPORAL_ANOMALY->"Time-touched";
            case HOLLOW_NIGHT->"Hollow-touched";case DIVINE_AURORA->"Auroral";case ASHFALL->"Ashen";
            case METEOR_SHOWER->"Meteor-touched";case VEIL_COLLAPSE->"Veil-torn";case COSMIC_AURORA->"Cosmic";
            case DIMENSIONAL_FRACTURE->"Fractured";
        };
    }
    private static boolean matches(Mob mob,WeatherCycle.Kind kind){
        if(mob instanceof PlanetCreature m){
            if(m.kind().boss())return false;
            return switch(kind){
                case SPIRITUAL_STORM,DIVINE_AURORA,DIMENSIONAL_FRACTURE,TEMPORAL_ANOMALY->m.kind().role==PlanetCreature.Role.CHANNELER;
                case ASHFALL,SOLAR_FLARE,GLACIAL_FRONT,GRAVITY_STORM->m.kind().role==PlanetCreature.Role.BRUISER||m.kind().role==PlanetCreature.Role.GUARDIAN;
                case THUNDER_SURGE,METEOR_SHOWER->m.kind().role==PlanetCreature.Role.SCOUT||m.kind().role==PlanetCreature.Role.GUARDIAN;
                default->false;
            };
        }
        if(mob instanceof HollowMob m)return (kind==WeatherCycle.Kind.HOLLOW_NIGHT&&m.kind()==HollowMob.Kind.MASKED)
            ||(kind==WeatherCycle.Kind.SPIRITUAL_STORM&&m.kind()==HollowMob.Kind.SCOUT);
        var type=mob.getType();
        return switch(kind){
            case BLOOD_MOON,ASHFALL,SOLAR_FLARE->type==EntityTypes.ZOMBIE;
            case SPIRITUAL_STORM,GLACIAL_FRONT->type==EntityTypes.DROWNED||type==EntityTypes.STRAY;
            case CURSED_ECLIPSE,HOLLOW_NIGHT,VEIL_COLLAPSE->type==EntityTypes.SKELETON;
            case SPATIAL_STORM,DIMENSIONAL_FRACTURE,TEMPORAL_ANOMALY->type==EntityTypes.ENDERMAN;
            case THUNDER_SURGE,GRAVITY_STORM->type==EntityTypes.SPIDER;
            case DIVINE_AURORA,COSMIC_AURORA,METEOR_SHOWER->type==EntityTypes.SKELETON||type==EntityTypes.ZOMBIE;
        };
    }
    private static WeatherCycle.Event active(Mob mob,ServerLevel l){
        var e=SupernaturalWeather.natural(l,mob.blockPosition().getX(),mob.blockPosition().getZ());
        return e!=null&&e.phase(SupernaturalWeather.time(l))==WeatherCycle.Phase.PEAK&&e.region().edge(mob.getX(),mob.getZ())>=.75?e:null;
    }
    private static String key(ServerLevel l,WeatherCycle.Event e){
        return l.dimension().identifier()+"/"+e.region().x()+"/"+e.region().z()+"/"+e.start()+"/"+e.kind().id();
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) static void spawn(FinalizeSpawnEvent event){
        Mob mob=event.getEntity();
        if(event.isSpawnCancelled()||event.getSpawnType()!=EntitySpawnReason.NATURAL||!(mob.level() instanceof ServerLevel l))return;
        var e=active(mob,l);
        if(e==null||!matches(mob,e.kind())||mob.getRandom().nextInt(5)!=0||!l.canSeeSky(mob.blockPosition()))return;
        if(!l.getEntitiesOfClass(Mob.class,mob.getBoundingBox().inflate(64),m->m.getPersistentData().contains(MARK)).isEmpty())return;
        var data=mob.getPersistentData();
        data.putString(MARK,key(l,e));
        if(!mob.hasCustomName()){
            String name=title(e.kind())+" "+mob.getName().getString();
            data.putString(NAME,name);mob.setCustomName(Component.literal(name));
        }
        var hp=mob.getAttribute(Attributes.MAX_HEALTH);
        if(hp!=null){hp.addOrReplacePermanentModifier(new AttributeModifier(MaxMod.id("weather_encounter_health"),.10,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));mob.setHealth(mob.getMaxHealth());}
    }
    private static void clear(Mob m){
        var data=m.getPersistentData();
        if(m.hasCustomName()&&m.getCustomName().getString().equals(data.getStringOr(NAME,"")))m.setCustomName(null);
        data.remove(NAME);data.remove(MARK);
        var hp=m.getAttribute(Attributes.MAX_HEALTH);
        if(hp!=null){hp.removeModifier(MaxMod.id("weather_encounter_health"));if(m.getHealth()>m.getMaxHealth())m.setHealth(m.getMaxHealth());}
    }
    @SubscribeEvent static void tick(EntityTickEvent.Post event){
        if(!(event.getEntity() instanceof Mob m)||!(m.level() instanceof ServerLevel l)||!m.isAlive()||m.tickCount%40!=0||!m.getPersistentData().contains(MARK))return;
        var e=active(m,l);
        if(e==null||!key(l,e).equals(m.getPersistentData().getStringOr(MARK,""))){clear(m);return;}
        var pos=m.getBoundingBox().getCenter();
        for(var p:l.players())if(SupernaturalWeather.visualMode(p)>0&&p.position().distanceToSqr(pos)<48*48)
            l.sendParticles(p,new DustParticleOptions(e.kind().accent,.9f),false,false,pos.x,pos.y,pos.z,SupernaturalWeather.visualMode(p)==1?1:3,.35,.4,.35,0);
    }
    @SubscribeEvent(priority=EventPriority.LOWEST) static void drops(LivingDropsEvent event){
        if(event.isCanceled()||!(event.getEntity() instanceof Mob m)||!(m.level() instanceof ServerLevel l)
            ||!(event.getSource().getEntity() instanceof ServerPlayer p)||!WeatherGameplay.eligible(p)
            ||p.level()!=l||!l.getGameRules().get(GameRules.ENTITY_DROPS)||!m.getPersistentData().contains(MARK))return;
        var e=active(m,l);
        if(e==null||!key(l,e).equals(m.getPersistentData().getStringOr(MARK,"")))return;
        long day=Math.floorDiv(l.getServer().overworld().getGameTime(),24000);
        var extras=ExtrasData.get(p);
        if(extras.getLongOr(WINDOW,-1)>=day)return;
        var reward=new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("minecraft",WeatherProfile.of(e.kind()).sample())));
        if(reward.isEmpty())return;
        extras.putLong(WINDOW,day);
        var pos=m.position();var item=new ItemEntity(l,pos.x,pos.y,pos.z,reward);item.setDefaultPickUpDelay();event.getDrops().add(item);
        p.sendSystemMessage(Component.literal(e.kind().label+" encounter: recovered an ordinary weather sample."),true);
    }
}
