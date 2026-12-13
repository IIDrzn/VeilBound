package dev.maxmod;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

public final class HollowRebirth {
    public static final int ENTRY_TICKS = 88;
    private static final int FORM_TICKS = 1200;
    static final int CERO_WINDUP = 80;
    static final int CERO_RECOVERY = 400;
    private static final Map<ServerPlayer, Form> FORMS = new WeakHashMap<>();
    private static final List<Boost> BOOSTS = List.of(new Boost(Attributes.KNOCKBACK_RESISTANCE, .50));

    private HollowRebirth() {}

    private record Boost(Holder<Attribute> attribute, double amount) {}
    private static final class Form {
        final ServerLevel level;
        final long start;
        final Vec3 anchor;
        final boolean rehearsal;
        final int duration;
        boolean risen;
        long ceroReady;
        long ceroRelease;
        int swings;
        long nextDecision;
        int targetId = -1;

        Form(ServerLevel level, long start, Vec3 anchor, boolean rehearsal,int duration) {
            this.level = level;
            this.start = start;
            this.anchor = anchor;
            this.rehearsal = rehearsal;
            this.duration=duration;
        }
    }

    static void onDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.isCreative() || player.isSpectator()
                || !HollowMagic.active(player) || Fullbring.sealed(player) || active(player) || FormRecovery.remaining(player,Spell.HOLLOW_REBIRTH)>0
                || event.getSource().is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD)) return;
        boolean awakened = Spellbook.rebirthAwakened(player);
        if (!awakened && !player.level().dimension().equals(HuecoTravel.LEVEL)) return;
        if (player.getRandom().nextFloat() >= (awakened ? .14f : .08f)) return;
        event.setCanceled(true);
        player.setHealth(1);
        begin(player, false);
    }

    static boolean rehearse(ServerPlayer player) {
        if (!player.isCreative() || active(player)) return false;
        begin(player, true);
        return true;
    }

    static void cancelRehearsal(ServerPlayer player, int slot) {
        Form form = FORMS.get(player);
        if (form != null && form.rehearsal && player.isCreative()
                && Spellbook.bound(player, slot) == Spell.HOLLOW_REHEARSAL) end(player);
    }

    private static void begin(ServerPlayer player, boolean rehearsal) {
        MagicCasting.interruptCast(player);
        QuincyMagic.clear(player);
        StormMagic.clear(player);
        AscendedMagic.end(player);
        VampireMagic.clear(player);
        BloodMagic.end(player);
        HollowMagic.end(player);
        SoulReaperShikai.endBankai(player);
        SaiyanMagic.end(player);
        Fullbring.endMantle(player);
        KiMagic.endFlight(player);
        TargetLock.clear(player);
        player.stopRiding();
        if (player.isFallFlying()) player.stopFallFlying();
        if (!player.onGround()) {
            Vec3 feet = player.position();
            Vec3 floor = AdvancedMagic.trace(player, feet.add(0, .08, 0), feet.add(0, -10, 0));
            Vec3 offset = floor.subtract(feet);
            if (offset.y > -10 && player.level().noCollision(player, player.getBoundingBox().move(offset)))
                player.teleportTo(floor.x, floor.y, floor.z);
        }
        player.stopUsingItem();
        player.closeContainer();
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        player.fallDistance = 0;
        var level = player.level();
        int duration=rehearsal?FORM_TICKS:Spellbook.duration(player,Spell.HOLLOW_REBIRTH,FORM_TICKS);
        Form form = new Form(level, level.getGameTime(), player.position(), rehearsal,duration);
        if(!rehearsal)FormRecovery.write(player,Spell.HOLLOW_REBIRTH,ENTRY_TICKS+duration+Spellbook.cooldown(player,Spell.HOLLOW_REBIRTH));
        FORMS.put(player, form);
        MagicNetwork.effect(player, MagicNetwork.Effect.REBIRTH_RITUAL, form.anchor, form.anchor.add(0, 4, 0));
        level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.4f, .62f);
        sendForm(form, player, null);
        if (!rehearsal && !Spellbook.rebirthAwakened(player)) {
            Spellbook.awakenRebirth(player);
            var advancement = level.getServer().getAdvancements().get(MaxMod.id("i_will_protect_you"));
            if (advancement != null) player.getAdvancements().award(advancement, "awaken");
        }
    }

    static void transfer(ServerPlayer player) {
        Form old = FORMS.get(player);
        if (old != null && old.level != player.level()) end(player);
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        Form form = FORMS.get(player);
        if (form == null) return;
        long age = form.level.getGameTime() - form.start;
        if (player.level() != form.level || !player.isAlive() || player.isSpectator()
                || form.rehearsal && !player.isCreative() || Fullbring.sealed(player)
                || age >= ENTRY_TICKS + form.duration) {
            end(player);
            return;
        }
        if (age < ENTRY_TICKS) {
            if (!ChargeAnchor.hold(player, form)) { end(player); return; }
            player.setDeltaMovement(Vec3.ZERO);
            player.fallDistance = 0;
            if (age == 40 || age == 70) {
                form.level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS,
                        1.4f, age == 40 ? .76f : .96f);
            }
            return;
        }
        if (!form.risen) {
            form.risen = true;
            for (Boost boost : BOOSTS) {
                var attribute = player.getAttribute(boost.attribute);
                if (attribute != null) attribute.addOrUpdateTransientModifier(new AttributeModifier(MaxMod.id("hollow_rebirth"),
                        boost.amount, boost.attribute == Attributes.ARMOR || boost.attribute == Attributes.KNOCKBACK_RESISTANCE
                                ? AttributeModifier.Operation.ADD_VALUE : AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            }
            if (!form.rehearsal) player.setHealth(Math.max(player.getHealth(), player.getMaxHealth() * .65f));
            MagicNetwork.effect(player, MagicNetwork.Effect.REBIRTH_RISE, player.position(), player.position().add(0, 5, 0));
            form.level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_ROAR, SoundSource.PLAYERS, 1.35f, 1.2f);
        }
        tickCero(player, form);
        if (form.ceroRelease == 0) act(player, form);
        if (!form.rehearsal && age % 40 == 0) player.heal(1);
        if (age % 12 == 0) {
            MagicNetwork.effect(player, MagicNetwork.Effect.REBIRTH_AURA, player.position(), player.position().add(0, 2.2, 0));
        }
    }

    public static boolean controls(ServerPlayer player) {
        Form form = FORMS.get(player);
        return form != null && form.level == player.level() && player.isAlive()
                && form.level.getGameTime() < form.start + ENTRY_TICKS + form.duration;
    }

    static void melee(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (!(event.getSource().getEntity() instanceof ServerPlayer player)
                || !event.getSource().is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)
                || event.getInflictedDamage() <= 0 || !(event.getEntity() instanceof Enemy)) return;
        Form form = FORMS.get(player);
        if (form == null || !form.risen || !controls(player) || form.targetId != event.getEntity().getId()) return;
        if (!form.rehearsal) Spellbook.practice(player, Spell.HOLLOW_REBIRTH);
        if (++form.swings % 3 != 0) return;
        pressureWave(player, form);
    }

    private static void pressureWave(ServerPlayer player, Form form) {
        Vec3 start = player.position().add(0, 1.26, 0);
        Vec3 forward = Vec3.directionFromRotation(0, player.getYRot());
        var struck = new java.util.HashSet<Integer>();
        for (int lane = -3; lane <= 3; lane++) {
            Vec3 end = FracturedTerrain.beam(player, start, start.add(forward.yRot(lane * .125f).scale(21)), 8).end();
            hitLine(player, start, end, 1.35, 25, 5, struck);
            MagicNetwork.effect(player, MagicNetwork.Effect.VASTO_SHOCK, start.add(0, -.95, 0), end.add(0, -.95, 0),
                    lane == 0 ? 1.4f : .65f);
            for (int step = 1; step <= 8; step++) {
                Vec3 air = start.lerp(end, step / 8.0).add(0, -.55, 0);
                if (player.mayBuild() && air.subtract(start).horizontalDistanceSqr() > 5) {
                    var ground = net.minecraft.core.BlockPos.containing(air.add(0, -.78, 0));
                    FracturedTerrain.fracture(player, ground, 160 + step * 3);
                }
                form.level.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, air.x, air.y, air.z,
                        6, .63, .31, .63, .075);
            }
        }
        form.level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_ATTACK_IMPACT, SoundSource.PLAYERS, 1.65f, .53f);
        form.level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.05f, .63f);
    }

    private static boolean eligible(ServerPlayer player, LivingEntity target) {
        return target instanceof Enemy && AdvancedMagic.canHit(player, target)
                && player.distanceToSqr(target) <= 22 * 22 && player.hasLineOfSight(target)
                && !CurtainVeils.blocksSight(player.level(), player.position(), target.position());
    }

    private static void act(ServerPlayer player, Form form) {
        long now = form.level.getGameTime();
        if (!CombatControls.valid(player) || CurtainVeils.noMagic(player)) return;
        LivingEntity target = form.level.getEntity(form.targetId) instanceof LivingEntity living && eligible(player, living) ? living : null;
        if (target == null) {
            if (form.targetId != -1) form.swings = 0;
            form.targetId = -1;
            if (now < form.nextDecision) return;
            target = form.level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(22),
                            candidate -> eligible(player, candidate))
                    .stream().min(java.util.Comparator.comparingDouble(player::distanceToSqr)).orElse(null);
            if (target == null) {
                form.nextDecision = now + 10;
                return;
            }
            form.targetId = target.getId();
        }
        Vec3 aim = target.getBoundingBox().getCenter().subtract(player.getEyePosition()).normalize();
        float yaw = (float) Math.toDegrees(Math.atan2(-aim.x, aim.z));
        player.setYRot(yaw);
        player.setYHeadRot(yaw);
        player.setYBodyRot(yaw);
        player.setXRot((float) -Math.toDegrees(Math.atan2(aim.y, aim.horizontalDistance())));
        if (now % 4 == 0)
            PacketDistributor.sendToPlayer(player,new MagicNetwork.Visual(MagicNetwork.Effect.HOLLOW_PRIMAL_AIM,
                    player.getEyePosition(), player.getEyePosition().add(aim), player.getId()));
        double distance = player.distanceTo(target);
        if (now >= form.nextDecision) {
            if (distance <= 2.95 && player.getAttackStrengthScale(.5f) >= .84f) {
                CombatControls.input(player, new MagicNetwork.DefenseInput(MagicNetwork.DefenseAction.RELEASE, 0, 0));
                form.nextDecision = now + 8;
                HollowReiatsu.melee(player, true, form.swings % 3 + 1);
                player.swing(InteractionHand.MAIN_HAND);
                player.attack(target);
                return;
            }
            if (distance >= 8 && distance <= 17 && now >= form.ceroReady) {
                chargeCero(player);
                form.nextDecision = now + CERO_WINDUP + 12;
                return;
            }
            if (distance > 5 && distance < 8.5 && autonomousTechnique(player, Spell.SONIDO, 1)) {
                form.nextDecision = now + 9;
                return;
            }
            if (distance > 8 && autonomousTechnique(player, Spell.BALA, 0)) {
                form.nextDecision = now + 12;
                return;
            }
            if (distance < 3.4 && !CombatControls.guarding(player)) {
                CombatControls.input(player, new MagicNetwork.DefenseInput(MagicNetwork.DefenseAction.GUARD, 0, 0));
                form.nextDecision = now + 5;
                return;
            }
        }
        if (distance > 2.65 && now % 2 == 0) {
            Vec3 step = aim.multiply(1, 0, 1).normalize().scale(.39);
            if (!CombatControls.pathAllowed(player, player.position().add(step))) return;
            Vec3 start = player.position();
            player.move(MoverType.SELF, step);
            if (start.distanceToSqr(player.position()) > .0001)
                player.connection.teleport(new PositionMoveRotation(player.position(), player.getDeltaMovement(), 0, 0), Relative.ROTATION);
        }
    }

    private static boolean autonomousTechnique(ServerPlayer player, Spell spell, int controls) {
        if (!Spellbook.knows(player, spell) || MagicCasting.accessoryCooldownRemaining(player, spell) > 0
                || !MagicCasting.relicAvailable(player) || !HuecoMagic.cast(player, spell, controls)) return false;
        MagicCasting.recover(player, spell);
        return true;
    }

    static void chargeCero(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form == null || !form.risen || form.ceroRelease != 0 || form.level != player.level()
                || !player.isAlive() || form.level.getGameTime() < form.ceroReady) return;
        form.ceroRelease = form.level.getGameTime() + CERO_WINDUP;
        form.level.playSound(null, player.blockPosition(), SoundEvents.BEACON_AMBIENT, SoundSource.PLAYERS, 1.15f, .53f);
    }

    private static void tickCero(ServerPlayer player, Form form) {
        if (form.ceroRelease == 0) return;
        long left = form.ceroRelease - form.level.getGameTime();
        Vec3 look = player.getLookAngle();
        Vec3 eyes = player.getEyePosition();
        Vec3 muzzle = HollowAnatomy.rebirthFocus(eyes, player.getXRot(), player.getYRot(), player.getScale());
        Vec3 start = AdvancedMagic.trace(player, eyes, muzzle);
        if (!CombatControls.valid(player) || CurtainVeils.noMagic(player)) {
            form.ceroRelease = 0;
            form.ceroReady = form.level.getGameTime() + CERO_RECOVERY;
            clearCeroVisual(player, start, look);
            return;
        }
        if (left > 0) {
            if (!ChargeAnchor.hold(player, Spell.CERO)) {
                form.ceroRelease = 0;
                clearCeroVisual(player, start, look);
                return;
            }
            if (left % 2 == 0) {
                float charge = Math.max(.02f, 1 - left / (float) CERO_WINDUP);
                MagicNetwork.effect(player, MagicNetwork.Effect.VASTO_CERO_CHARGE, start, start.add(look), charge);
            }
            return;
        }
        clearCeroVisual(player, start, look);
        form.ceroRelease = 0;
        form.ceroReady = form.level.getGameTime() + CERO_RECOVERY;
        if (start.distanceToSqr(muzzle) > .015) return;
        Vec3 desired=start.add(look.scale(54));
        CombatClashes.submit(player,null,CombatInteractions.Delivery.BEAM,CombatInteractions.Material.HOLLOW,start,desired,3.45f,46,true,()->{
            if(FORMS.get(player)!=form)return;
            Vec3 end = FracturedTerrain.beam(player, start, desired, 33).end();
            hitLine(player, start, end, 3.45, 46, 6, new java.util.HashSet<>());
            MagicNetwork.effect(player, MagicNetwork.Effect.VASTO_CERO, start, end, 3.8f);
            if(end.distanceToSqr(desired)>.04)HollowReiatsu.techniqueDetail(player,HollowProgression.Profile.VASTO,HollowReiatsu.Beat.CERO_CONTACT,end,end.add(look));
            form.level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.65f, .66f);
        });
    }

    private static void clearCeroVisual(ServerPlayer player, Vec3 at, Vec3 look) {
        MagicNetwork.effect(player, MagicNetwork.Effect.VASTO_CERO_CHARGE, at, at.add(look), 0);
    }

    private static void hitLine(ServerPlayer player, Vec3 start, Vec3 end, double width, float damage, float pvp,
                                java.util.Set<Integer> struck) {
        var level = player.level();
        for (var target : level.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                new net.minecraft.world.phys.AABB(start, end).inflate(width),
                victim -> victim instanceof Enemy && AdvancedMagic.canHit(player, victim) && !struck.contains(victim.getId()))) {
            var box = target.getBoundingBox().inflate(width);
            if (!(box.contains(start) || box.clip(start, end).isPresent())
                    || ExpansionMagic.shielded(level, player, start, target)
                    || !player.hasLineOfSight(target)) continue;
            struck.add(target.getId());
            if(target.hurtServer(level, AdvancedMagic.damage(level, HuecoMagic.CERO_DAMAGE, player, start),
                    Math.min(target instanceof ServerPlayer?pvp:Float.MAX_VALUE,Spell.HOLLOW_REBIRTH.damage(player,damage,target)))&&target instanceof net.minecraft.world.entity.monster.Enemy){
                Form form=FORMS.get(player);
                if(form!=null&&!form.rehearsal)Spellbook.practice(player,Spell.HOLLOW_REBIRTH);
            }
        }
    }

    static boolean active(ServerPlayer player) { return FORMS.containsKey(player); }

    static void pruneRehearsal(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form != null && form.rehearsal && !Spellbook.equipped(player, Spell.HOLLOW_REHEARSAL)) end(player);
    }

    public static boolean entering(ServerPlayer player) {
        Form form = FORMS.get(player);
        return form != null && form.level == player.level() && form.level.getGameTime() - form.start < ENTRY_TICKS;
    }

    static void preventDamage(LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && entering(player)) event.setCanceled(true);
        if (event.getSource().getEntity() instanceof ServerPlayer player && controls(player)
                && (!(event.getEntity() instanceof Enemy) || !AdvancedMagic.canHit(player, event.getEntity()))) {
            event.setCanceled(true);
        }
    }

    static void end(ServerPlayer player) {
        Form form = FORMS.remove(player);
        if (form == null) return;
        player.setLastClientInput(Input.EMPTY);
        CombatControls.input(player, new MagicNetwork.DefenseInput(MagicNetwork.DefenseAction.RELEASE, 0, 0));
        if (form.ceroRelease != 0) clearCeroVisual(player, player.getEyePosition(), player.getLookAngle());
        MagicCasting.clearSonidoReserve(player);
        if(!form.rehearsal)MagicCasting.formEnded(player,Spell.HOLLOW_REBIRTH);
        for (Boost boost : BOOSTS) {
            var attribute = player.getAttribute(boost.attribute);
            if (attribute != null) attribute.removeModifier(MaxMod.id("hollow_rebirth"));
        }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new MagicNetwork.Rebirth(player.getId(), 0, 0));
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) end(player);
    }

    static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer watcher && event.getTarget() instanceof ServerPlayer subject) {
            Form form = FORMS.get(subject);
            if (form != null) sendForm(form, subject, watcher);
        }
    }

    private static void sendForm(Form form, ServerPlayer subject, ServerPlayer watcher) {
        var packet = new MagicNetwork.Rebirth(subject.getId(), form.start + ENTRY_TICKS, form.start + ENTRY_TICKS + form.duration);
        if (watcher == null) PacketDistributor.sendToPlayersTrackingEntityAndSelf(subject, packet);
        else PacketDistributor.sendToPlayer(watcher, packet);
    }
}

