package dev.maxmod.client;
import dev.maxmod.MagicNetwork;
import dev.maxmod.client.veilfx.VeilFxNativeImpactLayers;
import dev.maxmod.client.veilfx.VeilFxPhaseProjects;
import net.minecraft.world.phys.Vec3;
import java.util.function.IntConsumer;
import static dev.maxmod.client.veilfx.VeilFxGraph.*;
import static dev.maxmod.client.veilfx.VeilFxTransforms.*;

/** Scoped original geometry replay. Native layers never synthesize a substitute mesh or change spell state. */
final class VeilFxNativeDraw {
    private VeilFxNativeDraw(){}
    static boolean pass(MagicNetwork.Visual visual){return VeilFxNativeImpactLayers.passes(VeilFxPhaseProjects.visualPhase(visual));}
    private static Vec3 forward(Vec3 a,Vec3 b){Vec3 dir=b.subtract(a).normalize();return dir.lengthSqr()<.1?new Vec3(0,0,1):dir;}
    private static Vec3 side(Vec3 f){Vec3 side=new Vec3(0,1,0).cross(f).normalize();return side.lengthSqr()<.1?new Vec3(1,0,0):side;}
    static void pass(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 a,Vec3 b,float age,Renderer group,Runnable original){
        if(!pass(visual)||!VeilFxNativeImpactLayers.supports(VeilFxPhaseProjects.visualPhase(visual),group)){original.run();return;}
        Vec3 f=forward(a,b),s=side(f);
        draw(out,visual,a,s,f.cross(s).normalize(),f,age,new Renderer[]{group},mask->{out.pickPrimitive(group);original.run();});
    }
    private record Raw(Node node,Pose pose,Vec3 at,Vec3 side,Vec3 up,Vec3 forward,double x,double y,double z,double alpha,int tint,int shaderTint,double emission,boolean emissionOnly){}
    private static final ThreadLocal<Raw> RAW=new ThreadLocal<>();
    private static final ThreadLocal<Boolean> RAW_DEFAULT_PICK=new ThreadLocal<>();
    static boolean extraBloom(MagicNetwork.Visual visual,float time,Renderer group){
        var phase=VeilFxPhaseProjects.visualPhase(visual);
        if(!VeilFxNativeImpactLayers.extraBloom(phase,group))return false;
        var project=VeilFxPhaseProjects.forVisual(visual);
        if(project==null||!project.originalVisible())return false;
        double age=project.graph().normalizedAge(dev.maxmod.client.veilfx.VeilFxMoveProfiles.authoredAge(visual,phase,time));
        return project.graph().nodes().stream().anyMatch(n->n.renderer()==group&&VeilFxNativeImpactLayers.extraBloomStrength(n,age)>0);
    }
    static void raw(MagicNetwork.Visual visual,Vec3 a,Vec3 b,float time,Renderer group,Runnable original){
        raw(visual,a,b,time,group,false,original);
    }
    static void rawEmission(MagicNetwork.Visual visual,Vec3 a,Vec3 b,float time,Renderer group,Runnable original){
        raw(visual,a,b,time,group,true,original);
    }
    private static void raw(MagicNetwork.Visual visual,Vec3 a,Vec3 b,float time,Renderer group,boolean emissionOnly,Runnable original){
        var phase=VeilFxPhaseProjects.visualPhase(visual);
        if(!VeilFxNativeImpactLayers.passes(phase)||!VeilFxNativeImpactLayers.supports(phase,group)){if(!emissionOnly)original.run();return;}
        var project=VeilFxPhaseProjects.forVisual(visual);
        if(project==null){if(!emissionOnly)original.run();return;}
        if(!project.originalVisible())return;
        if(!emissionOnly&&VeilFxNativeImpactLayers.unmodified(project.graph(),phase)){
            var node=dev.maxmod.client.veilfx.VeilFxPickCapture.nativePrimitive(visual,group);
            if(node==null){original.run();return;}
            var prior=RAW_DEFAULT_PICK.get();RAW_DEFAULT_PICK.set(true);
            dev.maxmod.client.veilfx.VeilFxPickCapture.beginGraph(node);
            try{original.run();}finally{dev.maxmod.client.veilfx.VeilFxPickCapture.endGraph();if(prior==null)RAW_DEFAULT_PICK.remove();else RAW_DEFAULT_PICK.set(prior);}
            return;
        }
        if(emissionOnly&&!VeilFxNativeImpactLayers.extraBloom(phase,group))return;
        double age=project.graph().normalizedAge(dev.maxmod.client.veilfx.VeilFxMoveProfiles.authoredAge(visual,phase,time));
        Vec3 f=forward(a,b),s=side(f),u=f.cross(s).normalize();
        Pose base=new Pose(new V(a.x,a.y,a.z),new V(s.x,s.y,s.z),new V(u.x,u.y,u.z),new V(f.x,f.y,f.z));
        for(Node n:project.graph().nodes()){
            if(n.renderer()!=group||!n.enabled()||!n.window().active(age))continue;
            double local=n.window().local(age),x=n.width().sample(local),y=n.height().sample(local),z=n.depth().sample(local);
            double alpha=Math.clamp(n.opacity().sample(local)*n.nativeLook().strength(1),0,1);
            double emission=emissionOnly?VeilFxNativeImpactLayers.extraBloomStrength(n,age):1;
            if(x<=0||y<=0||z<=0||alpha<=0||emission<=0)continue;
            Raw prior=RAW.get();RAW.set(new Raw(n,base.local(n.spatialAt(local),1,1,1),a,s,u,f,x,y,z,alpha,group==Renderer.NATIVE_PASS_SHADER?0xffffff:n.nativeLook().tint(0xffffff),group==Renderer.NATIVE_PASS_SHADER?n.nativeLook().rgb():-1,emission,emissionOnly));
            if(!emissionOnly)dev.maxmod.client.veilfx.VeilFxPickCapture.beginGraph(n);
            try{original.run();}finally{if(!emissionOnly)dev.maxmod.client.veilfx.VeilFxPickCapture.endGraph();if(prior==null)RAW.remove();else RAW.set(prior);}
        }
    }
    static Vec3 rawPoint(Vec3 p){Raw r=RAW.get();if(r==null)return p;Vec3 d=p.subtract(r.at);V v=r.pose.point(new V(d.dot(r.side)*r.x,d.dot(r.up)*r.y,d.dot(r.forward)*r.z));return new Vec3(v.x(),v.y(),v.z());}
    static int rawColor(int color){Raw r=RAW.get();if(r==null)return color;int t=r.tint;return ((int)((color>>>24)*r.alpha)<<24)|(((color>>16&255)*(t>>16&255)/255)<<16)|(((color>>8&255)*(t>>8&255)/255)<<8)|((color&255)*(t&255)/255);}
    static int rawOverlay(int original){Raw r=RAW.get();if(r==null)return original;int value=r.emissionOnly?dev.maxmod.client.veilfx.VeilFxLegacyEmission.overlay(original,r.emission):original;return dev.maxmod.client.veilfx.VeilFxLegacyEmission.shaderTint(value,r.shaderTint);}
    static void rawPick(com.mojang.blaze3d.vertex.PoseStack.Pose pose,Vec3 at,int color){Raw r=RAW.get();if(r!=null?r.emissionOnly==false:Boolean.TRUE.equals(RAW_DEFAULT_PICK.get()))dev.maxmod.client.veilfx.VeilFxPickCapture.vertex(pose,new V(at.x,at.y,at.z),color);}
    static void passEmission(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 a,Vec3 b,float time,Renderer group,Runnable original){
        Vec3 f=forward(a,b),s=side(f);
        draw(out,visual,a,s,f.cross(s).normalize(),f,time,new Renderer[]{group},true,mask->original.run());
    }

