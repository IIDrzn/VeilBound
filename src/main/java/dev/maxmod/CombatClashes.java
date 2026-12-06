package dev.maxmod;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

/** Queued release + one authoritative contest per participant. Native casts are never replayed twice. */
final class CombatClashes {
    private static final Map<ServerLevel,List<Line>> LINES = new WeakHashMap<>();
    private static final Map<ServerLevel,List<Clash>> CLASHES = new WeakHashMap<>();
    private static final int PERIOD = 24, CENTER = 12;
    private static final class Line {
        final LivingEntity owner; final Spell spell; final CombatInteractions.Profile profile;
        final CombatInteractions.Budget budget; final Vec3 start, end,desired; final double radius;
        final long release; final Runnable action; final boolean contest;
        Line(LivingEntity owner, Spell spell, CombatInteractions.Profile profile, CombatInteractions.Budget budget,
             Vec3 start, Vec3 end,Vec3 desired,double radius,long release, Runnable action, boolean contest) {
            this.owner=owner; this.spell=spell; this.profile=profile; this.budget=budget; this.start=start; this.end=end;this.desired=desired;
            this.radius=radius; this.release=release; this.action=action; this.contest=contest;
        }
    }
    private static final class Clash {
        final CombatInteractions.Contact a,b; final Vec3 point; final long began; final int duration;
        final double first,second;
        double score; int inputA=-1,inputB=-1,reinforceA,reinforceB; boolean finished;
        Clash(CombatInteractions.Contact a, CombatInteractions.Contact b, Vec3 point,long began,int duration) {
            this.a=a;this.b=b;this.point=point;this.began=began;this.duration=duration;
            first=a.budget().remaining; second=b.budget().remaining;
            score=CombatContactMath.initialAdvantage(first,second);
        }
        boolean has(LivingEntity e){return a.owner()==e||b.owner()==e;}
    }
    private CombatClashes(){}
    static boolean valid(LivingEntity e,ServerLevel level) {
        return e.level()==level && e.isAlive() && !e.isSpectator() && level.getEntity(e.getId())==e
            && !TemporalMagic.frozen(e) && !ClosedDomains.locked(e) && !CurtainVeils.noMagic(e)
            && (!(e instanceof ServerPlayer p) || level.getServer().getPlayerList().getPlayer(p.getUUID())==p
                && !p.isSleeping() && !p.isPassenger() && !p.isFallFlying() && !Fullbring.sealed(p));
    }
    static void beam(ServerPlayer owner,Spell spell, Vec3 start,Vec3 desired,double radius,float power,boolean contest,Runnable action){
        submit(owner,spell,CombatInteractions.Delivery.BEAM,CombatInteractions.material(spell),start,desired,radius,power,contest,action);
    }
    static void submit(LivingEntity owner,Spell spell,CombatInteractions.Delivery delivery,CombatInteractions.Material material,
                       Vec3 start,Vec3 desired,double radius,float power,boolean contest,Runnable action){
        if (!(owner.level() instanceof ServerLevel level)) return;
        if(!CombatInteractionBalance.enabled() || !CombatInteractionBalance.linesEnabled()){action.run();return;}
        if(!valid(owner,level)||busy(owner)) return;
        Vec3 end=contactEnd(level,owner,spell,start,desired,radius);
        if(end.distanceToSqr(start)<.0001){action.run();return;}
        var budget=owner instanceof ServerPlayer p && spell!=null?CombatInteractions.budget(p,spell,power):new CombatInteractions.Budget(owner,power);
        budget.spell=spell;budget.contest=contest;
        var lines=LINES.computeIfAbsent(level,k->new ArrayList<>());
        if(lines.size()>=512){action.run();return;}
        lines.add(new Line(owner,spell,new CombatInteractions.Profile(delivery,material),budget,start,end,desired,radius,
                level.getGameTime()+CombatInteractionBalance.releaseWindow(),action,contest));
    }
    private static Vec3 contactEnd(ServerLevel level,LivingEntity owner,Spell spell,Vec3 start,Vec3 desired,double radius){
        Vec3 end=CombatInteractions.lineLimit(level,owner,start,desired);
        if(owner instanceof ServerPlayer p&&(spell==Spell.CERO||spell==Spell.CERO_DOBLE||spell==Spell.KI_BLAST)){
            var hit=net.minecraft.world.entity.projectile.ProjectileUtil.getEntityHitResult(level,p,start,end,
                new net.minecraft.world.phys.AABB(start,end).inflate(radius+.5),e->e instanceof LivingEntity target&&AdvancedMagic.canHit(p,target)
                &&!ExpansionMagic.shielded(level,p,start,target),(float)radius);
            if(hit!=null)return hit.getLocation();
        }
        return end;
    }
    static boolean pending(LivingEntity e,CombatInteractions.Delivery delivery){
        if(!(e.level() instanceof ServerLevel level))return false;
        return LINES.getOrDefault(level,List.of()).stream().anyMatch(l->l.owner==e&&l.profile.delivery()==delivery&&!l.budget.inactive());
    }
    /** Actual strength of a queued native attack, used only by the developer training opponent. */
    static double pendingStrength(LivingEntity e,CombatInteractions.Delivery delivery){
        if(!(e.level() instanceof ServerLevel level))return 0;
        return LINES.getOrDefault(level,List.of()).stream().filter(l->l.owner==e&&l.profile.delivery()==delivery&&!l.budget.inactive())
            .mapToDouble(l->l.budget.remaining).max().orElse(0);
    }
    static void collect(ServerLevel level,List<CombatInteractions.Contact> contacts){
        for(Line line:LINES.getOrDefault(level,List.of())){
            if(!valid(line.owner,level)){line.budget.cancelled=true;continue;}
            if(line.budget.held||line.budget.cancelled||busy(line.owner))continue;
            Vec3 end=contactEnd(level,line.owner,line.spell,line.start,line.end,line.radius);
            if(end.distanceToSqr(line.start)>.0001) CombatInteractions.register(contacts,line,line.budget,line.owner,line.profile,
                line.start,end.subtract(line.start),line.radius,()->1.0001);
        }
    }
    static void consume(ServerLevel level,java.util.Set<Object> consumed){
        var lines=LINES.get(level);if(lines!=null)lines.removeIf(consumed::contains);
    }
    static boolean busy(LivingEntity e){
        if(!(e.level() instanceof ServerLevel level))return false;
        return CLASHES.getOrDefault(level,List.of()).stream().anyMatch(c->!c.finished&&c.has(e));
    }
    static boolean start(ServerLevel level,CombatInteractions.Contact a,CombatInteractions.Contact b,Vec3 point){
        if(!CombatInteractionBalance.clashesEnabled() || a.profile().delivery()!=b.profile().delivery()
                || a.budget().held||b.budget().held||busy(a.owner())||busy(b.owner())
                || !a.budget().contest||!b.budget().contest
                || a.velocity().normalize().dot(b.velocity().normalize())>-.35
                || Math.min(a.budget().remaining,b.budget().remaining)<CombatInteractionBalance.clashMinimum()
                || Math.max(a.budget().remaining,b.budget().remaining)/Math.min(a.budget().remaining,b.budget().remaining)>CombatInteractionBalance.clashRatio())return false;
        int duration=switch(a.profile().delivery()){
            case BEAM->CombatInteractionBalance.beamTicks();case PROJECTILE->CombatInteractionBalance.projectileTicks();
            case MELEE->CombatInteractionBalance.meleeTicks();default->0;};
        if(duration==0)return false;
        if(!(a.owner() instanceof ServerPlayer)&&!(b.owner() instanceof ServerPlayer))return false;
        if(!valid(a.owner(),level)||!valid(b.owner(),level))return false;
        var clash=new Clash(a,b,point,level.getGameTime(),duration);
        a.budget().held=true;b.budget().held=true;
        CLASHES.computeIfAbsent(level,k->new ArrayList<>()).add(clash);
        for(Line line:LINES.getOrDefault(level,List.of()))if(clash.has(line.owner)&&line.budget!=a.budget()&&line.budget!=b.budget())line.budget.cancelled=true;
        for(var e:List.of(a.owner(),b.owner()))if(e instanceof ServerPlayer p){MagicCasting.interruptCast(p);hud(p,clash);}
        syncPoses(clash,false);
        return true;
    }
    /** Normal cast key supplies one timing attempt per beat. Sneak cast spends an eligible technique cooldown. */
    static boolean input(ServerPlayer player,int slot){
        var list=CLASHES.get(player.level());if(list==null)return false;
        for(Clash c:list)if(!c.finished&&c.has(player)){
            if(!valid(player,player.level()))return true;
            boolean first=c.a.owner()==player;int age=(int)(player.level().getGameTime()-c.began),beat=age/PERIOD,phase=age%PERIOD;
            if(age<0||age>=c.duration)return true;
            if(player.isShiftKeyDown()){
                int count=first?c.reinforceA:c.reinforceB;
                if(count<2 && MagicCasting.clashReinforce(player,slot)){
                    if(first)c.reinforceA++;else c.reinforceB++;
                    c.score=CombatContactMath.shift(c.score,first?.10:-.10);
                    player.sendSystemMessage(Component.literal("Reinforcement "+(count+1)+" / 2"),true);
                }
            }else if((first?c.inputA:c.inputB)!=beat){
                if(first)c.inputA=beat;else c.inputB=beat;
                double result=CombatContactMath.timing(phase,CENTER,CombatInteractionBalance.timingWindow());
                c.score=CombatContactMath.shift(c.score,first?result:-result);
                player.sendSystemMessage(Component.literal(result>.1?"Perfect timing":result>0?"Good timing":"Missed timing"),true);
            }
            hud(player,c);return true;
        }
        return false;
    }
    static void tick(ServerLevel level){
        var list=CLASHES.get(level);if(list!=null){
            for(Clash c:list){
                if(c.finished)continue;
                if(!CombatInteractionBalance.enabled()||!CombatInteractionBalance.clashesEnabled()||!valid(c.a.owner(),level)||!valid(c.b.owner(),level)
                    || !CombatInteractions.hostile(c.a.owner(),c.b.owner())||!level.hasChunkAt(BlockPos.containing(c.point))
                    || c.a.owner().distanceToSqr(c.point)>96*96||c.b.owner().distanceToSqr(c.point)>96*96
                    || CombatInteractions.lineLimit(level,c.a.owner(),c.a.start(),c.point).distanceToSqr(c.point)>.25
                    || CombatInteractions.lineLimit(level,c.b.owner(),c.b.start(),c.point).distanceToSqr(c.point)>.25){finish(c,0);continue;}
                int age=(int)(level.getGameTime()-c.began);
                if(c.a.owner() instanceof ServerPlayer p && !ChargeAnchor.hold(p,c) || c.b.owner() instanceof ServerPlayer q && !ChargeAnchor.hold(q,c)){finish(c,0);continue;}
                if(age%PERIOD==CENTER){if(!(c.a.owner() instanceof ServerPlayer))c.score=CombatContactMath.shift(c.score,.065);
                    if(!(c.b.owner() instanceof ServerPlayer))c.score=CombatContactMath.shift(c.score,-.065);}
                if(age%4==0){visual(level,c);syncPoses(c,false);if(c.a.owner() instanceof ServerPlayer p)hud(p,c);if(c.b.owner() instanceof ServerPlayer p)hud(p,c);}
                if(age>=c.duration||Math.abs(c.score)>=.98){int winner=Math.abs(c.score)<.12?0:c.score>0?1:-1;finish(c,winner);}
            }
            list.removeIf(c->c.finished);if(list.isEmpty())CLASHES.remove(level);
        }
    }
    static void flush(ServerLevel level){
        var lines=LINES.get(level);if(lines==null)return;
        var actions=new ArrayList<Runnable>();
        lines.removeIf(line->{
            if(line.budget.cancelled||!valid(line.owner,level))return true;
            if(line.budget.held||level.getGameTime()<line.release)return false;
            if(busy(line.owner))return true;
            actions.add(()->{
                double length=line.desired.subtract(line.start).lengthSqr();
                Vec3 stop=contactEnd(level,line.owner,line.spell,line.start,line.desired,line.radius);
                double earliest=length<.000001?0:CombatContactMath.clamp(stop.subtract(line.start).dot(line.desired.subtract(line.start))/length);
                if(ExpansionMagic.damageDanku(level,line.owner,line.start,line.desired,line.budget.remaining,earliest)||WindTechniques.spendBarrier(level,line.owner,line.start,line.desired,line.budget.remaining,earliest))return;
                line.action.run();
            });return true;
        });
        if(lines.isEmpty())LINES.remove(level);
        for(Runnable action:actions)action.run();
    }
    static void unload(net.neoforged.neoforge.event.level.LevelEvent.Unload event){
        if(!(event.getLevel() instanceof ServerLevel level))return;
        var clashes=CLASHES.remove(level);if(clashes!=null)for(Clash c:clashes)if(!c.finished)finish(c,0);
        LINES.remove(level);
    }
    private static void finish(Clash c,int winner){
        c.finished=true;c.a.budget().held=false;c.b.budget().held=false;
        syncPoses(c,true);
        c.a.budget().contest=false;c.b.budget().contest=false;
        c.a.budget().cancelled=winner!=1;c.b.budget().cancelled=winner!=-1;
        if(winner==1)c.a.budget().remaining=Math.max(.01,c.first*.5);
        if(winner==-1)c.b.budget().remaining=Math.max(.01,c.second*.5);
        for(var contact:List.of(c.a,c.b))if(contact.owner() instanceof ServerPlayer p){
            ChargeAnchor.release(p);PacketDistributor.sendToPlayer(p,new MagicNetwork.ClashStatus(0,0,0,0,0,3,Vec3.ZERO,0,0));
            p.sendSystemMessage(Component.literal(winner==0?"Clash dissipated":(winner==1)==(contact==c.a)?"Clash won":"Clash lost"),true);
        }
    }
    private static void syncPoses(Clash c,boolean clear){
        for(var contact:List.of(c.a,c.b))if(contact.owner() instanceof ServerPlayer p){
            Spell spell=contact.budget().spell;
            PacketDistributor.sendToPlayersTrackingEntityAndSelf(p,new MagicNetwork.ClashPose(p.getId(),
                    clear?0:contact.profile().delivery().ordinal()+1,spell==null?-1:spell.ordinal(),clear?Vec3.ZERO:focus(c)));
        }
    }
    private static void hud(ServerPlayer p,Clash c){
        boolean first=c.a.owner()==p;int age=(int)(p.level().getGameTime()-c.began);
        int phase=Math.floorMod(age,PERIOD);
        PacketDistributor.sendToPlayer(p,new MagicNetwork.ClashStatus(c.a.profile().delivery().ordinal()+1,
                (int)Math.round((first?c.score:-c.score)*100),Math.max(1,c.duration-age),phase,first?c.reinforceA:c.reinforceB,CombatInteractionBalance.timingWindow(),focus(c),
                CombatInteractions.clashColor(first?c.a:c.b),CombatInteractions.clashColor(first?c.b:c.a)));
    }
    private static Vec3 focus(Clash c){
        return c.point.add(c.b.start().subtract(c.a.start()).normalize().scale(c.score*Math.min(3,c.a.start().distanceTo(c.b.start())*.18)));
    }
    private static void visual(ServerLevel level,Clash c){
        Vec3 point=focus(c);
        boolean beam=c.a.profile().delivery()==CombatInteractions.Delivery.BEAM;
        for(var contact:List.of(c.a,c.b)){
            Vec3 start=beam?contact.start():point.subtract(contact.velocity().normalize().scale(c.a.profile().delivery()==CombatInteractions.Delivery.MELEE?1.4:2.5));
            if(start.distanceToSqr(point)>.0001) MagicNetwork.effect(level,MagicNetwork.Effect.CLASH_LINK,start,point,~CombatInteractions.clashColor(contact),
                    (float)Math.min(3,Math.max(.2,contact.radius())));
        }
        MagicNetwork.effect(level,MagicNetwork.Effect.CLASH_CORE,point,point.add(0,1,0),-1,(float)Math.min(3,Math.max(.7,(c.a.radius()+c.b.radius())*.6)));
    }
}
