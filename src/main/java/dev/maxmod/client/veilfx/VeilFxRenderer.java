package dev.maxmod.client.veilfx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.maxmod.MaxMod;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ExtractLevelRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

import static dev.maxmod.client.veilfx.VeilFxGraph.*;
import static dev.maxmod.client.veilfx.VeilFxTransforms.*;

/** Depth-tested scene materials and diagnostic geometry. Native bloom remains separate. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class VeilFxRenderer {
    private static final int MAX_DRAW_NODES=512, MAX_QUADS=16384;
    private static final int LAT=8,LON=16;
    private static final net.minecraft.util.RandomSource ARM_CUBE=net.minecraft.util.RandomSource.create(0);
    private static final ContextKey<Frame> FRAME=new ContextKey<>(MaxMod.id("veilfx_frame"));
    private static final ContextKey<Frame> MOVE_FRAME=new ContextKey<>(MaxMod.id("veilfx_move_frame"));
    private record Frame(V camera,List<Placed> nodes){}
    private record AttachmentFrame(net.minecraft.client.multiplayer.ClientLevel level,long tick,List<VeilFxRuntime.Frame> frames){}
    private static volatile AttachmentFrame moveAttachments;
    public static void clearMoveAttachments(){moveAttachments=null;}
    private static List<VeilFxRuntime.Frame> attachmentFrames(){var a=moveAttachments;var game=Minecraft.getInstance();return a!=null&&game.level==a.level()&&game.level.getGameTime()-a.tick()<=1?a.frames():List.of();}
    public static boolean hasMoveAttachments(){return !attachmentFrames().isEmpty();}
    private VeilFxRenderer(){}
    private static V vector(Vec3 v){return new V(v.x,v.y,v.z);}

    @SubscribeEvent
    public static void extract(ExtractLevelRenderStateEvent event){
        Minecraft game=Minecraft.getInstance();
        if(game.level==null)return;
        float partial=event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        collect(event,VeilFxClient.snapshot(game.level.getGameTime(),partial),FRAME);
    }

    public static void extractMoveFrames(ExtractLevelRenderStateEvent event,List<VeilFxRuntime.Frame> frames){
        var game=Minecraft.getInstance();
        if(game.level!=null){var attached=frames.stream().filter(f->f.start().owner()!=null&&f.graph().nodes().stream().anyMatch(n->n.enabled()&&!n.renderer().nativeImpact()&&(n.attachment()==Attachment.MAIN_HAND||n.attachment()==Attachment.OFF_HAND||n.attachment()==Attachment.HEAD||n.attachment().limb()))).toList();moveAttachments=new AttachmentFrame(game.level,game.level.getGameTime(),attached);}
        collect(event,frames,MOVE_FRAME);
    }
    private static void collect(ExtractLevelRenderStateEvent event,List<VeilFxRuntime.Frame> frames,ContextKey<Frame> key){
        var game=Minecraft.getInstance();
        if(game.level==null)return;
        float partial=event.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        V camera=vector(event.getCamera().position());
        List<Placed> visible=new ArrayList<>();
        int quads=0;
        for(var frame:frames){
            var evaluated=VeilFxEvaluator.evaluate(frame.graph(),frame.ageTicks());
            var owner=frame.start().owner()==null?null:game.level.players().stream()
                    .filter(p->p.getUUID().equals(frame.start().owner())&&p.isAlive()&&!p.isInvisible()).findFirst().orElse(null);
            var world=Pose.at(new V(frame.position().x(),frame.position().y(),frame.position().z()));
            var entity=owner==null?null:Pose.at(vector(owner.getPosition(partial)));
            for(var placed:VeilFxTransforms.place(evaluated,attachment->switch(attachment){
                case WORLD -> world;
                case ENTITY -> entity;
                default -> null; // Do not approximate hand or bone positions.
            })){
                var e=placed.evaluated();
                var n=e.node();
                if(!e.drawable()||n.asset()==null||n.material()==null)continue;
                if(n.renderer()==Renderer.TRANSFORM)continue;
                if((n.renderer()==Renderer.MESH||n.renderer()==Renderer.BEAM)&&e.channels().depth()<=0)continue;
                double extent=Math.max(e.channels().width(),Math.max(e.channels().height(),e.channels().depth()));
                if(n.emitter()!=null)extent+=n.emitter().radius()+n.emitter().speed()*n.emitter().lifetime()*1.4;
                if(n.renderer()!=Renderer.TRAIL&&(n.emitter()==null||n.emitter().simulation()!=Simulation.WORLD)&&placed.pose().origin().sub(camera).lengthSquared()>Math.pow(96+extent,2))continue;
                if(n.renderer()==Renderer.EMITTER){
                    int limit=Math.min(MAX_DRAW_NODES-visible.size(),(MAX_QUADS-quads)/2);
                    for(var particle:VeilFxParticles.sample(placed,frame.graph(),frame.ageTicks(),frame.start().seed(),limit,frame)){
                        if(!particle.evaluated().drawable())continue;
                        if(particle.pose().origin().sub(camera).lengthSquared()>Math.pow(96+extent,2))continue;
                        visible.add(particle);quads+=2;
                    }
                }else{
                    Placed draw=placed;
                    if(n.renderer()==Renderer.TRAIL){
                        var path=VeilFxPathGeometry.history(frame,placed.pose().origin().sub(world.origin()));
                        if(path.size()<2||path.stream().noneMatch(p->p.sub(camera).lengthSquared()<=128*128))continue;
                        draw=new Placed(e,placed.pose(),path);
                    }
                    int cost=switch(n.renderer()){
                        case MESH->LAT*LON;
                        case BEAM->VeilFxPathGeometry.SIDES*VeilFxPathGeometry.SECTIONS;
                        case TRAIL->draw.path().size()-1;
                        default->2;
                    };
                    if(visible.size()>=MAX_DRAW_NODES||quads+cost>MAX_QUADS)continue;
                    visible.add(draw);quads+=cost;
                }
            }
        }
        visible.sort(Comparator.comparingDouble((Placed p)->p.pose().origin().sub(camera).lengthSquared()).reversed());
        event.getRenderState().setRenderData(key,new Frame(camera,List.copyOf(visible)));
    }

    @SubscribeEvent
    public static void submit(SubmitCustomGeometryEvent event){
        Frame frame=event.getLevelRenderState().getRenderData(FRAME);
        Frame moves=event.getLevelRenderState().getRenderData(MOVE_FRAME);
        if(frame==null)frame=moves;
        else if(moves!=null){
            var combined=new ArrayList<>(frame.nodes());combined.addAll(moves.nodes());
            combined.sort(Comparator.comparingDouble((Placed p)->p.pose().origin().sub(moves.camera()).lengthSquared()).reversed());
            frame=new Frame(frame.camera(),List.copyOf(combined));
        }
        if(frame==null||frame.nodes().isEmpty())return;
        // Preserve depth order between consecutive texture batches. RenderType provides quad sorting.
        List<Placed> batch=new ArrayList<>();
        VeilFxMaterials.Key previous=null;
        for(Placed node:frame.nodes()){
            var key=key(node);
            if(previous!=null&&!previous.equals(key)){
                submitBatch(event.getSubmitNodeCollector(),event.getPoseStack(),frame.camera(),VeilFxMaterials.layer(previous),List.copyOf(batch));
                batch.clear();
            }
            batch.add(node);previous=key;
        }
        if(previous!=null)submitBatch(event.getSubmitNodeCollector(),event.getPoseStack(),frame.camera(),VeilFxMaterials.layer(previous),List.copyOf(batch));
        submitEmission(event,frame);
    }

    private static void submitEmission(SubmitCustomGeometryEvent event,Frame frame){
        if(!VeilFxBloom.available())return;
        var luminous=frame.nodes().stream().filter(p->p.evaluated().node().material().bloom()>0
                &&p.evaluated().emissiveContribution()>0).toList();
        if(luminous.isEmpty()||!VeilFxBloom.prepare())return;
        for(var p:luminous){
            var k=key(p);
            double radius=p.evaluated().node().material().bloomRadius();
            if(radius<24)dev.maxmod.client.SpellGeometry.submitEmission(event.getSubmitNodeCollector(),event.getPoseStack(),
                    VeilFxMaterials.layer(k.emissionKey(false)),
                    (pose,out)->drawPlaced(pose,out,p,frame.camera()));
            if(radius>4&&VeilFxBloom.prepareWide())dev.maxmod.client.SpellGeometry.submitEmission(event.getSubmitNodeCollector(),event.getPoseStack(),
                    VeilFxMaterials.layer(k.emissionKey(true)),
                    (pose,out)->drawPlaced(pose,out,p,frame.camera()));
        }
    }

    private static VeilFxMaterials.Key key(Placed p){
        var node=p.evaluated().node();
        return new VeilFxMaterials.Key(node.asset().texture(),node.material().blend(),false,false,node.material().depthTest(),node.material().depthWrite());
    }

    /** Called from the actual animated avatar/first-person render layer, not world extraction.
     * Fixed local geometry only until the camera basis can be transformed into bone space. */
    public static void submitAttachment(PoseStack stack,SubmitNodeCollector collector,ModelPart part,
                                        int ownerId,Attachment attachment){
        var game=Minecraft.getInstance();
        if(!VeilFxClient.renderSessionActive()||game.level==null||game.player==null)return;
        var owner=game.level.getEntity(ownerId);
        if(owner==null||!owner.isAlive()||owner.isInvisible())return;
        stack.pushPose();
        try {
            part.translateAndRotate(stack);
            if(attachment==Attachment.MAIN_HAND||attachment==Attachment.OFF_HAND){
                // Match the actual slim/classic arm cube, as the existing fist layer does.
                var cube=part.getRandomCube(ARM_CUBE);
                stack.translate((cube.minX+cube.maxX)/32d,cube.maxY/16d,(cube.minZ+cube.maxZ)/32d);
            }
            if(attachment.limb())stack.translate(0,.53,0);
            submitPosed(stack,collector,ownerId,attachment,true);
        }finally{stack.popPose();}
    }

    /** Exact caller-owned weapon/model transform; do not synthesize a grip pose. */
    public static void submitPosed(PoseStack stack,SubmitNodeCollector collector,int ownerId,Attachment attachment){submitPosed(stack,collector,ownerId,attachment,false);}
    private static void submitPosed(PoseStack stack,SubmitNodeCollector collector,int ownerId,Attachment attachment,boolean worldPass){
        var game=Minecraft.getInstance();
        if(!VeilFxClient.renderSessionActive()||game.level==null)return;
        var owner=game.level.getEntity(ownerId);
        if(owner==null||!owner.isAlive()||owner.isInvisible())return;
        float partial=game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        int count=0;
            var frames=new ArrayList<>(VeilFxClient.snapshot(game.level.getGameTime(),partial));frames.addAll(attachmentFrames());
            for(var frame:frames){
                if(!owner.getUUID().equals(frame.start().owner()))continue;
                var evaluated=VeilFxEvaluator.evaluate(frame.graph(),frame.ageTicks());
                for(var p:VeilFxTransforms.place(evaluated,a->a==attachment?Pose.at(V.ZERO):null)){
                    var e=p.evaluated();var n=e.node();
                    if(!e.drawable()||n.asset()==null||n.material()==null)continue;
                    if(n.renderer()!=Renderer.MESH&&n.renderer()!=Renderer.SPRITE&&n.renderer()!=Renderer.BEAM)continue;
                    if(n.renderer()==Renderer.MESH&&e.channels().depth()<=0)continue;
                    if(n.orientation()!=Orientation.FIXED&&n.orientation()!=Orientation.HORIZONTAL&&n.orientation()!=Orientation.VERTICAL)continue;
                    if(++count>32)return;
                    var key=key(p);
                    submitBatch(collector,stack,V.ZERO,VeilFxMaterials.layer(key),List.of(p));
                    if(worldPass&&n.material().bloom()>0&&e.emissiveContribution()>0&&VeilFxBloom.prepare()){
                        double radius=n.material().bloomRadius();
                        if(radius<24)dev.maxmod.client.SpellGeometry.submitEmission(collector,stack,VeilFxMaterials.layer(key.emissionKey(false)),(pose,out)->drawPlaced(pose,out,p,V.ZERO));
                        if(radius>4&&VeilFxBloom.prepareWide())dev.maxmod.client.SpellGeometry.submitEmission(collector,stack,VeilFxMaterials.layer(key.emissionKey(true)),(pose,out)->drawPlaced(pose,out,p,V.ZERO));
                    }
                }
            }
    }

    private static void submitBatch(SubmitNodeCollector collector,PoseStack stack,V camera,RenderType type,List<Placed> batch){
        collector.submitCustomGeometry(stack,type,(pose,out)->{
            for(Placed placed:batch){
                VeilFxPickCapture.beginGraph(placed.evaluated().node());
                try{drawPlaced(pose,out,placed,camera);}finally{VeilFxPickCapture.endGraph();}
            }
        });
    }

    private static void drawPlaced(PoseStack.Pose pose,VertexConsumer out,Placed p,V camera){
        switch(p.evaluated().node().renderer()){
            case MESH->mesh(pose,out,p,camera);
            case BEAM,TRAIL->pathMesh(pose,out,p,camera);
            case SPRITE,EMITTER->sprite(pose,out,p,camera);
            default->{}
        }
    }
    private static void pathMesh(PoseStack.Pose pose,VertexConsumer out,Placed p,V camera){
        var e=p.evaluated();var ch=e.channels();
        var geometry=e.node().renderer()==Renderer.BEAM
                ?VeilFxPathGeometry.tube(p.pose(),ch.width(),ch.height(),ch.depth())
                :VeilFxPathGeometry.ribbon(p.path(),camera,ch.width());
        var uv=e.node().asset().uv(e.spriteFrame());int params=VeilFxMaterials.parameters(e),bloom=VeilFxBloom.pack(e);
        for(var quad:geometry){
            pathVertex(pose,out,p,camera,quad.a(),uv,params,bloom);
            pathVertex(pose,out,p,camera,quad.b(),uv,params,bloom);
            pathVertex(pose,out,p,camera,quad.c(),uv,params,bloom);
            pathVertex(pose,out,p,camera,quad.d(),uv,params,bloom);
        }
    }
    private static void pathVertex(PoseStack.Pose pose,VertexConsumer out,Placed p,V camera,VeilFxPathGeometry.Vertex v,Uv uv,int params,int bloom){
        vertex(pose,out,v.position().sub(camera),v.normal(),color(p,v.alpha()),params,bloom,
                uv.u0()+(uv.u1()-uv.u0())*v.u(),uv.v0()+(uv.v1()-uv.v0())*v.v());
    }
    private static int color(Placed p,double alpha){
        return ((int)Math.round(Math.clamp(p.evaluated().channels().opacity()*alpha,0,1)*255)<<24)
                |p.evaluated().node().asset().rgb();
    }
    private static void sprite(PoseStack.Pose pose,VertexConsumer out,Placed p,V camera){
        var n=p.evaluated().node();
        var axes=p.pose();
        V view=camera.sub(axes.origin()).unit();
        if(view.lengthSquared()<.5)view=axes.forward();
        V horizontal=V.Y.cross(view).unit();
        if(horizontal.lengthSquared()<.5)horizontal=axes.right();
        V screenUp=view.cross(horizontal).unit();
        if(screenUp.lengthSquared()<.5)screenUp=axes.up();
        switch(n.orientation()){
            case HORIZONTAL -> quad(pose,out,p,camera,axes.right(),axes.forward(),1);
            case VERTICAL_BILLBOARD -> quad(pose,out,p,camera,horizontal,V.Y,1);
            case BILLBOARD -> quad(pose,out,p,camera,horizontal,screenUp,1);
            case ADAPTIVE -> {
                double weight=billboardWeight(Math.abs(Math.clamp(axes.forward().dot(view),-1,1)),.15,.65);
                if(weight<.999)quad(pose,out,p,camera,axes.right(),axes.up(),1-weight);
                if(weight>.001)quad(pose,out,p,camera,horizontal,screenUp,weight);
            }
            default -> quad(pose,out,p,camera,axes.right(),axes.up(),1);
        }
    }

    private static void quad(PoseStack.Pose pose,VertexConsumer out,Placed p,V camera,V right,V up,double alpha){
        var e=p.evaluated();var uv=e.node().asset().uv(e.spriteFrame());
        V center=p.pose().origin().sub(camera),r=right.mul(e.channels().width()*.5),u=up.mul(e.channels().height()*.5);
        V normal=right.cross(up).unit();
        int c=color(p,alpha),bloom=VeilFxBloom.pack(e);
        vertex(pose,out,center.sub(r).sub(u),normal,c,VeilFxMaterials.parameters(e),bloom,uv.u0(),uv.v1());
        vertex(pose,out,center.add(r).sub(u),normal,c,VeilFxMaterials.parameters(e),bloom,uv.u1(),uv.v1());
        vertex(pose,out,center.add(r).add(u),normal,c,VeilFxMaterials.parameters(e),bloom,uv.u1(),uv.v0());
        vertex(pose,out,center.sub(r).add(u),normal,c,VeilFxMaterials.parameters(e),bloom,uv.u0(),uv.v0());
    }

    private static void mesh(PoseStack.Pose pose,VertexConsumer out,Placed p,V camera){
        var e=p.evaluated();var uv=e.node().asset().uv(e.spriteFrame());int c=color(p,1),params=VeilFxMaterials.parameters(e),bloom=VeilFxBloom.pack(e);
        for(int j=0;j<LAT;j++)for(int i=0;i<LON;i++){
            meshVertex(pose,out,p,camera,i,j,c,params,bloom,uv);
            meshVertex(pose,out,p,camera,i+1,j,c,params,bloom,uv);
            meshVertex(pose,out,p,camera,i+1,j+1,c,params,bloom,uv);
            meshVertex(pose,out,p,camera,i,j+1,c,params,bloom,uv);
        }
    }
    private static void meshVertex(PoseStack.Pose pose,VertexConsumer out,Placed p,V camera,int i,int j,int c,int params,int bloom,Uv uv){
        double s=i/(double)LON,t=j/(double)LAT,theta=s*Math.TAU,phi=t*Math.PI;
        V sphere=new V(Math.cos(theta)*Math.sin(phi),Math.cos(phi),Math.sin(theta)*Math.sin(phi));
        var ch=p.evaluated().channels();
        V local,normal;
        var shape=p.evaluated().node().asset().shape();
        if(shape==Shape.ELLIPSOID){local=new V(sphere.x()*ch.width()*.5,sphere.y()*ch.height()*.5,sphere.z()*ch.depth()*.5);normal=p.pose().direction(new V(sphere.x()/ch.width(),sphere.y()/ch.height(),sphere.z()/ch.depth())).unit();}
        else{var sample=VeilFxMeshGeometry.sample(shape,s,t);var q=sample.point();var n=sample.normal();local=new V(q.x()*ch.width(),q.y()*ch.height(),q.z()*ch.depth());normal=p.pose().direction(new V(n.x()/ch.width(),n.y()/ch.height(),n.z()/ch.depth())).unit();}
        vertex(pose,out,p.pose().point(local).sub(camera),normal,c,params,bloom,uv.u0()+(uv.u1()-uv.u0())*s,uv.v0()+(uv.v1()-uv.v0())*t);
    }
    private static void vertex(PoseStack.Pose pose,VertexConsumer out,V p,V n,int color,int parameters,int bloom,double u,double v){
        VeilFxPickCapture.vertex(pose,p,color);
        out.addVertex(pose,(float)p.x(),(float)p.y(),(float)p.z()).setColor(color).setUv((float)u,(float)v)
                .setOverlay(parameters).setLight(bloom).setNormal(pose,(float)n.x(),(float)n.y(),(float)n.z());
    }
}
