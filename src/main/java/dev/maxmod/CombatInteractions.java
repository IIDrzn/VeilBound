package dev.maxmod;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicLong;
import java.util.function.DoubleSupplier;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Shared, opt-in server contact pass. Native controllers keep ownership of damage and terrain. */
final class CombatInteractions {
    enum Delivery { PROJECTILE, BEAM, MELEE, RAY }
    enum Material { FIRE, WATER, SPIRIT, HOLLOW, ICE, CURSE, RELIC, KI, BLOOD, WIND, LIGHTNING, EARTH }
    record Profile(Delivery delivery, Material material) {}
    private static final Map<Spell, Profile> PROFILES = Map.ofEntries(
            Map.entry(Spell.CRESCENT_FANG,new Profile(Delivery.PROJECTILE,Material.SPIRIT)),
            Map.entry(Spell.CROSS_FANG,new Profile(Delivery.PROJECTILE,Material.SPIRIT)),
            Map.entry(Spell.ENERGY_BARRAGE,new Profile(Delivery.PROJECTILE,Material.SPIRIT)),
            Map.entry(Spell.FULLBRING_GETSUGA,new Profile(Delivery.PROJECTILE,Material.SPIRIT)),
            Map.entry(Spell.FIREBALL, new Profile(Delivery.PROJECTILE, Material.FIRE)),
            Map.entry(Spell.WATER_BULLETS, new Profile(Delivery.PROJECTILE, Material.WATER)),
            Map.entry(Spell.SPIRIT_BALL, new Profile(Delivery.PROJECTILE, Material.SPIRIT)),
            Map.entry(Spell.BALA, new Profile(Delivery.PROJECTILE, Material.HOLLOW)),
            Map.entry(Spell.ICE_MAKE_LANCE, new Profile(Delivery.PROJECTILE, Material.ICE)),
            Map.entry(Spell.ZOLTRAAK, new Profile(Delivery.PROJECTILE, Material.SPIRIT)),
            Map.entry(Spell.HOLLOW_PURPLE, new Profile(Delivery.PROJECTILE, Material.CURSE)),
            Map.entry(Spell.DESTRUCTO_DISC,new Profile(Delivery.PROJECTILE,Material.KI)),
            Map.entry(Spell.DESTRUCTO_DISC_QUICK,new Profile(Delivery.PROJECTILE,Material.KI)),
            Map.entry(Spell.FUGA,new Profile(Delivery.PROJECTILE,Material.FIRE)),
            Map.entry(Spell.SUPER_NOVA,new Profile(Delivery.PROJECTILE,Material.FIRE)),
            Map.entry(Spell.ROCK_THROW,new Profile(Delivery.PROJECTILE,Material.EARTH)),
            Map.entry(Spell.LAVA_THROW,new Profile(Delivery.PROJECTILE,Material.FIRE)),
            Map.entry(Spell.FLAME_MIRAGE,new Profile(Delivery.PROJECTILE,Material.FIRE)),
            Map.entry(Spell.LIGHTNING_BOLT,new Profile(Delivery.PROJECTILE,Material.LIGHTNING)),
            Map.entry(Spell.CHAIN_LIGHTNING,new Profile(Delivery.PROJECTILE,Material.LIGHTNING)),
            Map.entry(Spell.CRIMSON_BINDING,new Profile(Delivery.PROJECTILE,Material.BLOOD)));
    static final Profile GOLD_RELIC = new Profile(Delivery.PROJECTILE, Material.RELIC);
    static final Profile ICE_RELIC = new Profile(Delivery.PROJECTILE, Material.ICE);
    private static final AtomicLong IDS = new AtomicLong();
    private static final double CLEAR = 1.0001;
    private static final double EPS = .000001;

    private CombatInteractions() {}

