package dev.maxmod;

import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;

final class FireAvatar {
    private static final String STRIKE = "veil_fire_avatar_strike";
    private static final String NEXT = "veil_fire_avatar_next";
    private static final String PHASE = "veil_fire_avatar_phase";
    private static final String CLONE_OWNER = "veil_fire_avatar_clone_owner";
    private static final String CLONE_EXPIRES = "veil_fire_avatar_clone_expires";
    private static final java.util.Map<Mob, Projectile> PROJECTILES = new java.util.WeakHashMap<>();
    private record Projectile(Vec3 position, Vec3 motion, int remaining, float radius, float damage, Spell spell,CombatInteractions.Budget contact) {}

    private FireAvatar() {}

    static void prepare(Mob mob) {
        mob.setCustomName(net.minecraft.network.chat.Component.translatable("entity.maxmod.flame_avatar"));
        mob.setCustomNameVisible(true);
        mob.getAttribute(Attributes.MAX_HEALTH).setBaseValue(FireBalance.AVATAR_MAX_HEALTH.get());
        mob.setHealth(mob.getMaxHealth());
        mob.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.NETHERITE_SWORD));
        mob.setDropChance(EquipmentSlot.MAINHAND, 0);
    }

    static void arrival(ServerLevel level, Mob mob, Vec3 altar) {
        Vec3 at = mob.position();
        mob.getPersistentData().putLong(NEXT, level.getGameTime() + 42);
        effect(level, MagicNetwork.Effect.FIRE_AVATAR_RISE, at, at.add(0, 8, 0), mob.getId(), -2.4f);
        effect(level, MagicNetwork.Effect.FLAME_TRAIL, altar, at, -1, -1.8f);
    }

    static void tick(ServerLevel level, Mob mob, List<ServerPlayer> party, long now) {
        Vec3 at = mob.position();
        effect(level, MagicNetwork.Effect.INFERNAL_BODY, at, at.add(0, mob.getBbHeight(), 0), mob.getId(), -1.35f);
        if(CombatClashes.busy(mob)){mob.getNavigation().stop();mob.setDeltaMovement(Vec3.ZERO);return;}
        if (party.isEmpty() || !(mob.getTarget() instanceof ServerPlayer target)) return;
        var data = mob.getPersistentData();
        int attackCount = attackCount(mob.getHealth() / mob.getMaxHealth());
        if (mob instanceof FlameAvatarMob avatar) avatar.setFirePhase(attackCount == 3 ? 1 : attackCount == 6 ? 2 : 3);
        int attack = Math.floorMod(data.getIntOr(STRIKE, 0), attackCount);
        int phase = data.getIntOr(PHASE, 0);
        if (now < data.getLongOr(NEXT, 0)) {
            if (attack == 5 && phase == 1) shields(level, mob);
            return;
        }
        Vec3 from = at.add(0, mob.getBbHeight() * .68, 0);
        Vec3 aim = target.getBoundingBox().getCenter();
        if (phase == 0) {
            data.putDouble("fire_target_x", aim.x);
            data.putDouble("fire_target_y", aim.y);
            data.putDouble("fire_target_z", aim.z);
            data.putInt(PHASE, 1);
            data.putLong(NEXT, now + (attack == 7 ? FireBalance.AVATAR_NOVA_WINDUP.get() : FireBalance.AVATAR_WINDUP.get()));
            effect(level, attack == 7 ? MagicNetwork.Effect.ELEMENTAL_ORB : MagicNetwork.Effect.FLAME_TRAIL,
                    attack == 7 ? from.add(0, 3, 0) : from, attack == 7 ? from.add(2.5, 3, 0) : aim, -1, -2);
            return;
        }
        Vec3 marked = new Vec3(data.getDoubleOr("fire_target_x", aim.x), data.getDoubleOr("fire_target_y", aim.y),
                data.getDoubleOr("fire_target_z", aim.z));
        data.putInt(PHASE, 0);
        data.putInt(STRIKE, (attack + 1) % attackCount);
        data.putLong(NEXT, now + (mob.getHealth() < mob.getMaxHealth() * .5
                ? FireBalance.AVATAR_FAST_RECOVERY.get() : FireBalance.AVATAR_RECOVERY.get()));
        switch (attack) {
            case 0 -> launch(mob, from, marked, Spell.FIREBALL);
            case 1 -> {
                float radius = 5.5f;
                effect(level, MagicNetwork.Effect.FIRE_PALM_RING, at, at.add(0, 1, 0), -1, -radius);
                for (ServerPlayer member : party)
                    if (member.position().distanceToSqr(at) <= radius * radius) hit(level, mob, member, 8);
            }
            case 2 -> launch(mob, from, marked, Spell.FLAME_BLADE);
            case 3 -> {
                Vec3 direction = marked.subtract(from).normalize();
                mob.setDeltaMovement(direction.x * 1.25, .18, direction.z * 1.25);
                for (int i = 1; i <= 4; i++) burst(level, mob, party, from.lerp(marked, i / 4.0), 1.6, 6);
            }
            case 4 -> {
                int existing = level.getEntitiesOfClass(Mob.class, mob.getBoundingBox().inflate(14), clone ->
                        clone.getPersistentData().read(CLONE_OWNER, net.minecraft.core.UUIDUtil.CODEC)
                                .filter(mob.getUUID()::equals).isPresent()).size();
                for (int i = 0; i < 4; i++) {
                    if (i + existing >= 4) break;
                    double angle = i * Math.PI / 2;
                    Vec3 point = at.add(Math.cos(angle) * 2.5, 0, Math.sin(angle) * 2.5);
                    summon(level, mob, target, point, now);
                }
            }
            case 5 -> shields(level, mob);
            case 6 -> {
                Vec3 above = marked.add(0, 2.6, 0);
                var box = mob.getBoundingBox().move(above.subtract(at));
                if (level.getWorldBorder().isWithinBounds(box) && level.noCollision(mob, box)
                        && !CurtainVeils.noMagic(level, above)) mob.snapTo(above.x, above.y, above.z, mob.getYRot(), 0);
                effect(level, MagicNetwork.Effect.TRANSMISSION_ECHO, at, at.add(0, 0, 1), -1, 1);
                launch(mob, mob.position().add(0, .55, 0), marked, Spell.FLAME_MIRAGE);
            }
            case 7 -> launch(mob, from.add(0, 3, 0), marked, Spell.SUPER_NOVA);
            default -> {}
        }
    }

    private static void launch(Mob mob, Vec3 start, Vec3 end, Spell spell) {
        Vec3 direction = end.subtract(start).normalize();
        if (direction.lengthSqr() < .01) direction = mob.getLookAngle();
        PROJECTILES.put(mob, switch (spell) {
            case SUPER_NOVA -> new Projectile(start, direction.scale(.69), 34, 1.65f,13,spell,budget(mob,spell,13));
            case FLAME_BLADE -> new Projectile(start, direction.scale(1.7), 11, 2.5f,11,spell,budget(mob,spell,11));
            case FLAME_MIRAGE -> new Projectile(start, direction.scale(.75), 12, .48f,9,spell,budget(mob,spell,9));
            default -> new Projectile(start, direction.scale(1.15), 34, .46f,8,spell,budget(mob,spell,8));
        });
    }

    private static CombatInteractions.Budget budget(Mob mob,Spell spell,float strength){var b=new CombatInteractions.Budget(mob,strength);b.spell=spell;b.contest=spell==Spell.SUPER_NOVA;return b;}
    static void collectContacts(ServerLevel level,List<CombatInteractions.Contact> contacts){for(var entry:PROJECTILES.entrySet()){
        Mob mob=entry.getKey();Projectile shot=entry.getValue();if(mob.level()!=level||!mob.isAlive())continue;
        var party=TrialAltar.fireParty(level,mob);if(party.isEmpty())continue;
        CombatInteractions.register(contacts,shot,shot.contact(),mob,new CombatInteractions.Profile(CombatInteractions.Delivery.PROJECTILE,CombatInteractions.Material.FIRE),
            shot.position(),shot.motion(),shot.radius(),()->CombatInteractions.travelLimit(mob,shot.position(),shot.motion(),shot.radius(),shot.radius()+1,e->e instanceof ServerPlayer p&&party.contains(p)));
    }}
    static void consumeContacts(ServerLevel level,java.util.Set<Object> consumed){PROJECTILES.entrySet().removeIf(e->e.getKey().level()==level&&consumed.contains(e.getValue()));}
    static void advanceContacts(ServerLevel level){for(Mob mob:new java.util.ArrayList<>(PROJECTILES.keySet())){
        if(mob.level()!=level)continue;var party=TrialAltar.fireParty(level,mob);
        if(!mob.isAlive()||party.isEmpty())PROJECTILES.remove(mob);else if(!TemporalMagic.frozen(mob))advanceProjectile(level,mob,party);
    }}
    private static void advanceProjectile(ServerLevel level, Mob mob, List<ServerPlayer> party) {
        Projectile shot = PROJECTILES.get(mob);
        if(shot==null)return;
        if(shot.contact().cancelled){PROJECTILES.remove(mob);return;}
        if(shot.contact().held)return;
        Vec3 from = shot.position(), desired = from.add(shot.motion());
        if (!level.hasChunkAt(net.minecraft.core.BlockPos.containing(desired))) {
            PROJECTILES.remove(mob);
            return;
        }
        var trace = level.clip(new net.minecraft.world.level.ClipContext(from, desired,
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, mob));
        Vec3 end = trace.getLocation();
        Vec3 ward = CurtainVeils.projectileHit(level, from, end);
        if (ward != null) end = ward;
        boolean impact = end.distanceToSqr(desired) > .001 || shot.remaining() <= 1;
        boolean blade = shot.spell() == Spell.FLAME_BLADE;
        boolean nova = shot.spell() == Spell.SUPER_NOVA;
        if (ward == null && blade) {
            Vec3 facing = shot.motion().normalize();
            for (ServerPlayer member : party) {
                if (FireCrescent.crosses(member, from, end, facing, shot.radius())) {
                    hit(level, mob, member, shot.damage());
                    impact = true;
                }
            }
        } else if (ward == null) {
            double nearest = from.distanceToSqr(end);
            for (ServerPlayer member : party) {
                var hitbox = member.getBoundingBox().inflate(shot.radius());
                Vec3 contact = hitbox.contains(from) ? from : hitbox.clip(from, end).orElse(null);
                if (contact == null || contact.distanceToSqr(from) > nearest) continue;
                nearest = contact.distanceToSqr(from);
                end = contact;
                impact = true;
            }
        }
        if (blade) effect(level, MagicNetwork.Effect.FIRE_CRESCENT, from, end.add(shot.motion().normalize().scale(.031)), -1, -shot.radius());
        else if (nova) effect(level, MagicNetwork.Effect.ELEMENTAL_ORB, end, end.add(shot.radius(), 0, 0), mob.getId(), -2);
        else effect(level, MagicNetwork.Effect.FIREBALL_SHELL, from, end, -1, -shot.radius() / .24f);
        if (!impact) {
            PROJECTILES.put(mob, new Projectile(end, shot.motion(), shot.remaining() - 1, shot.radius(),shot.damage(),shot.spell(),shot.contact()));
            return;
        }
        PROJECTILES.remove(mob);
        if (!blade && ward == null && !CurtainVeils.noMagic(level, end)) {
            burst(level, mob, party, end, nova ? 7 : 2.5, shot.damage());
            if (nova) effect(level, MagicNetwork.Effect.NOVA_RING, end, end.add(0, 1, 0), -1, -9.45f);
        }
    }

    static int attackCount(float remainingHealth) {
        double second = FireBalance.AVATAR_PHASE_TWO.get();
        return remainingHealth < (float) Math.min(second, FireBalance.AVATAR_PHASE_THREE.get()) ? 8
                : remainingHealth < (float) second ? 6 : 3;
    }

    static void defend(LivingIncomingDamageEvent event) {
        var entity = event.getEntity();
        if (event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_FIRE) || event.getSource().is(ElementalMagic.BLACK_FLAME_DAMAGE)) {
            event.setCanceled(true);
            return;
        }
        var data = entity.getPersistentData();
        if (data.getIntOr(STRIKE, 0) != 5 || data.getIntOr(PHASE, 0) != 1
                || !(entity instanceof Mob avatar) || !(entity.level() instanceof ServerLevel level)
                || !(event.getSource().getEntity() instanceof ServerPlayer attacker)) return;
        double bodyScale = entity.getBbHeight() / 1.8;
        Vec3 pivot = entity.position().add(0, 1.05 * bodyScale, 0);
        var direct = event.getSource().getDirectEntity();
        boolean projectile = direct != null && direct != attacker;
        Vec3 origin = projectile ? direct.position() : attacker.getEyePosition();
        Vec3 direction = (projectile ? direct.getDeltaMovement() : pivot.subtract(origin)).normalize();
        long now = level.getGameTime();
        for (int i = 0; i < 4; i++) {
            Vec3 normal = InfernalOrbit.direction(now, i);
            Vec3 point = InfernalOrbit.intercept(pivot, origin, direction, normal, bodyScale, 1.2);
            if (point == null) continue;
            event.setAmount(event.getAmount() * .25f);
            effect(level, MagicNetwork.Effect.ELEMENTAL_BURST, point, point.add(normal), -1, -1.2f);
            for (var member : TrialAltar.fireParty(level, avatar)) {
                if (member.distanceToSqr(entity) <= 9 && !CurtainVeils.noMagic(member)
                        && entity.hasLineOfSight(member)) ElementalMagic.applyBlackBurn(level, entity, member, 1);
            }
            return;
        }
    }

    private static void summon(ServerLevel level, Mob avatar, ServerPlayer target, Vec3 at, long now) {
        var clone = net.minecraft.world.entity.EntityTypes.WITHER_SKELETON.create(level,
                net.minecraft.world.entity.EntitySpawnReason.TRIGGERED);
        if (clone == null || !level.hasChunkAt(net.minecraft.core.BlockPos.containing(at))) return;
        clone.snapTo(at.x, at.y, at.z, avatar.getYRot(), 0);
        if (!level.noCollision(clone) || CurtainVeils.noMagic(level, at)) return;
        var data = clone.getPersistentData();
        data.store(CLONE_OWNER, net.minecraft.core.UUIDUtil.CODEC, avatar.getUUID());
        data.putLong(CLONE_EXPIRES, now + 125);
        clone.getAttribute(Attributes.MAX_HEALTH).setBaseValue(10);
        clone.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(5);
        clone.setHealth(clone.getMaxHealth());
        clone.setTarget(target);
        if (level.addFreshEntity(clone)) effect(level, MagicNetwork.Effect.ELEMENTAL_BURST, at, at.add(0, 1, 0), -1, -1.7f);
    }

    static void summons(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof Mob clone) || !(clone.level() instanceof ServerLevel level)) return;

        var data = clone.getPersistentData();
        if (!data.contains(CLONE_OWNER)) return;
        var owner = data.read(CLONE_OWNER, net.minecraft.core.UUIDUtil.CODEC).map(level::getEntity).orElse(null);
        if (!(owner instanceof Mob avatar) || !avatar.isAlive() || avatar.distanceToSqr(clone) > 144
                || level.getGameTime() >= data.getLongOr(CLONE_EXPIRES, 0)) {
            clone.discard();
            return;
        }
        if (clone.tickCount % 10 == 0) {
            clone.setTarget(avatar.getTarget());
            var at = clone.position();
            effect(level, MagicNetwork.Effect.INFERNAL_BODY, at, at.add(0, clone.getBbHeight(), 0), clone.getId(), -1);
        }
    }

    static void summonDrops(net.neoforged.neoforge.event.entity.living.LivingDropsEvent event) {
        if (event.getEntity().getPersistentData().contains(CLONE_OWNER)) event.setCanceled(true);
    }

    static void summonExperience(net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent event) {
        if (event.getEntity().getPersistentData().contains(CLONE_OWNER)) event.setDroppedExperience(0);
    }

    static void summonHit(LivingIncomingDamageEvent event) {
        var source = event.getSource().getEntity();
        if (!(source instanceof Mob mob) || !(mob.level() instanceof ServerLevel level)) return;
        var data = mob.getPersistentData();
        if (!data.contains(CLONE_OWNER)) return;
        var owner = data.read(CLONE_OWNER, net.minecraft.core.UUIDUtil.CODEC).map(level::getEntity).orElse(null);
        if (!(owner instanceof Mob avatar) || avatar.getTarget() != event.getEntity() || CurtainVeils.noMagic(event.getEntity()))
            event.setCanceled(true);
    }

    private static void shields(ServerLevel level, Mob mob) {
        Vec3 at = mob.position();
        effect(level, MagicNetwork.Effect.INFERNAL_SHIELD, at, at.add(0, mob.getBbHeight(), 0), mob.getId(), -1.2f);
    }

    private static void burst(ServerLevel level, Mob mob, List<ServerPlayer> party, Vec3 at, double radius, float damage) {
        effect(level, MagicNetwork.Effect.ELEMENTAL_BURST, at, at.add(0, 1, 0), -1, (float) -radius);
        for (ServerPlayer player : party) {
            if (player.getBoundingBox().getCenter().distanceToSqr(at) <= radius * radius) hit(level, mob, player, damage);
        }
    }

    private static void hit(ServerLevel level, Mob mob, ServerPlayer player, float damage) {
        if (mob.hasLineOfSight(player) && !CurtainVeils.noMagic(player)
                && player.hurtServer(level, AdvancedMagic.damage(level, ElementalMagic.BLACK_FLAME_DAMAGE, mob, mob.position()),
                        damage * FireBalance.AVATAR_DAMAGE.get().floatValue()))
            ElementalMagic.applyBlackBurn(level, mob, player, 1);
    }

    private static void effect(ServerLevel level, MagicNetwork.Effect kind, Vec3 start, Vec3 end, int source, float size) {
        MagicNetwork.effect(level, kind, start, end, source, size);
    }
}
