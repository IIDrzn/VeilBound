package dev.maxmod;

import com.mojang.math.Transformation;
import dev.maxmod.mixin.BlockDisplayAccess;
import dev.maxmod.mixin.DisplayTransformAccess;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Display;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Bounded, non-interactive block models owned by a charge/projectile. */
final class EarthBundle {
    private record Fragment(Display.BlockDisplay block, Vec3 origin, long born, BlockState material) {}
    private final ArrayList<Fragment> blocks=new ArrayList<>();
    private final ServerLevel level;
    private final BlockState material;
    private final int capacity;
    private final boolean planetary;
    private boolean molten;
    EarthBundle(ServerPlayer player,EarthMaterials.Supply supply){
        level=player.level();capacity=19;planetary=false;
        Vec3 origin=supply.origin()==null?player.position().add(0,.8,0):Vec3.atCenterOf(supply.origin());
        material=supply.material()==null?Blocks.STONE.defaultBlockState():supply.material();
        for(int i=0;i<capacity;i++){
            Vec3 from=origin; BlockState rock=material;
            if(supply.origin()!=null && i>0){
                double a=i*2.3999632297, range=1.1+1.7*(i%3)/2d;
                BlockPos nearby=supply.origin().offset((int)Math.round(Math.cos(a)*range),0,(int)Math.round(Math.sin(a)*range));
                for(int y=2;y>=-2;y--){
                    BlockPos p=nearby.offset(0,y,0);
                    if(EarthMaterials.valid(player,p) && level.getBlockState(p.above()).isAir()){
                        from=Vec3.atCenterOf(p);rock=level.getBlockState(p);break;
                    }
                }
            }
            add(rock,from);
        }
    }
    EarthBundle(ServerLevel level){this.level=level;material=Blocks.STONE.defaultBlockState();capacity=37;planetary=true;}
    void add(BlockState rock,Vec3 from){
        if(blocks.size()>=capacity)return;
        var block=EntityTypes.BLOCK_DISPLAY.create(level,EntitySpawnReason.TRIGGERED);
        if(block==null)return;
        ((BlockDisplayAccess)block).veilBound$setMaterial(rock);
        ((DisplayTransformAccess)block).veilBound$interpolation(2);
        block.setPos(from);refresh(block);
        if(level.addFreshEntity(block))blocks.add(new Fragment(block,from,level.getGameTime(),rock));
    }
    void melt(){
        if(molten)return;molten=true;
        for(int i=0;i<blocks.size();i++){
            var b=blocks.get(i).block();
            if(!b.isRemoved())((BlockDisplayAccess)b).veilBound$setMaterial(i%4==0?Blocks.OBSIDIAN.defaultBlockState():Blocks.MAGMA_BLOCK.defaultBlockState());
        }
    }
    private void refresh(Display.BlockDisplay block){
        var tag=new net.minecraft.nbt.CompoundTag();
        tag.putLong("until",level.getGameTime()+8);
        tag.putBoolean("bundle",true);
        block.getPersistentData().put("veil_bound_terrain_debris",tag);
    }
    boolean matches(EarthMaterials.Supply supply){return material.equals(supply.material()==null?Blocks.STONE.defaultBlockState():supply.material());}
    boolean empty(){return blocks.isEmpty();}
    void update(Vec3 center,double radius,double progress){
        double p=Math.clamp(progress,0,1);
        for(int i=0;i<blocks.size();i++){
            var fragment=blocks.get(i);var b=fragment.block();if(b.isRemoved())continue;
            double t=planetary?Math.min(p,(level.getGameTime()-fragment.born())/12d):p;
            t=Math.clamp(t,0,1);double ease=t*t*(3-2*t);
            double a=i*2.3999632297;
            double y=1-2*(i-.5)/(capacity-1d), horizontal=Math.sqrt(Math.max(0,1-y*y));
            Vec3 offset=i==0?Vec3.ZERO:new Vec3(Math.cos(a)*horizontal,y,Math.sin(a)*horizontal).scale(radius*.62);
            double side=radius*(i==0?.92:planetary?.48:.52+.06*Math.sin(a));
            Vec3 at=fragment.origin().lerp(center.add(offset),ease);
            b.setPos(at);
            var q=new Quaternionf().rotateXYZ((float)(.22*Math.sin(a)),(float)(a*.30),(float)(.24*Math.cos(a)));
            float s=(float)Math.max(.06,side*(.25+.75*ease));
            var shift=q.transform(new Vector3f(-s*.5f,-s*.5f,-s*.5f));
            ((DisplayTransformAccess)b).veilBound$transform(new Transformation(shift,q,new Vector3f(s),new Quaternionf()));
            refresh(b);
        }
    }
    void discard(){for(var f:blocks)f.block().discard();blocks.clear();}
}
