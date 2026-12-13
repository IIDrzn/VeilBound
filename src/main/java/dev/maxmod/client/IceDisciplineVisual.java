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

/** Faceted three-dimensional crystals and ring geometry with an independent animated ice material. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
final class IceDisciplineVisual {
    private static final RenderPipeline PIPELINE=RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
        .withLocation(MaxMod.id("pipeline/ice_discipline"))
        .withVertexShader(MaxMod.id("core/portal_material")).withFragmentShader(MaxMod.id("core/ice_discipline"))
        .withShaderDefine("ICE_AUTHORED")
        .withVertexBinding(0,DefaultVertexFormat.ENTITY).withPrimitiveTopology(PrimitiveTopology.QUADS)
        .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false))
        .withCull(false).withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT)).build();
    static final RenderType MATERIAL=RenderType.create("maxmod_ice_discipline",RenderSetup.builder(PIPELINE).sortOnUpload().createRenderSetup());
    private static final class Emission {
        static final RenderPipeline PIPELINE=RenderPipeline.builder(RenderPipelines.MATRICES_FOG_SNIPPET)
            .withLocation(MaxMod.id("pipeline/ice_discipline_emission"))
            .withVertexShader(MaxMod.id("core/portal_material")).withFragmentShader(MaxMod.id("core/ice_discipline"))
            .withShaderDefine("ICE_AUTHORED").withShaderDefine("ICE_EMISSION").withShaderDefine("VEILFX_LEGACY_EMISSION").withShaderDefine("ICE_EMISSION_STRENGTH",dev.maxmod.client.veilfx.VeilFxBloom.legacyIntensity())
            .withVertexBinding(0,DefaultVertexFormat.ENTITY).withPrimitiveTopology(PrimitiveTopology.QUADS)
            .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN_OR_EQUAL,false)).withCull(false)
            .withColorTargetState(new ColorTargetState(java.util.Optional.of(BlendFunction.ADDITIVE),com.mojang.blaze3d.GpuFormat.RGBA16_FLOAT,ColorTargetState.WRITE_ALL)).build();
        static final RenderType MATERIAL=RenderType.create("maxmod_ice_discipline_emission",RenderSetup.builder(PIPELINE)
            .setOutputTarget(dev.maxmod.client.veilfx.VeilFxBloom.emissionTarget()).sortOnUpload().createRenderSetup());
    }
    static RenderType emission(){return Emission.MATERIAL;}
    @SubscribeEvent public static void register(RegisterRenderPipelinesEvent e){e.registerPipeline(PIPELINE);if(dev.maxmod.client.veilfx.VeilFxBloom.legacyRequested())e.registerPipeline(Emission.PIPELINE);}
    private static int color(int rgb,double a){return ((int)(Math.clamp(a,0,1)*255)<<24)|rgb;}
    private static Vec3 at(Vec3 c,double r,double a,double h){return c.add(Math.cos(a)*r,h,Math.sin(a)*r);}
    private static void quad(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int rgba){
        out.vertex(a,rgba,0,0);out.vertex(b,rgba,1,0);out.vertex(c,rgba,1,1);out.vertex(d,rgba,0,1);
    }
    private static void crystal(SpellSurfaces.Writer out,Vec3 base,Vec3 tip,double width,float fade,int salt){
        Vec3 axis=tip.subtract(base).normalize(),side=new Vec3(0,1,0).cross(axis).normalize();
        if(side.lengthSqr()<.1)side=new Vec3(1,0,0);
        Vec3 up=axis.cross(side).normalize();Vec3 shoulder=base.lerp(tip,.62);
        for(int j=0;j<6;j++){
            double a=(j+salt*.13)*Math.TAU/6,b=(j+1+salt*.13)*Math.TAU/6;
            Vec3 u=side.scale(Math.cos(a)).add(up.scale(Math.sin(a))),v=side.scale(Math.cos(b)).add(up.scale(Math.sin(b)));
            int rgba=color(j%2==0?0x70c2ed:0xc7f3ff,fade*.87);
            Vec3 p=shoulder.add(u.scale(width)),q=shoulder.add(v.scale(width));
            float u0=j/6f,u1=(j+1)/6f;
            out.vertex(base.add(u.scale(width*.55)),rgba,u0,0);out.vertex(base.add(v.scale(width*.55)),rgba,u1,0);
            out.vertex(q,rgba,u1,.62f);out.vertex(p,rgba,u0,.62f);
            out.vertex(p,rgba,u0,.62f);out.vertex(q,rgba,u1,.62f);out.vertex(tip,rgba,u1,1);out.vertex(tip,rgba,u0,1);
        }
    }
    private static void pick(SpellSurfaces.Writer out,int bit){
        out.pickPrimitive(switch(bit){
            case 1->dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_CORE;
            case 2->dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_PROCEDURAL_DETAIL;
            default->dev.maxmod.client.veilfx.VeilFxGraph.Renderer.NATIVE_PASS_ACCENT;
        });
    }
    static void draw(SpellSurfaces.Writer out,MagicNetwork.Visual v,Vec3 start,Vec3 end,float time,float fade,int mask){
        double r=Math.clamp(v.scale(),.1,8),grow=Math.clamp(time/5.0,.08,1);
        if(v.effect()==MagicNetwork.Effect.ICE_LANCE){
            Vec3 axis=end.subtract(start);if(axis.lengthSqr()<.001)return;
            Vec3 base=start.subtract(axis.normalize().scale(.55));
            if((mask&1)!=0){pick(out,1);crystal(out,base,end,.19,fade,0);}
            Vec3 right=new Vec3(0,1,0).cross(axis).normalize();if(right.lengthSqr()<.1)right=new Vec3(1,0,0);
            if((mask&2)!=0){pick(out,2);for(int sign:new int[]{-1,1})crystal(out,base.add(right.scale(sign*.09)),start.lerp(end,.7).add(right.scale(sign*.19)),.075,fade*.72f,sign);}
            return;
        }
        if(v.effect()==MagicNetwork.Effect.ICE_PIN){
            Vec3 base=start.add(0,-.65,0);
            for(int i=0;i<7;i++){
                int bit=i%3==0?1:2;if((mask&bit)==0)continue;pick(out,bit);
                double a=i*Math.TAU/7;
                crystal(out,at(base,.53,a,0),at(base,.78,a,(.65+.24*(i%3))*grow),.16*grow,fade,i);
            }
            return;
        }
        if(v.effect()==MagicNetwork.Effect.GLACIAL_SURGE){
            Vec3 axis=end.subtract(start),side=new Vec3(0,1,0).cross(axis).normalize();if(side.lengthSqr()<.1)side=new Vec3(1,0,0);
            int count=Math.clamp((int)Math.ceil(axis.length()),1,14);
            for(int i=0;i<count;i++){
                double t=(i+.5)/count,local=Math.clamp((time-i*.65)/4,.02,1);
                Vec3 base=start.lerp(end,t).add(0,-.65,0);
                for(int j=-1;j<=1;j++){
                    int bit=j==0?1:2;if((mask&bit)==0)continue;pick(out,bit);
                    Vec3 p=base.add(side.scale(j*r*.63));
                    crystal(out,p,p.add(axis.normalize().scale(.32)).add(0,(1.3+.5*Math.sin(i*2.1+j))*local,0),.25*local,fade,i*3+j);
                }
            }
            return;
        }
        if(v.effect()==MagicNetwork.Effect.FROST_WARD){
            for(int i=0;i<8;i++){
                double a=i*Math.TAU/8,b=(i+1)*Math.TAU/8;
                Vec3 lower=at(start,r,a,.12),next=at(start,r,b,.12),top=at(start,r*.66,a,1.85*grow),topNext=at(start,r*.66,b,1.85*grow);
                if((mask&1)!=0){pick(out,1);quad(out,lower,next,topNext,top,color(0x91ddf8,fade*.48));}
                if((mask&2)!=0){pick(out,2);crystal(out,lower,top,.10,fade,i);}
            }
            return;
        }
        boolean ultimate=v.effect()==MagicNetwork.Effect.WHITEOUT;
        int count=ultimate?32:16;double outer=r*Math.clamp(time/9.0,.12,1);
        for(int i=0;i<count;i++){
            double a=i*Math.TAU/count,b=(i+1)*Math.TAU/count;
            if((mask&1)!=0){pick(out,1);quad(out,at(start,outer*.79,a,.07),at(start,outer*.79,b,.07),at(start,outer,b,.07),at(start,outer,a,.07),color(0x9be9ff,fade*.64));}
            Vec3 base=at(start,outer*(.68+.20*Math.sin(i*2.2)),a,.04);
            Vec3 tip=at(start,outer,a,(ultimate?2.4:1.15)*grow*(.7+.3*Math.cos(i*2.4)));
            if((mask&2)!=0){pick(out,2);crystal(out,base,tip,(ultimate?.32:.20)*grow,fade,i);}
            if(ultimate&&i%2==0&&(mask&4)!=0){
                pick(out,4);
                Vec3 inner=at(start,outer*.39,a,.05);
                crystal(out,inner,at(start,outer*.56,a,1.25*grow),.18*grow,fade,i+37);
            }
        }
    }
}
