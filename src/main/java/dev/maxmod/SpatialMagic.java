package dev.maxmod;

import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityTeleportEvent;

/** Owner-only visited-location travel. Never accepts client coordinates or arbitrary dimension IDs. */
final class SpatialMagic {
    private static final String ANCHOR="spatial_anchor",GATE_READY="spatial_gate_ready";
    private static final Map<ServerPlayer,Gate> GATES=new WeakHashMap<>();
    private record Gate(ServerLevel level,Vec3 feet,Vec3 facing,long begins,long ends,boolean armed){}
    private SpatialMagic(){}
    static boolean handles(Spell s){return s!=null&&switch(s){case SPATIAL_FOLD,RIFT_ANCHOR,SPATIAL_SHEAR,RIFT_GATE->true;default->false;};}
    static boolean publicDimension(ServerLevel l){return l.dimension()==Level.OVERWORLD||l.dimension()==Level.NETHER||l.dimension()==Level.END;}
    private static boolean travelAllowed(ServerPlayer p){
        return p.isAlive()&&!p.isSpectator()&&!p.isPassenger()&&!p.isSleeping()&&!p.isFallFlying()
            &&!HeavenlyRestriction.active(p)&&!Fullbring.sealed(p)&&!TemporalMagic.locked(p)&&!CurtainVeils.noMagic(p)
            &&!ClosedDomains.locked(p)&&!ClosedDomains.forming(p)&&!UtilityMagic.combatTagged(p)&&!DimensionalGates.simulated(p);
    }
    private static long clock(ServerPlayer p){return p.level().getServer().overworld().getGameTime();}
    static void unlock(ServerPlayer p,CompoundTag b){
        for(Spell s:new Spell[]{Spell.RIFT_ANCHOR,Spell.SPATIAL_SHEAR,Spell.RIFT_GATE}){
            if(b.getBooleanOr(s.id,false))continue;
            if(!TechniqueProgression.forSpell(s).requirements().stream().allMatch(r->Spellbook.knows(p,r.spell())&&Spellbook.masteryCredits(p,r.spell())>=r.credits()))continue;
            b.putBoolean(s.id,true);p.sendSystemMessage(Component.translatable("message.maxmod.learned",s.nameText()),true);
        }
    }
    private static void tell(ServerPlayer p,String message){p.sendSystemMessage(Component.literal(message),true);}
    private static Vec3 center(BlockPos pos){return Vec3.atBottomCenterOf(pos);}
    private static boolean safe(ServerPlayer p,ServerLevel level,BlockPos feet){
        Vec3 at=center(feet);AABB box=p.getBoundingBox().move(at.subtract(p.position()));
        BlockPos min=BlockPos.containing(box.minX,box.minY-.1,box.minZ),max=BlockPos.containing(box.maxX,box.maxY,box.maxZ);
        if(!level.isInWorldBounds(min)||!level.isInWorldBounds(max)||!level.hasChunksAt(min,max)
                ||!level.getWorldBorder().isWithinBounds(box)||!level.mayInteract(p,feet)||!level.mayInteract(p,feet.below())
                ||CurtainVeils.noMagic(level,at)||!level.getBlockState(feet.below()).isFaceSturdy(level,feet.below(),Direction.UP)
                ||!level.getFluidState(feet).isEmpty()||!level.getFluidState(feet.above()).isEmpty()
                ||level.getBlockState(feet).is(Blocks.FIRE)||level.getBlockState(feet).is(Blocks.SOUL_FIRE)
                ||level.getBlockState(feet.below()).is(Blocks.MAGMA_BLOCK)||level.getBlockState(feet.below()).is(Blocks.CAMPFIRE)
                ||level.getBlockState(feet.below()).is(Blocks.SOUL_CAMPFIRE))return false;
        return level.noCollision(p,box);
    }
    private static void mark(ServerPlayer p,ServerLevel level,BlockPos feet){
        var tag=new CompoundTag();tag.putString("dimension",level.dimension().identifier().toString());tag.putLong("feet",feet.asLong());
        Spellbook.data(p).put(ANCHOR,tag);
    }
    private static ServerLevel destination(ServerPlayer p,CompoundTag tag){
        String id=tag.getStringOr("dimension","");
        for(var key:java.util.List.of(Level.OVERWORLD,Level.NETHER,Level.END))
            if(key.identifier().toString().equals(id))return p.level().getServer().getLevel(key);
        return null;
    }
    static void clear(ServerPlayer p){Gate g=GATES.remove(p);if(g!=null)MagicNetwork.effect(g.level,MagicNetwork.Effect.SPATIAL_GATE,g.feet,g.feet.add(g.facing),p.getId(),0);}
    private static void portal(ServerPlayer p,Gate gate){
        MagicNetwork.studioEffect(p,MagicNetwork.Effect.SPATIAL_GATE,gate.feet,gate.feet.add(gate.facing),1,MagicNetwork.VisualOrigin.RIFT_GATE_OPEN,Math.clamp((p.level().getGameTime()-gate.begins)/120f,0,1));
    }
    static void tick(ServerPlayer p){
        Gate gate=GATES.get(p);if(gate==null)return;
        long now=p.level().getGameTime();
        if(gate.level!=p.level()||now>=gate.ends||!travelAllowed(p)||!Spellbook.equipped(p,Spell.RIFT_GATE)||p.position().distanceToSqr(gate.feet)>36){clear(p);return;}
        if(now%8==0)portal(p,gate);
        if(!p.isShiftKeyDown()){if(!gate.armed)GATES.put(p,new Gate(gate.level,gate.feet,gate.facing,gate.begins,gate.ends,true));return;}
        if(!gate.armed||now-gate.begins<8||p.position().distanceToSqr(gate.feet)>2.25)return;
        clear(p);
        if(!p.onGround()||!safe(p,p.level(),BlockPos.containing(gate.feet))){tell(p,"The departure point is no longer safe.");return;}
        var tag=Spellbook.data(p).getCompoundOrEmpty(ANCHOR);ServerLevel to=destination(p,tag);
        BlockPos feet=BlockPos.of(tag.getLongOr("feet",0));
        if(to==null||!tag.contains("feet")||!to.isInWorldBounds(feet)||!to.getWorldBorder().isWithinBounds(feet)){tell(p,"The recorded anchor is unavailable.");return;}
        // Only the bounded footprint around a previously recorded server-side anchor.
        for(int x=-1;x<=1;x+=2)for(int z=-1;z<=1;z+=2)to.getChunk(feet.offset(x,0,z));
        if(!safe(p,to,feet)){tell(p,"Rift obstructed: the recorded landing is no longer safe.");return;}
        ServerLevel from=p.level();BlockPos oldFeet=BlockPos.containing(gate.feet);
        Vec3 at=center(feet);var event=NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(p,to,at.x,at.y,at.z));
        if(event.isCanceled()||event.getTarget().distanceToSqr(at)>.0001||!safe(p,to,feet)||!travelAllowed(p))return;
        if(!p.teleportTo(to,at.x,at.y,at.z,Set.of(),p.getYRot(),p.getXRot(),false)){tell(p,"Rift travel was blocked.");return;}
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
        mark(p,from,oldFeet);
        MagicNetwork.studioEffect(to,MagicNetwork.Effect.SPATIAL_FOLD,at,at.add(Vec3.directionFromRotation(0,p.getYRot()).scale(.02)),p.getId(),1,MagicNetwork.VisualOrigin.RIFT_GATE_ARRIVAL,-1);
        to.playSound(null,feet,SoundEvents.END_PORTAL_SPAWN,SoundSource.PLAYERS,.7f,1.3f);
        Spellbook.practice(p,Spell.RIFT_GATE);
        tell(p,"Rift crossed. Your departure point is now the return anchor.");
    }
    static boolean cast(ServerPlayer p,Spell s){
        if(!handles(s)||!Spellbook.knows(p,s)||HeavenlyRestriction.active(p))return false;
        ServerLevel level=p.level();Vec3 start=p.position(),eye=p.getEyePosition(),look=p.getLookAngle();
        if(s==Spell.SPATIAL_SHEAR){
            Vec3 a=eye.add(look.scale(.2)),b=AdvancedMagic.traceAttack(p,a,a.add(look.scale(12))),axis=b.subtract(a);
            if(axis.lengthSqr()<.3)return false;
            var budget=new PvPBalance.Cast(s);boolean trained=false;
            for(LivingEntity t:level.getEntitiesOfClass(LivingEntity.class,new AABB(a,b).inflate(1.05),e->(e instanceof Enemy||e instanceof ServerPlayer)&&AdvancedMagic.canHit(p,e))){
                Vec3 at=t.getBoundingBox().getCenter(),near=a.add(axis.scale(Math.clamp(at.subtract(a).dot(axis)/axis.lengthSqr(),0,1)));
                if(at.distanceToSqr(near)>1.05*1.05||!p.hasLineOfSight(t)||ClosedDomains.barrier(level,a,at)!=null
                        ||CurtainVeils.projectileHit(level,a,at)!=null||ExpansionMagic.shielded(level,p,a,t))continue;
                if(budget.hit(level,t,AdvancedMagic.damage(level,HuecoMagic.CERO_DAMAGE,p,a),s.damage(p,11,t)))trained|=t instanceof Enemy;
            }
            MagicNetwork.effect(p,MagicNetwork.Effect.SPATIAL_SHEAR,a,b,1);
            if(trained)Spellbook.practice(p,s);
        }else if(s==Spell.SPATIAL_FOLD){
            if(!travelAllowed(p))return false;
            Vec3 end=AdvancedMagic.traceAttack(p,eye,eye.add(look.scale(9)));
            Vec3 landing=null;
            for(double d=Math.min(8,eye.distanceTo(end)-.4);d>=2;d-=.5){
                Vec3 point=start.add(look.scale(d));BlockPos pos=BlockPos.containing(point);
                for(int dy:new int[]{0,-1,1}){
                    Vec3 candidate=center(pos.offset(0,dy,0));
                    if(!safe(p,level,pos.offset(0,dy,0))||ClosedDomains.barrier(level,start,candidate)!=null||CurtainVeils.projectileHit(level,start,candidate)!=null)continue;
                    Vec3 mid=start.add(0,.8,0),arrive=candidate.add(0,.8,0);
                    if(AdvancedMagic.traceAttack(p,mid,arrive).distanceToSqr(arrive)>.01)continue;
                    if(UtilityMagic.approveTeleport(p,candidate)){landing=candidate;break;}
                }
                if(landing!=null)break;
            }
            if(landing==null){tell(p,"No safe landing within sight.");return false;}
            p.teleportTo(landing.x,landing.y,landing.z);p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
            MagicNetwork.studioEffect(p,MagicNetwork.Effect.SPATIAL_FOLD,start,landing,1,MagicNetwork.VisualOrigin.SPATIAL_FOLD,-1);
            Spellbook.practice(p,s);
        }else{
            if(!travelAllowed(p)||!publicDimension(level)||!p.onGround()){tell(p,"Anchor travel requires safe ground in the Overworld, Nether or End, outside combat.");return false;}
            BlockPos pos=p.blockPosition();if(!safe(p,level,pos)){tell(p,"Find an unobstructed solid landing.");return false;}
            if(s==Spell.RIFT_ANCHOR){
                var existing=Spellbook.data(p).getCompoundOrEmpty(ANCHOR);
                boolean changed=!level.dimension().identifier().toString().equals(existing.getStringOr("dimension",""))||existing.getLongOr("feet",0)!=pos.asLong();
                mark(p,level,pos);
                MagicNetwork.effect(p,MagicNetwork.Effect.SPATIAL_ANCHOR,center(pos),center(pos).add(0,2,0),1);
                if(changed)Spellbook.practice(p,s);
                tell(p,"Spatial anchor recorded: "+level.dimension().identifier()+" "+pos.getX()+", "+pos.getY()+", "+pos.getZ());
            }else{
                var book=Spellbook.data(p);var anchor=book.getCompoundOrEmpty(ANCHOR);ServerLevel to=destination(p,anchor);
                if(to==null||!anchor.contains("feet")){tell(p,"Record a Rift Anchor first.");return false;}
                if(to==level&&BlockPos.of(anchor.getLongOr("feet",0)).distSqr(pos)<16){tell(p,"The anchor must be at least four blocks away.");return false;}
                long now=clock(p);if(now<book.getLongOr(GATE_READY,0)){tell(p,"Rift recovery: "+(book.getLongOr(GATE_READY,0)-now+19)/20+"s");return false;}
                book.putLong(GATE_READY,now+Spellbook.cooldown(p,s));
                long local=level.getGameTime();Gate gate=new Gate(level,center(pos),Vec3.directionFromRotation(0,p.getYRot()),local,local+120,false);
                GATES.put(p,gate);portal(p,gate);tell(p,"Rift open for six seconds. Release sneak, then sneak inside the aperture.");
            }
        }
        level.playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.8f,.72f);
        return true;
    }
}
