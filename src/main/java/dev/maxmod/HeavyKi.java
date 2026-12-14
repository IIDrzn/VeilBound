package dev.maxmod;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.DoubleUnaryOperator;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class HeavyKi {
    private static final Map<ServerLevel, List<Shot>> SHOTS = new WeakHashMap<>();
    private static final Map<ServerLevel, List<BalaVolley>> BALA_VOLLEYS = new WeakHashMap<>();
    private static final int BALA_INTERVAL = 3;
    private static final AtomicInteger VISUAL_IDS = new AtomicInteger(-500_000_000);
    private static final double GRAN_LENGTH = 38;
    private static final int GRAN_CARVE_BUDGET = 560;
    private static final int DISK_CARVE_BUDGET = 200;

    private HeavyKi() {}

    private static final class Shot {
        final int owner;
        final int id = VISUAL_IDS.getAndDecrement();
        final Spell spell;
        final Vec3 velocity;
        final double radius;
        final float power;
        final CombatInteractions.Budget contact;
        PvPBalance.Cast pvpBudget;
        BalaVolley volley;
        MagicNetwork.VisualOrigin hollowOrigin = MagicNetwork.VisualOrigin.NONE;
        final Set<Integer> hit = new HashSet<>();
        Vec3 pos;
        int life;
        final int initialLife;
        int cuts = DISK_CARVE_BUDGET;

        Shot(ServerPlayer caster, Spell spell, Vec3 pos, Vec3 velocity, double radius, float power, int life) {
            this.owner = caster.getId();
            this.spell = spell;
            this.pos = pos;
            this.velocity = velocity.scale(AccessoryRolls.multiplier(caster, AccessoryRolls.Stat.PROJECTILE_SPEED));
            this.radius = AccessoryRolls.radius(caster, radius);
            this.power = power;
            this.contact = CombatInteractions.budget(caster, spell, power);
            this.pvpBudget = new PvPBalance.Cast(spell);
            this.life = AccessoryRolls.projectileLife(caster, life);
            this.initialLife=Math.max(1,this.life);
        }
    }

    /** One accepted activation owns the three pre-resolved shots and their shared PvP/mastery token. */
    private static final class BalaVolley {
        final java.util.UUID owner;
        final int entityId;
        final HollowProgression.Profile profile;
        final boolean masked;
        final boolean instinct;
        final List<Shot> shots = new ArrayList<>(3);
        int next;
        long nextTick;
        boolean masteryAwarded;

        BalaVolley(ServerPlayer player, HollowProgression.Profile profile, Vec3 start, Vec3 aim,boolean instinct) {
            owner = player.getUUID();
            entityId = player.getId();
            this.profile = profile;
            this.masked=HollowMagic.active(player);
            this.instinct=instinct;
            int count = profile == HollowProgression.Profile.ORDINARY ? 1 : profile==HollowProgression.Profile.SUPREME?6:3;
            float damage = (float) (12 * HollowProgression.technique(player,HollowBalance.Stat.BALA_DAMAGE) / count);
            var budget = new PvPBalance.Cast(Spell.BALA);
            var origin = switch (profile) {
                case ORDINARY -> MagicNetwork.VisualOrigin.NONE;
                case SUDO -> MagicNetwork.VisualOrigin.BALA_INCOMPLETE;
                case VASTO -> MagicNetwork.VisualOrigin.BALA_REBIRTH;
                case SUPREME -> MagicNetwork.VisualOrigin.BALA_STORM;
            };
            for (int i = 0; i < count; i++) {
                Shot shot = new Shot(player, Spell.BALA, start, aim.scale(profile==HollowProgression.Profile.SUPREME?2.6:2), .23, damage, 12);
                shot.pvpBudget = budget;
                shot.volley = this;
                shot.hollowOrigin = origin;
                shots.add(shot);
            }
        }

        boolean launch(ServerPlayer player) {
            if (next >= shots.size()) return false;
            Shot shot = shots.get(next++);
            // Direction and modifiers are captured once; each release originates at the current caster.
            shot.pos = player.getEyePosition().add(0, -.17, 0);
            Vec3 aim = shot.velocity.normalize();
            if(profile==HollowProgression.Profile.SUPREME){
                boolean right=(next&1)==1;
                Vec3 hand=HollowAnatomy.balaHand(player.getEyePosition(),player.getYRot(),aim,player.getScale(),right);
                shot.pos=AdvancedMagic.trace(player,player.getEyePosition(),hand);
                HollowReiatsu.detail(player,right?HollowReiatsu.Beat.BALA_STORM_RIGHT:HollowReiatsu.Beat.BALA_STORM_LEFT,shot.pos,shot.pos.add(aim));
            }else HollowReiatsu.techniqueDetail(player, profile, HollowReiatsu.Beat.BALA_MUZZLE,
                    shot.pos.add(aim.scale(.29)), shot.pos.add(aim));
            add(player, shot);
            player.level().playSound(null, player.blockPosition(), SoundEvents.BLAZE_SHOOT,
                    SoundSource.PLAYERS, .65f, 1.72f);
            nextTick = player.level().getGameTime() + (profile==HollowProgression.Profile.SUPREME?(instinct?1:2):BALA_INTERVAL);
            return next < shots.size();
        }
    }

    static void bala(ServerPlayer player) {
        Vec3 start = player.getEyePosition().add(0, -.17, 0);
        boolean instinct=HollowInstinct.cast(player,Spell.BALA)==HollowInstinct.Link.STEP_BALA;
        var volley = new BalaVolley(player, HollowProgression.profile(player), start, TargetLock.aim(player, start),instinct);
        if (volley.launch(player))
            BALA_VOLLEYS.computeIfAbsent(player.level(), level -> new ArrayList<>()).add(volley);
    }

    private static void tickBalaVolleys(ServerLevel level) {
        var pending = BALA_VOLLEYS.get(level);
        if (pending == null) return;
        pending.removeIf(volley -> {
            if (!(level.getEntity(volley.entityId) instanceof ServerPlayer player)
                    || !player.getUUID().equals(volley.owner) || !player.isAlive() || player.isSpectator()
                    || HollowProgression.profile(player) != volley.profile || HollowMagic.active(player)!=volley.masked
                    || !Spellbook.equipped(player,Spell.BALA) || !CombatControls.valid(player) || CurtainVeils.noMagic(player)) return true;
            if (TemporalMagic.frozen(player) || level.getGameTime() < volley.nextTick) return false;
            return !volley.launch(player);
        });
        if (pending.isEmpty()) BALA_VOLLEYS.remove(level);
    }

    static double discRadius(float charge) {
        return .72 + charge * 2.7;
    }

    static Vec3 hip(ServerPlayer player) {
        return hip(player, .18);
    }

    static Vec3 hip(ServerPlayer player, double orbRadius) {
        Vec3 front = Vec3.directionFromRotation(0, player.yBodyRot);
        double separation = .55 + orbRadius;
        return player.position().add(-front.z * separation, .92, front.x * separation).add(front.scale(.35));
    }

    private static MagicNetwork.VisualOrigin visualOrigin(Spell spell){
        return switch(spell){
            case KAMEHAMEHA->MagicNetwork.VisualOrigin.KAMEHAMEHA;
            case KAMEHAMEHA_QUICK->MagicNetwork.VisualOrigin.KAMEHAMEHA_QUICK;
            case DESTRUCTO_DISC->MagicNetwork.VisualOrigin.DESTRUCTO_DISC;
            case DESTRUCTO_DISC_QUICK->MagicNetwork.VisualOrigin.DESTRUCTO_DISC_QUICK;
            default->MagicNetwork.VisualOrigin.NONE;
        };
    }
    static void charge(ServerPlayer player, Spell spell, int elapsed) {
        if (elapsed % 3 != 0) return;
        float progress = progress(player, spell, elapsed);
        boolean disc = spell.destructoDisc();
        boolean fullPower = spell.chargeTicks() > 0;
        double radius = disc ? fullPower ? discRadius(progress) : .36 + progress * .55
                : fullPower ? .16 + progress * .50 : .13 + progress * .15;
        radius *= KiProfiles.size(player);
        Vec3 center = disc ? player.position().add(0, player.getBbHeight() + .78, 0) : hip(player, radius);
        var effect = disc ? MagicNetwork.Effect.DISK_CHARGE : MagicNetwork.Effect.KI_CHARGE;
        MagicNetwork.studioEffect(player,effect,center,center.add(radius,0,0),(float)radius,visualOrigin(spell),progress);
        // The Kamehameha charge is a concentrated energy ball, not a star field.
        // The disk keeps its existing separate electrical accent.
        if (disc) player.level().sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z, 9,
                radius * .48, .1, radius * .48, .025);
        if (fullPower && elapsed % 20 == 0) {
            player.sendSystemMessage(Component.translatable("message.maxmod.ultimate_charge", spell.nameText(),
                    Math.round(progress * 100)), true);
        }
    }

    static void release(ServerPlayer player, Spell spell, int elapsed, boolean alternate) {
        float progress = progress(player, spell, elapsed);
        Vec3 start = player.getEyePosition().add(0, -.24, 0);
        Vec3 look = TargetLock.aim(player, start);
        var level = player.level();
        boolean fullPower = spell.chargeTicks() > 0;
        if (spell.destructoDisc()) {
            add(player, new Shot(player, spell, start, look.scale(1.9), (fullPower ? discRadius(progress) : .92) * KiProfiles.size(player),
                    fullPower ? 15 + 25 * progress : 10, fullPower ? 24 : 14));
        } else {
            if (spell == Spell.KAMEHAMEHA_QUICK) {
                float charge = Spellbook.rank(player, spell) > 0 ? progress : .58f;
                regularBeam(player, charge, alternate, false, new HashSet<>());
                level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, .9f, 1);
                return;
            }
            Vec3 desired=start.add(look.scale(fullPower?34+15*progress:24));
            double width=AccessoryRolls.radius(player,fullPower?1.20+3.3*progress:.39);
            float power=fullPower?18+38*progress:11;
            CombatClashes.beam(player,spell,start,desired,width,power,true,()->{
                Vec3 end=FracturedTerrain.beam(player,start,desired,fullPower?14+(int)(progress*21):4).end();
                if(fullPower)carveKamehameha(player,start,end,width,(int)(75+progress*170));
                hitArea(player,spell,start,end,at->width,false,power,new HashSet<>());
                MagicNetwork.studioEffect(player,MagicNetwork.Effect.KI_BEAM,start,end,(float)width,visualOrigin(spell),-1);
            });
        }
        level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.3f,
                spell.destructoDisc() ? 1.34f : .77f);
    }

    static void regularBeam(ServerPlayer player, float charge, boolean wide, boolean sustained, Set<Integer> hit) {
        Spell spell = Spell.KAMEHAMEHA_QUICK;
        boolean perfected = spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell)) == 5;
        Vec3 start = player.getEyePosition().add(0, -.24, 0);
        Vec3 aim = TargetLock.aim(player, start);
        double range = AccessoryRolls.range(player, (wide ? 16 : 24) + (perfected ? 4 : 0));
        Vec3 tip = start.add(aim.scale(range));
        double radius = AccessoryRolls.radius(player, (wide ? .94 : .39) * KiProfiles.size(player));
        float power = (7 + 8 * charge) * (wide ? .86f : 1) * (sustained ? .85f : 1);
        CombatClashes.beam(player,spell,start,tip,radius,power,true,()->{
            Vec3 end=sustained?AdvancedMagic.traceAttack(player,start,tip):FracturedTerrain.beam(player,start,tip,4).end();
            hitArea(player,spell,start,end,distance->radius,false,power,hit);
            MagicNetwork.studioEffect(player,sustained?MagicNetwork.Effect.SWEEP_BEAM:MagicNetwork.Effect.KI_BEAM,start,end,(float)radius,visualOrigin(spell),-1);
        });
    }

    private static void carveKamehameha(ServerPlayer player, Vec3 start, Vec3 end, double radius, int budget) {
        if (!player.mayBuild()) return;
        double length = start.distanceTo(end);
        if (length < 1) return;
        Vec3 direction = end.subtract(start).normalize();
        for (double along = 1.5; along < length && budget > 0; along += 1.5) {
            Vec3 near = start.add(direction.scale(along));
            Vec3 far = start.add(direction.scale(Math.min(length, along + 1.5)));
            double width = radius * Math.min(1, .35 + along * .09);
            budget -= carve(player, near, far, width, false, Math.min(budget, 15), end);
        }
    }

    static int sweep(ServerPlayer player, int charge, Set<Integer> hit, int budget) {
        float scale = progress(player, Spell.KAMEHAMEHA, charge);
        Vec3 start = player.getEyePosition().add(0, -.28, 0);
        Vec3 tip=start.add(player.getLookAngle().scale(30));
        int reserved=Math.max(0,Math.min(3,budget));
        double width=AccessoryRolls.radius(player,1.65+3.45*scale);
        float power=10+18*scale;
        if(CombatClashes.busy(player))return 0;
        CombatClashes.beam(player,Spell.KAMEHAMEHA,start,tip,width,power,true,()->{
            Vec3 end=FracturedTerrain.beam(player,start,tip,reserved).end();
            hitArea(player,Spell.KAMEHAMEHA,start,end,distance->width,false,power,hit);
            MagicNetwork.studioEffect(player,MagicNetwork.Effect.SWEEP_BEAM,start,end,(float)width,MagicNetwork.VisualOrigin.KAMEHAMEHA,-1);
        });return reserved;
    }

    private static float progress(ServerPlayer player, Spell spell, int elapsed) {
        int ticks = spell.chargeTicks();
        return Math.min(1, elapsed / (float) (ticks > 0 ? AccessoryRolls.castTime(player, KiProfiles.chargeTime(player, ticks))
                : quickChargeTime(player, spell)));
    }

    static int quickChargeTime(ServerPlayer player, Spell spell) {
        int base = spell == Spell.KAMEHAMEHA_QUICK && Spellbook.rank(player, spell) > 0 ? 24 : quickWindup(spell);
        return AccessoryRolls.castTime(player, KiProfiles.chargeTime(player, base));
    }

    static int quickWindup(Spell spell) {
        return spell == Spell.KAMEHAMEHA_QUICK ? 14 : 18;
    }

    static boolean canUseGranRey(ServerPlayer player) {
        if (player.isCreative() || player.getHealth() > 6) return true;
        player.sendSystemMessage(Component.translatable("message.maxmod.hueco.cero_health"), true);
        return false;
    }

    static MagicNetwork.VisualOrigin granOrigin(HollowProgression.Profile profile){
        return switch(profile){case ORDINARY -> MagicNetwork.VisualOrigin.NONE;case SUDO -> MagicNetwork.VisualOrigin.GRAN_INCOMPLETE;case VASTO -> MagicNetwork.VisualOrigin.GRAN_REBIRTH;case SUPREME -> MagicNetwork.VisualOrigin.GRAN_SUPREME;};
    }

    static void granRey(ServerPlayer player) {
        if (!canUseGranRey(player)) return;
        if (!player.isCreative()) player.setHealth(player.getHealth() - 6);
        Vec3 eyes=player.getEyePosition().add(0,-.26,0);
        Vec3 hand=GranReyPose.chargeCenter(player.position(),player.getEyePosition(),player.getYRot(),player.getXRot(),
                player.getScale(),player.getMainArm()==net.minecraft.world.entity.HumanoidArm.RIGHT?1:-1,1,false,player.onGround());
        Vec3 start=AdvancedMagic.trace(player,eyes,hand);
        Vec3 direction = TargetLock.aim(player, start);
        double width = HollowProgression.technique(player,HollowBalance.Stat.GRAN_WIDTH);
        var profile = HollowProgression.profile(player);
        CombatClashes.beam(player,Spell.GRAN_REY_CERO,start,start.add(direction.scale(GRAN_LENGTH)),
                coneRadius(GRAN_LENGTH)*width*.55,56,true,()->granRelease(player,start,direction,width,profile));
    }
    private static void granRelease(ServerPlayer player,Vec3 start,Vec3 direction,double width,HollowProgression.Profile profile){
        Vec3 tip = start;
        int budget = GRAN_CARVE_BUDGET;
        for (int step = 1; step <= GRAN_LENGTH; step++) {
            Vec3 next = start.add(direction.scale(step));
            if (!loaded(player.level(), next)) break;
            Vec3 barrier = ExpansionMagic.barrierHit(player.level(), player, tip, next);
            if (barrier != null) {
                tip = barrier;
                break;
            }
            int core = clearCore(player, tip, next, budget);
            if (core < 0) break;
            budget -= core;
            double radius = coneRadius(step) * width;
            budget -= carve(player, tip, next, radius, false, budget);
            tip = next;
        }
        hitArea(player, Spell.GRAN_REY_CERO, start, tip, distance -> coneRadius(distance) * width, false, 56, new HashSet<>());
        MagicNetwork.studioEffect(player, MagicNetwork.Effect.GRAN_CERO, start, tip,
                (float) (coneRadius(start.distanceTo(tip)) * width), granOrigin(profile), -1);
        HollowReiatsu.release(player, HollowReiatsu.Beat.GRAN_REY, start, tip);
        HollowReiatsu.techniqueDetail(player,profile,HollowReiatsu.Beat.GRAN_CONTACT,tip,tip.add(tip.subtract(start).normalize()));
        var level = player.level();
        level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.7f, .67f);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, tip.x, tip.y, tip.z, 42, 1.2, 1.2, 1.2, .095);
    }

    private static double coneRadius(double distance) {
        return .42 + .156 * distance;
    }

    static void collectContacts(ServerLevel level, List<CombatInteractions.Contact> contacts) {
        var shots = SHOTS.get(level);
        if (shots == null) return;
        for (Shot shot : shots) {
            if (shot.life <= 0 || !(level.getEntity(shot.owner) instanceof ServerPlayer owner)) continue;
            CombatInteractions.register(contacts, shot, shot.contact, owner, shot.spell, shot.pos, shot.velocity, shot.radius,
                    () -> CombatInteractions.travelLimit(owner, shot.pos, shot.velocity, (float) shot.radius,
                        Math.max(.45, shot.radius + .22), target -> target instanceof LivingEntity living && AdvancedMagic.canHit(owner, living)
                            && CurtainVeils.projectileHit(level, shot.pos, living.getBoundingBox().getCenter()) == null));
        }
    }

    static void consumeContacts(ServerLevel level, Set<Object> consumed) {
        var shots = SHOTS.get(level);
        if (shots != null) shots.removeIf(consumed::contains);
    }

    static void tick(ServerLevel level) {
        tickBalaVolleys(level);
        List<Shot> active = SHOTS.get(level);
        if (active == null) return;
        active.removeIf(shot -> !advance(level, shot));
        if (active.isEmpty()) SHOTS.remove(level);
    }

    private static void add(ServerPlayer caster, Shot shot) {
        SHOTS.computeIfAbsent(caster.level(), level -> new ArrayList<>()).add(shot);
    }

    private static boolean advance(ServerLevel level, Shot shot) {
        if(shot.contact.cancelled)return false;
        if(shot.contact.held)return true;
        if (!(level.getEntity(shot.owner) instanceof ServerPlayer player) || !player.isAlive()) return false;
        if (TemporalMagic.frozen(player)) return true;
        Vec3 next = shot.pos.add(shot.velocity);
        if (!loaded(level, next) || shot.life-- <= 0) return false;
        boolean disc = shot.spell.destructoDisc();
        if (disc) {
            if (ExpansionMagic.barrierHit(level, player, shot.pos, next) != null) return false;
            int core = clearCore(player, shot.pos, next, shot.spell == Spell.DESTRUCTO_DISC ? shot.cuts : 0);
            if (core < 0) return false;
            shot.cuts -= core;
            if (shot.spell == Spell.DESTRUCTO_DISC)
                shot.cuts -= carve(player, shot.pos, next, shot.radius, true, shot.cuts);
            hitArea(player, shot.spell, shot.pos, next, distance -> shot.radius, true, shot.power, shot.hit);
        } else {
            Vec3 end = AdvancedMagic.traceAttack(player, shot.pos, next);
            var hit = ProjectileUtil.getEntityHitResult(level, player, shot.pos, end, new AABB(shot.pos, end).inflate(Math.max(.45, shot.radius + .22)),
                    target -> target instanceof LivingEntity living && AdvancedMagic.canHit(player, living)
                            && CurtainVeils.projectileHit(level, shot.pos, living.getBoundingBox().getCenter()) == null,
                    (float) shot.radius);
            if (hit != null) {
                var target = hit.getEntity();
                if (target instanceof LivingEntity living && shot.pvpBudget.hit(level, living,
                        AdvancedMagic.damage(level, HuecoMagic.CERO_DAMAGE, player, shot.pos),
                        Spell.BALA.damage(player, shot.power, target))) {
                    if (shot.volley == null || (!shot.volley.masteryAwarded
                            && living instanceof net.minecraft.world.entity.monster.Enemy)) {
                        HollowProgression.landed(player, Spell.BALA, living);
                        if (shot.volley != null) shot.volley.masteryAwarded = true;
                    }
                }
                HollowReiatsu.techniqueDetail(player,shot.volley == null ? HollowProgression.Profile.ORDINARY : shot.volley.profile,HollowReiatsu.Beat.BALA_CONTACT,hit.getLocation(),hit.getLocation().add(shot.velocity.normalize()));
                return false;
            }
            if (end.distanceToSqr(next) > .01) {
                HollowReiatsu.techniqueDetail(player,shot.volley == null ? HollowProgression.Profile.ORDINARY : shot.volley.profile,HollowReiatsu.Beat.BALA_CONTACT,end,end.add(shot.velocity.normalize()));
                return false;
            }
        }
        var effect = disc ? MagicNetwork.Effect.KI_DISK : MagicNetwork.Effect.BALA;
        var origin=disc?visualOrigin(shot.spell):shot.hollowOrigin;
        float flightProgress=disc?Math.clamp(1-shot.life/(float)shot.initialLife,0,1):-1;
        MagicNetwork.studioEffect(level,effect,shot.pos,next,shot.id,(float)shot.radius,origin,flightProgress);
        SpellReplay.spellEffect(player,shot.spell,new MagicNetwork.Visual(effect,shot.pos,next,shot.id,(float)shot.radius,origin,flightProgress));
        shot.pos = next;
        return true;
    }

    private static boolean loaded(ServerLevel level, Vec3 at) {
        BlockPos pos = BlockPos.containing(at);
        return level.hasChunkAt(pos) && level.isInWorldBounds(pos) && level.getWorldBorder().isWithinBounds(pos);
    }

    private static int clearCore(ServerPlayer player, Vec3 start, Vec3 end, int budget) {
        Vec3 eye = start;
        for (int cuts = 0; cuts <= 4; cuts++) {
            var hit = AdvancedMagic.traceBlock(player, eye, end);
            if (hit.getType() == HitResult.Type.MISS) return cuts;
            if (cuts >= budget || cuts == 4 || !player.mayBuild()
                    || !FracturedTerrain.fracture(player, hit.getBlockPos(), 128)) return -1;
            eye = hit.getLocation();
        }
        return -1;
    }

    private static int carve(ServerPlayer player, Vec3 start, Vec3 end, double radius, boolean flat, int budget) {
        return carve(player, start, end, radius, flat, budget, null);
    }

    private static int carve(ServerPlayer player, Vec3 start, Vec3 end, double radius, boolean flat, int budget,
                             Vec3 cutoff) {
        if (budget <= 0 || !player.mayBuild()) return 0;
        Vec3 axis = end.subtract(start).normalize();
        double length = start.distanceTo(end);
        AABB area = new AABB(start, end).inflate(radius, flat ? .85 : radius, radius);
        int cuts = 0;
        for (BlockPos pos : BlockPos.betweenClosed(BlockPos.containing(area.minX, area.minY, area.minZ),
                BlockPos.containing(area.maxX, area.maxY, area.maxZ))) {
            Vec3 center = Vec3.atCenterOf(pos);
            if (cutoff != null && center.subtract(cutoff).dot(axis) > 0) continue;
            Vec3 offset = center.subtract(start);
            double along = Math.clamp(offset.dot(axis), 0, length);
            Vec3 cross = offset.subtract(axis.scale(along));
            if (cross.lengthSqr() > radius * radius || flat && Math.abs(cross.y) > .74) continue;
            if (FracturedTerrain.fracture(player, pos, 110 + (int) (along * 6)) && ++cuts >= budget) break;
        }
        return cuts;
    }

    private static void hitArea(ServerPlayer player, Spell spell, Vec3 start, Vec3 end, DoubleUnaryOperator radius,
                                boolean flat, float strength, Set<Integer> hit) {
        double length = start.distanceTo(end);
        if (length < .10) return;
        Vec3 axis = end.subtract(start).scale(1 / length);
        var level = player.level();
        var damage = AdvancedMagic.damage(level, HuecoMagic.CERO_DAMAGE, player, start);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                new AABB(start, end).inflate(radius.applyAsDouble(length) + 1),
                entity -> AdvancedMagic.canHit(player, entity) && !hit.contains(entity.getId()))) {
            Vec3 offset = target.getBoundingBox().getCenter().subtract(start);
            double along = Math.clamp(offset.dot(axis), 0, length);
            Vec3 cross = offset.subtract(axis.scale(along));
            double distance = radius.applyAsDouble(along) + Math.min(.6, target.getBbWidth() * .48);
            double vertical = .72 + Math.min(.65, target.getBbHeight() * .35);
            if (offset.dot(axis) < -.1 || cross.lengthSqr() > distance * distance
                    || flat && Math.abs(cross.y) > vertical || !player.hasLineOfSight(target)
                    || ExpansionMagic.shielded(level, player, start, target)) continue;
            hit.add(target.getId());
            float amount = spell.damage(player, strength, target);
            if (spell == Spell.GRAN_REY_CERO && target instanceof ServerPlayer) amount = Math.min(6, amount);
            if (target.hurtServer((net.minecraft.server.level.ServerLevel) target.level(), damage, amount)) {
                if (spell == Spell.GRAN_REY_CERO) HollowProgression.landed(player, spell, target);
                if ((spell == Spell.KAMEHAMEHA_QUICK || spell.destructoDisc())
                        && target instanceof net.minecraft.world.entity.monster.Enemy)
                    Spellbook.practice(player, spell);
                MasteredMagic.ultimateHit(player, spell, target, spell == Spell.KAMEHAMEHA && strength >= 55);
                target.push(axis.x * .41, .12, axis.z * .41);
                target.hurtMarked = true;
            }
        }
    }
}
