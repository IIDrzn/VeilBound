package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.MagicNetwork;
import dev.maxmod.client.veilfx.VeilFxNativeImpactLayers;
import dev.maxmod.client.veilfx.VeilFxPhaseProjects;
import static dev.maxmod.client.veilfx.VeilFxGraph.*;
import static dev.maxmod.client.veilfx.VeilFxTransforms.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Rosé hybrid: upright artwork, high-angle pressure field, sparse volumetric
 * currents and body-attached rim accents. All world vertices are camera-relative. */
final class RoseAuraVisuals {
    private static final Vec3 UP = new Vec3(0,1,0);
    private static final RandomSource CUBE = RandomSource.create(0);
    private RoseAuraVisuals() {}

    private static int alpha(double strength) {
        return ((int)(255*Math.clamp(strength,0,1))<<24)|0xffffff;
    }
    private static double smooth(double a,double b,double x) {
        double t=Math.clamp((x-a)/(b-a),0,1);
        return t*t*(3-2*t);
    }
    private static void quad(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color,float domain) {
        out.vertex(a,color,domain,0);
        out.vertex(b,color,domain+1,0);
        out.vertex(c,color,domain+1,1);
        out.vertex(d,color,domain,1);
    }

    static void world(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 feet,float time,float fade,double scale) {
        authoredProfile(out,visual,feet,time,fade,scale,1.10,3.18,1.08,0);
    }
    private static void nativeLayers(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 feet,float time,java.util.function.BiConsumer<Node,Integer> draw){
        var phase=VeilFxPhaseProjects.visualPhase(visual);var project=VeilFxPhaseProjects.forVisual(visual);
        if(project==null||!VeilFxNativeImpactLayers.aura(phase)||VeilFxNativeImpactLayers.unmodified(project.graph(),phase)){draw.accept(null,7);return;}
        if(!project.originalVisible())return;
        double age=project.graph().normalizedAge(time);
        var base=Pose.at(new V(feet.x,feet.y,feet.z));
        for(Node n:project.graph().nodes()){
            if(!n.renderer().nativeAura()||!n.enabled()||!n.window().active(age))continue;
            double local=n.window().local(age),sx=n.width().sample(local),sy=n.height().sample(local),sz=n.depth().sample(local);
            double opacity=Math.clamp(n.opacity().sample(local)*n.nativeLook().strength(1),0,1);
            if(sx<=0||sy<=0||sz<=0||opacity<=0)continue;
            var transform=base.local(n.spatialAt(local),1,1,1);
            int mask=switch(n.renderer()){case NATIVE_AURA_SILHOUETTE->1;case NATIVE_AURA_FIELD->2;case NATIVE_AURA_CURRENTS->4;default->0;};
            out.pickNative(n);
            try{out.withLayer(p->{Vec3 d=p.subtract(feet);V v=transform.point(new V(d.x*sx,d.y*sy,d.z*sz));return new Vec3(v.x(),v.y(),v.z());},opacity,n.emissiveMultiplier().sample(local),()->draw.accept(n,mask));}
            finally{out.pickNative(null);}
        }
    }
    static void authoredProfile(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 feet,float time,float fade,double scale,double width,double tall,double field,float profile){
        nativeLayers(out,visual,feet,time,(node,mask)->worldProfile(out,feet,time,fade,scale,width,tall,field,profile,mask,node==null?0xffffff:node.nativeLook().tint(0xffffff)));
    }
    static void authoredSaiyan(SpellSurfaces.Writer out,MagicNetwork.Visual visual,Vec3 feet,float time,float fade,double scale,double strength){
        nativeLayers(out,visual,feet,time,(node,mask)->saiyanBillboard(out,feet,fade,scale,strength,node==null?0xffffff:node.nativeLook().tint(0xffffff)));
    }
    /** SSJ only: one camera-facing plane, no floor or spatial ribbons. */
    static void saiyanBillboard(SpellSurfaces.Writer out,Vec3 feet,float fade,double scale,double strength,int tint){
        out.pickPrimitive(Renderer.NATIVE_AURA_SILHOUETTE);
        double height=(1.65+1.32*strength)*scale,half=(1.08+.46*strength)*scale*.80;
        Vec3 center=feet.add(0,height*.48,0);
        Vec3 toward=center.scale(-1).normalize();
        if(toward.lengthSqr()<.001)toward=new Vec3(0,0,1);
        Vec3 right=UP.cross(toward).normalize();
        if(right.lengthSqr()<.001)right=new Vec3(1,0,0);
        Vec3 up=toward.cross(right).normalize();
        center=center.subtract(toward.scale(.42*scale));
        Vec3 x=right.scale(half),y=up.scale(height*.5);
        quad(out,center.subtract(x).subtract(y),center.add(x).subtract(y),
                center.add(x).add(y),center.subtract(x).add(y),(alpha(fade)&0xff000000)|tint,8);
    }
    static void worldProfile(SpellSurfaces.Writer out,Vec3 feet,float time,float fade,double scale,
                             double width,double tall,double field,float profile){
        worldProfile(out,feet,time,fade,scale,width,tall,field,profile,7,0xffffff);
    }
    private static void worldProfile(SpellSurfaces.Writer out,Vec3 feet,float time,float fade,double scale,double width,double tall,double field,float profile,int mask,int tint){
        Vec3 center=feet.add(0,1.05*scale,0);
        Vec3 toward=center.scale(-1).normalize();
        if(toward.lengthSqr()<.001)toward=new Vec3(0,0,1);
        Vec3 horizontal=new Vec3(toward.x,0,toward.z).normalize();
        if(horizontal.lengthSqr()<.001)horizontal=new Vec3(0,0,1);
        Vec3 right=UP.cross(horizontal).normalize();
        double steep=smooth(Math.sin(Math.toRadians(35)),Math.sin(Math.toRadians(75)),Math.abs(toward.y));
        double reveal=smooth(0,12,time+2);
        double growth=.55+.45*reveal;

        // Fixed world-up: rotating the camera vertically no longer lifts the aura
        // above the head. Minimal depth separation, not a rear backdrop.
        double half=width*scale*growth, height=tall*scale*growth;
        Vec3 bottom=feet.subtract(horizontal.scale(.08*scale)).add(0,.025*scale,0);
        Vec3 top=bottom.add(0,height,0);
        double spriteWeight=1-steep;
        boolean ssj=profile==8;
        if((mask&1)!=0&&spriteWeight>.015){
            out.pickPrimitive(Renderer.NATIVE_AURA_SILHOUETTE);
            int color=(alpha(fade*spriteWeight*reveal)&0xff000000)|tint;
            // SSJ uses a complete rectangular UV domain: its own shader cuts
            // the open center, serrated rim and uneven tongues. A second mesh
            // taper would compress the upper flames and hide the silhouette.
            quad(out,bottom.subtract(right.scale(half)),bottom.add(right.scale(half)),
                    top.add(right.scale(half)),top.subtract(right.scale(half)),color,profile);
        }

        // The field follows feet (including in flight), not an arbitrary ground
        // position. Normal world depth testing clips it against solid terrain.
        double radius=field*scale*growth;
        Vec3 floor=feet.add(0,.045*scale,0);
        Vec3 x=new Vec3(radius,0,0),z=new Vec3(0,0,radius);
        if((mask&2)!=0){out.pickPrimitive(Renderer.NATIVE_AURA_FIELD);quad(out,floor.subtract(x).subtract(z),floor.add(x).subtract(z),
                floor.add(x).add(z),floor.subtract(x).add(z),
                (alpha(fade*reveal*(.13+.72*steep))&0xff000000)|tint,profile+2);}

        // Independent 3D tapered currents provide true depth at high and low
        // viewing angles. No closed cylinder or whole-body transparent shell.
        if((mask&4)==0)return;
        out.pickPrimitive(Renderer.NATIVE_AURA_CURRENTS);
        boolean distant=center.lengthSqr()>36*36;
        int count=distant?5:8,rows=distant?12:20;
        for(int i=0;i<count;i++){
            double seed=i*2.399963,phase=time*.13+seed;
            double baseAngle=seed+time*.018;
            double length=ssj?height*(.51+.43*(.5+.5*Math.sin(seed*1.73+phase*.37))):
                    scale*(1.52+.65*(.5+.5*Math.sin(phase)))*tall/3.18;
            for(int j=0;j<rows;j++)for(int k=0;k<4;k++){
                double t=(j+(k>=2?1:0))/(double)rows;
                boolean positive=k==1||k==2;
                double a=ssj?baseAngle+.17*t+.10*Math.sin(t*5+phase):baseAngle+.50*t+.21*Math.sin(t*6+phase);
                Vec3 radial=new Vec3(Math.cos(a),0,Math.sin(a));
                Vec3 tangent=new Vec3(-Math.sin(a),0,Math.cos(a));
                double r=ssj?half*(.34+.26*Math.sin(Math.PI*t*.88)+.15*t+.035*Math.sin(phase+t*6)):
                        scale*(.39+.36*Math.sin(t*Math.PI)*Math.pow(1-t,.28)+.065*Math.sin(phase+t*5))*width/1.10;
                double w=ssj?scale*(.09+.09*steep)*Math.pow(Math.max(0,1-t),.9)*smooth(0,.12,t):
                        scale*(.065+.085*steep)*Math.pow(Math.sin(Math.PI*t),.65);
                Vec3 p=feet.add(radial.scale(r)).add(0,.06*scale+length*t*(ssj?1:growth),0)
                        .add(tangent.scale(positive?w:-w));
                out.vertex(p,(alpha(fade*reveal*(ssj?.10+.69*steep:.22+.62*steep))&0xff000000)|tint,profile+(positive?5:4),(float)t);
            }
        }
    }