    /** A projectile's own transient, launch-snapshotted strength; shared by its successive records. */
    static final class Budget {
        final long id = IDS.getAndIncrement();
        final java.util.UUID owner;
        double remaining;
        Spell spell; boolean held,cancelled,contest;
        boolean inactive(){return held||cancelled;}
        Budget(LivingEntity owner, double remaining) {
            this.owner = owner.getUUID();
            this.remaining = remaining;
        }
    }

    static Budget budget(ServerPlayer owner, Spell spell, float base) {
        double power = BindingVow.power(owner, spell, base)
                * SoulReaperShikai.abilityPower(owner, spell)
                * AccessoryRolls.techniqueDamageMultiplier(owner) * KiProfiles.damage(owner, spell);
        power *= 1 + spell.tier.ordinal() * CombatInteractionBalance.tierStep();
        power *= 1 + Math.max(0, Math.min(4, Spellbook.rank(owner, spell))) * CombatInteractionBalance.masteryStep();
        Budget budget=new Budget(owner,Double.isFinite(power)?Math.max(.01,power):.01);
        budget.spell=spell;budget.contest=contestSpell(spell);return budget;
    }

    static Budget relicBudget(ServerPlayer owner, float base, int rank) {
        double power = base * AccessoryRolls.techniqueDamageMultiplier(owner)
                * (1 + Spell.Tier.S.ordinal() * CombatInteractionBalance.tierStep())
                * (1 + Math.max(0, Math.min(4, rank - 1)) * CombatInteractionBalance.masteryStep());
        Budget budget=new Budget(owner,Double.isFinite(power)?Math.max(.01,power):.01);
        budget.contest=true;return budget;
    }

    static boolean contestSpell(Spell spell){return spell!=null&&switch(spell){
        case SPIRIT_BALL,HOLLOW_PURPLE,FUGA,SUPER_NOVA,DESTRUCTO_DISC,DESTRUCTO_DISC_QUICK,KAMEHAMEHA,KAMEHAMEHA_QUICK,BLACK_KAMEHAMEHA,
             CERO,CERO_DOBLE,GRAN_REY_CERO,SPECIAL_BEAM_CANNON,GETSUGA_TENSHO,FULL_POWER_GETSUGA,CRESCENT_FANG,CROSS_FANG,ENERGY_BARRAGE,FULLBRING_GETSUGA,SUSANO_FORM -> true;
        default->false;};}
    static Material material(Spell spell){if(spell==null)return Material.SPIRIT;var profile=PROFILES.get(spell);if(profile!=null)return profile.material;
        return switch(spell.school()){
            case KI->Material.KI;case HOLLOW->Material.HOLLOW;case BLOOD->Material.BLOOD;
            default->Material.SPIRIT;};}
    static int clashColor(Contact c) {
        Spell spell=c.budget().spell;
        if(spell!=null)return switch(spell){
            case CERO, BALA -> 0xff364f;
            case CERO_DOBLE -> 0xffa02d;
            case GRAN_REY_CERO -> 0x46b6ff;
            case BLACK_KAMEHAMEHA -> 0xd64b9d;
            case KAMEHAMEHA,KAMEHAMEHA_QUICK,KI_BLAST -> 0x81afff;
            case SPECIAL_BEAM_CANNON -> 0xff941f;
            case BLOOD_BEAM,CRIMSON_BINDING -> 0xd92558;
            case STEAM_BEAM -> 0xf4dbd2;
            case HOLLOW_PURPLE -> 0xa64be9;
            case DESTRUCTO_DISC,DESTRUCTO_DISC_QUICK -> 0xffdf61;
            case SPIRIT_BALL -> 0x289dff;
            case GETSUGA_TENSHO, FULL_POWER_GETSUGA -> c.owner() instanceof ServerPlayer p ? Dangai.active(p) ? 0xe6e8f4 : (SoulReaperShikai.bankai(p)||HollowMagic.active(p)) ? 0xcd315a : 0x70bbff : 0x70bbff;
            default -> spell.color;
        };
        return switch(c.profile().material()){
            case HOLLOW -> 0xff364f; case KI -> 0x81afff; case BLOOD -> 0xd31943;
            case FIRE -> 0xff873a; case WATER -> 0x3896e2; case ICE -> 0x8ee9ff;
            case RELIC -> c.profile().delivery()==Delivery.BEAM?0xef344e:0xffcf69;
            case CURSE -> 0xb264ed; case WIND -> 0xb3e6d0; case LIGHTNING -> 0xd3ddff;
            case EARTH -> 0xb29a77; default -> 0xb7dcff;
        };
    }
    static MagicNetwork.Effect beamVisual(Spell spell,Material material){
        if(spell==Spell.BLACK_KAMEHAMEHA)return MagicNetwork.Effect.BLACK_KI_BEAM;
        if(spell==Spell.SPECIAL_BEAM_CANNON)return MagicNetwork.Effect.SPECIAL_BEAM;
        if(spell==Spell.GRAN_REY_CERO)return MagicNetwork.Effect.GRAN_CERO;
        return material==Material.HOLLOW?MagicNetwork.Effect.CERO:material==Material.BLOOD?MagicNetwork.Effect.BLOOD_BEAM:MagicNetwork.Effect.KI_BEAM;
    }
    static Vec3 lineLimit(ServerLevel level,LivingEntity owner,Vec3 start,Vec3 desired){
        if(!finite(start)||!finite(desired)||!level.hasChunkAt(BlockPos.containing(start)))return start;
        Vec3 end=traceBlock(level,owner,start,desired).getLocation();
        Vec3 domain=ClosedDomains.barrier(level,start,end);if(domain!=null)end=domain;
        Vec3 barrier=ExpansionMagic.previewBarrierHit(level,owner,start,end);if(barrier!=null)end=barrier;
        return end;
    }
    record Contact(Object token, Budget budget, LivingEntity owner, Profile profile,
                   Vec3 start, Vec3 velocity, double radius, DoubleSupplier limit) {
        double minX() { return Math.min(start.x, start.x + velocity.x) - radius; }
        double maxX() { return Math.max(start.x, start.x + velocity.x) + radius; }
    }
    private record Pair(Contact a, Contact b, double time, double ta, double tb) {}

