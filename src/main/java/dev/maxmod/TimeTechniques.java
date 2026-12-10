package dev.maxmod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.StemBlock;
import net.minecraft.world.level.block.SweetBerryBushBlock;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class TimeTechniques {
    private static final net.minecraft.resources.Identifier SLOW_MODIFIER = MaxMod.id("time_slow");
    private static final net.minecraft.resources.Identifier FAST_MODIFIER = MaxMod.id("time_accelerate");
    private static final Map<LivingEntity, Mark> SLOW = new WeakHashMap<>();
    private static final Map<LivingEntity, Mark> AGING = new WeakHashMap<>();
    private static final Map<ServerLevel, List<Zone>> ZONES = new WeakHashMap<>();
    private static final Map<LivingEntity, ServerLevel> BOOSTED = new WeakHashMap<>();
    private static final int RANGE = 8;

    private record Mark(ServerPlayer caster, ServerLevel level, long starts, long ends, PvPBalance.Cast budget) {}
    private record Zone(ServerPlayer caster, Vec3 center, long ends) {}

    private TimeTechniques() {}

    static boolean cast(ServerPlayer player, Spell spell) {
        long now = player.level().getGameTime();
        if (spell == Spell.TIME_ACCELERATE) {
            var zones = ZONES.computeIfAbsent(player.level(), key -> new ArrayList<>());
            if (zones.size() >= 8) return false;
            zones.add(new Zone(player, player.position(), now + Spellbook.duration(player, spell, 180)));
            cue(player, player.position(), player.position().add(0, 1, 0), RANGE);
            return true;
        }
        var target = ElementalMagic.aimed(player, 17);
        if (target == null) return false;
        if (spell == Spell.TIME_SLOW) {
            int duration = target instanceof ServerPlayer ? 40 : Spellbook.duration(player, spell, 85);
            SLOW.put(target, new Mark(player, player.level(), now, now + duration, null));
            if (target instanceof ServerPlayer) modifier(target, SLOW_MODIFIER, -.95, true);
            target.setDeltaMovement(target.getDeltaMovement().scale(.05));
            target.hurtMarked = true;
            if (target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(player, spell);
        } else AGING.put(target, new Mark(player, player.level(), now, now + 100, new PvPBalance.Cast(spell)));
        cue(player, target.position(), target.position().add(0, target.getBbHeight(), 0), spell == Spell.TIME_SLOW ? -1 : -2);
        return true;
    }

    public static boolean skipMobTick(Entity entity) {
        if (!(entity instanceof LivingEntity living) || entity instanceof ServerPlayer) return false;
        var mark = SLOW.get(living);
        if (mark == null || living.level() != mark.level || !living.isAlive()) return false;
        long now = mark.level.getGameTime();
        return now < mark.ends && (now - mark.starts) % 20 != 0;
    }

    static boolean accelerating(ServerPlayer player) {
        return BOOSTED.get(player) == player.level() && !SLOW.containsKey(player);
    }

    private static void modifier(LivingEntity target, net.minecraft.resources.Identifier id, double factor, boolean apply) {
        if (target.getAttribute(Attributes.MOVEMENT_SPEED) != null) {
            var speed = target.getAttribute(Attributes.MOVEMENT_SPEED);
            if (apply) speed.addOrUpdateTransientModifier(new AttributeModifier(id, factor, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            else speed.removeModifier(id);
        }
        var attack = target.getAttribute(Attributes.ATTACK_SPEED);
        if (attack != null) {
            if (apply) attack.addOrUpdateTransientModifier(new AttributeModifier(id, factor, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
            else attack.removeModifier(id);
        }
    }

    private static boolean valid(LivingEntity target, Mark mark, long now) {
        return target.isAlive() && target.level() == mark.level && mark.caster.isAlive() && mark.caster.level() == mark.level
                && now < mark.ends && AdvancedMagic.canHit(mark.caster, target);
    }

    static void tick(ServerLevel level) {
        long now = level.getGameTime();
        for (var entry : Map.copyOf(SLOW).entrySet()) {
            var mark = entry.getValue();
            if (mark.level != level) continue;
            var target = entry.getKey();
            if (!valid(target, mark, now)) {
                SLOW.remove(target, mark);
                modifier(target, SLOW_MODIFIER, 0, false);
            } else if ((now - mark.starts) % 12 == 0) {
                cue(mark.caster, target.position(), target.position().add(0, 1, 0), -1);
            }
        }
        for (var entry : Map.copyOf(AGING).entrySet()) {
            var mark = entry.getValue();
            if (mark.level != level) continue;
            var target = entry.getKey();
            if (!valid(target, mark, now)) {
                AGING.remove(target, mark);
                continue;
            }
            long age = now - mark.starts;
            if (TemporalMagic.frozen(target) || age % 10 != 0) continue;
            if (target instanceof AgeableMob animal && animal.getAge() < 0) animal.setAge(Math.min(0, animal.getAge() + 6000));
            AccessoryEffects.protectedEffect(target, new MobEffectInstance(MobEffects.WEAKNESS, 16, age < 50 ? 0 : 1));
            if (age >= 20 && age % 20 == 0
                    && ElementalMagic.hit(mark.caster, target, Spell.ACCELERATED_AGING, target instanceof ServerPlayer ? 2 : 4,
                            false, false, target.position(), 1, false, mark.budget())
                    && target instanceof net.minecraft.world.entity.monster.Enemy)
                Spellbook.practice(mark.caster, Spell.ACCELERATED_AGING);
            cue(mark.caster, target.position(), target.position().add(0, 1, 0), -2);
        }
        var zones = ZONES.get(level);
        if (zones != null) {
            zones.removeIf(zone -> zone.ends <= now || !zone.caster.isAlive() || zone.caster.level() != level
                    || CurtainVeils.noMagic(zone.caster));
            if (zones.isEmpty()) ZONES.remove(level);
        }
        var hit = new java.util.HashSet<LivingEntity>();
        if (zones != null) for (var zone : zones) speedUp(level, zone, now, hit);
        for (var entry : Map.copyOf(BOOSTED).entrySet()) {
            if (entry.getValue() != level || hit.contains(entry.getKey())) continue;
            modifier(entry.getKey(), FAST_MODIFIER, 0, false);
            BOOSTED.remove(entry.getKey());
        }
    }

    private static void speedUp(ServerLevel level, Zone zone, long now, java.util.Set<LivingEntity> hit) {
        if (now % 8 == 0) cue(zone.caster, zone.center, zone.center.add(0, 1, 0), RANGE);
        AABB bounds = new AABB(zone.center, zone.center).inflate(RANGE, 4, RANGE);
        for (var entity : level.getEntitiesOfClass(LivingEntity.class, bounds, target -> target.isAlive()
                && !target.isSpectator() && !SLOW.containsKey(target)
                && !TemporalMagic.frozen(target) && !CurtainVeils.noMagic(target))) {
            if (!hit.add(entity)) continue;
            if (BOOSTED.put(entity, level) != level) modifier(entity, FAST_MODIFIER, 1.15, true);
            if (entity instanceof AgeableMob animal) {
                int age = animal.getAge();
                if (age < 0) {
                    animal.setAge(Math.min(0, age + 160));
                    Spellbook.practice(zone.caster, Spell.TIME_ACCELERATE);
                } else if (age > 0) animal.setAge(Math.max(0, age - 160));
            }
        }
        if (!zone.caster.mayBuild()) return;
        BlockPos origin = BlockPos.containing(zone.center);
        var random = level.getRandom();
        for (int trial = 0; trial < 110; trial++) {
            BlockPos pos = origin.offset(random.nextInt(17) - 8, random.nextInt(6) - 3, random.nextInt(17) - 8);
            if (!level.hasChunkAt(pos) || !level.mayInteract(zone.caster, pos) || TemporalMagic.blockDelay(level, pos) > 0
                    || CurtainVeils.noMagic(level, Vec3.atCenterOf(pos))) continue;
            var state = level.getBlockState(pos);
            var block = state.getBlock();
            if (!(block instanceof CropBlock || block instanceof StemBlock || block instanceof NetherWartBlock
                    || block instanceof CocoaBlock || block instanceof SweetBerryBushBlock)) continue;
            if (net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.event.level.block.BreakBlockEvent(
                    level, pos, state, zone.caster)).isCanceled()) continue;
            for (int i = 0; i < 9; i++) {
                state = level.getBlockState(pos);
                if (state.getBlock() != block || !state.isRandomlyTicking()) break;
                state.randomTick(level, pos, random);
            }
            if (state != level.getBlockState(pos)) Spellbook.practice(zone.caster, Spell.TIME_ACCELERATE);
        }
    }

    static void clear(ServerPlayer player) {
        for(var zones: ZONES.values())zones.removeIf(zone -> zone.caster == player);
        for(var entry:Map.copyOf(SLOW).entrySet())if(entry.getKey()==player||entry.getValue().caster==player){
            if(SLOW.remove(entry.getKey(),entry.getValue()))modifier(entry.getKey(),SLOW_MODIFIER,0,false);
        }
        AGING.entrySet().removeIf(entry -> entry.getKey()==player||entry.getValue().caster==player);
        BOOSTED.remove(player);modifier(player,FAST_MODIFIER,0,false);
    }

    private static void cue(ServerPlayer owner, Vec3 start, Vec3 end, float scale) {
        MagicNetwork.effect(owner, MagicNetwork.Effect.TIME_FIELD, start, end, scale);
    }
}
