package dev.maxmod;

import java.util.BitSet;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class Spellbook {
    private static final String KEY = "MaxModSpellbook";
    private static final String MUGETSU_SPENT = "MaxModMugetsuSpent";

    private Spellbook() {}

    static int domainCooldownRemaining(ServerPlayer player, Spell spell) {
        long now = player.level().getServer().overworld().getGameTime();
        return (int) Math.clamp(data(player).getLongOr("domain_ready_" + spell.id, now) - now, 0, Integer.MAX_VALUE);
    }

    static void domainCooldown(ServerPlayer player, Spell spell, int ticks) {
        long now = player.level().getServer().overworld().getGameTime();
        data(player).putLong("domain_ready_" + spell.id, now + ticks);
    }

    static CompoundTag data(ServerPlayer player) {
        CompoundTag persisted = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        player.getPersistentData().put("PlayerPersisted", persisted);
        CompoundTag book = persisted.getCompoundOrEmpty(KEY);
        persisted.put(KEY, book);
        return book;
    }

    static boolean learn(ServerPlayer player, Spell spell) {
        if(HeavenlyRestriction.active(player)||HeavenlyRestriction.handles(spell))return false;
        if (spell == Spell.SENBONZAKURA_KAGEYOSHI || !spell.hasScroll() || spell.creativeOnly() && !player.isCreative()) return false;
        if (spell == Spell.MUGETSU && !player.isCreative() && !soulReaper(player).getBooleanOr("final_getsuga_complete", false)) return false;
        CompoundTag book = data(player);
        if (spell.retired() || book.getBooleanOr(spell.id, false)) return false;
        book.putBoolean(spell.id, true);
        DisciplineProgression.learned(player, spell);
        sync(player);
        return true;
    }

    static void discoverPrimordialTide(ServerPlayer player) {
        data(player).putBoolean(Spell.PRIMORDIAL_TIDE.id, true);
        sync(player);
    }

    static void discoverSudoVasto(ServerPlayer player) {
        Spell spell = Spell.SUDO_VASTO_LORDE;
        data(player).putBoolean(spell.id, true);
        player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.maxmod.learned", spell.nameText()));
        sync(player);
    }

    static CompoundTag soulReaper(ServerPlayer player) {
        var book = data(player);
        var path = book.getCompoundOrEmpty("soul_reaper");
        book.put("soul_reaper", path);
        return path;
    }

    static boolean knows(ServerPlayer player, Spell spell) {
        boolean restricted=HeavenlyRestriction.active(player);
        if(!HeavenlyRestriction.permits(restricted,spell))return false;
        if(restricted)return HeavenlyRestriction.knows(player,spell);
        if (spell.retired() || spell == Spell.SENBONZAKURA_KAGEYOSHI) return false;
        if (AmonEquipCycle.legacy(spell)) return false;
        if (spell.djinn()) return AmonMastery.rank(player,DjinnVessels.Djinn.AMON) >= AmonCombat.requiredRank(spell);
        // Explicit operator rehearsal unlock, not a survival acquisition or form-state override.
        if (player.isCreative() && data(player).getBooleanOr("developer_all_techniques",false) && spell.hasTechniqueFragment()) return true;
        if(MeleeTechniques.handles(spell))return MeleeTechniques.unlocked(player,spell);
        if(spell==Spell.HEIAN_ERA)return HeianSupreme.unlocked(player);
        if(spell==Spell.TRUE_VASTO_LORDE)return TrueVastoLorde.unlocked(player);
        if (spell == Spell.KAGUNE_BARRAGE && knows(player, Spell.BLOOD_TENDRILS)) return true;
        if(spell.gumGum())return GumGumProgression.knows(player,spell);
        if(spell.advancedDodge())return data(player).getBooleanOr(spell.id,false)||DodgeTechniques.unlocked(player,spell);
        if (spell == Spell.SPIRITUAL_POTENTIAL) return DragonWishes.potential(player);
        if (spell == Spell.HAKAI) return DragonWishes.hakai(player) || player.isCreative() && data(player).getBooleanOr(spell.id,false);
        if (spell == Spell.DIVINE_KNOWLEDGE) return DragonWishes.knowledge(player);
        if (spell == Spell.GETSUGA_TENSHO) return SoulReaperShikai.learned(player);
        if (spell == Spell.FULL_POWER_GETSUGA) return SoulReaperShikai.fullPowerLearned(player);
        if (spell == Spell.BANKAI) return SoulReaperShikai.bankaiLearned(player);
        if (spell.category == Spell.Category.CLASS) return ClassProgress.knows(player, spell);
        if (spell == Spell.FUGA) return CursedMagic.knowsFuga(player);
        if (spell == Spell.SHRINE_DOMAIN)
            return data(player).getBooleanOr("shrine_domain_command_unlock", false) || ClosedDomains.ordinaryShrine(player);
        if (spell == Spell.CLEAVE) return CursedMagic.knowsCleave(player);
        if (spell == Spell.DISMANTLE) return CursedMagic.knowsDismantle(player);
        if (spell == Spell.BLOOD_SUCK || spell == Spell.FREEZING_GRASP) return VampireMagic.owned(player);
        if (spell == Spell.BLACK_FLAME_ATTUNEMENT) return ElementalMagic.blackFlame(player);
        if (spell == Spell.FLAME_RESISTANCE || spell == Spell.INFERNAL_HEART) return FireProgression.unlockPassive(player, spell);
        if (spell == Spell.BLACK_INFERNAL_MANIFESTATION) return ElementalMagic.blackFlame(player);
        if (spell == Spell.TEMPEST_SOVEREIGN && hasClaimedTrial(player, TrialSite.TEMPEST_TEMPLE)) return true;
        if (spell.school() == Spell.School.SHARINGAN) return EyeMagic.knows(player, spell);
        return data(player).getBooleanOr(spell.id, false);
    }

    static int rank(ServerPlayer player, Spell spell) {
        return spell.masteryRank(masteryCredits(player, spell));
    }

    static boolean adjustMastery(ServerPlayer player, Spell spell, int amount, boolean relative) {
        if (spell == null || !knows(player, spell) || spell.retired() || spell.creativeOnly()
                || spell.category == Spell.Category.CLASS) return false;
        var book = data(player);
        if (!writeMastery(player, book, spell, amount, relative)) return false;
        MagicCasting.prunePreset(player);
        sync(player);
        return true;
    }

    static void setSenbonRelicMastery(ServerPlayer player, int rank) {
        writeMastery(player, data(player), Spell.SENBONZAKURA_KAGEYOSHI, rank, false);
        sync(player);
    }

    static int raisePresetMastery(ServerPlayer player) {
        var selected = java.util.EnumSet.noneOf(Spell.class);
        for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
            Spell spell = bound(player, slot);
            if (spell != null && knows(player, spell) && !spell.creativeOnly() && spell.category != Spell.Category.CLASS)
                selected.add(spell);
        }
        var book = data(player);
        int changed = 0;
        for (Spell spell : selected) if (writeMastery(player, book, spell, 1, true)) changed++;
        if (changed > 0) sync(player);
        return changed;
    }

    private static boolean writeMastery(ServerPlayer player, CompoundTag book, Spell spell, int amount, boolean relative) {
        int credits = masteryCredits(player, spell);
        int current = spell.disciplineMasteryRank(credits);
        int target = relative ? Math.clamp(current + amount, 1, 5) : amount;
        if (target == current) return false;
        int next = switch (target) {
            case 1 -> 0;
            case 2 -> spell.masteryMilestone(0);
            case 3 -> spell.masteryMilestone(spell.masteryMilestone(0));
            case 4 -> spell.masteryGoal();
            case 5 -> spell.perfectedGoal();
            default -> throw new IllegalArgumentException("Mastery rank must be between 1 and 5");
        };
        if(spell==Spell.DJINN_EQUIP_AMON){AmonMastery.setCredits(player,DjinnVessels.Djinn.AMON,next);return true;}
        var mastery = book.getCompoundOrEmpty("mastery");
        mastery.putInt(spell.id, next);
        book.put("mastery", mastery);
        return true;
    }

    static void resetTechniqueProgression(ServerPlayer player) {
        var old = data(player);
        CompoundTag fresh = new CompoundTag();
        fresh.put("matrix_loadouts", old.getCompoundOrEmpty("matrix_loadouts").copy());
        fresh.putBoolean("creative_no_cooldowns", old.getBooleanOr("creative_no_cooldowns", false));
        player.getPersistentData().getCompoundOrEmpty("PlayerPersisted").put(KEY, fresh);
        var extras = ExtrasData.get(player);
        extras.remove("lightning_static");
        extras.remove("blood_vitality");
        extras.remove("blood_vitality_recover_at");
        extras.remove("blood_regeneration_at");
        extras.remove("blood_regeneration_fraction");
        GumGumProgression.resetMastery(player);
        MagicCasting.prunePreset(player);
        MagicCasting.resetCooldowns(player);
        sync(player);
    }

    static int masteryCredits(ServerPlayer player, Spell spell) {
        if (spell==Spell.DJINN_EQUIP_AMON) return AmonMastery.credits(player,DjinnVessels.Djinn.AMON);
        var mastery = data(player).getCompoundOrEmpty("mastery");
        if (FireProgression.isForm(spell))
            return Math.max(mastery.getIntOr(Spell.INFERNAL_MANIFESTATION.id, 0),
                    mastery.getIntOr(Spell.BLACK_INFERNAL_MANIFESTATION.id, 0));
        return mastery.getIntOr(spell.id, 0);
    }

    static boolean passiveEnabled(ServerPlayer player, Spell spell) {
        return spell.toggleablePassive() && knows(player, spell)
                && !data(player).getCompoundOrEmpty("disabled_passives").getBooleanOr(spell.id, false);
    }

    static void setPassive(ServerPlayer player, Spell spell, boolean enabled) {
        if (spell == null || !spell.toggleablePassive() || !knows(player, spell)
                || !player.isAlive() || player.isSpectator() || TemporalMagic.locked(player)) return;
        CompoundTag book = data(player);
        CompoundTag disabled = book.getCompoundOrEmpty("disabled_passives");
        if (enabled != disabled.getBooleanOr(spell.id, false)) return;
        if (enabled) disabled.remove(spell.id);
        else disabled.putBoolean(spell.id, true);
        book.put("disabled_passives", disabled);
        if (!enabled && spell == Spell.LOCK_ON) TargetLock.clear(player);
        sync(player);
    }

    static int duration(ServerPlayer player, Spell spell, int base) {
        var timing = FormBalance.timing(spell);
        if(timing!=null)return AccessoryRolls.extend(player,AccessoryRolls.Stat.TRANSFORMATION_DURATION,timing.durationTicks(spell.disciplineMasteryRank(masteryCredits(player,spell))));
        int ticks = spell == Spell.VOLLSTANDIG ? QuincyMagic.formDuration(QuincyMagic.rank(player, spell), base)
                : KiProfiles.isForm(spell) ? KiProfiles.duration(spell.disciplineMasteryRank(masteryCredits(player,spell)),base) : spell.durationAt(base, rank(player, spell));
        if (spell == Spell.MUGETSU || spell == Spell.HOLLOW_REBIRTH || spell == Spell.HOLLOW_REHEARSAL
                || spell.category == Spell.Category.CLASS || ClosedDomains.isDomain(spell)) return ticks;
        var stat = spell.category == Spell.Category.FORMS ? AccessoryRolls.Stat.TRANSFORMATION_DURATION : AccessoryRolls.Stat.TECHNIQUE_DURATION;
        return AccessoryRolls.extend(player, stat, ticks);
    }


