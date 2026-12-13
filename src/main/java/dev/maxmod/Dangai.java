package dev.maxmod;

import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

final class Dangai {
    private static final String STATE = "dangai_active";
    private static final String SACRIFICE = "mugetsu_sacrifice_complete";
    private static final String RESTORATION_RECONCILED = "dangai_restoration_reconciled";
    private static final int AWAKEN = Spell.DANGAI_AWAKEN_TICKS;
    private static final int TRANSFORM = Spell.MUGETSU_TRANSFORM_TICKS;
    private static final int[] DURATIONS = {90, 100, 110, 120, 135};
    private static final float[] SPIRIT_POWER = {1.75f, 1.80f, 1.85f, 1.90f, 2f};
    private static final float[] RELEASE_POWER = {1f, 1.1f, 1.2f, 1.3f, 1.5f};
    private static final net.minecraft.resources.Identifier SPEED = MaxMod.id("dangai_speed");

    private Dangai() {}

    private static CompoundTag state(ServerPlayer player) {
        return Spellbook.soulReaper(player).getCompoundOrEmpty(STATE);
    }

    static boolean restored(ServerPlayer player) { return Spellbook.fullbringStage(player) >= 5; }

    static boolean restorationPending(ServerPlayer player) {
        return !restored(player) && Spellbook.soulReaper(player).getBooleanOr(SACRIFICE, false);
    }

    static void migrate(ServerPlayer player) {
        int stage = Spellbook.fullbringStage(player);
        if (stage == 0) return;
        var quest = Spellbook.soulReaper(player);
        quest.putBoolean(SACRIFICE, true);
        if (stage >= 5 && !quest.getBooleanOr(RESTORATION_RECONCILED, false)) {
            quest.putBoolean(RESTORATION_RECONCILED, true);
            if (Spellbook.mugetsuSpent(player)) Spellbook.rearmMugetsu(player);
        }
    }

    static boolean active(ServerPlayer player) {
        var state = state(player);
        return !HeavenlyRestriction.active(player)&&state.contains("blade") && valid(player, state);
    }

    static boolean transforming(ServerPlayer player) {
        return !HeavenlyRestriction.active(player)&&state(player).getIntOr("release", 0) > 0;
    }

    static String weaponModel(ServerPlayer player) {
        var form = state(player);
        int remaining = form.getIntOr("release", 0);
        if (remaining > 0 && remaining <= TRANSFORM - 21) return "mugetsu_concealed";
        return form.getIntOr("awakening", 0) > AWAKEN - 11 ? "tensa_zangetsu" : "dangai_zangetsu";
    }

    static void startTracking(net.neoforged.neoforge.event.entity.player.PlayerEvent.StartTracking event) {
        if (!(event.getEntity() instanceof ServerPlayer observer) || !(event.getTarget() instanceof ServerPlayer caster)) return;
        int remaining = state(caster).getIntOr("release", 0);
        if (remaining > 0 && active(caster)) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(observer,
                new MagicNetwork.Cast(caster.getId(), Spell.MUGETSU.ordinal(), MagicNetwork.CastPhase.START, TRANSFORM - remaining));
        else {
            int awakening = state(caster).getIntOr("awakening", 0);
            if (awakening > 0 && active(caster)) net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(observer,
                    new MagicNetwork.Cast(caster.getId(), Spell.MUGETSU.ordinal(), MagicNetwork.CastPhase.DANGAI_RISE, AWAKEN - awakening));
        }
    }

    static int hudTicks(ServerPlayer player) {
        var state = state(player);
        int release = state.getIntOr("release", 0);
        return release > 0 ? -release : state.getIntOr("remaining", 0) + state.getIntOr("awakening", 0);
    }

    static float spiritPower(ServerPlayer player) {
        return SPIRIT_POWER[rank(player)];
    }

    static int startup(ServerPlayer player, Spell spell, int ordinary) {
        return spell == Spell.SENBONZAKURA_KAGEYOSHI && active(player) ? (int)Math.round(ordinary * .70) : ordinary;
    }

    private static int rank(ServerPlayer player) {
        return Math.clamp(Spellbook.rank(player, Spell.MUGETSU) - 1, 0, 4);
    }

