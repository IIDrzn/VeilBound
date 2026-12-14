package dev.maxmod;

import java.util.Map;
import java.util.EnumSet;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

final class UtilityMagic {
    private static final String COMBAT_UNTIL = "MaxModUtilityCombatUntil";
    private static final String WAYMARK = "MaxModWaymark";
    private static final TagKey<Block> ORES = TagKey.create(Registries.BLOCK, MaxMod.id("prospectable"));
    private static final Map<ServerPlayer, Anchor> RECALLS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Scans> SCANS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Anchor> FEATHER_FALLS = new WeakHashMap<>();

    private UtilityMagic() {}

    private record Anchor(ServerLevel level, Vec3 feet, long expires) {}
    private record Scans(ServerLevel level, EnumSet<Spell> active) {}

    static void toggleScan(ServerPlayer player, Spell spell, boolean alternate) {
        if (spell == Spell.PESQUISA && alternate) {
            MasteredMagic.toggleTrace(player);
            return;
        }
        ServerLevel level = player.level();
        Scans state = SCANS.get(player);
        if (state == null || state.level != level) {
            state = new Scans(level, EnumSet.noneOf(Spell.class));
            SCANS.put(player, state);
        }
        boolean enabled = state.active.add(spell);
        if (!enabled) state.active.remove(spell);
        if (spell == Spell.PESQUISA) {
            int[] hostiles = enabled ? HuecoMagic.sensedHostiles(player) : new int[0];
            MagicNetwork.sense(player, hostiles);
            if (enabled) {
                Vec3 at = player.position().add(0, .34, 0);
                MagicNetwork.effect(player, MagicNetwork.Effect.HOLLOW_ENTRY, at, at.add(0, 1, 0), -4);
            }
            if (hostiles.length > 0) Spellbook.practice(player, spell);
        } else if (enabled && findExposedOre(player) != null) {
            Spellbook.practice(player, spell);
        }
        player.sendSystemMessage(Component.translatable(enabled ? "message.maxmod.scan.on" : "message.maxmod.scan.off",
                spell.nameText()), true);
    }

    static void prunePreset(ServerPlayer player) {
        Scans scans = SCANS.get(player);
        if (scans == null) return;
        scans.active.removeIf(spell -> {
            if (Spellbook.standardEquipped(player, spell)) return false;
            if (spell == Spell.PESQUISA) MagicNetwork.sense(player, new int[0]);
            return true;
        });
        if (scans.active.isEmpty()) SCANS.remove(player);
    }

    static boolean scanning(ServerPlayer player, Spell spell) {
        Scans state = SCANS.get(player);
        return state != null && state.level == player.level() && state.active.contains(spell);
    }

    static void seal(ServerPlayer player) {
        clearRecall(player);
        if (SCANS.remove(player) != null) MagicNetwork.sense(player, new int[0]);
    }

    static void transferScans(ServerPlayer player) {
        Scans old=SCANS.get(player);
        if(old==null||old.level==player.level())return;
        if(!player.isAlive()||player.isSpectator()||Fullbring.sealed(player)||CurtainVeils.noMagic(player)){
            SCANS.remove(player);return;
        }
        var enabled=old.active.clone();
        enabled.removeIf(spell->!Spellbook.equipped(player,spell));
        if(enabled.isEmpty())SCANS.remove(player);
        else SCANS.put(player,new Scans(player.level(),enabled));
    }

    static void tickScans(ServerPlayer player) {
        transferScans(player);
        Scans state = SCANS.get(player);
        boolean supreme=TrueVastoLorde.active(player)&&!Fullbring.sealed(player)&&!CurtainVeils.noMagic(player);
        if (state == null){if(supreme&&Math.floorMod(player.level().getGameTime()+player.getId(),20)==0)HuecoMagic.sense(player);return;}
        if (state.level != player.level() || !player.isAlive() || player.isSpectator()) {
            SCANS.remove(player);
            return;
        }
        if (Math.floorMod(player.level().getGameTime() + player.getId(), 20) != 0) return;
        if (state.active.contains(Spell.PROSPECTOR)) prospect(player);
        if (supreme||state.active.contains(Spell.PESQUISA)) HuecoMagic.sense(player);
    }

