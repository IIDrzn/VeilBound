package dev.maxmod;

import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** First Supreme form. Stable spell ID, existing form slot, persistent unlock and recovery.
 * Active transformation is intentionally not resumed on reconnect or death. */
final class HeianSupreme {
    static final int ENTRY=160,DURATION=2400,RECOVERY=36000;
    private static final String READY="heian_ready", TEST="heian_test_unlock";
    private record Form(ServerLevel level,long start,long end,double originY){}
    private record Chant(ServerLevel level,long end,int charges,Spell focus){}
    static final int CHANT_WINDOW=240, CHANT_RECOVERY=600;
    static final float CHANT_POWER=1.35f,FOCUSED_POWER=1.60f;
    private static final WeakHashMap<ServerPlayer,Long> CHANT_READY=new WeakHashMap<>();
    private static final WeakHashMap<ServerPlayer,Form> FORMS=new WeakHashMap<>();
    private static final WeakHashMap<ServerPlayer,Chant> CHANTS=new WeakHashMap<>();
    private HeianSupreme(){}
    private static long now(ServerPlayer p){return p.level().getServer().overworld().getGameTime();}
    static boolean unlocked(ServerPlayer p){return Spellbook.data(p).getBooleanOr(Spell.HEIAN_ERA.id,false);}
    static boolean testing(ServerPlayer p){return Spellbook.data(p).getBooleanOr(TEST,false);}
    static boolean eligible(ServerPlayer p){
        if(unlocked(p)||!CursedMagic.owned(p))return false;
        for(Spell s:new Spell[]{Spell.CLEAVE,Spell.DISMANTLE,Spell.FUGA,Spell.SHRINE_DOMAIN})
            if(!Spellbook.knows(p,s)||s.disciplineMasteryRank(Spellbook.masteryCredits(p,s))<5)return false;
        return true;
    }
    static void grant(ServerPlayer p){Spellbook.data(p).putBoolean(Spell.HEIAN_ERA.id,true);Spellbook.sync(p);}
    static void debugUnlock(ServerPlayer p){Spellbook.data(p).putBoolean(TEST,true);}
    static boolean chantKnown(ServerPlayer p){return testing(p)||CursedMagic.knowsDismantle(p)&&Spellbook.masteryCredits(p,Spell.DISMANTLE)>=50;}
    static boolean present(ServerPlayer p){Form f=FORMS.get(p);return f!=null&&f.level()==p.level()&&now(p)<f.end();}
    static boolean entering(ServerPlayer p){Form f=FORMS.get(p);return present(p)&&now(p)-f.start()<ENTRY;}
    static boolean active(ServerPlayer p){return present(p)&&!entering(p);}
    static int remaining(ServerPlayer p){return present(p)||Spellbook.noCooldowns(p)?0:(int)Math.clamp(Spellbook.data(p).getLongOr(READY,0)-now(p),0,Integer.MAX_VALUE);}
    static void sync(ServerPlayer p){PacketDistributor.sendToPlayer(p,new MagicNetwork.CooldownClock(new int[]{Spell.HEIAN_ERA.ordinal(),remaining(p)}));}
    static void cast(ServerPlayer p){
        if(present(p)){end(p);return;}
        if(!unlocked(p)||remaining(p)>0||p.isPassenger()||p.isFallFlying()||Fullbring.sealed(p)||CurtainVeils.noMagic(p))return;
        MagicCasting.suppress(p);
        FireProgression.finishInfernal(p);DisciplineAwakening.end(p,null);
        long time=now(p);
        FightingStyles.clearNativeCombo(p);
        HeianSynergy.clear(p);
        FORMS.put(p,new Form(p.level(),time,time+ENTRY+BindingVow.formDuration(p,DURATION),p.getY()));
        Spellbook.data(p).putLong(READY,time+ENTRY+BindingVow.formDuration(p,DURATION)+BindingVow.formRecovery(p,RECOVERY));
        CHANTS.remove(p);CHANT_READY.remove(p);
        MagicCasting.playPose(p,Spell.HEIAN_ERA,MagicNetwork.CastPhase.CHARGE);
        Vec3 at=p.position();
        MagicNetwork.effect(p,MagicNetwork.Effect.HEIAN_RISE,at,at.add(0,96,0),1);
        p.level().playSound(null,p.blockPosition(),SoundEvents.RESPAWN_ANCHOR_CHARGE,SoundSource.PLAYERS,2,.55f);
        state(p,.01f);sync(p);
    }
    static void state(ServerPlayer p,float phase){Vec3 at=p.position();MagicNetwork.effect(p,MagicNetwork.Effect.HEIAN_STATE,at,at.add(0,2,0),phase);}
    static void transfer(ServerPlayer p){
        Form f=FORMS.get(p);
        if(f!=null&&f.level()!=p.level()){
            HeianSynergy.clear(p);
            long time=now(p);
            if(time-f.start()<ENTRY||time>=f.end()||!p.isAlive()||p.isSpectator()
                    ||p.isPassenger()||!Spellbook.equipped(p,Spell.HEIAN_ERA)||Fullbring.sealed(p)||CurtainVeils.noMagic(p)){
                end(p);return;
            }
            FORMS.put(p,new Form(p.level(),f.start(),f.end(),p.getY()));
            state(p,2);
        }
        Chant c=CHANTS.get(p);
        if(c!=null&&c.level()!=p.level()){
            if(c.end()<=now(p))CHANTS.remove(p);
            else CHANTS.put(p,new Chant(p.level(),c.end(),c.charges(),c.focus()));
        }
    }
    static void tick(ServerPlayer p){
        transfer(p);
        HeianSynergy.tick(p);
        Form f=FORMS.get(p);
        if(f==null)return;
        long time=now(p),age=time-f.start();
        if(!p.isAlive()||p.isSpectator()||p.isPassenger()||p.level()!=f.level()||time>=f.end()||!Spellbook.equipped(p,Spell.HEIAN_ERA)||Fullbring.sealed(p)||CurtainVeils.noMagic(p)){end(p);return;}
        if(age<ENTRY){
            double t=Math.clamp((age-15)/70d,0,1),ease=t*t*(3-2*t);
            double target=f.originY()+3.4*ease;
            double dy=Math.clamp((target-p.getY())*.22,-.10,.12);
            if(dy>0&&!p.level().noCollision(p,p.getBoundingBox().move(0,dy+.06,0)))dy=0;
            p.setDeltaMovement(new Vec3(0,dy,0));p.hurtMarked=true;p.resetFallDistance();
            if(age%5==0)state(p,Math.max(.01f,age/(float)ENTRY));
            if(age==88||age==104)p.level().playSound(null,p.blockPosition(),SoundEvents.GENERIC_EXPLODE.value(),SoundSource.PLAYERS,3,.52f);
        }else{
            if(age%5==0||age==ENTRY)state(p,2);
            if(age==ENTRY){MagicCasting.playPose(p,Spell.HEIAN_ERA,MagicNetwork.CastPhase.RELEASE);p.sendSystemMessage(Component.literal("Heian Era · King of Curses"),true);}
        }
        if(age%20==0)sync(p);
    }
    static void end(ServerPlayer p){
        HeianSynergy.clear(p);
        Form f=FORMS.remove(p);CHANTS.remove(p);CHANT_READY.remove(p);if(f==null)return;
        FightingStyles.clearNativeCombo(p);
        Spellbook.data(p).putLong(READY,now(p)+BindingVow.formRecovery(p,RECOVERY));
        state(p,0);MagicCasting.playPose(p,Spell.HEIAN_ERA,MagicNetwork.CastPhase.CANCEL);sync(p);
    }
    // State values 3..7 signal transient arm actions independently of the aura.
    static void armAction(ServerPlayer p,int step){
        if(!active(p)||step<1||step>5)return;
        Vec3 at=p.position();
        MagicNetwork.effect(p,MagicNetwork.Effect.HEIAN_STATE,at,at.add(0,2,0),2+step);
    }
    static boolean bareHands(ServerPlayer p){return active(p)&&p.getMainHandItem().isEmpty()&&p.getOffhandItem().isEmpty();}
    static boolean guardCast(ServerPlayer p,Spell spell,int controls){
        return active(p)&&(spell==Spell.DISMANTLE||spell==Spell.FUGA||spell==Spell.REVERSE_CURSED_TECHNIQUE
                ||spell==Spell.HEIAN_ERA&&((controls&16)!=0||p.isShiftKeyDown()));
    }
    static boolean chant(ServerPlayer p,int controls){
        if(!active(p)||!chantKnown(p)||!Spellbook.equipped(p,Spell.HEIAN_ERA))return false;
        long time=now(p);
        if(prepared(p)||(!Spellbook.noCooldowns(p)&&time<CHANT_READY.getOrDefault(p,0L)))return false;
        Spell focus=(controls&4)!=0?Spell.DISMANTLE:(controls&8)!=0?Spell.FUGA:(controls&2)!=0?Spell.SHRINE_DOMAIN:null;
        int charges=focus==null?2:1;
        CHANTS.put(p,new Chant(p.level(),time+CHANT_WINDOW,charges,focus));
        CHANT_READY.put(p,time+CHANT_RECOVERY);
        armAction(p,5);
        Vec3 at=p.position();
        MagicNetwork.effect(p,MagicNetwork.Effect.CURSE_WARNING,at,at.add(0,2,0),2);
        p.level().playSound(null,p.blockPosition(),SoundEvents.RESPAWN_ANCHOR_CHARGE,SoundSource.PLAYERS,1,.8f);
        p.sendSystemMessage(Component.literal(focus==null?"Supreme Incantation · 2 prepared casts":"Focused Incantation · "+focus.id),true);
        return true;
    }
    static float consumeChant(ServerPlayer p,Spell spell){
        Chant c=CHANTS.get(p);if(c==null)return 1f;
        if(!prepared(p)){CHANTS.remove(p);return 1f;}
        if(c.focus()!=null&&c.focus()!=spell)return 1f;
        int remaining=c.charges()-1;
        if(remaining>0)CHANTS.put(p,new Chant(p.level(),c.end(),remaining,c.focus()));else CHANTS.remove(p);
        p.sendSystemMessage(Component.literal("Supreme Incantation · "+remaining+" remaining"),true);
        return c.focus()==null?CHANT_POWER:FOCUSED_POWER;
    }
    static boolean prepared(ServerPlayer p){Chant c=CHANTS.get(p);return active(p)&&c!=null&&c.level()==p.level()&&c.end()>now(p);}
    static boolean prepared(ServerPlayer p,Spell spell){Chant c=CHANTS.get(p);return prepared(p)&&(c.focus()==null||c.focus()==spell);}
}
