package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.portal.TeleportTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

final class CajaPrison {
    private static final ResourceKey<Level> VOID = ResourceKey.create(Registries.DIMENSION, MaxMod.id("caja_void"));
    private static final String SAVED = "veil_bound_caja_return";
    private static final Map<Mob, Entry> CAPTURES = new WeakHashMap<>();
    private record Entry(ServerPlayer caster, ServerLevel source, long at, int duration,boolean supreme) {}

    private CajaPrison() {}

    static boolean seal(ServerPlayer caster, Mob target) {
        var source = caster.level();
        var prison = source.getServer().getLevel(VOID);
        if (prison == null || source == prison || CAPTURES.containsKey(target)) return false;
        var origin = target.position();
        var end = origin.add(0, target.getBbHeight(), 0);
        float size = Math.max(.5f, target.getBbWidth() * .6f);
        boolean supreme=TrueVastoLorde.active(caster);
        var tag=supreme?MagicNetwork.VisualOrigin.CAJA_SUPREME:MagicNetwork.VisualOrigin.NONE;
        SpellReplay.note(caster,new MagicNetwork.Visual(MagicNetwork.Effect.CAJA_BIND,origin,end,-1,size,tag,-1));
        MagicNetwork.studioEffect(source,MagicNetwork.Effect.CAJA_BIND,origin,end,target.getId(),size,tag,-1);
        if (target instanceof TrainingDummy) return true;
        double multiplier = HollowProgression.profile(caster).modifier(HollowBalance.Stat.CAJA_DURATION);
        int duration = (int) Math.round(HollowBalance.cajaDuration() * multiplier);
        CAPTURES.put(target, new Entry(caster, source, source.getGameTime() + 12, duration,supreme));
        return true;
    }

    static void tick(ServerLevel level) {
        for (var it = CAPTURES.entrySet().iterator(); it.hasNext();) {
            var capture = it.next();
            var entry = capture.getValue();
            if (entry.source != level || entry.at > level.getGameTime()) continue;
            var mob = capture.getKey();
            it.remove();
            if (!mob.isAlive() || mob.level() != level || entry.caster.level() != level
                    || !AdvancedMagic.canHit(entry.caster, mob)||entry.supreme&&!TrueVastoLorde.active(entry.caster)) continue;
            var prison = level.getServer().getLevel(VOID);
            if (prison == null) continue;
            int hash = mob.getUUID().hashCode();
            var anchor = new BlockPos((hash & 1023) * 12, 96, ((hash >>> 10) & 1023) * 12);
            for (var block : BlockPos.betweenClosed(anchor.offset(-2, -1, -2), anchor.offset(2, -1, 2)))
                prison.setBlockAndUpdate(block, Blocks.POLISHED_BLACKSTONE.defaultBlockState());
            var data = new net.minecraft.nbt.CompoundTag();
            data.putString("dimension", level.dimension().identifier().toString());
            data.putDouble("x", mob.getX());
            data.putDouble("y", mob.getY());
            data.putDouble("z", mob.getZ());
            data.putLong("until", level.getServer().overworld().getGameTime() + entry.duration);
            if(entry.supreme)data.putBoolean("supreme",true);
            mob.getPersistentData().put(SAVED, data);
            if (transfer(mob, prison, Vec3.atBottomCenterOf(anchor)) == null) mob.getPersistentData().remove(SAVED);
        }
    }

    static void returnCaptive(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel prison)) return;
        if (CAPTURES.containsKey(mob)) {
            mob.setDeltaMovement(Vec3.ZERO);
            event.setCanceled(true);
            return;
        }
        if (prison.dimension() != VOID || !mob.getPersistentData().contains(SAVED)) return;
        var data = mob.getPersistentData().getCompoundOrEmpty(SAVED);
        var server = prison.getServer();
        if (server.overworld().getGameTime() < data.getLongOr("until", 0)) {
            mob.setDeltaMovement(Vec3.ZERO);
            event.setCanceled(true);
            return;
        }
        var id = net.minecraft.resources.Identifier.tryParse(data.getStringOr("dimension", "minecraft:overworld"));
        var level = id == null ? null : server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
        if (level == null || level == prison) level = server.overworld();
        Vec3 origin = new Vec3(data.getDoubleOr("x", 0), data.getDoubleOr("y", 64), data.getDoubleOr("z", 0));
        for (int dy = 0; dy < 8; dy++) {
            Vec3 at = origin.add(0, dy, 0);
            if (!level.noCollision(mob, mob.getBoundingBox().move(at.subtract(mob.position())))) continue;
            var returned = transfer(mob, level, at);
            if (returned != null) {
                returned.getPersistentData().remove(SAVED);
                MagicNetwork.effect(level, MagicNetwork.Effect.HOLLOW_PRESSURE, returned.position(),
                        returned.position().add(0, returned.getBbHeight(), 0), returned.getId(), data.getBooleanOr("supreme",false)?HollowReiatsu.Beat.CAJA_SUPREME_RETURN.id:HollowReiatsu.Beat.CAJA_RETURN.id);
                level.playSound(null,returned.blockPosition(),net.minecraft.sounds.SoundEvents.AMETHYST_BLOCK_BREAK,
                        net.minecraft.sounds.SoundSource.HOSTILE,.72f,.68f);
            }
            break;
        }
    }

    private static Entity transfer(Mob mob, ServerLevel world, Vec3 at) {
        var cue = net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(
                new net.neoforged.neoforge.event.entity.EntityTeleportEvent.TeleportCommand(mob, world, at.x, at.y, at.z));
        if (cue.isCanceled()) return null;
        return mob.teleport(new TeleportTransition(world, cue.getTarget(), Vec3.ZERO,
                mob.getYRot(), mob.getXRot(), TeleportTransition.PLACE_PORTAL_TICKET));
    }
}
