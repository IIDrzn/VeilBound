package dev.maxmod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/** Authoritative advanced Kagune strikes, bounded ground traps, and Dragon entry. */
final class KaguneCombat {
    static final int DRAGON_ENTRY_TICKS = 32;
    private static final int DRAGON_FIRST_STEP = 6;
    private static final int DRAGON_LAST_STEP = 26;
    private static final int DRAGON_SAMPLES = 40;
    private static final int BARRAGE_PULSES = 6;
    private static final int BARRAGE_INTERVAL = 3;
    private static final int MAX_TRAPS = 3;
    private static final int MAX_PENDING = 20;
    private static final int TRAP_LIFETIME = 14 * 20;
    private static final int GROUND_TRAVEL = 7;
    private static final double TRAP_TRIGGER_RADIUS = 1.5;
    private static final ResourceKey<DamageType> DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, MaxMod.id("kagune"));
    private static final ResourceKey<DamageType> BARRAGE_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, MaxMod.id("kagune_barrage"));
    private static final Map<ServerPlayer, Barrage> BARRAGES = new WeakHashMap<>();
    private static final Map<ServerPlayer, ArrayList<GroundAttack>> GROUND = new WeakHashMap<>();
    private static final Map<ServerPlayer, Dragon> DRAGONS = new WeakHashMap<>();

    private static final Map<ServerPlayer, ImpaleSequence> IMPALES = new WeakHashMap<>();
    private record ImpaleSequence(ServerLevel level,KaguneTechnique variant,LivingEntity target,HitCast attack,long start) {}
    private static final Map<ServerPlayer, Secondary> SECONDARY = new WeakHashMap<>();
    private static final Map<ServerPlayer, ArrayList<Seed>> SEEDS = new WeakHashMap<>();
    private static final Map<ServerPlayer,ArrayList<Node>> NODES=new WeakHashMap<>();
    private record Node(ServerLevel level,Vec3 point,long expires){}
    static int nodeCount(ServerPlayer p){
        var nodes=NODES.get(p);if(nodes==null)return 0;long now=p.level().getGameTime();
        return (int)nodes.stream().filter(n->n.level()==p.level()&&n.expires()>now&&p.position().distanceToSqr(n.point())<=KaguneMastery.DOMINION_RANGE_SQ&&permitted(p,n.point())).count();
    }
    private static void establish(ServerPlayer p,Vec3 point){
        if(!permitted(p,point))return;
        var nodes=NODES.computeIfAbsent(p,k->new ArrayList<>());long now=p.level().getGameTime();
        nodes.removeIf(n->n.level()!=p.level()||n.expires()<=now||n.point().distanceToSqr(point)<1);
        if(nodes.size()>=KaguneMastery.NODE_MAX)nodes.removeFirst();
        nodes.add(new Node(p.level(),point,now+KaguneMastery.NODE_TICKS));BloodMagic.refreshResource(p);
    }
    private static void tickNodes(ServerPlayer p,long now){
        var nodes=NODES.get(p);if(nodes==null)return;
        if(BloodMagic.shape(p)==null||!BloodMagic.shape(p).dragon()){NODES.remove(p);return;}
        if(nodes.removeIf(n->n.level()!=p.level()||n.expires()<=now||p.position().distanceToSqr(n.point())>KaguneMastery.DOMINION_RANGE_SQ||!permitted(p,n.point())))BloodMagic.refreshResource(p);
        if(now%10==0)for(var n:nodes)MagicNetwork.effect(p,MagicNetwork.Effect.KAGUNE_GROUND,n.point(),n.point().add(0,1.5,0),-5f);
        if(nodes.isEmpty())NODES.remove(p);
    }
    static boolean collective(ServerPlayer p){
        if(!BloodMagic.ready(p)||!usable(p)||secondaryBusy(p)||!KaguneMastery.collectiveReady(nodeCount(p))){
            p.sendSystemMessage(net.minecraft.network.chat.Component.literal("Collective Manifestation requires "+KaguneMastery.NODE_MAX+" active nodes."),true);return false;
        }
        remote(p,Spell.KAGUNE_DRAGON,null,true);NODES.remove(p);BloodMagic.refreshResource(p);return true;
    }
    static void remote(ServerPlayer p,Spell spell,LivingEntity focus,boolean collective){
        remote(p,spell,focus,collective,new HitCast(Spell.KAGUNE_DRAGON,false),-1);
    }
    private static void remote(ServerPlayer p,Spell spell,LivingEntity focus,boolean collective,HitCast attack,int wave){
        var shape=BloodMagic.shape(p);
        if(shape==null||!shape.dragon()||shape==KaguneForm.DRAGON_BURROW||!usable(p))return;
        var nodes=NODES.get(p);int count=nodeCount(p);
        if(nodes==null||count<(collective?KaguneMastery.NODE_MAX:3))return;
        attack.reaction=collective?"heavy":spell==Spell.KAGUNE_IMPALE?"launcher":"light";
        int stage=KaguneMastery.dominion(count);long now=p.level().getGameTime();
        for(int i=0;i<nodes.size();i++){
            if(wave>=0&&i%3!=wave%3)continue;
            Node n=nodes.get(i);Vec3 from=n.point().add(0,.65,0);
            if(n.level()!=p.level()||n.expires()<=now||p.position().distanceToSqr(n.point())>KaguneMastery.DOMINION_RANGE_SQ||!permitted(p,n.point())||!permittedPath(p,p.position(),from))continue;
            if(collective)MagicNetwork.effect(p,MagicNetwork.Effect.KAGUNE_GROUND,p.position().add(0,1,0),from,-10f);
            LivingEntity target=focus;
            if(spell==Spell.KAGUNE_IMPALE&&(target==null||!remoteValid(p,target,from)))continue;
            if(target==null||!remoteValid(p,target,from))target=p.level().getEntitiesOfClass(LivingEntity.class,new AABB(from,from).inflate(KaguneMastery.DOMINION_NODE_RANGE),t->remoteValid(p,t,from)).stream().min(java.util.Comparator.comparingDouble(t->t.distanceToSqr(from))).orElse(null);
            Vec3 end=target==null?AdvancedMagic.traceAttack(p,from,from.add(facing(p).scale(3))):target.getBoundingBox().getCenter();
            if(!permittedPath(p,from,end))continue;
            float visual=spell==Spell.KAGUNE_IMPALE?-12f:shape==KaguneForm.DRAGON_GUARD?-4f:-11f;
            MagicNetwork.effect(p,MagicNetwork.Effect.KAGUNE_GROUND,from,end,visual);
            if(target!=null)attack.hit(p,target,from,collective?11:stage>=3?5:3,false,true);
            if(spell==Spell.KAGUNE_BARRAGE&&!collective)nodes.set(i,new Node(n.level(),n.point(),now+400));
        }
    }
    private static boolean remoteReachable(ServerPlayer p,LivingEntity target){
        var nodes=NODES.get(p);if(nodes==null)return false;
        long now=p.level().getGameTime();
        return nodes.stream().anyMatch(n->n.level()==p.level()&&n.expires()>now
                &&p.position().distanceToSqr(n.point())<=KaguneMastery.DOMINION_RANGE_SQ&&permitted(p,n.point())
                &&permittedPath(p,p.position(),n.point().add(0,.65,0))&&remoteValid(p,target,n.point().add(0,.65,0)));
    }
    private static boolean remoteValid(ServerPlayer p,LivingEntity t,Vec3 from){
        Vec3 end=t.getBoundingBox().getCenter();
        return t.isAlive()&&t.level()==p.level()&&p.distanceToSqr(t)<=KaguneMastery.DOMINION_RANGE_SQ&&from.distanceToSqr(end)<=KaguneMastery.DOMINION_NODE_RANGE_SQ&&allowedHit(p,t,from)&&permittedPath(p,from,end)&&AdvancedMagic.traceAttack(p,from,end).distanceToSqr(end)<.16;
    }
    private enum SecondaryKind { SLAM, POUNCE, WHIP, BLADES, GRAB }
    private static final class Secondary {
        final ServerLevel level;
        final KaguneForm shape;
        final SecondaryKind kind;
        final long start;
        final HitCast attack;
        LivingEntity target;
        int pulses;
        Secondary(ServerPlayer player, KaguneForm shape, SecondaryKind kind, HitCast attack) {
            level=player.level(); this.shape=shape; this.kind=kind; this.attack=attack; start=level.getGameTime();
        }
    }
    private record Seed(ServerLevel level, LivingEntity target, long due, HitCast attack) {}
    private KaguneCombat() {}

    static boolean secondaryBusy(ServerPlayer player) { return SECONDARY.containsKey(player)||IMPALES.containsKey(player)||BARRAGES.containsKey(player); }

    static boolean launcherForm(KaguneForm shape, int stage) {
        return shape == KaguneForm.DRAGON_BLADE || shape == KaguneForm.DRAGON_GUARD
                || shape == KaguneForm.BLOOD && (stage == KaguneForm.BLOOD_SINGLE || stage == KaguneForm.BLOOD_FRAYED);
    }

    static void uppercut(ServerPlayer player) {
        Spell spell=BloodMagic.activeSpell(player);
        if (spell == null || !usable(player)) return;
        HitCast hit=new HitCast(spell,true);
        hit.reaction="launcher";
        hit.basicCombo=true;
        jab(player,hit,5.4,.65,8,false,false,MagicNetwork.TendrilMotion.PIERCER);
        BloodMagic.motion(player,MagicNetwork.TendrilMotion.PIERCER,-3,5.4f);
    }

    static boolean secondary(ServerPlayer player, KaguneForm shape, int stage) {
        if (!usable(player) || !BloodMagic.ready(player) || secondaryBusy(player)) return false;
        Spell spell=BloodMagic.activeSpell(player);
        if (spell == null) return false;
        HitCast hit=new HitCast(spell,true);
        if (shape == KaguneForm.DRAGON_BLADE) {
            hit.seed=true;
            sweep(player,hit,7.8,-.45,17,true,MagicNetwork.TendrilMotion.SWIPE);
            BloodMagic.motion(player,MagicNetwork.TendrilMotion.SWIPE,-2,7.8f);
            return true;
        }
        if (shape == KaguneForm.REFINED_TENDRIL) return groundImpale(player,hit,15,3.2f,14,true);
        if (shape == KaguneForm.CENTIPEDE && stage == 1) {
            sweep(player,hit,6.2,-1,12,true,MagicNetwork.TendrilMotion.SWIPE);
            return true;
        }
        if (shape == KaguneForm.BLOOD && stage == KaguneForm.BLOOD_SINGLE) {
            jab(player,hit,7.5,.35,7,false,false,MagicNetwork.TendrilMotion.PIERCER);
            return true;
        }
        SecondaryKind kind = switch (shape) {
            case REFINED_CLAW -> SecondaryKind.GRAB;
            case DRAGON_GUARD -> SecondaryKind.BLADES;
            case CENTIPEDE -> stage == 3 ? SecondaryKind.POUNCE : SecondaryKind.SLAM;
            case BLOOD -> stage == KaguneForm.BLOOD_FRAYED ? SecondaryKind.WHIP : SecondaryKind.SLAM;
            default -> null;
        };
        if (kind == null) return false;
        Secondary action=new Secondary(player,shape,kind,hit);
        if (kind == SecondaryKind.GRAB) {
            Vec3 origin=player.getEyePosition(), tip=AdvancedMagic.traceAttack(player,origin,origin.add(TargetLock.aim(player,origin).scale(5.5)));
            var ray=ProjectileUtil.getEntityHitResult(player.level(),player,origin,tip,new AABB(origin,tip).inflate(.7),
                    candidate -> candidate instanceof LivingEntity target && allowedHit(player,target,origin)
                            && player.hasLineOfSight(target),.7f);
            if (ray == null || !(ray.getEntity() instanceof LivingEntity target)
                    || target.getBbHeight()>3.2 || target.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE)>=.8) {
                BloodMagic.motion(player,MagicNetwork.TendrilMotion.PIERCER,0,5.5f);
                return true;
            }
            action.target=target;
            BloodMagic.motion(player,MagicNetwork.TendrilMotion.GRAB,target.getId(),5.5f);
        } else if (kind == SecondaryKind.SLAM || kind == SecondaryKind.POUNCE) {
            if (!player.onGround()) return false;
            Vec3 direction=facing(player);
            player.setDeltaMovement(direction.scale(kind==SecondaryKind.POUNCE?1.05:.38).add(0,kind==SecondaryKind.POUNCE?.58:.83,0));
            player.resetFallDistance(); player.hurtMarked=true;
            BloodMagic.motion(player,kind==SecondaryKind.POUNCE?MagicNetwork.TendrilMotion.POUNCE:MagicNetwork.TendrilMotion.JUMP,-2,6);
        } else if (kind == SecondaryKind.BLADES) hit.seed=true;
        SECONDARY.put(player,action);
        return true;
    }

    private static boolean secondaryTick(ServerPlayer player, Secondary a, long now) {
        if (player.level()!=a.level || BloodMagic.shape(player)!=a.shape || !usable(player)) return true;
        long age=now-a.start;
        if (age>50) return true;
        switch(a.kind) {
            case GRAB -> {
                LivingEntity t=a.target;
                Vec3 origin=player.getEyePosition();
                if (t==null || t.level()!=a.level || !t.isAlive() || player.distanceToSqr(t)>36
                        || !allowedHit(player,t,origin) || !player.hasLineOfSight(t)) return true;
                if(age>=2){
                    double raise=KaguneAnchors.ease((age-2)/5.0);
                    double slam=KaguneAnchors.ease((age-8)/5.0);
                    Vec3 hold=player.position().add(facing(player).scale(2.1)).add(0,2.3*raise*(1-slam),0);
                    MeleeTechniques.guideImpale(player,t,hold);
                }
                if(age>=13){
                    a.attack.reaction="slam";
                    a.attack.hit(player,t,origin,13,true,false);
                    BloodMagic.motion(player,MagicNetwork.TendrilMotion.SLAM,-2,3);
                    MagicNetwork.effect(player,MagicNetwork.Effect.CENTIPEDE_SLAM,t.position(),t.position().add(facing(player).scale(1.5)));
                    return true;
                }
            }
            case SLAM, POUNCE -> {
                player.resetFallDistance();
                if (age==7 && a.kind==SecondaryKind.SLAM) {
                    Vec3 v=player.getDeltaMovement();
                    player.setDeltaMovement(v.x,-.95,v.z); player.hurtMarked=true;
                }
                if (age>=5 && player.onGround()) {
                    a.attack.bite=a.kind==SecondaryKind.POUNCE;
                    a.attack.reaction=a.kind==SecondaryKind.POUNCE?"heavy":"slam";
                    sweep(player,a.attack,a.kind==SecondaryKind.POUNCE?4.0:5.4,a.kind==SecondaryKind.POUNCE?-.1:-1,15,true,MagicNetwork.TendrilMotion.SLAM);
                    if(a.kind==SecondaryKind.POUNCE)MagicNetwork.effect(player,MagicNetwork.Effect.KAGUNE_GROUND,player.position().add(0,.7,0),player.position().add(facing(player).scale(3)).add(0,.7,0),-3f);
                    BloodMagic.motion(player,MagicNetwork.TendrilMotion.SLAM,-2,5.4f);
                    MagicNetwork.effect(player,MagicNetwork.Effect.CENTIPEDE_SLAM,player.position(),player.position().add(facing(player).scale(3)));
                    return true;
                }
            }
            case WHIP, BLADES -> {
                int interval=a.kind==SecondaryKind.BLADES?3:2;
                if (age>=a.pulses*interval) {
                    if(a.kind==SecondaryKind.BLADES) bladeShot(player,a.attack,a.pulses%6,15,5);
                    else jab(player,a.attack,8.5,.52,3,false,true,MagicNetwork.TendrilMotion.BARRAGE);
                    if (++a.pulses>=6) return true;
                }
            }
        }
        return false;
    }

    private static void seed(ServerPlayer player, LivingEntity target, HitCast original) {
        var pending=SEEDS.computeIfAbsent(player,p->new ArrayList<>());
        if (pending.size()>=KaguneMastery.NODE_MAX || pending.stream().anyMatch(s->s.target()==target)) return;
        pending.add(new Seed(player.level(),target,player.level().getGameTime()+80,original));
    }
    private static void tickSeeds(ServerPlayer player,long now) {
        var pending=SEEDS.get(player);
        if(pending==null)return;
        pending.removeIf(s->{
            LivingEntity target=s.target();
            if(s.level()!=player.level()||!target.isAlive()||target.level()!=player.level()||!BloodMagic.active(player))return true;
            if(now<s.due()){
                long age=80-(s.due()-now);
                if(age%KaguneMastery.SEED_TRACK_INTERVAL==0&&player.distanceToSqr(target)<=KaguneMastery.DOMINION_RANGE_SQ){Vec3 at=target.getBoundingBox().getCenter();MagicNetwork.effect(player,MagicNetwork.Effect.KAGUNE_GROUND,at,at.add(0,.6,0),-6f-(int)(age/20));}
                return false;
            }
            Vec3 center=target.getBoundingBox().getCenter();
            if(player.distanceToSqr(target)<=KaguneMastery.DOMINION_RANGE_SQ && permitted(player,center) && permittedPath(player,player.position(),center)
                    && allowedHit(player,target,center)) {
                HitCast eruption=new HitCast(Spell.KAGUNE_DRAGON,true);
                eruption.reaction="light";
                if(eruption.hit(player,target,center,8,false,false)){
                    MagicNetwork.effect(player,MagicNetwork.Effect.KAGUNE_GROUND,center.add(0,-.65,0),center.add(0,1.65,0),2.3f);
                    Vec3 floor=groundAt(player,target.position().add(0,.5,0),3);if(floor!=null)establish(player,floor);
                }
            }
            return true;
        });
        if(pending.isEmpty())SEEDS.remove(player);
    }

    private static final class HitCast {
        final Spell spell;
        final PvPBalance.Cast budget;
        final Set<Integer> landed = new HashSet<>();
        final boolean trainForm;
        boolean sanityAwarded;
        boolean masteryAwarded;
        boolean seed;
        boolean bite;
        boolean basicCombo;
        boolean enhanced,refinementAwarded;
        String comboRoute;
        String reaction;

        HitCast(Spell spell, boolean trainForm) {
            this.spell = spell;
            this.trainForm = trainForm;
            budget = new PvPBalance.Cast(spell);
        }

        boolean hit(ServerPlayer player, LivingEntity target, Vec3 origin, float raw, boolean heavy,
                    boolean repeated) {
            if (!allowedHit(player, target, origin) || !repeated && landed.contains(target.getId())) return false;
            var source = AdvancedMagic.damage(player.level(), repeated ? BARRAGE_DAMAGE : DAMAGE, player, origin);
            if (!budget.hit(player.level(), target, source, spell.damage(player, enhanced?raw*1.30f:raw, target))) return false;
            if (landed.add(target.getId()) || repeated && reaction != null) {
                if(basicCombo){
                    if(comboRoute==null)comboRoute=FightingStyles.formRoute(player,target,reaction);
                    FightingStyles.formLanded(player,target,comboRoute);
                    if(!refinementAwarded){BloodMagic.refinedHit(player,comboRoute);refinementAwarded=true;}
                    if(BloodMagic.shape(player)==KaguneForm.DRAGON_BLADE&&"heavy".equals(comboRoute))KaguneCombat.seed(player,target,this);
                }else CombatFlow.landed(player, target, reaction != null ? reaction : heavy ? "heavy" : "light", heavy ? 13 : 8);
                if (seed) KaguneCombat.seed(player,target,this);
            }
            BloodMagic.feed(player,target,bite);
            AccessoryEffects.bloodKill(player, spell, target);
            boolean hostile = target instanceof Enemy;
            if (!sanityAwarded) {
                BloodMagic.recordStrike(player, trainForm && hostile);
                sanityAwarded = true;
            } else if (trainForm && hostile && !masteryAwarded) {
                // The first victim can be a neutral mob in the same sweep.
                Spellbook.practice(player, spell);
            }
            if (hostile && !masteryAwarded) {
                if (!trainForm && spell.category == Spell.Category.COMBAT) Spellbook.practice(player, spell);
                masteryAwarded = true;
            }
            return true;
        }
    }

    private static final class Barrage {
        final ServerLevel level;
        final long started;
        final HitCast attack = new HitCast(Spell.KAGUNE_BARRAGE, false);
        final HitCast remoteAttack=new HitCast(Spell.KAGUNE_DRAGON,false);
        final KaguneTechnique variant;
        final Vec3 focus;
        int total(){return variant.pulses+(attack.enhanced?(variant==KaguneTechnique.CLAW?3:4):0);}
        int pulses;
        int clawContact=-1;
        long clawContactAt;

        Barrage(ServerPlayer player,KaguneTechnique variant,Vec3 focus) {
            level=player.level();started=level.getGameTime();this.variant=variant;this.focus=focus;
            attack.seed=variant.shape.dragon();
        }
    }

    private static final class GroundAttack {
        final ServerLevel level;
        final Vec3 start;
        Vec3 site;
        LivingEntity follow;
        double range;
        boolean repeat;
        final float height;
        final float damage;
        final HitCast attack;
        final long expires;
        final boolean trap;
        long impact;

        GroundAttack(ServerPlayer player, Vec3 start, Vec3 site, float height, float damage,
                     HitCast attack, boolean trap) {
            level = player.level();
            this.start = start;
            this.site = site;
            this.height = height;
            this.damage = damage;
            this.attack = attack;
            this.trap = trap;
            long now = level.getGameTime();
            expires = now + (trap ? TRAP_LIFETIME : GROUND_TRAVEL + 2);
            impact = trap ? 0 : now + GROUND_TRAVEL;
        }
    }

    private static final class Dragon {
        final ServerLevel level;
        final long start;
        final List<Vec3> route;
        final HitCast attack = new HitCast(Spell.KAGUNE_DRAGON, false);
        int progress;
        boolean emerging;

        Dragon(ServerPlayer player, List<Vec3> route) {
            level = player.level();
            start = level.getGameTime();
            this.route = route;
        }
    }

    private static boolean usable(ServerPlayer player) {
        return CombatControls.valid(player) && !BloodMagic.unstable(player) && !HeavenlyRestriction.active(player)
                && !CombatControls.guarding(player) && !player.isPassenger()
                && !player.isFallFlying() && !Fullbring.sealed(player) && !GravityMagic.infinity(player)
                && !CurtainVeils.noMagic(player) && MagicCasting.relicAvailable(player);
    }

    private static boolean allowedHit(ServerPlayer player, LivingEntity target, Vec3 origin) {
        return player.isAlive() && !HeavenlyRestriction.active(player) && BloodMagic.active(player)
                && AdvancedMagic.canHit(player, target)
                && (!(target instanceof ServerPlayer other) || CombatInteractions.hostile(player, other))
                && ClosedDomains.barrier(player.level(), origin, target.getBoundingBox().getCenter()) == null
                && !ExpansionMagic.shielded(player.level(), player, origin, target);
    }

    static boolean basicBlood(ServerPlayer player, KaguneForm shape, int stage, boolean alternate) {
        if(!usable(player))return false;
        HitCast hit=new HitCast(BloodMagic.activeSpell(player),true);
        hit.basicCombo=true;
        boolean slam=player.isShiftKeyDown();
        float strength=player.getAttackStrengthScale(.5f);
        player.resetAttackStrengthTicker();
        if(slam)hit.reaction="slam";
        if(shape==KaguneForm.CENTIPEDE) {
            double reach=(slam?BloodVitality.CENTIPEDE_SLAM:BloodVitality.CENTIPEDE_REACH).get();
            sweep(player,hit,reach,slam?.72:.25,(slam?14:10)*(.55f+.45f*strength),slam,
                    slam?MagicNetwork.TendrilMotion.SLAM:MagicNetwork.TendrilMotion.SWIPE);
            if(slam)MagicNetwork.effect(player,MagicNetwork.Effect.CENTIPEDE_SLAM,player.position(),player.position().add(facing(player).scale(reach)));
            return true;
        }
        if(slam) {
            sweep(player,hit,5.4,.25,10,true,MagicNetwork.TendrilMotion.SLAM);
            BloodMagic.motion(player,MagicNetwork.TendrilMotion.SLAM,-2,5.4f);
            return true;
        }
        jab(player,hit,BloodVitality.TENDRIL_REACH.get()+(alternate?4:0),.4,2+3.5f*strength,false,false,MagicNetwork.TendrilMotion.STRIKE);
        return true;
    }

    static boolean basic(ServerPlayer player, KaguneForm shape) {
        if (!usable(player)) return false;
        HitCast attack = new HitCast(shape.refined() ? Spell.REFINED_KAGUNE : Spell.KAGUNE_DRAGON, true);
        attack.basicCombo=true;
        if(player.isShiftKeyDown() && shape.refined())attack.reaction="slam";
        double reach=KaguneMastery.reach(BloodMagic.refinement(player));
        return switch (shape) {
            case REFINED_CLAW -> {
                boolean slam=player.isShiftKeyDown();
                yield sweep(player,attack,3.8*reach,.24,11,slam||FightingStyles.nativeComboHits(player)>=2,
                        slam?MagicNetwork.TendrilMotion.SLAM:MagicNetwork.TendrilMotion.SWIPE);
            }
            case REFINED_TENDRIL -> refinedAttack(player,attack,(player.isShiftKeyDown()?10:12)*reach,
                    player.isShiftKeyDown()?12:6,player.isShiftKeyDown(),false);
            case DRAGON_GUARD -> sweep(player, attack, 4.5, .12, 9, false, MagicNetwork.TendrilMotion.SWIPE);
            case DRAGON_BLADE -> sweep(player,attack,7.2,.12,14,false,MagicNetwork.TendrilMotion.SWIPE);
            default -> false;
        };
    }

    static void variantVisual(ServerPlayer player,KaguneTechnique variant,Spell spell,Vec3 end) {
        variantVisual(player,variant,spell,end,false);
    }
    static void variantVisual(ServerPlayer player,KaguneTechnique variant,Spell spell,Vec3 end,boolean enhanced){
        MagicNetwork.effect(player,MagicNetwork.Effect.KAGUNE_GROUND,player.position().add(0,.95,0),end,variant.visualScale(spell,enhanced));
    }
    static boolean barrage(ServerPlayer player) {
        var variant=KaguneTechnique.of(BloodMagic.shape(player),BloodMagic.stage(player));
        if(variant==null||!usable(player)||!BloodMagic.ready(player)||secondaryBusy(player))return false;
        Vec3 focus=variant==KaguneTechnique.REFINED?aimedGround(player,15):player.getEyePosition().add(TargetLock.aim(player,player.getEyePosition()).scale(8));
        if(focus==null&&variant==KaguneTechnique.REFINED&&aimedVictim(player,KaguneInstinct.CLOSE_RANGE,.65)!=null)focus=player.position();
        if(focus==null)return false;
        var barrage=new Barrage(player,variant,focus);
        barrage.attack.enhanced=variant.shape.refined()&&BloodMagic.spendRefinement(player);
        BARRAGES.put(player,barrage);
        if(variant==KaguneTechnique.REFINED)BloodMagic.motion(player,MagicNetwork.TendrilMotion.PILLAR,-((barrage.total()-1)*variant.interval+16),8);
        variantVisual(player,variant,Spell.KAGUNE_BARRAGE,focus,barrage.attack.enhanced);
        pulse(player,barrage);
        return true;
    }
    static boolean impale(ServerPlayer player,KaguneForm shape,boolean alternate) {
        var variant=KaguneTechnique.of(shape,BloodMagic.stage(player));
        if(variant==null||!usable(player)||!BloodMagic.ready(player)||secondaryBusy(player))return false;
        HitCast attack=new HitCast(Spell.KAGUNE_IMPALE,false);
        attack.seed=shape.dragon();
        attack.enhanced=shape.refined()&&BloodMagic.refinedFull(player);
        double refinementReach=KaguneMastery.reach(BloodMagic.refinement(player));
        if(variant==KaguneTechnique.REFINED){
            if(!refinedAttack(player,attack,15*refinementReach,17,true,false))return false;
            if(attack.enhanced)BloodMagic.spendRefinement(player);
            Vec3 focus=aimedGround(player,15);
            variantVisual(player,variant,Spell.KAGUNE_IMPALE,focus==null?player.position():focus,attack.enhanced);
            return true;
        }
        Vec3 eye=player.getEyePosition();
        double reach=variant==KaguneTechnique.CLAW?5.5*refinementReach:variant==KaguneTechnique.SWORD?12:9;
        LivingEntity target=aimedVictim(player,reach,.80);
        if(shape.dragon()&&nodeCount(player)>=3){
            LivingEntity locked=TargetLock.target(player);
            if(locked!=null&&locked!=target&&remoteReachable(player,locked)){
                remote(player,Spell.KAGUNE_IMPALE,locked,false);
                return true;
            }
        }
        if(target==null)return false;
        if(attack.enhanced)BloodMagic.spendRefinement(player);
        IMPALES.put(player,new ImpaleSequence(player.level(),variant,target,attack,player.level().getGameTime()));
        variantVisual(player,variant,Spell.KAGUNE_IMPALE,target.getBoundingBox().getCenter(),attack.enhanced);
        BloodMagic.motion(player,variant==KaguneTechnique.LARGE?MagicNetwork.TendrilMotion.PILLAR:variant==KaguneTechnique.CLAW?MagicNetwork.TendrilMotion.GRAB:MagicNetwork.TendrilMotion.PIERCER,
                variant==KaguneTechnique.LARGE?-24:variant==KaguneTechnique.CLAW?target.getId():variant.limbs>1?-2:0,(float)reach);
        return true;
    }
    private static boolean tickImpale(ServerPlayer player,ImpaleSequence move,long now){
        var v=move.variant();var target=move.target();var attack=move.attack();long age=now-move.start();
        Vec3 eye=player.getEyePosition(),center=target.getBoundingBox().getCenter();
        if(move.level()!=player.level()||BloodMagic.shape(player)!=v.shape||!usable(player)||!Spellbook.equipped(player,Spell.KAGUNE_IMPALE)
                ||target.level()!=player.level()||!target.isAlive()||player.distanceToSqr(target)>16*16
                ||!allowedHit(player,target,eye)||!player.hasLineOfSight(target))return true;
        if(v==KaguneTechnique.SWORD&&age==5){
            Vec3 delta=target.position().subtract(player.position()).multiply(1,0,1);
            Vec3 step=AdvancedMagic.stepOffset(player,delta.normalize(),Math.min(5,Math.max(0,delta.length()-2)));
            if(step.lengthSqr()>.04&&CombatControls.approve(player,player.position().add(step))){
                player.setDeltaMovement(step.normalize().scale(Math.min(1.4,step.length()*.6)));player.hurtMarked=true;
            }
        }
        if(v==KaguneTechnique.CLAW){
            if(age>=4&&age<17){
                double lift=KaguneAnchors.ease((age-4)/7d);
                Vec3 hold=player.position().add(facing(player).scale(2.0)).add(0,1.8*lift,0);
                MeleeTechniques.guideImpale(player,target,hold);
            }
            if(age>=17){
                attack.reaction="launcher";
                if(attack.hit(player,target,eye,18,true,false)){
                    FightingStyles.techniqueCombo(player,target,false);
                    push(target,TargetLock.aim(player,eye).scale(attack.enhanced?1.5:.85).add(0,attack.enhanced?.65:.35,0));
                }
                BloodMagic.motion(player,MagicNetwork.TendrilMotion.GRAB,-1,0);
                return true;
            }
            return false;
        }
        int contact=switch(v){case SINGLE->4;case CENTIPEDE_I->7;case SWORD->12;default->9;};
        if(age==contact){
            if(v.shape.dragon())remote(player,Spell.KAGUNE_IMPALE,target,false);
            attack.reaction=switch(v){case FOUR,LARGE,CENTIPEDE_II,CLAW->"launcher";case SWORD,CENTIPEDE_I,MULTI->"heavy";default->"light";};
            float damage=switch(v){case SINGLE->10;case FOUR->13;case LARGE,CENTIPEDE_II->17;case FRAYED->12;case CENTIPEDE_I->15;case CENTIPEDE_III->20;case CLAW->18;case MULTI->21;case SWORD->24;default->14;};
            if(v==KaguneTechnique.LARGE){
                Vec3 floor=groundAt(player,target.position().add(0,.4,0),2);
                if(floor!=null)for(int i=0;i<4;i++){
                    Vec3 root=floor.add(Math.cos(i*Math.PI/2)*.55,0,Math.sin(i*Math.PI/2)*.55);
                    MagicNetwork.effect(player,MagicNetwork.Effect.KAGUNE_GROUND,root,center.add(0,1.5,0),3);
                }
            }
            if(v!=KaguneTechnique.LARGE)BloodMagic.motion(player,MagicNetwork.TendrilMotion.PIERCER,v.limbs>1?-2:0,(float)eye.distanceTo(center));
            if(attack.hit(player,target,eye,damage,true,false)){
                FightingStyles.techniqueCombo(player,target,false);
                if(v==KaguneTechnique.CLAW||v==KaguneTechnique.FRAYED||v==KaguneTechnique.CENTIPEDE_III)return false;
            }
            return true;
        }
        if(age>contact&&(v==KaguneTechnique.CLAW||v==KaguneTechnique.FRAYED||v==KaguneTechnique.CENTIPEDE_III)&&age>=18){
            if(v==KaguneTechnique.CLAW&&allowedHit(player,target,eye))CombatFlow.landed(player,target,"air_knockback",8);
            return true;
        }
        return age>24;
    }

    private static boolean thrust(ServerPlayer player, HitCast attack, double reach, double width, float damage,
                                  MagicNetwork.TendrilMotion motion) {
        jab(player, attack, reach, width, damage, true, false, motion);
        return true;
    }

    private static void bladeShot(ServerPlayer player,HitCast attack,int limb,double range,float damage){
        Vec3 start=KaguneAnchors.world(player.position(),player.yBodyRot,KaguneAnchors.bladeMuzzle(limb));
        Vec3 eye=player.getEyePosition();
        Vec3 aim=AdvancedMagic.traceAttack(player,eye,eye.add(TargetLock.aim(player,eye).scale(range)));
        Vec3 end=AdvancedMagic.traceAttack(player,start,aim);
        BloodMagic.motion(player,MagicNetwork.TendrilMotion.BLADE_SHOT,limb,(float)range);
        if(!permittedPath(player,player.position(),start)||!permittedPath(player,start,end)||AdvancedMagic.traceAttack(player,player.position().add(0,1.5,0),start).distanceToSqr(start)>.12)return;
        var hit=ProjectileUtil.getEntityHitResult(player.level(),player,start,end,new AABB(start,end).inflate(.52),
                e->e instanceof LivingEntity t&&allowedHit(player,t,start)&&player.hasLineOfSight(t),.52f);
        Vec3 tip=hit==null?end:hit.getLocation();
        MagicNetwork.effect(player,MagicNetwork.Effect.KAGUNE_GROUND,start,tip,-4f);
        if(hit!=null&&hit.getEntity() instanceof LivingEntity t)attack.hit(player,t,start,damage,false,true);
    }

    private static LivingEntity lockedVictim(ServerPlayer player,double range){
        var target=TargetLock.target(player);Vec3 eye=player.getEyePosition();
        if(target==null||!target.isAlive()||player.distanceToSqr(target)>range*range||!player.hasLineOfSight(target)
            ||!allowedHit(player,target,eye)||!permittedPath(player,eye,target.getBoundingBox().getCenter())
            ||AdvancedMagic.traceAttack(player,eye,target.getBoundingBox().getCenter()).distanceToSqr(target.getBoundingBox().getCenter())>.16)return null;
        return target;
    }
    private static LivingEntity aimedVictim(ServerPlayer player,double range,double width){
        var lock=lockedVictim(player,range);if(lock!=null)return lock;
        Vec3 eye=player.getEyePosition(),end=AdvancedMagic.traceAttack(player,eye,eye.add(TargetLock.aim(player,eye).scale(range)));
        var hit=ProjectileUtil.getEntityHitResult(player.level(),player,eye,end,new AABB(eye,end).inflate(width),
            e->e instanceof LivingEntity t&&allowedHit(player,t,eye)&&player.hasLineOfSight(t),(float)width);
        return hit!=null&&hit.getEntity() instanceof LivingEntity t?t:null;
    }
    private static boolean refinedAttack(ServerPlayer player,HitCast attack,double range,float damage,boolean heavy,boolean repeat){
        LivingEntity target=aimedVictim(player,range,.65);
        Vec3 eye=player.getEyePosition();
        boolean forest=attack.spell==Spell.KAGUNE_BARRAGE;
        if(!forest&&target!=null&&player.distanceToSqr(target)<=KaguneInstinct.CLOSE_RANGE*KaguneInstinct.CLOSE_RANGE){
            int limb=BloodMagic.nextAppendage(player,4);
            BloodMagic.motion(player,attack.enhanced&&attack.spell==Spell.KAGUNE_IMPALE?MagicNetwork.TendrilMotion.REFINE_CONVERGE:MagicNetwork.TendrilMotion.REFINED_WHIP,target.getId()*4+limb,(float)eye.distanceTo(target.getBoundingBox().getCenter()));
            return attack.hit(player,target,eye,damage,heavy,repeat);
        }
        Vec3 site=target==null?aimedGround(player,range):groundAt(player,target.position().add(0,.6,0),3);
        Vec3 start=groundAt(player,player.position().add(0,.34,0),1.8);
        if(start==null||site==null||!groundPath(player,start,site))return false;
        var attacks=GROUND.computeIfAbsent(player,k->new ArrayList<>());
        if(attacks.size()>=MAX_PENDING)return false;
        var next=new GroundAttack(player,start,site,attack.enhanced?4.6f:3.4f,damage,attack,false);
        next.follow=lockedVictim(player,range);next.range=range;next.repeat=repeat;
        attacks.add(next);tunnelVisual(player,next);
        if(!forest)BloodMagic.motion(player,MagicNetwork.TendrilMotion.PILLAR,BloodMagic.nextAppendage(player,4),(float)start.distanceTo(site));
        return true;
    }
    private static boolean jab(ServerPlayer player, HitCast attack, double reach, double width, float damage,
                               boolean heavy, boolean repeated, MagicNetwork.TendrilMotion motion) {
        Vec3 start = player.getEyePosition().add(0, -.22, 0);
        Vec3 aim = TargetLock.aim(player, start);
        Vec3 end = AdvancedMagic.traceAttack(player, start, start.add(aim.scale(reach)));
        var hit = ProjectileUtil.getEntityHitResult(player.level(), player, start, end,
                new AABB(start, end).inflate(width), candidate -> candidate instanceof LivingEntity living
                        && allowedHit(player, living, start) && player.hasLineOfSight(living), (float) width);
        Vec3 tip = hit == null ? end : hit.getLocation();
        int limbs = BloodMagic.shape(player) == KaguneForm.BLOOD ? KaguneForm.bloodLimbCount(BloodMagic.stage(player)) : 1;
        int limb = BloodMagic.shape(player)==KaguneForm.DRAGON_GUARD ? BloodMagic.nextAppendage(player,6) : player.level().getRandom().nextInt(limbs);
        BloodMagic.motion(player, motion, limb, (float) start.distanceTo(tip));
        if (repeated) {
            Vec3 root = player.position().add(0, .96, 0).subtract(facing(player).scale(.30));
            if (attack.seed) MagicNetwork.effect(player, MagicNetwork.Effect.KAGUNE_GROUND, root, tip, -4f);
            else MagicNetwork.effect(player, MagicNetwork.Effect.LASH, root, tip, -1);
        }
        if (!(hit != null && hit.getEntity() instanceof LivingEntity target)
                || !attack.hit(player, target, start, damage, heavy, repeated)) return false;
        if (heavy && !attack.basicCombo && attack.reaction == null) push(target, aim.scale(.42).add(0, .33, 0));
        return true;
    }

    private static boolean sweep(ServerPlayer player, HitCast attack, double reach, double arc, float damage,
                                 boolean heavy, MagicNetwork.TendrilMotion motion) {
        Vec3 origin = player.position().add(0, .95, 0);
        Vec3 forward = facing(player);
        int clawStep=FightingStyles.nativeComboHits(player);
        boolean landed = false;
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(origin, origin).inflate(reach, 1.72, reach),
                candidate -> allowedHit(player, candidate, origin) && player.hasLineOfSight(candidate))) {
            Vec3 center = target.getBoundingBox().getCenter();
            Vec3 offset = center.subtract(origin).multiply(1, 0, 1);
            if (offset.lengthSqr() > reach * reach || forward.dot(offset.normalize()) < arc
                    || AdvancedMagic.traceAttack(player, origin, center).distanceToSqr(center) > .12) continue;
            if (attack.hit(player, target, origin, damage, heavy, attack.spell==Spell.KAGUNE_BARRAGE)) {
                landed = true;
                if (!attack.basicCombo && attack.reaction == null) push(target, offset.normalize().scale(heavy ? .62 : .32).add(0, heavy ? .24 : .12, 0));
            }
        }
        KaguneForm shape=BloodMagic.shape(player);
        int limb = attack.basicCombo&&(shape.dragon()||shape==KaguneForm.REFINED_CLAW)?clawStep
                : attack.trainForm && shape == KaguneForm.DRAGON_GUARD ? BloodMagic.nextAppendage(player, 6)
                : shape == KaguneForm.CENTIPEDE ? BloodMagic.nextAppendage(player,BloodMagic.stage(player)==1?1:2):0;
        BloodMagic.motion(player, motion, limb, (float) reach);
        player.level().playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP,
                SoundSource.PLAYERS, .76f, heavy ? .68f : .95f);
        return landed;
    }

    private static boolean groundImpale(ServerPlayer player, HitCast attack, double range,
                                        float height, float damage, boolean trap) {
        Vec3 start = groundAt(player, player.position().add(0, .32, 0), 1.6);
        Vec3 site = aimedGround(player, range);
        if (start == null || site == null || !groundPath(player, start, site)) return false;
        var attacks = GROUND.computeIfAbsent(player, key -> new ArrayList<>());
        if (attacks.size() >= MAX_PENDING) return false;
        if (trap && attacks.stream().filter(next -> next.trap).count() >= MAX_TRAPS) return false;
        var next = new GroundAttack(player, start, site, height, damage, attack, trap);
        attacks.add(next);
        if (trap) {
            MagicNetwork.effect(player, MagicNetwork.Effect.KAGUNE_GROUND, site, site, -.35f);
        } else {
            tunnelVisual(player, next);
        }
        BloodMagic.motion(player, MagicNetwork.TendrilMotion.PILLAR, 0, (float) start.distanceTo(site));
        return true;
    }

    private static boolean ringPillars(ServerPlayer player, HitCast attack) {
        Vec3 start = groundAt(player, player.position().add(0, .34, 0), 1.8);
        if (start == null) return false;
        var attacks = GROUND.computeIfAbsent(player, key -> new ArrayList<>());
        int previous = attacks.size();
        for (int i = 0; i < 8 && attacks.size() < MAX_PENDING; i++) {
            double angle = i * Math.TAU / 8;
            double radius = (i & 1) == 0 ? 4.2 : 5.2;
            Vec3 upper = start.add(radius * Math.cos(angle), 1.1, radius * Math.sin(angle));
            Vec3 site = groundAt(player, upper, 2.8);
            if (site == null || !groundPath(player, start, site)) continue;
            var next = new GroundAttack(player, start, site, (i & 1) == 0 ? 3.5f : 2.8f, 15, attack, false);
            attacks.add(next);
            tunnelVisual(player, next);
        }
        if (previous == attacks.size()) return false;
        BloodMagic.motion(player, MagicNetwork.TendrilMotion.PILLAR, 0, 5.2f);
        return true;
    }

    private static void tunnelVisual(ServerPlayer player, GroundAttack attack) {
        MagicNetwork.effect(player, MagicNetwork.Effect.KAGUNE_GROUND, attack.start, attack.site, -1);
    }

    private static Vec3 aimedGround(ServerPlayer player, double range) {
        var target = TargetLock.target(player);
        Vec3 eye = player.getEyePosition();
        if (target != null && player.distanceToSqr(target) <= range * range && player.hasLineOfSight(target)
                && allowedHit(player, target, eye)) {
            return groundAt(player, target.position().add(0, .55, 0), 2);
        }
        Vec3 aim = TargetLock.aim(player, eye);
        Vec3 tip = AdvancedMagic.traceAttack(player, eye, eye.add(aim.scale(range)));
        if (eye.distanceToSqr(tip) < .4) return null;
        Vec3 point = tip.subtract(aim.scale(.06));
        return groundAt(player, point.add(0, .50, 0), 4.0);
    }

    private static Vec3 groundAt(ServerPlayer player, Vec3 upper, double depth) {
        if (!player.level().hasChunkAt(BlockPos.containing(upper))) return null;
        var hit = AdvancedMagic.traceBlock(player, upper, upper.add(0, -depth, 0));
        if (hit.getType() != HitResult.Type.BLOCK || hit.getDirection() != net.minecraft.core.Direction.UP) return null;
        Vec3 at = hit.getLocation().add(0, .035, 0);
        return permitted(player, at) && player.level().mayInteract(player, hit.getBlockPos()) ? at : null;
    }

    private static boolean groundPath(ServerPlayer player, Vec3 start, Vec3 end) {
        int steps = Math.max(1, (int) Math.ceil(start.distanceTo(end)));
        Vec3 previous = start;
        for (int i = 1; i <= steps; i++) {
            Vec3 point = start.lerp(end, i / (double) steps);
            Vec3 support = groundAt(player, point.add(0, .70, 0), 1.80);
            if (support == null || !permittedPath(player, previous, support)) return false;
            previous = support;
        }
        return true;
    }

    private static boolean permitted(ServerPlayer player, Vec3 point) {
        var level = player.level();
        var pos = BlockPos.containing(point);
        return level.hasChunkAt(pos) && level.isInWorldBounds(pos) && level.getWorldBorder().isWithinBounds(pos)
                && !CurtainVeils.noMagic(level, point) && level.mayInteract(player, pos);
    }

    private static boolean permittedPath(ServerPlayer player, Vec3 from, Vec3 to) {
        return ClosedDomains.barrier(player.level(), from, to) == null
                && !CurtainVeils.deniesMovement(player.level(), from, to);
    }

    private static List<LivingEntity> victims(ServerPlayer player, Vec3 site, double radius, double height) {
        return player.level().getEntitiesOfClass(LivingEntity.class,
                new AABB(site, site.add(0, height, 0)).inflate(radius, .17, radius),
                target -> target.position().subtract(site).horizontalDistanceSqr() <= radius * radius
                        && player.distanceToSqr(target) <= 27 * 27 && allowedHit(player, target, site)
                        && AdvancedMagic.traceAttack(player, site, target.getBoundingBox().getCenter())
                        .distanceToSqr(target.getBoundingBox().getCenter()) < .36);
    }

    private static boolean groundDone(ServerPlayer player, GroundAttack attack, long now) {
        if (player.level() != attack.level || now >= attack.expires
                || player.position().distanceToSqr(attack.site) > 25 * 25 || !permitted(player, attack.site)
                || !attack.attack.trainForm && !Spellbook.equipped(player, attack.attack.spell)) return true;
        if (attack.impact == 0) {
            if (!victims(player, attack.site, TRAP_TRIGGER_RADIUS, 1.4).isEmpty()
                    && groundPath(player, attack.start, attack.site)) {
                attack.impact = now + GROUND_TRAVEL;
                tunnelVisual(player, attack);
            }
            return false;
        }
        if (now < attack.impact) return false;
        if(attack.follow!=null){
            if(lockedVictim(player,attack.range)!=attack.follow)return true;
            Vec3 site=groundAt(player,attack.follow.position().add(0,.6,0),3);
            if(site==null||!groundPath(player,attack.start,site))return true;
            attack.site=site;
        }
        if (!groundPath(player, attack.start, attack.site)) return true;
        Vec3 tip = AdvancedMagic.traceAttack(player, attack.site, attack.site.add(0, attack.height, 0));
        float height = Math.clamp((float) (tip.y - attack.site.y), 0, attack.height);
        if (height < .25f) return true;
        MagicNetwork.effect(player, MagicNetwork.Effect.KAGUNE_GROUND, attack.site, tip, height);
        if(attack.attack.enhanced&&attack.attack.spell==Spell.KAGUNE_IMPALE)for(int i=0;i<4;i++){
            Vec3 root=attack.site.add(Math.cos(i*Math.PI/2)*.8,0,Math.sin(i*Math.PI/2)*.8);
            if(permitted(player,root)&&permittedPath(player,root,tip))MagicNetwork.effect(player,MagicNetwork.Effect.KAGUNE_GROUND,root,tip,height);
        }
        for (LivingEntity target : victims(player, attack.site, attack.attack.enhanced?2.1:attack.trap ? 1.65 : 1.32, height)) {
            if (attack.attack.hit(player, target, attack.site, attack.damage, true, attack.repeat))
                if(!attack.attack.basicCombo)push(target, new Vec3(0, .64, 0));
        }
        return true;
    }

    private static void pulse(ServerPlayer player,Barrage b){
        var v=b.variant;int i=b.pulses++;boolean last=i==b.total()-1;
        var attack=b.attack;attack.reaction=last?"heavy":"light";
        if(v.shape.dragon()&&(i==0||i==v.pulses/2||last))remote(player,Spell.KAGUNE_BARRAGE,TargetLock.target(player),false,b.remoteAttack,i==0?0:last?2:1);
        switch(v){
            case SINGLE,FOUR -> {
                jab(player,attack,8,.50,v==KaguneTechnique.SINGLE?3:3.5f,false,true,MagicNetwork.TendrilMotion.BARRAGE);
                BloodMagic.motion(player,MagicNetwork.TendrilMotion.BARRAGE,i%v.limbs,8);
            }
            case CLAW -> {
                b.clawContact=i;
                b.clawContactAt=player.level().getGameTime()+3;
                BloodMagic.motion(player,MagicNetwork.TendrilMotion.CLAW_COMBO,i%3==2?3:i%3,b.attack.enhanced?8:6);
            }
            case LARGE,CENTIPEDE_II,CENTIPEDE_III,SWORD,CENTIPEDE_I,FRAYED -> {
                boolean slam=last&&(v==KaguneTechnique.LARGE||v==KaguneTechnique.CENTIPEDE_II||v==KaguneTechnique.CENTIPEDE_III||v==KaguneTechnique.CLAW);
                boolean rise=(v==KaguneTechnique.CLAW||v==KaguneTechnique.SWORD)&&i==2;
                attack.reaction=slam?"slam":rise?"launcher":last?"heavy":"light";
                double reach=v==KaguneTechnique.SWORD?8:v==KaguneTechnique.FRAYED?6.8:6;
                float damage=last?9:v==KaguneTechnique.FRAYED?2.7f:5;
                if(v==KaguneTechnique.CENTIPEDE_III&&!last&&i%3!=2){
                    jab(player,attack,8,.55,3.5f,false,true,MagicNetwork.TendrilMotion.BARRAGE);
                    BloodMagic.motion(player,MagicNetwork.TendrilMotion.BARRAGE,2+i%4,8);
                }else{
                    sweep(player,attack,reach,v==KaguneTechnique.FRAYED||slam?-1:.05,damage,last,
                            slam?MagicNetwork.TendrilMotion.SLAM:rise?MagicNetwork.TendrilMotion.PIERCER:MagicNetwork.TendrilMotion.SWIPE);
                    int limb=slam?-2:rise?-3:v==KaguneTechnique.SWORD?i%3:v==KaguneTechnique.CENTIPEDE_III?i/3%2:i%v.limbs;
                    BloodMagic.motion(player,slam?MagicNetwork.TendrilMotion.SLAM:rise?MagicNetwork.TendrilMotion.PIERCER:MagicNetwork.TendrilMotion.SWIPE,limb,(float)reach);
                }
                if(slam)MagicNetwork.effect(player,MagicNetwork.Effect.CENTIPEDE_SLAM,player.position(),player.position().add(facing(player).scale(reach)));
            }
            case MULTI -> {
                bladeShot(player,attack,i%6,16,4.5f);
            }
            case REFINED -> {
                double reach=attack.enhanced?18:15;
                if(lockedVictim(player,reach)!=null||aimedVictim(player,KaguneInstinct.CLOSE_RANGE,.65)!=null){
                    refinedAttack(player,attack,reach,last?9:5,last,true);
                    break;
                }
                double angle=i*2.399963;
                Vec3 site=groundAt(player,b.focus.add(Math.cos(angle)*(i==0?0:attack.enhanced?4:2.6),1.3,Math.sin(angle)*(i==0?0:attack.enhanced?4:2.6)),4);
                if(site!=null&&permitted(player,site)&&permittedPath(player,player.position(),site)){
                    float height=attack.enhanced?4.8f:3.5f;
                    Vec3 tip=AdvancedMagic.traceAttack(player,site,site.add(0,height,0));
                    height=(float)(tip.y-site.y);
                    if(height<.25f)break;
                    MagicNetwork.effect(player,MagicNetwork.Effect.KAGUNE_GROUND,site,tip,height);
                    attack.reaction="launcher";
                    for(var t:victims(player,site,attack.enhanced?2.0:1.55,height))attack.hit(player,t,site,7,false,true);
                    // Forest owns one continuous burrow pose, not a new dive per pillar.
                }
            }
        }
    }

    private static void clawContact(ServerPlayer player,Barrage b){
        int phase=b.clawContact;b.clawContact=-1;
        boolean last=phase==b.total()-1;
        boolean slam=phase%3==2;
        var attack=b.attack;
        attack.reaction=slam?"slam":"light";
        float damage=last?9:b.attack.enhanced?7:7.5f;
        var target=aimedVictim(player,b.attack.enhanced?8:6,1.1);
        if(target!=null)attack.hit(player,target,player.getEyePosition(),damage,slam,true);
        else {
            Vec3 origin=player.position().add(0,.95,0);
            for(var victim:player.level().getEntitiesOfClass(LivingEntity.class,new AABB(origin,origin).inflate(6,3,6),
                    t->allowedHit(player,t,origin)&&player.hasLineOfSight(t))){
                Vec3 offset=victim.getBoundingBox().getCenter().subtract(origin);
                if(offset.lengthSqr()<=36&&facing(player).dot(offset.normalize())>=-.1
                        &&AdvancedMagic.traceAttack(player,origin,victim.getBoundingBox().getCenter()).distanceToSqr(victim.getBoundingBox().getCenter())<.16)
                    attack.hit(player,victim,origin,damage,slam,true);
            }
        }
        if(slam)MagicNetwork.effect(player,MagicNetwork.Effect.CENTIPEDE_SLAM,player.position(),player.position().add(facing(player).scale(3)));
    }

    static int beginDragon(ServerPlayer player) {
        if (!canBurrow(player)) return 0;
        Vec3 forward = facing(player);
        Vec3 origin = player.position();
        var route = dragonRoute(player, origin, forward, DRAGON_SAMPLES);
        if (route.size() < 3) return 0;
        var dragon = new Dragon(player, route);
        if (!ChargeAnchor.hold(player, dragon)) return 0;
        DRAGONS.put(player, dragon);
        MagicNetwork.effect(player, MagicNetwork.Effect.KAGUNE_MANIFEST, origin, route.getLast(), 1);
        player.level().playSound(null, player.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.PLAYERS, 1.4f, .60f);
        return DRAGON_ENTRY_TICKS;
    }

    static boolean canBeginDragon(ServerPlayer player) {
        return canBurrow(player) && dragonRoute(player, player.position(), facing(player), 2).size() == 3;
    }

    private static boolean canBurrow(ServerPlayer player) {
        return usable(player) && player.onGround() && !player.getAbilities().flying
                && !player.isInWater() && !player.isInLava() && ((RotatedGravity) player).veilBound$gravityAxis() == null
                && player.level().noCollision(player, player.getBoundingBox());
    }

    static boolean burrowing(ServerPlayer player) {
        return BloodMagic.shape(player) == KaguneForm.DRAGON_BURROW;
    }

    private static List<Vec3> dragonRoute(ServerPlayer player, Vec3 origin, Vec3 forward, int samples) {
        var route = new ArrayList<Vec3>();
        route.add(origin);
        Vec3 previous = origin;
        for (int i = 1; i <= samples; i++) {
            Vec3 along = origin.add(forward.scale(i * .40));
            Vec3 floor = groundAt(player, new Vec3(along.x, previous.y + .58, along.z), 1.20);
            if (floor == null || !validDragonStep(player, previous, floor)) break;
            route.add(floor);
            previous = floor;
        }
        return route;
    }

    private static boolean validDragonStep(ServerPlayer player, Vec3 from, Vec3 to) {
        var level = player.level();
        if (!permitted(player, to) || !permittedPath(player, from, to)
                || !level.getFluidState(BlockPos.containing(to)).isEmpty()) return false;
        var box = player.getBoundingBox().move(to.subtract(player.position()));
        if (!level.getWorldBorder().isWithinBounds(box)) return false;
        for (double x : new double[] { box.minX, box.maxX }) {
            for (double z : new double[] { box.minZ, box.maxZ }) {
                if (!level.hasChunkAt(BlockPos.containing(x, to.y, z))) return false;
            }
        }
        // Test blocks only here. The swept attack should reach an entity in the lane.
        return !level.getBlockCollisions(player, box).iterator().hasNext();
    }

    private static void dragonTick(ServerPlayer player, Dragon dragon, long now) {
        if (player.level() != dragon.level || !burrowing(player) || !usable(player)) {
            stopDragon(player, dragon, false);
            return;
        }
        long age = now - dragon.start;
        if (dragon.emerging) {
            if (age >= DRAGON_ENTRY_TICKS) DRAGONS.remove(player, dragon);
            return;
        }
        if (age < DRAGON_FIRST_STEP) {
            if (!ChargeAnchor.hold(player, dragon)) stopDragon(player, dragon, false);
            return;
        }
        if (age == DRAGON_FIRST_STEP) ChargeAnchor.release(player);
        int last = dragon.route.size() - 1;
        double fraction = Math.clamp((age - DRAGON_FIRST_STEP + 1.0) / (DRAGON_LAST_STEP - DRAGON_FIRST_STEP + 1), 0, 1);
        int next = (int) Math.floor(last * fraction);
        if (next <= dragon.progress) {
            player.setDeltaMovement(Vec3.ZERO);
            player.hurtMarked = true;
            return;
        }
        Vec3 from = player.position();
        Vec3 safe = from;
        int accepted = dragon.progress;
        for (int i = dragon.progress + 1; i <= next; i++) {
            Vec3 candidate = dragon.route.get(i);
            if (safe.distanceToSqr(candidate) > 1.28 || !validDragonStep(player, safe, candidate)) break;
            safe = candidate;
            accepted = i;
        }
        if (accepted == dragon.progress || !approveDragonStep(player, dragon, from, safe)) {
            stopDragon(player, dragon, burrowing(player) && usable(player));
            return;
        }
        // The model burrows along this same surface path; the player hitbox never clips into blocks.
        player.teleportTo(safe.x, safe.y, safe.z);
        player.setDeltaMovement(Vec3.ZERO);
        player.resetFallDistance();
        player.hurtMarked = true;
        dragon.progress = accepted;
        hitDragonLane(player, dragon, from, safe);
        if (accepted != next || accepted == last) stopDragon(player, dragon, true);
    }

    private static boolean approveDragonStep(ServerPlayer player, Dragon dragon, Vec3 from, Vec3 to) {
        var level = player.level();
        var event = NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(player, level, to.x, to.y, to.z));
        return !event.isCanceled() && DRAGONS.get(player) == dragon && burrowing(player) && usable(player)
                && player.level() == level && player.position().distanceToSqr(from) < .0001
                && event.getTarget().distanceToSqr(to) < .0001 && validDragonStep(player, from, to);
    }

    private static void hitDragonLane(ServerPlayer player, Dragon dragon, Vec3 from, Vec3 to) {
        Vec3 a = from.add(0, .75, 0);
        Vec3 b = to.add(0, .75, 0);
        Vec3 direction = b.subtract(a);
        double distance = Math.max(.001, direction.lengthSqr());
        for (var target : player.level().getEntitiesOfClass(LivingEntity.class, new AABB(a, b).inflate(2.35, 1.35, 2.35),
                candidate -> !dragon.attack.landed.contains(candidate.getId()) && AdvancedMagic.canHit(player, candidate))) {
            Vec3 center = target.getBoundingBox().getCenter();
            Vec3 nearest = a.lerp(b, Math.clamp(center.subtract(a).dot(direction) / distance, 0, 1));
            Vec3 offset = center.subtract(nearest).multiply(1, 0, 1);
            if (offset.lengthSqr() > 2.35 * 2.35 || AdvancedMagic.traceAttack(player, nearest, center)
                    .distanceToSqr(center) > .14) continue;
            if (dragon.attack.hit(player, target, nearest, 28, true, false)) {
                push(target, offset.normalize().scale(.75).add(0, .55, 0));
            }
        }
    }

    private static void stopDragon(ServerPlayer player, Dragon dragon, boolean emerge) {
        if (DRAGONS.get(player) != dragon) return;
        if (dragon.level.getGameTime() - dragon.start <= DRAGON_FIRST_STEP) ChargeAnchor.release(player);
        if (emerge && player.isAlive() && player.level() == dragon.level) {
            dragon.emerging = true;
            for(int i=0;i<3;i++)establish(player,dragon.route.get((int)Math.round(dragon.progress*i/2.0)));
            Vec3 at = player.position();
            MagicNetwork.effect(player, MagicNetwork.Effect.KAGUNE_MANIFEST, at, at.add(0, 2.8, 0), -1);
            return;
        }
        DRAGONS.remove(player, dragon);
        Vec3 at = dragon.route.get(dragon.progress);
        var cancel = new MagicNetwork.Visual(MagicNetwork.Effect.KAGUNE_MANIFEST, at, at, player.getId(), 0);
        PacketDistributor.sendToPlayersNear(dragon.level, null, at.x, at.y, at.z, 96, cancel);
    }

    static void tick(ServerPlayer player) {
        if (HeavenlyRestriction.active(player)) {
            end(player);
            return;
        }
        long now = player.level().getGameTime();
        var secondary=SECONDARY.get(player);
        if(secondary!=null && secondaryTick(player,secondary,now)){
            SECONDARY.remove(player);
            if(secondary.kind==SecondaryKind.GRAB&&now-secondary.start<13)
                BloodMagic.motion(player,MagicNetwork.TendrilMotion.GRAB,-1,0);
        }
        var impale=IMPALES.get(player);
        if(impale!=null&&tickImpale(player,impale,now)){
            IMPALES.remove(player);
            if(impale.variant()==KaguneTechnique.CLAW)BloodMagic.motion(player,MagicNetwork.TendrilMotion.GRAB,-1,0);
        }
        tickSeeds(player,now);tickNodes(player,now);
        var dragon = DRAGONS.get(player);
        if (dragon != null) dragonTick(player, dragon, now);
        var barrage = BARRAGES.get(player);
        var shape = BloodMagic.shape(player);
        if (barrage != null) {
            if (shape != barrage.variant.shape || player.level() != barrage.level || !usable(player)
                    || !Spellbook.equipped(player, Spell.KAGUNE_BARRAGE)) {
                BARRAGES.remove(player);
                if(barrage.variant==KaguneTechnique.REFINED)BloodMagic.motion(player,MagicNetwork.TendrilMotion.PILLAR,-1,0);
            } else {
                if(barrage.clawContact>=0&&now>=barrage.clawContactAt)clawContact(player,barrage);
                if(barrage.pulses<barrage.total()&&now>=barrage.started+barrage.pulses*barrage.variant.interval)pulse(player,barrage);
                if(barrage.pulses>=barrage.total()&&barrage.clawContact<0)BARRAGES.remove(player);
            }
        }
        var ground = GROUND.get(player);
        if (ground == null) return;
        if (shape != KaguneForm.REFINED_TENDRIL || !player.isAlive() || player.isSpectator()
                || Fullbring.sealed(player) || CurtainVeils.noMagic(player)) {
            GROUND.remove(player);
            return;
        }
        ground.removeIf(attack -> groundDone(player, attack, now));
        if (ground.isEmpty()) GROUND.remove(player);
    }

    /** Only interrupt active attack sequences; placed traps and remote seeds survive a dodge. */
    static void cancelForDodge(ServerPlayer player) {
        var barrage=BARRAGES.remove(player);
        SECONDARY.remove(player);
        var impale=IMPALES.remove(player);
        if(barrage!=null&&barrage.variant==KaguneTechnique.REFINED||impale!=null&&impale.variant()==KaguneTechnique.LARGE)BloodMagic.motion(player,MagicNetwork.TendrilMotion.PILLAR,-1,0);
    }

    static void end(ServerPlayer player) {
        var dragon = DRAGONS.get(player);
        if (dragon != null) stopDragon(player, dragon, false);
        BARRAGES.remove(player);
        GROUND.remove(player);
        SECONDARY.remove(player);
        IMPALES.remove(player);
        SEEDS.remove(player);
        NODES.remove(player);
    }

    private static Vec3 facing(ServerPlayer player) {
        return Vec3.directionFromRotation(0, player.getYRot());
    }

    private static void push(LivingEntity target, Vec3 motion) {
        target.push(motion.x, motion.y, motion.z);
        target.hurtMarked = true;
    }
}
