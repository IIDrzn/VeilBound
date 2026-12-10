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

/** Small non-interactive actual block models, owned by one charge/projectile. */
final class EarthBundle {
    private static final Vec3[] OFFSETS={new Vec3(0,0,0),new Vec3(-.57,.20,.16),new Vec3(.49,-.17,-.22),
        new Vec3(.10,.56,-.34),new Vec3(-.16,-.48,.39),new Vec3(.33,.22,.48),new Vec3(-.33,-.12,-.48)};
    private final ArrayList<Display.BlockDisplay> blocks=new ArrayList<>();
    private final ServerLevel level;
    private final Vec3 origin;
    private final BlockState material;
    EarthBundle(ServerPlayer player,EarthMaterials.Supply supply){
        level=player.level();origin=supply.origin()==null?player.position().add(0,.8,0):Vec3.atCenterOf(supply.origin());
        material=supply.material()==null?Blocks.STONE.defaultBlockState():supply.material();
        for(int i=0;i<OFFSETS.length;i++){
            var block=EntityTypes.BLOCK_DISPLAY.create(level,EntitySpawnReason.TRIGGERED);
            if(block==null)continue;
            ((BlockDisplayAccess)block).veilBound$setMaterial(material);
            ((DisplayTransformAccess)block).veilBound$interpolation(2);
            block.setPos(origin);
            // Existing debris expiry is a crash/relog fallback; no physical item or terrain duplication.
            refresh(block);
            if(level.addFreshEntity(block))blocks.add(block);
        }
    }
    private void refresh(Display.BlockDisplay block){
        var tag=new net.minecraft.nbt.CompoundTag();
        tag.putLong("until",level.getGameTime()+8);
        tag.putBoolean("bundle",true);
        block.getPersistentData().put("veil_bound_terrain_debris",tag);
    }
    boolean matches(EarthMaterials.Supply supply){return material.equals(supply.material()==null?Blocks.STONE.defaultBlockState():supply.material());}
    void update(Vec3 center,double radius,double progress){
        double p=Math.clamp(progress,0,1),ease=p*p*(3-2*p);
        for(int i=0;i<blocks.size();i++){
            var b=blocks.get(i);if(b.isRemoved())continue;
            double a=i*2.39996,side=radius*(i==0?.88:.61+.08*Math.sin(a));
            Vec3 at=origin.lerp(center.add(OFFSETS[i].scale(radius)),ease);
            b.setPos(at);
            var q=new Quaternionf().rotateXYZ((float)(.13*Math.sin(a)),(float)(a*.30),(float)(.17*Math.cos(a)));
            float s=(float)Math.max(.06,side*(.25+.75*ease));
            var shift=new Vector3f(-s*.5f,-s*.5f,-s*.5f);
            ((DisplayTransformAccess)b).veilBound$transform(new Transformation(shift,q,new Vector3f(s),new Quaternionf()));
            refresh(b);
        }
    }
    void discard(){for(var b:blocks)b.discard();blocks.clear();}
}
