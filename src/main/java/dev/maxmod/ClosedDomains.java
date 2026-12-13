package dev.maxmod;

import java.util.List;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.ModConfigSpec;

public final class ClosedDomains {
    public static final double FLOOR_OFFSET = .9;
    private static final List<Spell> VOID_REQUIREMENTS = List.of(Spell.CURSED_ENERGY, Spell.DIVERGENT_FIST,
            Spell.REVERSE_CURSED_TECHNIQUE, Spell.INFINITY, Spell.BLUE, Spell.REVERSAL_RED, Spell.HOLLOW_PURPLE);
    private static final List<Spell> SHRINE_REQUIREMENTS = List.of(Spell.CLEAVE, Spell.DISMANTLE, Spell.FUGA);
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    static final ModConfigSpec.IntValue FORMATION_TICKS = BUILDER.defineInRange("formationTicks", 40, 5, 200);
    static final ModConfigSpec.IntValue DISSIPATION_TICKS = BUILDER.defineInRange("dissipationTicks", 30, 1, 100);
    static final ModConfigSpec.IntValue SHRINE_PULSE_TICKS = BUILDER.defineInRange("shrine.pulseTicks", 10, 5, 100);
    private record RankBalance(ModConfigSpec.IntValue radius, ModConfigSpec.IntValue voidSeconds,
                               ModConfigSpec.IntValue shrineSeconds, ModConfigSpec.DoubleValue damage,
                               ModConfigSpec.IntValue cooldown) {}
    private static final List<RankBalance> RANKS = List.of(
            rank(1, 180), rank(2, 175), rank(3, 170), rank(4, 160), rank(5, 150));
    static final ModConfigSpec SPEC = BUILDER.build();

    private static RankBalance rank(int rank, int cooldown) {
        String key = "mastery.m" + rank + ".";
        return new RankBalance(BUILDER.defineInRange(key + "radius", 11 + rank, 6, 32),
                BUILDER.defineInRange(key + "voidSeconds", 9 + rank, 1, 60),
                BUILDER.defineInRange(key + "shrineSeconds", 11 + rank, 1, 60),
                BUILDER.defineInRange(key + "shrineDamage", 1.75 + rank * .25, 0, 40),
                BUILDER.defineInRange(key + "cooldownSeconds", cooldown, 1, 900));
    }
    private static final java.util.concurrent.atomic.AtomicInteger CAST_IDS = new java.util.concurrent.atomic.AtomicInteger(-1);
    private enum Authority {
        NORMAL, EXPANSION, CONCENTRATION, OPEN, SEALED, FURNACE;
        static Authority select(boolean supreme,int controls){
            if(!supreme)return NORMAL;
            if((controls&16)==0)return EXPANSION;
            if((controls&4)!=0)return OPEN;
            if((controls&8)!=0)return SEALED;
            if((controls&2)!=0)return FURNACE;
            return CONCENTRATION;
        }
        int radiusMultiplier(){return this==EXPANSION||this==OPEN||this==FURNACE?4:2;}
    }
    private static final class FurnaceFuel {
        int pulses;long last=Long.MIN_VALUE;boolean spent;
        void credit(long now){if(!spent&&last!=now){last=now;pulses=Math.min(6,pulses+1);}}
        boolean consume(){if(spent||pulses<6)return false;spent=true;return true;}
    }
    private record Formation(ServerLevel level, Spell spell, long start, int duration, int radius,
                             Vec3 origin, Vec3 shrineOffset, int castId, boolean supreme, float chantPower, Authority authority) {}
    private record Active(ServerLevel level, Spell spell, DomainSphere sphere, long start, long ends,
                          float damage, int pulseTicks, Map<LivingEntity, Vec3> captured, Vec3 shrineOffset,
                          int castId, DomainTerrain terrain, Map<java.util.UUID, Float> pvpSpent, boolean supreme, Authority authority, FurnaceFuel fuel) {
        boolean open(){return authority==Authority.OPEN;}
    }
    private static final Map<ServerPlayer, Formation> FORMING = new HashMap<>();
    private static final Map<ServerPlayer, Active> ACTIVE = new HashMap<>();

    static boolean forming(ServerPlayer player) {
        return FORMING.containsKey(player);
    }

