package dev.maxmod;

import net.minecraft.world.phys.Vec3;

/** Virtual hinge in model-local units. The two segments share a centerline;
 * independent upper/lower pitch simulates a joint without changing the entity rig. */
public record LimbArticulation(double hinge,double length,double upperPitch,double lowerPitch){
    public LimbArticulation{
        if(!(hinge>0&&length>hinge))throw new IllegalArgumentException("Invalid virtual hinge");
    }
    private double angle(double y){
        double t=Math.clamp((y-hinge+.045)/.09,0,1);
        return upperPitch+(lowerPitch-upperPitch)*t*t*(3-2*t);
    }
    public Vec3 point(Vec3 p){
        double proximal=Math.min(p.y,hinge),distal=Math.max(0,p.y-hinge),a=angle(p.y);
        double y=proximal*Math.cos(upperPitch)+distal*Math.cos(lowerPitch);
        double z=proximal*Math.sin(upperPitch)+distal*Math.sin(lowerPitch);
        return new Vec3(p.x,y-p.z*Math.sin(a),z+p.z*Math.cos(a));
    }
    public Vec3 normal(Vec3 n,double y){
        double a=angle(y);
        return new Vec3(n.x,n.y*Math.cos(a)-n.z*Math.sin(a),n.y*Math.sin(a)+n.z*Math.cos(a));
    }
    public double bottom(double halfDepth){
        double bottom=0;
        for(int i=0;i<=48;i++){
            double y=length*i/48d;
            bottom=Math.max(bottom,Math.max(point(new Vec3(0,y,halfDepth)).y,point(new Vec3(0,y,-halfDepth)).y));
        }
        return bottom;
    }
}
