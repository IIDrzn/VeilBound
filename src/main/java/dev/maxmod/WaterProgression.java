package dev.maxmod;

import java.util.EnumSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.FluidTags;

final class WaterProgression {
    private static final EnumSet<Spell> CORE = EnumSet.of(Spell.WATER_BULLETS, Spell.WATERLUNG,
            Spell.WATER_SUMMON, Spell.WATER_WALKING, Spell.WATER_PILLAR, Spell.WATER_TENTACLES,
            Spell.WATER_PRISON, Spell.TIDAL_WAVE);

    private WaterProgression() {}

    static void unlockPassives(ServerPlayer player, CompoundTag book) {
        unlock(player, book, Spell.WATER_VAPOR, mastered(player, 2) >= 5);
        unlock(player, book, Spell.STEAM_ENGINE, mastered(player, 3) >= 5 && rank(player, Spell.FIREBALL) >= 2);
        unlock(player, book, Spell.OCEANIC_COLLAPSE, Spellbook.knows(player, Spell.PRIMORDIAL_TIDE));
        boolean steam = Spellbook.knows(player, Spell.STEAM_ENGINE);
        unlock(player, book, Spell.STEAM_SPLIT, steam && rank(player, Spell.STEAM_BEAM) >= 2);
        unlock(player, book, Spell.PRESSURE_RELEASE, steam && rank(player, Spell.STEAM_SPLIT) >= 3);
    }

    private static void unlock(ServerPlayer player, CompoundTag book, Spell spell, boolean eligible) {
        if (!eligible || book.getBooleanOr(spell.id, false)) return;
        book.putBoolean(spell.id, true);
        player.sendSystemMessage(Component.translatable("message.maxmod.learned", spell.nameText()), true);
    }

    static int mastered(ServerPlayer player, int threshold) {
        return (int) CORE.stream().filter(spell -> rank(player, spell) >= threshold).count();
    }

    static int rank(ServerPlayer player, Spell spell) {
        return Spellbook.knows(player, spell) ? spell.disciplineMasteryRank(Spellbook.masteryCredits(player, spell)) : 0;
    }

    static Component missing(ServerPlayer player, Spell spell) {
        return (spell == Spell.STEAM_BEAM || spell == Spell.STEAM_VEIL) && !Spellbook.knows(player, Spell.STEAM_ENGINE)
                ? Component.translatable("message.maxmod.water.steam_engine_required") : null;
    }

    record Source(BlockPos environmental, boolean vapor, int bottles) {
        private static final Source FREE = new Source(null, false, 0);

        void commit(ServerPlayer player) {
            var inventory = player.getInventory();
            int remaining = bottles;
            for (int slot = 0; remaining > 0 && slot < inventory.getContainerSize(); slot++) {
                ItemStack stack = inventory.getItem(slot);
                if (!plain(stack)) continue;
                int used = Math.min(remaining, stack.getCount());
                stack.shrink(used);
                remaining -= used;
            }
            if (bottles > 0) {
                inventory.setChanged();
                inventory.placeItemBackInInventory(new ItemStack(Items.GLASS_BOTTLE, bottles - remaining));
            }
            if (environmental != null || vapor || bottles > 0) {
                Vec3 end = player.getEyePosition().add(player.getLookAngle().scale(.55)).add(0, -.42, 0);
                Vec3 start = environmental != null ? Vec3.atCenterOf(environmental)
                        : end.add(0, vapor ? 1.15 : -.52, 0);
                if (start.distanceToSqr(end) < .01) start = end.add(0, .45, 0);
                MagicNetwork.effect(player, MagicNetwork.Effect.WATER_DRAW, start, end, vapor ? 1 : bottles > 0 ? .6f : 1.35f);
            }
        }
    }

    static Source prepare(ServerPlayer player, Spell spell) {
        if (!CORE.contains(spell) && spell != Spell.OCEANIC_COLLAPSE && spell.school() != Spell.School.STEAM
                || spell == Spell.WATER_SUMMON || player.isCreative()) return Source.FREE;
        BlockPos origin = player.blockPosition();
        BlockPos nearest = null;
        int radius = WaterBalance.SOURCE_RADIUS.get();
        double best = radius * radius;
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-radius, -radius, -radius), origin.offset(radius, radius, radius))) {
            double distance = pos.distSqr(origin);
            if (distance > best || !player.level().hasChunkAt(pos)
                    || !player.level().getFluidState(pos).is(FluidTags.WATER)
                    || player.level().getBlockState(pos).is(MaxMod.SUMMONED_WATER.get())) continue;
            nearest = pos.immutable();
            best = distance;
            if (best == 0) break;
        }
        if (nearest != null) return new Source(nearest, false, 0);
        if ((player.level().dimension() != Level.NETHER || WaterBalance.NETHER_VAPOR.get()) && Spellbook.knows(player, Spell.WATER_VAPOR))
            return new Source(null, true, 0);
        int cost = switch (spell.tier) { case D, C, B -> WaterBalance.LOW_TIER_BOTTLES.get(); default -> WaterBalance.HIGH_TIER_BOTTLES.get(); };
        if (cost == 0) return Source.FREE;
        var inventory = player.getInventory();
        int count = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (plain(stack)) count += stack.getCount();
            if (count >= cost) return new Source(null, false, cost);
        }
        player.sendSystemMessage(Component.translatable("message.maxmod.water.source_required", cost), true);
        return null;
    }

    private static final class PlainWater {
        private static final PotionContents CONTENTS = new PotionContents(Potions.WATER);
    }

    private static boolean plain(ItemStack stack) {
        return stack.is(Items.POTION) && PlainWater.CONTENTS.equals(stack.get(DataComponents.POTION_CONTENTS));
    }

    static boolean usesWaterRanks(Spell spell) {
        return switch (spell) {
            case WATER_BULLETS, WATER_SUMMON, WATERLUNG, WATER_WALKING, WATER_PILLAR, WATER_TENTACLES, WATER_PRISON,
                    TIDAL_WAVE, STEAM_BEAM, STEAM_SPLIT, STEAM_VEIL, PRESSURE_RELEASE, PRIMORDIAL_TIDE, OCEANIC_COLLAPSE -> true;
            default -> false;
        };
    }

    static int stage(ServerPlayer player) {
        var data = ExtrasData.get(player);
        int previous = data.getIntOr("water_stage", 0);
        int reached = Spellbook.knows(player, Spell.TIDAL_WAVE) ? 4
                : Spellbook.knows(player, Spell.WATER_PRISON) ? 3
                : Spellbook.knows(player, Spell.WATER_PILLAR) || Spellbook.knows(player, Spell.WATER_SUMMON) ? 2
                : Spellbook.knows(player, Spell.WATER_BULLETS) ? 1 : 0;
        if (reached <= previous) return previous;
        data.putInt("water_stage", reached);
        player.sendSystemMessage(Component.translatable("message.maxmod.water.stage", reached), true);
        return reached;
    }

    static boolean nearWater(ServerPlayer player) {
        BlockPos center = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-2, -2, -2), center.offset(2, 1, 2))) {
            if (player.level().hasChunkAt(pos) && player.level().getFluidState(pos).is(FluidTags.WATER)) return true;
        }
        return false;
    }
}
