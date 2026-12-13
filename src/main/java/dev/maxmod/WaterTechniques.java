package dev.maxmod;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

final class WaterTechniques {
    private static final Map<ServerPlayer, Pillar> PILLARS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Wave> WAVES = new WeakHashMap<>();
    private static final Map<ServerPlayer, Vec3> WALKS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Dive> DIVES = new WeakHashMap<>();

    private static final net.minecraft.resources.Identifier DIVE_SPEED = MaxMod.id("awakened_waterlung");
    private static final Map<ServerPlayer, OceanicPath> PATHS = new WeakHashMap<>();
    private static int platformTicks() { return WaterBalance.PATH_LIFE.get(); }


    private record OceanicPath(ServerLevel level, PrimordialTide.Profile profile,
                               Map<BlockPos, Long> supports) {}

    private record Dive(ServerLevel level, long ends, Vec3 origin, PrimordialTide.Profile profile) {}

    private static final class Pillar {
        final ServerLevel level;
        final Vec3 origin;
        final int base;
        final PrimordialTide.Profile profile;
        int height;
        boolean credited;
        Pillar(ServerLevel level, Vec3 origin, int height, PrimordialTide.Profile profile) {
            this.level = level;
            this.origin = origin;
            this.base = this.height = height;
            this.profile = profile;
        }
    }

    private record Wave(ServerLevel level, Vec3 origin, Vec3 aim, long start, Set<Integer> hit, boolean focused, PrimordialTide.Profile profile, int travelTicks, double speed, float radiusBonus) {}

    private WaterTechniques() {}

    static boolean toggleOff(ServerPlayer player, Spell spell) {
        if (spell != Spell.WATER_PILLAR || PILLARS.remove(player) == null) return false;
        MagicCasting.playPose(player, spell, MagicNetwork.CastPhase.CANCEL);
        return true;
    }

    static boolean cast(ServerPlayer player, Spell spell) {
        if (spell == Spell.WATER_PILLAR) {
            int water = surface(player);
            if (!player.mayBuild() || water == Integer.MIN_VALUE && Spellbook.rank(player, spell) < 3) return false;
            PILLARS.put(player, new Pillar(player.level(), player.position(),
                    water == Integer.MIN_VALUE ? player.getBlockY() : Math.max(water + 2, player.getBlockY()), PrimordialTide.profile(player)));
        } else {
            Vec3 look = Vec3.directionFromRotation(0, player.getYRot());
            Vec3 from = player.position().add(look.scale(.6));
            var wave = new Wave(player.level(), from, look, player.level().getGameTime(), new HashSet<>(),
                    player.isShiftKeyDown() && Spellbook.rank(player, spell) >= 2, PrimordialTide.profile(player),
                    AccessoryRolls.projectileLife(player, 29), .79 * AccessoryRolls.multiplier(player, AccessoryRolls.Stat.PROJECTILE_SPEED),
                    AccessoryRolls.multiplier(player, AccessoryRolls.Stat.TECHNIQUE_RADIUS));
            WAVES.put(player, wave);
        }
        return true;
    }

    static void tick(ServerPlayer player) {
        tickWalking(player);
        Dive dive = DIVES.get(player);
        boolean swift = dive != null && dive.profile != PrimordialTide.Profile.ORDINARY
                && dive.level == player.level() && dive.ends > player.level().getGameTime()
                && player.isAlive() && player.isUnderWater() && !CurtainVeils.noMagic(player)
                && player.hasEffect(net.minecraft.world.effect.MobEffects.WATER_BREATHING);
        diveSpeed(player, swift);
        if (swift && player.level().getGameTime() % 6 == 0 && player.getDeltaMovement().lengthSqr() > .01) {
            Vec3 at = player.getBoundingBox().getCenter();
            MagicNetwork.studioEffect(player, MagicNetwork.Effect.WATER_DRAW,
                    at.subtract(player.getDeltaMovement().scale(4)), at, .6f, MagicNetwork.VisualOrigin.WATERLUNG_TRAIL,-1);
        }
        if (dive != null && (dive.level != player.level() || dive.ends <= player.level().getGameTime()
                || !player.hasEffect(net.minecraft.world.effect.MobEffects.WATER_BREATHING))) {
            DIVES.remove(player);
        } else if (dive != null) {
            Vec3 origin = player.isUnderWater() ? dive.origin == null ? player.position() : dive.origin : null;
            if (origin != null && origin.distanceToSqr(player.position()) >= 64) {
                Spellbook.practice(player, Spell.WATERLUNG);
                origin = player.position();
            }
            if (origin != dive.origin) DIVES.put(player, new Dive(dive.level, dive.ends, origin, dive.profile));
        }
        var pillar = PILLARS.get(player);
        if (pillar != null) promote(player, pillar);
        var wave = WAVES.get(player);
        if (wave != null) advance(player, wave);
    }

