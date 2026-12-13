package dev.maxmod.client.veilfx;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import dev.maxmod.MagicNetwork;
import static dev.maxmod.client.veilfx.VeilFxTransforms.*;
import static dev.maxmod.client.veilfx.VeilFxGraph.*;

/** Bounded capture of actual emitted scene quads for geometry picking, never a gameplay hit test. */
public final class VeilFxPickCapture {
    private VeilFxPickCapture(){}
    private static final int MAX_QUADS=16384;
    private record Quad(int node,V a,V b,V c,V d){}
    private record Frame(VeilFxPhaseProjects.Draft draft,VeilFxStudioCamera.View camera,List<Quad> quads){}
    private static Frame latest;
    private static VeilFxPhaseProjects.Draft draft;
    private static Thread thread;
    private static final ArrayList<Quad> quads=new ArrayList<>();
    private static final V[] vertices=new V[4];
    private static int node=-1,count;
    private static boolean visible;
    public static void begin(){
        draft=VeilFxPhaseProjects.preview();thread=draft==null?null:Thread.currentThread();quads.clear();node=-1;count=0;visible=false;
        if(draft==null)latest=null;
    }
    public static void end(){
        if(active()){var view=VeilFxStudioCamera.rendered();latest=view==null?null:new Frame(draft,view,List.copyOf(quads));}
        draft=null;thread=null;node=-1;count=0;quads.clear();
    }
    private static boolean active(){return draft!=null&&Thread.currentThread()==thread;}
    private static int index(Node target){
        if(!active()||target==null)return -1;
        var nodes=draft.project().graph().nodes();for(int i=0;i<nodes.size();i++)if(nodes.get(i)==target)return i;return -1;
    }
    public static Node nativePrimitive(MagicNetwork.Visual visual,Renderer renderer){
        if(!active()||draft.visual()!=visual)return null;
        var nodes=draft.project().graph().nodes();
        Node exact=nodes.stream().filter(n->n.renderer()==renderer&&n.enabled()).findFirst().orElse(null);
        if(exact!=null)return exact;
        if(VeilFxNativeImpactLayers.splitSpatial(draft.phase())&&(renderer==Renderer.NATIVE_PASS_CORE||renderer==Renderer.NATIVE_PASS_PROCEDURAL_DETAIL||renderer==Renderer.NATIVE_PASS_ACCENT))
            return nodes.stream().filter(n->n.renderer()==Renderer.NATIVE_PASS_SPATIAL&&n.enabled()).findFirst().orElse(null);
        return null;
    }
    public static void beginGraph(Node n){if(!active())return;node=index(n);count=0;visible=false;}
    public static void endGraph(){node=-1;count=0;visible=false;}
    private static V transform(PoseStack.Pose pose,double x,double y,double z){
        var p=pose.pose().transformPosition(new Vector3f((float)x,(float)y,(float)z));return new V(p.x,p.y,p.z);
    }
    public static void vertex(PoseStack.Pose pose,V p,int color){
        if(!active()||node<0||quads.size()>=MAX_QUADS)return;
        vertices[count++]=transform(pose,p.x(),p.y(),p.z());visible|=(color>>>24)>4;
        if(count==4){if(visible)quads.add(new Quad(node,vertices[0],vertices[1],vertices[2],vertices[3]));count=0;visible=false;}
    }
    public static void nativeQuad(MagicNetwork.Visual visual,Node n,PoseStack.Pose pose,Vec3[] points,int[] colors){
        if(!active()||draft.visual()!=visual||quads.size()>=MAX_QUADS)return;
        int id=index(n);if(id<0)return;
        if((colors[0]>>>24)<=4&&(colors[1]>>>24)<=4&&(colors[2]>>>24)<=4&&(colors[3]>>>24)<=4)return;
        V[] p=new V[4];for(int i=0;i<4;i++)p[i]=transform(pose,points[i].x,points[i].y,points[i].z);
        quads.add(new Quad(id,p[0],p[1],p[2],p[3]));
    }
    public record Bounds(V center,double radius){}
    /** Bounds of actually emitted geometry for the selected node, in world space. */
    public static Bounds bounds(VeilFxMoveProfiles.Phase phase,VeilFxPhaseProjects.Project project,float age,int selected){
        Frame frame=latest;
        if(frame==null||frame.draft().phase()!=phase||frame.draft().project()!=project||Math.abs(frame.draft().age()-age)>.001f)return null;
        double minX=Double.POSITIVE_INFINITY,minY=minX,minZ=minX,maxX=Double.NEGATIVE_INFINITY,maxY=maxX,maxZ=maxX;
        boolean found=false;
        for(var q:frame.quads())if(selected<0||q.node()==selected){
            for(V point:List.of(q.a(),q.b(),q.c(),q.d())){
                minX=Math.min(minX,point.x());minY=Math.min(minY,point.y());minZ=Math.min(minZ,point.z());
                maxX=Math.max(maxX,point.x());maxY=Math.max(maxY,point.y());maxZ=Math.max(maxZ,point.z());found=true;
            }
        }
        if(!found)return null;
        var camera=frame.camera().position();
        V center=new V((minX+maxX)*.5+camera.x,(minY+maxY)*.5+camera.y,(minZ+maxZ)*.5+camera.z);
        double radius=.5*Math.sqrt(Math.pow(maxX-minX,2)+Math.pow(maxY-minY,2)+Math.pow(maxZ-minZ,2));
        if(!Double.isFinite(radius)||!Double.isFinite(center.x())||!Double.isFinite(center.y())||!Double.isFinite(center.z()))return null;
        return new Bounds(center,radius);
    }
    public static int pick(VeilFxMoveProfiles.Phase phase,VeilFxPhaseProjects.Project project,float age,int width,int height,double x,double y){
        Frame frame=latest;if(frame==null||frame.draft().phase()!=phase||frame.draft().project()!=project||Math.abs(frame.draft().age()-age)>.001f)return -1;
        var view=frame.camera();var forward=Vec3.directionFromRotation(view.pitch(),view.yaw());var right=Vec3.directionFromRotation(0,view.yaw()+90);var up=right.cross(forward).normalize();
        V ray=VeilFxViewportMath.ray(new V(right.x,right.y,right.z),new V(up.x,up.y,up.z),new V(forward.x,forward.y,forward.z),Minecraft.getInstance().options.fov().get(),width,height,x,y);
        double nearest=Double.POSITIVE_INFINITY;int selected=-1;
        for(var q:frame.quads()){
            double d=Math.min(VeilFxViewportMath.hit(ray,q.a,q.b,q.c),VeilFxViewportMath.hit(ray,q.a,q.c,q.d));
            if(d<nearest){nearest=d;selected=q.node;}
        }
        return selected;
    }
}
