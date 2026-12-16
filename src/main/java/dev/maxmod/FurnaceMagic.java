package dev.maxmod;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

final class FurnaceMagic {
    private static final Map<ServerPlayer, Arrow> SHOTS = new WeakHashMap<>();
    private static final Map<ServerPlayer, Crater> CRATERS = new WeakHashMap<>();

    private record Arrow(ServerLevel level, Vec3 position, Vec3 direction, int segments, boolean black, boolean shrineAwakened,boolean supreme,float chantPower,boolean fueled,Map<java.util.UUID,Float> chainPower,CombatInteractions.Budget contact) {}
    private record Crater(ServerLevel level, FracturedTerrain.Blast terrain) {}

    private FurnaceMagic() {}

    static void charge(ServerPlayer player, int elapsed, boolean black) {
        if (elapsed % 3 != 0) return;
        Vec3 aim = player.getLookAngle();
        Vec3 from = player.getEyePosition().add(0, -.24, 0).add(aim.scale(.54));
        float progress = Math.max(.001f, elapsed / (float) Spell.FUGA_WINDUP);
        cue(player, HeianSupreme.active(player)?MagicNetwork.Effect.HEIAN_FURNACE_CHARGE:MagicNetwork.Effect.FUGA_CHARGE, from, from.add(aim), black?-progress:progress);
        if(elapsed<=3)player.sendSystemMessage(net.minecraft.network.chat.Component.literal("Open."),true);
        if(elapsed%24==0)player.level().playSound(null,player.blockPosition(),SoundEvents.BLAZE_AMBIENT,SoundSource.PLAYERS,.8f,.58f+elapsed*.008f);
    }

    static void release(ServerPlayer player, boolean black) {
        Vec3 aim = player.getLookAngle();
        Vec3 from = player.getEyePosition().add(0, -.23, 0).add(aim.scale(.43));
        boolean supreme=HeianSupreme.active(player);
        float chantPower=supreme?HeianSupreme.consumeChant(player,Spell.FUGA):1f;
        boolean fueled=supreme&&ClosedDomains.consumeFurnaceFuel(player);
        SHOTS.put(player, new Arrow(player.level(), from, aim, supreme?26:17, black,
                DisciplineAwakening.active(player, Spell.SHRINE_MANIFESTATION),supreme,chantPower,fueled,HeianSynergy.reserveFurnace(player),CombatInteractions.budget(player,Spell.FUGA,supreme?80:40)));
        AmonWeaponEquip.externalFireCommitted(player,Spell.FUGA);
        player.level().playSound(null,player.blockPosition(),SoundEvents.BLAZE_SHOOT,SoundSource.PLAYERS,2f,.68f);
        player.level().playSound(null,player.blockPosition(),SoundEvents.FIRECHARGE_USE,SoundSource.PLAYERS,1.5f,.54f);
    }

