package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

final class SoulReaperShikai {
    private static final Map<ServerPlayer, ZangetsuSpirit> SPIRITS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Long> DEADLINES = new WeakHashMap<>();
    private static final java.util.Set<ServerPlayer> RELEASED = java.util.Collections.newSetFromMap(new WeakHashMap<>());
    private static final java.util.Set<ServerPlayer> RETURNING = java.util.Collections.newSetFromMap(new WeakHashMap<>());
    private static final Map<ServerPlayer, Bankai> BANKAI = new WeakHashMap<>();
    private static final net.minecraft.resources.Identifier SPEED = MaxMod.id("bankai_speed");
    private record Bankai(net.minecraft.server.level.ServerLevel level, net.minecraft.world.item.ItemStack blade, long ends) {}

    private SoulReaperShikai() {}

    static boolean learned(ServerPlayer player) {
        return Spellbook.soulReaper(player).getBooleanOr("shikai_unlocked", false);
    }

    static boolean active(ServerPlayer player) {
        return !HeavenlyRestriction.active(player)&&player.isAlive() && RELEASED.contains(player) && learned(player) && !Fullbring.zanpakutoSealed(player)
                && !CurtainVeils.noMagic(player)
                && AsauchiItem.owned(player, player.getMainHandItem());
    }

    static boolean bankaiLearned(ServerPlayer player) {
        return Spellbook.soulReaper(player).getBooleanOr("bankai_unlocked", false);
    }

    static boolean hollowConvergence(ServerPlayer player) {
        return rank(player, Spell.BANKAI) >= 3 && rank(player, Spell.CERO) >= 3 && rank(player, Spell.HIERRO) >= 2;
    }

    static boolean needsInnerHollow(ServerPlayer player) {
        return hollowConvergence(player) && !Spellbook.soulReaper(player).getBooleanOr("inner_hollow_complete", false);
    }

    static boolean needsFinalTrial(ServerPlayer player) {
        var quest = Spellbook.soulReaper(player);
        return quest.getBooleanOr("inner_hollow_complete", false) && !quest.getBooleanOr("final_getsuga_complete", false)
                && rank(player, Spell.BANKAI) >= 5 && rank(player, Spell.GETSUGA_TENSHO) >= 5
                && rank(player, Spell.HOLLOWFICATION) >= 4;
    }

    static boolean bankai(ServerPlayer player) {
        Bankai form = BANKAI.get(player);
        return form != null && active(player) && player.level() == form.level()
                && player.getMainHandItem() == form.blade() && player.level().getGameTime() < form.ends()
                && Spellbook.equipped(player, Spell.BANKAI);
    }

    static boolean trainsBankai(Spell spell) {
        return spell == Spell.GETSUGA_TENSHO || spell == Spell.FULL_POWER_GETSUGA || spell == Spell.FLASH_STEP || spell == Spell.HAINAWA || spell == Spell.DANKU;
    }

    static float abilityPower(ServerPlayer player, Spell spell) {
        if (trainsBankai(spell) && Dangai.active(player)) return Dangai.spiritPower(player);
        return trainsBankai(spell) && bankai(player) ? 1.25f : 1;
    }

