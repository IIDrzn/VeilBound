package dev.maxmod;

import java.util.EnumSet;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class FireProgression {
    static final java.util.Set<Spell> FIRE_MOVES = java.util.Collections.unmodifiableSet(EnumSet.of(Spell.FIREBALL, Spell.FIRE_PALM, Spell.FLAME_BLADE,
            Spell.SPEED_DEMON, Spell.FIRE_CLONE, Spell.FLAME_SHIELD, Spell.FLAME_MIRAGE, Spell.SUPER_NOVA));
    private static final Map<ServerPlayer, State> STATES = new WeakHashMap<>();
    private static final String HEAT = "fire_heat";
    private static final String LEGACY_HEAT = "fire_heat_units";
    private static final String BLACK_PROFILE = "fire_black_profile";

    private static final class State {
        net.minecraft.server.level.ServerLevel level;
        Spell form;
        Spell binding;
        long ends;
        BlockPos sampledAt;
        long sampleUntil;
        int nearbyRate;
        int syncedHeat = -1;
    }

    record Cast(boolean black, boolean awakened, float scale, float cost) {
        static final Cast NORMAL = new Cast(false, false, 1, 0);
        float damageMultiplier() { return 1; /* baseline power is shared */ }
    }

    private FireProgression() {}

    static boolean usesFireRanks(Spell spell) {
        return FIRE_MOVES.contains(spell) || spell == Spell.FLAME_RESISTANCE || spell == Spell.INFERNAL_HEART
                || isForm(spell);
    }

    static boolean isForm(Spell spell) {
        return spell == Spell.INFERNAL_MANIFESTATION || spell == Spell.BLACK_INFERNAL_MANIFESTATION;
    }

    static boolean automatic(Spell spell) {
        return spell == Spell.FIRE_PALM || spell == Spell.FLAME_SHIELD || spell == Spell.INFERNAL_MANIFESTATION;
    }

    static boolean selectedBlack(ServerPlayer player) {
        return ElementalMagic.blackFlame(player) && ExtrasData.get(player).getBooleanOr(BLACK_PROFILE, false);
    }

    static void selectFlame(ServerPlayer player, boolean black) {
        if (!player.isAlive() || player.isSpectator() || !ElementalMagic.blackFlame(player)
                || Fullbring.sealed(player) || CurtainVeils.noMagic(player) || TemporalMagic.locked(player)) return;
        ExtrasData.get(player).putBoolean(BLACK_PROFILE, black);
        State state = STATES.get(player);
        if (form(player) != null) {
    state.form = black ? Spell.BLACK_INFERNAL_MANIFESTATION : Spell.INFERNAL_MANIFESTATION;
    render(player, black);
}
        sync(player);
    }

    static boolean matchesBinding(ServerPlayer player, Spell spell) {
        State state = STATES.get(player);
        return form(player) != null && state.binding == spell;
    }

    static boolean equippedForm(ServerPlayer player) {
        State state = STATES.get(player);
        return state != null && state.binding != null && Spellbook.equipped(player, state.binding);
    }

    static boolean qualifiesToLearn(ServerPlayer player, Spell spell) {
        if (spell == Spell.INFERNAL_MANIFESTATION) return mastered(player, 3) >= 5;
        return TechniqueProgression.forSpell(spell).requirements().stream().allMatch(requirement ->
                Spellbook.knows(player, requirement.spell())
                        && Spellbook.masteryCredits(player, requirement.spell()) >= requirement.credits());
    }

    static int mastered(ServerPlayer player, int rank) {
        return (int) FIRE_MOVES.stream().filter(spell -> Spellbook.knows(player, spell)
                && spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell)) >= rank).count();
    }

    static boolean unlockPassive(ServerPlayer player, Spell spell) {
        var data = ExtrasData.get(player);
        String key = "fire_passive_" + spell.id;
        if (!data.getBooleanOr(key, false) && mastered(player, 2) >= (spell == Spell.INFERNAL_HEART ? 3 : 5))
            data.putBoolean(key, true);
        return data.getBooleanOr(key, false);
    }

    static int stage(ServerPlayer player) {
        var data = ExtrasData.get(player);
        int previous = data.getIntOr("fire_stage", 0);
        int stage = previous;
        if (ElementalMagic.blackFlame(player)) stage = 4;
        else if (Spellbook.knows(player, Spell.INFERNAL_MANIFESTATION) || mastered(player, 3) >= 5) stage = Math.max(stage, 3);
        else if (Spellbook.knows(player, Spell.FIRE_PALM)) stage = Math.max(stage, 2);
        else if (Spellbook.knows(player, Spell.FIREBALL)) stage = Math.max(stage, 1);
        if (stage != previous) {
            data.putInt("fire_stage", stage);
            player.sendSystemMessage(Component.translatable("message.maxmod.fire.stage." + stage), true);
        }
        return stage;
    }

    static boolean canAttuneBlackFlame(ServerPlayer player) {
        if (player.isCreative() || Spellbook.hasClaimedTrial(player, TrialSite.FIRE_GODS_ALTAR)) return true;
        player.sendSystemMessage(Component.translatable("message.maxmod.fire.avatar_required"), true);
        return false;
    }

    static float cost(int rank, boolean black) {
        double base = black ? FireBalance.BLACK_COST.get() : FireBalance.NORMAL_COST.get();
        return (float) (base * (1 - FireBalance.MASTERY_DISCOUNT.get() * (Math.clamp(rank, 1, 5) - 1)));
    }

    static int awakeningCooldown() { return FireBalance.RECHARGE.get() * 20; }

    static float heat(ServerPlayer player) {
        var data = ExtrasData.get(player);
        float amount = data.getFloatOr(HEAT, data.getIntOr(LEGACY_HEAT, 0) / 2f);
        return Float.isFinite(amount) ? Math.clamp(amount, 0, FireBalance.CAPACITY.get()) : 0;
    }

    private static void setHeat(ServerPlayer player, float amount) {
        var data = ExtrasData.get(player);
        data.putFloat(HEAT, Math.clamp(amount, 0, FireBalance.CAPACITY.get()));
        data.remove(LEGACY_HEAT);
    }

    static void resetHeat(ServerPlayer player) {
        setHeat(player, 0);
    }

    static Cast prepare(ServerPlayer player, Spell spell, boolean black) {
        if (!FIRE_MOVES.contains(spell)) return Cast.NORMAL;
        Spell form = form(player);
        black = form != null ? form == Spell.BLACK_INFERNAL_MANIFESTATION : black || selectedBlack(player);
        int rank = spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell));
        boolean sufficient = player.isCreative() || heat(player) + .00001f >= cost(rank, black);
        return new Cast(black, form != null, sufficient ? 1 : .5f, cost(rank, black));
    }

    static void commit(ServerPlayer player, Spell spell, Cast cast) {
        if (!FIRE_MOVES.contains(spell)) return;
        if (!player.isCreative()) {
            setHeat(player, heat(player) - cast.cost());
            sync(player);
        }
        // Committed Fire moves use their effective registry tier; the equipped Amon vessel is checked server-side.
        AmonWeaponEquip.gainSaturation(player,switch(spell.tier){
            case D -> 4;
            case C -> 6;
            case B -> 8;
            case A -> 12;
            case S -> 18;
            case SS -> 25;
            case SSS -> 0; // No approved SSS amount.
        });
        if (cast.awakened()) Spellbook.practice(player, Spell.INFERNAL_MANIFESTATION);
    }

    static int cooldown(ServerPlayer player, Spell spell, Cast cast, int ticks) {
        if (!FIRE_MOVES.contains(spell)) return ticks;
        if (cast.black()) ticks = (int) Math.ceil(ticks * (1 + FireBalance.BLACK_RECOVERY.get()));
        if (!Spellbook.noCooldowns(player) && Spellbook.passiveEnabled(player, Spell.INFERNAL_HEART)
                && environmentalRate(player, STATES.computeIfAbsent(player, ignored -> new State())) > 0) {
            int rank = Spell.INFERNAL_HEART.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.INFERNAL_HEART));
            double reduction = Math.min(.95, FireBalance.HEART_BASE_REDUCTION.get()
                    + (rank - 1) * FireBalance.HEART_EXTRA_REDUCTION.get());
            int reduced = Math.max(1, (int) Math.ceil(ticks * (1 - reduction) - 1e-8));
            if (reduced < ticks) Spellbook.passiveCredit(player, Spell.INFERNAL_HEART, 1, true);
            ticks = reduced;
        }
        return ticks;
    }

    private static int environmentalRate(ServerPlayer player, State state) {
        int direct = player.isEyeInFluid(FluidTags.LAVA) ? FireBalance.SUBMERGED.get() : 0;
        if (player.isOnFire()) direct = Math.max(direct, FireBalance.BURNING.get());
        if (player.isInLava()) direct = Math.max(direct, FireBalance.NEAR_LAVA.get());
        var level = player.level();
        BlockPos at = player.blockPosition();
        long now = level.getGameTime();
        if (now >= state.sampleUntil || !at.equals(state.sampledAt)) {
            state.sampledAt = at;
            state.sampleUntil = now + 10;
            state.nearbyRate = 0;
            int range = FireBalance.DETECTION_RADIUS.get();
            int lava = FireBalance.NEAR_LAVA.get(), fire = FireBalance.NEAR_FIRE.get();
            for (BlockPos pos : BlockPos.betweenClosed(at.offset(-range, -range, -range), at.offset(range, range, range))) {
                if (at.distSqr(pos) > range * range || !level.hasChunkAt(pos)) continue;
                var block = level.getBlockState(pos);
                if (block.getFluidState().is(FluidTags.LAVA)) state.nearbyRate = Math.max(state.nearbyRate, lava);
                if (block.is(BlockTags.FIRE) || net.minecraft.world.level.block.CampfireBlock.isLitCampfire(block))
                    state.nearbyRate = Math.max(state.nearbyRate, fire);
                if (state.nearbyRate == Math.max(lava, fire)) break;
            }
        }
        boolean magma = player.onGround() && level.getBlockState(player.getOnPos()).is(net.minecraft.world.level.block.Blocks.MAGMA_BLOCK);
        return Math.max(direct, Math.max(state.nearbyRate, magma ? FireBalance.MAGMA.get() : 0));
    }

    static void transfer(ServerPlayer player) {
        State state = STATES.get(player);
        if (state == null || state.level == player.level()) return;
        long now = player.level().getGameTime();
        long oldNow = state.level == null ? now : state.level.getGameTime();
        long remaining = state.ends - oldNow;
        state.level = player.level();
        state.sampledAt = null;
        state.sampleUntil = 0;
        state.nearbyRate = 0;
        if (state.form != null) {
            if (remaining <= 0 || !player.isAlive() || player.isSpectator()) finishInfernal(player);
            else {
                state.ends = now + remaining;
                render(player, state.form == Spell.BLACK_INFERNAL_MANIFESTATION);
            }
        }
    }

    static void tick(ServerPlayer player) {
        if (!player.isAlive() || player.isSpectator() || Fullbring.sealed(player)) {
            clear(player);
            return;
        }
        State state = STATES.computeIfAbsent(player, ignored -> new State());
        long now = player.level().getGameTime();
        if (state.level != player.level()) {
            transfer(player);
        }
        if (state.form != null) {
            if (now >= state.ends || !equippedForm(player) || CurtainVeils.noMagic(player)
                    || HollowRebirth.active(player) || VampireMagic.bat(player)) finishInfernal(player);
            else if (now % 6 == 0) render(player, state.form == Spell.BLACK_INFERNAL_MANIFESTATION);
        }
        if (CurtainVeils.noMagic(player)) return;
        boolean knowsHeart = Spellbook.passiveEnabled(player, Spell.INFERNAL_HEART);
        boolean knowsResistance = Spellbook.passiveEnabled(player, Spell.FLAME_RESISTANCE);
        int environment = environmentalRate(player, state);
        int gain = environment + (state.form == Spell.BLACK_INFERNAL_MANIFESTATION ? FireBalance.BLACK_FORM_HEAT.get()
                : state.form == Spell.INFERNAL_MANIFESTATION ? FireBalance.NORMAL_FORM_HEAT.get()
                : knowsHeart ? Spell.INFERNAL_HEART.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.INFERNAL_HEART)) : 0);
        if (knowsResistance && environment > 0)
            Spellbook.passiveCredit(player, Spell.FLAME_RESISTANCE, 1, now % 20 == 0);
        float amount = heat(player);
        if (gain > 0 && amount < FireBalance.CAPACITY.get()) setHeat(player, amount + gain / 20f);
        if (Math.floorMod(now + player.getId(), 5) == 0 && state.syncedHeat != Math.round(heat(player) * 10)) sync(player);
    }

    static void defend(LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || CurtainVeils.noMagic(player) || Fullbring.sealed(player)) return;
        // Shared form defense replaces the former awakening-wide resistance.
        if (!event.getSource().is(DamageTypeTags.IS_FIRE) || !Spellbook.passiveEnabled(player, Spell.FLAME_RESISTANCE)) return;
        int rank = Spell.FLAME_RESISTANCE.disciplineMasteryRank(Spellbook.masteryCredits(player, Spell.FLAME_RESISTANCE));
        if (rank >= 5) event.setCanceled(true);
        else event.setAmount(event.getAmount() * (1 - .20f * rank));
    }

    static void clear(ServerPlayer player) {
        finishInfernal(player);
        STATES.remove(player);
    }

    static boolean beginInfernal(ServerPlayer player, Spell spell, boolean alternate) {
        BloodMagic.end(player);
        HollowMagic.end(player);
        SaiyanMagic.end(player);
        AscendedMagic.end(player);
        QuincyMagic.endForm(player);
        Fullbring.endMantle(player);
        finishInfernal(player);
        State state = STATES.computeIfAbsent(player, ignored -> new State());
        state.level = player.level();
        state.binding = spell;
        boolean black = ElementalMagic.blackFlame(player) && (alternate || spell == Spell.BLACK_INFERNAL_MANIFESTATION);
        state.form = black ? Spell.BLACK_INFERNAL_MANIFESTATION : Spell.INFERNAL_MANIFESTATION;
        int rank = spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell));
        int seconds = rank == 5 ? FireBalance.PERFECTED_DURATION.get()
                : FireBalance.BASE_DURATION.get() + (rank - 1) * FireBalance.STEP_DURATION.get();
        state.ends = player.level().getGameTime() + AccessoryRolls.extend(player, AccessoryRolls.Stat.TRANSFORMATION_DURATION, seconds * 20);