    static void register(List<Contact> contacts, Object token, Budget budget, ServerPlayer owner,
                         Spell spell, Vec3 start, Vec3 velocity, double radius, DoubleSupplier limit) {
        register(contacts, token, budget, owner, PROFILES.get(spell), start, velocity, radius, limit);
    }

    static void register(List<Contact> contacts, Object token, Budget budget, LivingEntity owner,
                         Profile profile, Vec3 start, Vec3 velocity, double radius, DoubleSupplier limit) {
        if (profile == null || budget == null || !budget.owner.equals(owner.getUUID()) || budget.remaining <= 0 || budget.inactive()
                || !owner.isAlive() || owner.isSpectator() || TemporalMagic.frozen(owner)
                || ClosedDomains.locked(owner) || CurtainVeils.noMagic(owner)
                || !finite(start) || !finite(velocity) || !Double.isFinite(radius) || radius <= 0) return;
        contacts.add(new Contact(token, budget, owner, profile, start, velocity, radius, limit));
    }

    private static boolean finite(Vec3 v) {
        return Double.isFinite(v.x) && Double.isFinite(v.y) && Double.isFinite(v.z);
    }

    /** Runs once before the registered native controllers advance; consumed shots are removed first. */
    static void tick(ServerLevel level, Set<ServerPlayer> animeReady) {
        CombatTest.prepare(level);
        if (CombatInteractionBalance.enabled()) {
            var contacts = new ArrayList<Contact>();
            MagicCasting.collectContacts(level, contacts);
            AdvancedMagic.collectContacts(level, contacts);
            HeavyKi.collectContacts(level, contacts);
            AnimeMagic.collectContacts(level, animeReady, contacts);
            BankaiRelics.collectContacts(level, contacts);
            FurnaceMagic.collectContacts(level,contacts);
            ElementalMagic.collectContacts(level,contacts);
            LightningTechniques.collectContacts(level,contacts);
            BloodTechniques.collectContacts(level,contacts);
            FireAvatar.collectContacts(level,contacts);
            FullbringProjectiles.collect(level,contacts);
            CombatClashes.collect(level,contacts);
            CombatTest.collect(level, contacts);
            if(!contacts.isEmpty()){
                Set<Object> consumed=resolve(level,contacts);
                for(Contact c:contacts){
                    if(c.profile.delivery!=Delivery.PROJECTILE||c.budget.inactive()||consumed.contains(c.token))continue;
                    if(ExpansionMagic.damageDanku(level,c.owner,c.start,c.start.add(c.velocity),c.budget.remaining,c.limit.getAsDouble())||WindTechniques.spendBarrier(level,c.owner,c.start,c.start.add(c.velocity),c.budget.remaining,c.limit.getAsDouble())){
                        c.budget.remaining=0;consumed.add(c.token);
                    }
                }
                if(!consumed.isEmpty()){
                    MagicCasting.consumeContacts(level, consumed);
                    AdvancedMagic.consumeContacts(level, consumed);
                    HeavyKi.consumeContacts(level, consumed);
                    AnimeMagic.consumeContacts(level, animeReady, consumed);
                    BankaiRelics.consumeContacts(level, consumed);
                    FurnaceMagic.consumeContacts(level,consumed);
                    ElementalMagic.consumeContacts(level,consumed);
                    LightningTechniques.consumeContacts(level,consumed);
                    BloodTechniques.consumeContacts(level,consumed);
                    FireAvatar.consumeContacts(level,consumed);
                    FullbringProjectiles.consume(level,consumed);
                    CombatClashes.consume(level,consumed);
                    CombatTest.consume(level, consumed);
                }
            }
        }
        CombatClashes.flush(level);
        FullbringProjectiles.advance(level);
        CombatTest.advance(level);
    }