    static void beginDive(ServerPlayer player) {
        DIVES.put(player, new Dive(player.level(), player.level().getGameTime()
                + Spellbook.duration(player, Spell.WATERLUNG, 1200), player.isUnderWater() ? player.position() : null, PrimordialTide.profile(player)));
    }

    static void beginWalking(ServerPlayer player) {
        var profile = PrimordialTide.profile(player);
        var old = PATHS.get(player);
        PATHS.put(player, new OceanicPath(player.level(), profile,
                    old != null && old.level == player.level() ? old.supports : new java.util.HashMap<>()));
    }

    private static void pave(ServerPlayer player) {
        OceanicPath path = PATHS.get(player);
        if (path == null) return;
        if (path.level != player.level()) {
            PATHS.remove(player);
            return;
        }
        long now = path.level.getGameTime();
        path.supports.values().removeIf(expires -> expires <= now);
        if (now % 5 == 0) {
            path.supports.forEach((block, expires) -> {
                if (expires - now <= 10 && path.level.hasChunkAt(block)
                        && path.level.getBlockState(block).is(MaxMod.SUMMONED_WATER.get())) {
                    Vec3 edge = Vec3.atBottomCenterOf(block).add(0, 1.03, 0);
                    if(!VeilFxNetwork.nativeParticles(path.level,VeilFxNetwork.ParticlePhase.OCEAN_PATH_EXPIRY,edge,edge,Math.clamp((10-(expires-now))/10f,0,1),0))
                        path.level.sendParticles(ParticleTypes.DRIPPING_WATER, edge.x, edge.y, edge.z,
                            3, .37, .02, .37, 0);
                }
            });
        }
        if (path.profile == PrimordialTide.Profile.ORDINARY && player.hasEffect(MaxMod.WATER_WALKING)) return;
        if (!player.hasEffect(MaxMod.WATER_WALKING)) {
            if (path.supports.isEmpty()) PATHS.remove(player);
            return;
        }
        int interval = path.profile == PrimordialTide.Profile.VAPOR ? 2 : 4;
        if (now % interval != 0 || !player.isAlive() || player.isSpectator() || player.isPassenger()
                || player.isFallFlying() || player.getAbilities().flying || player.isShiftKeyDown()
                || player.getDeltaMovement().y < -.45 || !Spellbook.equipped(player, Spell.WATER_WALKING)
                || Fullbring.sealed(player) || CurtainVeils.noMagic(player) || TemporalMagic.frozen(player)) return;
        BlockPos feet = BlockPos.containing(player.position().add(0, -.03, 0));
        if (!path.level.hasChunkAt(feet) || !path.level.getBlockState(feet).isAir()
                && !path.level.getBlockState(feet).is(MaxMod.SUMMONED_WATER.get())) return;
        if (player.getY() < feet.getY() + .99) return;
        boolean created = support(player, path, feet, now);
        if (!created && !path.supports.containsKey(feet)) return;
        for (var direction : net.minecraft.core.Direction.Plane.HORIZONTAL)
            created |= support(player, path, feet.relative(direction), now);
        if (path.profile == PrimordialTide.Profile.LIQUID) {
            for (int x : new int[]{-1, 1}) for (int z : new int[]{-1, 1})
                created |= support(player, path, feet.offset(x, 0, z), now);
        }
        if (created) {
            Vec3 surface = Vec3.atBottomCenterOf(feet).add(0, 1.02, 0);
            MagicNetwork.studioEffect(player, MagicNetwork.Effect.WATER_DRAW,
                    surface.add(0, -.65, 0), surface, 1.1f, MagicNetwork.VisualOrigin.OCEAN_PATH_DRAW,-1);
            MagicNetwork.studioEffect(player, MagicNetwork.Effect.OCEANIC_PATH, surface,
                    surface.add(0, platformTicks(), 0), path.profile == PrimordialTide.Profile.LIQUID ? 1.48f : 1.29f,
                    path.profile == PrimordialTide.Profile.LIQUID ? MagicNetwork.VisualOrigin.OCEAN_PATH_LIQUID : MagicNetwork.VisualOrigin.OCEAN_PATH_VAPOR,-1);
            if(!VeilFxNetwork.nativeParticles(path.level,VeilFxNetwork.ParticlePhase.OCEAN_PATH_DRAW,surface,surface,0,0))
                path.level.sendParticles(ParticleTypes.SPLASH, surface.x, surface.y, surface.z, 8, .75, .08, .75, .035);
        }
    }

