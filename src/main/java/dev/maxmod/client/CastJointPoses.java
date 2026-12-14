package dev.maxmod.client;
import dev.maxmod.KiChargePose;
import dev.maxmod.LimbArticulation;
import dev.maxmod.MagicNetwork;
import dev.maxmod.Spell;
import dev.maxmod.client.veilfx.VeilFxPhaseProjects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraft.util.Mth;
/** Two-segment arm targeting with a chosen outward elbow pole. */
final class CastJointPoses{
    private CastJointPoses(){}
    private static float ease(float x){x=Math.clamp(x,0,1);return x*x*(3-2*x);}
    static void apply(PlayerModel m,AvatarRenderState state,Player p,MagicClient.Pose pose,VeilFxPhaseProjects.Draft studio){
        float age=studio==null?Minecraft.getInstance().level.getGameTime()-pose.start()+state.partialTick:studio.age();
        if(age<0)return;
        boolean main=p.getMainArm()==HumanoidArm.RIGHT;
        boolean slim=p instanceof net.minecraft.client.player.AbstractClientPlayer a&&a.getSkin().model().name().equalsIgnoreCase("SLIM");
        boolean release=pose.phase()==MagicNetwork.CastPhase.RELEASE,charge=pose.phase()==MagicNetwork.CastPhase.CHARGE;
        float in=ease(age/6f),w=release?1-ease((age-7)/12f):in;
        switch(pose.spell()){
            case SHRINE_DOMAIN -> {
                if(!charge&&!release&&pose.phase()!=MagicNetwork.CastPhase.START)return;
                boolean incomplete=MagicClient.heian(state.id)>=2||studio!=null&&VeilFxPhaseProjects.heianRig(studio.phase());
                w=release?1-ease((age-5)/10f):in;
                for(boolean right:new boolean[]{true,false}){
                    if(incomplete&&right!=main)continue;
                    double x=(right?-1:1)*(incomplete?.085:.125);
                    reach(m,right,slim,new Vec3(x,.20,-.43),new Vec3(right?-1:1,.9,.25),w);
                }
                m.head.xRot=Mth.lerp(w,m.head.xRot,.07f);
                m.body.xRot=Mth.lerp(w,m.body.xRot,.025f);
            }
            case ULTRA_INSTINCT -> {
                float nod=ease(age/3f)*(1-ease((age-9)/9f));
                m.head.xRot=Mth.lerp(nod,m.head.xRot,.38f);
            }
            case SUPER_SAIYAN,LEGENDARY_SUPER_SAIYAN,SUPER_SAIYAN_ROSE -> {
                int duration=switch(pose.spell()){case LEGENDARY_SUPER_SAIYAN->75;case SUPER_SAIYAN_ROSE->32;default->Spell.SAIYAN_WINDUP;};
                if(studio!=null)duration=studio.phase().duration;
                float progress=charge?Math.clamp(age/Math.max(1,duration),0,1):1;
                if(!charge)w=1-ease(age/16f);
                float gather=ease(progress/.25f),burst=ease((progress-.72f)/.28f),tension=gather*(1-burst),pulse=(float)Math.sin(age*.75)*.018f*tension;
                m.body.xRot=Mth.lerp(w,m.body.xRot,.25f*tension-.07f*burst);
                m.head.xRot=Mth.lerp(w,m.head.xRot,.29f*tension-.10f*burst);
                for(boolean right:new boolean[]{true,false}){
                    double side=right?-1:1;
                    reach(m,right,slim,new Vec3(side*(.32+.29*burst),.66-.18*tension+pulse,-.16-.19*tension+.10*burst),new Vec3(side,.5,.9),w);
                }
            }
            case KAMEHAMEHA,KAMEHAMEHA_QUICK,BLACK_KAMEHAMEHA -> {
                if(!charge&&!release&&pose.phase()!=MagicNetwork.CastPhase.START)return;
                double radius=pose.spell()==Spell.BLACK_KAMEHAMEHA?.8:studio==null?SpellVisuals.kiChargeRadius(state.id):studio.phase().duration<=24?.13+.15*age/studio.phase().duration:.16+.50*age/studio.phase().duration;
                for(boolean right:new boolean[]{true,false}){
                    Vec3 target=release?new Vec3(right?-.13:.13,.18,-.64):KiChargePose.kameHand(radius,p.getScale(),main,right);
                    reach(m,right,slim,target,new Vec3(right?-1:1,.65,.35),w);
                }
                m.body.yRot=Mth.lerp(w,m.body.yRot,release?0:main?-.12f:.12f);
            }
            case SPIRIT_BALL,DESTRUCTO_DISC,DESTRUCTO_DISC_QUICK -> {
                if(!charge&&!release&&pose.phase()!=MagicNetwork.CastPhase.START)return;
                for(boolean right:new boolean[]{true,false}){
                    if(pose.spell().destructoDisc()&&right!=main)continue;
                    Vec3 target=release?new Vec3(right?-.20:.20,.25,-.61):new Vec3(right?-.28:.28,-.43,-.11);
                    reach(m,right,slim,target,new Vec3(right?-1:1,.15,-.35),w);
                }
            }
            case SPECIAL_BEAM_CANNON -> reach(m,main,slim,release?new Vec3(main?-.19:.19,.12,-.63):new Vec3(main?-.21:.21,-.24,-.36),new Vec3(main?-1:1,.4,.5),w);
            case FINAL_EXPLOSION -> {
                for(boolean right:new boolean[]{true,false}){
                    double side=right?-1:1;
                    reach(m,right,slim,release?new Vec3(side*.81,.14,-.05):new Vec3(side*.29,.49,-.24),new Vec3(side,.6,.5),w);
                }
                m.body.xRot=Mth.lerp(w,m.body.xRot,release?0:.20f*in);
            }
            default -> {}
        }
    }
    private static void reach(PlayerModel m,boolean right,boolean slim,Vec3 target,Vec3 pole,float w){
        if(w<=.001f)return;
        ModelPart arm=right?m.rightArm:m.leftArm,sleeve=right?m.rightSleeve:m.leftSleeve;
        Vec3 origin=new Vec3(arm.x/16d,arm.y/16d,arm.z/16d),delta=target.subtract(origin);
        double upper=.30,lower=.325,dist=Math.clamp(delta.length(),.09,upper+lower-.004);
        Vec3 axis=delta.normalize();if(axis.lengthSqr()<.01)return;
        Vec3 side=pole.subtract(axis.scale(pole.dot(axis))).normalize();
        if(side.lengthSqr()<.01)side=new Vec3(right?-1:1,0,0).cross(axis).normalize();
        double along=(upper*upper-lower*lower+dist*dist)/(2*dist),height=Math.sqrt(Math.max(0,upper*upper-along*along));
        Vec3 elbow=axis.scale(along).add(side.scale(height)),u=elbow.normalize(),l=axis.scale(dist).subtract(elbow).normalize();
        Vec3 x=l.cross(u).normalize(),z=x.cross(u).normalize();if(x.lengthSqr()<.01||z.lengthSqr()<.01)return;
        double yaw=Math.asin(Math.clamp(-x.z,-1,1)),pitch=Math.atan2(u.z,z.z),roll=Math.atan2(x.y,x.x);
        arm.xRot=blend(arm.xRot,(float)pitch,w);arm.yRot=blend(arm.yRot,(float)yaw,w);arm.zRot=blend(arm.zRot,(float)roll,w);
        double flex=-Math.acos(Math.clamp(u.dot(l),-1,1))*w;
        ArticulatedLimbVisuals.arm(arm,sleeve,right,slim,new LimbArticulation(upper,upper+lower,0,flex));
    }
    private static float blend(float from,float to,float w){return from+(float)Math.atan2(Math.sin(to-from),Math.cos(to-from))*w;}
}
