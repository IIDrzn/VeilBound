package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.ModList;

/**
 * Optional integration at the native attack event boundary.
 * Never invoke Player.attack, reset cooldowns, or register another damage handler.
 * Better Combat owns target acquisition, animation, hand selection and cadence.
 */
final class BetterCombatBridge {
    private BetterCombatBridge(){}
    static boolean loaded(){return ModList.get().isLoaded("bettercombat");}

    static boolean accepts(ServerPlayer p, LivingEntity target){
        if(!CombatControls.valid(p)||CombatControls.guarding(p)&&!CombatControls.heianGuardAttack(p)||CombatControls.castingDodge(p)
                ||HeianSupreme.entering(p)||BankaiRelics.busy(p))return false;
        // The upstream offhand attack temporarily swaps its actual attacking stack
        // into main hand. Test this stack at the native attack boundary.
        var stack=p.getMainHandItem();
        if(stack.is(MaxMod.ASAUCHI.get())&&!AsauchiItem.wield(p,stack))return false;
        // Prevent cross-domain hits, including secondary sweep targets.
        return target.level()==p.level()&&ClosedDomains.barrier(p.level(),p.getEyePosition(),target.getBoundingBox().getCenter())==null;
    }

    static boolean routeTarget(ServerPlayer p,LivingEntity target){
        if(!target.isAlive()||target.level()!=p.level()||!AdvancedMagic.canHit(p,target)
                ||!p.hasLineOfSight(target)||target instanceof ServerPlayer other&&!CombatInteractions.hostile(p,other))return false;
        // Route effects only; normal weapon damage keeps the upstream hitbox.
        // Bound supernatural launch/pursuit to the existing six-block melee ceiling.
        var box=target.getBoundingBox();Vec3 eye=p.getEyePosition();
        Vec3 near=new Vec3(Math.clamp(eye.x,box.minX,box.maxX),Math.clamp(eye.y,box.minY,box.maxY),Math.clamp(eye.z,box.minZ,box.maxZ));
        return eye.distanceToSqr(near)<=36&&ClosedDomains.barrier(p.level(),eye,near)==null;
    }
}