    static boolean releaseBankai(ServerPlayer player) {
        if (!bankaiLearned(player) || !active(player)) {
            player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.shikai.required"), true);
            return false;
        }
        var level = player.level();
        BANKAI.put(player, new Bankai(level, player.getMainHandItem(), level.getGameTime() + Spellbook.duration(player, Spell.BANKAI, 900)));
        AccessoryEffects.transformed(player, Spell.BANKAI);
        FormRuntime.tick(player);
        AsauchiItem.applyManifestation(player, player.getMainHandItem());
        Vec3 at = player.position();
        MagicNetwork.effect(player, MagicNetwork.Effect.BANKAI_RELEASE, at, at.add(0, 2, 0));
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1, .68f);
        return true;
    }

    static void transfer(ServerPlayer player) {
        Bankai old=BANKAI.get(player);
        if(old==null||old.level()==player.level())return;
        long remaining=old.ends()-old.level().getGameTime();
        if(remaining<=0||!active(player)||player.getMainHandItem()!=old.blade()||!Spellbook.equipped(player,Spell.BANKAI)){
            endBankai(player);return;
        }
        BANKAI.put(player,new Bankai(player.level(),old.blade(),player.level().getGameTime()+remaining));
        AsauchiItem.applyManifestation(player,old.blade());
    }

    static boolean endBankai(ServerPlayer player) {
        Bankai form = BANKAI.remove(player);
        if (form == null) return false;
        var speed = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(SPEED);
        AsauchiItem.applyManifestation(player, form.blade());
        MagicCasting.clearBankaiStep(player);
        MagicCasting.formEnded(player, Spell.BANKAI);
        return true;
    }

    static void melee(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
        // FormRuntime supplies baseline form defense.
        var source = event.getSource();
        if (!(source.getDirectEntity() instanceof ServerPlayer player)
                || !source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) return;
        boolean dangai = Dangai.active(player);
        if (!dangai && !bankai(player)) return;
        // The shared melee attribute supplies baseline form power.
        Vec3 at = player.getEyePosition().add(0, -.48, 0);
        MagicNetwork.effect(player, MagicNetwork.Effect.GETSUGA_ARC, at, event.getEntity().getBoundingBox().getCenter(),
                dangai ? -4.52f : -.55f);
    }

    static void restrict(ServerPlayer player){
        RELEASED.remove(player);endBankai(player);RETURNING.remove(player);clearSpirit(player);
    }
    static boolean toggle(ServerPlayer player) {
        if (HeavenlyRestriction.active(player)||Dangai.active(player)) return false;
        if (!AsauchiItem.owned(player, player.getMainHandItem()) || !learned(player)) return false;
        if (Fullbring.zanpakutoSealed(player) || CurtainVeils.noMagic(player) || TemporalMagic.locked(player)) return false;
        if (endBankai(player)) return true;
        boolean on = !RELEASED.remove(player);
        if (on) RELEASED.add(player);
        AsauchiItem.applyManifestation(player, player.getMainHandItem());
        var feet = player.position();
        var at = player.getEyePosition().add(player.getLookAngle().scale(.6)).add(0, -.53, 0);
        MagicNetwork.effect(player, MagicNetwork.Effect.ZANPAKUTO_AWAKENING, at, at.add(0, 1, 0), on ? 1 : -1);
        MagicNetwork.effect(player, MagicNetwork.Effect.ZANPAKUTO_MEDITATION, feet, feet.add(0, 1, 0), 1);
        player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE,
                SoundSource.PLAYERS, .75f, on ? 1.15f : .8f);
        player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.shikai." + (on ? "released" : "sealed")), true);
        return true;
    }

    static void ensureSpirit(ServerPlayer player, BlockPos center, boolean innerHollow) {
        if (HeavenlyRestriction.active(player)||player.tickCount % 20 != 0 || !player.isAlive() || player.isSpectator() || Fullbring.sealed(player)) return;
        var level = player.level();
        if (level.getDifficulty() == net.minecraft.world.Difficulty.PEACEFUL) return;
        var spirit = SPIRITS.get(player);
        if (spirit != null && spirit.isAlive() && spirit.level() == level) {
            if (level.getGameTime() >= DEADLINES.getOrDefault(player, Long.MAX_VALUE)) fail(player, spirit);
            return;
        }
        if (spirit != null) clearSpirit(player);
        boolean finalTrial = innerHollow && needsFinalTrial(player);
        if (innerHollow && !finalTrial && !needsInnerHollow(player)) return;
        var type = finalTrial ? MaxMod.COMBINED_ZANPAKUTO_SPIRIT : innerHollow ? MaxMod.INNER_HOLLOW : MaxMod.ZANGETSU;
        spirit = type.get().create(level, EntitySpawnReason.TRIGGERED);
        if (spirit == null) return;
        BlockPos spot = center.offset(0, 0, 8);
        spirit.bind(player);
        spirit.snapTo(spot.getX() + .5, spot.getY(), spot.getZ() + .5, 180, 0);
        if (!level.noCollision(spirit) || !level.addFreshEntity(spirit)) return;
        SPIRITS.put(player, spirit);
    }

    static void speak(ServerPlayer player, ZangetsuSpirit spirit) {
        if (SPIRITS.get(player) != spirit || player.isSpectator() || Fullbring.sealed(player)
                || CurtainVeils.noMagic(player)) return;
        var quest = Spellbook.soulReaper(player);
        if (!quest.getBooleanOr("voice_within_complete", false)) {
            quest.putBoolean("voice_within_complete", true);
            player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.shikai.voice"));
            return;
        }
        if (spirit.action() != 0) return;
        if (spirit.hollowAttacks()) {
            if (!(spirit.combined() ? needsFinalTrial(player) : needsInnerHollow(player))
                    || !AsauchiItem.owned(player, player.getMainHandItem())) {
                player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.shikai.weapon"), true);
                return;
            }
            DEADLINES.put(player, player.level().getGameTime() + (spirit.combined() ? 7200 : 4800));
            spirit.challenge(player, false);
            return;
        }
        if (rank(player, Spell.FLASH_STEP) < 2 || rank(player, Spell.HAINAWA) < 3 || rank(player, Spell.DANKU) < 3) {
            player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.shikai.mastery"), true);
            return;
        }
        if (!AsauchiItem.owned(player, player.getMainHandItem())) {
            player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.shikai.weapon"), true);
            return;
        }
        boolean bankaiTrial = learned(player);
        if (bankaiTrial && (bankaiLearned(player) || rank(player, Spell.GETSUGA_TENSHO) < 4 || rank(player, Spell.FLASH_STEP) < 3
                || rank(player, Spell.HAINAWA) < 3 || rank(player, Spell.DANKU) < 3)) {
            player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.bankai."
                    + (!bankaiLearned(player) ? "mastery" : hollowConvergence(player) ? "complete" : "convergence")), true);
            return;
        }
        DEADLINES.put(player, player.level().getGameTime() + (bankaiTrial ? 4800 : 3600));
        spirit.challenge(player, bankaiTrial);
    }

    static void defeated(LivingDeathEvent event) {
        if (event.isCanceled() || !(event.getEntity() instanceof ZangetsuSpirit spirit) || spirit.action() == 0
                || !(event.getSource().getEntity() instanceof ServerPlayer player)
                || !spirit.ownedBy(player) || SPIRITS.get(player) != spirit) return;
        SPIRITS.remove(player);
        DEADLINES.remove(player);
        var quest = Spellbook.soulReaper(player);
        if (spirit.combined()) {
            quest.putBoolean("final_getsuga_complete", true);
            MatrixRecords.zanpakutoDiscovery(player, "final_getsuga");
            if (!Spellbook.learn(player, Spell.MUGETSU)) Spellbook.sync(player);
            player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.final_trial.unlocked"));
        } else if (spirit.innerHollow()) {
            quest.putBoolean("inner_hollow_complete", true);
            if (!Spellbook.learn(player, Spell.HOLLOWFICATION)) Spellbook.sync(player);
            player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.hollow.unlocked"));
        } else if (spirit.bankaiTrial()) {
            quest.putBoolean("bankai_unlocked", true);
            Spellbook.sync(player);
            player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.bankai.unlocked"));
        } else if (!quest.getBooleanOr("shikai_unlocked", false)) {
            quest.putBoolean("shikai_unlocked", true);
            Spellbook.sync(player);
            player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.shikai.unlocked"));
        }
        RETURNING.add(player);
    }

    static void fail(ServerPlayer player, ZangetsuSpirit spirit) {
        if (SPIRITS.get(player) != spirit) return;
        clearSpirit(player);
        player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.shikai.retry"), true);
        if (player.isAlive() && player.level().dimension() == SoulReaperMeditation.INNER_WORLD)
            SoulReaperMeditation.leave(player);
    }

    static void outside(ServerPlayer player) {
        if (!active(player)) RELEASED.remove(player);
        if (!bankai(player)) endBankai(player);
        if (player.level().dimension() != SoulReaperMeditation.INNER_WORLD || !player.isAlive()) clearSpirit(player);
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        RELEASED.remove(player);
        endBankai(player);
        RETURNING.remove(player);
        clearSpirit(player);
    }

    static boolean finishReturn(ServerPlayer player) {
        if (!RETURNING.remove(player) || !player.isAlive()
                || player.level().dimension() != SoulReaperMeditation.INNER_WORLD) return false;
        if (!SoulReaperMeditation.leave(player)) SoulReaperTraining.tell(player, "return_blocked");
        return true;
    }

    private static void clearSpirit(ServerPlayer player) {
        var spirit = SPIRITS.remove(player);
        DEADLINES.remove(player);
        if (spirit != null && !spirit.isRemoved()) spirit.discard();
    }

    private static int rank(ServerPlayer player, Spell spell) {
        return Spellbook.knows(player, spell) ? spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell)) : 0;
    }

    static boolean fullPowerLearned(ServerPlayer player) {
        return learned(player) && rank(player, Spell.GETSUGA_TENSHO) >= 4;
    }

    static boolean canGetsuga(ServerPlayer player) {
        return active(player) || Dangai.active(player);
    }

    static void chargeFullGetsuga(ServerPlayer player, int elapsed) {
        if (elapsed % 4 != 0) return;
        Vec3 facing = player.getLookAngle();
        Vec3 at = player.getEyePosition().add(0, -.35, 0).add(facing.scale(.65));
        player.level().sendParticles(ParticleTypes.ELECTRIC_SPARK, at.x, at.y, at.z, 6 + Math.min(10, elapsed / 4), .30, .45, .30, .035);
    }

    static boolean getsuga(ServerPlayer player) { return getsuga(player, Spell.GETSUGA_TENSHO); }

    static boolean getsuga(ServerPlayer player, Spell spell) {
        if (!canGetsuga(player)) {
            player.sendSystemMessage(Component.translatable("message.maxmod.soul_reaper.shikai.required"), true);
            return false;
        }
        var level = player.level();
        var facing = player.getLookAngle();
        double hand = player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1 : -1;
        var lateral = facing.cross(new Vec3(0, 1, 0)).normalize().scale(hand);
        Vec3 at = player.getEyePosition().add(0, -.45, 0).add(lateral.scale(.36)).add(facing.scale(.46));
        boolean full = spell == Spell.FULL_POWER_GETSUGA;
        double travel = full ? (bankai(player) ? 46 : 40) : (bankai(player) ? 26 : 22);
        Vec3 end = AdvancedMagic.traceAttack(player, at, at.add(facing.scale(AccessoryRolls.range(player, travel))));
        if (at.distanceToSqr(end) < .04) return false;
        boolean dangai=Dangai.active(player);
        boolean bankai = bankai(player);
        float size = full ? (dangai ? 4.25f : bankai ? 3.55f : 3.0f) : (dangai ? 1.75f : bankai ? 1.45f : 1.0f);
        double radius = AccessoryRolls.radius(player, 2.65 * size);
        float power = full ? 32 : 16;
        CombatClashes.submit(player,spell,CombatInteractions.Delivery.RAY,CombatInteractions.Material.SPIRIT,
                at,end,radius,power,false,()->releaseGetsuga(player,spell,at,end,dangai,bankai,size,radius,power));
        return true;
    }
    private static void releaseGetsuga(ServerPlayer player,Spell spell,Vec3 at,Vec3 desired,boolean dangai,boolean bankai,float size,double radius,float power){
        if(!active(player)&&!Dangai.active(player))return;
        var level=player.level();Vec3 end=AdvancedMagic.traceAttack(player,at,desired);
        boolean landed=false;
        var damage = AdvancedMagic.damage(level, HuecoMagic.CERO_DAMAGE, player, at);
        for (var target : level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class, new AABB(at, end).inflate(radius),
                entity -> AdvancedMagic.canHit(player, entity) && !ExpansionMagic.shielded(level, player, at, entity))) {
            Vec3 center = target.getBoundingBox().getCenter();
            if (AdvancedMagic.traceAttack(player,at,center).distanceToSqr(center) > .15) continue;
            var bounds = target.getBoundingBox().inflate(radius);
            if (!bounds.contains(at) && bounds.clip(at, end).isEmpty()) continue;
            if (target.hurtServer(level, damage, spell.damage(player, power, target)) && target instanceof Enemy)
                landed = true;
        }
        if (landed) Spellbook.practice(player, spell);
        // Full casts use a separate effect from the compact Bankai melee slash.
        float visualSize = (float)(radius / 2.65);
        // Independent form bands: size changes cannot turn Bankai into Dangai.
        int form = dangai ? 3 : (bankai || HollowMagic.active(player)) ? 2 : 1;
        float profile = (spell == Spell.FULL_POWER_GETSUGA ? 1000 : 0) + form * 100 + visualSize;
        MagicNetwork.effect(player, MagicNetwork.Effect.GETSUGA_WAVE, at, end, profile);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, end.x, end.y, end.z, spell == Spell.FULL_POWER_GETSUGA ? 42 : 8, spell == Spell.FULL_POWER_GETSUGA ? .55 : .24, spell == Spell.FULL_POWER_GETSUGA ? .80 : .32, spell == Spell.FULL_POWER_GETSUGA ? .55 : .24, spell == Spell.FULL_POWER_GETSUGA ? .045 : .022);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, spell == Spell.FULL_POWER_GETSUGA ? 1.7f : .9f, spell == Spell.FULL_POWER_GETSUGA ? .42f : .72f);
        player.swing(net.minecraft.world.InteractionHand.MAIN_HAND, true);
    }
}
