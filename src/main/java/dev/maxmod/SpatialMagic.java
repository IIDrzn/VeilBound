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
    private static final String ANCHOR="spatial_anchor",ANCHORS="spatial_anchors",SELECTED="spatial_selected",GATE_READY="spatial_gate_ready";
    static final int ANCHOR_COUNT=3;
    private static final Map<ServerPlayer,Gate> GATES=new WeakHashMap<>();
    private record Gate(ServerLevel level,Vec3 feet,Vec3 facing,long begins,long ends,boolean armed,int slot,Anchor target){}
    private record Anchor(String dimension,BlockPos feet){}
    private SpatialMagic(){}
    static boolean handles(Spell s){return s!=null&&switch(s){case SPATIAL_FOLD,RIFT_ANCHOR,SPATIAL_SHEAR,RIFT_GATE->true;default->false;};}
    static boolean publicDimension(ServerPlayer p,ServerLevel l){
        var key=l.dimension();
        return key==Level.OVERWORLD||key==Level.NETHER||key==Level.END
                ||key==HuecoTravel.LEVEL&&(p.isCreative()||Spellbook.hasTwinAnchor(p))
                ||key==HuecoTravel.NAMEK&&(p.isCreative()||Spellbook.knows(p,Spell.GRAN_REY_CERO));
    }
    private static boolean travelAllowed(ServerPlayer p){
        return p.isAlive()&&!p.isSpectator()&&!p.isPassenger()&&!p.isSleeping()&&!p.isFallFlying()
            &&!HeavenlyRestriction.active(p)&&!Fullbring.sealed(p)&&!TemporalMagic.locked(p)&&!CurtainVeils.noMagic(p)
            &&!ClosedDomains.locked(p)&&!ClosedDomains.forming(p)&&!CombatClashes.busy(p)&&!CombatFlow.stunned(p)&&!TemporalMagic.frozen(p)
            &&!UtilityMagic.combatTagged(p)&&!DimensionalGates.simulated(p)&&!SpacePlanets.visitingPlanet(p);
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
    private static CompoundTag anchors(ServerPlayer p){
        var book=Spellbook.data(p);var bank=book.getCompoundOrEmpty(ANCHORS);
        // Migrate the original single-anchor layout once; preserve its exact destination.
        if(!book.contains(ANCHORS)){
            var old=book.getCompoundOrEmpty(ANCHOR);
            if(old.contains("feet"))bank.put("0",old.copy());
            book.put(ANCHORS,bank);
        }
        return bank;
    }
    private static int selected(ServerPlayer p){return Math.clamp(Spellbook.data(p).getIntOr(SELECTED,0),0,ANCHOR_COUNT-1);}
    private static Anchor anchor(ServerPlayer p,int slot){
        var tag=anchors(p).getCompoundOrEmpty(Integer.toString(slot));
        return tag.contains("feet")?new Anchor(tag.getStringOr("dimension",""),BlockPos.of(tag.getLongOr("feet",0))):null;
    }
    private static void mark(ServerPlayer p,int slot,ServerLevel level,BlockPos feet){
        var tag=new CompoundTag();tag.putString("dimension",level.dimension().identifier().toString());tag.putLong("feet",feet.asLong());
        anchors(p).put(Integer.toString(slot),tag);
    }
    private static String label(Anchor a){return a==null?"Empty":a.dimension+" · "+a.feet.getX()+", "+a.feet.getY()+", "+a.feet.getZ();}
    static boolean select(ServerPlayer p,int slot){
        if(slot<0||slot>=ANCHOR_COUNT||!Spellbook.knows(p,Spell.RIFT_ANCHOR)||!travelAllowed(p))return false;
        clear(p);Spellbook.data(p).putInt(SELECTED,slot);tell(p,"Rift Anchor "+(slot+1)+": "+label(anchor(p,slot)));return true;
    }
    static int report(ServerPlayer p){
        if(!Spellbook.knows(p,Spell.RIFT_ANCHOR))return 0;
        for(int i=0;i<ANCHOR_COUNT;i++)p.sendSystemMessage(Component.literal((i==selected(p)?"▶ ":"   ")+"Anchor "+(i+1)+": "+label(anchor(p,i))));
        p.sendSystemMessage(Component.literal("Cast Rift Anchor to save the selected slot. Sneak-cast or /veil spatial select <1-3> to change slots."));
        return 1;
    }
    private static ServerLevel destination(ServerPlayer p,Anchor target){
        if(target==null)return null;
        for(var key:java.util.List.of(Level.OVERWORLD,Level.NETHER,Level.END,HuecoTravel.LEVEL,HuecoTravel.NAMEK))
            if(key.identifier().toString().equals(target.dimension)){
                var level=p.level().getServer().getLevel(key);return level!=null&&publicDimension(p,level)?level:null;
            }
        return null;
    }
    static int recovery(ServerPlayer p){
        return Spellbook.noCooldowns(p)?0:(int)Math.clamp(Spellbook.data(p).getLongOr(GATE_READY,0)-clock(p),0,Integer.MAX_VALUE);
    }
    static void resetRecovery(ServerPlayer p){Spellbook.data(p).remove(GATE_READY);}
    private static boolean apertureContains(Gate gate,Vec3 at){
        Vec3 d=at.subtract(gate.feet),side=new Vec3(0,1,0).cross(gate.facing);
        return Math.abs(d.dot(side))<=.72&&Math.abs(d.dot(gate.facing))<=.65&&Math.abs(d.y)<=.3;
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
        if(!p.isShiftKeyDown()){if(!gate.armed)GATES.put(p,new Gate(gate.level,gate.feet,gate.facing,gate.begins,gate.ends,true,gate.slot,gate.target));return;}
        if(!gate.armed||now-gate.begins<8||!apertureContains(gate,p.position()))return;
        clear(p);
        if(!p.onGround()||!safe(p,p.level(),BlockPos.containing(gate.feet))){tell(p,"The departure point is no longer safe.");return;}
        ServerLevel to=destination(p,gate.target);BlockPos feet=gate.target.feet;
        if(to==null||!to.isInWorldBounds(feet)||!to.getWorldBorder().isWithinBounds(feet)){tell(p,"The recorded anchor is unavailable.");return;}
        // Only the bounded footprint around a previously recorded server-side anchor.
        for(int x=-1;x<=1;x+=2)for(int z=-1;z<=1;z+=2)to.getChunk(feet.offset(x,0,z));
        if(!safe(p,to,feet)){tell(p,"Rift obstructed: the recorded landing is no longer safe.");return;}
        ServerLevel from=p.level();BlockPos oldFeet=BlockPos.containing(gate.feet);
        Vec3 at=center(feet);var event=NeoForge.EVENT_BUS.post(new EntityTeleportEvent.TeleportCommand(p,to,at.x,at.y,at.z));
        if(event.isCanceled()||event.getTarget().distanceToSqr(at)>.0001||!safe(p,to,feet)||!travelAllowed(p))return;
        if(!p.teleportTo(to,at.x,at.y,at.z,Set.of(),p.getYRot(),p.getXRot(),false)){tell(p,"Rift travel was blocked.");return;}
        p.setDeltaMovement(Vec3.ZERO);p.resetFallDistance();
        mark(p,gate.slot,from,oldFeet);
        MagicNetwork.studioEffect(to,MagicNetwork.Effect.SPATIAL_FOLD,at,at.add(Vec3.directionFromRotation(0,p.getYRot()).scale(.02)),p.getId(),1,MagicNetwork.VisualOrigin.RIFT_GATE_ARRIVAL,-1);
        to.playSound(null,feet,SoundEvents.END_PORTAL_SPAWN,SoundSource.PLAYERS,.7f,1.3f);
        Spellbook.practice(p,Spell.RIFT_GATE);
        tell(p,"Rift crossed. Anchor "+(gate.slot+1)+" now points to your departure.");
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
            if(!travelAllowed(p)||!publicDimension(p,level)||!p.onGround()){tell(p,"Anchor travel requires an unlocked public world and safe ground, outside combat or orbital travel.");return false;}
            if(s==Spell.RIFT_ANCHOR&&p.isShiftKeyDown()){select(p,(selected(p)+1)%ANCHOR_COUNT);return false;}
            BlockPos pos=p.blockPosition();if(!safe(p,level,pos)){tell(p,"Find an unobstructed solid landing.");return false;}
            if(s==Spell.RIFT_ANCHOR){
                int slot=selected(p);var existing=anchor(p,slot);
                boolean changed=existing==null||!level.dimension().identifier().toString().equals(existing.dimension)||!pos.equals(existing.feet);
                clear(p);mark(p,slot,level,pos);
                MagicNetwork.effect(p,MagicNetwork.Effect.SPATIAL_ANCHOR,center(pos),center(pos).add(0,2,0),1);
                if(changed)Spellbook.practice(p,s);
                tell(p,"Anchor "+(slot+1)+" recorded: "+label(anchor(p,slot)));
            }else{
                var book=Spellbook.data(p);int slot=selected(p);Anchor target=anchor(p,slot);ServerLevel to=destination(p,target);
                if(to==null){tell(p,"Anchor "+(slot+1)+" is empty or its world is unavailable.");return false;}
                if(to==level&&target.feet.distSqr(pos)<16){tell(p,"The anchor must be at least four blocks away.");return false;}
                if(recovery(p)>0){tell(p,"Rift recovery: "+(recovery(p)+19)/20+"s");return false;}
                Vec3 facing=Vec3.directionFromRotation(0,p.getYRot());BlockPos opening=null;
                for(double distance:new double[]{2,1.5,1}){
                    BlockPos candidate=BlockPos.containing(start.add(facing.scale(distance)));
                    if(candidate.equals(pos)||!safe(p,level,candidate))continue;
                    Vec3 at=center(candidate),a=start.add(0,.8,0),b=at.add(0,.8,0);
                    if(AdvancedMagic.traceAttack(p,a,b).distanceToSqr(b)>.01||ClosedDomains.barrier(level,a,b)!=null||CurtainVeils.projectileHit(level,a,b)!=null)continue;
                    opening=candidate;break;
                }
                if(opening==null){tell(p,"Clear a two-block-high space directly ahead for the gate.");return false;}
                clear(p);
                book.putLong(GATE_READY,clock(p)+Spellbook.cooldown(p,s));
                long local=level.getGameTime();Gate gate=new Gate(level,center(opening),facing,local,local+120,false,slot,target);
                GATES.put(p,gate);portal(p,gate);tell(p,"Rift to anchor "+(slot+1)+" · "+label(target)+" · walk into the aperture and sneak within six seconds.");
            }
        }
        level.playSound(null,p.blockPosition(),SoundEvents.AMETHYST_BLOCK_CHIME,SoundSource.PLAYERS,.8f,.72f);
        return true;
    }
}
