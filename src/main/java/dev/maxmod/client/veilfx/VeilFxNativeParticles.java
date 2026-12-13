package dev.maxmod.client.veilfx;

import dev.maxmod.Spell;
import dev.maxmod.VeilFxNetwork;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.phys.Vec3;
import static dev.maxmod.client.veilfx.VeilFxGraph.*;
import static dev.maxmod.client.veilfx.VeilFxTransforms.*;

/** First native particle adapter: ordinary Fireball charge. Native particle simulation
 * remains in Minecraft; authoring only changes the bounded, server-attributed emission. */
public final class VeilFxNativeParticles {
    private VeilFxNativeParticles(){}
    private static final int MAX_BURST=64;
    private static final Random RANDOM=new Random();
    record Burst(String id,boolean dust,int count,double x,double y,double z,float size,int rgb,Spatial spatial){}
    static List<Burst> bursts(VeilFxPhaseProjects.Project project,double progress){
        if(project==null||!project.originalVisible())return List.of();
        var out=new ArrayList<Burst>();int remaining=MAX_BURST;
        for(var n:project.graph().nodes()){
            if(remaining==0)break;
            if(!n.renderer().nativeParticle()||!n.enabled()||!n.window().active(progress))continue;
            double t=n.window().local(progress);boolean dust=n.renderer()==Renderer.NATIVE_PASS_PARTICLE_DUST;
            var look=n.nativeLook();
            int count=Math.min(remaining,(int)Math.round((dust?3:4)*look.strength(1)*n.opacity().sample(t)));
            if(count<=0)continue;
            double spread=(dust?.10:.14)*look.reach(1);
            out.add(new Burst(n.id(),dust,count,spread*Math.min(8,n.width().sample(t)),spread*Math.min(8,n.height().sample(t)),
                spread*Math.min(8,n.depth().sample(t)),dust?(float)(1.2*look.thickness(1)):1,
                dust?look.tint(Spell.FIREBALL.color&0xffffff):0xff9e3b,n.spatialAt(t)));
            remaining-=count;
        }
        return List.copyOf(out);
    }
    static VeilFxGraph migrate(VeilFxGraph graph){
        var out=graph;
        for(var r:List.of(Renderer.NATIVE_PASS_PARTICLE_FLAME,Renderer.NATIVE_PASS_PARTICLE_DUST)){
            if(out.nodes().stream().noneMatch(n->n.renderer()==r))out=VeilFxNativeImpactLayers.add(out,r);
        }
        return out;
    }
    public static void receive(VeilFxNetwork.FireballParticles event){
        var game=Minecraft.getInstance();var level=game.level;if(level==null)return;
        var project=game.getSingleplayerServer()==null?VeilFxPhaseProjects.empty(VeilFxMoveProfiles.Phase.FIREBALL_CHARGE_POSE):
            VeilFxPhaseProjects.load(VeilFxMoveProfiles.Phase.FIREBALL_CHARGE_POSE);
        for(var b:bursts(project,event.progress())){
            var at=event.focus();var pose=Pose.at(new V(at.x,at.y,at.z)).local(b.spatial(),1,1,1);
            var particle=b.dust()?new DustParticleOptions(b.rgb(),b.size()):ParticleTypes.FLAME;
            for(int i=0;i<b.count();i++){
                var p=pose.point(new V(RANDOM.nextGaussian()*b.x(),RANDOM.nextGaussian()*b.y(),RANDOM.nextGaussian()*b.z()));
                level.addParticle(particle,p.x(),p.y(),p.z(),RANDOM.nextGaussian()*.015,RANDOM.nextGaussian()*.015,RANDOM.nextGaussian()*.015);
            }
        }
    }
    /** Scrub-friendly approximation, not a second vanilla particle simulation. Only
     * generated for the editor; original gameplay particles use receive(). */
    static VeilFxPhaseProjects.Project preview(VeilFxPhaseProjects.Project project,double age){
        var g=project.graph();var bursts=bursts(project,g.normalizedAge(age));
        if(bursts.isEmpty())return null;
        var nodes=new ArrayList<Node>();var one=Curve.constant(1);
        nodes.add(new Node("root",null,Renderer.TRANSFORM,Attachment.WORLD,Orientation.FIXED,null,one,one,one,one,one,1,0,0));
        for(var b:bursts){
            var asset=new Asset("maxmod:textures/veilfx/template_core.png",Shape.QUAD,1,1,32,32,b.rgb());
            var material=new Material("maxmod:veilfx/native_particle_preview",Blend.ALPHA,.5,0,0,true,false,0,0);
            double size=(b.dust()?.10:.16)*b.size();
            var emitter=new Emitter(b.count(),0,8,Math.min(8,Math.sqrt(b.x()*b.x()+b.y()*b.y()+b.z()*b.z())),.015,Motion.DRIFT);
            nodes.add(new Node(b.id(),null,Renderer.EMITTER,Attachment.WORLD,Orientation.BILLBOARD,material,
                    Curve.constant(size),Curve.constant(size),one,one,one,1,0,b.count()*8,b.spatial(),asset,emitter,Window.ALWAYS));
        }
        return new VeilFxPhaseProjects.Project(new VeilFxGraph(g.id(),g.schemaVersion(),g.durationTicks(),g.looping(),nodes),project.animation(),true);
    }
}
