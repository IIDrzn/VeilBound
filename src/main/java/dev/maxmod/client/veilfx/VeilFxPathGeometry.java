package dev.maxmod.client.veilfx;

import java.util.ArrayList;
import java.util.List;
import static dev.maxmod.client.veilfx.VeilFxTransforms.*;

/** Immutable procedural path geometry, shared by scene and emission passes. */
public final class VeilFxPathGeometry {
    private VeilFxPathGeometry(){}
    public static final int SIDES=12,SECTIONS=8;
    public record Vertex(V position,V normal,double u,double v,double alpha){}
    public record Quad(Vertex a,Vertex b,Vertex c,Vertex d){}
    public static List<Quad> tube(Pose pose,double width,double height,double length){
        if(width<=0||height<=0||length<=0)return List.of();
        var out=new ArrayList<Quad>(SIDES*SECTIONS);
        for(int j=0;j<SECTIONS;j++)for(int i=0;i<SIDES;i++)
            out.add(new Quad(tubeVertex(pose,width,height,length,i,j),
                    tubeVertex(pose,width,height,length,i+1,j),
                    tubeVertex(pose,width,height,length,i+1,j+1),
                    tubeVertex(pose,width,height,length,i,j+1)));
        return List.copyOf(out);
    }
    private static Vertex tubeVertex(Pose pose,double width,double height,double length,int i,int j){
        double u=i/(double)SIDES,v=j/(double)SECTIONS,angle=u*Math.TAU;
        double x=Math.cos(angle),y=Math.sin(angle);
        V point=pose.point(new V(x*width*.5,y*height*.5,v*length));
        V normal=pose.direction(new V(x/width,y/height,0)).unit();
        return new Vertex(point,normal,u,v,1);
    }
    /** Discard duplicate positions, retain at most one runtime history window. */
    public static List<V> history(VeilFxRuntime.Frame frame,V offset){
        var out=new ArrayList<V>();
        for(var s:frame.history())append(out,vector(s.position()).add(offset));
        append(out,vector(frame.position()).add(offset));
        return List.copyOf(out);
    }
    private static V vector(VeilFxRuntime.Position p){return new V(p.x(),p.y(),p.z());}
    private static void append(List<V> out,V p){
        if(out.isEmpty()||p.sub(out.getLast()).lengthSquared()>1e-8)out.add(p);
    }
    /** Camera-facing joined ribbon, oldest point fades to zero. No extrapolation across missing history. */
    public static List<Quad> ribbon(List<V> path,V camera,double width){
        if(path.size()<2||width<=0)return List.of();
        int first=Math.max(0,path.size()-VeilFxRuntime.MAX_HISTORY-1),count=path.size()-first;
        var left=new ArrayList<Vertex>(count);var right=new ArrayList<Vertex>(count);
        V previousSide=null;
        for(int i=0;i<count;i++){
            V p=path.get(first+i),before=path.get(first+Math.max(0,i-1)),after=path.get(first+Math.min(count-1,i+1));
            V tangent=after.sub(before).unit();
            if(tangent.lengthSquared()<.5)tangent=i>0?p.sub(before).unit():after.sub(p).unit();
            if(tangent.lengthSquared()<.5)tangent=V.Z;
            V side=tangent.cross(camera.sub(p).unit()).unit();
            if(side.lengthSquared()<.5)side=tangent.cross(Math.abs(tangent.dot(V.Y))<.9?V.Y:V.X).unit();
            if(previousSide!=null&&side.dot(previousSide)<0)side=side.mul(-1);
            previousSide=side;
            double t=i/(double)(count-1),half=width*.5*(.15+.85*t);
            V normal=side.cross(tangent).unit();
            left.add(new Vertex(p.sub(side.mul(half)),normal,0,t,t*t));
            right.add(new Vertex(p.add(side.mul(half)),normal,1,t,t*t));
        }
        var out=new ArrayList<Quad>(count-1);
        for(int i=0;i<count-1;i++)out.add(new Quad(left.get(i),right.get(i),right.get(i+1),left.get(i+1)));
        return List.copyOf(out);
    }
}
