package dev.maxmod;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Explicit creative/operator training shots. No survival damage, rewards, or persistent NPC state. */
final class CombatTest {
    enum Kind {
        BALA("bala", Spell.BALA, CombatInteractions.Material.HOLLOW, MagicNetwork.Effect.BALA, 6, .23f, 2),
        FIREBALL("fireball", Spell.FIREBALL, CombatInteractions.Material.FIRE, MagicNetwork.Effect.FIREBALL_SHELL, 6, .24f, 1.05),
        ICE("ice", Spell.ICE_MAKE_LANCE, CombatInteractions.Material.ICE, MagicNetwork.Effect.ICE_LANCE, 10, .28f, 1.8),
        ZOLTRAAK("zoltraak", Spell.ZOLTRAAK, CombatInteractions.Material.SPIRIT, MagicNetwork.Effect.ZOLTRAAK_BOLT, 4, .12f, 3.3),
        PURPLE("purple", Spell.HOLLOW_PURPLE, CombatInteractions.Material.CURSE, MagicNetwork.Effect.PURPLE_FLIGHT, 34, .72f, 1.55),
        CERO("cero",Spell.CERO,CombatInteractions.Material.HOLLOW,MagicNetwork.Effect.CERO,16,.4f,27,CombatInteractions.Delivery.BEAM),
        KAMEHAMEHA("kamehameha",Spell.KAMEHAMEHA_QUICK,CombatInteractions.Material.KI,MagicNetwork.Effect.KI_BEAM,14,.4f,30,CombatInteractions.Delivery.BEAM),
        MELEE("melee",Spell.SUSANO_FORM,CombatInteractions.Material.SPIRIT,MagicNetwork.Effect.HOLLOW_SLASH,15,.8f,7,CombatInteractions.Delivery.MELEE);
        final String id;
        final Spell spell;
        final CombatInteractions.Profile profile;
        final MagicNetwork.Effect visual;
        final float power, radius;
        final double speed;
        Kind(String id, Spell spell, CombatInteractions.Material material, MagicNetwork.Effect visual, float power, float radius, double speed) {
            this(id,spell,material,visual,power,radius,speed,CombatInteractions.Delivery.PROJECTILE);
        }
        Kind(String id,Spell spell,CombatInteractions.Material material,MagicNetwork.Effect visual,float power,float radius,double speed,CombatInteractions.Delivery delivery){
            this.id=id;this.spell=spell;this.profile=new CombatInteractions.Profile(delivery,material);
            this.visual = visual; this.power = power; this.radius = radius; this.speed = speed;
        }
    }
    private static final Map<ServerPlayer, Session> SESSIONS = new WeakHashMap<>();
    private static final class Session {
        final ServerLevel level;
        final UUID dummy;
        final Kind kind;
        final int strength;
        final long ends;
        long next;
        long lastReactive = Long.MIN_VALUE / 2;
        Shot shot;
        Session(ServerLevel level, UUID dummy, Kind kind, int strength) {
            this.level = level; this.dummy = dummy; this.kind = kind; this.strength = strength;
            next = level.getGameTime() + 40; ends = level.getGameTime() + 1200;
        }
    }
    private static final class Shot {
        Vec3 at;
        final Vec3 velocity;
        final CombatInteractions.Budget budget;
        int life = 60;
        Shot(Vec3 at, Vec3 velocity, CombatInteractions.Budget budget) { this.at = at; this.velocity = velocity; this.budget = budget; }
    }
    private CombatTest() {}