    static void cast(ServerPlayer player) {
        if(HeavenlyRestriction.active(player))return;
        var state = state(player);
        if (state.contains("blade")) {
            if (state.getIntOr("awakening", 0) == 0 && !transforming(player) && valid(player, state))
                commit(player, state);
            return;
        }
        boolean restored = restored(player);
        boolean testing = Spellbook.noCooldowns(player);
        if (!testing && (restored ? Spellbook.mugetsuSpent(player) : Spellbook.soulReaper(player).getBooleanOr(SACRIFICE, false))) {
            player.sendSystemMessage(Component.translatable(restored ? "message.maxmod.mugetsu_spent"
                    : "message.maxmod.dangai.restoration_required"), true);
            return;
        }
        UUID blade = AsauchiItem.relic(player, player.getMainHandItem());
        if (blade == null || !SoulReaperShikai.bankai(player)) {
            player.sendSystemMessage(Component.translatable("message.maxmod.dangai.sword"), true);
            return;
        }
        if (HollowMagic.active(player) || HollowMagic.sudo(player) || HollowRebirth.active(player)) {
            player.sendSystemMessage(Component.translatable("message.maxmod.dangai.hollow"), true);
            return;
        }
        if (BloodMagic.active(player) || Fullbring.active(player) || SaiyanMagic.active(player)
                || FireProgression.form(player) != null || DisciplineAwakening.active(player, null)
                || AscendedMagic.active(player, Spell.LEGENDARY_SUPER_SAIYAN) || AscendedMagic.active(player, Spell.ULTRA_INSTINCT)
                || QuincyMagic.transforming(player) || QuincyMagic.vollstandigActive(player) || VampireMagic.bat(player)) {
            player.sendSystemMessage(Component.translatable("message.maxmod.dangai.form"), true);
            return;
        }
        state.store("blade", UUIDUtil.CODEC, blade);
        state.putString("dimension", player.level().dimension().identifier().toString());
        state.putInt("awakening", AWAKEN);
        state.putInt("remaining", DURATIONS[rank(player)] * 20);
        state.putBoolean("restored", restored);
        Spellbook.soulReaper(player).put(STATE, state);
        if (restored && !testing) Spellbook.spendMugetsu(player);
        SoulReaperShikai.endBankai(player);
        speed(player, true);
        AsauchiItem.applyManifestation(player, player.getMainHandItem());
        Vec3 feet = player.position();
        MagicCasting.playPose(player, Spell.MUGETSU, MagicNetwork.CastPhase.DANGAI_RISE);
        MagicNetwork.effect(player, MagicNetwork.Effect.BANKAI_RELEASE, feet, feet.add(0, 2, 0));
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1, .54f);
        MatrixRecords.zanpakutoDiscovery(player, "dangai");
        Spellbook.sync(player);
    }

    private static boolean valid(ServerPlayer player, CompoundTag state) {
        UUID blade = AsauchiItem.relic(player, player.getMainHandItem());
        return blade != null && state.read("blade", UUIDUtil.CODEC).filter(blade::equals).isPresent()
                && state.getStringOr("dimension", "").equals(player.level().dimension().identifier().toString())
                && player.isAlive() && !player.isSpectator() && !Fullbring.sealed(player)
                && Spellbook.knows(player, Spell.MUGETSU);
    }

    static void transfer(ServerPlayer player) {
        var state=state(player);
        if(!state.contains("blade")||state.getStringOr("dimension","").equals(player.level().dimension().identifier().toString()))return;
        // A completed form travels, but an anchored awakening or committed ultimate does not.
        if(state.getIntOr("awakening",0)>0||state.getIntOr("release",0)>0){cancel(player);return;}
        UUID blade=AsauchiItem.relic(player,player.getMainHandItem());
        if(blade==null||state.read("blade",UUIDUtil.CODEC).filter(blade::equals).isEmpty()
                ||!player.isAlive()||player.isSpectator()||Fullbring.sealed(player)||CurtainVeils.noMagic(player)
                ||!Spellbook.knows(player,Spell.MUGETSU)){cancel(player);return;}
        state.putString("dimension",player.level().dimension().identifier().toString());
        Spellbook.soulReaper(player).put(STATE,state);
        AsauchiItem.applyManifestation(player,player.getMainHandItem());
    }

    static void tick(ServerPlayer player) {
        var state = state(player);
        if (!state.contains("blade")) return;
        if (!valid(player, state) || CurtainVeils.noMagic(player) || HollowMagic.active(player)
                || HollowMagic.sudo(player) || HollowRebirth.active(player)) {
            cancel(player);
            return;
        }
        speed(player, true);
        if (TemporalMagic.locked(player)) return;
        int committing = state.getIntOr("release", 0);
        if (committing > 0) {
            if (committing > 1 && !ChargeAnchor.hold(player, Spell.MUGETSU)) { cancel(player); return; }
            if (committing == 1) {
                Vec3 aim = Vec3.directionFromRotation(state.getFloatOr("pitch", 0), state.getFloatOr("yaw", 0));
                boolean sacrifice = !state.getBooleanOr("restored", false) && !player.isCreative()
                        && !Spellbook.soulReaper(player).getBooleanOr(SACRIFICE, false);
                cancel(player);
                MagicCasting.playPose(player, Spell.MUGETSU, MagicNetwork.CastPhase.RELEASE);
                boolean landed = Mugetsu.release(player, aim, RELEASE_POWER[rank(player)]);
                if (landed) Spellbook.practice(player, Spell.MUGETSU);
                MatrixRecords.zanpakutoDiscovery(player, "mugetsu");
                if (sacrifice) {
                    Spellbook.soulReaper(player).putBoolean(SACRIFICE, true);
                    player.setHealth(1);
                    player.setAbsorptionAmount(0);
                    Fullbring.sealAfterMugetsu(player);
                }
            } else {
                state.putInt("release", committing - 1);
                Mugetsu.charge(player, (TRANSFORM - committing) * Spell.MUGETSU_WINDUP / TRANSFORM);
            }
            return;
        }
        int awakening = state.getIntOr("awakening", 0);
        if (awakening > 0) {
            if (!ChargeAnchor.hold(player, Spell.MUGETSU)) { cancel(player); return; }
            state.putInt("awakening", awakening - 1);
            return;
        }
        int remaining = state.getIntOr("remaining", 1) - 1;
        state.putInt("remaining", remaining);
        if (remaining <= 0) commit(player, state);
        else if (remaining == 200 || remaining == 100 || remaining == 60) {
            Spellbook.sync(player);
            player.sendSystemMessage(Component.translatable("message.maxmod.dangai.warning", remaining / 20), true);
            var at = player.position();
            MagicNetwork.effect(player, MagicNetwork.Effect.BANKAI_RELEASE, at, at.add(0, 2, 0));
            player.level().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1, .66f);
        }
    }

    private static void commit(ServerPlayer player, CompoundTag state) {
        state.putFloat("pitch", player.getXRot());
        state.putFloat("yaw", player.getYRot());
        state.putInt("release", TRANSFORM);
        MagicCasting.interruptCast(player);
        MagicCasting.playPose(player, Spell.MUGETSU, MagicNetwork.CastPhase.START);
        Mugetsu.begin(player);
        Spellbook.sync(player);
    }

    static void cancel(ServerPlayer player) {
        var quest = Spellbook.soulReaper(player);
        if (!quest.contains(STATE)) return;
        quest.remove(STATE);
        speed(player, false);
        if (AsauchiItem.owned(player, player.getMainHandItem()))
            AsauchiItem.applyManifestation(player, player.getMainHandItem());
        MagicCasting.playPose(player, Spell.MUGETSU, MagicNetwork.CastPhase.CANCEL);
        Spellbook.sync(player);
    }

    static void clearAfterDeath(ServerPlayer player) {
        Spellbook.soulReaper(player).remove(STATE);
        speed(player, false);
    }

    private static void speed(ServerPlayer player, boolean active) {
        var speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        if (!active) speed.removeModifier(SPEED);
        else if (!speed.hasModifier(SPEED))
            speed.removeModifier(SPEED);
    }
}
