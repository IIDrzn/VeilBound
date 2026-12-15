package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.particles.DustParticleOptions;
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
        DHERRSAIQA("amol_dherrsaiqa", "Amol Dherrsaiqa", 4, Spell.Tier.S, 300, true);
        final String id, label;
        final int rank, cooldown;
        final Spell.Tier tier;
        final boolean equipped;
        Spell spell() { return switch(this){case FLAME -> Spell.AMON_FLAME; case BERKA -> Spell.AMOL_BERKA; case ABSORPTION -> Spell.AMON_THERMAL_ABSORPTION; case DHERRSAIQA -> Spell.AMOL_DHERRSAIQA;}; }
        Technique(String id, String label, int rank, Spell.Tier tier, int cooldown, boolean equipped) {
            this.id=id; this.label=label; this.rank=rank; this.tier=tier; this.cooldown=cooldown; this.equipped=equipped;
        }
    }
    private record Ward(ServerLevel level, long end, int charges) {}
    private static final Map<ServerPlayer, Ward> WARDS = new WeakHashMap<>();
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
        if (spell == Spell.AMOL_SAIQA) return 2;
        if (spell == Spell.AMON_ROYAL_SWORD) return 3;
        for (var t : Technique.values()) if (t.spell() == spell) return t.rank;
        return Integer.MAX_VALUE;
    }
    static int remaining(ServerPlayer p, Spell spell) {
        for (var t : Technique.values()) if (t.spell() == spell) return remaining(p,t);
        return 0;
    }
    static void syncRecovery(ServerPlayer p) {
        var clocks = new it.unimi.dsi.fastutil.ints.IntArrayList();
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
        for (var t : Technique.values()) ExtrasData.get(p).remove("djinn_ready_"+t.id);
        syncRecovery(p);
    }
    static boolean castMatrix(ServerPlayer p, Spell spell) {
        if (!Spellbook.knows(p,spell) || !available(p)) return false;
        if (spell == Spell.AMOL_SAIQA || spell == Spell.AMON_ROYAL_SWORD) {
            var stance = spell == Spell.AMOL_SAIQA ? AmonWeaponEquip.Stance.MELTING : AmonWeaponEquip.Stance.ROYAL;
            boolean success = AmonWeaponEquip.matches(p,stance) ? AmonWeaponEquip.restore(p) : AmonWeaponEquip.equip(p,stance);
            if (success) Speedster.resetCharge(p);
            return success;
        }
        for (var t : Technique.values()) if (t.spell() == spell) return cast(p,t);
        return false;
    }
    static boolean cast(ServerPlayer p, Technique t) {
        if (!available(p) || t.equipped && !AmonWeaponEquip.active(p) || remaining(p,t)>0
                || AmonMastery.rank(p,DjinnVessels.Djinn.AMON)<t.rank) return false;
        boolean accepted = switch(t) {
            case FLAME -> { sweep(p,t,8,0.95,5,false); yield true; }
            case BERKA -> {
                if (WARDS.containsKey(p)) yield false;
                WARDS.put(p,new Ward(p.level(),p.level().getGameTime()+60,2));
                ring(p,0); yield true;
            }
            case ABSORPTION -> {
                if (!AmonWeaponEquip.absorb(p)) yield false;
                spiral(p,p.position().add(0,0.7,0),p.getEyePosition(),1.3,18);
                yield true;
            }
            case DHERRSAIQA -> { sweep(p,t,14,2.4,18,true); yield true; }
        };
        if (accepted) {
            if (!Spellbook.noCooldowns(p)) ExtrasData.get(p).putLong("djinn_ready_"+t.id,now(p)+Spellbook.cooldown(p,t.spell()));
            p.swing(net.minecraft.world.InteractionHand.MAIN_HAND);
            Speedster.resetCharge(p);
            syncRecovery(p);
        }
        return accepted;
    }
    private static void sweep(ServerPlayer p, Technique t, double range, double radius, float base, boolean vortex) {
        Vec3 start = p.getEyePosition().add(0,-0.25,0), dir = p.getLookAngle().normalize();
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
            if (budget.hit(p.level(),target,p.damageSources().playerAttack(p),amount) && target instanceof Enemy && !credited) {
                AmonMastery.practice(p,DjinnVessels.Djinn.AMON);
                credited = true;
            }
        }
        // Dedicated rehearsal geometry, not final VeilFX. Bounded particles per activation.
        spiral(p,start,end,radius,vortex?42:22);
    }
    private static void spiral(ServerPlayer p, Vec3 from, Vec3 to, double width, int steps) {
        Vec3 axis = to.subtract(from).normalize();
        if (axis.lengthSqr()<0.001) return;
        Vec3 ref = Math.abs(axis.y)>0.95 ? new Vec3(1,0,0) : new Vec3(0,1,0);
        Vec3 a = axis.cross(ref).normalize(), b=axis.cross(a).normalize();
        int color=0xff932a;
        for(int i=0;i<steps;i++){
            double u=(i+1.0)/steps, angle=u*Math.PI*5, r=width*(0.15+0.85*u);
            Vec3 center=from.lerp(to,u);
            Vec3 delta=a.scale(Math.cos(angle)*r).add(b.scale(Math.sin(angle)*r));
            dust(p,center.add(delta),color,0.85f);
            dust(p,center.subtract(delta),0xffdf87,0.65f);
        }
    }
    private static void dust(ServerPlayer p, Vec3 v, int color, float size) {
        p.level().sendParticles(new DustParticleOptions(color,size),v.x,v.y,v.z,1,0,0,0,0);
    }
    private static void ring(ServerPlayer p, int phase) {
        Vec3 center=p.position().add(0,0.9,0);
        for(int i=0;i<24;i++){
            double angle=i*Math.PI/12+phase*0.12;
            double y=0.65*Math.sin(angle*3+phase*0.09);
            Vec3 point=center.add(Math.cos(angle)*1.5,y,Math.sin(angle)*1.5);
            dust(p,point,i%3==0?0xffe7a4:0xff8f2c,0.85f);
        }
    }
    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer p)) return;
        Ward ward=WARDS.get(p);
        if(ward==null)return;
        if(!p.isAlive()||!AmonWeaponEquip.active(p)||ward.level()!=p.level()||p.level().getGameTime()>=ward.end()){
            WARDS.remove(p);return;
        }
        if(p.tickCount%5==0)ring(p,p.tickCount);
    }
    static void defend(LivingIncomingDamageEvent event) {
        if(event.isCanceled()||!(event.getEntity() instanceof ServerPlayer p)||!(event.getSource().getDirectEntity() instanceof Projectile))return;
        Ward ward=WARDS.get(p);
        if(ward==null||!AmonWeaponEquip.active(p)||ward.level()!=p.level()||p.level().getGameTime()>=ward.end())return;
        event.setAmount(event.getAmount()*0.5f);
        if(ward.charges()<=1)WARDS.remove(p);
        else WARDS.put(p,new Ward(ward.level(),ward.end(),ward.charges()-1));
        ring(p,p.tickCount);
    }
    static void clearWard(ServerPlayer p) { WARDS.remove(p); }
    static void clear(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if(event.getEntity() instanceof ServerPlayer p)clearWard(p);
    }
}
