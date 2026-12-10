package dev.maxmod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class MetalSwords {
    private static final Spell SPELL = Spell.SUMMON_SWORDS;
    private static final Map<ServerPlayer, Group> ACTIVE = new WeakHashMap<>();

    private enum Mode { GATHER, SUSPENDED, FORWARD, ORBIT }
    private static final class Group {
        final ServerLevel level;
        final int rank;
        final Map<UUID, Long> hits = new HashMap<>();
        final PvPBalance.Cast pvpBudget=new PvPBalance.Cast(SPELL);
        final ArrayList<Vec3> blades = new ArrayList<>();
        Mode mode = Mode.GATHER;
        long start;
        Vec3 direction;

        Group(ServerPlayer caster) {
            level = caster.level();
            rank = WaterProgression.rank(caster, SPELL);
            start = level.getGameTime();
        }
    }

    private MetalSwords() {}

    static boolean begin(ServerPlayer player) {
        if (ACTIVE.containsKey(player)) return false;
        if (!player.isCreative() && !nearIron(player)) {
            var inventory = player.getInventory();
            int slot = 0;
            while (slot < inventory.getContainerSize() && !inventory.getItem(slot).is(Items.IRON_INGOT)) slot++;
            if (slot == inventory.getContainerSize()) {
                player.sendSystemMessage(Component.literal("Requires nearby iron ore or one Iron Ingot."), true);
                return false;
            }
            inventory.getItem(slot).shrink(1);
            inventory.setChanged();
        }
        ACTIVE.put(player, new Group(player));
        return true;
    }

    private static boolean nearIron(ServerPlayer player) {
        BlockPos origin = player.blockPosition();
        for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-6, -6, -6), origin.offset(6, 6, 6)))
            if (pos.distSqr(origin) <= 36 && player.level().hasChunkAt(pos)
                    && player.level().getBlockState(pos).is(BlockTags.IRON_ORES)) return true;
        return false;
    }

    static boolean release(ServerPlayer player) {
        Group group = ACTIVE.get(player);
        if (group == null || group.level != player.level()) return false;
        if (group.mode != Mode.SUSPENDED) return true;
        group.start = group.level.getGameTime();
        group.direction = TargetLock.aim(player, player.getEyePosition());
        group.mode = player.isShiftKeyDown() ? Mode.ORBIT : Mode.FORWARD;
        var center = player.getBoundingBox().getCenter();
        group.level.playSound(null, player.blockPosition(), net.minecraft.sounds.SoundEvents.PLAYER_ATTACK_SWEEP,
                net.minecraft.sounds.SoundSource.PLAYERS, .65f, group.mode == Mode.ORBIT ? 1.1f : 1.45f);
        group.level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, center.x, center.y, center.z,
                12, .5, .3, .5, .09);
        if (group.mode == Mode.FORWARD)
            for (int i = 0; i <= group.rank; i++) group.blades.add(offset(player, group, i, 0));
        return true;
    }

    static void clear(ServerPlayer player) {
        Group group=ACTIVE.remove(player);if(group==null)return;
        for(int i=0;i<=group.rank;i++)endVisual(player,group,i);
    }
    private static void endVisual(ServerPlayer player,Group group,int index){
        Vec3 at=player.position();
        MagicNetwork.effect(group.level,MagicNetwork.Effect.METAL_SWORD,at,at.add(0,1,0),player.getId(),-1-index);
    }

    static void tick(ServerPlayer player) {
        Group group = ACTIVE.get(player);
        if (group == null) return;
        if (group.level != player.level() || !player.isAlive() || player.isSpectator()
                || Fullbring.sealed(player) || CurtainVeils.noMagic(player) || !Spellbook.equipped(player, SPELL)) {
            clear(player);
            return;
        }
        long age = group.level.getGameTime() - group.start;
        if (TemporalMagic.locked(player) || age > switch (group.mode) {
            case GATHER, SUSPENDED -> EarthBalance.SWORD_HOLD.get() + (group.rank - 1) * 150;
            case ORBIT -> EarthBalance.SWORD_ORBIT.get() + (group.rank - 1) * 20;
            case FORWARD -> 22;
        }) {
            clear(player);
            return;
        }
        if (group.mode == Mode.GATHER && age >= EarthBalance.SWORD_WINDUP.get()) group.mode = Mode.SUSPENDED;
        if (group.mode == Mode.GATHER && EarthBalance.SWORD_WINDUP.get() >= 20 && !ChargeAnchor.hold(player, group)) { clear(player); return; }
        if (group.mode == Mode.FORWARD) {
            for (int i = 0; i < group.blades.size(); i++) {
                Vec3 from = group.blades.get(i);
                if (from == null) continue;
                Vec3 to = AdvancedMagic.traceAttack(player, from, from.add(group.direction.scale(1.7)));
                var hit = ProjectileUtil.getEntityHitResult(group.level, player, from, to, new AABB(from, to).inflate(.45),
                        target -> target instanceof LivingEntity living && AdvancedMagic.canHit(player, living), .18f);
                                if (hit != null) hit(player, group, (LivingEntity) hit.getEntity(), from);
                if (hit != null || from.distanceToSqr(to) < 2.8) {
                    Vec3 impact = hit != null ? hit.getLocation() : to;
                    group.level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, impact.x, impact.y, impact.z,
                            9, .16, .17, .16, .09);
                    MagicNetwork.effect(player, MagicNetwork.Effect.METAL_SWORD, impact,
                            impact.add(group.direction.scale(.45)), .45f);
                }
                if(hit!=null||from.distanceToSqr(to)<2.8)endVisual(player,group,i);
                else visual(player,to,group.direction,1,i);
                group.blades.set(i, hit != null || from.distanceToSqr(to) < 2.8 ? null : to);
            }
            return;
        }
        for (int i = 0; i <= group.rank; i++) {
            Vec3 at = offset(player, group, i, age);
            Vec3 axis = group.mode == Mode.ORBIT ? at.subtract(player.position()).multiply(1, 0, 1).normalize() : player.getLookAngle();
            if (age % 2 == 0) {
                if (group.mode == Mode.GATHER) {
                    float progress = Math.max(.15f, age / (float) EarthBalance.SWORD_WINDUP.get());
                    visual(player, player.getBoundingBox().getCenter().lerp(at, progress), axis, progress,i);
                    group.level.sendParticles(net.minecraft.core.particles.ParticleTypes.CRIT, at.x, at.y, at.z,
                            3, .14, .18, .14, .03);
                } else visual(player, at, axis, 1,i);
            }
            if (group.mode != Mode.ORBIT || age % 3 != 0) continue;
            for (LivingEntity victim : group.level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(.85),
                    target -> AdvancedMagic.canHit(player, target))) {
                Vec3 center = victim.getBoundingBox().getCenter();
                if (AdvancedMagic.traceAttack(player, at, center).distanceToSqr(center) < .05) hit(player, group, victim, at);
            }
        }
    }

    private static Vec3 offset(ServerPlayer player, Group group, int index, long age) {
        double angle = index * Math.TAU / (group.rank + 1) + age * (group.mode == Mode.ORBIT ? .29 : .037);
        double radius = group.mode == Mode.ORBIT ? 2.25 : 1.17;
        return player.position().add(Math.cos(angle) * radius, 1.42 + .11 * Math.sin(age * .17 + index), Math.sin(angle) * radius);
    }

    private static void hit(ServerPlayer player, Group group, LivingEntity victim, Vec3 from) {
        long now = group.level.getGameTime();
        if (now - group.hits.getOrDefault(victim.getUUID(), now - 12) < 12) return;
        if (ElementalMagic.hit(player, victim, SPELL, EarthBalance.SWORD_DAMAGE.get().floatValue(), false, false, from, 1, false, group.pvpBudget)) {
            group.hits.put(victim.getUUID(), now);
            if (victim instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(player, SPELL);
        }
    }

    private static void visual(ServerPlayer player, Vec3 at, Vec3 axis, float size,int index) {
        MagicNetwork.effect(player, MagicNetwork.Effect.METAL_SWORD, at, at.add(axis.scale(size)), 10+index+size*.1f);
    }
}
