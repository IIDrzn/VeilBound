package dev.maxmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Independent ice mastery path; no new resource meter or permanent terrain changes. */
final class IceMagic {
    private record Ward(net.minecraft.server.level.ServerLevel level,long until){}
    private static final java.util.Map<ServerPlayer,Ward> WARDS=new java.util.WeakHashMap<>();
    private IceMagic(){}
    static void clear(ServerPlayer p){WARDS.remove(p);}
    static void tick(ServerPlayer p){
        Ward w=WARDS.get(p);if(w==null)return;
        long now=p.level().getGameTime();
        if(w.level()!=p.level()||now>=w.until()||!p.isAlive()||p.isSpectator()||!p.hasEffect(MobEffects.RESISTANCE)||!Spellbook.knows(p,Spell.FROST_WARD)){clear(p);return;}
        if(now%5==0){Vec3 at=p.position();MagicNetwork.effect(p,MagicNetwork.Effect.FROST_WARD,at,at.add(0,1.9,0),1.1f);}
    }
    static boolean handles(Spell s){return switch(s){
        case FROST_NOVA,FROST_WARD,GLACIAL_SURGE,WHITEOUT -> true;
        default -> false;
    };}
    static void unlock(ServerPlayer player,CompoundTag book){
        for(Spell s:new Spell[]{Spell.FROST_NOVA,Spell.FROST_WARD,Spell.GLACIAL_SURGE,Spell.WHITEOUT}){
            if(book.getBooleanOr(s.id,false))continue;
            var rule=TechniqueProgression.forSpell(s);
            if(!rule.requirements().stream().allMatch(r->Spellbook.knows(player,r.spell())&&Spellbook.masteryCredits(player,r.spell())>=r.credits()))continue;
            book.putBoolean(s.id,true);
            player.sendSystemMessage(Component.translatable("message.maxmod.learned",s.nameText()),true);
        }
    }
    static boolean cast(ServerPlayer p,Spell s){
        Vec3 feet=p.position(), origin=p.getEyePosition().add(p.getLookAngle().scale(.25));
        var level=p.level();
        if(s==Spell.FROST_WARD){
            int duration=Math.min(120,Spellbook.duration(p,s,80));
            if(!p.addEffect(new MobEffectInstance(MobEffects.RESISTANCE,duration,0,false,false,true)))return false;
            WARDS.put(p,new Ward(level,level.getGameTime()+duration));
            MagicNetwork.effect(p,MagicNetwork.Effect.FROST_WARD,feet,feet.add(0,1.9,0),1.1f);
            Spellbook.practice(p,s);
            level.playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.8f,.85f);
            return true;
        }
        boolean corridor=s==Spell.GLACIAL_SURGE;
        float radius=s==Spell.FROST_NOVA?3.5f:s==Spell.WHITEOUT?7f:1.4f;
        Vec3 end=corridor?AdvancedMagic.traceAttack(p,origin,origin.add(p.getLookAngle().scale(13))):feet.add(0,1,0);
        if(corridor&&end.distanceToSqr(origin)<.5)return false;
        Vec3 center=corridor?origin:feet.add(0,.65,0);
        AABB bounds=new AABB(center,corridor?end:center).inflate(radius);
        var budget=new PvPBalance.Cast(s);
        boolean trained=false;
        for(LivingEntity target:level.getEntitiesOfClass(LivingEntity.class,bounds,e->(e instanceof Enemy||e instanceof ServerPlayer)&&AdvancedMagic.canHit(p,e))){
            Vec3 at=target.getBoundingBox().getCenter();
            Vec3 axis=end.subtract(origin);
            double along=corridor?Math.clamp(at.subtract(origin).dot(axis)/axis.lengthSqr(),0,1):0;
            Vec3 nearest=corridor?origin.add(axis.scale(along)):center;
            if(at.distanceToSqr(nearest)>radius*radius||!p.hasLineOfSight(target)
                ||ExpansionMagic.shielded(level,p,origin,target)
                ||ClosedDomains.barrier(level,origin,at)!=null
                ||CurtainVeils.projectileHit(level,origin,at)!=null)continue;
            float base=s==Spell.FROST_NOVA?6:s==Spell.GLACIAL_SURGE?12:15;
            if(!budget.hit(level,target,AdvancedMagic.damage(level,HuecoMagic.CERO_DAMAGE,p,origin),s.damage(p,base,target)))continue;
            boolean limited=target instanceof ServerPlayer||target instanceof HollowMob h&&h.kind().boss();
            int slow=limited?25:s==Spell.WHITEOUT?85:50;
            AccessoryEffects.protectedEffect(target,new MobEffectInstance(MobEffects.SLOWNESS,slow,limited?0:1,false,false,true));
            trained|=target instanceof Enemy;
        }
        if(trained)Spellbook.practice(p,s);
        var effect=s==Spell.FROST_NOVA?MagicNetwork.Effect.FROST_NOVA:corridor?MagicNetwork.Effect.GLACIAL_SURGE:MagicNetwork.Effect.WHITEOUT;
        MagicNetwork.effect(p,effect,corridor?origin:feet,end,radius);
        level.playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,1f,s==Spell.WHITEOUT?.55f:.9f);
        return true;
    }
}
