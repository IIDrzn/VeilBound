package dev.maxmod.client;

import dev.maxmod.MagicNetwork;
import net.minecraft.world.phys.Vec3;

/** Dedicated release geometry for the five planet signatures. All dimensions derive from server hit geometry. */
final class CelestialSignatureVisual {
    private static final Vec3 Y=new Vec3(0,1,0);
    private CelestialSignatureVisual(){}
    static void draw(SpellSurfaces.Writer out,MagicNetwork.Visual v,Vec3 start,Vec3 end,float time,float fade){
        double size=Math.abs(v.scale());
        if(size<=0||!Double.isFinite(size))return;
        switch(v.effect()){
            case CELESTIAL_FORGE_RING->forge(out,start,Math.min(size,end.y-start.y),size,time,fade);
            case CELESTIAL_ROOT_BLOOM->root(out,start,size,time,fade);
            case CELESTIAL_GLACIER_CORRIDOR->corridor(out,start,end,size,time,fade,0);
            case CELESTIAL_RELAY_CROSS->corridor(out,start,end,size,time,fade,1);
            case CELESTIAL_ASTRAL_SPOKE->corridor(out,start,end,size,time,fade,2);
            default->{}
        }
    }
    private static int color(int rgb,double a){return ((int)(Math.clamp(a,0,1)*255)<<24)|rgb;}
    private static void quad(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int rgba,float u0,float v0,float u1,float v1){
        out.vertex(a,rgba,u0,v0);out.vertex(b,rgba,u1,v0);out.vertex(c,rgba,u1,v1);out.vertex(d,rgba,u0,v1);
    }
    private static Vec3 at(Vec3 c,double radius,double angle,double height){return c.add(Math.cos(angle)*radius,height,Math.sin(angle)*radius);}
    private static void forge(SpellSurfaces.Writer out,Vec3 c,double inner,double outer,float time,float fade){
        double rise=Math.min(1,time/5.0);
        int surface=color(0xffa65c,fade*.82);
        for(int i=0;i<72;i++){
            double a=i*Math.TAU/72,b=(i+1)*Math.TAU/72;
            quad(out,at(c,inner,a,.06),at(c,inner,b,.06),at(c,outer,b,.06),at(c,outer,a,.06),surface,i/12f,0,(i+1)/12f,3);
            double h=(.55+.27*Math.sin(a*11-time*.31))*rise*(1-time/27.0);
            quad(out,at(c,outer,a,.06),at(c,outer,b,.06),at(c,outer,b,h+.06),at(c,outer,a,h+.06),color(0xffca69,fade*.85),i/12f,0,(i+1)/12f,1);
            quad(out,at(c,inner,a,.07),at(c,inner,b,.07),at(c,inner,b,h*.45+.07),at(c,inner,a,h*.45+.07),color(0xff8140,fade*.70),i/12f,0,(i+1)/12f,1);
        }
    }
    private static void root(SpellSurfaces.Writer out,Vec3 c,double r,float time,float fade){
        double rise=Math.sin(Math.PI*Math.min(1,time/24.0));
        for(int i=0;i<12;i++){
            double angle=i*Math.TAU/12;
            Vec3 radial=new Vec3(Math.cos(angle),0,Math.sin(angle)),side=new Vec3(-radial.z,0,radial.x);
            for(int band=0;band<7;band++){
                double t=band/7.0,s=(band+1)/7.0;
                Vec3 a=c.add(radial.scale(r*t)).add(0,.08+Math.sin(t*Math.PI)*rise*.95,0);
                Vec3 b=c.add(radial.scale(r*s)).add(0,.08+Math.sin(s*Math.PI)*rise*.95,0);
                double w=Math.sin(Math.PI*t)*r*.18+.035,z=Math.sin(Math.PI*s)*r*.18+.035;
                quad(out,a.subtract(side.scale(w)),a.add(side.scale(w)),b.add(side.scale(z)),b.subtract(side.scale(z)),color(0x91c679,fade*.90),0,(float)t*3,1,(float)s*3);
                quad(out,a.add(0,.025,0),a.add(0,.13*rise,0),b.add(0,.13*rise,0),b.add(0,.025,0),color(0xd4e6a2,fade*.62),0,(float)t*3,1,(float)s*3);
            }
        }
        for(int i=0;i<48;i++){
            double a=i*Math.TAU/48,b=(i+1)*Math.TAU/48;
            quad(out,at(c,r*.91,a,.08),at(c,r*.91,b,.08),at(c,r,b,.08),at(c,r,a,.08),color(0x9cde78,fade*.7),i/8f,0,(i+1)/8f,1);
        }
    }
    private static void corridor(SpellSurfaces.Writer out,Vec3 start,Vec3 end,double width,float time,float fade,int kind){
        Vec3 axis=end.subtract(start);double len=axis.length();if(len<.01)return;axis=axis.scale(1/len);
        Vec3 side=Y.cross(axis).normalize();if(side.lengthSqr()<.1)side=new Vec3(1,0,0);
        Vec3 up=axis.cross(side).normalize();
        int rgb=kind==0?0x8cdcf3:kind==1?0x75e8d6:0xffe7a8;
        // Longitudinal ribbons preserve the exact server corridor width.
        quad(out,start.subtract(side.scale(width)),start.add(side.scale(width)),end.add(side.scale(width)),end.subtract(side.scale(width)),color(rgb,fade*.68),0,0,1,(float)len*.35f);
        double pulse=Math.sin(Math.PI*Math.min(1,time/24.0));
        if(kind==0){
            int count=Math.max(1,(int)Math.ceil(len/1.4));
            for(int i=0;i<count;i++){
                double t=(i+.5)/count;Vec3 c=start.lerp(end,t);
                double w=width*.78,h=(.7+.35*Math.sin(i*2.1))*pulse+.06;
                Vec3 tip=c.add(up.scale(h));
                for(int j=0;j<4;j++){
                    double a=j*Math.TAU/4,b=(j+1)*Math.TAU/4;
                    Vec3 p=c.add(side.scale(Math.cos(a)*w)).add(axis.scale(Math.sin(a)*Math.min(.58,len/count*.45)));
                    Vec3 q=c.add(side.scale(Math.cos(b)*w)).add(axis.scale(Math.sin(b)*Math.min(.58,len/count*.45)));
                    quad(out,p,q,tip,tip,color(rgb,fade*.9),0,0,1,1);
                }
            }
        }else if(kind==1){
            for(int sign:new int[]{-1,1}){
                Vec3 a=start.add(side.scale(sign*width*.9)),b=end.add(side.scale(sign*width*.9));
                quad(out,a,a.add(up.scale(.26*pulse)),b.add(up.scale(.26*pulse)),b,color(rgb,fade*.92),0,0,1,(float)len);
            }
            int count=Math.max(1,(int)Math.ceil(len));
            for(int i=0;i<count;i++){
                Vec3 a=start.lerp(end,i/(double)count),b=start.lerp(end,Math.min(1,(i+.18)/count));
                quad(out,a.subtract(side.scale(width*.75)),a.add(side.scale(width*.75)),b.add(side.scale(width*.75)),b.subtract(side.scale(width*.75)),color(0xe7fff0,fade*.8),0,0,1,1);
            }
        }else{
            for(int i=0;i<6;i++){
                double a=i*Math.TAU/6,b=(i+1)*Math.TAU/6;
                Vec3 p=side.scale(Math.cos(a)*width*.60).add(up.scale(Math.sin(a)*width*.60*pulse));
                Vec3 q=side.scale(Math.cos(b)*width*.60).add(up.scale(Math.sin(b)*width*.60*pulse));
                quad(out,start.add(p),start.add(q),end.add(q),end.add(p),color(rgb,fade*.86),i/6f,0,(i+1)/6f,(float)len*.42f);
            }
        }
    }
}