    static void tick(ServerPlayer player) {
        var crater = CRATERS.get(player);
        if (crater != null && (crater.level != player.level() || !player.isAlive()
                || !crater.terrain.advance(player, player))) CRATERS.remove(player);
    }
    static void collectContacts(ServerLevel level,java.util.List<CombatInteractions.Contact> contacts){
        for(ServerPlayer p:level.players()){
            Arrow a=SHOTS.get(p);if(a==null||a.level!=level||!CursedMagic.knowsFuga(p)||a.black)continue;
            Vec3 v=a.direction.scale(3.4);
            CombatInteractions.register(contacts,a,a.contact,p,Spell.FUGA,a.position,v,a.supreme?1.3:.46,
                ()->CombatInteractions.travelLimit(p,a.position,v,a.supreme?1.3f:.46f,a.supreme?1.8:.8,e->e instanceof LivingEntity target&&AdvancedMagic.canHit(p,target)));
        }
    }
    static void consumeContacts(ServerLevel level,java.util.Set<Object> consumed){SHOTS.entrySet().removeIf(e->e.getValue().level==level&&consumed.contains(e.getValue()));}
    static void advanceContacts(ServerLevel level){for(ServerPlayer p:level.players())advance(p);}
    private static void advance(ServerPlayer player){
        var arrow = SHOTS.get(player);
        if (arrow == null) return;
        if(arrow.contact.cancelled){SHOTS.remove(player);return;}
        if(arrow.contact.held||TemporalMagic.frozen(player))return;
        if (arrow.level != player.level() || !player.isAlive() || !CursedMagic.knowsFuga(player)) {
            SHOTS.remove(player);
            return;
        }
        Vec3 from = arrow.position, desired = from.add(arrow.direction.scale(3.4));
        if (!arrow.level.hasChunkAt(BlockPos.containing(desired))) {
            SHOTS.remove(player);
            return;
        }
        Vec3 end = AdvancedMagic.traceAttack(player, from, desired);
        Vec3 impact = end;
        boolean hit = end.distanceToSqr(desired) > .001;
        for (LivingEntity target : arrow.level.getEntitiesOfClass(LivingEntity.class, new AABB(from, end).inflate(arrow.supreme?1.8:.8),
                victim -> AdvancedMagic.canHit(player, victim))) {
            var box = target.getBoundingBox().inflate(arrow.supreme?1.3:.46);
            Vec3 point = box.contains(from) ? from : box.clip(from, end).orElse(null);
            if (point != null && from.distanceToSqr(point) <= from.distanceToSqr(impact)) {
                impact = point;
                hit = true;
            }
        }
        cue(player, arrow.supreme?MagicNetwork.Effect.HEIAN_FURNACE_SHOT:MagicNetwork.Effect.FUGA_ARROW, from, impact, arrow.black?-1:arrow.supreme?3:1);
        if (!hit && arrow.segments > 1) {
            SHOTS.put(player, new Arrow(arrow.level, end, arrow.direction, arrow.segments - 1,
                    arrow.black, arrow.shrineAwakened,arrow.supreme,arrow.chantPower,arrow.fueled,arrow.chainPower,arrow.contact));
            return;
        }
        SHOTS.remove(player);
        explode(player, impact, arrow.black, arrow.shrineAwakened,arrow.supreme,arrow.chantPower,arrow.fueled,arrow.chainPower);
    }

    private static void explode(ServerPlayer player, Vec3 center, boolean black, boolean awakened,boolean supreme,float chantPower,boolean fueled,Map<java.util.UUID,Float> chainPower) {
        ServerLevel level = player.level();
        if (CurtainVeils.noMagic(level, center)) return;
        int radius = supreme?56:awakened?28:24;
        cue(player, supreme?MagicNetwork.Effect.HEIAN_FURNACE_IMPACT:MagicNetwork.Effect.FUGA_IMPACT, center, center.add(0, supreme?104:44, 0), (black ? -1 : 1) * (radius + 2));
        level.playSound(null, BlockPos.containing(center), SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.PLAYERS, 3.0f, .51f);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, center.x, center.y + 1, center.z, 42, 4, 2, 4, .09);
        for (var victim : ElementalMagic.victims(player, center, radius)) {
            if (victim instanceof ServerPlayer && victim.getBoundingBox().getCenter().distanceToSqr(center) > (supreme?radius*radius:24*24)) continue;
            if (ExpansionMagic.shielded(level, player, center, victim)) continue;
            if (ElementalMagic.hit(player, victim, Spell.FUGA, (supreme?96:40)*chantPower*(fueled?1.25f:1f)*chainPower.getOrDefault(victim.getUUID(),1f), black, true, center, 1, supreme)) {
                DisciplineAwakening.credit(player, Spell.SHRINE_MANIFESTATION, victim);
                if (supreme && victim instanceof net.minecraft.world.entity.monster.Enemy && HeianSupreme.active(player))
                    Spellbook.practice(player, Spell.HEIAN_ERA);
            }
            Vec3 push = victim.position().subtract(center).normalize().scale(.9);
            victim.push(push.x, .31, push.z);
        }
        if (player.mayBuild()) CRATERS.put(player, new Crater(level, new FracturedTerrain.Blast(center, radius - 1)));
    }

    private static void cue(ServerPlayer player, MagicNetwork.Effect effect, Vec3 from, Vec3 to, float scale) {
        MagicNetwork.effect(player, effect, from, to, scale);
    }
}
