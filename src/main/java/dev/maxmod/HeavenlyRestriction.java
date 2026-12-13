package dev.maxmod;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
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
    // Five stages follow the same milestones as the Matrix. No separate XP or energy pool.
    static int stage(ServerPlayer p){
        return stageFor(active(p),m->knows(p,m.spell())&&m.spell().disciplineMasteryRank(Spellbook.masteryCredits(p,m.spell()))>=m.rank());
    }
    public static int stageFor(boolean restricted,java.util.function.Predicate<DisciplineStages.Milestone> meets){
        if(!restricted)return 0;
        int stage=0;
        for(var path:DisciplineStages.PATHS){
            if(!path.discipline().equals("Heavenly Restriction"))continue;
            for(var milestone:path.milestones()){
                if(!meets.test(milestone))break;
                stage++;
            }
            break;
        }
        return Math.clamp(stage,1,5);
    }
    public static String stageName(int stage){
        return switch(stage){case 1->"Restricted";case 2->"Enhanced";case 3->"Superhuman";case 4->"Transcendent";case 5->"Perfected";default->"Inactive";};
    }
    public static int senseRange(int stage){return stage>=3?10+4*(Math.min(5,stage)-3):0;}
    static int dodgeRecovery(ServerPlayer p,int ticks){
        int stage=stage(p);
        return stage==0||ticks<=0?ticks:Math.max(1,Math.round(ticks*(1f-.04f*stage)));
    }
    static float defense(ServerPlayer p){return .04f*stage(p);}
    static String report(ServerPlayer p){
        int stage=stage(p);
        if(stage==0)return "Heavenly Restriction inactive";
        return "Heavenly Restriction: "+stageName(stage)+" ("+stage+"/5) | melee +"+(stage*6)+"% | speed +"+(stage*4)+"% | hostile damage reduction "+(stage*4)+"% | knockback resistance +"+(stage*5)+"% | dodge recovery -"+(stage*4)+"%"+(stage>=4?" | Enhanced Regeneration":"")+(knows(p,Spell.HR_BURST_STEP)?" | Perfect Dodge":"")+(stage>=3?" | Heightened Senses "+senseRange(stage)+" blocks":"")+(HeavenlySupreme.active(p)?" | Absolute Physique "+((HeavenlySupreme.remaining(p)+19)/20)+"s":knows(p,Spell.HR_ABSOLUTE_PHYSIQUE)?" | Absolute Physique unlocked":"");
    }
    public static boolean active(ServerPlayer p){return BindingVow.has(p,VowKind.HEAVENLY_RESTRICTION);}
    public static boolean handles(Spell s){return s!=null&&switch(s){case HR_PRESSURE_STRIKE,HR_BURST_STEP,HR_IRON_STANCE,HR_SKYBREAK,HR_RISING_IMPACT,HR_AIR_CANNON,HR_COUNTER_STANCE,HR_FLASH_ASSAULT,HR_METEOR_CRASH,HR_WALL_KICK,HR_GROUND_RUPTURE,HR_LIMIT_BREAK,HR_ABSOLUTE_PHYSIQUE->true;default->false;};}
    public static boolean permits(boolean restricted,Spell s){return s!=null&&handles(s)==restricted;}
    public static String loadoutKey(boolean restricted){return restricted?"hr_loadouts":"matrix_loadouts";}
    static boolean knows(ServerPlayer p,Spell s){return s==Spell.HR_PRESSURE_STRIKE||Spellbook.data(p).getBooleanOr(s.id,false);}
    static void unlock(ServerPlayer p,CompoundTag book){
        book.putBoolean(Spell.HR_PRESSURE_STRIKE.id,true);
        for(Spell s:Spell.values()){
            if(!handles(s)||s==Spell.HR_PRESSURE_STRIKE)continue;
            if(book.getBooleanOr(s.id,false))continue;
            if(!TechniqueProgression.forSpell(s).requirements().stream().allMatch(r->knows(p,r.spell())&&Spellbook.masteryCredits(p,r.spell())>=r.credits()))continue;
            book.putBoolean(s.id,true);
            p.sendSystemMessage(Component.translatable("message.maxmod.learned",s.nameText()),true);
        }
    }
    static void enter(ServerPlayer p){ENFORCED.remove(p);HeavenlyReflexes.clear(p);HeavenlyMotion.clear(p);enforce(p);}
    static void enforce(ServerPlayer p){
        if(ENFORCED.get(p)==p.level())return;
        ENFORCED.put(p,p.level());
        HeavenlyMotion.clear(p);
        HeavenlySupreme.clear(p);
        HeavenlyReflexes.clear(p);
        HeavenlyPhysiology.clear(p);
        var book=Spellbook.data(p);var bank=book.getCompoundOrEmpty("hr_bindings");
        if(!bank.getBooleanOr("initialized",false)){bank.putBoolean("initialized",true);bank.putString("slot0",Spell.HR_PRESSURE_STRIKE.id);book.put("hr_bindings",bank);}
        unlock(p,book);
        HeavenlyPhysiology.refresh(p);
        MagicCasting.suppress(p);BankaiRelics.clear(p);SoulReaperShikai.restrict(p);Dangai.cancel(p);SpellReplay.restrict(p);AccessoryEffects.restrict(p);MeleeTechniques.cancel(p);FightingStyles.interrupt(p);CombatControls.breakGuard(p);CombatControls.clearRingReserve(p);
    }
    static void leave(ServerPlayer p){ENFORCED.remove(p);HeavenlyPhysiology.clear(p);HeavenlyReflexes.clear(p);HeavenlyMotion.clear(p);HeavenlySupreme.clear(p);MagicCasting.interruptCast(p);}
    private static final ThreadLocal<ServerPlayer> TECHNIQUE_HIT=new ThreadLocal<>();
    static boolean techniqueHit(ServerPlayer p){return TECHNIQUE_HIT.get()==p;}
    static boolean hit(ServerPlayer p,Spell s,PvPBalance.Cast budget,LivingEntity target,float raw){
        ServerPlayer prior=TECHNIQUE_HIT.get();
        TECHNIQUE_HIT.set(p);
        try{return budget.hit(p.level(),target,p.damageSources().playerAttack(p),s.damage(p,raw*(HeavenlySupreme.active(p)&&target instanceof Enemy?1.20f:1f),target));}
        finally{if(prior==null)TECHNIQUE_HIT.remove();else TECHNIQUE_HIT.set(prior);}
    }
    static boolean targetAllowed(ServerPlayer p,LivingEntity e,Vec3 origin){
        Vec3 at=e.getBoundingBox().getCenter();
        return (e instanceof Enemy||e instanceof ServerPlayer)&&AdvancedMagic.canHit(p,e)&&p.hasLineOfSight(e)
                &&CurtainVeils.projectileHit(p.level(),origin,at)==null&&ClosedDomains.barrier(p.level(),origin,at)==null&&!ExpansionMagic.shielded(p.level(),p,origin,e);
    }
    static double corridorDistance(Vec3 origin,Vec3 end,Vec3 point){
        Vec3 axis=end.subtract(origin);double length=axis.lengthSqr();
        return point.distanceToSqr(length<1e-8?origin:origin.add(axis.scale(Math.clamp(point.subtract(origin).dot(axis)/length,0,1))));
    }
    static boolean cast(ServerPlayer p,Spell s){
        if(!active(p)||!handles(s)||!Spellbook.knows(p,s))return false;
        if(HeavenlyMotion.busy(p)&&s!=Spell.HR_BURST_STEP)return false;
        if(s==Spell.HR_ABSOLUTE_PHYSIQUE)return HeavenlySupreme.cast(p);
        if(HeavenlyMotion.handles(s))return HeavenlyMotion.cast(p,s);
        Vec3 feet=p.position(),look=p.getLookAngle(),eye=p.getEyePosition();ServerLevel level=p.level();
        if(s==Spell.HR_BURST_STEP){
            if(!CombatControls.castingDodge(p)||p.isPassenger()||p.isFallFlying()||p.isUsingItem()||p.getAbilities().flying)return false;
            Vec3 offset=AdvancedMagic.stepOffset(p,CombatControls.direction(p),3.5);
            Vec3 end=feet.add(offset);
            if(offset.lengthSqr()<.25||!CombatControls.approve(p,end))return false;
            HeavenlyMotion.cancelAction(p);
            boolean grounded=p.onGround();
            p.teleportTo(end.x,end.y,end.z);
            HeavenlySupreme.displacement(p,feet,end,grounded);
            CombatControls.completeAdvanced(p,s,offset);
            HeavenlyReflexes.arm(p);
            MagicNetwork.effect(p,MagicNetwork.Effect.HR_STEP,feet,end,1);
            Spellbook.practice(p,s);
        }else if(s==Spell.HR_COUNTER_STANCE){
            if(!p.onGround()||!HeavenlyReflexes.brace(p))return false;
            MagicNetwork.effect(p,MagicNetwork.Effect.HR_COUNTER,feet,feet.add(0,1.8,0),1);
        }else if(s==Spell.HR_RISING_IMPACT){
            Vec3 origin=eye.add(look.scale(.15)),end=AdvancedMagic.traceAttack(p,origin,origin.add(look.scale(3.2)));
            var targets=level.getEntitiesOfClass(LivingEntity.class,new AABB(origin,end).inflate(.9),e->targetAllowed(p,e,origin))
                    .stream().filter(e->corridorDistance(origin,end,e.getBoundingBox().getCenter())<=.81)
                    .min(java.util.Comparator.comparingDouble(e->p.distanceToSqr(e))).orElse(null);
            if(targets==null)return false;
            var budget=new PvPBalance.Cast(s);
            if(!hit(p,s,budget,targets,8))return false;
            CombatFlow.landed(p,targets,"launcher",8);
            Vec3 at=targets.getBoundingBox().getCenter();
            MagicNetwork.effect(p,MagicNetwork.Effect.HR_RISING,at,at.add(0,2.4,0),.85f);
            if(targets instanceof Enemy)Spellbook.practice(p,s);
        }else if(s==Spell.HR_IRON_STANCE){
            if(!HeavenlyPhysiology.brace(p,Math.min(100,Spellbook.duration(p,s,65))))return false;
            MagicNetwork.effect(p,MagicNetwork.Effect.HR_BRACE,feet,feet.add(0,1.8,0),1.0f);Spellbook.practice(p,s);
        }else{
            boolean area=s==Spell.HR_SKYBREAK,cannon=s==Spell.HR_AIR_CANNON;float radius=area?5:cannon?.85f:1.15f;
            Vec3 origin=area?feet.add(0,.65,0):eye.add(look.scale(.15));
            Vec3 end=area?origin:AdvancedMagic.traceAttack(p,origin,origin.add(look.scale(cannon?14:5)));
            if(!area&&end.distanceToSqr(origin)<.2)return false;
            var budget=new PvPBalance.Cast(s);boolean trained=false;
            for(LivingEntity target:level.getEntitiesOfClass(LivingEntity.class,new AABB(origin,end).inflate(radius),e->(e instanceof Enemy||e instanceof ServerPlayer)&&AdvancedMagic.canHit(p,e))){
                Vec3 at=target.getBoundingBox().getCenter();
                if(corridorDistance(origin,end,at)>radius*radius||!targetAllowed(p,target,origin))continue;
                if(!hit(p,s,budget,target,area?14:cannon?11:7))continue;
                CombatFlow.landed(p,target,"light",6);
                trained|=target instanceof Enemy;
            }
            if(trained)Spellbook.practice(p,s);
            MagicNetwork.effect(p,area?MagicNetwork.Effect.HR_SHOCKWAVE:cannon?MagicNetwork.Effect.HR_CANNON:MagicNetwork.Effect.HR_PRESSURE,area?feet:origin,area?feet.add(0,1,0):end,radius);
        }
        level.playSound(null,p.blockPosition(),SoundEvents.PLAYER_ATTACK_SWEEP,SoundSource.PLAYERS,.8f,s==Spell.HR_SKYBREAK?.65f:1.0f);
        return true;
    }
}
