package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

final class Fullbring {
    private static final String OWNER = "MaxModBadgeTrialOwner";
    private static final net.minecraft.resources.Identifier MANTLE = MaxMod.id("fullbring_mantle");
    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();
    private static final int SEALED = 1;

    private Fullbring() {}

    private record Trial(ServerLevel level, Mob enemy, Vec3 origin, int stage, long started) {}

    private static final class State {
        final ServerLevel level;
        Trial trial;
        long stepUntil;
        long mantleUntil, mantleStarted;
        long nextSwing;
        int blastBlades=6;
        long lastBlast=-10000;

        State(ServerLevel level) { this.level = level; }
    }

    static boolean sealed(ServerPlayer player) {
        return !player.isCreative() && Spellbook.fullbringStage(player) == SEALED;
    }

    static boolean zanpakutoSealed(ServerPlayer player) {
        int stage = Spellbook.fullbringStage(player);
        return !player.isCreative() && stage >= SEALED && stage < 5;
    }

    static void sealAfterMugetsu(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator() || Spellbook.fullbringStage(player) != 0) return;
        Spellbook.fullbringStage(player, SEALED);
        MagicCasting.seal(player);
        tell(player, "seal", false);
    }

    static boolean canCast(ServerPlayer player, Spell spell) {
        if (sealed(player) || zanpakutoSealed(player) && switch (spell) {
            case BANKAI, GETSUGA_TENSHO, FULL_POWER_GETSUGA, HOLLOWFICATION, MUGETSU -> true;
            default -> false;
        }) {
            tell(player, "cast_sealed", true);
            return false;
        }
        return player.isCreative() || spell.fullbringRequirement() == 0 || Spellbook.fullbringStage(player) >= spell.fullbringRequirement()
                || spell==Spell.FULLBRING_MANTLE&&Spellbook.fullbringStage(player)==4&&Spellbook.knows(player,spell);
    }

    private static State state(ServerPlayer player) {
        State state = STATES.get(player);
        if (state == null || state.level != player.level()) {
            clearLife(player);
            state = new State(player.level());
            STATES.put(player, state);
        }
        return state;
    }

    static boolean useBadge(ServerPlayer player) {
        if(HeavenlyRestriction.active(player))return false;
        int stage = Spellbook.fullbringStage(player);
        if (stage == 0 || stage == 5 || player.isSpectator()) {
            tell(player, stage == 5 ? "complete" : "dormant", true);
            return false;
        }
        State state = state(player);
        if (state.trial != null && state.trial.enemy.isAlive()) {
            tell(player, "trial_active", true);
            return true;
        }
        if (UtilityMagic.combatTagged(player) || state.level.getDifficulty() == Difficulty.PEACEFUL
                || player.isPassenger() || player.isFallFlying() || !player.onGround()) {
            tell(player, "trial_ground", true);
            return false;
        }
        if (stage == 4 && !active(player) && !FullbringManifest.clad(player)) {
            tell(player, "mantle_required", true);
            return false;
        }
        if(stage==3&&!player.isCreative()&&!mastered(player,Spell.BRINGER_LIGHT,Spell.BADGE_GUARD,Spell.CRESCENT_FANG)){
            player.sendSystemMessage(Component.literal("Reach mastery 3 in Bringer Light, Badge Guard and Energy Blast before the Clad-Type trial."),true);return false;
        }
        if(stage==4&&!player.isCreative()&&!Spellbook.knows(player,Spell.FULLBRING_MANTLE)&&!mastered(player,Spell.FULLBRING_CLAD,Spell.BRINGER_KICK)){
            player.sendSystemMessage(Component.literal("Reach mastery 3 in Clad-Type and Bringer Kick before the completion trial."),true);return false;
        }
        Mob enemy = EntityTypes.HUSK.create(state.level, EntitySpawnReason.TRIGGERED);
        if (enemy == null || !placeTrialMob(player, enemy)) {
            tell(player, "trial_space", true);
            return false;
        }
        enemy.setCustomName(Component.translatable("entity.maxmod.badge_trial." + stage));
        enemy.setCustomNameVisible(true);
        enemy.setPersistenceRequired();
        enemy.getPersistentData().store(OWNER, UUIDUtil.CODEC, player.getUUID());
        double health = switch (stage) {
            case 1 -> 24;
            case 3 -> 36;
            default -> 48;
        };
        var attribute = enemy.getAttribute(Attributes.MAX_HEALTH);
        if (attribute != null) attribute.setBaseValue(health);
        enemy.setHealth(enemy.getMaxHealth());
        if (stage >= 3) {
            enemy.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.IRON_SWORD));
            enemy.setDropChance(EquipmentSlot.MAINHAND, 0);
        }
        if (stage == 4) {
            enemy.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            enemy.setDropChance(EquipmentSlot.CHEST, 0);
        }
        state.trial = new Trial(state.level, enemy, player.position(), stage, state.level.getGameTime());
        if (!state.level.addFreshEntity(enemy)) {
            state.trial = null;
            return false;
        }
        enemy.setTarget(player);
        tell(player, "trial." + stage, false);
        sound(player, enemy.position(), SoundEvents.AMETHYST_BLOCK_RESONATE, .9f);
        return true;
    }

    private static boolean placeTrialMob(ServerPlayer player, Mob mob) {
        ServerLevel level = player.level();
        for (int pass = 0; pass < 8; pass++) {
            double angle = player.getYRot() + pass * 45;
            Vec3 point = player.position().add(Vec3.directionFromRotation(0, (float) angle).scale(4));
            BlockPos feet = BlockPos.containing(point);
            if (!level.isInWorldBounds(feet.above(2)) || !level.hasChunkAt(feet) || !level.mayInteract(player, feet)
                    || !level.getWorldBorder().isWithinBounds(feet) || !level.getFluidState(feet).isEmpty()
                    || !level.getBlockState(feet.below()).isFaceSturdy(level, feet.below(), Direction.UP)) continue;
            mob.snapTo(feet.getX() + .5, feet.getY(), feet.getZ() + .5, 0, 0);
            if (level.noCollision(mob) && player.hasLineOfSight(mob)) return true;
        }
        return false;
    }

    private static boolean mastered(ServerPlayer p,Spell... skills){for(Spell s:skills)if(s.disciplineMasteryRank(Spellbook.masteryCredits(p,s))<3)return false;return true;}

    static void transfer(ServerPlayer player) {
        State old = STATES.get(player);
        if (old == null || old.level == player.level()) return;
        stopTrial(old);
        FullbringProjectiles.clear(player);
        long oldNow = old.level.getGameTime(), now = player.level().getGameTime();
        long remaining = old.mantleUntil - oldNow;
        if (remaining <= 0 || !player.isAlive() || player.isSpectator() || sealed(player)) {
            endMantle(player);
            STATES.remove(player);
            return;
        }
        State next = new State(player.level());
        next.mantleUntil = now + remaining;
        next.mantleStarted = old.mantleStarted + now - oldNow;
        next.nextSwing = old.nextSwing == 0 ? 0 : old.nextSwing + now - oldNow;
        next.blastBlades = old.blastBlades;
        next.lastBlast = old.lastBlast + now - oldNow;
        STATES.put(player, next);
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new MagicNetwork.Cast(player.getId(), Spell.FULLBRING_MANTLE.ordinal(), MagicNetwork.CastPhase.START, -(int)remaining));
        armor(player);
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        FullbringManifest.tick(player);
        State state = STATES.get(player);
        if (state == null) return;
        if (state.level != player.level() || !player.isAlive() || player.isSpectator()) {
            clearLife(player);
            return;
        }
        long now = state.level.getGameTime();
        if (state.mantleUntil != 0) {
            if (now >= state.mantleUntil || sealed(player)) endMantle(player);
            else if (now % 8 == 0) armor(player);
        }
        Trial trial = state.trial;
        if (trial == null) return;
        if (trial.enemy.isRemoved() || !trial.enemy.isAlive() || trial.origin.distanceToSqr(player.position()) > 18 * 18
                || trial.origin.distanceToSqr(trial.enemy.position()) > 18 * 18 || now - trial.started >= 2400
                || trial.level.getDifficulty() == Difficulty.PEACEFUL) {
            stopTrial(state);
            tell(player, "retry", true);
            return;
        }
    }

    static void protectTrial(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof Mob mob && mob.getPersistentData().contains(OWNER)) {
            Trial trial = find(mob);
            var attacker = event.getSource().getEntity();
            if (trial == null || !(attacker instanceof ServerPlayer player)
                    || mob.getPersistentData().read(OWNER, UUIDUtil.CODEC).filter(player.getUUID()::equals).isEmpty()
                    || player.position().distanceToSqr(trial.origin) > 18 * 18) event.setCanceled(true);
        }
    }

    static void trialDeath(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof Mob mob)
                || !(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        State state = STATES.get(player);
        if (state == null || state.trial == null || state.trial.enemy != mob
                || Spellbook.fullbringStage(player) != state.trial.stage) return;
        if (state.trial.stage == 4 && !active(player) && !FullbringManifest.clad(player)) {
            state.trial = null;
            tell(player, "mantle_required", true);
        } else advance(player, state);
    }

    private static void advance(ServerPlayer player, State state) {
        int stage = state.trial.stage == 1 ? 3 : state.trial.stage + 1;
        stopTrial(state);
        Spellbook.fullbringStage(player, stage);
        if (stage == 5) MatrixRecords.zanpakutoDiscovery(player, "restoration");
        tell(player, "reward." + (stage == 3 ? 2 : stage), false);
        sound(player, player.position(), SoundEvents.BEACON_ACTIVATE, 1.28f);
    }

    static void lockTarget(LivingChangeTargetEvent event) {
        LivingEntity target = event.getNewAboutToBeSetTarget();
        if (!(event.getEntity() instanceof Mob mob) || !mob.getPersistentData().contains(OWNER) || target == null) return;
        if (mob.getPersistentData().read(OWNER, UUIDUtil.CODEC).filter(target.getUUID()::equals).isEmpty()) event.setCanceled(true);
    }

    static void noDrops(LivingDropsEvent event) {
        if (event.getEntity().getPersistentData().contains(OWNER)) event.setCanceled(true);
    }

    static void noExperience(LivingExperienceDropEvent event) {
        if (event.getEntity().getPersistentData().contains(OWNER)) event.setDroppedExperience(0);
    }

    static void discardOrphan(EntityTickEvent.Post event) {
        if (event.getEntity() instanceof Mob mob && mob.level() instanceof ServerLevel && mob.tickCount % 20 == 0
                && mob.isAlive() && mob.getPersistentData().contains(OWNER) && find(mob) == null) mob.discard();
    }

    private static Trial find(Mob mob) {
        if (!(mob.level() instanceof ServerLevel level)) return null;
        var owner = mob.getPersistentData().read(OWNER, UUIDUtil.CODEC).map(level.getServer().getPlayerList()::getPlayer).orElse(null);
        State state = owner == null ? null : STATES.get(owner);
        return state != null && state.trial != null && state.trial.enemy == mob ? state.trial : null;
    }

    private static void stopTrial(State state) {
        Trial trial = state.trial;
        state.trial = null;
        if (trial != null && trial.enemy.isAlive()) trial.enemy.discard();
    }

    static boolean beginStep(ServerPlayer player) {
        if (!step(player, false)) return false;
        state(player).stepUntil = player.level().getGameTime() + 25;
        tell(player, "second_step", true);
        return true;
    }

    static boolean extraStep(ServerPlayer player) { return step(player, false); }

    static boolean recastStep(ServerPlayer player) {
        State state = STATES.get(player);
        if (state == null || state.level != player.level() || state.stepUntil <= state.level.getGameTime()) return false;
        if (step(player, true)) state.stepUntil = 0;
        return true;
    }

    private static boolean step(ServerPlayer player, boolean rebound) {
        boolean airborne = !player.onGround();
        if (UtilityMagic.combatTagged(player)&&!CombatControls.castingDodge(player) || player.isPassenger() || player.isFallFlying()) return false;
        Vec3 start = player.position();
        Vec3 aim = CombatControls.castingDodge(player)?CombatControls.direction(player):Vec3.directionFromRotation(0, player.getYRot());
        if (rebound) {
            Vec3 eyes = player.getEyePosition();
            var block = AdvancedMagic.traceBlock(player, eyes, eyes.add(aim.scale(2.6)));
            if (block.getType() == HitResult.Type.BLOCK && block.getDirection().getAxis().isHorizontal()) {
                Vec3 normal = Vec3.atLowerCornerOf(block.getDirection().getUnitVec3i());
                aim = aim.subtract(normal.scale(2 * aim.dot(normal))).add(0, .26, 0).normalize();
            }
        }
        Vec3 shift = AdvancedMagic.stepOffset(player, aim, (rebound ? 5.5 : 5) + Spellbook.rank(player, Spell.BRINGER_LIGHT) * .5);
        if (shift.lengthSqr() < .25) return false;
        Vec3 end = start.add(shift);
        if(CombatControls.castingDodge(player)&&!CombatControls.pathAllowed(player,end))return false;
        var event = NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(player, player.level(), end.x, end.y, end.z));
        if (event.isCanceled() || event.getTarget().distanceToSqr(end) > .0001) return false;
        if (rebound) {
            float yaw = (float) Math.toDegrees(Math.atan2(-aim.x, aim.z));
            float pitch = (float) -Math.toDegrees(Math.atan2(aim.y, aim.horizontalDistance()));
            player.connection.teleport(end.x, end.y, end.z, yaw, pitch);
        } else player.teleportTo(end.x, end.y, end.z);
        AccessoryEffects.aerialDash(player, airborne);
        if (shift.lengthSqr() >= 16) Spellbook.practice(player, Spell.BRINGER_LIGHT);
        MagicNetwork.effect(player, MagicNetwork.Effect.FULLBRING_STEP, start, end, (active(player)?2:1)*(airborne?-1:1));
        sound(player, end, SoundEvents.BREEZE_JUMP, rebound ? 1.28f : 1.55f);
        return true;
    }

    static boolean active(ServerPlayer player) {
        State state = STATES.get(player);
        return state != null && state.level == player.level() && state.mantleUntil > state.level.getGameTime();
    }

    static void beginMantle(ServerPlayer player) {
        FullbringManifest.endClad(player);
        State state = state(player);
        state.mantleStarted=state.level.getGameTime();
        state.mantleUntil = state.level.getGameTime() + Spellbook.duration(player, Spell.FULLBRING_MANTLE, Spell.FULLBRING_DURATION);
        AccessoryEffects.transformed(player, Spell.FULLBRING_MANTLE);
        FormRuntime.tick(player);
        armor(player);
        Vec3 feet = player.position();
        Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
        float size = player.getScale();
        double handSide = player.getMainArm() == HumanoidArm.RIGHT ? .35 : -.35;
        Vec3 hand = feet.add(forward.scale(.73 * size))
                .add(forward.cross(new Vec3(0, 1, 0)).scale(handSide * size))
                .add(0, player.getBbHeight() * .72, 0);
        MagicNetwork.effect(player, MagicNetwork.Effect.FULLBRING_SUMMON, feet, hand, size);
        sound(player, player.position(), SoundEvents.BEACON_POWER_SELECT, 1.18f);
    }

    static boolean endMantle(ServerPlayer player) {
        State state = STATES.get(player);
        if (state == null || state.mantleUntil == 0) return false;
        state.mantleUntil = 0;
        FullbringManifest.clear(player);
        player.getAttribute(Attributes.MOVEMENT_SPEED).removeModifier(MANTLE);
        player.getAttribute(Attributes.ATTACK_DAMAGE).removeModifier(MANTLE);
        player.getAttribute(Attributes.ARMOR).removeModifier(MANTLE);
        MagicCasting.formEnded(player, Spell.FULLBRING_MANTLE);
        MagicCasting.playPose(player, Spell.FULLBRING_MANTLE, MagicNetwork.CastPhase.CANCEL);
        return true;
    }

    private static void armor(ServerPlayer player) {
        var state=STATES.get(player);
        if(state==null)return;
        MagicNetwork.effect(player, MagicNetwork.Effect.FULLBRING_ARMOR, player.position(), player.position().add(0, 2.3, 0),Math.min(Spell.FULLBRING_SUMMON_TICKS + 1, Math.max(1, state.level.getGameTime() - state.mantleStarted + 1)));
    }

    static void swing(ServerPlayer player) {
        if (!active(player) || !player.getMainHandItem().is(ItemTags.SWORDS)) return;
        State state = STATES.get(player);
        long now = state.level.getGameTime();
        if (now < state.nextSwing) return;
        state.nextSwing = now + 4;
        Vec3 start = player.getEyePosition().add(0, -.65, 0);
        MagicNetwork.effect(player, MagicNetwork.Effect.CRESCENT_FANG, start,
                AdvancedMagic.traceAttack(player, start, start.add(player.getLookAngle().scale(3))), .45f);
    }

    static boolean canManifestBadge(ServerPlayer player){
        return !HeavenlyRestriction.active(player)&&!sealed(player)&&(Spellbook.fullbringStage(player)>=3||player.isCreative());
    }
    static boolean energyBlast(ServerPlayer player,int heldTicks){
        if(!canManifestBadge(player))return false;
        State s=state(player);long now=s.level.getGameTime();
        // Base cooldown is 200 ticks. Recovery exceeds two ordinary cast intervals so successive shots genuinely degrade.
        if(now-s.lastBlast>=480)s.blastBlades=6;
        int blades=active(player)?6:Math.min(s.blastBlades,2+(int)Math.floor(Math.clamp(heldTicks,0,30)*4d/30));
        if(!FullbringProjectiles.launch(player,Spell.CRESCENT_FANG,blades,1))return false;
        if(!active(player)){s.lastBlast=now;s.blastBlades=Math.max(2,s.blastBlades-2);}
        return true;
    }
    static boolean badgeGuardReady(ServerPlayer player){
        return Spellbook.equipped(player,Spell.BADGE_GUARD)&&canCast(player,Spell.BADGE_GUARD)&&canManifestBadge(player)
                &&!CurtainVeils.noMagic(player)&&!TemporalMagic.locked(player)
                &&MagicCasting.accessoryCooldownRemaining(player,Spell.BADGE_GUARD)==0;
    }
    static Vec3 badgeOrigin(ServerPlayer player){
        Vec3 forward=player.getLookAngle();Vec3 side=Vec3.directionFromRotation(0,player.getYRot()+90);
        double sign=player.getMainArm()==HumanoidArm.RIGHT?1:-1;
        return player.getEyePosition().add(0,-.48*player.getScale(),0).add(side.scale(sign*.28*player.getScale())).add(forward.scale(.55*player.getScale()));
    }

    static boolean beginCross(ServerPlayer player) {
        if (!FullbringManifest.form(player)) {
            player.sendSystemMessage(Component.literal("Clad-Type or Complete Fullbring required."),true);
            return false;
        }
        return true;
    }

    static boolean hasSword(ServerPlayer player) {
        if (player.getMainHandItem().is(ItemTags.SWORDS)) return true;
        tell(player, "sword", true);
        return false;
    }

    static void chargeCross(ServerPlayer player, Spell spell, int elapsed, long windup) {
        if (elapsed % 2 != 0) return;
        Vec3 start = badgeOrigin(player);
        float progress = Math.clamp((elapsed + 1) / (float) Math.max(1, windup), .05f, 1);
        MagicNetwork.effect(player, MagicNetwork.Effect.FULLBRING_CROSS_CHARGE, start,
                start.add(player.getLookAngle()), spell == Spell.ENERGY_BARRAGE ? -progress : progress);
    }
    static boolean cross(ServerPlayer player){
        return FullbringManifest.form(player)&&FullbringProjectiles.launch(player,Spell.CROSS_FANG,4,1);
    }
    static boolean barrage(ServerPlayer player){
        if(!active(player)||!FullbringProjectiles.launch(player,Spell.ENERGY_BARRAGE,6,3))return false;
        endMantle(player);return true;
    }

    private static boolean slash(ServerPlayer player, Spell spell, double reach) {
        Vec3 start = player.getEyePosition().add(0, -.62, 0);
        Vec3 forward = player.getLookAngle();
        Vec3 end = AdvancedMagic.traceAttack(player, start, start.add(forward.scale(reach)));
        double length = start.distanceTo(end);
        if (length < .4) return false;
        boolean cross=spell==Spell.CROSS_FANG, mantle=active(player);
        CombatClashes.submit(player,spell,CombatInteractions.Delivery.RAY,CombatInteractions.Material.SPIRIT,
                start,end,cross?1.25:1,cross?34:12,false,()->releaseSlash(player,spell,start,end,forward,mantle));
        return true;
    }
    private static void releaseSlash(ServerPlayer player,Spell spell,Vec3 start,Vec3 desired,Vec3 forward,boolean mantle){
        if(!player.getMainHandItem().is(ItemTags.SWORDS)){if(spell==Spell.CROSS_FANG)MagicCasting.playPose(player,spell,MagicNetwork.CastPhase.CANCEL);return;}
        if(spell==Spell.CROSS_FANG)MagicCasting.playPose(player,spell,MagicNetwork.CastPhase.RELEASE);
        Vec3 end=AdvancedMagic.traceAttack(player,start,desired);
        double length=start.distanceTo(end);boolean cross=spell==Spell.CROSS_FANG;
        State state=state(player);
        Vec3 side = forward.cross(new Vec3(0, 1, 0)).normalize();
        if (side.lengthSqr() < .01) side = new Vec3(1, 0, 0);
        Vec3 up = side.cross(forward).normalize();
        for (LivingEntity target : state.level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(cross ? 3 : 1.5),
                candidate -> AdvancedMagic.canHit(player, candidate))) {
            Vec3 center = target.getBoundingBox().getCenter();
            Vec3 delta = center.subtract(start);
            double distance = delta.dot(forward);
            double x = delta.dot(side), y = delta.dot(up);
            boolean inside = cross ? Math.abs(x) < 3 && Math.abs(y) < 3 && Math.min(Math.abs(x + y), Math.abs(x - y)) < 1.25
                    : Math.abs(x) < Math.min(1.55, .63 + distance * .11) && Math.abs(y) < 1;
            if (!inside || distance < 0 || distance > length || !player.hasLineOfSight(target)
                    || AdvancedMagic.trace(player, start, center).distanceToSqr(center) > .04
                    || ExpansionMagic.shielded(state.level, player, start, target)) continue;
            float power = cross ? 34 : 12;
            if (target.hurtServer(state.level, AdvancedMagic.damage(state.level, HuecoMagic.CERO_DAMAGE, player, start),
                    spell.damage(player, power, target)) && target instanceof net.minecraft.world.entity.monster.Enemy) {
                Spellbook.practice(player, spell);
                if (mantle) Spellbook.practice(player, Spell.FULLBRING_MANTLE);
            }
        }
        MagicNetwork.effect(player, cross ? MagicNetwork.Effect.CROSS_FANG : MagicNetwork.Effect.CRESCENT_FANG, start, end, 1);
        sound(player, player.position(), cross ? SoundEvents.WARDEN_SONIC_BOOM : SoundEvents.PLAYER_ATTACK_SWEEP, cross ? .83f : 1.22f);
    }

    static void suppress(ServerPlayer player) {
        FullbringManifest.clear(player);
        State state = STATES.get(player);
        if (state == null) return;
        endMantle(player);
        FullbringProjectiles.clear(player);
        state.stepUntil = 0;
    }

    static void clearLife(ServerPlayer player) {
        FullbringManifest.clear(player);
        FullbringProjectiles.clear(player);
        State state = STATES.get(player);
        if (state == null) return;
        stopTrial(state);
        endMantle(player);
        STATES.remove(player);
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clearLife(player);
    }

    private static void tell(ServerPlayer player, String key, boolean actionBar) {
        player.sendSystemMessage(Component.translatable("message.maxmod.fullbring." + key), actionBar);
    }

    private static void sound(ServerPlayer player, Vec3 point, net.minecraft.sounds.SoundEvent sound, float pitch) {
        player.level().playSound(null, BlockPos.containing(point), sound, SoundSource.PLAYERS, .9f, pitch);
    }
}
