package dev.maxmod;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

final class CursedMagic {
    private static final String CURSE = "MaxModSukunaCurse";
    private static final String NEXT = "MaxModSukunaNextCheck";
    private static final String EXPOSURE = "fuga_bound_ticks";
    static final int RADIUS = 18;
    static final int TAKEOVER_WINDUP = 38;
    private static final Map<ServerPlayer, ServerLevel> CLEAVE = new WeakHashMap<>();
    private static final Map<ServerPlayer, Takeover> TAKEOVERS = new WeakHashMap<>();

    private CursedMagic() {}

    private static final class Takeover {
        final ServerLevel level;
        final Vec3 center;
        final long release;
        FracturedTerrain.Blast terrain;

        Takeover(ServerPlayer player) {
            level = player.level();
            center = player.position().add(0, .5, 0);
            release = level.getGameTime() + TAKEOVER_WINDUP;
        }
    }

    private static CompoundTag saved(ServerPlayer player) {
        var tag = player.getPersistentData().getCompoundOrEmpty("PlayerPersisted");
        player.getPersistentData().put("PlayerPersisted", tag);
        return tag;
    }

    static boolean owned(ServerPlayer player) {
        return player.getPersistentData().getCompoundOrEmpty("PlayerPersisted").getBooleanOr(CURSE, false);
    }
    /** Drawbacks/marking only while a Shrine technique occupies an active slot. */
    static boolean afflicted(ServerPlayer player) {
        return (owned(player)||HeianSupreme.testing(player))&&Spellbook.presetContains(player,Spell.CLEAVE,Spell.DISMANTLE,Spell.FUGA,Spell.SHRINE_DOMAIN,Spell.SHRINE_MANIFESTATION,Spell.HEIAN_ERA,Spell.CURSED_INCANTATION);
    }

    static boolean knowsFuga(ServerPlayer player) {
        return Spellbook.fugaGranted(player) || shrineAccess(player, CurseBalance.FUGA.get());
    }

    static boolean knowsCleave(ServerPlayer player) { return owned(player)||HeianSupreme.testing(player); }
    static boolean knowsDismantle(ServerPlayer player) { return HeianSupreme.testing(player)||shrineAccess(player, CurseBalance.DISMANTLE.get()); }

    static boolean hasOrdinaryShrineAccess(ServerPlayer player) {
        return owned(player) && saved(player).getIntOr(EXPOSURE, 0)
                >= Math.max(CurseBalance.FUGA.get(), Math.max(CurseBalance.CLEAVE.get(), CurseBalance.DISMANTLE.get()));
    }

    private static boolean shrineAccess(ServerPlayer player, int threshold) {
        return owned(player) && (player.isCreative() || Spellbook.fugaGranted(player)
                || player.getPersistentData().getCompoundOrEmpty("PlayerPersisted").getIntOr(EXPOSURE, 0) >= threshold);
    }

    private static void tickExposure(ServerPlayer player) {
        var tag = saved(player);
        int age = tag.getIntOr(EXPOSURE, 0);
        int cleave = CurseBalance.CLEAVE.get(), dismantle = CurseBalance.DISMANTLE.get(), fuga = CurseBalance.FUGA.get();
        if (age >= Math.max(fuga, Math.max(cleave, dismantle))) return;
        tag.putInt(EXPOSURE, age + 1);
        int next = age + 1;
        if ((next == cleave || next == dismantle || next == fuga) && !player.isCreative()) {
            Spellbook.sync(player);
            if (next == cleave) notifyExposure(player, Spell.CLEAVE);
            if (next == dismantle) notifyExposure(player, Spell.DISMANTLE);
            if (next == fuga && !Spellbook.fugaGranted(player)) notifyExposure(player, Spell.FUGA);
        }
    }

    private static void notifyExposure(ServerPlayer player, Spell spell) {
        player.sendSystemMessage(Component.translatable("message.maxmod.learned", spell.nameText()));
    }

    static boolean inflict(ServerPlayer player) {
        if (owned(player)) return false;
        var tag = saved(player);
        tag.putBoolean(CURSE, true);
        tag.putLong(NEXT, time(player) + 20 * 60 * 20);
        Spellbook.sync(player);
        tell(player, "bound");
        return true;
    }

