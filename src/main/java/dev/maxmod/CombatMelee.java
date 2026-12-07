package dev.maxmod;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;

/** Queue only eligible opposing supernatural melee; preserve the native attack event/damage pipeline. */
final class CombatMelee {
    private static final Set<ServerPlayer> REPLAY=Collections.newSetFromMap(new WeakHashMap<>());
    static boolean replaying(ServerPlayer player){return REPLAY.contains(player);}
    static void attack(AttackEntityEvent e){
        if(CombatMode.STYLES_VAULTED)return;
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||REPLAY.contains(p)||FightingStyles.impacting(p)||!(e.getTarget() instanceof LivingEntity target))return;
        if(CombatClashes.busy(p)){e.setCanceled(true);return;}
        // Better Combat owns its native attack/combo context. Delaying and
        // replaying Player.attack later loses that context (including offhand).
        // Keep native hit/damage listeners; only bypass this optional queue.
        if(net.neoforged.fml.ModList.get().isLoaded("bettercombat"))return;
        if(!CombatInteractionBalance.enabled()||!CombatInteractionBalance.linesEnabled()||!CombatInteractionBalance.clashesEnabled())return;
        if(!CombatClashes.valid(p,p.level())||!CombatInteractions.hostile(p,target)||!AdvancedMagic.canHit(p,target)||!p.hasLineOfSight(target))return;
        if(BloodMagic.active(p)||BankaiRelics.active(p)||HollowRebirth.active(p)||EyeMagic.manifested(p))return;
        var held=p.getMainHandItem();boolean sword=held.is(MaxMod.ASAUCHI.get())&&AsauchiItem.wield(p,held);
        boolean divergent=ExpansionMagic.divergentActive(p), wind=WindTechniques.empowersPunch(p,target);
        if(!sword&&!divergent&&!wind&&!(held.isEmpty()&&Spellbook.knows(p,Spell.CURSED_ENERGY)))return;
        if(CombatClashes.pending(p,CombatInteractions.Delivery.MELEE)){e.setCanceled(true);return;}
        Vec3 at=p.getEyePosition().add(0,-.35,0),end=target.getBoundingBox().getCenter();if(at.distanceToSqr(end)>36)return;
        var item=held.getItem();var level=p.level();float power=(float)Math.max(8,p.getAttributeValue(Attributes.ATTACK_DAMAGE)*(.6+.4*p.getAttackStrengthScale(.5f))+(divergent?ExpansionMagic.meleeInteractionBonus(p,target):wind?5:sword?4:2));
        Spell spell=divergent?Spell.DIVERGENT_FIST:wind?Spell.AIR_FIST:sword?Spell.GETSUGA_TENSHO:Spell.CURSED_ENERGY;
        e.setCanceled(true);
        CombatClashes.submit(p,spell,CombatInteractions.Delivery.MELEE,CombatInteractions.material(spell),at,end,.65,power,true,()->{
            if(!CombatClashes.valid(p,level)||!target.isAlive()||target.level()!=level||!AdvancedMagic.canHit(p,target)||!p.hasLineOfSight(target)||p.getMainHandItem().getItem()!=item||p.distanceToSqr(target)>36)return;
            Vec3 from=p.getEyePosition(),to=target.getBoundingBox().getCenter();if(CombatInteractions.lineLimit(level,p,from,to).distanceToSqr(to)>.04)return;
            REPLAY.add(p);try{p.attack(target);}finally{REPLAY.remove(p);}
        });
    }
}