    private static boolean support(ServerPlayer player, OceanicPath path, BlockPos block, long now) {
        if (path.supports.containsKey(block) || path.supports.size() >= WaterBalance.PATH_CAP.get()
                || !path.level.hasChunkAt(block) || !path.level.getBlockState(block).isAir()) return false;
        if (!FracturedTerrain.summon(player, block, FracturedTerrain.Kind.WATER, platformTicks(), false)) return false;
        path.supports.put(block, now + platformTicks());
        return true;
    }

    private static void tickWalking(ServerPlayer player) {
        pave(player);
        if (!player.hasEffect(MaxMod.WATER_WALKING)) {
            WALKS.remove(player);
            return;
        }
        BlockPos below = BlockPos.containing(player.position().add(0, -.23, 0));
        if (!player.onGround() || (!player.level().getFluidState(below).is(FluidTags.WATER) && !isPathSupport(player, below))) {
            WALKS.remove(player);
            return;
        }
        Vec3 start = WALKS.computeIfAbsent(player, ignored -> player.position());
        if (start.distanceToSqr(player.position()) >= 36) {
            Spellbook.practice(player, Spell.WATER_WALKING);
            WALKS.put(player, player.position());
        }
    }

    private static boolean isPathSupport(ServerPlayer player, BlockPos block) {
        var path = PATHS.get(player);
        return path != null && path.level == player.level() && path.supports.containsKey(block)
                && player.level().getBlockState(block).is(MaxMod.SUMMONED_WATER.get());
    }

    private static int surface(ServerPlayer player) {
        var world = player.level();
        BlockPos head = player.blockPosition();
        if (!world.hasChunkAt(head)) return Integer.MIN_VALUE;
        for (int y = 0; y <= 17; y++) {
            var pos = head.below(y);
            if (!world.isInWorldBounds(pos)) break;
            if (!world.getBlockState(pos).is(MaxMod.SUMMONED_WATER.get())
                    && world.getFluidState(pos).is(FluidTags.WATER)) return pos.getY();
            if (world.getBlockState(pos).isCollisionShapeFullBlock(world, pos)
                    && !world.getBlockState(pos).is(MaxMod.SUMMONED_WATER.get())) return Integer.MIN_VALUE;
        }
        return Integer.MIN_VALUE;
    }

    private static void promote(ServerPlayer player, Pillar pillar) {
        if (pillar.level != player.level() || !player.isAlive() || Fullbring.sealed(player) || CurtainVeils.noMagic(player)
                || !Spellbook.equipped(player, Spell.WATER_PILLAR)) {
            PILLARS.remove(player);
            return;
        }
        if (TemporalMagic.frozen(player) || pillar.level.getGameTime() % (pillar.profile == PrimordialTide.Profile.VAPOR ? 2 : 4) != 0) return;
        int water = surface(player);
        int rank = Spellbook.rank(player, Spell.WATER_PILLAR);
        if (water == Integer.MIN_VALUE) {
            if (rank < 3) return;
            water = pillar.base - 2;
        }
        int limit = Math.min(water + 10 + rank * 2, pillar.level.getMaxY() - 2);
        if (limit < water + 2) return;
        if (GravityMagic.rising(player) && pillar.height - player.getY() < 1) pillar.height += rank >= 2 ? 2 : 1;
        if (player.isShiftKeyDown()) pillar.height--;
        pillar.height = Math.clamp(pillar.height, water + 2, limit);
        double y = pillar.height;
        var top = new BlockPos(player.getBlockX(), pillar.height - 1, player.getBlockZ());
        var at = new Vec3(player.getX(), y + .006, player.getZ());
        Vec3 before = player.position();
        boolean raising = y > before.y && y - before.y < 3;
        if (raising && !canLift(player, at, before)) {
            pillar.height = Math.max(water + 2, player.getBlockY());
            return;
        }
        // The new support may overlap the player's old feet during a lift.
        if (raising) player.setPos(at.x, at.y, at.z);
        boolean supported;
        try {
            supported = FracturedTerrain.summon(player, top, FracturedTerrain.Kind.WATER, 11, false);
        } finally {
            if (raising) player.setPos(before.x, before.y, before.z);
        }
        if (!supported) {
            if (raising) pillar.height = Math.max(water + 2, player.getBlockY());
            return;
        }
        if (raising) {
            player.teleportTo(at.x, at.y, at.z);
            player.resetFallDistance();
            if (!pillar.credited && player.getY() - pillar.origin.y >= 3) {
                pillar.credited = true;
                Spellbook.practice(player, Spell.WATER_PILLAR);
            }
        }
        for (int x = -1; x <= 1; x++) for (int z = -1; z <= 1; z++)
            if (x != 0 || z != 0) FracturedTerrain.summon(player, top.offset(x, 0, z), FracturedTerrain.Kind.WATER, 11, false);
        for (int layer = top.getY() - 1; layer > water; layer--)
            FracturedTerrain.summon(player, new BlockPos(top.getX(), layer, top.getZ()), FracturedTerrain.Kind.WATER, 11, false);
        if (pillar.profile != PrimordialTide.Profile.ORDINARY) secondaryPillars(player, pillar, top, water);
        Vec3 spray=new Vec3(player.getX(),y,player.getZ());float particleClock=(pillar.level.getGameTime()%20)/20f;
        if(!VeilFxNetwork.nativeParticles(pillar.level,VeilFxNetwork.ParticlePhase.WATER_PILLAR_SPRAY,spray,spray,particleClock,0))
            pillar.level.sendParticles(ParticleTypes.SPLASH, player.getX(), y, player.getZ(), 8, .8, .18, .8, .05);
        if (pillar.level.getGameTime() % 5 == 0){
            Vec3 drops=spray.add(0,.05,0);
            if(!VeilFxNetwork.nativeParticles(pillar.level,VeilFxNetwork.ParticlePhase.WATER_PILLAR_DROPS,drops,drops,particleClock,0))
                pillar.level.sendParticles(ParticleTypes.FALLING_WATER, player.getX(), y + .05, player.getZ(), 7, .78, .07, .78, 0);
        }
    }

