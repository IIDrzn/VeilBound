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
    static boolean waterPhase(Phase p){return VeilFxMoveProfiles.particleOnly(p)||oceanDrops(p)||waterExtension(p);}
    static boolean waterExtension(Phase p){return p!=null&&switch(p){case TIDAL_WAVE_ORDINARY,TIDAL_WAVE_LIQUID,TIDAL_WAVE_VAPOR,OCEAN_PATH_DRAW,OCEAN_PATH_EXPIRY,WATER_PILLAR_SPRAY,WATER_PILLAR_DROPS->true;default->false;};}
    static boolean tidal(Phase p){return p==Phase.TIDAL_WAVE_ORDINARY||p==Phase.TIDAL_WAVE_LIQUID||p==Phase.TIDAL_WAVE_VAPOR;}
    static double tidalSize(Phase p){return p==Phase.TIDAL_WAVE_LIQUID?2.8:p==Phase.TIDAL_WAVE_VAPOR?2:1;}
    static Vec3 previewAnchor(Phase phase,dev.maxmod.MagicNetwork.Visual visual){if(phase==Phase.OCEAN_PATH_DRAW)return visual.end();if(tidal(phase)){Vec3 d=visual.end().subtract(visual.start());return visual.start().add(new Vec3(d.x,0,d.z).normalize().scale(1.3)).add(0,2.48*tidalSize(phase),0);}return visual.start();}
    static boolean oceanDrops(Phase p){return p!=null&&switch(p){case OCEAN_ORDINARY_GATHER,OCEAN_ORDINARY_COMPRESS,OCEAN_ORDINARY_RELEASE,OCEAN_LIQUID_GATHER,OCEAN_LIQUID_COMPRESS,OCEAN_LIQUID_RELEASE,OCEAN_LIQUID_AFTERMATH->true;default->false;};}
    static Phase phase(VeilFxNetwork.ParticlePhase p){return switch(p){
        case CHARGE->Phase.FIREBALL_CHARGE_POSE;case FLIGHT->Phase.FIREBALL_FLIGHT;
        case IMPACT->Phase.FIREBALL_IMPACT;case BLACK_IMPACT->Phase.BLACK_FIREBALL_IMPACT;
        case STEAM_VEIL_ORDINARY->Phase.STEAM_VEIL_ORDINARY;
        case STEAM_VEIL_LIQUID->Phase.STEAM_VEIL_LIQUID;
        case STEAM_VEIL_VAPOR->Phase.STEAM_VEIL_VAPOR;
        case OCEAN_ORDINARY_GATHER->Phase.OCEAN_ORDINARY_GATHER;
        case OCEAN_ORDINARY_COMPRESS->Phase.OCEAN_ORDINARY_COMPRESS;
        case OCEAN_ORDINARY_RELEASE->Phase.OCEAN_ORDINARY_RELEASE;
        case OCEAN_LIQUID_GATHER->Phase.OCEAN_LIQUID_GATHER;
        case OCEAN_LIQUID_COMPRESS->Phase.OCEAN_LIQUID_COMPRESS;
        case OCEAN_LIQUID_RELEASE->Phase.OCEAN_LIQUID_RELEASE;
        case OCEAN_LIQUID_AFTERMATH->Phase.OCEAN_LIQUID_AFTERMATH;
        case TIDAL_WAVE_ORDINARY->Phase.TIDAL_WAVE_ORDINARY;
        case TIDAL_WAVE_LIQUID->Phase.TIDAL_WAVE_LIQUID;
        case TIDAL_WAVE_VAPOR->Phase.TIDAL_WAVE_VAPOR;
        case OCEAN_PATH_DRAW->Phase.OCEAN_PATH_DRAW;
        case OCEAN_PATH_EXPIRY->Phase.OCEAN_PATH_EXPIRY;
        case WATER_PILLAR_SPRAY->Phase.WATER_PILLAR_SPRAY;
        case WATER_PILLAR_DROPS->Phase.WATER_PILLAR_DROPS;
    };}
    static List<Burst> bursts(VeilFxPhaseProjects.Project project,double progress){return bursts(project,Phase.FIREBALL_CHARGE_POSE,progress);}
    static List<Burst> bursts(VeilFxPhaseProjects.Project project,Phase phase,double progress){return bursts(project,phase,progress,Math.abs(phase.sampleScale));}
    static List<Burst> bursts(VeilFxPhaseProjects.Project project,Phase phase,double progress,double radius){
        if(project==null||!project.originalVisible())return List.of();
        var out=new ArrayList<Burst>();int remaining=phase==Phase.STEAM_VEIL_ORDINARY||phase==Phase.STEAM_VEIL_LIQUID||phase==Phase.STEAM_VEIL_VAPOR?192:oceanDrops(phase)?MAX_BURST/8:tidal(phase)?MAX_BURST/5:phase==Phase.FIREBALL_FLIGHT?MAX_BURST/4:MAX_BURST;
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
                case NATIVE_PASS_PARTICLE_CLOUD->Math.clamp((int)Math.round(radius*18),1,90);
                case NATIVE_PASS_PARTICLE_FALLING_WATER->phase==Phase.WATER_PILLAR_DROPS?7:2;
                case NATIVE_PASS_PARTICLE_SPLASH->8;
                case NATIVE_PASS_PARTICLE_DRIPPING_WATER->3;
                default->0;
            };
            int count=Math.min(remaining,(int)Math.round(base*look.strength(1)*n.opacity().sample(t)));
            if(count<=0)continue;
            double spread=switch(renderer){
                case NATIVE_PASS_PARTICLE_FLAME->phase==Phase.FIREBALL_FLIGHT?.08:.14;
                case NATIVE_PASS_PARTICLE_DUST->phase==Phase.FIREBALL_FLIGHT?.16:.10;
                case NATIVE_PASS_PARTICLE_DUST_RING->1;
                case NATIVE_PASS_PARTICLE_CLOUD->radius*.44;
                case NATIVE_PASS_PARTICLE_FALLING_WATER->phase==Phase.WATER_PILLAR_DROPS?.78:tidal(phase)?.19:.22;
                case NATIVE_PASS_PARTICLE_SPLASH->phase==Phase.WATER_PILLAR_SPRAY?.8:.75;
                case NATIVE_PASS_PARTICLE_DRIPPING_WATER->.37;
                default->.24;
            }*look.reach(1);
            float size=switch(renderer){case NATIVE_PASS_PARTICLE_DUST->(float)((phase==Phase.FIREBALL_FLIGHT?1.45:1.2)*look.thickness(1));case NATIVE_PASS_PARTICLE_DUST_RING->(float)(1.1*look.thickness(1));default->1;};
            int color=switch(renderer){case NATIVE_PASS_PARTICLE_DUST,NATIVE_PASS_PARTICLE_DUST_RING->look.tint(Spell.FIREBALL.color&0xffffff);case NATIVE_PASS_PARTICLE_SOUL_FLAME->0x75dcff;case NATIVE_PASS_PARTICLE_CLOUD->0xe4e4e4;case NATIVE_PASS_PARTICLE_FALLING_WATER,NATIVE_PASS_PARTICLE_SPLASH,NATIVE_PASS_PARTICLE_DRIPPING_WATER->0x4c8fdf;default->0xff9e3b;};
            out.add(new Burst(n.id(),renderer,count,spread*Math.min(8,n.width().sample(t)),(renderer==Renderer.NATIVE_PASS_PARTICLE_CLOUD?radius*.20*look.reach(1):renderer==Renderer.NATIVE_PASS_PARTICLE_FALLING_WATER?(phase==Phase.WATER_PILLAR_DROPS?.07:tidal(phase)?.09:.21)*look.reach(1):renderer==Renderer.NATIVE_PASS_PARTICLE_SPLASH?(phase==Phase.WATER_PILLAR_SPRAY?.18:.08)*look.reach(1):renderer==Renderer.NATIVE_PASS_PARTICLE_DRIPPING_WATER?.02*look.reach(1):spread)*Math.min(8,n.height().sample(t)),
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
    public static void receive(VeilFxNetwork.NativeParticles event){
        var game=Minecraft.getInstance();var level=game.level;if(level==null)return;
        Phase phase=phase(event.phase());
        var project=game.getSingleplayerServer()==null?VeilFxPhaseProjects.empty(phase):VeilFxPhaseProjects.load(phase);
        var bursts=bursts(project,phase,event.progress(),event.radius());
        int steps=oceanDrops(phase)?8:tidal(phase)?5:phase==Phase.FIREBALL_FLIGHT?4:1;
        for(int step=1;step<=steps;step++)for(var b:bursts){
            Vec3 at;
            if(oceanDrops(phase)){
                Vec3 delta=event.end().subtract(event.focus());double a=Math.atan2(delta.z,delta.x)+(step-1)*Math.TAU/8;
                at=event.focus().add(Math.cos(a)*event.radius(),delta.y,Math.sin(a)*event.radius());
            }else if(tidal(phase)){
                int drop=step-3;
                at=event.focus().add(event.end().subtract(event.focus()).scale(drop)).add(0,-.14*tidalSize(phase)*Math.abs(drop),0);
            }else at=event.focus().lerp(event.end(),step/(double)steps);
            var pose=Pose.at(new V(at.x,at.y,at.z)).local(b.spatial(),1,1,1);
            net.minecraft.core.particles.ParticleOptions particle=switch(b.renderer()){
                case NATIVE_PASS_PARTICLE_DUST,NATIVE_PASS_PARTICLE_DUST_RING->new DustParticleOptions(b.rgb(),b.size());
                case NATIVE_PASS_PARTICLE_SOUL_FLAME->ParticleTypes.SOUL_FIRE_FLAME;
                case NATIVE_PASS_PARTICLE_LAVA->ParticleTypes.LAVA;
                case NATIVE_PASS_PARTICLE_CLOUD->ParticleTypes.CLOUD;
                case NATIVE_PASS_PARTICLE_FALLING_WATER->ParticleTypes.FALLING_WATER;
                case NATIVE_PASS_PARTICLE_SPLASH->ParticleTypes.SPLASH;
                case NATIVE_PASS_PARTICLE_DRIPPING_WATER->ParticleTypes.DRIPPING_WATER;
                default->ParticleTypes.FLAME;
            };
            for(int i=0;i<b.count();i++){
                double angle=i*Math.TAU/b.count();
                V local=b.ring()?new V(Math.cos(angle)*event.radius()*b.x(),0,Math.sin(angle)*event.radius()*b.z()):
                        new V(RANDOM.nextGaussian()*b.x(),RANDOM.nextGaussian()*b.y(),RANDOM.nextGaussian()*b.z());
                var p=pose.point(local);
                double speed=b.renderer()==Renderer.NATIVE_PASS_PARTICLE_CLOUD?.025:b.renderer()==Renderer.NATIVE_PASS_PARTICLE_FALLING_WATER||b.renderer()==Renderer.NATIVE_PASS_PARTICLE_DRIPPING_WATER?0:b.renderer()==Renderer.NATIVE_PASS_PARTICLE_SPLASH?(phase==Phase.WATER_PILLAR_SPRAY?.05:.035):.015;
                level.addParticle(particle,p.x(),p.y(),p.z(),RANDOM.nextGaussian()*speed,RANDOM.nextGaussian()*speed,RANDOM.nextGaussian()*speed);
            }
        }
    }
    /** Scrub-friendly approximation, not a second vanilla particle simulation. Only
     * generated for the editor; original gameplay particles use receive(). */
    static VeilFxPhaseProjects.Project preview(VeilFxPhaseProjects.Project project,double age){return preview(project,Phase.FIREBALL_CHARGE_POSE,age);}
    static VeilFxPhaseProjects.Project preview(VeilFxPhaseProjects.Project project,Phase phase,double age){return preview(project,phase,age,Math.abs(phase.sampleScale));}
    static VeilFxPhaseProjects.Project preview(VeilFxPhaseProjects.Project project,Phase phase,double age,double radius){
        var g=project.graph();double progress=phase==Phase.FIREBALL_IMPACT||phase==Phase.BLACK_FIREBALL_IMPACT||phase==Phase.OCEAN_PATH_DRAW?0:g.normalizedAge(age);
        var bursts=bursts(project,phase,progress,radius);
        if(bursts.isEmpty())return null;
        var nodes=new ArrayList<Node>();var one=Curve.constant(1);
        nodes.add(new Node("root",null,Renderer.TRANSFORM,Attachment.WORLD,Orientation.FIXED,null,one,one,one,one,one,1,0,0));
        for(var b:bursts){
            var asset=new Asset(b.renderer()==Renderer.NATIVE_PASS_PARTICLE_CLOUD?"maxmod:textures/veilfx/template_smoke.png":"maxmod:textures/veilfx/template_core.png",Shape.QUAD,1,1,32,32,b.rgb());
            var material=new Material("maxmod:veilfx/native_particle_preview",Blend.ALPHA,.5,0,0,true,false,0,0);
            double size=(b.renderer()==Renderer.NATIVE_PASS_PARTICLE_CLOUD?.7:b.dust()?.10:.16)*b.size();
            int rate=Math.min(64,b.count()*(oceanDrops(phase)?8:tidal(phase)?5:1));
            var emitter=new Emitter(rate,0,8,Math.min(32,oceanDrops(phase)?radius:tidal(phase)?radius*.76:b.ring()?Math.max(b.x(),b.z())*.95:Math.sqrt(b.x()*b.x()+b.y()*b.y()+b.z()*b.z())),.015,b.ring()||oceanDrops(phase)?Motion.ORBIT:Motion.DRIFT);
            nodes.add(new Node(b.id(),null,Renderer.EMITTER,Attachment.WORLD,Orientation.BILLBOARD,material,
                    Curve.constant(size),Curve.constant(size),one,one,one,1,0,rate*8,b.spatial(),asset,emitter,Window.ALWAYS));
        }
        return new VeilFxPhaseProjects.Project(new VeilFxGraph(g.id(),g.schemaVersion(),g.durationTicks(),g.looping(),nodes),project.animation(),true);
    }
}
