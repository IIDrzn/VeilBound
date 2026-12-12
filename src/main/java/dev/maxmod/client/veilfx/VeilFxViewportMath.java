package dev.maxmod.client.veilfx;
import static dev.maxmod.client.veilfx.VeilFxTransforms.*;

/** World-camera overlay projection and screen-axis constraint math. Uses configured vertical FOV. */
public final class VeilFxViewportMath {
    private VeilFxViewportMath(){}
    public record Point(double x,double y){
        public double distanceSquared(double xx,double yy){return (x-xx)*(x-xx)+(y-yy)*(y-yy);}
    }
    public static Point project(V world,V eye,V right,V up,V forward,double verticalFov,int width,int height){
        if(width<1||height<1||!Double.isFinite(verticalFov)||verticalFov<=0||verticalFov>=180)return null;
        V relative=world.sub(eye);double depth=relative.dot(forward);
        if(depth<=.05)return null;
        double focal=height*.5/Math.tan(Math.toRadians(verticalFov*.5));
        return new Point(width*.5+relative.dot(right)*focal/depth,height*.5-relative.dot(up)*focal/depth);
    }
    /** Projection of pointer movement onto a one-world-unit screen vector. */
    public static double constrainedDelta(double dx,double dy,double ax,double ay){
        double denominator=ax*ax+ay*ay;
        return denominator<4?0:(dx*ax+dy*ay)/denominator;
    }
}