    private static Set<Object> resolve(ServerLevel level, List<Contact> contacts) {
        Set<Object> consumed = Collections.newSetFromMap(new IdentityHashMap<>());
        var limits = new IdentityHashMap<Contact, Double>();
        var pairs = new ArrayList<Pair>();
        // Sweep-and-prune broad phase. Contact time (then stable launch identity) orders resolutions.
        contacts.sort(Comparator.comparingDouble(Contact::minX).thenComparingLong(c -> c.budget.id));
        for (int i = 0; i < contacts.size(); i++) {
            Contact a = contacts.get(i);
            for (int j = i + 1; j < contacts.size(); j++) {
                Contact b = contacts.get(j);
                if (b.minX() > a.maxX()) break;
                if (!hostile(a.owner, b.owner) && !friendlyReaction(a,b)) continue;
                if (!axisOverlap(a.start.y, a.velocity.y, a.radius, b.start.y, b.velocity.y, b.radius)
                        || !axisOverlap(a.start.z, a.velocity.z, a.radius, b.start.z, b.velocity.z, b.radius)) continue;
                Pair pair=pair(a,b);
                if(pair!=null)pairs.add(pair);
            }
        }
        pairs.sort(Comparator.comparingDouble(Pair::time)
                .thenComparingLong(p -> Math.min(p.a.budget.id, p.b.budget.id))
                .thenComparingLong(p -> Math.max(p.a.budget.id, p.b.budget.id)));
        for (Pair pair : pairs) {
            Contact a = pair.a, b = pair.b;
            if (consumed.contains(a.token) || consumed.contains(b.token)||a.budget.inactive()||b.budget.inactive()) continue;
            if (pair.ta >= limits.computeIfAbsent(a, c -> c.limit.getAsDouble()) - EPS
                    || pair.tb >= limits.computeIfAbsent(b, c -> c.limit.getAsDouble()) - EPS) continue;
            Vec3 ca = a.start.add(a.velocity.scale(pair.ta)), cb = b.start.add(b.velocity.scale(pair.tb));
            Vec3 point = ca.lerp(cb, a.radius / (a.radius + b.radius));
            if (!level.hasChunkAt(BlockPos.containing(point)) || CurtainVeils.noMagic(level, point)
                    || separated(level, a.owner, b.owner, ca, cb)) continue;
            if(friendlyReaction(a,b)){
                a.budget.remaining=0;b.budget.remaining=0;consumed.add(a.token);consumed.add(b.token);
                visual(level,a,b,point);reaction(level,a,b,point);continue;
            }
            if(CombatClashes.start(level,a,b,point))continue;
            var remaining = CombatContactMath.resolve(a.budget.remaining, b.budget.remaining, CombatInteractionBalance.neutralRatio());
            a.budget.remaining = remaining.first();
            b.budget.remaining = remaining.second();
            if (remaining.first() <= 0) consumed.add(a.token);
            if (remaining.second() <= 0) consumed.add(b.token);
            visual(level, a, b, point);
            CombatTest.report(a, b);
            if(CombatInteractionBalance.reactions())reaction(level,a,b,point);
        }
        return consumed;
    }

