package dev.maxmod;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Separate controlled Supreme lifecycle. The survival grant stays closed until the arsenal is complete. */
final class TrueVastoLorde {
    static final int ENTRY=HollowAnatomy.SUPREME_ENTRY_TICKS;
    private static final Spell FORM=Spell.TRUE_VASTO_LORDE;
    private static final Spell[] PREREQUISITES={Spell.HOLLOWFICATION,Spell.SUDO_VASTO_LORDE,Spell.CERO,Spell.GRAN_REY_CERO,Spell.SONIDO,Spell.HIERRO};
    private record Session(ServerLevel level,long start,long rise,long end){}
    private static final WeakHashMap<ServerPlayer,Session> FORMS=new WeakHashMap<>();
    private record Still(Vec3 anchor,long since,long lastPulse){}
    private static final WeakHashMap<ServerPlayer,Still> STILL=new WeakHashMap<>();
    private static final WeakHashMap<net.minecraft.world.entity.projectile.Projectile,Long> DEFLECTED=new WeakHashMap<>();
    private static final WeakHashMap<ServerPlayer,java.util.ArrayDeque<Long>> NEGACION_BUDGET=new WeakHashMap<>();
    private static final int NEGACION_WINDOW=20, NEGACION_LIMIT=4;
    private record GuardWindow(ServerLevel level,java.util.UUID attacker,long earliest,long latest){}
    private static final WeakHashMap<ServerPlayer,GuardWindow> GUARD_WINDOWS=new WeakHashMap<>();
    private TrueVastoLorde(){}
    // Only the accepted perfect-guard event can open this transition. It never bypasses recovery.
    static void perfectGuard(ServerPlayer p,net.minecraft.world.entity.LivingEntity attacker){
        if(!active(p)||!AdvancedMagic.canHit(p,attacker))return;
        long now=p.level().getGameTime();GUARD_WINDOWS.put(p,new GuardWindow(p.level(),attacker.getUUID(),now+1,now+16));
    }
    static boolean consumeGuard(ServerPlayer p,net.minecraft.world.entity.LivingEntity target){
        var w=GUARD_WINDOWS.get(p);long now=p.level().getGameTime();
        if(w==null||!active(p)||w.level()!=p.level()||now<w.earliest()||now>w.latest()||!w.attacker().equals(target.getUUID()))return false;
        GUARD_WINDOWS.remove(p);return true;
    }
    static boolean survivalReady(){return false;}
    static boolean unlocked(ServerPlayer p){return Spellbook.data(p).getBooleanOr(FORM.id,false)||p.isCreative()&&Spellbook.data(p).getBooleanOr("true_vasto_preview",false);}
    static boolean eligible(ServerPlayer p){
        if(HeavenlyRestriction.active(p)||Spellbook.data(p).getBooleanOr(FORM.id,false))return false;
        for(Spell s:PREREQUISITES)if(!Spellbook.knows(p,s)||s.disciplineMasteryRank(Spellbook.masteryCredits(p,s))<5)return false;
        return true;
    }
    static void grant(ServerPlayer p){if(survivalReady()&&eligible(p)){Spellbook.data(p).putBoolean(FORM.id,true);Spellbook.sync(p);}}
    static void debugUnlock(ServerPlayer p){if(p.isCreative())Spellbook.data(p).putBoolean("true_vasto_preview",true);}
    static boolean present(ServerPlayer p){Session f=FORMS.get(p);return f!=null&&f.level()==p.level()&&p.level().getGameTime()<f.end();}
    static boolean entering(ServerPlayer p){return present(p)&&p.level().getGameTime()<FORMS.get(p).rise();}
    static boolean active(ServerPlayer p){return present(p)&&!entering(p);}
    static void cast(ServerPlayer p){
        if(present(p)){end(p);return;}
        if(!unlocked(p)||!Spellbook.equipped(p,FORM)||!p.isCreative()&&!survivalReady()||FormRecovery.remaining(p,FORM)>0
                ||p.isPassenger()||p.isFallFlying()||p.isSpectator()||!p.isAlive()||Fullbring.sealed(p)||CurtainVeils.noMagic(p)
                ||HeianSupreme.present(p)||HollowRebirth.active(p)||Dangai.active(p)||Dangai.transforming(p)
                ||BloodMagic.activeSpell(p)==Spell.KAGUNE_DRAGON||HeavenlyRestriction.active(p))return;
        MagicCasting.suppress(p);
        FireProgression.finishInfernal(p);DisciplineAwakening.end(p,null);FightingStyles.clearNativeCombo(p);
        long now=p.level().getGameTime();
        int duration=Spellbook.duration(p,FORM,2400);
        Session f=new Session(p.level(),now,now+ENTRY,now+ENTRY+duration);
        FORMS.put(p,f);FormRecovery.write(p,FORM,ENTRY+duration+Spellbook.cooldown(p,FORM));
        MagicCasting.playPose(p,FORM,MagicNetwork.CastPhase.CHARGE);send(p,f,null);
        p.level().playSound(null,p.blockPosition(),SoundEvents.RESPAWN_ANCHOR_CHARGE,SoundSource.PLAYERS,1.5f,.61f);aura(p,3);
    }
    static void tick(ServerPlayer p){
        Session f=FORMS.get(p);if(f==null)return;
        long now=p.level().getGameTime();
        if(f.level()!=p.level()||now>=f.end()||!p.isAlive()||p.isSpectator()||p.isPassenger()||!unlocked(p)
                ||!p.isCreative()&&!survivalReady()||!Spellbook.equipped(p,FORM)||Fullbring.sealed(p)||CurtainVeils.noMagic(p)
                ||HeianSupreme.present(p)||HollowRebirth.active(p)||Dangai.active(p)||BloodMagic.activeSpell(p)==Spell.KAGUNE_DRAGON){end(p);return;}
        if(now<f.rise()){if((now-f.start())%6==0)aura(p,3);return;}
        if(now==f.rise()){
            MagicCasting.playPose(p,FORM,MagicNetwork.CastPhase.RELEASE);
            HuecoMagic.sense(p);
            Vec3 at=p.position();HollowReiatsu.detail(p,HollowReiatsu.Beat.ABSOLUTE_RISE,at,at.add(0,2,0));
            p.level().playSound(null,p.blockPosition(),SoundEvents.WARDEN_ROAR,SoundSource.PLAYERS,1.4f,.73f);
        }
        if((now-f.rise())%6==0)aura(p,2);
        if((now-f.rise())%10==0)pressure(p);
        idlePressure(p,now);
        if((now-f.rise())%4==0)interfere(p);
    }
    private static void aura(ServerPlayer p,float scale){Vec3 at=p.position();MagicNetwork.effect(p,MagicNetwork.Effect.REBIRTH_AURA,at,at.add(0,p.getBbHeight(),0),scale);}
    private static void idlePressure(ServerPlayer p,long now){
        Vec3 at=p.position();
        Still s=STILL.get(p);
        if(s==null||s.anchor().distanceToSqr(at)>.0225||!p.onGround()){
            STILL.put(p,new Still(at,now,now));return;
        }
        if(now-s.since()>=16&&now-s.lastPulse()>=30){
            HollowReiatsu.detail(p,HollowReiatsu.Beat.ABSOLUTE_IDLE,at,at.add(0,1,0));
            STILL.put(p,new Still(s.anchor(),s.since(),now));
        }
    }
    private static void pressure(ServerPlayer p){
        var targets=p.level().getEntitiesOfClass(Mob.class,p.getBoundingBox().inflate(7),m->m instanceof Enemy&&m.isAlive()
                &&m.distanceToSqr(p)<=49&&AdvancedMagic.canHit(p,m)&&p.hasLineOfSight(m));
        targets.sort(java.util.Comparator.comparingDouble(m->m.distanceToSqr(p)));
        for(int i=0;i<Math.min(12,targets.size());i++){
            Mob m=targets.get(i);Vec3 v=m.getDeltaMovement();m.setDeltaMovement(v.x*.70,v.y,v.z*.70);
            if(m.getMaxHealth()<=12&&m.distanceToSqr(p)<9){
                Vec3 away=m.position().subtract(p.position()).multiply(1,0,1).normalize();
                if(away.lengthSqr()>.1){Vec3 goal=m.position().add(away.scale(3));m.getNavigation().moveTo(goal.x,goal.y,goal.z,.9);}
            }
        }
    }
    /** Supreme Negacion is intrinsic to the controlled form. The old technique stays retired. */
    private static void interfere(ServerPlayer p){
        if(!active(p))return;
        long now=p.level().getGameTime();
        var budget=NEGACION_BUDGET.computeIfAbsent(p,ignored->new java.util.ArrayDeque<>());
        while(!budget.isEmpty()&&now-budget.peekFirst()>=NEGACION_WINDOW)budget.removeFirst();
        int available=Math.min(2,NEGACION_LIMIT-budget.size());
        if(available<=0)return;
        var incoming=p.level().getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,p.getBoundingBox().inflate(3),shot->
                shot.isAlive()&&shot.getOwner() instanceof Mob mob&&mob instanceof Enemy&&AdvancedMagic.canHit(p,mob)
                &&p.hasLineOfSight(shot)&&shot.distanceToSqr(p)<9&&shot.getDeltaMovement().lengthSqr()>.04
                &&shot.getDeltaMovement().dot(p.getBoundingBox().getCenter().subtract(shot.position()))>0
                &&DEFLECTED.getOrDefault(shot,Long.MIN_VALUE)<now-40);
        incoming.sort(java.util.Comparator.comparingDouble(q->q.distanceToSqr(p)));
        for(int i=0;i<Math.min(available,incoming.size());i++){
            var shot=incoming.get(i);Vec3 from=shot.position(),velocity=shot.getDeltaMovement();
            Vec3 away=from.subtract(p.getBoundingBox().getCenter()).normalize();
            Vec3 tangent=velocity.subtract(away.scale(velocity.dot(away)));
            // Remove part of inward momentum, without reflecting a projectile at its owner.
            shot.setDeltaMovement(tangent.scale(.75).add(away.scale(Math.min(.18,velocity.length()*.20))));
            shot.hurtMarked=true;DEFLECTED.put(shot,now);budget.addLast(now);
            HollowReiatsu.detail(p,HollowReiatsu.Beat.ABSOLUTE_DEFLECT,from,from.add(away));
        }
    }
    static void transfer(ServerPlayer p){Session f=FORMS.get(p);if(f!=null&&f.level()!=p.level())end(p);}
    static void end(ServerPlayer p){
        GUARD_WINDOWS.remove(p);NEGACION_BUDGET.remove(p);HollowInstinct.clear(p);STILL.remove(p);
        if(FORMS.remove(p)==null)return;
        if(!UtilityMagic.scanning(p,Spell.PESQUISA))MagicNetwork.sense(p,new int[0]);
        MagicCasting.interruptCast(p);FightingStyles.clearNativeCombo(p);MagicCasting.formEnded(p,FORM);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new MagicNetwork.Rebirth(p.getId(),0,0,false,false,true));
        MagicCasting.playPose(p,FORM,MagicNetwork.CastPhase.CANCEL);
    }
    private static void send(ServerPlayer p,Session f,ServerPlayer watcher){
        var v=new MagicNetwork.Rebirth(p.getId(),f.rise(),f.end(),false,false,true);
        if(watcher==null)PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,v);else PacketDistributor.sendToPlayer(watcher,v);
    }
    static void startTracking(PlayerEvent.StartTracking event){
        if(event.getEntity() instanceof ServerPlayer watcher&&event.getTarget() instanceof ServerPlayer subject){
            Session f=FORMS.get(subject);if(f!=null&&present(subject))send(subject,f,watcher);
        }
    }
    static void logout(PlayerEvent.PlayerLoggedOutEvent event){if(event.getEntity() instanceof ServerPlayer p)end(p);}
}
