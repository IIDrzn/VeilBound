package dev.maxmod.client.veilfx;

import java.util.ArrayList;
import java.util.List;
import static dev.maxmod.client.veilfx.VeilFxTransforms.*;
import static dev.maxmod.client.veilfx.VeilFxGraph.*;

/**
 * Analytic local-space particles: no mutable simulation or per-tick spawn queues.
 * Reconstructs a bounded set at a fractional age, including late arrival.
 * World-space history, collisions, trails and subemitters need separate simulation.
 */
public final class VeilFxParticles {
    private VeilFxParticles(){}
    public static List<Placed> sample(Placed root,VeilFxGraph graph,double age,long seed,int limit){
        return sample(root,graph,age,seed,limit,null);
    }
    public static List<Placed> sample(Placed root,VeilFxGraph graph,double age,long seed,int limit,VeilFxRuntime.Frame frame){
        var e=root.evaluated();var node=e.node();var emitter=node.emitter();
        if(emitter==null||limit<=0||!e.drawable())return List.of();
        double cycle=graph.looping()?age%graph.durationTicks():age;
        double t=cycle-node.window().start()*graph.durationTicks();
        if(t<0||cycle>node.window().end()*graph.durationTicks())return List.of();
        int budget=Math.min(limit,node.maxParticles());
        List<Placed> result=new ArrayList<>(budget);
        long cycleIndex=graph.looping()?(long)(age/graph.durationTicks()):0;
        long key=mix(seed^node.id().hashCode()^mix(cycleIndex));
        int newest=(int)Math.floor(t);
        int oldest=Math.max(0,(int)Math.floor(t-emitter.lifetime())+1);
        for(int tick=newest;tick>=oldest&&result.size()<budget;tick--){
            int count=emitter.rate()+(tick==0?emitter.burst():0);
            for(int index=0;index<count&&result.size()<budget;index++){
                double particleAge=t-tick;
                if(particleAge>=emitter.lifetime())continue;
                long id=mix(key^((long)tick<<32)^index);
                double phi=unit(id)*Math.TAU, z=unit(id+1)*2-1;
                double radial=Math.sqrt(Math.max(0,1-z*z));
                V direction=new V(Math.cos(phi)*radial,z,Math.sin(phi)*radial);
                double radius=emitter.radius()*Math.cbrt(unit(id+2));
                double speed=emitter.speed()*(.65+.7*unit(id+3));
                double life=particleAge/emitter.lifetime();
                V local=switch(emitter.motion()){
                    case DRIFT -> direction.mul(radius).add(new V(0,speed*particleAge,0));
                    case REPEL -> direction.mul(radius+speed*particleAge);
                    case CONVERGE -> direction.mul(radius*(1-life)*(1-life));
                    case ORBIT -> new V(Math.cos(phi+speed*particleAge)*radius,z*radius*.6,Math.sin(phi+speed*particleAge)*radius);
                    case SPIRAL -> new V(Math.cos(phi+speed*particleAge)*radius*(1-life*.5),z*radius+speed*particleAge*.2,
                            Math.sin(phi+speed*particleAge)*radius*(1-life*.5));
                    case NOISE -> direction.mul(radius).add(new V(Math.sin(phi+particleAge*.27),Math.cos(phi+particleAge*.19),Math.sin(z+particleAge*.33)).mul(speed*particleAge*.3));
                };
                double fade=Math.min(1,life*8)*Math.min(1,(1-life)*4);
                var ch=e.channels();
                double scale=(.7+.6*unit(id+4))*(1-.35*life);
                var channels=new VeilFxEvaluator.Channels(ch.width()*scale,ch.height()*scale,ch.depth()*scale,ch.opacity()*fade,ch.emissiveMultiplier());
                var pose=root.pose();
                if(emitter.simulation()==Simulation.WORLD){
                    V birth=birthPosition(frame,particleAge);
                    if(birth==null)continue;
                    V offset=pose.origin().sub(vector(frame.position()));
                    pose=new Pose(birth.add(offset),pose.right(),pose.up(),pose.forward());
                }
                result.add(new Placed(new VeilFxEvaluator.Evaluated(node,channels,node.frame(particleAge)),
                        new Pose(pose.point(local),pose.right(),pose.up(),pose.forward())));
            }
        }
        return List.copyOf(result);
    }
    private static V vector(VeilFxRuntime.Position p){return new V(p.x(),p.y(),p.z());}
    private static V birthPosition(VeilFxRuntime.Frame frame,double particleAge){
        if(frame==null||frame.history().isEmpty())return null;
        double birth=frame.start().startTick()+frame.ageTicks()-particleAge;
        var samples=frame.history();
        if(birth<samples.getFirst().tick())return null;
        for(int i=1;i<samples.size();i++){
            var a=samples.get(i-1);var b=samples.get(i);
            if(birth<=b.tick()){
                double f=Math.clamp((birth-a.tick())/(b.tick()-a.tick()),0,1);
                V from=vector(a.position());return from.add(vector(b.position()).sub(from).mul(f));
            }
        }
        var last=samples.getLast();double end=frame.start().startTick()+frame.ageTicks();
        double f=end<=last.tick()?0:Math.clamp((birth-last.tick())/(end-last.tick()),0,1);
        V from=vector(last.position());return from.add(vector(frame.position()).sub(from).mul(f));
    }
    private static long mix(long x){x=(x^(x>>>30))*0xbf58476d1ce4e5b9L;x=(x^(x>>>27))*0x94d049bb133111ebL;return x^(x>>>31);}
    private static double unit(long x){return (mix(x)>>>11)*0x1.0p-53;}
}
