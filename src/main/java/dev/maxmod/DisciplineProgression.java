package dev.maxmod;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Blocks;

final class DisciplineProgression {
    private DisciplineProgression() {}

    static boolean controlsFirePalm(ServerPlayer player) {
        return Spellbook.masteryCredits(player, Spell.FIRE_PALM) >= 50;
    }

    static void learned(ServerPlayer player, Spell spell) {
        if (player.isCreative()) return;
        String milestone = switch (spell) {
            case FIREBALL -> "fire";
            case WATER_BULLETS -> "water";
            case FIRE_PALM -> "fire_palm";
            case INFERNAL_MANIFESTATION -> "infernal_manifestation";
            case BLACK_FLAME_ATTUNEMENT -> "black_flame";
            case STEAM_BEAM -> "steam";
            default -> null;
        };
        if (milestone == null) return;
        var manager = player.level().getServer().getAdvancements();
        var root = manager.get(MaxMod.id("disciplines/start"));
        if (root != null) player.getAdvancements().award(root, "learn");
        var advancement = manager.get(MaxMod.id("disciplines/" + milestone));
        if (advancement != null) player.getAdvancements().award(advancement, "learn");
    }

    static Component missing(ServerPlayer player, Spell spell) {
        if (player.isCreative() || Spellbook.knows(player, spell)) return null;
        if ((spell == Spell.DIVINE_KI || spell == Spell.SUPER_SAIYAN_ROSE || DivineCombat.divine(spell)) && !KiProgression.divineGuidanceAuthorized(player)) return Component.literal("Requires Shenron’s Divine Guidance wish");
        if ((spell == Spell.FLASH_STEP || spell == Spell.HAINAWA || spell == Spell.DANKU) && !SoulReaperTraining.complete(player))
            return Component.translatable("message.maxmod.soul_reaper.training.fragment");
        Component water = WaterProgression.missing(player, spell);
        if (water != null) return water;
        Component wind = WindProgression.missing(player, spell);
        if (wind != null) return wind;
        var result = Component.empty();
        boolean first = true;
        var technique = TechniqueProgression.forSpell(spell);
        if (spell == Spell.INFERNAL_MANIFESTATION && FireProgression.mastered(player, 3) < 5)
            return Component.translatable("message.maxmod.fire.manifestation_mastery");
        for (var requirement : technique.requirements()) {
            if (meets(player, requirement)) continue;
            if (!first) result.append(" · ");
            var previous = requirement.spell();
            result.append(Spellbook.knows(player, previous)
                    ? Component.translatable("message.maxmod.discipline.practice", previous.nameText(),
                            Spellbook.masteryCredits(player, previous), requirement.credits())
                    : requirement.credits() == 0 ? Component.translatable("message.maxmod.discipline.learn", previous.nameText()) : Component.translatable("message.maxmod.discipline.learn_first", previous.nameText(), requirement.credits()));
            first = false;
        }
        if (!technique.alternatives().isEmpty() && technique.alternatives().stream().noneMatch(req -> meets(player, req))) {
            if (!first) result.append(" · ");
            var choices = Component.empty();
            for (var requirement : technique.alternatives()) {
                if (!choices.getSiblings().isEmpty()) choices.append(Component.translatable("message.maxmod.discipline.or"));
                choices.append(requirement.spell().nameText());
                if (requirement.credits() > 0) choices.append(" (" + requirement.credits() + ")");
            }
            result.append(Component.translatable("message.maxmod.discipline.one_of", choices));
            first = false;
        }
        if(spell==Spell.GRAVITY_SOVEREIGN){
            var missing=GravityShrine.requirement(player);
            if(missing!=null){if(!first)result.append(" · ");result.append(missing);first=false;}
            if(!Spellbook.hasClaimedTrial(player,TrialSite.GRAVITY_SHRINE)){
                if(!first)result.append(" · ");result.append("Complete Gravity Shrine Trial");first=false;
            }
        }
        if(spell==Spell.LEGENDARY_SUPER_SAIYAN&&!Spellbook.hasClaimedTrial(player,TrialSite.LEGENDARY_CRATER)){
            if(!first)result.append(" · ");
            result.append("Complete Legendary Crater");first=false;
        }
        if (spell == Spell.TIDAL_WAVE && !Spellbook.hasClaimedTrial(player, TrialSite.TIDEVAULT)) {
            if (!first) result.append(" · ");
            result.append(Component.translatable("message.maxmod.water.tidevault"));
            first = false;
        }
        Component earth = EarthProgression.missing(player, spell);
        if (earth != null) {
            if (!first) result.append(" · ");
            result.append(earth);
            first = false;
        }
        return first ? null : result;
    }

    private static boolean meets(ServerPlayer player, TechniqueProgression.Requirement requirement) {
        return Spellbook.knows(player, requirement.spell()) && Spellbook.masteryCredits(player, requirement.spell()) >= requirement.credits();
    }
}
