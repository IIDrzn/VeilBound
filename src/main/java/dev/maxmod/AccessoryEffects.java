package dev.maxmod;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.WeakHashMap;
import java.util.UUID;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.core.component.DataComponents;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.minecraft.tags.DamageTypeTags;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

@EventBusSubscriber(modid = MaxMod.ID)
final class AccessoryEffects {
    private AccessoryEffects() {}
    private static final class State {
        boolean aerialUsed, moonUsed, lastSneak, divineReady;
        int ironGroundTicks;
        long moonWindow, moonUntil, wardUntil, wardHitAt = -1, monarchUntil, windupUntil;
        Spell windupSpell;
        net.minecraft.server.level.ServerLevel dimension;
        int temporalCount;
        long hornUntil, targetUntil;
        UUID target;
        net.minecraft.server.level.ServerLevel targetLevel;
    }
    private static final WeakHashMap<ServerPlayer, State> STATES = new WeakHashMap<>();
    private static final WeakHashMap<LivingEntity, Long> CINDER_TARGETS = new WeakHashMap<>();
    private static final ThreadLocal<Boolean> PROTECTED_EFFECT = ThreadLocal.withInitial(() -> false);
    private static State state(ServerPlayer player) {
        State old = STATES.get(player);
        if (old != null && old.dimension == player.level()) return old;
        if (old != null) Accessories.syncWindup(player, null, 0);
        State fresh = new State();
        fresh.dimension = player.level();
        STATES.put(player, fresh);
        return fresh;
    }
    private static boolean equipped(ServerPlayer player, int kind) {
        return !player.isSpectator() && player.isAlive() && Accessories.wearing(player, kind);
    }
    private static long now(ServerPlayer player) { return player.level().getServer().overworld().getGameTime(); }
    private static boolean acquireCooldown(ServerPlayer player, String key, int ticks) {
        var persisted = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        String id = "VeilAccessory_" + key;
        if (!cooldownReady(player, key)) return false;
        persisted.putLong(id, now(player) + ticks);
        player.getPersistentData().put("PlayerPersisted", persisted);
        return true;
    }
    private static boolean cooldownReady(ServerPlayer player, String key) {
        return player.getPersistentData().getCompoundOrEmpty("PlayerPersisted").getLongOr("VeilAccessory_" + key, 0) <= now(player);
    }
    private static boolean supernatural(net.minecraft.world.damagesource.DamageSource source) {
        return source.typeHolder().unwrapKey().filter(key -> key.identifier().getNamespace().equals(MaxMod.ID)).isPresent();
    }
    private static boolean restrained(ServerPlayer player) {
        return Fullbring.sealed(player) || CurtainVeils.noMagic(player) || TemporalMagic.frozen(player)
                || TemporalMagic.locked(player) || ClosedDomains.locked(player);
    }
    private static void sparks(ServerPlayer player, int color, int count) {
        player.level().sendParticles(new net.minecraft.core.particles.DustParticleOptions(color, .8f),
                player.getX(), player.getY() + .95, player.getZ(), count, .36, .48, .36, .04);
    }
    static void restrict(ServerPlayer player){if(STATES.remove(player)!=null)Accessories.syncWindup(player,null,0);}
    @SubscribeEvent
    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if(HeavenlyRestriction.active(player)){restrict(player);return;}
        State s = STATES.get(player);
        if (s == null && (equipped(player, Accessories.IRON_ARMLET) || equipped(player, Accessories.MOONWALK_SASH))) s = state(player);
        if (s == null) return;
        if (!player.isAlive() || player.isSpectator()) {
            STATES.remove(player);
            Accessories.syncWindup(player, null, 0);
            return;
        }
        if (s.dimension != player.level()) s = state(player);
        long now = now(player);
        if (player.onGround()) {
            s.aerialUsed = false;
            s.moonUsed = false;
            s.moonWindow = s.moonUntil = 0;
        }
        if (equipped(player, Accessories.IRON_ARMLET) && player.onGround())
            s.ironGroundTicks = Math.min(AccessoryBalance.unique(AccessoryBalance.Unique.IRON_GROUND), s.ironGroundTicks + 1);
        else s.ironGroundTicks = 0;
        boolean sneaking = player.isShiftKeyDown();
        if (!equipped(player, Accessories.MOONWALK_SASH) || player.onGround() || player.isPassenger()
                || player.isFallFlying() || player.isInWater() || restrained(player)) {
            s.moonWindow = s.moonUntil = 0;
        } else {
            if (!s.moonUsed && s.moonWindow > now && sneaking && !s.lastSneak) {
                s.moonUsed = true;
                s.moonWindow = 0;
                s.moonUntil = now + AccessoryBalance.unique(AccessoryBalance.Unique.MOON_DURATION);
                player.resetFallDistance();
                sparks(player, 0xe0e8f0, 16);
            }
            if (s.moonUntil > now && player.getDeltaMovement().y < 0) {
                Vec3 velocity = player.getDeltaMovement();
                player.setDeltaMovement(velocity.x, 0, velocity.z);
                player.hurtMarked = true;
            }
        }
        s.lastSneak = sneaking;
        if (!equipped(player, Accessories.ONI_BEADS)) s.wardUntil = 0;
        if (!equipped(player, Accessories.MONARCH_CREST)) s.monarchUntil = 0;
        if (!equipped(player, Accessories.DIVINE_EARRINGS)) s.divineReady = false;
        if (s.windupSpell != null && now >= s.windupUntil) endWindup(player, s.windupSpell);
        if (!equipped(player, Accessories.TEMPORAL_CHARM)) s.temporalCount = 0;
        if (!equipped(player, Accessories.SOVEREIGN_HORN)) s.hornUntil = 0;
        if (s.targetUntil <= now(player) || !equipped(player, Accessories.PUPPET_RING)) {
            s.target = null;
            s.targetLevel = null;
        }
    }
    static void aerialDash(ServerPlayer player, boolean wasAirborne) {
        State s = state(player);
        s.ironGroundTicks = 0;
        if (wasAirborne && equipped(player, Accessories.MOONWALK_SASH) && !s.moonUsed && !player.isFallFlying()
                && !player.isPassenger() && !restrained(player)) {
            s.moonWindow = now(player) + AccessoryBalance.unique(AccessoryBalance.Unique.MOON_WINDOW);
            s.lastSneak = player.isShiftKeyDown();
        }
        if (!wasAirborne || !equipped(player, Accessories.GALE_BRACER) || player.isFallFlying()) return;
        if (s.aerialUsed) return;
        s.aerialUsed = true;
        Vec3 velocity = player.getDeltaMovement();
        player.setDeltaMovement(velocity.x, Math.max(velocity.y, .30), velocity.z);
        player.hurtMarked = true;
        player.resetFallDistance();
        sparks(player, 0x81dace, 18);
    }
    static float techniquePower(ServerPlayer player, Spell spell, net.minecraft.world.entity.Entity target) {
        if (spell.category != Spell.Category.COMBAT && spell.category != Spell.Category.UTILITY) return 1;
        float power = 1;
        if (equipped(player, Accessories.DRAGON_EARRING) && target instanceof LivingEntity living
                && living.getHealth() < living.getMaxHealth() * AccessoryBalance.unique(AccessoryBalance.Unique.FINISHER_THRESHOLD) / 100f) power *= 1f + AccessoryBalance.unique(AccessoryBalance.Unique.FINISHER_DAMAGE) / 100f;
        State s = STATES.get(player);
        if (s != null && s.hornUntil > now(player) && equipped(player, Accessories.SOVEREIGN_HORN)) power *= 1f + AccessoryBalance.unique(AccessoryBalance.Unique.HORN_DAMAGE) / 100f;
        return power;
    }
    static int immediateCooldown(ServerPlayer player, Spell spell, int ticks) {
        if (ticks <= 1 || Spellbook.noCooldowns(player) || !equipped(player, Accessories.TEMPORAL_CHARM)
                || !Spellbook.accessoryCooldownEligible(spell) || spell.movementDash() || spell.school() == Spell.School.TIME
                || (spell.category != Spell.Category.COMBAT && spell.category != Spell.Category.UTILITY)) return ticks;
        State s = state(player);
        if (++s.temporalCount < AccessoryBalance.unique(AccessoryBalance.Unique.TEMPORAL_COUNT)) return ticks;
        s.temporalCount = 0;
        sparks(player, 0xe7c781, 16);
        return Math.max(1, ticks - AccessoryBalance.unique(AccessoryBalance.Unique.TEMPORAL_REFUND));
    }
    static int bindingDuration(ServerPlayer player, LivingEntity target, int ticks) {
        if (!equipped(player, Accessories.SHRINE_TAG) || !(target instanceof Mob) || !(target instanceof Enemy)
                || target instanceof TrainingDummy || target instanceof ShadowClone || target instanceof StormGuardian
                || target instanceof QuincyAscendant || target instanceof ParallaxKeeper
                || target instanceof HollowMob hollow && hollow.kind().boss()
                || target.getType() == net.minecraft.world.entity.EntityTypes.WITHER
                || target.getType() == net.minecraft.world.entity.EntityTypes.ENDER_DRAGON) return ticks;
        sparks(player, 0xc84a60, 10);
        return Math.round(ticks * (1f + AccessoryBalance.unique(AccessoryBalance.Unique.SEAL_DURATION) / 100f));
    }
    @SubscribeEvent
    static void focus(LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player) || !equipped(player, Accessories.PUPPET_RING)
                || !(event.getEntity() instanceof Mob target) || !(target instanceof Enemy)
                || target instanceof ShadowClone || target instanceof TrainingDummy || !target.isAlive()
                || !AdvancedMagic.canHit(player, target)) return;
        State s = state(player);
        s.target = target.getUUID();
        s.targetLevel = player.level();
        s.targetUntil = now(player) + 100;
    }
    static LivingEntity cloneTarget(ServerPlayer player, ShadowClone clone) {
        State s = STATES.get(player);
        if (s == null || s.target == null || s.targetLevel != player.level() || s.targetUntil <= now(player)
                || !equipped(player, Accessories.PUPPET_RING)) return null;
        return player.level().getEntity(s.target) instanceof Mob mob && mob.isAlive()
                && clone.distanceToSqr(mob) <= 256 && AdvancedMagic.canHit(player, mob) ? mob : null;
    }
    @SubscribeEvent
    static void awakening(LivingDeathEvent event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player) || !equipped(player, Accessories.SOVEREIGN_HORN)
                || !(event.getEntity() instanceof Enemy) || event.getEntity() instanceof ShadowClone
                || event.getEntity() instanceof TrainingDummy) return;
        state(player).hornUntil = now(player) + AccessoryBalance.unique(AccessoryBalance.Unique.HORN_DURATION);
        sparks(player, 0xa62242, 22);
    }
    @SubscribeEvent
    static void divine(LivingDamageEvent.Pre event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !equipped(player, Accessories.HALO)
                || event.getSource().getEntity() == player || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                || event.getNewDamage() <= player.getMaxHealth() * AccessoryBalance.unique(AccessoryBalance.Unique.HALO_THRESHOLD) / 100f) return;
        if (!acquireCooldown(player, "Halo", AccessoryBalance.unique(AccessoryBalance.Unique.HALO_COOLDOWN))) return;
        event.setNewDamage(event.getNewDamage() * (1f - AccessoryBalance.unique(AccessoryBalance.Unique.HALO_MITIGATION) / 100f));
        player.level().sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.8, player.getZ(), 25, .42, .14, .42, .035);
    }
    static void healing(ServerPlayer caster, LivingEntity target) {
        if (!equipped(caster, Accessories.LOTUS_ANKLET)) return;
        if (!acquireCooldown(caster, "Lotus", AccessoryBalance.unique(AccessoryBalance.Unique.LOTUS_COOLDOWN))) return;
        target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, AccessoryBalance.unique(AccessoryBalance.Unique.LOTUS_DURATION), 0));
        caster.level().sendParticles(new net.minecraft.core.particles.DustParticleOptions(0xb6edcf, .9f),
                target.getX(), target.getY() + .7, target.getZ(), 24, .45, .35, .45, .03);
    }

    static void bloodKill(ServerPlayer player, Spell spell, Entity target) {
        if (!equipped(player, Accessories.BLOOD_CHOKER) || target.isAlive() || !(target instanceof Enemy)
                || target instanceof ShadowClone || target instanceof TrainingDummy
                || !(BloodTechniques.usesBloodRanks(spell) || spell == Spell.CENTIPEDE) || !cooldownReady(player, "BloodChoker")) return;
        if (BloodVitality.restoreAccessory(player, AccessoryBalance.unique(AccessoryBalance.Unique.BLOOD_RESTORE))) {
            acquireCooldown(player, "BloodChoker", AccessoryBalance.unique(AccessoryBalance.Unique.BLOOD_COOLDOWN));
            sparks(player, 0xbb2747, 16);
        }
    }

    // Called after the original ordinary ignition, with the pre-hit burning state.
    // This avoids the normal burn refresh swallowing the accessory's two-second bonus.
    static void kindling(ServerPlayer player, LivingEntity target, boolean wasBurning) {
        if (!wasBurning || !equipped(player, Accessories.CINDER_EMBLEM) || !target.isAlive()
                || target == player || !target.isOnFire() || target.fireImmune()
                || target.hasEffect(MobEffects.FIRE_RESISTANCE) || CINDER_TARGETS.getOrDefault(target, 0L) > now(player)) return;
        int extra = AccessoryBalance.unique(AccessoryBalance.Unique.CINDER_BURN);
        if (extra <= 0) return;
        int current = target.getRemainingFireTicks();
        if (current >= 1200) return;
        target.setRemainingFireTicks(Math.min(1200, current + extra));
        CINDER_TARGETS.put(target, now(player) + AccessoryBalance.unique(AccessoryBalance.Unique.CINDER_COOLDOWN));
        player.level().sendParticles(ParticleTypes.SMALL_FLAME, target.getX(), target.getY() + .75, target.getZ(), 10, .28, .38, .28, .02);
    }

    @SubscribeEvent
    static void wardAndIron(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() <= 0 || player.isSpectator()
                || event.getSource().getEntity() == player || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        var source = event.getSource();
        if (supernatural(source) && equipped(player, Accessories.ONI_BEADS)) {
            State s = state(player);
            long now = now(player);
            if (s.wardUntil <= now && event.getAmount() > player.getMaxHealth() * AccessoryBalance.unique(AccessoryBalance.Unique.ONI_THRESHOLD) / 100f
                    && acquireCooldown(player, "Oni", AccessoryBalance.unique(AccessoryBalance.Unique.ONI_COOLDOWN))) {
                s.wardUntil = now + AccessoryBalance.unique(AccessoryBalance.Unique.ONI_DURATION);
                sparks(player, 0xc69b57, 20);
            }
            if (s.wardUntil > now) s.wardHitAt = now;
        } else if (equipped(player, Accessories.IRON_ARMLET) && player.onGround() && !supernatural(source)) {
            State s = STATES.get(player);
            if (s != null && s.ironGroundTicks >= AccessoryBalance.unique(AccessoryBalance.Unique.IRON_GROUND)
                    && (source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK)
                    || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO) || source.is(DamageTypeTags.IS_PROJECTILE)))
                event.setAmount(event.getAmount() * (1f - AccessoryBalance.unique(AccessoryBalance.Unique.IRON_RESISTANCE) / 100f));
        }
    }

    @SubscribeEvent
    static void wardKnockback(LivingKnockBackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !equipped(player, Accessories.ONI_BEADS)) return;
        State s = STATES.get(player);
        if (s != null && s.wardUntil > now(player) && s.wardHitAt == now(player)) {
            event.setStrength(0);
            s.wardHitAt = -1;
        }
    }

    @SubscribeEvent
    static void shadowRecall(LivingDeathEvent event) {
        Entity attacker = event.getSource().getEntity();
        if (!(event.getEntity() instanceof ShadowClone clone) || !(attacker instanceof Enemy)
                || attacker instanceof ShadowClone || attacker instanceof TrainingDummy || clone.afterimage()) return;
        ServerPlayer owner = clone.accessoryOwner();
        if (owner == null || owner.level() != clone.level() || !equipped(owner, Accessories.SHADOW_KNOT)) return;
        Spell spell = clone.summoningSpell();
        int refund = Math.round(spell.cooldown * AccessoryBalance.unique(AccessoryBalance.Unique.SHADOW_REFUND) / 100f);
        if (refund <= 0 || MagicCasting.accessoryCooldownRemaining(owner, spell) <= 0
                || !acquireCooldown(owner, "ShadowKnot", AccessoryBalance.unique(AccessoryBalance.Unique.SHADOW_COOLDOWN))) return;
        MagicCasting.refundAccessoryCooldown(owner, spell, refund);
        sparks(owner, 0x8366bf, 14);
    }

    static void transformed(ServerPlayer player, Spell spell) {
        if (spell == Spell.MUGETSU || spell == Spell.HOLLOW_REBIRTH || spell == Spell.HOLLOW_REHEARSAL
                || ClosedDomains.isDomain(spell) || restrained(player)) return;
        if (equipped(player, Accessories.DIVINE_EARRINGS)) {
            state(player).divineReady = true;
            sparks(player, 0xffd47e, 14);
        }
        if (equipped(player, Accessories.MONARCH_CREST)) {
            state(player).monarchUntil = now(player) + AccessoryBalance.unique(AccessoryBalance.Unique.MONARCH_DURATION);
            sparks(player, 0xb28ae8, 22);
        }
    }

    static int windup(ServerPlayer player, Spell spell, int base) {
        int ticks = AccessoryRolls.castTime(player, FlowingScales.windup(player,spell,base));
        State s = STATES.get(player);
        if (s != null && s.windupSpell == spell) endWindup(player, spell);
        if (s == null || ticks <= 1 || !equipped(player, Accessories.DIVINE_EARRINGS)
                || !s.divineReady || !Spellbook.accessoryCooldownEligible(spell) || spell.movementDash()
                || spell.school() == Spell.School.TIME || (spell.category != Spell.Category.COMBAT && spell.category != Spell.Category.UTILITY)) return ticks;
        int percent = AccessoryBalance.unique(AccessoryBalance.Unique.DIVINE_WINDUP);
        if (percent <= 0) return ticks;
        s.divineReady = false;
        int shortened = Math.max(1, Math.round(ticks * (1f - percent / 100f)));
        s.windupSpell = spell;
        s.windupUntil = now(player) + (spell == Spell.HEILIG_BOGEN ? Math.max(65, shortened) : shortened) + 2;
        Accessories.syncWindup(player, spell, shortened);
        sparks(player, 0xead181, 12);
        return shortened;
    }
    static void endWindup(ServerPlayer player, Spell spell) {
        State s = STATES.get(player);
        if (s != null && s.windupSpell != null && s.windupSpell == spell) {
            s.windupSpell = null;
            Accessories.syncWindup(player, null, 0);
        }
    }

    // Explicit wrapper for Veilbound's own status effects. The immunity event must not
    // cancel supernatural restraints which happen to use ordinary vanilla effect types.
    static boolean protectedEffect(LivingEntity target, MobEffectInstance effect) {
        boolean previous = PROTECTED_EFFECT.get();
        PROTECTED_EFFECT.set(true);
        try {
            boolean applied = target.addEffect(effect);
            if (applied) Ransotengai.noteProtectedSlowness(target, effect);
            return applied;
        }
        finally { PROTECTED_EFFECT.set(previous); }
    }
    static boolean protectedEffect(LivingEntity target, MobEffectInstance effect, Entity source) {
        boolean previous = PROTECTED_EFFECT.get();
        PROTECTED_EFFECT.set(true);
        try {
            boolean applied = target.addEffect(effect, source);
            if (applied) Ransotengai.noteProtectedSlowness(target, effect);
            return applied;
        }
        finally { PROTECTED_EFFECT.set(previous); }
    }
    @SubscribeEvent
    static void sovereignPresence(MobEffectEvent.Applicable event) {
        if (PROTECTED_EFFECT.get() || !(event.getEntity() instanceof ServerPlayer player)
                || !equipped(player, Accessories.MONARCH_CREST) || restrained(player)) return;
        State s = STATES.get(player);
        if (s == null || s.monarchUntil <= now(player)) return;
        var type = event.getEffectInstance().getEffect();
        if (type.equals(MobEffects.SLOWNESS) || type.equals(MobEffects.WEAKNESS))
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }
    @SubscribeEvent
    static void spiritReserve(LivingEntityUseItemEvent.Finish event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !equipped(player, Accessories.SPIRIT_GOURD)
                || !event.getItem().has(DataComponents.FOOD) || player.getHealth() >= player.getMaxHealth() * .5f
                || player.hasEffect(MobEffects.ABSORPTION) || player.getAbsorptionAmount() > 0
                || !acquireCooldown(player, "SpiritGourd", AccessoryBalance.unique(AccessoryBalance.Unique.GOURD_COOLDOWN))) return;
        player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, AccessoryBalance.unique(AccessoryBalance.Unique.GOURD_DURATION), 0));
        sparks(player, 0x7edacc, 16);
    }

    @SubscribeEvent
    static void resist(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isSpectator()) return;
        var source = event.getSource();
        if (source.getEntity() == player || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        if (source.typeHolder().unwrapKey().filter(key -> key.identifier().getNamespace().equals(MaxMod.ID)).isEmpty()) return;
        int resistance = AccessoryRolls.total(player, AccessoryRolls.Stat.SPIRITUAL_RESISTANCE);
        if(player.hasEffect(MaxMod.SPIRITUAL_RESISTANCE_EFFECT)) resistance+=15+10*player.getEffect(MaxMod.SPIRITUAL_RESISTANCE_EFFECT).getAmplifier();
        float protection=EquipmentEnchantments.spiritualProtection(player)/100f;
        float mitigation=1-(1-Math.min(.70f,resistance/100f))*(1-protection);
        if(mitigation>0)event.setAmount(event.getAmount()*(1-Math.min(.80f,mitigation)));
    }
}