    private static Pair pair(Contact a,Contact b){
        boolean ap=a.profile.delivery==Delivery.PROJECTILE,bp=b.profile.delivery==Delivery.PROJECTILE;
        Vec3 p=a.start.subtract(b.start);double radius=a.radius+b.radius;
        if(ap&&bp){Vec3 v=a.velocity.subtract(b.velocity);double t=CombatContactMath.firstContact(p.x,p.y,p.z,v.x,v.y,v.z,radius);
            return Double.isFinite(t)?new Pair(a,b,t,t,t):null;}
        if(ap||bp){Contact shot=ap?a:b,line=ap?b:a;Vec3 delta=shot.start.subtract(line.start),v=shot.velocity,l=line.velocity;
            double t=CombatContactMath.capsule(delta.x,delta.y,delta.z,v.x,v.y,v.z,l.x,l.y,l.z,radius);
            if(!Double.isFinite(t))return null;
            double q=CombatContactMath.clamp(shot.start.add(v.scale(t)).subtract(line.start).dot(l)/Math.max(EPS,l.lengthSqr()));
            return ap?new Pair(a,b,t,t,q):new Pair(a,b,t,q,t);}
        var h=CombatContactMath.segments(a.start.x,a.start.y,a.start.z,a.velocity.x,a.velocity.y,a.velocity.z,
                                        b.start.x,b.start.y,b.start.z,b.velocity.x,b.velocity.y,b.velocity.z);
        if(h.distanceSquared()>radius*radius)return null;
        if(a.velocity.normalize().dot(b.velocity.normalize())<-.97){
            // Choose the midpoint of the overlapping longitudinal intervals, not a caster's muzzle.
            Vec3 axis=a.velocity.normalize();double len=a.velocity.length();
            double bs=b.start.subtract(a.start).dot(axis),be=b.start.add(b.velocity).subtract(a.start).dot(axis);
            double lo=Math.max(0,Math.min(bs,be)),hi=Math.min(len,Math.max(bs,be));
            if(lo<=hi){double ta=(lo+hi)*.5/len;
                double tb=CombatContactMath.clamp(a.start.add(a.velocity.scale(ta)).subtract(b.start).dot(b.velocity)/b.velocity.lengthSqr());
                if(a.start.add(a.velocity.scale(ta)).distanceToSqr(b.start.add(b.velocity.scale(tb)))<=radius*radius)
                    return new Pair(a,b,0,ta,tb);}
        }
        return new Pair(a,b,0,h.first(),h.second());
    }
    private static boolean steam(Contact a,Contact b){return a.profile.material==Material.FIRE&&b.profile.material==Material.WATER||b.profile.material==Material.FIRE&&a.profile.material==Material.WATER;}
    private static boolean pairMaterial(Contact a,Contact b,Material x,Material y){return a.profile.material==x&&b.profile.material==y||a.profile.material==y&&b.profile.material==x;}
    private static boolean reacts(Contact a,Contact b){return steam(a,b)||pairMaterial(a,b,Material.FIRE,Material.ICE)||pairMaterial(a,b,Material.WATER,Material.LIGHTNING);}
    private static boolean friendlyReaction(Contact a,Contact b){return CombatInteractionBalance.reactions()&&reacts(a,b)
            && a.owner instanceof ServerPlayer pa&&b.owner instanceof ServerPlayer pb&&pa!=pb&&pa.isAlliedTo(pb);}
    private static void reaction(ServerLevel level,Contact a,Contact b,Vec3 point){
        if(!reacts(a,b)||!(a.owner instanceof ServerPlayer pa)||!(b.owner instanceof ServerPlayer pb))return;
        // Steam has a bounded non-damaging control effect on common hostile mobs, not players or rewards.
        for(LivingEntity target:level.getEntitiesOfClass(LivingEntity.class,new AABB(point,point).inflate(3),
                e->e instanceof net.minecraft.world.entity.monster.Enemy&&AdvancedMagic.canHit(pa,e)&&AdvancedMagic.canHit(pb,e))){
            Vec3 center=target.getBoundingBox().getCenter();if(center.distanceToSqr(point)>9||lineLimit(level,pa,point,center).distanceToSqr(center)>.04
                    ||lineLimit(level,pb,point,center).distanceToSqr(center)>.04)continue;
            AccessoryEffects.protectedEffect(target,new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.SLOWNESS,40,pairMaterial(a,b,Material.WATER,Material.LIGHTNING)?1:0,false,true));
        }
    }
    private static boolean axisOverlap(double a, double av, double ar, double b, double bv, double br) {
        return Math.min(a, a + av) - ar <= Math.max(b, b + bv) + br
                && Math.min(b, b + bv) - br <= Math.max(a, a + av) + ar;
    }

    static boolean hostile(LivingEntity a, LivingEntity b) {
        if (a == b) return false;
        if (a instanceof ServerPlayer pa && b instanceof ServerPlayer pb)
            return !DimensionalGates.sameParty(pa,pb) && !pa.isAlliedTo(pb) && !pb.isAlliedTo(pa) && pa.canHarmPlayer(pb) && pb.canHarmPlayer(pa)
                    && !CurtainVeils.blocksPvp(pa, pb) && !CurtainVeils.blocksPvp(pb, pa);
        if(DimensionalGates.hostile(a,b)||DimensionalGates.hostile(b,a))return true;
        if(a instanceof FlameAvatarMob mob&&b instanceof ServerPlayer p)return mob.level() instanceof ServerLevel l&&TrialAltar.fireParty(l,mob).contains(p);
        if(b instanceof FlameAvatarMob mob&&a instanceof ServerPlayer p)return mob.level() instanceof ServerLevel l&&TrialAltar.fireParty(l,mob).contains(p);
        if(a instanceof HollowMob mob&&b instanceof ServerPlayer p)return mob.getTarget()==p&&!p.isAlliedTo(mob);
        if(b instanceof HollowMob mob&&a instanceof ServerPlayer p)return mob.getTarget()==p&&!p.isAlliedTo(mob);
        if(a instanceof BankaiCaptain cap&&b instanceof ServerPlayer p)return !cap.depleted()&&cap.getTarget()==p;
        if(b instanceof BankaiCaptain cap&&a instanceof ServerPlayer p)return !cap.depleted()&&cap.getTarget()==p;
        if(a instanceof RogueNinja ninja&&b instanceof ServerPlayer p)return ninja.combatTarget(p);
        if(b instanceof RogueNinja ninja&&a instanceof ServerPlayer p)return ninja.combatTarget(p);
        if(a instanceof QuincyAscendant asc&&b instanceof ServerPlayer p)return TrialAltar.combatParticipant(asc,p);
        if(b instanceof QuincyAscendant asc&&a instanceof ServerPlayer p)return TrialAltar.combatParticipant(asc,p);
        // Only explicitly armed, operator-controlled training shots can interact with their designated player.
        return a instanceof TrainingDummy dummy && b instanceof ServerPlayer player && CombatTest.owns(player, dummy)
                || b instanceof TrainingDummy other && a instanceof ServerPlayer caster && CombatTest.owns(caster, other);
    }

    private static boolean separated(ServerLevel level, LivingEntity a, LivingEntity b, Vec3 start, Vec3 end) {
        if (start.distanceToSqr(end) < EPS) return false;
        var block = traceBlock(level, a, start, end);
        return block.getType() != HitResult.Type.MISS || block.getLocation().distanceToSqr(end) > EPS
                || ClosedDomains.barrier(level, start, end) != null
                || ExpansionMagic.previewBarrierHit(level, a, start, end) != null
                || ExpansionMagic.previewBarrierHit(level, b, end, start) != null;
    }

    private static net.minecraft.world.phys.BlockHitResult traceBlock(ServerLevel level, LivingEntity owner, Vec3 start, Vec3 end) {
        if (owner instanceof ServerPlayer player) return AdvancedMagic.traceBlock(player, start, end);
        return level.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, owner));
    }

    /** Read-only preview of the earliest native impact. No shield cues, damage or mastery. */
    static double travelLimit(LivingEntity owner, Vec3 start, Vec3 velocity, float targetRadius,
                              double searchPadding, Predicate<Entity> targetFilter) {
        if (!(owner.level() instanceof ServerLevel level)) return 0;
        Vec3 end = start.add(velocity);
        BlockPos last = BlockPos.containing(end);
        if (!level.hasChunkAt(last) || !level.isInWorldBounds(last) || !level.getWorldBorder().isWithinBounds(last)) return 0;
        var block = traceBlock(level, owner, start, end);
        Vec3 limit = block.getLocation();
        boolean stopped = block.getType() != HitResult.Type.MISS || limit.distanceToSqr(end) > EPS;
        Vec3 domain = ClosedDomains.barrier(level, start, limit);
        if (domain != null) { limit = domain; stopped = true; }
        Vec3 barrier = ExpansionMagic.previewBarrierHit(level, owner, start, limit);
        if (barrier != null) { limit = barrier; stopped = true; }
        var entity = ProjectileUtil.getEntityHitResult(level, owner, start, limit,
                new AABB(start, limit).inflate(searchPadding), targetFilter, targetRadius);
        if (entity != null) { limit = entity.getLocation(); stopped = true; }
        if (!stopped) return CLEAR;
        double length = velocity.lengthSqr();
        return length <= EPS ? 0 : Math.max(0, Math.min(1, limit.subtract(start).dot(velocity) / length));
    }

    private static void visual(ServerLevel level, Contact a, Contact b, Vec3 at) {
        boolean steam=steam(a,b)||pairMaterial(a,b,Material.FIRE,Material.ICE);
        boolean conduct=pairMaterial(a,b,Material.WATER,Material.LIGHTNING);
        Vec3 direction = a.velocity.subtract(b.velocity).normalize();
        if (direction.lengthSqr() < EPS) direction = new Vec3(0, 1, 0);
        float size = (float) Math.max(.65, Math.min(3.2, a.radius + b.radius));
        MagicNetwork.effect(level, MagicNetwork.Effect.PROJECTILE_CONTACT, at, at.add(direction), -1, steam ? -size : size);
        level.sendParticles(steam ? ParticleTypes.CLOUD : ParticleTypes.ELECTRIC_SPARK,
                at.x, at.y, at.z, steam?14:conduct?22:10, .25 * size, .25 * size, .25 * size, .06);
        level.playSound(null, BlockPos.containing(at), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, .65f, steam ? 1.5f : .8f);
    }
}
