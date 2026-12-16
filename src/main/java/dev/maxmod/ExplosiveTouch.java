package dev.maxmod;

import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;

final class ExplosiveTouch {
    private static final String MARK = "MaxModExplosiveTouch";
    private static final Map<ServerPlayer, Impact> IMPACTS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Arm> ARMED = new WeakHashMap<>();

    private ExplosiveTouch() {}

    private record Impact(ServerLevel level, LivingEntity target, long at) {}
    private record Arm(ServerLevel level, long until) {}
    private record Charge(ServerLevel level, Vec3 location, ItemStack item, ItemEntity drop) {}

    static boolean detonateIfMarked(ServerPlayer player) {
        UUID token = saved(player, false).read(MARK, UUIDUtil.CODEC).orElse(null);
        if (token == null) return false;
        Charge charge = locate(player, token);
        if (player.isShiftKeyDown()) {
            saved(player, false).remove(MARK);
            if (charge != null) unmark(charge.item());
            tell(player, "reset");
            return true;
        }
        if (charge == null) {
            tell(player, "missing");
            return true;
        }
        saved(player, false).remove(MARK);
        unmark(charge.item());
        if (charge.item().getCount() != 1) {
            tell(player, "stacked");
            return true;
        }
        charge.item().shrink(1);
        if (charge.drop() != null && charge.item().isEmpty()) charge.drop().discard();
        explode(player, charge.level(), charge.location(), false);
        AmonWeaponEquip.externalFireCommitted(player,Spell.EXPLOSIVE_TOUCH);
        MagicCasting.recover(player, Spell.EXPLOSIVE_TOUCH);
        Spellbook.practice(player, Spell.EXPLOSIVE_TOUCH);
        return true;
    }

    private static void unmark(ItemStack item) {
        CompoundTag data = item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        data.remove(MARK);
        if (data.isEmpty()) item.remove(DataComponents.CUSTOM_DATA);
        else item.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
    }

    static void transfer(ServerPlayer player) {
        Impact impact = IMPACTS.get(player);
        if (impact != null && impact.level() != player.level()) IMPACTS.remove(player);
        Arm arm = ARMED.get(player);
        if (arm == null || arm.level() == player.level()) return;
        long remaining = arm.until() - arm.level().getGameTime();
        if (remaining <= 0 || !player.isAlive() || player.isSpectator() || Fullbring.sealed(player)
                || CurtainVeils.noMagic(player) || !Spellbook.alternateEquipped(player,Spell.EXPLOSIVE_TOUCH)) ARMED.remove(player);
        else ARMED.put(player,new Arm(player.level(),player.level().getGameTime()+remaining));
    }

    static void disarmMelee(ServerPlayer player) { ARMED.remove(player); }

    static boolean mark(ServerPlayer player, boolean alternate) {
        if (alternate) {
            MeleeCoatings.select(player, Spell.EXPLOSIVE_TOUCH);
            ARMED.put(player, new Arm(player.level(), player.level().getGameTime() + 120));
            tell(player, "armed");
            return true;
        }
        var item = player.getMainHandItem().isEmpty() ? player.getOffhandItem() : player.getMainHandItem();
        if (item.isEmpty()) {
            tell(player, "hold");
            return false;
        }
        if (item.getCount() != 1) {
            tell(player, "stacked");
            return false;
        }
        CompoundTag itemData = item.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (itemData.contains(MARK)) {
            tell(player, "already_marked");
            return false;
        }
        UUID token = UUID.randomUUID();
        itemData.store(MARK, UUIDUtil.CODEC, token);
        item.set(DataComponents.CUSTOM_DATA, CustomData.of(itemData));
        saved(player, true).store(MARK, UUIDUtil.CODEC, token);
        tell(player, "marked", item.getHoverName());
        return true;
    }