static boolean accessoryCooldownEligible(Spell spell) {

    if (spell == null) return false;

    if (spell.category == Spell.Category.FORMS
            || spell.category == Spell.Category.CLASS) {
        return false;
    }

    if (FireProgression.isForm(spell)
            || ClosedDomains.isDomain(spell)) {
        return false;
    }

    return switch (spell) {
        case MUGETSU,
             BANKAI,
             THE_WORLD,
             TIME_STOP_CONDENSED,
             JET_STREAM,
             PRIMORDIAL_TIDE,
             OCEANIC_COLLAPSE -> false;

        default -> true;
    };
}

static int cooldown(ServerPlayer player, Spell spell) {
    if(spell==Spell.FLASH_TIME)spell=Spell.TIME_SLOW;
    if(spell==Spell.HEIAN_ERA)return BindingVow.formRecovery(player,HeianSupreme.RECOVERY);
    if(spell==Spell.FLOWING_RED_SCALES)return 40;
    var timing=FormBalance.timing(spell);
    if(timing!=null)return BindingVow.formRecovery(player,timing.recoveryTicks(spell.disciplineMasteryRank(masteryCredits(player,spell))));

    if (FireProgression.isForm(spell))
        return BindingVow.formRecovery(player,FireProgression.awakeningCooldown());

    if (spell == Spell.JET_STREAM)
        return BindingVow.formRecovery(player,spell.cooldown);

    if (spell == Spell.PRIMORDIAL_TIDE)
        return BindingVow.formRecovery(player,WaterBalance.TIDE_COOLDOWN.get());

    if (spell == Spell.OCEANIC_COLLAPSE)
        return FormRuntime.cooldown(player, spell, WaterBalance.COLLAPSE_COOLDOWN.get());

    int ticks = spell.cooldownAt(
        spell.recoveryRank(masteryCredits(player, spell))
    );

    ticks = FormRuntime.cooldown(player, spell, ticks);
    ticks = BindingVow.cooldown(player, spell, ticks);

    if (accessoryCooldownEligible(spell)) {

        ticks = AccessoryRolls.reduceCooldown(
            player,
            ticks
        );
    }

    if(spell==Spell.HR_BURST_STEP)return HeavenlyRestriction.dodgeRecovery(player,EquipmentEnchantments.dodge(player,ticks));
    return spell.movementDash()?FlowingScales.dodge(player,EquipmentEnchantments.dodge(player,ticks)):spell.category==Spell.Category.FORMS?BindingVow.formRecovery(player,ticks):ticks;
}


    static void claimTrial(ServerPlayer player, TrialSite site) {
        var book = data(player);
        var trials = book.getCompoundOrEmpty("completed_trials");
        boolean first = !trials.getBooleanOr(site.id, false);
        trials.putBoolean(site.id, true);
        book.put("completed_trials", trials);
        if (first) MatrixRecords.event(player, MatrixRecords.Kind.TRIAL, site.id, 0);
    }

    static boolean hasClaimedTrial(ServerPlayer player, TrialSite site) {
        return data(player).getCompoundOrEmpty("completed_trials").getBooleanOr(site.id, false);
    }

    static boolean hasClaimedTrialReward(ServerPlayer player, TrialSite site, Spell reward, boolean clearedBefore) {
        CompoundTag book = data(player);
        CompoundTag rewards = book.getCompoundOrEmpty("trial_rewards");
        String key = site.id + "/" + reward.id;
        if (rewards.getBooleanOr(key, false)) return true;
        if (knows(player, reward) || clearedBefore && site.rewards().size() == 1) {
            rewards.putBoolean(key, true);
            book.put("trial_rewards", rewards);
            return true;
        }
        return false;
    }

    static void recordTrialReward(ServerPlayer player, TrialSite site, Spell reward) {
        CompoundTag book = data(player);
        CompoundTag rewards = book.getCompoundOrEmpty("trial_rewards");
        rewards.putBoolean(site.id + "/" + reward.id, true);
        book.put("trial_rewards", rewards);
    }

    private static int trialMask(ServerPlayer player) {
        var trials = data(player).getCompoundOrEmpty("completed_trials");
        int mask = 0;
        for (TrialSite site : TrialSite.values()) if (trials.getBooleanOr(site.id, false)) mask |= 1 << site.ordinal();
        return mask;
    }

    static void practice(ServerPlayer player, Spell spell) {
        if (spell==Spell.DJINN_EQUIP_AMON || spell == Spell.KAMUI || DimensionalGates.simulated(player)) return; // Kamui uses qualifying time, not cast count.
        if (player.isCreative() || player.isSpectator() || TrainingDummy.practicing(player)
                || (!knows(player, spell) && !(spell == Spell.SENBONZAKURA_KAGEYOSHI && BankaiRelics.practicingSenbon(player)))) return;
        if (KiProfiles.ordinary(spell)) {
            if (DivineCombat.rose(player)) practice(player,Spell.SUPER_SAIYAN_ROSE);
            else if (SaiyanMagic.active(player)) practice(player,Spell.SUPER_SAIYAN);
            else if(AscendedMagic.risen(player,Spell.LEGENDARY_SUPER_SAIYAN)) practice(player,Spell.LEGENDARY_SUPER_SAIYAN);
        }
        if (SoulReaperShikai.trainsBankai(spell) && SoulReaperShikai.bankai(player)) practice(player, Spell.BANKAI);
        if (SoulReaperShikai.trainsBankai(spell) && Dangai.active(player)) practice(player, Spell.MUGETSU);
        if (HollowMagic.active(player) && switch (spell) {
            case GETSUGA_TENSHO, FULL_POWER_GETSUGA, FLASH_STEP, HAINAWA, DANKU, BALA, CERO, CERO_DOBLE, GRAN_REY_CERO, HIERRO,
                    SONIDO, CAJA_NEGACION -> true;
            default -> false;
        }) practice(player, Spell.HOLLOWFICATION);
        if (FireProgression.isForm(spell)) spell = Spell.INFERNAL_MANIFESTATION;
        TrialAltar.qualifyingUse(player, spell);
        CompoundTag book = data(player);
        CompoundTag progress = book.getCompoundOrEmpty("mastery");
        int uses = masteryCredits(player, spell);
        if (uses >= spell.perfectedGoal()) return;
        long now = player.level().getServer().overworld().getGameTime();
        CompoundTag last = book.getCompoundOrEmpty("mastery_last");
        var milestones = TechniqueProgression.forSpell(spell).mastery();
        int interval = spell == Spell.HEIAN_ERA ? 20 * 20 : milestones != null ? milestones.practiceInterval() : spell.usesStandardDisciplineRanks() ? 30 * 20 : switch (spell.legacyTier) {
            case D, C -> 20 * 20;
            case B, A -> 75 * 20;
            case S, SS, SSS -> 120 * 20;
        };
        if (now - last.getLongOr(spell.id, now - interval) < interval) return;
        last.putLong(spell.id, now);
        book.put("mastery_last", last);
        int next = Math.min(EyeMagic.masteryCap(player, spell), uses + EquipmentEnchantments.mastery(player,spell.id,BindingVow.credits(player, spell)));
        if (next <= uses) return;
        progress.putInt(spell.id, next);
        book.put("mastery", progress);
        if (spell == Spell.CROSS_FANG && next >= spell.masteryGoal()) fullbringMastery(player, book);
        if (spell.disciplineMasteryRank(uses) != spell.disciplineMasteryRank(next)) {
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.maxmod.discipline.rank", spell.nameText(), spell.disciplineMasteryRank(next)), true);
        }
        sync(player);
    }

    static void passiveCredit(ServerPlayer player, Spell spell, int delta, boolean sendProgress) {
        if(HeavenlyRestriction.active(player)&&!HeavenlyRestriction.handles(spell))return;
        if(DimensionalGates.simulated(player))return;
        if (player.isCreative() || player.isSpectator() || TrainingDummy.practicing(player)) return;
        int uses = masteryCredits(player, spell);
        int next = Math.min(uses + EquipmentEnchantments.mastery(player,spell.id,delta), spell == Spell.CURSED_ENERGY ? CurseBalance.blackFlashCompletion() : spell.perfectedGoal());
        if (next <= uses) return;
        var book = data(player);
        var progress = book.getCompoundOrEmpty("mastery");
        progress.putInt(spell.id, next);
        book.put("mastery", progress);
        int rank = spell.disciplineMasteryRank(next);
        boolean advanced = rank > spell.disciplineMasteryRank(uses);
        if (advanced) player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.maxmod.discipline.rank", spell.nameText(), rank), true);
        if (advanced || sendProgress) sync(player);
    }

    private static void unlockFireTechniques(ServerPlayer player, CompoundTag book) {
        for (Spell spell : List.of(Spell.FIRE_PALM, Spell.FLAME_SHIELD, Spell.INFERNAL_MANIFESTATION)) {
            if (book.getBooleanOr(spell.id, false) || !FireProgression.qualifiesToLearn(player, spell)) continue;
            TechniqueFragments.earn(player,book,spell);
        }
    }

    static boolean awakenSaiyan(ServerPlayer player) {
        CompoundTag book = data(player);
        if (book.getBooleanOr("saiyan_awakened", false)) return false;
        book.putBoolean("saiyan_awakened", true);
        learn(player, Spell.SUPER_SAIYAN);
        return true;
    }

    static boolean fugaGranted(ServerPlayer player) {
        return data(player).getBooleanOr("fuga_command_unlock", false);
    }

    static void clearOrdinaryShrine(ServerPlayer player) {
        data(player).remove("shrine_domain_announced");
        if (!knows(player, Spell.SHRINE_DOMAIN)) {
            ClosedDomains.cancel(player, Spell.SHRINE_DOMAIN);
            forget(player, List.of(Spell.SHRINE_DOMAIN));
        }
    }

    /** Developer unlocks cover the separate physical discipline without changing the player's vow. */
    private static int unlockRestrictionTechniques(ServerPlayer player) {
        CompoundTag book = data(player);
        CompoundTag progress = book.getCompoundOrEmpty("mastery");
        int learned = 0;
        for (Spell spell : Spell.values()) {
            if (!HeavenlyRestriction.handles(spell)) continue;
            if (!book.getBooleanOr(spell.id, false)) learned++;
            book.putBoolean(spell.id, true);
            progress.putInt(spell.id, Math.max(progress.getIntOr(spell.id, 0), spell.perfectedGoal()));
        }
        book.put("mastery", progress);
        return learned;
    }

    static int unlockAll(ServerPlayer player) {
        var previouslyKnown = java.util.EnumSet.noneOf(Spell.class);
        for (Spell spell : Spell.values()) if (knows(player,spell)) previouslyKnown.add(spell);
        StarterQuest.developerUnlock(player);
        SlotProgression.developerUnlockAll(player);
        unlockRestrictionTechniques(player);
        // Restricted players can only unlock and use their own discipline.
        // Do not mutate their inactive ordinary progression or relic state.
        if (HeavenlyRestriction.active(player)) {
            sync(player);
            return countNewlyKnown(player,previouslyKnown);
        }
        AmonMastery.unlockAll(player);
        GumGumProgression.debugUnlock(player);
        HeianSupreme.debugUnlock(player);
        if(player.isCreative())TrueVastoLorde.debugUnlock(player);
        CompoundTag book = data(player);
        CompoundTag progress = book.getCompoundOrEmpty("mastery");
        book.putBoolean(Spell.INFINITE_VOID.id, true);
        book.putBoolean("shrine_domain_command_unlock", true);
        if (player.isCreative()) {
            book.putBoolean("developer_all_techniques",true);
            EyeMagic.debugUnlock(player);
            ExtrasData.get(player).putBoolean("black_flame", true);
        }
        if (EyeMagic.learned(player) && player.isCreative()) {
            for (Spell eye : new Spell[]{Spell.INTANGIBILITY, Spell.KAMUI, Spell.SUSANO_FORM, Spell.PHASE_DROP})
                progress.putInt(eye.id, eye.perfectedGoal());
        }
        for (Spell spell : Spell.values()) {
            if (!spell.unlockAllEligible() || spell.creativeOnly() && !player.isCreative()) continue;
            if (spell.fullbringRequirement() > fullbringStage(player) && !player.isCreative()) continue;
            if (!book.getBooleanOr(spell.id, false)) {
                book.putBoolean(spell.id, true);
            }
            progress.putInt(spell.id, spell.perfectedGoal());
        }
        book.putBoolean("fuga_command_unlock", true);
        progress.putInt(Spell.FUGA.id, Spell.FUGA.perfectedGoal());
        for(Spell shrine:new Spell[]{Spell.CLEAVE,Spell.DISMANTLE,Spell.SHRINE_DOMAIN})progress.putInt(shrine.id,shrine.perfectedGoal());
        for (Spell fire : List.of(Spell.FLAME_RESISTANCE, Spell.INFERNAL_HEART, Spell.BLACK_INFERNAL_MANIFESTATION)) {
            if (fire != Spell.BLACK_INFERNAL_MANIFESTATION || ElementalMagic.blackFlame(player))
                progress.putInt(fire.id, fire.perfectedGoal());
        }
        // Perfect all current non-retired technique masteries, including controller-gated
        // skills omitted by the ordinary unlock list. Djinn use their independent record.
        for (Spell spell : Spell.values()) {
            if (spell.retired() || spell.category == Spell.Category.CLASS || AmonEquipCycle.legacy(spell) || spell==Spell.DJINN_EQUIP_AMON) continue;
            progress.putInt(spell.id,Math.max(progress.getIntOr(spell.id,0),spell.perfectedGoal()));
        }
        book.put("mastery", progress);
        book.putBoolean("twin_anchor", true);
        SoulReaperAwakening.unlockForTesting(player);
        for(BankaiRelics.Kind kind:BankaiRelics.Kind.values())BankaiRelics.setMastery(player,kind,5);
        sync(player);
        return countNewlyKnown(player,previouslyKnown);
    }

    private static int countNewlyKnown(ServerPlayer player, java.util.EnumSet<Spell> previous) {
        int count=0;
        for (Spell spell : Spell.values()) if (!previous.contains(spell) && knows(player,spell)) count++;
        return count;
    }

    static boolean rebirthAwakened(ServerPlayer player) {
        return data(player).getBooleanOr("rebirth_awakened", false);
    }

    static void awakenRebirth(ServerPlayer player) {
        data(player).putBoolean("rebirth_awakened", true);
    }

    static void forget(ServerPlayer victim, List<Spell> stolen) {
        CompoundTag book = data(victim);
        for (Spell spell : stolen) {
            book.remove(spell.id);
            if (spell.category == Spell.Category.CLASS) {
                book.getCompoundOrEmpty("mastery").remove(spell.id);
                book.getCompoundOrEmpty("mastery_last").remove(spell.id);
            }
        }
        for (int preset = 0; preset < Spell.PRESET_COUNT; preset++) {
            CompoundTag slots = preset == 0 ? book : book.getCompoundOrEmpty("preset" + preset);
            for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
                String key = "slot" + slot;
                String id = slots.getStringOr(key, "");
                if (stolen.stream().anyMatch(spell -> spell.id.equals(id))) {
                    slots.remove(key);
                    slots.remove("alternate" + slot);
                }
            }
        }
        MagicCasting.prunePreset(victim);
        MagicCasting.cancelForgotten(victim, stolen);
        sync(victim);
    }

    static int fullbringStage(ServerPlayer player) {
        int stage = data(player).getIntOr("fullbring_stage", 0);
        return stage == 2 ? 3 : stage;
    }

    static void fullbringStage(ServerPlayer player, int stage) {
        CompoundTag book = data(player);
        int previous = book.getIntOr("fullbring_stage", 0);
        book.putInt("fullbring_stage", stage);
        if (stage == 5 && previous < 5) Dangai.migrate(player);
        for (Spell spell : Spell.values()) {
            int required = spell.fullbringRequirement();
            if (required > previous && required <= stage) book.putBoolean(spell.id, true);
        }
        fullbringMastery(player, book);
        sync(player);
    }

    private static void fullbringMastery(ServerPlayer player, CompoundTag book) {
        if (player.isCreative() || player.isSpectator() || !knows(player, Spell.MUGETSU) || !mugetsuSpent(player)) return;
        int stage = book.getIntOr("fullbring_stage", 0);
        Spell mugetsu = Spell.MUGETSU;
        int milestone = switch (stage) {
            case 3 -> mugetsu.masteryMilestone(0);
            case 4 -> mugetsu.masteryMilestone(mugetsu.masteryMilestone(0));
            case 5 -> rank(player, Spell.CROSS_FANG) >= 3 ? mugetsu.perfectedGoal() : mugetsu.masteryGoal();
            default -> 0;
        };
        CompoundTag progress = book.getCompoundOrEmpty("mastery");
        if (milestone > progress.getIntOr(mugetsu.id, 0)) {
            progress.putInt(mugetsu.id, milestone);
            book.put("mastery", progress);
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable(
                    "message.maxmod.discipline.rank", mugetsu.nameText(), mugetsu.disciplineMasteryRank(milestone)), true);
        }
    }

    static boolean mugetsuSpent(ServerPlayer player) {
        return player.getPersistentData().getBooleanOr(MUGETSU_SPENT, false);
    }

    static void spendMugetsu(ServerPlayer player) {
        player.getPersistentData().putBoolean(MUGETSU_SPENT, true);
    }

    static void rearmMugetsu(ServerPlayer player) {
        player.getPersistentData().remove(MUGETSU_SPENT);
        sync(player);
    }

    static boolean hasTwinAnchor(ServerPlayer player) {
        return data(player).getBooleanOr("twin_anchor", false);
    }

    static boolean noCooldowns(ServerPlayer player) {
        return player.isCreative() && data(player).getBooleanOr("creative_no_cooldowns", false);
    }

    static boolean toggleNoCooldowns(ServerPlayer player) {
        if (!player.isCreative()) return false;
        boolean enabled = !noCooldowns(player);
        data(player).putBoolean("creative_no_cooldowns", enabled);
        sync(player);
        return enabled;
    }

    static boolean unlockTwinAnchor(ServerPlayer player) {
        if (hasTwinAnchor(player)) return false;
        CompoundTag book = data(player);
        book.putBoolean("twin_anchor", true);
        book.putBoolean(Spell.BLACK_WHIP.id, true);
        sync(player);
        return true;
    }

    static void cloneLifeState(PlayerEvent.Clone event) {
        if (event.isWasDeath() && event.getOriginal() instanceof ServerPlayer original) {
            MagicCasting.clearLife(original);
            if(event.getEntity() instanceof ServerPlayer replacement)FormRecovery.copyAfterDeath(original,replacement);
        }
        if (event.isWasDeath() && event.getEntity() instanceof ServerPlayer player) Dangai.clearAfterDeath(player);
        if (event.isWasDeath() && event.getEntity() instanceof ServerPlayer player) FireProgression.resetHeat(player);
        event.getEntity().getPersistentData().putBoolean(MUGETSU_SPENT,
                !event.isWasDeath() && event.getOriginal().getPersistentData().getBooleanOr(MUGETSU_SPENT, false));
    }

    static Spell bound(ServerPlayer player, int slot) {
        if(slot==Spell.SLOT_COUNT)return CombatControls.selected(player);
        if (slot < 0 || slot >= Spell.SLOT_COUNT || !SlotProgression.abilityUnlocked(player,slot) || BindingVow.locked(player, slot)) return null;
        CompoundTag book = data(player);
        String id = bindings(player,book).getStringOr("slot" + slot, "");
        for (Spell spell : Spell.values()) {
            if (spell.id.equals(id) && !spell.advancedDodge() && knows(player, spell)
                    && (!spell.creativeOnly() || player.isCreative())) return spell;
        }
        return null;
    }

    static boolean presetContains(ServerPlayer player,Spell... spells){
        var slots=bindings(player,data(player));
        for(int i=0;i<Spell.SLOT_COUNT;i++)if(SlotProgression.abilityUnlocked(player,i)&&!BindingVow.locked(player,i)){
            String id=slots.getStringOr("slot"+i,"");for(Spell spell:spells)if(knows(player,spell)&&spell.id.equals(id))return true;
        }
        return false;
    }
    static boolean equipped(ServerPlayer player, Spell spell) {
        if (!knows(player, spell)) return false;
        if(spell.movementDash()&&CombatControls.selected(player)==spell)return true;
        var slots = bindings(player,data(player));
        for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
            if (SlotProgression.abilityUnlocked(player,slot)&&!BindingVow.locked(player, slot) && slots.getStringOr("slot" + slot, "").equals(spell.id)) return true;
        }
        return false;
    }

    static boolean alternate(ServerPlayer player, int slot) {
        if(slot==Spell.SLOT_COUNT)return CombatControls.alternate(player);
        Spell spell = bound(player, slot);
        return bindings(player,data(player)).getBooleanOr("alternate" + slot, false) && canBind(player, spell, true);
    }

    static boolean alternateEquipped(ServerPlayer player, Spell spell) {
        if(spell!=null&&CombatControls.selected(player)==spell&&CombatControls.alternate(player))return true;
        for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
            if (bound(player, slot) == spell && alternate(player, slot)) return true;
        }
        return false;
    }

    static boolean standardEquipped(ServerPlayer player, Spell spell) {
        if(spell!=null&&CombatControls.selected(player)==spell&&!CombatControls.alternate(player))return true;
        for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
            if (bound(player, slot) == spell && !alternate(player, slot)) return true;
        }
        return false;
    }

    static CompoundTag savedLoadouts(ServerPlayer player) {
        var book = data(player);
        String key=HeavenlyRestriction.loadoutKey(HeavenlyRestriction.active(player));
        var store = book.getCompoundOrEmpty(key);
        book.put(key, store);
        return store;
    }

    static CompoundTag snapshotLoadout(ServerPlayer player, boolean includePassives) {
        var current = bindings(player,data(player));
        var copy = new CompoundTag();
        for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
            String id = current.getStringOr("slot" + slot, "");
            if (id.equals(Spell.HR_BURST_STEP.id)) continue;
            if (!id.isEmpty()) copy.putString("slot" + slot, id);
            if (current.getBooleanOr("alternate" + slot, false)) copy.putBoolean("alternate" + slot, true);
        }
        if (includePassives) {
            var passives = new CompoundTag();
            for (Spell spell : Spell.values()) if (spell.toggleablePassive() && knows(player, spell))
                passives.putBoolean(spell.id, passiveEnabled(player, spell));
            copy.put("passives", passives);
        }
        return copy;
    }

    static int unavailableLoadoutSlots(ServerPlayer player, List<MatrixLoadouts.Slot> slots) {
        var current = bindings(player,data(player));
        var seen = new java.util.HashSet<MatrixLoadouts.Slot>();
        int unavailable = 0;
        for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
            var entry = slots.get(slot);
            var spell = entry.spell();
            boolean alternate = entry.alternate();
            boolean occupied = !entry.technique().isEmpty();
            boolean changesSlot = !entry.technique().equals(current.getStringOr("slot" + slot, ""))
                    || alternate != current.getBooleanOr("alternate" + slot, false);
            if ((changesSlot && BindingVow.locked(player, slot))
                    || occupied && (!SlotProgression.abilityUnlocked(player,slot)||!canBind(player, spell, alternate) || spell.advancedDodge() || !seen.add(entry)))
                unavailable |= 1 << slot;
        }
        return unavailable;
    }

    static boolean validLoadoutPassives(ServerPlayer player, CompoundTag passives) {
        int recognized = 0;
        for (Spell spell : Spell.values()) {
            if (!passives.contains(spell.id)) continue;
            if (!spell.toggleablePassive() || !knows(player, spell)) return false;
            recognized++;
        }
        return recognized == passives.size();
    }

    static boolean applyLoadout(ServerPlayer player, List<MatrixLoadouts.Slot> slots, CompoundTag passives) {
        if (!player.isAlive() || player.isSpectator() || TemporalMagic.locked(player)
                || slots.size() != Spell.SLOT_COUNT || unavailableLoadoutSlots(player, slots) != 0
                || !validLoadoutPassives(player, passives)) return false;
        var bindings = bindings(player,data(player));
        for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
            var entry = slots.get(slot);
            if (entry.technique().isEmpty()) bindings.remove("slot" + slot);
            else bindings.putString("slot" + slot, entry.technique());
            if (entry.alternate()) bindings.putBoolean("alternate" + slot, true);
            else bindings.remove("alternate" + slot);
        }
        if (!passives.isEmpty()) {
            var book = data(player);
            var disabled = book.getCompoundOrEmpty("disabled_passives");
            for (Spell spell : Spell.values()) {
                if (!passives.contains(spell.id)) continue;
                if (passives.getBooleanOr(spell.id, true)) disabled.remove(spell.id);
                else {
                    disabled.putBoolean(spell.id, true);
                    if (spell == Spell.LOCK_ON) TargetLock.clear(player);
                }
            }
            book.put("disabled_passives", disabled);
        }
        MagicCasting.prunePreset(player);
        sync(player);
        return true;
    }

    static boolean canBind(ServerPlayer player, Spell spell, boolean alternate) {
        if(alternate&&spell==Spell.FLOWING_RED_SCALES&&spell.disciplineMasteryRank(masteryCredits(player,spell))<5)return false;
        if(alternate&&spell==Spell.REVERSAL_RED&&spell.disciplineMasteryRank(masteryCredits(player,spell))<5)return false;
        if (alternate && spell == Spell.CENTIPEDE) return false;
        if(alternate&&spell==Spell.AMOL_AL_BADOR_SAIQA&&spell.disciplineMasteryRank(masteryCredits(player,spell))<5)return false;
        return spell != null && !spell.passive() && knows(player, spell)
                && (!spell.creativeOnly() || player.isCreative())
                && (!alternate || spell == Spell.INFERNAL_MANIFESTATION && ElementalMagic.blackFlame(player) || spell != Spell.INFERNAL_MANIFESTATION && AlternateCast.forSpell(spell) != null
                        && (spell == Spell.HEILIG_BOGEN || AlternateCast.kaguneStanceOrTrap(spell) || rank(player, spell) >= 3)
                        && (!spell.blackFlameAlternate() || spell == Spell.FIREBALL || ElementalMagic.blackFlame(player)));
    }

    static void bindStarterIfEmpty(ServerPlayer player,Spell starter){
        if(equipped(player,starter))return;
        var stored=bindings(player,data(player));
        for(int slot=0;slot<Spell.SLOT_COUNT;slot++)if(stored.getStringOr("slot"+slot,"") .isEmpty()&&SlotProgression.abilityUnlocked(player,slot)&&!BindingVow.locked(player,slot)){bind(player,slot,starter.ordinal());return;}
    }

    static void bind(ServerPlayer player, int slot, int index) {
        bind(player, slot, index, false);
    }

    static void bind(ServerPlayer player, int slot, int index, boolean alternate) {
        if (slot < 0 || slot >= Spell.SLOT_COUNT || !player.isAlive() || player.isSpectator()
                || TemporalMagic.locked(player) || !SlotProgression.abilityUnlocked(player,slot) || BindingVow.locked(player, slot)) return;
        Spell spell = Spell.byIndex(index);
        if (index != -1 && (!canBind(player, spell, alternate)||spell.advancedDodge())) return;
        CompoundTag book = data(player);
        CompoundTag bindings = bindings(player,book);
        String current = bindings.getStringOr("slot" + slot, "");
        if (index == -1) {
            if (current.isEmpty()) return;
            bindings.remove("slot" + slot);
            bindings.remove("alternate" + slot);
        } else {
            if (current.equals(spell.id) && bindings.getBooleanOr("alternate" + slot, false) == alternate) return;
            for (int other = 0; other < Spell.SLOT_COUNT; other++) {
                if (other != slot && BindingVow.locked(player, other)
                        && bindings.getStringOr("slot" + other, "").equals(spell.id)
                        && bindings.getBooleanOr("alternate" + other, false) == alternate) return;
            }
            for (int other = 0; other < Spell.SLOT_COUNT; other++) {
                String key = "slot" + other;
                if (bindings.getStringOr(key, "").equals(spell.id)
                        && bindings.getBooleanOr("alternate" + other, false) == alternate) {
                    bindings.remove(key);
                    bindings.remove("alternate" + other);
                }
            }
            bindings.putString("slot" + slot, spell.id);
            bindings.putBoolean("alternate" + slot, alternate);
        }
        MagicCasting.prunePreset(player);
        sync(player);
    }

    private static CompoundTag bindingBank(ServerPlayer player,CompoundTag book){
        if(!HeavenlyRestriction.active(player))return book;
        var bank=book.getCompoundOrEmpty("hr_bindings");book.put("hr_bindings",bank);return bank;
    }
    private static CompoundTag bindings(ServerPlayer player,CompoundTag book) {
        book=bindingBank(player,book);
        int preset = activePreset(book);
        if (preset == 0) return book;
        String key = "preset" + preset;
        CompoundTag slots = book.getCompoundOrEmpty(key);
        book.put(key, slots);
        return slots;
    }

    private static int activePreset(CompoundTag book) {
        int preset = book.getIntOr("active_preset", 0);
        return preset > 0 && preset < Spell.PRESET_COUNT ? preset : 0;
    }

    static void activate(ServerPlayer player, int preset) {
        if (preset < 0 || preset >= Spell.PRESET_COUNT || !player.isAlive() || player.isSpectator()
                || TemporalMagic.locked(player)) return;
        CompoundTag book = data(player);
        var bank=bindingBank(player,book);
        if (activePreset(bank) == preset) return;
        bank.putInt("active_preset", preset);
        MagicCasting.prunePreset(player);
        sync(player);
    }

    static void sync(ServerPlayer player) {
        AmonEquipCycle.migrate(player,data(player));
        if(HeavenlyRestriction.active(player))HeavenlyRestriction.enforce(player);
        HeianSupreme.sync(player);
        PacketDistributor.sendToPlayer(player, new MagicNetwork.CooldownClock(new int[]{
                Spell.INFINITE_VOID.ordinal(), domainCooldownRemaining(player, Spell.INFINITE_VOID),
                Spell.SHRINE_DOMAIN.ordinal(), domainCooldownRemaining(player, Spell.SHRINE_DOMAIN)}));
        var activeForm=FormRuntime.active(player);
        var formClocks=new it.unimi.dsi.fastutil.ints.IntArrayList();
        for(Spell form:Spell.values())if(FormRecovery.managed(form)){
            boolean active=activeForm!=null&&(activeForm.spell()==form||FireProgression.isForm(activeForm.spell())&&FireProgression.isForm(form));
            formClocks.add(form.ordinal());formClocks.add(form==Spell.DJINN_EQUIP_AMON?AmonCombat.remaining(player,form):active?0:FormRecovery.remaining(player,form));
        }
        PacketDistributor.sendToPlayer(player,new MagicNetwork.CooldownClock(formClocks.toIntArray()));
        for (Spell form : new Spell[]{Spell.SUSANO_FORM, Spell.VOLLSTANDIG,Spell.SPEED_BARRAGE})
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                    new MagicNetwork.FormColor(form.ordinal(), FormColors.get(player, form)));
        CompoundTag book = data(player);
        if(HeavenlyRestriction.active(player)){
            HeavenlyRestriction.unlock(player,book);
            HeavenlyPhysiology.refresh(player);
        }
        else {
        TechniqueFragments.restoreEarned(player,book);
        GumGumProgression.refresh(player);
        EyeMagic.updateUnlocks(player, book);
        unlockFireTechniques(player, book);
        WindProgression.unlockAutomatic(player, book);
        IceMagic.unlock(player,book);
        SpatialMagic.unlock(player,book);
        Speedster.unlock(player,book);
        OriginPath.rewardQuests(player,book);
        WaterProgression.unlockPassives(player, book);
        EarthProgression.unlockPassive(player, book);
        StaticCharge.unlock(player, book);
        BloodVitality.unlock(player, book);
        if (!book.getBooleanOr(Spell.REFINED_KAGUNE.id, false) && knows(player, Spell.CENTIPEDE)
                && WaterProgression.rank(player, Spell.CENTIPEDE) == 5) {
            book.putBoolean(Spell.REFINED_KAGUNE.id, true);
            player.sendSystemMessage(net.minecraft.network.chat.Component.translatable("message.maxmod.learned",
                    Spell.REFINED_KAGUNE.nameText()), true);
        }
        Ransotengai.unlock(player, book);
        QuincyMagic.unlock(player, book);
        ClosedDomains.unlock(player, book);
        if (knows(player, Spell.CURSED_ENERGY) && knows(player, Spell.BLUE)
                && knows(player, Spell.REVERSE_CURSED_TECHNIQUE)
                && WaterProgression.rank(player, Spell.BLUE) >= 2
                && WaterProgression.rank(player, Spell.REVERSE_CURSED_TECHNIQUE) >= 3) {
            if (!book.getBooleanOr(Spell.REVERSAL_RED.id, false)) {
                TechniqueFragments.earn(player,book,Spell.REVERSAL_RED);
            }
        }
        if (!book.getBooleanOr(Spell.HOLLOW_PURPLE.id,false)
                && knows(player,Spell.BLUE) && knows(player,Spell.REVERSAL_RED)
                && Spell.BLUE.disciplineMasteryRank(masteryCredits(player,Spell.BLUE))>=5
                && Spell.REVERSAL_RED.disciplineMasteryRank(masteryCredits(player,Spell.REVERSAL_RED))>=5){
            TechniqueFragments.earn(player,book,Spell.HOLLOW_PURPLE);
        }
        if (!book.getBooleanOr(Spell.LIGHTNING_CLOAK.id, false) && WaterProgression.rank(player, Spell.LIGHTNING_FIST) >= 3) {
            TechniqueFragments.earn(player,book,Spell.LIGHTNING_CLOAK);
        }
        KiProgression.sync(player);
        }
        BitSet learned = new BitSet(Spell.values().length);
        BitSet enabledPassives = new BitSet(Spell.values().length);
        int[] mastery = new int[Spell.values().length];
        CompoundTag progress = book.getCompoundOrEmpty("mastery");
        for (Spell spell : Spell.values()) {
            if (knows(player, spell) && (!spell.creativeOnly() || player.isCreative())) {
                learned.set(spell.ordinal());
                if (passiveEnabled(player, spell)) enabledPassives.set(spell.ordinal());
                mastery[spell.ordinal()] = Math.clamp(FireProgression.isForm(spell) || spell.djinn() ? masteryCredits(player, spell)
                        : progress.getIntOr(spell.id, 0), 0, spell.perfectedGoal());
            }
        }
        SlotProgression.updateAbilities(player,learned);
        Spell favored = BindingVow.favored(player);
        VowKind vow = BindingVow.kind(player);
        int[] slots = new int[Spell.SLOT_COUNT];
        int alternates = 0;
        for (int i = 0; i < slots.length; i++) {
            Spell spell = bound(player, i);
            slots[i] = spell == null ? -1 : spell.ordinal();
            if (alternate(player, i)) alternates |= 1 << i;
        }
        PacketDistributor.sendToPlayer(player, new MagicNetwork.Book(learned, slots, mugetsuSpent(player), hasTwinAnchor(player),
                activePreset(bindingBank(player,book)), noCooldowns(player), mastery, fullbringStage(player) == 1, alternates,
                ClassProgress.selected(player) == null ? -1 : ClassProgress.selected(player).ordinal(),
                ClassProgress.level(player), ClassProgress.xp(player), favored == null ? -1 : favored.ordinal(), vow == null ? -1 : vow.ordinal(),
                "", "", trialMask(player), RitualDiscovery.discoveries(player),
                DisciplineStages.snapshot(player, book), enabledPassives, Dangai.hudTicks(player), Dangai.restorationPending(player)));
        CombatControls.sync(player);
        Speedster.syncRecovery(player);
        AmonCombat.syncRecovery(player);
        AmonEquipCycle.sync(player);
        Speedster.syncVisual(player);
        SpatialMagic.syncRecovery(player);
        OriginPath.sync(player);
        MatrixRecords.progression(player, learned, mastery);
        FireProgression.sync(player);
        BloodVitality.sync(player);
        PacketDistributor.sendToPlayer(player, new MagicNetwork.WaterStatus(WaterProgression.stage(player)));
        EyeMagic.sync(player);
        VampireMagic.sync(player);
        GumGumProgression.sync(player);
    }

    static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CompoundTag book = data(player);
            StarterQuest.login(player,book);
            if (book.getIntOr("progression_version", 0) < 1) {
                // Existing credits already use the M1–M4 thresholds. M5 extends that scale.
                book.putInt("progression_version", 1);
            }
            migrateRemovedTechnique(book);
            migrateFullbring(book);
            migrateKagune(book);
            BindingVow.retireFullbringSwordVows(player);
            QuincyMagic.migrate(player);
            BankaiRelics.recoverLogin(player);
            EyeMagic.restoreFlight(player);
            migrateSenbonzakura(player, book);
            migrateFlameResistance(book);
            for (Spell milestone : List.of(Spell.FIREBALL, Spell.WATER_BULLETS, Spell.FIRE_PALM, Spell.STEAM_BEAM))
                if (knows(player, milestone)) DisciplineProgression.learned(player, milestone);
            if (mugetsuSpent(player)) Fullbring.sealAfterMugetsu(player);
            Dangai.migrate(player);
            fullbringMastery(player, book);
            VampireMagic.recoverLogin(player);
            PlayerCurse.reconcile(player);
            CurtainVeils.sync(player);
            VampireMagic.sync(player);
            sync(player);
            MatrixRecords.login(player);
        }
    }

    private static void migrateSenbonzakura(ServerPlayer player, CompoundTag book) {
        if (!book.getBooleanOr(Spell.SENBONZAKURA_KAGEYOSHI.id, false)) return;
        if (!book.getBooleanOr("senbonzakura_medallion_migrated", false)) {
            var relic = BankaiRelics.item(BankaiRelics.Kind.SENBONZAKURA);
            MatrixStorage.reward(player,relic);
            book.putBoolean("senbonzakura_medallion_migrated", true);
        }
        book.remove(Spell.SENBONZAKURA_KAGEYOSHI.id);
        MagicCasting.prunePreset(player);
    }

    private static void migrateFlameResistance(CompoundTag book) {
        if (book.getBooleanOr("flame_resistance_exposure_v1", false)) return;
        var mastery = book.getCompoundOrEmpty("mastery");
        String id = Spell.FLAME_RESISTANCE.id;
        int legacy = mastery.getIntOr(id, 0);
        if (legacy > 0) {
            int[] credits = {0, 15, 50, 120, 250};
            int[] exposure = {0, 2400, 6000, 18000, 36000};
            int index = 0;
            while (index < 4 && legacy >= credits[index + 1]) index++;
            int ticks = exposure[index];
            if (index < 4) ticks += (legacy - credits[index]) * (exposure[index + 1] - ticks) / (credits[index + 1] - credits[index]);
            mastery.putInt(id, ticks);
            book.put("mastery", mastery);
        }
        book.putBoolean("flame_resistance_exposure_v1", true);
    }

    static void migrateRemovedTechnique(CompoundTag book) {
        if (book.getIntOr("progression_version", 0) >= 3) return;
        var retired = java.util.Set.of("steal", Spell.NEGACION.id, Spell.RESURRECCION.id);
        for (String id : retired) {
            book.remove(id);
            book.getCompoundOrEmpty("mastery").remove(id);
            book.getCompoundOrEmpty("mastery_last").remove(id);
            book.getCompoundOrEmpty("disabled_passives").remove(id);
        }
        book.remove("hollow_pressure");
        for (int preset = 0; preset < Spell.PRESET_COUNT; preset++) {
            CompoundTag slots = preset == 0 ? book : book.getCompoundOrEmpty("preset" + preset);
            removeRetiredBindings(slots, retired);
        }
        var loadouts = book.getCompoundOrEmpty("matrix_loadouts");
        for (String key : loadouts.keySet()) removeRetiredBindings(loadouts.getCompoundOrEmpty(key), retired);
        book.putInt("progression_version", 3);
    }

    private static void migrateKagune(CompoundTag book) {
        if (book.getBooleanOr("kagune_sanity_migrated", false)) return;
        migrateCentipedeBindings(book);
        for (int preset = 1; preset < Spell.PRESET_COUNT; preset++)
            migrateCentipedeBindings(book.getCompoundOrEmpty("preset" + preset));
        var loadouts = book.getCompoundOrEmpty("matrix_loadouts");
        for (String key : loadouts.keySet()) migrateCentipedeBindings(loadouts.getCompoundOrEmpty(key));
        book.putBoolean("kagune_sanity_migrated", true);
    }

    private static void migrateCentipedeBindings(CompoundTag slots) {
        boolean standard = false;
        for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
            if (Spell.CENTIPEDE.id.equals(slots.getStringOr("slot" + slot, ""))
                    && !slots.getBooleanOr("alternate" + slot, false)) standard = true;
        }
        for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
            String key = "slot" + slot;
            String variant = "alternate" + slot;
            if (!Spell.CENTIPEDE.id.equals(slots.getStringOr(key, "")) || !slots.getBooleanOr(variant, false)) continue;
            slots.remove(variant);
            if (standard) slots.remove(key);
            standard = true;
        }
    }

    private static void removeRetiredBindings(CompoundTag slots, java.util.Set<String> retired) {
        for (int slot = 0; slot < Spell.SLOT_COUNT; slot++) {
            if (!retired.contains(slots.getStringOr("slot" + slot, ""))) continue;
            slots.remove("slot" + slot);
            slots.remove("alternate" + slot);
        }
    }

    static void migrateFullbring(CompoundTag book) {
        if (!book.getBooleanOr("fullbring_sword_visual_migrated", false)) {
            var retired = java.util.Set.of(Spell.SPIRITUAL_BLADE.id, Spell.ENERGY_INFUSION.id);
            for (String id : retired) book.remove(id);
            for (int preset = 0; preset < Spell.PRESET_COUNT; preset++) {
                var slots = preset == 0 ? book : book.getCompoundOrEmpty("preset" + preset);
                removeRetiredBindings(slots, retired);
            }
            var loadouts = book.getCompoundOrEmpty("matrix_loadouts");
            for (String key : loadouts.keySet()) removeRetiredBindings(loadouts.getCompoundOrEmpty(key), retired);
            book.putBoolean("fullbring_sword_visual_migrated", true);
        }
        if (book.getIntOr("fullbring_stage", 0) == 2) {
            book.putInt("fullbring_stage", 3);
            book.putBoolean(Spell.BRINGER_LIGHT.id, true);
        }
        int stage=book.getIntOr("fullbring_stage",0);
        // Re-enable the old guard ID and unlock earlier techniques without resetting prior mastery or bindings.
        if(stage>=3){book.putBoolean(Spell.BRINGER_LIGHT.id,true);book.putBoolean(Spell.BADGE_GUARD.id,true);book.putBoolean(Spell.CRESCENT_FANG.id,true);}
        if(stage>=4){book.putBoolean(Spell.FULLBRING_CLAD.id,true);book.putBoolean(Spell.BRINGER_KICK.id,true);book.putBoolean(Spell.CROSS_FANG.id,true);}
        if(stage>=5){book.putBoolean(Spell.FULLBRING_MANTLE.id,true);book.putBoolean(Spell.CROSS_FANG.id,true);book.putBoolean(Spell.FULLBRING_GETSUGA.id,true);book.putBoolean(Spell.ENERGY_BARRAGE.id,true);
            if(!book.getBooleanOr("fullbring_barrage_migrated",false)){var mastery=book.getCompoundOrEmpty("mastery");mastery.putInt(Spell.ENERGY_BARRAGE.id,Math.max(mastery.getIntOr(Spell.ENERGY_BARRAGE.id,0),mastery.getIntOr(Spell.CROSS_FANG.id,0)));book.put("mastery",mastery);book.putBoolean("fullbring_barrage_migrated",true);}}
    }

    static void respawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            VampireMagic.sync(player);
            MagicCasting.syncRespawn(player);
            CurtainVeils.sync(player);
            sync(player);
        }
    }
}
