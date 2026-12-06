package dev.maxmod;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

final class QuincyTemple {
    private static final net.neoforged.neoforge.common.ModConfigSpec.Builder CONFIG =
            new net.neoforged.neoforge.common.ModConfigSpec.Builder();
    private static final net.neoforged.neoforge.common.ModConfigSpec.IntValue RETRY_SECONDS =
            CONFIG.defineInRange("templeRetrySeconds", 60, 0, 3600);
    static final net.neoforged.neoforge.common.ModConfigSpec SPEC = CONFIG.build();
    private static final String ROLE = "quincy_temple_role";

    private QuincyTemple() {}

    static int stage(ServerPlayer player) {
        if (!Spellbook.knows(player, Spell.BLUT_VENE)) return 1;
        if (!Spellbook.knows(player, Spell.BLUT_ARTERIE)) return 2;
        return Spellbook.knows(player, Spell.VOLLSTANDIG) ? 0 : 3;
    }

    static long retryTicks() { return 20L * RETRY_SECONDS.get(); }

    static Component requirement(ServerPlayer player, int stage) {
        if (player.isCreative()) return null;
        if (!Spellbook.knows(player, Spell.HEILIG_BOGEN))
            return Component.translatable("message.maxmod.trial.chapel_required");
        if (stage == 2 && QuincyMagic.rank(player, Spell.BLUT_VENE) < 2)
            return Component.literal("Reishi Temple II requires Blut Vene M2.");
        if (stage == 3 && (QuincyMagic.rank(player, Spell.HEILIG_BOGEN) < 3
                || QuincyMagic.rank(player, Spell.BLUT_VENE) < 3 || QuincyMagic.rank(player, Spell.BLUT_ARTERIE) < 3))
            return Component.literal("Reishi Temple III requires Heilig Bogen, Blut Vene, and Blut Arterie at M3.");
        return null;
    }

    static void reward(ServerPlayer player, int stage) {
        Spell spell = stage == 1 ? Spell.BLUT_VENE : stage == 2 ? Spell.BLUT_ARTERIE : Spell.VOLLSTANDIG;
        Spellbook.recordTrialReward(player, TrialSite.REISHI_CHAPEL, spell);
        if (!Spellbook.learn(player, spell)) Spellbook.sync(player);
        else player.sendSystemMessage(Component.translatable("message.maxmod.trial.reward", spell.nameText()), true);
        var at = player.position().add(0, .8, 0);
        if (stage == 3) {
            var feet = player.position();
            MagicNetwork.effect(player, MagicNetwork.Effect.QUINCY_ASCENSION, feet, feet.add(0, 15, 0), 0x8cdeff);
        } else MagicNetwork.effect(player, MagicNetwork.Effect.QUINCY_BLUT, at, at.add(0, 1, 0), stage == 1 ? 1.35f : -1.15f);
    }

    static void prepare(Mob mob, int stage, int index) {
        int role = stage == 1 ? 1 : index + 2;
        mob.getPersistentData().putInt(ROLE, role);
        mob.setCustomName(Component.translatable("entity.maxmod.quincy_trial." + role));
        mob.setCustomNameVisible(true);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(switch (role) {
            case 1 -> 75;
            case 4 -> 115;
            default -> 95;
        });
        mob.setHealth(mob.getMaxHealth());
        var weapon = role == 3 ? Items.IRON_SWORD : role == 4 ? Items.STONE_SWORD : Items.BOW;
        mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(weapon));
        mob.setDropChance(EquipmentSlot.MAINHAND, 0);
        if (role == 3) {
            mob.getAttribute(Attributes.MOVEMENT_SPEED).setBaseValue(.37);
            mob.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.CHAINMAIL_LEGGINGS));
            mob.setDropChance(EquipmentSlot.LEGS, 0);
        }
        if (role == 4) {
            mob.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.IRON_CHESTPLATE));
            mob.setDropChance(EquipmentSlot.CHEST, 0);
        }
    }

    static void tick(ServerLevel level, Mob mob, List<ServerPlayer> targets, long now) {
        int role = mob.getPersistentData().getIntOr(ROLE, 0);
        if (role == 0 || targets.isEmpty()) return;
        var target = targets.stream().filter(ServerPlayer::isAlive)
                .min(java.util.Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
        if (target == null) return;
        long beat = Math.floorMod(now / 20 + mob.getId(), role <= 2 ? 3 : 5);
        Vec3 at = mob.getEyePosition().add(0, -.30, 0);
        if (role <= 2 && beat == 0 && mob.distanceToSqr(target) <= 26 * 26 && mob.hasLineOfSight(target)) {
            MagicNetwork.effect(level, MagicNetwork.Effect.QUINCY_BOW, at, at.add(mob.getLookAngle()), mob.getId(), .65f);
        } else if (role <= 2 && beat == 1 && mob.distanceToSqr(target) <= 26 * 26 && mob.hasLineOfSight(target)) {
            Vec3 end = target.getBoundingBox().getCenter();
            if (CurtainVeils.noMagic(target) || ExpansionMagic.shielded(level, mob, at, target)) return;
            MagicNetwork.effect(level, MagicNetwork.Effect.QUINCY_ARROW, at, end, mob.getId(), role == 1 ? .7f : 1);
            target.hurtServer(level, level.damageSources().mobAttack(mob), role == 1 ? 4 : 6);
        } else if (role == 3 && beat == 1 && mob.onGround() && mob.distanceToSqr(target) > 25) {
            Vec3 start = mob.position();
            Vec3 stride = target.position().subtract(start).multiply(1, 0, 1).normalize().scale(3);
            if (level.noCollision(mob, mob.getBoundingBox().move(stride))
                    && level.getBlockCollisions(mob, mob.getBoundingBox().move(stride).move(0, -.16, 0)).iterator().hasNext()
                    && !CurtainVeils.deniesMovement(level, start, start.add(stride))) {
                mob.teleportTo(start.x + stride.x, start.y, start.z + stride.z);
                MagicNetwork.effect(level, MagicNetwork.Effect.REISHI_STEP, start, mob.position());
            }
        } else if (role == 4 && beat == 0) {
            MagicNetwork.effect(level, MagicNetwork.Effect.QUINCY_BLUT, at, at.add(0, 1, 0), mob.getId(), 1);
        }
    }

    static float mitigation(Mob mob, long now) {
        return mob.getPersistentData().getIntOr(ROLE, 0) == 4 && Math.floorMod(now / 20 + mob.getId(), 5) < 2 ? .60f : 1;
    }
}
