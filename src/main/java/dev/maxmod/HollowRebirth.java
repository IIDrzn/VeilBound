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
        long swingAt = Long.MIN_VALUE;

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
        if (old == null || old.level == player.level()) return;
        long before = old.level.getGameTime(), now = player.level().getGameTime();
        long age = before-old.start;
        if (!old.risen || age >= ENTRY_TICKS+old.duration || !player.isAlive() || player.isSpectator()
                || Fullbring.sealed(player) || old.rehearsal && !player.isCreative()) { end(player); return; }
        Form next = new Form(player.level(),now-age,player.position(),old.rehearsal,old.duration);
        next.risen = true;
        next.ceroReady = old.ceroReady == 0 ? 0 : now+Math.max(0,old.ceroReady-before);
        next.swings = old.swings;
        next.swingAt = old.swingAt == Long.MIN_VALUE ? Long.MIN_VALUE : old.swingAt+now-before;
        FORMS.put(player,next);
        sendForm(next,player,null);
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
        if (age % 12 == 0) {
            MagicNetwork.effect(player, MagicNetwork.Effect.REBIRTH_AURA, player.position(), player.position().add(0, 2.2, 0));
        }
    }

    static void melee(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) swing(player);
    }

    static void swing(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form == null || !form.risen || form.level != player.level() || !player.isAlive() || form.ceroRelease != 0) return;
        long now = form.level.getGameTime();
        if (form.swingAt != Long.MIN_VALUE && now - form.swingAt < 5) return;
        form.swingAt = now;
        if (++form.swings % 3 != 0) return;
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
        Vec3 eye = player.getEyePosition();
        Vec3 look = player.getLookAngle();
        Vec3 up = new Vec3(0, 1, 0);
        Vec3 headUp = look.cross(up.cross(look)).normalize();
        Vec3 start = eye.add(headUp.scale(.25)).add(look.scale(1.83));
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
        Vec3 desired=start.add(look.scale(54));
        CombatClashes.submit(player,null,CombatInteractions.Delivery.BEAM,CombatInteractions.Material.HOLLOW,start,desired,3.45f,46,true,()->{
            if(FORMS.get(player)!=form)return;
            Vec3 end = FracturedTerrain.beam(player, start, desired, 33).end();
            hitLine(player, start, end, 3.45, 46, 6, new java.util.HashSet<>());
            MagicNetwork.effect(player, MagicNetwork.Effect.VASTO_CERO, start, end, 3.8f);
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
                victim -> AdvancedMagic.canHit(player, victim) && !struck.contains(victim.getId()))) {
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
    }

    static void end(ServerPlayer player) {
        Form form = FORMS.remove(player);
        if (form == null) return;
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

