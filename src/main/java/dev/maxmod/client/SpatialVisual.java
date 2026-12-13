package dev.maxmod.client;
import com.mojang.blaze3d.PrimitiveTopology;
import com.mojang.blaze3d.pipeline.*;
import com.mojang.blaze3d.platform.CompareOp;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import dev.maxmod.MagicNetwork;
import dev.maxmod.MaxMod;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterRenderPipelinesEvent;

/** Deep parallax apertures, faceted three-dimensional rims and selective HDR filaments. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
final class SpatialVisual {
    private static final RenderPipeline PIPELINE=RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withLocation(MaxMod.id("pipeline/spatial")).withVertexShader(MaxMod.id("core/portal_material")).withFragmentShader(MaxMod.id("core/spatial"))
        .withVertexBinding(0,DefaultVertexFormat.ENTITY).withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false)).withCull(false)
        .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).build();
    static final RenderType MATERIAL=RenderType.create("maxmod_spatial",RenderSetup.builder(PIPELINE).sortOnUpload().createRenderSetup());
    private static final class Emission {
        static final RenderPipeline PIPELINE=RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(MaxMod.id("pipeline/spatial_emission")).withVertexShader(MaxMod.id("core/portal_material")).withFragmentShader(MaxMod.id("core/spatial"))
            .withShaderDefine("SPATIAL_EMISSION").withShaderDefine("VEILFX_LEGACY_EMISSION")
            .withVertexBinding(0,DefaultVertexFormat.ENTITY).withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false)).withCull(false)
            .withColorTargetState(new ColorTargetState(java.util.Optional.of(BlendFunction.ADDITIVE),com.mojang.blaze3d.GpuFormat.RGBA16_FLOAT,ColorTargetState.WRITE_ALL)).build();
        static final RenderType MATERIAL=RenderType.create("maxmod_spatial_emission",RenderSetup.builder(PIPELINE).setOutputTarget(dev.maxmod.client.veilfx.VeilFxBloom.emissionTarget()).sortOnUpload().createRenderSetup());
    }
    static RenderType emission(){return Emission.MATERIAL;}
    @SubscribeEvent public static void register(RegisterRenderPipelinesEvent e){e.registerPipeline(PIPELINE);if(dev.maxmod.client.veilfx.VeilFxBloom.legacyRequested())e.registerPipeline(Emission.PIPELINE);}
    private static int rgba(int rgb,double a){return ((int)(Math.clamp(a,0,1)*255)<<24)|rgb;}
    private static void quad(SpellSurfaces.Writer w,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color){w.vertex(a,color,0,0);w.vertex(b,color,1,0);w.vertex(c,color,1,1);w.vertex(d,color,0,1);}
    private static void strip(SpellSurfaces.Writer w,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color,float u0,float u1){w.vertex(a,color,u0,0);w.vertex(b,color,u0,1);w.vertex(c,color,u1,1);w.vertex(d,color,u1,0);}
    private static Vec3 at(Vec3 c,Vec3 x,Vec3 y,double a,double rx,double ry){return c.add(x.scale(Math.cos(a)*rx)).add(y.scale(Math.sin(a)*ry));}
    private static void pick(SpellSurfaces.Writer w,int bit){
        w.pickPrimitive(switch(bit){
            case 1->dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE;
            case 2->dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL;
            default->dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT;
        });
    }
    private static void aperture(SpellSurfaces.Writer w,Vec3 c,Vec3 normal,double rx,double ry,float time,float fade,int mask,boolean componentPick){
        Vec3 y=new Vec3(0,1,0),x=y.cross(normal).normalize();if(x.lengthSqr()<.01)x=new Vec3(1,0,0);y=normal.cross(x).normalize();
        for(int i=0;i<48;i++){
            double a=i*Math.TAU/48,b=(i+1)*Math.TAU/48;
            double edge=1+.035*Math.sin(a*7+time*.16),next=1+.035*Math.sin(b*7+time*.16);
            Vec3 p=at(c,x,y,a,rx*edge,ry*edge),q=at(c,x,y,b,rx*next,ry*next);
            Vec3 u=at(c,x,y,a,rx*.91,ry*.95),v=at(c,x,y,b,rx*.91,ry*.95);
            // Explicit whole-disc UV; deep interior remains dark while the rim emits.
            if((mask&1)!=0){if(componentPick)pick(w,1);
            w.vertex(c,rgba(0x2a2056,fade*.84),.5f,.5f);
            w.vertex(u,rgba(0x2a2056,fade*.84),(float)(.5+.5*Math.cos(a)),(float)(.5+.5*Math.sin(a)));
            w.vertex(v,rgba(0x2a2056,fade*.84),(float)(.5+.5*Math.cos(b)),(float)(.5+.5*Math.sin(b)));
            w.vertex(c,rgba(0x2a2056,fade*.84),.5f,.5f);
            }
            if((mask&2)!=0){if(componentPick)pick(w,2);
            for(int sign:new int[]{-1,1}){
                Vec3 depth=normal.scale(sign*.075);
                strip(w,u,p.add(depth),q.add(depth),v,rgba(0xa29bf7,fade*.82),i/48f,(i+1)/48f);
            }
            }
            if((mask&4)!=0){if(componentPick)pick(w,4);
            Vec3 depth=normal.scale(.075);
            strip(w,p.add(depth),p.subtract(depth),q.subtract(depth),q.add(depth),rgba(0x6557b2,fade*.5),i/48f,(i+1)/48f);}
        }
    }
    static void draw(SpellSurfaces.Writer w,MagicNetwork.Visual v,Vec3 start,Vec3 end,float time,float fade,int mask){
        Vec3 axis=end.subtract(start).normalize();if(axis.lengthSqr()<.01)axis=new Vec3(0,0,1);
        if(v.effect()==MagicNetwork.Effect.SPATIAL_GATE){aperture(w,start.add(0,1.05,0),axis,.67,1.06,time,Math.max(.65f,fade),mask,true);return;}
        if(v.effect()==MagicNetwork.Effect.SPATIAL_ANCHOR){
            double r=.75+.22*Math.sin(time*.1);Vec3 c=start.add(0,.05,0);
            if((mask&1)!=0){pick(w,1);aperture(w,c,new Vec3(0,1,0),r,r,time,fade*.8f,7,false);}
            if((mask&2)!=0){pick(w,2);aperture(w,start.add(0,.82,0),new Vec3(0,0,1),.13,.42,time,fade*.65f,7,false);}return;
        }
        if(v.effect()==MagicNetwork.Effect.SPATIAL_FOLD){
            Vec3 n=axis.horizontalDistanceSqr()<.01?new Vec3(0,0,1):new Vec3(axis.x,0,axis.z).normalize();
            double r=.42+.3*Math.clamp(time/6,0,1);
            boolean split=dev.maxmod.client.veilfx.VeilFxNativeImpactLayers.splitSpatial(dev.maxmod.client.veilfx.VeilFxPhaseProjects.visualPhase(v));
            if((mask&1)!=0){if(split)pick(w,1);aperture(w,start.add(0,.9,0),n,r,.9,time,fade*.8f,7,false);}
            if((mask&2)!=0&&start.distanceToSqr(end)>.25){if(split)pick(w,2);aperture(w,end.add(0,.9,0),n,r,.9,time,fade*.8f,7,false);}return;
        }
        Vec3 side=new Vec3(0,1,0).cross(axis).normalize();if(side.lengthSqr()<.01)side=new Vec3(1,0,0);
        Vec3 up=axis.cross(side);int n=24;
        for(int i=0;i<n;i++){
            double a=i/(double)n,b=(i+1)/(double)n;Vec3 p=start.lerp(end,a).add(side.scale(Math.sin(i*2.3)*.17)),q=start.lerp(end,b).add(side.scale(Math.sin((i+1)*2.3)*.17));
            double width=.26*Math.sin(Math.PI*(i+.5)/n)*Math.max(.1,fade);
            if((mask&1)!=0){pick(w,1);strip(w,p.add(up.scale(width)),p,q,q.add(up.scale(width)),rgba(0xb8aeff,fade),(float)a,(float)b);}
            if((mask&2)!=0){pick(w,2);strip(w,p,p.subtract(up.scale(width)),q.subtract(up.scale(width)),q,rgba(0x6150b9,fade*.8f),(float)a,(float)b);}
            if((mask&4)!=0){pick(w,4);strip(w,p.add(side.scale(width*.5)),p,q,q.add(side.scale(width*.5)),rgba(0x8b83e9,fade*.8f),(float)a,(float)b);}
        }
    }
}
