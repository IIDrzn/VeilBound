package dev.maxmod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.AABB;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/** Reversible covenant, independent physical progression. */
public final class HeavenlyRestriction {
    private static final java.util.Map<ServerPlayer,ServerLevel> ENFORCED=new java.util.WeakHashMap<>();
    private HeavenlyRestriction(){}
    public static boolean active(ServerPlayer p){return BindingVow.has(p,VowKind.HEAVENLY_RESTRICTION);}
    public static boolean handles(Spell s){return s!=null&&switch(s){case HR_PRESSURE_STRIKE,HR_BURST_STEP,HR_IRON_STANCE,HR_SKYBREAK->true;default->false;};}
    public static boolean permits(boolean restricted,Spell s){return s!=null&&handles(s)==restricted;}
    public static String loadoutKey(boolean restricted){return restricted?"hr_loadouts":"matrix_loadouts";}
    static boolean knows(ServerPlayer p,Spell s){return s==Spell.HR_PRESSURE_STRIKE||Spellbook.data(p).getBooleanOr(s.id,false);}
    static void unlock(ServerPlayer p,CompoundTag book){
        book.putBoolean(Spell.HR_PRESSURE_STRIKE.id,true);
        for(Spell s:new Spell[]{Spell.HR_BURST_STEP,Spell.HR_IRON_STANCE,Spell.HR_SKYBREAK}){
            if(book.getBooleanOr(s.id,false))continue;
            if(!TechniqueProgression.forSpell(s).requirements().stream().allMatch(r->knows(p,r.spell())&&Spellbook.masteryCredits(p,r.spell())>=r.credits()))continue;
            book.putBoolean(s.id,true);
            p.sendSystemMessage(Component.translatable("message.maxmod.learned",s.nameText()),true);
        }
    }
    static void enter(ServerPlayer p){ENFORCED.remove(p);enforce(p);}
    static void enforce(ServerPlayer p){
        if(ENFORCED.get(p)==p.level())return;
        ENFORCED.put(p,p.level());
        var book=Spellbook.data(p);var bank=book.getCompoundOrEmpty("hr_bindings");
        if(!bank.getBooleanOr("initialized",false)){bank.putBoolean("initialized",true);bank.putString("slot0",Spell.HR_PRESSURE_STRIKE.id);book.put("hr_bindings",bank);}
        unlock(p,book);
        MagicCasting.suppress(p);BankaiRelics.clear(p);SoulReaperShikai.restrict(p);Dangai.cancel(p);SpellReplay.restrict(p);AccessoryEffects.restrict(p);MeleeTechniques.cancel(p);FightingStyles.interrupt(p);CombatControls.breakGuard(p);CombatControls.clearRingReserve(p);
    }
    static void leave(ServerPlayer p){ENFORCED.remove(p);MagicCasting.interruptCast(p);}
    static boolean cast(ServerPlayer p,Spell s){
        if(!active(p)||!handles(s)||!Spellbook.knows(p,s))return false;
        Vec3 feet=p.position(),look=p.getLookAngle(),eye=p.getEyePosition();ServerLevel level=p.level();
        if(s==Spell.HR_BURST_STEP){
            if(p.isPassenger()||p.isFallFlying()||!p.onGround())return false;
            Vec3 dir=Vec3.directionFromRotation(0,p.getYRot());
            Vec3 end=AdvancedMagic.traceAttack(p,feet.add(0,.5,0),feet.add(dir.scale(3)).add(0,.5,0));
            if(end.distanceToSqr(feet.add(0,.5,0))<2||!CombatControls.pathAllowed(p,end))return false;
            p.setDeltaMovement(dir.scale(1.15).add(0,.16,0));p.hurtMarked=true;
            MagicNetwork.effect(p,MagicNetwork.Effect.HR_STEP,feet,feet.add(dir.scale(2.8)),1);
            Spellbook.practice(p,s);
        }else if(s==Spell.HR_IRON_STANCE){
            if(!p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,Math.min(100,Spellbook.duration(p,s,65)),0,false,false,true)))return false;
            MagicNetwork.effect(p,MagicNetwork.Effect.HR_BRACE,feet,feet.add(0,1.8,0),1.0f);Spellbook.practice(p,s);
        }else{
            boolean area=s==Spell.HR_SKYBREAK;float radius=area?5:1.15f;
            Vec3 origin=area?feet.add(0,.65,0):eye.add(look.scale(.15));
            Vec3 end=area?origin:AdvancedMagic.traceAttack(p,origin,origin.add(look.scale(5)));
            if(!area&&end.distanceToSqr(origin)<.2)return false;
            var budget=new PvPBalance.Cast(s);boolean trained=false;
            for(LivingEntity target:level.getEntitiesOfClass(LivingEntity.class,new AABB(origin,end).inflate(radius),e->(e instanceof Enemy||e instanceof ServerPlayer)&&AdvancedMagic.canHit(p,e))){
                Vec3 at=target.getBoundingBox().getCenter(),axis=end.subtract(origin);
                Vec3 nearest=area?origin:origin.add(axis.scale(Math.clamp(at.subtract(origin).dot(axis)/axis.lengthSqr(),0,1)));
                if(at.distanceToSqr(nearest)>radius*radius||!p.hasLineOfSight(target)||CurtainVeils.projectileHit(level,origin,at)!=null||ClosedDomains.barrier(level,origin,at)!=null||ExpansionMagic.shielded(level,p,origin,target))continue;
                if(!budget.hit(level,target,p.damageSources().playerAttack(p),s.damage(p,area?14:7,target)))continue;
                trained|=target instanceof Enemy;
            }
            if(trained)Spellbook.practice(p,s);
            MagicNetwork.effect(p,area?MagicNetwork.Effect.HR_SHOCKWAVE:MagicNetwork.Effect.HR_PRESSURE,area?feet:origin,area?feet.add(0,1,0):end,radius);
        }
        level.playSound(null,p.blockPosition(),SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,.8f,s==Spell.HR_SKYBREAK?.65f:1.0f);
        return true;
    }
}
