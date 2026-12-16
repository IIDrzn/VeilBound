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

    private static final class Absorption {
        final ServerLevel level; final int slot; long heartbeat,next; boolean absorbed; double fractionalGain;
        Absorption(ServerPlayer p,int slot){level=p.level();this.slot=slot;heartbeat=next=now(p);}
    }
    private static final Map<ServerPlayer,Absorption> ABSORPTIONS=new WeakHashMap<>();
    private static final class Extreme {
        final ServerLevel level;final long start;boolean released;
        Vec3 origin,end,last;double radius;final PvPBalance.Cast budget=new PvPBalance.Cast(Spell.Tier.SS);
        final java.util.Set<java.util.UUID> contacted=new java.util.HashSet<>();
        Extreme(ServerLevel level,long start){this.level=level;this.start=start;}
        ServerLevel level(){return level;}long start(){return start;}boolean released(){return released;}
    }
    private static final class Sustained {
        final ServerLevel level; final Technique technique; final long start; final PvPBalance.Cast budget;
        long nextDrain,nextSwing,hitAt=-1,lastSwing=-1;
        Sustained(ServerPlayer p,Technique t){level=p.level();technique=t;start=now(p);nextDrain=start+20;budget=new PvPBalance.Cast(t.tier);}
    }
    private static final Map<ServerPlayer,Sustained> SUSTAINED=new WeakHashMap<>();
    private static final Map<ServerPlayer,Extreme> EXTREMES=new WeakHashMap<>();
    private static final int EXTREME_RELEASE=60, EXTREME_END=82;
    static void cancelExtreme(ServerPlayer p){EXTREMES.remove(p);if(warrior(p))endSustained(p);}
    static boolean warrior(ServerPlayer p){var s=SUSTAINED.get(p);return s!=null&&s.technique==Technique.EXTREME;}
    static boolean sustainedMelee(ServerPlayer p){return SUSTAINED.containsKey(p);}
    static boolean chargingPhoenix(ServerPlayer p){var e=EXTREMES.get(p);return e!=null&&!e.released();}
    static boolean extremeBusy(ServerPlayer p){return EXTREMES.containsKey(p)||warrior(p);}
    static int sustainedMode(ServerPlayer p){var s=SUSTAINED.get(p);return s==null?0:s.technique==Technique.EXTREME?2:1;}
    static int sustainedAge(ServerPlayer p){var s=SUSTAINED.get(p);return s==null?0:(int)Math.clamp(now(p)-s.start,0,Integer.MAX_VALUE);}
    static int swingAge(ServerPlayer p){var s=SUSTAINED.get(p);return s==null||s.lastSwing<0?-1:(int)Math.clamp(now(p)-s.lastSwing,0,Integer.MAX_VALUE);}
    static int extremeAge(ServerPlayer p){
        var e=EXTREMES.get(p);
        return e==null||e.level()!=p.level()?-1:(int)Math.clamp(now(p)-e.start(),0,EXTREME_END);
    }
    private AmonCombat() {}
    private static long now(ServerPlayer p) { return p.level().getServer().overworld().getGameTime(); }
    private static boolean available(ServerPlayer p) {
        return AmonWeaponEquip.canPreview(p) && CombatControls.valid(p) && !CombatControls.guarding(p)
                && !BankaiRelics.busy(p) && !TemporalMagic.frozen(p);
    }
    static int remaining(ServerPlayer p, Technique t) {
        var sustained=SUSTAINED.get(p);if(sustained!=null&&sustained.technique==t)return 0;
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
        SUSTAINED.remove(p);EXTREMES.remove(p);
        AmonForm.publishCombat(p);
        for (var t : Technique.values()) ExtrasData.get(p).remove("djinn_ready_"+t.id);
        syncRecovery(p);
    }
    static boolean castMatrix(ServerPlayer p, Spell spell, boolean sneak, boolean switchSword, int slot) {
        if (!Spellbook.knows(p,spell) || !available(p) || extremeBusy(p)) return false;
        boolean alternate=Spellbook.alternate(p,slot);
        if (spell == Spell.DJINN_EQUIP_AMON) {
            boolean success=AmonEquipCycle.cast(p,sneak,switchSword);
            if(success){Speedster.resetCharge(p);syncRecovery(p);}
            return success;
        }
        if(spell==Spell.AMON_THERMAL_ABSORPTION)return startAbsorption(p,slot);
        for (var t : Technique.values()) if (t.spell() == spell) return cast(p,t,alternate);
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
    private static boolean validAbsorption(ServerPlayer p,Absorption state){
        return state!=null&&state.level==p.level()&&now(p)-state.heartbeat<=12&&available(p)
                &&AmonWeaponEquip.active(p)&&Spellbook.bound(p,state.slot)==Spell.AMON_THERMAL_ABSORPTION
                &&Spellbook.knows(p,Spell.AMON_THERMAL_ABSORPTION)&&!extremeBusy(p);
    }
    // Some fire-element attacks share a generic magic damage type. Preserve their
    // existing damage rules and attach fire provenance only to the synchronous hit.
    private record FireHit(LivingEntity target,net.minecraft.world.damagesource.DamageSource source){}
    private static final ThreadLocal<FireHit> FIRE_HIT=new ThreadLocal<>();
    static boolean fireHit(LivingEntity target,net.minecraft.world.damagesource.DamageSource source,java.util.function.BooleanSupplier hit){
        FireHit previous=FIRE_HIT.get();
        FIRE_HIT.set(new FireHit(target,source));
        try{return hit.getAsBoolean();}
        finally{if(previous==null)FIRE_HIT.remove();else FIRE_HIT.set(previous);}
    }
    static boolean damageFire(ServerPlayer attacker,LivingEntity target,PvPBalance.Cast budget,float amount){
        var source=attacker.damageSources().playerAttack(attacker);
        return fireHit(target,source,()->budget.hit(attacker.level(),target,source,amount));
    }
    static void absorbIncoming(LivingIncomingDamageEvent event){
        if(event.isCanceled()||!(event.getEntity() instanceof ServerPlayer p))return;
        var state=ABSORPTIONS.get(p);
        if(!validAbsorption(p,state))return;
        var source=event.getSource();
        var marked=FIRE_HIT.get();
        if(source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY))return;
        if(!source.is(net.minecraft.tags.DamageTypeTags.IS_FIRE)&&!source.is(ElementalMagic.BLACK_FLAME_DAMAGE)
                &&!(marked!=null&&marked.target==p&&marked.source==source))return;
        float absorbed=AmonHeat.absorbedDamage(event.getAmount());
        if(absorbed<=0)return;
        event.setAmount(event.getAmount()-absorbed);
        // Direct conversion: one point per absorbed HP. Accumulate fractions
        // within the held channel; never bank excess above the existing cap.
        double total=state.fractionalGain+absorbed;
        int room=AmonHeat.MAX-AmonWeaponEquip.heat(p);
        int gain=(int)Math.min(room,Math.floor(total));
        AmonWeaponEquip.gainSaturation(p,gain);
        state.fractionalGain=total>=room?0:total-gain;
        state.absorbed=true;
        reserveAbsorption(p);
        Spellbook.practice(p,Spell.AMON_THERMAL_ABSORPTION);
        AmonVisualNetwork.send(p,AmonVisualNetwork.ABSORB,p.position(),p.getEyePosition(),1.3);
    }
    private static void tickAbsorption(ServerPlayer p){
        var state=ABSORPTIONS.get(p);
        if(state==null)return;
        long time=now(p);
        if(!validAbsorption(p,state)){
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
        if (!available(p) || extremeBusy(p)
                || AmonMastery.rank(p,DjinnVessels.Djinn.AMON)<(stage==2?5:4)) return false;
        var other=FormRuntime.active(p);
        if(other!=null && other.spell()!=Spell.DJINN_EQUIP_AMON)return false;
        if(AmonForm.stage(p)==0 && FormRecovery.remaining(p,Spell.DJINN_EQUIP_AMON)>0)return false;
        if (!AmonWeaponEquip.active(p) && !AmonWeaponEquip.equip(p,AmonEquipCycle.sword(p))) return false;
        boolean result=AmonForm.toggle(p,stage);
        if(result)Speedster.resetCharge(p);
        return result;
    }
    static boolean cast(ServerPlayer p, Technique t) {return cast(p,t,false);}
    static boolean cast(ServerPlayer p, Technique t,boolean alternate) {
        if(dismiss(p,t.spell()))return true;
        if (!available(p) || extremeBusy(p) || ABSORPTIONS.containsKey(p) || t.equipped && !AmonWeaponEquip.active(p) || remaining(p,t)>0
                || AmonMastery.rank(p,DjinnVessels.Djinn.AMON)<t.rank) return false;
        boolean accepted = switch(t) {
            case FLAME -> { sweep(p,t,8,0.95,5,false); yield true; }
            case BERKA -> AmonBarrier.cast(p,alternate);
            case ABSORPTION -> {
                if (!AmonWeaponEquip.absorb(p)) yield false;
                AmonVisualNetwork.send(p,AmonVisualNetwork.ABSORB,p.position(),p.getEyePosition(),1.3);
                yield true;
            }
            case DHERRSAIQA -> {
                if(!AmonHeat.dherrsaiqaReady(AmonWeaponEquip.heat(p))||sustainedMelee(p))yield false;
                if(alternate){sweep(p,t,14,2.4,18,true);yield true;}
                startSustained(p,t);yield true;
            }
            case EXTREME -> {
                if(AmonForm.stage(p)!=2||sustainedMelee(p))yield false;
                if(alternate){
                    if(t.spell().disciplineMasteryRank(Spellbook.masteryCredits(p,t.spell()))<5||AmonWeaponEquip.heat(p)<AmonHeat.PHOENIX_COST)yield false;
                    EXTREMES.put(p,new Extreme(p.level(),now(p)));
                }else{
                    if(AmonWeaponEquip.heat(p)<AmonHeat.WARRIOR_MIN)yield false;
                    startSustained(p,t);
                }
                yield true;
            }
        };
        if (accepted) {
            if(t==Technique.FLAME)AmonWeaponEquip.gainSaturation(p,AmonHeat.FLAME_GAIN);
            if(t==Technique.BERKA)AmonWeaponEquip.gainSaturation(p,AmonHeat.BERKA_GAIN);
            if(t==Technique.ABSORPTION)Spellbook.practice(p,t.spell());
            if (!chargingPhoenix(p)&&!Spellbook.noCooldowns(p)) ExtrasData.get(p).putLong("djinn_ready_"+t.id,now(p)+Spellbook.cooldown(p,t.spell()));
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
        sweep(p,t,range,radius,base,vortex,dir,new PvPBalance.Cast(t.tier),AmonWeaponEquip.heat(p));
    }
    private static boolean sweep(ServerPlayer p, Technique t, double range, double radius, float base, boolean vortex, Vec3 dir,PvPBalance.Cast budget,int saturation) {
        // All compatible primary forms contribute their existing shared coverage.
        double coverage=FormRuntime.coverage(p);
        range*=coverage;radius*=coverage;
        Vec3 start = p.getEyePosition().add(0,-0.25,0);
        Vec3 end = AdvancedMagic.traceAttack(p,start,start.add(dir.scale(range)));
        double reach = end.distanceTo(start);
        if (reach < 0.1) return false;
        float amount = (float)(base * AmonHeat.multiplier(saturation));
        boolean credited = false, landed=false;
        for (var target : p.level().getEntitiesOfClass(LivingEntity.class,new AABB(start,end).inflate(radius),e->AdvancedMagic.canHit(p,e))) {
            Vec3 center = target.getBoundingBox().getCenter();
            double along = center.subtract(start).dot(dir);
            if (along < 0 || along > reach+0.2 || !p.hasLineOfSight(target)) continue;
            double width = vortex ? radius*(0.3+0.7*along/reach) : radius*(0.35+0.65*along/reach);
            if (center.distanceToSqr(start.add(dir.scale(Math.min(reach,along)))) > Math.pow(width+target.getBbWidth()/2,2)) continue;
            Vec3 clear = AdvancedMagic.traceAttack(p,start,center);
            if (clear.distanceToSqr(center)>0.2) continue;
            float scaled=amount*FormRuntime.techniquePower(p,t.spell(),target);
            if(damageFire(p,target,budget,scaled)){
                landed=true;
                if(target instanceof Enemy&&!credited){Spellbook.practice(p,t.spell());credited=true;}
            }
        }
        AmonVisualNetwork.send(p,t==Technique.EXTREME&&!warrior(p)?AmonVisualNetwork.PHOENIX:vortex?AmonVisualNetwork.VORTEX:AmonVisualNetwork.FLAME,start,end,radius);
        return landed;
    }
    private static void reserveSustained(ServerPlayer p,Sustained s){
        if(!Spellbook.noCooldowns(p))ExtrasData.get(p).putLong("djinn_ready_"+s.technique.id,now(p)+Spellbook.cooldown(p,s.technique.spell()));
    }
    private static void startSustained(ServerPlayer p,Technique t){
        var s=new Sustained(p,t);SUSTAINED.put(p,s);reserveSustained(p,s);AmonForm.publishCombat(p);
    }
    static boolean dismiss(ServerPlayer p,Spell spell){
        var s=SUSTAINED.get(p);
        if(s==null||s.technique.spell()!=spell)return false;
        endSustained(p);return true;
    }
    static void endSustained(ServerPlayer p){
        var s=SUSTAINED.remove(p);if(s==null)return;
        reserveSustained(p,s);syncRecovery(p);AmonForm.publishCombat(p);
    }
    static void swing(ServerPlayer p){
        var s=SUSTAINED.get(p);long time=now(p);
        if(s==null||s.level!=p.level()||!available(p)||!AmonWeaponEquip.active(p)
                ||warrior(p)&&AmonForm.stage(p)!=2||time<s.nextSwing||AmonWeaponEquip.heat(p)<=0)return;
        s.nextSwing=time+12;s.hitAt=time+7;s.lastSwing=time;
        p.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        AmonForm.publishCombat(p);
    }
    private static void tickSustained(ServerPlayer p){
        var s=SUSTAINED.get(p);if(s==null)return;
        long time=now(p);
        if(s.level!=p.level()||!p.isAlive()||!AmonWeaponEquip.active(p)||!Spellbook.knows(p,s.technique.spell())
                ||s.technique==Technique.EXTREME&&AmonForm.stage(p)!=2||AmonWeaponEquip.heat(p)<=0){endSustained(p);return;}
        if(time>=s.nextDrain){
            int drain=s.technique==Technique.EXTREME?AmonHeat.WARRIOR_DRAIN:AmonHeat.DHERRSAIQA_DRAIN;
            int payment=Math.min(drain,AmonWeaponEquip.heat(p));
            if(!AmonWeaponEquip.spendSaturation(p,payment)||AmonWeaponEquip.heat(p)==0){endSustained(p);return;}
            s.nextDrain=time+20;reserveSustained(p,s);
        }
        if(s.hitAt>=0&&time>=s.hitAt){
            s.hitAt=-1;
            if(!available(p))return;
            boolean guardian=s.technique==Technique.EXTREME;
            // Reuse existing geometry/damage and the established Susanoo M1 cadence.
            float base=guardian?(float)p.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE):18;
            if(sweep(p,s.technique,guardian?22:14,guardian?5:2.4,base,true,p.getLookAngle().normalize(),s.budget,AmonWeaponEquip.heat(p))){
                AmonWeaponEquip.gainSaturation(p,AmonHeat.BLADE_GAIN);
                AmonMastery.practice(p,DjinnVessels.Djinn.AMON);
            }
        }
    }
    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        tickAbsorption(p);
        tickSustained(p);
        if(sustainedMelee(p)&&p.tickCount%5==0)AmonForm.publishCombat(p);
        tickExtreme(p);
        AmonBarrier.tick(p);
    }
    private static void tickExtreme(ServerPlayer p){
        var e=EXTREMES.get(p);if(e==null)return;
        if(!p.isAlive()||e.level()!=p.level()||AmonForm.stage(p)!=2||!CombatControls.valid(p)){cancelExtreme(p);return;}
        long age=now(p)-e.start();
        if(age>=EXTREME_RELEASE&&!e.released()){
            Vec3 from=p.getEyePosition().add(0,-.25,0),direction=p.getLookAngle().normalize();
            double coverage=FormRuntime.coverage(p);
            Vec3 end=AdvancedMagic.traceAttack(p,from,from.add(direction.scale(22*coverage)));
            if(from.distanceToSqr(end)<.01||!AmonWeaponEquip.spendSaturation(p,AmonHeat.PHOENIX_COST)){cancelExtreme(p);return;}
            e.released=true;e.origin=e.last=from;e.end=end;e.radius=5*coverage;
            if(!Spellbook.noCooldowns(p))ExtrasData.get(p).putLong("djinn_ready_"+Technique.EXTREME.id,now(p)+Spellbook.cooldown(p,Spell.AMOL_AL_BADOR_SAIQA));
            syncRecovery(p);
            AmonVisualNetwork.send(p,AmonVisualNetwork.PHOENIX,from,end,e.radius);
            p.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
        }
        if(e.released()){
            double progress=Math.clamp((age-EXTREME_RELEASE)/(double)(EXTREME_END-EXTREME_RELEASE),0,1);
            Vec3 next=e.origin.lerp(e.end,progress);
            Vec3 segment=next.subtract(e.last);
            if(segment.lengthSqr()>.00001){
                double radius=e.radius;
                Vec3 from=e.last;
                for(var target:p.level().getEntitiesOfClass(LivingEntity.class,new AABB(from,next).inflate(radius),x->AdvancedMagic.canHit(p,x))){
                    Vec3 center=target.getBoundingBox().getCenter();
                    double along=Math.clamp(center.subtract(from).dot(segment)/segment.lengthSqr(),0,1);
                    Vec3 contact=from.add(segment.scale(along));
                    if(contact.distanceToSqr(center)>Math.pow(radius+target.getBbWidth()/2,2)||e.contacted.contains(target.getUUID()))continue;
                    if(AdvancedMagic.traceAttack(p,contact,center).distanceToSqr(center)>.2)continue;
                    float damage=(float)(34*AmonHeat.multiplier(AmonHeat.PHOENIX_COST))*FormRuntime.techniquePower(p,Spell.AMOL_AL_BADOR_SAIQA,target);
                    if(damageFire(p,target,e.budget,damage)){
                        e.contacted.add(target.getUUID());
                        if(target instanceof Enemy)Spellbook.practice(p,Spell.AMOL_AL_BADOR_SAIQA);
                    }
                }
                e.last=next;
            }
        }
        if(age>=EXTREME_END)cancelExtreme(p);
    }
    static void clearWard(ServerPlayer p){AmonBarrier.clear(p);}
    static void clear(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if(event.getEntity() instanceof ServerPlayer p){clearWard(p);cancelExtreme(p);endAbsorption(p);endSustained(p);}
    }
}
