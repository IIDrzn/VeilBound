package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Dedicated input and selection. Existing cast pipeline owns learned dash mechanics. */
final class CombatControls {
    private static final String CHOICE="combat_dodge",ALT="combat_dodge_alternate";
    private static final AttributeModifier GUARD_SPEED=new AttributeModifier(MaxMod.id("combat_guard_speed"),-.50,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    private static final Map<ServerPlayer,State> STATES=new WeakHashMap<>();
    private static final class State {
        ServerLevel level;long guardUntil,readyAt,lastDodge=Long.MIN_VALUE,guardRaised=-100,dodgeSuccess=-100;
        boolean casting,guardPublished,basicReserve,badgeGuard;long nextBasicInput;int controls;
    }
    private CombatControls(){}
    private static State state(ServerPlayer p){
        State s=STATES.computeIfAbsent(p,k->new State());
        if(s.level!=p.level()){guardMovement(p,false);s.level=p.level();s.guardUntil=0;s.readyAt=0;s.lastDodge=Long.MIN_VALUE;s.guardRaised=-100;s.dodgeSuccess=-100;s.casting=false;s.guardPublished=false;s.basicReserve=false;s.nextBasicInput=0;}
        return s;
    }
    private static net.minecraft.nbt.CompoundTag dodgeBank(ServerPlayer p){
        var book=Spellbook.data(p);
        if(!HeavenlyRestriction.active(p))return book;
        var bank=book.getCompoundOrEmpty("hr_bindings");book.put("hr_bindings",bank);return bank;
    }
    static Spell selected(ServerPlayer p){
        if(!StarterQuest.allowed(p))return null;
        var bank=dodgeBank(p);
        String id=bank.getStringOr(CHOICE,HeavenlyRestriction.active(p)?Spell.HR_BURST_STEP.id:"");
        for(Spell spell:Spell.values())if(spell.movementDash()&&spell.id.equals(id)&&Spellbook.knows(p,spell))return spell;
        return null;
    }
    static boolean alternate(ServerPlayer p){
        Spell spell=selected(p);
        return spell!=null&&dodgeBank(p).getBooleanOr(ALT,false)&&Spellbook.canBind(p,spell,true);
    }
    static void sync(ServerPlayer p){
        Spell spell=selected(p);
        PacketDistributor.sendToPlayer(p,new MagicNetwork.DodgeSelection(spell==null?-1:spell.ordinal(),alternate(p)));
        FightingStyles.sync(p);
    }
    static boolean valid(ServerPlayer p){
        return p.isAlive()&&!CombatFlow.stunned(p)&&!p.isSpectator()&&!p.isSleeping()&&!CombatClashes.busy(p)
            &&!ClosedDomains.locked(p)&&!ClosedDomains.forming(p)&&!TemporalMagic.locked(p)
            &&!CursedMagic.taken(p)&&!VampireMagic.bat(p)&&!HollowRebirth.entering(p);
    }
    static boolean guarding(ServerPlayer p){
        State s=STATES.get(p);
        return !BindingVow.has(p,VowKind.UNTOUCHABLE)&&s!=null&&s.level==p.level()&&s.guardUntil>p.level().getGameTime()
            &&valid(p)&&!KaguneCombat.burrowing(p)&&!p.isUsingItem();
    }
    /** Slow movement relative to the player's current speed, without changing other modifiers. */
    private static void guardMovement(ServerPlayer p,boolean raised){
        var speed=p.getAttribute(Attributes.MOVEMENT_SPEED);
        if(speed==null)return;
        if(raised)speed.addOrUpdateTransientModifier(GUARD_SPEED);
        else speed.removeModifier(GUARD_SPEED.id());
    }
    private static void publish(ServerPlayer p,State s,boolean raised){
        if(!raised&&s.badgeGuard){s.badgeGuard=false;MagicCasting.recover(p,Spell.BADGE_GUARD);MagicNetwork.effect(p,MagicNetwork.Effect.FULLBRING_GUARD,p.position(),p.position(),0);}
        if(raised!=s.guardPublished)guardMovement(p,raised);
        s.guardPublished=raised;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new MagicNetwork.GuardState(p.getId(),
            raised?(int)Math.max(0,s.guardUntil-p.level().getGameTime()):0));
    }
    static void tick(ServerPlayer p){
        DodgeTechniques.tick(p);
        State s=STATES.get(p);if(s==null||s.level!=p.level()){guardMovement(p,false);return;}
        if(s.guardPublished&&(!guarding(p)||s.badgeGuard&&!Fullbring.badgeGuardReady(p))){s.guardUntil=0;publish(p,s,false);}
        if(s.badgeGuard&&guarding(p)){Vec3 at=Fullbring.badgeOrigin(p);MagicNetwork.effect(p,MagicNetwork.Effect.FULLBRING_GUARD,at,at.add(p.getLookAngle()),6);}
    }
    static void startTracking(PlayerEvent.StartTracking event){
        if(event.getEntity() instanceof ServerPlayer viewer&&event.getTarget() instanceof ServerPlayer p&&guarding(p)){
            State s=STATES.get(p);
            PacketDistributor.sendToPlayer(viewer,new MagicNetwork.GuardState(p.getId(),(int)Math.max(0,s.guardUntil-p.level().getGameTime())));
        }
    }
    static void resetDodgeRecovery(ServerPlayer p){State s=state(p);s.readyAt=0;s.basicReserve=false;s.nextBasicInput=0;}
    static void clearRingReserve(ServerPlayer p){state(p).basicReserve=false;MagicCasting.clearRingReserve(p);}
    private static boolean basicReady(ServerPlayer p,State s,long now){
        return now>=s.nextBasicInput&&(Spellbook.noCooldowns(p)||s.readyAt<=now||s.basicReserve&&BindingVow.extraDodge(p));
    }
    private static void spendBasic(ServerPlayer p,State s,long now,int ticks){
        if(s.readyAt>now&&!Spellbook.noCooldowns(p))s.basicReserve=false;
        else{s.readyAt=now+(Spellbook.noCooldowns(p)?0:ticks);s.basicReserve=!Spellbook.noCooldowns(p)&&BindingVow.extraDodge(p);}
        s.nextBasicInput=now+5;
    }
    private static int basicRecovery(ServerPlayer p){
        int ticks=EquipmentEnchantments.dodge(p,20);
        return HeavenlyRestriction.active(p)?HeavenlyRestriction.dodgeRecovery(p,ticks):FlowingScales.dodge(p,ticks);
    }
    private static boolean pursuitReady(ServerPlayer p,State s,long now){
        Spell selected=selected(p);
        return selected==null?basicReady(p,s,now):s.readyAt<=now&&MagicCasting.dodgeReady(p,selected);
    }
    static boolean castingDodge(ServerPlayer p){
        State s=STATES.get(p);return s!=null&&s.level==p.level()&&s.casting;
    }
    static Vec3 direction(ServerPlayer p){
        int bits=state(p).controls;
        Vec3 forward=Vec3.directionFromRotation(0,p.getYRot()),right=new Vec3(-forward.z,0,forward.x);
        Vec3 dir=forward.scale(((bits&1)!=0?1:0)-((bits&2)!=0?1:0))
            .add(right.scale(((bits&8)!=0?1:0)-((bits&4)!=0?1:0))).normalize();
        return dir.lengthSqr()<.01?forward.scale(-1):dir;
    }
    static boolean pathAllowed(ServerPlayer p,Vec3 end){
        return !CurtainVeils.deniesMovement(p.level(),p.position(),end)&&!CurtainVeils.noMagic(p.level(),end)
            &&ClosedDomains.barrier(p.level(),p.position(),end)==null;
    }
    static boolean approve(ServerPlayer p,Vec3 end){
        return pathAllowed(p,end)&&UtilityMagic.approveAirTeleport(p,end);
    }
    static void input(ServerPlayer p,MagicNetwork.DefenseInput input){
        State s=state(p);long now=p.level().getGameTime();
        if(input.action()==MagicNetwork.DefenseAction.RELEASE){s.guardUntil=0;if(s.guardPublished)publish(p,s,false);return;}
        if(!valid(p))return;
        if(KaguneCombat.burrowing(p)&&input.action()!=MagicNetwork.DefenseAction.SELECT)return;
        switch(input.action()){
            case SELECT -> {
                if(!StarterQuest.allowed(p))return;
                Spell spell=Spell.byIndex(input.value());boolean alt=(input.controls()&1)!=0;
                Spell prior=selected(p);
                var book=dodgeBank(p);
                if(input.value()==-1){if(HeavenlyRestriction.active(p))book.putString(CHOICE,"");else book.remove(CHOICE);book.remove(ALT);}
                else if(spell!=null&&spell.movementDash()&&Spellbook.canBind(p,spell,alt)){
                    book.putString(CHOICE,spell.id);book.putBoolean(ALT,alt);
                }else return;
                if(prior!=selected(p))clearRingReserve(p);
                MagicCasting.prunePreset(p);sync(p);
            }
            case GUARD -> {
                if(BindingVow.has(p,VowKind.UNTOUCHABLE))return;
                if(input.value()==1&&!Fullbring.badgeGuardReady(p))return;
                if(s.badgeGuard&&input.value()!=1){s.guardUntil=0;publish(p,s,false);}
                if((MagicCasting.relicAvailable(p)||input.value()!=1&&MagicCasting.heianHandsAvailable(p))&&!p.isUsingItem()&&FightingStyles.canDefend(p)){
                    FightingStyles.interrupt(p);
                    if(!guarding(p))s.guardRaised=now;
                    s.badgeGuard=input.value()==1;s.guardUntil=now+12;publish(p,s,true);
                }
            }
            case DODGE -> {
                if(s.lastDodge==now||p.isPassenger()||p.isFallFlying()||!MagicCasting.relicAvailable(p))return;
                // Buffer a dodge in the last four ticks before launcher contact.
                if(MeleeTechniques.busy(p)){MeleeTechniques.cancel(p);}
                if(pursuitReady(p,s,now)&&FightingStyles.bufferPursuit(p)){s.lastDodge=now;return;}
                if(!FightingStyles.canDefend(p))return;
                // A fresh launcher has its own one-use pursuit window; normal
                // dodge cooldown does not swallow this follow-up.
                if(pursuitReady(p,s,now)&&FightingStyles.pursue(p)){airPursuitUsed(p);return;}
                if(selected(p)==null?!basicReady(p,s,now):s.readyAt>now)return;
                FightingStyles.interrupt(p);
                s.lastDodge=now;s.guardUntil=0;if(s.guardPublished)publish(p,s,false);s.controls=input.controls()&63;
                Spell spell=selected(p);Vec3 from=p.position();float yaw=p.getYRot();
                if(spell!=null){
                    s.casting=true;
                    try{MagicCasting.cast(p,Spell.SLOT_COUNT,s.controls);}
                    finally{s.casting=false;}
                    if(!spell.advancedDodge()&&from.distanceToSqr(p.position())>.01){s.readyAt=now+5;s.dodgeSuccess=now;publishDodge(p,spell,from,yaw);CombatFlow.escapeAir(p);CombatMastery.dodge(p);}
                }else{
                    Vec3 end=from.add(AdvancedMagic.stepOffset(p,direction(p),2.6));
                    if(end.distanceToSqr(from)<.25||!approve(p,end))return;
                    if(HeavenlyRestriction.active(p))HeavenlyMotion.cancelAction(p);
                    boolean grounded=p.onGround();
                    p.teleportTo(end.x,end.y,end.z);
                    if(HeavenlyRestriction.active(p))HeavenlySupreme.displacement(p,from,end,grounded);
                    spendBasic(p,s,now,basicRecovery(p));s.dodgeSuccess=now;publishDodge(p,null,from,yaw);CombatFlow.escapeAir(p);CombatMastery.dodge(p);
                }
            }
            case RELEASE -> {}
        }
    }
    private static void publishDodge(ServerPlayer p,Spell spell,Vec3 from,float yaw){
        Vec3 movement=p.position().subtract(from).multiply(1,0,1).normalize();
        if(movement.lengthSqr()<.01)movement=direction(p);
        publishDodgeVector(p,spell,movement,yaw);
    }
    static void completeAdvanced(ServerPlayer p,Spell spell,Vec3 movement){
        State s=state(p);long now=p.level().getGameTime();s.readyAt=now+5;s.dodgeSuccess=now;
        publishDodgeVector(p,spell,movement,p.getYRot());CombatFlow.escapeAir(p);CombatMastery.dodge(p);
    }
    private static void publishDodgeVector(ServerPlayer p,Spell spell,Vec3 movement,float yaw){
        // Send actual world displacement. Body yaw can differ from aim yaw during lock-on.
        movement=movement.multiply(1,0,1).normalize();
        int ticks=spell==Spell.FLASH_STEP?6:spell==Spell.SONIDO?7:spell==Spell.BRINGER_LIGHT?10:spell==Spell.HIRENKYAKU?12:spell==Spell.AEGIS_STEP?9:spell==Spell.KAGUNE_VAULT?18:10;
        BloodMagic.onDodge(p,ticks);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new MagicNetwork.DodgeMotion(p.getId(),spell==null?-1:spell.ordinal(),(float)movement.x,(float)movement.z,ticks));
    }
    static void airPursuitUsed(ServerPlayer p){
        State s=state(p);long now=p.level().getGameTime();
        s.lastDodge=now;s.guardUntil=0;
        Spell spell=selected(p);int ticks=spell==null?basicRecovery(p):Spellbook.cooldown(p,spell);
        if(spell!=null){MagicCasting.pursuitRecovery(p,spell,ticks);Spellbook.practice(p,spell);s.readyAt=now+5;}
        else spendBasic(p,s,now,ticks);
        s.dodgeSuccess=now;
        publishDodgeVector(p,spell,CombatFlow.pursuitDirection(p),p.getYRot());
        BloodMagic.refine(p);
        CombatMastery.dodge(p);
        if(s.guardPublished)publish(p,s,false);
    }
    static void pursuitTrail(ServerPlayer p,Vec3 from,Vec3 to,boolean initial){
        if(HeavenlyRestriction.active(p)){MagicNetwork.effect(p,MagicNetwork.Effect.HR_STEP,from,to,1);return;}
        Spell spell=selected(p);
        MagicNetwork.Effect effect=spell==null?MagicNetwork.Effect.COMBAT_PURSUIT:switch(spell){
            case FLASH_STEP -> MagicNetwork.Effect.FLASH;
            case SONIDO -> MagicNetwork.Effect.SONIDO;
            case BRINGER_LIGHT -> MagicNetwork.Effect.FULLBRING_STEP;
            case WIND_STEP -> MagicNetwork.Effect.WIND_STEP;
            case SUBSTITUTION,SHADOW_STEP -> MagicNetwork.Effect.TRANSMISSION_ECHO;
            case KAGUNE_VAULT -> MagicNetwork.Effect.DODGE_KAGUNE;
            default -> MagicNetwork.Effect.COMBAT_PURSUIT;
        };
        if(spell==Spell.BRINGER_LIGHT)MagicNetwork.effect(p,effect,from,to,(Fullbring.active(p)?2:1)*(p.onGround()?1:-1));
        else if(spell==Spell.WIND_STEP)MagicNetwork.studioEffect(p,effect,from.add(0,.8,0),to.add(0,.8,0),1,MagicNetwork.VisualOrigin.WIND_STEP,-1);
        else MagicNetwork.effect(p,effect,from.add(0,.8,0),to.add(0,.8,0),1);
        if(initial&&spell==Spell.FLASH_STEP)p.level().playSound(null,p.blockPosition(),MaxMod.FLASH_STEP_SOUND.get(),net.minecraft.sounds.SoundSource.PLAYERS,1.05f,1.12f);
        if(initial&&spell==Spell.SONIDO)p.level().playSound(null,p.blockPosition(),MaxMod.SONIDO_SOUND.get(),net.minecraft.sounds.SoundSource.PLAYERS,1.05f,1);
        if(initial&&spell==Spell.CURSED_REINFORCEMENT_STEP)MagicNetwork.effect(p,MagicNetwork.Effect.DODGE_CURSED_AURA,from,from.add(0,p.getBbHeight(),0),(HeianSupreme.active(p)||(Accessories.wornKinds(p)&Accessories.MARK)!=0)?-1:1);
    }
    static boolean blocksFrom(ServerPlayer p,Vec3 origin){
        if(!guarding(p)||BloodMagic.active(p))return false;
        Vec3 toward=origin.subtract(p.position()).multiply(1,0,1).normalize();
        return toward.dot(Vec3.directionFromRotation(0,p.getYRot()))>.35;
    }
    static boolean perfectGuard(ServerPlayer p){
        State s=STATES.get(p);return guarding(p)&&s!=null&&p.level().getGameTime()-s.guardRaised<=4;
    }
    static void breakGuard(ServerPlayer p){
        State s=STATES.get(p);if(s!=null){s.guardUntil=0;if(s.guardPublished)publish(p,s,false);}
    }
    static boolean recentDodge(ServerPlayer p,long now){State s=STATES.get(p);if(s==null||now-s.dodgeSuccess>10||now<s.dodgeSuccess)return false;s.dodgeSuccess=-100;return true;}
    static boolean heianGuardAttack(ServerPlayer p){
        State s=STATES.get(p);
        return guarding(p)&&s!=null&&!s.badgeGuard&&HeianSupreme.bareHands(p)&&MagicCasting.heianHandsAvailable(p);
    }
    static void attack(AttackEntityEvent e){
        if(e.getEntity() instanceof ServerPlayer p&&(CombatFlow.stunned(p)||KaguneCombat.burrowing(p)
            ||guarding(p)&&!heianGuardAttack(p)||BetterCombatBridge.loaded()&&castingDodge(p)))e.setCanceled(true);
    }
    static void damage(LivingIncomingDamageEvent e){
        if(e.isCanceled()||e.getAmount()<=0||!(e.getEntity() instanceof ServerPlayer p)||!guarding(p)
            ||p.isUsingItem()||BloodMagic.active(p)||e.getSource().is(DamageTypeTags.BYPASSES_SHIELD)
            ||e.getSource().getEntity()==null||e.getSource().getSourcePosition()==null)return;
        if(blocksFrom(p,e.getSource().getSourcePosition())){
            State s=state(p);boolean perfect=p.level().getGameTime()-s.guardRaised<=4;
            e.setAmount(e.getAmount()*(perfect?.15f:.40f));
            Vec3 guard = p.getEyePosition().add(0, -.42, 0).add(p.getLookAngle().scale(.44));
            HollowReiatsu.emit(p, HollowReiatsu.Beat.GUARD, guard, e.getSource().getSourcePosition());
            if(s.badgeGuard)Spellbook.practice(p,Spell.BADGE_GUARD);
            if(perfect&&e.getSource().getEntity() instanceof LivingEntity attacker){CombatMastery.defense(p,attacker,3);TrueVastoLorde.perfectGuard(p,attacker);}
        }
    }
    static void logout(PlayerEvent.PlayerLoggedOutEvent e){
        if(e.getEntity() instanceof ServerPlayer p){guardMovement(p,false);STATES.remove(p);DodgeTechniques.clear(p);}
    }
}
