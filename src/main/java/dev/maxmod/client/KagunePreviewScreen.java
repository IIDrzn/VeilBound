package dev.maxmod.client;

import dev.maxmod.KaguneAnatomy;
import dev.maxmod.MagicNetwork;
import dev.maxmod.client.veilfx.VeilFxClient;
import dev.maxmod.client.veilfx.VeilFxStudioCamera;
import dev.maxmod.client.veilfx.VeilFxPoseClip;
import static dev.maxmod.client.veilfx.VeilFxPoseClip.*;
import dev.maxmod.client.veilfx.VeilFxRigCapture;
import dev.maxmod.client.veilfx.VeilFxViewportMath;
import dev.maxmod.client.veilfx.VeilFxStudioViewport;
import dev.maxmod.client.veilfx.VeilFxTransforms.V;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.phys.Vec3;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Read-only local visual preview. Never inserts fake packets or edits authoritative form state. */
public final class KagunePreviewScreen extends Screen {
    private enum Mode { SUMMON, IDLE, RETRACT, GUARD, MOVE, STRIKE, IMPALE, VAULT }
    private final Screen parent;
    private dev.maxmod.KaguneTechnique.Visual variant;
    private int stage=5,sanity=100,age=0;
    private Mode mode=Mode.SUMMON;
    private boolean playing=true,vision=true,longTendrils,originalMesh;
    private Timeline timeSlider;
    private final java.util.Map<Integer,KaguneProfiles.Profile> drafts=new java.util.HashMap<>();
    private int limb=0,tab=0,keyTick=50;
    private boolean endingCurve=false, shellTint=false;
    private int point=1;
    private record Handle(Joint joint,int limb,int point,V anchor,java.util.List<V> axes){}
    private record AxisHandle(int axis,VeilFxViewportMath.Point end,double dx,double dy){}
    private record Drag(KaguneProfiles.Profile start,AxisHandle axis,double value,double x,double y,boolean skeletal,boolean absolute){}
    private java.util.List<Handle> handles=List.of();
    private java.util.List<AxisHandle> axes=List.of();
    private Drag drag;
    private boolean orbitDrag,panDrag;
    private boolean translateRig;
    private volatile java.util.List<Handle> splineHandles=List.of();
    public static void captureSpline(int owner,com.mojang.blaze3d.vertex.PoseStack stack,Vec3[][] limbs){
        var screen=current(owner);var view=VeilFxStudioCamera.rendered();if(screen==null||view==null)return;
        var mat=stack.last().pose();V camera=vec(view.position());
        V root=world(mat,Vec3.ZERO,camera);
        var basis=List.of(world(mat,new Vec3(1,0,0),camera).sub(root),world(mat,new Vec3(0,1,0),camera).sub(root),world(mat,new Vec3(0,0,1),camera).sub(root));
        var list=new ArrayList<Handle>();
        for(int i=0;i<Math.min(limbs.length,screen.limbCount());i++)for(int j=1;j<limbs[i].length&&j<=5;j++)list.add(new Handle(null,i,j,world(mat,limbs[i][j],camera),basis));
        screen.splineHandles=List.copyOf(list);
    }
    private static V vec(Vec3 v){return new V(v.x,v.y,v.z);}
    private static V world(org.joml.Matrix4f mat,Vec3 point,V camera){var v=mat.transformPosition(new org.joml.Vector3f((float)point.x,(float)point.y,(float)point.z));return new V(v.x,v.y,v.z).add(camera);}
    private KaguneProfiles.TextureSlot textureSlot=KaguneProfiles.TextureSlot.FLEXIBLE;
    private String textureFilename="kagune.png";
    private int atlasColumns=4,atlasRows=1,atlasTicks=3;
    public static long textureClock(long tick){var g=Minecraft.getInstance();return g.player!=null&&current(g.player.getId())!=null?current(g.player.getId()).age:tick;}
    private Joint joint=Joint.BODY;
    private Axis axis=Axis.PITCH;
    private boolean absolutePose=false;
    private PoseSlider poseSlider;
    private double[] nativeValues;
    private int nativeStage=-1,nativeAge=-1;
    private Mode nativeMode;
    private VeilFxPoseClip poseClip(){return profile(stage).pose(posePhase());}
    KaguneProfiles.PosePhase posePhase(){return KaguneProfiles.PosePhase.valueOf(mode.name());}
    double normalized(){return age/(double)duration();}
    void nativePose(double[] values){nativeValues=values;nativeStage=stage;nativeMode=mode;nativeAge=age;}
    private boolean nativeReady(){return nativeValues!=null&&nativeStage==stage&&nativeMode==mode&&nativeAge==age;}
    private double nativeAxis(){return nativeReady()?nativeValues[joint.ordinal()*Axis.values().length+axis.ordinal()]:0;}
    private boolean trackExists(){return poseClip().keys().stream().anyMatch(k->k.joint()==joint&&k.axis()==axis);}
    private boolean absoluteTrack(){return trackExists()?poseClip().absolute(joint,axis):absolutePose;}
    private void poseEdit(VeilFxPoseClip clip){draft(profile(stage).pose(posePhase(),clip));}
    private void putPose(double value,boolean absolute){try{poseEdit(poseClip().put(new Key(joint,axis,normalized(),value,absolute)));status="Pose key at "+age+"t";}catch(IllegalArgumentException ex){status=ex.getMessage();}}
    private String status="Edits are local until Save All";
    private boolean closeArmed;
    private int profileKey(){return variant==null?stage:KaguneProfiles.variantKey(variant);}
    private int limbCount(){return KaguneProfiles.count(profileKey());}
    KaguneProfiles.Profile profile(int id){int key=variant==null?id:profileKey();return drafts.getOrDefault(key,KaguneProfiles.get(key));}
    private boolean dirty(){return drafts.entrySet().stream().anyMatch(e->!e.getValue().equals(KaguneProfiles.get(e.getKey())));}
    private void draft(KaguneProfiles.Profile value){drafts.put(profileKey(),value);closeArmed=false;}
    private KaguneProfiles.Curve curve(){return profile(stage).at(limb).curve(endingCurve);}
    private void setCurve(KaguneProfiles.Curve c){draft(profile(stage).limb(limb,profile(stage).at(limb).curve(endingCurve,c)));}
    private KagunePreviewScreen(Screen parent){super(Component.literal("VeilFX | Kagune anatomy"));this.parent=parent;}
    public static void open(Screen parent){
        if(!VeilFxClient.studioAllowed())return;
        Minecraft.getInstance().setScreenAndShow(new KagunePreviewScreen(parent));
        VeilFxStudioCamera.begin();
        VeilFxStudioCamera.zoom(2.5);
    }
    public static void openVariant(Screen parent,dev.maxmod.KaguneTechnique.Visual variant){
        if(variant==null){open(parent);return;}
        if(!VeilFxClient.studioAllowed())return;
        var screen=new KagunePreviewScreen(parent);
        screen.variant=variant;var v=variant.variant();
        screen.stage=v.shape.legacyAnatomy(v.stage);
        screen.mode=variant.slot()==0?Mode.VAULT:variant.slot()==1?Mode.IMPALE:Mode.STRIKE;
        screen.longTendrils=v==dev.maxmod.KaguneTechnique.REFINED;
        screen.sanity=switch(v){case FOUR->75;case LARGE->50;case FRAYED->0;case CENTIPEDE_II->60;case CENTIPEDE_III->25;default->100;};
        Minecraft.getInstance().setScreenAndShow(screen);
        VeilFxStudioCamera.begin();VeilFxStudioCamera.zoom(2.5);
    }
    static KagunePreviewScreen current(int owner){
        var g=Minecraft.getInstance();
        return g.gui.screen() instanceof KagunePreviewScreen s && g.player!=null&&g.player.getId()==owner&&VeilFxClient.studioAllowed()?s:null;
    }
    public static boolean previewing(int owner){return current(owner)!=null;}
    public static float movement(int owner,float actual){
        var p=current(owner);return p==null?actual:p.moving()?1:0;
    }
    boolean moving(){return mode==Mode.MOVE;}
    boolean originalMesh(){return originalMesh;}
    private String formName(){
        if(variant!=null)return variant.variant().formName+" · "+variant.variant().name(switch(variant.slot()){case 0->dev.maxmod.Spell.KAGUNE_VAULT;case 1->dev.maxmod.Spell.KAGUNE_IMPALE;default->dev.maxmod.Spell.KAGUNE_BARRAGE;});
        if (stage <= 2) return dev.maxmod.KaguneForm.bloodStageName(dev.maxmod.KaguneForm.bloodStage(5, sanity));
        return stage == 6 && longTendrils ? "Refined Long Tendril Form" : KaguneAnatomy.name(stage);
    }
    public static boolean impalePreview(int owner){var p=current(owner);return p!=null&&p.mode==Mode.IMPALE;}
    public static MagicClient.DirectionalDodge vaultPreview(int owner){var p=current(owner);if(p==null||p.mode!=Mode.VAULT)return null;float t=(float)p.normalized(),in=KaguneMotion.ease(t/.20f),out=KaguneMotion.ease((1-t)/.35f);return new MagicClient.DirectionalDodge(dev.maxmod.Spell.KAGUNE_VAULT.ordinal(),1,0,t,in*out);}
    MagicClient.Pose impalePose(){return new MagicClient.Pose(dev.maxmod.Spell.KAGUNE_IMPALE,minecraft.level.getGameTime()-age,MagicNetwork.CastPhase.CHARGE);}
    boolean showVision(){return vision;}
    private int duration(){if(variant!=null&&(mode==Mode.STRIKE||mode==Mode.IMPALE||mode==Mode.VAULT))return variant.duration();return switch(mode){case SUMMON->KaguneMotion.duration(stage);case RETRACT->12;case STRIKE->stage==8?KaguneMotion.SWORD_SWING_TICKS:stage==5?9:17;case GUARD->4;case IMPALE->20;case VAULT->12;default->40;};}
    MagicClient.TendrilPose sample(boolean retract){
        if(retract!=(mode==Mode.RETRACT))return null;
        long now=minecraft.level.getGameTime();
        int drain=100-sanity;
        boolean guarding=mode==Mode.GUARD;
        var motion=switch(mode){
            case STRIKE -> MagicNetwork.TendrilMotion.SWIPE;
            case IMPALE -> MagicNetwork.TendrilMotion.PIERCER;
            default -> MagicNetwork.TendrilMotion.NONE;
        };
        long formed=now-(mode==Mode.SUMMON?age:KaguneMotion.duration(stage)+5);
        if(variant!=null){
            var v=variant.variant();
            int selected=limb;long at=now-age;
            if(mode==Mode.STRIKE&&variant.slot()==2){
                int pulse=age/Math.max(1,v.interval);
                selected=pulse%v.limbs;at=now-age%v.interval;
                if(v==dev.maxmod.KaguneTechnique.SINGLE||v==dev.maxmod.KaguneTechnique.FOUR||v==dev.maxmod.KaguneTechnique.MULTI)motion=MagicNetwork.TendrilMotion.BARRAGE;
                if(v==dev.maxmod.KaguneTechnique.CLAW){motion=MagicNetwork.TendrilMotion.CLAW_COMBO;selected=pulse%4;}
                else if(pulse==v.pulses-1&&(v==dev.maxmod.KaguneTechnique.LARGE||v==dev.maxmod.KaguneTechnique.CENTIPEDE_II||v==dev.maxmod.KaguneTechnique.CENTIPEDE_III)){motion=MagicNetwork.TendrilMotion.SLAM;selected=-2;}
            }else if(mode==Mode.IMPALE)selected=-2;
            return new MagicClient.TendrilPose(retract?now+12-age:now+100,guarding,guarding?now-age:now-4,motion,at,selected,6,formed,v==dev.maxmod.KaguneTechnique.CENTIPEDE_III,moving(),false,v.shape,v.stage,sanity,0,formed,stage,drain,drain,now);
        }
        if (stage <= 2) {
            int bloodStage = dev.maxmod.KaguneForm.bloodStage(5, sanity);
            return new MagicClient.TendrilPose(retract ? now + 12 - age : now + 100, guarding,
                    guarding ? now - age : now - 4, motion, now - age, limb, 3.5f, formed, false, moving(),
                    false, dev.maxmod.KaguneForm.BLOOD, bloodStage, sanity, 0, formed, bloodStage == 1 ? 1 : 2, drain, drain, now);
        }
        if (stage == 6 && longTendrils) {
            return new MagicClient.TendrilPose(retract ? now + 12 - age : now + 100, guarding,
                    guarding ? now - age : now - 4, motion, now - age, limb, 3.5f, formed, false, moving(),
                    false, dev.maxmod.KaguneForm.REFINED_TENDRIL, 1, sanity, 0, formed, stage, drain, drain, now);
        }
        return new MagicClient.TendrilPose(retract?now+12-age:now+100,guarding,guarding?now-age:now-4,motion,now-age,
                limb,3.5f,stage>=3,formed,stage==5,mode==Mode.MOVE,false,false,stage,drain,drain,now);
    }
    private void btn(String text,int x,int y,int w,Runnable action){
        addRenderableWidget(Button.builder(Component.literal(text),b->action.run()).bounds(x,y,w,18).build());
    }
    @Override protected void init(){
        poseSlider=null;axes=List.of();handles=List.of();
        if(width<380||height<260){btn("Reduce GUI scale to edit Kagune",6,8,width-12,this::onClose);return;}
        int panel=Math.min(150,width/3),x=6,r=width-panel-6,w=panel-8;
        btn("‹ Form",x,27,w/2-1,()->{variant=null;stage=stage==1?8:stage-1;age=0;limb=0;splineHandles=List.of();VeilFxRigCapture.clear();rebuildWidgets();});
        btn("Form ›",x+w/2+1,27,w/2-1,()->{variant=null;stage=stage==8?1:stage+1;age=0;limb=0;splineHandles=List.of();VeilFxRigCapture.clear();rebuildWidgets();});
        int y=70;
        for(var m:Mode.values()){
            int yy=y;btn((m==mode?"● ":"")+m.name(),x,yy,w,()->{mode=m;age=0;playing=tab!=6;splineHandles=List.of();VeilFxRigCapture.clear();rebuildWidgets();});y+=20;
        }
        String[] tabs={"View","Limb","Form","Keys","Points","Material","Player","Glow","Textures","Atlas"};
        btn("‹",r,27,18,()->{tab=Math.floorMod(tab-1,tabs.length);if(tab==6)playing=false;rebuildWidgets();});
        btn(tabs[tab],r+20,27,w-40,()->{tab=(tab+1)%tabs.length;if(tab==6)playing=false;rebuildWidgets();});
        btn("›",r+w-18,27,18,()->{tab=(tab+1)%tabs.length;if(tab==6)playing=false;rebuildWidgets();});
        if(tab==0){
            btn("Orbit left",r,49,w/2-1,()->VeilFxStudioCamera.orbit(-30));
            btn("Orbit right",r+w/2+1,49,w/2-1,()->VeilFxStudioCamera.orbit(30));
            btn("Zoom +",r,69,w/2-1,()->VeilFxStudioCamera.zoom(-.7));
            btn("Zoom -",r+w/2+1,69,w/2-1,()->VeilFxStudioCamera.zoom(.7));
            slider("Sanity",r,90,w,0,100,sanity,v->sanity=Math.round(v));
            btn(vision?"Screen FX on":"Screen FX off",r,110,w,()->{vision=!vision;rebuildWidgets();});
            btn(playing?"Pause":"Play",r,130,w,()->{playing=!playing;rebuildWidgets();});
            btn("Reset time",r,150,w,()->{age=0;rebuildWidgets();});
            if (stage == 6) btn(longTendrils ? "Show claw form" : "Show long tendrils",r,170,w,()->{
                longTendrils=!longTendrils;splineHandles=List.of();rebuildWidgets();
            });
            if (stage != 6 || !longTendrils) {
                int row = stage == 6 ? 190 : 170;
                btn(originalMesh ? "Show revised mesh" : "Show legacy mesh",r,row,w,()->{
                    originalMesh=!originalMesh;splineHandles=List.of();rebuildWidgets();
                });
            }
        }else if(tab==1){
            btn("‹ "+(limb+1),r,49,w/2-1,()->{limb=Math.floorMod(limb-1,limbCount());rebuildWidgets();});
            btn((limb+1)+" / "+limbCount()+" ›",r+w/2+1,49,w/2-1,()->{limb=(limb+1)%limbCount();rebuildWidgets();});
            String[] labels={"Length","Thickness","Spread","Lift","Summon delay"};
            float[] lo={.5f,.45f,.5f,-.35f,-5},hi={1.8f,1.8f,1.8f,.35f,5};
            for(int i=0;i<5;i++){final int c=i;slider(labels[i],r,70+i*20,w,lo[i],hi[i],profile(stage).at(limb).value(i),
                v->draft(profile(stage).limb(limb,profile(stage).at(limb).change(c,v))));}
        }else if(tab==2){
            String[] labels={"Strain curve","Deformation","Armor coverage","Screen intensity"};
            float[] lo={.5f,0,0,0},hi={2,1.5f,1.5f,1};
            for(int i=0;i<4;i++){final int c=i;slider(labels[i],r,49+i*20,w,lo[i],hi[i],profile(stage).value(i),v->draft(profile(stage).change(c,v)));}
            btn("Reset this form",r,130,w,()->{draft(KaguneProfiles.defaults(profileKey()));rebuildWidgets();});
            btn("Import JSON",r,150,w/2-1,()->importProfiles(false));
            btn("Import ZIP",r+w/2+1,150,w/2-1,()->importProfiles(true));
        }else if(tab==3){
            btn("Limb "+(limb+1)+" / "+limbCount(),r,49,w,()->{limb=(limb+1)%limbCount();rebuildWidgets();});
            btn(endingCurve?"Retraction keys":"Summon keys",r,69,w,()->{endingCurve=!endingCurve;mode=endingCurve?Mode.RETRACT:Mode.SUMMON;playing=false;age=0;rebuildWidgets();});
            btn("Prev key",r,89,w/2-1,()->seekKey(-1));
            btn("Next key",r+w/2+1,89,w/2-1,()->seekKey(1));
            slider("Key input %",r,109,w,1,99,keyTick,v->{keyTick=Math.round(v);});
            slider("Growth output",r,129,w,0,1,curve().sample(keyTick/100f),v->{
                try{setCurve(curve().put(keyTick/100f,v));status="Edited "+keyTick+"% key";}
                catch(IllegalArgumentException ex){status=ex.getMessage();}
            });
            btn("Delete key",r,149,w/2-1,()->{setCurve(curve().remove(keyTick/100f));rebuildWidgets();});
            btn("Reset keys",r+w/2+1,149,w/2-1,()->{setCurve(KaguneProfiles.Curve.DEFAULT);rebuildWidgets();});
        }else if(tab==4){
            btn("Limb "+(limb+1)+" / "+limbCount(),r,49,w,()->{limb=(limb+1)%limbCount();rebuildWidgets();});
            btn("Point "+point+" / 5",r,69,w,()->{point=point%5+1;rebuildWidgets();});
            String[] labels={"X offset","Y offset","Z offset","Radius"};
            for(int i=0;i<4;i++){final int c=i;slider(labels[i],r,89+i*19,w,i==3?.4f:-.65f,i==3?1.8f:.65f,
                profile(stage).at(limb).point(point).value(i),v->draft(profile(stage).limb(limb,profile(stage).at(limb).point(point,profile(stage).at(limb).point(point).change(c,v)))));}
            btn("Reset point",r,166,w,()->{draft(profile(stage).limb(limb,profile(stage).at(limb).point(point,KaguneProfiles.Point.DEFAULT)));rebuildWidgets();});
        }else if(tab==5){
            btn(shellTint?"Shell tint":"Flexible tint",r,49,w,()->{shellTint=!shellTint;rebuildWidgets();});
            int rgb=profile(stage).material().tint(shellTint,TendrilLayer.nativeTint(stage,shellTint));
            String[] labels={"Red","Green","Blue"};
            for(int i=0;i<3;i++){final int shift=(2-i)*8;slider(labels[i],r,69+i*19,w,0,255,(rgb>>shift)&255,v->{
                var m=profile(stage).material();int old=m.tint(shellTint,TendrilLayer.nativeTint(stage,shellTint));
                draft(profile(stage).material(m.withTint(shellTint,(old&~(255<<shift))|(Math.round(v)<<shift))));
            });}
            slider("Ridge depth",r,126,w,0,2,profile(stage).material().ridge(),v->draft(profile(stage).material(profile(stage).material().shape(0,v))));
            slider("Cross section",r,145,w,.65f,1.25f,profile(stage).material().aspect(),v->draft(profile(stage).material(profile(stage).material().shape(1,v))));
            btn("Reset material",r,166,w,()->{draft(profile(stage).material(KaguneProfiles.Material.DEFAULT));rebuildWidgets();});
        }else if(tab==6){
            btn(joint.name().replace('_',' '),r,49,w,()->{joint=Joint.vanilla()[(joint.ordinal()+1)%Joint.vanilla().length];rebuildWidgets();});
            btn("Axis: "+axis.name(),r,69,w,()->{axis=Axis.values()[(axis.ordinal()+1)%Axis.values().length];rebuildWidgets();});
            btn(absoluteTrack()?"Absolute":"Additive",r,89,w,()->{
                if(trackExists()){status="Reset axis before changing its mode";return;}
                absolutePose=!absolutePose;rebuildWidgets();
            });
            poseSlider=addRenderableWidget(new PoseSlider(r,109,w));
            btn("Prev key",r,129,w/2-1,()->seekPose(-1));
            btn("Next key",r+w/2+1,129,w/2-1,()->seekPose(1));
            btn("Delete key",r,149,w/2-1,()->{poseEdit(poseClip().remove(joint,axis,normalized()));rebuildWidgets();});
            btn("Reset axis",r+w/2+1,149,w/2-1,()->{poseEdit(poseClip().resetAxis(joint,axis));rebuildWidgets();});
            btn("Copy native",r,168,w,()->{
                if(!nativeReady()){status="Native frame not available yet";return;}
                if(trackExists()&&!absoluteTrack()){status="Reset additive axis before copying";return;}
                absolutePose=true;
                double limit=axis.ordinal()<3?180:32;
                putPose(Math.clamp(nativeAxis(),-limit,limit),true);rebuildWidgets();
            });
        }else if(tab==7){
            slider("Flexible emission",r,49,w,0,2,profile(stage).material().glow(false),v->draft(profile(stage).material(profile(stage).material().withGlow(false,v))));
            slider("Shell emission",r,69,w,0,2,profile(stage).material().glow(true),v->draft(profile(stage).material(profile(stage).material().withGlow(true,v))));
            slider("Sanity",r,89,w,0,100,sanity,v->sanity=Math.round(v));
            btn("Reset glow",r,109,w,()->{draft(profile(stage).material(profile(stage).material().withGlow(false,1).withGlow(true,1)));rebuildWidgets();});
        }else if(tab==8){
            btn(textureSlot.name(),r,49,w,()->{textureSlot=KaguneProfiles.TextureSlot.values()[(textureSlot.ordinal()+1)%4];rebuildWidgets();});
            var name=new net.minecraft.client.gui.components.EditBox(font,r,70,w,18,Component.literal("PNG filename"));
            name.setMaxLength(104);name.setValue(textureFilename);name.setResponder(v->textureFilename=v);addRenderableWidget(name);
            btn("Import PNG",r,92,w,()->{
                try{var asset=dev.maxmod.client.veilfx.VeilFxImportedTextures.importPng(textureFilename,1,1,dev.maxmod.client.veilfx.VeilFxGraph.Shape.QUAD,0xffffff);
                    draft(profile(stage).material(profile(stage).material().texture(textureSlot,asset.texture())));status="PNG bound to "+textureSlot;rebuildWidgets();}
                catch(Exception ex){status="PNG rejected: "+ex.getMessage();}
            });
            btn("Restore native",r,113,w,()->{draft(profile(stage).material(profile(stage).material().texture(textureSlot,null)));rebuildWidgets();});
            btn("Reload PNG",r,134,w,()->{
                try{var asset=dev.maxmod.client.veilfx.VeilFxImportedTextures.importPng(textureFilename,1,1,dev.maxmod.client.veilfx.VeilFxGraph.Shape.QUAD,0xffffff);
                    draft(profile(stage).material(profile(stage).material().texture(textureSlot,asset.texture())));status="Reloaded content-addressed PNG";rebuildWidgets();}
                catch(Exception ex){status="PNG rejected: "+ex.getMessage();}
            });
        }else{
            btn(textureSlot.name(),r,49,w,()->{textureSlot=KaguneProfiles.TextureSlot.values()[(textureSlot.ordinal()+1)%4];rebuildWidgets();});
            var name=new net.minecraft.client.gui.components.EditBox(font,r,69,w,18,Component.literal("Atlas filename"));
            name.setMaxLength(104);name.setValue(textureFilename);name.setResponder(v->textureFilename=v);addRenderableWidget(name);
            slider("Columns",r,89,w,1,8,atlasColumns,v->atlasColumns=Math.round(v));
            slider("Rows",r,109,w,1,8,atlasRows,v->atlasRows=Math.round(v));
            slider("Ticks / frame",r,129,w,1,40,profile(stage).material().atlases().containsKey(textureSlot)?profile(stage).material().atlases().get(textureSlot).ticks():atlasTicks,v->{atlasTicks=Math.round(v);var a=profile(stage).material().atlases().get(textureSlot);if(a!=null)draft(profile(stage).material(profile(stage).material().atlas(textureSlot,new KaguneProfiles.Atlas(a.frames(),atlasTicks))));});
            btn("Import atlas",r,150,w,()->{
                try{var frames=dev.maxmod.client.veilfx.VeilFxImportedTextures.importFrames(textureFilename,atlasColumns,atlasRows);
                    draft(profile(stage).material(profile(stage).material().atlas(textureSlot,new KaguneProfiles.Atlas(frames,atlasTicks))));status="Imported "+frames.size()+" atlas frames";rebuildWidgets();}
                catch(Exception ex){status="Atlas rejected: "+ex.getMessage();}
            });
            btn("Restore native",r,169,w,()->{draft(profile(stage).material(profile(stage).material().texture(textureSlot,null)));rebuildWidgets();});
        }
        btn("Save all",r,188,w/2-1,()->{boolean ok=KaguneProfiles.save(drafts);status=ok?"Saved all visual profiles":"Save failed; drafts preserved";if(ok)drafts.clear();});
        btn("Export ZIP",r+w/2+1,188,w/2-1,()->{try{KaguneProfileBundle.export(drafts);status="Exported Kagune ZIP bundle";}catch(Exception ex){status="Export failed: "+ex.getMessage();}});
        btn("Back",r,208,w,this::onClose);
        if(tab==6)btn(translateRig?"Move joints":"Rotate joints",x,232,w,()->{translateRig=!translateRig;rebuildWidgets();});
        if(tab==4)btn("Frame player",x,232,w,VeilFxStudioCamera::reset);
        int tx=panel+8,tw=Math.max(50,width-2*tx);
        timeSlider=addRenderableWidget(new Timeline(tx,height-27,tw));
    }
    private void importProfiles(boolean bundle){
        if(dirty()){status="Save or reset existing drafts before import";return;}
        try{var incoming=bundle?KaguneProfileBundle.importDraft():KaguneProfiles.importDraft();drafts.putAll(incoming);closeArmed=false;status="Imported "+incoming.size()+" forms as drafts";rebuildWidgets();}
        catch(Exception ex){status="Import rejected: "+ex.getMessage();}
    }
    private void seekPose(int direction){
        double current=normalized(),next=current;
        for(var k:poseClip().keys())if(k.joint()==joint&&k.axis()==axis){
            double t=k.time();if(direction<0&&t<current-1e-7&&(next==current||t>next))next=t;
            if(direction>0&&t>current+1e-7&&(next==current||t<next))next=t;
        }
        playing=false;age=(int)Math.round(next*duration());rebuildWidgets();
    }
    private final class PoseSlider extends AbstractSliderButton{
        PoseSlider(int x,int y,int w){super(x,y,w,18,Component.empty(),.5);sync();}
        private double limit(){return axis.ordinal()<3?180:absoluteTrack()?32:8;}
        void sync(){value=(Math.clamp(poseClip().sample(joint,axis,normalized()),-limit(),limit())/limit()+1)*.5;updateMessage();}
        @Override protected void updateMessage(){setMessage(Component.literal(String.format(java.util.Locale.ROOT,"%s %.1f",axis.name(),(value*2-1)*limit())));}
        @Override protected void applyValue(){playing=false;putPose((value*2-1)*limit(),absoluteTrack());}
    }
    private void seekKey(int direction){
        var keys=curve().keys();int next=keyTick;
        if(direction<0){for(var k:keys)if(k.time()>0&&Math.round(k.time()*100)<keyTick)next=Math.round(k.time()*100);}
        else{for(var k:keys)if(k.time()<1&&Math.round(k.time()*100)>keyTick){next=Math.round(k.time()*100);break;}}
        keyTick=next;rebuildWidgets();
    }
    private void slider(String name,int x,int y,int w,float lo,float hi,float initial,java.util.function.Consumer<Float> action){
        addRenderableWidget(new AbstractSliderButton(x,y,w,18,Component.literal(name+" "+String.format(java.util.Locale.ROOT,"%.2f",initial)),(initial-lo)/(hi-lo)){
            @Override protected void updateMessage(){setMessage(Component.literal(name+" "+String.format(java.util.Locale.ROOT,"%.2f",lo+(hi-lo)*value)));}
            @Override protected void applyValue(){action.accept((float)(lo+(hi-lo)*value));}
        });
    }
    private final class Timeline extends AbstractSliderButton {
        Timeline(int x,int y,int w){super(x,y,w,18,Component.literal("Timeline "+age+"t"),age/(double)duration());}
        void sync(){value=age/(double)duration();updateMessage();}
        @Override protected void updateMessage(){setMessage(Component.literal("Timeline "+Math.round(value*duration())+"t"));}
        @Override protected void applyValue(){age=(int)Math.round(value*duration());playing=false;if(poseSlider!=null)poseSlider.sync();}
    }
    @Override public void tick(){
        if(!VeilFxClient.studioAllowed()){onClose();return;}
        if(playing&&++age>duration())age=0;
        if(playing&&timeSlider!=null)timeSlider.sync();
        if(playing&&poseSlider!=null)poseSlider.sync();
    }
    private VeilFxViewportMath.FrameRect frameRect(){int p=Math.min(150,width/3);return new VeilFxViewportMath.FrameRect(p+4,22,Math.max(1,width-2*p-8),Math.max(1,height-70),width,height);}
    private boolean inViewport(double x,double y){var r=frameRect();return x>=r.x()&&x<r.x()+r.width()&&y>=r.y()&&y<r.y()+r.height();}
    private VeilFxViewportMath.Point project(V w){
        var view=VeilFxStudioCamera.rendered();if(view==null)return null;
        Vec3 f=Vec3.directionFromRotation(view.pitch(),view.yaw()),r=Vec3.directionFromRotation(0,view.yaw()+90),u=r.cross(f).normalize();
        var p=VeilFxViewportMath.project(w,vec(view.position()),vec(r),vec(u),vec(f),minecraft.options.fov().get(),width,height);
        return VeilFxStudioViewport.ready()?frameRect().toPanel(p):p;
    }
    private void line(GuiGraphicsExtractor g,VeilFxViewportMath.Point a,VeilFxViewportMath.Point b,int c){
        int count=Math.clamp((int)Math.ceil(Math.hypot(b.x()-a.x(),b.y()-a.y())),1,128);
        for(int i=0;i<=count;i++){int x=(int)Math.round(a.x()+(b.x()-a.x())*i/count),y=(int)Math.round(a.y()+(b.y()-a.y())*i/count);if(inViewport(x,y))g.fill(x,y,x+1,y+1,c);}
    }
    private void drawHandles(GuiGraphicsExtractor g){
        handles=List.of();axes=List.of();if(tab!=4&&tab!=6)return;
        var list=new ArrayList<Handle>();
        if(tab==4)list.addAll(splineHandles);
        else for(var row:VeilFxRigCapture.kagune().entrySet()){
            var b=row.getValue();var p=b.pose();
            list.add(new Handle(row.getKey(),-1,-1,p.origin(),List.of(p.right(),p.up(),p.forward())));
            var a=project(p.origin());var tip=project(b.tip());if(a!=null&&tip!=null)line(g,a,tip,0xff80d9f8);
        }
        handles=List.copyOf(list);Handle selected=null;
        for(var h:handles){var p=project(h.anchor());if(p==null||!inViewport(p.x(),p.y()))continue;
            boolean chosen=tab==6?h.joint()==joint:h.limb()==limb&&h.point()==point;
            int c=chosen?0xffffd166:0xff80d9f8;int x=(int)Math.round(p.x()),y=(int)Math.round(p.y());g.fill(x-3,y-3,x+4,y+4,c);
            if(chosen)selected=h;
        }
        if(selected==null)return;var origin=project(selected.anchor());var out=new ArrayList<AxisHandle>();int[] colors={0xffff6060,0xff62e58c,0xff67a8ff};
        for(int i=0;i<3;i++){var p=project(selected.anchor().add(selected.axes().get(i)));if(p==null)continue;
            double dx=p.x()-origin.x(),dy=p.y()-origin.y(),length=Math.hypot(dx,dy);if(length<3)continue;
            double size=Math.clamp(length,14,28);var end=new VeilFxViewportMath.Point(origin.x()+dx/length*size,origin.y()+dy/length*size);
            if(!inViewport(end.x(),end.y()))continue;line(g,origin,end,colors[i]);int x=(int)Math.round(end.x()),y=(int)Math.round(end.y());g.fill(x-3,y-3,x+4,y+4,colors[i]);
            out.add(new AxisHandle(i,end,dx,dy));
        }axes=List.copyOf(out);
    }
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean doubleClick){
        if(width>=380&&height>=260&&inViewport(e.x(),e.y())){
            if(e.button()==0){
                var hit=axes.stream().filter(a->a.end().distanceSquared(e.x(),e.y())<=64).min(Comparator.comparingDouble(a->a.end().distanceSquared(e.x(),e.y()))).orElse(null);
                if(hit!=null&&(tab==4||tab==6)){
                    playing=false;boolean skeletal=tab==6;double value;
                    if(skeletal){axis=Axis.values()[hit.axis()+(translateRig?3:0)];value=poseClip().sample(joint,axis,normalized());if(absoluteTrack()&&!trackExists()&&nativeReady())value=nativeAxis();}
                    else value=profile(stage).at(limb).point(point).value(hit.axis());
                    drag=new Drag(profile(stage),hit,value,e.x(),e.y(),skeletal,absoluteTrack());return true;
                }
                Handle best=null;double distance=49;
                for(var h:handles){var p=project(h.anchor());if(p==null)continue;double d=p.distanceSquared(e.x(),e.y());if(d<distance){distance=d;best=h;}}
                if(best!=null){playing=false;if(tab==6)joint=best.joint();else{limb=best.limb();point=best.point();}rebuildWidgets();return true;}
                orbitDrag=true;return true;
            }
            if(e.button()==1){orbitDrag=true;return true;}if(e.button()==2){panDrag=true;return true;}
        }return super.mouseClicked(e,doubleClick);
    }
    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy){
        if(drag!=null){
            double delta=VeilFxViewportMath.constrainedDelta(e.x()-drag.x(),e.y()-drag.y(),drag.axis().dx(),drag.axis().dy());
            try{
                if(drag.skeletal()){
                    double limit=axis.ordinal()<3?180:drag.absolute()?32:8;
                    double value=Math.clamp(drag.value()+delta*(axis.ordinal()<3?45:16),-limit,limit);
                    draft(drag.start().pose(posePhase(),drag.start().pose(posePhase()).put(new Key(joint,axis,normalized(),value,drag.absolute()))));
                }else{
                    var l=drag.start().at(limb);var pt=l.point(point).change(drag.axis().axis(),(float)Math.clamp(drag.value()+delta,-.65,.65));
                    draft(drag.start().limb(limb,l.point(point,pt)));
                }
                status="Viewport key/point edited";
            }catch(IllegalArgumentException ex){status=ex.getMessage();}
            return true;
        }
        if(orbitDrag){VeilFxStudioCamera.orbit((float)(dx*1.5));VeilFxStudioCamera.tilt((float)(dy*1.1));return true;}
        if(panDrag){VeilFxStudioCamera.pan(-dx,dy);return true;}
        return super.mouseDragged(e,dx,dy);
    }
    @Override public boolean mouseReleased(MouseButtonEvent e){
        if(drag!=null){drag=null;rebuildWidgets();return true;}if(orbitDrag||panDrag){orbitDrag=false;panDrag=false;return true;}return super.mouseReleased(e);
    }
    @Override public boolean mouseScrolled(double x,double y,double horizontal,double vertical){if(inViewport(x,y)){VeilFxStudioCamera.zoomSteps(vertical);return true;}return super.mouseScrolled(x,y,horizontal,vertical);}
    @Override public void extractBackground(GuiGraphicsExtractor g,int mx,int my,float partial){
        if(width<380||height<260)return;
        int p=Math.min(150,width/3);
        VeilFxStudioCamera.viewport(frameRect(),minecraft.options.fov().get());
        VeilFxStudioViewport.draw(g,frameRect());
        g.fill(3,3,p+2,height-3,0xe01a1724);g.fill(width-p-8,3,width-3,height-3,0xe01a1724);
        g.text(font,"KAGUNE PREVIEW",6,10,0xfff7b3c5,false);
        g.text(font,font.plainSubstrByWidth(formName(),p-8),6,50,0xfff0dae2,false);
        g.text(font,dirty()?"UNSAVED DRAFT":"VISUAL PROFILE",width-p-6,10,0xfff7b3c5,false);
        g.centeredText(font,font.plainSubstrByWidth(status,Math.max(30,width-2*p-18)),width/2,height-42,0xfff0dae2);
        if(tab==8){
            int x=width-p-6;g.text(font,"veilfx-studio/imports",x,156,0xffe8c5d1,false);g.text(font,profile(stage).material().atlases().containsKey(textureSlot)?"Animated atlas active":profile(stage).material().textures().containsKey(textureSlot)?"Custom PNG active":"Native texture",x,168,0xffe8c5d1,false);
        }
        if(tab==6){
            int gx=width-p-2,gy=230,gw=p-12;
            if(gy+15<height){g.fill(gx,gy,gx+gw,gy+12,0xff221c2c);for(var k:poseClip().keys())if(k.joint()==joint&&k.axis()==axis){int x=gx+(int)Math.round(k.time()*gw);g.fill(x-1,gy,x+2,gy+12,0xffe46686);}int x=gx+(int)Math.round(normalized()*gw);g.fill(x,gy,x+1,gy+12,0xffffffff);}
        }
        if(tab==3){
            int gx=width-p-2,gy=230,gw=p-12,gh=Math.min(38,height-gy-7);
            if(gh>8){
                g.fill(gx,gy,gx+gw,gy+gh,0xff221c2c);
                for(int i=0;i<=gw;i++){float t=i/(float)gw;int yy=gy+gh-1-Math.round(curve().sample(t)*(gh-2));g.fill(gx+i,yy,gx+i+1,yy+2,0xffe46686);}
                for(var k:curve().keys()){int xx=gx+Math.round(k.time()*gw),yy=gy+gh-1-Math.round(k.value()*(gh-2));g.fill(xx-1,yy-1,xx+2,yy+2,0xfff6d4df);}
            }
        }
        drawHandles(g);
        g.centeredText(font,formName()+" · "+mode.name()+" · "+age+"/"+duration()+"t",width/2,8,0xfff0dae2);
    }
    @Override public boolean isPauseScreen(){return false;}
    @Override public void removed(){VeilFxRigCapture.clear();VeilFxStudioCamera.end();super.removed();}
    @Override public void onClose(){
        if(dirty()&&!closeArmed&&VeilFxClient.studioAllowed()){closeArmed=true;status="Unsaved edits: save or Back again to discard";return;}
        if(parent!=null&&VeilFxClient.studioAllowed()){
            minecraft.setScreenAndShow(parent);
            if(parent.getClass().getName().endsWith("VeilFxPhaseStudioScreen"))VeilFxStudioCamera.begin();
        }else super.onClose();
    }
}
