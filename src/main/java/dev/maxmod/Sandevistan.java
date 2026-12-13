package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Relative time dilation, not a global server tick-rate change. */
@EventBusSubscriber(modid=MaxMod.ID)
public final class Sandevistan {
    public static final int DURATION=SandevistanTiming.DURATION, RADIUS=32, DIVISOR=SandevistanTiming.DIVISOR;
    private static final String READY="VeilAccessory_SandevistanReady";
    private static final net.minecraft.resources.Identifier SLOW=MaxMod.id("sandevistan_slow");
    private record Active(ServerLevel level,long end){}
    private static final Map<ServerPlayer,Active> ACTIVE=new WeakHashMap<>();
    private static final Map<ServerPlayer,Boolean> ABOVE=new WeakHashMap<>();
    private static final Map<ServerPlayer,Float> BEFORE_DAMAGE=new WeakHashMap<>();
    private Sandevistan(){}

    private static long now(ServerPlayer p){return p.level().getServer().overworld().getGameTime();}
    private static boolean eligible(ServerPlayer p){
        return p.isAlive()&&!p.isSpectator()&&Accessories.wearing(p,Accessories.SANDEVISTAN)
                &&!Fullbring.sealed(p)&&!CurtainVeils.noMagic(p)&&!TemporalMagic.locked(p)&&!ClosedDomains.locked(p);
    }
    private static boolean above(ServerPlayer p){return p.getHealth()>p.getMaxHealth()*.5f;}
    private static void activate(ServerPlayer p){
        if(!eligible(p)||ACTIVE.containsKey(p))return;
        var data=p.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        if(data.getLongOr(READY,0)>now(p))return;
        long start=now(p);
        data.putLong(READY,SandevistanTiming.readyAt(start,AccessoryBalance.unique(AccessoryBalance.Unique.SANDEVISTAN_COOLDOWN)));
        p.getPersistentData().put("PlayerPersisted",data);
        ACTIVE.put(p,new Active(p.level(),start+DURATION));
        Accessories.syncSandevistan(p,true);
        // Original temporary vanilla cue; supplied reference recording contains silence.
        p.playSound(net.minecraft.sounds.SoundEvents.RESPAWN_ANCHOR_CHARGE,.75f,1.35f);
        p.playSound(net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,.42f,1.65f);
    }
    private static boolean valid(ServerPlayer p,Active a){
        return a!=null&&p.level()==a.level()&&now(p)<a.end()&&eligible(p);
    }
    private static void stop(ServerPlayer p){
        ACTIVE.remove(p);
        Accessories.syncSandevistan(p,false);
    }
    @SubscribeEvent
    public static void beforeDamage(LivingDamageEvent.Pre e){
        if(e.getEntity() instanceof ServerPlayer p){if(eligible(p))BEFORE_DAMAGE.put(p,p.getHealth());else BEFORE_DAMAGE.remove(p);}
    }
    @SubscribeEvent
    public static void afterDamage(LivingDamageEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        Float before=BEFORE_DAMAGE.remove(p);
        if(before!=null&&SandevistanTiming.crossed(before,p.getHealth(),p.getMaxHealth()))activate(p);
        ABOVE.put(p,above(p));
    }
    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e){
        if(!(e.getEntity() instanceof ServerPlayer p))return;
        if(!eligible(p)){stop(p);ABOVE.remove(p);modifier(p,p.isAlive()&&!p.isSpectator()&&!Speedster.exempt(p)&&(inside(p.level(),p.position())||Speedster.slows(p.level(),p.position())));return;}
        if(!valid(p,ACTIVE.get(p)))stop(p);
        boolean above=above(p);
        if(Boolean.TRUE.equals(ABOVE.put(p,above))&&!above)activate(p);
        modifier(p,!valid(p,ACTIVE.get(p))&&!Speedster.exempt(p)&&(inside(p.level(),p.position())||Speedster.slows(p.level(),p.position())));
    }
    @SubscribeEvent
    public static void logout(PlayerEvent.PlayerLoggedOutEvent e){
        if(e.getEntity() instanceof ServerPlayer p){stop(p);ABOVE.remove(p);BEFORE_DAMAGE.remove(p);modifier(p,false);}
    }
    private static boolean inside(ServerLevel level,Vec3 at){
        for(var entry:ACTIVE.entrySet()){
            var p=entry.getKey();var a=entry.getValue();
            if(p!=null&&a.level()==level&&valid(p,a)&&p.position().distanceToSqr(at)<=RADIUS*RADIUS)return true;
        }
        return false;
    }
    public static boolean skipEntity(Entity e){
        if(!(e.level() instanceof ServerLevel level)||e instanceof Player||e.isPassenger()||e.isVehicle()||e.isRemoved())return false;
        return level.getGameTime()%DIVISOR!=0&&(inside(level,e.position())||Speedster.slows(level,e.position()));
    }
    public static int blockDelay(ServerLevel level,BlockPos pos){
        int delay=SandevistanTiming.delay(level.getGameTime());
        return delay!=0&&(inside(level,Vec3.atCenterOf(pos))||Speedster.slows(level,Vec3.atCenterOf(pos)))?delay:0;
    }
    private static void modifier(ServerPlayer p,boolean apply){
        for(var attr:java.util.List.of(Attributes.MOVEMENT_SPEED,Attributes.ATTACK_SPEED)){
            var instance=p.getAttribute(attr);
            if(instance==null)continue;
            if(apply)instance.addOrUpdateTransientModifier(new AttributeModifier(SLOW,-.75,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            else instance.removeModifier(SLOW);
        }
    }
}
