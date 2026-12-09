package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.BankaiRelics;
import dev.maxmod.MaxMod;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class BankaiRelicLayer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private static final Map<Integer,Visual> FORMS=new HashMap<>();
    private static final Map<Integer,Action> ACTIONS=new HashMap<>();
    private static final Map<Integer,Long> SENBON_VISIBILITY=new HashMap<>();
    private static final net.minecraft.util.RandomSource CUBE=net.minecraft.util.RandomSource.create(0);
    private record Action(int mode,long start,int duration,Vec3 target,float parameter) {}
    public static void receive(BankaiRelics.Motion motion){
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        if(motion.ticks()<=0||motion.mode()<0){ACTIONS.remove(motion.entity());return;}
        ACTIONS.put(motion.entity(),new Action(motion.mode(),level.getGameTime(),motion.ticks(),motion.target(),motion.parameter()));
    }
    private static final net.minecraft.client.renderer.rendertype.RenderType SOLID=RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png"));
    private record Visual(BankaiRelics.Kind kind,long expires,long end,long total,boolean flying,double flightFrom,long flightChanged){
        double flightWeight(double now){return flightFrom+((flying?1:0)-flightFrom)*smooth((now-flightChanged)/8);}
    }
    private BankaiRelicLayer(AvatarRenderer<AbstractClientPlayer> renderer){super(renderer);}
    public static void receive(BankaiRelics.Form form){
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        if(form.kind()==BankaiRelics.Kind.SENBONZAKURA.ordinal()){
            if(form.ticks()<=0)SENBON_VISIBILITY.remove(form.entity());
            else SENBON_VISIBILITY.put(form.entity(),level.getGameTime()+Math.min(12,form.ticks()));
            return;
        }
        if(form.ticks()<=0||form.kind()<0||form.kind()>=BankaiRelics.Kind.values().length){FORMS.remove(form.entity());return;}
        long now=level.getGameTime();
        var kind=BankaiRelics.Kind.values()[form.kind()];
        var old=FORMS.get(form.entity());
        long total=old!=null&&old.kind()==kind?Math.max(old.total(),form.ticks()):form.ticks();
        boolean same=old!=null&&old.kind()==kind;
        boolean changed=!same||old.flying()!=form.flying();
        double from=changed?(same?old.flightWeight(now):0):old.flightFrom();
        long changedAt=changed?now:old.flightChanged();
        FORMS.put(form.entity(),new Visual(kind,now+Math.min(12,form.ticks()),now+form.ticks(),total,form.flying(),from,changedAt));
    }
    static void clear(){FORMS.clear();ACTIONS.clear();SENBON_VISIBILITY.clear();}
    static boolean active(int id){return current(id)!=null;}
    static int meleeMode(int id){
        var a=ACTIONS.get(id);var level=Minecraft.getInstance().level;
        return a!=null&&level!=null&&level.getGameTime()<a.start()+a.duration()?a.mode():-1;
    }
    static float meleeProgress(int id,float partial){
        var a=ACTIONS.get(id);var level=Minecraft.getInstance().level;
        return a==null||level==null?0:Math.clamp((level.getGameTime()-a.start()+partial)/Math.max(1f,a.duration()),0,1);
    }
    public static boolean hideBankaiItem(int id,net.minecraft.world.item.ItemStack item){
        var level=Minecraft.getInstance().level;
        if(level==null||!(item.getItem() instanceof dev.maxmod.BankaiMedallionItem medallion)||medallion.kind()==null)return false;
        long now=level.getGameTime();
        SENBON_VISIBILITY.values().removeIf(end->end<=now);
        var form=current(id);
        var action=ACTIONS.get(id);
        return (form!=null&&form.kind()==medallion.kind())
                ||(medallion.kind()==BankaiRelics.Kind.SENBONZAKURA&&SENBON_VISIBILITY.getOrDefault(id,0L)>now)
                ||(medallion.kind()==BankaiRelics.Kind.RAIKOBEN&&goldAction(action)&&now<action.start()+action.duration());
    }
    // Compatibility with the older, unregistered sword-bend hook.
    public static boolean hideRaikobenItem(int id,net.minecraft.world.item.ItemStack item){return hideBankaiItem(id,item);}
    private static boolean goldAction(Action action) {
        return action != null && (action.mode() == 3 || action.mode() == 5);
    }
    /** Animate the actual right arm; the manifestation inherits this pose. */
    public static boolean poseRaikoben(int id, float bodyYaw, float age,
                                       net.minecraft.client.model.geom.ModelPart arm) {
        var level = Minecraft.getInstance().level;
        Action action = ACTIONS.get(id);
        if (level == null || !goldAction(action) || !(level.getEntity(id) instanceof AbstractClientPlayer wearer)) return false;
        double elapsed = level.getGameTime() - action.start() + age - Math.floor(age);
        if (elapsed < 0 || elapsed >= action.duration()) return false;
        Vec3 forward = Vec3.directionFromRotation(0, bodyYaw);
        Vec3 left = new Vec3(0, 1, 0).cross(forward);
        Vec3 delta = action.target().subtract(wearer.position());
        // In the avatar model: +X is the wearer's left, +Y is down, -Z is forward.
        Vec3 aim = new Vec3(delta.dot(left) - arm.x / 16.0,
                1.50 - delta.y - arm.y / 16.0, -delta.dot(forward) - arm.z / 16.0);
        if (aim.lengthSqr() < .001) {
            Vec3 look = wearer.getViewVector((float)(age - Math.floor(age)));
            aim = new Vec3(look.dot(left), -look.y, -look.dot(forward));
        }
        double flat = Math.hypot(aim.x, aim.z);
        float pitch = (float)Math.atan2(-flat, aim.y);
        float yaw = flat < .001 ? 0 : (float)Math.atan2(-aim.x, -aim.z);
        // Manifest on the arm first, lift vertically second, then aim near release.
        double t=Math.clamp(elapsed/action.duration(),0,1);
        if(action.mode()==3){
            float lift=(float)smooth((t-.18)/.26);
            float aimBlend=(float)smooth((t-.63)/.25);
            float raised=net.minecraft.util.Mth.lerp(lift,-.15f,-2.88f);
            arm.xRot=net.minecraft.util.Mth.lerp(aimBlend,raised,pitch);
            arm.yRot=net.minecraft.util.Mth.lerp(aimBlend,0,yaw);
            arm.zRot=-.23f*(1-aimBlend);
        }else{
            float blend=(float)smooth((action.duration()-elapsed)/4.0);
            arm.xRot=net.minecraft.util.Mth.lerp(blend,arm.xRot,pitch);
            arm.yRot=net.minecraft.util.Mth.lerp(blend,arm.yRot,yaw);
            arm.zRot=net.minecraft.util.Mth.lerp(blend,arm.zRot,0);
        }
        return true;
    }
    private static Visual current(int id){
        var level=Minecraft.getInstance().level;if(level==null)return null;
        FORMS.values().removeIf(v->v.expires()<=level.getGameTime());return FORMS.get(id);
    }
    @SubscribeEvent public static void register(EntityRenderersEvent.AddLayers event){
        for(var skin:event.getSkins()){
            var renderer=event.getPlayerRenderer(skin);if(renderer!=null)renderer.addLayer(new BankaiRelicLayer(renderer));
        }
    }
    @Override public void submit(PoseStack stack,SubmitNodeCollector collector,int light,AvatarRenderState state,float yaw,float pitch){
        if(state.isInvisible||state.isSpectator)return;
        Visual form=current(state.id);
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        long tick=level.getGameTime();
        ACTIONS.values().removeIf(a->tick>=a.start()+a.duration());
        Action action=ACTIONS.get(state.id);
        if(form==null&&(action==null||(action.mode()!=3&&action.mode()!=5)))return;
        float age=state.ageInTicks;
        var model=getParentModel();
        if(form!=null&&form.kind()==BankaiRelics.Kind.HYORINMARU){
            stack.pushPose();model.body.translateAndRotate(stack);
            double fraction=Math.max(0,form.end()-tick)/(double)Math.max(1,form.total());
            double flight=form.flightWeight(tick+age-Math.floor(age));
            collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->ice(new SpellSurfaces.Writer(pose,vertices,0,light),age,fraction,flight));
            stack.popPose();
        }
        // The root is on the main hand which holds the actual medallion, not the torso.
        boolean gold = goldAction(action);
        var arm=gold || state.mainArm==net.minecraft.world.entity.HumanoidArm.RIGHT?model.rightArm:model.leftArm;
        var cube=arm.getRandomCube(CUBE);
        double hx=(cube.minX+cube.maxX)/32.0,hy=(cube.maxY-.5)/16.0,hz=(cube.minZ+cube.maxZ)/32.0;
        var rotation=new org.joml.Quaternionf().rotationZYX(arm.zRot,arm.yRot,arm.xRot);
        var local=new org.joml.Vector3f((float)hx,(float)hy,(float)hz).rotate(rotation);
        Vec3 root=new Vec3(arm.x/16.0+local.x(),arm.y/16.0+local.y(),arm.z/16.0+local.z());
        Vec3 target=new Vec3(0,-.2,-3);
        if(action!=null&&level.getEntity(state.id) instanceof AbstractClientPlayer wearer){
            Vec3 delta=action.target().subtract(wearer.position());
            Vec3 forward=Vec3.directionFromRotation(0,state.bodyRot);
            Vec3 left=new Vec3(0,1,0).cross(forward);
            target=new Vec3(delta.dot(left),1.50-delta.y,-delta.dot(forward)).subtract(root);
        }
        final Vec3 aim=target;
        float elapsed=action==null?0:tick-action.start()+age-(float)Math.floor(age);
        stack.pushPose();arm.translateAndRotate(stack);stack.translate(hx,hy,hz);
        // Raikoben is fixed to the raised arm, rather than counter-rotating in world space.
        if (!gold) stack.mulPose(rotation.conjugate());
        collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0,light);
            if(form!=null&&form.kind()==BankaiRelics.Kind.ZABIMARU) serpent(out,age,action,elapsed,aim,root,
                    state.mainArm==net.minecraft.world.entity.HumanoidArm.RIGHT?-1:1);
            else if(gold) gold(out,action,elapsed);
            else if(form!=null&&form.kind()==BankaiRelics.Kind.HYORINMARU) iceBlade(out,action,elapsed,aim);
        });stack.popPose();

    }
    static void captain(PoseStack stack,SubmitNodeCollector collector,int light,net.minecraft.client.model.HumanoidModel<?> model,
                        BankaiRelics.Kind kind,float age,int cast){
        var arm=model.rightArm;
        var cube=arm.getRandomCube(CUBE);
        double hx=(cube.minX+cube.maxX)/32.0,hy=(cube.maxY-.5)/16.0,hz=(cube.minZ+cube.maxZ)/32.0;
        var rotation=new org.joml.Quaternionf().rotationZYX(arm.zRot,arm.yRot,arm.xRot);
        var local=new org.joml.Vector3f((float)hx,(float)hy,(float)hz).rotate(rotation);
        Vec3 root=new Vec3(arm.x/16.0+local.x(),arm.y/16.0+local.y(),arm.z/16.0+local.z());
        Vec3 aim=new Vec3(0,-.2,-4.5);
        if(kind==BankaiRelics.Kind.HYORINMARU||kind==BankaiRelics.Kind.ZABIMARU){
            stack.pushPose();model.body.translateAndRotate(stack);
            collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->{
                var out=new SpellSurfaces.Writer(pose,vertices,0,light);
                if(kind==BankaiRelics.Kind.HYORINMARU)ice(out,age,1,0);else mantle(out);
            });stack.popPose();
        }
        stack.pushPose();arm.translateAndRotate(stack);stack.translate(hx,hy,hz);
        if(kind!=BankaiRelics.Kind.RAIKOBEN)stack.mulPose(rotation.conjugate());
        collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->{
            var out=new SpellSurfaces.Writer(pose,vertices,0,light);
            switch(kind){
                case RAIKOBEN -> gold(out,new Action(cast<=61?3:5,0,cast<=61?60:14,Vec3.ZERO,0),cast<=61?cast:cast-61);
                case ZABIMARU -> serpent(out,age,new Action(0,0,22,aim,0),cast<=26?cast*8f/26:8+cast-26,aim,root,-1);
                case HYORINMARU -> iceBlade(out,new Action(4,0,39,aim,0),cast,aim);
                case SENBONZAKURA -> {
                    for(int i=0;i<18;i++){
                        double a=age*.13+i*Math.TAU/18;
                        Vec3 pos=new Vec3(Math.cos(a)*.55,-.15-i*.035,Math.sin(a)*.55);
                        QuincyBowLayer.segment(out,pos,pos.add(.03,-.14,.03),.045,.008,i%2==0?0xffffb8e3:0xffe96ca9);
                    }
                }
            }
        });stack.popPose();
    }
    private static double smooth(double t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
    private static Vec3 idle(double t,float age){
        // Open forward/outward arc, never a full self-crossing coil around the avatar.
        // Leave the hand forward first, then rise; the neck should never fold
        // back up through the upper arm during its idle pose.
        double rise=t*smooth(t/.26);
        double arc=Math.sin(t*Math.PI*1.25);
        return new Vec3(-2.45*arc-.85*t,-2.25*rise-.48*Math.sin(rise*Math.PI),
                -4.1*t-.30*Math.sin(t*Math.PI)+.13*Math.sin(age*.13+t*7)*t);
    }
    private static void serpent(SpellSurfaces.Writer out,float age,Action action,float elapsed,Vec3 aim,Vec3 root,int handSide){
        int mode=action==null?-1:action.mode();
        double extension=mode==0?smooth(elapsed/8)*smooth((22-elapsed)/14):mode==2?smooth(elapsed/7)*smooth((action.duration()-elapsed)/15):0;
        double sweep=mode==1?smooth(elapsed/4)*smooth((28-elapsed)/6):0;
        double arc=mode==1?Math.toRadians(action.parameter()):0;
        double sweepAngle=-arc/2+arc*Math.clamp((elapsed-4)/18.0,0,1);
        // Convert the server's facing point into the horizontal model frame.
        Vec3 center=new Vec3(-root.x,.60-root.y,-root.z);
        Vec3 flat=aim.subtract(center).multiply(1,0,1);
        double radius=Math.max(1,flat.length());
        Vec3 forward=flat.normalize(); if(forward.lengthSqr()<.001)forward=new Vec3(0,0,-1);
        // Match the server's facing.cross(worldUp) sweep in the Y-down model frame.
        Vec3 across=new Vec3(forward.z,0,-forward.x);
        int count=28;
        Vec3[] points=new Vec3[count+1];points[0]=Vec3.ZERO;
        for(int i=1;i<=count;i++){
            double t=i/(double)count;
            // Use the actual wielding arm, not the animated wrist position:
            // a crossed-arm pose must not flip the whole serpent to the other side.
            Vec3 point=idle(t,age);point=new Vec3(-point.x*handSide,point.y,point.z);
            if(extension>0){
                Vec3 endpoint=aim.subtract(aim.normalize().scale(Math.min(1.05,aim.length()*.35)));
                Vec3 path=endpoint.scale(t).add(Math.sin(t*Math.PI)*.45,-Math.sin(t*Math.PI)*.85,Math.sin(t*Math.PI)*.20);
                point=point.lerp(path,extension);
            }
            if(sweep>0){
                double a=sweepAngle-(1-t)*Math.PI*1.15;
                Vec3 radial=forward.scale(Math.cos(a)).add(across.scale(Math.sin(a)));
                Vec3 path=center.scale(t).add(radial.scale(Math.max(.2,radius-.9)*smooth(t))).add(0,-.20*Math.sin(t*Math.PI),0);
                point=point.lerp(path,sweep);
            }
            // Keep the handle at the actual wrist. Lead the proximal links
            // outward and forward before the attack curve takes over.
            double lead=smooth(t/.12)*(1-smooth((t-.12)/.32));
            point=point.add(handSide*.43*lead,0,-.53*lead);
            // The normal and slim player shoulders share this conservative
            // model-space envelope. Apply extra clearance only near the
            // proximal curve so the distal attack target is preserved.
            Vec3 at=root.add(point);
            double nearY=smooth((.52-Math.abs(at.y-.16))/.24);
            double nearZ=smooth((.53-Math.abs(at.z))/.25);
            double nearRoot=1-smooth((t-.25)/.30);
            double clearance=nearY*nearZ*nearRoot*smooth(t/.12);
            double outward=Math.max(0,.67-handSide*at.x);
            point=point.add(handSide*outward*clearance,0,-.18*clearance);
            points[i]=point;
        }
        // Sample by arc length, not the original parameter. Bone plates are rigid;
        // extension deploys more plates from the wrist instead of scaling the bones.
        double[] lengths=new double[count+1];
        for(int i=1;i<=count;i++)lengths[i]=lengths[i-1]+points[i].distanceTo(points[i-1]);
        double total=lengths[count],spacing=.48;
        int plates=Math.min(128,(int)Math.floor(total/spacing));
        Vec3 previous=Vec3.ZERO, dorsal=new Vec3(0,-1,0);
        // Count from the head so the end of the chain does not pop as links deploy.
        for(int i=plates-1;i>=0;i--){
            double distance=total-(i+.5)*spacing;
            Vec3 mid=sampleChain(points,lengths,distance);
            Vec3 axis=sampleChain(points,lengths,distance+.16).subtract(sampleChain(points,lengths,distance-.16)).normalize();
            if(axis.lengthSqr()<.001)axis=new Vec3(0,0,-1);
            dorsal=dorsal.subtract(axis.scale(dorsal.dot(axis))).normalize();
            if(dorsal.lengthSqr()<.001)dorsal=stableUp(axis);
            double width=.15+.19*smooth(distance/.95);
            Vec3 front=mid.subtract(axis.scale(.175)),rear=mid.add(axis.scale(.175));
            if(previous.distanceToSqr(front)>.0001)QuincyBowLayer.segment(out,previous,front,width*.56,width*.64,0xff715746);
            Vec3 rim=front.add(axis.scale(.055)),endRim=rear.subtract(axis.scale(.045));
            QuincyBowLayer.segment(out,front,rim,width*.82,width,0xffb9a785);
            QuincyBowLayer.segment(out,rim,endRim,width,width,0xffeadab8);
            QuincyBowLayer.segment(out,endRim,rear,width,width*.82,0xffbba985);
            Vec3 seed=mid.add(dorsal.scale(width*.82));
            QuincyBowLayer.segment(out,seed,seed.add(dorsal.scale(.24+.20*smooth(distance/.95))).subtract(axis.scale(.17)),width*.24,0,0xfff0e2c5);
            previous=rear;
        }
        Vec3 tip=points[count],axis=tip.subtract(sampleChain(points,lengths,total-.25)).normalize();
        if(axis.lengthSqr()<.001)axis=new Vec3(0,0,-1);
        if(previous.distanceToSqr(tip)>.0001)QuincyBowLayer.segment(out,previous,tip,.21,.25,0xff715746);
        double mouth=mode==0?.15+.8*smooth(elapsed/8)*smooth((17-elapsed)/9):mode==2?.88:.24+.12*Math.sin(age*.2);
        skull(out,tip,axis,dorsal,mouth,age);
        if(mode==2&&elapsed<action.parameter()){
            double size=.12+.46*smooth(elapsed/Math.max(1,action.parameter()));
            Vec3 orb=tip.add(axis.scale(1.13));
            QuincyBowLayer.segment(out,orb.subtract(axis.scale(size)),orb,0,size,0xffff4664);
            QuincyBowLayer.segment(out,orb,orb.add(axis.scale(size)),size,0,0xffffb4ab);
        }
    }
    private static Vec3 sampleChain(Vec3[] points,double[] lengths,double distance){
        double d=Math.clamp(distance,0,lengths[lengths.length-1]);
        for(int i=1;i<lengths.length;i++)if(d<=lengths[i]){
            double span=lengths[i]-lengths[i-1];
            return span<1e-6?points[i]:points[i-1].lerp(points[i],(d-lengths[i-1])/span);
        }
        return points[points.length-1];
    }
    private static Vec3 stableUp(Vec3 axis){
        Vec3 ref=Math.abs(axis.y)>.94?new Vec3(0,0,1):new Vec3(0,-1,0);
        return ref.subtract(axis.scale(ref.dot(axis))).normalize();
    }
    private static Vec3 jawPoint(Vec3 p,Vec3 hinge,Vec3 axis,Vec3 up,double angle){
        Vec3 d=p.subtract(hinge);
        double along=d.dot(axis),height=d.dot(up);
        Vec3 lateral=d.subtract(axis.scale(along)).subtract(up.scale(height));
        return hinge.add(lateral).add(axis.scale(along*Math.cos(angle)+height*Math.sin(angle)))
                .add(up.scale(height*Math.cos(angle)-along*Math.sin(angle)));
    }
    private static void skull(SpellSurfaces.Writer out,Vec3 tip,Vec3 axis,Vec3 dorsal,double mouth,float age){
        Vec3 up=dorsal.subtract(axis.scale(dorsal.dot(axis))).normalize();
        if(up.lengthSqr()<.001)up=stableUp(axis);
        Vec3 side=axis.cross(up).normalize();
        up=side.cross(axis).normalize();
        Vec3 rear=tip.subtract(axis.scale(.38)),base=tip.add(axis.scale(.29));
        // The mane belongs to the serpent, not the wearer. Overlapping broad
        // crimson tufts give a continuous silhouette around the ivory skull.
        QuincyBowLayer.segment(out,rear.subtract(axis.scale(.55)),base,.44,.68,0xff9b2138);
        for(int ring=0;ring<2;ring++)for(int i=0;i<12;i++){
            double angle=(i+ring*.5)*Math.TAU/12;
            Vec3 radial=side.scale(Math.cos(angle)).add(up.scale(Math.sin(angle)));
            Vec3 at=rear.add(axis.scale(.25-ring*.36)).add(radial.scale(.38));
            Vec3 end=at.add(radial.scale(.51+.10*Math.sin(age*.12+i+ring))).subtract(axis.scale(.52+ring*.24));
            QuincyBowLayer.segment(out,at,end,.30-ring*.035,.015,(i+ring)%3==0?0xff70182c:0xffba2944);
        }
        QuincyBowLayer.segment(out,rear,base,.51,.45,0xffe8d9b8);
        Vec3 muzzle=base.add(axis.scale(.78)).add(up.scale(.035));
        QuincyBowLayer.segment(out,base,muzzle,.37,.26,0xfff0e3c7);
        QuincyBowLayer.segment(out,muzzle,muzzle.add(axis.scale(.19)),.26,.18,0xffdbc8a5);
        Vec3 lower=base.subtract(up.scale(.22)),closedChin=muzzle.subtract(up.scale(.24));
        double jawAngle=.10+.68*mouth;
        Vec3 chin=jawPoint(closedChin,lower,axis,up,jawAngle);
        QuincyBowLayer.segment(out,lower,chin,.28,.20,0xffd7bf95);
        for(int sign:new int[]{-1,1}){
            Vec3 brow=base.add(side.scale(sign*.37)).add(up.scale(.18));
            QuincyBowLayer.segment(out,brow,brow.add(axis.scale(.27)),.15,.09,0xff362b28);
            Vec3 eye=brow.add(side.scale(sign*.105)).add(axis.scale(.06));
            QuincyBowLayer.segment(out,eye,eye.add(axis.scale(.13)),.078,.054,0xffffcd60);
            Vec3 cheek=base.add(side.scale(sign*.38)).subtract(up.scale(.12));
            QuincyBowLayer.segment(out,cheek,cheek.add(axis.scale(.48)).subtract(up.scale(.09)),.12,.065,0xffb8a382);
            for(int i=0;i<4;i++){
                double t=.23+i*.20;
                Vec3 top=base.lerp(muzzle,t).add(side.scale(sign*.24)).subtract(up.scale(.18));
                QuincyBowLayer.segment(out,top,top.subtract(up.scale(.17+.07*mouth)),.059,.006,0xfff6e8cd);
                Vec3 tooth=lower.lerp(closedChin,t).add(side.scale(sign*.18)).add(up.scale(.12));
                Vec3 bottom=jawPoint(tooth,lower,axis,up,jawAngle);
                Vec3 topTooth=jawPoint(tooth.add(up.scale(.14)),lower,axis,up,jawAngle);
                QuincyBowLayer.segment(out,bottom,topTooth,.043,.004,0xffe8d7b9);
            }
        }
    }
    private static void mantle(SpellSurfaces.Writer out){
        // Torso-space rear collar: +Z is behind the wearer. The old roots at
        // Z=-.04 sat inside the shoulder/sleeve volume. Keep the roots narrow
        // and behind the jacket; flare outward only as the fur moves rearward.
        for(int sign:new int[]{-1,1})for(int i=0;i<7;i++){
            double t=i/6.0;
            Vec3 a=new Vec3(sign*(.08+.25*t),.045+.035*(i%2),.27+.055*t);
            Vec3 b=a.add(sign*(.035+.12*t),.12+.055*(i%3),.23+.05*t);
            QuincyBowLayer.segment(out,a,b,.095-.015*t,.018,i%2==0?0xffa92b3f:0xff7c202e);
        }
    }
    private static void gold(SpellSurfaces.Writer out,Action a,float elapsed){
        double t=Math.clamp(elapsed/a.duration(),0,1);
        double scale=a.mode()==5?1-smooth(t):smooth(t/.18);
        if(scale<.01)return;
        Vec3 axis=new Vec3(0,1,0),side=new Vec3(1,0,0);
        // Arm-mounted gold housing, black longitudinal seam, broad tapered nose.
        Vec3 root=axis.scale(-.64*scale),collar=axis.scale(.08*scale),mid=axis.scale(1.35*scale);
        Vec3 shoulder=axis.scale(2.75*scale),tip=axis.scale(4.5*scale);
        QuincyBowLayer.segment(out,root,collar,.28*scale,.41*scale,0xff9e7528);
        QuincyBowLayer.segment(out,collar,mid,.41*scale,.49*scale,0xffe9bf54);
        QuincyBowLayer.segment(out,mid,shoulder,.49*scale,.36*scale,0xfff1c94f);
        QuincyBowLayer.segment(out,shoulder,tip,.36*scale,.045*scale,0xffffdb7d);
        for(int sign:new int[]{-1,1}){
            Vec3 p=root.add(side.scale(sign*.27*scale)),q=collar.add(side.scale(sign*.40*scale));
            Vec3 r=mid.add(side.scale(sign*.48*scale)),v=shoulder.add(side.scale(sign*.35*scale));
            QuincyBowLayer.segment(out,p,q,.07*scale,.065*scale,0xff2e2822);
            QuincyBowLayer.segment(out,q,r,.065*scale,.048*scale,0xff2e2822);
            QuincyBowLayer.segment(out,r,v,.048*scale,.035*scale,0xff2e2822);
            QuincyBowLayer.segment(out,v,tip,.035*scale,0,0xff2e2822);
            Vec3 fin=collar.add(side.scale(sign*.70*scale));
            QuincyBowLayer.segment(out,root,fin,.15*scale,.025*scale,0xffd5a83d);
            QuincyBowLayer.segment(out,fin,mid,.15*scale,.025*scale,0xffe7bd51);
        }
        QuincyBowLayer.segment(out,axis.scale(-.42*scale),axis.scale(.10*scale),.31*scale,.33*scale,0xfff5d277);
    }
    private static void iceBlade(SpellSurfaces.Writer out,Action a,float elapsed,Vec3 aim){
        Vec3 dir=a!=null&&a.mode()==4?aim.normalize():new Vec3(.12,.15,-1).normalize();
        double length=a!=null&&a.mode()==4?2.0+1.1*Math.sin(Math.PI*Math.clamp(elapsed/a.duration(),0,1)):1.65;
        Vec3 tip=dir.scale(length);QuincyBowLayer.segment(out,Vec3.ZERO,dir.scale(.32),.17,.25,0xff6ebbdc);
        QuincyBowLayer.segment(out,dir.scale(.32),tip,.21,0,0xffd0f6ff);
        for(int sign:new int[]{-1,1})QuincyBowLayer.segment(out,new Vec3(sign*.16,0,.05),new Vec3(sign*.36,-.14,-.35),.11,0,0xff92d8ef);
    }
    private static Vec3 wingPoint(Vec3 point,Vec3 hinge,int side,double flap){
        Vec3 p=point.subtract(hinge);
        double a=flap*side,cos=Math.cos(a),sin=Math.sin(a);
        return hinge.add(p.x*cos-p.y*sin,p.x*sin+p.y*cos,p.z);
    }
    // Solid, faceted crystal vane: a central raised ridge and distinct dark/light faces.
    private static void crystalVane(SpellSurfaces.Writer out,Vec3 root,Vec3 tip,double width){
        Vec3 axis=tip.subtract(root).normalize();
        if(axis.lengthSqr()<.001)return;
        Vec3 side=axis.cross(new Vec3(0,0,1)).normalize();
        if(side.lengthSqr()<.001)side=axis.cross(new Vec3(0,1,0)).normalize();
        Vec3 normal=side.cross(axis).normalize();
        Vec3 mid=root.lerp(tip,.30),a=mid.add(side.scale(width)),b=mid.subtract(side.scale(width));
        Vec3 ridge=mid.add(normal.scale(width*.46)),back=mid.subtract(normal.scale(width*.30));
        face(out,root,a,ridge,0xffa1e8fa);face(out,a,tip,ridge,0xffd7f7ff);
        face(out,tip,b,ridge,0xff8ecbe7);face(out,b,root,ridge,0xffc2f0ff);
        face(out,a,root,back,0xff5595bd);face(out,tip,a,back,0xff8acde9);
        face(out,b,tip,back,0xff6eb6d8);face(out,root,b,back,0xff91d7ef);
    }
    private static void face(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 c,int color){
        out.vertex(a,color);out.vertex(b,color);out.vertex(c,color);out.vertex(c,color);
    }
    private static void ice(SpellSurfaces.Writer out,float age,double fraction,double flight){
        for(int side:new int[]{-1,1}){
            Vec3 base=new Vec3(side*.12,.17,.17),joint=new Vec3(side*.80,-.38,.48);
            double phase=age*Math.TAU/16;
            double flap=flight*(.12+.51*Math.sin(phase)+.10*Math.sin(phase*2-.4));
            Vec3 posedJoint=wingPoint(joint,base,side,flap);
            QuincyBowLayer.segment(out,base,posedJoint,.15,.12,0xff83c5e6);
            double outerFlap=flight*.23*Math.sin(phase-.8);
            Vec3 elbow=wingPoint(joint.add(side*.88,-.22,.17),base,side,flap);
            elbow=wingPoint(elbow,posedJoint,side,outerFlap);
            QuincyBowLayer.segment(out,posedJoint,elbow,.14,.08,0xff75bddd);
            for(int i=0;i<9;i++){
                Vec3 root=base.lerp(joint,.35+Math.min(1,i*.10)*.65);
                Vec3 tip=joint.add(side*(1.85-i*.17),-.82+i*.26,.32+i*.12);
                Vec3 posedRoot=wingPoint(root,base,side,flap);
                Vec3 posedTip=wingPoint(tip,base,side,flap);
                posedTip=wingPoint(posedTip,posedJoint,side,outerFlap);
                posedTip=wingPoint(posedTip,posedRoot,side,flight*.08*Math.sin(phase-.65-i*.07));
                crystalVane(out,posedRoot,posedTip,.18+i*.007);
                if(i<5)crystalVane(out,posedRoot,posedRoot.lerp(posedTip,.58).add(0,.05,.14),.12);
            }
        }
        Vec3 prior=new Vec3(0,.61,.15);
        for(int i=1;i<=12;i++){
            Vec3 next=new Vec3(.15*Math.sin(age*.08+i*.44),.60+i*.06,.15+i*.20);
            QuincyBowLayer.segment(out,prior,next,.19*(1-i/14.),.19*(1-i/13.),0xff9edbef);prior=next;
        }
        for(int flower=0;flower<Math.ceil(3*fraction);flower++){
            Vec3 center=new Vec3((flower-1)*.48,-.63-(flower==1?.22:0),.36);
            for(int j=0;j<6;j++){
                double angle=j*Math.PI/3+age*.025;
                QuincyBowLayer.segment(out,center,center.add(Math.cos(angle)*.27,Math.sin(angle)*.27,.035),.074,.004,0xffc9f4ff);
            }
        }
    }
}
