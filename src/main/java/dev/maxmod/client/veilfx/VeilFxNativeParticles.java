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
import static dev.maxmod.client.veilfx.VeilFxMoveProfiles.Phase;

/** Native Fireball charge, flight and impact particles. Native particle simulation
 * remains in Minecraft; authoring only changes the bounded, server-attributed emission. */
public final class VeilFxNativeParticles {
    private VeilFxNativeParticles(){}
    private static final int MAX_BURST=64;
    private static final Random RANDOM=new Random();
    record Burst(String id,Renderer renderer,int count,double x,double y,double z,float size,int rgb,Spatial spatial){
        boolean dust(){return renderer==Renderer.NATIVE_PASS_PARTICLE_DUST||ring();}
        boolean ring(){return renderer==Renderer.NATIVE_PASS_PARTICLE_DUST_RING;}
    }
    static boolean expandedPhase(Phase p){return p==Phase.FIREBALL_FLIGHT||p==Phase.FIREBALL_IMPACT||p==Phase.BLACK_FIREBALL_IMPACT;}
    static Phase phase(VeilFxNetwork.FireballParticlePhase p){return switch(p){
        case CHARGE->Phase.FIREBALL_CHARGE_POSE;case FLIGHT->Phase.FIREBALL_FLIGHT;
        case IMPACT->Phase.FIREBALL_IMPACT;case BLACK_IMPACT->Phase.BLACK_FIREBALL_IMPACT;
    };}
    static List<Burst> bursts(VeilFxPhaseProjects.Project project,double progress){return bursts(project,Phase.FIREBALL_CHARGE_POSE,progress);}
    static List<Burst> bursts(VeilFxPhaseProjects.Project project,Phase phase,double progress){
        if(project==null||!project.originalVisible())return List.of();
        var out=new ArrayList<Burst>();int remaining=phase==Phase.FIREBALL_FLIGHT?MAX_BURST/4:MAX_BURST;
        for(var n:project.graph().nodes()){
            if(remaining==0)break;
            var renderer=n.renderer();
            if(!renderer.nativeParticle()||!VeilFxNativeImpactLayers.supports(phase,renderer)||!n.enabled()||!n.window().active(progress))continue;
            double t=n.window().local(progress);
            var look=n.nativeLook();
            int base=switch(renderer){
                case NATIVE_PASS_PARTICLE_FLAME->phase==Phase.FIREBALL_FLIGHT?1:4;
                case NATIVE_PASS_PARTICLE_DUST->3;
                case NATIVE_PASS_PARTICLE_DUST_RING->18;
                case NATIVE_PASS_PARTICLE_LAVA,NATIVE_PASS_PARTICLE_SOUL_FLAME->9;
                default->0;
            };
            int count=Math.min(remaining,(int)Math.round(base*look.strength(1)*n.opacity().sample(t)));
            if(count<=0)continue;
            double spread=switch(renderer){
                case NATIVE_PASS_PARTICLE_FLAME->phase==Phase.FIREBALL_FLIGHT?.08:.14;
                case NATIVE_PASS_PARTICLE_DUST->phase==Phase.FIREBALL_FLIGHT?.16:.10;
                case NATIVE_PASS_PARTICLE_DUST_RING->1;
                default->.24;
            }*look.reach(1);
            float size=switch(renderer){case NATIVE_PASS_PARTICLE_DUST->(float)((phase==Phase.FIREBALL_FLIGHT?1.45:1.2)*look.thickness(1));case NATIVE_PASS_PARTICLE_DUST_RING->(float)(1.1*look.thickness(1));default->1;};
            int color=switch(renderer){case NATIVE_PASS_PARTICLE_DUST,NATIVE_PASS_PARTICLE_DUST_RING->look.tint(Spell.FIREBALL.color&0xffffff);case NATIVE_PASS_PARTICLE_SOUL_FLAME->0x75dcff;default->0xff9e3b;};
            out.add(new Burst(n.id(),renderer,count,spread*Math.min(8,n.width().sample(t)),spread*Math.min(8,n.height().sample(t)),
                spread*Math.min(8,n.depth().sample(t)),size,color,n.spatialAt(t)));
            remaining-=count;
        }
        return List.copyOf(out);
    }
    static VeilFxGraph migrate(VeilFxGraph graph,Phase phase){
        var out=graph;
        for(var layer:VeilFxNativeImpactLayers.defaults(phase)){
            var r=layer.renderer();
            if(!r.nativeParticle()||out.nodes().stream().anyMatch(n->n.renderer()==r))continue;
            out=VeilFxNativeImpactLayers.add(out,r);
            // Keep existing relative order and insert the formerly implicit layer before the shader.
            int shader=-1;for(int i=0;i<out.nodes().size()-1;i++)if(out.nodes().get(i).renderer()==Renderer.NATIVE_PASS_SHADER){shader=i;break;}
            if(shader>=0)out=VeilFxGraphEdits.reorder(out,out.nodes().size()-1,shader);
        }
        return out;
    }
    public static void receive(VeilFxNetwork.FireballParticles event){
        var game=Minecraft.getInstance();var level=game.level;if(level==null)return;
        Phase phase=phase(event.phase());
        var project=game.getSingleplayerServer()==null?VeilFxPhaseProjects.empty(phase):VeilFxPhaseProjects.load(phase);
        var bursts=bursts(project,phase,event.progress());
        int steps=phase==Phase.FIREBALL_FLIGHT?4:1;
        for(int step=1;step<=steps;step++)for(var b:bursts){
            var at=event.focus().lerp(event.end(),step/(double)steps);
            var pose=Pose.at(new V(at.x,at.y,at.z)).local(b.spatial(),1,1,1);
            net.minecraft.core.particles.ParticleOptions particle=switch(b.renderer()){
                case NATIVE_PASS_PARTICLE_DUST,NATIVE_PASS_PARTICLE_DUST_RING->new DustParticleOptions(b.rgb(),b.size());
                case NATIVE_PASS_PARTICLE_SOUL_FLAME->ParticleTypes.SOUL_FIRE_FLAME;
                case NATIVE_PASS_PARTICLE_LAVA->ParticleTypes.LAVA;
                default->ParticleTypes.FLAME;
            };
            for(int i=0;i<b.count();i++){
                double angle=i*Math.TAU/b.count();
                V local=b.ring()?new V(Math.cos(angle)*event.radius()*b.x(),0,Math.sin(angle)*event.radius()*b.z()):
                        new V(RANDOM.nextGaussian()*b.x(),RANDOM.nextGaussian()*b.y(),RANDOM.nextGaussian()*b.z());
                var p=pose.point(local);
                level.addParticle(particle,p.x(),p.y(),p.z(),RANDOM.nextGaussian()*.015,RANDOM.nextGaussian()*.015,RANDOM.nextGaussian()*.015);
            }
        }
    }
    /** Scrub-friendly approximation, not a second vanilla particle simulation. Only
     * generated for the editor; original gameplay particles use receive(). */
    static VeilFxPhaseProjects.Project preview(VeilFxPhaseProjects.Project project,double age){return preview(project,Phase.FIREBALL_CHARGE_POSE,age);}
    static VeilFxPhaseProjects.Project preview(VeilFxPhaseProjects.Project project,Phase phase,double age){
        var g=project.graph();double progress=phase==Phase.FIREBALL_IMPACT||phase==Phase.BLACK_FIREBALL_IMPACT?0:g.normalizedAge(age);
        var bursts=bursts(project,phase,progress);
        if(bursts.isEmpty())return null;
        var nodes=new ArrayList<Node>();var one=Curve.constant(1);
        nodes.add(new Node("root",null,Renderer.TRANSFORM,Attachment.WORLD,Orientation.FIXED,null,one,one,one,one,one,1,0,0));
        for(var b:bursts){
            var asset=new Asset("maxmod:textures/veilfx/template_core.png",Shape.QUAD,1,1,32,32,b.rgb());
            var material=new Material("maxmod:veilfx/native_particle_preview",Blend.ALPHA,.5,0,0,true,false,0,0);
            double size=(b.dust()?.10:.16)*b.size();
            var emitter=new Emitter(b.count(),0,8,Math.min(8,b.ring()?Math.max(b.x(),b.z())*.95:Math.sqrt(b.x()*b.x()+b.y()*b.y()+b.z()*b.z())),.015,b.ring()?Motion.ORBIT:Motion.DRIFT);
            nodes.add(new Node(b.id(),null,Renderer.EMITTER,Attachment.WORLD,Orientation.BILLBOARD,material,
                    Curve.constant(size),Curve.constant(size),one,one,one,1,0,b.count()*8,b.spatial(),asset,emitter,Window.ALWAYS));
        }
        return new VeilFxPhaseProjects.Project(new VeilFxGraph(g.id(),g.schemaVersion(),g.durationTicks(),g.looping(),nodes),project.animation(),true);
    }
}