    static void body(PoseStack stack,SubmitNodeCollector collector,PlayerModel model,float strength) {
        // Arms already have the accepted forearm effect. Add only subtle
        // head/torso/leg accents to connect the main flame to the actual model.
        part(stack,collector,model.head,strength*.38f,.023);
        part(stack,collector,model.body,strength*.42f,.025);
        part(stack,collector,model.rightLeg,strength*.30f,.022);
        part(stack,collector,model.leftLeg,strength*.30f,.022);
    }

    private static void part(PoseStack stack,SubmitNodeCollector collector,ModelPart part,float strength,double margin) {
        var cube=part.getRandomCube(CUBE);
        double x0=cube.minX/16d-margin,x1=cube.maxX/16d+margin;
        double y0=cube.minY/16d-margin,y1=cube.maxY/16d+margin;
        double z0=cube.minZ/16d-margin,z1=cube.maxZ/16d+margin;
        Vec3 a=new Vec3(x0,y0,z0),b=new Vec3(x1,y0,z0);
        Vec3 c=new Vec3(x1,y1,z0),d=new Vec3(x0,y1,z0);
        Vec3 e=new Vec3(x0,y0,z1),f=new Vec3(x1,y0,z1);
        Vec3 g=new Vec3(x1,y1,z1),h=new Vec3(x0,y1,z1);
        int tint=alpha(strength);
        stack.pushPose();
        part.translateAndRotate(stack);
        SpellGeometry.submit(collector,stack,PortalMaterials.ROSE_FLAME,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0);
            quad(out,a,b,c,d,tint,6);quad(out,f,e,h,g,tint,6);
            quad(out,e,a,d,h,tint,6);quad(out,b,f,g,c,tint,6);
            quad(out,e,f,b,a,tint,6);quad(out,d,c,g,h,tint,6);
        });
        stack.popPose();
    }
}
