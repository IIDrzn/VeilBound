package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

final class AscendedMagic {
    private static final Map<ServerPlayer, Form> FORMS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Long> FATIGUE = new WeakHashMap<>();
    private static final net.minecraft.resources.Identifier BOOST = MaxMod.id("ascended_form");
    private static final net.minecraft.resources.Identifier TIRED = MaxMod.id("ultra_instinct_fatigue");
    private static final String SAVED_FATIGUE = "MaxModUltraInstinctFatigue";
    static final int LEGENDARY_ENTRY = 75;
    static final int INSTINCT_ENTRY = 0;
    private static final Holder<Attribute>[] STATS = attributes();
    private static final int[] WINDOWS = {300, 260, 220, 177, 136};

    private AscendedMagic() {}

    private static final class Form {
        ServerLevel level;
        final Spell spell;
        final long rise;
        long end;
        long lastCombat;
        long nextStep;
        int fighting;
        int stage;
        boolean risen;

        Form(ServerPlayer player, Spell spell) {
            this.level = player.level();
            this.spell = spell;
            this.rise = level.getGameTime() + (legendary() ? LEGENDARY_ENTRY : INSTINCT_ENTRY);
        }

        boolean legendary() { return spell == Spell.LEGENDARY_SUPER_SAIYAN; }
    }

    @SuppressWarnings("unchecked")
    private static Holder<Attribute>[] attributes() {
        return new Holder[]{Attributes.MOVEMENT_SPEED, Attributes.ATTACK_DAMAGE, Attributes.ATTACK_SPEED,
                Attributes.SCALE, Attributes.BLOCK_BREAK_SPEED, Attributes.JUMP_STRENGTH};
    }

    static boolean begin(ServerPlayer player, Spell spell) {
        if (player.isPassenger() || player.isFallFlying() || VampireMagic.bat(player)
                || spell == Spell.ULTRA_INSTINCT && fatigued(player)) return false;
        end(player);
        BloodMagic.end(player);
        HollowMagic.end(player);
        SaiyanMagic.end(player);
        QuincyMagic.endForm(player);
        Fullbring.endMantle(player);
        KiMagic.endFlight(player);
        Form form = new Form(player, spell);
        FORMS.put(player, form);
        Vec3 center = player.position();
        if (form.legendary()) MagicNetwork.effect(player, MagicNetwork.Effect.LEGENDARY_RISE,
                center, center.add(0, 6, 0));
        form.level.playSound(null, player.blockPosition(), SoundEvents.BEACON_POWER_SELECT, SoundSource.PLAYERS,
                1.4f, form.legendary() ? .51f : 1.5f);
        if(form.legendary())MagicCasting.playPose(player, spell, MagicNetwork.CastPhase.CHARGE);
        return true;
    }

    static boolean entering(ServerPlayer player) {
        Form form = FORMS.get(player);
        return form != null && form.level == player.level() && !form.risen;
    }

    static boolean active(ServerPlayer player, Spell spell) {
        Form form = FORMS.get(player);
        return form != null && form.level == player.level() && form.spell == spell;
    }

    static boolean risen(ServerPlayer player, Spell spell) {
        Form form = FORMS.get(player);
        return form != null && form.level == player.level() && form.spell == spell && form.risen;
    }

    static boolean end(ServerPlayer player) {
        Form form = FORMS.remove(player);
        if (form == null) return false;
        for (var attribute : STATS) remove(player, attribute, BOOST);
        if (!form.legendary() && form.risen) applyFatigue(player);
        MagicCasting.recover(player, form.spell);
        if(!form.legendary()) MagicNetwork.effect(player, MagicNetwork.Effect.INSTINCT_AURA,player.position(),player.position().add(0,1,0),0);
        MagicCasting.playPose(player, form.spell, MagicNetwork.CastPhase.CANCEL);
        return true;
    }