    static void interruptFormation(ServerPlayer player) {
        Formation formation = FORMING.remove(player);
        if (formation != null) stopFormation(player, formation);
    }

    static boolean cancel(ServerPlayer player, Spell spell) {
        Formation forming = FORMING.get(player);
        if (forming != null && forming.spell == spell) {
            FORMING.remove(player);
            stopFormation(player, forming);
            return true;
        }
        Active active = ACTIVE.get(player);
        if (active == null || active.spell != spell) return false;
        ACTIVE.remove(player);
        show(player, active, true);
        return true;
    }

    static void begin(ServerPlayer player, Spell spell) {begin(player,spell,0);}
    static void begin(ServerPlayer player, Spell spell, int controls) {
        if (FORMING.containsKey(player) || ACTIVE.containsKey(player)) return;
        int ticks = FORMATION_TICKS.get();
        boolean supreme=spell==Spell.SHRINE_DOMAIN&&HeianSupreme.active(player);
        Vec3 offset = spell == Spell.SHRINE_DOMAIN ? Vec3.directionFromRotation(0, player.getYRot()).scale(supreme?-6.4:-3.2) : Vec3.ZERO;
        Vec3 at = player.getBoundingBox().getCenter();
        int castId = CAST_IDS.decrementAndGet();
        Authority authority=Authority.select(supreme,controls|(player.isShiftKeyDown()?16:0));
        int radius = balance(player, spell).radius.get() * authority.radiusMultiplier();
        if(supreme)player.sendSystemMessage(Component.literal("Shrine Authority · "+authority.name()),true);
        float chantPower=supreme?HeianSupreme.consumeChant(player,Spell.SHRINE_DOMAIN):1f;
        Formation formation = new Formation(player.level(), spell, player.level().getGameTime(), ticks, radius, at, offset, castId,supreme,chantPower,authority);
        FORMING.put(player, formation);
        showFormation(formation, 0);
        MagicNetwork.effect(player, MagicNetwork.Effect.DOMAIN_GATHER, at, at.add(0, supreme?ticks:Math.max(1,ticks*.31), 0),
                spell == Spell.SHRINE_DOMAIN ? ShrineVisualStage.gatherScale(supreme,authority==Authority.OPEN) : 1);
        MagicCasting.playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
    }

    static void clear(ServerPlayer owner) {
        Formation forming = FORMING.remove(owner);
        if (forming != null) stopFormation(owner, forming);
        Active removed = ACTIVE.remove(owner);
        if (removed != null) show(owner, removed, true);
        for (Active active : ACTIVE.values()) {
            if (active.captured.remove(owner) != null && active.spell == Spell.INFINITE_VOID) sendVoid(owner, 0);
        }
    }

    static boolean rescue(ServerPlayer player) {
        Formation forming = FORMING.remove(player);
        boolean changed = forming != null;
        if (forming != null) stopFormation(player, forming);
        for (ServerPlayer owner : List.copyOf(ACTIVE.keySet())) {
            Active domain = ACTIVE.get(owner);
            if (domain==null) continue;
            if (owner == player || !domain.open()&&domain.captured.containsKey(player)) {
                ACTIVE.remove(owner);
                show(owner, domain, true);
                changed = true;
            }
        }
        return changed;
    }

    public static boolean locked(LivingEntity entity) {
        return ACTIVE.entrySet().stream().anyMatch(entry -> entry.getKey() != entity
                && entry.getValue().spell == Spell.INFINITE_VOID && entry.getValue().level == entity.level()
                && entry.getValue().captured.containsKey(entity));
    }

    static boolean consumeFurnaceFuel(ServerPlayer p){
        Active a=ACTIVE.get(p);
        if(!HeianSupreme.active(p)||a==null||a.level!=p.level()||a.authority!=Authority.FURNACE||p.level().getGameTime()>=a.ends||!a.sphere.contains(p.getBoundingBox().getCenter())||!a.fuel.consume())return false;
        p.sendSystemMessage(Component.literal("Shrine Authority · Furnace empowered"),true);
        return true;
    }

    static boolean containsPoint(ServerLevel level,Vec3 at){return ACTIVE.values().stream().anyMatch(active->active.level==level&&active.sphere.contains(at));}