render(player, black);
AccessoryEffects.transformed(player, state.form);
        state.level.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.BLAZE_SHOOT,
                net.minecraft.sounds.SoundSource.PLAYERS, 1.15f, .66f);
        return true;
    }

    static Spell form(ServerPlayer player) {
        State state = STATES.get(player);
        return state != null && state.level == player.level() && state.ends > state.level.getGameTime()
                ? state.form : null;
    }

    static boolean finishInfernal(ServerPlayer player) {
        State state = STATES.get(player);
        if (state == null || state.form == null) return false;
        Spell form = state.form;
        state.form = null;
        state.binding = null;
        // Both spell IDs share this awakening, including alternate casts.
        MagicCasting.formEnded(player, Spell.INFERNAL_MANIFESTATION);
        MagicCasting.formEnded(player, Spell.BLACK_INFERNAL_MANIFESTATION);
        MagicCasting.playPose(player, form, MagicNetwork.CastPhase.CANCEL);
        var at = player.position();
        MagicNetwork.effect(player, MagicNetwork.Effect.INFERNAL_BODY, at, at, 0);
        return true;
    }

    private static void render(ServerPlayer player, boolean black) {
        var at = player.position();
        MagicNetwork.effect(player, MagicNetwork.Effect.INFERNAL_BODY, at, at.add(0, player.getBbHeight(), 0), black ? -1.6f : 1.6f);
        if (player.onGround() && player.getDeltaMovement().horizontalDistanceSqr() > .015) {
            Vec3 behind = at.subtract(player.getDeltaMovement().with(net.minecraft.core.Direction.Axis.Y, 0).scale(.8)).add(0, .08, 0);
            MagicNetwork.effect(player, MagicNetwork.Effect.FLAME_TRAIL, behind, at.add(0, .08, 0), black ? -.7f : .7f);
        }
        if (!black) player.level().sendParticles(ParticleTypes.FLAME,
                at.x, at.y + .31, at.z, 2, .31, .13, .31, .019);
    }

    static void sync(ServerPlayer player) {
        boolean restricted=HeavenlyRestriction.active(player);
        int stage = restricted?0:stage(player);
        float amount = restricted?0:heat(player);
        var state = STATES.get(player);
        if (state != null) state.syncedHeat = Math.round(amount * 10);
        PacketDistributor.sendToPlayer(player, new MagicNetwork.FireStatus(stage, amount, !restricted&&selectedBlack(player),
                FireBalance.CAPACITY.get(), (float) (double) FireBalance.NORMAL_COST.get(),
                (float) (double) FireBalance.BLACK_COST.get(), (float) (double) FireBalance.MASTERY_DISCOUNT.get()));
    }
}
