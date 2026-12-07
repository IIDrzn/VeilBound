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

/** Final native player pose: one skin part and its matching overlay per limb.
 * Rubber owns the active limb's bend while stretching; other joints keep their
 * ordinary animation. Each limb has its own recovery, including Gatling pulses. */
public final class RubberLimbVisuals {
    private RubberLimbVisuals(){}
    private record Stretch(Vec3 target,Vec3 direction,int gear,long start,int hold,boolean rebound,long releaseAt,float releaseWeight){}
    private static final Map<Integer,Stretch[]> ACTIVE=new HashMap<>();
    static int lifetime(int gear){return gear==2?8:gear==3?16:gear==4?13:11;}
    private static int contact(int gear){return gear==2?2:gear==3?6:4;}
    private static float smooth(float t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
    private static float amount(Stretch s,float age){
        int hit=contact(s.gear()),length=lifetime(s.gear())+s.hold();
        if(s.releaseAt()>=0)return s.releaseWeight()*(1-smooth((age-(s.releaseAt()-s.start()))/5f));
        if(age<0||age>=length)return 0;
        return age<=hit?smooth(age/hit):age<=hit+s.hold()?1:1-smooth((age-hit-s.hold())/(length-hit-s.hold()));
    }
    static void receive(MagicNetwork.Visual v,long now){
        int code=Math.round(v.scale()),gear=Math.clamp(code/100,1,4),kind=code%100/10;
        if(code%10==9){
            Stretch[] tracks=ACTIVE.get(v.source());if(tracks==null)return;
            for(int i=0;i<2;i++){
                Stretch old=tracks[i];if(old==null||old.hold()==0||old.releaseAt()>=0)continue;
                tracks[i]=new Stretch(old.target(),old.direction(),old.gear(),old.start(),old.hold(),old.rebound(),now,amount(old,now-old.start()));
            }
            return;
        }
        int hold=code%10==1?24:0;
        Stretch[] tracks=ACTIVE.computeIfAbsent(v.source(),id->new Stretch[4]);
        Vec3 direction=v.end().subtract(v.start()).normalize();
        Stretch s=new Stretch(v.end(),direction,gear,now,hold,kind==4,-1,0);
        switch(kind){
            case 0 -> tracks[0]=s;
            case 1 -> tracks[1]=s;
            case 2 -> tracks[2]=s;
            case 3 -> {tracks[0]=s;tracks[1]=s;}
            case 4 -> {
                // Choose a single leg once; don't change sides as the body moves.
                var level=Minecraft.getInstance().level;
                if(level!=null&&level.getEntity(v.source()) instanceof Player p){
                    Vec3 f=Vec3.directionFromRotation(0,p.getYRot()),r=new Vec3(-f.z,0,f.x);
                    tracks[r.dot(direction)<0?3:2]=s;
                }else tracks[2]=s;
            }
            default -> {}
        }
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
    private static void straighten(ModelPart skin,ModelPart outer){
        // Do not combine nonuniform extension with a split, bent native cuboid.
        // Both cubes and accessory mappings must read the same neutral bend.
        if(BendAttachments.nativeBendAvailable()){
            BendAttachments.apply(skin,0f);
            BendAttachments.apply(outer,0f);
        }
    }
    public static void apply(PlayerModel model,AvatarRenderState state){
        var game=Minecraft.getInstance();
        if(game.level==null||state.isSpectator||!(game.level.getEntity(state.id) instanceof Player player))return;
        int gear=MagicClient.gumGear(state.id);
        Stretch[] tracks=ACTIVE.get(state.id);
        float[] weights=new float[4];boolean active=false;
        if(tracks!=null){
            for(int i=0;i<4;i++){
                Stretch s=tracks[i];if(s==null)continue;
                float age=game.level.getGameTime()-s.start()+state.partialTick;
                if((s.releaseAt()>=0?game.level.getGameTime()-s.releaseAt()+state.partialTick>=5:age>=lifetime(s.gear())+s.hold())||age<0||s.gear()!=gear){tracks[i]=null;continue;}
                weights[i]=amount(s,age);active=true;
            }
            if(!active)ACTIVE.remove(state.id);
        }
        if(gear!=4&&!active)return;
        if(gear==4){
            scale(model.body,1.14f,1.16f);
            scale(model.rightArm,1.55f,1.55f);scale(model.leftArm,1.55f,1.55f);
            scale(model.rightLeg,1.14f,1.18f);scale(model.leftLeg,1.14f,1.18f);
            model.rightArm.x-=.55f;model.leftArm.x+=.55f;
            // Keep the coating and its underlying geometry on the same rigid joint.
            straighten(model.rightArm,model.rightSleeve);straighten(model.leftArm,model.leftSleeve);
            straighten(model.rightLeg,model.rightPants);straighten(model.leftLeg,model.leftPants);
            straighten(model.body,model.jacket);
            if(!active&&player.onGround()&&!player.isUsingItem()&&MagicClient.pose(state.id)==null){
                float bob=(float)Math.sin(state.ageInTicks*.23f)*.05f;
                model.rightArm.zRot+=.20f+bob;model.leftArm.zRot-=.20f+bob;
                model.rightArm.xRot-=.14f;model.leftArm.xRot-=.14f;
            }
        }
        if(active){
            Vec3 feet=player.getPosition(state.partialTick);
            Vec3 f=Vec3.directionFromRotation(0,state.bodyRot),r=new Vec3(-f.z,0,f.x);
            ModelPart[] limbs={model.rightArm,model.leftArm,model.rightLeg,model.leftLeg};
            ModelPart[] overlays={model.rightSleeve,model.leftSleeve,model.rightPants,model.leftPants};
            for(int i=0;i<4;i++){
                Stretch s=tracks[i];float w=weights[i];
                if(s==null||w<=.001f)continue;
                straighten(limbs[i],overlays[i]);
                Vec3 target=s.target();
                if(s.rebound()){
                    // A moving dodge is a body-relative spring, not a grapple to
                    // an old world coordinate. Keep it local to the moving leg.
                    Vec3 behind=s.direction().multiply(1,0,1).normalize();
                    target=feet.add(behind.scale(.9)).add(0,.12,0);
                }else if(i<2&&tracks[0]==tracks[1]){
                    // Parallel palms meet the same area without overlapping.
                    target=target.add(r.scale(i==0?.13:-.13));
                }
                stretch(limbs[i],feet,f,r,target,w,s.gear(),i>=2,s.rebound(),player.getScale());
            }
        }
        copy(model.jacket,model.body);copy(model.rightSleeve,model.rightArm);copy(model.leftSleeve,model.leftArm);
        copy(model.rightPants,model.rightLeg);copy(model.leftPants,model.leftLeg);
    }
    private static float blendAngle(float w,float a,float b){return a+(float)Math.atan2(Math.sin(b-a),Math.cos(b-a))*w;}
    private static void stretch(ModelPart part,Vec3 feet,Vec3 forward,Vec3 right,Vec3 target,float w,int gear,boolean leg,boolean rebound,double entityScale){
        double scale=Math.max(.1,entityScale);
        Vec3 root=feet.add(right.scale(-part.x/16d*scale)).add(forward.scale(-part.z/16d*scale)).add(0,(1.501-part.y/16d)*scale,0);
        Vec3 delta=target.subtract(root);
        if(rebound&&delta.length()>1.65*scale)delta=delta.normalize().scale(1.65*scale);
        double length=delta.length()/scale;
        if(length<.05||!Double.isFinite(length))return;
        Vec3 n=delta.normalize();
        double x=-n.dot(right),y=-n.y,z=-n.dot(forward);
        float pitch=(float)Math.atan2(z,Math.hypot(x,y)),roll=(float)Math.atan2(-x,y);
        part.xRot=blendAngle(w,part.xRot,pitch);
        part.yRot=blendAngle(w,part.yRot,0);
        part.zRot=blendAngle(w,part.zRot,roll);
        // Vanilla arm extends from -2 to +10 pixels about the shoulder.
        // Scaling around its pivot alone creates a long piece behind the
        // shoulder. Offset along the rotated axis so the proximal cap stays put.
        float proximal=leg?0:2;
        float oldScale=part.yScale;
        float desired=(float)Math.clamp((length*16+proximal)/12,.65,70);
        float newScale=Mth.lerp(w,oldScale,desired);
        part.yScale=newScale;
        float shift=proximal*(newScale-oldScale);
        double sx=Math.sin(part.xRot),cx=Math.cos(part.xRot);
        double sy=Math.sin(part.yRot),cy=Math.cos(part.yRot);
        double sz=Math.sin(part.zRot),cz=Math.cos(part.zRot);
        part.x+=(float)((cz*sy*sx-sz*cx)*shift);
        part.y+=(float)((sz*sy*sx+cz*cx)*shift);
        part.z+=(float)(cy*sx*shift);
        // Inflate more gradually than extension; don't turn the whole arm
        // into an oversized plank. Skin/overlay dimensions and UVs stay native.
        float bulk=gear==3?(leg?1.9f:2.25f):gear==4?1.12f:1;
        float swell=smooth(w);
        part.xScale*=Mth.lerp(swell,1,bulk);part.zScale*=Mth.lerp(swell,1,bulk);
    }
}
