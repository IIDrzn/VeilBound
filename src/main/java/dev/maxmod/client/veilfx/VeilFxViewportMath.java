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
    public static V ray(V right,V up,V forward,double fov,int width,int height,double x,double y){
        double focal=height*.5/Math.tan(Math.toRadians(fov*.5));
        return forward.add(right.mul((x-width*.5)/focal)).add(up.mul((height*.5-y)/focal)).unit();
    }
    /** Double-sided ray/triangle hit in camera-relative space. Miss = +infinity. */
    public static double hit(V ray,V a,V b,V c){
        V e1=b.sub(a),e2=c.sub(a),p=ray.cross(e2);
        double det=e1.dot(p);if(Math.abs(det)<1e-9)return Double.POSITIVE_INFINITY;
        V t=a.mul(-1);double u=t.dot(p)/det;if(u<0||u>1)return Double.POSITIVE_INFINITY;
        V q=t.cross(e1);double v=ray.dot(q)/det;if(v<0||u+v>1)return Double.POSITIVE_INFINITY;
        double d=e2.dot(q)/det;return d>.05?d:Double.POSITIVE_INFINITY;
    }
    /** Projection of pointer movement onto a one-world-unit screen vector. */
    public static double constrainedDelta(double dx,double dy,double ax,double ay){
        double denominator=ax*ax+ay*ay;
        return denominator<4?0:(dx*ax+dy*ay)/denominator;
    }
}
