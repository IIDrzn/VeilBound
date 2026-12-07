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
    private static final float[] UBASE=f(.08,0,0, -.04,0,0, -.78,-.24,.13, -.88,.29,-.15, -.13,0,.04,.13,0,-.04);
    private static final Key[][] UNARMED={
        // Compact jab: light step, direct extension, quick recoil.
        {k(0,UBASE),k(.12,f(.13,.20,.03, -.04,-.17,0, -.66,.25,.18, -1.03,.32,-.12, -.25,0,.06,.21,0,-.05)),
         k(.25,f(.22,-.34,-.06, -.08,.28,.02, -1.61,-.10,.04, -.95,.39,-.14, -.36,-.04,.07,.34,.05,-.06)),
         k(.45,f(.13,-.20,-.03, -.04,.15,.01, -1.15,-.15,.12, -.96,.34,-.14, -.21,0,.05,.20,0,-.05)),
         k(.72,f(.08,0,0, -.04,0,0, -.81,-.24,.13, -.88,.29,-.15, -.13,0,.04,.13,0,-.04)),k(1,UBASE)},
        // Cross: shift weight to the opposite side, shoulder and hip counterturn.
        {k(0,UBASE),k(.15,f(.16,-.35,-.06, -.07,.27,.02, -1.10,-.28,.16, -.69,-.45,-.28, .24,-.08,.06,-.29,.06,-.08)),
         k(.32,f(.27,.49,.10, -.11,-.39,-.03, -1.00,-.42,.26, -1.73,.16,-.10, .39,.07,.08,-.41,-.06,-.10)),
         k(.52,f(.20,.32,.06, -.07,-.24,-.02, -.96,-.36,.18, -1.29,.22,-.13, .25,.03,.05,-.27,-.02,-.06)),
         k(.76,f(.09,.02,0, -.04,-.02,0, -.80,-.24,.13, -.91,.29,-.15, -.10,0,.04,.10,0,-.04)),k(1,UBASE)},
        // Rising finisher: compact crouch, rising silhouette and broad follow-through.
        {k(0,UBASE),k(.16,f(.34,.22,.06, -.18,-.18,-.03, -.54,.24,.25, -1.06,.39,-.16, -.42,0,.10,.45,0,-.07)),
         k(.33,f(-.13,-.39,-.10, .02,.32,.04, -2.18,-.18,.17, -.91,.40,-.26, -.30,-.05,.08,.43,.06,-.07)),
         k(.54,f(-.06,-.27,-.05, -.01,.21,.02, -1.88,-.12,.12, -.94,.35,-.19, -.21,0,.06,.26,0,-.05)),
         k(.79,f(.08,.02,0, -.04,-.02,0, -.85,-.24,.14, -.88,.29,-.15, -.14,0,.04,.14,0,-.04)),k(1,UBASE)}
    };
    private static final float[] GBASE=f(.31,0,-.025, -.22,0,.03, -.61,-.38,.40, -.78,.42,-.44, -.24,.04,.11,.24,-.04,-.11);
    private static final Key[][] GHOUL={
        // Feral swipe: low silhouette, broad asymmetric arm arc.
        {k(0,GBASE),k(.13,f(.38,.49,.15, -.28,-.38,-.07, -.49,.91,.72, -1.08,.39,-.43, -.38,.10,.18,.39,-.06,-.13)),
         k(.32,f(.43,-.78,-.20, -.28,.57,.10, -1.44,-.87,.21, -.55,.65,-.58, -.42,-.14,.16,.52,.13,-.18)),
         k(.49,f(.35,-.53,-.13, -.23,.39,.06, -1.20,-.61,.30, -.68,.53,-.45, -.32,-.08,.13,.36,.07,-.14)),
         k(.76,f(.31,-.05,-.025, -.22,.04,.03, -.64,-.40,.40, -.80,.42,-.44, -.24,.04,.11,.24,-.04,-.11)),k(1,GBASE)},
        // Reverse rake: opposite-handed rising diagonal and strong counterbalance.
        {k(0,GBASE),k(.15,f(.38,-.55,-.14, -.29,.42,.08, -1.08,-.44,.49, -.44,-.92,-.72, .38,-.12,.13,-.42,.09,-.17)),
         k(.34,f(.22,.82,.17, -.17,-.61,-.10, -.56,-.72,.62, -2.04,.79,-.22, .45,.15,.18,-.37,-.12,-.15)),
         k(.52,f(.25,.54,.10, -.18,-.40,-.06, -.70,-.57,.50, -1.56,.55,-.30, .29,.07,.14,-.28,-.05,-.12)),
         k(.76,f(.31,.05,-.02, -.22,-.04,.03, -.64,-.38,.40, -.84,.42,-.43, -.19,.04,.11,.19,-.04,-.11)),k(1,GBASE)},
        // Pounce: coiled stance into a short airborne-looking flourish, then land.
        {k(0,GBASE),k(.16,f(.66,.08,.06, -.43,-.07,-.02, .52,-.45,.65, .39,.52,-.67, -.63,.07,.18,.58,-.06,-.17)),
         k(.35,f(.49,-.08,-.06, -.32,.07,.03, -1.75,-.48,.35, -1.66,.47,-.38, -.75,-.08,.19,.72,.08,-.19)),
         k(.53,f(.62,.02,-.035, -.40,-.02,.02, -1.24,-.30,.25, -1.19,.32,-.27, -.49,.05,.14,.51,-.04,-.14)),
         k(.76,f(.36,0,-.02, -.25,0,.03, -.71,-.38,.40, -.82,.42,-.44, -.28,.04,.11,.28,-.04,-.11)),k(1,GBASE)},
        // Stylized bite finisher: head/torso lunge, braced arms, distinct recoil.
        {k(0,GBASE),k(.15,f(.21,-.12,.02, -.30,.10,-.04, -1.05,-.58,.60, -1.10,.58,-.63, -.31,.03,.14,.30,-.03,-.14)),
         k(.34,f(.75,.06,-.04, .25,-.05,.02, -1.38,-.67,.22, -1.41,.70,-.25, -.43,-.06,.14,.59,.07,-.13)),
         k(.51,f(.56,-.04,-.06, -.05,.04,.05, -1.03,-.45,.30, -1.08,.47,-.34, -.31,-.03,.12,.40,.04,-.12)),
         k(.78,f(.31,0,-.025, -.22,0,.03, -.65,-.38,.40, -.80,.42,-.44, -.24,.04,.11,.24,-.04,-.11)),k(1,GBASE)}
    };
    private static float ease(float x){x=Mth.clamp(x,0,1);return x*x*(3-2*x);}
    private static float[] sample(FightingStyle style,int step,float progress){
        Key[][] tracks=switch(style){case UNARMED->UNARMED;case CURSED_ENERGY->TRACKS;case GHOUL->GHOUL;};
        Key[] keys=tracks[Math.clamp(step,0,tracks.length-1)];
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
        float[] v=sample(p.style(),p.step(),p.progress());
        float side=player.getMainArm()==HumanoidArm.RIGHT?1:-1,w=p.weight();
        ModelPart main=side>0?right:left,off=side>0?left:right;
        ModelPart lead=side>0?rightLeg:leftLeg,back=side>0?leftLeg:rightLeg;
        part(body,v,0,side,w);part(head,v,3,side,w*(p.style()==FightingStyle.GHOUL?.88f:.55f));
        part(main,v,6,side,w);part(off,v,9,side,w);
        part(lead,v,12,side,w);part(back,v,15,side,w);
        // Modest chambering offsets add visible joint travel without altering hitboxes.
        float chamber=Mth.sin(Mth.PI*Mth.clamp((p.progress()-.10f)/.58f,0,1))*w;
        if(p.style()==FightingStyle.CURSED_ENERGY){
            if(p.step()==2){lead.y-=1.8f*chamber;lead.z-=1.25f*chamber;}
            if(p.step()==1||p.step()==3){back.y-=.8f*chamber;back.x-=side*.65f*chamber;}
            if(p.step()==0||p.step()==4){main.z-=1.25f*chamber;off.z+=.35f*chamber;}
        }else if(p.style()==FightingStyle.GHOUL){
            if(p.step()==2){body.y+=1.3f*chamber;head.y+=1.1f*chamber;main.z-=1.2f*chamber;off.z-=1.2f*chamber;}
            if(p.step()==3){head.z-=2.2f*chamber;head.y+=.7f*chamber;body.z-=.8f*chamber;}
        }else if(p.step()==2){main.z-=.9f*chamber;lead.y-=.45f*chamber;}
    }
    public static void hand(PoseStack pose,MagicClient.StylePose p,boolean main,HumanoidArm arm,float scale){
        float[] v=sample(p.style(),p.step(),p.progress());
        int i=main?6:9;
        float side=arm==HumanoidArm.RIGHT?1:-1,w=p.weight()*scale;
        boolean active=p.style().kick(p.step())?false:
                p.style()==FightingStyle.GHOUL?p.step()>=2||main==(p.step()==0):main==(p.step()!=1);
        float thrust=active?Mth.clamp((-v[i]-.75f)*1.15f,0,1):0;
        float reach=p.style()==FightingStyle.GHOUL?.28f:.40f;
        pose.translate(-side*.13*w,.15*w,-reach*w*thrust);
        if(p.style()==FightingStyle.GHOUL&&p.step()==3)pose.translate(0,-.14*w*thrust,0);
        pose.mulPose(Axis.YP.rotationDegrees(w*(v[i+1]*side*28)));
        pose.mulPose(Axis.XP.rotationDegrees(w*((v[i]+1)*32)));
        pose.mulPose(Axis.ZP.rotationDegrees(w*v[i+2]*side*30));
    }
    public static void root(PoseStack stack,MagicClient.StylePose p,HumanoidArm arm){
        float t=p.progress(),w=p.weight(),side=arm==HumanoidArm.RIGHT?1:-1;
        float rise=Mth.sin(Mth.PI*Mth.clamp((t-.08f)/.67f,0,1))*w;
        if(p.style()==FightingStyle.GHOUL){
            if(p.step()==2)stack.translate(0,.24*rise,0);
            if(p.step()==3)stack.translate(0,-.055*rise,0);
            return;
        }
        if(p.style()==FightingStyle.UNARMED){
            if(p.step()==2)stack.translate(0,.08*rise,0);
            return;
        }
        if(p.step()==2)stack.translate(0,.25*rise,0);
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
            boolean ghoul=p.style()==FightingStyle.GHOUL,unarmed=p.style()==FightingStyle.UNARMED;
            double radius=(kick?.19:.14)*(p.step()==p.style().steps()-1?1.28:1);
            double length=(kick?.54:.36)*(p.step()==p.style().steps()-1?1.45:1);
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
        if(p.style()==FightingStyle.GHOUL&&p.step()>=2||main==mainLimb(p))trail(stack,collector,arm,p,false);
    }
    static boolean mainLimb(MagicClient.StylePose p){
        if(p.style()==FightingStyle.CURSED_ENERGY)return !p.style().kick(p.step())||p.step()==2;
        return p.step()!=1;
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
