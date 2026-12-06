package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Authored full-body tracks, sampled at render partial ticks. All angular data is in radians. */
public final class CursedComboAnimation {
    private CursedComboAnimation(){}
    // body, head, main arm, off arm, main leg, off leg (pitch/yaw/roll each).
    // The shared base stance allows the recovery of each clip to flow into the next.
    private static final float[] BASE=f(.12,0,0, -.05,0,0, -1.03,-.26,.15, -1.18,.36,-.18, -.10,0,.04, .10,0,-.04);
    private static float[] f(double... v){float[] a=new float[v.length];for(int i=0;i<v.length;i++)a[i]=(float)v[i];return a;}
    private record Key(float time,float[] pose){}
    private static Key k(double t,float[] p){return new Key((float)t,p);}
    private static final Key[][] TRACKS={
        // Straight: wind-up, shoulder-driven extension, wrist recoil, settle.
        {k(0,BASE),k(.12,f(.17,.35,.08, -.06,-.30,-.03, -.74,.52,.26, -1.40,.31,-.12, -.28,.05,.08,.26,-.10,-.06)),
         k(.28,f(.32,-.60,-.12, -.12,.48,.04, -1.68,-.12,.04, -1.12,.58,-.28, -.42,-.10,.10,.46,.11,-.08)),
         k(.47,f(.27,-.43,-.08, -.10,.32,.03, -1.45,-.19,.10, -1.29,.40,-.22, -.30,-.05,.06,.30,.06,-.04)),
         k(.71,f(.12,.08,0, -.04,-.05,0, -.91,-.20,.13, -1.20,.31,-.19, -.13,0,.05,.14,0,-.05)),k(1,BASE)},
        // Off-side roundhouse: coil, leg sweep, retraction, planted recovery.
        {k(0,BASE),k(.14,f(.08,-.48,.12, -.04,.43,-.04, -1.35,-.35,.42, -.84,.28,-.42, .23,.30,.13, -.78,-.48,-.34)),
         k(.34,f(-.10,.95,.28, .04,-.66,-.12, -.62,-.80,.65, -1.55,.28,-.25, .30,-.35,.20, -1.43,.78,-.72)),
         k(.51,f(-.02,.62,.18, -.02,-.45,-.08, -.81,-.46,.37, -1.28,.36,-.33, .18,-.14,.13, -1.12,.37,-.46)),
         k(.75,f(.09,.08,.02, -.03,-.06,0, -1.00,-.30,.15, -1.20,.36,-.20, -.08,0,.06, -.38,.02,-.09)),k(1,BASE)},
        // Rising knee: compressed lift, opposing arms, compact chamber, controlled drop.
        {k(0,BASE),k(.14,f(.32,-.16,-.10, -.18,.15,.04, -1.32,-.40,.24, -.82,.44,-.20, -.50,-.13,.10,.33,.10,-.09)),
         k(.34,f(-.21,.25,-.15, .10,-.20,.05, -.74,-.28,.34, -1.65,.24,-.30, -1.70,.06,.13,.55,-.12,-.11)),
         k(.49,f(-.12,.16,-.08, .06,-.12,.03, -.88,-.25,.22, -1.43,.31,-.22, -1.36,.02,.09,.36,-.09,-.07)),
         k(.74,f(.15,0,0, -.07,0,0, -1.05,-.27,.16, -1.18,.36,-.18, -.48,0,.06,.15,0,-.05)),k(1,BASE)},
        // Spinning heel: compact coil, broad silhouette, extended sweep, grounded recovery.
        {k(0,BASE),k(.16,f(.12,-.52,.14, -.08,.44,-.06, -1.24,-.74,.37, -.72,.61,-.44, .24,.33,.12, -.55,-.28,-.21)),
         k(.32,f(-.12,.56,.32, .06,-.34,-.11, -.55,-.82,.77, -.79,.71,-.64, .38,-.34,.15, -1.37,.72,-.85)),
         k(.50,f(-.09,.41,.23, .04,-.26,-.08, -.86,-.46,.50, -1.20,.40,-.38, .21,-.17,.11, -1.25,.45,-.56)),
         k(.72,f(.14,-.07,.01, -.05,.06,0, -1.16,-.30,.17, -1.14,.36,-.20, -.08,.04,.06, -.38,-.02,-.10)),k(1,BASE)},
        // Reinforced finish: deepest anticipation, whole-body commitment, long follow-through.
        {k(0,BASE),k(.15,f(.28,.65,.11, -.16,-.50,-.04, -.52,.84,.37, -1.48,.36,-.24, -.38,.12,.15,.52,-.13,-.11)),
         k(.32,f(.42,-.79,-.16, -.14,.58,.06, -1.89,-.20,.12, -.90,.66,-.34, -.51,-.15,.14,.64,.18,-.09)),
         k(.49,f(.33,-.62,-.12, -.12,.48,.05, -1.70,-.31,.19, -1.11,.54,-.30, -.40,-.10,.12,.48,.10,-.06)),
         k(.73,f(.16,-.16,-.04, -.08,.14,.02, -1.20,-.33,.16, -1.20,.37,-.22, -.22,0,.06,.22,0,-.06)),k(1,BASE)}
    };
    private static float ease(float x){x=Mth.clamp(x,0,1);return x*x*(3-2*x);}
    private static float[] sample(int step,float progress){
        Key[] keys=TRACKS[Math.clamp(step,0,TRACKS.length-1)];
        int i=0;while(i+1<keys.length-1&&progress>keys[i+1].time())i++;
        Key a=keys[i],b=keys[i+1];
        float span=b.time()-a.time();
        float t=Mth.clamp((progress-a.time())/span,0,1),t2=t*t,t3=t2*t;
        float[] v=new float[18];
        for(int j=0;j<v.length;j++){
            float va=a.pose()[j],vb=b.pose()[j];
            // Monotone cubic Hermite: carry velocity across neighboring keys,
            // stop only at true extrema, and avoid angular overshoot.
            float d=(vb-va)/span;
            float prev=i==0?0:(va-keys[i-1].pose()[j])/(a.time()-keys[i-1].time());
            float next=i+2>=keys.length?0:(keys[i+2].pose()[j]-vb)/(keys[i+2].time()-b.time());
            float ma=tangent(prev,d)*span,mb=tangent(d,next)*span;
            v[j]=(2*t3-3*t2+1)*va+(t3-2*t2+t)*ma+(-2*t3+3*t2)*vb+(t3-t2)*mb;
        }
        return v;
    }
    private static float tangent(float a,float b){
        return a*b<=0?0:2*a*b/(a+b);
    }
    private static void part(ModelPart limb,float[] v,int i,float side,float w){
        limb.xRot=Mth.lerp(w,limb.xRot,v[i]);
        limb.yRot=Mth.lerp(w,limb.yRot,v[i+1]*side);
        limb.zRot=Mth.lerp(w,limb.zRot,v[i+2]*side);
    }
    public static void apply(Player player,MagicClient.StylePose p,ModelPart body,ModelPart head,
            ModelPart right,ModelPart left,ModelPart rightLeg,ModelPart leftLeg){
        float[] v=sample(p.step(),p.progress());
        float side=player.getMainArm()==HumanoidArm.RIGHT?1:-1,w=p.weight();
        ModelPart main=side>0?right:left,off=side>0?left:right;
        ModelPart lead=side>0?rightLeg:leftLeg,back=side>0?leftLeg:rightLeg;
        part(body,v,0,side,w);part(head,v,3,side,w*.55f);
        part(main,v,6,side,w);part(off,v,9,side,w);
        part(lead,v,12,side,w);part(back,v,15,side,w);
        // Modest chambering offsets add visible joint travel without altering hitboxes.
        float chamber=Mth.sin(Mth.PI*Mth.clamp((p.progress()-.10f)/.58f,0,1))*w;
        if(p.step()==2){lead.y-=1.8f*chamber;lead.z-=1.25f*chamber;}
        if(p.step()==1||p.step()==3){back.y-=.8f*chamber;back.x-=side*.65f*chamber;}
        if(p.step()==0||p.step()==4){main.z-=1.25f*chamber;off.z+=.35f*chamber;}
    }
    public static void hand(PoseStack pose,MagicClient.StylePose p,boolean main,HumanoidArm arm,float scale){
        float[] v=sample(p.step(),p.progress());
        int i=main?6:9;
        float side=arm==HumanoidArm.RIGHT?1:-1,w=p.weight()*scale;
        boolean punch=p.step()==0||p.step()==4;
        float thrust=punch&&main?Mth.clamp((-v[i]-.95f)*1.1f,0,1):0;
        pose.translate(-side*.13*w,.15*w,-.40*w*thrust);
        pose.mulPose(Axis.YP.rotationDegrees(w*(v[i+1]*side*28)));
        pose.mulPose(Axis.XP.rotationDegrees(w*((v[i]+1)*32)));
        pose.mulPose(Axis.ZP.rotationDegrees(w*v[i+2]*side*30));
    }
    public static void root(PoseStack stack,MagicClient.StylePose p,HumanoidArm arm){
        float t=p.progress(),w=p.weight(),side=arm==HumanoidArm.RIGHT?1:-1;
        float rise=Mth.sin(Mth.PI*Mth.clamp((t-.08f)/.67f,0,1))*w;
        if(p.step()==2)stack.translate(0,.20*rise,0);
        if(p.step()==3){
            // 360-degree visual-only turn; weight fades without an abrupt angle reset.
            float turn=ease((t-.10f)/.62f);
            float angle=w>=.999999f?turn*360f:Mth.wrapDegrees(turn*360f)*w;
            stack.mulPose(Axis.YP.rotationDegrees(side*angle));
            stack.translate(0,.10*rise,0);
        }
    }
    static void trail(PoseStack stack,SubmitNodeCollector collector,ModelPart limb,MagicClient.StylePose p,boolean kick){
        float t=p.progress(),w=p.weight()*Mth.sin(Mth.PI*Mth.clamp((t-.08f)/.66f,0,1));
        if(w<.005f)return;
        stack.pushPose();limb.translateAndRotate(stack);
        stack.translate(0,kick?(p.step()==2?.30:.63):.57,0);
        SpellGeometry.submit(collector,stack,SpellSurfaces.WHITE.layer,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,t);
            double radius=(kick?.17:.13)*(p.step()==4?1.28:1);
            double length=(kick?.42:.29)*(p.step()==4?1.45:1);
            for(int ribbon=0;ribbon<3;ribbon++){
                double phase=ribbon*Math.TAU/3+t*9;
                for(int j=0;j<11;j++){
                    double a=j/11.0,b=(j+1)/11.0;
                    Vec3 from=trailPoint(a,phase,radius,length),to=trailPoint(b,phase,radius,length);
                    double width=.043*(1-a)*w,tip=.043*(1-b)*w;
                    Vec3 normal=new Vec3(Math.cos(phase+a*4),0,Math.sin(phase+a*4));
                    quad(out,from,to,normal,width,tip,tint(0x070e20,w*.82f));
                    quad(out,from,to,normal,width*.32,tip*.32,tint(0x61c9ff,w*.94f));
                }
            }
        });stack.popPose();
    }
    public static void firstPersonTrail(PoseStack stack,SubmitNodeCollector collector,ModelPart arm){
        var game=Minecraft.getInstance();if(game.player==null||game.level==null)return;
        float partial=game.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        var p=MagicClient.stylePose(game.player.getId(),partial);
        if(p==null||p.style()!=dev.maxmod.FightingStyle.CURSED_ENERGY||p.style().kick(p.step())
                ||MagicClient.pose(game.player.getId())!=null||MagicClient.dodge(game.player.getId(),partial)!=0
                ||MagicClient.clashPose(game.player.getId())!=null||!game.player.getMainHandItem().isEmpty()
                ||!game.player.getOffhandItem().isEmpty())return;
        boolean right=arm.x<0;
        if(right!=(game.player.getMainArm()==HumanoidArm.RIGHT))return;
        trail(stack,collector,arm,p,false);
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