    private static void secondaryPillars(ServerPlayer player, Pillar pillar, BlockPos top, int water) {
        var side = player.getDirection().getClockWise();
        boolean liquid = pillar.profile == PrimordialTide.Profile.LIQUID;
        for (int i = 1; i < WaterBalance.PILLARS.get(); i++) {
            int sign = i == 1 ? -1 : 1;
            int offset = liquid ? 3 : 2;
            BlockPos cap = top.relative(side, sign * offset).below(sign > 0 ? 1 : 0);
            int base = Math.max(water + 1, cap.getY() - 8);
            if (!FracturedTerrain.summon(player, cap, FracturedTerrain.Kind.WATER, 11, false)) continue;
            for (int y = cap.getY() - 1; y >= base; y--) {
                if (!FracturedTerrain.summon(player, cap.atY(y), FracturedTerrain.Kind.WATER, 11, false)) break;
            }
            if (liquid) {
                for (var edge : net.minecraft.core.Direction.Plane.HORIZONTAL)
                    FracturedTerrain.summon(player, cap.relative(edge), FracturedTerrain.Kind.WATER, 11, false);
            }
            if (pillar.level.getGameTime() % 8 == 0) {
                Vec3 crest = Vec3.atBottomCenterOf(cap).add(0, 1, 0);
                MagicNetwork.studioEffect(player, MagicNetwork.Effect.WATER_DRAW,
                        Vec3.atBottomCenterOf(cap.atY(base)), crest, liquid ? 1.4f : .8f,MagicNetwork.VisualOrigin.WATER_PILLAR_SECONDARY,-1);
                if (!liquid) MagicNetwork.studioEffect(player, MagicNetwork.Effect.STEAM_CLOUD, crest, crest.add(0, 1, 0), .9f,MagicNetwork.VisualOrigin.WATER_PILLAR_CLOUD,-1);
            }
        }
    }

