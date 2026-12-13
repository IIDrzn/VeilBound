package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class VampireMagic {
    private static final String VAMPIRE = "MaxModVampire";
    private static final String WAS_BAT = "MaxModVampireWasBat";
    private static final String BLOOD = "MaxModVampireBlood";
    private static final int MAX_BLOOD = 20;
    private static final Map<ServerPlayer, Bat> BATS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Drain> DRAINS = new WeakHashMap<>();
    private static final Map<Mob, Long> FROZEN = new WeakHashMap<>();

    private VampireMagic() {}

    private record Bat(ServerLevel level, boolean mayFly, boolean flying, float speed) {}
    private record Drain(Mob target, long until) {}

    private static CompoundTag saved(ServerPlayer player, boolean create) {
        var tag = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        if (create) player.getPersistentData().put("PlayerPersisted", tag);
        return tag;
    }

    static boolean owned(ServerPlayer player) { return saved(player, false).getBooleanOr(VAMPIRE, false); }
    static boolean vampire(ServerPlayer player) { return owned(player)&&Spellbook.presetContains(player,Spell.BLOOD_SUCK,Spell.FREEZING_GRASP); }
    static int blood(ServerPlayer player) { return Math.clamp(saved(player, false).getIntOr(BLOOD, 0), 0, MAX_BLOOD); }

    static void sync(ServerPlayer player) {
        PacketDistributor.sendToPlayer(player, new MagicNetwork.VampireStatus(vampire(player) ? blood(player) : -1));
    }

    private static void blood(ServerPlayer player, int value) {
        int next = Math.clamp(value, 0, MAX_BLOOD);
        if (blood(player) == next) return;
        saved(player, true).putInt(BLOOD, next);
        sync(player);
    }

    static void spendBlood(ServerPlayer player, int cost) {
        blood(player, blood(player) - cost);
    }

    static void eatGem(ServerPlayer player) {
        if (vampire(player)) blood(player, blood(player) + 5);
    }

    static boolean awaken(ServerPlayer player) {
        if (HeavenlyRestriction.active(player)||owned(player)) return false;
        var tag = saved(player, true);
        tag.putBoolean(VAMPIRE, true);
        tag.putInt(BLOOD, 12);
        player.sendSystemMessage(Component.translatable("message.maxmod.vampire.awakened"), false);
        Spellbook.sync(player);
        sync(player);
        Vec3 center = player.position();
        MagicNetwork.effect(player, MagicNetwork.Effect.VAMPIRE_AWAKEN, center, center.add(0, 3, 0));
        return true;
    }

    static boolean cleanse(ServerPlayer player) {
        if (!owned(player)) return false;
        clear(player);
        var data = saved(player, false);
        data.remove(VAMPIRE);
        data.remove(BLOOD);
        player.getFoodData().setFoodLevel(17);
        Spellbook.forget(player, java.util.List.of(Spell.BLOOD_SUCK, Spell.FREEZING_GRASP));
        sync(player);
        player.sendSystemMessage(Component.translatable("message.maxmod.vampire.cleansed"), true);
        return true;
    }

    static void maskDamage(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() <= 0 || !(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()
                || owned(player) || !player.getItemBySlot(EquipmentSlot.HEAD).is(MaxMod.VAMPIRE_MASK.get())) return;
        if (awaken(player)) player.setItemSlot(EquipmentSlot.HEAD, net.minecraft.world.item.ItemStack.EMPTY);
    }

    static void drops(LivingDropsEvent event) {
        if (!(event.getEntity() instanceof net.minecraft.world.entity.npc.villager.Villager villager)
                || !(event.getSource().getEntity() instanceof ServerPlayer) || villager.getRandom().nextInt(700) != 0) return;
        event.getDrops().add(new net.minecraft.world.entity.item.ItemEntity(villager.level(), villager.getX(), villager.getY(),
                villager.getZ(), new net.minecraft.world.item.ItemStack(MaxMod.VAMPIRE_MASK.get())));
    }

    static void killed(LivingDeathEvent event) {
        if (event.getSource().getEntity() instanceof ServerPlayer player && vampire(player)
                && event.getEntity() instanceof Mob mob && hasBlood(mob)) blood(player, blood(player) + 2);
    }

    private static boolean hasBlood(Mob mob) {
        return !mob.is(EntityTypeTags.UNDEAD) && mob.getType() != EntityTypes.IRON_GOLEM
                && mob.getType() != EntityTypes.SNOW_GOLEM && !(mob instanceof ShadowClone);
    }

    static boolean cast(ServerPlayer player, Spell spell) {
        if (!vampire(player) || BATS.containsKey(player)) return false;
        Vec3 eyes = player.getEyePosition();
        Vec3 end = AdvancedMagic.traceAttack(player, eyes, eyes.add(player.getLookAngle().scale(5.5)));
        var hit = ProjectileUtil.getEntityHitResult(player.level(), player, eyes, end, new AABB(eyes, end).inflate(.5),
                entity -> entity instanceof Mob mob && AdvancedMagic.canHit(player, mob)
                        && (spell == Spell.FREEZING_GRASP || hasBlood(mob)), .3f);
        if (hit == null) return false;
        Mob mob = (Mob) hit.getEntity();
        ServerLevel level = player.level();
        long now = level.getGameTime();
        Vec3 at = mob.getBoundingBox().getCenter();
        if (spell == Spell.BLOOD_SUCK) {
            if (DRAINS.containsKey(player) || blood(player) == MAX_BLOOD) return false;
            DRAINS.put(player, new Drain(mob, now + 28));
            FROZEN.put(mob, Math.max(FROZEN.getOrDefault(mob, 0L), now + 28));
            mob.setDeltaMovement(Vec3.ZERO);
            mob.hurtMarked = true;
            MagicNetwork.effect(player, MagicNetwork.Effect.VAMPIRE_DRAIN, eyes, at);
        } else {
            if (!mob.hurtServer(level, level.damageSources().freeze(), spell.damage(14, mob))) return false;
            int duration = Spellbook.duration(player, spell, 60);
            FROZEN.put(mob, Math.max(FROZEN.getOrDefault(mob, 0L), now + duration));
            if (mob instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(player, spell);
            mob.setDeltaMovement(Vec3.ZERO);
            mob.hurtMarked = true;
            level.playSound(null, mob.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 1, .59f);
            MagicNetwork.effect(player, MagicNetwork.Effect.VAMPIRE_ICE, at, at.add(0, 1, 0), mob.getBbHeight());
        }
        return true;
    }

    static void freeze(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)) return;
        Long until = FROZEN.get(mob);
        if (until == null) return;
        if (!mob.isAlive() || level.getGameTime() >= until) FROZEN.remove(mob);
        else {
            mob.setDeltaMovement(Vec3.ZERO);
            mob.hurtMarked = true;
            event.setCanceled(true);
        }
    }

    static void prune(ServerPlayer player){if(!vampire(player))clear(player);sync(player);}
    static void transfer(ServerPlayer player) {
        Bat old=BATS.get(player);
        if(old==null||old.level()==player.level())return;
        if(!vampire(player)||!player.isAlive()||player.isSpectator()||Fullbring.sealed(player)
                ||blood(player)<=0||CurtainVeils.noMagic(player)||player.level().dimension()==SpacePlanets.LEVEL
                ||old.level().dimension()==SpacePlanets.LEVEL){
            if(player.level().dimension()==SpacePlanets.LEVEL)
                SpacePlanets.correctReturnFlight(player,old.mayFly(),old.flying(),old.speed());
            land(player);return;
        }
        BATS.put(player,new Bat(player.level(),old.mayFly(),old.flying(),old.speed()));
    }

    static void tick(ServerPlayer player) {
        transfer(player);
        if(!vampire(player)){clear(player);return;}
        Bat bat = BATS.get(player);
        if (bat != null && (player.level() != bat.level() || !player.isAlive() || player.isSpectator()
                || Fullbring.sealed(player) || blood(player) <= 0)) land(player);
        if (!vampire(player) || !player.isAlive() || player.isSpectator()) return;
        ServerLevel level = player.level();
        long now = level.getGameTime();
        // Preserve vanilla sprinting while keeping food-based healing out of the blood economy.
        player.getFoodData().setFoodLevel(17);
        player.getFoodData().setSaturation(0);
        if (now % 20 == 0 && level.dimensionType().hasSkyLight() && level.isBrightOutside() && !level.isRaining()
                && level.canSeeSky(BlockPos.containing(player.getEyePosition()))) {
            player.igniteForSeconds(1.25f);
            player.hurtServer(level, level.damageSources().onFire(), 2);
        }
        if (now % 30 == 0 && !player.isOnFire() && blood(player) > 0 && player.getHealth() < player.getMaxHealth()) {
            player.heal(AccessoryRolls.heal(player, 2.5f));
            blood(player, blood(player) - 1);
        }
        if (BATS.containsKey(player)) {
            if (now % 120 == 0) blood(player, blood(player) - 1);
            if (now % 4 == 0) {
                Vec3 at = player.position();
                MagicNetwork.effect(player, MagicNetwork.Effect.VAMPIRE_BAT, at, at.add(player.getLookAngle()));
            }
        }
        Drain drain = DRAINS.get(player);
        if (drain != null && now >= drain.until()) {
            DRAINS.remove(player);
            Mob mob = drain.target();
            if (mob.level() == level && player.distanceToSqr(mob) <= 36 && player.hasLineOfSight(mob)
                    && QuincyMagic.damage(player, Spell.BLOOD_SUCK, mob, 7, player.getEyePosition())) {
                int previous = blood(player);
                blood(player, previous + 6 + Spellbook.rank(player, Spell.BLOOD_SUCK));
                if (blood(player) > previous) Spellbook.practice(player, Spell.BLOOD_SUCK);
                MagicNetwork.effect(player, MagicNetwork.Effect.VAMPIRE_DRAIN, player.getEyePosition(), mob.getBoundingBox().getCenter());
            }
        }
    }

    static boolean batJump(ServerPlayer player) {
        if (BATS.containsKey(player)) return true;
        if (!vampire(player) || player.onGround() || player.isFallFlying() || player.isPassenger()
                || player.isInWater() || player.isSpectator() || Fullbring.sealed(player)) return false;
        if (blood(player) < 2 || AscendedMagic.entering(player) || HollowRebirth.active(player)) return false;
        AscendedMagic.end(player);
        BloodMagic.end(player);
        HollowMagic.end(player);
        SaiyanMagic.end(player);
        QuincyMagic.endForm(player);
        Fullbring.endMantle(player);
        KiMagic.endFlight(player);
        MagicCasting.interruptCast(player);
        saved(player, true).putBoolean(WAS_BAT, true);
        var abilities = player.getAbilities();
        BATS.put(player, new Bat(player.level(), abilities.mayfly, abilities.flying, abilities.getFlyingSpeed()));
        abilities.mayfly = true;
        abilities.flying = true;
        abilities.setFlyingSpeed(.0875f);
        player.onUpdateAbilities();
        player.fallDistance = 0;
        net.minecraft.world.entity.ai.attributes.AttributeInstance scale = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE);
        if (scale != null) scale.addOrUpdateTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                MaxMod.id("vampire_bat"), -.60, net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        blood(player, blood(player) - 1);
        Vec3 at = player.position();
        MagicNetwork.effect(player, MagicNetwork.Effect.VAMPIRE_BAT, at, at.add(player.getLookAngle()));
        return true;
    }

    static boolean bat(ServerPlayer player) { return BATS.containsKey(player); }

    static void land(ServerPlayer player) {
        Bat bat = BATS.remove(player);
        if (bat == null) return;
        saved(player, false).remove(WAS_BAT);
        var abilities = player.getAbilities();
        abilities.mayfly = bat.mayFly() || player.isCreative() || player.isSpectator();
        abilities.flying = abilities.mayfly && bat.flying();
        abilities.setFlyingSpeed(bat.speed());
        player.onUpdateAbilities();
        var scale = player.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.SCALE);
        if (scale != null) scale.removeModifier(MaxMod.id("vampire_bat"));
        player.fallDistance = 0;
        Vec3 at = player.position();
        MagicNetwork.effect(player, MagicNetwork.Effect.VAMPIRE_BAT_END, at, at.add(0, 1, 0));
    }

    static void clear(ServerPlayer player) {
        land(player);
        DRAINS.remove(player);
    }

    static void recoverLogin(ServerPlayer player) {
        var data = saved(player, false);
        if (!data.getBooleanOr(WAS_BAT, false)) return;
        data.remove(WAS_BAT);
        var abilities = player.getAbilities();
        abilities.mayfly = player.isCreative() || player.isSpectator();
        abilities.flying = player.isSpectator();
        abilities.setFlyingSpeed(.05f);
        player.onUpdateAbilities();
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) clear(player);
    }
}
