package dev.maxmod.client;

import dev.maxmod.MagicNetwork;
import net.minecraft.world.phys.Vec3;

/** Supreme-only volumetric meshes, independent of the base Shrine renderer. */
final class HeianVisuals {
    private static final Vec3 UP=new Vec3(0,1,0);
    private HeianVisuals(){}
    static boolean supports(MagicNetwork.Effect effect){return switch(effect){
        case HEIAN_FURNACE_CHARGE,HEIAN_FURNACE_SHOT,HEIAN_FURNACE_IMPACT -> true;
        default -> false;
    };}
    private static int tint(int rgb,float a){return (Math.round(255*Math.clamp(a,0,1))<<24)|(rgb&0xffffff);}
    private static Vec3 side(Vec3 axis){Vec3 x=axis.cross(UP).normalize();return x.lengthSqr()<.001?new Vec3(1,0,0):x;}
    private static void face(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color,float u,float U,float v,float V){
        out.vertex(a,color,u,v);out.vertex(b,color,U,v);out.vertex(c,color,U,V);out.vertex(d,color,u,V);
    }
    private static void volume(SpellSurfaces.Writer out,Vec3 a,Vec3 b,double r,double tip,float age,int color,int sides,int rows){
        Vec3 axis=b.subtract(a).normalize();if(axis.lengthSqr()<.001)return;
        Vec3 x=side(axis),y=axis.cross(x).normalize();
        for(int i=0;i<sides;i++)for(int j=0;j<rows;j++){
            float u=i/(float)sides,U=(i+1)/(float)sides,v=j/(float)rows,V=(j+1)/(float)rows;
            face(out,point(a,b,x,y,u,v,r,tip,age),point(a,b,x,y,U,v,r,tip,age),
                point(a,b,x,y,U,V,r,tip,age),point(a,b,x,y,u,V,r,tip,age),color,u,U,v,V);
        }
    }
    private static Vec3 point(Vec3 a,Vec3 b,Vec3 x,Vec3 y,float u,float v,double r,double tip,float age){
        double angle=u*Math.TAU+v*.48+age*.022;
        double radius=(r+(tip-r)*v)*(1+.13*Math.sin(angle*7+v*14-age*.18));
        return a.lerp(b,v).add(x.scale(Math.cos(angle)*radius)).add(y.scale(Math.sin(angle)*radius));
    }
    private static void ring(SpellSurfaces.Writer out,Vec3 at,double r,double width,int color){
        if(r<=.01)return;
        for(int i=0;i<64;i++){
            double a=i*Math.TAU/64,b=(i+1)*Math.TAU/64;
            Vec3 x=new Vec3(Math.cos(a),0,Math.sin(a)),y=new Vec3(Math.cos(b),0,Math.sin(b));
            face(out,at.add(x.scale(r)),at.add(y.scale(r)),at.add(y.scale(Math.max(0,r-width))),at.add(x.scale(Math.max(0,r-width))),color,i/64f,(i+1)/64f,0,1);
        }
    }
    static void furnace(SpellSurfaces.Writer out,MagicNetwork.Visual v,Vec3 a,Vec3 b,float age,float fade){
        Vec3 axis=b.subtract(a).normalize();if(axis.lengthSqr()<.001)return;
        if(v.effect()==MagicNetwork.Effect.HEIAN_FURNACE_IMPACT){
            double grow=Math.clamp(age/18,0,1),radius=Math.abs(v.scale())*Math.clamp(age/32,0,1);
            for(int i=0;i<7;i++){double q=Math.clamp((age-i*4)/38,0,1);if(q>0&&q<1)ring(out,a.add(0,.12+i*.23,0),q*Math.abs(v.scale()),1.2+2*q,tint(0xff6a33,fade*(float)(1-q)));}
            volume(out,a,a.add(0,84*grow,0),5+radius*.14,1+radius*.055,age,tint(0xff9b44,fade),24,16);
            return;
        }
        double scale=v.effect()==MagicNetwork.Effect.HEIAN_FURNACE_CHARGE?Math.max(.15,Math.abs(v.scale())):1;
        Vec3 root=a.subtract(axis.scale(1.8*scale)),nose=b.add(axis.scale(2.8*scale));
        volume(out,root,nose,1.1*scale,.06,age,tint(0xffba63,fade),20,10);
    }
    static void flatCut(SpellSurfaces.Writer out,Vec3 center,Vec3 axis,Vec3 widthAxis,double length,double width,float fade){
        Vec3 a=center.subtract(axis.scale(length)),b=center.add(axis.scale(length)),w=widthAxis.normalize().scale(width);
        face(out,a,center.subtract(w),b,center.add(w),tint(0x190e18,fade),0,1,0,1);
        w=w.scale(.42);
        face(out,a,center.subtract(w),b,center.add(w),tint(0xfff1f2,fade),0,1,0,1);
    }
    static void spatialCut(SpellSurfaces.Writer out,Vec3 start,Vec3 end,Vec3 blade,double span,float age,float fade){
        double progress=Math.clamp((age+1)/5,0,1);
        for(int i=0;i<30;i++){
            double a=i/30d,b=(i+1)/30d;if(a>=progress)break;b=Math.min(b,progress);
            Vec3 p=start.lerp(end,a),q=start.lerp(end,b);
            double w=span*Math.pow(Math.sin(Math.PI*a),.72),W=span*Math.pow(Math.sin(Math.PI*b),.72);
            for(int sign:new int[]{-1,1}){
                Vec3 u=p.add(blade.scale(sign*w)),v=q.add(blade.scale(sign*W));
                face(out,p,q,v,u,tint(0x190f1c,fade*.86f),(float)a,(float)b,0,1);
                Vec3 inner=p.add(blade.scale(sign*w*.94)),in=q.add(blade.scale(sign*W*.94));
                face(out,inner,in,v,u,tint(0xfff5f3,fade),(float)a,(float)b,0,1);
            }
        }
    }
    // Surface-locked concentric polygon web with irregular radial spokes.
    static void web(SpellSurfaces.Writer out,Vec3 center,Vec3 normal,double radius,double grow,float fade){
        Vec3 x=side(normal),y=normal.cross(x).normalize();
        Vec3 origin=center.add(normal.scale(.035));
        int count=10;
        Vec3[][] points=new Vec3[4][count];
        for(int k=0;k<4;k++)for(int i=0;i<count;i++){
            double a=(i+.10*Math.sin(i*2.4))*Math.TAU/count;
            double r=radius*(k+1)/4d*(.88+.12*Math.sin(i*3.1+k*.7))*grow;
            points[k][i]=origin.add(x.scale(Math.cos(a)*r)).add(y.scale(Math.sin(a)*r));
        }
        for(int i=0;i<count;i++){
            webLine(out,origin,points[3][i],normal,.09,fade);
            for(int k=0;k<4;k++)webLine(out,points[k][i],points[k][(i+1)%count],normal,.064,fade);
        }
    }
    private static void webLine(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 normal,double width,float fade){
        Vec3 offset=b.subtract(a).cross(normal).normalize();
        if(offset.lengthSqr()<.001)return;
        Vec3 w=offset.scale(width);
        face(out,a.subtract(w),b.subtract(w),b.add(w),a.add(w),tint(0x220e19,fade),0,1,0,1);
        a=a.add(normal.scale(.006));b=b.add(normal.scale(.006));w=offset.scale(width*.38);
        face(out,a.subtract(w),b.subtract(w),b.add(w),a.add(w),tint(0xffe9e9,fade),0,1,0,1);
    }
    static void material(SpellSurfaces.Writer out,SpellMaterials.Surface s,Vec3 camera){
        var v=s.effect();Vec3 a=v.start().subtract(camera),b=v.end().subtract(camera);
        float age=s.age(),fade=s.opacity();Vec3 axis=b.subtract(a).normalize();if(axis.lengthSqr()<.001)return;
        switch(v.effect()){
            case HEIAN_SLASH -> {
                double t=Math.clamp((age+1)/5,0,1),h=Math.abs(v.scale())*.70;
                Vec3 right=side(axis),up=right.cross(axis).normalize(),blade=up.add(right.scale(-.18)).normalize(),normal=axis.cross(blade).normalize();
                // Narrow parallax fringe along the two edges of the single white/black fault.
                for(int sign:new int[]{-1,1}){
                    Vec3 root=a.add(blade.scale(sign*h*.38)),tip=a.lerp(b,t).add(blade.scale(sign*h));
                    face(out,root.add(normal.scale(.045)),tip.add(normal.scale(.045)),tip.add(blade.scale(sign*.36)).add(normal.scale(.045)),root.add(blade.scale(sign*.19)).add(normal.scale(.045)),tint(0xf45b78,fade*.72f),0,(float)t,0,1);
                }
            }
            case HEIAN_CLEAVE -> {
                if(v.scale()<0)break; // Surface web is rendered in the emissive white pass.
                double r=Math.abs(v.scale())*Math.clamp((age+1)/8,0,1);Vec3 x=side(axis),y=axis.cross(x).normalize();
                for(int j=0;j<7;j++){double q=j*Math.TAU/7;Vec3 d=x.scale(Math.cos(q)).add(y.scale(Math.sin(q)));
                    volume(out,a.subtract(d.scale(r)),a.add(d.scale(r)),.15,.025,age,tint(0xfc1738,fade*.62f),8,8);}
            }
            case HEIAN_FURNACE_IMPACT -> {
                double grow=Math.clamp(age/18,0,1),r=Math.abs(v.scale())*Math.clamp(age/30,0,1);
                volume(out,a,a.add(0,84*grow,0),8+r*.18,2+r*.10,age,tint(0xff3244,fade*.92f),36,24);
                for(int i=0;i<15;i++){double q=i*2.399963;Vec3 d=new Vec3(Math.cos(q),0,Math.sin(q)),root=a.add(d.scale(r*(.28+.04*(i%9))));
                    volume(out,root,root.add(d.scale(3+i%5)).add(0,(8+i%7*4)*grow,0),1.0+i%3*.35,.04,age+i,tint(0xf42232,fade*.76f),8,8);}
            }
            case HEIAN_FURNACE_CHARGE, HEIAN_FURNACE_SHOT -> {
                double power=v.effect()==MagicNetwork.Effect.HEIAN_FURNACE_CHARGE?Math.max(.15,Math.abs(v.scale())):1;
                Vec3 nose=b.add(axis.scale(3*power)),root=a.subtract(axis.scale(2.6*power));
                volume(out,root,nose,1.5*power,.05,age,tint(0xff2944,fade),24,16);
                Vec3 x=side(axis),y=axis.cross(x).normalize();
                for(int i=0;i<6;i++){double q=i*Math.TAU/6+age*.12;Vec3 d=x.scale(Math.cos(q)).add(y.scale(Math.sin(q)));
                    volume(out,root.add(d.scale(1.3*power)),nose,.32*power,.025,age,tint(0xd31635,fade*.8f),8,8);}
            }
            default -> {}
        }
    }
}
