package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;

final class RitualSpells {
    private static final int FIELD_SIZE = 50;
    private static final int BUDGET = 72;
    private static final int LIGHT_UPDATE = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final Map<ServerPlayer, Lantern> LANTERNS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Field> FIELDS = new WeakHashMap<>();

    private RitualSpells() {}

    private static final class Lantern {
        final ServerLevel level;
        BlockPos light;

        Lantern(ServerLevel level) { this.level = level; }
    }

    private static final class Field {
        final ServerLevel level;
        final BlockPos origin;
        int next;
        boolean tilled;

        Field(ServerPlayer player) {
            level = player.level();
            origin = player.blockPosition().below();
        }
    }

    static boolean cast(ServerPlayer player, Spell spell, boolean alternate) {
        return switch (spell) {
            case LAVA_SUMMON -> fill(player, true);
            case WATER_SUMMON -> fill(player, false);
            case GUIDING_LIGHT -> light(player);
            case TILL_THE_WORLD -> alternate ? startField(player) : tillTarget(player);
            default -> false;
        };
    }

    // Every output requires a real main-hand container and off-hand feedstock.
    private static boolean fill(ServerPlayer player, boolean lava) {
        ItemStack empty = player.getMainHandItem(), material = player.getOffhandItem();
        if (!empty.is(Items.BUCKET)) {
            player.sendSystemMessage(Component.literal("Hold an empty bucket in your main hand."), true);
            return false;
        }
        int cost = lava ? (material.is(Items.MAGMA_BLOCK) ? 1 : 0)
                : material.is(Items.ICE) ? 1 : material.is(Items.SNOW_BLOCK) ? 4 : 0;
        if (cost == 0 || material.getCount() < cost) {
            player.sendSystemMessage(Component.literal(lava ? "Off hand: 1 magma block."
                    : "Off hand: 1 ice or 4 snow blocks."), true);
            return false;
        }
        ItemStack filled = new ItemStack(lava ? Items.LAVA_BUCKET : Items.WATER_BUCKET);
        if (!player.getAbilities().instabuild) material.shrink(cost);
        if (empty.getCount() == 1) player.setItemInHand(InteractionHand.MAIN_HAND, filled);
        else {
            empty.shrink(1);
            if (!player.getInventory().add(filled)) player.drop(filled, false);
        }
        player.getInventory().setChanged();
        var at = player.position().add(0,.12,0);
        MagicNetwork.effect(player, MagicNetwork.Effect.TRANSMUTATION_CIRCLE, at, at.add(0,1,0), 1.25f);
        player.level().playSound(null, player.blockPosition(), lava ? SoundEvents.BUCKET_FILL_LAVA : SoundEvents.BUCKET_FILL,
                SoundSource.PLAYERS, .7f, 1);
        return true;
    }

