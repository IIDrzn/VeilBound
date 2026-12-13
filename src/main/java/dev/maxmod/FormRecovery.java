package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/** Save-safe ordinary form recovery, keyed by stable skill IDs on the overworld clock.
 * Heian and stage/resource based forms retain their dedicated controllers. */
final class FormRecovery {
    private static final String KEY="balance_form_ready";
    private static final java.util.Map<ServerPlayer,Spell> RESERVED=new java.util.WeakHashMap<>();
    private FormRecovery(){}
    static boolean managed(Spell spell){
        return FormBalance.timing(spell)!=null || FireProgression.isForm(spell)
                || spell==Spell.FLOWING_RED_SCALES || spell==Spell.JET_STREAM || spell==Spell.PRIMORDIAL_TIDE
                || spell==Spell.SUSANO_FORM || spell==Spell.GUM_GEARS || spell==Spell.HR_ABSOLUTE_PHYSIQUE;
    }
    private static long now(ServerPlayer p){return p.level().getServer().overworld().getGameTime();}
    static int remaining(ServerPlayer p,Spell spell){
        if(!managed(spell)||Spellbook.noCooldowns(p))return 0;
        return (int)Math.clamp(Spellbook.data(p).getCompoundOrEmpty(KEY).getLongOr(spell.id,0)-now(p),0,Integer.MAX_VALUE);
    }
    static void write(ServerPlayer p,Spell spell,int ticks){
        if(!managed(spell))return;
        var book=Spellbook.data(p);var data=book.getCompoundOrEmpty(KEY);
        data.putLong(spell.id,now(p)+Math.max(0,ticks));book.put(KEY,data);
    }
    static void reserve(ServerPlayer p,Spell spell){
        if(!managed(spell)||spell==Spell.GUM_GEARS||spell==Spell.HOLLOW_REBIRTH||spell==Spell.SUSANO_FORM)return; // reserved at actual rebirth entry
        Spell prior=RESERVED.put(p,spell);
        if(prior==spell || prior!=null&&FireProgression.isForm(prior)&&FireProgression.isForm(spell))return;
        // Fallback reservation covers abrupt server shutdowns where end hooks cannot run.
        var timing=FormBalance.timing(spell);
        int duration;
        if(spell==Spell.FLOWING_RED_SCALES)duration=160;
        else if(timing!=null)duration=Spellbook.duration(p,spell,timing.durationSeconds()*20);
        else if(spell==Spell.JET_STREAM)duration=JetStream.duration(p);
        else if(spell==Spell.PRIMORDIAL_TIDE)duration=PrimordialTide.duration(p);
        else {
            int rank=spell.disciplineMasteryRank(Spellbook.masteryCredits(p,spell));
            int seconds=rank==5?FireBalance.PERFECTED_DURATION.get():FireBalance.BASE_DURATION.get()+(rank-1)*FireBalance.STEP_DURATION.get();
            duration=AccessoryRolls.extend(p,AccessoryRolls.Stat.TRANSFORMATION_DURATION,seconds*20);
        }
        int ticks=duration+Spellbook.cooldown(p,spell);
        write(p,spell,ticks);
        if(FireProgression.isForm(spell)){
            write(p,Spell.INFERNAL_MANIFESTATION,ticks);write(p,Spell.BLACK_INFERNAL_MANIFESTATION,ticks);
        }
    }
    static void end(ServerPlayer p,Spell spell,int ticks){
        if(!managed(spell))return;
        if(RESERVED.get(p)==spell)RESERVED.remove(p);
        write(p,spell,ticks);
    }
    static void clear(ServerPlayer p){
        Spellbook.data(p).remove(KEY);
    }
    static void copyAfterDeath(ServerPlayer original,ServerPlayer replacement){
        Spellbook.data(replacement).put(KEY,Spellbook.data(original).getCompoundOrEmpty(KEY).copy());
    }
    static void logout(PlayerEvent.PlayerLoggedOutEvent event){
        if(event.getEntity() instanceof ServerPlayer p){
            Spell spell=RESERVED.remove(p);
            if(spell!=null){
                int ticks=Spellbook.cooldown(p,spell);
                write(p,spell,ticks);
                if(FireProgression.isForm(spell)){write(p,Spell.INFERNAL_MANIFESTATION,ticks);write(p,Spell.BLACK_INFERNAL_MANIFESTATION,ticks);}
            }
        }
    }
}
