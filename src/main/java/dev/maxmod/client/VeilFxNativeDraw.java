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
    static void draw(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 at,Vec3 side,Vec3 up,Vec3 forward,float time,Renderer[] groups,IntConsumer original){
        var phase=VeilFxPhaseProjects.visualPhase(visual);var project=VeilFxPhaseProjects.forVisual(visual);
        if(project==null||!VeilFxNativeImpactLayers.vasto(phase)||VeilFxNativeImpactLayers.unmodified(project.graph(),phase)){original.accept((1<<groups.length)-1);return;}
        if(!project.originalVisible())return;
        double age=project.graph().normalizedAge(time);
        var base=new Pose(new V(at.x,at.y,at.z),new V(side.x,side.y,side.z),new V(up.x,up.y,up.z),new V(forward.x,forward.y,forward.z));
        for(Node n:project.graph().nodes()){
            if(!n.renderer().nativeVasto()||!n.enabled()||!n.window().active(age))continue;
            int mask=0;for(int i=0;i<groups.length;i++)if(groups[i]==n.renderer())mask=1<<i;
            if(mask==0)continue;
            final int selection=mask;
            double local=n.window().local(age),sx=n.width().sample(local),sy=n.height().sample(local),sz=n.depth().sample(local);
            double opacity=Math.clamp(n.opacity().sample(local)*n.nativeLook().strength(1),0,1);
            if(sx<=0||sy<=0||sz<=0||opacity<=0)continue;
            var transform=base.local(n.spatialAt(local),1,1,1);
            out.pickNative(n);
            try{out.withLayer(p->{Vec3 delta=p.subtract(at);V v=transform.point(new V(delta.dot(side)*sx,delta.dot(up)*sy,delta.dot(forward)*sz));return new Vec3(v.x(),v.y(),v.z());},opacity,n.emissiveMultiplier().sample(local),()->out.withTint(n.nativeLook().tint(0xffffff),()->original.accept(selection)));}
            finally{out.pickNative(null);}
        }
    }
}
