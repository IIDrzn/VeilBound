package dev.maxmod;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

final class EarthProgression {
    private EarthProgression() {}

    static void unlockPassive(ServerPlayer player, net.minecraft.nbt.CompoundTag book) {
        long mastered = java.util.Arrays.stream(Spell.values()).filter(spell -> spell.school() == Spell.School.EARTH
                && !spell.passive() && spell != Spell.SUMMON_SWORDS && usesRanks(spell) && WaterProgression.rank(player, spell) >= 2).count();
        unlock(player, book, Spell.GEOLOGICAL_AFFINITY, mastered >= 3);
        unlock(player, book, Spell.STONE_SKIN, mastered >= 5);
        if (!book.getBooleanOr(Spell.MINERAL_AFFINITY.id, false)
                && WaterProgression.rank(player, Spell.ORE_EXTRACT) >= 3
                && WaterProgression.rank(player, Spell.ORE_SMELT) >= 2) {
            book.putBoolean(Spell.MINERAL_AFFINITY.id, true);
            player.sendSystemMessage(Component.translatable("message.maxmod.learned", Spell.MINERAL_AFFINITY.nameText()), true);
        }
    }

    private static void unlock(ServerPlayer player, net.minecraft.nbt.CompoundTag book, Spell spell, boolean eligible) {
        if (!eligible || book.getBooleanOr(spell.id, false)) return;
        book.putBoolean(spell.id, true);
        player.sendSystemMessage(Component.translatable("message.maxmod.learned", spell.nameText()), true);
    }

    static void defend(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.onGround() || CurtainVeils.noMagic(player)) return;
        var source = event.getSource();
        if (!source.is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE)
                && !source.is(net.minecraft.world.damagesource.DamageTypes.MOB_ATTACK)
                && !source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)) return;
        if (!EarthMaterials.valid(player, net.minecraft.core.BlockPos.containing(player.position().add(0, -.15, 0)))) return;
        int rank = WaterProgression.rank(player, Spell.STONE_SKIN);
        if (rank == 0) return;
        event.setAmount(event.getAmount() * (1 - .04f * rank));
        Spellbook.practice(player, Spell.STONE_SKIN);
    }

    static void mined(net.neoforged.neoforge.event.level.BlockDropsEvent event) {
        if (!(event.getBreaker() instanceof ServerPlayer player) || event.getDrops().isEmpty()
                || !event.getTool().is(net.minecraft.tags.ItemTags.PICKAXES)
                || !ElementalMagic.supportedOre(event.getState(), 4)) return;
        practiceMineral(player);
    }

    static void practiceMineral(ServerPlayer player) {
        if (Spellbook.knows(player, Spell.MINERAL_AFFINITY)) Spellbook.practice(player, Spell.MINERAL_AFFINITY);
    }

    static boolean usesRanks(Spell spell) {
        return switch (spell) {
            case MINERAL_AFFINITY, GEOLOGICAL_AFFINITY, STONE_SKIN, SUMMON_SWORDS, MUD_WALL, STONE_WALK, ROCK_THROW, EARTH_CARVE, EARTH_PRISON, ORE_EXTRACT, ORE_SMELT,
                    LAVA_SUMMON, LAVA_WALKER, LAVA_THROW, LAVA_CARVE, LAVA_PRISON, FLOOR_IS_LAVA -> true;
            default -> false;
        };
    }

    static Component missing(ServerPlayer player, Spell spell) {
        return switch (spell) {
            case SUMMON_SWORDS -> Spellbook.knows(player, Spell.MINERAL_AFFINITY) ? null : Component.literal("Unlock Mineral Affinity first.");
            case LAVA_SUMMON -> advancement(player, "nether/root") ? null : text("nether");
            case FLOOR_IS_LAVA -> mastered(player) >= 5 ? null
                    : Component.literal("Reach M3 in five Earth or Lava techniques.");
            default -> null;
        };
    }

    private static long mastered(ServerPlayer player) {
        return java.util.Arrays.stream(Spell.values())
                .filter(spell -> spell != Spell.FLOOR_IS_LAVA && !spell.passive() && spell != Spell.SUMMON_SWORDS && usesRanks(spell))
                .filter(spell -> Spellbook.knows(player, spell)
                        && spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell)) >= 3)
                .count();
    }

    private static boolean advancement(ServerPlayer player, String id) {
        var advancement = player.level().getServer().getAdvancements().get(Identifier.withDefaultNamespace(id));
        return advancement != null && player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    private static Component text(String id) {
        return Component.translatable("message.maxmod.earth." + id);
    }
}
