package dev.maxmod;

import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class ConstructionMagic {
    private record Selection(ServerLevel level,BlockPos first,BlockPos second){}
    private static final Map<ServerPlayer,EnumMap<Spell,Selection>> MARKS=new WeakHashMap<>();
    private static final int LIMIT=256, RANGE=32;
    private ConstructionMagic(){}
    static boolean handles(Spell spell){return spell==Spell.WALL_PLACEMENT||spell==Spell.FLOOR_PLACEMENT||spell==Spell.PILLAR_RAISE||spell==Spell.CONSTRUCTION_FILL;}
    // Return true only when blocks were placed; marking alone grants no mastery.
    static boolean cast(ServerPlayer player,Spell spell){
        ItemStack item=player.getMainHandItem();
        if(!(item.getItem() instanceof BlockItem)){tell(player,"Hold the building block in your main hand.");return false;}
        ServerLevel level=player.level();
        var map=MARKS.computeIfAbsent(player,p->new EnumMap<>(Spell.class));
        Selection old=map.get(spell);
        if(old!=null&&old.level()!=level){map.remove(spell);old=null;}
        boolean shift=player.isShiftKeyDown();
        if(shift&&old!=null&&old.second()!=null&&(spell==Spell.WALL_PLACEMENT||spell==Spell.FLOOR_PLACEMENT)){
            Selection raised=new Selection(level,old.first().above(),old.second().above());
            if(build(player,spell,raised,false)){map.put(spell,raised);return true;}
            return false;
        }
        Vec3 eye=player.getEyePosition();
        var hit=level.clip(new ClipContext(eye,eye.add(player.getLookAngle().scale(RANGE)),ClipContext.Block.OUTLINE,ClipContext.Fluid.NONE,player));
        if(hit.getType()!=HitResult.Type.BLOCK){tell(player,"Aim at a block face to mark a location.");return false;}
        BlockPos pos=hit.getBlockPos().relative(hit.getDirection()).immutable();
        if(!eligible(player,pos)){tell(player,"That location is unavailable.");return false;}
        if(old==null||old.second()!=null){
            map.put(spell,new Selection(level,pos,null));mark(level,pos);tell(player,"First location marked.");return false;
        }
        Selection selected=new Selection(level,old.first(),pos);
        if(!build(player,spell,selected,shift))return false;
        map.put(spell,selected);return true;
    }
    private static boolean eligible(ServerPlayer p,BlockPos pos){
        var l=p.level();return l.hasChunkAt(pos)&&l.isInWorldBounds(pos)&&l.getWorldBorder().isWithinBounds(pos)
                &&l.mayInteract(p,pos)&&p.position().distanceToSqr(Vec3.atCenterOf(pos))<=RANGE*RANGE
                &&!CurtainVeils.noMagic(l,Vec3.atCenterOf(pos));
    }
    private static boolean build(ServerPlayer p,Spell spell,Selection selection,boolean hollow){
        BlockPos a=selection.first(),b=selection.second();var positions=new LinkedHashSet<BlockPos>();
        int x0=Math.min(a.getX(),b.getX()),x1=Math.max(a.getX(),b.getX()),y0=Math.min(a.getY(),b.getY()),y1=Math.max(a.getY(),b.getY()),z0=Math.min(a.getZ(),b.getZ()),z1=Math.max(a.getZ(),b.getZ());
        if(spell==Spell.WALL_PLACEMENT){
            int dx=b.getX()-a.getX(),dz=b.getZ()-a.getZ(),steps=Math.max(Math.abs(dx),Math.abs(dz));
            for(int i=0;i<=steps;i++){double t=steps==0?0:i/(double)steps;positions.add(new BlockPos(a.getX()+(int)Math.round(dx*t),a.getY(),a.getZ()+(int)Math.round(dz*t)));}
        }else if(spell==Spell.PILLAR_RAISE){
            for(int y=y0;y<=y1;y++)positions.add(new BlockPos(a.getX(),y,a.getZ()));
        }else{
            if(spell==Spell.FLOOR_PLACEMENT)y0=y1=a.getY();
            if((long)(x1-x0+1)*(y1-y0+1)*(z1-z0+1)>4096){tell(p,"Selection too large.");return false;}
            for(int y=y0;y<=y1;y++)for(int x=x0;x<=x1;x++)for(int z=z0;z<=z1;z++){
                if(spell==Spell.CONSTRUCTION_FILL&&hollow&&x!=x0&&x!=x1&&y!=y0&&y!=y1&&z!=z0&&z!=z1)continue;
                positions.add(new BlockPos(x,y,z));
                if(positions.size()>LIMIT){tell(p,"Maximum 256 blocks per cast.");return false;}
            }
        }
        if(positions.size()>LIMIT){tell(p,"Maximum 256 blocks per cast.");return false;}
        var l=p.level();int placed=0;var original=p.getMainHandItem().getItem();
        for(BlockPos pos:positions){
            ItemStack stack=p.getMainHandItem();
            if(stack.isEmpty()||stack.getItem()!=original||!(stack.getItem() instanceof BlockItem))break;
            if(!eligible(p,pos)||!l.getBlockState(pos).isAir())continue;
            // Invoke the normal item placement path, including NeoForge placement hooks,
            // survival consumption, block survival checks and orientation.
            var hit=new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
            int before=stack.getCount();
            var result=stack.useOn(new UseOnContext(p,InteractionHand.MAIN_HAND,hit));
            if(p.isCreative())stack.setCount(before);
            if(result.consumesAction()&&!l.getBlockState(pos).isAir()){placed++;mark(l,pos);}
        }
        tell(p,"Placed "+placed+" blocks.");return placed>0;
    }
    private static void mark(ServerLevel l,BlockPos p){l.sendParticles(new DustParticleOptions(0xe8be72,.75f),p.getX()+.5,p.getY()+.5,p.getZ()+.5,4,.3,.3,.3,0);}
    private static void tell(ServerPlayer p,String message){p.sendSystemMessage(Component.literal(message),true);}
}