    private static Charge locate(ServerPlayer maker, UUID id) {
        var server = maker.level().getServer();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            var inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                var item = inventory.getItem(i);
                if (has(item, id)) return new Charge(player.level(), player.getBoundingBox().getCenter(), item, null);
            }
            var offhand = player.getOffhandItem();
            if (has(offhand, id)) return new Charge(player.level(), player.getBoundingBox().getCenter(), offhand, null);
        }
        for (ServerLevel level : server.getAllLevels()) {
            for (var entity : level.getAllEntities()) {
                if (entity instanceof ItemEntity drop && drop.isAlive() && has(drop.getItem(), id))
                    return new Charge(level, drop.position(), drop.getItem(), drop);
            }
        }
        return null;
    }

    private static boolean has(ItemStack stack, UUID id) {
        return !stack.isEmpty() && stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY)
                .copyTag().read(MARK, UUIDUtil.CODEC).filter(id::equals).isPresent();
    }

    static void hit(LivingDamageEvent.Post event) {
        if (event.getInflictedDamage() <= 0 || !event.getSource().is(DamageTypes.PLAYER_ATTACK)
                || !(event.getSource().getDirectEntity() instanceof ServerPlayer player)) return;
        Arm arm = ARMED.get(player);
        if (arm == null || arm.level() != player.level() || arm.until() < arm.level().getGameTime()
                || Fullbring.sealed(player) || !Spellbook.alternateEquipped(player, Spell.EXPLOSIVE_TOUCH)
                || !AdvancedMagic.canHit(player, event.getEntity())) return;
        ARMED.remove(player);
        IMPACTS.put(player, new Impact(arm.level(), event.getEntity(), arm.level().getGameTime() + 11));
        MagicCasting.recover(player, Spell.EXPLOSIVE_TOUCH);
    }

    static void tick(ServerPlayer player) {
        Impact impact = IMPACTS.get(player);
        if (impact == null) return;
        if (player.level() != impact.level() || !player.isAlive() || Fullbring.sealed(player)) {
            IMPACTS.remove(player);
            return;
        }
        if (impact.at() > impact.level().getGameTime()) return;
        IMPACTS.remove(player);
        explode(player, impact.level(), impact.target().getBoundingBox().getCenter(), true);
        AmonWeaponEquip.externalFireCommitted(player,Spell.EXPLOSIVE_TOUCH);
        Spellbook.practice(player, Spell.EXPLOSIVE_TOUCH);
    }

    private static void explode(ServerPlayer player, ServerLevel level, Vec3 at, boolean melee) {
        double radius = melee ? 2.85 : 4.5;
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.EXPLOSION_EMITTER,
                at.x, at.y, at.z, 1, 0, 0, 0, 0);
        level.sendParticles(net.minecraft.core.particles.ParticleTypes.SMOKE,
                at.x, at.y, at.z, 18, .6, .5, .6, .07);
        level.playSound(null, BlockPos.containing(at), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 1.35f, 1.26f);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, new AABB(at, at).inflate(radius),
                candidate -> AdvancedMagic.canHit(player, candidate))) {
            double distance = at.distanceTo(target.getBoundingBox().getCenter());
            if (distance > radius || ExpansionMagic.shielded(level, player, at, target)) continue;
            var source = AdvancedMagic.damage(level, HuecoMagic.CERO_DAMAGE, player, at);
            boolean landed = AmonCombat.fireHit(target,source,()->target.hurtServer(level, source, Spell.EXPLOSIVE_TOUCH.damage(player, (float) (17 - distance * 1.65), target)));
            if (landed) {
                Vec3 push = target.position().subtract(at).normalize().scale(.36);
                target.push(push.x, .13, push.z);
                target.hurtMarked = true;
            }
        }
        if (player.level() != level || !player.mayBuild()) return;
        var center = BlockPos.containing(at);
        int r = (int) Math.ceil(radius);
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-r, -r, -r), center.offset(r, r, r))) {
            if (Vec3.atCenterOf(pos).distanceToSqr(at) <= radius * radius) FracturedTerrain.fracture(player, pos, 120);
        }
    }

    static void prune(ServerPlayer player) {
        if (!Spellbook.alternateEquipped(player, Spell.EXPLOSIVE_TOUCH)) clear(player);
    }

    static void clear(ServerPlayer player) {
        ARMED.remove(player);
        IMPACTS.remove(player);
    }

    private static CompoundTag saved(ServerPlayer player, boolean create) {
        var saved = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        if (create) player.getPersistentData().put("PlayerPersisted", saved);
        return saved;
    }

    private static void tell(ServerPlayer player, String key, Object... args) {
        player.sendSystemMessage(Component.translatable("message.maxmod.explosive_touch." + key, args), true);
    }
}
