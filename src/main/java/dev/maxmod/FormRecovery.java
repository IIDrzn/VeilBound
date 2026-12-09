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
                || spell==Spell.JET_STREAM || spell==Spell.PRIMORDIAL_TIDE;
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
        if(!managed(spell))return;
        if(RESERVED.put(p,spell)==spell)return;
        // Fallback reservation covers abrupt server shutdowns where end hooks cannot run.
        var timing=FormBalance.timing(spell);
        int duration=timing==null?2400:Spellbook.duration(p,spell,timing.durationSeconds()*20);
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
