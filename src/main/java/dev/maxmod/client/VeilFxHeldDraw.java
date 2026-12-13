package dev.maxmod.client;

import dev.maxmod.MagicNetwork;
import dev.maxmod.client.veilfx.VeilFxPhaseProjects;
import dev.maxmod.client.veilfx.VeilFxNativeImpactLayers;
import net.minecraft.world.phys.Vec3;
import java.util.function.IntConsumer;
import static dev.maxmod.client.veilfx.VeilFxGraph.*;
import static dev.maxmod.client.veilfx.VeilFxTransforms.*;

/** Runs inside the original posed-hand draw callback. Never changes the avatar or network state. */
final class VeilFxHeldDraw {
    private VeilFxHeldDraw(){}
    static int mask(Renderer renderer){return switch(renderer){
        case NATIVE_HELD_CORE->1;case NATIVE_HELD_DETAIL->2;case NATIVE_HELD_ACCENT->4;default->0;
    };}
    static void draw(SpellSurfaces.Writer out,int owner,MagicNetwork.Visual visual,IntConsumer original){
        var sample=VeilFxPhaseProjects.heldSample(owner,visual);
        if(sample==null){original.accept(7);return;}
        if(!sample.project().originalVisible())return;
        var graph=sample.project().graph();
        var style=sample.style();
        var draft=VeilFxPhaseProjects.previewForOwner(owner);
        if(draft==null&&VeilFxNativeImpactLayers.unmodified(graph,sample.phase())&&style.equals(dev.maxmod.client.veilfx.VeilFxMoveProfiles.Style.DEFAULT)){original.accept(7);return;}
        out.pickVisual(visual);
        for(var node:graph.nodes()){
            int part=mask(node.renderer());
            if(part==0||node.attachment()!=VeilFxNativeImpactLayers.heldAttachment(sample.phase())||!node.enabled()||!node.window().active(sample.normalized()))continue;
            double local=node.window().local(sample.normalized());
            double sx=node.width().sample(local),sy=node.height().sample(local),sz=node.depth().sample(local);
            double alpha=Math.clamp(style.opacity()*node.opacity().sample(local)*node.nativeLook().strength(1),0,1);
            if(sx<=0||sy<=0||sz<=0||alpha<=0)continue;
            var transform=Pose.at(V.ZERO).local(node.spatialAt(local),1,1,1);
            out.pickNative(node);
            try{
                out.withLayer(p->{
                    V at=transform.point(new V(p.x*sx,p.y*sy,p.z*sz));
                    return new Vec3(at.x()*style.width(),at.y()*style.height(),at.z()*style.width());
                },alpha,()->out.withTint(node.nativeLook().tint(0xffffff),()->original.accept(part)));
            }finally{out.pickNative(null);}
        }
    }
}
