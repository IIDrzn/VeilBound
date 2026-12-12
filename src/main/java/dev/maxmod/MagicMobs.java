package dev.maxmod;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

final class MagicMobs {
    private static final String ENCHANTED = "MaxModMagicMob";

    enum Kind {
        CINDER(net.minecraft.world.entity.EntityTypes.ZOMBIE, "cinder_zombie", "ember_resin", 0xff8a43),
        TIDE(net.minecraft.world.entity.EntityTypes.DROWNED, "tidebound_drowned", "tide_pearl", 0x59edce),
        GALE(net.minecraft.world.entity.EntityTypes.SPIDER, "gale_spider", "phase_thread", 0xd1e2ff),
        RUNE(net.minecraft.world.entity.EntityTypes.SKELETON, "runebone_skeleton", "rune_bone", 0xcb99ff);

        final EntityType<? extends Mob> type;
        final String id;
        final String drop;
        final DustParticleOptions dust;

        Kind(EntityType<? extends Mob> type, String id, String drop, int rgb) {
            this.type = type;
            this.id = id;
            this.drop = drop;
            this.dust = new DustParticleOptions(rgb, 1.1f);
        }
    }

    private MagicMobs() {}

    static void naturalSpawn(FinalizeSpawnEvent event) {
        Mob mob = event.getEntity();
        if (event.isSpawnCancelled() || event.getSpawnType() != EntitySpawnReason.NATURAL
                || mob.level().dimension() != Level.OVERWORLD) return;
        for (Kind kind : Kind.values()) {
            if (mob.getType() == kind.type && mob.getRandom().nextInt(SupernaturalWeather.magicMobOdds(mob,kind)) == 0) {
                enhance(mob, kind);
                return;
            }
        }
    }

    static void enhance(Mob mob, Kind kind) {
        if (mob.getPersistentData().contains(ENCHANTED)) return;
        mob.getPersistentData().putString(ENCHANTED, kind.id);
        mob.setCustomName(Component.translatable("entity.maxmod." + kind.id));
        mob.getAttribute(Attributes.MAX_HEALTH).addOrReplacePermanentModifier(new AttributeModifier(
                MaxMod.id("magic_mob_health"), 8, AttributeModifier.Operation.ADD_VALUE));
        mob.getAttribute(Attributes.MOVEMENT_SPEED).addOrReplacePermanentModifier(new AttributeModifier(
                MaxMod.id("magic_mob_speed"), kind == Kind.GALE ? .23 : .08, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        mob.setHealth(mob.getMaxHealth());
    }

    static Kind kind(net.minecraft.world.entity.Entity entity) {
        String id = entity.getPersistentData().getStringOr(ENCHANTED, "");
        if (id.isEmpty()) return null;
        for (Kind kind : Kind.values()) {
            if (id.equals(kind.id) && entity.getType() == kind.type) return kind;
        }
        return null;
    }

    static void aura(EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob mob) || mob.tickCount % 12 != 0
                || !(mob.level() instanceof ServerLevel level) || !mob.isAlive()) return;
        Kind kind = kind(mob);
        if (kind == null) return;
        var center = mob.getBoundingBox().getCenter();
        level.sendParticles(kind.dust, center.x, center.y, center.z, 4, .38, .44, .38, .025);
    }

    static void attack(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() == 0 || !(event.getEntity() instanceof ServerPlayer player)
                || event.getSource().getEntity() == null) return;
        Kind kind = kind(event.getSource().getEntity());
        if (kind == null || !player.isAlive()) return;
        switch (kind) {
            case CINDER -> player.igniteForSeconds(2);
            case TIDE -> player.setAirSupply(Math.max(-15, player.getAirSupply() - 44));
            case GALE -> AccessoryEffects.protectedEffect(player, new MobEffectInstance(MobEffects.SLOWNESS, 36, 0));
            case RUNE -> AccessoryEffects.protectedEffect(player, new MobEffectInstance(MobEffects.WEAKNESS, 44, 0));
        }
    }

    static void drops(LivingDropsEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)
                || !level.getGameRules().get(GameRules.ENTITY_DROPS)
                || !(event.getSource().getEntity() instanceof ServerPlayer) && !event.isRecentlyHit()) return;
        Kind kind = kind(event.getEntity());
        ItemStack loot;
        if (event.getEntity() instanceof HollowMob hollow) loot = new ItemStack(MaxMod.HOLLOW_DROPS.get(hollow.kind()).get());
        else if (kind != null) loot = new ItemStack(MaxMod.MOB_DROPS.get(kind).get());
        else return;
        var pos = event.getEntity().position();
        var item = new ItemEntity(level, pos.x, pos.y, pos.z, loot);
        item.setDefaultPickUpDelay();
        event.getDrops().add(item);
    }
}
