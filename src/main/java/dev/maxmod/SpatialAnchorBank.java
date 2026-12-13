package dev.maxmod;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;

/** Persistent storage and portal trigger geometry shared by gameplay and standalone regression tests. */
public final class SpatialAnchorBank {
    public static final int COUNT=3;
    static final String SELECTED="spatial_selected";
    private SpatialAnchorBank(){}
    public static CompoundTag open(CompoundTag book){
        var bank=book.getCompoundOrEmpty("spatial_anchors");
        if(!book.contains("spatial_anchors")){
            var legacy=book.getCompoundOrEmpty("spatial_anchor");
            if(legacy.contains("feet"))bank.put("0",legacy.copy());
            book.put("spatial_anchors",bank);
        }
        return bank;
    }
    public static int selected(CompoundTag book){return Math.clamp(book.getIntOr(SELECTED,0),0,COUNT-1);}
    public static boolean apertureContains(Vec3 center,Vec3 forward,Vec3 at){
        Vec3 normal=forward.multiply(1,0,1).normalize();
        if(normal.lengthSqr()<.01)return false;
        Vec3 d=at.subtract(center),side=new Vec3(0,1,0).cross(normal);
        return Math.abs(d.dot(side))<=.72&&Math.abs(d.dot(normal))<=.65&&Math.abs(d.y)<=.3;
    }
}
