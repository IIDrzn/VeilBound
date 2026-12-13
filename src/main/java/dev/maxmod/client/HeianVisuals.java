package dev.maxmod.client;

import dev.maxmod.MagicNetwork;
import net.minecraft.world.phys.Vec3;

/** Supreme-only volumetric meshes, independent of the base Shrine renderer. */
final class HeianVisuals {
    private static final Vec3 UP=new Vec3(0,1,0);
    private HeianVisuals(){}
    static boolean supports(MagicNetwork.Effect effect){return switch(effect){
        case HEIAN_FURNACE_SHOT,HEIAN_FURNACE_IMPACT -> true;
        default -> false;
    };}
    static boolean closedStage(double stage){return stage>=1&&stage<1.5;}
    // Active stages are binary-exact fractions, so positions do not lose mode at world height.
    static int authority(MagicNetwork.Visual v){
        if(v.effect()!=MagicNetwork.Effect.CLOSED_DOMAIN||v.scale()>=0)return 0;
        double stage=v.end().y-v.start().y;
        if(stage==2)return 5;
        if(stage==1.125)return 1;
        if(stage==1.25)return 2;
        if(stage==1.375)return 3;
        if(stage==1.4375)return 4;
        return 0;
    }
    static void authorityMesh(SpellSurfaces.Writer out,MagicNetwork.Visual v,Vec3 at,float age,float fade){
        int mode=authority(v);if(mode==0)return;
        double r=Math.abs(v.scale());
        // Geometry is boundary-scaled; counts do not grow with the domain radius.
        // Keep the fighting area clear of dense opaque surfaces.
        if(mode==1){ // Expansion: outward, broken flaring crown.
            for(int i=0;i<16;i++){
                double a=i*Math.TAU/16;
                Vec3 d=new Vec3(Math.cos(a),0,Math.sin(a)),t=new Vec3(-d.z,0,d.x);
                double phase=(age*.025+i*.13)%1;
                Vec3 root=at.add(d.scale(r*(.72+.22*phase))).add(0,-.72,0);
                Vec3 tip=at.add(d.scale(r*.97)).add(t.scale(r*.055)).add(0,r*(.12+.08*phase),0);
                flameRibbon(out,root,tip,d,t,Math.max(.14,r*.015),.18,age+i,fade*.62f);
            }
        }else if(mode==2){ // Concentration: inward teeth on two counter-rotating tiers.
            for(int tier=0;tier<2;tier++)for(int i=0;i<12;i++){
                double a=i*Math.TAU/12+age*(tier==0?.047:-.047);
                Vec3 d=new Vec3(Math.cos(a),0,Math.sin(a)),t=new Vec3(-d.z,0,d.x);
                Vec3 root=at.add(d.scale(r*.95)).add(0,tier==0?-.70:r*.13,0);
                Vec3 tip=at.add(d.scale(r*.70)).add(t.scale(r*.055)).add(0,tier==0?r*.07:r*.20,0);
                flameRibbon(out,root,tip,d,t,r*.019,.16,age+i,fade*.69f);
            }
        }else if(mode==3){ // Sealed: upright ribs tracing the existing spherical enclosure.
            for(int i=0;i<12;i++){
                double a=i*Math.TAU/12;
                Vec3 d=new Vec3(Math.cos(a),0,Math.sin(a)),t=new Vec3(-d.z,0,d.x);
                for(int j=0;j<8;j++){
                    double q=j*Math.PI/16,Q=(j+1)*Math.PI/16;
                    Vec3 x=at.add(d.scale(r*.985*Math.cos(q))).add(0,r*.985*Math.sin(q),0);
                    Vec3 y=at.add(d.scale(r*.985*Math.cos(Q))).add(0,r*.985*Math.sin(Q),0);
                    Vec3 w=t.scale(Math.max(.08,r*.008));
                    face(out,x.subtract(w),y.subtract(w),y.add(w),x.add(w),
                            tint(0xff304b,fade*(.42f+.22f*(float)Math.sin(age*.17-j*.8+i))),0,1,j/8f,(j+1)/8f);
                }
            }
        }else if(mode==4){ // Furnace: perimeter flame vents, with the actual shrine still visible.
            for(int i=0;i<12;i++){
                double a=i*Math.TAU/12,phase=.5+.5*Math.sin(age*.15+i*.9);
                Vec3 d=new Vec3(Math.cos(a),0,Math.sin(a)),t=new Vec3(-d.z,0,d.x);
                Vec3 root=at.add(d.scale(r*.86)).add(0,-.75,0);
                Vec3 tip=root.add(d.scale(r*.065)).add(0,r*(.14+.10*phase),0);
                flameRibbon(out,root,tip,d,t,r*.025,r*.012,age+i*3,fade*.75f);
            }
        }else{ // Open: interrupted outward cuts only; no floor, ribs or enclosing shell.
            for(int i=0;i<18;i++){
                double a=i*Math.TAU/18+age*.008;
                Vec3 d=new Vec3(Math.cos(a),0,Math.sin(a)),t=new Vec3(-d.z,0,d.x);
                Vec3 root=at.add(d.scale(r*.94)).add(t.scale(-r*.045)).add(0,-.5,0);
                Vec3 tip=at.add(d.scale(r*.985)).add(t.scale(r*.05)).add(0,.5+.45*Math.sin(age*.16+i),0);
                flameRibbon(out,root,tip,d,t,Math.max(.10,r*.007),.10,age+i,fade*.58f);
            }
        }
    }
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
    static void furnace(SpellSurfaces.Writer out,MagicNetwork.Visual v,Vec3 a,Vec3 b,float age,float fade){furnace(out,v,a,b,age,fade,7,false);}
    static void furnace(SpellSurfaces.Writer out,MagicNetwork.Visual v,Vec3 a,Vec3 b,float age,float fade,int mask,boolean pick){
        Vec3 axis=b.subtract(a).normalize();if(axis.lengthSqr()<.001)return;
        boolean supreme=v.effect()==MagicNetwork.Effect.HEIAN_FURNACE_CHARGE||v.effect()==MagicNetwork.Effect.HEIAN_FURNACE_SHOT||v.effect()==MagicNetwork.Effect.HEIAN_FURNACE_IMPACT;
        boolean charge=v.effect()==MagicNetwork.Effect.HEIAN_FURNACE_CHARGE||v.effect()==MagicNetwork.Effect.FUGA_CHARGE;
        boolean impact=v.effect()==MagicNetwork.Effect.HEIAN_FURNACE_IMPACT||v.effect()==MagicNetwork.Effect.FUGA_IMPACT;
        boolean black=v.scale()<0;int hot=black?0xb873ff:0xffa647,core=black?0xf2d6ff:0xffffda8f,dark=black?0x472169:0xe73c17;
        double scale=supreme?1.65:1;
        if(impact){
            double grow=Math.clamp((age+1)/14,0,1),radius=Math.abs(v.scale())*Math.clamp(age/24,0,1),height=(supreme?104:44)*grow;
            if(pick&&(mask&4)!=0)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT);
            for(int i=0;i<4&&(mask&4)!=0;i++){double q=Math.clamp((age-i*4)/32,0,1);if(q>0&&q<1)ring(out,a.add(0,.15+i*.3,0),q*Math.abs(v.scale()),(.65+i*.35)*scale,tint(core,fade*(float)(1-q)));}
            if(pick&&(mask&2)!=0)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL);
            for(int i=0;i<(supreme?14:21)&&(mask&2)!=0;i++){
                double angle=i*2.399963+age*.013;
                Vec3 d=new Vec3(Math.cos(angle),0,Math.sin(angle));
                Vec3 root=a.add(d.scale(radius*(.06+.045*(i%8))));
                Vec3 tip=a.add(d.scale(radius*(.24+.085*(i%4)))).add(0,height*(.52+.08*(i%7)),0);
                if(supreme){
                    Vec3 tangent=new Vec3(-d.z,0,d.x);
                    flameRibbon(out,root,tip,d,tangent,(1.8+radius*.12)*scale,(.7+radius*.045)*scale,age+i,fade*.86f);
                }else volume(out,root,tip,(1.4+radius*.11)*scale,.12,age+i,tint(i%3==0?core:hot,fade*.82f),12,12);
            }
            if((mask&1)!=0){if(pick)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE);volume(out,a,a.add(0,height*.92,0),Math.max(.1,radius*.13),.12,age,tint(core,fade*.88f),20,16);}
            if(pick&&(mask&4)!=0)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT);
            if(supreme&&(mask&4)!=0){
                double crown=Math.clamp((age-7)/18,0,1);
                for(int i=0;i<6;i++){
                    double angle=i*Math.TAU/6+age*.012;Vec3 d=new Vec3(Math.cos(angle),0,Math.sin(angle));
                    Vec3 t=new Vec3(-d.z,0,d.x),root=a.add(d.scale(radius*.14)).add(0,height*.38,0);
                    Vec3 tip=a.add(d.scale(radius*.68*crown)).add(0,height*(.72+.14*(i%2)),0);
                    flameRibbon(out,root,tip,d,t,Math.max(.1,radius*.07),Math.max(.05,radius*.027),age+i,fade*(float)crown*.78f);
                }
            }
            for(int i=0;i<3&&(mask&4)!=0;i++){double q=Math.clamp((age-5-i*7)/45,0,1);if(q>0&&q<1)ring(out,a.add(0,.35+i*.22,0),Math.abs(v.scale())*q,1.2+i*.48,tint(dark,fade*(float)(1-q)));}
            return;
        }
        Vec3 x=side(axis),y=axis.cross(x).normalize();
        double power=charge?Math.max(.12,Math.abs(v.scale())):1;
        if(charge){
            // Hand-scale flame formation: one compact mass, not a shaft obscuring the player.
            double size=(supreme?.48:.34)*(.28+.72*power);
            Vec3 root=a.add(0,-size*.66,0),tip=a.add(0,size*.9,0).add(axis.scale(.10));
            if(pick&&(mask&2)!=0)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL);
            for(int i=0;i<9&&(mask&2)!=0;i++){
                double q=i*Math.TAU/9+age*.13;
                Vec3 d=x.scale(Math.cos(q)).add(axis.scale(Math.sin(q)));
                Vec3 from=root.add(d.scale(size*.18));
                Vec3 to=tip.add(d.scale(size*(.28+.10*(i%3)))).add(0,size*.14*Math.sin(age*.2+i),0);
                volume(out,from,to,size*.17,.012,age+i,tint(i%3==0?core:hot,fade*.82f),8,8);
            }
            if((mask&1)!=0){if(pick)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE);volume(out,root,tip,size*.20,.022,age,tint(core,fade*.90f),12,10);}
        }else{
            Vec3 tail=a.subtract(axis.scale(.8*scale)),tip=b.add(axis.scale(1.45*scale)),neck=tip.subtract(axis.scale(.9*scale));
            if((mask&1)!=0){if(pick)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE);volume(out,tail,tip,.18*scale,.025,age,tint(core,fade),16,10);}
            if(supreme&&(mask&4)!=0){
                if(pick)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT);
                // Four tapered, curling exhaust vanes extend back from the moving arrow.
                for(int i=0;i<4;i++){
                    double q=i*Math.TAU/4+age*.09;
                    Vec3 radial=x.scale(Math.cos(q)).add(y.scale(Math.sin(q))),tangent=axis.cross(radial).normalize();
                    Vec3 root=neck.add(radial.scale(.22*scale));
                    Vec3 trail=tail.subtract(axis.scale(2.1*scale)).add(radial.scale((.62+.12*Math.sin(age*.3+i))*scale));
                    flameRibbon(out,root,trail,radial,tangent,.15*scale,.09*scale,age+i*5,fade*.73f);
                }
            }
            if(pick&&(mask&2)!=0)out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL);
            for(int i=0;i<4&&(mask&2)!=0;i++){double q=i*Math.TAU/4;Vec3 d=x.scale(Math.cos(q)).add(y.scale(Math.sin(q)));
                volume(out,neck.add(d.scale(.57*scale)),tip,.17*scale,.015,age+i,tint(hot,fade),10,8);
                volume(out,tail.add(d.scale(.35*scale)),neck,.13*scale,.025,age+i,tint(dark,fade*.83f),8,8);}
        }
    }
    // Shader-backed, world-space flame lobes. Retain the camera-compensated ink sprite
    // as the broad silhouette; these slender meshes give it genuine depth from every angle.
    static void mantle(SpellSurfaces.Writer out,Vec3 feet,Vec3 top,float age,float fade,float phase){
        double height=Math.max(1.1,feet.distanceTo(top)),unit=height/1.8;
        double reveal=phase>=2?1:Math.clamp((phase-.28)/.72,0,1);
        if(reveal<.01)return;
        for(int i=0;i<6;i++){
            double angle=i*Math.TAU/6+.12*Math.sin(age*.09+i),sway=.18*Math.sin(age*.22+i*1.7);
            Vec3 radial=new Vec3(Math.cos(angle),0,Math.sin(angle));
            Vec3 tangent=new Vec3(-radial.z,0,radial.x);
            Vec3 root=feet.add(radial.scale(.73*unit)).add(0,.16*unit,0);
            Vec3 tip=feet.add(radial.scale((1.12+.16*(i%2))*unit)).add(tangent.scale(sway*unit))
                    .add(0,height*(1.18+.12*Math.sin(age*.13+i)),0);
            flameRibbon(out,root,tip,radial,tangent,.20*unit,.12*unit,age+i*7,fade*(float)reveal*.70f);
        }
    }
    // Closed elliptical cross-section, warped spine and tapered tip. Explicit UVs
    // run along each lobe so the native parallax shader never samples a flat sheet.
    private static void flameRibbon(SpellSurfaces.Writer out,Vec3 root,Vec3 tip,Vec3 radial,Vec3 tangent,
                                     double width,double depth,float age,float fade){
        int sides=10,rows=12;
        for(int i=0;i<sides;i++)for(int j=0;j<rows;j++){
            float u=i/(float)sides,U=(i+1)/(float)sides,v=j/(float)rows,V=(j+1)/(float)rows;
            face(out,ribbonPoint(root,tip,radial,tangent,width,depth,age,u,v),
                ribbonPoint(root,tip,radial,tangent,width,depth,age,U,v),
                ribbonPoint(root,tip,radial,tangent,width,depth,age,U,V),
                ribbonPoint(root,tip,radial,tangent,width,depth,age,u,V),
                tint(0xff344a,fade),u,U,v,V);
        }
    }
    private static Vec3 ribbonPoint(Vec3 root,Vec3 tip,Vec3 radial,Vec3 tangent,double width,double depth,float age,float u,float v){
        double a=u*Math.TAU,shape=Math.pow(Math.max(.015,Math.sin(Math.PI*v)),.63);
        double curl=Math.sin(v*Math.PI)*Math.sin(v*7-age*.14)*width*.8;
        return root.lerp(tip,v).add(tangent.scale(curl+Math.cos(a)*width*shape))
                .add(radial.scale(Math.sin(a)*depth*shape));
    }
    static void incarnation(SpellSurfaces.Writer out,Vec3 at,float age,float fade){
        double gather=Math.clamp((age-12)/65,0,1);
        double burst=Math.clamp((age-88)/8,0,1)*(1-Math.clamp((age-119)/32,0,1));
        double crown=Math.clamp((age-110)/9,0,1)*(1-Math.clamp((age-143)/16,0,1));
        for(int i=0;i<8;i++){
            double a=i*Math.TAU/8-age*.018;
            Vec3 radial=new Vec3(Math.cos(a),0,Math.sin(a)),tangent=new Vec3(-radial.z,0,radial.x);
            if(gather>0&&age<96){
                double r=3.5-2.2*gather;
                Vec3 root=at.add(radial.scale(r)).add(0,.12,0);
                Vec3 tip=at.add(radial.scale(.65+.20*(i%2))).add(0,3.2+1.6*gather,0);
                flameRibbon(out,root,tip,radial,tangent,.35+.35*gather,.18,age+i*11,fade*(float)(gather*(1-burst)));
            }
            if(burst>.01){
                Vec3 root=at.add(radial.scale(1.5+burst*1.6));
                Vec3 tip=at.add(radial.scale((8+2*(i%3))*burst)).add(0,(38+7*(i%4))*burst,0);
                flameRibbon(out,root,tip,radial,tangent,1.0+burst*1.9,.52+burst*.7,age+i*13,fade*(float)burst);
            }
            if(crown>.01){
                Vec3 root=at.add(radial.scale(.65)).add(0,2.2,0);
                Vec3 tip=at.add(radial.scale(4.5+1.3*(i%2))).add(0,6.6+2*(i%3),0);
                flameRibbon(out,root,tip,radial,tangent,.6,.24,age+i*17,fade*(float)crown*.83f);
            }
        }
    }
    static void cataclysm(SpellSurfaces.Writer out,Vec3 center,Vec3 forward,Vec3 side,Vec3 up,double radius,float age,float fade,int mask){
        // Progressive intersecting arcs; keep the original contact center and size.
        for(int i=-2;i<=2;i++){
            double progress=Math.clamp((age+1-Math.abs(i)*1.5)/6,0,1);
            if(progress<=0)continue;
            double extent=radius*(.54+.46*progress),offset=i*extent*.35,half=extent*(1-.10*Math.abs(i));
            cutArc(out,center.add(up.scale(offset)),side,up,forward,half,progress,fade,mask);
            cutArc(out,center.add(side.scale(offset)).add(forward.scale(.04)),up,side,forward,half,progress,fade,mask);
        }
    }
    private static void cutArc(SpellSurfaces.Writer out,Vec3 center,Vec3 axis,Vec3 widthAxis,Vec3 depthAxis,double half,double progress,float fade,int mask){
        for(int i=0;i<12;i++){
            double t=i/12d,T=(i+1)/12d;if(t>=progress)break;T=Math.min(T,progress);
            Vec3 a=center.add(axis.scale((2*t-1)*half)).add(depthAxis.scale(.18*Math.sin(t*Math.PI)));
            Vec3 b=center.add(axis.scale((2*T-1)*half)).add(depthAxis.scale(.18*Math.sin(T*Math.PI)));
            double w=.13*Math.pow(Math.max(.03,Math.sin(t*Math.PI)),.65),W=.13*Math.pow(Math.max(.03,Math.sin(T*Math.PI)),.65);
            Vec3 x=widthAxis.scale(w),y=widthAxis.scale(W);
            if((mask&1)!=0){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE);face(out,a.subtract(x),b.subtract(y),b.add(y),a.add(x),tint(0x190e18,fade),0,1,0,1);}
            Vec3 coreA=a.add(depthAxis.scale(.022)),coreB=b.add(depthAxis.scale(.022));
            if((mask&2)!=0){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL);face(out,coreA.subtract(x.scale(.37)),coreB.subtract(y.scale(.37)),coreB.add(y.scale(.37)),coreA.add(x.scale(.37)),tint(0xfff1f2,fade),0,1,0,1);}
            if((mask&4)!=0){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT);face(out,a.add(x),b.add(y),b.add(depthAxis.scale(.06)),a.add(depthAxis.scale(.06)),tint(0xff657f,fade*.77f),0,1,0,1);}
        }
    }
    static void flatCut(SpellSurfaces.Writer out,Vec3 center,Vec3 axis,Vec3 widthAxis,double length,double width,float fade){
        Vec3 a=center.subtract(axis.scale(length)),b=center.add(axis.scale(length)),w=widthAxis.normalize().scale(width);
        face(out,a,center.subtract(w),b,center.add(w),tint(0x190e18,fade),0,1,0,1);
        w=w.scale(.42);
        face(out,a,center.subtract(w),b,center.add(w),tint(0xfff1f2,fade),0,1,0,1);
    }
    static void spatialCut(SpellSurfaces.Writer out,Vec3 start,Vec3 end,Vec3 blade,double span,float age,float fade,int mask){
        double progress=Math.clamp((age+1)/5,0,1);
        Vec3 normal=end.subtract(start).normalize().cross(blade).normalize();
        double thickness=.07+.14*Math.max(0,1-age/14f);
        for(int i=0;i<30;i++){
            double a=i/30d,b=(i+1)/30d;if(a>=progress)break;b=Math.min(b,progress);
            Vec3 p=start.lerp(end,a),q=start.lerp(end,b);
            double w=span*Math.pow(Math.sin(Math.PI*a),.72),W=span*Math.pow(Math.sin(Math.PI*b),.72);
            for(int sign:new int[]{-1,1}){
                Vec3 u=p.add(blade.scale(sign*w)),v=q.add(blade.scale(sign*W));
                if((mask&1)!=0){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE);face(out,p,q,v,u,tint(0x190f1c,fade*.86f),(float)a,(float)b,0,1);}
                Vec3 inner=p.add(blade.scale(sign*w*.94)),in=q.add(blade.scale(sign*W*.94));
                if((mask&2)!=0){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL);face(out,inner,in,v,u,tint(0xfff5f3,fade),(float)a,(float)b,0,1);}
                // A thin bevel makes the cut readable from its grazing side without a second hit plane.
                Vec3 lip=normal.scale(thickness*Math.sin(Math.PI*a)),nextLip=normal.scale(thickness*Math.sin(Math.PI*b));
                if((mask&4)!=0){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT);face(out,u.add(lip),v.add(nextLip),v.subtract(nextLip),u.subtract(lip),tint(0xffb9c8,fade*.9f),(float)a,(float)b,0,1);}
            }
        }
    }
    // Surface-locked concentric polygon web with irregular radial spokes.
    static void web(SpellSurfaces.Writer out,Vec3 center,Vec3 normal,double radius,double grow,float fade,int mask){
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
            // Grow spokes first; each concentric ring follows the advancing front.
            webLine(out,origin,points[3][i],normal,.09,fade,mask);
            for(int k=0;k<4;k++){
                float reveal=(float)Math.clamp((grow-(k+1)*.13)/.35,0,1);
                if(reveal>.01)webLine(out,points[k][i],points[k][(i+1)%count],normal,.064,fade*reveal,mask);
            }
        }
    }
    private static void webLine(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 normal,double width,float fade,int mask){
        Vec3 offset=b.subtract(a).cross(normal).normalize();
        if(offset.lengthSqr()<.001)return;
        Vec3 w=offset.scale(width);
        if((mask&1)!=0){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE);face(out,a.subtract(w),b.subtract(w),b.add(w),a.add(w),tint(0x220e19,fade),0,1,0,1);}
        Vec3 bevel=normal.scale(.018);
        if((mask&4)!=0){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT);face(out,a.add(w),b.add(w),b.add(bevel),a.add(bevel),tint(0x9b2944,fade*.8f),0,1,0,1);}
        a=a.add(normal.scale(.021));b=b.add(normal.scale(.021));w=offset.scale(width*.38);
        if((mask&2)!=0){out.pickPrimitive(dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL);face(out,a.subtract(w),b.subtract(w),b.add(w),a.add(w),tint(0xffe9e9,fade),0,1,0,1);}
    }
    static void material(SpellSurfaces.Writer out,SpellMaterials.Surface s,Vec3 camera){
        var v=s.effect();Vec3 a=v.start().subtract(camera),b=v.end().subtract(camera);
        float age=s.age(),fade=s.opacity();Vec3 axis=b.subtract(a).normalize();if(axis.lengthSqr()<.001)return;
        switch(v.effect()){
            case HEIAN_FURNACE_CHARGE, HEIAN_FURNACE_SHOT, HEIAN_FURNACE_IMPACT, FUGA_CHARGE, FUGA_ARROW, FUGA_IMPACT -> furnace(out,v,a,b,age,fade);
            default -> {}
        }
    }
}