    private static boolean canLift(ServerPlayer player, Vec3 at, Vec3 before) {
        ServerLevel level = player.level();
        var bounds = player.getBoundingBox().move(at.subtract(before));
        if (!level.getWorldBorder().isWithinBounds(bounds) || !level.noCollision(player, bounds)
                || !level.getEntities(player, bounds, entity -> entity.canBeCollidedWith(player)).isEmpty()) return false;
        var event = net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
                new net.neoforged.neoforge.event.entity.EntityTeleportEvent.TeleportCommand(player, level, at.x, at.y, at.z));
        return !event.isCanceled() && event.getTarget().distanceToSqr(at) < .0001;
    }

    private static void advance(ServerPlayer caster, Wave wave) {
        long age = wave.level.getGameTime() - wave.start;
        if (wave.level != caster.level() || !caster.isAlive() || Fullbring.sealed(caster)
                || CurtainVeils.noMagic(caster) || age > wave.travelTicks) {
            WAVES.remove(caster);
            return;
        }
        Vec3 at = wave.origin.add(wave.aim.scale(age * wave.speed));
        if (!wave.level.hasChunkAt(BlockPos.containing(at))) {
            WAVES.remove(caster);
            return;
        }
        double size = wave.profile == PrimordialTide.Profile.LIQUID ? 2.8
                : wave.profile == PrimordialTide.Profile.VAPOR ? 2 : 1;
        Vec3 mid = at.add(0, 1.45 * size, 0);
        double width = (2 + age * .08) * size * (wave.focused && size == 1 ? .58 : 1) * wave.radiusBonus;
        if (age % 2 == 0) {
            var origin=switch(wave.profile){case ORDINARY->MagicNetwork.VisualOrigin.TIDAL_WAVE_ORDINARY;case LIQUID->MagicNetwork.VisualOrigin.TIDAL_WAVE_LIQUID;case VAPOR->MagicNetwork.VisualOrigin.TIDAL_WAVE_VAPOR;};
            MagicNetwork.studioEffect(caster, MagicNetwork.Effect.TIDAL_WALL, at, at.add(wave.aim).add(0, size - 1, 0), (float) width,origin,Math.clamp(age/(float)Math.max(1,wave.travelTicks),0,1));
            Vec3 crest = at.add(wave.aim.scale(1.3)).add(0, 2.48 * size, 0);
            Vec3 across = wave.aim.cross(new Vec3(0, 1, 0));
            var particlePhase=switch(wave.profile){
                case ORDINARY->VeilFxNetwork.ParticlePhase.TIDAL_WAVE_ORDINARY;
                case LIQUID->VeilFxNetwork.ParticlePhase.TIDAL_WAVE_LIQUID;
                case VAPOR->VeilFxNetwork.ParticlePhase.TIDAL_WAVE_VAPOR;
            };
            if(!VeilFxNetwork.nativeParticles(wave.level,particlePhase,crest,crest.add(across.scale(width*.38)),Math.clamp(age/(float)Math.max(1,wave.travelTicks),0,1),width))
            for (int drop = -2; drop <= 2; drop++) {
                Vec3 edge = crest.add(across.scale(drop * width * .38)).add(0, -.14 * size * Math.abs(drop), 0);
                wave.level.sendParticles(ParticleTypes.FALLING_WATER, edge.x, edge.y, edge.z, 2, .19, .09, .19, 0);
            }
        }
        if (wave.profile == PrimordialTide.Profile.VAPOR && age % 4 == 0)
            MagicNetwork.effect(caster, MagicNetwork.Effect.STEAM_CLOUD, at.add(0, 2.3, 0), at.add(0, 3, 0), 1.65f);
        Vec3 side = wave.aim.cross(new Vec3(0, 1, 0));
        for (LivingEntity target : ElementalMagic.victims(caster, mid, width + 1.6)) {
            Vec3 center = target.getBoundingBox().getCenter();
            Vec3 offset = center.subtract(mid);
            if (Math.abs(offset.dot(side)) > width || Math.abs(offset.dot(wave.aim)) > 1.3 || Math.abs(offset.y) > 1.65 * size
                    || wave.hit.contains(target.getId())) continue;
            Vec3 start = wave.origin.add(side.scale(offset.dot(side))).add(0, Math.max(.2, Math.min(2, offset.y + 1.4)), 0);
            if (AdvancedMagic.traceAttack(caster, start, center).distanceToSqr(center) > .1) continue;
            wave.hit.add(target.getId());
            if (!ElementalMagic.hit(caster, target, Spell.TIDAL_WAVE, wave.focused ? 11 : 9, false, false, mid)) continue;
            if (target instanceof Enemy) Spellbook.practice(caster, Spell.TIDAL_WAVE);
            target.push(wave.aim.x * .9, .26, wave.aim.z * .9);
            target.hurtMarked = true;
        }
    }

    private static void diveSpeed(ServerPlayer player, boolean enabled) {
        var attribute = player.getAttribute(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED);
        if (attribute == null) return;
        if (!enabled) attribute.removeModifier(DIVE_SPEED);
        else if (!attribute.hasModifier(DIVE_SPEED)) attribute.addOrUpdateTransientModifier(
                new net.minecraft.world.entity.ai.attributes.AttributeModifier(DIVE_SPEED, WaterBalance.SWIM_BONUS.get(),
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    static void clear(ServerPlayer player) {
        diveSpeed(player, false);
        PILLARS.remove(player);
        WAVES.remove(player);
        WALKS.remove(player);
        DIVES.remove(player);
    }
}
