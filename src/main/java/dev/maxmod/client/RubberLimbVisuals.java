package dev.maxmod.client;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.UnaryOperator;
import dev.maxmod.MagicNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Rubber pose controller. The native ModelPart compile hook owns skin and overlay geometry. */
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
    // Part transforms are shared anchors. The actual rubber skin and clothing
    // are emitted as closed procedural meshes, not Bendable Cuboids.
    record Profile(double y0,double y1,double center,double widthScale,double lengthScale,double depthScale,
                   boolean arm,boolean right,boolean slim,boolean body,boolean outer,boolean coated,int owner){
        Vec3 deform(Vec3 p){
            double span=y1-y0,t=(p.y-y0)/span,scale=Math.max(.85,lengthScale);
            // All dimensions are expressed here, once. The ModelPart carries only
            // translation and rotation. Keep the proximal cap anchored and preserve
            // the end sections, including the outer skin dilation beyond the caps.
            double distance;
            if(scale<=1)distance=(p.y-y0)*scale;
            else if(t<=.25)distance=span*t;
            else if(t>=.75)distance=span*(scale+t-1);
            else distance=span*(.25+(t-.25)*(2*scale-1));
            double taper=1-.22*Math.sin(Math.PI*Math.clamp(t,0,1))*Math.min(1,Math.max(0,scale-1)/3);
            return new Vec3(center+(p.x-center)*widthScale*taper,y0+distance,p.z*depthScale*taper);
        }
    }
    private static final Map<ModelPart,Profile> REPLACED=new WeakHashMap<>();
    static Profile profile(ModelPart p){return REPLACED.get(p);}
    static Profile profile(ModelPart p,int owner){
        Profile profile=REPLACED.get(p);return profile!=null&&profile.owner()==owner?profile:null;
    }
    static UnaryOperator<Vec3> mapping(ModelPart part,Vec3 offset){
        Profile p=profile(part);
        return p==null?null:point->p.deform(point.add(offset)).subtract(offset);
    }
    private static void restore(ModelPart p){
        Profile old=REPLACED.remove(p);
        if(old!=null){p.xScale=p.yScale=p.zScale=1f;}
    }
    public static void before(PlayerModel m){
        for(ModelPart p:new ModelPart[]{m.body,m.jacket,m.rightArm,m.leftArm,m.rightSleeve,m.leftSleeve,m.rightLeg,m.leftLeg,m.rightPants,m.leftPants})restore(p);
    }
    public static void restoreHand(ModelPart p){if(profile(p)!=null){restore(p);p.resetPose();}}
    private static void replacePart(ModelPart part,ModelPart outer,boolean arm,boolean right,boolean slim,boolean body,boolean coated,int owner){
        double y0=arm?-.125:0,y1=arm?.625:.75;
        double center=arm?(right?-1:1)*(slim?.03125:.0625):0;
        double width=part.xScale,length=part.yScale,depth=part.zScale;
        REPLACED.put(part,new Profile(y0,y1,center,width,length,depth,arm,right,slim,body,false,coated,owner));
        REPLACED.put(outer,new Profile(y0,y1,center,width,length,depth,arm,right,slim,body,true,coated,owner));
        // No skipDraw manipulation: vanilla visibility and skin layers are preserved.
        // The ModelPart compile hook replaces only the original cuboid vertices.
        // Never put a second scale on the pose stack or on an accessory anchor.
        part.xScale=part.yScale=part.zScale=1f;
        outer.xScale=outer.yScale=outer.zScale=1f;
    }
    static void clear(){ACTIVE.clear();for(ModelPart part:new java.util.ArrayList<>(REPLACED.keySet()))restore(part);}
    static boolean controls(int id){return MagicClient.gumGear(id)==4||ACTIVE.containsKey(id);}
    // Modern PlayerModel skin overlays are child parts, authored at zero
    // local transform. They inherit the limb transform during recursive rendering.
    // Copying the limb's pose to its child duplicates the translation and rotation.
    private static void resetOverlay(ModelPart outer){outer.resetPose();}
    private static void scale(ModelPart part,float width,float depth){
        part.xScale*=width;part.zScale*=depth;
    }
    public static void apply(PlayerModel model,AvatarRenderState state){
        var game=Minecraft.getInstance();
        if(game.level==null||state.isInvisible||state.isSpectator||state.isPassenger||state.isFallFlying||state.isVisuallySwimming||!(game.level.getEntity(state.id) instanceof net.minecraft.client.player.AbstractClientPlayer player))return;
        boolean slim=player.getSkin().model().name().equalsIgnoreCase("SLIM");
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
            // Keep native shoulder pivots; bulk is symmetric about each limb center.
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
            for(int i=0;i<4;i++){
                Stretch s=tracks[i];float w=weights[i];
                if(s==null||w<=.001f)continue;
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
        resetOverlay(model.jacket);resetOverlay(model.rightSleeve);resetOverlay(model.leftSleeve);
        resetOverlay(model.rightPants);resetOverlay(model.leftPants);
        if(gear==4)replacePart(model.body,model.jacket,false,false,slim,true,false,state.id);
        ModelPart[] limbs={model.rightArm,model.leftArm,model.rightLeg,model.leftLeg};
        ModelPart[] overlays={model.rightSleeve,model.leftSleeve,model.rightPants,model.leftPants};
        for(int i=0;i<4;i++)if(gear==4||weights[i]>.001f)replacePart(limbs[i],overlays[i],i<2,i%2==0,slim,false,gear==4,state.id);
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
        // The mesh now grows from its proximal cap, so moving the shoulder by
        // the stretch factor is both unnecessary and visibly incorrect.
        float proximal=leg?0:2;
        float desired=(float)Math.clamp((length*16+proximal)/12,.85,70);
        part.yScale=Mth.lerp(w,part.yScale,desired);
        // Inflate more gradually than extension; don't turn the whole arm
        // into an oversized plank. Skin/overlay dimensions and UVs stay native.
        float bulk=gear==3?(leg?1.9f:2.25f):gear==4?1.08f:1;
        float swell=smooth(w);
        part.xScale*=Mth.lerp(swell,1,bulk);part.zScale*=Mth.lerp(swell,1,bulk);
    }
}
