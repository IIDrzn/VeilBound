package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** Creative combat rehearsal shared by operator commands and Matrix keybinds. Production VeilFX remains outstanding. */
final class AmonCombat {
    enum Technique {
        FLAME("amon_flame", "Amon's Flame", 1, Spell.Tier.D, 40, false),
        BERKA("amol_berka", "Amol Berka", 2, Spell.Tier.B, 160, true),
        ABSORPTION("amon_thermal_absorption", "Thermal Absorption", 3, Spell.Tier.A, 100, true),
        DHERRSAIQA("amol_dherrsaiqa", "Amol Dherrsaiqa", 4, Spell.Tier.S, 300, true),
        EXTREME("amol_al_bador_saiqa", "Amol Al-Bador Saiqa", 5, Spell.Tier.SS, 1200, true);
        final String id, label;
        final int rank, cooldown;
        final Spell.Tier tier;
        final boolean equipped;
        Spell spell() { return switch(this){case FLAME -> Spell.AMON_FLAME; case BERKA -> Spell.AMOL_BERKA; case ABSORPTION -> Spell.AMON_THERMAL_ABSORPTION; case DHERRSAIQA -> Spell.AMOL_DHERRSAIQA; case EXTREME -> Spell.AMOL_AL_BADOR_SAIQA;}; }
        Technique(String id, String label, int rank, Spell.Tier tier, int cooldown, boolean equipped) {
            this.id=id; this.label=label; this.rank=rank; this.tier=tier; this.cooldown=cooldown; this.equipped=equipped;
        }
    }
    private record Ward(ServerLevel level, long end, int charges) {}
    private static final Map<ServerPlayer, Ward> WARDS = new WeakHashMap<>();
    private static final class Absorption {
        final ServerLevel level; final int slot; long heartbeat,next; boolean absorbed;
        Absorption(ServerPlayer p,int slot){level=p.level();this.slot=slot;heartbeat=next=now(p);}
    }
    private static final Map<ServerPlayer,Absorption> ABSORPTIONS=new WeakHashMap<>();
    private record Extreme(ServerLevel level, long start, Vec3 anchor, Vec3 direction, boolean released) {}
    private static final Map<ServerPlayer,Extreme> EXTREMES=new WeakHashMap<>();
    private static final int EXTREME_RELEASE=60, EXTREME_END=82;
    static void cancelExtreme(ServerPlayer p){EXTREMES.remove(p);}
    static boolean extremeBusy(ServerPlayer p){return EXTREMES.containsKey(p);}
    static int extremeAge(ServerPlayer p){
        var e=EXTREMES.get(p);
        return e==null||e.level()!=p.level()?-1:(int)Math.clamp(p.level().getGameTime()-e.start(),0,EXTREME_END);
    }
    private AmonCombat() {}
    private static long now(ServerPlayer p) { return p.level().getServer().overworld().getGameTime(); }
    private static boolean available(ServerPlayer p) {
        return AmonWeaponEquip.canPreview(p) && CombatControls.valid(p) && !CombatControls.guarding(p)
                && !BankaiRelics.busy(p) && !TemporalMagic.frozen(p);
    }
    static int remaining(ServerPlayer p, Technique t) {
        if (Spellbook.noCooldowns(p)) return 0;
        return (int)Math.clamp(ExtrasData.get(p).getLongOr("djinn_ready_" + t.id, 0)-now(p),0,Integer.MAX_VALUE);
    }
    static int requiredRank(Spell spell) {
        if (spell == Spell.DJINN_EQUIP_AMON) return 2;
        if (spell == Spell.AMOL_SAIQA) return 2;
        if (spell == Spell.AMON_ROYAL_SWORD) return 3;
        for (var t : Technique.values()) if (t.spell() == spell) return t.rank;
        return Integer.MAX_VALUE;
    }
    static int remaining(ServerPlayer p, Spell spell) {
        if(spell==Spell.DJINN_EQUIP_AMON)return AmonEquipCycle.active(p)>0||AmonEquipCycle.preferred(p)<=2?0:FormRecovery.remaining(p,spell);
        for (var t : Technique.values()) if (t.spell() == spell) return remaining(p,t);
        return 0;
    }
    static void syncRecovery(ServerPlayer p) {
        var clocks = new it.unimi.dsi.fastutil.ints.IntArrayList();
        clocks.add(Spell.DJINN_EQUIP_AMON.ordinal());clocks.add(remaining(p,Spell.DJINN_EQUIP_AMON));
        for (var t : Technique.values()) {
            clocks.add(t.spell().ordinal()); clocks.add(remaining(p,t));
        }
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(p,new MagicNetwork.CooldownClock(clocks.toIntArray()));
    }
    static void reduceRecovery(ServerPlayer p, Spell spell, int ticks) {
        if (ticks <= 0) return;
        for (var t : Technique.values()) if (t.spell() == spell) {
            int left = remaining(p,t);
            if (left > 0) ExtrasData.get(p).putLong("djinn_ready_"+t.id,now(p)+Math.max(0,left-ticks));
            syncRecovery(p);
            return;
        }
    }
    static void resetRecovery(ServerPlayer p) {
        ABSORPTIONS.remove(p);
        for (var t : Technique.values()) ExtrasData.get(p).remove("djinn_ready_"+t.id);
        syncRecovery(p);
    }
    static boolean castMatrix(ServerPlayer p, Spell spell, boolean sneak, boolean switchSword, int slot) {
        if (!Spellbook.knows(p,spell) || !available(p) || EXTREMES.containsKey(p)) return false;
        if (spell == Spell.DJINN_EQUIP_AMON) {
            boolean success=AmonEquipCycle.cast(p,sneak,switchSword);
            if(success){Speedster.resetCharge(p);syncRecovery(p);}
            return success;
        }
        if(spell==Spell.AMON_THERMAL_ABSORPTION)return startAbsorption(p,slot);
        for (var t : Technique.values()) if (t.spell() == spell) return cast(p,t);
        return false;
    }
    private static boolean startAbsorption(ServerPlayer p,int slot){
        if(slot<0||slot>=Spell.SLOT_COUNT||!available(p)||!AmonWeaponEquip.active(p)
                ||remaining(p,Technique.ABSORPTION)>0||ABSORPTIONS.containsKey(p))return false;
        ABSORPTIONS.put(p,new Absorption(p,slot));
        tickAbsorption(p);
        Speedster.resetCharge(p);
        return true;
    }
    static void absorptionInput(ServerPlayer p,int slot,boolean held){
        var state=ABSORPTIONS.get(p);
        if(state==null||state.slot!=slot)return;
        if(!held){endAbsorption(p);return;}
        if(Spellbook.bound(p,slot)==Spell.AMON_THERMAL_ABSORPTION)state.heartbeat=now(p);
        else endAbsorption(p);
    }
    private static void reserveAbsorption(ServerPlayer p){
        if(!Spellbook.noCooldowns(p))ExtrasData.get(p).putLong("djinn_ready_"+Technique.ABSORPTION.id,now(p)+Spellbook.cooldown(p,Spell.AMON_THERMAL_ABSORPTION));
    }
    static void endAbsorption(ServerPlayer p){
        var state=ABSORPTIONS.remove(p);
        if(state==null||!state.absorbed)return;
        reserveAbsorption(p);
        syncRecovery(p);
    }
    private static void tickAbsorption(ServerPlayer p){
        var state=ABSORPTIONS.get(p);
        if(state==null)return;
        long time=now(p);
        if(state.level!=p.level()||time-state.heartbeat>12||!available(p)||!AmonWeaponEquip.active(p)
                ||Spellbook.bound(p,state.slot)!=Spell.AMON_THERMAL_ABSORPTION||!Spellbook.knows(p,Spell.AMON_THERMAL_ABSORPTION)){
            endAbsorption(p);return;
        }
        if(time<state.next)return;
        state.next=time+20;
        if(AmonWeaponEquip.absorb(p)){
            state.absorbed=true;
            reserveAbsorption(p);
            Spellbook.practice(p,Spell.AMON_THERMAL_ABSORPTION);
            AmonVisualNetwork.send(p,AmonVisualNetwork.ABSORB,p.position(),p.getEyePosition(),1.3);
        }else if(state.absorbed)reserveAbsorption(p);
    }
    static boolean form(ServerPlayer p,int stage) {
        if (!available(p) || EXTREMES.containsKey(p)
                || AmonMastery.rank(p,DjinnVessels.Djinn.AMON)<(stage==2?5:4)) return false;
        var other=FormRuntime.active(p);
        if(other!=null && other.spell()!=Spell.DJINN_EQUIP_AMON)return false;
        if(AmonForm.stage(p)==0 && FormRecovery.remaining(p,Spell.DJINN_EQUIP_AMON)>0)return false;
        if (!AmonWeaponEquip.active(p) && !AmonWeaponEquip.equip(p,AmonEquipCycle.sword(p))) return false;
        boolean result=AmonForm.toggle(p,stage);
        if(result)Speedster.resetCharge(p);
        return result;
    }
    static boolean cast(ServerPlayer p, Technique t) {
        if (!available(p) || EXTREMES.containsKey(p) || ABSORPTIONS.containsKey(p) || t.equipped && !AmonWeaponEquip.active(p) || remaining(p,t)>0
                || AmonMastery.rank(p,DjinnVessels.Djinn.AMON)<t.rank) return false;
        boolean accepted = switch(t) {
            case FLAME -> { sweep(p,t,8,0.95,5,false); yield true; }
            case BERKA -> {
                if (WARDS.containsKey(p)) yield false;
                WARDS.put(p,new Ward(p.level(),p.level().getGameTime()+60,2));
                wardVisual(p,1.5); yield true;
            }
            case ABSORPTION -> {
                if (!AmonWeaponEquip.absorb(p)) yield false;
                AmonVisualNetwork.send(p,AmonVisualNetwork.ABSORB,p.position(),p.getEyePosition(),1.3);
                yield true;
            }
            case DHERRSAIQA -> { sweep(p,t,14,2.4,18,true); yield true; }
            case EXTREME -> {
                if(AmonForm.stage(p)!=2)yield false;
                EXTREMES.put(p,new Extreme(p.level(),p.level().getGameTime(),p.position(),p.getLookAngle().normalize(),false));
                yield true;
            }
        };
        if (accepted) {
            if(t==Technique.FLAME)AmonWeaponEquip.gainSaturation(p,AmonHeat.FLAME_GAIN);
            if(t==Technique.BERKA)AmonWeaponEquip.gainSaturation(p,AmonHeat.BERKA_GAIN);
            if(t==Technique.DHERRSAIQA)AmonWeaponEquip.generatedHeat(p);
            if(t==Technique.ABSORPTION)Spellbook.practice(p,t.spell());
            if (!Spellbook.noCooldowns(p)) ExtrasData.get(p).putLong("djinn_ready_"+t.id,now(p)+Spellbook.cooldown(p,t.spell()));
            if(t!=Technique.EXTREME)p.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            Speedster.resetCharge(p);
            syncRecovery(p);
        }
        return accepted;
    }
    private static void sweep(ServerPlayer p, Technique t, double range, double radius, float base, boolean vortex) {
        sweep(p,t,range,radius,base,vortex,p.getLookAngle().normalize());
    }
    private static void sweep(ServerPlayer p, Technique t, double range, double radius, float base, boolean vortex, Vec3 dir) {
        if(AmonForm.stage(p)>0){
            double coverage=FormRuntime.coverage(p);
            range*=coverage;radius*=coverage;
        }
        Vec3 start = p.getEyePosition().add(0,-0.25,0);
        Vec3 end = AdvancedMagic.traceAttack(p,start,start.add(dir.scale(range)));
        double reach = end.distanceTo(start);
        if (reach < 0.1) return;
        var budget = new PvPBalance.Cast(t.tier);
        float amount = (float)(base * AmonHeat.multiplier(AmonWeaponEquip.heat(p)));
        boolean credited = false;
        for (var target : p.level().getEntitiesOfClass(LivingEntity.class,new AABB(start,end).inflate(radius),e->AdvancedMagic.canHit(p,e))) {
            Vec3 center = target.getBoundingBox().getCenter();
            double along = center.subtract(start).dot(dir);
            if (along < 0 || along > reach+0.2 || !p.hasLineOfSight(target)) continue;
            double width = vortex ? radius*(0.3+0.7*along/reach) : radius*(0.35+0.65*along/reach);
            if (center.distanceToSqr(start.add(dir.scale(Math.min(reach,along)))) > Math.pow(width+target.getBbWidth()/2,2)) continue;
            Vec3 clear = AdvancedMagic.traceAttack(p,start,center);
            if (clear.distanceToSqr(center)>0.2) continue;
            float scaled=amount*FormRuntime.techniquePower(p,t.spell(),target);
            if (budget.hit(p.level(),target,p.damageSources().playerAttack(p),scaled) && target instanceof Enemy && !credited) {
                Spellbook.practice(p,t.spell());
                credited = true;
            }
        }
        AmonVisualNetwork.send(p,t==Technique.EXTREME?AmonVisualNetwork.EXTREME:vortex?AmonVisualNetwork.VORTEX:AmonVisualNetwork.FLAME,start,end,radius);
    }
    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        tickAbsorption(p);
        tickExtreme(p);
        Ward ward=WARDS.get(p);
        if(ward==null)return;
        if(!p.isAlive()||!AmonWeaponEquip.active(p)||ward.level()!=p.level()||p.level().getGameTime()>=ward.end()){
            clearWard(p);return;
        }
        if(p.tickCount%5==0)wardVisual(p,1.5);
    }
    private static void tickExtreme(ServerPlayer p){
        var e=EXTREMES.get(p);if(e==null)return;
        if(!p.isAlive()||e.level()!=p.level()||AmonForm.stage(p)!=2||!CombatControls.valid(p)
                ||p.position().distanceToSqr(e.anchor())>4){cancelExtreme(p);return;}
        long age=p.level().getGameTime()-e.start();
        if(age>=EXTREME_END){cancelExtreme(p);return;}
        if(age>=EXTREME_RELEASE&&!e.released()){
            EXTREMES.put(p,new Extreme(e.level(),e.start(),e.anchor(),e.direction(),true));
            sweep(p,Technique.EXTREME,22,5,34,true,e.direction());
            AmonWeaponEquip.generatedHeat(p);
            p.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        }
    }
    static void defend(LivingIncomingDamageEvent event) {
        if(event.isCanceled()||!(event.getEntity() instanceof ServerPlayer p)||!(event.getSource().getDirectEntity() instanceof Projectile))return;
        Ward ward=WARDS.get(p);
        if(ward==null||!AmonWeaponEquip.active(p)||ward.level()!=p.level()||p.level().getGameTime()>=ward.end())return;
        event.setAmount(event.getAmount()*0.5f);
        Spellbook.practice(p,Spell.AMOL_BERKA);
        if(ward.charges()<=1)clearWard(p);
        else WARDS.put(p,new Ward(ward.level(),ward.end(),ward.charges()-1));
        AmonVisualNetwork.send(p,AmonVisualNetwork.WARD_IMPACT,p.position(),p.getEyePosition(),1.5);
    }
    static void clearWard(ServerPlayer p) { if(WARDS.remove(p)!=null)wardVisual(p,0); }
    private static void wardVisual(ServerPlayer p,double radius){AmonVisualNetwork.send(p,AmonVisualNetwork.WARD,p.position(),p.getEyePosition(),radius);}
    static void clear(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if(event.getEntity() instanceof ServerPlayer p){clearWard(p);cancelExtreme(p);endAbsorption(p);}
    }
}
