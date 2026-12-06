package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.ConduitBlockEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

final class PrimordialTide {
    enum Profile { ORDINARY, LIQUID, VAPOR }

    private static final Spell SPELL = Spell.PRIMORDIAL_TIDE;

    private static final net.minecraft.resources.Identifier SPEED = MaxMod.id("primordial_tide_vapor");
    private static final Map<ServerPlayer, Form> FORMS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Discovery> DISCOVERIES = new WeakHashMap<>();
    private record Discovery(ServerLevel level, BlockPos conduit, long start) {}
    private static final class Form {
        boolean vapor, sneaking;
        long switchAt, retaliateAt;
    }

    private PrimordialTide() {}

    static int duration(ServerPlayer player) {
        return AccessoryRolls.extend(player, AccessoryRolls.Stat.TRANSFORMATION_DURATION, Math.round(WaterBalance.TIDE_DURATION.get() * (1 + .15f * (WaterProgression.rank(player, SPELL) - 1))));
    }

    static void begin(ServerPlayer player) {
        Form form = new Form();
        form.sneaking = player.getLastClientInput().shift();
        FORMS.put(player, form);
        transition(player, Profile.LIQUID);
    }

    static void end(ServerPlayer player) {
        if (FORMS.remove(player) != null) {
            transition(player, Profile.ORDINARY);
        }
        var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null) speed.removeModifier(SPEED);
    }

    static Profile profile(ServerPlayer player) {
        Form form = FORMS.get(player);
        return form == null || !DisciplineAwakening.active(player, SPELL) ? Profile.ORDINARY
                : form.vapor ? Profile.VAPOR : Profile.LIQUID;
    }

    static void tick(ServerPlayer player) {
        discover(player);
        Form form = FORMS.get(player);
        if (form == null || profile(player) == Profile.ORDINARY || TemporalMagic.frozen(player)) return;
        long now = player.level().getGameTime();
        boolean sneak = player.getLastClientInput().shift();
        if (sneak && !form.sneaking && now >= form.switchAt) {
            form.vapor = !form.vapor;
            form.switchAt = now + WaterBalance.SWITCH_COOLDOWN.get();
            transition(player, form.vapor ? Profile.VAPOR : Profile.LIQUID);
            var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null) {
                if (form.vapor) speed.addOrUpdateTransientModifier(new AttributeModifier(
                        SPEED, .25, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
                else speed.removeModifier(SPEED);
            }
            player.sendSystemMessage(Component.literal(form.vapor ? "Primordial Tide · Vapor" : "Primordial Tide · Liquid"), true);
        }
        form.sneaking = sneak;
        if (now % 5 == 0) {
            Vec3 center = player.getBoundingBox().getCenter();
            MagicNetwork.effect(player, MagicNetwork.Effect.TIDE_BODY, center, center.add(0, 1, 0), form.vapor ? 0 : player.getScale());
            if (form.vapor) player.level().sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD,
                    center.x, center.y, center.z, 20, .51, .65, .51, .027);
            else {
                double tick = now % 24000;
                for (int current = 0; current < 2; current++) for (int drop = 0; drop < 5; drop++) {
                    Vec3 at = center.add(TideCurrents.offset(tick * .024 + drop / 5d, tick, current, player.getScale()));
                    player.level().sendParticles(net.minecraft.core.particles.ParticleTypes.FALLING_WATER,
                            at.x, at.y, at.z, 1, .09, .08, .09, 0);
                }
            }
        }
    }

    private static void transition(ServerPlayer player, Profile profile) {
        var level = player.level();
        Vec3 center = player.getBoundingBox().getCenter();
        level.sendParticles(profile == Profile.VAPOR ? net.minecraft.core.particles.ParticleTypes.CLOUD
                        : net.minecraft.core.particles.ParticleTypes.SPLASH,
                center.x, center.y, center.z, 28, .58, .67, .58, .09);
        MagicNetwork.effect(player, MagicNetwork.Effect.TIDE_BODY, center, center.add(0, 1, 0),
                profile == Profile.LIQUID ? player.getScale() : 0);
    }

    private static void discover(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator() || !player.isUnderWater() || Fullbring.sealed(player)
                || CurtainVeils.noMagic(player) || TemporalMagic.frozen(player) || Spellbook.knows(player, SPELL)) {
            DISCOVERIES.remove(player);
            return;
        }
        long now = player.level().getGameTime();
        Discovery discovery = DISCOVERIES.get(player);
        if (discovery == null && now % 20 != 0) return;
        if (WaterProgression.mastered(player, 4) < 5 || WaterProgression.rank(player, Spell.STEAM_BEAM) < 3
                || WaterProgression.rank(player, Spell.STEAM_SPLIT) < 3) return;
        var inventory = player.getInventory();
        int slot = 0;
        while (slot < inventory.getContainerSize() && !inventory.getItem(slot).is(Items.HEART_OF_THE_SEA)) slot++;
        if (slot == inventory.getContainerSize()) {
            DISCOVERIES.remove(player);
            return;
        }
        BlockPos center = player.blockPosition();
        if (discovery == null) {
            for (BlockPos candidate : BlockPos.betweenClosed(center.offset(-8, -8, -8), center.offset(8, 8, 8))) {
                if (activeConduit(player, center, candidate)) {
                    DISCOVERIES.put(player, new Discovery(player.level(), candidate.immutable(), now));
                    player.sendSystemMessage(Component.literal("The Conduit is gathering water around you."), true);
                    break;
                }
            }
            return;
        }
        if (discovery.level() != player.level() || !activeConduit(player, center, discovery.conduit())) {
            DISCOVERIES.remove(player);
            return;
        }
        if (now % 4 == 0) MagicNetwork.effect(player, MagicNetwork.Effect.WATER_DRAW,
                Vec3.atCenterOf(discovery.conduit()), player.getEyePosition(), 1.8f);
        if (now - discovery.start() >= 40) {
            inventory.getItem(slot).shrink(1);
            inventory.setChanged();
            DISCOVERIES.remove(player);
            Spellbook.discoverPrimordialTide(player);
            player.sendSystemMessage(Component.literal("Primordial Tide awakened."), false);
        }
    }

    private static boolean activeConduit(ServerPlayer player, BlockPos center, BlockPos candidate) {
        return candidate.distSqr(center) <= 64 && player.level().hasChunkAt(candidate)
                && player.level().getBlockEntity(candidate) instanceof ConduitBlockEntity conduit && conduit.isActive();
    }

    static void defend(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)
                || event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        Profile profile = profile(player);
        if (profile == Profile.LIQUID) event.setAmount(event.getAmount() * .8f);
        else if (profile == Profile.VAPOR && event.getSource().getDirectEntity() instanceof LivingEntity attacker
                && AdvancedMagic.canHit(player, attacker) && player.distanceToSqr(attacker) < 16) {
            Form form = FORMS.get(player);
            long now = player.level().getGameTime();
            if (now < form.retaliateAt) return;
            form.retaliateAt = now + 40;
            Vec3 at = player.getBoundingBox().getCenter();

            Vec3 away = attacker.position().subtract(player.position()).normalize();
            attacker.push(away.x * .38, .16, away.z * .38);
            attacker.hurtMarked = true;
            MagicNetwork.effect(player, MagicNetwork.Effect.STEAM_PRESSURE, at, at.add(0, 1, 0), 2.4f);
        }
    }
}
