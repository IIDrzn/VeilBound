package dev.maxmod.client;

import java.util.HashMap;
import java.util.Map;
import dev.maxmod.MagicNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Deform the existing player parts, not extra limb geometry. Vanilla slim/classic
 * cubes, skin UVs and the outer clothing retain their original geometry. */
public final class RubberLimbVisuals {
    private RubberLimbVisuals(){}
    private record Stretch(Vec3 target,int gear,int kind,long start,int hold){}
    private static final Map<Integer,Stretch> ACTIVE=new HashMap<>();
    static int lifetime(int gear){return gear==2?7:gear==3?16:gear==4?13:11;}
    private static int contact(int gear){return gear==2?2:gear==3?6:4;}
    private static float smooth(float t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
    static void receive(MagicNetwork.Visual v,long now){
        int code=Math.round(v.scale()),gear=Math.clamp(code/100,1,4),kind=code%100/10;
        // units digit = sustained Rocket grasp marker; kind 4 = rebound's leg.
        int hold=code%10==1?18:0;
        ACTIVE.put(v.source(),new Stretch(v.end(),gear,kind,now,hold));
    }
    static void clear(){ACTIVE.clear();}
    private static void copy(ModelPart to,ModelPart from){
        to.x=from.x;to.y=from.y;to.z=from.z;
        to.xRot=from.xRot;to.yRot=from.yRot;to.zRot=from.zRot;
        to.xScale=from.xScale;to.yScale=from.yScale;to.zScale=from.zScale;
    }
    private static void scale(ModelPart part,float width,float depth){
        part.xScale*=width;part.zScale*=depth;
    }
    public static void apply(PlayerModel model,AvatarRenderState state){
        var game=Minecraft.getInstance();
        if(game.level==null||state.isSpectator||!(game.level.getEntity(state.id) instanceof Player player))return;
        int gear=MagicClient.gumGear(state.id);
        Stretch s=ACTIVE.get(state.id);float amount=0;
        if(s!=null){
            float age=game.level.getGameTime()-s.start()+state.partialTick;
            int hit=contact(s.gear()),length=lifetime(s.gear())+s.hold();
            if(age>=length||age<0){ACTIVE.remove(state.id);s=null;}
            else amount=age<=hit?smooth(age/hit):age<=hit+s.hold()?1:1-smooth((age-hit-s.hold())/(length-hit-s.hold()));
        }
        if(gear!=4&&(s==null||amount<.001))return;
        if(gear==4){
            scale(model.body,1.14f,1.16f);
            scale(model.rightArm,1.70f,1.70f);scale(model.leftArm,1.70f,1.70f);
            scale(model.rightLeg,1.20f,1.25f);scale(model.leftLeg,1.20f,1.25f);
            // Expand shoulder spacing, not just the silhouette.
            model.rightArm.x-=.8f;model.leftArm.x+=.8f;
            if(s==null&&player.onGround()&&!player.isUsingItem()&&MagicClient.pose(state.id)==null){
                float bob=(float)Math.sin(state.ageInTicks*.23f)*.05f;
                model.rightArm.zRot+=.23f+bob;model.leftArm.zRot-=.23f+bob;
                model.rightArm.xRot-=.18f;model.leftArm.xRot-=.18f;
            }
        }
        if(s!=null&&amount>.001){
            Vec3 feet=player.getPosition(state.partialTick);
            float yaw=state.bodyRot;
            Vec3 f=Vec3.directionFromRotation(0,yaw),r=new Vec3(-f.z,0,f.x);
            if(s.kind()==0||s.kind()==3)stretch(model.rightArm,feet,f,r,s.target(),amount,s.gear(),false,false,player.getScale());
            if(s.kind()==1||s.kind()==3)stretch(model.leftArm,feet,f,r,s.target(),amount,s.gear(),false,false,player.getScale());
            if(s.kind()==2||s.kind()==4){
                boolean left=s.kind()==4&&r.dot(s.target().subtract(feet))<0;
                stretch(left?model.leftLeg:model.rightLeg,feet,f,r,s.target(),amount,s.gear(),true,s.kind()==4,player.getScale());
            }
        }
        // These are actual vanilla overlay parts; matching full transforms
        // also keeps BendAttachments and all existing accessory anchors coherent.
        copy(model.jacket,model.body);copy(model.rightSleeve,model.rightArm);copy(model.leftSleeve,model.leftArm);
        copy(model.rightPants,model.rightLeg);copy(model.leftPants,model.leftLeg);
    }
    private static float blendAngle(float w,float a,float b){return a+(float)Math.atan2(Math.sin(b-a),Math.cos(b-a))*w;}
    private static void stretch(ModelPart part,Vec3 feet,Vec3 forward,Vec3 right,Vec3 target,float w,int gear,boolean leg,boolean rebound,double entityScale){
        double scale=Math.max(.1,entityScale);
        Vec3 root=feet.add(right.scale(-part.x/16d*scale)).add(forward.scale(-part.z/16d*scale)).add(0,(1.501-part.y/16d)*scale,0);
        Vec3 delta=target.subtract(root);
        // Rebound stretches the leg behind the moving body, never back to an
        // old world position after the player has traveled several blocks.
        if(rebound&&delta.length()>2.0*scale)delta=delta.normalize().scale(2.0*scale);
        double length=delta.length()/scale;
        if(length<.05)return;
        Vec3 n=delta.normalize();
        double x=-n.dot(right),y=-n.y,z=-n.dot(forward);
        float pitch=(float)Math.asin(Math.clamp(z,-1,1)),roll=(float)Math.atan2(-x,y);
        part.xRot=blendAngle(w,part.xRot,pitch);
        part.yRot=blendAngle(w,part.yRot,0);
        part.zRot=blendAngle(w,part.zRot,roll);
        float rest=leg?.75f:.625f;
        part.yScale*=Mth.lerp(w,1,Math.max(.65f,(float)(length/rest)));
        float bulk=gear==3?(leg?2.8f:3.1f):gear==4?1.30f:1;
        part.xScale*=Mth.lerp(w,1,bulk);part.zScale*=Mth.lerp(w,1,bulk);
    }
}
