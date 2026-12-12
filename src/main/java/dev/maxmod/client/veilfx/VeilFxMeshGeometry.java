package dev.maxmod.client.veilfx;

import static dev.maxmod.client.veilfx.VeilFxTransforms.*;
import static dev.maxmod.client.veilfx.VeilFxGraph.Shape;

/** Parametric meshes for the shared production scene/emission path. Unit bounds, original art. */
public final class VeilFxMeshGeometry {
    private VeilFxMeshGeometry(){}
    public record Sample(V point,V normal){}
    public static V point(Shape shape,double u,double v){
        double theta=u*Math.TAU,cos=Math.cos(theta),sin=Math.sin(theta);
        return switch(shape){
            case ELLIPSOID -> new V(.5*cos*Math.sin(v*Math.PI),.5*Math.cos(v*Math.PI),.5*sin*Math.sin(v*Math.PI));
            case CYLINDER,CONE -> {
                // Caps and side use a single bounded surface with duplicate seam vertices.
                double radius,y;
                if(v<.125){radius=shape==Shape.CONE?0:.5*v/.125;y=.5;}
                else if(v>.875){radius=.5*(1-v)/.125;y=-.5;}
                else{double t=(v-.125)/.75;radius=shape==Shape.CONE?.5*t:.5;y=.5-t;}
                yield new V(radius*cos,y,radius*sin);
            }
            case TORUS,ARC,CRESCENT -> {
                double a=shape==Shape.TORUS?theta:Math.toRadians(-120+240*u);
                double taper=shape==Shape.TORUS?1:Math.pow(Math.max(0,Math.sin(Math.PI*u)),shape==Shape.CRESCENT?.65:.3);
                double minor=(shape==Shape.CRESCENT?.17:.10)*taper;
                double phi=v*Math.TAU,r=.32+minor*Math.cos(phi);
                yield new V(r*Math.cos(a),r*Math.sin(a),minor*Math.sin(phi));
            }
            default -> throw new IllegalArgumentException("Not a mesh shape: "+shape);
        };
    }
    public static Sample sample(Shape shape,double u,double v){
        V p=point(shape,u,v);double h=.0001;
        V du=point(shape,Math.min(1,u+h),v).sub(point(shape,Math.max(0,u-h),v));
        V dv=point(shape,u,Math.min(1,v+h)).sub(point(shape,u,Math.max(0,v-h)));
        V normal=du.cross(dv).unit();
        if(normal.lengthSquared()<.5)normal=p.unit();
        if(normal.lengthSquared()<.5)normal=V.Y;
        return new Sample(p,normal);
    }
}