    static void prune(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form != null && !Spellbook.equipped(player, form.spell)) end(player);
    }

    static void transfer(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form == null || form.level == player.level()) return;
        // A windup is world-bound; only completed transformations persist.
        if (!form.risen || !player.isAlive() || player.isSpectator()) { end(player); return; }
        long oldNow = form.level.getGameTime(), newNow = player.level().getGameTime();
        if (oldNow >= form.end) { end(player); return; }
        long delta = newNow - oldNow;
        form.end += delta;
        form.lastCombat += delta;
        if (form.nextStep != 0) form.nextStep += delta;
        form.level = player.level();
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new MagicNetwork.Cast(player.getId(), form.spell.ordinal(), MagicNetwork.CastPhase.START, -1));
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        tickFatigue(player);
        Form form = FORMS.get(player);
        if (form == null) return;
        if (form.level != player.level() || !player.isAlive() || player.isSpectator() || Fullbring.sealed(player)
                || player.isFallFlying() || player.isPassenger()) {
            end(player);
            return;
        }
        long now = form.level.getGameTime();
        if (!form.risen) {
            if (now < form.rise) {
                if (!ChargeAnchor.hold(player, form)) end(player);
                return;
            }
            form.risen = true;
            AccessoryEffects.transformed(player, form.spell);
            form.end = now + Spellbook.duration(player, form.spell, form.legendary() ? 1050 : 760);
            form.lastCombat = now;
            boosts(player, form);
            MagicCasting.playPose(player, form.spell, MagicNetwork.CastPhase.START);
            Vec3 center = player.position().add(0, .2, 0);
            MagicNetwork.effect(player, MagicNetwork.Effect.ASCENDED_BREAK, center, center.add(0, 2, 0), form.legendary() ? 1 : -1);
            form.level.playSound(null, player.blockPosition(), form.legendary() ? SoundEvents.RAVAGER_ROAR : SoundEvents.BEACON_ACTIVATE,
                    SoundSource.PLAYERS, 1.8f, form.legendary() ? .65f : 1.55f);
        }
        if (now >= form.end) {
            end(player);
            return;
        }
        if (form.legendary()) {
            int window = form.spell.durationAt(WINDOWS[form.stage], Spellbook.rank(player, form.spell));
            if (now - form.lastCombat > window) {
                player.sendSystemMessage(Component.translatable("message.maxmod.ascended.legendary_idle"), true);
                end(player);
                return;
            }
            if (form.fighting > 0 && now - form.lastCombat < 140) {
                int next = Math.min(4, ++form.fighting / 120);
                if (next != form.stage) {
                    form.stage = next;
                    boosts(player, form);
                    Vec3 center = player.position().add(0, .1, 0);
                    MagicNetwork.effect(player, MagicNetwork.Effect.ASCENDED_BREAK, center, center.add(0, 3, 0), 1 + next * .23f);
                }
            }
        }
        if (now % 5 == 0) {
            Vec3 from = player.position();
            MagicNetwork.effect(player, form.legendary() ? MagicNetwork.Effect.LEGENDARY_AURA : MagicNetwork.Effect.INSTINCT_AURA,
                    from, from.add(0, 2.4, 0), form.stage + 1);
        }
    }

    static void combat(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() <= 0) return;
        if (event.getSource().getEntity() instanceof ServerPlayer attacker) {
            engage(attacker, event.getEntity());
        }
        if (event.getEntity() instanceof ServerPlayer player && event.getSource().getEntity() instanceof LivingEntity source)
            engage(player, source);
    }

    private static void engage(ServerPlayer player, LivingEntity other) {
        Form form = FORMS.get(player);
        if (form == null || !form.legendary() || !form.risen || form.level != player.level()
                || !(other instanceof Enemy || other instanceof ServerPlayer) || !AdvancedMagic.canHit(player, other)) return;
        form.lastCombat = form.level.getGameTime();
        if (form.fighting == 0) {
            form.fighting = 1;
        }
    }

    static void incoming(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() <= 0
                || !(event.getSource().getEntity() instanceof LivingEntity)
                || event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return;
        Form form = FORMS.get(player);
        if (form != null && form.level == player.level() && form.risen && !Fullbring.sealed(player)) {
            if (!form.legendary() && player.getRandom().nextFloat() < .10f + .10f * form.spell.disciplineMasteryRank(Spellbook.masteryCredits(player, form.spell))) {
                event.setCanceled(true);
                animateDodge(player, player.getRandom().nextBoolean(), 1);
                if (event.getSource().getEntity() instanceof Enemy) Spellbook.practice(player, form.spell);
                return;
            }
            // Generic defense is provided by the shared form budget.
        }
        if (fatigued(player)) event.setAmount(event.getAmount() * 1.16f);
    }

    static void animateDodge(LivingEntity entity, boolean right, float scale) {
        if (!(entity.level() instanceof ServerLevel level)) return;
        Vec3 center = entity.position();
        Vec3 forward = Vec3.directionFromRotation(0, entity.getYRot());
        MagicNetwork.effect(level, MagicNetwork.Effect.INSTINCT_DODGE, center, center.add(forward), entity.getId(), right ? scale : -scale);
        level.playSound(null, entity.blockPosition(), SoundEvents.BREEZE_WHIRL, SoundSource.PLAYERS, .55f, 1.62f);
    }

    static boolean stepBehind(ServerPlayer player) {
        Form form = FORMS.get(player);
        if (form == null || form.legendary() || !form.risen || form.level != player.level()
                || player.isPassenger() || player.isFallFlying() || form.level.getGameTime() < form.nextStep) return false;
        Vec3 eyes = player.getEyePosition();
        Vec3 end = AdvancedMagic.traceAttack(player, eyes, eyes.add(player.getLookAngle().scale(18)));
        var hit = ProjectileUtil.getEntityHitResult(form.level, player, eyes, end, new AABB(eyes, end).inflate(.45),
                candidate -> candidate instanceof LivingEntity living && AdvancedMagic.canHit(player, living), .25f);
        if (hit == null) return false;
        LivingEntity target = (LivingEntity) hit.getEntity();
        Vec3 behind = Vec3.directionFromRotation(0, target.getYRot()).scale(-1);
        for (double distance : new double[]{1.6, 2.45, 3.1}) {
            Vec3 spot = target.position().add(behind.scale(distance));
            var floor = AdvancedMagic.traceBlock(player, spot.add(0, 1.35, 0), spot.add(0, -2, 0));
            if (floor.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK || !UtilityMagic.approveTeleport(player, floor.getLocation())) continue;
            Vec3 landing = floor.getLocation();
            Vec3 look = target.getBoundingBox().getCenter().add(0, target.getBbHeight() *.18, 0)
                    .subtract(landing.add(0, player.getEyeHeight(), 0));
            float yaw = (float) (Math.toDegrees(Math.atan2(look.z, look.x)) - 90);
            float pitch = (float) -Math.toDegrees(Math.atan2(look.y, look.horizontalDistance()));
            Vec3 from = player.position();
            player.teleportTo(form.level, landing.x, landing.y, landing.z, java.util.Set.of(), yaw, pitch, false);
            form.nextStep = form.level.getGameTime() + 44;
            MagicNetwork.effect(player, MagicNetwork.Effect.INSTINCT_STEP, from, landing);
            if (target instanceof Enemy) Spellbook.practice(player, form.spell);
            return true;
        }
        return false;
    }

    private static void boosts(ServerPlayer player, Form form) {
        double[] stats = form.legendary()
                ? new double[]{0, 0, .11 + .080 * form.stage, .035 + .043 * form.stage, 0, .1 + .05 * form.stage}
                : new double[]{0, 0, 0, 0, 0, 0};
        for (int i = 0; i < stats.length; i++) modifier(player, STATS[i], BOOST, stats[i]);
    }

    private static void applyFatigue(ServerPlayer player) {
        int rank = Spellbook.rank(player, Spell.ULTRA_INSTINCT);
        int seconds = 300 - rank * 100;
        if (seconds <= 0) return;
        var tag = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        long until = clock(player) + seconds * 20L;
        tag.putLong(SAVED_FATIGUE, until);
        player.getPersistentData().put("PlayerPersisted", tag);
        tickFatigue(player);
        player.sendSystemMessage(Component.translatable("message.maxmod.ascended.fatigue", seconds), true);
    }

    static boolean fatigued(ServerPlayer player) {
        return player.getPersistentData().getCompoundOrEmpty("PlayerPersisted").getLongOr(SAVED_FATIGUE, 0) > clock(player);
    }

    private static long clock(ServerPlayer player) { return player.level().getServer().overworld().getGameTime(); }

    private static void tickFatigue(ServerPlayer player) {
        if (!fatigued(player)) {
            if (FATIGUE.remove(player) != null) for (var attr : STATS) remove(player, attr, TIRED);
            return;
        }
        if (FATIGUE.putIfAbsent(player, 1L) != null) return;
        for (var attr : STATS) if (attr != Attributes.SCALE) modifier(player, attr, TIRED, -.23);
    }

    private static void modifier(ServerPlayer player, Holder<Attribute> attr, net.minecraft.resources.Identifier id, double value) {
        var instance = player.getAttribute(attr);
        if (instance != null) instance.addOrUpdateTransientModifier(
                new AttributeModifier(id, value, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }

    private static void remove(ServerPlayer player, Holder<Attribute> attr, net.minecraft.resources.Identifier id) {
        var instance = player.getAttribute(attr);
        if (instance != null) instance.removeModifier(id);
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            end(player);
            FATIGUE.remove(player);
        }
    }
}