    private static boolean light(ServerPlayer player) {
        ItemStack flame = player.getOffhandItem();
        if (!flame.is(Items.TORCH) && !flame.is(Items.SOUL_TORCH) && !flame.is(Items.FIRE_CHARGE))
            flame = player.getMainHandItem();
        if (!flame.is(Items.TORCH) && !flame.is(Items.SOUL_TORCH) && !flame.is(Items.FIRE_CHARGE)) {
            player.sendSystemMessage(Component.literal("Guiding Light requires a torch, soul torch or fire charge."), true);
            return false;
        }
        if (!player.getAbilities().instabuild) flame.shrink(1);
        player.getInventory().setChanged();
        Lantern lantern = new Lantern(player.level());
        LANTERNS.put(player, lantern);
        updateLight(player, lantern);
        player.level().playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, .48f, 1.52f);
        return true;
    }

    static boolean extinguish(ServerPlayer player) {
        Lantern lantern = LANTERNS.remove(player);
        if (lantern == null) return false;
        GuidingLightBlock.remove(lantern.level, lantern.light);
        if (lantern.level == player.level()) {
            Vec3 at = player.position().add(0, 1.7, 0);
            MagicNetwork.effect(player, MagicNetwork.Effect.GUIDING_ORB_END, at, at.add(0, 1, 0));
        }
        return true;
    }

    static boolean maintained(ServerLevel level, BlockPos pos) {
        return LANTERNS.values().stream().anyMatch(lantern -> lantern.level == level && pos.equals(lantern.light));
    }

    private static void updateLight(ServerPlayer player, Lantern lantern) {
        Vec3 forward = Vec3.directionFromRotation(0, player.yBodyRot);
        Vec3 side = forward.cross(new Vec3(0, 1, 0));
        Vec3 at = player.position().add(side.scale(.61)).subtract(forward.scale(.25)).add(0, 1.75, 0);
        MagicNetwork.effect(player, MagicNetwork.Effect.GUIDING_ORB, at, at.add(forward));
        BlockPos target = BlockPos.containing(at);
        if (target.equals(lantern.light) && lantern.level.getBlockState(target).is(MaxMod.GUIDING_LIGHT_BLOCK.get())) return;
        GuidingLightBlock.remove(lantern.level, lantern.light);
        lantern.light = null;
        for (BlockPos candidate : new BlockPos[]{target, BlockPos.containing(player.getEyePosition()), target.above()}) {
            if (placeLight(player, candidate)) {
                lantern.light = candidate;
                break;
            }
        }
    }

    private static boolean placeLight(ServerPlayer player, BlockPos pos) {
        ServerLevel level = player.level();
        if (!level.isInWorldBounds(pos) || !level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)
                || !level.mayInteract(player, pos)) return false;
        BlockState prior = level.getBlockState(pos);
        if (!prior.is(Blocks.AIR) && !prior.is(Blocks.CAVE_AIR)) return false;
        var block = MaxMod.GUIDING_LIGHT_BLOCK.get();
        var light = block.defaultBlockState().setValue(GuidingLightBlock.CAVE, prior.is(Blocks.CAVE_AIR));
        BlockSnapshot snapshot = BlockSnapshot.create(level.dimension(), level, pos);
        if (!level.setBlock(pos, light, LIGHT_UPDATE)) return false;
        if (NeoForge.EVENT_BUS.post(new BlockEvent.EntityPlaceEvent(snapshot, level.getBlockState(pos.below()), player)).isCanceled()) {
            if (level.getBlockState(pos) == light) level.setBlock(pos, prior, LIGHT_UPDATE);
            return false;
        }
        if (level.getBlockState(pos) != light) return false;
        level.scheduleTick(pos, block, 20);
        return true;
    }

    private static boolean tillTarget(ServerPlayer player) {
        Vec3 eyes = player.getEyePosition();
        BlockHitResult target = AdvancedMagic.traceBlock(player, eyes, eyes.add(player.getLookAngle().scale(10)));
        if (target.getType() != HitResult.Type.BLOCK || !till(player, target)) return false;
        Vec3 at = Vec3.atBottomCenterOf(target.getBlockPos()).add(0, 1.04, 0);
        MagicNetwork.effect(player, MagicNetwork.Effect.TRANSMUTATION_CIRCLE, at, at.add(0,1,0), .7f);
        fieldSound(player.level(), target.getBlockPos());
        Spellbook.practice(player, Spell.TILL_THE_WORLD);
        return true;
    }

    private static boolean startField(ServerPlayer player) {
        if (!player.mayBuild() || FIELDS.containsKey(player)) return false;
        Field field = new Field(player);
        FIELDS.put(player, field);
        // The 50x50 square is centered on the integer grid intersection, not the center block.
        Vec3 at = new Vec3(field.origin.getX(), field.origin.getY() + 1.04, field.origin.getZ());
        MagicNetwork.effect(player, MagicNetwork.Effect.TRANSMUTATION_CIRCLE, at, at.add(0, 1, 0), 25f);
        fieldSound(player.level(), player.blockPosition());
        return true;
    }

    private static void advance(ServerPlayer player, Field field) {
        for (int inspected = 0; inspected < BUDGET && field.next < FIELD_SIZE * FIELD_SIZE; inspected++, field.next++) {
            int x = field.next % FIELD_SIZE - FIELD_SIZE / 2;
            int z = field.next / FIELD_SIZE - FIELD_SIZE / 2;
            BlockPos column = field.origin.offset(x, 0, z);
            if (!field.level.hasChunkAt(column)) continue;
            for (int height = 2; height >= -2; height--) {
                BlockPos pos = column.above(height);
                if (!field.level.getBlockState(pos.above()).isAir()) continue;
                var hit = new BlockHitResult(Vec3.atBottomCenterOf(pos).add(0, 1, 0), Direction.UP, pos, false);
                if (till(player, hit)) {
                    field.tilled = true;
                    break;
                }
            }
        }
        if (field.next == FIELD_SIZE * FIELD_SIZE) {
            FIELDS.remove(player);
            if (field.tilled) {
                fieldSound(field.level, field.origin);
                Spellbook.practice(player, Spell.TILL_THE_WORLD);
            }
        }
    }

    private static boolean till(ServerPlayer player, BlockHitResult hit) {
        ServerLevel level = player.level();
        BlockPos pos = hit.getBlockPos();
        if (!player.mayBuild() || !level.isInWorldBounds(pos) || !level.hasChunkAt(pos)
                || !level.getWorldBorder().isWithinBounds(pos) || !level.mayInteract(player, pos)) return false;
        BlockState old = level.getBlockState(pos);
        if (old.isAir() || old.hasBlockEntity()) return false;
        var context = new UseOnContext(level, player, InteractionHand.MAIN_HAND, new ItemStack(Items.IRON_HOE), hit);
        BlockState next = old.getToolModifiedState(context, ItemAbilities.HOE_TILL, false);
        if (next == null || next == old || level.getBlockState(pos) != old) return false;
        if (NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.block.BreakBlockEvent(level, pos, old, player)).isCanceled()
                || level.getBlockState(pos) != old) return false;
        if (!level.setBlock(pos, next, Block.UPDATE_ALL)) return false;
        if (old.is(Blocks.ROOTED_DIRT) && next.is(Blocks.DIRT)) Block.popResourceFromFace(level, pos, hit.getDirection(), new ItemStack(Items.HANGING_ROOTS));
        if (level.getRandom().nextInt(8) == 0) {
            Vec3 at = Vec3.atBottomCenterOf(pos).add(0, .94, 0);
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, at.x, at.y, at.z, 2, .22, .08, .22, 0);
        }
        return true;
    }

    private static void fieldSound(Level level, BlockPos at) {
        level.playSound(null, at, SoundEvents.HOE_TILL, SoundSource.BLOCKS, .9f, .92f);
    }

    static void tick(ServerPlayer player) {
        Lantern lantern = LANTERNS.get(player);
        if (lantern != null) {
            if (!valid(player, lantern.level)) extinguish(player);
            else if (Math.floorMod(player.level().getGameTime() + player.getId(), 4) == 0) updateLight(player, lantern);
        }
        Field field = FIELDS.get(player);
        if (field != null) {
            if (!valid(player, field.level)) FIELDS.remove(player);
            else advance(player, field);
        }
    }

    private static boolean valid(ServerPlayer player, ServerLevel level) {
        return player.level() == level && player.isAlive() && !player.isSpectator() && !Fullbring.sealed(player);
    }

    static void prune(ServerPlayer player) {
        if (!Spellbook.equipped(player, Spell.GUIDING_LIGHT)) extinguish(player);
        if (!Spellbook.alternateEquipped(player, Spell.TILL_THE_WORLD)) FIELDS.remove(player);
    }

    static void clear(ServerPlayer player) {
        extinguish(player);
        FIELDS.remove(player);
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clear(player);
    }
}
