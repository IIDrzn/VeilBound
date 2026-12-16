package dev.maxmod.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.maxmod.AmonForm;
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

/** Pose-attached procedural rehearsal meshes. Final anime material and silhouette acceptance is separate. */
@EventBusSubscriber(modid=MaxMod.ID,value=Dist.CLIENT)
public final class AmonFormLayer extends RenderLayer<AvatarRenderState,PlayerModel> {
    private record Frame(int stage,int age,int heat,int extremeAge,long received,net.minecraft.client.multiplayer.ClientLevel level) {}
    private static final Map<Integer,Frame> FRAMES=new HashMap<>();
    private record CombatFrame(int mode,int age,int swingAge,long received,net.minecraft.client.multiplayer.ClientLevel level){}
    private static final Map<Integer,CombatFrame> COMBAT=new HashMap<>();
    public static void receiveCombat(AmonForm.CombatVisual v){
        var level=Minecraft.getInstance().level;if(level==null)return;
        if(v.mode()<1||v.mode()>2){COMBAT.remove(v.entity());return;}
        COMBAT.put(v.entity(),new CombatFrame(v.mode(),v.age(),v.swingAge(),level.getGameTime(),level));
    }
    static boolean specialMelee(int entity){
        var level=Minecraft.getInstance().level;var f=COMBAT.get(entity);
        return level!=null&&f!=null&&f.level()==level&&level.getGameTime()-f.received()<=20;
    }
    static float swingProgress(int entity,float partial){
        var level=Minecraft.getInstance().level;var f=COMBAT.get(entity);
        if(level==null||f==null||f.level()!=level||level.getGameTime()-f.received()>20||f.swingAge()<0)return -1;
        float age=f.swingAge()+level.getGameTime()-f.received()+partial;
        return age>=0&&age<12?age/12f:-1;
    }
    private static final net.minecraft.client.renderer.rendertype.RenderType SOLID=RenderTypes.entityCutout(MaxMod.id("textures/effect/surfaces/white.png"));
    private AmonFormLayer(AvatarRenderer<AbstractClientPlayer> renderer){super(renderer);}
    public static void receive(AmonForm.Visual v){
        var level=Minecraft.getInstance().level;
        if(level==null)return;
        if(v.stage()<1||v.stage()>2){FRAMES.remove(v.entity());return;}
        FRAMES.put(v.entity(),new Frame(v.stage(),v.age(),Math.clamp(v.heat(),0,100),v.extremeAge(),level.getGameTime(),level));
    }
    @SubscribeEvent public static void register(EntityRenderersEvent.AddLayers event){
        for(var skin:event.getSkins()){
            var renderer=event.getPlayerRenderer(skin);if(renderer!=null)renderer.addLayer(new AmonFormLayer(renderer));
        }
    }
    @Override public void submit(PoseStack stack,SubmitNodeCollector collector,int light,AvatarRenderState state,float yaw,float pitch){
        var level=Minecraft.getInstance().level;if(level==null||state.isInvisible||state.isSpectator)return;
        long tick=level.getGameTime();
        FRAMES.values().removeIf(f->f.level()!=level||tick-f.received()>20);
        COMBAT.values().removeIf(f->f.level()!=level||tick-f.received()>20);
        CombatFrame combat=COMBAT.get(state.id);
        if(combat!=null){
            double partial=state.ageInTicks-Math.floor(state.ageInTicks);
            double elapsed=combat.age()+tick-combat.received()+partial;
            double swing=combat.swingAge()<0?-1:combat.swingAge()+tick-combat.received()+partial;
            boolean bloom=dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy();
            if(combat.mode()==2){
                SpellGeometry.submit(collector,stack,PortalMaterials.FLAME,(pose,vertices)->avatar(new SpellSurfaces.Writer(pose,vertices,(float)elapsed*.035f),elapsed,swing,false));
                if(bloom)SpellGeometry.submitEmission(collector,stack,PortalMaterials.flameEmission(),(pose,vertices)->avatar(new SpellSurfaces.Writer(pose,vertices,(float)elapsed*.035f),elapsed,swing,true));
            }else{
                var model=getParentModel();stack.pushPose();
                var arm=state.mainArm==net.minecraft.world.entity.HumanoidArm.RIGHT?model.rightArm:model.leftArm;
                arm.translateAndRotate(stack);
                var cube=arm.getRandomCube(net.minecraft.util.RandomSource.create(0));
                stack.translate((cube.minX+cube.maxX)/32.0,(cube.maxY-.5)/16.0,(cube.minZ+cube.maxZ)/32.0);
                SpellGeometry.submit(collector,stack,PortalMaterials.FLAME,(pose,vertices)->swordVortex(new SpellSurfaces.Writer(pose,vertices,(float)elapsed*.035f),elapsed,false));
                if(bloom)SpellGeometry.submitEmission(collector,stack,PortalMaterials.flameEmission(),(pose,vertices)->swordVortex(new SpellSurfaces.Writer(pose,vertices,(float)elapsed*.035f),elapsed,true));
                stack.popPose();
            }
        }
        Frame f=FRAMES.get(state.id);if(f==null)return;
        double age=f.age()+tick-f.received()+state.ageInTicks-Math.floor(state.ageInTicks);
        double reveal=smooth(age/24);
        var model=getParentModel();
        for(var arm:java.util.List.of(model.rightArm,model.leftArm)){
            boolean right=arm==model.rightArm;
            var cube=arm.getRandomCube(net.minecraft.util.RandomSource.create(0));
            double cx=(cube.minX+cube.maxX)/32.0,cy=(cube.minY+cube.maxY)/32.0,cz=(cube.minZ+cube.maxZ)/32.0;
            double halfX=(cube.maxX-cube.minX)/32.0,halfY=(cube.maxY-cube.minY)/32.0,halfZ=(cube.maxZ-cube.minZ)/32.0;
            stack.pushPose();arm.translateAndRotate(stack);
            stack.translate(cx,cy-halfY,cz);
            collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->{
                var out=new SpellSurfaces.Writer(pose,vertices,0,light);
                armArmor(out,reveal,right,f.heat(),f.stage(),halfX,halfY*2,halfZ);
            });
            SpellGeometry.submit(collector,stack,PortalMaterials.FLAME,(pose,vertices)->limbFlame(new SpellSurfaces.Writer(pose,vertices,(float)age*.035f),age,reveal,right,f.stage(),halfX,halfY*2,halfZ,false));
            if(dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())SpellGeometry.submitEmission(collector,stack,PortalMaterials.flameEmission(),(pose,vertices)->limbFlame(new SpellSurfaces.Writer(pose,vertices,(float)age*.035f),age,reveal,right,f.stage(),halfX,halfY*2,halfZ,true));
            stack.popPose();
        }
        if(f.stage()==2){
            stack.pushPose();model.body.translateAndRotate(stack);
            collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->garments(new SpellSurfaces.Writer(pose,vertices,0,light),reveal,age));
            stack.popPose();
            stack.pushPose();model.head.translateAndRotate(stack);
            collector.submitCustomGeometry(stack,SOLID,(pose,vertices)->head(new SpellSurfaces.Writer(pose,vertices,0,light),reveal,age));
            collector.submitCustomGeometry(stack,SpellSurfaces.WHITE.layer,(pose,vertices)->eye(new SpellSurfaces.Writer(pose,vertices,0),reveal));
            stack.popPose();
        }
        // Full Equip owns a vertical flame mantle, while Partial retains compact limb flames.
        if(f.stage()==2&&f.extremeAge()>=0&&f.extremeAge()<60){
            double charge=Math.clamp((f.extremeAge()+tick-f.received()+state.partialTick)/60.0,0,1);
            SpellGeometry.submit(collector,stack,PortalMaterials.FLAME,(pose,vertices)->phoenixCharge(new SpellSurfaces.Writer(pose,vertices,(float)age*.035f),age,charge,false));
            if(dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy())SpellGeometry.submitEmission(collector,stack,PortalMaterials.flameEmission(),(pose,vertices)->phoenixCharge(new SpellSurfaces.Writer(pose,vertices,(float)age*.035f),age,charge,true));
        }
        // Animated shader material, not opaque colored tubes.
        SpellGeometry.submit(collector,stack,PortalMaterials.FLAME,(pose,vertices)->aura(new SpellSurfaces.Writer(pose,vertices,(float)age*.035f),age,reveal,f.stage(),f.heat(),false));
        boolean bloom=dev.maxmod.client.veilfx.VeilFxBloom.prepareLegacy();
        if(bloom)SpellGeometry.submitEmission(collector,stack,PortalMaterials.flameEmission(),(pose,vertices)->aura(new SpellSurfaces.Writer(pose,vertices,(float)age*.035f),age,reveal,f.stage(),f.heat(),true));

    }
    private static void armArmor(SpellSurfaces.Writer w,double reveal,boolean right,int heat,int stage,double hx,double length,double hz){
        double end=length*reveal;
        if(end<.015)return;
        int dark=0xff1c2028,steel=0xff414651,gold=heat>=90?0xfffff3ca:heat>=65?0xffe2a1:0xffbb893e;
        double side=right?-1:1;
        // Octagonal sleeves with tapered shoulders, overlapping plates and fitted wrists.
        double[] y={-.018,length*.12,length*.32,length*.55,length*.78,length};
        double[] radius={1.12,1.18,1.09,1.055,1.08,1.045};
        for(int i=0;i<y.length-1;i++){
            if(y[i]>=end)break;
            double next=Math.min(end,y[i+1]);
            sleeve(w,y[i],next,hx*radius[i]+.012,hz*radius[i]+.012,hx*radius[i+1]+.012,hz*radius[i+1]+.012,dark,steel);
        }
        for(int i=0;i<3;i++){
            double a=length*(.13+i*.26);
            if(a+.06>end)break;
            sleeve(w,a,a+.022,hx+.026,hz+.026,hx+.023,hz+.023,gold,gold);
            Vec3 p=new Vec3(side*hx*.72,a+.025,-hz-.031),q=new Vec3(side*hx*.34,a+.105,-hz-.032);
            strip(w,p,q,.018,gold);
            strip(w,q,new Vec3(side*hx*.78,a+.14,-hz-.031),.014,gold);
        }
        if(end>length*.93)sleeve(w,length*.91,length,hx+.023,hz+.023,hx+.016,hz+.016,gold,steel);
    }
    private static void sleeve(SpellSurfaces.Writer w,double y,double Y,double x,double z,double X,double Z,int color,int shade){
        double[][] corners={{-1,-.82},{-.82,-1},{.82,-1},{1,-.82},{1,.82},{.82,1},{-.82,1},{-1,.82}};
        for(int i=0;i<8;i++){
            double[] p=corners[i],q=corners[(i+1)%8];
            quad(w,new Vec3(p[0]*x,y,p[1]*z),new Vec3(p[0]*X,Y,p[1]*Z),new Vec3(q[0]*X,Y,q[1]*Z),new Vec3(q[0]*x,y,q[1]*z),i%2==0?shade:color);
        }
    }
    private static void garments(SpellSurfaces.Writer w,double reveal,double age){
        int ivory=0xffe9dfc7,shadow=0xffa79b86,gold=0xffb88b3f,black=0xff25212a;
        if(reveal<.04)return;
        // Fitted layered tabard: dark undercloth and split ivory folds, not a cubic torso shell.
        for(int sign:new int[]{-1,1}){
            Vec3 top=new Vec3(sign*.06,.015,-.144),outer=new Vec3(sign*.244,.14,-.142);
            Vec3 waist=new Vec3(sign*.15,.57,-.151),middle=new Vec3(sign*.012,.57,-.158);
            cloth(w,top,outer,waist,middle,ivory);
            cloth(w,outer,new Vec3(sign*.249,.14,.13),new Vec3(sign*.15,.57,.13),waist,shadow);
            strip(w,top,middle,.023,gold);strip(w,outer,waist,.015,gold);
            // Back sash and two independent hanging cloth panels.
            Vec3 p=new Vec3(sign*.23,.60,.145),q=new Vec3(sign*.07,.60,.145);
            double len=.58*reveal;
            Vec3 bottom=new Vec3(sign*.29,.60+len,.20+.03*Math.sin(age*.15+sign));
            Vec3 inner=new Vec3(sign*.055,.60+len*.92,.185);
            cloth(w,p,q,inner,bottom,ivory);strip(w,p,bottom,.017,gold);
            Vec3 f1=new Vec3(sign*.22,.61,-.158),f2=new Vec3(sign*.025,.61,-.158);
            Vec3 f3=new Vec3(sign*.07,.61+len*.81,-.21),f4=new Vec3(sign*.29,.61+len,-.24);
            cloth(w,f1,f2,f3,f4,ivory);strip(w,f1,f4,.019,gold);
            strip(w,f2,f3,.009,shadow);
        }
        box(w,-.257,.55,-.163,.257,.62,.158,black);
        box(w,-.25,.554,-.17,.25,.581,.17,gold);
        box(w,-.075,.551,-.183,.075,.626,-.168,gold);
    }
    private static void cloth(SpellSurfaces.Writer w,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color){quad(w,a,b,c,d,color);quad(w,d,c,b,a,color);}
    private static void head(SpellSurfaces.Writer w,double reveal,double age){
        if(reveal<.04)return;
        int pale=0xffeacb89,shade=0xffae7b42,white=0xfff8e4ad,gold=0xffbe8e42;
        // Sculpted cap and swept individual tapered locks, rooted on the posed head.
        for(int j=0;j<11;j++){
            double a=Math.PI*(.04+.92*j/10);
            double x=.23*Math.cos(a),z=.17+.095*Math.sin(a);
            Vec3 root=new Vec3(x,-.46,z),mid=new Vec3(x*1.12,-.10,z+.095);
            Vec3 tip=new Vec3(x*1.35,.48*reveal,z+.17+.03*Math.sin(age*.12+j));
            lock(w,root,mid,tip,.060+.017*Math.sin(a),j%3==0?white:pale,shade);
        }
        for(int j=0;j<7;j++){
            double x=(j-3)*.074;
            Vec3 root=new Vec3(x,-.46,.02),mid=new Vec3(x+.025,-.51,-.17);
            Vec3 tip=new Vec3(x*.91+.02,-.37-.045*Math.sin(j*1.8),-.279);
            lock(w,root,mid,tip,.065,pale,shade);
        }
        // Forehead jewelry sits above the skin and leaves ordinary eyes uncovered.
        Vec3 c=new Vec3(0,-.328,-.266);
        for(int i=0;i<24;i++){
            double a=i*Math.TAU/24,b=(i+1)*Math.TAU/24;
            Vec3 p=c.add(.065*Math.cos(a),.040*Math.sin(a),0),q=c.add(.065*Math.cos(b),.040*Math.sin(b),0);
            strip(w,p,q,.012,gold);
        }
    }
    private static void eye(SpellSurfaces.Writer w,double reveal){
        if(reveal<.5)return;
        Vec3 c=new Vec3(0,-.328,-.282);
        for(int i=0;i<24;i++){
            double a=i*Math.TAU/24,b=(i+1)*Math.TAU/24;
            Vec3 p=c.add(.052*Math.cos(a),.027*Math.sin(a),0),q=c.add(.052*Math.cos(b),.027*Math.sin(b),0);
            quad(w,c,p,q,c,0xffffdf91);
        }
        quad(w,c.add(-.01,-.022,-.002),c.add(.01,-.022,-.002),c.add(.01,.022,-.002),c.add(-.01,.022,-.002),0xff4a210e);
    }
    private static void limbFlame(SpellSurfaces.Writer w,double age,double reveal,boolean right,int stage,double hx,double length,double hz,boolean glow){
        if(reveal<.04)return;
        double side=right?-1:1,energy=stage==2?1:.52;
        for(int i=0;i<5;i++){
            double u=(i+.5)/5.0;
            Vec3 root=new Vec3(side*(hx+.035),length*u,-hz*.60);
            Vec3 mid=root.add(side*.08*energy*reveal,.12*energy,0);
            Vec3 tip=mid.add(side*(.10+.04*Math.sin(age*.18+i))*energy*reveal,.21*energy*reveal,.11*energy);
            flame(w,root,mid,(glow?.018:.058)*reveal,rgba(glow?0xffebae:0xe65a18,.86*reveal));
            flame(w,mid,tip,(glow?.025:.075)*reveal,rgba(glow?0xfff5db:0xffad38,.94*reveal));
        }
    }
    private static void phoenixCharge(SpellSurfaces.Writer w,double age,double charge,boolean glow){
        double r=1.65*smooth(charge),alpha=smooth(charge*3);
        if(r<.015)return;
        Vec3 c=new Vec3(0,-1.18,.53);
        for(int i=0;i<72;i++){
            double a=i*Math.TAU/72+age*.025,b=(i+1)*Math.TAU/72+age*.025;
            Vec3 p=c.add(Math.cos(a)*r,0,Math.sin(a)*r),q=c.add(Math.cos(b)*r,0,Math.sin(b)*r);
            strip(w,p,q,(glow?.018:.045)*alpha,rgba(0xffd58a,alpha));
            if(i%6==0)flame(w,p,p.add(0,-.32*charge,0),(glow?.035:.09)*alpha,rgba(glow?0xfff4c4:0xe85b14,alpha));
        }
    }
    private static void aura(SpellSurfaces.Writer w,double age,double reveal,int stage,int heat,boolean glow){
        if(reveal<.015)return;
        if(stage==2){mantle(w,age,reveal,heat,glow);return;}
        int hot=heat>=90?0xfff8db:0xffd48c;
        double r=(stage==2?.83:.47)*reveal, y=.99;
        for(int i=0;i<64;i++){
            double a=i*Math.TAU/64,b=(i+1)*Math.TAU/64;
            Vec3 p=new Vec3(Math.cos(a)*r,y,Math.sin(a)*r),q=new Vec3(Math.cos(b)*r,y,Math.sin(b)*r);
            double width=glow?.025:.075;
            Vec3 u=new Vec3(Math.cos(a)*width,0,Math.sin(a)*width),v=new Vec3(Math.cos(b)*width,0,Math.sin(b)*width);
            surface(w,p.subtract(u),p.add(u),q.add(v),q.subtract(v),rgba(hot,.8*reveal),i/64f,(i+1)/64f);
        }
        int n=stage==2?18:8;
        for(int i=0;i<n;i++){
            double a=i*Math.TAU/n+age*.018;
            Vec3 base=new Vec3(Math.cos(a)*r,y,Math.sin(a)*r);
            double h=(stage==2?.56:.29)*(.65+.35*Math.sin(age*.16+i*1.37));
            Vec3 tip=base.add(Math.cos(a+.4)*.15,-h,Math.sin(a+.4)*.15);
            flame(w,base,tip,(glow?.046:.13)*reveal,rgba(glow?hot:0xf68b22,.8*reveal));
        }
    }
    private static void mantle(SpellSurfaces.Writer w,double age,double reveal,int heat,boolean glow){
        Vec3 center=new Vec3(0,.30,.53);
        int core=heat>=90?0xfff6dd:0xffdf8b;
        double r=1.15*reveal;
        for(int band=0;band<3;band++){
            double radius=r*(.77+.115*band),thickness=(glow?.020:.076)*reveal;
            for(int i=0;i<96;i++){
                double a=i*Math.TAU/96,b=(i+1)*Math.TAU/96;
                double wobble=.022*Math.sin(a*7+age*.17+band);
                double next=.022*Math.sin(b*7+age*.17+band);
                Vec3 u=new Vec3(Math.cos(a),Math.sin(a),0),v=new Vec3(Math.cos(b),Math.sin(b),0);
                Vec3 p=center.add(u.scale(radius+wobble)).add(0,0,band*.075);
                Vec3 q=center.add(v.scale(radius+next)).add(0,0,band*.075);
                int color=rgba(glow?core:band==0?0xe65c19:0xffae39,(band==2?.93:.70)*reveal);
                surface(w,p.subtract(u.scale(thickness)),p.add(u.scale(thickness)),q.add(v.scale(thickness)),q.subtract(v.scale(thickness)),color,i/96f,(i+1)/96f);
            }
        }
        for(int i=0;i<28;i++){
            double angle=i*Math.TAU/28+age*.009;
            Vec3 outward=new Vec3(Math.cos(angle),Math.sin(angle),0),tangent=new Vec3(-Math.sin(angle),Math.cos(angle),0);
            Vec3 root=center.add(outward.scale(r*.93)).add(0,0,.12);
            double length=(.22+.13*Math.sin(age*.16+i*1.6))*reveal;
            Vec3 mid=root.add(outward.scale(length*.57)).add(tangent.scale(.08*reveal));
            Vec3 tip=root.add(outward.scale(length)).add(tangent.scale(.17*reveal)).add(0,0,.10*reveal);
            flame(w,root,mid,(glow?.028:.098)*reveal,rgba(glow?core:0xe95a17,.84*reveal));
            flame(w,mid,tip,(glow?.022:.075)*reveal,rgba(glow?core:0xffbe45,.92*reveal));
        }
    }
    private static void avatar(SpellSurfaces.Writer w,double age,double swingAge,boolean glow){
        double reveal=smooth(age/28);
        if(reveal<.015)return;
        // Root behind the player in avatar coordinates. Separate anatomy, flame crown,
        // articulated arms and a coherent blade silhouette.
        int orange=rgba(0xf07618,reveal*.78),gold=rgba(0xffb646,reveal*.94),hot=rgba(0xffe9ac,reveal);
        Vec3 root=new Vec3(0,-.2,.85),waist=root.add(0,-.2*reveal,.10),chest=root.add(0,-2.0*reveal,0);
        Vec3 head=chest.add(0,-.91*reveal,0);
        if(!glow){
            oct(w,waist,chest,.38*reveal,.86*reveal,orange,gold);
            oct(w,chest,head,.70*reveal,.37*reveal,gold,orange);
            oct(w,head,head.add(0,-.46*reveal,0),.37*reveal,.25*reveal,gold,hot);
        }
        for(int i=0;i<9;i++){
            double a=i*Math.TAU/9;
            Vec3 p=head.add(Math.cos(a)*.33*reveal,-.16*reveal,Math.sin(a)*.3*reveal);
            flame(w,p,p.add(Math.cos(a)*.23*reveal,-(.55+.2*Math.sin(age*.2+i))*reveal,Math.sin(a)*.25*reveal),.16*reveal,glow?hot:gold);
        }
        double swing=swingAge<0?0:smooth(swingAge/7)*smooth((12-swingAge)/5);
        Vec3 hilt=chest.add((1.5-3*swing)*reveal,(-.5+1.4*swing)*reveal,-1.1*reveal);
        for(int sign:new int[]{-1,1}){
            Vec3 shoulder=chest.add(sign*.75*reveal,0,0);
            Vec3 elbow=shoulder.lerp(hilt,.52).add(sign*.36*reveal,.28*reveal,.04);
            oct(w,shoulder,elbow,.29*reveal,.22*reveal,glow?hot:gold,orange);
            oct(w,elbow,hilt,.22*reveal,.145*reveal,glow?hot:orange,gold);
        }
        Vec3 tip=hilt.add(-Math.sin(swing*Math.PI)*3.2*reveal,(-3.8*(1-swing)+.15*swing)*reveal,-4.6*swing*reveal);
        Vec3 axis=tip.subtract(hilt).normalize(),side=axis.cross(new Vec3(0,0,1)).normalize();
        if(side.lengthSqr()<.001)side=new Vec3(1,0,0);
        Vec3 base=hilt.lerp(tip,.14),point=hilt.lerp(tip,.96);
        double width=(glow?.15:.42)*reveal;
        surface(w,base.add(side.scale(width)),base.subtract(side.scale(width)),point,point,glow?hot:gold,0,1);
        flame(w,hilt,tip,width,hot);
        Vec3 center=chest.add(0,-.05,.63);
        for(int i=0;i<72;i++){
            double a=i*Math.TAU/72+age*.008,b=(i+1)*Math.TAU/72+age*.008;
            double radius=2.30*reveal;
            Vec3 p=center.add(Math.cos(a)*radius,Math.sin(a)*radius,0),q=center.add(Math.cos(b)*radius,Math.sin(b)*radius,0);
            strip(w,p,q,.035*reveal,hot);
            if(i%6==0)strip(w,p,center.add(Math.cos(a)*(radius-.26*reveal),Math.sin(a)*(radius-.26*reveal),0),.028*reveal,hot);
        }
    }
    private static void swordVortex(SpellSurfaces.Writer w,double age,boolean glow){
        double reveal=smooth(age/10);
        for(int band=0;band<6;band++)for(int i=0;i<32;i++){
            double u=i/32.0,v=(i+1)/32.0;
            double angle=band*Math.TAU/6+u*10-age*.22,next=band*Math.TAU/6+v*10-age*.22;
            double r=(.10+.32*Math.sin(Math.PI*u))*reveal,R=(.10+.32*Math.sin(Math.PI*v))*reveal;
            // Follow the held blade's local forward axis from the posed wrist, not the forearm.
            Vec3 a=new Vec3(Math.cos(angle)*r,Math.sin(angle)*r,-u*2.1*reveal);
            Vec3 b=new Vec3(Math.cos(next)*R,Math.sin(next)*R,-v*2.1*reveal);
            flame(w,a,b,(glow?.035:.10)*reveal,rgba(glow?0xffeed0:band%2==0?0xffb646:0xe85b14,reveal));
        }
    }
    private static int rgba(int rgb,double a){return ((int)(Math.clamp(a,0,1)*255)<<24)|rgb;}
    private static void lock(SpellSurfaces.Writer w,Vec3 a,Vec3 b,Vec3 c,double r,int color,int shade){
        oct(w,a,b,r,r*.75,color,shade);oct(w,b,c,r*.75,.006,color,shade);
    }
    private static void oct(SpellSurfaces.Writer w,Vec3 a,Vec3 b,double r,double R,int color,int shade){
        Vec3 axis=b.subtract(a).normalize();if(axis.lengthSqr()<.001)return;
        Vec3 x=axis.cross(new Vec3(0,0,1)).normalize();if(x.lengthSqr()<.001)x=new Vec3(1,0,0);
        Vec3 y=axis.cross(x).normalize();
        for(int i=0;i<8;i++){
            double u=i*Math.TAU/8,v=(i+1)*Math.TAU/8;
            Vec3 p=x.scale(Math.cos(u)).add(y.scale(Math.sin(u))),q=x.scale(Math.cos(v)).add(y.scale(Math.sin(v)));
            quad(w,a.add(p.scale(r)),a.add(q.scale(r)),b.add(q.scale(R)),b.add(p.scale(R)),i%3==0?shade:color);
        }
    }
    private static void strip(SpellSurfaces.Writer w,Vec3 a,Vec3 b,double r,int c){
        if(r<=0)return;
        Vec3 d=b.subtract(a),n=new Vec3(-d.y,d.x,0).normalize().scale(r);
        if(n.lengthSqr()<.000001)n=new Vec3(r,0,0);
        quad(w,a.add(n),a.subtract(n),b.subtract(n),b.add(n),c);
    }
    private static void flame(SpellSurfaces.Writer w,Vec3 a,Vec3 b,double r,int c){
        Vec3 d=b.subtract(a).normalize(),x=d.cross(new Vec3(0,0,1)).normalize();
        if(x.lengthSqr()<.001)x=new Vec3(1,0,0);
        Vec3 y=d.cross(x).normalize();
        for(Vec3 n:java.util.List.of(x,y)){
            surface(w,a.add(n.scale(r)),a.subtract(n.scale(r)),b.subtract(n.scale(r*.07)),b.add(n.scale(r*.07)),c,0,1);
        }
    }
    private static void surface(SpellSurfaces.Writer w,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color,float u,float v){
        w.vertex(a,color,0,u);w.vertex(b,color,1,u);w.vertex(c,color,1,v);w.vertex(d,color,0,v);
    }
    private static double smooth(double t){t=Math.clamp(t,0,1);return t*t*(3-2*t);}
    private static void box(SpellSurfaces.Writer out,double x,double y,double z,double X,double Y,double Z,int c){
        Vec3 a=new Vec3(x,y,z),b=new Vec3(X,y,z),d=new Vec3(x,Y,z),e=new Vec3(X,Y,z);
        Vec3 A=new Vec3(x,y,Z),B=new Vec3(X,y,Z),D=new Vec3(x,Y,Z),E=new Vec3(X,Y,Z);
        quad(out,a,d,e,b,c);quad(out,A,B,E,D,c);quad(out,a,A,D,d,c);quad(out,b,e,E,B,c);
        quad(out,a,b,B,A,c);quad(out,d,D,E,e,c);
    }
    private static void quad(SpellSurfaces.Writer out,Vec3 a,Vec3 b,Vec3 c,Vec3 d,int color){
        out.vertex(a,color,0,0);out.vertex(b,color,0,1);out.vertex(c,color,1,1);out.vertex(d,color,1,0);
    }
}
