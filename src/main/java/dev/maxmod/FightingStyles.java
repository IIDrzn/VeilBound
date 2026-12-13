package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** One server-timed native attack per accepted action, preserving vanilla/passive listeners. */
final class FightingStyles {
    private static final String KEY="fighting_style";
    private record NativeHit(ServerLevel level,LivingEntity target,long tick,String route){}
    private static final Map<ServerPlayer,NativeHit> NATIVE_HITS=new WeakHashMap<>();
    private static final Map<ServerPlayer,Long> NATIVE_ROUTE_TICK=new WeakHashMap<>();
    private record NativeCombo(ServerLevel level,long expires,int hits){}
    private static final Map<ServerPlayer,NativeCombo> NATIVE_COMBOS=new WeakHashMap<>();
    private static final int NATIVE_WINDOW=35;
    private static final int BUFFER=6,CHAIN_WINDOW=22;
    private record LastHit(ServerPlayer attacker,long tick){}
    private static final Map<LivingEntity,LastHit> LAST_HIT=new WeakHashMap<>();
    private static final java.util.Set<ServerPlayer> IMPACT=java.util.Collections.newSetFromMap(new WeakHashMap<>());
    static boolean impacting(ServerPlayer p){return IMPACT.contains(p);}
    public static boolean fullStrength(ServerPlayer p){return impacting(p);}
    static boolean primaryImpact(ServerPlayer p,LivingEntity target){var s=STATES.get(p);return s!=null&&s.target==target;}
    private static final Map<ServerPlayer,State> STATES=new WeakHashMap<>();
    private record Opponent(LivingEntity entity,long tick){}
    private static final Map<ServerPlayer,Opponent> OPPONENTS=new WeakHashMap<>();
    static LivingEntity lastOpponent(ServerPlayer p){var o=OPPONENTS.get(p);return o!=null&&o.entity().isAlive()&&o.entity().level()==p.level()&&p.level().getGameTime()-o.tick()<=100&&AdvancedMagic.canHit(p,o.entity())?o.entity():null;}
    private static final class State{
        ServerLevel level;long readyAt,chainUntil,attemptTick=Long.MIN_VALUE,bufferUntil;
        int next,step;LivingEntity target,buffer;
        long impactAt=-1,comboAt,defenseAt,pursuitBufferedUntil=-1;boolean bufferedSneak,bufferReplay;net.minecraft.world.item.ItemStack held;
        FightingStyle active;net.minecraft.world.damagesource.DamageSource source;
        boolean animated;
    }
    private FightingStyles(){}
    static FightingStyle selected(ServerPlayer p){
        if(HeavenlyRestriction.active(p))return FightingStyle.UNARMED;
        var style=FightingStyle.byId(Spellbook.data(p).getStringOr(KEY,"unarmed"));
        return style==null?FightingStyle.UNARMED:style;
    }
    static void sync(ServerPlayer p){
        PacketDistributor.sendToPlayer(p,new MagicNetwork.StyleSelection(selected(p).id,CombatMastery.xp(p,FightingStyle.UNARMED),CombatMastery.xp(p,FightingStyle.CURSED_ENERGY),CombatMastery.xp(p,FightingStyle.GHOUL),CombatMastery.xp(p,FightingStyle.SWORDSMANSHIP)));
    }
    static void select(ServerPlayer p,String id){
        if(HeavenlyRestriction.active(p)||CombatMode.STYLES_VAULTED)return;
        var style=FightingStyle.byId(id);
        if(style==null||!p.isAlive())return;
        if(selected(p)!=style){interrupt(p);Spellbook.data(p).putString(KEY,style.id);}
        sync(p);
    }
    private static State state(ServerPlayer p){
        var s=STATES.get(p);
        if(s==null||s.level!=p.level()){
            s=new State();s.level=p.level();STATES.put(p,s);
        }
        return s;
    }
    private static boolean eligible(ServerPlayer p){
        boolean sword=selected(p).sword();
        var held=p.getMainHandItem();
        return (sword?held.is(net.minecraft.tags.ItemTags.SWORDS):held.isEmpty())&&p.getOffhandItem().isEmpty()
                &&!BetterCombatBridge.loaded()
                &&!BloodMagic.active(p)&&(!BankaiRelics.active(p)||sword&&!BankaiRelics.busy(p))&&!HollowRebirth.active(p)
                &&!EyeMagic.manifested(p)&&!VampireMagic.bat(p);
    }
    static boolean ready(ServerPlayer p){
        return eligible(p)&&!CombatFlow.stunned(p)&&p.isAlive()&&!p.isSpectator()&&!p.isSleeping()&&!p.isPassenger()
                &&!p.isFallFlying()&&!p.isUsingItem()&&!CombatControls.guarding(p)
                &&!TemporalMagic.locked(p)&&!Fullbring.sealed(p)&&!GravityMagic.infinity(p)
                &&!CurtainVeils.noMagic(p)&&MagicCasting.relicAvailable(p);
    }
    private static boolean reachable(ServerPlayer p,LivingEntity target){
        if(target.level()!=p.level()||!AdvancedMagic.canHit(p,target)||!p.hasLineOfSight(target)||target instanceof ServerPlayer other&&!CombatInteractions.hostile(p,other))return false;
        var box=target.getBoundingBox();Vec3 eye=p.getEyePosition();
        Vec3 near=new Vec3(Math.clamp(eye.x,box.minX,box.maxX),Math.clamp(eye.y,box.minY,box.maxY),Math.clamp(eye.z,box.minZ,box.maxZ));
        double reach=p.getAttributeValue(Attributes.ENTITY_INTERACTION_RANGE);
        return eye.distanceToSqr(near)<=reach*reach
                &&ClosedDomains.barrier(p.level(),eye,near)==null;
    }
    static void gate(AttackEntityEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!(e.getTarget() instanceof LivingEntity target))return;
        if(CombatFlow.stunned(p)||MeleeTechniques.busy(p)){e.setCanceled(true);return;}
        if(BetterCombatBridge.loaded()){
            if(!BetterCombatBridge.accepts(p,target))e.setCanceled(true);
            return;
        }
        if(CombatMode.STYLES_VAULTED)return;
        if(!eligible(p)){
            var prior=STATES.get(p);
            if(prior!=null&&prior.level==p.level()&&p.level().getGameTime()<prior.readyAt)e.setCanceled(true);
            return;
        }
        if(!ready(p)){e.setCanceled(true);return;}
        if(!reachable(p,target)){e.setCanceled(true);return;}
        State s=state(p);long now=p.level().getGameTime();
        if(impacting(p)||CombatMelee.replaying(p))return;
        if(CombatClashes.pending(p,CombatInteractions.Delivery.MELEE)){e.setCanceled(true);return;}
        long next=nextAttack(s,now);
        if(now<next){
            e.setCanceled(true);
            if(next-now<=BUFFER){s.buffer=target;s.bufferUntil=next+2;s.bufferedSneak=p.isShiftKeyDown();}
        }
    }
    static void accepted(AttackEntityEvent e){
        if(CombatMode.STYLES_VAULTED||BetterCombatBridge.loaded()){nativeAttack(e);return;}
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!(e.getTarget() instanceof LivingEntity target)
                ||!ready(p)||!reachable(p,target))return;
        if(impacting(p))return;
        State s=state(p);long now=p.level().getGameTime();
        if(now<nextAttack(s,now)){e.setCanceled(true);return;}
        FightingStyle style=selected(p);
        if(style.sword()&&p.getMainHandItem().is(MaxMod.ASAUCHI.get())&&!AsauchiItem.wield(p,p.getMainHandItem())){e.setCanceled(true);return;}
        int level=CombatMastery.level(p,style),normal=style.normalSteps();
        int opener=style.normalAt(0),finisher=style.normalAt(normal-1);
        boolean sneak=s.bufferReplay?s.bufferedSneak:p.isShiftKeyDown();
        int step=now<=s.chainUntil&&style==s.active?s.next:opener;
        int chosen=-1;
        String air=CombatFlow.airRoute(p,target,sneak);
        if(air!=null)chosen=style.route(air);
        else if(sneak&&p.onGround())chosen=style.route("launcher");
        else if(unlocked(style,"dodge_counter",level)&&CombatControls.recentDodge(p,now))chosen=style.route("dodge_counter");
        else if(step==finisher&&p.isSprinting()&&!p.onGround()&&unlocked(style,"signature",level))chosen=style.route("signature");
        else if(step==finisher&&p.isSprinting()&&unlocked(style,"alternate_finisher",level))chosen=style.route("alternate_finisher");
        else if(step!=opener&&!p.onGround()&&s.step!=style.route("aerial")&&unlocked(style,"aerial",level))chosen=style.route("aerial");
        else if(step==finisher&&s.step!=style.route("extension")&&unlocked(style,"extension",level))chosen=style.route("extension");
        else if(step==opener&&p.isSprinting()&&unlocked(style,"alternate_opener",level))chosen=style.route("alternate_opener");
        if(chosen>=0)step=chosen;
        int duration=style.recovery(step,level);var clip=CombatClips.get(style,step);
        s.active=style;s.step=step;s.next=0;s.chainUntil=0;s.readyAt=now+duration;
        s.impactAt=now+clip.hitTick(duration);s.comboAt=now+clip.comboTick(duration);s.defenseAt=now+clip.defenseTick(duration);
        s.held=p.getMainHandItem().copy();s.attemptTick=Long.MIN_VALUE;s.target=target;s.source=null;s.buffer=null;s.animated=true;
        CombatFlow.beginAttack(p,target,clip);
        e.setCanceled(true);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new MagicNetwork.StyleStrike(p.getId(),style.id,step,duration));
    }
    /** Observe native melee without canceling, replaying, or changing its timing/damage. */
    private static void nativeAttack(AttackEntityEvent e){
        if(e.isCanceled()||!(e.getEntity() instanceof ServerPlayer p)||!(e.getTarget() instanceof LivingEntity target))return;
        NATIVE_HITS.remove(p);
        if(!hybridReady(p)||!(BetterCombatBridge.loaded()?BetterCombatBridge.routeTarget(p,target):reachable(p,target)))return;
        String route=CombatFlow.airRoute(p,target,p.isShiftKeyDown());
        // Better Combat strikes at its animation impact, before vanilla reaches full strength.
        // Its server attack path owns timing; do not require a second vanilla charge.
        if(route==null&&p.isShiftKeyDown()&&p.onGround()&&(BetterCombatBridge.loaded()||p.getAttackStrengthScale(.5f)>=.85f))route="launcher";
        if(route==null&&p.onGround())route=nativeComboHits(p)>=(HeianSupreme.bareHands(p)?3:2)?"heavy":"light";
        if(NATIVE_ROUTE_TICK.getOrDefault(p,Long.MIN_VALUE)==p.level().getGameTime())route=null;
        NATIVE_HITS.put(p,new NativeHit(p.level(),target,p.level().getGameTime(),route));
        if(route!=null&&HeianSupreme.bareHands(p))HeianSupreme.armAction(p,switch(route){case "light"->Math.min(3,nativeComboHits(p)+1);case "launcher","heavy","air_finish","air_slam"->4;default->3;});
    }
    private static boolean hybridReady(ServerPlayer p){
        return CombatControls.valid(p)&&!p.isPassenger()&&!p.isFallFlying()&&!p.isUsingItem()
                &&!p.isInWater()&&(!CombatControls.guarding(p)||CombatControls.heianGuardAttack(p))&&!Fullbring.sealed(p)
                &&!GravityMagic.infinity(p)&&!CurtainVeils.noMagic(p)&&(MagicCasting.relicAvailable(p)||HeianSupreme.bareHands(p)&&MagicCasting.heianHandsAvailable(p));
    }
    private static void nativeLanded(LivingDamageEvent.Post e){
        if(e.getInflictedDamage()<=0||!(e.getSource().getDirectEntity() instanceof ServerPlayer p)
                ||!e.getSource().is(DamageTypes.PLAYER_ATTACK))return;
        var n=NATIVE_HITS.get(p);
        if(n==null||n.level()!=p.level()||n.target()!=e.getEntity()||n.tick()!=p.level().getGameTime())return;
        NATIVE_HITS.remove(p);
        OPPONENTS.put(p,new Opponent(e.getEntity(),p.level().getGameTime()));
        if(n.route()==null)return;
        // Count one landed route per swing tick, not each sweep victim.
        if(NATIVE_ROUTE_TICK.getOrDefault(p,Long.MIN_VALUE)==n.tick())return;
        NATIVE_ROUTE_TICK.put(p,n.tick());
        switch(n.route()){
            case "light" -> {
                NATIVE_COMBOS.put(p,new NativeCombo(p.level(),n.tick()+NATIVE_WINDOW,Math.min(HeianSupreme.bareHands(p)?3:2,nativeComboHits(p)+1)));
                CombatFlow.landed(p,e.getEntity(),"light",6);
            }
            case "heavy" -> {
                NATIVE_COMBOS.remove(p);
                CombatFlow.landed(p,e.getEntity(),"heavy",10);
            }
            case "launcher" -> {NATIVE_COMBOS.remove(p);CombatFlow.landed(p,e.getEntity(),"launcher",12);}
            case "air_one" -> CombatFlow.landed(p,e.getEntity(),"air",8);
            case "air_two" -> CombatFlow.landed(p,e.getEntity(),"air",9);
            case "air_finish" -> CombatFlow.landed(p,e.getEntity(),"air_knockback",13);
            case "air_slam" -> CombatFlow.landed(p,e.getEntity(),"slam",12);
            default -> {}
        }
        syncNativeCombo(p);
    }
    /** Form attacks bypass native AttackEntityEvent: use the same confirmed melee chain. */
    static String formRoute(ServerPlayer p,LivingEntity target,String override){
        String air=CombatFlow.airRoute(p,target,"slam".equals(override)||p.isShiftKeyDown());
        if(air!=null)return switch(air){case "air_finish"->"air_knockback";case "air_slam"->"slam";default->"air";};
        return override!=null?override:nativeComboHits(p)>=2?"heavy":"light";
    }
    static void formLanded(ServerPlayer p,LivingEntity target,String reaction){
        long now=p.level().getGameTime();
        if(NATIVE_ROUTE_TICK.getOrDefault(p,Long.MIN_VALUE)!=now){
            NATIVE_ROUTE_TICK.put(p,now);
            if("light".equals(reaction))NATIVE_COMBOS.put(p,new NativeCombo(p.level(),now+NATIVE_WINDOW,Math.min(2,nativeComboHits(p)+1)));
            else if(!"air".equals(reaction))NATIVE_COMBOS.remove(p);
            OPPONENTS.put(p,new Opponent(target,now));
        }
        CombatFlow.landed(p,target,reaction,"light".equals(reaction)?6:13);
        syncNativeCombo(p);
    }
    static int nativeComboHits(ServerPlayer p){
        var c=NATIVE_COMBOS.get(p);
        return c!=null&&c.level()==p.level()&&p.level().getGameTime()<c.expires()?c.hits():0;
    }
    static void techniqueCombo(ServerPlayer p,LivingEntity target,boolean starter){
        if(starter)NATIVE_COMBOS.put(p,new NativeCombo(p.level(),p.level().getGameTime()+NATIVE_WINDOW,1));
        else NATIVE_COMBOS.remove(p);
        OPPONENTS.put(p,new Opponent(target,p.level().getGameTime()));
        syncNativeCombo(p);
    }
    static void clearNativeCombo(ServerPlayer p){
        NATIVE_COMBOS.remove(p);NATIVE_HITS.remove(p);syncNativeCombo(p);
    }
    static void syncNativeCombo(ServerPlayer p){
        PacketDistributor.sendToPlayer(p,new MagicNetwork.NativeComboState(nativeComboHits(p),CombatFlow.airHits(p)));
    }
    private static long nextAttack(State s,long now){
        // Only confirmed hits open a combo cancel. Whiffs pay full recovery.
        return s.chainUntil>now&&s.impactAt<0?Math.min(s.readyAt,s.comboAt):s.readyAt;
    }
    static boolean canDefend(ServerPlayer p){
        if(CombatMode.STYLES_VAULTED||BetterCombatBridge.loaded())return true;
        var s=STATES.get(p);return s==null||s.level!=p.level()||!s.animated||p.level().getGameTime()>=s.defenseAt;
    }
    static boolean bufferPursuit(ServerPlayer p){
        if(CombatMode.STYLES_VAULTED||BetterCombatBridge.loaded())return false;
        var s=STATES.get(p);long now=p.level().getGameTime();
        if(s==null||s.level!=p.level()||s.active==null||s.impactAt<now||s.impactAt-now>6
                ||!CombatClips.get(s.active,s.step).route().equals("launcher"))return false;
        s.pursuitBufferedUntil=s.impactAt+9;return true;
    }
    static boolean pursue(ServerPlayer p){
        if(CombatMode.STYLES_VAULTED||BetterCombatBridge.loaded())return hybridReady(p)&&CombatFlow.pursue(p);
        if(!ready(p)||!canDefend(p)||!CombatFlow.pursue(p))return false;
        State s=state(p);long now=p.level().getGameTime();FightingStyle style=selected(p);
        int step=style.route("pursuit"),ticks=style.recovery(step);
        s.active=style;s.step=step;s.target=null;s.source=null;s.impactAt=-1;s.held=null;s.buffer=null;s.animated=true;
        s.readyAt=now+ticks;s.comboAt=s.readyAt;s.defenseAt=now+2;s.chainUntil=0;s.pursuitBufferedUntil=-1;
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new MagicNetwork.StyleStrike(p.getId(),style.id,step,ticks));
        return true;
    }
    private static boolean unlocked(FightingStyle style,String route,int level){
        int slot=style.route(route);return slot>=0&&level>=CombatClips.get(style,slot).mastery();
    }
    static void damage(LivingIncomingDamageEvent e){
        if(e.isCanceled()||e.getAmount()<=0||!(e.getSource().getDirectEntity() instanceof ServerPlayer p)
                ||!e.getSource().is(DamageTypes.PLAYER_ATTACK))return;
        // PvP native attacks share reaction scaling, even when styles are vaulted or Better Combat is loaded.
        float scale=e.getEntity() instanceof ServerPlayer?CombatFlow.damageScale(p,e.getEntity()):1;
        State s=STATES.get(p);
        if(!CombatMode.STYLES_VAULTED&&!BetterCombatBridge.loaded()&&s!=null&&s.level==p.level()
                &&s.attemptTick==p.level().getGameTime()&&s.target==e.getEntity()&&s.source==null&&s.active!=null){
            s.source=e.getSource();
            scale=s.active.multiplier(s.step)*CombatFlow.damageScale(p,e.getEntity());
        }
        if(scale!=1)e.setAmount(e.getAmount()*scale);
    }
    static void landed(LivingDamageEvent.Post e){
        if(CombatMode.STYLES_VAULTED||BetterCombatBridge.loaded()){nativeLanded(e);return;}
        if(e.getInflictedDamage()<=0)return;
        LAST_HIT.remove(e.getEntity());
        if(!(e.getSource().getDirectEntity() instanceof ServerPlayer p))return;
        State s=STATES.get(p);
        if(s==null||s.level!=p.level()||s.attemptTick!=p.level().getGameTime()
                ||s.target!=e.getEntity()||s.source!=e.getSource())return;
        int step=s.step;
        int normal=s.active.normalSteps(),index=s.active.normalIndex(step);
        String route=CombatClips.get(s.active,step).route();
        s.next=index>=0?s.active.normalAt((index+1)%normal):
            switch(route){
                case "alternate_opener","dodge_counter"->s.active.normalAt(1);
                case "aerial"->s.active.normalAt(2);
                case "extension"->s.active.normalAt(normal-1);
                default->s.active.normalAt(0);
            };
        boolean blocked=e.getEntity() instanceof ServerPlayer defender&&CombatControls.blocksFrom(defender,p.position());
        s.chainUntil=blocked?0:s.readyAt+CHAIN_WINDOW;
        OPPONENTS.put(p,new Opponent(e.getEntity(),p.level().getGameTime()));
        LAST_HIT.put(e.getEntity(),new LastHit(p,p.level().getGameTime()));
        CombatFlow.landed(p,e.getEntity(),CombatClips.get(s.active,step));
        if(CombatMastery.legitimate(p,e.getEntity()))CombatMastery.grant(p,s.active,s.active.finalStep(step)?4:1);
        {
            LivingEntity victim=s.target;
            Vec3 at=victim.getBoundingBox().getCenter();
            Vec3 dir=at.subtract(p.getEyePosition()).normalize();
            if(dir.lengthSqr()<.001)dir=p.getLookAngle();
            at=at.subtract(dir.scale(victim.getBbWidth()*.46));
            var effect=switch(s.active){
                case UNARMED -> MagicNetwork.Effect.STYLE_UNARMED_CONTACT;
                case CURSED_ENERGY -> MagicNetwork.Effect.STYLE_CURSED_CONTACT;
                case GHOUL -> MagicNetwork.Effect.STYLE_GHOUL_CONTACT;
                case SWORDSMANSHIP -> MagicNetwork.Effect.STYLE_SWORD_CONTACT;
            };
            MagicNetwork.effect(p,effect,at,at.add(dir),step+1);
        }
        s.source=null;s.target=null;
    }
    static void interrupt(ServerPlayer p){
        State s=STATES.get(p);
        CombatFlow.release(p);
        if(s==null||s.level!=p.level())return;
        s.buffer=null;s.next=0;s.chainUntil=0;s.target=null;s.source=null;s.impactAt=-1;s.held=null;s.pursuitBufferedUntil=-1;
        if(s.animated){
            s.animated=false;
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new MagicNetwork.StyleStrike(p.getId(),selected(p).id,0,0));
        }
        // Do not reset recovery: guard/dodge cannot bypass attack cadence.
    }
    static void tick(ServerPlayer p){
        if(CombatMode.STYLES_VAULTED||BetterCombatBridge.loaded()){
            var n=NATIVE_HITS.get(p);if(n!=null&&(n.level()!=p.level()||n.tick()<p.level().getGameTime()))NATIVE_HITS.remove(p);
            var c=NATIVE_COMBOS.get(p);if(c!=null&&(c.level()!=p.level()||!p.isAlive()||p.level().getGameTime()>=c.expires())){
                NATIVE_COMBOS.remove(p);syncNativeCombo(p);
            }
            return;
        }
        State s=STATES.get(p);
        if(s==null)return;
        if(s.level!=p.level()||!p.isAlive()){STATES.remove(p);return;}
        long now=p.level().getGameTime();
        if(!ready(p)){interrupt(p);return;}
        if(s.impactAt>=0&&now>=s.impactAt){
            s.impactAt=-1;LivingEntity target=s.target;
            if(target!=null&&target.isAlive()&&reachable(p,target)&&selected(p)==s.active
                    &&s.held!=null&&net.minecraft.world.item.ItemStack.isSameItemSameComponents(s.held,p.getMainHandItem())
                    &&!CombatClashes.pending(p,CombatInteractions.Delivery.MELEE)){
                // Only shorten immunity from this same player's immediately preceding
                // confirmed style hit. An intervening damage event invalidates the token.
                LastHit last=LAST_HIT.get(target);int prior=target.invulnerableTime;
                boolean own=last!=null&&last.attacker()==p&&now-last.tick()>=1&&now-last.tick()<=14;
                s.attemptTick=now;IMPACT.add(p);
                try{if(own)target.invulnerableTime=0;p.attack(target);}
                finally{IMPACT.remove(p);if(own)target.invulnerableTime=Math.max(prior,target.invulnerableTime);}
            }
            s.target=null;s.source=null;s.held=null;s.attemptTick=Long.MIN_VALUE;
        }
        if(s.pursuitBufferedUntil>=0){
            if(now>s.pursuitBufferedUntil)s.pursuitBufferedUntil=-1;
            else if(s.impactAt<0&&pursue(p)){CombatControls.airPursuitUsed(p);return;}
        }
        // The client holds its shared stance for up to three ticks between links.
        if(now>=s.readyAt+3)s.animated=false;
        if(s.buffer==null)return;
        LivingEntity target=s.buffer;
        if(now>s.bufferUntil||!reachable(p,target)){s.buffer=null;return;}
        if(now<nextAttack(s,now)||CombatClashes.pending(p,CombatInteractions.Delivery.MELEE))return;
        s.buffer=null;s.bufferReplay=true;
        try{p.attack(target);}finally{s.bufferReplay=false;}
    }
    static void logout(PlayerEvent.PlayerLoggedOutEvent e){
        if(e.getEntity() instanceof ServerPlayer p){STATES.remove(p);NATIVE_HITS.remove(p);NATIVE_ROUTE_TICK.remove(p);NATIVE_COMBOS.remove(p);OPPONENTS.remove(p);IMPACT.remove(p);CombatMastery.logout(p);LAST_HIT.entrySet().removeIf(x->x.getValue().attacker()==p);}
    }
}