    static void draw(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 at,Vec3 side,Vec3 up,Vec3 forward,float time,Renderer[] groups,IntConsumer original){
        draw(out,visual,at,side,up,forward,time,groups,false,original);
    }
    private static void draw(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 at,Vec3 side,Vec3 up,Vec3 forward,float time,Renderer[] groups,boolean emissionOnly,IntConsumer original){
        var phase=VeilFxPhaseProjects.visualPhase(visual);var project=VeilFxPhaseProjects.forVisual(visual);
        if(project!=null&&!project.originalVisible())return;
        if(project==null||!(VeilFxNativeImpactLayers.vasto(phase)||VeilFxNativeImpactLayers.passes(phase))||VeilFxNativeImpactLayers.unmodified(project.graph(),phase)){if(!emissionOnly)original.accept((1<<groups.length)-1);return;}
        double age=project.graph().normalizedAge(dev.maxmod.client.veilfx.VeilFxMoveProfiles.authoredAge(visual,phase,time));
        var base=new Pose(new V(at.x,at.y,at.z),new V(side.x,side.y,side.z),new V(up.x,up.y,up.z),new V(forward.x,forward.y,forward.z));
        for(Node n:project.graph().nodes()){
            if(!(n.renderer().nativeVasto()||n.renderer().nativePass())||!n.enabled()||!n.window().active(age))continue;
            int mask=0;for(int i=0;i<groups.length;i++)if(groups[i]==n.renderer())mask=1<<i;
            if(mask==0)continue;
            final int selection=mask;
            double local=n.window().local(age),sx=n.width().sample(local),sy=n.height().sample(local),sz=n.depth().sample(local);
            double opacity=Math.clamp(n.opacity().sample(local)*n.nativeLook().strength(1),0,1);
            double emission=emissionOnly?VeilFxNativeImpactLayers.extraBloomStrength(n,age):n.emissiveMultiplier().sample(local);
            if(sx<=0||sy<=0||sz<=0||opacity<=0||emissionOnly&&(emission<=0||!VeilFxNativeImpactLayers.extraBloom(phase,n.renderer())))continue;
            var transform=base.local(n.spatialAt(local),1,1,1);
            out.pickNative(emissionOnly?null:n);
            try{out.withLayer(p->{Vec3 delta=p.subtract(at);V v=transform.point(new V(delta.dot(side)*sx,delta.dot(up)*sy,delta.dot(forward)*sz));return new Vec3(v.x(),v.y(),v.z());},opacity,emission,()->{if(n.renderer()==Renderer.NATIVE_PASS_SHADER||VeilFxNativeImpactLayers.ice(phase))out.withShaderTint(n.nativeLook().rgb(),()->original.accept(selection));else out.withTint(n.nativeLook().tint(0xffffff),()->original.accept(selection));});}
            finally{out.pickNative(null);}
        }
    }
}