    static boolean start(ServerPlayer player, Kind kind, int strength) {
        if (!player.isCreative() || !CombatInteractionBalance.enabled()) {
            say(player, "Combat test requires Creative mode and enabled interactions."); return false;
        }
        var dummy = player.level().getEntitiesOfClass(TrainingDummy.class, player.getBoundingBox().inflate(32),
                e -> e.isAlive() && e.distanceToSqr(player) >= (kind==Kind.MELEE?2:64) && e.distanceToSqr(player) <= (kind==Kind.MELEE?36:1024)
                        && player.hasLineOfSight(e) && SESSIONS.entrySet().stream().noneMatch(entry -> entry.getKey() != player
                            && entry.getValue().level == player.level() && entry.getValue().dummy.equals(e.getUUID())))
                .stream().min(java.util.Comparator.comparingDouble(e -> e.distanceToSqr(player))).orElse(null);
        if (dummy == null) { say(player,kind==Kind.MELEE?"Place a Training Dummy 2–6 blocks away.":"Place a Training Dummy 8–32 blocks away in clear view."); return false; }
        SESSIONS.put(player, new Session(player.level(), dummy.getUUID(), kind, strength));
        say(player, "Test: " + kind.id + ", 60 seconds, first shot in 2 seconds. Beams also respond to your queued cast. /veil combat stop to end.");
        return true;
    }
    static void stop(ServerPlayer player) { SESSIONS.remove(player); say(player, "Combat test stopped."); }
    static boolean owns(ServerPlayer player, TrainingDummy dummy) {
        Session s = SESSIONS.get(player);
        return s != null && s.level == dummy.level() && s.dummy.equals(dummy.getUUID()) && player.isCreative();
    }
    private static TrainingDummy dummy(Session s) {
        return s.level.getEntity(s.dummy) instanceof TrainingDummy dummy && dummy.isAlive() ? dummy : null;
    }
    static void prepare(ServerLevel level) {
        SESSIONS.entrySet().removeIf(entry -> {
            ServerPlayer player = entry.getKey(); Session s = entry.getValue();
            if (player.level() != s.level || !player.isAlive() || !player.isCreative()
                    || s.level.getServer().getPlayerList().getPlayer(player.getUUID()) != player) return true;
            if (s.level != level) return false;
            var dummy = dummy(s);
            if (dummy == null || level.getGameTime() >= s.ends || !CombatInteractionBalance.enabled()
                    || dummy.distanceToSqr(player) > 36 * 36) { say(player, "Combat test ended."); return true; }
            long now=level.getGameTime();
            if (blocked(player, dummy)) { s.shot = null; if(now%40==0)say(player,"Test paused: temporal, domain or curtain restriction."); return false; }
            if(CombatClashes.busy(dummy)||CombatClashes.busy(player))return false;
            boolean line=s.kind.profile.delivery()!=CombatInteractions.Delivery.PROJECTILE;
            double opposing=line?CombatClashes.pendingStrength(player,s.kind.profile.delivery()):0;
            boolean reactive=opposing>0&&now-s.lastReactive>CombatInteractionBalance.releaseWindow();
            // Always fire at the scheduled interval, even if the player has not cast.
            // Respond immediately to a compatible queued cast as well, without stacking duplicate lines.
            if(s.shot==null&&(now>=s.next||reactive)&&(!line||!CombatClashes.pending(dummy,s.kind.profile.delivery()))){
                Vec3 start = dummy.getEyePosition().add(0, -.17, 0);
                Vec3 aim = player.getEyePosition().add(0, -.17, 0).subtract(start).normalize();
                if (aim.lengthSqr() < .0001 || !dummy.hasLineOfSight(player)) return false;
                double strength = s.strength > 0 ? s.strength : opposing>0 ? opposing : CombatInteractions.budget(player, s.kind.spell, s.kind.power).remaining;
                if(line){
                    if(reactive)s.lastReactive=now;
                    Vec3 end=start.add(aim.scale(s.kind.speed));
                    float visualScale=s.kind==Kind.MELEE?s.kind.radius:1f;
                    CombatClashes.submit(dummy,s.kind.spell,s.kind.profile.delivery(),s.kind.profile.material(),start,end,s.kind.radius,(float)strength,true,
                        ()->MagicNetwork.effect(level,s.kind.visual,start,CombatInteractions.lineLimit(level,dummy,start,end),-1,visualScale));
                }else{
                    var budget=new CombatInteractions.Budget(dummy,strength);budget.spell=s.kind.spell;budget.contest=CombatInteractions.contestSpell(s.kind.spell);
                    s.shot=new Shot(start,aim.scale(s.kind.speed),budget);
                }
                s.next=level.getGameTime()+50;
                say(player, "Incoming " + s.kind.id + " — strength " + Math.round(strength));
            }
            return false;
        });
    }
    private static boolean blocked(ServerPlayer player, TrainingDummy dummy) {
        return TemporalMagic.frozen(player) || TemporalMagic.frozen(dummy) || ClosedDomains.locked(player)
                || ClosedDomains.locked(dummy) || CurtainVeils.noMagic(player) || CurtainVeils.noMagic(dummy);
    }
    private static double limit(ServerPlayer player, TrainingDummy dummy, Session s, Shot shot) {
        return CombatInteractions.travelLimit(dummy, shot.at, shot.velocity, s.kind.radius, s.kind.radius + .5,
                target -> target instanceof LivingEntity living && living != dummy && living.isAlive() && living.isPickable() && !living.isSpectator());
    }
    static void collect(ServerLevel level, List<CombatInteractions.Contact> contacts) {
        for (var entry : SESSIONS.entrySet()) {
            ServerPlayer player = entry.getKey(); Session s = entry.getValue();
            if (s.level != level || s.shot == null) continue;
            TrainingDummy dummy = dummy(s); Shot shot = s.shot;
            if (dummy == null || blocked(player, dummy)) continue;
            CombatInteractions.register(contacts, shot, shot.budget, dummy, s.kind.profile, shot.at, shot.velocity, s.kind.radius,
                    () -> limit(player, dummy, s, shot));
        }
    }
    static void consume(ServerLevel level, Set<Object> consumed) {
        for (Session s : SESSIONS.values()) if (s.level == level && s.shot != null && consumed.contains(s.shot)) s.shot = null;
    }
    static void advance(ServerLevel level) {
        for (var entry : SESSIONS.entrySet()) {
            ServerPlayer player = entry.getKey(); Session s = entry.getValue();
            if (s.level != level || s.shot == null) continue;
            TrainingDummy dummy = dummy(s); Shot shot = s.shot;
            if (dummy == null || blocked(player, dummy)||shot.budget.cancelled) { s.shot = null; continue; }
            if(shot.budget.held)continue;
            double t = limit(player, dummy, s, shot);
            Vec3 end = shot.at.add(shot.velocity.scale(Math.min(1, t)));
            if (end.distanceToSqr(shot.at) > .000001) MagicNetwork.effect(level, s.kind.visual, shot.at, end, -1,
                    s.kind == Kind.BALA ? s.kind.radius : 1);
            if (t <= 1 || --shot.life <= 0) { s.shot = null; say(player, "Test shot ended without contact (no damage)."); }
            else shot.at = end;
        }
    }
    static void report(CombatInteractions.Contact a, CombatInteractions.Contact b) {
        if (a.owner() instanceof TrainingDummy && b.owner() instanceof ServerPlayer player) report(player, b, a);
        else if (b.owner() instanceof TrainingDummy && a.owner() instanceof ServerPlayer player) report(player, a, b);
    }
    private static void report(ServerPlayer player, CombatInteractions.Contact mine, CombatInteractions.Contact dummy) {
        say(player, "CONTACT — your remaining strength: " + Math.round(mine.budget().remaining)
                + " | dummy: " + Math.round(dummy.budget().remaining));
    }
    private static void say(ServerPlayer player, String message) { player.sendSystemMessage(Component.literal(message), true); }
}
