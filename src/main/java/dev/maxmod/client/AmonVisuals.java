package dev.maxmod.client;

import dev.maxmod.AmonVisualNetwork;
import dev.maxmod.MaxMod;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.context.ContextKey;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

/** Amon-specific animated volumetric flame ribbons and inscribed magical formations. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class AmonVisuals {
    private record Active(AmonVisualNetwork.Visual v,ClientLevel level,long start,int duration){}
    private record Sample(AmonVisualNetwork.Visual v,Vec3 from,Vec3 to,double age,int duration,double phase){}
    private static final ContextKey<List<Sample>> FRAME=new ContextKey<>(MaxMod.id("amon_visuals"));
    private static final List<Active> ACTIVE=new ArrayList<>();
    private AmonVisuals(){}
    public static void receive(AmonVisualNetwork.Visual v){
        var level=Minecraft.getInstance().level;if(level==null)return;
        if(v.kind()<0||v.kind()>AmonVisualNetwork.FULL_FLAME||!Float.isFinite(v.width())||v.width()<0||v.width()>12)return;
        if(v.kind()==AmonVisualNetwork.WARD||v.kind()==AmonVisualNetwork.WALL){
            ACTIVE.removeIf(a->a.v.source()==v.source()&&a.v.kind()==v.kind());
            if(v.width()==0)return;
        }
        int duration=switch(v.kind()){
            case AmonVisualNetwork.FLAME,AmonVisualNetwork.SAIQA_FLAME,AmonVisualNetwork.ROYAL_FLAME,
                    AmonVisualNetwork.PARTIAL_FLAME,AmonVisualNetwork.FULL_FLAME->16;
            case AmonVisualNetwork.VORTEX->30;
            case AmonVisualNetwork.ABSORB->24;
            case AmonVisualNetwork.WARD,AmonVisualNetwork.WALL->12;
            case AmonVisualNetwork.EXTREME->25;
            case AmonVisualNetwork.PHOENIX->22;
            case AmonVisualNetwork.EQUIP->24;
            default->10;
        };
        if(ACTIVE.size()>=96)ACTIVE.remove(0);
        ACTIVE.add(new Active(v,level,level.getGameTime(),duration));
    }
    @SubscribeEvent public static void extract(ExtractLevelRenderStateEvent event){
        var level=Minecraft.getInstance().level;if(level==null){ACTIVE.clear();return;}
        long now=level.getGameTime();float partial=event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        ACTIVE.removeIf(a->a.level()!=level||now-a.start()>=a.duration());
        Vec3 camera=event.getCamera().position();
        var samples=new ArrayList<Sample>();
        for(var a:ACTIVE){
            var v=a.v();
            Vec3 start=v.start(),end=v.end();
            if(v.kind()==AmonVisualNetwork.WARD){
                var e=level.getEntity(v.source());if(e==null||!e.isAlive())continue;
                Vec3 delta=e.position().subtract(start);start=start.add(delta);end=end.add(delta);
            }
            if(start.distanceToSqr(camera)>160*160&&end.distanceToSqr(camera)>160*160)continue;
            samples.add(new Sample(v,start.subtract(camera),end.subtract(camera),now-a.start()+partial,a.duration(),(now%24000)+partial));
        }
        event.getRenderState().setRenderData(FRAME,List.copyOf(samples));
    }
    @SubscribeEvent public static void submit(SubmitCustomGeometryEvent event){
        var frame=event.getLevelRenderState().getRenderData(FRAME);if(frame==null||frame.isEmpty())return;
        for(var s:frame){
            SpellGeometry.submit(event.getSubmitNodeCollector(),event.getPoseStack(),PortalMaterials.FLAME,(pose,vertices)->{
                draw(new SpellSurfaces.Writer(pose,vertices,(float)s.age()*.035f),s,false);
            });
        }
        if(!dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())return;
        for(var s:frame)SpellGeometry.submitEmission(event.getSubmitNodeCollector(),event.getPoseStack(),PortalMaterials.flameEmission(),(pose,vertices)->{
            draw(new SpellSurfaces.Writer(pose,vertices,(float)s.age()*.035f),s,true);
        });
    }
    private static void draw(SpellSurfaces.Writer w,Sample s,boolean glow){
        var v=s.v();double t=Math.clamp(s.age()/s.duration(),0,1);
        double fade=(v.kind()==AmonVisualNetwork.WARD||v.kind()==AmonVisualNetwork.WALL)?.92:smooth(t/.12)*smooth((1-t)/.35);
        int hot=v.heat()>=90?0xfff5dc:v.heat()>=65?0xffd886:0xffb850;
        int ember=0xe45415;
        Vec3 a=s.from(),b=s.to();
        double radius=v.width();
        switch(v.kind()){
            case AmonVisualNetwork.FLAME -> {
                stream(w,a,b,radius,t,fade,hot,ember,5,glow,false);
                stream(w,a,b,radius*.50,t,fade,0xffe1a4,hot,3,glow,true);
            }
            case AmonVisualNetwork.SAIQA_FLAME -> thermalWave(w,a,b,radius,t,fade,hot,ember,1,glow);
            case AmonVisualNetwork.ROYAL_FLAME -> thermalWave(w,a,b,radius,t,fade,hot,ember,2,glow);
            case AmonVisualNetwork.PARTIAL_FLAME -> thermalWave(w,a,b,radius,t,fade,hot,ember,3,glow);
            case AmonVisualNetwork.FULL_FLAME -> thermalWave(w,a,b,radius,t,fade,0xfff5d8,hot,4,glow);
            case AmonVisualNetwork.VORTEX -> stream(w,a,b,radius,t,fade,hot,ember,6,glow,true);
            case AmonVisualNetwork.EXTREME -> {
                stream(w,a,b,radius,t,fade,hot,ember,7,glow,true);
                Vec3 axis=b.subtract(a).normalize(),side=axis.cross(new Vec3(0,1,0)).normalize();
                if(side.lengthSqr()<.01)side=new Vec3(1,0,0);
                Vec3 up=side.cross(axis).normalize();
                Vec3 center=a.lerp(b,smooth(t));
                ring(w,center,side,up,radius*(.45+.55*t),.07,fade,hot,glow);
            }
            case AmonVisualNetwork.PHOENIX -> {
                Vec3 axis=b.subtract(a).normalize(),side=axis.cross(new Vec3(0,1,0)).normalize();
                if(side.lengthSqr()<.01)side=new Vec3(1,0,0);
                Vec3 up=side.cross(axis).normalize(),center=a.lerp(b,t);
                double span=radius*fade;
                ribbon(w,center.subtract(axis.scale(span)),center.add(axis.scale(span)),span*.21,fade,0xfff4d0,ember,glow);
                for(int pair=0;pair<3;pair++)for(int sign:new int[]{-1,1}){
                    double flap=Math.sin(s.age()*.4-pair*.8);
                    Vec3 root=center.subtract(axis.scale(pair*span*.34));
                    Vec3 joint=root.add(side.scale(sign*span*(.58+.13*pair))).add(up.scale(span*(.22+flap*.16)));
                    Vec3 tip=joint.add(side.scale(sign*span*.55)).subtract(axis.scale(span*.38)).add(up.scale(span*(.15+flap*.23)));
                    ribbon(w,root,joint,span*.26,fade,hot,ember,glow);ribbon(w,joint,tip,span*.20,fade,0xfff4d0,ember,glow);
                    for(int feather=0;feather<5;feather++){
                        Vec3 base=joint.lerp(tip,feather/5.0);
                        ribbon(w,base,base.subtract(axis.scale(span*(.65-feather*.055))),span*.10,fade,hot,ember,glow);
                    }
                }
                for(int tail=0;tail<5;tail++)ribbon(w,center.subtract(axis.scale(span*.50)),center.subtract(axis.scale(span*1.8)).add(side.scale((tail-2)*span*.20)),span*.13,fade,hot,ember,glow);
            }
            case AmonVisualNetwork.ABSORB -> {
                Vec3 target=b;for(int j=0;j<6;j++){
                    double angle=j*Math.TAU/6+s.age()*.14;
                    Vec3 source=a.add(Math.cos(angle)*radius*(1-t*.8),.35+Math.sin(angle*2)*.25,Math.sin(angle)*radius*(1-t*.8));
                    stream(w,source,target,.18,t,fade,hot,ember,2,glow,false);
                }
                ring(w,a,new Vec3(1,0,0),new Vec3(0,0,1),radius*(1-t*.75),.035,fade,hot,glow);
            }
            case AmonVisualNetwork.WALL -> {
                Vec3 axis=b.subtract(a).multiply(1,0,1).normalize(),side=new Vec3(-axis.z,0,axis.x);
                if(side.lengthSqr()<.01)break;
                for(int j=0;j<12;j++){
                    double u=j/11.0*2-1,phase=s.phase()*.16+j;
                    Vec3 root=a.add(side.scale(u*radius));
                    Vec3 mid=root.add(0,.88,0).add(axis.scale(.11*Math.sin(phase)));
                    Vec3 top=root.add(0,1.75,0).add(axis.scale(.14*Math.cos(phase)));
                    ribbon(w,root,mid,.20,fade,hot,ember,glow);
                    ribbon(w,mid,top,.18,fade,hot,ember,glow);
                }
                Vec3 left=a.subtract(side.scale(radius)),right=a.add(side.scale(radius));
                ribbon(w,left.add(0,.18,0),right.add(0,.18,0),.10,fade,hot,ember,glow);
                ribbon(w,left.add(0,1.40,0),right.add(0,1.40,0),.08,fade,hot,ember,glow);
            }
            case AmonVisualNetwork.WARD,AmonVisualNetwork.WARD_IMPACT,AmonVisualNetwork.EQUIP -> {
                double r=radius*(v.kind()==AmonVisualNetwork.WARD_IMPACT?1+t*.4:1);
                Vec3 x=new Vec3(1,0,0),z=new Vec3(0,0,1);
                ring(w,a.add(0,.18,0),x,z,r,.065,fade,hot,glow);
                if(v.kind()!=AmonVisualNetwork.EQUIP){
                    ring(w,a.add(0,1.4,0),x,z,r*.95,.035,fade,hot,glow);
                    for(int j=0;j<12;j++){
                        double clock=v.kind()==AmonVisualNetwork.WARD?s.phase():s.age();
                        double angle=j*Math.TAU/12+clock*.06;
                        Vec3 base=a.add(Math.cos(angle)*r,.18,Math.sin(angle)*r);
                        Vec3 top=a.add(Math.cos(angle+.36)*r*.95,1.75+.25*Math.sin(j+clock*.3),Math.sin(angle+.36)*r*.95);
                        ribbon(w,base,top,.22,fade,hot,ember,glow);
                    }
                }else for(int j=0;j<10;j++){
                    double angle=j*Math.TAU/10+s.age()*.1;
                    Vec3 base=a.add(Math.cos(angle)*r,.2,Math.sin(angle)*r);
                    Vec3 tip=a.add(Math.cos(angle+.6)*r*.45,1.9,Math.sin(angle+.6)*r*.45);
                    ribbon(w,base,tip,.15,fade,hot,ember,glow);
                }
            }
        }
    }
    /**
     * Stage-authored wave meshes, bounded by the existing server trace and radius.
     * This is presentation only: no extra damage, range or contact is introduced.
     */
    private static void thermalWave(SpellSurfaces.Writer w,Vec3 from,Vec3 to,double radius,double t,double fade,int hot,int ember,int stage,boolean glow){
        Vec3 forward=to.subtract(from).normalize();
        if(forward.lengthSqr()<.001)return;
        Vec3 side=forward.cross(new Vec3(0,1,0)).normalize();
        if(side.lengthSqr()<.001)side=new Vec3(1,0,0);
        Vec3 up=side.cross(forward).normalize();
        double reach=smooth(t/.32);
        int layers=stage==1?4:stage==2?2:stage==3?5:6;
        for(int layer=0;layer<layers;layer++){
            double travel=Math.clamp(reach-layer*.055,0,1);
            if(travel<=.001)continue;
            double width=radius*(.35+.65*travel)*(1-layer*.065);
            double body=stage==2?.17:stage==1?.36:stage==3?.44:.50;
            for(int j=0;j<48;j++){
                double u=j/48d,v=(j+1)/48d;
                Vec3 p=wavePoint(from,to,side,up,width,travel,u,stage,t,layer);
                Vec3 q=wavePoint(from,to,side,up,width,travel,v,stage,t,layer);
                double a=width*body*Math.sin(Math.PI*u),b=width*body*Math.sin(Math.PI*v);
                double thickness=glow?.22:1;
                int color=color(glow?hot:layer==0?hot:ember,fade*(layer==0?.94:.55));
                Vec3 pTop=p.add(up.scale(a*thickness)),pBottom=p.subtract(up.scale(a*thickness));
                Vec3 qTop=q.add(up.scale(b*thickness)),qBottom=q.subtract(up.scale(b*thickness));
                quad(w,pTop,pBottom,qBottom,qTop,color,(float)u,(float)v);
                // Depth along the traveling direction, instead of a flat billboard.
                double depth=width*(glow?.05:.16);
                quad(w,pTop,qTop,qTop.subtract(forward.scale(depth)),pTop.subtract(forward.scale(depth)),color,(float)u,(float)v);
                quad(w,pBottom.subtract(forward.scale(depth)),qBottom.subtract(forward.scale(depth)),qBottom,pBottom,color,(float)u,(float)v);
            }
        }
        if(stage>=3)stream(w,from,to,radius*.56,t,fade,hot,ember,stage==4?5:3,glow,true);
    }
    private static Vec3 wavePoint(Vec3 from,Vec3 to,Vec3 side,Vec3 up,double width,double travel,double u,int stage,double t,int layer){
        double across=2*u-1,curve=1-across*across;
        double along=travel*(.68+.32*curve);
        double rise=stage==2?across*.34:stage==3?across*.18:0;
        double ripple=Math.sin(u*Math.TAU*3+t*9-layer)*.06*curve;
        return from.lerp(to,along).add(side.scale(across*width)).add(up.scale(width*(rise+ripple)));
    }
    private static void stream(SpellSurfaces.Writer w,Vec3 from,Vec3 to,double radius,double t,double fade,int hot,int ember,int bands,boolean glow,boolean twist){
        Vec3 axis=to.subtract(from).normalize();if(axis.lengthSqr()<.001)return;
        Vec3 side=axis.cross(new Vec3(0,1,0)).normalize();if(side.lengthSqr()<.001)side=new Vec3(1,0,0);
        Vec3 up=side.cross(axis).normalize();double extent=smooth(t/.27);
        int segments=twist?32:20;
        for(int j=0;j<bands;j++){
            double seed=j*Math.TAU/bands;
            for(int i=0;i<segments;i++){
                double u=i/(double)segments,v=(i+1.0)/segments;
                double a=u*extent,b=v*extent;
                double wa=radius*(.12+.88*a),wb=radius*(.12+.88*b);
                double angle=seed+(twist?8:2)*a-t*7, next=seed+(twist?8:2)*b-t*7;
                Vec3 p=from.lerp(to,a).add(side.scale(Math.cos(angle)*wa*.74)).add(up.scale(Math.sin(angle)*wa*.74));
                Vec3 q=from.lerp(to,b).add(side.scale(Math.cos(next)*wb*.74)).add(up.scale(Math.sin(next)*wb*.74));
                double width=(glow?.14:.39)*wb*(.55+.45*Math.sin(v*Math.PI));
                Vec3 normal=side.scale(Math.cos(next)).add(up.scale(Math.sin(next)));
                quad(w,p.add(normal.scale(width)),p.subtract(normal.scale(width)),q.subtract(normal.scale(width)),q.add(normal.scale(width)),color(glow?hot:j%3==0?hot:ember,fade*(glow?.8:.78)),(float)u,(float)v);
            }
        }
    }
    private static void ribbon(SpellSurfaces.Writer w,Vec3 a,Vec3 b,double width,double alpha,int hot,int ember,boolean glow){
        Vec3 axis=b.subtract(a).normalize();Vec3 x=axis.cross(new Vec3(0,0,1)).normalize();if(x.lengthSqr()<.001)x=new Vec3(1,0,0);
        Vec3 y=axis.cross(x).normalize();
        for(Vec3 n:List.of(x,y)){
            double r=width*(glow?.45:1);
            quad(w,a.add(n.scale(r)),a.subtract(n.scale(r)),b.subtract(n.scale(r*.08)),b.add(n.scale(r*.08)),color(glow?hot:ember,alpha),0,1);
        }
    }
    private static void ring(SpellSurfaces.Writer w,Vec3 c,Vec3 x,Vec3 y,double r,double width,double alpha,int hot,boolean glow){
        for(int i=0;i<64;i++){
            double a=i*Math.TAU/64,b=(i+1)*Math.TAU/64;
            Vec3 u=x.scale(Math.cos(a)).add(y.scale(Math.sin(a))),v=x.scale(Math.cos(b)).add(y.scale(Math.sin(b)));
            double d=width*(glow?.45:1);int col=color(hot,alpha);
            w.vertex(c.add(u.scale(r-d)),col,(float)i/64,.12f);w.vertex(c.add(u.scale(r+d)),col,(float)i/64,.42f);
            w.vertex(c.add(v.scale(r+d)),col,(i+1f)/64,.42f);w.vertex(c.add(v.scale(r-d)),col,(i+1f)/64,.12f);
        }
    }
    private static int color(int rgb,double alpha){return ((int)(Math.clamp(alpha,0,1)*255)<<24)|rgb;}
    private static void quad(SpellSurfaces.Writer w,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int col,float u,float v){
        w.vertex(a,col,0,u);w.vertex(b,col,1,u);w.vertex(c,col,1,v);w.vertex(d,col,0,v);
    }
    private static double smooth(double t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
}
