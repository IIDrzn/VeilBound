package dev.maxmod;

import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Server-side, one-use links between accepted actions in controlled True Vasto only. */
public final class HollowInstinct {
    public enum Link { NONE, MELEE_STEP, AIR_STEP, STEP_MELEE, STEP_BALA, STEP_CERO, DOBLE_GRAN, MELEE_CAST }
    private enum Action { MELEE, SONIDO, DOBLE }
    private record Window(ServerLevel level,Action action,long at,UUID target,boolean aerial,boolean meleeStep){}
    private static final class State {
        Window window;
        long lastMelee=Long.MIN_VALUE;
        UUID target;
        int count;
    }
    private static final WeakHashMap<ServerPlayer,State> STATES=new WeakHashMap<>();
    private HollowInstinct(){}
    public static boolean validTime(long now,long confirmed,int ticks){
        return now>confirmed&&now-confirmed<=ticks;
    }
    public static int chargeTicks(int base,Link link){
        if(base<=1)return base;
        double factor=switch(link){case STEP_CERO,DOBLE_GRAN->.75;case MELEE_CAST->.85;default->1;};
        return Math.max(1,(int)Math.ceil(base*factor));
    }
    private static State state(ServerPlayer p){
        return STATES.computeIfAbsent(p,ignored->new State());
    }
    private static Window current(ServerPlayer p,State s){
        var w=s.window;
        if(w==null||!TrueVastoLorde.active(p)||w.level()!=p.level()
                ||!validTime(p.level().getGameTime(),w.at(),w.action()==Action.DOBLE?24:18))return null;
        return w;
    }
    static void clear(ServerPlayer p){STATES.remove(p);}
    static void cancelWindow(ServerPlayer p){var s=STATES.get(p);if(s!=null)s.window=null;}
    static void melee(ServerPlayer p,LivingEntity target){
        if(!TrueVastoLorde.active(p)||!AdvancedMagic.canHit(p,target))return;
        var s=state(p);long now=p.level().getGameTime();
        if(s.lastMelee==now)return; // sweep victims cannot multiply the chain
        var prior=current(p,s);
        if(prior!=null&&prior.action()==Action.SONIDO&&prior.meleeStep()&&target.getUUID().equals(prior.target()))
            cue(p,HollowReiatsu.Beat.INSTINCT_STEP_MELEE,p.getEyePosition().add(0,-.45,0),target.getBoundingBox().getCenter());
        if(s.lastMelee==Long.MIN_VALUE||now-s.lastMelee>34||!target.getUUID().equals(s.target))s.count=0;
        s.lastMelee=now;s.target=target.getUUID();s.count=s.count%3+1;
        HollowReiatsu.melee(p,true,s.count);
        Vec3 contact=target.getBoundingBox().getCenter();
        HollowReiatsu.detail(p,HollowReiatsu.Beat.ABSOLUTE_MELEE,contact,contact.add(p.getLookAngle()));
        if(s.count==3){
            Vec3 at=target.getBoundingBox().getCenter();
            cue(p,HollowReiatsu.Beat.INSTINCT_FINISHER,at,at.add(p.getLookAngle()));
        }
        s.window=new Window(p.level(),Action.MELEE,now,s.target,!p.onGround(),false);
    }
    static void sonido(ServerPlayer p,Vec3 start,Vec3 end){
        if(!TrueVastoLorde.active(p))return;
        var s=state(p);var prior=current(p,s);boolean chained=prior!=null&&prior.action()==Action.MELEE;
        if(chained)cue(p,prior.aerial()?HollowReiatsu.Beat.INSTINCT_AIR_STEP:HollowReiatsu.Beat.INSTINCT_MELEE_STEP,start,end);
        s.window=new Window(p.level(),Action.SONIDO,p.level().getGameTime(),chained?prior.target():null,false,chained);
    }
    static void dobleFinished(ServerPlayer p,boolean landed){
        if(!TrueVastoLorde.active(p))return;
        var s=state(p);
        s.window=landed?new Window(p.level(),Action.DOBLE,p.level().getGameTime(),null,false,false):null;
    }
    /** Call only after existing equipment, cooldown and cast acceptance checks. */
    static Link cast(ServerPlayer p,Spell spell){
        if(!TrueVastoLorde.active(p))return Link.NONE;
        var s=state(p);var prior=current(p,s);s.window=null;
        if(prior==null)return Link.NONE;
        Link link=switch(prior.action()){
            case SONIDO->spell==Spell.BALA?Link.STEP_BALA:spell==Spell.CERO?Link.STEP_CERO:Link.NONE;
            case DOBLE->spell==Spell.GRAN_REY_CERO?Link.DOBLE_GRAN:Link.NONE;
            case MELEE->switch(spell){case BALA,CERO,GRAN_REY_CERO,CERO_DOBLE->Link.MELEE_CAST;default->Link.NONE;};
        };
        var beat=switch(link){
            case STEP_BALA->HollowReiatsu.Beat.INSTINCT_STEP_BALA;
            case STEP_CERO->HollowReiatsu.Beat.INSTINCT_STEP_CERO;
            case DOBLE_GRAN->HollowReiatsu.Beat.INSTINCT_DOBLE_GRAN;
            case MELEE_CAST->HollowReiatsu.Beat.INSTINCT_MELEE_CAST;
            default->null;
        };
        if(beat!=null){Vec3 at=p.getEyePosition().add(0,-.4,0);cue(p,beat,at,at.add(p.getLookAngle()));}
        return link;
    }
    private static void cue(ServerPlayer p,HollowReiatsu.Beat beat,Vec3 from,Vec3 to){HollowReiatsu.detail(p,beat,from,to);}
}