    static boolean cast(ServerPlayer player, Spell spell) {
        if ((spell == Spell.RECALL || spell == Spell.CLEANSE || spell == Spell.FEATHERFALL) && combatTagged(player)) {
            message(player, "combat");
            return false;
        }
        boolean succeeded = switch (spell) {
            case WAYLIGHT -> {
                boolean changed = player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION,
                        Spellbook.duration(player, spell, 1500), 0, false, false, true));
                if (changed && player.level().getMaxLocalRawBrightness(BlockPos.containing(player.getEyePosition())) <= 7)
                    Spellbook.practice(player, spell);
                yield changed;
            }
            case WATERLUNG -> {
                player.setAirSupply(player.getMaxAirSupply());
                player.addEffect(new MobEffectInstance(MobEffects.WATER_BREATHING, Spellbook.duration(player, spell, 1200), 0, false, false, true));
                WaterTechniques.beginDive(player);
                yield true;
            }
            case FEATHERFALL -> {
                int duration = Spellbook.duration(player, spell, 320);
                boolean changed = player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, duration, 0, false, false, true));
                if (changed) FEATHER_FALLS.put(player, new Anchor(player.level(), player.position(), clock(player) + duration));
                yield changed;
            }
            case WAYMARK -> waymark(player);
            case RECALL -> setRecall(player);
            case CLEANSE -> cleanse(player);
            case MENDER -> mend(player);
            case PROSPECTOR, PESQUISA -> {
                toggleScan(player, spell, false);
                yield true;
            }
            default -> false;
        };
        if (succeeded) personalTrail(player, player.getEyePosition().add(player.getLookAngle().scale(.8)), spell.color);
        return succeeded;
    }

    static void tickFeatherfall(ServerPlayer player) {
        Anchor anchor = FEATHER_FALLS.get(player);
        if (anchor == null) return;
        if (anchor.level != player.level() || clock(player) >= anchor.expires || !player.isAlive()
                || player.isFallFlying() || !player.hasEffect(MobEffects.SLOW_FALLING)) {
            FEATHER_FALLS.remove(player);
            return;
        }
        if (player.position().y > anchor.feet.y) {
            FEATHER_FALLS.put(player, new Anchor(anchor.level, player.position(), anchor.expires));
        } else if (player.onGround() && anchor.feet.y - player.getY() >= 5) {
            FEATHER_FALLS.remove(player);
            Spellbook.practice(player, Spell.FEATHERFALL);
        }
    }

    static void playerDamage(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() <= 0 || !(event.getEntity() instanceof ServerPlayer target)
                || !(event.getSource().getEntity() instanceof ServerPlayer attacker) || attacker == target) return;
        long until = clock(attacker) + 240;
        for (ServerPlayer player : new ServerPlayer[]{attacker, target}) {
            player.getPersistentData().putLong(COMBAT_UNTIL, until);
            clearRecall(player);
        }
    }

    static boolean combatTagged(ServerPlayer player) {
        return player.getPersistentData().getLongOr(COMBAT_UNTIL, 0L) > clock(player);
    }

    private static long clock(ServerPlayer player) {
        return player.level().getServer().overworld().getGameTime();
    }

    private static boolean setRecall(ServerPlayer player) {
        if (!player.onGround() || !safe(player, player.position())) {
            message(player, "recall_ground");
            return false;
        }
        RECALLS.put(player, new Anchor(player.level(), player.position(), clock(player) + 240));
        message(player, "recall_marked");
        return true;
    }

    static boolean returnIfArmed(ServerPlayer player) {
        Anchor anchor = RECALLS.remove(player);
        if (anchor == null || anchor.expires < clock(player)) return false;
        if (combatTagged(player) || anchor.level != player.level() || player.isPassenger()
                || player.position().distanceToSqr(anchor.feet) > 32 * 32 || !safe(player, anchor.feet)) {
            message(player, "recall_unavailable");
            return true;
        }
        Vec3 lineStart = player.getEyePosition();
        Vec3 lineEnd = anchor.feet.add(0, player.getEyeHeight(), 0);
        if (AdvancedMagic.trace(player, lineStart, lineEnd).distanceToSqr(lineEnd) > .03) {
            message(player, "recall_obstructed");
            return true;
        }
        var teleport = NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(player, player.level(), anchor.feet.x, anchor.feet.y, anchor.feet.z));
        if (teleport.isCanceled() || !safe(player, teleport.getTarget())
                || anchor.feet.distanceToSqr(teleport.getTarget()) > .01) return true;
        boolean traveled = player.position().distanceToSqr(anchor.feet) >= 8 * 8;
        player.teleportTo(anchor.feet.x, anchor.feet.y, anchor.feet.z);
        if (traveled && player.position().distanceToSqr(anchor.feet) < .01) Spellbook.practice(player, Spell.RECALL);
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
        player.resetFallDistance();
        personalTrail(player, anchor.feet.add(0, 1.2, 0), Spell.RECALL.color);
        message(player, "recall_returned");
        return true;
    }

    static void clearRecall(ServerPlayer player) {
        RECALLS.remove(player);
    }

    static boolean safe(ServerPlayer player, Vec3 feet) {
        return safe(player, player, feet, null);
    }

    private static boolean safe(ServerPlayer player, Entity moving, Vec3 feet, Entity departing) {
        ServerLevel level = player.level();
        AABB box = moving.getBoundingBox().move(feet.subtract(moving.position()));
        BlockPos min = BlockPos.containing(box.minX, box.minY - .1, box.minZ);
        BlockPos max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);
        BlockPos floor = BlockPos.containing(feet.add(0, -.05, 0));
        return level.isInWorldBounds(min) && level.isInWorldBounds(max) && level.hasChunksAt(min, max)
                && level.getWorldBorder().isWithinBounds(box)
                && !level.getBlockCollisions(moving, box).iterator().hasNext()
                && level.getEntities(moving, box, entity -> entity != departing && entity.canBeCollidedWith(moving)).isEmpty()
                && level.mayInteract(player, floor) && level.getFluidState(BlockPos.containing(feet)).isEmpty()
                && supports(level, floor, feet);
    }

    private static boolean supports(ServerLevel level, BlockPos floor, Vec3 feet) {
        var shape = level.getBlockState(floor).getCollisionShape(level, floor);
        return shape.toAabbs().stream().anyMatch(box -> Math.abs(floor.getY() + box.maxY - feet.y) < .07
                && feet.x >= floor.getX() + box.minX && feet.x <= floor.getX() + box.maxX
                && feet.z >= floor.getZ() + box.minZ && feet.z <= floor.getZ() + box.maxZ);
    }

    static boolean approveTeleport(ServerPlayer player, Vec3 feet) {
        return approveTeleport(player, feet, null);
    }

    static boolean approveAirTeleport(ServerPlayer player, Vec3 feet) {
        var level = player.level();
        var box = player.getBoundingBox().move(feet.subtract(player.position()));
        BlockPos pos = BlockPos.containing(feet);
        if (!level.hasChunkAt(pos) || !level.isInWorldBounds(pos) || !level.getWorldBorder().isWithinBounds(box)
                || !level.noCollision(player, box) || CurtainVeils.noMagic(level, feet) || !level.mayInteract(player, pos)) return false;
        var event = NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(player, level, feet.x, feet.y, feet.z));
        return !event.isCanceled() && feet.distanceToSqr(event.getTarget()) < .0001 && level.noCollision(player, box);
    }

    static boolean approveTeleport(ServerPlayer player, Vec3 feet, Entity departing) {
        return approveTeleport(player, player, feet, departing);
    }

    static boolean approveTeleport(ServerPlayer player, Entity moving, Vec3 feet, Entity departing) {
        if (!safe(player, moving, feet, departing)) return false;
        var event = NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(moving, player.level(), feet.x, feet.y, feet.z));
        return !event.isCanceled() && feet.distanceToSqr(event.getTarget()) < .0001 && safe(player, moving, feet, departing);
    }

    static Vec3 waymarkDestination(ServerPlayer player) {
        CompoundTag marks = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted").getCompoundOrEmpty(WAYMARK);
        String dimension = player.level().dimension().identifier().toString();
        if (!marks.contains(dimension)) return null;
        CompoundTag precise = marks.getCompoundOrEmpty(dimension + "/feet");
        Vec3 point = precise.contains("y") ? new Vec3(precise.getDoubleOr("x", 0d), precise.getDoubleOr("y", 0d), precise.getDoubleOr("z", 0d))
                : Vec3.atBottomCenterOf(BlockPos.of(marks.getLongOr(dimension, 0L)));
        if (player.distanceToSqr(point) > 128 * 128) return null;
        if (safe(player, point)) return point;
        for (double offset : new double[]{.5, 1, -.5, -1}) {
            Vec3 candidate = point.add(0, offset, 0);
            if (safe(player, candidate)) return candidate;
        }
        return null;
    }

    static boolean markForTransmission(ServerPlayer player) {
        if (!player.onGround() || !safe(player, player.position())) return false;
        return waymark(player);
    }

    private static boolean waymark(ServerPlayer player) {
        CompoundTag root = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        CompoundTag marks = root.getCompoundOrEmpty(WAYMARK);
        String dimension = player.level().dimension().identifier().toString();
        if (!marks.contains(dimension) || player.isShiftKeyDown()) {
            marks.putLong(dimension, player.blockPosition().asLong());
            var precise = new CompoundTag();
            precise.putDouble("x", player.getX());
            precise.putDouble("y", player.getY());
            precise.putDouble("z", player.getZ());
            marks.put(dimension + "/feet", precise);
            root.put(WAYMARK, marks);
            player.getPersistentData().put("PlayerPersisted", root);
            message(player, "waymark_set");
        } else {
            var block = BlockPos.of(marks.getLongOr(dimension, 0L));
            bearing(player, "message.maxmod.utility.waymark_bearing", block, null);
        }
        return true;
    }

    static void bearing(ServerPlayer player, String message, BlockPos target, Component site) {
        Vec3 delta = Vec3.atCenterOf(target).subtract(player.position());
        int range = (int) Math.round(delta.horizontalDistance());
        String[] compass = {"south", "southwest", "west", "northwest", "north", "northeast", "east", "southeast"};
        int octant = Math.floorMod((int) Math.round(Math.toDegrees(Math.atan2(-delta.x, delta.z)) / 45), 8);
        Component direction = Component.translatable("direction.maxmod." + compass[octant]);
        Component output = site == null ? Component.translatable(message, range, direction, target.getX(), target.getZ())
                : Component.translatable(message, site, range, direction, target.getX(), target.getZ());
        player.sendSystemMessage(output, true);
        Vec3 path = delta.multiply(1, 0, 1).normalize();
        for (int i = 1; i <= 9; i++) {
            personalTrail(player, player.getEyePosition().add(path.scale(.48 * i)).add(0, i * .035, 0), 0xa5e4ba);
        }
    }

    private static boolean cleanse(ServerPlayer player) {
        boolean poison = player.removeEffect(MobEffects.POISON);
        boolean nausea = player.removeEffect(MobEffects.NAUSEA);
        if (!poison && !nausea) message(player, "cleanse_empty");
        return poison || nausea;
    }

    private static boolean mend(ServerPlayer player) {
        var tool = player.getMainHandItem();
        if (!(tool.is(ItemTags.PICKAXES) || tool.is(ItemTags.SHOVELS) || tool.is(ItemTags.HOES)
                || tool.is(Items.SHEARS) || tool.is(Items.FISHING_ROD)) || tool.getDamageValue() <= 0) {
            message(player, "mender_tool");
            return false;
        }
        int price = Spellbook.rank(player, Spell.MENDER) >= 2 ? 1 : 2;
        if (!player.getAbilities().instabuild && player.experienceLevel < price) {
            message(player, "mender_cost");
            return false;
        }
        if (!player.getAbilities().instabuild) player.giveExperienceLevels(-price);
        tool.setDamageValue(Math.max(0, tool.getDamageValue() - Math.max(12, tool.getMaxDamage() / 10)
                - Spellbook.rank(player, Spell.MENDER) * 3));
        return true;
    }

    private static void prospect(ServerPlayer player) {
        BlockPos closest = findExposedOre(player);
        if (closest == null) return;
        Vec3 eye = player.getEyePosition();
        Vec3 end = Vec3.atCenterOf(closest);
        for (int i = 1; i <= 12; i++) personalTrail(player, eye.lerp(end, i / 13.0), Spell.PROSPECTOR.color);
    }

    static BlockPos findExposedOre(ServerPlayer player) {
        BlockPos center = player.blockPosition();
        Vec3 eye = player.getEyePosition();
        ServerLevel level = player.level();
        BlockPos closest = null;
        int reach = 11 + Spellbook.rank(player, Spell.PROSPECTOR);
        double best = reach * reach;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-reach, -7, -reach), center.offset(reach, 7, reach))) {
            double distance = pos.distToCenterSqr(eye);
            if (distance >= best || !level.hasChunkAt(pos) || !level.getBlockState(pos).is(ORES)) continue;
            var hit = AdvancedMagic.traceBlock(player, eye, Vec3.atCenterOf(pos));
            if (hit.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK || !hit.getBlockPos().equals(pos)) continue;
            closest = pos.immutable();
            best = distance;
        }
        return closest;
    }

    private static void message(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.translatable("message.maxmod.utility." + key), true);
    }

    static void personalTrail(ServerPlayer player, Vec3 at, int color) {
        var dust = new DustParticleOptions(color, 1.1f);
        player.level().sendParticles(player, dust, false, false, at.x, at.y, at.z, 4, .08, .08, .08, .015);
    }
}
