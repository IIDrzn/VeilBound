package dev.maxmod.client;
import dev.maxmod.MagicNetwork;
import net.minecraft.world.phys.Vec3;

/** Thin neutral air fronts; no energy auras, glow, particles or elemental material. */
final class HeavenlyAirVisual {
    private HeavenlyAirVisual(){}
    private static int color(float a){return ((int)(Math.clamp(a,0,1)*255)<<24)|0xd9dce0;}
    private static void quad(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color){out.vertex(a,color);out.vertex(b,color);out.vertex(c,color);out.vertex(d,color);}
    private static Vec3 point(Vec3 c,Vec3 x,Vec3 y,double a,double r){return c.add(x.scale(Math.cos(a)*r)).add(y.scale(Math.sin(a)*r));}
    /** Feathered, curved annular air shell rather than a flat, solid white outline.
     * Independent native layer masks remain intact; only neutral translucent geometry is emitted. */
    private static void ring(SpellSurfaces.Writer out,Vec3 c,Vec3 x,Vec3 y,double r,double width,float fade){
        if(!Double.isFinite(r)||!Double.isFinite(width)||r<=.001||width<=0||fade<=0)return;
        Vec3 normal=x.cross(y).normalize();
        if(normal.lengthSqr()<.1)return;
        int n=Math.clamp((int)Math.ceil(r*18),28,80);
        double w=Math.min(r*.8,width*(1+Math.min(1,r*.25)));
        double depth=Math.min(.15,Math.max(.012,w*.8));
        for(int i=0;i<n;i++){
            double a=i*Math.TAU/n,b=(i+1)*Math.TAU/n;
            float alphaA=fade*(float)(.46+.24*Math.sin(a*5)*Math.sin(a*5));
            float alphaB=fade*(float)(.46+.24*Math.sin(b*5)*Math.sin(b*5));
            for(int sign:new int[]{-1,1}){
                Vec3 ca=c.add(normal.scale(depth*sign));
                Vec3 outerA=point(c,x,y,a,r),outerB=point(c,x,y,b,r);
                Vec3 ridgeA=point(ca,x,y,a,r-w*.42),ridgeB=point(ca,x,y,b,r-w*.42);
                Vec3 innerA=point(c,x,y,a,r-w),innerB=point(c,x,y,b,r-w);
                out.vertex(outerA,color(0));out.vertex(outerB,color(0));out.vertex(ridgeB,color(alphaB*.68f));out.vertex(ridgeA,color(alphaA*.68f));
                out.vertex(ridgeA,color(alphaA*.68f));out.vertex(ridgeB,color(alphaB*.68f));out.vertex(innerB,color(0));out.vertex(innerA,color(0));
            }
        }
    }
    static void draw(SpellSurfaces.Writer out,MagicNetwork.Visual v,Vec3 start,Vec3 end,float age,float fade,int mask){
        Vec3 up=new Vec3(0,1,0),horizontal=new Vec3(1,0,0),depth=new Vec3(0,0,1);
        // The authoritative form tag, never a guessed radius, enables the additional pressure shell.
        if(v.origin()==MagicNetwork.VisualOrigin.HR_ABSOLUTE&&(mask&4)!=0){
            Vec3 axis=end.subtract(start).normalize();
            if(axis.lengthSqr()<.01)axis=up;
            Vec3 side=up.cross(axis).normalize();if(side.lengthSqr()<.1)side=horizontal;
            Vec3 vertical=axis.cross(side).normalize();
            double t=Math.clamp((age+1)/11.0,0,1);
            boolean ground=switch(v.effect()){case HR_SHOCKWAVE,HR_BRACE,HR_COUNTER,HR_METEOR_IMPACT,HR_LIMIT->true;default->false;};
            Vec3 center=ground?start.add(0,.18,0):start.lerp(end,Math.min(1,t*.85));
            double radius=Math.max(.12,v.scale()*1.10*(1-Math.pow(1-t,2)));
            ring(out,center,ground?horizontal:side,ground?depth:vertical,radius,.13+Math.min(.18,radius*.045),fade*.85f);
            if(t>.18)ring(out,center.add(ground?up.scale(.25):axis.scale(-.25)),ground?horizontal:side,ground?depth:vertical,radius*.72,.08,fade*.53f);
        }
        if(v.effect()==MagicNetwork.Effect.HR_ABSOLUTE_RISE||v.effect()==MagicNetwork.Effect.HR_ABSOLUTE_STEP){
            boolean rise=v.effect()==MagicNetwork.Effect.HR_ABSOLUTE_RISE;
            double t=Math.clamp((age+1)/(rise?21.0:9.0),0,1);
            double r=Math.max(.12,v.scale()*(1-Math.pow(1-t,2)));
            if((mask&1)!=0){
                ring(out,start.add(0,.07,0),horizontal,depth,r,rise?.28:.10,fade*.9f);
                if(rise)ring(out,start.add(0,.38,0),horizontal,depth,r*.86,.18,fade*.7f);
                else if(t>.12)ring(out,start.add(0,.09,0),horizontal,depth,r*.70,.075,fade*.65f);
            }
            if((mask&2)!=0){
                ring(out,start.add(0,rise?.85*t:.20,0),horizontal,depth,r*.62,rise?.16:.06,fade*.6f);
                if(rise)for(int i=0;i<3;i++){
                    double k=Math.clamp(t-i*.12,0,1);
                    if(k>0)ring(out,start.add(0,.55+i*.57,0),horizontal,depth,v.scale()*.48*k,.12,fade*(.66f-i*.12f));
                }
            }
            return;
        }
        if(v.effect()==MagicNetwork.Effect.HR_FLASH||v.effect()==MagicNetwork.Effect.HR_WALL||v.effect()==MagicNetwork.Effect.HR_METEOR_DIVE){
            Vec3 axis=end.subtract(start).normalize();if(axis.lengthSqr()<.01)axis=depth;
            Vec3 side=up.cross(axis).normalize();if(side.lengthSqr()<.1)side=horizontal;
            Vec3 vertical=axis.cross(side).normalize();
            double t=Math.clamp((age+1)/10.0,0,1);
            boolean dive=v.effect()==MagicNetwork.Effect.HR_METEOR_DIVE,wall=v.effect()==MagicNetwork.Effect.HR_WALL;
            if((mask&1)!=0){
                Vec3 at=dive?start.lerp(end,t):wall?start:end;
                ring(out,at,side,vertical,(.18+t*.68)*v.scale(),.06,fade*.75f);
                if(dive)ring(out,start.lerp(end,Math.max(0,t-.22)),side,vertical,(.25+t*.45)*v.scale(),.035,fade*.42f);
            }
            if((mask&2)!=0)for(int i=0;i<8;i++){
                double angle=i*Math.TAU/8;Vec3 offset=side.scale(Math.cos(angle)*.43).add(vertical.scale(Math.sin(angle)*.43));
                Vec3 from=start.lerp(end,Math.max(0,t-.42)).add(offset.scale(v.scale()));
                Vec3 to=start.lerp(end,t).add(offset.scale(.55*v.scale()));
                quad(out,from,from.add(vertical.scale(.035)),to.add(vertical.scale(.012)),to,color(fade*.46f));
            }
            return;
        }
        if(v.effect()==MagicNetwork.Effect.HR_METEOR_IMPACT){
            double t=Math.clamp((age+1)/14.0,0,1),r=Math.max(.1,v.scale()*t);
            if((mask&1)!=0)ring(out,start.add(0,.12,0),horizontal,depth,r,.17,fade*.78f);
            if((mask&2)!=0){ring(out,start.add(0,.44,0),horizontal,depth,r*.67,.10,fade*.55f);ring(out,start.add(0,.74,0),horizontal,depth,r*.36,.045,fade*.30f);}
            return;
        }
        if(v.effect()==MagicNetwork.Effect.HR_RUPTURE){
            Vec3 axis=end.subtract(start).multiply(1,0,1).normalize(),side=up.cross(axis).normalize();
            if(axis.lengthSqr()<.01){axis=depth;side=horizontal;}
            double t=Math.clamp((age+1)/16.0,0,1);
            if((mask&1)!=0)for(int i=0;i<3;i++){
                double k=Math.clamp(t-i*.13,0,1);
                if(k>0)ring(out,start.lerp(end,k).add(0,.05,0),side,up,.25+v.scale()*k,.06,fade*(.7f-i*.14f));
            }
            if((mask&2)!=0)for(int i=0;i<5;i++){
                double k=Math.clamp(t-i*.10,0,1);if(k<=0)continue;
                ring(out,start.lerp(end,k).add(0,.04,0),horizontal,depth,.15+v.scale()*.7*k,.035,fade*.42f);
            }
            return;
        }
        if(v.effect()==MagicNetwork.Effect.HR_LIMIT){
            double t=Math.clamp((age+1)/12.0,0,1),r=.35+v.scale()*t;
            if((mask&1)!=0)ring(out,start.add(0,.16,0),horizontal,depth,r,.085,fade*.65f);
            if((mask&2)!=0)ring(out,start.add(0,.85*t,0),horizontal,depth,r*.64,.04,fade*.38f);
            return;
        }
        if(v.effect()==MagicNetwork.Effect.HR_RISING){
            double t=Math.clamp((age+1)/12.0,0,1);
            for(int i=0;i<3;i++)if((mask&(i%2==0?1:2))!=0){double k=Math.clamp(t-i*.12,0,1);ring(out,start.lerp(end,k),horizontal,depth,.22+v.scale()*.6*k,.06,fade*(.68f-i*.13f));}
            return;
        }
        if(v.effect()==MagicNetwork.Effect.HR_COUNTER){
            double r=(.28+age*.07)*v.scale();
            if((mask&1)!=0)ring(out,start.add(0,.12,0),horizontal,depth,r,.055,fade*.75f);
            if((mask&2)!=0)ring(out,start.add(0,.9,0),horizontal,depth,r*.7,.035,fade*.4f);
            return;
        }
        if(v.effect()==MagicNetwork.Effect.HR_CANNON){
            Vec3 axis=end.subtract(start).normalize(),side=up.cross(axis).normalize();if(side.lengthSqr()<.1)side=horizontal;
            Vec3 vertical=axis.cross(side).normalize();
            for(int i=0;i<5;i++)if((mask&(i%2==0?1:2))!=0){
                double t=Math.clamp((age+1-i*1.5)/13.0,0,1);
                if(t>0)ring(out,start.lerp(end,t),side,vertical,.18+v.scale()*t,.055,fade*(.72f-i*.11f));
            }
            return;
        }
        if(v.effect()==MagicNetwork.Effect.HR_SHOCKWAVE){double r=Math.max(.1,v.scale()*Math.clamp((age+1)/13.0,0,1));if((mask&1)!=0)ring(out,start.add(0,.16,0),horizontal,depth,r,.10,fade*.65f);if((mask&2)!=0)ring(out,start.add(0,.42,0),horizontal,depth,r*.78,.065,fade*.45f);return;}
        if(v.effect()==MagicNetwork.Effect.HR_BRACE){if((mask&1)!=0)ring(out,start.add(0,.13,0),horizontal,depth,(.4+age*.055)*v.scale(),.04*v.scale(),fade*.55f);return;}
        Vec3 axis=end.subtract(start).normalize();if(axis.lengthSqr()<.1)axis=depth;
        Vec3 side=up.cross(axis).normalize();if(side.lengthSqr()<.1)side=horizontal;Vec3 vertical=axis.cross(side).normalize();
        if(v.effect()==MagicNetwork.Effect.HR_PRESSURE){double t=Math.clamp((age+1)/7.0,0,1);Vec3 c=start.lerp(end,t);if((mask&1)!=0)ring(out,c,side,vertical,.25+v.scale()*t,.07,fade*.67f);if((mask&2)!=0)ring(out,c.subtract(axis.scale(.24)),side,vertical,.18+v.scale()*t*.74,.04,fade*.36f);}
        else for(int i=0;i<8;i++){
            if((mask&(i%2==0?1:2))==0)continue;
            double a=i*Math.TAU/8,t=Math.clamp((age+1)/10.0,0,1);
            Vec3 radial=side.scale(Math.cos(a)).add(vertical.scale(Math.sin(a)));
            Vec3 tangent=axis.cross(radial).normalize();
            Vec3 p=start.lerp(end,Math.max(0,t-.72)).add(radial.scale(.48*v.scale())).add(0,.65,0);
            Vec3 q=start.lerp(end,t).add(radial.scale(.35*v.scale())).add(0,.65,0);
            Vec3 mid=p.lerp(q,.58);
            for(Vec3 across:new Vec3[]{radial,tangent}){
                out.vertex(p,color(0));out.vertex(mid.add(across.scale(.045*v.scale())),color(fade*.48f));
                out.vertex(q,color(0));out.vertex(mid.subtract(across.scale(.045*v.scale())),color(fade*.48f));
            }
        }
    }
}