    static void cleanse(ServerPlayer player) {
        if (!owned(player)) return;
        var tag = saved(player);
        tag.remove(CURSE);
        tag.remove(NEXT);
        tag.remove(EXPOSURE);
        Spellbook.clearOrdinaryShrine(player);
        clear(player);
        Spellbook.forget(player, Spellbook.fugaGranted(player)
                ? List.of(Spell.CLEAVE, Spell.DISMANTLE) : List.of(Spell.CLEAVE, Spell.DISMANTLE, Spell.FUGA));
        tell(player, "cleansed");
    }

    private static long time(ServerPlayer player) {
        return player.level().getServer().overworld().getGameTime();
    }

    static boolean cleaving(ServerPlayer player) {
        return CLEAVE.get(player) == player.level() && !Fullbring.sealed(player) && !taken(player) && afflicted(player);
    }

    static void toggle(ServerPlayer player) {
        if (!afflicted(player)) return;
        if (CLEAVE.remove(player) == null) {
            CLEAVE.put(player, player.level());
            player.sendSystemMessage(Component.literal("Cleave enabled"), true);
        } else MagicCasting.playPose(player, Spell.CLEAVE, MagicNetwork.CastPhase.CANCEL);
    }

    static void blockCleave(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAction()!=net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock.Action.START
                || !cleaving(player) || !HeianSupreme.active(player) || event.getFace()==null) return;
        var face=event.getFace();
        Vec3 normal=new Vec3(face.getStepX(),face.getStepY(),face.getStepZ());
        BlockPos pos=event.getPos();
        if(!player.level().hasChunkAt(pos)||player.level().getBlockState(pos).isAir())return;
        Vec3 center=Vec3.atCenterOf(pos).add(normal.scale(.505));
        MagicNetwork.effect(player,MagicNetwork.Effect.HEIAN_CLEAVE,center,center.add(normal),-5.5f);
        // Do not cancel mining or directly mutate wall blocks from the input event.
    }

    static void melee(LivingDamageEvent.Pre event) {
        if (event.getNewDamage() <= 0 || !(event.getSource().getDirectEntity() instanceof ServerPlayer player)
                || !event.getSource().is(DamageTypes.PLAYER_ATTACK) || !cleaving(player)
                || !AdvancedMagic.canHit(player, event.getEntity())) return;
        var target = event.getEntity();
        float extra = target instanceof ServerPlayer ? 2.0f : Math.min(7, 2.3f + event.getNewDamage() * .40f);
        if (target instanceof net.minecraft.world.entity.monster.Enemy
                && DisciplineAwakening.active(player, Spell.SHRINE_MANIFESTATION)) extra = Math.min(9, extra * 1.25f);
        boolean supreme=HeianSupreme.active(player);
        if(supreme)extra*=2.5f;
        event.setNewDamage(event.getNewDamage() + extra);
        Vec3 center = target.getBoundingBox().getCenter();
        Vec3 away = center.subtract(player.getEyePosition()).normalize()
                .yRot((player.getRandom().nextFloat() - .5f) * 1.7f)
                .xRot((player.getRandom().nextFloat() - .5f) * .95f);
        MagicNetwork.effect(player, supreme?MagicNetwork.Effect.HEIAN_CLEAVE:MagicNetwork.Effect.CLEAVE_CONTACT, center, center.add(away),
                Math.clamp(target.getBbHeight() * .59f, .43f, 2.4f)*(supreme?4.5f:1));
        if(supreme&&player.mayBuild()){
            BlockPos foot=target.blockPosition().below();
            if(!player.level().getBlockState(foot).isAir()){
                Vec3 surface=Vec3.atCenterOf(foot).add(0,.505,0);
                MagicNetwork.effect(player,MagicNetwork.Effect.HEIAN_CLEAVE,surface,surface.add(0,1,0),-5.5f);
            }
            for(int x=-2;x<=2;x++)for(int z=-2;z<=2;z++)if(x*x+z*z<=5)FracturedTerrain.fracture(player,foot.offset(x,0,z),FracturedTerrain.FIGHT_RECOVERY_TICKS);
        }
        if (target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(player, Spell.CLEAVE);
        DisciplineAwakening.credit(player, Spell.SHRINE_MANIFESTATION, target);
    }

    static boolean dismantle(ServerPlayer player) {
        if (!knowsDismantle(player)) return false;
        Vec3 start = player.getEyePosition().add(0, -.25, 0);
        Vec3 direction = player.getLookAngle();
        int rank = Spellbook.rank(player, Spell.DISMANTLE);
        boolean precise = rank >= 2 && player.isShiftKeyDown();
        boolean awakened = DisciplineAwakening.active(player, Spell.SHRINE_MANIFESTATION);
        boolean supreme=HeianSupreme.active(player),chant=HeianSupreme.consumeChant(player);
        Vec3 normalEnd = start.add(direction.scale(supreme?64:precise?35:29));
        Vec3 desired = awakened ? normalEnd.add(direction.scale(4)) : normalEnd;
        Vec3 end;
        if(supreme){
            // Space-cut bypasses ordinary magical shields; preserve domain and protected veil boundaries.
            end=desired;
            Vec3 curtain=CurtainVeils.projectileHit(player.level(),start,end);if(curtain!=null)end=curtain;
            Vec3 domain=ClosedDomains.barrier(player.level(),start,end);if(domain!=null)end=domain;
        }else end=player.mayBuild()&&!precise?FracturedTerrain.beam(player,start,desired,13).end():AdvancedMagic.traceAttack(player,start,desired);
        if (start.distanceToSqr(end) < .10) return false;
        MagicNetwork.effect(player, supreme?MagicNetwork.Effect.HEIAN_SLASH:MagicNetwork.Effect.CURSED_SLASH, start, end, supreme?13:awakened?4.0f:3.25f);
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(supreme?6:awakened?2.6:2.2),
                victim -> AdvancedMagic.canHit(player, victim))) {
            double width = supreme?5:precise?.72:1.7;
            if (awakened && target instanceof net.minecraft.world.entity.monster.Enemy) width += .5;
            var box = target.getBoundingBox().inflate(width, supreme?3.0:.9, width);
            Vec3 targetEnd = awakened && target instanceof ServerPlayer
                    && end.distanceToSqr(start) > normalEnd.distanceToSqr(start) ? normalEnd : end;
            if ((!box.contains(start) && box.clip(start, targetEnd).isEmpty()) || !supreme&&(!player.hasLineOfSight(target)
                    || ExpansionMagic.shielded(player.level(), player, start, target))) continue;
            if (QuincyMagic.damage(player, Spell.DISMANTLE, target, (supreme?78:38)*(chant?1.35f:1f), start)) {
                if (target instanceof net.minecraft.world.entity.monster.Enemy) Spellbook.practice(player, Spell.DISMANTLE);
                DisciplineAwakening.credit(player, Spell.SHRINE_MANIFESTATION, target);
                Vec3 at = target.getBoundingBox().getCenter();
                MagicNetwork.effect(player, MagicNetwork.Effect.DISMANTLE_IMPACT, at, at.add(direction.yRot((player.getRandom().nextFloat()-.5f)*.42f).xRot((player.getRandom().nextFloat()-.5f)*.32f)),
                        Math.clamp(target.getBbHeight() * .65f, .5f, 2.7f)*(supreme?2.8f:1));
            }
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.22f, 1.46f);
        return true;
    }

    static boolean taken(ServerPlayer player) {
        Takeover event = TAKEOVERS.get(player);
        return event != null && player.level() == event.level && event.level.getGameTime() <= event.release;
    }

    static boolean beginTakeover(ServerPlayer player) {
        if (!afflicted(player) || TAKEOVERS.containsKey(player)
                || TAKEOVERS.values().stream().anyMatch(event -> event.level == player.level())) return false;
        var event = new Takeover(player);
        TAKEOVERS.put(player, event);
        MagicCasting.interruptCast(player);
        QuincyMagic.clear(player);
        StormMagic.clear(player);
        RitualSpells.clear(player);
        tell(player, "takeover");
        MagicNetwork.effect(player, MagicNetwork.Effect.CURSE_WARNING, event.center, event.center.add(0, 5, 0));
        event.level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.5f, .65f);
        return true;
    }

    static void tick(ServerPlayer player) {
        if (!afflicted(player)) {if(TAKEOVERS.containsKey(player)||CLEAVE.containsKey(player))clear(player);return;}
        if(!owned(player))return; // Unlock All preview does not impose curse takeover.
        if (player.isAlive() && !player.isSpectator()) tickExposure(player);
        if(HeianSupreme.present(player))return; // The completed incarnation suppresses ordinary takeover events.
        var event = TAKEOVERS.get(player);
        if (event != null) {
            if (!player.isAlive() || player.level() != event.level || player.isSpectator()) {
                clear(player);
                return;
            }
            long now = event.level.getGameTime();
            if (now < event.release) {
                player.setDeltaMovement(Vec3.ZERO);
                player.hurtMarked = true;
            } else {
                if (event.terrain == null) release(player, event);
                if (!event.terrain.advance(player, player)) TAKEOVERS.remove(player);
            }
            return;
        }
        if (player.isCreative() || player.isSpectator() || !player.isAlive() || Fullbring.sealed(player)
                || HollowRebirth.active(player) || player.isPassenger() || player.isSleeping()) return;
        long now = time(player);
        var tag = saved(player);
        if (now < tag.getLongOr(NEXT, 0)) return;
        tag.putLong(NEXT, now + 1200);
        if (player.level().getRandom().nextInt(600) == 0 && beginTakeover(player))
            tag.putLong(NEXT, now + 20 * 60 * 60);
    }

    private static void release(ServerPlayer player, Takeover event) {
        event.terrain = new FracturedTerrain.Blast(event.center, RADIUS);
        var area = new AABB(event.center, event.center).inflate(RADIUS);
        for (Mob mob : event.level.getEntitiesOfClass(Mob.class, area, entity -> entity.isAlive()
                && entity.distanceToSqr(event.center) <= RADIUS * RADIUS && event.level.mayInteract(player, entity.blockPosition()))) {
            mob.hurtServer(event.level, AdvancedMagic.damage(event.level, HuecoMagic.CERO_DAMAGE, player, event.center), 10000);
        }
        MagicNetwork.effect(player, MagicNetwork.Effect.CURSE_TAKEOVER, event.center, event.center.add(0, 7, 0), RADIUS);
        event.level.playSound(null, BlockPos.containing(event.center), SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 2.2f, .53f);
    }

    static void prune(ServerPlayer player) {
        if(!afflicted(player)){clear(player);return;}
        if (!Spellbook.equipped(player, Spell.CLEAVE) && CLEAVE.remove(player) != null)
            MagicCasting.playPose(player, Spell.CLEAVE, MagicNetwork.CastPhase.CANCEL);
    }

    static void clear(ServerPlayer player) {
        if (CLEAVE.remove(player) != null) MagicCasting.playPose(player, Spell.CLEAVE, MagicNetwork.CastPhase.CANCEL);
        TAKEOVERS.remove(player);
    }

    static void logout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            CLEAVE.remove(player);
            TAKEOVERS.remove(player);
        }
    }

    static void loot(LootTableLoadEvent event) {
        var id = event.getName();
        if (!id.getNamespace().equals("minecraft")) return;
        float chance = switch (id.getPath()) {
            case "chests/ancient_city" -> .025f;
            case "chests/stronghold_corridor", "chests/simple_dungeon", "chests/end_city_treasure" -> .0075f;
            default -> 0;
        };
        if (chance == 0 || event.getTable().getPool("maxmod_cursed_finger") != null) return;
        event.getTable().addPool(net.minecraft.world.level.storage.loot.LootPool.lootPool().name("maxmod_cursed_finger")
                .setRolls(net.minecraft.world.level.storage.loot.providers.number.ConstantValue.exactly(1))
                .when(net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition.randomChance(chance))
                .add(net.minecraft.world.level.storage.loot.entries.LootItem.lootTableItem(MaxMod.CURSED_FINGER.get())).build());
    }

    private static void tell(ServerPlayer player, String key) {
        player.sendSystemMessage(Component.translatable("message.maxmod.curse." + key), true);
    }
}
