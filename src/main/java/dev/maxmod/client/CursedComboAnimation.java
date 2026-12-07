package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.maxmod.FightingStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Independently authored full-body tracks for all three styles, sampled at render partial ticks.
 * Historical name retained to avoid breaking renderer integration. Angular data is in radians. */
public final class CursedComboAnimation {
    private CursedComboAnimation(){}
    private static float[] sample(FightingStyle style,int step,float progress){
        var clip=CombatAnimationLibrary.clip(style,step);
        float[] out=new float[18];int i=0;
        for(String bone:dev.maxmod.CombatClips.BONES){
            var a=clip.sample(bone,"rotation",progress);
            out[i++]=a[0]*Mth.DEG_TO_RAD;
            out[i++]=-a[1]*Mth.DEG_TO_RAD;
            out[i++]=-a[2]*Mth.DEG_TO_RAD;
        }
        return out;
    }
    private static void part(ModelPart limb,float[] v,int i,float side,float w){
        limb.xRot=Mth.lerp(w,limb.xRot,v[i]);
        limb.yRot=Mth.lerp(w,limb.yRot,v[i+1]*side);
        limb.zRot=Mth.lerp(w,limb.zRot,v[i+2]*side);
    }
    public static void apply(Player player,MagicClient.StylePose p,ModelPart body,ModelPart head,
            ModelPart right,ModelPart left,ModelPart rightLeg,ModelPart leftLeg){
        float[] v=sample(p.style(),p.step(),p.progress());
        float side=player.getMainArm()==HumanoidArm.RIGHT?1:-1,w=p.weight();
        ModelPart main=side>0?right:left,off=side>0?left:right;
        ModelPart lead=side>0?rightLeg:leftLeg,back=side>0?leftLeg:rightLeg;
        part(body,v,0,side,w);part(head,v,3,side,w*(p.style()==FightingStyle.GHOUL?.88f:.55f));
        part(main,v,6,side,w);part(off,v,9,side,w);
        part(lead,v,12,side,w);part(back,v,15,side,w);
    }
    public static void hand(PoseStack pose,MagicClient.StylePose p,boolean main,HumanoidArm arm,float scale){
        float[] v=sample(p.style(),p.step(),p.progress());
        int i=main?6:9;
        float side=arm==HumanoidArm.RIGHT?1:-1,w=p.weight()*scale;
        boolean active=p.style().kick(p.step())?false:
                p.style().sword()?main:p.style()==FightingStyle.GHOUL?p.step()>=2||main==(p.step()==0):main==(p.step()!=1);
        float thrust=active?Mth.clamp((-v[i]-.75f)*1.15f,0,1):0;
        float reach=p.style()==FightingStyle.GHOUL?.28f:.40f;
        if(p.style().sword()){
            if(!main)return;
            pose.translate(side*.30*w*Math.sin(v[i+1]*side),.08*w,-.28*w);
            pose.mulPose(Axis.YP.rotation(w*v[i+1]*side));
            pose.mulPose(Axis.ZP.rotation(w*v[i+2]*side));
            pose.mulPose(Axis.XP.rotation(w*(v[i]+1.45f)*.65f));
            return;
        }
        pose.translate(-side*.13*w,.15*w,-reach*w*thrust);
        if(p.style()==FightingStyle.GHOUL&&p.step()==3)pose.translate(0,-.14*w*thrust,0);
        pose.mulPose(Axis.YP.rotationDegrees(w*(v[i+1]*side*28)));
        pose.mulPose(Axis.XP.rotationDegrees(w*((v[i]+1)*32)));
        pose.mulPose(Axis.ZP.rotationDegrees(w*v[i+2]*side*30));
    }
    public static void root(PoseStack stack,MagicClient.StylePose p,HumanoidArm arm){
        var clip=CombatAnimationLibrary.clip(p.style(),p.step());
        float[] pos=clip.sample("body","position",p.progress()),rot=clip.sample("body","rotation",p.progress());
        float w=p.weight(),side=arm==HumanoidArm.RIGHT?1:-1;
        stack.translate(pos[0]/16f*w*side,pos[1]/16f*w,pos[2]/16f*w);
        // Keep the authored spin continuous even when approaching 360 degrees.
        stack.mulPose(Axis.YP.rotationDegrees(Mth.wrapDegrees(rot[1])*w*side));
    }
    static void trail(PoseStack stack,SubmitNodeCollector collector,ModelPart limb,MagicClient.StylePose p,boolean kick){
        trail(stack,collector,limb,p,kick,true);
    }
    private static void trail(PoseStack stack,SubmitNodeCollector collector,ModelPart limb,MagicClient.StylePose p,boolean kick,boolean meshBend){
        if(dev.maxmod.CombatClips.get(p.style(),p.step()).route().equals("pursuit"))return;
        float t=p.progress(),w=p.weight()*Mth.sin(Mth.PI*Mth.clamp((t-.08f)/.66f,0,1));
        if(w<.005f)return;
        stack.pushPose();limb.translateAndRotate(stack);
        if(meshBend&&CombatAnimationLibrary.heldBendEnabled(limb)){
            float angle=BendAttachments.actualAngle(limb);
            stack.translate(0,kick?.375:.25,0);
            stack.mulPose(Axis.XP.rotation(angle));
            stack.translate(0,kick?-.375:-.25,0);
        }
        stack.translate(0,kick?(p.step()==2?.30:.63):.57,0);
        SpellGeometry.submit(collector,stack,SpellSurfaces.WHITE.layer,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,t);
            boolean ghoul=p.style()==FightingStyle.GHOUL,unarmed=p.style()==FightingStyle.UNARMED;
            double radius=(kick?.19:.14)*(p.style().finalStep(p.step())?1.28:1);
            double length=(kick?.54:.36)*(p.style().finalStep(p.step())?1.45:1);
            int ribbons=unarmed?2:4;
            for(int ribbon=0;ribbon<ribbons;ribbon++){
                double phase=ribbon*Math.TAU/ribbons+t*9;
                for(int j=0;j<11;j++){
                    double a=j/11.0,b=(j+1)/11.0;
                    Vec3 from=trailPoint(a,phase,radius,length),to=trailPoint(b,phase,radius,length);
                    double width=.043*(1-a)*w,tip=.043*(1-b)*w;
                    Vec3 normal=new Vec3(Math.cos(phase+a*4),0,Math.sin(phase+a*4));
                    if(!unarmed)quad(out,from,to,normal,width,tip,tint(ghoul?0x210710:0x070e20,w*.82f));
                    quad(out,from,to,normal,width*(unarmed?.65:.32),tip*(unarmed?.65:.32),
                            tint(ghoul?0xff547c:unarmed?0xddeeff:0x61c9ff,w*(unarmed?.55f:.94f)));
                }
            }
        });stack.popPose();
    }
    static void swordTrail(PoseStack stack,SubmitNodeCollector collector,ModelPart arm,MagicClient.StylePose p){
        if(dev.maxmod.CombatClips.get(p.style(),p.step()).route().equals("pursuit"))return;
        float t=p.progress(),hit=CombatAnimationLibrary.clip(p.style(),p.step()).hit();
        float w=p.weight()*Mth.sin(Mth.PI*Mth.clamp((t-hit+.12f)/.34f,0,1));
        if(w<.01f)return;
        stack.pushPose();arm.translateAndRotate(stack);
        stack.translate(0,.25,0);stack.mulPose(Axis.XP.rotation(BendAttachments.actualAngle(arm)));
        stack.translate(0,.32,0);
        SpellGeometry.submit(collector,stack,SpellSurfaces.WHITE.layer,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,t);
            for(int i=0;i<18;i++){
                double u=i/18.0,v=(i+1)/18.0,a=-1.65+u*3.3,b=-1.65+v*3.3;
                double r=.85+.48*t;
                Vec3 from=new Vec3(Math.sin(a)*r,.02+Math.cos(a)*r,-.10);
                Vec3 to=new Vec3(Math.sin(b)*r,.02+Math.cos(b)*r,-.10);
                double width=.085*Math.sin(Math.PI*u)*w,tip=.085*Math.sin(Math.PI*v)*w;
                Vec3 n=new Vec3(Math.sin(a),Math.cos(a),0);
                quad(out,from,to,n,width,tip,tint(0xb2d9ff,w*.75f));
                quad(out,from,to,n,width*.25,tip*.25,tint(0xffedbd,w*.95f));
            }
        });stack.popPose();
    }
    public static void firstPersonTrail(PoseStack stack,SubmitNodeCollector collector,ModelPart arm){
        var game=Minecraft.getInstance();if(game.player==null||game.level==null)return;
        float partial=game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var p=MagicClient.stylePose(game.player.getId(),partial);
        if(p==null||p.style().kick(p.step())
                ||MagicClient.pose(game.player.getId())!=null||MagicClient.dodge(game.player.getId(),partial)!=0
                ||MagicClient.clashPose(game.player.getId())!=null||!game.player.getMainHandItem().isEmpty()
                ||!game.player.getOffhandItem().isEmpty())return;
        boolean right=arm.x<0;
        boolean main=right==(game.player.getMainArm()==HumanoidArm.RIGHT);
        if(p.style()==FightingStyle.GHOUL&&p.step()>=2||main==mainLimb(p))trail(stack,collector,arm,p,false,false);
    }
    static boolean mainLimb(MagicClient.StylePose p){
        return CombatAnimationLibrary.clip(p.style(),p.step()).primary();
    }
    /** A temporal sweep sampled from the actual authored joint track (not a spinning billboard).
     * The parent renderer has already applied visual root motion. The pivot is the current model part. */
    static void sweep(PoseStack stack,SubmitNodeCollector collector,ModelPart limb,MagicClient.StylePose p,
            boolean rightMain,boolean primary,boolean leg){
        float t=p.progress();
        float w=p.weight()*Mth.sin(Mth.PI*Mth.clamp((t-.08f)/.72f,0,1));
        if(w<.015f)return;
        int channel=leg?(primary?12:15):(primary?6:9);
        float sign=rightMain?1:-1;
        Vec3 pivot=new Vec3(limb.x/16.0,limb.y/16.0,limb.z/16.0);
        double length=leg?(p.step()==2?.34:.66):.58;
        boolean ghoul=p.style()==FightingStyle.GHOUL,unarmed=p.style()==FightingStyle.UNARMED;
        int dark=ghoul?0x320713:0x101f42,bright=ghoul?0xff5d81:unarmed?0xf0f7ff:0x79d8ff;
        // Keep the afterimage short and deterministic at every FPS.
        int n=14;Vec3[] pts=new Vec3[n+1];
        for(int i=0;i<=n;i++){
            float phase=Math.max(0,t-.25f*i/n);
            pts[i]=endpoint(sample(p.style(),p.step(),phase),channel,sign,pivot,length);
        }
        SpellGeometry.submit(collector,stack,SpellSurfaces.WHITE.layer,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,t);
            for(int i=0;i<n;i++){
                Vec3 a=pts[i],b=pts[i+1],tangent=b.subtract(a);
                if(tangent.lengthSqr()<1e-8)continue;
                Vec3 normal=tangent.cross(a.subtract(pivot)).normalize();
                if(normal.lengthSqr()<.001)normal=new Vec3(0,1,0);
                float fade=w*(1-i/(float)n);
                double width=(unarmed?.034:ghoul?.085:.071)*fade;
                if(!unarmed)quad(out,a,b,normal,width,width*.86,tint(dark,fade*.75f));
                quad(out,a,b,normal,width*(unarmed?1:.36),width*.30,tint(bright,fade*.9f));
                if(!unarmed&&i%3==0){
                    Vec3 offset=a.subtract(pivot).normalize().scale(.055);
                    quad(out,a.add(offset),b.add(offset),normal,width*.17,0,tint(0xf9efff,fade*.65f));
                }
            }
        });
    }
    private static Vec3 endpoint(float[] v,int i,float sign,Vec3 pivot,double length){
        double xrot=v[i],yrot=v[i+1]*sign,zrot=v[i+2]*sign;
        double y=length*Math.cos(xrot),z=length*Math.sin(xrot);
        double x=z*Math.sin(yrot);z*=Math.cos(yrot);
        return pivot.add(x*Math.cos(zrot)-y*Math.sin(zrot),x*Math.sin(zrot)+y*Math.cos(zrot),z);
    }
    private static Vec3 trailPoint(double t,double phase,double r,double length){
        double a=phase+t*4.0,rad=r*(1+.58*t);
        return new Vec3(Math.cos(a)*rad,-length*t,Math.sin(a)*rad-.15*t*t);
    }
    private static int tint(int rgb,float a){return (Math.clamp((int)(a*255),0,255)<<24)|rgb;}
    private static void quad(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 normal,double w,double v,int color){
        out.vertex(a.subtract(normal.scale(w)),color);out.vertex(a.add(normal.scale(w)),color);
        out.vertex(b.add(normal.scale(v)),color);out.vertex(b.subtract(normal.scale(v)),color);
    }
}