    static Vec3 barrier(ServerLevel level, Vec3 from, Vec3 to) {
        double first = Double.POSITIVE_INFINITY;
        for (Active active : ACTIVE.values())
            if (active.level == level&&!active.open()) first = Math.min(first, active.sphere.crossing(from, to));
        return Double.isFinite(first) ? from.lerp(to, first) : null;
    }

    static void attack(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer attacker)) return;
        if (locked(attacker) || barrier(attacker.level(), attacker.getEyePosition(),
                event.getTarget().getBoundingBox().getCenter()) != null) event.setCanceled(true);
    }

    static void projectileSpawn(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel) || event.loadedFromDisk()
                || !(event.getEntity() instanceof net.minecraft.world.entity.projectile.Projectile projectile)
                || !(projectile.getOwner() instanceof LivingEntity owner)) return;
        if (locked(owner)) event.setCanceled(true);
    }

    static void startItemUse(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start event) {
        LivingEntity entity = event.getEntity();
        if (entity.level() instanceof ServerLevel && locked(entity)
                && event.getItem().getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem)
            event.setCanceled(true);
    }

    static void damage(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        LivingEntity target = event.getEntity();
        Vec3 targetCenter = target.getBoundingBox().getCenter();
        Vec3 impactOrigin = event.getSource().getSourcePosition();
        if (event.getSource().getEntity() instanceof LivingEntity attacker
                && (locked(attacker) || barrier(level, attacker.getBoundingBox().getCenter(), targetCenter) != null)
                || impactOrigin != null && barrier(level, impactOrigin, targetCenter) != null)
            event.setCanceled(true);
    }

    static void teleport(net.neoforged.neoforge.event.entity.EntityTeleportEvent event) {
        if (!(event.getEntity() instanceof LivingEntity entity) || entity.isSpectator()
                || !(entity.level() instanceof ServerLevel level)) return;
        Vec3 from = entity.getBoundingBox().getCenter();
        Vec3 to = event.getTarget().add(from.subtract(entity.position()));
        ServerLevel destination = event.getTargetLevel();
        boolean changesLevel = destination != null && destination != level;
        for (var entry : ACTIVE.entrySet()) {
            Active domain = entry.getValue();
            if(domain.open())continue;
            boolean captured = domain.level == level && domain.captured.containsKey(entity);
            boolean combatant = eligible(entry.getKey(), entity);
            boolean blocked = changesLevel
                    ? captured || domain.level == destination && combatant && domain.sphere.contains(to)
                    : domain.level == level && (captured || combatant) && Double.isFinite(domain.sphere.crossing(from, to));
            if (blocked) {
                event.setCanceled(true);
                return;
            }
        }
    }

    static void travel(net.neoforged.neoforge.event.entity.EntityTravelToDimensionEvent event) {
        if (ACTIVE.values().stream().anyMatch(domain -> !domain.open()&&domain.captured.containsKey(event.getEntity())))
            event.setCanceled(true);
    }

    static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clear(player);
    }

    static void changedDimension(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clear(player);
    }

    static void died(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && !player.isAlive()) clear(player);
    }

    static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload event) {
        if (!(event.getLevel() instanceof ServerLevel level)) return;
        FORMING.entrySet().removeIf(entry -> entry.getValue().level == level);
        for (var entry : List.copyOf(ACTIVE.entrySet())) {
            if (entry.getValue().level == level && ACTIVE.remove(entry.getKey(), entry.getValue()))
                show(entry.getKey(), entry.getValue(), true);
        }
        DomainTerrain.unload(level);
    }

    static void moved(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
        if (ACTIVE.isEmpty() || !(event.getEntity() instanceof LivingEntity entity)
                || !(entity.level() instanceof ServerLevel level) || entity.isSpectator()) return;
        Vec3 before = entity.oldPosition();
        Vec3 offset = entity.getBoundingBox().getCenter().subtract(entity.position());
        Vec3 from = before.add(offset), to = entity.getBoundingBox().getCenter();
        for (var entry : ACTIVE.entrySet()) {
            Active domain = entry.getValue();
            if (domain.level != level||domain.open()) continue;
            if (domain.captured.containsKey(entity)) {
                if (raiseToFloor(level, entity, domain.sphere)) continue;
                if (!domain.sphere.contains(to)) {
                    returnToSide(level, entity, domain.sphere, domain.captured.get(entity), true);
                } else if (entity != entry.getKey() && domain.spell == Spell.INFINITE_VOID) {
                    // Keep falling and settling under gravity, while rejecting client-driven lateral motion and jumps.
                    Vec3 still = new Vec3(before.x, Math.min(before.y, entity.getY()), before.z);
                    if (still.distanceToSqr(entity.position()) > .0004 && domain.sphere.contains(still.add(offset)))
                        correct(level, entity, still);
                }
                continue;
            }
            if (eligible(entry.getKey(), entity) && !domain.sphere.contains(from)
                    && Double.isFinite(domain.sphere.crossing(from, to)))
                returnToSide(level, entity, domain.sphere, before, false);
        }
    }

    private static boolean eligible(ServerPlayer owner, LivingEntity target) {
        return AdvancedMagic.canHit(owner, target) && (target instanceof net.minecraft.world.entity.monster.Enemy
                || target instanceof ServerPlayer p && UtilityMagic.combatTagged(owner) && UtilityMagic.combatTagged(p));
    }

    private static void returnToSide(ServerLevel level, LivingEntity entity, DomainSphere sphere,
                                     Vec3 previous, boolean inside) {
        Vec3 offset = entity.getBoundingBox().getCenter().subtract(entity.position());
        if (sphere.contains(previous.add(offset)) == inside && correct(level, entity, previous)) return;
        for (int distance = 1; distance <= 3; distance++) {
            for (int x = -distance; x <= distance; x++) {
                for (int y = -distance; y <= distance; y++) {
                    for (int z = -distance; z <= distance; z++) {
                        if (Math.abs(x) + Math.abs(y) + Math.abs(z) != distance) continue;
                        Vec3 candidate = previous.add(x, y, z);
                        if (sphere.contains(candidate.add(offset)) == inside && correct(level, entity, candidate)) return;
                    }
                }
            }
        }
    }

    private static boolean correct(ServerLevel level, LivingEntity entity, Vec3 destination) {
        if (!level.hasChunkAt(net.minecraft.core.BlockPos.containing(destination))
                || !level.noCollision(entity, entity.getBoundingBox().move(destination.subtract(entity.position())))) return false;
        entity.teleportTo(destination.x, destination.y, destination.z);
        Vec3 motion = entity.getDeltaMovement();
        entity.setDeltaMovement(0, Math.min(0, motion.y), 0);
        entity.hurtMarked = true;
        return true;
    }

    private static boolean raiseToFloor(ServerLevel level, LivingEntity entity, DomainSphere sphere) {
        double floor = sphere.center().y - FLOOR_OFFSET;
        if (entity.getY() >= floor) return false;
        Vec3 destination = new Vec3(entity.getX(), floor, entity.getZ());
        Vec3 offset = entity.getBoundingBox().getCenter().subtract(entity.position());
        Vec3 movement = entity.getDeltaMovement();
        if (!sphere.contains(destination.add(offset)) || !correct(level, entity, destination)) return false;
        entity.setDeltaMovement(movement.x, 0, movement.z);
        entity.resetFallDistance();
        entity.setOnGround(true);
        return true;
    }

    public static double collisionFloor(LivingEntity entity, Vec3 motion) {
        for (Active domain : ACTIVE.values()) {
            if (domain.level != entity.level() || domain.open() || !domain.captured.containsKey(entity)) continue;
            if (domain.sphere.contains(entity.getBoundingBox().getCenter().add(motion.x, 0, motion.z)))
                return domain.sphere.center().y - FLOOR_OFFSET;
        }
        return Double.NEGATIVE_INFINITY;
    }

    static void tick(ServerLevel level, long now) {
        DomainTerrain.restore(level);
        var forming = FORMING.entrySet().iterator();
        while (forming.hasNext()) {
            var entry = forming.next();
            var owner = entry.getKey();
            var cast = entry.getValue();
            if (cast.level != level) continue;
            if (!valid(owner, level, cast.spell) || TemporalMagic.frozen(owner) || locked(owner)) {
                forming.remove();
                stopFormation(owner, cast);
                continue;
            }
            int age = (int) (now - cast.start);
            if (age < cast.duration) {
                if (!ChargeAnchor.hold(owner, cast)) { forming.remove(); stopFormation(owner, cast); continue; }
                if (age > 0 && age % 8 == 0) showFormation(cast, age);
                continue;
            }
            forming.remove();
            RankBalance balance = balance(owner, cast.spell);
            double floor = Math.clamp(Math.floor(owner.getY()), level.getMinY() + 1, level.getMaxY() - 1);
            var center = new Vec3(owner.getX(), floor + FLOOR_OFFSET, owner.getZ());
            var sphere = new DomainSphere(center, cast.radius);
            if (ACTIVE.values().stream().anyMatch(active -> active.level == level && sphere.overlaps(active.sphere))) {
                stopFormation(owner, cast);
                continue;
            }
            var captured = new HashMap<LivingEntity, Vec3>();
            for (var target : ElementalMagic.victims(owner, center, sphere.radius())) {
                if (!eligible(owner, target)) continue;
                captured.put(target, target.position());
            }
            captured.put(owner, owner.position());
            long duration=(cast.spell == Spell.INFINITE_VOID ? balance.voidSeconds.get() : balance.shrineSeconds.get()) * 20L;
            if(cast.authority==Authority.SEALED)duration=duration*3/2;
            long ends=now+duration;
            Active domain = new Active(level, cast.spell, sphere, now, ends, balance.damage.get().floatValue()*(cast.supreme?2.4f:1f)*cast.chantPower*(cast.authority==Authority.FURNACE?.75f:1f),
                    cast.authority==Authority.CONCENTRATION?Math.max(5,SHRINE_PULSE_TICKS.get()/2):SHRINE_PULSE_TICKS.get(), captured, cast.shrineOffset, cast.castId, cast.authority==Authority.OPEN?null:new DomainTerrain(owner, sphere), new HashMap<>(),cast.supreme,cast.authority,new FurnaceFuel());
            ACTIVE.put(owner, domain);
            show(owner, domain, false);
            level.playSound(null, net.minecraft.core.BlockPos.containing(center),
                    cast.spell == Spell.SHRINE_DOMAIN ? net.minecraft.sounds.SoundEvents.RESPAWN_ANCHOR_CHARGE
                            : net.minecraft.sounds.SoundEvents.BEACON_ACTIVATE,
                    net.minecraft.sounds.SoundSource.PLAYERS, 1.3f, .66f);
            if (cast.spell == Spell.INFINITE_VOID) {
                for (LivingEntity target : captured.keySet())
                    if (target instanceof ServerPlayer rival && rival != owner) {
                        MagicCasting.suppress(rival);
                        sendVoid(rival, (int) (ends - now));
                    }
            }
            if (captured.keySet().stream().anyMatch(target -> target instanceof net.minecraft.world.entity.monster.Enemy))
                Spellbook.practice(owner, cast.spell);
            MagicCasting.recover(owner, cast.spell, balance.cooldown.get() * 20);
            MagicCasting.playPose(owner, cast.spell, MagicNetwork.CastPhase.RELEASE);
        }
        for (var entry : List.copyOf(ACTIVE.entrySet())) {
            var owner = entry.getKey();
            var domain = entry.getValue();
            if (domain.level != level) continue;
            if (now >= domain.ends || !valid(owner, level, domain.spell)) {
                ACTIVE.remove(owner, domain);
                show(owner, domain, true);
                continue;
            }
            if ((now - domain.start) % 12 == 0 && now != domain.start) show(owner, domain, false);
            if(domain.terrain!=null)domain.terrain.clear(owner, domain.ends);
            int pulseTicks = domain.pulseTicks;
            if(domain.open()){
                if((now-domain.start)%pulseTicks!=0)continue;
                domain.captured.clear();
                for(var target:ElementalMagic.victims(owner,domain.sphere.center(),domain.sphere.radius()))
                    if(eligible(owner,target)&&domain.sphere.contains(target.getBoundingBox().getCenter()))domain.captured.put(target,target.position());
            }
            for (var occupant : List.copyOf(domain.captured.entrySet())) {
                var target = occupant.getKey();
                if (!target.isAlive() || target.level() != level || target != owner && !AdvancedMagic.canHit(owner, target)) {
                    domain.captured.remove(target);
                    if (domain.spell == Spell.INFINITE_VOID && target instanceof ServerPlayer rival && rival != owner)
                        sendVoid(rival, 0);
                    continue;
                }
                Vec3 previous = occupant.getValue();
                if(!domain.open()){
                    raiseToFloor(level, target, domain.sphere);
                    if (domain.sphere.contains(target.getBoundingBox().getCenter())) domain.captured.put(target, target.position());
                    else returnToSide(level, target, domain.sphere, previous, true);
                }
                if (target == owner) continue;
                if (domain.spell == Spell.INFINITE_VOID) {
                    var velocity = target.getDeltaMovement();
                    target.setDeltaMovement(0, Math.min(0, velocity.y), 0);
                    target.setSprinting(false);
                    if (target.isUsingItem()
                            && target.getUseItem().getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem)
                        target.stopUsingItem();
                    if (target instanceof net.minecraft.world.entity.Mob mob) {
                        mob.getNavigation().stop();
                        mob.setTarget(null);
                    }
                } else if ((now - domain.start) % pulseTicks == 0) {
                    Vec3 at = target.getBoundingBox().getCenter();
                    Vec3 origin = domain.sphere.center();
                    if (!domain.sphere.contains(at) || domain.damage <= 0
                            || ExpansionMagic.barrierHit(level, owner, origin, at) != null) continue;
                    boolean supreme = domain.supreme;
                    float power = Spell.SHRINE_DOMAIN.damage(owner, domain.damage, target, supreme);
                    // Each formed domain owns a per-victim budget, independent of later form expiry.
                    if (target instanceof ServerPlayer) {
                        float remaining = PvPBalance.directBudget(supreme ? Spell.Tier.SSS : Spell.Tier.SS)
                                - domain.pvpSpent.getOrDefault(target.getUUID(), 0f);
                        power = Math.min(power, Math.max(0, remaining));
                    }
                    if (power <= 0) continue;
                    boolean damaged = target.hurtServer(level,
                            AdvancedMagic.damage(level, HuecoMagic.CERO_DAMAGE, owner, origin), power);
                    if (damaged) {
                        if(supreme)HeianSynergy.shrine(owner,target);
                        if(domain.authority==Authority.FURNACE){
                            int before=domain.fuel.pulses;domain.fuel.credit(now);
                            if(before<6&&domain.fuel.pulses==6)owner.sendSystemMessage(Component.literal("Shrine Authority · Furnace ready"),true);
                        }
                        if (target instanceof ServerPlayer) domain.pvpSpent.merge(target.getUUID(), power, Float::sum);
                        if (supreme && HeianSupreme.active(owner) && target instanceof net.minecraft.world.entity.monster.Enemy)
                            Spellbook.practice(owner, Spell.HEIAN_ERA);
                        long pulse = (now - domain.start) / pulseTicks;
                        double angle = pulse * 2.39996 + target.getId() * .61;
                        Vec3 approach = new Vec3(Math.cos(angle), .24 * Math.sin(angle * 2), Math.sin(angle));
                        var impact = (pulse & 1) == 0 ? MagicNetwork.Effect.CLEAVE_CONTACT
                                : MagicNetwork.Effect.DISMANTLE_IMPACT;
                        MagicNetwork.effect(level, impact, at, at.add(approach), owner.getId(), .8f);
                    }
                }
            }
        }
    }

    private static void showFormation(Formation formation, int age) {
        Vec3 origin = formation.origin;
        MagicNetwork.domainVisual(formation.level, origin, origin.add(formation.shrineOffset).add(0, ShrineVisualStage.formation(formation.duration,formation.authority==Authority.OPEN), 0),
                formation.castId, formation.spell == Spell.SHRINE_DOMAIN ? -formation.radius : formation.radius, age);
    }

    private static void stopFormation(ServerPlayer owner, Formation formation) {
        MagicNetwork.domainVisual(formation.level, formation.origin, formation.origin, formation.castId, 0, 0);
        MagicNetwork.effect(formation.level, MagicNetwork.Effect.DOMAIN_GATHER, formation.origin, formation.origin,
                owner.getId(), 0);
        MagicCasting.playPose(owner, formation.spell, MagicNetwork.CastPhase.CANCEL);
    }

    private static void show(ServerPlayer owner, Active domain, boolean ending) {
        if (ending&&domain.terrain!=null) domain.terrain.release();
        if (ending && domain.spell == Spell.INFINITE_VOID)
            for (LivingEntity entity : domain.captured.keySet())
                if (entity instanceof ServerPlayer rival && rival != owner) sendVoid(rival, 0);
        Vec3 at = domain.sphere.center();
        if (ending) domain.level.playSound(null, net.minecraft.core.BlockPos.containing(at),
                domain.spell == Spell.SHRINE_DOMAIN ? net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_BREAK
                        : net.minecraft.sounds.SoundEvents.BEACON_DEACTIVATE,
                net.minecraft.sounds.SoundSource.PLAYERS, .85f, .76f);
        if(ending&&domain.open()){MagicNetwork.domainVisual(domain.level,at,at,domain.castId,0,0);return;}
        float radius = (float) domain.sphere.radius();
        float profile = domain.spell == Spell.SHRINE_DOMAIN ? -radius : radius;
        MagicNetwork.domainVisual(domain.level, at,
                at.add(domain.shrineOffset).add(0, ending ? -DISSIPATION_TICKS.get() : visualStage(domain.authority), 0), domain.castId, profile,
                ending ? 0 : (int) (domain.level.getGameTime() - domain.start));
    }

    // Preserve formation (>2), open (2), ending (<0), and ordinary closed (1)
    // contracts. Fractional active stages identify the closed Supreme variants.
    private static double visualStage(Authority authority){
        return switch(authority){
            case NORMAL -> 1;
            case EXPANSION -> 1.125;
            case CONCENTRATION -> 1.25;
            case SEALED -> 1.375;
            case FURNACE -> 1.4375;
            case OPEN -> 2;
        };
    }

    private static void sendVoid(ServerPlayer player, int ticks) {
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, new MagicNetwork.VoidStatus(ticks));
    }

    private static boolean valid(ServerPlayer owner, ServerLevel level, Spell spell) {
        return owner.level() == level && owner.isAlive() && !owner.isSpectator() && !Fullbring.sealed(owner)
                && !CurtainVeils.noMagic(owner) && Spellbook.knows(owner, spell) && Spellbook.equipped(owner, spell);
    }

    private ClosedDomains() {}

    private static RankBalance balance(ServerPlayer owner, Spell spell) {
        int mastery = spell.disciplineMasteryRank(Spellbook.masteryCredits(owner, spell));
        return balance(mastery);
    }

    private static RankBalance balance(int mastery) {
        return RANKS.get(Math.clamp(mastery, 1, RANKS.size()) - 1);
    }

    public record DomainStats(int radius, int durationSeconds, int cooldownSeconds) {}

    public static DomainStats stats(Spell spell, int mastery) {
        RankBalance balance = balance(mastery);
        var duration = spell == Spell.INFINITE_VOID ? balance.voidSeconds : balance.shrineSeconds;
        return new DomainStats(displayValue(balance.radius) * 2, displayValue(duration), displayValue(balance.cooldown));
    }

    private static int displayValue(ModConfigSpec.IntValue value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }

    static boolean isDomain(Spell spell) { return spell == Spell.INFINITE_VOID || spell == Spell.SHRINE_DOMAIN; }

    static void unlock(ServerPlayer player, CompoundTag book) {
        if (!book.getBooleanOr(Spell.INFINITE_VOID.id, false) && mastered(player, VOID_REQUIREMENTS)) {
            book.putBoolean(Spell.INFINITE_VOID.id, true);
            notifyUnlock(player, Spell.INFINITE_VOID);
        }
        if (ordinaryShrine(player) && !book.getBooleanOr("shrine_domain_announced", false)) {
            book.putBoolean("shrine_domain_announced", true);
            notifyUnlock(player, Spell.SHRINE_DOMAIN);
        } else if (!CursedMagic.afflicted(player)) {
            book.remove("shrine_domain_announced");
        }
    }

    static boolean ordinaryShrine(ServerPlayer player) {
        return CursedMagic.hasOrdinaryShrineAccess(player) && mastered(player, SHRINE_REQUIREMENTS);
    }

    private static boolean mastered(ServerPlayer player, List<Spell> requirements) {
        return requirements.stream().allMatch(spell -> WaterProgression.rank(player, spell) == 5);
    }

    private static void notifyUnlock(ServerPlayer player, Spell spell) {
        player.sendSystemMessage(Component.translatable("message.maxmod.learned", spell.nameText()), true);
    }
}
